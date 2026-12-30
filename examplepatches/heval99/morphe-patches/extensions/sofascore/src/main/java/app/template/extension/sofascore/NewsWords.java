package app.template.extension.sofascore;

import app.template.extension.hevalcontrols.HevalSettings;
import app.template.extension.hevalcontrols.NameRules;

/**
 * "Hide news with chosen words" (Patch settings list {@link #FEATURE_ID}, empty by default, 2026-12-27): a post whose
 * headline or text has one of the user's words gets no card.
 */
@SuppressWarnings("unused")
public final class NewsWords {
    static final String FEATURE_ID = "sofascore.hide_news_words";

    private NewsWords() {
    }

    /** Rewritten by the patch: the headline of a post, null when it has none. (A unit test's post is its headline.) */
    static String headline(Object post) {
        return post instanceof String ? (String) post : null;
    }

    /** Rewritten by the patch: the text of a post. A spotlight card shows this and may have no headline. (A unit test's is a builder.) */
    static String text(Object post) {
        return post instanceof StringBuilder ? post.toString() : null;
    }

    /**
     * Patched into the builder of the news cards: true leaves the post out. The builder is also resumed with a null post
     * while it waits for a card's own request; that post was let through already.
     */
    public static boolean hidden(Object post) {
        try {
            return post != null && !HevalSettings.getHidden(FEATURE_ID).isEmpty() && (hides(headline(post)) || hides(text(post)));
        } catch (Throwable failure) {
            HevalSettings.reportFailure(FEATURE_ID, failure);
            return false;
        }
    }

    static boolean hides(String words) {
        return NameRules.matches(FEATURE_ID, words);
    }
}
