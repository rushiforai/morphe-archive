package dev.jason.gboardpatches.extension.bluetoothmicrophone;

import android.content.*;
import android.util.Log;
import java.util.concurrent.atomic.AtomicInteger;
import dev.jason.gboardpatches.extension.core.GboardReflect;
import dev.jason.gboardpatches.extension.flagsettings.GboardFlagRuntimeContext;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

public final class GboardBluetoothMicrophoneRuntime {
    private static final String TAG = "GboardPatches", LOG_PREFIX = "[gboard-bluetooth-microphone] ";
    private static final AtomicInteger OVERRIDE_LOG_COUNT = new AtomicInteger(), FAILURE_LOG_COUNT = new AtomicInteger();
    private GboardBluetoothMicrophoneRuntime() {}

    public static Object applyOverriddenFlagValue(Object recv, Object stock) {
        try {
            String f = readFlagName(recv);
            if (!isCandidate(f, stock)) return stock;
            Context ctx = GboardFlagRuntimeContext.resolveContext();
            return ctx == null ? stock : apply(f, stock, GboardPatchesSettings.preferences(ctx));
        } catch (Throwable t) { logLimited(FAILURE_LOG_COUNT, "failed to apply flag override", t); return stock; }
    }

    static Object applyOverriddenFlagValue(Object recv, Object stock, SharedPreferences p) {
        try { return apply(readFlagName(recv), stock, p); }
        catch (Throwable t) { logLimited(FAILURE_LOG_COUNT, "failed to evaluate flag override", t); return stock; }
    }

    private static Object apply(String f, Object stock, SharedPreferences p) {
        if (!isCandidate(f, stock)) return stock;
        Object out = GboardBluetoothMicrophonePolicy.maybeForce(f, stock, GboardBluetoothMicrophoneSettings.readEnabled(p));
        if (out != stock) logLimited(OVERRIDE_LOG_COUNT, "forced " + f + "=true", null);
        return out;
    }

    private static boolean isCandidate(String f, Object stock) {
        return GboardBluetoothMicrophonePolicy.BLUETOOTH_MICROPHONE_FLAG.equals(f) && Boolean.FALSE.equals(stock);
    }
    static String readFlagName(Object r) throws Throwable { return GboardReflect.getField(r, "a") instanceof String s ? s : null; }
    private static void logLimited(AtomicInteger c, String msg, Throwable t) {
        if (c.incrementAndGet() <= 20) try { if (t == null) Log.w(TAG, LOG_PREFIX + msg); else Log.w(TAG, LOG_PREFIX + msg, t); } catch (Throwable ignored) {}
    }
}
