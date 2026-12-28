package app.fontism.extension.joplin;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import java.io.File;

/**
 * Joplin stops at startup when the saved theme does not exist in its bundle. That happens when
 * the app is patched again without the pink themes while one of them is selected, so the saved
 * choice goes back to Joplin's default first. Runs before Joplin opens its database.
 */
final class JoplinThemeFallback {
    private static final String MARKER = "app.fontism.joplin.themes";
    private static final String PREFS = "morphe_joplin_themes";
    private static final String MAY_BE_SELECTED = "may_be_selected";
    private static final String PINK_IDS = "('23','24','25','26')";

    private JoplinThemeFallback() {}

    static void run(Context context) {
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            // Earlier releases always included the themes and stored nothing, so unknown means maybe.
            boolean mayBeSelected = prefs.getBoolean(MAY_BE_SELECTED, true);
            if (available(context)) {
                if (!mayBeSelected) prefs.edit().putBoolean(MAY_BE_SELECTED, true).apply();
                return;
            }
            if (!mayBeSelected) return;
            boolean clean = true;
            // One database per Joplin profile: joplin.sqlite, joplin-<id>.sqlite.
            File[] databases = context.getDatabasePath("joplin.sqlite").getParentFile()
                    .listFiles((directory, name) -> name.startsWith("joplin") && name.endsWith(".sqlite"));
            if (databases != null) for (File database : databases) clean &= reset(database);
            if (clean) prefs.edit().putBoolean(MAY_BE_SELECTED, false).apply();
        } catch (Throwable error) {
            Log.w("JoplinFontPatch", "Saved theme check skipped", error);
        }
    }

    private static boolean available(Context context) throws PackageManager.NameNotFoundException {
        Bundle data = context.getPackageManager()
                .getApplicationInfo(context.getPackageName(), PackageManager.GET_META_DATA).metaData;
        return data != null && data.containsKey(MARKER);
    }

    private static boolean reset(File file) {
        try (SQLiteDatabase database = SQLiteDatabase.openDatabase(file.getPath(), null,
                SQLiteDatabase.OPEN_READWRITE | SQLiteDatabase.NO_LOCALIZED_COLLATORS,
                ignored -> { /* Never delete a database we could not read. */ })) {
            String selected = " WHERE key IN ('theme','preferredLightTheme','preferredDarkTheme') AND value IN " + PINK_IDS;
            try (Cursor cursor = database.rawQuery("SELECT count(*) FROM settings" + selected, null)) {
                if (!cursor.moveToFirst() || cursor.getInt(0) == 0) return true;
            }
            // Setting.THEME_LIGHT = 1, Setting.THEME_DARK = 2.
            database.execSQL("UPDATE settings SET value = CASE key WHEN 'preferredDarkTheme' THEN '2' ELSE '1' END" + selected);
            Log.i("JoplinFontPatch", "Saved pink theme is not in this build; default theme restored");
            return true;
        } catch (RuntimeException error) {
            Log.w("JoplinFontPatch", "Saved theme check failed for " + file.getName(), error);
            return false;
        }
    }
}
