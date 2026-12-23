package app.yydarlinker.aicaptions.appearance;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.fonts.Font;
import android.graphics.fonts.FontFamily;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.io.File;
import java.io.DataInputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/** Resolves imported fonts off the UI thread. Requests and published results are main-thread owned. */
public final class CaptionFontLoader {
    private static final long MAX_BYTES = 48L * 1024 * 1024;
    private static final String[] FAMILIES = {"sans-serif", "serif", "monospace", "sans-serif-condensed"};
    private static final FontResult[] BUILT_INS = Arrays.stream(FAMILIES)
            .map(name -> new FontResult(name, Typeface.create(name, Typeface.NORMAL)))
            .toArray(FontResult[]::new);
    private static final Executor WORKER = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "CaptionFonts");
        thread.setDaemon(true);
        return thread;
    });

    public record FontResult(String identity, Typeface typeface) {}
    private record FileKey(int id, String filename, long modified, long bytes) {}
    private record Entry(FileKey key, FontResult result) {}

    private final Map<Integer, Entry> cache = new HashMap<>();
    private final Handler main = new Handler(Looper.getMainLooper());
    private final File directory;
    private final Executor worker;
    private long lastDiagnostic = -60_000;
    private int requested = -1;
    private boolean busy;
    private long nextCheck;
    private FontResult current = builtIn(0);

    public CaptionFontLoader(Context context) {
        this(context, WORKER);
    }

    CaptionFontLoader(Context context, Executor worker) {
        directory = new File(context.getFilesDir(), "caption_fonts");
        this.worker = worker;
    }

    public static FontResult builtIn(int id) {
        return BUILT_INS[id];
    }

    /** Call while a caption is active. The check interval also bounds file replacement latency. */
    public FontResult resolve(int id, long now, Runnable changed) {
        if (id >= 0 && id < BUILT_INS.length) {
            requested = id;
            return current = builtIn(id);
        }
        if (id < 1024 || id > 999999999) return builtIn(0);
        if (id != requested) {
            requested = id;
            current = builtIn(0);
            nextCheck = 0;
        }
        if (!busy && now >= nextCheck) {
            busy = true;
            nextCheck = now + 1000;
            worker.execute(() -> {
                FontResult result = load(id, now);
                main.post(() -> {
                    busy = false;
                    if (requested != id || current.identity.equals(result.identity)) return;
                    current = result;
                    changed.run();
                });
            });
        }
        return current;
    }

    private FontResult load(int id, long now) {
        FileKey key = null;
        FontResult result = builtIn(0);
        try {
            File[] candidates = directory.listFiles((dir, name) -> {
                String lower = name.toLowerCase(Locale.ROOT);
                return name.startsWith(id + "_") && (lower.endsWith(".ttf") || lower.endsWith(".otf"));
            });
            if (candidates == null || candidates.length == 0) throw new IOException("Missing font");
            Arrays.sort(candidates, Comparator.comparing(File::getName));
            File file = candidates[0];
            long bytes = file.length();
            if (!file.isFile() || bytes < 12 || bytes > MAX_BYTES
                    || !file.getCanonicalFile().getParentFile().equals(directory.getCanonicalFile()))
                throw new IOException("Invalid font file");
            key = new FileKey(id, file.getName(), file.lastModified(), bytes);
            Entry previous = cache.get(id);
            if (previous != null && Objects.equals(previous.key, key)) return previous.result;
            try (DataInputStream header = new DataInputStream(new FileInputStream(file))) {
                int tag = header.readInt();
                if (tag != 0x00010000 && tag != 0x4F54544F && tag != 0x74727565)
                    throw new IOException("Invalid SFNT header");
            }
            Typeface face = Build.VERSION.SDK_INT >= 29 ? Api29.load(file) : Typeface.createFromFile(file);
            result = new FontResult(key.toString(), face);
        } catch (IOException | RuntimeException unavailable) {
            if (now - lastDiagnostic >= 60_000) {
                lastDiagnostic = now;
                Log.w("AiCaptionFonts", "Imported caption font unavailable: " + id);
            }
        }
        if (cache.size() >= 8) cache.clear();
        cache.put(id, new Entry(key, result));
        return result;
    }

    private static final class Api29 {
        static Typeface load(File file) throws IOException {
            Font font = new Font.Builder(file).build();
            return new Typeface.CustomFallbackBuilder(new FontFamily.Builder(font).build())
                    .setStyle(font.getStyle()).setSystemFallback("sans-serif").build();
        }
    }
}
