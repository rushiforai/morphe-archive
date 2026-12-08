package app.onlynazril.extension.tiktok.feedfilter;

/**
 * What the filter has seen this process, in one line the Tweaks screen can show.
 * <p>
 * A log is the right place for detail and the wrong place for the only answer: the app's own log can
 * be dropped by the platform, `adb` is not always at hand, and "the filter never ran" and "it ran and
 * matched nothing" produce the same empty screen. Read off the settings screen instead, they do not.
 * <p>
 * Only the running process writes here, on the feed's thread, and only the screen reads it.
 */
public final class FeedFilterStats {
    private static volatile String last = "no list seen this run";
    private static volatile int calls;
    private static volatile int dropped;
    /** Pages this process filtered down to nothing, which the app draws as its own error view. */
    private static volatile int emptied;
    /** Every page the page filter judged, so the emptied count has a denominator. */
    private static volatile int pages;

    private FeedFilterStats() {}

    static void record(String line, int removedNow) {
        last = line;
        calls++;
        dropped += removedNow;
    }

    /** Counts one page that no longer has an item to show. */
    static void emptied(int was) {
        emptied++;
        last = "page emptied (" + was + " items filtered)";
    }

    /** Counts one page handed to the page filter, emptied or not. */
    static void page() {
        pages++;
    }

    /** For the Tweaks screen: how much the filter saw, and what it did with the last call. */
    public static String summary() {
        if (calls == 0) return last;
        String tail = emptied == 0 ? "" : ", " + emptied + "/" + pages + " page(s) emptied";
        return calls + " call(s), " + dropped + " dropped" + tail + " \u00b7 " + last;
    }

    /** Whether this run has lost a whole page to the filter, and how many. */
    public static int emptiedPages() {
        return emptied;
    }

    /** Pages the page filter judged this run, emptied or not. */
    public static int judgedPages() {
        return pages;
    }
}
