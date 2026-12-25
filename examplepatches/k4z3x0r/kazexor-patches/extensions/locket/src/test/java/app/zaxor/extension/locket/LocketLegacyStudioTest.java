/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
public class LocketLegacyStudioTest {
    @Test public void legacyToolsRequireIndependentSelectionAndOptIn() {
        LocketSettings.resetAllForTests();
        try {
            for (LocketPatchFeature feature : new LocketPatchFeature[] {
                    LocketPatchFeature.FILM_STRIP, LocketPatchFeature.STUDIO_SHARE}) {
                assertFalse(LocketSettings.hasLiveControl(feature));
                LocketSettings.markApplied(feature.id);
                assertTrue(LocketSettings.hasLiveControl(feature));
                assertFalse(LocketSettings.isActive(feature));
                LocketSettings.setEnabled(feature, true);
                assertTrue(LocketSettings.isActive(feature));
                LocketSettings.setEnabled(feature, false);
                assertFalse(LocketSettings.isActive(feature));
            }
        } finally {
            LocketSettings.resetAllForTests();
        }
    }

    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void stripUsesPickerOrderAndRejectsUnsupportedCounts() throws Exception {
        assertFalse(LocketFilmStrip.validCount(1));
        assertFalse(LocketFilmStrip.validCount(5));
        assertEquals(1970, LocketFilmStrip.height(4));
        int[] colors = {Color.RED, Color.BLUE};
        Bitmap poster = LocketFilmStrip.render(colors.length, i -> {
            Bitmap tile = Bitmap.createBitmap(30, 60, Bitmap.Config.ARGB_8888);
            tile.eraseColor(colors[i]);
            return tile;
        });
        assertEquals(1080, poster.getWidth());
        assertEquals(1010, poster.getHeight());
        assertEquals(Color.RED, poster.getPixel(540, 264));
        assertEquals(Color.BLUE, poster.getPixel(540, 744));
        assertNotEquals(Color.RED, poster.getPixel(100, 264));
        poster.recycle();
    }

    @Test public void shareIntentGrantsOnlyReadAccessToTheOutput() {
        Uri output = Uri.parse("content://test.documents/document/new.jpg");
        Intent send = LocketStudioActivity.jpegShareIntent(output);
        assertEquals(Intent.ACTION_SEND, send.getAction());
        assertEquals("image/jpeg", send.getType());
        assertEquals(output, send.getParcelableExtra(Intent.EXTRA_STREAM));
        assertEquals(1, send.getClipData().getItemCount());
        assertEquals(output, send.getClipData().getItemAt(0).getUri());
        assertEquals(Intent.FLAG_GRANT_READ_URI_PERMISSION, send.getFlags());
    }

    @Test(expected = IllegalArgumentException.class) public void neverSharesFileUri() {
        LocketStudioActivity.jpegShareIntent(Uri.parse("file:///private/photo.jpg"));
    }
}
