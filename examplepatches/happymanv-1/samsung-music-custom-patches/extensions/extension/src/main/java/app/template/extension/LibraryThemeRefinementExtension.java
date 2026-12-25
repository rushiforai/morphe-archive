package app.template.extension;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewTreeObserver;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Restrained Library styling for Samsung Music 16.2.46.0.
 *
 * This extension intentionally depends only on Android framework view classes.
 * Samsung's RecyclerView implementation is discovered as a ViewGroup by class
 * name; no androidx.recyclerview class is referenced or loaded by this extension.
 *
 * The native adapters, list/grid managers, selection, click listeners, menu
 * actions, and accessibility remain owned by Samsung Music.
 */
@SuppressWarnings({"unused", "WeakerAccess"})
public final class LibraryThemeRefinementExtension {
    private static final String TAG = "LibraryTheme";

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static WeakReference<Object> activeMiniPlayerAlbumController =
        new WeakReference<>(null);
    private static long miniPlayerArtworkGeneration;

    private static final int TOOLBAR_ID = 0x7f0b0648;
    // Exact IDs resolved from resources.arsc for Samsung Music 16.2.46.0.
    private static final int MENU_LAUNCH_SEARCH_ID = 0x7f0b039b;
    private static final int MENU_LAUNCH_SETTING_ID = 0x7f0b039c;
    private static final int VIEW_PAGER_ID = 0x7f0b067a;
    private static final int TAB_LAYOUT_ID = 0x7f0b05dc;
    private static final int TAB_TEXT_ID = 0x7f0b05dd;
    private static final int ITEM_VIEW_ID = 0x7f0b0310;
    private static final int THUMBNAIL_ID = 0x7f0b060f;

    private static final int LIST_ARTWORK_RADIUS_DP = 8;
    private static final int GRID_ARTWORK_RADIUS_DP = 12;

    private static final String SETTINGS_CATEGORY_KEY = "happy_man_category";
    private static final String THEME_SETTINGS_ENTRY_KEY = "happy_man_library_theme";
    private static final String SETTINGS_PREFS = "happyman_patches";
    private static final String PREF_LIBRARY_THEME = "library_theme_preset";

    private static final String THEME_DYNAMIC_MATTE = "dynamic_matte";
    private static final String THEME_CHARCOAL = "charcoal_matte";
    private static final String THEME_MIDNIGHT = "midnight";
    private static final String THEME_WARM_DARK = "warm_dark";
    private static final String THEME_DEEP_FOREST = "deep_forest";
    private static final String THEME_AMOLED = "amoled_black";

    private static final String[] THEME_KEYS = {
        THEME_DYNAMIC_MATTE, THEME_CHARCOAL, THEME_MIDNIGHT,
        THEME_WARM_DARK, THEME_DEEP_FOREST, THEME_AMOLED
    };
    private static final String[] THEME_LABELS = {
        "Dynamic Matte", "Charcoal Matte", "Midnight",
        "Warm Dark", "Deep Forest", "AMOLED Black"
    };

    private static final int DEFAULT_ARTWORK_ACCENT = Color.rgb(111, 128, 151);
    private static final int MATTE_THUMBNAIL_COLOR = Color.rgb(31, 39, 51);
    private static final int MATTE_DIVIDER_COLOR = Color.rgb(34, 42, 53);

    private static final WeakHashMap<ViewGroup, LibraryState> STATES = new WeakHashMap<>();
    private static final WeakHashMap<ViewGroup, RootAttachListener> ROOT_LISTENERS =
        new WeakHashMap<>();

    private LibraryThemeRefinementExtension() {
    }

    private static final class ToolbarActionSurface {
        final View view;
        final Drawable originalBackground;
        final Drawable originalForeground;
        final Drawable appliedBackground;

        ToolbarActionSurface(
            View view,
            Drawable originalBackground,
            Drawable originalForeground,
            Drawable appliedBackground
        ) {
            this.view = view;
            this.originalBackground = originalBackground;
            this.originalForeground = originalForeground;
            this.appliedBackground = appliedBackground;
        }
    }

    private static final class LibraryState {
        final WeakReference<ViewGroup> root;
        final Map<ViewGroup, RecyclerState> lists = new HashMap<>();
        final WeakHashMap<TextView, Typeface> originalTabTypefaces = new WeakHashMap<>();
        final WeakHashMap<TextView, Float> originalTabTextSizes = new WeakHashMap<>();
        final WeakHashMap<TextView, Boolean> lastTabSelectedStates = new WeakHashMap<>();
        final WeakHashMap<View, Drawable> originalPageBackgrounds = new WeakHashMap<>();
        final WeakHashMap<View, Drawable> originalActionButtonBackgrounds = new WeakHashMap<>();
        final WeakHashMap<View, Drawable> appliedActionButtonBackgrounds = new WeakHashMap<>();
        String selectedLibraryTheme = THEME_DYNAMIC_MATTE;
        int activeArtworkAccentColor = DEFAULT_ARTWORK_ACCENT;

        ViewGroup toolbarSurfaceParent;
        Drawable originalToolbarSurfaceBackground;
        Drawable appliedToolbarSurfaceBackground;
        float originalToolbarSurfaceElevation;
        int originalToolbarPaddingStart;
        int originalToolbarPaddingTop;
        int originalToolbarPaddingEnd;
        int originalToolbarPaddingBottom;
        boolean toolbarSurfacePaddingCaptured;
        boolean toolbarSurfaceCaptured;
        int[] toolbarPillInsets;
        int[] targetToolbarPillInsets;
        ValueAnimator toolbarPillAnimator;
        String lastToolbarGeometrySignature;
        ToolbarActionSurface searchActionSurface;
        ToolbarActionSurface settingsActionSurface;

        View playlistCreateAction;
        float playlistCreateOriginalAlpha = 1.0f;
        float playlistCreateOriginalTranslationX;
        boolean playlistCreateOriginalClickable;
        boolean playlistCreateActionCaptured;
        boolean playlistActionWasVisible;
        boolean playlistActionAnimatingOut;
        int playlistActionExitVisibility = -1;

        ViewGroup toolbar;
        ViewGroup pager;
        ViewGroup tabLayout;
        Object pageChangeListener;
        Method removePageChangeListener;
        Runnable pendingRefresh;
        View.OnLayoutChangeListener rootLayoutListener;
        ViewTreeObserver.OnGlobalLayoutListener globalLayoutListener;
        View.OnLayoutChangeListener toolbarLayoutListener;
        View.OnLayoutChangeListener pagerLayoutListener;
        View.OnLayoutChangeListener tabLayoutListener;

        Drawable originalRootBackground;
        AuroraMeshDrawable auroraBackground;
        Drawable lastAuroraArtwork;
        boolean rootBackgroundCaptured;

        Drawable originalTabLayoutBackground;
        Drawable appliedTabLayoutBackground;
        boolean tabLayoutBackgroundCaptured;

        ViewGroup tabContent;
        int originalTabContentPaddingStart;
        int originalTabContentPaddingTop;
        int originalTabContentPaddingEnd;
        int originalTabContentPaddingBottom;
        boolean tabContentPaddingCaptured;

        boolean active = true;

        LibraryState(ViewGroup root) {
            this.root = new WeakReference<>(root);
            this.selectedLibraryTheme = readSelectedTheme(root.getContext());
        }
    }

    private static final class RootAttachListener implements View.OnAttachStateChangeListener {
        private final WeakReference<ViewGroup> rootRef;

        RootAttachListener(ViewGroup root) {
            rootRef = new WeakReference<>(root);
        }

        @Override
        public void onViewAttachedToWindow(View view) {
            ViewGroup root = rootRef.get();
            if (root != null) attach(root);
        }

        @Override
        public void onViewDetachedFromWindow(View view) {
            ViewGroup root = rootRef.get();
            if (root != null) detach(root);
        }
    }

    private static final class ArtworkState {
        final WeakReference<ImageView> image;
        final ViewOutlineProvider originalOutlineProvider;
        final boolean originalClipToOutline;
        final Drawable originalBackground;
        Drawable appliedBackground;

        ArtworkState(ImageView image) {
            this.image = new WeakReference<>(image);
            originalOutlineProvider = image.getOutlineProvider();
            originalClipToOutline = image.getClipToOutline();
            originalBackground = image.getBackground();
        }
    }

    /**
     * Tracks only the original artwork clipping. No row LayoutParams, bounds,
     * backgrounds, click listeners, or touch targets are changed.
     */
    private static final class ItemState implements View.OnAttachStateChangeListener {
        final WeakReference<View> item;
        final WeakReference<ViewGroup> list;
        ArtworkState artwork;

        ItemState(ViewGroup list, View item) {
            this.list = new WeakReference<>(list);
            this.item = new WeakReference<>(item);
            item.addOnAttachStateChangeListener(this);
        }

        @Override
        public void onViewAttachedToWindow(View view) {
            applyItemStyle(this);
        }

        @Override
        public void onViewDetachedFromWindow(View view) {
            restoreItemStyle(this);
        }
    }

    private static final class RecyclerState {
        final LibraryState owner;
        final WeakReference<ViewGroup> list;
        final WeakHashMap<View, ItemState> items = new WeakHashMap<>();
        final WeakHashMap<View, Drawable> originalDividerBackgrounds = new WeakHashMap<>();
        final WeakHashMap<View, Drawable> appliedDividerBackgrounds = new WeakHashMap<>();
        final ViewTreeObserver observer;
        final ViewTreeObserver.OnGlobalLayoutListener layoutListener;
        final Drawable originalBackground;
        final boolean backgroundCaptured;
        Drawable appliedBackground;

        RecyclerState(LibraryState owner, ViewGroup list) {
            this.owner = owner;
            this.list = new WeakReference<>(list);
            originalBackground = list.getBackground();
            backgroundCaptured = true;
            observer = list.getViewTreeObserver();
            layoutListener = () -> scanListChildren(this);
            appliedBackground = createOpaqueMatteSurface(
                list, originalBackground, resolveListSurfaceColor(owner)
            );
            list.setBackground(appliedBackground);
            Log.i(TAG, "Opaque matte Library card attached theme="
                + owner.selectedLibraryTheme
                + " color=#" + Integer.toHexString(resolveListSurfaceColor(owner))
                + " originalBackground="
                + (originalBackground == null ? "null" : originalBackground.getClass().getName()));
            if (observer.isAlive()) observer.addOnGlobalLayoutListener(layoutListener);
        }
    }

    /** Entry point injected into Main/E.x0(View, Bundle, boolean). */
    public static void attach(View rootView) {
        if (rootView == null || !(rootView instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) rootView;

        if (Looper.myLooper() != Looper.getMainLooper()) {
            MAIN.post(() -> attach(root));
            return;
        }

        ensureRootAttachListener(root);
        if (!root.isAttachedToWindow()) return;

        LibraryState existing = STATES.get(root);
        if (existing != null && existing.active) {
            scheduleRefresh(existing, 100L);
            return;
        }

        LibraryState state = new LibraryState(root);
        STATES.put(root, state);

        state.rootLayoutListener = (view, left, top, right, bottom,
            oldLeft, oldTop, oldRight, oldBottom) -> scheduleRefresh(state, 120L);
        root.addOnLayoutChangeListener(state.rootLayoutListener);
        state.globalLayoutListener = () -> scheduleRefresh(state, 120L);
        root.getViewTreeObserver().addOnGlobalLayoutListener(state.globalLayoutListener);

        scheduleRefresh(state, 80L);
        // Let ViewPager create its first pages before scanning native lists.
        MAIN.postDelayed(() -> scheduleRefresh(state, 280L), 320L);
        MAIN.postDelayed(() -> scheduleRefresh(state, 420L), 720L);
        Log.i(TAG, "My Music library styling attached");
    }

    private static void ensureRootAttachListener(ViewGroup root) {
        if (ROOT_LISTENERS.containsKey(root)) return;
        RootAttachListener listener = new RootAttachListener(root);
        ROOT_LISTENERS.put(root, listener);
        root.addOnAttachStateChangeListener(listener);
    }

    private static void scheduleRefresh(LibraryState state, long delayMs) {
        if (state == null || !state.active) return;
        if (state.pendingRefresh != null) MAIN.removeCallbacks(state.pendingRefresh);

        state.pendingRefresh = () -> {
            state.pendingRefresh = null;
            refreshAttachedContent(state);
        };
        MAIN.postDelayed(state.pendingRefresh, delayMs);
    }

    private static void refreshAttachedContent(LibraryState state) {
        if (state == null || !state.active) return;
        ViewGroup root = state.root.get();
        if (root == null || !root.isAttachedToWindow()) return;

        ensureAuroraBackground(state, root);
        updateAuroraArtwork(state, root);

        View toolbarView = root.findViewById(TOOLBAR_ID);
        if (toolbarView instanceof ViewGroup) bindToolbar(state, (ViewGroup) toolbarView);

        View pagerView = root.findViewById(VIEW_PAGER_ID);
        View tabView = root.findViewById(TAB_LAYOUT_ID);

        if (pagerView instanceof ViewGroup) {
            bindPager(state, (ViewGroup) pagerView);
            stylePageSurfaces(state, (ViewGroup) pagerView);
        }
        if (tabView instanceof ViewGroup) bindTabLayout(state, (ViewGroup) tabView);

        ViewGroup searchRoot = pagerView instanceof ViewGroup
            ? (ViewGroup) pagerView
            : root;
        HashSet<ViewGroup> foundLists = new HashSet<>();
        findLibraryLists(searchRoot, state, foundLists);
        styleLibraryActionButtons(state, searchRoot);

        ArrayList<ViewGroup> stale = new ArrayList<>();
        for (ViewGroup list : state.lists.keySet()) {
            if (list == null || !foundLists.contains(list)) stale.add(list);
        }
        for (ViewGroup list : stale) {
            RecyclerState old = state.lists.remove(list);
            releaseList(old);
        }

        styleTabTypography(state);
    }

    private static void ensureAuroraBackground(LibraryState state, ViewGroup root) {
        if (state.auroraBackground == null) {
            state.originalRootBackground = root.getBackground();
            state.rootBackgroundCaptured = true;
            state.auroraBackground = new AuroraMeshDrawable();
            root.setBackground(state.auroraBackground);
            boolean motionEnabled = root.getContext().getSharedPreferences(
                "happyman_patches", android.content.Context.MODE_PRIVATE
            ).getBoolean("aurora_motion_enabled", false);
            AuroraMeshDrawable.setGlobalMotionEnabled(motionEnabled);
            state.auroraBackground.setMotionEnabled(motionEnabled);
            Log.i(TAG, "Static artwork-derived Aurora background attached to My Music");
        }
    }

    /**
     * Track the Mini Player's album switcher as an artwork source even when the
     * optional Mini Player glass appearance is disabled. This keeps Dynamic
     * Library Theme self-contained and does not alter the Mini Player views.
     */
    public static void onMiniPlayerCreated(Object controller) {
        if (controller == null) return;
        MAIN.postDelayed(() -> {
            try {
                Object albumController = readObfuscatedField(controller, "m");
                if (albumController != null) onMiniPlayerAlbumUpdated(albumController);
            } catch (Throwable error) {
                Log.w(TAG, "Could not resolve current Mini Player album source", error);
            }
        }, 180L);
    }

    /** Called after Samsung starts loading a different Mini Player album. */
    public static void onMiniPlayerAlbumUpdated(Object albumController) {
        if (albumController == null) return;
        activeMiniPlayerAlbumController = new WeakReference<>(albumController);
        long generation = ++miniPlayerArtworkGeneration;
        MAIN.postDelayed(() -> sampleMiniPlayerArtwork(albumController, generation), 420L);
        MAIN.postDelayed(() -> sampleMiniPlayerArtwork(albumController, generation), 860L);
    }

    private static void sampleMiniPlayerArtwork(Object albumController, long generation) {
        if (generation != miniPlayerArtworkGeneration
            || activeMiniPlayerAlbumController.get() != albumController) return;
        try {
            Object albumSwitcher = readObfuscatedField(albumController, "a");
            Object currentView = invokePreferenceMethod(
                albumSwitcher, "getCurrentView", new Class<?>[0]
            );
            if (currentView instanceof ImageView) {
                Drawable artwork = ((ImageView) currentView).getDrawable();
                if (artwork != null) updateActiveArtwork(artwork);
            }
        } catch (Throwable error) {
            Log.w(TAG, "Could not sample Mini Player artwork for Dynamic Library Theme", error);
        }
    }

    /**
     * Called when the Full Player / Mini Player confirms a new active artwork.
     * Only attached Library Aurora instances are updated; unrelated player
     * surfaces keep their own per-scene artwork source.
     */
    public static void updateActiveArtwork(Drawable artwork) {
        if (artwork == null) return;
        Runnable update = () -> {
            for (LibraryState state : new ArrayList<>(STATES.values())) {
                if (state == null || !state.active || state.auroraBackground == null) continue;
                ViewGroup root = state.root.get();
                if (root == null || !root.isAttachedToWindow()
                    || state.lastAuroraArtwork == artwork) continue;
                state.lastAuroraArtwork = artwork;
                state.activeArtworkAccentColor = extractDominantArtworkColor(root, artwork);
                state.auroraBackground.setArtwork(artwork);
                applyLibraryTheme(state);
            }
        };
        if (Looper.myLooper() == Looper.getMainLooper()) {
            update.run();
        } else {
            MAIN.post(update);
        }
    }

    private static void updateAuroraArtwork(LibraryState state, ViewGroup root) {
        if (state.auroraBackground == null) return;

        // Prefer Samsung's active Full Player / Mini Player artwork source.
        // Never guess from the largest arbitrary ImageView in the Library tree:
        // page thumbnails and banners can otherwise repaint Aurora with unrelated art.
        Drawable artwork = InlineLyricsExtension.getCurrentArtworkDrawable();
        if (artwork == null || artwork == state.lastAuroraArtwork) return;

        state.lastAuroraArtwork = artwork;
        state.activeArtworkAccentColor = extractDominantArtworkColor(root, artwork);
        state.auroraBackground.setArtwork(artwork);
        applyLibraryTheme(state);
    }

    private static ImageView findLargestArtwork(View view, long[] largestArea) {
        ImageView best = null;
        if (view instanceof ImageView) {
            ImageView image = (ImageView) view;
            long area = (long) image.getWidth() * (long) image.getHeight();
            if (image.getVisibility() == View.VISIBLE
                && image.getDrawable() != null
                && image.getWidth() >= dp(image, 32)
                && image.getHeight() >= dp(image, 32)
                && area > largestArea[0]) {
                largestArea[0] = area;
                best = image;
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                ImageView candidate = findLargestArtwork(group.getChildAt(i), largestArea);
                if (candidate != null) best = candidate;
            }
        }
        return best;
    }

    private static void bindToolbar(LibraryState state, ViewGroup toolbar) {
        if (state.toolbar == toolbar) {
            styleToolbarButtons(state, toolbar);
            return;
        }
        if (state.toolbar != null && state.toolbarLayoutListener != null) {
            state.toolbar.removeOnLayoutChangeListener(state.toolbarLayoutListener);
        }
        restorePlaylistAction(state);
        restoreToolbarSurface(state);
        state.toolbar = toolbar;
        state.toolbarLayoutListener = (view, left, top, right, bottom,
            oldLeft, oldTop, oldRight, oldBottom) -> styleToolbarButtons(state, toolbar);
        toolbar.addOnLayoutChangeListener(state.toolbarLayoutListener);
        styleToolbarButtons(state, toolbar);
    }

    /**
     * Search and Settings share one compact horizontal capsule drawn in the
     * full-width Toolbar. Native action views, icon drawables, click listeners,
     * accessibility and touch targets are preserved. Oversized idle oval
     * backgrounds are replaced by transparent press-only ripple feedback.
     */
    private static void styleToolbarButtons(LibraryState state, ViewGroup toolbar) {
        if (toolbar == null) return;
        View search = findToolbarAction(toolbar, toolbar, true);
        View settings = findToolbarAction(toolbar, toolbar, false);
        if (search == null || settings == null || search == settings) {
            if (!"unresolved".equals(state.lastToolbarGeometrySignature)) {
                state.lastToolbarGeometrySignature = "unresolved";
                Log.w(TAG, "Toolbar actions unresolved; toolbar="
                    + toolbar.getClass().getName()
                    + ", search=" + (search == null ? "null" : search.getClass().getName())
                    + ", settings=" + (settings == null ? "null" : settings.getClass().getName()));
            }
            return;
        }

        ViewGroup libraryRoot = state.root.get();
        if (libraryRoot == null) libraryRoot = toolbar;

        View playlistAction = findPlaylistCreateAction(libraryRoot, libraryRoot);
        if (playlistAction == search || playlistAction == settings) playlistAction = null;
        updatePlaylistActionVisibility(state, playlistAction, toolbar, search);

        View searchGlyph = findToolbarGlyph(search);
        View settingsGlyph = findToolbarGlyph(settings);
        if (searchGlyph == null) searchGlyph = search;
        if (settingsGlyph == null) settingsGlyph = settings;

        boolean includePlaylistAction = isVisibleInToolbarBand(
            playlistAction, toolbar, search
        );
        View playlistGlyph = includePlaylistAction
            ? findToolbarGlyph(playlistAction)
            : null;
        if (includePlaylistAction && playlistGlyph == null) playlistGlyph = playlistAction;

        // Draw in the full measured Toolbar, never in the compact child ActionMenuView.
        ViewGroup surface = toolbar;
        if (state.toolbarSurfaceParent != surface) {
            restoreToolbarSurface(state);
            state.toolbarSurfaceParent = surface;
            state.originalToolbarSurfaceBackground = surface.getBackground();
            state.originalToolbarSurfaceElevation = surface.getElevation();
            state.originalToolbarPaddingStart = surface.getPaddingStart();
            state.originalToolbarPaddingTop = surface.getPaddingTop();
            state.originalToolbarPaddingEnd = surface.getPaddingEnd();
            state.originalToolbarPaddingBottom = surface.getPaddingBottom();
            state.toolbarSurfacePaddingCaptured = true;
            state.toolbarSurfaceCaptured = true;
        }

        // Capture OEM backgrounds before replacing them.
        styleToolbarActionSurface(state, search, true);
        styleToolbarActionSurface(state, settings, false);

        if (surface.getWidth() <= 0 || surface.getHeight() <= 0
            || searchGlyph.getWidth() <= 0 || settingsGlyph.getWidth() <= 0
            || searchGlyph.getHeight() <= 0 || settingsGlyph.getHeight() <= 0) {
            Log.w(TAG, "Toolbar action icons are not measured yet; toolbar="
                + surface.getWidth() + "x" + surface.getHeight()
                + ", searchGlyph=" + searchGlyph.getWidth() + "x" + searchGlyph.getHeight()
                + ", settingsGlyph=" + settingsGlyph.getWidth() + "x" + settingsGlyph.getHeight());
            return;
        }

        ArrayList<View> glyphs = new ArrayList<>();
        glyphs.add(searchGlyph);
        glyphs.add(settingsGlyph);
        if (includePlaylistAction && playlistGlyph != null
            && playlistGlyph.getWidth() > 0 && playlistGlyph.getHeight() > 0) {
            glyphs.add(playlistGlyph);
        }

        int[] targetInsets = calculateToolbarPillInsets(surface, glyphs);
        int pillTop = targetInsets[1];
        int pillBottom = surface.getHeight() - targetInsets[3];
        String geometry = search.getClass().getSimpleName() + "#" + search.getId() + "/"
            + settings.getClass().getSimpleName() + "#" + settings.getId()
            + " icons=" + glyphs.size()
            + " pill=" + (surface.getWidth() - targetInsets[0] - targetInsets[2])
            + "x" + (pillBottom - pillTop)
            + " insets=" + java.util.Arrays.toString(targetInsets);
        if (!geometry.equals(state.lastToolbarGeometrySignature)) {
            state.lastToolbarGeometrySignature = geometry;
            Log.i(TAG, "Toolbar capsule geometry: " + geometry
                + ", toolbar=" + surface.getWidth() + "x" + surface.getHeight());
        }
        animateToolbarPill(state, surface, targetInsets, pillTop, pillBottom, 0);
        surface.setElevation(state.originalToolbarSurfaceElevation);
    }

    /**
     * Produces a genuinely horizontal pill with a predictable 76–118dp width
     * and 42dp height. Only its centre follows the real toolbar icon centres.
     */
    private static int[] calculateToolbarPillInsets(
        ViewGroup surface, ArrayList<View> glyphs
    ) {
        int[] surfaceLocation = new int[2];
        surface.getLocationInWindow(surfaceLocation);
        float minCenterX = Float.MAX_VALUE;
        float maxCenterX = -Float.MAX_VALUE;
        float centerYTotal = 0.0f;
        int validCount = 0;

        for (View glyph : glyphs) {
            if (glyph == null || glyph.getWidth() <= 0 || glyph.getHeight() <= 0) continue;
            int[] bounds = new int[4];
            getToolbarGlyphBounds(glyph, bounds);
            float centerX = bounds[0] - surfaceLocation[0] + bounds[2] * 0.5f;
            float centerY = bounds[1] - surfaceLocation[1] + bounds[3] * 0.5f;
            minCenterX = Math.min(minCenterX, centerX);
            maxCenterX = Math.max(maxCenterX, centerX);
            centerYTotal += centerY;
            validCount++;
        }

        int pillHeight = Math.min(dp(surface, 42), surface.getHeight() - dp(surface, 4));
        pillHeight = Math.max(dp(surface, 34), pillHeight);
        if (validCount == 0) {
            int pillWidth = Math.min(dp(surface, 76), surface.getWidth() - dp(surface, 8));
            int left = Math.max(0, surface.getWidth() - pillWidth - dp(surface, 8));
            int top = Math.max(0, (surface.getHeight() - pillHeight) / 2);
            return new int[] {left, top,
                Math.max(0, surface.getWidth() - left - pillWidth),
                Math.max(0, surface.getHeight() - top - pillHeight)};
        }

        int minWidth = dp(surface, 76);
        int maxWidth = Math.min(dp(surface, 118), surface.getWidth() - dp(surface, 8));
        int widthFromIconSpan = Math.round(maxCenterX - minCenterX) + dp(surface, 42);
        int pillWidth = Math.max(minWidth, Math.min(maxWidth, widthFromIconSpan));

        float centerX = (minCenterX + maxCenterX) * 0.5f;
        float centerY = centerYTotal / validCount;
        int left = Math.round(centerX - pillWidth * 0.5f);
        int top = Math.round(centerY - pillHeight * 0.5f);

        left = Math.max(dp(surface, 4), Math.min(
            surface.getWidth() - pillWidth - dp(surface, 4), left
        ));
        top = Math.max(dp(surface, 2), Math.min(
            surface.getHeight() - pillHeight - dp(surface, 2), top
        ));

        return new int[] {left, top,
            Math.max(0, surface.getWidth() - left - pillWidth),
            Math.max(0, surface.getHeight() - top - pillHeight)};
    }

    private static void styleToolbarActionSurface(
        LibraryState state, View action, boolean search
    ) {
        ToolbarActionSurface existing = search
            ? state.searchActionSurface
            : state.settingsActionSurface;
        if (existing != null && existing.view == action) {
            if (action.getBackground() != existing.appliedBackground) {
                action.setBackground(existing.appliedBackground);
            }
            return;
        }
        restoreToolbarActionSurface(existing);

        Drawable originalBackground = action.getBackground();
        Drawable originalForeground = action.getForeground();
        GradientDrawable mask = new GradientDrawable();
        mask.setShape(GradientDrawable.OVAL);
        mask.setColor(Color.WHITE);
        RippleDrawable ripple = new RippleDrawable(
            ColorStateList.valueOf(Color.argb(54, 255, 255, 255)),
            new ColorDrawable(Color.TRANSPARENT),
            mask
        );
        action.setBackground(ripple);
        ToolbarActionSurface next = new ToolbarActionSurface(
            action, originalBackground, originalForeground, ripple
        );
        if (search) state.searchActionSurface = next;
        else state.settingsActionSurface = next;
    }

    private static void restoreToolbarActionSurface(ToolbarActionSurface saved) {
        if (saved == null || saved.view == null) return;
        if (saved.view.getBackground() == saved.appliedBackground) {
            saved.view.setBackground(saved.originalBackground);
        }
        // The native foreground is not changed, so it remains in place.
    }

    private static void restoreToolbarActionSurfaces(LibraryState state) {
        restoreToolbarActionSurface(state.searchActionSurface);
        restoreToolbarActionSurface(state.settingsActionSurface);
        state.searchActionSurface = null;
        state.settingsActionSurface = null;
    }

    private static void updatePlaylistActionVisibility(
        LibraryState state, View action, ViewGroup toolbar, View search
    ) {
        if (action != null && state.playlistCreateAction != action) {
            restorePlaylistAction(state);
            state.playlistCreateAction = action;
            state.playlistCreateOriginalAlpha = action.getAlpha();
            state.playlistCreateOriginalTranslationX = action.getTranslationX();
            state.playlistCreateOriginalClickable = action.isClickable();
            state.playlistCreateActionCaptured = true;
            state.playlistActionWasVisible = false;
        }

        boolean visible = !state.playlistActionAnimatingOut
            && isVisibleInToolbarBand(action, toolbar, search);
        if (visible && !state.playlistActionWasVisible && action != null) {
            animatePlaylistActionIn(state, action);
        } else if (!visible && state.playlistActionWasVisible) {
            animatePlaylistActionOut(state);
        }
        state.playlistActionWasVisible = visible;
    }

    private static boolean isVisibleInToolbarBand(View action, ViewGroup toolbar, View reference) {
        if (action == null || action.getVisibility() != View.VISIBLE
            || action.getWidth() <= 0 || action.getHeight() <= 0) return false;
        Rect visible = new Rect();
        if (!action.getGlobalVisibleRect(visible) || visible.isEmpty()) return false;

        int[] actionLocation = new int[2];
        int[] referenceLocation = new int[2];
        action.getLocationInWindow(actionLocation);
        reference.getLocationInWindow(referenceLocation);
        int actionCenter = actionLocation[1] + action.getHeight() / 2;
        int referenceCenter = referenceLocation[1] + reference.getHeight() / 2;
        return Math.abs(actionCenter - referenceCenter) <= dp(toolbar, 52);
    }

    private static void animatePlaylistActionIn(LibraryState state, View action) {
        if (!state.playlistCreateActionCaptured || action.getParent() == null) return;
        state.playlistActionAnimatingOut = false;
        action.animate().cancel();
        action.setClickable(state.playlistCreateOriginalClickable);
        action.setAlpha(0.0f);
        action.setTranslationX(
            state.playlistCreateOriginalTranslationX - dp(action, 8)
        );
        action.animate()
            .alpha(state.playlistCreateOriginalAlpha)
            .translationX(state.playlistCreateOriginalTranslationX)
            .setDuration(180L)
            .setInterpolator(new DecelerateInterpolator())
            .start();
    }

    private static void animatePlaylistActionOut(LibraryState state) {
        View action = state.playlistCreateAction;
        if (action == null || !state.playlistCreateActionCaptured
            || action.getParent() == null) return;

        final int nativeVisibility = action.getVisibility();
        final boolean nativeClickable = action.isClickable();
        state.playlistActionExitVisibility = nativeVisibility;
        state.playlistActionAnimatingOut = true;
        action.animate().cancel();
        if (nativeVisibility != View.VISIBLE) action.setVisibility(View.VISIBLE);
        action.setClickable(false);
        action.setAlpha(state.playlistCreateOriginalAlpha);
        action.setTranslationX(state.playlistCreateOriginalTranslationX);
        action.animate()
            .alpha(0.0f)
            .translationX(state.playlistCreateOriginalTranslationX - dp(action, 8))
            .setDuration(160L)
            .setInterpolator(new DecelerateInterpolator())
            .withEndAction(() -> {
                action.animate().cancel();
                action.setAlpha(state.playlistCreateOriginalAlpha);
                action.setTranslationX(state.playlistCreateOriginalTranslationX);
                action.setClickable(nativeClickable);
                if (action.getVisibility() == View.VISIBLE
                    && nativeVisibility != View.VISIBLE) {
                    action.setVisibility(nativeVisibility);
                }
                state.playlistActionAnimatingOut = false;
                state.playlistActionExitVisibility = -1;
            })
            .start();
    }

    private static void restorePlaylistAction(LibraryState state) {
        View action = state.playlistCreateAction;
        if (action != null && state.playlistCreateActionCaptured) {
            action.animate().cancel();
            action.setAlpha(state.playlistCreateOriginalAlpha);
            action.setTranslationX(state.playlistCreateOriginalTranslationX);
            action.setClickable(state.playlistCreateOriginalClickable);
            if (state.playlistActionAnimatingOut
                && state.playlistActionExitVisibility >= 0) {
                action.setVisibility(state.playlistActionExitVisibility);
            }
        }
        state.playlistCreateAction = null;
        state.playlistCreateOriginalAlpha = 1.0f;
        state.playlistCreateOriginalTranslationX = 0.0f;
        state.playlistCreateOriginalClickable = false;
        state.playlistCreateActionCaptured = false;
        state.playlistActionWasVisible = false;
        state.playlistActionAnimatingOut = false;
        state.playlistActionExitVisibility = -1;
    }

    private static View findPlaylistCreateAction(View view, ViewGroup root) {
        if (view == null) return null;
        if (view != root && isPlaylistCreateAction(view)) {
            View clickable = resolveClickableAction(view, root);
            if (clickable != null && clickable != root) return clickable;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = findPlaylistCreateAction(group.getChildAt(i), root);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static boolean isPlaylistCreateAction(View view) {
        String resourceName = "";
        if (view.getId() != View.NO_ID) {
            try {
                resourceName = view.getResources().getResourceEntryName(view.getId())
                    .toLowerCase(java.util.Locale.ROOT);
            } catch (RuntimeException ignored) {
                // Dynamically generated IDs have no resource entry name.
            }
        }
        CharSequence description = view.getContentDescription();
        CharSequence tooltip = view.getTooltipText();
        String label = ((description == null ? "" : description.toString()) + " "
            + (tooltip == null ? "" : tooltip.toString()))
            .toLowerCase(java.util.Locale.ROOT);
        String identity = resourceName + " " + label;
        boolean playlist = identity.contains("playlist");
        boolean create = identity.contains("create")
            || identity.contains("add")
            || identity.contains("new");
        return playlist && create;
    }

    private static void animateToolbarPill(
        LibraryState state,
        ViewGroup surface,
        int[] targetInsets,
        int glyphTop,
        int glyphBottom,
        int verticalInset
    ) {
        if (state.toolbarPillInsets == null) {
            state.toolbarPillInsets = targetInsets.clone();
            state.targetToolbarPillInsets = targetInsets.clone();
            applyToolbarPillBackground(state, surface, targetInsets, glyphTop, glyphBottom, verticalInset);
            return;
        }
        if (state.targetToolbarPillInsets != null
            && java.util.Arrays.equals(state.targetToolbarPillInsets, targetInsets)) {
            return;
        }

        if (state.toolbarPillAnimator != null) state.toolbarPillAnimator.cancel();
        int[] start = state.toolbarPillInsets.clone();
        int[] end = targetInsets.clone();
        state.targetToolbarPillInsets = end.clone();

        ValueAnimator animator = ValueAnimator.ofFloat(0.0f, 1.0f);
        state.toolbarPillAnimator = animator;
        animator.setDuration(190L);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(valueAnimator -> {
            float fraction = ((Float) valueAnimator.getAnimatedValue()).floatValue();
            int[] current = new int[4];
            for (int i = 0; i < 4; i++) {
                current[i] = Math.round(start[i] + (end[i] - start[i]) * fraction);
            }
            state.toolbarPillInsets = current;
            applyToolbarPillBackground(
                state, surface, current, glyphTop, glyphBottom, verticalInset
            );
        });
        animator.start();
    }

    private static void applyToolbarPillBackground(
        LibraryState state,
        ViewGroup surface,
        int[] insets,
        int glyphTop,
        int glyphBottom,
        int verticalInset
    ) {
        GradientDrawable capsule = new GradientDrawable();
        capsule.setShape(GradientDrawable.RECTANGLE);
        capsule.setColor(Color.argb(32, 255, 255, 255));
        float pillHeight = Math.max(dp(surface, 28),
            glyphBottom - glyphTop + verticalInset * 2.0f);
        capsule.setCornerRadius(pillHeight * 0.5f);
        capsule.setStroke(dp(surface, 1), Color.argb(46, 255, 255, 255));

        Drawable pill = new InsetDrawable(
            capsule, insets[0], insets[1], insets[2], insets[3]
        );
        // Keep the Toolbar's original base (normally transparent) and draw
        // the one horizontal capsule over it. Individual Search/overflow idle
        // ovals have already been replaced with transparent press-only ripples.
        Drawable base = state.originalToolbarSurfaceBackground;
        if (base != null) {
            state.appliedToolbarSurfaceBackground =
                new LayerDrawable(new Drawable[] { base, pill });
        } else {
            state.appliedToolbarSurfaceBackground = pill;
        }
        surface.setBackground(state.appliedToolbarSurfaceBackground);
        if (state.toolbarSurfacePaddingCaptured) {
            surface.setPaddingRelative(
                state.originalToolbarPaddingStart,
                state.originalToolbarPaddingTop,
                state.originalToolbarPaddingEnd,
                state.originalToolbarPaddingBottom
            );
        }
        surface.setElevation(state.originalToolbarSurfaceElevation);
    }

    private static ViewGroup findLowestCommonContainer(View[] actions, ViewGroup root) {
        if (actions == null || actions.length == 0 || actions[0] == null) return root;
        View current = actions[0].getParent() instanceof View
            ? (View) actions[0].getParent()
            : null;
        while (current instanceof ViewGroup) {
            boolean containsAll = true;
            for (View action : actions) {
                if (action == null || !isDescendantOf(action, current)) {
                    containsAll = false;
                    break;
                }
            }
            if (containsAll) return (ViewGroup) current;
            if (current == root || !(current.getParent() instanceof View)) break;
            current = (View) current.getParent();
        }
        return root;
    }

    /**
     * Returns the centered visual icon box, not the ImageView's full touch target.
     * Samsung's native toolbar actions stay at their original size and remain clickable.
     */
    private static void getToolbarGlyphBounds(View glyph, int[] output) {
        int[] location = new int[2];
        glyph.getLocationInWindow(location);
        int width = glyph.getWidth();
        int height = glyph.getHeight();

        if (glyph instanceof ImageView) {
            ImageView image = (ImageView) glyph;
            int contentWidth = Math.max(0,
                width - image.getPaddingLeft() - image.getPaddingRight());
            int contentHeight = Math.max(0,
                height - image.getPaddingTop() - image.getPaddingBottom());
            int visualWidth = Math.min(contentWidth, dp(glyph, 18));
            int visualHeight = Math.min(contentHeight, dp(glyph, 18));
            output[0] = location[0] + image.getPaddingLeft()
                + Math.max(0, (contentWidth - visualWidth) / 2);
            output[1] = location[1] + image.getPaddingTop()
                + Math.max(0, (contentHeight - visualHeight) / 2);
            output[2] = visualWidth;
            output[3] = visualHeight;
            return;
        }

        output[0] = location[0];
        output[1] = location[1];
        output[2] = width;
        output[3] = height;
    }

    private static View findToolbarGlyph(View action) {
        if (action == null) return null;
        View[] best = new View[] { null };
        long[] bestArea = new long[] { Long.MAX_VALUE };
        collectToolbarGlyphs(action, best, bestArea);
        return best[0];
    }

    private static void collectToolbarGlyphs(View view, View[] best, long[] bestArea) {
        if (view == null || view.getVisibility() != View.VISIBLE) return;
        if (view instanceof ImageView && ((ImageView) view).getDrawable() != null
            && view.getWidth() > 0 && view.getHeight() > 0) {
            long area = (long) view.getWidth() * (long) view.getHeight();
            if (area < bestArea[0]) {
                best[0] = view;
                bestArea[0] = area;
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                collectToolbarGlyphs(group.getChildAt(i), best, bestArea);
            }
        }
    }

    private static View findToolbarAction(View view, ViewGroup toolbar, boolean search) {
        int wantedId = search ? MENU_LAUNCH_SEARCH_ID : MENU_LAUNCH_SETTING_ID;
        if (view.getId() == wantedId || (view != toolbar
            && (search ? isSearchToolbarAction(view) : isSettingsToolbarAction(view)))) {
            View target = resolveClickableAction(view, toolbar);
            if (target != null) return target;
        }

        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = findToolbarAction(group.getChildAt(i), toolbar, search);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static View resolveClickableAction(View candidate, ViewGroup toolbar) {
        View current = candidate;
        while (current != null && current != toolbar) {
            if (current.isClickable()) return current;
            if (!(current.getParent() instanceof View)) break;
            current = (View) current.getParent();
        }
        return null;
    }

    private static boolean isSearchToolbarAction(View view) {
        CharSequence description = view.getContentDescription();
        CharSequence tooltip = view.getTooltipText();
        String value = ((description == null ? "" : description.toString()) + " "
            + (tooltip == null ? "" : tooltip.toString()))
            .toLowerCase(java.util.Locale.ROOT);
        return value.equals("search") || value.contains("search");
    }

    private static boolean isSettingsToolbarAction(View view) {
        CharSequence description = view.getContentDescription();
        CharSequence tooltip = view.getTooltipText();
        String value = ((description == null ? "" : description.toString()) + " "
            + (tooltip == null ? "" : tooltip.toString()))
            .toLowerCase(java.util.Locale.ROOT);
        return value.contains("more options")
            || value.contains("overflow")
            || value.contains("settings")
            || value.contains("setting");
    }

    private static ViewGroup findLowestCommonContainer(
        View first, View second, ViewGroup toolbar
    ) {
        View current = first.getParent() instanceof View ? (View) first.getParent() : null;
        while (current instanceof ViewGroup && current != toolbar) {
            if (isDescendantOf(second, current)) return (ViewGroup) current;
            if (!(current.getParent() instanceof View)) break;
            current = (View) current.getParent();
        }
        return toolbar;
    }

    private static boolean isDescendantOf(View child, View ancestor) {
        View current = child;
        while (current != null) {
            if (current == ancestor) return true;
            if (!(current.getParent() instanceof View)) return false;
            current = (View) current.getParent();
        }
        return false;
    }

    private static void restoreToolbarSurface(LibraryState state) {
        restoreToolbarActionSurfaces(state);
        if (state.toolbarPillAnimator != null) {
            state.toolbarPillAnimator.cancel();
            state.toolbarPillAnimator = null;
        }
        if (state.toolbarSurfaceParent != null && state.toolbarSurfaceCaptured) {
            if (state.toolbarSurfaceParent.getBackground()
                == state.appliedToolbarSurfaceBackground) {
                state.toolbarSurfaceParent.setBackground(state.originalToolbarSurfaceBackground);
            }
            if (state.toolbarSurfacePaddingCaptured) {
                state.toolbarSurfaceParent.setPaddingRelative(
                    state.originalToolbarPaddingStart,
                    state.originalToolbarPaddingTop,
                    state.originalToolbarPaddingEnd,
                    state.originalToolbarPaddingBottom
                );
            }
            state.toolbarSurfaceParent.setElevation(state.originalToolbarSurfaceElevation);
        }
        state.toolbarSurfaceParent = null;
        state.originalToolbarSurfaceBackground = null;
        state.appliedToolbarSurfaceBackground = null;
        state.toolbarPillInsets = null;
        state.targetToolbarPillInsets = null;
        state.lastToolbarGeometrySignature = null;
        state.originalToolbarSurfaceElevation = 0.0f;
        state.originalToolbarPaddingStart = 0;
        state.originalToolbarPaddingTop = 0;
        state.originalToolbarPaddingEnd = 0;
        state.originalToolbarPaddingBottom = 0;
        state.toolbarSurfacePaddingCaptured = false;
        state.toolbarSurfaceCaptured = false;
    }

    /**
     * Samsung's ViewPager hosts a mixture of RecyclerViews and empty-state
     * fragment roots. Give only full-page opaque containers a translucent
     * backing so the Aurora artwork can show through behind empty states too.
     * Native row/card views and their click/selection handling are untouched.
     */
    private static void stylePageSurfaces(LibraryState state, ViewGroup pager) {
        if (pager.getWidth() <= 0 || pager.getHeight() <= 0) return;
        for (int i = 0; i < pager.getChildCount(); i++) {
            collectFullPageSurface(
                state,
                pager.getChildAt(i),
                pager.getWidth(),
                pager.getHeight(),
                0
            );
        }
    }

    private static Drawable createTranslucentSurface(
        View view, Drawable original, int fallbackColor, int alpha
    ) {
        if (original != null) {
            Drawable.ConstantState constantState = original.getConstantState();
            if (constantState != null) {
                try {
                    Drawable copy = constantState.newDrawable(
                        view.getResources()
                    ).mutate();
                    copy.setAlpha(alpha);
                    return copy;
                } catch (RuntimeException error) {
                    Log.w(TAG, "Could not clone native page surface; using translucent fallback", error);
                }
            }
        }
        return new ColorDrawable(Color.argb(alpha, Color.red(fallbackColor),
            Color.green(fallbackColor), Color.blue(fallbackColor)));
    }

    private static void collectFullPageSurface(
        LibraryState state, View view, int pageWidth, int pageHeight, int depth
    ) {
        if (view == null || depth > 8 || view instanceof ViewGroup
            && view.getClass().getName().contains("OneUiRecyclerView")) {
            return;
        }

        boolean fillsPage = view.getWidth() >= pageWidth * 0.90f
            && view.getHeight() >= pageHeight * 0.82f;

        boolean foundFullPageChild = false;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View child = group.getChildAt(i);
                if (child.getWidth() >= pageWidth * 0.90f
                    && child.getHeight() >= pageHeight * 0.82f) {
                    if (child.getBackground() != null) foundFullPageChild = true;
                    collectFullPageSurface(state, child, pageWidth, pageHeight, depth + 1);
                }
            }
        }

        if (fillsPage && !foundFullPageChild && view.getBackground() != null
            && !state.originalPageBackgrounds.containsKey(view)) {
            Drawable original = view.getBackground();
            state.originalPageBackgrounds.put(view, original);
            view.setBackground(createTranslucentSurface(
                view, original, Color.rgb(7, 10, 17), 78
            ));
        }
    }

    private static void bindPager(LibraryState state, ViewGroup pager) {
        if (state.pager == pager) return;
        unbindPager(state);
        state.pager = pager;

        state.pagerLayoutListener = (view, left, top, right, bottom,
            oldLeft, oldTop, oldRight, oldBottom) -> scheduleRefresh(state, 100L);
        pager.addOnLayoutChangeListener(state.pagerLayoutListener);

        try {
            Class<?> listenerType = Class.forName(
                "androidx.viewpager.widget.ViewPager$OnPageChangeListener"
            );
            Object listener = Proxy.newProxyInstance(
                listenerType.getClassLoader(),
                new Class<?>[] { listenerType },
                (proxy, method, args) -> {
                    if (method.getDeclaringClass() == Object.class) {
                        if ("equals".equals(method.getName())) {
                            return proxy == (args == null ? null : args[0]);
                        }
                        if ("hashCode".equals(method.getName())) {
                            return System.identityHashCode(proxy);
                        }
                        if ("toString".equals(method.getName())) {
                            return "LibraryThemePageChangeListener";
                        }
                    }
                    if ("onPageSelected".equals(method.getName())) {
                        scheduleRefresh(state, 160L);
                    }
                    return null;
                }
            );
            Method add = pager.getClass().getMethod("addOnPageChangeListener", listenerType);
            state.removePageChangeListener =
                pager.getClass().getMethod("removeOnPageChangeListener", listenerType);
            add.invoke(pager, listener);
            state.pageChangeListener = listener;
        } catch (Exception error) {
            Log.w(TAG, "Could not observe My Music page changes; layout refresh remains active", error);
        }
    }

    private static void unbindPager(LibraryState state) {
        ViewGroup pager = state.pager;
        if (pager != null && state.pagerLayoutListener != null) {
            pager.removeOnLayoutChangeListener(state.pagerLayoutListener);
        }
        if (pager != null && state.pageChangeListener != null
            && state.removePageChangeListener != null) {
            try {
                state.removePageChangeListener.invoke(pager, state.pageChangeListener);
            } catch (Exception error) {
                Log.w(TAG, "Could not remove the My Music page observer", error);
            }
        }
        state.pager = null;
        state.pageChangeListener = null;
        state.removePageChangeListener = null;
        state.pagerLayoutListener = null;
    }

    private static void bindTabLayout(LibraryState state, ViewGroup tabLayout) {
        if (state.tabLayout == tabLayout) {
            applyTabContentInsets(state);
            styleTabTypography(state);
            return;
        }
        if (state.tabLayout != null && state.tabLayoutListener != null) {
            state.tabLayout.removeOnLayoutChangeListener(state.tabLayoutListener);
        }
        restoreTabContentInsets(state);
        restoreTabLayoutSurface(state);

        state.tabLayout = tabLayout;
        state.originalTabLayoutBackground = tabLayout.getBackground();
        state.tabLayoutBackgroundCaptured = true;

        GradientDrawable glassBar = new GradientDrawable();
        glassBar.setShape(GradientDrawable.RECTANGLE);
        glassBar.setColor(Color.argb(28, 255, 255, 255));
        glassBar.setCornerRadius(dp(tabLayout, 26));
        glassBar.setStroke(dp(tabLayout, 1), Color.argb(38, 255, 255, 255));
        state.appliedTabLayoutBackground = state.originalTabLayoutBackground == null
            ? glassBar
            : new LayerDrawable(new Drawable[] {
                state.originalTabLayoutBackground, glassBar
            });
        tabLayout.setBackground(state.appliedTabLayoutBackground);

        // Add scroll room to the actual content child, not the HorizontalScrollView
        // viewport. This preserves Samsung's native touch/drag/selection behaviour.
        state.tabLayoutListener = (view, left, top, right, bottom,
            oldLeft, oldTop, oldRight, oldBottom) -> {
                applyTabContentInsets(state);
                styleTabTypography(state);
            };
        tabLayout.addOnLayoutChangeListener(state.tabLayoutListener);
        applyTabContentInsets(state);
        styleTabTypography(state);
    }

    private static void applyTabContentInsets(LibraryState state) {
        ViewGroup tabs = state.tabLayout;
        if (tabs == null || tabs.getChildCount() == 0) return;
        View child = tabs.getChildAt(0);
        if (!(child instanceof ViewGroup)) return;

        ViewGroup content = (ViewGroup) child;
        if (state.tabContent != content) {
            restoreTabContentInsets(state);
            state.tabContent = content;
            state.originalTabContentPaddingStart = content.getPaddingStart();
            state.originalTabContentPaddingTop = content.getPaddingTop();
            state.originalTabContentPaddingEnd = content.getPaddingEnd();
            state.originalTabContentPaddingBottom = content.getPaddingBottom();
            state.tabContentPaddingCaptured = true;
        }

        int start = state.originalTabContentPaddingStart + dp(content, 10);
        int end = state.originalTabContentPaddingEnd + dp(content, 28);
        if (content.getPaddingStart() != start || content.getPaddingEnd() != end) {
            content.setPaddingRelative(
                start,
                state.originalTabContentPaddingTop,
                end,
                state.originalTabContentPaddingBottom
            );
        }
    }

    private static void restoreTabContentInsets(LibraryState state) {
        if (state.tabContent != null && state.tabContentPaddingCaptured) {
            state.tabContent.setPaddingRelative(
                state.originalTabContentPaddingStart,
                state.originalTabContentPaddingTop,
                state.originalTabContentPaddingEnd,
                state.originalTabContentPaddingBottom
            );
        }
        state.tabContent = null;
        state.originalTabContentPaddingStart = 0;
        state.originalTabContentPaddingTop = 0;
        state.originalTabContentPaddingEnd = 0;
        state.originalTabContentPaddingBottom = 0;
        state.tabContentPaddingCaptured = false;
    }

    private static void restoreTabLayoutSurface(LibraryState state) {
        ViewGroup tabs = state.tabLayout;
        if (tabs != null && state.tabLayoutBackgroundCaptured
            && tabs.getBackground() == state.appliedTabLayoutBackground) {
            tabs.setBackground(state.originalTabLayoutBackground);
        }
        state.originalTabLayoutBackground = null;
        state.appliedTabLayoutBackground = null;
        state.tabLayoutBackgroundCaptured = false;
    }

    private static void styleTabTypography(LibraryState state) {
        ViewGroup tabs = state.tabLayout;
        if (tabs == null) return;

        ArrayList<TextView> labels = new ArrayList<>();
        collectTabLabels(tabs, labels);

        for (TextView label : labels) {
            Typeface original = state.originalTabTypefaces.get(label);
            if (!state.originalTabTypefaces.containsKey(label)) {
                original = label.getTypeface();
                state.originalTabTypefaces.put(label, original);
            }

            if (!state.originalTabTextSizes.containsKey(label)) {
                float originalSp = label.getTextSize()
                    / label.getResources().getDisplayMetrics().scaledDensity;
                state.originalTabTextSizes.put(label, originalSp);
            }
            Float originalSp = state.originalTabTextSizes.get(label);
            if (originalSp != null) {
                // A one-sp reduction gives the longer native names enough room
                // without changing the selected weight or tab hit targets.
                float targetSp = Math.max(10.0f, originalSp - 1.0f);
                float currentSp = label.getTextSize()
                    / label.getResources().getDisplayMetrics().scaledDensity;
                if (Math.abs(currentSp - targetSp) > 0.1f) {
                    label.setTextSize(TypedValue.COMPLEX_UNIT_SP, targetSp);
                }
            }

            boolean selected = isInsideSelectedTab(label, tabs);
            Boolean previous = state.lastTabSelectedStates.get(label);
            if (previous != null && previous == selected) continue;

            Typeface target = selected
                ? (original != null
                    ? Typeface.create(original, Typeface.BOLD)
                    : Typeface.create("sans-serif-medium", Typeface.NORMAL))
                : original;
            label.setTypeface(target);
            state.lastTabSelectedStates.put(label, selected);
        }
    }

    private static void collectTabLabels(View view, ArrayList<TextView> output) {
        if (view.getId() == TAB_TEXT_ID && view instanceof TextView) {
            output.add((TextView) view);
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                collectTabLabels(group.getChildAt(i), output);
            }
        }
    }

    private static boolean isInsideSelectedTab(View view, ViewGroup tabLayout) {
        View current = view;
        while (current != null && current != tabLayout) {
            if (current.isSelected()) return true;
            if (!(current.getParent() instanceof View)) break;
            current = (View) current.getParent();
        }
        return false;
    }

    /**
     * Samsung's OneUiRecyclerView is treated only as a framework ViewGroup.
     * This avoids linking RecyclerView.ItemDecoration or any AndroidX nested type.
     */
    private static void findLibraryLists(
        View view, LibraryState state, HashSet<ViewGroup> found
    ) {
        if (view instanceof ViewGroup
            && view.getClass().getName().contains("OneUiRecyclerView")) {
            ViewGroup list = (ViewGroup) view;
            found.add(list);
            registerList(state, list);
            return;
        }

        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                findLibraryLists(group.getChildAt(i), state, found);
            }
        }
    }

    private static void registerList(LibraryState state, ViewGroup list) {
        if (state.lists.containsKey(list)) {
            scanListChildren(state.lists.get(list));
            return;
        }

        RecyclerState listState = new RecyclerState(state, list);
        state.lists.put(list, listState);
        scanListChildren(listState);
        Log.i(TAG, "Observed native My Music list through ViewGroup: "
            + list.getClass().getName());
    }

    private static void scanListChildren(RecyclerState state) {
        if (state == null) return;
        ViewGroup list = state.list.get();
        if (list == null) return;

        for (int i = 0; i < list.getChildCount(); i++) {
            View child = list.getChildAt(i);
            if (child != null && child.getId() == ITEM_VIEW_ID) {
                styleItem(state, list, child);
                styleRowDividers(state, list, child);
            }
        }

        // RecyclerView can detach a recycled row while retaining the Java object.
        // Remove stale row observers only after the row no longer belongs to this list.
        for (View item : new ArrayList<>(state.items.keySet())) {
            if (item == null || item.getParent() != list) {
                releaseItem(state, item);
            }
        }
    }

    private static void styleItem(RecyclerState state, ViewGroup list, View item) {
        if (state == null || list == null || item == null || item.getId() != ITEM_VIEW_ID) return;

        ItemState itemState = state.items.get(item);
        if (itemState == null) {
            itemState = new ItemState(list, item);
            state.items.put(item, itemState);
        }

        applyItemStyle(itemState);
    }

    private static void applyItemStyle(ItemState state) {
        if (state == null) return;
        View item = state.item.get();
        ViewGroup list = state.list.get();
        if (item == null || list == null || item.getParent() != list) return;

        View thumbnail = item.findViewById(THUMBNAIL_ID);
        if (!(thumbnail instanceof ImageView)) return;

        ImageView image = (ImageView) thumbnail;
        ArtworkState saved = state.artwork;
        if (saved == null || saved.image.get() != image) {
            if (saved != null) restoreArtwork(saved);
            saved = new ArtworkState(image);
            state.artwork = saved;
        }

        float radius = dp(image, isGrid(list)
            ? GRID_ARTWORK_RADIUS_DP
            : LIST_ARTWORK_RADIUS_DP);
        image.setOutlineProvider(new RoundedArtworkOutline(radius));
        image.setClipToOutline(true);
        if (saved.appliedBackground == null) {
            saved.appliedBackground = createThumbnailMatteBackground(image, radius);
        }
        if (image.getBackground() != saved.appliedBackground) {
            image.setBackground(saved.appliedBackground);
        }
        image.invalidateOutline();
    }

    private static boolean isGrid(ViewGroup list) {
        try {
            Method method = list.getClass().getMethod("getLayoutManager");
            Object manager = method.invoke(list);
            if (manager == null) return false;
            String name = manager.getClass().getName();
            return name.contains("GridLayoutManager")
                || name.contains("StaggeredGridLayoutManager");
        } catch (Exception ignored) {
            // Unknown managers keep the conservative List spacing.
            return false;
        }
    }

    private static final class RoundedArtworkOutline extends ViewOutlineProvider {
        private final float radius;

        RoundedArtworkOutline(float radius) {
            this.radius = radius;
        }

        @Override
        public void getOutline(View view, Outline outline) {
            if (view.getWidth() <= 0 || view.getHeight() <= 0) {
                outline.setEmpty();
                return;
            }
            float safeRadius = Math.min(radius,
                Math.min(view.getWidth(), view.getHeight()) / 2.0f);
            outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), safeRadius);
        }
    }

    private static void restoreItemStyle(ItemState state) {
        if (state == null) return;
        restoreArtwork(state.artwork);
        state.artwork = null;
    }

    private static void releaseItem(RecyclerState listState, View item) {
        if (listState == null || item == null) return;
        ItemState state = listState.items.remove(item);
        if (state == null) return;
        item.removeOnAttachStateChangeListener(state);
        restoreItemStyle(state);
    }

    private static void restoreArtwork(ArtworkState saved) {
        if (saved == null) return;
        ImageView image = saved.image.get();
        if (image == null) return;
        image.setOutlineProvider(saved.originalOutlineProvider);
        image.setClipToOutline(saved.originalClipToOutline);
        if (saved.appliedBackground != null
            && image.getBackground() == saved.appliedBackground) {
            image.setBackground(saved.originalBackground);
        }
        image.invalidateOutline();
    }

    private static void releaseList(RecyclerState state) {
        if (state == null) return;
        if (state.observer != null && state.observer.isAlive()) {
            state.observer.removeOnGlobalLayoutListener(state.layoutListener);
        }

        for (View item : new ArrayList<>(state.items.keySet())) {
            releaseItem(state, item);
        }
        state.items.clear();

        for (Map.Entry<View, Drawable> entry
            : new ArrayList<>(state.originalDividerBackgrounds.entrySet())) {
            View divider = entry.getKey();
            if (divider != null
                && divider.getBackground() == state.appliedDividerBackgrounds.get(divider)) {
                divider.setBackground(entry.getValue());
            }
        }
        state.originalDividerBackgrounds.clear();
        state.appliedDividerBackgrounds.clear();

        ViewGroup list = state.list.get();
        if (list != null && state.backgroundCaptured
            && list.getBackground() == state.appliedBackground) {
            list.setBackground(state.originalBackground);
        }
    }

    /** Restores every extension-owned change when the My Music page leaves the screen. */
    public static void detach(View rootView) {
        if (rootView == null || !(rootView instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) rootView;
        if (Looper.myLooper() != Looper.getMainLooper()) {
            MAIN.post(() -> detach(root));
            return;
        }

        LibraryState state = STATES.remove(root);
        if (state == null || !state.active) return;
        state.active = false;

        if (state.pendingRefresh != null) MAIN.removeCallbacks(state.pendingRefresh);
        if (state.rootLayoutListener != null) {
            root.removeOnLayoutChangeListener(state.rootLayoutListener);
        }
        if (state.globalLayoutListener != null) {
            ViewTreeObserver observer = root.getViewTreeObserver();
            if (observer.isAlive()) {
                observer.removeOnGlobalLayoutListener(state.globalLayoutListener);
            }
        }

        unbindPager(state);

        if (state.toolbar != null && state.toolbarLayoutListener != null) {
            state.toolbar.removeOnLayoutChangeListener(state.toolbarLayoutListener);
        }
        restorePlaylistAction(state);
        restoreToolbarSurface(state);
        restoreActionButtonBackgrounds(state);

        for (Map.Entry<View, Drawable> entry
            : new ArrayList<>(state.originalPageBackgrounds.entrySet())) {
            if (entry.getKey() != null) entry.getKey().setBackground(entry.getValue());
        }
        state.originalPageBackgrounds.clear();

        if (state.tabLayout != null && state.tabLayoutListener != null) {
            state.tabLayout.removeOnLayoutChangeListener(state.tabLayoutListener);
        }
        restoreTabContentInsets(state);
        restoreTabLayoutSurface(state);
        for (Map.Entry<TextView, Typeface> entry
            : new ArrayList<>(state.originalTabTypefaces.entrySet())) {
            TextView label = entry.getKey();
            if (label != null) label.setTypeface(entry.getValue());
        }
        for (Map.Entry<TextView, Float> entry
            : new ArrayList<>(state.originalTabTextSizes.entrySet())) {
            TextView label = entry.getKey();
            if (label != null) {
                label.setTextSize(TypedValue.COMPLEX_UNIT_SP, entry.getValue());
            }
        }
        state.originalTabTypefaces.clear();
        state.originalTabTextSizes.clear();
        state.lastTabSelectedStates.clear();

        if (state.auroraBackground != null) {
            state.auroraBackground.setMotionEnabled(false);
        }
        if (state.rootBackgroundCaptured) {
            root.setBackground(state.originalRootBackground);
        }

        for (RecyclerState listState : new ArrayList<>(state.lists.values())) {
            releaseList(listState);
        }
        state.lists.clear();
        Log.i(TAG, "My Music library styling restored");
    }


    // -------------------------------------------------------------------------
    // Matte Library themes
    // -------------------------------------------------------------------------

    private static String readSelectedTheme(Context context) {
        if (context == null) return THEME_DYNAMIC_MATTE;
        String theme = context.getSharedPreferences(SETTINGS_PREFS, Context.MODE_PRIVATE)
            .getString(PREF_LIBRARY_THEME, THEME_DYNAMIC_MATTE);
        for (String key : THEME_KEYS) if (key.equals(theme)) return theme;
        return THEME_DYNAMIC_MATTE;
    }

    private static int resolveListSurfaceColor(LibraryState state) {
        if (state == null) return Color.rgb(17, 22, 30);
        String theme = state.selectedLibraryTheme;
        if (THEME_CHARCOAL.equals(theme)) return Color.rgb(20, 26, 34);
        if (THEME_MIDNIGHT.equals(theme)) return Color.rgb(16, 22, 34);
        if (THEME_WARM_DARK.equals(theme)) return Color.rgb(26, 22, 20);
        if (THEME_DEEP_FOREST.equals(theme)) return Color.rgb(17, 27, 22);
        if (THEME_AMOLED.equals(theme)) return Color.BLACK;
        return mixColor(Color.rgb(17, 22, 30),
            state.activeArtworkAccentColor, 0.10f);
    }

    private static int mixColor(int base, int accent, float accentAmount) {
        float amount = Math.max(0.0f, Math.min(1.0f, accentAmount));
        float inverse = 1.0f - amount;
        return Color.rgb(
            Math.round(Color.red(base) * inverse + Color.red(accent) * amount),
            Math.round(Color.green(base) * inverse + Color.green(accent) * amount),
            Math.round(Color.blue(base) * inverse + Color.blue(accent) * amount)
        );
    }

    /**
     * Recolors a clone of Samsung's existing card background. GradientDrawable
     * corner radii, insets, clipping and the list's own outline provider are kept;
     * only the fill becomes fully opaque matte. The native Drawable is never mutated.
     */
    private static Drawable createOpaqueMatteSurface(
        View view, Drawable original, int color
    ) {
        Drawable copy = null;
        if (original != null && original.getConstantState() != null) {
            try {
                copy = original.getConstantState().newDrawable(
                    view.getResources()
                ).mutate();
            } catch (RuntimeException error) {
                Log.w(TAG, "Could not clone native Library card background", error);
            }
        }

        if (copy == null) {
            GradientDrawable fallback = new GradientDrawable();
            fallback.setShape(GradientDrawable.RECTANGLE);
            fallback.setColor(color);
            fallback.setCornerRadius(dp(view, 28));
            return fallback;
        }

        applyOpaqueMatteColor(copy, color);
        copy.setAlpha(255);
        return copy;
    }

    private static void applyOpaqueMatteColor(Drawable drawable, int color) {
        if (drawable == null) return;
        if (drawable instanceof GradientDrawable) {
            GradientDrawable shape = (GradientDrawable) drawable;
            shape.setColor(color);
            shape.setStroke(0, color);
            shape.setAlpha(255);
            return;
        }
        if (drawable instanceof ColorDrawable) {
            ((ColorDrawable) drawable).setColor(color);
            drawable.setAlpha(255);
            return;
        }
        if (drawable instanceof RippleDrawable) {
            RippleDrawable ripple = (RippleDrawable) drawable;
            for (int i = 0; i < ripple.getNumberOfLayers(); i++) {
                applyOpaqueMatteColor(ripple.getDrawable(i), color);
            }
            ripple.setColor(ColorStateList.valueOf(Color.argb(26, 255, 255, 255)));
            ripple.setAlpha(255);
            return;
        }
        if (drawable instanceof InsetDrawable) {
            applyOpaqueMatteColor(((InsetDrawable) drawable).getDrawable(), color);
            drawable.setAlpha(255);
            return;
        }
        if (drawable instanceof LayerDrawable) {
            LayerDrawable layers = (LayerDrawable) drawable;
            for (int i = 0; i < layers.getNumberOfLayers(); i++) {
                applyOpaqueMatteColor(layers.getDrawable(i), color);
            }
            drawable.setAlpha(255);
            return;
        }
        try {
            drawable.setTint(color);
        } catch (RuntimeException error) {
            Log.w(TAG, "Native Library background could not be tinted; preserving shape", error);
        }
        drawable.setAlpha(255);
    }

    private static Drawable createThumbnailMatteBackground(View view, float radius) {
        GradientDrawable background = new GradientDrawable();
        background.setShape(GradientDrawable.RECTANGLE);
        background.setColor(MATTE_THUMBNAIL_COLOR);
        background.setCornerRadius(radius);
        return background;
    }

    private static void applyLibraryTheme(LibraryState state) {
        if (state == null || !state.active) return;
        int cardColor = resolveListSurfaceColor(state);
        for (RecyclerState recycler : new ArrayList<>(state.lists.values())) {
            if (recycler == null) continue;
            ViewGroup list = recycler.list.get();
            if (list == null) continue;
            Drawable next = createOpaqueMatteSurface(
                list, recycler.originalBackground, cardColor
            );
            recycler.appliedBackground = next;
            list.setBackground(next);
        }
        for (View button : new ArrayList<>(state.originalActionButtonBackgrounds.keySet())) {
            if (button == null) continue;
            Drawable next = createMatteActionBackground(button);
            state.appliedActionButtonBackgrounds.put(button, next);
            button.setBackground(next);
        }
        Log.i(TAG, "Library matte theme refreshed preset=" + state.selectedLibraryTheme
            + " surface=#" + Integer.toHexString(cardColor));
    }

    private static void styleRowDividers(RecyclerState state, ViewGroup list, View row) {
        if (state == null || list == null || row == null) return;
        collectRowDividers(state, list, row, row, 0);
    }

    private static void collectRowDividers(
        RecyclerState state, ViewGroup list, View row, View view, int depth
    ) {
        if (view == null || depth > 7 || view.getVisibility() == View.GONE) return;
        String name = resourceName(view).toLowerCase(java.util.Locale.ROOT);
        boolean namedDivider = name.contains("divider") || name.contains("separator");
        boolean hairline = false;
        if (!(view instanceof ViewGroup) && view != row
            && view.getWidth() >= list.getWidth() * 0.55f
            && view.getHeight() > 0 && view.getHeight() <= dp(list, 2)
            && view.getBackground() != null) {
            int[] rowLocation = new int[2];
            int[] viewLocation = new int[2];
            row.getLocationInWindow(rowLocation);
            view.getLocationInWindow(viewLocation);
            int bottomGap = row.getHeight()
                - (viewLocation[1] - rowLocation[1] + view.getHeight());
            hairline = bottomGap >= -dp(list, 1) && bottomGap <= dp(list, 6);
        }
        if (!(view instanceof ViewGroup) && (namedDivider || hairline)) {
            Drawable existingApplied = state.appliedDividerBackgrounds.get(view);
            if (existingApplied != null) {
                if (view.getBackground() != existingApplied) view.setBackground(existingApplied);
                return;
            }
            state.originalDividerBackgrounds.put(view, view.getBackground());
            Drawable applied = new ColorDrawable(MATTE_DIVIDER_COLOR);
            state.appliedDividerBackgrounds.put(view, applied);
            view.setBackground(applied);
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                collectRowDividers(state, list, row, group.getChildAt(i), depth + 1);
            }
        }
    }

    private static String resourceName(View view) {
        if (view == null || view.getId() == View.NO_ID) return "";
        try {
            return view.getResources().getResourceEntryName(view.getId());
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static void styleLibraryActionButtons(LibraryState state, View root) {
        if (state == null || root == null) return;
        styleLibraryActionButtonsRecursive(state, root, 0);
    }

    private static void styleLibraryActionButtonsRecursive(
        LibraryState state, View view, int depth
    ) {
        if (view == null || depth > 12 || view.getVisibility() != View.VISIBLE
            || view.getId() == ITEM_VIEW_ID) return;

        View button = findLibraryActionButtonTarget(view);
        if (button != null) {
            Drawable currentApplied = state.appliedActionButtonBackgrounds.get(button);
            if (currentApplied == null || button.getBackground() != currentApplied) {
                if (!state.originalActionButtonBackgrounds.containsKey(button)) {
                    state.originalActionButtonBackgrounds.put(button, button.getBackground());
                }
                Drawable applied = createMatteActionBackground(button);
                state.appliedActionButtonBackgrounds.put(button, applied);
                button.setBackground(applied);
            }
            if (button == view) return;
        }

        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                styleLibraryActionButtonsRecursive(state, group.getChildAt(i), depth + 1);
            }
        }
    }

    private static View findLibraryActionButtonTarget(View view) {
        if (view == null || view.getWidth() <= 0 || view.getHeight() <= 0) return null;
        String identity = (resourceName(view) + " "
            + String.valueOf(view.getContentDescription()) + " "
            + view.getClass().getSimpleName()).toLowerCase(java.util.Locale.ROOT);
        if (identity.contains("toolbar") || identity.contains("mini")
            || identity.contains("previous") || identity.contains("next")
            || identity.contains("queue") || identity.contains("play_pause")) return null;
        boolean actionIdentity = identity.contains("shuffle")
            || identity.contains("random")
            || identity.contains("play");
        if (!actionIdentity) return null;

        View target = view;
        if (!hasCircularActionBounds(target) && view.getParent() instanceof ViewGroup) {
            ViewGroup parent = (ViewGroup) view.getParent();
            if (parent.isClickable() && hasCircularActionBounds(parent)) target = parent;
        }
        return target.isClickable() && hasCircularActionBounds(target) ? target : null;
    }

    private static boolean hasCircularActionBounds(View view) {
        if (view == null || view.getWidth() <= 0 || view.getHeight() <= 0) return false;
        float density = view.getResources().getDisplayMetrics().density;
        float widthDp = view.getWidth() / density;
        float heightDp = view.getHeight() / density;
        return widthDp >= 30.0f && widthDp <= 68.0f
            && heightDp >= 30.0f && heightDp <= 68.0f
            && Math.abs(widthDp - heightDp) <= 10.0f;
    }

    private static Drawable createMatteActionBackground(View view) {
        GradientDrawable fill = new GradientDrawable();
        fill.setShape(GradientDrawable.OVAL);
        fill.setColor(MATTE_THUMBNAIL_COLOR);
        GradientDrawable mask = new GradientDrawable();
        mask.setShape(GradientDrawable.OVAL);
        mask.setColor(Color.WHITE);
        return new RippleDrawable(
            ColorStateList.valueOf(Color.argb(30, 255, 255, 255)),
            fill,
            mask
        );
    }

    private static void restoreActionButtonBackgrounds(LibraryState state) {
        for (View button : new ArrayList<>(state.originalActionButtonBackgrounds.keySet())) {
            if (button != null
                && button.getBackground() == state.appliedActionButtonBackgrounds.get(button)) {
                button.setBackground(state.originalActionButtonBackgrounds.get(button));
            }
        }
        state.originalActionButtonBackgrounds.clear();
        state.appliedActionButtonBackgrounds.clear();
    }

    private static int extractDominantArtworkColor(View reference, Drawable artwork) {
        if (artwork == null || reference == null) return DEFAULT_ARTWORK_ACCENT;
        Bitmap bitmap = null;
        try {
            // Always sample a small software bitmap. Samsung may supply a hardware
            // BitmapDrawable that cannot be read with getPixel() directly.
            bitmap = Bitmap.createBitmap(48, 48, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmap);
            Drawable source = artwork;
            Drawable.ConstantState constantState = artwork.getConstantState();
            if (constantState != null) {
                source = constantState.newDrawable(reference.getResources()).mutate();
            }
            Rect oldBounds = new Rect(source.getBounds());
            try {
                source.setBounds(0, 0, 48, 48);
                source.draw(canvas);
            } finally {
                source.setBounds(oldBounds);
            }

            float bestScore = -1.0f;
            int bestColor = DEFAULT_ARTWORK_ACCENT;
            float[] hsv = new float[3];
            for (int y = 0; y < 48; y += 1) {
                for (int x = 0; x < 48; x += 1) {
                    int color = bitmap.getPixel(x, y);
                    if (Color.alpha(color) < 80) continue;
                    Color.colorToHSV(color, hsv);
                    if (hsv[1] < 0.20f || hsv[2] < 0.15f || hsv[2] > 0.94f) continue;
                    float score = hsv[1] * (1.0f - Math.abs(hsv[2] - 0.56f));
                    if (score > bestScore) {
                        bestScore = score;
                        bestColor = color;
                    }
                }
            }
            return Color.rgb(Color.red(bestColor), Color.green(bestColor), Color.blue(bestColor));
        } catch (RuntimeException error) {
            Log.w(TAG, "Could not sample current artwork for matte theme", error);
            return DEFAULT_ARTWORK_ACCENT;
        } finally {
            if (bitmap != null && !bitmap.isRecycled()) bitmap.recycle();
        }
    }

    // -------------------------------------------------------------------------
    // Happy Man / Theme settings
    // -------------------------------------------------------------------------

    /** Installs a Theme row beside the existing Happy Man Appearance preference. */
    public static void installThemeSettingsEntry(Object fragment, View anchor) {
        if (fragment == null || anchor == null) return;
        Context context = anchor.getContext();
        MAIN.postDelayed(() -> tryInstallThemeSettingsEntry(fragment, context, 0), 520L);
    }

    private static void tryInstallThemeSettingsEntry(
        Object fragment, Context context, int attempt
    ) {
        try {
            Object stateHolder = readObfuscatedField(fragment, "b");
            Object screen = readObfuscatedField(stateHolder, "g");
            if (screen == null) {
                retryThemeSettingsInstall(fragment, context, attempt);
                return;
            }

            Class<?> preferenceClass = Class.forName("androidx.preference.Preference");
            Object category = invokePreferenceMethod(
                screen, "H", new Class<?>[] { CharSequence.class }, SETTINGS_CATEGORY_KEY
            );
            if (category == null) {
                Class<?> categoryClass = Class.forName("androidx.preference.PreferenceCategory");
                category = categoryClass.getConstructor(Context.class).newInstance(context);
                writeObfuscatedField(category, "l", SETTINGS_CATEGORY_KEY);
                writeObfuscatedField(category, "h", "Happy Man");
                writeObfuscatedField(category, "g", Integer.MAX_VALUE - 100);
                invokePreferenceMethod(
                    screen, "G", new Class<?>[] { preferenceClass }, category
                );
            }

            Object entry = invokePreferenceMethod(
                screen, "H", new Class<?>[] { CharSequence.class }, THEME_SETTINGS_ENTRY_KEY
            );
            if (entry == null) {
                entry = preferenceClass.getConstructor(Context.class).newInstance(context);
                writeObfuscatedField(entry, "l", THEME_SETTINGS_ENTRY_KEY);
                writeObfuscatedField(entry, "h", "Theme");
                writeObfuscatedField(entry, "i",
                    "Choose a calm matte surface for Tracks, Playlists, Albums and Artists.");
                writeObfuscatedField(entry, "g", Integer.MAX_VALUE - 98);
                invokePreferenceMethod(
                    category, "G", new Class<?>[] { preferenceClass }, entry
                );
            }
            Log.i(TAG, "Happy Man Theme preference installed");
        } catch (Throwable error) {
            Log.e(TAG, "Could not install Happy Man Theme preference", error);
            retryThemeSettingsInstall(fragment, context, attempt);
        }
    }

    private static void retryThemeSettingsInstall(
        Object fragment, Context context, int attempt
    ) {
        if (attempt < 10) {
            MAIN.postDelayed(
                () -> tryInstallThemeSettingsEntry(fragment, context, attempt + 1),
                300L
            );
        } else {
            Log.w(TAG, "Happy Man Theme preference was not installed after lifecycle retries");
        }
    }

    /** Consumes only the Theme row; Samsung's own Settings preferences keep their handler. */
    public static boolean onThemePreferenceClicked(Object fragment, Object preference) {
        if (fragment == null || preference == null) return false;
        try {
            Object key = readObfuscatedField(preference, "l");
            if (!THEME_SETTINGS_ENTRY_KEY.equals(key)) return false;
            Context context = (Context) readObfuscatedField(preference, "a");
            if (context == null) return false;
            showLibraryThemeDialog(context);
            return true;
        } catch (Throwable error) {
            Log.e(TAG, "Happy Man Theme click failed; forwarding to Samsung", error);
            return false;
        }
    }

    private static void showLibraryThemeDialog(Context context) {
        android.content.SharedPreferences prefs = context.getSharedPreferences(
            SETTINGS_PREFS, Context.MODE_PRIVATE
        );
        String savedTheme = readSelectedTheme(context);
        String[] selectedTheme = new String[] { savedTheme };
        int artworkAccent = extractDominantArtworkColor(
            new View(context), InlineLyricsExtension.getCurrentArtworkDrawable()
        );

        ScrollView scroll = new ScrollView(context);
        scroll.setFillViewport(false);
        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        int side = dp(context, 22);
        content.setPadding(side, dp(context, 12), side, dp(context, 12));

        TextView heading = new TextView(context);
        heading.setText("Library list surface");
        heading.setTextSize(17);
        heading.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        content.addView(heading, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        TextView subtitle = new TextView(context);
        subtitle.setText("A quiet matte finish for the Tracks, Playlists, Albums and Artists card.");
        subtitle.setTextSize(12);
        subtitle.setAlpha(0.72f);
        LinearLayout.LayoutParams subtitleParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        );
        subtitleParams.topMargin = dp(context, 3);
        content.addView(subtitle, subtitleParams);

        LibraryThemePreviewView preview = new LibraryThemePreviewView(context);
        preview.setContentDescription("Live Library and Mini Player theme preview");
        preview.setTheme(savedTheme, artworkAccent);
        LinearLayout.LayoutParams previewParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(context, 164)
        );
        previewParams.topMargin = dp(context, 14);
        previewParams.bottomMargin = dp(context, 14);
        content.addView(preview, previewParams);

        TextView optionsLabel = new TextView(context);
        optionsLabel.setText("Library themes");
        optionsLabel.setTextSize(13);
        optionsLabel.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        LinearLayout.LayoutParams optionsLabelParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        );
        optionsLabelParams.bottomMargin = dp(context, 4);
        content.addView(optionsLabel, optionsLabelParams);

        RadioGroup choices = new RadioGroup(context);
        choices.setOrientation(RadioGroup.VERTICAL);
        int selectedId = View.NO_ID;
        for (int i = 0; i < THEME_KEYS.length; i++) {
            RadioButton choice = new RadioButton(context);
            choice.setId(View.generateViewId());
            choice.setTag(THEME_KEYS[i]);
            choice.setText(THEME_LABELS[i]);
            choice.setTextSize(13.5f);
            choice.setMinHeight(dp(context, 42));
            choice.setPadding(dp(context, 2), 0, 0, 0);
            choices.addView(choice, new RadioGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ));
            if (THEME_KEYS[i].equals(savedTheme)) selectedId = choice.getId();
        }
        if (selectedId != View.NO_ID) choices.check(selectedId);
        choices.setOnCheckedChangeListener((group, checkedId) -> {
            View checked = group.findViewById(checkedId);
            if (!(checked instanceof RadioButton)) return;
            Object tag = checked.getTag();
            if (!(tag instanceof String)) return;
            selectedTheme[0] = (String) tag;
            preview.setTheme(selectedTheme[0], artworkAccent);
        });
        content.addView(choices, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        scroll.addView(content, new ScrollView.LayoutParams(
            ScrollView.LayoutParams.MATCH_PARENT, ScrollView.LayoutParams.WRAP_CONTENT
        ));

        new AlertDialog.Builder(context)
            .setTitle("Theme")
            .setView(scroll)
            .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
            .setPositiveButton("Apply & Restart App", (dialog, which) -> {
                prefs.edit().putString(PREF_LIBRARY_THEME, selectedTheme[0]).apply();
                restartSamsungMusic(context);
            })
            .show();
    }

    private static void restartSamsungMusic(Context context) {
        Activity activity = findActivity(context);
        if (activity == null) {
            Toast.makeText(context,
                "Theme saved. Close and reopen Samsung Music to apply it.",
                Toast.LENGTH_LONG).show();
            return;
        }
        try {
            Intent launch = activity.getPackageManager()
                .getLaunchIntentForPackage(activity.getPackageName());
            if (launch == null) {
                Toast.makeText(context,
                    "Theme saved. Restart Samsung Music to apply it.",
                    Toast.LENGTH_LONG).show();
                return;
            }
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            activity.startActivity(launch);
            activity.finishAffinity();
        } catch (RuntimeException error) {
            Log.e(TAG, "Could not relaunch Samsung Music after Theme apply", error);
            Toast.makeText(context,
                "Theme saved. Restart Samsung Music to apply it.",
                Toast.LENGTH_LONG).show();
        }
    }

    private static Activity findActivity(Context context) {
        Context current = context;
        for (int depth = 0; current != null && depth < 8; depth++) {
            if (current instanceof Activity) return (Activity) current;
            if (!(current instanceof ContextWrapper)) break;
            Context next = ((ContextWrapper) current).getBaseContext();
            if (next == current) break;
            current = next;
        }
        return null;
    }

    private static Object readObfuscatedField(Object receiver, String name) throws Exception {
        if (receiver == null) return null;
        Class<?> type = receiver.getClass();
        while (type != null) {
            try {
                Field field = type.getDeclaredField(name);
                field.setAccessible(true);
                return field.get(receiver);
            } catch (NoSuchFieldException ignored) {
                type = type.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name + " on " + receiver.getClass().getName());
    }

    private static void writeObfuscatedField(Object receiver, String name, Object value)
        throws Exception {
        if (receiver == null) throw new IllegalArgumentException("Preference receiver is null");
        Class<?> type = receiver.getClass();
        while (type != null) {
            try {
                Field field = type.getDeclaredField(name);
                field.setAccessible(true);
                field.set(receiver, value);
                return;
            } catch (NoSuchFieldException ignored) {
                type = type.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name + " on " + receiver.getClass().getName());
    }

    private static Object invokePreferenceMethod(
        Object receiver, String name, Class<?>[] parameterTypes, Object... args
    ) throws Exception {
        if (receiver == null) return null;
        Class<?> type = receiver.getClass();
        while (type != null) {
            try {
                Method method = type.getDeclaredMethod(name, parameterTypes);
                method.setAccessible(true);
                return method.invoke(receiver, args);
            } catch (NoSuchMethodException ignored) {
                type = type.getSuperclass();
            }
        }
        Method method = receiver.getClass().getMethod(name, parameterTypes);
        return method.invoke(receiver, args);
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    private static int dp(View view, int value) {
        return Math.round(value * view.getResources().getDisplayMetrics().density);
    }
}
