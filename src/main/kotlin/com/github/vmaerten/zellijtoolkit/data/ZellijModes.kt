package com.github.vmaerten.zellijtoolkit.data

data class ZellijMode(
    val name: String,
    val description: String
)

object ZellijModes {
    val ALL: List<ZellijMode> = listOf(
        ZellijMode("normal", "Default mode — all keybindings available"),
        ZellijMode("locked", "Locked mode — no keybindings except to unlock"),
        ZellijMode("resize", "Resize mode — resize panes"),
        ZellijMode("pane", "Pane mode — manage panes"),
        ZellijMode("tab", "Tab mode — manage tabs"),
        ZellijMode("scroll", "Scroll mode — scroll through pane content"),
        ZellijMode("search", "Search mode — search in pane content"),
        ZellijMode("enter_search", "Enter search mode — type search query"),
        ZellijMode("rename_tab", "Rename tab mode"),
        ZellijMode("rename_pane", "Rename pane mode"),
        ZellijMode("session", "Session mode — manage sessions"),
        ZellijMode("move", "Move mode — move panes"),
        ZellijMode("prompt", "Prompt mode"),
        ZellijMode("tmux", "Tmux compatibility mode")
    )

    /** Special keybind block types (not modes themselves) */
    val SPECIAL_BLOCKS = listOf(
        ZellijMode("shared", "Keybindings shared across all modes"),
        ZellijMode("shared_except", "Keybindings shared across all modes except specified"),
        ZellijMode("shared_among", "Keybindings shared among specified modes")
    )

    val ALL_KEYBIND_BLOCKS: List<ZellijMode> = ALL + SPECIAL_BLOCKS

    val NAMES: Set<String> = ALL.map { it.name }.toSet()
    val ALL_BLOCK_NAMES: Set<String> = ALL_KEYBIND_BLOCKS.map { it.name }.toSet()
    val BY_NAME: Map<String, ZellijMode> = ALL_KEYBIND_BLOCKS.associateBy { it.name }
}
