package app.noam.extension.geocaching;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeSet;

/**
 * Replaces the app's /mobile/v1/users/statistics call, which only answers Premium members. The same
 * numbers (D/T grid, averages, streaks, found today) are computed from your own finds list, which
 * the app already reads for Basic members through /mobile/v1/users/{code}/finds.
 */
public final class GcUserStats {
    private static final String API = "https://api.groundspeak.com";
    private static final String PKG = "com.groundspeak.geocaching.intro.network.api.stats.";
    private static final int PAGE = 50;

    private static final long FINDS_FRESH_MS = 10 * 60 * 1000;
    private static volatile List<JSONObject> finds;
    private static volatile Map<String, String> foundDates;
    private static volatile long findsAt;

    private GcUserStats() {}

    /** Your finds from the app's own API (callerSpecific.found holds the date), refreshed every 10 minutes. */
    private static synchronized List<JSONObject> finds() throws Exception {
        if (finds != null && System.currentTimeMillis() - findsAt < FINDS_FRESH_MS) return finds;
        Object user = currentUser();
        String reference = (String) field(user, "w");
        String token = (String) user.getClass().getMethod("b").invoke(user);
        if (reference == null || token == null) throw new IllegalStateException("Not signed in");
        List<JSONObject> all = new ArrayList<>();
        Map<String, String> dates = new HashMap<>();
        int total = Integer.MAX_VALUE;
        while (all.size() < total) {
            JSONObject page = new JSONObject(get(API + "/mobile/v1/users/" + reference + "/finds?referenceCode="
                + reference + "&take=" + PAGE + "&skip=" + all.size() + "&sort=recency", token));
            total = page.optInt("total", 0);
            JSONArray data = page.optJSONArray("data");
            if (data == null || data.length() == 0) break;
            for (int i = 0; i < data.length(); i++) {
                JSONObject cache = data.getJSONObject(i);
                all.add(cache);
                JSONObject caller = cache.optJSONObject("callerSpecific");
                String found = caller == null ? "" : caller.optString("found", "");
                if (!found.isEmpty()) dates.put(cache.optString("referenceCode"), found);
            }
        }
        finds = all;
        foundDates = dates;
        findsAt = System.currentTimeMillis();
        Utils.prefs().edit().putString("found_dates", new JSONObject(dates).toString()).apply();
        return all;
    }

    /** When you found this cache (as the app's API dates it), or null; call off the main thread. */
    static String foundDate(String code) {
        try {
            if (GcOfflineListUi.isOnline()) finds();
        } catch (Throwable t) {
            Utils.logError("Finds list unavailable", t);
        }
        // Offline, the finds from the last time the list was read.
        Map<String, String> dates = foundDates;
        if (dates != null) return dates.get(code);
        try {
            String found = new JSONObject(Utils.prefs().getString("found_dates", "{}")).optString(code, "");
            return found.isEmpty() ? null : found;
        } catch (org.json.JSONException e) {
            return null;
        }
    }

    /** A log was posted or deleted: the next lookup reads the finds list again. */
    static void forgetFinds() {
        findsAt = 0;
    }

    /** Your D/T grid (difficulty-major, 9x9), from your finds. */
    static int[] foundGrid() throws Exception {
        int[] grid = new int[81];
        for (JSONObject cache : finds()) {
            double d = cache.optDouble("difficulty", 0), t = cache.optDouble("terrain", 0);
            if (d >= 1 && d <= 5 && t >= 1 && t <= 5) grid[(int) Math.round((d - 1) * 2) * 9 + (int) Math.round((t - 1) * 2)]++;
        }
        return grid;
    }

    /** Called in place of StatsApi.getUserStatistics; resumes the caller with an gla result. */
    public static Object statsAsync(Object continuation) {
        new Thread(() -> {
            Object result;
            try {
                result = Class.forName("gla").getDeclaredConstructor(Object.class).newInstance(buildResponse());
            } catch (Throwable t) {
                Utils.logError("Statistics from finds failed", t);
                result = Utils.offlineFailure();
            }
            try {
                continuation.getClass().getMethod("resumeWith", Object.class).invoke(continuation, result);
            } catch (Throwable t) {
                Utils.logError("Statistics resume failed", t);
            }
        }).start();
        try {
            Class<?> cls = Class.forName("kotlin.coroutines.intrinsics.CoroutineSingletons");
            for (Object c : cls.getEnumConstants()) {
                if (((Enum<?>) c).name().equals("COROUTINE_SUSPENDED")) return c;
            }
        } catch (Throwable t) {
            Utils.logError("COROUTINE_SUSPENDED lookup failed", t);
        }
        return null;
    }

    private static Object buildResponse() throws Exception {
        forgetFinds();
        List<JSONObject> all = finds();
        int[] grid = foundGrid();
        double difficultySum = 0, terrainSum = 0;
        int counted = 0;
        TreeSet<String> days = new TreeSet<>();
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(new Date());
        for (JSONObject cache : all) {
            double d = cache.optDouble("difficulty", 0), t = cache.optDouble("terrain", 0);
            if (d >= 1 && d <= 5 && t >= 1 && t <= 5) {
                difficultySum += d;
                terrainSum += t;
                counted++;
            }
            JSONObject caller = cache.optJSONObject("callerSpecific");
            String found = caller == null ? "" : caller.optString("found", "");
            if (found.length() >= 10) days.add(found.substring(0, 10));
        }

        ArrayList<Integer> counts = new ArrayList<>(81);
        for (int c : grid) counts.add(c);
        Object dt = construct(PKG + "UserStatsResponse$DifficultyTerrainStatistics",
            new Class<?>[]{int.class, float.class, float.class, java.util.List.class},
            7, counted == 0 ? 0f : (float) (difficultySum / counted), counted == 0 ? 0f : (float) (terrainSum / counted), counts);

        String[] longest = longestRun(days);
        String[] current = currentRun(days, today);
        Object streaks = construct(PKG + "UserStatsResponse$StreakStatistics",
            new Class<?>[]{int.class, Class.forName(PKG + "Streak"), Class.forName(PKG + "Streak")},
            3, streak(current), streak(longest));

        Utils.log("Statistics from " + all.size() + " finds, " + days.size() + " caching days");
        return construct(PKG + "UserStatsResponse",
            new Class<?>[]{int.class, dt.getClass(), boolean.class, streaks.getClass(), Class.forName(PKG + "FindHistoryStatistics")},
            15, dt, days.contains(today), streaks, findHistory(all, today));
    }

    /** Total and first find, finds a day, finds by month and recent activity. */
    private static Object findHistory(List<JSONObject> all, String today) throws Exception {
        String weekAgo = shift(today, -6), monthAgo = shift(today, -29);
        java.util.TreeMap<String, Integer> months = new java.util.TreeMap<>();
        List<JSONObject> day = new ArrayList<>(), week = new ArrayList<>(), month = new ArrayList<>();
        String first = null;
        for (JSONObject cache : all) {
            JSONObject caller = cache.optJSONObject("callerSpecific");
            String found = caller == null ? "" : caller.optString("found", "");
            if (found.length() < 10) continue;
            found = found.substring(0, 10);
            if (first == null || found.compareTo(first) < 0) first = found;
            Integer count = months.get(found.substring(0, 7));
            months.put(found.substring(0, 7), count == null ? 1 : count + 1);
            if (found.compareTo(today) >= 0) day.add(cache);
            if (found.compareTo(weekAgo) >= 0) week.add(cache);
            if (found.compareTo(monthAgo) >= 0) month.add(cache);
        }

        ArrayList<Object> byMonth = new ArrayList<>();
        int cumulative = 0;
        for (Map.Entry<String, Integer> entry : months.entrySet()) {
            int count = entry.getValue();
            cumulative += count;
            byMonth.add(construct(PKG + "MonthlyFindCount",
                new Class<?>[]{int.class, int.class, int.class, int.class, int.class, int.class, int.class}, 63,
                Integer.parseInt(entry.getKey().substring(0, 4)), Integer.parseInt(entry.getKey().substring(5)),
                count, 0, count, cumulative));
        }
        Object recent = construct(PKG + "RecentActivityStatistics",
            new Class<?>[]{int.class, int.class, int.class, int.class, Integer.class, Integer.class, Integer.class,
                Integer.class, Integer.class, Integer.class},
            511, day.size(), week.size(), month.size(), mostCommon(day, "typeId"), mostCommon(week, "typeId"),
            mostCommon(month, "typeId"), mostCommon(day, "containerTypeId"), mostCommon(week, "containerTypeId"),
            mostCommon(month, "containerTypeId"));

        float rate = 0;
        if (first != null) {
            SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT);
            long days = Math.round((format.parse(today).getTime() - format.parse(first).getTime()) / 86_400_000d) + 1;
            rate = (float) all.size() / Math.max(1, days);
        }
        return construct(PKG + "FindHistoryStatistics",
            new Class<?>[]{int.class, int.class, String.class, float.class, List.class, recent.getClass()},
            31, all.size(), first, rate, byMonth, recent);
    }

    /** The value of [key] most of the caches share, or null when there are none. */
    private static Integer mostCommon(List<JSONObject> caches, String key) {
        Map<Integer, Integer> counts = new HashMap<>();
        Integer best = null;
        for (JSONObject cache : caches) {
            int value = cache.optInt(key, -1);
            if (value < 0) continue;
            Integer count = counts.get(value);
            counts.put(value, count == null ? 1 : count + 1);
            if (best == null || counts.get(value) > counts.get(best)) best = value;
        }
        return best;
    }

    /** {count, startDay, endDay} of the longest run of consecutive caching days. */
    private static String[] longestRun(TreeSet<String> days) throws Exception {
        String[] best = {"0", null, null};
        String start = null, previous = null;
        int length = 0;
        for (String day : days) {
            if (previous != null && day.equals(nextDay(previous))) {
                length++;
            } else {
                start = day;
                length = 1;
            }
            if (length > Integer.parseInt(best[0])) best = new String[]{String.valueOf(length), start, day};
            previous = day;
        }
        return best;
    }

    /** The run ending today or yesterday; a streak is still alive until a full day is missed. */
    private static String[] currentRun(TreeSet<String> days, String today) throws Exception {
        String end = days.contains(today) ? today : previousDay(today);
        if (!days.contains(end)) return new String[]{"0", null, null};
        String start = end;
        int length = 1;
        while (days.contains(previousDay(start))) {
            start = previousDay(start);
            length++;
        }
        return new String[]{String.valueOf(length), start, end};
    }

    private static Object streak(String[] run) throws Exception {
        return construct(PKG + "Streak", new Class<?>[]{String.class, int.class, int.class, String.class},
            run[1] == null ? null : run[1] + "T00:00:00", 7, Integer.parseInt(run[0]),
            run[2] == null ? null : run[2] + "T00:00:00");
    }

    private static String nextDay(String day) throws Exception {
        return shift(day, 1);
    }

    private static String previousDay(String day) throws Exception {
        return shift(day, -1);
    }

    private static String shift(String day, int amount) throws Exception {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT);
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(format.parse(day));
        calendar.add(Calendar.DAY_OF_MONTH, amount);
        return format.format(calendar.getTime());
    }

    static String currentReferenceCode() throws Exception {
        return (String) field(currentUser(), "w");
    }

    private static Object currentUser() throws Exception {
        Object component = Class.forName("com.groundspeak.geocaching.intro.a").getMethod("a").invoke(null);
        Object provider = field(component, "h");
        return provider.getClass().getMethod("get").invoke(provider);
    }

    private static String get(String url, String token) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(10000);
        conn.setRequestProperty("Authorization", "bearer " + token);
        conn.setRequestProperty("Consumer-Key", consumerKey());
        conn.setRequestProperty("Accept", "application/json");
        int status = conn.getResponseCode();
        InputStream stream = status < 400 ? conn.getInputStream() : conn.getErrorStream();
        StringBuilder body = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            char[] buffer = new char[8192];
            int read;
            while ((read = reader.read(buffer)) != -1) body.append(buffer, 0, read);
        } finally {
            conn.disconnect();
        }
        if (status >= 400) throw new IllegalStateException("HTTP " + status + " for finds: " + body);
        return body.toString();
    }

    /** HTTP status of a GET on the app's own API with your sign-in; call off the main thread. */
    static int apiStatus(String path) throws Exception {
        Object user = currentUser();
        String token = (String) user.getClass().getMethod("b").invoke(user);
        HttpURLConnection conn = (HttpURLConnection) new URL(API + path).openConnection();
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(10000);
        try {
            conn.setRequestProperty("Authorization", "bearer " + token);
            conn.setRequestProperty("Consumer-Key", consumerKey());
            conn.setRequestProperty("Accept", "application/json");
            return conn.getResponseCode();
        } finally {
            conn.disconnect();
        }
    }

    /** The app's own API client id; the Statistics patch copies it in from the app while patching. */
    private static String consumerKey() {
        return "";
    }

    private static Object field(Object target, String name) throws Exception {
        Class<?> cls = target.getClass();
        while (cls != null) {
            try {
                Field f = cls.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(target);
            } catch (NoSuchFieldException e) {
                cls = cls.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }

    private static Object construct(String className, Class<?>[] types, Object... args) throws Exception {
        Constructor<?> ctor = Class.forName(className).getDeclaredConstructor(types);
        ctor.setAccessible(true);
        return ctor.newInstance(args);
    }
}
