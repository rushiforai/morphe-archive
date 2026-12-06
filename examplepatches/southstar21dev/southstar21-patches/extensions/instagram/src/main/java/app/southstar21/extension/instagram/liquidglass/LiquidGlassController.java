package app.southstar21.extension.instagram.liquidglass;

import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;

/**
 * Turns Instagram's full width tab bar into a floating pill and keeps it that way.
 * <p>
 * Instagram owns the tab bar and changes its background, height and padding at runtime
 * (Reels switches it to a dark bar, insets change on rotation). Instead of patching every
 * call site, the controller re-checks the bar on each pre-draw and re-applies its changes
 * whenever Instagram has overwritten them.
 * <p>
 * Like iOS, content runs under the system navigation bar and a blur fades in behind the pill
 * towards the bottom edge. Reels keeps its own layout and stops above the pill.
 */
final class LiquidGlassController implements ViewTreeObserver.OnPreDrawListener {
    // The bar's height, margins and tab inset come from NavbarStyle (the Customize page).

    /** On tablets and landscape the pill stops growing at this width. */
    private static final int MAX_PILL_WIDTH_DP = 520;

    private final ViewGroup bar;
    private final NavbarStyle.Source styleSource;
    private final View shadow;
    private final boolean extendContent;
    private final LiquidGlassDrawable glass;
    private final LiquidGlassLens lens;
    private final int reelsTabId;
    /** Siblings whose bottom margin reserves room for the tab bar, and which we now manage. */
    private final java.util.WeakHashMap<View, Boolean> managedContent = new java.util.WeakHashMap<>();
    private final BackdropSampler sampler;
    /** Copies of videos playing under the bar, which the glass can't record (see SurfaceSnapshots). */
    private final SurfaceSnapshots snapshots;
    private final android.graphics.RectF snapshotRegion = new android.graphics.RectF();
    private final android.graphics.Rect sampleRect = new android.graphics.Rect();
    private final float density;
    /** Progressive blur behind the pill. Null if it can't be added. */
    private EdgeBlurView bottomBlur;
    /** Progressive blur under the Home and Explore headers. Null when switched off or in a preview. */
    private HeaderBlurController headerBlur;
    /**
     * Frosted strip at the bottom of each reel on the Reels tab, or under the solid bar a plain
     * one (see ReelsBlur). Null when neither style may use it, or in a preview.
     */
    private ReelsBlur reelsBlur;
    /** Whether the glass bar runs Reels behind it (Blur under Reels with Blur videos). */
    private boolean glassReels;
    /** Whether the solid bar runs Reels behind it (Content behind bar with Reels behind solid bar). */
    private boolean solidReels;
    /** Paints the gesture bar strip under open sheets. Null in a preview. */
    private SheetInsetFill sheetFill;
    /** The DM inbox's Instants stack, kept above the bar. Null in a preview. */
    private FloatingAboveBar instants;
    private final int[] location = new int[2];
    /** How far the bar's container stops short of the screen bottom for the navigation bar. */
    private int bottomInset;

    // Last values we applied, used to notice when Instagram overwrites them.
    private int baseHeight = -1;
    private int appliedHeight = Integer.MIN_VALUE;
    private int appliedPadLeft = -1, appliedPadTop = -1, appliedPadRight = -1, appliedPadBottom = -1;
    private int basePadLeft, basePadTop, basePadRight, basePadBottom;
    private int appliedForWidth = -1;
    /** How much taller than Instagram's the pill was made when the padding was last applied. */
    private int appliedGrow = -1;
    /** The side padding of Instagram's that the padding was last applied with (see sidePadding). */
    private int keptPadLeft = -1, keptPadRight = -1;
    /** The NavbarStyle version the shadow was last applied for. */
    private int appliedStyleVersion = -1;
    /** The sizes and margins the padding was last applied for. */
    private long appliedGeometry = Long.MIN_VALUE;
    /** Driving a preview in the settings rather than Instagram's bar. */
    private boolean preview;
    /** This pre-draw changed a size or margin, so the frame about to be drawn is stale. */
    private boolean relaidOut;
    private int skippedFrames;
    private boolean barWasShown = true;
    private static final int MAX_SKIPPED_FRAMES = 2;
    /** The selected tab last frame, to notice a page switch. */
    private View lastTab;
    /** After a page switch, the videos under the bar aren't copied for this long. */
    private static final long SWITCH_COPY_PAUSE_MS = 300;
    /** How far above the pill the Reels strip (and the caption's bottom) starts, like iOS. */
    private static final int REELS_STRIP_ABOVE_PILL_DP = 26;

    LiquidGlassController(ViewGroup bar, View shadow, boolean extendContent) {
        this(bar, shadow, extendContent, NavbarStyle::get);
    }

    /** @param styleSource where the bar's look comes from: the settings, or a demo's values */
    LiquidGlassController(ViewGroup bar, View shadow, boolean extendContent, NavbarStyle.Source styleSource) {
        this.styleSource = styleSource;
        this.bar = bar;
        this.shadow = shadow;
        this.extendContent = extendContent;
        this.density = bar.getResources().getDisplayMetrics().density;
        this.glass = new LiquidGlassDrawable(bar, density, styleSource);
        this.lens = new LiquidGlassLens(bar.getContext(), bar, glass, density, styleSource);
        this.reelsTabId = bar.getResources().getIdentifier("clips_tab", "id", "com.instagram.android");
        this.sampler = new BackdropSampler(bar, glass::setBackdropLuminance);
        this.snapshots = new SurfaceSnapshots(bar);
        glass.setSnapshots(snapshots);
    }

    LiquidGlassLens lens() {
        return lens;
    }

    /** Installs on Instagram's bar: also routes the window's touches and samples the backdrop. */
    void install() {
        install(false);
    }

    /**
     * @param preview a preview in the settings: the caller routes touches to the lens itself,
     *                and the backdrop isn't sampled (the window behind is Instagram's)
     */
    void install(boolean preview) {
        this.preview = preview;
        basePadLeft = bar.getPaddingLeft();
        basePadTop = bar.getPaddingTop();
        basePadRight = bar.getPaddingRight();
        basePadBottom = bar.getPaddingBottom();

        captureForeignBackground();
        bar.setBackground(glass);
        bar.setClipToPadding(false);

        ViewGroup parent = (ViewGroup) bar.getParent();
        parent.addView(lens, parent.indexOfChild(bar) + 1, overlayLayoutParams(lens.extraTop));
        // In the southstar21 style the pressed drop swells past the bar's top and bottom.
        if (parent.getClipChildren()) parent.setClipChildren(false);
        if (parent instanceof FrameLayout) {
            bottomBlur = new EdgeBlurView(bar.getContext(), density);
            bottomBlur.setSnapshots(snapshots);
            parent.addView(bottomBlur, parent.indexOfChild(bar),
                    new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, android.view.Gravity.BOTTOM));
        }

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

        if (!preview && LiquidGlassNavBarPatch.effect(LiquidGlassNavBarPatch.HEADER_BLUR)) {
            headerBlur = new HeaderBlurController(bar.getRootView(), density,
                    LiquidGlassNavBarPatch.effect(LiquidGlassNavBarPatch.GLASS_HEADER_BUTTONS));
        }

        glassReels = LiquidGlassNavBarPatch.effect(LiquidGlassNavBarPatch.REELS_BLUR)
                && LiquidGlassNavBarPatch.BLUR_VIDEOS.get();
        // The solid bar's plain strip doesn't copy the video, so it needs neither of those, only
        // its own switch (off by default: solid bars kept stock Reels before it existed).
        solidReels = extendContent && LiquidGlassNavBarPatch.SOLID_REELS.get();
        if (!preview && (glassReels || solidReels)) {
            ReelsBlur reels = new ReelsBlur(bar.getRootView(), density);
            if (reels.usable()) reelsBlur = reels;
        }

        if (!preview) sheetFill = new SheetInsetFill(bar.getRootView());

        if (!preview) {
            instants = new FloatingAboveBar(bar.getRootView(), bar.getResources().getIdentifier(
                    "direct_quick_snap_consumption_preview", "id", "com.instagram.android"));
        }

        android.view.Window window = BackdropSampler.windowOf(bar.getContext());
        if (window != null && !preview) TouchRouter.install(window, lens);

        if (!preview) REAL.add(this);
        bar.getViewTreeObserver().addOnPreDrawListener(this);
        bar.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
                v.getViewTreeObserver().addOnPreDrawListener(LiquidGlassController.this);
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
                v.getViewTreeObserver().removeOnPreDrawListener(LiquidGlassController.this);
            }
        });
        enforce();
    }

    /** Layout params matching the bar's position, taller by {@code extraTop} (the lens centers itself). */
    private ViewGroup.LayoutParams overlayLayoutParams(int extraTop) {
        ViewGroup.LayoutParams barLp = bar.getLayoutParams();
        int height = barLp.height > 0 ? barLp.height + extraTop : ViewGroup.LayoutParams.WRAP_CONTENT;
        if (barLp instanceof FrameLayout.LayoutParams) {
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams((FrameLayout.LayoutParams) barLp);
            lp.height = height;
            return lp;
        }
        if (barLp instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams lp = new ViewGroup.MarginLayoutParams((ViewGroup.MarginLayoutParams) barLp);
            lp.height = height;
            return lp;
        }
        return new ViewGroup.LayoutParams(barLp.width, height);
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

    /** Instagram's own bars (not previews), for {@link #pauseReal}. */
    private static final java.util.Set<LiquidGlassController> REAL =
            java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());
    /**
     * What covers Instagram right now (the settled settings menu): each a view of ours on a window
     * over it. Weak, and checked every frame (see {@link #pausedByCover}), so a cover that went
     * away without saying so (its window torn down with a recreated activity) can't keep the
     * bars paused.
     */
    private static final java.util.Set<View> COVERS =
            java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());
    /** Instagram drew a frame while its bars were paused, so what it shows has stale glass. */
    private static boolean drewWhilePaused;
    /** This bar sat out its last frame for a cover (see {@link #pausedByCover}). */
    private boolean paused;

    /**
     * While something of ours covers Instagram completely (the settings menu, settled), its bar
     * has nothing to show anyone: it stops following what's behind it. {@code cover} is a view
     * of the covering window; covers can stack, and the last one gone wakes the bars, which
     * catch up on their next frame. A cover only pauses the bars of its own activity, and only
     * while it is attached and shown.
     */
    static void pauseReal(View cover, boolean pause) {
        if (cover == null) return;
        if (pause) {
            if (!COVERS.add(cover)) return;
            drewWhilePaused = false;
            // The glint needs no sensor while nobody sees the bar.
            for (LiquidGlassController c : new java.util.ArrayList<>(REAL)) {
                if (c.pausedByCover()) c.setPaused(true);
            }
            return;
        }
        if (!COVERS.remove(cover)) return;
        for (LiquidGlassController c : new java.util.ArrayList<>(REAL)) {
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

    /** Whether Instagram drew while its bars were paused (see {@link #pauseReal}). */
    static boolean drewWhilePaused() {
        return drewWhilePaused;
    }

    /** Back from a pause: catch up on whatever changed behind the bar meanwhile. */
    private void wake() {
        forceFrames(WAKE_FRAMES);
        glass.invalidateSelf();
    }

    /**
     * Instagram's bar redraws its glass on the frames where what's behind it changed (see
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
        if (frozen) return true;
        // A preview that's hidden (its page put away, the garage's twin while there's no line)
        // shows nothing: invalidating its glass would only keep its window drawing empty frames.
        if (preview && !bar.isShown()) return true;
        if (!preview) {
            // Covered by the settled menu: nobody sees the bar. Checked every frame, so a cover
            // that went away without a word (its window torn down) never leaves it stopped.
            if (pausedByCover()) {
                setPaused(true);
                drewWhilePaused = true;
                return true;
            }
            setPaused(false);
        }
        // Instagram's bar redraws its glass only on the frames where what's behind it changed (a
        // view below the bar invalidated, scrolled or moved). Invalidating it from here asks for
        // another frame, so doing it on frames where nothing changed would keep the window
        // drawing. Our own views (the lens, the bar's tint and glint, the edge blur) don't count:
        // they ask for their own frames. Checked before anything here invalidates.
        boolean live = true;
        boolean barDirty = false;
        if (!preview) {
            barDirty = bar.isDirty();
            live = contentChanged();
            if (forcedFrames > 0) {
                forcedFrames--;
                live = true;
            }
        }
        relaidOut = false;
        try {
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
                // Also on the first page: Instagram can start on the DM inbox.
                if (instants != null && tab != null) instants.lookSoon();
                if (switched && !preview) {
                    // A new page is coming in. Give it the frosted header on its first frame
                    // instead of up to a scan interval later (which popped it in and dropped a
                    // frame), and keep video copies off the render thread while it draws.
                    if (headerBlur != null) headerBlur.rescanSoon();
                    SurfaceSnapshots.pauseCopies(SWITCH_COPY_PAUSE_MS);
                }
            }
            if (headerBlur != null) {
                try {
                    boolean shown = isBarShown();
                    if (shown && !barWasShown) headerBlur.rescanSoon();
                    barWasShown = shown;
                    if (headerBlur.onPreDraw(isDark(), live)) relaidOut = true;
                } catch (Throwable t) {
                    // Keep the bar working if the header can't be handled.
                    headerBlur = null;
                    android.util.Log.e(LiquidGlassNavBarPatch.TAG, "Disabling the header blur", t);
                }
            }
            if (reelsBlur != null) {
                try {
                    // Slid off by another patch (HushGram's Hide the tab bar on Reels), the reels still
                    // fill the screen and shrink above sheets; only the strip under the bar goes.
                    boolean slidOff = isBarSlidOff();
                    boolean on = reelsBehindBar(solid) && (isBarShown() || slidOff) && isReelsSelected();
                    ViewGroup parent = (ViewGroup) bar.getParent();
                    parent.getLocationInWindow(location);
                    // A little above the pill, from its layout position: the bar shrinking while
                    // scrolling mustn't move the strip or the caption above it. That room is for
                    // the glass bar's frost under the caption. The solid bar's strip is only a
                    // shade, so its caption and seek bar stay where stock Reels has them, right
                    // on top of the bar, instead of floating a strip's height above the pill.
                    int barTop = location[1] + bar.getTop();
                    int stripTop = solid ? barTop
                            : barTop + Math.round(glass.getPill().top) - dp(REELS_STRIP_ABOVE_PILL_DP);
                    reelsBlur.onPreDraw(on, solid, slidOff ? -1 : stripTop);
                    // The bar goes with the reel's own UI while the reel is small above a sheet.
                    float alpha = 1f - reelsBlur.smallReel();
                    if (bar.getAlpha() != alpha) bar.setAlpha(alpha);
                } catch (Throwable t) {
                    reelsBlur = null;
                    bar.setAlpha(1f);
                    android.util.Log.e(LiquidGlassNavBarPatch.TAG, "Disabling the Reels blur", t);
                }
            }
            if (sheetFill != null) {
                try {
                    sheetFill.onPreDraw(contentBehindBar());
                } catch (Throwable t) {
                    sheetFill = null;
                    android.util.Log.e(LiquidGlassNavBarPatch.TAG, "Disabling the sheet inset fill", t);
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
        } catch (Throwable t) {
            bar.getViewTreeObserver().removeOnPreDrawListener(this);
            android.util.Log.e(LiquidGlassNavBarPatch.TAG, "Disabling liquid glass", t);
        }
        // A frame drawn now would still show the old layout: the reel's video blanks and the
        // feed and reel swap back and forth while it opens or closes. Skip it and draw once the
        // new layout is in. The cap keeps a fight with Instagram from stalling drawing.
        // A preview has no video to blank: it draws every frame, which keeps a slider being
        // dragged in step with the finger.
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
     * itself dirty. The frosted headers' pages count as well.
     */
    private boolean contentChanged() {
        ViewGroup parent = (ViewGroup) bar.getParent();
        int barIndex = parent.indexOfChild(bar);
        boolean changed = false;
        long state = barIndex;
        for (int i = 0; i < barIndex; i++) {
            View child = parent.getChildAt(i);
            if (child == shadow || child instanceof EdgeBlurView) continue;
            if (child.isDirty()) changed = true;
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
        if (state != contentState) {
            contentState = state;
            changed = true;
        }
        if (!changed && headerBlur != null && headerBlur.pagesDirty()) changed = true;
        return changed;
    }

    private void enforce() {
        enforce(true);
    }

    /** @param live whether what's behind the bar may have changed this frame (see onPreDraw) */
    private void enforce(boolean live) {
        if (bar.getBackground() != glass) {
            captureForeignBackground();
            bar.setBackground(glass);
        }

        glass.setDark(isDark());
        glass.setOverMedia(previewOverMedia != null ? previewOverMedia
                : reelsBlurShown() && LiquidGlassNavBarPatch.REELS_CLEAR_GLASS.get());

        if (shadow != null && shadow.getAlpha() != 0f) shadow.setAlpha(0f);

        stripNativeTabHighlights();
        updateSystemBarInsets();
        enforceGeometry();
        enforceContentMargins();
        enforceEdgeBlurs(live);
        enforceFloating();
    }

    /** Keeps what Instagram pins to a page's bottom corner clear of the bar and its blur. */
    private void enforceFloating() {
        if (instants == null) return;
        int limit = FloatingAboveBar.NO_LIMIT;
        if (isBarShown()) {
            // Where the blur above the pill starts, in layout positions (the bar shrinking while
            // scrolling mustn't move what sits above it); a little into its faint top edge.
            ViewGroup parent = (ViewGroup) bar.getParent();
            parent.getLocationInWindow(location);
            // Only while the blur is shown and laid out: under the solid bar it's always gone,
            // never laid out, and its top of 0 lifted the stack to the top of the screen.
            boolean blurLaidOut = bottomBlur != null && bottomBlur.getVisibility() == View.VISIBLE
                    && bottomBlur.getHeight() > 0;
            int top = blurLaidOut ? bottomBlur.getTop() : bar.getTop() - dp(36);
            limit = location[1] + top + dp(8);
        }
        if (instants.enforce(limit)) relaidOut = true;
    }

    /**
     * Instagram stops its main panel above the navigation bar. Measure that gap (0 where the
     * window itself already stops there).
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
        int navBottom = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R
                ? insets.getInsets(android.view.WindowInsets.Type.navigationBars()).bottom
                : insets.getSystemWindowInsetBottom();
        parent.getLocationInWindow(location);
        int slack = dp(4);
        int bottom = bar.getRootView().getHeight() - (location[1] + parent.getHeight());
        int newBottom = navBottom > 0 && bottom > 0 && bottom <= navBottom + slack ? bottom : 0;
        if (newBottom > 0 && newBottom != bottomInset) unclipBelow(parent);
        bottomInset = newBottom;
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

    private void enforceEdgeBlurs(boolean live) {
        if (bottomBlur == null) return;
        boolean barShown = bar.getVisibility() == View.VISIBLE && bar.getHeight() > 0;
        boolean dark = isDark();
        int height = bar.getHeight() + bottomInset + bottomBlur.extraTop;
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) bottomBlur.getLayoutParams();
        if (lp.height != height || lp.bottomMargin != -bottomInset) {
            lp.height = height;
            lp.bottomMargin = -bottomInset;
            bottomBlur.setLayoutParams(lp);
            relaidOut = true;
        }
        bottomBlur.setDark(dark);
        // A solid bar has no glass, and no blur along the bottom either.
        NavbarStyle style = styleSource.get();
        // On Reels each reel brings its own strip, which scrolls with it.
        setShown(bottomBlur, barShown && !style.solid && !style.demoVideoHole && !reelsBlurShown(), live);
    }

    private static void setShown(View v, boolean shown, boolean live) {
        int visibility = shown ? View.VISIBLE : View.GONE;
        if (v.getVisibility() != visibility) v.setVisibility(visibility);
        // Records what's behind it again, like the glass: only while that may have changed.
        if (shown && live) v.invalidate();
    }

    /**
     * Instagram's newer floating tab bar (rolled out server side, so not on every device) gives
     * each tab a StateListDrawable background: a rounded grey capsule when selected, transparent
     * otherwise. The lens already draws the selection, so that capsule would show up as a second
     * pill inside ours. Instagram re-applies it on layout changes, hence the per-frame check.
     */
    private void stripNativeTabHighlights() {
        for (int i = 0; i < bar.getChildCount(); i++) {
            View child = bar.getChildAt(i);
            if (child.getBackground() instanceof android.graphics.drawable.StateListDrawable) {
                child.setBackground(null);
            }
        }
    }

    /**
     * Instagram swaps the bar background to signal its color scheme (e.g. black on Reels).
     * Keep the color as a hint for the glass tint, then put our drawable back.
     */
    private void captureForeignBackground() {
        Drawable bg = bar.getBackground();
        if (bg == null || bg == glass) return;
        // Another patch's drawable wrapped round ours isn't Instagram changing its colors: keep the hint.
        if (wrapsGlass(bg)) return;
        glass.setHostColorHint(bg instanceof ColorDrawable ? ((ColorDrawable) bg).getColor() : null);
    }

    /**
     * Whether {@code bg} is another patch's drawable holding our glass, like HushGram's Blur the bars
     * around a reel, which puts the reel under the bar on Reels and keeps the background it covered.
     * Read as Instagram's, it dropped the black Reels hint and the bar went light in light mode.
     */
    private boolean wrapsGlass(Drawable bg) {
        String name = bg.getClass().getName();
        // Never dig through Android's or Instagram's own drawables.
        if (name.startsWith("android.") || name.startsWith("X.")) return false;
        try {
            for (Class<?> c = bg.getClass(); c != null && c != Drawable.class; c = c.getSuperclass()) {
                for (java.lang.reflect.Field field : c.getDeclaredFields()) {
                    if (java.lang.reflect.Modifier.isStatic(field.getModifiers())
                            || !Drawable.class.isAssignableFrom(field.getType())) continue;
                    field.setAccessible(true);
                    if (field.get(bg) == glass) return true;
                }
            }
        } catch (Throwable ignored) {
            // Can't tell: read it as Instagram's.
        }
        return false;
    }

    /** Clearer glass over Reels or not, for the settings preview; null to follow Instagram. */
    void forceOverMedia(Boolean overMedia) {
        previewOverMedia = overMedia;
    }

    private Boolean previewOverMedia;

    /** Light or dark regardless of Instagram, for the settings preview; null to follow Instagram. */
    void forceDark(Boolean dark) {
        forcedDark = dark;
        bar.invalidate();
    }

    private Boolean forcedDark;

    private boolean isDark() {
        if (forcedDark != null) return forcedDark;
        Integer hint = glass.getHostColorHint();
        if (hint != null && Color.alpha(hint) > 0x80) {
            return luminance(hint) < 0.4f;
        }
        int mode = bar.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return mode == Configuration.UI_MODE_NIGHT_YES;
    }

    private static float luminance(int color) {
        return (0.2126f * Color.red(color) + 0.7152f * Color.green(color)
                + 0.0722f * Color.blue(color)) / 255f;
    }

    private void enforceGeometry() {
        int width = bar.getWidth();
        if (width <= 0) return;
        NavbarStyle style = styleSource.get();
        if (style.version != appliedStyleVersion) {
            appliedStyleVersion = style.version;
            // Only a size or margin needs the padding again. A preview dragging a slider makes a
            // new version every frame, and a needless relayout would throw that frame away.
            long geometry = ((long) style.sideMarginDp << 48) ^ ((long) style.tabInsetDp << 32)
                    ^ ((long) style.bottomGapDp << 16) ^ style.heightDp;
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

        // Instagram changed the padding itself (e.g. new insets): take its values as the new base.
        if (bar.getPaddingLeft() != appliedPadLeft || bar.getPaddingTop() != appliedPadTop
                || bar.getPaddingRight() != appliedPadRight || bar.getPaddingBottom() != appliedPadBottom) {
            if (appliedPadLeft != -1) {
                basePadLeft = bar.getPaddingLeft();
                basePadTop = bar.getPaddingTop();
                basePadRight = bar.getPaddingRight();
                basePadBottom = bar.getPaddingBottom();
            }
            appliedForWidth = -1;
        }

        int gap = dp(style.bottomGapDp);
        ViewGroup.LayoutParams lp = bar.getLayoutParams();
        // A height we didn't set is Instagram's own: the base everything is added to.
        if (lp != null && lp.height > 0 && lp.height != appliedHeight) baseHeight = lp.height;
        int empty = emptyAboveTabs();
        // Grow the bar until the pill (the bar less its bottom padding) is the chosen height. A
        // bar that wraps its content grows through the padding alone, from Android's 48dp.
        int pillBase = baseHeight > 0 ? baseHeight - empty - basePadBottom : dp(48);
        int grow = Math.max(0, dp(style.heightDp) - pillBase);
        // The padding centers the tabs in what we grew: Instagram changing the height alone
        // (it does on page switches) needs it again.
        if (grow != appliedGrow) {
            appliedGrow = grow;
            appliedForWidth = -1;
        }
        int padLeft = sidePadding(basePadLeft, true);
        int padRight = sidePadding(basePadRight, false);
        if (padLeft != keptPadLeft || padRight != keptPadRight) {
            keptPadLeft = padLeft;
            keptPadRight = padRight;
            appliedForWidth = -1;
        }
        if (lp != null && lp.height > 0) {
            int want = baseHeight - empty + gap + grow;
            if (lp.height != want) {
                lp.height = want;
                appliedHeight = want;
                bar.setLayoutParams(lp);
                relaidOut = true;

                ViewGroup.LayoutParams lensLp = lens.getLayoutParams();
                lensLp.height = appliedHeight + lens.extraTop;
                lens.setLayoutParams(lensLp);
                relaidOut = true;
            }
        }

        if (appliedForWidth == width) return;

        int side = dp(style.sideMarginDp);
        int maxPill = dp(MAX_PILL_WIDTH_DP);
        int usable = width - padLeft - padRight;
        if (usable - 2 * side > maxPill) side = (usable - maxPill) / 2;

        int inner = dp(style.tabInsetDp);
        appliedPadLeft = padLeft + side + inner;
        appliedPadTop = basePadTop + grow / 2;
        appliedPadRight = padRight + side + inner;
        appliedPadBottom = basePadBottom + gap + (grow - grow / 2);
        appliedForWidth = width;

        glass.setPillInsets(padLeft + side, padRight + side, basePadBottom + gap);
        if (bar.getPaddingLeft() != appliedPadLeft || bar.getPaddingTop() != appliedPadTop
                || bar.getPaddingRight() != appliedPadRight || bar.getPaddingBottom() != appliedPadBottom) {
            bar.setPadding(appliedPadLeft, appliedPadTop, appliedPadRight, appliedPadBottom);
            relaidOut = true;
        }
        bar.invalidateOutline();
    }

    /**
     * How much of Instagram's side padding to keep: only what keeps the tabs clear of the system
     * bars and the display cutout (in landscape). The newer floating bar (rolled out server side)
     * also pads each side by 24dp for its own pill, and on top of the Side margin that made ours
     * 48dp narrower than it was with the full width bar. Never more than Instagram's padding.
     */
    private int sidePadding(int base, boolean left) {
        if (base <= 0) return base;
        android.view.WindowInsets insets = bar.getRootWindowInsets();
        // Not attached yet: keep Instagram's padding until the insets are known.
        if (insets == null) return base;
        int inset;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            android.graphics.Insets i = insets.getInsets(android.view.WindowInsets.Type.systemBars()
                    | android.view.WindowInsets.Type.displayCutout());
            inset = left ? i.left : i.right;
        } else {
            inset = left ? insets.getSystemWindowInsetLeft() : insets.getSystemWindowInsetRight();
        }
        bar.getLocationInWindow(location);
        int edge = left ? location[0] : bar.getRootView().getWidth() - (location[0] + bar.getWidth());
        return Math.min(base, Math.max(0, inset - edge));
    }

    /**
     * Room in Instagram's own bar height that no tab fills. The newer floating bar (rolled out
     * server side) is taller than its tabs, 8dp more on most pages than on Reels, and keeps them
     * at the bottom. Counted as part of the pill, that room pushed the tabs below its center
     * everywhere but Reels, and a low Height setting couldn't shrink the pill past it. 0 until
     * the tabs are measured, and for a bar whose tabs fill it.
     */
    private int emptyAboveTabs() {
        if (baseHeight <= 0) return 0;
        int tallest = 0;
        for (int i = 0; i < bar.getChildCount(); i++) {
            View child = bar.getChildAt(i);
            if (child.getVisibility() == View.GONE) continue;
            int height = child.getMeasuredHeight();
            if (child.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) child.getLayoutParams();
                height += lp.topMargin + lp.bottomMargin;
            }
            tallest = Math.max(tallest, height);
        }
        int room = baseHeight - basePadTop - basePadBottom;
        return tallest > 0 && tallest < room ? room - tallest : 0;
    }

    /**
     * Reels draws its username, caption and buttons right above the tab bar, so they must not
     * end up behind the pill. Everywhere else content scrolls underneath the glass.
     */
    private boolean contentBehindBar() {
        return extendContent && (!isReelsSelected() || reelsBlurShown());
    }

    /** Reels runs behind the bar, with a strip per reel (see ReelsBlur). */
    private boolean reelsBlurShown() {
        return reelsBlur != null && reelsBehindBar(styleSource.get().solid) && isReelsSelected();
    }

    /**
     * Whether Reels may run behind the bar in this style: each style has its own switch for it,
     * Blur under Reels for the glass bar and Reels behind solid bar for the solid one.
     */
    private boolean reelsBehindBar(boolean solid) {
        return solid ? solidReels : glassReels;
    }

    /** False while Instagram hides the bar (gone, collapsed or slid off screen). */
    private boolean isBarShown() {
        return bar.getVisibility() == View.VISIBLE && bar.getHeight() > 0
                && bar.getTranslationY() < bar.getHeight();
    }

    /**
     * The bar is there but slid all the way off the screen, as other patches hide it. Instagram
     * hides it itself by taking it away (gone), as over a reel opened from a post.
     */
    private boolean isBarSlidOff() {
        return bar.getVisibility() == View.VISIBLE && bar.getHeight() > 0
                && bar.getTranslationY() >= bar.getHeight();
    }

    private boolean isReelsSelected() {
        if (reelsTabId == 0) return false;
        for (int i = 0; i < bar.getChildCount(); i++) {
            View child = bar.getChildAt(i);
            if (child.getId() == reelsTabId) return child.isSelected() || child.isActivated();
        }
        return false;
    }


    /**
     * Siblings under the bar (the main container, and the ViewPager2 holding the feed) stop
     * at the top of the tab bar with a bottom margin equal to its height, some set in XML and
     * some in code. Drop those margins so content scrolls underneath the glass, or grow them
     * to the taller floating bar where content must stay clear of it.
     */
    private void enforceContentMargins() {
        if (baseHeight <= 0) return;
        int target = contentMarginTarget();
        ViewGroup parent = (ViewGroup) bar.getParent();
        int barIndex = parent.indexOfChild(bar);
        for (int i = 0; i < barIndex; i++) {
            View child = parent.getChildAt(i);
            if (child == shadow || child instanceof EdgeBlurView) continue;
            if (!(child.getLayoutParams() instanceof ViewGroup.MarginLayoutParams)) continue;
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) child.getLayoutParams();
            // Only take over the tab bar margin, leave other margins Instagram may set alone.
            if (lp.bottomMargin == baseHeight && managedContent.put(child, Boolean.TRUE) == null) {
                child.addOnLayoutChangeListener(marginKeeper);
            }
            if (!managedContent.containsKey(child)) continue;
            if (lp.bottomMargin != target) {
                lp.bottomMargin = target;
                child.setLayoutParams(lp);
                relaidOut = true;
            }
            clipWhileBarHidden(child);
        }
    }

    /**
     * The bottom margin managed content should have. Content behind the bar also runs on under
     * the navigation bar. Full screen viewers (a reel opened from the feed, a DM or a profile)
     * hide the bar: then nothing needs room for it and the content must stop above the
     * navigation bar again, or the reel's comment box ends up under the gesture pill.
     */
    private int contentMarginTarget() {
        return !isBarShown() ? 0 : contentBehindBar() ? -bottomInset : appliedHeight;
    }

    /**
     * Instagram puts the tab bar margin back on its page container at every tab switch. Caught
     * at pre-draw, the fix needs a new layout and the switch's first frame is thrown away.
     * Caught here, while the page is being laid out, Android runs a second layout pass before
     * drawing, so the new page shows in its first frame. Pre-draw stays as the fallback.
     */
    private final View.OnLayoutChangeListener marginKeeper = (v, left, top, right, bottom,
                                                             oldLeft, oldTop, oldRight, oldBottom) -> {
        if (preview || baseHeight <= 0 || !managedContent.containsKey(v)) return;
        if (!(v.getLayoutParams() instanceof ViewGroup.MarginLayoutParams)) return;
        ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) v.getLayoutParams();
        int target = contentMarginTarget();
        if (lp.bottomMargin == target) return;
        lp.bottomMargin = target;
        v.setLayoutParams(lp);
    };

    /**
     * Opening a reel from the feed hides the bar at once and takes the feed out of the layout,
     * but Instagram keeps drawing the feed (a disappearing child) at its old size while the reel
     * slides over it. That old size runs on under the navigation bar, and with its parents no
     * longer clipping, the feed and its frosted header showed under the gesture pill and in the
     * status bar until the slide ended. While the bar is hidden nothing runs edge to edge, so
     * clip the content to its own bounds, as it is without the patch.
     */
    private void clipWhileBarHidden(View child) {
        if (!isBarShown()) {
            android.graphics.Rect clip = child.getClipBounds();
            if (clip == null || clip.left != 0 || clip.top != 0
                    || clip.right != child.getWidth() || clip.bottom != child.getHeight()) {
                child.setClipBounds(new android.graphics.Rect(0, 0, child.getWidth(), child.getHeight()));
            }
        } else if (child.getClipBounds() != null) {
            child.setClipBounds(null);
        }
    }

    private int dp(int value) {
        return Math.round(value * density);
    }
}
