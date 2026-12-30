package app.southstar21.extension.instagram.liquidglass;

import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import app.southstar21.extension.instagram.compat.Yields;
import app.southstar21.extension.shared.liquidglass.BackdropSampler;
import app.southstar21.extension.shared.liquidglass.SurfaceSnapshots;
import app.southstar21.extension.shared.settings.ColorMath;
import app.southstar21.extension.shared.settings.Dims;
import app.southstar21.extension.instagram.Health;

/**
 * Turns Instagram's full width tab bar into a floating pill and keeps it that way.
 * <p>
 * Instagram owns the tab bar and changes its background, height and padding at runtime
 * (Reels switches it to a dark bar, insets change on rotation). Instead of patching every
 * call site, the controller re-checks the bar on each pre-draw and re-applies its changes
 * whenever Instagram has overwritten them.
 * <p>
 * Like iOS, content runs under the system navigation bar and a blur fades in behind the pill
 * towards the bottom edge. Reels runs behind the pill too with Reels glass (see ReelsBlur),
 * and otherwise keeps its own layout and stops above it.
 */
final class LiquidGlassController implements ViewTreeObserver.OnPreDrawListener {
    /** Where each part records that it stopped working. */
    private static final Health.Feature BAR = Health.feature("Navigation bar", "Floating bar"),
            SHEET_FILL = Health.feature("Navigation bar", "Fill under sheets"),
            HEADER_GLASS = Health.feature("Liquid Glass", "Header glass"),
            REELS_GLASS = Health.feature("Liquid Glass", "Reels glass");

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
    /** Instagram's own page containers under the bar: the pager of the tabs, and the one beside it. */
    private final int tabPagerId, mainContainerId;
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
    /** Painted behind a floating bar where the page ends above it (see {@link #enforceBacking}). */
    private View backing;
    /** Progressive blur under the Home and Explore headers. Null when switched off or in a preview. */
    private HeaderBlurController headerBlur;
    /**
     * Frosted strip at the bottom of each reel on the Reels tab, or under the solid bar a plain
     * one (see ReelsBlur). Null when neither style may use it, or in a preview.
     */
    private ReelsBlur reelsBlur;
    /** Whether the glass bar runs Reels behind it (Reels glass with Blur videos). */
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
    /** A pre-draw threw: the glass stopped for good, and isn't put back on a new attach. */
    private boolean failed;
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
    /** The room between a floating Expressive bar and the seek bar above it on Reels. */
    private static final int REELS_ABOVE_EXPRESSIVE_DP = 12;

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
        this.reelsTabId = reelsTabId(bar);
        this.tabPagerId = instagramId(bar, "swipeable_tab_view_pager");
        this.mainContainerId = instagramId(bar, "layout_container_main");
        this.sampler = new BackdropSampler(bar, glass::setBackdropLuminance);
        this.snapshots = new SurfaceSnapshots(bar);
        glass.setSnapshots(snapshots);
    }

    LiquidGlassLens lens() {
        return lens;
    }

    /** The Reels tab's id, under Instagram's package or, renamed, the app's own. 0 if none. */
    static int reelsTabId(View view) {
        return instagramId(view, "clips_tab");
    }

    private static int instagramId(View view, String name) {
        android.content.res.Resources res = view.getResources();
        int id = res.getIdentifier(name, "id", "com.instagram.android");
        return id != 0 ? id : res.getIdentifier(name, "id", view.getContext().getPackageName());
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
        lens.setPreview(preview);
        lens.setBelowScreen(() -> bottomInset);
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
            if (!preview) {
                backing = new View(bar.getContext());
                backing.setVisibility(View.GONE);
                parent.addView(backing, parent.indexOfChild(bottomBlur),
                        new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, android.view.Gravity.BOTTOM));
            }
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

        if (!preview && LiquidGlassNavBarPatch.effect(LiquidGlassNavBarPatch.HEADER_BLUR)
                && !Yields.yields(Yields.Part.HEADER_GLASS)) {
            headerBlur = new HeaderBlurController(bar.getRootView(), density,
                    LiquidGlassNavBarPatch.effect(LiquidGlassNavBarPatch.GLASS_HEADER_BUTTONS));
            // 0 while Shrink is the choice, so the header is not moved.
            headerBlur.setHideProgress(lens::hideProgress);
            headerBlur.setHideActive(lens::scrollHides);
            headerBlur.setStatusBarFrozen(lens::statusBarFrozenForHeader);
            headerBlur.setStatusBarFreezeAbort(lens::statusBarFreezeAbort);
        }

        glassReels = LiquidGlassNavBarPatch.effect(LiquidGlassNavBarPatch.REELS_BLUR)
                && LiquidGlassNavBarPatch.BLUR_VIDEOS.get() && ReelsBlur.frostSupported();
        // The solid bar's plain strip doesn't copy the video, so it needs neither of those, only
        // its own switch (off by default: solid bars kept stock Reels before it existed).
        solidReels = extendContent && LiquidGlassNavBarPatch.SOLID_REELS.get();
        if (!preview && (glassReels || solidReels || LiquidGlassNavBarPatch.solidFullScreen())) {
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
        if (!preview) bar.getViewTreeObserver().addOnGlobalLayoutListener(gapKeeper);
        bar.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
                if (failed) return;
                v.getViewTreeObserver().addOnPreDrawListener(LiquidGlassController.this);
                if (!preview) v.getViewTreeObserver().addOnGlobalLayoutListener(gapKeeper);
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
                v.getViewTreeObserver().removeOnPreDrawListener(LiquidGlassController.this);
                v.getViewTreeObserver().removeOnGlobalLayoutListener(gapKeeper);
                glass.discardRecordings();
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
        // The settings menu covers the feed. Put the status bar back; do not hide it again
        // until the next scroll down.
        if (paused) lens.releaseStatusBar();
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
                    // Our slide is not the bar leaving: don't rescan when translationY crosses the height.
                    boolean shown = barShownForLayout();
                    if (shown && !barWasShown) headerBlur.rescanSoon();
                    barWasShown = shown;
                    if (headerBlur.onPreDraw(themeDark(), forced)) relaidOut = true;
                } catch (Throwable t) {
                    // Keep the bar working if the header can't be handled.
                    try {
                        headerBlur.release();
                    } catch (Throwable ignored) {
                    }
                    headerBlur = null;
                    Health.report(HEADER_GLASS, t);
                }
            }
            if (reelsBlur != null) {
                try {
                    // Slid off by another patch (HushGram's Hide the tab bar on Reels), the reels still
                    // fill the screen and shrink above sheets; only the strip under the bar goes.
                    // Our own slide keeps the strip on the bar's layout position. Hide springs
                    // back on Reels, so this only covers that return.
                    boolean ourHide = ourHideSlide()
                            && bar.getVisibility() == View.VISIBLE && bar.getHeight() > 0;
                    boolean slidOff = isBarSlidOff() && !ourHide;
                    // A reel opened from a post, a profile or Explore has no bar at all: it still fills
                    // the screen. Only a Reels viewer Instagram reported counts (see shownViewer), so
                    // chats, the camera and other pages without the bar cost nothing here.
                    boolean opened = bar.getVisibility() != View.VISIBLE && reelsBehindBar(solid)
                            && reelsBlur.shownViewer() != null;
                    slidOff |= opened;
                    boolean on = reelsBehindBar(solid)
                            && (opened || (isBarShown() || ourHide || slidOff) && isReelsSelected());
                    ViewGroup parent = (ViewGroup) bar.getParent();
                    parent.getLocationInWindow(location);
                    // A little above the pill, from its layout position: the bar shrinking while
                    // scrolling mustn't move the strip or the caption above it. That room is for
                    // the glass bar's frost under the caption. The solid bar's strip is only a
                    // shade, so its caption and seek bar stay where stock Reels has them, right
                    // on top of the bar, instead of floating a strip's height above the pill.
                    // The Expressive bars float with round ends: a line all across the screen
                    // touching them looked cramped, so they get a little room.
                    int barTop = location[1] + bar.getTop();
                    int stripTop = solid ? barTop - (styleSource.get().floating() ? dp(REELS_ABOVE_EXPRESSIVE_DP) : 0)
                            : barTop + Math.round(glass.getPill().top) - dp(REELS_STRIP_ABOVE_PILL_DP);
                    // The docked bar lies under the reel, not over it.
                    boolean over = !slidOff && !styleSource.get().docked();
                    if (reelsBlur.onPreDraw(on, opened, solid, over ? stripTop : -1)) relaidOut = true;
                    // The reel may have just gone under (or come out from) the comment bar: the
                    // gap above the navigation bar goes in the same frame, not one later, so the
                    // reel settles in one step.
                    enforceReelBehindNavigation();
                    // The bar goes with the reel's own UI while the reel is small above a sheet.
                    float alpha = 1f - reelsBlur.smallReel();
                    if (bar.getAlpha() != alpha) bar.setAlpha(alpha);
                } catch (Throwable t) {
                    // Everything it changed on the reels goes back with it.
                    reelsBlur.release();
                    reelsBlur = null;
                    bar.setAlpha(1f);
                    Health.report(REELS_GLASS, t);
                }
            }
            if (!preview && isReelsSelected() && isBarShown()) BarSizes.note(bar);
            if (sheetFill != null) {
                try {
                    sheetFill.onPreDraw(contentBehindBar());
                } catch (Throwable t) {
                    sheetFill = null;
                    Health.report(SHEET_FILL, t);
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
            failed = true;
            bar.getViewTreeObserver().removeOnPreDrawListener(this);
            Health.report(BAR, t);
            // Hide's status bar sync ran from here: don't leave the status bar hidden.
            try {
                lens.releaseStatusBar();
            } catch (Throwable ignored) {
            }
            putPagesBack();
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
        for (int i = 0; i < barIndex; i++) {
            View child = parent.getChildAt(i);
            if (child == shadow || child instanceof EdgeBlurView) continue;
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
        if (state != contentState) {
            contentState = state;
            changed = true;
        }
        if (changed || forced) {
            contentWatch.markChanged();
            return true;
        }
        if (!dirty) return false;
        // The glass, the lens poking out above it and the blur along the bottom of the screen.
        float top = bar.getTop() + bar.getTranslationY() - dp(100);
        if (bottomBlur != null && bottomBlur.getVisibility() == View.VISIBLE) {
            top = Math.min(top, bottomBlur.getTop() + bottomBlur.getTranslationY());
        }
        watchRegion.set(0, top, parent.getWidth(), parent.getHeight() + bottomInset);
        return contentWatch.changed(parent, 0, barIndex, watchRegion, shadow);
    }

    /** What changed near the bar (see {@link #contentChanged}). */
    private final ChangeWatch contentWatch = new ChangeWatch();
    private final android.graphics.RectF watchRegion = new android.graphics.RectF();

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
        keepIconsLight(lightOnReels());
        glass.setOverMedia(previewOverMedia != null ? previewOverMedia
                : reelsBlurShown() && LiquidGlassNavBarPatch.REELS_CLEAR_GLASS.get());

        if (shadow != null && shadow.getAlpha() != 0f) shadow.setAlpha(0f);

        stripNativeTabHighlights();
        updateSystemBarInsets();
        enforceGeometry();
        // Before margins, blur and the floating stack, so they see this frame's slide.
        lens.applyScrollHide();
        enforceContentMargins();
        enforceReelBehindNavigation();
        enforceBacking();
        enforceEdgeBlurs(live);
        enforceFloating();
    }

    /**
     * A page that ends above the bar (Reels under the solid bar) leaves the strip around the
     * floating pill to nobody. Where nothing above the bar's container has a background either,
     * those pixels keep whatever the graphics memory held, and on some phones the strip flickered
     * with pieces of other frames (#168). Paint it there, in the page's own black or white.
     */
    private void enforceBacking() {
        if (backing == null) return;
        ViewGroup parent = (ViewGroup) bar.getParent();
        boolean shown = isBarShown() && !styleSource.get().docked() && contentMarginTarget() > 0
                && !paintedBehind(parent);
        int visibility = shown ? View.VISIBLE : View.GONE;
        if (backing.getVisibility() != visibility) backing.setVisibility(visibility);
        if (!shown) return;
        int color = isReelsSelected() || themeDark() ? Color.BLACK : Color.WHITE;
        Drawable bg = backing.getBackground();
        if (!(bg instanceof ColorDrawable) || ((ColorDrawable) bg).getColor() != color) backing.setBackgroundColor(color);
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) backing.getLayoutParams();
        int height = contentMarginTarget() + bottomInset;
        if (lp.height == height && lp.bottomMargin == -bottomInset) return;
        lp.height = height;
        lp.bottomMargin = -bottomInset;
        backing.setLayoutParams(lp);
        relaidOut = true;
    }

    /** Whether {@code view} or something it is in fills its place with a solid background. */
    private static boolean paintedBehind(View view) {
        for (Object v = view; v instanceof View; v = ((View) v).getParent()) {
            Drawable bg = ((View) v).getBackground();
            if (bg != null && bg.getOpacity() == android.graphics.PixelFormat.OPAQUE) return true;
        }
        return false;
    }

    /** Keeps what Instagram pins to a page's bottom corner clear of the bar and its blur. */
    private void enforceFloating() {
        if (instants == null) return;
        int limit = FloatingAboveBar.NO_LIMIT;
        // The blur stays put while Hide slides the bar, so pinned views stay above it too.
        if (barShownForLayout()) {
            // Where the blur above the pill starts, in layout positions (the bar shrinking while
            // scrolling mustn't move what sits above it); a little into its faint top edge.
            ViewGroup parent = (ViewGroup) bar.getParent();
            parent.getLocationInWindow(location);
            // Only while the blur is shown and laid out: under the solid bar it's always gone,
            // never laid out, and its top of 0 lifted the stack to the top of the screen.
            boolean blurLaidOut = bottomBlur != null && bottomBlur.getVisibility() == View.VISIBLE
                    && bottomBlur.getHeight() > 0;
            // The lip is under the pill. Stop the stack at the bar's top (the 8dp added below
            // would otherwise sink into it), not at the lip, or it would sit under the bar.
            int top;
            if (styleSource.get().docked()
                    || bottomBlur != null && bottomBlur.getVisibility() == View.VISIBLE && bottomBlur.edgeOnly()) {
                top = bar.getTop() - dp(8);
            } else if (blurLaidOut) {
                top = bottomBlur.getTop();
            } else {
                top = bar.getTop() - dp(36);
            }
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
        int navBottom = navigationReach(insets);
        parent.getLocationInWindow(location);
        int slack = dp(4);
        int bottom = bar.getRootView().getHeight() - (location[1] + parent.getHeight());
        int newBottom = navBottom > 0 && bottom > 0 && bottom <= navBottom + slack ? bottom : 0;
        if (newBottom > 0 && newBottom != bottomInset) unclipBelow(parent);
        bottomInset = newBottom;
    }

    /**
     * How far up from the screen's bottom Instagram may end its containers to keep clear of the
     * navigation bar: the navigation bar's height, or the gesture area's if that is taller. With
     * Samsung's gesture hint hidden the navigation bar reports no height at all while Instagram
     * still stops above the gesture area, and Reels ended there, over a black strip under the bar.
     */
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

    private void enforceEdgeBlurs(boolean live) {
        if (bottomBlur == null) return;
        boolean barShown = bar.getVisibility() == View.VISIBLE && bar.getHeight() > 0;
        boolean dark = isDark();
        bottomBlur.syncLook();
        // Layout height, not the hide translation and not the shrunk scale: the blur stays where
        // it is while the bar slides off. Edge only: a lip at the physical bottom instead.
        int height = bottomBlur.edgeOnly()
                ? bottomBlur.edgeBandPx()
                : bar.getHeight() + bottomInset + bottomBlur.extraTop;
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
        // Recorded on the other base color.
        glass.invalidateSelf();
    }

    private Boolean forcedDark;

    private boolean isDark() {
        if (forcedDark != null) return forcedDark;
        if (lightOnReels()) return false;
        Integer hint = glass.getHostColorHint();
        if (hint != null && Color.alpha(hint) > 0x80) {
            return ColorMath.luminance(hint) < 0.4f;
        }
        int mode = bar.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return mode == Configuration.UI_MODE_NIGHT_YES;
    }

    /**
     * Light bar on Reels: Instagram paints its bar black on Reels (the color hint), which turns the
     * glass dark with white icons even in light mode. With the setting on and the phone in light
     * mode, the bar keeps its light look there instead.
     */
    private boolean lightOnReels() {
        return forcedDark == null && LiquidGlassNavBarPatch.REELS_LIGHT_BAR.get() && !themeDark() && reelsHint();
    }

    /** Whether Instagram has painted its bar dark (Reels). */
    private boolean reelsHint() {
        Integer hint = glass.getHostColorHint();
        return hint != null && Color.alpha(hint) > 0x80 && ColorMath.luminance(hint) < 0.4f;
    }

    /** Each tab icon's tint as last seen off Reels: Instagram's light one, or Look's color. */
    private final java.util.WeakHashMap<android.widget.ImageView, android.content.res.ColorStateList> lightTints =
            new java.util.WeakHashMap<>();
    /** The tint put on each icon here, to tell it from one Instagram or Look set since. */
    private final java.util.WeakHashMap<android.widget.ImageView, android.content.res.ColorStateList> keptTints =
            new java.util.WeakHashMap<>();
    private int tabIconId = -1;

    /**
     * On Reels Instagram tints its tab icons white for its dark bar. With the bar kept light they
     * get the tint they had off Reels back; elsewhere that tint is noted, and an icon still
     * holding ours gets it back too.
     */
    private void keepIconsLight(boolean light) {
        if (tabIconId == -1) {
            tabIconId = bar.getResources().getIdentifier("tab_icon", "id", bar.getContext().getPackageName());
        }
        if (tabIconId == 0) return;
        for (int i = 0; i < bar.getChildCount(); i++) {
            View child = bar.getChildAt(i);
            View found = child.findViewById(tabIconId);
            if (!(found instanceof android.widget.ImageView)) continue;
            android.widget.ImageView icon = (android.widget.ImageView) found;
            android.content.res.ColorStateList now = icon.getImageTintList();
            android.content.res.ColorStateList kept = keptTints.get(icon);
            if (!light) {
                if (kept != null && now == kept) {
                    android.content.res.ColorStateList back = lightTints.get(icon);
                    icon.setImageTintList(back);
                    now = back;
                }
                keptTints.remove(icon);
                // Only a tint seen off Reels: on them it's Instagram's white one.
                if (!reelsHint()) lightTints.put(icon, now);
                continue;
            }
            android.content.res.ColorStateList want = lightTints.get(icon);
            if (want == null) want = android.content.res.ColorStateList.valueOf(LIGHT_ICON);
            if (now != want) {
                icon.setImageTintList(want);
                keptTints.put(icon, want);
            }
        }
    }

    /** Instagram's icon color in light mode, for an icon never seen off Reels. */
    private static final int LIGHT_ICON = 0xFF0C1014;

    /**
     * Light or dark from Instagram's theme only, for the headers. The bar's color hint is
     * Instagram's Reels black: it can still be black a moment after leaving a reel, and the home
     * header then went dark in light mode (a black header row while the stories tray was down).
     */
    private boolean themeDark() {
        if (forcedDark != null) return forcedDark;
        int mode = bar.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return mode == Configuration.UI_MODE_NIGHT_YES;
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
        // The Bottom gap is measured from the top of the navigation area: of Instagram's bottom
        // padding, only what keeps the bar clear of it stays.
        int padBottom = keptPadBottom();
        if (padBottom != keptPadBottom) {
            keptPadBottom = padBottom;
            appliedForWidth = -1;
        }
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
            int want = baseHeight - empty - (basePadBottom - padBottom) + gap + grow;
            // Also when Instagram's height is already the one wanted (Height at Instagram's own
            // with no Bottom gap): the content margins and the lens go by what is applied here.
            if (lp.height != want || appliedHeight != want) {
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

        int usable = width - padLeft - padRight;
        // The Expressive bars are as wide as their tabs need, which can change with them.
        int expressiveWidth = style.expressive == ExpressiveLayout.NONE ? 0
                : lens.expressive().width(style, usable);
        if (expressiveWidth != appliedExpressiveWidth) {
            appliedExpressiveWidth = expressiveWidth;
            appliedForWidth = -1;
        }
        if (appliedForWidth == width) return;

        int side = dp(style.sideMarginDp);
        int maxPill = dp(MAX_PILL_WIDTH_DP);
        if (usable - 2 * side > maxPill) side = (usable - maxPill) / 2;
        if (expressiveWidth > 0) side = Math.max(0, (usable - expressiveWidth) / 2);

        int inner = dp(style.tabInsetDp);
        appliedPadLeft = padLeft + side + inner;
        appliedPadTop = basePadTop + grow / 2;
        appliedPadRight = padRight + side + inner;
        appliedPadBottom = padBottom + gap + (grow - grow / 2);
        appliedForWidth = width;

        glass.setPillInsets(padLeft + side, padRight + side, padBottom + gap);
        if (bar.getPaddingLeft() != appliedPadLeft || bar.getPaddingTop() != appliedPadTop
                || bar.getPaddingRight() != appliedPadRight || bar.getPaddingBottom() != appliedPadBottom) {
            bar.setPadding(appliedPadLeft, appliedPadTop, appliedPadRight, appliedPadBottom);
            relaidOut = true;
        }
        bar.invalidateOutline();
    }

    /** The width the Expressive bar asked for when the padding was last applied. */
    private int appliedExpressiveWidth;
    /** The bottom padding of Instagram's the padding was last applied with (see keptPadBottom()). */
    private int keptPadBottom = -1;

    /**
     * How much of Instagram's bottom padding to keep: only what keeps the tabs clear of the
     * navigation bar. With gesture navigation Instagram pads its bar a few dp more than the
     * gesture area, so a Bottom gap of 8dp showed as 12dp there and as 8dp with buttons. Never
     * more than Instagram's padding; all of it in a preview, and until the insets are known.
     */
    private int keptPadBottom() {
        if (preview || basePadBottom <= 0 || bar.getHeight() <= 0) return basePadBottom;
        android.view.WindowInsets insets = bar.getRootWindowInsets();
        if (insets == null) return basePadBottom;
        int nav = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R
                ? insets.getInsets(android.view.WindowInsets.Type.navigationBars()).bottom
                : insets.getSystemWindowInsetBottom();
        bar.getLocationInWindow(location);
        // Where the bar ends without any slide of ours or another patch's.
        float bottom = location[1] - bar.getTranslationY() + bar.getHeight();
        int intoNav = Math.round(bottom - (bar.getRootView().getHeight() - nav));
        return Math.min(basePadBottom, Math.max(0, intoNav));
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
        return extendContent && !styleSource.get().docked() && (!isReelsSelected() || reelsBlurShown());
    }

    /** Reels runs behind the bar, with a strip per reel (see ReelsBlur). */
    private boolean reelsBlurShown() {
        return reelsBlur != null && reelsBehindBar(styleSource.get().solid) && isReelsSelected();
    }

    /**
     * Whether Reels may run behind the bar in this style: each style has its own switch for it,
     * Reels glass for the glass bar, and Reels behind solid bar or Full screen Reels for the
     * solid ones (with the docked one, only up behind the status bar).
     */
    private boolean reelsBehindBar(boolean solid) {
        if (!solid) return glassReels;
        return solidReels && !styleSource.get().docked() || LiquidGlassNavBarPatch.solidFullScreen();
    }

    /** False while Instagram hides the bar (gone, collapsed or slid off screen). */
    private boolean isBarShown() {
        return bar.getVisibility() == View.VISIBLE && bar.getHeight() > 0
                && bar.getTranslationY() < bar.getHeight();
    }

    /** Hide itself is sliding or holding this bar off screen. */
    private boolean ourHideSlide() {
        return lens.hideTranslation() > 0f || lens.hideProgress() > 0f;
    }

    /**
     * The bar's slot is still occupied: content margins, the clip, pinned corner views,
     * and the header rescan. Our slide counts. Another patch's slide does not.
     */
    private boolean barShownForLayout() {
        if (ourHideSlide() && bar.getVisibility() == View.VISIBLE && bar.getHeight() > 0) return true;
        return isBarShown();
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
     * Whether a bottom margin is the room Instagram leaves for its tab bar. On its own page
     * containers any margin is: with its newer floating bar Instagram works that room out apart
     * from the bar's height, 0 on most pages and more on Reels, and the two can differ (with
     * Samsung's gesture hint hidden, for one). Elsewhere only a margin of the bar's exact height.
     */
    static boolean isBarMargin(int margin, int barHeight, boolean pageContainer) {
        return margin > 0 && (pageContainer || margin == barHeight);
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
            if (child == shadow || child == backing || child instanceof EdgeBlurView) continue;
            if (!(child.getLayoutParams() instanceof ViewGroup.MarginLayoutParams)) continue;
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) child.getLayoutParams();
            // Only take over the tab bar margin, leave other margins Instagram may set alone.
            boolean page = child.getId() != View.NO_ID
                    && (child.getId() == tabPagerId || child.getId() == mainContainerId);
            if (isBarMargin(lp.bottomMargin, baseHeight, page) && managedContent.put(child, Boolean.TRUE) == null) {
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
        if (!barShownForLayout()) return 0;
        if (contentBehindBar()) return -bottomInset;
        // Slid all the way off by Hide: the page takes the bar's room back instead of leaving an
        // empty band where the bar was. It makes room again as the bar starts coming back.
        return lens.hideProgress() >= 1f ? 0 : appliedHeight;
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

    /** The gap taken from under the bar's container while a reel runs on under the navigation bar, or -1. */
    private int takenGap = -1;
    /** The view the gap was taken from: its bottom margin, or (gapWasPadding) its bottom padding. */
    private java.lang.ref.WeakReference<View> gapView;
    private boolean gapWasPadding;

    /** Nothing runs per frame any more: what the header and the reels changed on the pages goes back. */
    private void putPagesBack() {
        HeaderBlurController header = headerBlur;
        headerBlur = null;
        try {
            if (header != null) header.release();
        } catch (Throwable ignored) {
            // The reels still go back.
        }
        ReelsBlur reels = reelsBlur;
        reelsBlur = null;
        try {
            if (reels != null) {
                reels.release();
                bar.setAlpha(1f);
            }
            enforceReelBehindNavigation();
        } catch (Throwable ignored) {
            // The bar stays as it is.
        }
    }

    /**
     * While the bar is hidden Instagram ends its main container above the navigation bar, so a
     * reel opened from Explore, a post or a profile stopped there, over a black band behind the
     * gesture pill. When the reel goes on under its comment bar (see ReelsBlur.behindNavigation),
     * whose field keeps clear of the pill itself, the container goes down to the screen's bottom
     * too, and is put back as the reel is left. The gap is a bottom margin or a parent's bottom
     * padding a few levels above the bar, whichever has the gap's size.
     */
    private void enforceReelBehindNavigation() {
        boolean want = !preview && !isBarShown() && reelsBlur != null && reelsBlur.behindNavigation();
        View taken = gapView != null ? gapView.get() : null;
        if (!want) {
            if (takenGap < 0) return;
            // Only while the bar stays hidden (left for the camera or a chat), and only over the 0
            // set here: a value Instagram has set since is its own. Back on a page with the bar
            // Instagram has no gap there, and put back, it stayed under Explore and the rest.
            // Unless Instagram asked for it since and was kept from it (see keepsGap): it set it
            // as the reel was left, and without it the bar sat a gap too low.
            if (taken != null && (gapAsked || !isBarShown()) && gapOf(taken, gapWasPadding) == 0) {
                setGap(taken, gapWasPadding, takenGap);
            }
            gapAsked = false;
            takenGap = -1;
            gapView = null;
            relaidOut = true;
            return;
        }
        if (takenGap >= 0) {
            // Instagram may put it back on its own: take it again.
            if (taken != null && gapOf(taken, gapWasPadding) == takenGap) {
                setGap(taken, gapWasPadding, 0);
                relaidOut = true;
            }
            return;
        }
        View view = (View) bar.getParent();
        view.getLocationInWindow(location);
        int gap = view.getRootView().getHeight() - (location[1] + view.getHeight());
        if (gap <= 0) return;
        for (int depth = 0; depth < 6 && view != null; depth++) {
            View parent = view.getParent() instanceof View ? (View) view.getParent() : null;
            if (gapOf(view, false) == gap) {
                take(view, false, gap);
                return;
            }
            if (parent != null && gapOf(parent, true) == gap) {
                take(parent, true, gap);
                return;
            }
            view = parent;
        }
    }

    private final android.view.ViewTreeObserver.OnGlobalLayoutListener gapKeeper = this::keepGapTaken;

    /**
     * Right after a layout, before anything draws: if Instagram put the gap above the navigation
     * bar back (it does as the comments open and close), take it again and lay that view out once
     * more at its full height, there and then. Taken in onPreDraw instead, the frame was skipped
     * but the reel's video surface still moved to the shorter layout: the reel jumped and black
     * showed under it for a frame.
     */
    private void keepGapTaken() {
        if (takenGap <= 0) return;
        View view = gapView != null ? gapView.get() : null;
        if (view == null || !view.isAttachedToWindow() || gapOf(view, gapWasPadding) != takenGap) return;
        try {
            setGap(view, gapWasPadding, 0);
            int left = view.getLeft(), top = view.getTop(), right = view.getRight();
            int bottom = view.getBottom() + (gapWasPadding ? 0 : takenGap);
            view.measure(View.MeasureSpec.makeMeasureSpec(right - left, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(bottom - top, View.MeasureSpec.EXACTLY));
            view.layout(left, top, right, bottom);
        } catch (Throwable t) {
            android.util.Log.w(LiquidGlassNavBarPatch.TAG, "Gap not kept", t);
        }
    }

    /** Instagram's latest margin for the taken gap's view was the gap itself (see keepsGap). */
    private boolean gapAsked;

    /**
     * Whether Instagram is about to put back the gap above the navigation bar that this bar's
     * full screen reel has taken (see {@link #enforceReelBehindNavigation}): it does at every
     * change of its fragment back stack, so as the comments or another sheet open and close.
     * Taken again after, the reel's video was laid out twice, and Instagram showed the reel's
     * cover picture over it for a few frames (a jump, a dark strip under the comment bar) and at
     * times started it again from the beginning.
     */
    static boolean keepsGap(View view, int margin) {
        for (LiquidGlassController c : new java.util.ArrayList<>(REAL)) {
            if (c.takenGap <= 0 || c.gapWasPadding || c.gapView == null || c.gapView.get() != view) continue;
            // Instagram's latest word on it: put back as the reel is left only if it was the gap.
            c.gapAsked = margin == c.takenGap;
            if (c.gapAsked) return true;
        }
        return false;
    }

    private void take(View view, boolean padding, int gap) {
        takenGap = gap;
        gapAsked = false;
        gapWasPadding = padding;
        gapView = new java.lang.ref.WeakReference<>(view);
        setGap(view, padding, 0);
        relaidOut = true;
    }

    static int gapOf(View view, boolean padding) {
        if (padding) return view.getPaddingBottom();
        return view.getLayoutParams() instanceof ViewGroup.MarginLayoutParams
                ? ((ViewGroup.MarginLayoutParams) view.getLayoutParams()).bottomMargin : -1;
    }

    static void setGap(View view, boolean padding, int value) {
        if (padding) {
            if (view.getPaddingBottom() != value) {
                view.setPadding(view.getPaddingLeft(), view.getPaddingTop(), view.getPaddingRight(), value);
            }
        } else if (view.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) view.getLayoutParams();
            if (lp.bottomMargin != value) {
                lp.bottomMargin = value;
                view.setLayoutParams(lp);
            }
        }
    }

    /**
     * Opening a reel from the feed hides the bar at once and takes the feed out of the layout,
     * but Instagram keeps drawing the feed (a disappearing child) at its old size while the reel
     * slides over it. That old size runs on under the navigation bar, and with its parents no
     * longer clipping, the feed and its frosted header showed under the gesture pill and in the
     * status bar until the slide ended. While the bar is hidden nothing runs edge to edge, so
     * clip the content to its own bounds, as it is without the patch.
     */
    private void clipWhileBarHidden(View child) {
        if (!barShownForLayout()) {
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
        return Dims.dp(density, value);
    }
}
