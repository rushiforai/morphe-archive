/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */

package me.toidicakhia.extension.locket.camera;

import android.app.Activity;
import android.app.Dialog;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMetadataRetriever;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import java.io.File;
import java.util.Arrays;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.BiConsumer;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.ui.LocketUiKit;

final class LocketVideoTrim {
    private static final String TAG = "LocketVideoTrim";
    private static final int PREVIEW_EDGE_PX = 480;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService PREVIEWS = Executors.newSingleThreadExecutor(r -> {
        Thread thread = new Thread(r, "locket-video-trim-preview");
        thread.setDaemon(true);
        return thread;
    });

    private final Activity activity;
    private final Dialog dialog;
    private final LinearLayout body;
    private final TextView loading;
    private final TextView confirm;
    private final BiConsumer<File, Range> onConfirm;
    private File source;
    private Frames frames;
    private ImageView preview;
    private Bitmap shownFrame;
    private Future<?> loadingTask;
    private Future<?> previewTask;
    private int previewRequest;
    private int startFrame;
    private int endFrame;
    private Edge startEdge;
    private Edge endEdge;

    static LocketVideoTrim show(Activity activity, BiConsumer<File, Range> onConfirm) {
        if (!LocketUiKit.isActivityAlive(activity)) {
            return null;
        }
        LocketVideoTrim editor = new LocketVideoTrim(activity, onConfirm);
        return LocketUiKit.showIfAlive(activity, editor.dialog) ? editor : null;
    }

    private LocketVideoTrim(Activity activity, BiConsumer<File, Range> onConfirm) {
        this.activity = activity;
        this.onConfirm = onConfirm;
        body = LocketUiKit.createModalBody(activity);
        body.addView(LocketUiKit.createModalTitle(activity, "locket.trim_video"));
        loading = LocketUiKit.createModalSubtitle(activity, "locket.loading_video_frames");
        body.addView(loading);

        LinearLayout actions = new LinearLayout(activity);
        actions.setGravity(Gravity.END);
        body.addView(actions);
        actions.addView(LocketUiKit.buildModalButton(activity, "locket.cancel", LocketUiKit.BUTTON_TEXT_SECONDARY,
                this::dismissIfShowing));
        confirm = LocketUiKit.buildModalButton(activity, "locket.use_video", LocketUiKit.BUTTON_PRIMARY, this::submit);
        confirm.setVisibility(View.GONE);
        actions.addView(confirm);
        dialog = LocketUiKit.createDarkDialog(activity, body);
        dialog.setOnDismissListener(ignored -> closeSource());
    }

    boolean dismissIfShowing() {
        if (!dialog.isShowing()) {
            return false;
        }
        dialog.dismiss();
        return true;
    }

    void setLoadingTask(Future<?> task) {
        loadingTask = task;
    }

    void setSource(File file, Frames videoFrames) {
        loadingTask = null;
        if (!dialog.isShowing() || !LocketUiKit.isActivityAlive(activity)) {
            deleteSource(file);
            return;
        }
        source = file;
        frames = videoFrames;
        endFrame = frames.timesUs.length - 1;

        body.removeView(loading);
        preview = new ImageView(activity);
        preview.setScaleType(ImageView.ScaleType.FIT_CENTER);
        preview.setBackgroundColor(LocketUiKit.COLOR_BG);
        int previewHeight = Math.min(220, activity.getResources().getConfiguration().screenHeightDp / 3);
        LinearLayout.LayoutParams previewParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LocketUiKit.dp(activity, previewHeight));
        previewParams.topMargin = LocketUiKit.dp(activity, 12);
        body.addView(preview, 1, previewParams);
        startEdge = new Edge(true);
        endEdge = new Edge(false);
        body.addView(startEdge.container, 2);
        body.addView(endEdge.container, 3);
        startEdge.update(startFrame);
        endEdge.update(endFrame);
        confirm.setVisibility(View.VISIBLE);
        requestPreview(startFrame);
    }

    private void setBoundary(boolean start, int frame) {
        if (start) {
            startFrame = Math.max(0, Math.min(frame, endFrame));
            startEdge.update(startFrame);
            requestPreview(startFrame);
        } else {
            endFrame = Math.min(frames.timesUs.length - 1, Math.max(frame, startFrame));
            endEdge.update(endFrame);
            requestPreview(endFrame);
        }
    }

    private final class Edge {
        final LinearLayout container = new LinearLayout(activity);
        final TextView label;
        final SeekBar scrubber = new SeekBar(activity);
        final boolean start;

        Edge(boolean start) {
            this.start = start;
            container.setOrientation(LinearLayout.VERTICAL);
            label = LocketUiKit.createModalSubtitle(activity, title());
            container.addView(label);

            LinearLayout controls = new LinearLayout(activity);
            controls.setGravity(Gravity.CENTER_VERTICAL);
            container.addView(controls);
            controls.addView(stepButton(-1, "−", "locket.previous_video_frame"));
            controls.addView(scrubber, new LinearLayout.LayoutParams(0, LocketUiKit.dp(activity, 48), 1));
            controls.addView(stepButton(1, "+", "locket.next_video_frame"));
            ColorStateList accent = ColorStateList.valueOf(LocketUiKit.COLOR_ACCENT);
            scrubber.setThumbTintList(accent);
            scrubber.setProgressTintList(accent);
            scrubber.setMax(frames.timesUs.length - 1);
            scrubber.setKeyProgressIncrement(1);
            scrubber.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                    if (fromUser) {
                        setBoundary(start, progress);
                    }
                }

                @Override
                public void onStartTrackingTouch(SeekBar bar) {
                    requestPreview(bar.getProgress());
                }

                @Override
                public void onStopTrackingTouch(SeekBar bar) {}
            });
        }

        private String title() {
            return LocketStrings.t(start ? "locket.video_trim_start_frame" : "locket.video_trim_end_frame");
        }

        private TextView stepButton(int step, String symbol, String action) {
            TextView button = LocketUiKit.buildModalButton(activity, symbol, LocketUiKit.BUTTON_TEXT_SECONDARY,
                    () -> setBoundary(start, scrubber.getProgress() + step));
            button.setContentDescription(LocketStrings.t(action, title()));
            button.setMinimumWidth(0);
            button.setPadding(0, 0, 0, 0);
            button.setLayoutParams(new LinearLayout.LayoutParams(
                    LocketUiKit.dp(activity, 48), LocketUiKit.dp(activity, 48)));
            return button;
        }

        void update(int frame) {
            scrubber.setProgress(frame);
            long ms = frames.timesUs[frame] / 1000;
            String time = String.format(Locale.ROOT, "%d:%02d.%03d", ms / 60_000, ms / 1000 % 60, ms % 1000);
            label.setText(LocketStrings.t("locket.video_trim_frame_position", title(), frame + 1, time));
            scrubber.setContentDescription(label.getText());
        }
    }

    private void requestPreview(int frame) {
        int request = ++previewRequest;
        File file = source;
        long timeUs = frames.timesUs[frame];
        if (previewTask != null) {
            previewTask.cancel(false);
        }
        previewTask = PREVIEWS.submit(() -> {
            Bitmap bitmap = null;
            try (MediaMetadataRetriever retriever = new MediaMetadataRetriever()) {
                retriever.setDataSource(file.getAbsolutePath());
                bitmap = retriever.getScaledFrameAtTime(timeUs, MediaMetadataRetriever.OPTION_CLOSEST,
                        PREVIEW_EDGE_PX, PREVIEW_EDGE_PX);
            } catch (Exception error) {
                LocketLogger.d(TAG, "Could not decode video trim preview: " + error);
            }
            Bitmap decoded = bitmap;
            MAIN.post(() -> {
                if (request != previewRequest || !dialog.isShowing()) {
                    recycle(decoded);
                    return;
                }
                preview.setImageBitmap(decoded);
                recycle(shownFrame);
                shownFrame = decoded;
            });
        });
    }

    private void submit() {
        if (source == null) {
            return;
        }
        File selected = source;
        Range range = frames.range(startFrame, endFrame);
        source = null;
        dialog.dismiss();
        onConfirm.accept(selected, range);
    }

    private void closeSource() {
        if (loadingTask != null) {
            loadingTask.cancel(true);
            loadingTask = null;
        }
        previewRequest++;
        if (previewTask != null) {
            previewTask.cancel(false);
        }
        if (preview != null) {
            preview.setImageDrawable(null);
        }
        recycle(shownFrame);
        shownFrame = null;
        deleteSource(source);
        source = null;
    }

    private static void recycle(Bitmap bitmap) {
        if (bitmap != null) {
            bitmap.recycle();
        }
    }

    private static void deleteSource(File file) {
        if (file != null && !file.delete()) {
            LocketLogger.w(TAG, "Could not delete staged gallery video");
        }
    }

    static final class Range {
        final long startUs;
        final long endUs;
        final long durationMs;

        Range(long startUs, long endUs, long durationMs) {
            this.startUs = startUs;
            this.endUs = endUs;
            this.durationMs = durationMs;
        }
    }

    static final class Frames {
        final long[] timesUs;
        private final long durationUs;

        Frames(long[] timesUs, long durationUs) {
            this.timesUs = timesUs;
            this.durationUs = durationUs;
        }

        static Frames read(File source) throws Exception {
            MediaExtractor extractor = new MediaExtractor();
            try {
                extractor.setDataSource(source.getAbsolutePath());
                for (int track = 0; track < extractor.getTrackCount(); track++) {
                    MediaFormat format = extractor.getTrackFormat(track);
                    String mime = format.getString(MediaFormat.KEY_MIME);
                    if (mime == null || !mime.startsWith("video/")) {
                        continue;
                    }
                    extractor.selectTrack(track);
                    long[] timesUs = new long[256];
                    int count = 0;
                    for (long timeUs = extractor.getSampleTime(); timeUs >= 0; timeUs = extractor.getSampleTime()) {
                        if (Thread.currentThread().isInterrupted()) {
                            throw new InterruptedException("Video import cancelled");
                        }
                        if (count == timesUs.length) {
                            timesUs = Arrays.copyOf(timesUs, count * 2);
                        }
                        timesUs[count++] = timeUs;
                        extractor.advance();
                    }
                    if (count == 0) {
                        break;
                    }
                    // Decode order can differ from display order for videos with B-frames.
                    Arrays.sort(timesUs, 0, count);
                    int unique = 1;
                    for (int i = 1; i < count; i++) {
                        if (timesUs[i] != timesUs[unique - 1]) {
                            timesUs[unique++] = timesUs[i];
                        }
                    }
                    long durationUs = format.containsKey(MediaFormat.KEY_DURATION)
                            ? format.getLong(MediaFormat.KEY_DURATION)
                            : LocketDraftReflect.probeDurationMs(source) * 1000;
                    return new Frames(Arrays.copyOf(timesUs, unique), Math.max(durationUs, timesUs[unique - 1] + 1));
                }
                throw new IllegalArgumentException("Video has no frames");
            } finally {
                extractor.release();
            }
        }

        Range range(int first, int last) {
            if (timesUs == null || timesUs.length == 0
                    || first < 0 || last < first || last >= timesUs.length) {
                throw new IllegalArgumentException("Invalid video trim frame range");
            }
            boolean throughEnd = last == timesUs.length - 1;
            if (first == 0 && throughEnd) {
                return null;
            }
            long startUs = first == 0 ? 0 : timesUs[first];
            long endUs = throughEnd ? durationUs : timesUs[last + 1];
            // Media3 clips at an exclusive upper bound. Its default end sentinel preserves the final frame.
            return new Range(startUs, throughEnd ? Long.MIN_VALUE : endUs, Math.max(1, (endUs - startUs + 999) / 1000));
        }
    }
}
