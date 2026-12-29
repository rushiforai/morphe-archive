/*
 * Copyright (C) 2026 toidicakhia, RyuuseiAkira
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.locket.history;

import android.os.Handler;
import android.os.Looper;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.friends.LocketFriendInfo;

/**
 * Native 2.5.2 History feed bridge hooked into {@code Lhq7.<init>(List<Lqi7>)},
 * {@code Lvn6.invoke} (3-column History Grid), and {@code Lao7.a} (active History moment).
 *
 * <p>Responsibilities:
 * <ul>
 *   <li>Reflectively extract {@link LocketHistoryMoment} records from {@code Lpi7}/{@code Lwl7}
 *       objects using cached reflection handles.</li>
 *   <li>Maintain a bounded cache of observed friends ({@code authorUid -> senderDisplayName}) and
 *       the most recent indexed moment snapshot for VIP auto-save and manager dialogs.</li>
 *   <li>Filter {@code Lhq7} feed items and {@code history-grid} photos live while preserving
 *       {@code Lhq7}'s unique-key invariant ({@code Lqi7.a()}) and empty-feed safety.</li>
 *   <li>Track the currently displayed History moment and History screen recency for
 *       {@link LocketQuickActionPill}.</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class LocketHistoryBridge {

    public static final int MEDIA_ALL = 0;
    public static final int MEDIA_PHOTOS = 1;
    public static final int MEDIA_VIDEOS = 2;

    private static final String TAG = "LocketHistoryBridge";
    private static final int MAX_KNOWN_FRIENDS = 2000;
    private static final int MAX_LAST_SNAPSHOT = 500;

    public static final FilterState EMPTY_FILTER = new FilterState("", MEDIA_ALL, 0L, false);

    public static final class FilterState {
        public final String query;
        public final int mediaType;
        public final long fromEpochSeconds;
        public final boolean bookmarkedOnly;

        public FilterState(String query, int mediaType, long fromEpochSeconds, boolean bookmarkedOnly) {
            this.query = query == null ? "" : query.trim();
            this.mediaType = (mediaType == MEDIA_PHOTOS || mediaType == MEDIA_VIDEOS) ? mediaType : MEDIA_ALL;
            this.fromEpochSeconds = Math.max(0L, fromEpochSeconds);
            this.bookmarkedOnly = bookmarkedOnly;
        }

        public boolean isActive() {
            return !query.isEmpty() || mediaType != MEDIA_ALL || fromEpochSeconds > 0L || bookmarkedOnly;
        }

        public boolean isSearchActive() {
            return !query.isEmpty() || mediaType != MEDIA_ALL || fromEpochSeconds > 0L;
        }
    }

    private static final ConcurrentHashMap<String, String> KNOWN_FRIENDS = new ConcurrentHashMap<>();
    private static final CopyOnWriteArrayList<Runnable> LISTENERS = new CopyOnWriteArrayList<>();
    private static final AtomicBoolean PENDING_DEFERRED_NOTIFY = new AtomicBoolean(false);
    private static volatile Handler mainHandler;
    private static final Runnable FLUSH_LISTENERS = () -> {
        PENDING_DEFERRED_NOTIFY.set(false);
        notifyListeners();
    };

    private static volatile FilterState activeFilter = EMPTY_FILTER;
    private static volatile LocketHistoryMoment currentMoment;
    private static volatile boolean historyVisibleFlag;
    private static volatile List<LocketHistoryMoment> lastIndexedMoments = Collections.emptyList();
    private static volatile List<String> lastDispatchedVipUids = Collections.emptyList();

    // Cached reflection handles keyed by runtime class (safe for both real 2.5.2 DEX & JVM tests).
    private static final ConcurrentHashMap<Class<?>, Pi7Accessor> PI7_CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Class<?>, Wl7Accessor> WL7_CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Class<?>, KeyMethodAccessor> KEY_METHOD_CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Class<?>, WydAccessor> WYD_CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Class<?>, H4aAccessor> H4A_CACHE = new ConcurrentHashMap<>();

    private LocketHistoryBridge() {}

    /**
     * Hooked in {@code Lhq7.<init>(List<Lqi7>)}. Indexes photo items for known friends & VIP
     * auto-save, enforces {@code Lhq7}'s unique-key invariant, and filters when active.
     */
    public static List<?> interceptFeedItems(List<?> rawItems) {
        if (rawItems == null) {
            return Collections.emptyList();
        }
        if (LocketSettings.isPaused()) {
            return rawItems;
        }
        boolean searchActive = LocketSettings.HISTORY_SEARCH_BOOKMARKS.isActive();
        boolean vipApplied = LocketSettings.VIP_AUTO_SAVE.isApplied();
        boolean archiveApplied = LocketSettings.LOCAL_ACCOUNT_ARCHIVE.isApplied();
        boolean bridgeApplied = LocketSettings.QUICK_ACTION_PILL.isApplied() || searchActive || vipApplied || archiveApplied;
        if (!bridgeApplied) {
            return rawItems;
        }

        FilterState filter = searchActive ? activeFilter : EMPTY_FILTER;
        boolean filtering = filter.isActive();
        Set<String> bookmarkedUids;
        if (filtering && filter.bookmarkedOnly) {
            LocketBookmarksStore.init(LocketSettings.getAppContext());
            bookmarkedUids = LocketBookmarksStore.getBookmarkedUidsFastSnapshot();
        } else {
            bookmarkedUids = Collections.emptySet();
        }

        List<LocketHistoryMoment> indexed = new ArrayList<>();
        List<Object> out = new ArrayList<>(rawItems.size());
        HashSet<String> seenKeys = new HashSet<>(rawItems.size() * 2 + 1);

        for (Object item : rawItems) {
            if (item == null) {
                continue;
            }
            String key = extractItemKey(item);
            if (key != null && !seenKeys.add(key)) {
                // Preserve Lhq7.<init> unique-key invariant ("Failed requirement.").
                continue;
            }
            LocketHistoryMoment moment = extractMomentFromFeedItem(item);
            if (moment != null) {
                if (indexed.size() < MAX_LAST_SNAPSHOT) {
                    indexed.add(moment);
                }
                recordKnownFriend(moment);
                if (!filtering || matchesFilter(moment, filter, bookmarkedUids)) {
                    out.add(item);
                }
            } else {
                // Non-photo interstitial (Loi7/Lni7): drop while search/bookmark filter is active.
                if (!filtering) {
                    out.add(item);
                }
            }
        }

        if (!indexed.isEmpty()) {
            lastIndexedMoments = Collections.unmodifiableList(indexed);
            dispatchVipAutoSave(indexed);
        }

        return out;
    }

    /**
     * Hooked in {@code Lvn6.invoke} (3-column {@code history-grid}) which reads {@code Leq7.a:List<Lwl7>}.
     */
    public static List<?> interceptGridPhotos(List<?> rawPhotos) {
        if (rawPhotos == null) {
            return Collections.emptyList();
        }
        if (LocketSettings.isPaused()) {
            return rawPhotos;
        }
        boolean prevVisible = historyVisibleFlag;
        historyVisibleFlag = true;
        LocketHistoryMoment prevMoment = currentMoment;
        if (prevMoment != null || !prevVisible) {
            currentMoment = null;
            notifyListenersDeferred();
        }

        boolean searchActive = LocketSettings.HISTORY_SEARCH_BOOKMARKS.isActive();
        boolean vipActive = LocketSettings.VIP_AUTO_SAVE.isActive();
        boolean archiveApplied = LocketSettings.LOCAL_ACCOUNT_ARCHIVE.isApplied();
        if (!searchActive && !vipActive && !archiveApplied) {
            return rawPhotos;
        }
        FilterState filter = searchActive ? activeFilter : EMPTY_FILTER;
        boolean filtering = filter.isActive();
        Set<String> bookmarkedUids;
        if (filtering && filter.bookmarkedOnly) {
            LocketBookmarksStore.init(LocketSettings.getAppContext());
            bookmarkedUids = LocketBookmarksStore.getBookmarkedUidsFastSnapshot();
        } else {
            bookmarkedUids = Collections.emptySet();
        }

        List<LocketHistoryMoment> indexed = new ArrayList<>();
        List<Object> out = filtering ? new ArrayList<>(rawPhotos.size()) : null;

        for (Object wl7 : rawPhotos) {
            if (wl7 == null) {
                continue;
            }
            LocketHistoryMoment moment = extractMomentFromWl7(wl7);
            if (moment != null) {
                if (indexed.size() < MAX_LAST_SNAPSHOT) {
                    indexed.add(moment);
                }
                recordKnownFriend(moment);
                if (filtering && matchesFilter(moment, filter, bookmarkedUids)) {
                    out.add(wl7);
                }
            }
        }

        if (!indexed.isEmpty()) {
            lastIndexedMoments = Collections.unmodifiableList(indexed);
            dispatchVipAutoSave(indexed);
        }

        return filtering ? out : rawPhotos;
    }

    /** Hooked from {@code Lao7.a} when reading {@code Lao7.B0:Lhm7;}. */
    public static void onActiveMomentComposed(Object wl7Moment) {
        onActiveMomentComposed(wl7Moment, true);
    }

    /** Updates the currently displayed History moment and visibility state. */
    public static void onActiveMomentComposed(Object wl7Moment, boolean historyVisible) {
        if (LocketSettings.isPaused()) {
            return;
        }
        boolean prevVisible = historyVisibleFlag;
        historyVisibleFlag = historyVisible;
        LocketHistoryMoment extracted = wl7Moment != null ? extractMomentFromWl7(wl7Moment) : null;
        if (extracted != null) {
            recordKnownFriend(extracted);
        }
        LocketHistoryMoment prev = currentMoment;
        currentMoment = extracted;
        String prevUid = prev != null ? prev.uid : "";
        String nextUid = extracted != null ? extracted.uid : "";
        if (prevVisible != historyVisible || !prevUid.equals(nextUid)) {
            notifyListenersDeferred();
        }
    }

    /**
     * Hooked from {@code Ldu7.a} when the outer Home pagers finish scrolling ({@code !isScrolling}).
     * Page {@code (1, 1)} is History; any other settled page (Camera {@code (1, 0)}, Profile
     * {@code (0, *)}, Chat {@code (2, *)}) clears {@code historyVisibleFlag} and notifies
     * listeners deferred so overlays such as {@code LocketDraftOverlay} restore cleanly.
     */
    public static void onHomePagerSettled(int horizontalPage, int verticalPage) {
        if (LocketSettings.isPaused()) {
            return;
        }
        if (horizontalPage == 1 && verticalPage == 1) {
            if (!historyVisibleFlag) {
                historyVisibleFlag = true;
                notifyListenersDeferred();
            }
        } else {
            clearHistoryVisible();
        }
    }

    /**
     * Hooked from {@code Lhu7.d} when the Camera viewfinder page gains active focus
     * ({@code currentRoute == Camera && foreground && hPage == 1 && vPage == 0}).
     */
    public static void onCameraViewfinderVisible() {
        clearHistoryVisible();
    }

    /** Clears the active History visibility flag and notifies listeners deferred on transition. */
    public static void clearHistoryVisible() {
        if (historyVisibleFlag) {
            historyVisibleFlag = false;
            notifyListenersDeferred();
        }
    }

    public static LocketHistoryMoment getCurrentMoment() {
        return currentMoment;
    }

    public static boolean isHistoryScreenActive() {
        return historyVisibleFlag;
    }

    /**
     * Returns {@code true} when History Search &amp; Bookmarks is active (not paused) and an active
     * filter is currently applied. Hooked from {@code Lao7.a} to swap stock onboarding/empty
     * branches for the filter-specific empty state.
     */
    public static boolean isHistoryFilterActive() {
        return !LocketSettings.isPaused()
                && LocketSettings.HISTORY_SEARCH_BOOKMARKS.isActive()
                && activeFilter.isActive();
    }

    public static Map<String, String> getKnownFriendsSnapshot() {
        return Collections.unmodifiableMap(new LinkedHashMap<>(KNOWN_FRIENDS));
    }

    public static String resolveKnownFriendName(String uid) {
        if (uid == null || uid.trim().isEmpty()) {
            return "";
        }
        String key = uid.trim();
        String cached = KNOWN_FRIENDS.get(key);
        if (cached != null && !cached.isEmpty()) {
            return cached;
        }
        LocketFriendInfo.UserRecord user = LocketFriendInfo.findByUid(key);
        String name = user != null ? user.originalDisplayName : null;
        // UserRecord falls back to the uid when the profile has no name.
        return name != null && !name.equals(key) ? name.trim() : "";
    }

    public static List<LocketHistoryMoment> getLastIndexedMomentsSnapshot() {
        return lastIndexedMoments;
    }

    public static FilterState getFilter() {
        return activeFilter;
    }

    public static void setFilter(FilterState state) {
        activeFilter = state != null ? state : EMPTY_FILTER;
        notifyListeners();
    }

    public static void addChangeListener(Runnable listener) {
        if (listener != null && !LISTENERS.contains(listener)) {
            LISTENERS.add(listener);
        }
    }

    public static void removeChangeListener(Runnable listener) {
        if (listener != null) {
            LISTENERS.remove(listener);
        }
    }

    /** Pure-JVM testable filter matcher. */
    public static boolean matchesFilter(LocketHistoryMoment moment, FilterState filter, Set<String> bookmarkedUids) {
        if (moment == null) {
            return false;
        }
        if (filter == null || !filter.isActive()) {
            return true;
        }
        if (filter.bookmarkedOnly) {
            if (bookmarkedUids == null || !bookmarkedUids.contains(moment.uid)) {
                return false;
            }
        }
        if (filter.mediaType == MEDIA_PHOTOS && moment.isVideo) {
            return false;
        }
        if (filter.mediaType == MEDIA_VIDEOS && !moment.isVideo) {
            return false;
        }
        if (filter.fromEpochSeconds > 0L && moment.dateSeconds < filter.fromEpochSeconds) {
            return false;
        }
        if (!filter.query.isEmpty()) {
            String q = filter.query.toLowerCase(Locale.ROOT);
            String cap = moment.caption.toLowerCase(Locale.ROOT);
            String ov = moment.overlayText.toLowerCase(Locale.ROOT);
            String sender = moment.senderName.toLowerCase(Locale.ROOT);
            String resolved = moment.resolvedDisplayName().toLowerCase(Locale.ROOT);
            if (!cap.contains(q) && !ov.contains(q) && !sender.contains(q) && !resolved.contains(q)) {
                return false;
            }
        }
        return true;
    }

    /** Resets static state for unit tests. */
    static void resetForTest() {
        activeFilter = EMPTY_FILTER;
        currentMoment = null;
        historyVisibleFlag = false;
        lastIndexedMoments = Collections.emptyList();
        lastDispatchedVipUids = Collections.emptyList();
        KNOWN_FRIENDS.clear();
        LISTENERS.clear();
        PENDING_DEFERRED_NOTIFY.set(false);
        mainHandler = null;
    }

    private static void recordKnownFriend(LocketHistoryMoment moment) {
        if (moment == null || moment.isOwn || moment.authorUid.isEmpty()) {
            return;
        }
        if (KNOWN_FRIENDS.size() < MAX_KNOWN_FRIENDS || KNOWN_FRIENDS.containsKey(moment.authorUid)) {
            if (!moment.senderName.isEmpty()) {
                KNOWN_FRIENDS.put(moment.authorUid, moment.senderName);
            } else {
                KNOWN_FRIENDS.putIfAbsent(moment.authorUid, "");
            }
        }
    }

    private static void dispatchVipAutoSave(List<LocketHistoryMoment> indexed) {
        try {
            if (!LocketSettings.VIP_AUTO_SAVE.isActive()) {
                return;
            }
            List<String> uids = new ArrayList<>(indexed.size());
            for (LocketHistoryMoment m : indexed) {
                uids.add(m.uid);
            }
            if (uids.equals(lastDispatchedVipUids)) {
                return;
            }
            lastDispatchedVipUids = uids;
            LocketVipStore.onMomentsIndexed(indexed);
        } catch (Throwable t) {
            LocketLogger.w(TAG, "VIP auto-save dispatch failed", t);
        }
    }

    private static void notifyListenersDeferred() {
        Handler handler = getMainHandlerSafe();
        if (handler != null) {
            if (!PENDING_DEFERRED_NOTIFY.compareAndSet(false, true)) {
                return;
            }
            boolean posted;
            try {
                posted = handler.post(FLUSH_LISTENERS);
            } catch (Throwable ignored) {
                posted = false;
            }
            if (!posted) {
                PENDING_DEFERRED_NOTIFY.set(false);
                notifyListeners();
            }
            return;
        }
        // Pure-JVM headless unit tests (no Android Looper): execute synchronously.
        notifyListeners();
    }

    private static Handler getMainHandlerSafe() {
        Handler existing = mainHandler;
        if (existing != null) {
            return existing;
        }
        try {
            Looper main = Looper.getMainLooper();
            if (main == null) {
                return null;
            }
            Handler created = new Handler(main);
            mainHandler = created;
            return created;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void notifyListeners() {
        for (Runnable r : LISTENERS) {
            try {
                r.run();
            } catch (Throwable ignored) {
            }
        }
    }

    private static String extractItemKey(Object item) {
        try {
            KeyMethodAccessor acc = KEY_METHOD_CACHE.computeIfAbsent(item.getClass(), KeyMethodAccessor::create);
            if (acc.method == null) {
                return null;
            }
            Object res = acc.method.invoke(item);
            return res instanceof String ? (String) res : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static LocketHistoryMoment extractMomentFromFeedItem(Object item) {
        try {
            Pi7Accessor acc = PI7_CACHE.computeIfAbsent(item.getClass(), Pi7Accessor::create);
            if (acc.photoField == null) {
                return null;
            }
            Object wl7 = acc.photoField.get(item);
            if (wl7 == null) {
                return null;
            }
            return extractMomentFromWl7(wl7);
        } catch (Throwable ignored) {
            return null;
        }
    }

    static LocketHistoryMoment extractMomentFromWl7(Object wl7) {
        if (wl7 == null) {
            return null;
        }
        try {
            Wl7Accessor acc = WL7_CACHE.computeIfAbsent(wl7.getClass(), Wl7Accessor::create);
            if (acc.uidField == null) {
                return null;
            }
            String uid = asString(acc.uidField.get(wl7));
            if (uid.isEmpty()) {
                return null;
            }
            String authorUid = acc.authorUidField != null ? asString(acc.authorUidField.get(wl7)) : "";
            String thumbUrl = acc.thumbUrlField != null ? asString(acc.thumbUrlField.get(wl7)) : "";
            String caption = acc.captionField != null ? asString(acc.captionField.get(wl7)) : "";
            long dateSeconds = acc.dateSecondsField != null ? acc.dateSecondsField.getLong(wl7) : 0L;
            String senderName = acc.senderNameField != null ? asString(acc.senderNameField.get(wl7)) : "";
            boolean isOwn = acc.isOwnField != null && acc.isOwnField.getBoolean(wl7);
            boolean isVideo = acc.isVideoField != null && acc.isVideoField.getBoolean(wl7);
            String videoUrl = acc.videoUrlField != null ? asString(acc.videoUrlField.get(wl7)) : "";
            String overlayText = acc.overlaysField != null ? extractOverlayText(acc.overlaysField.get(wl7)) : "";
            return new LocketHistoryMoment(uid, authorUid, senderName, thumbUrl, videoUrl, caption, overlayText,
                    dateSeconds, isOwn, isVideo);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Extracts human-readable overlay/caption text from {@code Lwyd} ({@code SelectedMomentCaption}). */
    static String extractOverlayText(Object wyd) {
        if (wyd == null) {
            return "";
        }
        try {
            WydAccessor wydAcc = WYD_CACHE.computeIfAbsent(wyd.getClass(), WydAccessor::create);
            if (wydAcc.bField == null) {
                return "";
            }
            Object h4a = wydAcc.bField.get(wyd);
            if (h4a == null) {
                return "";
            }
            H4aAccessor h4aAcc = H4A_CACHE.computeIfAbsent(h4a.getClass(), H4aAccessor::create);
            if (h4aAcc.stringFields.length == 0) {
                return "";
            }
            StringBuilder sb = new StringBuilder();
            for (Field sf : h4aAcc.stringFields) {
                String val = asString(sf.get(h4a));
                if (!val.isEmpty()) {
                    if (sb.length() > 0) {
                        sb.append(' ');
                    }
                    sb.append(val);
                }
            }
            return sb.toString();
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static String asString(Object obj) {
        return obj instanceof String ? ((String) obj).trim() : "";
    }

    private static Field findField(Class<?> cls, String name) {
        try {
            Field f = cls.getField(name);
            f.setAccessible(true);
            return f;
        } catch (NoSuchFieldException | SecurityException ignored) {
        }
        for (Class<?> cur = cls; cur != null && cur != Object.class; cur = cur.getSuperclass()) {
            try {
                Field f = cur.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException | SecurityException ignored) {
            }
        }
        return null;
    }

    private static final class KeyMethodAccessor {
        final Method method;

        private KeyMethodAccessor(Method method) {
            this.method = method;
        }

        static KeyMethodAccessor create(Class<?> cls) {
            try {
                Method m = cls.getMethod("a");
                m.setAccessible(true);
                return new KeyMethodAccessor(m);
            } catch (NoSuchMethodException | SecurityException ignored) {
                return new KeyMethodAccessor(null);
            }
        }
    }

    private static final class WydAccessor {
        final Field bField;

        private WydAccessor(Field bField) {
            this.bField = bField;
        }

        static WydAccessor create(Class<?> cls) {
            return new WydAccessor(findField(cls, "b"));
        }
    }

    private static final class H4aAccessor {
        private static final String[] OVERLAY_FIELD_NAMES = {"b", "f", "i", "l"};
        final Field[] stringFields;

        private H4aAccessor(Field[] stringFields) {
            this.stringFields = stringFields;
        }

        static H4aAccessor create(Class<?> cls) {
            List<Field> found = new ArrayList<>(OVERLAY_FIELD_NAMES.length);
            for (String fn : OVERLAY_FIELD_NAMES) {
                Field sf = findField(cls, fn);
                if (sf != null && sf.getType() == String.class) {
                    found.add(sf);
                }
            }
            return new H4aAccessor(found.toArray(new Field[0]));
        }
    }

    private static final class Pi7Accessor {
        final Field photoField;

        private Pi7Accessor(Field photoField) {
            this.photoField = photoField;
        }

        static Pi7Accessor create(Class<?> cls) {
            Field f = findField(cls, "b");
            // Ensure b is an object reference (not primitive int like Lni7.b:I).
            if (f != null && !f.getType().isPrimitive()) {
                return new Pi7Accessor(f);
            }
            return new Pi7Accessor(null);
        }
    }

    private static final class Wl7Accessor {
        final Field uidField;
        final Field authorUidField;
        final Field thumbUrlField;
        final Field captionField;
        final Field dateSecondsField;
        final Field senderNameField;
        final Field isOwnField;
        final Field isVideoField;
        final Field videoUrlField;
        final Field overlaysField;

        private Wl7Accessor(Field uidField, Field authorUidField, Field thumbUrlField, Field captionField,
                Field dateSecondsField, Field senderNameField, Field isOwnField, Field isVideoField,
                Field videoUrlField, Field overlaysField) {
            this.uidField = uidField;
            this.authorUidField = authorUidField;
            this.thumbUrlField = thumbUrlField;
            this.captionField = captionField;
            this.dateSecondsField = dateSecondsField;
            this.senderNameField = senderNameField;
            this.isOwnField = isOwnField;
            this.isVideoField = isVideoField;
            this.videoUrlField = videoUrlField;
            this.overlaysField = overlaysField;
        }

        static Wl7Accessor create(Class<?> cls) {
            Field a = findField(cls, "a");
            Field b = findField(cls, "b");
            Field c = findField(cls, "c");
            Field d = findField(cls, "d");
            Field e = findField(cls, "e");
            // 2.6.2 hm7: g repeats the moment identity; the sender name is h (null in the main feed).
            Field h = findField(cls, "h");
            Field i = findField(cls, "i");
            Field j = findField(cls, "j");
            Field n = findField(cls, "n");
            Field p = findField(cls, "p");
            if (a == null || a.getType() != String.class || e == null || e.getType() != long.class) {
                return new Wl7Accessor(null, null, null, null, null, null, null, null, null, null);
            }
            return new Wl7Accessor(a, b != null && b.getType() == String.class ? b : null,
                    c != null && c.getType() == String.class ? c : null,
                    d != null && d.getType() == String.class ? d : null, e,
                    h != null && h.getType() == String.class ? h : null,
                    i != null && i.getType() == boolean.class ? i : null,
                    j != null && j.getType() == boolean.class ? j : null,
                    n != null && n.getType() == String.class ? n : null, p);
        }
    }
}
