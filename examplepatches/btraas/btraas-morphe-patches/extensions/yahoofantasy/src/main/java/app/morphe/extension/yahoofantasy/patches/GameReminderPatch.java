package app.morphe.extension.yahoofantasy.patches;

import android.Manifest;
import android.app.Activity;
import android.app.AlarmManager;
import android.app.Application;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.text.format.DateFormat;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TimeZone;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.yahoofantasy.settings.Settings;

/**
 * Notifies the user 30 minutes before the first game of the day that one of their players plays
 * in, unless they have already opened one of their teams that day.
 * <p>
 * The pro teams of the user's players are saved whenever the app shows one of the user's fantasy
 * teams. Each day, the games of those teams come from ESPN's public scoreboard, which is sent
 * only the sport and the date.
 */
@SuppressWarnings("unused")
public final class GameReminderPatch {
    /**
     * @return If this patch was included during patching.
     */
    public static boolean isPatchIncluded() {
        return false; // Modified during patching.
    }

    static final String ACTION_CHECK = "app.morphe.yahoofantasy.GAME_REMINDER_CHECK";
    static final String ACTION_REMIND = "app.morphe.yahoofantasy.GAME_REMINDER";
    static final String EXTRA_TITLE = "title";
    static final String EXTRA_TEXT = "text";

    private static final String ROSTER = "com.yahoo.mobile.client.android.fantasyfootball.data.model.Roster";
    private static Context appContext;

    private static final long MINUTES_BEFORE = 30;
    /** The daily check runs just after midnight, before any game of the day. */
    private static final int CHECK_HOUR = 0;
    private static final int CHECK_MINUTE = 5;
    private static final String CHANNEL_ID = "morphe_game_reminder";
    private static final String SCOREBOARD_URL = "https://site.api.espn.com/apis/site/v2/sports/%s/scoreboard?dates=%s";

    /**
     * Injection point. Called when the app starts.
     */
    public static void onAppCreate(Application application) {
        try {
            appContext = application;
            application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override
                public void onActivityResumed(Activity activity) {
                    onAppOpened(activity.getApplicationContext());
                    askForNotifications(activity);
                }

                @Override public void onActivityCreated(Activity activity, Bundle state) {}
                @Override public void onActivityStarted(Activity activity) {}
                @Override public void onActivityPaused(Activity activity) {}
                @Override public void onActivityStopped(Activity activity) {}
                @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) {}
                @Override public void onActivityDestroyed(Activity activity) {}
            });
        } catch (Exception ex) {
            Logger.printException(() -> "onAppCreate failure", ex);
        }
    }

    /** Asks once for the permission to notify, which Android 13 and newer need. */
    private static void askForNotifications(Activity activity) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || !Settings.GAME_REMINDER.get()
                || Settings.GAME_REMINDER_ASKED.get()) return;
        Settings.GAME_REMINDER_ASKED.save(true);
        if (activity.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            activity.requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 0);
        }
    }

    /** The players of the team's roster, read without calling Team.getPlayers again. */
    private static List<?> rosterPlayers(Object team) throws Exception {
        for (Field field : team.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) || !field.getType().getName().equals(ROSTER)) continue;
            field.setAccessible(true);
            Object roster = field.get(team);
            return roster == null ? null : (List<?>) roster.getClass().getMethod("getPlayers").invoke(roster);
        }
        return null;
    }

    /** The day a check was last set when the app opened. */
    private static String checkedOnOpen;

    private static void onAppOpened(Context context) {
        String today = today();
        if (today.equals(checkedOnOpen)) return;
        checkedOnOpen = today;
        // Check again soon, with the rosters the app is about to show.
        schedule(context, ACTION_CHECK, System.currentTimeMillis() + 60_000, null, null);
    }

    /**
     * Injection point. Called with a fantasy team each time the app reads its players. Saves the
     * pro teams of the players of the user's own teams.
     */
    public static void onTeamPlayers(Object team) {
        try {
            List<?> players = rosterPlayers(team);
            if (players == null || players.isEmpty()) return;
            if (!(Boolean) team.getClass().getMethod("isOwnedByCurrentLogin").invoke(team)) return;
            // Seeing one of their teams is what skips today's reminder, not just opening the app.
            String today = today();
            if (!today.equals(Settings.GAME_REMINDER_LAST_OPENED.get())) Settings.GAME_REMINDER_LAST_OPENED.save(today);
            String teamKey = (String) team.getClass().getMethod("getKey").invoke(team);
            if (teamKey == null) return;

            String sport = null;
            Set<String> proTeams = new HashSet<>();
            for (Object player : players) {
                String playerKey = (String) player.getClass().getMethod("getEditorialPlayerKey").invoke(player);
                String proTeam = (String) player.getClass().getMethod("getEditorialTeamFullName").invoke(player);
                if (playerKey == null || proTeam == null || proTeam.isEmpty()) continue;
                sport = playerKey.substring(0, playerKey.indexOf('.') < 0 ? 0 : playerKey.indexOf('.'));
                proTeams.add(proTeam);
            }
            if (sport == null || sport.isEmpty() || proTeams.isEmpty()) return;

            JSONObject entry = new JSONObject()
                    .put("name", team.getClass().getMethod("getName").invoke(team))
                    .put("sport", sport)
                    .put("teams", new JSONArray(proTeams));
            JSONObject all = rosters();
            JSONObject saved = all.optJSONObject(teamKey);
            if (saved != null && saved.optString("sport").equals(sport)
                    && toSet(saved.optJSONArray("teams")).equals(proTeams)) {
                return;
            }
            all.put(teamKey, entry);
            Settings.GAME_REMINDER_ROSTERS.save(all.toString());
            // Check again soon with the new roster. A newer check replaces this one.
            if (appContext != null) {
                schedule(appContext, ACTION_CHECK, System.currentTimeMillis() + 60_000, null, null);
            }
        } catch (Exception ex) {
            Logger.printException(() -> "onTeamPlayers failure", ex);
        }
    }

    /**
     * Finds today's first game of the user's players and sets the reminder for it. Then sets the
     * check of the next day. Runs on a background thread.
     */
    static void check(Context context) {
        try {
            if (!Settings.GAME_REMINDER.get()) return;
            JSONObject rosters = rosters();
            long now = System.currentTimeMillis();

            // Today's first game sets the reminder. Tomorrow's is only shown in the settings.
            JSONObject[] first = new JSONObject[2];
            long[] firstStart = {Long.MAX_VALUE, Long.MAX_VALUE};
            for (String sport : sports(rosters)) {
                String path = scoreboardPath(sport);
                if (path == null) continue;
                Set<String> proTeams = new HashSet<>();
                for (Iterator<String> keys = rosters.keys(); keys.hasNext(); ) {
                    JSONObject roster = rosters.getJSONObject(keys.next());
                    if (roster.optString("sport").equals(sport)) proTeams.addAll(toSet(roster.optJSONArray("teams")));
                }
                Set<String> dates = scoreboardDates(0);
                dates.addAll(scoreboardDates(1));
                for (String date : dates) {
                    JSONArray events = new JSONObject(get(String.format(SCOREBOARD_URL, path, date)))
                            .optJSONArray("events");
                    if (events == null) continue;
                    for (int i = 0; i < events.length(); i++) {
                        JSONObject event = events.getJSONObject(i);
                        long start = parseTime(event.optString("date"));
                        if (start <= now || !playsIn(event, proTeams)) continue;
                        for (int day = 0; day < 2; day++) {
                            if (!day(start).equals(day(day)) || start >= firstStart[day]) continue;
                            first[day] = event;
                            firstStart[day] = start;
                        }
                    }
                }
            }

            JSONObject result = new JSONObject().put("checked", now);
            if (first[0] != null) {
                String time = DateFormat.getTimeFormat(context).format(new Date(firstStart[0]));
                schedule(context, ACTION_REMIND, firstStart[0] - MINUTES_BEFORE * 60_000,
                        "First game at " + time, first[0].optString("shortName") + " starts at " + time
                                + ". Set your lineups.");
                result.put("start", firstStart[0]).put("game", first[0].optString("shortName"));
            }
            if (first[1] != null) {
                result.put("tomorrowStart", firstStart[1]).put("tomorrowGame", first[1].optString("shortName"));
            }
            Settings.GAME_REMINDER_LAST_CHECK.save(result.toString());
        } catch (Exception ex) {
            Logger.printException(() -> "Game reminder check failure", ex);
        } finally {
            Calendar next = Calendar.getInstance();
            next.add(Calendar.DAY_OF_YEAR, 1);
            next.set(Calendar.HOUR_OF_DAY, CHECK_HOUR);
            next.set(Calendar.MINUTE, CHECK_MINUTE);
            next.set(Calendar.SECOND, 0);
            schedule(context, ACTION_CHECK, next.getTimeInMillis(), null, null);
        }
    }

    /**
     * Shows the reminder, unless the user opened one of their teams today.
     */
    static void remind(Context context, String title, String text) {
        try {
            if (!Settings.GAME_REMINDER.get() || today().equals(Settings.GAME_REMINDER_LAST_OPENED.get())) return;
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            manager.createNotificationChannel(new NotificationChannel(CHANNEL_ID, "Game reminders",
                    NotificationManager.IMPORTANCE_DEFAULT));
            Intent launch = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
            PendingIntent open = PendingIntent.getActivity(context, 0, launch,
                    PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
            manager.notify(CHANNEL_ID.hashCode(), new Notification.Builder(context, CHANNEL_ID)
                    .setSmallIcon(icon(context))
                    .setContentTitle(title)
                    .setContentText(text)
                    .setContentIntent(open)
                    .setAutoCancel(true)
                    .build());
        } catch (Exception ex) {
            Logger.printException(() -> "Game reminder failure", ex);
        }
    }

    /** The icon of the app's own notifications, else the app's icon. */
    private static int icon(Context context) {
        int icon = context.getResources().getIdentifier("app_push_notification_icon", "drawable",
                context.getPackageName());
        return icon != 0 ? icon : context.getApplicationInfo().icon;
    }

    static void schedule(Context context, String action, long at, String title, String text) {
        Intent intent = new Intent(action).setClass(context, GameReminderReceiver.class);
        if (title != null) intent.putExtra(EXTRA_TITLE, title).putExtra(EXTRA_TEXT, text);
        PendingIntent pending = PendingIntent.getBroadcast(context, action.hashCode(), intent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        AlarmManager alarms = context.getSystemService(AlarmManager.class);
        // Without exact alarms, Android can deliver an alarm up to an hour late: after the game started.
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarms.canScheduleExactAlarms()) {
            alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending);
        } else {
            alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending);
        }
    }

    /** If one of the two teams of a game is one of the user's pro teams. */
    private static boolean playsIn(JSONObject event, Set<String> proTeams) {
        JSONArray competitions = event.optJSONArray("competitions");
        JSONArray competitors = competitions == null ? null : competitions.optJSONObject(0).optJSONArray("competitors");
        if (competitors == null) return false;
        for (int i = 0; i < competitors.length(); i++) {
            JSONObject team = competitors.optJSONObject(i).optJSONObject("team");
            if (team == null) continue;
            String displayName = team.optString("displayName").toLowerCase(Locale.ROOT);
            String nickname = team.optString("name").toLowerCase(Locale.ROOT);
            for (String proTeam : proTeams) {
                String name = proTeam.toLowerCase(Locale.ROOT);
                // Names can differ in the city ("LA" or "Los Angeles"), but not in the nickname.
                if (name.equals(displayName) || (!nickname.isEmpty() && name.endsWith(" " + nickname))) return true;
            }
        }
        return false;
    }

    /** The scoreboard of a Yahoo sport code, such as "nhl". */
    private static String scoreboardPath(String sport) {
        switch (sport) {
            case "nhl": return "hockey/nhl";
            case "nba": return "basketball/nba";
            case "mlb": return "baseball/mlb";
            case "nfl": return "football/nfl";
            default: return null;
        }
    }

    private static Set<String> sports(JSONObject rosters) throws Exception {
        Set<String> sports = new HashSet<>();
        for (Iterator<String> keys = rosters.keys(); keys.hasNext(); ) {
            sports.add(rosters.getJSONObject(keys.next()).optString("sport"));
        }
        return sports;
    }

    /**
     * What the reminder knows, for the settings: the fantasy teams it watches and the next reminder.
     */
    public static String status(Context context) {
        try {
            JSONObject rosters = rosters();
            if (rosters.length() == 0) {
                return "No teams yet. Open each of your teams once so the reminder knows your players.";
            }
            StringBuilder text = new StringBuilder("Watching ");
            for (Iterator<String> keys = rosters.keys(); keys.hasNext(); ) {
                JSONObject roster = rosters.getJSONObject(keys.next());
                text.append(roster.optString("name")).append(" (")
                        .append(roster.optString("sport").toUpperCase(Locale.US)).append(')')
                        .append(keys.hasNext() ? ", " : ".");
            }

            JSONObject check = new JSONObject(Settings.GAME_REMINDER_LAST_CHECK.get());
            long checked = check.optLong("checked");
            long start = check.optLong("start");
            java.text.DateFormat timeFormat = DateFormat.getTimeFormat(context);
            if (checked == 0 || !isToday(checked)) {
                text.append("\nNot checked today yet.");
            } else if (start == 0 || start < System.currentTimeMillis()) {
                text.append("\nNo more games today. Checked at ")
                        .append(timeFormat.format(new Date(checked))).append('.');
            } else {
                text.append("\nNext reminder: ")
                        .append(timeFormat.format(new Date(start - MINUTES_BEFORE * 60_000)))
                        .append(", for ").append(check.optString("game")).append(" at ")
                        .append(timeFormat.format(new Date(start))).append('.');
                if (today().equals(Settings.GAME_REMINDER_LAST_OPENED.get())) {
                    text.append(" Skipped, since you opened one of your teams today.");
                }
            }
            long tomorrow = check.optLong("tomorrowStart");
            if (checked != 0 && isToday(checked)) {
                if (tomorrow == 0) {
                    text.append("\nTomorrow: none of your players play.");
                } else {
                    text.append("\nTomorrow: reminder at ")
                            .append(timeFormat.format(new Date(tomorrow - MINUTES_BEFORE * 60_000)))
                            .append(", for ").append(check.optString("tomorrowGame")).append(" at ")
                            .append(timeFormat.format(new Date(tomorrow))).append(", unless you open one of your teams first.");
                }
            }
            return text.toString();
        } catch (Exception ex) {
            Logger.printException(() -> "status failure", ex);
            return "";
        }
    }

    private static JSONObject rosters() {
        try {
            return new JSONObject(Settings.GAME_REMINDER_ROSTERS.get());
        } catch (Exception ex) {
            return new JSONObject();
        }
    }

    private static Set<String> toSet(JSONArray array) {
        Set<String> set = new HashSet<>();
        if (array != null) for (int i = 0; i < array.length(); i++) set.add(array.optString(i));
        return set;
    }

    private static String get(String url) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setConnectTimeout(15_000);
        connection.setReadTimeout(15_000);
        try (InputStream in = connection.getInputStream()) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            for (int read; (read = in.read(buffer)) > 0; ) out.write(buffer, 0, read);
            return out.toString("UTF-8");
        } finally {
            connection.disconnect();
        }
    }

    /** ESPN's times, such as "2026-11-29T19:00Z". */
    private static long parseTime(String time) {
        try {
            SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm'Z'", Locale.US);
            format.setTimeZone(TimeZone.getTimeZone("UTC"));
            return format.parse(time).getTime();
        } catch (Exception ex) {
            return 0;
        }
    }

    /**
     * The scoreboard dates with games of the local day, days from today. ESPN's dates are days in
     * US Eastern time, so outside that time zone the local day can span two of them.
     */
    private static Set<String> scoreboardDates(int days) {
        SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd", Locale.US);
        format.setTimeZone(TimeZone.getTimeZone("America/New_York"));
        Calendar day = Calendar.getInstance();
        day.add(Calendar.DAY_OF_YEAR, days);
        day.set(Calendar.HOUR_OF_DAY, 0);
        day.set(Calendar.MINUTE, 0);
        day.set(Calendar.SECOND, 0);
        Set<String> dates = new LinkedHashSet<>();
        dates.add(format.format(day.getTime()));
        day.add(Calendar.DAY_OF_YEAR, 1);
        day.add(Calendar.SECOND, -1);
        dates.add(format.format(day.getTime()));
        return dates;
    }

    /** The local day of the time, as yyyy-MM-dd. */
    private static String day(long time) {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date(time));
    }

    /** The local day, days from today, as yyyy-MM-dd. */
    private static String day(int days) {
        Calendar day = Calendar.getInstance();
        day.add(Calendar.DAY_OF_YEAR, days);
        return day(day.getTimeInMillis());
    }

    private static boolean isToday(long time) {
        return day(time).equals(today());
    }

    private static String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }
}
