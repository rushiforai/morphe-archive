package app.template.extension.fotmob;

import java.util.Collections;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * "Hide match facts cards": one switch per card of the match page's Facts tab (fotmob.hide_facts_*,
 * all off by default). The patch passes each card through one of these right after the tab builder
 * reads it from its holder (or, for the insights and the referee, where the builder's two sources of
 * that card meet). While a card's switch is on, an object card becomes null (the builder null-checks
 * it, or hands it to its "add all if not null" list helper) and a list card becomes an empty list.
 * Off, or on any failure, the stock value comes back.
 */
@SuppressWarnings("unused")
public final class MatchFactsCards {
    static final String HIGHLIGHTS = "fotmob.hide_facts_highlights";
    static final String STORIES = "fotmob.hide_facts_stories";
    static final String INSIGHTS = "fotmob.hide_facts_insights";
    static final String PLAYER_OF_THE_MATCH = "fotmob.hide_facts_player_of_the_match";
    static final String PREVIEW_ARTICLES = "fotmob.hide_facts_preview_articles";
    static final String REVIEW_ARTICLE = "fotmob.hide_facts_review_article";
    static final String POLL = "fotmob.hide_facts_poll";
    static final String STADIUM = "fotmob.hide_facts_stadium";
    static final String REFEREE = "fotmob.hide_facts_referee";
    static final String TV = "fotmob.hide_facts_tv";
    static final String RELATED_NEWS = "fotmob.hide_facts_related_news";

    private MatchFactsCards() {
    }

    /** [card] unless it is set and [hidden]: then null. */
    static Object card(Object card, boolean hidden) {
        return card != null && hidden ? null : card;
    }

    /** [list] unless it is set and [hidden]: then an empty list. */
    static Object list(Object list, boolean hidden) {
        return list != null && hidden ? Collections.emptyList() : list;
    }

    private static boolean on(String feature) {
        try {
            return HevalSettings.isEnabled(feature);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static Object highlights(Object card) {
        return card(card, card != null && on(HIGHLIGHTS));
    }

    public static Object stories(Object card) {
        return card(card, card != null && on(STORIES));
    }

    public static Object insights(Object list) {
        return list(list, list != null && on(INSIGHTS));
    }

    public static Object playerOfTheMatch(Object card) {
        return card(card, card != null && on(PLAYER_OF_THE_MATCH));
    }

    public static Object previewArticles(Object list) {
        return list(list, list != null && on(PREVIEW_ARTICLES));
    }

    public static Object reviewArticle(Object card) {
        return card(card, card != null && on(REVIEW_ARTICLE));
    }

    public static Object poll(Object card) {
        return card(card, card != null && on(POLL));
    }

    /** The stadium and weather card is FotMob's own List type, so it can only become null (never empty). */
    public static Object stadium(Object card) {
        return card(card, card != null && on(STADIUM));
    }

    public static Object referee(Object card) {
        return card(card, card != null && on(REFEREE));
    }

    public static Object tv(Object card) {
        return card(card, card != null && on(TV));
    }

    public static Object relatedNews(Object list) {
        return list(list, list != null && on(RELATED_NEWS));
    }
}
