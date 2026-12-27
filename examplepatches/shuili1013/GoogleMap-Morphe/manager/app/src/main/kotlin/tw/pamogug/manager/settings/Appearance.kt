package tw.pamogug.manager.settings

import android.app.UiModeManager
import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class Theme(val mode: Int) {
    SYSTEM(UiModeManager.MODE_NIGHT_AUTO), LIGHT(UiModeManager.MODE_NIGHT_NO), DARK(UiModeManager.MODE_NIGHT_YES)
}

data class Appearance(val theme: Theme = Theme.SYSTEM, val dynamicColour: Boolean = false)

/** How this app looks. Of no concern to Maps, so it is kept apart from [SettingsStore]. */
class AppearanceStore(private val context: Context) {
    private val saved = context.getSharedPreferences("appearance", Context.MODE_PRIVATE)
    private val current = MutableStateFlow(
        Appearance(Theme.entries.find { it.name == saved.getString(THEME, null) } ?: Theme.SYSTEM, saved.getBoolean(DYNAMIC, false)),
    )
    val appearance: StateFlow<Appearance> = current.asStateFlow()

    fun set(new: Appearance) {
        val old = current.value
        if (new == old) return
        saved.edit { putString(THEME, new.theme.name).putBoolean(DYNAMIC, new.dynamicColour) }
        current.value = new
        // Android remembers it too and starts the app in it, so nothing flashes in the other one.
        if (new.theme != old.theme) context.getSystemService(UiModeManager::class.java).setApplicationNightMode(new.theme.mode)
    }

    private companion object {
        const val THEME = "theme"
        const val DYNAMIC = "dynamic_colour"
    }
}
