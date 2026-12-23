/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.extension.hushthreads.download;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Environment;
import android.provider.MediaStore;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

import app.morphe.extension.hushthreads.comments.LoadedReplies;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.diagnostics.DiagnosticCategory;

/**
 * The text file a saved video can take, with what the Downloads switches ask for: the poster's
 * username, the post's text and caption, and the replies Threads had already loaded for it. It's
 * named like the video and goes to Documents, in a folder of the save folder's name. From Android
 * 10, MediaStore takes a text file only under Download or Documents (MediaProvider refuses one
 * under Movies), and Android 9 gets the same folder so the file is in one place on every version.
 *
 * <p>The file is written once the video is published, and never at the video's expense: whatever
 * goes wrong here is one line in the report naming the kind of failure, never the file's name or
 * its words, and the video stays saved. A text file the system stops half way through leaves a
 * pending row, or on Android 9 a hidden file, on the list {@link SaveLeftovers} clears at the next
 * start, the way a video does. A file of the same name already there keeps its words: MediaStore
 * numbers the new one, and on Android 9 {@link MediaStoreWriter#unused} does.
 */
final class PostTextFile {
    private PostTextFile() {
    }

    /** The source the file's one failure line carries in the diagnostic report. */
    private static final String SOURCE = "PostTextFile";

    static final String MIME = "text/plain";

    /**
     * The file's words: an "Author" part with the poster's username, then a "Post" part with the
     * post's text and its caption when the caption says something the text doesn't, then a
     * "Replies" part with the replies Threads had loaded ({@code LoadedReplies.forPost}). Each part
     * sits under its heading, with a blank line between parts. The headings stay in English, the
     * same on every phone. Null when there's nothing to write.
     */
    static String compose(String author, String text, String caption, LoadedReplies.Archive replies,
                          boolean likes, long count, long forwards, long reposts) {
        StringBuilder file = new StringBuilder();
        boolean reposted = likes && (reposts >= 0 || (replies != null && replies.hasReposts()));
        if (reposted) metric(file, "Saved reposts", reposts);
        boolean sent = likes && (forwards >= 0 || (replies != null && replies.hasForwards()));
        if (sent) metric(file, "Saved forwards", forwards);
        // Replies kept while Save dates and counts was on have their dates after it's turned off.
        boolean dated = likes && replies != null && replies.hasDates();
        if (dated) {
            if (file.length() > 0) file.append('\n');
            file.append("Saved reply dates\n");
        }
        boolean counted = likes && (count >= 0 || replies != null);
        if (counted) metric(file, "Saved likes", count);
        String words = trimmed(text);
        String said = trimmed(caption);
        if (said != null && said.equals(words)) said = null;
        String body = words == null ? said : said == null ? words : words + "\n\n" + said;
        // With no replies under it, the post's own Replies line could pass for the heading they'd go
        // under. A file with replies ends with the real one, and any other plain file is as it was typed.
        boolean quoted = file.length() == 0 && replies == null && body != null
                && body.replace("\r\n", "\n").replace('\r', '\n').contains("\n\nReplies\n");
        if (quoted) file.append("Quoted text\n");
        String name = trimmed(author);
        if (name != null) part(file, "Author", (name.startsWith("@") ? "" : "@") + name);
        if (body != null) {
            part(file, "Post", quoted || counted || dated || sent || reposted ? escapeCaption(body) : body);
        }
        if (replies != null) {
            if (file.length() > 0) file.append('\n');
            file.append("Replies\n");
            replies.appendTo(file, likes, sent, reposted);
            file.append('\n');
        }
        return file.length() == 0 ? null : file.toString();
    }

    private static void metric(StringBuilder file, String heading, long count) {
        if (file.length() > 0) file.append('\n');
        file.append(heading).append("\nPost: ");
        if (count < 0) file.append('?'); else file.append(count);
        file.append('\n');
    }

    /** In a metadata-bearing archive a literal heading inside a caption is always content. */
    private static String escapeCaption(String text) {
        text = text.replace("\r\n", "\n").replace('\r', '\n');
        StringBuilder escaped = null;
        int copied = 0;
        for (int at = 0; at < text.length();) {
            int lf = text.indexOf('\n', at);
            int end = lf < 0 ? text.length() : lf;
            if (text.startsWith("| ", at) || (end - at == 7 && text.startsWith("Replies", at))) {
                if (escaped == null) escaped = new StringBuilder(text.length() + 2);
                escaped.append(text, copied, at).append("| ");
                copied = at;
            }
            at = end + 1;
        }
        return escaped == null ? text : escaped.append(text, copied, text.length()).toString();
    }

    private static void part(StringBuilder file, String heading, String body) {
        if (file.length() > 0) file.append('\n');
        file.append(heading).append('\n').append(body).append('\n');
    }

    private static String trimmed(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    /**
     * Returns the actual published file, which can be numbered independently of the video.
     * Use the folder chosen when the video opened, even if settings changed during the save.
     */
    static Uri write(Context context, String leaf, String stem, String words) throws IOException {
        byte[] bytes = words.getBytes(StandardCharsets.UTF_8);
        String name = stem + ".txt";
        return MediaStoreWriter.legacyStorage()
                ? writeFile(context, leaf, name, bytes)
                : writeRow(context, Environment.DIRECTORY_DOCUMENTS + "/" + leaf, name, bytes);
    }

    /** The one line a text file that wasn't written leaves: its kind of failure, never a name or a word. */
    static void failed(Throwable failure) {
        try {
            String kind = failure == null ? "unknown" : failure.getClass().getSimpleName();
            Logger.diagnosticError(DiagnosticCategory.DOWNLOADS, SOURCE,
                    () -> "the video is saved but its text file isn't (" + kind + ")", null);
        } catch (Throwable ignored) {
            // The report is best effort here: the video is saved either way.
        }
    }

    /**
     * Android 10 and later: a pending row in MediaStore's Files table, on the list of pending rows
     * before a byte goes in, published once the words are in, and removed if anything fails.
     */
    private static Uri writeRow(Context context, String folder, String name, byte[] bytes) throws IOException {
        ContentResolver resolver = context.getContentResolver();
        ContentValues values = new ContentValues();
        values.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
        values.put(MediaStore.MediaColumns.MIME_TYPE, MIME);
        // No leading slash. MediaStore checks this against its own directory names.
        values.put(MediaStore.MediaColumns.RELATIVE_PATH, folder);
        values.put(MediaStore.MediaColumns.IS_PENDING, 1);
        Uri row = resolver.insert(MediaStore.Files.getContentUri("external"), values);
        if (row == null) throw new IOException("MediaStore refused the text file");
        boolean published = false;
        try {
            if (!SaveLeftovers.pending(context, row)) {
                throw new IOException("the list of pending rows could not hold the text file");
            }
            try (OutputStream out = resolver.openOutputStream(row, "w")) {
                if (out == null) throw new IOException("MediaStore gave no way to write the text file");
                out.write(bytes);
            }
            ContentValues publish = new ContentValues();
            publish.put(MediaStore.MediaColumns.IS_PENDING, 0);
            if (resolver.update(row, publish, null, null) != 1) {
                throw new IOException("MediaStore did not publish the text file");
            }
            published = true;
            SaveLeftovers.settled(context, row);
            return row;
        } finally {
            if (!published) remove(context, row);
        }
    }

    private static void remove(Context context, Uri row) {
        try {
            if (context.getContentResolver().delete(row, null, null) > 0) SaveLeftovers.settled(context, row);
        } catch (Throwable ignored) {
            // Left on the list, so the sweep when Threads next starts tries again.
        }
    }

    /**
     * Android 9: a hidden file in Documents/[leaf] on the list of leftovers before a byte goes in,
     * renamed when the words are in, never over another file, and handed to the scanner.
     */
    private static Uri writeFile(Context context, String leaf, String name, byte[] bytes) throws IOException {
        if (!MediaStoreWriter.mayWrite(context)) {
            throw new IOException("Android 9 writes to shared storage only with the storage permission");
        }
        File folder = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS), leaf);
        if (!folder.mkdirs() && !folder.isDirectory()) throw new IOException("the text file's folder could not be made");
        File work = File.createTempFile(MediaStoreWriter.LEGACY_PENDING_PREFIX, ".tmp", folder);
        Uri listed = Uri.fromFile(work);
        boolean named = false;
        try {
            if (!SaveLeftovers.pending(context, listed)) {
                throw new IOException("the list of pending files could not hold the text file");
            }
            try (OutputStream out = new FileOutputStream(work)) {
                out.write(bytes);
            }
            File finished;
            synchronized (MediaStoreWriter.LEGACY_COMMIT_LOCK) {
                finished = MediaStoreWriter.unused(folder, name);
                if (!work.renameTo(finished)) throw new IOException("the text file could not take its name");
            }
            named = true;
            SaveLeftovers.settled(context, listed);
            try {
                MediaScannerConnection.scanFile(context, new String[] { finished.getPath() }, new String[] { MIME }, null);
            } catch (Throwable ignored) {
                // The file is saved, and a file manager finds it at the next scan.
            }
            return Uri.fromFile(finished);
        } finally {
            if (!named && (!work.exists() || work.delete())) SaveLeftovers.settled(context, listed);
        }
    }
}
