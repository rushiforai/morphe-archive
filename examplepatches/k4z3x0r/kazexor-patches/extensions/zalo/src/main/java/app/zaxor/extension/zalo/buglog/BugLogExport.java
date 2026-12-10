/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.buglog;

import android.Manifest;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Exports the bug log: every process's files are joined into one {@code zaxor-log-<time>.txt}
 * saved to {@code Download/Zaxor/}, where the user can pick it up and send it themselves.
 * Nothing leaves the device. The file opens with a {@link ExportSummary} (per-patch errors and
 * hooks, crashes, the latest session header) so the developer sees the patch at fault first.
 */
public final class BugLogExport {
    private BugLogExport() { }

    private static final String TAG = "BugLogExport";
    private static final String FOLDER = "Zaxor";

    public interface Callback {
        /** Runs on the main thread with the saved file's path for the user, or null when export failed. */
        void done(String savedPath);
    }

    /** Total size of the bug-log files on disk, in bytes. */
    public static long totalBytes(Context context) {
        long total = 0;
        for (File file : logFiles(context)) total += file.length();
        return total;
    }

    public static void clear(Context context) {
        ZaxorLog.clearBuffered();
        LogStore store = ZaxorLog.store();
        if (store != null) {
            store.clearAll();
        } else {
            for (File file : logFiles(context)) {
                //noinspection ResultOfMethodCallIgnored
                file.delete();
            }
        }
        ZaxorLog.i(Patch.CORE, TAG, "log cleared");
    }

    /** Combined summary and full log snapshot for optional 1-tap feedback upload. */
    static final class Snapshot {
        final String summary;
        final String logText;

        Snapshot(String summary, String logText) {
            this.summary = summary;
            this.logText = logText;
        }
    }

    /** Captures an in-memory bounded snapshot of the current bug log (summary + latest log lines). */
    static Snapshot captureForUpload(Context context, int maxLogChars) {
        ZaxorLog.flushBuffered();
        List<File> files = logFiles(context);
        List<ExportSummary.LogFile> contents = new ArrayList<>(files.size());
        for (File file : files) {
            try {
                contents.add(new ExportSummary.LogFile(file.getName(), read(file)));
            } catch (IOException ignored) { }
        }
        String summary;
        try {
            summary = ExportSummary.build(contents);
        } catch (RuntimeException failure) {
            summary = "(summary unavailable: " + failure + ")\n";
        }
        StringBuilder full = new StringBuilder();
        full.append("Zaxor bug log export ").append(new Date()).append("\n\n");
        full.append(summary).append('\n');
        if (files.isEmpty()) full.append("(no log entries yet)\n");
        for (ExportSummary.LogFile file : contents) {
            full.append("----- ").append(file.name).append(" -----\n");
            full.append(file.text).append('\n');
        }
        return new Snapshot(summary, truncateKeepingTail(full.toString(), maxLogChars));
    }

    /** Keeps the opening header/summary plus the most recent tail when logs exceed {@code maxChars}. */
    static String truncateKeepingTail(String text, int maxChars) {
        if (text == null || maxChars <= 0 || text.length() <= maxChars) return text == null ? "" : text;
        String marker = "\n... [middle truncated for upload] ...\n";
        int usable = Math.max(0, maxChars - marker.length());
        int headLen = Math.min(usable / 4, 8000);
        int tailLen = usable - headLen;
        return text.substring(0, headLen) + marker + text.substring(text.length() - tailLen);
    }

    /** Exports the bug log and opens Android's Share Sheet so the user can send it in 1 tap. */
    public static void share(Context context, boolean vietnamese, Callback callback) {
        Handler main = new Handler(Looper.getMainLooper());
        Thread thread = new Thread(() -> {
            SavedFile saved = null;
            try {
                ZaxorLog.flushBuffered();
                String stamp = new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(new Date());
                saved = saveWithUri(context, "zaxor-log-" + stamp + ".txt");
            } catch (IOException | RuntimeException failure) {
                ZaxorLog.e(Patch.CORE, TAG, "share export failed", failure);
            }
            SavedFile result = saved;
            main.post(() -> {
                if (result != null && result.uri != null) {
                    try {
                        Intent send = new Intent(Intent.ACTION_SEND);
                        send.setType("text/plain");
                        send.putExtra(Intent.EXTRA_STREAM, result.uri);
                        send.putExtra(Intent.EXTRA_SUBJECT,
                            vietnamese ? "Nhật ký lỗi KazeXor" : "KazeXor Patches bug log");
                        send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
                        Intent chooser = Intent.createChooser(send,
                            vietnamese ? "Chia sẻ tệp nhật ký lỗi KazeXor" : "Share KazeXor bug log");
                        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        context.startActivity(chooser);
                    } catch (RuntimeException failure) {
                        ZaxorLog.swallowedOnce(Patch.CORE, TAG, "share chooser failed", failure);
                    }
                }
                if (callback != null) callback.done(result == null ? null : result.displayPath);
            });
        }, "ZaxorBugLogShare");
        thread.setDaemon(true);
        thread.start();
    }

    private static final class SavedFile {
        final String displayPath;
        final Uri uri;

        SavedFile(String displayPath, Uri uri) {
            this.displayPath = displayPath;
            this.uri = uri;
        }
    }

    public static void export(Context context, Callback callback) {
        Handler main = new Handler(Looper.getMainLooper());
        Thread thread = new Thread(() -> {
            String path = null;
            try {
                // The in-memory lines (detailed logging off) belong in the export too.
                ZaxorLog.flushBuffered();
                String stamp = new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(new Date());
                path = saveWithUri(context, "zaxor-log-" + stamp + ".txt").displayPath;
            } catch (IOException | RuntimeException failure) {
                ZaxorLog.e(Patch.CORE, TAG, "export failed", failure);
            }
            String saved = path;
            main.post(() -> callback.done(saved));
        }, "ZaxorBugLogExport");
        thread.setDaemon(true);
        thread.start();
    }

    /** Writes the combined log and returns both its display path and shareable MediaStore Uri (API 29+). */
    private static SavedFile saveWithUri(Context context, String name) throws IOException {
        if (Build.VERSION.SDK_INT >= 29) {
            ContentResolver resolver = context.getContentResolver();
            ContentValues values = new ContentValues();
            values.put(MediaStore.Downloads.DISPLAY_NAME, name);
            values.put(MediaStore.Downloads.MIME_TYPE, "text/plain");
            values.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/" + FOLDER);
            values.put(MediaStore.Downloads.IS_PENDING, 1);
            Uri uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
            if (uri == null) throw new IOException("MediaStore insert failed");
            try (OutputStream out = resolver.openOutputStream(uri)) {
                if (out == null) throw new IOException("no output stream");
                writeCombined(context, out);
            } catch (IOException | RuntimeException failure) {
                resolver.delete(uri, null, null);
                throw failure;
            }
            ContentValues done = new ContentValues();
            done.put(MediaStore.Downloads.IS_PENDING, 0);
            resolver.update(uri, done, null, null);
            return new SavedFile(Environment.DIRECTORY_DOWNLOADS + "/" + FOLDER + "/" + name, uri);
        }
        // Android 9 and older: public Downloads needs the storage permission; otherwise fall back to
        // the app's external files folder, which needs none and is still visible in a file manager.
        File dir;
        if (context.checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED) {
            dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), FOLDER);
        } else {
            File external = context.getExternalFilesDir(null);
            if (external == null) throw new IOException("external storage unavailable");
            dir = new File(external, FOLDER);
        }
        if (!dir.isDirectory() && !dir.mkdirs()) throw new IOException("mkdirs " + dir);
        File target = new File(dir, name);
        try (OutputStream out = new FileOutputStream(target)) {
            writeCombined(context, out);
        } catch (IOException | RuntimeException failure) {
            //noinspection ResultOfMethodCallIgnored
            target.delete();
            throw failure;
        }
        return new SavedFile(target.getAbsolutePath(), null);
    }

    private static void writeCombined(Context context, OutputStream stream) throws IOException {
        String intro = "Zaxor bug log export " + new Date() + "\n\n";
        stream.write(intro.getBytes(StandardCharsets.UTF_8));
        List<File> files = logFiles(context);
        List<ExportSummary.LogFile> contents = new ArrayList<>(files.size());
        for (File file : files) contents.add(new ExportSummary.LogFile(file.getName(), read(file)));
        String summary;
        try {
            summary = ExportSummary.build(contents);
        } catch (RuntimeException failure) {
            // A summary bug must not cost the user the export itself.
            summary = "(summary unavailable: " + failure + ")\n";
        }
        stream.write((summary + "\n").getBytes(StandardCharsets.UTF_8));
        if (files.isEmpty()) stream.write("(no log entries yet)\n".getBytes(StandardCharsets.UTF_8));
        for (ExportSummary.LogFile file : contents) {
            stream.write(("----- " + file.name + " -----\n").getBytes(StandardCharsets.UTF_8));
            stream.write(file.text.getBytes(StandardCharsets.UTF_8));
            stream.write('\n');
        }
    }

    private static String read(File file) throws IOException {
        java.io.ByteArrayOutputStream bytes = new java.io.ByteArrayOutputStream((int) Math.min(file.length(), LogStore.MAX_FILE_BYTES * 2));
        copy(file, bytes);
        return new String(bytes.toByteArray(), StandardCharsets.UTF_8);
    }

    /** Main process first; for each process the rotated (older) file before the current one. */
    private static List<File> logFiles(Context context) {
        File dir = new File(context.getFilesDir(), LogStore.DIR);
        File[] files = dir.listFiles((parent, child) -> child.endsWith(".log"));
        List<File> result = new ArrayList<>();
        if (files == null) return result;
        Arrays.sort(files, (left, right) -> sortKey(left.getName()).compareTo(sortKey(right.getName())));
        result.addAll(Arrays.asList(files));
        return result;
    }

    private static String sortKey(String name) {
        boolean rotated = name.endsWith(".1.log");
        String base = name.substring(0, name.length() - (rotated ? ".1.log".length() : ".log".length()));
        return (base.equals("zaxor") ? "0" : "1" + base) + (rotated ? "0" : "1");
    }

    private static void copy(File file, OutputStream out) throws IOException {
        try (InputStream in = new FileInputStream(file)) {
            byte[] buffer = new byte[16 * 1024];
            int read;
            while ((read = in.read(buffer)) != -1) out.write(buffer, 0, read);
        }
    }
}
