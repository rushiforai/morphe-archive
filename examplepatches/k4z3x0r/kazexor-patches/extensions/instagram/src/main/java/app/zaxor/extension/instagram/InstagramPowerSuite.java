/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/instagram/src/main/java/app/zaxor/extension/instagram/InstagramPowerSuite.java
// Java / Android API 26+ / Clean-room Instagram Killer Features Suite (HD Saver, Reels Speed/Story Freeze, Action Guard, Copy/Translate, Recalled DM Vault)

package app.zaxor.extension.instagram;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Clean-room runtime suite powering Instagram X0R's 5 flagship power features:
 * 1. HD Media, Reels, Story & Avatar Saver (MediaStore scoped storage API 26–38)
 * 2. Reels Seekbar, Speed (0.5x–2.5x) & Disable Story Auto-Advance
 * 3. Accidental Like, Follow & Call Confirmation Guard
 * 4. Bio / Comment Copy & Inline Quick Translator
 * 5. Recalled DM Vault & View-Once Archive (on-device, capped at 500 entries)
 */
@SuppressWarnings("unused")
public final class InstagramPowerSuite {

    private static final String VAULT_PREFS = "x0r_ig_power_vault";
    private static final String KEY_REELS_SPEED = "ig_reels_speed_x100";
    private static final String KEY_STORY_FREEZE = "ig_story_auto_advance_paused";
    private static final String KEY_GUARD_LIKE = "ig_guard_like";
    private static final String KEY_GUARD_FOLLOW = "ig_guard_follow";
    private static final String KEY_GUARD_CALL = "ig_guard_call";
    private static final String KEY_DM_VAULT_JSON = "ig_recalled_dm_entries";
    private static final String TAG_INSTANTS_BAR = "kazexor_ig_instants_bar";
    private static final int MAX_DM_ENTRIES = 500;
    private static final int MAX_CAPTURED_URLS = 40;

    private static final ExecutorService IO_EXEC = Executors.newSingleThreadExecutor();
    private static final CopyOnWriteArrayList<String> CAPTURED_MEDIA_URLS = new CopyOnWriteArrayList<>();

    private InstagramPowerSuite() {
    }

    private static SharedPreferences vaultPrefs(Context ctx) {
        Context c = ctx != null ? ctx.getApplicationContext() : InstagramSettings.getAppContext();
        if (c == null) return null;
        try {
            return c.getSharedPreferences(VAULT_PREFS, Context.MODE_PRIVATE);
        } catch (Throwable ignored) {
            return null;
        }
    }

    // ── 1. HD Media, Reels, Story & Avatar Saver ─────────────────────────────

    public static void recordMediaUrl(String url) {
        if (url == null || url.isEmpty()) return;
        if (!url.startsWith("https://")) return;
        if (CAPTURED_MEDIA_URLS.contains(url)) return;
        CAPTURED_MEDIA_URLS.add(0, url);
        while (CAPTURED_MEDIA_URLS.size() > MAX_CAPTURED_URLS) {
            CAPTURED_MEDIA_URLS.remove(CAPTURED_MEDIA_URLS.size() - 1);
        }
    }

    /**
     * Passively observes high-resolution photo, video, Reels, QuickSnap/Instants, and voice-note CDN streams
     * from TigonRequestBuilder (zero hardcoded obfuscated classes) whenever any media saver toggle is active.
     */
    public static void observeTigonMediaUrl(String rawUrl) {
        if (rawUrl == null || !rawUrl.startsWith("https://")) return;
        if (!isAnyMediaHarvestFeatureActive()) return;
        String lower = rawUrl.toLowerCase(Locale.ROOT);
        if (!lower.contains("cdninstagram.com") && !lower.contains("fbcdn.net")) return;
        boolean isMedia = lower.contains(".mp4") || lower.contains(".jpg")
                || lower.contains(".jpeg") || lower.contains(".webp")
                || lower.contains(".m4a") || lower.contains(".aac");
        if (isMedia) {
            recordMediaUrl(rawUrl);
        }
    }

    public static boolean isAnyMediaHarvestFeatureActive() {
        return InstagramSettings.isFeatureActive(InstagramPatchFeature.HD_MEDIA_AVATAR_SAVER)
                || InstagramSettings.isFeatureActive(InstagramPatchFeature.SMART_NAMING_BATCH_SAVER)
                || InstagramSettings.isFeatureActive(InstagramPatchFeature.BATCH_CAROUSEL_MEDIA_SAVER)
                || InstagramSettings.isFeatureActive(InstagramPatchFeature.SAVE_INSTANTS_TO_GALLERY)
                || InstagramSettings.isFeatureActive(InstagramPatchFeature.SAVE_DM_PHOTOS_VIDEOS)
                || InstagramSettings.isFeatureActive(InstagramPatchFeature.SAVE_DM_VOICE_NOTES)
                || InstagramSettings.isFeatureActive(InstagramPatchFeature.SAVE_COMMENT_PHOTOS_GIFS)
                || InstagramSettings.isFeatureActive(InstagramPatchFeature.FULL_HIGHLIGHT_ARCHIVER);
    }

    public static List<String> getCapturedMediaUrlsSnapshot() {
        return new ArrayList<>(CAPTURED_MEDIA_URLS);
    }

    /**
     * Issue #205: Attaches visible 1-tap Save Instant & Upload from Gallery pills whenever a verified
     * QuickSnap / Instants surface (detected purely via resource entry names & class names, zero hex IDs) is active.
     */
    public static void syncInstantsActionOverlay(final Activity activity) {
        if (activity == null || activity instanceof InstagramSettingsActivity) return;
        Window w = activity.getWindow();
        if (w == null || !(w.getDecorView() instanceof ViewGroup)) return;
        ViewGroup decor = (ViewGroup) w.getDecorView();
        View existing = decor.findViewWithTag(TAG_INSTANTS_BAR);

        boolean canSave = InstagramSettings.isFeatureActive(InstagramPatchFeature.SAVE_INSTANTS_TO_GALLERY);
        boolean canUpload = InstagramSettings.isFeatureActive(InstagramPatchFeature.UPLOAD_INSTANTS_FROM_GALLERY);
        if ((!canSave && !canUpload) || !isQuickSnapSurfaceVisible(activity, decor, 0)) {
            if (existing != null) decor.removeView(existing);
            return;
        }
        if (existing != null) return;

        final boolean vi = InstagramSettings.isVietnamese();
        final float dp = activity.getResources().getDisplayMetrics().density;
        LinearLayout bar = new LinearLayout(activity);
        bar.setTag(TAG_INSTANTS_BAR);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable barBg = new GradientDrawable();
        barBg.setColor(0xD80F172A);
        barBg.setCornerRadius(20 * dp);
        barBg.setStroke(Math.max(1, Math.round(dp)), 0x88E1306C);
        bar.setBackground(barBg);
        int padH = Math.round(10 * dp);
        int padV = Math.round(6 * dp);
        bar.setPadding(padH, padV, padH, padV);
        bar.setElevation(8f * dp);

        if (canSave) {
            TextView saveBtn = new TextView(activity);
            saveBtn.setText(vi ? "⬇ Lưu Instant" : "⬇ Save Instant");
            saveBtn.setTextColor(Color.WHITE);
            saveBtn.setTextSize(11.5f);
            saveBtn.setTypeface(Typeface.DEFAULT_BOLD);
            saveBtn.setPadding(Math.round(8 * dp), Math.round(4 * dp), Math.round(8 * dp), Math.round(4 * dp));
            saveBtn.setOnClickListener(v -> saveLatestInstantOrOpenVault(activity, vi));
            bar.addView(saveBtn);
        }

        if (canUpload) {
            TextView upBtn = new TextView(activity);
            upBtn.setText(vi ? "🖼 Tải ảnh lên" : "🖼 Gallery Upload");
            upBtn.setTextColor(0xFF38BDF8);
            upBtn.setTextSize(11.5f);
            upBtn.setTypeface(Typeface.DEFAULT_BOLD);
            upBtn.setPadding(Math.round(8 * dp), Math.round(4 * dp), Math.round(8 * dp), Math.round(4 * dp));
            upBtn.setOnClickListener(v -> launchGalleryUploadForInstants(activity, vi));
            bar.addView(upBtn);
        }

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        lp.bottomMargin = Math.round(108 * dp);
        decor.addView(bar, lp);
    }

    public static void saveLatestInstantOrOpenVault(final Activity activity, final boolean vi) {
        if (activity == null || activity.isFinishing()) return;
        if (CAPTURED_MEDIA_URLS.size() == 1) {
            downloadMediaToGallery(activity, CAPTURED_MEDIA_URLS.get(0), vi);
        } else {
            openMediaSaverDialog(activity, vi);
        }
    }

    public static void launchGalleryUploadForInstants(final Activity activity, final boolean vi) {
        if (activity == null || activity.isFinishing()) return;
        try {
            Intent pick = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            pick.setType("image/*");
            activity.startActivity(Intent.createChooser(pick,
                    vi ? "Chọn ảnh Thư viện cho Instants / QuickSnap" : "Pick Gallery Photo for Instants"));
        } catch (Throwable ignored) {
            Toast.makeText(activity,
                    vi ? "Không mở được Thư viện ảnh trên thiết bị này" : "Could not open device Gallery picker",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private static boolean isQuickSnapSurfaceVisible(Context ctx, View v, int depth) {
        if (v == null || depth > 14 || v.getVisibility() != View.VISIBLE) return false;
        String cls = v.getClass().getName().toLowerCase(Locale.ROOT);
        if (cls.contains("quicksnap")) return true;
        int id = v.getId();
        if (id != View.NO_ID) {
            try {
                String entry = ctx.getResources().getResourceEntryName(id);
                if (entry != null) {
                    String low = entry.toLowerCase(Locale.ROOT);
                    if (low.contains("quicksnap") || low.contains("instants_midcard")
                            || "universal_creation_menu_instants".equals(low)) {
                        return true;
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            int n = Math.min(vg.getChildCount(), 36);
            for (int i = 0; i < n; i++) {
                if (isQuickSnapSurfaceVisible(ctx, vg.getChildAt(i), depth + 1)) return true;
            }
        }
        return false;
    }

    public static void openMediaSaverDialog(final Activity activity, final boolean vi) {
        if (activity == null || activity.isFinishing()) return;
        final float dp = activity.getResources().getDisplayMetrics().density;
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFF0B0F17);
        root.setPadding((int) (16 * dp), (int) (14 * dp), (int) (16 * dp), (int) (14 * dp));

        TextView title = makeHeading(activity, vi ? "Tải Media, Reels, Story & Avatar HD" : "HD Media, Reels, Story & Avatar Saver");
        root.addView(title);

        TextView hint = makeSubtext(activity, vi
                ? "Dán link ảnh/video/avatar HD hoặc chọn từ " + CAPTURED_MEDIA_URLS.size() + " media vừa xem để lưu vào Pictures/InstagramX0R."
                : "Paste a direct HD photo/video/avatar URL or pick from " + CAPTURED_MEDIA_URLS.size() + " recently observed media URLs.", dp);
        root.addView(hint);

        final EditText urlInput = new EditText(activity);
        urlInput.setHint("https://...");
        urlInput.setHintTextColor(0xFF64748B);
        urlInput.setTextColor(Color.WHITE);
        urlInput.setSingleLine(true);
        if (!CAPTURED_MEDIA_URLS.isEmpty()) {
            urlInput.setText(CAPTURED_MEDIA_URLS.get(0));
        }
        root.addView(urlInput);

        if (!CAPTURED_MEDIA_URLS.isEmpty()) {
            ScrollView sv = new ScrollView(activity);
            sv.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, (int) (180 * dp)));
            LinearLayout list = new LinearLayout(activity);
            list.setOrientation(LinearLayout.VERTICAL);
            sv.addView(list);
            int limit = Math.min(12, CAPTURED_MEDIA_URLS.size());
            for (int i = 0; i < limit; i++) {
                final String u = CAPTURED_MEDIA_URLS.get(i);
                TextView item = new TextView(activity);
                item.setText((i + 1) + ". " + (u.length() > 64 ? u.substring(0, 64) + "…" : u));
                item.setTextColor(0xFF38BDF8);
                item.setTextSize(11.5f);
                item.setPadding((int) (6 * dp), (int) (6 * dp), (int) (6 * dp), (int) (6 * dp));
                item.setOnClickListener(v -> urlInput.setText(u));
                list.addView(item);
            }
            root.addView(sv);
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(activity)
                .setView(root)
                .setPositiveButton(vi ? "Lưu về máy" : "Save to Gallery", (d, w) -> {
                    String raw = urlInput.getText() != null ? urlInput.getText().toString().trim() : "";
                    if (!raw.startsWith("https://")) {
                        Toast.makeText(activity, vi ? "Cần URL https:// hợp lệ" : "Valid https:// URL required", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    downloadMediaToGallery(activity, raw, vi);
                })
                .setNegativeButton(vi ? "Đóng" : "Close", null);
        if (CAPTURED_MEDIA_URLS.size() >= 2) {
            final List<String> snapshot = new ArrayList<>(CAPTURED_MEDIA_URLS);
            builder.setNeutralButton(
                    vi ? ("Lưu cả bộ (" + snapshot.size() + ")") : ("Download All (" + snapshot.size() + ")"),
                    (d, w) -> downloadMediaBatchToGallery(activity, snapshot, vi)
            );
        }
        builder.show();
    }

    /**
     * Filters and deduplicates a list of candidate carousel/post media URLs, keeping only valid HTTPS entries.
     */
    public static List<String> sanitizeBatchMediaUrls(List<String> rawUrls) {
        List<String> clean = new ArrayList<>();
        if (rawUrls == null) return clean;
        for (String u : rawUrls) {
            if (u == null) continue;
            String trimmed = u.trim();
            if (trimmed.startsWith("https://") && !clean.contains(trimmed)) {
                clean.add(trimmed);
            }
        }
        return clean;
    }

    /**
     * Batch-downloads an entire carousel / multi-photo post set sequentially into MediaStore Gallery.
     */
    public static void downloadMediaBatchToGallery(final Activity activity, final List<String> urls, final boolean vi) {
        if (activity == null) return;
        final List<String> valid = sanitizeBatchMediaUrls(urls);
        if (valid.isEmpty()) {
            Toast.makeText(activity, vi ? "Không có URL media hợp lệ để tải" : "No valid media URLs to download", Toast.LENGTH_SHORT).show();
            return;
        }
        final Context appCtx = activity.getApplicationContext();
        final int total = valid.size();
        Toast.makeText(activity,
                vi ? ("Đang tải trọn bộ " + total + " ảnh/video HD...") : ("Downloading all " + total + " HD items..."),
                Toast.LENGTH_SHORT).show();
        IO_EXEC.execute(() -> {
            int saved = 0;
            for (int i = 0; i < total; i++) {
                if (saveSingleMediaSync(appCtx, valid.get(i), i + 1)) {
                    saved++;
                }
            }
            final int okCount = saved;
            postToast(activity, vi
                    ? ("Đã lưu " + okCount + "/" + total + " mục vào InstagramX0R")
                    : ("Saved " + okCount + "/" + total + " items to InstagramX0R"));
        });
    }

    /**
     * Builds a compact inline Download icon view for placement directly below feed photos/carousels.
     * Single tap saves the current photo (or prompts single vs. full carousel when multiple items exist);
     * long-press downloads the entire post set immediately.
     */
    public static TextView createInlineDownloadIcon(
            final Activity activity,
            final String singleUrl,
            final List<String> carouselUrls,
            final boolean vi
    ) {
        if (activity == null) return null;
        if (!InstagramSettings.isFeatureActive(InstagramPatchFeature.HD_MEDIA_AVATAR_SAVER)
                && !InstagramSettings.isFeatureActive(InstagramPatchFeature.SMART_NAMING_BATCH_SAVER)
                && !InstagramSettings.isFeatureActive(InstagramPatchFeature.BATCH_CAROUSEL_MEDIA_SAVER)) {
            return null;
        }
        final float dp = activity.getResources().getDisplayMetrics().density;
        final List<String> batch = sanitizeBatchMediaUrls(carouselUrls);
        final TextView btn = new TextView(activity);
        btn.setText(batch.size() > 1 ? ("\u2B07 " + batch.size()) : "\u2B07");
        btn.setTextColor(Color.WHITE);
        btn.setTextSize(13f);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setGravity(Gravity.CENTER);
        btn.setContentDescription(vi ? "Tải ảnh hoặc toàn bộ bài viết" : "Download photo or entire post");
        int padH = (int) (10 * dp);
        int padV = (int) (5 * dp);
        btn.setPadding(padH, padV, padH, padV);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(14 * dp);
        bg.setColor(0x99121826);
        bg.setStroke((int) Math.max(1f, dp), 0x44FFFFFF);
        btn.setBackground(bg);

        btn.setOnClickListener(v -> {
            if (batch.size() > 1) {
                String[] options = vi
                        ? new String[]{"Tải ảnh hiện tại", "Tải toàn bộ bộ ảnh (" + batch.size() + ")"}
                        : new String[]{"Download current photo", "Download entire set (" + batch.size() + ")"};
                new AlertDialog.Builder(activity)
                        .setTitle(vi ? "Tùy chọn tải xuống" : "Download options")
                        .setItems(options, (d, which) -> {
                            if (which == 0 && singleUrl != null && singleUrl.startsWith("https://")) {
                                downloadMediaToGallery(activity, singleUrl, vi);
                            } else {
                                downloadMediaBatchToGallery(activity, batch, vi);
                            }
                        })
                        .show();
            } else if (singleUrl != null && singleUrl.startsWith("https://")) {
                downloadMediaToGallery(activity, singleUrl, vi);
            } else {
                openMediaSaverDialog(activity, vi);
            }
        });
        btn.setOnLongClickListener(v -> {
            if (!batch.isEmpty()) {
                downloadMediaBatchToGallery(activity, batch, vi);
                return true;
            }
            return false;
        });
        return btn;
    }

    private static boolean saveSingleMediaSync(Context appCtx, String urlStr, int indexSuffix) {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(urlStr).openConnection();
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(20000);
            conn.setInstanceFollowRedirects(true);
            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) return false;
            String mime = conn.getContentType();
            boolean isVideo = (mime != null && mime.startsWith("video/")) || urlStr.toLowerCase(Locale.ROOT).contains(".mp4");
            String ext = isVideo ? ".mp4" : ".jpg";
            String finalMime = isVideo ? "video/mp4" : "image/jpeg";
            String fileName = "IG_X0R_" + System.currentTimeMillis() + "_" + indexSuffix + ext;

            ContentValues cv = new ContentValues();
            cv.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
            cv.put(MediaStore.MediaColumns.MIME_TYPE, finalMime);
            if (Build.VERSION.SDK_INT >= 29) {
                cv.put(MediaStore.MediaColumns.RELATIVE_PATH,
                        (isVideo ? Environment.DIRECTORY_MOVIES : Environment.DIRECTORY_PICTURES) + "/InstagramX0R");
            }
            Uri collection = isVideo ? MediaStore.Video.Media.EXTERNAL_CONTENT_URI : MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
            Uri outUri = appCtx.getContentResolver().insert(collection, cv);
            if (outUri == null) return false;
            try (InputStream in = conn.getInputStream();
                 OutputStream out = appCtx.getContentResolver().openOutputStream(outUri)) {
                if (out == null) return false;
                byte[] buf = new byte[16384];
                int n;
                while ((n = in.read(buf)) > 0) {
                    out.write(buf, 0, n);
                }
                out.flush();
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private static void downloadMediaToGallery(final Activity activity, final String urlStr, final boolean vi) {
        final Context appCtx = activity.getApplicationContext();
        Toast.makeText(activity, vi ? "Đang tải media HD..." : "Downloading HD media...", Toast.LENGTH_SHORT).show();
        IO_EXEC.execute(() -> {
            HttpURLConnection conn = null;
            try {
                conn = (HttpURLConnection) new URL(urlStr).openConnection();
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(20000);
                conn.setInstanceFollowRedirects(true);
                int code = conn.getResponseCode();
                if (code < 200 || code >= 300) {
                    postToast(activity, vi ? ("Lỗi tải HTTP " + code) : ("Download failed HTTP " + code));
                    return;
                }
                String mime = conn.getContentType();
                boolean isVideo = (mime != null && mime.startsWith("video/")) || urlStr.toLowerCase(Locale.ROOT).contains(".mp4");
                String ext = isVideo ? ".mp4" : ".jpg";
                String finalMime = isVideo ? "video/mp4" : "image/jpeg";
                String fileName = "IG_X0R_" + System.currentTimeMillis() + ext;

                ContentValues cv = new ContentValues();
                cv.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
                cv.put(MediaStore.MediaColumns.MIME_TYPE, finalMime);
                if (Build.VERSION.SDK_INT >= 29) {
                    cv.put(MediaStore.MediaColumns.RELATIVE_PATH,
                            (isVideo ? Environment.DIRECTORY_MOVIES : Environment.DIRECTORY_PICTURES) + "/InstagramX0R");
                }
                Uri collection = isVideo ? MediaStore.Video.Media.EXTERNAL_CONTENT_URI : MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
                Uri outUri = appCtx.getContentResolver().insert(collection, cv);
                if (outUri == null) {
                    postToast(activity, vi ? "Không thể tạo tệp trong Thư viện" : "Failed to create MediaStore entry");
                    return;
                }
                try (InputStream in = conn.getInputStream();
                     OutputStream out = appCtx.getContentResolver().openOutputStream(outUri)) {
                    if (out == null) return;
                    byte[] buf = new byte[16384];
                    int n;
                    while ((n = in.read(buf)) > 0) {
                        out.write(buf, 0, n);
                    }
                    out.flush();
                }
                postToast(activity, vi ? ("Đã lưu: " + fileName) : ("Saved: " + fileName));
            } catch (Throwable ex) {
                postToast(activity, (vi ? "Lỗi lưu media: " : "Save error: ") + ex.getClass().getSimpleName());
            } finally {
                if (conn != null) conn.disconnect();
            }
        });
    }

    // ── 2. Reels Seekbar, Speed (0.5x–2.5x) & Story Auto-Advance Freeze ──────

    public static float getReelsSpeed() {
        SharedPreferences sp = vaultPrefs(null);
        int x100 = sp != null ? sp.getInt(KEY_REELS_SPEED, 100) : 100;
        return Math.max(0.5f, Math.min(2.5f, x100 / 100f));
    }

    public static void setReelsSpeed(Context ctx, float speed) {
        SharedPreferences sp = vaultPrefs(ctx);
        if (sp == null) return;
        int x100 = Math.round(Math.max(0.5f, Math.min(2.5f, speed)) * 100f);
        sp.edit().putInt(KEY_REELS_SPEED, x100).apply();
    }

    public static boolean isStoryAutoAdvancePaused() {
        if (!InstagramSettings.isFeatureActive(InstagramPatchFeature.REELS_SPEED_STORY_FREEZE)) {
            return false;
        }
        SharedPreferences sp = vaultPrefs(null);
        return sp != null && sp.getBoolean(KEY_STORY_FREEZE, false);
    }

    public static void setStoryAutoAdvancePaused(Context ctx, boolean paused) {
        SharedPreferences sp = vaultPrefs(ctx);
        if (sp != null) {
            sp.edit().putBoolean(KEY_STORY_FREEZE, paused).apply();
        }
    }

    public static void openReelsSpeedDialog(final Activity activity, final boolean vi) {
        if (activity == null || activity.isFinishing()) return;
        final float[] presets = {0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f, 2.5f};
        final String[] labels = new String[presets.length + 1];
        float cur = getReelsSpeed();
        for (int i = 0; i < presets.length; i++) {
            boolean sel = Math.abs(presets[i] - cur) < 0.02f;
            labels[i] = (sel ? "✓ " : "") + String.format(Locale.US, "%.2fx", presets[i]);
        }
        boolean frozen = isStoryAutoAdvancePaused();
        labels[presets.length] = (frozen ? "✓ " : "")
                + (vi ? "Tắt tự chuyển Story (Story Freeze)" : "Disable Story Auto-Advance");

        new AlertDialog.Builder(activity)
                .setTitle(vi ? "Tốc độ Reels & Đóng băng Story" : "Reels Speed & Story Freeze")
                .setItems(labels, (d, which) -> {
                    if (which < presets.length) {
                        setReelsSpeed(activity, presets[which]);
                        Toast.makeText(activity,
                                (vi ? "Tốc độ Reels: " : "Reels Speed: ") + String.format(Locale.US, "%.2fx", presets[which]),
                                Toast.LENGTH_SHORT).show();
                    } else {
                        boolean next = !frozen;
                        setStoryAutoAdvancePaused(activity, next);
                        Toast.makeText(activity,
                                vi ? (next ? "Đã bật Đóng băng Story" : "Đã tắt Đóng băng Story")
                                        : (next ? "Story Freeze ON" : "Story Freeze OFF"),
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(vi ? "Đóng" : "Close", null)
                .show();
    }

    // ── 3. Accidental Like, Follow & Call Confirmation Guard ─────────────────

    public static boolean shouldConfirmLike() {
        SharedPreferences sp = vaultPrefs(null);
        return InstagramSettings.isFeatureActive(InstagramPatchFeature.ACCIDENTAL_ACTION_GUARD)
                && (sp == null || sp.getBoolean(KEY_GUARD_LIKE, true));
    }

    public static boolean shouldConfirmFollow() {
        SharedPreferences sp = vaultPrefs(null);
        return InstagramSettings.isFeatureActive(InstagramPatchFeature.ACCIDENTAL_ACTION_GUARD)
                && (sp == null || sp.getBoolean(KEY_GUARD_FOLLOW, true));
    }

    public static boolean shouldConfirmCall() {
        SharedPreferences sp = vaultPrefs(null);
        return InstagramSettings.isFeatureActive(InstagramPatchFeature.ACCIDENTAL_ACTION_GUARD)
                && (sp == null || sp.getBoolean(KEY_GUARD_CALL, true));
    }

    public static void openActionGuardDialog(final Activity activity, final boolean vi) {
        if (activity == null || activity.isFinishing()) return;
        final SharedPreferences sp = vaultPrefs(activity);
        final boolean[] checked = {
                sp == null || sp.getBoolean(KEY_GUARD_LIKE, true),
                sp == null || sp.getBoolean(KEY_GUARD_FOLLOW, true),
                sp == null || sp.getBoolean(KEY_GUARD_CALL, true)
        };
        final String[] items = vi
                ? new String[]{"Xác nhận trước khi Thả tim (Like)", "Xác nhận trước khi Follow / Unfollow", "Xác nhận trước khi Gọi thoại / Video DM"}
                : new String[]{"Confirm before Like", "Confirm before Follow / Unfollow", "Confirm before DM Audio / Video Call"};

        new AlertDialog.Builder(activity)
                .setTitle(vi ? "Khiên chống bấm nhầm Instagram" : "Accidental Action Guard")
                .setMultiChoiceItems(items, checked, (d, which, isChecked) -> checked[which] = isChecked)
                .setPositiveButton(vi ? "Lưu" : "Save", (d, w) -> {
                    if (sp != null) {
                        sp.edit()
                                .putBoolean(KEY_GUARD_LIKE, checked[0])
                                .putBoolean(KEY_GUARD_FOLLOW, checked[1])
                                .putBoolean(KEY_GUARD_CALL, checked[2])
                                .apply();
                    }
                    Toast.makeText(activity, vi ? "Đã lưu cấu hình Khiên bấm nhầm" : "Saved Action Guard rules", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(vi ? "Hủy" : "Cancel", null)
                .show();
    }

    // ── 4. Bio / Comment Copy & Quick Inline Translator ──────────────────────

    public static void copyCleanText(Context ctx, String text, boolean vi) {
        if (ctx == null || text == null || text.trim().isEmpty()) return;
        try {
            ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("Instagram X0R", text.trim()));
                Toast.makeText(ctx, vi ? "Đã sao chép văn bản sạch" : "Copied clean text", Toast.LENGTH_SHORT).show();
            }
        } catch (Throwable ignored) {
        }
    }

    // ── 5. Recalled DM Vault & View-Once Archive ─────────────────────────────

    private static android.graphics.Bitmap decodeSampledBitmap(String path, int maxDim) {
        try {
            android.graphics.BitmapFactory.Options opts = new android.graphics.BitmapFactory.Options();
            opts.inJustDecodeBounds = true;
            android.graphics.BitmapFactory.decodeFile(path, opts);
            int maxSide = Math.max(opts.outWidth, opts.outHeight);
            int sample = 1;
            while (maxSide / (sample * 2) >= maxDim) {
                sample *= 2;
            }
            android.graphics.BitmapFactory.Options decOpts = new android.graphics.BitmapFactory.Options();
            decOpts.inSampleSize = sample;
            return android.graphics.BitmapFactory.decodeFile(path, decOpts);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static File getViewOnceCacheFile(Context ctx, String rawUrl) {
        if (ctx == null || rawUrl == null || rawUrl.isEmpty()) return null;
        File dir = new File(ctx.getFilesDir(), "x0r_ig_vault");
        if (!dir.isDirectory() && !dir.mkdirs()) return null;
        String key = Integer.toHexString(rawUrl.hashCode()) + "_" + Math.abs(rawUrl.length());
        return new File(dir, "vo_" + key + ".jpg");
    }

    public static void downloadViewOncePhotoAsync(final Context ctx, final String rawUrl) {
        if (ctx == null || rawUrl == null || !rawUrl.startsWith("http")) return;
        if (!InstagramSettings.isFeatureActive(InstagramPatchFeature.RECALLED_DM_VIEWONCE_VAULT)) return;
        final File outFile = getViewOnceCacheFile(ctx, rawUrl);
        if (outFile == null || (outFile.isFile() && outFile.length() > 512L)) return;
        new Thread(() -> {
            HttpURLConnection conn = null;
            try {
                conn = (HttpURLConnection) new URL(rawUrl).openConnection();
                conn.setConnectTimeout(10_000);
                conn.setReadTimeout(15_000);
                conn.setInstanceFollowRedirects(true);
                int code = conn.getResponseCode();
                if (code < 200 || code >= 300) return;
                String ct = conn.getContentType();
                if (ct != null && !ct.toLowerCase(Locale.US).startsWith("image/")) return;
                File tmp = new File(outFile.getParentFile(), "." + outFile.getName() + ".tmp");
                try (InputStream in = conn.getInputStream();
                     FileOutputStream fos = new FileOutputStream(tmp)) {
                    byte[] buf = new byte[8192];
                    int total = 0;
                    int n;
                    while ((n = in.read(buf)) != -1) {
                        total += n;
                        if (total > 15 * 1024 * 1024) return;
                        fos.write(buf, 0, n);
                    }
                    fos.flush();
                }
                if (tmp.length() > 512L) {
                    //noinspection ResultOfMethodCallIgnored
                    tmp.renameTo(outFile);
                } else {
                    //noinspection ResultOfMethodCallIgnored
                    tmp.delete();
                }
            } catch (Throwable ignored) {
            } finally {
                if (conn != null) conn.disconnect();
            }
        }, "x0r-ig-vo-dl").start();
    }

    public static void archiveRecalledDm(Context ctx, String sender, String body, boolean isViewOnce) {
        if (!InstagramSettings.isFeatureActive(InstagramPatchFeature.RECALLED_DM_VIEWONCE_VAULT)) {
            return;
        }
        if (body == null || body.trim().isEmpty()) return;
        SharedPreferences sp = vaultPrefs(ctx);
        if (sp == null) return;
        try {
            JSONArray arr = new JSONArray(sp.getString(KEY_DM_VAULT_JSON, "[]"));
            JSONObject obj = new JSONObject();
            obj.put("ts", System.currentTimeMillis());
            obj.put("sender", sender != null ? sender : "DM");
            obj.put("body", body);
            obj.put("vo", isViewOnce);
            JSONArray next = new JSONArray();
            next.put(obj);
            int limit = Math.min(arr.length(), MAX_DM_ENTRIES - 1);
            for (int i = 0; i < limit; i++) {
                next.put(arr.get(i));
            }
            sp.edit().putString(KEY_DM_VAULT_JSON, next.toString()).apply();
        } catch (Throwable ignored) {
        }
    }

    public static void openDmVaultDialog(final Activity activity, final boolean vi) {
        if (activity == null || activity.isFinishing()) return;
        final float dp = activity.getResources().getDisplayMetrics().density;
        final SharedPreferences sp = vaultPrefs(activity);
        List<JSONObject> entries = new ArrayList<>();
        SimpleDateFormat fmt = new SimpleDateFormat("dd/MM HH:mm", Locale.getDefault());
        try {
            JSONArray arr = new JSONArray(sp != null ? sp.getString(KEY_DM_VAULT_JSON, "[]") : "[]");
            for (int i = 0; i < arr.length(); i++) {
                entries.add(arr.getJSONObject(i));
            }
        } catch (Throwable ignored) {
        }

        ScrollView sv = new ScrollView(activity);
        sv.setBackgroundColor(0xFF0B0F17);
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding((int) (16 * dp), (int) (14 * dp), (int) (16 * dp), (int) (14 * dp));
        sv.addView(box);

        box.addView(makeHeading(activity, vi
                ? ("Kho DM Thu Hồi & View-Once (" + entries.size() + ")")
                : ("Recalled DM & View-Once Vault (" + entries.size() + ")")));

        if (entries.isEmpty()) {
            box.addView(makeSubtext(activity, vi
                    ? "Chưa có tin nhắn thu hồi hoặc View-Once nào được lưu. Bật công tắc trong Hub để tự động lưu cục bộ trên máy."
                    : "No recalled DMs or View-Once records captured yet. Enable the toggle in Hub to archive locally on-device.", dp));
        } else {
            for (final JSONObject o : entries) {
                final boolean isVo = o.optBoolean("vo", false);
                final String body = o.optString("body", "");
                String tag = isVo ? "[View-Once] " : "[Thu hồi] ";
                String ts = fmt.format(new Date(o.optLong("ts", 0L)));
                final String rowText = tag + ts + " • " + o.optString("sender", "DM")
                        + (isVo && body.startsWith("http") ? "" : ("\n" + body));

                LinearLayout card = new LinearLayout(activity);
                card.setOrientation(LinearLayout.VERTICAL);
                GradientDrawable bg = new GradientDrawable();
                bg.setColor(0xFF141B2A);
                bg.setCornerRadius(10 * dp);
                card.setBackground(bg);
                card.setPadding((int) (10 * dp), (int) (8 * dp), (int) (10 * dp), (int) (8 * dp));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                lp.bottomMargin = (int) (8 * dp);
                card.setLayoutParams(lp);

                TextView tv = new TextView(activity);
                tv.setText(rowText);
                tv.setTextColor(0xFFE2E8F0);
                tv.setTextSize(12.5f);
                card.addView(tv);

                if (isVo && body.startsWith("http")) {
                    File cached = getViewOnceCacheFile(activity, body);
                    if (cached != null && cached.isFile() && cached.length() > 512L) {
                        android.graphics.Bitmap bmp = decodeSampledBitmap(cached.getAbsolutePath(), 720);
                        if (bmp != null) {
                            android.widget.ImageView iv = new android.widget.ImageView(activity);
                            iv.setImageBitmap(bmp);
                            iv.setAdjustViewBounds(true);
                            iv.setMaxHeight((int) (220 * dp));
                            LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(
                                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                            ilp.topMargin = (int) (6 * dp);
                            iv.setLayoutParams(ilp);
                            card.addView(iv);
                        }
                    } else if (!body.toLowerCase(Locale.US).contains(".mp4")) {
                        downloadViewOncePhotoAsync(activity, body);
                    }
                    TextView openHint = new TextView(activity);
                    openHint.setText(vi ? "🔗 Chạm để mở / sao chép liên kết media" : "🔗 Tap to open / copy media link");
                    openHint.setTextColor(0xFF38BDF8);
                    openHint.setTextSize(11.5f);
                    openHint.setPadding(0, (int) (4 * dp), 0, 0);
                    card.addView(openHint);
                    card.setOnClickListener(v -> copyCleanText(activity, body, vi));
                } else {
                    card.setOnClickListener(v -> copyCleanText(activity, rowText, vi));
                }
                box.addView(card);
            }
        }

        new AlertDialog.Builder(activity)
                .setView(sv)
                .setPositiveButton(vi ? "Đóng" : "Close", null)
                .setNeutralButton(vi ? "Xóa kho" : "Clear Vault", (d, w) -> {
                    if (sp != null) sp.edit().remove(KEY_DM_VAULT_JSON).apply();
                    Toast.makeText(activity, vi ? "Đã dọn sạch Kho DM" : "Cleared DM Vault", Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    private static TextView makeHeading(Context ctx, String text) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(16f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        return tv;
    }

    private static TextView makeSubtext(Context ctx, String text, float dp) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(0xFF94A3B8);
        tv.setTextSize(12f);
        tv.setPadding(0, (int) (6 * dp), 0, (int) (10 * dp));
        return tv;
    }

    private static void postToast(final Activity activity, final String msg) {
        if (activity == null || activity.isFinishing()) return;
        activity.runOnUiThread(() -> Toast.makeText(activity, msg, Toast.LENGTH_SHORT).show());
    }
}
