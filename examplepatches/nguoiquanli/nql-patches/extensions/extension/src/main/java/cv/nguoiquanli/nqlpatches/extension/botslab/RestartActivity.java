// SPDX-License-Identifier: GPL-3.0-only
package cv.nguoiquanli.nqlpatches.extension.botslab;

import android.app.Activity;
import android.content.Intent;
import android.os.*;
import android.widget.Toast;

/** Hand off to a private, foreground activity before restarting the Flutter engine. */
public final class RestartActivity extends Activity {
    private static final String OWNER="owner";
    private final Handler main=new Handler(Looper.getMainLooper());
    private Intent launch;
    private boolean waiting;

    static void restart(Activity source) {
        Messenger owner=new Messenger(new Handler(Looper.getMainLooper(),msg -> {
            source.finishAffinity();
            android.os.Process.killProcess(android.os.Process.myPid());
            return true;
        }));
        try {
            source.startActivity(new Intent(source,RestartActivity.class)
                    .putExtra(OWNER,owner)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_MULTIPLE_TASK));
        } catch (RuntimeException error) {
            fallback(source);
        }
    }

    private static void fallback(Activity activity) {
        Toast.makeText(activity,Settings.vi(activity)?"Đã lưu. Vui lòng mở lại Botslab.":
                "Saved. Please reopen Botslab.",Toast.LENGTH_LONG).show();
    }

    @Override protected void onResume() {
        super.onResume();
        if (waiting) return;
        waiting=true;
        Messenger owner=getIntent().getParcelableExtra(OWNER);
        launch=getPackageManager().getLaunchIntentForPackage(getPackageName());
        if (owner==null || launch==null
                || !ApplicationProcess.isRestart()) {
            fallback(this);
            finish();
            return;
        }
        try {
            // The original process must have exited before a fresh FlutterJNI.init.
            owner.getBinder().linkToDeath(() -> main.post(this::reopen),0);
            owner.send(Message.obtain());
        } catch (RemoteException gone) {
            reopen();
        }
    }

    private void reopen() {
        if (isFinishing() || isDestroyed()) return;
        try {
            startActivity(launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TASK));
        } catch (RuntimeException error) { fallback(this); }
        finishAndRemoveTask();
    }

    private static final class ApplicationProcess {
        static boolean isRestart() {
            return Build.VERSION.SDK_INT<28 || android.app.Application.getProcessName().endsWith(":nql_restart");
        }
    }
}
