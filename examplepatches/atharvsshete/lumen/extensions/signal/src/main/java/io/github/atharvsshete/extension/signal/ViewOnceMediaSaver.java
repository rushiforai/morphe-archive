package io.github.atharvsshete.extension.signal;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.FileUtils;
import android.provider.MediaStore;
import android.util.Log;
import android.webkit.MimeTypeMap;
import android.widget.Toast;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

public final class ViewOnceMediaSaver {
    private static final String TAG = "LumenViewOnceMediaSaver";
    private static final Set<Activity> STARTED_VIEWERS = Collections.newSetFromMap(new WeakHashMap<>());

    private ViewOnceMediaSaver() {}

    // Called on the main thread by Signal's view-once viewer.
    public static void saveOnOpen(Activity activity, Uri media) {
        if (Build.VERSION.SDK_INT < 29 || media == null) {
            return;
        }

        Context context = activity.getApplicationContext();
        String mimeType = getAttachmentContentType(context, media);
        if (mimeType == null) {
            return;
        }

        boolean video = mimeType.startsWith("video/");
        if ((!video && !mimeType.startsWith("image/")) || !STARTED_VIEWERS.add(activity)) {
            return;
        }
        Uri collection = video
                ? MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                : MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY);
        String folder = (video ? Environment.DIRECTORY_MOVIES : Environment.DIRECTORY_PICTURES) + "/Signal";

        InputStream input;
        try {
            // Open the stream before Signal can delete the temporary file when the viewer closes.
            input = getAttachmentStream(context, media);
        } catch (IOException | RuntimeException e) {
            Log.w(TAG, "Could not open media", e);
            input = null;
        }
        if (input == null) {
            Toast.makeText(context, "Couldn't save view-once media", Toast.LENGTH_SHORT).show();
            return;
        }

        InputStream mediaStream = input;
        new Thread(() -> {
            boolean saved = saveMedia(context, mediaStream, mimeType, collection, folder);
            context.getMainExecutor().execute(() ->
                    Toast.makeText(context, saved ? "Saved to " + folder : "Couldn't save view-once media",
                            Toast.LENGTH_SHORT).show());
        }, "Lumen save view-once media").start();
    }

    private static boolean saveMedia(Context context, InputStream input, String mimeType, Uri collection, String folder) {
        ContentResolver resolver = context.getContentResolver();
        String extension = MimeTypeMap.getSingleton().getExtensionFromMimeType(mimeType);
        ContentValues values = new ContentValues();
        values.put(MediaStore.MediaColumns.DISPLAY_NAME,
                "signal-view-once-" + System.currentTimeMillis() + (extension == null ? "" : "." + extension));
        values.put(MediaStore.MediaColumns.MIME_TYPE, mimeType);
        values.put(MediaStore.MediaColumns.RELATIVE_PATH, folder);
        values.put(MediaStore.MediaColumns.IS_PENDING, 1);

        Uri destination = null;
        boolean saved = false;
        try {
            try (input) {
                destination = resolver.insert(collection, values);
                if (destination == null) {
                    return false;
                }
                try (OutputStream output = resolver.openOutputStream(destination)) {
                    if (output == null || FileUtils.copy(input, output) == 0) {
                        return false;
                    }
                }
            }

            values.clear();
            values.put(MediaStore.MediaColumns.IS_PENDING, 0);
            saved = resolver.update(destination, values, null, null) == 1;
            return saved;
        } catch (IOException | RuntimeException e) {
            Log.w(TAG, "Could not save media", e);
            return false;
        } finally {
            if (!saved && destination != null) {
                try {
                    resolver.delete(destination, null, null);
                } catch (RuntimeException e) {
                    Log.w(TAG, "Could not remove pending media", e);
                }
            }
        }
    }

    // The patch replaces these stubs with calls to Signal's existing attachment reader.
    private static String getAttachmentContentType(Context context, Uri media) {
        throw new AssertionError();
    }

    private static InputStream getAttachmentStream(Context context, Uri media) throws IOException {
        throw new AssertionError();
    }
}
