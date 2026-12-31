/*
 * Copyright 2026 Vetra contributors
 * https://github.com/K1at3s/vetra-instagram-patches
 *
 * Stands in for the HushGram class of the same name, for the features ported from
 * https://github.com/SysAdminDoc/HushGram (GPLv3). See scripts/port-hushgram.py.
 */
package app.hushgram.extension.instagram.reels;

final class ReelDeclutter {
    private ReelDeclutter() {
    }

    /** HushGram can hide the author's picture on a reel. Vetra leaves it. */
    static boolean authorPhotoHidden() {
        return false;
    }
}
