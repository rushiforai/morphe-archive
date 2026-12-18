package app.morphe.extension.chmate;

import android.app.Activity;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.widget.Toast;
import java.io.File;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/** Board identities shared by both types of Sync2ch synchronization. */
public final class Sync2chBoards {
    static final String KEY = "sync2chSelectedBoards";
    private static final String ALL = "*";

    static void show(Activity activity) {
        new Thread(() -> {
            try {
                Map<String, GlobalTitleSearch.Board> boards = new LinkedHashMap<>();
                Map<String, Set<String>> nativeKeys = new LinkedHashMap<>();
                String version = activity.getPackageManager().getPackageInfo(activity.getPackageName(), 0).versionName;
                File file = activity.getDatabasePath("roidon.sqlite");
                try (SQLiteDatabase db = SQLiteDatabase.openDatabase(file.getPath(), null, SQLiteDatabase.OPEN_READONLY);
                     Cursor rows = db.rawQuery("SELECT name,server,title FROM boards WHERE server IS NOT NULL AND server NOT LIKE '127.%' AND server NOT LIKE 'localhost%' ORDER BY title", null)) {
                    while (rows.moveToNext()) {
                        String name = rows.getString(0);
                        String sample;
                        try { sample = SikiSyncSnapshot.canonicalUrl(RefreshTargetHistory.url(activity, version, name, 1790000000L, rows.getString(1))); }
                        catch (Exception ignored) { continue; }
                        if (sample == null) continue;
                        String board = boardKey(sample);
                        boards.putIfAbsent(board, new GlobalTitleSearch.Board(board, rows.getString(2)));
                        nativeKeys.computeIfAbsent(board, key -> new LinkedHashSet<>()).add(name);
                    }
                }
                Set<String> saved = selection(activity);
                Set<String> selected = new LinkedHashSet<>();
                for (String board : boards.keySet()) {
                    if (saved == null || saved.contains(board)) selected.add(board);
                }
                activity.runOnUiThread(() -> {
                    if (activity.isFinishing() || activity.isDestroyed()) return;
                    GlobalTitleSearchBoards.pick(activity, "Sync2chで同期する板を設定", new ArrayList<>(boards.values()),
                            selected, chosen -> {
                                Set<String> value = new LinkedHashSet<>(chosen);
                                for (String board : chosen) {
                                    for (String key : nativeKeys.get(board)) value.add("native:" + key);
                                }
                                SettingsProfiles.prefs(activity).edit().putStringSet(KEY, value).apply();
                            }, () -> SettingsProfiles.prefs(activity).edit().putStringSet(KEY, java.util.Collections.singleton(ALL)).apply());
                });
            } catch (Exception error) {
                activity.runOnUiThread(() -> {
                    if (!activity.isFinishing()) Toast.makeText(activity, "同期対象の板を取得できませんでした", Toast.LENGTH_SHORT).show();
                });
            }
        }, "Haiagaru-Sync2chBoards").start();
    }

    static Set<String> selection(Context context) {
        Set<String> saved = SettingsProfiles.prefs(context).getStringSet(KEY, null);
        return saved == null || saved.contains(ALL) ? null : saved;
    }

    static boolean allows(Set<String> selected, String url) {
        if (selected == null) return true;
        String canonical = SikiSyncSnapshot.canonicalUrl(url);
        return canonical != null && selected.contains(boardKey(canonical));
    }

    public static boolean allowsIncoming(String url) {
        Context context = Haiagaru.applicationContextForExtension();
        return context == null || allows(selection(context), url);
    }

    public static void filterFavorites(ArrayList<?> rows) {
        Context context = Haiagaru.applicationContextForExtension();
        Set<String> selected = context == null ? null : selection(context);
        if (selected == null) return;
        java.util.Iterator<?> iterator = rows.iterator();
        while (iterator.hasNext()) {
            Object row = iterator.next();
            try {
                if (row != null) {
                    Class<?> type = row.getClass();
                    String field = type.getName().equals("o.MessageInflater") ? "c" : "d";
                    if (selected.contains("native:" + NativeFields.find(type, field).get(row))) continue;
                }
            } catch (ReflectiveOperationException ignored) {
                // Unknown board identity is outside the explicit selection.
            }
            iterator.remove();
        }
    }

    private static String boardKey(String canonical) {
        return canonical.substring(0, canonical.lastIndexOf('/', canonical.length() - 2) + 1);
    }

    private Sync2chBoards() {}
}
