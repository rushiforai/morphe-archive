package app.morphe.extension.syncforreddit.ui.feedback.record;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.List;
import java.util.Map;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.settings.CompleteBackups;
import app.morphe.extension.syncforreddit.settings.PrivateSettings;
import app.morphe.extension.syncforreddit.ui.feedback.Problems;
import app.morphe.extension.syncforreddit.ui.search.NativeLens;

/**
 * What is done with a recording once it has stopped.
 *
 * <p>The files are cleaned first and the raw ones taken away, so that nothing offered from here
 * — shared, saved, shown, or named in an issue — has been anywhere near what the reader's own
 * secrets look like. Then Sync's own sheet offers what to do with them, on whichever screen is
 * in front, or on the next one to come to the front where the recording was stopped from the
 * notification with the app in the background.
 */
public final class Finished {
    private static final String REPORT = "Open a report with it";

    private static final String SHARE = "Share the files";

    private static final String SAVE = "Save to Downloads";

    private static final String LOOK = "Look at the log first";

    private static final String ANIMATIONS = "Put animations back to normal";

    private static final String THROW_AWAY = "Throw it away";

    /** Where saved files go, under Downloads. */
    private static final String SAVED_UNDER = "Sync Up";

    /** How much of the log the issue itself carries: its last errors, and no more. */
    private static final int ERROR_LINES = 30;

    private static final int ERROR_CHARACTERS = 1500;

    /** How much of the log is shown on the screen before it is sent. */
    private static final int SHOWN_CHARACTERS = 200_000;

    private static final Handler main = new Handler(Looper.getMainLooper());

    /** One recording's cleaned files, and what is said about them. */
    static final class Ready {
        final File folder;
        final List<File> files;
        final String errors;
        final boolean crashed;

        /** What to say about the video and the moment, or null where there is nothing. */
        @Nullable
        final String cut;

        Ready(File folder, List<File> files, String errors, boolean crashed,
              @Nullable String cut) {
            this.folder = folder;
            this.files = files;
            this.errors = errors;
            this.crashed = crashed;
            this.cut = cut;
        }

        /**
         * A note in the folder once the files are in Downloads. Opening a report saves them,
         * and the sheet comes back afterwards, so Save to Downloads then made a second copy of
         * everything, which Android names with a {@code _1}. A file rather than a field, since
         * the sheet can be offered again after the process has gone. It does not begin with
         * {@code sync-up-}, so it is never one of the files offered.
         */
        File savedNote() {
            return new File(folder, "saved");
        }

        boolean saved() {
            return savedNote().exists();
        }
    }

    @Nullable
    private static volatile Ready ready;

    /** Whether the sheet is owed to the next screen that comes to the front. */
    private static volatile boolean owed;

    private Finished() {}

    /** @return Whether there is a recording that has not been sent or thrown away. */
    public static boolean isWaiting() {
        Ready held = ready;
        if (held == null) {
            held = fromDisk();
        }
        return held != null && held.folder.isDirectory();
    }

    /**
     * The last recording, read back from its files where the process has been away since it
     * was prepared. Only a recording that was cleaned counts: its raw log is gone and its
     * cleaned one is there.
     */
    @Nullable
    private static Ready fromDisk() {
        try {
            Context context = app.morphe.extension.shared.Utils.getContext();
            File[] folders = context == null ? null : Recording.parent(context).listFiles();
            if (folders == null) {
                return null;
            }
            for (File folder : folders) {
                File[] made = folder.listFiles((dir, name) -> name.startsWith("sync-up-"));
                if (made == null || made.length == 0 || new File(folder, "log.txt").exists()) {
                    continue;
                }
                List<File> files = new ArrayList<>();
                File log = null;
                for (File each : made) {
                    files.add(each);
                    if (each.getName().endsWith(".txt")) {
                        log = each;
                    }
                }
                java.util.Collections.sort(files);
                Ready found = new Ready(folder, files, log == null ? "" : errors(log), false,
                        null);
                ready = found;
                return found;
            }
        } catch (Throwable ex) {
            Logger.printDebug(() -> "record: could not find the last recording: " + ex);
        }
        return null;
    }

    /** Offers the last recording again, from the settings row. */
    public static void offerAgain(Activity activity) {
        if (isWaiting()) {
            show(activity);
        }
    }

    /** Cleans the files, then offers them. Called off the drawing thread. */
    static void offer(Context context, File folder, boolean settings, boolean crashed) {
        offer(context, folder, settings, crashed, null, -1, -1);
    }

    /**
     * @param cut    Where the video stopped before the recording did, as the reader was told
     *               it, or null.
     * @param before How long before the video ended the reader said the problem happened, in
     *               milliseconds, -1 where they did not say, or -2 where it was after the
     *               video had stopped.
     * @param span   How long the screen was being recorded, in milliseconds, or -1.
     */
    static void offer(Context context, File folder, boolean settings, boolean crashed,
                      @Nullable String cut, long before, long span) {
        try {
            Ready prepared = prepare(context, folder, settings, crashed, cut, before, span);
            ready = prepared;
            main.post(() -> {
                RecordScreen.refresh();
                Activity front = Recording.inFront();
                if (front != null) {
                    show(front);
                } else {
                    owed = true;
                }
            });
        } catch (Throwable ex) {
            Logger.printInfo(() -> "record: could not prepare the recording: " + ex);
        }
    }

    /** Called as any screen comes to the front. */
    static void whenInFront(Activity activity) {
        if (owed && isWaiting()) {
            owed = false;
            main.post(() -> show(activity));
        }
    }

    // region Cleaning.

    private static Ready prepare(Context context, File folder, boolean settings,
                                 boolean crashed, @Nullable String cut, long before,
                                 long span) throws Exception {
        Scrub scrub = Secrets.of(context);
        String stamp = folder.getName();
        List<File> files = new ArrayList<>();

        // The pieces first, since what the log and the report say depends on the video.
        File screen = new File(folder, "screen.mp4");
        long length = ScreenPieces.join(folder, screen);
        String notes = notes(cut, length, before, span);

        File raw = new File(folder, "log.txt");
        File crash = new File(folder, "crash.txt");
        File log = new File(folder, "sync-up-log-" + stamp + ".txt");
        StringBuilder header = new StringBuilder();
        header.append("Sync Up log, ").append(stamp).append('\n')
                .append(app.morphe.extension.syncforreddit.ui.feedback.Diagnostics.of(context))
                .append("\n\nAccount names, keys, passwords, certificates, and the addresses of "
                        + "servers you run have been taken out.\n\n");
        if (notes != null) {
            header.append(notes).append("\n\n");
        }
        if (crash.isFile()) {
            header.append("--- Sync closed because of this ---\n").append(read(crash))
                    .append('\n');
        }
        write(log, scrub.clean(header + (raw.isFile() ? read(raw) : "")));
        raw.delete();
        crash.delete();
        files.add(log);

        if (screen.isFile() && screen.length() > 0) {
            File named = new File(folder, "sync-up-screen-" + stamp + ".mp4");
            if (screen.renameTo(named)) {
                files.add(named);
            }
        } else {
            screen.delete();
        }

        if (settings) {
            File named = new File(folder, "sync-up-settings-" + stamp + ".json");
            write(named, scrub.clean(settings()));
            files.add(named);
        }

        return new Ready(folder, files, scrub.clean(errors(log)), crashed, notes);
    }

    /**
     * @return What the log and the report say about the video and the moment the reader
     *         marked, or null where there is nothing to say.
     */
    @Nullable
    static String notes(@Nullable String cut, long lengthUs, long before, long span) {
        StringBuilder said = new StringBuilder();
        // Said outright where the start was let go of, since a reader who recorded for three
        // minutes will otherwise wonder where the other two went.
        if (lengthUs > 0 && span > 0 && span - lengthUs / 1000 > 5_000) {
            said.append("The video is the last ").append(clock(lengthUs / 1000)).append(" of ")
                    .append(clock(span)).append(" recorded: only the last minute or so is kept.");
        } else if (lengthUs > 0) {
            said.append("The video is ").append(clock(lengthUs / 1000)).append(" long.");
        }
        if (cut != null) {
            append(said, cut + " The log goes on to the end.");
        }
        if (before == -2) {
            append(said, "You tapped Done after the video had stopped.");
        } else if (before >= 0 && lengthUs > 0) {
            long at = lengthUs / 1000 - before;
            append(said, at < 0
                    ? "You tapped Done before the start of the video."
                    : "You tapped Done at " + clock(at) + " in the video.");
        } else if (before >= 0) {
            append(said, "You tapped Done where the log says so.");
        }
        return said.length() == 0 ? null : said.toString();
    }

    private static void append(StringBuilder said, String more) {
        if (said.length() > 0) {
            said.append(' ');
        }
        said.append(more);
    }

    private static String clock(long ms) {
        long seconds = Math.max(0, ms) / 1000;
        return String.format(java.util.Locale.US, "%d:%02d", seconds / 60, seconds % 60);
    }

    /** The settings as a report may carry them. See {@link ReportSettings}. */
    private static String settings() throws Exception {
        Map<String, ?> stored = t7.z.g("PreferencesBackupFragment").getAll();
        Map<String, ?> whole = PrivateSettings.withoutPrivate(CompleteBackups.withDefaults(stored));
        Map<String, Object> clean = ReportSettings.clean(whole, PrivateSettings::isPrivate);
        JSONObject written = new JSONObject();
        for (Map.Entry<String, Object> each : clean.entrySet()) {
            Object value = each.getValue();
            if (value instanceof Collection) {
                JSONArray among = new JSONArray();
                for (Object one : (Collection<?>) value) {
                    among.put(one);
                }
                written.put(each.getKey(), among);
            } else {
                written.put(each.getKey(), value);
            }
        }
        return written.toString(4);
    }

    /** The last errors the log holds, for the issue itself to carry. */
    private static String errors(File log) {
        Deque<String> kept = new ArrayDeque<>();
        try {
            BufferedReader lines = new BufferedReader(new InputStreamReader(
                    new FileInputStream(log), StandardCharsets.UTF_8));
            try {
                String line;
                while ((line = lines.readLine()) != null) {
                    if (line.contains(" E ") || line.contains("Exception")
                            || line.contains("Error") || line.contains("FATAL")) {
                        kept.addLast(line.length() > 300 ? line.substring(0, 300) + "…" : line);
                        if (kept.size() > ERROR_LINES) {
                            kept.removeFirst();
                        }
                    }
                }
            } finally {
                lines.close();
            }
        } catch (Exception ex) {
            Logger.printInfo(() -> "record: could not read the errors back: " + ex);
        }
        StringBuilder said = new StringBuilder();
        for (String line : kept) {
            said.append(line).append('\n');
        }
        String all = said.toString();
        return all.length() > ERROR_CHARACTERS
                ? all.substring(all.length() - ERROR_CHARACTERS) : all;
    }

    // endregion

    // region The sheet.

    private static void show(Activity activity) {
        Ready held = ready;
        if (held == null) {
            held = fromDisk();
        }
        if (activity == null || held == null) {
            return;
        }
        List<String> choices = new ArrayList<>();
        choices.add(REPORT);
        choices.add(SHARE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && !held.saved()) {
            choices.add(SAVE);
        }
        choices.add(LOOK);
        if (Animations.slowed(activity)) {
            choices.add(ANIMATIONS);
        }
        choices.add(THROW_AWAY);
        Ready offering = held;
        Problems.choose(activity, offering.crashed ? "Sync closed while recording"
                        : "Recording finished", choices.toArray(new String[0]),
                (where, chosen) -> chose(where, offering, chosen));
    }

    private static void chose(Activity where, Ready held, String chosen) {
        if (where == null) {
            return;
        }
        switch (chosen) {
            case REPORT:
                report(where, held);
                break;
            case SHARE:
                share(where, held);
                break;
            case SAVE:
                saveAll(where, held, true);
                break;
            case LOOK:
                look(where, held);
                break;
            case ANIMATIONS:
                // Shown again on coming back, since nothing has been done with the files yet.
                owed = true;
                Animations.open(where, Animations.SCALE_ROW);
                break;
            case THROW_AWAY:
                ready = null;
                Recording.remove(held.folder);
                RecordScreen.refresh();
                say("The recording was thrown away");
                break;
            default:
                break;
        }
    }

    private static void report(Activity where, Ready held) {
        boolean saved = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && saveAll(where, held, false);
        StringBuilder field = new StringBuilder();
        if (saved) {
            field.append("Saved on the phone in Downloads/").append(SAVED_UNDER)
                    .append(". Drag them in here, or tap here and choose them:\n");
        } else {
            field.append("Attach these from Sync Up's Record a problem screen, with Share the "
                    + "files:\n");
        }
        for (File file : held.files) {
            field.append("- ").append(file.getName()).append('\n');
        }
        if (held.cut != null) {
            field.append('\n').append(held.cut).append('\n');
        }
        if (!held.errors.isEmpty()) {
            field.append("\nThe last errors it logged:\n```\n").append(held.errors)
                    .append("```\n");
        }
        Problems.withRecording(field.toString());
        Problems.offerHere(where, Problems.Area.APP, null);
    }

    private static void share(Activity where, Ready held) {
        ArrayList<Uri> handed = new ArrayList<>();
        for (File file : held.files) {
            Uri uri = NativeLens.shareable(where, file);
            if (uri != null) {
                handed.add(uri);
            }
        }
        if (handed.isEmpty()) {
            say("The files could not be handed to another app");
            return;
        }
        try {
            Intent sending = new Intent(handed.size() == 1
                    ? Intent.ACTION_SEND : Intent.ACTION_SEND_MULTIPLE);
            sending.setType(held.files.size() == 1 ? "text/plain" : "*/*");
            if (handed.size() == 1) {
                sending.putExtra(Intent.EXTRA_STREAM, handed.get(0));
            } else {
                sending.putParcelableArrayListExtra(Intent.EXTRA_STREAM, handed);
            }
            android.content.ClipData clip = android.content.ClipData.newRawUri("", handed.get(0));
            for (int at = 1; at < handed.size(); at++) {
                clip.addItem(new android.content.ClipData.Item(handed.get(at)));
            }
            sending.setClipData(clip);
            sending.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            where.startActivity(Intent.createChooser(sending, "Share the recording"));
        } catch (Throwable ex) {
            Logger.printInfo(() -> "record: could not share the files: " + ex);
        }
    }

    /** @return Whether every file was saved. */
    private static boolean saveAll(Activity where, Ready held, boolean thenSay) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            return false;
        }
        if (held.saved()) {
            if (thenSay) {
                say("Already saved to Downloads/" + SAVED_UNDER);
                owed = true;
                whenInFront(where);
            }
            return true;
        }
        boolean all = true;
        for (File file : held.files) {
            all &= save(where, file);
        }
        if (all) {
            try {
                held.savedNote().createNewFile();
            } catch (Exception ex) {
                Logger.printDebug(() -> "record: could not note the files were saved: " + ex);
            }
        }
        if (thenSay) {
            say(all ? "Saved to Downloads/" + SAVED_UNDER : "Not everything could be saved");
            owed = true;
            whenInFront(where);
        }
        return all;
    }

    @androidx.annotation.RequiresApi(Build.VERSION_CODES.Q)
    private static boolean save(Context context, File file) {
        try {
            ContentResolver resolver = context.getContentResolver();
            ContentValues described = new ContentValues();
            described.put(MediaStore.MediaColumns.DISPLAY_NAME, file.getName());
            described.put(MediaStore.MediaColumns.MIME_TYPE, kindOf(file));
            described.put(MediaStore.MediaColumns.RELATIVE_PATH,
                    Environment.DIRECTORY_DOWNLOADS + "/" + SAVED_UNDER);
            Uri made = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, described);
            if (made == null) {
                return false;
            }
            try {
                OutputStream out = resolver.openOutputStream(made);
                InputStream in = new FileInputStream(file);
                try {
                    byte[] buffer = new byte[64 * 1024];
                    int read;
                    while ((read = in.read(buffer)) > 0) {
                        out.write(buffer, 0, read);
                    }
                } finally {
                    in.close();
                    if (out != null) {
                        out.close();
                    }
                }
            } catch (Throwable ex) {
                // An empty file in Downloads is worse than none: it reads as the recording.
                resolver.delete(made, null, null);
                throw ex;
            }
            return true;
        } catch (Throwable ex) {
            Logger.printInfo(() -> "record: could not save " + file.getName() + ": " + ex);
            return false;
        }
    }

    private static String kindOf(File file) {
        String name = file.getName();
        if (name.endsWith(".mp4")) {
            return "video/mp4";
        }
        if (name.endsWith(".json")) {
            return "application/json";
        }
        return "text/plain";
    }

    private static void look(Activity where, Ready held) {
        StringBuilder shown = new StringBuilder();
        for (File file : held.files) {
            if (file.getName().endsWith(".mp4")) {
                shown.append("— ").append(file.getName()).append(", ")
                        .append(file.length() / 1024).append(" KB of video —\n\n");
                continue;
            }
            shown.append("— ").append(file.getName()).append(" —\n");
            String text = read(file);
            shown.append(text.length() > SHOWN_CHARACTERS
                    ? "…\n" + text.substring(text.length() - SHOWN_CHARACTERS) : text);
            shown.append("\n\n");
        }
        TextView words = new TextView(where);
        words.setText(shown);
        words.setTypeface(Typeface.MONOSPACE);
        words.setTextSize(11);
        words.setTextIsSelectable(true);
        int edge = Math.round(16 * where.getResources().getDisplayMetrics().density);
        words.setPadding(edge, edge, edge, edge);
        ScrollView scrolling = new ScrollView(where);
        scrolling.addView(words);
        app.morphe.extension.syncforreddit.ui.feedback.record.OnScreen.show(new AlertDialog.Builder(where)
                .setTitle("What would be sent")
                .setView(scrolling)
                .setPositiveButton("Back", (dialog, which) -> show(where))
                .setOnCancelListener(dialog -> show(where))
                );
    }

    // endregion

    private static void say(String said) {
        main.post(() -> {
            try {
                gb.p.d(app.morphe.extension.syncforreddit.ui.feedback.record.OnScreen.said(said));
            } catch (Throwable ex) {
                Logger.printInfo(() -> "record: " + said);
            }
        });
    }

    private static String read(File file) {
        try {
            InputStream in = new FileInputStream(file);
            try {
                java.io.ByteArrayOutputStream all = new java.io.ByteArrayOutputStream();
                byte[] buffer = new byte[64 * 1024];
                int read;
                while ((read = in.read(buffer)) > 0) {
                    all.write(buffer, 0, read);
                }
                return new String(all.toByteArray(), StandardCharsets.UTF_8);
            } finally {
                in.close();
            }
        } catch (Exception ex) {
            return "";
        }
    }

    private static void write(File file, String text) throws Exception {
        OutputStream out = new FileOutputStream(file, false);
        try {
            out.write(text.getBytes(StandardCharsets.UTF_8));
        } finally {
            out.close();
        }
    }
}
