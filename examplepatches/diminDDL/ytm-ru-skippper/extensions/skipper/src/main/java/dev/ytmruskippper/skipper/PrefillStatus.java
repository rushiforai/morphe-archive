package dev.ytmruskippper.skipper;

import java.text.DateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

/** A snapshot of what {@link CachePrefill} is doing, and its texts for the settings. */
final class PrefillStatus {
    enum State { OFF, METERED, WAITING_FOR_ACCOUNT, READING, LOOKING_UP, RETRYING, DAILY_LIMIT, DONE }

    State state = State.OFF;
    /** Time until the next step. */
    long nextStepMs;
    /** Why the last step failed, or null. */
    String error;
    /** When the playlists were last listed, or 0. */
    long listed;
    long nextListing;
    int playlists;
    int playlistsLeft;
    /** All artists of the playlists, and those that still have to be looked up. */
    int artists;
    int pending;
    int lookupsToday;
    int failuresToday;
    int dailyLimit;
    /** Lookups on earlier days, and the number of those days. */
    int earlierLookups;
    int earlierDays;

    String stateText() {
        switch (state) {
            case METERED: return "Waiting for Wi-Fi or another unmetered connection";
            case WAITING_FOR_ACCOUNT: return "Waiting for the app to contact your account. Restart the app to start now";
            case READING: return "Reading your playlists";
            case LOOKING_UP: return "Looking up artists, next one " + in(nextStepMs);
            case RETRYING: return "Last attempt failed (" + error + "), next one " + in(nextStepMs);
            case DAILY_LIMIT: return "Reached today's limit, continues tomorrow";
            case DONE: return "Done. Your playlists are checked again after " + date(nextListing);
            default: return "Off. Turn on \"Prepare my playlists\" to start";
        }
    }

    String progressText() {
        if (listed == 0) return "Your playlists were not read yet";
        int ready = Math.max(0, artists - pending);
        int percent = artists == 0 ? 100 : (int) (100L * ready / artists);
        return String.format(Locale.ENGLISH, "%,d of %,d artists ready (%d%%), %,d left\n%d of %d playlists read",
                ready, artists, percent, pending, playlists - playlistsLeft, playlists);
    }

    String paceText() {
        String text = "Today: " + lookupsToday + " of at most " + dailyLimit + " artists";
        if (failuresToday > 0) text += ", " + count(failuresToday, "failed attempt");
        if (earlierDays > 0) text += "\nBefore today: about " + perDay() + " a day";
        if (pending > 0 && state != State.OFF) text += "\nTime left: " + timeLeft();
        return text;
    }

    private int perDay() {
        return Math.round((float) earlierLookups / earlierDays);
    }

    /** From the average of the earlier days. Without them, only the limit is known. */
    private String timeLeft() {
        if (earlierDays > 0 && perDay() > 0) return "about " + count(divideUp(pending, perDay()), "day");
        int afterToday = pending - Math.max(0, dailyLimit - lookupsToday);
        return "at least " + count(1 + divideUp(Math.max(0, afterToday), dailyLimit), "day");
    }

    private static int divideUp(int value, int divisor) {
        return (value + divisor - 1) / divisor;
    }

    static String count(long count, String noun) {
        return String.format(Locale.ENGLISH, "%,d %s%s", count, noun, count == 1 ? "" : "s");
    }

    static String date(long time) {
        return DateFormat.getDateInstance(DateFormat.MEDIUM, Locale.ENGLISH).format(new Date(time));
    }

    /** In steps of 10 seconds, since the settings redraw all rows for every new text. */
    private static String in(long ms) {
        long seconds = (TimeUnit.MILLISECONDS.toSeconds(ms) + 9) / 10 * 10;
        if (seconds <= 0) return "now";
        return "in " + (seconds < 90 ? seconds + " s" : TimeUnit.SECONDS.toMinutes(seconds) + " min");
    }
}
