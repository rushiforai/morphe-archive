/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;

import java.util.EnumSet;
import java.util.Set;

/**
 * The kinds of chats Hide reactions under messages and Hide the reaction picker work in, by the
 * message each of them is asked about. Every kind starts ticked, and a message whose chat can't be
 * told counts as ticked, so the two switches hide what they hid before there was a choice.
 */
public final class ReactionChats {
    private ReactionChats() {}

    /** The order the list shows them in. */
    public enum Kind { PRIVATE, GROUPS, CHANNELS }

    /** Whether a chat, by its positive ID, is a broadcast channel, or null when the phone can't place it. */
    interface Channels {
        Boolean broadcast(long chatId) throws ReflectiveOperationException;
    }

    /** Telegram's own loaded chats. */
    static final Channels TELEGRAM = chatId -> Accounts.broadcast(ReactionChats.class.getClassLoader(), chatId);

    /** Replaced in tests. */
    static Channels channels = TELEGRAM;

    /**
     * The message the next question is about, where Telegram's code asks it with a value that
     * doesn't name one. The question comes right after, on the same UI thread, and takes it.
     */
    private static Object asked;

    /** Called right before such a question, with the message it's about. */
    public static void about(Object message) {
        asked = message;
    }

    /** The message handed to {@link #about}, once. */
    static Object take() {
        Object message = asked;
        asked = null;
        return message;
    }

    /** Whether the switches work in the chat of a message object, Telegram's wrapper around a stored message. */
    static boolean hides(Object message) {
        Set<Kind> out = leftOut(Settings.REACTION_CHATS_LEFT_OUT.get());
        if (out.isEmpty() || message == null) return true;
        try {
            return !out.contains(kindOf(HostNames.field(message.getClass(), "messageOwner").get(message)));
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.DISABLE_DOUBLE_TAP_REACTIONS, "a message's kind of chat", failure);
            return true;
        }
    }

    /** {@link #hides} for the stored message itself. */
    static boolean hidesStored(Object stored) {
        Set<Kind> out = leftOut(Settings.REACTION_CHATS_LEFT_OUT.get());
        if (out.isEmpty() || stored == null) return true;
        try {
            return !out.contains(kindOf(stored));
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.DISABLE_DOUBLE_TAP_REACTIONS, "a message's kind of chat", failure);
            return true;
        }
    }

    /** The kind of chat a stored message is in, or null when it can't be told. A supergroup is a group. */
    private static Kind kindOf(Object stored) throws ReflectiveOperationException {
        Object peer = stored == null ? null : HostNames.field(stored.getClass(), "peer_id").get(stored);
        if (peer == null) return null;
        if (HostNames.field(peer.getClass(), "user_id").getLong(peer) != 0) return Kind.PRIVATE;
        if (HostNames.field(peer.getClass(), "chat_id").getLong(peer) != 0) return Kind.GROUPS;
        long channel = HostNames.field(peer.getClass(), "channel_id").getLong(peer);
        Boolean broadcast = channel == 0 ? null : channels.broadcast(channel);
        return broadcast == null ? null : broadcast ? Kind.CHANNELS : Kind.GROUPS;
    }

    /** The kinds a saved choice leaves alone. A name this build doesn't know is skipped. */
    public static EnumSet<Kind> leftOut(String value) {
        EnumSet<Kind> kinds = EnumSet.noneOf(Kind.class);
        if (value.isEmpty()) return kinds;
        for (String name : value.split(",")) {
            for (Kind kind : Kind.values()) if (kind.name().equals(name.trim())) kinds.add(kind);
        }
        return kinds;
    }

    /** The value saved for the kinds left alone, in the list's order. */
    public static String leftOutValue(Set<Kind> kinds) {
        StringBuilder value = new StringBuilder();
        for (Kind kind : Kind.values()) {
            if (!kinds.contains(kind)) continue;
            if (value.length() > 0) value.append(',');
            value.append(kind.name());
        }
        return value.toString();
    }

    /** Whether a value is one the list would save: known kinds in order, with at least one still ticked. */
    public static boolean allowedLeftOut(String value) {
        EnumSet<Kind> kinds = leftOut(value);
        return kinds.size() < Kind.values().length && leftOutValue(kinds).equals(value);
    }
}
