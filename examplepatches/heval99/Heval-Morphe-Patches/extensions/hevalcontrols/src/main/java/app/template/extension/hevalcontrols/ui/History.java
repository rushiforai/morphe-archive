package app.template.extension.hevalcontrols.ui;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * What the user changed on Patch settings, kept by itself in the private SharedPreferences file
 * {@code heval_history} (2026-12-24): the ids of the settings changed last, and the choices as they were
 * before a round of changes, as the settings text of
 * {@link app.template.extension.hevalcontrols.SettingsTransfer}. A reset of the settings keeps both.
 * Nothing leaves the phone, and nothing here throws. The file is the app's own data: it survives an update or a
 * newly patched build installed over the old one, and goes with "Clear data" or an uninstall.
 */
final class History {
    static final String FILE_NAME = "heval_history";
    static final int MAX_RECENT = 12, MAX_BACKUPS = 5;
    /** Changes this close together are one round: only the choices from before the first are kept. */
    static final long ROUND_MS = 60 * 60 * 1000L;

    private static final String KEY_RECENT = "recent";
    private static final String BACKUP_PREFIX = "b.";

    private final SharedPreferences preferences;

    History(Context context) {
        this(context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE));
    }

    History(SharedPreferences preferences) {
        this.preferences = preferences;
    }

    /** Ids of the settings changed last, newest first. */
    List<String> recent() {
        try {
            return split(preferences.getString(KEY_RECENT, ""));
        } catch (Throwable failure) {
            return new ArrayList<>();
        }
    }

    /** When the kept backups were made, newest first. */
    List<Long> backups() {
        try {
            return times(preferences.getAll().keySet());
        } catch (Throwable failure) {
            return new ArrayList<>();
        }
    }

    /** The settings text of the backup made at {@code time}, or null. */
    String backup(long time) {
        try {
            return preferences.getString(BACKUP_PREFIX + time, null);
        } catch (Throwable failure) {
            return null;
        }
    }

    /** Remembers that the settings {@code ids} changed, and {@code textBefore}, the choices from before that. */
    void record(List<String> ids, String textBefore, long now) {
        if (ids.isEmpty()) return;
        try {
            SharedPreferences.Editor edit = preferences.edit();
            StringBuilder recent = new StringBuilder();
            for (String id : merged(recent(), ids)) recent.append(id).append('\n');
            edit.putString(KEY_RECENT, recent.toString());
            List<Long> times = backups();
            if (textBefore != null && startsRound(times, now)) {
                edit.putString(BACKUP_PREFIX + now, textBefore);
                times.add(0, now);
                for (Long old : tooOld(times, now)) edit.remove(BACKUP_PREFIX + old);
            }
            edit.apply();
        } catch (Throwable ignored) {
            // A missing history entry must not get in the way of the change itself.
        }
    }

    /**
     * Keeps {@code text}, the choices as they are, before something replaces many of them at once (a reset, a
     * profile, an import): the round's own backup may be from before the user set all this up.
     */
    void keep(String text, long now) {
        try {
            List<Long> times = backups();
            if (text == null) return;
            for (Long time : times) if (text.equals(backup(time))) return;
            SharedPreferences.Editor edit = preferences.edit().putString(BACKUP_PREFIX + now, text);
            times.add(0, now);
            for (Long old : tooOld(times, now)) edit.remove(BACKUP_PREFIX + old);
            edit.apply();
        } catch (Throwable ignored) {
            // As above.
        }
    }

    /** Whether a change at {@code now} is a new round. Backups "from the future" (clock set back) do not count. */
    static boolean startsRound(List<Long> times, long now) {
        for (Long time : times) if (time <= now) return now - time >= ROUND_MS;
        return true;
    }

    /**
     * The entries of {@code times} (newest first) beyond the ones that are kept: those "from the future" first, then
     * the ones in the middle of the current round (several resets in a row must not push out the days before), then
     * the oldest.
     */
    static List<Long> tooOld(List<Long> times, long now) {
        List<Long> ordered = new ArrayList<>(), future = new ArrayList<>();
        for (Long time : times) (time <= now ? ordered : future).add(time);
        int round = 0;
        while (round < ordered.size() && now - ordered.get(round) < ROUND_MS) round++;
        List<Long> first = new ArrayList<>(future);
        Collections.reverse(first);
        for (int i = round - 2; i > 0; i--) first.add(ordered.get(i));
        for (int i = ordered.size() - 1; i > 0; i--) if (!first.contains(ordered.get(i))) first.add(ordered.get(i));
        int extra = times.size() - MAX_BACKUPS;
        return extra <= 0 ? Collections.<Long>emptyList() : new ArrayList<>(first.subList(0, Math.min(extra, first.size())));
    }

    static List<Long> times(Set<String> keys) {
        List<Long> times = new ArrayList<>();
        for (String key : keys) {
            if (!key.startsWith(BACKUP_PREFIX)) continue;
            try {
                times.add(Long.parseLong(key.substring(BACKUP_PREFIX.length())));
            } catch (NumberFormatException ignored) {
                // Not one of ours.
            }
        }
        Collections.sort(times, Collections.<Long>reverseOrder());
        return times;
    }

    static List<String> split(String stored) {
        List<String> ids = new ArrayList<>();
        for (String id : stored.split("\n")) if (!id.isEmpty()) ids.add(id);
        return ids;
    }

    /** {@code changed} in front of {@code recent}, each id once, at most {@value #MAX_RECENT}. */
    static List<String> merged(List<String> recent, List<String> changed) {
        List<String> ids = new ArrayList<>(changed);
        for (String id : recent) if (!ids.contains(id)) ids.add(id);
        return ids.size() <= MAX_RECENT ? ids : new ArrayList<>(ids.subList(0, MAX_RECENT));
    }

    /** Ids of the settings that differ between two {@link HevalSettings#savedChoices()}, sorted; the pause is not one. */
    static List<String> changed(Map<String, Object> before, Map<String, Object> after) {
        List<String> ids = new ArrayList<>();
        if (before == null || after == null) return ids;
        Set<String> keys = new HashSet<>(before.keySet());
        keys.addAll(after.keySet());
        for (String key : keys) {
            if (Objects.equals(before.get(key), after.get(key))) continue;
            if (key.startsWith(HevalSettings.FEATURE_PREFIX)) ids.add(key.substring(HevalSettings.FEATURE_PREFIX.length()));
            else if (key.startsWith(HevalSettings.LIST_PREFIX)) ids.add(key.substring(HevalSettings.LIST_PREFIX.length()));
            // The picks a list keeps for its other way are part of that list's row.
            else if (key.startsWith(HevalSettings.OTHER_PREFIX) && !ids.contains(key.substring(HevalSettings.OTHER_PREFIX.length()))) {
                ids.add(key.substring(HevalSettings.OTHER_PREFIX.length()));
            }
        }
        return new ArrayList<>(new java.util.TreeSet<>(ids));
    }
}
