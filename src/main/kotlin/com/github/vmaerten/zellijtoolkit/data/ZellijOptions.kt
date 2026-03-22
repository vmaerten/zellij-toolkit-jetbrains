package com.github.vmaerten.zellijtoolkit.data

data class ZellijOption(
    val name: String,
    val type: String,
    val default: String? = null,
    val description: String,
    val validValues: List<String>? = null,
    val docUrl: String? = null
)

object ZellijOptions {
    private const val BASE = "https://zellij.dev/documentation/options"

    val ALL: List<ZellijOption> = listOf(
        // Core
        ZellijOption("on_force_close", "enum", "\"detach\"", "Action when force-closing a session", validValues = listOf("quit", "detach"), docUrl = "$BASE#on_force_close"),
        ZellijOption("simplified_ui", "boolean", "false", "Simplified UI without special fonts/arrow characters", docUrl = "$BASE#simplified_ui"),
        ZellijOption("default_shell", "path", null, "Path to the default shell", docUrl = "$BASE#default_shell"),
        ZellijOption("default_cwd", "path", null, "Default working directory for new panes", docUrl = "$BASE#default_cwd"),
        ZellijOption("default_layout", "string", "\"default\"", "Default layout to load on startup", docUrl = "$BASE#default_layout"),
        ZellijOption("default_mode", "enum", "\"normal\"", "Default keybinding mode", validValues = listOf("normal", "locked", "resize", "pane", "tab", "scroll", "enter_search", "search", "rename_tab", "rename_pane", "session", "move", "prompt", "tmux"), docUrl = "$BASE#default_mode"),
        ZellijOption("pane_frames", "boolean", "true", "Show pane frames around each pane", docUrl = "$BASE#pane_frames"),
        ZellijOption("theme", "string", null, "Name of the theme to use", docUrl = "$BASE#theme"),
        ZellijOption("mouse_mode", "boolean", "true", "Enable mouse support", docUrl = "$BASE#mouse_mode"),
        ZellijOption("scroll_buffer_size", "number", "10000", "Number of lines to keep in scroll buffer", docUrl = "$BASE#scroll_buffer_size"),
        ZellijOption("copy_command", "string", null, "Command to use for copying to clipboard", docUrl = "$BASE#copy_command"),
        ZellijOption("copy_clipboard", "enum", "\"system\"", "Which clipboard to copy to", validValues = listOf("system", "primary"), docUrl = "$BASE#copy_clipboard"),
        ZellijOption("copy_on_select", "boolean", "true", "Automatically copy text on selection", docUrl = "$BASE#copy_on_select"),
        ZellijOption("scrollback_editor", "path", null, "Editor to use for scrollback editing", docUrl = "$BASE#scrollback_editor"),
        ZellijOption("mirror_session", "boolean", "false", "Mirror the session to all connected clients", docUrl = "$BASE#mirror_session"),
        ZellijOption("layout_dir", "path", null, "Directory to search for layout files", docUrl = "$BASE#layout_dir"),
        ZellijOption("theme_dir", "path", null, "Directory to search for theme files", docUrl = "$BASE#theme_dir"),
        ZellijOption("env", "map", null, "Environment variables to set for panes", docUrl = "$BASE#env"),
        ZellijOption("auto_layout", "boolean", "true", "Automatically apply layouts to new tabs", docUrl = "$BASE#auto_layout"),
        ZellijOption("styled_underlines", "boolean", "true", "Enable styled/colored underlines", docUrl = "$BASE#styled_underlines"),
        ZellijOption("session_name", "string", null, "Name for this session", docUrl = "$BASE#session_name"),
        ZellijOption("attach_to_session", "boolean", "false", "Attach to an existing session if one exists", docUrl = "$BASE#attach_to_session"),
        ZellijOption("support_kitty_keyboard_protocol", "boolean", "false", "Support Kitty keyboard protocol", docUrl = "$BASE#support_kitty_keyboard_protocol"),

        // Serialization
        ZellijOption("session_serialization", "boolean", "true", "Serialize sessions for resurrection", docUrl = "$BASE#session_serialization"),
        ZellijOption("pane_viewport_serialization", "boolean", "false", "Serialize the visible pane viewport", docUrl = "$BASE#pane_viewport_serialization"),
        ZellijOption("scrollback_lines_to_serialize", "number", "10000", "Number of scrollback lines to serialize", docUrl = "$BASE#scrollback_lines_to_serialize"),
        ZellijOption("serialization_interval", "number", "60", "Interval in seconds between automatic session serializations", docUrl = "$BASE#serialization_interval"),
        ZellijOption("disable_session_metadata", "boolean", "false", "Disable session metadata persistence", docUrl = "$BASE#disable_session_metadata"),

        // UI sub-options (also valid at top level in some contexts)
        ZellijOption("rounded_corners", "boolean", "false", "Enable rounded corners for pane frames", docUrl = "$BASE#rounded_corners"),
        ZellijOption("hide_session_name", "boolean", "false", "Hide the session name from the status bar", docUrl = "$BASE#hide_session_name"),

        // Stacked resize
        ZellijOption("stacked_resize", "block", null, "Configure stacked pane resize behavior", docUrl = "$BASE#stacked_resize"),

        // Startup
        ZellijOption("show_startup_tips", "boolean", "true", "Show startup tips when Zellij starts", docUrl = "$BASE#show_startup_tips"),
        ZellijOption("show_release_notes", "boolean", "true", "Show release notes after update", docUrl = "$BASE#show_release_notes"),

        // Post command
        ZellijOption("post_command_discovery_hook", "string", null, "Command to run after command discovery", docUrl = "$BASE#post_command_discovery_hook"),

        // Web server
        ZellijOption("web_server", "boolean", "false", "Enable the web server", docUrl = "$BASE#web_server"),
        ZellijOption("web_server_ip", "string", "\"127.0.0.1\"", "IP address for the web server", docUrl = "$BASE#web_server_ip"),
        ZellijOption("web_server_port", "number", "8080", "Port for the web server", docUrl = "$BASE#web_server_port"),
        ZellijOption("web_server_cert", "path", null, "TLS certificate for web server", docUrl = "$BASE#web_server_cert"),
        ZellijOption("web_server_key", "path", null, "TLS private key for web server", docUrl = "$BASE#web_server_key"),
        ZellijOption("enforce_https_on_localhost", "boolean", "false", "Enforce HTTPS on localhost", docUrl = "$BASE#enforce_https_on_localhost"),
        ZellijOption("web_client", "string", null, "Web client configuration", docUrl = "$BASE#web_client"),

        // Mouse
        ZellijOption("advanced_mouse_actions", "boolean", "false", "Enable advanced mouse actions", docUrl = "$BASE#advanced_mouse_actions"),
    )

    /** Top-level block names that are not simple options */
    val TOP_LEVEL_BLOCKS = setOf("keybinds", "themes", "plugins", "load_plugins", "ui", "env")

    val BY_NAME: Map<String, ZellijOption> = ALL.associateBy { it.name }
}
