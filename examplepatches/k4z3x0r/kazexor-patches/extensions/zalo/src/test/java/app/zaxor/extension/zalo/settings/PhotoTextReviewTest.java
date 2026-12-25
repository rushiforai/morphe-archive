/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import android.graphics.Bitmap;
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
@Config(sdk = {32, 35}, manifest = Config.NONE)
public class PhotoTextReviewTest {
    @Rule public TemporaryFolder folder = new TemporaryFolder();

    @Test public void classifyOnlyRecognizedHints() {
        for (String text : new String[]{"CĂN CƯỚC", "Mã\nxác thực", "Số tài khoản", "1234 5678 9012 3456", "OTP", "Passport"}) {
            assertTrue(text, PhotoTextReview.sensitive(text));
        }
        assertFalse(PhotoTextReview.sensitive("A holiday photo 2026-12-23"));
        assertFalse(PhotoTextReview.sensitive("hotpot"));
        assertFalse(PhotoTextReview.sensitive(null));
    }

    @Test public void restrictPublicSources() {
        assertTrue(PhotoTextReview.publicPhoto("/sd", "/sd/DCIM/Camera/IMG.jpg"));
        for (String path : new String[]{"/sd/Pictures/../secret.jpg", "/sd2/DCIM/a.jpg", "content://media/a.jpg", "/sd/Android/data/a.jpg", "/sd/DCIM/test.mp4"}) {
            assertFalse(PhotoTextReview.publicPhoto("/sd", path));
        }
    }

    @Test public void decodeSampleAndDistinguishUnknownFromNegative() throws Exception {
        File file = new File(folder.newFolder("Pictures"), "IMG_001.png");
        Bitmap image = Bitmap.createBitmap(3200, 180, Bitmap.Config.ARGB_8888);
        try (FileOutputStream out = new FileOutputStream(file)) { assertTrue(image.compress(Bitmap.CompressFormat.PNG, 100, out)); }
        image.recycle();
        String root = folder.getRoot().getPath();
        long size = file.length();
        assertEquals(1, PhotoTextReview.inspect(file, root, b -> { assertEquals(1600, b.getWidth()); return "Căn cước"; }));
        assertEquals(0, PhotoTextReview.inspect(file, root, b -> "holiday"));
        assertEquals(-1, PhotoTextReview.inspect(file, root, b -> null));
        assertEquals(-1, PhotoTextReview.inspect(file, root, b -> " "));
        assertEquals(size, file.length());
    }
}
