package e.e.a;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Rect;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.accessibility.AccessibilityManager;
import android.view.animation.Animation;
import android.view.animation.LinearInterpolator;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import d.u.a.d;

/**
 * Visual only: the existing swipe owner still owns slop, nested scrolling, threshold,
 * refresh callback, lifecycle, loader success/failure and data.
 * The original CircleImageView and its theme/background/size remain unchanged.
 */
final class RefreshMotion264 extends d implements ValueAnimator.AnimatorUpdateListener {
    private final SwipeRefreshLayout owner;
    private final Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG);
    private boolean dragging, signalled, loading, tried;
    private float pull, phase;
    private ValueAnimator motion;
    private RefreshMotion264(SwipeRefreshLayout layout) {
        super(layout.getContext());
        owner = layout;
        ink.setStrokeCap(Paint.Cap.ROUND);
        ink.setStrokeJoin(Paint.Join.ROUND);
        a(1); // same stock default size/style.
    }

    static void install(SwipeRefreshLayout layout) {
        // Invoked before setColorSchemeColors / setProgressBackgroundColor / children,
        // not on every bind or gesture. Preserve exact container class (legacy code compares names).
        if (layout.C instanceof RefreshMotion264 || layout.v.getDrawable() != layout.C) return;
        RefreshMotion264 next = new RefreshMotion264(layout);
        layout.C.stop();
        layout.C = next;
        layout.v.setImageDrawable(next);
    }

    // Parent receives actual gesture end even if the nested child stops intercepting.
    // Do not consume events or alter active refresh; repair the stock ACTION_CANCEL path
    // (which returns false without finishSpinner for a direct pull).
    static void beforeTouch(SwipeRefreshLayout layout) {
        if (layout.isRefreshing()
                || !(layout.C instanceof RefreshMotion264)) return;
        RefreshMotion264 glyph=(RefreshMotion264)layout.C;
        if (glyph.dragging) layout.c();
    }
    static void afterTouch(SwipeRefreshLayout layout) {
        if (layout.isRefreshing()
                || !(layout.C instanceof RefreshMotion264)) return;
        RefreshMotion264 glyph=(RefreshMotion264)layout.C;
        if (!glyph.dragging) return;
        layout.q=false;
        layout.r=-1;
        layout.a(0f); // below fixed 64dp threshold; no user refresh dispatch.
    }

    // NicoRepo has an expressive circular header and a top pull indicator. Display only
    // one spinner while the real busy flag is true, with the header as a fallback.
    static void statusVisibility(View header, FeedRefresh209 wrapper, int requested) {
        if(requested==View.VISIBLE && wrapper!=null && wrapper.swipe instanceof SwipeRefreshLayout) {
            SwipeRefreshLayout layout=(SwipeRefreshLayout)wrapper.swipe;
            if(layout.isRefreshing() && layout.v.getVisibility()==View.VISIBLE) requested=View.GONE;
        }
        if(header.getVisibility()!=requested) header.setVisibility(requested);
    }
    static float unit(float f) { return f > 0f ? Math.min(1f, f) : 0f; }
    static float corner(float radius,float progress) {
        return radius * (1f - .68f*unit(progress));
    }
    @Override public void setArrowEnabled(boolean show) {
        final boolean wasPull=dragging;
        dragging=show;
        if (!show) {
            signalled=false;
            // Stock finishSpinner has already started this visual (non-notifying)
            // return. Retain position, cleanup listener and gesture ownership.
            Animation returnMotion=owner.N;
            if (wasPull && !owner.isRefreshing() && owner.v.getAnimation()==returnMotion) {
                returnMotion.setInterpolator(ExpressiveMotion264.fastSpatial());
                returnMotion.setDuration(ExpressiveMotion264.duration(owner, 180L));
            }
        }
        super.setArrowEnabled(show);
    }
    @Override public void setArrowScale(float scale) {
        // Stock normalized arrow distance is 0..1 (dead zone 40%, complete at threshold).
        // Keep direct following, no delayed interpolation on drag.
        pull=unit(scale);
        if (dragging && !signalled && pull >= 1f && !owner.isRefreshing()) {
            signalled=true; // latch even when feedback is suppressed; no retrigger on reversals
            if (ExpressiveMotion264.visible(owner)) {
                AccessibilityManager a=(AccessibilityManager) owner.getContext().getSystemService(Context.ACCESSIBILITY_SERVICE);
                if (a==null || !a.isTouchExplorationEnabled())
                    owner.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            }
        }
        super.setArrowScale(scale);
    }
    @Override public void setColorFilter(ColorFilter filter) {
        super.setColorFilter(filter);
        ink.setColorFilter(filter);
    }
    @Override public boolean setVisible(boolean visible, boolean restart) {
        boolean changed=super.setVisible(visible,restart);
        if (!visible) {
            stopMotion();
            tried=false;
        } else if (changed || restart) {
            tried=false;
            invalidateSelf();
        }
        return changed;
    }
    @Override public void start() {
        // Stock listener's refresh dispatch remains exactly once; this start is its visual state.
        if (loading) return;
        loading=true;
        dragging=false;
        tried=false;
        phase=0f;
        invalidateSelf();
    }
    @Override public void stop() {
        loading=dragging=signalled=tried=false;
        pull=phase=0f;
        stopMotion();
        super.stop(); // preserve ring bookkeeping and stock cleanup.
    }
    @Override public boolean isRunning() { return motion!=null && motion.isRunning(); }
    private void stopMotion() {
        if (motion!=null && motion.isStarted()) motion.cancel();
    }
    private void beginMotion() {
        if (tried || !owner.isRefreshing() || !ExpressiveMotion264.visible(owner.v)) return;
        tried=true;
        if (!ExpressiveMotion264.startEnabled(owner.v)) return;
        if (motion==null) {
            // Reuse the single stock animator already created by d; detach its unused ring listeners.
            motion=(ValueAnimator)d;
            motion.removeAllUpdateListeners();
            motion.removeAllListeners();
            motion.setDuration(1400);
            motion.setRepeatCount(ValueAnimator.INFINITE);
            motion.setInterpolator(new LinearInterpolator());
            motion.addUpdateListener(this);
        }
        motion.start();
    }
    @Override public void onAnimationUpdate(ValueAnimator frame) {
        if (!loading || !owner.isRefreshing() || !isVisible()
                || !ExpressiveMotion264.enabled(owner.v)) {
            // A hidden drawable can be redrawn when the tab/window becomes visible.
            if (!ExpressiveMotion264.visible(owner.v)) tried=false;
            phase=0f;stopMotion();invalidateSelf();
            return;
        }
        phase=unit(frame.getAnimatedFraction());
        invalidateSelf();
    }
    @Override public void draw(Canvas canvas) {
        final Rect b=getBounds();
        final float available=Math.min(b.width(),b.height());
        if (!(available>0)) return;
        if (loading && isVisible() && !isRunning()) beginMotion();
        // Real theme and alpha from current stock ring, no new color/elevation/gradient/bitmap.
        final int color=a.u;
        ink.setColor(color);
        ink.setAlpha((Color.alpha(color)*getAlpha()+127)/255);
        ink.setStyle(Paint.Style.STROKE);
        final float cx=b.exactCenterX(), cy=b.exactCenterY();
        final float r=available*.27f;
        ink.setStrokeWidth(available*.059f);
        int saved=canvas.save();
        if (loading) {
            // Inherently indeterminate. One softly breathing rounded-square contour,
            // one center dot. Symmetric 90deg rotation closes smoothly at repeat.
            float progress=1f-Math.abs(2f*phase-1f);
            progress=ExpressiveMotion264.fastEffects().getInterpolation(progress);
            final float rr=r*(.83f+.17f*progress);
            canvas.rotate(90f*phase,cx,cy);
            float c=corner(rr,.55f+.45f*progress);
            canvas.drawRoundRect(cx-rr,cy-rr,cx+rr,cy+rr,c,c,ink);
            ink.setStyle(Paint.Style.FILL);
            canvas.drawCircle(cx,cy,available*.044f,ink);
        } else {
            float rr=r*(.68f+.32f*pull), c=corner(rr,pull);
            canvas.drawRoundRect(cx-rr,cy-rr,cx+rr,cy+rr,c,c,ink);
            float a=rr*.46f, tip=cy+a*.64f;
            canvas.drawLine(cx,cy-a,cx,tip,ink);
            canvas.drawLine(cx,tip,cx-a*.64f,cy,ink);
            canvas.drawLine(cx,tip,cx+a*.64f,cy,ink);
        }
        canvas.restoreToCount(saved);
    }
}
