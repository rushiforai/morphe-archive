/*
 * Adapted from bearinmind patches (https://github.com/bearinmindcat/morphe-patches), GPL-3.0.
 * Changes for Loki Patches (29 December 2026): Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.loki.extension;

import java.util.function.BooleanSupplier;

/** Answers for Photos' own feature switches that a patch pins. */
public final class PhotosAiFlags {
    private PhotosAiFlags() {}

    /** Photos' own "Magic Editor off" switch: on while Hide AI is, else whatever Photos would have said. */
    public static BooleanSupplier editorOff(BooleanSupplier photos) {
        return new EditorOff(photos);
    }

    private static final class EditorOff implements BooleanSupplier {
        private final BooleanSupplier photos;

        EditorOff(BooleanSupplier photos) {
            this.photos = photos;
        }

        @Override
        public boolean getAsBoolean() {
            return LokiSwitches.hideAi() || photos.getAsBoolean();
        }
    }
}
