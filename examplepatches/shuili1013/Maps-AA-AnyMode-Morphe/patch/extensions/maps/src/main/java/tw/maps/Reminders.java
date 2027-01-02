package tw.maps;

/** How often it is said that one is too fast, and when. No Android in here. */
final class Reminders {
    /** After anything said before the first, and between two of them. */
    private final long before, between;
    private int said;
    private long last;

    Reminders(long before, long between) {
        this.before = before; this.between = between;
    }

    /** Asked again and again: whether to say it now, [times] in all until no longer [tooFast]. [spoken] is when anything was said last. */
    boolean due(boolean tooFast, int times, long spoken, long now) {
        if (!tooFast) {
            said = 0;
            return false;
        }
        if (said >= times || now - spoken < (said == 0 ? before : between) || said > 0 && now - last < between) return false;
        said++;
        last = now;
        return true;
    }
}
