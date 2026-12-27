package app.darkbyte.patches.samsungcapture

import app.darkbyte.patches.shared.Constants.SAMSUNG_CAPTURE_COMPATIBILITY
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.decode
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

private const val SETTINGS_FRAGMENT = "Lcom/samsung/android/app/settings/SettingsFragment;"
private const val HELPER = "Lapp/darkbyte/samsungcapture/EntireScreenOnly;"

private val entireScreenOnlyLogicPatch = patch(
    description = "Adds the switch to settings_menu.xml and wires EntireScreenOnly.setup in SettingsFragment.onCreate.",
) {
    dependsOn(enableNonOneUiPatch)
    extendWith(SAMSUNG_CAPTURE_EXTENSION)

    execute {
        decode("res/xml/settings_menu.xml")
        document("res/xml/settings_menu.xml").use { xml ->
            val switches = xml.getElementsByTagName("androidx.preference.SwitchPreferenceCompat").let { list ->
                (0 until list.length).map { list.item(it) as Element }
            }
            val showTaps = switches.firstOrNull { it.getAttribute("android:key") == "key_show_taps_and_touches" }
                ?: throw PatchException("key_show_taps_and_touches not found in settings_menu.xml")

            val entireScreen = xml.createElement("androidx.preference.SwitchPreferenceCompat").apply {
                setAttribute("android:key", "key_entire_screen_only")
                setAttribute("android:title", "Disable share one app")
                setAttribute("android:summary", "Disable 'Share one app' option to set 'Share entire screen' default.")
                setAttribute("android:defaultValue", "true")
            }
            showTaps.parentNode.insertBefore(entireScreen, showTaps.nextSibling)
        }

        val settingsClass = mutableClassDefByOrNull(SETTINGS_FRAGMENT)
            ?: throw PatchException("$SETTINGS_FRAGMENT not found")
        val onCreate = settingsClass.methods.firstOrNull {
            it.name == "onCreate" && it.parameterTypes == listOf("Landroid/os/Bundle;")
        } ?: throw PatchException("SettingsFragment.onCreate(Bundle) not found")

        val addPrefsIndex = onCreate.implementation!!.instructions.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "addPreferencesFromResource"
        }
        if (addPrefsIndex < 0) {
            throw PatchException("SettingsFragment.onCreate no longer calls addPreferencesFromResource")
        }
        onCreate.addInstruction(addPrefsIndex + 1, "invoke-static/range { p0 .. p0 }, $HELPER->setup(Ljava/lang/Object;)V")
    }
}

@Suppress("unused")
val entireScreenOnlyPatch = patch(
    name = "Disable share one app toggle",
    description = "Adds a toggle to disable Android default picker's 'Share one app' option to set 'Share entire screen' option as a default.",
    default = true,
) {
    compatibleWith(SAMSUNG_CAPTURE_COMPATIBILITY)
    dependsOn(entireScreenOnlyLogicPatch)
    extendWith(SAMSUNG_CAPTURE_EXTENSION)
}