package app.aqua.extension.locket.privacy;

import android.content.Context;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Build;

import java.io.File;

import app.aqua.extension.locket.settings.LocketSettings;

/**
 * Strips identifying JPEG EXIF metadata (GPS, camera make/model, software, datetime)
 * on local file uploads when enabled in Aqua Settings.
 */
@SuppressWarnings("unused")
public final class LocketExifScrubber {

    private static final String[] TAGS_TO_CLEAR = new String[] {
        ExifInterface.TAG_GPS_LATITUDE,
        ExifInterface.TAG_GPS_LATITUDE_REF,
        ExifInterface.TAG_GPS_LONGITUDE,
        ExifInterface.TAG_GPS_LONGITUDE_REF,
        ExifInterface.TAG_GPS_ALTITUDE,
        ExifInterface.TAG_GPS_ALTITUDE_REF,
        ExifInterface.TAG_GPS_TIMESTAMP,
        ExifInterface.TAG_GPS_DATESTAMP,
        ExifInterface.TAG_MAKE,
        ExifInterface.TAG_MODEL,
        ExifInterface.TAG_SOFTWARE,
        ExifInterface.TAG_DATETIME,
        ExifInterface.TAG_DATETIME_ORIGINAL,
        ExifInterface.TAG_DATETIME_DIGITIZED,
    };

    private LocketExifScrubber() { }

    public static void scrubBeforeUpload(Uri uri) {
        if (uri == null || !LocketSettings.isExifScrubEnabled()) return;
        if (!"file".equalsIgnoreCase(uri.getScheme())) return;
        String path = uri.getPath();
        if (path == null || path.isEmpty()) return;
        File file = new File(path);
        if (!file.exists() || !file.isFile()) return;
        String lower = path.toLowerCase();
        if (!lower.endsWith(".jpg") && !lower.endsWith(".jpeg")) return;

        try {
            ExifInterface exif = new ExifInterface(path);
            for (String tag : TAGS_TO_CLEAR) {
                exif.setAttribute(tag, null);
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                exif.setAttribute("UserComment", null);
            }
            exif.saveAttributes();
        } catch (Throwable ignored) {
        }
    }
}
