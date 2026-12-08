// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketWidgetActionReceiver.java
// Java / Android API 26+ / 1-Tap Home Screen Widget Memory Shuffle & Privacy Blur Action Receiver

package app.zaxor.extension.locket;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * Handles 1-tap Home Screen Widget actions without opening the full Locket app:
 * <ul>
 *   <li>{@link #ACTION_SHUFFLE_MEMORY}: advances the VIP / Favorites memory carousel and refreshes the widget immediately.</li>
 *   <li>{@link #ACTION_TOGGLE_PRIVACY_BLUR}: flips Home Widget Privacy Blur ON/OFF live.</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class LocketWidgetActionReceiver extends BroadcastReceiver {

    public static final String ACTION_SHUFFLE_MEMORY = "app.zaxor.extension.locket.WIDGET_SHUFFLE_MEMORY";
    public static final String ACTION_TOGGLE_PRIVACY_BLUR = "app.zaxor.extension.locket.WIDGET_TOGGLE_BLUR";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (context == null || intent == null) {
            return;
        }
        LocketPatchesSettings.init(context);
        if (LocketPatchesSettings.isPaused()
                || !LocketPatchesSettings.isApplied(LocketPatchFeature.WIDGET_PRO_ENCRYPTED_BACKUP)
                || !LocketPatchesSettings.isActive(LocketPatchFeature.WIDGET_PRO_ENCRYPTED_BACKUP)) {
            return;
        }
        String action = intent.getAction();
        if (ACTION_SHUFFLE_MEMORY.equals(action)) {
            LocketVipWidgetEngine.bumpManualShuffleCursor(context);
            LocketCleanWidget.requestWidgetRefresh(context);
            LocketPatchesLogger.info("WidgetPro", "Shuffled Home Widget memory photo via 1-tap action");
        } else if (ACTION_TOGGLE_PRIVACY_BLUR.equals(action)) {
            boolean cur = LocketPatchesSettings.getOptionBoolean(LocketPatchOption.WIDGET_PRIVACY_BLUR);
            LocketPatchesSettings.setOptionBoolean(context, LocketPatchOption.WIDGET_PRIVACY_BLUR, !cur);
            LocketCleanWidget.requestWidgetRefresh(context);
            LocketPatchesLogger.info("WidgetPro", "Toggled Home Widget Privacy Blur -> " + (!cur));
        }
    }
}
