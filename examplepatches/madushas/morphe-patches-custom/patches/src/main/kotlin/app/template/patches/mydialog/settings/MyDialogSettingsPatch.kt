package app.template.patches.mydialog.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.template.patches.mydialog.HOOKS
import app.template.patches.shared.Constants.MYDIALOG_COMPATIBILITY
import app.template.patches.shared.Constants.MYDIALOG_COMPATIBILITY_PROD
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import org.w3c.dom.Document
import org.w3c.dom.Element

internal const val SETTINGS_ACTIVITY = "app.template.extension.mydialog.MyDialogSettingsActivity"

/**
 * Installs the native Morphe settings surface and the app-start hook that makes runtime
 * switches readable. Individual feature patches stamp their own status entries, so the
 * page only shows switches that actually exist in this build (hushgram-style double gate).
 *
 * MyDialog's own settings screen is JavaScript (React Native), so there is no native
 * fragment to hook into and NO launcher alias is added — the no-launcher-icon rule
 * forbids a second home-screen icon (Runna set the same policy). The entry point is a
 * native "Morphe settings" row injected into the activity content view, anchored to the
 * settings page's stable "Device ID" marker and wearing MyDialog's own palette
 * (MyDialogEntry), re-synced from MainActivity.onResume.
 */
@Suppress("unused")
val myDialogSettingsPatch = patch(
    name = "Morphe settings",
    description = "Adds a native Morphe settings entry inside the app's settings page, with " +
        "runtime privacy switches, recovery, backup/restore and diagnostics. Static " +
        "compatibility changes remain built in.",
    default = true,
) {
    category("Settings")
    compatibleWith(MYDIALOG_COMPATIBILITY, MYDIALOG_COMPATIBILITY_PROD)
    extendWith("extensions/extension.mpe")

    execute {
        mutableClassDefBy("Lnet/omobio/dialogsc/MainApplication;")
            .methods.first { it.name == "onCreate" && it.parameterTypes.isEmpty() }
            .addInstructions(
                0,
                "invoke-static/range { p0 .. p0 }, $HOOKS->onApplicationCreate(Landroid/content/Context;)V",
            )

        // The in-app settings entry re-syncs on every MainActivity resume.
        val activity = mutableClassDefBy("Lnet/omobio/dialogsc/MainActivity;")
        val onResume = activity.methods.firstOrNull {
            it.name == "onResume" && it.parameterTypes.isEmpty()
        }
        if (onResume != null) {
            // 18.7.3 carries onResume (verified in the apktool tree) — prepend the hook.
            onResume.addInstructions(
                0,
                "invoke-static/range { p0 .. p0 }, $HOOKS->onActivityResume(Landroid/app/Activity;)V",
            )
        } else {
            // ReactActivity subclasses rarely override onResume — add the override.
            val hook = ImmutableMethod(
                "Lnet/omobio/dialogsc/MainActivity;",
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
                invoke-static/range { p0 .. p0 }, $HOOKS->onActivityResume(Landroid/app/Activity;)V
                return-void
                """.trimIndent(),
            )
            activity.methods.add(hook)
        }

        document("AndroidManifest.xml").use(::applySettingsManifest)
    }
}

/**
 * Declares the settings activity as non-exported: the ONLY entry is the in-app
 * "Morphe settings" row (no launcher alias — the user declined extra home-screen
 * icons; MyDialog's launch theme would also leak through an alias).
 */
internal fun applySettingsManifest(doc: Document) {
    val application = doc.getElementsByTagName("application").item(0) as Element

    val activity = doc.createElement("activity")
    activity.setAttribute("android:name", SETTINGS_ACTIVITY)
    activity.setAttribute("android:label", "Morphe settings")
    activity.setAttribute("android:exported", "false")
    // MyDialog is a light app; the platform light theme keeps the launch
    // transition consistent and MorpheSettingsActivity paints its own opaque
    // surface in MyDialog's palette on top of it.
    activity.setAttribute("android:theme", "@android:style/Theme.Material.Light.NoActionBar")
    application.appendChild(activity)
}
