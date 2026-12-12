package app.morphe.extension.syncforreddit.ui.sort;

import androidx.annotation.Nullable;

import java.util.Locale;

/**
 * Names the sort a thread's comments are in, the way Sync's own sort sheet names them.
 *
 * <p><b>Reddit already applies the suggested sort.</b> A post carries {@code suggested_sort},
 * which is its own where a moderator set one and its subreddit's otherwise -- measured on a
 * device, every ordinary post in r/AmItheAsshole carried the {@code top} its subreddit asks for,
 * while its two pinned posts carried their own {@code new}. With the reader's sort on
 * <i>Suggested</i>, Sync asks for no sort at all and Reddit sorts by that. So what is wrong is
 * only what Sync shows:
 *
 * <ul>
 *   <li>The toolbar wrote Reddit's raw value, {@code new} or {@code confidence} in lower case,
 *       and where nothing was suggested it said <i>Top</i>, which Reddit never applies by
 *       default.</li>
 *   <li>The sort sheet put <i>(suggested)</i> on whichever sort was selected rather than on the
 *       one suggested, so a reader who picked Best on a post suggesting New was shown
 *       <i>Best (suggested)</i>. And a post suggesting {@code confidence} had nothing selected,
 *       because the sheet calls that sort {@code best}.</li>
 * </ul>
 *
 * <p>Where nothing is suggested the comments come in Reddit's default, which is Best unless the
 * account has chosen otherwise on the website.
 *
 * @noinspection unused
 */
public final class CommentSorts {
    private static final String SUGGESTED = "suggested";

    /** What Reddit sorts by when neither the post nor the subreddit says. */
    private static final String DEFAULT = "best";

    private CommentSorts() {}

    /**
     * @param sort      The reader's own sort, which may be "suggested".
     * @param suggested What the post suggests, which may be nothing.
     * @return What the toolbar says the comments are sorted by.
     */
    public static String label(@Nullable String sort, @Nullable String suggested) {
        return nameOf(inEffect(sort, suggested));
    }

    /**
     * @return The sort as the sheet compares it: lower case, with Reddit's {@code confidence}
     *         called {@code best} as the sheet calls it, or null for nothing.
     */
    @Nullable
    public static String sheetKey(@Nullable String sort) {
        if (isNothing(sort)) {
            return null;
        }
        String key = sort.trim().toLowerCase(Locale.ROOT);
        switch (key) {
            case "confidence":
                return "best";
            case "q&a":
                return "qa";
            default:
                return key;
        }
    }

    /**
     * The sort the reader picked in the sheet. The sheet hands back the words of the entry as the
     * sort, so the one carrying " (suggested) " asked Reddit for a sort called "new (suggested)",
     * which it does not know, and the comments stayed in whatever order they were in. That was
     * Sync's own, and rare while the words sat on the selected entry, which nobody picks again.
     */
    @Nullable
    public static String chosen(@Nullable String words) {
        if (words == null) {
            return null;
        }
        String said = words.trim();
        int suffix = said.toLowerCase(Locale.ROOT).indexOf("(suggested)");
        return suffix < 0 ? said : said.substring(0, suffix).trim();
    }

    static String inEffect(@Nullable String sort, @Nullable String suggested) {
        if (isNothing(sort) || SUGGESTED.equalsIgnoreCase(sort.trim())) {
            String key = sheetKey(suggested);
            return key == null ? DEFAULT : key;
        }
        String key = sheetKey(sort);
        return key == null ? DEFAULT : key;
    }

    static String nameOf(String key) {
        switch (key) {
            case "best":
                return "Best";
            case "top":
                return "Top";
            case "new":
                return "New";
            case "old":
                return "Old";
            case "controversial":
                return "Controversial";
            case "qa":
                return "Q&A";
            case "live":
                return "Live";
            case "random":
                return "Random";
            default:
                return key.isEmpty() ? key
                        : key.substring(0, 1).toUpperCase(Locale.ROOT) + key.substring(1);
        }
    }

    /** Reddit answers a subreddit with no suggestion as {@code blank} as well as null. */
    private static boolean isNothing(@Nullable String sort) {
        return sort == null || sort.trim().isEmpty() || "null".equalsIgnoreCase(sort.trim())
                || "blank".equalsIgnoreCase(sort.trim());
    }
}
