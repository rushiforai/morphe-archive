package dev.jason.gboardpatches.patches.gboard.features.fullkeyboardsetting

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.shared.childElements
import dev.jason.gboardpatches.patches.gboard.shared.gboardCompatibility18_8_3
import org.w3c.dom.Element

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
private const val PK_FLAG_OFF = "enable_pk_simulator=false"
private const val PK_FLAG_ON = "enable_pk_simulator=true"

/**
 * Gboard's own "Show full physical keyboard keys" switch (Esc, Tab, Ctrl, arrows), ported from
 * bin0culars/bin0culars-patches.
 *
 * The 18.8.3 gate is two-sided, and both sides read the same flag expression:
 *
 * 1. `res/xml/setting_preferences.xml` (loaded by `PreferencesSettingsFragment`) declares the
 *    switch as a `SwitchPreferenceCompat` titled "Show accessibility layout", keyed by the
 *    `enable_pk_simulator_setting` string resource and tagged
 *    `<extra android:name="hide_if_flag_is_false" android:value="enable_pk_simulator=false" />`.
 *    The settings framework parses that value with `Lomk.n` -> `Lomk.r`, which splits on `=` and
 *    registers the flag through `Lomq.s("enable_pk_simulator", false)`, then hides the preference
 *    when the value is false.
 * 2. `Lqvr.<clinit>` registers the same flag from the `res/values/strings.xml` entry whose text is
 *    `enable_pk_simulator=false`, and its `Lqvr.a(Context)` result drives the keyboard layout XMLs
 *    (`<if enable_pk_simulator="true">`), the PK keyboard group, and
 *    `PkSimulatorSettingVisibilityModule`.
 *
 * Flipping only the string would leave the switch hidden whenever the settings framework registers
 * the flag first; flipping only the XML extra would expose the switch but keep the flag false for
 * the layout conditions. This patch flips both, which is why the option shows up. It does not turn
 * the feature on: `enable_pk_simulator_setting` defaults to `@bool/0x7f050060` (false), so the user
 * still has to enable the switch before the extended PK layout is used.
 */
internal val gboardFullKeyboardLayoutSettingResourcePatch = resourcePatch(
    description = "Show Gboard's full physical-keyboard layout option (Esc, Tab, Ctrl, arrows).",
) {
    compatibleWith(gboardCompatibility18_8_3())

    execute {
        var stringsUpdated = 0
        document("res/values/strings.xml").use { strings ->
            strings.documentElement.childElements("string").forEach { element ->
                if (element.textContent.trim() == PK_FLAG_OFF) {
                    element.textContent = PK_FLAG_ON
                    stringsUpdated++
                }
            }
        }

        decode("res/xml*")
        val xmlDir = get("res/xml")
        if (xmlDir.isDirectory) {
            xmlDir.walkTopDown().filter { file -> file.isFile && file.extension == "xml" }.forEach { file ->
                document(file.absolutePath).use { xml ->
                    if (xml.documentElement?.tagName == "PreferenceScreen") {
                        val extras = xml.getElementsByTagName("extra")
                        for (index in 0 until extras.length) {
                            val extra = extras.item(index) as? Element ?: continue
                            if (extra.getAttributeNS(ANDROID_NS, "name") == "hide_if_flag_is_false" &&
                                extra.getAttributeNS(ANDROID_NS, "value") == PK_FLAG_OFF
                            ) {
                                extra.setAttributeNS(ANDROID_NS, "android:value", PK_FLAG_ON)
                            }
                        }
                    }
                }
            }
        }

        if (stringsUpdated == 0) {
            throw PatchException(
                "Full keyboard option: res/values/strings.xml has no $PK_FLAG_OFF entry, so the " +
                    "switch cannot be exposed on this build.",
            )
        }
    }
}
