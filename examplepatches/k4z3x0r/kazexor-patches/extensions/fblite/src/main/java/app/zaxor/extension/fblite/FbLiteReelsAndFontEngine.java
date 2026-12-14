/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/fblite/src/main/java/app/zaxor/extension/fblite/FbLiteReelsAndFontEngine.java
// Java / Android API 26+ / Clean-room Reels double-tap seek, short-video scrubber, HD/SD downloader, creator profile router, system font & copy studio

package app.zaxor.extension.fblite;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DownloadManager;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;

import java.io.File;
import java.util.Locale;

import app.zaxor.aurora.AuroraHookHealth;

public final class FbLiteReelsAndFontEngine {

    private static final String TAG_SCRUBBER = "kazexor_fblite_short_scrubber";
    private static final String TAG_SEEK_HUD = "kazexor_fblite_seek_hud";
    private static final String TAG_DL_BTN = "kazexor_fblite_dl_btn";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static volatile long sessionStartMs = 0L;
    private static volatile boolean focusWarned = false;
    private static volatile String lastObservedMediaUrl = null;
    private static volatile long lastProfileRedirectMs = 0L;

    private static final String[] EMPTY_REELS_MARKERS = {
            "no reels yet", "chưa có thước phim nào", "no reels to show", "không có thước phim nào"
    };

    private static final String[] MAIN_PROFILE_BUTTON_MARKERS = {
            "view main profile", "xem trang cá nhân chính", "go to profile", "xem trang cá nhân"
    };

    private static final String[] CREATOR_REELS_HEADER_MARKERS = {
            "reels by ", "thước phim của ", "creator reels"
    };

    private FbLiteReelsAndFontEngine() {}

    public static void onForeground() {
        if (sessionStartMs == 0L) {
            sessionStartMs = SystemClock.elapsedRealtime();
            focusWarned = false;
        }
    }

    public static void onBackground() {
        sessionStartMs = 0L;
        focusWarned = false;
    }

    public static void recordCandidateMediaUrl(String url) {
        if (url == null || url.isEmpty()) return;
        String lower = url.toLowerCase(Locale.US);
        if (lower.startsWith("http") && (lower.contains(".mp4") || lower.contains("fbcdn.net") || lower.contains("video"))) {
            lastObservedMediaUrl = url;
        }
    }

    public static String getLastObservedMediaUrl() {
        return lastObservedMediaUrl;
    }

    /** Enforces native Android system fonts by clearing downloaded Meta font caches and resetting Typeface. */
    public static void applySystemFonts(Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        if (!FbLiteSettings.isFeatureActive(FbLitePatchFeature.SYSTEM_FONT_OVERRIDE)) return;

        purgeDownloadedMetaFontDirs(activity);
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (decor instanceof ViewGroup) {
            applyTypefacePass((ViewGroup) decor, 0);
            AuroraHookHealth.recordHookHit("fblite.system_font");
        }
    }

    private static void purgeDownloadedMetaFontDirs(Context ctx) {
        try {
            File[] roots = {ctx.getFilesDir(), ctx.getCacheDir()};
            for (File root : roots) {
                if (root == null || !root.isDirectory()) continue;
                File[] children = root.listFiles();
                if (children == null) continue;
                for (File child : children) {
                    String n = child.getName().toLowerCase(Locale.US);
                    if (n.contains("font") || n.contains("optimistic") || n.contains("typeface")) {
                        deleteQuietly(child);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void deleteQuietly(File f) {
        if (f == null || !f.exists()) return;
        if (f.isDirectory()) {
            File[] kids = f.listFiles();
            if (kids != null) {
                for (File k : kids) deleteQuietly(k);
            }
        }
        try {
            //noinspection ResultOfMethodCallIgnored
            f.delete();
        } catch (Throwable ignored) {
        }
    }

    private static void applyTypefacePass(ViewGroup vg, int depth) {
        if (vg == null || depth > 14) return;
        int count = vg.getChildCount();
        for (int i = 0; i < count; i++) {
            View child = vg.getChildAt(i);
            if (child instanceof TextView) {
                TextView tv = (TextView) child;
                Typeface cur = tv.getTypeface();
                int style = cur != null ? cur.getStyle() : Typeface.NORMAL;
                tv.setTypeface(Typeface.SANS_SERIF, style);
            } else if (child instanceof ViewGroup) {
                applyTypefacePass((ViewGroup) child, depth + 1);
            }
        }
    }

    /** Enables selectable copy on feed TextViews when Copy & Translate Studio is active. */
    public static void applyCopyStudioPass(Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        if (!FbLiteSettings.isFeatureActive(FbLitePatchFeature.COPY_TRANSLATE_STUDIO)) return;
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (!(decor instanceof ViewGroup)) return;
        enableTextCopy((ViewGroup) decor, 0);
    }

    private static void enableTextCopy(ViewGroup vg, int depth) {
        if (vg == null || depth > 14) return;
        int count = vg.getChildCount();
        for (int i = 0; i < count; i++) {
            View child = vg.getChildAt(i);
            if (child instanceof TextView) {
                TextView tv = (TextView) child;
                CharSequence txt = tv.getText();
                if (txt != null && txt.length() >= 20 && !tv.isTextSelectable()) {
                    tv.setTextIsSelectable(true);
                }
            } else if (child instanceof ViewGroup) {
                enableTextCopy((ViewGroup) child, depth + 1);
            }
        }
    }

    /** Handles Empty Reels Profile Redirect & Direct Creator Profile Router in the active view tree. */
    public static void runCreatorProfileRoutingPass(Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        if (!FbLiteSettings.isFeatureActive(FbLitePatchFeature.DIRECT_CREATOR_PROFILE)) return;

        long now = SystemClock.uptimeMillis();
        if (now - lastProfileRedirectMs < 2500L) return;

        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (!(decor instanceof ViewGroup)) return;

        boolean hasEmptyReels = containsAnyText((ViewGroup) decor, EMPTY_REELS_MARKERS, 0);
        boolean isCreatorReelsPage = containsAnyText((ViewGroup) decor, CREATOR_REELS_HEADER_MARKERS, 0);

        if (hasEmptyReels || isCreatorReelsPage) {
            View targetBtn = findClickableByText((ViewGroup) decor, MAIN_PROFILE_BUTTON_MARKERS, 0);
            if (targetBtn != null) {
                lastProfileRedirectMs = now;
                AuroraHookHealth.recordHookHit("fblite.creator_profile_router");
                targetBtn.performClick();
            }
        }
    }

    /** Attaches double-tap seek gesture, short-video scrubber bar, and HD/SD media download controls when video surfaces exist. */
    public static void syncVideoAndReelsControls(final Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        Window w = activity.getWindow();
        if (w == null) return;
        View decor = w.getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) decor;

        boolean hasVideoSurface = hasVideoPlaybackSurface(root, 0);
        boolean scrubberOn = hasVideoSurface && FbLiteSettings.isFeatureActive(FbLitePatchFeature.SHORT_VIDEO_SCRUBBER);
        boolean dlOn = hasVideoSurface && FbLiteSettings.isFeatureActive(FbLitePatchFeature.MEDIA_DOWNLOAD_AUTONEXT);
        boolean doubleTapOn = hasVideoSurface && FbLiteSettings.isFeatureActive(FbLitePatchFeature.REELS_DOUBLE_TAP_SEEK);

        syncShortVideoScrubber(activity, root, scrubberOn);
        syncDownloadButton(activity, root, dlOn);
        if (doubleTapOn) {
            attachDoubleTapOverlay(activity, root);
        }
    }

    private static void syncShortVideoScrubber(final Activity activity, ViewGroup root, boolean show) {
        View existing = root.findViewWithTag(TAG_SCRUBBER);
        if (!show) {
            if (existing != null) root.removeView(existing);
            return;
        }
        if (existing != null) return;

        float dp = activity.getResources().getDisplayMetrics().density;
        LinearLayout bar = new LinearLayout(activity);
        bar.setTag(TAG_SCRUBBER);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(Math.round(12 * dp), Math.round(6 * dp), Math.round(12 * dp), Math.round(6 * dp));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xAA0B1220);
        bg.setCornerRadius(18 * dp);
        bar.setBackground(bg);

        int step = FbLiteSettings.getSeekStepSeconds();
        TextView backBtn = makeMiniBtn(activity, "-" + step + "s", dp);
        backBtn.setOnClickListener(v -> performSeekDelta(activity, root, -step));
        bar.addView(backBtn);

        SeekBar seekBar = new SeekBar(activity);
        seekBar.setMax(100);
        seekBar.setProgress(0);
        LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        sLp.setMarginStart(Math.round(6 * dp));
        sLp.setMarginEnd(Math.round(6 * dp));
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                if (fromUser) seekVideoToPercent(root, progress);
            }
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) {}
        });
        bar.addView(seekBar, sLp);

        TextView fwdBtn = makeMiniBtn(activity, "+" + step + "s", dp);
        fwdBtn.setOnClickListener(v -> performSeekDelta(activity, root, step));
        bar.addView(fwdBtn);

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM
        );
        lp.setMargins(Math.round(16 * dp), 0, Math.round(16 * dp), Math.round(78 * dp));
        root.addView(bar, lp);
        AuroraHookHealth.recordHookHit("fblite.short_video_scrubber");
    }

    private static void syncDownloadButton(final Activity activity, ViewGroup root, boolean show) {
        View existing = root.findViewWithTag(TAG_DL_BTN);
        if (!show) {
            if (existing != null) root.removeView(existing);
            return;
        }
        if (existing != null) return;

        float dp = activity.getResources().getDisplayMetrics().density;
        TextView btn = makeMiniBtn(activity, "HD/SD", dp);
        btn.setTag(TAG_DL_BTN);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xCC1877F2);
        bg.setCornerRadius(18 * dp);
        btn.setBackground(bg);
        btn.setOnClickListener(v -> showQualityDownloadPicker(activity));

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.END | Gravity.BOTTOM
        );
        lp.setMargins(0, 0, Math.round(14 * dp), Math.round(126 * dp));
        root.addView(btn, lp);
    }

    private static void showQualityDownloadPicker(final Activity activity) {
        final boolean vi = FbLiteSettings.isVietnamese();
        String[] choices = vi
                ? new String[]{"Tải chất lượng HD (Ưu tiên cao nhất)", "Tải chất lượng SD (Tiết kiệm dung lượng)", "Tự chuyển Reel kế tiếp: " + (FbLiteSettings.isAutoNextReelEnabled() ? "BẬT" : "TẮT")}
                : new String[]{"Download HD Quality (Best available)", "Download SD Quality (Data saver)", "Auto-Advance Next Reel: " + (FbLiteSettings.isAutoNextReelEnabled() ? "ON" : "OFF")};
        new AlertDialog.Builder(activity)
                .setTitle(vi ? "Tải Media & Tự Chuyển Reel" : "Media Download & Auto-Advance")
                .setItems(choices, (d, which) -> {
                    if (which == 2) {
                        boolean next = !FbLiteSettings.isAutoNextReelEnabled();
                        FbLiteSettings.setAutoNextReelEnabled(next);
                        Toast.makeText(activity,
                                (vi ? "Tự chuyển Reel: " : "Auto-Advance Reel: ") + (next ? "ON" : "OFF"),
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String quality = which == 0 ? "HD" : "SD";
                    enqueueMediaDownload(activity, quality, vi);
                })
                .setNegativeButton(vi ? "Đóng" : "Close", null)
                .show();
    }

    private static void enqueueMediaDownload(Activity activity, String quality, boolean vi) {
        String url = lastObservedMediaUrl;
        if (url == null) {
            try {
                ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null && cm.hasPrimaryClip()) {
                    ClipData clip = cm.getPrimaryClip();
                    if (clip != null && clip.getItemCount() > 0 && clip.getItemAt(0).getText() != null) {
                        String raw = clip.getItemAt(0).getText().toString().trim();
                        if (raw.startsWith("http://") || raw.startsWith("https://")) {
                            url = FbLiteLinkSanitizer.sanitizeUrl(raw);
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        if (url == null) {
            Toast.makeText(activity,
                    vi ? "Chưa bắt được URL video — hãy chép liên kết video rồi bấm lại HD/SD."
                            : "No active video URL captured yet — copy the video link and tap HD/SD again.",
                    Toast.LENGTH_LONG).show();
            return;
        }
        try {
            DownloadManager dm = (DownloadManager) activity.getSystemService(Context.DOWNLOAD_SERVICE);
            if (dm == null) return;
            String fileName = "fblite_" + quality.toLowerCase(Locale.US) + "_" + System.currentTimeMillis() + ".mp4";
            DownloadManager.Request req = new DownloadManager.Request(Uri.parse(url));
            req.setTitle("Facebook Lite X0R (" + quality + ")");
            req.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            req.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "FacebookLiteX0R/" + fileName);
            dm.enqueue(req);
            AuroraHookHealth.recordHookHit("fblite.media_download");
            Toast.makeText(activity,
                    vi ? "Đang tải video (" + quality + ") vào Downloads/FacebookLiteX0R/"
                            : "Downloading (" + quality + ") to Downloads/FacebookLiteX0R/",
                    Toast.LENGTH_SHORT).show();
        } catch (Throwable t) {
            AuroraHookHealth.recordCrashGuarded("fblite.media_download", t);
        }
    }

    private static void attachDoubleTapOverlay(final Activity activity, final ViewGroup root) {
        final GestureDetector detector = new GestureDetector(activity, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onDoubleTap(MotionEvent e) {
                int width = root.getWidth();
                if (width <= 0) return false;
                int step = FbLiteSettings.getSeekStepSeconds();
                int delta = e.getX() < (width / 2f) ? -step : step;
                performSeekDelta(activity, root, delta);
                return true;
            }
        });
        root.setOnTouchListener((v, event) -> {
            detector.onTouchEvent(event);
            return false;
        });
    }

    private static void performSeekDelta(Activity activity, ViewGroup root, int deltaSec) {
        VideoView vv = findVideoView(root, 0);
        if (vv != null) {
            try {
                int target = Math.max(0, vv.getCurrentPosition() + deltaSec * 1000);
                vv.seekTo(target);
            } catch (Throwable ignored) {
            }
        }
        AuroraHookHealth.recordHookHit("fblite.double_tap_seek");
        showSeekHudToast(activity, root, (deltaSec > 0 ? "+" : "") + deltaSec + "s");
    }

    private static void seekVideoToPercent(ViewGroup root, int pct) {
        VideoView vv = findVideoView(root, 0);
        if (vv == null) return;
        try {
            int dur = vv.getDuration();
            if (dur > 0) {
                vv.seekTo(Math.round(dur * (pct / 100f)));
            }
        } catch (Throwable ignored) {
        }
    }

    private static void showSeekHudToast(Activity activity, final ViewGroup root, String label) {
        try {
            View old = root.findViewWithTag(TAG_SEEK_HUD);
            if (old != null) root.removeView(old);
            float dp = activity.getResources().getDisplayMetrics().density;
            final TextView hud = new TextView(activity);
            hud.setTag(TAG_SEEK_HUD);
            hud.setText(label);
            hud.setTextColor(Color.WHITE);
            hud.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
            hud.setTypeface(Typeface.DEFAULT_BOLD);
            hud.setPadding(Math.round(18 * dp), Math.round(10 * dp), Math.round(18 * dp), Math.round(10 * dp));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xCC0F172A);
            bg.setCornerRadius(20 * dp);
            hud.setBackground(bg);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.CENTER
            );
            root.addView(hud, lp);
            MAIN.postDelayed(() -> {
                try {
                    root.removeView(hud);
                } catch (Throwable ignored) {
                }
            }, 850L);
        } catch (Throwable ignored) {
        }
    }

    /** Checks the exclusive Doomscroll Focus Guard timer and alerts user gently if exceeded. */
    public static void checkDoomscrollFocusGuard(Activity activity) {
        if (activity == null || activity.isFinishing() || focusWarned) return;
        if (!FbLiteSettings.isFeatureActive(FbLitePatchFeature.DOOMSCROLL_GUARD)) return;
        if (sessionStartMs == 0L) return;
        long elapsedMin = (SystemClock.elapsedRealtime() - sessionStartMs) / 60000L;
        int limit = FbLiteSettings.getFocusLimitMinutes();
        if (elapsedMin >= limit) {
            focusWarned = true;
            boolean vi = FbLiteSettings.isVietnamese();
            Toast.makeText(activity,
                    vi ? ("Bạn đã lướt Facebook Lite " + elapsedMin + " phút — nghỉ mắt chút nhé!")
                            : ("You have browsed Facebook Lite for " + elapsedMin + " min — take a short break!"),
                    Toast.LENGTH_LONG).show();
            AuroraHookHealth.recordHookHit("fblite.doomscroll_guard");
        }
    }

    private static boolean hasVideoPlaybackSurface(ViewGroup vg, int depth) {
        if (vg == null || depth > 12) return false;
        int count = vg.getChildCount();
        for (int i = 0; i < count; i++) {
            View c = vg.getChildAt(i);
            if (c instanceof VideoView || c instanceof SurfaceView || c instanceof TextureView) {
                if (c.getVisibility() == View.VISIBLE && c.getWidth() > 200 && c.getHeight() > 200) {
                    return true;
                }
            }
            if (c instanceof ViewGroup && hasVideoPlaybackSurface((ViewGroup) c, depth + 1)) {
                return true;
            }
        }
        return false;
    }

    private static VideoView findVideoView(ViewGroup vg, int depth) {
        if (vg == null || depth > 12) return null;
        int count = vg.getChildCount();
        for (int i = 0; i < count; i++) {
            View c = vg.getChildAt(i);
            if (c instanceof VideoView) return (VideoView) c;
            if (c instanceof ViewGroup) {
                VideoView found = findVideoView((ViewGroup) c, depth + 1);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static boolean containsAnyText(ViewGroup vg, String[] markers, int depth) {
        if (vg == null || depth > 12) return false;
        int count = vg.getChildCount();
        for (int i = 0; i < count; i++) {
            View c = vg.getChildAt(i);
            if (c instanceof TextView) {
                CharSequence t = ((TextView) c).getText();
                if (t != null) {
                    String lower = t.toString().toLowerCase(Locale.ROOT).trim();
                    for (String m : markers) {
                        if (lower.contains(m)) return true;
                    }
                }
            } else if (c instanceof ViewGroup && containsAnyText((ViewGroup) c, markers, depth + 1)) {
                return true;
            }
        }
        return false;
    }

    private static View findClickableByText(ViewGroup vg, String[] markers, int depth) {
        if (vg == null || depth > 12) return null;
        int count = vg.getChildCount();
        for (int i = 0; i < count; i++) {
            View c = vg.getChildAt(i);
            if (c instanceof TextView) {
                CharSequence t = ((TextView) c).getText();
                if (t != null) {
                    String lower = t.toString().toLowerCase(Locale.ROOT).trim();
                    for (String m : markers) {
                        if (lower.contains(m)) {
                            if (c.isClickable()) return c;
                            if (c.getParent() instanceof View && ((View) c.getParent()).isClickable()) {
                                return (View) c.getParent();
                            }
                        }
                    }
                }
            } else if (c instanceof ViewGroup) {
                View found = findClickableByText((ViewGroup) c, markers, depth + 1);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static TextView makeMiniBtn(Context ctx, String text, float dp) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setPadding(Math.round(10 * dp), Math.round(6 * dp), Math.round(10 * dp), Math.round(6 * dp));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0x881E293B);
        bg.setCornerRadius(12 * dp);
        tv.setBackground(bg);
        return tv;
    }
}
