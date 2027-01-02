package app.lowmist.extension.telegramx.downloads;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.webkit.MimeTypeMap;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import org.drinkless.tdlib.TdApi;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Locale;

import app.lowmist.extension.telegramx.settings.Settings;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceUtils;
import app.morphe.extension.shared.Utils;

/**
 * Saves music and other files with the media database of Android.
 * <p>
 * The app copies the file to the folder itself, and gives up without telling the user if a file with the same name
 * exists, if Telegram has no usable name for the file, or if Android does not allow writing to the folder.
 */
@SuppressWarnings("unused")
public final class SaveFilesPatch {

    private static final String DEFAULT_MIME_TYPE = "application/octet-stream";

    /**
     * Android and the file system allow 255 bytes, and Android adds to the name if it is already used.
     */
    private static final int MAXIMUM_NAME_LENGTH = 120;

    private SaveFilesPatch() {
    }

    /**
     * Injection point.
     */
    public static boolean replaceSaving() {
        // Older Android versions have neither this database nor the restrictions that make it necessary.
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && Settings.RELIABLE_FILE_SAVING.get();
    }

    /**
     * Injection point. Called on a background thread.
     *
     * @return The saved file, which the app shows to the user. Null if it failed, and then the app shows nothing.
     */
    @Nullable
    @RequiresApi(Build.VERSION_CODES.Q)
    public static File saveFile(TdApi.File file, @Nullable String mimeType, TdApi.FileType type) {
        try {
            File source = new File(file.local.path);
            if (!source.isFile()) {
                throw new FileNotFoundException(source.getPath());
            }

            boolean isMusic = type instanceof TdApi.FileTypeAudio || type instanceof TdApi.FileTypeVoiceNote;
            return save(source, mimeType, isMusic);
        } catch (Exception ex) {
            Logger.printInfo(() -> "Could not save file", ex);
            Utils.showToastLong(ResourceUtils.getString("lowmist_save_failed") + "\n" + ex.getMessage());
            return null;
        }
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private static File save(File source, @Nullable String originalMimeType, boolean isMusic) throws IOException {
        MimeTypeMap types = MimeTypeMap.getSingleton();
        String extension = getExtension(source.getName());
        String extensionType = extension.isEmpty() ? null : types.getMimeTypeFromExtension(extension);
        String mimeType = getMimeType(originalMimeType, extensionType);
        String name = getFileName(source.getName(), types.getExtensionFromMimeType(mimeType));

        // Android only accepts audio in the music folder. Anything else can only be saved as a download.
        boolean toMusic = isMusic && mimeType.startsWith("audio/");
        String folder = toMusic ? Environment.DIRECTORY_MUSIC : Environment.DIRECTORY_DOWNLOADS;
        Uri collection = toMusic
                ? MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                : MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY);

        Context context = Utils.getContext();
        ContentResolver resolver = context.getContentResolver();

        File existing = findExisting(resolver, collection, folder, name, source.length());
        if (existing != null) return existing;

        ContentValues values = new ContentValues();
        values.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
        values.put(MediaStore.MediaColumns.MIME_TYPE, mimeType);
        values.put(MediaStore.MediaColumns.RELATIVE_PATH, folder);
        // Other apps do not see the file until it is complete.
        values.put(MediaStore.MediaColumns.IS_PENDING, 1);

        Uri uri = resolver.insert(collection, values);
        if (uri == null) throw new IOException("Android did not create " + name);

        try {
            try (InputStream input = new FileInputStream(source);
                 OutputStream output = resolver.openOutputStream(uri)) {
                if (output == null) throw new IOException("Android did not open " + name);
                copy(input, output);
            }

            values.clear();
            values.put(MediaStore.MediaColumns.IS_PENDING, 0);
            resolver.update(uri, values, null, null);
        } catch (Exception ex) {
            resolver.delete(uri, null, null);
            throw ex;
        }

        // Android changes the name if another file already has it.
        File saved = queryPath(resolver, uri, null, null);
        return saved != null
                ? saved
                : new File(Environment.getExternalStoragePublicDirectory(folder), name);
    }

    /**
     * @return The file if it was already saved, so saving it again does not make a second copy.
     */
    @Nullable
    @RequiresApi(Build.VERSION_CODES.Q)
    private static File findExisting(ContentResolver resolver, Uri collection, String folder, String name, long size) {
        File existing = queryPath(
                resolver,
                collection,
                MediaStore.MediaColumns.DISPLAY_NAME + "=? AND "
                        + MediaStore.MediaColumns.SIZE + "=? AND "
                        + MediaStore.MediaColumns.RELATIVE_PATH + "=?",
                new String[]{name, String.valueOf(size), folder + "/"}
        );
        // The database can still have a file that was deleted.
        return existing != null && existing.isFile() ? existing : null;
    }

    @Nullable
    private static File queryPath(ContentResolver resolver, Uri uri, @Nullable String selection, @Nullable String[] arguments) {
        String[] columns = {MediaStore.MediaColumns.DATA};
        try (Cursor cursor = resolver.query(uri, columns, selection, arguments, null)) {
            if (cursor == null || !cursor.moveToFirst()) return null;

            String path = cursor.getString(0);
            return path == null ? null : new File(path);
        }
    }

    public static void copy(InputStream input, OutputStream output) throws IOException {
        byte[] buffer = new byte[64 * 1024];
        int length;
        while ((length = input.read(buffer)) > 0) {
            output.write(buffer, 0, length);
        }
    }

    /**
     * Android adds an extension to the name if the type does not fit the extension it has. The type of the extension
     * is used if possible, because senders use many names for the same type, such as audio/mp3 and audio/x-m4a.
     */
    static String getMimeType(@Nullable String originalType, @Nullable String extensionType) {
        if (Utils.isNotEmpty(extensionType)) return extensionType;
        return Utils.isNotEmpty(originalType) ? originalType.toLowerCase(Locale.ROOT) : DEFAULT_MIME_TYPE;
    }

    /**
     * @return The name without characters that are not allowed, and with an extension if one is known.
     */
    static String getFileName(String originalName, @Nullable String typeExtension) {
        String extension = getExtension(originalName);
        String name = extension.isEmpty()
                ? originalName
                : originalName.substring(0, originalName.length() - extension.length() - 1);
        if (extension.isEmpty() && typeExtension != null) extension = typeExtension;

        name = name.replaceAll("[\\\\/:*?\"<>|\\p{Cntrl}]", "_").trim();
        // A file that starts with a dot is hidden.
        name = name.replaceAll("^\\.+", "");
        if (name.length() > MAXIMUM_NAME_LENGTH) {
            // Do not cut an emoji in half.
            int end = Character.isHighSurrogate(name.charAt(MAXIMUM_NAME_LENGTH - 1))
                    ? MAXIMUM_NAME_LENGTH - 1
                    : MAXIMUM_NAME_LENGTH;
            name = name.substring(0, end).trim();
        }
        if (name.isEmpty()) name = "Telegram";

        return extension.isEmpty() ? name : name + "." + extension;
    }

    /**
     * @return The extension in lowercase without the dot, or an empty string.
     */
    static String getExtension(String name) {
        int dot = name.lastIndexOf('.');
        if (dot < 0) return "";

        String extension = name.substring(dot + 1);
        return extension.matches("[A-Za-z0-9]{1,10}") ? extension.toLowerCase(Locale.ROOT) : "";
    }
}
