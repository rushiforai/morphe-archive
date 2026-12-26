package app.yydarlinker.aicaptions.diagnostics;

import app.yydarlinker.aicaptions.CaptionTranslationText;
import app.yydarlinker.aicaptions.CaptionCredentialRef;
import app.yydarlinker.aicaptions.settings.SecureApiKey;

import android.content.Context;

import org.json.JSONObject;

import java.util.ArrayDeque;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import java.util.regex.Pattern;

/** Recent, process-local diagnostics. Only redacted lines enter the export buffer. */
public final class CaptionDiagnostics {
    private static final int CAPACITY = 128;
    private static final int MAX_DETAIL = 768;
    private static final Object LOCK = new Object();
    // Separate both ingress and export so a burst cannot evict events before redaction.
    private static final ArrayDeque<Entry> lifecyclePending = new ArrayDeque<>();
    private static final ArrayDeque<String> lifecycle = new ArrayDeque<>();
    // These two rings accept fixed state fields only. Never pass text, IDs from media or URLs.
    private static final Trace display = new Trace(64);
    private static final Trace layout = new Trace(384);

    private static final class Trace {
        final int limit;
        final ArrayDeque<String> rows = new ArrayDeque<>();
        String last;
        int dropped, repeated;

        Trace(int limit) { this.limit = limit; }

        void add(long frame, String state) {
            if (state.equals(last)) {
                repeated++;
                return;
            }
            if (rows.size() == limit) {
                rows.removeFirst();
                dropped++;
            }
            rows.addLast(android.os.SystemClock.uptimeMillis() + " frame=" + frame + ";" + state);
            last = state;
        }

        void append(StringBuilder out, String section) {
            if (!rows.isEmpty()) out.append(section).append("\ndropped=").append(dropped)
                    .append(";repeated=").append(repeated).append('\n')
                    .append(String.join("\n", rows)).append('\n');
        }

        void clear() {
            last = null;
            dropped = repeated = 0;
            rows.clear();
        }
    }

    public static void display(long frame, String state) {
        synchronized (LOCK) { display.add(frame, redact(state, "", MAX_DETAIL)); }
    }

    // Avoid formatting or credential lookups on stationary pre-draw frames.
    private static long lastVisit;
    private static int lastBase, lastBand, lastShift, lastTarget, lastTop, lastHeight;
    private static String lastSource, lastControls;

    public static void layout(long frame, long visit, String controls, String source,
                              int base, int band, int shift, int target, int top, int height) {
        synchronized (LOCK) {
            if (layout.last != null && visit == lastVisit && controls.equals(lastControls)
                    && source.equals(lastSource)
                    && base == lastBase && band == lastBand && shift == lastShift
                    && target == lastTarget && top == lastTop && height == lastHeight) return;
            lastVisit = visit;
            lastControls = controls;
            lastSource = source;
            lastBase = base;
            lastBand = band;
            lastShift = shift;
            lastTarget = target;
            lastTop = top;
            lastHeight = height;
            layout.add(frame, "visit=" + visit + ";controls=" + controls + ";source=" + source
                    + ";base=" + base + ";band=" + band
                    + ";shift=" + shift + ";target=" + target + ";top=" + top + ";height=" + height);
        }
    }

    private static final ArrayDeque<Entry> pending = new ArrayDeque<>();
    private static final ArrayDeque<String> lines = new ArrayDeque<>();
    private static final java.util.Map<String, String> active = new java.util.LinkedHashMap<>();

    /** Fixed diagnostic fields only. Callers supply identifiers, timing and state, never caption text. */
    public static void activeCaption(String stage, String detail) {
        synchronized (LOCK) {
            active.put(stage, redact(detail, "", MAX_DETAIL));
        }
    }

    public static void clearActiveCaption() {
        synchronized (LOCK) { active.clear(); }
    }
    private static final ExecutorService worker = Executors.newSingleThreadExecutor(
            task -> new Thread(task, "caption-diagnostics"));
    private static final Pattern URL = Pattern.compile("(?i)https?://[^\\s\"<>]+");
    private static final Pattern SECRET = Pattern.compile(
            "(?i)(?:bearer\\s+|sk-)[^\\s;\"<>]{4,}"
                    + "|(?:authorization|cookie|api[_-]?key|token|signature|lsig|sig|pot)\\s*[:=]\\s*[^\\r\\n;]+");
    private static boolean draining;
    private static long generation;

    private static final class Entry {
        final long time = System.currentTimeMillis();
        final String stage, detail;
        final boolean critical;
        final CaptionCredentialRef credential;
        final SecureApiKey.StoredCredential stored;

        Entry(String stage, String detail, CaptionCredentialRef credential,
              SecureApiKey.StoredCredential stored) {
            this.stage = stage;
            critical = switch (stage) {
                case "HOOK_FAILURE", "VISIT_OPEN", "VISIT_RETIRE", "CC_DECISION", "SESSION_ACTIVATE",
                        "SESSION_RETIRE", "SESSION_STOP", "DISPLAY_DENY" -> true;
                default -> false;
            };
            this.detail = detail == null || detail.length() <= 4096 ? detail : "[detail omitted]";
            this.credential = credential;
            this.stored = stored;
        }
    }

    private CaptionDiagnostics() {}

    public static void mark(Context context, String stage, String detail) {
        mark(context, stage, detail, CaptionCredentialRef.NONE);
    }

    public static void mark(Context context, String stage, String detail, CaptionCredentialRef credential) {
        if (context == null) return;
        Entry entry = new Entry(stage, detail, credential, SecureApiKey.captureCredential(context));
        synchronized (LOCK) {
            ArrayDeque<Entry> queue = entry.critical ? lifecyclePending : pending;
            if (queue.size() == CAPACITY) queue.removeFirst();
            queue.addLast(entry);
            if (!draining) {
                draining = true;
                worker.execute(CaptionDiagnostics::drain);
            }
        }
    }

    private static void drain() {
        String identity = null, key = "";
        for (;;) {
            Entry entry;
            long epoch;
            synchronized (LOCK) {
                entry = lifecyclePending.isEmpty() ? pending.pollFirst() : lifecyclePending.pollFirst();
                if (entry == null) {
                    draining = false;
                    return;
                }
                epoch = generation;
            }

            String captured = entry.stored.identity();
            if (!captured.equals(identity)) {
                identity = captured;
                key = entry.stored.resolve();
            }
            boolean unavailable = entry.credential.known()
                    ? !CaptionCredentialRef.of(key).fingerprint.equals(entry.credential.fingerprint)
                    : entry.stored.present() && key.isEmpty();
            String detail = unavailable ? "[credential unavailable]" : redact(entry.detail, key, MAX_DETAIL);
            String line = entry.time + " " + entry.stage + " " + detail;
            synchronized (LOCK) {
                if (epoch != generation) continue;
                ArrayDeque<String> buffer = entry.critical ? lifecycle : lines;
                if (buffer.size() == CAPACITY) buffer.removeFirst();
                buffer.addLast(line);
            }
        }
    }

    public static String redact(String value, String key, int limit) {
        String text = value == null ? "" : value;
        if (key != null && !key.isEmpty()) {
            String quoted = JSONObject.quote(key);
            text = text.replace(quoted.substring(1, quoted.length() - 1), "[redacted]")
                    .replace(key, "[redacted]");
        }
        text = URL.matcher(text.replace("\\/", "/")).replaceAll("[URL redacted]");
        text = SECRET.matcher(text).replaceAll("[credential redacted]")
                .replace('\r', ' ').replace('\n', ' ').trim();
        return text.length() <= limit ? text : text.substring(0, limit) + " [truncated]";
    }

    public static String errorDetail(Throwable error) {
        return error == null ? "unknown" : error.getClass().getSimpleName();
    }

    public static void clear(Context context) {
        synchronized (LOCK) {
            generation++;
            CaptionTranslationText.clearDiagnostics();
            display.clear();
            layout.clear();
            lifecyclePending.clear();
            lifecycle.clear();
            pending.clear();
            lines.clear();
        }
    }

    private static String snapshot() {
        synchronized (LOCK) {
            var export = new StringBuilder();
            if (!active.isEmpty()) {
                export.append("ACTIVE_CAPTION\n");
                active.forEach((stage, detail) -> export.append(stage).append(' ').append(detail).append('\n'));
            }
            if (!lifecycle.isEmpty())
                export.append("LIFECYCLE\n").append(String.join("\n", lifecycle)).append('\n');
            display.append(export, "DISPLAY");
            layout.append(export, "LAYOUT");
            return export.append(CaptionTranslationText.diagnostics()).append(String.join("\n", lines)).toString();
        }
    }

    /** Queued behind redaction. The callback runs off the main thread. */
    static void export(Consumer<String> ready) {
        worker.execute(() -> ready.accept(snapshot()));
    }

    /** Synchronous read for offline assertions. The settings page uses export(). */
    public static String history(Context context) {
        try {
            return worker.submit(CaptionDiagnostics::snapshot).get();
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(interrupted);
        } catch (ExecutionException failed) {
            throw new IllegalStateException(failed.getCause());
        }
    }
}
