/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.ExifInterface;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class LocketLocalJpegModelImageTest {
    @Rule public final TemporaryFolder temporary = new TemporaryFolder();

    @Test public void writesReadableJpegWithModelAndNoLocation() throws Exception {
        Bitmap image = Bitmap.createBitmap(48, 32, Bitmap.Config.ARGB_8888);
        try {
            java.io.File saved = temporary.newFile("copy.jpg");
            LocketLocalJpegModel.writeStagedCopy(saved, image, "Camera 35 mm");
            ExifInterface metadata = new ExifInterface(saved.getPath());
            assertEquals("Camera 35 mm", metadata.getAttribute(ExifInterface.TAG_MODEL));
            assertNull(metadata.getAttribute(ExifInterface.TAG_GPS_LATITUDE));
            assertNull(metadata.getAttribute(ExifInterface.TAG_GPS_LONGITUDE));
            Bitmap result = BitmapFactory.decodeFile(saved.getPath());
            assertNotNull(result);
            assertEquals(48, result.getWidth());
            assertEquals(32, result.getHeight());
            result.recycle();
        } finally {
            image.recycle();
        }
    }
}
