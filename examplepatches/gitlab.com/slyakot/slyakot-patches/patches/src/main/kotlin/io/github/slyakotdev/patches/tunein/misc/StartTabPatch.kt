package io.github.slyakotdev.patches.tunein.misc

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import io.github.slyakotdev.patches.tunein.shared.Constants.COMPATIBILITY_TUNEIN

@Suppress("unused")
val startTabPatch = patch(
    name = "Start tab",
    description = "Adds a \"Start tab\" option to Settings → Patch settings that opens TuneIn on " +
        "Library, Radio or Search instead of Home.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TUNEIN)

    dependsOn(patchSettingsPatch)

    execute {
        // The values are the suffixes of TuneIn's menu_navigation_* ids (see TuneInSettings).
        resourceFile("res/values/arrays.xml").apply {
            val xml = readText()
            check("</resources>" in xml) { "Could not locate the end of arrays.xml" }
            writeText(
                xml.replace(
                    "</resources>",
                    """    <string-array name="slyakot_start_tab_names">
        <item>Home</item>
        <item>Library</item>
        <item>Radio</item>
        <item>Search</item>
    </string-array>
    <string-array name="slyakot_start_tab_values">
        <item>home</item>
        <item>library</item>
        <item>mapview</item>
        <item>search</item>
    </string-array>
</resources>""",
                ),
            )
        }
        addPatchRow(
            tag = "ListPreference",
            setting = PatchSetting.START_TAB,
            title = "Start tab",
            summary = "TuneIn opens on: %s",
            extraAttributes = "android:entries=\"@array/slyakot_start_tab_names\" " +
                "android:entryValues=\"@array/slyakot_start_tab_values\" android:defaultValue=\"home\"",
        )
    }
}
