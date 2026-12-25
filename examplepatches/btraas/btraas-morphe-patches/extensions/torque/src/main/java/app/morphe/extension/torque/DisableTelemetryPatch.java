package app.morphe.extension.torque;

import android.net.Uri;

/** Marks whether "Disable telemetry" is included. See {@link Network}. */
@SuppressWarnings("unused")
public final class DisableTelemetryPatch {
    private DisableTelemetryPatch() {
    }

    /** Replaced by the patch. */
    public static boolean isPatchIncluded() {
        return false;
    }

    /**
     * Injection point. The dashboard map loads OpenStreetMap tiles through Torque's servers, as
     * http://mapsN.torque-bhp.com/map/?z=Z&x=X&y=Y. Loads them from OpenStreetMap instead.
     */
    public static String mapTileUrl(String url) {
        try {
            Uri uri = Uri.parse(url);
            int z = Integer.parseInt(uri.getQueryParameter("z"));
            int x = Integer.parseInt(uri.getQueryParameter("x"));
            int y = Integer.parseInt(uri.getQueryParameter("y"));
            return "https://tile.openstreetmap.org/" + z + "/" + x + "/" + y + ".png";
        } catch (RuntimeException ex) {
            return url;
        }
    }
}
