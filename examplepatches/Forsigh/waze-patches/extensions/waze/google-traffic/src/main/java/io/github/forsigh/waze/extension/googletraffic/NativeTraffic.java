/*
 * Ported from ShindouAris/morphe-patches (GPLv3), dev v1.18.0-dev.4 (4f2513c), and the
 * Waze Mod upstream traffic sync commit 3fb2764. Modified for Forsigh Patches' 5.30 port.
 */
package io.github.forsigh.waze.extension.googletraffic;

import android.util.Log;
import android.os.SystemClock;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/** Publishes one immutable traffic snapshot shared by phone and car map renderers. */
final class NativeTraffic {
    static final boolean AVAILABLE = load();
    private static final ScheduledExecutorService WORKER = Executors.newSingleThreadScheduledExecutor();
    private static ScheduledFuture<?> pending;
    private static volatile long lastPublish;
    private static byte[] previous = new byte[0];

    private static boolean load() {
        try {
            System.loadLibrary("gwtraffic");
            return supported();
        } catch (UnsatisfiedLinkError unavailable) {
            return false;
        }
    }

    private static native boolean supported();
    private static native int publish(byte[] records);

    // Called only on the main thread. Coalesce changes from overlapping car and phone surfaces.
    static void update(List<byte[]> layers) {
        if (pending != null) pending.cancel(false);
        long delay = layers.isEmpty() ? 0 : Math.max(40, Math.min(350,
                lastPublish + 900 - SystemClock.elapsedRealtime()));
        pending = WORKER.schedule(() -> {
            int bytes = 0;
            for (byte[] layer : layers) {
                if (bytes + layer.length > 4 * 38912) break;
                bytes += layer.length;
            }
            byte[] records = new byte[bytes];
            int offset = 0;
            for (byte[] layer : layers) {
                if (offset + layer.length > bytes) break;
                System.arraycopy(layer, 0, records, offset, layer.length);
                offset += layer.length;
            }
            if (Arrays.equals(previous, records)) return;
            int groups = publish(records);
            previous = groups >= 0 ? records : new byte[0];
            lastPublish = records.length > 0 ? SystemClock.elapsedRealtime() : 0;
            Log.i("WazeModTraffic", "Native traffic groups=" + groups + " bytes=" + bytes);
        }, delay, TimeUnit.MILLISECONDS);
    }
}

