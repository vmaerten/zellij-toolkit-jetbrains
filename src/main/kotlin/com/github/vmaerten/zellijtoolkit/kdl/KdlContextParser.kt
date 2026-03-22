package com.github.vmaerten.zellijtoolkit.kdl

/**
 * Heuristic KDL context parser using brace-counting.
 * Determines the structural context at a given cursor offset
 * (e.g., ["keybinds", "normal", "bind"]) without building a full AST.
 */
object KdlContextParser {

    data class KdlContext(
        /** Ancestor node names from root to current depth, e.g. ["keybinds", "normal", "bind"] */
        val path: List<String>,
        /** Current nesting depth (0 = top level) */
        val depth: Int,
        /** Whether the cursor is inside a string literal */
        val inString: Boolean,
        /** Whether the cursor is inside a comment */
        val inComment: Boolean,
        /** Whether the cursor is inside a bind action context */
        val inBindActionBlock: Boolean,
        /** Partial word before cursor (for prefix matching in completion) */
        val wordAtCursor: String,
        /** Whether cursor is after '=' on the current line (in attribute value position) */
        val inAttributeValue: Boolean,
        /** The attribute name if inAttributeValue is true */
        val attributeName: String?,
        /** The immediate parent node name */
        val parentNode: String?,
        /** Whether the cursor is at the beginning of a line (only whitespace before) */
        val isLineStart: Boolean,
        /** The current line text (up to cursor) */
        val currentLineText: String
    ) {
        fun isInsideBlock(vararg names: String): Boolean {
            for (name in names) {
                if (name in path) return true
            }
            return false
        }

        fun lastPathSegment(): String? = path.lastOrNull()
    }

    fun getContext(text: String, offset: Int): KdlContext {
        val safeOffset = offset.coerceIn(0, text.length)
        val textBefore = text.substring(0, safeOffset)
        val lines = textBefore.split('\n')

        // Check if we're in a string or comment at cursor position
        val (inString, inComment) = checkStringCommentState(textBefore)
        if (inString || inComment) {
            return KdlContext(
                path = emptyList(), depth = 0,
                inString = inString, inComment = inComment,
                inBindActionBlock = false, wordAtCursor = "",
                inAttributeValue = false, attributeName = null,
                parentNode = null, isLineStart = false,
                currentLineText = lines.lastOrNull() ?: ""
            )
        }

        // Build the path by counting braces
        val path = buildPath(textBefore)
        val depth = path.size

        // Analyze the current line
        val currentLine = lines.lastOrNull() ?: ""
        val trimmedLine = currentLine.trimStart()
        val isLineStart = trimmedLine.isEmpty() || !trimmedLine.contains('=')

        // Extract word at cursor
        val wordAtCursor = extractWordAtCursor(currentLine)

        // Check if we're in attribute value position
        val (inAttrValue, attrName) = checkAttributeValue(currentLine)

        // Detect bind action block
        val inBindActionBlock = detectBindActionBlock(path, currentLine)

        val parentNode = path.lastOrNull()

        return KdlContext(
            path = path,
            depth = depth,
            inString = false,
            inComment = false,
            inBindActionBlock = inBindActionBlock,
            wordAtCursor = wordAtCursor,
            inAttributeValue = inAttrValue,
            attributeName = attrName,
            parentNode = parentNode,
            isLineStart = isLineStart,
            currentLineText = currentLine
        )
    }

    private fun buildPath(text: String): List<String> {
        val path = mutableListOf<String>()
        val stripped = stripStringsAndComments(text)
        val lines = stripped.split('\n')

        for (line in lines) {
            val trimmed = line.trim()
            if (trimmed.isEmpty()) continue

            // Count opening and closing braces on this line
            val opens = trimmed.count { it == '{' }
            val closes = trimmed.count { it == '}' }

            // If line has opening brace, extract the identifier before it
            if (opens > 0) {
                val beforeBrace = trimmed.substringBefore('{').trim()
                val nodeName = extractNodeName(beforeBrace)
                if (nodeName.isNotEmpty()) {
                    // Handle multiple opens on same line (rare but possible)
                    repeat(opens) { i ->
                        if (i == 0 && nodeName.isNotEmpty()) {
                            path.add(nodeName)
                        } else {
                            path.add("")
                        }
                    }
                } else {
                    repeat(opens) { path.add("") }
                }
            }

            // Pop for closing braces
            repeat(closes) {
                if (path.isNotEmpty()) path.removeAt(path.size - 1)
            }
        }

        return path
    }

    private fun extractNodeName(text: String): String {
        // Remove any trailing arguments/properties, get the first identifier
        val parts = text.split(Regex("[\\s=]+"))
        val name = parts.firstOrNull()?.trim() ?: return ""
        // Validate it looks like an identifier
        return if (name.matches(Regex("[a-zA-Z_][a-zA-Z0-9_-]*"))) name else ""
    }

    private fun extractWordAtCursor(currentLine: String): String {
        val sb = StringBuilder()
        for (i in currentLine.length - 1 downTo 0) {
            val c = currentLine[i]
            if (c.isLetterOrDigit() || c == '_' || c == '-') {
                sb.insert(0, c)
            } else {
                break
            }
        }
        return sb.toString()
    }

    private fun checkAttributeValue(currentLine: String): Pair<Boolean, String?> {
        val eqIndex = currentLine.lastIndexOf('=')
        if (eqIndex < 0) return Pair(false, null)

        val beforeEq = currentLine.substring(0, eqIndex).trimEnd()
        val attrName = beforeEq.split(Regex("\\s+")).lastOrNull()?.trim()
        return Pair(true, attrName)
    }

    private fun detectBindActionBlock(path: List<String>, currentLine: String): Boolean {
        // We're in a bind action block if:
        // 1. Path contains "bind" (typically keybinds -> mode -> bind)
        // 2. Or current line starts with a known action pattern inside a keybind context
        if (path.any { it == "bind" || it == "unbind" }) return true

        // Check if we're inside a keybinds block and the current line looks like an action
        if (path.any { it == "keybinds" }) {
            val trimmed = currentLine.trimStart()
            // If the line starts with a capital letter (action convention), it's likely an action
            if (trimmed.isNotEmpty() && trimmed[0].isUpperCase()) return true
        }

        return false
    }

    private fun checkStringCommentState(text: String): Pair<Boolean, Boolean> {
        var inString = false
        var inLineComment = false
        var inBlockComment = false
        var i = 0

        while (i < text.length) {
            val c = text[i]

            if (inLineComment) {
                if (c == '\n') inLineComment = false
                i++
                continue
            }

            if (inBlockComment) {
                if (c == '*' && i + 1 < text.length && text[i + 1] == '/') {
                    inBlockComment = false
                    i += 2
                    continue
                }
                i++
                continue
            }

            if (inString) {
                if (c == '\\') {
                    i += 2
                    continue
                }
                if (c == '"') inString = false
                i++
                continue
            }

            when {
                c == '/' && i + 1 < text.length && text[i + 1] == '/' -> {
                    inLineComment = true
                    i += 2
                }
                c == '/' && i + 1 < text.length && text[i + 1] == '*' -> {
                    inBlockComment = true
                    i += 2
                }
                c == '"' -> {
                    inString = true
                    i++
                }
                else -> i++
            }
        }

        return Pair(inString, inBlockComment)
    }

    private fun stripStringsAndComments(text: String): String {
        val result = StringBuilder(text.length)
        var i = 0
        var inString = false
        var inLineComment = false
        var inBlockComment = false

        while (i < text.length) {
            val c = text[i]

            if (inLineComment) {
                if (c == '\n') {
                    inLineComment = false
                    result.append(c)
                } else {
                    result.append(' ')
                }
                i++
                continue
            }

            if (inBlockComment) {
                if (c == '*' && i + 1 < text.length && text[i + 1] == '/') {
                    inBlockComment = false
                    result.append("  ")
                    i += 2
                    continue
                }
                result.append(if (c == '\n') '\n' else ' ')
                i++
                continue
            }

            if (inString) {
                if (c == '\\' && i + 1 < text.length) {
                    result.append("  ")
                    i += 2
                    continue
                }
                if (c == '"') {
                    inString = false
                    result.append(' ')
                } else {
                    result.append(' ')
                }
                i++
                continue
            }

            when {
                c == '/' && i + 1 < text.length && text[i + 1] == '/' -> {
                    inLineComment = true
                    result.append("  ")
                    i += 2
                }
                c == '/' && i + 1 < text.length && text[i + 1] == '*' -> {
                    inBlockComment = true
                    result.append("  ")
                    i += 2
                }
                c == '"' -> {
                    inString = true
                    result.append(' ')
                    i++
                }
                else -> {
                    result.append(c)
                    i++
                }
            }
        }

        return result.toString()
    }
}
