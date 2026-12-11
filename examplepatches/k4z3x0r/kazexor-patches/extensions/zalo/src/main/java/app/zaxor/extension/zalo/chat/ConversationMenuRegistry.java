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
import android.graphics.drawable.Drawable;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.shared.ZaloReflectCache;

/**
 * Shared coordinator for Zaxor items appended to Zalo's conversation long-press menu
 * ({@code ConversationContextMenuView}). Allows Read-only chats, Clean chat list, and
 * Biometric chat lock to coexist on the same menu hook without competing or colliding.
 */
public final class ConversationMenuRegistry {
    private static final String TAG = "ConversationMenuRegistry";

    public interface Contributor {
        /** Appends zero or more menu items created via {@link #createItem} into {@code items}. */
        void appendItems(List<Object> items, Object menuView, Context context, String convId, Object conversationRow);

        /** Handles a click on {@code itemId}; returns true when consumed. */
        boolean handleClick(int itemId, Object menuView, Context context, String convId, Object conversationRow);
    }

    private static final CopyOnWriteArrayList<Contributor> CONTRIBUTORS = new CopyOnWriteArrayList<>();

    private ConversationMenuRegistry() { }

    public static void register(Contributor contributor) {
        if (contributor != null && !CONTRIBUTORS.contains(contributor)) {
            CONTRIBUTORS.add(contributor);
        }
    }

    /** Hooked once after {@code ConversationContextMenuView.Z6(Lxeq;)} builds the native item list. */
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public static void appendAll(List items, Object menuView, Object conversationRow) {
        if (items == null || menuView == null || conversationRow == null) return;
        try {
            ensureDefaultsRegistered();
            Context context = extractContext(menuView);
            if (context == null) return;
            String convId = extractConvId(conversationRow);
            if (convId == null || convId.isEmpty()) return;
            for (Contributor contributor : CONTRIBUTORS) {
                try {
                    contributor.appendItems((List<Object>) items, menuView, context, convId, conversationRow);
                } catch (Throwable failure) {
                    ZaxorLog.swallowedOnce(Patch.CORE, TAG, "contributor append failed", failure);
                }
            }
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CORE, TAG, "appendAll failed", failure);
        }
    }

    /** Hooked once at the start of {@code ConversationContextMenuView.Y6()}. Returns true if handled. */
    public static boolean handleClick(Object menuView) {
        if (menuView == null) return false;
        try {
            ensureDefaultsRegistered();
            Field clickedField = findField(menuView.getClass(), "I1");
            Object clicked = clickedField.get(menuView);
            if (clicked == null) return false;
            Method getId = ZaloReflectCache.findPublicMethod(clicked.getClass(), "getId");
            if (getId == null) return false;
            Object idObj = getId.invoke(clicked);
            if (!(idObj instanceof Integer)) return false;
            int itemId = (Integer) idObj;

            Context context = extractContext(menuView);
            Object row = findField(menuView.getClass(), "E1").get(menuView);
            String convId = extractConvId(row);
            for (Contributor contributor : CONTRIBUTORS) {
                try {
                    if (contributor.handleClick(itemId, menuView, context, convId, row)) {
                        dismissMenu(menuView);
                        return true;
                    }
                } catch (Throwable failure) {
                    ZaxorLog.swallowedOnce(Patch.CORE, TAG, "contributor click failed", failure);
                }
            }
            return false;
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CORE, TAG, "handleClick failed", failure);
            return false;
        }
    }

    /** Builds a native Zalo popover menu row ({@code hnj}) compatible with 26.12.01. */
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public static Object createItem(Object menuView, int itemId, Drawable icon, String title) throws Exception {
        ClassLoader cl = menuView.getClass().getClassLoader();
        Class<?> itemCls = ZaloReflectCache.findClass(cl, "hnj");
        Class<?> typeCls = ZaloReflectCache.findClass(cl, "knj");
        Class<?> badgeCls = ZaloReflectCache.findClass(cl, "v91");
        if (itemCls == null || typeCls == null || badgeCls == null) {
            throw new ClassNotFoundException("Missing Zalo popover menu model classes (hnj/knj/v91)");
        }
        Object normalType = Enum.valueOf((Class<Enum>) typeCls, "NORMAL");
        Constructor<?> ctor = ZaloReflectCache.findConstructor(
            itemCls, int.class, Drawable.class, String.class, boolean.class, badgeCls, typeCls, int.class
        );
        if (ctor == null) {
            throw new NoSuchMethodException("hnj.<init>(int, Drawable, String, boolean, v91, knj, int)");
        }
        return ctor.newInstance(itemId, icon, title, true, null, normalType, 0);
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

    private static volatile Class<?> cachedConvRowClass;
    private static volatile Method cachedConvIdMethod;

    public static String extractConvId(Object row) {
        if (row == null) return null;
        try {
            Class<?> cls = row.getClass();
            Method m = cachedConvIdMethod;
            if (m == null || cachedConvRowClass != cls) {
                m = findMethod(cls, "e");
                cachedConvRowClass = cls;
                cachedConvIdMethod = m;
            }
            Object val = m.invoke(row);
            return val instanceof String ? (String) val : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static void dismissMenu(Object menuView) {
        try {
            findMethod(menuView.getClass(), "K4").invoke(menuView);
        } catch (Throwable ignored) { }
    }

    /** Baked to {@code true} by {@code ReadOnlyChatsPatch} when applied. */
    public static boolean isReadOnlyPatchApplied() {
        return false;
    }

    /** Baked to {@code true} by {@code CleanChatListPatch} when applied. */
    public static boolean isCleanChatListPatchApplied() {
        return false;
    }

    /** Baked to {@code true} by {@code BiometricAppLockPatch} when applied. */
    public static boolean isBiometricPatchApplied() {
        return false;
    }

    /** Baked to {@code true} by {@code ContactNotesPatch} when applied. */
    public static boolean isContactNotesPatchApplied() {
        return false;
    }

    /** Baked to {@code true} by {@code OfflineChatExporterPatch} when applied. */
    public static boolean isChatExporterPatchApplied() {
        return false;
    }

    /** Baked to {@code true} by {@code ConfirmSendGuardPatch} when applied. */
    public static boolean isSendGuardPatchApplied() {
        return false;
    }

    /** Baked to {@code true} by {@code PerContactSoundPatch} when applied. */
    public static boolean isPerContactSoundPatchApplied() {
        return false;
    }

    /** Baked to {@code true} by {@code LocalMessageReminderPatch} when applied. */
    public static boolean isRemindersPatchApplied() {
        return false;
    }

    /** Baked to {@code true} by {@code ChatEntityExtractorPatch} when applied. */
    public static boolean isChatEntityExtractorPatchApplied() {
        return false;
    }

    /** Baked to {@code true} by {@code InboxFilterChipsPatch} when applied. */
    public static boolean isChatTagsPatchApplied() {
        return false;
    }

    private static volatile boolean defaultsRegistered;

    /** Best-effort display title extractor from a Zalo conversation row model, falling back to convId. */
    public static String extractConversationTitle(Object row, String fallback) {
        if (row != null) {
            for (String field : new String[] { "displayName", "name", "title", "d", "c", "e" }) {
                try {
                    Field f = findField(row.getClass(), field);
                    Object v = f.get(row);
                    if (v instanceof String) {
                        String s = ((String) v).trim();
                        if (!s.isEmpty() && !s.equals(fallback) && !s.startsWith("http") && s.length() <= 80) {
                            return s;
                        }
                    }
                } catch (Throwable ignored) { }
            }
        }
        return fallback == null ? "" : fallback;
    }

    private static void ensureDefaultsRegistered() {
        if (defaultsRegistered) return;
        synchronized (ConversationMenuRegistry.class) {
            if (defaultsRegistered) return;
            try {
                if (isReadOnlyPatchApplied()) tryRegister("app.zaxor.extension.zalo.chat.ReadOnlyChats", "registerMenuContributor");
                if (isCleanChatListPatchApplied()) tryRegister("app.zaxor.extension.zalo.messages.CleanChatList", "registerMenuContributor");
                if (isBiometricPatchApplied()) tryRegister("app.zaxor.extension.zalo.passcode.BiometricLock", "registerMenuContributor");
                if (isContactNotesPatchApplied()) tryRegister("app.zaxor.extension.zalo.chat.ContactNotes", "registerConversationMenu");
                if (isChatExporterPatchApplied()) tryRegister("app.zaxor.extension.zalo.chat.ChatExporter", "registerConversationMenu");
                if (isSendGuardPatchApplied()) tryRegister("app.zaxor.extension.zalo.chat.ConfirmSendGuard", "registerConversationMenu");
                if (isPerContactSoundPatchApplied()) tryRegister("app.zaxor.extension.zalo.sound.PerContactSounds", "registerConversationMenu");
                if (isRemindersPatchApplied()) tryRegister("app.zaxor.extension.zalo.chat.MessageReminders", "registerConversationMenu");
                if (isChatEntityExtractorPatchApplied()) tryRegister("app.zaxor.extension.zalo.chat.ChatEntityExtractor", "registerConversationMenu");
                if (isChatTagsPatchApplied()) tryRegister("app.zaxor.extension.zalo.messages.ChatTags", "registerMenuContributor");
            } finally {
                defaultsRegistered = true;
            }
        }
    }

    private static void tryRegister(String className, String methodName) {
        try {
            Class<?> cls = Class.forName(className, true, ConversationMenuRegistry.class.getClassLoader());
            Method m = cls.getDeclaredMethod(methodName);
            m.invoke(null);
        } catch (Throwable ignored) {
            // Patch not applied or contributor absent in this build.
        }
    }

    private static Method findMethod(Class<?> cls, String name, Class<?>... params) throws NoSuchMethodException {
        Method m = ZaloReflectCache.findMethod(cls, name, params);
        if (m == null) throw new NoSuchMethodException(cls.getName() + "." + name);
        return m;
    }

    private static Field findField(Class<?> cls, String name) throws NoSuchFieldException {
        Field f = ZaloReflectCache.findField(cls, name);
        if (f == null) throw new NoSuchFieldException(cls.getName() + "." + name);
        return f;
    }
}
