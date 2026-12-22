package app.template.patches.liner

import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.LINER_COMPATIBILITY
import app.template.patches.shared.conditionalReturnVoid
import app.template.patches.shared.enablePhaseAiStatus

/**
 * Stops Liner's Velocity native-ad SDK at its two network boundaries so the
 * JS-rendered ad slots simply never receive ad payloads: SDK initialization and
 * native-ad loading. Switchable from Morphe settings at runtime.
 */

@Suppress("unused")
val linerDisableVelocityAdsPatch = patch(
    name = "Disable Velocity ads",
    description = "Prevents Liner's Velocity native-ad SDK from initializing and from loading " +
        "native ads, so search-result ad slots stay empty without network requests; switchable " +
        "from Morphe settings at runtime. Search, chat and all non-ad content are preserved.",
    default = true,
) {
    compatibleWith(LINER_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        enablePhaseAiStatus("Lapp/template/extension/phaseai/liner/LinerSettingsStatus;", "ads")
        linerVelocityInitSdk.method.conditionalReturnVoid(
            "Lapp/template/extension/phaseai/liner/LinerHooks;",
            "adsDisabled",
        )
        linerVelocityLoadAd.method.conditionalReturnVoid(
            "Lapp/template/extension/phaseai/liner/LinerHooks;",
            "adsDisabled",
        )
    }
}
