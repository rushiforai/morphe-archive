package app.template.extension.zalo.navigation;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;

import java.util.WeakHashMap;

/**
 * The dock keeps its size and its icons never move. What stretches is only the glass sheet: a translucent capsule
 * laid inside the dock's glass, behind the tabs, which grows 40% while a finger is down and springs back with two
 * soft bounces on release.
 */
final class DockGlassStretch {
    private DockGlassStretch() { }

    private static final float PRESSED_SCALE = 1.40f;
    private static final long STRETCH_MS = 130L;
    private static final long BOUNCE_MS = 280L;

    private static final WeakHashMap<View, Boolean> INSTALLED = new WeakHashMap<>();

    static void install(View glass, View dock) {
        if (!(glass instanceof ViewGroup group) || dock == null) return;
        if (INSTALLED.containsKey(dock)) return;
        INSTALLED.put(dock, Boolean.TRUE);

        View sheet = sheet(group.getContext());
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        params.gravity = Gravity.CENTER_VERTICAL;
        // Index 0: above the dock glass background, below the tab icons, so the icons stay untouched.
        group.addView(sheet, 0, params);
        sheet.setAlpha(0f);

        sheet.post(() -> {
            sheet.setPivotX(sheet.getWidth() * 0.5f);
            sheet.setPivotY(sheet.getHeight() * 0.5f);
        });

        attach(dock, sheet);
    }

    /** A soft capsule that reads as the glass sheet without capturing the dock into a second glass surface. */
    private static View sheet(Context context) {
        View view = new View(context);
        boolean dark = app.template.extension.zalo.ui.ZaloUi.isDarkMode(context);
        GradientDrawable capsule = new GradientDrawable();
        capsule.setShape(GradientDrawable.RECTANGLE);
        capsule.setCornerRadius(ZenLiquidGlass.dpf(context, ZenLiquidGlass.CAPSULE_RADIUS_DP));
        capsule.setColor(dark ? 0x8C1E2738 : 0x8CFFFFFF);
        capsule.setStroke(Math.max(1, ZenLiquidGlass.dp(context, 1)), dark ? 0x66FFFFFF : 0x33000000);
        view.setBackground(capsule);
        view.setClickable(false);
        view.setFocusable(false);
        view.setSoundEffectsEnabled(false);
        return view;
    }

    /**
     * Tabs are children, so a touch never reaches the dock container's own listener. Attach the observer to every
     * descendant as well; each one returns false, which keeps Zalo's click and the drag gesture untouched.
     */
    private static void attach(View view, View sheet) {
        view.setOnTouchListener((v, event) -> {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN -> stretch(sheet);
                case MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> release(sheet);
                default -> { }
            }
            return false;
        });
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                attach(group.getChildAt(i), sheet);
            }
        }
    }

    private static void stretch(View sheet) {
        if (!ValueAnimator.areAnimatorsEnabled()) {
            sheet.setAlpha(1f);
            sheet.setScaleX(PRESSED_SCALE);
            sheet.setScaleY(PRESSED_SCALE);
            return;
        }
        sheet.animate().cancel();
        sheet.animate().alpha(1f).setDuration(STRETCH_MS).start();
        sheet.animate()
            .scaleX(PRESSED_SCALE)
            .scaleY(PRESSED_SCALE)
            .setDuration(STRETCH_MS)
            .setInterpolator(new DecelerateInterpolator(1.4f))
            .start();
    }

    private static void release(View sheet) {
        if (!ValueAnimator.areAnimatorsEnabled()) {
            sheet.setAlpha(0f);
            sheet.setScaleX(1f);
            sheet.setScaleY(1f);
            return;
        }
        sheet.animate().cancel();
        sheet.animate()
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(BOUNCE_MS)
            .setInterpolator(new OvershootInterpolator(2.6f))
            .setListener(new AnimatorListenerAdapter() {
                @Override public void onAnimationEnd(Animator animation) {
                    sheet.setAlpha(0f);
                }
            })
            .start();
    }
}
