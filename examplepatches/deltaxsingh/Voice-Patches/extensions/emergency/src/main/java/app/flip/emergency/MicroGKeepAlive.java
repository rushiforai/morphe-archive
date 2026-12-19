package app.flip.emergency;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.SystemClock;
import android.util.Log;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Keeps MicroG RE (app.revanced.android.gms) and its Cloud Messaging (McsService) connection alive
 * on aggressive OEM ROMs (such as Xiaomi HyperOS) using Shizuku when running and authorized.
 *
 * Strictly scoped per-app ONLY (MicroG RE + patched Google Voice) — never disables global Doze,
 * cached-app freezing, or battery management for other apps on the device:
 *  1. Applies per-app OS exemptions (appops RUN_IN_BACKGROUND / RUN_ANY_IN_BACKGROUND / WAKE_LOCK /
 *     START_FOREGROUND, deviceidle Doze whitelist, and active standby bucket) to both MicroG RE and
 *     the patched Google Voice package, refreshed hourly.
 *  2. On Xiaomi/Redmi/POCO HyperOS devices, appends ONLY MicroG RE and patched Google Voice to
 *     HyperOS's per-app memory-freeze, network-priority, and low-latency whitelists (preserving
 *     any existing entries).
 *  3. Periodically wakes/nudges MicroG RE's McsService (CONNECT + HEARTBEAT, with TriggerReceiver
 *     RECONNECT fallback) so the Cloud Messaging push socket stays connected for incoming calls.
 */
public class MicroGKeepAlive extends ContentProvider {
    private static final String TAG = "MorpheMicroGKeepAlive";

    static final String ACTION_TICK = "app.flip.emergency.ACTION_MICROG_KEEPALIVE_TICK";
    private static final int ALARM_REQUEST_CODE = 9112;

    private static final long EXEMPTION_REFRESH_MS = 60L * 60L * 1000L;
    private static final long UNAVAILABLE_LOG_COOLDOWN_MS = 30L * 60L * 1000L;
    private static final long CMD_TIMEOUT_MS = 6_000L;

    private static volatile Context appContext;
    private static volatile boolean initialized;
    private static volatile long lastExemptionsAppliedMs;
    private static volatile long lastUnavailableLogMs;

    private static final AtomicBoolean TICK_IN_PROGRESS = new AtomicBoolean(false);

    public static final class RevertResult {
        public final boolean success;
        public final String message;

        public RevertResult(boolean success, String message) {
            this.success = success;
            this.message = message;
        }
    }

    @Override
    public boolean onCreate() {
        Context ctx = getContext();
        if (ctx != null) {
            init(ctx);
        }
        return true;
    }

    public static void init(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        appContext = app != null ? app : context;
        if (initialized) return;
        synchronized (MicroGKeepAlive.class) {
            if (initialized) return;
            initialized = true;
        }
        Log.w(TAG, "MicroG RE keep-alive initialized (per-app only, enabled="
                + PatchSettings.isKeepAliveEnabled(appContext)
                + ", interval=" + PatchSettings.getKeepAliveIntervalMinutes(appContext) + "m)");
        if (PatchSettings.isKeepAliveEnabled(appContext)) {
            scheduleNextTick(appContext);
        } else {
            cancelScheduledTick(appContext);
        }
        ShizukuBridge.addOnAuthorizedListener(() -> {
            if (PatchSettings.isKeepAliveEnabled(appContext)) {
                runTick(appContext, true);
            }
        });
    }

    public static void onSettingsChanged(Context context) {
        if (context == null) return;
        final Context ctx = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        if (!PatchSettings.isKeepAliveEnabled(ctx)) {
            cancelScheduledTick(ctx);
            PatchSettings.recordKeepAliveStatus(ctx, "Disabled (heartbeat paused)");
            Log.w(TAG, "MicroG RE keep-alive disabled in Patch settings");
            return;
        }
        scheduleNextTick(ctx);
        Thread t = new Thread(() -> runTick(ctx, true), "MorpheKeepAliveApply");
        t.setDaemon(true);
        t.start();
    }

    public static void cancelScheduledTick(Context context) {
        if (context == null) return;
        Context ctx = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        try {
            AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
            if (am == null) return;
            PendingIntent pi = buildTickPendingIntent(ctx);
            am.cancel(pi);
        } catch (Throwable t) {
            Log.w(TAG, "Failed to cancel keep-alive alarm: " + t.getMessage());
        }
    }

    public static void scheduleNextTick(Context context) {
        if (context == null) return;
        Context ctx = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        if (!PatchSettings.isKeepAliveEnabled(ctx)) {
            cancelScheduledTick(ctx);
            return;
        }
        try {
            AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
            if (am == null) return;

            PendingIntent pi = buildTickPendingIntent(ctx);
            long triggerAt = SystemClock.elapsedRealtime()
                    + PatchSettings.getKeepAliveIntervalMinutes(ctx) * 60_000L;

            if (Build.VERSION.SDK_INT >= 23) {
                am.setAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, triggerAt, pi);
            } else {
                am.set(AlarmManager.ELAPSED_REALTIME_WAKEUP, triggerAt, pi);
            }
        } catch (Throwable t) {
            Log.e(TAG, "Failed to schedule keep-alive alarm", t);
        }
    }

    private static PendingIntent buildTickPendingIntent(Context ctx) {
        Intent intent = new Intent(ctx, MicroGKeepAliveReceiver.class);
        intent.setAction(ACTION_TICK);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }
        return PendingIntent.getBroadcast(ctx, ALARM_REQUEST_CODE, intent, flags);
    }

    public static String runTick(Context context, boolean forceExemptions) {
        if (context == null) return "Context unavailable";
        Context ctx = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        if (!PatchSettings.isKeepAliveEnabled(ctx)) {
            PatchSettings.recordKeepAliveStatus(ctx, "Disabled");
            return "Disabled";
        }
        if (!TICK_IN_PROGRESS.compareAndSet(false, true)) {
            return "Tick already in progress";
        }
        try {
            if (!ShizukuBridge.isRunning(ctx)) {
                long now = SystemClock.elapsedRealtime();
                if (lastUnavailableLogMs == 0 || (now - lastUnavailableLogMs) >= UNAVAILABLE_LOG_COOLDOWN_MS) {
                    lastUnavailableLogMs = now;
                    Log.w(TAG, "Shizuku not running; skipping MicroG keep-alive tick");
                }
                String msg = "Skipped — Shizuku not running";
                PatchSettings.recordKeepAliveStatus(ctx, msg);
                return msg;
            }
            if (!ShizukuBridge.isAuthorized(ctx)) {
                long now = SystemClock.elapsedRealtime();
                if (lastUnavailableLogMs == 0 || (now - lastUnavailableLogMs) >= UNAVAILABLE_LOG_COOLDOWN_MS) {
                    lastUnavailableLogMs = now;
                    Log.w(TAG, "Shizuku not authorized; skipping MicroG keep-alive tick");
                }
                String msg = "Skipped — Shizuku not authorized";
                PatchSettings.recordKeepAliveStatus(ctx, msg);
                return msg;
            }

            String gmsPkg = sanitizePackage(PatchSettings.getGmsPackage(ctx));
            String selfPkg = sanitizePackage(ctx.getPackageName());
            if (gmsPkg.isEmpty() || selfPkg.isEmpty()) return "Invalid package name";

            long now = SystemClock.elapsedRealtime();
            boolean appliedExemptions = false;
            if (forceExemptions || lastExemptionsAppliedMs == 0
                    || (now - lastExemptionsAppliedMs) >= EXEMPTION_REFRESH_MS) {
                applyPerAppExemptions(ctx, gmsPkg, selfPkg, PatchSettings.isKeepAliveHyperOsEnabled(ctx));
                lastExemptionsAppliedMs = now;
                appliedExemptions = true;
            }

            boolean nudged = nudgeMicroGCloudMessaging(ctx, gmsPkg);
            String status = (appliedExemptions ? "Exemptions refreshed; " : "")
                    + (nudged ? "MicroG RE MCS nudged" : "MCS nudge returned error (check logs)");
            PatchSettings.recordKeepAliveStatus(ctx, status);
            return status;
        } catch (Throwable t) {
            Log.e(TAG, "MicroG RE keep-alive tick failed", t);
            String msg = "Failed: " + t.getMessage();
            PatchSettings.recordKeepAliveStatus(ctx, msg);
            return msg;
        } finally {
            TICK_IN_PROGRESS.set(false);
        }
    }

    /**
     * Reverts every OS and HyperOS per-app exemption previously applied by MicroG RE keep-alive
     * for MicroG RE and patched Google Voice ONLY (preserving all other apps' settings), cancels
     * scheduled heartbeats, and disables keep-alive. Intended for battery-drain testing or clean rollback.
     */
    public static RevertResult revertAllExemptions(Context context) {
        if (context == null) {
            return new RevertResult(false, "Context unavailable");
        }
        Context ctx = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        if (!ShizukuBridge.isRunning(ctx)) {
            return new RevertResult(false, "Shizuku is not running. Start Shizuku to revert OS/HyperOS exemptions.");
        }
        if (!ShizukuBridge.isAuthorized(ctx)) {
            return new RevertResult(false, "Shizuku is not authorized. Grant Shizuku permission first to revert exemptions.");
        }

        String gmsPkg = sanitizePackage(PatchSettings.getGmsPackage(ctx));
        String selfPkg = sanitizePackage(ctx.getPackageName());
        if (gmsPkg.isEmpty() || selfPkg.isEmpty()) {
            return new RevertResult(false, "Invalid package name");
        }

        // Disable keep-alive and cancel pending alarm before reverting OS state so no tick races us.
        PatchSettings.setKeepAliveEnabled(ctx, false);
        cancelScheduledTick(ctx);
        lastExemptionsAppliedMs = 0L;

        StringBuilder script = new StringBuilder();
        appendPkgRevert(script, gmsPkg);
        appendPkgRevert(script, selfPkg);

        if (PatchSettings.isXiaomiDevice()) {
            // Remove ONLY gmsPkg and selfPkg from HyperOS per-app whitelists, preserving all other apps.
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
                    .append("rm_wl cloud_memory_freeze_whitelist ").append(gmsPkg).append(' ').append(selfPkg).append("; ")
                    .append("rm_wl cloud_network_priority_whitelist ").append(gmsPkg).append(' ').append(selfPkg).append("; ")
                    .append("rm_wl cloud_lowlatency_whitelist ").append(gmsPkg).append(' ').append(selfPkg).append("; ");
        }
        script.append("true");

        ShizukuBridge.ExecResult res = ShizukuBridge.exec(
                ctx,
                new String[]{"sh", "-c", script.toString()},
                CMD_TIMEOUT_MS);
        Log.w(TAG, "Reverted per-app exemptions (gms=" + gmsPkg + ", self=" + selfPkg
                + ", hyperOs=" + PatchSettings.isXiaomiDevice()
                + ") exit=" + res.exitCode + (res.output.isEmpty() ? "" : " out=" + res.output));

        if (res.exitCode == 0) {
            String msg = "Reverted — per-app Doze, appops, standby & HyperOS whitelists cleared; keep-alive off";
            PatchSettings.recordKeepAliveStatus(ctx, msg);
            return new RevertResult(true, msg);
        }
        String err = "Revert command exited with code " + res.exitCode
                + (res.output.isEmpty() ? "" : ": " + res.output);
        PatchSettings.recordKeepAliveStatus(ctx, err);
        return new RevertResult(false, err);
    }

    private static void appendPkgRevert(StringBuilder sb, String pkg) {
        sb.append("cmd appops set ").append(pkg).append(" RUN_IN_BACKGROUND default 2>/dev/null; ");
        sb.append("cmd appops set ").append(pkg).append(" RUN_ANY_IN_BACKGROUND default 2>/dev/null; ");
        sb.append("cmd appops set ").append(pkg).append(" WAKE_LOCK default 2>/dev/null; ");
        sb.append("cmd appops set ").append(pkg).append(" START_FOREGROUND default 2>/dev/null; ");
        sb.append("dumpsys deviceidle whitelist -").append(pkg).append(" >/dev/null 2>&1; ");
        sb.append("cmd deviceidle except-idle-whitelist -").append(pkg).append(" >/dev/null 2>&1; ");
        sb.append("am set-standby-bucket ").append(pkg).append(" working_set 2>/dev/null; ");
    }

    private static void applyPerAppExemptions(Context ctx, String gmsPkg, String selfPkg, boolean hyperOsWhitelist) {
        StringBuilder script = new StringBuilder();
        appendPkgExemptions(script, gmsPkg);
        appendPkgExemptions(script, selfPkg);

        if (hyperOsWhitelist && PatchSettings.isXiaomiDevice()) {
            // Strictly per-app HyperOS whitelists — preserves any existing entries and never disables
            // battery management, freezer, or network throttling globally for other apps.
            script.append("add_wl() { ")
                    .append("cur=$(settings get system \"$1\" 2>/dev/null); ")
                    .append("[ \"$cur\" = \"null\" ] && cur=\"\"; ")
                    .append("for p in \"$2\" \"$3\"; do ")
                    .append("case \",$cur,\" in *,\"$p\",*) ;; *) cur=\"${cur:+$cur,}$p\" ;; esac; ")
                    .append("done; ")
                    .append("settings put system \"$1\" \"$cur\" 2>/dev/null; ")
                    .append("}; ")
                    .append("add_wl cloud_memory_freeze_whitelist ").append(gmsPkg).append(' ').append(selfPkg).append("; ")
                    .append("add_wl cloud_network_priority_whitelist ").append(gmsPkg).append(' ').append(selfPkg).append("; ")
                    .append("add_wl cloud_lowlatency_whitelist ").append(gmsPkg).append(' ').append(selfPkg).append("; ");
        }
        script.append("true");

        ShizukuBridge.ExecResult res = ShizukuBridge.exec(
                ctx,
                new String[]{"sh", "-c", script.toString()},
                CMD_TIMEOUT_MS);
        Log.w(TAG, "Applied per-app exemptions (gms=" + gmsPkg + ", self=" + selfPkg
                + ", hyperOsWhitelist=" + (hyperOsWhitelist && PatchSettings.isXiaomiDevice())
                + ") exit=" + res.exitCode + (res.output.isEmpty() ? "" : " out=" + res.output));
    }

    private static void appendPkgExemptions(StringBuilder sb, String pkg) {
        sb.append("cmd appops set ").append(pkg).append(" RUN_IN_BACKGROUND allow 2>/dev/null; ");
        sb.append("cmd appops set ").append(pkg).append(" RUN_ANY_IN_BACKGROUND allow 2>/dev/null; ");
        sb.append("cmd appops set ").append(pkg).append(" WAKE_LOCK allow 2>/dev/null; ");
        sb.append("cmd appops set ").append(pkg).append(" START_FOREGROUND allow 2>/dev/null; ");
        sb.append("dumpsys deviceidle whitelist +").append(pkg).append(" >/dev/null 2>&1; ");
        sb.append("cmd deviceidle except-idle-whitelist +").append(pkg).append(" >/dev/null 2>&1; ");
        sb.append("am set-standby-bucket ").append(pkg).append(" active 2>/dev/null; ");
    }

    private static boolean nudgeMicroGCloudMessaging(Context ctx, String gmsPkg) {
        String mcsComponent = gmsPkg + "/org.microg.gms.gcm.McsService";
        String triggerComponent = gmsPkg + "/org.microg.gms.gcm.TriggerReceiver";
        String basePrefix = gmsPkg.endsWith(".android.gms")
                ? gmsPkg.substring(0, gmsPkg.length() - ".android.gms".length())
                : "app.revanced";
        String reconnectAction = basePrefix + ".gms.gcm.RECONNECT";
        String cmd = "out=$(am start-service -a org.microg.gms.gcm.mcs.CONNECT -n " + mcsComponent + " 2>&1); "
                + "rc=$?; "
                + "case \"$out\" in *[Ee]rror:*|*[Ee]xception*|*\"not allowed\"*) rc=1 ;; esac; "
                + "if [ $rc -ne 0 ]; then "
                + "  am broadcast -a " + reconnectAction + " -n " + triggerComponent + " 2>&1; "
                + "else "
                + "  am start-service -a org.microg.gms.gcm.mcs.HEARTBEAT -n " + mcsComponent + " 2>&1; "
                + "fi";

        ShizukuBridge.ExecResult res = ShizukuBridge.exec(
                ctx,
                new String[]{"sh", "-c", cmd},
                CMD_TIMEOUT_MS);
        Log.d(TAG, "MicroG MCS nudge exit=" + res.exitCode + " out=" + res.output);
        return res.exitCode == 0;
    }

    private static String sanitizePackage(String pkg) {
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

    @Override public Cursor query(Uri u, String[] p, String s, String[] a, String o) { return null; }
    @Override public String getType(Uri u) { return null; }
    @Override public Uri insert(Uri u, ContentValues v) { return null; }
    @Override public int delete(Uri u, String s, String[] a) { return 0; }
    @Override public int update(Uri u, ContentValues v, String s, String[] a) { return 0; }
}
