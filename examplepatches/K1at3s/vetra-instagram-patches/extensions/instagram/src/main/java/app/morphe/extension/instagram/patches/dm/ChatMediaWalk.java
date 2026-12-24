/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Ported for Melo. See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */
package app.morphe.extension.instagram.patches.dm;

import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.WeakHashMap;

import app.morphe.extension.instagram.utils.Pref;
import app.morphe.extension.shared.Logger;

/**
 * Swipe through a chat's photos, videos, and shared posts in thread order when tapping media in a
 * DM thread.
 */
@SuppressWarnings("unused")
public final class ChatMediaWalk {
    private ChatMediaWalk() {
    }

    private static final String PLAIN = "MEDIA";
    private static final String SHARE = "MEDIA_SHARE";
    private static final String XMA_SHARE = "XMA_MEDIA_SHARE";
    private static final String VERTICAL = "VERTICAL";
    private static final String HORIZONTAL = "HORIZONTAL";

    static final int VIDEO = 2;
    static final int ALBUM = 8;

    interface Messages {
        @Nullable List<?> thread(Object key);

        @Nullable String kind(Object message);

        long time(Object message);

        boolean expiring(Object message);

        @Nullable Object plainPage(Object message);

        @Nullable Object sharedPage(Object message);

        @Nullable String id(Object page);

        int type(Object page);
    }

    private static final class Live implements Messages {
        private final Object session;
        private final Object factory;

        Live(Object viewer) {
            this(session(viewer), factory(viewer));
        }

        Live(Object session, Object factory) {
            this.session = session;
            this.factory = factory;
        }

        @Override @Nullable public List<?> thread(Object key) {
            return messages(session, key);
        }

        @Override @Nullable public String kind(Object message) {
            return ChatMediaWalk.kind(message);
        }

        @Override public long time(Object message) {
            return ChatMediaWalk.time(message);
        }

        @Override public boolean expiring(Object message) {
            return ChatMediaWalk.expiring(message);
        }

        @Override @Nullable public Object plainPage(Object message) {
            Object read = plainItem(factory, message);
            if (read == null) {
                Logger.printDebug(() -> "Chat media walk: Instagram's reader found no plain photo or video");
                return null;
            }
            Object media = itemMedia(read);
            Object page = media == null ? null : sharedItem(factory, message, media);
            return page != null ? page : read;
        }

        @Override @Nullable public Object sharedPage(Object message) {
            Object media = legacyMedia(message);
            if (media == null) {
                Object attachment = attachment(message);
                if (attachment == null || previewId(attachment) <= 0L || preview(attachment) == null) {
                    Logger.printDebug(() -> "Chat media walk: a shared post with no preview, attachment " + (attachment != null));
                    return null;
                }
                media = previewMediaFromMessage(session, message);
                if (media == null) media = previewMedia(session, attachment);
            }
            if (media == null) {
                Logger.printDebug(() -> "Chat media walk: no media made from a shared post's attachment");
                return null;
            }
            Object page = sharedItem(factory, message, media);
            if (page == null) Logger.printDebug(() -> "Chat media walk: no page for a shared post's media");
            return page;
        }

        @Override @Nullable public String id(Object page) {
            return itemId(page);
        }

        @Override public int type(Object page) {
            Object media = itemMedia(page);
            return media == null ? 0 : mediaType(media);
        }
    }

    interface Taps {
        @Nullable Object key(Object delegate);

        @Nullable Object message(Object delegate, Object key, Object identifier);

        @Nullable Messages chat(Object delegate, View view);

        void show(Object delegate, Object rect, View view, Object page);
    }

    private static final class LiveTaps implements Taps {
        @Override @Nullable public Object key(Object delegate) {
            return tapKey(delegate);
        }

        @Override @Nullable public Object message(Object delegate, Object key, Object identifier) {
            Object session = tapSession(delegate);
            String id = messageId(identifier);
            return session == null || id == null ? null : lookup(session, key, id);
        }

        @Override @Nullable public Messages chat(Object delegate, View view) {
            Object session = tapSession(delegate);
            Object factory = session == null ? null : maker(view.getContext(), session);
            return factory == null ? null : new Live(session, factory);
        }

        @Override public void show(Object delegate, Object rect, View view, Object page) {
            showPage(delegate, rect, view, page);
        }
    }

    private static final Taps LIVE_TAPS = new LiveTaps();

    @Nullable static Messages chatForTests;
    @Nullable static Taps tapsForTests;

    private static boolean tapping;
    private static boolean reached;
    @Nullable private static List<Object> ready;
    private static boolean opening;
    private static int start;
    @Nullable private static WeakReference<View> walking;
    private static final Map<Object, Boolean> turned = new WeakHashMap<>();

    @Nullable
    public static List<?> open(@Nullable Object viewer, @Nullable Object key, @Nullable List<?> tapped, int index) {
        opening = false;
        try {
            if (tapping) reached = true;
            if (viewer == null || key == null || tapped == null || tapped.size() != 1 || index != 0) {
                return tapped;
            }
            if (!Pref.swipeChatMedia()) return tapped;
            Object page = tapped.get(0);
            if (page == null) return tapped;
            Messages chat = chatForTests != null ? chatForTests : new Live(viewer);
            List<Object> pages = readyFor(chat, page);
            if (pages == null) pages = pages(chat, key, page);
            if (pages == null) return tapped;
            opening = true;
            return pages;
        } catch (Throwable failure) {
            Logger.printException(() -> "ChatMediaWalk open failure", failure);
            return tapped;
        }
    }

    @Nullable
    private static List<Object> readyFor(Messages chat, Object tapped) {
        List<Object> pages = ready;
        ready = null;
        if (pages == null || start < 0 || start >= pages.size()) return null;
        String id = chat.id(tapped);
        if (id == null || !id.equals(chat.id(pages.get(start)))) return null;
        pages.set(start, tapped);
        return pages;
    }

    public static int tap(@Nullable Object delegate, @Nullable Object rect, @Nullable View view, @Nullable Object identifier) {
        reached = false;
        try {
            if (delegate == null || rect == null || view == null || identifier == null) return 0;
            if (!Pref.swipeChatMedia()) return 0;
            Taps taps = tapsForTests != null ? tapsForTests : LIVE_TAPS;
            Object key = taps.key(delegate);
            Object message = key == null ? null : taps.message(delegate, key, identifier);
            Messages chat = message == null ? null : chatForTests != null ? chatForTests : taps.chat(delegate, view);
            if (chat == null) return 0;
            String kind = chat.kind(message);
            if (!(SHARE.equals(kind) || XMA_SHARE.equals(kind)) || chat.expiring(message)) {
                return 0;
            }
            Object page = chat.sharedPage(message);
            int type = page == null ? 0 : chat.type(page);
            if (page == null || type == ALBUM || (type == VIDEO && Pref.swipeChatReels())) {
                return 0;
            }
            List<Object> pages = pages(chat, key, page);
            if (pages == null) return 0;
            ready = pages;
            tapping = true;
            taps.show(delegate, rect, view, page);
            return reached ? 1 : 0;
        } catch (Throwable failure) {
            Logger.printException(() -> "ChatMediaWalk tap failure", failure);
            return reached ? 1 : 0;
        } finally {
            tapping = false;
            ready = null;
        }
    }

    public static int startIndex() {
        return start;
    }

    @Nullable
    static List<Object> pages(Messages chat, Object key, Object tapped) {
        String tappedId = chat.id(tapped);
        List<?> thread = tappedId == null ? null : chat.thread(key);
        if (thread == null) return null;
        List<Object> pictures = new ArrayList<>();
        for (Object message : thread) {
            if (message != null && isPicture(chat, message)) pictures.add(message);
        }
        Collections.sort(pictures, (one, other) -> Long.compare(chat.time(one), chat.time(other)));
        List<Object> pages = new ArrayList<>(pictures.size());
        int slot = -1;
        for (Object message : pictures) {
            Object page = page(chat, message);
            if (page == null) continue;
            if (slot < 0 && tappedId.equals(chat.id(page))) {
                slot = pages.size();
                page = tapped;
            }
            pages.add(page);
        }
        int found = slot;
        Logger.printDebug(() -> "Chat media walk: " + thread.size() + " messages, " + kinds(chat, thread) + ", "
                + pictures.size() + " with pictures, " + pages.size() + " pages, tapped slot " + found);
        if (slot < 0 || pages.size() < 2) return null;
        start = slot;
        return pages;
    }

    private static Map<String, Integer> kinds(Messages chat, List<?> thread) {
        Map<String, Integer> kinds = new TreeMap<>();
        for (Object message : thread) {
            String kind = message == null ? null : chat.kind(message);
            String name = kind == null ? "unknown" : kind;
            Integer seen = kinds.get(name);
            kinds.put(name, seen == null ? 1 : seen + 1);
        }
        return kinds;
    }

    private static boolean isPicture(Messages chat, Object message) {
        String kind = chat.kind(message);
        return (PLAIN.equals(kind) || SHARE.equals(kind) || XMA_SHARE.equals(kind)) && !chat.expiring(message);
    }

    @Nullable
    private static Object page(Messages chat, Object message) {
        try {
            if (!PLAIN.equals(chat.kind(message))) return chat.sharedPage(message);
            Object page = chat.plainPage(message);
            return page != null ? page : chat.sharedPage(message);
        } catch (Throwable failure) {
            Logger.printException(() -> "ChatMediaWalk page failure", failure);
            return null;
        }
    }

    public static void pager(@Nullable Object pager) {
        boolean walk = opening;
        opening = false;
        walking = null;
        try {
            if (pager == null) return;
            if (walk && !turned.containsKey(pager)) {
                turn(pager, VERTICAL);
                turned.put(pager, Boolean.TRUE);
            } else if (!walk && turned.containsKey(pager)) {
                turned.remove(pager);
                turn(pager, HORIZONTAL);
            }
            if (walk) forward(pager);
            if (walk && pager instanceof View) walking = new WeakReference<>((View) pager);
        } catch (Throwable failure) {
            Logger.printException(() -> "ChatMediaWalk pager failure", failure);
        }
    }

    private static void turn(Object pager, String direction) {
        scroll(pager, direction);
        if (!(pager instanceof ViewGroup)) return;
        ViewGroup pages = (ViewGroup) pager;
        for (int child = 0; child < pages.getChildCount(); child++) {
            if (VERTICAL.equals(direction)) pages.getChildAt(child).setTranslationX(0f);
            else pages.getChildAt(child).setTranslationY(0f);
        }
    }

    public static int holdDismiss() {
        try {
            WeakReference<View> current = walking;
            View pager = current == null ? null : current.get();
            return pager != null && pager.isShown() && Pref.swipeChatMedia() ? 1 : 0;
        } catch (Throwable failure) {
            Logger.printException(() -> "ChatMediaWalk holdDismiss failure", failure);
            return 0;
        }
    }

    @Nullable public static Object session(Object viewer) { return null; }
    @Nullable public static Object factory(Object viewer) { return null; }
    @Nullable public static List<?> messages(Object session, Object key) { return null; }
    @Nullable public static String kind(Object message) { return null; }
    public static long time(Object message) { return 0L; }
    public static boolean expiring(Object message) { return false; }
    @Nullable public static Object plainItem(Object factory, Object message) { return null; }
    @Nullable public static Object legacyMedia(Object message) { return null; }
    @Nullable public static Object attachment(Object message) { return null; }
    public static long previewId(Object attachment) { return 0L; }
    @Nullable public static Object preview(Object attachment) { return null; }
    @Nullable public static Object previewMedia(Object session, Object attachment) { return null; }
    @Nullable public static Object previewMediaFromMessage(Object session, Object message) { return null; }
    @Nullable public static Object sharedItem(Object factory, Object message, Object media) { return null; }
    @Nullable public static Object itemMedia(Object item) { return null; }
    @Nullable public static String itemId(Object item) { return null; }
    public static void scroll(Object pager, String direction) { }
    public static void forward(Object pager) { }
    public static int mediaType(Object media) {
        Integer type = app.morphe.extension.instagram.patches.reels.ReelOriginMedia.mediaType(media);
        return type != null ? type : 0;
    }
    @Nullable public static Object tapSession(Object delegate) { return null; }
    @Nullable public static Object tapKey(Object delegate) { return null; }
    @Nullable public static Object maker(Object context, Object session) { return null; }
    @Nullable public static Object lookup(Object session, Object key, String id) { return null; }
    @Nullable public static String messageId(Object identifier) { return null; }
    public static void showPage(Object delegate, Object rect, View view, Object page) { }
}
