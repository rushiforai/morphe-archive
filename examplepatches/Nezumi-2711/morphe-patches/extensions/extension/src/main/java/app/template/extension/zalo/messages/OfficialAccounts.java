package app.template.extension.zalo.messages;

import android.app.Notification;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.shared.ZaloEnv;

/** Hides and auto-mutes Official Account conversations in the Messages tab and drops their notifications while muted. */
public final class OfficialAccounts {
    private OfficialAccounts() { }

    private static final Object OA_LOCK = new Object();

    private static final HashMap<String, Long> OA_ATTEMPTS = new HashMap<>();

    public static void setOAMessagesHidden(Context context, boolean hidden) {
        if (context == null || isOAMessagesHidden(context) == hidden) return;
        NezumiPrefs.of(context).edit()
            .putBoolean(NezumiPrefs.HIDE_OA_MESSAGES, hidden).apply();
        refreshOAMessages();
    }

    public static void setOAMessagesMuted(Context context, boolean muted) {
        if (context == null || isOAMessagesMuted(context) == muted) return;
        NezumiPrefs.of(context).edit()
            .putBoolean(NezumiPrefs.MUTE_OA_MESSAGES, muted).apply();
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

    // Reflection lookups cached for the per-message notification hook; null until resolved.
    private static volatile java.lang.reflect.Method officialFlagMethod;
    private static volatile java.lang.reflect.Method profileCacheMethod;
    private static volatile java.lang.reflect.Method messageThreadMethod;

    private static boolean hasOfficialFlag(Object profile) {
        if (profile == null) return false;
        try {
            java.lang.reflect.Method flag = officialFlagMethod;
            if (flag == null || !flag.getDeclaringClass().isInstance(profile)) {
                flag = profile.getClass().getMethod("F2");
                officialFlagMethod = flag;
            }
            return Boolean.TRUE.equals(flag.invoke(profile));
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES, "OfficialAccounts", "official flag unavailable (F2)", failure);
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
            NezumiLog.swallowedOnce(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES, "OfficialAccounts", "profile cache lookup unavailable (aak.l)", failure);
            return null;
        }
    }

    private static String conversationUid(Object conversation) {
        try {
            return (String) conversation.getClass().getField("b").get(conversation);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES, "OfficialAccounts", "conversation uid unavailable (field b)", failure);
            return null;
        }
    }

    private static Object conversationProfile(Object conversation) {
        try {
            return conversation.getClass().getField("a").get(conversation);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES, "OfficialAccounts", "conversation profile unavailable (field a)", failure);
            return null;
        }
    }

    /**
     * Shared OA test for the Messages list and the notification hook.
     * An incoming message for an uncached sender makes Zalo's notification processor
     * (aak.n) cache a blank ContactProfile whose type is 0, so a single profile source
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
        Set<String> known = context == null ? null : NezumiPrefs.of(context).getStringSet(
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
            NezumiLog.swallowedOnce(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES, "OfficialAccounts", "message thread uid unavailable (K1)", failure);
            return null;
        }
    }

    /**
     * Hook at the start of Zalo's chat-notification entry (e94.f). Returns true to drop the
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
            Set<String> stored = NezumiPrefs.of(context).getStringSet(oaKnownKey(account), null);
            return isOfficialAccount(uid, stored, profile);
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES, "OfficialAccounts", "notification OA check failed", failure);
            return false;
        }
    }

    /** Zalo's own promotion accounts, as {@link #isPromoSender} normalizes a title. */
    private static final Set<String> PROMO_SENDERS = new HashSet<>(Arrays.asList(
        "zstyle", "zbusiness", "zalostyle", "zalobusiness", "zalozstyle", "zalozbusiness"));

    /** Group chats and calls keep notifying even when their title is a promotion account's name. */
    private static final Set<String> NEVER_PROMO_TYPES = new HashSet<>(Arrays.asList(
        "chat_group", "group_reaction", "incoming_call", "incall", "miss_call_zalo", "miss_call_native",
        "miss_call_stranger_zalo", "miss_call_stranger_native"));

    /** True when {@code title} is the name of zStyle or zBusiness, ignoring case, spaces and punctuation. */
    static boolean isPromoSender(String type, CharSequence title) {
        if (title == null || (type != null && NEVER_PROMO_TYPES.contains(type))) return false;
        return PROMO_SENDERS.contains(title.toString().toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N}]", ""));
    }

    /**
     * Hook where Zalo posts every notification (pzu.f), for those that do not pass
     * {@link #shouldSuppressNotification}: refreshed chat notifications and server pushes that carry
     * their own title. Any failure shows the notification.
     */
    public static boolean shouldSuppressPost(Notification notification) {
        try {
            Bundle extras = notification == null ? null : notification.extras;
            if (extras == null) return false;
            Context context = ZaloEnv.appContext(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES);
            if (context == null || !isOAMessagesMuted(context)) return false;
            String type = extras.getString("EXTRA_KEY_TYPE");
            boolean suppress = isPromoSender(type, extras.getCharSequence(Notification.EXTRA_TITLE));
            // The sub type of a 1-1 chat notification is the conversation uid.
            if (!suppress && ("chat_1_1".equals(type) || "hidden".equals(type))) {
                suppress = isOfficialAccount(context, extras.getString("EXTRA_KEY_SUB_TYPE"));
            }
            if (suppress) {
                NezumiLog.i(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES, "OfficialAccounts",
                    "notification suppressed at post, type=" + type);
            }
            return suppress;
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES, "OfficialAccounts", "post OA check failed", failure);
            return false;
        }
    }

    private static String oaKnownKey(String account) {
        return NezumiPrefs.OA_KNOWN_UIDS + (account == null ? "" : account);
    }

    public static List filterOfficialAccounts(List items) {
        Context context = ZaloEnv.appContext(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES);
        if (context == null || items == null) return items;
        boolean hide = isOAMessagesHidden(context);
        boolean mute = isOAMessagesMuted(context);
        String account = ZaloEnv.currentAccount(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES);
        if (!mute) unmuteTrackedOfficialAccounts(context, account);
        if (!hide && !mute) return items;
        ArrayList filtered = hide ? new ArrayList(items.size()) : null;
        SharedPreferences prefs = NezumiPrefs.of(context);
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
                NezumiLog.swallowedOnce(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES, "OfficialAccounts", "conversation filtering failed for an item", failure);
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
        return NezumiPrefs.OA_MUTED_UIDS + account;
    }

    private static Set<String> trackedOfficialAccounts(Context context, String account) {
        Set<String> stored = NezumiPrefs.of(context)
            .getStringSet(oaMutedKey(account), null);
        return stored == null ? new HashSet<>() : new HashSet<>(stored);
    }

    private static void storeTrackedOfficialAccounts(Context context, String account, Set<String> uids) {
        SharedPreferences.Editor editor = NezumiPrefs.of(context).edit();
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
            NezumiLog.swallowedOnce(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES, "OfficialAccounts", "mute target uid unavailable (field b)", failure);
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
                NezumiLog.i(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES, "OfficialAccounts", "Permanent mute dispatched");
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.w(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES, "OfficialAccounts", "Automatic mute unavailable", failure);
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
                NezumiLog.i(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES, "OfficialAccounts", "Unmute dispatched");
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.w(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES, "OfficialAccounts", "Automatic unmute unavailable", failure);
        }
        if (changed) storeTrackedOfficialAccounts(context, account, tracked);
    }

    public static boolean isOAMessagesHidden(Context context) {
        return NezumiPrefs.bool(context, NezumiPrefs.HIDE_OA_MESSAGES, true);
    }

    public static boolean isOAMessagesMuted(Context context) {
        return NezumiPrefs.bool(context, NezumiPrefs.MUTE_OA_MESSAGES, true);
    }
}
