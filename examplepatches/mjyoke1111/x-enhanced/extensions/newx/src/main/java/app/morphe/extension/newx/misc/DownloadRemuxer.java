package app.morphe.extension.newx.misc;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.DocumentsContract;

import androidx.annotation.Nullable;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;
import java.util.concurrent.CancellationException;
import java.util.function.BooleanSupplier;

import app.morphe.extension.crimera.downloader.engine.Reservation;
import app.morphe.extension.crimera.downloader.engine.TransferObserver;
import app.morphe.extension.crimera.downloader.engine.TransferOutcome;
import app.morphe.extension.newx.settings.NewXLogger;
import app.morphe.extension.newx.utils.NewXUtils;

/**
 * Rewrites freshly saved GIF-class MP4 downloads with the device muxer (piko-newx#122).
 *
 * <p>X serves GIFs in its {@code Twitter-vork} container, which some Samsung Gallery
 * builds reject even though other players accept it. The rewrite copies the compressed samples
 * unchanged into a standard framework-written MP4 and replaces the saved file in place. Nothing
 * is decoded and no NAL data is touched: bundled Media3 extracts compressed samples for
 * Android's MediaMuxer without depending on the host app's Media3 classes.
 *
 * <p>The new container is built in the app cache first
 * and the saved document is only truncated after that container is complete; a failure before
 * the write-back leaves the original file in place. When Enable logging is on, attempts are
 * reported to {@code Download/piko-download-log.txt} for on-device testing.
 */
public final class DownloadRemuxer {
    private static final int COPY_BUFFER_SIZE = 64 * 1024;
    private static final Object LOG_LOCK = new Object();

    private final Context context;

    DownloadRemuxer(Context context) {
        this.context = context;
    }

    /** X's tweet_video CDN namespace identifies GIFs, unlike MP4 MIME or missing audio. */
    static boolean isGifSourceUrl(@Nullable String sourceUrl) {
        if (sourceUrl == null) return false;
        try {
            URI source = new URI(sourceUrl);
            if (!("https".equalsIgnoreCase(source.getScheme())
                    || "http".equalsIgnoreCase(source.getScheme()))) return false;
            if (!"video.twimg.com".equalsIgnoreCase(source.getHost())) return false;
            String path = source.getRawPath();
            if (path == null || !path.startsWith("/tweet_video/")) return false;
            String name = path.substring("/tweet_video/".length());
            return name.length() > 4 && name.indexOf('/') < 0
                    && name.toLowerCase(Locale.ROOT).endsWith(".mp4");
        } catch (URISyntaxException exception) {
            return false;
        }
    }

    static boolean isGifMp4(@Nullable String sourceUrl, @Nullable String fileName,
                            @Nullable String mimeType) {
        boolean mp4 = "video/mp4".equalsIgnoreCase(mimeType)
                || (fileName != null && fileName.toLowerCase(Locale.ROOT).endsWith(".mp4"));
        return mp4 && isGifSourceUrl(sourceUrl);
    }

    static boolean isGifConversionTarget(@Nullable String sourceUrl, @Nullable String fileName,
                                         @Nullable String mimeType) {
        return isAnimatedGifTarget(fileName, mimeType) && isGifSourceUrl(sourceUrl);
    }

    static boolean isWebpConversionTarget(@Nullable String sourceUrl, @Nullable String fileName,
                                          @Nullable String mimeType) {
        return isAnimatedWebpTarget(fileName, mimeType) && isGifSourceUrl(sourceUrl);
    }

    static boolean isAnimatedGifTarget(@Nullable String fileName, @Nullable String mimeType) {
        return "image/gif".equalsIgnoreCase(mimeType)
                || (fileName != null && fileName.toLowerCase(Locale.ROOT).endsWith(".gif"));
    }

    static boolean isAnimatedWebpTarget(@Nullable String fileName, @Nullable String mimeType) {
        return "image/webp".equalsIgnoreCase(mimeType)
                || (fileName != null && fileName.toLowerCase(Locale.ROOT).endsWith(".webp"));
    }

    private enum RewriteMode {
        REMUX_MP4,
        ANIMATED_GIF,
        ANIMATED_WEBP
    }

    TransferOutcome remux(Reservation reservation, BooleanSupplier cancelled) {
        return remux(reservation, null, cancelled, null);
    }

    TransferOutcome remux(
            Reservation reservation,
            @Nullable File stagedSource,
            BooleanSupplier cancelled,
            @Nullable TransferObserver observer
    ) {
        StringBuilder report = NewXLogger.isLoggingEnabled() ? new StringBuilder(1024) : null;
        if (report != null) {
            report.append("\n--- ").append(DownloadDebugLog.timestamp()).append('\n')
                    .append("download: ").append(reservation.fileName())
                    .append(" (").append(reservation.mimeType()).append(")\n");
        }

        Uri documentUri = reservation.documentUri();
        RewriteMode mode;
        if (isAnimatedGifTarget(reservation.fileName(), reservation.mimeType())) {
            mode = RewriteMode.ANIMATED_GIF;
        } else if (isAnimatedWebpTarget(reservation.fileName(), reservation.mimeType())) {
            mode = RewriteMode.ANIMATED_WEBP;
        } else {
            mode = RewriteMode.REMUX_MP4;
        }
        TransferOutcome outcome;
        if (documentUri == null) {
            if (report != null) report.append("status: remux skipped — the saved file has no document URI\n");
            outcome = TransferOutcome.saved();
        } else {
            outcome = rewrite(documentUri, stagedSource, mode, report, cancelled, observer);
        }
        if (report != null) {
            synchronized (LOG_LOCK) {
                DownloadDebugLog.append(context, report.toString());
            }
        }
        return outcome;
    }

    private TransferOutcome rewrite(
            Uri documentUri,
            @Nullable File stagedSource,
            RewriteMode mode,
            @Nullable StringBuilder report,
            BooleanSupplier cancelled,
            @Nullable TransferObserver observer
    ) {
        boolean isAnimatedConversion = mode != RewriteMode.REMUX_MP4;
        long startedAt = System.currentTimeMillis();
        File temporary = null;
        boolean writeBackStarted = false;
        try {
            checkCancelled(cancelled);
            if (report != null) {
                if (stagedSource != null) {
                    appendStagedSourceSummary(stagedSource, report);
                } else {
                    appendSourceSummary(documentUri, report);
                }
            }

            String tempPrefix = mode == RewriteMode.ANIMATED_GIF
                    ? "piko-gif-"
                    : (mode == RewriteMode.ANIMATED_WEBP ? "piko-webp-" : "piko-remux-");
            String tempSuffix = mode == RewriteMode.ANIMATED_GIF
                    ? ".gif"
                    : (mode == RewriteMode.ANIMATED_WEBP ? ".webp" : ".mp4");
            temporary = File.createTempFile(tempPrefix, tempSuffix, context.getCacheDir());
            if (mode == RewriteMode.ANIMATED_GIF) {
                NewXUtils.runOnUiThread(() -> NewXInAppNotification.tryShow("Converting GIF\u2026"));
                convertToTemporaryGif(documentUri, stagedSource, temporary, report, cancelled, observer);
            } else if (mode == RewriteMode.ANIMATED_WEBP) {
                NewXUtils.runOnUiThread(() -> NewXInAppNotification.tryShow("Converting WebP\u2026"));
                convertToTemporaryWebp(documentUri, stagedSource, temporary, report, cancelled, observer);
            } else {
                muxToTemporaryFile(documentUri, stagedSource, temporary, report, cancelled);
            }
            long containerBytes = temporary.length();
            if (report != null) {
                String label = mode == RewriteMode.ANIMATED_GIF
                        ? "gif-convert: wrote "
                        : (mode == RewriteMode.ANIMATED_WEBP ? "webp-convert: wrote " : "remux: wrote ");
                report.append(label)
                        .append(containerBytes)
                        .append(" bytes into a temporary file\n");
            }

            checkCancelled(cancelled);
            try (InputStream input = new FileInputStream(temporary);
                 OutputStream output = openForRewrite(context.getContentResolver(), documentUri)) {
                writeBackStarted = true;
                copyIntoDocument(input, output, containerBytes, cancelled);
            }

            Long sizeOnDevice = documentSize(documentUri);
            requireMatchingSize(containerBytes, sizeOnDevice);
            if (report != null) {
                String statusPrefix = mode == RewriteMode.ANIMATED_GIF
                        ? "status: converted to GIF in "
                        : (mode == RewriteMode.ANIMATED_WEBP
                                ? "status: converted to animated WebP in "
                                : "status: remuxed in ");
                report.append(statusPrefix)
                        .append(System.currentTimeMillis() - startedAt)
                        .append(" ms — the saved file was replaced");
                if (sizeOnDevice == null) {
                    report.append('\n');
                } else {
                    report.append(" (verified ").append(sizeOnDevice).append(" bytes)\n");
                }
            }
            return TransferOutcome.saved();
        } catch (CancellationException exception) {
            if (report != null) report.append("status: remux cancelled — download engine will discard the document\n");
            return TransferOutcome.cancelled();
        } catch (IOException | RuntimeException | OutOfMemoryError throwable) {
            // For MP4 remux with staged source, fall back to copying the original MP4 so the
            // user still gets their download. Never write raw MP4 bytes into a .gif or .webp destination.
            Throwable failure = throwable;
            if (!isAnimatedConversion && !writeBackStarted && stagedSource != null && stagedSource.length() > 0) {
                try {
                    checkCancelled(cancelled);
                    try (InputStream input = new FileInputStream(stagedSource);
                         OutputStream output = openForRewrite(context.getContentResolver(), documentUri)) {
                        copyIntoDocument(input, output, stagedSource.length(), cancelled);
                    }
                    if (report != null) {
                        report.append("status: remux failed — the original MP4 was copied unchanged\n")
                                .append("error: ").append(describe(failure)).append('\n');
                    }
                    NewXLogger.printException(() -> "Download remux failed; kept original MP4", failure);
                    return TransferOutcome.saved();
                } catch (CancellationException cancelEx) {
                    return TransferOutcome.cancelled();
                } catch (IOException | RuntimeException copyFailure) {
                    failure = copyFailure;
                }
            }
            boolean failTransfer = writeBackStarted || isAnimatedConversion || stagedSource != null;
            if (report != null) {
                report.append(failTransfer
                        ? "status: GIF post-processing failed — download engine will discard the document\n"
                        : "status: remux failed — the original file was kept unchanged\n");
                report.append("error: ").append(describe(failure)).append('\n');
            }
            Throwable logged = failure;
            String errorMessage = mode == RewriteMode.ANIMATED_GIF
                    ? "GIF conversion failed"
                    : (mode == RewriteMode.ANIMATED_WEBP
                            ? "Animated WebP conversion failed"
                            : "Download remux failed");
            NewXLogger.printException(() -> errorMessage, logged);
            return failTransfer ? TransferOutcome.failed(failure) : TransferOutcome.saved();
        } finally {
            if (temporary != null && !temporary.delete()) {
                NewXLogger.printInfo(() -> "Could not delete the remux temporary file");
            }
        }
    }

    private void convertToTemporaryWebp(
            Uri documentUri,
            @Nullable File stagedSource,
            File temporary,
            @Nullable StringBuilder report,
            BooleanSupplier cancelled,
            @Nullable TransferObserver observer
    ) throws IOException {
        int qualityTier = AnimatedWebpEncoder.configuredQualityTierSafe();
        AnimatedWebpEncoder.CancellationCheck cancelCheck = cancelled::getAsBoolean;
        AnimatedWebpEncoder.ProgressCallback progress = observer == null
                ? null
                : (completed, total) -> observer.onProgress(completed, total);
        File source = stagedSource != null
                ? stagedSource
                : copySourceToCache(documentUri, report, cancelled);
        try (OutputStream out = new BufferedOutputStream(new FileOutputStream(temporary), COPY_BUFFER_SIZE)) {
            AnimatedWebpEncoder.encodeFromMp4(source, out, qualityTier, cancelCheck, report, progress);
        } finally {
            if (stagedSource == null) {
                deleteCachedSource(source);
            }
        }
    }

    private void convertToTemporaryGif(
            Uri documentUri,
            @Nullable File stagedSource,
            File temporary,
            @Nullable StringBuilder report,
            BooleanSupplier cancelled,
            @Nullable TransferObserver observer
    ) throws IOException {
        Mp4ToGifConverter.ProgressCallback progress = observer == null
                ? null
                : (completed, total) -> observer.onProgress(completed, total);
        if (stagedSource != null) {
            Mp4ToGifConverter.convert(stagedSource, temporary, report, cancelled, progress);
            return;
        }
        File cachedSource = copySourceToCache(documentUri, report, cancelled);
        try {
            Mp4ToGifConverter.convert(cachedSource, temporary, report, cancelled, progress);
        } finally {
            deleteCachedSource(cachedSource);
        }
    }

    private void muxToTemporaryFile(
            Uri documentUri,
            @Nullable File stagedSource,
            File temporary,
            @Nullable StringBuilder report,
            BooleanSupplier cancelled
    ) throws IOException {
        if (stagedSource != null) {
            Media3GifRemuxer.remux(stagedSource, temporary, report, cancelled);
            return;
        }
        File cachedSource = copySourceToCache(documentUri, report, cancelled);
        try {
            Media3GifRemuxer.remux(cachedSource, temporary, report, cancelled);
        } finally {
            deleteCachedSource(cachedSource);
        }
    }

    private void appendStagedSourceSummary(File stagedSource, StringBuilder report) {
        report.append("source[staged]: ").append(stagedSource.length()).append(" bytes");
        byte[] header = new byte[64];
        int length = 0;
        try (InputStream input = new FileInputStream(stagedSource)) {
            while (length < header.length) {
                int read = input.read(header, length, header.length - length);
                if (read <= 0) break;
                length += read;
            }
        } catch (IOException | RuntimeException ignored) {
        }
        String ftyp = parseFtyp(header, length);
        if (ftyp != null) {
            report.append(", ").append(ftyp);
        }
        report.append('\n');
    }

    private File copySourceToCache(Uri documentUri, @Nullable StringBuilder report,
                                    BooleanSupplier cancelled) throws IOException {
        File cachedSource = File.createTempFile("piko-remux-source-", ".mp4", context.getCacheDir());
        boolean copied = false;
        try {
            Long sourceBytes = documentSize(documentUri);
            long expectedSourceBytes = sourceBytes == null || sourceBytes <= 0L ? -1L : sourceBytes;
            try (InputStream input = context.getContentResolver().openInputStream(documentUri);
                 OutputStream output = new FileOutputStream(cachedSource)) {
                if (input == null) throw new FileNotFoundException("Cannot read the source document");
                copyIntoDocument(input, output, expectedSourceBytes, cancelled);
            }
            long cachedBytes = cachedSource.length();
            if (cachedBytes == 0) throw new IOException("The cached source is empty");
            if (report != null) {
                report.append("extractor[media3]: cached ").append(cachedBytes)
                        .append(" bytes unchanged");
                report.append(sourceBytes == null ? " (source size unavailable)\n" : " (source size verified)\n");
            }
            copied = true;
            return cachedSource;
        } finally {
            if (!copied) deleteCachedSource(cachedSource);
        }
    }

    private static void deleteCachedSource(@Nullable File cachedSource) {
        if (cachedSource != null && !cachedSource.delete()) {
            NewXLogger.printInfo(() -> "Could not delete the remux source cache file");
        }
    }

    private void appendSourceSummary(Uri documentUri, StringBuilder report) {
        Long size = documentSize(documentUri);
        report.append("source: ").append(size == null ? "size unknown" : size + " bytes");
        String ftyp = readFtyp(documentUri);
        if (ftyp != null) {
            report.append(", ").append(ftyp);
        }
        report.append('\n');
    }

    static void copyIntoDocument(InputStream input, OutputStream output, long expectedBytes,
                                 BooleanSupplier cancelled) throws IOException {
        byte[] buffer = new byte[COPY_BUFFER_SIZE];
        long copied = 0;
        int read;
        while ((read = input.read(buffer)) > 0) {
            checkCancelled(cancelled);
            output.write(buffer, 0, read);
            copied += read;
        }
        if (expectedBytes > 0 && copied != expectedBytes) {
            throw new IOException("Copied " + copied + " of " + expectedBytes + " bytes");
        }
        checkCancelled(cancelled);
    }

    static OutputStream openForRewrite(ContentResolver resolver, Uri documentUri)
            throws IOException {
        OutputStream output;
        try {
            output = resolver.openOutputStream(documentUri, "wt");
        } catch (IllegalArgumentException | FileNotFoundException primaryError) {
            output = resolver.openOutputStream(documentUri, "w");
        }
        if (output == null) {
            output = resolver.openOutputStream(documentUri, "w");
        }
        if (output == null) {
            throw new FileNotFoundException("The provider did not open " + documentUri);
        }
        return output;
    }

    static void requireMatchingSize(long expectedBytes, @Nullable Long actualBytes) throws IOException {
        if (actualBytes != null && actualBytes != expectedBytes) {
            throw new IOException("Expected " + expectedBytes + " bytes after remux, found " + actualBytes);
        }
    }

    private static void checkCancelled(BooleanSupplier cancelled) {
        if (cancelled.getAsBoolean()) throw new CancellationException("GIF remux cancelled");
    }

    @Nullable
    private Long documentSize(Uri documentUri) {
        try (Cursor cursor = context.getContentResolver().query(
                documentUri,
                new String[]{DocumentsContract.Document.COLUMN_SIZE},
                null,
                null,
                null
        )) {
            if (cursor != null && cursor.moveToFirst() && !cursor.isNull(0)) {
                long size = cursor.getLong(0);
                return size > 0L ? size : null;
            }
        } catch (RuntimeException exception) {
            NewXLogger.printException(() -> "Could not read the saved file size", exception);
        }
        return null;
    }

    @Nullable
    private String readFtyp(Uri documentUri) {
        byte[] header = new byte[64];
        int length = 0;
        try (InputStream input = context.getContentResolver().openInputStream(documentUri)) {
            if (input == null) {
                return null;
            }
            while (length < header.length) {
                int read = input.read(header, length, header.length - length);
                if (read <= 0) {
                    break;
                }
                length += read;
            }
        } catch (IOException | RuntimeException exception) {
            return null;
        }
        return parseFtyp(header, length);
    }

    /** Describes an ISO-BMFF ftyp box from a file's first bytes, or null when absent. */
    @Nullable
    static String parseFtyp(byte[] header, int length) {
        if (length < 16) {
            return null;
        }
        long boxSize = readUint32(header, 0);
        if (boxSize < 16 || !isAscii(header, 4, "ftyp")) {
            return null;
        }
        StringBuilder description = new StringBuilder(64);
        description.append("ftyp=").append(ascii(header, 8, 4))
                .append(" minor=0x").append(Long.toHexString(readUint32(header, 12)));
        int available = (int) Math.min(boxSize - 16, Math.min(length, header.length) - 16);
        if (available >= 4) {
            description.append(" compatible=");
            for (int offset = 0; offset + 4 <= available; offset += 4) {
                if (offset > 0) {
                    description.append(',');
                }
                description.append(ascii(header, 16 + offset, 4));
            }
        }
        return description.toString();
    }

    private static String describe(Throwable throwable) {
        String message = throwable.getMessage();
        return throwable.getClass().getSimpleName() + (message == null ? "" : ": " + message);
    }

    private static long readUint32(byte[] bytes, int offset) {
        return ((long) (bytes[offset] & 0xFF) << 24)
                | ((bytes[offset + 1] & 0xFF) << 16)
                | ((bytes[offset + 2] & 0xFF) << 8)
                | (bytes[offset + 3] & 0xFF);
    }

    private static boolean isAscii(byte[] bytes, int offset, String expected) {
        for (int index = 0; index < expected.length(); index++) {
            if ((bytes[offset + index] & 0xFF) != expected.charAt(index)) {
                return false;
            }
        }
        return true;
    }

    private static String ascii(byte[] bytes, int offset, int size) {
        StringBuilder builder = new StringBuilder(size);
        for (int index = 0; index < size; index++) {
            char value = (char) (bytes[offset + index] & 0xFF);
            builder.append(value >= ' ' && value < 0x7F ? value : '.');
        }
        return builder.toString();
    }
}
