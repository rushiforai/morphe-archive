package dev.xzyyysh.an0nmods.mod;

import android.util.Log;

/**
 * Payback 3 native mod bridge.
 *
 * <p>The package and class name are an ABI contract with liban0nmods.so (v1.6): the library
 * exports Java_dev_xzyyysh_an0nmods_mod_NativeBridge_* symbols, so renaming/moving this class
 * breaks the JNI resolution. Methods mirror the exported / native signatures one-to-one.
 */
public final class NativeBridge {
    private static final String TAG = "PaybackModMenu";

    public static final NativeBridge INSTANCE = new NativeBridge();

    private static boolean attempted = false;
    private static boolean loaded = false;

    private NativeBridge() {
    }

    /** Loads liban0nmods.so once; never throws, so a missing/incompatible .so cannot crash the game. */
    public static synchronized boolean load() {
        if (attempted) {
            return loaded;
        }
        attempted = true;
        try {
            System.loadLibrary("an0nmods");
            loaded = true;
            Log.i(TAG, "liban0nmods.so loaded");
        } catch (Throwable t) {
            Log.e(TAG, "failed to load liban0nmods.so", t);
        }
        return loaded;
    }

    public final native void nativeInit();

    public final native boolean nativeSetModuleEnabled(int id, boolean enabled);

    public final native boolean nativeSetModuleValue(int id, int value);

    public final native boolean nativeTriggerModule(int id);

    public final native void nativeSetCoinTarget(long target);

    public final native boolean nativeSetNoclipHover(boolean hover);

    public final native boolean nativeSetNoclipVSpeed(float vspeed);

    public final native boolean nativeSetEspOptions(int botMask, int vehicleMask);

    public final native boolean nativeSetEspColors(int botColor, int vehicleColor);

    public final native boolean nativeSetGameTime(int hour, int minute);

    public final native float nativeGetFps();

    public final native int[] nativeGetHouseStates();

    public final native String[] nativeGetWaypointNames();

    public final native float[] nativeGetWaypointCoords();

    public final native boolean nativeLoadWaypoint(String name, float x, float y, float z);

    public final native void nativeClearWaypoints();
}
