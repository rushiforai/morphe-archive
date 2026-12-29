/*
 * Forked from https://github.com/SysAdminDoc/Hushfacebook at a788c516 (GPL-3.0),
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
package app.morphe.extension.shared.settings.preference;

import android.app.ActivityManager;
import android.app.ApplicationExitInfo;
import android.content.ContentValues;
import android.content.ContentResolver;
import android.content.Context;
import android.content.pm.InstallSourceInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.AtomicFile;
import android.database.Cursor;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Deque;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.Locale;
import java.util.Set;
import java.util.TimeZone;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.RejectedExecutionException;

import app.morphe.extension.shared.L10n;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.diagnostics.DiagnosticEvent;
import app.morphe.extension.shared.diagnostics.DiagnosticRedactor;
import app.morphe.extension.shared.diagnostics.ExitTraces;
import app.morphe.extension.shared.settings.BaseSettings;
import app.morphe.extension.shared.settings.HushThreadsPause;

/** Bounded structured event storage and latest sanitized crash storage. */
public final class LogBufferManager {
    /**
     * What clearing says, so a bundle can set its own. Null means the text below, read from
     * {@link L10n} in the phone's language.
     */
    public static CharSequence clearedMessage;
    public static CharSequence nothingToClearMessage;
    public static CharSequence restoredMessage;
    public static CharSequence nothingToRestoreMessage;
    public static CharSequence restoreFailedMessage;

    /**
     * The other sentences the export path says. Each is null until a bundle sets it, and until
     * then the text below is read from {@link L10n}. The saved-file sentence carries the path as
     * %1$s.
     */
    public static CharSequence copiedMessage;
    public static CharSequence exportFailedMessage;
    public static CharSequence noContextMessage;
    public static CharSequence alreadySavingMessage;
    public static CharSequence savedToMessage;
    public static CharSequence couldNotStartMessage;

    private static String say(CharSequence set, String fallback) {
        return set == null ? fallback : set.toString();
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
    private static final String NPTH_CRASH_FILE = "morphe_npth_crash_report_v1.txt";

    private static final Deque<DiagnosticEvent> logBuffer = new ConcurrentLinkedDeque<>();
    private static final AtomicInteger logBufferCharSize = new AtomicInteger();
    private static final Object CRASH_FILE_LOCK = new Object();
    /** Held by Clear diagnostic data, its Undo and {@link JavaCrashReport}, so none lands inside another. */
    static final Object CLEAR_UNDO_LOCK = new Object();
    private static final AtomicBoolean FILE_EXPORT_RUNNING = new AtomicBoolean();
    private static ClearSnapshot lastClear;

    /** Everything the clear row removes, kept in memory until its next tap. */
    private static final class ClearSnapshot {
        final List<DiagnosticEvent> events;
        final app.morphe.extension.shared.diagnostics.HookStatus.Snapshot hooks;
        final String javaCrash;
        final String nativeCrash;

        ClearSnapshot(
                List<DiagnosticEvent> events,
                app.morphe.extension.shared.diagnostics.HookStatus.Snapshot hooks,
                String javaCrash,
                String nativeCrash
        ) {
            this.events = events;
            this.hooks = hooks;
            this.javaCrash = javaCrash;
            this.nativeCrash = nativeCrash;
        }

        boolean isEmpty() {
            return events.isEmpty() && hooks.isEmpty()
                    && javaCrash.isEmpty() && nativeCrash.isEmpty();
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
        appendEvent(app.morphe.extension.shared.diagnostics.DiagnosticCategory.OTHER,
                "Legacy", "INFO", message);
    }

    public static void appendEvent(
            app.morphe.extension.shared.diagnostics.DiagnosticCategory category,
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
            int newSize = logBufferCharSize.addAndGet(eventSize);

            while (newSize > BUFFER_MAX_CHARS || logBuffer.size() > BUFFER_MAX_SIZE) {
                DiagnosticEvent removed = logBuffer.pollFirst();
                if (removed == null) return;
                newSize = logBufferCharSize.addAndGet(-removed.format().length());
            }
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
            Utils.showToastLong(say(couldNotStartMessage, L10n.t("Couldn't start the report export. Try again shortly.")));
        }
    }

    /** Puts a built report on the clipboard, on the main thread. */
    private static void copyToClipboard(String exportText) {
        try {
            Utils.setClipboard(exportText);
            Utils.showToastShort(say(copiedMessage, L10n.t("Diagnostic report copied to the clipboard.")));
        } catch (Exception ex) {
            clipboardFailed(ex);
        }
    }

    private static void clipboardFailed(Exception ex) {
        // The exception's own text stays in the log. It can carry a path or a signed URL,
        // and a reader on a phone cannot act on it from a toast.
        Utils.showToastLong(say(exportFailedMessage, L10n.t("The diagnostic report couldn't be saved. Try again.")));
        Logger.printException(() -> "Failed to export diagnostics", ex);
    }

    public static void exportToFile() {
        Context context = Utils.getContext();
        if (context == null) {
            Utils.showToastLong(say(noContextMessage, L10n.t("The diagnostic report couldn't be saved yet. Try again in a moment.")));
            return;
        }
        Context application = context.getApplicationContext();
        final Context app = application == null ? context : application;
        if (!FILE_EXPORT_RUNNING.compareAndSet(false, true)) {
            Utils.showToastShort(say(alreadySavingMessage, L10n.t("A diagnostic report is already being saved.")));
            return;
        }
        try {
            Utils.submitOnBackgroundThread(() -> {
                try {
                    String saved = writeToFile(app, buildExportText());
                    Utils.showToastLong(String.format(say(savedToMessage, L10n.t("Full report saved to %1$s")), L10n.isolate(saved)));
                } catch (Exception ex) {
                    Utils.showToastLong(say(exportFailedMessage, L10n.t("The diagnostic report couldn't be saved. Try again.")));
                    Logger.printException(() -> "Failed to save diagnostics", ex);
                } finally {
                    FILE_EXPORT_RUNNING.set(false);
                }
                return null;
            });
        } catch (RejectedExecutionException error) {
            FILE_EXPORT_RUNNING.set(false);
            Logger.printException(() -> "Could not start diagnostic export", error);
            Utils.showToastLong(say(couldNotStartMessage, L10n.t("Couldn't start the report export. Try again shortly.")));
        }
    }

    static String writeToFile(Context context, String exportText) throws Exception {
        if (context == null) throw new IOException("Application context unavailable");
        String fileName = "morphe-diagnostics-" + fileTimestamp() + "-"
                + Long.toHexString(System.nanoTime()) + ".txt";
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return writeToAppFolder(context, fileName, exportText);
        ContentResolver resolver = context.getContentResolver();
        ContentValues values = new ContentValues();
        values.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
        values.put(MediaStore.MediaColumns.MIME_TYPE, "text/plain");
        values.put(MediaStore.MediaColumns.RELATIVE_PATH,
                Environment.DIRECTORY_DOWNLOADS + "/Morphe");
        values.put(MediaStore.MediaColumns.IS_PENDING, 1);
        Uri pendingUri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
        if (pendingUri == null) throw new IOException("Could not create report file");
        try {
            try (OutputStream output = resolver.openOutputStream(pendingUri, "w")) {
                writeText(output, exportText);
            }
            String savedName = providerDisplayName(resolver, pendingUri);
            values.clear();
            values.put(MediaStore.MediaColumns.IS_PENDING, 0);
            if (resolver.update(pendingUri, values, null, null) != 1) {
                throw new IOException("Could not publish report file");
            }
            return Environment.DIRECTORY_DOWNLOADS + "/Morphe/" + savedName;
        } catch (Exception error) {
            deleteIncomplete(resolver, pendingUri, error);
            throw error;
        }
    }

    /**
     * Android 9 has no Downloads collection in MediaStore, and the shared Download folder takes a
     * storage permission there that Threads may not hold. The report goes into Threads' own folder
     * on shared storage instead, which a file manager or a computer can open without one.
     */
    private static String writeToAppFolder(Context context, String fileName, String exportText) throws IOException {
        File downloads = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
        if (downloads == null) throw new IOException("Shared storage is unavailable");
        File folder = new File(downloads, "Morphe");
        if (!folder.isDirectory() && !folder.mkdirs()) throw new IOException("Could not create report folder");
        File report = new File(folder, fileName);
        try (OutputStream output = new FileOutputStream(report)) {
            writeText(output, exportText);
        } catch (IOException error) {
            if (!report.delete() && report.exists()) {
                error.addSuppressed(new IOException("Could not remove incomplete report"));
            }
            throw error;
        }
        return report.getAbsolutePath();
    }

    private static String providerDisplayName(ContentResolver resolver, Uri uri) throws IOException {
        try (Cursor cursor = resolver.query(uri,
                new String[]{MediaStore.MediaColumns.DISPLAY_NAME}, null, null, null)) {
            if (cursor == null || !cursor.moveToFirst()) throw new IOException("Could not read saved report name");
            int column = cursor.getColumnIndex(MediaStore.MediaColumns.DISPLAY_NAME);
            if (column < 0) throw new IOException("Saved report name is unavailable");
            String name = cursor.getString(column);
            if (name == null || name.isEmpty()) throw new IOException("Saved report name is empty");
            return name;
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
     * <p>The patch list and the release check live in the Threads extension, and this library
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

    /**
     * Every registered section with lines, each under its bracketed heading: Supported links into
     * [appState], the patches' own into [patchState], or nowhere when that one's null. Lines are
     * redacted except Supported links' "host -> state" ones, which name only public domains. A
     * section whose lines can't be read says so; one whose title can't be read stops the report.
     */
    private static void appendReportSections(StringBuilder appState, StringBuilder patchState) {
        for (ReportSection section : REPORT_SECTIONS) {
            boolean always = "SUPPORTED LINKS".equals(section.title());
            if (always ? appState == null : patchState == null) continue;
            List<String> lines;
            try {
                lines = section.lines();
                if (lines == null || lines.isEmpty()) continue;
            } catch (Throwable failure) {
                lines = Collections.singletonList("could not be read: " + failure);
            }
            StringBuilder sectionText = always ? appState : patchState;
            sectionText.append("\n[").append(section.title()).append("]\n");
            for (String line : lines) {
                int arrow = line == null ? -1 : line.lastIndexOf(" -> ");
                String host = arrow < 0 ? "" : line.substring(0, arrow);
                String state = arrow < 0 ? "" : line.substring(arrow + 4);
                boolean domainState = always
                        && host.matches("[\\p{L}\\p{M}\\p{N}_.*-]+")
                        && (state.equals("verified") || state.equals("selected") || state.equals("none") || state.equals("unknown"));
                sectionText.append(domainState ? line : DiagnosticRedactor.redact(line)).append('\n');
            }
        }
    }

    /**
     * The patches' sections, as {@link JavaCrashReport} keeps them: which switches were on. Supported
     * links stays out, since it says nothing about a crash and its hosts would not survive the
     * crash report's own redaction.
     */
    static String patchSectionsText() {
        StringBuilder patchState = new StringBuilder();
        appendReportSections(null, patchState);
        return patchState.toString();
    }

    /** The lines a kept crash report opens with, as {@link JavaCrashReport} writes them. */
    private static final java.util.regex.Pattern CRASH_HEADER_LINE = java.util.regex.Pattern.compile(
            "(schema|complete|app_version_code|patch_build): [\\w=;:.+ -]{0,400}");

    /**
     * A kept crash report as the export shows it. Its header stays as written, since the version
     * code is a package fact and the patch build a literal the patcher embeds: the redactor read the
     * long digit runs a hash can hold as content ids. The rest goes through the redactor again, for
     * a report kept by an older build.
     */
    static String redactCrashReport(String report) {
        int start = 0;
        for (int line = 0; line < 4 && start < report.length(); line++) {
            int end = report.indexOf('\n', start);
            if (end < 0 || !CRASH_HEADER_LINE.matcher(report.substring(start, end)).matches()) break;
            start = end + 1;
        }
        return report.substring(0, start) + DiagnosticRedactor.redact(report.substring(start));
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
    private static Export buildExport() {
        Set<String> selected = LogExportFilterPreference.parse(BaseSettings.DEBUG_LOG_FILTERS.get());
        boolean includeAll = selected.isEmpty() || selected.contains("all");
        String crash = redactCrashReport(readCrashReport(Utils.getContext()));
        String npthCrash = DiagnosticRedactor.redact(readNpthCrashReport(Utils.getContext()));

        List<DiagnosticEvent> snapshot = new ArrayList<>(logBuffer);
        List<String> events = new ArrayList<>();
        for (DiagnosticEvent event : snapshot) {
            if (!includeAll && !selected.contains(event.category.value)) continue;
            events.add(DiagnosticRedactor.redact(event.format()));
        }

        // Hook misses are buffered under PATCH_ERRORS, so the table follows the same choice
        // the reader made in "Included diagnostics" rather than printing regardless. It goes
        // through the redactor for the same reason every other section does: the next name put
        // in it may not be a literal.
        // Paused, every family below that reads a setting is bound but takes Threads' own path,
        // and a reader of the table has to be told so or it reads as a healthy build that does
        // nothing. A family that reads no setting keeps working and is left unmarked.
        boolean paused = HushThreadsPause.isPaused();
        StringBuilder hooks = new StringBuilder();
        if (includeAll || selected.contains(
                app.morphe.extension.shared.diagnostics.DiagnosticCategory.PATCH_ERRORS.value)) {
            for (String line : app.morphe.extension.shared.diagnostics.HookStatus.report(
                    paused ? " (paused)" : null)) {
                if (hooks.length() > 0) hooks.append('\n');
                hooks.append(DiagnosticRedactor.redact(line));
            }
        }

        StringBuilder report = new StringBuilder();
        report.append("MORPHE DIAGNOSTIC REPORT\n")
                .append("schema: 1\n")
                .append("generated_utc: ").append(utcNow()).append('\n')
                .append("app: ").append(Utils.getContext().getPackageName())
                .append(' ').append(Utils.getAppVersionName())
                .append(" (").append(Utils.getAppVersionCode()).append(")\n")
                .append("android: ").append(androidLine()).append('\n')
                .append("abi: ").append(abiLine()).append('\n')
                .append("hushthreads_bundle: ").append(Utils.getPatchesReleaseVersion().isEmpty()
                        ? "unknown" : Utils.getPatchesReleaseVersion()).append('\n')
                .append("patch_build: ").append(Utils.getPatchesBuildIdentity()).append('\n');
        Context context = Utils.getContext();
        String installer = "unknown (not recorded)";
        String initiating = "unknown (API below 30)";
        String originating = "unknown (API below 30)";
        try {
            PackageManager packages = context.getPackageManager();
            if (Build.VERSION.SDK_INT >= 30) {
                InstallSourceInfo source = packages.getInstallSourceInfo(context.getPackageName());
                installer = reportPackageName(source.getInstallingPackageName());
                initiating = reportPackageName(source.getInitiatingPackageName());
                originating = reportPackageName(source.getOriginatingPackageName());
            } else {
                installer = reportPackageName(packages.getInstallerPackageName(context.getPackageName()));
            }
        } catch (Exception unreadable) {
            installer = "unknown (error)";
            if (Build.VERSION.SDK_INT >= 30) initiating = originating = "unknown (error)";
        }
        report.append("installing_package: ").append(installer).append('\n')
                .append("initiating_package: ").append(initiating).append('\n')
                .append("originating_package: ").append(originating).append('\n');
        String signerClass = "unknown (missing current certificates)";
        String signerHashes = "unknown (missing current certificates)";
        try {
            // Query only this installed package. The restored Meta certificate and signing history
            // answer different questions and must never stand in for its current APK signers.
            PackageInfo installed = context.getPackageManager().getPackageInfo(
                    context.getPackageName(), PackageManager.GET_SIGNING_CERTIFICATES);
            Signature[] signers = installed.signingInfo == null ? null
                    : installed.signingInfo.getApkContentsSigners();
            if (signers != null && signers.length > 4) {
                signerClass = signerHashes = "unknown (too many current certificates)";
            } else if (signers != null && signers.length > 0) {
                StringBuilder hashes = new StringBuilder();
                boolean complete = true;
                for (Signature signer : signers) {
                    byte[] certificate = signer == null ? null : signer.toByteArray();
                    if (certificate == null || certificate.length == 0 || certificate.length > 65_536) {
                        complete = false;
                        break;
                    }
                    if (hashes.length() > 0) hashes.append(',');
                    for (byte b : MessageDigest.getInstance("SHA-256").digest(certificate)) {
                        hashes.append(String.format(Locale.ROOT, "%02x", b & 0xff));
                    }
                }
                if (complete) {
                    signerHashes = hashes.toString();
                    // These are the current certificates verified in the declared Threads APKs,
                    // including the API33+ rotation. A match isn't a claim about install method.
                    signerClass = signers.length > 1 ? "multiple current certificates"
                            : signerHashes.equals("5367570bad488d8da6a0fab78d9766a1a4c23c3c70fac0ad2e91c8f0bd58b432")
                            || signerHashes.equals("8f38da6b4dc34b1900353bde4630043198cbe3ef7214151f86679cd000c90500")
                            ? "known Meta Threads certificate" : "non-Meta current certificate";
                } else {
                    signerClass = signerHashes = "unknown (invalid current certificate)";
                }
            }
        } catch (Exception unreadable) {
            signerClass = signerHashes = "unknown (error)";
        }
        report.append("current_signer_classification: ").append(signerClass).append('\n')
                .append("current_signer_sha256: ").append(signerHashes).append('\n');
        if (paused) {
            report.append("hushthreads: paused (")
                    .append(HushThreadsPause.reason().name().toLowerCase(java.util.Locale.ROOT))
                    .append("), every hook a setting controls takes Threads' own path, and what was set "
                            + "when patching stays in\n");
        } else {
            report.append("hushthreads: running\n");
        }
        // Most hooks log nothing without Debug logging, so a report with no events says why.
        report.append("debug_logging: ").append(BaseSettings.DEBUG.get() ? "on" : "off").append('\n');

        // Ported from Hushfacebook 4d1fec1e with the c7059151 combining-mark correction.
        StringBuilder appState = new StringBuilder();
        StringBuilder patchState = new StringBuilder();
        appendReportSections(appState, includeAll || selected.contains(
                app.morphe.extension.shared.diagnostics.DiagnosticCategory.PATCH_ERRORS.value) ? patchState : null);
        report.append(appState);


        if (!crash.isEmpty()) {
            report.append("\n[LATEST JAVA CRASH]\n").append(crash);
        }
        if (!npthCrash.isEmpty()) {
            report.append("\n[LATEST NATIVE CRASH SIGNAL]\n").append(npthCrash);
        }
        if (hooks.length() > 0) {
            report.append("\n[HOOK STATUS]\n").append(hooks).append('\n');
        }
        // The same choice as Hook status: what the bundle has been told to do is a fact about
        // the patches, and it is what a report from a phone with an override that changed
        // nothing has been missing.
        report.append(patchState);
        String lastExits = lastExitLines(includeAll, selected);
        if (!lastExits.isEmpty()) {
            report.append("\n[LAST EXITS]\n").append(lastExits).append('\n');
        }
        return new Export(report.toString(), events);
    }

    private static String reportPackageName(String name) {
        if (name == null) return "unknown (not recorded)";
        if (name.length() > 200 || !name.matches("[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)*")) {
            return "unknown (invalid package name)";
        }
        return name;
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
        // Android 9 and 10 keep no exit reasons.
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return "";
        if (!includeAll && !selected.contains(
                app.morphe.extension.shared.diagnostics.DiagnosticCategory.PATCH_ERRORS.value)) {
            return "";
        }
        try {
            Context context = Utils.getContext();
            if (context == null) return "";
            ActivityManager manager =
                    (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
            if (manager == null) return "";
            // Pid 0 means any process, and Threads runs several. The most recent record is
            // routinely a background helper the system reaped, which says nothing about why the
            // app went away, so the main process is picked out by name.
            String packageName = context.getPackageName();
            // 0 asks for every record: helpers can fill a short list before five of the main
            // process's own exits are in it.
            List<ApplicationExitInfo> history =
                    manager.getHistoricalProcessExitReasons(packageName, 0, 0);
            if (history == null || history.isEmpty()) return "";
            List<ApplicationExitInfo> exits = new ArrayList<>();
            for (ApplicationExitInfo candidate : history) {
                if (packageName.equals(candidate.getProcessName())) exits.add(candidate);
            }
            Collections.sort(exits, (a, b) -> Long.compare(b.getTimestamp(), a.getTimestamp()));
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
                // redaction can lengthen a line (a profile link becomes "[url omitted]").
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
    static String utcOf(long epochMillis) {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US);
        format.setTimeZone(TimeZone.getTimeZone("UTC"));
        return format.format(new Date(epochMillis));
    }

    public static String snapshotForCrash(int maxChars) {
        List<DiagnosticEvent> snapshot = new ArrayList<>(logBuffer);
        StringBuilder result = new StringBuilder();
        for (int index = snapshot.size() - 1; index >= 0; index--) {
            String line = snapshot.get(index).format();
            if (result.length() + line.length() + 1 > maxChars) break;
            if (result.length() > 0) result.insert(0, '\n');
            result.insert(0, line);
        }
        return result.toString();
    }

    public static void persistCrashReport(Context context, String report) throws Exception {
        persistCrashReport(context, CRASH_FILE, report);
    }

    public static void persistNpthCrashReport(Context context, String report) throws Exception {
        persistCrashReport(context, NPTH_CRASH_FILE, report);
    }

    /** What a report that had to be cut ends with, so a reader knows the end is missing. */
    static final String CRASH_TRUNCATED_MARKER = "\n[report truncated]\n";

    private static void persistCrashReport(Context context, String fileName, String report) throws Exception {
        synchronized (CLEAR_UNDO_LOCK) {
            persistCrashReportLocked(context, fileName, report);
        }
    }

    /** Writes while the diagnostic generation lock is already held. */
    private static void persistCrashReportLocked(Context context, String fileName, String report)
            throws Exception {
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
        AtomicFile atomicFile = new AtomicFile(new File(context.getFilesDir(), fileName));

        synchronized (CRASH_FILE_LOCK) {
            FileOutputStream output = null;
            try {
                output = atomicFile.startWrite();
                output.write(bytes, 0, length);
                output.flush();
                output.getFD().sync();
                atomicFile.finishWrite(output);
            } catch (Exception exception) {
                if (output != null) atomicFile.failWrite(output);
                throw exception;
            }
        }
    }

    public static String readCrashReport(Context context) {
        return readCrashReport(context, CRASH_FILE);
    }

    public static String readNpthCrashReport(Context context) {
        return readCrashReport(context, NPTH_CRASH_FILE);
    }

    private static String readCrashReport(Context context, String fileName) {
        if (context == null) return "";
        AtomicFile atomicFile = new AtomicFile(new File(context.getFilesDir(), fileName));

        synchronized (CRASH_FILE_LOCK) {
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
        synchronized (CLEAR_UNDO_LOCK) {
            Context context = Utils.getContext();
            ClearSnapshot removed = new ClearSnapshot(
                    new ArrayList<>(logBuffer),
                    app.morphe.extension.shared.diagnostics.HookStatus.snapshotAndClear(),
                    readCrashReport(context),
                    readNpthCrashReport(context)
            );
            clearLogBufferData();
            clearCrashReports(context);
            lastClear = removed.isEmpty() ? null : removed;
            restorable = lastClear != null;
        }
        Utils.showToastShort(restorable
                ? say(clearedMessage, L10n.t("Diagnostic data cleared. Tap again to put it back."))
                : say(nothingToClearMessage, L10n.t("There's no diagnostic data to clear.")));
    }

    /**
     * A Clear that took the Java crash [written] along puts back [replacement] on Undo instead:
     * {@link JavaCrashReport} gives a report back when the process lived on past its exception.
     */
    static void replaceClearedCrash(String written, String replacement) {
        synchronized (CLEAR_UNDO_LOCK) {
            ClearSnapshot cleared = lastClear;
            if (cleared == null || !cleared.javaCrash.equals(written)) return;
            ClearSnapshot replaced = new ClearSnapshot(cleared.events, cleared.hooks, replacement, cleared.nativeCrash);
            lastClear = replaced.isEmpty() ? null : replaced;
        }
    }

    /** True while the clear row's next tap can restore what its previous tap removed. */
    public static boolean canUndoClear() {
        synchronized (CLEAR_UNDO_LOCK) {
            return lastClear != null;
        }
    }

    /** Restores the most recent clear while retaining events and hook findings recorded since. */
    public static UndoResult undoClear() {
        UndoResult result;
        synchronized (CLEAR_UNDO_LOCK) {
            ClearSnapshot saved = lastClear;
            if (saved == null) {
                result = UndoResult.NOTHING_TO_RESTORE;
            } else {
                try {
                    Context context = Utils.getContext();
                    restoreCrashReportIfMissing(context, CRASH_FILE, saved.javaCrash);
                    restoreCrashReportIfMissing(context, NPTH_CRASH_FILE, saved.nativeCrash);
                    restoreLogBufferData(saved.events);
                    app.morphe.extension.shared.diagnostics.HookStatus.restore(saved.hooks);
                    lastClear = null;
                    result = UndoResult.RESTORED;
                } catch (Exception error) {
                    Logger.printException(() -> "Failed to restore cleared diagnostics", error);
                    result = UndoResult.FAILED;
                }
            }
        }

        if (result == UndoResult.RESTORED) {
            Utils.showToastShort(say(restoredMessage, L10n.t("Diagnostic data put back.")));
        } else if (result == UndoResult.NOTHING_TO_RESTORE) {
            Utils.showToastShort(say(nothingToRestoreMessage,
                    L10n.t("There's no diagnostic data to put back.")));
        } else {
            Utils.showToastLong(say(restoreFailedMessage,
                    L10n.t("Couldn't put back the diagnostic data. Try again.")));
        }
        return result;
    }

    private static void clearLogBufferData() {
        while (!logBuffer.isEmpty()) {
            DiagnosticEvent removed = logBuffer.pollFirst();
            if (removed != null) logBufferCharSize.addAndGet(-removed.format().length());
        }
    }

    private static void restoreLogBufferData(List<DiagnosticEvent> saved) {
        // Older saved events go in front of anything recorded after the clear. If the combined
        // buffer is too large, the usual oldest-first bound applies.
        for (int index = saved.size() - 1; index >= 0; index--) {
            DiagnosticEvent event = saved.get(index);
            logBuffer.addFirst(event);
            logBufferCharSize.addAndGet(event.format().length());
        }
        while (logBufferCharSize.get() > BUFFER_MAX_CHARS || logBuffer.size() > BUFFER_MAX_SIZE) {
            DiagnosticEvent removed = logBuffer.pollFirst();
            if (removed == null) break;
            logBufferCharSize.addAndGet(-removed.format().length());
        }
    }

    private static void restoreCrashReportIfMissing(
            Context context,
            String fileName,
            String report
    ) throws Exception {
        if (report.isEmpty()) return;
        if (context == null) throw new IOException("Application context unavailable");
        // A newer crash is better evidence than the one that was cleared. Undo fills only the
        // empty slot so it cannot erase a crash recorded after the first tap.
        synchronized (CRASH_FILE_LOCK) {
            if (!readCrashReport(context, fileName).isEmpty()) return;
            persistCrashReportLocked(context, fileName, report);
        }
    }

    private static void clearCrashReports(Context context) {
        if (context == null) return;
        synchronized (CRASH_FILE_LOCK) {
            new AtomicFile(new File(context.getFilesDir(), CRASH_FILE)).delete();
            new AtomicFile(new File(context.getFilesDir(), NPTH_CRASH_FILE)).delete();
        }
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }

    private static String utcNow() {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US);
        format.setTimeZone(TimeZone.getTimeZone("UTC"));
        return format.format(new Date());
    }

    /** The stamp every HushThreads export is named with. UTC, so two exports sort together. */
    public static String fileTimestamp() {
        SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US);
        format.setTimeZone(TimeZone.getTimeZone("UTC"));
        return format.format(new Date());
    }
}
