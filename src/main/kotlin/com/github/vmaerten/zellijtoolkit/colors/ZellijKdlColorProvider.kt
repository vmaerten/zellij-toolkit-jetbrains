package com.github.vmaerten.zellijtoolkit.colors

import com.github.vmaerten.zellijtoolkit.language.ZellijKdlLanguage
import com.github.vmaerten.zellijtoolkit.settings.ZellijSettings
import com.intellij.openapi.editor.ElementColorProvider
import com.intellij.psi.PsiElement
import java.awt.Color

class ZellijKdlColorProvider : ElementColorProvider {

    companion object {
        private val HEX_PATTERN = Regex("#[0-9a-fA-F]{6}")
    }

    override fun getColorFrom(element: PsiElement): Color? {
        if (element.language != ZellijKdlLanguage) return null
        if (!ZellijSettings.getInstance().state.enableColorDecorators) return null

        val text = element.text ?: return null

        // Look for hex color in the element text
        val match = HEX_PATTERN.find(text) ?: return null
        val hex = match.value.substring(1) // remove #

        return try {
            Color(
                hex.substring(0, 2).toInt(16),
                hex.substring(2, 4).toInt(16),
                hex.substring(4, 6).toInt(16)
            )
        } catch (_: NumberFormatException) {
            null
        }
    }

    override fun setColorTo(element: PsiElement, color: Color) {
        val text = element.text ?: return
        val newHex = String.format("#%02X%02X%02X", color.red, color.green, color.blue)

        val match = HEX_PATTERN.find(text) ?: return
        val newText = text.replaceRange(match.range, newHex)

        val document = element.containingFile?.viewProvider?.document ?: return
        val startOffset = element.textRange.startOffset
        document.replaceString(startOffset, startOffset + text.length, newText)
    }
}
