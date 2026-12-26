/*
 * Forked from https://github.com/SysAdminDoc/HushPinterest at debdac4 (GPL-3.0),
 * modified for HushTumblr (Tumblr), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/HushTelegram at 8c54a1d (GPL-3.0),
 * modified for HushPinterest (Pinterest), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/HushThreads at b141524 (GPL-3.0),
 * modified for HushTelegram (Telegram), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/Hushfacebook at c15d4f79 (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Modified for Hushfacebook (Facebook), 2026.
 * Forked from MorpheApp/morphe-patches (GPL-3.0), by way of
 * icysymmetra/tiktok-patches-for-morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * Imported carrying no notice of its own. Morphe hard forked ReVanced, so parts of
 * this file may originate there.
 */
package app.hushtumblr.extension.shared.settings.preference;

import android.app.ActivityManager;
import android.app.ApplicationExitInfo;
import android.content.ContentValues;
import android.content.ContentResolver;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.SystemClock;
import android.provider.MediaStore;
import android.util.AtomicFile;
import android.database.Cursor;
import android.widget.Toast;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.RejectedExecutionException;

import app.hushtumblr.extension.shared.L10n;
import app.hushtumblr.extension.shared.Logger;
import app.hushtumblr.extension.shared.Utils;
import app.hushtumblr.extension.shared.diagnostics.DiagnosticEvent;
import app.hushtumblr.extension.shared.diagnostics.DiagnosticRedactor;
import app.hushtumblr.extension.shared.diagnostics.ExitTraces;
import app.hushtumblr.extension.shared.settings.BaseSettings;
import app.hushtumblr.extension.shared.settings.HushTumblrPause;

/** Bounded structured event storage and latest sanitized crash storage. */
public final class LogBufferManager {
    /**
     * What clearing says, so a bundle can set its own. Null means the text below, read from
     * {@link L10n} in the phone's language.
     */
    public static volatile CharSequence clearedMessage;
    public static volatile CharSequence nothingToClearMessage;
    public static volatile CharSequence restoredMessage;
    public static volatile CharSequence nothingToRestoreMessage;
    public static volatile CharSequence restoreFailedMessage;

    /**
     * The other sentences the export path says. Each is null until a bundle sets it, and until
     * then the text below is read from {@link L10n}. The saved-file sentence carries the path as
     * %1$s.
     */
    public static volatile CharSequence copiedMessage;
    public static volatile CharSequence exportFailedMessage;
    public static volatile CharSequence noContextMessage;
    public static volatile CharSequence alreadySavingMessage;
    public static volatile CharSequence savedToMessage;
    public static volatile CharSequence couldNotStartMessage;

    private static String say(CharSequence set, String fallback) {
        return set == null ? fallback : set.toString();
    }

    /** The export and clear rows' keys, which a {@link ResultPresenter} places their results by. */
    public static final String EXPORT_ROW_KEY = "action_export_diagnostic_report";
    public static final String CLEAR_ROW_KEY = "action_clear_diagnostic_data";

    /**
     * Shows an export or clear result where it stays readable, under its row. Android 12 and later
     * show two lines of a toast, which a saved file's path or a large-text translation runs past.
     */
    public interface ResultPresenter {
        /**
         * True when it showed [message] for the row with [rowKey]. False leaves it to a toast.
         * [keep] marks a result the reader still needs once a toast is gone, a failure or where a
         * file was saved, which the row can show later when it isn't in view now.
         */
        boolean show(String rowKey, String message, boolean keep);
    }

    /** Set by a bundle that draws results under their rows. Unset, every result is a toast. */
    public static volatile ResultPresenter resultPresenter;

    /** [toastLength] is Toast.LENGTH_SHORT or LENGTH_LONG, for when no presenter shows it. */
    static void tell(String rowKey, String message, boolean keep, int toastLength) {
        Utils.runOnMainThreadNowOrLater(() -> {
            ResultPresenter presenter = resultPresenter;
            if (presenter != null && presenter.show(rowKey, message, keep)) return;
            Utils.showToast(message, toastLength);
        });
    }

    private static final int BUFFER_MAX_CHARS = 250_000;
    private static final int BUFFER_MAX_SIZE = 10_000;
    private static final int CLIPBOARD_MAX_CHARS = 60_000;
    private static final int CRASH_MAX_BYTES = 64_000;
    /** Characters of exit traces in one report: one full trace and most of a second. */
    static final int EXIT_TRACE_MAX_CHARS = 12_000;
    /** The line that ends the traces when they reach {@link #EXIT_TRACE_MAX_CHARS}. */
    private static final String TRACE_CUT = "\n  trace: cut here, the section is at its size cap";
    private static final String CRASH_FILE = "morphe_java_crash_report_v1.txt";

    /**
     * The events, oldest first, and their formatted length. Both are guarded by
     * {@link #CLEAR_UNDO_LOCK}, so the size check every logged line makes is a field read; the
     * concurrent deque this was counted its nodes on each one, all inside the same lock.
     */
    private static final Deque<DiagnosticEvent> logBuffer = new ArrayDeque<>();
    private static int logBufferChars;
    private static final Object CRASH_FILE_LOCK = new Object();
    /**
     * Held only for memory: every logged line waits on it. Clear and Undo do their file work
     * under {@link #CRASH_FILE_LOCK} alone, and {@link #CLEAR_OPERATION} keeps the two apart.
     */
    private static final Object CLEAR_UNDO_LOCK = new Object();
    private static final ReentrantLock CLEAR_OPERATION = new ReentrantLock();
    private static final AtomicBoolean FILE_EXPORT_RUNNING = new AtomicBoolean();
    private static volatile ClearSnapshot lastClear;

    /** Everything the clear row removes, kept in memory until its next tap or settings close. */
    private static final class ClearSnapshot {
        final List<DiagnosticEvent> events;
        final app.hushtumblr.extension.shared.diagnostics.HookStatus.Snapshot hooks;
        final String javaCrash;

        ClearSnapshot(
                List<DiagnosticEvent> events,
                app.hushtumblr.extension.shared.diagnostics.HookStatus.Snapshot hooks,
                String javaCrash
        ) {
            this.events = events;
            this.hooks = hooks;
            this.javaCrash = javaCrash;
        }

        boolean isEmpty() {
            return events.isEmpty() && hooks.isEmpty() && javaCrash.isEmpty();
        }
    }

    public enum UndoResult {
        RESTORED,
        NOTHING_TO_RESTORE,
        FAILED
    }

    private LogBufferManager() {
    }

    public static void appendToLogBuffer(String message) {
        appendEvent(app.hushtumblr.extension.shared.diagnostics.DiagnosticCategory.OTHER,
                "Legacy", "INFO", message);
    }

    public static void appendEvent(
            app.hushtumblr.extension.shared.diagnostics.DiagnosticCategory category,
            String source,
            String level,
            String message
    ) {
        DiagnosticEvent event = new DiagnosticEvent(
                category,
                System.currentTimeMillis(),
                Thread.currentThread().getName(),
                safe(source),
                safe(level),
                safe(message)
        );
        int eventSize = event.format().length();
        synchronized (CLEAR_UNDO_LOCK) {
            logBuffer.addLast(event);
            logBufferChars += eventSize;
            trimLogBufferLocked();
        }
    }

    /** Drops the oldest events until the buffer is within both bounds again. */
    private static void trimLogBufferLocked() {
        while (logBufferChars > BUFFER_MAX_CHARS || logBuffer.size() > BUFFER_MAX_SIZE) {
            DiagnosticEvent removed = logBuffer.pollFirst();
            if (removed == null) return;
            logBufferChars -= removed.format().length();
        }
    }

    /** The events as they stand, oldest first, copied in one step. */
    private static List<DiagnosticEvent> bufferSnapshot() {
        synchronized (CLEAR_UNDO_LOCK) {
            return new ArrayList<>(logBuffer);
        }
    }

    /**
     * Copy quick report. The report is built on a worker and only the copy comes back to the main
     * thread: building it runs the redaction's seven patterns over every buffered event, up to
     * 250,000 characters, and on the main thread that held up the tap that asked for it.
     */
    public static void exportToClipboard() {
        boolean started = Utils.runOnBackgroundThread(() -> {
            String exportText;
            try {
                exportText = clipboardText(CLIPBOARD_MAX_CHARS);
            } catch (Exception ex) {
                clipboardFailed(ex);
                return;
            }
            Utils.runOnMainThread(() -> copyToClipboard(exportText));
        });
        if (!started) {
            tell(EXPORT_ROW_KEY, say(couldNotStartMessage, L10n.t("Couldn't start the report export. Try again shortly.")),
                    true, Toast.LENGTH_LONG);
        }
    }

    /** Puts a built report on the clipboard, on the main thread. */
    private static void copyToClipboard(String exportText) {
        try {
            Utils.setClipboard(exportText);
            tell(EXPORT_ROW_KEY, say(copiedMessage, L10n.t("Diagnostic report copied to the clipboard.")),
                    false, Toast.LENGTH_SHORT);
        } catch (Exception ex) {
            clipboardFailed(ex);
        }
    }

    private static void clipboardFailed(Exception ex) {
        // The exception's own text stays in the log. It can carry a path or a signed URL,
        // and a reader on a phone cannot act on it from a toast.
        tell(EXPORT_ROW_KEY, say(exportFailedMessage, L10n.t("The diagnostic report couldn't be saved. Try again.")),
                true, Toast.LENGTH_LONG);
        Logger.printException(() -> "Failed to export diagnostics", ex);
    }

    public static void exportToFile() {
        Context context = Utils.getContext();
        if (context == null) {
            tell(EXPORT_ROW_KEY, say(noContextMessage, L10n.t("The diagnostic report couldn't be saved yet. Try again in a moment.")),
                    true, Toast.LENGTH_LONG);
            return;
        }
        Context application = context.getApplicationContext();
        final Context app = application == null ? context : application;
        if (!FILE_EXPORT_RUNNING.compareAndSet(false, true)) {
            tell(EXPORT_ROW_KEY, say(alreadySavingMessage, L10n.t("A diagnostic report is already being saved.")),
                    false, Toast.LENGTH_SHORT);
            return;
        }
        try {
            Utils.submitOnBackgroundThread(() -> {
                try {
                    String saved = writeToFile(app, buildExportText());
                    tell(EXPORT_ROW_KEY, String.format(say(savedToMessage, L10n.t("Full report saved to %1$s")),
                            L10n.isolate(saved)), true, Toast.LENGTH_LONG);
                } catch (Exception ex) {
                    tell(EXPORT_ROW_KEY, say(exportFailedMessage, L10n.t("The diagnostic report couldn't be saved. Try again.")),
                            true, Toast.LENGTH_LONG);
                    Logger.printException(() -> "Failed to save diagnostics", ex);
                } finally {
                    FILE_EXPORT_RUNNING.set(false);
                }
                return null;
            });
        } catch (RejectedExecutionException error) {
            FILE_EXPORT_RUNNING.set(false);
            Logger.printException(() -> "Could not start diagnostic export", error);
            tell(EXPORT_ROW_KEY, say(couldNotStartMessage, L10n.t("Couldn't start the report export. Try again shortly.")),
                    true, Toast.LENGTH_LONG);
        }
    }

    /**
     * The writer's folder, as a file manager shows it. On Android 10 and newer that's Download/Morphe
     * in the shared Downloads collection. Before Android 10 that collection can only be written with
     * the storage permission, which the host may not hold, so the report goes to the host's own
     * Download folder on shared storage, which needs none and which a file manager can open.
     */
    public static String fileExportDirectory(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) return Environment.DIRECTORY_DOWNLOADS + "/Morphe";
        return "Android/data/" + context.getPackageName() + "/files/" + Environment.DIRECTORY_DOWNLOADS + "/Morphe";
    }

    static String writeToFile(Context context, String exportText) throws Exception {
        if (context == null) throw new IOException("Application context unavailable");
        String fileName = "morphe-diagnostics-" + fileTimestamp() + "-"
                + Long.toHexString(System.nanoTime()) + ".txt";
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return writeToOwnFolder(context, fileName, exportText);
        ContentResolver resolver = context.getContentResolver();
        ContentValues values = new ContentValues();
        values.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
        values.put(MediaStore.MediaColumns.MIME_TYPE, "text/plain");
        values.put(MediaStore.MediaColumns.RELATIVE_PATH, fileExportDirectory(context));
        values.put(MediaStore.MediaColumns.IS_PENDING, 1);
        Uri pendingUri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
        if (pendingUri == null) throw new IOException("Could not create report file");
        try {
            try (OutputStream output = resolver.openOutputStream(pendingUri, "w")) {
                writeText(output, exportText);
            }
            String savedLocation = providerLocation(resolver, pendingUri);
            values.clear();
            values.put(MediaStore.MediaColumns.IS_PENDING, 0);
            if (resolver.update(pendingUri, values, null, null) != 1) {
                throw new IOException("Could not publish report file");
            }
            return savedLocation;
        } catch (Exception error) {
            deleteIncomplete(resolver, pendingUri, error);
            throw error;
        }
    }

    /**
     * Before Android 10: the report as a file in the host's own Download folder on shared storage,
     * named as {@link #fileExportDirectory} shows it. A write that fails leaves no partial file.
     */
    private static String writeToOwnFolder(Context context, String fileName, String exportText) throws IOException {
        File downloads = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
        if (downloads == null) throw new IOException("Shared storage is unavailable");
        File folder = new File(downloads, "Morphe");
        if (!folder.isDirectory() && !folder.mkdirs()) throw new IOException("Could not create report folder");
        File file = new File(folder, fileName);
        try {
            writeText(new FileOutputStream(file), exportText);
        } catch (IOException | RuntimeException error) {
            if (file.exists() && !file.delete()) error.addSuppressed(new IOException("Could not remove incomplete report"));
            throw error;
        }
        return fileExportDirectory(context) + "/" + fileName;
    }

    private static String providerLocation(ContentResolver resolver, Uri uri) throws IOException {
        try (Cursor cursor = resolver.query(uri,
                new String[]{MediaStore.MediaColumns.DISPLAY_NAME, MediaStore.MediaColumns.RELATIVE_PATH},
                null, null, null)) {
            if (cursor == null || !cursor.moveToFirst()) throw new IOException("Could not read saved report name");
            int column = cursor.getColumnIndex(MediaStore.MediaColumns.DISPLAY_NAME);
            if (column < 0) throw new IOException("Saved report name is unavailable");
            String name = cursor.getString(column);
            if (name == null || name.isEmpty()) throw new IOException("Saved report name is empty");
            int folderColumn = cursor.getColumnIndex(MediaStore.MediaColumns.RELATIVE_PATH);
            if (folderColumn < 0) throw new IOException("Saved report folder is unavailable");
            String folder = cursor.getString(folderColumn);
            if (folder == null || folder.isEmpty()) throw new IOException("Saved report folder is empty");
            return folder + (folder.endsWith("/") ? "" : "/") + name;
        }
    }

    private static void deleteIncomplete(ContentResolver resolver, Uri uri, Exception failure) {
        try {
            if (resolver.delete(uri, null, null) != 1) {
                failure.addSuppressed(new IOException("Could not remove incomplete report"));
            }
        } catch (RuntimeException cleanup) {
            failure.addSuppressed(cleanup);
        }
    }

    private static void writeText(OutputStream output, String report) throws IOException {
        if (output == null) throw new IOException("Could not open report file");
        try (OutputStreamWriter writer = new OutputStreamWriter(output, StandardCharsets.UTF_8)) {
            writer.write(report);
        }
    }

    /**
     * A section of the exported report supplied from outside this library.
     *
     * <p>The patch list and the release check live in the Tumblr extension, and this library
     * cannot name them, so the extension registers what it wants said. A section with no lines is
     * left out.
     */
    public interface ReportSection {
        /** The bracketed heading, without the brackets. */
        String title();

        /** One line per fact, or an empty list to say nothing. */
        List<String> lines();
    }

    private static final List<ReportSection> REPORT_SECTIONS = new CopyOnWriteArrayList<>();

    /** Adds a section after Hook status; a section registered twice is kept once. */
    public static void registerReportSection(ReportSection section) {
        if (section == null || REPORT_SECTIONS.contains(section)) return;
        REPORT_SECTIONS.add(section);
    }

    static void clearReportSectionsForTests() {
        REPORT_SECTIONS.clear();
    }

    public static String buildExportText() {
        Export export = buildExport();
        return export.head + eventsSection(export.events, null);
    }

    /**
     * What Copy quick report puts on the clipboard: the whole report when it fits in
     * [maxChars]. Past that the oldest events go first, so the header and every fixed section
     * arrive whole. Which build, which switches, what stayed in and whether the process ran
     * paused are what a pasted report is read for, and they come before the events. Only a
     * report whose fixed part doesn't fit beside even the shortest note, which takes a long crash
     * trace, is cut, and then at its end.
     */
    static String clipboardText(int maxChars) {
        Export export = buildExport();
        String whole = export.head + eventsSection(export.events, null);
        if (whole.length() <= maxChars) return whole;

        // Room is kept for the longest the note can be, with every event left out.
        int total = export.events.size();
        int budget = maxChars - export.head.length()
                - eventsSection(Collections.<String>emptyList(), droppedNote(total)).length();
        if (budget >= 0) {
            int from = total;
            int used = 0;
            while (from > 0) {
                int cost = export.events.get(from - 1).length() + (used > 0 ? 1 : 0);
                if (used + cost > budget) break;
                used += cost;
                from--;
            }
            return export.head + eventsSection(export.events.subList(from, total), droppedNote(from));
        }

        // The events' heading doesn't fit beside the head, but a line saying they were left out
        // may. The head stays whole whenever it does.
        String allLeftOut = "\nclipboard_note: " + total + " events left out; use Save full report for everything\n";
        if (total > 0 && export.head.length() + allLeftOut.length() <= maxChars) return export.head + allLeftOut;

        // Only a head too long to fit beside that line is cut, at its end, and never between the
        // two halves of a character.
        String cut = "\nclipboard_note: cut at " + maxChars + " characters; use Save full report for everything\n";
        int end = Math.max(0, Math.min(export.head.length(), maxChars - cut.length()));
        if (end > 0 && Character.isHighSurrogate(export.head.charAt(end - 1))) end--;
        return export.head.substring(0, end) + cut;
    }

    private static String droppedNote(int dropped) {
        return "clipboard_note: " + dropped + " older events left out; use Save full report for everything";
    }

    /** The [SELECTED EVENTS] section, with [note] above its column heading, or "" with neither. */
    private static String eventsSection(List<String> events, String note) {
        if (events.isEmpty() && note == null) return "";
        StringBuilder section = new StringBuilder("\n\n[SELECTED EVENTS]\n");
        if (note != null) section.append(note).append('\n');
        section.append("category | timestamp | thread | source | level | message\n");
        for (int i = 0; i < events.size(); i++) {
            if (i > 0) section.append('\n');
            section.append(events.get(i));
        }
        return section.toString();
    }

    /** The report before its events, and the events oldest first, each one redacted. */
    private static final class Export {
        final String head;
        final List<String> events;

        Export(String head, List<String> events) {
            this.head = head;
            this.events = events;
        }
    }

    /**
     * The report in its two parts. Every report asked for has the build's facts, even with nothing
     * logged and no hook missing anything: those facts are what a bug report needs first (#16,
     * #18), and a report used to be withheld until Debug logging had caught something.
     */
    /** Parses the comma-separated diagnostic filter setting into trimmed non-empty category tokens. */
    static Set<String> parseFilterCategories(String value) {
        Set<String> selected = new LinkedHashSet<>();
        if (value == null || value.trim().isEmpty()) return selected;

        for (String token : value.split(",")) {
            String trimmed = token.trim();
            if (!trimmed.isEmpty()) selected.add(trimmed);
        }

        return selected;
    }

    private static Export buildExport() {
        Set<String> selected = parseFilterCategories(BaseSettings.DEBUG_LOG_FILTERS.get());
        boolean includeAll = selected.isEmpty() || selected.contains("all");
        Context context = Utils.getContext();
        String crash = DiagnosticRedactor.redact(readCrashReport(context));

        List<DiagnosticEvent> snapshot = bufferSnapshot();
        List<String> events = new ArrayList<>();
        for (DiagnosticEvent event : snapshot) {
            if (!includeAll && !selected.contains(event.category.value)) continue;
            events.add(DiagnosticRedactor.redact(event.format()));
        }

        // Hook misses are buffered under PATCH_ERRORS, so the table follows the same choice
        // the reader made in "Included diagnostics" rather than printing regardless. It goes
        // through the redactor for the same reason every other section does: the next name put
        // in it may not be a literal.
        // Paused, every family below that reads a setting is bound but takes Tumblr's own path,
        // and a reader of the table has to be told so or it reads as a healthy build that does
        // nothing. A family that reads no setting keeps working and is left unmarked.
        boolean paused = HushTumblrPause.isPaused();
        StringBuilder hooks = new StringBuilder();
        if (includeAll || selected.contains(
                app.hushtumblr.extension.shared.diagnostics.DiagnosticCategory.PATCH_ERRORS.value)) {
            for (String line : app.hushtumblr.extension.shared.diagnostics.HookStatus.report(
                    paused ? " (paused)" : null)) {
                if (hooks.length() > 0) hooks.append('\n');
                hooks.append(DiagnosticRedactor.redact(line));
            }
        }

        StringBuilder report = new StringBuilder();
        report.append("MORPHE DIAGNOSTIC REPORT\n")
                .append("schema: 1\n")
                .append("generated_utc: ").append(utcNow()).append('\n')
                .append("app: ").append(context == null ? "unknown" : context.getPackageName())
                .append(' ').append(Utils.getAppVersionName())
                .append(" (").append(Utils.getAppVersionCode()).append(")\n")
                .append("android: ").append(androidLine()).append('\n')
                .append("abi: ").append(abiLine()).append('\n')
                .append("morphe: ").append(Utils.getPatchesReleaseVersion()).append('\n');
        if (paused) {
            report.append("hushtumblr: paused (")
                    .append(HushTumblrPause.reason().name().toLowerCase(java.util.Locale.ROOT))
                    .append("), every hook a setting controls takes Tumblr's own path, and what was set "
                            + "when patching stays in\n");
        } else {
            report.append("hushtumblr: running\n");
        }
        // Most hooks log nothing without Debug logging, so a report with no events says why.
        report.append("debug_logging: ").append(BaseSettings.DEBUG.get() ? "on" : "off").append('\n');

        if (!crash.isEmpty()) {
            report.append("\n[LATEST JAVA CRASH]\n").append(crash);
        }
        if (hooks.length() > 0) {
            report.append("\n[HOOK STATUS]\n").append(hooks).append('\n');
        }
        // The same choice as Hook status: what the bundle has been told to do is a fact about
        // the patches, and it is what a report from a phone with an override that changed
        // nothing has been missing.
        if (includeAll || selected.contains(
                app.hushtumblr.extension.shared.diagnostics.DiagnosticCategory.PATCH_ERRORS.value)) {
            for (ReportSection section : REPORT_SECTIONS) {
                List<String> lines;
                try {
                    lines = section.lines();
                } catch (Throwable failure) {
                    lines = Collections.singletonList("could not be read: " + failure);
                }
                if (lines == null || lines.isEmpty()) continue;
                report.append("\n[").append(section.title()).append("]\n");
                for (String line : lines) {
                    report.append(DiagnosticRedactor.redact(line)).append('\n');
                }
            }
        }
        String lastExits = lastExitLines(includeAll, selected);
        if (!lastExits.isEmpty()) {
            report.append("\n[LAST EXITS]\n").append(lastExits).append('\n');
        }
        return new Export(report.toString(), events);
    }

    /**
     * The Android API level and version, and which Android user runs the app. A copy in Dual
     * Apps, a second space or a work profile runs as a user other than 0, and a clone is one of the
     * first things a report has to rule in or out (#16); a renamed clone shows on the app line.
     * The user is worked out from the uid, which Android numbers in blocks of 100000 per user.
     */
    static String androidLine() {
        return "API " + Build.VERSION.SDK_INT + " (" + Build.VERSION.RELEASE + "), user "
                + android.os.Process.myUid() / 100_000;
    }

    /**
     * The ABI the host's native code was installed for, whether this process is 64-bit, and what
     * the device supports. An arm64 build running under translation on an x86_64 emulator and the
     * same build on a phone fail differently, and a native crash means something else on each.
     * Every part answers "unknown" rather than stopping the report.
     */
    static String abiLine() {
        String app;
        try {
            Context context = Utils.getContext();
            String nativeDir = context == null ? null : context.getApplicationInfo().nativeLibraryDir;
            app = nativeDir == null ? "unknown" : new File(nativeDir).getName();
        } catch (Throwable unreadable) {
            app = "unknown";
        }
        String process;
        try {
            process = android.os.Process.is64Bit() ? "64-bit" : "32-bit";
        } catch (Throwable unreadable) {
            process = "unknown";
        }
        String device;
        try {
            device = android.text.TextUtils.join(",", Build.SUPPORTED_ABIS);
        } catch (Throwable unreadable) {
            device = "unknown";
        }
        return "app " + app + ", process " + process + ", device " + device;
    }

    /**
     * Why the process went away last time. A Java crash handler sees none of the ways the system
     * ends an app: Android 17 kills one that goes over a RAM-proportional limit and records it as
     * a description like "MemoryLimiter:AnonSwap", and an ANR or a low-memory kill leaves nothing
     * behind either. One line turns an unexplained restart into something a maintainer can act on.
     *
     * <p>The last five, newest first, one line each: a single exit can't show a pattern, such as
     * a memory kill every time a video opens. An ANR, or a native crash from Android 12 on, also
     * gets the stack Android kept with it ({@link ExitTraces}), within
     * {@link #EXIT_TRACE_MAX_CHARS} for the whole section.
     *
     * <p>Read only from API 30, where the history exists at all. It follows the same filter as
     * the hook table, because it is the same kind of evidence.
     */
    private static String lastExitLines(boolean includeAll, Set<String> selected) {
        // Android 8 to 10 keep no exit reasons.
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return "";
        if (!includeAll && !selected.contains(
                app.hushtumblr.extension.shared.diagnostics.DiagnosticCategory.PATCH_ERRORS.value)) {
            return "";
        }
        try {
            Context context = Utils.getContext();
            if (context == null) return "";
            ActivityManager manager =
                    (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
            if (manager == null) return "";
            // Pid 0 means any process, and Tumblr runs several. The most recent record is
            // routinely a background helper the system reaped, which says nothing about why the
            // app went away, so the main process is picked out by name.
            String packageName = context.getPackageName();
            // 0 asks for every record: helpers can fill a short list before five of the main
            // process's own exits are in it.
            List<ApplicationExitInfo> history =
                    manager.getHistoricalProcessExitReasons(packageName, 0, 0);
            if (history == null || history.isEmpty()) return "";
            // Newest first. Each record goes in at its place here, under this method's SDK check:
            // a comparator would read the timestamp from a method of its own that has no check.
            List<ApplicationExitInfo> exits = new ArrayList<>();
            for (ApplicationExitInfo candidate : history) {
                if (!packageName.equals(candidate.getProcessName())) continue;
                int at = 0;
                while (at < exits.size()
                        && exits.get(at).getTimestamp() >= candidate.getTimestamp()) {
                    at++;
                }
                exits.add(at, candidate);
            }
            StringBuilder lines = new StringBuilder();
            int traceChars = 0;
            boolean traceCapped = false;
            for (ApplicationExitInfo exit : exits.subList(0, Math.min(5, exits.size()))) {
                if (lines.length() > 0) lines.append('\n');
                StringBuilder header = new StringBuilder("at: ").append(utcOf(exit.getTimestamp()))
                        .append(", reason: ").append(exitReasonName(exit.getReason()))
                        .append(", status: ").append(exit.getStatus())
                        .append(", importance: ").append(exit.getImportance());
                String description = exit.getDescription();
                if (description != null && !description.isEmpty()) {
                    header.append(", description: ").append(description.replace('\n', ' '));
                }
                // Each line is redacted as it goes in, so the trace budget counts what's shown:
                // redaction can lengthen a line (a blog link becomes "[url omitted]").
                lines.append(DiagnosticRedactor.redact(header.toString()));
                // A freeze or a native crash leaves no Java exception, so the stack Android kept
                // with the record is the only one there is. Indented under its exit, within one
                // budget for the whole section.
                boolean anr = exit.getReason() == ApplicationExitInfo.REASON_ANR;
                boolean nativeCrash = exit.getReason() == ApplicationExitInfo.REASON_CRASH_NATIVE
                        && Build.VERSION.SDK_INT >= 31;
                if (traceCapped || !(anr || nativeCrash)) continue;
                List<String> trace;
                try (InputStream stream = exit.getTraceInputStream()) {
                    if (stream == null) {
                        trace = Collections.singletonList("trace: none kept");
                    } else {
                        trace = anr ? ExitTraces.anr(stream, exit.getPid()) : ExitTraces.nativeCrash(stream);
                    }
                } catch (Throwable unreadable) {
                    trace = Collections.singletonList(
                            "trace: unreadable (" + unreadable.getClass().getSimpleName() + ")");
                }
                for (String traceLine : trace) {
                    String shown = "\n  " + DiagnosticRedactor.redact(traceLine);
                    // Room is kept for the cut line, so the section never passes the cap.
                    if (traceChars + shown.length() + TRACE_CUT.length() > EXIT_TRACE_MAX_CHARS) {
                        lines.append(TRACE_CUT);
                        traceChars += TRACE_CUT.length();
                        traceCapped = true;
                        break;
                    }
                    lines.append(shown);
                    traceChars += shown.length();
                }
            }
            return lines.toString();
        } catch (Throwable unavailable) {
            // A build that cannot answer this is not a build that should fail to export.
            return "";
        }
    }

    private static String exitReasonName(int reason) {
        switch (reason) {
            case 1: return "EXIT_SELF";
            case 2: return "SIGNALED";
            case 3: return "LOW_MEMORY";
            case 4: return "CRASH";
            case 5: return "CRASH_NATIVE";
            case 6: return "ANR";
            case 7: return "INITIALIZATION_FAILURE";
            case 8: return "PERMISSION_CHANGE";
            case 9: return "EXCESSIVE_RESOURCE_USAGE";
            case 10: return "USER_REQUESTED";
            case 11: return "USER_STOPPED";
            case 12: return "DEPENDENCY_DIED";
            case 13: return "OTHER";
            case 14: return "FREEZER";
            case 15: return "PACKAGE_STATE_CHANGE";
            case 16: return "PACKAGE_UPDATED";
            // Android 17: the memory limiter's kill, and an exit the system flagged as abnormal.
            case 17: return "MEMORY_LIMITER";
            case 18: return "ANOMALY";
            case 0: return "UNKNOWN";
            default: return "REASON " + reason;
        }
    }

    /** The same stamp the report header carries, so one report does not hold two formats. */
    private static String utcOf(long epochMillis) {
        return DiagnosticEvent.utc(epochMillis);
    }

    /**
     * The newest events that fit in [maxChars], oldest first. They're counted from the newest
     * back and then written forward once: building the text by inserting each line at its front
     * moved everything already in it, once per event.
     */
    public static String snapshotForCrash(int maxChars) {
        List<DiagnosticEvent> snapshot = bufferSnapshot();
        int from = snapshot.size();
        int length = 0;
        while (from > 0) {
            int size = snapshot.get(from - 1).format().length();
            if (length + size + 1 > maxChars) break;
            length += size + (length > 0 ? 1 : 0);
            from--;
        }
        StringBuilder result = new StringBuilder(length);
        for (int index = from; index < snapshot.size(); index++) {
            if (result.length() > 0) result.append('\n');
            result.append(snapshot.get(index).format());
        }
        return result.toString();
    }

    /** What a report that had to be cut ends with, so a reader knows the end is missing. */
    static final String CRASH_TRUNCATED_MARKER = "\n[report truncated]\n";

    /**
     * Saves [report] as the latest crash. Only the crash file's own lock is taken: the fsync
     * below used to run under the lock every logged line waits on, too.
     */
    public static void persistCrashReport(Context context, String report) throws Exception {
        byte[] bytes = safe(report).getBytes(StandardCharsets.UTF_8);
        if (bytes.length > CRASH_MAX_BYTES) {
            // The header's own claim goes with the cut. The marker at the end said the report
            // was cut while its first lines still said it was complete.
            bytes = safe(report).replaceFirst("(?m)^complete: true$", "complete: false")
                    .getBytes(StandardCharsets.UTF_8);
        }
        int length = Math.min(bytes.length, CRASH_MAX_BYTES);
        if (length < bytes.length) {
            // Cut on a character boundary, with room for a marker at the end: the report opens
            // with "complete: true" and a stack trace can outrun the ceiling on its own, so a
            // file cut in the middle of a byte sequence and claiming to be whole misled the
            // reader twice. The block appended last is the one that goes, and the marker says
            // so; a cut inside a multi-byte character read back as a replacement character.
            byte[] marker = CRASH_TRUNCATED_MARKER.getBytes(StandardCharsets.UTF_8);
            length = Math.max(0, CRASH_MAX_BYTES - marker.length);
            while (length > 0 && (bytes[length] & 0xC0) == 0x80) length--;
            byte[] cut = new byte[length + marker.length];
            System.arraycopy(bytes, 0, cut, 0, length);
            System.arraycopy(marker, 0, cut, length, marker.length);
            bytes = cut;
            length = cut.length;
        }

        synchronized (CRASH_FILE_LOCK) {
            // Found under the lock, so a writer that has to wait for Undo touches no file first.
            AtomicFile atomicFile = crashFile(context);
            FileOutputStream output = null;
            boolean finished = false;
            try {
                output = atomicFile.startWrite();
                output.write(bytes, 0, length);
                output.flush();
                output.getFD().sync();
                atomicFile.finishWrite(output);
                finished = true;
                // Android may only log a failed replacement. Keep Undo until the synchronized
                // report is also the one the AtomicFile reader actually opens.
                try (FileInputStream input = atomicFile.openRead()) {
                    byte[] buffer = new byte[4096];
                    int offset = 0, count;
                    while ((count = input.read(buffer)) != -1) {
                        if (count > length - offset) throw new IOException("Crash report replacement failed");
                        for (int i = 0; i < count; i++) {
                            if (buffer[i] != bytes[offset + i]) throw new IOException("Crash report replacement failed");
                        }
                        offset += count;
                    }
                    if (offset != length) throw new IOException("Crash report replacement failed");
                }
            } catch (Exception exception) {
                if (output != null && !finished) atomicFile.failWrite(output);
                throw exception;
            }
        }
    }

    private static AtomicFile crashFile(Context context) {
        return new AtomicFile(new File(context.getFilesDir(), CRASH_FILE));
    }

    public static String readCrashReport(Context context) {
        if (context == null) return "";

        synchronized (CRASH_FILE_LOCK) {
            AtomicFile atomicFile = crashFile(context);
            // Read through the AtomicFile the report was written with. A process that died in
            // the middle of a write left the last whole report in the .bak file, which openRead()
            // puts back before it opens anything; reading the base file directly read the half
            // written one, or nothing at all, as though no crash had been saved.
            try (FileInputStream input = atomicFile.openRead()) {
                long length = atomicFile.getBaseFile().length();
                if (length <= 0 || length > CRASH_MAX_BYTES) return "";
                byte[] data = new byte[(int) length];
                int offset = 0;
                while (offset < data.length) {
                    int read = input.read(data, offset, data.length - offset);
                    if (read < 0) break;
                    offset += read;
                }
                return new String(data, 0, offset, StandardCharsets.UTF_8);
            } catch (Exception ignored) {
                return "";
            }
        }
    }

    public static void clearLogBuffer() {
        boolean restorable;
        long held;
        CLEAR_OPERATION.lock();
        try {
            // Memory goes in one step, so whatever is logged from here on is the new generation.
            // The crash file is read and deleted after that, with the lock every logged line
            // waits on already free again.
            List<DiagnosticEvent> events;
            app.hushtumblr.extension.shared.diagnostics.HookStatus.Snapshot hooks;
            long began = SystemClock.elapsedRealtime();
            synchronized (CLEAR_UNDO_LOCK) {
                events = new ArrayList<>(logBuffer);
                logBuffer.clear();
                logBufferChars = 0;
                hooks = app.hushtumblr.extension.shared.diagnostics.HookStatus.snapshotAndClear();
            }
            held = SystemClock.elapsedRealtime() - began;
            String javaCrash;
            try {
                javaCrash = takeCrashReport(Utils.getContext());
            } catch (RuntimeException failure) {
                // Storage refused: nothing is cleared, so what memory gave up goes back.
                putBack(events, hooks);
                throw failure;
            }
            ClearSnapshot removed = new ClearSnapshot(events, hooks, javaCrash);
            lastClear = removed.isEmpty() ? null : removed;
            restorable = lastClear != null;
        } finally {
            CLEAR_OPERATION.unlock();
        }
        // Every line logged meanwhile waits on this lock. Said once the lock is free, so the line
        // isn't part of what it measures.
        Logger.printDebug(() -> "Diagnostic data clear held its lock for " + held + " ms");
        // The row's summary says the cleared line itself until the next tap, so only a toast does.
        if (restorable) Utils.showToastShort(say(clearedMessage, L10n.t("Diagnostic data cleared. Tap again to put it back.")));
        else tell(CLEAR_ROW_KEY, say(nothingToClearMessage, L10n.t("There's no diagnostic data to clear.")),
                false, Toast.LENGTH_SHORT);
    }

    /** True while the clear row's next tap can restore what its previous tap removed. */
    public static boolean canUndoClear() {
        // Settings rows are built on the main thread. A status read must not wait for the
        // generation lock while a worker restores and syncs the crash files.
        return lastClear != null;
    }

    /**
     * Lets go of what the last clear removed, for when settings close: the offer to put it back
     * lives on the clear row, and the copy kept for it is up to 250,000 characters of events.
     * Called on the main thread, so a clear or undo still running is left to finish.
     */
    public static void forgetClear() {
        if (!CLEAR_OPERATION.tryLock()) return;
        try {
            lastClear = null;
        } finally {
            CLEAR_OPERATION.unlock();
        }
    }

    /** Restores the most recent clear while retaining events and hook findings recorded since. */
    public static UndoResult undoClear() {
        UndoResult result;
        long held = 0;
        CLEAR_OPERATION.lock();
        try {
            ClearSnapshot saved = lastClear;
            if (saved == null) {
                result = UndoResult.NOTHING_TO_RESTORE;
            } else {
                try {
                    // The file first, outside the lock every logged line waits on. The offer
                    // stays up until all of it is back, so a failed write leaves it for a retry.
                    restoreCrashReportIfMissing(Utils.getContext(), saved.javaCrash);
                    long began = SystemClock.elapsedRealtime();
                    putBack(saved.events, saved.hooks);
                    held = SystemClock.elapsedRealtime() - began;
                    lastClear = null;
                    result = UndoResult.RESTORED;
                } catch (Exception error) {
                    Logger.printException(() -> "Failed to restore cleared diagnostics", error);
                    result = UndoResult.FAILED;
                }
            }
        } finally {
            CLEAR_OPERATION.unlock();
        }
        UndoResult ended = result;
        long lockHeld = held;
        Logger.printDebug(() -> "Diagnostic data undo (" + ended + ") held its lock for " + lockHeld + " ms");

        if (result == UndoResult.RESTORED) {
            tell(CLEAR_ROW_KEY, say(restoredMessage, L10n.t("Diagnostic data put back.")), false, Toast.LENGTH_SHORT);
        } else if (result == UndoResult.NOTHING_TO_RESTORE) {
            tell(CLEAR_ROW_KEY, say(nothingToRestoreMessage,
                    L10n.t("There's no diagnostic data to put back.")), false, Toast.LENGTH_SHORT);
        } else {
            tell(CLEAR_ROW_KEY, say(restoreFailedMessage,
                    L10n.t("Couldn't put back the diagnostic data. Try again.")), true, Toast.LENGTH_LONG);
        }
        return result;
    }

    /** Puts cleared events and hook findings back in front of anything recorded since. */
    private static void putBack(
            List<DiagnosticEvent> events,
            app.hushtumblr.extension.shared.diagnostics.HookStatus.Snapshot hooks
    ) {
        synchronized (CLEAR_UNDO_LOCK) {
            // If the combined buffer is too large, the usual oldest-first bound applies.
            for (int index = events.size() - 1; index >= 0; index--) {
                DiagnosticEvent event = events.get(index);
                logBuffer.addFirst(event);
                logBufferChars += event.format().length();
            }
            trimLogBufferLocked();
            app.hushtumblr.extension.shared.diagnostics.HookStatus.restore(hooks);
        }
    }

    private static void restoreCrashReportIfMissing(Context context, String report) throws Exception {
        if (report.isEmpty()) return;
        if (context == null) throw new IOException("Application context unavailable");
        // A newer crash is better evidence than the one that was cleared. Undo fills only the
        // empty slot so it cannot erase a crash recorded after the first tap.
        synchronized (CRASH_FILE_LOCK) {
            if (!readCrashReport(context).isEmpty()) return;
            persistCrashReport(context, report);
        }
    }

    /** Reads the saved crash and deletes it in one step, so a crash saved between the two stays. */
    private static String takeCrashReport(Context context) {
        if (context == null) return "";
        synchronized (CRASH_FILE_LOCK) {
            String report = readCrashReport(context);
            crashFile(context).delete();
            return report;
        }
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }

    private static String utcNow() {
        return DiagnosticEvent.utc(System.currentTimeMillis());
    }

    /** The stamp every HushTumblr export is named with. UTC, so two exports sort together. */
    public static String fileTimestamp() {
        return FILE_TIMESTAMP.format(Instant.now());
    }

    private static final DateTimeFormatter FILE_TIMESTAMP =
            DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss", Locale.US).withZone(ZoneOffset.UTC);
}
