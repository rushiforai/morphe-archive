/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.text.SpannableStringBuilder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * Combine into my message box: a button in the selection bar that puts the text of the messages
 * picked in the chat's own message box, oldest first and each on a line of its own, after anything
 * typed there. It waits there as a draft. Nothing is sent, and the messages stay as they are.
 *
 * <p>Formatting comes along the way it does when Telegram opens a message for editing. In a chat
 * that doesn't allow saving it follows Copy text's switch for those chats, and secret chats never
 * have it. Messages without text are left out.
 */
public final class MessageCombine {
    private MessageCombine() {}

    /** The selection bar's item, after Ask assistant's. */
    static final int ITEM = 0x48544d27;
    /** As many characters as Telegram sends in one message without Premium. */
    static final int MAX_TEXT = 4_096;

    /** The chat and its messages, as Telegram has them. A test stands in for it. */
    interface Chats {
        default List<Object> picked(Object chat) {
            return SelectBetween.selectedMessages(chat);
        }

        default boolean secret(Object message) {
            return MessageMenu.secret(MessageMenu.dialog(message));
        }

        default boolean restricted(Object message) {
            return MessageMenu.restricted(message);
        }

        default boolean canSend(Object message) {
            return MessageMenu.canSend(message);
        }

        default int date(Object message) {
            return MessageMenu.date(message);
        }

        default int id(Object message) {
            return MessageMenu.id(message);
        }

        default String text(Object message) {
            return MessageMenu.text(message);
        }

        default List<?> entities(Object message) {
            return MessageCombine.entities(message);
        }

        /** [text] with [entities] as formatting the message box can hold, or null without a box. */
        default CharSequence styled(Object chat, CharSequence text, ArrayList<Object> entities) {
            return MessageCombine.styled(chat, text, entities);
        }

        default CharSequence typed(Object chat) {
            return Assistant.boxText(chat);
        }

        default boolean fill(Object chat, CharSequence text) {
            return Assistant.fillBox(chat, text);
        }
    }

    static Chats chats = new Chats() {};
    static TranslateMarkup.Entities formatting = OutsideTranslate.ENTITIES;

    /** Whether the switch is on, HushTelegram isn't paused and the patch wrote the stubs. */
    static boolean on() {
        return MessageMenu.on(Settings.MESSAGE_COMBINE) && PatchFamily.Capability.MESSAGE_COMBINE.installed();
    }

    /** Asked by the selection bar's click hook. Returns what Telegram's own handler should see. */
    static int clicked(Object chat) {
        try {
            if (!on()) return SelectBetween.TAKEN;
            List<Object> picked = new ArrayList<>(chats.picked(chat));
            if (picked.isEmpty()) return SelectBetween.TAKEN;
            for (Object message : picked) {
                if (chats.secret(message)) return refuse(L10n.t("Not in secret chats"));
                if (chats.restricted(message) && !MessageMenu.on(Settings.MESSAGE_MENU_COPY_PROTECTED)) {
                    return refuse(L10n.t("This chat doesn't allow saving"));
                }
            }
            if (!chats.canSend(picked.get(0))) return refuse(L10n.t("You can't write in this chat"));

            StringBuilder words = new StringBuilder();
            ArrayList<Object> entities = new ArrayList<>();
            Collections.sort(picked, Comparator.<Object>comparingInt(chats::date).thenComparingInt(chats::id));
            for (Object message : picked) add(message, words, entities);
            if (words.length() == 0) return refuse(L10n.t("There's no text in that"));

            CharSequence combined = entities.isEmpty() ? words.toString() : chats.styled(chat, words.toString(), entities);
            if (combined == null) throw new IllegalStateException("no message box");
            CharSequence typed = chats.typed(chat);
            if (typed != null && typed.toString().trim().length() > 0) {
                SpannableStringBuilder both = new SpannableStringBuilder(typed);
                if (typed.charAt(typed.length() - 1) != '\n') both.append('\n');
                combined = both.append(combined);
            }
            if (Character.codePointCount(combined, 0, combined.length()) > MAX_TEXT) {
                return refuse(L10n.t("That's too much text. Select fewer messages."));
            }
            if (!chats.fill(chat, combined)) throw new IllegalStateException("no message box");
            HookStatus.counted(FamilyNames.MESSAGE_MENU_REPEAT, "messages combined in the box");
            // The bar leaves selection the way its back arrow does, and the box is there again.
            return SelectionScreenshot.BACK;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "message combine", failure);
            return refuse(L10n.t("Couldn't complete that action. Try again."));
        }
    }

    /** Adds [message]'s text on a line of its own, and its formatting where that text now is. */
    private static void add(Object message, StringBuilder words, List<Object> entities) throws ReflectiveOperationException {
        String text = chats.text(message);
        if (text == null || text.trim().isEmpty()) return;
        if (words.length() > 0) words.append('\n');
        int start = words.length();
        words.append(text);
        List<?> own = chats.entities(message);
        if (own == null) return;
        for (Object entity : own) {
            if (entity == null) continue;
            int from = formatting.offset(entity);
            int length = formatting.length(entity);
            if (from < 0 || length <= 0 || from + length > text.length()) continue;
            // Copies, since Telegram lengthens a mention as it makes the box's text, and these are the chat's.
            entities.add(formatting.copy(entity, start + from, length));
        }
    }

    private static int refuse(String why) {
        MessageMenu.feedback(Utils.getContext(), why);
        return SelectBetween.TAKEN;
    }

    // Filled in by the patch with this build's own.
    /** The message's formatting, Telegram's entities, or null. */
    public static ArrayList<Object> entities(Object message) { return null; }
    /** [text] with [entities] the way the chat's message box shows them. Null when the chat has no box. */
    public static CharSequence styled(Object chat, CharSequence text, ArrayList<Object> entities) { return null; }
    /** The button's icon. */
    public static int icon() { return 0; }
}
