package app.southstar21.extension.instagram.navbuttons;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.graphics.Canvas;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import app.southstar21.extension.instagram.liquidglass.BarCard;
import app.southstar21.extension.instagram.preview.Changes;
import app.southstar21.extension.instagram.preview.Hero;
import app.southstar21.extension.instagram.settings.BooleanSetting;
import app.southstar21.extension.instagram.settings.Setting;
import app.southstar21.extension.shared.settings.Dims;
import app.southstar21.extension.shared.settings.Fluid;

/**
 * Navigation buttons' header: the user's own bar, with their glass as it is set and their
 * profile picture, live. A tab switched off or on: the bar as it is now springs in over the one
 * before, which fades away.
 */
@SuppressLint("ViewConstructor")
final class NavHero extends FrameLayout implements Changes {
    private final Activity activity;
    private final boolean dark;
    private final float density;
    private final Glow glow;
    private BarCard bar;

    /** The glow behind, and the capsule saying what changed. */
    private static final class Glow extends Hero {
        Glow(Activity activity) {
            super(activity, HideNavigationButtonsPatch.SETTINGS);
        }

        @Override
        protected String word(BooleanSetting s, boolean on) {
            return on ? "Hidden" : "Shown";
        }

        @Override
        protected void update(Setting setting) {
        }

        @Override
        protected void paintHero(Canvas c) {
            glow(c, w / 2f, 160f, 150f, 0xFF34C759, 1f);
        }
    }

    private NavHero(Activity activity) {
        super(activity);
        this.activity = activity;
        dark = Fluid.Palette.of(activity).dark;
        density = activity.getResources().getDisplayMetrics().density;
        glow = new Glow(activity);
        addView(glow, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        bar = add();
    }

    static View create(Activity activity) {
        return new NavHero(activity);
    }

    private BarCard add() {
        BarCard card = BarCard.fresh(activity, dark);
        card.setElevation(Dims.dp(density, 12));
        LayoutParams lp = new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Dims.dp(density, 180), Gravity.TOP);
        lp.topMargin = Dims.dp(density, 70);
        addView(card, lp);
        return card;
    }

    /** The bar being built for the latest change, until it takes over from {@link #bar}. */
    private BarCard pending;

    @Override
    public void changed(Setting setting) {
        glow.changed(setting);
        if (pending != null) removeView(pending);
        BarCard now = add();
        pending = now;
        now.setAlpha(0f);
        // Once the new bar is built and found: it comes in as the old one goes.
        Runnable[] wait = new Runnable[1];
        long start = android.os.SystemClock.uptimeMillis();
        wait[0] = () -> {
            if (pending != now) return;
            if (!now.ready() && android.os.SystemClock.uptimeMillis() - start < 1200) {
                postOnAnimation(wait[0]);
                return;
            }
            pending = null;
            BarCard before = bar;
            bar = now;
            now.setScaleX(0.94f);
            now.setScaleY(0.94f);
            now.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(380)
                    .setInterpolator(app.southstar21.extension.shared.settings.Motion.SPRING).start();
            before.animate().alpha(0f).scaleX(1.03f).scaleY(1.03f).setDuration(220)
                    .withEndAction(() -> removeView(before)).start();
        };
        postOnAnimation(wait[0]);
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        return true;
    }
}
