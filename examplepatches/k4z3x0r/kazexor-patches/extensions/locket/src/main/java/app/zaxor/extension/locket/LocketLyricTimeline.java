/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** A bounded, user-supplied timeline for the local lyric card editor. */
final class LocketLyricTimeline {
    static final int MAX_INPUT = 8192;
    private static final int MAX_ENTRIES = 512;
    private static final Pattern TIMESTAMP = Pattern.compile("\\[([0-9]{1,3}):([0-5][0-9])(?:[.:]([0-9]{1,3}))?\\]");

    private final int[] times;
    private final String[] lyrics;

    private LocketLyricTimeline(int[] times, String[] lyrics) {
        this.times = times;
        this.lyrics = lyrics;
    }

    static LocketLyricTimeline parse(String input) {
        if (input.length() > MAX_INPUT) throw new IllegalArgumentException("Lyrics exceed input limit");
        TreeMap<Integer, String> ordered = new TreeMap<>();
        int count = 0;
        for (String row : input.split("\\r?\\n")) {
            String text = row.trim();
            Matcher token = TIMESTAMP.matcher(text);
            List<Integer> times = new ArrayList<>();
            int start = 0;
            while (token.region(start, text.length()).lookingAt()) {
                int millis = 60_000 * Integer.parseInt(token.group(1)) + 1_000 * Integer.parseInt(token.group(2));
                String fraction = token.group(3);
                if (fraction != null) millis += Integer.parseInt((fraction + "000").substring(0, 3));
                if (++count > MAX_ENTRIES) throw new IllegalArgumentException("Too many lyric markers");
                times.add(millis);
                start = token.end();
            }
            if (times.isEmpty()) continue;
            String lyric = text.substring(start).trim();
            for (int time : times) ordered.put(time, lyric);
        }
        int[] keys = new int[ordered.size()];
        String[] values = new String[ordered.size()];
        int index = 0;
        for (Map.Entry<Integer, String> entry : ordered.entrySet()) {
            keys[index] = entry.getKey();
            values[index++] = entry.getValue();
        }
        return new LocketLyricTimeline(keys, values);
    }

    String at(int position) {
        int index = java.util.Arrays.binarySearch(times, position);
        return (index >= 0 ? lyrics[index] : index == -1 ? "" : lyrics[-index - 2]);
    }
}
