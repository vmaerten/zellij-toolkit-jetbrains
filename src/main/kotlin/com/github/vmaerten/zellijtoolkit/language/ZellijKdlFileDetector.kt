package com.github.vmaerten.zellijtoolkit.language

import com.github.vmaerten.zellijtoolkit.data.ZellijLayoutElements
import com.github.vmaerten.zellijtoolkit.data.ZellijOptions
import com.intellij.openapi.fileTypes.FileType
import com.intellij.openapi.fileTypes.FileTypeRegistry
import com.intellij.openapi.util.io.ByteSequence
import com.intellij.openapi.vfs.VirtualFile

class ZellijKdlFileDetector : FileTypeRegistry.FileTypeDetector {

    companion object {
        private val ZELLIJ_KEYWORDS: Set<String> =
            ZellijOptions.BY_NAME.keys + ZellijOptions.TOP_LEVEL_BLOCKS + setOf("SwitchToMode")

        private val LAYOUT_KEYWORDS: Set<String> = ZellijLayoutElements.NAMES

        private val WORD_SPLIT_RE = Regex("[\\s{}=;\"]+")
    }

    override fun detect(file: VirtualFile, firstBytes: ByteSequence, firstCharsIfText: CharSequence?): FileType? {
        if (file.extension != "kdl") return null

        val path = file.path
        if (path.contains(".config/zellij/") || path.contains("/zellij/")) {
            return ZellijKdlFileType
        }

        val name = file.name
        if (name == "config.kdl" || name == "layout.kdl") {
            return ZellijKdlFileType
        }

        val text = firstCharsIfText?.toString() ?: return null
        val lines = text.lines()

        // Single pass over lines
        var keywordCount = 0
        var hasLayoutRoot = false
        var hasLayoutChild = false

        for ((index, line) in lines.withIndex()) {
            val trimmed = line.trim()

            // Marker comment in first 5 lines
            if (index < 5 && (trimmed.startsWith("// zellij") || trimmed.startsWith("/* zellij"))) {
                return ZellijKdlFileType
            }

            // Keyword scan
            val words = trimmed.split(WORD_SPLIT_RE)
            for (word in words) {
                if (word in ZELLIJ_KEYWORDS) {
                    keywordCount++
                    if (keywordCount >= 2) return ZellijKdlFileType
                }
            }

            // Layout pattern
            if (trimmed.startsWith("layout") && trimmed.contains("{")) hasLayoutRoot = true
            if (words.any { it in LAYOUT_KEYWORDS }) hasLayoutChild = true
        }

        if (hasLayoutRoot && hasLayoutChild) return ZellijKdlFileType

        return null
    }

    override fun getDesiredContentPrefixLength(): Int = 4096

    override fun getVersion(): Int = 3
}
