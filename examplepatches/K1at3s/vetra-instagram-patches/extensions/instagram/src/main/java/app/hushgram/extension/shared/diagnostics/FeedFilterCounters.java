/*
 * Copyright 2026 Vetra contributors
 * https://github.com/K1at3s/vetra-instagram-patches
 *
 * Stands in for the HushGram class of the same name, for the features ported from
 * https://github.com/SysAdminDoc/HushGram (GPLv3). See scripts/port-hushgram.py.
 */
package app.hushgram.extension.shared.diagnostics;

/** HushGram counts what its filters see for its problem report. Vetra has no such report. */
public final class FeedFilterCounters {
    private FeedFilterCounters() {
    }

    public static void sawList(String source, int size) {
    }

    public static void sawKind(String source, String kind) {
    }

    public static void removed(String source, int count, String reason) {
    }
}
