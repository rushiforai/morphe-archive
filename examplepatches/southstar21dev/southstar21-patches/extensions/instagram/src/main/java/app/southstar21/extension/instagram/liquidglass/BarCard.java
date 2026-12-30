package app.southstar21.extension.instagram.liquidglass;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.graphics.Outline;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;

import app.southstar21.extension.instagram.preview.RealBar;

/**
 * The user's bar alone: a live stage with their glass as it is set now, cut to the bar's own
 * outline (which also casts its shadow), the bar in the middle of the card. Through the glass the
 * stage's feed keeps moving. Built again (see {@link #fresh}) to show tabs added or taken away.
 */
@SuppressLint("ViewConstructor")
public final class BarCard extends FrameLayout {
    private Builds.Stage stage;
    private final boolean dark;

    /**
     * When the page sliding in settles (uptime ms): the live stage starts just before, so its
     * heavy first frame doesn't land in the slide. Set by the menu as a page slides in.
     */
    public static long slideEndsAt;
    /** Started outside a slide (the page made again in place): shown at once, no fade of its own. */
    private boolean atOnce;

    /** The cards on screen, so Lighter menu reaches them at once. */
    private static final java.util.Set<BarCard> ALIVE =
            java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());

    /** Lighter menu changed: live bars become stills, or move again. */
    public static void refreshAll() {
        boolean live = app.southstar21.extension.shared.settings.HeroView.lively();
        for (BarCard card : new java.util.ArrayList<>(ALIVE)) {
            if (card.stage == null || card.stage.preview == null) continue;
            if (live) card.stage.preview.unstill();
            else card.stage.preview.still();
        }
    }
    private final RectF shape = new RectF(), probe = new RectF();
    private float radius = -1f;

    private final ViewTreeObserver.OnPreDrawListener follow = () -> {
        follow();
        return true;
    };

    private BarCard(Activity activity, boolean dark) {
        super(activity);
        ALIVE.add(this);
        this.dark = dark;
        setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                if (radius < 0f) {
                    outline.setEmpty();
                    return;
                }
                outline.setRoundRect(Math.round(shape.left), Math.round(shape.top), Math.round(shape.right),
                        Math.round(shape.bottom), radius);
            }
        });
        setClipToOutline(true);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
    }

    /**
     * A new card with the glass and tabs as they are now. Takes the user's profile picture from
     * their real bar the first time, so the stage's profile tab is theirs.
     */
    public static BarCard fresh(Activity activity, boolean dark) {
        if (NavbarPreview.realAvatar == null) {
            RealBar real = RealBar.capture(activity);
            if (real != null) {
                Builds.useAvatar(real.avatar);
                real.picture.recycle();
            }
        }
        return new BarCard(activity, dark);
    }

    /** Whether the bar has been found and shows. */
    public boolean ready() {
        return radius >= 0f;
    }

    /**
     * Makes the live stage, once the page has slid in: starting it while the page moves made
     * the slide stutter. It fades in when its bar is found (see follow).
     */
    private void start() {
        if (stage != null || !isAttachedToWindow() || !(getContext() instanceof Activity)) return;
        stage = Builds.live((Activity) getContext(), Builds.barWidthDp((Activity) getContext()), 0, dark);
        stage.view.setAlpha(0f);
        addView(stage.view, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    /** Puts the bar in the middle of the card and the card's outline on it; read before every frame. */
    private void follow() {
        if (stage == null) return;
        float r = stage.barShape(probe);
        if (r < 0f || probe.width() <= 0f || getWidth() == 0) return;
        probe.offset(stage.view.getLeft(), stage.view.getTop());
        float dx = getWidth() / 2f - probe.centerX(), dy = getHeight() / 2f - probe.centerY();
        stage.view.setTranslationX(dx);
        stage.view.setTranslationY(dy);
        probe.offset(dx, dy);
        if (probe.equals(shape) && r == radius) return;
        shape.set(probe);
        boolean first = radius < 0f;
        radius = r;
        invalidateOutline();
        if (first) {
            if (atOnce) stage.view.setAlpha(1f);
            else stage.view.animate().alpha(1f).setDuration(180).start();
        }
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        getViewTreeObserver().addOnPreDrawListener(follow);
        long wait = slideEndsAt - android.os.SystemClock.uptimeMillis() - 70;
        atOnce = wait <= 0;
        if (atOnce) post(this::start);
        else postDelayed(this::start, wait);
    }

    @Override
    protected void onDetachedFromWindow() {
        getViewTreeObserver().removeOnPreDrawListener(follow);
        super.onDetachedFromWindow();
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        return true;
    }
}
