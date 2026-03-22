package com.github.vmaerten.zellijtoolkit.language.parser

import com.github.vmaerten.zellijtoolkit.language.ZellijKdlFileType
import com.github.vmaerten.zellijtoolkit.language.ZellijKdlLanguage
import com.intellij.extapi.psi.PsiFileBase
import com.intellij.openapi.fileTypes.FileType
import com.intellij.psi.FileViewProvider

class ZellijKdlFile(viewProvider: FileViewProvider) : PsiFileBase(viewProvider, ZellijKdlLanguage) {
    override fun getFileType(): FileType = ZellijKdlFileType
}
