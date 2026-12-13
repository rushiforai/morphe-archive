/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/spotify/src/main/java/app/zaxor/extension/spotify/SpotifyPinLimit.java
// Java 8 / Android API 26 / Pure pin-limit policy wired to SpotifySettings & X0R Hub.

package app.zaxor.extension.spotify;

@SuppressWarnings("unused")
public final class SpotifyPinLimit {
    /** Default upper bound the client will advertise; keeps the UI sane. */
    public static final int RAISED_LIMIT = 50;

    private SpotifyPinLimit() {}

    /** Called from patched bytecode: honors live X0R toggle + user-configured pin limit (4..99). */
    public static int raise(int original) {
        if (original < 0) return original;
        if (!SpotifySettings.isStandaloneOrActive(SpotifyPatchFeature.RAISE_PIN_LIMIT)) {
            return original;
        }
        return Math.max(original, SpotifySettings.getPinLimitValue());
    }
}
