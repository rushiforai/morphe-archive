package org.ungoogled.ui;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.Bundle;
import app.zaxor.extension.maps.MapsI18n;
import app.zaxor.extension.maps.MapsWindowSecurity;

/**
 * microG Maps' runtime half (Add microG support). Maps signs in, syncs and gets
 * its push messages through microG instead of Google Play services: the patch points
 * every Play services name in Maps' code and manifest at microG's package, and the
 * manifest tells microG which app to vouch for (the stock package and certificate).
 *
 * Two microG apps are in use and both install as app.revanced.android.gms:
 * ReVanced GmsCore answers Google's own service actions, MicroG-RE renamed some of
 * them under app.revanced -- the location service among them -- so that one is
 * picked at runtime.
 */
public final class MicroG {
    static final String PACKAGE = "app.revanced.android.gms";
    static final String GOOGLE_LOCATION_ACTION = "com.google.android.location.internal.GoogleLocationManagerService.START";
    static final String RENAMED_LOCATION_ACTION = "app.revanced.android.location.internal.GoogleLocationManagerService.START";
    private static final String DOWNLOAD = "https://github.com/MorpheApp/MicroG-RE/releases";

    private static volatile boolean tracked, asked;

    private MicroG() {}

    /** microG is installed and enabled. */
    static boolean installed(Context c) {
        try {
            return c.getPackageManager().getApplicationInfo(PACKAGE, 0).enabled;
        } catch (Throwable t) {
            return false;
        }
    }

    /**
     * In place of Maps' two location-service action getters: the action the installed
     * microG answers. Not cached -- microG can be swapped or updated while Maps runs.
     */
    public static String locationAction() {
        Context c = Shapes.appContext();
        if (c == null) return GOOGLE_LOCATION_ACTION;
        try {
            PackageManager pm = c.getPackageManager();
            if (answers(pm, GOOGLE_LOCATION_ACTION)) return GOOGLE_LOCATION_ACTION;
            if (answers(pm, RENAMED_LOCATION_ACTION)) return RENAMED_LOCATION_ACTION;
        } catch (Throwable ignored) {}
        return GOOGLE_LOCATION_ACTION;
    }

    /**
     * In place of a Play services client's service action, for the services MicroG-RE answers
     * only under app.revanced names -- Location sharing's reporter and location reporting
     * (issue #30): the name the installed microG answers, Google's own first (ReVanced GmsCore).
     */
    public static String serviceAction(String google) {
        Context c = Shapes.appContext();
        if (c == null || !google.startsWith(PLAY_SERVICES + ".")) return google;
        try {
            PackageManager pm = c.getPackageManager();
            if (answers(pm, google)) return google;
            String renamed = PACKAGE + google.substring(PLAY_SERVICES.length());
            if (answers(pm, renamed)) return renamed;
        } catch (Throwable ignored) {}
        return google;
    }

    /**
     * microG can stand in for Play services' location service: it is installed and answers it under
     * either name. ReVanced GmsCore has no location service of its own.
     */
    static boolean locationService(Context c) {
        try {
            if (!installed(c)) return false;
            PackageManager pm = c.getPackageManager();
            return answers(pm, GOOGLE_LOCATION_ACTION) || answers(pm, RENAMED_LOCATION_ACTION);
        } catch (Throwable t) {
            return false;
        }
    }

    private static boolean answers(PackageManager pm, String action) {
        ResolveInfo r = pm.resolveService(new Intent(action).setPackage(PACKAGE), 0);
        return r != null && r.serviceInfo != null && r.serviceInfo.exported && r.serviceInfo.enabled
                && PACKAGE.equals(r.serviceInfo.packageName);
    }

    /**
     * In place of a Play services screen's action, for the screens MicroG-RE opens only under
     * app.revanced names -- Location sharing's settings, behind the gear on its screen and in
     * Settings (issue #30): the name the installed microG answers, Google's own first.
     */
    public static String activityAction(String google) {
        Context c = Shapes.appContext();
        if (c == null || !google.startsWith(PLAY_SERVICES + ".")) return google;
        try {
            PackageManager pm = c.getPackageManager();
            if (opens(pm, google)) return google;
            String renamed = PACKAGE + google.substring(PLAY_SERVICES.length());
            if (opens(pm, renamed)) return renamed;
        } catch (Throwable ignored) {}
        return google;
    }

    private static boolean opens(PackageManager pm, String action) {
        ResolveInfo r = pm.resolveActivity(new Intent(action).setPackage(PACKAGE), PackageManager.MATCH_DEFAULT_ONLY);
        return r != null && r.activityInfo != null && r.activityInfo.exported && r.activityInfo.enabled
                && PACKAGE.equals(r.activityInfo.packageName);
    }

    /** Google's own Play services. */
    private static final String PLAY_SERVICES = "com.google.android.gms";
    private static volatile String modules;   // decided at process start

    /** From Shapes.processStart, before anything in Maps runs: where Play services modules come from. */
    static void processStart(Context c) {
        modules = playServicesPresent(c) ? PLAY_SERVICES : PACKAGE;
    }

    /** Google's Play services is installed, enabled or not. */
    private static boolean playServicesPresent(Context c) {
        try {
            c.getPackageManager().getApplicationInfo(PLAY_SERVICES, PackageManager.MATCH_DISABLED_COMPONENTS);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    /**
     * In place of the Play services package in Maps' module loader (DynamiteModule): Google's
     * own Play services whenever it is installed, and microG only on phones without it. Its
     * modules are code Maps runs in its own process -- Cronet, certificate checks, the security
     * provider -- not account services, which stay with microG. ReVanced GmsCore builds
     * modules from Google's Play services APK whenever that is installed, without the context
     * Google's own loader sets up: on Play services 26.36 its Cronet started but no request
     * ever finished, and Maps sat on its splash screen. A disabled Play services offers no
     * modules, which Maps handles as on a phone without any.
     */
    public static String modulesPackage() {
        String m = modules;
        if (m == null) {
            Context c = Shapes.appContext();
            m = c != null && playServicesPresent(c) ? PLAY_SERVICES : PACKAGE;
            if (c != null) modules = m;
        }
        return m;
    }

    /** The module provider's authority in [modulesPackage]. */
    public static String modulesAuthority() {
        return modulesPackage() + ".chimera";
    }

    /**
     * In place of Maps' instantiation of a Play services module's class (DynamiteModule's
     * instantiate): the same, except that a class which throws while it is constructed counts
     * as a missing module -- Maps' own module exception, [failure], which every caller handles
     * -- instead of crashing Maps. ReVanced GmsCore builds modules from Google's Play services
     * APK whenever Google's is installed too, and outside Google's own module loader Play
     * services 26.36's GoogleCertificatesImpl throws "Missing DynamiteApplicationContext".
     */
    public static android.os.IBinder moduleObject(ClassLoader loader, String name, Class<?> failure) {
        try {
            return (android.os.IBinder) loader.loadClass(name).newInstance();
        } catch (VirtualMachineError e) {
            throw e;
        } catch (Throwable t) {
            android.util.Log.w("UA", "Play services module class " + name + " did not load", t);
            Throwable missing;
            try {
                missing = (Throwable) failure.getConstructor(String.class, Throwable.class)
                        .newInstance("Failed to instantiate module class: " + name, t);
            } catch (Throwable reflection) {
                missing = new IllegalStateException(t);
            }
            throw MicroG.<RuntimeException>sneaky(missing);
        }
    }

    private static volatile java.util.concurrent.Executor binds;

    /**
     * The executor Maps' Google-auth helper connects to the token service on, in place of none,
     * which means the main thread. On its first start Maps waits on its main thread for each
     * Google account's id (the "Make it your map" page), and that id comes over a connection
     * delivered on the main thread: with an account in microG, Maps froze on its splash screen.
     */
    public static java.util.concurrent.Executor bindExecutor() {
        java.util.concurrent.Executor e = binds;
        if (e == null) {
            synchronized (MicroG.class) {
                if (binds == null) {
                    binds = java.util.concurrent.Executors.newSingleThreadExecutor(r -> {
                        Thread t = new Thread(r, "UA-gms-bind");
                        t.setDaemon(true);
                        return t;
                    });
                }
                e = binds;
            }
        }
        return e;
    }

    /**
     * In place of the auth helper's wait for the token service, which had no time limit: a
     * service that never connects (microG turning Maps away, say) now fails after 15 s as an
     * unreachable service, which Maps handles, instead of holding Maps forever.
     */
    public static Object takeService(java.util.concurrent.BlockingQueue<?> queue) {
        try {
            Object service = queue.poll(15, java.util.concurrent.TimeUnit.SECONDS);
            if (service == null) {
                throw MicroG.<RuntimeException>sneaky(new java.util.concurrent.TimeoutException("the token service did not connect"));
            }
            return service;
        } catch (InterruptedException e) {
            throw MicroG.<RuntimeException>sneaky(e);
        }
    }

    /** Rewritten by the patch: the name of Play services' Status.startResolutionForResult(Activity, int). */
    static String resolveMethod() { return ""; }

    /**
     * In place of Maps' Status.startResolutionForResult -- the "turn on location" request, and Play
     * services' resolvable errors: MicroG-RE answers the location settings check with a dialog under
     * Google's action in its own package, which it does not answer, and the ActivityNotFoundException
     * crashed Maps when my location was tapped with Android's location off (issue #27). Android's own
     * location settings open instead while location is off; otherwise nothing happens. Every other
     * failure goes to Maps as before.
     */
    public static void resolve(Object status, Activity activity, int requestCode) {
        if (!startResolution(status, activity, requestCode) && !locationOn(activity)) openLocationSettings(activity);
    }

    /**
     * As resolve(), for Maps' own location settings check, which my location runs first (issue
     * #30): MicroG-RE answers it "resolution required" while Android's location is off, and also
     * while MicroG-RE itself has no location permission, and then its dialog cannot open. Android
     * answers the failed start as a cancelled dialog, and with location on my location did
     * nothing. Maps now gets the answer the dialog gives when accepted -- here, before Android's,
     * which then finds the check already settled -- and carries on with the location it has.
     */
    public static void resolveLocation(Object status, Activity activity, int requestCode) {
        if (startResolution(status, activity, requestCode)) return;
        if (!locationOn(activity)) {
            openLocationSettings(activity);
            return;
        }
        try {
            java.lang.reflect.Method result = Activity.class.getDeclaredMethod("onActivityResult", int.class, int.class, Intent.class);
            result.setAccessible(true);
            result.invoke(activity, requestCode, Activity.RESULT_OK, null);
        } catch (Throwable t) {
            android.util.Log.w("UA", "location check answer", t);
        }
    }

    /**
     * In place of Activity.startIntentSenderForResult inside AndroidX ActivityResultRegistry.onLaunch:
     * MicroG-RE 7.2.1-7.3.0 can return a resolution PendingIntent with no matching Activity, throwing
     * ActivityNotFoundException where ActivityResultRegistry expects IntentSender.SendIntentException.
     * Converting it cleanly delivers RESULT_CANCELED without crashing Maps.
     */
    public static void startIntentSenderForResult(
            Activity activity,
            android.content.IntentSender intent,
            int requestCode,
            Intent fillInIntent,
            int flagsMask,
            int flagsValues,
            int extraFlags,
            Bundle options) throws android.content.IntentSender.SendIntentException {
        try {
            activity.startIntentSenderForResult(
                    intent, requestCode, fillInIntent, flagsMask, flagsValues, extraFlags, options);
        } catch (android.content.ActivityNotFoundException e) {
            android.util.Log.w("UA", "Play services IntentSender has no activity; request=" + requestCode, e);
            throw new android.content.IntentSender.SendIntentException(e);
        }
    }

    /** Status.startResolutionForResult(activity, requestCode); false when its screen does not exist. */
    private static boolean startResolution(Object status, Activity activity, int requestCode) {
        try {
            status.getClass().getMethod(resolveMethod(), Activity.class, int.class).invoke(status, activity, requestCode);
            return true;
        } catch (java.lang.reflect.InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (!(cause instanceof android.content.ActivityNotFoundException)) throw MicroG.<RuntimeException>sneaky(cause);
            android.util.Log.w("UA", "Play services resolution has no screen", cause);
            return false;
        } catch (ReflectiveOperationException e) {
            throw MicroG.<RuntimeException>sneaky(e);
        }
    }

    private static void openLocationSettings(Activity activity) {
        try {
            activity.startActivity(new Intent(android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS));
        } catch (Throwable ignored) {}
    }

    private static final String KEY_NOTICE_ACCEPTED = "location_sharing_notice_accepted";

    /**
     * Maps telling Play services that [account] accepted Location sharing's notice ("Updates to
     * Google Location Sharing", issue #30). Maps keeps its banner up until Play services reports
     * the notice acknowledged, and MicroG-RE keeps no record of it, so the banner could never be
     * dismissed: the acceptance is kept here.
     */
    public static void acceptNotice(android.accounts.Account account) {
        try {
            Context c = Shapes.appContext();
            if (c == null || account == null || account.name == null) return;
            SharedPreferences prefs = c.getSharedPreferences(Shapes.PREFS, Context.MODE_PRIVATE);
            java.util.Set<String> names = new java.util.HashSet<>(prefs.getStringSet(KEY_NOTICE_ACCEPTED, java.util.Collections.emptySet()));
            if (names.add(account.name)) prefs.edit().putStringSet(KEY_NOTICE_ACCEPTED, names).apply();
        } catch (Throwable t) {
            android.util.Log.w("UA", "notice accepted", t);
        }
    }

    /** In Maps' "has this account acknowledged the notice" check: yes once it was accepted here. */
    public static boolean noticeAccepted(Object account) {
        try {
            Context c = Shapes.appContext();
            if (c == null || !(account instanceof android.accounts.Account)) return false;
            return c.getSharedPreferences(Shapes.PREFS, Context.MODE_PRIVATE)
                    .getStringSet(KEY_NOTICE_ACCEPTED, java.util.Collections.emptySet())
                    .contains(((android.accounts.Account) account).name);
        } catch (Throwable t) {
            return false;
        }
    }

    private static boolean locationOn(Context c) {
        try {
            android.location.LocationManager lm = c.getSystemService(android.location.LocationManager.class);
            return lm != null && lm.isLocationEnabled();
        } catch (Throwable t) {
            return true;
        }
    }

    /** Throws a checked exception (Maps' module exception) from code that does not declare it. */
    @SuppressWarnings("unchecked")
    private static <T extends Throwable> T sneaky(Throwable t) throws T {
        throw (T) t;
    }

    private static volatile Boolean cronet;   // null = not tried yet

    /**
     * In place of Play services' Cronet provider's answer to isEnabled(), which is
     * {@code installed}: whether it can really build an engine. microG hands Maps its
     * Cronet as a module, and ReVanced GmsCore builds that module from Google's Play
     * services APK whenever Google's is installed as well -- an APK without the
     * engine, so createBuilder() threw and Maps died at start. A provider that cannot
     * build one says it is not there, and Maps takes its next: the Java one it bundles.
     * Tried once per process; the module does not change while Maps runs.
     */
    public static boolean cronetUsable(Object provider, boolean installed) {
        if (!installed) return false;
        Boolean v = cronet;
        if (v == null) {
            try {
                provider.getClass().getMethod("createBuilder").invoke(provider);
                v = Boolean.TRUE;
            } catch (Throwable t) {
                v = Boolean.FALSE;
            }
            cronet = v;
        }
        return v;
    }

    /** From Shapes.wrap, at every Activity attach: once per process, watch for the main screen. */
    static void track(Context c) {
        if (tracked) return;
        Context app = c.getApplicationContext();
        if (!(app instanceof Application)) return;
        tracked = true;
        Application application = (Application) app;
        application.registerActivityLifecycleCallbacks(new MissingNotice(application));
    }

    private static final String ACCOUNT_TYPE = "app.revanced";
    private static final String KEY_QUIET_MISSING = "microg_quiet_missing";
    private static final String KEY_QUIET_HIDDEN = "microg_quiet_hidden";
    private static final String KEY_QUIET_750_BUG = "microg_quiet_750_oauth_bug";

    enum NoticeKind { NONE, MISSING, NO_VISIBLE_ACCOUNT, MICROG_RE_750_BUG }

    /**
     * Detects MicroG-RE builds containing the 7.5.0 OAuth regression (MorpheApp/MicroG-RE#397,
     * commit 15900388 / PR #392): AuthRequest.app() overwrites any app sharing Google's legacy
     * 38918a45... signing certificate (including Google Maps) to com.google.android.gms, breaking
     * signed-in search, tiles, and place data until MicroG-RE ships a fix or the user installs 7.4.0.
     */
    static boolean isMicrog750OAuthBugVersion(String versionName) {
        if (versionName == null) return false;
        String v = versionName.trim();
        return v.equals("7.5.0")
                || v.startsWith("7.5.0-")
                || v.equals("7.5.1-dev.1")
                || v.startsWith("7.5.1-dev.1-");
    }

    static String installedMicrogVersion(Context c) {
        if (c == null) return null;
        try {
            return c.getPackageManager().getPackageInfo(PACKAGE, 0).versionName;
        } catch (Throwable t) {
            return null;
        }
    }

    /**
     * Pure classification of whether to show a microG guidance notice.
     * Negative [visibleAccountCount] means lookup failed/unavailable (fail quiet).
     */
    static NoticeKind classifyNotice(boolean microgInstalled, int visibleAccountCount) {
        return classifyNotice(microgInstalled, visibleAccountCount, null);
    }

    static NoticeKind classifyNotice(boolean microgInstalled, int visibleAccountCount, String microgVersionName) {
        if (!microgInstalled) return NoticeKind.MISSING;
        if (isMicrog750OAuthBugVersion(microgVersionName)) return NoticeKind.MICROG_RE_750_BUG;
        if (visibleAccountCount == 0) return NoticeKind.NO_VISIBLE_ACCOUNT;
        return NoticeKind.NONE;
    }

    static String microg750BugGuidance(boolean vi, String versionName) {
        String ver = versionName != null && !versionName.isEmpty() ? versionName : "7.5.0";
        return vi
                ? "Phát hiện MicroG-RE " + ver + " đang dính lỗi OAuth phía MicroG-RE (MorpheApp/MicroG-RE#397): "
                        + "MicroG-RE 7.5.0 ghi đè mã ứng dụng của Google Maps thành com.google.android.gms khi cấp token, "
                        + "khiến Maps không tải được dữ liệu tìm kiếm / địa điểm khi đã đăng nhập.\n\n"
                        + "Cách khắc phục ngay:\n"
                        + "• Cài bản MicroG-RE 7.4.0 (hoặc bản vá 7.5.1+ khi MicroG-RE phát hành), HOẶC\n"
                        + "• Vá Maps không bật 'Add microG-RE support' nếu bạn không cần đăng nhập tài khoản Google."
                : "Detected MicroG-RE " + ver + ", which has an upstream OAuth regression (MorpheApp/MicroG-RE#397): "
                        + "MicroG-RE 7.5.0 rewrites Google Maps' OAuth app identity to com.google.android.gms because "
                        + "both share Google's legacy signing key, causing signed-in search and map data to fail.\n\n"
                        + "Immediate fix:\n"
                        + "• Install MicroG-RE 7.4.0 (or a fixed 7.5.1+ release once published), OR\n"
                        + "• Patch Maps without 'Add microG-RE support' if you use Maps signed out.";
    }

    static String hiddenAccountGuidance(boolean vi) {
        return vi
                ? "MicroG-RE đã được cài đặt nhưng Maps không thấy tài khoản Google nào. "
                        + "Nếu khi đăng nhập gặp lỗi 'Tài khoản này đã tồn tại trên thiết bị', hãy mở "
                        + "MicroG-RE → Tài khoản → Quyền riêng tư → BẬT 'Cho phép ứng dụng tìm tài khoản' "
                        + "(trên bản GmsCore cũ hơn: TẮT 'Ẩn tài khoản với ứng dụng'), "
                        + "sau đó mở lại Maps."
                : "MicroG-RE is installed, but Maps cannot see any Google account from it. "
                        + "If sign-in fails with 'This account already exists on your device', open "
                        + "MicroG-RE → Accounts → Privacy → turn ON 'Allow apps to find accounts' "
                        + "(on older GmsCore builds: turn OFF 'Hide accounts from apps'), "
                        + "then reopen Maps.";
    }

    /** Number of microG accounts visible to this app, or -1 if lookup failed. */
    static int visibleAccountCount(Context c) {
        if (c == null) return -1;
        try {
            AccountManager am = AccountManager.get(c);
            if (am == null) return -1;
            Account[] accounts = am.getAccountsByType(ACCOUNT_TYPE);
            return accounts == null ? 0 : accounts.length;
        } catch (Throwable t) {
            return -1;
        }
    }

    /** Opens MicroG-RE (or its Android app settings as fallback) so the user can allow account visibility. */
    private static void openMicroGApp(Activity a) {
        try {
            Intent launch = a.getPackageManager().getLaunchIntentForPackage(PACKAGE);
            if (launch != null) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                a.startActivity(launch);
                return;
            }
        } catch (Throwable ignored) {}
        try {
            a.startActivity(new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", PACKAGE, null))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (Throwable ignored) {}
    }

    private static final android.os.Handler MAIN = new android.os.Handler(android.os.Looper.getMainLooper());
    private static volatile java.lang.ref.WeakReference<Activity> resumedMapsActivity = new java.lang.ref.WeakReference<>(null);
    private static volatile boolean checkInFlight;

    /**
     * When the main screen first shows, once per launch:
     * 1. Warn if microG-RE is missing (Maps works signed out).
     * 2. If microG-RE IS installed yet Maps sees 0 accounts (the exact cause of
     *    "This account already exists on your device" when MicroG-RE hides accounts from apps),
     *    show actionable guidance with a 1-tap button to open MicroG-RE.
     * Uses ApplicationContext on a daemon thread and re-checks the currently resumed MapsActivity
     * on the main thread so rotations/background switches neither leak Activities nor drop the notice.
     */
    static final class MissingNotice implements Application.ActivityLifecycleCallbacks {
        private final Application app;

        MissingNotice(Application app) {
            this.app = app;
        }

        @Override public void onActivityResumed(Activity a) {
            if (!"com.google.android.maps.MapsActivity".equals(a.getClass().getName())) return;
            resumedMapsActivity = new java.lang.ref.WeakReference<>(a);
            if (asked || checkInFlight) return;
            checkInFlight = true;
            final Context appCtx = a.getApplicationContext();
            Thread t = new Thread(() -> {
                try {
                    // Not in the middle of Maps' own start, which binds microG a dozen times.
                    try { Thread.sleep(5000); } catch (InterruptedException ignored) {}
                    SharedPreferences prefs = appCtx.getSharedPreferences(Shapes.PREFS, Context.MODE_PRIVATE);
                    boolean hasMicroG = installed(appCtx);
                    String microgVer = hasMicroG ? installedMicrogVersion(appCtx) : null;
                    int accountCount = hasMicroG ? visibleAccountCount(appCtx) : -1;
                    NoticeKind kind = classifyNotice(hasMicroG, accountCount, microgVer);
                    if (kind == NoticeKind.NONE) {
                        asked = true;
                        unregisterQuietly();
                        return;
                    }
                    final String key = (kind == NoticeKind.MISSING)
                            ? KEY_QUIET_MISSING
                            : (kind == NoticeKind.MICROG_RE_750_BUG ? KEY_QUIET_750_BUG : KEY_QUIET_HIDDEN);
                    if (prefs.getBoolean(key, false)) {
                        asked = true;
                        unregisterQuietly();
                        return;
                    }
                    MAIN.post(() -> {
                        Activity cur = resumedMapsActivity.get();
                        if (cur == null || cur.isFinishing() || cur.isDestroyed()) {
                            // Activity rotated or backgrounded during wait: allow next resume to retry cleanly.
                            checkInFlight = false;
                            return;
                        }
                        asked = true;
                        unregisterQuietly();
                        if (kind == NoticeKind.MISSING) {
                            String title = MapsI18n.t(cur, "Chưa cài đặt microG-RE", "microG-RE is not installed");
                            String message = MapsI18n.t(cur,
                                    "Đăng nhập, địa điểm đã lưu, Dòng thời gian và chia sẻ vị trí cần microG-RE "
                                            + "(MicroG-RE hoặc ReVanced GmsCore). Maps vẫn chạy bình thường khi không đăng nhập.",
                                    "Signing in, saved places, Timeline and location sharing need microG-RE "
                                            + "(MicroG-RE or ReVanced GmsCore). Maps works without it, signed out.");
                            String actionLabel = MapsI18n.t(cur, "Tải MicroG-RE", "Get MicroG-RE");
                            show(cur, prefs, key, title, message, actionLabel, () -> {
                                try {
                                    cur.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(DOWNLOAD))
                                            .addCategory(Intent.CATEGORY_BROWSABLE)
                                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                                } catch (Throwable ignored) {}
                            });
                        } else if (kind == NoticeKind.MICROG_RE_750_BUG) {
                            String title = MapsI18n.t(cur,
                                    "MicroG-RE 7.5.0 gây lỗi tải dữ liệu Maps",
                                    "MicroG-RE 7.5.0 breaks Maps data loading");
                            String message = MapsI18n.t(cur,
                                    microg750BugGuidance(true, microgVer),
                                    microg750BugGuidance(false, microgVer));
                            String actionLabel = MapsI18n.t(cur, "Mở trang MicroG-RE", "Open MicroG-RE Releases");
                            show(cur, prefs, key, title, message, actionLabel, () -> {
                                try {
                                    cur.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(DOWNLOAD))
                                            .addCategory(Intent.CATEGORY_BROWSABLE)
                                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                                } catch (Throwable ignored) {}
                            });
                        } else {
                            String title = MapsI18n.t(cur,
                                    "Tài khoản microG chưa hiển thị với Maps",
                                    "microG account not visible to Maps");
                            String message = MapsI18n.t(cur,
                                    hiddenAccountGuidance(true),
                                    hiddenAccountGuidance(false));
                            String actionLabel = MapsI18n.t(cur, "Mở MicroG-RE", "Open MicroG-RE");
                            show(cur, prefs, key, title, message, actionLabel, () -> openMicroGApp(cur));
                        }
                        checkInFlight = false;
                    });
                } catch (Throwable ignored) {
                    checkInFlight = false;
                }
            }, "UA-microg-check");
            t.setDaemon(true);
            t.start();
        }

        private void unregisterQuietly() {
            try {
                app.unregisterActivityLifecycleCallbacks(this);
            } catch (Throwable ignored) {}
        }

        private static void show(
                Activity a,
                SharedPreferences prefs,
                String key,
                String title,
                String message,
                String positiveLabel,
                Runnable onPositive) {
            if (a.isFinishing() || a.isDestroyed()) return;
            try {
                AlertDialog dialog = new AlertDialog.Builder(a)
                        .setTitle(title)
                        .setMessage(message)
                        .setPositiveButton(positiveLabel, (d, w) -> onPositive.run())
                        .setNegativeButton(MapsI18n.t(a, "Để sau", "Not now"), null)
                        .setNeutralButton(MapsI18n.t(a, "Không nhắc lại", "Don't show again"),
                                (d, w) -> prefs.edit().putBoolean(key, true).apply())
                        .create();
                MapsWindowSecurity.secureDialog(a, dialog);
                dialog.show();
            } catch (Throwable ignored) {}
        }
        @Override public void onActivityCreated(Activity a, Bundle b) {}
        @Override public void onActivityStarted(Activity a) {}
        @Override public void onActivityPaused(Activity a) {
            if (resumedMapsActivity.get() == a) {
                resumedMapsActivity = new java.lang.ref.WeakReference<>(null);
            }
        }
        @Override public void onActivityStopped(Activity a) {}
        @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
        @Override public void onActivityDestroyed(Activity a) {
            if (resumedMapsActivity.get() == a) {
                resumedMapsActivity = new java.lang.ref.WeakReference<>(null);
            }
        }
    }
}
