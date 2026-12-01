/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.jira

import app.fakh.patches.jira.shared.Constants.COMPATIBILITY_JIRA
import app.fakh.patches.shared.atlassian.atlassianAnalyticsPatch
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

/** OtelFfpExposureLogger's queueing of a feature flag exposure, uploaded to xp.atlassian.com. */
private object FlagExposureFingerprint : Fingerprint(
    definingClass = "Lcom/atlassian/mobilekit/ffp/impl/exposure/OtelFfpExposureLogger;",
    returnType = "V",
    parameters = listOf("Lcom/atlassian/mobilekit/ffp/impl/exposure/FfpExposure;"),
)

@Suppress("unused")
val disableAnalyticsPatch = patch(
    name = "Disable analytics",
    description = "Stops Sentry crash reports, Segment analytics, Statsig event logs and feature flag exposure logs.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_JIRA)
    category("Privacy")
    dependsOn(atlassianAnalyticsPatch)

    execute {
        FlagExposureFingerprint.method.addInstructions(0, "return-void")
    }
}
