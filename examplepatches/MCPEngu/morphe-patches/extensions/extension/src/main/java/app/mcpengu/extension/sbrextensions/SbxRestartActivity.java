package app.mcpengu.extension.sbrextensions;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.Intent;
import android.os.Bundle;

/**
 * Brings Samsung Internet back after the extensions page's Restart.
 *
 * A relaunch started from the browser process itself dies with that process (the new
 * activity is created in the old process before it exits), so this invisible activity runs
 * in its own process ({@code :sbxrestart}) and task: it waits for the browser process to
 * be gone, starts the launcher activity - allowed, as this activity is in the foreground -
 * and exits. The fresh browser process runs the boot provider, which writes the profile
 * prefs before the profile loads.
 */
public final class SbxRestartActivity extends Activity {
    static final String EXTRA_PID = "app.mcpengu.sbx.RESTART_PID";

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        final int pid = getIntent().getIntExtra(EXTRA_PID, -1);
        new Thread(() -> {
            long start = System.currentTimeMillis();
            // Not /proc/<pid>: it reads as absent from this process, which relaunched into
            // the dying browser process.
            for (int i = 0; i < 200 && pid > 0 && isRunning(pid); i++) {
                try {
                    Thread.sleep(50);
                } catch (InterruptedException e) {
                    break;
                }
            }
            SbxManager.log("restart: browser pid " + pid + " alive=" + isRunning(pid) + " after "
                    + (System.currentTimeMillis() - start) + " ms, relaunching");
            runOnUiThread(() -> {
                try {
                    Intent launch = getPackageManager().getLaunchIntentForPackage(getPackageName());
                    if (launch != null) {
                        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                                | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(launch);
                    }
                } catch (Throwable t) {
                    SbxManager.log("restart: relaunch failed: " + t);
                }
                finish();
                android.os.Process.killProcess(android.os.Process.myPid());
            });
        }, "sbx-restart").start();
    }

    /** True while the app's process with this pid is alive (own-uid processes are listed). */
    private boolean isRunning(int pid) {
        ActivityManager am = (ActivityManager) getSystemService(ACTIVITY_SERVICE);
        java.util.List<ActivityManager.RunningAppProcessInfo> list =
                am != null ? am.getRunningAppProcesses() : null;
        if (list == null) return false;
        for (ActivityManager.RunningAppProcessInfo info : list) {
            if (info.pid == pid) return true;
        }
        return false;
    }
}
