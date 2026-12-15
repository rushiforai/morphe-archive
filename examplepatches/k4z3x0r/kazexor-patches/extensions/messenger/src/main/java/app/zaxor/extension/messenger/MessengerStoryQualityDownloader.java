/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/messenger/src/main/java/app/zaxor/extension/messenger/MessengerStoryQualityDownloader.java
// Java / Android API 26+ / Clean-Room X0R Multi-Quality Story Downloader with Live File-Size Estimator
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
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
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
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Clean-room X0R Story Quality Downloader &amp; Live File-Size Estimator.
 *
 * <p>Attaches a compact floating {@code ↓ HD} quality download button on Messenger Story viewers
 * (when {@link MessengerPatchFeature#SAVE_ANY_STORY} is active). Tapping it probes all available
 * Story video/photo streams via HTTP {@code HEAD} / {@code Content-Range}, computes exact or
 * estimated file sizes for each quality tier (Original / High / Compact SD / Cover Photo), and
 * saves the chosen tier cleanly to {@code Download/Zaxor/Messenger/Stories/} via non-root
 * {@link MediaStore} (API 29+) or public Downloads fallback (API 26–28).
 */
@SuppressWarnings("unused")
public final class MessengerStoryQualityDownloader {
    private static final String BTN_TAG = "zaxor_story_quality_btn";
    private static final long MAX_DOWNLOAD_BYTES = 100L * 1024L * 1024L;
    private static final int PROBE_TIMEOUT_MS = 2_500;
    private static final int DOWNLOAD_TIMEOUT_MS = 15_000;

    public static final int MODE_ORIGINAL = 0;
    public static final int MODE_PHOTO_HIGH = 1;
    public static final int MODE_PHOTO_COMPACT = 2;

    private static volatile WeakReference<Object> activeStoryFragmentRef = new WeakReference<>(null);

    private static final ExecutorService IO_EXEC = Executors.newCachedThreadPool(r -> {
        Thread t = new Thread(r, "zaxor-story-dl");
        t.setDaemon(true);
        return t;
    });

    private MessengerStoryQualityDownloader() {}

    /** Represents a single selectable download tier in the Story Quality Picker. */
    public static final class QualityOption {
        public final String title;
        public final String subtitle;
        public final String url;
        public final boolean isVideo;
        public final int mode;
        public volatile long bytes;
        public volatile boolean estimated;

        public QualityOption(String title, String subtitle, String url, boolean isVideo, int mode, long bytes, boolean estimated) {
            this.title = title;
            this.subtitle = subtitle;
            this.url = url;
            this.isVideo = isVideo;
            this.mode = mode;
            this.bytes = bytes;
            this.estimated = estimated;
        }

        public String formatDisplayLine() {
            String sizeStr = bytes > 0L
                    ? (estimated ? "~" : "") + formatHumanSize(bytes)
                    : MessengerI18n.t("Đang tính dung lượng...", "Calculating size...");
            return title + "  ·  " + sizeStr + "\n" + subtitle;
        }
    }

    /** Formats a byte count cleanly into B / KB / MB (unit-tested). */
    public static String formatHumanSize(long bytes) {
        if (bytes <= 0L) return "0 B";
        if (bytes < 1024L) return bytes + " B";
        if (bytes < 1024L * 1024L) {
            return String.format(Locale.US, "%.0f KB", bytes / 1024.0);
        }
        return String.format(Locale.US, "%.2f MB", bytes / (1024.0 * 1024.0));
    }

    /** Estimates compressed photo bytes for High (90%) and Compact (720p/80%) tiers from original size. */
    public static long estimatePhotoTierBytes(long originalBytes, int mode) {
        if (originalBytes <= 0L) return 0L;
        if (mode == MODE_PHOTO_HIGH) {
            return Math.max(24_000L, (long) (originalBytes * 0.62));
        }
        if (mode == MODE_PHOTO_COMPACT) {
            return Math.max(12_000L, (long) (originalBytes * 0.28));
        }
        return originalBytes;
    }

    /** Builds the ordered list of selectable quality tiers from discovered video and photo URLs. */
    public static List<QualityOption> buildQualityOptions(List<String> videoUrls, List<String> photoUrls) {
        List<QualityOption> out = new ArrayList<>();
        if (videoUrls != null && !videoUrls.isEmpty()) {
            String bestVideo = videoUrls.get(0);
            out.add(new QualityOption(
                    MessengerI18n.t("🏆 Video Gốc HD (Siêu nét)", "🏆 Original HD Video"),
                    MessengerI18n.t("MP4 nguyên bản · Giữ trọn độ phân giải & khung hình gốc",
                            "Original MP4 stream · Full resolution & framerate"),
                    bestVideo, true, MODE_ORIGINAL, 0L, false));
            if (videoUrls.size() >= 2) {
                String altVideo = videoUrls.get(videoUrls.size() - 1);
                if (!altVideo.equals(bestVideo)) {
                    out.add(new QualityOption(
                            MessengerI18n.t("⚡ Video Tiết Kiệm (SD)", "⚡ Compact SD Video"),
                            MessengerI18n.t("MP4 dung lượng nhẹ · Phù hợp chia sẻ nhanh",
                                    "Lighter MP4 stream · Faster sharing"),
                            altVideo, true, MODE_ORIGINAL, 0L, false));
                }
            }
            if (photoUrls != null && !photoUrls.isEmpty()) {
                out.add(new QualityOption(
                        MessengerI18n.t("🖼️ Ảnh bìa Story (HD)", "🖼️ Story Cover Photo (HD)"),
                        MessengerI18n.t("JPG độ nét cao của khung hình bìa",
                                "High-resolution cover frame JPG"),
                        photoUrls.get(0), false, MODE_ORIGINAL, 0L, false));
            }
        } else if (photoUrls != null && !photoUrls.isEmpty()) {
            String bestPhoto = photoUrls.get(0);
            out.add(new QualityOption(
                    MessengerI18n.t("🏆 Ảnh Gốc Siêu Nét (100%)", "🏆 Original Lossless Photo (100%)"),
                    MessengerI18n.t("Giữ nguyên 100% độ phân giải & chi tiết gốc",
                            "Preserves 100% original resolution and pixels"),
                    bestPhoto, false, MODE_ORIGINAL, 0L, false));
            out.add(new QualityOption(
                    MessengerI18n.t("✨ Chất Lượng Cao (HD · 90%)", "✨ High Quality (HD · 90%)"),
                    MessengerI18n.t("Cân bằng sắc nét & nhẹ máy (JPEG 90%)",
                            "Sharp & balanced size (JPEG 90%)"),
                    bestPhoto, false, MODE_PHOTO_HIGH, 0L, true));
            out.add(new QualityOption(
                    MessengerI18n.t("⚡ Tiết Kiệm Dung Lượng (720p)", "⚡ Data Saver (720p Compact)"),
                    MessengerI18n.t("Thu gọn cạnh ngắn 720px · Siêu nhẹ",
                            "720p short-edge resize · Ultra lightweight"),
                    bestPhoto, false, MODE_PHOTO_COMPACT, 0L, true));
        }
        return out;
    }

    private static final String EYE_BTN_TAG = "zaxor_story_anon_eye_btn";

    /** Called from Story menu hook &amp; Story fragment onResume to remember active fragment &amp; attach Story pills. */
    public static void onStoryFragmentActive(final Object fragment) {
        if (fragment == null) return;
        activeStoryFragmentRef = new WeakReference<>(fragment);
        final boolean showDownload = MessengerSettings.isActive(MessengerPatchFeature.SAVE_ANY_STORY);
        final boolean showAnonEye = MessengerSettings.isApplied(MessengerPatchFeature.ANONYMOUS_STORIES);
        if (!showDownload && !showAnonEye) return;
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (showDownload) attachFloatingStoryDownloadButton(fragment);
            if (showAnonEye) attachFloatingStoryAnonymousEyeButton(fragment, showDownload);
        }, 350L);
    }

    /**
     * Issue #218: Clean-room 1-tap Story Anonymous Eye Toggle pill right on the Story viewer screen.
     * Slashed eye = Anonymous Story view ON (emerald glow); Open eye = Normal Story view OFF.
     */
    private static void attachFloatingStoryAnonymousEyeButton(final Object fragment, final boolean belowDownloadPill) {
        try {
            if (!MessengerSettings.isApplied(MessengerPatchFeature.ANONYMOUS_STORIES)) return;
            Method getView = fragment.getClass().getMethod("getView");
            Object vObj = getView.invoke(fragment);
            if (!(vObj instanceof ViewGroup)) return;
            ViewGroup root = (ViewGroup) vObj;
            if (root.findViewWithTag(EYE_BTN_TAG) != null) return;
            final Context ctx = root.getContext();
            if (ctx == null) return;

            final StoryEyeToggleView eyeBtn = new StoryEyeToggleView(ctx);
            eyeBtn.setTag(EYE_BTN_TAG);
            eyeBtn.setAnonymous(MessengerSettings.isActive(MessengerPatchFeature.ANONYMOUS_STORIES));

            int size = dp(ctx, 40);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(size, size);
            lp.gravity = Gravity.TOP | Gravity.END;
            lp.topMargin = dp(ctx, belowDownloadPill ? 154 : 108);
            lp.rightMargin = dp(ctx, 14);
            eyeBtn.setLayoutParams(lp);
            eyeBtn.setElevation(dp(ctx, 10));
            eyeBtn.setOnTouchListener((v, ev) -> {
                if (ev.getAction() == MotionEvent.ACTION_DOWN) {
                    v.animate().scaleX(0.90f).scaleY(0.90f).setDuration(85).start();
                } else if (ev.getAction() == MotionEvent.ACTION_UP || ev.getAction() == MotionEvent.ACTION_CANCEL) {
                    v.animate().scaleX(1f).scaleY(1f).setDuration(120).start();
                }
                return false;
            });
            eyeBtn.setOnClickListener(v -> {
                boolean next = !MessengerSettings.isActive(MessengerPatchFeature.ANONYMOUS_STORIES);
                MessengerSettings.setFeatureEnabled(MessengerPatchFeature.ANONYMOUS_STORIES, next);
                eyeBtn.setAnonymous(next);
                Toast.makeText(
                        ctx,
                        next
                                ? MessengerI18n.t("Đang xem Story ẩn danh (Không gửi đã xem)", "Anonymous Story view ON")
                                : MessengerI18n.t("Đã tắt xem Story ẩn danh (Chế độ thường)", "Anonymous Story view OFF"),
                        Toast.LENGTH_SHORT
                ).show();
            });

            if (root instanceof FrameLayout) {
                root.addView(eyeBtn);
            } else {
                ViewGroup host = findFrameContainer(root);
                if (host != null && host.findViewWithTag(EYE_BTN_TAG) == null) {
                    host.addView(eyeBtn);
                }
            }
        } catch (Throwable t) {
            MessengerLogger.w("attachFloatingStoryAnonymousEyeButton skipped: " + t.getMessage());
        }
    }

    private static final class StoryEyeToggleView extends View {
        private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path eyePath = new Path();
        private boolean anonymous;

        StoryEyeToggleView(Context ctx) {
            super(ctx);
            strokePaint.setStyle(Paint.Style.STROKE);
            strokePaint.setStrokeCap(Paint.Cap.ROUND);
            strokePaint.setStrokeJoin(Paint.Join.ROUND);
            fillPaint.setStyle(Paint.Style.FILL);
        }

        void setAnonymous(boolean anon) {
            this.anonymous = anon;
            GradientDrawable bg = new GradientDrawable(
                    GradientDrawable.Orientation.TL_BR,
                    anon ? new int[]{0x99064E3B, 0xB30F766E} : new int[]{0x7A0B1324, 0x8A1E293B});
            bg.setCornerRadius(dp(getContext(), 20));
            bg.setStroke(dp(getContext(), 1), anon ? 0xCC6EE7B7 : 0x99CBD5E1);
            setBackground(bg);
            setContentDescription(anon
                    ? MessengerI18n.t("Đang xem Story ẩn danh — chạm để tắt", "Anonymous Story view ON — tap to disable")
                    : MessengerI18n.t("Xem Story thường — chạm để bật ẩn danh", "Normal Story view — tap for anonymous"));
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth();
            float h = getHeight();
            float cx = w * 0.5f;
            float cy = h * 0.5f;
            float rx = w * 0.27f;
            float ry = h * 0.19f;

            strokePaint.setColor(anonymous ? 0xFFA7F3D0 : Color.WHITE);
            strokePaint.setStrokeWidth(Math.max(2f, w * 0.055f));
            fillPaint.setColor(anonymous ? 0xFFA7F3D0 : Color.WHITE);

            eyePath.reset();
            eyePath.moveTo(cx - rx, cy);
            eyePath.quadTo(cx, cy - ry * 1.45f, cx + rx, cy);
            eyePath.quadTo(cx, cy + ry * 1.45f, cx - rx, cy);
            canvas.drawPath(eyePath, strokePaint);
            canvas.drawCircle(cx, cy, w * 0.085f, fillPaint);

            if (anonymous) {
                // Diagonal slash across eye = Anonymous Story view active
                strokePaint.setColor(0xFF34D399);
                strokePaint.setStrokeWidth(Math.max(2.4f, w * 0.068f));
                canvas.drawLine(cx - rx * 0.92f, cy - rx * 0.92f, cx + rx * 0.92f, cy + rx * 0.92f, strokePaint);
            }
        }
    }

    private static void attachFloatingStoryDownloadButton(final Object fragment) {
        try {
            if (!MessengerSettings.isActive(MessengerPatchFeature.SAVE_ANY_STORY)) return;
            Method getView = fragment.getClass().getMethod("getView");
            Object vObj = getView.invoke(fragment);
            if (!(vObj instanceof ViewGroup)) return;
            ViewGroup root = (ViewGroup) vObj;
            if (root.findViewWithTag(BTN_TAG) != null) return;
            final Context ctx = root.getContext();
            if (ctx == null) return;

            TextView btn = new TextView(ctx);
            btn.setTag(BTN_TAG);
            btn.setText(MessengerI18n.t("↓ Tải HD", "↓ Save HD"));
            btn.setTextColor(Color.WHITE);
            btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            btn.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            btn.setGravity(Gravity.CENTER);
            int padH = dp(ctx, 13);
            int padV = dp(ctx, 7);
            btn.setPadding(padH, padV, padH, padV);

            GradientDrawable bg = new GradientDrawable(
                    GradientDrawable.Orientation.TL_BR,
                    new int[]{0x7A0B1324, 0x8A172554});
            bg.setCornerRadius(dp(ctx, 20));
            bg.setStroke(dp(ctx, 1), 0xB3BAE6FD);
            btn.setBackground(bg);
            btn.setContentDescription(MessengerI18n.t(
                    "Tải Story chọn chất lượng (X0R)", "Download Story with quality picker (X0R)"));

            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.gravity = Gravity.TOP | Gravity.END;
            lp.topMargin = dp(ctx, 108);
            lp.rightMargin = dp(ctx, 14);
            btn.setLayoutParams(lp);
            btn.setElevation(dp(ctx, 10));
            btn.setOnTouchListener((v, ev) -> {
                if (ev.getAction() == MotionEvent.ACTION_DOWN) {
                    v.animate().scaleX(0.93f).scaleY(0.93f).setDuration(90).start();
                } else if (ev.getAction() == MotionEvent.ACTION_UP || ev.getAction() == MotionEvent.ACTION_CANCEL) {
                    v.animate().scaleX(1f).scaleY(1f).setDuration(120).start();
                }
                return false;
            });
            btn.setOnClickListener(v -> showQualityPickerForStory(fragment, root));

            if (root instanceof FrameLayout) {
                root.addView(btn);
            } else {
                // Find nearest FrameLayout ancestor or wrap cleanly
                ViewGroup host = findFrameContainer(root);
                if (host != null && host.findViewWithTag(BTN_TAG) == null) {
                    host.addView(btn);
                }
            }
        } catch (Throwable t) {
            MessengerLogger.w("attachFloatingStoryDownloadButton skipped: " + t.getMessage());
        }
    }

    private static ViewGroup findFrameContainer(ViewGroup root) {
        if (root instanceof FrameLayout) return root;
        for (int i = 0; i < root.getChildCount(); i++) {
            View c = root.getChildAt(i);
            if (c instanceof FrameLayout) return (FrameLayout) c;
        }
        return null;
    }

    /** Opens the Aurora Obsidian Glass Bottom Sheet for any single photo/video URL (e.g., MediaView or Avatar HD). */
    public static void showLiquidGlassPickerForUrl(
            final Activity act, final String url, final boolean isVideo, final String customTitle) {
        if (act == null || act.isFinishing() || act.isDestroyed() || url == null || url.trim().isEmpty()) return;
        final List<String> vList = isVideo ? Collections.singletonList(url) : Collections.emptyList();
        final List<String> pList = isVideo ? Collections.emptyList() : Collections.singletonList(url);
        final List<QualityOption> options = buildQualityOptions(vList, pList);
        if (options.isEmpty()) return;
        final List<TextView> sizePills = new ArrayList<>();
        final TextView[] statusHolder = new TextView[1];
        final Dialog sheet = buildAuroraBottomSheet(act, options, sizePills, statusHolder,
                chosen -> downloadAndSaveOption(act, chosen));
        sheet.show();
        final Handler main = new Handler(Looper.getMainLooper());
        IO_EXEC.execute(() -> {
            long firstPhotoBytes = 0L;
            for (int i = 0; i < options.size(); i++) {
                final QualityOption opt = options.get(i);
                long probed;
                if (!opt.isVideo && opt.mode != MODE_ORIGINAL && firstPhotoBytes > 0L) {
                    probed = estimatePhotoTierBytes(firstPhotoBytes, opt.mode);
                } else {
                    probed = probeUrlSizeBytes(opt.url);
                    if (!opt.isVideo && opt.mode == MODE_ORIGINAL && probed > 0L) {
                        firstPhotoBytes = probed;
                    }
                }
                opt.bytes = probed;
                final int idx = i;
                main.post(() -> {
                    if (idx < sizePills.size()) sizePills.get(idx).setText(formatPillSize(opt));
                });
            }
            main.post(() -> {
                if (statusHolder[0] != null) {
                    statusHolder[0].setText(customTitle != null && !customTitle.isEmpty()
                            ? customTitle
                            : MessengerI18n.t(
                                    "Lưu vào Download/Zaxor/Messenger/Stories · Chạm để tải ngay",
                                    "Saves to Download/Zaxor/Messenger/Stories · Tap a tier"));
                }
            });
        });
    }

    /** Opens the Aurora Obsidian Glass Bottom Sheet quality picker with live file-size probing. */
    public static void showQualityPickerForStory(final Object fragment, final View rootView) {
        final Activity act = resolveActivity(fragment, rootView);
        if (act == null || act.isFinishing() || act.isDestroyed()) return;

        final List<String> videoUrls = new ArrayList<>();
        final List<String> photoUrls = new ArrayList<>();
        extractMediaUrls(fragment, videoUrls, photoUrls);

        final List<QualityOption> options = buildQualityOptions(videoUrls, photoUrls);
        if (options.isEmpty()) {
            Bitmap snap = captureStoryViewBitmap(rootView);
            if (snap != null) {
                showSnapshotQualityPicker(act, snap);
                return;
            }
            Toast.makeText(act, MessengerI18n.t(
                    "Không tìm thấy luồng ảnh/video trong Story này.",
                    "No downloadable media stream found in this Story."), Toast.LENGTH_SHORT).show();
            return;
        }

        final List<TextView> sizePills = new ArrayList<>();
        final TextView[] statusHolder = new TextView[1];
        final Dialog sheet = buildAuroraBottomSheet(act, options, sizePills, statusHolder,
                chosen -> downloadAndSaveOption(act, chosen));
        sheet.show();

        // Probe exact byte sizes in parallel & live-update every size pill
        final Handler main = new Handler(Looper.getMainLooper());
        IO_EXEC.execute(() -> {
            long firstPhotoBytes = 0L;
            for (int i = 0; i < options.size(); i++) {
                final QualityOption opt = options.get(i);
                long probed;
                if (!opt.isVideo && opt.mode != MODE_ORIGINAL && firstPhotoBytes > 0L) {
                    probed = estimatePhotoTierBytes(firstPhotoBytes, opt.mode);
                } else {
                    probed = probeUrlSizeBytes(opt.url);
                    if (!opt.isVideo && opt.mode == MODE_ORIGINAL && probed > 0L) {
                        firstPhotoBytes = probed;
                    }
                }
                opt.bytes = probed;
                final int idx = i;
                main.post(() -> {
                    if (idx < sizePills.size()) {
                        sizePills.get(idx).setText(formatPillSize(opt));
                    }
                });
            }
            main.post(() -> {
                if (statusHolder[0] != null) {
                    statusHolder[0].setText(MessengerI18n.t(
                            "Lưu vào Download/Zaxor/Messenger/Stories · Chạm để tải ngay",
                            "Saves to Download/Zaxor/Messenger/Stories · Tap a tier"));
                }
            });
        });
    }

    private interface OnQualityChosen {
        void onChosen(QualityOption option);
    }

    private static String formatPillSize(QualityOption opt) {
        if (opt.bytes <= 0L) return "···";
        return (opt.estimated ? "~" : "") + formatHumanSize(opt.bytes);
    }

    private static Dialog buildAuroraBottomSheet(
            final Activity act,
            final List<QualityOption> options,
            final List<TextView> sizePillsOut,
            final TextView[] statusHolderOut,
            final OnQualityChosen onChosen) {
        final Dialog dialog = new Dialog(act);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCanceledOnTouchOutside(true);

        LinearLayout sheet = new LinearLayout(act);
        sheet.setOrientation(LinearLayout.VERTICAL);
        final boolean hasRealBlur = Build.VERSION.SDK_INT >= 31;
        // Translucent frosted liquid-glass surface on API 31+ (backed by real-time Window blur),
        // rich obsidian glass fallback on API 26-30.
        GradientDrawable sheetBg = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                hasRealBlur
                        ? new int[]{0x7A0D1629, 0x94070C18}
                        : new int[]{0xEC0C1324, 0xF5060A14});
        float rTop = dp(act, 28);
        sheetBg.setCornerRadii(new float[]{rTop, rTop, rTop, rTop, 0f, 0f, 0f, 0f});
        sheetBg.setStroke(dp(act, 1), 0x59BAE6FD);
        sheet.setBackground(sheetBg);
        sheet.setClipToOutline(true);
        sheet.setPadding(dp(act, 18), dp(act, 12), dp(act, 18), dp(act, 22));

        // 1. Translucent specular drag handle pill
        View handle = new View(act);
        GradientDrawable handleBg = new GradientDrawable();
        handleBg.setColor(0x88E2E8F0);
        handleBg.setCornerRadius(dp(act, 3));
        handle.setBackground(handleBg);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(dp(act, 44), dp(act, 4));
        hlp.gravity = Gravity.CENTER_HORIZONTAL;
        hlp.bottomMargin = dp(act, 16);
        sheet.addView(handle, hlp);

        // 2. Header row: Title + X0R STUDIO gradient badge
        LinearLayout headerRow = new LinearLayout(act);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams headLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        headLp.bottomMargin = dp(act, 4);

        TextView titleTv = new TextView(act);
        titleTv.setText(MessengerI18n.t("Tải xuống Story", "Download Story"));
        titleTv.setTextColor(0xFFF8FAFC);
        titleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19f);
        titleTv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        headerRow.addView(titleTv, tlp);

        TextView brandPill = new TextView(act);
        brandPill.setText("X0R STUDIO");
        brandPill.setTextColor(Color.WHITE);
        brandPill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        brandPill.setTypeface(Typeface.DEFAULT_BOLD);
        brandPill.setPadding(dp(act, 9), dp(act, 4), dp(act, 9), dp(act, 4));
        GradientDrawable brandBg = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{0xFF0284C7, 0xFF6366F1});
        brandBg.setCornerRadius(dp(act, 12));
        brandPill.setBackground(brandBg);
        headerRow.addView(brandPill);
        sheet.addView(headerRow, headLp);

        // Subtitle / live status
        TextView statusTv = new TextView(act);
        statusTv.setText(MessengerI18n.t(
                "Đang đo dung lượng thực tế cho từng mức chất lượng...",
                "Probing real file sizes for each quality tier..."));
        statusTv.setTextColor(0xFF94A3B8);
        statusTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.bottomMargin = dp(act, 14);
        sheet.addView(statusTv, slp);
        if (statusHolderOut != null && statusHolderOut.length > 0) {
            statusHolderOut[0] = statusTv;
        }

        // 3. Quality Option Cards
        for (int i = 0; i < options.size(); i++) {
            final QualityOption opt = options.get(i);
            final boolean isPrimary = (i == 0);

            LinearLayout card = new LinearLayout(act);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setGravity(Gravity.CENTER_VERTICAL);
            card.setPadding(dp(act, 14), dp(act, 13), dp(act, 14), dp(act, 13));

            GradientDrawable cardBg = new GradientDrawable(
                    GradientDrawable.Orientation.TL_BR,
                    hasRealBlur
                            ? (isPrimary ? new int[]{0x6616305C, 0x520F2242} : new int[]{0x4D1E293B, 0x400F172A})
                            : (isPrimary ? new int[]{0xFF13223D, 0xFF0F1B33} : new int[]{0xFF111827, 0xFF0D1322}));
            cardBg.setCornerRadius(dp(act, 18));
            cardBg.setStroke(dp(act, 1), isPrimary ? 0x997DD3FC : 0x40E2E8F0);
            card.setBackground(cardBg);

            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.bottomMargin = dp(act, 10);
            card.setLayoutParams(clp);

            // Left column: badge + title + subtitle
            LinearLayout leftCol = new LinearLayout(act);
            leftCol.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams lclp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lclp.rightMargin = dp(act, 10);

            LinearLayout topLine = new LinearLayout(act);
            topLine.setOrientation(LinearLayout.HORIZONTAL);
            topLine.setGravity(Gravity.CENTER_VERTICAL);

            TextView badge = new TextView(act);
            String badgeTxt = isPrimary
                    ? (opt.isVideo ? "MP4 · GỐC" : "GỐC 100%")
                    : (opt.isVideo ? "MP4 · SD" : (opt.mode == MODE_PHOTO_HIGH ? "HD · 90%" : "JPG · NHẸ"));
            badge.setText(badgeTxt);
            badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f);
            badge.setTypeface(Typeface.DEFAULT_BOLD);
            badge.setTextColor(isPrimary ? Color.WHITE : (opt.isVideo ? 0xFF38BDF8 : 0xFFFBBF24));
            badge.setPadding(dp(act, 7), dp(act, 2), dp(act, 7), dp(act, 2));
            GradientDrawable badgeBg = new GradientDrawable();
            badgeBg.setColor(isPrimary ? 0xFF0284C7 : 0xFF1E293B);
            badgeBg.setCornerRadius(dp(act, 8));
            badge.setBackground(badgeBg);
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            blp.rightMargin = dp(act, 8);
            topLine.addView(badge, blp);

            TextView optTitle = new TextView(act);
            optTitle.setText(opt.title.replace("🏆 ", "").replace("✨ ", "").replace("⚡ ", "").replace("🖼️ ", ""));
            optTitle.setTextColor(0xFFF1F5F9);
            optTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
            optTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            topLine.addView(optTitle);

            leftCol.addView(topLine);

            TextView optSub = new TextView(act);
            optSub.setText(opt.subtitle);
            optSub.setTextColor(0xFF94A3B8);
            optSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            subLp.topMargin = dp(act, 4);
            leftCol.addView(optSub, subLp);

            card.addView(leftCol, lclp);

            // Right column: glowing file-size pill
            TextView sizePill = new TextView(act);
            sizePill.setText(formatPillSize(opt));
            sizePill.setTextColor(isPrimary ? 0xFF38BDF8 : 0xFFE2E8F0);
            sizePill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            sizePill.setTypeface(Typeface.DEFAULT_BOLD);
            sizePill.setGravity(Gravity.CENTER);
            sizePill.setMinWidth(dp(act, 68));
            sizePill.setPadding(dp(act, 10), dp(act, 7), dp(act, 10), dp(act, 7));
            GradientDrawable sizeBg = new GradientDrawable();
            sizeBg.setColor(hasRealBlur ? 0x73060C1A : 0xFF090F1E);
            sizeBg.setCornerRadius(dp(act, 12));
            sizeBg.setStroke(dp(act, 1), isPrimary ? 0x8038BDF8 : 0x4494A3B8);
            sizePill.setBackground(sizeBg);
            card.addView(sizePill);
            sizePillsOut.add(sizePill);

            card.setOnTouchListener((v, ev) -> {
                if (ev.getAction() == MotionEvent.ACTION_DOWN) {
                    v.animate().scaleX(0.97f).scaleY(0.97f).alpha(0.85f).setDuration(80).start();
                } else if (ev.getAction() == MotionEvent.ACTION_UP || ev.getAction() == MotionEvent.ACTION_CANCEL) {
                    v.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(110).start();
                }
                return false;
            });
            card.setOnClickListener(v -> {
                dialog.dismiss();
                onChosen.onChosen(opt);
            });
            sheet.addView(card);
        }

        // 4. Clean Close pill button
        TextView closeBtn = new TextView(act);
        closeBtn.setText(MessengerI18n.t("Đóng", "Close"));
        closeBtn.setTextColor(0xFFCBD5E1);
        closeBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        closeBtn.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        closeBtn.setGravity(Gravity.CENTER);
        closeBtn.setPadding(dp(act, 16), dp(act, 12), dp(act, 16), dp(act, 12));
        GradientDrawable closeBg = new GradientDrawable();
        closeBg.setColor(hasRealBlur ? 0x661E293B : 0xFF1E293B);
        closeBg.setCornerRadius(dp(act, 16));
        closeBg.setStroke(dp(act, 1), 0x38FFFFFF);
        closeBtn.setBackground(closeBg);
        LinearLayout.LayoutParams closeLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        closeLp.topMargin = dp(act, 6);
        closeBtn.setOnClickListener(v -> dialog.dismiss());
        sheet.addView(closeBtn, closeLp);

        dialog.setContentView(sheet);
        Window w = dialog.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.setGravity(Gravity.BOTTOM);
            w.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
            w.setDimAmount(hasRealBlur ? 0.32f : 0.58f);
            if (Build.VERSION.SDK_INT >= 31) {
                Api31GlassWindow.applyLiquidGlassBlur(w);
            }
        }
        // Subtle slide-up entrance animation
        sheet.setTranslationY(dp(act, 90));
        sheet.setAlpha(0f);
        sheet.animate().translationY(0f).alpha(1f).setDuration(220).start();
        return dialog;
    }

    @TargetApi(31)
    private static final class Api31GlassWindow {
        static void applyLiquidGlassBlur(Window w) {
            try {
                w.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
                WindowManager.LayoutParams lp = w.getAttributes();
                lp.setBlurBehindRadius(28);
                w.setAttributes(lp);
                w.setBackgroundBlurRadius(64);
            } catch (Throwable ignored) {}
        }
    }

    private static void showSnapshotQualityPicker(final Activity act, final Bitmap snap) {
        ByteArrayOutputStream origOut = new ByteArrayOutputStream();
        snap.compress(Bitmap.CompressFormat.JPEG, 98, origOut);
        final byte[] origBytes = origOut.toByteArray();
        final List<QualityOption> opts = new ArrayList<>();
        opts.add(new QualityOption(
                MessengerI18n.t("🏆 Ảnh Gốc Siêu Nét (100%)", "🏆 Original Lossless Photo (100%)"),
                snap.getWidth() + "×" + snap.getHeight() + " px · JPEG 98%",
                "", false, MODE_ORIGINAL, origBytes.length, false));
        opts.add(new QualityOption(
                MessengerI18n.t("✨ Chất Lượng Cao (HD · 90%)", "✨ High Quality (HD · 90%)"),
                snap.getWidth() + "×" + snap.getHeight() + " px · JPEG 90%",
                "", false, MODE_PHOTO_HIGH, estimatePhotoTierBytes(origBytes.length, MODE_PHOTO_HIGH), true));
        opts.add(new QualityOption(
                MessengerI18n.t("⚡ Tiết Kiệm (720p · 80%)", "⚡ Compact (720p · 80%)"),
                MessengerI18n.t("Thu gọn cạnh ngắn 720px", "720p short-edge resize"),
                "", false, MODE_PHOTO_COMPACT, estimatePhotoTierBytes(origBytes.length, MODE_PHOTO_COMPACT), true));

        TextView[] statusHolder = new TextView[1];
        Dialog sheet = buildAuroraBottomSheet(act, opts, new ArrayList<>(), statusHolder, chosen ->
                IO_EXEC.execute(() -> {
                    byte[] payload = transformPhotoBytes(origBytes, chosen.mode);
                    saveBytesToStoriesFolder(act, payload, false, chosen.title);
                }));
        if (statusHolder[0] != null) {
            statusHolder[0].setText(MessengerI18n.t(
                    "Lưu vào Download/Zaxor/Messenger/Stories · Chạm để tải ngay",
                    "Saves to Download/Zaxor/Messenger/Stories · Tap a tier"));
        }
        sheet.show();
    }

    private static void downloadAndSaveOption(final Context ctx, final QualityOption opt) {
        final Context appCtx = ctx.getApplicationContext();
        Toast.makeText(appCtx, MessengerI18n.t(
                "⏳ Đang tải " + opt.title + "...",
                "⏳ Downloading " + opt.title + "..."), Toast.LENGTH_SHORT).show();
        IO_EXEC.execute(() -> {
            try {
                byte[] raw = fetchUrlBytes(opt.url);
                if (raw == null || raw.length == 0) {
                    toastMain(appCtx, MessengerI18n.t(
                            "❌ Không tải được Story (kiểm tra mạng).",
                            "❌ Failed to download Story media."));
                    return;
                }
                byte[] payload = (!opt.isVideo && opt.mode != MODE_ORIGINAL)
                        ? transformPhotoBytes(raw, opt.mode)
                        : raw;
                saveBytesToStoriesFolder(appCtx, payload, opt.isVideo, opt.title);
            } catch (Throwable t) {
                MessengerLogger.w("Story download failed: " + t.getMessage());
                toastMain(appCtx, MessengerI18n.t(
                        "❌ Lỗi tải Story: " + t.getMessage(),
                        "❌ Story download error: " + t.getMessage()));
            }
        });
    }

    private static byte[] transformPhotoBytes(byte[] raw, int mode) {
        if (raw == null || raw.length == 0 || mode == MODE_ORIGINAL) return raw;
        Bitmap bmp = null;
        Bitmap scaled = null;
        try {
            bmp = BitmapFactory.decodeByteArray(raw, 0, raw.length);
            if (bmp == null) return raw;
            Bitmap target = bmp;
            int quality = 90;
            if (mode == MODE_PHOTO_COMPACT) {
                quality = 80;
                int shortEdge = Math.min(bmp.getWidth(), bmp.getHeight());
                if (shortEdge > 720) {
                    float ratio = 720f / (float) shortEdge;
                    int nw = Math.max(1, Math.round(bmp.getWidth() * ratio));
                    int nh = Math.max(1, Math.round(bmp.getHeight() * ratio));
                    scaled = Bitmap.createScaledBitmap(bmp, nw, nh, true);
                    target = scaled;
                }
            }
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            if (target.compress(Bitmap.CompressFormat.JPEG, quality, baos)) {
                byte[] out = baos.toByteArray();
                if (out.length > 0) return out;
            }
            return raw;
        } catch (Throwable ignored) {
            return raw;
        } finally {
            if (scaled != null && scaled != bmp) {
                try { scaled.recycle(); } catch (Throwable ignored) {}
            }
            if (bmp != null) {
                try { bmp.recycle(); } catch (Throwable ignored) {}
            }
        }
    }

    private static void saveBytesToStoriesFolder(Context ctx, byte[] data, boolean isVideo, String tierTitle) {
        if (ctx == null || data == null || data.length == 0) return;
        String ts = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
        String ext = isVideo ? ".mp4" : ".jpg";
        String mime = isVideo ? "video/mp4" : "image/jpeg";
        String name = "X0R_Story_" + ts + ext;
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                ContentResolver cr = ctx.getContentResolver();
                ContentValues cv = new ContentValues();
                cv.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
                cv.put(MediaStore.MediaColumns.MIME_TYPE, mime);
                cv.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/Zaxor/Messenger/Stories");
                cv.put(MediaStore.MediaColumns.IS_PENDING, 1);
                Uri uri = cr.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
                if (uri != null) {
                    try (OutputStream os = cr.openOutputStream(uri)) {
                        if (os != null) {
                            os.write(data);
                            os.flush();
                        }
                    }
                    cv.clear();
                    cv.put(MediaStore.MediaColumns.IS_PENDING, 0);
                    cr.update(uri, cv, null, null);
                    toastMain(ctx, MessengerI18n.t(
                            "✅ Đã lưu Story (" + formatHumanSize(data.length) + ") vào Download/Zaxor/Messenger/Stories",
                            "✅ Saved Story (" + formatHumanSize(data.length) + ") to Download/Zaxor/Messenger/Stories"));
                    return;
                }
            }
            // API 26-28 fallback
            File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                    "Zaxor/Messenger/Stories");
            //noinspection ResultOfMethodCallIgnored
            dir.mkdirs();
            File out = new File(dir, name);
            try (FileOutputStream fos = new FileOutputStream(out)) {
                fos.write(data);
                fos.flush();
            }
            toastMain(ctx, MessengerI18n.t(
                    "✅ Đã lưu Story (" + formatHumanSize(data.length) + ")",
                    "✅ Saved Story (" + formatHumanSize(data.length) + ")"));
        } catch (Throwable t) {
            MessengerLogger.w("saveBytesToStoriesFolder failed: " + t.getMessage());
            toastMain(ctx, MessengerI18n.t("❌ Không thể lưu file Story.", "❌ Could not save Story file."));
        }
    }

    private static long probeUrlSizeBytes(String urlStr) {
        if (urlStr == null || urlStr.isEmpty()) return 0L;
        if (urlStr.startsWith("file://") || urlStr.startsWith("/")) {
            String p = urlStr.startsWith("file://") ? Uri.parse(urlStr).getPath() : urlStr;
            if (p != null) {
                File f = new File(p);
                if (f.isFile()) return f.length();
            }
            return 0L;
        }
        if (!urlStr.startsWith("http://") && !urlStr.startsWith("https://")) return 0L;
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(urlStr).openConnection();
            conn.setRequestMethod("HEAD");
            conn.setConnectTimeout(PROBE_TIMEOUT_MS);
            conn.setReadTimeout(PROBE_TIMEOUT_MS);
            conn.setInstanceFollowRedirects(true);
            conn.connect();
            long len = conn.getContentLengthLong();
            if (len > 0L) return len;
        } catch (Throwable ignored) {
        } finally {
            if (conn != null) conn.disconnect();
        }
        // Fallback: Range 0-0 -> parse Content-Range: bytes 0-0/123456
        HttpURLConnection rConn = null;
        try {
            rConn = (HttpURLConnection) new URL(urlStr).openConnection();
            rConn.setRequestMethod("GET");
            rConn.setRequestProperty("Range", "bytes=0-0");
            rConn.setConnectTimeout(PROBE_TIMEOUT_MS);
            rConn.setReadTimeout(PROBE_TIMEOUT_MS);
            rConn.connect();
            String cr = rConn.getHeaderField("Content-Range");
            if (cr != null && cr.contains("/")) {
                String total = cr.substring(cr.lastIndexOf('/') + 1).trim();
                return Long.parseLong(total);
            }
        } catch (Throwable ignored) {
        } finally {
            if (rConn != null) rConn.disconnect();
        }
        return 0L;
    }

    private static byte[] fetchUrlBytes(String urlStr) throws Exception {
        if (urlStr == null || urlStr.isEmpty()) return null;
        if (urlStr.startsWith("file://") || urlStr.startsWith("/")) {
            String p = urlStr.startsWith("file://") ? Uri.parse(urlStr).getPath() : urlStr;
            if (p == null) return null;
            File f = new File(p);
            if (!f.isFile() || f.length() > MAX_DOWNLOAD_BYTES) return null;
            try (FileInputStream fis = new FileInputStream(f);
                 ByteArrayOutputStream baos = new ByteArrayOutputStream((int) f.length())) {
                byte[] buf = new byte[16384];
                int n;
                while ((n = fis.read(buf)) != -1) baos.write(buf, 0, n);
                return baos.toByteArray();
            }
        }
        HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
        conn.setConnectTimeout(DOWNLOAD_TIMEOUT_MS);
        conn.setReadTimeout(DOWNLOAD_TIMEOUT_MS);
        conn.setInstanceFollowRedirects(true);
        try (InputStream is = conn.getInputStream();
             ByteArrayOutputStream baos = new ByteArrayOutputStream(65536)) {
            byte[] buf = new byte[16384];
            long total = 0L;
            int n;
            while ((n = is.read(buf)) != -1) {
                total += n;
                if (total > MAX_DOWNLOAD_BYTES) throw new IllegalStateException("File exceeds 100 MB safety cap");
                baos.write(buf, 0, n);
            }
            return baos.toByteArray();
        } finally {
            conn.disconnect();
        }
    }

    private static void extractMediaUrls(Object fragment, List<String> videoOut, List<String> photoOut) {
        if (fragment == null) return;
        Set<String> videos = new LinkedHashSet<>();
        Set<String> photos = new LinkedHashSet<>();
        IdentityHashMap<Object, Boolean> visited = new IdentityHashMap<>();
        // Prioritize MontageCard fields on the Story fragment
        try {
            for (Class<?> c = fragment.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    String tn = f.getType().getName();
                    if (tn.contains("MontageCard") || tn.contains("Message") || tn.contains("MediaResource")) {
                        f.setAccessible(true);
                        Object val = f.get(fragment);
                        if (val != null) scanObjectForUrls(val, 0, visited, videos, photos);
                    }
                }
            }
        } catch (Throwable ignored) {}
        videoOut.addAll(videos);
        photoOut.addAll(photos);
    }

    private static void scanObjectForUrls(
            Object obj, int depth, IdentityHashMap<Object, Boolean> visited,
            Set<String> videos, Set<String> photos) {
        if (obj == null || depth > 4 || visited.size() > 250) return;
        if (obj instanceof CharSequence) {
            classifyUrl(obj.toString(), videos, photos);
            return;
        }
        if (obj instanceof Uri) {
            classifyUrl(obj.toString(), videos, photos);
            return;
        }
        Class<?> cls = obj.getClass();
        if (cls.isPrimitive() || obj instanceof Number || obj instanceof Boolean) return;
        if (visited.put(obj, Boolean.TRUE) != null) return;
        if (obj instanceof Collection) {
            int count = 0;
            for (Object item : (Collection<?>) obj) {
                if (++count > 20) break;
                scanObjectForUrls(item, depth + 1, visited, videos, photos);
            }
            return;
        }
        if (obj instanceof Map) {
            int count = 0;
            for (Object val : ((Map<?, ?>) obj).values()) {
                if (++count > 20) break;
                scanObjectForUrls(val, depth + 1, visited, videos, photos);
            }
            return;
        }
        String name = cls.getName();
        if (name.startsWith("android.") || name.startsWith("java.") || name.startsWith("javax.")) return;
        try {
            for (Field f : cls.getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
                f.setAccessible(true);
                Object v = f.get(obj);
                if (v != null) scanObjectForUrls(v, depth + 1, visited, videos, photos);
            }
        } catch (Throwable ignored) {}
    }

    static void classifyUrl(String raw, Set<String> videos, Set<String> photos) {
        if (raw == null) return;
        String s = raw.trim();
        if (s.length() < 12) return;
        if (!s.startsWith("https://") && !s.startsWith("http://") && !s.startsWith("file://")) return;
        String low = s.toLowerCase(Locale.ROOT);
        if (low.contains(".mp4") || low.contains("video") && low.contains("fbcdn")) {
            videos.add(s);
        } else if (low.contains(".jpg") || low.contains(".jpeg") || low.contains(".png") || low.contains(".webp")
                || (low.contains("scontent") && !low.contains("profile") && !low.contains("p50x50") && !low.contains("p100x100"))) {
            photos.add(s);
        }
    }

    private static Bitmap captureStoryViewBitmap(View root) {
        if (root == null || root.getWidth() < 64 || root.getHeight() < 64) return null;
        try {
            int w = Math.min(root.getWidth(), 1440);
            int h = Math.min(root.getHeight(), 2560);
            Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(b);
            c.scale((float) w / root.getWidth(), (float) h / root.getHeight());
            root.draw(c);
            return b;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Activity resolveActivity(Object fragment, View root) {
        try {
            if (fragment != null) {
                Method m = fragment.getClass().getMethod("getActivity");
                Object a = m.invoke(fragment);
                if (a instanceof Activity) return (Activity) a;
            }
        } catch (Throwable ignored) {}
        if (root != null && root.getContext() instanceof Activity) {
            return (Activity) root.getContext();
        }
        return MessengerRuntime.getCurrentActivity();
    }

    private static void toastMain(Context ctx, String msg) {
        new Handler(Looper.getMainLooper()).post(() -> {
            try {
                Toast.makeText(ctx.getApplicationContext(), msg, Toast.LENGTH_LONG).show();
            } catch (Throwable ignored) {}
        });
    }

    private static int dp(Context ctx, int dp) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, ctx.getResources().getDisplayMetrics()));
    }
}
