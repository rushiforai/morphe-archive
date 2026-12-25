package io.github.forsigh.waze

import app.morphe.patcher.patch.bytecodePatch
import io.github.forsigh.waze.WazeConstants.COMPATIBILITY_WAZE

/**
 * No Google Assistant (new row, ours).
 *
 * Forces three Google-Assistant config booleans to false when the panel switch is on:
 *  - CONFIG_VALUE_GOOGLE_ASSISTANT_WAZE_FEATURE_ENABLED: master Assistant app-integration gate,
 *    read only by google_assistant/c.c() (callers in google_assistant/x and y - bind / mini voice plate /
 *    availability), not by classic voice search or manual reporting.
 *  - CONFIG_VALUE_GOOGLE_ASSISTANT_OPT_IN_FLOW_ENABLED: Assistant opt-in flow gate (y.t()).
 *  - CONFIG_VALUE_GOOGLE_ASSISTANT_MIC_ON_MAP: Assistant mic button on the map (main_screen/j/a/a),
 *    also the "Show on map" switch inside Waze's Google Assistant settings page (settings/tree/a/c).
 *
 * Built in by default and starting OFF in Forsigh Patches -> Privacy (DEFAULT_OFF_ROWS), so stock
 * Waze is unchanged until the user turns this switch on.
 *
 * PROVENANCE: the master-key idea is cross-checked against bearinmindcat/morphe-patches v2.10.6
 * (GPLv3, NoGoogleAssistantPatch); OPT_IN_FLOW and MIC_ON_MAP are our own additions from reader
 * analysis on 5.29.5.0 and 5.30.0.0. No code is copied. Emitted through our ConfigOps/ConfigGate.
 * See CREDITS.md.
 */
@Suppress("unused")
val noGoogleAssistantPatch = bytecodePatch(
    name = "No Google Assistant",
    description = "Turns off Waze's Google Assistant link and opt-in prompts and hides the Assistant mic on the map; classic voice search still works. Switch in Forsigh Patches (starts off, restart to apply).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WAZE)
    category("Privacy & Updates")

    // configOverridesPatch emits the getter overrides; forsighSettingsPatch bundles ConfigGate and
    // the panel and emits ConfigManager.uaPresent().
    dependsOn(configOverridesPatch, forsighSettingsPatch)

    execute {
        markPresent("no-google-assistant")
        recordBoolean(
            "nga", false,
            "CONFIG_VALUE_GOOGLE_ASSISTANT_WAZE_FEATURE_ENABLED",
            "CONFIG_VALUE_GOOGLE_ASSISTANT_OPT_IN_FLOW_ENABLED",
            "CONFIG_VALUE_GOOGLE_ASSISTANT_MIC_ON_MAP",
        )
        patchLog("noGoogleAssistantPatch: 3 Google Assistant keys recorded (starts off in Forsigh Patches)")
    }
}
