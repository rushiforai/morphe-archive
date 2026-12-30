package app.southstar21.extension.shared.bar;

import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;

import app.southstar21.extension.shared.liquidglass.BackdropSampler;
import app.southstar21.extension.shared.liquidglass.SurfaceSnapshots;
import app.southstar21.extension.shared.settings.Dims;

/**
 * Makes a row of tabs the floating bar and keeps it so: its background is the glass, the selection
 * lies over it and a blur fades in behind it towards the bottom edge. On each pre-draw it follows
 * the settings, the insets and what is behind the bar.
 * <p>
 * The bar's siblings below it are what shows through the glass, so its parent has to hold the
 * pages too, and they have to run on under it.
 */
final class BarController implements ViewTreeObserver.OnPreDrawListener, Guard.Frame {
    /** On tablets and landscape the pill stops growing at this width. */
    private static final int MAX_PILL_WIDTH_DP = 520;

    private final BarView bar;
    private final BarStyle.Source styleSource;
    private final GlassDrawable glass;
    private final GlassLens lens;
    private final BackdropSampler sampler;
    /** Copies of videos playing under the bar, which the glass can't record (see SurfaceSnapshots). */
    private final SurfaceSnapshots snapshots;
    private final android.graphics.RectF snapshotRegion = new android.graphics.RectF();
    private final android.graphics.Rect sampleRect = new android.graphics.Rect();
    private final float density;
    /** Progressive blur behind the pill. */
    private EdgeBlurView bottomBlur;
    private final int[] location = new int[2];
    /** How far the bar's parent stops short of the screen bottom for the navigation bar. */
    private int bottomInset;

    /** The height given to the bar. */
    private int appliedHeight = Integer.MIN_VALUE;
    /** The room kept clear at the bar's sides and bottom for the system, as last applied. */
    private int clearLeft = -1, clearRight = -1, clearBottom = -1;
    private int appliedForWidth = -1;
    /** The BarStyle version the shadow was last applied for. */
    private int appliedStyleVersion = -1;
    /** The sizes and margins the padding was last applied for. */
    private long appliedGeometry = Long.MIN_VALUE;
    /** The width the Expressive bar asked for when the padding was last applied. */
    private int appliedExpressiveWidth;
    /** Driving a preview in the settings rather than the app's bar. */
    private boolean preview;
    /** After an error the glass stopped for good, and isn't put back on a new attach. */
    final Guard guard = new Guard(this::stopped);
    /** This pre-draw changed a size or margin, so the frame about to be drawn is stale. */
    private boolean relaidOut;
    private int skippedFrames;
    private static final int MAX_SKIPPED_FRAMES = 2;
    /** The selected tab last frame, to notice a page switch. */
    private View lastTab;
    /** After a page switch, the videos under the bar aren't copied for this long. */
    private static final long SWITCH_COPY_PAUSE_MS = 300;
    /** Told once a pre-draw threw, when the bar can't go on (see {@link FloatingBar}). */
    Runnable onFailed;

    BarController(BarView bar) {
        this(bar, BarStyle::get);
    }

    /** @param styleSource where the bar's look comes from: the settings, or a garage's draft */
    BarController(BarView bar, BarStyle.Source styleSource) {
        this.styleSource = styleSource;
        this.bar = bar;
        this.density = bar.getResources().getDisplayMetrics().density;
        this.glass = new GlassDrawable(bar, density, styleSource);
        this.lens = new GlassLens(bar.getContext(), bar, glass, density, styleSource);
        this.sampler = new BackdropSampler(bar, glass::setBackdropLuminance);
        this.snapshots = new SurfaceSnapshots(bar);
        glass.setSnapshots(snapshots);
        bar.beside = lens::tabUnder;
    }

    GlassLens lens() {
        return lens;
    }

    /**
     * Installs on the bar, which has to have its parent by now.
     *
     * @param preview a preview in the settings: the caller routes touches to the lens itself,
     *                and the backdrop isn't sampled (the window behind is the app's)
     */
    void install(boolean preview) {
        this.preview = preview;
        lens.setPreview(preview);
        lens.setBelowScreen(() -> bottomInset);
        lens.guard = guard;
        bar.guard = guard;
        bar.setBackground(glass);

        FrameLayout parent = (FrameLayout) bar.getParent();
        FrameLayout.LayoutParams over = new FrameLayout.LayoutParams((FrameLayout.LayoutParams) bar.getLayoutParams());
        over.height += lens.extraTop;
        parent.addView(lens, parent.indexOfChild(bar) + 1, over);
        // In the southstar21 style the pressed drop swells past the bar's top and bottom.
        if (parent.getClipChildren()) parent.setClipChildren(false);
        bottomBlur = new EdgeBlurView(bar.getContext(), density);
        bottomBlur.setSnapshots(snapshots);
        bottomBlur.guard = guard;
        parent.addView(bottomBlur, parent.indexOfChild(bar),
                new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, Gravity.BOTTOM));

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            // Soft system shadow cast by the pill outline. The glass is opaque on 12+, so the
            // shadow can't show through it (on older versions the tint is translucent: skip).
            bar.setOutlineProvider(new android.view.ViewOutlineProvider() {
                @Override
                public void getOutline(View view, android.graphics.Outline outline) {
                    android.graphics.RectF pill = glass.getPill();
                    outline.setRoundRect(Math.round(pill.left), Math.round(pill.top),
                            Math.round(pill.right), Math.round(pill.bottom), glass.cornerRadius());
                    outline.setAlpha(Math.min(1f, styleSource.get().shadow));
                }
            });
            // Elevation (and the lens above it) is set from the Shadow setting in enforceGeometry().
            lens.setOutlineProvider(null);
        }

        android.view.Window window = BackdropSampler.windowOf(bar.getContext());
        if (window != null && !preview) TouchRouter.install(window, lens);

        if (!preview) REAL.add(this);
        if (bar.isAttachedToWindow()) bar.getViewTreeObserver().addOnPreDrawListener(this);
        bar.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
                if (guard.broken()) return;
                v.getViewTreeObserver().removeOnPreDrawListener(BarController.this);
                v.getViewTreeObserver().addOnPreDrawListener(BarController.this);
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
                v.getViewTreeObserver().removeOnPreDrawListener(BarController.this);
                glass.discardRecordings();
            }
        });
        if (!preview) bar.postDelayed(rehearse, REHEARSE_MS);
        enforce(true);
    }

    /** After the app's own start (see {@link GlassLens#rehearse}). */
    private static final long REHEARSE_MS = 2000;
    private final Runnable rehearse = this::rehearse;

    private void rehearse() {
        if (guard.broken()) return;
        try {
            if (!lens.rehearse()) bar.postDelayed(rehearse, REHEARSE_MS);
        } catch (Throwable t) {
            guard.caught(t);
        }
    }

    /** Takes everything it put beside the bar away again. The bar itself is its owner's. */
    void uninstall() {
        bar.getViewTreeObserver().removeOnPreDrawListener(this);
        guard.close();
        REAL.remove(this);
        bar.removeCallbacks(sampleLater);
        bar.removeCallbacks(rehearse);
        for (View v : new View[]{lens, bottomBlur, topBlur}) {
            if (v != null && v.getParent() instanceof ViewGroup) ((ViewGroup) v.getParent()).removeView(v);
        }
        if (behind != null && behind.owner == this) behind.owner = null;
    }

    /** An error in the bar's own code, wherever it was: told once, and the bar goes. */
    private void stopped(Throwable error) {
        BarKit.report("Floating bar", error);
        // Not from here: this may be in the middle of a frame, over the very views that go.
        if (onFailed != null) bar.post(onFailed);
    }

    /** What the app says is behind the bar (see {@link BarBackdrop}); null for the host's views below it. */
    void setBackdrop(BarBackdrop backdrop) {
        if (behind == backdrop) return;
        if (behind != null) behind.owner = null;
        behind = backdrop;
        if (backdrop != null) backdrop.owner = this;
        glass.setBehind(backdrop);
        bottomBlur.setBehind(backdrop);
        if (topBlur != null) topBlur.setBehind(backdrop);
        snapshots.lookIn(backdrop != null ? backdrop.content() : null);
        wake();
    }

    private BarBackdrop behind;

    ViewGroup host() {
        return (ViewGroup) bar.getParent();
    }

    /** Asks for a frame, on which the glass is drawn again. */
    void backdropChanged() {
        bar.postInvalidateOnAnimation();
    }

    /** Something changed that no view behind the bar shows (a setting, the theme): redraw. */
    void refresh() {
        if (guard.broken()) return;
        wake();
        glass.recolor();
        bar.redraw();
        bar.invalidate();
        lens.invalidate();
        if (bottomBlur != null) bottomBlur.invalidate();
        if (topBlur != null) topBlur.invalidate();
    }

    /** A still preview that has settled: nothing it shows changes, so its frames are skipped. */
    private boolean frozen;

    void freeze(boolean frozen) {
        if (this.frozen == frozen) return;
        this.frozen = frozen;
        // A frozen preview draws nothing new: the glint mustn't redraw it either.
        lens.setTiltFrozen(frozen);
        if (!frozen) glass.invalidateSelf();
    }

    /** The app's own bars (not previews), for {@link #pauseReal}. */
    private static final java.util.Set<BarController> REAL =
            java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());
    /**
     * What covers the app right now (the settled settings menu): each a view of ours on a window
     * over it. Weak, and checked every frame (see {@link #pausedByCover}), so a cover that went
     * away without saying so (its window torn down with a recreated activity) can't keep the
     * bars paused.
     */
    private static final java.util.Set<View> COVERS =
            java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());
    /** This bar sat out its last frame for a cover (see {@link #pausedByCover}). */
    private boolean paused;

    /**
     * While something of ours covers the app completely (the settings menu, settled), its bar
     * has nothing to show anyone: it stops following what's behind it. {@code cover} is a view
     * of the covering window; covers can stack, and the last one gone wakes the bars, which
     * catch up on their next frame. A cover only pauses the bars of its own activity, and only
     * while it is attached and shown.
     */
    static void pauseReal(View cover, boolean pause) {
        if (cover == null) return;
        if (pause) {
            if (!COVERS.add(cover)) return;
            // The glint needs no sensor while nobody sees the bar.
            for (BarController c : new java.util.ArrayList<>(REAL)) {
                if (c.pausedByCover()) c.setPaused(true);
            }
            return;
        }
        if (!COVERS.remove(cover)) return;
        for (BarController c : new java.util.ArrayList<>(REAL)) {
            if (c.paused && !c.pausedByCover()) c.setPaused(false);
        }
    }

    /** Whether a live cover in this bar's activity hides it. Drops covers that have gone. */
    private boolean pausedByCover() {
        if (COVERS.isEmpty()) return false;
        android.app.Activity mine = activityOf(bar.getContext());
        boolean covered = false;
        for (java.util.Iterator<View> it = COVERS.iterator(); it.hasNext(); ) {
            View cover = it.next();
            if (cover == null) continue;
            if (!cover.isAttachedToWindow()) {
                it.remove();
                continue;
            }
            if (mine != null && activityOf(cover.getContext()) == mine && cover.isShown()) covered = true;
        }
        return covered;
    }

    private void setPaused(boolean paused) {
        if (this.paused == paused) return;
        this.paused = paused;
        lens.setTiltPaused(paused);
        if (!paused) wake();
    }

    static android.app.Activity activityOf(android.content.Context context) {
        while (context instanceof android.content.ContextWrapper) {
            if (context instanceof android.app.Activity) return (android.app.Activity) context;
            context = ((android.content.ContextWrapper) context).getBaseContext();
        }
        return null;
    }

    /** Back from a pause: catch up on whatever changed behind the bar meanwhile. */
    private void wake() {
        forceFrames(WAKE_FRAMES);
        glass.invalidateSelf();
    }

    /**
     * The app's bar redraws its glass on the frames where what's behind it changed (see
     * onPreDraw). A few events (back from a pause, a relayout of ours) also redraw it for this
     * many frames after, for what moves on once they're done.
     */
    private static final int WAKE_FRAMES = 4;
    /** Frames still to redraw the glass on whether or not anything changed (see {@link #forceFrames}). */
    private int forcedFrames;

    private void forceFrames(int frames) {
        if (forcedFrames < frames) forcedFrames = frames;
    }

    /** Takes one sample of what's behind the bar once changes have stopped (see onPreDraw). */
    private final Runnable sampleLater = this::sampleSettled;
    private boolean samplePosted;
    /** When (uptime ms) something behind the bar last changed. */
    private long lastChange;
    /** A sample is taken this long after the last change. */
    private static final long SETTLED_SAMPLE_MS = 150;

    private void sampleSoon() {
        lastChange = android.os.SystemClock.uptimeMillis();
        if (samplePosted) return;
        samplePosted = true;
        bar.postDelayed(sampleLater, SETTLED_SAMPLE_MS);
    }

    private void sampleSettled() {
        samplePosted = false;
        if (guard.broken()) return;
        long since = android.os.SystemClock.uptimeMillis() - lastChange;
        if (since < SETTLED_SAMPLE_MS) {
            samplePosted = true;
            bar.postDelayed(sampleLater, SETTLED_SAMPLE_MS - since);
            return;
        }
        if (paused || !bar.isAttachedToWindow() || bar.getVisibility() != View.VISIBLE
                || styleSource.get().solid) return;
        glass.getPill().round(sampleRect);
        // What the window shows now has the last change in it: the samples taken while it
        // changed copied the frame before.
        if (!sampler.sampleNow(sampleRect, dp(20))) {
            samplePosted = true;
            bar.postDelayed(sampleLater, 50);
        }
    }

    @Override
    public boolean onPreDraw() {
        // Every preview on a page hears every frame the page draws; a settled still sits them out.
        return frozen || guard.frame(this);
    }

    @Override
    public boolean there() {
        return host() != null;
    }

    @Override
    public boolean beforeFrame() {
        // One that's hidden (a preview's page put away, the garage's twin while there's no line, the
        // app's own container the bar stands in) shows nothing: invalidating its glass would only keep its window drawing empty frames.
        if (preview ? !bar.isShown() : !host().isShown()) return true;
        if (!preview) {
            // Covered by the settled menu: nobody sees the bar. Checked every frame, so a cover
            // that went away without a word (its window torn down) never leaves it stopped.
            if (pausedByCover()) {
                setPaused(true);
                return true;
            }
            setPaused(false);
        }
        // The app's bar redraws its glass only on the frames where what's behind it changed (a
        // view below the bar invalidated, scrolled or moved). Invalidating it from here asks for
        // another frame, so doing it on frames where nothing changed would keep the window
        // drawing. Our own views (the lens, the bar's tint and glint, the edge blur) don't count:
        // they ask for their own frames. Checked before anything here invalidates.
        boolean live = true;
        boolean forced = true;
        boolean barDirty = false;
        if (!preview) {
            barDirty = bar.isDirty();
            forced = forcedFrames > 0;
            live = contentChanged(forced);
            if (forced) {
                forcedFrames--;
                live = true;
            }
        }
        relaidOut = false;
        enforce(live);
        // A solid bar shows nothing of what's behind it: no copies, redraws or sampling for it.
        boolean solid = styleSource.get().solid;
        if (bar.getVisibility() == View.VISIBLE && !preview && !solid) {
            // Copy the videos under the bar, its glass and lens (which pokes out above it) and
            // the edge blur, down to the bottom of the screen.
            ViewGroup parent = (ViewGroup) bar.getParent();
            float top = bar.getTop() + bar.getTranslationY() - dp(100);
            snapshotRegion.set(bar.getLeft(), top, bar.getRight(), Math.max(top, parent.getHeight() + bottomInset));
            // A copy of a playing video changes every frame without the views knowing.
            if (!live && snapshots.copying(snapshotRegion)) {
                live = true;
                if (bottomBlur != null && bottomBlur.getVisibility() == View.VISIBLE) bottomBlur.invalidate();
            }
            if (live) snapshots.update(snapshotRegion);
        }
        if (bar.getVisibility() == View.VISIBLE && !solid && live) {
            // Content behind the bar may have changed this frame: record it again.
            glass.invalidateSelf();
        }
        // The solid bar's lens shows nothing of what's behind the bar, only the bar itself.
        lens.sync((live && !solid) || barDirty);
        View tab = lens.selectedTabView();
        if (tab != lastTab) {
            boolean switched = lastTab != null && tab != null;
            lastTab = tab;
            if (switched && !preview) {
                // A new page is coming in: keep video copies off the render thread while it draws.
                SurfaceSnapshots.pauseCopies(SWITCH_COPY_PAUSE_MS);
            }
        }
        if (bar.getVisibility() == View.VISIBLE && !preview && !solid && live) {
            glass.getPill().round(sampleRect);
            sampler.maybeSample(sampleRect, dp(20));
            // These samples copy the frame before this one: one more once it has settled.
            sampleSoon();
        }
        // A size or margin changed: the frames after it may still move things.
        if (relaidOut && !preview) forceFrames(WAKE_FRAMES);
        // A frame drawn now would still show the old layout. Skip it and draw once the new layout
        // is in; the cap keeps this from ever stalling drawing. A preview draws every frame, which
        // keeps a slider being dragged in step with the finger.
        if (relaidOut && !preview && skippedFrames < MAX_SKIPPED_FRAMES) {
            skippedFrames++;
            return false;
        }
        skippedFrames = 0;
        return true;
    }

    /** The state of the views below the bar last frame (see {@link #contentChanged}). */
    private long contentState;

    /**
     * Whether what the glass shows may have changed since the last frame: a view below the bar
     * (the pages) was invalidated, scrolled or moved, or one came or went, or the bar itself
     * moved. Their positions and looks are compared too, as changing them doesn't mark the view
     * itself dirty. Only what was redrawn near the bar counts (see {@link ChangeWatch}).
     *
     * @param forced the frame is redrawn anyway: only keep the bookkeeping up to date
     */
    private boolean contentChanged(boolean forced) {
        ViewGroup parent = (ViewGroup) bar.getParent();
        int barIndex = parent.indexOfChild(bar);
        boolean changed = false;
        boolean dirty = false;
        long state = barIndex;
        for (int i = 0; i < barIndex && behind == null; i++) {
            View child = parent.getChildAt(i);
            if (child instanceof EdgeBlurView) continue;
            if (child.isDirty()) dirty = true;
            state = state * 31 + System.identityHashCode(child);
            state = state * 31 + child.getVisibility();
            state = state * 31 + child.getLeft();
            state = state * 31 + child.getTop();
            state = state * 31 + child.getRight();
            state = state * 31 + child.getBottom();
            state = state * 31 + Float.floatToIntBits(child.getTranslationX());
            state = state * 31 + Float.floatToIntBits(child.getTranslationY());
            state = state * 31 + Float.floatToIntBits(child.getAlpha());
            state = state * 31 + Float.floatToIntBits(child.getScaleX());
            state = state * 31 + Float.floatToIntBits(child.getScaleY());
        }
        // The bar moved over what's behind it (slid away by another patch, say): what shows through
        // it is somewhere else now.
        state = state * 31 + bar.getLeft();
        state = state * 31 + bar.getTop();
        state = state * 31 + Float.floatToIntBits(bar.getTranslationX());
        state = state * 31 + Float.floatToIntBits(bar.getTranslationY());
        // The glass, the lens poking out above it and the blur along the bottom of the screen.
        // All a solid bar shows of the page is that blur.
        float top = styleSource.get().solid ? parent.getHeight() : bar.getTop() + bar.getTranslationY() - dp(100);
        if (bottomBlur != null && bottomBlur.getVisibility() == View.VISIBLE) {
            top = Math.min(top, bottomBlur.getTop() + bottomBlur.getTranslationY());
        }
        watchRegion.set(0, top, parent.getWidth(), parent.getHeight() + bottomInset);
        if (behind != null) {
            // The host may move over it, with the app's own container.
            parent.getLocationInWindow(location);
            state = (state * 31 + location[0]) * 31 + location[1];
            changed = behind.takeChange(parent, watchRegion);
        }
        if (state != contentState) {
            contentState = state;
            changed = true;
        }
        topLive = changed || forced;
        if (topLive) {
            contentWatch.markChanged();
            topWatch.markChanged();
            return true;
        }
        if (!dirty) return false;
        if (topEdge > 0 && topBlur != null) {
            watchRegion.bottom = topBlur.getHeight();
            watchRegion.top = 0;
            topLive = topWatch.changed(parent, 0, barIndex, watchRegion, null);
            watchRegion.set(0, top, parent.getWidth(), parent.getHeight() + bottomInset);
        }
        return contentWatch.changed(parent, 0, barIndex, watchRegion, null);
    }

    /** What changed near the bar (see {@link #contentChanged}). */
    private final ChangeWatch contentWatch = new ChangeWatch();
    /** The same at the screen's top, looked at only while there's a band there. */
    private final ChangeWatch topWatch = new ChangeWatch();
    private boolean topLive;
    private final android.graphics.RectF watchRegion = new android.graphics.RectF();
    /** @param live whether what's behind the bar may have changed this frame (see onPreDraw) */
    private void enforce(boolean live) {
        boolean dark = isDark();
        glass.setDark(dark);
        bar.setDark(dark);
        updateSystemBarInsets();
        enforceGeometry();
        stepSide();
        // Before the blur, so it sees this frame's slide.
        lens.applyScrollHide();
        enforceEdgeBlur(live, dark);
        enforceTopEdge(dark);
    }

    /** The band behind the status bar and that one's height, for an app that asked for it: else null and 0. */
    private EdgeBlurView topBlur;
    private int topEdge;
    private static final long TOP_FADE_MS = 150;

    void setTopEdge(int statusBar) {
        if (topEdge == statusBar || preview) return;
        topEdge = statusBar;
        if (topBlur == null) {
            topBlur = new EdgeBlurView(bar.getContext(), density, true);
            topBlur.guard = guard;
            topBlur.setBehind(behind);
            topBlur.setAlpha(0f);
            topBlur.setVisibility(View.GONE);
            host().addView(topBlur, host().indexOfChild(bottomBlur),
                    new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, Gravity.TOP));
        }
        topBlur.animate().cancel();
        if (statusBar > 0) {
            topBlur.setVisibility(View.VISIBLE);
            topBlur.animate().alpha(1f).setDuration(TOP_FADE_MS).withEndAction(null);
        } else {
            topBlur.animate().alpha(0f).setDuration(TOP_FADE_MS).withEndAction(() -> topBlur.setVisibility(View.GONE));
        }
        forceFrames(WAKE_FRAMES);
    }

    private void enforceTopEdge(boolean dark) {
        if (topBlur == null || topBlur.getVisibility() != View.VISIBLE) return;
        BarStyle style = styleSource.get();
        topBlur.setLip(style.edgeOnly);
        topBlur.setPlain(!style.frostedEdge);
        topBlur.setDark(dark, BarKit.app().page(dark));
        // On its way out it keeps the height it had.
        int height = topEdge > 0 ? topEdge + topBlur.tailPx() : topBlur.getLayoutParams().height;
        if (topBlur.getLayoutParams().height != height) {
            topBlur.getLayoutParams().height = height;
            topBlur.requestLayout();
            relaidOut = true;
        }
        // Without the blur nothing in it is the page's.
        if (topLive && style.frostedEdge) topBlur.invalidate();
    }

    private android.view.WindowInsets reachInsets;
    private int reach;
    /** The room below the host its parents were last let draw in. */
    private int unclippedFor;

    /**
     * Where the bar's parent stops above the navigation bar, measures that gap (0 where the
     * parent, or the window itself, reaches as far as it can).
     */
    private void updateSystemBarInsets() {
        // A preview sits inside a page, never on the navigation bar. Moving (a page zooming in)
        // it can pass near the screen bottom, and unclipping its parents then lets their
        // scrolling content draw outside them.
        if (preview) {
            bottomInset = 0;
            return;
        }
        ViewGroup parent = (ViewGroup) bar.getParent();
        android.view.WindowInsets insets = bar.getRootWindowInsets();
        if (insets == null || parent.getHeight() == 0) return;
        // The same object until something about them changes, and reading them makes new ones.
        if (insets != reachInsets) {
            reachInsets = insets;
            reach = navigationReach(insets);
        }
        int navBottom = reach;
        placeAtRest(parent);
        int slack = dp(4);
        int bottom = bar.getRootView().getHeight() - (location[1] + parent.getHeight());
        int newBottom = navBottom > 0 && bottom > 0 && bottom <= navBottom + slack ? bottom : 0;
        // Only the blur and the docked bar go on below the host at rest: else its parents are left as they are.
        if (newBottom > 0 && newBottom != unclippedFor && (edgeBlurs() || !floats())) {
            unclippedFor = newBottom;
            unclipBelow(parent);
        }
        bottomInset = newBottom;
    }

    /**
     * Where {@code view} is laid out in its window, into {@link #location}: without the slides of what holds
     * it. A container the app slides away keeps the bar in it as it was.
     */
    private void placeAtRest(View view) {
        int x = 0, y = 0;
        for (View v = view; v != null; ) {
            x += v.getLeft();
            y += v.getTop();
            if (!(v.getParent() instanceof View)) break;
            v = (View) v.getParent();
            x -= v.getScrollX();
            y -= v.getScrollY();
        }
        location[0] = x;
        location[1] = y;
    }

    /** How far up from the screen's bottom an app may end its pages to keep clear of the navigation area. */
    static int navigationReach(android.view.WindowInsets insets) {
        if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.R) {
            return insets.getSystemWindowInsetBottom();
        }
        int nav = insets.getInsets(android.view.WindowInsets.Type.navigationBars()).bottom;
        int gestures = insets.getInsets(android.view.WindowInsets.Type.mandatorySystemGestures()).bottom;
        int tappable = insets.getInsets(android.view.WindowInsets.Type.tappableElement()).bottom;
        return Math.max(nav, Math.max(gestures, tappable));
    }

    /** Lets the bar's container draw below its parents' bounds, down to the screen bottom. */
    private void unclipBelow(ViewGroup view) {
        int screenBottom = view.getRootView().getHeight();
        for (android.view.ViewParent p = view; p instanceof ViewGroup; p = p.getParent()) {
            ViewGroup g = (ViewGroup) p;
            if (g.getClipChildren()) g.setClipChildren(false);
            if (g.getClipToPadding()) g.setClipToPadding(false);
            g.getLocationInWindow(location);
            if (location[1] + g.getHeight() >= screenBottom) break;
        }
    }

    private void enforceEdgeBlur(boolean live, boolean dark) {
        // Layout height, not the hide translation and not the shrunk scale: the blur stays where
        // it is while the bar slides off. Edge only: a lip at the bottom of the screen instead.
        BarStyle style = styleSource.get();
        bottomBlur.setLip(style.edgeOnly);
        // A solid bar copies no videos: they stay sharp holes for a strip it mostly covers.
        bottomBlur.setSnapshots(style.solid ? null : snapshots);
        int height = style.edgeOnly ? bottomBlur.lipPx() : bar.getHeight() + bottomInset + bottomBlur.extraTop;
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) bottomBlur.getLayoutParams();
        if (lp.height != height || lp.bottomMargin != -bottomInset) {
            lp.height = height;
            lp.bottomMargin = -bottomInset;
            bottomBlur.setLayoutParams(lp);
            relaidOut = true;
        }
        // The previews' pages are the kit's own.
        bottomBlur.setDark(dark, preview ? 0 : BarKit.app().page(dark));
        boolean shown = bar.getVisibility() == View.VISIBLE && bar.getHeight() > 0 && edgeBlurs();
        if (shown && !preview) unclipAbove(height - bottomInset);
        int visibility = shown ? View.VISIBLE : View.GONE;
        if (bottomBlur.getVisibility() != visibility) bottomBlur.setVisibility(visibility);
        if (bottomBlur.getAlpha() != bar.getAlpha()) bottomBlur.setAlpha(bar.getAlpha());
        // Records what's behind it again, like the glass: only while that may have changed.
        if (shown && live) bottomBlur.invalidate();
    }

    /** How high the blur was when the parents that end below its top were last let draw above themselves. */
    private int unclippedAbove, unclippedHost;
    private View unclippedIn;

    /** In a host only as high as the bar, the blur ({@code height} px from its bottom) is drawn over what's above it. */
    private void unclipAbove(int height) {
        if (height == unclippedAbove && bar.getParent() == unclippedIn && unclippedIn.getHeight() == unclippedHost) return;
        unclippedAbove = height;
        unclippedIn = (View) bar.getParent();
        unclippedHost = unclippedIn.getHeight();
        int bottom = unclippedHost;
        for (android.view.ViewParent p = bar.getParent(); p instanceof ViewGroup && bottom < height; p = p.getParent()) {
            ViewGroup g = (ViewGroup) p;
            if (g.getClipChildren()) g.setClipChildren(false);
            if (g.getClipToPadding()) g.setClipToPadding(false);
            // From here on, the same line in the parent's place.
            bottom += g.getTop();
        }
    }

    /** Whether the app has the pages blur towards the screen's bottom behind the bar, where the user wants it. */
    private boolean edgeBlur = true;

    /** Whether anything the bar draws shows what's behind it. */
    boolean showsBackdrop() {
        return bar.getVisibility() == View.VISIBLE && (!styleSource.get().solid || edgeBlurs());
    }

    private boolean edgeBlurs() {
        return edgeBlur && styleSource.get().frostedEdge;
    }

    /** How far above the bar that blur reaches, in px, 0 without it. */
    int edgeBlurAbove() {
        // The lip is lower than the bar.
        return edgeBlurs() && !styleSource.get().edgeOnly ? bottomBlur.extraTop : 0;
    }

    void setEdgeBlur(boolean on) {
        if (edgeBlur == on) return;
        edgeBlur = on;
        // Measured again: with it back, the parents it is drawn over may have to be unclipped.
        bottomInset = unclippedFor = unclippedAbove = 0;
        refresh();
    }

    // region The button beside the bar

    /** Made for the first button an app gives: without one, nothing of this runs. */
    private SideButton side;
    private BarSide sideAsked;
    private boolean sideFits;
    /** What the button takes of the bar's width, as last laid out. */
    private int appliedRoom;

    void setSide(BarSide asked, boolean still) {
        if (asked == null && side == null) return;
        if (side == null) {
            side = new SideButton(density);
            glass.setSide(side);
            lens.side = side;
        }
        sideAsked = asked;
        sideStill = still;
        glass.invalidateSelf();
        bar.postInvalidateOnAnimation();
    }

    private boolean sideStill;

    boolean hasRoomForSide() {
        return side == null ? !styleSource.get().docked() : sideFits;
    }

    boolean side(android.graphics.RectF into) {
        if (side == null || !side.wanted() || !side.visible() || bar.getVisibility() != View.VISIBLE) return false;
        glass.getPill();
        into.set(side.place);
        into.offset(bar.getLeft() + bar.getTranslationX(), bar.getTop() + bar.getTranslationY());
        return true;
    }

    /** What the button takes of the width of a bar {@code alone} px wide once it's there: 0 for none. */
    private int sideRoom(BarStyle style, int pill, int usable, int alone) {
        if (side == null) return 0;
        side.left = bar.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        int room = Math.round(side.room(pill)), tabs = 0;
        for (int i = 0; i < bar.getChildCount(); i++) if (bar.getChildAt(i).getVisibility() == View.VISIBLE) tabs++;
        float beside = style.expressive == ExpressiveLayout.NONE ? alone - room
                : Math.min(alone, lens.expressive().available(style, usable) - room);
        sideFits = tabs > 0 && !style.docked()
                && (beside - 2 * dp(style.tabInsetDp)) / tabs >= SideButton.LEAST_TAB_DP * density;
        // Hidden or not laid out yet, there's nobody to show the way to.
        side.want(sideFits ? sideAsked : null, bar.getContext(), sideStill || !bar.isShown());
        side.beside = beside;
        return side.wanted() ? room : 0;
    }

    /** Before a frame: the button moves on, and the bar with it. */
    private void stepSide() {
        if (side == null || !side.step()) return;
        // What's behind the bar is the same: only the shape changes.
        glass.invalidateCapsule();
        bar.invalidateOutline();
        bar.postInvalidateOnAnimation();
    }

    // endregion

    /** Takes the bar and what's beside it over to another host in the same window, as they are. */
    void moveTo(ViewGroup host) {
        ViewGroup from = host();
        View[] all = {topBlur, bottomBlur, bar, lens};
        for (View v : all) if (v != null) from.removeView(v);
        for (View v : all) if (v != null) host.addView(v);
        if (host.getClipChildren()) host.setClipChildren(false);
        bottomInset = unclippedFor = unclippedAbove = 0;
        clearLeft = clearRight = clearBottom = appliedForWidth = -1;
        wake();
    }

    /** Light or dark regardless of the app; null to follow it. */
    void forceDark(Boolean dark) {
        if (java.util.Objects.equals(forcedDark, dark)) return;
        forcedDark = dark;
        bar.invalidate();
        // Recorded on the other base color.
        glass.invalidateSelf();
        forceFrames(WAKE_FRAMES);
    }

    private Boolean forcedDark;

    void setOverMedia(boolean overMedia) {
        glass.setOverMedia(overMedia);
    }

    private boolean isDark() {
        return forcedDark != null ? forcedDark : BarKit.app().dark(bar.getContext());
    }

    /** The bar's shape in its view while nothing is pressed or shrunk. */
    android.graphics.RectF restingPill() {
        return glass.getFullPill();
    }

    /** How much room the bar takes at its parent's bottom, in px: its own height, with its gap. */
    int reserved() {
        return appliedHeight > 0 ? appliedHeight : restingHeight(styleSource.get(), density, preview);
    }

    /** The bar's height with its gap, over a host that ends above the navigation bar. */
    static int restingHeight(BarStyle style, float density, boolean preview) {
        // The pill is the bar less its bottom padding, and never lower than its tabs.
        return gap(style, density, preview)
                + Dims.dp(density, Math.max(style.heightDp, BarView.HEIGHT_DP));
    }

    private static int gap(BarStyle style, float density, boolean preview) {
        return !preview && BarKit.app().padsBelow() ? 0 : Dims.dp(density, style.bottomGapDp);
    }

    /** The bar's shape right now, in its host's coordinates. */
    void bounds(android.graphics.RectF into) {
        into.set(glass.getPill());
        into.offset(bar.getLeft() + bar.getTranslationX(), bar.getTop() + bar.getTranslationY());
    }

    boolean floats() {
        return !styleSource.get().docked();
    }

    private void enforceGeometry() {
        int width = bar.getWidth();
        if (width <= 0) return;
        // Its place comes from its size, which Android only tells it as it is first drawn: too late for the
        // shadow, the selection and the first frame.
        glass.setBounds(0, 0, width, bar.getHeight());
        BarStyle style = styleSource.get();
        if (style.version != appliedStyleVersion) {
            appliedStyleVersion = style.version;
            // Only a size or margin needs the padding again. A preview dragging a slider makes a
            // new version every frame, and a needless relayout would throw that frame away.
            long geometry = ((long) style.sideMarginDp << 48) ^ ((long) style.tabInsetDp << 32)
                    ^ ((long) style.bottomGapDp << 16) ^ style.heightDp ^ ((long) style.expressive << 56);
            if (geometry != appliedGeometry) {
                appliedGeometry = geometry;
                appliedForWidth = -1;
            }
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                // 3dp at the default 50%; the lens stays just above the bar.
                float elevation = 6f * density * style.shadow;
                bar.setElevation(elevation);
                lens.setElevation(elevation + 0.1f);
                bar.invalidateOutline();
            }
        }
        measureClear();

        int gap = gap(style, density, preview);
        int want = clearBottom + restingHeight(style, density, preview);
        int pill = want - clearBottom - gap;
        if (appliedHeight != want) {
            appliedHeight = want;
            appliedForWidth = -1;
            ViewGroup.LayoutParams lp = bar.getLayoutParams();
            lp.height = want;
            bar.setLayoutParams(lp);
            ViewGroup.LayoutParams lensLp = lens.getLayoutParams();
            lensLp.height = want + lens.extraTop;
            lens.setLayoutParams(lensLp);
            relaidOut = true;
        }

        int usable = width - clearLeft - clearRight;
        // The Expressive bars are as wide as their tabs need, which can change with them.
        int expressiveWidth = style.expressive == ExpressiveLayout.NONE ? 0
                : lens.expressive().width(style, usable);
        if (expressiveWidth != appliedExpressiveWidth) {
            appliedExpressiveWidth = expressiveWidth;
            appliedForWidth = -1;
        }
        int margin = dp(style.sideMarginDp);
        int maxPill = dp(MAX_PILL_WIDTH_DP);
        if (usable - 2 * margin > maxPill) margin = (usable - maxPill) / 2;
        if (expressiveWidth > 0) margin = Math.max(0, (usable - expressiveWidth) / 2);
        int room = sideRoom(style, pill, usable, usable - 2 * margin);
        boolean sideMoved = room != appliedRoom && appliedForWidth == width;
        if (room != appliedRoom) {
            appliedRoom = room;
            appliedForWidth = -1;
        }
        if (appliedForWidth == width) return;
        appliedForWidth = width;
        if (!preview && style.frostedEdge) checkWidth();

        int inner = dp(style.tabInsetDp);
        int grow = pill - dp(BarView.HEIGHT_DP);
        glass.setPillInsets(clearLeft + margin, clearRight + margin, clearBottom + gap);
        int left = clearLeft + margin + inner, right = clearRight + margin + inner;
        if (room > 0) {
            // The tabs are laid out for where the button will be, and drawn on their way there (see GlassLens).
            int start = Math.round((usable - side.beside - room) / 2f), end = start + room;
            left = clearLeft + inner + (side.left ? end : start);
            right = clearRight + inner + (side.left ? start : end);
        }
        int top = grow / 2, bottom = clearBottom + gap + (grow - grow / 2);
        if (bar.getPaddingLeft() != left || bar.getPaddingTop() != top || bar.getPaddingRight() != right
                || bar.getPaddingBottom() != bottom) {
            bar.setPadding(left, top, right, bottom);
            if (sideMoved && bar.getWidth() == width && bar.getHeight() > 0) {
                // At once: a host that lays out its views only as it draws would show the tabs for a frame where
                // they're going to be.
                bar.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                        View.MeasureSpec.makeMeasureSpec(bar.getHeight(), View.MeasureSpec.EXACTLY));
                bar.layout(bar.getLeft(), bar.getTop(), bar.getRight(), bar.getBottom());
            } else {
                relaidOut = true;
            }
        }
        bar.invalidateOutline();
    }

    /** The blur ends where the host does. Looked at only as the bar is laid out anew. */
    private void checkWidth() {
        View host = (View) bar.getParent();
        int missing = host.getRootView().getWidth() - host.getWidth();
        if (missing > 0 && missing != toldMissing) {
            android.util.Log.w(BarKit.TAG, "The bar's host is " + missing + " px narrower than its window: "
                    + "the frosted edge doesn't reach the screen's sides");
        }
        toldMissing = missing;
    }

    private int toldMissing;
    private android.view.WindowInsets clearInsets;
    private int insetLeft, insetRight, nav;

    private void readClear(android.view.WindowInsets insets) {
        clearInsets = insets;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            android.graphics.Insets i = insets.getInsets(android.view.WindowInsets.Type.systemBars()
                    | android.view.WindowInsets.Type.displayCutout());
            insetLeft = i.left;
            insetRight = i.right;
            nav = insets.getInsets(android.view.WindowInsets.Type.navigationBars()).bottom;
        } else {
            insetLeft = insets.getStableInsetLeft();
            insetRight = insets.getStableInsetRight();
            nav = insets.getStableInsetBottom();
        }
    }

    /** What the bar has to keep clear of: the navigation bar under it, and in landscape a bar or a cutout beside it. */
    private void measureClear() {
        android.view.WindowInsets insets = preview ? null : bar.getRootWindowInsets();
        int left = 0, right = 0, bottom = 0;
        if (insets != null) {
            if (insets != clearInsets) readClear(insets);
            // Where its parent is, without any slide of the bar's own.
            View parent = (View) bar.getParent();
            placeAtRest(parent);
            View root = bar.getRootView();
            left = Math.max(0, insetLeft - location[0]);
            right = Math.max(0, insetRight - (root.getWidth() - location[0] - parent.getWidth()));
            bottom = Math.max(0, location[1] + parent.getHeight() - (root.getHeight() - nav));
        }
        if (left == clearLeft && right == clearRight && bottom == clearBottom) return;
        clearLeft = left;
        clearRight = right;
        clearBottom = bottom;
        appliedForWidth = -1;
    }

    private int dp(int value) {
        return Dims.dp(density, value);
    }
}
