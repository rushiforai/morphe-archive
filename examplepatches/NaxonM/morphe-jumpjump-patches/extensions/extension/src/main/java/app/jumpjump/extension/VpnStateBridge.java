package app.jumpjump.extension;

import android.content.Intent;

@SuppressWarnings("unused")
public final class VpnStateBridge {

    public static volatile boolean qsMode = false;

    private VpnStateBridge() {
    }

    public static void captureFromQs(Intent intent) {
        qsMode = intent != null && intent.getBooleanExtra("from_qs", false);
    }

    public static boolean isQsMode() {
        return qsMode;
    }

    public static String formatModVersion(String original) {
        if (original == null || original.isEmpty()) {
            return "MOD";
        }
        if (original.endsWith(" MOD")) {
            return original;
        }
        return original + " MOD";
    }
}
