package dev.utaa.linimal.extension.settings;

import android.app.Activity;
import android.app.Application;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.Messenger;
import android.os.Process;
import android.os.RemoteException;
import android.widget.Toast;

import dev.utaa.linimal.extension.i18n.LinimalText;

/** 別プロセス・別タスクで、元のプロセスが終了してから LINE を開きます。 */
public final class LinimalRestartActivity extends Activity {
    static final String EXTRA_REQUEST = "dev.utaa.linimal.extra.RESTART_REQUEST";
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final android.os.IBinder.DeathRecipient onExit = () -> handler.post(this::launch);
    private Messenger source;
    private ComponentName target;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            source = getIntent().getParcelableExtra(EXTRA_REQUEST);
            if (source == null || !RestartHandoff.PROCESS.equals(Application.getProcessName())) {
                finish();
                return;
            }
            if (getApplication().getClass() != Application.class) {
                // 分離に失敗した場合は、LINE のバックグラウンド処理が走る前に中継プロセスだけを終了します。
                try {
                    source.send(Message.obtain(null, RestartHandoff.FAILED));
                } finally {
                    finish();
                    Process.killProcess(Process.myPid());
                }
                return;
            }
            Intent launch = getPackageManager().getLaunchIntentForPackage(getPackageName());
            target = launch == null ? null : launch.getComponent();
            if (target == null || !getPackageName().equals(target.getPackageName())) {
                source.send(Message.obtain(null, RestartHandoff.FAILED));
                finish();
                return;
            }
            // 監視を先に登録し、古いプロセスへ起動画面が配送される競合を避けます。
            source.getBinder().linkToDeath(onExit, 0);
            handler.postDelayed(this::finish, RestartHandoff.TIMEOUT_MS);
            source.send(Message.obtain(null, RestartHandoff.READY));
        } catch (RemoteException | RuntimeException exception) {
            // 依頼元が生きていれば、そちらのタイムアウトで手動再起動を案内します。
            finish();
        }
    }

    private void launch() {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        try {
            // 26.19.2 の SplashActivity は BROUGHT_TO_FRONT が付くと即座に終了します。
            // 依頼元は応答後に閉じてあるため、背後の別タスクを再利用せず新しいタスクで起動します。
            startActivity(Intent.makeRestartActivityTask(target).addFlags(Intent.FLAG_ACTIVITY_MULTIPLE_TASK));
        } catch (RuntimeException exception) {
            Toast.makeText(getApplicationContext(), LinimalText.t(AppRestarter.MANUAL_RESTART),
                    Toast.LENGTH_LONG).show();
        } finally {
            finish();
        }
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        if (source != null) {
            try {
                source.getBinder().unlinkToDeath(onExit, 0);
            } catch (RuntimeException ignored) {
                // 未登録または終了通知済みです。
            }
        }
        super.onDestroy();
    }
}
