package app.mapsvoice.extension.patchlog;

import static app.mapsvoice.words.Words.t;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.ScrollView;
import android.widget.TextView;

import app.mapsvoice.extension.maps.byd.GpsCounter;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.io.RandomAccessFile;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The "Patch log" patch: when turned on, records the app's log (everything it writes to Android's log, including
 * what the other patches write, and crashes) to a file in the app's own storage, so problems can be checked later.
 *
 * Recording starts when the app starts ({@link PatchLogStarter}). Its menu (BYD Settings, or {@link PatchLogActivity})
 * turns it on or off, shows the log, saves it to the Download folder, shares or clears it.
 */
public final class PatchLog {
    static final String TAG = "PatchLog";
    private static final String PREFS = "app_mapsvoice_patch_log";
    private static final String KEY_ON = "on";
    /** Size of one log file; one older file is kept, so the log is at most twice this. */
    private static final long MAX_BYTES = 2_000_000;
    private static final int THEME = android.R.style.Theme_DeviceDefault_Dialog_Alert;
    private static final Pattern TIME = Pattern.compile("^(\\d\\d-\\d\\d \\d\\d:\\d\\d:\\d\\d\\.\\d\\d\\d)");

    /** Android's complaint about a number that names nothing. Harmless, and it was three quarters of the log in the owner's car. */
    private static final String NOISE = ": Invalid ID 0x00";

    /** The dialog shown last. */
    private static AlertDialog open;
    private static Thread reader;
    private static Process logcat;
    private static OutputStream out;
    private static boolean crashCatcher;

    private PatchLog() {
    }

    /** Turned on by the Patch log patch: it is in BYD Settings. */
    public static boolean patched() {
        return false;
    }

    public static String summary(Context context) {
        return isOn(context) ? "Recording" : "Off";
    }

    public static void openMenu(Activity host) {
        showMenu(host, () -> { });
    }

    // Recording.

    public static boolean isOn(Context context) {
        return prefs(context).getBoolean(KEY_ON, false);
    }

    static void setOn(Context context, boolean on) {
        prefs(context).edit().putBoolean(KEY_ON, on).commit();
        GpsCounter.recording(on);
        if (on) {
            start(context);
        } else {
            write(context.getApplicationContext() != null ? context.getApplicationContext() : context,
                    stamp() + " ----- Patch log turned off -----");
            stop();
        }
    }

    /** Starts recording if it is turned on. Called when the app starts. */
    static synchronized void start(Context context) {
        if (reader != null || !isOn(context)) return;
        Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        catchCrashes(app);
        Thread thread = new Thread(() -> record(app), "PatchLog");
        thread.setDaemon(true);
        reader = thread;
        thread.start();
    }

    static synchronized void stop() {
        reader = null;
        if (logcat != null) logcat.destroy();
        logcat = null;
        closeFile();
    }

    /**
     * Copies the app's log lines (Android only gives an app its own) into the file as they come. After a restart it
     * continues from the last line in the file, so lines written just before a crash are still picked up.
     */
    private static void record(Context app) {
        dir(app).mkdirs();
        String first = lastTime(current(app));
        clearOld(app);
        write(app, stamp() + " ----- " + about(app) + " -----");
        // Android sometimes cuts the log reader off ("read: unexpected EOF!"): start it again, from the last line.
        long pause = 1_000;
        boolean firstRun = true;
        while (reader == Thread.currentThread()) {
            long started = System.currentTimeMillis();
            // The first run starts from the file's last line before this start (or the whole buffer).
            readLog(app, firstRun ? first : lastTime(current(app)));
            firstRun = false;
            if (reader != Thread.currentThread()) break;
            pause = System.currentTimeMillis() - started > 60_000 ? 1_000 : Math.min(pause * 2, 60_000);
            try {
                Thread.sleep(pause);
            } catch (InterruptedException stop) {
                break;
            }
        }
    }

    private static void readLog(Context app, String since) {
        Process process = null;
        try {
            List<String> command = new ArrayList<>();
            command.add("logcat");
            command.add("-v");
            command.add("threadtime");
            if (since != null) {
                command.add("-T");
                command.add(since);
            }
            process = new ProcessBuilder(command).redirectErrorStream(true).start();
            synchronized (PatchLog.class) {
                if (reader != Thread.currentThread()) {
                    process.destroy();
                    return;
                }
                logcat = process;
            }
            BufferedReader lines = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8));
            String line;
            while ((line = lines.readLine()) != null) {
                if (reader != Thread.currentThread()) break;
                if (!line.contains(NOISE)) write(app, line);
            }
        } catch (Throwable error) {
            Log.w(TAG, "log reader stopped", error);
            // No time at the start: the restart continues from the last real log line.
            write(app, "----- Patch log reader stopped: " + error + " (restarting) -----");
        } finally {
            if (process != null) process.destroy();
        }
    }

    /** Writes a crash to the file at once (the app may be gone before its log lines are read). */
    private static synchronized void catchCrashes(Context app) {
        if (crashCatcher) return;
        crashCatcher = true;
        Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> {
            try {
                if (isOn(app)) {
                    StringWriter trace = new StringWriter();
                    error.printStackTrace(new PrintWriter(trace));
                    write(app, stamp() + " ----- CRASH in thread " + thread.getName() + " -----\n" + trace);
                }
            } catch (Throwable ignored) {
                // Never get in the way of the crash itself.
            }
            if (previous != null) previous.uncaughtException(thread, error);
        });
    }

    private static synchronized void write(Context app, String line) {
        try {
            File file = current(app);
            if (out == null) {
                dir(app).mkdirs();
                out = new FileOutputStream(file, true);
            }
            out.write((line + "\n").getBytes(StandardCharsets.UTF_8));
            out.flush();
            if (file.length() > MAX_BYTES) {
                closeFile();
                File older = previous(app);
                if (older.exists()) keepCrash(app, tail(older, Integer.MAX_VALUE));
                older.delete();
                file.renameTo(older);
            }
        } catch (Throwable error) {
            closeFile();
        }
    }

    /** The log clears itself: lines older than {@link LogAge#KEPT_MS} go at each start. The last crash stays. */
    private static synchronized void clearOld(Context app) {
        for (File file : new File[]{previous(app), current(app)}) {
            try {
                if (!file.exists()) continue;
                String log = tail(file, Integer.MAX_VALUE);
                int kept = LogAge.kept(log, System.currentTimeMillis());
                if (kept == 0) continue;
                keepCrash(app, log.substring(0, kept));
                closeFile();
                if (kept == log.length()) {
                    file.delete();
                    continue;
                }
                File shorter = new File(file.getPath() + ".new");
                try (OutputStream stream = new FileOutputStream(shorter)) {
                    stream.write(log.substring(kept).getBytes(StandardCharsets.UTF_8));
                }
                if (!shorter.renameTo(file)) shorter.delete();
            } catch (Throwable error) {
                Log.w(TAG, "old lines not cleared", error);
            }
        }
    }

    /** Lines that go: their last crash is kept in a file of its own, for Last crash. */
    private static void keepCrash(Context app, String going) {
        String crash = LastCrash.find(going);
        if (crash == null) return;
        try (OutputStream stream = new FileOutputStream(crashFile(app))) {
            stream.write(crash.getBytes(StandardCharsets.UTF_8));
        } catch (Throwable error) {
            Log.w(TAG, "crash not kept", error);
        }
    }

    private static File crashFile(Context context) {
        return new File(dir(context), "last-crash.txt");
    }

    /** The last crash, or null: in the log, or from lines that are gone. */
    private static String lastCrash(Context context, String log) {
        String crash = LastCrash.find(log);
        if (crash == null && crashFile(context).exists()) crash = tail(crashFile(context), 64 * 1024);
        return crash == null || crash.isEmpty() ? null : crash;
    }

    private static synchronized void closeFile() {
        try {
            if (out != null) out.close();
        } catch (Throwable ignored) {
        }
        out = null;
    }

    /** The time of the last log line in the file, in logcat's -T format, or null. */
    private static String lastTime(File file) {
        if (!file.exists()) return null;
        String tail = tail(file, 8192);
        String found = null;
        for (String line : tail.split("\n")) {
            Matcher match = TIME.matcher(line);
            if (match.find()) found = match.group(1);
        }
        return found;
    }

    // The log screen.

    /** Its screen goes away: the dialog on it too. */
    static void closeDialog() {
        if (open != null && open.isShowing()) open.dismiss();
        open = null;
    }

    /** The menu of the log screen. [done] runs when the person leaves the screen. */
    static void showMenu(Activity host, Runnable done) {
        boolean on = isOn(host);
        long size = current(host).length() + previous(host).length();
        String[] items = {
                on ? t("Recording: ON  (tap to turn off)") : t("Recording: OFF  (tap to turn on)"),
                t("Last crash"),
                t("View log"),
                t("Save to Download folder"),
                t("Share"),
                t("Clear log"),
        };
        open = new AlertDialog.Builder(host, THEME)
                .setTitle(t("{0} patch log ({1} KB)", appName(host), (size + 1023) / 1024))
                .setItems(items, (dialog, which) -> {
                    switch (which) {
                        case 0:
                            setOn(host, !on);
                            showMenu(host, done);
                            break;
                        case 1:
                            showCrash(host, done);
                            break;
                        case 2:
                            showLog(host, done, THIS_START);
                            break;
                        case 3:
                            saveToDownloads(host, done);
                            break;
                        case 4:
                            share(host, done);
                            break;
                        default:
                            confirmClear(host, done);
                    }
                })
                .setNegativeButton(t("Close"), (dialog, which) -> done.run())
                .setOnCancelListener(dialog -> done.run())
                .show();
    }

    /** Only the last crash, short enough for one photo: in the whole log it is far above the lines of the start after it. */
    private static void showCrash(Activity host, Runnable done) {
        String crash = lastCrash(host, read(host, Integer.MAX_VALUE));
        message(host, done, "Last crash", crash != null ? crash : isOn(host)
                ? "No crash in the log. If the app closed by itself, Android may have closed it."
                : "Recording is off. Turn it on, make the problem happen again, then open this.");
    }

    /** What View log shows; its button goes from one to the next. */
    private static final int THIS_START = 0, EARLIER_TOO = 1, ALL_LINES = 2;

    /** What the patches wrote since the last start (short), or earlier too, or all lines of the app (only the latest: there are many). */
    private static void showLog(Activity host, Runnable done, int what) {
        boolean all = what == ALL_LINES;
        String log = read(host, all ? 64 * 1024 : (int) MAX_BYTES);
        if (what == THIS_START) log = LogAge.lastStart(log);
        CharSequence text = ReadableLog.of(log, all);
        TextView view = new TextView(host);
        view.setText(text.length() == 0 ? t(!log.isEmpty() ? "Nothing from the patches yet." : isOn(host) ? "The log is empty." : "The log is empty. Turn recording on, then restart the app.") : text);
        view.setTextSize(all ? 14 : 17);
        view.setLineSpacing(0, 1.15f);
        // Its own colours: the car's theme gave dark grey on dark grey.
        view.setTextColor(ReadableLog.TEXT);
        view.setBackgroundColor(ReadableLog.BACKGROUND);
        view.setTextIsSelectable(true);
        int pad = (int) (12 * host.getResources().getDisplayMetrics().density);
        view.setPadding(pad, pad, pad, pad);
        ScrollView scroll = new ScrollView(host);
        scroll.setBackgroundColor(ReadableLog.BACKGROUND);
        scroll.setFillViewport(true);
        scroll.addView(view);
        scroll.post(() -> scroll.fullScroll(ScrollView.FOCUS_DOWN));
        open = new AlertDialog.Builder(host, THEME)
                .setTitle(t("Patch log (newest at the end)"))
                .setView(scroll)
                .setPositiveButton(t("Back"), (dialog, which) -> showMenu(host, done))
                .setNegativeButton(t(what == THIS_START ? "Earlier too" : all ? "This start" : "All lines"),
                        (dialog, which) -> showLog(host, done, (what + 1) % 3))
                .setNeutralButton(t("Refresh"), (dialog, which) -> showLog(host, done, what))
                .setOnCancelListener(dialog -> done.run())
                .show();
    }

    private static void saveToDownloads(Activity host, Runnable done) {
        String name = fileName(host);
        byte[] bytes = wholeLog(host);
        String where;
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                ContentResolver resolver = host.getContentResolver();
                ContentValues values = new ContentValues();
                values.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
                values.put(MediaStore.MediaColumns.MIME_TYPE, "text/plain");
                values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
                Uri uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                if (uri == null) throw new IllegalStateException("Android refused the new file");
                try (OutputStream stream = resolver.openOutputStream(uri)) {
                    stream.write(bytes);
                }
                where = "Download/" + name;
            } else {
                File file = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), name);
                try (OutputStream stream = new FileOutputStream(file)) {
                    stream.write(bytes);
                }
                where = file.getPath();
            }
        } catch (Throwable error) {
            // Fall back to the app's own folder on the shared storage (Android/data/<app>/files).
            try {
                File folder = host.getExternalFilesDir(null);
                File file = new File(folder, name);
                try (OutputStream stream = new FileOutputStream(file)) {
                    stream.write(bytes);
                }
                where = t("{0}\n\n(The Download folder refused it: {1})", file.getPath(), error.getMessage());
            } catch (Throwable second) {
                where = null;
                message(host, done, "Save failed", second.toString());
            }
        }
        if (where != null) message(host, done, "Saved", t("The log is saved as:\n{0}", where));
    }

    /** The whole log as a text file (as a message's text it was cut off and hard to read). */
    private static void share(Activity host, Runnable done) {
        try {
            File folder = shareDir(host), file = new File(folder, fileName(host));
            folder.mkdirs();
            // The app that got an earlier one may still be reading it, so only old ones go.
            File[] earlier = folder.listFiles();
            if (earlier != null) for (File one : earlier) {
                if (System.currentTimeMillis() - one.lastModified() > 24 * 60 * 60 * 1000L) one.delete();
            }
            try (OutputStream stream = new FileOutputStream(file)) {
                stream.write(wholeLog(host));
            }
            Uri uri = PatchLogStarter.uri(host, file);
            Intent send = new Intent(Intent.ACTION_SEND)
                    .setType("text/plain")
                    .putExtra(Intent.EXTRA_SUBJECT, appName(host) + " patch log")
                    .putExtra(Intent.EXTRA_STREAM, uri)
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            send.setClipData(ClipData.newRawUri(file.getName(), uri));
            host.startActivity(Intent.createChooser(send, t("Share the log")));
            showMenu(host, done);
        } catch (Throwable error) {
            Log.w(TAG, "not shared", error);
            message(host, done, "Share", "The log couldn't be shared. Use \"Save to Download folder\" instead.");
        }
    }

    private static void confirmClear(Activity host, Runnable done) {
        open = new AlertDialog.Builder(host, THEME)
                .setTitle(t("Clear log"))
                .setMessage(t("Delete the recorded log?"))
                .setPositiveButton(t("Clear"), (dialog, which) -> {
                    synchronized (PatchLog.class) {
                        closeFile();
                        current(host).delete();
                        previous(host).delete();
                        crashFile(host).delete();
                    }
                    showMenu(host, done);
                })
                .setNegativeButton(t("Cancel"), (dialog, which) -> showMenu(host, done))
                .setOnCancelListener(dialog -> done.run())
                .show();
    }

    private static void message(Activity host, Runnable done, String title, String text) {
        open = new AlertDialog.Builder(host, THEME)
                .setTitle(t(title))
                .setMessage(t(text))
                .setPositiveButton(t("Back"), (dialog, which) -> showMenu(host, done))
                .setOnCancelListener(dialog -> done.run())
                .show();
    }

    // Helpers.

    /** The last [limit] bytes of the log (older file first). */
    private static synchronized String read(Context context, int limit) {
        File older = previous(context);
        File newer = current(context);
        long newerSize = newer.length();
        StringBuilder text = new StringBuilder();
        if (newerSize < limit && older.exists()) text.append(tail(older, (int) (limit - newerSize)));
        if (newer.exists()) text.append(tail(newer, limit));
        return text.toString();
    }

    private static String tail(File file, int limit) {
        try (RandomAccessFile in = new RandomAccessFile(file, "r")) {
            long length = in.length();
            long start = Math.max(0, length - limit);
            byte[] bytes = new byte[(int) (length - start)];
            in.seek(start);
            in.readFully(bytes);
            String text = new String(bytes, StandardCharsets.UTF_8);
            if (start > 0) {
                int lineStart = text.indexOf('\n');
                if (lineStart >= 0) text = text.substring(lineStart + 1);
            }
            return text;
        } catch (Throwable error) {
            return "";
        }
    }

    private static byte[] wholeLog(Context context) {
        String log = read(context, Integer.MAX_VALUE), crash = LastCrash.find(log) == null ? lastCrash(context, log) : null;
        return (about(context) + "\n\n" + (crash == null ? "" : "Last crash: " + crash + "\n\n") + log).getBytes(StandardCharsets.UTF_8);
    }

    private static String fileName(Context context) {
        return appName(context).toLowerCase(Locale.ROOT).replace(' ', '-') + "-patch-log-"
                + new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.ROOT).format(new Date()) + ".txt";
    }

    /** The files given to other apps by Share ({@link PatchLogStarter} hands them out). */
    static File shareDir(Context context) {
        return new File(context.getCacheDir(), "patch-log-share");
    }

    private static String about(Context context) {
        String version = "?";
        try {
            version = context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionName;
        } catch (Throwable ignored) {
        }
        return context.getPackageName() + " " + version + " started (Android " + Build.VERSION.RELEASE
                + ", SDK " + Build.VERSION.SDK_INT + ", " + Build.MANUFACTURER + " " + Build.MODEL + ")";
    }

    static String appName(Context context) {
        String name = context.getPackageName();
        if (name.contains("android.apps.maps")) return "Maps";
        try {
            return context.getApplicationInfo().loadLabel(context.getPackageManager()).toString();
        } catch (Throwable error) {
            return "App";
        }
    }

    private static String stamp() {
        return new SimpleDateFormat("MM-dd HH:mm:ss.SSS", Locale.ROOT).format(new Date());
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static File dir(Context context) {
        return new File(context.getFilesDir(), "patch-log");
    }

    private static File current(Context context) {
        return new File(dir(context), "log.txt");
    }

    private static File previous(Context context) {
        return new File(dir(context), "log-old.txt");
    }
}
