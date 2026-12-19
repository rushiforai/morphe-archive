package app.template.extension.runna;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Process;
import app.template.extension.shared.settings.MorpheSettings;

/**
 * Expert-only helper: scripts the Morphe switches from a broadcast.
 *
 * <p>Example:
 * {@code adb shell am broadcast -a app.template.extension.runna.SET_SWITCH
 * --ez runna_pro_unlock true --ez runna_disable_sentry false}
 *
 * <p>Only the shell/root UID may drive it; every other caller is ignored. Some
 * OEM battery optimisers defer manifest broadcasts to background apps, so the
 * activity-start path ({@link RunnaSwitchControl}) is the reliable one.</p>
 */
public final class RunnaSwitchControlReceiver extends BroadcastReceiver {
    public static final String ACTION = "app.template.extension.runna.SET_SWITCH";

    @Override
    public void onReceive(Context context, Intent intent) {
        // The sender UID is available from API 35 on; older devices simply cannot
        // drive the receiver.
        if (android.os.Build.VERSION.SDK_INT < 35) return;
        int uid = getSentFromUid();
        if (uid != Process.SHELL_UID && uid != Process.ROOT_UID) return;
        if (intent == null || !ACTION.equals(intent.getAction())) return;
        RunnaSwitchControl.applyExtras(context, intent.getExtras());
    }
}
