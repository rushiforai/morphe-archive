package app.template.extension.sofascore;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * "Full standings details" in Sofascore's Patch settings: the goal difference column and the team logos
 * in the "Full" standings on a phone. The app shows both in its "Short" table, and leaves the logos out of
 * the full one below 580 dp. Off, every hook answers the app's own value.
 */
@SuppressWarnings("unused")
public final class StandingsDetails {
    static final String FEATURE = "sofascore.full_standings";

    private StandingsDetails() {
    }

    /**
     * Patched onto the app's "is the difference part of this sport's full table" answer: also true for the
     * three football sports, whose short table has it. Other sports keep the app's own choice of columns.
     */
    public static boolean showsDifference(boolean stock, Object sport) {
        if (stock || !isFootball(sport)) return stock;
        return HevalSettings.isEnabled(FEATURE);
    }

    static boolean isFootball(Object sport) {
        return "football".equals(sport) || "futsal".equals(sport) || "minifootball".equals(sport);
    }

    /**
     * Patched onto the "is the table wide" value of the row layout, which the app only uses for the logo of
     * the header and the rows. {@code mode} is the table's SHORT, FULL or FORM.
     */
    public static boolean showsLogos(Object mode, boolean wide) {
        return wide || (isFull(mode) && HevalSettings.isEnabled(FEATURE));
    }

    /**
     * Patched onto the font scale the app checks before it lets a cell's text shrink to its width: above 1
     * it shrinks. The extra column makes the cells of a 360 dp phone too narrow for "102:31" otherwise.
     */
    public static float cellScale(float scale, Object mode) {
        return scale > 1f || !isFull(mode) || !HevalSettings.isEnabled(FEATURE) ? scale : Math.nextUp(1f);
    }

    private static boolean isFull(Object mode) {
        return mode instanceof Enum && "FULL".equals(((Enum<?>) mode).name());
    }
}
