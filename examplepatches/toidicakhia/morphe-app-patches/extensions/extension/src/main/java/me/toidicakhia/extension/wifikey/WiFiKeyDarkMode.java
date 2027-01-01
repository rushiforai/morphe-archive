package me.toidicakhia.extension.wifikey;

import android.app.Activity;
import android.app.Application;
import android.content.ComponentCallbacks;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.NinePatchDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowInsetsController;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import me.toidicakhia.extension.shared.reflect.HiddenApi;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectConstructor;
import me.toidicakhia.extension.shared.reflect.ReflectField;
import me.toidicakhia.extension.shared.reflect.ReflectMethod;

/**
 * Follow-system dark mode runtime for WiFi Master.
 *
 * <p>Compose screens read their palette from two static objects in
 * {@code com.halo.wifikey.wkui.theme} ({@code WifiKeyThemeKt.a}, an AndroidX
 * Material3 {@code ColorScheme}, and {@code ExtendedColorsKt.a}). The patch
 * routes those two reads through {@link #colorScheme(Object)} and
 * {@link #extendedColors(Object)}, which return a tone-inverted palette while
 * the system is in dark mode. Native (XML) screens, custom views and dialogs
 * are recoloured by walking their view trees from an activity lifecycle
 * callback; original values are kept so switching the system back to light
 * restores the stock appearance.</p>
 */
@SuppressWarnings({"unused", "deprecation"})
public final class WiFiKeyDarkMode {

    private static final int LONG_COLOR_FIELDS_SCHEME = 48;
    private static final int LONG_COLOR_FIELDS_EXTENDED = 14;

    private static final Map<Object, Object> SCHEME_CACHE =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Object, Object> EXTENDED_CACHE =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final WeakHashMap<View, ViewState> VIEW_STATES = new WeakHashMap<>();
    private static final WeakHashMap<View, RootState> ROOTS = new WeakHashMap<>();
    private static final WeakHashMap<ViewGroup, Boolean> HIERARCHY_TRACKED = new WeakHashMap<>();
    private static final WeakHashMap<Activity, Boolean> ACTIVITIES = new WeakHashMap<>();
    private static final WeakHashMap<Activity, Integer> ORIGINAL_UI_VISIBILITY = new WeakHashMap<>();

    private static volatile boolean installed = false;
    private static volatile boolean nightMode = false;
    private static volatile int resumedCount = 0;
    private static Context appContext;
    private static Handler mainHandler;

    private WiFiKeyDarkMode() {
    }

    // ---------------------------------------------------------------------
    // Installation
    // ---------------------------------------------------------------------

    /** Injected at the start of {@code WifiApp.onCreate()}. */
    public static void install(Context context) {
        if (context == null || installed) {
            return;
        }
        WiFiKeyExtraPreferences.init(context);
        if (!WiFiKeyExtraRuntime.followSystemDarkMode()) {
            return;
        }
        try {
            appContext = context.getApplicationContext() != null
                    ? context.getApplicationContext()
                    : context;
            mainHandler = new Handler(Looper.getMainLooper());
            nightMode = computeNight(appContext);
            appContext.registerComponentCallbacks(new ComponentCallbacks() {
                @Override
                public void onConfigurationChanged(Configuration newConfig) {
                    boolean night = newConfig != null
                            && (newConfig.uiMode & Configuration.UI_MODE_NIGHT_MASK)
                                    == Configuration.UI_MODE_NIGHT_YES;
                    onNightModeChanged(night);
                }

                @Override
                public void onLowMemory() {
                }
            });
            if (appContext instanceof Application) {
                ((Application) appContext)
                        .registerActivityLifecycleCallbacks(new Lifecycle());
            }
            exemptWindowManagerGlobal();
            installed = true;
        } catch (Throwable ignored) {
        }
    }

    private static void exemptWindowManagerGlobal() {
        HiddenApi.exempt("Landroid/view/WindowManagerGlobal;");
    }

    private static boolean computeNight(Context context) {
        if (context == null) {
            return false;
        }
        try {
            int mode = context.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK;
            return mode == Configuration.UI_MODE_NIGHT_YES;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Replaces the forced MODE_NIGHT_NO constant in WifiApp.onCreate: follows
     * the system (-1) while the Extra switch is on, otherwise keeps stock (1).
     */
    public static int defaultNightMode(Context context) {
        WiFiKeyExtraPreferences.init(context);
        return WiFiKeyExtraRuntime.followSystemDarkMode() ? -1 : 1;
    }

    private static void onNightModeChanged(boolean night) {
        if (nightMode == night || !WiFiKeyExtraRuntime.followSystemDarkMode()) {
            return;
        }
        nightMode = night;
        Handler handler = mainHandler;
        Runnable update = () -> {
            if (!nightMode) {
                for (View root : new ArrayList<>(ROOTS.keySet())) {
                    restoreTree(root);
                }
                // The app recycles and re-creates views aggressively (RecyclerView
                // rows, fragments), so per-view restoration is not reliable for
                // every widget. Recreate tracked activities to rebuild the stock
                // light UI cleanly from scratch.
                for (Activity activity : new ArrayList<>(ACTIVITIES.keySet())) {
                    if (activity == null) {
                        continue;
                    }
                    try {
                        if (!activity.isFinishing() && !activity.isDestroyed()) {
                            activity.recreate();
                        }
                    } catch (Throwable ignored) {
                    }
                }
                applySystemBars();
            } else {
                for (View root : new ArrayList<>(ROOTS.keySet())) {
                    applyTree(root);
                }
                applyToAllWindows();
                applySystemBars();
            }
        };
        if (handler != null) {
            handler.post(update);
        } else {
            update.run();
        }
    }

    // ---------------------------------------------------------------------
    // Compose palette hooks
    // ---------------------------------------------------------------------

    /**
     * Called instead of reading {@code WifiKeyThemeKt.a}. Returns the stock
     * light scheme when the system is in light mode, or a tone-inverted copy
     * of it in dark mode.
     */
    public static Object colorScheme(Object light) {
        if (light == null || !nightMode || !WiFiKeyExtraRuntime.followSystemDarkMode()) {
            return light;
        }
        try {
            Object cached = SCHEME_CACHE.get(light);
            if (cached != null) {
                return cached;
            }
            Object dark = convertColorObject(light, LONG_COLOR_FIELDS_SCHEME);
            if (dark != null) {
                SCHEME_CACHE.put(light, dark);
                return dark;
            }
        } catch (Throwable ignored) {
        }
        return light;
    }

    /**
     * Called instead of reading {@code ExtendedColorsKt.a}.
     */
    public static Object extendedColors(Object light) {
        if (light == null || !nightMode || !WiFiKeyExtraRuntime.followSystemDarkMode()) {
            return light;
        }
        try {
            Object cached = EXTENDED_CACHE.get(light);
            if (cached != null) {
                return cached;
            }
            Object dark = convertColorObject(light, LONG_COLOR_FIELDS_EXTENDED);
            if (dark != null) {
                EXTENDED_CACHE.put(light, dark);
                return dark;
            }
        } catch (Throwable ignored) {
        }
        return light;
    }

    /**
     * Builds a copy of a Compose color holder by reading its obfuscated long
     * fields (a..z, A..V) and calling the matching all-long constructor.
     */
    private static Object convertColorObject(Object light, int fieldCount) throws Exception {
        Class<?> cls = light.getClass();
        ReflectConstructor constructor = null;
        for (ReflectConstructor candidate : Reflect.declaredConstructors(cls)) {
            Class<?>[] params = candidate.getParameterTypes();
            if (params.length != fieldCount) {
                continue;
            }
            boolean allLong = true;
            for (Class<?> type : params) {
                if (type != long.class) {
                    allLong = false;
                    break;
                }
            }
            if (allLong) {
                constructor = candidate;
                break;
            }
        }
        if (constructor == null) {
            return null;
        }
        Object[] args = new Object[fieldCount];
        for (int i = 0; i < fieldCount; i++) {
            ReflectField field = Reflect.declaredField(cls, longFieldName(i));
            long packed = field.getLong(light);
            int argb = (int) (packed >>> 32);
            int mapped = mapToneColor(argb);
            args[i] = ((long) mapped) << 32;
        }
        return constructor.newInstance(args);
    }

    private static String longFieldName(int index) {
        if (index < 26) {
            return String.valueOf((char) ('a' + index));
        }
        return String.valueOf((char) ('A' + (index - 26)));
    }

    // ---------------------------------------------------------------------
    // Activity lifecycle / window tracking
    // ---------------------------------------------------------------------

    private static final class Lifecycle implements Application.ActivityLifecycleCallbacks {
        @Override
        public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
            if (!WiFiKeyExtraRuntime.followSystemDarkMode() || isExtensionActivity(activity)) {
                return;
            }
            if (activity != null) {
                ACTIVITIES.put(activity, Boolean.TRUE);
            }
            refreshNight(activity);
            if (nightMode && activity != null) {
                scheduleApply(activity);
            }
        }

        @Override
        public void onActivityStarted(Activity activity) {
        }

        @Override
        public void onActivityResumed(Activity activity) {
            if (!WiFiKeyExtraRuntime.followSystemDarkMode() || isExtensionActivity(activity)) {
                return;
            }
            refreshNight(activity);
            if (activity == null) {
                return;
            }
            ACTIVITIES.put(activity, Boolean.TRUE);
            resumedCount++;
            applySystemBars(activity);
            scheduleApply(activity);
            startDialogTicker();
        }

        @Override
        public void onActivityPaused(Activity activity) {
            if (resumedCount > 0) {
                resumedCount--;
            }
        }

        @Override
        public void onActivityStopped(Activity activity) {
        }

        @Override
        public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
        }

        @Override
        public void onActivityDestroyed(Activity activity) {
            if (activity == null) {
                return;
            }
            ACTIVITIES.remove(activity);
            ORIGINAL_UI_VISIBILITY.remove(activity);
            try {
                View decor = activity.getWindow() != null
                        ? activity.getWindow().getDecorView()
                        : null;
                if (decor != null) {
                    ROOTS.remove(decor);
                    clearViewStates(decor);
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private static boolean isExtensionActivity(Activity activity) {
        return activity != null
                && activity.getClass().getName().startsWith("me.toidicakhia.extension.");
    }

    private static void refreshNight(Context context) {
        boolean night = computeNight(context);
        if (night != nightMode) {
            onNightModeChanged(night);
        }
    }

    private static void scheduleApply(Activity activity) {
        View decor;
        try {
            Window window = activity.getWindow();
            decor = window != null ? window.getDecorView() : null;
        } catch (Throwable ignored) {
            return;
        }
        if (decor == null) {
            return;
        }
        if (nightMode) {
            registerRoot(decor);
            decor.post(() -> {
                if (nightMode) {
                    applyTree(decor);
                }
            });
        }
    }

    private static final Runnable DIALOG_TICK = new Runnable() {
        @Override
        public void run() {
            try {
                if (resumedCount > 0 && nightMode) {
                    applyToPendingWindows();
                }
            } catch (Throwable ignored) {
            }
            Handler handler = mainHandler;
            if (handler != null && resumedCount > 0) {
                handler.postDelayed(this, 500L);
            }
        }
    };

    private static void startDialogTicker() {
        Handler handler = mainHandler;
        if (handler == null) {
            return;
        }
        handler.removeCallbacks(DIALOG_TICK);
        handler.postDelayed(DIALOG_TICK, 300L);
    }

    private static void registerRoot(View root) {
        if (root == null || ROOTS.containsKey(root)) {
            return;
        }
        final RootState state = new RootState();
        ROOTS.put(root, state);
        try {
            ViewTreeObserver observer = root.getViewTreeObserver();
            observer.addOnGlobalLayoutListener(() -> {
                state.pending = true;
            });
            observer.addOnScrollChangedListener(() -> {
                state.pending = true;
            });
            observer.addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
                @Override
                public boolean onPreDraw() {
                    if (state.pending && nightMode) {
                        state.pending = false;
                        applyTree(root);
                    }
                    return true;
                }
            });
        } catch (Throwable ignored) {
        }
    }

    private static final class RootState {
        boolean pending;
    }

    @SuppressWarnings("unchecked")
    private static void applyToPendingWindows() {
        try {
            Class<?> wmg = Reflect.loadClass("android.view.WindowManagerGlobal");
            Object instance = Reflect.method(wmg, "getInstance").invokeStatic();
            ReflectField viewsField = Reflect.declaredField(wmg, "mViews");
            Object raw = viewsField.get(instance);
            if (!(raw instanceof ArrayList)) {
                return;
            }
            ArrayList<View> views = new ArrayList<>((ArrayList<View>) raw);
            for (View view : views) {
                if (view == null) {
                    continue;
                }
                RootState state = ROOTS.get(view);
                if (state == null) {
                    registerRoot(view);
                    applyTree(view);
                    RootState fresh = ROOTS.get(view);
                    if (fresh != null) {
                        fresh.pending = false;
                    }
                } else if (state.pending) {
                    state.pending = false;
                    applyTree(view);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    @SuppressWarnings("unchecked")
    private static void applyToAllWindows() {
        try {
            Class<?> wmg = Reflect.loadClass("android.view.WindowManagerGlobal");
            ReflectMethod getInstance = Reflect.method(wmg, "getInstance");
            Object instance = getInstance.invokeStatic();
            ReflectField viewsField = Reflect.declaredField(wmg, "mViews");
            Object raw = viewsField.get(instance);
            if (!(raw instanceof ArrayList)) {
                return;
            }
            ArrayList<View> views = new ArrayList<>((ArrayList<View>) raw);
            for (View view : views) {
                if (view == null) {
                    continue;
                }
                if (!ROOTS.containsKey(view)) {
                    registerRoot(view);
                }
                applyTree(view);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void applySystemBars() {
        for (Activity activity : new ArrayList<>(ACTIVITIES.keySet())) {
            if (activity != null) {
                applySystemBars(activity);
            }
        }
    }

    private static void applySystemBars(Activity activity) {
        try {
            Window window = activity.getWindow();
            if (window == null) {
                return;
            }
            if (Build.VERSION.SDK_INT >= 30) {
                WindowInsetsController controller = window.getInsetsController();
                if (controller == null) {
                    return;
                }
                int flags = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                        | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                controller.setSystemBarsAppearance(nightMode ? 0 : flags, flags);
                return;
            }
            if (Build.VERSION.SDK_INT >= 23) {
                View decor = window.getDecorView();
                if (decor == null) {
                    return;
                }
                Integer original = ORIGINAL_UI_VISIBILITY.get(activity);
                if (original == null) {
                    original = decor.getSystemUiVisibility();
                    ORIGINAL_UI_VISIBILITY.put(activity, original);
                }
                int lightFlags = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                if (Build.VERSION.SDK_INT >= 26) {
                    lightFlags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                }
                int target = nightMode ? (original & ~lightFlags) : original;
                if (decor.getSystemUiVisibility() != target) {
                    decor.setSystemUiVisibility(target);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    // ---------------------------------------------------------------------
    // View tree recolouring
    // ---------------------------------------------------------------------

    private static void applyTree(View view) {
        applyTree(view, 0);
    }

    private static void applyTree(View view, int depth) {
        if (view == null || depth > 200) {
            return;
        }
        try {
            Class<?> cls = view.getClass();
            String name = cls.getName();
            if (name.startsWith("androidx.compose.")) {
                // Compose draws its own content on a canvas, but may host embedded
                // Android views (e.g. the XML tab bar, dialogs) through
                // ViewFactoryHolder children. Never recolour Compose nodes
                // themselves; just descend into any hosted children.
                if (view instanceof ViewGroup) {
                    ViewGroup composeGroup = (ViewGroup) view;
                    ensureHierarchyListener(composeGroup);
                    int composeCount = composeGroup.getChildCount();
                    for (int i = 0; i < composeCount; i++) {
                        applyTree(composeGroup.getChildAt(i), depth + 1);
                    }
                }
                return;
            }
            if (view instanceof WebView) {
                configureWebView((WebView) view);
                return;
            }
            recolorView(view);
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                if (isRecyclerLike(name)) {
                    ensureHierarchyListener(group);
                }
                int count = group.getChildCount();
                for (int i = 0; i < count; i++) {
                    applyTree(group.getChildAt(i), depth + 1);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void clearViewStates(View view) {
        if (view == null) {
            return;
        }
        try {
            VIEW_STATES.remove(view);
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                int count = group.getChildCount();
                for (int i = 0; i < count; i++) {
                    clearViewStates(group.getChildAt(i));
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void restoreTree(View view) {
        restoreTree(view, 0);
    }

    private static void restoreTree(View view, int depth) {
        if (view == null || depth > 200) {
            return;
        }
        try {
            String name = view.getClass().getName();
            if (name.startsWith("androidx.compose.")) {
                if (view instanceof ViewGroup) {
                    ViewGroup composeGroup = (ViewGroup) view;
                    int composeCount = composeGroup.getChildCount();
                    for (int i = 0; i < composeCount; i++) {
                        restoreTree(composeGroup.getChildAt(i), depth + 1);
                    }
                }
                return;
            }
            if (view instanceof WebView) {
                configureWebView((WebView) view);
                return;
            }
            ViewState state = VIEW_STATES.remove(view);
            if (state != null) {
                state.restore(view);
            }
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                int count = group.getChildCount();
                for (int i = 0; i < count; i++) {
                    restoreTree(group.getChildAt(i), depth + 1);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static boolean isRecyclerLike(String className) {
        return className.contains("RecyclerView") || className.contains("ListView");
    }

    private static void ensureHierarchyListener(ViewGroup group) {
        if (HIERARCHY_TRACKED.containsKey(group)) {
            return;
        }
        try {
            HIERARCHY_TRACKED.put(group, Boolean.TRUE);
            group.setOnHierarchyChangeListener(new ViewGroup.OnHierarchyChangeListener() {
                @Override
                public void onChildViewAdded(View parent, View child) {
                    if (nightMode) {
                        applyTree(child);
                    }
                }

                @Override
                public void onChildViewRemoved(View parent, View child) {
                }
            });
        } catch (Throwable ignored) {
        }
    }

    private static void configureWebView(WebView webView) {
        try {
            WebSettings settings = webView.getSettings();
            if (settings != null && Build.VERSION.SDK_INT >= 33) {
                settings.setAlgorithmicDarkeningAllowed(nightMode);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void recolorView(View view) {
        ViewState state = VIEW_STATES.get(view);
        if (state == null) {
            state = new ViewState();
            VIEW_STATES.put(view, state);
        }
        recolorBackground(view, state);
        if (view instanceof TextView) {
            recolorTextView((TextView) view, state);
        }
        if (view instanceof ImageView) {
            recolorImageTint((ImageView) view, state);
        }
        if (Build.VERSION.SDK_INT >= 23 && view instanceof TextView) {
            recolorCompoundTint((TextView) view, state);
        }
    }

    private static void recolorBackground(View view, ViewState state) {
        try {
            Drawable current = view.getBackground();
            if (current == null) {
                return;
            }
            if (current == state.appliedBackground) {
                return;
            }
            // The app installed a new background (recycler rebind etc.):
            // remember it as the new original before recolouring.
            state.originalBackground = current;
            state.appliedBackground = null;
            Drawable themed = recolorDrawable(current);
            if (themed != null && themed != current) {
                state.appliedBackground = themed;
                view.setBackground(themed);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void recolorTextView(TextView view, ViewState state) {
        try {
            ColorStateList current = view.getTextColors();
            if (current != null && current != state.appliedTextColors
                    && !sameColorStateList(current, state.appliedTextColors)) {
                if (state.appliedTextColors == null || !sameColorStateList(current, state.originalTextColors)) {
                    state.originalTextColors = current;
                }
                state.appliedTextColors = null;
                ColorStateList themed = mapStateList(current, true);
                if (themed != null && themed != current) {
                    view.setTextColor(themed);
                    state.appliedTextColors = view.getTextColors();
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            CharSequence text = view.getText();
            if (text instanceof Spanned && text != state.appliedSpannedText) {
                Spanned spanned = (Spanned) text;
                ForegroundColorSpan[] spans = spanned.getSpans(0, spanned.length(), ForegroundColorSpan.class);
                if (spans.length > 0) {
                    SpannableStringBuilder builder = new SpannableStringBuilder(spanned);
                    boolean changed = false;
                    for (ForegroundColorSpan span : spans) {
                        int color = span.getForegroundColor();
                        int mapped = mapForegroundColor(color);
                        if (mapped != color) {
                            int start = builder.getSpanStart(span);
                            int end = builder.getSpanEnd(span);
                            builder.removeSpan(span);
                            if (start >= 0 && end >= 0) {
                                builder.setSpan(new ForegroundColorSpan(mapped), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                            }
                            changed = true;
                        }
                    }
                    if (changed) {
                        state.originalSpannedText = spanned;
                        state.appliedSpannedText = builder;
                        view.setText(builder, android.widget.TextView.BufferType.SPANNABLE);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            int hint = view.getCurrentHintTextColor();
            if (hint != state.appliedHint && hint != 0) {
                if (hint != state.lastHintSeen) {
                    state.originalHint = hint;
                    state.lastHintSeen = hint;
                }
                int mapped = mapForegroundColor(hint);
                if (mapped != hint) {
                    state.appliedHint = mapped;
                    view.setHintTextColor(mapped);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void recolorImageTint(ImageView view, ViewState state) {
        try {
            ColorStateList tint = view.getImageTintList();
            if (tint != null && tint != state.appliedImageTint) {
                state.originalImageTint = tint;
                state.appliedImageTint = null;
                ColorStateList themed = mapStateList(tint, true);
                if (themed != null && themed != tint) {
                    state.appliedImageTint = themed;
                    view.setImageTintList(themed);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void recolorCompoundTint(TextView view, ViewState state) {
        try {
            ColorStateList tint = view.getCompoundDrawableTintList();
            if (tint != null && tint != state.appliedCompoundTint) {
                state.originalCompoundTint = tint;
                state.appliedCompoundTint = null;
                ColorStateList themed = mapStateList(tint, true);
                if (themed != null && themed != tint) {
                    state.appliedCompoundTint = themed;
                    view.setCompoundDrawableTintList(themed);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static final class ViewState {
        Drawable originalBackground;
        Drawable appliedBackground;
        ColorStateList originalTextColors;
        ColorStateList appliedTextColors;
        int originalHint;
        int lastHintSeen;
        int appliedHint;
        ColorStateList originalImageTint;
        ColorStateList appliedImageTint;
        ColorStateList originalCompoundTint;
        ColorStateList appliedCompoundTint;
        CharSequence originalSpannedText;
        CharSequence appliedSpannedText;

        void restore(View view) {
            try {
                if (originalBackground != null && view.getBackground() == appliedBackground) {
                    view.setBackground(originalBackground);
                }
            } catch (Throwable ignored) {
            }
            try {
                if (view instanceof TextView) {
                    TextView tv = (TextView) view;
                    if (originalSpannedText != null && tv.getText() == appliedSpannedText) {
                        tv.setText(originalSpannedText, android.widget.TextView.BufferType.SPANNABLE);
                    }
                    if (originalTextColors != null && sameColorStateList(tv.getTextColors(), appliedTextColors)) {
                        tv.setTextColor(originalTextColors);
                    }
                    if (appliedHint != 0) {
                        tv.setHintTextColor(originalHint);
                    }
                }
            } catch (Throwable ignored) {
            }
            try {
                if (view instanceof ImageView && originalImageTint != null) {
                    ((ImageView) view).setImageTintList(originalImageTint);
                }
            } catch (Throwable ignored) {
            }
            try {
                if (Build.VERSION.SDK_INT >= 23 && view instanceof TextView && originalCompoundTint != null) {
                    ((TextView) view).setCompoundDrawableTintList(originalCompoundTint);
                }
            } catch (Throwable ignored) {
            }
        }
    }

    // ---------------------------------------------------------------------
    // Drawables
    // ---------------------------------------------------------------------

    private static Drawable recolorDrawable(Drawable drawable) {
        if (drawable == null) {
            return null;
        }
        try {
            if (drawable instanceof ColorDrawable) {
                int color = ((ColorDrawable) drawable).getColor();
                int mapped = mapBackgroundColor(color);
                if (mapped == color) {
                    return drawable;
                }
                Drawable replacement = cloneDrawable(drawable);
                if (replacement instanceof ColorDrawable) {
                    ((ColorDrawable) replacement).setColor(mapped);
                    return replacement;
                }
                return new ColorDrawable(mapped);
            }
            if (drawable instanceof GradientDrawable && Build.VERSION.SDK_INT >= 24) {
                return recolorGradient((GradientDrawable) drawable);
            }
            if (drawable instanceof BitmapDrawable
                    || (drawable instanceof NinePatchDrawable && Build.VERSION.SDK_INT >= 28)) {
                return recolorBitmapBackground(drawable);
            }
            return recolorBitmapBackground(drawable);
        } catch (Throwable ignored) {
        }
        return drawable;
    }

    private static Drawable recolorGradient(GradientDrawable gradient) {
        int[] colors = gradient.getColors();
        if (colors != null && colors.length > 0) {
            int[] mapped = new int[colors.length];
            boolean changed = false;
            for (int i = 0; i < colors.length; i++) {
                mapped[i] = mapBackgroundColor(colors[i]);
                if (mapped[i] != colors[i]) {
                    changed = true;
                }
            }
            if (!changed) {
                return gradient;
            }
            Drawable clone = cloneDrawable(gradient);
            if (clone instanceof GradientDrawable) {
                try {
                    ((GradientDrawable) clone).setColors(mapped);
                    return clone;
                } catch (Throwable ignored) {
                }
            }
            return gradient;
        }
        ColorStateList solid = gradient.getColor();
        if (solid != null) {
            int color = solid.getDefaultColor();
            int mapped = mapBackgroundColor(color);
            if (mapped == color) {
                return gradient;
            }
            Drawable clone = cloneDrawable(gradient);
            if (clone instanceof GradientDrawable) {
                try {
                    ((GradientDrawable) clone).setColor(mapped);
                    return clone;
                } catch (Throwable ignored) {
                }
            }
        }
        return gradient;
    }

    private static Drawable recolorBitmapBackground(Drawable drawable) {
        Bitmap bitmap = null;
        try {
            if (drawable instanceof BitmapDrawable) {
                bitmap = ((BitmapDrawable) drawable).getBitmap();
            } else if (drawable instanceof NinePatchDrawable) {
                try {
                    ReflectMethod getBitmap = Reflect.findMethod(drawable.getClass(), "getBitmap");
                    if (getBitmap != null) {
                        Object value = getBitmap.invoke(drawable);
                        if (value instanceof Bitmap) {
                            bitmap = (Bitmap) value;
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
        } catch (Throwable ignored) {
        }
        if (bitmap != null) {
            int avg = averageColor(bitmap);
            if (Color.alpha(avg) >= 8) {
                float[] hsl = toHsl(avg);
                if (hsl[2] >= 0.55f) {
                    int tint = mapBackgroundColor(avg | 0xFF000000);
                    Drawable clone = cloneDrawable(drawable);
                    if (clone != null && clone != drawable) {
                        try {
                            clone.setColorFilter(new PorterDuffColorFilter(tint, PorterDuff.Mode.MULTIPLY));
                            return clone;
                        } catch (Throwable ignored) {
                        }
                    }
                }
            }
            return drawable;
        }
        // Unknown/custom drawable (layer-list, selector, vector, shape): sample
        // its rendered pixels and darken it with a multiply tint if it is light.
        int avg = averageDrawableColor(drawable);
        if (Color.alpha(avg) >= 8) {
            float[] hsl = toHsl(avg);
            if (hsl[2] >= 0.55f) {
                int tint = mapBackgroundColor(avg | 0xFF000000);
                if (tint != (avg | 0xFF000000)) {
                    Drawable clone = cloneDrawable(drawable);
                    if (clone != null && clone != drawable) {
                        try {
                            clone.setColorFilter(new PorterDuffColorFilter(tint, PorterDuff.Mode.MULTIPLY));
                            return clone;
                        } catch (Throwable ignored) {
                        }
                    }
                }
            }
        }
        return drawable;
    }

    private static int averageDrawableColor(Drawable drawable) {
        try {
            int width = drawable.getIntrinsicWidth();
            int height = drawable.getIntrinsicHeight();
            if (width <= 0) {
                width = 64;
            }
            if (height <= 0) {
                height = 64;
            }
            float scale = Math.min(1f, 64f / Math.max(width, height));
            int w = Math.max(1, Math.round(width * scale));
            int h = Math.max(1, Math.round(height * scale));
            android.graphics.Rect oldBounds = drawable.copyBounds();
            Bitmap bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmap);
            drawable.setBounds(0, 0, w, h);
            drawable.draw(canvas);
            drawable.setBounds(oldBounds);
            int avg = averageColor(bitmap);
            bitmap.recycle();
            return avg;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private static Drawable cloneDrawable(Drawable drawable) {
        try {
            Drawable.ConstantState state = drawable.getConstantState();
            if (state != null) {
                return state.newDrawable().mutate();
            }
        } catch (Throwable ignored) {
        }
        return drawable;
    }

    private static int averageColor(Bitmap bitmap) {
        try {
            int width = bitmap.getWidth();
            int height = bitmap.getHeight();
            if (width <= 0 || height <= 0) {
                return 0;
            }
            long r = 0, g = 0, b = 0, a = 0;
            int samples = 0;
            int stepX = Math.max(1, width / 8);
            int stepY = Math.max(1, height / 8);
            for (int y = 0; y < height; y += stepY) {
                for (int x = 0; x < width; x += stepX) {
                    int pixel = bitmap.getPixel(x, y);
                    a += Color.alpha(pixel);
                    r += Color.red(pixel);
                    g += Color.green(pixel);
                    b += Color.blue(pixel);
                    samples++;
                }
            }
            if (samples == 0) {
                return 0;
            }
            return Color.argb((int) (a / samples), (int) (r / samples),
                    (int) (g / samples), (int) (b / samples));
        } catch (Throwable ignored) {
            return 0;
        }
    }

    // ---------------------------------------------------------------------
    // Colour state lists
    // ---------------------------------------------------------------------

    private static ColorStateList mapStateList(ColorStateList source, boolean foreground) {
        try {
            int[][] states = null;
            try {
                ReflectMethod getStates = Reflect.findMethod(ColorStateList.class, "getStates");
                if (getStates != null) {
                    states = (int[][]) getStates.invoke(source);
                }
            } catch (Throwable ignored) {
            }
            if (states != null && states.length > 0) {
                int defaultColor = source.getDefaultColor();
                int[] colors = new int[states.length];
                boolean changed = false;
                for (int i = 0; i < states.length; i++) {
                    int color = colorForSpec(source, states, i, defaultColor);
                    int mapped = foreground ? mapForegroundColor(color) : mapBackgroundColor(color);
                    colors[i] = mapped;
                    if (mapped != color) {
                        changed = true;
                    }
                }
                if (!changed) {
                    return source;
                }
                return new ColorStateList(states, colors);
            }
            int defaultColor = source.getDefaultColor();
            int mapped = foreground ? mapForegroundColor(defaultColor) : mapBackgroundColor(defaultColor);
            return mapped == defaultColor ? source : ColorStateList.valueOf(mapped);
        } catch (Throwable ignored) {
            return source;
        }
    }

    /**
     * Returns the colour of item [specIndex] by asking ColorStateList for the
     * colour under a witness state that matches that item and none of the
     * earlier ones. Passing the item's own spec would not work because
     * ColorStateList matches a selector spec against the given state as
     * conditions.
     */
    private static int colorForSpec(ColorStateList list, int[][] specs, int specIndex, int defaultColor) {
        int[] witness = new int[0];
        boolean reachable = true;
        int[] target = specs[specIndex];
        for (int j = 0; j < specIndex && reachable; j++) {
            if (matchesSpec(specs[j], witness)) {
                int blocker = 0;
                for (int condition : specs[j]) {
                    if (condition < 0 && !contains(target, Math.abs(condition))) {
                        blocker = Math.abs(condition);
                        break;
                    }
                }
                if (blocker == 0) {
                    reachable = false;
                } else {
                    int[] next = new int[witness.length + 1];
                    System.arraycopy(witness, 0, next, 0, witness.length);
                    next[witness.length] = blocker;
                    witness = next;
                }
            }
        }
        if (reachable && !matchesSpec(target, witness)) {
            // Only positive conditions must be present in the witness; negative
            // conditions are satisfied by keeping their flag absent (blockers
            // are chosen so they never introduce a flag mentioned by target).
            int positiveCount = 0;
            for (int condition : target) {
                if (condition > 0) {
                    positiveCount++;
                }
            }
            int[] next = new int[witness.length + positiveCount];
            System.arraycopy(witness, 0, next, 0, witness.length);
            int offset = witness.length;
            for (int condition : target) {
                if (condition > 0) {
                    next[offset++] = condition;
                }
            }
            witness = next;
        }
        if (!reachable) {
            return defaultColor;
        }
        return list.getColorForState(witness, defaultColor);
    }

    private static boolean matchesSpec(int[] spec, int[] state) {
        for (int condition : spec) {
            int flag = Math.abs(condition);
            boolean has = contains(state, flag);
            if (condition > 0 && !has) {
                return false;
            }
            if (condition < 0 && has) {
                return false;
            }
        }
        return true;
    }

    private static boolean contains(int[] values, int flag) {
        for (int value : values) {
            if (Math.abs(value) == flag) {
                return true;
            }
        }
        return false;
    }

    private static boolean sameColorStateList(ColorStateList a, ColorStateList b) {
        if (a == b) {
            return true;
        }
        if (a == null || b == null) {
            return false;
        }
        try {
            if (a.getDefaultColor() != b.getDefaultColor()) {
                return false;
            }
            int[][] statesA = null;
            int[][] statesB = null;
            try {
                ReflectMethod getStates = Reflect.findMethod(ColorStateList.class, "getStates");
                if (getStates != null) {
                    statesA = (int[][]) getStates.invoke(a);
                    statesB = (int[][]) getStates.invoke(b);
                }
            } catch (Throwable ignored) {
            }
            if (statesA == null || statesB == null || statesA.length != statesB.length) {
                return statesA == statesB;
            }
            for (int i = 0; i < statesA.length; i++) {
                if (statesA[i].length != statesB[i].length) {
                    return false;
                }
                for (int j = 0; j < statesA[i].length; j++) {
                    if (statesA[i][j] != statesB[i][j]) {
                        return false;
                    }
                }
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    // ---------------------------------------------------------------------
    // Colour math
    // ---------------------------------------------------------------------

    /** Tone inversion used for the Compose Material3 palette. */
    static int mapToneColor(int argb) {
        int alpha = (argb >>> 24) & 0xFF;
        if (alpha < 8) {
            return argb;
        }
        float[] hsl = toHsl(argb);
        float h = hsl[0];
        float s = hsl[1];
        float l = hsl[2];
        float nl;
        if (l >= 0.94f) {
            nl = 0.085f + (l - 0.94f) * 0.75f;
        } else if (l >= 0.82f) {
            nl = 0.10f + (0.94f - l) * 0.30f;
        } else if (l >= 0.60f) {
            nl = 0.16f + (0.82f - l) * 0.55f;
        } else if (l >= 0.38f) {
            nl = 0.42f + (0.60f - l) * 1.60f;
        } else if (l >= 0.20f) {
            nl = 0.74f + (0.38f - l) * 1.00f;
        } else {
            nl = 0.90f + (0.20f - l) * 0.35f;
        }
        nl = clamp(nl, 0.05f, 0.96f);
        return fromHsl(h, s, nl, alpha);
    }

    /** Background mapping for native views (only light colours change). */
    static int mapBackgroundColor(int argb) {
        int alpha = (argb >>> 24) & 0xFF;
        if (alpha < 8) {
            return argb;
        }
        float[] hsl = toHsl(argb);
        float h = hsl[0];
        float s = hsl[1];
        float l = hsl[2];
        if (l < 0.45f) {
            return argb;
        }
        float nl = l;
        if (s >= 0.30f) {
            if (l >= 0.78f) {
                nl = 0.22f + (1.0f - l) * 0.35f;
                s *= 0.72f;
            } else if (l >= 0.55f) {
                nl = 0.26f + (1.0f - l) * 0.45f;
                s *= 0.90f;
            } else {
                return argb;
            }
        } else {
            if (l >= 0.99f) {
                nl = 0.125f;
            } else if (l >= 0.90f) {
                nl = 0.08f + (1.0f - l) * 0.60f;
            } else if (l >= 0.75f) {
                nl = 0.16f + (0.90f - l) * 0.35f;
            } else if (l >= 0.55f) {
                nl = 0.22f + (0.75f - l) * 0.50f;
            } else {
                nl = 0.34f + (0.55f - l) * 0.20f;
            }
        }
        return fromHsl(h, s, clamp(nl, 0.03f, 0.45f), alpha);
    }

    /** Foreground mapping for native views (dark text becomes light). */
    static int mapForegroundColor(int argb) {
        int alpha = (argb >>> 24) & 0xFF;
        if (alpha < 8) {
            return argb;
        }
        float[] hsl = toHsl(argb);
        float h = hsl[0];
        float s = hsl[1];
        float l = hsl[2];
        if (l >= 0.62f) {
            return argb;
        }
        float nl;
        if (s < 0.30f) {
            nl = 0.86f - l * 0.18f;
        } else {
            nl = Math.min(0.82f, Math.max(0.62f, l + 0.24f));
        }
        return fromHsl(h, s, clamp(nl, 0.0f, 0.95f), alpha);
    }

    private static float clamp(float value, float min, float max) {
        return value < min ? min : (value > max ? max : value);
    }

    private static float[] toHsl(int argb) {
        float r = Color.red(argb) / 255f;
        float g = Color.green(argb) / 255f;
        float b = Color.blue(argb) / 255f;
        float max = Math.max(r, Math.max(g, b));
        float min = Math.min(r, Math.min(g, b));
        float l = (max + min) / 2f;
        float h = 0f;
        float s = 0f;
        if (max != min) {
            float d = max - min;
            s = l > 0.5f ? d / (2f - max - min) : d / (max + min);
            if (max == r) {
                h = (g - b) / d + (g < b ? 6f : 0f);
            } else if (max == g) {
                h = (b - r) / d + 2f;
            } else {
                h = (r - g) / d + 4f;
            }
            h *= 60f;
        }
        return new float[]{h, s, l};
    }

    private static int fromHsl(float h, float s, float l, int alpha) {
        float c = (1f - Math.abs(2f * l - 1f)) * s;
        float hp = ((h % 360f) + 360f) % 360f / 60f;
        float x = c * (1f - Math.abs(hp % 2f - 1f));
        float r1, g1, b1;
        if (hp < 1f) {
            r1 = c;
            g1 = x;
            b1 = 0f;
        } else if (hp < 2f) {
            r1 = x;
            g1 = c;
            b1 = 0f;
        } else if (hp < 3f) {
            r1 = 0f;
            g1 = c;
            b1 = x;
        } else if (hp < 4f) {
            r1 = 0f;
            g1 = x;
            b1 = c;
        } else if (hp < 5f) {
            r1 = x;
            g1 = 0f;
            b1 = c;
        } else {
            r1 = c;
            g1 = 0f;
            b1 = x;
        }
        float m = l - c / 2f;
        int r = Math.round(clamp(r1 + m, 0f, 1f) * 255f);
        int g = Math.round(clamp(g1 + m, 0f, 1f) * 255f);
        int b = Math.round(clamp(b1 + m, 0f, 1f) * 255f);
        return Color.argb(alpha, r, g, b);
    }
}
