package dev.zioyre.ramblercustomendpoint.patches

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch

/** Registers the settings Activity and the "Custom endpoint" rows in Gboard's voice settings. */
internal val ramblerCustomEndpointResourcePatch = resourcePatch(
    description = "Register the Custom Endpoint settings Activity and inject its entry into Rambler / Voice typing settings.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    execute {
        document("AndroidManifest.xml").use(ResourceInjection::registerSettingsActivity)
        document("res/values/strings.xml").use { ResourceInjection.ensureStrings(it) }

        var injected = 0
        if (get(JETSON_VOICE_SETTINGS_XML).isFile) {
            document(JETSON_VOICE_SETTINGS_XML).use(ResourceInjection::injectJetsonVoiceEntry)
            injected++
        }
        for (path in VOICE_SETTINGS_XMLS) {
            if (!get(path).isFile) continue
            document(path).use(ResourceInjection::injectVoiceEntry)
            injected++
        }
        if (injected == 0) {
            throw PatchException(
                "Could not locate Gboard voice settings XML ($JETSON_VOICE_SETTINGS_XML, ${VOICE_SETTINGS_XMLS.joinToString()})",
            )
        }
    }
}

@Suppress("unused")
val ramblerCustomEndpointPatch = bytecodePatch(
    name = "Rambler Custom Endpoint",
    description = "Adds a Google Rambler / self-hosted gateway switch to Rambler voice typing. When the custom endpoint is on, the mic key and Spacebar long-press stream audio only to your Protocol v1 STT + LLM / Voxtral gateway. Off by default.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(ramblerCustomEndpointResourcePatch)
    extendWith(EXTENSION_PATH)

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
