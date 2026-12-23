package app.morphe.extension.headunit;

import android.app.ActivityManager;

/**
 * YouTube Music "Low memory mode": its calls of ActivityManager.isLowRamDevice / getMemoryClass / getLargeMemoryClass
 * come here instead (see LowMemoryPatch.kt). It reports a low-memory device and a smaller memory class, so the image
 * loader (Glide: album art, thumbnails) and the other caches sized from these values stay smaller. The head unit
 * (3 GB) runs Maps, music and the voice engine together; every MB YouTube Music doesn't keep is one less app pushed out.
 */
@SuppressWarnings("unused")
public final class LowMemory {
    private static final int MEMORY_CLASS_CAP = 128;        // MB
    private static final int LARGE_MEMORY_CLASS_CAP = 192;  // MB

    private LowMemory() {}

    public static boolean isLowRamDevice(ActivityManager am) {
        return true;
    }

    public static int getMemoryClass(ActivityManager am) {
        return Math.min(am.getMemoryClass(), MEMORY_CLASS_CAP);
    }

    public static int getLargeMemoryClass(ActivityManager am) {
        return Math.min(am.getLargeMemoryClass(), LARGE_MEMORY_CLASS_CAP);
    }
}
