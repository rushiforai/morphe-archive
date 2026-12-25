package app.hushmessenger.extension;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.List;

/**
 * Hands Android the picked new-message sound (#393). A notification channel plays its sound from an address the system
 * opens itself, and a file in Messenger's own folder has none, so this serves that one copy, read only. Not exported:
 * Android lets the system read it as it does any notification sound the app is allowed to read. Anything but the
 * new-message copy is refused.
 */
public final class SoundProvider extends ContentProvider {
    @Override public boolean onCreate() { return true; }

    /** The copy [uri] names, or null when it names anything else. */
    static File fileFor(android.content.Context context, Uri uri) {
        List<String> path = uri.getPathSegments();
        if (context == null || path.size() != 2 || !MessageSound.SOUND.equals(path.get(0))) return null;
        File copy = OwnChatSounds.file(context, MessageSound.SOUND);
        return copy.isFile() ? copy : null;
    }

    @Override public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        if (!"r".equals(mode)) throw new FileNotFoundException("Read only");
        File copy = fileFor(getContext(), uri);
        if (copy == null) throw new FileNotFoundException("No such sound");
        return ParcelFileDescriptor.open(copy, ParcelFileDescriptor.MODE_READ_ONLY);
    }

    @Override public String getType(Uri uri) { return fileFor(getContext(), uri) == null ? null : "audio/*"; }

    @Override public Cursor query(Uri uri, String[] projection, String selection, String[] arguments, String order) { return null; }

    @Override public Uri insert(Uri uri, ContentValues values) { return null; }

    @Override public int delete(Uri uri, String selection, String[] arguments) { return 0; }

    @Override public int update(Uri uri, ContentValues values, String selection, String[] arguments) { return 0; }
}
