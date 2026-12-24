package fr.josselinonduty.snapchat.tools;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * CC08 draft snapshot store for the Photo Snap composer. Saves the current edited working copy
 * plus filter/caption/edit metadata into app-private files. Recovery is always offered explicitly;
 * nothing here sends or publishes.
 */
public final class PhotoDraftStore {
    private PhotoDraftStore() {}

    public static final class Draft {
        public String caption = "";
        public int filterIndex = 0;
        public int editDepth = 0;
        public long savedAt = 0L;
        public int width = 0;
        public int height = 0;
        public String sourceUri = "";
    }

    private static File dir(Context c) {
        File d = new File(c.getFilesDir(), "chapchap_photo_drafts");
        if (!d.exists()) d.mkdirs();
        return d;
    }

    public static File metaFile(Context c) { return new File(dir(c), "photo_draft.json"); }
    public static File imageFile(Context c) { return new File(dir(c), "photo_draft.png"); }

    public static synchronized boolean save(Context c, Bitmap bitmap, Draft draft) {
        if (c == null || bitmap == null || draft == null) return false;
        File tmp = new File(dir(c), "photo_draft.png.tmp");
        File img = imageFile(c);
        try {
            try (FileOutputStream fos = new FileOutputStream(tmp)) {
                if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos)) {
                    tmp.delete();
                    return false;
                }
                fos.flush();
            }
            if (img.exists()) img.delete();
            if (!tmp.renameTo(img)) {
                tmp.delete();
                return false;
            }
            JSONObject o = new JSONObject();
            o.put("caption", draft.caption == null ? "" : draft.caption);
            o.put("filterIndex", draft.filterIndex);
            o.put("editDepth", draft.editDepth);
            o.put("savedAt", draft.savedAt == 0L ? System.currentTimeMillis() : draft.savedAt);
            o.put("width", draft.width);
            o.put("height", draft.height);
            o.put("sourceUri", draft.sourceUri == null ? "" : draft.sourceUri);
            try (FileOutputStream fos = new FileOutputStream(metaFile(c))) {
                fos.write(o.toString().getBytes("UTF-8"));
                fos.flush();
            }
            return true;
        } catch (Throwable ignored) {
            try { tmp.delete(); } catch (Throwable ignored2) {}
            return false;
        }
    }

    public static synchronized boolean hasDraft(Context c) {
        return c != null && metaFile(c).exists() && imageFile(c).exists() && imageFile(c).length() > 0;
    }

    public static synchronized Draft loadMeta(Context c) {
        if (!hasDraft(c)) return null;
        try {
            byte[] data = readAll(metaFile(c));
            JSONObject o = new JSONObject(new String(data, "UTF-8"));
            Draft d = new Draft();
            d.caption = o.optString("caption", "");
            d.filterIndex = o.optInt("filterIndex", 0);
            d.editDepth = o.optInt("editDepth", 0);
            d.savedAt = o.optLong("savedAt", 0L);
            d.width = o.optInt("width", 0);
            d.height = o.optInt("height", 0);
            d.sourceUri = o.optString("sourceUri", "");
            return d;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static synchronized Bitmap loadBitmap(Context c) {
        if (!hasDraft(c)) return null;
        try {
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
            return BitmapFactory.decodeFile(imageFile(c).getAbsolutePath(), opts);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static synchronized void clear(Context c) {
        if (c == null) return;
        try { metaFile(c).delete(); } catch (Throwable ignored) {}
        try { imageFile(c).delete(); } catch (Throwable ignored) {}
        try { new File(dir(c), "photo_draft.png.tmp").delete(); } catch (Throwable ignored) {}
    }

    public static String describe(Draft d) {
        if (d == null) return "No photo draft";
        String when = d.savedAt > 0 ? new SimpleDateFormat("MMM d, HH:mm", Locale.US).format(new Date(d.savedAt)) : "unknown time";
        String filter = CameraPresets.labelFor(d.filterIndex);
        String dims = d.width > 0 && d.height > 0 ? (d.width + " x " + d.height) : "size unknown";
        StringBuilder sb = new StringBuilder();
        sb.append("Saved ").append(when).append(" · ").append(dims)
                .append(" · filter ").append(filter);
        if (d.editDepth > 0) sb.append(" · edits ").append(d.editDepth);
        if (d.caption != null && !d.caption.trim().isEmpty()) sb.append(" · caption: ").append(d.caption.trim());
        return sb.toString();
    }

    private static byte[] readAll(File f) throws Exception {
        try (InputStream in = new FileInputStream(f)) {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) > 0) bos.write(buf, 0, n);
            return bos.toByteArray();
        }
    }

    public static String runSelfTest(Context c) {
        int pass = 0, fail = 0;
        StringBuilder sb = new StringBuilder();
        // Preserve any real draft across the test.
        boolean hadDraft = hasDraft(c);
        byte[] oldMeta = null, oldImg = null;
        try {
            if (hadDraft) {
                oldMeta = readAll(metaFile(c));
                oldImg = readAll(imageFile(c));
            } else {
                clear(c);
            }
            Bitmap bmp = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888);
            bmp.eraseColor(0xFF123456);
            Draft d = new Draft();
            d.caption = "Story caption";
            d.filterIndex = 4;
            d.editDepth = 2;
            d.width = 16;
            d.height = 16;
            d.savedAt = 1_765_000_000_000L;
            boolean saved = save(c, bmp, d);
            bmp.recycle();
            Draft loaded = loadMeta(c);
            Bitmap img = loadBitmap(c);
            boolean ok = saved && hasDraft(c) && loaded != null
                    && "Story caption".equals(loaded.caption) && loaded.filterIndex == 4 && loaded.editDepth == 2
                    && loaded.width == 16 && loaded.height == 16
                    && img != null && img.getWidth() == 16 && img.getHeight() == 16 && img.getPixel(0, 0) == 0xFF123456;
            if (img != null) img.recycle();
            sb.append((ok ? "PASS " : "FAIL ") + "draft_save_restore_meta_bitmap\n");
            if (ok) pass++; else fail++;

            String desc = describe(loaded);
            boolean descOk = desc.contains("Sepia") && desc.contains("edits 2") && desc.contains("caption: Story caption")
                    && desc.contains("16 x 16");
            sb.append((descOk ? "PASS " : "FAIL ") + "draft_description_caption_filter_edits\n");
            if (descOk) pass++; else fail++;

            clear(c);
            boolean cleared = !hasDraft(c) && loadMeta(c) == null && loadBitmap(c) == null;
            sb.append((cleared ? "PASS " : "FAIL ") + "draft_discard_clears_files\n");
            if (cleared) pass++; else fail++;
        } catch (Throwable e) {
            sb.append("FAIL draft_selftest_exception_" + e.getClass().getSimpleName() + "\n");
            fail++;
        } finally {
            try {
                clear(c);
                if (hadDraft && oldMeta != null && oldImg != null) {
                    try (FileOutputStream m = new FileOutputStream(metaFile(c))) { m.write(oldMeta); }
                    try (FileOutputStream i = new FileOutputStream(imageFile(c))) { i.write(oldImg); }
                }
            } catch (Throwable ignored) {}
        }
        return "SUMMARY passed=" + pass + " failed=" + fail + " total=" + (pass + fail) + "\n" + sb;
    }
}
