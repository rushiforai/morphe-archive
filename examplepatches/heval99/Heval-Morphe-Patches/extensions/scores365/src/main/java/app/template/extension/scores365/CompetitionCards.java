package app.template.extension.scores365;

import java.util.Iterator;
import java.util.Map;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * "Hide competition cards": the competition page collects its Details cards in a map (order to card)
 * and turns them into rows; the map passes through {@link #hide} first. Cards are told apart by the
 * app's card type enum names. The competition's own details card has no switch and the outright odds
 * card belongs to the app's betting setting. Any failure keeps every card that is left.
 */
@SuppressWarnings("unused")
public final class CompetitionCards {
    static final String PREFIX = "scores365.hide_competition_card_";

    /** A switch key and the card type it hides. */
    static final String[][] CARDS = {
        {"featured_match", "FeaturedMatch"},
        {"top_players", "TopPlayers"},
        {"top_teams", "TopTeams"},
        {"transfers", "LatestTransfers"},
        {"team_of_the_week", "TeamOfTheWeek"},
        {"newcomers", "Newcomers"},
        {"videos", "Videos"},
        {"news", "NewsPreview"},
        {"standings", "StandingsPreview"},
    };

    private CompetitionCards() {
    }

    static boolean hides(Enum<?> type, MatchTabs.Check check) {
        if (type == null) return false;
        for (String[] card : CARDS) {
            if (card[1].equals(type.name())) return check.on(PREFIX + card[0]);
        }
        return false;
    }

    static void hide(Map<?, ?> cards, MatchTabs.Reader<Enum<?>> typeOf, MatchTabs.Check check) {
        for (Iterator<?> entries = cards.values().iterator(); entries.hasNext(); ) {
            if (hides(typeOf.of(entries.next()), check)) entries.remove();
        }
    }

    /** Patched into the competition page's row builder, once the map holds every card. */
    public static void hide(Map<?, ?> cards) {
        try {
            hide(cards, new MatchTabs.Reader<Enum<?>>() {
                @Override
                public Enum<?> of(Object owner) {
                    return typeOf(owner);
                }
            }, new MatchTabs.Check() {
                @Override
                public boolean on(String id) {
                    return HevalSettings.isEnabled(id);
                }
            });
        } catch (Throwable failure) {
            HevalSettings.reportFailure(PREFIX + CARDS[0][0], failure);
        }
    }

    /** The type of a card. Empty here; the patch writes the call (R8 renames the card interface). */
    static Enum<?> typeOf(Object card) {
        return null;
    }
}
