package com.github.vmaerten.zellijtoolkit.language.lexer

import com.github.vmaerten.zellijtoolkit.language.ZellijKdlLanguage
import com.intellij.psi.TokenType
import com.intellij.psi.tree.IElementType
import com.intellij.psi.tree.TokenSet

class ZellijKdlElementType(debugName: String) : IElementType(debugName, ZellijKdlLanguage)

object ZellijKdlTokenTypes {
    @JvmField val LINE_COMMENT = ZellijKdlElementType("LINE_COMMENT")
    @JvmField val BLOCK_COMMENT = ZellijKdlElementType("BLOCK_COMMENT")
    @JvmField val STRING = ZellijKdlElementType("STRING")
    @JvmField val RAW_STRING = ZellijKdlElementType("RAW_STRING")
    @JvmField val NUMBER = ZellijKdlElementType("NUMBER")
    @JvmField val IDENTIFIER = ZellijKdlElementType("IDENTIFIER")
    @JvmField val BOOLEAN = ZellijKdlElementType("BOOLEAN")
    @JvmField val NULL_LITERAL = ZellijKdlElementType("NULL_LITERAL")
    @JvmField val LBRACE = ZellijKdlElementType("LBRACE")
    @JvmField val RBRACE = ZellijKdlElementType("RBRACE")
    @JvmField val LPAREN = ZellijKdlElementType("LPAREN")
    @JvmField val RPAREN = ZellijKdlElementType("RPAREN")
    @JvmField val EQ = ZellijKdlElementType("EQ")
    @JvmField val SEMICOLON = ZellijKdlElementType("SEMICOLON")
    @JvmField val NEWLINE = ZellijKdlElementType("NEWLINE")

    @JvmField val WHITE_SPACE = TokenType.WHITE_SPACE
    @JvmField val BAD_CHARACTER = TokenType.BAD_CHARACTER

    @JvmField val COMMENTS = TokenSet.create(LINE_COMMENT, BLOCK_COMMENT)
    @JvmField val WHITESPACES = TokenSet.create(WHITE_SPACE, NEWLINE)
    @JvmField val STRINGS = TokenSet.create(STRING, RAW_STRING)
}
