/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketFriendMuteStore.java
// Java / Android API 26+ / Atomic per-friend feed & notification mute store + FCM sender filter

package app.zaxor.extension.locket;

import android.app.Notification;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Persists per-friend local feed-mute and push-notification-mute flags alongside synced friend
 * directory metadata in {@code files/locket_patches_friend_mutes.json}, seeds offline friend names
 * from Locket's {@code SharedPreferences("DATA", 0)}, and filters incoming FCM notifications live.
 */
@SuppressWarnings("unused")
public final class LocketFriendMuteStore {

    static final String FILE_NAME = "locket_patches_friend_mutes.json";
    private static final int SCHEMA_VERSION = 1;
    private static final int MAX_FRIENDS_CAP = 5000;
    private static final int MAX_GROUP_USERS_SCAN = 200;
    private static final String[] DIRECT_SENDER_UID_KEYS = new String[]{
            "user",
            "user_uid",
            "userId",
            "sender",
            "sender_uid",
            "senderUid",
            "author_uid",
            "from_uid"
    };

    private static final Object LOCK = new Object();
    private static final Object IO_LOCK = new Object();

    private static volatile File storeDir;
    private static boolean loaded;
    private static boolean prefsSeeded;
    private static final Map<String, MutableFriend> ENTRIES = new LinkedHashMap<>();

    private static volatile Set<String> feedMutedUidsSnapshot = Collections.emptySet();
    private static volatile Set<String> notifMutedUidsSnapshot = Collections.emptySet();
    private static volatile Set<String> notifMutedDisplayNamesLowerSnapshot = Collections.emptySet();
    private static volatile String feedMutedStartupJsonSnapshot = "[]";

    private LocketFriendMuteStore() {
    }

    /** Immutable snapshot of a known or muted friend entry for UI rendering and export resolution. */
    public static final class FriendEntry {
        public final String uid;
        public final String name;
        public final String username;
        public final boolean muteFeed;
        public final boolean muteNotif;

        public FriendEntry(String uid, String name, String username, boolean muteFeed, boolean muteNotif) {
            this.uid = uid != null ? uid : "";
            this.name = name != null ? name : "";
            this.username = username != null ? username : "";
            this.muteFeed = muteFeed;
            this.muteNotif = muteNotif;
        }

        public boolean isMuted() {
            return muteFeed || muteNotif;
        }

        public String displayLabel() {
            if (!name.isEmpty()) {
                return name;
            }
            if (!username.isEmpty()) {
                return "@" + username;
            }
            return uid;
        }
    }

    private static final class MutableFriend {
        final String uid;
        String name;
        String username;
        boolean muteFeed;
        boolean muteNotif;

        MutableFriend(String uid, String name, String username, boolean muteFeed, boolean muteNotif) {
            this.uid = uid;
            this.name = name != null ? name : "";
            this.username = username != null ? username : "";
            this.muteFeed = muteFeed;
            this.muteNotif = muteNotif;
        }

        FriendEntry toEntry() {
            return new FriendEntry(uid, name, username, muteFeed, muteNotif);
        }
    }

    /**
     * Loads {@code files/locket_patches_friend_mutes.json} once and seeds friend directory names
     * and usernames from {@code SharedPreferences("DATA", 0)} without overwriting mute flags.
     */
    public static void init(Context context) {
        if (context == null) {
            return;
        }
        Context app = context.getApplicationContext();
        Context effective = app != null ? app : context;
        File dir = effective.getFilesDir();
        boolean needPrefsSeed = false;
        synchronized (LOCK) {
            if (dir != null && !dir.equals(storeDir)) {
                storeDir = dir;
                loaded = false;
                prefsSeeded = false;
                ENTRIES.clear();
            }
            ensureLoadedLocked();
            if (!prefsSeeded) {
                prefsSeeded = true;
                needPrefsSeed = true;
            }
        }
        if (needPrefsSeed) {
            seedFromStockDataPrefs(effective);
        }
    }

    /** Package-private hook for deterministic JVM unit tests without an Android {@link Context}. */
    static void initDir(File dir) {
        synchronized (LOCK) {
            storeDir = dir;
            loaded = false;
            prefsSeeded = false;
            ENTRIES.clear();
            ensureLoadedLocked();
            rebuildSnapshotsLocked();
        }
    }

    private static void seedFromStockDataPrefs(Context context) {
        if (context == null || LocketPatchesSettings.isIsolatedProcess()) {
            return;
        }
        try {
            SharedPreferences dataPrefs = context.getSharedPreferences("DATA", 0);
            if (dataPrefs == null) {
                return;
            }
            String upper = dataPrefs.getString("FRIENDS_OBJECTS", null);
            String lower = dataPrefs.getString("friends_objects", null);
            synchronized (LOCK) {
                ensureLoadedLocked();
                boolean changed = false;
                if (upper != null && !upper.trim().isEmpty()) {
                    changed |= mergeFriendsArrayLocked(upper);
                }
                if (lower != null && !lower.trim().isEmpty() && !lower.equals(upper)) {
                    changed |= mergeFriendsArrayLocked(lower);
                }
                if (changed) {
                    rebuildSnapshotsLocked();
                    if (hasAnyMutedLocked()) {
                        persistSyncLocked();
                    }
                }
            }
        } catch (RuntimeException ex) {
            LocketPatchesLogger.debug("FriendMute", "DATA SharedPreferences seed skipped: " + ex.getMessage());
        }
    }

    /**
     * Parses a friend directory JSON array pushed from {@code FriendsProvider} over
     * {@code locket:friends:<json>} ({@code [{ uid, first_name, last_name, username }]} or
     * {@code [{ u, n, h }]}), updating cached names/handles and persisting cleanly if changed.
     */
    public static void onFriendsSyncedFromJs(String rawFriendsArrayJson) {
        if (rawFriendsArrayJson == null || rawFriendsArrayJson.trim().isEmpty()) {
            return;
        }
        ensureContextFallbackIfNeeded();
        String updatedFeedJson = null;
        synchronized (LOCK) {
            ensureLoadedLocked();
            String beforeFeedJson = feedMutedStartupJsonSnapshot;
            if (mergeFriendsArrayLocked(rawFriendsArrayJson)) {
                rebuildSnapshotsLocked();
                persistSyncLocked();
                if (!feedMutedStartupJsonSnapshot.equals(beforeFeedJson)) {
                    updatedFeedJson = feedMutedStartupJsonSnapshot;
                }
                LocketPatchesLogger.debug("FriendMute",
                        "Synced friend directory (" + ENTRIES.size() + " friends)");
            }
        }
        if (updatedFeedJson != null) {
            LocketJsChannel.emitJson("friends", updatedFeedJson);
        }
    }

    /**
     * Returns all known and muted friends sorted with muted entries first, then alphabetically by
     * display name / username / UID.
     */
    public static List<FriendEntry> getAllFriends(Context context) {
        if (context != null) {
            init(context);
        } else {
            ensureLoadedIfNeeded();
        }
        List<FriendEntry> list;
        synchronized (LOCK) {
            ensureLoadedLocked();
            list = new ArrayList<>(ENTRIES.size());
            for (MutableFriend mf : ENTRIES.values()) {
                list.add(mf.toEntry());
            }
        }
        Collections.sort(list, new Comparator<FriendEntry>() {
            @Override
            public int compare(FriendEntry a, FriendEntry b) {
                boolean aMuted = a.isMuted();
                boolean bMuted = b.isMuted();
                if (aMuted != bMuted) {
                    return aMuted ? -1 : 1;
                }
                String aKey = sortKey(a);
                String bKey = sortKey(b);
                int cmp = aKey.compareToIgnoreCase(bKey);
                if (cmp != 0) {
                    return cmp;
                }
                int uCmp = a.username.compareToIgnoreCase(b.username);
                if (uCmp != 0) {
                    return uCmp;
                }
                return a.uid.compareTo(b.uid);
            }
        });
        return list;
    }

    private static String sortKey(FriendEntry entry) {
        if (!entry.name.isEmpty()) {
            return entry.name;
        }
        if (!entry.username.isEmpty()) {
            return entry.username;
        }
        return entry.uid;
    }

    /**
     * Resolves a friend's display name (or {@code "@" + username}, or {@code null} when unknown).
     * Safe to invoke with {@code context == null} when already initialized.
     */
    public static String resolveDisplayName(Context context, String uid) {
        if (uid == null) {
            return null;
        }
        String cleanUid = uid.trim();
        if (cleanUid.isEmpty()) {
            return null;
        }
        if (context != null) {
            init(context);
        } else {
            ensureLoadedIfNeeded();
        }
        synchronized (LOCK) {
            ensureLoadedLocked();
            MutableFriend mf = ENTRIES.get(cleanUid);
            if (mf == null) {
                return null;
            }
            if (!mf.name.isEmpty()) {
                return mf.name;
            }
            if (!mf.username.isEmpty()) {
                return "@" + mf.username;
            }
            return null;
        }
    }

    /**
     * Updates mute flags for {@code uid}, persists atomically via temp-file + rename, refreshes
     * volatile sets, and pushes the live feed-mute UID list to JS via {@link LocketJsChannel}.
     */
    public static void setMuteFlags(
            Context context,
            String uid,
            String name,
            String username,
            boolean muteFeed,
            boolean muteNotif
    ) {
        if (uid == null) {
            return;
        }
        String cleanUid = uid.trim();
        if (cleanUid.isEmpty()) {
            return;
        }
        String cleanName = trimOrEmpty(name);
        String cleanUsername = stripLeadingAt(username);
        if (context != null) {
            init(context);
        }
        String startupJson;
        int feedCount;
        int notifCount;
        synchronized (LOCK) {
            ensureLoadedLocked();
            MutableFriend mf = ENTRIES.get(cleanUid);
            if (mf == null) {
                if (ENTRIES.size() >= MAX_FRIENDS_CAP && !muteFeed && !muteNotif) {
                    return;
                }
                mf = new MutableFriend(cleanUid, cleanName, cleanUsername, muteFeed, muteNotif);
                ENTRIES.put(cleanUid, mf);
            } else {
                if (!cleanName.isEmpty()) {
                    mf.name = cleanName;
                }
                if (!cleanUsername.isEmpty()) {
                    mf.username = cleanUsername;
                }
                mf.muteFeed = muteFeed;
                mf.muteNotif = muteNotif;
            }
            rebuildSnapshotsLocked();
            persistSyncLocked();
            startupJson = feedMutedStartupJsonSnapshot;
            feedCount = feedMutedUidsSnapshot.size();
            notifCount = notifMutedUidsSnapshot.size();
        }
        LocketJsChannel.emitJson("friends", startupJson);
        LocketPatchesLogger.info("FriendMute",
                "Updated friend mute flags (feedMuted=" + feedCount + ", notifMuted=" + notifCount + ")");
    }

    /** Clears {@code muteFeed} and {@code muteNotif} on all entries, persists atomically, and emits {@code "[]"}. */
    public static void clearAllMutes(Context context) {
        if (context != null) {
            init(context);
        }
        synchronized (LOCK) {
            ensureLoadedLocked();
            for (MutableFriend mf : ENTRIES.values()) {
                mf.muteFeed = false;
                mf.muteNotif = false;
            }
            rebuildSnapshotsLocked();
            persistSyncLocked();
        }
        LocketJsChannel.emitJson("friends", "[]");
        LocketPatchesLogger.info("FriendMute", "Cleared all friend feed and notification mutes");
    }

    public static int getFeedMutedCount(Context context) {
        if (context != null) {
            init(context);
        } else {
            ensureLoadedIfNeeded();
        }
        return feedMutedUidsSnapshot.size();
    }

    public static int getNotifMutedCount(Context context) {
        if (context != null) {
            init(context);
        } else {
            ensureLoadedIfNeeded();
        }
        return notifMutedUidsSnapshot.size();
    }

    /** Returns a JSON array string (e.g. {@code "[]"} or {@code "[\"uid1\",\"uid2\"]"}) of feed-muted UIDs. */
    public static String buildFeedMutedUidsStartupJson() {
        ensureLoadedIfNeeded();
        return feedMutedStartupJsonSnapshot;
    }

    /** Single-local-register overload for Native 2.5.0 {@code WidgetPushService.onMessageReceived}. */
    public static boolean shouldSuppressRemoteMessage(
            Context context,
            Map<String, String> data
    ) {
        return shouldSuppressRemoteMessage(context, data, null);
    }

    /**
     * Hooked at index 0 of {@code NotificationHandler.onMessageReceived(RemoteMessage)} to drop
     * incoming FCM notifications sent by notification-muted friends while honoring
     * {@link LocketPatchOption#FRIEND_MUTE_ALLOW_DMS}.
     */
    public static boolean shouldSuppressRemoteMessage(
            Context context,
            Map<String, String> data,
            String notifTitle
    ) {
        if (!LocketPatchesSettings.isApplied(LocketPatchFeature.FRIEND_NOTIF_MUTE)
                || !LocketPatchesSettings.isActive(LocketPatchFeature.FRIEND_NOTIF_MUTE)) {
            return false;
        }
        if (context != null && (!loaded || !prefsSeeded)) {
            init(context);
        } else {
            ensureLoadedIfNeeded();
        }
        Set<String> mutedUids = notifMutedUidsSnapshot;
        Set<String> mutedNamesLower = notifMutedDisplayNamesLowerSnapshot;
        if (mutedUids.isEmpty() && mutedNamesLower.isEmpty()) {
            return false;
        }
        boolean allowDms = LocketPatchesSettings.getOptionBoolean(LocketPatchOption.FRIEND_MUTE_ALLOW_DMS);
        String reason = matchMutedSenderReason(data, notifTitle, mutedUids, mutedNamesLower, allowDms);
        if (reason != null) {
            String rawType = getMapString(data, "type");
            LocketPatchesLogger.debug("FriendMute",
                    "Suppressed FCM notification type=" + (rawType.isEmpty() ? "<none>" : rawType)
                            + " match=" + reason);
            return true;
        }
        return false;
    }

    /**
     * Hooked inside Firebase Messaging's background/killed notification display helper right before
     * {@code NotificationManager.notify}. Returns {@code null} to suppress notifications from muted
     * friends when the app is killed, or returns {@code notification} untouched when allowed.
     */
    public static Notification filterBackgroundNotification(Notification notification) {
        if (notification == null) {
            return null;
        }
        Context ctx = LocketPatchesSettings.getAppContext();
        if (ctx != null) {
            LocketPatchesSettings.init(ctx);
        }
        if (!LocketPatchesSettings.isApplied(LocketPatchFeature.FRIEND_NOTIF_MUTE)
                || !LocketPatchesSettings.isActive(LocketPatchFeature.FRIEND_NOTIF_MUTE)) {
            return notification;
        }
        if (ctx != null && (!loaded || !prefsSeeded)) {
            init(ctx);
        } else {
            ensureLoadedIfNeeded();
        }
        Set<String> mutedNamesLower = notifMutedDisplayNamesLowerSnapshot;
        if (mutedNamesLower.isEmpty()) {
            return notification;
        }
        Bundle extras = notification.extras;
        if (extras == null) {
            return notification;
        }
        CharSequence titleCs = extras.getCharSequence(Notification.EXTRA_TITLE);
        CharSequence convCs = extras.getCharSequence(Notification.EXTRA_CONVERSATION_TITLE);
        String title = titleCs != null ? titleCs.toString().trim() : "";
        if (title.isEmpty() && convCs != null) {
            title = convCs.toString().trim();
        }
        if (title.isEmpty()) {
            return notification;
        }
        boolean allowDms = LocketPatchesSettings.getOptionBoolean(LocketPatchOption.FRIEND_MUTE_ALLOW_DMS);
        if (allowDms && title.startsWith("\uD83D\uDCAC ")) {
            return notification;
        }
        if (matchesDisplayNameTitle(title, mutedNamesLower)) {
            LocketPatchesLogger.debug("FriendMute", "Suppressed background FCM notification for muted friend");
            return null;
        }
        return notification;
    }

    /**
     * Pure deterministic FCM sender-matching predicate shared by {@link #shouldSuppressRemoteMessage}
     * and JVM unit tests.
     */
    static boolean matchesMutedSender(
            Map<String, String> data,
            String notifTitle,
            Set<String> mutedUids,
            Set<String> mutedDisplayNamesLower,
            boolean allowDms
    ) {
        return matchMutedSenderReason(data, notifTitle, mutedUids, mutedDisplayNamesLower, allowDms) != null;
    }

    private static String matchMutedSenderReason(
            Map<String, String> data,
            String notifTitle,
            Set<String> mutedUids,
            Set<String> mutedDisplayNamesLower,
            boolean allowDms
    ) {
        boolean hasUids = mutedUids != null && !mutedUids.isEmpty();
        boolean hasNames = mutedDisplayNamesLower != null && !mutedDisplayNamesLower.isEmpty();
        if (!hasUids && !hasNames) {
            return null;
        }

        boolean isDm = isDirectMessagePayload(data);
        if (isDm && allowDms) {
            return null;
        }

        if (data != null && !data.isEmpty()) {
            // 1. Direct sender UID keys in data (Moments, Groups, Rollcall, reactions, DMs).
            if (hasUids) {
                for (String key : DIRECT_SENDER_UID_KEYS) {
                    String candidateUid = getMapString(data, key);
                    if (!candidateUid.isEmpty() && mutedUids.contains(candidateUid)) {
                        return "data." + key;
                    }
                }
            }

            // 2. groupUsers JSON array entry with "isSender": true (GroupsNotificationWorker).
            String groupUsersRaw = getMapString(data, "groupUsers");
            if (!groupUsersRaw.isEmpty() && groupUsersRaw.charAt(0) == '[') {
                String groupMatch = matchGroupUsersSender(groupUsersRaw, mutedUids, mutedDisplayNamesLower);
                if (groupMatch != null) {
                    return groupMatch;
                }
            }

            // 3. 1-on-1 conversationId "<uid>_<other>" or "<other>_<uid>" when allowDms is false.
            if (hasUids) {
                String convId = getMapString(data, "conversationId");
                if (!convId.isEmpty()) {
                    for (String uid : mutedUids) {
                        if (uid != null && !uid.isEmpty()
                                && (convId.startsWith(uid + "_") || convId.endsWith("_" + uid))) {
                            return "data.conversationId";
                        }
                    }
                }
            }
        }

        // 4. Display-name fallback on RemoteMessage.getNotification().getTitle() or notification_title.
        if (hasNames) {
            String candidateTitle = trimOrEmpty(notifTitle);
            if (candidateTitle.isEmpty()) {
                candidateTitle = getMapString(data, "notification_title");
            }
            if (!candidateTitle.isEmpty() && matchesDisplayNameTitle(candidateTitle, mutedDisplayNamesLower)) {
                return "notifTitle";
            }
        }

        return null;
    }

    static boolean isDirectMessagePayload(Map<String, String> data) {
        if (data == null || data.isEmpty()) {
            return false;
        }
        String type = getMapString(data, "type");
        if ("chat-message".equalsIgnoreCase(type) || "chat-reaction".equalsIgnoreCase(type)) {
            return true;
        }
        return !getMapString(data, "conversationId").isEmpty()
                && getMapString(data, "groupId").isEmpty();
    }

    private static String matchGroupUsersSender(
            String groupUsersRaw,
            Set<String> mutedUids,
            Set<String> mutedDisplayNamesLower
    ) {
        try {
            JSONArray arr = new JSONArray(groupUsersRaw);
            int limit = Math.min(arr.length(), MAX_GROUP_USERS_SCAN);
            for (int i = 0; i < limit; i++) {
                JSONObject item = arr.optJSONObject(i);
                if (item == null || !item.optBoolean("isSender", false)) {
                    continue;
                }
                if (mutedUids != null && !mutedUids.isEmpty()) {
                    String uid = firstNonEmpty(
                            item.optString("uid", ""),
                            item.optString("userId", ""),
                            item.optString("user_uid", ""),
                            item.optString("id", "")
                    );
                    if (!uid.isEmpty() && mutedUids.contains(uid)) {
                        return "data.groupUsers[isSender].uid";
                    }
                }
                if (mutedDisplayNamesLower != null && !mutedDisplayNamesLower.isEmpty()) {
                    String fullName = extractPersonName(item);
                    if (fullName.length() >= 2 && containsDisplayNameCaseInsensitive(mutedDisplayNamesLower, fullName)) {
                        return "data.groupUsers[isSender].name";
                    }
                }
            }
        } catch (JSONException ignored) {
            // Ignore malformed groupUsers JSON.
        }
        return null;
    }

    private static boolean matchesDisplayNameTitle(String candidateTitle, Set<String> mutedDisplayNamesLower) {
        String lowerTitle = candidateTitle.trim().toLowerCase(Locale.ROOT);
        if (lowerTitle.isEmpty()) {
            return false;
        }
        String chatPrefix = "\uD83D\uDCAC ";
        for (String rawName : mutedDisplayNamesLower) {
            if (rawName == null) {
                continue;
            }
            String name = rawName.trim().toLowerCase(Locale.ROOT);
            if (name.length() < 2) {
                continue;
            }
            if (lowerTitle.equals(name)
                    || lowerTitle.startsWith(name + " ")
                    || lowerTitle.startsWith(name + ":")) {
                return true;
            }
            if (lowerTitle.startsWith(chatPrefix + name)) {
                int afterIdx = chatPrefix.length() + name.length();
                if (afterIdx == lowerTitle.length()) {
                    return true;
                }
                char next = lowerTitle.charAt(afterIdx);
                if (!Character.isLetterOrDigit(next)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean containsDisplayNameCaseInsensitive(Set<String> namesSet, String target) {
        String lower = target.trim().toLowerCase(Locale.ROOT);
        if (namesSet.contains(lower)) {
            return true;
        }
        for (String entry : namesSet) {
            if (entry != null && entry.trim().equalsIgnoreCase(lower)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Exports a raw JSON object string of muted entries ({@code { "<uid>": { name, username, muteFeed, muteNotif } }}),
     * or {@code null} when no friends are currently muted.
     */
    public static String exportRawJson() {
        ensureLoadedIfNeeded();
        synchronized (LOCK) {
            ensureLoadedLocked();
            JSONObject mutedMap = new JSONObject();
            try {
                for (MutableFriend mf : ENTRIES.values()) {
                    if (!mf.muteFeed && !mf.muteNotif) {
                        continue;
                    }
                    JSONObject item = new JSONObject();
                    item.put("name", mf.name);
                    item.put("username", mf.username);
                    item.put("muteFeed", mf.muteFeed);
                    item.put("muteNotif", mf.muteNotif);
                    mutedMap.put(mf.uid, item);
                }
            } catch (JSONException ignored) {
                return null;
            }
            return mutedMap.length() == 0 ? null : mutedMap.toString();
        }
    }

    /**
     * Validates and atomically restores muted entries from backup JSON (accepting either the raw
     * {@code friends} map object returned by {@link #exportRawJson()} or a full {@code { v, friends }}
     * store wrapper), then pushes the updated feed-mute list to JS.
     */
    public static void importRawJson(Context context, String rawJson) {
        if (context != null) {
            init(context);
        }
        if (rawJson == null || rawJson.trim().isEmpty()) {
            return;
        }
        String trimmed = rawJson.trim();
        if ("null".equalsIgnoreCase(trimmed)) {
            clearAllMutes(context);
            return;
        }
        JSONObject root;
        try {
            root = new JSONObject(trimmed);
        } catch (JSONException ex) {
            LocketPatchesLogger.warn("FriendMute", "Invalid friendMutes backup JSON: " + ex.getMessage());
            return;
        }
        JSONObject mapObj = (root.has("v") && root.optJSONObject("friends") != null)
                ? root.optJSONObject("friends")
                : root;

        Map<String, MutableFriend> imported = new LinkedHashMap<>();
        Iterator<String> keys = mapObj.keys();
        while (keys.hasNext() && imported.size() < MAX_FRIENDS_CAP) {
            String uid = trimOrEmpty(keys.next());
            if (uid.isEmpty()) {
                continue;
            }
            JSONObject item = mapObj.optJSONObject(uid);
            if (item == null) {
                continue;
            }
            String name = trimOrEmpty(item.optString("name", ""));
            String username = stripLeadingAt(item.optString("username", ""));
            boolean muteFeed = item.optBoolean("muteFeed", false);
            boolean muteNotif = item.optBoolean("muteNotif", false);
            imported.put(uid, new MutableFriend(uid, name, username, muteFeed, muteNotif));
        }

        String startupJson;
        synchronized (LOCK) {
            ensureLoadedLocked();
            for (MutableFriend existing : ENTRIES.values()) {
                existing.muteFeed = false;
                existing.muteNotif = false;
            }
            for (MutableFriend inc : imported.values()) {
                MutableFriend existing = ENTRIES.get(inc.uid);
                if (existing != null) {
                    if (!inc.name.isEmpty()) {
                        existing.name = inc.name;
                    }
                    if (!inc.username.isEmpty()) {
                        existing.username = inc.username;
                    }
                    existing.muteFeed = inc.muteFeed;
                    existing.muteNotif = inc.muteNotif;
                } else {
                    ENTRIES.put(inc.uid, inc);
                }
            }
            rebuildSnapshotsLocked();
            persistSyncLocked();
            startupJson = feedMutedStartupJsonSnapshot;
        }
        LocketJsChannel.emitJson("friends", startupJson);
        LocketPatchesLogger.info("FriendMute", "Imported friend mutes (" + imported.size() + " entries)");
    }

    private static void ensureLoadedIfNeeded() {
        if (loaded) {
            return;
        }
        ensureContextFallbackIfNeeded();
        synchronized (LOCK) {
            ensureLoadedLocked();
        }
    }

    private static void ensureContextFallbackIfNeeded() {
        if (storeDir != null) {
            return;
        }
        Context ctx = LocketJsChannel.resolveAppContext();
        if (ctx != null) {
            init(ctx);
        }
    }

    private static File storeFile() {
        File dir = storeDir;
        return dir != null ? new File(dir, FILE_NAME) : null;
    }

    private static void ensureLoadedLocked() {
        if (loaded) {
            return;
        }
        loaded = true;
        ENTRIES.clear();
        File file = storeFile();
        if (file == null || !file.isFile()) {
            rebuildSnapshotsLocked();
            return;
        }
        String content = readFileUtf8(file);
        if (content == null || content.trim().isEmpty()) {
            rebuildSnapshotsLocked();
            return;
        }
        try {
            JSONObject root = new JSONObject(content);
            JSONObject friendsObj = root.optJSONObject("friends");
            if (friendsObj == null) {
                friendsObj = root;
            }
            Iterator<String> keys = friendsObj.keys();
            while (keys.hasNext() && ENTRIES.size() < MAX_FRIENDS_CAP) {
                String uid = trimOrEmpty(keys.next());
                if (uid.isEmpty() || "v".equals(uid)) {
                    continue;
                }
                JSONObject item = friendsObj.optJSONObject(uid);
                if (item == null) {
                    continue;
                }
                String name = trimOrEmpty(item.optString("name", ""));
                String username = stripLeadingAt(item.optString("username", ""));
                boolean muteFeed = item.optBoolean("muteFeed", false);
                boolean muteNotif = item.optBoolean("muteNotif", false);
                ENTRIES.put(uid, new MutableFriend(uid, name, username, muteFeed, muteNotif));
            }
        } catch (JSONException ex) {
            LocketPatchesLogger.warn("FriendMute", "Corrupt friend mute JSON; resetting: " + ex.getMessage());
            ENTRIES.clear();
        }
        rebuildSnapshotsLocked();
    }

    private static boolean mergeFriendsArrayLocked(String rawArrayJson) {
        JSONArray arr;
        try {
            arr = new JSONArray(rawArrayJson.trim());
        } catch (JSONException ex) {
            LocketPatchesLogger.debug("FriendMute", "Malformed friends array JSON: " + ex.getMessage());
            return false;
        }
        boolean changed = false;
        int limit = Math.min(arr.length(), MAX_FRIENDS_CAP);
        for (int i = 0; i < limit; i++) {
            JSONObject item = arr.optJSONObject(i);
            if (item == null) {
                continue;
            }
            String uid = firstNonEmpty(
                    item.optString("uid", ""),
                    item.optString("u", ""),
                    item.optString("id", ""),
                    item.optString("user_uid", "")
            );
            if (uid.isEmpty()) {
                continue;
            }
            String name = extractPersonName(item);
            String username = stripLeadingAt(firstNonEmpty(
                    item.optString("username", ""),
                    item.optString("h", ""),
                    item.optString("handle", "")
            ));
            MutableFriend existing = ENTRIES.get(uid);
            if (existing != null) {
                if (!name.isEmpty() && !name.equals(existing.name)) {
                    existing.name = name;
                    changed = true;
                }
                if (!username.isEmpty() && !username.equals(existing.username)) {
                    existing.username = username;
                    changed = true;
                }
            } else if (ENTRIES.size() < MAX_FRIENDS_CAP) {
                existing = new MutableFriend(uid, name, username, false, false);
                ENTRIES.put(uid, existing);
                changed = true;
            }
            if (existing != null && !uid.startsWith("manual_")) {
                changed |= reconcileManualPlaceholderLocked(existing);
            }
        }
        return changed;
    }

    /**
     * Migrates mute flags from any {@code manual_*} placeholder entry whose name or username matches
     * a newly synced real Firebase UID, removing the stale placeholder so Feed Mute starts working.
     */
    private static boolean reconcileManualPlaceholderLocked(MutableFriend realEntry) {
        String realNameLower = realEntry.name.trim().toLowerCase(Locale.ROOT);
        String realUserLower = realEntry.username.trim().toLowerCase(Locale.ROOT);
        if (realNameLower.isEmpty() && realUserLower.isEmpty()) {
            return false;
        }
        List<String> matchedManualKeys = null;
        for (Map.Entry<String, MutableFriend> e : ENTRIES.entrySet()) {
            String key = e.getKey();
            if (!key.startsWith("manual_")) {
                continue;
            }
            MutableFriend mf = e.getValue();
            String mName = mf.name.trim().toLowerCase(Locale.ROOT);
            String mUser = mf.username.trim().toLowerCase(Locale.ROOT);
            boolean nameMatch = !realNameLower.isEmpty() && !mName.isEmpty() && realNameLower.equals(mName);
            boolean userMatch = !realUserLower.isEmpty() && !mUser.isEmpty() && realUserLower.equals(mUser);
            boolean crossMatch = (!realUserLower.isEmpty() && !mName.isEmpty() && realUserLower.equals(mName))
                    || (!realNameLower.isEmpty() && !mUser.isEmpty() && realNameLower.equals(mUser));
            if (nameMatch || userMatch || crossMatch) {
                realEntry.muteFeed |= mf.muteFeed;
                realEntry.muteNotif |= mf.muteNotif;
                if (matchedManualKeys == null) {
                    matchedManualKeys = new ArrayList<>(2);
                }
                matchedManualKeys.add(key);
            }
        }
        if (matchedManualKeys == null) {
            return false;
        }
        for (String key : matchedManualKeys) {
            ENTRIES.remove(key);
        }
        LocketPatchesLogger.info("FriendMute",
                "Reconciled " + matchedManualKeys.size() + " manual mute placeholder(s) -> UID " + realEntry.uid);
        return true;
    }

    private static String extractPersonName(JSONObject item) {
        String explicit = firstNonEmpty(
                item.optString("n", ""),
                item.optString("name", ""),
                item.optString("display_name", ""),
                item.optString("displayName", "")
        );
        if (!explicit.isEmpty()) {
            return explicit;
        }
        String first = firstNonEmpty(
                item.optString("first_name", ""),
                item.optString("firstName", "")
        );
        String last = firstNonEmpty(
                item.optString("last_name", ""),
                item.optString("lastName", "")
        );
        if (!first.isEmpty() && !last.isEmpty()) {
            return first + " " + last;
        }
        return !first.isEmpty() ? first : last;
    }

    private static boolean hasAnyMutedLocked() {
        for (MutableFriend mf : ENTRIES.values()) {
            if (mf.muteFeed || mf.muteNotif) {
                return true;
            }
        }
        return false;
    }

    private static void rebuildSnapshotsLocked() {
        Set<String> feedSet = new LinkedHashSet<>();
        Set<String> notifSet = new HashSet<>();
        Set<String> notifNamesLower = new HashSet<>();
        JSONArray feedJsonArr = new JSONArray();

        for (MutableFriend mf : ENTRIES.values()) {
            if (mf.muteFeed) {
                feedSet.add(mf.uid);
                feedJsonArr.put(mf.uid);
            }
            if (mf.muteNotif) {
                notifSet.add(mf.uid);
                if (mf.name.length() >= 2) {
                    notifNamesLower.add(mf.name.toLowerCase(Locale.ROOT));
                }
            }
        }

        feedMutedUidsSnapshot = feedSet.isEmpty()
                ? Collections.<String>emptySet()
                : Collections.unmodifiableSet(feedSet);
        notifMutedUidsSnapshot = notifSet.isEmpty()
                ? Collections.<String>emptySet()
                : Collections.unmodifiableSet(notifSet);
        notifMutedDisplayNamesLowerSnapshot = notifNamesLower.isEmpty()
                ? Collections.<String>emptySet()
                : Collections.unmodifiableSet(notifNamesLower);
        feedMutedStartupJsonSnapshot = feedSet.isEmpty() ? "[]" : feedJsonArr.toString();
    }

    private static String serializeLocked() {
        JSONObject root = new JSONObject();
        JSONObject friendsObj = new JSONObject();
        try {
            root.put("v", SCHEMA_VERSION);
            for (MutableFriend mf : ENTRIES.values()) {
                JSONObject item = new JSONObject();
                item.put("name", mf.name);
                item.put("username", mf.username);
                item.put("muteFeed", mf.muteFeed);
                item.put("muteNotif", mf.muteNotif);
                friendsObj.put(mf.uid, item);
            }
            root.put("friends", friendsObj);
            return root.toString();
        } catch (JSONException ignored) {
            return "{\"v\":1,\"friends\":{}}";
        }
    }

    private static void persistSyncLocked() {
        File target = storeFile();
        if (target == null) {
            return;
        }
        String snapshot = serializeLocked();
        synchronized (IO_LOCK) {
            if (ENTRIES.isEmpty()) {
                if (target.exists() && !target.delete()) {
                    LocketPatchesLogger.warn("FriendMute", "Failed to delete empty friend mute file");
                }
                return;
            }
            writeAtomicUtf8Locked(target, snapshot);
        }
    }

    private static void writeAtomicUtf8Locked(File target, String content) {
        File parent = target.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            return;
        }
        File tmp = new File(parent, FILE_NAME + ".tmp");
        try (FileOutputStream fos = new FileOutputStream(tmp)) {
            fos.write(content.getBytes(StandardCharsets.UTF_8));
            fos.getFD().sync();
        } catch (IOException ex) {
            LocketPatchesLogger.warn("FriendMute", "Failed writing friend mute temp file: " + ex.getMessage());
            return;
        }
        if (!tmp.renameTo(target)) {
            if (target.exists() && !target.delete()) {
                LocketPatchesLogger.warn("FriendMute", "Failed replacing friend mute file");
                return;
            }
            if (!tmp.renameTo(target)) {
                LocketPatchesLogger.warn("FriendMute", "Failed renaming friend mute temp file");
            }
        }
    }

    private static String readFileUtf8(File file) {
        try (FileInputStream fis = new FileInputStream(file);
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            byte[] buf = new byte[4096];
            int n;
            int total = 0;
            while ((n = fis.read(buf)) >= 0) {
                total += n;
                if (total > 4 * 1024 * 1024) {
                    LocketPatchesLogger.warn("FriendMute", "Friend mute file exceeded 4 MB gate; refusing");
                    return null;
                }
                baos.write(buf, 0, n);
            }
            return new String(baos.toByteArray(), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            LocketPatchesLogger.warn("FriendMute", "Failed reading friend mute file: " + ex.getMessage());
            return null;
        }
    }

    private static String getMapString(Map<String, String> map, String key) {
        if (map == null || key == null) {
            return "";
        }
        Object val = ((Map<?, ?>) map).get(key);
        if (val instanceof String) {
            return ((String) val).trim();
        }
        return val != null ? String.valueOf(val).trim() : "";
    }

    private static String firstNonEmpty(String... candidates) {
        for (String c : candidates) {
            if (c != null) {
                String t = c.trim();
                if (!t.isEmpty()) {
                    return t;
                }
            }
        }
        return "";
    }

    private static String trimOrEmpty(String raw) {
        return raw != null ? raw.trim() : "";
    }

    private static String stripLeadingAt(String raw) {
        if (raw == null) {
            return "";
        }
        String t = raw.trim();
        while (t.startsWith("@")) {
            t = t.substring(1).trim();
        }
        return t;
    }
}
