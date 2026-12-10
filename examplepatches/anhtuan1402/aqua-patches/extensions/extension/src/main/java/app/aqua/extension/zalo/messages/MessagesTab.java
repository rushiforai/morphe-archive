package app.aqua.extension.zalo.messages;

import android.content.Context;
import android.util.Log;

import app.aqua.extension.zalo.settings.AquaPrefs;

/** Options that hide ad entries from the Messages tab list. */
@SuppressWarnings("unused")
public final class MessagesTab {
    private static final String TAG = "AquaMessagesTab";

    private MessagesTab() { }

    public static boolean isMessageAdsHidden(Context context) {
        return AquaPrefs.bool(context, AquaPrefs.HIDE_MESSAGE_ADS, AquaPrefs.DEFAULT_HIDE_MESSAGE_ADS);
    }

    private static String repositoryClass() {
        return "p8g";
    }

    private static String singletonMethod() {
        return "w";
    }

    private static String refreshMethod() {
        return "M";
    }

    /** Asks Zalo to rebuild the Messages list so a changed option shows at once. */
    public static void refreshList() {
        try {
            Object repository = Class.forName(repositoryClass()).getMethod(singletonMethod()).invoke(null);
            repository.getClass().getMethod(refreshMethod()).invoke(repository);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            Log.w(TAG, "Messages refresh unavailable", failure);
        }
    }
}
