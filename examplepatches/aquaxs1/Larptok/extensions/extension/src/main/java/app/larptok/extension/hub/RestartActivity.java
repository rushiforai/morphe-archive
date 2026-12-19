package app.larptok.extension.hub;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;

/**
 * Restarts TikTok. Runs in a process of its own (":larptok_restart"), so it is still on screen
 * after TikTok's process has ended, and it opens TikTok again from the foreground, which Android
 * allows where a delayed start from the background is blocked.
 */
public final class RestartActivity extends Activity {
    public static final String EXTRA_PID = "larptok_pid";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        final int pid = getIntent().getIntExtra(EXTRA_PID, -1);
        if (pid > 0) Process.killProcess(pid);
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                Intent launch = getPackageManager().getLaunchIntentForPackage(getPackageName());
                if (launch != null) {
                    launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(launch);
                }
                finish();
                Process.killProcess(Process.myPid());
            }
        }, 300);
    }
}
