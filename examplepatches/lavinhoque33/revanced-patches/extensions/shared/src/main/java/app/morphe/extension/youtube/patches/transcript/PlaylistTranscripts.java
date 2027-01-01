/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.transcript;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.app.Activity;
import android.content.Context;
import android.os.SystemClock;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.CancellationException;

import app.morphe.extension.shared.innertube.utils.AuthUtils;
import app.morphe.extension.shared.requests.Requester;
import app.morphe.extension.shared.ui.CustomDialog;
import app.morphe.extension.shared.ui.Dim;
import app.morphe.extension.shared.ui.SheetBottomDialog;
import app.morphe.extension.shared.utils.DownloadsFolder;
import app.morphe.extension.shared.utils.ExportGuard;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.ghostplay.GhostPlayPatch;
import app.morphe.extension.youtube.patches.utils.requests.PlaylistTranscriptRequest;
import app.morphe.extension.youtube.patches.utils.requests.PlaylistTransport;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.ForegroundPlaylist;
import app.morphe.extension.youtube.shared.ForegroundPlaylist.Watch;
import app.morphe.extension.youtube.shared.PipDismissHelper;
import app.morphe.extension.youtube.utils.ThemeUtils;

/** One foreground export. Only the UI thread starts jobs or clears the active job. */
final class PlaylistTranscripts {
    static final String TITLE = "morphe_transcript_playlist_title";
    private static boolean running;

    private static boolean authorized(Watch watch) {
        var account = AuthUtils.getAccountSnapshot();
        return watch.epoch() == account.getEpoch() && account.isSignedIn() && !account.isIncognito()
                && !GhostPlayPatch.isCurrentVideoGhost() && !GhostPlayPatch.shouldBlockStats(watch.videoId());
    }

    @Nullable
    static Watch current() {
        if (!DownloadsFolder.isSupported() || !Settings.COPY_TRANSCRIPT.get()
                || !TranscriptSearchPatch.isRegularPlayerOpen()) return null;
        Watch watch = ForegroundPlaylist.current();
        return watch != null && authorized(watch) ? watch : null;
    }

    private final Watch target;
    private final Activity activity;
    private final PlaylistTransport transport;
    private final TranscriptFormat format;
    private final boolean timestamps;
    @Nullable private final TranscriptSource preferred;
    private final Locale locale = Requester.getAppLocale();
    private final SheetBottomDialog.SlideDialog dialog;
    private final TextView progress;
    private final ExportGuard guard;
    @Nullable private volatile String loadingVideo;
    private long nextRequest;
    private TranscriptArchive.Result result;

    static void start(Context context, Watch target, TranscriptFormat format,
                      boolean timestamps, @Nullable TranscriptSource preferred) {
        if (running) {
            Utils.showToastShort(str("morphe_transcript_playlist_busy"));
            return;
        }
        Activity activity = Utils.getActivity();
        // Even the same video and playlist can belong to a different watch session now.
        if (target != current() || activity == null || activity.isFinishing() || activity.isDestroyed()) {
            Utils.showToastShort(str("morphe_transcript_playlist_cancelled"));
            return;
        }
        var job = new PlaylistTranscripts(context, activity, target, format, timestamps, preferred);
        job.dialog.show();
        running = true;
        Utils.runOnBackgroundThread(job::run);
    }

    private PlaylistTranscripts(Context context, Activity activity, Watch target, TranscriptFormat format,
                                boolean timestamps, @Nullable TranscriptSource preferred) {
        this.activity = activity;
        this.target = target;
        guard = new ExportGuard(this::allowed, Utils::runOnBackgroundThread);
        transport = new PlaylistTransport(target.epoch(), this::beforeRequest, guard::check);
        this.format = format;
        this.timestamps = timestamps;
        this.preferred = preferred;

        LinearLayout layout = SheetBottomDialog.createMainLayout(context, null);
        layout.setPadding(Dim.dp16, 0, Dim.dp16, Dim.dp16);
        layout.addView(SheetBottomDialog.createTitle(context, str(TITLE), ThemeUtils.getAppForegroundColor()));
        progress = TranscriptViews.createText(context, 16);
        progress.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        progress.setPadding(0, Dim.dp12, 0, Dim.dp16);
        progress.setText(str("morphe_transcript_playlist_listing", 0));
        layout.addView(progress);
        dialog = SheetBottomDialog.createSlideDialog(context, layout, 300);
        layout.addView(CustomDialog.createButton(context, dialog, context.getString(android.R.string.cancel),
                guard::cancel, false, true), LinearLayout.LayoutParams.MATCH_PARENT, Dim.dp48);
        PipDismissHelper.dismissOnPip(dialog, guard::cancel);
    }

    private void run() {
        try {
            var playlist = PlaylistTranscriptRequest.fetch(target.id(), transport,
                    count -> update(str("morphe_transcript_playlist_listing", count)));
            guard.check();
            int total = playlist.videos().size();
            if (total == 0) {
                finish(str("morphe_transcript_playlist_empty"));
                return;
            }

            String title = TranscriptArchive.safeName(playlist.title());
            String name = "Transcripts - " + (title.isEmpty() ? TranscriptArchive.safeName(target.id()) : title)
                    + " - " + System.currentTimeMillis() + ".zip";
            String path = DownloadsFolder.saveStream(Utils.getContext(), CopyTranscript.SAVE_DIRECTORY, name,
                    "application/zip", output -> {
                        result = TranscriptArchive.write(output, playlist.videos(), format, this::load, guard::check,
                                (done, count) -> update(str("morphe_transcript_playlist_progress",
                                        done, total, count)));
                        guard.check();
                        if (result.saved() == 0) throw new EmptyArchive();
                    }, guard);
            if (result.failed() != 0) {
                incomplete(path);
            } else {
                finish(str("morphe_transcript_playlist_saved", result.saved(), result.skipped(), path));
            }
        } catch (CancellationException ex) {
            finish(str("morphe_transcript_playlist_cancelled"));
        } catch (PlaylistTranscriptRequest.RateLimited ex) {
            finish(str("morphe_transcript_playlist_limit"));
        } catch (EmptyArchive ex) {
            if (result.failed() != 0) incomplete(null);
            else finish(str("morphe_transcript_playlist_empty"));
        } catch (Exception ex) {
            // Do not log signed caption URLs or playlist data.
            finish(str("morphe_transcript_playlist_error"));
        }
    }

    private static final class EmptyArchive extends Exception {}

    @Nullable
    private TranscriptArchive.File load(String id) throws Exception {
        if (GhostPlayPatch.shouldBlockStats(id)) return null;
        loadingVideo = id;
        try {
            var captions = CaptionTrackRequest.fetchPlaylistCaptions(id, locale, transport);
            var source = TranscriptArchive.choose(captions.sources(locale), preferred, locale);
            if (source == null) return null;

            var lines = TranscriptLoader.loadLines(source, transport);
            if (lines.isEmpty()) return null;
            String language = source.translated() ? locale.toLanguageTag() : source.track().languageCode();
            // The player chapter markers refer only to the currently playing video.
            return new TranscriptArchive.File(language, format.format(lines, List.of(), timestamps));
        } finally {
            loadingVideo = null;
        }
    }

    private void beforeRequest() {
        guard.check();
        long delay = nextRequest - SystemClock.elapsedRealtime();
        if (delay > 0) SystemClock.sleep(delay);
        guard.check();
        nextRequest = SystemClock.elapsedRealtime() + 1000;
    }

    private boolean allowed() {
        return !dialog.isDismissing() && !activity.isChangingConfigurations()
                && !activity.isFinishing() && !activity.isDestroyed() && authorized(target)
                && (loadingVideo == null || !GhostPlayPatch.shouldBlockStats(loadingVideo));
    }

    private void update(String message) {
        Utils.runOnMainThread(() -> guard.deliver(() -> progress.setText(message)));
    }

    private void incomplete(@Nullable String path) {
        String summary = str("morphe_transcript_playlist_incomplete", result.saved(), result.skipped(),
                result.failed(), result.notAttempted());
        String message = (result.rateLimited() ? str("morphe_transcript_playlist_limit") + "\n" : "")
                + summary + (path == null ? "" : "\n" + str("morphe_transcript_saved", path));
        finish(() -> CustomDialog.create(activity, str(TITLE), message, null, null, () -> {}, null, null, null, true)
                .first.show());
    }

    private void finish(String message) {
        // The general toast helper logs the message, which here may include a private playlist name.
        finish(() -> Toast.makeText(activity, message, Toast.LENGTH_LONG).show());
    }

    private void finish(Runnable show) {
        Utils.runOnMainThread(() -> guard.finish(() -> {
            running = false;
            if (dialog.isShowing()) dialog.dismissWithoutAnimation();
        }, show));
    }
}
