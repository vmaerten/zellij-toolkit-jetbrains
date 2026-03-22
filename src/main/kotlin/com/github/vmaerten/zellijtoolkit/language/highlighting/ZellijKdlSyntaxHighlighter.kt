package com.github.vmaerten.zellijtoolkit.language.highlighting

import com.github.vmaerten.zellijtoolkit.language.lexer.ZellijKdlLexer
import com.github.vmaerten.zellijtoolkit.language.lexer.ZellijKdlTokenTypes
import com.intellij.lexer.Lexer
import com.intellij.openapi.editor.DefaultLanguageHighlighterColors
import com.intellij.openapi.editor.colors.TextAttributesKey
import com.intellij.openapi.fileTypes.SyntaxHighlighterBase
import com.intellij.psi.tree.IElementType

class ZellijKdlSyntaxHighlighter : SyntaxHighlighterBase() {

    companion object {
        val LINE_COMMENT = TextAttributesKey.createTextAttributesKey(
            "ZELLIJ_KDL_LINE_COMMENT", DefaultLanguageHighlighterColors.LINE_COMMENT
        )
        val BLOCK_COMMENT = TextAttributesKey.createTextAttributesKey(
            "ZELLIJ_KDL_BLOCK_COMMENT", DefaultLanguageHighlighterColors.BLOCK_COMMENT
        )
        val STRING = TextAttributesKey.createTextAttributesKey(
            "ZELLIJ_KDL_STRING", DefaultLanguageHighlighterColors.STRING
        )
        val NUMBER = TextAttributesKey.createTextAttributesKey(
            "ZELLIJ_KDL_NUMBER", DefaultLanguageHighlighterColors.NUMBER
        )
        val IDENTIFIER = TextAttributesKey.createTextAttributesKey(
            "ZELLIJ_KDL_IDENTIFIER", DefaultLanguageHighlighterColors.IDENTIFIER
        )
        val BOOLEAN = TextAttributesKey.createTextAttributesKey(
            "ZELLIJ_KDL_BOOLEAN", DefaultLanguageHighlighterColors.KEYWORD
        )
        val NULL = TextAttributesKey.createTextAttributesKey(
            "ZELLIJ_KDL_NULL", DefaultLanguageHighlighterColors.KEYWORD
        )
        val BRACES = TextAttributesKey.createTextAttributesKey(
            "ZELLIJ_KDL_BRACES", DefaultLanguageHighlighterColors.BRACES
        )
        val PARENS = TextAttributesKey.createTextAttributesKey(
            "ZELLIJ_KDL_PARENS", DefaultLanguageHighlighterColors.PARENTHESES
        )
        val OPERATION_SIGN = TextAttributesKey.createTextAttributesKey(
            "ZELLIJ_KDL_OPERATION_SIGN", DefaultLanguageHighlighterColors.OPERATION_SIGN
        )
        val SEMICOLON_KEY = TextAttributesKey.createTextAttributesKey(
            "ZELLIJ_KDL_SEMICOLON", DefaultLanguageHighlighterColors.SEMICOLON
        )
    }

    override fun getHighlightingLexer(): Lexer = ZellijKdlLexer()

    override fun getTokenHighlights(tokenType: IElementType): Array<TextAttributesKey> {
        return when (tokenType) {
            ZellijKdlTokenTypes.LINE_COMMENT -> pack(LINE_COMMENT)
            ZellijKdlTokenTypes.BLOCK_COMMENT -> pack(BLOCK_COMMENT)
            ZellijKdlTokenTypes.STRING, ZellijKdlTokenTypes.RAW_STRING -> pack(STRING)
            ZellijKdlTokenTypes.NUMBER -> pack(NUMBER)
            ZellijKdlTokenTypes.IDENTIFIER -> pack(IDENTIFIER)
            ZellijKdlTokenTypes.BOOLEAN -> pack(BOOLEAN)
            ZellijKdlTokenTypes.NULL_LITERAL -> pack(NULL)
            ZellijKdlTokenTypes.LBRACE, ZellijKdlTokenTypes.RBRACE -> pack(BRACES)
            ZellijKdlTokenTypes.LPAREN, ZellijKdlTokenTypes.RPAREN -> pack(PARENS)
            ZellijKdlTokenTypes.EQ -> pack(OPERATION_SIGN)
            ZellijKdlTokenTypes.SEMICOLON -> pack(SEMICOLON_KEY)
            else -> TextAttributesKey.EMPTY_ARRAY
        }
    }
}
