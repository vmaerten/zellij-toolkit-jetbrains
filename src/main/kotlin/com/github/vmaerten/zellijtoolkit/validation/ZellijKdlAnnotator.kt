package com.github.vmaerten.zellijtoolkit.validation

import com.github.vmaerten.zellijtoolkit.data.*
import com.github.vmaerten.zellijtoolkit.kdl.KdlContextCache
import com.github.vmaerten.zellijtoolkit.kdl.KdlContextParser
import com.github.vmaerten.zellijtoolkit.language.ZellijKdlLanguage
import com.github.vmaerten.zellijtoolkit.language.lexer.ZellijKdlTokenTypes
import com.github.vmaerten.zellijtoolkit.settings.ZellijSettings
import com.intellij.lang.annotation.AnnotationHolder
import com.intellij.lang.annotation.Annotator
import com.intellij.lang.annotation.HighlightSeverity
import com.intellij.psi.PsiElement

class ZellijKdlAnnotator : Annotator {

    companion object {
        private val HEX_COLOR_RE = Regex("[0-9a-fA-F]{6}")
    }

    override fun annotate(element: PsiElement, holder: AnnotationHolder) {
        if (element.language != ZellijKdlLanguage) return
        if (!ZellijSettings.getInstance().state.enableValidation) return

        val node = element.node ?: return
        val tokenType = node.elementType

        when (tokenType) {
            ZellijKdlTokenTypes.IDENTIFIER -> validateIdentifier(element, holder)
            ZellijKdlTokenTypes.STRING -> validateString(element, holder)
        }
    }

    private fun validateIdentifier(element: PsiElement, holder: AnnotationHolder) {
        val word = element.text ?: return
        if (word == "true" || word == "false" || word == "null") return

        val document = element.containingFile?.viewProvider?.document ?: return
        val fileContext = KdlContextCache.get(document)
        val context = fileContext.getContextAtOffset(element.textOffset + word.length)

        if (context.inString || context.inComment) return

        // Don't validate inside plugins/load_plugins blocks (custom plugin properties)
        if (context.isInsideBlock("plugins") && context.depth >= 2) return
        if (context.isInsideBlock("load_plugins")) return
        if (context.isInsideBlock("ui") && context.depth >= 3) return

        when {
            context.depth == 0 -> {
                val isOption = word in ZellijOptions.BY_NAME
                val isBlock = word in ZellijOptions.TOP_LEVEL_BLOCKS
                if (!isOption && !isBlock && word != "clear-defaults") {
                    holder.newAnnotation(HighlightSeverity.WARNING, "Unknown top-level option: '$word'")
                        .range(element)
                        .create()
                }
            }

            context.isInsideBlock("keybinds") && context.depth == 1 -> {
                if (word !in ZellijModes.ALL_BLOCK_NAMES && word != "clear-defaults") {
                    holder.newAnnotation(HighlightSeverity.WARNING, "Unknown keybind mode: '$word'")
                        .range(element)
                        .create()
                }
            }

            context.inBindActionBlock -> {
                if (word != "bind" && word != "unbind" && word !in ZellijActions.BY_NAME) {
                    if (word.firstOrNull()?.isUpperCase() == true) {
                        holder.newAnnotation(HighlightSeverity.WARNING, "Unknown action: '$word'")
                            .range(element)
                            .create()
                    }
                }
            }

            context.isInsideBlock("themes") && context.depth == 2 -> {
                if (word !in ZellijThemeColors.NAMES) {
                    holder.newAnnotation(HighlightSeverity.WARNING, "Unknown theme color: '$word'. Valid: ${ZellijThemeColors.ALL.joinToString(", ")}")
                        .range(element)
                        .create()
                }
            }
        }
    }

    private fun validateString(element: PsiElement, holder: AnnotationHolder) {
        val stringText = element.text ?: return
        if (!stringText.startsWith("\"#") || !stringText.endsWith("\"")) return

        val hex = stringText.removeSurrounding("\"").removePrefix("#")
        if (hex.isEmpty() || hex.matches(HEX_COLOR_RE)) return

        val document = element.containingFile?.viewProvider?.document ?: return
        val fileContext = KdlContextCache.get(document)
        val context = fileContext.getContextAtOffset(element.textOffset + stringText.length)
        if (context.isInsideBlock("themes")) {
            holder.newAnnotation(HighlightSeverity.ERROR, "Invalid hex color. Expected format: \"#RRGGBB\" (6 hex digits)")
                .range(element)
                .create()
        }
    }
}
