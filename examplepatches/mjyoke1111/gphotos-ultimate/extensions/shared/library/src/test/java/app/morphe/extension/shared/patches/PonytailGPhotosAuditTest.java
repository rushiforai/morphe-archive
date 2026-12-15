package app.morphe.extension.shared.patches;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import app.morphe.extension.shared.patches.toolkit.StorageScanner;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Calendar;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.Test;

public class PonytailGPhotosAuditTest {

    @Test
    public void parseDateFromFilenameSupportsAllFormatsAndNull() {
        assertNull(StorageScanner.parseDateFromFilename(null));
        assertNull(StorageScanner.parseDateFromFilename("   "));
        assertNull(StorageScanner.parseDateFromFilename("vacation_photo.jpg"));

        Long dt = StorageScanner.parseDateFromFilename("/DCIM/Camera/PXL_20240715_143022.jpg");
        assertNotNull(dt);
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(dt);
        assertEquals(2024, c.get(Calendar.YEAR));
        assertEquals(Calendar.JULY, c.get(Calendar.MONTH));
        assertEquals(15, c.get(Calendar.DAY_OF_MONTH));
        assertEquals(14, c.get(Calendar.HOUR_OF_DAY));
        assertEquals(30, c.get(Calendar.MINUTE));
        assertEquals(22, c.get(Calendar.SECOND));

        Long dOnly = StorageScanner.parseDateFromFilename("IMG-2023-11-04-WA0001.jpg");
        assertNotNull(dOnly);
        c.setTimeInMillis(dOnly);
        assertEquals(2023, c.get(Calendar.YEAR));
        assertEquals(Calendar.NOVEMBER, c.get(Calendar.MONTH));
        assertEquals(4, c.get(Calendar.DAY_OF_MONTH));

        assertEquals(Long.valueOf(1700000000123L),
                StorageScanner.parseDateFromFilename("snap_1700000000123.jpg"));
        assertEquals(Long.valueOf(1700000000000L),
                StorageScanner.parseDateFromFilename("export_1700000000.png"));
    }

    @Test
    public void patternCacheIsBoundedAndHandlesInvalidRegex() {
        StorageScanner.clearSchemaCache();
        assertNull(StorageScanner.getCachedPattern(null));
        assertNull(StorageScanner.getCachedPattern(""));
        assertNull(StorageScanner.getCachedPattern("[unclosed"));

        Pattern p0 = StorageScanner.getCachedPattern("alpha_0");
        assertNotNull(p0);
        assertSame(p0, StorageScanner.getCachedPattern("alpha_0"));

        for (int i = 0; i < 400; i++) {
            assertNotNull(StorageScanner.getCachedPattern("pattern_entry_" + i));
        }
        // After 400 unique entries, the 256-entry LRU cache must have evicted pattern_entry_0
        // (so re-fetching compiles a fresh instance instead of growing unboundedly).
        Pattern recompiled = StorageScanner.getCachedPattern("pattern_entry_0");
        assertNotNull(recompiled);
        assertTrue(recompiled != p0);
        StorageScanner.clearSchemaCache();
    }

    @Test
    public void cdnAssetDownloaderSha1AndHexMatchesStandardVectors() throws Exception {
        assertEquals("000f10ff", CdnAssetDownloader.bytesToHex(new byte[]{0x00, 0x0f, 0x10, (byte) 0xff}));
        File tmp = File.createTempFile("cdn-sha1-test-", ".bin");
        try {
            try (FileOutputStream fos = new FileOutputStream(tmp)) {
                fos.write("abc".getBytes(StandardCharsets.US_ASCII));
            }
            assertEquals("a9993e364706816aba3e25717850c26c9cd0d89d", CdnAssetDownloader.calculateSha1(tmp));
        } finally {
            tmp.delete();
        }
    }

    @Test
    public void benchmarkHoistedFilenameRegexAndHexConversion() {
        String[] samples = new String[]{
                "/DCIM/Camera/PXL_20240715_143022.jpg",
                "/DCIM/IMG-2023-11-04-WA0001.jpg",
                "/Download/snap_1700000000123.jpg",
                "/Download/export_1700000000.png",
                "/Pictures/no_date_here_sample.webp"
        };
        int iters = 20_000;
        long checksumBefore = 0;
        long checksumAfter = 0;

        // Warmup
        for (int i = 0; i < 2_000; i++) {
            StorageScanner.parseDateFromFilename(samples[i % samples.length]);
            legacyParseDate(samples[i % samples.length]);
        }

        long t0 = System.nanoTime();
        for (int i = 0; i < iters; i++) {
            Long v = legacyParseDate(samples[i % samples.length]);
            if (v != null) checksumBefore += v;
        }
        long beforeNs = System.nanoTime() - t0;

        long t1 = System.nanoTime();
        for (int i = 0; i < iters; i++) {
            Long v = StorageScanner.parseDateFromFilename(samples[i % samples.length]);
            if (v != null) checksumAfter += v;
        }
        long afterNs = System.nanoTime() - t1;
        assertEquals(checksumBefore, checksumAfter);

        byte[] digest = new byte[20];
        for (int i = 0; i < digest.length; i++) digest[i] = (byte) (i * 13 + 7);
        int hexIters = 100_000;
        for (int i = 0; i < 5_000; i++) {
            legacyBytesToHex(digest);
            CdnAssetDownloader.bytesToHex(digest);
        }
        long h0 = System.nanoTime();
        String hb = "";
        for (int i = 0; i < hexIters; i++) hb = legacyBytesToHex(digest);
        long hexBeforeNs = System.nanoTime() - h0;

        long h1 = System.nanoTime();
        String ha = "";
        for (int i = 0; i < hexIters; i++) ha = CdnAssetDownloader.bytesToHex(digest);
        long hexAfterNs = System.nanoTime() - h1;
        assertEquals(hb, ha);

        System.out.printf("BENCH_GPHOTOS_FILENAME_DATE before_ms=%.2f after_ms=%.2f speedup=%.2fx%n",
                beforeNs / 1e6, afterNs / 1e6, (double) beforeNs / Math.max(1L, afterNs));
        System.out.printf("BENCH_GPHOTOS_SHA1_HEX before_ms=%.2f after_ms=%.2f speedup=%.2fx%n",
                hexBeforeNs / 1e6, hexAfterNs / 1e6, (double) hexBeforeNs / Math.max(1L, hexAfterNs));
    }

    private static String legacyBytesToHex(byte[] hash) {
        StringBuilder sb = new StringBuilder(hash.length * 2);
        for (byte b : hash) {
            sb.append(String.format("%02x", b & 0xff));
        }
        return sb.toString();
    }

    private static Long legacyParseDate(String filename) {
        if (filename == null || filename.trim().isEmpty()) return null;
        String baseName = new File(filename).getName();
        int dot = baseName.lastIndexOf('.');
        if (dot > 0) baseName = baseName.substring(0, dot);
        Pattern p1 = Pattern.compile(".*?(20\\d{2}|19\\d{2})[-_]?([01]\\d)[-_]?([0-3]\\d)[_T -]?([0-2]\\d)[-_:.]?([0-5]\\d)[-_:.]?([0-5]\\d).*");
        Matcher m1 = p1.matcher(baseName);
        if (m1.matches()) {
            Calendar cal = Calendar.getInstance();
            cal.set(Integer.parseInt(m1.group(1)), Integer.parseInt(m1.group(2)) - 1, Integer.parseInt(m1.group(3)),
                    Integer.parseInt(m1.group(4)), Integer.parseInt(m1.group(5)), Integer.parseInt(m1.group(6)));
            cal.set(Calendar.MILLISECOND, 0);
            return cal.getTimeInMillis();
        }
        Pattern p2 = Pattern.compile(".*?(20\\d{2}|19\\d{2})[-_]?([01]\\d)[-_]?([0-3]\\d).*");
        Matcher m2 = p2.matcher(baseName);
        if (m2.matches()) {
            Calendar cal = Calendar.getInstance();
            cal.set(Integer.parseInt(m2.group(1)), Integer.parseInt(m2.group(2)) - 1, Integer.parseInt(m2.group(3)), 12, 0, 0);
            cal.set(Calendar.MILLISECOND, 0);
            return cal.getTimeInMillis();
        }
        Pattern p3 = Pattern.compile(".*?(1[5-8]\\d{11})(?:\\D.*)?$");
        Matcher m3 = p3.matcher(baseName);
        if (m3.matches()) {
            return Long.parseLong(m3.group(1));
        }
        Pattern p4 = Pattern.compile(".*?(1[5-8]\\d{8})(?:\\D.*)?$");
        Matcher m4 = p4.matcher(baseName);
        if (m4.matches()) {
            return Long.parseLong(m4.group(1)) * 1000L;
        }
        return null;
    }
}
