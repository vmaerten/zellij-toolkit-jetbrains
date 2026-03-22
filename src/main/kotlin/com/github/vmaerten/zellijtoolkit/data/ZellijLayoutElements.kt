package com.github.vmaerten.zellijtoolkit.data

data class LayoutAttribute(
    val name: String,
    val type: String,
    val description: String,
    val validValues: List<String>? = null
)

data class LayoutElement(
    val name: String,
    val description: String,
    val attributes: List<LayoutAttribute> = emptyList(),
    val children: List<String> = emptyList()
)

object ZellijLayoutElements {
    val ALL: List<LayoutElement> = listOf(
        LayoutElement(
            "layout", "Root layout element",
            attributes = listOf(
                LayoutAttribute("name", "string", "Name of the layout")
            ),
            children = listOf("pane", "tab", "floating_panes", "swap_tiled_layout", "swap_floating_layout", "default_tab_template")
        ),
        LayoutElement(
            "pane", "A terminal pane",
            attributes = listOf(
                LayoutAttribute("command", "string", "Command to run in the pane"),
                LayoutAttribute("cwd", "path", "Working directory for the pane"),
                LayoutAttribute("focus", "boolean", "Whether this pane has focus"),
                LayoutAttribute("name", "string", "Name of the pane"),
                LayoutAttribute("size", "string", "Size of the pane (e.g., \"50%\" or fixed)"),
                LayoutAttribute("split_direction", "enum", "Direction to split", listOf("horizontal", "vertical")),
                LayoutAttribute("borderless", "boolean", "Hide pane borders"),
                LayoutAttribute("close_on_exit", "boolean", "Close pane when command exits"),
                LayoutAttribute("start_suspended", "boolean", "Start command suspended"),
                LayoutAttribute("stacked", "boolean", "Stack panes")
            ),
            children = listOf("pane", "plugin")
        ),
        LayoutElement(
            "tab", "A tab container",
            attributes = listOf(
                LayoutAttribute("name", "string", "Name of the tab"),
                LayoutAttribute("focus", "boolean", "Whether this tab has focus"),
                LayoutAttribute("split_direction", "enum", "Default split direction", listOf("horizontal", "vertical")),
                LayoutAttribute("cwd", "path", "Working directory for the tab")
            ),
            children = listOf("pane", "floating_panes", "plugin")
        ),
        LayoutElement(
            "plugin", "A Zellij plugin pane",
            attributes = listOf(
                LayoutAttribute("location", "string", "Plugin location (e.g., zellij:tab-bar)")
            ),
            children = emptyList()
        ),
        LayoutElement(
            "floating_panes", "Container for floating panes",
            children = listOf("pane")
        ),
        LayoutElement(
            "default_tab_template", "Default template applied to new tabs",
            attributes = listOf(
                LayoutAttribute("split_direction", "enum", "Default split direction", listOf("horizontal", "vertical"))
            ),
            children = listOf("pane", "plugin")
        ),
        LayoutElement(
            "swap_tiled_layout", "Swap tiled layout definition",
            attributes = listOf(
                LayoutAttribute("name", "string", "Name of the swap layout")
            ),
            children = listOf("tab")
        ),
        LayoutElement(
            "swap_floating_layout", "Swap floating layout definition",
            attributes = listOf(
                LayoutAttribute("name", "string", "Name of the swap layout")
            ),
            children = listOf("floating_panes")
        ),
        LayoutElement(
            "pane_template", "Reusable pane template, referenced by name",
            attributes = listOf(
                LayoutAttribute("name", "string", "Name of this template"),
                LayoutAttribute("split_direction", "enum", "Direction to split child panes", listOf("horizontal", "vertical")),
                LayoutAttribute("command", "string", "Command to run in panes from this template"),
                LayoutAttribute("cwd", "path", "Working directory for panes from this template")
            ),
            children = listOf("pane", "children", "plugin")
        ),
        LayoutElement(
            "tab_template", "Reusable tab template with predefined pane arrangements",
            attributes = listOf(
                LayoutAttribute("name", "string", "Name of this tab template")
            ),
            children = listOf("pane", "children", "floating_panes")
        ),
        LayoutElement(
            "children", "Placeholder for child panes in a template"
        ),
        LayoutElement(
            "args", "Arguments for a pane command",
            children = emptyList()
        ),
        LayoutElement(
            "close_on_exit", "Close behavior configuration"
        )
    )

    val BY_NAME: Map<String, LayoutElement> = ALL.associateBy { it.name }
    val NAMES: Set<String> = ALL.map { it.name }.toSet()
}
