/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.content.Context;
import android.view.View;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * Telegram 13.4 replaces a channel's bottom Join / Mute bar with a News menu when the account has
 * the News feed enabled. With Classic channel bottom bar on, channels keep the plain Join and
 * Mute / Unmute buttons at the bottom while an Add to News / Remove from News item stays available
 * in the chat's three-dot menu. Off and Pause preserve stock 13.4 behavior.
 */
public final class ChannelNews {
    /**
     * Chat header menu item ID for Add to News / Remove from News. Fits in the signed byte
     * Telegram 13.4 uses for lazy header items and stays clear of Telegram's own and other Hush
     * header items (-73..-66).
     */
    static final int HEADER_ITEM = -74;

    /** Header items added per open ChatActivity, so text and visibility update without duplicates. */
    private static final Map<Object, WeakReference<Object>> HEADER_ITEMS = new WeakHashMap<>();

    /** Package-private seam so unit tests exercise every state transition without patched stubs. */
    interface Host {
        boolean stockIsNewsChannel(Object chatActivity);
        Object currentChat(Object chatActivity);
        boolean isInNews(Object chat);
        long chatId(Object chat);
        boolean isNotInChat(Object chat);
        boolean isMembershipRequesting(Object chatActivity);
        boolean isJoiningChannel(Object chatActivity, long id);
        void changeChannelNews(Object chatActivity, boolean news, boolean leave, boolean addedToNews);
        void joinIntoNews(Object chatActivity, Runnable onDone);
        Object reloadCurrentChat(Object chatActivity);
        void updateBottomOverlay(Object chatActivity);
        boolean hasHeader(Object chatActivity);
        Object addHeaderItem(Object chatActivity, int id, int icon, String text);
        void setHeaderText(Object item, String text);
        void setHeaderVisibility(Object item, int visibility);
        Object chatOf(Object delegate);
    }

    private static final Host STUB_HOST = new Host() {
        @Override public boolean stockIsNewsChannel(Object chatActivity) { return ChannelNews.stockIsNewsChannel(chatActivity); }
        @Override public Object currentChat(Object chatActivity) { return ChannelNews.currentChat(chatActivity); }
        @Override public boolean isInNews(Object chat) { return ChannelNews.isInNews(chat); }
        @Override public long chatId(Object chat) { return ChannelNews.chatId(chat); }
        @Override public boolean isNotInChat(Object chat) { return ChannelNews.isNotInChat(chat); }
        @Override public boolean isMembershipRequesting(Object chatActivity) { return ChannelNews.isMembershipRequesting(chatActivity); }
        @Override public boolean isJoiningChannel(Object chatActivity, long id) { return ChannelNews.isJoiningChannel(chatActivity, id); }
        @Override public void changeChannelNews(Object chatActivity, boolean news, boolean leave, boolean addedToNews) {
            ChannelNews.changeChannelNews(chatActivity, news, leave, addedToNews);
        }
        @Override public void joinIntoNews(Object chatActivity, Runnable onDone) { ChannelNews.joinIntoNews(chatActivity, onDone); }
        @Override public Object reloadCurrentChat(Object chatActivity) { return ChannelNews.reloadCurrentChat(chatActivity); }
        @Override public void updateBottomOverlay(Object chatActivity) { ChannelNews.updateBottomOverlay(chatActivity); }
        @Override public boolean hasHeader(Object chatActivity) { return ChannelNews.hasHeader(chatActivity); }
        @Override public Object addHeaderItem(Object chatActivity, int id, int icon, String text) {
            return ChannelNews.addHeaderItem(chatActivity, id, icon, text);
        }
        @Override public void setHeaderText(Object item, String text) { ChannelNews.setHeaderText(item, text); }
        @Override public void setHeaderVisibility(Object item, int visibility) { ChannelNews.setHeaderVisibility(item, visibility); }
        @Override public Object chatOf(Object delegate) { return ChannelNews.chatOf(delegate); }
    };

    static volatile Host host = STUB_HOST;

    private ChannelNews() {}

    /** Whether Classic channel bottom bar is enabled and HushTelegram isn't paused. */
    static boolean active() {
        HookStatus.invoked(FamilyNames.HIDE_CHANNEL_BUTTONS);
        try {
            return Utils.settingsReady() && Settings.CLASSIC_CHANNEL_BAR.get();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_CHANNEL_BUTTONS, "classic channel bar", failure);
            return false;
        }
    }

    /**
     * Wraps {@code ChatActivity.isNewsChannel()} for bottom-bar presentation and clicks.
     *
     * @param stock Telegram's own {@code isNewsChannel()} result
     * @return false when Classic channel bottom bar is on, otherwise {@code stock}
     */
    public static boolean useNewsBar(boolean stock) {
        if (!stock) return false;
        if (!active()) return true;
        HookStatus.counted(FamilyNames.HIDE_CHANNEL_BUTTONS, "classic channel bar shown");
        return false;
    }

    /**
     * Wraps {@code ChatObject.isNotInChat(currentChat)} inside {@code updateBottomOverlay} so a
     * channel that is currently in News only ({@code in_news == true}) shows the classic Join
     * button instead of Mute while Classic channel bottom bar is on. Also keeps an already-added
     * chat menu item in sync whenever the overlay updates.
     */
    public static boolean treatAsNotInChat(Object chatActivity, boolean stockNotInChat) {
        try {
            if (chatActivity != null) refreshExistingHeader(chatActivity);
            if (stockNotInChat || chatActivity == null) return stockNotInChat;
            if (!active() || !host.stockIsNewsChannel(chatActivity)) return false;
            Object chat = host.currentChat(chatActivity);
            if (chat != null && host.isInNews(chat)) {
                return true;
            }
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_CHANNEL_BUTTONS, "classic news overlay", failure);
        }
        return stockNotInChat;
    }

    /**
     * Keeps the Join progress spinner active during an in-flight {@code changeChannelNews} call
     * for an {@code in_news} channel if {@code updateBottomOverlay} runs mid-request.
     */
    public static boolean stillRequesting(Object chatActivity, boolean stockJoining) {
        if (stockJoining || chatActivity == null) return stockJoining;
        try {
            if (!active()) return false;
            Object chat = host.currentChat(chatActivity);
            return chat != null
                    && host.stockIsNewsChannel(chatActivity)
                    && host.isInNews(chat)
                    && host.isMembershipRequesting(chatActivity);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_CHANNEL_BUTTONS, "classic news progress", failure);
            return false;
        }
    }

    /**
     * Handles a tap on the classic Join button when the channel is currently in News only: moves
     * it from News into Chats via {@code changeChannelNews(false, false, false)}.
     *
     * @return true when handled so the stock click handler returns immediately
     */
    public static boolean onClassicNewsJoinClick(Object chatActivity) {
        if (chatActivity == null || !active()) return false;
        try {
            Object chat = host.currentChat(chatActivity);
            if (chat == null || !host.stockIsNewsChannel(chatActivity) || !host.isInNews(chat)) return false;
            if (!host.isMembershipRequesting(chatActivity)) {
                host.changeChannelNews(chatActivity, false, false, false);
                HookStatus.counted(FamilyNames.HIDE_CHANNEL_BUTTONS, "channel moved from News to Chats");
            }
            return true;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_CHANNEL_BUTTONS, "classic news join click", failure);
            return false;
        }
    }

    /**
     * Updates the chat's three-dot menu item: shows Add to News or Remove from News when Classic
     * channel bottom bar is on and the open chat is a News-eligible channel; hides it otherwise.
     */
    public static void headerMenu(Object chatActivity) {
        if (chatActivity == null) return;
        try {
            boolean show = active() && host.hasHeader(chatActivity) && host.stockIsNewsChannel(chatActivity);
            Object chat = show ? host.currentChat(chatActivity) : null;
            if (chat == null) {
                hideHeaderItem(chatActivity);
                return;
            }
            String label = host.isInNews(chat) ? L10n.t("Remove from News") : L10n.t("Add to News");
            Object existing = cachedHeaderItem(chatActivity);
            if (existing == null) {
                Object created = host.addHeaderItem(chatActivity, HEADER_ITEM, newsIcon(), label);
                if (created != null) {
                    synchronized (HEADER_ITEMS) {
                        HEADER_ITEMS.put(chatActivity, new WeakReference<>(created));
                    }
                    HookStatus.counted(FamilyNames.HIDE_CHANNEL_BUTTONS, "News chat menu item added");
                }
            } else {
                host.setHeaderText(existing, label);
                host.setHeaderVisibility(existing, View.VISIBLE);
            }
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_CHANNEL_BUTTONS, "News header menu", failure);
        }
    }

    /** Refreshes an already-created header item without creating a new one before the menu exists. */
    private static void refreshExistingHeader(Object chatActivity) {
        if (cachedHeaderItem(chatActivity) == null) return;
        headerMenu(chatActivity);
    }

    private static Object cachedHeaderItem(Object chatActivity) {
        synchronized (HEADER_ITEMS) {
            WeakReference<Object> ref = HEADER_ITEMS.get(chatActivity);
            return ref == null ? null : ref.get();
        }
    }

    private static void hideHeaderItem(Object chatActivity) {
        Object existing = cachedHeaderItem(chatActivity);
        if (existing != null) host.setHeaderVisibility(existing, View.GONE);
    }

    /**
     * Handles taps on the chat menu's Add to News / Remove from News item.
     *
     * @return true when {@code id} is ours so Telegram skips its own click handling
     */
    public static boolean headerClick(Object delegate, int id) {
        if (id != HEADER_ITEM) return false;
        try {
            if (!active()) return true;
            Object chatActivity = host.chatOf(delegate);
            if (chatActivity == null) return true;
            Object chat = host.currentChat(chatActivity);
            if (chat == null || !host.stockIsNewsChannel(chatActivity)) return true;
            if (host.isMembershipRequesting(chatActivity) || host.isJoiningChannel(chatActivity, host.chatId(chat))) {
                return true;
            }
            if (host.isInNews(chat)) {
                host.changeChannelNews(chatActivity, false, true, false);
                HookStatus.counted(FamilyNames.HIDE_CHANNEL_BUTTONS, "channel removed from News from chat menu");
            } else if (!host.isNotInChat(chat)) {
                host.changeChannelNews(chatActivity, true, false, true);
                HookStatus.counted(FamilyNames.HIDE_CHANNEL_BUTTONS, "channel moved to News from chat menu");
            } else {
                host.joinIntoNews(chatActivity, () -> afterJoinIntoNews(chatActivity));
                HookStatus.counted(FamilyNames.HIDE_CHANNEL_BUTTONS, "channel added to News from chat menu");
            }
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_CHANNEL_BUTTONS, "News header menu click", failure);
        }
        return true;
    }

    /** Runs after {@link #joinIntoNews} completes to finish moving the channel into News and refresh UI. */
    static void afterJoinIntoNews(Object chatActivity) {
        if (chatActivity == null) return;
        try {
            Object refreshed = host.reloadCurrentChat(chatActivity);
            if (refreshed != null && !host.isInNews(refreshed) && !host.isNotInChat(refreshed)) {
                host.changeChannelNews(chatActivity, true, false, true);
            } else {
                host.updateBottomOverlay(chatActivity);
            }
            headerMenu(chatActivity);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_CHANNEL_BUTTONS, "News join callback", failure);
        }
    }

    private static int newsIcon() {
        Context context = Utils.getContext();
        return context == null ? 0 : context.getResources().getIdentifier("msg_channel", "drawable", context.getPackageName());
    }

    static void clearForTests() {
        host = STUB_HOST;
        synchronized (HEADER_ITEMS) {
            HEADER_ITEMS.clear();
        }
    }

    // Patched stubs: each one is replaced at patch time by ClassicChannelBarSupport.

    /** Telegram's unhooked {@code isNewsChannel()} check. */
    public static boolean stockIsNewsChannel(Object chatActivity) { return false; }

    /** The open chat's {@code TLRPC.Chat}. */
    public static Object currentChat(Object chatActivity) { return null; }

    /** Reads {@code TLRPC.Chat.in_news}. */
    public static boolean isInNews(Object chat) { return false; }

    /** Reads {@code TLRPC.Chat.id}. */
    public static long chatId(Object chat) { return 0L; }

    /** Calls {@code ChatObject.isNotInChat(TLRPC.Chat)}. */
    public static boolean isNotInChat(Object chat) { return true; }

    /** Reads {@code ChatActivity.channelMembershipRequest}. */
    public static boolean isMembershipRequesting(Object chatActivity) { return false; }

    /** Calls {@code MessagesController.isJoiningChannel(long)}. */
    public static boolean isJoiningChannel(Object chatActivity, long id) { return false; }

    /** Calls {@code ChatActivity.changeChannelNews(boolean, boolean, boolean)}. */
    public static void changeChannelNews(Object chatActivity, boolean news, boolean leave, boolean addedToNews) {}

    /** Shows progress and joins the unjoined channel with {@code addToNews = true}. */
    public static void joinIntoNews(Object chatActivity, Runnable onDone) {}

    /** Reloads {@code currentChat} from {@code MessagesController.getChat(long)} and returns it. */
    public static Object reloadCurrentChat(Object chatActivity) { return null; }

    /** Refreshes the channel bottom bar via {@code updateBottomOverlay(false)}. */
    public static void updateBottomOverlay(Object chatActivity) {}

    /** Whether the chat has built its header three-dot menu. */
    public static boolean hasHeader(Object chatActivity) { return false; }

    /** Lazily adds an item to the chat's header three-dot menu. */
    public static Object addHeaderItem(Object chatActivity, int id, int icon, String text) { return null; }

    /** Updates the text on a lazy header menu item. */
    public static void setHeaderText(Object item, String text) {}

    /** Updates the visibility on a lazy header menu item. */
    public static void setHeaderVisibility(Object item, int visibility) {}

    /** Returns the owning {@code ChatActivity} from a header click delegate. */
    public static Object chatOf(Object delegate) { return null; }
}
