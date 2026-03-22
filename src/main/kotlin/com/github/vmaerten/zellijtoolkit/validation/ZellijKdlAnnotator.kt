package com.github.vmaerten.zellijtoolkit.validation

import com.github.vmaerten.zellijtoolkit.data.*
import com.github.vmaerten.zellijtoolkit.kdl.KdlContextParser
import com.github.vmaerten.zellijtoolkit.language.ZellijKdlLanguage
import com.github.vmaerten.zellijtoolkit.language.lexer.ZellijKdlTokenTypes
import com.github.vmaerten.zellijtoolkit.settings.ZellijSettings
import com.intellij.lang.annotation.AnnotationHolder
import com.intellij.lang.annotation.Annotator
import com.intellij.lang.annotation.HighlightSeverity
import com.intellij.psi.PsiElement

class ZellijKdlAnnotator : Annotator {

    override fun annotate(element: PsiElement, holder: AnnotationHolder) {
        if (element.language != ZellijKdlLanguage) return
        if (!ZellijSettings.getInstance().state.enableValidation) return

        val node = element.node ?: return
        val tokenType = node.elementType

        // Only validate IDENTIFIER and STRING tokens
        when (tokenType) {
            ZellijKdlTokenTypes.IDENTIFIER -> validateIdentifier(element, holder)
            ZellijKdlTokenTypes.STRING -> validateString(element, holder)
        }
    }

    private fun validateIdentifier(element: PsiElement, holder: AnnotationHolder) {
        val word = element.text ?: return
        if (word == "true" || word == "false" || word == "null") return

        val document = element.containingFile?.viewProvider?.document ?: return
        val text = document.text
        val offset = element.textOffset
        val context = KdlContextParser.getContext(text, offset + word.length)

        if (context.inString || context.inComment) return

        // Don't validate inside plugins blocks (custom plugin properties)
        if (context.isInsideBlock("plugins") && context.depth >= 2) return
        // Don't validate inside load_plugins blocks
        if (context.isInsideBlock("load_plugins")) return
        // Don't validate inside ui blocks at depth >= 3 (custom sub-properties)
        if (context.isInsideBlock("ui") && context.depth >= 3) return

        when {
            // Top-level: validate option/block names
            context.depth == 0 -> {
                val isOption = word in ZellijOptions.BY_NAME
                val isBlock = word in ZellijOptions.TOP_LEVEL_BLOCKS
                if (!isOption && !isBlock && word != "clear-defaults") {
                    holder.newAnnotation(HighlightSeverity.WARNING, "Unknown top-level option: '$word'")
                        .range(element)
                        .create()
                }
            }

            // Inside keybinds at depth 1: validate mode names
            context.isInsideBlock("keybinds") && context.depth == 1 -> {
                if (word !in ZellijModes.ALL_BLOCK_NAMES && word != "clear-defaults") {
                    holder.newAnnotation(HighlightSeverity.WARNING, "Unknown keybind mode: '$word'")
                        .range(element)
                        .create()
                }
            }

            // Inside bind block: validate actions
            context.inBindActionBlock -> {
                if (word != "bind" && word != "unbind" && word !in ZellijActions.BY_NAME) {
                    // Only flag words that start with uppercase (action convention)
                    if (word[0].isUpperCase()) {
                        holder.newAnnotation(HighlightSeverity.WARNING, "Unknown action: '$word'")
                            .range(element)
                            .create()
                    }
                }
            }

            // Inside themes at depth 2: validate color names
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
        val text = element.text ?: return
        // Validate hex colors in strings
        if (text.startsWith("\"#") && text.endsWith("\"")) {
            val hex = text.removeSurrounding("\"").removePrefix("#")
            if (hex.isNotEmpty() && !hex.matches(Regex("[0-9a-fA-F]{6}"))) {
                // Check if we're in a themes block
                val document = element.containingFile?.viewProvider?.document ?: return
                val fullText = document.text
                val context = KdlContextParser.getContext(fullText, element.textOffset + text.length)
                if (context.isInsideBlock("themes")) {
                    holder.newAnnotation(HighlightSeverity.ERROR, "Invalid hex color. Expected format: \"#RRGGBB\" (6 hex digits)")
                        .range(element)
                        .create()
                }
            }
        }
    }
}
