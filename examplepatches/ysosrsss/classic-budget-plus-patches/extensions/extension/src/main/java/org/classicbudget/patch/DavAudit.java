package org.classicbudget.patch;

import android.content.Context;
import java.io.*;
import java.util.Arrays;
import org.json.JSONObject;

/** The latest WebDAV requests (method, path, answer) kept on the phone for a bug report; older ones are dropped. */
final class DavAudit implements DavClient.Audit {
    static final String FILE = "dav-audit.jsonl";
    private static final int MAX = 256 * 1024, KEPT = 128 * 1024;
    private final Context context;

    DavAudit(Context context) { this.context = context; }

    @Override public void record(String method, String path, int status) {
        try {
            JSONObject event = new JSONObject().put("method", method).put("path", path).put("status", status);
            append(new File(context.getFilesDir(), FILE), (event + "\n").getBytes(WritePolicy.UTF8), MAX, KEPT);
        } catch (Exception ignored) { }   // a missing line must not stop a sync
    }

    /** Adds a line; a file that has grown beyond [max] keeps its last [kept] bytes, from the start of a line. */
    static synchronized void append(File file, byte[] line, int max, int kept) throws IOException {
        if (file.length() > max) {
            byte[] last = new byte[kept];
            try (RandomAccessFile in = new RandomAccessFile(file, "r")) {
                in.seek(in.length() - kept);
                in.readFully(last);
            }
            int from = 0;
            while (from < kept && last[from] != '\n') from++;
            try (FileOutputStream out = new FileOutputStream(file)) { out.write(Arrays.copyOfRange(last, Math.min(from + 1, kept), kept)); }
        }
        try (FileOutputStream out = new FileOutputStream(file, true)) { out.write(line); }
    }
}
