/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.messages;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/** Hides and auto-mutes Official Account conversations in the Messages tab and drops their notifications while muted. */
public final class OfficialAccounts {
    private OfficialAccounts() { }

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

    // Reflection lookups cached for the per-message notification hook; null until resolved.
    private static volatile java.lang.reflect.Method officialFlagMethod;
    private static volatile java.lang.reflect.Method profileCacheMethod;
    private static volatile java.lang.reflect.Method messageThreadMethod;

    /** Replaced at patch time with ContactProfile's exact isOfficialAccount()Z method name (F2 in 26.12.01). */
    static String officialFlagMethodName() {
        return "F2";
    }

    private static boolean hasOfficialFlag(Object profile) {
        if (profile == null) return false;
        String methodName = officialFlagMethodName();
        try {
            java.lang.reflect.Method flag = officialFlagMethod;
            if (flag == null || !flag.getDeclaringClass().isInstance(profile)) {
                flag = profile.getClass().getMethod(methodName);
                officialFlagMethod = flag;
            }
            return Boolean.TRUE.equals(flag.invoke(profile));
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            ZaxorLog.swallowedOnce(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES, "OfficialAccounts", "official flag unavailable (" + methodName + ")", failure);
            return false;
        }
    }

    private static Object cachedProfile(String uid) {
        try {
            java.lang.reflect.Method lookup = profileCacheMethod;
            if (lookup == null) {
                lookup = Class.forName("aak").getMethod("l", String.class);
                profileCacheMethod = lookup;
            }
            return lookup.invoke(null, uid);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            ZaxorLog.swallowedOnce(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES, "OfficialAccounts", "profile cache lookup unavailable (aak.l)", failure);
            return null;
        }
    }

    private static String conversationUid(Object conversation) {
        try {
            return (String) conversation.getClass().getField("b").get(conversation);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            ZaxorLog.swallowedOnce(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES, "OfficialAccounts", "conversation uid unavailable (field b)", failure);
            return null;
        }
    }

    private static Object conversationProfile(Object conversation) {
        try {
            return conversation.getClass().getField("a").get(conversation);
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
            java.lang.reflect.Method thread = messageThreadMethod;
            if (thread == null || !thread.getDeclaringClass().isInstance(message)) {
                thread = message.getClass().getMethod("K1");
                messageThreadMethod = thread;
            }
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
        try {
            if (message == null) return false;
            Context context = ZaloEnv.appContext(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES);
            if (context == null || !isOAMessagesMuted(context)) return false;
            String uid = messageThreadUid(message);
            if (uid == null || uid.isEmpty() || uid.startsWith("group_")) return false;
            String account = ZaloEnv.currentAccount(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES);
            if (uid.equals(account)) return false;
            migrateStaleOaCacheIfNeeded(context, account);
            Set<String> stored = ZaxorPrefs.of(context).getStringSet(oaKnownKey(account), null);
            return isOfficialAccount(uid, stored, profile);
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
        Context context = ZaloEnv.appContext(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES);
        if (context == null || items == null) return items;
        // Let the user peek at OA chats when they explicitly tapped the "OA" inbox filter chip.
        boolean hide = isOAMessagesHidden(context) && InboxFilter.activeMode() != InboxFilter.Mode.OA;
        boolean mute = isOAMessagesMuted(context);
        String account = ZaloEnv.currentAccount(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES);
        migrateStaleOaCacheIfNeeded(context, account);
        if (!mute) unmuteTrackedOfficialAccounts(context, account);
        if (!hide && !mute) return items;
        ArrayList filtered = hide ? new ArrayList(items.size()) : null;
        SharedPreferences prefs = ZaxorPrefs.of(context);
        Set<String> known = knownOfficialAccounts(prefs, account);
        boolean learned = false;
        for (Object item : items) {
            boolean official = false;
            try {
                if (item != null && Class.forName("g74").isInstance(item)) {
                    Object conversation = item.getClass().getField("f").get(item);
                    String uid = conversation == null ? null : conversationUid(conversation);
                    official = conversation != null
                        && isOfficialAccount(uid, known, conversationProfile(conversation));
                    if (official && known.add(uid)) learned = true;
                    if (official && mute) muteOfficialAccount(context, account, conversation);
                }
            } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
                ZaxorLog.swallowedOnce(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES, "OfficialAccounts", "conversation filtering failed for an item", failure);
            }
            if (hide && !official) filtered.add(item);
        }
        if (learned) prefs.edit().putStringSet(oaKnownKey(account), known).apply();
        return hide ? filtered : items;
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
        Object dispatcher = Class.forName("oj7").getMethod("e").invoke(null);
        return dispatcher.getClass().getField("d").get(dispatcher);
    }

    private static void muteOfficialAccount(Context context, String account, Object conversation) {
        String uid;
        try {
            uid = (String) conversation.getClass().getField("b").get(conversation);
        } catch (ReflectiveOperationException | RuntimeException failure) {
            ZaxorLog.swallowedOnce(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES, "OfficialAccounts", "mute target uid unavailable (field b)", failure);
            return;
        }
        if (uid == null || uid.isEmpty()) return;
        if (account == null || account.isEmpty() || uid.equals(account)) return;
        if (!claimOAAttempt("m:" + account + ":" + uid)) return;
        try {
            Object dispatcher = Class.forName("oj7").getMethod("e").invoke(null);
            Object nativeRepository = dispatcher.getClass().getField("d").get(dispatcher);
            Object existing = nativeRepository.getClass().getMethod("b", String.class).invoke(nativeRepository, uid);
            if (existing == null || existing.getClass().getField("d").getLong(existing) >= 0
                    || existing.getClass().getField("e").getInt(existing) != 0) {
                Class<?> itemClass = Class.forName(
                    "com.zing.zalo.comm.mutechatsetting.data.model.MuteSettingItem");
                Object item = itemClass.getConstructor(int.class, int.class, long.class, long.class,
                    String.class).newInstance(1, 0, System.currentTimeMillis(), -1L, uid);
                Class<?> trackingClass = Class.forName("ejh");
                Object tracking = Enum.valueOf((Class) trackingClass, "TAB_MSG");
                Class<?> entryClass = Class.forName("dhh");
                Object entry = Enum.valueOf((Class) entryClass, "MUTE_SHEET");
                Class<?> eventClass = Class.forName("zo");
                Object event = eventClass.getConstructor(itemClass, trackingClass, entryClass)
                    .newInstance(item, tracking, entry);
                Object flow = dispatcher.getClass().getMethod("a0", Object.class)
                    .invoke(dispatcher, event);
                ZaloEnv.collectNativeFlow(flow);
                Set<String> tracked = trackedOfficialAccounts(context, account);
                if (tracked.add(uid)) storeTrackedOfficialAccounts(context, account, tracked);
                ZaxorLog.i(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES, "OfficialAccounts", "Permanent mute dispatched");
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            ZaxorLog.w(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES, "OfficialAccounts", "Automatic mute unavailable", failure);
        }
    }

    private static void unmuteTrackedOfficialAccounts(Context context, String account) {
        if (account == null || account.isEmpty()) return;
        Set<String> tracked = trackedOfficialAccounts(context, account);
        if (tracked.isEmpty()) return;
        boolean changed = false;
        try {
            Object nativeRepository = nativeMuteRepository();
            java.lang.reflect.Method lookup = nativeRepository.getClass().getMethod("b", String.class);
            for (String uid : new ArrayList<>(tracked)) {
                // Native success removes the uid from the mute map, so null confirms the unmute.
                if (lookup.invoke(nativeRepository, uid) == null) {
                    tracked.remove(uid);
                    changed = true;
                    continue;
                }
                if (!claimOAAttempt("u:" + account + ":" + uid)) continue;
                Object useCase = Class.forName("oj7").getMethod("i").invoke(null);
                Class<?> trackingClass = Class.forName("ejh");
                Object tracking = Enum.valueOf((Class) trackingClass, "TAB_MSG");
                Object event = Class.forName("ptl").getConstructor(String.class, int.class, trackingClass)
                    .newInstance(uid, 1, tracking);
                Object flow = useCase.getClass().getMethod("a0", Object.class).invoke(useCase, event);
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
        return ZaxorPrefs.bool(context, ZaxorPrefs.HIDE_OA_MESSAGES, true);
    }

    public static boolean isOAMessagesMuted(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.MUTE_OA_MESSAGES, true);
    }
}
