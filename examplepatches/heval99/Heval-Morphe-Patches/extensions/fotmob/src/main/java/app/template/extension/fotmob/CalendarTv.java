package app.template.extension.fotmob;

import android.content.Intent;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * "Add TV channels to calendar entries" (Patch settings switch {@link #FEATURE_ID}, off by default, 2026-12-27). FotMob
 * keeps the TV listings of all matches in one object and builds a new one from every answer; the newest is looked up by
 * match id when a calendar entry is made. The app's own list of a match only has the stations the user picked, sorted.
 */
@SuppressWarnings("unused")
public final class CalendarTv {
    static final String FEATURE_ID = "fotmob.calendar_tv";
    static final int MAX_NAMES = 3;

    /** The newest listings: weak, so the switch works as soon as it is on, and held only while it is on. */
    private static volatile WeakReference<Object> newest;
    private static volatile Object held;

    private CalendarTv() {
    }

    // Rewritten by the patch: each reads one renamed member of the app's TV listings.

    static String matchId(Object match) {
        return null;
    }

    static Object liveMatches(Object schedules) {
        return null;
    }

    static Object stations(Object tvInfo) {
        return null;
    }

    static String stationName(Object station) {
        return null;
    }

    /** Patched into the end of the listings' constructor. The app fills them right after it. */
    public static void remember(Object schedules) {
        newest = new WeakReference<>(schedules);
        held = HevalSettings.isEnabled(FEATURE_ID) ? schedules : null;
    }

    /** Patched into the builder of a calendar entry, right after its end time; the entry has no description of its own. */
    public static void addChannels(Object match, Intent calendar) {
        try {
            if (match == null || calendar == null || !HevalSettings.isEnabled(FEATURE_ID)) return;
            WeakReference<Object> reference = newest;
            Object schedules = reference == null ? null : reference.get();
            Object all = schedules == null ? null : liveMatches(schedules);
            Object info = all instanceof Map ? ((Map<?, ?>) all).get(matchId(match)) : null;
            Object stations = info == null ? null : stations(info);
            if (!(stations instanceof Iterable)) return;
            List<String> names = new ArrayList<>();
            for (Object station : (Iterable<?>) stations) {
                if (station != null) add(names, stationName(station));
                if (names.size() == MAX_NAMES) break;
            }
            String line = line(names);
            if (line != null) calendar.putExtra("description", line);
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
}
