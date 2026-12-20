package app.bensonheimer.backup;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.util.UUID;

public final class BackupFiles {
    static final int LIMIT = 128 * 1024 * 1024;
    private static final String PREFIX = "local:";

    private BackupFiles() {}

    static String newId() {
        return PREFIX + UUID.randomUUID();
    }

    public static boolean isLocal(String id) {
        return id != null && id.startsWith(PREFIX);
    }

    // WorkManager persists just the ID. Never accept a path or a URI from work data.
    public static String directory(String id) {
        if (!isLocal(id)) return "drive-restore";
        return "planner-" + UUID.fromString(id.substring(PREFIX.length()));
    }

    // Consume a confirmed import once. Retried jobs must never replay a restore.
    public static File claim(File directory) {
        File incoming = new File(directory, "incoming");
        File backup = new File(directory, "backup-db.realm");
        return incoming.isFile() && !backup.exists() && incoming.renameTo(backup) ? backup : null;
    }

    static void copy(InputStream input, OutputStream output) throws IOException {
        if (input == null || output == null) throw new IOException("Cannot open the selected file.");
        byte[] buffer = new byte[32768];
        int total = 0;
        int n;
        while ((n = input.read(buffer)) != -1) {
            total += n;
            if (total > LIMIT) throw new IOException("Backup exceeds 128 MiB.");
            output.write(buffer, 0, n);
        }
    }

    // Reject empty files, HTML login pages and unrelated documents before opening
    // them with Realm. The app's restore transaction checks the schema and planners.
    static void check(File file) throws IOException {
        if (file.length() > LIMIT) throw new IOException("Backup exceeds 128 MiB.");
        try (RandomAccessFile in = new RandomAccessFile(file, "r")) {
            in.seek(16);
            if (in.length() < 24 || in.readInt() != 0x542d4442) { // T-DB
                throw new IOException("Choose a School Planner backup-db.realm file.");
            }
        }
    }
}
