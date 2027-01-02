package tw.maps;

/** What the alerts say, as short as it can be. A number that is not known is left out. Nothing of Android or Maps in here. */
final class Sentences {
    /** For a speed that is not known. */
    static final int UNKNOWN = -1;

    /** From the begin of a sentence about what is ahead until its number is heard. */
    private static final long NUMBER_MS = 1000;
    /** So long after a position it is still known where one is. */
    private static final long KNOWN_MS = 2000;

    private Sentences() {}

    /** The metres gone in so many [ms] at [speed] m/s, or 0 if that is not known. */
    static double driven(double speed, long ms) { return speed > 0 ? speed * Math.max(0, Math.min(KNOWN_MS, ms)) / 1000 : 0; }

    /** How far it will be when one hears the number, with [metres] to go now and the sentence beginning in so many [ms]. */
    static int heard(int metres, double speed, long ms) { return Math.max(Math.min(metres, 10), (int) (metres - driven(speed, ms + NUMBER_MS))); }

    /** Whether a distance that has been [said] may still be, when it will be [metres]; less strictly after a [second] try. */
    static boolean right(int said, int metres, boolean second) { return Math.abs(said - metres) <= (second ? Math.max(30, said / 5) : Math.max(15, said / 10)); }

    static String ahead(CameraPlace place, int metres, int speed, boolean chinese) { return ahead(place, metres, speed, "", chinese); }

    /**
     * [place] is so many [metres] ahead, going [speed] km/h. Speeds are said without the unit. [road] is on which of two
     * roads it is, one above the other, or "".
     */
    static String ahead(CameraPlace place, int metres, int speed, String road, boolean chinese) {
        String away = away(metres, chinese), what;
        boolean limited = place.speed && place.limit > 0;
        switch (place.kind) {
            case ZONE: what = chinese ? "前方 " + away + (limited ? "有區間測速" : "進入區間測速") : "Average speed check in " + away; break;
            case SPEED: what = chinese ? "前方 " + away + "有測速照相" : "Speed camera in " + away; break;
            default:
                String caught = limited ? "" : place.caught(chinese);
                if (chinese) what = "前方 " + away + "有科技執法" + (limited ? "測速" : caught.isEmpty() ? "" : "，" + caught);
                else what = "Traffic enforcement in " + away + (caught.isEmpty() ? "" : ", " + caught);
        }
        String limit = !limited ? "" : (chinese ? "，速限 " : ", limit ") + place.limit;
        if (limited && place.slow > 0) limit += (chinese ? "，慢車道 " : ", slow lane ") + place.slow;
        // Where nobody measures it, it does not matter.
        String now = !place.speed || speed < 0 ? "" : (chinese ? "，目前時速 " : ". Your speed is ") + speed;
        return what + limit + now + (road.isEmpty() ? "" : (chinese ? "，" : now.isEmpty() ? ", " : ". It is ") + road);
    }

    /** As CameraAhead.text, for the ear. */
    private static String away(int metres, boolean chinese) {
        String text = CameraAhead.text(metres, chinese).replace(".0 ", " ");
        return chinese ? text : text.endsWith(" km") ? text.replace(" km", text.equals("1 km") ? " kilometer" : " kilometers") : text.replace(" m", " meters");
    }

    static String speeding(int speed, int limit, boolean chinese) {
        return chinese ? "超速，目前時速 " + speed + "，速限 " + limit : "You are speeding. " + speed + ", limit " + limit;
    }

    static String entered(int limit, boolean chinese) {
        return (chinese ? "進入區間測速" : "Average speed check") + (limit <= 0 ? "" : (chinese ? "，速限 " : ", limit ") + limit);
    }

    static String average(int average, int limit, boolean chinese) {
        return chinese ? "平均時速 " + average + "，超過速限 " + (average - limit) : "Average speed " + average + ", " + (average - limit) + " over the limit";
    }

    static String left(int average, boolean chinese) {
        return (chinese ? "區間測速終點" : "End of average speed check") + (average < 0 ? "" : (chinese ? "，平均時速 " : ", average ") + average);
    }

    static String passed(boolean chinese) { return chinese ? "通過" : "Passed"; }
}
