package io.github.sabopura.violatv.watch;

import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;

/**
 * The quiet note that a listed channel usually starts soon (H6, with "Starts soon" ticked): it is offline, and its
 * usual start (Rhythm) is within the next [lead] minutes, the time to the next look: today's on today's day of the
 * week, or tomorrow's just past midnight. Once a day per channel. Each channel's past streams are asked at most once a
 * day and kept in this app only; a look asks ASKS channels at most, so a long list fills in over a few looks, and a
 * look Android stopped asks no more. Channels taken off the list lose what was kept.
 */
final class Soon {
    static final String KEPT = "rhythm|";
    static final long FRESH_MILLIS = 24L * 60 * 60 * 1000;
    static final int ASKS = 5;
    static final int DAY_MINUTES = 24 * 60;
    static final String[] DAYS_EN = {"Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"};
    static final String[] DAYS_JA = {"日", "月", "火", "水", "木", "金", "土"};

    private Soon() {
    }

    static List<Situations.Note> find(List<Live> channels, SharedPreferences store, Seen seen, Calendar now, int lead, BooleanSupplier stopped)
            throws Exception {
        List<Situations.Note> notes = new ArrayList<>();
        SharedPreferences.Editor kept = store.edit();
        List<String> listed = new ArrayList<>();
        int asks = 0;
        for (Live channel : channels) {
            listed.add(KEPT + channel.login);
            if (channel.stream != null) continue;
            Object[] stored = Rhythm.restore(store.getString(KEPT + channel.login, "{}"));
            Rhythm rhythm = null;
            long asked = stored == null ? 0 : (long) stored[1];
            if (stored != null && asked <= seen.now && seen.now - asked < FRESH_MILLIS) {
                rhythm = (Rhythm) stored[0];
            } else if (asks < ASKS && !stopped.getAsBoolean()) {
                asks++;
                rhythm = Rhythm.ask(channel.login);
                if (rhythm != null) kept.putString(KEPT + channel.login, rhythm.write(seen.now));
            }
            Situations.Note note = rhythm == null ? null : note(channel, rhythm, seen, now, lead);
            if (note != null) notes.add(note);
        }
        for (String key : store.getAll().keySet()) {
            if (key.startsWith(KEPT) && !listed.contains(key)) kept.remove(key);
        }
        kept.commit();
        return notes;
    }

    /** The note for [channel] when its usual start today, or tomorrow just past midnight, is within [lead] minutes and not told yet. */
    static Situations.Note note(Live channel, Rhythm rhythm, Seen seen, Calendar now, int lead) {
        int minute = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE);
        for (int ahead = 0; ahead < 2; ahead++) {
            Calendar day = (Calendar) now.clone();
            day.add(Calendar.DAY_OF_MONTH, ahead);
            int[] usual = rhythm.usualStart(day);
            int until = usual == null ? -1 : usual[0] + ahead * DAY_MINUTES - minute;
            if (until <= 0 || until > lead) continue;
            // The day of the start, so the look after midnight doesn't tell it again.
            if (!seen.first("s|" + channel.login + "|" + day.get(Calendar.YEAR) + "-" + day.get(Calendar.DAY_OF_YEAR))) return null;
            int weekday = day.get(Calendar.DAY_OF_WEEK) - 1;
            String time = String.format(Locale.ROOT, "%d:%02d", usual[0] / 60, usual[0] % 60);
            return new Situations.Note("s|" + channel.login, Situations.SOON, channel.login,
                    channel.name + " usually starts soon", channel.name + " はもうすぐ始まりそう",
                    "On " + DAYS_EN[weekday] + "s they usually start around " + time + " (from the last " + usual[1] + ")",
                    DAYS_JA[weekday] + "曜はいつも " + time + " ごろに始まります（過去 " + usual[1] + " 回から）");
        }
        return null;
    }
}
