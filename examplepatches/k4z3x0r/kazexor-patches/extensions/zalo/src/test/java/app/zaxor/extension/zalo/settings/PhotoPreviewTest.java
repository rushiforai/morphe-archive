/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import java.io.File;
import java.io.FileOutputStream;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
@Config(sdk = 35, manifest = Config.NONE)
public class PhotoPreviewTest {
    @Rule public TemporaryFolder folder = new TemporaryFolder();

    @Test public void encodeBothFormatsWithoutChangingOriginal() {
        Bitmap input = Bitmap.createBitmap(1024, 256, Bitmap.Config.ARGB_8888);
        input.eraseColor(0xff459977);
        input.setHasAlpha(false);
        for (boolean webp : new boolean[]{false, true}) {
            for (int quality : new int[]{50, 85, 100}) {
                PhotoEncoding.Result result = PhotoEncoding.encode(input, webp, quality);
                assertNotNull(result);
                assertEquals(quality, result.quality);
                assertEquals(webp ? "image/webp" : "image/jpeg", result.mime);
                assertEquals(result.before.getWidth(), result.after.getWidth());
                assertEquals(512, result.after.getWidth());
                Bitmap saved = BitmapFactory.decodeByteArray(result.bytes, 0, result.bytes.length);
                assertEquals(1024, saved.getWidth());
                assertEquals(256, saved.getHeight());
                assertEquals(0xff459977, input.getPixel(0, 0));
            }
        }
    }
    @Test public void doNotFlattenTransparencyOrAcceptUnsafeBounds() {
        Bitmap input = Bitmap.createBitmap(24, 24, Bitmap.Config.ARGB_8888);
        assertNull(PhotoEncoding.encode(input, false, 85));
        assertNull(PhotoEncoding.encode(input, true, 0));
        assertNull(PhotoEncoding.encode(input, true, 101));
        PhotoEncoding.Result webp = PhotoEncoding.encode(input, true, 85);
        assertNotNull(webp);
        assertEquals(0, webp.after.getPixel(0, 0) >>> 24);
        assertTrue(PhotoEncoding.fits(4000, 4000));
        assertFalse(PhotoEncoding.fits(4001, 4000));
        assertFalse(PhotoEncoding.fits(Integer.MAX_VALUE, 2));
        assertFalse(PhotoEncoding.fits(0, 1));
    }
    @Test public void sampleLocalImageAndRejectChangedSelection() throws Exception {
        File file = folder.newFile("sample.png").getCanonicalFile();
        try (FileOutputStream stream = new FileOutputStream(file)) {
            Bitmap image = Bitmap.createBitmap(1536, 512, Bitmap.Config.ARGB_8888);
            assertTrue(image.compress(Bitmap.CompressFormat.PNG, 100, stream));
        }
        BitmapFactory.Options info = new BitmapFactory.Options();
        info.inJustDecodeBounds = true;
        try (java.io.FileInputStream input = new java.io.FileInputStream(file)) {
            BitmapFactory.decodeStream(input, null, info);
        }
        PhotoBatch.Item item = new PhotoBatch.Item(file, info);
        Bitmap preview = PhotoBatch.preview(item);
        assertNotNull(preview);
        assertEquals(768, preview.getWidth());
        assertEquals(256, preview.getHeight());
        assertTrue(item.unchanged());
        try (FileOutputStream stream = new FileOutputStream(file, true)) { stream.write(1); }
        assertNull(PhotoBatch.preview(item));
    }
}
