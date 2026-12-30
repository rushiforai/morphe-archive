package app.template.extension.sofascore;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * Runtime hooks of "Simpler match rows": each gets one part of a match row and answers null while its
 * switch is on. The app leaves a missing part out itself, so a row without it stays a stock row.
 */
@SuppressWarnings("unused")
public final class MatchRows {

    static final String LOGOS = "sofascore.hide_team_logos";
    static final String BELL = "sofascore.hide_row_bell";
    static final String LIVE_STREAM = "sofascore.hide_row_live_stream";
    static final String CROWDSOURCING = "sofascore.hide_row_crowdsourcing";

    private MatchRows() {
    }

    /** The logo of one team line, as the row model is built. */
    public static Object logo(Object logo) {
        return without(HevalSettings.isEnabled(LOGOS), logo);
    }

    /** What stands at the row's end, when it is the bell (a result there does not come here). */
    public static Object bell(Object bell) {
        return without(HevalSettings.isEnabled(BELL), bell);
    }

    public static Object liveStream(Object icon) {
        return without(HevalSettings.isEnabled(LIVE_STREAM), icon);
    }

    public static Object crowdsourcing(Object icon) {
        return without(HevalSettings.isEnabled(CROWDSOURCING), icon);
    }

    static Object without(boolean hidden, Object part) {
        return hidden ? null : part;
    }
}
