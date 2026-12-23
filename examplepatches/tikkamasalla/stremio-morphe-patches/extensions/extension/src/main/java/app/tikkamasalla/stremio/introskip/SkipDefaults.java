package app.tikkamasalla.stremio.introskip;

/**
 * What "Skip credits" and "Skip previews" are when the viewer never chose (CR-20, the owner's
 * decision of 2026-12-11): credits skip by themselves and previews are skipped too. A choice the
 * viewer stored is never changed here. Pure, no Android, so the defaults can be tested off the box.
 */
public final class SkipDefaults {
    private SkipDefaults() {
    }

    /** The stored values of "Skip credits"; the same words as IntroSkipPrefs.CREDITS_AUTO / _BUTTON / _OFF. */
    public static final String AUTO = "auto", BUTTON = "button", OFF = "off";
    /** "Skip credits" when nothing is stored. */
    public static final String CREDITS = AUTO;
    /** "Skip previews" when nothing is stored. */
    public static final boolean PREVIEWS = true;

    /**
     * The credits mode for the stored value; null = never set. A stored "button" or "off" stays what
     * it is, and a stored value this version does not know stays the button, as before CR-20.
     */
    public static String creditsMode(String stored) {
        if (stored == null) return CREDITS;
        if (AUTO.equals(stored)) return AUTO;
        if (OFF.equals(stored)) return OFF;
        return BUTTON;
    }
}
