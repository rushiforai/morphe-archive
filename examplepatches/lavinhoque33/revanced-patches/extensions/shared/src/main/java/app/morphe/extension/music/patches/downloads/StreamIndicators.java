/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.music.patches.downloads;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.WeakHashMap;

import app.morphe.extension.shared.utils.BaseThemeUtils;

/** One live ring per recycled row. No page rebuilds or model scans on meter ticks. */
final class StreamIndicators extends View {
    private static final WeakHashMap<View, WeakReference<StreamIndicators>> rows = new WeakHashMap<>();
    private static final WeakHashMap<StreamIndicators, Boolean> visible = new WeakHashMap<>();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private String id;
    private boolean source;
    private boolean header;
    private StreamTransfers.Job job;
    private int progress;
    private WeakReference<TextView> subtitle;

    StreamIndicators(Context context) {
        super(context);
        setOnClickListener(v -> {
            if (source) PlaylistDownloads.onDownloadButton(id);
            else LocalDownloadManager.onDownloadTap(id);
        });
        setOnLongClickListener(v -> {
            if (source) StreamSheet.source(id);
            else StreamSheet.single(id);
            return true;
        });
    }

    static void refresh(StreamTransfers.Job task) {
        for (StreamIndicators ring : visible.keySet()) {
            if (ring.job == task && ring.isShown()) ring.update();
        }
    }

    static void hide(View row) {
        WeakReference<StreamIndicators> ref = rows.get(row);
        StreamIndicators ring = ref == null ? null : ref.get();
        if (ring != null && ring.getVisibility() == VISIBLE) {
            visible.remove(ring);
            ring.job = null;
            ring.subtitle = null;
            RowEndIndicators.visibility(ring, false);
        }
    }

    static boolean bind(View row, FrameLayout grid, String id, boolean source) {
        if (id == null || id.isEmpty() || !LocalDownloadManager.downloadMode().streamCopy()) return false;
        var active = source ? StreamTransfers.list(id) : StreamTransfers.track(id);
        if (active == null && !(source ? DownloadedMarkers.canResumeStreamSource(id)
                : StreamTransfers.singles().contains(id))) return false;
        WeakReference<StreamIndicators> ref = rows.get(row);
        StreamIndicators ring = ref == null ? null : ref.get();
        if (ring == null || ring.getParent() == null) {
            ring = new StreamIndicators(row.getContext());
            if (grid == null) {
                if (!RowEndIndicators.add(row, ring, 34)) return false;
            } else {
                int size = DownloadedCheck.dp(36);
                grid.addView(ring, new FrameLayout.LayoutParams(size, size, Gravity.BOTTOM | Gravity.END));
            }
            rows.put(row, new WeakReference<>(ring));
        }
        ring.subtitle = null;
        if (source && grid == null && DownloadsPage.downloadsChipShown()) {
            TextView label = findSubtitle(row);
            if (label != null) ring.subtitle = new WeakReference<>(label);
        }
        ring.bind(id, source, false);
        RowEndIndicators.visibility(ring, true);
        return true;
    }

    private static TextView findSubtitle(View view) {
        if (view instanceof TextView text && text.getText().toString().startsWith(StreamLibrary.PREFIX)) return text;
        if (view instanceof android.view.ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                TextView text = findSubtitle(group.getChildAt(i));
                if (text != null) return text;
            }
        }
        return null;
    }

    void bind(String id, boolean source, boolean header) {
        this.id = id;
        this.source = source;
        this.header = header;
        job = source ? StreamTransfers.list(id) : StreamTransfers.track(id);
        if (!source && job != null && !job.single) {
            this.id = job.id;
            this.source = true;
        }
        visible.put(this, true);
        update();
    }

    private void update() {
        String action;
        if (job != null && !job.stopped) {
            action = str("morphe_music_downloads_pause") + " · " + job.detail();
            progress = Math.max(2, job.percent);
        } else {
            var partial = source ? DownloadedMarkers.playlistProgress(id) : null;
            progress = partial == null ? 0 : partial.ready() * 100 / partial.total();
            action = source && DownloadedMarkers.isSourceDownloaded(id) ? str("morphe_music_transfer_manage")
                    : str("morphe_music_downloads_resume");
        }
        if (!action.contentEquals(getContentDescription() == null ? "" : getContentDescription())) {
            setContentDescription(action);
        }
        TextView text = subtitle == null ? null : subtitle.get();
        if (text != null && job != null && text.getText().toString().startsWith(StreamLibrary.PREFIX)) {
            text.setText(StreamLibrary.PREFIX + job.detail());
        }
        invalidate();
    }

    @Override protected void onDraw(Canvas canvas) {
        if (header && job == null && DownloadedMarkers.isSourceDownloaded(id)) return;
        float size = Math.min(getWidth(), getHeight());
        float r = size * (header ? .31f : .37f);
        canvas.translate(getWidth() / 2f, getHeight() / 2f);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(2, r * .16f));
        int color = BaseThemeUtils.getAppForegroundColor();
        paint.setColor(color & 0x44FFFFFF);
        canvas.drawCircle(0, 0, r, paint);
        paint.setColor(color);
        canvas.drawArc(-r, -r, r, r, -90, progress * 3.6f, false, paint);
        if (job != null && !job.stopped) {
            canvas.drawLine(-r * .2f, -r * .4f, -r * .2f, r * .4f, paint);
            canvas.drawLine(r * .2f, -r * .4f, r * .2f, r * .4f, paint);
        } else {
            canvas.drawLine(-r * .22f, -r * .4f, r * .4f, 0, paint);
            canvas.drawLine(-r * .22f, r * .4f, r * .4f, 0, paint);
            canvas.drawLine(-r * .22f, -r * .4f, -r * .22f, r * .4f, paint);
        }
    }
}
