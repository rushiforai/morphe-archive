package app.zaxor.extension.instagram;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.ProxySelector;
import java.net.SocketAddress;
import java.net.URI;
import java.util.Collections;
import java.util.List;
import java.util.WeakHashMap;

/**
 * Unified single-dispatcher lifecycle runtime for Instagram X0R.
 *
 * Security & performance guarantees:
 * - Zero idle CPU: exactly ONE ActivityLifecycleCallbacks, zero OnPreDrawListener fan-out.
 * - Strict exact-class allowlist in tryInstantiateExtensionActivity().
 * - Enforces PBKDF2 PIN App Lock overlay across BOTH Instagram activities and InstagramSettingsActivity.
 * - Installs per-app HTTP/SOCKS5 JVM ProxySelector when APP_PROXY_ROUTER is active.
 * - WeakReference<Activity> tracking with zero Activity leaks and zero ShortcutManager IPC spam.
 */
public final class InstagramRuntime {
    public static final String DEEP_LINK_URI = "zaxor-instagram://settings";
    public static final String SHORTCUT_ID = "zaxor_instagram_x0r_settings";
    private static final String SETTINGS_ACTIVITY_CLASS = InstagramSettingsActivity.class.getName();
    private static final String MAIN_ACTIVITY_NAME = "com.instagram.mainactivity.InstagramMainActivity";
    private static final int PILL_TAG = 0x5A58504C;     // "ZXPL"
    private static final int BANNER_TAG = 0x5A58424E;   // "ZXBN"
    private static final int LOCK_OVERLAY_TAG = 0x5A584C4B; // "ZXLK"

    private static volatile Application application;
    private static volatile boolean initialized = false;
    private static volatile WeakReference<Activity> currentResumedRef = new WeakReference<>(null);
    private static volatile ProxySelector systemDefaultProxySelector = null;
    private static final WeakHashMap<Window, Boolean> LOCK_ADDED_SECURE = new WeakHashMap<>();
    private static final WeakHashMap<View, Integer> SAVED_A11Y = new WeakHashMap<>();

    private InstagramRuntime() {
    }

    public static Context getAppContext() {
        return application;
    }

    public static Activity getCurrentResumedActivity() {
        Activity act = currentResumedRef.get();
        return (act != null && !act.isFinishing() && !act.isDestroyed()) ? act : null;
    }

    /**
     * Exact-allowlist cold-start bypass invoked from Ig4aAppComponentFactory.instantiateActivity.
     */
    public static Activity tryInstantiateExtensionActivity(ClassLoader cl, String className, Intent intent) {
        if (!SETTINGS_ACTIVITY_CLASS.equals(className)) {
            return null;
        }
        try {
            return new InstagramSettingsActivity();
        } catch (Throwable t) {
            InstagramLogger.error("tryInstantiateExtensionActivity failed", t);
            return null;
        }
    }

    /**
     * Hooked right after super.onCreate() in InstagramAppShell.onCreate().
     */
    public static void onApplicationCreate(Application app) {
        if (app == null || initialized) {
            return;
        }
        synchronized (InstagramRuntime.class) {
            if (initialized) {
                return;
            }
            initialized = true;
            application = app;
        }
        InstagramLogger.init(app);
        InstagramSettings.init(app);
        InstagramSignature.init(app);
        InstagramMediaAndCreationHelpers.reloadMobileConfigOverrides();
        syncProxySelector();
        publishLocalizedShortcut(app);
        app.registerActivityLifecycleCallbacks(new UnifiedLifecycleDispatcher());
        InstagramLogger.info("Instagram X0R runtime ready (" + InstagramSettings.getAppliedCount() + " patches applied)");
    }

    /**
     * Installs or restores JVM ProxySelector for per-app HTTP / SOCKS5 proxy routing (non-root).
     */
    public static void syncProxySelector() {
        try {
            if (systemDefaultProxySelector == null) {
                systemDefaultProxySelector = ProxySelector.getDefault();
            }
            if (!InstagramSettings.isActive(InstagramPatchFeature.APP_PROXY_ROUTER)) {
                if (systemDefaultProxySelector != null) {
                    ProxySelector.setDefault(systemDefaultProxySelector);
                }
                return;
            }
            final String host = InstagramSettings.getProxyHost();
            final int port = InstagramSettings.getProxyPort();
            if (host == null || host.isEmpty() || port < 1 || port > 65535) {
                if (systemDefaultProxySelector != null) {
                    ProxySelector.setDefault(systemDefaultProxySelector);
                }
                return;
            }
            final Proxy.Type pType = "SOCKS5".equalsIgnoreCase(InstagramSettings.getProxyType())
                    ? Proxy.Type.SOCKS
                    : Proxy.Type.HTTP;
            final Proxy proxy = new Proxy(pType, InetSocketAddress.createUnresolved(host, port));
            final ProxySelector fallback = systemDefaultProxySelector;
            ProxySelector.setDefault(new ProxySelector() {
                @Override
                public List<Proxy> select(URI uri) {
                    if (uri == null || !InstagramSettings.isActive(InstagramPatchFeature.APP_PROXY_ROUTER)) {
                        return fallback != null ? fallback.select(uri) : Collections.singletonList(Proxy.NO_PROXY);
                    }
                    String scheme = uri.getScheme();
                    if ("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme) || "socket".equalsIgnoreCase(scheme)) {
                        return Collections.singletonList(proxy);
                    }
                    return Collections.singletonList(Proxy.NO_PROXY);
                }

                @Override
                public void connectFailed(URI uri, SocketAddress sa, IOException ioe) {
                    if (fallback != null) {
                        fallback.connectFailed(uri, sa, ioe);
                    }
                }
            });
        } catch (Throwable t) {
            InstagramLogger.error("syncProxySelector failed", t);
        }
    }

    public static void publishLocalizedShortcut(Context ctx) {
        if (ctx == null || Build.VERSION.SDK_INT < 25) {
            return;
        }
        try {
            ShortcutManager sm = ctx.getSystemService(ShortcutManager.class);
            if (sm == null) {
                return;
            }
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(DEEP_LINK_URI));
            intent.setPackage(ctx.getPackageName());
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            ShortcutInfo info = new ShortcutInfo.Builder(ctx, SHORTCUT_ID)
                    .setShortLabel("Instagram X0R")
                    .setLongLabel(InstagramI18n.t("Cài đặt Instagram X0R", "Instagram X0R Settings"))
                    .setIcon(Icon.createWithResource(ctx, android.R.drawable.ic_menu_manage))
                    .setIntent(intent)
                    .build();
            sm.addDynamicShortcuts(Collections.singletonList(info));
        } catch (Throwable ignored) {
        }
    }

    public static void refreshLocalizedUi(boolean updateShortcut) {
        Application app = application;
        if (updateShortcut && app != null) {
            publishLocalizedShortcut(app);
        }
        syncProxySelector();
        Activity act = currentResumedRef.get();
        if (act != null && !act.isFinishing() && !act.isDestroyed()) {
            applyActivityPolicies(act);
        }
    }

    public static void applySecureFlagPolicy(Window win) {
        if (win == null) {
            return;
        }
        boolean lockedNow = InstagramSettings.isAppLockEnforced() && !InstagramSettings.isCurrentlyUnlocked();
        boolean shieldOn = InstagramSettings.isActive(InstagramPatchFeature.APP_BIOMETRIC_LOCK)
                && InstagramSettings.isAppLockSecureShieldEnabled();
        if (lockedNow || shieldOn) {
            if (lockedNow && !shieldOn && (win.getAttributes().flags & WindowManager.LayoutParams.FLAG_SECURE) == 0) {
                synchronized (LOCK_ADDED_SECURE) {
                    LOCK_ADDED_SECURE.put(win, Boolean.TRUE);
                }
            }
            win.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        } else {
            boolean wasLockAdded;
            synchronized (LOCK_ADDED_SECURE) {
                wasLockAdded = Boolean.TRUE.equals(LOCK_ADDED_SECURE.remove(win));
            }
            if (wasLockAdded || InstagramPrivacyAndDmHelpers.shouldLiftScreenshotBlock()) {
                win.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
            }
        }
    }

    private static void hideUnderlyingA11y(ViewGroup root) {
        synchronized (SAVED_A11Y) {
            for (int i = 0; i < root.getChildCount(); i++) {
                View child = root.getChildAt(i);
                if (child == null || Integer.valueOf(LOCK_OVERLAY_TAG).equals(child.getTag())) {
                    continue;
                }
                if (!SAVED_A11Y.containsKey(child)) {
                    SAVED_A11Y.put(child, child.getImportantForAccessibility());
                }
                child.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
            }
        }
    }

    private static void restoreUnderlyingA11y(ViewGroup root) {
        synchronized (SAVED_A11Y) {
            for (int i = 0; i < root.getChildCount(); i++) {
                View child = root.getChildAt(i);
                if (child == null) {
                    continue;
                }
                Integer orig = SAVED_A11Y.remove(child);
                if (orig != null) {
                    child.setImportantForAccessibility(orig);
                }
            }
        }
    }

    public static void applyActivityPolicies(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        applySecureFlagPolicy(activity.getWindow());
        enforceAppLockOverlay(activity);

        String className = activity.getClass().getName();
        if (SETTINGS_ACTIVITY_CLASS.equals(className)) {
            return;
        }

        InstagramAppearanceAndSystemHelpers.applyAmoledOverlay(activity);
        InstagramAppearanceAndSystemHelpers.applyRefreshRate(activity);
        InstagramAppearanceAndSystemHelpers.applyNightDimmer(activity);
        InstagramAppearanceAndSystemHelpers.checkConsciousGateOverlay(activity);

        Window win = activity.getWindow();
        if (win != null && InstagramSettings.isActive(InstagramPatchFeature.FORCE_SDR_DISPLAY) && Build.VERSION.SDK_INT >= 26) {
            InstagramAppearanceAndSystemHelpers.setColorMode(win, 0);
        }

        if (MAIN_ACTIVITY_NAME.equals(className) || className.contains("SignedOutFragmentActivity")) {
            InstagramAppearanceAndSystemHelpers.applyLiquidGlassToTabBar(activity);
            InstagramAppearanceAndSystemHelpers.maybeReplaceHomeHeader(activity);
            syncFloatingPill(activity);
        } else if (isSettingsHostActivity(className)) {
            injectSettingsEntryBanner(activity);
        }
    }

    private static volatile int startedActivitiesCount;

    public static void enforceAppLockOverlay(final Activity activity) {
        enforceAppLockOverlay(activity, null);
    }

    /**
     * Enforces an opaque PIN unlock screen over ANY Instagram or Extension activity when App Lock is enabled.
     * Optional {@code onUnlocked} callback runs strictly AFTER valid PIN verification so dialogs never float over the lock veil.
     */
    public static void enforceAppLockOverlay(final Activity activity, final Runnable onUnlocked) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        Window win = activity.getWindow();
        if (win == null) {
            return;
        }
        View decor = win.getDecorView();
        if (!(decor instanceof ViewGroup)) {
            return;
        }
        final ViewGroup root = (ViewGroup) decor;
        View existing = root.findViewWithTag(LOCK_OVERLAY_TAG);
        if (!InstagramSettings.isAppLockEnforced() || InstagramSettings.isCurrentlyUnlocked()) {
            if (existing != null) {
                root.removeView(existing);
            }
            restoreUnderlyingA11y(root);
            applySecureFlagPolicy(win);
            if (onUnlocked != null) {
                onUnlocked.run();
            }
            return;
        }
        InstagramSettingsDialog.dismissForActivity(activity);
        applySecureFlagPolicy(win);
        hideUnderlyingA11y(root);
        if (existing != null) {
            existing.bringToFront();
            existing.requestFocus();
            return;
        }

        float dp = activity.getResources().getDisplayMetrics().density;
        final LinearLayout veil = new LinearLayout(activity);
        veil.setTag(LOCK_OVERLAY_TAG);
        veil.setOrientation(LinearLayout.VERTICAL);
        veil.setGravity(Gravity.CENTER);
        veil.setBackgroundColor(0xFF060914);
        veil.setPadding((int) (32 * dp), (int) (32 * dp), (int) (32 * dp), (int) (32 * dp));
        veil.setClickable(true);
        veil.setFocusable(true);
        veil.setFocusableInTouchMode(true);
        veil.setElevation(24 * dp);
        veil.setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                if (keyCode == KeyEvent.KEYCODE_BACK) {
                    if (event != null && event.getAction() == KeyEvent.ACTION_UP) {
                        try {
                            activity.moveTaskToBack(true);
                        } catch (Throwable ignored) {
                        }
                    }
                    return true;
                }
                return false;
            }
        });

        TextView title = new TextView(activity);
        title.setText(InstagramI18n.t("Instagram X0R đang khóa", "Instagram X0R Locked"));
        title.setTextColor(Color.WHITE);
        title.setTextSize(20f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER);
        veil.addView(title);

        final TextView status = new TextView(activity);
        status.setText(InstagramI18n.t("Nhập mã PIN để tiếp tục", "Enter your PIN to unlock"));
        status.setTextColor(0xFF94A3B8);
        status.setTextSize(13f);
        status.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams stLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        stLp.topMargin = (int) (8 * dp);
        stLp.bottomMargin = (int) (18 * dp);
        status.setLayoutParams(stLp);
        veil.addView(status);

        final EditText pinInput = new EditText(activity);
        pinInput.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        pinInput.setTextColor(Color.WHITE);
        pinInput.setHintTextColor(0xFF64748B);
        pinInput.setHint(InstagramI18n.t("Mã PIN (4–16 chữ số)", "PIN (4–16 digits)"));
        pinInput.setGravity(Gravity.CENTER);
        GradientDrawable inBg = new GradientDrawable();
        inBg.setColor(0xFF121A2E);
        inBg.setCornerRadius(12 * dp);
        inBg.setStroke((int) Math.max(1f, dp), 0x44FFFFFF);
        pinInput.setBackground(inBg);
        pinInput.setPadding((int) (16 * dp), (int) (12 * dp), (int) (16 * dp), (int) (12 * dp));
        LinearLayout.LayoutParams inLp = new LinearLayout.LayoutParams(
                (int) (240 * dp), ViewGroup.LayoutParams.WRAP_CONTENT);
        pinInput.setLayoutParams(inLp);
        veil.addView(pinInput);

        TextView unlockBtn = new TextView(activity);
        unlockBtn.setText(InstagramI18n.t("Mở khóa", "Unlock"));
        unlockBtn.setTextColor(Color.WHITE);
        unlockBtn.setTextSize(14f);
        unlockBtn.setTypeface(Typeface.DEFAULT_BOLD);
        unlockBtn.setGravity(Gravity.CENTER);
        GradientDrawable btnBg = new GradientDrawable();
        btnBg.setColor(InstagramSettings.getAccentColorInt());
        btnBg.setCornerRadius(14 * dp);
        unlockBtn.setBackground(btnBg);
        unlockBtn.setPadding((int) (28 * dp), (int) (11 * dp), (int) (28 * dp), (int) (11 * dp));
        LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        btnLp.topMargin = (int) (16 * dp);
        unlockBtn.setLayoutParams(btnLp);
        unlockBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                long lockSec = InstagramSettings.getPinLockoutRemainingSeconds();
                if (lockSec > 0L) {
                    status.setTextColor(0xFFFCA5A5);
                    status.setText(InstagramI18n.t(
                            "Thử sai quá nhiều lần. Đợi " + lockSec + " giây.",
                            "Too many attempts. Wait " + lockSec + " seconds."
                    ));
                    return;
                }
                if (InstagramSettings.verifyPin(pinInput.getText().toString())) {
                    root.removeView(veil);
                    restoreUnderlyingA11y(root);
                    applySecureFlagPolicy(win);
                    if (onUnlocked != null) {
                        onUnlocked.run();
                    }
                } else {
                    pinInput.setText("");
                    long newLock = InstagramSettings.getPinLockoutRemainingSeconds();
                    status.setTextColor(0xFFFCA5A5);
                    status.setText(newLock > 0L
                            ? InstagramI18n.t("Tạm khóa " + newLock + " giây.", "Locked for " + newLock + " seconds.")
                            : InstagramI18n.t("Mã PIN không đúng.", "Incorrect PIN."));
                }
            }
        });
        veil.addView(unlockBtn);

        root.addView(veil, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
        veil.requestFocus();
    }

    private static boolean isSettingsHostActivity(String className) {
        return className.contains("Settings") && className.startsWith("com.instagram.");
    }

    private static void syncFloatingPill(final Activity activity) {
        Window win = activity.getWindow();
        if (win == null) {
            return;
        }
        View decor = win.getDecorView();
        if (!(decor instanceof ViewGroup)) {
            return;
        }
        ViewGroup root = (ViewGroup) decor;
        View existing = root.findViewWithTag(PILL_TAG);
        if (!InstagramSettings.isFloatingPillVisible()) {
            if (existing != null) {
                root.removeView(existing);
            }
            return;
        }
        float dp = activity.getResources().getDisplayMetrics().density;
        int accent = InstagramSettings.getAccentColorInt();
        if (existing instanceof TextView) {
            existing.setContentDescription(InstagramI18n.t("Mở cài đặt Instagram X0R", "Open Instagram X0R Settings"));
            GradientDrawable bg = new GradientDrawable(
                    GradientDrawable.Orientation.TL_BR,
                    new int[]{0xDD141B2D, (0xDD000000 | (accent & 0x00FFFFFF))}
            );
            bg.setCornerRadius(16 * dp);
            bg.setStroke((int) Math.max(1f, dp), 0x44FFFFFF);
            existing.setBackground(bg);
            existing.bringToFront();
            return;
        }
        final TextView pill = new TextView(activity);
        pill.setTag(PILL_TAG);
        pill.setText("\u2699 X0R");
        pill.setTextColor(Color.WHITE);
        pill.setTextSize(11.5f);
        pill.setTypeface(Typeface.DEFAULT_BOLD);
        pill.setPadding((int) (10 * dp), (int) (5 * dp), (int) (10 * dp), (int) (5 * dp));
        GradientDrawable bg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{0xDD141B2D, (0xDD000000 | (accent & 0x00FFFFFF))}
        );
        bg.setCornerRadius(16 * dp);
        bg.setStroke((int) Math.max(1f, dp), 0x44FFFFFF);
        pill.setBackground(bg);
        pill.setElevation(8 * dp);
        pill.setContentDescription(InstagramI18n.t("Mở cài đặt Instagram X0R", "Open Instagram X0R Settings"));
        pill.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (InstagramSettings.isAppLockEnforced() && !InstagramSettings.isCurrentlyUnlocked()) {
                    enforceAppLockOverlay(activity);
                    return;
                }
                InstagramSettingsDialog.show(activity, null);
            }
        });

        final FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.END
        );
        lp.topMargin = (int) (46 * dp);
        lp.rightMargin = (int) (12 * dp);
        pill.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                int topInset = insets.getSystemWindowInsetTop();
                FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) v.getLayoutParams();
                if (params != null && topInset > 0) {
                    int target = topInset + (int) (6 * activity.getResources().getDisplayMetrics().density);
                    if (params.topMargin != target) {
                        params.topMargin = target;
                        v.setLayoutParams(params);
                    }
                }
                return insets;
            }
        });
        root.addView(pill, lp);
    }

    private static void injectSettingsEntryBanner(final Activity activity) {
        Window win = activity.getWindow();
        if (win == null) {
            return;
        }
        View decor = win.getDecorView();
        if (!(decor instanceof ViewGroup)) {
            return;
        }
        ViewGroup root = (ViewGroup) decor;
        String bannerText = "\u2699 Instagram X0R \u2022 " + InstagramI18n.t("Cài đặt nâng cao", "Advanced Settings");
        View existing = root.findViewWithTag(BANNER_TAG);
        if (existing instanceof TextView) {
            ((TextView) existing).setText(bannerText);
            return;
        }
        float dp = activity.getResources().getDisplayMetrics().density;
        int accent = InstagramSettings.getAccentColorInt();
        TextView banner = new TextView(activity);
        banner.setTag(BANNER_TAG);
        banner.setText(bannerText);
        banner.setTextColor(Color.WHITE);
        banner.setTextSize(13f);
        banner.setTypeface(Typeface.DEFAULT_BOLD);
        banner.setPadding((int) (16 * dp), (int) (10 * dp), (int) (16 * dp), (int) (10 * dp));
        GradientDrawable bg = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{0xEE833AB4, (0xEE000000 | (accent & 0x00FFFFFF)), 0xEEF77737}
        );
        bg.setCornerRadius(20 * dp);
        bg.setStroke((int) Math.max(1f, dp), 0x44FFFFFF);
        banner.setBackground(bg);
        banner.setElevation(10 * dp);
        banner.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (InstagramSettings.isAppLockEnforced() && !InstagramSettings.isCurrentlyUnlocked()) {
                    enforceAppLockOverlay(activity, new Runnable() {
                        @Override
                        public void run() {
                            InstagramSettingsDialog.show(activity, null);
                        }
                    });
                } else {
                    InstagramSettingsDialog.show(activity, null);
                }
            }
        });
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.END
        );
        lp.bottomMargin = (int) (24 * dp);
        lp.rightMargin = (int) (16 * dp);
        root.addView(banner, lp);
    }

    private static final class UnifiedLifecycleDispatcher implements Application.ActivityLifecycleCallbacks {
        @Override
        public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
            applySecureFlagPolicy(activity.getWindow());
            if (!SETTINGS_ACTIVITY_CLASS.equals(activity.getClass().getName())) {
                InstagramAppearanceAndSystemHelpers.applyAmoledThemeStyle(activity);
                InstagramAppearanceAndSystemHelpers.applyAmoledOverlay(activity);
            }
        }

        @Override
        public void onActivityStarted(Activity activity) {
            int prev = startedActivitiesCount;
            startedActivitiesCount = prev + 1;
            if (prev == 0) {
                InstagramSettings.onAppForegrounded();
            }
        }

        @Override
        public void onActivityResumed(Activity activity) {
            currentResumedRef = new WeakReference<>(activity);
            InstagramLogger.markStableSessionIfEligible();
            if (!SETTINGS_ACTIVITY_CLASS.equals(activity.getClass().getName())) {
                InstagramAppearanceAndSystemHelpers.onActivityForegroundResumed(activity);
            }
            applyActivityPolicies(activity);
        }

        @Override
        public void onActivityPaused(Activity activity) {
            if (!SETTINGS_ACTIVITY_CLASS.equals(activity.getClass().getName())) {
                InstagramAppearanceAndSystemHelpers.onActivityForegroundPaused();
            }
        }

        @Override
        public void onActivityStopped(Activity activity) {
            int next = Math.max(0, startedActivitiesCount - 1);
            startedActivitiesCount = next;
            if (next == 0) {
                InstagramSettings.onAppBackgrounded();
            }
        }

        @Override
        public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
        }

        @Override
        public void onActivityDestroyed(Activity activity) {
            Activity cur = currentResumedRef.get();
            if (cur == activity) {
                currentResumedRef = new WeakReference<>(null);
            }
            InstagramSettingsDialog.dismissForActivity(activity);
            InstagramInteractionGuards.dismissForActivity(activity);
        }
    }
}
