package com.github.vmaerten.zellijtoolkit.language.parser

import com.github.vmaerten.zellijtoolkit.language.ZellijKdlLanguage
import com.github.vmaerten.zellijtoolkit.language.lexer.ZellijKdlLexer
import com.github.vmaerten.zellijtoolkit.language.lexer.ZellijKdlTokenTypes
import com.intellij.lang.ASTNode
import com.intellij.lang.ParserDefinition
import com.intellij.lang.PsiParser
import com.intellij.lexer.Lexer
import com.intellij.openapi.project.Project
import com.intellij.psi.FileViewProvider
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile
import com.intellij.psi.tree.IFileElementType
import com.intellij.psi.tree.TokenSet

class ZellijKdlParserDefinition : ParserDefinition {

    companion object {
        val FILE = IFileElementType(ZellijKdlLanguage)
    }

    override fun createLexer(project: Project?): Lexer = ZellijKdlLexer()

    override fun createParser(project: Project?): PsiParser = ZellijKdlDummyParser()

    override fun getFileNodeType(): IFileElementType = FILE

    override fun getCommentTokens(): TokenSet = ZellijKdlTokenTypes.COMMENTS

    override fun getStringLiteralElements(): TokenSet = ZellijKdlTokenTypes.STRINGS

    override fun getWhitespaceTokens(): TokenSet = ZellijKdlTokenTypes.WHITESPACES

    override fun createElement(node: ASTNode): PsiElement =
        com.intellij.psi.impl.source.tree.LeafPsiElement(node.elementType, node.text)

    override fun createFile(viewProvider: FileViewProvider): PsiFile =
        ZellijKdlFile(viewProvider)
}
