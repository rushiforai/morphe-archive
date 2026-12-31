package app.template.extension.zalo.chat;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.shared.ZaloEnv;

/** "Hide chat tips": promotional chat tooltips, the HD photo suggestion and unfriend suggestions. */
@SuppressWarnings("unused")
public final class ChatTips {
    private ChatTips() { }

    /** Zalo's ids of the tooltips that promote something; the ones that explain a feature in use are left out. */
    private static final Set<String> PROMOTIONS = new HashSet<>(Arrays.asList(
        "tip.csc.sticker.trending",
        "tip.csc.sticker.promotion",
        "tip.csc.sticker.ai",
        "tip.csc.attachment.promotion",
        "tip.attachment.promotetool",
        "tip.csc.plus.hd"
    ));

    public static boolean isHidden() {
        return NezumiPrefs.bool(ZaloEnv.appContext(Patch.HIDE_CHAT_TIPS), NezumiPrefs.HIDE_CHAT_TIPS, false);
    }

    public static boolean isTipHidden(String id) {
        return isPromotion(id) && isHidden();
    }

    /** Whether Zalo may suggest removing friends; {@code enabled} is its own switch. */
    public static boolean suggestUnfriend(boolean enabled) {
        return enabled && !isHidden();
    }

    static boolean isPromotion(String id) {
        return PROMOTIONS.contains(id);
    }
}
