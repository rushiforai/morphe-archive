package app.charlesattend.extension.bereal;

import android.annotation.SuppressLint;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.provider.MediaStore;
import android.util.Log;
import android.webkit.MimeTypeMap;

import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@SuppressWarnings("unused")
public final class SavePostPatch {
    private static final String TAG = "SavePostPatch";

    /** The field names are obfuscated, but toString() is not: "picture=BeRealMedia(uri=file:///x.webp, height=". */
    private static final Pattern MEDIA = Pattern.compile("(\\w+)=BeRealMedia\\(uri=(.+?), height=");

    /**
     * Called when the server has accepted a post. The app deletes the local files soon after this
     * call, so the copy is synchronous. An error here must never make the post fail.
     */
    public static void savePost(Object post) {
        try {
            Context context = currentApplication();
            String name = "BeReal_" + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
            Matcher media = MEDIA.matcher(String.valueOf(post));
            int count = 0;
            while (media.find()) {
                if ("thumbnail".equals(media.group(1))) continue;
                count++;
                try {
                    save(context.getContentResolver(), media.group(2), name + "_" + count);
                } catch (Throwable t) {
                    Log.e(TAG, "Could not save media " + count, t);
                }
            }
            if (count == 0) Log.e(TAG, "Found no media in the post");
        } catch (Throwable t) {
            Log.e(TAG, "Could not save the post", t);
        }
    }

    private static void save(ContentResolver resolver, String source, String name) throws Exception {
        // The app uses both paths and file:// URIs.
        Uri sourceUri = Uri.parse(source.startsWith("/") ? "file://" + source : source);
        String extension = MimeTypeMap.getFileExtensionFromUrl(source).toLowerCase(Locale.US);
        String mimeType = MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension);
        if (mimeType == null) mimeType = "image/jpeg";

        ContentValues values = new ContentValues();
        values.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
        values.put(MediaStore.MediaColumns.MIME_TYPE, mimeType);
        values.put(MediaStore.MediaColumns.RELATIVE_PATH, "Pictures/BeReal");
        // Other apps must not see the file before the copy is complete.
        values.put(MediaStore.MediaColumns.IS_PENDING, 1);
        Uri target = resolver.insert(mimeType.startsWith("video/")
                ? MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                : MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);

        try (InputStream in = resolver.openInputStream(sourceUri);
             OutputStream out = resolver.openOutputStream(target)) {
            byte[] buffer = new byte[65536];
            for (int read; (read = in.read(buffer)) != -1; ) out.write(buffer, 0, read);
        } catch (Throwable t) {
            resolver.delete(target, null, null);
            throw t;
        }

        ContentValues done = new ContentValues();
        done.put(MediaStore.MediaColumns.IS_PENDING, 0);
        resolver.update(target, done, null, null);
    }

    @SuppressLint({"PrivateApi", "DiscouragedPrivateApi"})
    private static Context currentApplication() throws Exception {
        return (Context) Class.forName("android.app.ActivityThread")
                .getMethod("currentApplication").invoke(null);
    }
}
