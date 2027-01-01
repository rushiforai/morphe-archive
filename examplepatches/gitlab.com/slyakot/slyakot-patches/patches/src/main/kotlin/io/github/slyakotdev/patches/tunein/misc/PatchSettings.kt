package io.github.slyakotdev.patches.tunein.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile

private const val PREFERENCES_XML = "res/xml/preferences.xml"
private const val SECTION_KEY = "slyakot_patch_settings"

/**
 * Internal patch: starts the runtime behind the "Patch settings" section of TuneIn's
 * Settings screen. Patches with a switch depend on it and call [addPatchSwitch].
 */
internal val patchSettingsPatch = patch(
    description = "Adds a \"Patch settings\" section to TuneIn's Settings screen.",
) {
    // On 43.0.1 this rebuilds TuneInApplication.onCreate(), so it has to run first.
    dependsOn(pairIpStripPatch)

    execute {
        mutableClassDefBy("Ltunein/library/common/TuneInApplication;")
            .methods.single { it.name == "onCreate" && it.parameterTypes.isEmpty() }
            .addInstructions(
                0,
                "invoke-static {p0}, Lio/github/slyakotdev/extension/tunein/TuneInSettings;->install(Landroid/app/Application;)V",
            )
    }
}

/** Position of each row in the "Patch settings" section, whatever order the patches run in. */
internal enum class PatchSetting(val key: String) {
    TRUE_BLACK("slyakot_true_black_oled"),
    START_TAB("slyakot_start_tab"),
    HIDDEN_HOME_ROWS("slyakot_hidden_home_rows"),
    KEEP_SCREEN_ON("slyakot_keep_screen_on"),
    SLEEP_TIMER_FADE("slyakot_sleep_timer_fade"),
    DEVELOPER("slyakot_developer_settings"),
}

/** Adds a switch to the "Patch settings" section. */
internal fun addPatchSwitch(
    setting: PatchSetting,
    title: String,
    summary: String,
    defaultValue: Boolean,
) = addPatchRow("SwitchPreferenceCompat", setting, title, summary, "android:defaultValue=\"$defaultValue\"")

/**
 * Adds a row to the "Patch settings" section, creating the section after TuneIn's General
 * section if needed. TuneIn's preference screen saves the value under the setting's key.
 */
internal fun addPatchRow(
    tag: String,
    setting: PatchSetting,
    title: String,
    summary: String,
    extraAttributes: String,
) {
    val file = resourceFile(PREFERENCES_XML)
    var xml = file.readText()

    if (SECTION_KEY !in xml) {
        val generalEnd = xml.indexOf("</PreferenceCategory>")
        check(generalEnd >= 0) { "Could not locate the General section in $PREFERENCES_XML" }
        val insertAt = generalEnd + "</PreferenceCategory>".length
        xml = xml.substring(0, insertAt) +
            """
    <PreferenceCategory android:layout="@layout/preferences_category_title" android:title="Patch settings" android:key="$SECTION_KEY">
    </PreferenceCategory>""" +
            xml.substring(insertAt)
    }

    val sectionEnd = xml.indexOf("</PreferenceCategory>", xml.indexOf(SECTION_KEY))
    val row = "    <$tag android:layout=\"@layout/preferences_custom_layout\" " +
        "android:title=\"$title\" android:key=\"${setting.key}\" android:summary=\"$summary\" " +
        "android:order=\"${setting.ordinal}\" $extraAttributes />\n    "
    file.writeText(xml.substring(0, sectionEnd) + row + xml.substring(sectionEnd))
}
