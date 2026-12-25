package io.github.forsigh.waze

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import io.github.forsigh.waze.WazeConstants.COMPATIBILITY_WAZE
import org.w3c.dom.Element

private const val SETTINGS_ACTIVITY =
    "io.github.forsigh.waze.extension.audioapps.settings.ForsighSettingsActivity"
private const val THEME_PICKER =
    "io.github.forsigh.waze.extension.audioapps.settings.MapThemePickerActivity"
private const val RUNTIME_SCREEN =
    "io.github.forsigh.waze.extension.audioapps.settings.RuntimePatchesActivity"
private const val SETTINGS_BAR = "Lio/github/forsigh/waze/extension/audioapps/settings/SettingsBar;"
private const val SETTINGS_HOST = "Lcom/waze/settings/SettingsNavHostFragment;"
private const val SETTINGS_ENTRY = "Lio/github/forsigh/waze/extension/audioapps/settings/SettingsEntry;"

/** Declares the settings activity so the row (and adb, while this is a dev build) can open it. */
@Suppress("unused")
private val forsighSettingsManifestPatch = resourcePatch(
    name = null,
    description = "Declares the Forsigh Waze Settings activity.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WAZE)

    execute {
        val theme = screenTheme() // translucent: Waze stays in the foreground under our pages
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element
            for (screen in listOf(SETTINGS_ACTIVITY, THEME_PICKER, RUNTIME_SCREEN)) {
                application.appendChild(document.createElement("activity").apply {
                    setAttribute("android:name", screen)
                    // Not exported: only the rows inside Waze open these. No other app needs them.
                    setAttribute("android:exported", "false")
                    setAttribute("android:label", "Forsigh Waze Settings")
                    setAttribute("android:theme", theme)
                })
            }
            // The panel names the bundle it is running in instead of hardcoding a version that goes
            // stale the moment this is released.
            application.appendChild(document.createElement("meta-data").apply {
                setAttribute("android:name", "io.github.forsigh.bundle_version")
                setAttribute("android:value", PatchesVersion.VALUE)
            })
            patchLog("forsighSettingsPatch: settings activity declared")
        }
    }
}

/**
 * Puts a "Forsigh Patches" entry in Waze's own settings page.
 *
 * On 5.29 the entry is one of Waze's settings nodes, added to the main page right below Voice & sound
 * ([SETTINGS_ENTRY]), so Waze draws it like its own rows. On 5.28 the settings screen is a fragment
 * whose view gets a row inserted by [SETTINGS_BAR].
 */
@Suppress("unused")
val forsighSettingsPatch = bytecodePatch(
    name = "Forsigh Waze Settings",
    description = "Adds the Forsigh Patches menu to Waze's own Settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WAZE)

    extendWith("extensions/waze/audio-apps.mpe")

    dependsOn(forsighSettingsManifestPatch)

    execute {
    markPresent("forsigh-waze-settings")
        // Hand the store a Context once, early: the switches are read from static, contextless code.
        ApplicationOnCreateFingerprint.method.addInstructions(
            0,
            "invoke-static {p0}, Lio/github/forsigh/waze/extension/audioapps/settings/ForsighSettings;->init(Landroid/content/Context;)V",
        )
        patchLog("forsighSettingsPatch: settings store initialised from Application.onCreate")

        if (hasPartnerModel529()) {
            // 5.29 never instantiates SettingsNavHostFragment: the entry is a node of Waze's settings
            // tree instead, drawn and scrolled by Waze like Voice & sound above it.
            val entry = mutableClassDefBy(SETTINGS_ENTRY)
            writePageStub(entry, "FORSIGH_PATCHES")
            writeNodeIdStub(entry)
            hookGroupRows(SETTINGS_ENTRY)
            hookNodeView(SETTINGS_ENTRY)
            patchLog("forsighSettingsPatch: Forsigh Patches entry added below Settings > Voice & sound")
        } else {
            val host = mutableClassDefBy(SETTINGS_HOST)
            val onViewCreated = host.methods.firstOrNull { method ->
                method.name == "onViewCreated" &&
                    method.parameterTypes.map(CharSequence::toString) ==
                    listOf("Landroid/view/View;", "Landroid/os/Bundle;")
            } ?: throw PatchException(
                "forsighSettingsPatch: SettingsNavHostFragment.onViewCreated(View, Bundle) is missing - " +
                    "refusing to ship a settings row that would never appear"
            )

            // p1 is the settings screen's root view: the row goes in while that screen exists and is
            // removed when the view detaches.
            onViewCreated.addInstructions(
                0,
                "invoke-static {p1}, $SETTINGS_BAR->attachFromView(Landroid/view/View;)V",
            )
            patchLog("forsighSettingsPatch: settings row hooked on SettingsNavHostFragment.onViewCreated")

            // Older targets: the activity watcher puts the row next to the drawer's Settings entry.
            ApplicationOnCreateFingerprint.method.addInstructions(
                0,
                "invoke-static {p0}, $SETTINGS_BAR->watchActivities(Landroid/app/Application;)V",
            )
            patchLog("forsighSettingsPatch: activity watcher registered from Application.onCreate")
        }
    }

    // Runs after every patch has executed: by then each one has marked itself present, and the list
    // is written once into ConfigManager so the screen can grey out what this APK does not contain.
    finalize {
        val ids = Presence.ids.sorted()
        val manager = mutableClassDefBy("Lcom/waze/ConfigManager;")
        if (manager.methods.none { it.name == "uaPresent" }) {
            val present = MutableMethod(
                ImmutableMethod(
                    "Lcom/waze/ConfigManager;", "uaPresent", emptyList(), "Ljava/lang/String;",
                    AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                    emptySet(), emptySet(),
                    ImmutableMethodImplementation(1, emptyList(), emptyList(), emptyList()),
                ),
            )
            present.addInstructions(0, "const-string v0, \"${ids.joinToString(",")}\"\nreturn-object v0")
            manager.methods.add(present)
        }
        patchLog("forsighSettingsPatch: ${ids.size} patch(es) marked present")
    }
}
