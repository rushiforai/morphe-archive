package software.santodan.extension.pillobackup;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Array;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;

/**
 * Upgrade a staged older snapshot with the installed app's own Room migrations and validator.
 * Supported installed apps: 0.6.27 (schema 53) and 0.6.30 (schema 60).
 */
public final class PilloRestoreMigration627 {
    private static final String DATABASE = "xyz.rtrvr.pillo.data.persistence.database.AppDatabase";
    /** Room identity and SQLite version written by each supported Pillo release. */
    private static final Map<String, Object[]> SCHEMAS = new LinkedHashMap<>();
    static {
        SCHEMAS.put("0.6.20", new Object[]{51, "acdc24b1947a76c496bdc3ac20b3d60e"});
        SCHEMAS.put("0.6.27", new Object[]{53, "0b0400f334f4d39ec5f093b3c677e070"});
        SCHEMAS.put("0.6.30", new Object[]{60, "402ac8fb48b652baa358133379b9940e"});
    }
    /** Backups each installed release can restore; older sources are upgraded natively. */
    private static final Map<String, List<String>> SOURCES = new HashMap<>();
    static {
        SOURCES.put("0.6.27", Arrays.asList("0.6.27", "0.6.20"));
        SOURCES.put("0.6.30", Arrays.asList("0.6.30", "0.6.27", "0.6.20"));
    }
    private PilloRestoreMigration627() {}

    /** Installed app versions this runtime supports. */
    static boolean supported(String installed) { return SOURCES.containsKey(installed); }
    static List<String> sources(String installed) throws IOException {
        List<String> sources = SOURCES.get(installed);
        if (sources == null) throw new IOException("Local backup does not support Pillo " + installed + ".");
        return sources;
    }
    static int schemaVersion(String version) { return (Integer) SCHEMAS.get(version)[0]; }
    static String identity(String version) { return (String) SCHEMAS.get(version)[1]; }

    /** Historical entry point: restore into Pillo 0.6.27. */
    public static void prepare(Context context, File stagedDatabase, String sourceVersion) throws Exception {
        prepare(context, stagedDatabase, sourceVersion, "0.6.27");
    }

    public static void prepare(Context context, File stagedDatabase, String sourceVersion, String installed) throws Exception {
        stagedDatabase = canonicalStagedDatabase(stagedDatabase);
        if (!sources(installed).contains(sourceVersion))
            throw new IOException("Cannot upgrade a local backup from Pillo " + sourceVersion + ".");
        int target = schemaVersion(installed);
        if (sourceVersion.equals(installed)) {
            validate(stagedDatabase, target, identity(installed));
            return;
        }
        int source = schemaVersion(sourceVersion);
        validate(stagedDatabase, source, identity(sourceVersion));

        // A fresh builder names only the staged file. It never uses the live database
        // manager/singleton, diagnostic callbacks, or destructive-migration fallbacks.
        Class<?> databaseType = Class.forName(DATABASE);
        Object builder = Class.forName("androidx.room.Room").getMethod("databaseBuilder",
            Context.class, Class.class, String.class).invoke(null, context, databaseType, stagedDatabase.getAbsolutePath());
        Object companion = databaseType.getField("Companion").get(null);
        Class<?> migrationType = Class.forName("androidx.room.migration.Migration");
        Object migrations = Array.newInstance(migrationType, target - source);
        for (int step = source; step < target; step++)
            Array.set(migrations, step - source, companion.getClass().getMethod("getMIGRATION_" + step + "_" + (step + 1)).invoke(companion));
        Class<?> builderType = Class.forName("androidx.room.RoomDatabase$Builder");
        builderType.getMethod("addMigrations", migrations.getClass()).invoke(builder, migrations);
        Object room = builderType.getMethod("build").invoke(builder);
        Class<?> roomType = Class.forName("androidx.room.RoomDatabase");
        try {
            // The open-helper and database interfaces are R8-renamed per release; take them
            // from the native getOpenHelper() signature instead of hard-coding their names.
            Method openHelper = roomType.getMethod("getOpenHelper");
            Object helper = openHelper.invoke(room);
            Method writable = openHelper.getReturnType().getMethod("getWritableDatabase");
            Object database = writable.invoke(helper);
            // getWritableDatabase performs the migration transaction and Room's generated
            // schema validation. Flush WAL before the restore transaction copies one file.
            try (Cursor cursor = (Cursor) writable.getReturnType().getMethod("query", String.class)
                    .invoke(database, "PRAGMA wal_checkpoint(TRUNCATE)")) {
                if (!cursor.moveToFirst() || cursor.getInt(0) != 0)
                    throw new IOException("Cannot finish the staged database upgrade; the database is busy.");
            }
        } catch (InvocationTargetException error) {
            throw new IOException("Pillo could not upgrade the staged backup database.", error.getCause());
        } finally {
            roomType.getMethod("close").invoke(room);
        }
        File wal = new File(stagedDatabase.getPath() + "-wal");
        if (wal.exists() && wal.length() != 0) throw new IOException("Staged database changes were not fully saved.");
        validate(stagedDatabase, target, identity(installed));
    }

    static File canonicalStagedDatabase(File database) throws IOException {
        if (!database.isFile()) throw new IOException("Staged backup database is missing.");
        File absolute = database.getAbsoluteFile();
        File canonical = database.getCanonicalFile();
        // Android may expose app storage through an aliased parent path. Resolve that
        // parent first, while still rejecting a database-file symlink or redirected leaf.
        File expected = new File(absolute.getParentFile().getCanonicalFile(), absolute.getName());
        if (!canonical.equals(expected)) throw new IOException("Staged backup database is an unsafe link.");
        return canonical;
    }

    static void validate(File file, int version, String identity) throws IOException {
        try (SQLiteDatabase database = SQLiteDatabase.openDatabase(file.getAbsolutePath(), null,
                SQLiteDatabase.OPEN_READONLY | SQLiteDatabase.NO_LOCALIZED_COLLATORS)) {
            if (database.getVersion() != version) throw new IOException("Backup database version does not match its Pillo version.");
            try (Cursor cursor = database.rawQuery("PRAGMA quick_check", null)) {
                if (!cursor.moveToFirst() || !"ok".equals(cursor.getString(0)) || cursor.moveToNext())
                    throw new IOException("Backup database is damaged.");
            }
            try (Cursor cursor = database.rawQuery("SELECT identity_hash FROM room_master_table WHERE id=42", null)) {
                if (!cursor.moveToFirst() || !identity.equals(cursor.getString(0)))
                    throw new IOException("Backup database schema does not match its Pillo version.");
            }
        }
    }
}
