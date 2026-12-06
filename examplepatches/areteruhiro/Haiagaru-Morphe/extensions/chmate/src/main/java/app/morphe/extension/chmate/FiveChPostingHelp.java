package app.morphe.extension.chmate;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import java.lang.ref.WeakReference;
import java.util.concurrent.TimeUnit;

/** Local help for a 5ch rejection whose cause is not specified by the server. */
final class FiveChPostingHelp {
    static final String ENABLED = "fiveChPostingErrorHelp";
    static final String LABEL = "5chの投稿エラーに対処案内を表示";
    static final String DESCRIPTION = "「余所でやってください。」と表示された場合に、公式の早見表を案内します。初期OFFです。";
    private static final String GUIDE = "https://info.5ch.io/index.php?title="
            + Uri.encode("書き込めない時の早見表");
    private static final long NOTICE_INTERVAL = TimeUnit.HOURS.toMillis(3);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static long lastNotice = -NOTICE_INTERVAL;

    private FiveChPostingHelp() {}

    static boolean matches(String target, CharSequence error) {
        if (error == null || error.length() > 4096 || !HiddenIdRules.fiveCh(target)) return false;
        String message = error.toString().trim();
        return message.equals("余所でやってください。") || message.equals("ERROR: 余所でやってください。")
                || message.equals("ERROR：余所でやってください。") || message.equals("ＥＲＲＯＲ！：余所でやってください。");
    }

    static void offer(Activity activity, String target, CharSequence error) {
        if (activity == null || !FeatureSwitches.enabled(ENABLED, false) || !matches(target, error)) return;
        WeakReference<Activity> owner = new WeakReference<>(activity);
        MAIN.postDelayed(() -> {
            Activity editor = owner.get();
            if (editor == null || editor.isFinishing() || editor.isDestroyed() || !editor.hasWindowFocus()
                    || !FeatureSwitches.enabled(ENABLED, false)) return;
            long now = SystemClock.elapsedRealtime();
            if (now - lastNotice < NOTICE_INTERVAL) return;
            lastNotice = now;
            new HaiagaruDialog.Builder(editor).setTitle("5chの投稿エラー")
                    .setMessage("このエラーは、表示されたメッセージだけでは原因を特定できません。公式の早見表で案内を確認できます。")
                    .setNegativeButton("閉じる", null)
                    .setPositiveButton("公式の早見表を開く", (dialog, which) -> {
                        try {
                            editor.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(GUIDE)));
                        } catch (ActivityNotFoundException errorOpeningBrowser) {
                            android.widget.Toast.makeText(editor, "ブラウザーを開けませんでした",
                                    android.widget.Toast.LENGTH_SHORT).show();
                        }
                    }).show();
        }, 450);
    }
}
