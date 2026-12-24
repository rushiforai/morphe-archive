package app.x70ny0.extension.pressreader;

import android.os.Build;
import java.util.Locale;

/**
 * Device details the app sends when it registers its anonymous account. The registration service
 * rejects emulator builds (Generic/ranchu/x86_64), so on an emulator these report a real phone
 * instead. On a real device the stock values are returned untouched. The patch passes the stock
 * Build value in; the emulator check is done here so the patch is just a call.
 */
@SuppressWarnings("unused")
public final class Device {
    public static boolean emulator() {
        String model = lower(Build.MODEL);
        String hardware = lower(Build.HARDWARE);
        String product = lower(Build.PRODUCT);
        String fingerprint = lower(Build.FINGERPRINT);
        return model.contains("sdk_gphone")
            || model.contains("emulator")
            || model.contains("android sdk built")
            || hardware.contains("goldfish")
            || hardware.contains("ranchu")
            || product.contains("sdk_gphone")
            || fingerprint.startsWith("generic");
    }

    public static String release(String stock) {
        return emulator() ? "14" : stock;
    }

    public static String manufacturer(String stock) {
        return emulator() ? "Samsung" : stock;
    }

    public static String model(String stock) {
        return emulator() ? "SM-S918B" : stock;
    }

    private static String lower(String s) {
        return s == null ? "" : s.toLowerCase(Locale.ROOT);
    }

    private Device() {}
}
