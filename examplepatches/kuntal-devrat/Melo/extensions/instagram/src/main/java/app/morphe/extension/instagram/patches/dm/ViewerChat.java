/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Ported for Melo. See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */
package app.morphe.extension.instagram.patches.dm;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Function;

import app.morphe.extension.shared.Logger;

/**
 * Tells whether a Reels viewer was opened from a DM chat, read off its {@code ClipsViewerConfig}.
 *
 * <p>Only a tap on a reel in a chat passes the chat thread in {@code ClipsViewerConfig}. Until
 * Instagram loads a chat's Blend that tap opens the viewer with source {@code DIRECT}; once loaded
 * it opens with source {@code BLEND}, still carrying the chat id.
 */
@SuppressWarnings("unused")
public final class ViewerChat {
    static final String CHAT_SOURCE = "DIRECT";
    static final String BLEND_SOURCE = "BLEND";
    static final int MAX_CHAT_MODULES = 32;

    private static volatile Function<Object, Object> sources = ViewerChat::viewerSource;
    private static volatile Function<Object, String> threads = ViewerChat::chatThread;
    private static final List<WeakReference<String>> CHAT_MODULES = new ArrayList<>();

    private ViewerChat() {
    }

    public static void moduleBuilt(@Nullable String module, @Nullable Object config) {
        if (module == null || config == null) return;
        try {
            if (!holdsChat(config, "Reel filters")) return;
            synchronized (CHAT_MODULES) {
                for (Iterator<WeakReference<String>> kept = CHAT_MODULES.iterator(); kept.hasNext(); ) {
                    String held = kept.next().get();
                    if (held == null) kept.remove();
                    else if (held == module) return;
                }
                if (CHAT_MODULES.size() >= MAX_CHAT_MODULES) CHAT_MODULES.remove(0);
                CHAT_MODULES.add(new WeakReference<>(module));
            }
            Logger.printDebug(() -> "Reels viewer from a chat: keeping chat viewer module");
        } catch (Throwable failure) {
            Logger.printException(() -> "ViewerChat moduleBuilt failure", failure);
        }
    }

    public static boolean fromChat(@Nullable String module) {
        if (module == null) return false;
        synchronized (CHAT_MODULES) {
            for (WeakReference<String> kept : CHAT_MODULES) {
                if (kept.get() == module) return true;
            }
        }
        return false;
    }

    static void forgetChatModules() {
        synchronized (CHAT_MODULES) {
            CHAT_MODULES.clear();
        }
    }

    public static boolean holdsChat(@Nullable Object config, String family) {
        if (config == null) return false;
        try {
            return isChat(sources.apply(config), threads.apply(config));
        } catch (Throwable failure) {
            Logger.printException(() -> family + " chat viewer check failure", failure);
            return false;
        }
    }

    @Nullable
    public static Object sourceOf(@Nullable Object config, String family) {
        if (config == null) return null;
        try {
            return sources.apply(config);
        } catch (Throwable failure) {
            Logger.printException(() -> family + " viewer source check failure", failure);
            return null;
        }
    }

    public static boolean isChat(@Nullable Object source, @Nullable String thread) {
        return thread != null && !thread.isEmpty() && (named(source, CHAT_SOURCE) || named(source, BLEND_SOURCE));
    }

    static boolean named(@Nullable Object source, String name) {
        return source instanceof Enum && name.equals(((Enum<?>) source).name());
    }

    /** Stub rewritten by ViewerChatPatch. */
    @Nullable
    public static Object viewerSource(Object config) {
        return null;
    }

    /** Stub rewritten by ViewerChatPatch. */
    @Nullable
    public static String chatThread(Object config) {
        return null;
    }

    static void readConfigsWith(@Nullable Function<Object, Object> sources, @Nullable Function<Object, String> threads) {
        ViewerChat.sources = sources == null ? ViewerChat::viewerSource : sources;
        ViewerChat.threads = threads == null ? ViewerChat::chatThread : threads;
    }
}
