package app.template.extension.phaseai;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.function.LongSupplier;

/** Pause and crash-loop recovery, decided before runtime hooks read their settings. */
public final class PhaseAiPause {
    private static final String MARKER = "phase-ai-safe-mode";
    private static final String START_RECORD = "phase-ai-start";
    private static final String STREAK_RECORD = "phase-ai-start-crashes";
    private static final long START_WINDOW_MS = 60_000L;
    private static final int CRASHES_TO_PAUSE = 3;

    static volatile LongSupplier clock = System::currentTimeMillis;

    private PhaseAiPause() {
    }

    public static boolean isPaused() {
        return PhaseAiSettings.isPaused();
    }

    /** Android entry point. Initialization failures never block the host Application. */
    public static void onProcessStart(Context context) {
        try {
            File external = context.getExternalFilesDir(null);
            onProcessStart(PhaseAiSettings.store(), context.getFilesDir(),
                    external == null ? null : new File(external, MARKER));
            new Handler(Looper.getMainLooper()).postDelayed(
                    () -> survivedStart(context.getFilesDir()), START_WINDOW_MS);
        } catch (Throwable failure) {
            PhaseAiDiagnostics.error(PhaseAiDiagnostics.Counter.PAUSE);
        }
    }

    /** Storage-neutral process-start path used by JVM tests. */
    static void onProcessStart(SettingStore store, File filesDir, File marker) {
        PhaseAiSettings.init(store);
        try {
            if (marker != null && marker.exists()) {
                PhaseAiSettings.setPaused(true);
                return;
            }
            long now = clock.getAsLong();
            File start = new File(filesDir, START_RECORD);
            File streak = new File(filesDir, STREAK_RECORD);
            String previous = read(start);
            int crashes = 0;
            if (previous != null) {
                long previousStart = Long.parseLong(previous.trim());
                if (now - previousStart <= START_WINDOW_MS) {
                    crashes = parseCount(read(streak)) + 1;
                }
            }
            if (crashes >= CRASHES_TO_PAUSE) {
                PhaseAiSettings.setPaused(true);
                crashes = 0;
            }
            write(streak, Integer.toString(crashes));
            write(start, Long.toString(now));
        } catch (Throwable failure) {
            PhaseAiDiagnostics.error(PhaseAiDiagnostics.Counter.PAUSE);
        }
    }

    /** Clears feature choices, crash records, and the external marker, or reports marker failure. */
    public static boolean resetRecovery(Context context) {
        File external = context.getExternalFilesDir(null);
        return resetRecovery(PhaseAiSettings.store(), context.getFilesDir(),
                external == null ? null : new File(external, MARKER));
    }

    static boolean resetRecovery(SettingStore store, File filesDir, File marker) {
        PhaseAiSettings.init(store);
        if (marker != null && marker.exists() && !marker.delete()) return false;
        survivedStart(filesDir);
        PhaseAiSettings.reset();
        return true;
    }

    /** Clears safe mode and its markers while preserving all feature choices. */
    public static void turnBackOn(Context context) {
        try {
            File external = context.getExternalFilesDir(null);
            if (external != null) //noinspection ResultOfMethodCallIgnored
                new File(external, MARKER).delete();
            survivedStart(context.getFilesDir());
            PhaseAiSettings.setPaused(false);
        } catch (Throwable failure) {
            PhaseAiDiagnostics.error(PhaseAiDiagnostics.Counter.PAUSE);
        }
    }

    private static void survivedStart(File filesDir) {
        //noinspection ResultOfMethodCallIgnored
        new File(filesDir, START_RECORD).delete();
        //noinspection ResultOfMethodCallIgnored
        new File(filesDir, STREAK_RECORD).delete();
    }

    private static int parseCount(String value) {
        if (value == null) return 0;
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    private static String read(File file) {
        if (!file.isFile()) return null;
        try (FileInputStream input = new FileInputStream(file);
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[64];
            int read;
            while ((read = input.read(buffer)) >= 0) output.write(buffer, 0, read);
            return output.toString("UTF-8");
        } catch (IOException ignored) {
            return null;
        }
    }

    private static void write(File file, String value) throws IOException {
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) //noinspection ResultOfMethodCallIgnored
            parent.mkdirs();
        try (FileOutputStream output = new FileOutputStream(file, false)) {
            output.write(value.getBytes(StandardCharsets.UTF_8));
        }
    }

    static void resetForTests() {
        clock = System::currentTimeMillis;
        File dir = new File("build/tmp/phase-ai-test");
        //noinspection ResultOfMethodCallIgnored
        new File(dir, START_RECORD).delete();
        //noinspection ResultOfMethodCallIgnored
        new File(dir, STREAK_RECORD).delete();
        //noinspection ResultOfMethodCallIgnored
        new File(dir, MARKER).delete();
        PhaseAiSettings.setPaused(false);
    }
}
