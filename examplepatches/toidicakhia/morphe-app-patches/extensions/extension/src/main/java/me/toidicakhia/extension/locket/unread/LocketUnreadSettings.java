package me.toidicakhia.extension.locket.unread;

import android.app.Activity;
import android.content.SharedPreferences;
import java.lang.ref.WeakReference;
import kotlin.jvm.functions.Function1;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.settings.FeatureBoolSetting;
import me.toidicakhia.extension.locket.settings.FeatureIntSetting;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.locket.ui.LocketUiKit;

/** Independent settings and lifecycle owner: no shared Extra/LocketSettings file edits. */
public final class LocketUnreadSettings {
    public static final FeatureBoolSetting UNREAD_COUNT_SPOOF = new FeatureBoolSetting(
            "locket_unread_count_spoof", false, LocketPreferences.PROVIDER, "unreadCountSpoof");
    public static final FeatureIntSetting UNREAD_COUNT = new FeatureIntSetting(
            "locket_unread_count", 0, 0, UnreadCountSpoofer.MAX_COUNT,
            LocketPreferences.PROVIDER, "unreadCountSpoof");
    private static final Function1<Object, Object> MENU_ACTION = new MenuAction();
    private static volatile WeakReference<Activity> currentActivity = new WeakReference<>(null);

    private LocketUnreadSettings() {
    }

    /** The patch's explicit build selection is separate from the default-OFF in-app toggle. */
    public static void markApplied() {
        LocketSettings.markApplied("unreadCountSpoof");
    }

    public static void initialize(android.content.Context context) {
        if (context == null) return;
        me.toidicakhia.extension.locket.settings.LocketPreferences.init(context);
        me.toidicakhia.extension.locket.LocketSettings.markApplied("unreadCountSpoof");
    }

    /** Called from the native count path only; no conversation/read model or message network is accessed. */
    public static int spoofCount(int stockCount) {
        markApplied();
        if (!UNREAD_COUNT_SPOOF.isActive()) return stockCount;

        // Bypass the UI setting's clamp so an invalid stored count leaves the native count alone.
        SharedPreferences prefs = LocketPreferences.get();
        int configuredCount = prefs == null ? UNREAD_COUNT.defaultValue()
                : prefs.getInt(UNREAD_COUNT.key(), UNREAD_COUNT.defaultValue());
        return UnreadCountSpoofer.transform(true, configuredCount, stockCount);
    }

    /** A weak patch-owned host, used only by this row's own Function1; no global UI-owner edits. */
    public static void trackActivity(Activity activity) {
        if (LocketUiKit.isActivityAlive(activity)) {
            currentActivity = new WeakReference<>(activity);
            LocketPreferences.init(activity);
        }
    }

    public static Function1<Object, Object> menuAction() {
        return MENU_ACTION;
    }

    public static String localizedRowLabel() {
        return LocketUnreadStrings.text("unread.row_title");
    }

    public static void openSettings(Activity activity) {
        if (!LocketUiKit.isActivityAlive(activity)) return;
        new LocketUnreadDialog(activity, UNREAD_COUNT_SPOOF, UNREAD_COUNT).show();
    }

    private static final class MenuAction implements Function1<Object, Object> {
        @Override
        public Object invoke(Object argument) {
            openSettings(currentActivity.get());
            return null; // Native click code ignores the result, as with the existing ExtraEntry action.
        }
    }
}
