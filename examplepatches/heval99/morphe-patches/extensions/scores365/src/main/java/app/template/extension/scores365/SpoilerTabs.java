package app.template.extension.scores365;

import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

/**
 * The match page of a match Spoiler-free mode hides (switch {@link SpoilerFree#SURFACE_MATCH_HEADER}).
 *
 * <ul>
 *   <li>The tabs that show how the match goes ({@link #TABS}) are dropped before the page builds its pager, as if
 *       the match had no such tab; an empty group gets no page and a link to a dropped tab does nothing.</li>
 *   <li>Details shows its pre-match cards, without news, league position, player cards and winning chances.</li>
 *   <li>The live tracker stays closed.</li>
 *   <li>{@link #signature} makes the app's own "did the tabs change" check see a mark or full time, so its next
 *       update rebuilds the tabs; {@link #refreshPage} runs that update right after the eye is tapped.</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class SpoilerTabs {
    /** The app's tab enum names that give a match away. Details, head to head, odds, props and trends stay. */
    static final Set<String> TABS = new HashSet<>(Arrays.asList(
            "LINEUPS", "PLAYER_STATISTICS", "STATISTICS", "STANDINGS", "PLAY_BY_PLAY", "POINT_BY_POINT",
            "HIGHLIGHTS", "NEWS", "BUZZ", "SENDBIRD"));

    /** Any number that is unlikely to match what the app's own flags hash to. */
    private static final int HIDDEN_SIGNATURE = 0x5F01EE;

    private SpoilerTabs() {
    }

    /** Whether the page of {@code game} (a GameObj) hides its score right now. */
    public static boolean hides(Object game) {
        return SpoilerFree.isSurfaceOn(SpoilerFree.SURFACE_MATCH_HEADER) && SpoilerFree.hidesGame(game);
    }

    static boolean isSpoiler(Object tab) {
        return tab instanceof Enum && TABS.contains(((Enum<?>) tab).name());
    }

    /** Removes the tabs that show the score from every group in place. */
    static void drop(Map<?, ?> groups, MatchTabs.Reader<Enum<?>> tabOf) {
        for (Object group : groups.values()) {
            if (!(group instanceof Collection)) continue;
            for (Iterator<?> tabs = ((Collection<?>) group).iterator(); tabs.hasNext(); ) {
                if (isSpoiler(tabOf.of(tabs.next()))) tabs.remove();
            }
        }
    }

    /** Patched into the match page's tab list builder, once every group is filled. */
    public static void filter(Map<?, ?> groups, Object game) {
        try {
            if (groups == null || !hides(game)) return;
            drop(groups, new MatchTabs.Reader<Enum<?>>() {
                @Override
                public Enum<?> of(Object owner) {
                    return tabOf(owner);
                }
            });
        } catch (Throwable failure) {
            report("tabs", failure);
        }
    }

    /** Patched into the method that moves the page to a tab another card links to: true for a dropped tab. */
    public static boolean refusesLink(Object activity, Enum<?> tab) {
        try {
            return isSpoiler(tab) && hides(SpoilerFree.gameOf(activity));
        } catch (Throwable failure) {
            report("tabLink", failure);
            return false;
        }
    }

    /** Patched into GameObj.availabilitySignature(): added to what the page compares to see that its tabs changed. */
    public static int signature(Object game) {
        return hides(game) ? HIDDEN_SIGNATURE : 0;
    }

    /** Patched into the Details list builder: a hidden match gets the cards of a match that has not started. */
    public static boolean detailsNotStarted(boolean notStarted, Object game) {
        return notStarted || hides(game);
    }

    /** Patched into the Details list builder's reads of the winning chances: null leaves the card out. */
    public static Object insights(Object game, Object stock) {
        return stock != null && hides(game) ? null : stock;
    }

    /** Runs the match page's own update for {@code game}. Empty here; the patch writes the call (R8 renames it). */
    static void refreshPage(Object activity, Object game) {
    }

    /** The tab of a group's entry. Empty here; the patch writes the field read (R8 renames both). */
    static Enum<?> tabOf(Object entry) {
        return null;
    }

    private static void report(String site, Throwable failure) {
        SpoilerFailures.report(site, SpoilerFree.SURFACE_FEATURES[SpoilerFree.SURFACE_MATCH_HEADER], failure);
    }
}
