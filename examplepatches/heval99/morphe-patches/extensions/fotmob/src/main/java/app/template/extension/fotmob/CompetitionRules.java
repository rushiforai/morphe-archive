package app.template.extension.fotmob;

import java.util.Calendar;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import app.template.extension.hevalcontrols.HevalSettings;
import app.template.extension.hevalcontrols.NameRules;

/**
 * "Hide competition types", "Hide competitions by name" and "Hide finished matches" (2026-12-24): what the
 * CountryFilter hooks ask besides the picked countries and competitions. One object per hook run, so a list
 * is filtered with one set of choices. A rule whose patch is not in answers "off" (its id is not registered).
 */
final class CompetitionRules {
    static final String WOMEN = "fotmob.hide_women";
    static final String YOUTH = "fotmob.hide_youth";
    static final String RESERVES = "fotmob.hide_reserves";
    static final String FRIENDLIES = "fotmob.hide_friendlies";
    static final String LOWER = "fotmob.hide_lower";
    static final String NAMES = "fotmob.hide_names";
    static final String FINISHED = "fotmob.hide_finished";

    /** The played part of {@link SpoilerRules#FINISHED}: a cancelled or aborted match stays, it is news. */
    static final Set<String> PLAYED = played();

    /** The user's own words. */
    interface Words {
        boolean match(String name);
    }

    static final CompetitionRules NONE = new CompetitionRules(false, false, false, false, false, null, false);

    final boolean women;
    final boolean youth;
    final boolean reserves;
    final boolean friendlies;
    final boolean lower;
    /** Null while no word is saved. */
    final Words words;
    final boolean finished;

    CompetitionRules(boolean women, boolean youth, boolean reserves, boolean friendlies, boolean lower, Words words, boolean finished) {
        this.women = women;
        this.youth = youth;
        this.reserves = reserves;
        this.friendlies = friendlies;
        this.lower = lower;
        this.words = words;
        this.finished = finished;
    }

    /** What the user picked right now. */
    static CompetitionRules current() {
        boolean women = HevalSettings.isEnabled(WOMEN);
        boolean youth = HevalSettings.isEnabled(YOUTH);
        boolean reserves = HevalSettings.isEnabled(RESERVES);
        boolean friendlies = HevalSettings.isEnabled(FRIENDLIES);
        boolean lower = HevalSettings.isEnabled(LOWER);
        boolean finished = HevalSettings.isEnabled(FINISHED);
        Words words = HevalSettings.getHidden(NAMES).isEmpty() ? null : new Words() {
            @Override
            public boolean match(String name) {
                return NameRules.matches(NAMES, name);
            }
        };
        if (!women && !youth && !reserves && !friendlies && !lower && !finished && words == null) return NONE;
        return new CompetitionRules(women, youth, reserves, friendlies, lower, words, finished);
    }

    /** Whether any rule on competitions is on (not {@link #finished}, which is about matches). */
    boolean any() {
        return women || youth || reserves || friendlies || lower || words != null;
    }

    /**
     * Whether a competition goes. {@code female} is FotMob's own mark. {@code names} are its names in FotMob's
     * data (its own and its parent's), {@code code} its country in them or null; {@code shown} are the ones on screen, which only the user's words are for.
     * Null and empty names say nothing.
     */
    boolean hides(boolean female, String code, String[] names, String[] shown) {
        if (women && female) return true;
        if (lower && !female && FotMobKinds.isLower(code, names)) return true;
        for (String name : names) {
            if (name == null || name.isEmpty()) continue;
            if (women && NameRules.isWomen(name) || youth && NameRules.isYouth(name) || reserves && NameRules.isReserve(name)
                    || friendlies && NameRules.isFriendly(name)
                    || words != null && words.match(name)) return true;
        }
        if (words != null) for (String name : shown) if (name != null && !name.isEmpty() && words.match(name)) return true;
        return false;
    }

    /** Whether a match is over and was played on the phone's current day; unknown data keeps it. */
    static boolean finishedToday(String status, long kickoff, long now) {
        if (status == null || kickoff <= 0 || !PLAYED.contains(status)) return false;
        Calendar day = Calendar.getInstance();
        day.setTimeInMillis(kickoff);
        int year = day.get(Calendar.YEAR), dayOfYear = day.get(Calendar.DAY_OF_YEAR);
        day.setTimeInMillis(now);
        return year == day.get(Calendar.YEAR) && dayOfYear == day.get(Calendar.DAY_OF_YEAR);
    }

    /** Reports a failure of the competition rules for the ones that are on. */
    void failNames(Throwable failure) {
        if (women) HevalSettings.reportFailure(WOMEN, failure);
        if (youth) HevalSettings.reportFailure(YOUTH, failure);
        if (reserves) HevalSettings.reportFailure(RESERVES, failure);
        if (friendlies) HevalSettings.reportFailure(FRIENDLIES, failure);
        if (lower) HevalSettings.reportFailure(LOWER, failure);
        if (words != null) HevalSettings.reportFailure(NAMES, failure);
    }

    void failFinished(Throwable failure) {
        if (finished) HevalSettings.reportFailure(FINISHED, failure);
    }

    private static Set<String> played() {
        Set<String> statuses = new HashSet<>(SpoilerRules.FINISHED);
        statuses.remove("Aborted");
        statuses.remove("Cancelled");
        return Collections.unmodifiableSet(statuses);
    }
}
