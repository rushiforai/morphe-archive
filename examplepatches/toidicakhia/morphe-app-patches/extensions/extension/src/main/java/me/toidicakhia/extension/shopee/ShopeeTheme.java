/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.shopee;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.Application;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.content.res.ColorStateList;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.DrawableWrapper;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Icon;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.ShapeDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.BackgroundColorSpan;
import android.text.style.ForegroundColorSpan;
import android.webkit.WebView;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Switch;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Runtime dark / AMOLED theme for Shopee native surfaces.
 *
 * <p>The patch registers this once from {@code ShopeeApplication_.onCreate()}. It installs an
 * Activity lifecycle callback and recolours each Activity's view tree before draw, without
 * hooking any Shopee-internal classes. WebViews, bitmaps and remote images are left untouched;
 * native backgrounds, cards, text, hints and system bars are mapped by
 * {@link ShopeeThemeColors}. The active mode is stored in private SharedPreferences and can be
 * changed from the launcher shortcut that opens {@link ShopeeThemeActivity}.</p>
 */
@SuppressWarnings({"unused", "deprecation"})
public final class ShopeeTheme implements Application.ActivityLifecycleCallbacks {
    private static final String SHORTCUT_ID = "shopee_theme";
    private static final int MAX_TREE_DEPTH = 128;
    private static final long BAR_REAPPLY_INTERVAL_MS = 500L;

    private static final WeakHashMap<Activity, Integer> APPLIED_MODES = new WeakHashMap<>();
    private static final WeakHashMap<Activity, ThemeSession> SESSIONS = new WeakHashMap<>();
    private static final WeakHashMap<View, Boolean> ATTACHED_DIALOG_DECORS = new WeakHashMap<>();
    private static final WeakHashMap<Dialog, Boolean> SCHEDULED_DIALOGS = new WeakHashMap<>();
    private static final Map<Class<?>, Object> CUSTOM_BACKGROUND_BINDINGS = new ConcurrentHashMap<>();
    private static final Map<Class<?>, Object> VIEW_BASE_BINDINGS = new ConcurrentHashMap<>();
    private static final Map<Class<?>, Object> COLOR_DRAWABLE_BINDINGS = new ConcurrentHashMap<>();
    private static final Object NO_BINDING = new Object();

    private static ShopeeTheme instance;
    private static Context appContext;
    private static volatile int currentMode = -1;

    private ShopeeTheme() {
    }

    public static boolean isSupportedPackage(String packageName) {
        return ShopeeFarmPolicy.PACKAGE_NAME.equals(packageName)
                || ShopeeFarmPolicy.PACKAGE_NAME_PH.equals(packageName);
    }

    /**
     * Entry point injected into {@code ShopeeApplication_.onCreate()}.
     */
    public static void install(Context context) {
        if (context == null) {
            return;
        }
        try {
            if (!isSupportedPackage(context.getPackageName()) || !isMainProcess(context)) {
                return;
            }
            if (instance != null) {
                return;
            }
            final Context app = context.getApplicationContext() != null
                    ? context.getApplicationContext()
                    : context;
            if (!(app instanceof Application)) {
                return;
            }
            appContext = app;
            currentMode = readStoredMode(app);
            instance = new ShopeeTheme();
            ((Application) app).registerActivityLifecycleCallbacks(instance);
            registerShortcut(app);
        } catch (Throwable ignored) {
        }
    }

    public static int getMode(Context context) {
        if (context == null) {
            return currentMode >= 0 ? currentMode : ShopeeThemeColors.MODE_DARK;
        }
        try {
            int mode = readStoredMode(context);
            currentMode = mode;
            return mode;
        } catch (Throwable ignored) {
            return currentMode >= 0 ? currentMode : ShopeeThemeColors.MODE_DARK;
        }
    }

    public static void setMode(Context context, int mode) {
        int normalized = ShopeeThemeColors.normalizeMode(mode);
        currentMode = normalized;
        if (context == null) {
            return;
        }
        try {
            prefs(context).edit()
                    .putString(ShopeeThemeColors.KEY_MODE, ShopeeThemeColors.modeKey(normalized))
                    .apply();
        } catch (Throwable ignored) {
        }
    }

    private static int readStoredMode(Context context) {
        SharedPreferences prefs = prefs(context);
        String raw = prefs.getString(ShopeeThemeColors.KEY_MODE, ShopeeThemeColors.MODE_KEY_DARK);
        return ShopeeThemeColors.parseMode(raw);
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(ShopeeThemeColors.PREF_NAME, Context.MODE_PRIVATE);
    }

    private static boolean isMainProcess(Context context) {
        try {
            String processName = currentProcessName(context);
            return processName != null && processName.equals(context.getPackageName());
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static String currentProcessName(Context context) {
        if (Build.VERSION.SDK_INT >= 28) {
            return Application.getProcessName();
        }
        ActivityManager manager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        if (manager == null) {
            return null;
        }
        int myPid = Process.myPid();
        for (ActivityManager.RunningAppProcessInfo info : manager.getRunningAppProcesses()) {
            if (info != null && info.pid == myPid) {
                return info.processName;
            }
        }
        return null;
    }

    /**
     * Attaches a pre-draw theming hook to a Dialog window. Injected into the constructors of
     * app Dialog subclasses because dialogs own a separate window outside the Activity decor tree.
     */
    public static void attachDialog(Dialog dialog) {
        if (dialog == null) {
            return;
        }
        synchronized (SCHEDULED_DIALOGS) {
            if (SCHEDULED_DIALOGS.containsKey(dialog)) {
                return;
            }
            SCHEDULED_DIALOGS.put(dialog, Boolean.TRUE);
        }
        try {
            new Handler(Looper.getMainLooper()).post(() -> installDialog(dialog));
        } catch (Throwable ignored) {
        }
    }

    private static void installDialog(Dialog dialog) {
        try {
            final Context context = dialog.getContext();
            if (context == null || !isSupportedPackage(context.getPackageName())) {
                return;
            }
            Window window = dialog.getWindow();
            if (window == null) {
                return;
            }
            final View decor = window.getDecorView();
            if (decor == null) {
                return;
            }
            synchronized (ATTACHED_DIALOG_DECORS) {
                if (ATTACHED_DIALOG_DECORS.containsKey(decor)) {
                    return;
                }
                ATTACHED_DIALOG_DECORS.put(decor, Boolean.TRUE);
            }
            final WeakReference<Context> contextRef = new WeakReference<>(context);
            final WeakReference<Window> windowRef = new WeakReference<>(window);
            final WeakReference<View> decorRef = new WeakReference<>(decor);
            ViewTreeObserver.OnPreDrawListener listener = new ViewTreeObserver.OnPreDrawListener() {
                @Override
                public boolean onPreDraw() {
                    try {
                        Context currentContext = contextRef.get();
                        Window currentWindow = windowRef.get();
                        View currentDecor = decorRef.get();
                        if (currentContext == null || currentWindow == null || currentDecor == null) {
                            return true;
                        }
                        int mode = currentMode >= 0 ? currentMode : getMode(currentContext);
                        if (!ShopeeThemeColors.isActive(mode)) {
                            return true;
                        }
                        applyDialogChrome(currentWindow, currentDecor, mode);
                        themeTree(currentDecor, mode);
                    } catch (Throwable ignored) {
                    }
                    return true;
                }
            };
            try {
                ViewTreeObserver observer = decor.getViewTreeObserver();
                if (observer.isAlive()) {
                    observer.addOnPreDrawListener(listener);
                }
            } catch (Throwable ignored) {
            }
            int mode = getMode(context);
            if (ShopeeThemeColors.isActive(mode)) {
                applyDialogChrome(window, decor, mode);
                themeTree(decor, mode);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void registerShortcut(Context app) {
        if (Build.VERSION.SDK_INT < 25) {
            return;
        }
        new Handler(Looper.getMainLooper()).post(() -> {
            try {
                ShortcutManager shortcuts = app.getSystemService(ShortcutManager.class);
                if (shortcuts == null) {
                    return;
                }
                Intent intent = new Intent(app, ShopeeThemeActivity.class)
                        .setAction(Intent.ACTION_VIEW);
                ShortcutInfo.Builder builder = new ShortcutInfo.Builder(app, SHORTCUT_ID)
                        .setShortLabel("Shopee Theme")
                        .setLongLabel("Shopee dark mode / AMOLED")
                        .setIntent(intent);
                int icon = app.getApplicationInfo().icon;
                if (icon != 0) {
                    builder.setIcon(Icon.createWithResource(app, icon));
                }
                shortcuts.addDynamicShortcuts(Collections.singletonList(builder.build()));
            } catch (Throwable ignored) {
            }
        });
    }

    @Override
    public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
        if (activity == null || activity instanceof ShopeeThemeActivity) {
            return;
        }
        try {
            int mode = getMode(activity);
            APPLIED_MODES.put(activity, mode);
            if (ShopeeThemeColors.isActive(mode)) {
                attach(activity, mode);
            }
        } catch (Throwable ignored) {
        }
    }

    @Override
    public void onActivityStarted(Activity activity) {
    }

    @Override
    public void onActivityResumed(Activity activity) {
        if (activity == null || activity instanceof ShopeeThemeActivity) {
            return;
        }
        try {
            int mode = getMode(activity);
            Integer applied = APPLIED_MODES.get(activity);
            if (applied == null) {
                APPLIED_MODES.put(activity, mode);
                if (ShopeeThemeColors.isActive(mode)) {
                    attach(activity, mode);
                }
            } else if (applied != mode) {
                APPLIED_MODES.put(activity, mode);
                recreateSoon(activity);
                return;
            }
            if (ShopeeThemeColors.isActive(mode)) {
                attach(activity, mode);
                applyWindowChrome(activity, mode, true);
                themeTreeSafe(activity, mode);
            }
        } catch (Throwable ignored) {
        }
    }

    @Override
    public void onActivityPaused(Activity activity) {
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
        APPLIED_MODES.remove(activity);
        ThemeSession session = SESSIONS.remove(activity);
        if (session == null) {
            return;
        }
        View decor = session.decorRef.get();
        if (decor == null) {
            return;
        }
        try {
            ViewTreeObserver observer = decor.getViewTreeObserver();
            if (observer.isAlive()) {
                observer.removeOnPreDrawListener(session.listener);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void recreateSoon(Activity activity) {
        try {
            if (activity.isFinishing()) {
                return;
            }
            if (Build.VERSION.SDK_INT >= 17 && activity.isDestroyed()) {
                return;
            }
            Window window = activity.getWindow();
            View decor = window != null ? window.getDecorView() : null;
            if (decor != null) {
                decor.post(() -> {
                    try {
                        if (!activity.isFinishing()) {
                            activity.recreate();
                        }
                    } catch (Throwable ignored) {
                    }
                });
            } else {
                activity.recreate();
            }
        } catch (Throwable ignored) {
        }
    }

    private static void attach(Activity activity, int mode) {
        if (activity == null || SESSIONS.containsKey(activity)) {
            return;
        }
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

        final WeakReference<Activity> activityRef = new WeakReference<>(activity);
        final WeakReference<View> decorRef = new WeakReference<>(decor);
        final int sessionMode = mode;
        ViewTreeObserver.OnPreDrawListener listener = new ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                Activity current = activityRef.get();
                View currentDecor = decorRef.get();
                if (current == null || currentDecor == null) {
                    return true;
                }
                try {
                    if (current.isFinishing()) {
                        return true;
                    }
                    long now = System.currentTimeMillis();
                    ThemeSession session = SESSIONS.get(current);
                    if (session != null && now - session.lastBarApply >= BAR_REAPPLY_INTERVAL_MS) {
                        session.lastBarApply = now;
                        applyWindowChrome(current, sessionMode, false);
                    }
                    setLightSystemBars(current.getWindow(), currentDecor, false);
                    themeTree(currentDecor, sessionMode);
                } catch (Throwable ignored) {
                }
                return true;
            }
        };
        try {
            ViewTreeObserver observer = decor.getViewTreeObserver();
            if (observer.isAlive()) {
                observer.addOnPreDrawListener(listener);
            }
        } catch (Throwable ignored) {
        }
        ThemeSession session = new ThemeSession(decor, listener);
        SESSIONS.put(activity, session);
        applyWindowChrome(activity, mode, true);
        themeTreeSafe(activity, mode);
    }

    private static void themeTreeSafe(Activity activity, int mode) {
        try {
            Window window = activity.getWindow();
            View decor = window != null ? window.getDecorView() : null;
            if (decor != null) {
                themeTree(decor, mode);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void applyWindowChrome(Activity activity, int mode, boolean forceBackground) {
        Window window = null;
        try {
            window = activity.getWindow();
        } catch (Throwable ignored) {
        }
        if (window == null) {
            return;
        }
        int surface = ShopeeThemeColors.surfaceColor(mode);
        try {
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        } catch (Throwable ignored) {
        }
        try {
            if (forceBackground) {
                window.setBackgroundDrawable(new ColorDrawable(surface));
            }
        } catch (Throwable ignored) {
        }
        try {
            if (window.getStatusBarColor() != surface) {
                window.setStatusBarColor(surface);
            }
        } catch (Throwable ignored) {
        }
        try {
            if (window.getNavigationBarColor() != surface) {
                window.setNavigationBarColor(surface);
            }
        } catch (Throwable ignored) {
        }
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                window.setNavigationBarContrastEnforced(false);
            }
        } catch (Throwable ignored) {
        }
        View decor = null;
        try {
            decor = window.getDecorView();
        } catch (Throwable ignored) {
        }
        if (decor != null) {
            try {
                Drawable background = decor.getBackground();
                if (!(background instanceof ColorDrawable)
                        || ((ColorDrawable) background).getColor() != surface) {
                    decor.setBackgroundColor(surface);
                }
            } catch (Throwable ignored) {
            }
            setLightSystemBars(window, decor, false);
        }
    }

    private static void applyDialogChrome(Window window, View decor, int mode) {
        if (window == null || decor == null) {
            return;
        }
        try {
            Drawable decorBackground = decor.getBackground();
            if (decorBackground != null) {
                Drawable themed = themeDrawable(decorBackground, mode, 0);
                if (themed != decorBackground) {
                    decor.setBackground(themed);
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            int surface = ShopeeThemeColors.surfaceColor(mode);
            if (window.getStatusBarColor() != surface) {
                window.setStatusBarColor(surface);
            }
            if (window.getNavigationBarColor() != surface) {
                window.setNavigationBarColor(surface);
            }
        } catch (Throwable ignored) {
        }
        setLightSystemBars(window, decor, false);
    }

    private static void setLightSystemBars(Window window, View decor, boolean light) {
        try {
            if (Build.VERSION.SDK_INT >= 30 && window != null) {
                WindowInsetsController controller = window.getInsetsController();
                if (controller != null) {
                    int mask = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                            | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                    int target = light ? mask : 0;
                    if ((controller.getSystemBarsAppearance() & mask) != target) {
                        controller.setSystemBarsAppearance(target, mask);
                    }
                }
            }
            if (decor != null) {
                int mask = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                if (Build.VERSION.SDK_INT >= 26) {
                    mask |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                }
                int flags = decor.getSystemUiVisibility();
                int target = light ? (flags | mask) : (flags & ~mask);
                if (target != flags) {
                    decor.setSystemUiVisibility(target);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void themeTree(View root, int mode) {
        if (root == null || !ShopeeThemeColors.isActive(mode)) {
            return;
        }
        themeView(root, mode, 0);
    }

    private static void themeView(View view, int mode, int depth) {
        if (view == null || depth > MAX_TREE_DEPTH) {
            return;
        }
        if (view instanceof WebView) {
            return;
        }
        try {
            if (view.getVisibility() == View.GONE) {
                return;
            }
        } catch (Throwable ignored) {
        }

        themeDrawableBackground(view, mode);
        themeCustomViewBackground(view, mode);
        try {
            ColorStateList backgroundTint = view.getBackgroundTintList();
            if (backgroundTint != null) {
                ColorStateList mapped = mapStateList(backgroundTint, mode, false);
                if (mapped != backgroundTint) {
                    view.setBackgroundTintList(mapped);
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            Drawable foreground = view.getForeground();
            if (foreground != null) {
                Drawable themed = themeDrawable(foreground, mode, 0);
                if (themed != foreground) {
                    view.setForeground(themed);
                }
            }
            if (Build.VERSION.SDK_INT >= 23) {
                ColorStateList foregroundTint = view.getForegroundTintList();
                if (foregroundTint != null) {
                    ColorStateList mapped = mapStateList(foregroundTint, mode, false);
                    if (mapped != foregroundTint) {
                        view.setForegroundTintList(mapped);
                    }
                }
            }
        } catch (Throwable ignored) {
        }

        if (view instanceof TextView) {
            themeTextView((TextView) view, mode);
        }
        if (view instanceof ImageView) {
            themeImageView((ImageView) view, mode);
        }
        if (view instanceof CompoundButton) {
            themeCompoundButton((CompoundButton) view, mode);
        }
        if (view instanceof Switch && Build.VERSION.SDK_INT >= 23) {
            themeSwitch((Switch) view, mode);
        }
        if (view instanceof ProgressBar) {
            themeProgressBar((ProgressBar) view, mode);
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            int count = group.getChildCount();
            for (int i = 0; i < count; i++) {
                themeView(group.getChildAt(i), mode, depth + 1);
            }
        }
    }

    private static void themeDrawableBackground(View view, int mode) {
        try {
            Drawable background = view.getBackground();
            if (background == null) {
                return;
            }
            Drawable themed = themeDrawable(background, mode, 0);
            if (themed != background) {
                view.setBackground(themed);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void themeCustomViewBackground(View view, int mode) {
        Class<?> viewClass = view.getClass();
        if (viewClass.getName().equals("com.shopee.app.biz.home.ui.home.l0")) {
            try {
                java.lang.reflect.Field paintField = viewClass.getField("J");
                Object obj = paintField.get(view);
                if (obj instanceof android.graphics.Paint) {
                    android.graphics.Paint paint = (android.graphics.Paint) obj;
                    int color = paint.getColor();
                    int mapped = ShopeeThemeColors.mapBackgroundColor(color, mode);
                    if (mapped != color) {
                        paint.setColor(mapped);
                        view.invalidate();
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        if (viewClass.getName().startsWith("com.shopee.")) {
            CustomBackgroundBinding customBinding = customBackgroundBinding(viewClass);
            if (customBinding != null) {
                try {
                    int color = customBinding.field.getInt(view);
                    int mapped = ShopeeThemeColors.mapBackgroundColor(color, mode);
                    if (mapped != color) {
                        customBinding.field.setInt(view, mapped);
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        if (viewClass.getName().startsWith("com.shopee.leego.")
                && customBackgroundBinding(viewClass) == null) {
            ViewBaseBinding baseBinding = viewBaseBinding(viewClass);
            if (baseBinding != null) {
                try {
                    Object virtualView = baseBinding.viewField.get(view);
                    if (virtualView != null) {
                        int color = (Integer) baseBinding.getBackground.invoke(virtualView);
                        int mapped = ShopeeThemeColors.mapBackgroundColor(color, mode);
                        if (mapped != color) {
                            baseBinding.setBackground.invoke(virtualView, mapped);
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private static CustomBackgroundBinding customBackgroundBinding(Class<?> viewClass) {
        Object cached = CUSTOM_BACKGROUND_BINDINGS.get(viewClass);
        if (cached == null) {
            CustomBackgroundBinding found = null;
            for (Class<?> current = viewClass; current != null; current = current.getSuperclass()) {
                String name = current.getName();
                if (!name.startsWith("com.shopee.")) {
                    break;
                }
                try {
                    Field field = current.getDeclaredField("mBackgroundColor");
                    if (field.getType() == int.class) {
                        field.setAccessible(true);
                        found = new CustomBackgroundBinding(field);
                        break;
                    }
                } catch (Throwable ignored) {
                }
            }
            cached = found != null ? found : NO_BINDING;
            CUSTOM_BACKGROUND_BINDINGS.put(viewClass, cached);
        }
        return cached instanceof CustomBackgroundBinding ? (CustomBackgroundBinding) cached : null;
    }

    private static ViewBaseBinding viewBaseBinding(Class<?> viewClass) {
        Object cached = VIEW_BASE_BINDINGS.get(viewClass);
        if (cached == null) {
            ViewBaseBinding found = null;
            for (Class<?> current = viewClass; current != null; current = current.getSuperclass()) {
                String name = current.getName();
                if (!name.startsWith("com.shopee.leego.")) {
                    break;
                }
                try {
                    Field field = current.getDeclaredField("mView");
                    Class<?> type = field.getType();
                    if (type.getName().startsWith("com.shopee.")) {
                        Method getter = findDeclaredMethod(type, "getBackground");
                        Method setter = findDeclaredMethod(type, "setBackground", int.class);
                        if (getter != null && getter.getReturnType() == int.class && setter != null) {
                            field.setAccessible(true);
                            getter.setAccessible(true);
                            setter.setAccessible(true);
                            found = new ViewBaseBinding(field, getter, setter);
                            break;
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
            cached = found != null ? found : NO_BINDING;
            VIEW_BASE_BINDINGS.put(viewClass, cached);
        }
        return cached instanceof ViewBaseBinding ? (ViewBaseBinding) cached : null;
    }

    private static Method findDeclaredMethod(Class<?> type, String name, Class<?>... params) {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                return current.getDeclaredMethod(name, params);
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private static void themeTextView(TextView view, int mode) {
        try {
            ColorStateList original = view.getTextColors();
            ColorStateList mapped = mapStateList(original, mode, true);
            if (mapped != original) {
                view.setTextColor(mapped);
                tintCompoundDrawables(view, mapped);
            }
            int hint = view.getCurrentHintTextColor();
            int mappedHint = ShopeeThemeColors.mapTextColor(hint, mode);
            if (mappedHint != hint) {
                view.setHintTextColor(mappedHint);
            }
            themeTextSpans(view, mode);
        } catch (Throwable ignored) {
        }
    }

    private static void themeTextSpans(TextView view, int mode) {
        CharSequence text = view.getText();
        if (!(text instanceof Spanned)) {
            return;
        }
        Spanned spanned = (Spanned) text;
        int length = spanned.length();
        if (length == 0) {
            return;
        }
        Object[] spans = spanned.getSpans(0, length, Object.class);
        boolean needsMapping = false;
        for (Object span : spans) {
            if (span instanceof ForegroundColorSpan) {
                int color = ((ForegroundColorSpan) span).getForegroundColor();
                if (ShopeeThemeColors.mapTextColor(color, mode) != color) {
                    needsMapping = true;
                    break;
                }
            } else if (span instanceof BackgroundColorSpan) {
                int color = ((BackgroundColorSpan) span).getBackgroundColor();
                if (ShopeeThemeColors.mapBackgroundColor(color, mode) != color) {
                    needsMapping = true;
                    break;
                }
            }
        }
        if (!needsMapping) {
            return;
        }
        SpannableStringBuilder builder = new SpannableStringBuilder(spanned.toString());
        for (Object span : spans) {
            int start = spanned.getSpanStart(span);
            int end = spanned.getSpanEnd(span);
            if (start < 0 || end < 0) {
                continue;
            }
            int flags = spanned.getSpanFlags(span);
            if (span instanceof ForegroundColorSpan) {
                int color = ((ForegroundColorSpan) span).getForegroundColor();
                int mapped = ShopeeThemeColors.mapTextColor(color, mode);
                Object replacement = mapped != color ? newColorSpan(span, mapped, true) : span;
                builder.setSpan(replacement, start, end, flags);
            } else if (span instanceof BackgroundColorSpan) {
                int color = ((BackgroundColorSpan) span).getBackgroundColor();
                int mapped = ShopeeThemeColors.mapBackgroundColor(color, mode);
                Object replacement = mapped != color ? newColorSpan(span, mapped, false) : span;
                builder.setSpan(replacement, start, end, flags);
            } else {
                builder.setSpan(span, start, end, flags);
            }
        }
        view.setText(builder, TextView.BufferType.SPANNABLE);
    }

    private static Object newColorSpan(Object original, int color, boolean foreground) {
        try {
            java.lang.reflect.Constructor<?> constructor = original.getClass().getConstructor(int.class);
            Object created = constructor.newInstance(color);
            if (foreground && created instanceof ForegroundColorSpan) {
                return created;
            }
            if (!foreground && created instanceof BackgroundColorSpan) {
                return created;
            }
        } catch (Throwable ignored) {
        }
        return foreground ? new ForegroundColorSpan(color) : new BackgroundColorSpan(color);
    }

    private static void themeImageView(ImageView view, int mode) {
        try {
            Drawable image = view.getDrawable();
            if (image instanceof ColorDrawable
                    || image instanceof GradientDrawable
                    || image instanceof ShapeDrawable
                    || image instanceof LayerDrawable
                    || (Build.VERSION.SDK_INT >= 23 && image instanceof DrawableWrapper)) {
                Drawable themedImage = themeDrawable(image, mode, 0);
                if (themedImage != image) {
                    view.setImageDrawable(themedImage);
                }
            }
            ColorStateList tint = view.getImageTintList();
            if (tint == null) {
                return;
            }
            ColorStateList mapped = mapStateList(tint, mode, true);
            if (mapped != tint) {
                view.setImageTintList(mapped);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void themeCompoundButton(CompoundButton view, int mode) {
        try {
            ColorStateList tint = view.getButtonTintList();
            if (tint == null) {
                return;
            }
            ColorStateList mapped = mapStateList(tint, mode, false);
            if (mapped != tint) {
                view.setButtonTintList(mapped);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void themeSwitch(Switch view, int mode) {
        try {
            ColorStateList thumb = view.getThumbTintList();
            if (thumb != null) {
                ColorStateList mapped = mapStateList(thumb, mode, false);
                if (mapped != thumb) {
                    view.setThumbTintList(mapped);
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            ColorStateList track = view.getTrackTintList();
            if (track != null) {
                ColorStateList mapped = mapStateList(track, mode, false);
                if (mapped != track) {
                    view.setTrackTintList(mapped);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void themeProgressBar(ProgressBar view, int mode) {
        try {
            ColorStateList progress = view.getProgressTintList();
            if (progress != null) {
                ColorStateList mapped = mapStateList(progress, mode, false);
                if (mapped != progress) {
                    view.setProgressTintList(mapped);
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            ColorStateList indeterminate = view.getIndeterminateTintList();
            if (indeterminate != null) {
                ColorStateList mapped = mapStateList(indeterminate, mode, false);
                if (mapped != indeterminate) {
                    view.setIndeterminateTintList(mapped);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void tintCompoundDrawables(TextView view, ColorStateList mapped) {
        try {
            if (Build.VERSION.SDK_INT < 23) {
                return;
            }
            Drawable[] drawables = view.getCompoundDrawablesRelative();
            boolean present = false;
            if (drawables != null) {
                for (Drawable drawable : drawables) {
                    if (drawable != null) {
                        present = true;
                        break;
                    }
                }
            }
            if (!present) {
                return;
            }
            view.setCompoundDrawableTintList(ColorStateList.valueOf(mapped.getDefaultColor()));
            view.setCompoundDrawableTintMode(android.graphics.PorterDuff.Mode.SRC_IN);
        } catch (Throwable ignored) {
        }
    }

    private static Drawable themeDrawable(Drawable drawable, int mode, int depth) {
        if (drawable == null || depth > 8) {
            return drawable;
        }
        try {
            if (drawable instanceof ColorDrawable) {
                int color = ((ColorDrawable) drawable).getColor();
                int mapped = ShopeeThemeColors.mapBackgroundColor(color, mode);
                if (mapped == color) {
                    return drawable;
                }
                Drawable mutated = drawable.mutate();
                if (mutated instanceof ColorDrawable) {
                    ((ColorDrawable) mutated).setColor(mapped);
                } else {
                    ((ColorDrawable) drawable).setColor(mapped);
                }
                return mutated;
            }
            if (drawable instanceof GradientDrawable) {
                if (Build.VERSION.SDK_INT < 24) {
                    return drawable;
                }
                GradientDrawable gradient = (GradientDrawable) drawable;
                ColorStateList colors = gradient.getColor();
                if (colors != null) {
                    ColorStateList mapped = mapStateList(colors, mode, false);
                    if (mapped == colors) {
                        return drawable;
                    }
                    Drawable mutated = drawable.mutate();
                    if (mutated instanceof GradientDrawable) {
                        ((GradientDrawable) mutated).setColor(mapped);
                    } else {
                        gradient.setColor(mapped);
                    }
                    return mutated;
                }
                int[] gradientColors = gradient.getColors();
                if (gradientColors != null) {
                    int[] mappedColors = new int[gradientColors.length];
                    boolean changed = false;
                    for (int i = 0; i < gradientColors.length; i++) {
                        int mappedColor = ShopeeThemeColors.mapBackgroundColor(gradientColors[i], mode);
                        mappedColors[i] = mappedColor;
                        if (mappedColor != gradientColors[i]) {
                            changed = true;
                        }
                    }
                    if (!changed) {
                        return drawable;
                    }
                    Drawable mutated = drawable.mutate();
                    if (mutated instanceof GradientDrawable) {
                        ((GradientDrawable) mutated).setColors(mappedColors);
                    } else {
                        gradient.setColors(mappedColors);
                    }
                    return mutated;
                }
                return drawable;
            }
            if (drawable instanceof ShapeDrawable) {
                ShapeDrawable shape = (ShapeDrawable) drawable;
                int color = shape.getPaint().getColor();
                int mapped = ShopeeThemeColors.mapBackgroundColor(color, mode);
                if (mapped == color) {
                    return drawable;
                }
                Drawable mutated = drawable.mutate();
                if (mutated instanceof ShapeDrawable) {
                    ((ShapeDrawable) mutated).getPaint().setColor(mapped);
                    ((ShapeDrawable) mutated).invalidateSelf();
                } else {
                    shape.getPaint().setColor(mapped);
                    shape.invalidateSelf();
                }
                return mutated;
            }
            if (Build.VERSION.SDK_INT >= 23 && drawable instanceof DrawableWrapper) {
                Drawable child = ((DrawableWrapper) drawable).getDrawable();
                Drawable themedChild = themeDrawable(child, mode, depth + 1);
                if (themedChild == child) {
                    return drawable;
                }
                Drawable mutated = drawable.mutate();
                if (mutated instanceof DrawableWrapper) {
                    ((DrawableWrapper) mutated).setDrawable(themedChild);
                } else {
                    ((DrawableWrapper) drawable).setDrawable(themedChild);
                }
                return mutated;
            }
            if (drawable instanceof LayerDrawable) {
                LayerDrawable layers = (LayerDrawable) drawable;
                int count = layers.getNumberOfLayers();
                Drawable[] themedLayers = new Drawable[count];
                boolean changed = false;
                for (int i = 0; i < count; i++) {
                    Drawable layer = layers.getDrawable(i);
                    Drawable themedLayer = themeDrawable(layer, mode, depth + 1);
                    themedLayers[i] = themedLayer;
                    if (themedLayer != layer) {
                        changed = true;
                    }
                }
                if (!changed) {
                    return drawable;
                }
                Drawable mutated = drawable.mutate();
                LayerDrawable target = mutated instanceof LayerDrawable ? (LayerDrawable) mutated : layers;
                for (int i = 0; i < count; i++) {
                    if (themedLayers[i] != layers.getDrawable(i)) {
                        target.setDrawable(i, themedLayers[i]);
                    }
                }
                return mutated;
            }
            if (Build.VERSION.SDK_INT >= 29
                    && drawable instanceof android.graphics.drawable.ColorStateListDrawable) {
                android.graphics.drawable.ColorStateListDrawable stateDrawable =
                        (android.graphics.drawable.ColorStateListDrawable) drawable;
                ColorStateList colors = stateDrawable.getColorStateList();
                ColorStateList mapped = mapStateList(colors, mode, false);
                if (mapped == colors) {
                    return drawable;
                }
                Drawable mutated = drawable.mutate();
                if (mutated instanceof android.graphics.drawable.ColorStateListDrawable) {
                    ((android.graphics.drawable.ColorStateListDrawable) mutated).setColorStateList(mapped);
                } else {
                    stateDrawable.setColorStateList(mapped);
                }
                return mutated;
            }
            Drawable materialThemed = themeMaterialShapeDrawable(drawable, mode);
            if (materialThemed != drawable) {
                return materialThemed;
            }
            Drawable colorThemed = themeColorDrawable(drawable, mode);
            if (colorThemed != drawable) {
                return colorThemed;
            }
        } catch (Throwable ignored) {
        }
        return drawable;
    }

    private static Drawable themeColorDrawable(Drawable drawable, int mode) {
        try {
            if (drawable.getClass().getName().startsWith("android.")) {
                return drawable;
            }
            DrawableBinding originalBinding = drawableBinding(drawable.getClass());
            if (originalBinding == null) {
                return drawable;
            }
            int color = (Integer) originalBinding.getColor.invoke(drawable);
            int mapped = ShopeeThemeColors.mapBackgroundColor(color, mode);
            if (mapped == color) {
                return drawable;
            }
            Drawable mutated = drawable.mutate();
            if (mutated == null) {
                mutated = drawable;
            }
            DrawableBinding mutatedBinding = mutated == drawable
                    ? originalBinding
                    : drawableBinding(mutated.getClass());
            if (mutatedBinding == null) {
                return drawable;
            }
            mutatedBinding.setColor.invoke(mutated, mapped);
            return mutated;
        } catch (Throwable ignored) {
            return drawable;
        }
    }

    private static DrawableBinding drawableBinding(Class<?> drawableClass) {
        Object cached = COLOR_DRAWABLE_BINDINGS.get(drawableClass);
        if (cached == null) {
            DrawableBinding found = null;
            if (!drawableClass.getName().startsWith("android.")) {
                try {
                    Method setter = findDeclaredMethod(drawableClass, "setColor", int.class);
                    Method getter = findDeclaredMethod(drawableClass, "getColor");
                    if (setter != null && getter != null && getter.getReturnType() == int.class) {
                        getter.setAccessible(true);
                        setter.setAccessible(true);
                        found = new DrawableBinding(getter, setter);
                    }
                } catch (Throwable ignored) {
                }
            }
            cached = found != null ? found : NO_BINDING;
            COLOR_DRAWABLE_BINDINGS.put(drawableClass, cached);
        }
        return cached instanceof DrawableBinding ? (DrawableBinding) cached : null;
    }

    private static Drawable themeMaterialShapeDrawable(Drawable drawable, int mode) {
        try {
            Method getFill = drawable.getClass().getMethod("getFillColor");
            if (getFill.getReturnType() != ColorStateList.class) {
                return drawable;
            }
            ColorStateList fill = (ColorStateList) getFill.invoke(drawable);
            ColorStateList mappedFill = mapStateList(fill, mode, false);
            boolean fillChanged = mappedFill != fill;

            ColorStateList stroke = null;
            ColorStateList mappedStroke = null;
            boolean strokeChanged = false;
            try {
                Method getStroke = drawable.getClass().getMethod("getStrokeColor");
                if (getStroke.getReturnType() == ColorStateList.class) {
                    stroke = (ColorStateList) getStroke.invoke(drawable);
                    mappedStroke = mapStateList(stroke, mode, false);
                    strokeChanged = mappedStroke != stroke;
                }
            } catch (Throwable ignored) {
            }
            if (!fillChanged && !strokeChanged) {
                return drawable;
            }
            Drawable target = drawable.mutate();
            Class<?> targetClass = target.getClass();
            if (fillChanged) {
                targetClass.getMethod("setFillColor", ColorStateList.class).invoke(target, mappedFill);
            }
            if (strokeChanged) {
                targetClass.getMethod("setStrokeColor", ColorStateList.class).invoke(target, mappedStroke);
            }
            return target;
        } catch (Throwable ignored) {
            return drawable;
        }
    }

    private static ColorStateList mapStateList(ColorStateList list, int mode, boolean forText) {
        if (list == null || !ShopeeThemeColors.isActive(mode)) {
            return list;
        }
        try {
            int[] colors = null;
            int[][] states = null;
            try {
                java.lang.reflect.Field colorsField =
                        ColorStateList.class.getDeclaredField("mColors");
                java.lang.reflect.Field statesField =
                        ColorStateList.class.getDeclaredField("mStateSpecs");
                colorsField.setAccessible(true);
                statesField.setAccessible(true);
                colors = (int[]) colorsField.get(list);
                states = (int[][]) statesField.get(list);
            } catch (Throwable ignored) {
            }
            if (colors != null && states != null && colors.length > 0
                    && states.length == colors.length) {
                int[] mapped = new int[colors.length];
                boolean changed = false;
                for (int i = 0; i < colors.length; i++) {
                    int value = forText
                            ? ShopeeThemeColors.mapTextColor(colors[i], mode)
                            : ShopeeThemeColors.mapBackgroundColor(colors[i], mode);
                    mapped[i] = value;
                    if (value != colors[i]) {
                        changed = true;
                    }
                }
                if (!changed) {
                    return list;
                }
                return new ColorStateList(states, mapped);
            }
            return mapStateListByProbe(list, mode, forText);
        } catch (Throwable ignored) {
            return list;
        }
    }

    private static ColorStateList mapStateListByProbe(
            ColorStateList list, int mode, boolean forText
    ) {
        int fallback = list.getDefaultColor();
        int mappedFallback = mapColor(fallback, mode, forText);
        if (!list.isStateful()) {
            return mappedFallback == fallback
                    ? list
                    : ColorStateList.valueOf(mappedFallback);
        }
        int[][] probeStates = {
                {android.R.attr.state_enabled, android.R.attr.state_pressed},
                {android.R.attr.state_enabled, android.R.attr.state_focused},
                {android.R.attr.state_enabled, android.R.attr.state_selected},
                {android.R.attr.state_enabled, android.R.attr.state_checked},
                {android.R.attr.state_enabled, android.R.attr.state_activated},
                {-android.R.attr.state_enabled},
                {},
        };
        int[] mapped = new int[probeStates.length];
        boolean changed = mappedFallback != fallback;
        boolean allSameAsFallback = true;
        for (int i = 0; i < probeStates.length; i++) {
            int color = list.getColorForState(probeStates[i], fallback);
            mapped[i] = mapColor(color, mode, forText);
            if (mapped[i] != color) {
                changed = true;
            }
            if (color != fallback || mapped[i] != mappedFallback) {
                allSameAsFallback = false;
            }
        }
        if (!changed) {
            return list;
        }
        if (allSameAsFallback) {
            return ColorStateList.valueOf(mappedFallback);
        }
        return new ColorStateList(probeStates, mapped);
    }

    private static int mapColor(int color, int mode, boolean forText) {
        return forText
                ? ShopeeThemeColors.mapTextColor(color, mode)
                : ShopeeThemeColors.mapBackgroundColor(color, mode);
    }

    private static final class CustomBackgroundBinding {
        final Field field;

        CustomBackgroundBinding(Field field) {
            this.field = field;
        }
    }

    private static final class ViewBaseBinding {
        final Field viewField;
        final Method getBackground;
        final Method setBackground;

        ViewBaseBinding(Field viewField, Method getBackground, Method setBackground) {
            this.viewField = viewField;
            this.getBackground = getBackground;
            this.setBackground = setBackground;
        }
    }

    private static final class DrawableBinding {
        final Method getColor;
        final Method setColor;

        DrawableBinding(Method getColor, Method setColor) {
            this.getColor = getColor;
            this.setColor = setColor;
        }
    }

    private static final class ThemeSession {
        final WeakReference<View> decorRef;
        final ViewTreeObserver.OnPreDrawListener listener;
        long lastBarApply;

        ThemeSession(View decor, ViewTreeObserver.OnPreDrawListener listener) {
            this.decorRef = new WeakReference<>(decor);
            this.listener = listener;
            this.lastBarApply = System.currentTimeMillis();
        }
    }
}
