/*
 * Copyright (C) 2026 toidicakhia
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package me.toidicakhia.extension.locket.debug;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.debug.LocketPhotoUploadSizeViewer.PhotoSize;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

public class LocketPhotoUploadSizeViewerTest {
    @AfterEach
    void resetState() {
        LocketStrings.setLanguage(LocketStrings.LANG_EN);
        LocketSettings.unmarkApplied("photoUploadSizeViewer");
        LocketPhotoUploadSizeViewer.clear();
    }

    @Test
    void startsEmptyWhenApplied() {
        assertEquals("Off", LocketPhotoUploadSizeViewer.summary());
        LocketSettings.markPhotoUploadSizeViewerPatchApplied();
        assertEquals("No photo uploads this session", LocketPhotoUploadSizeViewer.summary());
    }

    @Test
    void onlyAcceptsPhotoMoments() {
        assertTrue(LocketPhotoUploadSizeViewer.isPhotoMoment(new QueuedMoment(null)));
        assertFalse(LocketPhotoUploadSizeViewer.isPhotoMoment(new QueuedMoment(new Object())));
        assertFalse(LocketPhotoUploadSizeViewer.isPhotoMoment(new Object()));
        assertFalse(LocketPhotoUploadSizeViewer.isPhotoMoment(null));
    }

    @Test
    void rendersExactByteCountAndEncodedDimensions() {
        assertEquals("1,527,843 B · 1080 × 1440 px", new PhotoSize(1_527_843L, 1080, 1440).summary());
    }

    @Test
    void preservesKnownSizeWhenBoundsAreUnavailable() {
        assertEquals("513 B", new PhotoSize(513, 200, -1).summary());
        assertEquals("0 B", new PhotoSize(0, -1, -1).summary());
    }

    @Test
    void localizesAnUnavailableSize() {
        LocketStrings.setLanguage(LocketStrings.LANG_VI);
        assertEquals("Không xác định được dung lượng tệp", new PhotoSize(-1, -1, -1).summary());
    }

    public static final class QueuedMoment {
        public final Object x;

        QueuedMoment(Object videoMetadata) {
            x = videoMetadata;
        }
    }
}
