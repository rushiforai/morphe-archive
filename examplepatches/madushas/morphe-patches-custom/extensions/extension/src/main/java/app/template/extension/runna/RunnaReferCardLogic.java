package app.template.extension.runna;

/**
 * Decision logic for the profile-page card hijack.
 *
 * <p>Runna's profile page is React Native. The "Refer a friend" upsell card is
 * a real RN view (a clickable view group with two text views and an icon), so
 * the card can be re-labelled and re-targeted natively instead of being covered
 * by an overlay. This class holds the pure parts of that decision so they can
 * be unit-tested on the JVM without Android classes.
 */
public final class RunnaReferCardLogic {

    /** Accessibility label prefix of the untouched upsell card (RN merges title + subtitle). */
    public static final String CARD_PREFIX = "Refer a friend";

    /** Label prefix we install; the card must stay findable after a re-render. */
    public static final String OWN_PREFIX = "Morphe patches";

    /** Card title we install. */
    public static final String TITLE = "Morphe patches";

    /** Card subtitle we install; matches the wording on the Morphe settings screen. */
    public static final String SUBTITLE = "Premium unlock, tracker debloat and runtime privacy switches.";

    /** Subtitle prefix of the untouched upsell card. */
    public static final String ORIGINAL_SUBTITLE_PREFIX = "Each friend you refer";

    /** Longest press still treated as a tap. */
    public static final long MAX_TAP_MS = 600L;

    private RunnaReferCardLogic() {
    }

    /** True when the view's accessibility label belongs to the upsell card (before or after our edit). */
    public static boolean isTargetCard(CharSequence description) {
        if (description == null) {
            return false;
        }
        String text = description.toString();
        return text.startsWith(CARD_PREFIX) || text.startsWith(OWN_PREFIX);
    }

    /** True when the text view carries the card title (before or after our edit). */
    public static boolean isTitle(CharSequence text) {
        if (text == null) {
            return false;
        }
        String value = text.toString().trim();
        return value.equals(CARD_PREFIX) || value.equals(TITLE);
    }

    /** True when the text view carries the card subtitle (before or after our edit). */
    public static boolean isSubtitle(CharSequence text) {
        if (text == null) {
            return false;
        }
        String value = text.toString().trim();
        return value.startsWith(ORIGINAL_SUBTITLE_PREFIX) || value.equals(SUBTITLE);
    }

    /**
     * True when the gesture is a tap rather than a scroll: the finger stayed
     * within the touch slop and the press was short.
     */
    public static boolean isTap(float dx, float dy, long durationMs, float slopPx) {
        if (durationMs < 0L || durationMs > MAX_TAP_MS) {
            return false;
        }
        return Math.abs(dx) <= slopPx && Math.abs(dy) <= slopPx;
    }

    /**
     * The translation that puts a text view's left edge on a target edge.
     *
     * <p>The value is absolute rather than relative, so applying it repeatedly
     * lands on the same place instead of drifting.
     *
     * @param targetLeft  where the text view's left edge should end up
     * @param layoutLeft  the text view's left edge as laid out, without any translation
     */
    public static float translationFor(float targetLeft, float layoutLeft) {
        return targetLeft - layoutLeft;
    }
}
