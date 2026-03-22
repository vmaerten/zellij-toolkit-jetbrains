package com.github.vmaerten.zellijtoolkit.documentation

import com.github.vmaerten.zellijtoolkit.data.*
import com.github.vmaerten.zellijtoolkit.kdl.KdlContextParser
import com.github.vmaerten.zellijtoolkit.language.ZellijKdlLanguage
import com.github.vmaerten.zellijtoolkit.language.lexer.ZellijKdlTokenTypes
import com.intellij.lang.documentation.AbstractDocumentationProvider
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiManager

class ZellijKdlDocumentationProvider : AbstractDocumentationProvider() {

    override fun getCustomDocumentationElement(
        editor: com.intellij.openapi.editor.Editor,
        file: com.intellij.psi.PsiFile,
        contextElement: PsiElement?,
        targetOffset: Int
    ): PsiElement? {
        if (file.language != ZellijKdlLanguage) return null
        val element = contextElement ?: return null
        val tokenType = element.node?.elementType ?: return null
        // Return the element itself if it's an identifier or boolean (keyword)
        if (tokenType == ZellijKdlTokenTypes.IDENTIFIER || tokenType == ZellijKdlTokenTypes.BOOLEAN) {
            return element
        }
        return null
    }

    override fun getQuickNavigateInfo(element: PsiElement?, originalElement: PsiElement?): String? {
        return generateQuickInfo(originalElement ?: element)
    }

    override fun generateDoc(element: PsiElement?, originalElement: PsiElement?): String? {
        val target = originalElement ?: element ?: return null
        if (target.language != ZellijKdlLanguage) return null

        val word = target.text?.trim() ?: return null
        if (word.isEmpty() || word.startsWith("//") || word.startsWith("\"")) return null

        val document = target.containingFile?.viewProvider?.document ?: return null
        val text = document.text
        val offset = target.textOffset
        val context = KdlContextParser.getContext(text, offset + word.length)

        if (context.inString || context.inComment) return null

        return lookupDocumentationHtml(word, context)
    }

    override fun generateHoverDoc(element: PsiElement, originalElement: PsiElement?): String? {
        return generateDoc(element, originalElement)
    }

    private fun generateQuickInfo(target: PsiElement?): String? {
        target ?: return null
        if (target.language != ZellijKdlLanguage) return null

        val word = target.text?.trim() ?: return null
        if (word.isEmpty()) return null

        // Quick info: just the description, no HTML
        ZellijOptions.BY_NAME[word]?.let { return "${it.name} (${it.type}) — ${it.description}" }
        if (word in ZellijOptions.TOP_LEVEL_BLOCKS) return "$word — configuration block"
        ZellijActions.BY_NAME[word]?.let { return "${it.name} — ${it.description}" }
        ZellijModes.ALL_KEYBIND_BLOCKS.find { it.name == word }?.let { return "${it.name} — ${it.description}" }
        ZellijLayoutElements.BY_NAME[word]?.let { return "${it.name} — ${it.description}" }
        ZellijBuiltinPlugins.BY_NAME[word]?.let { return "${it.name} (${it.location}) — ${it.description}" }
        if (word == "bind") return "bind — Bind a key combination to actions"
        if (word == "unbind") return "unbind — Remove a keybinding"

        return null
    }

    private fun lookupDocumentationHtml(word: String, context: KdlContextParser.KdlContext): String? {
        // 1. Config options
        ZellijOptions.BY_NAME[word]?.let { option ->
            return buildHtml {
                h3(option.name)
                p("<b>Type:</b> ${option.type}")
                option.default?.let { p("<b>Default:</b> $it") }
                p(option.description)
                option.validValues?.let { values ->
                    p("<b>Valid values:</b> ${values.joinToString(", ")}")
                }
                option.docUrl?.let { link(it, "Zellij Documentation") }
            }
        }

        // 2. Top-level blocks
        if (word in ZellijOptions.TOP_LEVEL_BLOCKS) {
            val descriptions = mapOf(
                "keybinds" to "Define keybindings for all modes. Contains mode blocks (normal, locked, etc.) with bind/unbind statements.",
                "themes" to "Define color themes. Each theme block defines fg, bg, and 9 color names.",
                "plugins" to "Configure plugin settings and locations.",
                "load_plugins" to "Plugins to load at startup.",
                "ui" to "Configure UI settings like pane_frames.",
                "env" to "Set environment variables for panes."
            )
            return buildHtml {
                h3(word)
                p("<b>Type:</b> configuration block")
                p(descriptions[word] ?: "Top-level configuration block")
                link("https://zellij.dev/documentation/", "Zellij Documentation")
            }
        }

        // 3. Actions
        ZellijActions.BY_NAME[word]?.let { action ->
            return buildHtml {
                h3(action.name)
                p("<b>Type:</b> action")
                p(action.description)
                action.params?.let { params ->
                    p("<b>Parameters:</b>")
                    ul(params.map { param ->
                        val values = param.validValues?.let { " (${it.joinToString(", ")})" } ?: ""
                        "${param.name}: ${param.type}$values"
                    })
                }
            }
        }

        // 4. Modes
        ZellijModes.ALL_KEYBIND_BLOCKS.find { it.name == word }?.let { mode ->
            return buildHtml {
                h3(mode.name)
                p("<b>Type:</b> keybind mode")
                p(mode.description)
            }
        }

        // 5. Layout elements
        ZellijLayoutElements.BY_NAME[word]?.let { el ->
            return buildHtml {
                h3(el.name)
                p("<b>Type:</b> layout element")
                p(el.description)
                if (el.attributes.isNotEmpty()) {
                    p("<b>Attributes:</b>")
                    ul(el.attributes.map { "${it.name}: ${it.type} — ${it.description}" })
                }
                if (el.children.isNotEmpty()) {
                    p("<b>Children:</b> ${el.children.joinToString(", ")}")
                }
            }
        }

        // 6. Theme colors
        if (word in ZellijThemeColors.NAMES && context.isInsideBlock("themes")) {
            return buildHtml {
                h3(word)
                p("<b>Type:</b> theme color")
                p("Color property for the theme. Use hex format: \"#RRGGBB\"")
            }
        }

        // 7. Built-in plugins
        ZellijBuiltinPlugins.BY_NAME[word]?.let { plugin ->
            return buildHtml {
                h3(plugin.name)
                p("<b>Location:</b> ${plugin.location}")
                p(plugin.description)
            }
        }

        // 8. Keywords
        if (word == "bind") {
            return buildHtml {
                h3("bind")
                p("Bind a key combination to one or more actions.")
                p("<b>Syntax:</b> <code>bind \"Key\" { Action; }</code>")
            }
        }
        if (word == "unbind") {
            return buildHtml {
                h3("unbind")
                p("Remove a previously defined keybinding.")
                p("<b>Syntax:</b> <code>unbind \"Key\"</code>")
            }
        }

        return null
    }

    override fun getUrlFor(element: PsiElement?, originalElement: PsiElement?): MutableList<String>? {
        val target = originalElement ?: element ?: return null
        val word = target.text?.trim() ?: return null
        val option = ZellijOptions.BY_NAME[word]
        return option?.docUrl?.let { mutableListOf(it) }
    }

    private fun buildHtml(block: HtmlBuilder.() -> Unit): String {
        val builder = HtmlBuilder()
        builder.block()
        return builder.toString()
    }

    private class HtmlBuilder {
        private val sb = StringBuilder("<html><body>")

        fun h3(text: String) { sb.append("<h3>$text</h3>") }
        fun p(text: String) { sb.append("<p>$text</p>") }
        fun ul(items: List<String>) {
            sb.append("<ul>")
            items.forEach { sb.append("<li>$it</li>") }
            sb.append("</ul>")
        }
        fun link(url: String, text: String) {
            sb.append("<p><a href=\"$url\">$text</a></p>")
        }

        override fun toString(): String = sb.append("</body></html>").toString()
    }
}
