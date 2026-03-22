package com.github.vmaerten.zellijtoolkit.completion

import com.github.vmaerten.zellijtoolkit.data.*
import com.github.vmaerten.zellijtoolkit.kdl.KdlContextCache
import com.github.vmaerten.zellijtoolkit.kdl.KdlContextParser
import com.github.vmaerten.zellijtoolkit.language.ZellijKdlLanguage
import com.intellij.codeInsight.completion.*
import com.intellij.codeInsight.lookup.LookupElementBuilder
import com.intellij.icons.AllIcons
import com.intellij.patterns.PlatformPatterns
import com.intellij.util.ProcessingContext

class ZellijKdlCompletionContributor : CompletionContributor() {

    init {
        extend(
            CompletionType.BASIC,
            PlatformPatterns.psiElement().withLanguage(ZellijKdlLanguage),
            ZellijKdlCompletionProvider()
        )
    }

    private class ZellijKdlCompletionProvider : CompletionProvider<CompletionParameters>() {
        override fun addCompletions(
            parameters: CompletionParameters,
            processingContext: ProcessingContext,
            result: CompletionResultSet
        ) {
            val editor = parameters.editor
            val document = editor.document
            val offset = parameters.offset
            val fileContext = KdlContextCache.get(document)
            val context = fileContext.getContextAtOffset(offset)

            // Don't complete inside strings or comments
            if (context.inString || context.inComment) return

            val prefix = context.wordAtCursor
            val filteredResult = result.withPrefixMatcher(prefix)

            when {
                // Inside attribute value position
                context.inAttributeValue -> addAttributeValueCompletions(context, filteredResult)

                // Inside bind/unbind block -> actions
                context.inBindActionBlock -> addActionCompletions(filteredResult)

                // Route by path
                else -> when {
                    context.depth == 0 -> addTopLevelCompletions(filteredResult)
                    context.isInsideBlock("keybinds") && context.depth == 1 -> addKeybindBlockCompletions(filteredResult)
                    context.isInsideBlock("keybinds") && context.depth >= 2 -> addKeybindContentCompletions(context, filteredResult)
                    context.isInsideBlock("themes") && context.depth == 2 -> addThemeColorCompletions(filteredResult)
                    context.isInsideBlock("ui") -> addUiCompletions(context, filteredResult)
                    context.isInsideBlock("layout") || isLayoutContext(context) -> addLayoutCompletions(context, filteredResult)
                    context.isInsideBlock("plugins") -> addPluginCompletions(filteredResult)
                    else -> addTopLevelCompletions(filteredResult)
                }
            }
        }

        private fun addTopLevelCompletions(result: CompletionResultSet) {
            // Config options
            for (option in ZellijOptions.ALL) {
                result.addElement(
                    LookupElementBuilder.create(option.name)
                        .withTypeText(option.type)
                        .withTailText(" — ${option.description}", true)
                        .withIcon(AllIcons.Nodes.Property)
                        .withInsertHandler { ctx, _ ->
                            val doc = ctx.document
                            val offset = ctx.tailOffset
                            when (option.type) {
                                "boolean" -> doc.insertString(offset, " true")
                                "path", "string" -> doc.insertString(offset, " \"\"")
                                "number" -> doc.insertString(offset, " ")
                                "enum" -> {
                                    val values = option.validValues
                                    if (values != null && values.isNotEmpty()) {
                                        doc.insertString(offset, " \"${values[0]}\"")
                                    } else {
                                        doc.insertString(offset, " \"\"")
                                    }
                                }
                                else -> doc.insertString(offset, " ")
                            }
                            ctx.editor.caretModel.moveToOffset(offset + 2)
                        }
                )
            }

            // Top-level blocks
            for (block in ZellijOptions.TOP_LEVEL_BLOCKS) {
                result.addElement(
                    LookupElementBuilder.create(block)
                        .withTypeText("block")
                        .withIcon(AllIcons.Nodes.Folder)
                        .withInsertHandler { ctx, _ ->
                            val doc = ctx.document
                            val offset = ctx.tailOffset
                            doc.insertString(offset, " {\n    \n}")
                            ctx.editor.caretModel.moveToOffset(offset + 6)
                        }
                )
            }
        }

        private fun addKeybindBlockCompletions(result: CompletionResultSet) {
            for (mode in ZellijModes.ALL_KEYBIND_BLOCKS) {
                result.addElement(
                    LookupElementBuilder.create(mode.name)
                        .withTypeText("mode")
                        .withTailText(" — ${mode.description}", true)
                        .withIcon(AllIcons.Nodes.Tag)
                        .withInsertHandler { ctx, _ ->
                            val doc = ctx.document
                            val offset = ctx.tailOffset
                            doc.insertString(offset, " {\n        \n    }")
                            ctx.editor.caretModel.moveToOffset(offset + 10)
                        }
                )
            }
        }

        private fun addKeybindContentCompletions(context: KdlContextParser.KdlContext, result: CompletionResultSet) {
            // Inside a mode block -> offer "bind" and "unbind"
            result.addElement(
                LookupElementBuilder.create("bind")
                    .withTypeText("keybinding")
                    .withIcon(AllIcons.Nodes.KeymapOther)
                    .withInsertHandler { ctx, _ ->
                        val doc = ctx.document
                        val offset = ctx.tailOffset
                        doc.insertString(offset, " \"\" { ; }")
                        ctx.editor.caretModel.moveToOffset(offset + 2)
                    }
            )
            result.addElement(
                LookupElementBuilder.create("unbind")
                    .withTypeText("remove keybinding")
                    .withIcon(AllIcons.Nodes.KeymapOther)
                    .withInsertHandler { ctx, _ ->
                        val doc = ctx.document
                        val offset = ctx.tailOffset
                        doc.insertString(offset, " \"\"")
                        ctx.editor.caretModel.moveToOffset(offset + 2)
                    }
            )

            // If already in a bind block, offer actions
            if (context.inBindActionBlock) {
                addActionCompletions(result)
            }
        }

        private fun addActionCompletions(result: CompletionResultSet) {
            for (action in ZellijActions.ALL) {
                val builder = LookupElementBuilder.create(action.name)
                    .withTypeText("action")
                    .withTailText(" — ${action.description}", true)
                    .withIcon(AllIcons.Actions.Execute)

                val element = if (action.params != null && action.params.isNotEmpty()) {
                    builder.withInsertHandler { ctx, _ ->
                        val doc = ctx.document
                        val offset = ctx.tailOffset
                        doc.insertString(offset, " ;")
                        ctx.editor.caretModel.moveToOffset(offset + 1)
                    }
                } else {
                    builder.withInsertHandler { ctx, _ ->
                        val doc = ctx.document
                        val offset = ctx.tailOffset
                        doc.insertString(offset, ";")
                    }
                }

                result.addElement(element)
            }
        }

        private fun addAttributeValueCompletions(context: KdlContextParser.KdlContext, result: CompletionResultSet) {
            val attrName = context.attributeName ?: return

            // Check if it's a config option with known values
            val option = ZellijOptions.BY_NAME[attrName]
            if (option != null) {
                when (option.type) {
                    "boolean" -> {
                        result.addElement(LookupElementBuilder.create("true").withIcon(AllIcons.Nodes.Property))
                        result.addElement(LookupElementBuilder.create("false").withIcon(AllIcons.Nodes.Property))
                    }
                    "enum" -> {
                        option.validValues?.forEach { value ->
                            result.addElement(
                                LookupElementBuilder.create("\"$value\"").withIcon(AllIcons.Nodes.Enum)
                            )
                        }
                    }
                }
                return
            }

            // Check for SwitchToMode parameter
            if (attrName == "SwitchToMode" || context.path.any { it == "SwitchToMode" }) {
                for (mode in ZellijModes.ALL) {
                    result.addElement(
                        LookupElementBuilder.create("\"${mode.name}\"")
                            .withTailText(" — ${mode.description}", true)
                            .withIcon(AllIcons.Nodes.Tag)
                    )
                }
                return
            }

            // Check for layout attribute values
            if (context.isInsideBlock("layout") || isLayoutContext(context)) {
                val parentElement = context.parentNode?.let { ZellijLayoutElements.BY_NAME[it] }
                if (parentElement != null) {
                    val attr = parentElement.attributes.find { it.name == attrName }
                    if (attr?.validValues != null) {
                        for (value in attr.validValues) {
                            result.addElement(
                                LookupElementBuilder.create("\"$value\"").withIcon(AllIcons.Nodes.Enum)
                            )
                        }
                        return
                    }
                    if (attr?.type == "boolean") {
                        result.addElement(LookupElementBuilder.create("true"))
                        result.addElement(LookupElementBuilder.create("false"))
                        return
                    }
                }
            }

            // Plugin location values
            if (attrName == "location" && context.isInsideBlock("plugin")) {
                for (plugin in ZellijBuiltinPlugins.ALL) {
                    result.addElement(
                        LookupElementBuilder.create("\"${plugin.location}\"")
                            .withTailText(" — ${plugin.description}", true)
                            .withIcon(AllIcons.Nodes.Plugin)
                    )
                }
            }
        }

        private fun addThemeColorCompletions(result: CompletionResultSet) {
            for (color in ZellijThemeColors.ALL) {
                result.addElement(
                    LookupElementBuilder.create(color)
                        .withTypeText("color")
                        .withIcon(AllIcons.Actions.Colors)
                        .withInsertHandler { ctx, _ ->
                            val doc = ctx.document
                            val offset = ctx.tailOffset
                            doc.insertString(offset, " \"#\"")
                            ctx.editor.caretModel.moveToOffset(offset + 3)
                        }
                )
            }
        }

        private fun addUiCompletions(context: KdlContextParser.KdlContext, result: CompletionResultSet) {
            if (context.depth == 1) {
                result.addElement(
                    LookupElementBuilder.create("pane_frames")
                        .withTypeText("block")
                        .withIcon(AllIcons.Nodes.Folder)
                        .withInsertHandler { ctx, _ ->
                            val doc = ctx.document
                            val offset = ctx.tailOffset
                            doc.insertString(offset, " {\n        \n    }")
                            ctx.editor.caretModel.moveToOffset(offset + 10)
                        }
                )
            } else if (context.depth >= 2 && context.isInsideBlock("pane_frames")) {
                result.addElement(LookupElementBuilder.create("rounded_corners").withTypeText("boolean"))
                result.addElement(LookupElementBuilder.create("hide_session_name").withTypeText("boolean"))
            }
        }

        private fun addLayoutCompletions(context: KdlContextParser.KdlContext, result: CompletionResultSet) {
            // Offer child layout elements based on parent
            val parentElement = context.parentNode?.let { ZellijLayoutElements.BY_NAME[it] }
            val validChildren = parentElement?.children ?: ZellijLayoutElements.NAMES

            for (name in validChildren) {
                val element = ZellijLayoutElements.BY_NAME[name] ?: continue
                result.addElement(
                    LookupElementBuilder.create(element.name)
                        .withTypeText("layout element")
                        .withTailText(" — ${element.description}", true)
                        .withIcon(AllIcons.Nodes.Module)
                        .withInsertHandler { ctx, _ ->
                            val doc = ctx.document
                            val offset = ctx.tailOffset
                            if (element.children.isNotEmpty() || element.attributes.isNotEmpty()) {
                                doc.insertString(offset, " {\n    \n}")
                                ctx.editor.caretModel.moveToOffset(offset + 6)
                            }
                        }
                )
            }

            // Also offer attributes for the current parent element
            if (parentElement != null) {
                for (attr in parentElement.attributes) {
                    result.addElement(
                        LookupElementBuilder.create(attr.name)
                            .withTypeText(attr.type)
                            .withTailText(" — ${attr.description}", true)
                            .withIcon(AllIcons.Nodes.Property)
                            .withInsertHandler { ctx, _ ->
                                val doc = ctx.document
                                val offset = ctx.tailOffset
                                doc.insertString(offset, "=")
                            }
                    )
                }
            }
        }

        private fun addPluginCompletions(result: CompletionResultSet) {
            for (plugin in ZellijBuiltinPlugins.ALL) {
                result.addElement(
                    LookupElementBuilder.create(plugin.location)
                        .withTypeText("plugin")
                        .withTailText(" — ${plugin.description}", true)
                        .withIcon(AllIcons.Nodes.Plugin)
                )
            }
        }

        private fun isLayoutContext(context: KdlContextParser.KdlContext): Boolean {
            // Check if we're inside a layout element (even without explicit "layout" parent)
            return context.path.any { it in ZellijLayoutElements.NAMES }
        }
    }
}
