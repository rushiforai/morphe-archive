package semicoloncolonel.mobilestream.extension.paramount.misc;

import android.util.Log;

/**
 * Removes the quality filters that Paramount+ attaches to each stream.
 *
 * The session-token response carries the stream's filters twice: as DAI ad
 * parameters (dai-excl lists excluded resolutions, dai-sr a bitrate range) and
 * as path segments of the non-DAI stream URL (b(min,max) and r(WxH)). The patch
 * routes both through these methods, which drop the resolution and bitrate
 * filters and keep the language filters.
 */
@SuppressWarnings("unused")
public final class ParamountServerQuality {
    private static final String TAG = "MSP-PARAMOUNT";

    private ParamountServerQuality() {
    }

    /** Drops resolution: entries from a dai-excl list. */
    public static String exclude(String value) {
        if (value == null || !value.contains("resolution:")) return value;
        StringBuilder out = new StringBuilder();
        for (String part : value.split(",")) {
            if (part.trim().startsWith("resolution:")) continue;
            if (out.length() > 0) out.append(',');
            out.append(part);
        }
        Log.d(TAG, "dai-excl: " + value + " -> " + out);
        return out.toString();
    }

    /** Lifts the upper bound of a dai-sr bitrate range, keeping the lower one. */
    public static String bitrate(String value) {
        if (value == null) return null;
        int colon = value.indexOf(':');
        String result = (colon < 0 ? value : value.substring(0, colon)) + ":100000000";
        Log.d(TAG, "dai-sr: " + value + " -> " + result);
        return result;
    }

    /** Drops b(...) and r(...) filter segments from a bakery stream URL. */
    public static String url(String value) {
        if (value == null) return null;
        String result = value.replaceAll("/[br]\\([^/]*\\)", "");
        if (!result.equals(value)) Log.d(TAG, "streamingUrl: " + value + " -> " + result);
        return result;
    }
}
