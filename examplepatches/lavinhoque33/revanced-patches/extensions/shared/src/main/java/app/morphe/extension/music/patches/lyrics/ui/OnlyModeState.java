/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/commit/05a8cbaee6
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.music.patches.lyrics.ui;

import app.morphe.extension.music.patches.lyrics.ui.LyricsPanelView.OnlyMode;

/** Tracks which saved only modes have nothing to display on the current track. */
final class OnlyModeState {
    enum Side {
        TRANSLATE(OnlyMode.TRANS), ROMANIZE(OnlyMode.ROMA);

        private final OnlyMode displayMode;

        Side(OnlyMode displayMode) {
            this.displayMode = displayMode;
        }

        private Side other() {
            return this == TRANSLATE ? ROMANIZE : TRANSLATE;
        }
    }

    private boolean translateSkipped;
    private boolean romanizeSkipped;

    void reset() {
        translateSkipped = false;
        romanizeSkipped = false;
    }

    void begin(Side side) {
        setSkipped(side, false);
    }

    OnlyMode skip(Side side, boolean otherHeld, boolean otherHasConversion) {
        setSkipped(side, true);
        return afterClear(side, otherHeld && otherHasConversion);
    }

    OnlyMode afterSuccess(Side side, boolean otherHeld) {
        return otherHeld && !wasSkipped(side.other()) ? OnlyMode.BOTH : side.displayMode;
    }

    OnlyMode afterClear(Side side, boolean otherHeld) {
        final Side other = side.other();
        return otherHeld && !wasSkipped(other) ? other.displayMode : OnlyMode.NONE;
    }

    OnlyMode enterDual(boolean hasTranslation, boolean hasRomanization) {
        if (dualClaimed(true, true)) return OnlyMode.BOTH;
        if (!translateSkipped && hasTranslation) return OnlyMode.TRANS;
        if (!romanizeSkipped && hasRomanization) return OnlyMode.ROMA;
        return OnlyMode.NONE;
    }

    boolean dualClaimed(boolean translateHeld, boolean romanizeHeld) {
        return translateHeld && romanizeHeld && !translateSkipped && !romanizeSkipped;
    }

    boolean wasSkipped(Side side) {
        return side == Side.TRANSLATE ? translateSkipped : romanizeSkipped;
    }

    private void setSkipped(Side side, boolean skipped) {
        if (side == Side.TRANSLATE) {
            translateSkipped = skipped;
        } else {
            romanizeSkipped = skipped;
        }
    }
}
