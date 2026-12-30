package app.template.extension.fotmob;

import android.app.Activity;
import android.content.Context;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;

import app.template.extension.hevalcontrols.HevalSettings;
import app.template.extension.hevalcontrols.MatchText;

/**
 * "Copy match details" (2026-12-24): an entry in the menu of a long pressed match and in the overflow menu of the
 * match page. It reads the app's Match when it is tapped, so the page copies the current score. A score that
 * Spoiler-free hides in that place is not copied.
 */
@SuppressWarnings("unused")
public final class CopyMatch {
    static final String FEATURE_ID = "fotmob.copy_match";
    static final String TITLE = "Copy match details";
    /** FotMob's own prefix (FotMobDataLocation.getUrlForMatchOnWeb adds only the time zone after the id). */
    static final String MATCH_URL = "https://www.fotmob.com/match/";

    /** Outside FotMob's own 0x7f...... ids, next to Spoiler-free's item, and after it. */
    private static final int ITEM_ID = 0x7e5f0002;
    private static final int ITEM_ORDER = 1001;

    static final String MATCH = "com.fotmob.models.Match";
    static final String MATCH_PAGE = "com.fotmob.android.feature.match.ui.MatchActivity";

    /** The statuses without a score: FotMob's own rule for a match that has started (Match.i in 245). */
    static final Set<String> WITHOUT_SCORE = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "NotStarted", "Postponed", "Cancelled", "ToBeFinished", "KickOffDelayed")));

    private interface Source {
        Object match() throws Exception;
    }

    private CopyMatch() {
    }

    /** First thing in the builder of the match rows' context menu, which shows nothing without an activity and a match. */
    public static void addRowItem(Object activity, Menu menu, Object view, final Object match) {
        if (!(activity instanceof Context) || menu == null || match == null) return;
        add((Context) activity, menu, true, new Source() {
            @Override
            public Object match() {
                return match;
            }
        });
    }

    /** First thing in the match page's menu builder; {@code builder} holds the page in a field. */
    public static void addPageItem(Object builder, Menu menu) {
        if (builder == null || menu == null) return;
        try {
            if (!HevalSettings.isEnabled(FEATURE_ID)) return;
            final Activity page = (Activity) only(builder.getClass(), MATCH_PAGE).get(builder);
            if (page == null) return;
            add(page, menu, false, new Source() {
                @Override
                public Object match() throws Exception {
                    return only(page.getClass(), MATCH).get(page);
                }
            });
        } catch (Throwable failure) {
            HevalSettings.reportFailure(FEATURE_ID, failure);
        }
    }

    private static void add(final Context context, Menu menu, final boolean inList, final Source source) {
        try {
            if (!HevalSettings.isEnabled(FEATURE_ID)) return;
            menu.removeItem(ITEM_ID);
            MenuItem item = menu.add(Menu.NONE, ITEM_ID, ITEM_ORDER, TITLE);
            item.setOnMenuItemClickListener(new MenuItem.OnMenuItemClickListener() {
                @Override
                public boolean onMenuItemClick(MenuItem clicked) {
                    try {
                        if (!copy(context, source.match(), inList)) {
                            Toast.makeText(context, "The match details are not loaded yet", Toast.LENGTH_SHORT).show();
                        }
                    } catch (Throwable failure) {
                        HevalSettings.reportFailure(FEATURE_ID, failure);
                    }
                    return true;
                }
            });
        } catch (Throwable failure) {
            HevalSettings.reportFailure(FEATURE_ID, failure);
        }
    }

    private static boolean copy(Context context, Object match, boolean inList) throws Exception {
        if (match == null) return false;
        String status = status(match);
        boolean hidden = inList ? SpoilerFree.hidesScoreInLists(match) : SpoilerFree.hidesScoreOnMatchPage(match);
        String score = score(status, get(match, "Match.homeScore"), get(match, "Match.awayScore"), hidden);
        Object league = get(match, "Match.league");
        Object venue = get(match, "Match.venue");
        Date start = (Date) get(match, "Match.matchDate");
        return MatchText.copy(context, team(get(match, "Match.HomeTeam")), team(get(match, "Match.AwayTeam")), score,
                league == null ? null : (String) FotMobModels.method(league.getClass(), "League.shownName").invoke(league),
                start == null ? 0L : start.getTime(), venue == null ? null : (String) get(venue, "Venue.name"),
                url((String) get(match, "Match.id")));
    }

    static Object get(Object owner, String key) throws Exception {
        return FotMobModels.field(owner.getClass(), key).get(owner);
    }

    static String status(Object match) throws Exception {
        Object status = get(match, "Match.StatusOfMatch");
        return status instanceof Enum ? ((Enum<?>) status).name() : null;
    }

    /** The name FotMob writes in its own shared texts: the full one, with its mark for women's teams. */
    static String team(Object team) throws Exception {
        return team == null ? null : (String) FotMobModels.method(team.getClass(), "Team.shownName", boolean.class, boolean.class)
                .invoke(team, false, true);
    }

    /** "2-1", or null while there is nothing to tell: not started, unknown, or {@code hidden}. */
    static String score(String status, Object home, Object away, boolean hidden) {
        if (hidden || status == null || WITHOUT_SCORE.contains(status)) return null;
        if (!(home instanceof Integer) || !(away instanceof Integer) || (Integer) home < 0 || (Integer) away < 0) return null;
        return home + "-" + away;
    }

    static String url(String id) {
        return id == null || id.trim().isEmpty() ? null : MATCH_URL + id.trim();
    }

    /** The one instance field of {@code type} that {@code owner} declares (the patch checked that there is one). */
    static Field only(Class<?> owner, String type) {
        Field found = null;
        for (Field field : owner.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) || !field.getType().getName().equals(type)) continue;
            if (found != null) throw new IllegalStateException("two fields");
            found = field;
        }
        if (found == null) throw new IllegalStateException("no field");
        found.setAccessible(true);
        return found;
    }
}
