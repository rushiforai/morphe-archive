/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import android.database.MatrixCursor;
import android.os.CancellationSignal;
import android.os.OperationCanceledException;
import android.provider.DocumentsContract.Document;
import java.io.IOException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Arrays;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {32, 35})
public class LocketPhotoAnniversaryTest {
    private static final LocalDate LEAP_DAY = LocalDate.of(2024, 2, 29);
    private static final ZoneId ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    private static MatrixCursor rows() {
        return new MatrixCursor(new String[]{Document.COLUMN_MIME_TYPE, Document.COLUMN_LAST_MODIFIED,
                Document.COLUMN_DOCUMENT_ID, Document.COLUMN_DISPLAY_NAME});
    }

    @Test public void onlyPriorYearsAreIncludedAndFilenameOverridesModificationTime() throws Exception {
        long leapInVietnam = Instant.parse("2016-02-28T20:00:00Z").toEpochMilli();
        try (MatrixCursor rows = rows()) {
            rows.addRow(Arrays.asList("image/jpeg", 1L, "newer-old", "IMG_20200229_114000.jpg"));
            rows.addRow(Arrays.asList("image/heic", leapInVietnam, "fallback", "holiday.heic"));
            rows.addRow(Arrays.asList("image/jpeg", leapInVietnam, "valid-name-wins", "IMG_2016-03-01.jpg"));
            rows.addRow(Arrays.asList("image/jpeg", leapInVietnam, "current", "IMG_20240229.jpg"));
            rows.addRow(Arrays.asList("image/jpeg", leapInVietnam, "future", "IMG_20280229.jpg"));
            rows.addRow(Arrays.asList("video/mp4", leapInVietnam, "video", "IMG_20200229.mp4"));
            rows.addRow(Arrays.asList(Document.MIME_TYPE_DIR, leapInVietnam, "folder", "20200229"));
            rows.addRow(Arrays.asList("image/jpeg", null, "missing", "undated.jpg"));
            LocketPhotoAnniversary.Results found = LocketPhotoAnniversary.match(rows, LEAP_DAY, ZONE, new CancellationSignal());
            assertEquals(2, found.photos.size());
            assertEquals("newer-old", found.photos.get(0).id);
            assertEquals("fallback", found.photos.get(1).id);
            assertEquals(LocalDate.of(2016, 2, 29), found.photos.get(1).date);
            assertFalse(found.limited);
        }
    }

    @Test public void limitsScansAndResults() throws Exception {
        try (MatrixCursor rows = rows()) {
            for (int i = 0; i < 5000; i++) rows.addRow(Arrays.asList("image/jpeg", null, "id-" + i, "IMG_20160229_" + i + ".jpg"));
            rows.addRow(Arrays.asList("image/jpeg", null, "beyond", "IMG_20200229.jpg"));
            LocketPhotoAnniversary.Results found = LocketPhotoAnniversary.match(rows, LEAP_DAY, ZONE, new CancellationSignal());
            assertTrue(found.limited);
            assertEquals(60, found.photos.size());
            assertEquals(2016, found.photos.get(0).date.getYear());
        }
    }

    @Test public void handlesCancellationAndMissingColumns() {
        try (MatrixCursor rows = rows()) {
            rows.addRow(Arrays.asList("image/jpeg", null, "photo", "IMG_20160229.jpg"));
            CancellationSignal canceled = new CancellationSignal();
            canceled.cancel();
            assertThrows(OperationCanceledException.class, () -> LocketPhotoAnniversary.match(rows, LEAP_DAY, ZONE, canceled));
        }
        try (MatrixCursor missing = new MatrixCursor(new String[]{Document.COLUMN_DISPLAY_NAME})) {
            assertThrows(IOException.class, () -> LocketPhotoAnniversary.match(missing, LEAP_DAY, ZONE, new CancellationSignal()));
        }
    }
    @Test public void studioOpensReadOnlyFolderPickerOnlyWhenGalleryIsActive() {
        LocketSettings.resetAllForTests();
        LocketSettings.init(org.robolectric.RuntimeEnvironment.getApplication());
        LocketSettings.markApplied(LocketPatchFeature.VIDEO_FX.id);
        LocketSettings.setEnabled(LocketPatchFeature.VIDEO_FX, true);
        String label = app.zaxor.aurora.AuroraI18n.localize("Find photos from this day", "Tìm ảnh ngày này");
        try (org.robolectric.android.controller.ActivityController<LocketStudioActivity> activity =
                     org.robolectric.Robolectric.buildActivity(LocketStudioActivity.class).setup()) {
            LocketStudioActivity studio = activity.get();
            org.junit.Assert.assertNull(findButton(studio.getWindow().getDecorView(), label));
            LocketSettings.markApplied(LocketPatchFeature.GALLERY_IMPORT.id);
            LocketSettings.setEnabled(LocketPatchFeature.GALLERY_IMPORT, true);
            activity.pause().resume();
            android.widget.Button button = findButton(studio.getWindow().getDecorView(), label);
            org.junit.Assert.assertNotNull(button);
            button.performClick();
            android.content.Intent picker = org.robolectric.Shadows.shadowOf(studio).getNextStartedActivityForResult().intent;
            assertEquals(android.content.Intent.ACTION_OPEN_DOCUMENT_TREE, picker.getAction());
            assertTrue(picker.getBooleanExtra(android.content.Intent.EXTRA_LOCAL_ONLY, false));
            assertTrue((picker.getFlags() & android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) != 0);
            assertFalse((picker.getFlags() & android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION) != 0);
            LocketSettings.setEnabled(LocketPatchFeature.GALLERY_IMPORT, false);
            activity.pause().resume();
            org.junit.Assert.assertNull(findButton(studio.getWindow().getDecorView(), label));
        } finally {
            LocketSettings.resetAllForTests();
        }
    }

    private static android.widget.Button findButton(android.view.View view, String label) {
        if (view instanceof android.widget.Button && label.contentEquals(((android.widget.Button) view).getText())) {
            return (android.widget.Button) view;
        }
        if (view instanceof android.view.ViewGroup) {
            android.view.ViewGroup group = (android.view.ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                android.widget.Button result = findButton(group.getChildAt(i), label);
                if (result != null) return result;
            }
        }
        return null;
    }

}
