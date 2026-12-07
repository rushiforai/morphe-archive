package app.morphe.extension.yahoofantasy.patches;

import android.util.Base64;

import org.json.JSONObject;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.yahoofantasy.settings.Settings;

/**
 * Remembers the filters of the Players tab (status, stats and position) for each sport, and starts
 * the tab with them instead of the app's defaults. Works with both the redesigned tab and the
 * classic players list.
 */
@SuppressWarnings({"unused", "unchecked", "rawtypes"})
public final class PlayersFiltersPatch {
    /**
     * @return If this patch was included during patching.
     */
    public static boolean isPatchIncluded() {
        return false; // Modified during patching.
    }

    private static final String PACKAGE = "com.yahoo.mobile.client.android.fantasyfootball.";
    private static final String LEAGUE_SETTINGS = PACKAGE + "data.model.LeagueSettings";
    private static final String STATUS_FILTER = PACKAGE + "data.StatusFilter";
    private static final String DISPLAY_STAT_FILTER = PACKAGE + "data.DisplayStatFilter";
    private static final String PLAYER_FILTER = PACKAGE + "draft.models.PlayerFilter";
    private static final String STAT_FILTER = PACKAGE + "ui.StatFilter";
    /** A stat filter that is only a StatFilter, such as "Last 14 Days (average)". */
    private static final String SIMPLE_STAT_FILTER = PACKAGE + "data.FilterSearchDefaultStatFilter";

    private static final String ALL_AVAILABLE = "ALL_AVAILABLE";
    private static final String WATCHLIST = "WATCHLIST";

    // The order of the names in classicDefaultFlags.
    private static final int FLAG_STATUS = 0;
    private static final int FLAG_POSITION = 2;
    private static final int FLAG_STAT = 3;

    private static final String KEY_STATUS = "status";
    private static final String KEY_STAT = "stat";
    private static final String KEY_POSITION = "position";

    /**
     * Injection point. Called with the app's default status filter, such as "All available players".
     */
    public static Object defaultStatus(Object status, Object leagueSettings) {
        try {
            String name = remembered(leagueSettings, KEY_STATUS);
            if (name == null) return status;
            return Enum.valueOf(((Enum) status).getDeclaringClass(), name);
        } catch (Exception ex) {
            // A filter saved by another app version can fail to load: use the default.
            Logger.printDebug(() -> "defaultStatus: " + ex);
            return status;
        }
    }

    /**
     * Injection point. Called with the app's default stats filter, such as "Remaining Games (proj)".
     */
    public static Object defaultStatFilter(Object statFilter, Object leagueSettings) {
        try {
            String name = remembered(leagueSettings, KEY_STAT);
            if (name == null) return statFilter;
            ClassLoader loader = statFilter.getClass().getClassLoader();
            Class enumClass = Class.forName(STAT_FILTER, true, loader);
            return Class.forName(SIMPLE_STAT_FILTER, true, loader)
                    .getConstructor(enumClass)
                    .newInstance(Enum.valueOf(enumClass, name));
        } catch (Exception ex) {
            // A filter saved by another app version can fail to load: use the default.
            Logger.printDebug(() -> "defaultStatFilter: " + ex);
            return statFilter;
        }
    }

    /**
     * Injection point. Called with the app's default position filter, such as "All".
     */
    public static Object defaultPosition(Object position, Object leagueSettings) {
        try {
            String saved = remembered(leagueSettings, KEY_POSITION);
            if (saved == null) return position;
            try (ObjectInputStream in = new ObjectInputStream(
                    new ByteArrayInputStream(Base64.decode(saved, Base64.NO_WRAP)))) {
                Object restored = in.readObject();
                Class<?> playerFilter = Class.forName(PLAYER_FILTER, false, position.getClass().getClassLoader());
                return playerFilter.isInstance(restored) ? restored : position;
            }
        } catch (Exception ex) {
            // A filter saved by another app version can fail to load: use the default.
            Logger.printDebug(() -> "defaultPosition: " + ex);
            return position;
        }
    }

    /**
     * Injection point. Called with the filters of the Players tab each time they change.
     *
     * @param filters    The filters: sorting, position, status, team and stats.
     * @param screenData The tab's data, with the league settings.
     */
    public static void onFiltersChanged(Object filters, Object screenData) {
        try {
            if (filters == null || screenData == null) return;
            remember(fieldOfType(screenData, LEAGUE_SETTINGS), fieldOfType(filters, STATUS_FILTER),
                    fieldOfType(filters, DISPLAY_STAT_FILTER), fieldOfType(filters, PLAYER_FILTER));
        } catch (Exception ex) {
            Logger.printException(() -> "onFiltersChanged failure", ex);
        }
    }

    /**
     * Injection point. Called each time the classic players list loads a page of players, with its
     * current filters.
     */
    public static void onClassicFiltersLoad(Object presenter, Object leagueSettings) {
        try {
            Object status = fieldOfType(presenter, STATUS_FILTER);
            // The watchlist is a list of its own, not a filter to keep.
            if (status instanceof Enum && ((Enum) status).name().equals(WATCHLIST)) status = null;
            remember(leagueSettings, status, fieldOfType(presenter, DISPLAY_STAT_FILTER),
                    fieldOfType(presenter, PLAYER_FILTER));
        } catch (Exception ex) {
            Logger.printException(() -> "onClassicFiltersLoad failure", ex);
        }
    }

    /**
     * Injection point. Called with the classic players list's default stats filter when it opens.
     * Also sets its status filter, unless it opened on another list, such as the watchlist.
     *
     * @return The stats filter to use.
     */
    public static Object classicDefaults(Object statFilter, Object leagueSettings, Object presenter) {
        try {
            Field statusField = instanceField(presenter, STATUS_FILTER);
            Object status = statusField == null ? null : statusField.get(presenter);
            if (status instanceof Enum && ((Enum) status).name().equals(ALL_AVAILABLE)) {
                Object restored = defaultStatus(status, leagueSettings);
                if (restored != status) {
                    statusField.set(presenter, restored);
                    markFiltered(presenter, FLAG_STATUS);
                }
            }
        } catch (Exception ex) {
            Logger.printException(() -> "classicDefaults failure", ex);
        }
        Object restored = defaultStatFilter(statFilter, leagueSettings);
        if (restored != statFilter) markFiltered(presenter, FLAG_STAT);
        return restored;
    }

    /**
     * Injection point. Called with the classic players list's default position filter when it opens.
     */
    public static Object classicDefaultPosition(Object position, Object leagueSettings, Object presenter) {
        Object restored = defaultPosition(position, leagueSettings);
        if (restored != position) markFiltered(presenter, FLAG_POSITION);
        return restored;
    }

    /**
     * The names of the classic players list's flags that say a filter is still the default, for
     * the status, team, position and stats filters, separated by commas. The filter buttons show a
     * filter as applied only when its flag is false.
     */
    private static String classicDefaultFlags() {
        return null; // Modified during patching.
    }

    private static void markFiltered(Object presenter, int flag) {
        try {
            String[] names = classicDefaultFlags().split(",");
            Field field = presenter.getClass().getDeclaredField(names[flag]);
            field.setAccessible(true);
            field.setBoolean(presenter, false);
        } catch (Exception ex) {
            Logger.printException(() -> "markFiltered failure", ex);
        }
    }

    private static void remember(Object leagueSettings, Object status, Object statFilter, Object position)
            throws Exception {
        if (!Settings.REMEMBER_PLAYERS_FILTERS.get()) return;
        String sport = sport(leagueSettings);
        if (sport == null) return;

        JSONObject sportFilters = new JSONObject();
        if (status instanceof Enum) sportFilters.put(KEY_STATUS, ((Enum) status).name());

        // Filters for a single week of football are not kept: next week they would be stale.
        if (statFilter != null && statFilter.getClass().getName().equals(SIMPLE_STAT_FILTER)) {
            Object stat = fieldOfType(statFilter, STAT_FILTER);
            if (stat instanceof Enum) sportFilters.put(KEY_STAT, ((Enum) stat).name());
        }

        if (position instanceof Serializable) {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
                out.writeObject(position);
            }
            sportFilters.put(KEY_POSITION, Base64.encodeToString(bytes.toByteArray(), Base64.NO_WRAP));
        }

        JSONObject all = all();
        if (sportFilters.toString().equals(String.valueOf(all.optJSONObject(sport)))) return;
        all.put(sport, sportFilters);
        Settings.PLAYERS_FILTERS.save(all.toString());
    }

    /**
     * Injection point. Called when the filters of the filter sheet are applied, or reset when
     * pending is null. A reset goes back to the app's defaults, so the sport's filters are forgotten.
     */
    public static void onFiltersSet(Object screenData, Object pending) {
        try {
            // The app calls this again without arguments when it resumes after waiting.
            if (screenData == null || pending != null) return;
            String sport = sport(fieldOfType(screenData, LEAGUE_SETTINGS));
            if (sport == null) return;
            JSONObject all = all();
            if (all.remove(sport) != null) Settings.PLAYERS_FILTERS.save(all.toString());
        } catch (Exception ex) {
            Logger.printException(() -> "onFiltersSet failure", ex);
        }
    }

    private static String remembered(Object leagueSettings, String key) throws Exception {
        if (!Settings.REMEMBER_PLAYERS_FILTERS.get()) return null;
        String sport = sport(leagueSettings);
        if (sport == null) return null;
        JSONObject sportFilters = all().optJSONObject(sport);
        return sportFilters == null ? null : sportFilters.optString(key, null);
    }

    private static JSONObject all() {
        try {
            return new JSONObject(Settings.PLAYERS_FILTERS.get());
        } catch (Exception ex) {
            return new JSONObject();
        }
    }

    private static String sport(Object leagueSettings) throws Exception {
        if (leagueSettings == null) return null;
        Object sport = leagueSettings.getClass().getMethod("getSport").invoke(leagueSettings);
        return sport == null ? null : sport.toString();
    }

    /** The value of the object's first instance field whose type is, or extends, the named class. */
    private static Object fieldOfType(Object object, String className) throws Exception {
        Field field = instanceField(object, className);
        return field == null ? null : field.get(object);
    }

    /** The object's first instance field whose type is, or extends, the named class. */
    private static Field instanceField(Object object, String className) throws Exception {
        Class<?> type = Class.forName(className, false, object.getClass().getClassLoader());
        for (Class<?> c = object.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field field : c.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || !type.isAssignableFrom(field.getType())) continue;
                field.setAccessible(true);
                return field;
            }
        }
        return null;
    }
}
