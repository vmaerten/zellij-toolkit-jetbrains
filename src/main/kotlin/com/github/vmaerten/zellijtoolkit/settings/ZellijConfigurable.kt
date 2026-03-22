package com.github.vmaerten.zellijtoolkit.settings

import com.intellij.openapi.options.BoundConfigurable
import com.intellij.openapi.ui.DialogPanel
import com.intellij.ui.dsl.builder.bindSelected
import com.intellij.ui.dsl.builder.bindText
import com.intellij.ui.dsl.builder.panel

class ZellijConfigurable : BoundConfigurable("Zellij Toolkit") {

    private val settings = ZellijSettings.getInstance()

    override fun createPanel(): DialogPanel = panel {
        group("General") {
            row("Zellij binary path:") {
                textField()
                    .bindText(settings.state::zellijBinaryPath)
                    .comment("Path to the Zellij binary executable")
            }
        }
        group("Editor") {
            row {
                checkBox("Enable validation")
                    .bindSelected(settings.state::enableValidation)
                    .comment("Show real-time validation errors in Zellij config files")
            }
            row {
                checkBox("Enable color decorators")
                    .bindSelected(settings.state::enableColorDecorators)
                    .comment("Show inline color previews for hex colors in theme blocks")
            }
        }
    }
}
