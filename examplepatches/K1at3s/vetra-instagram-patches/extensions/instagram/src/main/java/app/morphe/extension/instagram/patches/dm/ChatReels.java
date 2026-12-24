/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Ported for Melo. See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */
package app.morphe.extension.instagram.patches.dm;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.net.Uri;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewTreeObserver;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.ToIntFunction;

import app.morphe.extension.instagram.utils.IgStr;
import app.morphe.extension.instagram.utils.Pref;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;

/**
 * Helper for "Swipe through a chat's reels": chains a DM thread's shared reels cleanly in the Reels
 * viewer, fixes reply bars & reactions per swiped reel, optionally filters out reels sent by you or
 * stops before suggested reels, and guards repeat opens / chat reel blocking.
 */
@SuppressWarnings("unused")
public final class ChatReels {
    private static final String REEL_PRODUCT = "clips";
    private static final String FAMILY = "Chat reels";

    static final long OPENING_MS = 10_000;
    static final int SENT_KEPT = 500;
    static final int VIEWERS_KEPT = 8;
    static final int CHATS_KEPT = 4;
    static final int REPLIES_KEPT = 500;
    static final int MESSAGES_KEPT = 50;
    static final long COMMENT_MS = 5_000;
    private static final long NO_COMMENT = Long.MIN_VALUE;

    @Nullable private static volatile Object opening;
    private static volatile long openedAt;
    @Nullable private static volatile Tapped lastTapped;

    private static final Map<String, Boolean> SENT = new LinkedHashMap<String, Boolean>() {
        @Override protected boolean removeEldestEntry(Map.Entry<String, Boolean> eldest) {
            return size() > SENT_KEPT;
        }
    };
    private static final Map<String, Boolean> LEFT_OUT = new LinkedHashMap<String, Boolean>() {
        @Override protected boolean removeEldestEntry(Map.Entry<String, Boolean> eldest) {
            return size() > SENT_KEPT;
        }
    };

    @Nullable private static Application watched;

    private static final List<WeakReference<Object>> HAD_CHATS_REEL = new ArrayList<>();
    private static final List<WeakReference<Object>> SHOWN = new ArrayList<>();
    private static volatile boolean pastLogged;
    private static volatile boolean insertLogged;
    private static volatile boolean carriedLogged;
    private static volatile int taps;

    private static final List<ChatReplies> CHATS = new ArrayList<>();
    @Nullable private static ChatReplies viewerChat;
    private static int viewerTap = -1;
    private static volatile boolean instagramChains;

    private static volatile long commentAt = NO_COMMENT;
    @Nullable private static volatile WeakReference<Activity> commentViewer;
    @Nullable private static volatile WeakReference<Activity> top;

    private ChatReels() {
    }

    public static boolean chain(int answer) {
        boolean instagram = answer != 0;
        try {
            if (instagramChains != instagram) {
                instagramChains = instagram;
                Logger.printDebug(() -> "Instagram's own chat reels test: " + (instagram ? "on" : "off"));
            }
            return instagram || (Pref.swipeChatReels() && !onACommentsViewer());
        } catch (Throwable failure) {
            Logger.printException(() -> "ChatReels chain flag failure", failure);
            return instagram;
        }
    }

    public static void commentTapped() {
        try {
            commentAt = SystemClock.uptimeMillis();
            commentViewer = null;
            watchActivities();
        } catch (Throwable failure) {
            Logger.printException(() -> "ChatReels shared comment tap failure", failure);
        }
    }

    private static boolean onACommentsViewer() {
        if (commentPending()) return true;
        Activity viewer = commentViewer == null ? null : commentViewer.get();
        WeakReference<Activity> onTop = top;
        return viewer != null && onTop != null && viewer == onTop.get();
    }

    private static boolean commentPending() {
        long at = commentAt;
        if (at == NO_COMMENT) return false;
        long since = SystemClock.uptimeMillis() - at;
        if (since >= 0 && since <= COMMENT_MS) return true;
        commentAt = NO_COMMENT;
        return false;
    }

    public static void forgetComment() {
        commentAt = NO_COMMENT;
        commentViewer = null;
        top = null;
    }

    public static boolean stop() {
        try {
            return Pref.swipeChatReels() && Pref.stopAfterChatReels();
        } catch (Throwable failure) {
            Logger.printException(() -> "ChatReels stop failure", failure);
            return false;
        }
    }

    public static boolean received(@Nullable Object message, @Nullable Object wrapper, @Nullable Object chat) {
        boolean sent;
        String id;
        try {
            if (message == null || Utils.getContext() == null) return true;
            ChatReelsNotice.note(message, wrapper, chat);
            if (!onlyReceived()) return true;
            boolean flagged = sentByViewer(message);
            sent = flagged || bySender(message, wrapper);
            id = sent ? itemId(message) : null;
            if (sent && !flagged) {
                Logger.printDebug(() -> "Chat reels: message " + id + " has no sent-by-you flag, matched by sender");
            }
        } catch (Throwable failure) {
            Logger.printException(() -> "ChatReels received failure", failure);
            return true;
        }
        if (sent) remember(message, wrapper, id);
        return true;
    }

    public static int inChain(@Nullable Object message, @Nullable Object chain) {
        try {
            if (message == null || !onlyReceived()) return 1;
            if (!sentByViewer(message) && !(chain != null && sentBy(senderId(message), chainViewerId(chain)))) return 1;
            return received(true, itemId(message)) ? 1 : 0;
        } catch (Throwable failure) {
            Logger.printException(() -> "ChatReels inChain failure", failure);
            return 1;
        }
    }

    @Nullable public static String chainViewerId(Object chain) { return null; }

    static boolean isViewers(Object message, @Nullable Object wrapper) {
        return sentByViewer(message) || bySender(message, wrapper);
    }

    private static boolean bySender(Object message, @Nullable Object wrapper) {
        return wrapper != null && sentBy(senderId(message), viewerId(wrapper));
    }

    static boolean sentBy(@Nullable String sender, @Nullable String viewer) {
        return sender != null && !sender.isEmpty() && sender.equals(viewer);
    }

    static boolean received(boolean sent, @Nullable String id) {
        if (!sent) return true;
        if (isTapped(id)) {
            leftOut(id, false);
            return true;
        }
        leftOut(id, true);
        return false;
    }

    private static boolean leftOut(@Nullable String id, boolean out) {
        if (id == null || id.isEmpty()) return out;
        synchronized (LEFT_OUT) {
            if (out) return LEFT_OUT.put(id, Boolean.TRUE) == null;
            return LEFT_OUT.remove(id) != null;
        }
    }

    private static boolean isLeftOut(@Nullable String id) {
        if (id == null || id.isEmpty()) return false;
        synchronized (LEFT_OUT) {
            return LEFT_OUT.containsKey(id);
        }
    }

    public static int rebuilt(int built) {
        try {
            if (built == 0 || !onlyReceived() || !tappedLeftOut()) return built;
            Logger.printDebug(() -> "Chat reels: the tapped reel you sent was out of the chain, rebuilding it");
            return 0;
        } catch (Throwable failure) {
            Logger.printException(() -> "ChatReels rebuilt failure", failure);
            return built;
        }
    }

    static boolean onlyReceived() {
        return Pref.swipeChatReels() && Pref.onlyReceivedChatReels();
    }

    private static boolean tappedLeftOut() {
        if (opening == null && lastTapped == null) return false;
        synchronized (LEFT_OUT) {
            for (String id : LEFT_OUT.keySet()) {
                if (isTapped(id)) return true;
            }
        }
        return false;
    }

    private static void remember(Object message, @Nullable Object wrapper, @Nullable String id) {
        try {
            rememberSent(sharedMediaId(message), id);
            Object reel = wrapper == null ? null : reel(wrapper);
            rememberSent(reel == null ? null : mediaId(reel), id);
        } catch (Throwable failure) {
            Logger.printException(() -> "ChatReels sent media failure", failure);
        }
    }

    static void rememberSent(@Nullable String media, @Nullable String id) {
        if (media == null || media.isEmpty()) return;
        String pk = pkOf(media);
        boolean tapped = isTapped(id);
        synchronized (SENT) {
            if (tapped) SENT.remove(pk);
            else SENT.put(pk, Boolean.TRUE);
        }
    }

    static String pkOf(String media) {
        int cut = media.indexOf('_');
        return cut > 0 ? media.substring(0, cut) : media;
    }

    @Nullable
    public static List<?> leaveOutSent(@Nullable List<?> items, @Nullable Object config) {
        return pageOf(items, config, ChatReels::mediaId, ChatReels::carriesMessage);
    }

    @Nullable
    static List<?> leaveOutSent(@Nullable List<?> items, @Nullable Object config, Function<Object, String> ids) {
        return pageOf(items, config, ids, item -> 1);
    }

    @Nullable
    static List<?> pageOf(@Nullable List<?> items, @Nullable Object config, Function<Object, String> ids, ToIntFunction<Object> carries) {
        return taken(items, config, ids, carries, true, onlyReceived() && anySent(), stop());
    }

    @Nullable
    static List<?> pageOf(@Nullable List<?> items, @Nullable Object config, Function<Object, String> ids, ToIntFunction<Object> carries,
                          boolean filterSent, boolean stopAfter) {
        return taken(items, config, ids, carries, true, filterSent && anySent(), stopAfter);
    }

    @Nullable
    private static List<?> taken(@Nullable List<?> items, @Nullable Object config, Function<Object, String> ids, ToIntFunction<Object> carries,
                                 boolean page, boolean sent, boolean stop) {
        try {
            if (items == null || items.isEmpty() || !viewsChat(config)) return items;
            List<?> kept = leftFrom(items, config, ids, carries, sent, stop);
            if (!kept.isEmpty()) {
                if (page && !viewerIn(SHOWN, config)) firstPage(kept, config, ids);
                markViewer(SHOWN, config, true);
            }
            return kept;
        } catch (Throwable failure) {
            Logger.printException(() -> "ChatReels page failure", failure);
            return items;
        }
    }

    private static void firstPage(List<?> page, @Nullable Object config, Function<Object, String> ids) {
        if (!Pref.swipeChatReels()) return;
        Tapped tapped = lastTapped;
        boolean shut = (tapped == null || tapped.asked < 0) && disappearing(config);
        Logger.printDebug(() -> firstPageLine(page, tapped, shut, ids));
    }

    static String firstPageLine(List<?> page, @Nullable Tapped tapped, boolean shut, Function<Object, String> ids) {
        int size = page.size();
        int asked = tapped == null ? -1 : tapped.asked;
        String route;
        if (asked >= 0) {
            route = "after asking for the chat's chain, which handed it " + asked + (asked == 1 ? " reel" : " reels");
        } else if (shut) {
            route = "without asking for the chat's chain (disappearing messages)";
        } else {
            route = "without asking for the chat's chain";
        }
        return "Chat reels: first page holds " + size + (size == 1 ? " reel" : " reels")
                + ", tapped " + tappedIn(page, tapped, ids) + " (" + route + ")";
    }

    public static void viewerAsked(@Nullable List<?> chain) {
        try {
            if (!Pref.swipeChatReels()) return;
            int size = chain == null ? 0 : chain.size();
            Tapped tapped = lastTapped;
            if (tapped != null) tapped.asked = size;
            Logger.printDebug(() -> "Chat reels: viewer asked for the chat's chain and was handed " + size
                    + (size == 1 ? " reel" : " reels"));
        } catch (Throwable failure) {
            Logger.printException(() -> "ChatReels viewerAsked failure", failure);
        }
    }

    private static boolean disappearing(@Nullable Object config) {
        if (config == null) return false;
        try {
            return disappearingChat(config);
        } catch (Throwable failure) {
            Logger.printException(() -> "ChatReels disappearing failure", failure);
            return false;
        }
    }

    public static boolean disappearingChat(Object config) { return false; }

    static String tappedIn(List<?> reels, @Nullable Tapped tapped, Function<Object, String> ids) {
        if (tapped == null) return "unknown (no tap noted)";
        if (tapped.pks.isEmpty()) return "unknown (no media id read)";
        try {
            for (int i = 0; i < reels.size(); i++) {
                Object reel = reels.get(i);
                String media = reel == null ? null : ids.apply(reel);
                if (media != null && !media.isEmpty() && tapped.pks.contains(pkOf(media))) return "at index " + i;
            }
            return "not in it";
        } catch (Throwable failure) {
            return "unknown (unreadable)";
        }
    }

    private static List<?> leftFrom(List<?> items, Object config, Function<Object, String> ids, ToIntFunction<Object> carries,
                                    boolean sent, boolean stop) {
        if (!sent && !stop) return items;
        boolean past = stop && hadChatsReel(config);
        boolean had = false;
        List<Object> kept = null;
        for (int i = 0; i < items.size(); i++) {
            Object item = items.get(i);
            boolean drop = false;
            if (sent && isSent(item == null ? null : ids.apply(item))) {
                drop = true;
            } else if (stop) {
                int carried = item == null ? 0 : carries.applyAsInt(item);
                if (carried != 0 && carried != 1) {
                    stop = false;
                } else if (carried == 1 || (item != null && remembersReel(ids.apply(item)))) {
                    past = true;
                    had = true;
                } else if (past) {
                    drop = true;
                }
            }
            if (!drop) {
                if (kept != null) kept.add(item);
                continue;
            }
            if (kept == null) kept = new ArrayList<>(items.subList(0, i));
        }
        if (had) markChatsReel(config, true);
        if (kept == null) return items;
        if (kept.isEmpty() && !viewerIn(SHOWN, config)) {
            Logger.printDebug(() -> "Chat reels: keeping page whole so viewer does not open empty");
            return items;
        }
        if (past && !pastLogged) {
            pastLogged = true;
            Logger.printDebug(() -> "Chat reels: cut suggested reels past the chat's own");
        }
        return kept;
    }

    public static int insertsReel(@Nullable Object item, @Nullable Object config) {
        return insertOf(item, config, ChatReels::mediaId, ChatReels::carriesMessage);
    }

    static int insertOf(@Nullable Object item, @Nullable Object config, Function<Object, String> ids, ToIntFunction<Object> carries) {
        if (item == null) return 1;
        List<?> kept = taken(Collections.singletonList(item), config, ids, carries, false, onlyReceived() && anySent(), stop());
        if (kept == null || !kept.isEmpty()) return 1;
        if (!insertLogged) {
            insertLogged = true;
            Logger.printDebug(() -> "Chat reels: dropped single inserted reel past chat");
        }
        return 0;
    }

    private static boolean anySent() {
        synchronized (SENT) {
            return !SENT.isEmpty();
        }
    }

    static boolean remembersReel(@Nullable String media) {
        if (media == null) return false;
        synchronized (CHATS) {
            ChatReplies chat = viewersChat(null);
            return chat != null && chat.reels.containsKey(media);
        }
    }

    static boolean hadChatsReel(@Nullable Object config) {
        return viewerIn(HAD_CHATS_REEL, config);
    }

    static void markChatsReel(@Nullable Object config, boolean had) {
        markViewer(HAD_CHATS_REEL, config, had);
    }

    private static boolean viewerIn(List<WeakReference<Object>> viewers, @Nullable Object config) {
        synchronized (viewers) {
            for (int i = viewers.size() - 1; i >= 0; i--) {
                Object held = viewers.get(i).get();
                if (held == null) viewers.remove(i);
                else if (held == config) return true;
            }
            return false;
        }
    }

    private static void markViewer(List<WeakReference<Object>> viewers, @Nullable Object config, boolean in) {
        if (config == null) return;
        synchronized (viewers) {
            for (int i = viewers.size() - 1; i >= 0; i--) {
                Object held = viewers.get(i).get();
                if (held == null || held == config) viewers.remove(i);
            }
            if (!in) return;
            viewers.add(new WeakReference<>(config));
            while (viewers.size() > VIEWERS_KEPT) viewers.remove(0);
        }
    }

    static void forgetViewers() {
        synchronized (HAD_CHATS_REEL) {
            HAD_CHATS_REEL.clear();
        }
        synchronized (SHOWN) {
            SHOWN.clear();
        }
        pastLogged = false;
        insertLogged = false;
    }

    public static int carriesMessage(Object item) { return -1; }

    static boolean isSent(@Nullable String media) {
        if (media == null || media.isEmpty()) return false;
        synchronized (SENT) {
            return SENT.containsKey(pkOf(media));
        }
    }

    static void forgetSent() {
        lastTapped = null;
        synchronized (SENT) {
            SENT.clear();
        }
        synchronized (LEFT_OUT) {
            LEFT_OUT.clear();
        }
    }

    static boolean isTapped(@Nullable String id) {
        if (id == null || id.isEmpty()) return false;
        Tapped last = lastTapped;
        if (last != null && id.equals(last.id)) return true;
        return noteNames(id);
    }

    private static boolean noteNames(String id) {
        Object tapped = opening;
        if (tapped == null) return false;
        try {
            for (Field field : tapped.getClass().getFields()) {
                if (field.getType() == String.class && !Modifier.isStatic(field.getModifiers()) && id.equals(field.get(tapped))) {
                    return true;
                }
            }
            return false;
        } catch (Throwable failure) {
            Logger.printException(() -> "ChatReels tapped note inspection failure", failure);
            return false;
        }
    }

    public static boolean sentByViewer(Object message) { return false; }
    @Nullable public static String senderId(Object message) { return null; }
    @Nullable public static String viewerId(Object wrapper) { return null; }
    @Nullable public static String itemId(Object message) { return null; }
    @Nullable public static String sharedMediaId(Object message) { return null; }
    @Nullable public static Object reel(Object wrapper) { return null; }
    @Nullable public static String mediaId(Object reel) { return null; }

    public static void collected(@Nullable Object info, @Nullable Object wrapper, @Nullable Object chat) {
        try {
            if (info == null || wrapper == null || chat == null || !chaining()) return;
            Object reel = reel(wrapper);
            if (reel != null) rememberReply(chat, mediaId(reel), messageOf(info), info);
        } catch (Throwable failure) {
            Logger.printException(() -> "ChatReels collected failure", failure);
        }
    }

    static void rememberReply(Object chat, @Nullable String media, @Nullable String message, Object info) {
        if (media == null || message == null || message.isEmpty()) return;
        synchronized (CHATS) {
            Map<String, Map<String, Object>> reels = chatOf(chat).reels;
            Map<String, Object> messages = reels.remove(media);
            if (messages == null) messages = new Kept<>(MESSAGES_KEPT);
            messages.remove(message);
            messages.put(message, info);
            reels.put(media, messages);
        }
    }

    private static ChatReplies chatOf(Object chat) {
        ChatReplies found = null;
        for (int i = CHATS.size() - 1; i >= 0; i--) {
            Object held = CHATS.get(i).chat.get();
            if (held != null && held != chat) continue;
            ChatReplies replies = CHATS.remove(i);
            if (held != null) found = replies;
        }
        if (found == null) found = new ChatReplies(chat);
        CHATS.add(found);
        while (CHATS.size() > CHATS_KEPT) CHATS.remove(0);
        return found;
    }

    @Nullable
    public static Object replyTo(@Nullable Object instagram, @Nullable Object config, @Nullable Object adapter, int position) {
        try {
            if (adapter == null || position < 0 || !replies(config)) return instagram;
            if (position >= count(adapter)) return instagram;
            Object own = ownReply(instagram, item(adapter, position));
            return own != null ? own : instagram;
        } catch (Throwable failure) {
            Logger.printException(() -> "ChatReels replyTo failure", failure);
            return instagram;
        }
    }

    @Nullable
    public static Object replyInfo(@Nullable Object instagram, @Nullable Object config, @Nullable Object item) {
        try {
            if (!replies(config)) return instagram;
            Object own = ownReply(instagram, item);
            return own != null ? own : instagram;
        } catch (Throwable failure) {
            Logger.printException(() -> "ChatReels replyInfo failure", failure);
            return instagram;
        }
    }

    static boolean replies(@Nullable Object config) {
        return viewsChat(config) && chaining();
    }

    static boolean chaining() {
        return instagramChains || (Pref.swipeChatReels() && !onACommentsViewer());
    }

    @Nullable
    private static Object ownReply(@Nullable Object instagram, @Nullable Object item) {
        if (item == null) return null;
        String quoted = instagram == null ? null : messageOf(instagram);
        String media = mediaId(item);
        Object remembered = reply(media, quoted);
        if (remembered != null || remembers(media, quoted)) return remembered;
        return carried(quoted, ownMessage(item), ChatReels::messageOf);
    }

    @Nullable
    static Object carried(@Nullable String quoted, @Nullable Object built, Function<Object, String> messages) {
        if (built == null) return null;
        String own = messages.apply(built);
        if (own == null || own.isEmpty() || own.equals(quoted)) return null;
        if (!carriedLogged) {
            carriedLogged = true;
            Logger.printDebug(() -> "Chat reels: reply bar uses the message carried by the swiped reel");
        }
        return built;
    }

    static boolean remembers(@Nullable String media, @Nullable String quoted) {
        if (media == null || quoted == null) return false;
        synchronized (CHATS) {
            ChatReplies chat = viewersChat(quoted);
            Map<String, Object> messages = chat == null ? null : chat.reels.get(media);
            return messages != null && messages.containsKey(quoted);
        }
    }

    @Nullable
    static Object reply(@Nullable String media, @Nullable String instagram) {
        if (media == null) return null;
        synchronized (CHATS) {
            ChatReplies chat = viewersChat(instagram);
            Map<String, Object> messages = chat == null ? null : chat.reels.get(media);
            if (messages == null || messages.isEmpty()) return null;
            if (instagram != null && messages.containsKey(instagram)) return null;
            Object last = null;
            for (Object info : messages.values()) last = info;
            return last;
        }
    }

    @Nullable
    private static ChatReplies viewersChat(@Nullable String instagram) {
        int tap = taps;
        if (instagram != null) {
            for (int i = CHATS.size() - 1; i >= 0; i--) {
                ChatReplies chat = CHATS.get(i);
                if (!chat.holds(instagram)) continue;
                viewerChat = chat;
                viewerTap = tap;
                return chat;
            }
        }
        ChatReplies named = viewerChat;
        if (named != null && viewerTap == tap && CHATS.contains(named)) return named;
        return CHATS.isEmpty() ? null : CHATS.get(CHATS.size() - 1);
    }

    @Nullable
    static Object viewersChat() {
        synchronized (CHATS) {
            ChatReplies chat = viewersChat(null);
            return chat == null ? null : chat.chat.get();
        }
    }

    static void forgetReplies() {
        synchronized (CHATS) {
            CHATS.clear();
            viewerChat = null;
            viewerTap = -1;
        }
    }

    private static final class ChatReplies {
        final WeakReference<Object> chat;
        final Map<String, Map<String, Object>> reels = new Kept<>(REPLIES_KEPT);

        ChatReplies(Object chat) {
            this.chat = new WeakReference<>(chat);
        }

        boolean holds(String message) {
            for (Map<String, Object> messages : reels.values()) {
                if (messages.containsKey(message)) return true;
            }
            return false;
        }
    }

    static void tapped() {
        taps++;
    }

    @Nullable public static Object ownMessage(Object item) { return null; }
    @Nullable public static String messageOf(Object info) { return null; }
    public static int count(Object adapter) { return 0; }
    @Nullable public static Object item(Object adapter, int position) { return null; }

    private static final class Kept<V> extends LinkedHashMap<String, V> {
        private final int limit;

        Kept(int limit) {
            this.limit = limit;
        }

        @Override protected boolean removeEldestEntry(Map.Entry<String, V> eldest) {
            return size() > limit;
        }
    }

    public static boolean stopCached(Object config) {
        return viewsChat(config) && stop();
    }

    public static boolean blendAfterChat(@Nullable Object source, @Nullable String thread) {
        try {
            if (!isChat(source, thread) || !Pref.swipeChatReels() || onACommentsViewer()) return false;
            return true;
        } catch (Throwable failure) {
            Logger.printException(() -> "ChatReels blendAfterChat failure", failure);
            return false;
        }
    }

    static boolean viewsChat(@Nullable Object config) {
        return ViewerChat.holdsChat(config, FAMILY);
    }

    static boolean isChat(@Nullable Object source, @Nullable String thread) {
        return ViewerChat.isChat(source, thread);
    }

    public static boolean refresh(Object config) {
        return !stopCached(config);
    }

    public static boolean placeholder(Object config, int ghost) {
        return ghost != 0 && !stopCached(config);
    }

    public static boolean open(@Nullable Object message, @Nullable View view) {
        try {
            if (message == null || Utils.getContext() == null) return true;
            long now = SystemClock.uptimeMillis();
            if (message.equals(opening) && now - openedAt < OPENING_MS) {
                return false;
            }
            opening = message;
            openedAt = now;
            tapped();
            ChatReelsNotice.opened(view);
            watch(message, view);
            return true;
        } catch (Throwable failure) {
            Logger.printException(() -> "ChatReels open guard failure", failure);
            return true;
        }
    }

    public static boolean mayOpen(@Nullable Object wrapper) {
        boolean open = mayOpen(wrapper, ChatReels::sharedProduct, ChatReels::shareLink, Pref.blockChatReels());
        opened(open ? wrapper : null, ChatReels::openedMessage);
        return open;
    }

    static void opened(@Nullable Object wrapper, Function<Object, Object> messages) {
        try {
            Tapped before = lastTapped;
            lastTapped = null;
            putBack(before);
            if (wrapper == null) return;
            Object message = messages.apply(wrapper);
            if (message == null) return;
            String id = itemId(message);
            List<String> pks = mediaPks(message, wrapper);
            if (!onlyReceived()) {
                lastTapped = new Tapped(id, pks, Collections.emptyList());
                return;
            }
            boolean sent = isViewers(message, wrapper);
            List<String> back = new ArrayList<>(2);
            for (String pk : pks) {
                boolean was;
                synchronized (SENT) {
                    was = SENT.remove(pk) != null;
                }
                if (was || sent) back.add(pk);
            }
            lastTapped = new Tapped(id, pks, back);
        } catch (Throwable failure) {
            Logger.printException(() -> "ChatReels opened message failure", failure);
        }
    }

    private static void putBack(@Nullable Tapped tapped) {
        if (tapped == null || tapped.back.isEmpty()) return;
        synchronized (SENT) {
            for (String pk : tapped.back) SENT.put(pk, Boolean.TRUE);
        }
    }

    private static List<String> mediaPks(Object message, Object wrapper) {
        List<String> pks = new ArrayList<>(2);
        try {
            addPk(pks, sharedMediaId(message));
            Object reel = reel(wrapper);
            addPk(pks, reel == null ? null : mediaId(reel));
        } catch (Throwable failure) {
            Logger.printException(() -> "ChatReels mediaPks failure", failure);
        }
        return pks;
    }

    private static void addPk(List<String> pks, @Nullable String media) {
        if (media == null || media.isEmpty()) return;
        String pk = pkOf(media);
        if (!pks.contains(pk)) pks.add(pk);
    }

    static final class Tapped {
        @Nullable final String id;
        final List<String> pks;
        final List<String> back;
        volatile int looks;
        volatile int asked = -1;

        Tapped(@Nullable String id, List<String> pks, List<String> back) {
            this.id = id;
            this.pks = pks;
            this.back = back;
        }
    }

    public static void chainLooked(@Nullable List<?> reels, @Nullable List<?> entries) {
        try {
            if (reels == null || entries == null || Utils.getContext() == null) return;
            Tapped tapped = lastTapped;
            int look = tapped == null ? 0 : ++tapped.looks;
            Logger.printDebug(() -> chainLine(reels, entries, tapped, look, ChatReels::chainMessage, ChatReels::mediaId));
        } catch (Throwable failure) {
            Logger.printException(() -> "ChatReels chainLooked failure", failure);
        }
    }

    static String chainLine(List<?> reels, List<?> entries, @Nullable Tapped tapped, int look,
                            Function<Object, Object> messages, Function<Object, String> ids) {
        try {
            int total = entries.size();
            int out = 0;
            boolean listed = false;
            String tappedId = tapped == null ? null : tapped.id;
            for (Object entry : entries) {
                Object message = entry == null ? null : messages.apply(entry);
                String id = message == null ? null : itemId(message);
                if (isLeftOut(id)) out++;
                if (id != null && id.equals(tappedId)) listed = true;
            }
            int given = reels.size();
            int others = Math.max(0, total - out - given);
            String where = tappedIn(reels, tapped, ids);
            return "Chat reels: chain lookup " + (tapped == null ? "no tap" : look + " since tap") + ": "
                    + total + " in list, " + out + " left out, " + given + " given, " + others + " others, tapped " + where
                    + (tapped == null ? "" : listed ? " (listed)" : " (not listed)");
        } catch (Throwable failure) {
            return "Chat reels: chain lookup (unreadable)";
        }
    }

    @Nullable public static Object chainMessage(Object entry) { return null; }
    @Nullable public static Object openedMessage(Object wrapper) { return null; }

    static boolean mayOpen(@Nullable Object wrapper, Function<Object, String> products, Function<Object, String> links,
                           boolean blockEnabled) {
        try {
            if (wrapper == null || !blockEnabled) return true;
            if (!isReel(products.apply(wrapper), links.apply(wrapper))) return true;
        } catch (Throwable failure) {
            Logger.printException(() -> "ChatReels mayOpen failure", failure);
            return true;
        }
        covered();
        if (Utils.getContext() != null) {
            Utils.showToastShort(uiText("piko_chat_reels_blocked_toast", "Reels from chats are off"));
        }
        return false;
    }

    static boolean isReel(@Nullable String product, @Nullable String link) {
        if (product != null) return REEL_PRODUCT.equals(product);
        if (link == null || link.isEmpty()) return false;
        List<String> path = Uri.parse(link).getPathSegments();
        if (path == null || path.isEmpty()) return false;
        String first = path.get(0);
        return "reel".equals(first) || "reels".equals(first);
    }

    @Nullable public static String sharedProduct(Object wrapper) { return null; }
    @Nullable public static String shareLink(Object wrapper) { return null; }

    private static String uiText(String key, String fallback) {
        String resolved = IgStr.str(key);
        return key.equals(resolved) ? fallback : resolved;
    }

    static void covered() {
        opening = null;
    }

    private static void watch(Object message, @Nullable View view) {
        watchActivities();
        if (view == null) return;
        Cover cover = new Cover(message, view);
        view.addOnAttachStateChangeListener(cover);
        view.getViewTreeObserver().addOnWindowFocusChangeListener(cover);
    }

    private static void watchActivities() {
        Context context = Utils.getContext();
        Context app = context == null ? null : context.getApplicationContext();
        if (app instanceof Application && app != watched) {
            ((Application) app).registerActivityLifecycleCallbacks(new Watcher());
            watched = (Application) app;
        }
    }

    private static final class Cover implements View.OnAttachStateChangeListener, ViewTreeObserver.OnWindowFocusChangeListener {
        private final Object message;
        private final View view;

        Cover(Object message, View view) {
            this.message = message;
            this.view = view;
        }

        @Override public void onWindowFocusChanged(boolean hasFocus) {
            if (!hasFocus) done();
        }

        @Override public void onViewDetachedFromWindow(@NonNull View v) {
            done();
        }

        @Override public void onViewAttachedToWindow(@NonNull View v) {
        }

        private void done() {
            try {
                if (opening == message) covered();
                view.removeOnAttachStateChangeListener(this);
                ViewTreeObserver observer = view.getViewTreeObserver();
                if (observer.isAlive()) observer.removeOnWindowFocusChangeListener(this);
            } catch (Throwable failure) {
                Logger.printException(() -> "ChatReels cover cleanup failure", failure);
            }
        }
    }

    private static final class Watcher implements Application.ActivityLifecycleCallbacks {
        @Override public void onActivityPaused(@NonNull Activity activity) {
            covered();
        }

        @Override public void onActivityResumed(@NonNull Activity activity) {
            top = new WeakReference<>(activity);
        }

        @Override public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle state) {
            try {
                top = new WeakReference<>(activity);
                if (!commentPending()) return;
                commentAt = NO_COMMENT;
                commentViewer = new WeakReference<>(activity);
                Logger.printDebug(() -> "Chat reels: shared comment viewer opened without chaining chat reels");
            } catch (Throwable failure) {
                Logger.printException(() -> "ChatReels activity watcher failure", failure);
            }
        }

        @Override public void onActivityDestroyed(@NonNull Activity activity) {
            WeakReference<Activity> viewer = commentViewer;
            if (viewer != null && viewer.get() == activity) commentViewer = null;
            WeakReference<Activity> onTop = top;
            if (onTop != null && onTop.get() == activity) top = null;
        }

        @Override public void onActivityStarted(@NonNull Activity activity) { }
        @Override public void onActivityStopped(@NonNull Activity activity) { }
        @Override public void onActivitySaveInstanceState(@NonNull Activity activity, @NonNull Bundle state) { }
    }
}
