package com.github.vmaerten.zellijtoolkit.language.lexer

import com.intellij.lexer.LexerBase
import com.intellij.psi.tree.IElementType

class ZellijKdlLexer : LexerBase() {

    private var buffer: CharSequence = ""
    private var startOffset: Int = 0
    private var endOffset: Int = 0
    private var currentOffset: Int = 0
    private var tokenStart: Int = 0
    private var tokenEnd: Int = 0
    private var tokenType: IElementType? = null

    override fun start(buffer: CharSequence, startOffset: Int, endOffset: Int, initialState: Int) {
        this.buffer = buffer
        this.startOffset = startOffset
        this.endOffset = endOffset
        this.currentOffset = startOffset
        this.tokenType = null
        advance()
    }

    override fun getState(): Int = 0

    override fun getTokenType(): IElementType? = tokenType

    override fun getTokenStart(): Int = tokenStart

    override fun getTokenEnd(): Int = tokenEnd

    override fun advance() {
        if (currentOffset >= endOffset) {
            tokenType = null
            return
        }

        tokenStart = currentOffset
        val c = buffer[currentOffset]

        when {
            c == '/' && currentOffset + 1 < endOffset -> {
                when (buffer[currentOffset + 1]) {
                    '/' -> lexLineComment()
                    '*' -> lexBlockComment()
                    else -> lexBadCharacter()
                }
            }
            c == '"' -> lexString()
            c == 'r' && currentOffset + 1 < endOffset && (buffer[currentOffset + 1] == '"' || buffer[currentOffset + 1] == '#') -> lexRawString()
            c.isDigit() || (c == '-' && currentOffset + 1 < endOffset && buffer[currentOffset + 1].isDigit()) -> lexNumber()
            c.isLetter() || c == '_' || c == '-' -> lexIdentifier()
            c == '{' -> { currentOffset++; tokenEnd = currentOffset; tokenType = ZellijKdlTokenTypes.LBRACE }
            c == '}' -> { currentOffset++; tokenEnd = currentOffset; tokenType = ZellijKdlTokenTypes.RBRACE }
            c == '(' -> { currentOffset++; tokenEnd = currentOffset; tokenType = ZellijKdlTokenTypes.LPAREN }
            c == ')' -> { currentOffset++; tokenEnd = currentOffset; tokenType = ZellijKdlTokenTypes.RPAREN }
            c == '=' -> { currentOffset++; tokenEnd = currentOffset; tokenType = ZellijKdlTokenTypes.EQ }
            c == ';' -> { currentOffset++; tokenEnd = currentOffset; tokenType = ZellijKdlTokenTypes.SEMICOLON }
            c == '\n' || c == '\r' -> lexNewline()
            c.isWhitespace() -> lexWhitespace()
            else -> lexBadCharacter()
        }
    }

    override fun getBufferSequence(): CharSequence = buffer

    override fun getBufferEnd(): Int = endOffset

    private fun lexLineComment() {
        currentOffset += 2 // skip //
        while (currentOffset < endOffset && buffer[currentOffset] != '\n') {
            currentOffset++
        }
        tokenEnd = currentOffset
        tokenType = ZellijKdlTokenTypes.LINE_COMMENT
    }

    private fun lexBlockComment() {
        currentOffset += 2 // skip /*
        var depth = 1
        while (currentOffset < endOffset && depth > 0) {
            if (currentOffset + 1 < endOffset) {
                if (buffer[currentOffset] == '/' && buffer[currentOffset + 1] == '*') {
                    depth++
                    currentOffset += 2
                    continue
                }
                if (buffer[currentOffset] == '*' && buffer[currentOffset + 1] == '/') {
                    depth--
                    currentOffset += 2
                    continue
                }
            }
            currentOffset++
        }
        tokenEnd = currentOffset
        tokenType = ZellijKdlTokenTypes.BLOCK_COMMENT
    }

    private fun lexString() {
        currentOffset++ // skip opening "
        while (currentOffset < endOffset) {
            val ch = buffer[currentOffset]
            if (ch == '\\' && currentOffset + 1 < endOffset) {
                currentOffset += 2 // skip escape sequence
                continue
            }
            if (ch == '"') {
                currentOffset++ // skip closing "
                break
            }
            if (ch == '\n') break // unterminated string
            currentOffset++
        }
        tokenEnd = currentOffset
        tokenType = ZellijKdlTokenTypes.STRING
    }

    private fun lexRawString() {
        currentOffset++ // skip 'r'
        var hashCount = 0
        while (currentOffset < endOffset && buffer[currentOffset] == '#') {
            hashCount++
            currentOffset++
        }
        if (currentOffset < endOffset && buffer[currentOffset] == '"') {
            currentOffset++ // skip opening "
            // Find closing " followed by the same number of #
            val closingPattern = "\"" + "#".repeat(hashCount)
            while (currentOffset < endOffset) {
                if (buffer[currentOffset] == '"') {
                    var matched = true
                    for (i in 1..hashCount) {
                        if (currentOffset + i >= endOffset || buffer[currentOffset + i] != '#') {
                            matched = false
                            break
                        }
                    }
                    if (matched) {
                        currentOffset += 1 + hashCount
                        break
                    }
                }
                currentOffset++
            }
        }
        tokenEnd = currentOffset
        tokenType = ZellijKdlTokenTypes.RAW_STRING
    }

    private fun lexNumber() {
        if (buffer[currentOffset] == '-') currentOffset++
        // Handle 0x, 0o, 0b prefixes
        if (currentOffset < endOffset && buffer[currentOffset] == '0' && currentOffset + 1 < endOffset) {
            when (buffer[currentOffset + 1]) {
                'x', 'X' -> { currentOffset += 2; while (currentOffset < endOffset && buffer[currentOffset].isHexDigit()) currentOffset++ }
                'o', 'O' -> { currentOffset += 2; while (currentOffset < endOffset && buffer[currentOffset] in '0'..'7') currentOffset++ }
                'b', 'B' -> { currentOffset += 2; while (currentOffset < endOffset && buffer[currentOffset] in '0'..'1') currentOffset++ }
                else -> lexDecimalNumber()
            }
        } else {
            lexDecimalNumber()
        }
        tokenEnd = currentOffset
        tokenType = ZellijKdlTokenTypes.NUMBER
    }

    private fun lexDecimalNumber() {
        while (currentOffset < endOffset && (buffer[currentOffset].isDigit() || buffer[currentOffset] == '_')) {
            currentOffset++
        }
        // Decimal part
        if (currentOffset < endOffset && buffer[currentOffset] == '.' &&
            currentOffset + 1 < endOffset && buffer[currentOffset + 1].isDigit()) {
            currentOffset++ // skip .
            while (currentOffset < endOffset && (buffer[currentOffset].isDigit() || buffer[currentOffset] == '_')) {
                currentOffset++
            }
        }
        // Exponent
        if (currentOffset < endOffset && (buffer[currentOffset] == 'e' || buffer[currentOffset] == 'E')) {
            currentOffset++
            if (currentOffset < endOffset && (buffer[currentOffset] == '+' || buffer[currentOffset] == '-')) {
                currentOffset++
            }
            while (currentOffset < endOffset && buffer[currentOffset].isDigit()) {
                currentOffset++
            }
        }
    }

    private fun lexIdentifier() {
        while (currentOffset < endOffset) {
            val ch = buffer[currentOffset]
            if (ch.isLetterOrDigit() || ch == '_' || ch == '-') {
                currentOffset++
            } else {
                break
            }
        }
        tokenEnd = currentOffset
        val text = buffer.subSequence(tokenStart, tokenEnd).toString()
        tokenType = when (text) {
            "true", "false" -> ZellijKdlTokenTypes.BOOLEAN
            "null" -> ZellijKdlTokenTypes.NULL_LITERAL
            else -> ZellijKdlTokenTypes.IDENTIFIER
        }
    }

    private fun lexNewline() {
        if (buffer[currentOffset] == '\r' && currentOffset + 1 < endOffset && buffer[currentOffset + 1] == '\n') {
            currentOffset += 2
        } else {
            currentOffset++
        }
        tokenEnd = currentOffset
        tokenType = ZellijKdlTokenTypes.NEWLINE
    }

    private fun lexWhitespace() {
        while (currentOffset < endOffset && buffer[currentOffset].isWhitespace() &&
            buffer[currentOffset] != '\n' && buffer[currentOffset] != '\r') {
            currentOffset++
        }
        tokenEnd = currentOffset
        tokenType = ZellijKdlTokenTypes.WHITE_SPACE
    }

    private fun lexBadCharacter() {
        currentOffset++
        tokenEnd = currentOffset
        tokenType = ZellijKdlTokenTypes.BAD_CHARACTER
    }

    private fun Char.isHexDigit(): Boolean =
        this in '0'..'9' || this in 'a'..'f' || this in 'A'..'F'
}
