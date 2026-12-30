package app.template.extension.sofascore;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * Filter of the competition page's Details cards ("Hide competition cards"), by enum constant name.
 * The page builds a list of card constants per sport and turns it into views in one method; the list
 * passes through here first. The header, the footer and unknown cards are never dropped.
 */
@SuppressWarnings("unused")
public final class CompetitionCards {

    /** Each switch is {@code PREFIX + CARDS[i][0]}. */
    static final String PREFIX = "sofascore.hide_competition_card_";

    /**
     * A key, then the card names it drops (the patch lists the same ones and registers a switch only
     * when the app's enum still has one of its names). A renamed card is simply kept.
     */
    static final String[][] CARDS = {
        {"player_of_the_season", "PLAYER_OF_THE_SEASON", "PLAYER_OF_THE_SEASON_RACE"},
        {"team_of_the_week", "TOTW"},
        {"top_performances", "TOP_PERFORMANCES", "TOP_WEEKLY_PERFORMERS"},
        {"player_updates", "PLAYER_UPDATES", "LATEST_PLAYER_UPDATES"},
        {"popular_players", "POPULAR_PLAYERS"},
        {"featured_match", "FEATURED_EVENT"},
        {"previous_winners", "PREVIOUS_WINNERS"},
        {"goat_vote", "GOAT_VOTE"},
        {"contributors", "CROWDSOURCING_CREATED_BY", "EDITOR_COVERAGE_NEEDED"},
    };

    private CompetitionCards() { }

    /** The card names whose switch is on (an empty set when none is). Pure apart from {@code on}. */
    static Set<String> hidden(MatchTab.Check on) {
        Set<String> names = new HashSet<>();
        for (String[] card : CARDS) {
            if (!on.test(card[0])) continue;
            for (int i = 1; i < card.length; i++) names.add(card[i]);
        }
        return names;
    }

    /** The cards without the hidden ones; the input list itself when none is dropped (never changed). Pure. */
    static List<Object> without(List<Object> cards, Set<String> hidden) {
        if (cards == null || hidden.isEmpty()) return cards;
        List<Object> kept = new ArrayList<>(cards.size());
        for (Object card : cards) {
            if (!(card instanceof Enum) || !hidden.contains(((Enum<?>) card).name())) kept.add(card);
        }
        return kept.size() == cards.size() ? cards : kept;
    }

    /**
     * Patched into the start of the competition page's card builder. Read each time the page builds
     * its cards, so an open page follows a changed switch at its next refresh. Stock on any failure.
     */
    public static List<Object> filter(List<Object> cards) {
        String[] owner = {PREFIX + CARDS[0][0]};
        try {
            return without(cards, hidden(card -> {
                owner[0] = PREFIX + card;
                return HevalSettings.isEnabled(PREFIX + card);
            }));
        } catch (Throwable failure) {
            HevalSettings.reportFailure(owner[0], failure);
            return cards;
        }
    }
}
