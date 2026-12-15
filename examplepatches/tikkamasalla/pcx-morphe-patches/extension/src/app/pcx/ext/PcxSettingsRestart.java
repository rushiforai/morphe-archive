package app.pcx.ext;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;

/**
 * Restarts the app from a second process (":pcxrestart", declared by the Mod settings patch): it ends the main process, then starts the
 * launcher activity from its own foreground window, so the new main process is a clean start. Started by the Restart app button.
 */
public final class PcxSettingsRestart extends Activity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        try {
            int pid = getIntent().getIntExtra("pid", 0);
            Intent launch = getPackageManager().getLaunchIntentForPackage(getPackageName());
            if (pid > 0 && pid != Process.myPid()) Process.killProcess(pid);
            if (launch != null) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(launch);
            }
        } catch (Throwable ignored) {
        }
        finish();
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override public void run() { Process.killProcess(Process.myPid()); }
        }, 500);
    }
}
