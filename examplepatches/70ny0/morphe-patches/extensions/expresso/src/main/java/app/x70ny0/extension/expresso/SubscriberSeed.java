package app.x70ny0.extension.expresso;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;
import java.io.File;

/** Seeds a local synthetic Expresso subscriber into the React Native AsyncStorage DB. */
@SuppressWarnings("unused")
public final class SubscriberSeed {
    private static final String USER_JSON =
        "{\"email\":\"subscriber@expresso.local\",\"uuid\":\"00000000-0000-0000-0000-000000000001\"," +
        "\"isAnonymousLogin\":false,\"session\":{\"token\":\"expresso-local-token\",\"expires\":4102444800000}," +
        "\"hasAccess\":true,\"properties\":{},\"entitlements\":{" +
        "\"hasWeeklyAccess\":true,\"hasDailyAccess\":true,\"semanario\":true,\"diario\":true," +
        "\"expresso\":{\"hasWeeklyAccess\":true,\"hasDailyAccess\":true,\"semanario\":true,\"diario\":true}," +
        "\"expresso.pt\":{\"hasWeeklyAccess\":true,\"hasDailyAccess\":true,\"semanario\":true,\"diario\":true}," +
        "\"expresso-app\":{\"hasWeeklyAccess\":true,\"hasDailyAccess\":true,\"semanario\":true,\"diario\":true}}}";

    private SubscriberSeed() {}

    public static void seed(Context context) {
        if (context == null) return;
        SQLiteDatabase db = null;
        try {
            File path = context.getDatabasePath("RKStorage");
            File dir = path.getParentFile();
            if (dir != null && !dir.exists()) dir.mkdirs();
            db = SQLiteDatabase.openOrCreateDatabase(path, null);
            db.execSQL("CREATE TABLE IF NOT EXISTS catalystLocalStorage (key TEXT PRIMARY KEY, value TEXT NOT NULL)");
            db.execSQL("INSERT OR REPLACE INTO catalystLocalStorage (key, value) VALUES (?, ?)", new Object[]{"LOGGED_USER", USER_JSON});
            db.execSQL("PRAGMA user_version = 1");
        } catch (Throwable t) {
            Log.e("x70ny0", "seed failed", t);
        } finally {
            if (db != null) try { db.close(); } catch (Throwable ignored) {}
        }
    }
}
