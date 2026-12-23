package io.github.jordanwoodson.extension.shared.settings;

import android.app.ActivityManager;
import android.app.ApplicationExitInfo;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.os.Build;
import android.os.SystemClock;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import io.github.jordanwoodson.extension.shared.Logger;

/**
 * The app's last crash, for "Report a problem": the kind of error and where in the code it happened. An error's own
 * text can hold a name, an address or a token, so it is only kept for the kinds where Android writes it from the
 * code (a missing method, a null object, a wrong type). Java crashes are kept as they happen; a crash in native code
 * and a freeze come from Android's own record, which exists since Android 11. It stays on the phone until the person
 * sends the form.
 */
final class CrashReport {
    /** In the state preferences: when the kept crash was, and its text. */
    private static final String AT = "last_crash_at";
    private static final String TEXT = "last_crash";
    /** An older crash says little about the problem being reported. */
    private static final long MAX_AGE_MS = 7 * 24 * 60 * 60_000L;
    private static final int FRAMES = 12;
    private static final int CAUSE_FRAMES = 8;
    private static final int CAUSES = 4;
    private static final int MAX_MESSAGE = 300;
    private static final int MAX_LENGTH = 2500;
    /** A tombstone is a few hundred kB, a freeze's trace a few MB of which the start is enough. */
    private static final int MAX_TRACE = 4 * 1024 * 1024;

    private CrashReport() {
    }

    /** Keeps {@code failure}, which is about to end the process. */
    static void keep(Throwable failure) {
        SharedPreferences state = Settings.state();
        if (state == null) return;
        long now = System.currentTimeMillis();
        long uptime = SystemClock.elapsedRealtime() - Settings.processStart();
        state.edit().putLong(AT, now).putString(TEXT, head("Crash", now) + ", " + uptime / 1000
                + " s after the start, " + versions() + "\n" + describe(failure)).commit();
    }

    /** The newest crash or freeze of the last week, or null. */
    static String last() {
        long oldest = System.currentTimeMillis() - MAX_AGE_MS;
        String text = null;
        long at = oldest;
        try {
            SharedPreferences state = Settings.state();
            if (state != null && state.getLong(AT, 0) > oldest) {
                at = state.getLong(AT, 0);
                text = state.getString(TEXT, null);
            }
            if (Build.VERSION.SDK_INT >= 30 && Settings.context() != null) {
                String exit = Exits.newerThan(at, Settings.context());
                if (exit != null) text = exit;
            }
        } catch (RuntimeException e) {
            Logger.d("settings: last crash: " + e);
        }
        return text;
    }

    private static String versions() {
        Registry registry = Settings.registry();
        return registry.app + " " + Settings.appVersion(Settings.context()) + ", Lurk v" + registry.version;
    }

    private static String head(String what, long at) {
        return what + " on " + new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(new Date(at));
    }

    /** The error and its causes, each with its first frames. */
    static String describe(Throwable failure) {
        StringBuilder out = new StringBuilder();
        Throwable current = failure;
        for (int i = 0; current != null && i <= CAUSES; i++) {
            if (i > 0) out.append("Caused by: ");
            out.append(current.getClass().getName());
            String message = safeMessage(current);
            if (message != null) out.append(": ").append(message);
            out.append('\n');
            StackTraceElement[] frames = current.getStackTrace();
            int count = Math.min(frames.length, i == 0 ? FRAMES : CAUSE_FRAMES);
            for (int f = 0; f < count; f++) out.append("  at ").append(frames[f]).append('\n');
            Throwable cause = current.getCause();
            current = cause == current ? null : cause;
        }
        return cut(out.toString());
    }

    /** What the runtime itself writes about these errors names code and numbers only. */
    private static String safeMessage(Throwable error) {
        boolean safe = error instanceof LinkageError || error instanceof NullPointerException
                || error instanceof ClassCastException || error instanceof IndexOutOfBoundsException
                || error instanceof Resources.NotFoundException;
        String message = safe ? error.getMessage() : null;
        if (message == null) return null;
        message = message.replace('\n', ' ').trim();
        return message.length() > MAX_MESSAGE ? message.substring(0, MAX_MESSAGE) + "…" : message;
    }

    private static String cut(String text) {
        text = text.trim();
        if (text.length() <= MAX_LENGTH) return text;
        int end = text.lastIndexOf('\n', MAX_LENGTH);
        return text.substring(0, end > 0 ? end : MAX_LENGTH);
    }

    /** Android 11 and newer: how this app's processes ended. Apart, so older versions never load the class. */
    private static final class Exits {
        static String newerThan(long at, Context context) {
            ActivityManager manager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
            if (manager == null) return null;
            // Newest first.
            for (ApplicationExitInfo exit : manager.getHistoricalProcessExitReasons(context.getPackageName(), 0, 16)) {
                if (exit.getTimestamp() <= at) return null;
                int reason = exit.getReason();
                boolean isNative = reason == ApplicationExitInfo.REASON_CRASH_NATIVE;
                if (!isNative && reason != ApplicationExitInfo.REASON_ANR) continue;
                String where = "";
                try (InputStream trace = exit.getTraceInputStream()) {
                    // The trace of a native crash is there since Android 12.
                    if (trace != null) where = isNative ? tombstone(read(trace)) : mainThread(trace);
                } catch (IOException | RuntimeException e) {
                    Logger.d("settings: exit trace: " + e);
                }
                return cut(head(isNative ? "Native crash" : "Freeze", exit.getTimestamp()) + ", now " + versions()
                        + "\n" + where);
            }
            return null;
        }
    }

    private static byte[] read(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[16 * 1024];
        for (int count; out.size() < MAX_TRACE && (count = in.read(buffer)) > 0; ) out.write(buffer, 0, count);
        return out.toByteArray();
    }

    /** The main thread's frames in a freeze's trace, without the locks and addresses between them. */
    static String mainThread(InputStream trace) throws IOException {
        StringBuilder out = new StringBuilder();
        BufferedReader reader = new BufferedReader(new InputStreamReader(trace, StandardCharsets.UTF_8));
        boolean main = false;
        int frames = 0;
        for (String line; frames < FRAMES && (line = reader.readLine()) != null; ) {
            if (line.startsWith("\"main\"")) {
                main = true;
            } else if (main && line.isEmpty()) {
                break;
            } else if (main && line.trim().startsWith("at ")) {
                out.append("  ").append(line.trim()).append('\n');
                frames++;
            }
        }
        return out.toString();
    }

    /**
     * The signal and the crashed thread's frames of a tombstone, a protocol buffer that Android documents in
     * tombstone.proto: 6 is the crashed thread's ID, 10 the signal (2 its name, 4 its code's), 16 the threads by ID (1
     * the key, 2 the thread: 4 its frames, each with 4 the function and 6 the file). The abort message (14) is free
     * text and left out.
     */
    static String tombstone(byte[] data) {
        long[] crashed = {0};
        String[] signal = {"", ""};
        new Proto(data, 0, data.length).each((field, number, from, to) -> {
            if (field == 6) crashed[0] = number;
            if (field == 10) {
                new Proto(data, from, to).each((inner, value, start, end) -> {
                    if (inner == 2) signal[0] = text(data, start, end);
                    if (inner == 4) signal[1] = text(data, start, end);
                });
            }
        });
        StringBuilder out = new StringBuilder((signal[0] + " " + signal[1]).trim()).append('\n');
        new Proto(data, 0, data.length).each((field, number, from, to) -> {
            if (field != 16) return;
            long[] id = {-1};
            int[] thread = {0, 0};
            new Proto(data, from, to).each((inner, value, start, end) -> {
                if (inner == 1) id[0] = value;
                if (inner == 2) {
                    thread[0] = start;
                    thread[1] = end;
                }
            });
            if (id[0] != crashed[0]) return;
            int[] frames = {0};
            new Proto(data, thread[0], thread[1]).each((inner, value, start, end) -> {
                if (inner != 4 || frames[0]++ >= FRAMES) return;
                String[] frame = {"", ""};
                new Proto(data, start, end).each((part, ignored, first, last) -> {
                    if (part == 4) frame[0] = text(data, first, last);
                    if (part == 6) frame[1] = text(data, first, last);
                });
                out.append("  at ").append(frame[1].substring(frame[1].lastIndexOf('/') + 1));
                if (!frame[0].isEmpty()) out.append(" (").append(frame[0]).append(')');
                out.append('\n');
            });
        });
        return out.toString();
    }

    private static String text(byte[] data, int from, int to) {
        return new String(data, from, to - from, StandardCharsets.UTF_8);
    }

    /** Just enough of a protocol buffer reader: the fields of one message in order. */
    private static final class Proto {
        interface Field {
            /** {@code number} for a number, {@code from} and {@code to} for bytes, text and messages. */
            void read(int field, long number, int from, int to);
        }

        private final byte[] data;
        private final int end;
        private int at;

        Proto(byte[] data, int from, int to) {
            this.data = data;
            this.at = from;
            this.end = to;
        }

        void each(Field each) {
            while (at < end) {
                long tag = varint();
                int field = (int) (tag >>> 3);
                switch ((int) (tag & 7)) {
                    case 0:
                        each.read(field, varint(), 0, 0);
                        break;
                    case 1:
                        at += 8;
                        break;
                    case 5:
                        at += 4;
                        break;
                    case 2: {
                        long length = varint();
                        if (length < 0 || length > end - at) return;
                        int from = at;
                        at += (int) length;
                        each.read(field, 0, from, at);
                        break;
                    }
                    default:
                        return;
                }
            }
        }

        private long varint() {
            long value = 0;
            for (int shift = 0; shift < 64 && at < end; shift += 7) {
                byte next = data[at++];
                value |= (long) (next & 0x7f) << shift;
                if (next >= 0) break;
            }
            return value;
        }
    }
}
