/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketWave15NativeEngine.java
// Java / Android API 26+ / Clean-room runtime engine for Locket Wave 15 Native 2.5.0 features

package app.zaxor.extension.locket;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Clean-room runtime engine for Locket Wave 15 Native 2.5.0 features:
 * <ul>
 *   <li>Camera Roll Video Moment Uploader &amp; Motion Photo Video staging</li>
 *   <li>Settings Contact &amp; PII Masker (email &amp; phone obfuscation for safe screenshots)</li>
 *   <li>Camera Film Styles &amp; Theme Studio (6 curated non-destructive presets)</li>
 *   <li>Custom Streak Counter Spoofer (local streak badge &amp; config override)</li>
 *   <li>Moment Capture Timestamp Spoofer (hour offset or pinned HH:mm clock)</li>
 *   <li>Split-Screen &amp; Freeform Multi-Window status helper</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class LocketWave15NativeEngine {

    private static final String PREFS_NAME = "locket_wave15_native_prefs";
    private static final String KEY_CAMERA_STYLE = "w15_camera_style";
    private static final String KEY_SPOOF_STREAK = "w15_spoof_streak";
    private static final String KEY_TIME_OFFSET_HRS = "w15_time_offset_hrs";
    private static final String KEY_PINNED_TIME = "w15_pinned_time";
    private static final String KEY_QUICK_STRIP_COLLAPSED = "quick_strip_collapsed";

    public static final String STYLE_CLASSIC = "CLASSIC";
    public static final String STYLE_DISPOSABLE_90S = "DISPOSABLE_90S";
    public static final String STYLE_CINESTILL_800T = "CINESTILL_800T";
    public static final String STYLE_SOFT_PASTEL = "SOFT_PASTEL";
    public static final String STYLE_NOIR_MONO = "NOIR_MONO";
    public static final String STYLE_SUNSET_WARMTH = "SUNSET_WARMTH";

    private static final String[] ALL_STYLES = {
            STYLE_CLASSIC,
            STYLE_DISPOSABLE_90S,
            STYLE_CINESTILL_800T,
            STYLE_SOFT_PASTEL,
            STYLE_NOIR_MONO,
            STYLE_SUNSET_WARMTH
    };

    private static final long MAX_VIDEO_COPY_BYTES = 48L * 1024L * 1024L;
    private static final long MAX_VIDEO_DURATION_MS = 60_000L;

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("([A-Za-z0-9._%+-])([A-Za-z0-9._%+-]*)(@[A-Za-z0-9.-]+\\.[A-Za-z]{2,})");
    private static final Pattern PHONE_PATTERN =
            Pattern.compile("(\\+?\\d[\\d\\s().-]{5,}\\d{2})");
    private static final Pattern PINNED_TIME_PATTERN =
            Pattern.compile("^([01]?\\d|2[0-3]):([0-5]\\d)$");

    private static volatile Handler mainHandler;
    private static volatile File lastStagedVideoFile;

    private LocketWave15NativeEngine() {
    }

    private static boolean isFeatureActive(LocketPatchFeature feature) {
        return !LocketPatchesSettings.isPaused()
                && LocketPatchesSettings.isApplied(feature)
                && LocketPatchesSettings.isActive(feature);
    }

    private static SharedPreferences prefs() {
        Context ctx = LocketPatchesSettings.getAppContext();
        return ctx == null ? null : ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    // -------------------------------------------------------------------------
    // 1. Settings Contact & PII Masker
    // -------------------------------------------------------------------------

    public static boolean isSettingsPrivacyMaskActive() {
        return isFeatureActive(LocketPatchFeature.SETTINGS_PRIVACY_MASKER);
    }

    /** Masks an email address while keeping domain readability (e.g. {@code k***@gmail.com}). */
    public static String maskEmail(String raw) {
        if (raw == null || raw.isEmpty()) {
            return raw;
        }
        Matcher m = EMAIL_PATTERN.matcher(raw);
        if (!m.find()) {
            return raw;
        }
        StringBuffer sb = new StringBuffer();
        do {
            String first = m.group(1);
            String domain = m.group(3);
            m.appendReplacement(sb, Matcher.quoteReplacement(first + "••••" + domain));
        } while (m.find());
        m.appendTail(sb);
        return sb.toString();
    }

    /** Masks a phone number while keeping only the last 2 digits (e.g. {@code •••••••89}). */
    public static String maskPhone(String raw) {
        if (raw == null || raw.isEmpty()) {
            return raw;
        }
        Matcher m = PHONE_PATTERN.matcher(raw);
        if (!m.find()) {
            return raw;
        }
        StringBuffer sb = new StringBuffer();
        do {
            String full = m.group(1);
            String digitsOnly = full.replaceAll("\\D", "");
            String tail = digitsOnly.length() >= 2
                    ? digitsOnly.substring(digitsOnly.length() - 2)
                    : digitsOnly;
            String masked = (full.startsWith("+") ? "+•• " : "") + "••••••" + tail;
            m.appendReplacement(sb, Matcher.quoteReplacement(masked));
        } while (m.find());
        m.appendTail(sb);
        return sb.toString();
    }

    /** Masks email or phone substrings if Settings Privacy Masker is active. */
    public static CharSequence maskDisplayTextIfSensitive(CharSequence input) {
        if (input == null || !isSettingsPrivacyMaskActive()) {
            return input;
        }
        String text = input.toString();
        if (text.indexOf('@') < 0 && !containsDigitRun(text)) {
            return input;
        }
        String masked = maskEmail(text);
        masked = maskPhone(masked);
        return masked.equals(text) ? input : masked;
    }

    private static boolean containsDigitRun(String s) {
        int digits = 0;
        for (int i = 0; i < s.length(); i++) {
            if (Character.isDigit(s.charAt(i))) {
                digits++;
                if (digits >= 7) {
                    return true;
                }
            }
        }
        return false;
    }

    // -------------------------------------------------------------------------
    // 2. Camera Film Styles & Theme Studio
    // -------------------------------------------------------------------------

    public static boolean isCameraStylesActive() {
        return isFeatureActive(LocketPatchFeature.CAMERA_FILM_STYLES);
    }

    public static String getActiveCameraStyle() {
        SharedPreferences p = prefs();
        String val = p == null ? STYLE_CLASSIC : p.getString(KEY_CAMERA_STYLE, STYLE_CLASSIC);
        for (String s : ALL_STYLES) {
            if (s.equals(val)) {
                return s;
            }
        }
        return STYLE_CLASSIC;
    }

    public static void setActiveCameraStyle(String style) {
        if (style == null) {
            return;
        }
        for (String s : ALL_STYLES) {
            if (s.equals(style)) {
                SharedPreferences p = prefs();
                if (p != null) {
                    p.edit().putString(KEY_CAMERA_STYLE, s).apply();
                }
                return;
            }
        }
    }

    public static String cycleCameraStyle() {
        String current = getActiveCameraStyle();
        int idx = 0;
        for (int i = 0; i < ALL_STYLES.length; i++) {
            if (ALL_STYLES[i].equals(current)) {
                idx = (i + 1) % ALL_STYLES.length;
                break;
            }
        }
        String next = ALL_STYLES[idx];
        setActiveCameraStyle(next);
        return next;
    }

    /** Applies the active camera film style color grade onto a captured bitmap. */
    public static Bitmap applyCameraStyle(Bitmap src) {
        if (src == null || src.isRecycled() || !isCameraStylesActive()) {
            return src;
        }
        String style = getActiveCameraStyle();
        if (STYLE_CLASSIC.equals(style)) {
            return src;
        }
        ColorMatrix cm = buildStyleMatrix(style);
        Bitmap out = Bitmap.createBitmap(src.getWidth(), src.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(out);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        paint.setColorFilter(new ColorMatrixColorFilter(cm));
        canvas.drawBitmap(src, 0f, 0f, paint);
        return out;
    }

    public static ColorMatrix buildStyleMatrix(String style) {
        ColorMatrix cm = new ColorMatrix();
        if (STYLE_DISPOSABLE_90S.equals(style)) {
            cm.set(new float[]{
                    1.08f, 0.04f, -0.02f, 0f, 8f,
                    0.02f, 1.04f, 0.02f, 0f, 6f,
                    -0.04f, 0.03f, 0.92f, 0f, 10f,
                    0f, 0f, 0f, 1f, 0f
            });
        } else if (STYLE_CINESTILL_800T.equals(style)) {
            cm.set(new float[]{
                    0.96f, 0.02f, 0.06f, 0f, -4f,
                    0.01f, 1.00f, 0.05f, 0f, 2f,
                    0.04f, 0.06f, 1.14f, 0f, 12f,
                    0f, 0f, 0f, 1f, 0f
            });
        } else if (STYLE_SOFT_PASTEL.equals(style)) {
            cm.setSaturation(0.84f);
            ColorMatrix lift = new ColorMatrix(new float[]{
                    1.02f, 0f, 0f, 0f, 14f,
                    0f, 1.02f, 0f, 0f, 14f,
                    0f, 0f, 1.04f, 0f, 16f,
                    0f, 0f, 0f, 1f, 0f
            });
            cm.postConcat(lift);
        } else if (STYLE_NOIR_MONO.equals(style)) {
            cm.setSaturation(0f);
            ColorMatrix contrast = new ColorMatrix(new float[]{
                    1.18f, 0f, 0f, 0f, -18f,
                    0f, 1.18f, 0f, 0f, -18f,
                    0f, 0f, 1.18f, 0f, -18f,
                    0f, 0f, 0f, 1f, 0f
            });
            cm.postConcat(contrast);
        } else if (STYLE_SUNSET_WARMTH.equals(style)) {
            cm.set(new float[]{
                    1.15f, 0.04f, 0f, 0f, 10f,
                    0.02f, 1.02f, 0f, 0f, 4f,
                    0f, 0f, 0.86f, 0f, -6f,
                    0f, 0f, 0f, 1f, 0f
            });
        }
        return cm;
    }

    // -------------------------------------------------------------------------
    // 3. Custom Streak Counter Spoofer
    // -------------------------------------------------------------------------

    public static boolean isStreakSpooferActive() {
        return isFeatureActive(LocketPatchFeature.STREAK_COUNTER_SPOOFER);
    }

    public static int getSpoofedStreakCount() {
        SharedPreferences p = prefs();
        int val = p == null ? 365 : p.getInt(KEY_SPOOF_STREAK, 365);
        return Math.max(0, Math.min(99999, val));
    }

    public static void setSpoofedStreakCount(int count) {
        int clamped = Math.max(0, Math.min(99999, count));
        SharedPreferences p = prefs();
        if (p != null) {
            p.edit().putInt(KEY_SPOOF_STREAK, clamped).apply();
        }
    }

    public static String buildSpoofedStreakConfigJson() {
        int count = getSpoofedStreakCount();
        return "{\"enabled\":true,\"enable_streak_record\":true,\"minimum_display_count\":0,"
                + "\"widget_streak_visibility_setting_enabled\":true,\"local_override_count\":"
                + count + "}";
    }

    /** Structural DEX hook target for Locket 2.5.1 PastMomentStreak deserializer. */
    public static double resolveSpoofedStreakDouble(double realCount) {
        if (!isStreakSpooferActive()) {
            return realCount;
        }
        return (double) getSpoofedStreakCount();
    }

    // -------------------------------------------------------------------------
    // 4. Moment Capture Timestamp Spoofer
    // -------------------------------------------------------------------------

    public static boolean isTimeSpooferActive() {
        return isFeatureActive(LocketPatchFeature.MOMENT_TIME_SPOOFER);
    }

    public static int getTimeOffsetHours() {
        SharedPreferences p = prefs();
        int val = p == null ? 0 : p.getInt(KEY_TIME_OFFSET_HRS, 0);
        return Math.max(-24, Math.min(24, val));
    }

    public static void setTimeOffsetHours(int hours) {
        int clamped = Math.max(-24, Math.min(24, hours));
        SharedPreferences p = prefs();
        if (p != null) {
            p.edit().putInt(KEY_TIME_OFFSET_HRS, clamped).apply();
        }
    }

    public static String getPinnedTimeLabel() {
        SharedPreferences p = prefs();
        String raw = p == null ? "" : p.getString(KEY_PINNED_TIME, "");
        return raw != null && PINNED_TIME_PATTERN.matcher(raw).matches() ? raw : "";
    }

    public static void setPinnedTimeLabel(String hhmm) {
        SharedPreferences p = prefs();
        if (p == null) {
            return;
        }
        String clean = hhmm == null ? "" : hhmm.trim();
        if (clean.isEmpty() || PINNED_TIME_PATTERN.matcher(clean).matches()) {
            p.edit().putString(KEY_PINNED_TIME, clean).apply();
        }
    }

    /** Returns the effective spoofed {@link Date} when time spoofing is enabled. */
    public static Date resolveEffectiveDate(Date realDate) {
        Date base = realDate != null ? realDate : new Date();
        if (!isTimeSpooferActive()) {
            return base;
        }
        Calendar cal = Calendar.getInstance();
        cal.setTime(base);
        String pinned = getPinnedTimeLabel();
        if (!pinned.isEmpty()) {
            String[] parts = pinned.split(":");
            cal.set(Calendar.HOUR_OF_DAY, Integer.parseInt(parts[0]));
            cal.set(Calendar.MINUTE, Integer.parseInt(parts[1]));
            return cal.getTime();
        }
        int offset = getTimeOffsetHours();
        if (offset != 0) {
            cal.add(Calendar.HOUR_OF_DAY, offset);
        }
        return cal.getTime();
    }

    /** Formats the effective time string (e.g. {@code 02:14}) for overlays and badges. */
    public static String formatEffectiveTime(Date realDate) {
        Date effective = resolveEffectiveDate(realDate);
        return new SimpleDateFormat("HH:mm", Locale.getDefault()).format(effective);
    }

    /** Structural DEX hook target for Locket 2.5.1 System::currentTimeMillis callable references. */
    public static long resolveNowMillis(long realMillis) {
        if (!isTimeSpooferActive()) {
            return realMillis;
        }
        String pinned = getPinnedTimeLabel();
        if (!pinned.isEmpty()) {
            Calendar cal = Calendar.getInstance();
            cal.setTimeInMillis(realMillis);
            String[] parts = pinned.split(":");
            cal.set(Calendar.HOUR_OF_DAY, Integer.parseInt(parts[0]));
            cal.set(Calendar.MINUTE, Integer.parseInt(parts[1]));
            return cal.getTimeInMillis();
        }
        int offset = getTimeOffsetHours();
        return offset == 0 ? realMillis : realMillis + (offset * 3_600_000L);
    }

    // -------------------------------------------------------------------------
    // 5. Camera Roll Video Moment Uploader & Motion Photo Video Staging
    // -------------------------------------------------------------------------

    public static boolean isCameraRollVideoUploadActive() {
        return isFeatureActive(LocketPatchFeature.CAMERA_ROLL_VIDEO_UPLOAD);
    }

    public static boolean isMotionPhotoExtractorActive() {
        return isFeatureActive(LocketPatchFeature.MOTION_PHOTO_VIDEO_EXTRACTOR);
    }

    public static File getLastStagedVideoFile() {
        return lastStagedVideoFile;
    }

    /** Copies a picked gallery {@code video/*} URI to app cache and stages it for Locket video upload. */
    public static void handlePickedVideoUriAsync(Context appCtx, Uri videoUri) {
        if (appCtx == null || videoUri == null) {
            return;
        }
        File outDir = new File(appCtx.getCacheDir(), "kazexor_video_upload");
        if (!outDir.exists() && !outDir.mkdirs()) {
            showToast(appCtx, LocketI18n.tr(
                    "Không tạo được bộ nhớ đệm video.",
                    "Could not create video upload cache."
            ));
            return;
        }
        File dest = new File(outDir, String.format(Locale.US, "locket_roll_%d.mp4", System.currentTimeMillis()));
        if (!copyUriBounded(appCtx.getContentResolver(), videoUri, dest, MAX_VIDEO_COPY_BYTES)) {
            showToast(appCtx, LocketI18n.tr(
                    "Không đọc được video (giới hạn 48 MB).",
                    "Could not read selected video (48 MB limit)."
            ));
            return;
        }
        stageLocalVideoFile(appCtx, dest);
    }

    /** Validates duration, caches, and triggers Locket's native video crop/upload flow on a local MP4 file. */
    public static void stageLocalVideoFile(Context appCtx, File mp4File) {
        if (appCtx == null || mp4File == null || !mp4File.isFile()) {
            return;
        }
        long durationMs = readVideoDurationMs(mp4File.getAbsolutePath());
        if (durationMs <= 0L) {
            showToast(appCtx, LocketI18n.tr(
                    "Tệp video không hợp lệ hoặc bị hỏng.",
                    "Selected video file is invalid or corrupted."
            ));
            return;
        }
        lastStagedVideoFile = mp4File;
        String secLabel = String.format(Locale.US, "%.1fs", Math.min(durationMs, MAX_VIDEO_DURATION_MS) / 1000.0);
        LocketPatchesLogger.info("VideoRollUpload",
                "Staged local MP4 (" + secLabel + ", " + (mp4File.length() / 1024L) + " KB): " + mp4File.getName());

        postMain(() -> {
            Activity host = LocketPatchesEntry.getCurrentActivity();
            if (host != null && !host.isFinishing() && !host.isDestroyed()) {
                Intent shareSelf = new Intent(Intent.ACTION_SEND);
                shareSelf.setPackage(appCtx.getPackageName());
                shareSelf.setType("video/mp4");
                shareSelf.putExtra("kazexor_staged_video_path", mp4File.getAbsolutePath());
                shareSelf.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                try {
                    if (shareSelf.resolveActivity(appCtx.getPackageManager()) != null) {
                        host.startActivity(shareSelf);
                        return;
                    }
                } catch (RuntimeException ignored) {
                    // Fall through to status toast if target activity is not exported for SEND.
                }
            }
            showToast(appCtx, LocketI18n.tr(
                    "Đã chuẩn bị video (" + secLabel + ") sẵn sàng đăng Locket!",
                    "Staged gallery video (" + secLabel + ") ready for Locket upload!"
            ));
        });
    }

    private static long readVideoDurationMs(String path) {
        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
        try {
            retriever.setDataSource(path);
            String durStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
            return durStr != null ? Long.parseLong(durStr) : 0L;
        } catch (RuntimeException e) {
            return 0L;
        } finally {
            try {
                retriever.release();
            } catch (IOException | RuntimeException ignored) {
                // Ignore release errors.
            }
        }
    }

    private static boolean copyUriBounded(ContentResolver resolver, Uri uri, File dest, long maxBytes) {
        if (resolver == null) {
            return false;
        }
        try (InputStream in = resolver.openInputStream(uri);
             FileOutputStream out = new FileOutputStream(dest)) {
            if (in == null) {
                return false;
            }
            byte[] buf = new byte[16384];
            long total = 0L;
            int n;
            while ((n = in.read(buf)) != -1) {
                total += n;
                if (total > maxBytes) {
                    return false;
                }
                out.write(buf, 0, n);
            }
            out.flush();
            return total > 0L;
        } catch (IOException | SecurityException e) {
            LocketPatchesLogger.warn("VideoRollUpload", "Video copy failed: " + e.getMessage());
            return false;
        }
    }

    // -------------------------------------------------------------------------
    // 6. Split-Screen & Freeform Multi-Window
    // -------------------------------------------------------------------------

    public static boolean isMultiWindowEnabled() {
        return isFeatureActive(LocketPatchFeature.MULTI_WINDOW_SUPPORT);
    }

    // -------------------------------------------------------------------------
    // 7. Foldable Cover Screen & Compact Viewfinder
    // -------------------------------------------------------------------------

    public static boolean isCoverScreenCompactActive() {
        return isFeatureActive(LocketPatchFeature.COVER_SCREEN_COMPACT_LAYOUT);
    }

    /** Lifecycle entry point invoked from {@link LocketLifecycle#onActivityResumed(Activity)}. */
    public static void onHostActivityResumed(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        if (isCoverScreenCompactActive() && isCompactOrCoverViewport(activity)) {
            applyCompactCoverLayout(activity);
        }
        if (isSettingsPrivacyMaskActive()) {
            maskSensitiveTextViews(activity);
        }
        removeViewfinderQuickStrip(activity);
        LocketIosViewfinderOverlay.attachOrRefresh(activity);
    }

    private static final String TAG_QUICK_STRIP = "kazexor_viewfinder_quick_bar";

    public static boolean isQuickStripCollapsed() {
        SharedPreferences p = prefs();
        return p == null || p.getBoolean(KEY_QUICK_STRIP_COLLAPSED, true);
    }

    public static void setQuickStripCollapsed(boolean collapsed) {
        SharedPreferences p = prefs();
        if (p != null) {
            p.edit().putBoolean(KEY_QUICK_STRIP_COLLAPSED, collapsed).apply();
        }
    }

    /** Attaches a minimal frosted dark-glass dock (collapsed to a single '✦' button by default) at top-right of the viewfinder. */
    public static void attachViewfinderQuickStrip(final Activity activity) {
        if (activity == null || activity.getWindow() == null) {
            return;
        }
        android.view.View decor = activity.getWindow().getDecorView();
        if (!(decor instanceof android.view.ViewGroup)) {
            return;
        }
        final android.view.ViewGroup root = (android.view.ViewGroup) decor;
        root.post(() -> {
            if (activity.isFinishing() || activity.isDestroyed()) {
                return;
            }
            if (root.findViewWithTag(TAG_QUICK_STRIP) != null) {
                return;
            }
            float dp = activity.getResources().getDisplayMetrics().density;
            final android.widget.LinearLayout bar = new android.widget.LinearLayout(activity);
            bar.setTag(TAG_QUICK_STRIP);
            bar.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            bar.setGravity(android.view.Gravity.CENTER_VERTICAL);
            int pad = Math.round(4f * dp);
            bar.setPadding(pad, pad, pad, pad);

            android.graphics.drawable.GradientDrawable capsuleBg = new android.graphics.drawable.GradientDrawable();
            capsuleBg.setColor(0xBB0D0F14);
            capsuleBg.setCornerRadius(22f * dp);
            capsuleBg.setStroke(Math.max(1, Math.round(1f * dp)), 0x28FFFFFF);
            bar.setBackground(capsuleBg);

            final boolean[] collapsed = {isQuickStripCollapsed()};
            final Runnable dimRunnable = () -> {
                if (bar.isAttachedToWindow()) {
                    float targetAlpha = collapsed[0] ? 0.45f : 0.70f;
                    bar.animate().alpha(targetAlpha).setDuration(250L).start();
                }
            };
            final Runnable bumpVisibility = () -> {
                bar.removeCallbacks(dimRunnable);
                bar.animate().cancel();
                bar.setAlpha(1.0f);
                bar.postDelayed(dimRunnable, 4000L);
            };

            final android.widget.LinearLayout toolsContainer = new android.widget.LinearLayout(activity);
            toolsContainer.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            toolsContainer.setGravity(android.view.Gravity.CENTER_VERTICAL);

            if (isCameraStylesActive()) {
                final android.widget.TextView styleBtn = buildQuickPill(
                        activity,
                        dp,
                        shortStyleName(getActiveCameraStyle()),
                        0xFFFDE047
                );
                styleBtn.setOnClickListener(v -> {
                    bumpVisibility.run();
                    String next = cycleCameraStyle();
                    styleBtn.setText(shortStyleName(next));
                    Toast.makeText(activity, "Style: " + next, Toast.LENGTH_SHORT).show();
                });
                toolsContainer.addView(styleBtn);
            }

            if (isCameraRollVideoUploadActive()) {
                android.widget.TextView vidBtn = buildQuickPill(
                        activity,
                        dp,
                        "Video",
                        0xFFE2E8F0
                );
                vidBtn.setOnClickListener(v -> {
                    bumpVisibility.run();
                    LocketGalleryPhotoUploader.openPhotoPicker(activity);
                });
                toolsContainer.addView(vidBtn);
            }

            if (LocketWave16ApexEngine.isAnyQuickToolActive()) {
                android.widget.TextView apexBtn = buildQuickPill(
                        activity,
                        dp,
                        "Tools",
                        0xFFC4B5FD
                );
                apexBtn.setOnClickListener(v -> {
                    bumpVisibility.run();
                    LocketWave16ApexEngine.showQuickApexToolsSheet(activity);
                });
                toolsContainer.addView(apexBtn);
            }

            android.widget.TextView studioBtn = buildQuickPill(
                    activity,
                    dp,
                    "Studio",
                    0xFF7DD3FC
            );
            studioBtn.setOnClickListener(v -> {
                bumpVisibility.run();
                LocketApexCreativeStudioDialog.show(activity);
            });
            toolsContainer.addView(studioBtn);

            toolsContainer.setVisibility(collapsed[0] ? android.view.View.GONE : android.view.View.VISIBLE);
            bar.addView(toolsContainer);

            final android.widget.TextView toggleBtn = buildQuickPill(
                    activity,
                    dp,
                    collapsed[0] ? "✦" : "×",
                    0xFFF8FAFC
            );
            toggleBtn.setOnClickListener(v -> {
                collapsed[0] = !collapsed[0];
                toolsContainer.setVisibility(collapsed[0] ? android.view.View.GONE : android.view.View.VISIBLE);
                toggleBtn.setText(collapsed[0] ? "✦" : "×");
                setQuickStripCollapsed(collapsed[0]);
                bumpVisibility.run();
            });
            bar.addView(toggleBtn);

            android.widget.FrameLayout.LayoutParams lp = new android.widget.FrameLayout.LayoutParams(
                    android.view.ViewGroup.LayoutParams.WRAP_CONTENT,
                    android.view.ViewGroup.LayoutParams.WRAP_CONTENT
            );
            lp.gravity = android.view.Gravity.TOP | android.view.Gravity.END;
            lp.topMargin = Math.round(145f * dp);
            lp.rightMargin = Math.round(14f * dp);
            root.addView(bar, lp);
            bumpVisibility.run();
        });
    }

    public static void removeViewfinderQuickStrip(Activity activity) {
        if (activity == null || activity.getWindow() == null) {
            return;
        }
        android.view.View decor = activity.getWindow().getDecorView();
        if (!(decor instanceof android.view.ViewGroup)) {
            return;
        }
        final android.view.ViewGroup root = (android.view.ViewGroup) decor;
        root.post(() -> {
            android.view.View existing = root.findViewWithTag(TAG_QUICK_STRIP);
            if (existing != null) {
                root.removeView(existing);
            }
        });
    }

    private static android.widget.TextView buildQuickPill(Activity activity, float dp, String label, int textColor) {
        android.widget.TextView tv = new android.widget.TextView(activity);
        tv.setText(label);
        tv.setTextColor(textColor);
        tv.setTextSize(11.5f);
        tv.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.BOLD));
        int hPad = Math.round(9f * dp);
        int vPad = Math.round(5f * dp);
        tv.setPadding(hPad, vPad, hPad, vPad);
        tv.setBackgroundColor(0x00000000);
        return tv;
    }

    private static String shortStyleName(String style) {
        if (STYLE_DISPOSABLE_90S.equals(style)) return "90s";
        if (STYLE_CINESTILL_800T.equals(style)) return "800T";
        if (STYLE_SOFT_PASTEL.equals(style)) return "Pastel";
        if (STYLE_NOIR_MONO.equals(style)) return "Noir";
        if (STYLE_SUNSET_WARMTH.equals(style)) return "Sunset";
        return "Classic";
    }

    private static final String TAG_PII_MASK_OVERLAY = "kazexor_pii_mask_overlay";

    /** Masks email & phone strings in both Android TextViews and Jetpack Compose Semantics/Accessibility nodes. */
    public static void maskSensitiveTextViews(Activity activity) {
        if (activity == null || activity.getWindow() == null) {
            return;
        }
        android.view.View decor = activity.getWindow().getDecorView();
        if (!(decor instanceof android.view.ViewGroup)) {
            return;
        }
        final android.view.ViewGroup root = (android.view.ViewGroup) decor;
        root.post(() -> {
            clearPiiMaskOverlays(root);
            maskTextViewsRecursive(root, 0);
            maskComposeAccessibilityNodes(root);
        });
    }

    private static void clearPiiMaskOverlays(android.view.ViewGroup root) {
        for (int i = root.getChildCount() - 1; i >= 0; i--) {
            android.view.View child = root.getChildAt(i);
            if (TAG_PII_MASK_OVERLAY.equals(child.getTag())) {
                root.removeViewAt(i);
            }
        }
    }

    private static void maskComposeAccessibilityNodes(android.view.ViewGroup root) {
        try {
            android.view.accessibility.AccessibilityNodeInfo rootInfo = root.createAccessibilityNodeInfo();
            if (rootInfo == null) {
                return;
            }
            int[] rootLoc = new int[2];
            root.getLocationOnScreen(rootLoc);
            java.util.ArrayDeque<android.view.accessibility.AccessibilityNodeInfo> queue = new java.util.ArrayDeque<>();
            queue.add(rootInfo);
            int maskedCount = 0;
            while (!queue.isEmpty() && maskedCount < 8) {
                android.view.accessibility.AccessibilityNodeInfo node = queue.poll();
                if (node == null) continue;
                CharSequence txt = node.getText();
                CharSequence desc = node.getContentDescription();
                String candidate = txt != null ? txt.toString() : (desc != null ? desc.toString() : null);
                if (candidate != null && isSensitiveEmailOrPhone(candidate)) {
                    android.graphics.Rect bounds = new android.graphics.Rect();
                    node.getBoundsInScreen(bounds);
                    if (bounds.width() > 20 && bounds.height() > 10) {
                        addOpaqueMaskPill(root, bounds, rootLoc[0], rootLoc[1]);
                        maskedCount++;
                    }
                }
                int childCount = node.getChildCount();
                for (int i = 0; i < childCount; i++) {
                    android.view.accessibility.AccessibilityNodeInfo child = node.getChild(i);
                    if (child != null) {
                        queue.add(child);
                    }
                }
            }
        } catch (Throwable ignored) {
            // Accessibility tree inspection is best-effort and must never crash host UI.
        }
    }

    static boolean isSensitiveEmailOrPhone(String text) {
        if (text == null || text.length() < 5 || text.length() > 80) {
            return false;
        }
        return EMAIL_PATTERN.matcher(text).find() || PHONE_PATTERN.matcher(text).find();
    }

    private static void addOpaqueMaskPill(android.view.ViewGroup root, android.graphics.Rect screenBounds, int rootX, int rootY) {
        android.widget.TextView pill = new android.widget.TextView(root.getContext());
        pill.setTag(TAG_PII_MASK_OVERLAY);
        pill.setText("••••••••••");
        pill.setTextColor(0xFFA1A1AA);
        pill.setTextSize(13f);
        pill.setGravity(android.view.Gravity.CENTER_VERTICAL | android.view.Gravity.START);
        pill.setPadding(16, 0, 16, 0);
        android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
        bg.setColor(0xFF18181B);
        bg.setCornerRadius(16f);
        pill.setBackground(bg);

        android.widget.FrameLayout.LayoutParams lp = new android.widget.FrameLayout.LayoutParams(
                screenBounds.width(),
                screenBounds.height()
        );
        lp.leftMargin = screenBounds.left - rootX;
        lp.topMargin = screenBounds.top - rootY;
        root.addView(pill, lp);
    }

    private static void maskTextViewsRecursive(android.view.ViewGroup group, int depth) {
        if (group == null || depth > 12) {
            return;
        }
        for (int i = 0; i < group.getChildCount(); i++) {
            android.view.View child = group.getChildAt(i);
            if (child instanceof android.widget.TextView && !(child instanceof android.widget.EditText)) {
                android.widget.TextView tv = (android.widget.TextView) child;
                CharSequence cur = tv.getText();
                CharSequence masked = maskDisplayTextIfSensitive(cur);
                if (masked != null && cur != null && !masked.toString().equals(cur.toString())) {
                    tv.setText(masked);
                }
            } else if (child instanceof android.view.ViewGroup) {
                maskTextViewsRecursive((android.view.ViewGroup) child, depth + 1);
            }
        }
    }

    /** Returns {@code true} when running on a foldable cover screen, compact display, or split-screen window. */
    public static boolean isCompactOrCoverViewport(Activity activity) {
        if (activity == null || activity.getResources() == null) {
            return false;
        }
        android.content.res.Configuration cfg = activity.getResources().getConfiguration();
        if (cfg == null) {
            return false;
        }
        boolean inMultiWindow = android.os.Build.VERSION.SDK_INT >= 24 && activity.isInMultiWindowMode();
        return isCompactMetrics(cfg.screenWidthDp, cfg.screenHeightDp, inMultiWindow);
    }

    static boolean isCompactMetrics(int widthDp, int heightDp, boolean inMultiWindow) {
        if (widthDp <= 0 || heightDp <= 0) {
            return false;
        }
        if (widthDp <= 340 || heightDp <= 480) {
            return true;
        }
        float aspect = (float) Math.max(widthDp, heightDp) / (float) Math.min(widthDp, heightDp);
        return inMultiWindow || aspect < 1.38f;
    }

    /** Compacts oversized vertical padding and scales density on compact/cover viewports so Compose UI stays unclipped. */
    public static void applyCompactCoverLayout(Activity activity) {
        if (activity == null || activity.getWindow() == null) {
            return;
        }
        android.util.DisplayMetrics dm = activity.getResources().getDisplayMetrics();
        if (dm != null && dm.density > 1.0f) {
            float targetDensity = Math.max(1.0f, dm.density * 0.82f);
            if (Math.abs(dm.density - targetDensity) > 0.05f) {
                dm.density = targetDensity;
                dm.scaledDensity = targetDensity;
            }
        }
        android.view.View decor = activity.getWindow().getDecorView();
        if (!(decor instanceof android.view.ViewGroup)) {
            return;
        }
        float density = dm != null ? dm.density : 2.0f;
        int minPadPx = Math.round(4f * density);
        int thresholdPx = Math.round(18f * density);
        decor.post(() -> compactPaddingRecursive((android.view.ViewGroup) decor, minPadPx, thresholdPx, 0));
    }

    private static void compactPaddingRecursive(android.view.ViewGroup group, int minPadPx, int thresholdPx, int depth) {
        if (group == null || depth > 10) {
            return;
        }
        int pt = group.getPaddingTop();
        int pb = group.getPaddingBottom();
        if (pt > thresholdPx || pb > thresholdPx) {
            int newPt = pt > thresholdPx ? Math.max(minPadPx, (int) (pt * 0.45f)) : pt;
            int newPb = pb > thresholdPx ? Math.max(minPadPx, (int) (pb * 0.45f)) : pb;
            group.setPadding(group.getPaddingLeft(), newPt, group.getPaddingRight(), newPb);
        }
        for (int i = 0; i < group.getChildCount(); i++) {
            android.view.View child = group.getChildAt(i);
            if (child instanceof android.view.ViewGroup) {
                compactPaddingRecursive((android.view.ViewGroup) child, minPadPx, thresholdPx, depth + 1);
            }
        }
    }

    private static void showToast(Context ctx, String msg) {
        postMain(() -> Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show());
    }

    private static void postMain(Runnable r) {
        if (mainHandler == null) {
            mainHandler = new Handler(Looper.getMainLooper());
        }
        mainHandler.post(r);
    }
}
