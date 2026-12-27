package tw.pamogug.manager.settings

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import tw.pamogug.core.SettingsContract
import tw.pamogug.core.SpeedingSound
import tw.pamogug.core.VehicleClass
import androidx.core.content.edit
import androidx.core.net.toUri

data class ManagerSettings(
    val vehicle: VehicleClass = VehicleClass.ORDINARY,
    val speedCameras: Boolean = false,
    val techEnforcement: Boolean = false,
    val speedingSound: SpeedingSound = SpeedingSound.DEFAULT,
) {
    /** The rows the patched Maps reads, see [SettingsContract]. */
    fun rows(): List<Pair<String, String>> = listOf(
        SettingsContract.KEY_VEHICLE_CLASS to vehicle.wire,
        SettingsContract.KEY_SPEED_CAMERAS to speedCameras.toString(),
        SettingsContract.KEY_TECH_ENFORCEMENT to techEnforcement.toString(),
        SettingsContract.KEY_SPEEDING_SOUND to speedingSound.wire,
    )
}

class SettingsStore(private val context: Context) {
    private val saved = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
    private val current = MutableStateFlow(
        ManagerSettings(
            VehicleClass.of(saved.getString(SettingsContract.KEY_VEHICLE_CLASS, null)),
            saved.getBoolean(SettingsContract.KEY_SPEED_CAMERAS, false),
            saved.getBoolean(SettingsContract.KEY_TECH_ENFORCEMENT, false),
            SpeedingSound.of(saved.getString(SettingsContract.KEY_SPEEDING_SOUND, null)),
        ),
    )
    val settings: StateFlow<ManagerSettings> = current.asStateFlow()

    fun set(new: ManagerSettings) {
        if (new == current.value) return
        // Written before anyone is told, so that a reader never gets the old value.
        saved.edit(commit = true) {
            putString(SettingsContract.KEY_VEHICLE_CLASS, new.vehicle.wire)
            putBoolean(SettingsContract.KEY_SPEED_CAMERAS, new.speedCameras)
            putBoolean(SettingsContract.KEY_TECH_ENFORCEMENT, new.techEnforcement)
            putString(SettingsContract.KEY_SPEEDING_SOUND, new.speedingSound.wire)
        }
        current.value = new
        context.contentResolver.notifyChange(SettingsContract.URI.toUri(), null)
    }
}
