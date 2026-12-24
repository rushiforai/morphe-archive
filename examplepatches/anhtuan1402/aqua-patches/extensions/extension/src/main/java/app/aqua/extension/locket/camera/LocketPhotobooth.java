package app.aqua.extension.locket.camera;

import android.app.Activity;
import android.app.Dialog;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.MediaStore;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.InputDevice;
import android.view.MotionEvent;
import android.view.PixelCopy;
import android.view.Surface;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.Window;
import android.view.WindowInsets;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityNodeProvider;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.lang.ref.WeakReference;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Date;
import java.util.Deque;
import java.util.List;
import java.util.Locale;

import app.aqua.extension.locket.settings.LocketSettings;

/**
 * iOS-style Photobooth on Locket's camera viewfinder.
 * Supports 2, 3, 4, or 6 sequential shots, 8 decorative frame themes,
 * Canvas-drawn mini thumbnails, and a blurred "ĐANG RỬA ẢNH" developing animation.
 */
@SuppressWarnings("unused")
public final class LocketPhotobooth {

    public static final class FrameTheme {
        public final String id;
        public final String label;
        public final int bgColor;
        public final int accentColor;
        public final int textColor;
        public final String footerTag;

        FrameTheme(String id, String label, int bgColor, int accentColor, int textColor, String footerTag) {
            this.id = id;
            this.label = label;
            this.bgColor = bgColor;
            this.accentColor = accentColor;
            this.textColor = textColor;
            this.footerTag = footerTag;
        }
    }

    public static final FrameTheme[] FRAME_THEMES = {
        // Viral Locket.vn & Trending Photobooth Frames
        new FrameTheme("locket_vn_gold", "Locket.vn Vàng", 0xFFF7C948, 0xFF3A2804, 0xFF281C04, "LOCKET.VN"),
        new FrameTheme("locket_vn_v3", "Locket v3 Gold", 0xFFF4BD30, 0xFFFFEA99, 0xFF241802, "LOCKET v3"),
        new FrameTheme("hello_kitty_pb", "Hello Kitty", 0xFFFFA8CE, 0xFFEE2A4E, 0xFFFFFFFF, "HELLO KITTY ♡"),
        new FrameTheme("loopy_pb", "Loopy Photobooth", 0xFFFFBED6, 0xFFF06A9B, 0xFFD93E78, "LOOPY SWEET"),
        new FrameTheme("my_melody_pb", "My Melody Nơ Hồng", 0xFFFFDAE8, 0xFFFF6EA6, 0xFFC23670, "MY MELODY ♡"),
        new FrameTheme("cinnamoroll_pb", "Cinnamoroll Xanh", 0xFFB8E2FF, 0xFFFFFFFF, 0xFF3A7AC4, "CINNAMOROLL"),
        new FrameTheme("denim_ocean", "Denim Xanh", 0xFF26426B, 0xFFE6C875, 0xFFEAF2FF, "DENIM STUDIO"),
        new FrameTheme("cortis_pb", "Cortis Editorial", 0xFF1F2024, 0xFFE4E4E7, 0xFFF4F4F5, "CORTIS"),
        new FrameTheme("wedding_couple", "Ngày Chung Đôi", 0xFFFFF4F6, 0xFFD8A0AC, 0xFF8C4456, "WEDDING DAY ♡"),
        new FrameTheme("lidi_news", "Nhật Báo Lidi", 0xFFEEE8DA, 0xFF1E1C1A, 0xFF181614, "THE LIDI DAILY"),
        new FrameTheme("dom_dom_pb", "Đom Đóm Night", 0xFF0E1222, 0xFFFFD166, 0xFFFFE599, "DOM DOM NIGHT"),
        // Classic & iOS Photobooth Frames
        new FrameTheme("dark", "Đen Classic", 0xFF141416, 0xFF2E2E34, 0xFFE4E4E7, "LOCKET"),
        new FrameTheme("white", "Trắng Polaroid", 0xFFF7F7F5, 0xFFD4D4D8, 0xFF18181B, "LOCKET"),
        new FrameTheme("haru_film", "Haru Film", 0xFF8ABAF5, 0xFFFFFFFF, 0xFFFFFFFF, "haru film"),
        new FrameTheme("macos_y2k", "MacOS Y2K", 0xFFE6E9F0, 0xFF9198A5, 0xFF373C48, "MACOS AQUA"),
        new FrameTheme("staff_id", "Thẻ Nhân Viên", 0xFFF8F8FC, 0xFF18264C, 0xFF18264C, "VIP STAFF PASS"),
        new FrameTheme("fuji_cam", "Máy Ảnh Fuji", 0xFF111412, 0xFF6EEB96, 0xFFF0F5F0, "CLASSIC CHROME"),
        new FrameTheme("cd_music", "Đĩa CD Nhạc", 0xFF16161E, 0xFFB8C8E8, 0xFFFFFFFF, "NOW PLAYING"),
        new FrameTheme("instagram", "Khung Instagram", 0xFFFFFFFF, 0xFFE1306C, 0xFF18181B, "@LOCKET.DIARY"),
        new FrameTheme("doodle", "Doodle Cute", 0xFFFFFAEC, 0xFFFF94B6, 0xFFE87098, "DAILY DOODLE"),
        new FrameTheme("love_letter", "Thư Tình", 0xFFFCF6EC, 0xFFDA4252, 0xFF8A4448, "WITH LOVE"),
        new FrameTheme("life4cut", "Hàn Quốc 4Cut", 0xFF5E81E8, 0xFFFFFFFF, 0xFFFFFFFF, "LIFE4CUT"),
        new FrameTheme("coquette", "Nơ Coquette", 0xFFFFF0F6, 0xFFF28AB2, 0xFFB83B6B, "COQUETTE ♡"),
        new FrameTheme("butter", "Vàng Bơ", 0xFFFFF3B0, 0xFFE6B84C, 0xFF7C5329, "BUTTER DAY"),
        new FrameTheme("matcha", "Matcha Latte", 0xFFDCEAD2, 0xFF6B9362, 0xFF2F5233, "MATCHA CLUB"),
        new FrameTheme("y2k", "Y2K Chrome", 0xFF1A172B, 0xFFD8D8F0, 0xFF7CE8FF, "Y2K • 2000"),
        new FrameTheme("locket_ui", "Khung Locket", 0xFF131316, 0xFFFFB000, 0xFFF5F5F7, "LOCKET WIDGET"),
        new FrameTheme("spotify", "Nhạc Spotify", 0xFF121212, 0xFF1DB954, 0xFFFFFFFF, "NOW PLAYING"),
        new FrameTheme("newspaper", "Báo Cổ Điển", 0xFFECE4D3, 0xFF2B2623, 0xFF1C1917, "SPECIAL EDITION"),
        new FrameTheme("receipt", "Hóa Đơn POS", 0xFFF7F6F2, 0xFF333333, 0xFF18181B, "RECEIPT #04"),
        new FrameTheme("gingham", "Caro Hồng", 0xFFFCE4EC, 0xFFF48FB1, 0xFF880E4F, "PICNIC ♡"),
        new FrameTheme("kraft", "Giấy Kraft", 0xFFC9A982, 0xFF5D4037, 0xFF3E2723, "HANDMADE"),
        new FrameTheme("film35", "Cuộn Film 35mm", 0xFF0E0E10, 0xFFFF9F1C, 0xFFFFB74D, "KODAK 400"),
        new FrameTheme("tet", "Tết Đỏ", 0xFF9E111E, 0xFFFFD166, 0xFFFFE8A3, "TẾT BÌNH AN"),
        new FrameTheme("noel", "Noel Đỏ", 0xFF7F101E, 0xFFF4C430, 0xFFFFF5E1, "MERRY XMAS"),
        new FrameTheme("winter", "Mùa Đông", 0xFF1B2B44, 0xFFA5D8FF, 0xFFEAF6FF, "WINTER"),
        new FrameTheme("birthday", "Sinh Nhật", 0xFFFFF3E0, 0xFFFF6B8B, 0xFF5D2E46, "HAPPY BDAY"),
        new FrameTheme("pastel", "Pastel Pink", 0xFFFADCE8, 0xFFE87EA1, 0xFF5A243B, "SWEET"),
        new FrameTheme("gold", "Locket Gold", 0xFF261C05, 0xFFFFD166, 0xFFFFD166, "LOCKET GOLD"),
    };

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static volatile Session activeSession;
    private static boolean shutterTouchActive;
    private static Rect lastShutterRect;
    private static int countdownToken;
    private static volatile boolean countdownActive;
    private static boolean bypassTouchIntercept;

    private static final class Session {
        final WeakReference<Activity> activityRef;
        final int shotCount;
        final FrameLayout overlay;
        final View flashView;
        final TextView counterBadge;
        final TextView cancelBtn;
        final List<Bitmap> frames = new ArrayList<>();
        boolean developing;
        boolean ended;

        Session(
            Activity activity,
            int shotCount,
            FrameLayout overlay,
            View flashView,
            TextView counterBadge,
            TextView cancelBtn
        ) {
            this.activityRef = new WeakReference<>(activity);
            this.shotCount = shotCount;
            this.overlay = overlay;
            this.flashView = flashView;
            this.counterBadge = counterBadge;
            this.cancelBtn = cancelBtn;
        }
    }

    private LocketPhotobooth() { }

    public static FrameTheme themeFor(String id) {
        if (id != null) {
            for (FrameTheme t : FRAME_THEMES) {
                if (t.id.equals(id)) return t;
            }
        }
        return FRAME_THEMES[0];
    }

    /**
     * Visual thumbnail view rendering the exact mini photobooth layout & decorative frame.
     */
    public static View createFrameThumbView(Context ctx, int shotCount, FrameTheme theme, boolean selected) {
        return new FrameThumbView(ctx, shotCount, 0, theme, selected);
    }

    public static View createFrameThumbView(
        Context ctx,
        int shotCount,
        int layoutMode,
        FrameTheme theme,
        boolean selected
    ) {
        return new FrameThumbView(ctx, shotCount, layoutMode, theme, selected);
    }

    public static void showConfigSheet(Activity activity, Runnable onChanged) {
        if (activity == null || activity.isFinishing()) return;
        LocketCameraHud.showFilterAndPhotoboothSheet(activity);
    }

    public static boolean isSessionActive() {
        Session s = activeSession;
        return s != null && !s.ended;
    }

    public static boolean isDeveloping() {
        Session s = activeSession;
        return s != null && !s.ended && s.developing;
    }

    public static boolean isCapturing() {
        Session s = activeSession;
        return s != null && !s.ended && !s.developing;
    }

    public static void installWindowHook(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        Window window = activity.getWindow();
        if (window == null) return;
        Window.Callback current = window.getCallback();
        if (current == null) return;
        if (Proxy.isProxyClass(current.getClass())
                && Proxy.getInvocationHandler(current) instanceof WindowCallbackHandler) {
            return;
        }
        Window.Callback wrapped = (Window.Callback) Proxy.newProxyInstance(
            Window.Callback.class.getClassLoader(),
            new Class<?>[]{ Window.Callback.class },
            new WindowCallbackHandler(activity, current)
        );
        window.setCallback(wrapped);
    }

    public static void startCaptureSession(Activity activity, int shotCount) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || shotCount <= 0) {
            return;
        }
        Session existing = activeSession;
        if (existing != null && !existing.ended) {
            if (existing.developing) return;
            cancelSession(activity);
        }

        ViewGroup previewView = LocketCameraHud.findPreviewView(activity);
        if (previewView == null) {
            Toast.makeText(activity, "Hãy mở màn hình Camera để chụp Photobooth", Toast.LENGTH_SHORT).show();
            return;
        }

        installWindowHook(activity);

        FrameLayout overlay = new FrameLayout(activity);
        overlay.setClickable(false);
        overlay.setFocusable(false);
        LocketCameraHud.clipToViewfinderCorners(overlay);

        View flashView = new View(activity);
        flashView.setBackgroundColor(Color.WHITE);
        flashView.setAlpha(0f);
        overlay.addView(flashView, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // Top pill: [ 📸 0 / 4 • Bấm nút chụp ]  [ ✕ ]
        LinearLayout topPill = new LinearLayout(activity);
        topPill.setOrientation(LinearLayout.HORIZONTAL);
        topPill.setGravity(Gravity.CENTER_VERTICAL);
        topPill.setPadding(dp(activity, 12), dp(activity, 6), dp(activity, 6), dp(activity, 6));
        GradientDrawable pillBg = new GradientDrawable();
        pillBg.setColor(0xBB141417);
        pillBg.setCornerRadius(dp(activity, 999));
        pillBg.setStroke(1, 0x44FFFFFF);
        topPill.setBackground(pillBg);

        TextView counterBadge = new TextView(activity);
        counterBadge.setText("📸 0 / " + shotCount + " • Bấm nút chụp");
        counterBadge.setTextColor(0xFFF5F5F7);
        counterBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        counterBadge.setTypeface(Typeface.DEFAULT_BOLD);
        topPill.addView(counterBadge);

        TextView cancelBtn = new TextView(activity);
        cancelBtn.setText("✕");
        cancelBtn.setGravity(Gravity.CENTER);
        cancelBtn.setTextColor(0xFFF5F5F7);
        cancelBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        cancelBtn.setTypeface(Typeface.DEFAULT_BOLD);
        GradientDrawable xBg = new GradientDrawable();
        xBg.setShape(GradientDrawable.OVAL);
        xBg.setColor(0x33FFFFFF);
        cancelBtn.setBackground(xBg);
        LinearLayout.LayoutParams xLp = new LinearLayout.LayoutParams(dp(activity, 24), dp(activity, 24));
        xLp.leftMargin = dp(activity, 10);
        topPill.addView(cancelBtn, xLp);

        FrameLayout.LayoutParams pillLp = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pillLp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        pillLp.topMargin = dp(activity, 12);
        overlay.addView(topPill, pillLp);

        Session session = new Session(activity, shotCount, overlay, flashView, counterBadge, cancelBtn);
        activeSession = session;
        shutterTouchActive = false;
        lastShutterRect = null;

        cancelBtn.setOnClickListener(v -> cancelSession(activity));

        syncOverlayWithPreview(activity, previewView);
        LocketCameraHud.collapseCarousel();
        LocketCameraHud.refreshHud(activity);
    }

    public static void cancelSession(Activity activity) {
        cancelCountdown(activity);
        Session s = activeSession;
        activeSession = null;
        shutterTouchActive = false;
        lastShutterRect = null;
        if (s != null) {
            s.ended = true;
            if (s.overlay.getParent() instanceof ViewGroup) {
                ((ViewGroup) s.overlay.getParent()).removeView(s.overlay);
            }
            for (Bitmap b : s.frames) {
                if (b != null && !b.isRecycled()) b.recycle();
            }
            s.frames.clear();
        }
        if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
            LocketCameraHud.refreshHud(activity);
        }
    }

    public static void syncOverlayWithPreview(Activity activity, ViewGroup previewView) {
        Session s = activeSession;
        if (s == null || s.ended || activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        if (previewView == null) {
            previewView = LocketCameraHud.findPreviewView(activity);
        }
        if (previewView == null || !previewView.isAttachedToWindow()
                || previewView.getWidth() <= 0 || previewView.getHeight() <= 0) {
            return;
        }
        View contentView = activity.findViewById(android.R.id.content);
        ViewGroup hostContainer = (contentView instanceof ViewGroup)
            ? (ViewGroup) contentView : previewView;

        if (s.overlay.getParent() != hostContainer) {
            if (s.overlay.getParent() instanceof ViewGroup) {
                ((ViewGroup) s.overlay.getParent()).removeView(s.overlay);
            }
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                previewView.getWidth(), previewView.getHeight());
            lp.gravity = Gravity.TOP | Gravity.START;
            hostContainer.addView(s.overlay, lp);
        }
        if (hostContainer != previewView) {
            int[] hostLoc = new int[2];
            int[] pvLoc = new int[2];
            hostContainer.getLocationInWindow(hostLoc);
            previewView.getLocationInWindow(pvLoc);
            syncOverlayPositionFast(
                pvLoc[0] - hostLoc[0], pvLoc[1] - hostLoc[1],
                previewView.getWidth(), previewView.getHeight());
        }
        if (s.overlay.getVisibility() != View.VISIBLE) {
            s.overlay.setVisibility(View.VISIBLE);
        }
        if (hostContainer.getChildAt(hostContainer.getChildCount() - 1) != s.overlay) {
            s.overlay.bringToFront();
        }
    }

    /**
     * Zero-layout GPU RenderNode sync called on every OnPreDraw frame while scrolling.
     */
    static void syncOverlayPositionFast(int relLeft, int relTop, int pvW, int pvH) {
        Session s = activeSession;
        if (s == null || s.ended || s.overlay.getParent() == null) return;
        if (s.overlay.getLayoutParams() instanceof FrameLayout.LayoutParams) {
            FrameLayout.LayoutParams flp = (FrameLayout.LayoutParams) s.overlay.getLayoutParams();
            if (flp.width != pvW || flp.height != pvH || flp.leftMargin != 0 || flp.topMargin != 0) {
                flp.gravity = Gravity.TOP | Gravity.START;
                flp.width = pvW;
                flp.height = pvH;
                flp.leftMargin = 0;
                flp.topMargin = 0;
                s.overlay.setLayoutParams(flp);
            }
        }
        if (s.overlay.getTranslationX() != relLeft) s.overlay.setTranslationX(relLeft);
        if (s.overlay.getTranslationY() != relTop) s.overlay.setTranslationY(relTop);
    }

    public static void triggerShot(Activity activity) {
        Session s = activeSession;
        if (s == null || s.ended || s.developing || activity == null
                || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        ViewGroup previewView = LocketCameraHud.findPreviewView(activity);
        if (previewView == null || !previewView.isAttachedToWindow()) {
            Toast.makeText(activity, "Camera đang chuyển, thử lại nhé", Toast.LENGTH_SHORT).show();
            return;
        }
        syncOverlayWithPreview(activity, previewView);

        Bitmap frame = grabPreviewBitmap(previewView);
        if (frame == null || frame.isRecycled() || frame.getWidth() <= 0 || frame.getHeight() <= 0) {
            Toast.makeText(activity, "Camera đang chuyển, thử lại nhé", Toast.LENGTH_SHORT).show();
            return;
        }

        s.overlay.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
        s.flashView.setAlpha(0.85f);
        s.flashView.animate().alpha(0f).setDuration(200L).start();

        s.frames.add(frame);
        int taken = s.frames.size();
        s.counterBadge.setText("📸 " + taken + " / " + s.shotCount + " • Bấm nút chụp");

        if (taken >= s.shotCount) {
            s.developing = true;
            s.cancelBtn.setVisibility(View.GONE);
            showDevelopingOverlay(activity, s);
        }
    }

    private static boolean handleDispatchTouchEvent(Activity activity, MotionEvent ev) {
        if (bypassTouchIntercept || activity == null || ev == null) {
            return false;
        }

        Session s = activeSession;
        boolean pbActive = s != null && !s.ended && s.activityRef.get() == activity;
        boolean timerArmed = LocketSettings.isCameraTimerEnabled() && LocketSettings.getCameraTimerSec() > 0;

        if (!pbActive && !timerArmed && !countdownActive) {
            shutterTouchActive = false;
            return false;
        }

        int action = ev.getActionMasked();
        int rawX = Math.round(ev.getRawX());
        int rawY = Math.round(ev.getRawY());

        if (action == MotionEvent.ACTION_DOWN && pbActive && !s.developing
                && isInsideViewOnScreen(s.cancelBtn, rawX, rawY, dp(activity, 12))) {
            shutterTouchActive = false;
            return false;
        }

        ViewGroup preview = LocketCameraHud.findPreviewView(activity);

        if (pbActive && s.developing) {
            if (action == MotionEvent.ACTION_DOWN) {
                Rect shutter = (preview != null && LocketCameraHud.isPreviewVisiblyOnScreen(preview))
                    ? findShutterButtonRect(activity, preview) : lastShutterRect;
                if (shutter != null && shutter.contains(rawX, rawY)) {
                    shutterTouchActive = true;
                    return true;
                }
                return false;
            }
            if (shutterTouchActive) {
                if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    shutterTouchActive = false;
                }
                return true;
            }
            return false;
        }

        if (action == MotionEvent.ACTION_DOWN) {
            if (preview == null || !LocketCameraHud.isPreviewVisiblyOnScreen(preview)) {
                shutterTouchActive = false;
                return false;
            }
            Rect shutter = findShutterButtonRect(activity, preview);
            if (shutter != null && shutter.contains(rawX, rawY)) {
                shutterTouchActive = true;
                lastShutterRect = shutter;
                return true;
            }
            shutterTouchActive = false;
            return false;
        }

        if (shutterTouchActive) {
            if (action == MotionEvent.ACTION_UP) {
                shutterTouchActive = false;
                Rect hit = lastShutterRect != null ? new Rect(lastShutterRect) : null;
                if (hit != null) {
                    int slop = dp(activity, 20);
                    hit.inset(-slop, -slop);
                    if (hit.contains(rawX, rawY)) {
                        if (countdownActive) {
                            cancelCountdown(activity);
                        } else if (timerArmed) {
                            int sec = LocketSettings.getCameraTimerSec();
                            Rect shotRect = new Rect(lastShutterRect);
                            startCountdown(activity, sec, () -> {
                                if (isSessionActive()) {
                                    triggerShot(activity);
                                } else {
                                    dispatchNativeShutterTap(activity, shotRect);
                                }
                            });
                        } else if (pbActive) {
                            triggerShot(activity);
                        }
                    }
                }
                return true;
            }
            if (action == MotionEvent.ACTION_CANCEL) {
                shutterTouchActive = false;
                return true;
            }
            return true;
        }
        return false;
    }

    private static void cancelCountdown(Activity activity) {
        countdownToken++;
        countdownActive = false;
        LocketCameraHud.hideCountdownView(activity);
    }

    private static void startCountdown(Activity activity, int totalSeconds, Runnable onComplete) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || totalSeconds <= 0) {
            if (onComplete != null) onComplete.run();
            return;
        }
        final int token = ++countdownToken;
        countdownActive = true;
        tickCountdown(activity, token, totalSeconds, onComplete);
    }

    private static void tickCountdown(
        Activity activity,
        int token,
        int remaining,
        Runnable onComplete
    ) {
        if (token != countdownToken || !countdownActive
                || activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        ViewGroup preview = LocketCameraHud.findPreviewView(activity);
        if (preview == null || !LocketCameraHud.isPreviewVisiblyOnScreen(preview)) {
            cancelCountdown(activity);
            return;
        }
        if (remaining <= 0) {
            countdownActive = false;
            LocketCameraHud.hideCountdownView(activity);
            if (onComplete != null) onComplete.run();
            return;
        }
        LocketCameraHud.showCountdownView(activity, remaining, () -> cancelCountdown(activity));
        if (!LocketSettings.isHapticsDisabled()) {
            preview.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        }
        MAIN.postDelayed(() -> tickCountdown(activity, token, remaining - 1, onComplete), 1000L);
    }

    private static void dispatchNativeShutterTap(Activity activity, Rect screenRect) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || screenRect == null) {
            return;
        }
        Window window = activity.getWindow();
        if (window == null || window.getCallback() == null) return;
        View decor = window.getDecorView();
        int[] decorLoc = new int[2];
        decor.getLocationOnScreen(decorLoc);
        final float x = screenRect.centerX() - decorLoc[0];
        final float y = screenRect.centerY() - decorLoc[1];
        final long downTime = SystemClock.uptimeMillis();

        MotionEvent down = MotionEvent.obtain(downTime, downTime, MotionEvent.ACTION_DOWN, x, y, 0);
        down.setSource(InputDevice.SOURCE_TOUCHSCREEN);
        bypassTouchIntercept = true;
        try {
            window.getCallback().dispatchTouchEvent(down);
        } finally {
            bypassTouchIntercept = false;
            down.recycle();
        }

        MAIN.postDelayed(() -> {
            if (activity.isFinishing() || activity.isDestroyed()) return;
            Window w = activity.getWindow();
            if (w == null || w.getCallback() == null) return;
            MotionEvent up = MotionEvent.obtain(
                downTime, SystemClock.uptimeMillis(), MotionEvent.ACTION_UP, x, y, 0);
            up.setSource(InputDevice.SOURCE_TOUCHSCREEN);
            bypassTouchIntercept = true;
            try {
                w.getCallback().dispatchTouchEvent(up);
            } finally {
                bypassTouchIntercept = false;
                up.recycle();
            }
        }, 45L);
    }

    private static boolean isInsideViewOnScreen(View view, int rawX, int rawY, int slopPx) {
        if (view == null || view.getVisibility() != View.VISIBLE
                || !view.isAttachedToWindow() || view.getWidth() <= 0 || view.getHeight() <= 0) {
            return false;
        }
        int[] loc = new int[2];
        view.getLocationOnScreen(loc);
        return rawX >= loc[0] - slopPx && rawX <= loc[0] + view.getWidth() + slopPx
            && rawY >= loc[1] - slopPx && rawY <= loc[1] + view.getHeight() + slopPx;
    }

    private static Rect findShutterButtonRect(Activity activity, ViewGroup preview) {
        if (activity == null || preview == null || !preview.isAttachedToWindow()
                || preview.getWidth() <= 0 || preview.getHeight() <= 0) {
            return null;
        }
        View contentView = activity.findViewById(android.R.id.content);
        if (!(contentView instanceof ViewGroup)) return null;

        int[] pvLoc = new int[2];
        preview.getLocationOnScreen(pvLoc);
        Rect pvRect = new Rect(pvLoc[0], pvLoc[1],
            pvLoc[0] + preview.getWidth(), pvLoc[1] + preview.getHeight());

        int[] cLoc = new int[2];
        contentView.getLocationOnScreen(cLoc);
        Rect contentRect = new Rect(cLoc[0], cLoc[1],
            cLoc[0] + contentView.getWidth(), cLoc[1] + contentView.getHeight());

        Rect accessible = findShutterViaAccessibility((ViewGroup) contentView, pvRect, contentRect, activity);
        if (accessible != null) {
            int pad = dp(activity, 6);
            accessible.inset(-pad, -pad);
            return accessible;
        }

        int safeBottom = contentRect.bottom;
        if (Build.VERSION.SDK_INT >= 23) {
            WindowInsets insets = contentView.getRootWindowInsets();
            if (insets != null) {
                int bottomInset = Build.VERSION.SDK_INT >= 30
                    ? insets.getInsets(WindowInsets.Type.navigationBars()).bottom
                    : insets.getSystemWindowInsetBottom();
                View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
                if (decor != null) {
                    int[] dLoc = new int[2];
                    decor.getLocationOnScreen(dLoc);
                    int decorBottom = dLoc[1] + decor.getHeight();
                    if (contentRect.bottom >= decorBottom - dp(activity, 4)) {
                        safeBottom = Math.max(pvRect.bottom, contentRect.bottom - bottomInset);
                    }
                }
            }
        }

        int spaceBelow = safeBottom - pvRect.bottom;
        if (spaceBelow < dp(activity, 60)) return null;

        int cx = pvRect.centerX();
        int halfW = Math.min(dp(activity, 52), Math.max(dp(activity, 40), pvRect.width() / 7));
        int historyReserve = Math.min(dp(activity, 64), Math.max(dp(activity, 36), spaceBelow / 5));
        int controlsH = Math.max(dp(activity, 80), spaceBelow - historyReserve);
        int cy = pvRect.bottom + Math.round(controlsH * 0.46f);
        int halfH = Math.max(dp(activity, 54), Math.round(controlsH * 0.34f));
        int top = Math.max(pvRect.bottom + dp(activity, 12), cy - halfH);
        int bottom = Math.min(safeBottom - dp(activity, 32), cy + halfH);
        if (bottom <= top) return null;

        return new Rect(cx - halfW, top, cx + halfW, bottom);
    }

    @SuppressWarnings("deprecation")
    private static Rect findShutterViaAccessibility(
        ViewGroup root,
        Rect pvRect,
        Rect contentRect,
        Activity activity
    ) {
        if (Build.VERSION.SDK_INT < 18) return null;
        int minSize = dp(activity, 44);
        int maxSize = dp(activity, 136);
        int maxSquish = dp(activity, 26);
        int maxCenterOffset = dp(activity, 44);
        int pvCenterX = pvRect.centerX();

        Rect bestRect = null;
        int bestArea = 0;

        Deque<View> viewQueue = new ArrayDeque<>();
        viewQueue.add(root);
        int visitedViews = 0;

        while (!viewQueue.isEmpty() && visitedViews < 120) {
            View v = viewQueue.poll();
            if (v == null || !v.isShown()) continue;
            visitedViews++;

            if (v instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) v;
                for (int i = 0; i < vg.getChildCount(); i++) {
                    viewQueue.add(vg.getChildAt(i));
                }
            }

            try {
                AccessibilityNodeProvider provider = v.getAccessibilityNodeProvider();
                if (provider == null) continue;
                AccessibilityNodeInfo host = provider.createAccessibilityNodeInfo(-1);
                if (host == null) continue;

                Deque<AccessibilityNodeInfo> nodeQueue = new ArrayDeque<>();
                nodeQueue.add(host);
                int visitedNodes = 0;
                Rect r = new Rect();

                while (!nodeQueue.isEmpty() && visitedNodes < 320) {
                    AccessibilityNodeInfo node = nodeQueue.poll();
                    if (node == null) continue;
                    visitedNodes++;
                    try {
                        if (node.isVisibleToUser() && node.isClickable()) {
                            node.getBoundsInScreen(r);
                            int w = r.width();
                            int h = r.height();
                            if (w >= minSize && w <= maxSize && h >= minSize && h <= maxSize
                                    && Math.abs(w - h) <= maxSquish
                                    && r.top >= pvRect.bottom - dp(activity, 16)
                                    && r.bottom <= contentRect.bottom
                                    && Math.abs(r.centerX() - pvCenterX) <= maxCenterOffset) {
                                int area = w * h;
                                if (area > bestArea) {
                                    bestArea = area;
                                    bestRect = new Rect(r);
                                }
                            }
                        }
                        int childCount = node.getChildCount();
                        for (int i = 0; i < childCount && visitedNodes + nodeQueue.size() < 320; i++) {
                            AccessibilityNodeInfo child = node.getChild(i);
                            if (child != null) nodeQueue.add(child);
                        }
                    } finally {
                        node.recycle();
                    }
                }
                while (!nodeQueue.isEmpty()) {
                    AccessibilityNodeInfo rem = nodeQueue.poll();
                    if (rem != null) rem.recycle();
                }
            } catch (Throwable ignored) {
            }
        }
        return bestRect;
    }

    private static final class WindowCallbackHandler implements InvocationHandler {
        private final WeakReference<Activity> activityRef;
        private final Window.Callback delegate;

        WindowCallbackHandler(Activity activity, Window.Callback delegate) {
            this.activityRef = new WeakReference<>(activity);
            this.delegate = delegate;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            String name = method.getName();
            if ("equals".equals(name) && args != null && args.length == 1) {
                return proxy == args[0];
            }
            if ("hashCode".equals(name) && (args == null || args.length == 0)) {
                return System.identityHashCode(proxy);
            }
            if ("toString".equals(name) && (args == null || args.length == 0)) {
                return "AquaWindowCallback(" + delegate + ")";
            }
            if ("dispatchTouchEvent".equals(name) && args != null && args.length == 1
                    && args[0] instanceof MotionEvent) {
                Activity act = activityRef.get();
                if (act != null && handleDispatchTouchEvent(act, (MotionEvent) args[0])) {
                    return Boolean.TRUE;
                }
            }
            try {
                return method.invoke(delegate, args);
            } catch (InvocationTargetException e) {
                Throwable target = e.getTargetException();
                if (target != null) throw target;
                throw e;
            }
        }
    }

    private static void showDevelopingOverlay(Activity activity, Session s) {
        List<Bitmap> rawFrames = new ArrayList<>(s.frames);
        s.frames.clear();
        if (rawFrames.isEmpty()) {
            cancelSession(activity);
            Toast.makeText(activity, "Không chụp được khung hình nào", Toast.LENGTH_SHORT).show();
            return;
        }

        s.overlay.removeAllViews();

        // Blurred developing backdrop from first frame
        Bitmap first = rawFrames.get(0);
        Bitmap tiny = Bitmap.createScaledBitmap(first, 20, 20, true);
        Bitmap blurred = Bitmap.createScaledBitmap(tiny, 360, 360, true);
        if (tiny != first && !tiny.isRecycled()) tiny.recycle();

        ImageView blurBg = new ImageView(activity);
        blurBg.setScaleType(ImageView.ScaleType.CENTER_CROP);
        blurBg.setImageBitmap(blurred);
        blurBg.setAlpha(0.95f);
        s.overlay.addView(blurBg, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        View scrim = new View(activity);
        scrim.setBackgroundColor(0x33000000);
        s.overlay.addView(scrim, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        TextView pill = new TextView(activity);
        pill.setText("✨ ĐANG RỬA ẢNH");
        pill.setTextColor(0xFFF5F5F7);
        pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        pill.setTypeface(Typeface.DEFAULT_BOLD);
        pill.setPadding(dp(activity, 16), dp(activity, 8), dp(activity, 16), dp(activity, 8));
        GradientDrawable pillBg = new GradientDrawable();
        pillBg.setColor(0xAA242428);
        pillBg.setCornerRadius(dp(activity, 999));
        pillBg.setStroke(1, 0x44FFFFFF);
        pill.setBackground(pillBg);

        FrameLayout.LayoutParams pLp = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pLp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        pLp.bottomMargin = dp(activity, 24);
        s.overlay.addView(pill, pLp);

        new Thread(() -> {
            long startMs = System.currentTimeMillis();
            List<Bitmap> graded = new ArrayList<>(rawFrames.size());
            for (Bitmap raw : rawFrames) {
                if (raw == null || raw.isRecycled() || raw.getWidth() <= 0 || raw.getHeight() <= 0) {
                    continue;
                }
                // TextureView.getBitmap() and PixelCopy read pre-RenderEffect frames,
                // so always apply the active FilmStyle recipe when developing.
                Bitmap g = LocketFilmStyle.applyFilterOnly(raw);
                if (g != null && !g.isRecycled()) {
                    graded.add(g);
                }
                if (g != raw && !raw.isRecycled()) raw.recycle();
            }
            Bitmap composed = graded.isEmpty() ? null : composePhotobooth(graded);
            long elapsed = System.currentTimeMillis() - startMs;
            long remaining = Math.max(0L, 650L - elapsed);
            MAIN.postDelayed(() -> {
                s.ended = true;
                if (activeSession == s) activeSession = null;
                shutterTouchActive = false;
                lastShutterRect = null;
                if (s.overlay.getParent() instanceof ViewGroup) {
                    ((ViewGroup) s.overlay.getParent()).removeView(s.overlay);
                }
                if (blurred != null && !blurred.isRecycled()) blurred.recycle();
                if (!activity.isFinishing() && !activity.isDestroyed()) {
                    LocketCameraHud.refreshHud(activity);
                    if (composed != null) {
                        showResultDialog(activity, graded, composed);
                        return;
                    }
                    Toast.makeText(activity, "Không xử lý được ảnh Photobooth", Toast.LENGTH_SHORT).show();
                }
                for (Bitmap b : graded) if (b != null && !b.isRecycled()) b.recycle();
                if (composed != null && !composed.isRecycled()) composed.recycle();
            }, remaining);
        }, "AquaPhotoboothDevelop").start();
    }

    private static Bitmap grabPreviewBitmap(ViewGroup previewView) {
        if (previewView == null || !previewView.isAttachedToWindow()) return null;
        int pvW = previewView.getWidth();
        int pvH = previewView.getHeight();

        // Priority 1: CameraX PreviewView.getBitmap() applies PreviewTransformation's exact
        // rotation, mirror, scale, and aspect crop so the photo matches the viewfinder 1:1.
        try {
            Object res = previewView.getClass().getMethod("getBitmap").invoke(previewView);
            if (res instanceof Bitmap) {
                Bitmap bmp = (Bitmap) res;
                if (!bmp.isRecycled() && bmp.getWidth() > 0 && bmp.getHeight() > 0) {
                    return bmp;
                }
            }
        } catch (Throwable ignored) {
        }

        // Priority 2: TextureView with BOTH its texture transform matrix AND its View matrix
        // (scaleX/scaleY/translation) relative to PreviewView so 4:3 / 16:9 buffers never stretch.
        try {
            TextureView tv = findTextureView(previewView);
            if (tv != null && tv.isAttachedToWindow() && tv.isAvailable()
                    && tv.getWidth() > 0 && tv.getHeight() > 0) {
                Bitmap raw = tv.getBitmap();
                if (raw != null && !raw.isRecycled() && raw.getWidth() > 0 && raw.getHeight() > 0) {
                    return applyViewTransformToPreview(raw, tv, previewView, pvW, pvH, true);
                }
            }
        } catch (Throwable ignored) {
        }

        // Priority 3: SurfaceView via PixelCopy + View matrix transform relative to PreviewView.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            try {
                SurfaceView sv = findSurfaceView(previewView);
                if (sv != null && sv.isAttachedToWindow()
                        && sv.getWidth() > 0 && sv.getHeight() > 0) {
                    SurfaceHolder holder = sv.getHolder();
                    Surface surface = holder != null ? holder.getSurface() : null;
                    if (surface != null && surface.isValid()) {
                        Bitmap copy = grabSurfaceViewBitmap(sv);
                        if (copy != null && !copy.isRecycled()) {
                            return applyViewTransformToPreview(copy, sv, previewView, pvW, pvH, false);
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    /**
     * Replays the exact TextureView/View transform matrix used by CameraX PreviewView onto a
     * bitmap sized to PreviewView (pvW x pvH). Prevents horizontal/vertical stretching ("bị béo")
     * caused by TextureView.getBitmap() / PixelCopy ignoring setTransform() and scaleX/scaleY.
     */
    private static Bitmap applyViewTransformToPreview(
        Bitmap raw,
        View childView,
        ViewGroup previewView,
        int pvW,
        int pvH,
        boolean includeTextureTransform
    ) {
        int outW = pvW > 0 ? pvW : raw.getWidth();
        int outH = pvH > 0 ? pvH : raw.getHeight();
        if (outW <= 0 || outH <= 0) return raw;

        Matrix combined = new Matrix();
        if (includeTextureTransform && childView instanceof TextureView) {
            ((TextureView) childView).getTransform(combined);
        }

        float offsetX = 0f;
        float offsetY = 0f;
        View cur = childView;
        while (cur != null && cur != previewView) {
            Matrix vm = cur.getMatrix();
            if (vm != null && !vm.isIdentity()) {
                combined.postConcat(vm);
            }
            offsetX += cur.getLeft();
            offsetY += cur.getTop();
            ViewParent parent = cur.getParent();
            cur = (parent instanceof View) ? (View) parent : null;
        }
        if (offsetX != 0f || offsetY != 0f) {
            combined.postTranslate(offsetX, offsetY);
        }

        if (combined.isIdentity() && raw.getWidth() == outW && raw.getHeight() == outH) {
            return raw;
        }

        // Guard against an unexpected off-screen transform before committing.
        RectF mapped = new RectF(0f, 0f, raw.getWidth(), raw.getHeight());
        combined.mapRect(mapped);
        RectF viewport = new RectF(0f, 0f, outW, outH);
        if (!RectF.intersects(mapped, viewport)) {
            return raw;
        }

        Bitmap transformed = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(transformed);
        canvas.drawColor(Color.BLACK);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        canvas.drawBitmap(raw, combined, paint);
        if (!raw.isRecycled()) {
            raw.recycle();
        }
        return transformed;
    }

    private static Bitmap grabSurfaceViewBitmap(SurfaceView sv) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return null;
        int w = sv.getWidth();
        int h = sv.getHeight();
        if (w <= 0 || h <= 0 || !sv.isAttachedToWindow()) return null;
        final Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        final java.util.concurrent.CountDownLatch latch = new java.util.concurrent.CountDownLatch(1);
        final int[] resultCode = { -1 };
        HandlerThread ht = new HandlerThread("AquaPixelCopy");
        ht.start();
        boolean completed = false;
        try {
            PixelCopy.request(sv, bmp, copyResult -> {
                resultCode[0] = copyResult;
                latch.countDown();
            }, new Handler(ht.getLooper()));
            completed = latch.await(500L, java.util.concurrent.TimeUnit.MILLISECONDS);
        } catch (Throwable ignored) {
        } finally {
            ht.quitSafely();
        }
        if (completed && resultCode[0] == PixelCopy.SUCCESS) {
            return bmp;
        }
        if (completed && !bmp.isRecycled()) {
            bmp.recycle();
        }
        return null;
    }

    private static SurfaceView findSurfaceView(ViewGroup root) {
        for (int i = root.getChildCount() - 1; i >= 0; i--) {
            View child = root.getChildAt(i);
            if (child instanceof SurfaceView && child.getVisibility() == View.VISIBLE) {
                return (SurfaceView) child;
            } else if (child instanceof ViewGroup) {
                SurfaceView nested = findSurfaceView((ViewGroup) child);
                if (nested != null) return nested;
            }
        }
        return null;
    }

    private static TextureView findTextureView(ViewGroup root) {
        TextureView fallback = null;
        for (int i = root.getChildCount() - 1; i >= 0; i--) {
            View child = root.getChildAt(i);
            if (child instanceof TextureView && child.getVisibility() == View.VISIBLE) {
                TextureView tv = (TextureView) child;
                if (tv.isAvailable()) return tv;
                fallback = tv;
            } else if (child instanceof ViewGroup) {
                TextureView nested = findTextureView((ViewGroup) child);
                if (nested != null) {
                    if (nested.isAvailable()) return nested;
                    if (fallback == null) fallback = nested;
                }
            }
        }
        return fallback;
    }

    static Bitmap composePhotobooth(List<Bitmap> frames) {
        if (frames == null || frames.isEmpty()) return null;
        String savedThemeId = LocketSettings.getPhotoboothFrameColor();
        if (LocketElingoFrames.isElingoId(savedThemeId)) {
            Bitmap elingoOut = LocketElingoFrames.composePhotobooth(
                LocketSettings.getAppContext(), savedThemeId, frames);
            if (elingoOut != null) {
                return elingoOut;
            }
        }
        int count = frames.size();
        // layoutMode: 0=auto, 1=strip(vertical 1 col), 2=grid(2 cols), 3=asym3(2 left + 1 tall right), 4=side-by-side(2 cols wide)
        int layoutMode = LocketSettings.getPhotoboothLayout();
        boolean isAsym3 = (count == 3 && layoutMode == 3);
        boolean isSideBySide2 = (count == 2 && layoutMode == 4);
        boolean useGrid = isAsym3 || isSideBySide2 || layoutMode == 2
            || (layoutMode == 0 && (count == 4 || count == 6));

        int cols = useGrid ? 2 : 1;
        int rows = isAsym3 ? 2 : (int) Math.ceil(count / (double) cols);

        FrameTheme theme = themeFor(LocketSettings.getPhotoboothFrameColor());
        String tid = theme.id;
        boolean isFilm35 = "film35".equals(tid);
        boolean isNewspaper = "newspaper".equals(tid) || "lidi_news".equals(tid);
        boolean isReceipt = "receipt".equals(tid);
        boolean isSpotify = "spotify".equals(tid) || "cd_music".equals(tid);
        boolean isLocketUi = "locket_ui".equals(tid);
        boolean isLocketVn = "locket_vn_gold".equals(tid) || "locket_vn_v3".equals(tid);
        boolean isLoopy = "loopy_pb".equals(tid);
        boolean isLife4Cut = "life4cut".equals(tid) || "haru_film".equals(tid);
        boolean isMacOs = "macos_y2k".equals(tid);
        boolean isStaffId = "staff_id".equals(tid);
        boolean isInstagram = "instagram".equals(tid);
        boolean roundedCells = isLocketUi || isLocketVn || isLife4Cut || "coquette".equals(tid)
            || "butter".equals(tid) || "matcha".equals(tid) || isSpotify
            || isMacOs || isStaffId || "doodle".equals(tid) || "love_letter".equals(tid)
            || "hello_kitty_pb".equals(tid) || "my_melody_pb".equals(tid)
            || "cinnamoroll_pb".equals(tid) || "denim_ocean".equals(tid)
            || "wedding_couple".equals(tid) || "dom_dom_pb".equals(tid);

        int cellW = isSideBySide2 ? 500 : (count == 2 && !useGrid ? 920 : 540);
        int cellH = isSideBySide2 ? 760 : (count == 2 && !useGrid ? 450 : 540);
        int sidePad = isFilm35 ? 68 : (isLocketVn ? 44 : (isReceipt ? 42 : 36));
        int topPad = (isNewspaper || isStaffId) ? 116
            : ((isReceipt || isMacOs || isInstagram || isLocketVn) ? 92 : 42);
        int gap = (isLocketUi || isLocketVn) ? 24 : 20;
        int footerH = isSpotify ? 156 : (isReceipt ? 132 : (isLife4Cut || isLocketUi || isStaffId || isLocketVn ? 108 : 88));
        int bottomPad = isReceipt ? 28 : 30;

        int outW = sidePad * 2 + cols * cellW + (cols - 1) * gap;
        int outH = topPad + rows * cellH + (rows - 1) * gap + footerH + bottomPad;

        Bitmap out = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(out);
        canvas.drawColor(theme.bgColor);

        // Background patterns & top/side ornaments
        drawFrameDecorations(canvas, outW, outH, topPad, footerH, theme);

        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(
            isLocketVn ? 8f : ("gingham".equals(tid) || "my_melody_pb".equals(tid) ? 10f : (isLife4Cut ? 6f : 4f)));
        borderPaint.setColor(
            ("gingham".equals(tid) || "my_melody_pb".equals(tid) || "hello_kitty_pb".equals(tid)
                || "cinnamoroll_pb".equals(tid)) ? 0xFFFFFFFF : theme.accentColor);

        float cellRadius = (isLocketUi || isLocketVn) ? 46f : (roundedCells ? 24f : 0f);

        for (int i = 0; i < count; i++) {
            int left;
            int top;
            int w;
            int h;
            if (isAsym3) {
                if (i == 0) {
                    left = sidePad;
                    top = topPad;
                    w = cellW;
                    h = cellH;
                } else if (i == 1) {
                    left = sidePad;
                    top = topPad + cellH + gap;
                    w = cellW;
                    h = cellH;
                } else {
                    left = sidePad + cellW + gap;
                    top = topPad;
                    w = cellW;
                    h = cellH * 2 + gap;
                }
            } else {
                int r = i / cols;
                int c = i % cols;
                left = sidePad + c * (cellW + gap);
                top = topPad + r * (cellH + gap);
                w = cellW;
                h = cellH;
            }

            Bitmap src = frames.get(i);
            if (src == null || src.isRecycled() || src.getWidth() <= 0 || src.getHeight() <= 0) {
                continue;
            }
            float dstAspect = (float) w / h;
            float srcAspect = (float) src.getWidth() / src.getHeight();
            int sx;
            int sy;
            int sw;
            int sh;
            if (srcAspect > dstAspect) {
                sh = src.getHeight();
                sw = Math.max(1, Math.round(sh * dstAspect));
                sx = (src.getWidth() - sw) / 2;
                sy = 0;
            } else {
                sw = src.getWidth();
                sh = Math.max(1, Math.round(sw / dstAspect));
                sx = 0;
                sy = (src.getHeight() - sh) / 2;
            }
            Rect srcRect = new Rect(sx, sy, sx + sw, sy + sh);
            RectF dstRect = new RectF(left, top, left + w, top + h);

            if (isLoopy) {
                Path shape = buildLoopySlotPath(dstRect, i);
                int save = canvas.save();
                canvas.clipPath(shape);
                canvas.drawBitmap(src, srcRect, dstRect, p);
                canvas.restoreToCount(save);
                borderPaint.setColor(0xFFFFFFFF);
                borderPaint.setStrokeWidth(8f);
                canvas.drawPath(shape, borderPaint);
            } else if (cellRadius > 0f) {
                int save = canvas.save();
                Path clip = new Path();
                clip.addRoundRect(dstRect, cellRadius, cellRadius, Path.Direction.CW);
                canvas.clipPath(clip);
                canvas.drawBitmap(src, srcRect, dstRect, p);
                canvas.restoreToCount(save);
                canvas.drawRoundRect(dstRect, cellRadius, cellRadius, borderPaint);
            } else {
                canvas.drawBitmap(src, srcRect, dstRect, p);
                canvas.drawRect(dstRect, borderPaint);
            }

            if ("kraft".equals(tid)) {
                drawMaskingTape(canvas, left, top, w, h);
            }
        }

        // Center golden heart emblem overlay for Locket.vn 4-grid / 3-grid
        if (isLocketVn && count >= 3) {
            float cx = outW / 2f;
            float cy = topPad + (rows * cellH + (rows - 1) * gap) / 2f;
            Paint badgeBg = new Paint(Paint.ANTI_ALIAS_FLAG);
            badgeBg.setColor(0xFF1F1908);
            canvas.drawCircle(cx, cy, 46f, badgeBg);
            Paint badgeRing = new Paint(Paint.ANTI_ALIAS_FLAG);
            badgeRing.setStyle(Paint.Style.STROKE);
            badgeRing.setStrokeWidth(5f);
            badgeRing.setColor(0xFFFFD84D);
            canvas.drawCircle(cx, cy, 46f, badgeRing);
            Paint heartP = new Paint(Paint.ANTI_ALIAS_FLAG);
            heartP.setColor(0xFFFFC412);
            heartP.setTextAlign(Paint.Align.CENTER);
            heartP.setTextSize(48f);
            canvas.drawText("♥", cx, cy + 17f, heartP);
        }

        drawFrameFooter(canvas, outW, outH, footerH, bottomPad, theme);
        return out;
    }

    private static Path buildLoopySlotPath(RectF r, int index) {
        Path path = new Path();
        int mode = index % 4;
        if (mode == 0) {
            // Pill / rounded cloud silhouette
            float rad = Math.min(r.width(), r.height()) * 0.34f;
            path.addRoundRect(r, rad, rad, Path.Direction.CW);
        } else if (mode == 1) {
            // Soft rounded square
            float rad = Math.min(r.width(), r.height()) * 0.16f;
            path.addRoundRect(r, rad, rad, Path.Direction.CW);
        } else if (mode == 2) {
            // Cute heart silhouette
            float cx = r.centerX();
            float cy = r.centerY();
            float w = r.width() * 0.48f;
            float h = r.height() * 0.46f;
            path.moveTo(cx, cy + h * 0.92f);
            path.cubicTo(cx - w * 1.18f, cy + h * 0.22f, cx - w * 1.05f, cy - h * 0.88f, cx, cy - h * 0.30f);
            path.cubicTo(cx + w * 1.05f, cy - h * 0.88f, cx + w * 1.18f, cy + h * 0.22f, cx, cy + h * 0.92f);
            path.close();
        } else {
            // Cute oval / circle frame
            path.addOval(r, Path.Direction.CW);
        }
        return path;
    }

    private static void drawMaskingTape(Canvas canvas, int left, int top, int cellW, int cellH) {
        Paint tape = new Paint(Paint.ANTI_ALIAS_FLAG);
        tape.setColor(0xAAF5EAD6);
        int save = canvas.save();
        canvas.rotate(-22f, left + 22f, top + 6f);
        canvas.drawRect(left - 24f, top - 12f, left + 68f, top + 18f, tape);
        canvas.restoreToCount(save);

        int save2 = canvas.save();
        canvas.rotate(20f, left + cellW - 22f, top + cellH - 6f);
        canvas.drawRect(left + cellW - 68f, top + cellH - 18f, left + cellW + 24f, top + cellH + 12f, tape);
        canvas.restoreToCount(save2);
    }

    private static void drawFrameDecorations(
        Canvas canvas,
        int w,
        int h,
        int topPad,
        int footerH,
        FrameTheme theme
    ) {
        Paint deco = new Paint(Paint.ANTI_ALIAS_FLAG);
        String tid = theme.id;

        if ("locket_vn_gold".equals(tid) || "locket_vn_v3".equals(tid)) {
            int sq = 22;
            deco.setColor(0x66FFF4B8);
            for (int y = 0; y < 74; y += sq) {
                for (int x = 0; x < w; x += sq) {
                    if (((x / sq) + (y / sq)) % 2 == 0) {
                        canvas.drawRect(x, y, x + sq, y + sq, deco);
                    }
                }
            }
            for (int y = h - 82; y < h; y += sq) {
                for (int x = 0; x < w; x += sq) {
                    if (((x / sq) + (y / sq)) % 2 == 0) {
                        canvas.drawRect(x, y, x + sq, y + sq, deco);
                    }
                }
            }
            // Top Locket.vn golden pill
            float pw = 290f;
            RectF pill = new RectF(w / 2f - pw / 2f, 16f, w / 2f + pw / 2f, 70f);
            deco.setColor(0xFF1F1908);
            canvas.drawRoundRect(pill, 28f, 28f, deco);
            Paint hdr = new Paint(Paint.ANTI_ALIAS_FLAG);
            hdr.setColor(0xFFFFD84D);
            hdr.setTextAlign(Paint.Align.CENTER);
            hdr.setTypeface(Typeface.DEFAULT_BOLD);
            hdr.setTextSize(28f);
            canvas.drawText("locket_vn_v3".equals(tid) ? "♥  LOCKET v3" : "♥  Locket.vn", w / 2f, 52f, hdr);
            drawFourPointStar(canvas, 48f, 44f, 15f, 0xFFFFFFFF);
            drawFourPointStar(canvas, w - 48f, 44f, 15f, 0xFFFFFFFF);
            drawFourPointStar(canvas, 48f, h - 48f, 15f, 0xFFFFFFFF);
            drawFourPointStar(canvas, w - 48f, h - 48f, 15f, 0xFFFFFFFF);
            return;
        }

        if ("hello_kitty_pb".equals(tid)) {
            deco.setColor(0x99FFD6E8);
            for (int y = 26; y < h; y += 52) {
                for (int x = 26; x < w; x += 52) {
                    canvas.drawCircle(x, y, 7f, deco);
                }
            }
            drawRibbonBow(canvas, 58f, 24f, 22f, 0xFFEE2A4E);
            drawRibbonBow(canvas, w - 58f, 24f, 22f, 0xFFEE2A4E);
            drawRibbonBow(canvas, 58f, h - 52f, 22f, 0xFFEE2A4E);
            drawRibbonBow(canvas, w - 58f, h - 52f, 22f, 0xFFEE2A4E);
            return;
        }

        if ("loopy_pb".equals(tid)) {
            deco.setColor(0x66FFFFFF);
            for (int x = -h; x < w + h; x += 64) {
                deco.setStrokeWidth(18f);
                canvas.drawLine(x, 0, x + h, h, deco);
            }
            drawFourPointStar(canvas, 46f, 26f, 14f, 0xFFFFFFFF);
            drawFourPointStar(canvas, w - 46f, 26f, 14f, 0xFFFFFFFF);
            drawFourPointStar(canvas, 52f, h - 52f, 14f, 0xFFFFFFFF);
            drawFourPointStar(canvas, w - 52f, h - 52f, 14f, 0xFFFFFFFF);
            return;
        }

        if ("my_melody_pb".equals(tid)) {
            int tile = 36;
            Paint stripe = new Paint();
            stripe.setColor(0x55FF94C2);
            for (int x = 0; x < w; x += tile * 2) canvas.drawRect(x, 0, x + tile, h, stripe);
            for (int y = 0; y < h; y += tile * 2) canvas.drawRect(0, y, w, y + tile, stripe);
            drawRibbonBow(canvas, 60f, 22f, 20f, 0xFFFF5E9C);
            drawRibbonBow(canvas, w - 60f, 22f, 20f, 0xFFFF5E9C);
            drawRibbonBow(canvas, 64f, h - 54f, 20f, 0xFFFF5E9C);
            drawRibbonBow(canvas, w - 64f, h - 54f, 20f, 0xFFFF5E9C);
            return;
        }

        if ("cinnamoroll_pb".equals(tid)) {
            deco.setColor(0xEEFFFFFF);
            canvas.drawCircle(44f, 34f, 26f, deco);
            canvas.drawCircle(78f, 28f, 22f, deco);
            canvas.drawCircle(w - 44f, 34f, 26f, deco);
            canvas.drawCircle(w - 78f, 28f, 22f, deco);
            canvas.drawCircle(54f, h - 42f, 28f, deco);
            canvas.drawCircle(92f, h - 36f, 22f, deco);
            canvas.drawCircle(w - 54f, h - 42f, 28f, deco);
            canvas.drawCircle(w - 92f, h - 36f, 22f, deco);
            drawFourPointStar(canvas, w / 2f, 22f, 12f, 0xFFFFFFFF);
            return;
        }

        if ("denim_ocean".equals(tid)) {
            Paint stitch = new Paint(Paint.ANTI_ALIAS_FLAG);
            stitch.setStyle(Paint.Style.STROKE);
            stitch.setColor(0xDDE6C875);
            stitch.setStrokeWidth(4f);
            stitch.setPathEffect(new DashPathEffect(new float[]{14f, 10f}, 0f));
            canvas.drawRoundRect(new RectF(16, 16, w - 16, h - 16), 24, 24, stitch);
            drawFourPointStar(canvas, 48f, h - 50f, 15f, 0xFFEAF2FF);
            drawFourPointStar(canvas, w - 48f, h - 50f, 15f, 0xFFEAF2FF);
            return;
        }

        if ("wedding_couple".equals(tid)) {
            deco.setStyle(Paint.Style.STROKE);
            deco.setStrokeWidth(3f);
            deco.setColor(0xFFD8A0AC);
            canvas.drawRoundRect(new RectF(14, 14, w - 14, h - 14), 22, 22, deco);
            canvas.drawRoundRect(new RectF(22, 22, w - 22, h - 22), 18, 18, deco);
            drawRibbonBow(canvas, w / 2f, 22f, 18f, 0xFFD87A90);
            return;
        }

        if ("lidi_news".equals(tid)) {
            Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG);
            ink.setColor(0xFF181614);
            ink.setTextAlign(Paint.Align.CENTER);
            ink.setTypeface(Typeface.create(Typeface.SERIF, Typeface.BOLD));
            ink.setTextSize(38f);
            canvas.drawText("THE LIDI DAILY NEWS", w / 2f, 58f, ink);
            Paint rule = new Paint();
            rule.setColor(0xFF181614);
            rule.setStrokeWidth(4f);
            canvas.drawLine(36f, 82f, w - 36f, 82f, rule);
            rule.setStrokeWidth(1.5f);
            canvas.drawLine(36f, 88f, w - 36f, 88f, rule);
            return;
        }

        if ("dom_dom_pb".equals(tid)) {
            deco.setColor(0x55FFD166);
            int[] fx = {36, w - 42, 64, w - 58, 28, w - 30, w / 2};
            int[] fy = {26, 30, h - 54, h - 58, h / 2, h / 3, 20};
            for (int i = 0; i < fx.length; i++) {
                canvas.drawCircle(fx[i], fy[i], 14f, deco);
                deco.setColor(0xFFFFF2B0);
                canvas.drawCircle(fx[i], fy[i], 5f, deco);
                deco.setColor(0x55FFD166);
            }
            deco.setStyle(Paint.Style.STROKE);
            deco.setStrokeWidth(3f);
            deco.setColor(0xAAFFD166);
            canvas.drawRoundRect(new RectF(16, 16, w - 16, h - 16), 24, 24, deco);
            return;
        }

        if ("macos_y2k".equals(tid)) {
            deco.setColor(0xFFD5DAE5);
            canvas.drawRect(0, 0, w, 72, deco);
            deco.setColor(0xFFA5AAB6);
            canvas.drawRect(0, 70, w, 74, deco);
            int[] dots = {0xFFFF5F56, 0xFFFFBD2E, 0xFF27C93F};
            for (int i = 0; i < 3; i++) {
                deco.setColor(dots[i]);
                canvas.drawCircle(44f + i * 32f, 36f, 11f, deco);
            }
            Paint title = new Paint(Paint.ANTI_ALIAS_FLAG);
            title.setColor(0xFF373C48);
            title.setTextAlign(Paint.Align.CENTER);
            title.setTypeface(Typeface.DEFAULT_BOLD);
            title.setTextSize(24f);
            canvas.drawText("Locket_Photobooth.jpg", w / 2f, 45f, title);
            return;
        }

        if ("staff_id".equals(tid)) {
            deco.setColor(0xFF18264C);
            canvas.drawRect(0, 0, w, 96, deco);
            deco.setColor(0xFF0E162E);
            canvas.drawRoundRect(new RectF(w / 2f - 56f, 16f, w / 2f + 56f, 34f), 9f, 9f, deco);
            Paint hdr = new Paint(Paint.ANTI_ALIAS_FLAG);
            hdr.setColor(0xFFFFFFFF);
            hdr.setTextAlign(Paint.Align.CENTER);
            hdr.setTypeface(Typeface.DEFAULT_BOLD);
            hdr.setTextSize(28f);
            canvas.drawText("VIP STAFF PASS • LOCKET", w / 2f, 76f, hdr);
            return;
        }

        if ("instagram".equals(tid)) {
            deco.setColor(0xFFE1306C);
            canvas.drawCircle(54f, 46f, 20f, deco);
            deco.setColor(0xFFFFD2E0);
            canvas.drawCircle(54f, 46f, 16f, deco);
            Paint u = new Paint(Paint.ANTI_ALIAS_FLAG);
            u.setColor(0xFF18181B);
            u.setTypeface(Typeface.DEFAULT_BOLD);
            u.setTextSize(24f);
            canvas.drawText("locket.diary", 88f, 54f, u);
            deco.setColor(0xFFE4E4E7);
            canvas.drawRect(0, 78, w, 80, deco);
            return;
        }

        if ("love_letter".equals(tid)) {
            int step = 44;
            for (int i = 0, x = -20; x < w + 40; i++, x += step) {
                deco.setColor(i % 2 == 0 ? 0xFFDA4252 : 0xFF3E6CB6);
                canvas.drawRect(x, 0, x + 22, 16, deco);
                canvas.drawRect(x, h - 16, x + 22, h, deco);
            }
            return;
        }

        if ("haru_film".equals(tid)) {
            drawFourPointStar(canvas, 44f, 24f, 11f, 0xFFFFFFFF);
            drawFourPointStar(canvas, w - 44f, 24f, 11f, 0xFFFFFFFF);
            drawFourPointStar(canvas, 56f, h - 54f, 14f, 0xFFFFFFFF);
            drawFourPointStar(canvas, w - 56f, h - 54f, 14f, 0xFFFFFFFF);
            return;
        }

        if ("doodle".equals(tid)) {
            deco.setStyle(Paint.Style.STROKE);
            deco.setStrokeWidth(5f);
            deco.setColor(0xFFFF94B6);
            canvas.drawRoundRect(new RectF(14, 14, w - 14, h - 14), 26, 26, deco);
            drawDaisy(canvas, 42f, 22f, 11f);
            drawDaisy(canvas, w - 42f, 22f, 11f);
            drawFourPointStar(canvas, 48f, h - 54f, 13f, 0xFFFFD646);
            drawFourPointStar(canvas, w - 48f, h - 54f, 13f, 0xFF9EE0B0);
            return;
        }

        if ("gingham".equals(tid)) {
            int tile = 34;
            Paint stripe = new Paint();
            stripe.setColor(0x55F48FB1);
            for (int x = 0; x < w; x += tile * 2) {
                canvas.drawRect(x, 0, x + tile, h, stripe);
            }
            for (int y = 0; y < h; y += tile * 2) {
                canvas.drawRect(0, y, w, y + tile, stripe);
            }
            return;
        }

        if ("film35".equals(tid)) {
            deco.setColor(0xFFEDEDED);
            int holeW = 24;
            int holeH = 34;
            for (int y = 26; y < h - 30; y += 64) {
                canvas.drawRoundRect(new RectF(18, y, 18 + holeW, y + holeH), 6, 6, deco);
                canvas.drawRoundRect(new RectF(w - 18 - holeW, y, w - 18, y + holeH), 6, 6, deco);
            }
            return;
        }

        if ("coquette".equals(tid)) {
            // Soft scalloped / dotted lace frame
            deco.setColor(0x99F28AB2);
            for (int x = 22; x <= w - 22; x += 26) {
                canvas.drawCircle(x, 14, 5f, deco);
                canvas.drawCircle(x, h - 14, 5f, deco);
            }
            for (int y = 22; y <= h - 22; y += 26) {
                canvas.drawCircle(14, y, 5f, deco);
                canvas.drawCircle(w - 14, y, 5f, deco);
            }
            drawRibbonBow(canvas, 56f, 20f, 18f, 0xFFE75480);
            drawRibbonBow(canvas, w - 56f, 20f, 18f, 0xFFE75480);
            drawRibbonBow(canvas, 64f, h - 56f, 20f, 0xFFE75480);
            drawRibbonBow(canvas, w - 64f, h - 56f, 20f, 0xFFE75480);
            return;
        }

        if ("butter".equals(tid)) {
            deco.setStyle(Paint.Style.STROKE);
            deco.setStrokeWidth(5f);
            deco.setColor(0xFFE6B84C);
            canvas.drawRoundRect(new RectF(14, 14, w - 14, h - 14), 24, 24, deco);
            drawDaisy(canvas, 44f, 22f, 11f);
            drawDaisy(canvas, w - 44f, 22f, 11f);
            drawDaisy(canvas, 46f, h - 54f, 13f);
            drawDaisy(canvas, w - 46f, h - 54f, 13f);
            drawFourPointStar(canvas, w * 0.25f, h - 52f, 10f, 0xFFE69F00);
            drawFourPointStar(canvas, w * 0.75f, h - 52f, 10f, 0xFFE69F00);
            return;
        }

        if ("matcha".equals(tid)) {
            deco.setStyle(Paint.Style.STROKE);
            deco.setStrokeWidth(4f);
            deco.setColor(0xFF6B9362);
            canvas.drawRoundRect(new RectF(16, 16, w - 16, h - 16), 20, 20, deco);
            deco.setStyle(Paint.Style.FILL);
            deco.setColor(0xFF4F7A49);
            canvas.drawOval(new RectF(32, h - 66, 56, h - 48), deco);
            canvas.drawOval(new RectF(w - 56, h - 66, w - 32, h - 48), deco);
            return;
        }

        if ("y2k".equals(tid)) {
            deco.setStyle(Paint.Style.STROKE);
            deco.setStrokeWidth(5f);
            deco.setColor(0xFFD8D8F0);
            canvas.drawRoundRect(new RectF(12, 12, w - 12, h - 12), 26, 26, deco);
            drawFourPointStar(canvas, 48f, 24f, 14f, 0xFF7CE8FF);
            drawFourPointStar(canvas, w - 48f, 24f, 14f, 0xFFFF7AD9);
            drawFourPointStar(canvas, 56f, h - 56f, 16f, 0xFFFF7AD9);
            drawFourPointStar(canvas, w - 56f, h - 56f, 16f, 0xFF7CE8FF);
            drawFourPointStar(canvas, w / 2f, 18f, 10f, 0xFFFFFFFF);
            return;
        }

        if ("newspaper".equals(tid)) {
            Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG);
            ink.setColor(0xFF1C1917);
            ink.setTextAlign(Paint.Align.CENTER);
            ink.setTypeface(Typeface.create(Typeface.SERIF, Typeface.BOLD));
            ink.setTextSize(38f);
            canvas.drawText("THE LOCKET TIMES", w / 2f, 58f, ink);

            Paint sub = new Paint(Paint.ANTI_ALIAS_FLAG);
            sub.setColor(0xFF44403C);
            sub.setTextAlign(Paint.Align.CENTER);
            sub.setTypeface(Typeface.SERIF);
            sub.setTextSize(17f);
            String date = new SimpleDateFormat("EEEE, dd MMM yyyy", Locale.US)
                .format(new Date()).toUpperCase(Locale.US);
            canvas.drawText("VOL. 04   •   " + date + "   •   NO. 1", w / 2f, 84f, sub);

            Paint rule = new Paint();
            rule.setColor(0xFF1C1917);
            rule.setStrokeWidth(4f);
            canvas.drawLine(36f, 96f, w - 36f, 96f, rule);
            rule.setStrokeWidth(1.5f);
            canvas.drawLine(36f, 102f, w - 36f, 102f, rule);
            return;
        }

        if ("receipt".equals(tid)) {
            // Serrated thermal paper top & bottom zig-zag
            Paint notch = new Paint(Paint.ANTI_ALIAS_FLAG);
            notch.setColor(0xFF0B0B0D);
            int step = 24;
            for (int x = 0; x < w; x += step) {
                Path topTri = new Path();
                topTri.moveTo(x, 0);
                topTri.lineTo(x + step / 2f, 12);
                topTri.lineTo(x + step, 0);
                topTri.close();
                canvas.drawPath(topTri, notch);

                Path botTri = new Path();
                botTri.moveTo(x, h);
                botTri.lineTo(x + step / 2f, h - 12);
                botTri.lineTo(x + step, h);
                botTri.close();
                canvas.drawPath(botTri, notch);
            }
            Paint mono = new Paint(Paint.ANTI_ALIAS_FLAG);
            mono.setColor(0xFF18181B);
            mono.setTypeface(Typeface.MONOSPACE);
            mono.setTextAlign(Paint.Align.CENTER);
            mono.setTextSize(26f);
            mono.setFakeBoldText(true);
            canvas.drawText("★ LOCKET PHOTO STUDIO ★", w / 2f, 52f, mono);

            Paint dash = new Paint(Paint.ANTI_ALIAS_FLAG);
            dash.setColor(0xFF52525B);
            dash.setStyle(Paint.Style.STROKE);
            dash.setStrokeWidth(2.5f);
            dash.setPathEffect(new DashPathEffect(new float[]{12f, 8f}, 0f));
            canvas.drawLine(42f, 72f, w - 42f, 72f, dash);
            return;
        }

        if ("tet".equals(tid)) {
            deco.setStyle(Paint.Style.STROKE);
            deco.setStrokeWidth(6f);
            deco.setColor(0xFFFFD166);
            canvas.drawRoundRect(new RectF(12, 12, w - 12, h - 12), 20, 20, deco);
            deco.setStrokeWidth(2f);
            canvas.drawRoundRect(new RectF(22, 22, w - 22, h - 22), 14, 14, deco);
            drawDaisy(canvas, 44f, 44f, 12f);
            drawDaisy(canvas, w - 44f, 44f, 12f);
            drawDaisy(canvas, 50f, h - 56f, 14f);
            drawDaisy(canvas, w - 50f, h - 56f, 14f);
            return;
        }

        if ("noel".equals(tid) || "winter".equals(tid)) {
            deco.setColor(0xCCFFFFFF);
            int[] xs = {22, w - 24, w / 4, w * 3 / 4, 30, w - 30, w / 2};
            int[] ys = {18, 22, h - 18, h - 22, h / 2, h / 3, h - 72};
            for (int i = 0; i < xs.length; i++) {
                canvas.drawCircle(xs[i], ys[i], 5f + (i % 3) * 2f, deco);
            }
            deco.setStyle(Paint.Style.STROKE);
            deco.setStrokeWidth(6f);
            deco.setColor(theme.accentColor);
            canvas.drawRoundRect(new RectF(12, 12, w - 12, h - 12), 18, 18, deco);
        } else if ("birthday".equals(tid) || "pastel".equals(tid)) {
            int[] colors = {0xFFFF6B8B, 0xFFFFC75F, 0xFF845EC2, 0xFF4D96FF, 0xFF6BCB77};
            for (int i = 0; i < 16; i++) {
                deco.setColor(colors[i % colors.length]);
                float cx = (i % 2 == 0) ? 16f : (w - 16f);
                float cy = 32f + (i * (h - 64f) / 16f);
                canvas.drawCircle(cx, cy, 7f, deco);
            }
        } else if ("gold".equals(tid)) {
            deco.setStyle(Paint.Style.STROKE);
            deco.setStrokeWidth(6f);
            deco.setColor(theme.accentColor);
            canvas.drawRoundRect(new RectF(12, 12, w - 12, h - 12), 18, 18, deco);
        }
    }

    private static void drawFrameFooter(
        Canvas canvas,
        int outW,
        int outH,
        int footerH,
        int bottomPad,
        FrameTheme theme
    ) {
        String tid = theme.id;
        String date = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(new Date());
        float footerTop = outH - footerH - bottomPad;

        if ("spotify".equals(tid)) {
            Paint tp = new Paint(Paint.ANTI_ALIAS_FLAG);
            tp.setColor(0xFFFFFFFF);
            tp.setTextSize(28f);
            tp.setTypeface(Typeface.DEFAULT_BOLD);
            canvas.drawText("Our Moment", 42f, footerTop + 44f, tp);

            Paint sub = new Paint(Paint.ANTI_ALIAS_FLAG);
            sub.setColor(0xFFB3B3B3);
            sub.setTextSize(20f);
            canvas.drawText("Locket • " + date, 42f, footerTop + 72f, sub);

            // Spotify green heart on right
            Paint heart = new Paint(Paint.ANTI_ALIAS_FLAG);
            heart.setColor(0xFF1DB954);
            heart.setTextSize(30f);
            heart.setTextAlign(Paint.Align.RIGHT);
            canvas.drawText("♥", outW - 42f, footerTop + 56f, heart);

            // Progress bar
            Paint barBg = new Paint(Paint.ANTI_ALIAS_FLAG);
            barBg.setColor(0xFF3E3E3E);
            float barY = footerTop + 98f;
            canvas.drawRoundRect(new RectF(42f, barY, outW - 42f, barY + 6f), 3f, 3f, barBg);
            Paint barFg = new Paint(Paint.ANTI_ALIAS_FLAG);
            barFg.setColor(0xFFFFFFFF);
            float progX = 42f + (outW - 84f) * 0.62f;
            canvas.drawRoundRect(new RectF(42f, barY, progX, barY + 6f), 3f, 3f, barFg);
            canvas.drawCircle(progX, barY + 3f, 8f, barFg);

            // Play/prev/next controls
            Paint ctrl = new Paint(Paint.ANTI_ALIAS_FLAG);
            ctrl.setColor(0xFFFFFFFF);
            ctrl.setTextSize(26f);
            ctrl.setTextAlign(Paint.Align.CENTER);
            canvas.drawText("⏮      ⏯      ⏭", outW / 2f, footerTop + 144f, ctrl);
            return;
        }

        if ("receipt".equals(tid)) {
            Paint dash = new Paint(Paint.ANTI_ALIAS_FLAG);
            dash.setColor(0xFF52525B);
            dash.setStyle(Paint.Style.STROKE);
            dash.setStrokeWidth(2.5f);
            dash.setPathEffect(new DashPathEffect(new float[]{12f, 8f}, 0f));
            canvas.drawLine(42f, footerTop + 18f, outW - 42f, footerTop + 18f, dash);

            Paint mono = new Paint(Paint.ANTI_ALIAS_FLAG);
            mono.setColor(0xFF18181B);
            mono.setTypeface(Typeface.MONOSPACE);
            mono.setTextSize(20f);
            canvas.drawText("DATE: " + date, 44f, footerTop + 50f, mono);
            mono.setTextAlign(Paint.Align.RIGHT);
            canvas.drawText("TOTAL: 100% CUTE", outW - 44f, footerTop + 50f, mono);

            drawMiniBarcode(canvas, outW / 2f - 110f, footerTop + 68f, 220f, 38f, 0xFF18181B);
            return;
        }

        if ("locket_ui".equals(tid)) {
            Paint pillBg = new Paint(Paint.ANTI_ALIAS_FLAG);
            pillBg.setColor(0xFF26262B);
            float pillW = Math.min(outW - 80f, 360f);
            float cx = outW / 2f;
            RectF pill = new RectF(cx - pillW / 2f, footerTop + 28f, cx + pillW / 2f, footerTop + 82f);
            canvas.drawRoundRect(pill, 28f, 28f, pillBg);

            Paint pillStroke = new Paint(Paint.ANTI_ALIAS_FLAG);
            pillStroke.setStyle(Paint.Style.STROKE);
            pillStroke.setStrokeWidth(2.5f);
            pillStroke.setColor(0x66FFB000);
            canvas.drawRoundRect(pill, 28f, 28f, pillStroke);

            Paint tp = new Paint(Paint.ANTI_ALIAS_FLAG);
            tp.setColor(0xFFFFD166);
            tp.setTextSize(24f);
            tp.setTypeface(Typeface.DEFAULT_BOLD);
            tp.setTextAlign(Paint.Align.CENTER);
            canvas.drawText("💛  " + date + "  •  LOCKET", cx, footerTop + 63f, tp);
            return;
        }

        if ("life4cut".equals(tid)) {
            Paint tp = new Paint(Paint.ANTI_ALIAS_FLAG);
            tp.setColor(0xFFFFFFFF);
            tp.setTextSize(30f);
            tp.setTypeface(Typeface.DEFAULT_BOLD);
            tp.setTextAlign(Paint.Align.CENTER);
            canvas.drawText("LIFE4CUT  •  " + date, outW / 2f, footerTop + 48f, tp);
            drawMiniBarcode(canvas, outW / 2f - 80f, footerTop + 62f, 160f, 26f, 0xCCFFFFFF);
            return;
        }

        Paint tp = new Paint(Paint.ANTI_ALIAS_FLAG);
        tp.setColor(theme.textColor);
        tp.setTextSize(28f);
        tp.setTypeface("newspaper".equals(tid)
            ? Typeface.create(Typeface.SERIF, Typeface.BOLD)
            : Typeface.DEFAULT_BOLD);
        tp.setTextAlign(Paint.Align.CENTER);
        canvas.drawText(date + "  •  " + theme.footerTag, outW / 2f, outH - 36f, tp);
    }

    private static void drawRibbonBow(Canvas canvas, float cx, float cy, float size, int color) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color);
        Path leftLoop = new Path();
        leftLoop.moveTo(cx, cy);
        leftLoop.cubicTo(cx - size * 1.1f, cy - size * 0.9f, cx - size * 1.2f, cy + size * 0.7f, cx, cy);
        Path rightLoop = new Path();
        rightLoop.moveTo(cx, cy);
        rightLoop.cubicTo(cx + size * 1.1f, cy - size * 0.9f, cx + size * 1.2f, cy + size * 0.7f, cx, cy);
        canvas.drawPath(leftLoop, p);
        canvas.drawPath(rightLoop, p);
        p.setStrokeWidth(size * 0.22f);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        canvas.drawLine(cx, cy, cx - size * 0.55f, cy + size * 0.85f, p);
        canvas.drawLine(cx, cy, cx + size * 0.55f, cy + size * 0.85f, p);
        p.setStyle(Paint.Style.FILL);
        canvas.drawCircle(cx, cy, size * 0.24f, p);
    }

    private static void drawDaisy(Canvas canvas, float cx, float cy, float r) {
        Paint petal = new Paint(Paint.ANTI_ALIAS_FLAG);
        petal.setColor(0xFFFFFFFF);
        for (int i = 0; i < 6; i++) {
            double rad = Math.toRadians(i * 60.0);
            float px = cx + (float) Math.cos(rad) * r * 0.78f;
            float py = cy + (float) Math.sin(rad) * r * 0.78f;
            canvas.drawCircle(px, py, r * 0.45f, petal);
        }
        petal.setColor(0xFFFFC300);
        canvas.drawCircle(cx, cy, r * 0.42f, petal);
    }

    private static void drawFourPointStar(Canvas canvas, float cx, float cy, float r, int color) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color);
        Path star = new Path();
        float inner = r * 0.26f;
        star.moveTo(cx, cy - r);
        star.lineTo(cx + inner, cy - inner);
        star.lineTo(cx + r, cy);
        star.lineTo(cx + inner, cy + inner);
        star.lineTo(cx, cy + r);
        star.lineTo(cx - inner, cy + inner);
        star.lineTo(cx - r, cy);
        star.lineTo(cx - inner, cy - inner);
        star.close();
        canvas.drawPath(star, p);
    }

    private static void drawMiniBarcode(
        Canvas canvas,
        float x,
        float y,
        float w,
        float h,
        int color
    ) {
        Paint bar = new Paint();
        bar.setColor(color);
        int[] weights = {2, 1, 3, 1, 2, 2, 1, 3, 2, 1, 1, 3, 2, 1, 2, 3, 1, 2, 1, 2};
        float total = 0f;
        for (int wt : weights) total += wt + 1.2f;
        float unit = w / total;
        float cur = x;
        for (int wt : weights) {
            float bw = wt * unit;
            canvas.drawRect(cur, y, cur + bw, y + h, bar);
            cur += bw + 1.2f * unit;
        }
    }

    private static void showResultDialog(Activity activity, List<Bitmap> shots, Bitmap initialComposed) {
        Dialog dialog = new Dialog(activity, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        final Bitmap[] currentRef = {initialComposed};

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFF0B0B0D);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(dp(activity, 18), dp(activity, 28), dp(activity, 18), dp(activity, 24));

        // Top bar: title + Strip/Grid layout toggle
        LinearLayout topBar = new LinearLayout(activity);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = new TextView(activity);
        title.setText("Photobooth • " + shots.size() + " ảnh");
        title.setTextColor(0xFFF5F5F7);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        topBar.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView layoutToggle = chipButton(activity,
            LocketSettings.getPhotoboothLayout() == 1 ? "Bố cục: Dải dọc" : "Bố cục: Lưới", false);
        topBar.addView(layoutToggle);
        root.addView(topBar, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Main preview image
        ImageView preview = new ImageView(activity);
        preview.setImageBitmap(currentRef[0]);
        preview.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        pLp.topMargin = dp(activity, 14);
        pLp.bottomMargin = dp(activity, 14);
        root.addView(preview, pLp);

        // Live Frame Switcher strip (change frame without retaking!)
        android.widget.HorizontalScrollView frameScroll = new android.widget.HorizontalScrollView(activity);
        frameScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout frameRow = new LinearLayout(activity);
        frameRow.setOrientation(LinearLayout.HORIZONTAL);

        final int[] recomposeGen = {0};
        Runnable recompose = () -> {
            final int gen = ++recomposeGen[0];
            new Thread(() -> {
                Bitmap next = composePhotobooth(shots);
                MAIN.post(() -> {
                    if (!dialog.isShowing() || gen != recomposeGen[0]) {
                        if (next != null && !next.isRecycled()) next.recycle();
                        return;
                    }
                    if (next != null && !next.isRecycled()) {
                        Bitmap old = currentRef[0];
                        currentRef[0] = next;
                        preview.setImageBitmap(next);
                        if (old != null && !old.isRecycled()) old.recycle();
                    }
                });
            }, "AquaPhotoboothRecompose").start();
        };

        layoutToggle.setOnClickListener(v -> {
            int nextMode = LocketSettings.getPhotoboothLayout() == 1 ? 2 : 1;
            LocketSettings.setInt(LocketSettings.KEY_PHOTOBOOTH_LAYOUT, nextMode);
            layoutToggle.setText(nextMode == 1 ? "Bố cục: Dải dọc" : "Bố cục: Lưới");
            recompose.run();
        });

        final List<TextView> themePills = new ArrayList<>();
        String currentThemeId = LocketSettings.getPhotoboothFrameColor();
        layoutToggle.setVisibility(LocketElingoFrames.isElingoId(currentThemeId) ? View.GONE : View.VISIBLE);

        // Include matching shot-count Elingo WebP frames first so user can switch live!
        List<LocketElingoFrames.ElingoItem> matchingElingo = LocketElingoFrames.filter(activity, null, shots.size());
        for (LocketElingoFrames.ElingoItem item : matchingElingo) {
            TextView pill = chipButton(activity, "🖼 " + item.name, item.id.equals(currentThemeId));
            pill.setTag(item.id);
            themePills.add(pill);
            pill.setOnClickListener(v -> {
                LocketSettings.setString(LocketSettings.KEY_PHOTOBOOTH_FRAME_COLOR, item.id);
                layoutToggle.setVisibility(View.GONE);
                for (TextView other : themePills) {
                    styleChipButton(activity, other, item.id.equals(other.getTag()));
                }
                recompose.run();
            });
            LinearLayout.LayoutParams fp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            fp.rightMargin = dp(activity, 8);
            frameRow.addView(pill, fp);
        }

        for (FrameTheme theme : FRAME_THEMES) {
            TextView pill = chipButton(activity, theme.label,
                theme.id.equals(currentThemeId));
            pill.setTag(theme.id);
            themePills.add(pill);
            pill.setOnClickListener(v -> {
                LocketSettings.setString(LocketSettings.KEY_PHOTOBOOTH_FRAME_COLOR, theme.id);
                layoutToggle.setVisibility(View.VISIBLE);
                for (TextView other : themePills) {
                    styleChipButton(activity, other, theme.id.equals(other.getTag()));
                }
                recompose.run();
            });
            LinearLayout.LayoutParams fp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            fp.rightMargin = dp(activity, 8);
            frameRow.addView(pill, fp);
        }
        frameScroll.addView(frameRow);
        LinearLayout.LayoutParams fsLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        fsLp.bottomMargin = dp(activity, 18);
        root.addView(frameScroll, fsLp);

        // Locket iOS-style bottom bar: [ ✕ ]   [ ➤ ]   [ ⬇ ]
        LinearLayout actions = new LinearLayout(activity);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER);

        TextView closeBtn = roundActionBtn(activity, "✕", 0xFF27272C, 0xFFF5F5F7, 52);
        closeBtn.setOnClickListener(v -> dialog.dismiss());
        actions.addView(closeBtn);

        TextView sendBtn = roundActionBtn(activity, "➤", 0xFFFFB000, 0xFF111113, 68);
        sendBtn.setOnClickListener(v -> {
            Uri uri = saveToGallery(activity, currentRef[0]);
            if (uri != null) {
                Intent share = new Intent(Intent.ACTION_SEND);
                share.setType("image/jpeg");
                share.putExtra(Intent.EXTRA_STREAM, uri);
                share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                activity.startActivity(Intent.createChooser(share, "Gửi ảnh Photobooth"));
            }
        });
        LinearLayout.LayoutParams sendLp = new LinearLayout.LayoutParams(dp(activity, 68), dp(activity, 68));
        sendLp.leftMargin = dp(activity, 34);
        sendLp.rightMargin = dp(activity, 34);
        actions.addView(sendBtn, sendLp);

        TextView saveBtn = roundActionBtn(activity, "⬇", 0xFF27272C, 0xFFF5F5F7, 52);
        saveBtn.setOnClickListener(v -> {
            Uri uri = saveToGallery(activity, currentRef[0]);
            Toast.makeText(activity,
                uri != null ? "Đã lưu vào Thư viện (Pictures/Locket)!" : "Lỗi lưu ảnh",
                Toast.LENGTH_SHORT).show();
        });
        actions.addView(saveBtn);

        root.addView(actions);
        dialog.setContentView(root);
        dialog.setOnDismissListener(d -> {
            for (Bitmap b : shots) if (!b.isRecycled()) b.recycle();
            if (currentRef[0] != null && !currentRef[0].isRecycled()) currentRef[0].recycle();
        });
        dialog.show();
    }

    private static TextView roundActionBtn(Context ctx, String icon, int bgColor, int fgColor, int sizeDp) {
        TextView tv = new TextView(ctx);
        tv.setText(icon);
        tv.setGravity(Gravity.CENTER);
        tv.setTextColor(fgColor);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeDp > 60 ? 24f : 18f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(bgColor);
        tv.setBackground(bg);
        int px = dp(ctx, sizeDp);
        tv.setLayoutParams(new LinearLayout.LayoutParams(px, px));
        return tv;
    }

    private static Uri saveToGallery(Context ctx, Bitmap bitmap) {
        String name = "Locket_Photobooth_" + System.currentTimeMillis() + ".jpg";
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues cv = new ContentValues();
                cv.put(MediaStore.Images.Media.DISPLAY_NAME, name);
                cv.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
                cv.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Locket");
                Uri uri = ctx.getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv);
                if (uri != null) {
                    try (OutputStream out = ctx.getContentResolver().openOutputStream(uri)) {
                        if (out != null) bitmap.compress(Bitmap.CompressFormat.JPEG, 96, out);
                    }
                }
                return uri;
            } else {
                File dir = new File(Environment.getExternalStoragePublicDirectory(
                    Environment.DIRECTORY_PICTURES), "Locket");
                if (!dir.exists()) {
                    //noinspection ResultOfMethodCallIgnored
                    dir.mkdirs();
                }
                File file = new File(dir, name);
                try (OutputStream out = new FileOutputStream(file)) {
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 96, out);
                }
                return Uri.fromFile(file);
            }
        } catch (Throwable t) {
            return null;
        }
    }

    private static TextView chipButton(Context ctx, String text, boolean active) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setGravity(Gravity.CENTER);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setPadding(dp(ctx, 10), dp(ctx, 10), dp(ctx, 10), dp(ctx, 10));
        styleChipButton(ctx, tv, active);
        return tv;
    }

    private static void styleChipButton(Context ctx, TextView tv, boolean active) {
        tv.setTextColor(active ? 0xFF111113 : 0xFFF5F5F7);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(active ? 0xFFFFB000 : 0xFF27272C);
        bg.setCornerRadius(dp(ctx, 14));
        tv.setBackground(bg);
    }

    private static int dp(Context ctx, int dp) {
        return Math.round(dp * ctx.getResources().getDisplayMetrics().density);
    }

    /**
     * Canvas-drawn visual mini-frame thumbnail for the Photobooth Bottom Sheet.
     */
    private static final class FrameThumbView extends View {
        private final int shotCount;
        private final int layoutMode;
        private final FrameTheme theme;
        private final boolean selected;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        FrameThumbView(Context ctx, int shotCount, int layoutMode, FrameTheme theme, boolean selected) {
            super(ctx);
            this.shotCount = shotCount;
            this.layoutMode = layoutMode;
            this.theme = theme;
            this.selected = selected;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth();
            float h = getHeight();
            float r = w * 0.14f;
            String tid = theme.id;

            // Card background
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(theme.bgColor);
            canvas.drawRoundRect(new RectF(2, 2, w - 2, h - 2), r, r, paint);

            // Mini gingham or Locket.vn checkered backdrop
            if ("gingham".equals(tid) || "my_melody_pb".equals(tid)) {
                paint.setColor(0x55F48FB1);
                float step = w / 6f;
                for (float x = 2; x < w - 2; x += step * 2) {
                    canvas.drawRect(x, 2, Math.min(w - 2, x + step), h - 2, paint);
                }
                for (float y = 2; y < h - 2; y += step * 2) {
                    canvas.drawRect(2, y, w - 2, Math.min(h - 2, y + step), paint);
                }
            } else if ("locket_vn_gold".equals(tid) || "locket_vn_v3".equals(tid)) {
                paint.setColor(0x66FFF4B8);
                float sq = w / 10f;
                for (int ix = 0; ix < 10; ix++) {
                    if (ix % 2 == 0) {
                        canvas.drawRect(2 + ix * sq, 2, 2 + (ix + 1) * sq, 2 + sq, paint);
                        canvas.drawRect(2 + ix * sq, h - 2 - sq, 2 + (ix + 1) * sq, h - 2, paint);
                    }
                }
            }

            // Mini photo slots
            boolean isAsym3 = (shotCount == 3 && layoutMode == 3);
            boolean isSideBySide2 = (shotCount == 2 && layoutMode == 4);
            boolean grid = isAsym3 || isSideBySide2 || layoutMode == 2
                || (layoutMode == 0 && (shotCount == 4 || shotCount == 6));
            int cols = grid ? 2 : 1;
            int rows = isAsym3 ? 2 : (int) Math.ceil(shotCount / (double) cols);
            float padX = "film35".equals(tid) ? w * 0.18f : w * 0.12f;
            float padTop = ("newspaper".equals(tid) || "lidi_news".equals(tid) || "receipt".equals(tid))
                ? h * 0.18f : h * 0.12f;
            float footer = "spotify".equals(tid) ? h * 0.24f : h * 0.16f;
            float gap = w * 0.06f;

            float availW = w - padX * 2f - gap * (cols - 1);
            float availH = h - padTop - footer - gap * (rows - 1);
            float cellW = availW / cols;
            float cellH = availH / rows;

            boolean isLocketVn = "locket_vn_gold".equals(tid) || "locket_vn_v3".equals(tid);
            boolean lightBg = "white".equals(tid) || "coquette".equals(tid) || "butter".equals(tid)
                || "matcha".equals(tid) || "newspaper".equals(tid) || "lidi_news".equals(tid)
                || "receipt".equals(tid) || "gingham".equals(tid) || "birthday".equals(tid)
                || "pastel".equals(tid) || "hello_kitty_pb".equals(tid) || "loopy_pb".equals(tid)
                || "my_melody_pb".equals(tid) || "cinnamoroll_pb".equals(tid) || "wedding_couple".equals(tid);
            paint.setColor(isLocketVn ? 0xDD1A1816 : (lightBg ? 0xCC18181B : 0x55FFFFFF));

            if (isAsym3) {
                float slotR = isLocketVn ? 7f : 4f;
                canvas.drawRoundRect(new RectF(padX, padTop, padX + cellW, padTop + cellH), slotR, slotR, paint);
                canvas.drawRoundRect(new RectF(padX, padTop + cellH + gap, padX + cellW, padTop + availH), slotR, slotR, paint);
                canvas.drawRoundRect(new RectF(padX + cellW + gap, padTop, padX + availW, padTop + availH), slotR, slotR, paint);
            } else {
                for (int i = 0; i < shotCount; i++) {
                    int rr = i / cols;
                    int cc = i % cols;
                    float lx = padX + cc * (cellW + gap);
                    float ty = padTop + rr * (cellH + gap);
                    RectF rect = new RectF(lx, ty, lx + cellW, ty + cellH);
                    if ("loopy_pb".equals(tid)) {
                        canvas.drawPath(buildLoopySlotPath(rect, i), paint);
                    } else {
                        float slotR = ("locket_ui".equals(tid) || isLocketVn) ? 8f : 4f;
                        canvas.drawRoundRect(rect, slotR, slotR, paint);
                    }
                }
            }

            // Theme-specific mini ornaments
            if (isLocketVn && shotCount >= 3) {
                paint.setColor(0xFF1F1908);
                canvas.drawCircle(w * 0.5f, padTop + availH * 0.5f, w * 0.09f, paint);
                paint.setColor(0xFFFFD84D);
                canvas.drawCircle(w * 0.5f, padTop + availH * 0.5f, w * 0.05f, paint);
            } else if ("film35".equals(tid)) {
                paint.setColor(0xCCFFFFFF);
                for (float y = h * 0.12f; y < h * 0.85f; y += h * 0.15f) {
                    canvas.drawRect(w * 0.05f, y, w * 0.12f, y + h * 0.08f, paint);
                    canvas.drawRect(w * 0.88f, y, w * 0.95f, y + h * 0.08f, paint);
                }
            } else if ("spotify".equals(tid)) {
                paint.setColor(0xFF1DB954);
                canvas.drawRoundRect(new RectF(w * 0.16f, h * 0.84f, w * 0.65f, h * 0.88f), 2f, 2f, paint);
                canvas.drawCircle(w * 0.82f, h * 0.86f, w * 0.05f, paint);
            } else if ("coquette".equals(tid) || "hello_kitty_pb".equals(tid) || "my_melody_pb".equals(tid)) {
                drawRibbonBow(canvas, w * 0.5f, h * 0.90f, w * 0.09f,
                    "hello_kitty_pb".equals(tid) ? 0xFFEE2A4E : 0xFFE75480);
            } else if ("butter".equals(tid) || "tet".equals(tid)) {
                drawDaisy(canvas, w * 0.5f, h * 0.90f, w * 0.07f);
            } else if ("y2k".equals(tid) || "dom_dom_pb".equals(tid)) {
                drawFourPointStar(canvas, w * 0.24f, h * 0.89f, w * 0.07f,
                    "dom_dom_pb".equals(tid) ? 0xFFFFD166 : 0xFF7CE8FF);
                drawFourPointStar(canvas, w * 0.76f, h * 0.89f, w * 0.07f,
                    "dom_dom_pb".equals(tid) ? 0xFFFFE599 : 0xFFFF7AD9);
            } else if ("newspaper".equals(tid) || "lidi_news".equals(tid)) {
                paint.setColor(0xFF1C1917);
                canvas.drawRect(w * 0.16f, h * 0.07f, w * 0.84f, h * 0.11f, paint);
                canvas.drawRect(w * 0.16f, h * 0.13f, w * 0.84f, h * 0.145f, paint);
            } else if ("receipt".equals(tid) || "life4cut".equals(tid)) {
                drawMiniBarcode(canvas, w * 0.22f, h * 0.85f, w * 0.56f, h * 0.08f,
                    "receipt".equals(tid) ? 0xFF18181B : 0xCCFFFFFF);
            } else if ("locket_ui".equals(tid)) {
                paint.setColor(0xFFFFB000);
                canvas.drawRoundRect(new RectF(w * 0.24f, h * 0.85f, w * 0.76f, h * 0.93f), 6f, 6f, paint);
            }

            // Accent border or gold selected ring
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(selected ? 5f : 2.5f);
            paint.setColor(selected ? 0xFFFFB000 : theme.accentColor);
            canvas.drawRoundRect(new RectF(3, 3, w - 3, h - 3), r, r, paint);
        }
    }
}
