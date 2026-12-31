/*
 * Copyright 2026 Vetra contributors
 * https://github.com/K1at3s/vetra-instagram-patches
 *
 * Stands in for the HushGram class of the same name, for the features ported from
 * https://github.com/SysAdminDoc/HushGram (GPLv3). See scripts/port-hushgram.py.
 */
package app.hushgram.extension.shared.settings;

/** HushGram can pause itself. Vetra can't, so it never is. The names are files it would leave. */
public final class HushgramPause {
    public static final String MARKER_FILE_NAME = "vetra-safe-mode";
    public static final String START_RECORD_NAME = "vetra-start";

    private HushgramPause() {
    }

    public static boolean isPaused() {
        return false;
    }
}
