/*
 * Portions derived from https://github.com/Nezumi-2711/morphe-patches & Zalo Morphe community contributors (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.messages;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.drawable.Drawable;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.chat.ConversationMenuRegistry;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.shared.ZaloReflectCache;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Official Account controller:
 * - Global Hide &amp; Auto-Mute Official Accounts in Messages &amp; notifications.
 * - Allowlist mode preserving essential Vietnamese Banks, Utilities (EVN/Water/Telco), and Civic
 *   OAs (VNeID/BHXH) plus user-added OA UIDs/keywords even when global Hide/Mute OA is ON.
 * - Per-OA selective block/allow toggle via the conversation long-press menu.
 */
public final class OfficialAccounts {
    private OfficialAccounts() { }

    public static final int MENU_ITEM_OA_TOGGLE_ID = 0x5A584F41; // "ZXOA"

    /** Built-in Vietnamese essential bank / utility / government OA keywords (lowercase). */
    public static final String[] VN_ESSENTIAL_OA_KEYWORDS = {
        "vietcombank", "vcb", "bidv", "techcombank", "tcb", "mbbank", "mb bank",
        "vpbank", "acb", "tpbank", "agribank", "sacombank", "vietinbank", "hdbank",
        "vib", "shb", "ocb", "msb", "seabank", "eximbank", "nam a bank", "lpbank",
        "momo", "zalopay", "vnpay", "evn", "dien luc", "điện lực", "cap nuoc", "cấp nước",
        "vneid", "bhxh", "bao hiem xa hoi", "bảo hiểm xã hội", "dich vu cong", "dịch vụ công",
        "thue dien tu", "thuế", "viettel", "vnpt", "mobifone", "fpt telecom"
    };

    private static final Object OA_LOCK = new Object();

    private static final HashMap<String, Long> OA_ATTEMPTS = new HashMap<>();

    public static void setOAMessagesHidden(Context context, boolean hidden) {
        if (context == null || isOAMessagesHidden(context) == hidden) return;
        ZaxorPrefs.of(context).edit()
            .putBoolean(ZaxorPrefs.HIDE_OA_MESSAGES, hidden).apply();
        refreshOAMessages();
    }

    public static void setOAMessagesMuted(Context context, boolean muted) {
        if (context == null || isOAMessagesMuted(context) == muted) return;
        ZaxorPrefs.of(context).edit()
            .putBoolean(ZaxorPrefs.MUTE_OA_MESSAGES, muted).apply();
        refreshOAMessages();
    }

    private static void refreshOAMessages() {
        synchronized (OA_LOCK) {
            OA_ATTEMPTS.clear();
        }
        MessagesTab.refreshList(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES);
    }

    /** Zalo's own "Zalo" system account; always treated as an OA. My Cloud is deliberately not listed. */
    private static final String ZALO_SYSTEM_UID = "68386082";
    private static final String OA_FLAG_MIGRATION_PREFIX = "oa_flag_f2_migrated:";

    /** Replaced at patch time with ContactProfile's exact isOfficialAccount()Z method name (F2 in 26.12.01). */
    static String officialFlagMethodName() {
        return "F2";
    }

    private static boolean hasOfficialFlag(Object profile) {
        if (profile == null) return false;
        String methodName = officialFlagMethodName();
        try {
            Method flag = ZaloReflectCache.findPublicMethod(profile.getClass(), methodName);
            if (flag == null) return false;
            return Boolean.TRUE.equals(flag.invoke(profile));
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            ZaxorLog.swallowedOnce(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES, "OfficialAccounts", "official flag unavailable (" + methodName + ")", failure);
            return false;
        }
    }

    /** Contact name from Zalo's profile cache, empty for groups or unknown chats. */
    public static String displayName(String uid) {
        if (uid == null || uid.startsWith("group_")) return "";
        return extractProfileDisplayName(null, uid);
    }

    private static Object cachedProfile(String uid) {
        try {
            Class<?> cacheCls = ZaloReflectCache.findClass("aak");
            Method lookup = ZaloReflectCache.findPublicMethod(cacheCls, "l", String.class);
            if (lookup == null) return null;
            return lookup.invoke(null, uid);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            ZaxorLog.swallowedOnce(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES, "OfficialAccounts", "profile cache lookup unavailable (aak.l)", failure);
            return null;
        }
    }

    private static String conversationUid(Object conversation) {
        try {
            Field f = ZaloReflectCache.findPublicField(conversation.getClass(), "b");
            return f == null ? null : (String) f.get(conversation);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            ZaxorLog.swallowedOnce(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES, "OfficialAccounts", "conversation uid unavailable (field b)", failure);
            return null;
        }
    }

    private static Object conversationProfile(Object conversation) {
        try {
            Field f = ZaloReflectCache.findPublicField(conversation.getClass(), "a");
            return f == null ? null : f.get(conversation);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            ZaxorLog.swallowedOnce(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES, "OfficialAccounts", "conversation profile unavailable (field a)", failure);
            return null;
        }
    }

    /**
     * Shared OA test for the Messages list and the notification hook.
     * An incoming message for an uncached sender makes Zalo's notification processor
     * (huj.n) cache a blank ContactProfile whose type is 0, so a single profile source
     * can temporarily deny that a known OA is an OA. The per-account known set, the
     * profile cache and the caller's profile are all checked; the Zalo system account
     * is always an OA.
     */
    private static boolean isOfficialAccount(String uid, Set<String> known, Object profile) {
        if (uid == null || uid.isEmpty() || uid.startsWith("group_")) return false;
        if (ZALO_SYSTEM_UID.equals(uid)) return true;
        if (known != null && known.contains(uid)) return true;
        if (hasOfficialFlag(cachedProfile(uid))) return true;
        return hasOfficialFlag(profile);
    }

    /**
     * OA test for other features (ZVault skips OA conversations): the signed-in account's known-OA
     * set, Zalo's profile cache and the Zalo system account. Works without the Hide OA patch.
     */
    public static boolean isOfficialAccount(Context context, String uid) {
        Set<String> known = context == null ? null : ZaxorPrefs.of(context).getStringSet(
            oaKnownKey(ZaloEnv.currentAccount(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES)), null);
        return isOfficialAccount(uid, known, null);
    }

    private static Set<String> knownOfficialAccounts(SharedPreferences prefs, String account) {
        Set<String> stored = prefs.getStringSet(oaKnownKey(account), null);
        return stored == null ? new HashSet<>() : new HashSet<>(stored);
    }

    private static String messageThreadUid(Object message) {
        try {
            Method thread = ZaloReflectCache.findPublicMethod(message.getClass(), "K1");
            if (thread == null) return null;
            Object uid = thread.invoke(message);
            return uid instanceof String ? (String) uid : null;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            ZaxorLog.swallowedOnce(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES, "OfficialAccounts", "message thread uid unavailable (K1)", failure);
            return null;
        }
    }

    /**
     * Hook at the start of Zalo's chat-notification entry (q44.f). Returns true to drop the
     * notification for an incoming OA message while "Mute OA messages" is on, including
     * server force-notify messages that bypass the native mute. Any failure shows the notification.
     */
    public static boolean shouldSuppressNotification(Object profile, Object message) {
        if (app.zaxor.extension.zalo.settings.DeviceTools.blockAlert(profile, message) || app.zaxor.extension.zalo.settings.Studio.muted(profile, message)) return true;
        try {
            if (message == null) return false;
            Context context = ZaloEnv.appContext(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES);
            if (context == null) return false;
            String uid = messageThreadUid(message);
            if (uid == null || uid.isEmpty() || uid.startsWith("group_")) return false;
            String account = ZaloEnv.currentAccount(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES);
            if (uid.equals(account)) return false;
            migrateStaleOaCacheIfNeeded(context, account);
            SharedPreferences prefs = ZaxorPrefs.of(context);
            Set<String> stored = prefs.getStringSet(oaKnownKey(account), null);
            if (!isOfficialAccount(uid, stored, profile)) return false;
            String displayName = extractProfileDisplayName(profile, uid);
            boolean globalMute = isOAMessagesMuted(context);
            boolean allowMode = isAllowlistModeEnabled(context);
            boolean vnBanks = isAllowlistVnBanksEnabled(context);
            Set<String> allowUids = allowlistedUids(prefs, account);
            Set<String> blockedUids = blockedUids(prefs, account);
            List<String> customKeywords = parseKeywords(prefs.getString(ZaxorPrefs.OA_ALLOWLIST_KEYWORDS, ""));
            return shouldSuppressOaDecision(globalMute, allowMode, vnBanks, uid, displayName,
                allowUids, blockedUids, customKeywords);
        } catch (RuntimeException | LinkageError failure) {
            ZaxorLog.swallowedOnce(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES, "OfficialAccounts", "notification OA check failed", failure);
            return false;
        }
    }

    private static String oaKnownKey(String account) {
        return ZaxorPrefs.OA_KNOWN_UIDS + (account == null ? "" : account);
    }

    /** Package-private OA check that also inspects the conversation's attached ContactProfile. */
    static boolean isOfficialAccount(Context context, String uid, Object conversation) {
        Set<String> known = context == null ? null : ZaxorPrefs.of(context).getStringSet(
            oaKnownKey(ZaloEnv.currentAccount(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES)), null);
        Object profile = conversation == null ? null : conversationProfile(conversation);
        return isOfficialAccount(uid, known, profile);
    }

    public static List filterOfficialAccounts(List items) {
        items = app.zaxor.extension.zalo.settings.DeviceTools.restrict(items);
        Context context = ZaloEnv.appContext(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES);
        if (context == null || items == null) return items;
        // Let the user peek at OA chats when they explicitly tapped the "OA" inbox filter chip.
        boolean globalHide = isOAMessagesHidden(context) && InboxFilter.activeMode() != InboxFilter.Mode.OA;
        boolean globalMute = isOAMessagesMuted(context);
        boolean allowMode = isAllowlistModeEnabled(context);
        boolean vnBanks = isAllowlistVnBanksEnabled(context);
        String account = ZaloEnv.currentAccount(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES);
        migrateStaleOaCacheIfNeeded(context, account);
        SharedPreferences prefs = ZaxorPrefs.of(context);
        Set<String> allowUids = allowlistedUids(prefs, account);
        Set<String> blockedUids = blockedUids(prefs, account);
        List<String> customKeywords = parseKeywords(prefs.getString(ZaxorPrefs.OA_ALLOWLIST_KEYWORDS, ""));
        if (!globalMute && blockedUids.isEmpty()) unmuteTrackedOfficialAccounts(context, account);
        boolean activeFilter = globalHide || !blockedUids.isEmpty();
        if (!activeFilter && !globalMute) return items;
        ArrayList filtered = activeFilter ? new ArrayList(items.size()) : null;
        Set<String> known = knownOfficialAccounts(prefs, account);
        boolean learned = false;
        Class<?> rowClass = ZaloReflectCache.findClass("g74");
        for (Object item : items) {
            boolean hideThis = false;
            try {
                if (item != null && rowClass != null && rowClass.isInstance(item)) {
                    Field convField = ZaloReflectCache.findPublicField(item.getClass(), "f");
                    Object conversation = convField == null ? null : convField.get(item);
                    String uid = conversation == null ? null : conversationUid(conversation);
                    Object profile = conversation == null ? null : conversationProfile(conversation);
                    boolean official = conversation != null
                        && isOfficialAccount(uid, known, profile);
                    if (official && known.add(uid)) learned = true;
                    if (official) {
                        String name = extractConversationOrProfileName(conversation, profile, uid);
                        hideThis = InboxFilter.activeMode() != InboxFilter.Mode.OA
                            && shouldSuppressOaDecision(globalHide, allowMode, vnBanks, uid, name,
                                allowUids, blockedUids, customKeywords);
                        boolean muteThis = shouldSuppressOaDecision(globalMute, allowMode, vnBanks, uid, name,
                            allowUids, blockedUids, customKeywords);
                        if (muteThis) muteOfficialAccount(context, account, conversation);
                    }
                }
            } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
                ZaxorLog.swallowedOnce(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES, "OfficialAccounts", "conversation filtering failed for an item", failure);
            }
            if (activeFilter && !hideThis) filtered.add(item);
        }
        if (learned) prefs.edit().putStringSet(oaKnownKey(account), known).apply();
        return activeFilter ? filtered : items;
    }

    private static boolean claimOAAttempt(String key) {
        long now = android.os.SystemClock.elapsedRealtime();
        synchronized (OA_LOCK) {
            Long attemptedAt = OA_ATTEMPTS.get(key);
            if (attemptedAt != null && now - attemptedAt < 60000) return false;
            OA_ATTEMPTS.put(key, now);
            return true;
        }
    }

    private static String oaMutedKey(String account) {
        return ZaxorPrefs.OA_MUTED_UIDS + account;
    }

    private static Set<String> trackedOfficialAccounts(Context context, String account) {
        Set<String> stored = ZaxorPrefs.of(context)
            .getStringSet(oaMutedKey(account), null);
        return stored == null ? new HashSet<>() : new HashSet<>(stored);
    }

    private static void storeTrackedOfficialAccounts(Context context, String account, Set<String> uids) {
        SharedPreferences.Editor editor = ZaxorPrefs.of(context).edit();
        if (uids.isEmpty()) editor.remove(oaMutedKey(account));
        else editor.putStringSet(oaMutedKey(account), uids);
        editor.apply();
    }

    private static Object nativeMuteRepository() throws ReflectiveOperationException {
        Class<?> dispCls = ZaloReflectCache.findClass("oj7");
        Method getDisp = ZaloReflectCache.findPublicMethod(dispCls, "e");
        if (getDisp == null) throw new NoSuchMethodException("oj7.e");
        Object dispatcher = getDisp.invoke(null);
        Field repoField = ZaloReflectCache.findPublicField(dispatcher.getClass(), "d");
        if (repoField == null) throw new NoSuchFieldException("oj7.d");
        return repoField.get(dispatcher);
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    private static void muteOfficialAccount(Context context, String account, Object conversation) {
        String uid = conversationUid(conversation);
        if (uid == null || uid.isEmpty()) return;
        if (account == null || account.isEmpty() || uid.equals(account)) return;
        if (!claimOAAttempt("m:" + account + ":" + uid)) return;
        try {
            Class<?> dispCls = ZaloReflectCache.findClass("oj7");
            Method getDisp = ZaloReflectCache.findPublicMethod(dispCls, "e");
            if (getDisp == null) return;
            Object dispatcher = getDisp.invoke(null);
            Field repoField = ZaloReflectCache.findPublicField(dispatcher.getClass(), "d");
            Object nativeRepository = repoField == null ? null : repoField.get(dispatcher);
            Method lookup = nativeRepository == null ? null : ZaloReflectCache.findPublicMethod(nativeRepository.getClass(), "b", String.class);
            if (lookup == null) return;
            Object existing = lookup.invoke(nativeRepository, uid);
            boolean needsMute = existing == null;
            if (!needsMute) {
                Field fD = ZaloReflectCache.findPublicField(existing.getClass(), "d");
                Field fE = ZaloReflectCache.findPublicField(existing.getClass(), "e");
                needsMute = (fD != null && fD.getLong(existing) >= 0)
                    || (fE != null && fE.getInt(existing) != 0);
            }
            if (needsMute) {
                Class<?> itemClass = ZaloReflectCache.findClass(
                    "com.zing.zalo.comm.mutechatsetting.data.model.MuteSettingItem");
                Class<?> trackingClass = ZaloReflectCache.findClass("ejh");
                Class<?> entryClass = ZaloReflectCache.findClass("dhh");
                Class<?> eventClass = ZaloReflectCache.findClass("zo");
                Constructor<?> itemCtor = ZaloReflectCache.findConstructor(
                    itemClass, int.class, int.class, long.class, long.class, String.class);
                Constructor<?> eventCtor = ZaloReflectCache.findConstructor(
                    eventClass, itemClass, trackingClass, entryClass);
                Method dispatch = ZaloReflectCache.findPublicMethod(dispatcher.getClass(), "a0", Object.class);
                if (itemCtor == null || trackingClass == null || entryClass == null || eventCtor == null || dispatch == null) {
                    return;
                }
                Object item = itemCtor.newInstance(1, 0, System.currentTimeMillis(), -1L, uid);
                Object tracking = Enum.valueOf((Class) trackingClass, "TAB_MSG");
                Object entry = Enum.valueOf((Class) entryClass, "MUTE_SHEET");
                Object event = eventCtor.newInstance(item, tracking, entry);
                Object flow = dispatch.invoke(dispatcher, event);
                ZaloEnv.collectNativeFlow(flow);
                Set<String> tracked = trackedOfficialAccounts(context, account);
                if (tracked.add(uid)) storeTrackedOfficialAccounts(context, account, tracked);
                ZaxorLog.i(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES, "OfficialAccounts", "Permanent mute dispatched");
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            ZaxorLog.w(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES, "OfficialAccounts", "Automatic mute unavailable", failure);
        }
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    private static void unmuteTrackedOfficialAccounts(Context context, String account) {
        if (account == null || account.isEmpty()) return;
        Set<String> tracked = trackedOfficialAccounts(context, account);
        if (tracked.isEmpty()) return;
        boolean changed = false;
        try {
            Object nativeRepository = nativeMuteRepository();
            Method lookup = ZaloReflectCache.findPublicMethod(nativeRepository.getClass(), "b", String.class);
            Class<?> dispCls = ZaloReflectCache.findClass("oj7");
            Method getUseCase = ZaloReflectCache.findPublicMethod(dispCls, "i");
            Class<?> trackingClass = ZaloReflectCache.findClass("ejh");
            Class<?> eventCls = ZaloReflectCache.findClass("ptl");
            Constructor<?> eventCtor = ZaloReflectCache.findConstructor(eventCls, String.class, int.class, trackingClass);
            if (lookup == null) return;
            for (String uid : new ArrayList<>(tracked)) {
                // Native success removes the uid from the mute map, so null confirms the unmute.
                if (lookup.invoke(nativeRepository, uid) == null) {
                    tracked.remove(uid);
                    changed = true;
                    continue;
                }
                if (!claimOAAttempt("u:" + account + ":" + uid)) continue;
                if (getUseCase == null || trackingClass == null || eventCtor == null) continue;
                Object useCase = getUseCase.invoke(null);
                Object tracking = Enum.valueOf((Class) trackingClass, "TAB_MSG");
                Object event = eventCtor.newInstance(uid, 1, tracking);
                Method dispatch = ZaloReflectCache.findPublicMethod(useCase.getClass(), "a0", Object.class);
                if (dispatch == null) continue;
                Object flow = dispatch.invoke(useCase, event);
                ZaloEnv.collectNativeFlow(flow);
                ZaxorLog.i(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES, "OfficialAccounts", "Unmute dispatched");
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            ZaxorLog.w(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES, "OfficialAccounts", "Automatic unmute unavailable", failure);
        }
        if (changed) storeTrackedOfficialAccounts(context, account, tracked);
    }

    /**
     * One-time self-heal for accounts that ran before the ContactProfile.B2 -> F2 fix:
     * clears stale false-positive entries from oa_known_uids and dispatches unmute for any previously
     * tracked UIDs so normal human contacts immediately reappear and unmute (real OAs re-mute cleanly).
     */
    private static void migrateStaleOaCacheIfNeeded(Context context, String account) {
        if (context == null || account == null || account.isEmpty()) return;
        SharedPreferences prefs = ZaxorPrefs.of(context);
        String marker = OA_FLAG_MIGRATION_PREFIX + account;
        if (prefs.getBoolean(marker, false)) return;
        synchronized (OA_LOCK) {
            if (prefs.getBoolean(marker, false)) return;
            Set<String> staleKnown = prefs.getStringSet(oaKnownKey(account), null);
            Set<String> staleMuted = prefs.getStringSet(oaMutedKey(account), null);
            prefs.edit().remove(oaKnownKey(account)).putBoolean(marker, true).apply();
            if ((staleKnown != null && !staleKnown.isEmpty()) || (staleMuted != null && !staleMuted.isEmpty())) {
                ZaxorLog.i(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES, "OfficialAccounts",
                    "Migrated stale OA cache (known=" + (staleKnown == null ? 0 : staleKnown.size())
                        + ", muted=" + (staleMuted == null ? 0 : staleMuted.size()) + "), unmuting affected threads");
                unmuteTrackedOfficialAccounts(context, account);
                storeTrackedOfficialAccounts(context, account, new HashSet<>());
            }
        }
    }

    public static boolean isOAMessagesHidden(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.HIDE_OA_MESSAGES, false);
    }

    public static boolean isOAMessagesMuted(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.MUTE_OA_MESSAGES, false);
    }

    public static boolean isAllowlistModeEnabled(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.OA_ALLOWLIST_MODE, false);
    }

    public static boolean isAllowlistVnBanksEnabled(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.OA_ALLOWLIST_VN_BANKS, true);
    }

    /**
     * Pure decision helper for OA suppression (unit-tested):
     * 1. Explicit per-OA block always wins (even if global hide/mute is off).
     * 2. Explicit per-OA allowlist UID always exempts the OA when allowlist mode is on (or if explicitly pinned by user).
     * 3. Built-in Vietnamese bank/utility presets &amp; custom keywords exempt matching OAs when Allowlist Mode is on.
     * 4. Otherwise falls back to {@code globalSuppress}.
     */
    public static boolean shouldSuppressOaDecision(
            boolean globalSuppress,
            boolean allowlistMode,
            boolean vnEssentialPresets,
            String uid,
            String displayName,
            Set<String> allowUids,
            Set<String> blockedUids,
            List<String> customKeywords) {
        if (uid != null && blockedUids != null && blockedUids.contains(uid)) {
            return true;
        }
        if (uid != null && allowUids != null && allowUids.contains(uid)) {
            return false;
        }
        if (allowlistMode && matchesAllowlistKeywords(displayName, vnEssentialPresets, customKeywords)) {
            return false;
        }
        return globalSuppress;
    }

    /** Pure keyword matcher against built-in VN Bank/EVN/Gov presets and custom user keywords. */
    public static boolean matchesAllowlistKeywords(String displayName, boolean includeVnPresets, List<String> customKeywords) {
        if (displayName == null || displayName.trim().isEmpty()) return false;
        String lower = displayName.toLowerCase(Locale.ROOT);
        if (includeVnPresets) {
            for (String kw : VN_ESSENTIAL_OA_KEYWORDS) {
                if (lower.contains(kw)) return true;
            }
        }
        if (customKeywords != null) {
            for (String kw : customKeywords) {
                if (kw != null && !kw.isEmpty() && lower.contains(kw.toLowerCase(Locale.ROOT))) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Pure CSV/newline keyword parser (unit-tested). */
    public static List<String> parseKeywords(String raw) {
        List<String> out = new ArrayList<>();
        if (raw == null || raw.trim().isEmpty()) return out;
        String[] parts = raw.split("[,;\\n]");
        for (String p : parts) {
            String trimmed = p.trim().toLowerCase(Locale.ROOT);
            if (trimmed.length() >= 2 && trimmed.length() <= 48 && !out.contains(trimmed)) {
                out.add(trimmed);
                if (out.size() >= 64) break;
            }
        }
        return out;
    }

    private static String oaAllowKey(String account) {
        return ZaxorPrefs.OA_ALLOWLIST_UIDS + (account == null ? "" : account);
    }

    private static String oaBlockedKey(String account) {
        return ZaxorPrefs.OA_BLOCKED_UIDS + (account == null ? "" : account);
    }

    private static Set<String> allowlistedUids(SharedPreferences prefs, String account) {
        Set<String> stored = prefs.getStringSet(oaAllowKey(account), null);
        return stored == null ? Collections.emptySet() : new HashSet<>(stored);
    }

    private static Set<String> blockedUids(SharedPreferences prefs, String account) {
        Set<String> stored = prefs.getStringSet(oaBlockedKey(account), null);
        return stored == null ? Collections.emptySet() : new HashSet<>(stored);
    }

    public static boolean isUidAllowlisted(Context context, String uid) {
        if (context == null || uid == null || uid.isEmpty()) return false;
        String account = ZaloEnv.currentAccount(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES);
        return allowlistedUids(ZaxorPrefs.of(context), account).contains(uid);
    }

    public static boolean isUidBlocked(Context context, String uid) {
        if (context == null || uid == null || uid.isEmpty()) return false;
        String account = ZaloEnv.currentAccount(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES);
        return blockedUids(ZaxorPrefs.of(context), account).contains(uid);
    }

    public static void setUidAllowlisted(Context context, String uid, boolean allow) {
        if (context == null || uid == null || uid.isEmpty()) return;
        String account = ZaloEnv.currentAccount(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES);
        SharedPreferences prefs = ZaxorPrefs.of(context);
        Set<String> allowed = new HashSet<>(allowlistedUids(prefs, account));
        Set<String> blocked = new HashSet<>(blockedUids(prefs, account));
        if (allow) {
            allowed.add(uid);
            blocked.remove(uid);
        } else {
            allowed.remove(uid);
        }
        prefs.edit()
            .putStringSet(oaAllowKey(account), allowed)
            .putStringSet(oaBlockedKey(account), blocked)
            .apply();
        refreshOAMessages();
    }

    public static void setUidBlocked(Context context, String uid, boolean block) {
        if (context == null || uid == null || uid.isEmpty()) return;
        String account = ZaloEnv.currentAccount(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES);
        SharedPreferences prefs = ZaxorPrefs.of(context);
        Set<String> allowed = new HashSet<>(allowlistedUids(prefs, account));
        Set<String> blocked = new HashSet<>(blockedUids(prefs, account));
        if (block) {
            blocked.add(uid);
            allowed.remove(uid);
        } else {
            blocked.remove(uid);
        }
        prefs.edit()
            .putStringSet(oaAllowKey(account), allowed)
            .putStringSet(oaBlockedKey(account), blocked)
            .apply();
        refreshOAMessages();
    }

    private static String extractProfileDisplayName(Object profile, String uid) {
        Object target = profile != null ? profile : cachedProfile(uid);
        if (target == null) return "";
        for (String field : new String[] { "u", "v", "s", "displayName", "name" }) {
            try {
                Field f = ZaloReflectCache.findField(target.getClass(), field);
                if (f != null && f.getType() == String.class) {
                    Object val = f.get(target);
                    if (val instanceof String && !((String) val).trim().isEmpty()) {
                        return ((String) val).trim();
                    }
                }
            } catch (Throwable ignored) { }
        }
        return "";
    }

    private static String extractConversationOrProfileName(Object conversation, Object profile, String uid) {
        if (conversation != null) {
            try {
                Field f = ZaloReflectCache.findPublicField(conversation.getClass(), "c");
                Object val = f == null ? null : f.get(conversation);
                if (val instanceof String && !((String) val).trim().isEmpty()) {
                    return ((String) val).trim();
                }
            } catch (Throwable ignored) { }
        }
        return extractProfileDisplayName(profile, uid);
    }

    /** Registers per-OA Block / Allowlist toggle inside Zalo's conversation long-press menu. */
    public static void registerConversationMenu() {
        ConversationMenuRegistry.register(new ConversationMenuRegistry.Contributor() {
            @Override
            public void appendItems(List<Object> items, Object menuView, Context context, String convId, Object row) {
                if (context == null || convId == null || convId.isEmpty() || convId.startsWith("group_")) return;
                if (!isOfficialAccount(context, convId)) return;
                try {
                    boolean vi = ZaloEnv.isVietnamese(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES, context);
                    boolean dark = ZaloUi.isDarkMode(context, null);
                    boolean globalHide = isOAMessagesHidden(context);
                    boolean allowed = isUidAllowlisted(context, convId);
                    boolean blocked = isUidBlocked(context, convId);
                    String label;
                    String iconName;
                    if (globalHide) {
                        label = allowed
                            ? (vi ? "Bỏ OA khỏi danh sách giữ lại" : "Remove OA from Allowlist")
                            : (vi ? "Giữ lại OA quan trọng (Allowlist)" : "Keep OA visible (Allowlist)");
                        iconName = allowed ? "hide" : "shield";
                    } else {
                        label = blocked
                            ? (vi ? "Bỏ chặn riêng OA này" : "Unblock this OA")
                            : (vi ? "Ẩn & tắt tiếng riêng OA này" : "Hide & mute this OA");
                        iconName = blocked ? "unhide" : "notif_off";
                    }
                    Drawable icon = ZaloUi.zdsIcon(context, iconName, dark);
                    items.add(ConversationMenuRegistry.createItem(menuView, MENU_ITEM_OA_TOGGLE_ID, icon, label));
                } catch (Throwable failure) {
                    ZaxorLog.swallowedOnce(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES, "OfficialAccounts", "append OA menu failed", failure);
                }
            }

            @Override
            public boolean handleClick(int itemId, Object menuView, Context context, String convId, Object row) {
                if (itemId != MENU_ITEM_OA_TOGGLE_ID) return false;
                if (context == null || convId == null || convId.isEmpty()) return true;
                boolean vi = ZaloEnv.isVietnamese(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES, context);
                if (isOAMessagesHidden(context)) {
                    boolean nextAllow = !isUidAllowlisted(context, convId);
                    setUidAllowlisted(context, convId, nextAllow);
                    Toast.makeText(context,
                        nextAllow
                            ? (vi ? "Đã thêm OA vào danh sách giữ lại (Allowlist)" : "OA added to Allowlist")
                            : (vi ? "Đã bỏ OA khỏi danh sách giữ lại" : "OA removed from Allowlist"),
                        Toast.LENGTH_SHORT).show();
                } else {
                    boolean nextBlock = !isUidBlocked(context, convId);
                    setUidBlocked(context, convId, nextBlock);
                    Toast.makeText(context,
                        nextBlock
                            ? (vi ? "Đã ẩn & tắt tiếng riêng OA này" : "Hidden & muted this OA")
                            : (vi ? "Đã bỏ chặn riêng OA này" : "Unblocked this OA"),
                        Toast.LENGTH_SHORT).show();
                }
                return true;
            }
        });
    }

    /** Interactive OA Allowlist &amp; Per-OA Block manager dialog opened from X0R Settings. */
    public static void showAllowlistManager(Context context, boolean darkMode, boolean vi) {
        Activity activity = ZaloEnv.activityOf(context);
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        SharedPreferences prefs = ZaxorPrefs.of(activity);
        String account = ZaloEnv.currentAccount(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES);
        Set<String> allowed = allowlistedUids(prefs, account);
        Set<String> blocked = blockedUids(prefs, account);

        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        int pad = ZaloUi.px(activity, 18);
        body.setPadding(pad, ZaloUi.px(activity, 10), pad, ZaloUi.px(activity, 6));

        CheckBox cbAllowMode = new CheckBox(activity);
        cbAllowMode.setText(vi
            ? "Bật chế độ Allowlist (giữ lại OA quan trọng dù đang Ẩn OA)"
            : "Enable Allowlist mode (keep essential OAs visible even when Hide OA is ON)");
        cbAllowMode.setChecked(ZaxorPrefs.rawBool(activity, ZaxorPrefs.OA_ALLOWLIST_MODE, false));
        ZaloUi.styleDialogCheckBox(cbAllowMode, activity, darkMode);
        body.addView(cbAllowMode);

        CheckBox cbVnBanks = new CheckBox(activity);
        cbVnBanks.setText(vi
            ? "Tự động giữ Ngân hàng VN, EVN/Điện lực, Cấp nước, VNeID, BHXH"
            : "Auto-keep VN Banks, EVN/Power, Water, VNeID & Social Insurance");
        cbVnBanks.setChecked(ZaxorPrefs.rawBool(activity, ZaxorPrefs.OA_ALLOWLIST_VN_BANKS, true));
        ZaloUi.styleDialogCheckBox(cbVnBanks, activity, darkMode);
        body.addView(cbVnBanks);

        TextView kwLabel = ZaloUi.text(activity,
            vi ? "Từ khóa OA giữ lại thêm (ngăn cách dấu phẩy):"
                : "Extra OA allowlist keywords (comma-separated):", darkMode);
        kwLabel.setPadding(0, ZaloUi.px(activity, 10), 0, ZaloUi.px(activity, 4));
        body.addView(kwLabel);

        EditText kwInput = new EditText(activity);
        kwInput.setHint(vi ? "VD: Giao Hàng Nhanh, Grab, Trường học..." : "e.g. Shipping, School, Clinic...");
        kwInput.setText(prefs.getString(ZaxorPrefs.OA_ALLOWLIST_KEYWORDS, ""));
        ZaloUi.styleDialogEditText(kwInput, activity, darkMode);
        body.addView(kwInput);

        TextView stats = ZaloUi.text(activity,
            vi ? ("Đã chọn thủ công qua nhấn giữ: " + allowed.size() + " OA giữ lại • " + blocked.size() + " OA chặn riêng")
                : ("Manual long-press rules: " + allowed.size() + " allowlisted • " + blocked.size() + " blocked"),
            darkMode);
        stats.setTextColor(ZaloUi.secondaryText(darkMode));
        stats.setPadding(0, ZaloUi.px(activity, 10), 0, 0);
        body.addView(stats);

        ScrollView scroll = new ScrollView(activity);
        scroll.addView(body);

        new AlertDialog.Builder(activity,
                darkMode ? android.R.style.Theme_DeviceDefault_Dialog_Alert : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
            .setTitle(vi ? "Quản lý OA Allowlist & Chặn riêng" : "OA Allowlist & Selective Block")
            .setView(scroll)
            .setPositiveButton(vi ? "Lưu" : "Save", (d, w) -> {
                String rawKw = kwInput.getText() == null ? "" : kwInput.getText().toString().trim();
                prefs.edit()
                    .putBoolean(ZaxorPrefs.OA_ALLOWLIST_MODE, cbAllowMode.isChecked())
                    .putBoolean(ZaxorPrefs.OA_ALLOWLIST_VN_BANKS, cbVnBanks.isChecked())
                    .putString(ZaxorPrefs.OA_ALLOWLIST_KEYWORDS, rawKw)
                    .apply();
                refreshOAMessages();
                Toast.makeText(activity,
                    vi ? "Đã cập nhật bộ lọc OA" : "OA filter rules updated",
                    Toast.LENGTH_SHORT).show();
            })
            .setNeutralButton(vi ? "Xóa chọn thủ công" : "Clear manual rules", (d, w) -> {
                prefs.edit()
                    .remove(oaAllowKey(account))
                    .remove(oaBlockedKey(account))
                    .apply();
                refreshOAMessages();
                Toast.makeText(activity,
                    vi ? "Đã xóa danh sách OA chọn thủ công" : "Cleared manual OA rules",
                    Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton(vi ? "Đóng" : "Cancel", null)
            .show();
    }
}
