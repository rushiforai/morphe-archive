package app.mcpengu.extension.sbrextensions;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

import org.chromium.content_public.browser.GestureStateListener;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;

/**
 * Non-intrusive One UI rounded-pill scrollbar overlay for the extension action popup.
 * Reads Chromium {@code RenderCoordinates} from the popup's {@code WebContents} and
 * listens to {@code GestureListenerManager} for 60fps scroll updates.
 */
final class PopupScrollbarView extends View {
    private static final float THUMB_THICKNESS_DP = 3.5f;
    private static final float EDGE_INSET_DP = 3.0f;
    private static final float CORNER_CLEARANCE_DP = 16.0f;
    private static final float DUAL_BAR_GAP_DP = 8.0f;
    private static final float MIN_THUMB_LEN_DP = 28.0f;

    private static final long IDLE_SETTLE_DELAY_MS = 900L;
    private static final long FADE_OUT_MS = 220L;

    private static final int LIGHT_REST_ALPHA = 97;    // ~0.38
    private static final int LIGHT_ACTIVE_ALPHA = 173; // ~0.68
    private static final int DARK_REST_ALPHA = 102;    // ~0.40
    private static final int DARK_ACTIVE_ALPHA = 184;  // ~0.72

    private final Handler mHandler = new Handler(Looper.getMainLooper());
    private final Paint mPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF mRect = new RectF();
    private final float mDensity;

    private final WeakReference<Object> mWebContentsRef;
    private Object mRenderCoordinates;
    private Method mGetContentWidth;
    private Method mGetViewportWidth;
    private Method mGetScrollX;
    private Method mGetContentHeight;
    private Method mGetViewportHeight;
    private Method mGetScrollY;

    private boolean mDarkSurface;
    private boolean mDetached;
    private float mIntensity; // 0.0 = resting, 1.0 = active scroll
    private ValueAnimator mIntensityAnim;

    private final Runnable mSettleRunnable = new Runnable() {
        @Override
        public void run() {
            if (mDetached) return;
            animateIntensity(0f, FADE_OUT_MS);
        }
    };

    PopupScrollbarView(Context context, Object webContents) {
        super(context);
        mDensity = context.getResources().getDisplayMetrics().density;
        mWebContentsRef = new WeakReference<>(webContents);

        int night = context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK;
        mDarkSurface = night == Configuration.UI_MODE_NIGHT_YES;

        setClickable(false);
        setFocusable(false);
        setWillNotDraw(false);
        mPaint.setStyle(Paint.Style.FILL);

        initRenderCoordinates(webContents);
        attachGestureListener(webContents);
    }

    private void initRenderCoordinates(Object webContents) {
        if (webContents == null) return;
        try {
            Method getRc = webContents.getClass().getMethod("getRenderCoordinates");
            Object rc = getRc.invoke(webContents);
            if (rc == null) return;
            Class<?> c = rc.getClass();
            mGetContentWidth = c.getMethod("getContentWidthPixInt");
            mGetViewportWidth = c.getMethod("getLastFrameViewportWidthPixInt");
            mGetScrollX = c.getMethod("getScrollXPixInt");
            mGetContentHeight = c.getMethod("getContentHeightPixInt");
            mGetViewportHeight = c.getMethod("getLastFrameViewportHeightPixInt");
            mGetScrollY = c.getMethod("getScrollYPixInt");
            mRenderCoordinates = rc;
        } catch (Throwable ignored) { }
    }

    private void attachGestureListener(Object webContents) {
        if (webContents == null) return;
        try {
            Class<?> wcIface = Class.forName("org.chromium.content_public.browser.WebContents");
            Class<?> glmClass = Class.forName("org.chromium.content_public.browser.GestureListenerManager");
            Object glm = glmClass.getMethod("fromWebContents", wcIface).invoke(null, webContents);
            if (glm == null) return;

            GestureStateListener listener = new GestureStateListener() {
                @Override
                public void onScrollStarted(int scrollOffsetY, int scrollExtentY, boolean isDirectionUp) {
                    onScrollActivity(true);
                }

                @Override
                public void onScrollEnded(int scrollOffsetY, int scrollExtentY) {
                    onScrollActivity(false);
                }

                @Override
                public void onScrollOffsetOrExtentChanged(int scrollOffsetY, int scrollExtentY) {
                    onScrollActivity(true);
                }

                @Override
                public void onScrollUpdateGestureConsumed() {
                    onScrollActivity(true);
                }

                @Override
                public void onFlingStartGesture(int scrollOffsetY, int scrollExtentY, boolean isDirectionUp) {
                    onScrollActivity(true);
                }

                @Override
                public void onFlingEndGesture(int scrollOffsetY, int scrollExtentY) {
                    onScrollActivity(false);
                }

                @Override
                public void onDestroyed() {
                    detach();
                }
            };
            glmClass.getMethod("addListener", GestureStateListener.class).invoke(glm, listener);
        } catch (Throwable ignored) { }
    }

    void setDarkSurface(boolean dark) {
        if (mDarkSurface != dark) {
            mDarkSurface = dark;
            invalidate();
        }
    }

    void updateFromBackgroundColor(int color) {
        int a = Color.alpha(color);
        if (a < 32) return;
        double lum = 0.299 * Color.red(color) + 0.587 * Color.green(color) + 0.114 * Color.blue(color);
        setDarkSurface(lum < 128.0);
    }

    void refresh() {
        if (mDetached) return;
        if (mRenderCoordinates == null) {
            initRenderCoordinates(mWebContentsRef.get());
        }
        postInvalidateOnAnimation();
    }

    void detach() {
        mDetached = true;
        mHandler.removeCallbacks(mSettleRunnable);
        if (mIntensityAnim != null) {
            mIntensityAnim.cancel();
            mIntensityAnim = null;
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        detach();
        super.onDetachedFromWindow();
    }

    private void onScrollActivity(boolean activeScroll) {
        if (mDetached) return;
        mHandler.removeCallbacks(mSettleRunnable);
        if (activeScroll) {
            if (mIntensityAnim != null) {
                mIntensityAnim.cancel();
                mIntensityAnim = null;
            }
            mIntensity = 1.0f;
            mHandler.postDelayed(mSettleRunnable, IDLE_SETTLE_DELAY_MS);
        } else {
            mHandler.postDelayed(mSettleRunnable, 150L);
        }
        invalidate();
    }

    private void animateIntensity(float target, long durationMs) {
        if (mIntensityAnim != null) {
            mIntensityAnim.cancel();
            mIntensityAnim = null;
        }
        if (Math.abs(mIntensity - target) < 0.01f) {
            mIntensity = target;
            invalidate();
            return;
        }
        ValueAnimator anim = ValueAnimator.ofFloat(mIntensity, target);
        anim.setDuration(durationMs);
        anim.setInterpolator(DECEL);
        anim.addUpdateListener(a -> {
            mIntensity = (Float) a.getAnimatedValue();
            postInvalidateOnAnimation();
        });
        mIntensityAnim = anim;
        anim.start();
    }

    private static final DecelerateInterpolator DECEL = new DecelerateInterpolator();

    @Override
    protected void onDraw(Canvas canvas) {
        if (mDetached || mRenderCoordinates == null) return;
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        int contentW = readInt(mGetContentWidth);
        int viewW = readInt(mGetViewportWidth);
        int scrollX = readInt(mGetScrollX);
        int contentH = readInt(mGetContentHeight);
        int viewH = readInt(mGetViewportHeight);
        int scrollY = readInt(mGetScrollY);

        if (viewW <= 0 || viewH <= 0) return;
        if (Math.abs(viewW - w) > 12 || Math.abs(viewH - h) > 12) return;

        boolean showV = contentH > viewH + 4;
        boolean showH = contentW > viewW + 4;
        if (!showV && !showH) return;

        float thickness = THUMB_THICKNESS_DP * mDensity;
        float radius = thickness / 2f;
        float edgeInset = EDGE_INSET_DP * mDensity;
        float cornerClear = CORNER_CLEARANCE_DP * mDensity;
        float dualGap = DUAL_BAR_GAP_DP * mDensity;
        float minLen = MIN_THUMB_LEN_DP * mDensity;

        int baseRgb = mDarkSurface ? 0x00FFFFFF : 0x00000000;
        int restAlpha = mDarkSurface ? DARK_REST_ALPHA : LIGHT_REST_ALPHA;
        int activeAlpha = mDarkSurface ? DARK_ACTIVE_ALPHA : LIGHT_ACTIVE_ALPHA;
        int alpha = Math.round(restAlpha + (activeAlpha - restAlpha) * mIntensity);
        mPaint.setColor((alpha << 24) | baseRgb);

        if (showV) {
            float trackTop = cornerClear;
            float trackBottom = h - cornerClear - (showH ? dualGap : 0f);
            float trackLen = trackBottom - trackTop;
            if (trackLen > minLen) {
                float thumbLen = Math.max(minLen, trackLen * (viewH / (float) contentH));
                thumbLen = Math.min(thumbLen, trackLen);
                int maxScroll = Math.max(1, contentH - viewH);
                float frac = Math.max(0f, Math.min(1f, scrollY / (float) maxScroll));
                float top = trackTop + frac * (trackLen - thumbLen);
                float right = w - edgeInset;
                mRect.set(right - thickness, top, right, top + thumbLen);
                canvas.drawRoundRect(mRect, radius, radius, mPaint);
            }
        }

        if (showH) {
            float trackLeft = cornerClear;
            float trackRight = w - cornerClear - (showV ? dualGap : 0f);
            float trackLen = trackRight - trackLeft;
            if (trackLen > minLen) {
                float thumbLen = Math.max(minLen, trackLen * (viewW / (float) contentW));
                thumbLen = Math.min(thumbLen, trackLen);
                int maxScroll = Math.max(1, contentW - viewW);
                float frac = Math.max(0f, Math.min(1f, scrollX / (float) maxScroll));
                float left = trackLeft + frac * (trackLen - thumbLen);
                float bottom = h - edgeInset;
                mRect.set(left, bottom - thickness, left + thumbLen, bottom);
                canvas.drawRoundRect(mRect, radius, radius, mPaint);
            }
        }
    }

    private int readInt(Method m) {
        if (m == null || mRenderCoordinates == null) return 0;
        try {
            Object v = m.invoke(mRenderCoordinates);
            return v instanceof Integer ? (Integer) v : 0;
        } catch (Throwable t) {
            return 0;
        }
    }
}
