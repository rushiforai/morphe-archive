package app.hushmessenger.extension;

/**
 * The row of stories and notes above the chats (#225). The inbox builds that row in one method, which takes the
 * account's own tile (the Create story tile, carrying your own story and note) as an argument and only adds the tile
 * when it's there. The patch passes that argument through here first, and with Hide Create story on it comes back null,
 * so the row starts with the first friend's story.
 *
 * Only your own story and note (#224) rides the same hook: right after the own tile, the patch asks othersHidden(), and
 * while it answers yes the builder gets empty lists for everyone else's stories and notes and no unread reels tile, so
 * the row keeps only your own tile.
 *
 * Off, Pause, safe mode and every failure hand the tile back as it came and keep everyone else's tiles. Public, since
 * the calls come from Messenger's own inbox classes.
 */
public final class StoryTray {
    static final String KEY = "story_create_tile";
    static final String OTHERS_KEY = "story_others";

    private StoryTray() { }

    /** The account's own tile, or null while Hide Create story is on. */
    public static Object ownTile(Object tile) {
        try {
            if (tile == null || !Settings.enabled(KEY)) return tile;
            return null;
        } catch (Throwable error) {
            Settings.hookFailedPrivately(KEY, "Can't look over the Create story tile", error);
            return tile;
        }
    }

    /** Whether everyone else's stories and notes leave the row: Only your own story and note is on. */
    public static boolean othersHidden() {
        try {
            return Settings.enabled(OTHERS_KEY);
        } catch (Throwable error) {
            Settings.hookFailedPrivately(OTHERS_KEY, "Can't look over the stories row", error);
            return false;
        }
    }
}
