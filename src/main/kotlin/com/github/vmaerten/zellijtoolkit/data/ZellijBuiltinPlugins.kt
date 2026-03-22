package com.github.vmaerten.zellijtoolkit.data

data class BuiltinPlugin(
    val name: String,
    val location: String,
    val description: String
)

object ZellijBuiltinPlugins {
    val ALL: List<BuiltinPlugin> = listOf(
        BuiltinPlugin("tab-bar", "zellij:tab-bar", "Tab bar showing open tabs"),
        BuiltinPlugin("status-bar", "zellij:status-bar", "Status bar showing keybinding hints"),
        BuiltinPlugin("strider", "zellij:strider", "File manager / tree explorer"),
        BuiltinPlugin("compact-bar", "zellij:compact-bar", "Compact combined tab and status bar"),
        BuiltinPlugin("session-manager", "zellij:session-manager", "Session management UI"),
        BuiltinPlugin("welcome-screen", "zellij:welcome-screen", "Welcome screen shown on first launch"),
        BuiltinPlugin("filepicker", "zellij:filepicker", "File picker dialog"),
        BuiltinPlugin("plugin-manager", "zellij:plugin-manager", "Plugin management UI"),
        BuiltinPlugin("about", "zellij:about", "About screen with version info"),
        BuiltinPlugin("configuration", "zellij:configuration", "Configuration editor UI")
    )

    val BY_NAME: Map<String, BuiltinPlugin> = ALL.associateBy { it.name }
    val LOCATIONS: Set<String> = ALL.map { it.location }.toSet()
}
