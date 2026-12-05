/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.doctolib.misc.ai

import app.morphe.patcher.patch.bytecodePatch
import app.smtgpm.patches.doctolib.shared.Constants.COMPATIBILITY_DOCTOLIB
import app.smtgpm.patches.doctolib.shared.enableNetworkHook
import app.smtgpm.patches.doctolib.shared.networkHooksPatch

/**
 * The AI features are JavaScript code switched on by the server, in the `feature_switches` of
 * /patient_mobile_app/configuration_api/v2/configuration: the AI assistant chat and its entry
 * points (`ai_chat_*`, grouped in objects such as `ai_chat_entrypoints`), the AI consent screen
 * (`ai_assistant_consent_enabled`) and the assistant tab of the care chat
 * (`on_demand_care_chat_assistant_tab_enabled`). The network hook sets every such switch to
 * false before the JavaScript code reads the configuration, so the app behaves as if Doctolib had
 * not rolled these features out.
 */
@Suppress("unused")
val disableAiFeaturesPatch = bytecodePatch(
    name = "Disable AI features",
    description = "Hides the AI assistant chat, its suggestions and its consent screen.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DOCTOLIB)

    dependsOn(networkHooksPatch)

    execute {
        enableNetworkHook("disableAi")
    }
}
