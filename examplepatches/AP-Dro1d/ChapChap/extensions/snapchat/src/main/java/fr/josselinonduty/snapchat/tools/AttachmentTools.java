package fr.josselinonduty.snapchat.tools;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.provider.OpenableColumns;
import android.database.Cursor;
import android.net.Uri;

import java.io.ByteArrayOutputStream;
import java.util.Locale;

import fr.josselinonduty.snapchat.Prefs;

/** BC25/BC45/BC46 attachment labels, compression preview and neutral upload names. */
public final class AttachmentTools {
    private AttachmentTools() {}

    public static String formatBytes(long bytes) {
        if (bytes < 0) return "unavailable";
        if (bytes < 1024L) return bytes + " B";
        double kb = bytes / 1024.0;
        if (kb < 1024.0) return String.format(Locale.US, "%.1f KB", kb);
        return String.format(Locale.US, "%.2f MB", kb / 1024.0);
    }

    public static String sizeLabel(long bytes) {
        return bytes < 0 ? "Size unavailable" : formatBytes(bytes);
    }

    /** BC46: neutral copy name preserving only the extension; original file untouched. */
    public static String neutralName(String originalName, long stamp) {
        String ext = "jpg";
        if (originalName != null) {
            int dot = originalName.lastIndexOf('.');
            if (dot >= 0 && dot < originalName.length() - 1) {
                String candidate = originalName.substring(dot + 1).replaceAll("[^A-Za-z0-9]", "");
                if (!candidate.isEmpty() && candidate.length() <= 8) ext = candidate.toLowerCase(Locale.US);
            }
        }
        return "upload_" + stamp + "." + ext;
    }

    /** BC52: full-quality choice uses inSampleSize 1; standard copy downsamples by powers of two. */
    public static int sampleSizeFor(int maxDim, int maxEdge, boolean fullQuality) {
        if (fullQuality || maxDim <= 0 || maxEdge <= 0) return 1;
        int sample = 1;
        while (maxDim / sample > maxEdge) sample *= 2;
        return sample;
    }

    public static String deliveredDimensions(int w, int h, int maxEdge, boolean fullQuality) {
        int sample = sampleSizeFor(Math.max(w, h), maxEdge, fullQuality);
        return Math.max(1, w / sample) + " x " + Math.max(1, h / sample);
    }

    public static String fullQualityLabel(boolean fullQuality, boolean fallback, int w, int h) {
        if (!fullQuality) return "Standard copy \u00b7 " + w + " x " + h;
        if (fallback) return "Full resolution unavailable \u00b7 fallback " + w + " x " + h;
        return "Full-quality original \u00b7 " + w + " x " + h + " \u00b7 higher memory/data use";
    }

    public static String fullQualityWarning() {
        return "Full-quality decodes the original resolution where available; uses more memory and data on handoff. Falls back to the capped copy if decoding fails.";
    }

    public static long estimateJpegBytes(Bitmap bmp, int quality) {
        if (bmp == null) return -1L;
        try {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            boolean ok = bmp.compress(Bitmap.CompressFormat.JPEG, Math.max(1, Math.min(100, quality)), bos);
            return ok ? bos.size() : -1L;
        } catch (Throwable ignored) {
            return -1L;
        }
    }

    public static final class SourceInfo {
        public String displayName = "";
        public long size = -1L;
    }

    public static SourceInfo query(Context c, Uri uri) {
        SourceInfo out = new SourceInfo();
        if (c == null || uri == null) return out;
        Cursor cur = null;
        try {
            cur = c.getContentResolver().query(uri, new String[]{OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE}, null, null, null);
            if (cur != null && cur.moveToFirst()) {
                int ni = cur.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                int si = cur.getColumnIndex(OpenableColumns.SIZE);
                if (ni >= 0 && !cur.isNull(ni)) out.displayName = cur.getString(ni);
                if (si >= 0 && !cur.isNull(si)) out.size = cur.getLong(si);
            }
        } catch (Throwable ignored) {
        } finally {
            if (cur != null) try { cur.close(); } catch (Throwable ignored) {}
        }
        if (out.displayName == null) out.displayName = "";
        return out;
    }

    public static String runSelfTest(Context c) {
        int pass = 0, fail = 0;
        StringBuilder sb = new StringBuilder();
        boolean fmt = "512 B".equals(formatBytes(512)) && "1.0 KB".equals(formatBytes(1024))
                && "1.00 MB".equals(formatBytes(1024L * 1024L)) && "unavailable".equals(formatBytes(-1));
        sb.append((fmt ? "PASS " : "FAIL ") + "attachment_size_format\n"); if (fmt) pass++; else fail++;
        String n1 = neutralName("private_family_photo.PNG", 1234L);
        String n2 = neutralName("secret.jpeg", 99L);
        boolean neutral = "upload_1234.png".equals(n1) && "upload_99.jpeg".equals(n2)
                && !n1.contains("private") && !n2.contains("secret");
        sb.append((neutral ? "PASS " : "FAIL ") + "private_upload_name_keeps_extension\n"); if (neutral) pass++; else fail++;
        boolean bmpOk = false;
        long q92 = -1, q40 = -1;
        try {
            Bitmap bmp = Bitmap.createBitmap(160, 160, Bitmap.Config.ARGB_8888);
            for (int y = 0; y < 160; y++) for (int x = 0; x < 160; x++) {
                int r = (x * 17 + y * 3) & 255, g = (x * 5 + y * 11) & 255, b = ((x ^ y) * 9) & 255;
                bmp.setPixel(x, y, Color.rgb(r, g, b));
            }
            q92 = estimateJpegBytes(bmp, 92);
            q40 = estimateJpegBytes(bmp, 40);
            bmpOk = q92 > 0 && q40 > 0 && q40 <= q92;
            bmp.recycle();
        } catch (Throwable ignored) {
        }
        sb.append((bmpOk ? "PASS " : "FAIL ") + "compression_estimate_selectable\n"); if (bmpOk) pass++; else fail++;
        boolean selected = Prefs.BC_ATTACH_COMPRESS.equals("bc_attach_compress")
                && Prefs.BC_PRIVATE_UPLOAD_NAME.equals("bc_private_upload_name");
        sb.append((selected ? "PASS " : "FAIL ") + "attachment_pref_keys_stable\n"); if (selected) pass++; else fail++;
        int stdSample = sampleSizeFor(4000, 1440, false);
        int fullSample = sampleSizeFor(4000, 1440, true);
        String stdDims = deliveredDimensions(4000, 3000, 1440, false);
        String fullDims = deliveredDimensions(4000, 3000, 1440, true);
        String fullLabel = fullQualityLabel(true, false, 4000, 3000);
        String fallbackLabel = fullQualityLabel(true, true, 1000, 750);
        String stdLabel = fullQualityLabel(false, false, 1000, 750);
        boolean qualityOk = stdSample == 4 && fullSample == 1 && "1000 x 750".equals(stdDims)
                && "4000 x 3000".equals(fullDims) && fullLabel.contains("higher memory/data use")
                && fallbackLabel.contains("fallback") && stdLabel.startsWith("Standard copy")
                && Prefs.BC_FULL_QUALITY.equals("bc_full_quality");
        sb.append((qualityOk ? "PASS " : "FAIL ") + "full_quality_sample_and_label\n"); if (qualityOk) pass++; else fail++;
        return "SUMMARY passed=" + pass + " failed=" + fail + " total=" + (pass + fail) + "\n" + sb;
    }
}
