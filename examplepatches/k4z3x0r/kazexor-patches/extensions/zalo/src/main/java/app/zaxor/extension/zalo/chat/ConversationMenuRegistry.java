/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import android.content.Context;
import android.graphics.drawable.Drawable;

import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Function;
import java.util.function.Supplier;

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

    private static final int SLIDE_TO_SELECT_MAX_ITEMS = 6;
    private static final CopyOnWriteArrayList<Contributor> CONTRIBUTORS = new CopyOnWriteArrayList<>();
    private static final int MAX_TRACKED_ITEMS = 256;
    private static final Object MENU_LOCK = new Object();
    private static final WeakHashMap<Object, MenuScope> ACTIVE_MENUS = new WeakHashMap<>();
    private static final WeakHashMap<Object, Boolean> PENDING_SLIDE_POLICY = new WeakHashMap<>();
    private static final List<ItemBinding> TRACKED_ITEMS = new ArrayList<>();
    private static final ThreadLocal<MenuScope> BUILDING_MENU = new ThreadLocal<>();
    private static final ThreadLocal<Contributor> BUILDING_CONTRIBUTOR = new ThreadLocal<>();

    static final class MenuScope {
        final WeakReference<Object> menu, row;
        final String account, conversation;

        MenuScope(Object menu, Object row, String account, String conversation) {
            this.menu = new WeakReference<>(menu);
            this.row = new WeakReference<>(row);
            this.account = account;
            this.conversation = conversation;
        }
    }

    private static final class ItemBinding {
        final WeakReference<Object> item;
        final MenuScope scope;
        final Contributor contributor;
        final int id;

        ItemBinding(Object item, MenuScope scope, Contributor contributor, int id) {
            this.item = new WeakReference<>(item);
            this.scope = scope;
            this.contributor = contributor;
            this.id = id;
        }
    }

    private ConversationMenuRegistry() { }

    private static String bakedRowField() { return ""; }
    private static String bakedRowIdMethod() { return ""; }
    private static String bakedClickedField() { return ""; }
    private static String bakedItemClass() { return ""; }
    private static String bakedBadgeClass() { return ""; }
    private static String bakedItemTypeClass() { return ""; }

    public static void register(Contributor contributor) {
        if (contributor != null && !CONTRIBUTORS.contains(contributor)) {
            CONTRIBUTORS.add(contributor);
        }
    }

    /** Hooked once after {@code ConversationContextMenuView.Z6(Lxeq;)} builds the native item list. */
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public static void appendAll(List items, Object menuView, Object conversationRow) {
        if (menuView == null) return;
        synchronized (MENU_LOCK) {
            ACTIVE_MENUS.remove(menuView);
            PENDING_SLIDE_POLICY.remove(menuView);
        }
        if (items == null) return;
        int beforeSize = items.size();
        try {
            if (conversationRow == null) return;
            app.zaxor.extension.zalo.settings.ConversationTools.register();
            app.zaxor.extension.zalo.settings.Studio.register();
            ensureDefaultsRegistered();
            Context context = extractContext(menuView);
            if (context == null) return;
            String convId = extractConvId(conversationRow);
            String account = ZaloEnv.currentAccount(Patch.CORE);
            if (convId == null || convId.isEmpty() || account == null || account.isEmpty()) return;
            MenuScope scope = new MenuScope(menuView, conversationRow, account, convId);
            activateMenu(menuView, scope);
            MenuScope previous = BUILDING_MENU.get();
            Contributor previousContributor = BUILDING_CONTRIBUTOR.get();
            BUILDING_MENU.set(scope);
            try {
                for (Contributor contributor : CONTRIBUTORS) {
                    try {
                        BUILDING_CONTRIBUTOR.set(contributor);
                        contributor.appendItems((List<Object>) items, menuView, context, convId, conversationRow);
                    } catch (Throwable failure) {
                        ZaxorLog.swallowedOnce(Patch.CORE, TAG, "contributor append failed", failure);
                    }
                }
            } finally {
                if (previous == null) BUILDING_MENU.remove();
                else BUILDING_MENU.set(previous);
                if (previousContributor == null) BUILDING_CONTRIBUTOR.remove();
                else BUILDING_CONTRIBUTOR.set(previousContributor);
            }
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CORE, TAG, "appendAll failed", failure);
        } finally {
            synchronized (MENU_LOCK) {
                PENDING_SLIDE_POLICY.put(menuView, computeSlideToSelectAllowed(beforeSize, items.size()));
            }
        }
    }

    /**
     * Controls PopoverView's press-and-slide item selection listener ({@code PopoverConfig.i}).
     * Preserves stock {@code false} and disables slide-to-select whenever Zaxor appends menu rows
     * or total items exceed {@value #SLIDE_TO_SELECT_MAX_ITEMS} so holding/dragging to scroll the
     * conversation menu never accidentally clicks the held row (Issue #102).
     */
    public static boolean shouldEnableSlideToSelect(boolean stockEnabled, Object menuView) {
        synchronized (MENU_LOCK) {
            return stockEnabled && !Boolean.FALSE.equals(PENDING_SLIDE_POLICY.remove(menuView));
        }
    }

    static boolean computeSlideToSelectAllowed(int beforeSize, int afterSize) {
        return afterSize <= beforeSize && afterSize <= SLIDE_TO_SELECT_MAX_ITEMS;
    }

    /** Hooked once at the start of {@code ConversationContextMenuView.Y6()}. Returns true if handled. */
    public static boolean handleClick(Object menuView) {
        return handleClick(menuView, bakedClickedField(), bakedRowField(),
            ConversationMenuRegistry::extractContext, () -> ZaloEnv.currentAccount(Patch.CORE));
    }

    static boolean handleClick(Object menuView, String clickedName, String rowName,
            Function<Object, Context> contextOf, Supplier<String> activeAccount) {
        if (menuView == null) return false;
        ItemBinding binding = null;
        try {
            ensureDefaultsRegistered();
            Field clickedField = findField(menuView.getClass(), clickedName);
            Object clicked = clickedField.get(menuView);
            if (clicked == null) return false;
            MenuScope active;
            synchronized (MENU_LOCK) {
                active = ACTIVE_MENUS.get(menuView);
                for (ItemBinding candidate : TRACKED_ITEMS) {
                    if (candidate.item.get() == clicked) {
                        binding = candidate;
                        break;
                    }
                }
            }
            if (binding == null) return false; // Stock item: never replace or dispatch it.

            // Clear both the pending item and this custom generation before callbacks. A stale
            // custom object is consumed without acting and is never sent to Zalo's dispatcher.
            clickedField.set(menuView, null);
            synchronized (MENU_LOCK) {
                if (active == binding.scope) ACTIVE_MENUS.remove(menuView);
            }
            Object row = findField(menuView.getClass(), rowName).get(menuView);
            String convId = extractConvId(row);
            Context context = contextOf.apply(menuView);
            MenuScope scope = binding.scope;
            if (active == scope && scope.menu.get() == menuView &&
                    matchesMenuTarget(scope.row.get(), row, scope.conversation, convId,
                        scope.account, activeAccount.get()) && context != null) {
                binding.contributor.handleClick(binding.id, menuView, context, convId, row);
            }
            dismissMenu(menuView);
            return true;
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CORE, TAG, "handleClick failed", failure);
            return binding != null;
        }
    }

    static boolean matchesMenuTarget(Object expectedRow, Object row, String expectedConversation,
            String conversation, String expectedAccount, String account) {
        return expectedRow != null && expectedRow == row &&
            expectedConversation != null && !expectedConversation.isEmpty() && expectedConversation.equals(conversation) &&
            expectedAccount != null && !expectedAccount.isEmpty() && expectedAccount.equals(account);
    }

    /** Builds a native Zalo popover row using the selected APK's validated constructor. */
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public static Object createItem(Object menuView, int itemId, Drawable icon, String title) throws Exception {
        ClassLoader cl = menuView.getClass().getClassLoader();
        Class<?> itemCls = ZaloReflectCache.findClass(cl, bakedItemClass());
        Class<?> typeCls = ZaloReflectCache.findClass(cl, bakedItemTypeClass());
        Class<?> badgeCls = ZaloReflectCache.findClass(cl, bakedBadgeClass());
        if (itemCls == null || typeCls == null || badgeCls == null) {
            throw new ClassNotFoundException("Missing bound Zalo popover menu model classes");
        }
        Object normalType = Enum.valueOf((Class<Enum>) typeCls, "NORMAL");
        Constructor<?> ctor = ZaloReflectCache.findConstructor(
            itemCls, int.class, Drawable.class, String.class, boolean.class, badgeCls, typeCls, int.class
        );
        if (ctor == null) {
            throw new NoSuchMethodException("Bound Zalo popover menu item constructor");
        }
        MenuScope scope = BUILDING_MENU.get();
        Contributor contributor = BUILDING_CONTRIBUTOR.get();
        if (scope == null || scope.menu.get() != menuView || contributor == null) {
            throw new IllegalStateException("No active conversation menu build");
        }
        Object item = ctor.newInstance(itemId, icon, title, false, null, normalType, 0);
        trackItem(item, scope, contributor, itemId);
        return item;
    }

    static void activateMenu(Object menu, MenuScope scope) {
        synchronized (MENU_LOCK) {
            ACTIVE_MENUS.put(menu, scope);
        }
    }

    static void trackItem(Object item, MenuScope scope, Contributor contributor, int itemId) {
        synchronized (MENU_LOCK) {
            TRACKED_ITEMS.removeIf(binding -> binding.item.get() == null);
            if (TRACKED_ITEMS.size() >= MAX_TRACKED_ITEMS) {
                throw new IllegalStateException("Conversation menu tracking is full");
            }
            TRACKED_ITEMS.add(new ItemBinding(item, scope, contributor, itemId));
        }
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

    private static volatile Class<?> cachedConvRowClass;
    private static volatile Method cachedConvIdMethod;

    public static String extractConvId(Object row) {
        if (row == null) return null;
        try {
            Class<?> cls = row.getClass();
            Method m = cachedConvIdMethod;
            if (m == null || cachedConvRowClass != cls) {
                Method resolved = null;
                for (String name : new String[] { bakedRowIdMethod(), "e", "getId", "getUid", "getConvId", "getThreadId" }) {
                    if (name.isEmpty()) continue;
                    resolved = ZaloReflectCache.findMethod(cls, name);
                    if (resolved != null && resolved.getReturnType() == String.class) break;
                    resolved = null;
                }
                if (resolved == null) return null;
                m = resolved;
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
        if (menuView == null) return;
        for (String name : new String[] { "K4", "dismiss", "close", "hide" }) {
            try {
                findMethod(menuView.getClass(), name).invoke(menuView);
                return;
            } catch (Throwable ignored) { }
        }
        for (String name : new String[] { "K4", "dismiss", "close", "hide" }) {
            try {
                Method m = ZaloReflectCache.findMethod(menuView.getClass(), name, boolean.class);
                if (m != null) {
                    m.invoke(menuView, true);
                    return;
                }
            } catch (Throwable ignored) { }
        }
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

    /** Baked to {@code true} by {@code ChatPeekPreviewPatch} when applied. */
    public static boolean isChatPeekPreviewPatchApplied() {
        return false;
    }

    /** Baked to {@code true} by {@code HideOfficialAccountsPatch} when applied. */
    public static boolean isOfficialAccountsPatchApplied() {
        return false;
    }

    /** Baked to {@code true} by {@code CallRecordingPatch} when applied. */
    public static boolean isCallRecordingPatchApplied() {
        return false;
    }

    /** Baked to {@code true} by {@code DeleteAllChatMediaPatch} when applied. */
    public static boolean isChatMediaPurgerPatchApplied() {
        return false;
    }

    private static volatile boolean defaultsRegistered;

    /** Best-effort display title extractor from a Zalo conversation row model, falling back to convId. */
    public static String extractConversationTitle(Object row, String fallback) {
        if (row != null) {
            // 1. Inspect attached ContactProfile field (e.g. xeq.c in 26.12.01) for alias-aware display name.
            String profileName = extractProfileDisplayName(row, fallback);
            if (profileName != null && !profileName.isEmpty()) {
                return profileName;
            }
            // 2. Fallback to direct String fields on alternative row models.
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

    private static String extractProfileDisplayName(Object row, String fallback) {
        try {
            Class<?> cls = row.getClass();
            while (cls != null && cls != Object.class) {
                for (Field f : cls.getDeclaredFields()) {
                    if (f.getType().isPrimitive() || f.getType() == String.class) continue;
                    if (!"com.zing.zalo.control.ContactProfile".equals(f.getType().getName())) continue;
                    f.setAccessible(true);
                    Object profile = f.get(row);
                    if (profile == null) continue;
                    String resolved = invokeProfileName(profile, fallback);
                    if (resolved != null) return resolved;
                }
                cls = cls.getSuperclass();
            }
        } catch (Throwable ignored) { }
        return null;
    }

    private static String invokeProfileName(Object profile, String fallback) {
        Class<?> pCls = profile.getClass();
        for (String methodName : new String[] { "C0", "u0" }) {
            try {
                Method m = ZaloReflectCache.findPublicMethod(pCls, methodName, boolean.class);
                if (m != null && m.getReturnType() == String.class) {
                    Object val = m.invoke(profile, Boolean.TRUE);
                    String clean = cleanDisplayName(val, fallback);
                    if (clean != null) return clean;
                }
            } catch (Throwable ignored) { }
        }
        for (String methodName : new String[] { "u0", "getDisplayName", "getName" }) {
            try {
                Method m = ZaloReflectCache.findPublicMethod(pCls, methodName);
                if (m != null && m.getReturnType() == String.class) {
                    Object val = m.invoke(profile);
                    String clean = cleanDisplayName(val, fallback);
                    if (clean != null) return clean;
                }
            } catch (Throwable ignored) { }
        }
        return null;
    }

    private static String cleanDisplayName(Object val, String fallback) {
        if (!(val instanceof String)) return null;
        String s = ((String) val).trim();
        if (s.isEmpty() || s.equals(fallback) || s.startsWith("http") || s.length() > 80) return null;
        return s;
    }

    private static void ensureDefaultsRegistered() {
        if (defaultsRegistered) return;
        synchronized (ConversationMenuRegistry.class) {
            if (defaultsRegistered) return;
            try {
                if (isReadOnlyPatchApplied()) {
                    tryRegister("app.zaxor.extension.zalo.chat.ReadOnlyChats", "registerMenuContributor");
                    tryRegister("app.zaxor.extension.zalo.chat.PerChatStealthRules", "registerConversationMenu");
                }
                if (isCleanChatListPatchApplied()) tryRegister("app.zaxor.extension.zalo.messages.CleanChatList", "registerMenuContributor");
                if (isBiometricPatchApplied()) tryRegister("app.zaxor.extension.zalo.passcode.BiometricLock", "registerMenuContributor");
                if (isContactNotesPatchApplied()) tryRegister("app.zaxor.extension.zalo.chat.ContactNotes", "registerConversationMenu");
                if (isChatExporterPatchApplied()) tryRegister("app.zaxor.extension.zalo.chat.ChatExporter", "registerConversationMenu");
                if (isSendGuardPatchApplied()) tryRegister("app.zaxor.extension.zalo.chat.ConfirmSendGuard", "registerConversationMenu");
                if (isPerContactSoundPatchApplied()) tryRegister("app.zaxor.extension.zalo.sound.PerContactSounds", "registerConversationMenu");
                if (isRemindersPatchApplied()) tryRegister("app.zaxor.extension.zalo.chat.MessageReminders", "registerConversationMenu");
                if (isChatEntityExtractorPatchApplied()) tryRegister("app.zaxor.extension.zalo.chat.ChatEntityExtractor", "registerConversationMenu");
                if (isChatTagsPatchApplied()) tryRegister("app.zaxor.extension.zalo.messages.ChatTags", "registerMenuContributor");
                if (isChatPeekPreviewPatchApplied()) tryRegister("app.zaxor.extension.zalo.chat.ChatPeekPreview", "registerConversationMenu");
                if (isOfficialAccountsPatchApplied()) tryRegister("app.zaxor.extension.zalo.messages.OfficialAccounts", "registerConversationMenu");
                if (isCallRecordingPatchApplied()) {
                    tryRegister("app.zaxor.extension.zalo.call.RecordingLibrary", "registerConversationMenu");
                    tryRegister("app.zaxor.extension.zalo.call.SmartCallShield", "registerConversationMenu");
                }
                if (isChatMediaPurgerPatchApplied()) tryRegister("app.zaxor.extension.zalo.media.ChatMediaPurger", "registerConversationMenu");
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
