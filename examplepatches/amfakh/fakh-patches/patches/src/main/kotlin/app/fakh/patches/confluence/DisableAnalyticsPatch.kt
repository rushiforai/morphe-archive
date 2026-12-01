/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.confluence

import app.fakh.patches.confluence.shared.Constants.COMPATIBILITY_CONFLUENCE
import app.fakh.patches.shared.atlassian.atlassianAnalyticsPatch
import app.morphe.patcher.patch.patch

@Suppress("unused")
val disableAnalyticsPatch = patch(
    name = "Disable analytics",
    description = "Stops Sentry crash reports, Segment analytics and Statsig event logs.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CONFLUENCE)
    category("Privacy")
    dependsOn(atlassianAnalyticsPatch)
}
