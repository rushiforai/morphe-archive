/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/messenger/src/main/java/app/zaxor/extension/messenger/MessengerQuicksnapVault.java
// Java / Android API 26+ / Quicksnap Auto-Saver & Daily Archive Gallery (YYYY-MM-DD)
package app.zaxor.extension.messenger;

import android.annotation.TargetApi;
import android.app.Activity;
import android.app.Dialog;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Clean-room Quicksnap photo saver and per-day archive vault.
 * Captures received/viewed Quicksnap images into {@code filesDir/x0r_quicksnap_vault/yyyy-MM-dd/}
 * so users can replay every photo from today (or any past day) anytime and export to Gallery.
 */
@SuppressWarnings("unused")
public final class MessengerQuicksnapVault {
    private static final String VAULT_DIR_NAME = "x0r_quicksnap_vault";
    private static final String INDEX_FILE_NAME = "index.json";
    private static final String TAG_OVERLAY = "x0r_quicksnap_overlay";
    private static final int MAX_CACHED_KEYS = 256;

    private static final ExecutorService IO_EXEC = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Set<String> RECENT_CAPTURE_KEYS = Collections.synchronizedSet(new HashSet<>());

    private static volatile Field[] cachedMediaFields;
    private static volatile WeakReference<View> lastViewerRoot = new WeakReference<>(null);
    private static volatile String lastCapturedUrl;

    private static volatile String lastPrunedDateKey = "";

    private MessengerQuicksnapVault() {}

    /**
     * Automatically wipes every prior day's temporary Quicksnap replay folder as soon as the
     * local clock rolls past 00:00 (24h reset), keeping only today's replay cache fresh.
     * Photos the user manually saved via the Save button stay safely in the device Gallery.
     */
    public static void pruneExpiredDays(final Context ctx) {
        if (ctx == null) return;
        final String today = todayDateKey();
        if (today.equals(lastPrunedDateKey)) return;
        lastPrunedDateKey = today;
        RECENT_CAPTURE_KEYS.clear();
        IO_EXEC.execute(() -> {
            try {
                File root = new File(ctx.getFilesDir(), VAULT_DIR_NAME);
                if (!root.isDirectory()) return;
                File[] children = root.listFiles();
                if (children == null) return;
                for (File child : children) {
                    if (child != null && !today.equals(child.getName())) {
                        deleteRecursive(child);
                    }
                }
            } catch (Throwable ignored) {}
        });
    }

    private static void deleteRecursive(File target) {
        if (target == null || !target.exists()) return;
        if (target.isDirectory()) {
            File[] kids = target.listFiles();
            if (kids != null) {
                for (File k : kids) deleteRecursive(k);
            }
        }
        //noinspection ResultOfMethodCallIgnored
        target.delete();
    }

    public static boolean isVaultActive() {
        return MessengerSettings.isActive(MessengerPatchFeature.X0R_QUICKSNAP_DAILY_VAULT);
    }

    /** Returns true when Quicksnap mark-as-seen should be blocked so viewed snaps never vanish and can be replayed. */
    public static boolean shouldBlockMarkSeen() {
        return isVaultActive();
    }

    /** Returns {@code kotlin.Unit.INSTANCE} so intercepted Kotlin suspend mark-seen coroutines complete cleanly. */
    public static Object kotlinUnitOrNull() {
        return MessengerWave7Helpers.kotlinUnitOrNull();
    }

    /** Strips volatile Facebook CDN signature query params (?oh=...&_nc_gid=...) for stable deduplication. */
    static String canonicalUrlKey(String uriStr) {
        if (uriStr == null) return "";
        int q = uriStr.indexOf('?');
        return q > 0 ? uriStr.substring(0, q) : uriStr;
    }

    public static String todayDateKey() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    public static String formatTimeNow() {
        return new SimpleDateFormat("HH:mm:ss", Locale.US).format(new Date());
    }

    // ── 1. Automatic Capture from MsgrQuicksnapMedia ────────────────────────

    public static void captureFromMediaObject(final Object media) {
        if (media == null || !isVaultActive()) return;
        final Context ctx = MessengerSettings.getAppContext();
        if (ctx == null) return;
        pruneExpiredDays(ctx);

        try {
            Field[] fields = cachedMediaFields;
            if (fields == null) {
                fields = media.getClass().getDeclaredFields();
                for (Field f : fields) f.setAccessible(true);
                cachedMediaFields = fields;
            }

            final List<String> candidateUrls = new ArrayList<>();
            long timestampMs = System.currentTimeMillis();
            for (Field f : fields) {
                Object val = f.get(media);
                if (val instanceof String) {
                    String s = ((String) val).trim();
                    if (isImageCandidateUri(s)) {
                        candidateUrls.add(s);
                    }
                } else if (val instanceof Uri) {
                    String s = val.toString().trim();
                    if (isImageCandidateUri(s)) {
                        candidateUrls.add(s);
                    }
                } else if (val instanceof Long) {
                    long lv = (Long) val;
                    if (lv > 1_600_000_000_000L && lv < 2_500_000_000_000L) {
                        timestampMs = lv;
                    } else if (lv > 1_600_000_000L && lv < 2_500_000_000L) {
                        timestampMs = lv * 1000L;
                    }
                }
            }
            if (candidateUrls.isEmpty()) return;

            final List<String> orderedUrls = orderCandidateUrls(candidateUrls);
            final String bestUrl = orderedUrls.get(0);
            lastCapturedUrl = bestUrl;
            final String dedupKey = sha256Short(canonicalUrlKey(bestUrl));
            if (!RECENT_CAPTURE_KEYS.add(dedupKey)) return;
            if (RECENT_CAPTURE_KEYS.size() > MAX_CACHED_KEYS) RECENT_CAPTURE_KEYS.clear();

            final long ts = timestampMs;
            IO_EXEC.execute(() -> archiveImageFromCandidates(ctx, orderedUrls, ts, dedupKey));
        } catch (Throwable ignored) {}
    }

    static boolean isImageCandidateUri(String s) {
        if (s == null || s.length() < 8) return false;
        String lower = s.toLowerCase(Locale.US);
        if (lower.startsWith("http://") || lower.startsWith("https://")) {
            return !lower.endsWith(".mp4") && !lower.contains("/video") && !lower.contains("audio");
        }
        return lower.startsWith("file://") || lower.startsWith("content://")
                || (lower.startsWith("/") && (lower.endsWith(".jpg") || lower.endsWith(".jpeg")
                || lower.endsWith(".png") || lower.endsWith(".webp")));
    }

    static List<String> orderCandidateUrls(List<String> urls) {
        List<String> local = new ArrayList<>();
        List<String> remote = new ArrayList<>();
        List<String> other = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (String u : urls) {
            if (u == null || !seen.add(u)) continue;
            if (u.startsWith("file://") || u.startsWith("content://") || u.startsWith("/")) {
                local.add(u);
            } else if (u.startsWith("https://") || u.startsWith("http://")) {
                remote.add(u);
            } else {
                other.add(u);
            }
        }
        List<String> out = new ArrayList<>(urls.size());
        out.addAll(local);
        out.addAll(remote);
        out.addAll(other);
        return out;
    }

    static String selectBestUrl(List<String> urls) {
        List<String> ordered = orderCandidateUrls(urls);
        return ordered.isEmpty() ? "" : ordered.get(0);
    }

    private static void archiveImageFromCandidates(Context ctx, List<String> candidateUrls, long timestampMs, String key) {
        boolean savedOk = false;
        try {
            pruneExpiredDays(ctx);
            for (String uriStr : candidateUrls) {
                byte[] bytes = readBytesFromUri(ctx, uriStr);
                if (bytes == null || bytes.length < 256) continue;
                Bitmap bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
                if (bmp == null) continue;
                bmp.recycle();

                // Cache only into today's internal replay buffer (reset at 00:00) so the user can
                // revisit snaps from the first swipe; NEVER auto-save to device Gallery until user taps Save.
                String dateKey = todayDateKey();
                String timeStr = new SimpleDateFormat("HH:mm:ss", Locale.US).format(new Date(timestampMs));
                if (saveBytesToDailyVault(ctx, dateKey, timeStr, key, bytes, uriStr) != null) {
                    savedOk = true;
                    break;
                }
            }
        } catch (Throwable ignored) {
        } finally {
            if (!savedOk) {
                // Allow retry if all candidate URLs failed (e.g. transient network/CDN hiccup)
                RECENT_CAPTURE_KEYS.remove(key);
            }
        }
    }

    private static byte[] readBytesFromUri(Context ctx, String uriStr) {
        try {
            if (uriStr.startsWith("http://") || uriStr.startsWith("https://")) {
                HttpURLConnection conn = (HttpURLConnection) new URL(uriStr).openConnection();
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(15000);
                conn.setInstanceFollowRedirects(true);
                conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Mobile Safari/537.36");
                try {
                    int code = conn.getResponseCode();
                    if (code < 200 || code >= 300) return null;
                    try (InputStream in = conn.getInputStream();
                         ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                        byte[] buf = new byte[8192];
                        int n;
                        while ((n = in.read(buf)) > 0) {
                            out.write(buf, 0, n);
                            if (out.size() > 25 * 1024 * 1024) break;
                        }
                        return out.toByteArray();
                    }
                } finally {
                    conn.disconnect();
                }
            }
            if (uriStr.startsWith("content://")) {
                try (InputStream in = ctx.getContentResolver().openInputStream(Uri.parse(uriStr));
                     ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                    if (in == null) return null;
                    byte[] buf = new byte[8192];
                    int n;
                    while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                    return out.toByteArray();
                }
            }
            String path = uriStr.startsWith("file://") ? Uri.parse(uriStr).getPath() : uriStr;
            if (path == null) return null;
            File f = new File(path);
            if (!f.isFile() || f.length() > 25 * 1024 * 1024) return null;
            try (FileInputStream in = new FileInputStream(f);
                 ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                return out.toByteArray();
            }
        } catch (Throwable ignored) {
            return null;
        }
    }

    // ── 2. Viewer Overlay & On-Demand Bitmap Capture ─────────────────────────

    public static void attachViewerOverlay(Object fragmentObj, View rootView) {
        if (rootView == null) return;
        MessengerWave7Helpers.clearEphemeralSecureFlagForFragment(fragmentObj);
        if (!isVaultActive()) return;
        pruneExpiredDays(rootView.getContext());
        lastViewerRoot = new WeakReference<>(rootView);
        if (!(rootView instanceof ViewGroup)) return;
        final ViewGroup container = (ViewGroup) rootView;
        if (container.findViewWithTag(TAG_OVERLAY) != null) return;

        final Context ctx = rootView.getContext();
        final Activity act = (ctx instanceof Activity) ? (Activity) ctx : MessengerRuntime.getCurrentActivity();

        LinearLayout bar = new LinearLayout(ctx);
        bar.setTag(TAG_OVERLAY);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(ctx, 8), dp(ctx, 6), dp(ctx, 8), dp(ctx, 6));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xAA0B1020);
        bg.setCornerRadius(dp(ctx, 999));
        bg.setStroke(dp(ctx, 1), (MessengerWave13Helpers.getCustomAccentColorInt() & 0x00FFFFFF) | 0x88000000);
        bar.setBackground(bg);

        TextView btnSave = makeOverlayPill(ctx, MessengerI18n.t("💾 Lưu", "💾 Save"), true);
        btnSave.setOnClickListener(v -> {
            haptic(v);
            captureCurrentViewerPhoto(ctx, container, true);
        });
        bar.addView(btnSave);

        TextView btnVault = makeOverlayPill(ctx, MessengerI18n.t("◀ Xem lại hôm nay", "◀ Replay Today"), false);
        LinearLayout.LayoutParams vlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        vlp.leftMargin = dp(ctx, 6);
        btnVault.setOnClickListener(v -> {
            haptic(v);
            Activity host = act != null ? act : MessengerRuntime.getCurrentActivity();
            if (host != null) showQuicksnapDailyVaultSheet(host);
        });
        bar.addView(btnVault, vlp);

        FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        flp.gravity = Gravity.TOP | Gravity.END;
        flp.topMargin = dp(ctx, 56);
        flp.rightMargin = dp(ctx, 14);
        container.addView(bar, flp);

        // Auto-cache rendered Quicksnap cards (including LithoView / E2EE CDN cards) into today's
        // internal Replay Vault on open and after every ViewPager2 swipe — never auto-saving to Gallery.
        final Runnable silentCapture = () -> captureViewerSilentlyToDailyVault(ctx, container);
        MAIN.postDelayed(silentCapture, 750L);
        try {
            container.getViewTreeObserver().addOnScrollChangedListener(() -> {
                if (!container.isAttachedToWindow() || !isVaultActive()) return;
                MAIN.removeCallbacks(silentCapture);
                MAIN.postDelayed(silentCapture, 550L);
            });
        } catch (Throwable ignored) {}
    }

    private static void captureViewerSilentlyToDailyVault(Context ctx, View root) {
        if (ctx == null || root == null || !root.isAttachedToWindow() || !isVaultActive()) return;
        Bitmap bmp = extractLargestViewerBitmap(root);
        if (bmp == null) return;
        final Bitmap copy = bmp.copy(Bitmap.Config.ARGB_8888, false);
        if (copy == null) return;
        IO_EXEC.execute(() -> {
            try {
                String pixelKey = computeBitmapContentKey(copy);
                if (pixelKey == null || !RECENT_CAPTURE_KEYS.add(pixelKey)) return;
                if (RECENT_CAPTURE_KEYS.size() > MAX_CACHED_KEYS) RECENT_CAPTURE_KEYS.clear();
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                copy.compress(Bitmap.CompressFormat.JPEG, 92, baos);
                byte[] bytes = baos.toByteArray();
                if (bytes.length >= 256) {
                    saveBytesToDailyVault(ctx, todayDateKey(), formatTimeNow(), pixelKey, bytes,
                            lastCapturedUrl != null ? lastCapturedUrl : "viewer_auto");
                } else {
                    RECENT_CAPTURE_KEYS.remove(pixelKey);
                }
            } catch (Throwable ignored) {
            } finally {
                try { copy.recycle(); } catch (Throwable ignored) {}
            }
        });
    }

    private static String computeBitmapContentKey(Bitmap bmp) {
        if (bmp == null || bmp.isRecycled() || bmp.getWidth() < 32 || bmp.getHeight() < 32) return null;
        try {
            Bitmap tiny = Bitmap.createScaledBitmap(bmp, 24, 24, true);
            int[] pixels = new int[24 * 24];
            tiny.getPixels(pixels, 0, 24, 0, 0, 24, 24);
            tiny.recycle();
            ByteArrayOutputStream baos = new ByteArrayOutputStream(pixels.length * 3);
            for (int px : pixels) {
                // Quantize top 4 bits per channel to remain stable across subtle alpha/overlay redraws
                baos.write((px >> 20) & 0xF);
                baos.write((px >> 12) & 0xF);
                baos.write((px >> 4) & 0xF);
            }
            return "v_" + sha256Short(new String(baos.toByteArray(), StandardCharsets.ISO_8859_1));
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static TextView makeOverlayPill(Context ctx, String text, boolean primary) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(primary ? 0xFF06101D : 0xFFF8FAFC);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setPadding(dp(ctx, 10), dp(ctx, 5), dp(ctx, 10), dp(ctx, 5));
        GradientDrawable d = new GradientDrawable();
        d.setColor(primary ? MessengerWave13Helpers.getCustomAccentColorInt() : 0x44334155);
        d.setCornerRadius(dp(ctx, 999));
        tv.setBackground(d);
        return tv;
    }

    private static void captureCurrentViewerPhoto(Context ctx, View root, boolean alsoExportGallery) {
        Bitmap bmp = extractLargestViewerBitmap(root);
        if (bmp != null) {
            IO_EXEC.execute(() -> {
                try {
                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                    bmp.compress(Bitmap.CompressFormat.JPEG, 95, baos);
                    byte[] bytes = baos.toByteArray();
                    String dateKey = todayDateKey();
                    String timeStr = formatTimeNow();
                    String key = sha256Short("bmp_" + System.currentTimeMillis() + "_" + bytes.length);
                    File saved = saveBytesToDailyVault(ctx, dateKey, timeStr, key, bytes, lastCapturedUrl != null ? lastCapturedUrl : "viewer_capture");
                    boolean exported = saved != null && alsoExportGallery && exportFileToGallery(ctx, saved, dateKey);
                    MAIN.post(() -> Toast.makeText(ctx,
                            exported
                                    ? MessengerI18n.t("Đã lưu Quicksnap vào Kho ngày & Thư viện!", "Saved Quicksnap to Daily Vault & Gallery!")
                                    : MessengerI18n.t("Đã lưu Quicksnap vào Kho ngày!", "Saved Quicksnap to Daily Vault!"),
                            Toast.LENGTH_SHORT).show());
                } catch (Throwable ignored) {}
            });
            return;
        }
        if (lastCapturedUrl != null) {
            final String url = lastCapturedUrl;
            IO_EXEC.execute(() -> {
                byte[] bytes = readBytesFromUri(ctx, url);
                if (bytes != null && bytes.length > 256) {
                    String dateKey = todayDateKey();
                    File saved = saveBytesToDailyVault(ctx, dateKey, formatTimeNow(), sha256Short(url), bytes, url);
                    boolean exported = saved != null && alsoExportGallery && exportFileToGallery(ctx, saved, dateKey);
                    MAIN.post(() -> Toast.makeText(ctx,
                            exported ? MessengerI18n.t("Đã lưu Quicksnap vào Thư viện!", "Saved Quicksnap to Gallery!")
                                     : MessengerI18n.t("Đã lưu Quicksnap vào Kho ngày!", "Saved Quicksnap to Daily Vault!"),
                            Toast.LENGTH_SHORT).show());
                }
            });
        } else {
            Toast.makeText(ctx,
                    MessengerI18n.t("Chưa phát hiện ảnh Quicksnap trên màn hình.", "No Quicksnap image detected on screen yet."),
                    Toast.LENGTH_SHORT).show();
        }
    }

    private static Bitmap extractLargestViewerBitmap(View view) {
        ImageView best = findLargestImageView(view, null);
        if (best != null && best.getDrawable() != null) {
            Drawable d = best.getDrawable();
            if (d instanceof BitmapDrawable && ((BitmapDrawable) d).getBitmap() != null) {
                return ((BitmapDrawable) d).getBitmap();
            }
            int w = Math.max(best.getWidth(), d.getIntrinsicWidth());
            int h = Math.max(best.getHeight(), d.getIntrinsicHeight());
            if (w > 64 && h > 64) {
                Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
                Canvas c = new Canvas(bmp);
                d.setBounds(0, 0, w, h);
                d.draw(c);
                return bmp;
            }
        }
        // Messenger 590 renders Quicksnap cards inside LithoView / ViewPager2 (not android.widget.ImageView).
        View target = findLargestLithoOrMediaView(view, null);
        if (target == null) target = view;
        if (target == null || target.getWidth() < 120 || target.getHeight() < 120) return null;
        View overlay = view != null ? view.findViewWithTag(TAG_OVERLAY) : null;
        int prevVis = overlay != null ? overlay.getVisibility() : View.GONE;
        try {
            if (overlay != null) overlay.setVisibility(View.INVISIBLE);
            int maxW = Math.min(target.getWidth(), 1440);
            int maxH = Math.min(target.getHeight(), 2560);
            Bitmap bmp = Bitmap.createBitmap(maxW, maxH, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(bmp);
            float sx = (float) maxW / (float) target.getWidth();
            float sy = (float) maxH / (float) target.getHeight();
            c.scale(sx, sy);
            target.draw(c);
            return bmp;
        } catch (Throwable ignored) {
            return null;
        } finally {
            if (overlay != null) overlay.setVisibility(prevVis);
        }
    }

    private static View findLargestLithoOrMediaView(View v, View currentBest) {
        if (v == null || v.getVisibility() != View.VISIBLE || TAG_OVERLAY.equals(v.getTag())) {
            return currentBest;
        }
        String cls = v.getClass().getName();
        if (cls.endsWith("LithoView") || cls.contains("QuicksnapViewerSingleStackHost")) {
            long area = (long) v.getWidth() * (long) v.getHeight();
            long bestArea = currentBest == null ? 0L : (long) currentBest.getWidth() * (long) currentBest.getHeight();
            if (area > bestArea && v.getWidth() >= 200 && v.getHeight() >= 200) {
                currentBest = v;
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                currentBest = findLargestLithoOrMediaView(vg.getChildAt(i), currentBest);
            }
        }
        return currentBest;
    }

    private static ImageView findLargestImageView(View v, ImageView currentBest) {
        if (v == null || v.getVisibility() != View.VISIBLE) return currentBest;
        if (v instanceof ImageView) {
            ImageView iv = (ImageView) v;
            int area = iv.getWidth() * iv.getHeight();
            int bestArea = currentBest == null ? 0 : currentBest.getWidth() * currentBest.getHeight();
            if (iv.getDrawable() != null && area > bestArea && area >= 200 * 200) {
                currentBest = iv;
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                currentBest = findLargestImageView(vg.getChildAt(i), currentBest);
            }
        }
        return currentBest;
    }

    // ── 3. Daily Vault Storage (YYYY-MM-DD) & MediaStore Gallery Export ──────

    public static synchronized File saveBytesToDailyVault(
            Context ctx,
            String dateKey,
            String timeStr,
            String idKey,
            byte[] bytes,
            String sourceUri
    ) {
        if (ctx == null || dateKey == null || bytes == null || bytes.length == 0) return null;
        try {
            File dayDir = new File(new File(ctx.getFilesDir(), VAULT_DIR_NAME), dateKey);
            if (!dayDir.exists() && !dayDir.mkdirs()) return null;

            String fileName = "qs_" + timeStr.replace(":", "") + "_" + idKey + ".jpg";
            File target = new File(dayDir, fileName);

            // Prevent duplicate entries for the same idKey on the same day
            List<VaultEntry> existing = listEntriesForDate(ctx, dateKey);
            for (VaultEntry e : existing) {
                if (idKey.equals(e.idKey)) {
                    File ef = new File(dayDir, e.fileName);
                    if (ef.isFile()) return ef;
                }
            }

            try (FileOutputStream fos = new FileOutputStream(target)) {
                fos.write(bytes);
                fos.flush();
            }

            JSONArray arr = readIndexArray(dayDir);
            JSONObject obj = new JSONObject();
            obj.put("idKey", idKey);
            obj.put("date", dateKey);
            obj.put("time", timeStr);
            obj.put("fileName", fileName);
            obj.put("source", sourceUri != null ? sourceUri : "");
            arr.put(obj);
            writeIndexArray(dayDir, arr);
            return target;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static List<String> listAvailableDates(Context ctx) {
        List<String> out = new ArrayList<>();
        String today = todayDateKey();
        out.add(today);
        if (ctx == null) return out;
        File root = new File(ctx.getFilesDir(), VAULT_DIR_NAME);
        File[] dirs = root.listFiles();
        if (dirs != null) {
            for (File d : dirs) {
                if (d.isDirectory() && d.getName().matches("\\d{4}-\\d{2}-\\d{2}") && !out.contains(d.getName())) {
                    if (!listEntriesForDate(ctx, d.getName()).isEmpty()) {
                        out.add(d.getName());
                    }
                }
            }
        }
        Collections.sort(out, Collections.reverseOrder());
        return out;
    }

    public static List<VaultEntry> listEntriesForDate(Context ctx, String dateKey) {
        List<VaultEntry> out = new ArrayList<>();
        if (ctx == null || dateKey == null) return out;
        File dayDir = new File(new File(ctx.getFilesDir(), VAULT_DIR_NAME), dateKey);
        if (!dayDir.isDirectory()) return out;
        JSONArray arr = readIndexArray(dayDir);
        for (int i = arr.length() - 1; i >= 0; i--) {
            JSONObject o = arr.optJSONObject(i);
            if (o == null) continue;
            String fn = o.optString("fileName", "");
            File f = new File(dayDir, fn);
            if (f.isFile()) {
                out.add(new VaultEntry(
                        o.optString("idKey", ""),
                        o.optString("date", dateKey),
                        o.optString("time", ""),
                        fn,
                        f.getAbsolutePath()));
            }
        }
        return out;
    }

    public static boolean exportFileToGallery(Context ctx, File srcFile, String dateKey) {
        if (ctx == null || srcFile == null || !srcFile.isFile()) return false;
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                return exportMediaStoreApi29(ctx, srcFile, dateKey);
            }
            File pubDir = new File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
                    "Zaxor/Quicksnap/" + dateKey);
            if (!pubDir.exists() && !pubDir.mkdirs()) return false;
            File dst = new File(pubDir, srcFile.getName());
            try (InputStream in = new FileInputStream(srcFile);
                 OutputStream out = new FileOutputStream(dst)) {
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            }
            MediaScannerConnection.scanFile(ctx, new String[]{dst.getAbsolutePath()}, new String[]{"image/jpeg"}, null);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    @TargetApi(29)
    private static boolean exportMediaStoreApi29(Context ctx, File srcFile, String dateKey) {
        try {
            ContentResolver cr = ctx.getContentResolver();
            ContentValues cv = new ContentValues();
            cv.put(MediaStore.Images.Media.DISPLAY_NAME, srcFile.getName());
            cv.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
            cv.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Zaxor/Quicksnap/" + dateKey);
            cv.put(MediaStore.Images.Media.IS_PENDING, 1);
            Uri uri = cr.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv);
            if (uri == null) return false;
            try (InputStream in = new FileInputStream(srcFile);
                 OutputStream out = cr.openOutputStream(uri)) {
                if (out == null) return false;
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            }
            cv.clear();
            cv.put(MediaStore.Images.Media.IS_PENDING, 0);
            cr.update(uri, cv, null, null);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    // ── 4. Daily Replay Gallery UI (Replay All Photos of the Day) ───────────

    public static void showQuicksnapDailyVaultSheet(final Activity act) {
        if (act == null || act.isFinishing()) return;
        pruneExpiredDays(act);
        final int accent = MessengerWave13Helpers.getCustomAccentColorInt();
        final List<String> dates = listAvailableDates(act);
        final String[] selectedDate = new String[]{dates.get(0)};

        LinearLayout root = new LinearLayout(act);
        root.setOrientation(LinearLayout.VERTICAL);

        // Date selector chips (Today, Yesterday, previous days)
        HorizontalScrollView dateScroll = new HorizontalScrollView(act);
        dateScroll.setHorizontalScrollBarEnabled(false);
        final LinearLayout dateBar = new LinearLayout(act);
        dateBar.setOrientation(LinearLayout.HORIZONTAL);
        dateScroll.addView(dateBar);
        LinearLayout.LayoutParams dslp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dslp.bottomMargin = dp(act, 10);
        root.addView(dateScroll, dslp);

        // Gallery list container
        ScrollView bodyScroll = new ScrollView(act);
        final LinearLayout galleryList = new LinearLayout(act);
        galleryList.setOrientation(LinearLayout.VERTICAL);
        bodyScroll.addView(galleryList);
        LinearLayout.LayoutParams bslp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(act, 380));
        root.addView(bodyScroll, bslp);

        final Runnable[] refreshRef = new Runnable[1];
        refreshRef[0] = () -> {
            dateBar.removeAllViews();
            String today = todayDateKey();
            for (final String d : dates) {
                boolean active = d.equals(selectedDate[0]);
                String label = d.equals(today)
                        ? MessengerI18n.t("Hôm nay (" + d + ")", "Today (" + d + ")")
                        : d;
                TextView chip = new TextView(act);
                chip.setText(label);
                chip.setTextColor(active ? 0xFF06101D : 0xFFE2E8F0);
                chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
                chip.setTypeface(Typeface.DEFAULT_BOLD);
                chip.setPadding(dp(act, 12), dp(act, 7), dp(act, 12), dp(act, 7));
                GradientDrawable cbg = new GradientDrawable();
                cbg.setColor(active ? accent : 0x44334155);
                cbg.setCornerRadius(dp(act, 999));
                chip.setBackground(cbg);
                chip.setOnClickListener(v -> {
                    haptic(v);
                    selectedDate[0] = d;
                    refreshRef[0].run();
                });
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                clp.rightMargin = dp(act, 8);
                dateBar.addView(chip, clp);
            }

            galleryList.removeAllViews();
            final List<VaultEntry> entries = listEntriesForDate(act, selectedDate[0]);

            // Manual-only save & 00:00 daily auto-reset policy badge
            TextView policyBadge = new TextView(act);
            policyBadge.setText(MessengerI18n.t(
                    "🔒 Chỉ lưu Thư viện khi bấm Lưu • Tự xóa sạch lúc 00:00 cho ngày mới",
                    "🔒 Manual Gallery Save Only • Auto-wipes at 00:00 for a fresh day"));
            policyBadge.setTextColor(0xFFE2E8F0);
            policyBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            policyBadge.setPadding(dp(act, 12), dp(act, 10), dp(act, 12), dp(act, 10));
            GradientDrawable atBg = new GradientDrawable();
            atBg.setColor(0x551E293B);
            atBg.setCornerRadius(dp(act, 12));
            policyBadge.setBackground(atBg);
            LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            alp.bottomMargin = dp(act, 10);
            galleryList.addView(policyBadge, alp);

            if (entries.isEmpty()) {
                TextView empty = new TextView(act);
                empty.setText(MessengerI18n.t(
                        "Chưa có Quicksnap nào trong ngày " + selectedDate[0] + ".\nKhi bạn lướt xem Quicksnap hôm nay, ảnh sẽ giữ tạm ở đây để quay lại từ ảnh đầu tiên (không tự lưu Thư viện) và tự xóa lúc 00:00!",
                        "No Quicksnaps for " + selectedDate[0] + " yet.\nSwiped Quicksnaps stay here temporarily so you can revisit from the first swipe (never auto-saved to Gallery) and reset at 00:00!"));
                empty.setTextColor(0xFF94A3B8);
                empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
                empty.setPadding(dp(act, 10), dp(act, 24), dp(act, 10), dp(act, 24));
                empty.setGravity(Gravity.CENTER);
                galleryList.addView(empty);
                return;
            }

            // Export all for day button
            TextView exportAll = new TextView(act);
            exportAll.setText(MessengerI18n.t(
                    "📥 Lưu toàn bộ " + entries.size() + " ảnh ngày " + selectedDate[0] + " vào Thư viện",
                    "📥 Save all " + entries.size() + " photos from " + selectedDate[0] + " to Gallery"));
            exportAll.setTextColor(0xFF06101D);
            exportAll.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            exportAll.setTypeface(Typeface.DEFAULT_BOLD);
            exportAll.setGravity(Gravity.CENTER);
            exportAll.setPadding(dp(act, 12), dp(act, 10), dp(act, 12), dp(act, 10));
            GradientDrawable ebg = new GradientDrawable();
            ebg.setColor(accent);
            ebg.setCornerRadius(dp(act, 14));
            exportAll.setBackground(ebg);
            exportAll.setOnClickListener(v -> {
                haptic(v);
                IO_EXEC.execute(() -> {
                    int ok = 0;
                    for (VaultEntry e : entries) {
                        if (exportFileToGallery(act, new File(e.filePath), selectedDate[0])) ok++;
                    }
                    final int count = ok;
                    MAIN.post(() -> Toast.makeText(act,
                            MessengerI18n.t("Đã lưu " + count + "/" + entries.size() + " ảnh vào Thư viện!",
                                    "Saved " + count + "/" + entries.size() + " photos to Gallery!"),
                            Toast.LENGTH_SHORT).show());
                });
            });
            LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            elp.bottomMargin = dp(act, 10);
            galleryList.addView(exportAll, elp);

            for (final VaultEntry entry : entries) {
                LinearLayout row = new LinearLayout(act);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(dp(act, 10), dp(act, 10), dp(act, 10), dp(act, 10));
                GradientDrawable rbg = new GradientDrawable();
                rbg.setColor(0x661E293B);
                rbg.setCornerRadius(dp(act, 14));
                rbg.setStroke(dp(act, 1), 0x3394A3B8);
                row.setBackground(rbg);

                ImageView thumb = new ImageView(act);
                thumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
                BitmapFactory.Options opts = new BitmapFactory.Options();
                opts.inSampleSize = 4;
                Bitmap tb = BitmapFactory.decodeFile(entry.filePath, opts);
                if (tb != null) thumb.setImageBitmap(tb);
                LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(dp(act, 64), dp(act, 64));
                tlp.rightMargin = dp(act, 10);
                row.addView(thumb, tlp);

                LinearLayout info = new LinearLayout(act);
                info.setOrientation(LinearLayout.VERTICAL);
                TextView t1 = new TextView(act);
                t1.setText("📸 " + entry.time);
                t1.setTextColor(0xFFF8FAFC);
                t1.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
                t1.setTypeface(Typeface.DEFAULT_BOLD);
                info.addView(t1);

                TextView t2 = new TextView(act);
                t2.setText(entry.fileName);
                t2.setTextColor(0xFF94A3B8);
                t2.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
                info.addView(t2);
                row.addView(info, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                TextView saveOne = makeOverlayPill(act, MessengerI18n.t("Lưu", "Save"), false);
                saveOne.setOnClickListener(v -> {
                    haptic(v);
                    IO_EXEC.execute(() -> {
                        boolean ok = exportFileToGallery(act, new File(entry.filePath), selectedDate[0]);
                        MAIN.post(() -> Toast.makeText(act,
                                ok ? MessengerI18n.t("Đã lưu vào Thư viện!", "Saved to Gallery!")
                                   : MessengerI18n.t("Lưu thất bại.", "Save failed."),
                                Toast.LENGTH_SHORT).show());
                    });
                });
                row.addView(saveOne);

                row.setOnClickListener(v -> showFullImageDialog(act, entry));
                LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                rlp.bottomMargin = dp(act, 8);
                galleryList.addView(row, rlp);
            }
        };

        refreshRef[0].run();
        MessengerWave13Helpers.showGlassSheetPublic(act,
                MessengerI18n.t("◀ Xem Lại Quicksnap Hôm Nay", "◀ Replay Today's Quicksnaps"),
                MessengerI18n.t("Quay lại từ lúc lướt lần đầu • Chỉ lưu Thư viện khi bấm Lưu • Reset 00:00",
                        "Revisit from your first swipe • Manual Gallery save only • Resets at 00:00"),
                accent, root);
    }

    private static void showFullImageDialog(final Activity act, final VaultEntry entry) {
        Dialog dlg = new Dialog(act);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(act);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackgroundColor(0xEE050814);
        box.setPadding(dp(act, 14), dp(act, 14), dp(act, 14), dp(act, 14));

        ImageView iv = new ImageView(act);
        iv.setAdjustViewBounds(true);
        iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        Bitmap bmp = BitmapFactory.decodeFile(entry.filePath);
        if (bmp != null) iv.setImageBitmap(bmp);
        box.addView(iv, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(act, 480)));

        TextView cap = new TextView(act);
        cap.setText("📸 " + entry.date + " • " + entry.time);
        cap.setTextColor(0xFFE2E8F0);
        cap.setGravity(Gravity.CENTER);
        cap.setPadding(0, dp(act, 10), 0, dp(act, 10));
        box.addView(cap);

        dlg.setContentView(box);
        Window w = dlg.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        }
        dlg.show();
    }

    // ── Helpers ─────────────────────────────────────────────────────────────

    private static JSONArray readIndexArray(File dayDir) {
        File idx = new File(dayDir, INDEX_FILE_NAME);
        if (!idx.isFile()) return new JSONArray();
        try (FileInputStream fis = new FileInputStream(idx)) {
            byte[] data = new byte[(int) idx.length()];
            int read = fis.read(data);
            if (read <= 0) return new JSONArray();
            return new JSONArray(new String(data, 0, read, StandardCharsets.UTF_8));
        } catch (Throwable ignored) {
            return new JSONArray();
        }
    }

    private static void writeIndexArray(File dayDir, JSONArray arr) {
        File idx = new File(dayDir, INDEX_FILE_NAME);
        try (FileOutputStream fos = new FileOutputStream(idx)) {
            fos.write(arr.toString().getBytes(StandardCharsets.UTF_8));
            fos.flush();
        } catch (Throwable ignored) {}
    }

    private static String sha256Short(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(12);
            for (int i = 0; i < 6; i++) {
                sb.append(String.format(Locale.US, "%02x", hash[i]));
            }
            return sb.toString();
        } catch (Throwable ignored) {
            return Integer.toHexString(input.hashCode());
        }
    }

    private static void haptic(View v) {
        try { v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK); } catch (Throwable ignored) {}
    }

    private static int dp(Context ctx, int v) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, v, ctx.getResources().getDisplayMetrics());
    }

    public static final class VaultEntry {
        public final String idKey;
        public final String date;
        public final String time;
        public final String fileName;
        public final String filePath;

        public VaultEntry(String idKey, String date, String time, String fileName, String filePath) {
            this.idKey = idKey;
            this.date = date;
            this.time = time;
            this.fileName = fileName;
            this.filePath = filePath;
        }
    }
}
