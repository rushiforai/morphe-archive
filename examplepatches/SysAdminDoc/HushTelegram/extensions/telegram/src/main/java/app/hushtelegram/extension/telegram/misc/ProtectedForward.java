/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.content.Context;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Logger;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;

import java.io.File;
import java.lang.reflect.Proxy;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.ObjIntConsumer;

/**
 * Telegram's own Forward out of a chat or channel that turns forwarding off (#73). With Bypass
 * channel restrictions on, Telegram offers Forward there, but its servers refuse to forward those
 * messages, so nothing would arrive. Called first in {@code SendMessagesHelper.sendMessage(ArrayList, ...)},
 * which every forward goes through (the Forward picker, the share sheet, Quick forward and Repeat),
 * it takes those messages out and sends each as a new message instead. The rest go to Telegram as
 * before. A secret chat is left alone, since Telegram sends copies there itself.
 *
 * <p>A photo, video or file goes out by reference first (#84): the send names the photo or document
 * Telegram's server already holds, the way Telegram's own copy to a secret chat does, so nothing is
 * downloaded or uploaded again, captions keep their formatting, and an album stays one album. A file
 * reference gone stale on the phone is fetched fresh and the send asked again. When the server turns
 * the file down, only that message goes the download route: the file from the phone, downloaded first
 * when it isn't there yet. Telegram's server refuses a protected chat's files by reference
 * (CHAT_FORWARDS_RESTRICTED), so after one refusal that chat's other messages in the forward skip the
 * ask, and their downloads start a few ahead. A short flood wait is sat out; a long one ends the
 * forward. Text goes out as new text.
 */
public final class ProtectedForward {
    private ProtectedForward() {}

    /** How a message is sent again: as text, a photo, a video, or a file (voice, music, stickers and documents). */
    enum Kind { TEXT, PHOTO, VIDEO, FILE }

    /** One message to send again, and how. */
    static final class Copy {
        final Object message;
        final Kind kind;

        Copy(Object message, Kind kind) {
            this.message = message;
            this.kind = kind;
        }
    }

    /** What a send by reference answers when the server hasn't answered in time. Nothing goes again then. */
    static final String UNANSWERED = "HUSH_UNANSWERED";

    /** Telegram's side, swapped out by tests. The real one calls the stubs the patch writes. */
    interface Telegram {
        /** Whether the chat is a secret chat. */
        boolean secret(long dialog);

        /** Telegram's own answer to whether the message may not be forwarded, whatever the switch says. */
        boolean restricted(Object message);

        int type(Object message);

        int account(Object message);

        /** The message's text, or its caption. */
        String text(Object message);

        /** The document's own file name, null or empty when it has none. */
        String documentName(Object message);

        /** The message's photo or file once it's on the phone, or null. */
        File file(Object message);

        /** Starts downloading the message's photo or document. False when it has neither. */
        boolean load(Object message);

        /** Whether Telegram is downloading that photo or document right now. */
        boolean loading(Object message);

        boolean sendText(int account, long dialog, String text);

        boolean sendPhoto(int account, long dialog, String path, String caption);

        boolean sendVideo(int account, long dialog, String path, String caption);

        boolean sendFile(int account, long dialog, String path, String mime, String caption);

        /** The message's album, 0 when it isn't in one. */
        long album(Object message);

        /**
         * Sends the messages' own photos and files to the chat by reference, as one message or one
         * album, and waits for the server: null when they can't go that way, "" once the server took
         * them, {@link #UNANSWERED}, or else the server's error.
         */
        String sendByReference(int account, long dialog, List<Object> messages) throws InterruptedException;

        /** The chat the message was posted in, as Telegram's dialog id, 0 when it can't be told. */
        long source(Object message);

        /**
         * Asks the server for the messages again and puts their fresh file references on their photos
         * and documents. False when that didn't work.
         */
        boolean refresh(int account, List<Object> messages) throws InterruptedException;
    }

    static Telegram telegram = new Telegram() {
        @Override public boolean secret(long dialog) { return ProtectedForward.secret(dialog); }

        @Override public boolean restricted(Object message) {
            ChannelRestrictions.stockAnswers(true);
            try {
                return ProtectedForward.restricted(message);
            } finally {
                ChannelRestrictions.stockAnswers(false);
            }
        }

        @Override public int type(Object message) { return ProtectedForward.type(message); }

        @Override public int account(Object message) { return ProtectedForward.account(message); }

        @Override public String text(Object message) { return ProtectedForward.text(message); }

        @Override public String documentName(Object message) { return ProtectedForward.documentName(message); }

        @Override public File file(Object message) {
            String sent = attachPath(message);
            if (sent != null && !sent.isEmpty()) {
                File original = new File(sent);
                if (original.isFile()) return original;
            }
            File cached = messageFile(message);
            return cached != null && cached.isFile() ? cached : null;
        }

        @Override public boolean load(Object message) { return ProtectedForward.load(message); }

        @Override public boolean loading(Object message) { return ProtectedForward.loading(message); }

        @Override public boolean sendText(int account, long dialog, String text) {
            return ProtectedForward.sendText(account, dialog, text);
        }

        @Override public boolean sendPhoto(int account, long dialog, String path, String caption) {
            return ProtectedForward.sendPhoto(account, dialog, path, caption);
        }

        @Override public boolean sendVideo(int account, long dialog, String path, String caption) {
            return ProtectedForward.sendVideo(account, dialog, path, caption);
        }

        @Override public boolean sendFile(int account, long dialog, String path, String mime, String caption) {
            return ProtectedForward.sendFile(account, dialog, path, mime, caption);
        }

        @Override public long album(Object message) {
            return byReference() ? Reference.album(owner(message)) : 0;
        }

        @Override public String sendByReference(int account, long dialog, List<Object> messages) throws InterruptedException {
            return byReference() ? Reference.send(account, dialog, messages) : null;
        }

        @Override public long source(Object message) {
            return byReference() ? Reference.source(owner(message)) : 0;
        }

        @Override public boolean refresh(int account, List<Object> messages) throws InterruptedException {
            return byReference() && Reference.refresh(account, messages);
        }
    };

    /**
     * Each forward runs here off Telegram's own thread, its copies one at a time in the order they
     * were picked. Forwards don't share a thread, so one waiting on a long download doesn't hold up
     * the next. Tests swap in a direct one.
     */
    static Executor work = Executors.newCachedThreadPool(task -> {
        Thread thread = new Thread(task, "HushTelegram ProtectedForward");
        thread.setDaemon(true);
        return thread;
    });

    /** How long a photo, video or file may take to download before it's given up on. Tests shorten it. */
    static long waitMs = 2L * 60 * 60 * 1000;

    /** How often a download is looked at. Tests shorten it. */
    static long pollMs = 500;

    /** Looks in a row with nothing downloading before the download is started again. */
    private static final int IDLE_POLLS = 6;

    /** Times a download that keeps stopping is started again before it's given up on. */
    static final int MAX_RESTARTS = 20;

    /** The most messages Telegram puts in one album. */
    static final int ALBUM_MAX = 10;

    /**
     * Errors about the chat it goes to, the account, or sending too fast. Sending the file another
     * way gets the same answer, so these end that message's send.
     */
    private static final String[] CHAT_REFUSALS = {
        "CHAT_WRITE_FORBIDDEN", "CHAT_SEND_", "CHAT_RESTRICTED", "CHAT_ADMIN_REQUIRED", "CHAT_GUEST_SEND_FORBIDDEN",
        "USER_BANNED_IN_CHANNEL", "CHANNEL_PRIVATE", "CHANNEL_INVALID", "PEER_ID_INVALID", "INPUT_USER_DEACTIVATED",
        "USER_IS_BLOCKED", "YOU_BLOCKED_USER", "USER_IS_BOT", "ALLOW_PAYMENT_REQUIRED", "PREMIUM_ACCOUNT_REQUIRED",
        "PRIVACY_PREMIUM_REQUIRED", "TOPIC_CLOSED", "TOPIC_DELETED", "VOICE_MESSAGES_FORBIDDEN",
        AccountGuard.POWERED_OFF_TEXT, AccountGuard.RECEIVE_ONLY_TEXT,
    };

    /** Errors that ask to wait before sending again, each ending in the seconds to wait. */
    private static final String[] WAITS = { "FLOOD_WAIT_", "FLOOD_PREMIUM_WAIT_", "SLOWMODE_WAIT_" };

    /** The longest wait a forward sits out before asking again. A longer one ends the forward there. */
    static final int LONGEST_WAIT_S = 30;

    /** Times one message waits and asks again before the forward ends. */
    static final int MAX_WAITS = 3;

    /** How long a second of the server's wait lasts. Tests shorten it. */
    static long secondMs = 1000;

    /** What the server answers when the chat the file came from doesn't allow forwarding. */
    static final String FORWARDS_RESTRICTED = "CHAT_FORWARDS_RESTRICTED";

    /** Messages ahead whose downloads start early once their chat's files have to be downloaded. */
    static final int LOOK_AHEAD = 3;

    /**
     * Called first in Telegram's forward with the messages and the chat they go to. Sends the ones
     * Telegram's servers would refuse as new messages, on {@link #work}, and answers the rest for
     * Telegram to forward: the same list when nothing was taken out, null when nothing is left.
     */
    public static ArrayList<?> held(ArrayList<?> messages, long dialog) {
        if (messages == null || messages.isEmpty()) return messages;
        try {
            if (!Utils.settingsReady() || !Settings.BYPASS_CHANNEL_RESTRICTIONS.get()) return messages;
            if (telegram.secret(dialog)) return messages;
            ArrayList<Object> rest = new ArrayList<>(messages.size());
            List<Copy> copies = new ArrayList<>();
            for (Object message : messages) {
                Kind kind = kind(telegram.type(message));
                if (kind != null && telegram.restricted(message)) copies.add(new Copy(message, kind));
                else rest.add(message);
            }
            if (copies.isEmpty()) return messages;
            int account = telegram.account(copies.get(0).message);
            work.execute(() -> sendAll(account, dialog, copies));
            HookStatus.counted(FamilyNames.BYPASS_CHANNEL_RESTRICTIONS, "protected forward sent as new messages");
            return rest.isEmpty() ? null : rest;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.BYPASS_CHANNEL_RESTRICTIONS, "protected forward", failure);
            return messages;
        }
    }

    /** How Telegram's message type is sent again, or null for what can't be (polls, contacts, places, paid media). */
    static Kind kind(int type) {
        switch (type) {
            case 0: // text
            case 19: // big emoji
                return Kind.TEXT;
            case 1:
                return Kind.PHOTO;
            case 3: // video
            case 5: // round video
            case 8: // GIF
                return Kind.VIDEO;
            case 2: // voice
            case 9: // file
            case 13: // sticker
            case 14: // music
                return Kind.FILE;
            default:
                return null;
        }
    }

    /** What one forward has run into, for the one message it ends with. */
    private static final class Progress {
        final Context context;
        boolean toldWaiting;
        boolean nothingToLoad;
        boolean loadFailed;
        boolean refused;
        boolean tooFast;
        /** A long wait ended the forward: nothing after it goes. */
        boolean stopped;
        /** Chats whose files the server refused by reference. Their other messages skip the ask. */
        final Set<Long> refusingChats = new HashSet<>();

        Progress(Context context) {
            this.context = context;
        }
    }

    private static void sendAll(int account, long dialog, List<Copy> copies) {
        Context context = Utils.getContext();
        Progress progress = new Progress(context);
        List<List<Copy>> groups = groups(copies);
        for (int index = 0; index < groups.size() && !progress.stopped; index++) {
            List<Copy> group = groups.get(index);
            try {
                if (sentByReference(progress, account, dialog, groups, index)) continue;
            } catch (InterruptedException stopped) {
                Thread.currentThread().interrupt();
                return;
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.BYPASS_CHANNEL_RESTRICTIONS, "protected forward by reference", failure);
                Logger.printInfo(() -> "Protected forward downloads " + what(group) + ": the send by reference failed");
            }
            for (Copy copy : group) {
                try {
                    send(progress, account, dialog, copy);
                } catch (InterruptedException stopped) {
                    Thread.currentThread().interrupt();
                    return;
                } catch (Throwable failure) {
                    HookStatus.threw(FamilyNames.BYPASS_CHANNEL_RESTRICTIONS, "protected forward send", failure);
                    progress.refused = true;
                }
            }
        }
        if (progress.loadFailed) MessageMenu.feedback(context, L10n.t(context, "Couldn't download that. Try again."));
        else if (progress.nothingToLoad) MessageMenu.feedback(context, L10n.t(context, "Open it first to download it"));
        else if (progress.refused) MessageMenu.feedback(context, L10n.t(context, "Can't forward there"));
        else if (progress.tooFast) MessageMenu.feedback(context, L10n.t(context, "Couldn't complete that action. Try again."));
    }

    /**
     * The copies in the order they were picked, a run of photos, videos and files from one album
     * together, so it goes out as one album again, and everything else alone.
     */
    static List<List<Copy>> groups(List<Copy> copies) {
        List<List<Copy>> groups = new ArrayList<>();
        List<Copy> last = null;
        long lastAlbum = 0;
        for (Copy copy : copies) {
            long album = copy.kind == Kind.TEXT ? 0 : telegram.album(copy.message);
            if (album != 0 && album == lastAlbum && last.size() < ALBUM_MAX) {
                last.add(copy);
                continue;
            }
            last = new ArrayList<>();
            last.add(copy);
            groups.add(last);
            lastAlbum = album;
        }
        return groups;
    }

    /**
     * Sends the group at [index]'s photos and files by reference. True when that settled it: sent, or
     * turned down for a reason no other way of sending gets past. False leaves that group alone to the
     * download route; the next group asks again.
     */
    private static boolean sentByReference(Progress progress, int account, long dialog, List<List<Copy>> groups, int index)
            throws InterruptedException {
        List<Copy> group = groups.get(index);
        if (group.get(0).kind == Kind.TEXT) return false;
        long source = telegram.source(group.get(0).message);
        if (source != 0 && progress.refusingChats.contains(source)) {
            startEarly(groups, index, source);
            fellBack(group, "its chat refused it earlier", "its chat's files were refused by reference earlier in this forward");
            return false;
        }
        List<Object> messages = new ArrayList<>(group.size());
        for (Copy copy : group) messages.add(copy.message);
        boolean refreshed = false;
        int waits = 0;
        while (true) {
            String answer = telegram.sendByReference(account, dialog, messages);
            if (answer == null) {
                Logger.printInfo(() -> "Protected forward downloads " + what(group) + ": it can't go by reference here");
                return false;
            }
            if (answer.isEmpty()) {
                HookStatus.counted(FamilyNames.BYPASS_CHANNEL_RESTRICTIONS, "protected media sent by reference");
                return true;
            }
            if (answer.equals(UNANSWERED)) {
                // It may still arrive, so it isn't sent a second time.
                HookStatus.counted(FamilyNames.BYPASS_CHANNEL_RESTRICTIONS, "protected media send unanswered");
                return true;
            }
            String reason = reason(answer);
            long wait = waitSeconds(answer);
            if (wait >= 0) {
                if (wait <= LONGEST_WAIT_S && waits++ < MAX_WAITS) {
                    Logger.printInfo(() -> "Protected forward waits before asking again: the server answered " + reason);
                    Thread.sleep(wait * secondMs);
                    continue;
                }
                // Every later send would get the same answer, so the forward ends here.
                progress.tooFast = true;
                progress.stopped = true;
                HookStatus.counted(FamilyNames.BYPASS_CHANNEL_RESTRICTIONS, "protected forward ended by a long wait");
                Logger.printInfo(() -> "Protected forward ends: the server answered " + reason);
                return true;
            }
            if (startsWithAny(answer, CHAT_REFUSALS)) {
                progress.refused = true;
                return true;
            }
            if (!refreshed && staleReference(answer)) {
                refreshed = true;
                if (telegram.refresh(account, messages)) {
                    HookStatus.counted(FamilyNames.BYPASS_CHANNEL_RESTRICTIONS, "protected media file reference refreshed");
                    continue;
                }
                fellBack(group, "the server answered " + label(answer), "the server answered " + reason + " and fresh file references didn't come");
                return false;
            }
            if (answer.startsWith(FORWARDS_RESTRICTED) && source != 0) {
                progress.refusingChats.add(source);
                startEarly(groups, index, source);
            }
            fellBack(group, "the server answered " + label(answer), "the server answered " + reason);
            return false;
        }
    }

    /** Notes why the group goes the download route: [count] for the hook report, [why] for the log. */
    private static void fellBack(List<Copy> group, String count, String why) {
        HookStatus.counted(FamilyNames.BYPASS_CHANNEL_RESTRICTIONS, "protected media downloaded, " + count);
        Logger.printInfo(() -> "Protected forward downloads " + what(group) + ": " + why);
    }

    /** What the group holds, for the log: never a chat, message or file id. */
    static String what(List<Copy> group) {
        if (group.size() > 1) return "an album of " + group.size();
        switch (group.get(0).kind) {
            case PHOTO: return "a photo";
            case VIDEO: return "a video";
            case FILE: return "a file";
            default: return "a text";
        }
    }

    /**
     * Starts the downloads of the next few messages from the chat that has to go the download route,
     * so each is there or on its way when its turn comes. The group's first message is left to
     * {@link #fetch}, which starts it now.
     */
    private static void startEarly(List<List<Copy>> groups, int index, long source) {
        int started = 0;
        boolean first = true;
        for (int at = index; at < groups.size() && started < LOOK_AHEAD; at++) {
            for (Copy copy : groups.get(at)) {
                if (first) {
                    first = false;
                    continue;
                }
                if (started >= LOOK_AHEAD) break;
                if (copy.kind == Kind.TEXT || telegram.source(copy.message) != source) continue;
                if (telegram.file(copy.message) != null || telegram.loading(copy.message)) continue;
                if (telegram.load(copy.message)) started++;
            }
        }
    }

    /** The server's error as it goes in the log: its leading capitals, digits and underscores, kept short. */
    static String reason(String answer) {
        int end = 0;
        while (end < answer.length() && end < 64) {
            char c = answer.charAt(end);
            if ((c < 'A' || c > 'Z') && (c < '0' || c > '9') && c != '_') break;
            end++;
        }
        return end == 0 ? "UNKNOWN" : answer.substring(0, end);
    }

    /** The error as one hook report line counts it: digits (a wait, an album place) folded to N. */
    static String label(String answer) {
        return reason(answer).replaceAll("[0-9]+", "N");
    }

    /** The seconds a wait error asks for, past the longest wait when it doesn't say, or -1 for another error. */
    static long waitSeconds(String answer) {
        for (String prefix : WAITS) {
            if (!answer.startsWith(prefix)) continue;
            try {
                return Math.max(0, Long.parseLong(answer.substring(prefix.length())));
            } catch (NumberFormatException unreadable) {
                return Long.MAX_VALUE / 1000;
            }
        }
        return -1;
    }

    /** Whether the server turned the file down for a file reference gone stale on the phone. */
    static boolean staleReference(String answer) {
        return answer.startsWith("FILE_REFERENCE_") || answer.startsWith("FILEREF_");
    }

    private static boolean startsWithAny(String text, String[] prefixes) {
        for (String prefix : prefixes) {
            if (text.startsWith(prefix)) return true;
        }
        return false;
    }

    /** Sends the copy, noting on [progress] what kept it from going out. */
    private static void send(Progress progress, int account, long dialog, Copy copy) throws Exception {
        String text = telegram.text(copy.message);
        if (copy.kind == Kind.TEXT) {
            if (text == null || text.isEmpty() || !telegram.sendText(account, dialog, text)) progress.refused = true;
            return;
        }
        File file = fetch(progress, copy.message);
        if (file == null) return;
        Context context = progress.context;
        String name = SaveDownloads.displayName(telegram.documentName(copy.message), file.getName());
        // Sent from a copy in the cache under the document's own name, the way Forward as copy does.
        String path = MessageMenu.renamed(context, file, name).getPath();
        boolean sent;
        switch (copy.kind) {
            case PHOTO:
                sent = telegram.sendPhoto(account, dialog, path, text);
                break;
            case VIDEO:
                sent = telegram.sendVideo(account, dialog, path, text);
                break;
            default:
                sent = telegram.sendFile(account, dialog, path, MessageMenu.mimeOf(name), text);
        }
        if (sent) HookStatus.counted(FamilyNames.BYPASS_CHANNEL_RESTRICTIONS, "protected media sent as new message");
        else progress.refused = true;
    }

    /**
     * The message's file, downloading it first when it isn't on the phone. Telegram drops a download
     * when anything else showing that file lets go of it, a video preview scrolling away for one, so
     * a download that stopped without the file arriving is started again.
     */
    private static File fetch(Progress progress, Object message) throws InterruptedException {
        File file = telegram.file(message);
        if (file != null) return file;
        if (!telegram.load(message)) {
            progress.nothingToLoad = true;
            return null;
        }
        if (!progress.toldWaiting) {
            progress.toldWaiting = true;
            MessageMenu.feedback(progress.context, L10n.t(progress.context, "Downloading it first. It'll send when it's done."));
        }
        long until = System.currentTimeMillis() + waitMs;
        int idle = 0;
        int restarts = 0;
        while (true) {
            file = telegram.file(message);
            if (file != null) return file;
            if (System.currentTimeMillis() >= until) break;
            if (telegram.loading(message)) {
                idle = 0;
            } else if (++idle >= IDLE_POLLS) {
                if (restarts++ >= MAX_RESTARTS) break;
                idle = 0;
                telegram.load(message);
            }
            Thread.sleep(pollMs);
        }
        progress.loadFailed = true;
        return null;
    }

    /**
     * Telegram's send-media request, built by reflection on tgnet's classes, which keep their names
     * in every build. It points at the photo or document the server already holds by its id, access
     * hash and file reference, as SendMessagesHelper does when it sends a copy to a secret chat, and
     * goes out on the account's own connection, through every gate the patches put there.
     */
    static final class Reference {
        private Reference() {}

        private static final String TLRPC = "org.telegram.tgnet.TLRPC$";

        /** The entities flag of messages.sendMedia, and of an album's inputSingleMedia. */
        static final int SEND_ENTITIES = 8;
        static final int ALBUM_ENTITIES = 1;

        static Random random = new SecureRandom();

        /** How long a send waits for the server's answer. Telegram keeps it queued while offline. Tests shorten it. */
        static long answerMs = 2L * 60 * 60 * 1000;

        /** Hands the server's answer to Telegram, so the new message shows in the chat. Tests swap it. */
        static ObjIntConsumer<Object> shown = (updates, account) -> processUpdates(account, updates);

        /** The TLRPC.Message's album, 0 when it isn't in one or can't be read. */
        static long album(Object owner) {
            if (owner == null) return 0;
            try {
                return owner.getClass().getField("grouped_id").getLong(owner);
            } catch (ReflectiveOperationException | RuntimeException unreadable) {
                return 0;
            }
        }

        /** The TLRPC.Message's chat as Telegram's dialog id (a channel or group below zero), 0 when unreadable. */
        static long source(Object owner) {
            if (owner == null) return 0;
            try {
                Object peer = get(owner, "peer_id");
                if (peer == null) return 0;
                long channel = peer.getClass().getField("channel_id").getLong(peer);
                if (channel != 0) return -channel;
                long chat = peer.getClass().getField("chat_id").getLong(peer);
                if (chat != 0) return -chat;
                return peer.getClass().getField("user_id").getLong(peer);
            } catch (ReflectiveOperationException | RuntimeException unreadable) {
                return 0;
            }
        }

        /** {@link Telegram#refresh} with Telegram's classes, the way Telegram's own FileRefController asks. */
        static boolean refresh(int account, List<Object> messages) throws InterruptedException {
            List<Object> owners = new ArrayList<>(messages.size());
            Object request;
            try {
                for (Object message : messages) {
                    Object owner = owner(message);
                    if (owner == null) return false;
                    owners.add(owner);
                }
                long channel = channel(owners.get(0));
                for (Object owner : owners) {
                    if (channel(owner) != channel) return false;
                }
                Object peer = null;
                if (channel != 0) {
                    peer = inputPeer(account, -channel);
                    if (peer == null) return false;
                }
                request = refreshRequest(peer, owners);
            } catch (ReflectiveOperationException | RuntimeException unfit) {
                HookStatus.threw(FamilyNames.BYPASS_CHANNEL_RESTRICTIONS, "protected media refresh request", unfit);
                return false;
            }
            Answer answer = post(account, request);
            if (answer == null || !"".equals(answer.await())) return false;
            try {
                return applyFresh(owners, answer.response);
            } catch (ReflectiveOperationException | RuntimeException unfit) {
                HookStatus.threw(FamilyNames.BYPASS_CHANNEL_RESTRICTIONS, "protected media refresh", unfit);
                return false;
            }
        }

        /** The channel the TLRPC.Message was posted in, 0 when it wasn't a channel or supergroup. */
        private static long channel(Object owner) throws ReflectiveOperationException {
            Object peer = get(owner, "peer_id");
            return peer == null ? 0 : peer.getClass().getField("channel_id").getLong(peer);
        }

        /**
         * The request for the owners (TLRPC.Messages) again: channels.getMessages when [channel] is
         * their channel's InputPeer, messages.getMessages when it's null.
         */
        static Object refreshRequest(Object channel, List<?> owners) throws ReflectiveOperationException {
            ClassLoader loader = owners.get(0).getClass().getClassLoader();
            Object request;
            if (channel != null) {
                request = make(loader, "TL_channels_getMessages");
                Object input = make(loader, "TL_inputChannel");
                input.getClass().getField("channel_id").setLong(input, channel.getClass().getField("channel_id").getLong(channel));
                input.getClass().getField("access_hash").setLong(input, hash(channel));
                set(request, "channel", input);
            } else {
                request = make(loader, "TL_messages_getMessages");
            }
            @SuppressWarnings("unchecked")
            List<Object> ids = (List<Object>) get(request, "id");
            if (ids == null) {
                ids = new ArrayList<>();
                set(request, "id", ids);
            }
            for (Object owner : owners) ids.add(owner.getClass().getField("id").getInt(owner));
            return request;
        }

        /**
         * Puts the file references of the server's fresh copies (a messages.Messages) on the owners'
         * photos and documents, as Telegram's FileRefController does. False when one of them didn't
         * come back with the same file.
         */
        static boolean applyFresh(List<?> owners, Object response) throws ReflectiveOperationException {
            if (response == null) return false;
            List<?> fresh = (List<?>) get(response, "messages");
            if (fresh == null) return false;
            for (Object owner : owners) {
                int id = owner.getClass().getField("id").getInt(owner);
                Object match = null;
                for (Object message : fresh) {
                    if (message != null && message.getClass().getField("id").getInt(message) == id) {
                        match = message;
                        break;
                    }
                }
                if (match == null || !freshReference(owner, match)) return false;
            }
            return true;
        }

        /** Copies the fresh message's file reference onto the owner's photo or document when it's the same file. */
        private static boolean freshReference(Object owner, Object fresh) throws ReflectiveOperationException {
            Object media = get(owner, "media");
            Object freshMedia = get(fresh, "media");
            if (media == null || freshMedia == null) return false;
            for (String field : new String[] {"photo", "document"}) {
                Object file = get(media, field);
                Object freshFile = get(freshMedia, field);
                if (file == null || freshFile == null) continue;
                if (file.getClass().getField("id").getLong(file) != freshFile.getClass().getField("id").getLong(freshFile)) return false;
                byte[] reference = (byte[]) get(freshFile, "file_reference");
                if (reference == null || reference.length == 0) return false;
                set(file, "file_reference", reference);
                return true;
            }
            return false;
        }

        /** {@link Telegram#sendByReference} with Telegram's classes. */
        static String send(int account, long dialog, List<Object> messages) throws InterruptedException {
            Object request;
            try {
                List<Object> owners = new ArrayList<>(messages.size());
                for (Object message : messages) {
                    Object owner = owner(message);
                    if (owner == null) return null;
                    owners.add(owner);
                }
                Object peer = inputPeer(account, dialog);
                if (peer == null) return null;
                request = request(peer, owners);
            } catch (ReflectiveOperationException | RuntimeException unfit) {
                HookStatus.threw(FamilyNames.BYPASS_CHANNEL_RESTRICTIONS, "protected media request", unfit);
                return null;
            }
            return request == null ? null : exchange(account, request);
        }

        /**
         * The request that sends the owners' (each a TLRPC.Message) photos and files to the peer:
         * messages.sendMedia for one, messages.sendMultiMedia for an album. Null when one of them has
         * no photo or document the server can find by reference.
         */
        static Object request(Object peer, List<?> owners) throws ReflectiveOperationException {
            ClassLoader loader = peer.getClass().getClassLoader();
            if (owners.size() == 1) {
                Object owner = owners.get(0);
                Object media = media(loader, owner);
                if (media == null) return null;
                Object request = make(loader, "TL_messages_sendMedia");
                set(request, "peer", peer);
                set(request, "media", media);
                caption(request, owner, SEND_ENTITIES);
                request.getClass().getField("random_id").setLong(request, randomId());
                return request;
            }
            Object request = make(loader, "TL_messages_sendMultiMedia");
            set(request, "peer", peer);
            @SuppressWarnings("unchecked")
            List<Object> items = (List<Object>) get(request, "multi_media");
            if (items == null) {
                items = new ArrayList<>();
                set(request, "multi_media", items);
            }
            for (Object owner : owners) {
                Object media = media(loader, owner);
                if (media == null) return null;
                Object item = make(loader, "TL_inputSingleMedia");
                set(item, "media", media);
                item.getClass().getField("random_id").setLong(item, randomId());
                caption(item, owner, ALBUM_ENTITIES);
                items.add(item);
            }
            return request;
        }

        /** The owner's photo or document as an InputMedia that names it, or null when it has neither with an access hash. */
        private static Object media(ClassLoader loader, Object owner) throws ReflectiveOperationException {
            Object media = get(owner, "media");
            if (media == null) return null;
            Object photo = get(media, "photo");
            Object document = get(media, "document");
            Object input;
            if (type(loader, "TL_photo").isInstance(photo) && hash(photo) != 0) {
                input = make(loader, "TL_inputMediaPhoto");
                set(input, "id", named(make(loader, "TL_inputPhoto"), photo));
            } else if (type(loader, "TL_document").isInstance(document) && hash(document) != 0) {
                input = make(loader, "TL_inputMediaDocument");
                set(input, "id", named(make(loader, "TL_inputDocument"), document));
            } else {
                return null;
            }
            input.getClass().getField("spoiler").setBoolean(input, media.getClass().getField("spoiler").getBoolean(media));
            return input;
        }

        /** Fills an InputPhoto or InputDocument with the file's id, access hash and file reference. */
        private static Object named(Object input, Object file) throws ReflectiveOperationException {
            input.getClass().getField("id").setLong(input, file.getClass().getField("id").getLong(file));
            input.getClass().getField("access_hash").setLong(input, hash(file));
            byte[] reference = (byte[]) get(file, "file_reference");
            // Telegram writes an empty reference rather than none.
            set(input, "file_reference", reference != null ? reference : new byte[0]);
            return input;
        }

        /** The owner's caption and its formatting, flagged the way the request writes them. */
        private static void caption(Object request, Object owner, int entitiesFlag) throws ReflectiveOperationException {
            String text = (String) get(owner, "message");
            set(request, "message", text != null ? text : "");
            List<?> entities = (List<?>) get(owner, "entities");
            if (entities == null || entities.isEmpty()) return;
            set(request, "entities", new ArrayList<Object>(entities));
            java.lang.reflect.Field flags = request.getClass().getField("flags");
            flags.setInt(request, flags.getInt(request) | entitiesFlag);
        }

        private static long hash(Object file) throws ReflectiveOperationException {
            return file.getClass().getField("access_hash").getLong(file);
        }

        private static long randomId() {
            long id;
            do id = random.nextLong(); while (id == 0);
            return id;
        }

        private static Class<?> type(ClassLoader loader, String name) throws ClassNotFoundException {
            return Class.forName(TLRPC + name, true, loader);
        }

        private static Object make(ClassLoader loader, String name) throws ReflectiveOperationException {
            return type(loader, name).getConstructor().newInstance();
        }

        private static Object get(Object owner, String field) throws ReflectiveOperationException {
            return owner.getClass().getField(field).get(owner);
        }

        private static void set(Object owner, String field, Object value) throws ReflectiveOperationException {
            owner.getClass().getField(field).set(owner, value);
        }

        /**
         * Sends the request on the account's connection and waits for the server's answer. Null when
         * the connection can't be reached, so nothing went out.
         */
        static String exchange(int account, Object request) throws InterruptedException {
            Answer answer = post(account, request);
            return answer == null ? null : answer.await();
        }

        /** Sends the request on the account's connection. Null when the connection can't be reached, so nothing went out. */
        static Answer post(int account, Object request) {
            Answer answer = new Answer(account);
            try {
                ClassLoader loader = request.getClass().getClassLoader();
                Class<?> connections = Class.forName("org.telegram.tgnet.ConnectionsManager", true, loader);
                Class<?> object = Class.forName("org.telegram.tgnet.TLObject", true, loader);
                Class<?> delegate = Class.forName("org.telegram.tgnet.RequestDelegate", true, loader);
                Object manager = connections.getMethod("getInstance", int.class).invoke(null, account);
                connections.getMethod("sendRequest", object, delegate).invoke(manager, request, answer.delegate(delegate));
                return answer;
            } catch (ReflectiveOperationException | RuntimeException unfit) {
                HookStatus.threw(FamilyNames.BYPASS_CHANNEL_RESTRICTIONS, "protected media send", unfit);
                return null;
            }
        }

        /** One request's RequestDelegate: the server's answer, its updates handed to Telegram first. */
        static final class Answer {
            private final int account;
            private final CountDownLatch done = new CountDownLatch(1);
            private volatile String result;
            /** What the server sent back when it took the request. */
            volatile Object response;

            Answer(int account) {
                this.account = account;
            }

            /** A RequestDelegate of {@code type} that Telegram calls from its network thread. */
            Object delegate(Class<?> type) {
                return Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, (proxy, method, args) -> {
                    if (method.getDeclaringClass() == Object.class) {
                        switch (method.getName()) {
                            case "equals": return proxy == args[0];
                            case "hashCode": return System.identityHashCode(proxy);
                            default: return "HushTelegram protected media send";
                        }
                    }
                    answered(args != null && args.length > 0 ? args[0] : null, args != null && args.length > 1 ? args[1] : null);
                    return null;
                });
            }

            void answered(Object response, Object error) {
                try {
                    if (error != null) {
                        Object text = error.getClass().getField("text").get(error);
                        result = text instanceof String && !((String) text).isEmpty() ? (String) text : "UNKNOWN";
                        return;
                    }
                    this.response = response;
                    // Telegram's own send hands its answer to processUpdates the same way.
                    if (response != null && Class.forName(TLRPC + "Updates", true, response.getClass().getClassLoader()).isInstance(response)) {
                        shown.accept(response, account);
                    }
                    result = "";
                } catch (Throwable failure) {
                    HookStatus.threw(FamilyNames.BYPASS_CHANNEL_RESTRICTIONS, "protected media answer", failure);
                    // The server answered without an error, so it took the send.
                    if (result == null && error == null) result = "";
                    if (result == null) result = "UNKNOWN";
                } finally {
                    done.countDown();
                }
            }

            /** The answer, or {@link #UNANSWERED} when none came in time. */
            String await() throws InterruptedException {
                return done.await(answerMs, TimeUnit.MILLISECONDS) ? result : UNANSWERED;
            }
        }
    }

    /** Whether the chat is a secret chat. True until patched, which leaves every forward to Telegram. */
    public static boolean secret(long dialog) { return true; }

    /** Whether the message's chat or the message itself doesn't allow forwarding, by the hooks' answer. Replaced when patching. */
    public static boolean restricted(Object message) { return false; }

    /** The message's type. Replaced when patching. */
    public static int type(Object message) { return -1; }

    /** The message's account. Replaced when patching. */
    public static int account(Object message) { return 0; }

    /** The message's text, or its caption. Replaced when patching. */
    public static String text(Object message) { return null; }

    /** The document's own name, null for a photo. Replaced when patching. */
    public static String documentName(Object message) { return null; }

    /** The path the message was sent from on this phone, if it was. Replaced when patching. */
    public static String attachPath(Object message) { return null; }

    /** Where Telegram keeps the message's photo or file once downloaded. Replaced when patching. */
    public static File messageFile(Object message) { return null; }

    /** Starts downloading the message's photo or document; false when it has neither. Replaced when patching. */
    public static boolean load(Object message) { return false; }

    /** Whether Telegram is downloading the message's photo or document. Replaced when patching. */
    public static boolean loading(Object message) { return false; }

    /** Sends the text to the chat as a new message. Replaced when patching. */
    public static boolean sendText(int account, long dialog, String text) { return false; }

    /** Sends the photo at the path to the chat, with the caption. Replaced when patching. */
    public static boolean sendPhoto(int account, long dialog, String path, String caption) { return false; }

    /** Sends the video at the path to the chat, with the caption. Replaced when patching. */
    public static boolean sendVideo(int account, long dialog, String path, String caption) { return false; }

    /** Sends the file at the path to the chat as a document, with the caption. Replaced when patching. */
    public static boolean sendFile(int account, long dialog, String path, String mime, String caption) { return false; }

    /** Whether this build has everything a send by reference needs. False until patched, which sends every file the download route. */
    public static boolean byReference() { return false; }

    /** The message's TLRPC.Message. Replaced when patching. */
    public static Object owner(Object message) { return null; }

    /** The chat as Telegram's InputPeer, null when Telegram doesn't know it. Replaced when patching. */
    public static Object inputPeer(int account, long dialog) { return null; }

    /** Hands Telegram the server's answer to a send, as its own send does. Replaced when patching. */
    public static void processUpdates(int account, Object updates) {}
}
