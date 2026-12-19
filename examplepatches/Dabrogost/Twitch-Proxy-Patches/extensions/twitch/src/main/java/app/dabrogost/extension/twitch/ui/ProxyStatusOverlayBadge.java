package app.dabrogost.extension.twitch.ui;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;

import app.dabrogost.extension.twitch.proxy.ProxyConnectionStatus;

import java.lang.ref.WeakReference;
import java.util.WeakHashMap;

/**
 * Renders a compact, non-interactive proxy connection status pill on Twitch's player controls
 * overlay using {@link View#getOverlay()} so it never modifies React Native Fabric's child view
 * list, never intercepts video touches, and automatically fades in/out with Twitch's own overlay
 * controls.
 */
public final class ProxyStatusOverlayBadge {
    static final int COLOR_CONNECTED = 0xFF2ECC71;
    static final int COLOR_STANDBY = 0xFFF5A623;
    static final int COLOR_ERROR = 0xFFEB5757;
    static final int COLOR_DISABLED = 0xFF9E9E9E;

    private static final int COLOR_BG = 0xAD000000;
    private static final int COLOR_BORDER = 0x38FFFFFF;
    private static final int COLOR_TEXT_ACTIVE = 0xF5FFFFFF;
    private static final int COLOR_TEXT_MUTED = 0xBDFFFFFF;

    private static final WeakHashMap<View, BadgeController> CONTROLLERS = new WeakHashMap<>();

    private ProxyStatusOverlayBadge() {
    }

    public static boolean isProxyOverlayHostTestId(String testId) {
        return "player-controls-top-section".equals(testId)
                || "skyline-controls-overlay".equals(testId);
    }

    static String formatBadgeLabel(
            ProxyConnectionStatus.Snapshot snapshot,
            boolean showWhenDisabled
    ) {
        ProxyConnectionStatus.State state =
                snapshot == null ? ProxyConnectionStatus.State.DISABLED : snapshot.state;
        switch (state) {
            case CONNECTED:
                return "Proxy";
            case STANDBY:
                return "Proxy...";
            case ERROR:
                return "Proxy Err";
            case DISABLED:
            default:
                return showWhenDisabled ? "Proxy Off" : null;
        }
    }

    static int dotColorForState(ProxyConnectionStatus.State state) {
        if (state == null) {
            return COLOR_DISABLED;
        }
        switch (state) {
            case CONNECTED:
                return COLOR_CONNECTED;
            case STANDBY:
                return COLOR_STANDBY;
            case ERROR:
                return COLOR_ERROR;
            case DISABLED:
            default:
                return COLOR_DISABLED;
        }
    }

    static int computeLeftOfRightAnchor(
            int hostWidth,
            int pillWidth,
            int gapLeft,
            int rightAnchorLeft,
            int gapPx,
            int fallbackRightInsetPx
    ) {
        if (hostWidth <= 0 || pillWidth <= 0) {
            return 0;
        }
        int maxLeft = Math.max(0, hostWidth - pillWidth);
        int desiredLeft = rightAnchorLeft > 0
                ? (rightAnchorLeft - gapPx - pillWidth)
                : (hostWidth - fallbackRightInsetPx - pillWidth);
        int minLeft = gapLeft > 0 ? (gapLeft + gapPx) : gapPx;
        if (desiredLeft < minLeft && minLeft <= maxLeft) {
            desiredLeft = minLeft;
        }
        if (desiredLeft < 0) {
            return 0;
        }
        return Math.min(desiredLeft, maxLeft);
    }

    public static void onRnViewTestId(View view, String testId) {
        if (view == null) {
            return;
        }
        if (isProxyOverlayHostTestId(testId)) {
            attach(view);
        } else {
            detach(view);
        }
    }

    /**
     * Attaches the status pill to the parent overlay container of a native player overlay view
     * (such as {@code LivePlayerOverlayViewDelegate}'s top-bar button).
     */
    public static void attachToNativeOverlayAnchor(View anchor) {
        if (anchor == null) {
            return;
        }
        ViewParent parent = anchor.getParent();
        if (parent instanceof View) {
            attach((View) parent);
            return;
        }
        anchor.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
                ViewParent p = v.getParent();
                if (p instanceof View) {
                    attach((View) p);
                }
                v.removeOnAttachStateChangeListener(this);
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
            }
        });
    }

    public static void attach(View host) {
        if (host == null) {
            return;
        }
        BadgeController controller;
        synchronized (CONTROLLERS) {
            controller = CONTROLLERS.get(host);
            if (controller == null) {
                controller = new BadgeController(host);
                CONTROLLERS.put(host, controller);
                controller.install();
                return;
            }
        }
        controller.refreshOnUiThread();
    }

    public static void detach(View host) {
        if (host == null) {
            return;
        }
        BadgeController existing;
        synchronized (CONTROLLERS) {
            existing = CONTROLLERS.remove(host);
        }
        if (existing != null) {
            existing.uninstall();
        }
    }

    private static final class BadgeController
            implements ProxyConnectionStatus.Listener,
            View.OnLayoutChangeListener,
            View.OnAttachStateChangeListener {

        private final WeakReference<View> hostRef;
        private final BadgeDrawable drawable;
        private final float density;
        private final Handler mainHandler = new Handler(Looper.getMainLooper());
        private final Runnable refreshRunnable = this::applySnapshotAndBounds;
        private final Runnable deferredBoundsRunnable = this::refreshBoundsOnly;
        private boolean installed;

        BadgeController(View host) {
            this.hostRef = new WeakReference<>(host);
            this.density = host.getResources() != null
                    ? host.getResources().getDisplayMetrics().density
                    : 2.0f;
            this.drawable = new BadgeDrawable(density);
        }

        void install() {
            View host = hostRef.get();
            if (host == null || installed) {
                return;
            }
            installed = true;
            host.getOverlay().add(drawable);
            host.addOnLayoutChangeListener(this);
            host.addOnAttachStateChangeListener(this);
            if (host.isAttachedToWindow()) {
                ProxyConnectionStatus.addListener(this);
            }
            refreshOnUiThread();
        }

        void uninstall() {
            installed = false;
            ProxyConnectionStatus.removeListener(this);
            mainHandler.removeCallbacks(refreshRunnable);
            mainHandler.removeCallbacks(deferredBoundsRunnable);
            View host = hostRef.get();
            if (host != null) {
                host.removeCallbacks(deferredBoundsRunnable);
                host.removeOnLayoutChangeListener(this);
                host.removeOnAttachStateChangeListener(this);
                try {
                    host.getOverlay().remove(drawable);
                } catch (Throwable ignored) {
                }
            }
        }

        void refreshOnUiThread() {
            if (!installed) {
                return;
            }
            if (Looper.myLooper() == Looper.getMainLooper()) {
                applySnapshotAndBounds();
            } else {
                mainHandler.removeCallbacks(refreshRunnable);
                mainHandler.post(refreshRunnable);
            }
        }

        private void applySnapshotAndBounds() {
            View host = hostRef.get();
            if (host == null || !installed) {
                return;
            }
            ProxyConnectionStatus.Snapshot snapshot = ProxyConnectionStatus.getSnapshot();
            boolean showWhenDisabled = UiFilterHelpers.isShowProxyStatusWhenDisabledEnabled();
            drawable.updateSnapshot(snapshot, showWhenDisabled);
            updateBounds(host);
            drawable.invalidateSelf();
            host.invalidate();
        }

        private void refreshBoundsOnly() {
            View host = hostRef.get();
            if (host != null && installed) {
                updateBounds(host);
                drawable.invalidateSelf();
                host.invalidate();
            }
        }

        private void updateBounds(View host) {
            int hostW = host.getWidth();
            int hostH = host.getHeight();
            if (hostW <= 0 || hostH <= 0) {
                drawable.setBounds(0, 0, 0, 0);
                return;
            }
            int pillW = drawable.measureWidthPx();
            int pillH = drawable.measureHeightPx();
            if (pillW <= 0 || pillH <= 0) {
                drawable.setBounds(0, 0, 0, 0);
                return;
            }

            int padTop = host.getPaddingTop();
            int padBottom = host.getPaddingBottom();
            int contentH = hostH - padTop - padBottom;
            int topBarMaxH = dp(84);
            int topBandLimit = contentH <= topBarMaxH ? hostH : (padTop + dp(96));

            int[] anchorMetrics = new int[] {
                    host.getPaddingLeft(), // [0] gapLeft (right edge of left-side icons)
                    -1,                    // [1] rightAnchorLeft (left edge of leftmost visible right-side icon)
                    -1,                    // [2] rightAnchorTop
                    -1                     // [3] rightAnchorBottom
            };
            if (host instanceof ViewGroup) {
                collectTopBarAnchors(
                        (ViewGroup) host,
                        0,
                        0,
                        0,
                        hostW,
                        topBandLimit,
                        dp(80),
                        anchorMetrics
                );
            }

            int gapPx = dp(6);
            int fallbackRightInset = host.getPaddingRight() + dp(56);
            int left = computeLeftOfRightAnchor(
                    hostW,
                    pillW,
                    anchorMetrics[0],
                    anchorMetrics[1],
                    gapPx,
                    fallbackRightInset
            );
            int top;
            if (anchorMetrics[2] >= 0 && anchorMetrics[3] > anchorMetrics[2]) {
                int anchorCenterY = (anchorMetrics[2] + anchorMetrics[3]) / 2;
                top = Math.max(padTop, anchorCenterY - (pillH / 2));
            } else if (contentH <= topBarMaxH) {
                top = padTop + Math.max(0, (contentH - pillH) / 2);
            } else {
                top = padTop + dp(12);
            }
            drawable.setBounds(left, top, left + pillW, top + pillH);
        }

        private void collectTopBarAnchors(
                ViewGroup parent,
                int offsetX,
                int offsetY,
                int depth,
                int hostW,
                int topBandLimit,
                int maxButtonW,
                int[] out
        ) {
            if (depth > 5) {
                return;
            }
            int halfW = hostW / 2;
            int count = parent.getChildCount();
            for (int i = 0; i < count; i++) {
                View child = parent.getChildAt(i);
                if (child == null
                        || child.getVisibility() != View.VISIBLE
                        || child.getAlpha() <= 0.05f) {
                    continue;
                }
                int cw = child.getWidth();
                int ch = child.getHeight();
                if (cw <= 0 || ch <= 0) {
                    continue;
                }
                int relLeft = offsetX + child.getLeft();
                int relTop = offsetY + child.getTop();
                int relRight = relLeft + cw;
                int relBottom = relTop + ch;
                if (relTop >= topBandLimit) {
                    continue;
                }

                boolean isLeafOrButton = !(child instanceof ViewGroup)
                        || ((ViewGroup) child).getChildCount() == 0
                        || (child.isClickable() && cw <= maxButtonW);

                if (isLeafOrButton) {
                    if (cw >= (int) (hostW * 0.78f)) {
                        continue;
                    }
                    int centerX = relLeft + (cw / 2);
                    if (centerX < halfW) {
                        out[0] = Math.max(out[0], relRight);
                    } else {
                        if (out[1] < 0 || relLeft < out[1]) {
                            out[1] = relLeft;
                            out[2] = relTop;
                            out[3] = relBottom;
                        }
                    }
                } else {
                    collectTopBarAnchors(
                            (ViewGroup) child,
                            relLeft,
                            relTop,
                            depth + 1,
                            hostW,
                            topBandLimit,
                            maxButtonW,
                            out
                    );
                }
            }
        }

        private int dp(float dp) {
            return Math.round(dp * density);
        }

        @Override
        public void onProxyStatusChanged(ProxyConnectionStatus.Snapshot snapshot) {
            refreshOnUiThread();
        }

        @Override
        public void onLayoutChange(
                View v,
                int left,
                int top,
                int right,
                int bottom,
                int oldLeft,
                int oldTop,
                int oldRight,
                int oldBottom
        ) {
            if (!installed) {
                return;
            }
            updateBounds(v);
            drawable.invalidateSelf();
            v.removeCallbacks(deferredBoundsRunnable);
            v.post(deferredBoundsRunnable);
        }

        @Override
        public void onViewAttachedToWindow(View v) {
            if (!installed) {
                return;
            }
            ProxyConnectionStatus.addListener(this);
            refreshOnUiThread();
        }

        @Override
        public void onViewDetachedFromWindow(View v) {
            ProxyConnectionStatus.removeListener(this);
            mainHandler.removeCallbacks(refreshRunnable);
        }
    }

    private static final class BadgeDrawable extends Drawable {
        private final float density;
        private final Paint bgPaint;
        private final Paint borderPaint;
        private final Paint dotPaint;
        private final Paint textPaint;
        private final RectF pillRect = new RectF();

        private String label;
        private int dotColor = COLOR_DISABLED;
        private int textColor = COLOR_TEXT_MUTED;
        private int alpha = 255;

        BadgeDrawable(float density) {
            this.density = density;

            bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            bgPaint.setStyle(Paint.Style.FILL);
            bgPaint.setColor(COLOR_BG);

            borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setStrokeWidth(Math.max(1f, density));
            borderPaint.setColor(COLOR_BORDER);

            dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            dotPaint.setStyle(Paint.Style.FILL);

            textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            textPaint.setTextSize(11f * density);
            textPaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        }

        void updateSnapshot(ProxyConnectionStatus.Snapshot snapshot, boolean showWhenDisabled) {
            ProxyConnectionStatus.State state =
                    snapshot == null ? ProxyConnectionStatus.State.DISABLED : snapshot.state;
            label = formatBadgeLabel(snapshot, showWhenDisabled);
            dotColor = dotColorForState(state);
            textColor = state == ProxyConnectionStatus.State.DISABLED
                    ? COLOR_TEXT_MUTED
                    : COLOR_TEXT_ACTIVE;
        }

        int measureHeightPx() {
            if (label == null) {
                return 0;
            }
            return Math.round(22f * density);
        }

        int measureWidthPx() {
            if (label == null) {
                return 0;
            }
            float padH = 8f * density;
            float dotDiameter = 6.5f * density;
            float dotGap = 5f * density;
            float textWidth = textPaint.measureText(label);
            return (int) Math.ceil(padH + dotDiameter + dotGap + textWidth + padH);
        }

        @Override
        public void draw(Canvas canvas) {
            if (label == null || alpha == 0) {
                return;
            }
            Rect b = getBounds();
            if (b.isEmpty()) {
                return;
            }

            float halfStroke = borderPaint.getStrokeWidth() * 0.5f;
            pillRect.set(
                    b.left + halfStroke,
                    b.top + halfStroke,
                    b.right - halfStroke,
                    b.bottom - halfStroke
            );
            float radius = pillRect.height() * 0.5f;

            bgPaint.setColor(scaleAlpha(COLOR_BG, alpha));
            borderPaint.setColor(scaleAlpha(COLOR_BORDER, alpha));
            dotPaint.setColor(scaleAlpha(dotColor, alpha));
            textPaint.setColor(scaleAlpha(textColor, alpha));

            canvas.drawRoundRect(pillRect, radius, radius, bgPaint);
            canvas.drawRoundRect(pillRect, radius, radius, borderPaint);

            float padH = 8f * density;
            float dotRadius = 3.25f * density;
            float dotGap = 5f * density;
            float centerY = b.top + (b.height() * 0.5f);
            float dotCx = b.left + padH + dotRadius;
            canvas.drawCircle(dotCx, centerY, dotRadius, dotPaint);

            Paint.FontMetrics fm = textPaint.getFontMetrics();
            float baselineY = centerY - ((fm.ascent + fm.descent) * 0.5f);
            float textX = dotCx + dotRadius + dotGap;
            canvas.drawText(label, textX, baselineY, textPaint);
        }

        private static int scaleAlpha(int argb, int outerAlpha) {
            if (outerAlpha >= 255) {
                return argb;
            }
            int baseAlpha = (argb >>> 24) & 0xFF;
            int scaled = (baseAlpha * outerAlpha) / 255;
            return (scaled << 24) | (argb & 0x00FFFFFF);
        }

        @Override
        public void setAlpha(int alpha) {
            this.alpha = Math.max(0, Math.min(255, alpha));
            invalidateSelf();
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            bgPaint.setColorFilter(colorFilter);
            borderPaint.setColorFilter(colorFilter);
            dotPaint.setColorFilter(colorFilter);
            textPaint.setColorFilter(colorFilter);
            invalidateSelf();
        }

        @Override
        @SuppressWarnings("deprecation")
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
