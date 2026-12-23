/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.content.Context;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * Clean photos sent as files: Telegram draws a photo anew when it's sent as a photo, which leaves its
 * details behind, but a photo sent as a file goes out byte for byte with the place, time and camera
 * still in it.
 *
 * <p>Every file send reads the path it's about to upload through {@link #clean}. A photo with details
 * in it is copied without them and the copy goes out under the same name. The photo on the phone
 * isn't touched. One that can't be followed to its end isn't sent, since nobody could say what's in it.
 */
public final class SentPhotos {
    /** The copies, in the app's cache folder in shared storage. Telegram refuses to send from its private one. */
    static final String FOLDER = "hushtelegram_clean_photos";
    /** A copy stays while its message may still be waiting to go out, or be opened from the chat. */
    static final long KEEP_MS = 7L * 24 * 60 * 60 * 1000;

    private SentPhotos() {}

    /**
     * Injected where a file send opens the file, on the thread that prepares it.
     *
     * @param path the file Telegram is about to send
     * @return the file to send, one that doesn't exist to have Telegram refuse the send
     */
    public static String clean(String path) {
        HookStatus.invoked(FamilyNames.DISABLE_ANALYTICS);
        try {
            if (path == null || !Utils.settingsReady() || !Settings.CLEAN_SENT_PHOTOS.get()) return path;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.DISABLE_ANALYTICS, "clean sent photos switch", failure);
            return path;
        }
        File photo = new File(path);
        // Telegram answers for a file that isn't there or can't be opened.
        if (!photo.isFile() || !photo.canRead()) return path;
        File copy = null;
        try {
            PhotoDetails cleaned = PhotoDetails.of(photo);
            if (cleaned == null) return path;
            copy = new File(folderForOne(), photo.getName());
            cleaned.writeTo(copy);
            HookStatus.counted(FamilyNames.DISABLE_ANALYTICS, "photos cleaned");
            return copy.getPath();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.DISABLE_ANALYTICS, "clean sent photo", failure);
            if (copy != null) delete(copy.getParentFile());
            Utils.showToastLong(L10n.t("Couldn't clean this photo, so it wasn't sent."));
            return new File(new File(photo.getParentFile(), FOLDER), photo.getName()).getPath();
        }
    }

    /** A new folder for one copy, so two photos with one name don't meet. Old copies go first. */
    private static File folderForOne() throws IOException {
        File folder = folder(Utils.getContext());
        if (!folder.mkdirs() && !folder.isDirectory()) throw new IOException("no folder for the copy");
        File made = Files.createTempDirectory(folder.toPath(), "").toFile();
        // The new folder's own time, from the clock the old ones' times came from.
        long cutoff = made.lastModified() - KEEP_MS;
        File[] old = folder.listFiles();
        if (old != null) for (File each : old) if (each.lastModified() < cutoff) delete(each);
        return made;
    }

    private static File folder(Context context) {
        File shared = context.getExternalCacheDir();
        return new File(shared != null ? shared : context.getCacheDir(), FOLDER);
    }

    private static void delete(File file) {
        File[] children = Files.isSymbolicLink(file.toPath()) ? null : file.listFiles();
        if (children != null) for (File child : children) delete(child);
        file.delete();
    }
}
