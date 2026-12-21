package app.template.patches.runna.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.template.patches.runna.shared.Constants.COMPATIBILITY_RUNNA
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val SETTINGS_ACTIVITY = "app.template.extension.runna.RunnaSettingsActivity"
private const val APPEARANCE_ACTIVITY = "app.template.extension.runna.RunnaAppearanceActivity"

/**
 * Installs the native Morphe settings surface and the app-start hook that makes runtime
 * switches readable. Individual feature patches stamp their own status entries, so the
 * page only shows switches that actually exist in this build (hushgram-style double gate).
 *
 * Runna's own settings screen is JavaScript, so there is no native fragment to hook into:
 * the entry point is a launcher activity-alias — "Morphe settings" appears as its own
 * home-screen icon next to Runna, exported but pointing at a non-exported activity.
 */
@Suppress("unused")
val runnaSettingsPatch = patch(
    name = "Morphe settings",
    description = "Adds a native Morphe settings entry (own launcher icon) with runtime " +
        "privacy switches, recovery, backup/restore and diagnostics. Static compatibility " +
        "changes remain built in.",
    default = true,
) {
    category("Settings")
    compatibleWith(COMPATIBILITY_RUNNA)
    extendWith("extensions/extension.mpe")

    execute {
        mutableClassDefBy("Lcom/runbuddyapp/MainApplication;")
            .methods.first { it.name == "onCreate" && it.parameterTypes.isEmpty() }
            .addInstructions(
                0,
                "invoke-static/range { p0 .. p0 }, $RUNNA_HOOKS->onApplicationCreate(Landroid/content/Context;)V",
            )

        // The profile-page entry row re-syncs on every MainActivity resume.
        val activity = mutableClassDefBy("Lcom/runbuddyapp/MainActivity;")
        val onResume = activity.methods.firstOrNull {
            it.name == "onResume" && it.parameterTypes.isEmpty()
        }
        if (onResume != null) {
            onResume.addInstructions(
                0,
                "invoke-static/range { p0 .. p0 }, $RUNNA_HOOKS->onActivityResume(Landroid/app/Activity;)V",
            )
        } else {
            // ReactActivity subclasses rarely override onResume — add the override.
            val hook = ImmutableMethod(
                "Lcom/runbuddyapp/MainActivity;",
                "onResume",
                emptyList(),
                "V",
                AccessFlags.PUBLIC.value,
                emptySet(),
                emptySet(),
                ImmutableMethodImplementation(1, emptyList(), emptyList(), emptyList()),
            ).toMutable()
            hook.addInstructions(
                0,
                """
                invoke-super {p0}, Lcom/facebook/react/ReactActivity;->onResume()V
                invoke-static/range { p0 .. p0 }, $RUNNA_HOOKS->onActivityResume(Landroid/app/Activity;)V
                return-void
                """.trimIndent(),
            )
            activity.methods.add(hook)
        }

        document("AndroidManifest.xml").use(::applySettingsManifest)
    }
}

internal fun applySettingsManifest(doc: Document) {
    val application = doc.getElementsByTagName("application").item(0) as Element

    // Exported so the dynamic "Morphe settings" launcher shortcut can target
    // it from the launcher process; no launcher icon/alias is added, so it
    // stays reachable only by long-pressing the app icon (and the profile FAB).
    val activity = doc.createElement("activity")
    activity.setAttribute("android:name", SETTINGS_ACTIVITY)
    activity.setAttribute("android:label", "Morphe settings")
    activity.setAttribute("android:exported", "true")
    // The app theme paints the Runna launch logo as the window background; the
    // settings screen is a plain dark surface, so it uses the platform dark
    // theme and paints its own opaque background.
    activity.setAttribute("android:theme", "@android:style/Theme.Material.NoActionBar")
    application.appendChild(activity)

    // The palette screen is opened from the settings page itself, so it only
    // needs a declaration — no entry point of its own.
    val appearance = doc.createElement("activity")
    appearance.setAttribute("android:name", APPEARANCE_ACTIVITY)
    appearance.setAttribute("android:exported", "false")
    appearance.setAttribute("android:theme", "@android:style/Theme.Material.NoActionBar")
    application.appendChild(appearance)
}
