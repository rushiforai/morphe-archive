/*
 * Copyright 2026 Vetra contributors
 * https://github.com/K1at3s/vetra-instagram-patches
 *
 * Stands in for the HushGram class of the same name, for the features ported from
 * https://github.com/SysAdminDoc/HushGram (GPLv3). See scripts/port-hushgram.py.
 */
package app.hushgram.extension.instagram.stories;

final class StoryReplyBox {
    private StoryReplyBox() {
    }

    /** Whether the reply box under a story is hidden, which Vetra doesn't do. */
    static boolean switchedOn() {
        return false;
    }
}
