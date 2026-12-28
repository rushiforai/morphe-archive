package app.mrcool.extension.smartlauncher;

import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Process;
import android.provider.Settings;
import android.widget.Toast;

// The patch implements the launcher's click interface and dismisses the popup before open().
public final class LockedAppAction {
    public final Object popup;
    private final Context context;
    private final String packageName;
    private final boolean uninstall;

    public LockedAppAction(Object popup, Context context, String packageName, boolean uninstall) {
        this.popup = popup;
        this.context = context;
        this.packageName = packageName;
        this.uninstall = uninstall;
    }

    public static String currentPackage(Intent intent, int profile) {
        ComponentName component = intent.getComponent();
        return component == null ? null : currentPackage(component.getPackageName(), profile);
    }

    public static String currentPackage(String packageName, int profile) {
        // Smart Launcher uses -1 for the default profile and UserHandle.hashCode otherwise.
        if (profile != -1 && profile != Process.myUserHandle().hashCode()) return null;
        return packageName == null || packageName.isEmpty() ? null : packageName;
    }

    public void open() {
        Uri app = Uri.fromParts("package", packageName, null);
        if (uninstall) {
            // Android owns confirmation and decides whether the app can be removed.
            if (launch(new Intent(Intent.ACTION_DELETE, app))) return;
        } else {
            Intent store = new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + packageName))
                    .setPackage("com.android.vending");
            if (launch(store) || launch(new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=" + packageName)))) return;
        }
        if (!launch(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, app))) {
            Toast.makeText(context, "App unavailable", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean launch(Intent intent) {
        try {
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            return true;
        } catch (ActivityNotFoundException | SecurityException unavailable) {
            return false;
        }
    }
}
