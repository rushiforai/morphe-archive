package io.github.wunderwungiel.patches.eduvulcan.runtime;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.FileObserver;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/** Reads the accounts registered in the app. It never changes the app's database. */
final class AppAccounts {
    /** Every registered account, also those without Messages. */
    final List<String> ids = new ArrayList<>();
    final List<MailboxBinding> mailboxes = new ArrayList<>();

    private AppAccounts() { }

    private static File database(Context context) {
        return AppDatabase.file(context, "credentials.db");
    }

    static AppAccounts read(Context context) {
        AppAccounts accounts = new AppAccounts();
        File file = database(context);
        if (!file.isFile()) return accounts;
        try (SQLiteDatabase db = AppDatabase.open(file);
             Cursor row = db.rawQuery("SELECT a.id, a.payload, a.version, c.tenant, c.domain, c.url " +
                 "FROM SecureAccounts a INNER JOIN Credentials c ON a.credential_id = c.id", null)) {
            while (row.moveToNext()) {
                accounts.ids.add(row.getString(0));
                MailboxBinding binding = MailboxBinding.parse(row.getString(0), row.getString(1), row.getInt(2), row.getString(3),
                    row.getString(4), row.getString(5));
                if (binding != null) accounts.mailboxes.add(binding);
            }
        }
        return accounts;
    }

    static String selected(Context context) {
        return context.getSharedPreferences("FlutterSharedPreferences", Context.MODE_PRIVATE).getString("flutter.selected_account_id", "");
    }

    /** Reports writes to the account database, which include logout and account removal. Keep a reference to the result. */
    static FileObserver watch(Context context, Runnable changed) {
        String name = database(context).getName();
        FileObserver observer = new FileObserver(database(context).getParent(), FileObserver.MODIFY | FileObserver.DELETE) {
            @Override public void onEvent(int event, String path) {
                if (name.equals(path) || (name + "-wal").equals(path) || (name + "-journal").equals(path)) changed.run();
            }
        };
        observer.startWatching();
        return observer;
    }
}
