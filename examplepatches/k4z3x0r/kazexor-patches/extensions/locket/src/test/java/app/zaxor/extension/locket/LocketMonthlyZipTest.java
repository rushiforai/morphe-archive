/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import android.database.MatrixCursor;
import android.os.CancellationSignal;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InterruptedIOException;
import java.time.Instant;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.List;
import java.util.zip.ZipInputStream;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
public class LocketMonthlyZipTest {
    @Test public void matchesNamedDatesThenLocalModifiedDateAndSkipsDuplicates() throws Exception {
        try (MatrixCursor rows = new MatrixCursor(LocketMonthlyZip.COLUMNS)) {
            long boundary = Instant.parse("2026-04-01T01:00:00Z").toEpochMilli();
            rows.addRow(new Object[]{"inside", "IMG_2026-03-24.jpg", "image/jpeg", 0});
            rows.addRow(new Object[]{"fallback", "video.mp4", "video/mp4", boundary});
            rows.addRow(new Object[]{"outside", "IMG_2026-04-01.jpg", "image/jpeg", boundary});
            rows.addRow(new Object[]{"inside", "IMG_2026-03-24.jpg", "image/jpeg", boundary});
            rows.addRow(new Object[]{"other", "note_2026-03-24.txt", "text/plain", boundary});
            rows.addRow(new Object[]{"undated", "IMG.jpg", "image/jpeg", null});
            List<LocketMonthlyZip.Media> files = LocketMonthlyZip.select(rows,
                    YearMonth.of(2026, 3), ZoneId.of("America/Los_Angeles"), new CancellationSignal());
            assertEquals(2, files.size());
            assertEquals("inside", files.get(0).id);
            assertEquals("fallback", files.get(1).id);
        }
    }

    @Test public void writesExactBytesWithoutUsingProviderIdsAsEntryNames() throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        LocketMonthlyZip.write(out, sample(), file -> new ByteArrayInputStream(new byte[]{3, 5}), () -> {});
        try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(out.toByteArray()))) {
            assertEquals("001.jpg", zip.getNextEntry().getName());
            assertEquals(3, zip.read());
            assertEquals(5, zip.read());
            assertEquals(-1, zip.read());
            assertEquals("002.mp4", zip.getNextEntry().getName());
            assertNull(zip.getNextEntry());
        }
    }

    @Test(expected = InterruptedIOException.class)
    public void cancellationStopsBeforeOpeningAnyMedia() throws Exception {
        LocketMonthlyZip.write(new ByteArrayOutputStream(), sample(), file -> {
            fail("Cancelled archive opened media");
            return null;
        }, () -> { throw new InterruptedIOException(); });
    }

    @Test(expected = IOException.class)
    public void anEmptySourceFailsTheArchive() throws Exception {
        LocketMonthlyZip.write(new ByteArrayOutputStream(), sample(), file -> new ByteArrayInputStream(new byte[0]), () -> {});
    }

    private static List<LocketMonthlyZip.Media> sample() {
        return Arrays.asList(new LocketMonthlyZip.Media("../../private", "jpg"), new LocketMonthlyZip.Media("clip", "mp4"));
    }
}
