package app.tikkamasalla.stremio.introskip;

/**
 * Chapter race guards: a later source replacing a skip of the same type
 * within about 2 s is the same segment for player-state purposes
 * (no double auto-fire, held stays held, the shown button is kept).
 * Pure rules, no platform types, no network.
 */
final class ChapterRaceGuards {
    private ChapterRaceGuards() {
    }

    static final double SAME_TYPE_REPLACE_S = 2.0;

    static boolean sameTypeReplacement(String oldLabel, double oldStart, double oldEnd,
                                       String newLabel, double newStart, double newEnd) {
        if (oldLabel == null || newLabel == null || !oldLabel.equals(newLabel)) return false;
        if (oldStart == newStart && oldEnd == newEnd) return false;
        double overlap = Math.min(oldEnd, newEnd) - Math.max(oldStart, newStart);
        if (overlap > 0.0) return true;
        return Math.abs(newStart - oldStart) <= SAME_TYPE_REPLACE_S;
    }

    /**
     * SP-116: does a same-type replacement of an already auto-skipped segment inherit "auto-skipped"?
     * Not when it EXTENDS the end beyond the same-segment tolerance (whatever the sources, intro/recap only:
     * credits and preview keep inheriting) or is a theme end-extension: the normal auto-skip gates then decide.
     */
    static boolean inheritsAutoSkip(boolean themeExtend, boolean opOrRecap, double oldEnd, double freshEnd) {
        return !themeExtend && !(opOrRecap && freshEnd > oldEnd + SAME_TYPE_REPLACE_S);
    }
}
