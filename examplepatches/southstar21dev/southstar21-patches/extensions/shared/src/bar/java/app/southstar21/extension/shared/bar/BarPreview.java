package app.southstar21.extension.shared.bar;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;

import java.util.ArrayList;
import java.util.List;

import app.southstar21.extension.shared.settings.BottomSheet;
import app.southstar21.extension.shared.settings.Dims;

/**
 * The real bar for the settings: the same controller, drawable and lens as the live one, over a
 * picture. It answers touches like the live bar, and draws only until it has come to rest.
 */
@SuppressLint("ViewConstructor")
final class BarPreview extends FrameLayout implements GarageStage {
    /** How many tabs the glides below are written for. */
    private static final int TABS = 5;
    /** Frames a settled stage draws before it stops (for the glass to settle). */
    private static final int STILL_FRAMES = 6;
    /** How long a stage that answers touches keeps drawing after one, on top of those frames. */
    private static final long SETTLE_NS = 1_300_000_000L;

    private final float density;
    private boolean dark;
    final BarView bar;
    private final Under under;
    private final BarController controller;
    private final BarStyle.Source source;
    private TouchRouter router;
    private long lastUserTouch;

    /** What the bar stands on. */
    private Bitmap picture;
    private long settleNs;
    private long settleUntil;
    private int stillFrames = STILL_FRAMES;

    // region Factories

    /** A still of a bar in {@code style} over a picture. */
    static BarPreview pictured(Activity activity, BarStyle style, Bitmap picture) {
        BarPreview preview = new BarPreview(activity, () -> style, picture);
        // The Glow bar starts as a pill: until it has grown out and its light is gone.
        if (style.expressive == ExpressiveLayout.GLOW) preview.settleNs = 2_200_000_000L;
        preview.controller.lens().setTiltStill(true);
        return preview;
    }

    /** In the middle of a picture {@code height} px high, whatever its gap to the screen's edge is. */
    BarPreview centeredIn(int height) {
        BarStyle style = source.get();
        if (!style.docked()) {
            ((LayoutParams) bar.getLayoutParams()).bottomMargin = Math.round(height / 2f
                    - (style.heightDp / 2f + style.bottomGapDp) * density);
        }
        return this;
    }

    /**
     * A stage: the bar drawn from {@code source} (a garage's draft, or the settings), answering
     * touches. {@link #changed()} draws it again.
     */
    static BarPreview stage(Activity activity, BarStyle.Source source, Bitmap picture) {
        BarPreview preview = new BarPreview(activity, source, picture);
        preview.settleNs = SETTLE_NS;
        preview.controller.lens().setTiltStill(true);
        preview.carryIn();
        return preview;
    }

    /**
     * A second stage that shows {@code source} on the same moment as {@code leader}: the theme, tab
     * and glide set on the leader carry over. The garage lays it over its stage, left of the
     * compare line, so both looks show side by side. Touches reach it only if its holder hands
     * them on.
     */
    static BarPreview twinOf(Activity activity, BarPreview leader, BarStyle.Source source) {
        BarPreview twin = new BarPreview(activity, source, leader.picture);
        twin.leader = leader;
        leader.twin = twin;
        twin.settleNs = leader.settleNs;
        twin.controller.lens().setTiltStill(true);
        twin.setDark(leader.dark);
        int tab = leader.bar.selectedIndex();
        twin.bar.select(tab < 0 ? null : twin.bar.tab(tab));
        // Taps reach both stages: one click sound.
        for (int i = 0; i < twin.bar.getChildCount(); i++) twin.bar.getChildAt(i).setSoundEffectsEnabled(false);
        return twin;
    }

    /** The stage this one keeps in step with ({@link #twinOf}), and the one keeping in step with this. */
    private BarPreview leader, twin;

    /**
     * The tab handed from one stage to the next: from the card to the garage as it opens, and back
     * as it closes, so the one growing out of or shrinking into the other shows the same thing.
     */
    private static int carryTab = -1;

    @Override
    public void carryOut() {
        carryTab = bar.selectedIndex();
    }

    /** Takes the handed over tab, if any. */
    void carryIn() {
        if (carryTab >= 0 && carryTab < bar.getChildCount()) bar.select(bar.tab(carryTab));
        carryTab = -1;
    }

    // endregion

    private BarPreview(Activity activity, BarStyle.Source source, Bitmap picture) {
        super(activity);
        this.picture = picture;
        this.source = source;
        density = getResources().getDisplayMetrics().density;
        dark = BarKit.app().dark(activity);
        setClipToOutline(true);
        setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), 20 * density);
            }
        });
        under = new Under(activity);
        addView(under, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        bar = new BarView(activity, new BarView.Taps() {
            @Override
            public void tap(BarView.Tab tab) {
                if (tab.model.opens) select(tab);
            }

            @Override
            public boolean hold(BarView.Tab tab) {
                return false;
            }
        });
        bar.setTabs(BarKit.app().previewTabs(activity));
        for (int i = 0; i < bar.getChildCount() && bar.selectedIndex() < 0; i++) {
            if (bar.tab(i).model.opens) bar.select(bar.tab(i));
        }
        addView(bar, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Dims.dp(density, BarView.HEIGHT_DP),
                Gravity.BOTTOM));
        controller = new BarController(bar, source);
        controller.setSide(BarKit.app().previewSide(activity), true);
        controller.forceDark(dark);
    }

    // region What it shows

    /** Something moves for a moment: draws again until that's done. */
    private void stir() {
        settleUntil = System.nanoTime() + settleNs;
        restill();
    }

    private boolean stirring() {
        return gliding || settleUntil != 0 && System.nanoTime() < settleUntil;
    }

    /** What it's drawn from changed: draw again until the glass has settled. */
    @Override
    public void changed() {
        if (source instanceof GarageKind.Draft) ((GarageKind.Draft) source).changed();
        if (twin != null) twin.changed();
        if (!stirring()) settleUntil = System.nanoTime() + settleNs;
        restill();
    }

    /** Draws again until it has settled. */
    private void restill() {
        stillFrames = STILL_FRAMES;
        if (!unseen) controller.freeze(false);
        under.invalidate();
    }

    /** Another picture behind the bar. */
    @Override
    public void setPicture(Bitmap bitmap) {
        if (twin != null) twin.setPicture(bitmap);
        picture = bitmap;
        changed();
    }

    @Override
    public void setDark(boolean dark) {
        if (twin != null) twin.setDark(dark);
        this.dark = dark;
        controller.forceDark(dark);
        changed();
    }

    @Override
    public boolean isDark() {
        return dark;
    }

    private void select(View tab) {
        if (tab.isSelected()) return;
        bar.select((BarView.Tab) tab);
        // Also without a touch, e.g. from a screen reader.
        stir();
    }

    @Override
    public View view() {
        return this;
    }

    @Override
    public void selectTab(float place) {
        if (twin != null) twin.selectTab(place);
        if (bar.getChildCount() > 0) select(bar.getChildAt(demoTab(Math.round(place * (TABS - 1)))));
    }

    @Override
    public void bar(RectF into) {
        into.set(controller.restingPill());
        into.offset(bar.getLeft(), bar.getTop());
    }

    /**
     * The tab a glide meant for five tabs uses on this bar: the same place along it, so one from the
     * second to the fourth still crosses the bar when it has fewer. Never a button that opens nothing.
     */
    private int demoTab(int index) {
        List<Integer> open = new ArrayList<>();
        for (int i = 0; i < bar.getChildCount(); i++) if (bar.tab(i).model.opens) open.add(i);
        int n = open.size();
        return n == 0 ? 0 : open.get(Math.round(index * (n - 1) / (float) (TABS - 1)));
    }

    /** The picture, filling the stage, its middle kept. Its frames are the stage's. */
    private final class Under extends View {
        private final RectF at = new RectF();
        private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);

        Under(Activity activity) {
            super(activity);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            Bitmap show = picture;
            if (show != null && !show.isRecycled()) {
                float w = getWidth(), h = getHeight();
                float k = Math.max(w / show.getWidth(), h / show.getHeight());
                float pw = show.getWidth() * k, ph = show.getHeight() * k;
                at.set((w - pw) / 2f, (h - ph) / 2f, (w + pw) / 2f, (h + ph) / 2f);
                canvas.drawBitmap(show, null, at, paint);
            }
            settle();
        }
    }

    /** Keeps the frames coming, which also keeps the glass running, until everything has settled. */
    private void settle() {
        if (stillFrames > 0) {
            if (!keepGoing()) return;
            if (!stirring()) stillFrames--;
            under.postInvalidateOnAnimation();
        } else {
            // Settled: the glass stops following the page's frames too.
            controller.freeze(true);
        }
    }

    // endregion

    // region Out of sight

    /**
     * Paused because nobody can see it: scrolled out of its page, its page put away or covered
     * by another window of ours. One that still moves stops until it can be seen again (see {@link #keepGoing}).
     */
    private boolean unseen;
    /** How many windows of ours cover this stage's window (see {@link #cover}). */
    private int covers;
    private final android.graphics.Rect seenRect = new android.graphics.Rect();
    private android.view.ViewTreeObserver watchedTree;
    /** While paused: each frame its window draws (a scroll, a page sliding), whether it shows again. */
    private final android.view.ViewTreeObserver.OnPreDrawListener seenWatch = () -> {
        if (unseen && canBeSeen()) wake();
        return true;
    };

    /** Every stage on a window, for {@link #cover}. */
    private static final java.util.Set<BarPreview> ON_WINDOW =
            java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());

    static {
        // The shared sheets pause the stages they cover. Set as the first stage can exist, so
        // before any sheet could cover one.
        BottomSheet.stages = new BottomSheet.Stages() {
            @Override
            public Object cover(View card) {
                return coverUnder(card);
            }

            @Override
            public void uncover(Object covered) {
                BarPreview.uncover(covered);
            }
        };
    }

    /**
     * A full screen window of ours ({@code over}: a garage) now covers the windows
     * under it: their stages pause until {@link #uncover}. Returns what to pass to it.
     */
    static Object cover(View over) {
        View top = over.getRootView();
        List<BarPreview> under = new ArrayList<>();
        for (BarPreview p : ON_WINDOW) {
            if (p.getRootView() == top) continue;
            p.covers++;
            under.add(p);
        }
        return under;
    }

    /**
     * A sheet of ours ({@code card}, on a window of its own) now hides the stages under it that
     * it covers completely: they pause until {@link #uncover}. Returns what to pass to it.
     */
    static Object coverUnder(View card) {
        View top = card.getRootView();
        int[] at = new int[2];
        card.getLocationOnScreen(at);
        android.graphics.Rect over = new android.graphics.Rect(at[0], at[1], at[0] + card.getWidth(), at[1] + card.getHeight());
        android.graphics.Rect seen = new android.graphics.Rect();
        List<BarPreview> under = new ArrayList<>();
        for (BarPreview p : ON_WINDOW) {
            if (p.getRootView() == top || !p.isAttachedToWindow() || !p.getGlobalVisibleRect(seen)) continue;
            // The visible part, from the window onto the screen.
            p.getRootView().getLocationOnScreen(at);
            seen.offset(at[0], at[1]);
            if (!over.contains(seen)) continue;
            p.covers++;
            under.add(p);
        }
        return under;
    }

    /** The cover {@link #cover} returned has gone (or is about to): the stages under it go on. */
    @SuppressWarnings("unchecked")
    static void uncover(Object covered) {
        if (!(covered instanceof List)) return;
        for (BarPreview p : (List<BarPreview>) covered) {
            if (p.covers > 0) p.covers--;
            if (p.covers == 0 && p.unseen && p.canBeSeen()) p.wake();
        }
    }

    private boolean canBeSeen() {
        return covers == 0 && isAttachedToWindow() && getWindowVisibility() == VISIBLE && isShown()
                && getGlobalVisibleRect(seenRect);
    }

    /**
     * Where a stage would ask for its next frame: whether to, or, out of sight, pauses it
     * (its glass too) until it can be seen again.
     */
    boolean keepGoing() {
        if (canBeSeen()) {
            if (unseen) wake();
            return true;
        }
        if (!unseen) {
            unseen = true;
            controller.freeze(true);
            watch();
        }
        return false;
    }

    /** Can be seen again: goes on from where it stopped. */
    private void wake() {
        unseen = false;
        unwatch();
        restill();
        if (isAttachedToWindow() && gliding) postTicker();
    }

    private void watch() {
        android.view.ViewTreeObserver tree = getViewTreeObserver();
        if (tree == watchedTree) return;
        unwatch();
        if (!tree.isAlive()) return;
        tree.addOnPreDrawListener(seenWatch);
        watchedTree = tree;
    }

    private void unwatch() {
        if (watchedTree != null && watchedTree.isAlive()) watchedTree.removeOnPreDrawListener(seenWatch);
        watchedTree = null;
    }

    // endregion

    @Override
    protected void onSizeChanged(int w, int h, int oldW, int oldH) {
        super.onSizeChanged(w, h, oldW, oldH);
        // Draws again until the glass has settled at the new size.
        restill();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (router == null) {
            controller.install(true);
            router = new TouchRouter(super::dispatchTouchEvent, controller.lens());
        }
        ON_WINDOW.add(this);
        // Put on a window again: see from its first frame whether it can be seen.
        unseen = false;
        if (gliding) postTicker();
        // A settled one put back on a page only draws once, with what it showed: settling it again
        // would draw the glass of every still on the page for several frames at once, right as the
        // page slides back in.
        if (stillFrames != 0) restill();
    }

    @Override
    protected void onDetachedFromWindow() {
        android.view.Choreographer.getInstance().removeFrameCallback(ticker);
        tickerPosted = false;
        ON_WINDOW.remove(this);
        unwatch();
        super.onDetachedFromWindow();
    }

    // region Acting out a press

    private static final long GLIDE_MS = 2600;
    private boolean gliding;
    private long glideStart, glideCycle;
    private int glideStep;
    private float glideX = Float.NaN;

    /**
     * Acts out a press and a glide along the bar, over and over, for settings that only show
     * while a tab is pressed or dragged. Pauses while the preview itself is touched.
     */
    @Override
    public void glide(boolean on) {
        if (twin != null) twin.glide(on);
        if (gliding == on) return;
        gliding = on;
        stir();
        if (on) {
            // A twin glides on the very same beat as its leader.
            glideStart = leader != null && leader.gliding ? leader.glideStart : System.nanoTime();
            glideCycle = -1;
            glideStep = 0;
            if (isAttachedToWindow()) postTicker();
        } else if (glideStep == 1 && !Float.isNaN(glideX) && router != null) {
            controller.lens().endDrag(glideX);
            glideStep = 2;
        }
    }

    private void glideTick() {
        if (router == null) return;
        if (lastUserTouch != 0 && System.nanoTime() - lastUserTouch < 2_500_000_000L) return;
        GlassLens lens = controller.lens();
        long ms = (System.nanoTime() - glideStart) / 1_000_000L;
        long c = ms / GLIDE_MS, t = ms % GLIDE_MS;
        if (c != glideCycle) {
            glideCycle = c;
            glideStep = 0;
        }
        int from = demoTab(c % 2 == 0 ? 1 : 3), to = demoTab(c % 2 == 0 ? 3 : 1);
        float x0 = lens.tabCenterX(from), x1 = lens.tabCenterX(to);
        if (Float.isNaN(x0) || Float.isNaN(x1)) return;
        // Pressed for a moment, a glide, a moment held at the end, then let go.
        if (glideStep == 0 && t >= 250) {
            glideStep = 1;
            glideX = x0;
            lens.beginPress(x0);
        } else if (glideStep == 1 && t >= 700 && t < 1700) {
            float f = (t - 700) / 1000f;
            f = f * f * (3 - 2 * f);
            glideX = x0 + (x1 - x0) * f;
            lens.dragTo(glideX);
        } else if (glideStep == 1 && t >= 2150) {
            glideStep = 2;
            lens.endDrag(x1);
        }
    }

    private boolean tickerPosted;

    private void postTicker() {
        if (tickerPosted) return;
        tickerPosted = true;
        android.view.Choreographer.getInstance().postFrameCallback(ticker);
    }

    /** Moves the glide on once a frame, before drawing. */
    private final android.view.Choreographer.FrameCallback ticker = new android.view.Choreographer.FrameCallback() {
        @Override
        public void doFrame(long frameTimeNanos) {
            if (!isAttachedToWindow() || !gliding || unseen) {
                tickerPosted = false;
                return;
            }
            glideTick();
            android.view.Choreographer.getInstance().postFrameCallback(this);
        }
    };

    // endregion

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        lastUserTouch = System.nanoTime();
        stir();
        // Like the live bar: taps go to the tabs, a drag along the bar glides the selection.
        boolean handled = router != null ? router.dispatchTouchEvent(event) : super.dispatchTouchEvent(event);
        // A press on the lens is the lens's until the finger lifts: a page scrolling under it would
        // otherwise take the drag as soon as the finger drifts up or down, and the lens would snap back.
        if (router != null && event.getActionMasked() == MotionEvent.ACTION_DOWN && controller.lens().claimedDown
                && getParent() != null) {
            getParent().requestDisallowInterceptTouchEvent(true);
        }
        return handled;
    }
}
