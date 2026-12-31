package app.template.extension.zalo.messages;

import android.content.Context;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.shared.ZaloEnv;

/** Options that hide entries from the Messages tab list. */
public final class MessagesTab {
    private MessagesTab() { }

    public static boolean isMediaBoxHidden(Context context) {
        return NezumiPrefs.bool(context, NezumiPrefs.HIDE_MEDIA_BOX, false);
    }

    public static boolean isBusinessBoxHidden(Context context) {
        return NezumiPrefs.bool(context, NezumiPrefs.HIDE_BUSINESS_BOX, false);
    }

    public static boolean isMessageAdsHidden(Context context) {
        return NezumiPrefs.bool(context, NezumiPrefs.HIDE_MESSAGE_ADS, false);
    }

    /** Whether the Messages list gets its friend suggestions; {@code enabled} is Zalo's own switch. */
    public static boolean showFriendSuggestions(boolean enabled) {
        return enabled && !NezumiPrefs.bool(ZaloEnv.appContext(Patch.HIDE_FRIEND_SUGGESTIONS_IN_MESSAGES),
            NezumiPrefs.HIDE_FRIEND_SUGGESTIONS, false);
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
            NezumiLog.w(caller, "MessagesTab", "Messages refresh unavailable", failure);
        }
    }
}
