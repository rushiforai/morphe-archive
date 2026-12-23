/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.app.Activity;
import android.view.View;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.Settings;
import app.hushtelegram.extension.telegram.settings.SettingsEntry;

/**
 * Ask assistant about everything unread in a chat (#133): the menu of a long press in the chat list,
 * which Hide from chat list's hooks carry, lists the person's prompts, and the one tapped runs on the
 * messages after the last one read. The chat isn't opened. Its messages are asked for with the request
 * Telegram loads a chat with, which marks nothing read, and go to the service in
 * {@link AssistantStore} once, for that tap.
 *
 * <p>Only words go, with who wrote them. A question holds {@link Assistant#MAX_TEXT} characters, so
 * a longer part is cut at its older end, and the sheet says so. Secret chats and chats that don't
 * allow saving never have the item, whatever other switches do to such a chat, and view-once and
 * timed media stays out with its caption. So does anything the chat itself wouldn't show here: people
 * blocked or ignored in groups and messages a keyword hides. A group with topics keeps a place read up
 * to in each of them and none for the whole, so it has no item either.
 */
final class AssistantUnread {
    private AssistantUnread() {}

    /** The long press menu's item, after Rename on this phone's. */
    static final int MENU_ID = 0x48544808;
    /** The most messages the server hands out at once. */
    static final int PAGE = 100;
    /** How many times one question asks for more. */
    static final int MAX_PAGES = 10;
    /** Telegram marks the IDs of secret chats and of folders in the bits above any person's. */
    private static final int PERSON_BITS = 61;

    static Telegram telegram = new Bridge();

    /** Each chat list's item, so it can follow the switch and the selection. Main thread only. */
    private static final Map<Object, WeakReference<View>> ITEMS = new WeakHashMap<>();

    /** How much of a chat is unread, and the message it's read up to, 0 for none. */
    static final class Unread {
        final int count;
        final int readTo;

        Unread(int count, int readTo) {
            this.count = count;
            this.readTo = readTo;
        }
    }

    /** One message the server sent. */
    static final class Line {
        final int id;
        /** Who wrote it, or the channel. */
        long sender;
        String name = "";
        String text = "";
        boolean mine;
        /** A channel's own post. */
        boolean post;
        /** Whether its words may leave the phone. */
        boolean open;

        Line(int id) {
            this.id = id;
        }
    }

    /** What this needs from Telegram. The last two are never called on the main thread. */
    interface Telegram {
        /** The chat's place in the chat list or the archive, or null when it's in neither or this account can't ask for its messages. */
        @Nullable
        Unread unread(int account, long dialog) throws Exception;

        /** Whether the chat is split into topics. */
        boolean topics(int account, long dialog) throws Exception;

        /** Whether the chat is known not to allow saving. */
        boolean restricted(int account, long dialog) throws Exception;

        boolean blocked(int account, long user) throws Exception;

        /** The same as {@link #restricted}, asking the server when the phone doesn't know yet. */
        boolean surelyRestricted(int account, long dialog) throws Exception;

        /** At most {@link #PAGE} messages newer than [after], from the one before [before] back, or from the newest with 0. */
        List<Line> page(int account, long dialog, int before, int after) throws Exception;
    }

    /** Whether the switch is on, HushTelegram isn't paused and both patches found what it needs. */
    static boolean on() {
        return MessageMenu.on(Settings.MESSAGE_MENU_ASSISTANT_UNREAD) && PatchFamily.Capability.ASSISTANT.installed()
                && PatchFamily.Capability.ASSISTANT_UNREAD.installed();
    }

    /** Called by {@link HiddenChats#menuItem} after Rename on this phone. */
    static void menuItem(Object list, Object more) {
        try {
            Object item = HiddenChats.telegram.addMenuItem(more, MENU_ID, Assistant.icon(), L10n.t("Ask assistant"));
            if (item instanceof View) ITEMS.put(list, new WeakReference<>((View) item));
            menuShown(list);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "assistant unread item", failure);
        }
    }

    /** Called by {@link HiddenChats#menuShown}: the item shows while one chat it can ask about is selected. */
    static void menuShown(Object list) {
        WeakReference<View> held = ITEMS.get(list);
        View item = held == null ? null : held.get();
        if (item == null) return;
        boolean shown = false;
        try {
            shown = on() && offered(HiddenChats.telegram.selectedAccount(), single(HiddenChats.telegram.selectedOf(list))) != null;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "assistant unread item", failure);
        }
        item.setVisibility(shown ? View.VISIBLE : View.GONE);
    }

    /** Called by {@link HiddenChats#menuChoice} for a tap on the item: lists the prompts, and the selection closes. */
    static int menuChoice(Object listener) {
        try {
            int account = HiddenChats.telegram.selectedAccount();
            long dialog = single(HiddenChats.telegram.selectedChats(listener));
            Activity activity = SettingsEntry.inFront();
            Unread unread = on() && activity != null ? offered(account, dialog) : null;
            if (unread != null) {
                Assistant.offer(activity, Settings.MESSAGE_MENU_ASSISTANT_UNREAD, new Source(account, dialog, unread),
                        new WeakReference<>(null), false, SettingsEntry::inFront);
            }
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "assistant unread choice", failure);
            MessageMenu.feedback(Utils.getContext(), L10n.t("Couldn't complete that action. Try again."));
        }
        return HiddenChats.CLOSE_SELECTION;
    }

    /** The one chat selected, or 0. */
    private static long single(@Nullable List<?> selected) {
        return selected != null && selected.size() == 1 && selected.get(0) instanceof Long ? (Long) selected.get(0) : 0;
    }

    /** What's unread in a chat the assistant may be asked about, or null for any other. */
    @Nullable
    static Unread offered(int account, long dialog) throws Exception {
        if (dialog == 0 || dialog > 0 && dialog >> PERSON_BITS != 0 || MessageMenu.secret(dialog)) return null;
        Unread unread = telegram.unread(account, dialog);
        if (unread == null || unread.count <= 0) return null;
        return telegram.topics(account, dialog) || telegram.restricted(account, dialog) ? null : unread;
    }

    /** The unread part of one chat, asked for when a prompt runs and kept for another try. */
    static final class Source implements Assistant.Source {
        private final int account;
        private final long dialog;
        private final Unread unread;
        @Nullable private volatile Read read;

        Source(int account, long dialog, Unread unread) {
            this.account = account;
            this.dialog = dialog;
            this.unread = unread;
        }

        @Override public Object content(AssistantClient.Call call) throws Exception {
            Read known = read;
            if (known == null) {
                try {
                    known = read(account, dialog, unread, call);
                } catch (ServerCall.Refused refused) {
                    if (refused.asksToWait()) throw new Assistant.Told(L10n.t("Telegram asked to wait. Try again later."));
                    throw refused;
                } catch (ServerCall.Silent silent) {
                    throw new Assistant.Told(L10n.t("Telegram didn't answer. Try again."));
                }
                if (known.text.isEmpty()) throw new Assistant.Told(L10n.t("There's no text in that"));
                read = known;
            }
            return known.text;
        }

        @Override public boolean unread() {
            return true;
        }

        @Override public boolean told(AssistantStore.Service service) {
            return AssistantStore.toldOfUnread(service);
        }

        @Override public void markTold(AssistantStore.Service service) {
            AssistantStore.markToldOfUnread(service);
        }

        @Override public String note() {
            Read known = read;
            return known != null && known.cut ? L10n.f("Only the newest %1$d unread messages fit.", known.count) : "";
        }
    }

    /** What the unread part comes to. */
    static final class Read {
        final String text;
        /** How many messages are in it. */
        final int count;
        /** Whether older ones were left out. */
        final boolean cut;

        Read(String text, int count, boolean cut) {
            this.text = text;
            this.count = count;
            this.cut = cut;
        }
    }

    /** Goes back from the newest message to the last one read, or as far as one question reaches. */
    static Read read(int account, long dialog, Unread unread, AssistantClient.Call call) throws Exception {
        if (telegram.surelyRestricted(account, dialog)) throw new Assistant.Told(L10n.t("This chat doesn't allow saving"));
        List<String> newestFirst = new ArrayList<>();
        int length = 0;
        int before = 0;
        int others = 0;
        boolean cut = false;
        reading:
        for (int page = 0; ; page++) {
            if (call.cancelled()) throw new AssistantClient.Failed(AssistantClient.Why.CANCELLED, 0);
            List<Line> lines = new ArrayList<>(telegram.page(account, dialog, before, unread.readTo));
            // Nothing twice, and nothing read already, whatever the server makes of the two limits.
            int limit = before;
            lines.removeIf(line -> line.id <= unread.readTo || limit != 0 && line.id >= limit);
            if (lines.isEmpty()) break;
            if (page == MAX_PAGES) {
                cut = true;
                break;
            }
            Collections.sort(lines, (one, other) -> Integer.compare(other.id, one.id));
            for (Line line : lines) {
                before = line.id;
                // A chat never opened has no last read message, so there the count says where to stop.
                if (unread.readTo == 0 && others >= unread.count) break reading;
                if (!line.mine) others++;
                String said = said(account, dialog, line);
                if (said.isEmpty()) continue;
                int more = said.length() + (newestFirst.isEmpty() ? 0 : 2);
                if (length + more > Assistant.MAX_TEXT) {
                    cut = true;
                    break reading;
                }
                length += more;
                newestFirst.add(said);
            }
        }
        Collections.reverse(newestFirst);
        return new Read(String.join("\n\n", newestFirst), newestFirst.size(), cut);
    }

    /** The message with who wrote it, or empty when it has no words, may not go or isn't shown in the chat. */
    private static String said(int account, long dialog, Line line) throws Exception {
        String text = line.text == null ? "" : line.text.trim();
        if (!line.open || text.isEmpty() || hidden(account, dialog, line)) return "";
        String name = line.mine ? L10n.t("Me") : line.name == null || line.post ? "" : line.name.trim();
        return name.isEmpty() ? text : name + ": " + text;
    }

    /** Whether the chat leaves the message out on this phone. */
    private static boolean hidden(int account, long dialog, Line line) throws Exception {
        if (line.mine || dialog >= 0) return false;
        if (BlockedSenders.listedInGroup(dialog, line.post, line.sender)) {
            if (IgnoredUsers.on() && IgnoredUsers.listed(dialog, line.sender)) return true;
            if (BlockedSenders.on() && telegram.blocked(account, line.sender)) return true;
        }
        return MessageFilters.on() && MessageFilters.hides(dialog, false, line.post, line.text);
    }

    static void resetForTests() {
        ITEMS.clear();
        telegram = new Bridge();
    }

    /** Telegram by name. Everything here keeps its name or is in the build's table. */
    static class Bridge implements Telegram {
        /** The chat list, and the archive after it. */
        private static final int FOLDERS = 2;

        Object controller(int account) throws Exception {
            return DeleteMine.controllerOf(account);
        }

        Object connections(int account) throws Exception {
            return DeleteMine.connectionsOf(account);
        }

        long self(int account) throws Exception {
            return DeleteMine.selfOf(account);
        }

        @Override public Unread unread(int account, long dialog) throws Exception {
            // Telegram gives an account signed in with a bot token no history to ask about.
            if (flag(user(account, self(account)), "bot")) return null;
            for (int folder = 0; folder < FOLDERS; folder++) {
                List<?> dialogs = HiddenChats.telegram.dialogs(account, folder);
                for (int i = 0; dialogs != null && i < dialogs.size(); i++) {
                    Object each = dialogs.get(i);
                    if (each != null && HiddenChats.telegram.dialogId(each) == dialog) {
                        return new Unread(ServerCall.number(each, "unread_count"), ServerCall.number(each, "read_inbox_max_id"));
                    }
                }
            }
            return null;
        }

        @Override public boolean topics(int account, long dialog) throws Exception {
            if (dialog > 0) return flag(user(account, dialog), "bot_forum_view");
            Object chat = chat(account, dialog);
            return flag(chat, "forum") || flag(chat, "monoforum");
        }

        /** Read off the chat itself: Telegram's own answer is one that other switches here change. */
        @Override public boolean restricted(int account, long dialog) throws Exception {
            return dialog > 0 ? restricted(full(account, dialog)) : flag(chat(account, dialog), "noforwards");
        }

        private static boolean restricted(@Nullable Object full) throws Exception {
            return flag(full, "noforwards_peer_enabled") || flag(full, "noforwards_my_enabled");
        }

        @Override public boolean blocked(int account, long user) throws Exception {
            Object blocked = ServerCall.get(controller(account), "blockePeers");
            return ((Number) HostNames.method(blocked.getClass(), "indexOfKey", long.class).invoke(blocked, user)).intValue() >= 0;
        }

        @Override public boolean surelyRestricted(int account, long dialog) throws Exception {
            // A person's profile says it, and Telegram only loads that once their chat is opened.
            if (dialog < 0 || full(account, dialog) != null) return restricted(account, dialog);
            Object controller = controller(account);
            ServerCall calls = new ServerCall(connections(account));
            Object request = calls.make("TL_users_getFullUser");
            ServerCall.set(request, "id", HostNames.method(controller.getClass(), "getInputUser", long.class).invoke(controller, dialog));
            Object full = ServerCall.get(calls.send(request), "full_user");
            if (full == null) throw new IllegalStateException("no profile in the answer");
            return restricted(full);
        }

        @Override public List<Line> page(int account, long dialog, int before, int after) throws Exception {
            Object controller = controller(account);
            Object peer = HostNames.method(controller.getClass(), "getInputPeer", long.class).invoke(controller, dialog);
            if (peer == null || ServerCall.peer(peer) != dialog) throw new IllegalStateException("no such chat");
            ServerCall calls = new ServerCall(connections(account));
            Object request = calls.make("TL_messages_getHistory");
            ServerCall.set(request, "peer", peer);
            ServerCall.set(request, "offset_id", before);
            ServerCall.set(request, "min_id", after);
            ServerCall.set(request, "limit", PAGE);
            Object answer = calls.send(request);
            Map<Long, String> names = new HashMap<>();
            for (Object user : (List<?>) ServerCall.get(answer, "users")) {
                if (user != null) names.put(ServerCall.big(user, "id"), words(user, "first_name") + " " + words(user, "last_name"));
            }
            for (Object chat : (List<?>) ServerCall.get(answer, "chats")) {
                if (chat != null) names.put(-ServerCall.big(chat, "id"), words(chat, "title"));
            }
            List<Line> lines = new ArrayList<>();
            for (Object each : (List<?>) ServerCall.get(answer, "messages")) {
                if (each == null) continue;
                Line line = new Line(ServerCall.number(each, "id"));
                Object media = ServerCall.get(each, "media");
                line.open = ServerCall.get(each, "action") == null && !flag(each, "noforwards")
                        && (media == null || ServerCall.number(media, "ttl_seconds") == 0);
                line.text = words(each, "message");
                line.mine = flag(each, "out");
                line.post = flag(each, "post");
                long from = ServerCall.peer(ServerCall.get(each, "from_id"));
                line.sender = from != 0 ? from : ServerCall.peer(ServerCall.get(each, "peer_id"));
                line.name = names.getOrDefault(line.sender, "");
                lines.add(line);
            }
            return lines;
        }

        @Nullable
        private Object user(int account, long id) throws Exception {
            Object controller = controller(account);
            return HostNames.method(controller.getClass(), "getUser", Long.class).invoke(controller, Long.valueOf(id));
        }

        @Nullable
        private Object chat(int account, long dialog) throws Exception {
            Object controller = controller(account);
            return HostNames.method(controller.getClass(), "getChat", Long.class).invoke(controller, Long.valueOf(-dialog));
        }

        @Nullable
        private Object full(int account, long id) throws Exception {
            Object controller = controller(account);
            return HostNames.method(controller.getClass(), "getUserFull", long.class).invoke(controller, id);
        }

        private static boolean flag(@Nullable Object of, String field) throws Exception {
            return of != null && Boolean.TRUE.equals(ServerCall.get(of, field));
        }

        private static String words(Object of, String field) throws Exception {
            Object words = ServerCall.get(of, field);
            return words == null ? "" : String.valueOf(words).trim();
        }
    }
}
