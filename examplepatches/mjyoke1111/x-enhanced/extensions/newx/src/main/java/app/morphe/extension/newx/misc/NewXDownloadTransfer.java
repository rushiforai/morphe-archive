package app.morphe.extension.newx.misc;

import android.content.Context;
import android.net.Uri;

import androidx.annotation.Nullable;

import java.io.File;
import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BooleanSupplier;

import app.morphe.extension.crimera.downloader.engine.Reservation;
import app.morphe.extension.crimera.downloader.engine.TransferObserver;
import app.morphe.extension.crimera.downloader.engine.TransferOutcome;
import app.morphe.extension.crimera.downloader.engine.TransferRunner;
import app.morphe.extension.crimera.downloader.model.DownloadRequest;
import app.morphe.extension.newx.settings.NewXLogger;

/**
 * Keeps GIF normalization, GIF89a conversion, and M4A audio extraction inside the transfer's
 * completion and cancellation boundary, staging intermediate MP4 downloads in {@code cacheDir} so
 * raw MP4 bytes are never written into a user's live {@code .gif} or {@code .m4a} SAF document.
 */
final class NewXDownloadTransfer implements TransferRunner {
    interface GifProcessor {
        TransferOutcome process(Reservation reservation, BooleanSupplier cancelled);
    }

    interface StagedProcessor {
        TransferOutcome process(
                Reservation reservation,
                @Nullable File stagedSource,
                BooleanSupplier cancelled,
                @Nullable TransferObserver observer
        );
    }

    interface AudioProcessor {
        TransferOutcome process(
                Context context,
                Reservation reservation,
                @Nullable File stagedSource,
                BooleanSupplier cancelled,
                @Nullable TransferObserver observer
        );
    }

    private final TransferRunner transfer;
    private final StagedProcessor gifProcessor;
    @Nullable private final AudioProcessor audioProcessor;
    private final boolean stageToCache;
    private final ConcurrentHashMap<Integer, TransferState> states = new ConcurrentHashMap<>();

    NewXDownloadTransfer(TransferRunner transfer, GifProcessor processor) {
        this.transfer = transfer;
        this.gifProcessor = (reservation, stagedSource, cancelled, observer) ->
                processor.process(reservation, cancelled);
        this.audioProcessor = null;
        this.stageToCache = false;
    }

    NewXDownloadTransfer(
            TransferRunner transfer,
            StagedProcessor gifProcessor,
            @Nullable AudioProcessor audioProcessor
    ) {
        this.transfer = transfer;
        this.gifProcessor = gifProcessor;
        this.audioProcessor = audioProcessor;
        this.stageToCache = true;
    }

    @Override
    public TransferOutcome run(
            Context context,
            Reservation reservation,
            DownloadRequest request,
            int id,
            TransferObserver observer
    ) {
        TransferState state = new TransferState();
        states.put(id, state);
        File stagedFile = null;
        try {
            boolean isGifPostProcess = DownloadRemuxer.isGifMp4(
                    request.url(), reservation.fileName(), reservation.mimeType())
                    || DownloadRemuxer.isGifConversionTarget(
                            request.url(), reservation.fileName(), reservation.mimeType())
                    || DownloadRemuxer.isWebpConversionTarget(
                            request.url(), reservation.fileName(), reservation.mimeType());
            boolean isAudioExtract = audioProcessor != null
                    && MediaAudioExtractor.isAudioExtractTarget(
                            reservation.fileName(), reservation.mimeType());
            boolean shouldStage = stageToCache
                    && (isGifPostProcess || isAudioExtract)
                    && context != null
                    && reservation.documentUri() != null;

            Reservation transferTarget = reservation;
            if (shouldStage) {
                try {
                    stagedFile = File.createTempFile("piko-stage-", ".mp4", context.getCacheDir());
                    transferTarget = new Reservation(
                            Uri.fromFile(stagedFile),
                            reservation.fileName(),
                            "video/mp4"
                    );
                } catch (IOException exception) {
                    NewXLogger.printException(() -> "Could not create staged temp file", exception);
                    return TransferOutcome.failed(exception);
                }
            }

            if (HlsTransfer.isHlsUrl(request.url())) {
                synchronized (state) {
                    state.downloading = false;
                }
                if (isAudioExtract && stagedFile != null) {
                    TransferOutcome hlsOutcome = HlsTransfer.download(
                            context, transferTarget, request, id, observer, () -> state.cancelled);
                    if (state.cancelled) return TransferOutcome.cancelled();
                    if (hlsOutcome == null || hlsOutcome.kind() != TransferOutcome.Kind.SAVED) {
                        return hlsOutcome;
                    }
                    TransferOutcome extracted = audioProcessor.process(
                            context, reservation, stagedFile, () -> state.cancelled, observer);
                    return state.cancelled ? TransferOutcome.cancelled() : extracted;
                }
                TransferOutcome hlsOutcome = HlsTransfer.download(
                        context, reservation, request, id, observer, () -> state.cancelled);
                return state.cancelled ? TransferOutcome.cancelled() : hlsOutcome;
            }

            TransferOutcome outcome = transfer.run(context, transferTarget, request, id, observer);
            synchronized (state) {
                state.downloading = false;
            }
            if (state.cancelled) return TransferOutcome.cancelled();
            if (outcome == null || outcome.kind() != TransferOutcome.Kind.SAVED) return outcome;

            if (isAudioExtract) {
                TransferOutcome extracted = audioProcessor.process(
                        context, reservation, stagedFile, () -> state.cancelled, observer);
                return state.cancelled ? TransferOutcome.cancelled() : extracted;
            }
            if (!isGifPostProcess) {
                return outcome;
            }
            TransferOutcome processed = gifProcessor.process(
                    reservation, stagedFile, () -> state.cancelled, observer);
            return state.cancelled ? TransferOutcome.cancelled() : processed;
        } finally {
            states.remove(id, state);
            if (stagedFile != null && stagedFile.exists() && !stagedFile.delete()) {
                NewXLogger.printInfo(() -> "Could not delete staged download file");
            }
        }
    }

    @Override
    public void cancel(int id) {
        if (id <= 0) return;
        // Only mark an actively running transfer as cancelled; never insert a stale entry after completion.
        TransferState state = states.get(id);
        if (state == null) return;
        synchronized (state) {
            state.cancelled = true;
            // HttpTransfer forgets cancellation on return. Do not leave a new HTTP cancel
            // flag behind when cancellation actually belongs to the remux stage.
            if (state.downloading) transfer.cancel(id);
        }
    }

    /** Visible for tests verifying that completed or unknown transfers do not leak state entries. */
    int activeTransferCount() {
        return states.size();
    }

    private static final class TransferState {
        volatile boolean cancelled;
        boolean downloading = true;
    }
}
