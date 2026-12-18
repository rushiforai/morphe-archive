package app.spicetify.extension.spotify.extensions;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.LinearLayout;
import app.spicetify.extension.spotify.settings.SpotifySheet;
import app.spicetify.extension.spotify.settings.SpotifyStyle;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * What the information ports (Display full Album date, What's That Genre?, WhoAdded and Find
 * Duplicates) share: the small sheet that shows what they found, and how they write it.
 */
final class InfoSheet {
    /** A line of the sheet: its title, a detail or null, and the spotify: address a tap opens, or null. */
    static final class Row {
        final String title;
        final String detail;
        final String uri;

        Row(String title, String detail, String uri) {
            this.title = title;
            this.detail = detail;
            this.uri = uri;
        }
    }

    private InfoSheet() {}

    /** Shows {@code rows} under {@code title} over {@code activity}. Any thread; a failure is told as {@code port}'s. */
    static void show(Activity activity, String port, String title, List<Row> rows) {
        new Handler(Looper.getMainLooper()).post(() -> {
            try {
                SpotifySheet sheet = new SpotifySheet(activity, title, null);
                LinearLayout lines = SpotifyStyle.column(sheet.getContext());
                for (Row row : rows) {
                    if (row.uri == null) {
                        SpotifyStyle.infoRow(lines, row.title, row.detail);
                        continue;
                    }
                    SpotifyStyle.actionRow(lines, row.title, row.detail, view -> {
                        try {
                            sheet.dismiss();
                            Links.open(activity, port, row.uri);
                        } catch (Throwable e) {
                            failed(activity, port, e);
                        }
                    });
                    // actionRow reads out only the title, and a song's releases often share one.
                    String spoken = row.detail == null ? row.title : row.title + ", " + row.detail;
                    lines.getChildAt(lines.getChildCount() - 1).setContentDescription(spoken);
                }
                sheet.scrolling(lines).secondary("Close").show();
            } catch (Throwable e) {
                failed(activity, port, e);
            }
        });
    }

    private static void failed(Activity activity, String port, Throwable e) {
        Log.w("Spicetify", "The info sheet of " + port + " failed", e);
        RandomSong.tell(activity, port, "Couldn't show it: " + e);
    }

    /** A Web API release date, written to the day, month or year it's precise to, in the phone's language. */
    static String date(String released, String precision) {
        boolean day = "day".equals(precision);
        if (!day && !"month".equals(precision)) return released; // a year
        try {
            Date date = new SimpleDateFormat(day ? "yyyy-MM-dd" : "yyyy-MM", Locale.ROOT).parse(released);
            Locale locale = Locale.getDefault();
            DateFormat written = day ? DateFormat.getDateInstance(DateFormat.LONG, locale)
                    : new SimpleDateFormat(android.text.format.DateFormat.getBestDateTimePattern(locale, "yMMMM"), locale);
            return written.format(date);
        } catch (ParseException e) {
            return released;
        }
    }

    /** {@code words} with each one capitalized, hyphenated ones too, as desktop What's That Genre? writes genres. */
    static String capitalized(String words) {
        char[] letters = words.toCharArray();
        for (int i = 0; i < letters.length; i++) {
            if (i == 0 || letters[i - 1] == ' ' || letters[i - 1] == '-') letters[i] = Character.toUpperCase(letters[i]);
        }
        return new String(letters);
    }
}
