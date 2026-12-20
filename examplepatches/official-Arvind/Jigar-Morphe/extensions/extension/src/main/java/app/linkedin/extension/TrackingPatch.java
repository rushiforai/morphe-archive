/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to
 * this code.
 */

package app.linkedin.extension;

/**
 * Analytics blocking for MetricQueue.queueMetric: the collected metric is discarded before it
 * leaves the app.
 */
@SuppressWarnings("unused")
public final class TrackingPatch {
    /** Metrics arrive in bursts, so only every Nth blocked one is worth a log line. */
    private static final int LOG_ONE_IN = 50;

    private static int blockedCount;

    public static boolean blockTracking() {
        if (!Settings.blockTracking()) return false;
        blockedCount++;
        // 1st, 51st, 101st ... blocked metric: enough to see the hook working without flooding.
        if (blockedCount % LOG_ONE_IN == 1) Settings.debugLog("tracking events blocked: " + blockedCount);
        return true;
    }
}
