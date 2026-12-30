package app.southstar21.extension.youtubemusic.liquidglass;

import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import app.southstar21.extension.shared.liquidglass.BackdropSampler;
import app.southstar21.extension.shared.settings.ColorMath;
import app.southstar21.extension.shared.settings.Dims;

/**
 * Turns YouTube Music's full width tab bar into a floating pill and keeps it that way.
 * <p>
 * The bar is YouTube Music's {@code pivot_bar}, a Material TabLayout. Its vertical padding grows
 * to the pill's height (WatchWhileLayout measures the bar, so the mini player moves up with
 * it), and its tab strip is inset from the sides, since TabLayout stretches the strip across
 * the whole bar whatever the bar's own side padding. YouTube Music can re-apply its own padding
 * and background at runtime (insets change on rotation), so the controller re-checks the bar on
 * each pre-draw and re-applies its changes whenever YouTube Music has overwritten them.
 * <p>
 * The content runs on under the bar through the patch's hook in WatchWhileLayout.onMeasure.
 */
final class LiquidGlassController implements ViewTreeObserver.OnPreDrawListener {
    // The bar's height, margins and tab inset come from NavbarStyle.

    /** On tablets and landscape the pill stops growing at this width. */
    private static final int MAX_PILL_WIDTH_DP = 520;

    private final ViewGroup bar;
    private final NavbarStyle.Source styleSource;
    private final View shadow;
    private final LiquidGlassDrawable glass;
    private final LiquidGlassLens lens;
    private final StripTabs tabs;
    /** When the glass was last redrawn for what's behind it (uptime ms). */
    private long lastRefresh;
    private final float density;
    /** Progressive blur behind the pill. Null if it can't be added. */
    private EdgeBlurView bottomBlur;
    private final int[] location = new int[2];
    /** The bar's position in the window now and when the glass last refreshed. */
    private final int[] barPosition = new int[2];
    private final int[] lastBarPosition = {Integer.MIN_VALUE, Integer.MIN_VALUE};
    /** How far the bar's container stops short of the screen bottom for the navigation bar. */
    private int bottomInset;

    // Last values we applied, used to notice when YouTube Music overwrites them.
    private int basePadLeft, basePadTop, basePadRight, basePadBottom;
    private int appliedForWidth = -1;
    private int appliedForTabsHeight = -1;
    /** Whether the shadow was set. */
    private boolean styleApplied;
    /** The look the geometry was last worked out from. */
    private NavbarStyle appliedStyle;
    /** In a preview, how far the bar stops short on the right for the docked player, in dp. */
    int previewDockDp;
    /** Driving a preview in the settings rather than YouTube Music's bar. */
    private boolean preview;

    LiquidGlassController(ViewGroup bar, View shadow, boolean extendContent) {
        this(bar, shadow, extendContent, NavbarStyle::get);
    }

    /** @param styleSource where the bar's look comes from: the settings, or a demo's values */
    LiquidGlassController(ViewGroup bar, View shadow, boolean extendContent, NavbarStyle.Source styleSource) {
        this.styleSource = styleSource;
        this.bar = bar;
        this.shadow = shadow;
        this.density = bar.getResources().getDisplayMetrics().density;
        this.glass = new LiquidGlassDrawable(bar, density, styleSource);
        this.tabs = new StripTabs(bar);
        this.lens = new LiquidGlassLens(bar.getContext(), bar, tabs, glass, density, styleSource);
        this.dockJelly = new DockJelly(density);
    }

    LiquidGlassLens lens() {
        return lens;
    }

    /** Installs on YouTube Music's bar: also routes the window's touches and samples the backdrop. */
    void install() {
        install(false);
    }

    /**
     * @param preview a preview in the settings: the caller routes touches to the lens itself,
     *                and the backdrop isn't sampled (the window behind is YouTube Music's)
     */
    void install(boolean preview) {
        this.preview = preview;
        if (!preview) {
            Dock.jelly = dockJelly;
            glass.setJelly(dockJelly);
        }
        basePadLeft = bar.getPaddingLeft();
        basePadTop = bar.getPaddingTop();
        basePadRight = bar.getPaddingRight();
        basePadBottom = bar.getPaddingBottom();

        captureForeignBackground();
        bar.setBackground(glass);
        bar.setClipToPadding(false);

        ViewGroup parent = (ViewGroup) bar.getParent();
        if (lens.getId() == View.NO_ID) lens.setId(View.generateViewId());
        parent.addView(lens, parent.indexOfChild(bar) + 1, overlayLayoutParams(lens.extraTop));
        // In the southstar21 style the pressed drop swells past the bar's top and bottom.
        if (parent.getClipChildren()) parent.setClipChildren(false);
        if (parent instanceof FrameLayout) {
            bottomBlur = new EdgeBlurView(bar.getContext(), density);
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
                    // Lightweight glass paints its own shadow: none cast (the elevation stays,
                    // for the drawing order).
                    NavbarStyle style = styleSource.get();
                    outline.setAlpha(style.lightweight() ? 0f : Math.min(1f, style.shadow));
                }
            });
            // Elevation (and the lens above it) is set from the Shadow setting in enforceGeometry().
            lens.setOutlineProvider(null);
        }

        android.view.Window window = BackdropSampler.windowOf(bar.getContext());
        if (window != null && !preview) TouchRouter.install(window, lens);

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
        enforce(true);
    }

    /** Layout params matching the bar's position, taller by {@code extraTop} (the lens centers itself). */
    private ViewGroup.LayoutParams overlayLayoutParams(int extraTop) {
        ViewGroup.LayoutParams barLp = bar.getLayoutParams();
        int height = barLp.height > 0 ? barLp.height + extraTop : Math.max(0, bar.getHeight()) + extraTop;
        // Copy the bar's params (gravity included) through their own copy constructor, so the
        // lens sits where the bar does.
        try {
            ViewGroup.LayoutParams lp = barLp.getClass().getConstructor(barLp.getClass()).newInstance(barLp);
            lp.height = height;
            return lp;
        } catch (Throwable ignored) {
            // Fall through to the generic copies.
        }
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

    private final LayoutWatch layoutWatch = new LayoutWatch();
    private final android.graphics.Rect watchArea = new android.graphics.Rect();

    /** The bar's area in the window, with the song bar's row above it (its glass shares the bar's backdrop). */
    private android.graphics.Rect watchArea() {
        int top = barPosition[1] - Dims.dp(density, 96);
        watchArea.set(0, top, bar.getRootView().getWidth(), barPosition[1] + bar.getHeight() + bottomInset);
        return watchArea;
    }

    /** Frames skipped in a row because the bar had to be laid out again (see onPreDraw). */
    private int skippedFrames;
    /** This pre-draw put the strip's padding back (YouTube Music had replaced it). */
    private boolean stripPadded;
    @Override
    public boolean onPreDraw() {
        // The garage's hidden copy of the bar: nothing to keep up until it shows.
        if (preview && !bar.isShown()) return true;
        try {
            boolean wasRequested = bar.isLayoutRequested();
            ViewGroup stripBefore = tabs.strip();
            boolean stripWasRequested = stripBefore != null && stripBefore.isLayoutRequested();
            stripPadded = false;
            // Redraw the glass only when what's behind it can have changed: while a finger is
            // down or content scrolls (flings included), when something the recording keeps as it
            // was changed, when the bar itself moved (the player sheet sliding it down), and once
            // a second for anything else. Redrawing every frame schedules another frame each
            // time, so the app never stopped drawing. (YouTube Music redraws on its own while the mini
            // player's title scrolls; the glass needn't follow every one of those frames.)
            long now = android.os.SystemClock.uptimeMillis();
            bar.getLocationInWindow(barPosition);
            boolean moved = barPosition[0] != lastBarPosition[0] || barPosition[1] != lastBarPosition[1];
            // Something under the glass that the recording keeps as it was changed (see LayoutWatch).
            boolean changed = layoutWatch.changed((ViewGroup) bar.getParent(), bar, watchArea());
            boolean refresh = changed || Interaction.moving(now) || moved || now - lastRefresh > 1000;
            enforce(refresh);
            if (refresh) {
                lastRefresh = now;
                lastBarPosition[0] = barPosition[0];
                lastBarPosition[1] = barPosition[1];
                if (bar.getVisibility() == View.VISIBLE) glass.refreshBackdrop();
            }
            tabs.update();
            enforceStripPadding();
            lens.layout.sync(refresh);
            // YouTube Music re-applies its own padding (or rebuilds the tabs) when switching tabs.
            // Putting ours back asks for a new layout, but this frame would still be drawn with
            // YouTube Music's: a flash of a full width, squashed bar. Skip it and draw after the
            // layout instead (a few frames at most, so a fight can never freeze the app).
            // Only for a layout this pre-draw asked for, and only while the bar shows: YouTube Music
            // hides the bar while the full player is open, a hidden view is never laid out, and a
            // request left in it skipped three frames of every four until the player closed.
            ViewGroup strip = tabs.strip();
            boolean stripRequested = strip != null && strip.isLayoutRequested()
                    && (stripPadded || !(strip == stripBefore && stripWasRequested));
            boolean relayout = bar.isShown()
                    && ((!wasRequested && bar.isLayoutRequested()) || stripRequested);
            if (relayout && !dockMoved && skippedFrames < 3) {
                skippedFrames++;
                return false;
            }
            skippedFrames = 0;
        } catch (Throwable t) {
            bar.getViewTreeObserver().removeOnPreDrawListener(this);
            android.util.Log.e(LiquidGlassNavBarPatch.TAG, "Disabling liquid glass", t);
        }
        return true;
    }

    /** What's behind a preview changed: its glass looks again on the next frame. */
    void look() {
        lastRefresh = 0;
    }

    private void enforce(boolean refresh) {
        if (bar.getBackground() != glass) {
            captureForeignBackground();
            bar.setBackground(glass);
        }

        glass.setDark(isDark());

        if (shadow != null && shadow.getAlpha() != 0f) shadow.setAlpha(0f);

        updateSystemBarInsets();
        enforceGeometry();
        enforceDock();
        enforceStripPadding();
        enforceEdgeBlurs(refresh);
    }

    /**
     * YouTube Music stops its main panel above the navigation bar. Measure that gap (0 where the
     * window itself already stops there).
     */
    private void updateSystemBarInsets() {
        ViewGroup parent = (ViewGroup) bar.getParent();
        android.view.WindowInsets insets = preview ? null : bar.getRootWindowInsets();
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

    private void enforceEdgeBlurs(boolean refresh) {
        if (bottomBlur == null) return;
        boolean barShown = bar.getVisibility() == View.VISIBLE && bar.getHeight() > 0;
        boolean dark = isDark();
        NavbarStyle style = styleSource.get();
        bottomBlur.setEdgeOnly(style.edgeOnly);
        int height = bottomBlur.heightFor(bar.getHeight() + bottomInset);
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) bottomBlur.getLayoutParams();
        if (lp.height != height || lp.bottomMargin != -bottomInset) {
            lp.height = height;
            lp.bottomMargin = -bottomInset;
            bottomBlur.setLayoutParams(lp);
        }
        bottomBlur.setDark(dark);
        // YouTube Music slides the bar down (then hides it) as the full player opens: fade the
        // blur out along with it rather than dropping it the moment the bar goes.
        float slid = bar.getHeight() > 0 ? bar.getTranslationY() / bar.getHeight() : 0f;
        // The band lies over the player's page too, so it's gone by the time that covers the app's.
        float alpha = Math.max(0f, Math.min(1f, 1f - slid)) * (preview ? 1f : Dock.underPlayer());
        if (bottomBlur.getAlpha() != alpha) bottomBlur.setAlpha(alpha);
        // Lightweight glass has no blurred band along the bottom: a whole screen wide blur.
        boolean wanted = style.bottomBlur && !style.lightweight();
        int visibility = barShown && alpha > 0f && wanted ? View.VISIBLE : View.GONE;
        if (bottomBlur.getVisibility() != visibility) {
            bottomBlur.setVisibility(visibility);
            // Turned off, nothing of it stays; shown again, it starts from what's behind it now.
            if (wanted) refresh = true;
            else bottomBlur.drop();
        }
        // Like the glass: re-recording what's behind it every frame kept the app drawing.
        if (visibility == View.VISIBLE && refresh) bottomBlur.refreshBackdrop();
    }

    /**
     * Keep a background YouTube Music sets as a hint for the glass tint, then put our drawable back.
     */
    private void captureForeignBackground() {
        Drawable bg = bar.getBackground();
        if (bg == null || bg == glass) return;
        glass.setHostColorHint(bg instanceof ColorDrawable ? ((ColorDrawable) bg).getColor() : null);
    }

    /** YouTube Music is dark whatever the system theme. */
    private Boolean forcedDark = Boolean.TRUE;

    private boolean isDark() {
        if (forcedDark != null) return forcedDark;
        Integer hint = glass.getHostColorHint();
        if (hint != null && Color.alpha(hint) > 0x80) {
            return ColorMath.luminance(hint) < 0.4f;
        }
        int mode = bar.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return mode == Configuration.UI_MODE_NIGHT_YES;
    }

    /** 0 = the bar spans the row, 1 = it makes room for the docked player on its right. */
    private float dockProgress;
    /** When the narrowing last stepped (uptime ms), 0 while it's at rest. */
    private long lastDockStep;
    /** The bar's margin changed in this pre-draw: its new layout is one frame behind, which is fine. */
    private boolean dockMoved;

    /**
     * Narrows the bar from the right while a mini player is on screen (see {@link Dock}),
     * easing a step each frame. The bar moves with a right margin rather than the pill's
     * insets, so the docked player's touches never land on the bar.
     */
    private void enforceDock() {
        dockMoved = false;
        // A preview has its own player, and leaves the real dock's numbers alone.
        if (preview) {
            setRightMargin(bar, dp(previewDockDp));
            setRightMargin(lens, dp(previewDockDp));
            return;
        }
        // Out of sight, or sliding as the player opens: nobody sees the rest of it.
        boolean away = Dock.away(bar);
        if (away && !dockJelly.tied()) endDockJelly();
        float target = Dock.resting && Dock.playerShown && Dock.rightInset >= 0 && !Dock.leaving ? 1f : 0f;
        if (jellySongBar(target)) {
            // The docked player stays, only its song bar moves.
        } else if (!away && jellyDock(target)) {
            // Moved in jellyDock.
        } else if (dockProgress != target && (bar.getVisibility() != View.VISIBLE || bar.getTranslationY() != 0f)) {
            // Nobody sees the bar move while it's hidden or sliding: change it in one step
            // rather than a relayout every frame.
            dockProgress = target;
            lastDockStep = 0;
        } else if (dockProgress != target) {
            // 30% of the way each 60Hz frame, as fast on any refresh rate.
            long now = android.os.SystemClock.uptimeMillis();
            float frames = lastDockStep == 0 ? 1f : Math.max(0f, Math.min(4f, (now - lastDockStep) / 16.67f));
            lastDockStep = now;
            dockProgress += (target - dockProgress) * (1f - (float) Math.pow(0.7, frames));
            if (Math.abs(target - dockProgress) < 0.01f) {
                dockProgress = target;
                lastDockStep = 0;
            } else {
                bar.postInvalidateOnAnimation();
            }
        }
        int margin = Math.round(dockProgress * dp(Dock.widthDp() + Dock.gapDp()));
        if (dockJelly.active() && !dockJelly.tied()) margin = Math.max(0, Math.round(dockJelly.room() * dp(Dock.widthDp() + Dock.gapDp())));
        if (setRightMargin(bar, margin)) dockMoved = true;
        setRightMargin(lens, margin);
        // The edge blur sits above the player: keep it off the docked capsule.
        if (bottomBlur != null) {
            if (Dock.capsuleShown && bottomBlur.getHeight() > 0) {
                // The capsule wherever it is now: it rises out of the blur as the player opens.
                bottomBlur.getLocationOnScreen(location);
                bottomBlur.setHole(Dock.cover.left - location[0], Dock.cover.top - location[1],
                        Dock.cover.right - location[0], Dock.cover.bottom - location[1]);
            } else {
                bottomBlur.setHole(0, 0, 0, 0);
            }
        }
    }

    private final DockJelly dockJelly;

    /** Jelly mode: the docked player melts out of the bar or back into it. False when that's not on. */
    private boolean jellyDock(float target) {
        boolean starts = dockProgress != target;
        if (!starts && !dockJelly.active()) return false;
        if (starts && (preview || !dockJelly.go(target == 1f, bar.getContext()))) return false;
        // Where the ordinary motion would be once this is over.
        dockProgress = target;
        long now = android.os.SystemClock.uptimeMillis();
        float dt = lastDockStep == 0 ? 1f / 120f : Math.min(1f / 30f, (now - lastDockStep) / 1000f);
        lastDockStep = now;
        if (dockJelly.step(dt)) {
            bar.postInvalidateOnAnimation();
        } else {
            lastDockStep = 0;
        }
        // The last time too: the bar's and the song bar's own glass again.
        glass.invalidateSelf();
        return true;
    }

    private float lastSlide = 1f;

    /** Jelly mode: the song bar comes out of the tab bar as the open player closes. */
    private boolean jellySongBar(float target) {
        boolean stays = target == 1f && dockProgress == 1f && !preview;
        // Still coming out of the bar: that goes on, unless the player opens.
        if (stays && dockJelly.active() && !dockJelly.tied() && Dock.slide >= 0.98f) return false;
        if (!stays || bar.getVisibility() != View.VISIBLE) {
            if (dockJelly.tied()) endDockJelly();
            return false;
        }
        long now = android.os.SystemClock.uptimeMillis();
        float dt = lastDockStep == 0 ? 1f / 120f : Math.min(1f / 30f, (now - lastDockStep) / 1000f);
        boolean moved = dockJelly.follow(Dock.slide, bar.getTranslationY() == 0f, dt, bar.getContext());
        lastDockStep = moved ? now : 0;
        if (moved) bar.postInvalidateOnAnimation();
        if (moved || dockJelly.active() && Dock.slide != lastSlide) glass.invalidateSelf();
        lastSlide = Dock.slide;
        return dockJelly.active();
    }

    private void endDockJelly() {
        if (!dockJelly.active()) return;
        dockJelly.stop();
        glass.invalidateSelf();
    }

    private static boolean setRightMargin(View view, int margin) {
        ViewGroup.LayoutParams lp = view.getLayoutParams();
        if (!(lp instanceof ViewGroup.MarginLayoutParams)) return false;
        ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) lp;
        if (mlp.rightMargin == margin) return false;
        mlp.rightMargin = margin;
        view.setLayoutParams(mlp);
        return true;
    }

    private void enforceGeometry() {
        // The whole row's width: the bar's own shrinks while the player is docked.
        int width = ((View) bar.getParent()).getWidth();
        if (width <= 0) return;
        NavbarStyle style = styleSource.get();
        if (style != appliedStyle) {
            appliedStyle = style;
            styleApplied = false;
            lens.fit(style);
        }
        if (!styleApplied) {
            styleApplied = true;
            appliedForWidth = -1;
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                // 3dp at the default 50%; the lens stays just above the bar.
                float elevation = 6f * density * style.shadow;
                bar.setElevation(elevation);
                lens.setElevation(elevation + 0.1f);
                bar.invalidateOutline();
            }
        }

        // The bar's own padding is YouTube Music's (the navigation bar below it), and it re-applies
        // it all the time (every half second or so on the Search tab). Never touch it: the pill
        // is made from the strip's padding instead (see enforceStripPadding), and only follows
        // the bar's padding here.
        if (bar.getPaddingLeft() != basePadLeft || bar.getPaddingTop() != basePadTop
                || bar.getPaddingRight() != basePadRight || bar.getPaddingBottom() != basePadBottom) {
            basePadLeft = bar.getPaddingLeft();
            basePadTop = bar.getPaddingTop();
            basePadRight = bar.getPaddingRight();
            basePadBottom = bar.getPaddingBottom();
            appliedForWidth = -1;
        }
        if (!preview) Dock.barPadTop = basePadTop;

        // Keep the lens as tall as the bar plus its overhang.
        ViewGroup.LayoutParams lensLp = lens.getLayoutParams();
        int wantLens = bar.getHeight() + lens.extraTop;
        if (lensLp != null && bar.getHeight() > 0 && lensLp.height != wantLens) {
            lensLp.height = wantLens;
            lens.setLayoutParams(lensLp);
        }

        // The strip's padding grows the pill from the tabs' own height (48dp) to the chosen one.
        ViewGroup strip = tabs.strip();
        View firstTab = strip != null && strip.getChildCount() > 0 ? strip.getChildAt(0) : null;
        int tabsHeight = firstTab != null && firstTab.getHeight() > 0 ? firstTab.getHeight() : dp(48);
        int lift = firstTab != null ? contentLift(firstTab) : 0;
        if (appliedForWidth == width && appliedForTabsHeight == tabsHeight && appliedLift == lift) return;
        appliedForWidth = width;
        appliedForTabsHeight = tabsHeight;
        appliedLift = lift;

        int gap = dp(style.bottomGapDp);
        int grow = Math.max(0, dp(style.heightDp) - tabsHeight);

        int side = dp(style.sideMarginDp);
        int maxPill = dp(MAX_PILL_WIDTH_DP);
        int usable = width - basePadLeft - basePadRight;
        if (usable - 2 * side > maxPill) side = (usable - maxPill) / 2;
        int inner = dp(style.tabInsetDp);
        // The docked player ends where the full width pill would.
        if (!preview) {
            Dock.rightInset = basePadRight + side;
            Dock.leftInset = basePadLeft + side;
        }

        stripLeft = stripRight = side + inner;
        // Centred on the pill by what the tabs show (icon and label), not by their boxes.
        lift = Math.min(lift, grow / 2);
        stripTop = grow / 2 - lift;
        stripBottom = grow - grow / 2 + gap + lift;

        glass.setPillInsets(basePadLeft + side, basePadTop, basePadRight + side, basePadBottom + gap);
        bar.invalidateOutline();
    }

    private int appliedLift;

    /**
     * How far a tab's icon and label sit below the tab's middle, in px: YouTube Music's tabs
     * leave more room above the icon than below the label.
     */
    private static int contentLift(View tab) {
        if (!(tab instanceof ViewGroup) || tab.getHeight() == 0) return 0;
        int[] span = {Integer.MAX_VALUE, Integer.MIN_VALUE};
        contentSpan((ViewGroup) tab, 0, span, 0);
        if (span[0] >= span[1]) return 0;
        int above = span[0], below = tab.getHeight() - span[1];
        return Math.max(0, (above - below) / 2);
    }

    /** The top and bottom of the visible leaf views under {@code group}, in its coordinates. */
    private static void contentSpan(ViewGroup group, int top, int[] span, int depth) {
        if (depth > 3) return;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child.getVisibility() != View.VISIBLE || child.getHeight() == 0) continue;
            int childTop = top + child.getTop();
            if (child instanceof ViewGroup && ((ViewGroup) child).getChildCount() > 0) {
                contentSpan((ViewGroup) child, childTop, span, depth + 1);
            } else {
                span[0] = Math.min(span[0], childTop + child.getPaddingTop());
                span[1] = Math.max(span[1], childTop + child.getHeight() - child.getPaddingBottom());
            }
        }
    }

    /** The strip's padding: the pill's height and side insets (-1 until the bar is measured). */
    private int stripLeft = -1, stripTop, stripRight, stripBottom;

    /**
     * The tab strip (TabLayout's only child) carries the pill: its side padding insets the
     * tabs (TabLayout stretches the strip across the bar whatever the bar's padding), and its
     * top and bottom padding grow the bar, which WatchWhileLayout measures, so the mini player
     * moves up with it. TabLayout only resets the strip's padding when it changes mode.
     */
    private void enforceStripPadding() {
        ViewGroup strip = tabs.strip();
        if (strip == null || stripLeft < 0) return;
        if (strip.getPaddingLeft() != stripLeft || strip.getPaddingTop() != stripTop
                || strip.getPaddingRight() != stripRight || strip.getPaddingBottom() != stripBottom) {
            strip.setPadding(stripLeft, stripTop, stripRight, stripBottom);
            stripPadded = true;
        }
    }

    private int dp(int value) {
        return Dims.dp(density, value);
    }
}
