package semicoloncolonel.mobilestream.extension.peacock.misc;

import android.content.Context;
import android.hardware.display.DisplayManager;
import android.util.Log;
import android.view.Display;

import java.util.ArrayList;

/**
 * Builds the colour spaces Peacock asks its server for.
 *
 * The patch replaces the app's own list, which its settings limit to SDR, with
 * HDR10 and SDR. HDR10 is asked for only when the built-in screen reports HDR10,
 * so a phone without an HDR screen keeps getting SDR streams.
 */
@SuppressWarnings("unused")
public final class PeacockQuality {
    private static final String TAG = "MSP-PEACOCK";
    // Display.HdrCapabilities.HDR_TYPE_HDR10
    private static final int HDR_TYPE_HDR10 = 2;
    private static Boolean hdr10;

    private PeacockQuality() {
    }

    /** Returns HDR10 (when the screen supports it) and SDR, in that order. */
    public static ArrayList<Object> colourSpaces(Object hdr10Value, Object sdrValue) {
        ArrayList<Object> list = new ArrayList<>();
        if (screenSupportsHdr10()) list.add(hdr10Value);
        list.add(sdrValue);
        return list;
    }

    private static boolean screenSupportsHdr10() {
        if (hdr10 != null) return hdr10;
        boolean result = false;
        try {
            Context context = (Context) Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication").invoke(null);
            DisplayManager manager = (DisplayManager) context.getSystemService(Context.DISPLAY_SERVICE);
            Display display = manager.getDisplay(Display.DEFAULT_DISPLAY);
            // Called by reflection: R8 moves direct calls to these newer APIs
            // into a helper class that is not merged into the app.
            Object caps = Display.class.getMethod("getHdrCapabilities").invoke(display);
            if (caps != null) {
                int[] types = (int[]) caps.getClass().getMethod("getSupportedHdrTypes").invoke(caps);
                for (int type : types) {
                    if (type == HDR_TYPE_HDR10) {
                        result = true;
                        break;
                    }
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "HDR check failed: " + t);
        }
        Log.d(TAG, "screen HDR10: " + result);
        hdr10 = result;
        return result;
    }
}
