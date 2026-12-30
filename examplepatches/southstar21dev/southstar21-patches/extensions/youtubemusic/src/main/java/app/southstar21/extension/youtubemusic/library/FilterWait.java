package app.southstar21.extension.youtubemusic.library;

/** How long the Library stays out of sight for the remembered filter: never longer than a moment. */
final class FilterWait {
    /** The longest, whatever happens: a slow connection, or a tap that doesn't take, shows it as before. */
    static final long MAX_MS = 1200;
    /** How long YouTube Music takes to fade the old list out once the filter's chip shows as chosen. */
    static final long FADE_MS = 300;

    private FilterWait() {
    }

    /**
     * Whether the Library shows again.
     *
     * @param coveredAt when it was hidden
     * @param filteredAt when the filter's chip showed as chosen, or 0 if it hasn't
     * @param waiting   the filter is still being put on, or its list fading in (not given up, and on the Library's page)
     */
    static boolean over(long coveredAt, long now, long filteredAt, boolean waiting) {
        return !waiting || filteredAt > 0 && now - filteredAt >= FADE_MS || now < coveredAt || now - coveredAt >= MAX_MS;
    }
}
