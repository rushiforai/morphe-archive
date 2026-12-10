/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.chat;

import android.content.Context;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.shared.ZaloEnv;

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
    private static volatile boolean defaultsRegistered;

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
        if (nativeItems == null || menuView == null || message == null) return nativeItems;
        try {
            ensureDefaultsRegistered();
            if (CONTRIBUTORS.isEmpty()) return nativeItems;
            Context context = extractContext(menuView);
            if (context == null) return nativeItems;
            ArrayList<Object> mutable = new ArrayList<>(nativeItems);
            int before = mutable.size();
            for (Contributor contributor : CONTRIBUTORS) {
                try {
                    contributor.appendItems(mutable, menuView, context, message, chatSession);
                } catch (Throwable failure) {
                    ZaxorLog.swallowedOnce(Patch.CORE, TAG, "message menu contributor append failed", failure);
                }
            }
            return mutable.size() == before ? nativeItems : mutable;
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CORE, TAG, "appendAll failed", failure);
            return nativeItems;
        }
    }

    /** Hooked at entry of {@code MessageContextMenuView.D6(I, Lh04;, Ldy3;, Z)}. */
    public static boolean handleClick(Object menuView, int itemId, Object message, Object chatSession) {
        if (menuView == null) return false;
        try {
            ensureDefaultsRegistered();
            if (CONTRIBUTORS.isEmpty()) return false;
            Context context = extractContext(menuView);
            for (Contributor contributor : CONTRIBUTORS) {
                try {
                    if (contributor.handleClick(itemId, menuView, context, message, chatSession)) {
                        dismissMenu(menuView);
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
        Class<?> itemCls = cl.loadClass(bakedItemClass());
        Constructor<?> ctor = itemCls.getDeclaredConstructor(int.class, String.class, int.class);
        ctor.setAccessible(true);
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
        try {
            Method m = findMethod(menuView.getClass(), "P5");
            Object res = m.invoke(menuView);
            if (res instanceof Context) return (Context) res;
        } catch (Throwable ignored) { }
        try {
            Method m = findMethod(menuView.getClass(), "getContext");
            Object res = m.invoke(menuView);
            if (res instanceof Context) return (Context) res;
        } catch (Throwable ignored) { }
        return ZaloEnv.appContext(Patch.CORE);
    }

    public static void dismissMenu(Object menuView) {
        try {
            findMethod(menuView.getClass(), "e6").invoke(menuView);
        } catch (Throwable ignored) { }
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
        try {
            Field f = findField(message.getClass(), "p");
            Object val = f.get(message);
            if (val instanceof Integer) return (Integer) val;
        } catch (Throwable ignored) { }
        return -1;
    }

    public static String extractConvId(Object message, Object chatSession) {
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

    private static Field findField(Class<?> cls, String name) throws NoSuchFieldException {
        for (Class<?> c = cls; c != null; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) { }
        }
        throw new NoSuchFieldException(name);
    }

    private static Method findMethod(Class<?> cls, String name) throws NoSuchMethodException {
        for (Class<?> c = cls; c != null; c = c.getSuperclass()) {
            try {
                Method m = c.getDeclaredMethod(name);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException ignored) { }
        }
        throw new NoSuchMethodException(name);
    }

    private static Method findMethodWithParam(Class<?> cls, String name, Class<?> param) throws NoSuchMethodException {
        for (Class<?> c = cls; c != null; c = c.getSuperclass()) {
            try {
                Method m = c.getDeclaredMethod(name, param);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException ignored) { }
        }
        throw new NoSuchMethodException(name);
    }
}
