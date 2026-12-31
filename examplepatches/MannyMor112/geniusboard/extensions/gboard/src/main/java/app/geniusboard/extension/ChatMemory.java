package app.geniusboard.extension;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * What was recently on screen or typed in each conversation, so suggestions still know what a chat is about after it
 * has scrolled away or the user has come back to it. Lives in memory only and holds text that has already been through
 * {@link SecretFilter}. Not thread safe. No Android dependencies.
 */
final class ChatMemory {
    private static final int MAX_CONVERSATIONS = 8;
    private static final int MAX_CHARS = 2600;
    /** Shorter lines, such as "ok", appear too often to tell where two screens overlap. */
    private static final int ANCHOR_CHARS = 6;

    private static final class Conversation {
        final String packageName;
        final String app;
        String title;
        List<String> lines = new ArrayList<>();
        long atMs;

        Conversation(String packageName, String app, String title) {
            this.packageName = packageName;
            this.app = app;
            this.title = title;
        }
    }

    /** Least recently used first. */
    private final List<Conversation> conversations = new ArrayList<>();

    void clear() {
        conversations.clear();
    }

    boolean isEmpty() {
        return conversations.isEmpty();
    }

    /** Drops the conversation {@code packageName} showed last. */
    void forgetLatest(String packageName) {
        conversations.remove(latest(packageName));
    }

    void expire(long now, long keepMs) {
        conversations.removeIf(c -> now - c.atMs > keepMs);
    }

    /** Adds the lines now on screen. {@code title} is the page title or the name of the person being messaged. */
    void see(String packageName, String app, String title, List<String> lines, long now) {
        if (lines.isEmpty()) return;
        Conversation c = null;
        for (int i = conversations.size() - 1; i >= 0 && c == null; i--) {
            Conversation other = conversations.get(i);
            if (other.packageName.equals(packageName) && title.equals(other.title)) c = other;
        }
        // Titles scroll away or change ("typing…"), so shared messages also show that this is the same conversation.
        for (int i = conversations.size() - 1; i >= 0 && c == null; i--) {
            Conversation other = conversations.get(i);
            if (other.packageName.equals(packageName)
                    && anchors(other.lines, lines).size() >= (other.title.isEmpty() ? 1 : 2)) c = other;
        }
        if (c == null) {
            c = new Conversation(packageName, app, title);
        } else {
            conversations.remove(c);
            c.title = title;
        }
        c.lines = merge(c.lines, lines);
        touch(c, now);
    }

    /** Adds a message the user has just sent from {@code packageName}. */
    void sent(String packageName, String app, String text, long now) {
        String line = "Me: " + text.replaceAll("\\s+", " ").trim();
        Conversation c = latest(packageName);
        if (c == null) {
            c = new Conversation(packageName, app, "");
        } else {
            conversations.remove(c);
        }
        int size = c.lines.size();
        if (!c.lines.subList(Math.max(0, size - 4), size).contains(line)) c.lines.add(line);
        touch(c, now);
    }

    private void touch(Conversation c, long now) {
        int chars = 0;
        int from = c.lines.size();
        while (from > 0 && chars + c.lines.get(from - 1).length() < MAX_CHARS) chars += c.lines.get(--from).length() + 1;
        if (from > 0) c.lines = new ArrayList<>(c.lines.subList(from, c.lines.size()));
        c.atMs = now;
        conversations.add(c);
        while (conversations.size() > MAX_CONVERSATIONS) conversations.remove(0);
    }

    private Conversation latest(String packageName) {
        for (int i = conversations.size() - 1; i >= 0; i--) {
            if (conversations.get(i).packageName.equals(packageName)) return conversations.get(i);
        }
        return null;
    }

    /**
     * The text to send while typing in {@code packageName}: up to {@code others} other apps in brief, then the end of
     * the conversation itself unless {@code maxChars} is 0.
     */
    String describe(String packageName, int others, int otherChars, int maxChars) {
        StringBuilder sb = new StringBuilder();
        List<Conversation> before = new ArrayList<>();
        for (int i = conversations.size() - 1; i >= 0 && before.size() < others; i--) {
            Conversation c = conversations.get(i);
            boolean listed = c.packageName.equals(packageName);
            for (Conversation b : before) listed |= b.packageName.equals(c.packageName);
            if (!listed) before.add(0, c);
        }
        for (Conversation c : before) {
            sb.append("[Seen earlier in ").append(c.app).append("]\n").append(tail(c, otherChars)).append("\n\n");
        }
        Conversation current = maxChars == 0 ? null : latest(packageName);
        if (current != null) {
            sb.append("[Now typing in ").append(current.app).append("]\n").append(tail(current, maxChars));
        }
        return sb.toString().trim();
    }

    private static String tail(Conversation c, int maxChars) {
        int used = 0;
        int from = c.lines.size();
        while (from > 0 && used + c.lines.get(from - 1).length() + 1 <= maxChars) used += c.lines.get(--from).length() + 1;
        String text = String.join("\n", c.lines.subList(from, c.lines.size()));
        boolean titled = c.title.isEmpty() || c.lines.subList(from, c.lines.size()).contains(c.title);
        return titled ? text : c.title + "\n…\n" + text;
    }

    /** Joins two views of one conversation where they overlap. */
    static List<String> merge(List<String> old, List<String> seen) {
        if (old.isEmpty()) return new ArrayList<>(seen);
        List<int[]> anchors = anchors(old, seen);
        List<String> out = new ArrayList<>();
        if (anchors.isEmpty()) {
            out.addAll(old);
            for (String line : seen) {
                if (line.length() < ANCHOR_CHARS || !old.contains(line)) out.add(line);
            }
            return out;
        }
        int[] first = anchors.get(0);
        int[] last = anchors.get(anchors.size() - 1);
        // Lines above the overlap are new only when the user scrolled up past the oldest one.
        out.addAll(first[0] == 0 ? seen.subList(0, first[1]) : old.subList(0, first[0]));
        out.addAll(seen.subList(first[1], last[1] + 1));
        // Lines below it are new only when nothing newer is known.
        boolean atEnd = last[0] == old.size() - 1;
        out.addAll(atEnd ? seen.subList(last[1] + 1, seen.size()) : old.subList(last[0] + 1, old.size()));
        return out;
    }

    /** Positions {old, seen} of lines that occur once in both, in the same order in both. */
    private static List<int[]> anchors(List<String> old, List<String> seen) {
        Map<String, Integer> oldAt = positionsOfUnique(old);
        Map<String, Integer> seenAt = positionsOfUnique(seen);
        List<int[]> out = new ArrayList<>();
        for (int i = 0; i < seen.size(); i++) {
            Integer at = oldAt.get(seen.get(i));
            if (at == null || !seenAt.containsKey(seen.get(i))) continue;
            if (out.isEmpty() || out.get(out.size() - 1)[0] < at) out.add(new int[]{at, i});
        }
        return out;
    }

    private static Map<String, Integer> positionsOfUnique(List<String> lines) {
        Map<String, Integer> at = new HashMap<>();
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.length() >= ANCHOR_CHARS) at.put(line, at.containsKey(line) ? Integer.valueOf(-1) : Integer.valueOf(i));
        }
        for (Iterator<Integer> it = at.values().iterator(); it.hasNext(); ) {
            if (it.next() < 0) it.remove();
        }
        return at;
    }
}
