package io.github.wunderwungiel.patches.eduvulcan.runtime;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import java.io.File;

/** The app's own databases, which this code only ever reads. */
final class AppDatabase {
    private AppDatabase() { }

    static File file(Context context, String name) {
        return new File(context.getApplicationInfo().dataDir, "app_flutter/" + name);
    }

    /** Android's default handler deletes a database that looks corrupt. Here the read just fails and is tried again later. */
    static SQLiteDatabase open(File file) {
        return SQLiteDatabase.openDatabase(file.getAbsolutePath(), null, SQLiteDatabase.OPEN_READONLY, database -> { });
    }
}
