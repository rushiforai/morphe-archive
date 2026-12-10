/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketSecretVault.java
// Java / Android API 26+ / Offline Moment Search & Biometric-Gated Private Secret Vault (filesDir/zaxor_secret_vault)

package app.zaxor.extension.locket;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * Provides fast offline keyword/friend/media-type search over cached {@link LocketBulkSaveManager.MomentItem}
 * archives AND an app-private {@code .nomedia}-isolated Secret Photo Vault ({@code filesDir/zaxor_secret_vault/})
 * gated strictly behind unconditional biometric/PIN verification and canonical sandbox containment.
 */
@SuppressWarnings("unused")
public final class LocketSecretVault {

    public static final String FILTER_ALL = "all";
    public static final String FILTER_PHOTOS = "photos";
    public static final String FILTER_VIDEOS = "videos";

    private static final String VAULT_DIR_NAME = "zaxor_secret_vault";
    private static final String PREF_VAULT_INDEX = "lp_secret_vault_index_json";
    private static final int MAX_VAULT_ITEMS = 80;
    private static final int MAX_IMPORT_BYTES = 24 * 1024 * 1024;
    private static final int MAX_VAULT_EDGE_PX = 2048;

    public static final class VaultEntry {
        public final String id;
        public final String label;
        public final String filePath;
        public final long addedAtMs;

        public VaultEntry(String id, String label, String filePath, long addedAtMs) {
            this.id = id != null ? id : "";
            this.label = label != null ? label : "";
            this.filePath = filePath != null ? filePath : "";
            this.addedAtMs = addedAtMs;
        }
    }

    private LocketSecretVault() {
    }

    public static boolean isFeatureActive() {
        return !LocketPatchesSettings.isPaused()
                && LocketPatchesSettings.isApplied(LocketPatchFeature.MOMENT_SEARCH_VAULT)
                && LocketPatchesSettings.isActive(LocketPatchFeature.MOMENT_SEARCH_VAULT);
    }

    /** Enforces canonical containment inside {@code filesDir/zaxor_secret_vault/}. */
    public static boolean isInsideVaultDir(Context context, File candidate) {
        if (context == null || candidate == null) {
            return false;
        }
        try {
            File baseDir = new File(context.getApplicationContext().getFilesDir(), VAULT_DIR_NAME);
            String baseCanon = baseDir.getCanonicalPath();
            String targetCanon = candidate.getCanonicalPath();
            return targetCanon.startsWith(baseCanon + File.separator);
        } catch (IOException ignored) {
            return false;
        }
    }

    /** Offline instant search over cached Moment items by caption, friend name/@username, and media type. */
    public static List<LocketBulkSaveManager.MomentItem> searchMoments(
            List<LocketBulkSaveManager.MomentItem> source,
            String rawQuery,
            String mediaFilter
    ) {
        List<LocketBulkSaveManager.MomentItem> out = new ArrayList<>();
        if (source == null || source.isEmpty()) {
            return out;
        }
        String q = rawQuery != null ? rawQuery.trim().toLowerCase(Locale.ROOT) : "";
        String f = mediaFilter != null ? mediaFilter.trim().toLowerCase(Locale.US) : FILTER_ALL;
        for (LocketBulkSaveManager.MomentItem m : source) {
            if (m == null) continue;
            boolean isVideo = m.videoUrl != null && !m.videoUrl.isEmpty();
            if (FILTER_PHOTOS.equals(f) && isVideo) continue;
            if (FILTER_VIDEOS.equals(f) && !isVideo) continue;
            if (!q.isEmpty()) {
                String haystack = buildSearchHaystack(m);
                if (!haystack.contains(q)) {
                    continue;
                }
            }
            out.add(m);
        }
        Collections.sort(out, (a, b) -> Long.compare(b.timestampMs, a.timestampMs));
        return out;
    }

    private static String buildSearchHaystack(LocketBulkSaveManager.MomentItem m) {
        StringBuilder sb = new StringBuilder(128);
        if (m.caption != null) sb.append(m.caption).append(' ');
        if (m.authorUid != null) {
            sb.append(m.authorUid).append(' ');
            String display = LocketFriendMuteStore.resolveDisplayName(
                    LocketPatchesSettings.getAppContext(), m.authorUid);
            if (display != null) sb.append(display).append(' ');
        }
        if (m.uid != null) sb.append(m.uid);
        return sb.toString().toLowerCase(Locale.ROOT);
    }

    public static List<VaultEntry> loadVaultEntries() {
        String raw = LocketPatchesSettings.getExtraString(PREF_VAULT_INDEX, "");
        return parseVaultIndex(raw);
    }

    static List<VaultEntry> parseVaultIndex(String raw) {
        List<VaultEntry> out = new ArrayList<>();
        if (raw == null || raw.trim().isEmpty()) return out;
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length() && out.size() < MAX_VAULT_ITEMS; i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                String id = o.optString("id", "").trim();
                String path = o.optString("filePath", "").trim();
                if (id.isEmpty() || path.isEmpty()) continue;
                out.add(new VaultEntry(id, o.optString("label", ""), path, o.optLong("addedAtMs", 0L)));
            }
            Collections.sort(out, (a, b) -> Long.compare(b.addedAtMs, a.addedAtMs));
        } catch (Throwable ignored) {
        }
        return out;
    }

    static String serializeVaultIndex(List<VaultEntry> items) {
        JSONArray arr = new JSONArray();
        if (items != null) {
            for (int i = 0; i < items.size() && i < MAX_VAULT_ITEMS; i++) {
                VaultEntry e = items.get(i);
                try {
                    JSONObject o = new JSONObject();
                    o.put("id", e.id);
                    o.put("label", e.label);
                    o.put("filePath", e.filePath);
                    o.put("addedAtMs", e.addedAtMs);
                    arr.put(o);
                } catch (Throwable ignored) {
                }
            }
        }
        return arr.toString();
    }

    /** Copies and EXIF-scrubs an open image InputStream into the private `.nomedia` Secret Vault. */
    public static VaultEntry importPhotoStreamToVault(Context context, InputStream in, String label) throws IOException {
        if (context == null || in == null) {
            throw new IOException("Invalid vault photo stream");
        }
        byte[] raw = readBounded(in, MAX_IMPORT_BYTES);
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(raw, 0, raw.length, bounds);
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0
                || bounds.outWidth > 16384 || bounds.outHeight > 16384
                || (long) bounds.outWidth * (long) bounds.outHeight > 64_000_000L) {
            throw new IOException("Unsupported or oversized image");
        }
        int sample = 1;
        while ((bounds.outWidth / sample) > MAX_VAULT_EDGE_PX || (bounds.outHeight / sample) > MAX_VAULT_EDGE_PX) {
            sample *= 2;
        }
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inSampleSize = sample;
        Bitmap decoded = BitmapFactory.decodeByteArray(raw, 0, raw.length, opts);
        if (decoded == null) {
            throw new IOException("Failed to decode image");
        }
        try {
            // Re-encoding via JPEG strips all EXIF/GPS camera metadata automatically.
            return saveBitmapToVault(context, decoded,
                    (label != null && !label.trim().isEmpty()) ? label : LocketI18n.tr("Ảnh bí mật", "Secret Photo"));
        } finally {
            if (!decoded.isRecycled()) {
                decoded.recycle();
            }
        }
    }

    /** Copies a SAF photo into the private `.nomedia` Secret Vault directory and records it in the index. */
    public static VaultEntry importPhotoToVault(Context context, Uri uri, String label) throws IOException {
        if (context == null || uri == null) {
            throw new IOException("Invalid vault photo");
        }
        try (InputStream in = context.getContentResolver().openInputStream(uri)) {
            if (in == null) throw new IOException("Cannot read image URI");
            return importPhotoStreamToVault(context, in, label);
        }
    }

    /** Saves an in-memory bitmap directly into the private Secret Vault with MAX_VAULT_ITEMS eviction. */
    public static VaultEntry saveBitmapToVault(Context context, Bitmap bitmap, String label) throws IOException {
        if (context == null || bitmap == null || bitmap.isRecycled()) {
            throw new IOException("Invalid bitmap");
        }
        File dir = ensureVaultDir(context);
        String id = "vault_" + UUID.randomUUID().toString().replace("-", "");
        File dest = new File(dir, id + ".jpg");
        try (FileOutputStream fos = new FileOutputStream(dest)) {
            if (!bitmap.compress(Bitmap.CompressFormat.JPEG, 94, fos)) {
                throw new IOException("JPEG compress failed");
            }
            fos.flush();
        } catch (IOException | RuntimeException e) {
            //noinspection ResultOfMethodCallIgnored
            dest.delete();
            if (e instanceof IOException) throw (IOException) e;
            throw new IOException("Vault write failed", e);
        }
        String safeLabel = (label != null && !label.trim().isEmpty())
                ? label.trim()
                : LocketI18n.tr("Kỷ niệm bí mật", "Secret Moment");
        VaultEntry entry = new VaultEntry(id, safeLabel, dest.getAbsolutePath(), System.currentTimeMillis());
        List<VaultEntry> list = loadVaultEntries();
        while (list.size() >= MAX_VAULT_ITEMS) {
            VaultEntry oldest = list.remove(list.size() - 1);
            deleteVaultFileSafe(context, oldest.filePath);
        }
        list.add(0, entry);
        LocketPatchesSettings.setExtraString(context, PREF_VAULT_INDEX, serializeVaultIndex(list));
        return entry;
    }

    public static void deleteVaultEntry(Context context, String id) {
        if (id == null || id.isEmpty()) return;
        List<VaultEntry> list = loadVaultEntries();
        List<VaultEntry> kept = new ArrayList<>();
        for (VaultEntry e : list) {
            if (id.equals(e.id)) {
                deleteVaultFileSafe(context, e.filePath);
            } else {
                kept.add(e);
            }
        }
        LocketPatchesSettings.setExtraString(context, PREF_VAULT_INDEX, serializeVaultIndex(kept));
    }

    private static File ensureVaultDir(Context context) throws IOException {
        File dir = new File(context.getApplicationContext().getFilesDir(), VAULT_DIR_NAME);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IOException("Cannot create vault dir");
        }
        File nomedia = new File(dir, ".nomedia");
        if (!nomedia.exists()) {
            try {
                //noinspection ResultOfMethodCallIgnored
                nomedia.createNewFile();
            } catch (IOException ignored) {
            }
        }
        return dir;
    }

    private static void deleteVaultFileSafe(Context context, String filePath) {
        if (context == null || filePath == null || filePath.isEmpty()) return;
        try {
            File f = new File(filePath);
            if (isInsideVaultDir(context, f) && f.isFile()) {
                //noinspection ResultOfMethodCallIgnored
                f.delete();
            }
        } catch (Throwable ignored) {
        }
    }

    private static byte[] readBounded(InputStream in, int maxBytes) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream(8192);
        byte[] buf = new byte[16384];
        int total = 0;
        int n;
        while ((n = in.read(buf)) > 0) {
            total += n;
            if (total > maxBytes) {
                throw new IOException("File exceeds 24 MB safety limit");
            }
            baos.write(buf, 0, n);
        }
        return baos.toByteArray();
    }
}
