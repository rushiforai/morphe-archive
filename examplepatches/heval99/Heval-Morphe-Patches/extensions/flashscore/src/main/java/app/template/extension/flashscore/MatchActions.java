package app.template.extension.flashscore;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.provider.CalendarContract;
import android.view.View;
import android.widget.TextView;

import app.template.extension.hevalcontrols.HevalSettings;
import app.template.extension.hevalcontrols.MatchText;

/**
 * "Copy match details" ({@value #COPY_ID}) and "Add to calendar" ({@value #CALENDAR_ID}), two entries of the
 * long-press dialog of a match row (2026-12-24). The calendar entry only opens the calendar app's own "new event"
 * screen, so it needs no permission and nothing is saved until the user does it there.
 */
final class MatchActions {
    static final String COPY_ID = "flashscore.copy_match";
    static final String CALENDAR_ID = "flashscore.calendar";
    private static final long EVENT_MILLIS = 2 * 60 * 60 * 1000L;

    private MatchActions() {
    }

    /** Whether one of the two switches is on. */
    static boolean wanted() {
        return HevalSettings.isEnabled(COPY_ID) || HevalSettings.isEnabled(CALENDAR_ID);
    }

    /** What the entries need of a row's match, read when the dialog opens or an entry is tapped. */
    private static final class Match {
        String home;
        String away;
        String competition;
        String url;
        long startMillis;

        String title() {
            return home + " - " + away;
        }
    }

    private static Match read(Context context, SpoilerFree.Row row, String eventId) {
        Object model = row.model == null ? null : SpoilerFree.eventModel(row.model);
        if (model == null) return null;
        Match match = new Match();
        match.home = clean(MatchInfo.homeName(model));
        match.away = clean(MatchInfo.awayName(model));
        if (match.home == null || match.away == null) {
            // Some feeds leave the plain names out: take what the row shows.
            String[] shown = SpoilerFree.shownNames(row);
            if (shown == null) return null;
            match.home = shown[0];
            match.away = shown[1];
        }
        match.competition = CompetitionFilter.label(CompetitionFilter.leagueOfModel(model), null);
        match.startMillis = MatchInfo.startSeconds(model) * 1000L;
        match.url = link(shareDomain(context), eventId);
        return match;
    }

    private static String clean(String name) {
        String trimmed = name == null ? "" : name.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    /** The match link as the app's own share button builds it, or null without a domain. */
    static String link(String domain, String eventId) {
        if (domain == null || domain.isEmpty() || eventId == null || eventId.isEmpty()) return null;
        return "https://" + domain + "/r/?t=1&id=" + eventId;
    }

    private static String shareDomain(Context context) {
        try {
            int id = context.getResources().getIdentifier("share_domain", "string", context.getPackageName());
            return id == 0 ? null : context.getString(id);
        } catch (Throwable failure) {
            return null;
        }
    }

    /** "2-1", or null when a side has no number yet. */
    static String score(CharSequence home, CharSequence away) {
        String h = home == null ? "" : home.toString().trim();
        String a = away == null ? "" : away.toString().trim();
        return isNumber(h) && isNumber(a) ? h + "-" + a : null;
    }

    private static boolean isNumber(String text) {
        return !text.isEmpty() && Character.isDigit(text.charAt(0));
    }

    /** Whether {@code startMillis} is known and still ahead. */
    static boolean isAhead(long startMillis, long nowMillis) {
        return startMillis > nowMillis;
    }

    /** Whether the calendar entry is offered for {@code row}: its match has not started. */
    static boolean offersCalendar(SpoilerFree.Row row) {
        try {
            Object model = row.model == null ? null : SpoilerFree.eventModel(row.model);
            return model != null && isAhead(MatchInfo.startSeconds(model) * 1000L, System.currentTimeMillis());
        } catch (Throwable failure) {
            HevalSettings.reportFailure(CALENDAR_ID, failure);
            return false;
        }
    }

    static final SpoilerFree.Action COPY = new SpoilerFree.Action() {
        @Override
        public String title(SpoilerFree.Row row, String eventId) {
            return "Copy match details";
        }

        @Override
        public void run(Context context, View root, SpoilerFree.Row row, String eventId) {
            try {
                // The row can show another match by now (the lists keep updating behind the dialog).
                Match match = eventId.equals(row.eventId) ? read(context, row, eventId) : null;
                String score = null;
                // A marked match never gives its score away, wherever it is hidden.
                if (match != null && !SpoilerFree.isMarked(eventId)) {
                    View home = SpoilerFree.find(root, "event_list_result_home");
                    View away = SpoilerFree.find(root, "event_list_result_away");
                    if (home instanceof TextView && away instanceof TextView) {
                        score = score(((TextView) home).getText(), ((TextView) away).getText());
                    }
                }
                if (match == null || !MatchText.copy(context, match.home, match.away, score, match.competition, match.startMillis, null, match.url)) {
                    SpoilerFree.toast(context, "Could not copy this match");
                }
            } catch (Throwable failure) {
                HevalSettings.reportFailure(COPY_ID, failure);
                SpoilerFree.toast(context, "Could not copy this match");
            }
        }
    };

    static final SpoilerFree.Action CALENDAR = new SpoilerFree.Action() {
        @Override
        public String title(SpoilerFree.Row row, String eventId) {
            return "Add to calendar";
        }

        @Override
        public void run(Context context, View root, SpoilerFree.Row row, String eventId) {
            try {
                Match match = eventId.equals(row.eventId) ? read(context, row, eventId) : null;
                if (match == null || match.startMillis <= 0) {
                    SpoilerFree.toast(context, "Could not read this match");
                    return;
                }
                StringBuilder description = new StringBuilder();
                for (String line : new String[] {match.competition, match.url}) {
                    if (line == null) continue;
                    if (description.length() > 0) description.append('\n');
                    description.append(line);
                }
                context.startActivity(new Intent(Intent.ACTION_INSERT)
                    .setData(CalendarContract.Events.CONTENT_URI)
                    .putExtra(CalendarContract.Events.TITLE, match.title())
                    .putExtra(CalendarContract.Events.DESCRIPTION, description.toString())
                    .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, match.startMillis)
                    .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, match.startMillis + EVENT_MILLIS)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            } catch (ActivityNotFoundException missing) {
                SpoilerFree.toast(context, "No calendar app found");
            } catch (Throwable failure) {
                HevalSettings.reportFailure(CALENDAR_ID, failure);
                SpoilerFree.toast(context, "Could not open the calendar");
            }
        }
    };
}
