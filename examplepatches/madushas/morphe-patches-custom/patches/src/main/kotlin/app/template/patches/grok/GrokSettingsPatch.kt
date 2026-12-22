package app.template.patches.grok

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.Constants.GROK_COMPATIBILITY
import org.w3c.dom.Document
import org.w3c.dom.Element
import app.template.patches.shared.installPhaseAiRuntimeProvider

internal const val GROK_SETTINGS_ACTIVITY = "app.template.extension.phaseai.grok.GrokSettingsActivity"
private const val GROK_HOOKS = "Lapp/template/extension/phaseai/grok/GrokHooks;"
private const val GROK_MICROG_PERMISSIONS = "Lapp/template/extension/phaseai/PhaseAiMicrogPermissions;"

/** Installs Grok's runtime initialization and launcher-shortcut settings entry. */
@Suppress("unused")
val grokSettingsPatch = patch(
    name = "Morphe settings",
    description = "Adds a long-press launcher shortcut opening Morphe Settings, with runtime feature " +
        "flags, telemetry controls, quick setups, pause/safe mode, backup/restore and diagnostics. " +
        "No home-screen icon is added. Static compatibility changes remain built in; no " +
        "subscriptions or quotas are changed.",
    default = true,
) {
    compatibleWith(GROK_COMPATIBILITY)
    dependsOn(grokRuntimePatch)

    execute {
        grokApplicationOnCreate.method.instrumentGrokApplication()
        // Grok replaces the whole dynamic-shortcut list with its own entries,
        // which wipes the Morphe shortcut published at application start;
        // republish ours right after his list is set.
        grokShortcutPublisher.method.addInstructions(
            0,
            """
            invoke-static/range {p0 .. p0}, $GROK_HOOKS->republishShortcutAfter(Landroid/content/Context;)V
            """.trimIndent(),
        )
        document("AndroidManifest.xml").use(::applyGrokSettingsManifest)
        enableGrokStatus("settings")
    }
}

internal fun MutableMethod.instrumentGrokApplication() {
    // GrokApplication.onCreate reuses p0 for another object. Run before any original
    // instruction, while p0 is still the Application/Context, not before returns.
    addInstructions(
        0,
        "invoke-static/range {p0 .. p0}, $GROK_HOOKS->onApplicationCreate(Landroid/content/Context;)V",
    )
}

internal fun MutableMethod.instrumentGrokMainActivity() {
    // Keep the call at entry: onCreate may reuse p0 for its own state later.
    addInstructions(
        0,
        "invoke-static/range {p0 .. p0}, $GROK_MICROG_PERMISSIONS->onCreate(Landroid/app/Activity;)V",
    )
}

internal fun applyGrokSettingsManifest(document: Document) {
    installPhaseAiRuntimeProvider(document)
    val application = document.getElementsByTagName("application").item(0) as Element

    // Remove any previous launcher icon for the settings screen: the entry is the
    // long-press launcher shortcut now, not a home-screen icon.
    val existing = application.getElementsByTagName("*")
    for (i in existing.length - 1 downTo 0) {
        val element = existing.item(i) as? Element ?: continue
        val name = element.getAttribute("android:name")
        if ((element.tagName == "activity" && name == GROK_SETTINGS_ACTIVITY) ||
            (element.tagName == "activity-alias" && name == "phase.ai.settings")
        ) {
            application.removeChild(element)
        }
    }

    val activity = document.createElement("activity")
    activity.setAttribute("android:name", GROK_SETTINGS_ACTIVITY)
    activity.setAttribute("android:label", "Morphe Settings")
    activity.setAttribute("android:exported", "false")
    application.appendChild(activity)
}
