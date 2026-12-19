package app.larptok.extension.logs;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayDeque;

import app.larptok.extension.LarptokLog;

/**
 * Reads the most recent Larptok lines from Android's log on demand.
 *
 * Nothing is recorded while TikTok runs: Larptok only writes to the normal system log, and this
 * class asks logcat for a snapshot when the Logs page opens. An app without READ_LOGS only sees
 * the lines of its own user id, so the snapshot also covers crashes of the previous app run.
 * The filtering happens in the logcat process; this side keeps at most {@link #MAX_LINES}
 * lines of at most {@link #MAX_LINE_LENGTH} characters, so memory stays bounded however much
 * TikTok logs.
 */
public final class LogReader {
    public static final int MAX_LINES = 500;
    public static final int MAX_LINE_LENGTH = 1000;

    /** Larptok at every level, app crashes (Java and native), everything else silent. */
    private static final String[] COMMAND = {
            "logcat", "-d", "-v", "time",
            LarptokLog.TAG + ":V", "AndroidRuntime:E", "DEBUG:F", "*:S",
    };

    private LogReader() {
    }

    /** Result of one snapshot: the text (lines joined by \n) and how many lines it holds. */
    public static final class Snapshot {
        public final String text;
        public final int lines;

        Snapshot(String text, int lines) {
            this.text = text;
            this.lines = lines;
        }
    }

    /** Blocks while logcat runs, so call it off the main thread. */
    public static Snapshot read() throws Exception {
        Process process = new ProcessBuilder(COMMAND).redirectErrorStream(true).start();
        ArrayDeque<String> last = new ArrayDeque<String>(MAX_LINES);
        try {
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), "UTF-8"));
            String line;
            while ((line = reader.readLine()) != null) {
                // logcat's section headers ("--------- beginning of main") carry no information.
                if (line.startsWith("--------- ")) continue;
                if (line.length() > MAX_LINE_LENGTH) line = line.substring(0, MAX_LINE_LENGTH) + " …";
                if (last.size() == MAX_LINES) last.pollFirst();
                last.addLast(line);
            }
            reader.close();
            process.waitFor();
        } finally {
            process.destroy();
        }

        StringBuilder text = new StringBuilder(last.size() * 100);
        for (String line : last) {
            text.append(line).append('\n');
        }
        return new Snapshot(text.toString(), last.size());
    }
}
