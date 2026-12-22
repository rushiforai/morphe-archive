package app.template.patches.liner

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.LINER_COMPATIBILITY
import app.template.patches.shared.getFreeRegisterProvider
import app.template.patches.shared.indexOfFirstInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Document
import org.w3c.dom.Element
import app.template.patches.shared.installPhaseAiRuntimeProvider

/**
 * Adds the long-press launcher shortcut opening Liner's Morphe settings. Liner's
 * settings screen is React Native inside MainActivity, so the shortcut is the
 * entry; no home-screen icon is added. The settings activity declares no theme
 * attribute, so it inherits Liner's own AppTheme (colors, day/night behavior).
 */
@Suppress("unused")
val linerMorpheSettingsPatch = patch(
    name = "Morphe settings",
    description = "Adds a long-press launcher shortcut opening Morphe Settings: telemetry and " +
        "ads controls plus patch information, styled with Liner's own theme. No home-screen " +
        "icon is added. Static compatibility changes remain built in; Liner server-side " +
        "subscriptions and quotas still apply.",
    default = true,
) {
    compatibleWith(LINER_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        linerMainActivityOnCreate.method.addInstructions(
            0,
            """
            invoke-static/range {p0 .. p0}, Lapp/template/extension/phaseai/liner/LinerHooks;->publishLauncherShortcut(Landroid/content/Context;)V
            """.trimIndent(),
        )
        // expo-quick-actions replaces the app's whole dynamic shortcut list, which would
        // wipe the Morphe shortcut published at onCreate. Re-publish right after the
        // module's own setDynamicShortcuts call so both survive. getContext() is private
        // in the DEX (R8), so the in-class call must use invoke-direct — invoke-virtual
        // fails ART verification and crashes the whole app at startup.
        val setShortcutsMethod = linerQuickActionsSetShortcuts.method
        val setCallIndex = setShortcutsMethod.indexOfFirstInstruction {
            val instruction = this as? ReferenceInstruction
            (instruction?.reference as? MethodReference)?.name == "setDynamicShortcuts"
        }
        if (setCallIndex < 0) {
            throw PatchException("Liner Morphe settings: could not find setDynamicShortcuts call")
        }
        val contextRegister = runCatching {
            setShortcutsMethod.getFreeRegisterProvider(setCallIndex, 1).getFreeRegister()
        }.getOrElse {
            // Fail open: keep expo's own shortcuts rather than risk a verifier failure.
            null
        }
        if (contextRegister != null) {
            setShortcutsMethod.addInstructions(
                setCallIndex + 1,
                """
                invoke-direct {p0}, Lexpo/modules/quickactions/ExpoQuickActionsModule;->getContext()Landroid/content/Context;
                move-result-object v$contextRegister
                invoke-static {v$contextRegister}, Lapp/template/extension/phaseai/liner/LinerHooks;->publishLauncherShortcut(Landroid/content/Context;)V
                """.trimIndent(),
            )
        }
        document("AndroidManifest.xml").use(::applyLinerSettingsManifest)
    }
}

internal val LINER_SETTINGS_ACTIVITY = "app.template.extension.phaseai.liner.LinerSettingsActivity"

internal fun applyLinerSettingsManifest(document: Document) {
    installPhaseAiRuntimeProvider(document)
    val application = document.getElementsByTagName("application").item(0)
    val exists = (0 until document.getElementsByTagName("activity").length)
        .map { document.getElementsByTagName("activity").item(it) }
        .any { it is Element && it.getAttribute("android:name") == LINER_SETTINGS_ACTIVITY }
    if (exists) return
    val activity = document.createElement("activity")
    activity.setAttribute("android:name", LINER_SETTINGS_ACTIVITY)
    activity.setAttribute("android:label", "Morphe Settings")
    activity.setAttribute("android:exported", "false")
    // No android:theme on purpose: the activity inherits Liner's AppTheme.
    application.appendChild(activity)
}
