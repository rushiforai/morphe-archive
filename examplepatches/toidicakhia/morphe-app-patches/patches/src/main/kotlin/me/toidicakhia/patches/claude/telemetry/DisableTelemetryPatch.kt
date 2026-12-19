/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package me.toidicakhia.patches.claude.telemetry

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import me.toidicakhia.patches.shared.Constants.CLAUDE_COMPATIBILITY

/**
 * Sentry options callback installed by Claude's manual Sentry init
 * (`io.sentry.auto-init` is false in the manifest). It applies the remote
 * config map, a custom transport factory and `setDsn("")`. Skipping it
 * without disabling the SDK crashes startup ("DSN is required"), so the
 * patch disables the SDK through the options object instead and returns
 * before any transport is installed; the current-hub options object
 * stays valid for the callers that tweak it afterwards.
 */
private object SentryOptionsCallbackFingerprint : Fingerprint(
    definingClass = "Lj32/c1;",
    name = "L",
    parameters = listOf("Lio/sentry/SentryOptions;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/**
 * Datadog RUM enable entry point (relocated `Rum.enable`). It builds the
 * RUM configuration defaults, registers the `rum` feature on the SDK
 * instance and constructs the session monitor. Returning early leaves
 * Datadog core initialized but with no RUM feature, so no RUM events are
 * uploaded to the Datadog intake.
 */
private object DatadogRumEnableFingerprint : Fingerprint(
    definingClass = "Lg88/f;",
    name = "B7",
    parameters = listOf(
        "Z",
        "Ljava/util/Map;",
        "Ljava/lang/String;",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/**
 * Anthropic's own event-queue bootstrap, called during
 * `ClaudeApplication` startup ("telemetryInit"). It registers the DI
 * event sinks in the global telemetry singleton; clearing the sink list
 * before registration keeps the singleton initialized but with nowhere
 * for events (analytics, GrowthBook exposures) to go.
 */
private object EventQueueInitFingerprint : Fingerprint(
    definingClass = "Li62/bj;",
    name = "S",
    parameters = listOf(
        "Ljava/util/List;",
        "Lg73/c;",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL)
)

/**
 * Disables the three telemetry systems in this build: Sentry crash
 * reporting (custom transport to Anthropic), Datadog RUM, and Anthropic's
 * own event queue (including GrowthBook exposure logging).
 */
@Suppress("unused")
val claudeDisableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Disables Sentry crash reporting, Datadog RUM and Anthropic's " +
            "internal event queue (analytics and feature-flag exposure logging).",
    default = false
) {
    compatibleWith(CLAUDE_COMPATIBILITY)

    execute {
        SentryOptionsCallbackFingerprint.match().method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                invoke-virtual {p1, v0}, Lio/sentry/SentryOptions;->setEnabled(Z)V
                return-void
            """.trimIndent()
        )

        DatadogRumEnableFingerprint.match().method.returnEarly()

        EventQueueInitFingerprint.match().method.addInstructions(
            0,
            """
                invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;
                move-result-object p0
            """.trimIndent()
        )
    }
}
