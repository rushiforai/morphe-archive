package dev.zioyre.ramblercustomendpoint.patches

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.ramblerVoiceTyping
import dev.jason.gboardpatches.patches.gboard.shared.gboardCompatibility18_8Release
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesExtensionCarrierPatch

/**
 * Registers the settings Activity and the "Custom endpoint" row in Gboard's voice settings.
 *
 * The Rambler screen is tried first because that is where 18.8.1 moved the Rambler options to.
 */
internal val ramblerCustomEndpointResourcePatch = resourcePatch(
    description = "Register the Custom Endpoint settings Activity and inject its entry into the Rambler / Voice typing settings.",
) {
    compatibleWith(gboardCompatibility18_8Release())

    execute {
        document("AndroidManifest.xml").use(ResourceInjection::registerSettingsActivity)
        document("res/values/strings.xml").use { ResourceInjection.ensureStrings(it) }

        // 18.8.1 ships several voice settings screens; adding the row to each one would show the
        // same switch in more than one place, so it goes into the first screen this build has.
        val screen = CANDIDATE_SETTINGS_XMLS.firstOrNull { get(it).isFile }
            ?: throw PatchException("Could not locate Gboard voice settings XML ${CANDIDATE_SETTINGS_XMLS.joinToString()}")
        document(screen).use(ResourceInjection::injectJetsonVoiceEntry)
    }
}

@Suppress("unused")
val ramblerCustomEndpointPatch = bytecodePatch(
    name = "Rambler Custom Endpoint",
    description = "Points Rambler at your own speech server instead of Google's: with the switch " +
        "on, the mic key and Spacebar long-press stream audio to a Protocol v1 STT + LLM / Voxtral " +
        "gateway you host, check its health first, and show its transcript and errors in an overlay. " +
        "Off until you set the endpoint. Port of Zioyre's gboard-rambler-custom-endpoint. Requires " +
        "Rambler voice typing.",
    default = true,
) {
    compatibleWith(gboardCompatibility18_8Release())
    dependsOn(ramblerVoiceTyping, gboardPatchesExtensionCarrierPatch, ramblerCustomEndpointResourcePatch)

    execute {
        val targets = DynamicResolver.resolveAll(PatchContextClassIndex(this))
        applyHooks(targets)
        Hooks.rewriteConfigClinit(mutableClassDefBy(CONFIG_TYPE), Hooks.configValues(targets))
    }
}

/** Installs all hooks for already-resolved targets (shared by the patch and unit tests). */
internal fun applyHooks(targets: ResolvedTargets) {
    val a = targets.agentic
    if (!Hooks.isHooked(a.triggerMethod)) Hooks.installTriggerHook(a.triggerMethod)
    if (!Hooks.isHooked(a.activateMethod)) Hooks.installActivateHook(a.activateMethod)
    a.deactivateMethod?.let { if (!Hooks.isHooked(it)) Hooks.installDeactivateHook(it) }
    val click = targets.preference.performClickMethod
    if (!Hooks.isHooked(click)) Hooks.installPreferenceLaunchHook(click)
    targets.imeConstructor?.let { if (!Hooks.isHooked(it)) Hooks.installImeCreatedHook(it) }
    targets.nativeUi?.abortMethod?.let { if (!Hooks.isHooked(it)) Hooks.installAbortHook(it) }
}
