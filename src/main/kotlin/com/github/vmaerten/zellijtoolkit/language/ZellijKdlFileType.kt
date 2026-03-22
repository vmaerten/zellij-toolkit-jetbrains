package com.github.vmaerten.zellijtoolkit.language

import com.intellij.openapi.fileTypes.LanguageFileType
import javax.swing.Icon

object ZellijKdlFileType : LanguageFileType(ZellijKdlLanguage) {
    override fun getName(): String = "ZellijKdl"

    override fun getDescription(): String = "Zellij configuration file (KDL)"

    override fun getDefaultExtension(): String = "kdl"

    override fun getIcon(): Icon = ZellijKdlIcons.FILE
}
