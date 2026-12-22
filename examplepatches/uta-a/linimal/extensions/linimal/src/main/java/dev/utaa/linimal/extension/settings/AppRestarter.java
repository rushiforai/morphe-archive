package dev.utaa.linimal.extension.settings;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.AlertDialog;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.os.Messenger;
import android.os.Process;
import android.os.SystemClock;
import android.widget.Toast;

import java.lang.ref.WeakReference;

import dev.utaa.linimal.extension.i18n.LinimalText;

/** 表示系の設定を変えたあと、反映に必要な LINE の再起動を確認して行います。 */
final class AppRestarter {
    static final String TITLE = "再起動が必要です";
    static final String MESSAGE = "この設定の変更にはアプリの再起動が必要です。今すぐ再起動しますか？\n"
            + "送信中のメッセージなど、実行中の処理は中断されます。";
    static final String MANUAL_RESTART = "再起動できませんでした。LINE を閉じて開き直してください。";
    // 確認後の依頼だけを一度受け付けます。設定画面のプロセスのメインスレッドからのみ操作します。
    private static Handler pending;

    private AppRestarter() {
    }

    static void confirm(Activity activity) {
        confirm(activity, null);
    }

    /**
     * 再起動の確認を表示し、「あとで」またはキャンセルで閉じられたときに {@code onLater} を呼びます。
     * ダイアログを出せなかった場合も {@code onLater} を呼び、呼び出し元が処理を続けられるようにします。
     */
    static void confirm(Activity activity, Runnable onLater) {
        try {
            if (activity.isFinishing() || activity.isDestroyed()) {
                runSafely(onLater);
                return;
            }
            AlertDialog dialog = new AlertDialog.Builder(activity)
                    .setTitle(LinimalText.t(TITLE))
                    .setMessage(LinimalText.t(MESSAGE))
                    .setPositiveButton(LinimalText.t("再起動"), (d, which) -> restart(activity))
                    .setNegativeButton(LinimalText.t("あとで"), (d, which) -> runSafely(onLater))
                    .setOnCancelListener(d -> runSafely(onLater))
                    .create();
            dialog.show();
        } catch (Throwable ignored) {
            // 確認を出せなくても、保存した設定は次回の起動で反映されます。
            runSafely(onLater);
        }
    }

    private static void runSafely(Runnable action) {
        if (action == null) {
            return;
        }
        try {
            action.run();
        } catch (Throwable ignored) {
        }
    }

    /**
     * 別プロセスの中継画面（{@link LinimalRestartActivity}）を開き、このプロセスを終了します。
     * 中継画面が LINE の起動画面を新しいプロセスで開きます。
     */
    static void restart(Activity activity) {
        if (pending != null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        try {
            long deadline = SystemClock.elapsedRealtime() + RestartHandoff.TIMEOUT_MS;
            WeakReference<Activity> source = new WeakReference<>(activity);
            Handler handler = new Handler(Looper.getMainLooper(), message -> {
                if (message.getTarget() != pending) {
                    return true;
                }
                int reply = RestartHandoff.validatedReply(message.what, message.sendingUid, Process.myUid(),
                        SystemClock.elapsedRealtime(), deadline);
                Activity current = source.get();
                if (current == null || current.isDestroyed() || current.isFinishing()) {
                    return true;
                }
                if (reply == RestartHandoff.FAILED) {
                    pending = null;
                    showManualRestart(current);
                } else if (reply == RestartHandoff.READY) {
                    // 中継先の準備ができるまでは、元の画面と履歴を残します。
                    try {
                        finishSourceTask(current);
                    } catch (RuntimeException exception) {
                        return true;
                    }
                    Process.killProcess(Process.myPid());
                }
                return true;
            });
            Messenger request = new Messenger(handler);
            pending = handler;
            handler.postDelayed(() -> {
                if (pending == handler) {
                    pending = null;
                    Activity current = source.get();
                    if (current != null && !current.isFinishing() && !current.isDestroyed()) {
                        showManualRestart(current);
                    }
                }
            }, RestartHandoff.TIMEOUT_MS);
            // 起動前に元の画面を閉じない。中継先が起動しなかった場合も再試行できます。
            activity.startActivity(new Intent(activity, LinimalRestartActivity.class)
                    .putExtra(LinimalRestartActivity.EXTRA_REQUEST, request)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_NO_ANIMATION));
        } catch (Throwable ignored) {
            pending = null;
            showManualRestart(activity);
        }
    }

    /** finishAffinity だけでは、空の履歴が再起動ごとに増える端末があります。 */
    private static void finishSourceTask(Activity activity) {
        ActivityManager manager = activity.getSystemService(ActivityManager.class);
        int source = activity.getTaskId();
        if (manager != null && source >= 0) {
            for (ActivityManager.AppTask task : manager.getAppTasks()) {
                ActivityManager.RecentTaskInfo info;
                try {
                    info = task.getTaskInfo();
                } catch (IllegalArgumentException staleTask) {
                    continue;
                }
                ComponentName base = info == null ? null : info.baseActivity;
                if (base != null && RestartHandoff.isSourceTask(source, info.taskId,
                        activity.getPackageName(), base.getPackageName())) {
                    // 起動中の依頼元自身が所有するタスクだけ。中継画面や別タスクには触れません。
                    task.finishAndRemoveTask();
                    return;
                }
            }
        }
        // 履歴に含まれない画面や外部アプリから開いた場合は、自分と同じ affinity の範囲に留めます。
        activity.finishAffinity();
    }

    private static void showManualRestart(Activity activity) {
        try {
            Toast.makeText(activity, LinimalText.t(MANUAL_RESTART), Toast.LENGTH_LONG).show();
        } catch (Throwable ignored) {
            // 案内を出せなくても、保存した設定は次回の起動で反映されます。
        }
    }
}
