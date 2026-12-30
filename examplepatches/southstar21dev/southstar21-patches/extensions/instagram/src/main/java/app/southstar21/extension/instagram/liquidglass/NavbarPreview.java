package app.southstar21.extension.instagram.liquidglass;

import static app.southstar21.extension.instagram.liquidglass.PreviewCards.customizer;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import app.southstar21.extension.shared.settings.Dims;
import app.southstar21.extension.shared.settings.SystemColors;

import app.southstar21.extension.instagram.settings.Setting;
import app.southstar21.extension.instagram.liquidglass.PreviewDemo.Demo;
import app.southstar21.extension.instagram.liquidglass.PreviewDemo.Scene;
import app.southstar21.extension.instagram.liquidglass.PreviewDemo.HeaderScene;
import app.southstar21.extension.instagram.liquidglass.PreviewDemo.ShareScene;
import app.southstar21.extension.instagram.liquidglass.PreviewDemo.Act;
import app.southstar21.extension.instagram.liquidglass.PreviewFeed.Feed;
import app.southstar21.extension.shared.settings.Tr;

/**
 * A live glass bar for the settings: the same controller, drawable and lens as on
 * Instagram's bar, over a sample feed that scrolls by itself.
 * <ul>
 *   <li>{@link #customizer}: the Customize navbar page's preview, following the settings as
 *   they change, with a toolbar (light/dark, backdrop, pause, hold to compare) and presets.</li>
 *   <li>{@link #demo}: the clip behind a setting's "?" button. That one setting sweeps between
 *   low and high on its own while the bar acts out what shows it (a drag, taps, scrolling).
 *   Drawn live, so it costs no space.</li>
 * </ul>
 * Tap or drag along the bar to try the selection; drag the feed to scroll it.
 */
@SuppressLint("ViewConstructor")
final class NavbarPreview extends FrameLayout {
    /** Instagram's tabs: Home, Reels, Messages, Search, Profile, some of which Hide navigation buttons takes away. */
    private static final int TABS = 5;
    /** How long the "Switch after the glide" demo stops for, standing in for Instagram building a page. */
    private static final long PAGE_BUILD_MS = 130;
    static final String[] BACKDROPS = {"Photos", "Text", "Colors"};

    // Kept across page rebuilds (a preset or a switch rebuilds the page).
    static Boolean previewDark;
    static int backdrop;
    static boolean paused;

    final float density;
    final boolean appDark;
    boolean dark;
    final LinearLayout bar;
    final Feed feed;
    final LiquidGlassController controller;
    final Demo demo;
    TouchRouter router;
    boolean comparing;
    long lastUserTouch;
    /** The demo's mock screen around the bar (a header, a share sheet), or null. */
    Scene scene;
    /** The garage's own choices, kept apart from the customize page's: theme, backdrop, feed speed. */
    private Boolean garageTheme;
    int garageBackdrop = -1;
    float feedSpeed = 1f;

    /** The preview's parts, each in its own class. */
    final PreviewDemo demoScenes = new PreviewDemo(this);
    final PreviewFeed fakeFeed = new PreviewFeed(this);

    // region Factories

    /** The solid bar's customize page preview, with its toolbar. (The glass has the garage.) */
    static View solidCustomizer(Activity activity, Runnable refresh) {
        return customizer(activity);
    }

    /** The navigation bar page's choice of style, from {@link PreviewCards#styleCards}. */
    static View styleCards(Activity activity, Runnable refresh) {
        return PreviewCards.styleCards(activity, refresh);
    }

    /** The looping demo of one setting, for its "?" button. */
    static View demo(Activity activity, Setting setting) {
        // No demo of their own: the explanation says it all.
        if (setting == LiquidGlassNavBarPatch.REELS_FULL_SCREEN
                || setting == LiquidGlassNavBarPatch.REELS_GLASS_SEEK
                || setting == LiquidGlassNavBarPatch.REELS_GLASS_BUTTONS
                || setting == LiquidGlassNavBarPatch.EXPRESSIVE_REELS_CENTER
                || setting == LiquidGlassNavBarPatch.REELS_SEEK_ALWAYS
                || setting == LiquidGlassNavBarPatch.JELLY
                || setting == LiquidGlassNavBarPatch.REELS_SEEK_HAPTICS
                || setting == LiquidGlassNavBarPatch.WHITE_HEADER_TITLE
                || setting == LiquidGlassNavBarPatch.SOLID_FULL_SCREEN
                || setting == LiquidGlassNavBarPatch.SOLID_REELS) {
            return null;
        }
        return new NavbarPreview(activity, setting, null);
    }

    /** What the Glass studio shows on one of its previews, read whenever it draws again. */
    interface Studio {
        /** The part's glass is on. */
        boolean on();

        /** Header: the glass circles behind its buttons. */
        boolean buttons();

        /** Reels: the bar turns to clearer glass. */
        boolean clear();

        /** Header: the title turns white over the posts. */
        boolean whiteTitle();

        /** Reels: up behind the status bar. */
        boolean fullScreen();

        /** Reels: the strip behind the bar is frosted; off, the reel stays sharp there. */
        boolean frostedStrip();

        /** Share menu: glass buttons (Add to story and the rest). */
        boolean shareButtons();

        /** Comments: a glass text field. */
        boolean commentsField();
    }

    /** The Glass studio's preview of one part, still until {@link #studioChanged()}. */
    Studio studio;
    private int studioFrames;

    /**
     * A preview for the Glass studio: the part ({@link GlassLook#HEADER} and so on) with the real
     * glass, as {@code studio} and the studio's draft say. It holds still and stops drawing once
     * settled, like a still; {@link #studioChanged()} draws it again.
     */
    static NavbarPreview studio(Activity activity, int part, Studio studio) {
        Setting setting = part == GlassLook.HEADER ? LiquidGlassNavBarPatch.GLASS_HEADER_BUTTONS
                : part == GlassLook.REELS ? LiquidGlassNavBarPatch.REELS_BLUR
                : part == GlassLook.SHARE ? LiquidGlassNavBarPatch.GLASS_SHARE_MENU
                : LiquidGlassNavBarPatch.GLASS_COMMENTS;
        NavbarPreview preview = new NavbarPreview(activity, setting, null, studio);
        // The header's preview: scrolled down a little, so a photo sits under the glass.
        if (part == GlassLook.HEADER) preview.feed.scroll = 200 * preview.density;
        preview.still();
        preview.studioFrames = STILL_FRAMES;
        return preview;
    }

    /** A picture behind the bar in place of the feed; it holds still, and a drag on it is the page's. */
    android.graphics.Bitmap picture;
    /** How long this keeps drawing after a touch or a change, on top of a still's few frames. */
    private long settleNs;
    private long settleUntil;

    /**
     * The Style page's stage: the user's bar as it is stored, under the header as {@code studio}
     * has it, over a picture. It answers touches like the real bar, but draws only until the bar
     * has come to rest.
     */
    static NavbarPreview styleStage(Activity activity, Studio studio, android.graphics.Bitmap picture) {
        NavbarPreview preview = new NavbarPreview(activity, LiquidGlassNavBarPatch.GLASS_HEADER_BUTTONS, NavbarStyle::get,
                studio);
        preview.framed = true;
        preview.picture = picture;
        preview.settleNs = 1_300_000_000L;
        preview.still();
        preview.studioFrames = STILL_FRAMES;
        return preview;
    }

    /** A still of a bar in {@code style} over a picture. */
    static NavbarPreview pictured(Activity activity, NavbarStyle style, android.graphics.Bitmap picture) {
        NavbarPreview preview = new NavbarPreview(activity, null, () -> style);
        preview.picture = picture;
        // The Glow bar starts as a pill: until it has grown out and its light is gone.
        if (style.expressive == ExpressiveLayout.GLOW) preview.settleNs = 2_200_000_000L;
        preview.still();
        return preview;
    }

    /** Something moves for a moment: draws again until that's done. */
    private void stir() {
        settleUntil = System.nanoTime() + settleNs;
        studioChanged();
    }

    /** Whether a still has to go on drawing, whatever its frames say. */
    boolean stirring() {
        return garageGlide || settleUntil != 0 && System.nanoTime() < settleUntil;
    }

    /** The studio's values changed: draw again until the glass has settled. */
    void studioChanged() {
        if (twin != null) twin.studioChanged();
        if (studio == null && settleNs == 0) return;
        if (settleNs != 0 && !stirring()) settleUntil = System.nanoTime() + settleNs;
        studioFrames = STILL_FRAMES;
        restill();
        feed.invalidate();
        if (isAttachedToWindow()) postTicker();
    }

    /**
     * A garage's stage: the bar drawn from {@code source}, the garage's draft, over a picture. It
     * answers touches like the real bar and draws only until it has come to rest;
     * {@link #studioChanged()} draws it again.
     */
    static NavbarPreview garage(Activity activity, NavbarStyle.Source source, android.graphics.Bitmap picture) {
        NavbarPreview preview = new NavbarPreview(activity, null, source);
        preview.picture = picture;
        preview.settleNs = 1_300_000_000L;
        preview.still();
        preview.carryIn();
        return preview;
    }

    /** Another picture behind the bar. */
    void setPicture(android.graphics.Bitmap bitmap) {
        if (twin != null) twin.setPicture(bitmap);
        picture = bitmap;
        studioChanged();
    }

    /**
     * A second stage that shows {@code source} on the same moment as {@code leader}: its feed
     * stands where the leader's is, and the theme, backdrop, tab, glide and feed speed set on the
     * leader carry over. The garage lays it over its stage, left of the compare line, so both
     * looks show side by side. Touches reach it only if its holder hands them on.
     */
    static NavbarPreview twinOf(Activity activity, NavbarPreview leader, NavbarStyle.Source source) {
        NavbarPreview twin = new NavbarPreview(activity, null, source);
        twin.leader = leader;
        leader.twin = twin;
        twin.garageTheme = leader.garageTheme;
        twin.applyTheme();
        twin.garageBackdrop = leader.garageBackdrop;
        twin.feedSpeed = leader.feedSpeed;
        twin.feed.scroll = leader.feed.scroll;
        if (leader.picture != null) {
            twin.picture = leader.picture;
            twin.settleNs = leader.settleNs;
            twin.still();
        }
        int tab = leader.selectedIndex();
        for (int i = 0; i < twin.bar.getChildCount(); i++) {
            twin.bar.getChildAt(i).setSelected(i == tab);
            // Taps reach both stages: one click sound.
            twin.bar.getChildAt(i).setSoundEffectsEnabled(false);
        }
        return twin;
    }

    /** The stage this one keeps in step with ({@link #twinOf}), and the one keeping in step with this. */
    NavbarPreview leader, twin;

    /** A stage on its own, e.g. a build in a list: like the garage's, without its handed-over tab. */
    static NavbarPreview standalone(Activity activity, NavbarStyle.Source source) {
        return new NavbarPreview(activity, null, source);
    }

    /**
     * The tab and the feed's place handed from one stage to the next: from the garage card to
     * the garage as it opens, and back to the card as it closes, so the one growing out of or
     * shrinking into the other shows the same thing and nothing jumps.
     */
    private static int carryTab = -1;
    private static float carryScroll = Float.NaN;

    void carryOut() {
        carryTab = selectedIndex();
        carryScroll = feed.scroll;
    }

    /** Takes the handed over tab and feed place, if any. Before the stage is on screen. */
    void carryIn() {
        if (carryTab >= 0 && carryTab < bar.getChildCount()) {
            for (int i = 0; i < bar.getChildCount(); i++) bar.getChildAt(i).setSelected(i == carryTab);
        }
        if (!Float.isNaN(carryScroll)) feed.scroll = carryScroll;
        carryTab = -1;
        carryScroll = Float.NaN;
    }

    // endregion

    // region Garage

    void garageTheme(boolean dark) {
        if (twin != null) twin.garageTheme(dark);
        garageTheme = dark;
        applyTheme();
        restill();
        if (settleNs != 0) stir();
    }

    boolean isDark() {
        return dark;
    }

    /** A poster's gradient, for {@link #garagePoster}. */
    int posterPalette;

    /**
     * A poster behind the bar (5): one gradient with a sun and stripes, as tall as the stage, for
     * a theme's picture in a list. {@code palette} picks the gradient.
     */
    void garagePoster(int palette) {
        posterPalette = palette;
        garageBackdrop(5);
        feed.invalidate();
    }

    /** 0 photos, 1 text, 2 colors, 4 a grid (straight lines show where glass bends them), 5 a poster. */
    void garageBackdrop(int kind) {
        if (twin != null) twin.garageBackdrop(kind);
        if (kind == garageBackdrop) return;
        // From one backdrop to another (the grid for a close-up, back to photos): a cross-fade.
        if (garageBackdrop >= 0 && isAttachedToWindow()) {
            fadeFrom = garageBackdrop;
            fadeStart = System.nanoTime();
        }
        garageBackdrop = kind;
        restill();
        feed.invalidate();
    }

    static final long BACKDROP_FADE_NS = 260_000_000L;
    int fadeFrom = -1;
    long fadeStart;

    /** How fast the feed scrolls by itself: 1 normally, faster for a test drive. */
    void feedSpeed(float speed) {
        if (twin != null) twin.feedSpeed(speed);
        feedSpeed = speed;
    }

    /** Frames a still preview draws before it stops (for the glass to settle); -1 for a live one. */
    private static final int STILL_FRAMES = 6;
    int stillFrames = -1;

    /**
     * Makes this a still: the feed stands, and once the glass has settled it stops drawing, so
     * a page can show many of them, e.g. the garage's saved builds.
     */
    void still() {
        feedSpeed = 0f;
        stillFrames = STILL_FRAMES;
        // A still is a picture of a bar: its glint doesn't follow the phone.
        controller.lens().setTiltStill(true);
    }

    /** Back from {@link #still()}: the feed moves and the glass draws every frame again. */
    void unstill() {
        if (stillFrames < 0) return;
        feedSpeed = 1f;
        stillFrames = -1;
        controller.lens().setTiltStill(false);
        controller.freeze(false);
        feed.invalidate();
    }

    private float heldSpeed = Float.NaN;

    /**
     * Holds a live preview still while its page is on its way out, so it doesn't draw its glass
     * every frame of the slide; {@link #letGo} starts it again (the page stayed after all).
     */
    void hold() {
        if (twin != null) twin.hold();
        if (stillFrames >= 0 || demo != null || garageGlide) return;
        heldSpeed = feedSpeed;
        still();
    }

    void letGo() {
        if (twin != null) twin.letGo();
        if (Float.isNaN(heldSpeed)) return;
        feedSpeed = heldSpeed;
        heldSpeed = Float.NaN;
        stillFrames = -1;
        controller.lens().setTiltStill(false);
        // Out of sight it stays paused; it goes on once it can be seen (see keepGoing).
        if (!unseen) controller.freeze(false);
        feed.invalidate();
    }

    // region Out of sight

    /**
     * Paused because nobody can see it: scrolled out of its page, its page put away or covered
     * by another window of ours. A live stage draws its glass every frame, so it stops until it
     * can be seen again (see {@link #keepGoing}).
     */
    private boolean unseen;
    /** How many windows of ours cover this stage's window (see {@link #cover}). */
    private int covers;
    private long unseenSince;
    private final android.graphics.Rect seenRect = new android.graphics.Rect();
    private android.view.ViewTreeObserver watchedTree;
    /** While paused: each frame its window draws (a scroll, a page sliding), whether it shows again. */
    private final android.view.ViewTreeObserver.OnPreDrawListener seenWatch = () -> {
        if (unseen && canBeSeen()) wake();
        return true;
    };

    /** Every stage on a window, for {@link #cover}. */
    private static final java.util.Set<NavbarPreview> ON_WINDOW =
            java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());

    static {
        // The shared sheets pause the stages they cover. Set as the first stage can exist, so
        // before any sheet could cover one.
        app.southstar21.extension.shared.settings.BottomSheet.stages =
                new app.southstar21.extension.shared.settings.BottomSheet.Stages() {
                    @Override
                    public Object cover(View card) {
                        return LiquidGlassNavBarPatch.coverStagesUnder(card);
                    }

                    @Override
                    public void uncover(Object covered) {
                        LiquidGlassNavBarPatch.uncoverStages(covered);
                    }
                };
    }

    /**
     * A full screen window of ours ({@code over}: the garage, the studio) now covers the windows
     * under it: their stages pause until {@link #uncover}. Returns what to pass to it.
     */
    static Object cover(View over) {
        View top = over.getRootView();
        java.util.List<NavbarPreview> under = new java.util.ArrayList<>();
        for (NavbarPreview p : ON_WINDOW) {
            if (p.getRootView() == top) continue;
            p.covers++;
            under.add(p);
        }
        return new Object[]{under, app.southstar21.extension.shared.settings.HeroView.cover(top)};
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
        java.util.List<NavbarPreview> under = new java.util.ArrayList<>();
        for (NavbarPreview p : ON_WINDOW) {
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
        if (covered instanceof Object[]) {
            Object[] both = (Object[]) covered;
            app.southstar21.extension.shared.settings.HeroView.uncover(
                    (java.util.List<app.southstar21.extension.shared.settings.HeroView>) both[1]);
            covered = both[0];
        }
        if (!(covered instanceof java.util.List)) return;
        for (NavbarPreview p : (java.util.List<NavbarPreview>) covered) {
            if (p.covers > 0) p.covers--;
            if (p.covers == 0 && p.unseen && p.canBeSeen()) p.wake();
        }
    }

    private boolean canBeSeen() {
        return covers == 0 && isAttachedToWindow() && getWindowVisibility() == VISIBLE && isShown()
                && getGlobalVisibleRect(seenRect);
    }

    /**
     * Where a live stage would ask for its next frame: whether to, or, out of sight, pauses it
     * (its glass too) until it can be seen again.
     */
    boolean keepGoing() {
        if (canBeSeen()) {
            if (unseen) wake();
            return true;
        }
        if (!unseen) {
            unseen = true;
            unseenSince = System.nanoTime();
            controller.freeze(true);
            watch();
        }
        return false;
    }

    /** Can be seen again: goes on from where it stopped. */
    private void wake() {
        unseen = false;
        unwatch();
        // A demo picks up where it was, not where its clock ran on to meanwhile.
        if (demo != null && studio == null) demo.start += System.nanoTime() - unseenSince;
        if (stillFrames != 0) controller.freeze(false);
        feed.invalidate();
        if (isAttachedToWindow() && (demo != null || garageGlide)) postTicker();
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

    /** A still with something new to show draws again until it has settled. */
    private void restill() {
        if (stillFrames < 0) return;
        stillFrames = STILL_FRAMES;
        controller.freeze(false);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldW, int oldH) {
        super.onSizeChanged(w, h, oldW, oldH);
        // Resized: a still draws again until the glass has settled at the new size.
        if (stillFrames >= 0) {
            restill();
            feed.invalidate();
        }
    }

    private static final long GLIDE_MS = 2600;
    private boolean garageGlide;
    private long glideStart, glideCycle;
    private int glideStep;
    private float glideX = Float.NaN;

    /**
     * Acts out a press and a glide along the bar, over and over, for settings that only show
     * while a tab is pressed or dragged. Pauses while the preview itself is touched.
     */
    void garageGlide(boolean on) {
        if (twin != null) twin.garageGlide(on);
        if (garageGlide == on) return;
        garageGlide = on;
        if (settleNs != 0) stir();
        if (on) {
            // A twin glides on the very same beat as its leader.
            glideStart = leader != null && leader.garageGlide ? leader.glideStart : System.nanoTime();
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
        LiquidGlassLens lens = controller.lens();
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

    int selectedTab() {
        return selectedIndex();
    }

    private Runnable onSelectionChange;

    /** Runs {@code r} whenever another tab gets selected, by a tap or {@link #selectTab}. */
    void onSelectionChange(Runnable r) {
        onSelectionChange = r;
    }

    /** Selects tab {@code index}, as a tap on it would. */
    /** Whether Hide navigation buttons takes tab {@code type} (0 Home to 4 Profile) off the bar. */
    /** In a {@link PhoneFrame}: the phone's status bar shows, so the page doesn't draw its own. */
    boolean framed;

    /** The user's profile picture as their bar shows it, for the profile tab; null: a stand-in. */
    static android.graphics.Bitmap realAvatar;

    private static boolean hiddenTab(int type) {
        try {
            switch (type) {
                case 1:
                    return app.southstar21.extension.instagram.navbuttons.HideNavigationButtonsPatch.hides("CLIPS");
                case 2:
                    return app.southstar21.extension.instagram.navbuttons.HideNavigationButtonsPatch.hides("DIRECT");
                case 3:
                    return app.southstar21.extension.instagram.navbuttons.HideNavigationButtonsPatch.hides("SEARCH");
                default:
                    return false;
            }
        } catch (Throwable t) {
            return false;
        }
    }

    /** How many tabs the stage's bar has. */
    int tabCount() {
        return bar.getChildCount();
    }

    /**
     * The tab a demo meant for all five tabs uses on this bar: the same place along it, so a glide
     * from the second to the fourth tab still crosses the bar when some are hidden.
     */
    int demoTab(int index) {
        int n = bar.getChildCount();
        return n <= 1 ? 0 : Math.round(index * (n - 1) / (float) (TABS - 1));
    }

    void selectTab(int index) {
        if (twin != null) twin.selectTab(index);
        if (index >= 0 && index < bar.getChildCount()) select(bar.getChildAt(index));
    }

    // endregion

    NavbarPreview(Activity activity, Setting demoSetting, NavbarStyle.Source custom) {
        this(activity, demoSetting, custom, null);
    }

    NavbarPreview(Activity activity, Setting demoSetting, NavbarStyle.Source custom, Studio studio) {
        super(activity);
        this.studio = studio;
        density = getResources().getDisplayMetrics().density;
        int mode = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        appDark = mode == Configuration.UI_MODE_NIGHT_YES;
        demo = demoSetting != null ? demoScenes.new Demo(demoSetting) : null;
        dark = themeDark();

        setClipToOutline(true);
        setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), 20 * density);
            }
        });

        feed = fakeFeed.new Feed();
        addView(feed, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        // Header demos sit between the feed and the bar, like Instagram's header.
        if (demo != null && (demo.setting == LiquidGlassNavBarPatch.HEADER_BLUR
                || demo.setting == LiquidGlassNavBarPatch.GLASS_HEADER_BUTTONS)) {
            scene = demoScenes.new HeaderScene(activity, demo.setting == LiquidGlassNavBarPatch.GLASS_HEADER_BUTTONS);
        }

        bar = new LinearLayout(activity) {
            /** Which tab is open is the bar's own affair: a picked garage tile it stands in doesn't pick them all. */
            @Override
            public void dispatchSetSelected(boolean selected) {
            }
        };
        bar.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < TABS; i++) {
            // The tabs the user's bar has: those Hide navigation buttons takes away aren't shown.
            if (hiddenTab(i)) continue;
            FrameLayout tab = new FrameLayout(activity);
            tab.addView(new TabIcon(i), new FrameLayout.LayoutParams(dp(26), dp(26), Gravity.CENTER));
            tab.setOnClickListener(this::select);
            tab.setContentDescription(Tr.t(new String[]{"Home", "Reels", "Messages", "Search", "Profile"}[i]));
            bar.addView(tab, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        }
        bar.getChildAt(0).setSelected(true);
        // Instagram's bar is 48dp; the controller grows it to the chosen height.
        addView(bar, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(48), Gravity.BOTTOM));

        NavbarStyle.Source source = custom != null ? custom : demo != null ? demo::style
                : () -> comparing ? NavbarStyle.defaults() : NavbarStyle.get();
        controller = new LiquidGlassController(bar, null, true, source);
        // The share sheet and the comments cover the bar, like Instagram's.
        if (demo != null && (demo.setting == LiquidGlassNavBarPatch.GLASS_SHARE_MENU
                || demo.setting == LiquidGlassNavBarPatch.GLASS_COMMENTS)) {
            scene = demoScenes.new ShareScene(activity, demo.setting == LiquidGlassNavBarPatch.GLASS_COMMENTS);
        }
        // Above a share sheet, and over a scene's header, moved down out of its way.
        if (demo != null) demo.caption.setTranslationZ(dp(32));
        if (demo != null && studio == null) addView(demo.caption, new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                (scene instanceof HeaderScene ? Gravity.CENTER_VERTICAL : Gravity.TOP) | Gravity.START));
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (router == null) {
            controller.install(true);
            router = new TouchRouter(super::dispatchTouchEvent, controller.lens());
            applyTheme();
        }
        ON_WINDOW.add(this);
        if (unseen) {
            // Put on a window again: see from its first frame whether it can be seen. A demo
            // picks up where it was, as in wake().
            unseen = false;
            if (demo != null && studio == null) demo.start += System.nanoTime() - unseenSince;
            if (stillFrames != 0) controller.freeze(false);
            feed.invalidate();
        }
        if (demo != null || garageGlide) postTicker();
        // A settled still put back on a page (one built again from the same views) only draws
        // once, with what it showed: settling it again would draw the glass of every still on
        // the page for several frames at once, right as the page slides back in.
        if (stillFrames != 0) restill();
    }

    private boolean tickerPosted;

    private void postTicker() {
        if (tickerPosted) return;
        tickerPosted = true;
        android.view.Choreographer.getInstance().postFrameCallback(ticker);
    }

    @Override
    protected void onDetachedFromWindow() {
        android.view.Choreographer.getInstance().removeFrameCallback(ticker);
        tickerPosted = false;
        ON_WINDOW.remove(this);
        unwatch();
        super.onDetachedFromWindow();
    }

    /**
     * Moves the demo on once a frame, before drawing. Not from the feed's drawing: the glass and
     * the blurs draw the feed again to record it, which would run the demo several times a frame.
     */
    private final android.view.Choreographer.FrameCallback ticker = new android.view.Choreographer.FrameCallback() {
        @Override
        public void doFrame(long frameTimeNanos) {
            if (!isAttachedToWindow() || (demo == null && !garageGlide) || unseen) {
                tickerPosted = false;
                return;
            }
            if (demo != null) demo.tick();
            else glideTick();
            // A studio preview only moves on while it settles after a change.
            if (studio != null && !stirring() && --studioFrames <= 0) {
                tickerPosted = false;
                return;
            }
            android.view.Choreographer.getInstance().postFrameCallback(this);
        }
    };

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        lastUserTouch = System.nanoTime();
        if (settleNs != 0) stir();
        // Like on Instagram: taps go to the tabs, a drag along the bar glides the selection.
        boolean handled = router != null ? router.dispatchTouchEvent(event) : super.dispatchTouchEvent(event);
        // A press on the lens is the lens's until the finger lifts: a page scrolling under it (a
        // theme's page) would otherwise take the drag as soon as the finger drifts up or down,
        // and the lens would snap back.
        if (router != null && event.getActionMasked() == MotionEvent.ACTION_DOWN && controller.lens().claimedDown
                && getParent() != null) {
            getParent().requestDisallowInterceptTouchEvent(true);
        }
        return handled;
    }

    private boolean themeDark() {
        if (demo != null && demo.forcedDark != null) return demo.forcedDark;
        if (garageTheme != null) return garageTheme;
        return previewDark != null ? previewDark : appDark;
    }

    void applyTheme() {
        dark = themeDark();
        boolean forced = (demo != null && demo.forcedDark != null) || previewDark != null || garageTheme != null;
        controller.forceDark(forced ? dark : null);
        feed.invalidate();
        for (int i = 0; i < bar.getChildCount(); i++) ((ViewGroup) bar.getChildAt(i)).getChildAt(0).invalidate();
    }

    private void select(View tab) {
        if (demo != null && demo.act == Act.TAP_SWITCH && !tab.isSelected()) {
            // Like Instagram building the page that was tapped: the app stops for a moment, and
            // a new page shows.
            SystemClock.sleep(PAGE_BUILD_MS);
            feed.newPage();
        }
        boolean changed = !tab.isSelected();
        for (int i = 0; i < bar.getChildCount(); i++) {
            View child = bar.getChildAt(i);
            child.setSelected(child == tab);
            ((ViewGroup) child).getChildAt(0).invalidate();
        }
        // Also without a touch, e.g. from a screen reader.
        if (changed && settleNs != 0) stir();
        if (changed && onSelectionChange != null) onSelectionChange.run();
    }

    int selectedIndex() {
        for (int i = 0; i < bar.getChildCount(); i++) if (bar.getChildAt(i).isSelected()) return i;
        return 0;
    }

    int dp(float value) {
        return Dims.dp(density, value);
    }

    // region Tab icons

    /** Simple versions of Instagram's tab icons, filled when their tab is selected. */
    private final class TabIcon extends View implements ExpressiveBar.Icon {
        private final int type;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        /** The profile tab's avatar fill, made once. */
        private Shader avatar;
        private final Path path = new Path();
        private final RectF rect = new RectF();

        /** The Expressive bar's color for it, or 0. */
        private int ink;

        @Override
        public int tab() {
            return type;
        }

        @Override
        public void ink(int color) {
            if (ink == color) return;
            ink = color;
            invalidate();
        }

        TabIcon(int type) {
            super(NavbarPreview.this.getContext());
            this.type = type;
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            boolean selected = ((View) getParent()).isSelected();
            int ink = this.ink != 0 ? this.ink : dark ? Color.WHITE : SystemColors.INK_ON_LIGHT;
            float s = getWidth() / 24f;
            canvas.save();
            canvas.scale(s, s);
            paint.setShader(null);
            paint.setColor(ink);
            paint.setStrokeWidth(2f);
            paint.setStyle(selected ? Paint.Style.FILL_AND_STROKE : Paint.Style.STROKE);
            path.reset();
            if (type < ExpressivePainter.PROFILE) {
                TabGlyphs.draw(canvas, paint, path, rect, type, selected);
            } else if (NavbarPreview.this.picture != null) {
                // Screenshots of these get shared, so nothing of the user's own is in them.
                TabGlyphs.person(canvas, paint, path, selected ? 8f : 10f);
            } else { // Profile: an avatar, ringed when selected
                paint.setStyle(Paint.Style.FILL);
                float r = selected ? 8f : 10f;
                android.graphics.Bitmap real = realAvatar;
                if (real != null && !real.isRecycled()) {
                    // The user's own picture, from their bar.
                    android.graphics.BitmapShader picture = new android.graphics.BitmapShader(real,
                            Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
                    android.graphics.Matrix m = new android.graphics.Matrix();
                    float k = 2f * r / Math.min(real.getWidth(), real.getHeight());
                    m.setScale(k, k);
                    m.postTranslate(12f - real.getWidth() * k / 2f, 12f - real.getHeight() * k / 2f);
                    picture.setLocalMatrix(m);
                    paint.setShader(picture);
                } else {
                    if (avatar == null) {
                        avatar = new LinearGradient(4f, 4f, 20f, 20f, 0xFFFFB86C, 0xFFFF5E8A, Shader.TileMode.CLAMP);
                    }
                    paint.setShader(avatar);
                }
                canvas.drawCircle(12f, 12f, r, paint);
                if (selected) {
                    paint.setShader(null);
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(1.6f);
                    canvas.drawCircle(12f, 12f, 11f, paint);
                }
            }
            canvas.restore();
        }
    }

    // endregion

}
