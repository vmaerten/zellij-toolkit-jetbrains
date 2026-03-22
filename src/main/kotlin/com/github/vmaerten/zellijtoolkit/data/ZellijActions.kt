package com.github.vmaerten.zellijtoolkit.data

data class ActionParam(
    val name: String,
    val type: String,
    val validValues: List<String>? = null
)

data class ZellijAction(
    val name: String,
    val description: String,
    val params: List<ActionParam>? = null,
    val docUrl: String? = null
)

object ZellijActions {
    val ALL: List<ZellijAction> = listOf(
        // Session
        ZellijAction("Quit", "Quit Zellij"),
        ZellijAction("Detach", "Detach from the current session"),

        // Mode switching
        ZellijAction("SwitchToMode", "Switch to a different keybinding mode", listOf(
            ActionParam("mode", "enum", ZellijModes.ALL.map { it.name })
        )),

        // Pane management
        ZellijAction("NewPane", "Open a new pane", listOf(
            ActionParam("direction", "enum", listOf("Down", "Right"))
        )),
        ZellijAction("NewFloatingPane", "Open a new floating pane"),
        ZellijAction("NewTiledPane", "Open a new tiled pane"),
        ZellijAction("MoveFocus", "Move focus to another pane", listOf(
            ActionParam("direction", "enum", listOf("Down", "Right", "Up", "Left"))
        )),
        ZellijAction("MoveFocusOrTab", "Move focus to another pane or tab", listOf(
            ActionParam("direction", "enum", listOf("Left", "Right"))
        )),
        ZellijAction("MovePane", "Move the current pane", listOf(
            ActionParam("direction", "enum", listOf("Down", "Right", "Up", "Left"))
        )),
        ZellijAction("Resize", "Resize the current pane", listOf(
            ActionParam("direction", "enum", listOf("Increase", "Decrease", "Down", "Right", "Up", "Left"))
        )),
        ZellijAction("CloseFocus", "Close the focused pane"),
        ZellijAction("ToggleFocusFullscreen", "Toggle fullscreen for the focused pane"),
        ZellijAction("TogglePaneFrames", "Toggle pane frames visibility"),
        ZellijAction("ToggleFloatingPanes", "Toggle floating panes"),
        ZellijAction("TogglePaneEmbedOrFloating", "Toggle between embedded and floating pane"),
        ZellijAction("FocusNextPane", "Focus the next pane"),
        ZellijAction("FocusPreviousPane", "Focus the previous pane"),
        ZellijAction("BreakPane", "Break current pane to a new tab"),
        ZellijAction("BreakPaneRight", "Break current pane to the right"),
        ZellijAction("BreakPaneLeft", "Break current pane to the left"),

        // Tab management
        ZellijAction("NewTab", "Open a new tab", listOf(
            ActionParam("layout", "string"),
            ActionParam("name", "string"),
            ActionParam("cwd", "string")
        )),
        ZellijAction("GoToNextTab", "Go to the next tab"),
        ZellijAction("GoToPreviousTab", "Go to the previous tab"),
        ZellijAction("GoToTab", "Go to a specific tab", listOf(
            ActionParam("index", "number")
        )),
        ZellijAction("GoToTabName", "Go to a tab by name", listOf(
            ActionParam("name", "string")
        )),
        ZellijAction("MoveTab", "Move the current tab", listOf(
            ActionParam("direction", "enum", listOf("Left", "Right"))
        )),
        ZellijAction("CloseTab", "Close the current tab"),
        ZellijAction("ToggleTab", "Toggle to the last active tab"),
        ZellijAction("ToggleActiveSyncTab", "Toggle input sync for the current tab"),
        ZellijAction("RenameTab", "Rename the current tab"),
        ZellijAction("UndoRenameTab", "Undo tab rename"),

        // Scroll
        ZellijAction("ScrollUp", "Scroll up"),
        ZellijAction("ScrollDown", "Scroll down"),
        ZellijAction("ScrollToTop", "Scroll to the top"),
        ZellijAction("ScrollToBottom", "Scroll to the bottom"),
        ZellijAction("PageScrollUp", "Scroll up one page"),
        ZellijAction("PageScrollDown", "Scroll down one page"),
        ZellijAction("HalfPageScrollUp", "Scroll up half a page"),
        ZellijAction("HalfPageScrollDown", "Scroll down half a page"),
        ZellijAction("EditScrollback", "Edit the scrollback buffer"),

        // Search
        ZellijAction("Search", "Search in the scrollback", listOf(
            ActionParam("direction", "enum", listOf("Down", "Up"))
        )),
        ZellijAction("SearchToggleOption", "Toggle search options", listOf(
            ActionParam("option", "enum", listOf("CaseSensitivity", "Wrap", "WholeWord"))
        )),

        // Rename
        ZellijAction("RenamePane", "Rename the current pane"),
        ZellijAction("UndoRenamePane", "Undo pane rename"),

        // Write/Run
        ZellijAction("Write", "Write bytes to the terminal", listOf(
            ActionParam("bytes", "number[]")
        )),
        ZellijAction("WriteChars", "Write characters to the terminal", listOf(
            ActionParam("chars", "string")
        )),
        ZellijAction("Run", "Run a command in a new pane", listOf(
            ActionParam("command", "string"),
            ActionParam("direction", "enum", listOf("Down", "Right", "Up", "Left")),
            ActionParam("cwd", "string"),
            ActionParam("close_on_exit", "boolean")
        )),

        // Plugin
        ZellijAction("LaunchOrFocusPlugin", "Launch or focus a plugin", listOf(
            ActionParam("plugin", "string"),
            ActionParam("floating", "boolean")
        )),
        ZellijAction("LaunchPlugin", "Launch a plugin", listOf(
            ActionParam("plugin", "string"),
            ActionParam("floating", "boolean")
        )),

        // Session
        ZellijAction("DumpScreen", "Dump screen to a file", listOf(
            ActionParam("path", "string")
        )),
        ZellijAction("DumpLayout", "Dump the current layout to a file"),

        // Misc
        ZellijAction("Clear", "Clear the scroll buffer"),
        ZellijAction("MessagePlugin", "Send a message to a plugin", listOf(
            ActionParam("plugin", "string"),
            ActionParam("message", "string")
        )),
        ZellijAction("NextSwapLayout", "Switch to next swap layout"),
        ZellijAction("PreviousSwapLayout", "Switch to previous swap layout"),
        ZellijAction("ListClients", "List all connected clients in the session"),
        ZellijAction("Copy", "Copy selected text to clipboard"),
        ZellijAction("SearchInput", "Input search term", listOf(
            ActionParam("index", "number")
        )),
        ZellijAction("TogglePaneFrames", "Toggle pane frames visibility"),
        ZellijAction("MoveFocusOrTab", "Move focus to pane or tab", listOf(
            ActionParam("direction", "enum", listOf("Left", "Right"))
        )),
    )

    val BY_NAME: Map<String, ZellijAction> = ALL.associateBy { it.name }
}
