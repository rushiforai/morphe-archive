/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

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

import androidx.annotation.RequiresApi;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * Where photos and videos go when they're saved to the gallery (#30). On Android 10 and up,
 * Telegram's Save to gallery and its live photo save fill a ContentValues for MediaStore, and every
 * string they put in it comes through {@link #put}. Only Telegram's two gallery folders are swapped,
 * for the ones picked in {@link Settings#GALLERY_FOLDER}. The file name, its type and the Images or
 * Video collection stay Telegram's, so MediaStore still numbers a file whose name is taken and
 * Telegram still removes a write that failed. Both collections take DCIM on every Android that
 * gets here. On Android 9 and older the same saves copy the file into a folder {@link #older} moves
 * the same way. Camera shots and automatic saving keep their file in Telegram's own storage, which
 * its Clear cache empties, and ask the gallery to show it from there: {@link #addToGallery} gives
 * the picked folder a copy instead (#7, #30), and the folder Telegram's copy sits in gets a
 * .nomedia of ours so the gallery doesn't show it twice.
 */
public final class GalleryFolder {
    /** Telegram's own Pictures/Telegram and Movies/Telegram. */
    public static final String TELEGRAM = "";
    /** Photos and videos together in DCIM/Telegram. */
    public static final String DCIM = "dcim";
    /** Photos in DCIM/Telegram/Photos and videos in DCIM/Telegram/Videos. */
    public static final String DCIM_APART = "dcim-apart";
    /** Every choice, in the order the settings list shows them. */
    public static final List<String> CHOICES = Collections.unmodifiableList(Arrays.asList(TELEGRAM, DCIM, DCIM_APART));

    /** MediaStore.MediaColumns.RELATIVE_PATH, and the two values Telegram gives it for the gallery. */
    static final String RELATIVE_PATH = "relative_path";
    static final String PICTURES = "Pictures/Telegram/";
    static final String MOVIES = "Movies/Telegram/";

    /** Telegram's folders for photos and videos in its own storage. Plus Messenger can drop the "Telegram ". */
    static final List<String> MEDIA_FOLDERS = Collections.unmodifiableList(Arrays.asList("Telegram Images", "Images", "Telegram Video", "Video"));
    /** What our .nomedia holds, so only one of ours is ever removed. */
    static final String MARK = "HushTelegram";

    /** Where the copies go. Tests swap it. */
    interface Store {
        /** Copies [file] into [folder] under shared storage, unless a file of that name and size is there. Whether the gallery has it. */
        boolean copy(File file, String folder, String mime) throws IOException;

        /** Has the gallery look at [path] again: a folder whose .nomedia came or went, or a file, as Telegram's scan would. */
        void rescan(File path);
    }

    static Store store = new SystemStore();
    /** Copies run here, off the thread that asked: a camera result arrives on the main thread. Tests run them in place. */
    static Executor worker = Executors.newSingleThreadExecutor();

    private GalleryFolder() {}

    /**
     * Called first in AndroidUtilities.addMediaToGallery(File), which camera shots and automatic
     * saving use to have the gallery show a file in Telegram's own storage. With a folder picked, a
     * photo or video from there is copied into it in the background and Telegram's scan is skipped,
     * and a copy that fails gets Telegram's scan after all. Anything else goes on to Telegram's scan.
     *
     * @param file the file Telegram wants in the gallery
     * @return whether the copy took the scan's place
     */
    public static boolean addToGallery(File file) {
        if (file == null) return false;
        HookStatus.invoked(FamilyNames.SAVE_DOWNLOADS);
        try {
            if (HushTelegramPause.isPaused()) return false;
            String mime = mime(file.getName());
            File parent = file.getParentFile();
            if (mime == null || parent == null || !inTelegramStorage(file)) return false;
            String folder = folderFor(choice(), mime.startsWith("image/"));
            if (folder == null) {
                unmark(parent);
                return false;
            }
            worker.execute(() -> copyOrScan(file, parent, folder, mime));
            return true;
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.SAVE_DOWNLOADS, "gallery folder copy", t);
            return false;
        }
    }

    /** The copy into the picked folder, with Telegram's copy hidden after, or Telegram's scan when it fails. */
    static void copyOrScan(File file, File parent, String folder, String mime) {
        try {
            if (store.copy(file, folder, mime)) {
                mark(parent);
                HookStatus.counted(FamilyNames.SAVE_DOWNLOADS, "camera and automatic saves copied to the gallery folder");
                return;
            }
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.SAVE_DOWNLOADS, "gallery folder copy", t);
        }
        try {
            store.rescan(file);
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.SAVE_DOWNLOADS, "gallery scan after a failed copy", t);
        }
    }

    /** A photo or video type for a file name, or null for anything else. */
    static String mime(String name) {
        int dot = name.lastIndexOf('.');
        if (dot < 0) return null;
        switch (name.substring(dot + 1).toLowerCase(Locale.ROOT)) {
            case "jpg": case "jpeg": return "image/jpeg";
            case "png": return "image/png";
            case "webp": return "image/webp";
            case "heic": return "image/heic";
            case "gif": return "image/gif";
            case "mp4": case "m4v": return "video/mp4";
            case "mov": return "video/quicktime";
            case "webm": return "video/webm";
            case "mkv": return "video/x-matroska";
            case "3gp": return "video/3gpp";
            default: return null;
        }
    }

    /**
     * Whether a file sits in Telegram's own storage: its app folders, or a photo or video folder of
     * its download folder on Android 9. Telegram's gallery folders and a picked one aren't.
     */
    static boolean inTelegramStorage(File file) {
        String path = file.getAbsolutePath().replace('\\', '/');
        File parent = file.getParentFile();
        return path.contains("/Android/media/") || path.contains("/Android/data/") || parent != null && MEDIA_FOLDERS.contains(parent.getName());
    }

    /** Hides Telegram's photo or video folder in its app media folder from the gallery, which shows the copy instead. */
    static void mark(File folder) throws IOException {
        if (!marks(folder)) return;
        File nomedia = new File(folder, ".nomedia");
        if (nomedia.exists()) return;
        try (OutputStream out = new FileOutputStream(nomedia)) {
            out.write(MARK.getBytes(StandardCharsets.UTF_8));
        }
        store.rescan(folder);
    }

    /** Takes our .nomedia away again once Telegram's folders are back, and leaves anyone else's. */
    static void unmark(File folder) throws IOException {
        if (!marks(folder)) return;
        File nomedia = new File(folder, ".nomedia");
        if (!nomedia.isFile() || nomedia.length() != MARK.length()) return;
        byte[] read = new byte[MARK.length()];
        try (InputStream in = new FileInputStream(nomedia)) {
            if (in.read(read) != read.length || !MARK.equals(new String(read, StandardCharsets.UTF_8))) return;
        }
        if (nomedia.delete()) store.rescan(folder);
    }

    /** Only Telegram's photo and video folders under Android/media, which the gallery would show. */
    private static boolean marks(File folder) {
        return MEDIA_FOLDERS.contains(folder.getName()) && folder.getAbsolutePath().replace('\\', '/').contains("/Android/media/");
    }

    /** MediaStore from Android 10, a plain copy the media scanner is told about on Android 9. */
    static final class SystemStore implements Store {
        @Override public boolean copy(File file, String folder, String mime) throws IOException {
            Context context = Utils.getContext();
            if (context == null) return false;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) return insert(context, file, folder, mime);
            return legacy(context, file, folder, mime);
        }

        @Override public void rescan(File path) {
            Context context = Utils.getContext();
            if (context != null) MediaScannerConnection.scanFile(context, new String[]{path.getPath()}, null, null);
        }

        /** Into MediaStore's images or videos, hidden until it's whole, unless a copy is already there. */
        @RequiresApi(Build.VERSION_CODES.Q)
        private static boolean insert(Context context, File file, String folder, String mime) throws IOException {
            ContentResolver resolver = context.getContentResolver();
            Uri collection = mime.startsWith("image/") ? MediaStore.Images.Media.EXTERNAL_CONTENT_URI : MediaStore.Video.Media.EXTERNAL_CONTENT_URI;
            try (Cursor found = resolver.query(collection, new String[]{MediaStore.MediaColumns._ID},
                    MediaStore.MediaColumns.DISPLAY_NAME + "=? AND " + MediaStore.MediaColumns.RELATIVE_PATH + "=? AND " + MediaStore.MediaColumns.SIZE + "=?",
                    new String[]{file.getName(), folder, String.valueOf(file.length())}, null)) {
                if (found != null && found.moveToFirst()) return true;
            }
            ContentValues values = new ContentValues();
            values.put(MediaStore.MediaColumns.DISPLAY_NAME, file.getName());
            values.put(MediaStore.MediaColumns.RELATIVE_PATH, folder);
            values.put(MediaStore.MediaColumns.MIME_TYPE, mime);
            values.put(MediaStore.MediaColumns.IS_PENDING, 1);
            Uri pending = resolver.insert(collection, values);
            if (pending == null) return false;
            try {
                try (InputStream in = new FileInputStream(file); OutputStream out = resolver.openOutputStream(pending, "w")) {
                    if (out == null) throw new IOException("MediaStore gave no stream");
                    pipe(in, out);
                }
                values.clear();
                values.put(MediaStore.MediaColumns.IS_PENDING, 0);
                if (resolver.update(pending, values, null, null) != 1) throw new IOException("MediaStore didn't publish the copy");
            } catch (IOException | RuntimeException failure) {
                try {
                    resolver.delete(pending, null, null);
                } catch (RuntimeException cleanup) {
                    failure.addSuppressed(cleanup);
                }
                throw failure;
            }
            return true;
        }

        /** Android 9 has no MediaStore folders, so the file goes straight into the folder with the storage permission. */
        @SuppressWarnings("deprecation")
        private static boolean legacy(Context context, File file, String folder, String mime) throws IOException {
            if (context.checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) return false;
            File dir = new File(Environment.getExternalStorageDirectory(), folder);
            if (!dir.mkdirs() && !dir.isDirectory()) return false;
            String name = file.getName();
            int dot = name.lastIndexOf('.');
            File target = new File(dir, name);
            for (int n = 1; target.exists(); n++) {
                if (target.length() == file.length()) return true;
                target = new File(dir, name.substring(0, dot) + " (" + n + ")" + name.substring(dot));
            }
            try (InputStream in = new FileInputStream(file); OutputStream out = new FileOutputStream(target)) {
                pipe(in, out);
            } catch (IOException | RuntimeException failure) {
                if (!target.delete() && target.exists()) failure.addSuppressed(new IOException("Left a partial " + target.getName()));
                throw failure;
            }
            MediaScannerConnection.scanFile(context, new String[]{target.getPath()}, new String[]{mime}, null);
            return true;
        }

        private static void pipe(InputStream in, OutputStream out) throws IOException {
            byte[] buffer = new byte[64 * 1024];
            for (int read; (read = in.read(buffer)) != -1; ) out.write(buffer, 0, read);
        }
    }

    /** Called in place of ContentValues.put(String, String) in Telegram's gallery saves. */
    public static void put(ContentValues values, String key, String value) {
        values.put(key, folder(key, value));
    }

    /**
     * Called on the File Telegram copies a gallery save into before Android 10, right after it's made:
     * Pictures/Telegram or Movies/Telegram under the shared storage. Gives the folder the choice puts it
     * in, under the same storage, and any other folder back as it came.
     */
    public static File older(File folder) {
        File parent = folder.getParentFile();
        File storage = parent == null ? null : parent.getParentFile();
        if (storage == null || !"Telegram".equals(folder.getName())) return folder;
        String value = "Pictures".equals(parent.getName()) ? PICTURES : "Movies".equals(parent.getName()) ? MOVIES : null;
        if (value == null) return folder;
        String moved = folder(RELATIVE_PATH, value);
        return moved.equals(value) ? folder : new File(storage, moved);
    }

    /** The value to save under [key]: a gallery folder the choice moves, else what Telegram gave. */
    static String folder(String key, String value) {
        if (!RELATIVE_PATH.equals(key) || !(PICTURES.equals(value) || MOVIES.equals(value))) return value;
        HookStatus.invoked(FamilyNames.SAVE_DOWNLOADS);
        try {
            String moved = folderFor(choice(), PICTURES.equals(value));
            if (moved == null) return value;
            HookStatus.counted(FamilyNames.SAVE_DOWNLOADS, "gallery folder");
            return moved;
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.SAVE_DOWNLOADS, "gallery folder", t);
            return value;
        }
    }

    /** The folder a choice puts a photo or a video in, or null for Telegram's own. */
    static String folderFor(String choice, boolean photo) {
        if (DCIM.equals(choice)) return "DCIM/Telegram/";
        if (DCIM_APART.equals(choice)) return photo ? "DCIM/Telegram/Photos/" : "DCIM/Telegram/Videos/";
        return null;
    }

    /** The saved choice, or Telegram's folders while paused, before the settings load or when unreadable. */
    static String choice() {
        if (!Utils.settingsReady()) return TELEGRAM;
        String saved = Settings.GALLERY_FOLDER.get();
        return allowed(saved) ? saved : TELEGRAM;
    }

    /** Whether a value is one of the choices. Anything else, a path typed into a file included, isn't. */
    public static boolean allowed(String value) {
        return value != null && CHOICES.contains(value);
    }
}
