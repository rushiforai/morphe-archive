package app.morphe.extension.maps.patches;

import android.content.Context;
import android.os.Handler;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * A log of the battery figures, to compare a drive with what Maps expected. It names no places or routes. The file is
 * byd-battery/log.csv in Maps' external files folder; an older part of it stays beside it. A line is written when it
 * changes, otherwise every ten minutes.
 */
final class BydBatteryLog {
    private static final String TAG = "MorpheBydBattery";
    private static final long REPEAT_MS = 600000, LIMIT_BYTES = 2000000;
    private static volatile Handler worker;
    // Worker thread only: the last note of each kind and when it was written.
    private static final Map<String, String> notes = new HashMap<>();
    private static final Map<String, Long> times = new HashMap<>();
    private static Context context;

    private BydBatteryLog() {
    }

    static void start(Context context, Handler worker) {
        BydBatteryLog.context = context;
        BydBatteryLog.worker = worker;
    }

    /** From any thread. */
    static void add(String kind, String note) {
        Handler handler = worker;
        if (handler == null) return;
        long wall = System.currentTimeMillis();
        handler.post(() -> write(wall, kind, note));
    }

    private static void write(long wall, String kind, String note) {
        Long before = times.get(kind);
        if (note.equals(notes.get(kind)) && before != null && Math.abs(wall - before) < REPEAT_MS) return;
        notes.put(kind, note);
        times.put(kind, wall);
        Log.i(TAG, kind + " " + note);
        try {
            File folder = context.getExternalFilesDir("byd-battery");
            if (folder == null) return;
            File file = new File(folder, "log.csv");
            if (file.length() > LIMIT_BYTES && !file.renameTo(new File(folder, "log-old.csv"))) return;
            String line = wall + "," + kind + ",\"" + note.replace('"', '\'').replace('\n', ' ').replace('\r', ' ') + "\"\n";
            try (FileOutputStream out = new FileOutputStream(file, true)) {
                out.write(line.getBytes(StandardCharsets.UTF_8));
            }
        } catch (IOException | RuntimeException error) {
            Log.w(TAG, "log not written: " + error);
        }
    }
}
