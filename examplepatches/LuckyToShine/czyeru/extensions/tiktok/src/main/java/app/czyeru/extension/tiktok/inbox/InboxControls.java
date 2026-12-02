/*
 * Adapted from Hushfeed (https://github.com/SysAdminDoc/hushfeed), GPL-3.0.
 * Built on icysymmetra/tiktok-patches-for-morphe (GPL-3.0).
 * Follows hxreborn/hxreborn-tiktok-patches (GPL-3.0).
 */
package app.czyeru.extension.tiktok.inbox;

import app.czyeru.extension.tiktok.settings.Settings;
import app.czyeru.extension.shared.diagnostics.HookStatus;

/** Answers TikTok's Inbox widget containers. */
public final class InboxControls {
    private InboxControls() {
    }

    /** Whether the Activity / New followers list stops at a few rows behind View all. */
    public static boolean shouldCollapseActivityList(boolean original) {
        return original && !Settings.EXPAND_ACTIVITY_LIST.get();
    }

    // Merged from Hushfeed at b05529fe9.
    /**
     * Whether the Inbox's invitation to start a group chat is withheld. Asked at the top of the
     * banner's update, whose early return is the state it starts in, with nothing to show.
     */
    public static boolean shouldHideGroupChatBanner() {
        boolean hide = Settings.HIDE_INBOX_GROUP_CHAT_BANNER.get();
        HookStatus.bound("group chat banner", hide ? "update skipped" : "update left");
        return hide;
    }

    // Merged from Hushfeed at b05529fe9.
    /** Answers the sticker suggestion banner's enable check in a chat. */
    public static boolean shouldShowChatStickerBanner() {
        return !Settings.HIDE_CHAT_STICKER_BANNER.get();
    }
}
