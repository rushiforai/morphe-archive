package app.southstar21.extension.instagram.liquidglass;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.graphics.Canvas;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import app.southstar21.extension.instagram.preview.Changes;
import app.southstar21.extension.instagram.preview.Hero;
import app.southstar21.extension.instagram.settings.Setting;
import app.southstar21.extension.shared.settings.Dims;
import app.southstar21.extension.shared.settings.Fluid;

/**
 * Navigation bar's header: the user's own bar alone, large, floating on a glow, live as it is set
 * now (a real stage with the stored style), so every change on the page shows on it at once.
 */
@SuppressLint("ViewConstructor")
public final class LiveGlassHero extends FrameLayout implements Changes {
    private final float density;
    private final View screen;
    private final Driver driver;

    /** The glow behind, and the screen's sway and bump, moved each frame. */
    private final class Driver extends Hero {
        final Spring bump = spring(0f, 180f, 0.55f);

        Driver(Activity activity) {
            super(activity, null);
        }

        void nudge(float to) {
            bump.to(to);
        }

        @Override
        protected void update(Setting setting) {
        }

        @Override
        protected boolean moves() {
            return animating();
        }

        @Override
        protected void paintHero(Canvas c) {
            glow(c, w / 2f, 160f, 160f, 0xFF5E5CE6, 1f);
            float s = 1.08f * (1f + 0.04f * bump.x);
            screen.setScaleX(s);
            screen.setScaleY(s);
            if (!animating()) return;
            // One clock for every such header: a page made again in place has its bar where the
            // one before was, so the two cross-fade without a double image.
            float t = SystemClock.uptimeMillis() / 1000f;
            // The bar floats: rising and settling, leaning a touch as it goes.
            screen.setTranslationY((float) Math.sin(t * 2 * Math.PI / 4.5) * 5f * density);
            screen.setRotationX((float) Math.sin(t * 2 * Math.PI / 4.5 + 0.8) * 6f);
        }
    }

    private LiveGlassHero(Activity activity) {
        super(activity);
        density = activity.getResources().getDisplayMetrics().density;
        driver = new Driver(activity);
        addView(driver, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        boolean dark = Fluid.Palette.of(activity).dark;
        // The bar alone, large, floating on the glow: its glass, its tabs, the feed moving through it.
        BarCard bar = BarCard.fresh(activity, dark);
        bar.setElevation(dp(14));
        bar.setCameraDistance(8000 * density);
        screen = bar;
        LayoutParams lp = new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(180), Gravity.TOP);
        lp.topMargin = dp(70);
        addView(bar, lp);
    }

    /** For Navigation bar's page. */
    static View bar(Activity activity) {
        return new LiveGlassHero(activity);
    }

    /** The bar's shadow and glow reach out of the page's sides: nothing up to the page's list may cut them. */
    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        ViewGroup v = this;
        for (int i = 0; i < 3; i++) {
            v.setClipChildren(false);
            v.setClipToPadding(false);
            if (!(v.getParent() instanceof ViewGroup)) return;
            v = (ViewGroup) v.getParent();
        }
    }

    @Override
    public void changed(Setting setting) {
        // The stage restyles itself from the stored settings; the screen gives a small nudge.
        driver.nudge(1f);
        postDelayed(() -> driver.nudge(0f), 140);
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        // A picture of the glass: the page scrolls through it.
        return true;
    }

    private int dp(float v) {
        return Dims.dp(density, v);
    }
}
