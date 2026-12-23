/*
 * Forked from https://github.com/SysAdminDoc/HushGram at 539b646 (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Forked from:
 * https://github.com/andrewliang25/morphe-patches/blob/5db2e57e133aede5297c48b419168cf30fd89953/extensions/extension/src/main/java/app/andrewliang/extension/MediaStoreWriter.java
 * Copyright 2026 Andrew Liang (GPL-3.0).
 *
 * Modified for Hushfacebook (Facebook), 2026.
 * Modified for HushGram (Instagram), 2026.
 */
package app.morphe.extension.hushthreads.download;

import android.Manifest;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.diagnostics.DiagnosticCategory;

/**
 * Writes a fetched file into the gallery of the device.
 *
 * <p>From Android 10 scoped storage is the only storage there is and MediaStore is the only way
 * in. Nothing there needs a permission: from API 29 an app can insert media that it creates. The
 * entry is created with {@code IS_PENDING} set, and it is published only after the last byte
 * arrives. So a failed fetch never leaves a playable looking file of the wrong length in the
 * gallery. A save that the system stops half way through the copy leaves a pending row; the next
 * start of Threads removes it ({@link SaveLeftovers}), and the platform would after about a week.
 *
 * <p>Threads 450 runs from Android 9, whose MediaStore has neither {@code RELATIVE_PATH} nor
 * {@code IS_PENDING}. There the file is written straight into the same folder under Movies or
 * Pictures, under a hidden {@code .pending-} name the media scanner skips, renamed when the last
 * byte is in and then handed to the scanner so the gallery shows it. That needs
 * WRITE_EXTERNAL_STORAGE, which Threads declares and asks for itself. Without it a save stops
 * before it fetches anything and says what to turn on ({@link #mayWrite}). Nothing here asks for
 * the permission or opens Android's settings. The hidden file is on the same list as a pending row,
 * so a save the system stops leaves nothing the next start doesn't remove.
 */
final class MediaStoreWriter implements Downloader.Sink {

    /** The source every gallery event carries in the diagnostic report. */
    private static final String SOURCE = "MediaStoreWriter";

    /** What a file written on Android 9 is called until it's finished, as MediaStore names one from 10. */
    static final String LEGACY_PENDING_PREFIX = ".pending-";

    /**
     * Final names belong to the first completed save, including saves finishing together. A video's
     * text file takes its name under it too ({@link PostTextFile}).
     */
    static final Object LEGACY_COMMIT_LOCK = new Object();

    private final Context context;
    private final boolean video;

    /** What the save knows of the post, for the file name's tokens. Never null. */
    private final PostDetails details;

    private Uri item;
    private OutputStream stream;
    private String location;
    private String leaf;

    /** The name asked of MediaStore for the file, which it numbers when the name is taken. */
    private String requestedName;

    /** Android 9 only: the folder, the hidden file being written, and the name it takes when done. */
    private File legacyFolder;
    private File legacyWork;
    private File legacyFile;
    private String legacyMime;

    MediaStoreWriter(Context applicationContext, boolean video) {
        this(applicationContext, video, PostDetails.NONE);
    }

    /** A writer knowing the media's id on Threads, or null, and nothing else of the post. */
    MediaStoreWriter(Context applicationContext, boolean video, String videoId) {
        this(applicationContext, video, PostDetails.of(videoId));
    }

    MediaStoreWriter(Context applicationContext, boolean video, PostDetails details) {
        this(applicationContext, video, details, null);
    }

    /** A writer for page [page] of a post saved as one batch, or for a save of its own when null. */
    MediaStoreWriter(Context applicationContext, boolean video, PostDetails details, Page page) {
        this.context = applicationContext;
        this.video = video;
        this.details = details == null ? PostDetails.NONE : details;
        this.page = page;
    }

    /**
     * Where a file stands in the post it was saved with: the post, by its number when the save
     * knows it and by the save's own number when it doesn't, and the page, counted from 1. Every
     * page of a batch is named from the moment the batch started, and its name ends with these
     * two. So two posts saved at once never take each other's names or MediaStore's numbers, and
     * each post's files sort together, in page order.
     */
    static final class Page {
        final Date started;
        final String post;
        final int number;

        Page(Date started, String post, int number) {
            this.started = new Date(started.getTime());
            this.post = post;
            this.number = number;
        }

        /** What goes on the end of the name: {@code <post>_<page>}, the page in two digits. */
        String tag() {
            return post + "_" + (number < 10 ? "0" : "") + number;
        }
    }

    /** The page of a batch this file is, or null for a save of its own. */
    private final Page page;

    /** [stem] with the page's tag on the end when this file is a page of a batch. */
    private String tagged(String stem) {
        return page == null ? stem : stem + "_" + page.tag();
    }

    /**
     * {@code Movies/Threads} or {@code Pictures/Threads}, or the folder the person named in
     * place of Threads, for the message to the user.
     */
    String savedLocation() {
        return location;
    }

    /** Whether this phone's MediaStore is the one without RELATIVE_PATH and IS_PENDING. For tests too. */
    static boolean legacyStorage() {
        return Build.VERSION.SDK_INT < 29;
    }

    /**
     * Whether a save can write to the gallery now. From Android 10 a save inserts media it owns,
     * which takes no permission at all. On Android 9 it takes WRITE_EXTERNAL_STORAGE, which the
     * person can turn off for Threads at any time, a save's middle included. Never throws: a
     * question the system won't answer counts as no.
     */
    static boolean mayWrite(Context context) {
        if (!legacyStorage()) return true;
        try {
            return context.checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                == PackageManager.PERMISSION_GRANTED;
        } catch (Throwable t) {
            return false;
        }
    }

    @Override
    public OutputStream open(String mimeFromServer) throws IOException {
        String mime = mime(mimeFromServer);
        String directory = video ? Environment.DIRECTORY_MOVIES : Environment.DIRECTORY_PICTURES;
        // One folder name for both kinds, so a story's photos and its videos land side by side.
        // It's read here, per file, and cleaned where it's read: a slash or a dot segment in the
        // setting can't turn this into a path of the setting's choosing.
        leaf = SaveFolder.leaf();
        location = directory + "/" + leaf;
        if (legacyStorage()) return openLegacy(mime, directory, leaf);

        Uri collection = video
            ? MediaStore.Video.Media.EXTERNAL_CONTENT_URI
            : MediaStore.Images.Media.EXTERNAL_CONTENT_URI;

        ContentValues values = new ContentValues();
        requestedName = name(mime, collection);
        values.put(MediaStore.MediaColumns.DISPLAY_NAME, requestedName);
        values.put(MediaStore.MediaColumns.MIME_TYPE, mime);
        // No leading slash. MediaStore checks this against its own directory names.
        values.put(MediaStore.MediaColumns.RELATIVE_PATH, location);
        values.put(MediaStore.MediaColumns.IS_PENDING, 1);

        ContentResolver resolver = context.getContentResolver();
        item = resolver.insert(collection, values);
        if (item == null) throw new IOException("the gallery refused a new entry");
        // Written down before any byte, so a process ended during the copy leaves a row the next
        // save can find and remove. See SaveLeftovers. A row the list couldn't hold goes again
        // before the copy starts: nothing would ever remove it.
        if (!SaveLeftovers.pending(context, item)) {
            Uri row = item;
            item = null;
            try {
                if (resolver.delete(row, null, null) <= 0) {
                    Logger.diagnosticError(DiagnosticCategory.DOWNLOADS, SOURCE, () -> "the gallery kept an unfinished "
                            + "entry that isn't on the list of pending rows; Android removes it after about a week", null);
                }
            } catch (Throwable t) {
                Logger.diagnosticError(DiagnosticCategory.DOWNLOADS, SOURCE,
                        () -> "could not remove an unfinished entry that isn't on the list of pending rows", t);
            }
            throw new IOException("the list of pending gallery rows could not hold the new entry");
        }

        stream = resolver.openOutputStream(item, "w");
        if (stream == null) throw new IOException("the gallery gave no way to write");

        return stream;
    }

    /**
     * Android 9: the hidden work file in [directory]/[leaf] of the shared storage, on the list of
     * leftovers before a byte goes in. Nothing here makes a gallery row; the scanner does, once the
     * file has its name.
     */
    private OutputStream openLegacy(String mime, String directory, String leaf) throws IOException {
        // Checked before the save fetched anything, and again here: it can be taken away mid-save.
        if (!mayWrite(context)) {
            throw new IOException("Android 9 writes to the gallery only with the storage permission, "
                + "and Threads hasn't been given it");
        }
        File folder = new File(Environment.getExternalStoragePublicDirectory(directory), leaf);
        if (!folder.mkdirs() && !folder.isDirectory()) throw new IOException("the save folder could not be made");
        legacyFolder = folder;
        legacyMime = mime;

        File finished = unused(folder, name(mime, null));
        // The final name may be the same for concurrent saves. Reserve a different hidden file
        // atomically for each writer, so a second open or Cancel cannot touch the first one's bytes.
        File work = File.createTempFile(LEGACY_PENDING_PREFIX, ".tmp", folder);
        legacyWork = work;
        legacyFile = finished;
        if (!SaveLeftovers.pending(context, Uri.fromFile(work))) {
            abandon();
            throw new IOException("the list of pending gallery rows could not hold the new file");
        }
        try {
            stream = new FileOutputStream(work);
        } catch (IOException e) {
            abandon();
            throw e;
        }
        return stream;
    }

    @Override
    public void commit() throws IOException {
        close();

        if (legacyWork != null) {
            commitLegacy();
        } else {
            ContentValues values = new ContentValues();
            values.put(MediaStore.MediaColumns.IS_PENDING, 0);
            if (context.getContentResolver().update(item, values, null, null) != 1) {
                throw new IOException("the gallery did not publish the pending entry");
            }
            SaveLeftovers.settled(context, item);
        }
        if (video) {
            Uri published = legacyFile == null ? item : Uri.fromFile(legacyFile);
            SavedVideos.record(context, published, writeTextFile());
        }
    }

    /**
     * The post's text file, when the save carries one, named like the published video. Only after
     * the video is published, so a failed or cancelled save writes none, and never at the video's
     * expense: nothing here throws, since a throw out of commit() would abandon a published file.
     */
    private Uri writeTextFile() {
        if (details.textFile == null) return null;
        try {
            String name = legacyFile != null ? legacyFile.getName() : publishedName();
            int dot = name.lastIndexOf('.');
            return PostTextFile.write(context, leaf, dot > 0 ? name.substring(0, dot) : name, details.textFile);
        } catch (Throwable failure) {
            PostTextFile.failed(failure);
            return null;
        }
    }

    /**
     * The name MediaStore published the file under, which carries a number when the name asked for
     * was taken, or the name asked for when MediaStore doesn't say.
     */
    private String publishedName() {
        try (Cursor cursor = context.getContentResolver().query(item,
                new String[] { MediaStore.MediaColumns.DISPLAY_NAME }, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                String name = cursor.getString(0);
                if (name != null && !name.isEmpty()) return name;
            }
        } catch (Throwable ignored) {
            // The name asked for is the video's, or one number short of it.
        }
        return requestedName;
    }

    /** Android 9: the finished file takes its name, never over another's, and the scanner is told. */
    private void commitLegacy() throws IOException {
        File work = legacyWork;
        synchronized (LEGACY_COMMIT_LOCK) {
            // Keep the choice and rename together: two completed copies may want the same name,
            // and renameTo can replace the first copy after both callers saw an absent target.
            if (legacyFile.exists()) legacyFile = unused(legacyFolder, legacyFile.getName());
            if (!work.renameTo(legacyFile)) throw new IOException("the finished file could not take its name");
            legacyWork = null;
        }
        SaveLeftovers.settled(context, Uri.fromFile(work));
        try {
            MediaScannerConnection.scanFile(context, new String[] { legacyFile.getPath() },
                new String[] { legacyMime }, null);
        } catch (Throwable t) {
            // The file is saved; the gallery finds it at its next scan.
            Logger.diagnosticError(DiagnosticCategory.DOWNLOADS, SOURCE, () -> "could not tell the gallery about the file", t);
        }
    }

    @Override
    public void abandon() {
        try {
            close();
        } catch (Throwable ignored) {
            // A failed close must not keep the pending row from being removed.
        }

        if (legacyWork != null) {
            File work = legacyWork;
            legacyWork = null;
            if (!work.exists() || work.delete()) {
                SaveLeftovers.settled(context, Uri.fromFile(work));
            } else {
                // Left on the list, so the sweep when Threads next starts tries again.
                Logger.diagnosticError(DiagnosticCategory.DOWNLOADS, SOURCE,
                        () -> "could not remove the unfinished file", null);
            }
            return;
        }

        if (item == null) return;
        Uri row = item;
        item = null;

        try {
            if (context.getContentResolver().delete(row, null, null) > 0) {
                SaveLeftovers.settled(context, row);
            } else {
                Logger.diagnosticError(DiagnosticCategory.DOWNLOADS, SOURCE,
                        () -> "the gallery did not remove the unfinished entry", null);
            }
        } catch (Throwable t) {
            // Left on the list, so the sweep when Threads next starts tries again.
            Logger.diagnosticError(DiagnosticCategory.DOWNLOADS, SOURCE, () -> "could not remove the unfinished entry", t);
        }
    }

    /**
     * [name] in [folder], or the first of {@code name (1)} to {@code name (31)} nobody has, the way
     * MediaStore numbers a taken name from Android 10. Android 9 has no such numbering, and a
     * rename would replace the file already there.
     */
    static File unused(File folder, String name) throws IOException {
        File file = new File(folder, name);
        if (!file.exists()) return file;
        int dot = name.lastIndexOf('.');
        String stem = dot <= 0 ? name : name.substring(0, dot);
        String suffix = dot <= 0 ? "" : name.substring(dot);
        for (int number = 1; number <= 31; number++) {
            file = new File(folder, stem + " (" + number + ")" + suffix);
            if (!file.exists()) return file;
        }
        throw new IOException("every numbered copy of the file name is already in the save folder");
    }

    private void close() throws IOException {
        if (stream == null) return;

        try {
            stream.close();
        } finally {
            stream = null;
        }
    }

    /**
     * The type to record, taken from the server.
     *
     * <p>The type decides the name, and never the other way round. Facebook's own save gets this
     * wrong: it writes AVIF bytes into a file called {@code .jpg}, which leaves the
     * gallery unable to draw a thumbnail for it. A copy of that behaviour copies the fault.
     */
    private String mime(String fromServer) {
        if (fromServer != null && EXTENSIONS.containsKey(fromServer)) {
            boolean isVideo = fromServer.startsWith("video/");
            // A video request that answers with a picture, or the reverse, is an error page or a
            // thumbnail. A save of it looks like success.
            if (isVideo == video) return fromServer;
        }

        return video ? "video/mp4" : "image/jpeg";
    }

    private String name(String mime, Uri collection) {
        String suffix = EXTENSIONS.get(mime);
        if (suffix == null) suffix = video ? ".mp4" : ".jpg";

        Date now = page != null ? page.started : new Date();
        if (video) {
            // The person's template, read here, per file, and cleaned where it's read. As it
            // ships it's TH_VID_ and the date and time.
            String template = FileNameTemplate.current();
            reportMissingTokens(template);
            String name = tagged(FileNameTemplate.videoName(template, now, details)) + suffix;
            if (!inSaveFolder(collection, name)) return name;
            // MediaStore would number it, up to (31), and then refuse the save.
            String taken = FileNameTemplate.takenVideoName(template, now, details);
            if (taken == null) return name;
            Logger.diagnosticInfo(DiagnosticCategory.DOWNLOADS, SOURCE,
                    () -> "the file name was already in the save folder, so the time of the save went on the end");
            return tagged(taken) + suffix;
        }

        // One naming for every photo, so the saved photos sort together by the time they were saved.
        // The locale has to be fixed. Under a Thai or an Arabic locale the default calendar
        // writes Buddhist years or Eastern Arabic digits into the file name.
        return tagged(FileNameTemplate.PHOTO_PREFIX + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(now))
            + suffix;
    }

    /**
     * What {@link #inSaveFolder} asks MediaStore: a file of one name in one folder. MediaStore keeps
     * a folder with a slash on the end, so both spellings are asked for. Package-private so a test
     * gallery can answer exactly this and nothing else.
     */
    static final String SAME_NAME_IN_FOLDER = MediaStore.MediaColumns.DISPLAY_NAME + " = ? AND ("
            + MediaStore.MediaColumns.RELATIVE_PATH + " = ? OR " + MediaStore.MediaColumns.RELATIVE_PATH + " = ?)";

    /**
     * Whether a file named [displayName] is already in the save folder of [collection]. Only
     * published files count, as MediaStore leaves pending and trashed ones out of a query unless
     * asked: their files carry other names until they're published. A file this app can't see, or a
     * lookup MediaStore refuses, counts as not there, and MediaStore's own numbering still keeps the
     * save. The report gets the kind of failure only, never the name, which can hold the poster's.
     * On Android 9 the folder is a folder on the shared storage, and a look at it answers.
     */
    private boolean inSaveFolder(Uri collection, String displayName) {
        if (legacyStorage()) return legacyFolder != null && new File(legacyFolder, displayName).exists();
        try (Cursor cursor = context.getContentResolver().query(collection,
                new String[] { MediaStore.MediaColumns._ID }, SAME_NAME_IN_FOLDER,
                new String[] { displayName, location + "/", location }, null)) {
            return cursor != null && cursor.moveToFirst();
        } catch (Throwable t) {
            String kind = t.getClass().getSimpleName();
            Logger.diagnosticInfo(DiagnosticCategory.DOWNLOADS, SOURCE,
                    () -> "could not look for the file name in the save folder (" + kind + ")");
            return false;
        }
    }

    /**
     * One line in the report when [template] asks for something this save doesn't know, saying
     * what the name does about it: left out when the name still tells saves apart, and the date
     * and time on the end when it wouldn't, since MediaStore refuses a name once it has numbered
     * it 31 times. Never the id or the poster's name: the report is pasted into public issues.
     */
    private void reportMissingTokens(String template) {
        List<String> missing = new ArrayList<>();
        if (FileNameTemplate.usesVideoId(template) && !details.hasVideoId()) missing.add("the video id");
        if (FileNameTemplate.usesOwner(template) && !details.hasOwner()) missing.add("the poster");
        if (FileNameTemplate.usesPosted(template) && !details.hasPosted()) missing.add("the post date");
        if (missing.isEmpty()) return;

        boolean apart = FileNameTemplate.keepsApart(template, details.hasVideoId(), details.hasOwner(), details.hasPosted());
        String asked = missing.size() == 1 ? missing.get(0)
            : String.join(", ", missing.subList(0, missing.size() - 1)) + " and " + missing.get(missing.size() - 1);
        String has = missing.size() == 1 ? "none" : missing.size() == 2 ? "neither" : "none of them";
        String instead = !apart ? "the date and time go on the end"
            : missing.size() == 1 ? "it's left out" : "they're left out";
        final String line = "the file name asks for " + asked + " and this save has " + has + ", so " + instead;
        Logger.diagnosticInfo(DiagnosticCategory.DOWNLOADS, SOURCE, () -> line);
    }

    /**
     * The types worth recording, and the name that each one takes.
     *
     * <p>{@code MimeTypeMap} is not used. It answers nothing for {@code image/avif} on many
     * devices and its table is different from one ROM to the next.
     */
    private static final Map<String, String> EXTENSIONS = new HashMap<>();

    static {
        EXTENSIONS.put("video/mp4", ".mp4");
        EXTENSIONS.put("video/x-m4v", ".m4v");
        EXTENSIONS.put("video/quicktime", ".mov");
        EXTENSIONS.put("video/webm", ".webm");
        EXTENSIONS.put("video/3gpp", ".3gp");
        EXTENSIONS.put("image/jpeg", ".jpg");
        EXTENSIONS.put("image/png", ".png");
        EXTENSIONS.put("image/webp", ".webp");
        EXTENSIONS.put("image/heic", ".heic");
        EXTENSIONS.put("image/heif", ".heif");
        EXTENSIONS.put("image/avif", ".avif");
        EXTENSIONS.put("image/gif", ".gif");
    }
}
