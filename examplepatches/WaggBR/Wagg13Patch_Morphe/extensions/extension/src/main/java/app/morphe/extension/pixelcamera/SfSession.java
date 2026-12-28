// Ported from euthopiar-patches (GPL-3.0): app.euthopiar.extension.pixelcamera.SfSession.java
package app.morphe.extension.pixelcamera;

import android.util.Log;

/**
 * Modalità di sessione del driver. L'app OnePlus apre la fotocamera con operation mode 0x8001 (log CamX
 * "configure_streams() operation_mode: 0x8001"), la Pixel Camera con 0x0. Con "Sessione come OnePlus" o con
 * session_op_mode si usa la stessa del OnePlus.
 */
public final class SfSession {
    private SfSession() {}

    public static int operationMode(int appMode) {
        int forced = SfSettings.integer(SfSettings.SESSION_OP_MODE, 0);
        int mode = forced != 0 ? forced
                : (SfSettings.bool(SfSettings.SNAPDRAGON_MODE, false) || SfIsp.enabled()) && appMode == 0 ? 0x8001 : appMode;
        if (mode != appMode) Log.i("EuthopiarSession", "modalità di sessione " + appMode + " -> 0x" + Integer.toHexString(mode));
        return mode;
    }
}
