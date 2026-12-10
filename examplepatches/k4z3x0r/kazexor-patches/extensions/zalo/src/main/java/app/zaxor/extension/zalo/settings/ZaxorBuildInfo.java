/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.settings;

/** Facts about the Zaxor patch bundle this APK was built from. */
public final class ZaxorBuildInfo {
    private ZaxorBuildInfo() { }

    /**
     * Replaced at patch time (by the shared Zaxor Settings code, whenever any patch with a
     * settings row is applied) with the patch-bundle version, e.g. {@code 1.9.0-dev.3}.
     */
    public static String version() {
        return "unknown";
    }
}
