package io.github.forsigh.waze

import app.morphe.patcher.patch.bytecodePatch
import io.github.forsigh.waze.WazeConstants.COMPATIBILITY_WAZE

/**
 * No AI reporting (new row, ours).
 *
 * Pins Waze's conversational voice reporting ("Talk to report") flags to false on Java getter AND
 * native store (our recordBoolean mirrors both), while leaving manual report menus and crash/usage
 * telemetry settings alone:
 *  - 11 core conversational keys (REPORTING_CONVERSATIONAL_REPORTING_*): master ENABLED, IN_CAR,
 *    AGENT, ACTIVATION_DIALOG, FTE_TOOLTIP, BUTTON_EDUCATION, REPORT_MENU_ONBOARDING, NON_FTE_HINT,
 *    REPORT_BUTTON_FTE_HINT, REPORT_MENU_FTE_HINT and AGENT_FTE_HINT. Note AGENT_FTE_HINT defaults
 *    true on both targets (a real offline change), the rest default false so they bite against
 *    server-side rollouts or a user's earlier opt-in.
 *  - Our 2 extra hardening keys from reader analysis: ..._AGENT_NEW_UI_ENABLED (report menu/Voice
 *    settings icon & new UI, read in settings/gb.c) and ..._AAOS_ENABLED (AAOS conversational path,
 *    read in reports_v2/c/bp.a and car_lib/a/ao.e). Zero overlap with any existing row.
 *
 * Built in by default and starting OFF in Forsigh Patches -> Privacy (DEFAULT_OFF_ROWS).
 *
 * PROVENANCE: the core key list and read-time forcing idea are cross-checked against
 * bearinmindcat/morphe-patches v2.10.6 (GPLv3, NoAiReportingPatch); the 2 extra keys, key set
 * composition, emitter and Forsigh Patches switch are ours. No code is copied. See CREDITS.md.
 */
@Suppress("unused")
val noAiReportingPatch = bytecodePatch(
    name = "No AI reporting",
    description = "Turns off Waze's Talk to report voice reporting, its tips, onboarding and activation dialog on phone and car; manual reports still work. Switch in Forsigh Patches (starts off, restart to apply).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WAZE)
    category("Privacy & Updates")

    dependsOn(configOverridesPatch, forsighSettingsPatch)

    execute {
        markPresent("no-ai-reporting")
        recordBoolean(
            "nai", false,
            "CONFIG_VALUE_REPORTING_CONVERSATIONAL_REPORTING_ENABLED",
            "CONFIG_VALUE_REPORTING_CONVERSATIONAL_REPORTING_IN_CAR_ENABLED",
            "CONFIG_VALUE_REPORTING_CONVERSATIONAL_REPORTING_AGENT_ENABLED",
            "CONFIG_VALUE_REPORTING_CONVERSATIONAL_REPORTING_ACTIVATION_DIALOG_ENABLED",
            "CONFIG_VALUE_REPORTING_CONVERSATIONAL_REPORTING_FTE_TOOLTIP_ENABLED",
            "CONFIG_VALUE_REPORTING_CONVERSATIONAL_REPORTING_BUTTON_EDUCATION_ENABLED",
            "CONFIG_VALUE_REPORTING_CONVERSATIONAL_REPORTING_REPORT_MENU_ONBOARDING_ENABLED",
            "CONFIG_VALUE_REPORTING_CONVERSATIONAL_REPORTING_NON_FTE_HINT_ENABLED",
            "CONFIG_VALUE_REPORTING_CONVERSATIONAL_REPORTING_REPORT_BUTTON_FTE_HINT_ENABLED",
            "CONFIG_VALUE_REPORTING_CONVERSATIONAL_REPORTING_REPORT_MENU_FTE_HINT_ENABLED",
            "CONFIG_VALUE_REPORTING_CONVERSATIONAL_REPORTING_AGENT_FTE_HINT_ENABLED",
            "CONFIG_VALUE_REPORTING_CONVERSATIONAL_REPORTING_AGENT_NEW_UI_ENABLED",
            "CONFIG_VALUE_REPORTING_CONVERSATIONAL_REPORTING_AAOS_ENABLED",
        )
        patchLog("noAiReportingPatch: 13 conversational-reporting keys recorded (starts off in Forsigh Patches)")
    }
}
