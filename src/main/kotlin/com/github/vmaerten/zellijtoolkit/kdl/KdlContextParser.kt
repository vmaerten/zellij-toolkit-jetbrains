package com.github.vmaerten.zellijtoolkit.kdl

/**
 * Heuristic KDL context parser using brace-counting.
 * Single-pass architecture: parses the entire file once and caches
 * line-level contexts for O(1) lookup by any consumer.
 */
object KdlContextParser {

    private val IDENTIFIER_RE = Regex("[a-zA-Z_][a-zA-Z0-9_-]*")

    data class KdlContext(
        val path: List<String>,
        val depth: Int,
        val inString: Boolean,
        val inComment: Boolean,
        val inBindActionBlock: Boolean,
        val wordAtCursor: String,
        val inAttributeValue: Boolean,
        val attributeName: String?,
        val parentNode: String?,
        val isLineStart: Boolean,
        val currentLineText: String
    ) {
        fun isInsideBlock(vararg names: String): Boolean =
            names.any { it in path }

        fun lastPathSegment(): String? = path.lastOrNull()
    }

    /** Pre-parsed file context with per-line data for O(1) offset lookup. */
    class KdlFileContext(
        private val lineContexts: List<LineContext>,
        private val lineOffsets: IntArray,
        private val text: String
    ) {
        fun getContextAtOffset(offset: Int): KdlContext {
            val safeOffset = offset.coerceIn(0, text.length)
            val lineIndex = findLineIndex(safeOffset)
            val lc = lineContexts.getOrElse(lineIndex) { lineContexts.lastOrNull() ?: EMPTY_LINE_CONTEXT }

            if (lc.inString || lc.inComment) {
                return KdlContext(
                    path = lc.path, depth = lc.depth,
                    inString = lc.inString, inComment = lc.inComment,
                    inBindActionBlock = false, wordAtCursor = "",
                    inAttributeValue = false, attributeName = null,
                    parentNode = lc.path.lastOrNull(), isLineStart = false,
                    currentLineText = getLineText(lineIndex)
                )
            }

            val currentLine = text.substring(lineOffsets[lineIndex], safeOffset)
            val wordAtCursor = extractWordAtCursor(currentLine)
            val isLineStart = currentLine.trimStart().isEmpty()
            val (inAttrValue, attrName) = checkAttributeValue(currentLine)

            return KdlContext(
                path = lc.path,
                depth = lc.depth,
                inString = false,
                inComment = false,
                inBindActionBlock = lc.inBindActionBlock,
                wordAtCursor = wordAtCursor,
                inAttributeValue = inAttrValue,
                attributeName = attrName,
                parentNode = lc.path.lastOrNull(),
                isLineStart = isLineStart,
                currentLineText = currentLine
            )
        }

        private fun findLineIndex(offset: Int): Int {
            var lo = 0
            var hi = lineOffsets.size - 1
            while (lo < hi) {
                val mid = (lo + hi + 1) / 2
                if (lineOffsets[mid] <= offset) lo = mid else hi = mid - 1
            }
            return lo
        }

        private fun getLineText(lineIndex: Int): String {
            val start = lineOffsets[lineIndex]
            val end = if (lineIndex + 1 < lineOffsets.size) lineOffsets[lineIndex + 1] - 1 else text.length
            return text.substring(start, end.coerceAtMost(text.length))
        }
    }

    data class LineContext(
        val path: List<String>,
        val depth: Int,
        val inString: Boolean,
        val inComment: Boolean,
        val inBindActionBlock: Boolean
    )

    private val EMPTY_LINE_CONTEXT = LineContext(emptyList(), 0, false, false, false)

    /**
     * Parse the entire file in a SINGLE PASS.
     * Tracks string/comment state, brace depth, and path simultaneously.
     * Records context at the start of each line.
     */
    fun parseFile(text: String): KdlFileContext {
        val lineContexts = mutableListOf<LineContext>()
        val lineOffsets = mutableListOf<Int>()
        val path = ArrayDeque<String>()

        var inString = false
        var inLineComment = false
        var inBlockComment = false
        var i = 0

        // State for current line's node name extraction
        var lineStart = 0
        var currentLineNodeName: String? = null
        var lineHasContent = false

        // Record context for the first line
        lineOffsets.add(0)
        lineContexts.add(makeLineContext(path, inString, inBlockComment))

        while (i < text.length) {
            val c = text[i]

            if (c == '\n') {
                // Process the completed line: apply brace changes
                val lineText = text.substring(lineStart, i)
                processLineForPath(lineText, path, inString, inBlockComment)

                inLineComment = false
                i++
                lineStart = i
                lineHasContent = false
                currentLineNodeName = null

                // Record context at start of new line
                lineOffsets.add(i)
                lineContexts.add(makeLineContext(path, inString, inBlockComment))
                continue
            }

            if (inLineComment) {
                i++
                continue
            }

            if (inBlockComment) {
                if (c == '*' && i + 1 < text.length && text[i + 1] == '/') {
                    inBlockComment = false
                    i += 2
                } else {
                    i++
                }
                continue
            }

            if (inString) {
                if (c == '\\' && i + 1 < text.length) {
                    i += 2
                } else if (c == '"') {
                    inString = false
                    i++
                } else {
                    i++
                }
                continue
            }

            // Normal state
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

        // Process the last line (no trailing newline)
        if (lineStart < text.length) {
            val lineText = text.substring(lineStart, text.length)
            processLineForPath(lineText, path, inString, inBlockComment)
        }

        return KdlFileContext(lineContexts, lineOffsets.toIntArray(), text)
    }

    /**
     * Process a single line for brace-based path tracking.
     * Operates on text that may still contain strings/comments inline,
     * so we do a quick inline strip.
     */
    private fun processLineForPath(line: String, path: ArrayDeque<String>, inString: Boolean, inBlockComment: Boolean) {
        if (inString || inBlockComment) return

        val stripped = quickStripLine(line)
        val trimmed = stripped.trim()
        if (trimmed.isEmpty()) return

        val opens = trimmed.count { it == '{' }
        val closes = trimmed.count { it == '}' }

        if (opens > 0) {
            val beforeBrace = trimmed.substringBefore('{').trim()
            val nodeName = extractNodeName(beforeBrace)
            repeat(opens) { idx ->
                if (idx == 0 && nodeName.isNotEmpty()) path.addLast(nodeName) else path.addLast("")
            }
        }

        repeat(closes) {
            if (path.isNotEmpty()) path.removeLast()
        }
    }

    /** Quick single-line strip of strings and comments (no allocation if no strings/comments). */
    private fun quickStripLine(line: String): String {
        if (!line.contains('"') && !line.contains('/')) return line

        val sb = StringBuilder(line.length)
        var i = 0
        var inStr = false
        while (i < line.length) {
            val c = line[i]
            if (inStr) {
                if (c == '\\' && i + 1 < line.length) { sb.append("  "); i += 2; continue }
                if (c == '"') { inStr = false; sb.append(' ') } else sb.append(' ')
                i++
            } else {
                when {
                    c == '"' -> { inStr = true; sb.append(' '); i++ }
                    c == '/' && i + 1 < line.length && line[i + 1] == '/' -> {
                        // Rest of line is comment
                        repeat(line.length - i) { sb.append(' ') }
                        i = line.length
                    }
                    else -> { sb.append(c); i++ }
                }
            }
        }
        return sb.toString()
    }

    private fun makeLineContext(path: ArrayDeque<String>, inString: Boolean, inComment: Boolean): LineContext {
        val pathList = path.toList()
        val inBind = pathList.any { it == "bind" || it == "unbind" } ||
            (pathList.any { it == "keybinds" })
        return LineContext(
            path = pathList,
            depth = pathList.size,
            inString = inString,
            inComment = inComment,
            inBindActionBlock = pathList.any { it == "bind" || it == "unbind" }
        )
    }

    private fun extractNodeName(text: String): String {
        if (text.isEmpty()) return ""
        val end = text.indexOfFirst { it.isWhitespace() || it == '=' }.let { if (it < 0) text.length else it }
        val name = text.substring(0, end)
        return if (name.matches(IDENTIFIER_RE)) name else ""
    }

    private fun extractWordAtCursor(currentLine: String): String {
        var start = currentLine.length
        for (i in currentLine.length - 1 downTo 0) {
            val c = currentLine[i]
            if (c.isLetterOrDigit() || c == '_' || c == '-') start = i else break
        }
        return if (start < currentLine.length) currentLine.substring(start) else ""
    }

    private fun checkAttributeValue(currentLine: String): Pair<Boolean, String?> {
        val eqIndex = currentLine.lastIndexOf('=')
        if (eqIndex < 0) return Pair(false, null)
        val beforeEq = currentLine.substring(0, eqIndex).trimEnd()
        val lastSpace = beforeEq.lastIndexOf(' ')
        val attrName = if (lastSpace >= 0) beforeEq.substring(lastSpace + 1) else beforeEq
        return Pair(true, attrName.ifEmpty { null })
    }

    // Legacy API: still works but prefer parseFile() + cache for hot paths
    fun getContext(text: String, offset: Int): KdlContext {
        return parseFile(text).getContextAtOffset(offset)
    }
}
