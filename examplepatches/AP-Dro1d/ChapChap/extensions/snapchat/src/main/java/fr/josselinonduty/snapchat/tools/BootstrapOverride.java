package fr.josselinonduty.snapchat.tools;

import android.content.Context;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;

import fr.josselinonduty.snapchat.Prefs;

/**
 * ClientBootstrapOverride: writes Snapchat's ClientBootstrapManager file
 * files/client-bootstrap/appearancestartupconfig ({0,0,0,state}) so the next launch starts in
 * the chosen appearance (state 0 = always light, 1 = always dark). Off removes the file again.
 */
public final class BootstrapOverride {
    private static final String TAG = "SnapTweaksBootstrap";

    private BootstrapOverride() {}

    public static void apply(Context context) {
        if (context == null) return;
        try {
            int mode = Prefs.getInt(Prefs.BOOTSTRAP_APPEARANCE, 0);
            File dir = new File(context.getFilesDir(), "client-bootstrap");
            File file = new File(dir, "appearancestartupconfig");
            if (mode == 1 || mode == 2) {
                if (!dir.exists()) dir.mkdirs();
                byte state = (byte) (mode == 1 ? 0 : 1);
                byte[] bytes = new byte[]{0, 0, 0, state};
                FileOutputStream out = new FileOutputStream(file);
                try {
                    out.write(bytes);
                    out.flush();
                } finally {
                    out.close();
                }
                Prefs.setBool(Prefs.BOOTSTRAP_WRITTEN, true);
                Log.i(TAG, "wrote appearancestartupconfig state=" + state);
            } else if (Prefs.getBool(Prefs.BOOTSTRAP_WRITTEN, false)) {
                boolean deleted = file.exists() && file.delete();
                Prefs.setBool(Prefs.BOOTSTRAP_WRITTEN, false);
                Log.i(TAG, "removed appearancestartupconfig=" + deleted);
            }
        } catch (Throwable t) {
            Log.w(TAG, "bootstrap override failed: " + t);
        }
    }
}
