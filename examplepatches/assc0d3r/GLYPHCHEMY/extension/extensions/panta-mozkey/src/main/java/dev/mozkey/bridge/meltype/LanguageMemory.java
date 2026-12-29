// SPDX-License-Identifier: GPL-3.0-or-later
// Derived from Meltype (https://github.com/yksr-melt/Meltype)
// Copyright (C) 2026 Meltype Contributors
package dev.mozkey.bridge.meltype;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * User-corrected English/Japanese language memory (persisted to a compact TSV file).
 * Ported from Meltype's LanguageMemory with 2-hit safety for common Japanese words.
 */
public final class LanguageMemory {
    private static final int MAX_ENTRIES = 3000;

    public interface WordPredicate {
        boolean test(String word);
    }

    public static final class LearnedItem {
        public final String entryKey;
        public final String word;
        public final boolean english;
        public final int count;
        public final long usedMs;
        public final boolean active;
        public final String contextLabel;

        LearnedItem(String entryKey, String word, boolean english, int count, long usedMs,
                    boolean active, String contextLabel) {
            this.entryKey = entryKey;
            this.word = word;
            this.english = english;
            this.count = count;
            this.usedMs = usedMs;
            this.active = active;
            this.contextLabel = contextLabel;
        }
    }

    private static final class Entry {
        boolean english;
        long usedMs;
        int count;
        boolean explicit;

        Entry(boolean english, long usedMs, int count, boolean explicit) {
            this.english = english;
            this.usedMs = usedMs;
            this.count = count;
            this.explicit = explicit;
        }
    }

    private final File file;
    private final Map<String, Entry> entries = new HashMap<>();
    private WordPredicate isCommonJapanese;
    private WordPredicate isReadableRomaji;
    private int version;

    public LanguageMemory(File file) {
        this.file = file;
        load();
    }

    public void setPredicates(WordPredicate isCommonJapanese, WordPredicate isReadableRomaji) {
        synchronized (this) {
            this.isCommonJapanese = isCommonJapanese;
            this.isReadableRomaji = isReadableRomaji;
        }
    }

    public synchronized int version() {
        return version;
    }

    public synchronized int count() {
        return entries.size();
    }

    private boolean needsTwice(String word, Entry entry) {
        if (!entry.english || Math.max(1, entry.count) >= 2) return false;
        if (isCommonJapanese != null && isCommonJapanese.test(word)) return true;
        return !entry.explicit && word.length() <= 2
            && isReadableRomaji != null && isReadableRomaji.test(word);
    }

    private static String contextSuffix(Boolean context) {
        if (context == null) return "";
        return context ? "@e" : "@j";
    }

    private static String withoutContext(String key) {
        if (key.endsWith("@e") || key.endsWith("@j")) return key.substring(0, key.length() - 2);
        return key;
    }

    public synchronized Boolean get(String word, Boolean context) {
        String suffix = contextSuffix(context);
        if (!suffix.isEmpty()) {
            Entry ctx = entries.get(word + suffix);
            if (ctx != null) return needsTwice(word, ctx) ? null : ctx.english;
        }
        Entry e = entries.get(word);
        if (e == null || needsTwice(word, e)) return null;
        return e.english;
    }

    public void remember(String rawWord, boolean english, boolean explicitChoice, Boolean context) {
        if (rawWord == null) return;
        String word = rawWord.toLowerCase(Locale.ROOT);
        if (word.length() < 2 || !Chars.allAsciiLower(word)) return;
        synchronized (this) {
            version++;
            String key = word + contextSuffix(context);
            long now = System.currentTimeMillis();
            Entry old = entries.get(key);
            if (old != null && old.english == english) {
                old.usedMs = now;
                old.count = Math.max(1, old.count) + 1;
                old.explicit |= explicitChoice;
            } else {
                entries.put(key, new Entry(english, now, 1, explicitChoice));
            }
            if (entries.size() > MAX_ENTRIES) {
                List<Map.Entry<String, Entry>> list = new ArrayList<>(entries.entrySet());
                list.sort(Comparator.comparingLong(e -> e.getValue().usedMs));
                int drop = entries.size() - (MAX_ENTRIES * 9 / 10);
                for (int i = 0; i < drop; i++) entries.remove(list.get(i).getKey());
            }
        }
        saveQuietly();
    }

    public synchronized List<LearnedItem> items() {
        List<Map.Entry<String, Entry>> list = new ArrayList<>(entries.entrySet());
        list.sort((a, b) -> Long.compare(b.getValue().usedMs, a.getValue().usedMs));
        List<LearnedItem> out = new ArrayList<>(list.size());
        for (Map.Entry<String, Entry> me : list) {
            String k = me.getKey();
            Entry e = me.getValue();
            String word = withoutContext(k);
            String ctx = k.endsWith("@e") ? "英語の後" : k.endsWith("@j") ? "日本語の後" : null;
            out.add(new LearnedItem(k, word, e.english, Math.max(1, e.count), e.usedMs,
                !needsTwice(word, e), ctx));
        }
        return out;
    }

    public void remove(String entryKey) {
        boolean changed;
        synchronized (this) {
            changed = entries.remove(entryKey) != null;
            if (changed) version++;
        }
        if (changed) saveQuietly();
    }

    public void clear() {
        synchronized (this) {
            entries.clear();
            version++;
        }
        saveQuietly();
    }

    private void load() {
        if (file == null || !file.isFile()) return;
        try (BufferedReader br = new BufferedReader(
            new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isEmpty() || line.charAt(0) == '#') continue;
                String[] p = line.split("\t");
                if (p.length < 5) continue;
                String key = p[0];
                boolean eng = "1".equals(p[1]);
                int cnt = Integer.parseInt(p[2]);
                boolean exp = "1".equals(p[3]);
                long used = Long.parseLong(p[4]);
                entries.put(key, new Entry(eng, used, cnt, exp));
            }
        } catch (Exception ignored) {
        }
    }

    private void saveQuietly() {
        if (file == null) return;
        List<String> lines = new ArrayList<>();
        synchronized (this) {
            for (Map.Entry<String, Entry> me : entries.entrySet()) {
                Entry e = me.getValue();
                lines.add(me.getKey() + "\t" + (e.english ? "1" : "0") + "\t" + e.count
                    + "\t" + (e.explicit ? "1" : "0") + "\t" + e.usedMs);
            }
        }
        try {
            File parent = file.getParentFile();
            if (parent != null && !parent.isDirectory()) parent.mkdirs();
            File tmp = new File(file.getPath() + ".tmp");
            try (Writer w = new OutputStreamWriter(new FileOutputStream(tmp), StandardCharsets.UTF_8)) {
                for (String l : lines) {
                    w.write(l);
                    w.write('\n');
                }
            }
            if (!tmp.renameTo(file)) {
                if (file.exists()) file.delete();
                tmp.renameTo(file);
            }
        } catch (IOException ignored) {
        }
    }

    public static final class View {
        public final LanguageMemory memory;
        public final Boolean context;

        public View(LanguageMemory memory, Boolean context) {
            this.memory = memory;
            this.context = context;
        }

        public Boolean get(String word) {
            return memory == null ? null : memory.get(word, context);
        }

        public static final View EMPTY = new View(null, null);
    }
}
