package app.morphe.extension.yahoofantasy.patches;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.yahoofantasy.settings.Settings;

/**
 * Hides the sports that the settings turn off.
 */
@SuppressWarnings("unused")
public final class HideSportsPatch {
    /**
     * @return If this patch was included during patching.
     */
    public static boolean isPatchIncluded() {
        return false; // Modified during patching.
    }

    private static final Pattern NFL = Pattern.compile("\\b(nfl|football|best ?ball)\\b");
    private static final Pattern NCAAF = Pattern.compile("\\b(ncaaf|cfb|college football)\\b");
    private static final Pattern MLB = Pattern.compile("\\b(mlb|baseball)\\b");
    private static final Pattern NBA = Pattern.compile("\\b(nba|basketball)\\b");
    private static final Pattern NHL = Pattern.compile("\\b(nhl|hockey)\\b");

    /** The return type of a notification's payload getter. */
    private static final String PAYLOAD_CLASS = "com.yahoo.mobile.client.android.fantasyfootball.push.t";

    /**
     * Injection point. Called with the sport tabs of the home screen (All, Football, Basketball ...).
     * Each tab has a name such as "DashboardNbaTab".
     *
     * @return The tabs without those of the hidden sports.
     */
    public static List<Object> filterTabs(List<Object> tabs) {
        try {
            List<Object> result = new ArrayList<>(tabs.size());
            for (Object tab : tabs) {
                String name = tabName(tab);
                if (name != null && isHidden(name)) continue;
                result.add(tab);
            }
            return result.size() == tabs.size() ? tabs : result;
        } catch (Exception ex) {
            Logger.printException(() -> "filterTabs failure", ex);
            return tabs;
        }
    }

    /**
     * Injection point. Called with the games of the "Play Now" section of the home screen:
     * entries such as FantasyBasketball(...), MockDraft(sport=nhl) or DailyFantasy(...).
     * Removes the ones of the hidden sports.
     */
    public static void filterGames(List<Object> games) {
        try {
            games.removeIf(game -> {
                String text = game.toString();
                return isHidden(text) || isHiddenText(text.toLowerCase(Locale.ROOT));
            });
        } catch (Exception ex) {
            Logger.printException(() -> "filterGames failure", ex);
        }
    }

    /**
     * If a name from the app names a hidden sport. Names are tab names such as "DashboardNbaTab",
     * game names such as "FantasyBasketball(caption=...)" or "MockDraft(sport=nhl)", and
     * league keys such as "nba.l.12345".
     */
    public static boolean isHidden(String name) {
        boolean ncaaf = name.contains("Ncaaf") || name.contains("NCAAF") || name.contains("cfb.l.")
                || name.contains("sport=cfb") || (name.contains("College") && name.contains("Football"));
        boolean college = ncaaf || name.contains("College");
        if (Settings.HIDE_NCAAF.get() && ncaaf) {
            return true;
        }
        if (Settings.HIDE_NFL.get() && !college && (name.contains("Nfl") || name.contains("nfl.l.")
                || name.contains("sport=nfl") || name.contains("FantasyFootball")
                || name.contains("ProFootball") || name.contains("SurvivalFootball")
                || name.toLowerCase(Locale.ROOT).contains("bestball"))) {
            return true;
        }
        if (Settings.HIDE_MLB.get() && (name.contains("Mlb") || name.contains("mlb.l.")
                || name.contains("Baseball") || name.contains("sport=mlb"))) {
            return true;
        }
        if (Settings.HIDE_NBA.get() && (name.contains("Nba") || name.contains("nba.l.")
                || name.contains("sport=nba") || name.contains("FantasyBasketball"))) {
            return true;
        }
        return Settings.HIDE_NHL.get() && (name.contains("Nhl") || name.contains("nhl.l.")
                || name.contains("Hockey") || name.contains("sport=nhl"));
    }

    /**
     * Injection point. Called with the games of the Games tab's sections, before they are shown.
     * Removes those of hidden sports. Their text names the sport ("NCAAF Daily Draw").
     */
    public static void filterGameSection(List<Object> games) {
        removeHidden(games);
    }

    /**
     * Injection point. Called with an immutable list of the app: the games of the Scores tab, whose
     * text names their league ("NBA"), or the articles of the home screen's news carousel.
     *
     * @return The list without the items of hidden sports.
     */
    public static Object filterPersistentList(Object games) {
        try {
            if (!(games instanceof List)) return games;
            List<Object> result = new ArrayList<>((List<Object>) games);
            if (!removeHidden(result)) return games;
            // Back to the app's immutable list type: kotlinx.collections.immutable.ExtensionsKt.toPersistentList.
            Class<?> persistent = Class.forName("kotlinx.collections.immutable.a", true, games.getClass().getClassLoader());
            return persistent.getMethod("e", Iterable.class).invoke(null, result);
        } catch (Exception ex) {
            Logger.printException(() -> "filterPersistentList failure", ex);
            return games;
        }
    }

    /**
     * Injection point. Called with the items of a News section. Their text has the title, the
     * category and the description.
     *
     * @return The items without those about hidden sports.
     */
    public static List<Object> filterNews(List<Object> items) {
        try {
            List<Object> result = new ArrayList<>(items);
            return removeHidden(result) ? result : items;
        } catch (Exception ex) {
            Logger.printException(() -> "filterNews failure", ex);
            return items;
        }
    }

    /**
     * Injection point. Called with the banners at the top of the Games tab.
     *
     * @return The banners without those about hidden sports.
     */
    public static List<Object> filterBanners(List<Object> banners) {
        List<Object> result = new ArrayList<>(banners);
        removeHidden(result);
        return result;
    }

    private static boolean removeHidden(List<Object> items) {
        try {
            return items.removeIf(item -> item != null
                    && isHiddenText(item.toString().toLowerCase(Locale.ROOT)));
        } catch (Exception ex) {
            Logger.printException(() -> "removeHidden failure", ex);
            return false;
        }
    }

    /**
     * Injection point. Called with each push notification before it is shown.
     *
     * @return If it is about a hidden sport, and is dropped.
     */
    public static boolean hideNotification(Object notification) {
        try {
            String text = payloadText(notification);
            if (text == null) return false;
            return isHiddenText(text.toLowerCase(Locale.ROOT));
        } catch (Exception ex) {
            Logger.printException(() -> "hideNotification failure", ex);
            return false;
        }
    }

    /**
     * If free text, such as a notification's message and link, names a hidden sport.
     */
    public static boolean isHiddenText(String lowerCase) {
        boolean college = NCAAF.matcher(lowerCase).find();
        return (Settings.HIDE_NCAAF.get() && college)
                || (Settings.HIDE_NFL.get() && !college && NFL.matcher(lowerCase).find())
                || (Settings.HIDE_MLB.get() && MLB.matcher(lowerCase).find())
                || (Settings.HIDE_NBA.get() && NBA.matcher(lowerCase).find())
                || (Settings.HIDE_NHL.get() && NHL.matcher(lowerCase).find());
    }

    /** The text of a notification's payload: the toString of the object its no-argument method returns. */
    private static String payloadText(Object notification) {
        for (Method method : notification.getClass().getMethods()) {
            if (method.getParameterTypes().length != 0 || method.getDeclaringClass() == Object.class) continue;
            if (!method.getReturnType().getName().equals(PAYLOAD_CLASS)) continue;
            try {
                Object payload = method.invoke(notification);
                if (payload != null) return payload.toString();
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    /** The name of a tab: the toString of the object that its no-argument method returns. */
    private static String tabName(Object tab) {
        for (Method method : tab.getClass().getMethods()) {
            if (method.getParameterTypes().length != 0 || method.getDeclaringClass() == Object.class) continue;
            Class<?> type = method.getReturnType();
            if (type.isPrimitive() || type == String.class || type.getName().startsWith("kotlin.")) continue;
            try {
                Object value = method.invoke(tab);
                if (value == null) continue;
                String name = value.toString();
                if (name.endsWith("Tab")) return name;
            } catch (Exception ignored) {
            }
        }
        return null;
    }
}
