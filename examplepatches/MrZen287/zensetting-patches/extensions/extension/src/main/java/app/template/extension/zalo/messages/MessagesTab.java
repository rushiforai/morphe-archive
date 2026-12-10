package app.template.extension.zalo.messages;

import android.content.Context;

import app.template.extension.zalo.buglog.ZenLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.settings.ZenPrefs;

/** Options that hide entries from the Messages tab list. */
public final class MessagesTab {
    private MessagesTab() { }

    public static boolean isMediaBoxHidden(Context context) {
        return ZenPrefs.bool(context, ZenPrefs.HIDE_MEDIA_BOX, false);
    }

    public static boolean isBusinessBoxHidden(Context context) {
        return ZenPrefs.bool(context, ZenPrefs.HIDE_BUSINESS_BOX, true);
    }

    public static boolean isMessageAdsHidden(Context context) {
        return ZenPrefs.bool(context, ZenPrefs.HIDE_MESSAGE_ADS, false);
    }

    public static boolean isFriendSuggestionsHidden(Context context) {
        return app.template.extension.zalo.extras.ZenExtras.isClutterCleaned();
    }

    /**
     * Asks Zalo to rebuild the Messages list so a changed option shows at once.
     * {@code caller} is the patch a failure is logged under.
     */
    public static void refreshList(Patch caller) {
        try {
            // MessageManager singleton gng.s(); M() reschedules the tab message list rebuild.
            Object repository = Class.forName("gng").getMethod("s").invoke(null);
            repository.getClass().getMethod("M").invoke(repository);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            ZenLog.w(caller, "MessagesTab", "Messages refresh unavailable", failure);
        }
    }
}
