package com.github.vmaerten.zellijtoolkit.actions

import com.github.vmaerten.zellijtoolkit.language.ZellijKdlFileType
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.command.WriteCommandAction
import com.intellij.openapi.fileTypes.FileTypeManager

class SetAsZellijConfigAction : AnAction() {

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val editor = e.getData(CommonDataKeys.EDITOR) ?: return
        val file = e.getData(CommonDataKeys.VIRTUAL_FILE) ?: return
        val document = editor.document

        WriteCommandAction.runWriteCommandAction(project) {
            // Insert marker comment at the beginning of the file
            val firstLine = if (document.lineCount > 0) {
                document.getText(com.intellij.openapi.util.TextRange(0, document.getLineEndOffset(0)))
            } else ""

            if (!firstLine.trimStart().startsWith("// zellij")) {
                document.insertString(0, "// zellij\n")
            }

            // Associate the file with ZellijKdl file type
            FileTypeManager.getInstance().associatePattern(ZellijKdlFileType, file.name)
        }
    }

    override fun update(e: AnActionEvent) {
        val file = e.getData(CommonDataKeys.VIRTUAL_FILE)
        e.presentation.isEnabledAndVisible = file != null && file.extension == "kdl"
    }
}
