package app.template.extension.sofascore;

import android.content.Intent;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * "Add TV channels to calendar entries" (Patch settings switch {@link #FEATURE_ID}, off by default, 2026-12-27). The
 * match page's TV block hands over its list when it is filled; the calendar button then adds the first few names of that
 * very match. Only names are kept, never the app's objects, and only for the last few matches.
 */
@SuppressWarnings("unused")
public final class CalendarTv {
    static final String FEATURE_ID = "sofascore.calendar_tv";
    static final int MAX_NAMES = 3;
    static final int MAX_MATCHES = 8;
    /** TvType's constant for a match; the other one is a race stage, whose ids are counted apart. */
    private static final String MATCH = "EVENT";

    /** The line of each match id, the oldest first. Guarded by itself. */
    private static final Map<Integer, String> LINES = new LinkedHashMap<>();

    private CalendarTv() {
    }

    // Rewritten by the patch: each reads one renamed field of the TV block's data.

    static int matchId(Object data) {
        return 0;
    }

    static Object type(Object data) {
        return null;
    }

    static Object channels(Object list) {
        return null;
    }

    static String channelName(Object channel) {
        return null;
    }

    /** Patched into the TV block, first thing when it gets its list: {@code data} names the match, {@code list} holds the channels. */
    public static void remember(Object data, Object list) {
        try {
            if (data == null || list == null || !HevalSettings.isEnabled(FEATURE_ID)) return;
            Object type = type(data);
            if (!(type instanceof Enum) || !MATCH.equals(((Enum<?>) type).name())) return;
            Object channels = channels(list);
            List<String> names = new ArrayList<>();
            if (channels instanceof Iterable) {
                for (Object channel : (Iterable<?>) channels) {
                    if (channel != null) add(names, channelName(channel));
                    if (names.size() == MAX_NAMES) break;
                }
            }
            keep(matchId(data), line(names));
        } catch (Throwable failure) {
            HevalSettings.reportFailure(FEATURE_ID, failure);
        }
    }

    /** Patched into the "Add to calendar" button, before the entry is handed to the calendar. */
    public static void addChannels(Object event, Intent calendar) {
        try {
            if (event == null || calendar == null || !HevalSettings.isEnabled(FEATURE_ID)) return;
            Object id = CountryFilter.call(event, "getId");
            String line = id instanceof Integer ? lineOf((Integer) id) : null;
            if (line != null) calendar.putExtra("description", withLine(calendar.getStringExtra("description"), line));
        } catch (Throwable failure) {
            HevalSettings.reportFailure(FEATURE_ID, failure);
        }
    }

    /** Adds a name once, without the spaces around it. */
    static void add(List<String> names, String name) {
        String clean = name == null ? "" : name.trim();
        if (!clean.isEmpty() && !names.contains(clean)) names.add(clean);
    }

    /** "TV: a, b, c", or null without a name. */
    static String line(List<String> names) {
        if (names.isEmpty()) return null;
        StringBuilder line = new StringBuilder("TV: ");
        for (int i = 0; i < names.size(); i++) line.append(i == 0 ? "" : ", ").append(names.get(i));
        return line.toString();
    }

    /** Remembers the line of a match, or forgets the old one when the new list has no channel. */
    static void keep(int matchId, String line) {
        synchronized (LINES) {
            LINES.remove(matchId);
            if (line == null) return;
            if (LINES.size() >= MAX_MATCHES) LINES.remove(LINES.keySet().iterator().next());
            LINES.put(matchId, line);
        }
    }

    static String lineOf(int matchId) {
        synchronized (LINES) {
            return LINES.get(matchId);
        }
    }

    static String withLine(String description, String line) {
        return description == null || description.trim().isEmpty() ? line : description + "\n" + line;
    }
}
