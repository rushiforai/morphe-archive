/*
 * Copyright 2026 Vetra contributors
 * https://github.com/K1at3s/vetra-instagram-patches
 *
 * Stands in for the HushGram class of the same name, for the features ported from
 * https://github.com/SysAdminDoc/HushGram (GPLv3). See scripts/port-hushgram.py.
 */
package app.hushgram.extension.instagram.direct;

final class ChatLocks {
    /** The views holding an open chat's name, one per header. */
    static final String[] TITLES = {"header_title", "thread_title"};

    private ChatLocks() {
    }
}
