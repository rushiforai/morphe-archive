package app.flip.emergency;

import android.Manifest;
import android.app.AppOpsManager;
import android.app.NotificationManager;
import android.content.ContentProviderClient;
import android.content.ContentResolver;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.PermissionInfo;
import android.os.Build;
import android.os.PowerManager;
import android.os.Process;
import android.os.SystemClock;
import android.provider.Settings;
import android.util.Log;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Native-first call reliability controller for Patched Google Voice + Morphe MicroG 8:
 *  - Applies and reverts per-app Doze, AppOps, standby-bucket, hibernation, notification,
 *    full-screen intent, and exact-alarm exemptions for both Patched Voice and Morphe MicroG 8.
 *  - On Xiaomi HyperOS devices, also maintains appops 10008 (autostart) / 10021 (bg popup),
 *    MILLET_NO_RESTRICT_APP, com.miui.game.allowlist, and aurogon_enable (broadcastctrl).
 *  - Audits and grants all declared runtime permissions (fixing partial PHONE-group grants).
 *  - Automatically cleans up leftover v1.0.15/16 Stock Voice mutes and NotificationListener.
 *  - Manages a zero-polling UID-2000 Shizuku Native Watchdog that only revives genuinely
 *    force-stopped Patched Voice or dead/stopped Morphe MicroG 8 :persistent push processes.
 *  - Performs passive, rate-limited drift detection on app open / Shizuku connect (zero polling).
 */
public final class CallReliabilityManager {
    private static final String TAG = "MorpheReliability";

    public static final String STOCK_VOICE_PKG = "com.google.android.apps.googlevoice";
    public static final String LEGACY_GMS_PKG = "app.revanced.android.gms";
    public static final String MIN_RECOMMENDED_MICROG = "8.0.2";
    public static final String MICROG_RELEASES_URL =
            "https://github.com/MorpheApp/morphe-microg/releases/latest";

    private static final String PERM_READ_PHONE_NUMBERS = "android.permission.READ_PHONE_NUMBERS";
    private static final String PERM_ANSWER_PHONE_CALLS = "android.permission.ANSWER_PHONE_CALLS";
    private static final String PERM_POST_NOTIFICATIONS = "android.permission.POST_NOTIFICATIONS";
    private static final String PERM_BLUETOOTH_CONNECT = "android.permission.BLUETOOTH_CONNECT";
    private static final String PERM_SHIZUKU_API_V23 = "moe.shizuku.manager.permission.API_V23";

    private static final String[] PHONE_GROUP_PERMISSIONS = {
            Manifest.permission.CALL_PHONE,
            Manifest.permission.READ_PHONE_STATE,
            PERM_READ_PHONE_NUMBERS,
            PERM_ANSWER_PHONE_CALLS,
    };

    private static final String[] CRITICAL_CALL_PERMISSIONS = {
            Manifest.permission.RECORD_AUDIO,
            Manifest.permission.CALL_PHONE,
            Manifest.permission.READ_PHONE_STATE,
            PERM_READ_PHONE_NUMBERS,
            PERM_POST_NOTIFICATIONS,
    };

    @SuppressWarnings("deprecation")
    private static final String[] PREFERRED_ORDER_EXTRAS = {
            Manifest.permission.PROCESS_OUTGOING_CALLS,
            PERM_BLUETOOTH_CONNECT,
            Manifest.permission.READ_CONTACTS,
            Manifest.permission.WRITE_CONTACTS,
            Manifest.permission.GET_ACCOUNTS,
            Manifest.permission.CAMERA,
    };

    @SuppressWarnings("deprecation")
    private static final String[] FALLBACK_RUNTIME_PERMISSIONS = {
            Manifest.permission.RECORD_AUDIO,
            Manifest.permission.CALL_PHONE,
            Manifest.permission.READ_PHONE_STATE,
            PERM_READ_PHONE_NUMBERS,
            PERM_POST_NOTIFICATIONS,
            Manifest.permission.PROCESS_OUTGOING_CALLS,
            PERM_BLUETOOTH_CONNECT,
            Manifest.permission.READ_CONTACTS,
            Manifest.permission.WRITE_CONTACTS,
            Manifest.permission.GET_ACCOUNTS,
            Manifest.permission.CAMERA,
    };

    private static final int MIN_MICROG_MAJOR = 8;
    private static final int MIN_MICROG_MINOR = 0;
    private static final int MIN_MICROG_PATCH = 2;

    private static final String KEY_MILLET = "MILLET_NO_RESTRICT_APP";
    private static final String KEY_GAME_ALLOWLIST = "com.miui.game.allowlist";
    private static final String KEY_AUROGON_ENABLE = "aurogon_enable";
    private static final String BROADCAST_CTRL_PREFIX = "broadcastctrl:";
    private static final String LEGACY_RELAY_LISTENER_CLASS = "app.flip.emergency.StockVoiceRelayService";

    private static final String WATCHDOG_SCRIPT_VERSION = "5";
    private static final String WATCHDOG_VERSION_MARKER = "MORPHE_NWD_VER=" + WATCHDOG_SCRIPT_VERSION;
    private static final long CMD_TIMEOUT_MS = 10_000L;
    private static final long DRIFT_CHECK_COOLDOWN_MS = 5L * 60L * 1000L;
    private static final long WATCHDOG_ENSURE_COOLDOWN_MS = 60_000L;

    private static final Object INIT_LOCK = new Object();
    private static final Object WATCHDOG_LOCK = new Object();
    private static final AtomicLong LAST_DRIFT_CHECK_MS = new AtomicLong(0L);
    private static final AtomicLong LAST_WATCHDOG_ENSURE_MS = new AtomicLong(0L);
    private static final AtomicBoolean DRIFT_CHECK_IN_FLIGHT = new AtomicBoolean(false);

    private static volatile Context appContext;
    private static volatile boolean shizukuListenerRegistered;

    public static final class OpResult {
        public final boolean success;
        public final String message;

        public OpResult(boolean success, String message) {
            this.success = success;
            this.message = message;
        }
    }

    public static final class HyperOsStatus {
        public final boolean milletOk;
        public final boolean aurogonOk;
        public final boolean gameAllowlistOk;

        public HyperOsStatus(boolean milletOk, boolean aurogonOk, boolean gameAllowlistOk) {
            this.milletOk = milletOk;
            this.aurogonOk = aurogonOk;
            this.gameAllowlistOk = gameAllowlistOk;
        }

        public boolean isProtected() {
            return milletOk && aurogonOk;
        }
    }

    private CallReliabilityManager() {
    }

    // region Lifecycle & passive drift hooks.

    public static void init(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        appContext = app != null ? app : context;
        synchronized (INIT_LOCK) {
            if (!shizukuListenerRegistered) {
                shizukuListenerRegistered = true;
                ShizukuBridge.addOnAuthorizedListener(() -> {
                    Context c = appContext;
                    if (c != null) {
                        ensureWatchdogIfEnabledAsync(c);
                        checkAndAutoReapplyDriftAsync(c, "shizuku_authorized");
                    }
                });
            }
        }
    }

    /** Called passively when an Activity resumes (never runs background polling). */
    public static void onAppForegrounded(Context context) {
        if (context == null) return;
        init(context);
        Context app = appContext;
        if (app == null) return;
        if (PatchSettings.isNativeWatchdogEnabled(app)) {
            ensureWatchdogIfEnabledAsync(app, false);
        }
        if (!PatchSettings.isReliabilitySetupApplied(app)
                || !PatchSettings.isReliabilityAutoReapplyEnabled(app)) {
            return;
        }
        checkAndAutoReapplyDriftAsync(app, "app_resume");
    }

    // endregion

    // region Health & diagnostic helpers.

    /**
     * Probes whether Morphe MicroG 8's content providers can be acquired in the background.
     * Detects HyperOS autostart blocks or force-stopped MicroG instances.
     * MUST be called from a background thread (never the UI thread).
     */
    @SuppressWarnings("deprecation")
    public static boolean isMicroGReachable(Context context) {
        if (context == null) return false;
        String gmsPkg = PatchSettings.getGmsPackage(context);
        String[] authorities = {
                gmsPkg + ".auth.accounts",
                gmsPkg + ".chimera",
                gmsPkg + ".gsf.gservices",
        };
        PackageManager pm = context.getPackageManager();
        ContentResolver cr = context.getContentResolver();
        boolean anyDeclared = false;
        for (String auth : authorities) {
            try {
                if (pm.resolveContentProvider(auth, 0) == null) {
                    continue;
                }
            } catch (Throwable ignored) {
                continue;
            }
            anyDeclared = true;
            ContentProviderClient client = null;
            try {
                client = cr.acquireUnstableContentProviderClient(auth);
                if (client != null) {
                    return true;
                }
            } catch (Throwable t) {
                Log.w(TAG, "MicroG probe failed for " + auth + ": " + t.getMessage());
            } finally {
                if (client != null) {
                    try {
                        if (Build.VERSION.SDK_INT >= 24) {
                            client.close();
                        } else {
                            client.release();
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
        }
        return !anyDeclared;
    }

    @SuppressWarnings("deprecation")
    public static String getAppVersionName(Context context, String pkg) {
        if (context == null || pkg == null || pkg.isEmpty()) return null;
        try {
            PackageManager pm = context.getPackageManager();
            PackageInfo pi = Build.VERSION.SDK_INT >= 33
                    ? pm.getPackageInfo(pkg, PackageManager.PackageInfoFlags.of(0))
                    : pm.getPackageInfo(pkg, 0);
            return pi != null && pi.versionName != null ? pi.versionName : "installed";
        } catch (Throwable ignored) {
            return null;
        }
    }

    @SuppressWarnings("deprecation")
    public static long getAppVersionCode(Context context, String pkg) {
        if (context == null || pkg == null || pkg.isEmpty()) return -1L;
        try {
            PackageManager pm = context.getPackageManager();
            PackageInfo pi = Build.VERSION.SDK_INT >= 33
                    ? pm.getPackageInfo(pkg, PackageManager.PackageInfoFlags.of(0))
                    : pm.getPackageInfo(pkg, 0);
            if (pi == null) return -1L;
            return Build.VERSION.SDK_INT >= 28 ? pi.getLongVersionCode() : pi.versionCode;
        } catch (Throwable ignored) {
            return -1L;
        }
    }

    /** Parses leading numeric major.minor.patch components (ignoring suffixes like "-hw"). */
    public static boolean isVersionAtLeast(String versionName, int minMajor, int minMinor, int minPatch) {
        if (versionName == null) return false;
        String s = versionName.trim();
        if (s.startsWith("v") || s.startsWith("V")) {
            s = s.substring(1).trim();
        }
        if (s.isEmpty() || !Character.isDigit(s.charAt(0))) {
            return false;
        }
        String[] parts = s.split("\\.");
        int[] parsed = new int[]{0, 0, 0};
        for (int i = 0; i < 3 && i < parts.length; i++) {
            String p = parts[i];
            int end = 0;
            while (end < p.length() && Character.isDigit(p.charAt(end))) {
                end++;
            }
            if (end == 0) break;
            try {
                parsed[i] = Integer.parseInt(p.substring(0, end));
            } catch (NumberFormatException ignored) {
                return false;
            }
        }
        if (parsed[0] != minMajor) return parsed[0] > minMajor;
        if (parsed[1] != minMinor) return parsed[1] > minMinor;
        return parsed[2] >= minPatch;
    }

    public static boolean isMicroGRecommendedVersion(Context context) {
        if (context == null) return false;
        String ver = getAppVersionName(context, PatchSettings.getGmsPackage(context));
        return isVersionAtLeast(ver, MIN_MICROG_MAJOR, MIN_MICROG_MINOR, MIN_MICROG_PATCH);
    }

    public static boolean isSelfIgnoringBatteryOptimizations(Context context) {
        if (context == null) return false;
        if (Build.VERSION.SDK_INT < 23) return true;
        try {
            PowerManager pm = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
            return pm != null && pm.isIgnoringBatteryOptimizations(context.getPackageName());
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean canUseFullScreenIntent(Context context) {
        if (context == null) return false;
        if (Build.VERSION.SDK_INT < 34) return true;
        try {
            NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            return nm != null && nm.canUseFullScreenIntent();
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Background thread only: checks whether dumpsys deviceidle whitelist contains an exact package token. */
    public static boolean isPackageInDozeWhitelistViaShizuku(Context context, String pkg) {
        if (context == null || pkg == null || pkg.isEmpty()) return false;
        Context ctx = appOrSelf(context);
        if (!ShizukuBridge.isRunning(ctx) || !ShizukuBridge.isAuthorized(ctx)) {
            return false;
        }
        String safePkg = sanitizePackage(pkg);
        if (safePkg.isEmpty()) return false;
        ShizukuBridge.ExecResult res = ShizukuBridge.exec(
                ctx, new String[]{"sh", "-c", "dumpsys deviceidle whitelist 2>/dev/null"}, 4_000L);
        if (res.exitCode != 0 || res.output == null || res.output.isEmpty()) {
            return false;
        }
        return containsWhitelistPackage(res.output, safePkg);
    }

    static boolean containsWhitelistPackage(String dumpsysOutput, String pkg) {
        if (dumpsysOutput == null || pkg == null || pkg.isEmpty()) return false;
        String[] lines = dumpsysOutput.split("\\r?\\n");
        for (String rawLine : lines) {
            String line = rawLine.trim();
            if (line.isEmpty()) continue;
            String[] cols = line.split(",");
            for (String col : cols) {
                if (pkg.equals(col.trim())) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Reads Xiaomi HyperOS freezer/FCM settings (preferring Shizuku settings get when authorized,
     * falling back to ContentResolver). MUST be called from a background thread.
     */
    public static HyperOsStatus getHyperOsStatus(Context context) {
        if (context == null) return new HyperOsStatus(false, false, false);
        Context ctx = appOrSelf(context);
        String selfPkg = sanitizePackage(ctx.getPackageName());
        String gmsPkg = sanitizePackage(PatchSettings.getGmsPackage(ctx));
        String fcmAction = fcmReceiveAction(gmsPkg);

        String milletRaw = null;
        String gameRaw = null;
        String aurogonRaw = null;

        if (ShizukuBridge.isRunning(ctx) && ShizukuBridge.isAuthorized(ctx)) {
            String[] vals = readHyperOsSettingsViaShizuku(ctx);
            if (vals != null) {
                milletRaw = vals[0];
                gameRaw = vals[1];
                aurogonRaw = vals[2];
            }
        }

        if (milletRaw == null) milletRaw = readSystemSetting(ctx, KEY_MILLET);
        if (gameRaw == null) gameRaw = readSystemSetting(ctx, KEY_GAME_ALLOWLIST);
        if (aurogonRaw == null) aurogonRaw = readGlobalSetting(ctx, KEY_AUROGON_ENABLE);

        Set<String> milletApps = parseDelimitedSet(milletRaw, ",");
        boolean milletOk = milletApps.contains(selfPkg) && milletApps.contains(gmsPkg);

        Set<String> gameApps = parseDelimitedSet(gameRaw, "_");
        boolean gameOk = gameApps.contains(selfPkg) && gameApps.contains(gmsPkg);

        AurogonState aurogon = parseAurogon(aurogonRaw);
        boolean aurogonOk = aurogon.hasBroadcastCtrl
                && aurogon.enabled
                && aurogon.excludes.contains(selfPkg + "/" + fcmAction);

        return new HyperOsStatus(milletOk, aurogonOk, gameOk);
    }

    private static String readSystemSetting(Context ctx, String key) {
        try {
            return cleanSettingRaw(Settings.System.getString(ctx.getContentResolver(), key));
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static String readGlobalSetting(Context ctx, String key) {
        try {
            return cleanSettingRaw(Settings.Global.getString(ctx.getContentResolver(), key));
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static String[] readHyperOsSettingsViaShizuku(Context ctx) {
        String cmd = "printf '__M__=%s\\n' \"$(settings get system " + KEY_MILLET + " 2>/dev/null)\"; "
                + "printf '__G__=%s\\n' \"$(settings get system " + KEY_GAME_ALLOWLIST + " 2>/dev/null)\"; "
                + "printf '__A__=%s\\n' \"$(settings get global " + KEY_AUROGON_ENABLE + " 2>/dev/null)\"";
        ShizukuBridge.ExecResult res = ShizukuBridge.exec(ctx, new String[]{"sh", "-c", cmd}, 5_000L);
        if (res.exitCode != 0 || res.output == null) {
            return null;
        }
        String millet = "";
        String game = "";
        String aurogon = "";
        String[] lines = res.output.split("\\r?\\n");
        for (String line : lines) {
            if (line.startsWith("__M__=")) {
                millet = cleanSettingRaw(line.substring(6));
            } else if (line.startsWith("__G__=")) {
                game = cleanSettingRaw(line.substring(6));
            } else if (line.startsWith("__A__=")) {
                aurogon = cleanSettingRaw(line.substring(6));
            }
        }
        return new String[]{millet, game, aurogon};
    }

    // endregion

    // region Pure-Java HyperOS settings serializers (matches Kr328/HyperOSFCMFix).

    static String gmsVendorPrefix(String gmsPkg) {
        if (gmsPkg != null && gmsPkg.endsWith(".android.gms")) {
            return gmsPkg.substring(0, gmsPkg.length() - ".android.gms".length());
        }
        return "app.morphe";
    }

    static String fcmReceiveAction(String gmsPkg) {
        return gmsVendorPrefix(gmsPkg) + ".android.c2dm.intent.RECEIVE";
    }

    static String gmsReconnectAction(String gmsPkg) {
        return gmsVendorPrefix(gmsPkg) + ".gms.gcm.RECONNECT";
    }

    private static String cleanSettingRaw(String raw) {
        if (raw == null) return "";
        String t = raw.trim();
        return "null".equals(t) ? "" : t;
    }

    private static LinkedHashSet<String> parseDelimitedSet(String raw, String regexDelim) {
        LinkedHashSet<String> set = new LinkedHashSet<>();
        String cleaned = cleanSettingRaw(raw);
        if (cleaned.isEmpty()) return set;
        for (String part : cleaned.split(regexDelim, -1)) {
            String item = part.trim();
            if (!item.isEmpty()) {
                set.add(item);
            }
        }
        return set;
    }

    private static String joinStrings(Iterable<String> items, String delimiter) {
        StringBuilder sb = new StringBuilder();
        for (String item : items) {
            if (item == null || item.isEmpty()) continue;
            if (sb.length() > 0) sb.append(delimiter);
            sb.append(item);
        }
        return sb.toString();
    }

    static String mergeMillet(String raw, String selfPkg, String gmsPkg) {
        LinkedHashSet<String> set = parseDelimitedSet(raw, ",");
        if (!selfPkg.isEmpty()) set.add(selfPkg);
        if (!gmsPkg.isEmpty()) set.add(gmsPkg);
        return joinStrings(set, ", ");
    }

    static String removeMillet(String raw, String selfPkg, String gmsPkg) {
        LinkedHashSet<String> set = parseDelimitedSet(raw, ",");
        set.remove(selfPkg);
        set.remove(gmsPkg);
        return joinStrings(set, ", ");
    }

    static String mergeGameAllowlist(String raw, String selfPkg, String gmsPkg) {
        LinkedHashSet<String> set = parseDelimitedSet(raw, "_");
        if (!selfPkg.isEmpty()) set.add(selfPkg);
        if (!gmsPkg.isEmpty()) set.add(gmsPkg);
        return joinStrings(set, "_");
    }

    static String removeGameAllowlist(String raw, String selfPkg, String gmsPkg) {
        LinkedHashSet<String> set = parseDelimitedSet(raw, "_");
        set.remove(selfPkg);
        set.remove(gmsPkg);
        return joinStrings(set, "_");
    }

    private static final class AurogonState {
        final boolean hasBroadcastCtrl;
        final boolean enabled;
        final LinkedHashSet<String> excludes;
        final List<String> otherFields;

        AurogonState(
                boolean hasBroadcastCtrl,
                boolean enabled,
                LinkedHashSet<String> excludes,
                List<String> otherFields) {
            this.hasBroadcastCtrl = hasBroadcastCtrl;
            this.enabled = enabled;
            this.excludes = excludes;
            this.otherFields = otherFields;
        }
    }

    private static AurogonState parseAurogon(String raw) {
        String cleaned = cleanSettingRaw(raw);
        LinkedHashSet<String> excludes = new LinkedHashSet<>();
        List<String> otherFields = new ArrayList<>();
        boolean hasBroadcastCtrl = false;
        boolean enabled = false;
        if (cleaned.isEmpty()) {
            return new AurogonState(false, false, excludes, otherFields);
        }
        String[] fields = cleaned.split(";", -1);
        for (String field : fields) {
            if (field.isEmpty()) continue;
            if (!field.startsWith(BROADCAST_CTRL_PREFIX)) {
                otherFields.add(field);
                continue;
            }
            String[] parts = field.split("#", -1);
            String header = parts[0];
            if (!(BROADCAST_CTRL_PREFIX + "true").equals(header)
                    && !(BROADCAST_CTRL_PREFIX + "false").equals(header)) {
                continue;
            }
            hasBroadcastCtrl = true;
            enabled = (BROADCAST_CTRL_PREFIX + "true").equals(header);
            for (int i = 1; i < parts.length; i++) {
                String entry = parts[i];
                String[] rule = entry.split("/", -1);
                if (rule.length == 2 && !rule[0].isEmpty() && !rule[1].isEmpty()) {
                    excludes.add(rule[0] + "/" + rule[1]);
                }
            }
        }
        return new AurogonState(hasBroadcastCtrl, enabled, excludes, otherFields);
    }

    private static String serializeAurogon(AurogonState state) {
        List<String> fields = new ArrayList<>();
        if (state.hasBroadcastCtrl) {
            StringBuilder bc = new StringBuilder(BROADCAST_CTRL_PREFIX).append(state.enabled);
            for (String entry : state.excludes) {
                bc.append('#').append(entry);
            }
            fields.add(bc.toString());
        }
        fields.addAll(state.otherFields);
        return joinStrings(fields, ";");
    }

    static String mergeAurogon(String raw, String selfPkg, String fcmAction) {
        AurogonState cur = parseAurogon(raw);
        LinkedHashSet<String> excludes = new LinkedHashSet<>(cur.excludes);
        if (!selfPkg.isEmpty() && !fcmAction.isEmpty()) {
            excludes.add(selfPkg + "/" + fcmAction);
        }
        return serializeAurogon(new AurogonState(!excludes.isEmpty(), true, excludes, cur.otherFields));
    }

    static String removeAurogon(String raw, String selfPkg, String gmsPkg, String fcmAction) {
        AurogonState cur = parseAurogon(raw);
        if (!cur.hasBroadcastCtrl) {
            return cleanSettingRaw(raw);
        }
        LinkedHashSet<String> excludes = new LinkedHashSet<>(cur.excludes);
        String selfEntry = selfPkg + "/" + fcmAction;
        List<String> toRemove = new ArrayList<>();
        for (String entry : excludes) {
            if (selfEntry.equals(entry) || (!gmsPkg.isEmpty() && entry.startsWith(gmsPkg + "/"))) {
                toRemove.add(entry);
            }
        }
        excludes.removeAll(toRemove);
        boolean keepField = !(cur.enabled && excludes.isEmpty());
        return serializeAurogon(new AurogonState(keepField, cur.enabled, excludes, cur.otherFields));
    }

    private static String shellQuote(String s) {
        if (s == null) return "''";
        return "'" + s.replace("'", "'\\''") + "'";
    }

    // endregion

    // region Runtime permission audit & Shizuku Grant All.

    public static final class PermissionAudit {
        public final List<String> declaredRuntime;
        public final List<String> missingRuntime;
        public final List<String> missingCallCore;
        public final List<String> missingCriticalCall;
        public final int phoneGroupTotal;
        public final int phoneGroupGranted;
        public final List<String> missingPhoneGroup;
        public final List<String> restrictedAppOps;
        final List<String> restrictedAppOpNames;
        public final String recordAudioAppOp;

        PermissionAudit(
                List<String> declaredRuntime,
                List<String> missingRuntime,
                List<String> missingCallCore,
                List<String> missingCriticalCall,
                int phoneGroupTotal,
                int phoneGroupGranted,
                List<String> missingPhoneGroup,
                List<String> restrictedAppOps,
                List<String> restrictedAppOpNames,
                String recordAudioAppOp) {
            this.declaredRuntime = declaredRuntime;
            this.missingRuntime = missingRuntime;
            this.missingCallCore = missingCallCore;
            this.missingCriticalCall = missingCriticalCall;
            this.phoneGroupTotal = phoneGroupTotal;
            this.phoneGroupGranted = phoneGroupGranted;
            this.missingPhoneGroup = missingPhoneGroup;
            this.restrictedAppOps = restrictedAppOps;
            this.restrictedAppOpNames = restrictedAppOpNames;
            this.recordAudioAppOp = recordAudioAppOp;
        }
    }

    public static String shortPermName(String perm) {
        if (perm == null) return "";
        String prefix = "android.permission.";
        return perm.startsWith(prefix) ? perm.substring(prefix.length()) : perm;
    }

    private static List<String> shortPermNames(List<String> perms) {
        List<String> out = new ArrayList<>(perms.size());
        for (String p : perms) {
            out.add(shortPermName(p));
        }
        return out;
    }

    private static boolean isSupportedOnCurrentSdk(String perm) {
        if (perm == null || perm.isEmpty()) return false;
        if (PERM_SHIZUKU_API_V23.equals(perm)) return false;
        if (PERM_POST_NOTIFICATIONS.equals(perm) && Build.VERSION.SDK_INT < 33) return false;
        if (PERM_BLUETOOTH_CONNECT.equals(perm) && Build.VERSION.SDK_INT < 31) return false;
        if ((PERM_READ_PHONE_NUMBERS.equals(perm) || PERM_ANSWER_PHONE_CALLS.equals(perm))
                && Build.VERSION.SDK_INT < 26) {
            return false;
        }
        if (Build.VERSION.SDK_INT >= 33
                && (Manifest.permission.READ_EXTERNAL_STORAGE.equals(perm)
                || Manifest.permission.WRITE_EXTERNAL_STORAGE.equals(perm))) {
            return false;
        }
        return true;
    }

    @SuppressWarnings("deprecation")
    private static boolean isDangerousPermission(PackageManager pm, String perm) {
        try {
            PermissionInfo info = pm.getPermissionInfo(perm, 0);
            if (info == null) return false;
            int base = Build.VERSION.SDK_INT >= 28
                    ? info.getProtection()
                    : (info.protectionLevel & PermissionInfo.PROTECTION_MASK_BASE);
            return base == PermissionInfo.PROTECTION_DANGEROUS;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean isPermissionGranted(Context ctx, String perm) {
        if (Build.VERSION.SDK_INT < 23) return true;
        try {
            return ctx.checkSelfPermission(perm) == PackageManager.PERMISSION_GRANTED;
        } catch (Throwable ignored) {
            return false;
        }
    }

    @SuppressWarnings("deprecation")
    public static List<String> getDeclaredRuntimePermissions(Context context, boolean includeOptional) {
        List<String> result = new ArrayList<>();
        if (context == null) return result;
        Context ctx = appOrSelf(context);
        String selfPkg = ctx.getPackageName();
        PackageManager pm = ctx.getPackageManager();
        LinkedHashSet<String> rawDangerous = new LinkedHashSet<>();
        boolean loadedFromManifest = false;

        try {
            PackageInfo pi = Build.VERSION.SDK_INT >= 33
                    ? pm.getPackageInfo(selfPkg, PackageManager.PackageInfoFlags.of(PackageManager.GET_PERMISSIONS))
                    : pm.getPackageInfo(selfPkg, PackageManager.GET_PERMISSIONS);
            if (pi != null && pi.requestedPermissions != null) {
                loadedFromManifest = true;
                for (String perm : pi.requestedPermissions) {
                    if (!isSupportedOnCurrentSdk(perm)) continue;
                    if (!includeOptional && Manifest.permission.CAMERA.equals(perm)) continue;
                    if (isDangerousPermission(pm, perm)) {
                        rawDangerous.add(perm);
                    }
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "Failed reading declared runtime permissions: " + t.getMessage());
        }

        if (!loadedFromManifest) {
            for (String perm : FALLBACK_RUNTIME_PERMISSIONS) {
                if (!isSupportedOnCurrentSdk(perm)) continue;
                if (!includeOptional && Manifest.permission.CAMERA.equals(perm)) continue;
                rawDangerous.add(perm);
            }
        }

        LinkedHashSet<String> ordered = new LinkedHashSet<>();
        for (String perm : CRITICAL_CALL_PERMISSIONS) {
            if (rawDangerous.contains(perm)) ordered.add(perm);
        }
        for (String perm : PREFERRED_ORDER_EXTRAS) {
            if (rawDangerous.contains(perm)) ordered.add(perm);
        }
        for (String perm : rawDangerous) {
            ordered.add(perm);
        }
        result.addAll(ordered);
        return result;
    }

    @SuppressWarnings("deprecation")
    public static List<String> getDeclaredPhoneGroupPermissions(Context context) {
        List<String> result = new ArrayList<>();
        if (context == null) return result;
        Context ctx = appOrSelf(context);
        String selfPkg = ctx.getPackageName();
        PackageManager pm = ctx.getPackageManager();
        Set<String> requested = null;
        try {
            PackageInfo pi = Build.VERSION.SDK_INT >= 33
                    ? pm.getPackageInfo(selfPkg, PackageManager.PackageInfoFlags.of(PackageManager.GET_PERMISSIONS))
                    : pm.getPackageInfo(selfPkg, PackageManager.GET_PERMISSIONS);
            if (pi != null && pi.requestedPermissions != null) {
                requested = new LinkedHashSet<>(Arrays.asList(pi.requestedPermissions));
            }
        } catch (Throwable ignored) {
        }

        if (requested != null) {
            for (String perm : PHONE_GROUP_PERMISSIONS) {
                if (isSupportedOnCurrentSdk(perm) && requested.contains(perm)) {
                    result.add(perm);
                }
            }
        } else {
            result.add(Manifest.permission.CALL_PHONE);
            result.add(Manifest.permission.READ_PHONE_STATE);
            if (Build.VERSION.SDK_INT >= 26) {
                result.add(PERM_READ_PHONE_NUMBERS);
            }
        }
        return result;
    }

    public static List<String> getMissingPhoneGroupPermissions(Context context) {
        List<String> missing = new ArrayList<>();
        if (context == null || Build.VERSION.SDK_INT < 23) return missing;
        Context ctx = appOrSelf(context);
        for (String perm : getDeclaredPhoneGroupPermissions(ctx)) {
            if (!isPermissionGranted(ctx, perm)) {
                missing.add(perm);
            }
        }
        return missing;
    }

    @SuppressWarnings("deprecation")
    private static int checkAppOpMode(Context ctx, AppOpsManager aom, String op) {
        if (aom == null || op == null || op.isEmpty() || Build.VERSION.SDK_INT < 23) {
            return -1;
        }
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                return aom.unsafeCheckOpRawNoThrow(op, Process.myUid(), ctx.getPackageName());
            }
            return aom.checkOpNoThrow(op, Process.myUid(), ctx.getPackageName());
        } catch (Throwable ignored) {
            return -1;
        }
    }

    private static String appOpModeLabel(int mode) {
        if (mode == AppOpsManager.MODE_ALLOWED) return "allowed";
        if (mode == AppOpsManager.MODE_IGNORED) return "ignored";
        if (mode == AppOpsManager.MODE_ERRORED) return "errored";
        if (mode == AppOpsManager.MODE_DEFAULT) return "default";
        if (Build.VERSION.SDK_INT >= 29 && mode == AppOpsManager.MODE_FOREGROUND) return "foreground";
        if (mode < 0) return "unknown";
        return "mode=" + mode;
    }

    public static PermissionAudit auditPermissions(Context context) {
        if (context == null) {
            return new PermissionAudit(
                    new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>(),
                    0, 0, new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), "unknown");
        }
        Context ctx = appOrSelf(context);
        List<String> declaredAll = getDeclaredRuntimePermissions(ctx, true);
        List<String> callCore = getDeclaredRuntimePermissions(ctx, false);
        Set<String> callCoreSet = new LinkedHashSet<>(callCore);
        Set<String> criticalSet = new LinkedHashSet<>(Arrays.asList(CRITICAL_CALL_PERMISSIONS));

        List<String> missingAll = new ArrayList<>();
        List<String> missingCore = new ArrayList<>();
        List<String> missingCritical = new ArrayList<>();
        for (String perm : declaredAll) {
            if (!isPermissionGranted(ctx, perm)) {
                missingAll.add(perm);
                if (callCoreSet.contains(perm)) missingCore.add(perm);
                if (criticalSet.contains(perm)) missingCritical.add(perm);
            }
        }

        List<String> phonePerms = getDeclaredPhoneGroupPermissions(ctx);
        List<String> missingPhone = new ArrayList<>();
        int phoneGranted = 0;
        for (String perm : phonePerms) {
            if (isPermissionGranted(ctx, perm)) {
                phoneGranted++;
            } else {
                missingPhone.add(perm);
            }
        }

        List<String> restrictedOps = new ArrayList<>();
        List<String> restrictedOpNames = new ArrayList<>();
        String recAudioOpLabel = "unknown";
        if (Build.VERSION.SDK_INT >= 23) {
            AppOpsManager aom = null;
            try {
                aom = (AppOpsManager) ctx.getSystemService(Context.APP_OPS_SERVICE);
            } catch (Throwable ignored) {
            }
            if (aom != null) {
                String recOp = AppOpsManager.permissionToOp(Manifest.permission.RECORD_AUDIO);
                recAudioOpLabel = appOpModeLabel(checkAppOpMode(ctx, aom, recOp));
                for (String perm : callCore) {
                    if (!isPermissionGranted(ctx, perm)) continue;
                    String op = AppOpsManager.permissionToOp(perm);
                    if (op == null || op.isEmpty()) continue;
                    int mode = checkAppOpMode(ctx, aom, op);
                    // MODE_FOREGROUND is normal for "Allow only while using the app" (e.g. RECORD_AUDIO).
                    if (mode == AppOpsManager.MODE_IGNORED || mode == AppOpsManager.MODE_ERRORED) {
                        restrictedOps.add(shortPermName(perm) + " (" + appOpModeLabel(mode) + ")");
                        restrictedOpNames.add(op);
                    }
                }
            }
        }

        return new PermissionAudit(
                declaredAll,
                missingAll,
                missingCore,
                missingCritical,
                phonePerms.size(),
                phoneGranted,
                missingPhone,
                restrictedOps,
                restrictedOpNames,
                recAudioOpLabel);
    }

    /**
     * Grants all declared runtime permissions to Patched Voice via Shizuku (UID 2000 pm grant),
     * reapplies non-restricted call AppOps, best-effort clears any ignored/errored AppOps,
     * and verifies each permission before and after via checkSelfPermission + AppOpsManager.
     */
    public static OpResult grantAllPermissionsViaShizuku(Context context, boolean includeOptional) {
        if (context == null) return new OpResult(false, "Context unavailable");
        Context ctx = appOrSelf(context);
        if (!ShizukuBridge.isRunning(ctx)) {
            return new OpResult(false, "Shizuku is not running. Start Shizuku first.");
        }
        if (!ShizukuBridge.isAuthorized(ctx)) {
            return new OpResult(false, "Shizuku is not authorized. Grant permission first.");
        }

        String selfPkg = sanitizePackage(ctx.getPackageName());
        boolean xiaomi = PatchSettings.isXiaomiDevice();
        PermissionAudit before = auditPermissions(ctx);
        List<String> targets = getDeclaredRuntimePermissions(ctx, includeOptional);

        Set<String> beforeMissingSet = new LinkedHashSet<>(before.missingRuntime);
        StringBuilder sb = new StringBuilder();
        for (String perm : targets) {
            String safePerm = sanitizePermission(perm);
            if (safePerm.isEmpty()) continue;
            sb.append("out=$(pm grant --user 0 ").append(shellQuote(selfPkg)).append(' ')
                    .append(shellQuote(safePerm)).append(" 2>&1) || ")
                    .append("out=$(pm grant ").append(shellQuote(selfPkg)).append(' ')
                    .append(shellQuote(safePerm)).append(" 2>&1) || ")
                    .append("echo ").append(shellQuote("ERR:" + safePerm + ":")).append("\"$out\"; ");
        }

        sb.append("cmd appops set ").append(selfPkg).append(" USE_FULL_SCREEN_INTENT allow 2>/dev/null; ");
        sb.append("cmd appops set ").append(selfPkg).append(" WAKE_LOCK allow 2>/dev/null; ");
        sb.append("cmd appops set ").append(selfPkg).append(" START_FOREGROUND allow 2>/dev/null; ");
        sb.append("cmd appops set ").append(selfPkg).append(" AUTO_REVOKE_PERMISSIONS_IF_UNUSED ignore 2>/dev/null; ");
        if (xiaomi) {
            sb.append("cmd appops set ").append(selfPkg).append(" 10008 allow 2>/dev/null; ");
            sb.append("cmd appops set ").append(selfPkg).append(" 10021 allow 2>/dev/null; ");
        }
        for (String op : before.restrictedAppOpNames) {
            String safeOp = sanitizeOpName(op);
            if (!safeOp.isEmpty()) {
                sb.append("cmd appops set ").append(shellQuote(selfPkg)).append(' ')
                        .append(shellQuote(safeOp)).append(" allow 2>/dev/null; ");
            }
        }
        sb.append("true");

        ShizukuBridge.ExecResult res = ShizukuBridge.exec(ctx, new String[]{"sh", "-c", sb.toString()}, CMD_TIMEOUT_MS);
        String rawOut = res.output == null ? "" : res.output.trim();

        PermissionAudit after = auditPermissions(ctx);
        List<String> newlyGranted = new ArrayList<>();
        List<String> stillMissing = new ArrayList<>();
        for (String perm : targets) {
            boolean grantedAfter = isPermissionGranted(ctx, perm);
            if (!grantedAfter) {
                stillMissing.add(perm);
            } else if (beforeMissingSet.contains(perm)) {
                newlyGranted.add(perm);
            }
        }

        Log.w(TAG, "GrantAll audit: beforeMissing=" + joinStrings(shortPermNames(before.missingRuntime), ",")
                + " newlyGranted=" + joinStrings(shortPermNames(newlyGranted), ",")
                + " stillMissing=" + joinStrings(shortPermNames(stillMissing), ",")
                + " recAudioOp=" + after.recordAudioAppOp
                + " restrictedAppOps=" + joinStrings(after.restrictedAppOps, ",")
                + (rawOut.isEmpty() ? "" : " errors=" + rawOut));

        if (stillMissing.isEmpty() && after.restrictedAppOps.isEmpty()) {
            String msg;
            if (newlyGranted.isEmpty()) {
                msg = "All " + targets.size() + " permissions already granted and verified"
                        + " (mic AppOp: " + after.recordAudioAppOp + ")";
            } else {
                msg = "Granted " + newlyGranted.size() + " permission(s): "
                        + joinStrings(shortPermNames(newlyGranted), ", ")
                        + " (all " + targets.size() + " verified)";
            }
            record(ctx, msg);
            return new OpResult(true, msg);
        }

        if (!stillMissing.isEmpty()) {
            StringBuilder err = new StringBuilder();
            if (!newlyGranted.isEmpty()) {
                err.append("Granted ").append(newlyGranted.size()).append(", still missing: ");
            } else {
                err.append("Still missing permissions: ");
            }
            err.append(joinStrings(shortPermNames(stillMissing), ", "));
            boolean secEx = rawOut.contains("SecurityException") || rawOut.contains("GRANT_RUNTIME_PERMISSIONS");
            if (xiaomi) {
                err.append(". On Xiaomi/HyperOS, enable Developer options \u2192 USB debugging (Security settings) for Shizuku pm grant, or tap 'Request via Android'.");
            } else if (secEx) {
                err.append(". Shell pm grant was blocked by the OS; tap 'Request via Android'.");
            }
            String finalMsg = err.toString();
            record(ctx, finalMsg);
            return new OpResult(false, finalMsg);
        }

        String opMsg = "Permissions granted, but OS AppOps still restricts: "
                + joinStrings(after.restrictedAppOps, ", ")
                + ". Check App Info \u2192 Permissions / Other permissions.";
        record(ctx, opMsg);
        return new OpResult(false, opMsg);
    }

    // endregion

    // region One-tap setup, full revert & legacy v1.0.11 cleanup.

    /**
     * Applies full Android/Samsung/HyperOS call-readiness exemptions to both Patched Voice and
     * Morphe MicroG 8, grants Patched Voice's core call runtime permissions, reverts leftover
     * v1.0.15/16 Stock Voice mutes/listener, pokes MicroG 8's exported TriggerReceiver once,
     * and optionally starts the Native-Only Shizuku Watchdog.
     */
    public static OpResult applyReliabilitySetupViaShizuku(Context context, boolean enableWatchdog) {
        if (context == null) return new OpResult(false, "Context unavailable");
        Context ctx = appOrSelf(context);
        if (!ShizukuBridge.isRunning(ctx)) {
            return new OpResult(false, "Shizuku is not running. Start Shizuku first.");
        }
        if (!ShizukuBridge.isAuthorized(ctx)) {
            return new OpResult(false, "Shizuku is not authorized. Grant permission first.");
        }

        String selfPkg = sanitizePackage(ctx.getPackageName());
        String gmsPkg = sanitizePackage(PatchSettings.getGmsPackage(ctx));
        boolean gmsInstalled = getAppVersionName(ctx, gmsPkg) != null;
        boolean xiaomi = PatchSettings.isXiaomiDevice();
        String fcmAction = fcmReceiveAction(gmsPkg);
        String legacyListener = selfPkg + "/" + LEGACY_RELAY_LISTENER_CLASS;

        StringBuilder sb = new StringBuilder();
        appendCoreExemptions(sb, selfPkg, xiaomi);
        for (String perm : getDeclaredRuntimePermissions(ctx, false)) {
            String safePerm = sanitizePermission(perm);
            if (safePerm.isEmpty()) continue;
            sb.append("(pm grant --user 0 ").append(selfPkg).append(' ').append(safePerm)
                    .append(" || pm grant ").append(selfPkg).append(' ').append(safePerm)
                    .append(") >/dev/null 2>&1; ");
        }
        if (gmsInstalled) {
            appendCoreExemptions(sb, gmsPkg, xiaomi);
        }

        // Clean up any leftover v1.0.15/16 Stock Voice mutes and NotificationListener.
        sb.append("cmd appops set ").append(STOCK_VOICE_PKG).append(" PLAY_AUDIO default 2>/dev/null; ");
        sb.append("cmd appops set ").append(STOCK_VOICE_PKG).append(" VIBRATE default 2>/dev/null; ");
        sb.append("cmd appops set ").append(STOCK_VOICE_PKG).append(" USE_FULL_SCREEN_INTENT default 2>/dev/null; ");
        sb.append("cmd notification disallow_listener ").append(legacyListener).append(" 2>/dev/null; ");

        // On Xiaomi HyperOS, merge MILLET_NO_RESTRICT_APP, com.miui.game.allowlist, and aurogon_enable.
        if (xiaomi) {
            String[] curVals = readHyperOsSettingsViaShizuku(ctx);
            if (curVals != null) {
                String milletCur = curVals[0];
                String milletNew = mergeMillet(milletCur, selfPkg, gmsInstalled ? gmsPkg : "");
                if (!milletCur.equals(milletNew) && !milletNew.isEmpty()) {
                    sb.append("settings put system ").append(KEY_MILLET).append(' ')
                            .append(shellQuote(milletNew)).append(" 2>/dev/null; ");
                }

                String gameCur = curVals[1];
                String gameNew = mergeGameAllowlist(gameCur, selfPkg, gmsInstalled ? gmsPkg : "");
                if (!gameCur.equals(gameNew) && !gameNew.isEmpty()) {
                    sb.append("settings put system ").append(KEY_GAME_ALLOWLIST).append(' ')
                            .append(shellQuote(gameNew)).append(" 2>/dev/null; ");
                }

                String aurogonCur = curVals[2];
                String aurogonNew = mergeAurogon(aurogonCur, selfPkg, fcmAction);
                if (!aurogonCur.equals(aurogonNew) && !aurogonNew.isEmpty()) {
                    sb.append("settings put global ").append(KEY_AUROGON_ENABLE).append(' ')
                            .append(shellQuote(aurogonNew)).append(" 2>/dev/null; ");
                }
            }
        }

        // One-shot exported TriggerReceiver reconnect/heartbeat poke to Morphe MicroG 8.
        if (gmsInstalled) {
            sb.append("am broadcast --user 0 -f 0x00000020 -a ").append(gmsReconnectAction(gmsPkg))
                    .append(" -n ").append(gmsPkg).append("/org.microg.gms.gcm.TriggerReceiver >/dev/null 2>&1; ");
        }
        sb.append("true");

        ShizukuBridge.ExecResult res = ShizukuBridge.exec(ctx, new String[]{"sh", "-c", sb.toString()}, CMD_TIMEOUT_MS);
        if (res.exitCode != 0) {
            String err = "Setup exited " + res.exitCode + (res.output.isEmpty() ? "" : ": " + res.output);
            record(ctx, err);
            return new OpResult(false, err);
        }

        long voiceVer = getAppVersionCode(ctx, selfPkg);
        long gmsVer = gmsInstalled ? getAppVersionCode(ctx, gmsPkg) : -1L;
        PatchSettings.setReliabilitySetupApplied(ctx, true);
        PatchSettings.setLastAppliedVersions(ctx, voiceVer, gmsVer);

        StringBuilder msg = new StringBuilder("Exemptions applied to ")
                .append(gmsInstalled ? (selfPkg + " + " + gmsPkg) : selfPkg);
        if (xiaomi) {
            msg.append(" (incl. HyperOS 10008/10021, MILLET, aurogon)");
        }
        msg.append("; Stock Voice reset to default");

        if (enableWatchdog) {
            PatchSettings.setNativeWatchdogEnabled(ctx, true);
            OpResult wdRes = startWatchdogViaShizuku(ctx);
            msg.append(wdRes.success ? "; Watchdog active" : "; Watchdog failed: " + wdRes.message);
        }

        String finalMsg = msg.toString();
        record(ctx, finalMsg);
        return new OpResult(true, finalMsg);
    }

    private static void appendCoreExemptions(StringBuilder sb, String pkg, boolean xiaomi) {
        sb.append("dumpsys deviceidle whitelist +").append(pkg).append(" >/dev/null 2>&1; ");
        sb.append("cmd deviceidle except-idle-whitelist +").append(pkg).append(" >/dev/null 2>&1; ");
        sb.append("cmd appops set ").append(pkg).append(" RUN_IN_BACKGROUND allow 2>/dev/null; ");
        sb.append("cmd appops set ").append(pkg).append(" RUN_ANY_IN_BACKGROUND allow 2>/dev/null; ");
        sb.append("cmd appops set ").append(pkg).append(" WAKE_LOCK allow 2>/dev/null; ");
        sb.append("cmd appops set ").append(pkg).append(" START_FOREGROUND allow 2>/dev/null; ");
        sb.append("cmd appops set ").append(pkg).append(" USE_FULL_SCREEN_INTENT allow 2>/dev/null; ");
        sb.append("cmd appops set ").append(pkg).append(" SCHEDULE_EXACT_ALARM allow 2>/dev/null; ");
        sb.append("cmd appops set ").append(pkg).append(" AUTO_REVOKE_PERMISSIONS_IF_UNUSED ignore 2>/dev/null; ");
        sb.append("am set-standby-bucket ").append(pkg).append(" active 2>/dev/null; ");
        sb.append("cmd app_hibernation set-state ").append(pkg).append(" false 2>/dev/null; ");
        sb.append("pm grant ").append(pkg).append(" android.permission.POST_NOTIFICATIONS 2>/dev/null; ");
        sb.append("(cmd package unstop --user 0 ").append(pkg)
                .append(" || cmd package unstop ").append(pkg).append(") >/dev/null 2>&1; ");
        if (xiaomi) {
            sb.append("cmd appops set ").append(pkg).append(" 10008 allow 2>/dev/null; ");
            sb.append("cmd appops set ").append(pkg).append(" 10021 allow 2>/dev/null; ");
        }
    }

    /**
     * Reverts all call-reliability exemptions for Patched Voice and Morphe MicroG 8, stops any
     * running watchdog, disables auto-reapply, restores Stock Voice defaults, and surgically
     * removes only Patched Voice & Morphe MicroG 8 from Xiaomi HyperOS freezer/FCM lists.
     */
    public static OpResult revertReliabilityExemptionsViaShizuku(Context context) {
        if (context == null) return new OpResult(false, "Context unavailable");
        Context ctx = appOrSelf(context);
        if (!ShizukuBridge.isRunning(ctx)) {
            return new OpResult(false, "Shizuku is not running. Start Shizuku to revert exemptions.");
        }
        if (!ShizukuBridge.isAuthorized(ctx)) {
            return new OpResult(false, "Shizuku is not authorized.");
        }

        PatchSettings.setReliabilitySetupApplied(ctx, false);
        PatchSettings.setNativeWatchdogEnabled(ctx, false);
        stopWatchdogViaShizuku(ctx);

        String selfPkg = sanitizePackage(ctx.getPackageName());
        String gmsPkg = sanitizePackage(PatchSettings.getGmsPackage(ctx));
        boolean gmsInstalled = getAppVersionName(ctx, gmsPkg) != null;
        boolean xiaomi = PatchSettings.isXiaomiDevice();
        String fcmAction = fcmReceiveAction(gmsPkg);
        String legacyListener = selfPkg + "/" + LEGACY_RELAY_LISTENER_CLASS;

        StringBuilder sb = new StringBuilder();
        appendCoreRevert(sb, selfPkg, xiaomi);
        if (gmsInstalled) {
            appendCoreRevert(sb, gmsPkg, xiaomi);
        }

        // Also ensure Stock Voice & legacy NotificationListener are restored to defaults.
        sb.append("cmd appops set ").append(STOCK_VOICE_PKG).append(" PLAY_AUDIO default 2>/dev/null; ");
        sb.append("cmd appops set ").append(STOCK_VOICE_PKG).append(" VIBRATE default 2>/dev/null; ");
        sb.append("cmd appops set ").append(STOCK_VOICE_PKG).append(" USE_FULL_SCREEN_INTENT default 2>/dev/null; ");
        sb.append("cmd notification disallow_listener ").append(legacyListener).append(" 2>/dev/null; ");

        if (xiaomi) {
            String[] curVals = readHyperOsSettingsViaShizuku(ctx);
            if (curVals != null) {
                String milletCur = curVals[0];
                if (!milletCur.isEmpty()) {
                    String milletNew = removeMillet(milletCur, selfPkg, gmsPkg);
                    if (!milletCur.equals(milletNew)) {
                        if (milletNew.isEmpty()) {
                            sb.append("settings delete system ").append(KEY_MILLET).append(" 2>/dev/null; ");
                        } else {
                            sb.append("settings put system ").append(KEY_MILLET).append(' ')
                                    .append(shellQuote(milletNew)).append(" 2>/dev/null; ");
                        }
                    }
                }

                String gameCur = curVals[1];
                if (!gameCur.isEmpty()) {
                    String gameNew = removeGameAllowlist(gameCur, selfPkg, gmsPkg);
                    if (!gameCur.equals(gameNew)) {
                        // Write empty string (not delete) so HyperOS 4 Greezer clears its in-memory allowlist.
                        sb.append("settings put system ").append(KEY_GAME_ALLOWLIST).append(' ')
                                .append(shellQuote(gameNew)).append(" 2>/dev/null; ");
                    }
                }

                String aurogonCur = curVals[2];
                if (!aurogonCur.isEmpty()) {
                    String aurogonNew = removeAurogon(aurogonCur, selfPkg, gmsPkg, fcmAction);
                    if (!aurogonCur.equals(aurogonNew)) {
                        if (aurogonNew.isEmpty()) {
                            sb.append("settings delete global ").append(KEY_AUROGON_ENABLE).append(" 2>/dev/null; ");
                        } else {
                            sb.append("settings put global ").append(KEY_AUROGON_ENABLE).append(' ')
                                    .append(shellQuote(aurogonNew)).append(" 2>/dev/null; ");
                        }
                    }
                }
            }
        }
        sb.append("true");

        ShizukuBridge.ExecResult res = ShizukuBridge.exec(ctx, new String[]{"sh", "-c", sb.toString()}, CMD_TIMEOUT_MS);
        if (res.exitCode == 0) {
            String msg = "Reverted reliability exemptions, stopped watchdog, and restored defaults"
                    + (xiaomi ? " (incl. HyperOS lists)" : "");
            record(ctx, msg);
            return new OpResult(true, msg);
        }
        String err = "Revert exited " + res.exitCode + (res.output.isEmpty() ? "" : ": " + res.output);
        record(ctx, err);
        return new OpResult(false, err);
    }

    private static void appendCoreRevert(StringBuilder sb, String pkg, boolean xiaomi) {
        sb.append("dumpsys deviceidle whitelist -").append(pkg).append(" >/dev/null 2>&1; ");
        sb.append("cmd deviceidle except-idle-whitelist -").append(pkg).append(" >/dev/null 2>&1; ");
        sb.append("cmd appops set ").append(pkg).append(" RUN_IN_BACKGROUND default 2>/dev/null; ");
        sb.append("cmd appops set ").append(pkg).append(" RUN_ANY_IN_BACKGROUND default 2>/dev/null; ");
        sb.append("cmd appops set ").append(pkg).append(" WAKE_LOCK default 2>/dev/null; ");
        sb.append("cmd appops set ").append(pkg).append(" START_FOREGROUND default 2>/dev/null; ");
        sb.append("cmd appops set ").append(pkg).append(" USE_FULL_SCREEN_INTENT default 2>/dev/null; ");
        sb.append("cmd appops set ").append(pkg).append(" SCHEDULE_EXACT_ALARM default 2>/dev/null; ");
        sb.append("cmd appops set ").append(pkg).append(" AUTO_REVOKE_PERMISSIONS_IF_UNUSED default 2>/dev/null; ");
        sb.append("am set-standby-bucket ").append(pkg).append(" working_set 2>/dev/null; ");
        if (xiaomi) {
            sb.append("cmd appops set ").append(pkg).append(" 10008 default 2>/dev/null; ");
            sb.append("cmd appops set ").append(pkg).append(" 10021 default 2>/dev/null; ");
        }
    }

    /**
     * Reverts old v1.0.11 / MicroG 7 keep-alive exemptions for app.revanced.android.gms and old
     * Xiaomi HyperOS system keys ONLY, preserving Patched Voice & Morphe MicroG 8 exemptions.
     */
    public static OpResult cleanupLegacyV1011ExemptionsViaShizuku(Context context) {
        if (context == null) return new OpResult(false, "Context unavailable");
        Context ctx = appOrSelf(context);
        if (!ShizukuBridge.isRunning(ctx)) {
            return new OpResult(false, "Shizuku is not running. Start Shizuku to clean up legacy exemptions.");
        }
        if (!ShizukuBridge.isAuthorized(ctx)) {
            return new OpResult(false, "Shizuku is not authorized.");
        }
        String selfPkg = sanitizePackage(ctx.getPackageName());
        StringBuilder script = new StringBuilder();
        script.append("cmd appops set ").append(LEGACY_GMS_PKG).append(" RUN_IN_BACKGROUND default 2>/dev/null; ");
        script.append("cmd appops set ").append(LEGACY_GMS_PKG).append(" RUN_ANY_IN_BACKGROUND default 2>/dev/null; ");
        script.append("cmd appops set ").append(LEGACY_GMS_PKG).append(" WAKE_LOCK default 2>/dev/null; ");
        script.append("cmd appops set ").append(LEGACY_GMS_PKG).append(" START_FOREGROUND default 2>/dev/null; ");
        script.append("dumpsys deviceidle whitelist -").append(LEGACY_GMS_PKG).append(" >/dev/null 2>&1; ");
        script.append("cmd deviceidle except-idle-whitelist -").append(LEGACY_GMS_PKG).append(" >/dev/null 2>&1; ");
        script.append("am set-standby-bucket ").append(LEGACY_GMS_PKG).append(" working_set 2>/dev/null; ");

        if (PatchSettings.isXiaomiDevice()) {
            script.append("rm_wl() { ")
                    .append("cur=$(settings get system \"$1\" 2>/dev/null); ")
                    .append("[ -z \"$cur\" ] || [ \"$cur\" = \"null\" ] && return 0; ")
                    .append("out=\"\"; OLDIFS=\"$IFS\"; IFS=,; ")
                    .append("for item in $cur; do ")
                    .append("[ -z \"$item\" ] && continue; ")
                    .append("[ \"$item\" = \"$2\" ] && continue; ")
                    .append("[ \"$item\" = \"$3\" ] && continue; ")
                    .append("out=\"${out:+$out,}$item\"; ")
                    .append("done; IFS=\"$OLDIFS\"; ")
                    .append("if [ -z \"$out\" ]; then ")
                    .append("settings delete system \"$1\" 2>/dev/null; ")
                    .append("else ")
                    .append("settings put system \"$1\" \"$out\" 2>/dev/null; ")
                    .append("fi; ")
                    .append("}; ")
                    .append("rm_wl cloud_memory_freeze_whitelist ").append(LEGACY_GMS_PKG).append(' ').append(selfPkg).append("; ")
                    .append("rm_wl cloud_network_priority_whitelist ").append(LEGACY_GMS_PKG).append(' ').append(selfPkg).append("; ")
                    .append("rm_wl cloud_lowlatency_whitelist ").append(LEGACY_GMS_PKG).append(' ').append(selfPkg).append("; ");
        }
        script.append("true");

        ShizukuBridge.ExecResult res = ShizukuBridge.exec(ctx, new String[]{"sh", "-c", script.toString()}, CMD_TIMEOUT_MS);
        if (res.exitCode == 0) {
            String msg = "Cleaned up legacy MicroG 7 & old HyperOS keys (preserved current exemptions)";
            record(ctx, msg);
            return new OpResult(true, msg);
        }
        return new OpResult(false, "Cleanup exited " + res.exitCode + (res.output.isEmpty() ? "" : ": " + res.output));
    }

    // endregion

    // region Native-only zero-polling Shizuku Watchdog.

    private static String watchdogScriptPath(String selfPkg) {
        return "/data/local/tmp/morphe_native_watchdog_" + selfPkg + ".sh";
    }

    private static String watchdogPidPath(String selfPkg) {
        return "/data/local/tmp/morphe_native_watchdog_" + selfPkg + ".pid";
    }

    private static String watchdogLogPath(String selfPkg) {
        return "/data/local/tmp/morphe_native_watchdog_" + selfPkg + ".log";
    }

    private static String watchdogErrPath(String selfPkg) {
        return "/data/local/tmp/morphe_native_watchdog_" + selfPkg + ".err";
    }

    private static String legacyWatchdogScriptPath(String selfPkg) {
        return "/data/local/tmp/morphe_watchdog_" + selfPkg + ".sh";
    }

    private static String legacyWatchdogPidPath(String selfPkg) {
        return "/data/local/tmp/morphe_watchdog_" + selfPkg + ".pid";
    }

    private static void appendKillPidFile(StringBuilder sb, String pidPathVar) {
        sb.append("if [ -f ").append(pidPathVar).append(" ]; then\n");
        sb.append("  oldp=$(cat ").append(pidPathVar).append(" 2>/dev/null)\n");
        sb.append("  if [ -n \"$oldp\" ]; then\n");
        sb.append("    kill -- -\"$oldp\" 2>/dev/null\n");
        sb.append("    pkill -P \"$oldp\" 2>/dev/null\n");
        sb.append("    kill \"$oldp\" 2>/dev/null\n");
        sb.append("  fi\n");
        sb.append("  rm -f ").append(pidPathVar).append("\n");
        sb.append("fi\n");
    }

    private static String escapeRegexLiteral(String s) {
        if (s == null || s.isEmpty()) return "";
        return s.replace(".", "\\.");
    }

    private static String queryWatchdogPidViaShizuku(Context context, boolean requireCurrentVersion) {
        if (context == null) return null;
        Context ctx = appOrSelf(context);
        if (!ShizukuBridge.isRunning(ctx) || !ShizukuBridge.isAuthorized(ctx)) {
            return null;
        }
        String selfPkg = sanitizePackage(ctx.getPackageName());
        String pidFile = watchdogPidPath(selfPkg);
        String scriptFile = watchdogScriptPath(selfPkg);
        String verCheck = requireCurrentVersion
                ? ("&& grep -q '" + WATCHDOG_VERSION_MARKER + "' '" + scriptFile + "' 2>/dev/null ")
                : "";
        String cmd = "if [ -f '" + pidFile + "' ]; then "
                + "p=$(cat '" + pidFile + "' 2>/dev/null); "
                + "if [ -n \"$p\" ] && kill -0 \"$p\" 2>/dev/null "
                + "&& grep -q 'morphe_native_watchdog_" + selfPkg + "' \"/proc/$p/cmdline\" 2>/dev/null "
                + verCheck
                + "; then echo \"$p\"; fi; fi";
        ShizukuBridge.ExecResult res = ShizukuBridge.exec(ctx, new String[]{"sh", "-c", cmd}, 3_000L);
        if (res.exitCode == 0 && res.output != null) {
            String trimmed = res.output.trim();
            if (!trimmed.isEmpty()) {
                boolean allDigits = true;
                for (int i = 0; i < trimmed.length(); i++) {
                    if (!Character.isDigit(trimmed.charAt(i))) {
                        allDigits = false;
                        break;
                    }
                }
                if (allDigits) return trimmed;
            }
        }
        return null;
    }

    /** Returns the active UID-2000 native watchdog PID string if running (any version), or null otherwise. */
    public static String getWatchdogPidViaShizuku(Context context) {
        return queryWatchdogPidViaShizuku(context, false);
    }

    /** Returns the active UID-2000 native watchdog PID string only if it matches the current script version. */
    public static String getCurrentWatchdogPidViaShizuku(Context context) {
        return queryWatchdogPidViaShizuku(context, true);
    }

    /** Ensures the current version of the Native Watchdog is running when enabled, returning its PID or null. */
    public static String ensureWatchdogRunningAndGetPidViaShizuku(Context context) {
        if (context == null) return null;
        Context ctx = appOrSelf(context);
        if (!PatchSettings.isNativeWatchdogEnabled(ctx)
                || !ShizukuBridge.isRunning(ctx)
                || !ShizukuBridge.isAuthorized(ctx)) {
            return null;
        }
        synchronized (WATCHDOG_LOCK) {
            if (!PatchSettings.isNativeWatchdogEnabled(ctx)
                    || !ShizukuBridge.isRunning(ctx)
                    || !ShizukuBridge.isAuthorized(ctx)) {
                return null;
            }
            String pid = getCurrentWatchdogPidViaShizuku(ctx);
            if (pid != null) return pid;
            OpResult res = startWatchdogViaShizuku(ctx);
            if (!res.success) return null;
            return getCurrentWatchdogPidViaShizuku(ctx);
        }
    }

    public static OpResult startWatchdogViaShizuku(Context context) {
        if (context == null) return new OpResult(false, "Context unavailable");
        Context ctx = appOrSelf(context);
        if (!ShizukuBridge.isRunning(ctx)) {
            return new OpResult(false, "Shizuku is not running. Start Shizuku first.");
        }
        if (!ShizukuBridge.isAuthorized(ctx)) {
            return new OpResult(false, "Shizuku is not authorized. Grant permission first.");
        }

        synchronized (WATCHDOG_LOCK) {
            String selfPkg = sanitizePackage(ctx.getPackageName());
            String gmsPkg = sanitizePackage(PatchSettings.getGmsPackage(ctx));
            String gmsReconnectAct = gmsPkg.isEmpty() ? "" : gmsReconnectAction(gmsPkg);
            String matchRegex = gmsPkg.isEmpty()
                    ? escapeRegexLiteral(selfPkg)
                    : (escapeRegexLiteral(selfPkg) + "|" + escapeRegexLiteral(gmsPkg));
            String scriptPath = watchdogScriptPath(selfPkg);
            String pidPath = watchdogPidPath(selfPkg);
            String logPath = watchdogLogPath(selfPkg);
            String errPath = watchdogErrPath(selfPkg);
            String legacyScriptPath = legacyWatchdogScriptPath(selfPkg);
            String legacyPidPath = legacyWatchdogPidPath(selfPkg);
            int isXiaomiFlag = PatchSettings.isXiaomiDevice() ? 1 : 0;

            StringBuilder sb = new StringBuilder();
            sb.append("SCRIPT='").append(scriptPath).append("'\n");
            sb.append("PIDFILE='").append(pidPath).append("'\n");
            sb.append("LOGFILE='").append(logPath).append("'\n");
            sb.append("ERRFILE='").append(errPath).append("'\n");
            sb.append("OLD_SCRIPT='").append(legacyScriptPath).append("'\n");
            sb.append("OLD_PIDFILE='").append(legacyPidPath).append("'\n");
            appendKillPidFile(sb, "\"$OLD_PIDFILE\"");
            sb.append("rm -f \"$OLD_SCRIPT\"\n");
            appendKillPidFile(sb, "\"$PIDFILE\"");
            sb.append("sleep 0.2\n");
            sb.append("cat > \"$SCRIPT\" <<'MORPHE_NWD_EOF'\n");
            sb.append("#!/system/bin/sh\n");
            sb.append("# ").append(WATCHDOG_VERSION_MARKER).append('\n');
            sb.append("SELF_PKG='").append(selfPkg).append("'\n");
            sb.append("GMS_PKG='").append(gmsPkg).append("'\n");
            sb.append("GMS_RECONNECT_ACT='").append(gmsReconnectAct).append("'\n");
            sb.append("MATCH_REGEX='").append(matchRegex).append("'\n");
            sb.append("IS_XIAOMI='").append(isXiaomiFlag).append("'\n");
            sb.append("PIDFILE='").append(pidPath).append("'\n");
            sb.append("LOGFILE='").append(logPath).append("'\n");
            sb.append("ERRFILE='").append(errPath).append("'\n");
            sb.append("LAST_SELF=0\n");
            sb.append("LAST_GMS=0\n\n");
            sb.append("echo \"$$\" > \"$PIDFILE\"\n\n");
            sb.append("trim_log() {\n");
            sb.append("  if [ -f \"$LOGFILE\" ]; then\n");
            sb.append("    tail -n 120 \"$LOGFILE\" > \"${LOGFILE}.tmp\" 2>/dev/null && mv \"${LOGFILE}.tmp\" \"$LOGFILE\" 2>/dev/null\n");
            sb.append("  fi\n");
            sb.append("}\n\n");
            sb.append("wlog() {\n");
            sb.append("  ts=$(date '+%m-%d %H:%M:%S' 2>/dev/null)\n");
            sb.append("  printf '%s [pid %s] %s\\n' \"$ts\" \"$$\" \"$1\" >> \"$LOGFILE\" 2>/dev/null\n");
            sb.append("  log -p w -t MorpheWatchdog \"$1\" >/dev/null 2>&1\n");
            sb.append("}\n\n");
            sb.append("trap 'trap \"\" TERM INT HUP; wlog \"Watchdog v").append(WATCHDOG_SCRIPT_VERSION)
                    .append(" stopping (pid $$)\"; if [ \"$(cat \"$PIDFILE\" 2>/dev/null)\" = \"$$\" ]; then rm -f \"$PIDFILE\"; fi; rm -f \"$ERRFILE\"; kill 0 2>/dev/null; exit 0' TERM INT HUP\n\n");
            sb.append("pkg_user0_line() {\n");
            sb.append("  line=$(dumpsys -t 5 package \"$1\" 2>/dev/null | grep 'User 0:.*stopped=' | head -n 1)\n");
            sb.append("  if [ -z \"$line\" ]; then\n");
            sb.append("    line=$(dumpsys package \"$1\" 2>/dev/null | grep 'User 0:.*stopped=' | head -n 1)\n");
            sb.append("  fi\n");
            sb.append("  printf '%s' \"$line\" | tr '\\n' ' '\n");
            sb.append("}\n\n");
            sb.append("has_stopped_true() {\n");
            sb.append("  case \"$1\" in\n");
            sb.append("    *stopped=true*) return 0 ;;\n");
            sb.append("    *) return 1 ;;\n");
            sb.append("  esac\n");
            sb.append("}\n\n");
            sb.append("unstop_pkg() {\n");
            sb.append("  uout=$(cmd package unstop --user 0 \"$1\" 2>&1)\n");
            sb.append("  urc=$?\n");
            sb.append("  if [ \"$urc\" != \"0\" ]; then\n");
            sb.append("    uout2=$(cmd package unstop \"$1\" 2>&1)\n");
            sb.append("    uout=\"${uout} | fallback:${uout2}\"\n");
            sb.append("  fi\n");
            sb.append("  if [ \"$IS_XIAOMI\" = \"1\" ]; then\n");
            sb.append("    cmd appops set \"$1\" 10008 allow >/dev/null 2>&1\n");
            sb.append("    cmd appops set \"$1\" 10021 allow >/dev/null 2>&1\n");
            sb.append("    cmd appops set \"$1\" RUN_IN_BACKGROUND allow >/dev/null 2>&1\n");
            sb.append("    cmd appops set \"$1\" RUN_ANY_IN_BACKGROUND allow >/dev/null 2>&1\n");
            sb.append("  fi\n");
            sb.append("  printf '%s' \"$uout\" | tr '\\n' ' '\n");
            sb.append("}\n\n");
            sb.append("wake_self_once() {\n");
            sb.append("  pass_lbl=\"$1\"\n");
            sb.append("  is_fs=\"${2:-0}\"\n");
            sb.append("  uout=$(unstop_pkg \"$SELF_PKG\")\n");
            sb.append("  cmd deviceidle tempwhitelist -d 20000 \"$SELF_PKG\" >/dev/null 2>&1\n");
            sb.append("  st_after=$(pkg_user0_line \"$SELF_PKG\")\n");
            sb.append("  if has_stopped_true \"$st_after\"; then still='true'; else still='false'; fi\n");
            sb.append("  pout='skipped(unstopped)'\n");
            sb.append("  bout=''\n");
            sb.append("  need_wake=0\n");
            sb.append("  if [ \"$still\" = \"true\" ] || [ -z \"$st_after\" ]; then\n");
            sb.append("    need_wake=1\n");
            sb.append("  elif [ \"$IS_XIAOMI\" = \"1\" ] && [ \"$is_fs\" = \"1\" ]; then\n");
            sb.append("    need_wake=1\n");
            sb.append("  fi\n");
            sb.append("  if [ \"$need_wake\" = \"1\" ]; then\n");
            sb.append("    pout=$(content call --user 0 --uri \"content://${SELF_PKG}.shizuku\" --method ping 2>&1 | tr '\\n' ' ')\n");
            sb.append("    sleep 0.4\n");
            sb.append("    if [ -z \"$(pidof \"$SELF_PKG\" 2>/dev/null)\" ]; then\n");
            sb.append("      bout=$(am broadcast --user 0 -f 0x00000020 -a \"${SELF_PKG}.MORPHE_WAKE\" -n \"${SELF_PKG}/app.flip.emergency.WatchdogWakeReceiver\" 2>&1 | tr '\\n' ' ')\n");
            sb.append("      sleep 0.4\n");
            sb.append("    fi\n");
            sb.append("    st_after=$(pkg_user0_line \"$SELF_PKG\")\n");
            sb.append("    if has_stopped_true \"$st_after\"; then still='true'; else still='false'; fi\n");
            sb.append("  fi\n");
            sb.append("  if [ \"$IS_XIAOMI\" = \"1\" ] && [ \"$is_fs\" = \"1\" ] && [ -n \"$GMS_PKG\" ]; then\n");
            sb.append("    cmd deviceidle tempwhitelist -d 20000 \"$GMS_PKG\" >/dev/null 2>&1\n");
            sb.append("    am broadcast --user 0 -f 0x00000020 -a \"$GMS_RECONNECT_ACT\" -n \"${GMS_PKG}/org.microg.gms.gcm.TriggerReceiver\" >/dev/null 2>&1\n");
            sb.append("  fi\n");
            sb.append("  pid_after=$(pidof \"$SELF_PKG\" 2>/dev/null | tr '\\n' ' ')\n");
            sb.append("  wlog \"Heal $pass_lbl $SELF_PKG: unstop=[$uout] ping=[$pout] bcast=[$bout] pid=[$pid_after] still_stopped=$still\"\n");
            sb.append("  if [ \"$still\" = \"true\" ] || [ -z \"$st_after\" ]; then\n");
            sb.append("    st_snip=$(printf '%s' \"$st_after\" | cut -c 1-220)\n");
            sb.append("    wlog \"Heal $pass_lbl $SELF_PKG state=[$st_snip]\"\n");
            sb.append("  fi\n");
            sb.append("}\n\n");
            sb.append("heal_self() {\n");
            sb.append("  is_fs=\"$1\"\n");
            sb.append("  ev=\"$2\"\n");
            sb.append("  wlog \"Matched self (fs=$is_fs): $ev\"\n");
            sb.append("  sleep 1\n");
            sb.append("  st_before=$(pkg_user0_line \"$SELF_PKG\")\n");
            sb.append("  pid_now=$(pidof \"$SELF_PKG\" 2>/dev/null | tr '\\n' ' ')\n");
            sb.append("  if has_stopped_true \"$st_before\"; then\n");
            sb.append("    wake_self_once 'pass1(stopped)' \"$is_fs\"\n");
            sb.append("  elif [ \"$is_fs\" = \"1\" ]; then\n");
            sb.append("    st_raw=$(printf '%s' \"$st_before\" | cut -c 1-220)\n");
            sb.append("    wlog \"Force-stop raw state before heal (pid=[$pid_now]): [$st_raw]\"\n");
            sb.append("    wake_self_once 'pass1(force_stop)' 1\n");
            sb.append("  else\n");
            sb.append("    wlog \"Skip self heal (fs=$is_fs, stopped=false, pid=[$pid_now])\"\n");
            sb.append("    trim_log\n");
            sb.append("    return 0\n");
            sb.append("  fi\n");
            sb.append("  sleep 2\n");
            sb.append("  st_recheck=$(pkg_user0_line \"$SELF_PKG\")\n");
            sb.append("  if has_stopped_true \"$st_recheck\"; then\n");
            sb.append("    wake_self_once 'pass2(re-stopped)' \"$is_fs\"\n");
            sb.append("  fi\n");
            sb.append("  trim_log\n");
            sb.append("}\n\n");
            if (!gmsPkg.isEmpty()) {
                sb.append("heal_gms() {\n");
                sb.append("  is_fs=\"$1\"\n");
                sb.append("  ev=\"$2\"\n");
                sb.append("  sleep 1\n");
                sb.append("  if pm path \"$GMS_PKG\" >/dev/null 2>&1; then\n");
                sb.append("    gms_st=$(pkg_user0_line \"$GMS_PKG\")\n");
                sb.append("    gms_stopped=0\n");
                sb.append("    has_stopped_true \"$gms_st\" && gms_stopped=1\n");
                sb.append("    gms_dead=0\n");
                sb.append("    [ -z \"$(pidof \"${GMS_PKG}:persistent\" 2>/dev/null)\" ] && gms_dead=1\n");
                sb.append("    if [ \"$is_fs\" = \"0\" ] && [ \"$gms_stopped\" = \"0\" ] && [ \"$gms_dead\" = \"0\" ]; then\n");
                sb.append("      return 0\n");
                sb.append("    fi\n");
                sb.append("    wlog \"Matched gms (fs=$is_fs): $ev\"\n");
                sb.append("    uout=$(unstop_pkg \"$GMS_PKG\")\n");
                sb.append("    cmd deviceidle tempwhitelist -d 30000 \"$GMS_PKG\" >/dev/null 2>&1\n");
                sb.append("    bout=$(am broadcast --user 0 -f 0x00000020 -a \"$GMS_RECONNECT_ACT\" -n \"${GMS_PKG}/org.microg.gms.gcm.TriggerReceiver\" 2>&1 | tr '\\n' ' ')\n");
                sb.append("    sleep 0.4\n");
                sb.append("    gms_pid=$(pidof \"${GMS_PKG}:persistent\" 2>/dev/null | tr '\\n' ' ')\n");
                sb.append("    if [ -z \"$gms_pid\" ]; then\n");
                sb.append("      bout2=$(am broadcast --user 0 -f 0x00000020 -a org.microg.gms.gcm.FORCE_TRY_RECONNECT -n \"${GMS_PKG}/org.microg.gms.gcm.TriggerReceiver\" 2>&1 | tr '\\n' ' ')\n");
                sb.append("      bout=\"${bout} | fallback:${bout2}\"\n");
                sb.append("      sleep 0.4\n");
                sb.append("      gms_pid=$(pidof \"${GMS_PKG}:persistent\" 2>/dev/null | tr '\\n' ' ')\n");
                sb.append("    fi\n");
                sb.append("    wlog \"Heal $GMS_PKG (fs=$is_fs stopped=$gms_stopped persistent_dead=$gms_dead): unstop=[$uout] bcast=[$bout] persistent_pid=[$gms_pid]\"\n");
                sb.append("  fi\n");
                sb.append("  trim_log\n");
                sb.append("}\n\n");
            }
            sb.append("USE_REGEX=0\n");
            sb.append("if logcat -d -b main -b system -b events -v threadtime -t 1 -e \"$MATCH_REGEX\" am_proc_died:V am_kill:V ActivityManager:I *:S >/dev/null 2>&1; then\n");
            sb.append("  USE_REGEX=1\n");
            sb.append("fi\n");
            sb.append("trim_log\n");
            sb.append("wlog \"Watchdog v").append(WATCHDOG_SCRIPT_VERSION)
                    .append(" started (pid $$, self=$SELF_PKG, gms=$GMS_PKG, regex=$USE_REGEX, xiaomi=$IS_XIAOMI)\"\n\n");
            sb.append("st_init=$(pkg_user0_line \"$SELF_PKG\")\n");
            sb.append("if has_stopped_true \"$st_init\"; then\n");
            sb.append("  wake_self_once 'startup' 0\n");
            sb.append("  trim_log\n");
            sb.append("fi\n\n");
            sb.append("run_logcat() {\n");
            sb.append("  if [ \"$USE_REGEX\" = \"1\" ]; then\n");
            sb.append("    logcat -b main -b system -b events -v threadtime -T 1 -e \"$MATCH_REGEX\" am_proc_died:V am_kill:V ActivityManager:I *:S 2>\"$ERRFILE\"\n");
            sb.append("  else\n");
            sb.append("    logcat -b main -b system -b events -v threadtime -T 1 am_proc_died:V am_kill:V ActivityManager:I *:S 2>\"$ERRFILE\"\n");
            sb.append("  fi\n");
            sb.append("}\n\n");
            sb.append("while true; do\n");
            sb.append("  lc_start=$(date +%s 2>/dev/null)\n");
            sb.append("  [ -z \"$lc_start\" ] && lc_start=0\n");
            sb.append("  : > \"$ERRFILE\" 2>/dev/null\n");
            sb.append("  run_logcat | while IFS= read -r line; do\n");
            sb.append("    case \"$line\" in\n");
            sb.append("      *\"pkg removed\"*|*\"install pkg\"*)\n");
            sb.append("        continue\n");
            sb.append("        ;;\n");
            sb.append("      *\"Force stopping $SELF_PKG\"*|*am_kill*\"$SELF_PKG\"*|*am_proc_died*\"$SELF_PKG\"*)\n");
            sb.append("        now=$(date +%s 2>/dev/null)\n");
            sb.append("        [ -z \"$now\" ] && now=0\n");
            sb.append("        if [ $((now - LAST_SELF)) -ge 3 ]; then\n");
            sb.append("          LAST_SELF=$now\n");
            sb.append("          is_fs=0\n");
            sb.append("          case \"$line\" in *\"Force stopping $SELF_PKG\"*) is_fs=1 ;; esac\n");
            sb.append("          ev=$(printf '%s' \"$line\" | cut -c 1-200)\n");
            sb.append("          heal_self \"$is_fs\" \"$ev\" </dev/null &\n");
            sb.append("        fi\n");
            sb.append("        ;;\n");
            if (!gmsPkg.isEmpty()) {
                sb.append("      *\"Force stopping $GMS_PKG\"*|*am_kill*\"$GMS_PKG\"*|*am_proc_died*\"$GMS_PKG\"*)\n");
                sb.append("        [ -n \"$GMS_PKG\" ] || continue\n");
                sb.append("        now=$(date +%s 2>/dev/null)\n");
                sb.append("        [ -z \"$now\" ] && now=0\n");
                sb.append("        if [ $((now - LAST_GMS)) -ge 10 ]; then\n");
                sb.append("          LAST_GMS=$now\n");
                sb.append("          is_fs=0\n");
                sb.append("          case \"$line\" in *\"Force stopping $GMS_PKG\"*) is_fs=1 ;; esac\n");
                sb.append("          ev=$(printf '%s' \"$line\" | cut -c 1-200)\n");
                sb.append("          heal_gms \"$is_fs\" \"$ev\" </dev/null &\n");
                sb.append("        fi\n");
                sb.append("        ;;\n");
            }
            sb.append("    esac\n");
            sb.append("  done\n");
            sb.append("  lc_end=$(date +%s 2>/dev/null)\n");
            sb.append("  [ -z \"$lc_end\" ] && lc_end=0\n");
            sb.append("  lc_dur=$((lc_end - lc_start))\n");
            sb.append("  lc_err=$(tr '\\n' ' ' < \"$ERRFILE\" 2>/dev/null | cut -c 1-240)\n");
            sb.append("  wlog \"logcat stream ended after ${lc_dur}s (regex=$USE_REGEX, err=[$lc_err])\"\n");
            sb.append("  if [ \"$USE_REGEX\" = \"1\" ] && [ \"$lc_dur\" -le 3 ]; then\n");
            sb.append("    USE_REGEX=0\n");
            sb.append("    wlog \"Switching logcat stream to non-regex fallback\"\n");
            sb.append("  fi\n");
            sb.append("  sleep 5\n");
            sb.append("done\n");
            sb.append("MORPHE_NWD_EOF\n");
            sb.append("chmod 700 \"$SCRIPT\" 2>/dev/null\n");
            sb.append("if command -v setsid >/dev/null 2>&1; then\n");
            sb.append("  setsid sh \"$SCRIPT\" </dev/null >/dev/null 2>&1 &\n");
            sb.append("else\n");
            sb.append("  nohup sh \"$SCRIPT\" </dev/null >/dev/null 2>&1 &\n");
            sb.append("fi\n");
            sb.append("sleep 0.3\n");
            sb.append("if [ -f \"$PIDFILE\" ]; then\n");
            sb.append("  p=$(cat \"$PIDFILE\" 2>/dev/null)\n");
            sb.append("  if [ -n \"$p\" ] && kill -0 \"$p\" 2>/dev/null; then\n");
            sb.append("    echo \"PID=$p\"\n");
            sb.append("  else\n");
            sb.append("    echo \"FAILED\"\n");
            sb.append("  fi\n");
            sb.append("else\n");
            sb.append("  echo \"FAILED\"\n");
            sb.append("fi\n");

            ShizukuBridge.ExecResult res = ShizukuBridge.exec(ctx, new String[]{"sh", "-c", sb.toString()}, CMD_TIMEOUT_MS);
            String out = res.output == null ? "" : res.output;
            int idx = out.indexOf("PID=");
            if (res.exitCode == 0 && idx >= 0) {
                String rawPid = out.substring(idx + 4).trim();
                int end = 0;
                while (end < rawPid.length() && Character.isDigit(rawPid.charAt(end))) {
                    end++;
                }
                String pid = rawPid.substring(0, end);
                if (!pid.isEmpty()) {
                    String msg = "Native Watchdog v" + WATCHDOG_SCRIPT_VERSION + " active (PID " + pid + ")";
                    record(ctx, msg);
                    return new OpResult(true, msg);
                }
            }
            String err = "Watchdog start failed (exit " + res.exitCode + ")" + (out.isEmpty() ? "" : ": " + out);
            record(ctx, err);
            return new OpResult(false, err);
        }
    }

    public static OpResult stopWatchdogViaShizuku(Context context) {
        if (context == null) return new OpResult(false, "Context unavailable");
        Context ctx = appOrSelf(context);
        if (!ShizukuBridge.isRunning(ctx)) {
            return new OpResult(false, "Shizuku is not running.");
        }
        if (!ShizukuBridge.isAuthorized(ctx)) {
            return new OpResult(false, "Shizuku is not authorized.");
        }
        synchronized (WATCHDOG_LOCK) {
            String selfPkg = sanitizePackage(ctx.getPackageName());
            StringBuilder sb = new StringBuilder();
            sb.append("PIDFILE='").append(watchdogPidPath(selfPkg)).append("'\n");
            sb.append("SCRIPT='").append(watchdogScriptPath(selfPkg)).append("'\n");
            sb.append("ERRFILE='").append(watchdogErrPath(selfPkg)).append("'\n");
            sb.append("OLD_PIDFILE='").append(legacyWatchdogPidPath(selfPkg)).append("'\n");
            sb.append("OLD_SCRIPT='").append(legacyWatchdogScriptPath(selfPkg)).append("'\n");
            appendKillPidFile(sb, "\"$OLD_PIDFILE\"");
            appendKillPidFile(sb, "\"$PIDFILE\"");
            sb.append("rm -f \"$PIDFILE\" \"$SCRIPT\" \"$ERRFILE\" \"$OLD_PIDFILE\" \"$OLD_SCRIPT\"\n");
            sb.append("true\n");
            ShizukuBridge.ExecResult res = ShizukuBridge.exec(ctx, new String[]{"sh", "-c", sb.toString()}, CMD_TIMEOUT_MS);
            if (res.exitCode == 0) {
                String msg = "Native Watchdog stopped";
                record(ctx, msg);
                return new OpResult(true, msg);
            }
            return new OpResult(false, "Stop exited " + res.exitCode + (res.output.isEmpty() ? "" : ": " + res.output));
        }
    }

    /**
     * Reads current Native Watchdog status, package process/stopped state for Patched Voice,
     * Morphe MicroG 8, and Stock Google Voice, and the tail of the persistent watchdog log.
     * MUST be called from a background thread.
     */
    public static String readWatchdogDiagnosticsViaShizuku(Context context) {
        if (context == null) return "Context unavailable.";
        Context ctx = appOrSelf(context);
        if (!ShizukuBridge.isRunning(ctx)) {
            return "Shizuku is not running. Start Shizuku to read Watchdog diagnostics.";
        }
        if (!ShizukuBridge.isAuthorized(ctx)) {
            return "Shizuku is not authorized. Grant permission first to read Watchdog diagnostics.";
        }
        String selfPkg = sanitizePackage(ctx.getPackageName());
        String gmsPkg = sanitizePackage(PatchSettings.getGmsPackage(ctx));
        String stockPkg = sanitizePackage(STOCK_VOICE_PKG);
        String pidPath = watchdogPidPath(selfPkg);
        String scriptPath = watchdogScriptPath(selfPkg);
        String logPath = watchdogLogPath(selfPkg);

        StringBuilder sb = new StringBuilder();
        sb.append("PIDFILE='").append(pidPath).append("'\n");
        sb.append("SCRIPT='").append(scriptPath).append("'\n");
        sb.append("LOGFILE='").append(logPath).append("'\n");
        sb.append("u0() { l=$(dumpsys -t 5 package \"$1\" 2>/dev/null | grep 'User 0:.*stopped=' | head -n 1); ");
        sb.append("[ -z \"$l\" ] && l=$(dumpsys package \"$1\" 2>/dev/null | grep 'User 0:.*stopped=' | head -n 1); ");
        sb.append("echo \"${l:-unavailable}\"; }\n");
        sb.append("echo '=== Watchdog ==='\n");
        sb.append("if [ -f \"$PIDFILE\" ]; then p=$(cat \"$PIDFILE\" 2>/dev/null); ");
        sb.append("if [ -n \"$p\" ] && kill -0 \"$p\" 2>/dev/null; then st='alive'; else st='dead'; fi; ");
        sb.append("echo \"pid=${p:-none} status=$st\"; else echo 'pid=none status=not_started'; fi\n");
        sb.append("ver=$(grep '^# MORPHE_NWD_VER=' \"$SCRIPT\" 2>/dev/null | head -n 1); ");
        sb.append("echo \"script=${ver:-missing}\"\n");
        sb.append("echo \"=== Patched Voice (").append(selfPkg).append(") ===\"\n");
        sb.append("echo \"pid=$(pidof '").append(selfPkg).append("' 2>/dev/null || echo none)\"\n");
        sb.append("echo \"state=$(u0 '").append(selfPkg).append("')\"\n");
        if (!gmsPkg.isEmpty()) {
            sb.append("echo \"=== Morphe MicroG 8 (").append(gmsPkg).append(") ===\"\n");
            sb.append("echo \"pid=$(pidof '").append(gmsPkg).append("' 2>/dev/null || echo none) persistent_pid=$(pidof '").append(gmsPkg).append(":persistent' 2>/dev/null || echo none)\"\n");
            sb.append("echo \"state=$(u0 '").append(gmsPkg).append("')\"\n");
        }
        sb.append("echo \"=== Stock Google Voice (").append(stockPkg).append(") ===\"\n");
        sb.append("if pm path '").append(stockPkg).append("' >/dev/null 2>&1; then\n");
        sb.append("  echo \"installed=true pid=$(pidof '").append(stockPkg).append("' 2>/dev/null || echo none)\"\n");
        sb.append("  echo \"state=$(u0 '").append(stockPkg).append("')\"\n");
        sb.append("else\n");
        sb.append("  echo 'installed=false'\n");
        sb.append("fi\n");
        sb.append("echo '=== Recent Debug Logs ==='\n");
        sb.append("logs=$(ls -1t /sdcard/Download/morphe-voice-logcat-* '/sdcard/Android/data/")
                .append(selfPkg).append("/files/Download/'morphe-voice-logcat-* 2>/dev/null | head -n 10)\n");
        sb.append("if [ -n \"$logs\" ]; then printf '%s\\n' \"$logs\"; else echo '(none found)'; fi\n");
        sb.append("echo '=== Watchdog Log (last 40 lines) ==='\n");
        sb.append("if [ -f \"$LOGFILE\" ]; then tail -n 40 \"$LOGFILE\" 2>/dev/null; else echo '(no watchdog log yet)'; fi\n");

        ShizukuBridge.ExecResult res = ShizukuBridge.exec(ctx, new String[]{"sh", "-c", sb.toString()}, 5_000L);
        String out = res.output == null ? "" : res.output.trim();
        if (out.isEmpty()) {
            return "No diagnostics output (exit " + res.exitCode + ").";
        }
        return out;
    }

    public static void ensureWatchdogIfEnabledAsync(Context context) {
        ensureWatchdogIfEnabledAsync(context, true);
    }

    private static void ensureWatchdogIfEnabledAsync(Context context, boolean force) {
        if (context == null) return;
        final Context ctx = appOrSelf(context);
        if (!PatchSettings.isNativeWatchdogEnabled(ctx)) return;
        if (!force) {
            long now = SystemClock.elapsedRealtime();
            long last = LAST_WATCHDOG_ENSURE_MS.get();
            if (last > 0L && (now - last) < WATCHDOG_ENSURE_COOLDOWN_MS) {
                return;
            }
            if (!LAST_WATCHDOG_ENSURE_MS.compareAndSet(last, now)) {
                return;
            }
        }
        Thread t = new Thread(() -> ensureWatchdogRunningAndGetPidViaShizuku(ctx), "MorpheWatchdogEnsure");
        t.setDaemon(true);
        t.start();
    }

    // endregion

    // region Passive drift check & auto-reapply.

    public static void checkAndAutoReapplyDriftAsync(Context context, final String reason) {
        if (context == null) return;
        final Context ctx = appOrSelf(context);
        if (!PatchSettings.isReliabilitySetupApplied(ctx)
                || !PatchSettings.isReliabilityAutoReapplyEnabled(ctx)) {
            return;
        }
        if (!DRIFT_CHECK_IN_FLIGHT.compareAndSet(false, true)) {
            return;
        }
        Thread t = new Thread(() -> {
            try {
                if (!ShizukuBridge.isRunning(ctx) || !ShizukuBridge.isAuthorized(ctx)) {
                    return;
                }
                String selfPkg = sanitizePackage(ctx.getPackageName());
                String gmsPkg = sanitizePackage(PatchSettings.getGmsPackage(ctx));
                boolean gmsInstalled = getAppVersionName(ctx, gmsPkg) != null;

                long curVoiceVer = getAppVersionCode(ctx, selfPkg);
                long curGmsVer = gmsInstalled ? getAppVersionCode(ctx, gmsPkg) : -1L;
                boolean versionChanged = (curVoiceVer != PatchSettings.getLastAppliedVoiceVerCode(ctx))
                        || (curGmsVer != PatchSettings.getLastAppliedGmsVerCode(ctx));

                long now = SystemClock.elapsedRealtime();
                long last = LAST_DRIFT_CHECK_MS.get();
                if (!versionChanged && last > 0L && (now - last) < DRIFT_CHECK_COOLDOWN_MS) {
                    return;
                }
                LAST_DRIFT_CHECK_MS.set(now);

                List<String> drifted = new ArrayList<>();
                if (!isSelfIgnoringBatteryOptimizations(ctx)) {
                    drifted.add("voice_doze");
                }
                if (!canUseFullScreenIntent(ctx)) {
                    drifted.add("voice_fsi");
                }
                PermissionAudit permAudit = auditPermissions(ctx);
                if (!permAudit.missingCriticalCall.isEmpty()) {
                    drifted.add("call_perms");
                }
                if (versionChanged) {
                    drifted.add("app_updated");
                }
                if (gmsInstalled && !isPackageInDozeWhitelistViaShizuku(ctx, gmsPkg)) {
                    drifted.add("microg_doze");
                }
                if (PatchSettings.isXiaomiDevice()) {
                    HyperOsStatus hos = getHyperOsStatus(ctx);
                    if (!hos.milletOk) drifted.add("millet");
                    if (!hos.aurogonOk) drifted.add("aurogon");
                }

                if (!drifted.isEmpty()) {
                    String summary = joinStrings(drifted, ",");
                    OpResult res = applyReliabilitySetupViaShizuku(ctx, false);
                    if (res.success) {
                        record(ctx, "Auto-reapplied drifted exemptions (" + reason + ": " + summary + ")");
                    } else {
                        Log.w(TAG, "Auto-reapply failed (" + reason + ": " + summary + "): " + res.message);
                    }
                }
                if (versionChanged && PatchSettings.isNativeWatchdogEnabled(ctx)) {
                    ensureWatchdogIfEnabledAsync(ctx);
                }
            } catch (Throwable tr) {
                Log.w(TAG, "Drift check failed: " + tr.getMessage());
            } finally {
                DRIFT_CHECK_IN_FLIGHT.set(false);
            }
        }, "MorpheDriftCheck");
        t.setDaemon(true);
        t.start();
    }

    // endregion

    // region Shared utilities.

    private static Context appOrSelf(Context context) {
        Context app = context.getApplicationContext();
        return app != null ? app : context;
    }

    private static void record(Context context, String msg) {
        Log.w(TAG, msg);
        if (context != null) {
            PatchSettings.recordReliabilityStatus(context, msg);
        }
    }

    static String sanitizePackage(String pkg) {
        if (pkg == null) return "";
        StringBuilder sb = new StringBuilder(pkg.length());
        for (int i = 0; i < pkg.length(); i++) {
            char c = pkg.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')
                    || (c >= '0' && c <= '9') || c == '.' || c == '_') {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    static String sanitizePermission(String perm) {
        return sanitizePackage(perm);
    }

    static String sanitizeOpName(String op) {
        if (op == null) return "";
        StringBuilder sb = new StringBuilder(op.length());
        for (int i = 0; i < op.length(); i++) {
            char c = op.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')
                    || (c >= '0' && c <= '9') || c == '_' || c == ':') {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    // endregion
}
