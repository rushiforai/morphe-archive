package app.template.extension.phaseai.accounts;

import android.app.Activity;
import android.content.Intent;

/** Restarts the host app so a staged account add/switch is applied from a clean process. */
public final class AccountRestart {
    private AccountRestart() {}

    public static boolean restart(Activity activity) {
        if (activity == null) return false;
        try {
            android.content.Context context = activity.getApplicationContext();
            Intent launch = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
            if (launch == null) return false;
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            context.startActivity(launch);
            Runtime.getRuntime().exit(0);
            return true;
        } catch (Throwable failure) {
            return false;
        }
    }
}
