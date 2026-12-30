package app.template.extension.flashscore;

import java.util.ArrayList;
import java.util.List;

import app.template.extension.hevalcontrols.HevalSettings;
import app.template.extension.hevalcontrols.NameRules;

/**
 * "Hide news with chosen words" (Patch settings list {@link #FEATURE_ID}, empty by default, 2026-12-27): leaves out the
 * articles whose headline has one of the user's words.
 */
@SuppressWarnings("unused")
public final class NewsWords {
    static final String FEATURE_ID = "flashscore.hide_news_words";

    private NewsWords() {
    }

    /** Rewritten by the patch: the title of an article of any of the app's lists. {@code scratch} is a register for it. (A unit test's article is its title.) */
    static String title(Object article, int scratch) {
        return article instanceof String ? (String) article : null;
    }

    /**
     * Patched into every place where the app is done collecting articles: the same list without the hidden ones, as a new
     * ArrayList. The app's own list is never changed, and it is what comes back when nothing is hidden.
     */
    public static List<Object> keep(List<Object> articles) {
        try {
            if (articles == null || articles.isEmpty() || HevalSettings.getHidden(FEATURE_ID).isEmpty()) return articles;
            List<Object> kept = new ArrayList<>(articles.size());
            for (Object article : articles) if (article == null || !hides(title(article, 0))) kept.add(article);
            return kept.size() == articles.size() ? articles : kept;
        } catch (Throwable failure) {
            HevalSettings.reportFailure(FEATURE_ID, failure);
            return articles;
        }
    }

    static boolean hides(String title) {
        return NameRules.matches(FEATURE_ID, title);
    }
}
