/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.app.Activity;
import android.content.Context;

import androidx.annotation.Nullable;

import java.util.ArrayList;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.StringSetting;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.FilterPrompt;
import app.hushtelegram.extension.telegram.settings.Settings;
import app.hushtelegram.extension.telegram.settings.SettingsLock;

/**
 * Filter these words in a message's menu: the message's text opens in a small box, the person keeps
 * the part they don't want to see again, and it goes on the list {@link MessageFilters} reads for that
 * kind of chat. It's offered only where those filters work, on someone else's message in a group or
 * channel with Hide messages by keyword on.
 */
final class FilterFromMessage {
    private FilterFromMessage() {}

    /** Whether the menu offers it on the message. Without Hide messages by keyword's hooks the chat reads as 0, which never is. */
    static boolean offered(Object message) {
        if (message == null || !MessageMenu.on(Settings.MESSAGE_MENU_ADD_FILTER) || !MessageMenu.on(Settings.HIDE_BY_KEYWORD)) return false;
        try {
            return MessageMenu.id(message) > 0 && MessageFilters.chat(message) < 0 && !MessageFilters.out(message)
                    && !words(MessageFilters.text(message)).isEmpty();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "filter words", failure);
            return false;
        }
    }

    /**
     * What the box starts with: the first line of the text that says something, since a filter is one
     * line, and no more of it than a filter holds.
     */
    static String words(@Nullable String text) {
        if (text == null) return "";
        for (String line : text.split("\r\n|\r|\n", -1)) {
            String trimmed = line.trim();
            if (trimmed.isEmpty()) continue;
            if (trimmed.length() <= MessageFilters.MAX_FILTER_CHARS) return trimmed;
            int end = MessageFilters.MAX_FILTER_CHARS;
            // Never half of an emoji.
            if (Character.isHighSurrogate(trimmed.charAt(end - 1))) end--;
            return trimmed.substring(0, end).trim();
        }
        return "";
    }

    /** Opens the box over the chat. Once the words are saved, the message goes if they hide it. */
    static void choose(Context context, Object chat, Object message) {
        if (SettingsLock.refuses()) return;
        Activity activity = chat == null ? null : MessageMenu.activity(chat);
        if (activity == null || !offered(message)) {
            MessageMenu.feedback(context, L10n.t(context, "Couldn't complete that action. Try again."));
            return;
        }
        boolean channel = MessageFilters.post(message);
        StringSetting list = channel ? Settings.MESSAGE_FILTERS_CHANNELS : Settings.MESSAGE_FILTERS_GROUPS;
        ArrayList<Object> batch = MessageMenu.batch(chat, message);
        String words = words(MessageFilters.text(message));
        Utils.runOnMainThread(() -> {
            try {
                FilterPrompt.ask(activity, list, channel, words, () -> added(message, batch));
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "filter words", failure);
                MessageMenu.feedback(context, L10n.t(context, "Couldn't complete that action. Try again."));
            }
        });
    }

    /** Takes what the new list hides of the message and its album out of the open chat. The rest of the chat follows the next time it opens. */
    private static void added(Object message, ArrayList<Object> batch) {
        HookStatus.counted(FamilyNames.MESSAGE_MENU_REPEAT, "filter added");
        if (!MessageFilters.on()) return;
        try {
            ArrayList<Integer> ids = new ArrayList<>();
            for (Object each : batch) {
                // A live location stays: the deleted notice would end its sharing on this screen.
                if (HiddenMessages.hideable(each) && MessageFilters.hidesMessage(each)) ids.add(MessageMenu.id(each));
            }
            if (!ids.isEmpty()) HiddenMessages.vanish(message, ids);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "filtered message removal", failure);
        }
    }
}
