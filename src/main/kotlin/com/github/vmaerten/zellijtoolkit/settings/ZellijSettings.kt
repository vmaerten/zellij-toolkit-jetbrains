package com.github.vmaerten.zellijtoolkit.settings

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage

@Service(Service.Level.APP)
@State(
    name = "ZellijToolkitSettings",
    storages = [Storage("zellijToolkit.xml")]
)
class ZellijSettings : PersistentStateComponent<ZellijSettings.SettingsState> {

    data class SettingsState(
        var zellijBinaryPath: String = "zellij",
        var enableValidation: Boolean = true,
        var enableColorDecorators: Boolean = true
    )

    private var myState = SettingsState()

    override fun getState(): SettingsState = myState

    override fun loadState(state: SettingsState) {
        myState = state
    }

    companion object {
        fun getInstance(): ZellijSettings =
            ApplicationManager.getApplication().getService(ZellijSettings::class.java)
    }
}
