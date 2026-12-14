/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.messenger;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Clean-room MediaView One-Tap HD Saver for Messenger X0R.
 *
 * <p>Hooks {@code MediaViewFragment.onViewCreated}, {@code onDestroyView}, and active
 * {@code MediaMessageItem} updates to render a sleek floating {@code ⬇ HD} button that saves the
 * active full-resolution photo or video straight to {@code Download/Zaxor/Messenger/} via non-root
 * Android {@link MediaStore}. 100% Non-Root, Android API 26 compile-clean.
 */
@SuppressWarnings("unused")
public final class MessengerMediaHdSaver {
    private static final String TAG_HD_SAVE_BTN = "zaxor_mediaview_hd_btn";
    private static final long MAX_HD_MEDIA_BYTES = 50L * 1024L * 1024L;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService IO_EXEC = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "zaxor-mediaview-hd");
        t.setDaemon(true);
        return t;
    });

    private static volatile WeakReference<Object> activeFragmentRef = new WeakReference<>(null);
    private static volatile WeakReference<Object> activeItemRef = new WeakReference<>(null);
    private static volatile WeakReference<View> attachedOverlayBtn = new WeakReference<>(null);

    private MessengerMediaHdSaver() {}

    public static void onMediaViewCreated(final Object fragment, final View rootView) {
        if (fragment == null) return;
        activeFragmentRef = new WeakReference<>(fragment);
        Object scanned = scanFragmentForMediaItem(fragment);
        if (scanned != null) {
            activeItemRef = new WeakReference<>(scanned);
        }
        if (!MessengerSettings.isActive(MessengerPatchFeature.MEDIA_VIEW_HD_SAVER)) return;
        MAIN.post(() -> attachHdButton(fragment, rootView));
    }

    public static void onActiveMediaItemChanged(Object fragment, Object mediaItem) {
        if (fragment != null) {
            activeFragmentRef = new WeakReference<>(fragment);
        }
        if (mediaItem != null) {
            activeItemRef = new WeakReference<>(mediaItem);
        }
    }

    public static void onMediaViewDestroyed(Object fragment) {
        Object cur = activeFragmentRef.get();
        if (fragment == null || cur == null || cur == fragment) {
            activeFragmentRef = new WeakReference<>(null);
            activeItemRef = new WeakReference<>(null);
            MAIN.post(MessengerMediaHdSaver::detachHdButton);
        }
    }

    private static void attachHdButton(final Object fragment, final View rootView) {
        if (!MessengerSettings.isActive(MessengerPatchFeature.MEDIA_VIEW_HD_SAVER)) return;
        detachHdButton();
        try {
            FrameLayout hostContainer = null;
            Context ctx = rootView != null ? rootView.getContext() : null;
            if (rootView instanceof FrameLayout) {
                hostContainer = (FrameLayout) rootView;
            }
            Activity act = ctx instanceof Activity ? (Activity) ctx : MessengerRuntime.getCurrentActivity();
            if (hostContainer == null && act != null && !act.isFinishing() && !act.isDestroyed()) {
                View content = act.findViewById(android.R.id.content);
                if (content instanceof FrameLayout) hostContainer = (FrameLayout) content;
            }
            if (hostContainer == null) return;
            final Context uiCtx = hostContainer.getContext();

            final TextView btn = new TextView(uiCtx);
            btn.setTag(TAG_HD_SAVE_BTN);
            btn.setText("⬇ HD");
            btn.setTextColor(Color.WHITE);
            btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            btn.setTypeface(Typeface.DEFAULT_BOLD);
            btn.setPadding(dp(uiCtx, 13), dp(uiCtx, 7), dp(uiCtx, 13), dp(uiCtx, 7));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xCC0F172A);
            bg.setCornerRadius(dp(uiCtx, 18));
            bg.setStroke(dp(uiCtx, 1), 0x8838BDF8);
            btn.setBackground(bg);
            btn.setElevation(dp(uiCtx, 10));
            btn.setContentDescription(MessengerI18n.t("Tải ảnh/video HD về máy", "Save HD media to Downloads"));

            btn.setOnClickListener(v -> {
                final Context appCtx = uiCtx.getApplicationContext();
                Object item = activeItemRef.get();
                if (item == null) {
                    item = scanFragmentForMediaItem(activeFragmentRef.get());
                }
                final Uri targetUri = resolveBestMediaUri(item, activeFragmentRef.get());
                if (targetUri == null) {
                    Toast.makeText(appCtx, MessengerI18n.t(
                            "Không tìm thấy nguồn ảnh/video HD để tải.",
                            "Could not locate HD media URI for this item."), Toast.LENGTH_SHORT).show();
                    return;
                }
                Activity hostAct = uiCtx instanceof Activity ? (Activity) uiCtx : MessengerRuntime.getCurrentActivity();
                String uriStr = targetUri.toString();
                boolean looksVideo = uriStr.toLowerCase(Locale.ROOT).contains(".mp4")
                        || uriStr.toLowerCase(Locale.ROOT).contains("video");
                if (hostAct != null && !hostAct.isFinishing() && !hostAct.isDestroyed()) {
                    MessengerStoryQualityDownloader.showLiquidGlassPickerForUrl(
                            hostAct, uriStr, looksVideo,
                            MessengerI18n.t("Tải Ảnh / Video từ đoạn chat · Chọn chất lượng (X0R)",
                                    "Chat Media Downloader · Select quality (X0R)"));
                    return;
                }
                Toast.makeText(appCtx, MessengerI18n.t("Đang tải bản HD...", "Saving HD media..."), Toast.LENGTH_SHORT).show();
                IO_EXEC.submit(() -> {
                    final String savedPath = downloadAndSaveToDownloads(appCtx, targetUri);
                    MAIN.post(() -> Toast.makeText(appCtx, savedPath != null
                            ? MessengerI18n.t("Đã lưu HD: " + savedPath, "Saved HD: " + savedPath)
                            : MessengerI18n.t("Lưu HD thất bại.", "Failed to save HD media."),
                            Toast.LENGTH_LONG).show());
                });
            });

            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.TOP | Gravity.END);
            lp.topMargin = getStatusBarHeight(uiCtx) + dp(uiCtx, 14);
            lp.rightMargin = dp(uiCtx, 68);
            hostContainer.addView(btn, lp);
            attachedOverlayBtn = new WeakReference<>(btn);
        } catch (Throwable t) {
            MessengerLogger.w("attachHdButton skipped: " + t.getMessage());
        }
    }

    private static void detachHdButton() {
        try {
            View prev = attachedOverlayBtn.get();
            attachedOverlayBtn = new WeakReference<>(null);
            if (prev != null && prev.getParent() instanceof ViewGroup) {
                ((ViewGroup) prev.getParent()).removeView(prev);
            }
        } catch (Throwable ignored) {}
    }

    static Object scanFragmentForMediaItem(Object fragment) {
        if (fragment == null) return null;
        try {
            for (Class<?> c = fragment.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    if (Modifier.isStatic(f.getModifiers())) continue;
                    if (f.getType().getName().endsWith(".MediaMessageItem")) {
                        f.setAccessible(true);
                        Object v = f.get(fragment);
                        if (v != null) return v;
                    }
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }

    static Uri resolveBestMediaUri(Object mediaItem, Object fragment) {
        List<Uri> candidates = new ArrayList<>();
        if (mediaItem != null) {
            collectUrisFromMediaItem(mediaItem, candidates);
        }
        if (candidates.isEmpty() && fragment != null) {
            Object fallback = scanFragmentForMediaItem(fragment);
            if (fallback != null && fallback != mediaItem) {
                collectUrisFromMediaItem(fallback, candidates);
            }
        }
        if (candidates.isEmpty()) return null;
        // Prefer local file/content URI or full-size media URI over small thumbnails
        Uri best = null;
        int bestRank = -1;
        for (Uri u : candidates) {
            if (u == null) continue;
            String s = u.toString();
            if (s.isEmpty()) continue;
            int rank = scoreCandidateUri(s);
            if (rank > bestRank) {
                bestRank = rank;
                best = u;
            }
        }
        return best;
    }

    static int scoreCandidateUri(String uriStr) {
        if (uriStr == null || uriStr.isEmpty()) return -1;
        String low = uriStr.toLowerCase(Locale.ROOT);
        int score = 10;
        if (low.startsWith("file://") || low.startsWith("/")) score += 40;
        else if (low.startsWith("content://")) score += 30;
        else if (low.startsWith("https://")) score += 20;
        else if (!low.startsWith("http://")) return -1;
        if (low.contains(".mp4") || low.contains("video")) score += 15;
        if (low.contains("thumb") || low.contains("preview") || low.contains("_s.")) score -= 12;
        return score;
    }

    private static void collectUrisFromMediaItem(Object item, List<Uri> out) {
        try {
            // 1. Invoke zero-arg Uri-returning interface methods (e.g., MediaMessageItem.CAj(), Dfe())
            for (Method m : item.getClass().getMethods()) {
                if (m.getParameterTypes().length != 0) continue;
                Class<?> rt = m.getReturnType();
                if (rt == Uri.class) {
                    try {
                        Object v = m.invoke(item);
                        if (v instanceof Uri && !out.contains(v)) out.add((Uri) v);
                    } catch (Throwable ignored) {}
                } else if (rt.getName().endsWith(".MediaResource")) {
                    try {
                        Object mr = m.invoke(item);
                        if (mr != null) collectUriFields(mr, out);
                    } catch (Throwable ignored) {}
                }
            }
            // 2. Direct field scan on item
            collectUriFields(item, out);
        } catch (Throwable ignored) {}
    }

    private static void collectUriFields(Object obj, List<Uri> out) {
        if (obj == null) return;
        for (Class<?> c = obj.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                if (f.getType() == Uri.class) {
                    try {
                        f.setAccessible(true);
                        Object v = f.get(obj);
                        if (v instanceof Uri && !out.contains(v)) out.add((Uri) v);
                    } catch (Throwable ignored) {}
                }
            }
        }
    }

    @SuppressLint("InlinedApi")
    @SuppressWarnings("deprecation")
    private static String downloadAndSaveToDownloads(Context ctx, Uri sourceUri) {
        try {
            byte[] data = readBytesFromUri(ctx, sourceUri);
            if (data == null || data.length == 0) return null;
            String ext = sniffMediaExtension(data, sourceUri.toString());
            String mime = mimeForExt(ext);
            String kind = ".mp4".equals(ext) ? "Video" : "Photo";
            String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
            String fileName = "X0R_HD_" + kind + "_" + stamp + ext;

            String subFolder = "";
            if (MessengerSettings.isActive(MessengerPatchFeature.X0R_SENDER_FOLDER_ORGANIZER)) {
                String tk = MessengerPrivacySafetyHelpers.getLastOpenedChatThreadKey();
                if (tk != null && !tk.isEmpty()) {
                    subFolder = "/" + MessengerWave15Helpers.sanitizeSenderFolderName(tk);
                }
            }

            if (Build.VERSION.SDK_INT >= 29) {
                ContentValues cv = new ContentValues();
                cv.put(MediaStore.Downloads.DISPLAY_NAME, fileName);
                cv.put(MediaStore.Downloads.MIME_TYPE, mime);
                cv.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/Zaxor/Messenger" + subFolder);
                cv.put(MediaStore.Downloads.IS_PENDING, 1);
                ContentResolver cr = ctx.getContentResolver();
                Uri dest = cr.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
                if (dest == null) return null;
                try {
                    try (OutputStream os = cr.openOutputStream(dest)) {
                        if (os == null) {
                            cr.delete(dest, null, null);
                            return null;
                        }
                        os.write(data);
                        os.flush();
                    }
                    ContentValues done = new ContentValues();
                    done.put(MediaStore.Downloads.IS_PENDING, 0);
                    cr.update(dest, done, null, null);
                    return "Download/Zaxor/Messenger" + subFolder + "/" + fileName;
                } catch (Throwable err) {
                    try { cr.delete(dest, null, null); } catch (Throwable ignored) {}
                    throw err;
                }
            }
            File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                    "Zaxor/Messenger" + subFolder);
            if (!dir.exists() && !dir.mkdirs()) return null;
            File out = new File(dir, fileName);
            try (FileOutputStream fos = new FileOutputStream(out)) {
                fos.write(data);
                fos.flush();
            }
            return out.getAbsolutePath();
        } catch (Throwable t) {
            MessengerLogger.w("downloadAndSaveToDownloads failed: " + t.getMessage());
            return null;
        }
    }

    private static byte[] readBytesFromUri(Context ctx, Uri uri) throws Exception {
        String s = uri.toString();
        if (s.startsWith("http://") || s.startsWith("https://")) {
            HttpURLConnection conn = null;
            try {
                conn = (HttpURLConnection) new URL(s).openConnection();
                conn.setConnectTimeout(8_000);
                conn.setReadTimeout(15_000);
                conn.setInstanceFollowRedirects(true);
                int code = conn.getResponseCode();
                if (code < 200 || code >= 300) return null;
                if (conn.getContentLengthLong() > MAX_HD_MEDIA_BYTES) return null;
                try (InputStream is = conn.getInputStream()) {
                    return readStreamCapped(is, MAX_HD_MEDIA_BYTES);
                }
            } finally {
                if (conn != null) {
                    try { conn.disconnect(); } catch (Throwable ignored) {}
                }
            }
        }
        if ("file".equalsIgnoreCase(uri.getScheme()) || s.startsWith("/")) {
            String path = "file".equalsIgnoreCase(uri.getScheme()) ? uri.getPath() : s;
            if (path == null) return null;
            File f = new File(path);
            if (!f.isFile() || f.length() <= 0L || f.length() > MAX_HD_MEDIA_BYTES) return null;
            try (FileInputStream fis = new FileInputStream(f)) {
                return readStreamCapped(fis, MAX_HD_MEDIA_BYTES);
            }
        }
        try (InputStream is = ctx.getContentResolver().openInputStream(uri)) {
            return is != null ? readStreamCapped(is, MAX_HD_MEDIA_BYTES) : null;
        }
    }

    private static byte[] readStreamCapped(InputStream is, long cap) throws Exception {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        byte[] buf = new byte[16_384];
        long total = 0L;
        int n;
        while ((n = is.read(buf)) != -1) {
            total += n;
            if (total > cap) return null;
            bos.write(buf, 0, n);
        }
        return bos.toByteArray();
    }

    static String sniffMediaExtension(byte[] b, String hint) {
        if (b.length >= 12) {
            if ((b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF) return ".jpg";
            if ((b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G') return ".png";
            if (b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
                    && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P') return ".webp";
            if (b[0] == 'G' && b[1] == 'I' && b[2] == 'F' && b[3] == '8') return ".gif";
            if (b[4] == 'f' && b[5] == 't' && b[6] == 'y' && b[7] == 'p') {
                String brand = new String(b, 8, 4, StandardCharsets.US_ASCII);
                return brand.startsWith("M4A") ? ".m4a" : ".mp4";
            }
        }
        if (hint != null && hint.toLowerCase(Locale.ROOT).contains(".mp4")) return ".mp4";
        return ".jpg";
    }

    private static String mimeForExt(String ext) {
        if (".png".equals(ext)) return "image/png";
        if (".webp".equals(ext)) return "image/webp";
        if (".gif".equals(ext)) return "image/gif";
        if (".mp4".equals(ext)) return "video/mp4";
        return "image/jpeg";
    }

    private static int getStatusBarHeight(Context ctx) {
        try {
            int resId = ctx.getResources().getIdentifier("status_bar_height", "dimen", "android");
            if (resId > 0) return ctx.getResources().getDimensionPixelSize(resId);
        } catch (Throwable ignored) {}
        return dp(ctx, 28);
    }

    private static int dp(Context ctx, int d) {
        return Math.round(d * ctx.getResources().getDisplayMetrics().density);
    }
}
