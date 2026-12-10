package miui.cloud.stat;

import android.content.Context;
import android.content.Intent;

public final class MiCloudStatUtil {
    private MiCloudStatUtil() {}

    private static final String CLOUD_ACTIVITY = "app.morphe.extension.miuinotes.account.XiaomiCloudActivity";

    /**
     * Opens the Mi Cloud settings. Outside MIUI that screen does not exist; when the "Xiaomi cloud sync"
     * patch is applied its own screen is declared in the manifest and opened instead, otherwise nothing happens.
     */
    public static void startMiCloudMainActivity(Context context) {
        Intent intent = new Intent().setClassName(context.getPackageName(), CLOUD_ACTIVITY);
        if (intent.resolveActivity(context.getPackageManager()) == null) return;
        if (!(context instanceof android.app.Activity)) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            context.startActivity(intent);
        } catch (RuntimeException ignored) {
            // nothing sensible to show if the screen cannot start
        }
    }
}
