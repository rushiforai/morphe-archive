package app.ra1nify.f4t.extension.keyboard;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/**
 * Injects the F4T category into the host keyboard settings home and hosts the settings page
 * inside the host's empty document activity. All host types are reached by reflection because
 * the host obfuscates its androidx classes; every failure is logged and leaves the host intact.
 */
public final class SettingsEntry {

    private static final String TAG = "F4TKeyboardSettings";

    static final String ACTION_SETTINGS = "app.ra1nify.f4t.keyboard.action.SETTINGS";
    static final String EXTRA_PAGE_TYPE = "extra_page_type";
    static final String PAGE_SETTINGS = "f4t_keyboard_settings";
    static final String PAGE_LIQUID_GLASS = "liquid_glass";
    static final String PAGE_KEYBOARD_EFFECTS = "keyboard_effects";
    static final String PAGE_KEYBOARD_SOUNDS = "keyboard_sounds";
    static final String PAGE_ENHANCEMENTS = "enhancements";

    private static final String KEY_CATEGORY = "key_f4t_category";
    private static final String KEY_SETTINGS_PREF = "key_f4t_keyboard_settings";
    private static final String[] ENTRY_KEYS = {
            "key_f4t_liquid_glass", "key_f4t_keyboard_effects",
            "key_f4t_keyboard_sounds", "key_f4t_enhancements",
    };
    private static final String[] ENTRY_PAGES = {
            PAGE_LIQUID_GLASS, PAGE_KEYBOARD_EFFECTS, PAGE_KEYBOARD_SOUNDS, PAGE_ENHANCEMENTS,
    };
    private static final String[] ENTRY_RES_NAMES = {
            "f4t_kb_entry_liquid", "f4t_kb_entry_effects",
            "f4t_kb_entry_sounds", "f4t_kb_entry_enhancements",
    };
    private static final String DOCUMENT_ACTIVITY_CLASS =
            "com.oplus.keyboard.ai.activity.DocumentEmptyActivity";

    private static boolean isChinese(Context context) {
        try {
            String language = context.getResources().getConfiguration().locale.getLanguage();
            return "zh".equals(language);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static String entryTitle(Context context, int index) {
        String fallback;
        if (isChinese(context)) {
            String[] titles = {"液态玻璃效果设置", "键盘光效设置", "键盘音效设置", "功能增强"};
            fallback = titles[index];
        } else {
            String[] titles = {"Liquid Glass Settings", "Keyboard Effects Settings",
                    "Keyboard Sound Settings", "Feature Enhancements"};
            fallback = titles[index];
        }
        return KbStrings.get(context, ENTRY_RES_NAMES[index], fallback);
    }

    private static String poweredSummary(Context context) {
        String fallback = isChinese(context)
                ? "由 realOS 驱动，由 F4T 注入" : "Powered By realOS, Injected By F4T";
        return KbStrings.get(context, "f4t_kb_powered_summary", fallback);
    }

    private SettingsEntry() {
    }

    private static void diag(String message) {
        if (KeyboardEntry.isDiagLogging()) Log.i(TAG, message);
    }

    /** Called at the end of SettingsHomeFragment.onCreatePreferences/onViewCreated. */
    public static void afterCreatePreferences(Object fragment) {
        injectSettingsCategory(fragment);
    }

    private static java.lang.ref.WeakReference<Activity> pendingActivity;
    private static java.lang.ref.WeakReference<Activity> appliedActivity;

    /** Called before DocumentEmptyActivity.onCreate runs any host code. */
    public static void beforeDocumentCreate(Object activityObject) {
        Activity activity = asActivity(activityObject);
        diag("beforeDocumentCreate act=" + activity + " ours=" + (activity != null && isOurPage(activity)));
        if (activity == null || !isOurPage(activity)) return;
        pendingActivity = new java.lang.ref.WeakReference<>(activity);
        if (AiWriterRelay.isRelayIntent(activity.getIntent())) {
            try {
                activity.getWindow().requestFeature(android.view.Window.FEATURE_NO_TITLE);
            } catch (Throwable ignored) {
            }
            return;
        }
        try {
            int themeId = resolveStyleId(activity, "Theme.Settings");
            if (themeId == 0) themeId = resolveStyleId(activity, "Theme.COUI.Blue");
            if (themeId == 0) themeId = resolveStyleId(activity, "Theme.COUI");
            if (themeId != 0) activity.setTheme(themeId);
        } catch (Throwable t) {
            Log.w(TAG, "Failed to apply settings theme", t);
        }
        try {
            activity.getWindow().requestFeature(android.view.Window.FEATURE_NO_TITLE);
        } catch (Throwable t) {
            Log.w(TAG, "Failed to request no-title feature", t);
        }
    }

    /** Captures the activity after super.onCreate and posts page application. */
    public static void captureDocumentActivity(Object activityObject) {
        Activity activity = asActivity(activityObject);
        diag("captureDocumentActivity act=" + activity + " ours=" + (activity != null && isOurPage(activity)));
        if (activity == null || !isOurPage(activity)) return;
        pendingActivity = new java.lang.ref.WeakReference<>(activity);
        try {
            activity.getWindow().getDecorView().post(() -> applySettingsPage(activity));
        } catch (Throwable t) {
            Log.w(TAG, "Failed to schedule settings page", t);
        }
    }

    /** Called before every return path of DocumentEmptyActivity.onCreate (instance captured at its head). */
    public static void afterDocumentCreate() {
        Activity activity = pendingActivity != null ? pendingActivity.get() : null;
        pendingActivity = null;
        diag("afterDocumentCreate pending=" + activity);
        applySettingsPage(activity);
    }

    private static void applySettingsPage(Activity activity) {
        if (activity == null || !isOurPage(activity)) return;
        if (appliedActivity != null && appliedActivity.get() == activity) return;
        appliedActivity = new java.lang.ref.WeakReference<>(activity);
        if (AiWriterRelay.isRelayIntent(activity.getIntent())) {
            diag("applySettingsPage relay");
            AiWriterRelay.onRelayCreate(activity);
            return;
        }
        diag("applySettingsPage act=" + activity);
        ClassLoader classLoader = activity.getClassLoader();
        try {
            // COUI theme overlay and transparent status bar, same calls the host pages make.
            try {
                Class<?> overlayClass = classLoader.loadClass("com.coui.appcompat.theme.COUIThemeOverlay");
                Object overlay = overlayClass.getMethod("getInstance").invoke(null);
                overlayClass.getMethod("applyThemeOverlays", Context.class).invoke(overlay, activity);
            } catch (Throwable t) {
                Log.w(TAG, "COUI theme overlay unavailable", t);
            }
            try {
                Class<?> sysBarClass = classLoader.loadClass(
                        "com.coui.appcompat.baseview.util.SystemBarUtil");
                sysBarClass.getMethod("setStatusBarTransparentAndBlackFont", Activity.class)
                        .invoke(null, activity);
            } catch (Throwable t) {
                Log.w(TAG, "SystemBarUtil unavailable", t);
            }

            android.view.Window window = activity.getWindow();
            window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS
                    | WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION);
            window.addFlags(WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                    | WindowManager.LayoutParams.FLAG_LAYOUT_INSET_DECOR
                    | WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);

            int bgColor = resolveThemeColor(activity, android.R.attr.windowBackground, Color.WHITE);
            window.setStatusBarColor(Color.TRANSPARENT);
            window.setNavigationBarColor(bgColor);
            window.setBackgroundDrawable(new ColorDrawable(bgColor));
            window.getDecorView().setBackgroundColor(bgColor);
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);

            activity.setTitle("");
            try {
                Object actionBar = activity.getClass().getMethod("getSupportActionBar").invoke(activity);
                if (actionBar != null) actionBar.getClass().getMethod("hide").invoke(actionBar);
            } catch (Throwable ignored) {
            }
            try {
                if (activity.getActionBar() != null) activity.getActionBar().hide();
            } catch (Throwable ignored) {
            }

            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING);

            activity.setContentView(SettingsPage.create(activity),
                    new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT));
            diag("settings content set on " + activity.getClass().getName());

            ViewGroup content = activity.findViewById(android.R.id.content);
            if (content != null) {
                content.setBackgroundColor(bgColor);
                content.setPadding(0, 0, 0, 0);
                if (content.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                    ((ViewGroup.MarginLayoutParams) content.getLayoutParams()).setMargins(0, 0, 0, 0);
                }
                if (content.getParent() instanceof ViewGroup) {
                    ViewGroup parent = (ViewGroup) content.getParent();
                    for (int i = 0; i < parent.getChildCount(); i++) {
                        View child = parent.getChildAt(i);
                        if (child == content) continue;
                        String name = child.getClass().getName();
                        if (name.contains("ActionBarContainer") || name.contains("Toolbar")
                                || name.contains("AppBarLayout")) {
                            child.setVisibility(View.GONE);
                        }
                    }
                }
            }
        } catch (Throwable t) {
            Log.e(TAG, "Failed to configure settings page", t);
            try {
                activity.setContentView(SettingsPage.createLoadFailed(activity),
                        new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT));
            } catch (Throwable ignored) {
            }
        }
    }

    static boolean isOurPage(Activity activity) {
        try {
            Intent intent = activity.getIntent();
            if (intent == null) return false;
            if (ACTION_SETTINGS.equals(intent.getAction())) return true;
            if (AiWriterRelay.ACTION_RELAY.equals(intent.getAction())) return true;
            String page = intent.getStringExtra(EXTRA_PAGE_TYPE);
            return PAGE_SETTINGS.equals(page) || PAGE_LIQUID_GLASS.equals(page)
                    || PAGE_KEYBOARD_EFFECTS.equals(page) || PAGE_KEYBOARD_SOUNDS.equals(page)
                    || PAGE_ENHANCEMENTS.equals(page);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void injectSettingsCategory(Object fragment) {
        if (fragment == null) return;
        Object hostScreen = null;
        Object injectedCategory = null;
        Method removeCategoryMethod = null;
        try {
            Method getContext = fragment.getClass().getMethod("getContext");
            Object contextObj = getContext.invoke(fragment);
            if (!(contextObj instanceof Context)) return;
            Context context = (Context) contextObj;

            Method getScreen = fragment.getClass().getMethod("getPreferenceScreen");
            Object screen = getScreen.invoke(fragment);
            if (screen == null) {
                Log.w(TAG, "PreferenceScreen is null");
                return;
            }

            ClassLoader classLoader = context.getClassLoader();
            Class<?> prefClass = classLoader.loadClass("androidx.preference.Preference");
            Class<?> prefGroupClass = classLoader.loadClass("androidx.preference.PreferenceGroup");

            Method findPref = screen.getClass().getMethod("findPreference", CharSequence.class);
            // findPreference may be declared on a superclass; fall back to the PreferenceGroup API.
            if (findPref == null) return;
            Method addPref = prefGroupClass.getMethod("addPreference", prefClass);
            Method removePref = prefGroupClass.getMethod("removePreference", prefClass);
            Method setKey = prefClass.getMethod("setKey", String.class);
            Method setTitle = prefClass.getMethod("setTitle", CharSequence.class);
            Method setSummary = prefClass.getMethod("setSummary", CharSequence.class);
            Method setOrder = prefClass.getMethod("setOrder", int.class);
            Method getOrder = prefClass.getMethod("getOrder");

            if (findPref.invoke(screen, KEY_CATEGORY) != null) return;

            Method setClickListener = null;
            Class<?> clickListenerInterface = null;
            for (Method m : prefClass.getMethods()) {
                if ("setOnPreferenceClickListener".equals(m.getName()) && m.getParameterTypes().length == 1) {
                    setClickListener = m;
                    clickListenerInterface = m.getParameterTypes()[0];
                    break;
                }
            }

            Class<?> couiCatClass = classLoader.loadClass("com.coui.appcompat.preference.COUIPreferenceCategory");
            Class<?> couiJumpClass = classLoader.loadClass("com.coui.appcompat.preference.COUIJumpPreference");
            Class<?> documentActClass = classLoader.loadClass(DOCUMENT_ACTIVITY_CLASS);

            Method getPrefCount = prefGroupClass.getMethod("getPreferenceCount");
            Method getPref = prefGroupClass.getMethod("getPreference", int.class);
            int totalTopGroups = ((Number) getPrefCount.invoke(screen)).intValue();

            Object feedbackCategory = null;
            Object restoreCategory = null;
            for (int i = 0; i < totalTopGroups; i++) {
                Object group = getPref.invoke(screen, i);
                if (group == null || !prefGroupClass.isInstance(group)) continue;
                if (findPref.invoke(group, "key_feedback") != null) feedbackCategory = group;
                if (findPref.invoke(group, "key_restore_default_settings") != null) restoreCategory = group;
            }
            if (feedbackCategory == null) {
                Object fb = findPref.invoke(screen, "key_feedback");
                if (fb != null) {
                    try {
                        feedbackCategory = fb.getClass().getMethod("getParent").invoke(fb);
                    } catch (Throwable ignored) {
                    }
                }
            }
            if (restoreCategory == null) {
                Object restore = findPref.invoke(screen, "key_restore_default_settings");
                if (restore != null) {
                    try {
                        restoreCategory = restore.getClass().getMethod("getParent").invoke(restore);
                    } catch (Throwable ignored) {
                    }
                }
            }

            Object category = couiCatClass.getConstructor(Context.class, AttributeSet.class)
                    .newInstance(context, (AttributeSet) null);
            setKey.invoke(category, KEY_CATEGORY);

            if (feedbackCategory != null && restoreCategory != null) {
                int fbOrder = ((Number) getOrder.invoke(feedbackCategory)).intValue();
                if (fbOrder >= Integer.MAX_VALUE - 10 || fbOrder < 0) fbOrder = 30;
                setOrder.invoke(category, fbOrder + 1);
                setOrder.invoke(restoreCategory, fbOrder + 2);
            } else if (restoreCategory != null) {
                int restoreOrder = ((Number) getOrder.invoke(restoreCategory)).intValue();
                if (restoreOrder >= Integer.MAX_VALUE - 10 || restoreOrder < 0) restoreOrder = 900;
                setOrder.invoke(category, restoreOrder);
                setOrder.invoke(restoreCategory, restoreOrder + 10);
            }

            // Attach the category first so it picks up the screen's PreferenceManager.
            addPref.invoke(screen, category);
            hostScreen = screen;
            injectedCategory = category;
            removeCategoryMethod = removePref;

            // Four entries mirroring the realOS hook layout; each opens the settings page
            // anchored at its section.
            for (int i = 0; i < ENTRY_KEYS.length; i++) {
                final String page = ENTRY_PAGES[i];
                Object jumpPref = couiJumpClass.getConstructor(Context.class).newInstance(context);
                setKey.invoke(jumpPref, ENTRY_KEYS[i]);
                setTitle.invoke(jumpPref, entryTitle(context, i));
                setSummary.invoke(jumpPref, poweredSummary(context));
                Object listener = createClickListener(clickListenerInterface, classLoader, () -> {
                    Intent intent = new Intent(context, documentActClass);
                    intent.setAction(ACTION_SETTINGS);
                    intent.putExtra(EXTRA_PAGE_TYPE, page);
                    if (!(context instanceof Activity)) {
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    }
                    context.startActivity(intent);
                });
                if (listener != null && setClickListener != null) {
                    setClickListener.invoke(jumpPref, listener);
                }
                addPref.invoke(category, jumpPref);
            }

            diag("Injected F4T category into keyboard settings");
        } catch (Throwable t) {
            if (hostScreen != null && injectedCategory != null && removeCategoryMethod != null) {
                try {
                    removeCategoryMethod.invoke(hostScreen, injectedCategory);
                } catch (Throwable ignored) {
                }
            }
            Log.e(TAG, "Failed to inject F4T category into keyboard settings", t);
        }
    }

    private static Object createClickListener(Class<?> listenerInterface, ClassLoader classLoader,
                                                Runnable onClick) {
        if (listenerInterface == null) return null;
        InvocationHandler handler = (proxy, method, args) -> {
            String name = method.getName();
            if ("equals".equals(name)) return proxy == (args != null && args.length > 0 ? args[0] : null);
            if ("hashCode".equals(name)) return System.identityHashCode(proxy);
            if ("toString".equals(name)) return "F4TPreferenceClickListener@" + Integer.toHexString(System.identityHashCode(proxy));
            try {
                onClick.run();
            } catch (Throwable t) {
                Log.e(TAG, "Settings preference click failed", t);
            }
            return Boolean.TRUE;
        };
        ClassLoader loader = listenerInterface.getClassLoader() != null
                ? listenerInterface.getClassLoader() : classLoader;
        return Proxy.newProxyInstance(loader, new Class<?>[]{listenerInterface}, handler);
    }

    private static Activity asActivity(Object object) {
        return object instanceof Activity ? (Activity) object : null;
    }

    private static int resolveStyleId(Activity activity, String name) {
        try {
            return activity.getResources().getIdentifier(name, "style", activity.getPackageName());
        } catch (Throwable ignored) {
            return 0;
        }
    }

    static int resolveThemeColor(Context context, int attr, int fallback) {
        try {
            TypedArray typedArray = context.obtainStyledAttributes(new int[]{attr});
            try {
                return typedArray.getColor(0, fallback);
            } finally {
                typedArray.recycle();
            }
        } catch (Throwable ignored) {
            return fallback;
        }
    }
}
