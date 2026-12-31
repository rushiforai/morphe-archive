package app.flip.emergency;

import android.app.NotificationManager;
import android.content.ContentProviderClient;
import android.content.ContentResolver;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.PowerManager;
import android.os.SystemClock;
import android.provider.Settings;
import android.util.Log;

import java.util.ArrayList;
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

    private static final int MIN_MICROG_MAJOR = 8;
    private static final int MIN_MICROG_MINOR = 0;
    private static final int MIN_MICROG_PATCH = 2;

    private static final String KEY_MILLET = "MILLET_NO_RESTRICT_APP";
    private static final String KEY_GAME_ALLOWLIST = "com.miui.game.allowlist";
    private static final String KEY_AUROGON_ENABLE = "aurogon_enable";
    private static final String BROADCAST_CTRL_PREFIX = "broadcastctrl:";
    private static final String LEGACY_RELAY_LISTENER_CLASS = "app.flip.emergency.StockVoiceRelayService";

    private static final long CMD_TIMEOUT_MS = 10_000L;
    private static final long DRIFT_CHECK_COOLDOWN_MS = 5L * 60L * 1000L;

    private static final Object INIT_LOCK = new Object();
    private static final AtomicLong LAST_DRIFT_CHECK_MS = new AtomicLong(0L);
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

    // region One-tap setup, full revert & legacy v1.0.11 cleanup.

    /**
     * Applies full Android/Samsung/HyperOS call-readiness exemptions to both Patched Voice and
     * Morphe MicroG 8, reverts leftover v1.0.15/16 Stock Voice mutes/listener, pokes MicroG 8's
     * exported TriggerReceiver once, and optionally starts the Native-Only Shizuku Watchdog.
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

        // One-shot exported TriggerReceiver reconnect poke to Morphe MicroG 8.
        if (gmsInstalled) {
            sb.append("am broadcast -a org.microg.gms.gcm.FORCE_TRY_RECONNECT -n ")
                    .append(gmsPkg).append("/org.microg.gms.gcm.TriggerReceiver >/dev/null 2>&1; ");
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

    /** Returns the active UID-2000 native watchdog PID string if running, or null otherwise. */
    public static String getWatchdogPidViaShizuku(Context context) {
        if (context == null) return null;
        Context ctx = appOrSelf(context);
        if (!ShizukuBridge.isRunning(ctx) || !ShizukuBridge.isAuthorized(ctx)) {
            return null;
        }
        String selfPkg = sanitizePackage(ctx.getPackageName());
        String pidFile = watchdogPidPath(selfPkg);
        String cmd = "if [ -f '" + pidFile + "' ]; then "
                + "p=$(cat '" + pidFile + "' 2>/dev/null); "
                + "if [ -n \"$p\" ] && kill -0 \"$p\" 2>/dev/null "
                + "&& grep -q 'morphe_native_watchdog_" + selfPkg + "' \"/proc/$p/cmdline\" 2>/dev/null; then "
                + "echo \"$p\"; fi; fi";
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

    public static OpResult startWatchdogViaShizuku(Context context) {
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
        String scriptPath = watchdogScriptPath(selfPkg);
        String pidPath = watchdogPidPath(selfPkg);
        String legacyScriptPath = legacyWatchdogScriptPath(selfPkg);
        String legacyPidPath = legacyWatchdogPidPath(selfPkg);
        int isXiaomiFlag = PatchSettings.isXiaomiDevice() ? 1 : 0;

        StringBuilder sb = new StringBuilder();
        sb.append("SCRIPT='").append(scriptPath).append("'\n");
        sb.append("PIDFILE='").append(pidPath).append("'\n");
        sb.append("OLD_SCRIPT='").append(legacyScriptPath).append("'\n");
        sb.append("OLD_PIDFILE='").append(legacyPidPath).append("'\n");
        appendKillPidFile(sb, "\"$OLD_PIDFILE\"");
        sb.append("rm -f \"$OLD_SCRIPT\"\n");
        appendKillPidFile(sb, "\"$PIDFILE\"");
        sb.append("sleep 0.2\n");
        sb.append("cat > \"$SCRIPT\" <<'MORPHE_NWD_EOF'\n");
        sb.append("#!/system/bin/sh\n");
        sb.append("SELF_PKG='").append(selfPkg).append("'\n");
        sb.append("GMS_PKG='").append(gmsPkg).append("'\n");
        sb.append("IS_XIAOMI='").append(isXiaomiFlag).append("'\n");
        sb.append("PIDFILE='").append(pidPath).append("'\n");
        sb.append("LAST_SELF=0\n");
        sb.append("LAST_GMS=0\n\n");
        sb.append("trap 'trap \"\" TERM INT HUP; if [ \"$(cat \"$PIDFILE\" 2>/dev/null)\" = \"$$\" ]; then rm -f \"$PIDFILE\"; fi; kill 0 2>/dev/null; exit 0' TERM INT HUP\n");
        sb.append("echo \"$$\" > \"$PIDFILE\"\n\n");
        sb.append("unstop_pkg() {\n");
        sb.append("  cmd package unstop --user 0 \"$1\" >/dev/null 2>&1 || cmd package unstop \"$1\" >/dev/null 2>&1\n");
        sb.append("  if [ \"$IS_XIAOMI\" = \"1\" ]; then\n");
        sb.append("    cmd appops set \"$1\" 10008 allow >/dev/null 2>&1\n");
        sb.append("  fi\n");
        sb.append("}\n\n");
        sb.append("is_stopped() {\n");
        sb.append("  (dumpsys -t 3 package \"$1\" 2>/dev/null || dumpsys package \"$1\" 2>/dev/null) | grep -q 'User 0:.*stopped=true'\n");
        sb.append("}\n\n");
        sb.append("while true; do\n");
        sb.append("  logcat -b events -T 1 -s am_proc_died:I 2>/dev/null | while IFS= read -r line; do\n");
        sb.append("    case \"$line\" in\n");
        sb.append("      *am_proc_died*\"$SELF_PKG\"*)\n");
        sb.append("        now=$(date +%s 2>/dev/null)\n");
        sb.append("        [ -z \"$now\" ] && now=0\n");
        sb.append("        if [ $((now - LAST_SELF)) -ge 10 ]; then\n");
        sb.append("          LAST_SELF=$now\n");
        sb.append("          (\n");
        sb.append("            sleep 1\n");
        sb.append("            if is_stopped \"$SELF_PKG\"; then\n");
        sb.append("              unstop_pkg \"$SELF_PKG\"\n");
        sb.append("              content call --uri \"content://${SELF_PKG}.shizuku\" --method ping >/dev/null 2>&1\n");
        sb.append("            fi\n");
        sb.append("          ) &\n");
        sb.append("        fi\n");
        sb.append("        ;;\n");
        sb.append("      *am_proc_died*\"$GMS_PKG\"*)\n");
        sb.append("        now=$(date +%s 2>/dev/null)\n");
        sb.append("        [ -z \"$now\" ] && now=0\n");
        sb.append("        if [ $((now - LAST_GMS)) -ge 15 ]; then\n");
        sb.append("          LAST_GMS=$now\n");
        sb.append("          (\n");
        sb.append("            sleep 1\n");
        sb.append("            if pm path \"$GMS_PKG\" >/dev/null 2>&1; then\n");
        sb.append("              if is_stopped \"$GMS_PKG\" || [ -z \"$(pidof \"${GMS_PKG}:persistent\" 2>/dev/null)\" ]; then\n");
        sb.append("                unstop_pkg \"$GMS_PKG\"\n");
        sb.append("                cmd deviceidle tempwhitelist -d 30000 \"$GMS_PKG\" >/dev/null 2>&1\n");
        sb.append("                am broadcast -a org.microg.gms.gcm.FORCE_TRY_RECONNECT -n \"${GMS_PKG}/org.microg.gms.gcm.TriggerReceiver\" >/dev/null 2>&1\n");
        sb.append("              fi\n");
        sb.append("            fi\n");
        sb.append("          ) &\n");
        sb.append("        fi\n");
        sb.append("        ;;\n");
        sb.append("    esac\n");
        sb.append("  done\n");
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
                String msg = "Native Watchdog active (PID " + pid + ")";
                record(ctx, msg);
                return new OpResult(true, msg);
            }
        }
        String err = "Watchdog start failed (exit " + res.exitCode + ")" + (out.isEmpty() ? "" : ": " + out);
        record(ctx, err);
        return new OpResult(false, err);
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
        String selfPkg = sanitizePackage(ctx.getPackageName());
        StringBuilder sb = new StringBuilder();
        sb.append("PIDFILE='").append(watchdogPidPath(selfPkg)).append("'\n");
        sb.append("SCRIPT='").append(watchdogScriptPath(selfPkg)).append("'\n");
        sb.append("OLD_PIDFILE='").append(legacyWatchdogPidPath(selfPkg)).append("'\n");
        sb.append("OLD_SCRIPT='").append(legacyWatchdogScriptPath(selfPkg)).append("'\n");
        appendKillPidFile(sb, "\"$OLD_PIDFILE\"");
        appendKillPidFile(sb, "\"$PIDFILE\"");
        sb.append("rm -f \"$PIDFILE\" \"$SCRIPT\" \"$OLD_PIDFILE\" \"$OLD_SCRIPT\"\n");
        sb.append("true\n");
        ShizukuBridge.ExecResult res = ShizukuBridge.exec(ctx, new String[]{"sh", "-c", sb.toString()}, CMD_TIMEOUT_MS);
        if (res.exitCode == 0) {
            String msg = "Native Watchdog stopped";
            record(ctx, msg);
            return new OpResult(true, msg);
        }
        return new OpResult(false, "Stop exited " + res.exitCode + (res.output.isEmpty() ? "" : ": " + res.output));
    }

    public static void ensureWatchdogIfEnabledAsync(Context context) {
        if (context == null) return;
        final Context ctx = appOrSelf(context);
        if (!PatchSettings.isNativeWatchdogEnabled(ctx)) return;
        Thread t = new Thread(() -> {
            if (!ShizukuBridge.isRunning(ctx) || !ShizukuBridge.isAuthorized(ctx)) {
                return;
            }
            if (getWatchdogPidViaShizuku(ctx) == null) {
                startWatchdogViaShizuku(ctx);
            }
        }, "MorpheWatchdogEnsure");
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

    // endregion
}
