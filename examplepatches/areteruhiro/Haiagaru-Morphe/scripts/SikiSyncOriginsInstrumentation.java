package app.morphe.extension.chmate;

import android.app.Activity;
import android.app.Instrumentation;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import java.io.FileOutputStream;
import java.io.File;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

/** Regression checks for ChMate-to-Siki origin seeding and legacy sync baselines. */
public final class SikiSyncOriginsInstrumentation extends Instrumentation {
    @Override public void onCreate(Bundle arguments) { super.onCreate(arguments); start(); }

    @Override public void onStart() {
        Bundle result = new Bundle();
        try {
            Context context = getTargetContext();
            clearState(context);
            SikiSyncSnapshot.Entry first = entry("1797770001", 1797770010000L, 2, 12);
            SikiSyncOrigins.Local seeded = SikiSyncOrigins.beforeImport(context,
                    SikiSyncSnapshot.encode(List.of(first)), List.of(), 0);
            assertRows(seeded, 1, first.url, 2, 12, "first sync without remote files");
            SikiSyncOrigins.Local retry = SikiSyncOrigins.beforeImport(context,
                    SikiSyncSnapshot.encode(List.of(first)), List.of(), 0);
            assertRows(retry, 1, first.url, 2, 12, "retry retains phone origin");

            clearState(context);
            SikiSyncSnapshot.Entry shared = entry("1797770002", 1797770000000L, 0, 5);
            SikiSyncSnapshot.Entry advanced = entry("1797770002", 1797770000000L, 2, 8);
            SikiSyncOrigins.Local fieldAdvance = SikiSyncOrigins.beforeImport(context,
                    SikiSyncSnapshot.encode(List.of(advanced)), List.of(shared), 1797770005000L);
            assertRows(fieldAdvance, 1, advanced.url, 2, 8, "star/read advance after legacy sync");

            clearState(context);
            writeLegacyState(context, List.of(shared));
            SikiSyncOrigins.Local migration = SikiSyncOrigins.beforeImport(context,
                    SikiSyncSnapshot.encode(List.of(shared)), List.of(shared), List.of(shared), 1797770005000L);
            assertRows(migration, 1, shared.url, 0, 5, "previous phone upload migration");
            SikiSyncOrigins.Local migrationRetry = SikiSyncOrigins.beforeImport(context,
                    SikiSyncSnapshot.encode(List.of(shared)), List.of(shared), List.of(), 1797770005000L);
            assertRows(migrationRetry, 1, shared.url, 0, 5, "phone upload migration runs once");

            clearState(context);
            SikiSyncSnapshot.Entry old = entry("1797770003", 1797770000000L, 0, 5);
            SikiSyncOrigins.Local oldBaseline = SikiSyncOrigins.beforeImport(context,
                    SikiSyncSnapshot.encode(List.of(old)), List.of(), 1797770005000L);
            assertRows(oldBaseline, 0, null, 0, -1, "old history remains unclassified");

            verifyPhonePosts(context);
            result.putString("result", "PASS origin seeding, retry, migration, and phone post export without PC echoes");
            finish(Activity.RESULT_OK, result);
        } catch (Throwable error) {
            result.putString("error", android.util.Log.getStackTraceString(error));
            finish(Activity.RESULT_CANCELED, result);
        }
    }

    private static void verifyPhonePosts(Context context) throws Exception {
        context.deleteDatabase("roidon.sqlite");
        try (SQLiteDatabase db = context.openOrCreateDatabase("roidon.sqlite", 0, null)) {
            db.execSQL("CREATE TABLE boards(name TEXT,server TEXT)");
            db.execSQL("INSERT INTO boards VALUES ('software','egg.5ch.io')");
            db.execSQL("CREATE TABLE bookmarks(name TEXT,created INTEGER,title TEXT,posted INTEGER)");
            db.execSQL("INSERT INTO bookmarks VALUES ('software',1797770001,'phone',1797770002)");
            db.execSQL("INSERT INTO bookmarks VALUES ('software',1797770002,'PC',1797770003000)");
            db.execSQL("INSERT INTO bookmarks VALUES ('software',1797770003,'not posted',0)");
        }
        String importedUrl = entry("1797770002", 0, 0, -1).url;
        Map<String, SikiSyncSnapshot.Details> known = Map.of(SikiSyncSnapshot.identity(importedUrl),
                new SikiSyncSnapshot.Details(entry("1797770002", 0, 0, -1), 0, 1797770003000L));
        Map<String, SikiSyncSnapshot.Details> exported = new HashMap<>();
        SikiSyncSnapshot.collectDetails(exported, SikiSyncSnapshot.phonePosts(context, known));
        SikiSyncSnapshot.Details post = exported.get(SikiSyncSnapshot.identity(entry("1797770001", 0, 0, -1).url));
        if (exported.size() != 1 || post == null || post.postedAtMs != 1797770002000L)
            throw new AssertionError("Expected only the native phone post with milliseconds");
    }

    private static SikiSyncSnapshot.Entry entry(String id, long opened, int star, int read) {
        return new SikiSyncSnapshot.Entry("https://egg.5ch.io/test/read.cgi/software/" + id + "/",
                "origin regression " + id, opened, star, read, opened);
    }

    private static void assertRows(SikiSyncOrigins.Local local, int count, String url, int star,
                                   int read, String label) throws Exception {
        List<SikiSyncSnapshot.Entry> rows = SikiSyncSnapshot.read(new ByteArrayInputStream(local.data));
        if (rows.size() != count) throw new AssertionError(label + ": expected " + count + " rows, got " + rows.size());
        if (count > 0) {
            SikiSyncSnapshot.Entry row = rows.get(0);
            if (!url.equals(row.url) || row.bookmarkStar != star || row.readCount != read)
                throw new AssertionError(label + ": wrong origin row values");
        }
    }

    private static void clearState(Context context) {
        delete(new File(context.getNoBackupFilesDir(), "siki-mega-sync"));
    }

    private static void writeLegacyState(Context context, List<SikiSyncSnapshot.Entry> baseline) throws Exception {
        File folder = new File(context.getNoBackupFilesDir(), "siki-mega-sync");
        if (!folder.isDirectory() && !folder.mkdirs()) throw new IllegalStateException("could not create test state");
        byte[] baselineBytes = SikiSyncSnapshot.encode(baseline);
        byte[] emptyBytes = SikiSyncSnapshot.encode(List.of());
        org.json.JSONObject state = new org.json.JSONObject()
                .put("device", "0123456789abcdef0123456789abcdef")
                .put("baseline", new org.json.JSONObject(new String(baselineBytes, StandardCharsets.UTF_8)))
                .put("own", new org.json.JSONObject(new String(emptyBytes, StandardCharsets.UTF_8)));
        try (FileOutputStream output = new FileOutputStream(new File(folder, "origin-state.v1.json"))) {
            output.write(state.toString().getBytes(StandardCharsets.UTF_8));
        }
    }

    private static void delete(File file) {
        if (!file.exists()) return;
        File[] children = file.listFiles();
        if (children != null) for (File child : children) delete(child);
        if (!file.delete()) throw new IllegalStateException("could not reset test origin state");
    }
}
