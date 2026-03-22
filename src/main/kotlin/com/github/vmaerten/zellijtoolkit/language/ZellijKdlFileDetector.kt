package com.github.vmaerten.zellijtoolkit.language

import com.intellij.openapi.fileTypes.FileType
import com.intellij.openapi.fileTypes.FileTypeRegistry
import com.intellij.openapi.util.io.ByteSequence
import com.intellij.openapi.vfs.VirtualFile

class ZellijKdlFileDetector : FileTypeRegistry.FileTypeDetector {

    companion object {
        private val ZELLIJ_KEYWORDS = setOf(
            "keybinds", "themes", "plugins", "ui",
            "simplified_ui", "default_shell", "default_cwd", "default_layout",
            "default_mode", "mouse_mode", "pane_frames", "auto_layout",
            "session_serialization", "serialize_pane_viewport",
            "theme", "default_tab_template", "on_force_close",
            "copy_command", "copy_clipboard", "copy_on_select",
            "scrollback_editor", "mirror_session", "styled_underlines",
            "support_kitty_keyboard_protocol", "scrollback_lines_to_serialize",
            "SwitchToMode"
        )

        private val LAYOUT_KEYWORDS = setOf("layout", "pane", "tab", "plugin", "floating_panes")
    }

    override fun detect(file: VirtualFile, firstBytes: ByteSequence, firstCharsIfText: CharSequence?): FileType? {
        if (file.extension != "kdl") return null

        // Check file path for Zellij-related directories
        val path = file.path
        if (path.contains(".config/zellij/") || path.contains("/zellij/")) {
            return ZellijKdlFileType
        }

        // Check filename
        val name = file.name
        if (name == "config.kdl" || name == "layout.kdl") {
            return ZellijKdlFileType
        }

        // Check content
        val text = firstCharsIfText?.toString() ?: return null
        val lines = text.lines()

        // Check for marker comment in first 5 lines
        val firstLines = lines.take(5)
        for (line in firstLines) {
            val trimmed = line.trim()
            if (trimmed.startsWith("// zellij") || trimmed.startsWith("/* zellij")) {
                return ZellijKdlFileType
            }
        }

        // Check for Zellij-specific keywords (need 2+ matches)
        var keywordCount = 0
        for (line in lines) {
            val words = line.split(Regex("[\\s{}=;\"]+"))
            for (word in words) {
                if (word in ZELLIJ_KEYWORDS) {
                    keywordCount++
                    if (keywordCount >= 2) return ZellijKdlFileType
                }
            }
        }

        // Check for layout pattern
        if (lines.any { it.trimStart().startsWith("layout") && it.contains("{") }) {
            val hasLayoutKeyword = lines.any { line ->
                LAYOUT_KEYWORDS.any { kw -> line.contains(kw) }
            }
            if (hasLayoutKeyword) return ZellijKdlFileType
        }

        return null
    }

    override fun getDesiredContentPrefixLength(): Int = 4096

    override fun getVersion(): Int = 2
}
