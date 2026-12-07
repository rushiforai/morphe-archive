package dev.srwi.gintype.extension.multiglide;

import android.content.Context;
import dev.srwi.gintype.extension.multiglide.GboardMultiGlideTraceLogger.TraceExportResult;
import dev.srwi.gintype.extension.multiglide.GboardMultiGlideTraceLogger.TraceSink;
import dev.srwi.gintype.extension.multiglide.MultiGlideCorrectionTracker.CorrectionEvent;
import dev.srwi.gintype.extension.multiglide.MultiGlideCorrectionTracker.DecodedWordRecord;
import dev.srwi.gintype.extension.multiglide.MultiGlideInputToken.WordCandidate;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Persistent JSONL logger for MultiGlide user corrections.
 *
 * <p>Stores only corrected words (with their original geometry, touch tokens, context, and tuning)
 * in rolling {@code multiglide_corrections.jsonl} / {@code multiglide_corrections.prev.jsonl}
 * files so unit-test replay suites can reproduce and evaluate fixes.
 */
public final class GboardMultiGlideCorrectionLogger {

    public static final String LOG_TAG = "GboardMultiGlideCorrection";
    static final String CORRECTION_FILE_NAME = "multiglide_corrections.jsonl";
    static final String CORRECTION_BACKUP_NAME = "multiglide_corrections.prev.jsonl";
    private static final long MAX_FILE_BYTES = 1024L * 1024L;

    private static volatile TraceSink customSink = null;
    private static volatile int lastLoggedGeomHash = 0;

    private static final ExecutorService IO_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "multiglide-correction-io");
        t.setDaemon(true);
        return t;
    });

    private GboardMultiGlideCorrectionLogger() {}

    static void setTraceSinkForTesting(TraceSink sink) {
        customSink = sink;
        lastLoggedGeomHash = 0;
    }

    public static boolean isEnabled(Context context) {
        return customSink != null || GboardMultiGlideSettings.isCorrectionLoggingEnabled(context);
    }

    public static void logCorrection(Context context, CorrectionEvent event) {
        if (event == null || event.original == null || !isEnabled(context)) return;
        DecodedWordRecord orig = event.original;
        int geomHash = ensureGeometryLogged(
                context,
                orig.geometry,
                orig.fromNativeLayout,
                orig.kbWidth,
                orig.kbHeight,
                orig.lang);
        String line = buildCorrectionRecordJson(event, geomHash);
        emitLine(context, line);
    }

    private static int ensureGeometryLogged(
            Context context,
            MultiGlideGeometry geometry,
            boolean fromNativeLayout,
            int kbWidth,
            int kbHeight,
            String lang
    ) {
        if (geometry == null || !geometry.isValid()) return 0;
        int hash = GboardMultiGlideTraceLogger.computeGeometryHash(
                geometry, fromNativeLayout, kbWidth, kbHeight, lang);
        if (hash != lastLoggedGeomHash) {
            lastLoggedGeomHash = hash;
            emitLine(context, GboardMultiGlideTraceLogger.buildGeometryRecordJson(
                    System.currentTimeMillis(),
                    hash,
                    geometry,
                    fromNativeLayout,
                    kbWidth,
                    kbHeight,
                    lang));
        }
        return hash;
    }

    static String buildCorrectionRecordJson(CorrectionEvent event, int geomHash) {
        DecodedWordRecord orig = event.original;
        StringBuilder sb = new StringBuilder(1536);
        sb.append("{\"type\":\"correction\",\"ts\":").append(event.correctionTsMs);
        sb.append(",\"delayMs\":").append(event.delayMs);
        sb.append(",\"method\":");
        GboardMultiGlideTraceLogger.appendJsonString(sb, event.method.wireName);
        sb.append(",\"geom\":").append(geomHash);
        sb.append(",\"lang\":");
        GboardMultiGlideTraceLogger.appendJsonString(sb, orig.lang);
        sb.append(",\"activeLangs\":[");
        for (int i = 0; i < orig.activeLangs.size(); i++) {
            if (i > 0) sb.append(',');
            GboardMultiGlideTraceLogger.appendJsonString(sb, orig.activeLangs.get(i));
        }
        sb.append("],\"original\":");
        GboardMultiGlideTraceLogger.appendJsonString(sb, orig.word);
        sb.append(",\"corrected\":");
        GboardMultiGlideTraceLogger.appendJsonString(sb, event.correctedWord);
        sb.append(",\"correctedRank\":").append(event.correctedRank);
        sb.append(",\"prevWord\":");
        GboardMultiGlideTraceLogger.appendJsonString(sb, orig.prevWord);
        sb.append(",\"contextWords\":[");
        for (int i = 0; i < orig.contextWords.size(); i++) {
            if (i > 0) sb.append(',');
            GboardMultiGlideTraceLogger.appendJsonString(sb, orig.contextWords.get(i));
        }
        sb.append("],\"capsMode\":");
        GboardMultiGlideTraceLogger.appendJsonString(sb, orig.capsMode);
        sb.append(",\"capFirst\":").append(orig.capitalizeFirst);
        sb.append(",\"tuning\":{\"beamWidth\":").append(orig.beamWidth);
        sb.append(",\"geoExponent\":");
        GboardMultiGlideTraceLogger.appendRounded3(sb, orig.geoExponent);
        sb.append(",\"freqWeightFloor\":");
        GboardMultiGlideTraceLogger.appendRounded3(sb, orig.freqWeightFloor);
        sb.append(",\"beamFreqWeight\":");
        GboardMultiGlideTraceLogger.appendRounded3(sb, orig.beamFreqWeight);
        sb.append("},\"top\":[");
        for (int i = 0; i < orig.topCandidates.size(); i++) {
            if (i > 0) sb.append(',');
            WordCandidate c = orig.topCandidates.get(i);
            sb.append("{\"w\":");
            GboardMultiGlideTraceLogger.appendJsonString(sb, c.word);
            sb.append(",\"s\":");
            GboardMultiGlideTraceLogger.appendRounded4(sb, c.totalScore);
            sb.append(",\"d\":");
            GboardMultiGlideTraceLogger.appendRounded3(sb, c.spatialScore);
            sb.append('}');
        }
        sb.append("],\"tokens\":");
        GboardMultiGlideTraceLogger.appendTokensArray(sb, orig.tokens);
        sb.append('}');
        return sb.toString();
    }

    public static TraceExportResult readCorrectionsForExport(Context context) {
        if (context == null) {
            return new TraceExportResult("", 0);
        }
        final Context appCtx = context.getApplicationContext() != null
                ? context.getApplicationContext()
                : context;
        try {
            return IO_EXECUTOR.submit(() -> {
                File dir = GboardMultiGlideTraceLogger.resolveTraceDir(appCtx);
                if (dir == null) {
                    return new TraceExportResult("", 0);
                }
                List<String> lines = new ArrayList<>();
                GboardMultiGlideTraceLogger.readLinesInto(
                        new File(dir, CORRECTION_BACKUP_NAME), lines);
                GboardMultiGlideTraceLogger.readLinesInto(
                        new File(dir, CORRECTION_FILE_NAME), lines);
                return GboardMultiGlideTraceLogger.buildTraceExport(
                        lines, 0, System.currentTimeMillis());
            }).get(3, TimeUnit.SECONDS);
        } catch (Throwable ignored) {
            return new TraceExportResult("", 0);
        }
    }

    public static boolean clearCorrectionLogs(Context context) {
        if (context == null) return false;
        final Context appCtx = context.getApplicationContext() != null
                ? context.getApplicationContext()
                : context;
        try {
            return IO_EXECUTOR.submit(() -> {
                File dir = GboardMultiGlideTraceLogger.resolveTraceDir(appCtx);
                boolean ok = true;
                if (dir != null) {
                    File main = new File(dir, CORRECTION_FILE_NAME);
                    if (main.exists()) ok &= main.delete();
                    File backup = new File(dir, CORRECTION_BACKUP_NAME);
                    if (backup.exists()) ok &= backup.delete();
                }
                lastLoggedGeomHash = 0;
                return ok;
            }).get(3, TimeUnit.SECONDS);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void emitLine(Context context, String jsonLine) {
        TraceSink sink = customSink;
        if (sink != null) {
            sink.onLine(context, jsonLine);
            return;
        }
        try {
            GboardMultiGlideTraceLogger.logToLogcatChunked(LOG_TAG, jsonLine);
        } catch (Throwable ignored) {
        }
        if (context != null) {
            final Context appCtx = context.getApplicationContext() != null
                    ? context.getApplicationContext()
                    : context;
            IO_EXECUTOR.execute(() -> appendLineToFile(appCtx, jsonLine));
        }
    }

    private static void appendLineToFile(Context context, String jsonLine) {
        try {
            File dir = GboardMultiGlideTraceLogger.resolveTraceDir(context);
            if (dir == null) return;
            if (!dir.exists() && !dir.mkdirs()) return;

            File logFile = new File(dir, CORRECTION_FILE_NAME);
            if (logFile.exists() && logFile.length() >= MAX_FILE_BYTES) {
                File backup = new File(dir, CORRECTION_BACKUP_NAME);
                if (backup.exists()) {
                    //noinspection ResultOfMethodCallIgnored
                    backup.delete();
                }
                //noinspection ResultOfMethodCallIgnored
                logFile.renameTo(backup);
                lastLoggedGeomHash = 0;
            }
            try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(
                    new FileOutputStream(logFile, true), StandardCharsets.UTF_8))) {
                writer.write(jsonLine);
                writer.newLine();
            }
        } catch (Throwable ignored) {
        }
    }
}
