/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import android.content.Context;

import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.shared.ZaloReflectCache;

/**
 * Shared coordinator for Zaxor items appended to Zalo's message long-press context menu
 * ({@code MessageContextMenuView}). Lets Inline Translator, Voice Note Saver, Local Message
 * Bookmarks, and Sticker/GIF Saver coexist cleanly on one shared hook.
 */
public final class MessageMenuRegistry {
    private static final String TAG = "MessageMenuRegistry";

    public interface Contributor {
        /** Appends zero or more menu items created via {@link #createItem} into {@code items}. */
        void appendItems(List<Object> items, Object menuView, Context context, Object message, Object chatSession);

        /** Handles a click on {@code itemId}; returns true when consumed. */
        boolean handleClick(int itemId, Object menuView, Context context, Object message, Object chatSession);
    }

    private static final CopyOnWriteArrayList<Contributor> CONTRIBUTORS = new CopyOnWriteArrayList<>();
    private static final int MAX_SCOPED_MENUS = 32;
    private static final WeakHashMap<Object, TapScope> SCOPED_MENUS = new WeakHashMap<>();
    private static volatile boolean defaultsRegistered;

    static final class TapScope {
        private final WeakReference<Object> message;
        private final WeakReference<Object> session;
        private final String account;

        TapScope(Object message, Object session, String account) {
            this.message = new WeakReference<>(message);
            this.session = new WeakReference<>(session);
            this.account = account;
        }

        boolean matches(Object candidate, Object chatSession, String activeAccount) {
            return mismatch(candidate, chatSession, activeAccount) == null;
        }

        /** Names the failed check only, never the message or account. */
        String mismatch(Object candidate, Object chatSession, String activeAccount) {
            if (candidate == null || candidate != message.get()) return "message";
            if (!sameChat(session.get(), chatSession)) return "session";
            return knownAccount(account) && account.equals(activeAccount) ? null : "account";
        }

        // The host builds the menu with one session object and stores a newer one on the view.
        private static boolean sameChat(Object built, Object current) {
            if (built == null || current == null) return false;
            if (built == current) return true;
            String id = extractSessionConvId(built);
            return !id.isEmpty() && id.equals(extractSessionConvId(current));
        }
    }

    private static boolean knownAccount(String account) {
        return account != null && !account.trim().isEmpty() && !"0".equals(account.trim());
    }

    private MessageMenuRegistry() { }

    /** Baked by {@code MessageMenuHook}: menu item class name (e.g. "hb6"). */
    public static String bakedItemClass() {
        return "hb6";
    }

    /** Baked by {@code MessageMenuHook}: message text String field name on Lh04. */
    public static String bakedTextField() {
        return "f";
    }

    /** Baked by {@code MessageMenuHook}: local media path method name on Lh04 taking Boolean. */
    public static String bakedLocalPathMethod() {
        return "S0";
    }

    /** Baked to {@code true} by {@code InlineMessageTranslatorPatch}. */
    public static boolean isTranslatorPatchApplied() {
        return false;
    }

    /** Baked to {@code true} by {@code VoiceNoteToolsPatch}. */
    public static boolean isVoiceNotePatchApplied() {
        return false;
    }

    /** Baked by the DSP selection, independent of the optional diagnostic manifest. */
    public static boolean isVoiceDspPatchApplied() {
        return false;
    }

    /** Baked to {@code true} by {@code MessageBookmarksPatch}. */
    public static boolean isBookmarksPatchApplied() {
        return false;
    }

    /** Baked to {@code true} by {@code SaveStickerPatch}. */
    public static boolean isSaveStickerPatchApplied() {
        return false;
    }

    /** Baked to {@code true} by {@code MediaInfoPatch}. */
    public static boolean isMediaInfoPatchApplied() {
        return false;
    }

    /** Baked to {@code true} by {@code ImageOcrPatch}. */
    public static boolean isImageOcrPatchApplied() {
        return false;
    }

    public static void register(Contributor contributor) {
        if (contributor != null && !CONTRIBUTORS.contains(contributor)) {
            CONTRIBUTORS.add(contributor);
        }
    }

    /** Hooked right before return of {@code MessageContextMenuView.x6(Lh04;, Ldy3;, Z)}. */
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public static List appendAll(List nativeItems, Object menuView, Object message, Object chatSession) {
        final boolean scoped = isScopedDispatcherApplied();
        if (scoped && menuView != null) {
            synchronized (SCOPED_MENUS) {
                SCOPED_MENUS.remove(menuView);
            }
        }
        if (nativeItems == null || menuView == null || message == null) return nativeItems;
        try {
            ensureDefaultsRegistered();
            if (CONTRIBUTORS.isEmpty()) return nativeItems;
            Context context = extractContext(menuView);
            if (context == null) return nativeItems;
            String account = scoped ? ZaloEnv.currentAccount(Patch.CORE) : null;
            if (scoped && (chatSession == null || !knownAccount(account))) return nativeItems;
            ArrayList<Object> mutable = new ArrayList<>(nativeItems);
            int before = mutable.size();
            for (Contributor contributor : CONTRIBUTORS) {
                try {
                    contributor.appendItems(mutable, menuView, context, message, chatSession);
                } catch (Throwable failure) {
                    ZaxorLog.swallowedOnce(Patch.CORE, TAG, "message menu contributor append failed", failure);
                }
            }
            if (mutable.size() == before) return nativeItems;
            if (scoped) {
                if (!account.equals(ZaloEnv.currentAccount(Patch.CORE))) return nativeItems;
                synchronized (SCOPED_MENUS) {
                    if (SCOPED_MENUS.size() >= MAX_SCOPED_MENUS) return nativeItems;
                    SCOPED_MENUS.put(menuView, new TapScope(message, chatSession, account));
                }
            }
            return mutable;
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CORE, TAG, "appendAll failed", failure);
            return nativeItems;
        }
    }

    /** Resolved by the patch from the menu builder's session parameter type. */
    public static String bakedSessionField() {
        return "";
    }

    /** Baked only for a dispatcher with an independently resolved session field. */
    public static boolean isScopedDispatcherApplied() {
        return false;
    }

    public static boolean onMenuTap(Object menuView, int itemId, Object message) {
        if (menuView == null || (itemId >>> 16) != 0x5A58) return false;
        final boolean scoped = isScopedDispatcherApplied();
        if (!scoped && message == null) return false;
        Object session = null;
        try {
            session = findField(menuView.getClass(), bakedSessionField()).get(menuView);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // The message itself can supply the conversation ID.
        }
        if (scoped) {
            TapScope scope;
            synchronized (SCOPED_MENUS) {
                scope = SCOPED_MENUS.remove(menuView);
            }
            // Consume our IDs only; a stale item must never reach native action dispatch.
            String stale = scope == null ? "no scope"
                : scope.mismatch(message, session, ZaloEnv.currentAccount(Patch.CORE));
            if (stale != null) {
                ZaxorLog.swallowedOnce(Patch.CORE, TAG, "menu tap dropped: " + stale,
                    new IllegalStateException(stale));
                return true;
            }
        }
        return handleClick(menuView, itemId, message, session) || scoped;
    }

    /** The native callback owns menu dismissal for both built-in and contributed items. */
    public static boolean handleClick(Object menuView, int itemId, Object message, Object chatSession) {
        if (menuView == null) return false;
        try {
            ensureDefaultsRegistered();
            if (CONTRIBUTORS.isEmpty()) return false;
            Context context = extractContext(menuView);
            if (context == null) context = ZaloEnv.topActivity(null);
            if (context == null) context = ZaloEnv.appContext(Patch.CORE);
            for (Contributor contributor : CONTRIBUTORS) {
                try {
                    if (contributor.handleClick(itemId, menuView, context, message, chatSession)) {
                        return true;
                    }
                } catch (Throwable failure) {
                    ZaxorLog.swallowedOnce(Patch.CORE, TAG, "message menu contributor click failed", failure);
                }
            }
            return false;
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CORE, TAG, "handleClick failed", failure);
            return false;
        }
    }

    /** Constructs a native Zalo message context menu item ({@code Lhb6;(int id, String title, int iconRes)}). */
    public static Object createItem(Object menuView, int itemId, String title, int iconResId) throws Exception {
        ClassLoader cl = menuView.getClass().getClassLoader();
        Class<?> itemCls = ZaloReflectCache.findClass(cl, bakedItemClass());
        Constructor<?> ctor = ZaloReflectCache.findConstructor(itemCls, int.class, String.class, int.class);
        if (ctor == null) {
            throw new NoSuchMethodException(bakedItemClass() + ".<init>(int, String, int)");
        }
        return ctor.newInstance(itemId, title, iconResId);
    }

    public static int resolveDrawableId(Context context, String... names) {
        if (context == null || names == null) return 0;
        String pkg = context.getPackageName();
        for (String name : names) {
            int id = context.getResources().getIdentifier(name, "drawable", pkg);
            if (id != 0) return id;
            id = context.getResources().getIdentifier(name, "drawable", "com.zing.zalo");
            if (id != 0) return id;
        }
        return 0;
    }

    public static Context extractContext(Object menuView) {
        Context nonActivity = null;
        if (menuView != null) {
            try {
                Method m = findMethod(menuView.getClass(), "P5");
                Object res = m.invoke(menuView);
                if (res instanceof android.app.Activity) return (Context) res;
                if (res instanceof Context && nonActivity == null) nonActivity = (Context) res;
            } catch (Throwable ignored) { }
            try {
                Method m = findMethod(menuView.getClass(), "getContext");
                Object res = m.invoke(menuView);
                if (res instanceof android.app.Activity) return (Context) res;
                if (res instanceof Context && nonActivity == null) nonActivity = (Context) res;
            } catch (Throwable ignored) { }
            // Fallback across Zalo R8 renames (e.g. 26.12.02): scan for any Context/Activity field.
            try {
                for (Class<?> c = menuView.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                    for (Field f : c.getDeclaredFields()) {
                        if (Context.class.isAssignableFrom(f.getType())) {
                            f.setAccessible(true);
                            Object val = f.get(menuView);
                            if (val instanceof android.app.Activity) return (Context) val;
                            if (val instanceof Context && nonActivity == null) nonActivity = (Context) val;
                        }
                    }
                }
            } catch (Throwable ignored) { }
        }
        android.app.Activity top = ZaloEnv.topActivity(nonActivity);
        if (top != null) return top;
        if (nonActivity != null) return nonActivity;
        return ZaloEnv.appContext(Patch.CORE);
    }

    public static String extractText(Object message) {
        if (message == null) return null;
        try {
            Field f = findField(message.getClass(), bakedTextField());
            Object val = f.get(message);
            if (val instanceof String) return (String) val;
        } catch (Throwable ignored) { }
        return null;
    }

    public static int extractMessageType(Object message) {
        if (message == null) return -1;
        try {
            Method m = findMethod(message.getClass(), "getType");
            Object val = m.invoke(message);
            if (val instanceof Integer) return (Integer) val;
        } catch (Throwable ignored) { }
        if (isScopedDispatcherApplied()) return -1;
        try {
            Field f = findField(message.getClass(), "p");
            Object val = f.get(message);
            if (val instanceof Integer) return (Integer) val;
        } catch (Throwable ignored) { }
        return -1;
    }

    public static String extractSessionConvId(Object chatSession) {
        if (chatSession != null) {
            try {
                Field convField = findField(chatSession.getClass(), "i");
                Object conv = convField.get(chatSession);
                if (conv != null) {
                    Field idField = findField(conv.getClass(), "b");
                    Object val = idField.get(conv);
                    if (val instanceof String && !((String) val).isEmpty()) return (String) val;
                }
            } catch (Throwable ignored) { }
        }
        return "";
    }

    public static String extractConvId(Object message, Object chatSession) {
        String sessionId = extractSessionConvId(chatSession);
        if (!sessionId.isEmpty()) return sessionId;
        if (message != null) {
            try {
                Field f = findField(message.getClass(), "d");
                Object val = f.get(message);
                if (val instanceof String && !((String) val).isEmpty()) return (String) val;
            } catch (Throwable ignored) { }
        }
        return "";
    }

    public static String extractSenderUid(Object message) {
        if (message == null) return "";
        try {
            Field f = findField(message.getClass(), "c");
            Object val = f.get(message);
            return val instanceof String ? (String) val : "";
        } catch (Throwable ignored) {
            return "";
        }
    }

    public static String extractSenderName(Object message) {
        if (message == null) return "";
        try {
            Field f = findField(message.getClass(), "o");
            Object val = f.get(message);
            return val instanceof String ? (String) val : "";
        } catch (Throwable ignored) {
            return "";
        }
    }

    public static long extractTimestamp(Object message) {
        if (message == null) return 0L;
        try {
            Field f = findField(message.getClass(), "k");
            Object val = f.get(message);
            if (val instanceof Long && (Long) val > 0L) return (Long) val;
        } catch (Throwable ignored) { }
        return 0L;
    }

    public static String extractMessageKey(Object message) {
        if (message == null) return "";
        try {
            Field f = findField(message.getClass(), "b");
            Object msgId = f.get(message);
            if (msgId != null) {
                Field a = findField(msgId.getClass(), "a");
                Field b = findField(msgId.getClass(), "b");
                Object va = a.get(msgId);
                Object vb = b.get(msgId);
                String sa = va instanceof String ? (String) va : "";
                String sb = vb instanceof String ? (String) vb : "";
                if (!sb.isEmpty() && !"0".equals(sb)) return sb;
                if (!sa.isEmpty()) return sa;
            }
        } catch (Throwable ignored) { }
        String txt = extractText(message);
        int textHash = txt == null ? 0 : txt.hashCode();
        return extractConvId(message, null) + ":" + extractTimestamp(message) + ":" + Integer.toHexString(textHash);
    }

    /** Calls Zalo's own local-cache path resolver ({@code S0(Boolean.TRUE)}) and falls back to {@code j}. */
    public static String extractLocalMediaPath(Object message) {
        if (message == null) return null;
        try {
            Method m = findMethodWithParam(message.getClass(), bakedLocalPathMethod(), Boolean.class);
            Object val = m.invoke(message, Boolean.TRUE);
            if (val instanceof String && !((String) val).isEmpty()) return (String) val;
        } catch (Throwable ignored) { }
        if (isScopedDispatcherApplied()) return null;
        try {
            Field f = findField(message.getClass(), "j");
            Object val = f.get(message);
            if (val instanceof String && !((String) val).isEmpty()) return (String) val;
        } catch (Throwable ignored) { }
        return null;
    }

    private static void ensureDefaultsRegistered() {
        if (defaultsRegistered) return;
        synchronized (MessageMenuRegistry.class) {
            if (defaultsRegistered) return;
            try {
                if (isTranslatorPatchApplied()) tryRegister("app.zaxor.extension.zalo.chat.MessageTranslator");
                if (isVoiceNotePatchApplied()) tryRegister("app.zaxor.extension.zalo.media.VoiceNoteTools");
                if (isBookmarksPatchApplied()) tryRegister("app.zaxor.extension.zalo.chat.MessageBookmarks");
                if (isSaveStickerPatchApplied()) tryRegister("app.zaxor.extension.zalo.media.StickerSaver");
                if (isMediaInfoPatchApplied()) tryRegister("app.zaxor.extension.zalo.media.MediaInfoInspector");
                if (isImageOcrPatchApplied()) tryRegister("app.zaxor.extension.zalo.media.ImageOcrTool");
            } finally {
                defaultsRegistered = true;
            }
        }
    }

    private static void tryRegister(String className) {
        try {
            Class<?> cls = Class.forName(className);
            Method register = cls.getDeclaredMethod("registerMessageMenu");
            register.invoke(null);
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CORE, TAG, "register " + className + " failed", failure);
        }
    }

    static Field findField(Class<?> cls, String name) throws NoSuchFieldException {
        Field f = ZaloReflectCache.findField(cls, name);
        if (f == null) throw new NoSuchFieldException(name);
        return f;
    }

    private static Method findMethod(Class<?> cls, String name) throws NoSuchMethodException {
        Method m = ZaloReflectCache.findMethod(cls, name);
        if (m == null) throw new NoSuchMethodException(name);
        return m;
    }

    private static Method findMethodWithParam(Class<?> cls, String name, Class<?> param) throws NoSuchMethodException {
        Method m = ZaloReflectCache.findMethod(cls, name, param);
        if (m == null) throw new NoSuchMethodException(name);
        return m;
    }
}
