package com.github.vmaerten.zellijtoolkit.language

import com.intellij.codeInsight.template.TemplateActionContext
import com.intellij.codeInsight.template.TemplateContextType

class ZellijKdlLiveTemplateContext : TemplateContextType("Zellij KDL") {
    override fun isInContext(templateActionContext: TemplateActionContext): Boolean {
        val file = templateActionContext.file
        return file.language == ZellijKdlLanguage || file.fileType == ZellijKdlFileType
    }
}
