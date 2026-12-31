/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Keep self-destructing secret chat messages, a switch under Keep deleted messages (#82).
 *
 * <p>A secret chat's self-destruct timer runs on each phone. Once a message's timer is due,
 * MessagesController's deleting task runs on this phone: it deletes the due messages chat by chat,
 * then empties the media of due secret photos and videos, then clears the task from storage. Nothing
 * of it goes to the other person, whose copy goes on their own timer. With the switch on, the patch
 * hands each chat's due messages over first, and a secret chat's come back as an empty list, which
 * Telegram's deleting and emptying both skip. The task's own list is left whole, so storage still
 * clears it and it doesn't run again. With Keep deleted messages on too, the kept messages go on its
 * kept list and show its deleted label. Ordinary chats stay stock; their timed media has Keep
 * view-once and timed media.
 *
 * <p>The other person deleting messages in a secret chat comes in as their random IDs, which
 * SecretChatHelper collects and processPendingEncMessages carries out: it looks them up and deletes
 * them on the storage queue. With Keep deleted messages on too, the patch hands that list over
 * first, and {@link #deletes} takes the IDs off it, so Telegram's own run finds nothing to do. Each
 * chat's messages then go through Keep deleted messages' own decision, so what it keeps stays,
 * marked deleted, and the rest goes through Telegram's deletion of a pushed delete (#120).
 *
 * <p>The other person deleting the whole secret chat for both of you ends it with its history marked
 * deleted, and Telegram deletes the chat from this phone. With Keep deleted messages on too,
 * {@link #historyDeleted} says it wasn't, so the ended chat stays (#82).
 *
 * <p>The other person clearing a secret chat's history for both of you comes in as one service
 * message, and Telegram empties the whole chat on this phone, open or not. With Keep deleted messages
 * on too, {@link #historyCleared} skips that and hands each message the chat holds to Keep deleted
 * messages' own decision, so theirs stay, marked deleted (#82).
 */
public final class KeepSecretTimed {
    private KeepSecretTimed() {}

    /** Telegram's side, swapped out by tests. The real one calls the stub the patch writes. */
    interface Telegram {
        /** Whether the chat is a secret chat. */
        boolean secretDialog(long dialogId);
    }

    static Telegram telegram = KeepSecretTimed::secretDialog;

    /** One account's side of a secret chat deletion. */
    interface Deletes {
        /** Runs [work] on the storage queue, or throws when the queue won't take it. */
        void post(Runnable work) throws Exception;

        /** The message IDs Telegram has for [randoms], by chat, read on the storage queue. */
        Map<Long, ArrayList<Integer>> byRandom(List<Long> randoms) throws Exception;

        /** Every message ID Telegram has stored in [dialogId], read on the storage queue. */
        ArrayList<Integer> inDialog(long dialogId) throws Exception;

        /** Keep deleted messages' side of the same account. */
        KeepDeleted.Source source();
    }

    /** Finds the account behind a SecretChatHelper. */
    interface Helpers {
        Deletes of(Object helper) throws Exception;
    }

    /** Swapped out by tests. */
    static Helpers helpers = KeepDeletedBridge::forHelper;

    /**
     * Called with each chat's due messages before the deleting task deletes them or empties their
     * media. What comes back is what the task goes on with: the same list, or an empty one.
     */
    @SuppressWarnings("rawtypes")
    public static ArrayList task(ArrayList messages, long dialogId) {
        HookStatus.invoked(FamilyNames.KEEP_DELETED_MESSAGES);
        try {
            if (messages == null || messages.isEmpty() || !on() || !telegram.secretDialog(dialogId)) return messages;
            HookStatus.counted(FamilyNames.KEEP_DELETED_MESSAGES, "self-destructing secret chat messages kept");
            if (KeepDeleted.on()) label(messages, dialogId);
            return new ArrayList();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.KEEP_DELETED_MESSAGES, "secret chat timer", failure);
            return messages;
        }
    }

    /**
     * With Keep deleted messages on too, messages whose timer ran out get its deleted label (#82).
     * The task names no account, so each signed-in one looks for them on its own storage queue, and
     * only the one that has them puts them on its kept list. A label that fails leaves the messages
     * kept without it.
     */
    @SuppressWarnings("rawtypes")
    private static void label(ArrayList messages, long dialogId) {
        List<KeepDeleted.Source> accounts;
        ArrayList<Integer> ids = new ArrayList<>(messages.size());
        try {
            for (Object id : messages) ids.add(((Number) id).intValue());
            accounts = KeepDeleted.accounts.signedIn();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.KEEP_DELETED_MESSAGES, "secret chat timer label", failure);
            return;
        }
        for (KeepDeleted.Source source : accounts) {
            try {
                source.post(() -> KeepDeleted.markTimedOut(source, dialogId, ids));
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.KEEP_DELETED_MESSAGES, "secret chat timer label", failure);
            }
        }
    }

    /**
     * Called with SecretChatHelper's list of random IDs the other person deleted in a secret chat,
     * right after processPendingEncMessages reads it and before it deletes anything. With this
     * switch and Keep deleted messages both on, the IDs move to the storage queue and the list is
     * emptied, so Telegram's run stops there. Otherwise, or when the queue won't take them, the list
     * stays as it was and Telegram deletes as usual.
     */
    @SuppressWarnings("rawtypes")
    public static void deletes(ArrayList pending, Object helper) {
        HookStatus.invoked(FamilyNames.KEEP_DELETED_MESSAGES);
        try {
            if (pending == null || pending.isEmpty() || !on() || !KeepDeleted.on()) return;
            ArrayList<Long> randoms = new ArrayList<>(pending.size());
            for (Object random : pending) randoms.add(((Number) random).longValue());
            Deletes account = helpers.of(helper);
            account.post(() -> settle(account, randoms));
            pending.clear();
            HookStatus.counted(FamilyNames.KEEP_DELETED_MESSAGES, "secret chat deletions taken");
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.KEEP_DELETED_MESSAGES, "secret chat deletion", failure);
        }
    }

    /**
     * Called with the flag a secret chat the other person ended carries when they deleted it for you
     * too, right after processUpdateEncryption reads it; Telegram deletes the whole chat from this
     * phone when it's set (#82). With this switch and Keep deleted messages both on the answer is
     * no, so the ended chat stays with its messages, and a new secret chat they start comes in as a
     * chat of its own. Anything else, or a failure, answers what Telegram read.
     */
    public static boolean historyDeleted(int deleted) {
        HookStatus.invoked(FamilyNames.KEEP_DELETED_MESSAGES);
        if (deleted == 0) return false;
        try {
            if (!on() || !KeepDeleted.on()) return true;
            HookStatus.counted(FamilyNames.KEEP_DELETED_MESSAGES, "secret chats the other person deleted kept");
            return false;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.KEEP_DELETED_MESSAGES, "deleted secret chat", failure);
            return true;
        }
    }

    /**
     * Called with the secret chat whose history the other person cleared for both of you, right where
     * processDecryptedObject is about to post Telegram's emptying of it to the main thread (#82). With
     * this switch and Keep deleted messages both on, the chat's messages go through Keep deleted
     * messages' decision on the storage queue instead, and the answer yes skips Telegram's emptying.
     * Otherwise, or when the queue won't take it, the answer is no and Telegram empties the chat.
     */
    public static boolean historyCleared(Object helper, long dialogId) {
        HookStatus.invoked(FamilyNames.KEEP_DELETED_MESSAGES);
        try {
            if (!on() || !KeepDeleted.on()) return false;
            Deletes account = helpers.of(helper);
            account.post(() -> clear(account, dialogId));
            HookStatus.counted(FamilyNames.KEEP_DELETED_MESSAGES, "secret chat histories the other person cleared kept");
            return true;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.KEEP_DELETED_MESSAGES, "cleared secret chat", failure);
            return false;
        }
    }

    /** On the storage queue: every message the cleared chat holds goes through Keep deleted messages' decision. */
    static void clear(Deletes account, long dialogId) {
        ArrayList<Integer> ids;
        try {
            ids = account.inDialog(dialogId);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.KEEP_DELETED_MESSAGES, "cleared secret chat lookup", failure);
            return;
        }
        if (!ids.isEmpty()) KeepDeleted.decide(account.source(), dialogId, ids, 0, true);
    }

    /** On the storage queue: each chat's messages go through Keep deleted messages' decision. */
    static void settle(Deletes account, List<Long> randoms) {
        Map<Long, ArrayList<Integer>> chats;
        try {
            chats = account.byRandom(randoms);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.KEEP_DELETED_MESSAGES, "secret chat lookup", failure);
            return;
        }
        for (Map.Entry<Long, ArrayList<Integer>> chat : chats.entrySet()) {
            KeepDeleted.decide(account.source(), chat.getKey(), chat.getValue(), 0, true);
        }
    }

    /**
     * Whether a self-destructing message in [dialogId] counts as plain for Keep deleted messages: the
     * chat is a secret chat and this switch keeps its timed messages anyway.
     */
    static boolean timerHeld(long dialogId) {
        try {
            return on() && telegram.secretDialog(dialogId);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.KEEP_DELETED_MESSAGES, "secret chat kind", failure);
            return false;
        }
    }

    /** Whether the switch is on and HushTelegram isn't paused. */
    static boolean on() {
        return Utils.settingsReady() && Settings.KEEP_SECRET_TIMED.get();
    }

    // Stub. The patch gives it Telegram's code; until then it says no chat is a secret chat.

    /** {@code DialogObject.isEncryptedDialog(dialogId)}. */
    public static boolean secretDialog(long dialogId) { return false; }
}
