/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.view.View;

import androidx.annotation.Nullable;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import app.hushtelegram.extension.shared.diagnostics.HookStatus;

/**
 * Which pictures wait while Ultra lite mode is on: profile photos, whatever belongs to a message
 * (its photo, a video's cover, a link's picture, a sticker) and the custom emoji in text and next
 * to names. Everything else loads as always, the sticker and emoji panels, sticker packs, stories
 * someone opened and wallpapers among them, and so does any picture already on this phone.
 *
 * <p>Telegram marks the place of a photo or video that was tapped, and that one loads. The photo
 * viewer and the preview of a long press open in a window of their own, so whatever is in one loads
 * too.
 */
final class UltraLitePictures {
    private UltraLitePictures() {}

    /**
     * What AnimatedEmojiDrawable puts in front of its key for an emoji inside a message made of
     * only a few, for the one next to a name, and for a topic's icon. One in running text has nothing in front.
     */
    static final Set<String> IN_TEXT = Collections.unmodifiableSet(new HashSet<>(Arrays.asList("1_", "7_", "10_", "11_")));
    /** FileLoader's folders where ImageLoader looks for a picture: the cache, photos, videos and files. */
    private static final int[] FOLDERS = {4, 0, 2, 3};
    private static final int CACHE = 4;
    /** When to look whether a file someone opened elsewhere has come. */
    static final long[] LOOKS_MS = {1_000, 3_000, 10_000};

    /** The places that kept their placeholder and the file each asked for, no longer than the screen keeps them. */
    private static final Map<Object, String> HELD = Collections.synchronizedMap(new WeakHashMap<>());
    @Nullable private static volatile Host host;

    /** Telegram's names, looked up once. */
    private static final class Host {
        final Class<?> message;
        final Class<?> user;
        final Class<?> chat;
        final Class<?> document;
        final Field tapped;
        final Field subject;
        final Field view;
        final Field attached;
        final Field prefix;
        final Field path;
        final Field size;
        final Field peer;
        final Method folder;
        final Method loader;
        final Method load;

        Host(ClassLoader from) throws ReflectiveOperationException {
            Class<?> receiver = Class.forName("org.telegram.messenger.ImageReceiver", true, from);
            Class<?> location = Class.forName("org.telegram.messenger.ImageLocation", true, from);
            Class<?> images = Class.forName("org.telegram.messenger.ImageLoader", true, from);
            message = Class.forName("org.telegram.messenger.MessageObject", true, from);
            user = Class.forName("org.telegram.tgnet.TLRPC$User", true, from);
            chat = Class.forName("org.telegram.tgnet.TLRPC$Chat", true, from);
            document = Class.forName("org.telegram.tgnet.TLRPC$Document", true, from);
            tapped = of(receiver, "forceLoding");
            subject = of(receiver, "currentParentObject");
            view = of(receiver, "parentView");
            attached = of(receiver, "attachedToWindow");
            prefix = of(receiver, "uniqKeyPrefix");
            path = of(location, "path");
            size = of(location, "photoSize");
            peer = of(location, "photoPeer");
            folder = HostNames.method(Class.forName("org.telegram.messenger.FileLoader", true, from), "getDirectory", int.class);
            loader = HostNames.method(images, "getInstance");
            load = HostNames.method(images, "loadImageForImageReceiver", receiver, List.class);
        }

        private static Field of(Class<?> type, String name) throws NoSuchFieldException {
            Field field = HostNames.declaredField(type, name);
            field.setAccessible(true);
            return field;
        }
    }

    private static Host host(Object receiver) throws ReflectiveOperationException {
        Host known = host;
        if (known == null) host = known = new Host(receiver.getClass().getClassLoader());
        return known;
    }

    /** Whether [receiver] keeps its placeholder instead of loading [url]. */
    static boolean waits(@Nullable Object receiver, @Nullable String key, @Nullable String url, @Nullable Object location)
            throws ReflectiveOperationException {
        if (receiver == null || key == null || url == null || location == null) return false;
        Host host = host(receiver);
        String path = (String) host.path.get(location);
        // A file on the phone, a picture that came inside the message, or one made from a video already here.
        if (path != null && !path.startsWith("http") || inline(host.size.get(location)) || key.startsWith("q_")) return false;
        boolean tapped = host.tapped.getBoolean(receiver);
        if (tapped) HELD.remove(receiver);
        if (tapped || !waiting(host, receiver, location) || ownWindow((View) host.view.get(receiver))) {
            // Someone opened it, here or in a sticker pack, so the places that kept a placeholder get it too.
            if (HELD.containsValue(url)) look(host, url, 0);
            return false;
        }
        if (onPhone(host, url)) return false;
        HELD.put(receiver, url);
        return true;
    }

    /** Whether this is one of the pictures that wait. */
    private static boolean waiting(Host host, Object receiver, Object location) throws IllegalAccessException {
        if (host.peer.get(location) != null) return true;
        Object subject = host.subject.get(receiver);
        if (host.message.isInstance(subject) || host.user.isInstance(subject) || host.chat.isInstance(subject)) return true;
        if (!host.document.isInstance(subject)) return false;
        Object prefix = host.prefix.get(receiver);
        return prefix == null || IN_TEXT.contains(prefix.toString());
    }

    /** A blurred preview or an outline, which Telegram sends inside the message. */
    private static boolean inline(@Nullable Object size) {
        if (size == null) return false;
        String type = size.getClass().getName();
        return type.endsWith("TL_photoStrippedSize") || type.endsWith("TL_photoPathSize");
    }

    private static boolean onPhone(Host host, String url) throws ReflectiveOperationException {
        for (int each : FOLDERS) {
            File folder = (File) host.folder.invoke(null, each);
            if (folder != null && (new File(folder, url).exists() || each == CACHE && new File(folder, url + ".enc").exists())) return true;
        }
        return false;
    }

    /**
     * Whether [view] is in a window Telegram put up for one thing, like the photo viewer's. Screens,
     * sheets and dialogs sit in one of Android's own, whose top view is a DecorView.
     */
    static boolean ownWindow(@Nullable View view) {
        if (view == null) return false;
        View top = view.getRootView();
        return top.getParent() != null && !top.getClass().getName().endsWith("DecorView");
    }

    /** Looks for [url] a few times while it downloads, and gives it to the places waiting for it. */
    private static void look(Host host, String url, int tries) {
        if (tries == LOOKS_MS.length) return;
        UltraLite.later.in(LOOKS_MS[tries], () -> {
            try {
                if (!onPhone(host, url)) look(host, url, tries + 1);
                else load(host, url);
            } catch (Throwable failure) {
                HookStatus.threw(UltraLite.FAMILY, "picture opened elsewhere", failure);
            }
        });
    }

    /** The mode went off: every place still on screen loads what it wanted. */
    static void release() {
        Host known = host;
        if (known == null) return;
        try {
            load(known, null);
        } catch (Throwable failure) {
            HookStatus.threw(UltraLite.FAMILY, "picture release", failure);
        }
    }

    /** Asks ImageLoader again for the places waiting for [url], or for all of them. */
    private static void load(Host host, @Nullable String url) throws ReflectiveOperationException {
        List<Object> places = new ArrayList<>();
        synchronized (HELD) {
            for (Map.Entry<Object, String> each : HELD.entrySet()) {
                if (url == null || url.equals(each.getValue())) places.add(each.getKey());
            }
            HELD.keySet().removeAll(places);
        }
        Object loader = host.loader.invoke(null);
        for (Object place : places) {
            // One that has left the screen asks by itself when it's back.
            if (place != null && host.attached.getBoolean(place)) host.load.invoke(loader, place, null);
        }
    }

    static void reset() {
        HELD.clear();
        host = null;
    }
}
