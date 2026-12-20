package dev.jason.gboardpatches.extension.rambler;

import android.content.Context;
import android.os.SystemClock;
import android.util.Log;
import java.lang.reflect.*;
import java.util.function.LongSupplier;
import dev.jason.gboardpatches.extension.core.GboardReflect;

/** Shortens Gboard's voice timeout for Rambler sessions and restarts it while speech continues. */
public final class GboardRamblerAutoStopRuntime {
    public static final int SPEECH_LEVEL = 50;
    static final long RESTART_INTERVAL_MS = 250L;
    private static final String TAG = "GboardRamblerAutoStop";
    private static final Object LOCK = new Object();
    private static final LongSupplier SYSTEM_CLOCK = GboardRamblerAutoStopRuntime::systemNow;
    private static volatile LongSupplier clock = SYSTEM_CLOCK;
    private static Object savedLength, appliedLength;
    private static int armedSeconds, levelCount, speechCount, restartCount, maxLevel;
    private static long sessionLimitMs, sessionStartMs, lastSpeechMs, lastRestartMs;

    private GboardRamblerAutoStopRuntime() {}

    public static Object onSessionStart(Context ctx, boolean ramblerSession, Object curLen) {
        int sec = GboardRamblerAutoStopSettings.OFF;
        if (ramblerSession) try { sec = GboardRamblerAutoStopSettings.readRuntimeSeconds(ctx); } catch (Throwable ignored) {}
        try { return onSessionStart(ramblerSession, sec, curLen); }
        catch (Throwable f) { log("session start skipped", f); return null; }
    }

    static Object onSessionStart(boolean rambler, int sec, Object curLen) {
        String prev = null; Object res = null; int armed;
        synchronized (LOCK) {
            int pArmed = armedSeconds, pLvl = levelCount, pSp = speechCount, pRst = restartCount, pMax = maxLevel;
            long pStart = sessionStartMs, pLastSp = lastSpeechMs;
            clearCounters();
            long now = sessionStartMs = lastSpeechMs = clock.getAsLong();
            if (pArmed > 0) prev = "previous Rambler session: auto stop " + pArmed + " s, ran " + secStr(now - pStart)
                    + " s, last speech " + secStr(pLastSp - pStart) + " s (levels=" + pLvl + ", speech=" + pSp
                    + ", restarts=" + pRst + ", max=" + pMax + ")";
            if (appliedLength != null && !appliedLength.equals(curLen)) savedLength = appliedLength = null;
            long lim = lengthMillis(savedLength != null ? savedLength : curLen);
            Object sh = rambler && sec > 0 && (lim <= 0L || sec * 1000L < lim) ? lengthOfSeconds(curLen, sec) : null;
            if (sh != null) {
                if (savedLength == null) savedLength = curLen;
                appliedLength = res = sh; armedSeconds = sec; sessionLimitMs = lim;
            } else if (savedLength != null) { res = savedLength; savedLength = appliedLength = null; }
            armed = armedSeconds;
        }
        if (prev != null) log(prev, null);
        if (rambler) log("Rambler session started; auto stop " + (armed > 0 ? armed + " s" : "off"), null);
        else if (res != null) log("non-Rambler session started; restored Gboard's timeout", null);
        return res;
    }

    public static boolean onSpeechLevel(boolean rambler, int level) {
        if (!rambler) return false;
        try {
            synchronized (LOCK) {
                if (armedSeconds <= 0) return false;
                long now = clock.getAsLong(); levelCount++; maxLevel = Math.max(maxLevel, level);
                if (level < SPEECH_LEVEL) return false;
                speechCount++; lastSpeechMs = now;
                if ((lastRestartMs != 0L && now - lastRestartMs < RESTART_INTERVAL_MS)
                        || (sessionLimitMs > 0L && now - sessionStartMs + armedSeconds * 1000L >= sessionLimitMs)) return false;
                lastRestartMs = now; restartCount++; return true;
            }
        } catch (Throwable ignored) { return false; }
    }

    public static int armedSeconds() { synchronized (LOCK) { return armedSeconds; } }

    static Object lengthOfSeconds(Object tmpl, int sec) {
        if (tmpl == null) return null;
        try {
            Method m = GboardReflect.findMethod(tmpl.getClass(), "ofSeconds", long.class);
            return m == null || !Modifier.isStatic(m.getModifiers()) || !m.getReturnType().isInstance(tmpl) ? null : m.invoke(null, (long) sec);
        } catch (Throwable ignored) { return null; }
    }

    static long lengthMillis(Object len) {
        return GboardReflect.invoke(len, "toMillis") instanceof Long v && v > 0L ? v : 0L;
    }

    private static void clearCounters() { armedSeconds = levelCount = speechCount = restartCount = maxLevel = 0; sessionLimitMs = lastRestartMs = 0L; }
    private static String secStr(long ms) { return String.valueOf(Math.round(ms / 100.0) / 10.0); }
    private static long systemNow() { try { return SystemClock.elapsedRealtime(); } catch (Throwable ignored) { return System.nanoTime() / 1_000_000L; } }
    private static void log(String msg, Throwable t) { try { if (t == null) Log.i(TAG, msg); else Log.w(TAG, msg, t); } catch (Throwable ignored) {} }
    static void setClockForTests(LongSupplier r) { clock = r != null ? r : SYSTEM_CLOCK; }
    static void resetForTests() {
        clock = SYSTEM_CLOCK;
        synchronized (LOCK) { savedLength = appliedLength = null; clearCounters(); sessionStartMs = lastSpeechMs = clock.getAsLong(); }
    }
}
