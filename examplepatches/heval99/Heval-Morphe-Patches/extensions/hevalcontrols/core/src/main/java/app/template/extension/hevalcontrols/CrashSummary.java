package app.template.extension.hevalcontrols;

/**
 * One-line summary of the last Java crash for "Copy diagnostics" (2026-12-18).
 *
 * Privacy-safe by construction, like {@link HevalSettings#describe(Throwable)}: exception class names and
 * stack frames only, never a message (it can hold user content). Printable ASCII, at most {@link #MAX}
 * characters, ignored after {@link #MAX_AGE_MS}. Written by the crash guard's uncaught-exception
 * handler, so building it must never throw.
 *
 * Record: {@code v1 <wallMillis> <TopClass> <RootClass> <frame>;<frame>;...}
 * Frames: the first three of the crash, then the first app.template.extension frame if not among them.
 */
public final class CrashSummary {
    static final int MAX = 400;
    static final long MAX_AGE_MS = 3L * 24 * 60 * 60 * 1000;
    private static final int FRAMES = 3;
    private static final String EXTENSION_PREFIX = "app.template.extension.";

    static String record(Throwable crash, long wallMillis) {
        try {
            if (crash == null) return null;
            Throwable root = crash;
            for (int depth = 0; root.getCause() != null && root.getCause() != root && depth < 16; depth++) {
                root = root.getCause();
            }
            StringBuilder out = new StringBuilder(160)
                    .append("v1 ").append(wallMillis).append(' ')
                    .append(ascii(crash.getClass().getName())).append(' ')
                    .append(ascii(root.getClass().getName())).append(' ');
            StackTraceElement[] stack = crash.getStackTrace();
            int shown = 0;
            boolean extensionShown = false;
            if (stack != null) {
                for (int i = 0; i < stack.length && shown < FRAMES; i++, shown++) {
                    if (shown > 0) out.append(';');
                    out.append(frame(stack[i]));
                    extensionShown |= stack[i].getClassName().startsWith(EXTENSION_PREFIX);
                }
                if (!extensionShown) {
                    for (StackTraceElement element : stack) {
                        if (element.getClassName().startsWith(EXTENSION_PREFIX)) {
                            out.append(";ext:").append(frame(element));
                            break;
                        }
                    }
                }
            }
            return out.length() > MAX ? out.substring(0, MAX) : out.toString();
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** "<age> ago: <Top> (root <Root>) at <frames>", or null for a missing, unreadable or old record. */
    static String describe(String record, long nowMillis) {
        if (record == null) return null;
        String[] parts = record.trim().split(" ", 5);
        if (parts.length < 4 || !"v1".equals(parts[0])) return null;
        long at;
        try {
            at = Long.parseLong(parts[1]);
        } catch (NumberFormatException unreadable) {
            return null;
        }
        long age = nowMillis - at;
        if (age < 0 || age > MAX_AGE_MS) return null;
        String root = parts[2].equals(parts[3]) ? "" : " (root " + parts[3] + ")";
        String frames = parts.length > 4 && !parts[4].isEmpty() ? " at " + parts[4] : "";
        return age(age) + " ago: " + parts[2] + root + frames;
    }

    private static String frame(StackTraceElement element) {
        String cls = element.getClassName();
        String simple = cls.substring(cls.lastIndexOf('.') + 1);
        int line = element.getLineNumber();
        return ascii(simple + "." + element.getMethodName() + (line >= 0 ? ":" + line : ""));
    }

    private static String age(long millis) {
        long minutes = millis / 60_000L;
        if (minutes < 60) return minutes + "m";
        long hours = minutes / 60;
        return hours < 48 ? hours + "h" : (hours / 24) + "d";
    }

    /** Printable ASCII without spaces (the record is space-separated). */
    private static String ascii(String text) {
        StringBuilder out = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            out.append(c > 32 && c < 127 ? c : '?');
        }
        return out.toString();
    }

    private CrashSummary() { }
}
