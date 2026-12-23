/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.app.Activity;
import android.content.Context;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * Delete my messages here in a group's menu at the top. It finds the messages this account sent in
 * that group with Telegram's own search by sender, a page at a time, and deletes them for everyone
 * with Telegram's own request, up to a hundred at once. It names the group and the number of
 * messages first and does nothing until that's agreed to.
 *
 * <p>The search already asks for this account's messages in this group only, and every message it
 * brings is held to that again before its number goes into a deletion: a basic group's request names
 * no chat at all, so a number from elsewhere would delete there. Messages sent in the group's or a
 * channel's name stay, and so do lines about the group itself.
 *
 * <p>It rides on My messages' hooks, which ask this first, and has its own switch. Off by default.
 */
public final class DeleteMine {
    private DeleteMine() {
    }

    /** The item's number, which Telegram's own menu may never use, after the other menu items'. It fits the byte Telegram 13.4 keeps it in. */
    static final int ITEM = -98;

    /** The most messages Telegram's search hands out at once, and the most its deletion takes. */
    static final int PAGE = 100;

    /** A message the search brought, down to what decides whether it's deleted. */
    static final class Message {
        /** Its number, who sent it and where, the last two the way Telegram counts chats: a person above zero, a group below. */
        final int id;
        final long from;
        final long dialog;
        final int date;
        /** A line about the group itself, such as a new picture. */
        final boolean notice;

        Message(int id, long from, long dialog, int date, boolean notice) {
            this.id = id;
            this.from = from;
            this.dialog = dialog;
            this.date = date;
            this.notice = notice;
        }
    }

    /** One page of a search: its messages, newest first, and how many there are in all. */
    static final class Page {
        final List<Message> messages = new ArrayList<>();
        int count;
    }

    /** What this asks of Telegram, so the tests can stand in for it. */
    interface Telegram {
        /** The user signed in as [account], or 0. */
        long self(int account) throws Exception;

        /** {@link DeleteForThem#GROUP}, {@link DeleteForThem#SUPERGROUP}, or anything else for a chat this has no place in. */
        int kind(int account, long dialog) throws Exception;

        /** How many seconds after sending a message in a chat of [kind] Telegram lets it be deleted for everyone. */
        int limit(int account, int kind) throws Exception;

        /** The server's time now, in seconds. */
        int now(int account) throws Exception;

        String title(int account, long dialog) throws Exception;

        /** Asks for [account]'s own messages in [dialog] numbered below [before], or from the newest for 0. */
        Page find(int account, long dialog, int before, int limit) throws Exception;

        /** Has the server delete [ids] in [dialog] for everyone, then takes them off the phone. */
        void delete(int account, long dialog, int kind, ArrayList<Integer> ids) throws Exception;
    }

    static volatile Telegram telegram = new Bridge();

    /** The chats that already have the item, so a later update doesn't add a second one. */
    private static final Set<Object> ADDED = Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));

    /** A count is out, so another tap waits for its answer. */
    private static final AtomicBoolean COUNTING = new AtomicBoolean();

    static boolean active() {
        HookStatus.invoked(FamilyNames.MY_MESSAGES);
        try {
            return Utils.settingsReady() && Settings.DELETE_MY_MESSAGES.get() && PatchFamily.Capability.DELETE_MINE.installed();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MY_MESSAGES, "delete my messages switch", failure);
            return false;
        }
    }

    /** Asked from My messages' hook whenever the chat updates its own Translate item. */
    static void headerMenu(Object chat) {
        try {
            if (chat == null || ADDED.contains(chat) || !active() || !MyMessages.hasHeader(chat) || !MyMessages.group(chat)) return;
            if (!deletes(telegram.kind(account(chat), MyMessages.dialog(chat)))) return;
            MyMessages.addHeaderItem(chat, ITEM, icon(), L10n.t("Delete my messages here"));
            ADDED.add(chat);
            HookStatus.counted(FamilyNames.MY_MESSAGES, "delete my messages item added");
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MY_MESSAGES, "delete my messages item", failure);
        }
    }

    /**
     * Asked from My messages' hook when an item of the chat's menu at the top is chosen.
     *
     * @return true when the choice was ours, so Telegram's own handling is skipped
     */
    static boolean headerClick(Object delegate, int id) {
        if (id != ITEM) return false;
        try {
            // An item left in an open menu after the switch went off is still ours, and does nothing.
            if (active()) chosen(MyMessages.chatOf(delegate));
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MY_MESSAGES, "delete my messages choice", failure);
            Utils.showToastShort(L10n.t("Couldn't count your messages. Try again."));
        }
        return true;
    }

    private static boolean deletes(int kind) {
        return kind == DeleteForThem.GROUP || kind == DeleteForThem.SUPERGROUP;
    }

    private static void chosen(Object chat) throws Exception {
        Activity activity = activity(chat);
        BulkJob going = BulkJob.current();
        if (going != null) {
            BulkJob.start(going, activity);
            return;
        }
        int account = account(chat);
        long dialog = MyMessages.dialog(chat);
        long self = telegram.self(account);
        int kind = telegram.kind(account, dialog);
        if (activity == null || self <= 0 || dialog >= 0 || !deletes(kind)) throw new IllegalStateException("not a group to delete in");
        String title = telegram.title(account, dialog);
        if (!COUNTING.compareAndSet(false, true)) return;
        Thread count = new Thread(() -> {
            int found = -1;
            String said = null;
            try {
                found = telegram.find(account, dialog, 0, 1).count;
            } catch (ServerCall.Refused refused) {
                if (refused.asksToWait()) said = L10n.t("Telegram asked to wait. Try again later.");
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.MY_MESSAGES, "delete my messages count", failure);
            } finally {
                COUNTING.set(false);
            }
            if (said == null && found < 0) said = L10n.t("Couldn't count your messages. Try again.");
            if (found == 0) said = L10n.t("You have no messages here.");
            int total = found;
            String answer = said;
            Utils.runOnMainThread(() -> {
                if (answer != null) Utils.showToastShort(answer);
                else ask(activity, title, total, new Job(account, self, dialog, kind));
            });
        }, "HushTelegram count");
        count.start();
    }

    private static void ask(Activity activity, String title, int total, Job job) {
        if (activity.isFinishing() || activity.isDestroyed()) return;
        Utils.dialogBuilder(activity)
                .setTitle(L10n.t("Delete my messages here"))
                .setMessage(L10n.f("Your messages in %1$s: %2$d. They're deleted for everyone, in all of its topics, and nobody can bring them back.",
                        L10n.isolate(title), total))
                .setPositiveButton(L10n.t("Delete"), (shown, which) -> {
                    if (active()) BulkJob.start(new BulkJob(FamilyNames.MY_MESSAGES, title, total, job), activity);
                })
                .setNegativeButton(L10n.t("Cancel"), null)
                .show();
    }

    /** The search and the deletions of one group, for the account that was asked. */
    static final class Job implements BulkJob.Work {
        private final int account;
        private final long self;
        private final long dialog;
        private final int kind;
        private final ArrayList<Integer> found = new ArrayList<>();
        /** The lowest number seen so far. The next page starts below it. */
        private int before;

        Job(int account, long self, long dialog, int kind) {
            this.account = account;
            this.self = self;
            this.dialog = dialog;
            this.kind = kind;
        }

        @Override public boolean sameAccount() throws Exception {
            return telegram.self(account) == self;
        }

        /** One page of the search, or one deletion of what the last page brought. */
        @Override public int step() throws Exception {
            if (!found.isEmpty()) {
                List<Integer> next = found.subList(0, Math.min(PAGE, found.size()));
                ArrayList<Integer> ids = new ArrayList<>(next);
                telegram.delete(account, dialog, kind, ids);
                next.clear();
                return ids.size();
            }
            Page page = telegram.find(account, dialog, before, PAGE);
            int limit = telegram.limit(account, kind);
            int now = telegram.now(account);
            int lowest = before;
            for (Message each : page.messages) {
                if (each.id > 0 && (lowest == 0 || each.id < lowest)) lowest = each.id;
                if (mine(each, self, dialog) && young(each, limit, now) && !found.contains(each.id)) found.add(each.id);
            }
            // An empty page, or one that goes no further back, is the end.
            if (lowest == before && found.isEmpty()) return -1;
            before = lowest;
            return 0;
        }

        @Override public String progress(int done, int total) {
            return L10n.f("Deleted %1$d of %2$d.", done, total);
        }

        @Override public String leftover() {
            return L10n.t("The rest can't be deleted for everyone.");
        }

        @Override public void over(int done) {
            HookStatus.counted(FamilyNames.MY_MESSAGES, "delete my messages ended");
        }
    }

    /** Sent by [self], in their own name, in [dialog] and nowhere else, and numbered by the chat. */
    static boolean mine(Message message, long self, long dialog) {
        return self > 0 && dialog < 0 && message.from == self && message.dialog == dialog && message.id > 0 && !message.notice;
    }

    /** Still young enough for Telegram's [limit] on deleting for everyone. */
    private static boolean young(Message message, int limit, int now) {
        return limit == Integer.MAX_VALUE || (long) message.date + limit > now;
    }

    static Object controllerOf(int account) throws Exception {
        Class<?> controllers = Class.forName("org.telegram.messenger.MessagesController", true, DeleteMine.class.getClassLoader());
        Object controller = HostNames.method(controllers, "getInstance", int.class).invoke(null, account);
        if (controller == null) throw new IllegalStateException("no message controller");
        return controller;
    }

    static Object connectionsOf(int account) {
        Object connections = Accounts.connections(account);
        if (connections == null) throw new IllegalStateException("no connection");
        return connections;
    }

    /** The user signed in as [account], or 0. */
    static long selfOf(int account) throws Exception {
        if (account < 0) return 0;
        Class<?> configs = Class.forName("org.telegram.messenger.UserConfig", true, DeleteMine.class.getClassLoader());
        Object config = HostNames.method(configs, "getInstance", int.class).invoke(null, account);
        return config == null ? 0 : ((Number) HostNames.method(configs, "getClientUserId").invoke(config)).longValue();
    }

    /** Telegram's delete icon, or none where it has none. */
    static int icon() {
        Context context = Utils.getContext();
        return context == null ? 0 : context.getResources().getIdentifier("msg_delete", "drawable", context.getPackageName());
    }

    static void resetForTests() {
        ADDED.clear();
        COUNTING.set(false);
        telegram = new Bridge();
    }

    // Stubs. The patch writes their bodies.

    /** The account the chat screen is in, or -1. */
    public static int account(Object chat) { return -1; }

    /** The activity the chat screen is in, or null once it has left. */
    public static Activity activity(Object chat) { return null; }

    /** Telegram by name. Everything here keeps its name or is in the build's table. */
    static class Bridge implements Telegram {
        Object controller(int account) throws Exception {
            return controllerOf(account);
        }

        Object connections(int account) throws Exception {
            return connectionsOf(account);
        }

        private ServerCall calls(int account) throws Exception {
            return new ServerCall(connections(account));
        }

        @Override public long self(int account) throws Exception {
            return selfOf(account);
        }

        @Override public int kind(int account, long dialog) throws Exception {
            return account < 0 || dialog >= 0 ? DeleteForThem.NONE : DeleteForThem.telegram.kind(account, dialog);
        }

        @Override public int limit(int account, int kind) throws Exception {
            return DeleteForThem.telegram.limit(account, kind);
        }

        @Override public int now(int account) throws Exception {
            return DeleteForThem.telegram.now(account);
        }

        @Override public String title(int account, long dialog) throws Exception {
            Object controller = controller(account);
            Object chat = HostNames.method(controller.getClass(), "getChat", Long.class).invoke(controller, Long.valueOf(-dialog));
            return String.valueOf(ServerCall.get(chat, "title"));
        }

        @Override public Page find(int account, long dialog, int before, int limit) throws Exception {
            ServerCall calls = calls(account);
            Object controller = controller(account);
            Object peer = HostNames.method(controller.getClass(), "getInputPeer", long.class).invoke(controller, dialog);
            if (peer == null || ServerCall.peer(peer) != dialog) throw new IllegalStateException("no such group");
            Object request = calls.make("TL_messages_search");
            ServerCall.set(request, "peer", peer);
            ServerCall.set(request, "q", "");
            // The account itself, which can't name anyone else. The first flag says the field is there.
            ServerCall.set(request, "from_id", calls.make("TL_inputPeerSelf"));
            ServerCall.set(request, "flags", ServerCall.number(request, "flags") | 1);
            ServerCall.set(request, "filter", calls.make("TL_inputMessagesFilterEmpty"));
            ServerCall.set(request, "offset_id", before);
            ServerCall.set(request, "limit", limit);
            Object answer = calls.send(request);
            Page page = new Page();
            List<?> messages = (List<?>) ServerCall.get(answer, "messages");
            for (Object each : messages) {
                if (each == null) continue;
                page.messages.add(new Message(ServerCall.number(each, "id"), ServerCall.peer(ServerCall.get(each, "from_id")),
                        ServerCall.peer(ServerCall.get(each, "peer_id")), ServerCall.number(each, "date"), ServerCall.get(each, "action") != null));
            }
            // An answer that holds every message leaves its count at 0.
            page.count = Math.max(ServerCall.number(answer, "count"), page.messages.size());
            return page;
        }

        /**
         * Telegram's own deletion for everyone, without its way of waiting out a flood wait by itself.
         * Once the server has answered, Telegram takes the messages off the phone the way it does for
         * a deletion it has already sent, and a supergroup's count of changes moves on with it. A
         * basic group's is the whole account's, and Telegram catches up on that by itself.
         */
        @Override public void delete(int account, long dialog, int kind, ArrayList<Integer> ids) throws Exception {
            ServerCall calls = calls(account);
            Object controller = controller(account);
            Object request;
            if (kind == DeleteForThem.SUPERGROUP) {
                Object channel = HostNames.method(controller.getClass(), "getInputChannel", long.class).invoke(controller, -dialog);
                if (channel == null || ServerCall.big(channel, "channel_id") != -dialog) {
                    throw new IllegalStateException("no such supergroup");
                }
                request = calls.make("TL_channels_deleteMessages");
                ServerCall.set(request, "channel", channel);
            } else {
                request = calls.make("TL_messages_deleteMessages");
                ServerCall.set(request, "revoke", true);
            }
            ServerCall.set(request, "id", new ArrayList<>(ids));
            Object answer = calls.send(request);
            int changes = ServerCall.number(answer, "pts");
            int changed = ServerCall.number(answer, "pts_count");
            Utils.runOnMainThread(() -> {
                try {
                    remove(controller, dialog, ids);
                    if (kind == DeleteForThem.SUPERGROUP) {
                        HostNames.method(controller.getClass(), "processNewChannelDifferenceParams", int.class, int.class, long.class)
                                .invoke(controller, changes, changed, -dialog);
                    }
                } catch (Throwable failure) {
                    // They're gone for everyone either way, and the phone's copy goes at the chat's next sync.
                    HookStatus.threw(FamilyNames.MY_MESSAGES, "delete my messages from the phone", failure);
                }
            });
        }

        /** Telegram's removal of messages from the phone alone: no request goes out for it. */
        private static void remove(Object controller, long dialog, ArrayList<Integer> ids) throws Exception {
            ClassLoader loader = controller.getClass().getClassLoader();
            Class<?> secret = Class.forName(ServerCall.TLRPC + "EncryptedChat", true, loader);
            Class<?> object = Class.forName("org.telegram.tgnet.TLObject", true, loader);
            Method delete = HostNames.method(controller.getClass(), "deleteMessages", ArrayList.class, ArrayList.class, secret, long.class,
                    boolean.class, int.class, boolean.class, long.class, object, int.class);
            delete.invoke(controller, new ArrayList<>(ids), null, null, dialog, true, 0, true, 0L, null, 0);
        }
    }
}
