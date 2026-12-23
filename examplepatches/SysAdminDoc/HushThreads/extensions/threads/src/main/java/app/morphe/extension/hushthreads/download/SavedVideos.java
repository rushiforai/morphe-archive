/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 *
 * Contributed by kuro1337WStuff (https://github.com/kuro1337WStuff) in pull request #45.
 */
package app.morphe.extension.hushthreads.download;

import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.provider.MediaStore.MediaColumns;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.DateTimeException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.diagnostics.DiagnosticCategory;

/** Local, published video files. A receipt holds locators and file names, never the post or its replies. */
public final class SavedVideos {
    private SavedVideos() {}

    private static final Pattern OLD_NAME = Pattern.compile(FileNameTemplate.VIDEO_PREFIX
            + "[0-9]{8}_[0-9]{6}(?:_[0-9]+_[0-9]{2})?(?: \\([0-9]+\\))?\\.(?:mp4|m4v|mov|webm|3gp)");
    private static final String[] VIDEO_COLUMNS = {MediaColumns._ID, MediaColumns.DISPLAY_NAME,
            MediaColumns.DATE_ADDED, MediaColumns.DATE_MODIFIED, MediaColumns.RELATIVE_PATH, MediaColumns.SIZE};
    private static final String[] TEXT_COLUMNS = {MediaColumns._ID, MediaColumns.DISPLAY_NAME, MediaColumns.DATE_ADDED,
            MediaColumns.SIZE};
    private static final String[] STAMP_COLUMNS = {MediaColumns.DISPLAY_NAME, MediaColumns.DATE_ADDED, MediaColumns.SIZE};
    private static final int ID_BATCH = 250;
    private static final DateTimeFormatter SAVE_TIME = DateTimeFormatter.ofPattern("uuuuMMdd_HHmmss", java.util.Locale.US);
    private static final int PUBLICATION_SLOP_SECONDS = 5;

    /** A list item keeps its local playback URI even if the save folder setting subsequently changes. */
    public static final class Entry {
        public final Uri video;
        public final String name;
        private final long added, modified;
        private final Receipt receipt;
        private final String historicalFolder;

        private Entry(Uri video, String name, long added, long modified, Receipt receipt, String historicalFolder) {
            this.video = video;
            this.name = name;
            this.added = added;
            this.modified = modified;
            this.receipt = receipt;
            this.historicalFolder = historicalFolder;
        }
    }

    /** What was saved, each file with its {@link #fileStamp}, or for a MediaStore row its {@link #rowStamp}. */
    private static final class Receipt {
        final String video, stamp, textStamp;
        final Uri text;
        Receipt(String video, String stamp, String text, String textStamp) {
            this.video = video;
            this.stamp = stamp;
            this.text = text == null ? null : fromLocator(text);
            this.textStamp = textStamp;
        }
    }

    /** Not shared preferences: URLs and paths must not travel in settings exports or cloud backups. */
    private static final class Receipts extends SQLiteOpenHelper {
        Receipts(Context context) {
            super(context, new File(context.getNoBackupFilesDir(), "hushthreads-saved-videos.db").getPath(), null, 1);
        }
        @Override public void onCreate(SQLiteDatabase db) {
            db.execSQL("CREATE TABLE saves (video TEXT PRIMARY KEY NOT NULL, stamp TEXT, sidecar TEXT, textstamp TEXT)");
        }
        @Override public void onUpgrade(SQLiteDatabase db, int from, int to) {
            throw new IllegalStateException("Unsupported saved video database version");
        }
    }

    /** Called only after publication. A failure to index must never roll back a published video. */
    static void record(Context context, Uri video, Uri text) {
        try (Receipts receipts = new Receipts(context)) {
            ContentValues row = new ContentValues();
            row.put("video", locator(video));
            if (isFile(video)) {
                row.put("stamp", fileStamp(video));
                if (text != null) row.put("textstamp", fileStamp(text));
            } else {
                String version = mediaVersion(context);
                row.put("stamp", rowStamp(context, version, video));
                if (text != null) row.put("textstamp", rowStamp(context, version, text));
            }
            if (text != null) row.put("sidecar", locator(text));
            receipts.getWritableDatabase().replaceOrThrow("saves", null, row);
        } catch (IOException | RuntimeException failure) {
            try {
                Logger.diagnosticError(DiagnosticCategory.DOWNLOADS, "SavedVideos",
                        () -> "could not index a published video", null);
            } catch (RuntimeException ignored) {
                // Reporting an indexing problem must not cause the writer to abandon this video.
            }
        }
    }

    /** Collect live files on a worker thread, newest first. No device-wide media enumeration. */
    public static List<Entry> list(Context context) throws IOException {
        List<Entry> found = new ArrayList<>();
        Map<Long, Receipt> indexed = new HashMap<>();
        Set<Uri> files = new HashSet<>();
        boolean scoped = !MediaStoreWriter.legacyStorage();
        try (Receipts receipts = new Receipts(context);
             Cursor rows = receipts.getReadableDatabase().rawQuery("SELECT video,stamp,sidecar,textstamp FROM saves", null)) {
            String version = scoped ? mediaVersion(context) : null;
            while (rows.moveToNext()) {
                Uri uri = fromLocator(rows.getString(0));
                Receipt receipt = new Receipt(rows.getString(0), rows.getString(1), rows.getString(2), rows.getString(3));
                if (isFile(uri)) {
                    File file = new File(uri.getPath());
                    if (Files.isRegularFile(file.toPath(), LinkOption.NOFOLLOW_LINKS) && file.canRead()) {
                        files.add(uri);
                        // One edited in place is still listed. Its receipt, and so its text, is for the file before.
                        found.add(new Entry(uri, file.getName(), file.lastModified() / 1000, 0,
                                matchesFile(uri, receipt.stamp) ? receipt : null, null));
                    }
                } else if (scoped) {
                    indexed.put(ContentUris.parseId(uri), receipt);
                }
            }
            String leaf = SaveFolder.leaf();
            if (scoped) {
                List<String[]> renewed = new ArrayList<>();
                Map<Long, Receipt> texts = listRows(context, indexed, version, leaf, found, files, renewed);
                renew(context, receipts, texts, version, renewed);
            } else {
                listFolder(SaveFolder.DEFAULT, files, found);
                if (!SaveFolder.DEFAULT.equals(leaf)) listFolder(leaf, files, found);
            }
        } catch (RuntimeException failure) {
            throw new IOException("Saved videos could not be listed");
        }
        found.sort((a, b) -> {
            int order = Long.compare(b.added, a.added);
            return order != 0 ? order : a.name.compareTo(b.name);
        });
        return found;
    }

    // Keep filesystem paths as paths, not serialized Android URIs. Drive letters and
    // backslashes on a host filesystem do not round-trip through Uri.parse(Uri.fromFile(...)).
    private static String locator(Uri uri) {
        return isFile(uri) ? uri.getPath() : uri.toString();
    }

    private static Uri fromLocator(String value) {
        return value.startsWith("content://") ? Uri.parse(value) : Uri.fromFile(new File(value));
    }

    private static boolean isFile(Uri uri) {
        return ContentResolver.SCHEME_FILE.equals(uri.getScheme());
    }

    /** A deleted legacy file may be replaced at the exact same path, including by another save. */
    private static String fileStamp(Uri uri) throws IOException {
        File file = new File(uri.getPath());
        BasicFileAttributes a = Files.readAttributes(file.toPath(), BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
        if (!a.isRegularFile()) throw new IOException("Not a regular saved file");
        return a.fileKey() + ":" + a.size() + ":" + a.lastModifiedTime();
    }

    private static boolean matchesFile(Uri uri, String stamp) {
        try {
            return stamp != null && stamp.equals(fileStamp(uri));
        } catch (IOException | SecurityException inaccessible) {
            return false;
        }
    }

    private static void listFolder(String leaf, Set<Uri> indexed, List<Entry> found) throws IOException {
        File root = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES);
        File folder = new File(root, leaf);
        if (!new File(root.getCanonicalFile(), leaf).equals(folder.getCanonicalFile())) return;
        File[] candidates = folder.listFiles((dir, name) -> OLD_NAME.matcher(name).matches());
        if (candidates == null) return;
        for (File file : candidates) {
            Uri uri = Uri.fromFile(file);
            if (!indexed.contains(uri) && Files.isRegularFile(file.toPath(), LinkOption.NOFOLLOW_LINKS) && file.canRead()) {
                found.add(new Entry(uri, file.getName(), file.lastModified() / 1000, 0, null, null));
            }
        }
    }

    /**
     * MediaStore's version, which changes when its IDs may have been renumbered. Android 9 has none,
     * and there the writer saves plain files, whose receipts are checked by their file stamp instead.
     */
    private static String mediaVersion(Context context) {
        return Build.VERSION.SDK_INT >= 29 ? MediaStore.getVersion(context) : "";
    }

    private static String rowStamp(Context context, String version, Uri uri) {
        try (Cursor rows = context.getContentResolver().query(uri, STAMP_COLUMNS, null, null, null)) {
            return rows != null && rows.moveToFirst()
                    ? rowStamp(version, rows.getString(0), rows.getLong(1), rows.getLong(2)) : version;
        }
    }

    /**
     * MediaStore's version and what the row was then. IDs can change after a database rebuild, which
     * changes the version. So does an Android or media update that keeps them all, and then the
     * time the row was added, with its name or its size, tells it from another that has its ID. A
     * file renamed in the gallery keeps its size, and one edited there keeps its name.
     */
    private static String rowStamp(String version, String name, long added, long size) {
        return version + "\n" + added + "\n" + size + "\n" + name;
    }

    /** Whether the row under a stamped ID is the one it names: always while the version is the same. */
    private static boolean sameRow(String stamp, String version, String name, long added, long size) {
        if (stamp == null) return false;
        String[] was = stamp.split("\n", 4);
        if (was[0].equals(version)) return true;
        return was.length == 4 && was[1].equals(Long.toString(added))
                && (was[3].equals(name) || (size > 0 && was[2].equals(Long.toString(size))));
    }

    private static String visible() {
        return MediaColumns.IS_PENDING + " = 0" + (Build.VERSION.SDK_INT >= 30 ? " AND " + MediaColumns.IS_TRASHED + " = 0" : "");
    }

    /** The writer inserts into external (the primary volume), never into a removable volume. */
    private static Uri videos() {
        return MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY);
    }

    /** Answers the receipts of the listed videos that have a text file, by its ID. */
    private static Map<Long, Receipt> listRows(Context context, Map<Long, Receipt> indexed, String version, String leaf,
                                               List<Entry> found, Set<Uri> files, List<String[]> renewed) throws IOException {
        ContentResolver resolver = context.getContentResolver();
        Set<Long> listed = new HashSet<>();
        Map<Long, Receipt> texts = new HashMap<>();
        for (String[] ids : batches(indexed.keySet())) {
            try (Cursor rows = query(resolver, videos(), VIDEO_COLUMNS, ids)) {
                if (rows == null) throw new IOException("Saved videos unavailable");
                while (rows.moveToNext()) {
                    long id = rows.getLong(0), added = rows.getLong(2), size = rows.getLong(5);
                    String name = rows.getString(1);
                    Receipt receipt = indexed.get(id);
                    if (!sameRow(receipt.stamp, version, name, added, size)) continue;
                    listed.add(id);
                    found.add(new Entry(ContentUris.withAppendedId(videos(), id), name, added, rows.getLong(3), receipt, null));
                    if (receipt.text != null && !isFile(receipt.text)) texts.put(ContentUris.parseId(receipt.text), receipt);
                    renewed.add(new String[] {"stamp", receipt.video, receipt.stamp, rowStamp(version, name, added, size)});
                }
            }
        }

        // API 29 has no public owner column. The distinctive default filename AND folder are the
        // only historical evidence there; on 30+ require the host's ownership as well.
        String old = Environment.DIRECTORY_MOVIES + "/" + SaveFolder.DEFAULT;
        String current = Environment.DIRECTORY_MOVIES + "/" + leaf;
        String where = visible() + " AND " + MediaColumns.RELATIVE_PATH + " IN (?,?,?,?) AND "
                + MediaColumns.DISPLAY_NAME + " GLOB ?";
        List<String> args = new ArrayList<>(Arrays.asList(old, old + "/", current, current + "/", FileNameTemplate.VIDEO_PREFIX + "*"));
        if (Build.VERSION.SDK_INT >= 30) {
            where += " AND " + MediaColumns.OWNER_PACKAGE_NAME + " = ?";
            args.add(context.getPackageName());
        }
        try (Cursor rows = resolver.query(videos(), VIDEO_COLUMNS, where, args.toArray(new String[0]), null)) {
            if (rows == null) throw new IOException("Saved video folder unavailable");
            while (rows.moveToNext()) {
                long id = rows.getLong(0);
                String name = rows.getString(1);
                if (listed.contains(id)) continue;
                if (name == null || !OLD_NAME.matcher(name).matches()) continue;
                String path = rows.getString(4);
                String folder = (old + "/").equals(path) || old.equals(path) ? SaveFolder.DEFAULT : leaf;
                // After an OS upgrade the same file can have both an Android 9 receipt and a scanner row.
                if (!files.isEmpty() && files.contains(Uri.fromFile(new File(new File(
                        Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES), folder), name)))) continue;
                found.add(new Entry(ContentUris.withAppendedId(videos(), id), name, rows.getLong(2), rows.getLong(3), null,
                        Build.VERSION.SDK_INT >= 30 && name.indexOf('(') < 0 ? folder : null));
            }
        }
        return texts;
    }

    /**
     * Brings the listed videos' receipts, and their text files', up to the version, names and sizes
     * of now, so a file renamed and edited, one after the other, is still known after a new version.
     * A receipt that can't be brought up to date is still good for as long as it was.
     */
    private static void renew(Context context, Receipts receipts, Map<Long, Receipt> texts, String version,
                              List<String[]> renewed) {
        try {
            for (String[] ids : batches(texts.keySet())) {
                try (Cursor rows = query(context.getContentResolver(),
                        MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY), TEXT_COLUMNS, ids)) {
                    while (rows != null && rows.moveToNext()) {
                        Receipt receipt = texts.get(rows.getLong(0));
                        String name = rows.getString(1);
                        long added = rows.getLong(2), size = rows.getLong(3);
                        if (!sameRow(receipt.textStamp, version, name, added, size)) continue;
                        renewed.add(new String[] {"textstamp", receipt.video, receipt.textStamp, rowStamp(version, name, added, size)});
                    }
                }
            }
            for (String[] change : renewed) {
                if (change[3].equals(change[2])) continue;
                ContentValues row = new ContentValues();
                row.put(change[0], change[3]);
                // A save finished meanwhile may have written its own receipt under this ID.
                receipts.getWritableDatabase().update("saves", row, "video = ? AND " + change[0] + " = ?",
                        new String[] {change[1], change[2]});
            }
        } catch (RuntimeException failure) {
            Logger.diagnosticError(DiagnosticCategory.DOWNLOADS, "SavedVideos",
                    () -> "could not renew the saved video index", null);
        }
    }

    private static List<String[]> batches(Set<Long> ids) {
        List<String[]> batches = new ArrayList<>();
        List<String> batch = new ArrayList<>(ID_BATCH);
        for (Long id : ids) {
            batch.add(Long.toString(id));
            if (batch.size() == ID_BATCH) {
                batches.add(batch.toArray(new String[0]));
                batch.clear();
            }
        }
        if (!batch.isEmpty()) batches.add(batch.toArray(new String[0]));
        return batches;
    }

    private static Cursor query(ContentResolver resolver, Uri table, String[] columns, String[] ids) {
        String placeholders = String.join(",", java.util.Collections.nCopies(ids.length, "?"));
        return resolver.query(table, columns, visible() + " AND " + MediaColumns._ID + " IN (" + placeholders + ")", ids, null);
    }

    /** Only read the published sidecar. Deleting it or disabling it at save time means no text. */
    public static String text(Context context, Entry entry) throws IOException {
        try {
            Uri text;
            if (entry.receipt != null) {
                Receipt r = entry.receipt;
                text = r.text;
                if (text == null) return null;
                if (isFile(entry.video)) {
                    if (!matchesFile(entry.video, r.stamp) || !matchesFile(text, r.textStamp)) return null;
                } else {
                    String version = mediaVersion(context);
                    if (!published(context, entry.video, version, r.stamp, visible(), null)
                            || !published(context, text, version, r.textStamp,
                                    visible() + " AND " + MediaColumns.MIME_TYPE + " = ?", new String[] {PostTextFile.MIME})) {
                        return null;
                    }
                }
            } else {
                text = entry.historicalFolder == null ? null : historicalText(context, entry);
                if (text == null) return null;
            }
            try (InputStream in = context.getContentResolver().openInputStream(text)) {
                if (in == null) return null;
                InputStreamReader reader = new InputStreamReader(in, StandardCharsets.UTF_8);
                StringBuilder words = new StringBuilder();
                char[] chunk = new char[4096];
                for (int n; (n = reader.read(chunk)) != -1; ) {
                    // External storage is editable. Don't allocate an arbitrary file on the app's heap.
                    if (words.length() + n > 4 * 1024 * 1024) throw new IOException("Saved text is too large");
                    words.append(chunk, 0, n);
                }
                return words.toString();
            }
        } catch (FileNotFoundException missing) {
            return null;
        } catch (RuntimeException failure) {
            throw new IOException("Saved text unavailable");
        }
    }

    /** Whether [uri] is published and still the file it was stamped as. */
    private static boolean published(Context context, Uri uri, String version, String stamp, String where, String[] args) {
        try (Cursor rows = context.getContentResolver().query(uri, STAMP_COLUMNS, where, args, null)) {
            return rows != null && rows.moveToFirst()
                    && sameRow(stamp, version, rows.getString(0), rows.getLong(1), rows.getLong(2));
        }
    }

    /** Old exports have no receipts. Never try to reconstruct an independently numbered pair. */
    private static Uri historicalText(Context context, Entry entry) {
        String stem = entry.name.substring(0, entry.name.lastIndexOf('.'));
        // The default name itself records the local save time. A clock/zone change or a slowly
        // saved historical carousel can make that evidence inconclusive; then show the video only.
        int start = FileNameTemplate.VIDEO_PREFIX.length();
        try {
            long named = LocalDateTime.parse(stem.substring(start, start + 15), SAVE_TIME)
                    .atZone(ZoneId.systemDefault()).toEpochSecond();
            if (Math.abs(named - entry.added) > PUBLICATION_SLOP_SECONDS) return null;
        } catch (DateTimeException malformed) {
            return null;
        }
        // Different video extensions can share a stem too. The original video must still be
        // present, and there must be no other video this text could describe.
        String movies = Environment.DIRECTORY_MOVIES + "/" + entry.historicalFolder;
        String siblings = visible() + " AND " + MediaColumns.OWNER_PACKAGE_NAME + " = ? AND "
                + MediaColumns.RELATIVE_PATH + " IN (?,?) AND (" + MediaColumns.DISPLAY_NAME + " GLOB ? OR "
                + MediaColumns.DISPLAY_NAME + " GLOB ?)";
        try (Cursor rows = context.getContentResolver().query(videos(), VIDEO_COLUMNS, siblings,
                new String[] {context.getPackageName(), movies, movies + "/", stem + ".*", stem + " ([0-9]*).*"}, null)) {
            if (rows == null || !rows.moveToFirst() || rows.getLong(0) != ContentUris.parseId(entry.video)
                    || !entry.name.equals(rows.getString(1)) || rows.getLong(2) != entry.added
                    || rows.getLong(3) != entry.modified || rows.moveToNext()) return null;
        }
        String path = Environment.DIRECTORY_DOCUMENTS + "/" + entry.historicalFolder;
        String where = visible() + " AND " + MediaColumns.OWNER_PACKAGE_NAME + " = ? AND "
                + MediaColumns.MIME_TYPE + " = ? AND " + MediaColumns.RELATIVE_PATH + " IN (?,?) AND ("
                + MediaColumns.DISPLAY_NAME + " = ? OR " + MediaColumns.DISPLAY_NAME + " GLOB ?)";
        String[] args = {context.getPackageName(), PostTextFile.MIME, path, path + "/", stem + ".txt", stem + " ([0-9]*).txt"};
        Uri table = MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY);
        try (Cursor rows = context.getContentResolver().query(table,
                new String[] {MediaColumns._ID, MediaColumns.DISPLAY_NAME, MediaColumns.DATE_ADDED, MediaColumns.DATE_MODIFIED},
                where, args, null)) {
            if (rows == null || !rows.moveToFirst() || !args[4].equals(rows.getString(1))) return null;
            long id = rows.getLong(0), added = rows.getLong(2);
            // A retained text file for a deleted video precedes the new video, even if its name
            // and second match. A different intervening insert cannot safely be attributed either.
            if (id != ContentUris.parseId(entry.video) + 1 || entry.modified <= 0 || added < entry.added
                    || Math.abs(added - entry.modified) > PUBLICATION_SLOP_SECONDS
                    || Math.abs(rows.getLong(3) - added) > PUBLICATION_SLOP_SECONDS || rows.moveToNext()) return null;
            return ContentUris.withAppendedId(table, id);
        }
    }
}
