/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * Hides the chat-list story bar, avatar story rings and Post Story button, and stops fetching the
 * story list. Profile stories and archives remain available.
 */
public final class Stories {
    private Stories() {}

    public static boolean skipStoryRequests() {
        return skip("story list load suppressed");
    }

    public static boolean hideStoryBar() {
        return skip("story bar hidden");
    }

    /** Receives Telegram's own visibility decision for the Post Story camera. */
    public static boolean showStoryCamera(boolean visible) {
        return visible && !skip("story camera hidden");
    }

    public static boolean hideAvatarStories(Object params) {
        return scopedSkip(params, "avatar story ring hidden");
    }

    public static boolean hideAvatarStoryTouches(Object params) {
        return scopedSkip(params, "avatar story touch skipped");
    }

    private static boolean scopedSkip(Object params, String what) {
        if (!enabled()) return false;
        try {
            if (!isDialogAvatar(params)) return false;
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.HIDE_STORIES, "avatar scope", t);
            return false;
        }
        HookStatus.counted(FamilyNames.HIDE_STORIES, what);
        return true;
    }

    private static boolean skip(String what) {
        if (!enabled()) return false;
        HookStatus.counted(FamilyNames.HIDE_STORIES, what);
        return true;
    }

    private static boolean enabled() {
        HookStatus.invoked(FamilyNames.HIDE_STORIES);
        try {
            return Utils.settingsReady() && Settings.HIDE_STORIES.get();
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.HIDE_STORIES, "switch read", t);
            return false;
        }
    }

    /**
     * A chat the story bar is about to take in, right after Telegram looked it up. Telegram adds a
     * channel or group whose stories it got, joined or not, so one you only opened or previewed
     * stays in the bar. Null is what Telegram gets for a chat it can't find, and it skips that one.
     */
    public static Object rowChat(Object chat) {
        if (chat == null) return null;
        HookStatus.invoked(FamilyNames.HIDE_STORIES);
        try {
            if (!Utils.settingsReady() || !Settings.STORIES_JOINED_ONLY.get()) return chat;
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.HIDE_STORIES, "joined only read", t);
            return chat;
        }
        try {
            if (memberOf(chat)) return chat;
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.HIDE_STORIES, "chat membership", t);
            return chat;
        }
        HookStatus.counted(FamilyNames.HIDE_STORIES, "story from a chat you aren't in left out of the bar");
        return null;
    }

    /** Rewritten to ChatObject.isInChat, Telegram's own test for a chat you're in. */
    static boolean memberOf(Object chat) {
        return true;
    }

    /** Rewritten to recognize the discovered DialogCell params and exempt Share to Story cells. */
    static boolean isDialogAvatar(Object params) {
        return false;
    }
}
