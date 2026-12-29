package app.jumpjump.extension;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.*;
import android.view.accessibility.AccessibilityEvent;
import android.widget.FrameLayout;
import android.widget.TextView;

import static app.jumpjump.extension.ModChangelogSplash.dp;

// The Flutter view exposes no Android navigation state. Check its logo region
// after transitions and hide the overlay whenever the sample is inconclusive.
final class HomeBadge extends FrameLayout {
    private final Activity activity;
    private ModCopy copy;
    private final TextView label;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final Runnable sample = this::sampleHome;
    private final Runnable sampleLate = this::sampleHome;
    private final Runnable sampleFinal = this::sampleHome;
    private ConnectivityManager cm;
    private ConnectivityManager.NetworkCallback vpnCallback;
    private final int[] pixelBuf = new int[96 * 64];
    private long lastTouchSampleMs;
    private float downX;
    private float downY;
    private final int touchSlop;
    // Flutter can spend several seconds on its network-dependent splash.
    // Stop as soon as Home is recognized, on detach, or after a bounded wait.
    private int attempts;
    private boolean foundHome;
    private final Runnable startup = new Runnable() {
        @Override public void run() {
            if (foundHome || !isAttachedToWindow()) return;
            sampleHome();
            if (++attempts < 20) main.postDelayed(this, 1500);
        }
    };
    private int generation;

    HomeBadge(Activity activity, ModCopy copy, Runnable open) {
        super(activity);
        this.activity = activity;
        this.copy = copy;
        label = new TextView(activity);
        label.setTextSize(12);
        label.setTypeface(Typeface.DEFAULT_BOLD);
        label.setLetterSpacing(0.06f);
        label.setGravity(Gravity.CENTER);
        label.setPadding(dp(activity, 11), dp(activity, 5), dp(activity, 11), dp(activity, 5));
        label.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        addView(label, new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        setMinimumHeight(dp(activity, 48));
        setMinimumWidth(dp(activity, 48));
        setVisibility(INVISIBLE);
        setFocusable(true);
        setOnClickListener(v -> open.run());
        touchSlop = ViewConfiguration.get(activity).getScaledTouchSlop();
    }

    void render(ModCopy latestCopy, boolean update, boolean unread) {
        this.copy = latestCopy;
        label.setText(update ? "MOD ↑" : unread ? "MOD •" : "MOD");
        label.setTextColor(update ? 0xFF94F5C5 : 0xFFE1EAFD);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(activity, 24));
        bg.setColor(update ? 0xFF10352B : 0xFF172236);
        bg.setStroke(dp(activity, 1), update ? 0xFF399971 : 0xFF415372);
        label.setBackground(bg);
        setContentDescription(copy.text("title") + (update ? ", " + copy.text("update")
                : unread ? ", " + copy.text("notes") : ""));
    }

    void attach() {
        Window window = activity.getWindow();
        ViewGroup content = activity.findViewById(android.R.id.content);
        LayoutParams lp = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.END);
        lp.setMarginEnd(dp(activity, 56));
        content.addView(this, lp);
        setOnApplyWindowInsetsListener((view, insets) -> {
            int[] pos = new int[2];
            content.getLocationInWindow(pos);
            lp.topMargin = Math.max(0, insets.getSystemWindowInsetTop() - pos[1]) + dp(activity, 11);
            setLayoutParams(lp);
            return insets;
        });
        requestApplyInsets();
        window.setCallback(new HomeCheckCallback(window.getCallback()));
        registerVpnCallback();
        main.postDelayed(startup, 900);
    }

    @Override protected void onDetachedFromWindow() {
        generation++;
        unregisterVpnCallback();
        main.removeCallbacks(sample);
        main.removeCallbacks(sampleLate);
        main.removeCallbacks(sampleFinal);
        main.removeCallbacks(startup);
        super.onDetachedFromWindow();
    }

    private void registerVpnCallback() {
        try {
            cm = (ConnectivityManager) activity.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return;
            NetworkRequest req = new NetworkRequest.Builder()
                    .addTransportType(NetworkCapabilities.TRANSPORT_VPN)
                    .removeCapability(NetworkCapabilities.NET_CAPABILITY_NOT_VPN)
                    .build();
            vpnCallback = new ConnectivityManager.NetworkCallback() {
                @Override public void onAvailable(Network network) { scheduleVpnTransition(); }
                @Override public void onLost(Network network) { scheduleVpnTransition(); }
            };
            cm.registerNetworkCallback(req, vpnCallback);
        } catch (Throwable t) {
            Log.d("JJ_SPLASH", "VPN callback unavailable", t);
            vpnCallback = null;
        }
    }

    private void unregisterVpnCallback() {
        if (cm != null && vpnCallback != null) {
            try {
                cm.unregisterNetworkCallback(vpnCallback);
            } catch (Throwable ignored) {
            }
            vpnCallback = null;
        }
    }

    // Connecting... dismisses automatically when the tunnel comes up without firing a touch event.
    private void scheduleVpnTransition() {
        main.post(() -> {
            if (!isAttachedToWindow()) return;
            main.removeCallbacks(sample);
            main.removeCallbacks(sampleLate);
            main.removeCallbacks(sampleFinal);
            main.postDelayed(sample, 450L);
            main.postDelayed(sampleLate, 1300L);
            main.postDelayed(sampleFinal, 2500L);
        });
    }

    private void schedule(long delay) {
        main.removeCallbacks(sample);
        main.postDelayed(sample, delay);
    }

    private void sampleHome() {
        if (!isAttachedToWindow() || !activity.hasWindowFocus()) return;
        final int ticket = ++generation;
        SurfaceView surface = findSurfaceView(activity.getWindow().getDecorView());
        if (surface == null || !surface.getHolder().getSurface().isValid() || surface.getWidth() < 2) {
            setVisibility(INVISIBLE);
            return;
        }
        int w = surface.getWidth(), h = surface.getHeight();
        boolean legacy = Build.VERSION.SDK_INT < 26;
        Bitmap bmp = Bitmap.createBitmap(legacy ? 160 : 96, legacy ? 376 : 64, Bitmap.Config.ARGB_8888);
        PixelCopy.OnPixelCopyFinishedListener listener = result -> {
            try {
                if (ticket == generation && isAttachedToWindow()) {
                    boolean home = result == PixelCopy.SUCCESS && matchesHome(bmp, legacy);
                    if (home) {
                        foundHome = true;
                        main.removeCallbacks(startup);
                    }
                    setVisibility(home ? VISIBLE : INVISIBLE);
                }
            } finally {
                bmp.recycle();
            }
        };
        try {
            if (Build.VERSION.SDK_INT >= 26) {
                Rect src = new Rect(w / 5, h * 12 / 100, w * 4 / 5, h * 29 / 100);
                PixelCopy.request(surface, src, bmp, listener, main);
            } else {
                PixelCopy.request(surface, bmp, listener, main);
            }
        } catch (IllegalArgumentException e) {
            bmp.recycle();
            setVisibility(INVISIBLE);
            Log.d("JJ_SPLASH", "Surface changed during Home check", e);
        }
    }

    private boolean matchesHome(Bitmap bmp, boolean legacy) {
        int upperDark = 0, upperTotal = 0;
        int logoBlue = 0, logoTotal = 0;
        int lowerDark = 0, lowerTotal = 0;
        int[] pixels = pixelBuf;
        bmp.getPixels(pixels, 0, 96, legacy ? 32 : 0, legacy ? 45 : 0, 96, 64);

        for (int y = 0; y < 64; y++) {
            int rowOff = y * 96;
            for (int x = 0; x < 96; x++) {
                int c = pixels[rowOff + x];
                int r = (c >> 16) & 0xFF;
                int g = (c >> 8) & 0xFF;
                int b = c & 0xFF;
                boolean isDark = r < 42 && g < 42 && b < 48;
                boolean isJumpBlue = b >= 165 && (b - r) >= 65 && g >= 90 && r <= 145;
                if (y < 14) {
                    upperTotal++;
                    if (isDark) upperDark++;
                } else if (y >= 18 && y < 46) {
                    logoTotal++;
                    if (isJumpBlue) logoBlue++;
                } else if (y >= 50) {
                    lowerTotal++;
                    if (isDark) lowerDark++;
                }
            }
        }

        float uRatio = upperTotal > 0 ? (float) upperDark / upperTotal : 0f;
        float lRatio = logoTotal > 0 ? (float) logoBlue / logoTotal : 0f;
        float dRatio = lowerTotal > 0 ? (float) lowerDark / lowerTotal : 0f;
        return uRatio >= 0.60f && lRatio >= 0.08f && lRatio <= 0.65f && dRatio >= 0.80f;
    }

    private static SurfaceView findSurfaceView(View root) {
        if (root instanceof SurfaceView) {
            return (SurfaceView) root;
        }
        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                SurfaceView found = findSurfaceView(vg.getChildAt(i));
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private final class HomeCheckCallback implements Window.Callback {
        private final Window.Callback wrapped;

        HomeCheckCallback(Window.Callback wrapped) {
            this.wrapped = wrapped;
        }

        @Override
        public boolean dispatchKeyEvent(KeyEvent event) {
            boolean res = wrapped != null && wrapped.dispatchKeyEvent(event);
            if (event != null && event.getAction() == KeyEvent.ACTION_UP
                    && event.getKeyCode() == KeyEvent.KEYCODE_BACK) {
                schedule(350L);
            }
            return res;
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent event) {
            boolean res = wrapped != null && wrapped.dispatchTouchEvent(event);
            if (event != null) {
                int act = event.getActionMasked();
                if (act == MotionEvent.ACTION_DOWN) {
                    downX = event.getX();
                    downY = event.getY();
                } else if (act == MotionEvent.ACTION_UP) {
                    float dx = event.getX() - downX;
                    float dy = event.getY() - downY;
                    long now = android.os.SystemClock.uptimeMillis();
                    if ((dx * dx + dy * dy) <= (float) (touchSlop * touchSlop * 4)
                            && (now - lastTouchSampleMs) >= 600L) {
                        lastTouchSampleMs = now;
                        schedule(320L);
                    }
                }
            }
            return res;
        }

        @Override public boolean dispatchKeyShortcutEvent(KeyEvent event) { return wrapped != null && wrapped.dispatchKeyShortcutEvent(event); }
        @Override public boolean dispatchTrackballEvent(MotionEvent event) { return wrapped != null && wrapped.dispatchTrackballEvent(event); }
        @Override public boolean dispatchGenericMotionEvent(MotionEvent event) { return wrapped != null && wrapped.dispatchGenericMotionEvent(event); }
        @Override public boolean dispatchPopulateAccessibilityEvent(AccessibilityEvent event) { return wrapped != null && wrapped.dispatchPopulateAccessibilityEvent(event); }
        @Override public View onCreatePanelView(int featureId) { return wrapped != null ? wrapped.onCreatePanelView(featureId) : null; }
        @Override public boolean onCreatePanelMenu(int featureId, Menu menu) { return wrapped != null && wrapped.onCreatePanelMenu(featureId, menu); }
        @Override public boolean onPreparePanel(int featureId, View view, Menu menu) { return wrapped != null && wrapped.onPreparePanel(featureId, view, menu); }
        @Override public boolean onMenuOpened(int featureId, Menu menu) { return wrapped != null && wrapped.onMenuOpened(featureId, menu); }
        @Override public boolean onMenuItemSelected(int featureId, MenuItem item) { return wrapped != null && wrapped.onMenuItemSelected(featureId, item); }
        @Override public void onWindowAttributesChanged(WindowManager.LayoutParams attrs) { if (wrapped != null) wrapped.onWindowAttributesChanged(attrs); }
        @Override public void onContentChanged() { if (wrapped != null) wrapped.onContentChanged(); }
        @Override
        public void onWindowFocusChanged(boolean hasFocus) {
            if (wrapped != null) wrapped.onWindowFocusChanged(hasFocus);
            if (hasFocus) {
                schedule(300L);
            } else {
                generation++;
                main.removeCallbacks(sample);
                main.removeCallbacks(sampleLate);
                main.removeCallbacks(sampleFinal);
            }
        }
        @Override public void onAttachedToWindow() { if (wrapped != null) wrapped.onAttachedToWindow(); }
        @Override public void onDetachedFromWindow() { if (wrapped != null) wrapped.onDetachedFromWindow(); }
        @Override public void onPanelClosed(int featureId, Menu menu) { if (wrapped != null) wrapped.onPanelClosed(featureId, menu); }
        @Override public boolean onSearchRequested() { return wrapped != null && wrapped.onSearchRequested(); }
        @Override public boolean onSearchRequested(SearchEvent searchEvent) { return wrapped != null && wrapped.onSearchRequested(searchEvent); }
        @Override public ActionMode onWindowStartingActionMode(ActionMode.Callback callback) { return wrapped != null ? wrapped.onWindowStartingActionMode(callback) : null; }
        @Override public ActionMode onWindowStartingActionMode(ActionMode.Callback callback, int type) { return wrapped != null ? wrapped.onWindowStartingActionMode(callback, type) : null; }
        @Override public void onActionModeStarted(ActionMode mode) { if (wrapped != null) wrapped.onActionModeStarted(mode); }
        @Override public void onActionModeFinished(ActionMode mode) { if (wrapped != null) wrapped.onActionModeFinished(mode); }
    }
}
