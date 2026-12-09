package app.zaxor.extension.instagram;

import android.app.Activity;
import android.app.Application;
import android.app.KeyguardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Icon;
import android.hardware.biometrics.BiometricManager;
import android.hardware.biometrics.BiometricPrompt;
import android.hardware.fingerprint.FingerprintManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.CancellationSignal;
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
import java.util.Locale;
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
    private static final int LOCK_PENDING_CB_TAG = 0x5A584C43; // "ZXLC"

    private static volatile Application application;
    private static volatile Context baseContext;
    private static volatile boolean initialized = false;
    private static volatile WeakReference<Activity> currentResumedRef = new WeakReference<>(null);
    private static volatile ProxySelector systemDefaultProxySelector = null;
    private static volatile boolean proxyPropsSnapshotted = false;
    private static volatile boolean proxyPropsOwnedByUs = false;
    private static final String[] PROXY_PROP_KEYS = new String[]{
            "http.proxyHost", "http.proxyPort",
            "https.proxyHost", "https.proxyPort",
            "socksProxyHost", "socksProxyPort",
            "http.nonProxyHosts",
    };
    private static final String[] ORIGINAL_PROXY_PROPS = new String[PROXY_PROP_KEYS.length];
    private static final WeakHashMap<Window, Boolean> LOCK_ADDED_SECURE = new WeakHashMap<>();
    private static final WeakHashMap<View, Integer> SAVED_A11Y = new WeakHashMap<>();

    public static boolean isAppLocked() {
        return InstagramSettings.isAppLockEnforced() && !InstagramSettings.isCurrentlyUnlocked();
    }

    private InstagramRuntime() {
    }

    /**
     * Hooked at entry of InstagramAppShell.attachBaseContext(Context) so getAppContext() is non-null
     * before DexStore / RuntimeInternals.mprotectExecCode() runs during cold start.
     */
    public static void onAttachBaseContext(Context ctx) {
        if (ctx != null && baseContext == null) {
            baseContext = ctx;
        }
    }

    public static Context getAppContext() {
        Application app = application;
        return app != null ? app : baseContext;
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
        InstagramWaveOSystemInnovationsHelpers.onApplicationCreate(app);
        publishLocalizedShortcut(app);
        app.registerActivityLifecycleCallbacks(new UnifiedLifecycleDispatcher());
        InstagramLogger.info("Instagram X0R runtime ready (" + InstagramSettings.getAppliedCount() + " patches applied)");
    }

    private static void snapshotProxyPropsOnce() {
        if (proxyPropsSnapshotted) return;
        for (int i = 0; i < PROXY_PROP_KEYS.length; i++) {
            ORIGINAL_PROXY_PROPS[i] = System.getProperty(PROXY_PROP_KEYS[i]);
        }
        proxyPropsSnapshotted = true;
    }

    private static void restoreOwnedProxyProps() {
        if (!proxyPropsOwnedByUs) return;
        proxyPropsOwnedByUs = false;
        for (int i = 0; i < PROXY_PROP_KEYS.length; i++) {
            String orig = ORIGINAL_PROXY_PROPS[i];
            if (orig == null) {
                System.clearProperty(PROXY_PROP_KEYS[i]);
            } else {
                System.setProperty(PROXY_PROP_KEYS[i], orig);
            }
        }
    }

    /**
     * Installs or restores JVM ProxySelector for per-app HTTP / SOCKS5 proxy routing (non-root).
     */
    /** Pure-JVM zero-DNS RFC loopback check so local sockets never route through a remote proxy while public 127.* domains never leak. */
    static boolean isLoopbackHost(String host) {
        if (host == null || host.isEmpty()) {
            return false;
        }
        String h = host.trim().toLowerCase(java.util.Locale.US);
        boolean bracketed = h.startsWith("[") && h.endsWith("]") && h.length() > 2;
        if (bracketed) {
            h = h.substring(1, h.length() - 1);
        }
        if (h.isEmpty()) {
            return false;
        }
        int pct = h.indexOf('%');
        if (pct > 0 && h.indexOf(':') >= 0) {
            h = h.substring(0, pct);
        }
        if (!bracketed && h.indexOf(':') < 0) {
            String name = h.endsWith(".") ? h.substring(0, h.length() - 1) : h;
            if ("localhost".equals(name) || (name.endsWith(".localhost") && name.length() > ".localhost".length())) {
                return true;
            }
        }
        int[] v4 = parseIpv4Octets(h);
        if (v4 != null) {
            return v4[0] == 127;
        }
        return isIpv6LoopbackLiteral(h);
    }

    private static int[] parseIpv4Octets(String s) {
        if (s == null || s.length() < 7 || s.length() > 15) return null;
        int[] out = new int[4];
        int octetIdx = 0;
        int partVal = 0;
        int partDigits = 0;
        for (int i = 0; i <= s.length(); i++) {
            char c = i < s.length() ? s.charAt(i) : '.';
            if (c == '.') {
                if (partDigits == 0 || partVal > 255 || octetIdx > 3) return null;
                out[octetIdx++] = partVal;
                partVal = 0;
                partDigits = 0;
            } else if (c >= '0' && c <= '9') {
                partVal = partVal * 10 + (c - '0');
                partDigits++;
                if (partDigits > 3 || partVal > 255) return null;
            } else {
                return null;
            }
        }
        return octetIdx == 4 ? out : null;
    }

    private static boolean isIpv6LoopbackLiteral(String s) {
        if (s == null || s.indexOf(':') < 0 || s.length() > 45) return false;
        byte[] bytes = parseIpv6Bytes(s);
        if (bytes == null) return false;
        boolean allZero15 = true;
        for (int i = 0; i < 15; i++) {
            if (bytes[i] != 0) {
                allZero15 = false;
                break;
            }
        }
        if (allZero15 && bytes[15] == 1) {
            return true;
        }
        for (int i = 0; i < 10; i++) {
            if (bytes[i] != 0) return false;
        }
        return (bytes[10] & 0xFF) == 0xFF
                && (bytes[11] & 0xFF) == 0xFF
                && (bytes[12] & 0xFF) == 127;
    }

    private static byte[] parseIpv6Bytes(String s) {
        int doubleColon = s.indexOf("::");
        if (doubleColon >= 0 && s.indexOf("::", doubleColon + 2) >= 0) {
            return null;
        }
        int[] head = new int[8];
        int[] tail = new int[8];
        int headLen = 0;
        int tailLen = 0;
        if (doubleColon < 0) {
            headLen = parseIpv6GroupList(s, head, true);
            if (headLen != 8) return null;
        } else {
            String left = s.substring(0, doubleColon);
            String right = s.substring(doubleColon + 2);
            if (!left.isEmpty()) {
                headLen = parseIpv6GroupList(left, head, false);
                if (headLen < 0) return null;
            }
            if (!right.isEmpty()) {
                tailLen = parseIpv6GroupList(right, tail, true);
                if (tailLen < 0) return null;
            }
            if (headLen + tailLen >= 8) return null;
        }
        byte[] out = new byte[16];
        int p = 0;
        for (int i = 0; i < headLen; i++) {
            out[p++] = (byte) ((head[i] >>> 8) & 0xFF);
            out[p++] = (byte) (head[i] & 0xFF);
        }
        int zeros = 8 - headLen - tailLen;
        p += zeros * 2;
        for (int i = 0; i < tailLen; i++) {
            out[p++] = (byte) ((tail[i] >>> 8) & 0xFF);
            out[p++] = (byte) (tail[i] & 0xFF);
        }
        return out;
    }

    private static int parseIpv6GroupList(String part, int[] dest, boolean allowTrailingIpv4) {
        if (part.startsWith(":") || part.endsWith(":")) return -1;
        String[] segs = part.split(":", -1);
        int count = 0;
        for (int i = 0; i < segs.length; i++) {
            String seg = segs[i];
            if (seg.isEmpty()) return -1;
            if (seg.indexOf('.') >= 0) {
                if (!allowTrailingIpv4 || i != segs.length - 1 || count + 2 > dest.length) return -1;
                int[] v4 = parseIpv4Octets(seg);
                if (v4 == null) return -1;
                dest[count++] = (v4[0] << 8) | v4[1];
                dest[count++] = (v4[2] << 8) | v4[3];
            } else {
                if (seg.length() > 4 || count >= dest.length) return -1;
                int val = 0;
                for (int j = 0; j < seg.length(); j++) {
                    int digit = Character.digit(seg.charAt(j), 16);
                    if (digit < 0) return -1;
                    val = (val << 4) | digit;
                }
                dest[count++] = val;
            }
        }
        return count;
    }

    public static synchronized void syncProxySelector() {
        try {
            if (systemDefaultProxySelector == null) {
                systemDefaultProxySelector = ProxySelector.getDefault();
            }
            if (!InstagramSettings.isActive(InstagramPatchFeature.APP_PROXY_ROUTER)) {
                restoreOwnedProxyProps();
                if (systemDefaultProxySelector != null) {
                    ProxySelector.setDefault(systemDefaultProxySelector);
                }
                return;
            }
            final String host = InstagramSettings.getProxyHost();
            final int port = InstagramSettings.getProxyPort();
            if (!InstagramSettings.isValidProxyHost(host) || port < 1 || port > 65535) {
                restoreOwnedProxyProps();
                if (systemDefaultProxySelector != null) {
                    ProxySelector.setDefault(systemDefaultProxySelector);
                }
                return;
            }
            snapshotProxyPropsOnce();
            proxyPropsOwnedByUs = true;
            final boolean isSocks = "SOCKS5".equalsIgnoreCase(InstagramSettings.getProxyType());
            final Proxy.Type pType = isSocks ? Proxy.Type.SOCKS : Proxy.Type.HTTP;
            String portStr = String.valueOf(port);
            if (isSocks) {
                System.clearProperty("http.proxyHost");
                System.clearProperty("http.proxyPort");
                System.clearProperty("https.proxyHost");
                System.clearProperty("https.proxyPort");
                System.setProperty("socksProxyHost", host);
                System.setProperty("socksProxyPort", portStr);
            } else {
                System.clearProperty("socksProxyHost");
                System.clearProperty("socksProxyPort");
                System.setProperty("http.proxyHost", host);
                System.setProperty("http.proxyPort", portStr);
                System.setProperty("https.proxyHost", host);
                System.setProperty("https.proxyPort", portStr);
            }
            System.setProperty("http.nonProxyHosts", "localhost|127.0.0.1|[::1]");
            final Proxy proxy = new Proxy(pType, InetSocketAddress.createUnresolved(host, port));
            final ProxySelector fallback = systemDefaultProxySelector;
            ProxySelector.setDefault(new ProxySelector() {
                @Override
                public List<Proxy> select(URI uri) {
                    if (uri == null || !InstagramSettings.isActive(InstagramPatchFeature.APP_PROXY_ROUTER)) {
                        return fallback != null ? fallback.select(uri) : Collections.singletonList(Proxy.NO_PROXY);
                    }
                    if (isLoopbackHost(uri.getHost())) {
                        return Collections.singletonList(Proxy.NO_PROXY);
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
            if ((win.getAttributes().flags & WindowManager.LayoutParams.FLAG_SECURE) == 0) {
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
        if (InstagramSettings.isAppLockEnforced() && !InstagramSettings.isCurrentlyUnlocked()) {
            // Enforce lock veil and return early so overlays/conscious-gate never attach over the veil
            enforceAppLockOverlay(activity);
            return;
        }
        enforceAppLockOverlay(activity);

        String className = activity.getClass().getName();
        if (SETTINGS_ACTIVITY_CLASS.equals(className)) {
            return;
        }

        InstagramAppearanceAndSystemHelpers.applyAmoledOverlay(activity);
        InstagramAppearanceAndSystemHelpers.applyRefreshRate(activity);
        InstagramAppearanceAndSystemHelpers.applyNightDimmer(activity);
        InstagramAppearanceAndSystemHelpers.checkConsciousGateOverlay(activity);
        InstagramWaveOSystemInnovationsHelpers.onActivityResumed(activity);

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
    private static final java.util.Map<Activity, Object> BACK_INVOKED_CALLBACKS =
            Collections.synchronizedMap(new java.util.WeakHashMap<>());
    private static final java.util.Map<Activity, Boolean> OWNED_RECENTS_GUARD =
            Collections.synchronizedMap(new java.util.WeakHashMap<>());

    private static void registerPredictiveBackGuard(final Activity activity) {
        if (Build.VERSION.SDK_INT < 33 || activity == null) {
            return;
        }
        if (BACK_INVOKED_CALLBACKS.containsKey(activity)) {
            return;
        }
        try {
            Class<?> cbClass = Class.forName("android.window.OnBackInvokedCallback");
            Object dispatcher = Activity.class.getMethod("getOnBackInvokedDispatcher").invoke(activity);
            if (dispatcher == null) {
                return;
            }
            final WeakReference<Activity> hostRef = new WeakReference<>(activity);
            Object cb = java.lang.reflect.Proxy.newProxyInstance(
                    cbClass.getClassLoader(),
                    new Class<?>[]{cbClass},
                    new java.lang.reflect.InvocationHandler() {
                        @Override
                        public Object invoke(Object proxy, java.lang.reflect.Method method, Object[] args) {
                            String name = method.getName();
                            if ("onBackInvoked".equals(name)) {
                                Activity a = hostRef.get();
                                if (a != null && !a.isFinishing() && !a.isDestroyed()) {
                                    try {
                                        a.moveTaskToBack(true);
                                    } catch (Throwable ignored) {
                                    }
                                }
                                return null;
                            }
                            if ("hashCode".equals(name)) return System.identityHashCode(proxy);
                            if ("equals".equals(name)) return args != null && args.length == 1 && proxy == args[0];
                            if ("toString".equals(name)) return "InstagramAppLockBackGuard";
                            return null;
                        }
                    }
            );
            dispatcher.getClass().getMethod("registerOnBackInvokedCallback", int.class, cbClass)
                    .invoke(dispatcher, 1000000, cb);
            BACK_INVOKED_CALLBACKS.put(activity, cb);
        } catch (Throwable ignored) {
        }
    }

    private static void unregisterPredictiveBackGuard(Activity activity) {
        if (activity == null || Build.VERSION.SDK_INT < 33) {
            return;
        }
        Object cb = BACK_INVOKED_CALLBACKS.remove(activity);
        if (cb == null) {
            return;
        }
        try {
            Class<?> cbClass = Class.forName("android.window.OnBackInvokedCallback");
            Object dispatcher = Activity.class.getMethod("getOnBackInvokedDispatcher").invoke(activity);
            if (dispatcher != null) {
                dispatcher.getClass().getMethod("unregisterOnBackInvokedCallback", cbClass).invoke(dispatcher, cb);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void syncRecentsGuard(Activity activity, boolean pausing) {
        if (activity == null) return;
        boolean enforced = InstagramSettings.isAppLockEnforced();
        if (Build.VERSION.SDK_INT >= 33) {
            try {
                if (enforced) {
                    activity.setRecentsScreenshotEnabled(false);
                    OWNED_RECENTS_GUARD.put(activity, Boolean.TRUE);
                } else if (Boolean.TRUE.equals(OWNED_RECENTS_GUARD.remove(activity))) {
                    activity.setRecentsScreenshotEnabled(true);
                }
            } catch (Throwable ignored) {
            }
        } else if (pausing && enforced) {
            Window w = activity.getWindow();
            if (w != null) {
                if ((w.getAttributes().flags & WindowManager.LayoutParams.FLAG_SECURE) == 0) {
                    synchronized (LOCK_ADDED_SECURE) {
                        LOCK_ADDED_SECURE.put(w, Boolean.TRUE);
                    }
                }
                w.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
            }
        }
    }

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
            unregisterPredictiveBackGuard(activity);
            if (existing != null) {
                root.removeView(existing);
            }
            restoreUnderlyingA11y(root);
            applySecureFlagPolicy(win);
            syncRecentsGuard(activity, false);
            if (onUnlocked != null) {
                onUnlocked.run();
            }
            return;
        }
        InstagramSettingsDialog.dismissForActivity(activity);
        InstagramMediaAndCreationHelpers.dismissForActivity(activity);
        InstagramInteractionGuards.dismissForActivity(activity);
        app.zaxor.aurora.AuroraComponents.dismissAllForActivity(activity);
        applySecureFlagPolicy(win);
        hideUnderlyingA11y(root);
        if (existing != null) {
            if (onUnlocked != null) {
                Object holder = existing.getTag(LOCK_PENDING_CB_TAG);
                if (holder instanceof Runnable[]) {
                    ((Runnable[]) holder)[0] = onUnlocked;
                }
            }
            existing.bringToFront();
            existing.requestFocus();
            registerPredictiveBackGuard(activity);
            return;
        }

        final Runnable[] pendingOnUnlocked = new Runnable[]{onUnlocked};
        float dp = activity.getResources().getDisplayMetrics().density;
        final LinearLayout veil = new LinearLayout(activity) {
            @Override
            public boolean dispatchKeyEvent(KeyEvent event) {
                if (event != null && event.getKeyCode() == KeyEvent.KEYCODE_BACK) {
                    if (event.getAction() == KeyEvent.ACTION_UP) {
                        try {
                            activity.moveTaskToBack(true);
                        } catch (Throwable ignored) {
                        }
                    }
                    return true;
                }
                return super.dispatchKeyEvent(event);
            }
        };
        veil.setTag(LOCK_OVERLAY_TAG);
        veil.setTag(LOCK_PENDING_CB_TAG, pendingOnUnlocked);
        veil.setOrientation(LinearLayout.VERTICAL);
        veil.setGravity(Gravity.CENTER);
        veil.setBackgroundColor(0xFF060914);
        veil.setPadding((int) (32 * dp), (int) (32 * dp), (int) (32 * dp), (int) (32 * dp));
        veil.setClickable(true);
        veil.setFocusable(true);
        veil.setFocusableInTouchMode(true);
        veil.setElevation(24 * dp);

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
        final CancellationSignal[] activeBioSignal = new CancellationSignal[1];
        veil.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
                CancellationSignal sig = activeBioSignal[0];
                if (sig != null && !sig.isCanceled()) {
                    try {
                        sig.cancel();
                    } catch (Throwable ignored) {
                    }
                }
                activeBioSignal[0] = null;
            }
        });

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
                    CancellationSignal sig = activeBioSignal[0];
                    if (sig != null && !sig.isCanceled()) {
                        try {
                            sig.cancel();
                        } catch (Throwable ignored) {
                        }
                    }
                    activeBioSignal[0] = null;
                    unregisterPredictiveBackGuard(activity);
                    root.removeView(veil);
                    restoreUnderlyingA11y(root);
                    applySecureFlagPolicy(win);
                    syncRecentsGuard(activity, false);
                    applyActivityPolicies(activity);
                    Runnable cb = pendingOnUnlocked[0];
                    pendingOnUnlocked[0] = null;
                    if (cb != null) {
                        cb.run();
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

        if (InstagramSettings.isAppLockBiometricsAllowed() && canOfferStrongBiometrics(activity)) {
            TextView bioBtn = new TextView(activity);
            bioBtn.setText(InstagramI18n.t("Mở bằng vân tay / sinh trắc mạnh", "Unlock with Strong Biometrics"));
            bioBtn.setTextColor(0xFFE2E8F0);
            bioBtn.setTextSize(13f);
            bioBtn.setTypeface(Typeface.DEFAULT_BOLD);
            bioBtn.setGravity(Gravity.CENTER);
            GradientDrawable bioBg = new GradientDrawable();
            bioBg.setColor(0xFF151E35);
            bioBg.setCornerRadius(14 * dp);
            bioBg.setStroke((int) Math.max(1f, dp), 0x44FFFFFF);
            bioBtn.setBackground(bioBg);
            bioBtn.setPadding((int) (22 * dp), (int) (10 * dp), (int) (22 * dp), (int) (10 * dp));
            LinearLayout.LayoutParams bioLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            bioLp.topMargin = (int) (12 * dp);
            bioBtn.setLayoutParams(bioLp);
            bioBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    launchBiometricUnlock(activity, root, veil, win, status, activeBioSignal, pendingOnUnlocked);
                }
            });
            veil.addView(bioBtn);
        }

        root.addView(veil, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
        veil.requestFocus();
        registerPredictiveBackGuard(activity);
    }

    @SuppressWarnings("deprecation")
    private static boolean canOfferStrongBiometrics(Activity activity) {
        if (activity == null || Build.VERSION.SDK_INT < 28) {
            return false;
        }
        try {
            if (Build.VERSION.SDK_INT >= 30) {
                return canOfferStrongBiometricsApi30(activity);
            }
            if (Build.VERSION.SDK_INT >= 29) {
                return canOfferBiometricsApi29(activity);
            }
            PackageManager pm = activity.getPackageManager();
            if (pm == null || !pm.hasSystemFeature(PackageManager.FEATURE_FINGERPRINT)) {
                return false;
            }
            FingerprintManager fm = (FingerprintManager) activity.getSystemService(Context.FINGERPRINT_SERVICE);
            return fm != null && fm.isHardwareDetected() && fm.hasEnrolledFingerprints();
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean canOfferBiometricsApi29(Activity activity) {
        BiometricManager bm = activity.getSystemService(BiometricManager.class);
        return bm != null && bm.canAuthenticate() == BiometricManager.BIOMETRIC_SUCCESS;
    }

    private static boolean canOfferStrongBiometricsApi30(Activity activity) {
        BiometricManager bm = activity.getSystemService(BiometricManager.class);
        if (bm == null) {
            return false;
        }
        return bm.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)
                == BiometricManager.BIOMETRIC_SUCCESS;
    }

    private static void launchBiometricUnlock(
            final Activity activity,
            final ViewGroup root,
            final View veil,
            final Window win,
            final TextView status,
            final CancellationSignal[] signalHolder,
            final Runnable[] pendingOnUnlocked
    ) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || Build.VERSION.SDK_INT < 28) {
            return;
        }
        if (!InstagramSettings.isAppLockBiometricsAllowed()) {
            return;
        }
        long lockSec = InstagramSettings.getPinLockoutRemainingSeconds();
        if (lockSec > 0L) {
            status.setTextColor(0xFFFCA5A5);
            status.setText(InstagramI18n.t(
                    "Thử sai quá nhiều lần. Đợi " + lockSec + " giây.",
                    "Too many attempts. Wait " + lockSec + " seconds."
            ));
            return;
        }
        try {
            CancellationSignal prev = signalHolder[0];
            if (prev != null && !prev.isCanceled()) {
                prev.cancel();
            }
            final CancellationSignal mySignal = new CancellationSignal();
            signalHolder[0] = mySignal;

            BiometricPrompt.Builder builder = new BiometricPrompt.Builder(activity)
                    .setTitle(InstagramI18n.t("Mở khóa Instagram X0R", "Unlock Instagram X0R"))
                    .setSubtitle(InstagramI18n.t("Xác thực sinh trắc học mạnh", "Verify with strong biometrics"))
                    .setNegativeButton(
                            InstagramI18n.t("Dùng mã PIN", "Use PIN"),
                            activity.getMainExecutor(),
                            new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                }
                            }
                    );
            if (Build.VERSION.SDK_INT >= 30) {
                configureBiometricBuilderApi30(builder);
            }
            BiometricPrompt prompt = builder.build();
            prompt.authenticate(mySignal, activity.getMainExecutor(), new BiometricPrompt.AuthenticationCallback() {
                @Override
                public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                    if (signalHolder[0] != mySignal || mySignal.isCanceled()) {
                        return;
                    }
                    signalHolder[0] = null;
                    if (!InstagramSettings.isAppLockEnforced()
                            || !InstagramSettings.isAppLockBiometricsAllowed()
                            || InstagramSettings.getPinLockoutRemainingSeconds() > 0L
                            || startedActivitiesCount <= 0
                            || activity.isFinishing()
                            || activity.isDestroyed()
                            || veil.getParent() != root
                            || !veil.isAttachedToWindow()) {
                        return;
                    }
                    InstagramSettings.markUnlockedNow();
                    unregisterPredictiveBackGuard(activity);
                    root.removeView(veil);
                    restoreUnderlyingA11y(root);
                    applySecureFlagPolicy(win);
                    syncRecentsGuard(activity, false);
                    applyActivityPolicies(activity);
                    Runnable cb = pendingOnUnlocked[0];
                    pendingOnUnlocked[0] = null;
                    if (cb != null) {
                        cb.run();
                    }
                }

                @Override
                public void onAuthenticationError(int errorCode, CharSequence errString) {
                    if (signalHolder[0] != mySignal || mySignal.isCanceled()) {
                        return;
                    }
                    signalHolder[0] = null;
                    if (activity.isFinishing() || activity.isDestroyed()) {
                        return;
                    }
                    // Ignore explicit cancel codes (BIOMETRIC_ERROR_CANCELED=5, USER_CANCELED=10, NEGATIVE=13)
                    if (errorCode == 5 || errorCode == 10 || errorCode == 13) {
                        return;
                    }
                    if (errString != null && errString.length() > 0) {
                        status.setTextColor(0xFFFCA5A5);
                        status.setText(errString.toString());
                    }
                }

                @Override
                public void onAuthenticationFailed() {
                    if (signalHolder[0] != mySignal || mySignal.isCanceled()
                            || activity.isFinishing() || activity.isDestroyed()) {
                        return;
                    }
                    status.setTextColor(0xFFFCA5A5);
                    status.setText(InstagramI18n.t(
                            "Không khớp sinh trắc học, thử lại hoặc nhập mã PIN.",
                            "Biometrics not recognized. Try again or enter PIN."
                    ));
                }
            });
        } catch (Throwable t) {
            InstagramLogger.error("launchBiometricUnlock failed", t);
            if (!activity.isFinishing() && !activity.isDestroyed()) {
                status.setTextColor(0xFFFCA5A5);
                status.setText(InstagramI18n.t("Hãy nhập mã PIN để mở khóa.", "Please enter your PIN to unlock."));
            }
        }
    }

    private static void configureBiometricBuilderApi30(BiometricPrompt.Builder builder) {
        builder.setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG);
        builder.setConfirmationRequired(true);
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
            if (InstagramSettings.isAppLockEnforced() && !InstagramSettings.isCurrentlyUnlocked()) {
                enforceAppLockOverlay(activity);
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
            syncRecentsGuard(activity, true);
            InstagramWaveTInnovationsHelpers.onActivityPaused(activity);
            if (!SETTINGS_ACTIVITY_CLASS.equals(activity.getClass().getName())) {
                InstagramAppearanceAndSystemHelpers.onActivityForegroundPaused();
            }
        }

        @Override
        public void onActivityStopped(Activity activity) {
            int next = Math.max(0, startedActivitiesCount - 1);
            startedActivitiesCount = next;
            if (activity != null && activity.isChangingConfigurations()) {
                return;
            }
            if (next == 0) {
                InstagramSettings.onAppBackgrounded();
            }
        }

        @Override
        public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
        }

        @Override
        public void onActivityDestroyed(Activity activity) {
            unregisterPredictiveBackGuard(activity);
            OWNED_RECENTS_GUARD.remove(activity);
            Activity cur = currentResumedRef.get();
            if (cur == activity) {
                currentResumedRef = new WeakReference<>(null);
            }
            InstagramAppearanceAndSystemHelpers.unregisterPredictiveDoubleBack(activity);
            InstagramSettingsDialog.dismissForActivity(activity);
            InstagramMediaAndCreationHelpers.dismissForActivity(activity);
            InstagramInteractionGuards.dismissForActivity(activity);
        }
    }
}
