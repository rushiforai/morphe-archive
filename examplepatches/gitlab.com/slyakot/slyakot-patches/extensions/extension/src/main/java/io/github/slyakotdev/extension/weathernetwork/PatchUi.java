package io.github.slyakotdev.extension.weathernetwork;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.DrawableWrapper;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.ShapeDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.ImageView;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.WeakHashMap;

/** Runtime UI helpers for the Weather Network patches. */
@SuppressWarnings({"unused", "deprecation"})
public final class PatchUi {
    private static final int BLACK = 0xFF000000;
    private static final WeakHashMap<Activity, Runnable> WATCHERS = new WeakHashMap<>();
    private static final boolean IS_REACT_NATIVE = hasClass("com.facebook.react.ReactActivity");
    private static final Class<?> CARD_VIEW = findClass("androidx.cardview.widget.CardView");
    /** Home cards moved up over the hidden News card. */
    private static final WeakHashMap<View, Boolean> SHIFTED_CARDS = new WeakHashMap<>();
    private static final WeakHashMap<View, Boolean> CLIPPED_PANELS = new WeakHashMap<>();
    private static final String REACT_BACKGROUND =
            "com.facebook.react.uimanager.BackgroundStyleApplicator";
    private static final int HALF_BLACK = 0x80000000;
    /** Possible hourly rows, with the app's colour and the colour now shown. */
    private static final WeakHashMap<View, int[]> HOURLY_ROWS = new WeakHashMap<>();
    private static boolean applyingRowColor;
    private static boolean consentDeclineRequested;
    private static boolean lifecycleRegistered;
    private static volatile boolean settingsEnabled;
    private static volatile boolean hideSubscriptionEnabled;

    private PatchUi() {
    }

    // region Entry points called from patched bytecode

    /** Marks that Patch settings was selected in Manager (8.0 runtime hooks). */
    public static void enablePatchSettings() {
        settingsEnabled = true;
    }

    /** Marks that Hide subscription & paywall was selected in Manager (8.0 runtime hooks). */
    public static void enableHideSubscription() {
        hideSubscriptionEnabled = true;
    }

    static boolean weatherOnlyActive() {
        return settingsEnabled && PatchPreferences.isWeatherOnly();
    }

    private static boolean trueBlackActive() {
        return settingsEnabled && PatchPreferences.isTrueBlackOled();
    }

    /** Called from MainActivity.onCreate in 8.0 (after PairIP is stripped). */
    public static void install(Activity activity) {
        PatchPreferences.setContext(activity.getApplicationContext());
        registerLifecycle(activity.getApplication());
        if (weatherOnlyActive()) {
            clearHiddenDeepLink(activity.getIntent());
        }
        if (trueBlackActive()) {
            applyBlackWindow(activity);
        }
        ensureWatcher(activity);
    }

    private static synchronized void registerLifecycle(Application application) {
        if (lifecycleRegistered) {
            return;
        }
        lifecycleRegistered = true;
        application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
            }

            @Override
            public void onActivityStarted(Activity activity) {
            }

            @Override
            public void onActivityResumed(Activity activity) {
                if (weatherOnlyActive()) {
                    applyWeatherOnly(activity);
                }
                if (trueBlackActive()) {
                    applyBlackWindow(activity);
                }
                ensureWatcher(activity);
            }

            @Override
            public void onActivityPaused(Activity activity) {
                stopWatcher(activity);
            }

            @Override
            public void onActivityStopped(Activity activity) {
            }

            @Override
            public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
            }

            @Override
            public void onActivityDestroyed(Activity activity) {
                stopWatcher(activity);
            }
        });
    }

    /** Called from TwnApplication.onCreate in 7.18. */
    public static void installApplication(Application application) {
        settingsEnabled = true;
        PatchPreferences.setContext(application);
        application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                if (weatherOnlyActive()) {
                    applyWeatherOnly(activity);
                }
                if (trueBlackActive()) {
                    applyBlackWindow(activity);
                    ensureWatcher(activity);
                    if (!IS_REACT_NATIVE) {
                        applyTrueBlackViews(activity.getWindow().getDecorView());
                    }
                }
            }

            @Override
            public void onActivityStarted(Activity activity) {
            }

            @Override
            public void onActivityResumed(Activity activity) {
                if (weatherOnlyActive()) {
                    applyWeatherOnly(activity);
                }
                if (trueBlackActive()) {
                    applyBlackWindow(activity);
                    ensureWatcher(activity);
                    if (!IS_REACT_NATIVE) {
                        applyTrueBlackViews(activity.getWindow().getDecorView());
                    }
                }
            }

            @Override
            public void onActivityPaused(Activity activity) {
                stopWatcher(activity);
            }

            @Override
            public void onActivityStopped(Activity activity) {
            }

            @Override
            public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
            }

            @Override
            public void onActivityDestroyed(Activity activity) {
                stopWatcher(activity);
            }
        });
    }

    /**
     * Maps a tile background to dark grey, or returns null when the colour is not a tile (or the
     * option is off). Both app versions draw tiles as translucent black over a blue page, which is
     * invisible on pure black, so translucent white is used instead: nested tiles stay visible and
     * a standard tile (20% black) becomes #1A1A1A, the app's own dark card colour. Darker panels
     * (such as the night hours) stay darker.
     */
    private static Integer mapTileColor(int color) {
        if (!PatchPreferences.isDarkGreyTiles()) {
            return null;
        }
        int alpha = color >>> 24;
        int rgb = color & 0xffffff;
        if (rgb != 0) {
            // The app's own opaque dark cards (#1A1A1A and #121212) already fit this look.
            int grey = rgb & 0xff;
            boolean neutral = rgb == grey * 0x010101;
            return alpha == 0xff && neutral && grey <= 0x2b ? Integer.valueOf(color) : null;
        }
        // Darker overlays dim pictures and dialogs and must stay black. 7.18 has no tiles above
        // 25%; 8.0 shades its hourly rows up to 60% and uses exactly 50% for overlays. Its home
        // hourly card adds 6% per hour away from noon: 66% at 11pm and 1am, 72% at midnight.
        boolean tile = IS_REACT_NATIVE
                ? alpha >= 0x08 && alpha <= 0x9a && alpha != 0x80
                        || alpha == 0xa8 || alpha == 0xb7 || alpha == 0xb8
                : alpha >= 0x18 && alpha <= 0x40;
        if (!tile) {
            return null;
        }
        return tileColor(alpha);
    }

    /** Translucent white for a tile that the app draws as black with the given alpha. */
    private static int tileColor(int alpha) {
        int white = Math.max(0x06, Math.round(0x1a - (alpha - 0x33) * 0.186f));
        return (white << 24) | 0xffffff;
    }

    /**
     * 8.0 shades its hourly rows from 60% black at night to 0% at noon. 50% black is also used for
     * overlays and 0% is any transparent view, so for these two decide by structure after layout.
     */
    private static void trackHourlyRow(View view, int color) {
        if (applyingRowColor) {
            return;
        }
        if ((color != HALF_BLACK && color != 0) || !PatchPreferences.isDarkGreyTiles()) {
            HOURLY_ROWS.remove(view);
            return;
        }
        HOURLY_ROWS.put(view, new int[]{color, color});
        // Usually laid out by then; scanUi checks again in case the row's siblings were not.
        view.post(() -> resolveHourlyRow(view));
    }

    private static void resolveHourlyRow(View view) {
        int[] colors = HOURLY_ROWS.get(view);
        if (colors == null) {
            return;
        }
        int wanted = isHourlyRowShade(view) || isHourlyColumnShade(view)
                ? tileColor(colors[0] >>> 24) : colors[0];
        if (wanted == colors[1]) {
            return;
        }
        Integer shown = reactBackground(view);
        if ((shown == null ? 0 : shown) != colors[1]) {
            // The view was recycled for something else.
            HOURLY_ROWS.remove(view);
            return;
        }
        colors[1] = wanted;
        setReactBackground(view, wanted);
    }

    /** An hourly row is an opaque base followed by a same-sized holder: [shade, content]. */
    private static boolean isHourlyRowShade(View view) {
        if (!(view.getParent() instanceof ViewGroup)) {
            return false;
        }
        ViewGroup holder = (ViewGroup) view.getParent();
        if (!sameSize(view, holder) || holder.getChildAt(0) != view
                || !sameSize(view, holder.getChildAt(1))
                || !(holder.getParent() instanceof ViewGroup)
                || view.getHeight() >= view.getRootView().getHeight() / 4) {
            return false;
        }
        ViewGroup list = (ViewGroup) holder.getParent();
        View base = list.getChildAt(list.indexOfChild(holder) - 1);
        if (!sameSize(view, base) || base.getTop() != holder.getTop()
                || base.getLeft() != holder.getLeft()) {
            return false;
        }
        Integer baseColor = reactBackground(base);
        return baseColor != null && baseColor == BLACK;
    }

    /** The noon column of the home hourly card: transparent, between columns that are tiles. */
    private static boolean isHourlyColumnShade(View view) {
        if (!(view.getParent() instanceof ViewGroup) || view.getHeight() == 0) {
            return false;
        }
        ViewGroup card = (ViewGroup) view.getParent();
        int index = card.indexOfChild(view);
        return isTileColumnBeside(view, card.getChildAt(index - 1))
                || isTileColumnBeside(view, card.getChildAt(index + 1));
    }

    private static boolean isTileColumnBeside(View view, View other) {
        if (other == null || other.getTop() != view.getTop()
                || other.getHeight() != view.getHeight()
                || Math.abs(other.getWidth() - view.getWidth()) > 1
                || (other.getRight() != view.getLeft() && other.getLeft() != view.getRight())) {
            return false;
        }
        Integer color = reactBackground(other);
        return color != null && (color & 0xffffff) == 0xffffff && color >>> 24 != 0
                && color >>> 24 <= tileColor(0) >>> 24;
    }

    private static boolean sameSize(View view, View other) {
        return other != null && view.getWidth() > 0 && view.getHeight() > 0
                && view.getWidth() == other.getWidth() && view.getHeight() == other.getHeight();
    }

    private static Integer reactBackground(View view) {
        try {
            return (Integer) Class.forName(REACT_BACKGROUND)
                    .getMethod("getBackgroundColor", View.class).invoke(null, view);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void setReactBackground(View view, int color) {
        applyingRowColor = true;
        try {
            Class.forName(REACT_BACKGROUND)
                    .getMethod("setBackgroundColor", View.class, Integer.class)
                    .invoke(null, view, color);
        } catch (Throwable ignored) {
            // Keep the app's colour.
        } finally {
            applyingRowColor = false;
        }
    }

    /** Maps a view background: tiles first, then everything else as {@link #mapColor}. */
    private static int mapViewColor(int color) {
        Integer tile = mapTileColor(color);
        return tile != null ? tile : mapColor(color);
    }

    /** Maps a React Native background colour when True black OLED is on. */
    public static int mapColor(int color) {
        if (!trueBlackActive()) {
            return color;
        }
        int alpha = color >>> 24;
        if (alpha == 0) {
            return color;
        }
        int r = (color >> 16) & 0xff;
        int g = (color >> 8) & 0xff;
        int b = color & 0xff;
        // Keep alert and weather-status colours (red, orange, yellow, green).
        if (r > g + 28 && r > b + 28) {
            return color;
        }
        if (r > 130 && g > 90 && b < 120 && r > b + 45) {
            return color;
        }
        if (g > r + 28 && g > b + 28) {
            return color;
        }
        double luminance = 0.2126 * r + 0.7152 * g + 0.0722 * b;
        int max = Math.max(r, Math.max(g, b));
        int min = Math.min(r, Math.min(g, b));
        boolean blueish = b > r + 16 && b > g + 8;
        boolean accentBlue = b > g && g > r + 50 && b > r + 80 && luminance >= 105;
        if (!accentBlue && (luminance < 112 || (blueish && max - min > 24 && luminance < 190))) {
            return (alpha << 24);
        }
        return color;
    }

    /** Hook for BackgroundStyleApplicator.setBackgroundColor. */
    public static Integer mapBackgroundColor(View view, Integer color) {
        if (color == null || !trueBlackActive()) {
            HOURLY_ROWS.remove(view);
            return color;
        }
        trackHourlyRow(view, color);
        int mapped = mapViewColor(color);
        return mapped == color ? color : Integer.valueOf(mapped);
    }

    /** Maps linear-gradient colours for the React Native gradient view. */
    public static int[] mapGradientColors(int[] colors) {
        if (colors == null || !trueBlackActive()) {
            return colors;
        }
        int[] mapped = new int[colors.length];
        boolean changed = false;
        for (int i = 0; i < colors.length; i++) {
            mapped[i] = mapColor(colors[i]);
            changed |= mapped[i] != colors[i];
        }
        return changed ? mapped : colors;
    }

    /** Returns "dark" when True black OLED is on, otherwise null. */
    public static String forcedColorScheme(Context context) {
        return trueBlackActive() ? "dark" : null;
    }

    /** Hook for 7.18's AppCompatDelegate.getDefaultNightMode() when True black OLED is on. */
    public static int overrideNightMode(int current) {
        return trueBlackActive() ? 2 : current;
    }

    /** Hides News/Video cards from the 7.18 overview feed when Weather-only mode is on. */
    public static String filterCardType(String type) {
        if (type == null || !weatherOnlyActive()) {
            return type;
        }
        if ("NEWS".equals(type) || "VIDEO".equals(type) || "NEWS_GRID".equals(type)
                || "HORIZONTAL_SCROLL".equals(type)) {
            return "SPACE";
        }
        return type;
    }

    /** Clears a hidden-tab deep link on a cold start or new intent. */
    public static void clearHiddenDeepLink(Intent intent) {
        if (intent == null || !weatherOnlyActive()) {
            return;
        }
        if (!isHiddenDeepLink(intent)) {
            return;
        }
        intent.setData(null);
        Bundle extras = intent.getExtras();
        if (extras != null) {
            List<String> keys = new ArrayList<>(extras.keySet());
            for (String key : keys) {
                if ("NewsUrl".equals(key) || "ShareVideoUrl".equals(key)) {
                    intent.removeExtra(key);
                } else if ("RedirectScreen".equals(key)) {
                    Object value;
                    try {
                        value = extras.get(key);
                    } catch (Throwable ignored) {
                        continue;
                    }
                    if (value instanceof String && isHiddenTarget((String) value)) {
                        intent.removeExtra(key);
                    }
                }
            }
        }
    }

    /** True when a deep link targets News or Video while Weather-only mode is on. */
    public static boolean shouldBlockDeepLink(Intent intent) {
        return weatherOnlyActive() && isHiddenDeepLink(intent);
    }

    /** Resolves a React Native Promise with null, used by the telemetry no-ops. */
    public static void resolveNull(Object promise) {
        resolve(promise, null);
    }

    /** Resolves a React Native Promise with false. */
    public static void resolveFalse(Object promise) {
        resolve(promise, Boolean.FALSE);
    }

    /** Resolves a React Native Promise with an empty string. */
    public static void resolveEmptyString(Object promise) {
        resolve(promise, "");
    }

    /** Resolves a React Native Promise with integer 0, as Didomi's setupUI does. */
    public static void resolveZero(Object promise) {
        resolve(promise, Integer.valueOf(0));
    }

    /** Resolves a RevenueCat paywall Promise with the NOT_PRESENTED result. */
    public static void resolveNotPresented(Object promise) {
        resolve(promise, "NOT_PRESENTED");
    }

    /** Resolves a React Native Promise with an empty map. */
    public static void resolveEmptyMap(Object promise) {
        // React Native only accepts its own map type; anything else leaves the Promise pending.
        Object map = null;
        try {
            map = Class.forName("com.facebook.react.bridge.Arguments")
                    .getMethod("createMap").invoke(null);
        } catch (Throwable ignored) {
            // Resolve with null instead.
        }
        resolve(promise, map);
    }

    /**
     * Declines all non-essential Didomi purposes and registers a one-shot callback to do it when the
     * SDK becomes ready. Called from the privacy consent patch.
     */
    public static synchronized void declineConsent() {
        try {
            Class<?> didomiClass = Class.forName("io.didomi.sdk.Didomi");
            Object companion = didomiClass.getField("Companion").get(null);
            Object didomi = companion.getClass().getMethod("getInstance").invoke(companion);
            if (didomi == null) {
                return;
            }
            if (Boolean.TRUE.equals(didomiClass.getMethod("isReady").invoke(didomi))) {
                declineIfNoChoice(didomiClass, didomi);
                consentDeclineRequested = true;
                return;
            }
            if (consentDeclineRequested) {
                return;
            }
            consentDeclineRequested = true;
            Class<?> callable = Class.forName("io.didomi.sdk.functionalinterfaces.DidomiCallable");
            Object proxy = Proxy.newProxyInstance(
                    callable.getClassLoader(),
                    new Class<?>[]{callable},
                    (proxyObject, method, args) -> {
                        if ("call".equals(method.getName())) {
                            try {
                                if (Boolean.TRUE.equals(
                                        didomiClass.getMethod("isReady").invoke(didomi))) {
                                    declineIfNoChoice(didomiClass, didomi);
                                }
                            } catch (Throwable ignored) {
                                // Never crash the consent SDK callback.
                            }
                        }
                        return null;
                    });
            didomiClass.getMethod("onReady", callable).invoke(didomi, proxy);
        } catch (Throwable ignored) {
            // Didomi is not present in this version or is not initialized yet.
        }
    }

    private static void declineIfNoChoice(Class<?> didomiClass, Object didomi) throws Exception {
        Object hasAnyChoice = didomiClass.getMethod("getHasAnyStatus").invoke(didomi);
        if (Boolean.TRUE.equals(hasAnyChoice)) {
            return;
        }
        didomiClass.getMethod("setUserDisagreeToAll").invoke(didomi);
    }

    private static void resolve(Object promise, Object value) {
        if (promise == null) {
            return;
        }
        try {
            Class<?> type = Class.forName("com.facebook.react.bridge.Promise");
            Method method = type.getMethod("resolve", Object.class);
            method.invoke(promise, value);
        } catch (Throwable ignored) {
            // Not a React Native Promise; nothing to resolve.
        }
    }

    private static boolean hasClass(String name) {
        return findClass(name) != null;
    }

    private static Class<?> findClass(String name) {
        try {
            return Class.forName(name);
        } catch (Throwable ignored) {
            return null;
        }
    }

    // endregion

    // region Weather-only mode

    private static boolean isHiddenTarget(String value) {
        if (value == null) {
            return false;
        }
        String lower = value.toLowerCase(Locale.ROOT);
        return lower.contains("news") || lower.contains("video")
                || lower.contains("nouvelles") || lower.contains("newsfragment")
                || lower.contains("fragmentvideogallery");
    }

    private static boolean hasStringExtra(Bundle extras, String key) {
        try {
            Object value = extras.get(key);
            return value instanceof String && !((String) value).isEmpty();
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean isHiddenDeepLink(Intent intent) {
        if (intent == null) {
            return false;
        }
        String data = intent.getDataString();
        if (data != null) {
            String lower = data.toLowerCase(Locale.ROOT);
            if (lower.contains("/news") || lower.contains("/nouvelles")
                    || lower.contains("/video") || lower.contains("newsdetail")
                    || lower.contains("videoplayback") || lower.contains("fragmentvideogallery")
                    || lower.contains("newsfragment")) {
                return true;
            }
        }
        Bundle extras = intent.getExtras();
        if (extras != null) {
            Object redirect;
            try {
                redirect = extras.get("RedirectScreen");
            } catch (Throwable ignored) {
                redirect = null;
            }
            if (redirect instanceof String && isHiddenTarget((String) redirect)) {
                return true;
            }
            if (hasStringExtra(extras, "NewsUrl")
                    || hasStringExtra(extras, "ShareVideoUrl")) {
                return true;
            }
        }
        return false;
    }

    private static void applyWeatherOnly(Activity activity) {
        View nav = activity.findViewById(id(activity, "navigation_bar", "id"));
        if (nav == null) {
            return;
        }
        int newsId = id(activity, "newsFragment", "id");
        int videoId = id(activity, "fragmentVideoGallery", "id");
        int selectedId = selectedItemId(nav);
        removeMenuItem(nav, newsId);
        removeMenuItem(nav, videoId);
        if (selectedId != 0 && (selectedId == newsId || selectedId == videoId)) {
            selectFirstMenuItem(nav);
        }
    }

    private static int selectedItemId(View nav) {
        try {
            Object selected = nav.getClass().getMethod("getSelectedItemId").invoke(nav);
            return selected instanceof Integer ? (Integer) selected : 0;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private static void selectFirstMenuItem(View nav) {
        try {
            Object menu = nav.getClass().getMethod("getMenu").invoke(nav);
            if (menu instanceof android.view.Menu) {
                android.view.Menu m = (android.view.Menu) menu;
                if (m.size() > 0) {
                    int firstId = m.getItem(0).getItemId();
                    if (firstId != 0) {
                        nav.getClass().getMethod("setSelectedItemId", int.class)
                                .invoke(nav, firstId);
                    }
                }
            }
        } catch (Throwable ignored) {
            // The view is not a NavigationBarView (for example a tablet navigation rail).
        }
    }

    private static void removeMenuItem(View nav, int itemId) {
        if (itemId == 0) {
            return;
        }
        try {
            Object menu = nav.getClass().getMethod("getMenu").invoke(nav);
            if (menu instanceof android.view.Menu) {
                android.view.Menu m = (android.view.Menu) menu;
                if (m.findItem(itemId) != null) {
                    m.removeItem(itemId);
                }
            }
        } catch (Throwable ignored) {
            // The view is not a NavigationBarView (for example a tablet navigation rail).
        }
    }

    // endregion

    // region True black OLED

    private static void applyBlackWindow(Activity activity) {
        Window window = activity.getWindow();
        if (window == null) {
            return;
        }
        window.setStatusBarColor(BLACK);
        window.setNavigationBarColor(BLACK);
        View decor = window.getDecorView();
        if (decor != null) {
            decor.setBackgroundColor(BLACK);
        }
        View content = activity.findViewById(android.R.id.content);
        if (content != null) {
            content.setBackgroundColor(BLACK);
        }
    }

    private static void applyTrueBlackViews(View root) {
        if (root == null) {
            return;
        }
        if (isDynamicBackground(root)) {
            root.setBackgroundColor(BLACK);
            root.setVisibility(View.INVISIBLE);
            if (root instanceof ImageView) {
                ((ImageView) root).setImageAlpha(0);
            }
            if (root instanceof ViewGroup) {
                hideDynamicChildren((ViewGroup) root);
            }
        }
        recolorCard(root);
        Drawable background = root.getBackground();
        if (background != null) {
            Drawable mutated = background.mutate();
            recolorDrawable(mutated);
            if (mutated != background) {
                root.setBackground(mutated);
            }
        }
        if (root instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) root;
            for (int i = 0; i < group.getChildCount(); i++) {
                applyTrueBlackViews(group.getChildAt(i));
            }
        }
    }

    private static void hideDynamicChildren(ViewGroup group) {
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child instanceof ImageView) {
                ((ImageView) child).setImageAlpha(0);
            } else if (child instanceof ViewGroup) {
                hideDynamicChildren((ViewGroup) child);
            }
        }
    }

    private static void hideDynamicBackgrounds(View root) {
        if (root == null) {
            return;
        }
        String testId = testIdOf(root);
        if (testId != null && (testId.contains("dynamic-weather-background")
                || testId.contains("dynamic_weather_background"))) {
            if (IS_REACT_NATIVE && PatchPreferences.isHomeSky()) {
                showHomeSky(root);
            } else {
                blackOutDynamicBackground(root);
            }
            return;
        }
        if (root instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) root;
            for (int i = 0; i < group.getChildCount(); i++) {
                hideDynamicBackgrounds(group.getChildAt(i));
            }
        }
    }

    static boolean supportsHomeSky() {
        return IS_REACT_NATIVE;
    }

    /**
     * Keeps the sky picture on the home page, darkened and fading to black, and hides it on every
     * other page. Everything is reversible because a page's views are created one after another.
     */
    private static void showHomeSky(View sky) {
        boolean home = false;
        if (sky.getParent() instanceof ViewGroup) {
            ViewGroup page = (ViewGroup) sky.getParent();
            for (int i = 0; i < page.getChildCount() && !home; i++) {
                home = "hero-clipping-container".equals(testIdOf(page.getChildAt(i)));
            }
        }
        int visibility = home ? View.VISIBLE : View.INVISIBLE;
        if (sky.getVisibility() != visibility) {
            sky.setVisibility(visibility);
        }
        if (home && !(sky.getForeground() instanceof GradientDrawable)) {
            // Dark enough at the top for white text on a bright daytime sky; black in the lower quarter.
            sky.setForeground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                    new int[]{0x26000000, 0x4d000000, 0xb3000000, BLACK, BLACK}));
        }
    }

    private static void blackOutDynamicBackground(View root) {
        if (root == null) {
            return;
        }
        root.setBackgroundColor(BLACK);
        root.setVisibility(View.INVISIBLE);
        if (root instanceof ImageView) {
            ((ImageView) root).setImageAlpha(0);
        }
        if (root instanceof ViewGroup) {
            hideDynamicChildren((ViewGroup) root);
        }
    }

    private static boolean isDynamicBackground(View view) {
        String name = idName(view);
        if (name != null && (name.contains("dynamic_weather_background")
                || name.contains("dynamic-weather-background"))) {
            return true;
        }
        String testId = testIdOf(view);
        return testId != null && (testId.contains("dynamic-weather-background")
                || testId.contains("dynamic_weather_background"));
    }

    private static String idName(View view) {
        try {
            int id = view.getId();
            if (id == View.NO_ID) {
                return null;
            }
            return view.getResources().getResourceEntryName(id);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Recolours 7.18 CardView tiles, whose drawable is private to the CardView library. */
    private static void recolorCard(View view) {
        if (CARD_VIEW == null || !CARD_VIEW.isInstance(view)) {
            return;
        }
        try {
            Object state = CARD_VIEW.getMethod("getCardBackgroundColor").invoke(view);
            if (state instanceof ColorStateList) {
                int color = ((ColorStateList) state).getDefaultColor();
                int mapped = mapViewColor(color);
                if (mapped != color) {
                    CARD_VIEW.getMethod("setCardBackgroundColor", int.class).invoke(view, mapped);
                }
            }
        } catch (Throwable ignored) {
            // Leave the card as it is.
        }
    }

    private static void recolorDrawable(Drawable drawable) {
        if (drawable == null) {
            return;
        }
        if (drawable instanceof ColorDrawable) {
            drawable.mutate();
            ColorDrawable cd = (ColorDrawable) drawable;
            int color = cd.getColor();
            int mapped = mapColor(color);
            if (mapped != color) {
                cd.setColor(mapped);
            }
            return;
        }
        if (drawable instanceof GradientDrawable) {
            GradientDrawable gd = (GradientDrawable) drawable.mutate();
            try {
                int[] colors = gd.getColors();
                if (colors != null) {
                    int[] mapped = new int[colors.length];
                    boolean changed = false;
                    for (int i = 0; i < colors.length; i++) {
                        mapped[i] = mapColor(colors[i]);
                        changed |= mapped[i] != colors[i];
                    }
                    if (changed) {
                        gd.setColors(mapped);
                    }
                    return;
                }
            } catch (Throwable ignored) {
                // Fall through to solid colour.
            }
            try {
                ColorStateList state = gd.getColor();
                if (state != null) {
                    int color = state.getDefaultColor();
                    int mapped = mapViewColor(color);
                    if (mapped != color) {
                        gd.setColor(mapped);
                    }
                }
            } catch (Throwable ignored) {
                // A gradient or custom shape; leave it alone.
            }
            return;
        }
        if (drawable instanceof ShapeDrawable) {
            drawable.mutate();
            ShapeDrawable sd = (ShapeDrawable) drawable;
            int color = sd.getPaint().getColor();
            int mapped = mapColor(color);
            if (mapped != color) {
                sd.getPaint().setColor(mapped);
            }
            return;
        }
        if (drawable instanceof LayerDrawable) {
            LayerDrawable ld = (LayerDrawable) drawable;
            for (int i = 0; i < ld.getNumberOfLayers(); i++) {
                recolorDrawable(ld.getDrawable(i));
            }
            return;
        }
        if (drawable instanceof DrawableWrapper) {
            recolorDrawable(((DrawableWrapper) drawable).getDrawable());
        }
    }

    // endregion

    // region React Native Settings row / overlay watcher

    private static void ensureWatcher(Activity activity) {
        if (WATCHERS.containsKey(activity) || activity.getWindow() == null) {
            return;
        }
        final View decor = activity.getWindow().getDecorView();
        if (decor == null) {
            return;
        }
        // Poll instead of relying on OnGlobalLayoutListener: React Native's Fabric mount
        // path can update the screen without an Android root layout pass. The tree is
        // small (Fabric flattens views), and polling stops while the activity is paused.
        final Runnable poll = new Runnable() {
            @Override
            public void run() {
                if (WATCHERS.get(activity) != this || activity.isDestroyed()
                        || activity.isFinishing()) {
                    return;
                }
                try {
                    updateUi(activity, decor);
                } catch (Throwable ignored) {
                    // Never crash the app because of the UI helper.
                }
                decor.postDelayed(this, 180);
            }
        };
        WATCHERS.put(activity, poll);
        decor.post(poll);
    }

    private static void stopWatcher(Activity activity) {
        Runnable poll = WATCHERS.remove(activity);
        if (poll == null) {
            return;
        }
        try {
            View decor = activity.getWindow().getDecorView();
            if (decor != null) {
                decor.removeCallbacks(poll);
            }
        } catch (Throwable ignored) {
            // Window is already gone.
        }
    }

    private static final class UiTargets {
        View removeAds;
        View newsTab;
        View newsCard;
        View videoTab;
        View homeTab;
        View mapsTab;
        View notifications;
        View units;
        View overlay;
    }

    private static void updateUi(Activity activity, View decor) {
        boolean weatherOnly = weatherOnlyActive();
        boolean trueBlack = trueBlackActive();

        if (!IS_REACT_NATIVE) {
            if (trueBlack) {
                applyBlackWindow(activity);
                applyTrueBlackViews(decor);
            }
            return;
        }

        UiTargets targets = new UiTargets();
        scanUi(decor, targets, hideSubscriptionEnabled, settingsEnabled, weatherOnly);

        if (hideSubscriptionEnabled && targets.removeAds != null) {
            hideAndCollapse(targets.removeAds);
        }

        if (settingsEnabled) {
            if (weatherOnly) {
                hideFromTouch(targets.newsTab);
                hideFromTouch(targets.videoTab);
                centreVisibleTabs(targets.homeTab, targets.mapsTab);
                closeNewsGap(targets.newsCard);
                WeatherOnlyTouch.install(activity.getWindow(), targets.homeTab, targets.mapsTab);
            }

            View settingsMarker = targets.notifications != null
                    ? targets.notifications : targets.units;
            if (settingsMarker != null) {
                if (targets.overlay == null) {
                    addOverlayRow(activity, decor);
                } else if (targets.overlay.getVisibility() != View.VISIBLE) {
                    targets.overlay.setVisibility(View.VISIBLE);
                }
            } else if (targets.overlay != null && targets.overlay.getVisibility() != View.GONE) {
                targets.overlay.setVisibility(View.GONE);
            }
        }

        if (trueBlack) {
            applyBlackWindow(activity);
            hideDynamicBackgrounds(decor);
        }
    }

    private static void scanUi(View root, UiTargets targets, boolean hideSub,
                               boolean settings, boolean weatherOnly) {
        if (settings) {
            clipClosedPanel(root);
            resolveHourlyRow(root);
        }
        String testId = testIdOf(root);
        if ("hourly-sticky-header".equals(testId) && trueBlackActive()) {
            // Rows scroll under this translucent header; make it solid so their text is hidden.
            int solid = PatchPreferences.isDarkGreyTiles() ? 0xFF1F1F1F : BLACK;
            Integer shown = reactBackground(root);
            if (shown == null || shown != solid) {
                setReactBackground(root, solid);
            }
        }
        if (testId != null) {
            if (hideSub) {
                if ("settings-item-remove-ads".equals(testId)) {
                    targets.removeAds = root;
                }
                String lower = testId.toLowerCase(Locale.ROOT);
                if (lower.contains("ad-free-callout") || lower.contains("adfreecallout")
                        || lower.contains("ad-free-plus") || lower.contains("upgrade-ad-free")) {
                    hideFromTouch(root);
                }
            }
            if (settings) {
                if (weatherOnly) {
                    if (testId.startsWith("news-overview-")) {
                        // Background, title and carousel are separate views.
                        hideFromTouch(root);
                        if ("news-overview-container".equals(testId)) {
                            targets.newsCard = root;
                        }
                    } else if ("news-tab-item".equals(testId)) {
                        targets.newsTab = root;
                    } else if ("video-tab-item".equals(testId)) {
                        targets.videoTab = root;
                    } else if ("home-tab-item".equals(testId)) {
                        targets.homeTab = root;
                    } else if ("maps-tab-item".equals(testId)) {
                        targets.mapsTab = root;
                    }
                }
                if ("settings-item-notifications".equals(testId)) {
                    targets.notifications = root;
                } else if ("settings-item-units".equals(testId)) {
                    targets.units = root;
                }
            }
        }
        if (settings && PatchSettings.overlayTag().equals(root.getTag())) {
            targets.overlay = root;
        }
        if (root instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) root;
            for (int i = 0; i < group.getChildCount(); i++) {
                scanUi(group.getChildAt(i), targets, hideSub, settings, weatherOnly);
            }
        }
    }

    /**
     * Hides the sliver of the closed side panel at the left screen edge. 8.0 parks this white,
     * 280dp wide panel at minus its width; when 280dp is not a whole number of pixels, its right
     * edge covers part of the first pixel column and shows as a light line down the screen.
     */
    private static void clipClosedPanel(View view) {
        int width = view.getWidth();
        if (width == 0) {
            return;
        }
        float right = view.getLeft() + view.getTranslationX() + width;
        boolean closed = view.getTranslationX() < 0 && view.getLeft() == 0 && right <= 1f
                && view.getHeight() == view.getRootView().getHeight();
        if (closed) {
            // Trim only the edge, so nothing is missing when the panel starts to slide open.
            Rect trimmed = new Rect(0, 0, Math.max(0, width - 2), view.getHeight());
            if (!trimmed.equals(view.getClipBounds())) {
                view.setClipBounds(trimmed);
                CLIPPED_PANELS.put(view, Boolean.TRUE);
            }
        } else if (CLIPPED_PANELS.remove(view) != null) {
            view.setClipBounds(null);
        }
    }

    private static void hideAndCollapse(View row) {
        if (row.getVisibility() != View.GONE) {
            if (row.getHeight() <= 0) {
                // Keep it in layout until it has been measured, then collapse its siblings.
                if (row.getVisibility() != View.INVISIBLE) {
                    row.setVisibility(View.INVISIBLE);
                }
                return;
            }
            row.setVisibility(View.GONE);
        }
        hideFromTouch(row);
        int height = row.getHeight();
        if (height <= 0) {
            return;
        }
        int top = row.getTop();
        android.view.ViewParent parent = row.getParent();
        if (parent instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) parent;
            float shift = -height;
            // Apply an absolute shift on every pass: React Native may mount rows after the
            // first pass, and resetting to VISIBLE must be collapsed again too.
            for (int i = 0; i < group.getChildCount(); i++) {
                View child = group.getChildAt(i);
                if (child != row && child.getTop() >= top && child.getTranslationY() != shift) {
                    child.setTranslationY(shift);
                }
            }
        }
    }

    private static void hideFromTouch(View view) {
        if (view == null) {
            return;
        }
        if (view.getVisibility() != View.GONE) {
            view.setVisibility(View.GONE);
        }
        // React Native finds touch targets by position and ignores visibility, so a hidden view
        // would still be tapped. Move it off the screen as well.
        float away = view.getRootView().getHeight();
        if (view.getTranslationY() != away) {
            view.setTranslationY(away);
        }
    }

    /**
     * Moves the home cards below the hidden News card up into its place. React Native positions
     * every card itself, so hiding one leaves a hole. Runs each tick because the order of the
     * cards and their heights change.
     */
    private static void closeNewsGap(View newsCard) {
        if (newsCard == null || !(newsCard.getParent() instanceof ViewGroup)) {
            return;
        }
        ViewGroup page = (ViewGroup) newsCard.getParent();
        int bottom = newsCard.getBottom();
        int next = Integer.MAX_VALUE;
        for (int i = 0; i < page.getChildCount(); i++) {
            View card = page.getChildAt(i);
            if (card.getHeight() > 0 && card.getTop() >= bottom) {
                next = Math.min(next, card.getTop());
            }
        }
        float shift = next == Integer.MAX_VALUE ? 0 : newsCard.getTop() - next;
        for (int i = 0; i < page.getChildCount(); i++) {
            View card = page.getChildAt(i);
            String testId = testIdOf(card);
            if (testId != null && testId.startsWith("news-overview-")) {
                continue;
            }
            float wanted = card.getTop() >= bottom ? shift : 0;
            if (card.getTranslationY() != wanted
                    && (wanted != 0 || SHIFTED_CARDS.containsKey(card))) {
                card.setTranslationY(wanted);
                SHIFTED_CARDS.put(card, Boolean.TRUE);
            }
        }
    }

    /** Centres Weather and Maps in the left and right halves of the tab bar. */
    private static void centreVisibleTabs(View home, View maps) {
        if (home == null || maps == null || !(home.getParent() instanceof ViewGroup)) {
            return;
        }
        int width = ((ViewGroup) home.getParent()).getWidth();
        if (width > 0) {
            centreTab(home, width * 0.25f);
            centreTab(maps, width * 0.75f);
        }
    }

    private static void centreTab(View tab, float centre) {
        // Translate instead of resizing: the icon and label have fixed positions inside the tab,
        // and React Native restores sizes on its next layout.
        float x = centre - (tab.getLeft() + tab.getWidth() / 2f);
        if (tab.getWidth() > 0 && tab.getTranslationX() != x) {
            tab.setTranslationX(x);
        }
    }

    private static void addOverlayRow(Activity activity, View decor) {
        View content = activity.findViewById(android.R.id.content);
        if (!(content instanceof ViewGroup)) {
            return;
        }
        ViewGroup group = (ViewGroup) content;
        final View row = PatchSettings.createOverlayRow(activity);
        final int baseHeight = Math.round(56 * activity.getResources().getDisplayMetrics().density);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, baseHeight);
        params.gravity = android.view.Gravity.BOTTOM;
        group.addView(row, params);
        row.setOnApplyWindowInsetsListener((view, insets) -> {
            int bottom;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                bottom = insets.getInsets(WindowInsets.Type.systemBars()).bottom;
            } else {
                bottom = insets.getSystemWindowInsetBottom();
            }
            ViewGroup.LayoutParams lp = view.getLayoutParams();
            if (lp instanceof FrameLayout.LayoutParams) {
                FrameLayout.LayoutParams flp = (FrameLayout.LayoutParams) lp;
                if (flp.bottomMargin != bottom) {
                    flp.bottomMargin = bottom;
                    view.setLayoutParams(flp);
                }
            }
            return insets;
        });
        row.requestApplyInsets();
    }



    private static String testIdOf(View view) {
        Object tag = view.getTag();
        if (tag instanceof String) {
            return (String) tag;
        }
        try {
            int id = reactTestIdFor(view.getContext());
            if (id != 0) {
                Object value = view.getTag(id);
                if (value instanceof String) {
                    return (String) value;
                }
            }
        } catch (Throwable ignored) {
            // Not a React Native view.
        }
        return null;
    }

    private static String testIdPackage;
    private static int reactTestId;

    private static int reactTestIdFor(Context context) {
        String pkg = context.getPackageName();
        if (!pkg.equals(testIdPackage)) {
            reactTestId = context.getResources().getIdentifier("react_test_id", "id", pkg);
            testIdPackage = pkg;
        }
        return reactTestId;
    }

    private static int id(Context context, String name, String type) {
        return context.getResources().getIdentifier(name, type, context.getPackageName());
    }

    // endregion
}
