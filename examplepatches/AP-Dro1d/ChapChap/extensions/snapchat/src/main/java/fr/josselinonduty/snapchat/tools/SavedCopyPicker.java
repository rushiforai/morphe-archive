package fr.josselinonduty.snapchat.tools;

import fr.josselinonduty.snapchat.Loc;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.ContentUris;
import android.database.Cursor;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.provider.MediaStore;
import android.text.TextUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import fr.josselinonduty.snapchat.ui.Ui;

/**
 * Explicit user action used from Message history to link a local saved copy
 * (SnapVault pictures/videos on this device) to a deleted Snap record, or to unlink it.
 * No file is copied, fetched or deleted here; only the local association changes.
 */
public final class SavedCopyPicker {
    private static final int LIMIT = 100;

    private static final class Entry {
        Uri uri;
        String name;
        String mime;
        String kind;
        long durationMs;
        long dateMs;
        long size;
    }

    private SavedCopyPicker() {}

    public static void show(final Activity activity, final DeletedItems.Record rec, final Runnable onChanged) {
        if (activity == null || rec == null) return;
        final String kind = rec.kind == null ? "unknown" : rec.kind;
        if (!"photo".equals(kind) && !"video".equals(kind) && !"unknown".equals(kind)) return;
        final boolean wantImages = !"video".equals(kind);
        final boolean wantVideos = !"photo".equals(kind);

        final List<Entry> entries = new ArrayList<>();
        if (wantImages) collect(activity.getContentResolver(), MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                "Pictures/SnapVault/%", "image/*", false, entries);
        if (wantVideos) collect(activity.getContentResolver(), MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                "Movies/SnapVault/%", "video/*", true, entries);
        entries.sort((a, b) -> Long.compare(b.dateMs, a.dateMs));
        if (entries.size() > LIMIT) entries.subList(LIMIT, entries.size()).clear();

        final List<String> labels = new ArrayList<>();
        final List<Object> actions = new ArrayList<>();
        boolean hasLink = rec.savedPath != null && !rec.savedPath.trim().isEmpty();
        if (hasLink) {
            labels.add("Unlink current saved copy");
            actions.add(Boolean.FALSE);
        }
        SimpleDateFormat fmt = new SimpleDateFormat("MMM d, HH:mm", Locale.US);
        for (Entry e : entries) {
            StringBuilder sb = new StringBuilder();
            sb.append(e.name).append(" \u00b7 ").append(e.kind);
            if (e.durationMs > 0) sb.append(" \u00b7 ").append(Math.max(1L, Math.round(e.durationMs / 1000.0))).append("s");
            if (e.size > 0) sb.append(" \u00b7 ").append(CacheCleaner.formatBytes(e.size));
            if (e.dateMs > 0) sb.append(" \u00b7 ").append(fmt.format(new Date(e.dateMs)));
            labels.add(sb.toString());
            actions.add(e);
        }

        String title = "photo".equals(kind) ? "Choose saved photo copy"
                : "video".equals(kind) ? "Choose saved video copy" : "Choose saved copy";
        if (labels.isEmpty()) {
            new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle(Loc.t(title))
                    .setMessage(Loc.t("No saved ") + (wantVideos && !wantImages ? "videos" : wantImages && !wantVideos ? "photos" : "photos or videos")
                            + Loc.t(" found in SnapVault yet.\n\nSave the media to SnapVault or the gallery folder first, then return here to link it. Nothing is fetched or captured by this action."))
                    .setPositiveButton(Loc.t("Close"), null)
                    .show();
            return;
        }
        final String[] items = labels.toArray(new String[0]);
        new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t(title))
                .setItems(items, (d, which) -> {
                    Object a = actions.get(which);
                    if (Boolean.FALSE.equals(a)) {
                        DeletedItems.clearSavedCopy(rec.conv, rec.orderKey, rec.messageId);
                    } else if (a instanceof Entry) {
                        Entry e = (Entry) a;
                        long duration = e.durationMs;
                        if ("video".equals(e.kind) && duration <= 0) {
                            duration = readDuration(activity, e.uri);
                        }
                        DeletedItems.setSavedCopy(rec.conv, rec.orderKey, rec.messageId,
                                e.uri.toString(), e.mime, duration);
                    }
                    if (onChanged != null) {
                        try { onChanged.run(); } catch (Throwable ignored) {}
                    }
                })
                .setNegativeButton(Loc.t("Cancel"), null)
                .show();
    }

    private static void collect(ContentResolver resolver, Uri collection, String prefix,
                                String fallbackMime, boolean video, List<Entry> out) {
        Set<String> seen = new HashSet<>();
        for (Entry e : out) if (e.uri != null) seen.add(e.uri.toString());
        String[] projection;
        String[] args;
        if (video) {
            projection = new String[]{
                    MediaStore.MediaColumns._ID, MediaStore.MediaColumns.DISPLAY_NAME,
                    MediaStore.MediaColumns.SIZE, MediaStore.MediaColumns.DATE_ADDED,
                    MediaStore.MediaColumns.MIME_TYPE, MediaStore.Video.Media.DURATION
            };
        } else {
            projection = new String[]{
                    MediaStore.MediaColumns._ID, MediaStore.MediaColumns.DISPLAY_NAME,
                    MediaStore.MediaColumns.SIZE, MediaStore.MediaColumns.DATE_ADDED,
                    MediaStore.MediaColumns.MIME_TYPE
            };
        }
        args = new String[]{prefix};
        try (Cursor cursor = resolver.query(collection, projection,
                MediaStore.MediaColumns.RELATIVE_PATH + " LIKE ?", args,
                MediaStore.MediaColumns.DATE_ADDED + " DESC")) {
            readCursor(cursor, collection, fallbackMime, video, seen, out);
        } catch (Throwable ignored) {
        }
        if (out.isEmpty()) {
            try (Cursor cursor = resolver.query(collection, projection,
                    MediaStore.MediaColumns.DATA + " LIKE ?", new String[]{"%/SnapVault/%"},
                    MediaStore.MediaColumns.DATE_ADDED + " DESC")) {
                readCursor(cursor, collection, fallbackMime, video, seen, out);
            } catch (Throwable ignored) {
            }
        }
    }

    private static void readCursor(Cursor cursor, Uri collection, String fallbackMime, boolean video,
                                   Set<String> seen, List<Entry> out) {
        if (cursor == null) return;
        int idCol = cursor.getColumnIndex(MediaStore.MediaColumns._ID);
        int nameCol = cursor.getColumnIndex(MediaStore.MediaColumns.DISPLAY_NAME);
        int sizeCol = cursor.getColumnIndex(MediaStore.MediaColumns.SIZE);
        int dateCol = cursor.getColumnIndex(MediaStore.MediaColumns.DATE_ADDED);
        int mimeCol = cursor.getColumnIndex(MediaStore.MediaColumns.MIME_TYPE);
        int durCol = video ? cursor.getColumnIndex(MediaStore.Video.Media.DURATION) : -1;
        if (idCol < 0) return;
        while (cursor.moveToNext() && out.size() < LIMIT * 2) {
            Entry e = new Entry();
            e.uri = ContentUris.withAppendedId(collection, cursor.getLong(idCol));
            if (!seen.add(e.uri.toString())) continue;
            e.name = nameCol >= 0 && !cursor.isNull(nameCol) ? cursor.getString(nameCol) : "Saved item";
            if (TextUtils.isEmpty(e.name)) e.name = "Saved item";
            e.size = sizeCol >= 0 && !cursor.isNull(sizeCol) ? cursor.getLong(sizeCol) : 0L;
            e.dateMs = dateCol >= 0 && !cursor.isNull(dateCol) ? cursor.getLong(dateCol) * 1000L : 0L;
            e.mime = mimeCol >= 0 && !cursor.isNull(mimeCol) ? cursor.getString(mimeCol) : fallbackMime;
            if (TextUtils.isEmpty(e.mime)) e.mime = fallbackMime;
            e.kind = video ? "video" : "photo";
            e.durationMs = durCol >= 0 && !cursor.isNull(durCol) ? cursor.getLong(durCol) : 0L;
            out.add(e);
        }
    }

    private static long readDuration(Activity activity, Uri uri) {
        MediaMetadataRetriever r = new MediaMetadataRetriever();
        try {
            r.setDataSource(activity, uri);
            String d = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
            if (d != null) return Math.max(0L, Long.parseLong(d));
        } catch (Throwable ignored) {
        } finally {
            try { r.release(); } catch (Throwable ignored) {}
        }
        return 0L;
    }
}
