package com.github.vmaerten.zellijtoolkit.language

import com.intellij.lang.Language

object ZellijKdlLanguage : Language("ZellijKdl") {
    override fun getDisplayName(): String = "Zellij KDL"

    override fun isCaseSensitive(): Boolean = true
}
