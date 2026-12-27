package app.nogoogle.gboard;

import android.content.ContentProvider;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ProviderInfo;
import android.database.Cursor;
import android.net.Uri;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.FutureTask;

/** Gboard's own settings, for the search page: from the list it makes for the search in Android's settings. */
final class GboardSettings {
    /** Without this flag, which Google has off, Gboard doesn't say which of them it hides on this phone. */
    static final String FLAG = "enable_settings_search";
    static volatile boolean asking;

    static final class Setting {
        /** Where it is, as in "Gboard > Preferences". */
        final String page;
        final String title;
        final String summary;
        final String keywords;
        private final String activity;
        private final String key;

        Setting(Cursor c) {
            // Gboard starts it with the app's name, but doesn't find the one the patches gave it
            page = text(c, "screenTitle").replaceFirst("[^>\u200f]*(?= > |$)", "Gboard");
            title = text(c, "title");
            summary = text(c, "summaryOn");
            keywords = text(c, "keywords");
            activity = text(c, "intentTargetClass");
            key = text(c, "key");
        }

        /** Opens its page and marks it there; the page itself when the setting is one. */
        Intent intent(Context c) {
            return new Intent(Intent.ACTION_MAIN).setClassName(c, activity)
                    .putExtra(":settings:fragment_args_key", key.contains(">") ? key : key + "> ");
        }

        private static String text(Cursor c, String column) {
            return c.getString(c.getColumnIndexOrThrow(column));
        }
    }

    private GboardSettings() {
    }

    /** Takes a moment: Gboard reads all its pages for it. */
    static List<Setting> list(Context c) throws Exception {
        // One of our own, as Gboard 18.8.4 has it turned off for others. It creates two activities, which needs the main thread
        FutureTask<ContentProvider> made = new FutureTask<>(() -> (ContentProvider) Class.forName(
                "com.google.android.apps.inputmethod.latin.preference.SettingsSearchIndexablesProvider")
                .getConstructor().newInstance());
        c.getMainExecutor().execute(made);
        ContentProvider gboard = made.get();
        ProviderInfo info = new ProviderInfo();
        info.authority = "settings";
        info.exported = true;
        info.grantUriPermissions = true;
        info.readPermission = "android.permission.READ_SEARCH_INDEXABLES";
        gboard.attachInfo(c.getApplicationContext(), info);
        Set<String> hidden = new HashSet<>();
        asking = true;
        try (Cursor keys = query(gboard, "non_indexables_key")) {
            while (keys.moveToNext()) hidden.add(keys.getString(0));
        } finally {
            asking = false;
        }
        List<Setting> settings = new ArrayList<>();
        try (Cursor rows = query(gboard, "indexables_raw")) {
            while (rows.moveToNext()) {
                Setting s = new Setting(rows);
                // Its pages' section names and the note about work profiles are in it too, and our own entries
                if (!hidden.contains(s.key) && !s.key.matches(".*(_category|_footer).*|nogoogle_.*")) settings.add(s);
            }
        }
        return settings;
    }

    private static Cursor query(ContentProvider gboard, String what) {
        return gboard.query(Uri.parse("content://settings/settings/" + what), null, null, null, null);
    }
}
