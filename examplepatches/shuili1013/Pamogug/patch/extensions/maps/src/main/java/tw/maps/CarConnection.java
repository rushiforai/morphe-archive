package tw.maps;

import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.util.Log;

/**
 * Whether the phone is on a car's screen with Android Auto, the way CarConnection of androidx.car.app asks for it:
 * https://developer.android.com/training/cars/apps#car-connection
 */
final class CarConnection {
    private static final Uri URI = Uri.parse("content://androidx.car.app.connection");
    private static final String STATE = "CarConnectionState";
    private static final int PROJECTION = 2;
    /** Asked this seldom, as the answer hardly ever changes. */
    private static final long AGAIN_MS = 5000;

    private static long asked = Long.MIN_VALUE / 2;
    private static boolean projecting;

    private CarConnection() {}

    static synchronized boolean projecting(Context app, long now) {
        if (now - asked < AGAIN_MS) return projecting;
        asked = now;
        boolean before = projecting;
        try (Cursor c = app.getContentResolver().query(URI, new String[] {STATE}, null, null, null)) {
            int column = c == null ? -1 : c.getColumnIndex(STATE);
            projecting = column >= 0 && c.moveToNext() && c.getInt(column) == PROJECTION;
        } catch (RuntimeException e) {
            projecting = false;
        }
        if (projecting != before) Log.i("PamogugCameras", "in a car: " + projecting);
        return projecting;
    }
}
