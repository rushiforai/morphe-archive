package app.hushmessenger.extension;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Where Messenger's last Java crash happened, for Report a problem. Android only tells a later start that the process
 * crashed, so a report like #103 arrives without a trace. The crash handler saves the exception's class names and its
 * top code frames, never the message of an exception the app threw, which can hold a file path or text from a chat.
 * The report says it for KEEP_MS.
 *
 * <p>#353 arrived as "RuntimeException caused by RemoteException" and nothing else: Android had refused a call in its
 * own process, so the deepest cause was the empty "Remote stack trace" Android appends, and the exception it refused
 * with, the frames that called it and the component Android was starting all fell out. Now every class in the chain is
 * named, frames come from the deepest exception that has any, the first app frame below a run of Android's own is
 * added, and an exception Android built (a refusal from its own process, or one with no app frame at all) keeps its
 * message and the first frames of Android's side. The component Android was starting when it wrapped the crash is kept
 * by name, never the intent that started it.
 */
final class LastCrash {
    static final String FILE = "hushmessenger-last-crash";
    static final long KEEP_MS = 3L * 24 * 60 * 60 * 1000;
    static final int FRAMES = 5;
    /** Android's own frames kept from a refusal's remote stack trace. */
    static final int REMOTE_FRAMES = 3;
    /** Characters kept from a message Android built. */
    static final int MESSAGE = 200;
    static final int MAX = 1000;
    private static final int DEPTH = 16;
    private static final String REMOTE_EXCEPTION = "android.os.RemoteException";
    private static final String REMOTE_TRACE = "Remote stack trace:";
    /** ActivityThread's wrappers, each followed by the component it was running. */
    private static final String[] WRAPPERS = {
        "Unable to start service ", "Unable to create service ", "Unable to bind to service ", "Unable to unbind to service ",
        "Unable to stop service ", "Unable to start receiver ", "Unable to create application ", "Unable to get provider ",
        "Unable to instantiate service ", "Unable to instantiate receiver ", "Unable to instantiate application ",
        "Unable to start activity ComponentInfo{", "Unable to resume activity {", "Unable to pause activity {",
        "Unable to stop activity {", "Unable to destroy activity {",
    };
    /** Code that ships with Android or the language rather than Messenger. */
    private static final String[] FRAMEWORK = {
        "android.", "androidx.", "com.android.", "java.", "javax.", "dalvik.", "libcore.", "sun.", "jdk.", "kotlin.",
        "kotlinx.", "org.apache.harmony.",
    };

    private LastCrash() { }

    /**
     * "IllegalStateException caused by FileNotFoundException at X.a(12) < Y.b(40)": names and frames only, unless
     * Android itself built the failure (see the class note).
     */
    static String summary(Throwable crash) {
        if (crash == null) return "";
        List<Throwable> chain = new ArrayList<>();
        for (Throwable link = crash; link != null && chain.size() < DEPTH && !chain.contains(link); link = link.getCause()) chain.add(link);
        Throwable root = chain.get(chain.size() - 1);
        StringBuilder line = new StringBuilder();
        for (Throwable link : chain) line.append(line.length() == 0 ? "" : " caused by ").append(link.getClass().getName());
        String component = wrapped(crash.getMessage());
        if (!component.isEmpty()) line.append(" in ").append(component);

        Throwable framed = null;
        for (int i = chain.size() - 1; i >= 0 && framed == null; i--) if (frames(chain.get(i)).length > 0) framed = chain.get(i);
        if (framed != null) {
            StackTraceElement[] frames = frames(framed);
            boolean app = false;
            for (int i = 0; i < Math.min(FRAMES, frames.length); i++) {
                line.append(i == 0 ? " at " : " < ").append(frame(frames[i]));
                app |= !framework(frames[i]);
            }
            for (int i = FRAMES; !app && i < frames.length; i++) {
                if (framework(frames[i])) continue;
                line.append(" < .. < ").append(frame(frames[i]));
                app = true;
            }
        }

        boolean remote = chain.size() > 1 && REMOTE_EXCEPTION.equals(root.getClass().getName()) && frames(root).length == 0
            && root.getMessage() != null && root.getMessage().startsWith(REMOTE_TRACE);
        if (remote) {
            String said = message(chain.get(chain.size() - 2).getMessage());
            if (!said.isEmpty()) line.append(" saying ").append(said);
            String server = remoteFrames(root.getMessage());
            if (!server.isEmpty()) line.append(" from Android at ").append(server);
        } else if (frames(root).length > 0 && !hasAppFrame(root)) {
            // Thrown by Android's own code with nothing of Messenger's below it. A stackless exception could be anyone's,
            // so its message stays out.
            String said = message(root.getMessage());
            if (!said.isEmpty()) line.append(" saying ").append(said);
        }
        return clean(line.toString());
    }

    private static StackTraceElement[] frames(Throwable throwable) {
        StackTraceElement[] frames = throwable.getStackTrace();
        return frames == null ? new StackTraceElement[0] : frames;
    }

    private static String frame(StackTraceElement frame) {
        String text = frame.getClassName() + '.' + frame.getMethodName();
        return frame.getLineNumber() >= 0 ? text + '(' + frame.getLineNumber() + ')' : text;
    }

    static boolean framework(StackTraceElement frame) {
        String name = frame.getClassName();
        if (name == null) return true;
        for (String prefix : FRAMEWORK) if (name.startsWith(prefix)) return true;
        return false;
    }

    private static boolean hasAppFrame(Throwable throwable) {
        for (StackTraceElement frame : frames(throwable)) if (!framework(frame)) return true;
        return false;
    }

    /** "start service com.x.Y" from ActivityThread's "Unable to start service com.x.Y@1a2b with Intent {...}: ...". */
    static String wrapped(String message) {
        if (message == null) return "";
        for (String wrapper : WRAPPERS) {
            if (!message.startsWith(wrapper)) continue;
            int start = wrapper.length(), end = start;
            while (end < message.length() && (Character.isJavaIdentifierPart(message.charAt(end)) || message.charAt(end) == '.'
                    || message.charAt(end) == '/')) end++;
            if (end == start) return "";
            String what = wrapper.substring("Unable to ".length()).replace("ComponentInfo{", "").replace("{", "").trim();
            return what + ' ' + message.substring(start, end);
        }
        return "";
    }

    /** One line of at most MESSAGE characters, with colons turned to semicolons so the report's own fields stay unique. */
    static String message(String message) {
        if (message == null) return "";
        String flat = message.replaceAll("\\s+", " ").replace(':', ';').trim();
        return flat.length() > MESSAGE ? flat.substring(0, MESSAGE).trim() : flat;
    }

    /** The first REMOTE_FRAMES "at a.B.c(B.java:12)" lines of Android's remote stack trace, as "a.B.c(12)". */
    static String remoteFrames(String trace) {
        StringBuilder kept = new StringBuilder();
        int count = 0;
        for (String raw : trace.split("\n")) {
            String text = raw.trim();
            if (!text.startsWith("at ") || count == REMOTE_FRAMES) continue;
            text = text.substring(3).trim();
            int open = text.indexOf('('), colon = text.lastIndexOf(':'), close = text.lastIndexOf(')');
            String number = open > 0 && colon > open && close > colon ? text.substring(colon + 1, close) : "";
            String method = open > 0 ? text.substring(0, open) : text;
            kept.append(count == 0 ? "" : " < ").append(method);
            if (digits(number)) kept.append('(').append(number).append(')');
            count++;
        }
        return kept.toString();
    }

    private static boolean digits(String text) {
        if (text.isEmpty()) return false;
        for (int i = 0; i < text.length(); i++) if (text.charAt(i) < '0' || text.charAt(i) > '9') return false;
        return true;
    }

    /**
     * Only the characters class names, frames and Android's own messages are made of, on one line, at most MAX of
     * them. No colon or newline, so a saved line can't add a field to the report, and no at sign, so it can't mention
     * anyone where the report is posted.
     */
    static String clean(String value) {
        if (value == null) return "";
        StringBuilder kept = new StringBuilder();
        for (int i = 0; i < value.length() && kept.length() < MAX; i++) {
            char c = value.charAt(i);
            boolean allowed = (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || "_$.<>() -/=,;[]{}".indexOf(c) >= 0;
            kept.append(allowed ? c : '?');
        }
        return kept.toString().trim();
    }

    /** Called from the crash handler while the process is going down, so it writes once and gives up on any failure. */
    static void record(File dir, Throwable crash, long now) {
        if (dir == null) return;
        String summary = summary(crash);
        if (summary.isEmpty()) return;
        try (FileOutputStream out = new FileOutputStream(new File(dir, FILE))) {
            out.write((now + "\n" + summary).getBytes(StandardCharsets.US_ASCII));
        } catch (IOException | RuntimeException ignored) {
            // The report just leaves the line out.
        }
    }

    /** The saved summary when the crash was within KEEP_MS of [now], otherwise "". */
    static String read(File dir, long now) {
        if (dir == null) return "";
        File file = new File(dir, FILE);
        if (!file.isFile() || file.length() > 2048) return "";
        byte[] bytes = new byte[(int) file.length()];
        try (FileInputStream in = new FileInputStream(file)) {
            int read = 0;
            while (read < bytes.length) {
                int count = in.read(bytes, read, bytes.length - read);
                if (count < 0) break;
                read += count;
            }
            String[] parts = new String(bytes, 0, read, StandardCharsets.US_ASCII).split("\n", 2);
            if (parts.length < 2) return "";
            long at = Long.parseLong(parts[0].trim());
            return at <= now && now - at <= KEEP_MS ? clean(parts[1]) : "";
        } catch (IOException | RuntimeException unreadable) {
            return "";
        }
    }
}
