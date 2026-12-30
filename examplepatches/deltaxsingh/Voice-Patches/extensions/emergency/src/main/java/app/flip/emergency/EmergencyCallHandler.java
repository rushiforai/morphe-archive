package app.flip.emergency;

import android.Manifest;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.provider.Settings;
import android.telecom.TelecomManager;
import android.telephony.PhoneNumberUtils;
import android.telephony.TelephonyManager;
import android.util.Log;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Handles emergency call detection and placement when patched Google Voice is the default phone app.
 *
 * Escalation chain:
 *   Tier 1: Native TelecomManager.placeCall() (direct carrier emergency call, no Shizuku needed)
 *   Tier 2: Shizuku CALL_PRIVILEGED / CALL_EMERGENCY (if Shizuku is running & authorized)
 *   Tier 3: Shizuku 5x power-button Emergency SOS (ONLY for real emergency numbers when confirmed enabled)
 *   Tier 4: Preloaded stock system Phone / Emergency dialer pre-filled with the number (never loops to self)
 */
public final class EmergencyCallHandler {
    private static final String TAG = "MorpheEmergencyCall";
    private static final String ORIGINAL_VOICE_PACKAGE = "com.google.android.apps.googlevoice";
    private static final long REENTRANCY_WINDOW_MS = 4_000L;
    private static final long SHIZUKU_CMD_TIMEOUT_MS = 3_500L;

    private static final String[] PREFERRED_SYSTEM_DIALERS = {
            "com.samsung.android.dialer",
            "com.google.android.dialer",
            "com.android.dialer",
            "com.android.phone",
            "com.oneplus.dialer",
            "com.miui.contacts",
            "com.android.contacts",
    };

    private static volatile Context appContext;

    private static final Object LOOP_LOCK = new Object();
    private static String lastAttemptNumber;
    private static long lastAttemptElapsedMs;
    private static int lastAttemptTier;

    private static final long EMERGENCY_CACHE_TTL_MS = 5_000L;
    private static final Map<String, CacheEntry> EMERGENCY_CACHE = new HashMap<>();
    private static volatile Boolean hasTelephonyFeature;
    private static volatile boolean telephonyUnavailable;

    private static final class CacheEntry {
        final boolean isEmergency;
        final long expiresAtMs;

        CacheEntry(boolean isEmergency, long expiresAtMs) {
            this.isEmergency = isEmergency;
            this.expiresAtMs = expiresAtMs;
        }
    }

    private EmergencyCallHandler() {
    }

    public static void init(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        appContext = app != null ? app : context;
    }

    // region Bytecode hook entry points (called from patched Google Voice methods).

    /**
     * Hooked into Google Voice's emergency-number check (next to "+1933") so Android's
     * TelephonyManager.isEmergencyNumber() (including adb emergency-number-test-mode) and
     * the optional Morphe testEmergencyNumber setting both route through Voice's emergency path.
     */
    public static boolean isEmergencyOrTest(String number) {
        return isEmergencyOrTest(appContext, number);
    }

    /**
     * Hooked into Google Voice's emergency carrier call handoff (replacing ACTION_DIAL dispatch)
     * so 911 dialed inside Google Voice triggers the escalation chain directly.
     */
    public static void onVoiceEmergencyDial(Context context, Intent intent) {
        try {
            if (context != null) init(context);
            Context ctx = context != null ? context : appContext;
            String number = extractTelNumber(intent);
            if (ctx != null && number != null && !number.isEmpty()) {
                if (!PatchSettings.isEmergencyEnabled(ctx)) {
                    Log.w(TAG, "Emergency override disabled in Patch settings; opening stock dialer safely");
                    PatchSettings.recordEmergencyStatus(ctx, "Override disabled — opened stock dialer");
                    tryTier4StockDialer(ctx, number);
                    return;
                }
                Log.w(TAG, "Intercepted Google Voice emergency dial handoff");
                placeEmergencyCall(ctx, number, "VoiceEmergencyHook");
                return;
            }
            if (ctx != null && intent != null) {
                Intent copy = new Intent(intent);
                copy.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                ctx.startActivity(copy);
            }
        } catch (Throwable t) {
            Log.e(TAG, "onVoiceEmergencyDial failed", t);
        }
    }

    // endregion

    // region Number classification.

    public static boolean isEmergencyOrTest(Context context, String rawNumber) {
        Context ctx = context != null ? context : appContext;
        if (!PatchSettings.isEmergencyEnabled(ctx)) return false;
        String cleaned = cleanDialString(rawNumber);
        if (cleaned.isEmpty()) return false;
        return isRealEmergencyNumber(ctx, cleaned) || isCustomTestNumber(ctx, cleaned);
    }

    public static boolean isRealEmergencyNumber(Context context, String rawNumber) {
        String cleaned = cleanDialString(rawNumber);
        if (cleaned.isEmpty()) return false;
        long now = SystemClock.elapsedRealtime();
        synchronized (EMERGENCY_CACHE) {
            CacheEntry cached = EMERGENCY_CACHE.get(cleaned);
            if (cached != null && now < cached.expiresAtMs) {
                return cached.isEmergency;
            }
        }
        boolean result = computeRealEmergencyNumber(context, cleaned);
        synchronized (EMERGENCY_CACHE) {
            if (EMERGENCY_CACHE.size() >= 64) {
                EMERGENCY_CACHE.clear();
            }
            EMERGENCY_CACHE.put(cleaned, new CacheEntry(result, now + EMERGENCY_CACHE_TTL_MS));
        }
        return result;
    }

    private static boolean computeRealEmergencyNumber(Context context, String cleaned) {
        Context ctx = context != null ? context : appContext;

        if (ctx != null && Build.VERSION.SDK_INT >= 29 && !telephonyUnavailable) {
            Boolean telephony = hasTelephonyFeature;
            if (telephony == null) {
                try {
                    PackageManager pm = ctx.getPackageManager();
                    telephony = pm != null && pm.hasSystemFeature(PackageManager.FEATURE_TELEPHONY);
                } catch (Throwable ignored) {
                    telephony = Boolean.TRUE;
                }
                hasTelephonyFeature = telephony;
            }
            if (Boolean.TRUE.equals(telephony)) {
                try {
                    TelephonyManager tm = (TelephonyManager) ctx.getSystemService(Context.TELEPHONY_SERVICE);
                    if (tm != null && tm.isEmergencyNumber(cleaned)) {
                        return true;
                    }
                } catch (Throwable t) {
                    telephonyUnavailable = true;
                    Log.w(TAG, "TelephonyManager.isEmergencyNumber unavailable (suppressing further warnings): "
                            + t.getMessage());
                }
            }
        }

        try {
            @SuppressWarnings("deprecation")
            boolean legacy = ctx != null
                    ? PhoneNumberUtils.isLocalEmergencyNumber(ctx, cleaned)
                    : PhoneNumberUtils.isEmergencyNumber(cleaned);
            if (legacy) return true;
        } catch (Throwable t) {
            Log.w(TAG, "PhoneNumberUtils emergency check failed: " + t.getMessage());
        }

        String digits = digitsOnly(cleaned);
        return "911".equals(digits) || "112".equals(digits);
    }

    public static boolean isCustomTestNumber(Context context, String rawNumber) {
        String test = getConfiguredTestNumber(context);
        if (test.isEmpty()) return false;
        String candidateDigits = digitsOnly(cleanDialString(rawNumber));
        String testDigits = digitsOnly(test);
        if (candidateDigits.isEmpty() || testDigits.isEmpty()) return false;
        if (candidateDigits.equals(testDigits)) return true;

        // Google Voice often normalizes 10-digit US/CA numbers with a leading "1" (e.g. "+18005550199").
        if (candidateDigits.length() == 11 && candidateDigits.startsWith("1")
                && testDigits.length() == 10 && candidateDigits.substring(1).equals(testDigits)) {
            return true;
        }
        if (testDigits.length() == 11 && testDigits.startsWith("1")
                && candidateDigits.length() == 10 && testDigits.substring(1).equals(candidateDigits)) {
            return true;
        }
        return false;
    }

    private static String getConfiguredTestNumber(Context context) {
        Context ctx = context != null ? context : appContext;
        if (ctx == null) return "";
        return PatchSettings.getEffectiveTestNumber(ctx);
    }

    static String extractTelNumber(Intent intent) {
        if (intent == null) return null;
        Uri data = intent.getData();
        if (data == null || !"tel".equalsIgnoreCase(data.getScheme())) return null;
        String part = data.getSchemeSpecificPart();
        return part == null ? null : part.trim();
    }

    private static String cleanDialString(String raw) {
        if (raw == null) return "";
        String s = raw.trim();
        if (s.toLowerCase(Locale.US).startsWith("tel:")) {
            s = s.substring(4).trim();
        }
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if ((c >= '0' && c <= '9') || c == '*' || c == '#' || (c == '+' && sb.length() == 0)) {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static String digitsOnly(String cleaned) {
        StringBuilder sb = new StringBuilder(cleaned.length());
        for (int i = 0; i < cleaned.length(); i++) {
            char c = cleaned.charAt(i);
            if (c >= '0' && c <= '9') sb.append(c);
        }
        return sb.toString();
    }

    // endregion

    // region 4-tier escalation chain.

    public static void placeEmergencyCall(Context context, String rawNumber, String source) {
        if (context == null) return;
        init(context);
        final Context app = appContext != null ? appContext : context;
        final String number = cleanDialString(rawNumber);
        if (number.isEmpty()) {
            Log.w(TAG, "placeEmergencyCall called with empty number from " + source);
            return;
        }

        final boolean isRealEmergency = isRealEmergencyNumber(app, number);
        final String modeTag = isRealEmergency ? "" : " (test)";
        final int startTier = resolveStartingTier(number);
        if (startTier > 4) {
            Log.e(TAG, "Re-entrancy guard halted after Tier 4 from " + source);
            return;
        }

        Log.w(TAG, "Emergency call override triggered: source=" + source
                + " realEmergency=" + isRealEmergency + " startTier=" + startTier);

        if (startTier <= 1) {
            recordAttempt(number, 1);
            if (!PatchSettings.isEmergencyTier1Enabled(app)) {
                Log.w(TAG, "Tier 1 skipped: disabled in Patch settings");
            } else if (tryTier1PlaceCall(app, number)) {
                Log.w(TAG, "Tier 1 (TelecomManager.placeCall) accepted call");
                PatchSettings.recordEmergencyStatus(app, "Tier 1 (TelecomManager.placeCall) accepted" + modeTag);
                return;
            }
        }

        // Run Tier 2 / Tier 3 (Shizuku IPC) and Tier 4 (stock dialer) off the UI thread so
        // Shizuku commands can never trigger an ANR.
        final int asyncStartTier = Math.max(startTier, 2);
        Thread worker = new Thread(() -> runFallbacks(app, number, isRealEmergency, asyncStartTier),
                "MorpheEmergencyExec");
        worker.setPriority(Thread.MAX_PRIORITY);
        worker.start();
    }

    private static int resolveStartingTier(String normalizedNumber) {
        synchronized (LOOP_LOCK) {
            long now = SystemClock.elapsedRealtime();
            if (normalizedNumber.equals(lastAttemptNumber)
                    && (now - lastAttemptElapsedMs) < REENTRANCY_WINDOW_MS) {
                int next = lastAttemptTier + 1;
                Log.w(TAG, "Re-entrant dial detected within " + (now - lastAttemptElapsedMs)
                        + "ms (previous Tier " + lastAttemptTier + "); escalating to Tier " + next);
                return next;
            }
            return 1;
        }
    }

    private static void recordAttempt(String normalizedNumber, int tier) {
        synchronized (LOOP_LOCK) {
            lastAttemptNumber = normalizedNumber;
            lastAttemptElapsedMs = SystemClock.elapsedRealtime();
            lastAttemptTier = tier;
        }
    }

    /** Tier 1: Native Android TelecomManager.placeCall() using ROLE_DIALER + CALL_PHONE. */
    private static boolean tryTier1PlaceCall(Context context, String number) {
        try {
            if (Build.VERSION.SDK_INT >= 23
                    && context.checkSelfPermission(Manifest.permission.CALL_PHONE)
                    != PackageManager.PERMISSION_GRANTED) {
                Log.w(TAG, "Tier 1 skipped: CALL_PHONE not granted");
                return false;
            }
            TelecomManager tm = (TelecomManager) context.getSystemService(Context.TELECOM_SERVICE);
            if (tm == null) {
                Log.w(TAG, "Tier 1 skipped: TelecomManager unavailable");
                return false;
            }
            if (Build.VERSION.SDK_INT >= 23) {
                String defaultDialer = tm.getDefaultDialerPackage();
                if (!context.getPackageName().equals(defaultDialer)) {
                    Log.w(TAG, "Tier 1 skipped: app is not default dialer (current=" + defaultDialer + ")");
                    return false;
                }
            }
            Uri uri = Uri.fromParts("tel", number, null);
            tm.placeCall(uri, new Bundle());
            return true;
        } catch (Throwable t) {
            Log.e(TAG, "Tier 1 (TelecomManager.placeCall) failed", t);
            return false;
        }
    }

    private static void runFallbacks(Context context, String number, boolean isRealEmergency, int startTier) {
        final String modeTag = isRealEmergency ? "" : " (test)";

        // Tier 2: Shizuku CALL_PRIVILEGED / CALL_EMERGENCY.
        if (startTier <= 2) {
            recordAttempt(number, 2);
            if (!PatchSettings.isEmergencyTier2Enabled(context)) {
                Log.w(TAG, "Tier 2 skipped: disabled in Patch settings");
            } else if (tryTier2ShizukuPrivilegedCall(context, number, isRealEmergency)) {
                Log.w(TAG, "Tier 2 (Shizuku CALL_PRIVILEGED) succeeded");
                PatchSettings.recordEmergencyStatus(context, "Tier 2 (Shizuku CALL_PRIVILEGED) succeeded" + modeTag);
                return;
            }
        }

        // Tier 3: Shizuku 5x power-button Emergency SOS (strictly guarded!).
        if (startTier <= 3) {
            recordAttempt(number, 3);
            if (!PatchSettings.isEmergencyTier3Enabled(context)) {
                Log.w(TAG, "Tier 3 skipped: disabled in Patch settings");
            } else if (tryTier3ShizukuPowerSos(context, isRealEmergency)) {
                Log.w(TAG, "Tier 3 (Shizuku 5x power SOS) triggered");
                PatchSettings.recordEmergencyStatus(context, "Tier 3 (Shizuku 5x power SOS) triggered");
                return;
            }
        }

        // Tier 4: Preloaded stock system Phone / Emergency dialer (always available without Shizuku).
        recordAttempt(number, 4);
        if (tryTier4StockDialer(context, number)) {
            PatchSettings.recordEmergencyStatus(context, "Tier 4 (Stock system dialer) launched" + modeTag);
        } else {
            Log.e(TAG, "All 4 emergency call tiers failed");
            PatchSettings.recordEmergencyStatus(context, "All enabled emergency tiers failed" + modeTag);
        }
    }

    /** Tier 2: Direct call via Shizuku's com.android.shell CALL_PRIVILEGED permission. */
    private static boolean tryTier2ShizukuPrivilegedCall(Context context, String number, boolean isRealEmergency) {
        if (!ShizukuBridge.isRunning(context) || !ShizukuBridge.isAuthorized(context)) {
            Log.w(TAG, "Tier 2 skipped: Shizuku not running or not authorized");
            return false;
        }
        String telUri = Uri.fromParts("tel", number, null).toString();
        if (runAmStartCall(context, "android.intent.action.CALL_PRIVILEGED", telUri)) {
            return true;
        }
        if (isRealEmergency && runAmStartCall(context, "android.intent.action.CALL_EMERGENCY", telUri)) {
            return true;
        }
        return false;
    }

    private static boolean runAmStartCall(Context context, String action, String telUri) {
        ShizukuBridge.ExecResult res = ShizukuBridge.exec(
                context,
                new String[]{"am", "start", "-a", action, "-d", telUri},
                SHIZUKU_CMD_TIMEOUT_MS);
        Log.w(TAG, "Shizuku am start " + action + " exit=" + res.exitCode + " out=" + res.output);
        if (res.exitCode != 0) return false;
        String lower = res.output == null ? "" : res.output.toLowerCase(Locale.US);
        return !lower.contains("error:") && !lower.contains("exception") && !lower.contains("securityexception");
    }

    /**
     * Tier 3: Shizuku 5x KEYCODE_POWER Emergency SOS trigger.
     * Guardrails:
     *   1. NEVER runs for custom test numbers (only real emergency numbers).
     *   2. ONLY runs when Shizuku is running & authorized.
     *   3. ONLY runs when Android/Samsung's emergency_gesture_enabled setting is confirmed == 1.
     */
    private static boolean tryTier3ShizukuPowerSos(Context context, boolean isRealEmergency) {
        if (!isRealEmergency) {
            Log.w(TAG, "Tier 3 skipped: custom test number must never trigger 5x-power Emergency SOS");
            return false;
        }
        if (!ShizukuBridge.isRunning(context) || !ShizukuBridge.isAuthorized(context)) {
            Log.w(TAG, "Tier 3 skipped: Shizuku not running or not authorized");
            return false;
        }
        if (!isEmergencySosGestureEnabled(context)) {
            Log.w(TAG, "Tier 3 skipped: emergency_gesture_enabled is not confirmed enabled (1)");
            return false;
        }
        ShizukuBridge.ExecResult res = ShizukuBridge.exec(
                context,
                new String[]{
                        "sh", "-c",
                        "input keyevent 26; sleep 0.1; input keyevent 26; sleep 0.1; "
                                + "input keyevent 26; sleep 0.1; input keyevent 26; sleep 0.1; input keyevent 26"
                },
                SHIZUKU_CMD_TIMEOUT_MS);
        Log.w(TAG, "Shizuku 5x power SOS exit=" + res.exitCode + " out=" + res.output);
        return res.exitCode == 0;
    }

    private static boolean isEmergencySosGestureEnabled(Context context) {
        try {
            int val = Settings.Secure.getInt(context.getContentResolver(), "emergency_gesture_enabled", -1);
            if (val == 1) return true;
            if (val == 0) return false;
        } catch (Throwable t) {
            Log.w(TAG, "Direct Settings.Secure read failed: " + t.getMessage());
        }
        ShizukuBridge.ExecResult res = ShizukuBridge.exec(
                context,
                new String[]{"settings", "get", "secure", "emergency_gesture_enabled"},
                1_500L);
        return res.exitCode == 0 && "1".equals(res.output);
    }

    /** Tier 4: Launch preloaded stock Phone or Emergency dialer pre-filled with the number. */
    private static boolean tryTier4StockDialer(Context context, String number) {
        Uri uri = Uri.fromParts("tel", number, null);
        PackageManager pm = context.getPackageManager();
        String selfPkg = context.getPackageName();

        // 1. Find a non-self ACTION_DIAL handler (preferring preloaded system dialers).
        if (launchBestDialer(context, pm, new Intent(Intent.ACTION_DIAL, uri), selfPkg)) {
            return true;
        }

        // 2. Try ACTION_DIAL_EMERGENCY if stock dialer was hidden/disabled.
        if (launchBestDialer(context, pm, new Intent("android.intent.action.DIAL_EMERGENCY", uri), selfPkg)) {
            return true;
        }

        // 3. Final fallback: AOSP EmergencyDialer component.
        try {
            Intent fallback = new Intent("com.android.phone.EmergencyDialer.DIAL");
            fallback.setComponent(new ComponentName("com.android.phone", "com.android.phone.EmergencyDialer"));
            fallback.setData(uri);
            fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            context.startActivity(fallback);
            Log.w(TAG, "Tier 4 launched com.android.phone.EmergencyDialer");
            return true;
        } catch (Throwable t) {
            Log.e(TAG, "Tier 4 fallback EmergencyDialer failed", t);
            return false;
        }
    }

    private static boolean launchBestDialer(Context context, PackageManager pm, Intent probe, String selfPkg) {
        try {
            int flags = Build.VERSION.SDK_INT >= 23 ? PackageManager.MATCH_ALL : 0;
            List<ResolveInfo> resolved = pm.queryIntentActivities(probe, flags);
            if (resolved == null || resolved.isEmpty()) return false;

            ActivityInfo best = null;
            int bestScore = Integer.MIN_VALUE;
            for (ResolveInfo ri : resolved) {
                if (ri == null || ri.activityInfo == null || !ri.activityInfo.exported) continue;
                String pkg = ri.activityInfo.packageName;
                if (selfPkg.equals(pkg) || ORIGINAL_VOICE_PACKAGE.equals(pkg)) continue;

                int score = scoreDialer(ri.activityInfo);
                if (score > bestScore) {
                    bestScore = score;
                    best = ri.activityInfo;
                }
            }
            if (best == null) return false;

            Intent launch = new Intent(probe);
            launch.setClassName(best.packageName, best.name);
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            context.startActivity(launch);
            Log.w(TAG, "Tier 4 launched stock dialer " + best.packageName + "/" + best.name);
            return true;
        } catch (Throwable t) {
            Log.e(TAG, "Tier 4 launchBestDialer failed for " + probe.getAction(), t);
            return false;
        }
    }

    private static int scoreDialer(ActivityInfo ai) {
        int score = 0;
        if (ai.applicationInfo != null
                && (ai.applicationInfo.flags & ApplicationInfo.FLAG_SYSTEM) != 0) {
            score += 100;
        }
        for (int i = 0; i < PREFERRED_SYSTEM_DIALERS.length; i++) {
            if (PREFERRED_SYSTEM_DIALERS[i].equals(ai.packageName)) {
                score += 50 - i;
                break;
            }
        }
        return score;
    }

    // endregion
}
