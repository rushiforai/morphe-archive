/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.view.View;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import java.util.HashSet;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
@Config(sdk = {32, 35}, manifest = Config.NONE)
public class CometMotionTest {
    @Test public void switchesMatchRendererAndPauseOverridesPreview() {
        SharedPreferences prefs = ZaxorPrefs.of(RuntimeEnvironment.getApplication());
        prefs.edit().clear().commit();
        assertFalse(ChatAvatarComet.surfaceEnabled(prefs, null));
        prefs.edit().putBoolean(ZaxorPrefs.AVATAR_COMET_ENABLED, true).commit();
        assertTrue(ChatAvatarComet.surfaceEnabled(prefs, null));
        assertFalse(ChatAvatarComet.surfaceEnabled(prefs, ZaxorPrefs.AVATAR_COMET_CHAT));
        prefs.edit().putBoolean(ZaxorPrefs.AVATAR_COMET_CHAT, true).commit();
        assertTrue(ChatAvatarComet.surfaceEnabled(prefs, ZaxorPrefs.AVATAR_COMET_CHAT));
        assertFalse(ChatAvatarComet.surfaceEnabled(prefs, ZaxorPrefs.AVATAR_COMET_LIST));
        prefs.edit().putBoolean(ZaxorPrefs.MASTER_PAUSE, true).commit();
        assertFalse(ChatAvatarComet.surfaceEnabled(prefs, null));
        assertFalse(ChatAvatarComet.surfaceEnabled(prefs, ZaxorPrefs.AVATAR_COMET_CHAT));
    }

    @Test public void everyBackupColorDrawsDistinctStaticPixelsWithoutRequestingFrames() {
        HashSet<Integer> hashes = new HashSet<>();
        assertEquals(7, ChatAvatarComet.colorCount());
        for (int i = 0; i < 7; i++) {
            Bitmap b = Bitmap.createBitmap(80, 80, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(b);
            int count = canvas.getSaveCount();
            assertFalse(ChatAvatarComet.paintRing(canvas, 40, 40, 35, 2, i, false));
            assertEquals(count, canvas.getSaveCount());
            int[] pixels = new int[6400];
            b.getPixels(pixels, 0, 80, 0, 0, 80, 80);
            assertTrue(hashes.add(java.util.Arrays.hashCode(pixels)));
            assertEquals(0, b.getPixel(40, 40));
            assertTrue(ChatAvatarComet.paintRing(canvas, 40, 40, 35, 2, i, true));
            assertEquals(count, canvas.getSaveCount());
            b.recycle();
        }
    }

    @Test public void previewHeightIsBoundedAtLargeParentSize() {
        Context c = RuntimeEnvironment.getApplication();
        View v = ChatAvatarComet.preview(c);
        v.measure(View.MeasureSpec.makeMeasureSpec(720, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(2000, View.MeasureSpec.AT_MOST));
        assertEquals(720, v.getMeasuredWidth());
        assertEquals(Math.round(60 * c.getResources().getDisplayMetrics().density), v.getMeasuredHeight());
    }
}
