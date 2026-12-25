package app.hushmessenger.extension;

import android.media.ExifInterface;
import android.util.Log;
import java.util.Map;

/**
 * Remove photo details (#276): where and when a photo was taken, and on what camera, stay on the phone.
 *
 * <p>Two of Messenger's routes send them. Its photo resizer (SpectrumImageResizerImpl, then bap.FbR on 588 and XfR.Fy1
 * on 589) copies twenty EXIF tags from the photo you picked into the smaller copy it makes, GPS position, altitude and
 * time, the date, the camera's make and model and its exposure settings among them, and saves them with the copy. And
 * msys sends a photo under its passthrough size as the file itself, EXIF and all. With the switch on, the resizer's copy
 * keeps only its rotation, so it still shows the right way up, and every photo goes through Messenger's re-encode, which
 * writes no EXIF. Send photos at original quality already keeps nothing but the rotation in the file it sends.
 */
public final class PhotoDetails {
    static final String KEY = "strip_photo_details";
    /** The getTranscodeConfig entry for the size in KB under which msys sends a photo's own file. */
    static final String PASSTHROUGH = "PASSTHROUGH_THRESHOLD_KB";
    /**
     * Every tag the resizer copies (bNL.A00 on 588, dsk.A00 on 589, and UserComment) but Orientation, then the rest of
     * what says who, where or when, in case a later build copies more.
     */
    static final String[] TAGS = {
        "Make", "Model", "DateTime", "GPSLatitude", "GPSLatitudeRef", "GPSLongitude", "GPSLongitudeRef", "GPSAltitude",
        "GPSAltitudeRef", "GPSDateStamp", "GPSTimeStamp", "GPSProcessingMethod", "WhiteBalance", "FNumber", "ExposureTime",
        "ISOSpeedRatings", "FocalLength", "Flash", "UserComment",
        "DateTimeOriginal", "DateTimeDigitized", "OffsetTime", "OffsetTimeOriginal", "OffsetTimeDigitized", "SubSecTime",
        "SubSecTimeOriginal", "SubSecTimeDigitized", "GPSVersionID", "GPSSatellites", "GPSStatus", "GPSMeasureMode",
        "GPSDOP", "GPSSpeedRef", "GPSSpeed", "GPSTrackRef", "GPSTrack", "GPSImgDirectionRef", "GPSImgDirection",
        "GPSMapDatum", "GPSDestLatitudeRef", "GPSDestLatitude", "GPSDestLongitudeRef", "GPSDestLongitude",
        "GPSDestBearingRef", "GPSDestBearing", "GPSDestDistanceRef", "GPSDestDistance", "GPSAreaInformation",
        "GPSDifferential", "Software", "Artist", "Copyright", "ImageDescription", "ImageUniqueID", "CameraOwnerName",
        "BodySerialNumber", "LensMake", "LensModel", "LensSerialNumber", "MakerNote"
    };

    private PhotoDetails() {}

    /**
     * The resizer's copy, just before Messenger saves the tags it copied into it. With the switch on, every tag that
     * tells where, when or on what goes; the rotation stays.
     */
    public static void scrub(ExifInterface copy) {
        try {
            if (copy == null) return;
            int found = 0;
            for (String tag : TAGS) if (copy.getAttribute(tag) != null) found++;
            // Counted as a use only when there was something to take out.
            if (found == 0 || !Settings.enabled(KEY)) return;
            for (String tag : TAGS) if (copy.getAttribute(tag) != null) copy.setAttribute(tag, null);
            Log.i("HushMessenger", "Photo details: removed " + found + " from Messenger's copy");
        } catch (RuntimeException error) {
            Settings.hookFailedPrivately(KEY, "Photo details couldn't be taken out of a photo", error);
        }
    }

    /**
     * DefaultMediaTranscoder.getTranscodeConfig, on its way out. With the switch on, no photo is small enough to go out as
     * its own file, so each one is re-encoded without its EXIF. Picking the route isn't a use.
     */
    @SuppressWarnings("unchecked")
    public static void transcodeConfig(Map<?, ?> config) {
        try {
            if (config == null) return;
            Object threshold = config.get(PASSTHROUGH);
            if (!(threshold instanceof Integer) || (Integer) threshold <= 0 || !Settings.wouldUse(KEY)) return;
            ((Map<Object, Object>) config).put(PASSTHROUGH, 0);
        } catch (RuntimeException error) {
            Settings.hookFailedPrivately(KEY, "Photo details couldn't stop small photos going out untouched", error);
        }
    }
}
