package dev.mozkey.bridge;

import android.content.Context;
import android.util.Log;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The words registered from the strip's button (WordOffer), in a file of Panta's own beside the
 * engine's user dictionary: Gboard writes that one itself. The engine reads the words in with the
 * user dictionary (user_dictionary.cc, kPantaWordsFile). Lines: W TAB reading TAB word TAB time,
 * and X TAB word TAB count for words whose button was closed (N, of earlier versions, also counted
 * the times it was left alone).
 */
final class WordStore {
    private static final String TAG = "MozkeyBridge";
    static final int NEVER = 2;  // closed this many times: not offered any more
    private static final int MAX_CLOSED = 500;

    static final class Entry {
        final String reading, value;
        final long at;

        Entry(String reading, String value, long at) {
            this.reading = reading;
            this.value = value;
            this.at = at;
        }
    }

    private static List<Entry> words;  // null: not read yet
    private static final Map<String, Integer> closed = new LinkedHashMap<>();
    private static int version;

    private WordStore() {}

    private static File file(Context ctx) {
        return new File(new File(ctx.getFilesDir(), "mozkey_profile"), "panta_words.tsv");
    }

    private static void load(Context ctx) {
        if (words != null) return;
        List<Entry> list = new ArrayList<>();
        File f = file(ctx);
        if (f.isFile()) {
            try {
                String s = new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8);
                for (String line : s.split("\n")) {
                    String[] c = line.split("\t", -1);
                    if (c.length >= 4 && c[0].equals("W")) {
                        list.add(new Entry(c[1], c[2], number(c[3])));
                    } else if (c.length >= 3 && (c[0].equals("X")
                            || (c[0].equals("N") && number(c[2]) >= NEVER))) {
                        closed.put(c[1], (int) number(c[2]));
                    }
                }
            } catch (Throwable t) {
                Log.e(TAG, "registered words not read", t);
                return;  // tried again; never written over
            }
        }
        words = list;
        version++;
    }

    private static long number(String s) {
        try {
            return Long.parseLong(s);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static boolean save(Context ctx) {
        StringBuilder b = new StringBuilder();
        for (Entry e : words) {
            b.append("W\t").append(e.reading).append('\t').append(e.value).append('\t').append(e.at).append('\n');
        }
        for (Map.Entry<String, Integer> e : closed.entrySet()) {
            b.append("X\t").append(e.getKey()).append('\t').append(e.getValue()).append('\n');
        }
        File f = file(ctx), tmp = new File(f.getPath() + ".tmp");
        f.getParentFile().mkdirs();
        try (FileOutputStream out = new FileOutputStream(tmp)) {
            out.write(b.toString().getBytes(StandardCharsets.UTF_8));
            out.getFD().sync();
        } catch (Throwable t) {
            Log.e(TAG, "registered words not written", t);
            return false;
        }
        return tmp.renameTo(f);
    }

    /** The registered words, the latest first. */
    static synchronized List<Entry> list(Context ctx) {
        load(ctx);
        List<Entry> out = new ArrayList<>();
        if (words != null) for (Entry e : words) out.add(0, e);
        return out;
    }

    /** Changes whenever the words do. */
    static synchronized int version(Context ctx) {
        load(ctx);
        return version;
    }

    static synchronized boolean add(Context ctx, String reading, String value) {
        load(ctx);
        if (words == null) return false;
        List<Entry> before = new ArrayList<>(words);
        words.removeIf(e -> e.reading.equals(reading) && e.value.equals(value));
        words.add(new Entry(reading, value, System.currentTimeMillis()));
        Integer count = closed.remove(value);
        if (!save(ctx)) {
            words = before;
            if (count != null) closed.put(value, count);
            return false;
        }
        version++;
        return true;
    }

    static synchronized boolean remove(Context ctx, String reading, String value) {
        load(ctx);
        if (words == null) return false;
        List<Entry> before = new ArrayList<>(words);
        if (!words.removeIf(e -> e.reading.equals(reading) && e.value.equals(value))) return false;
        if (!save(ctx)) {
            words = before;
            return false;
        }
        version++;
        return true;
    }

    /** False for a word registered already, or closed twice. */
    static synchronized boolean offers(Context ctx, String value) {
        load(ctx);
        if (words == null) return false;
        for (Entry e : words) if (e.value.equals(value)) return false;
        return closed.getOrDefault(value, 0) < NEVER;
    }

    /** How often the button for [value] was closed. */
    static synchronized int closed(Context ctx, String value) {
        load(ctx);
        return closed.getOrDefault(value, 0);
    }

    static synchronized void close(Context ctx, String value) {
        load(ctx);
        if (words == null) return;
        int n = Math.min(NEVER, closed.getOrDefault(value, 0) + 1);
        closed.remove(value);
        closed.put(value, n);
        while (closed.size() > MAX_CLOSED) closed.remove(closed.keySet().iterator().next());
        save(ctx);
    }

    /** The words no button is shown for, the latest first. */
    static synchronized List<String> hidden(Context ctx) {
        load(ctx);
        List<String> out = new ArrayList<>();
        for (Map.Entry<String, Integer> e : closed.entrySet()) {
            if (e.getValue() >= NEVER) out.add(0, e.getKey());
        }
        return out;
    }

    static synchronized boolean offerAgain(Context ctx, String value) {
        load(ctx);
        Integer n = closed.remove(value);
        if (n == null || words == null) return false;
        if (save(ctx)) return true;
        closed.put(value, n);
        return false;
    }
}
