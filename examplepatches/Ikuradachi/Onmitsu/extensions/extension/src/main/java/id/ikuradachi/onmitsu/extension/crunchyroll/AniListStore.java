package id.ikuradachi.onmitsu.extension.crunchyroll;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.function.BiConsumer;
import java.util.function.LongSupplier;

/**
 * Pure Java persistent store and session state for AniList sync.
 * Kept out of shared preferences, which Crunchyroll includes in cloud backups.
 */
final class AniListStore {
    static final long LOGIN_WINDOW_MS = TimeUnit.MINUTES.toMillis(10);
    static final long UNMATCHED_SEASON_TTL_MS = TimeUnit.HOURS.toMillis(24);

    static final String TOKEN = "token";
    static final String USER = "user";
    static final String LOGIN_STARTED = "login_started";
    /** Watched but not yet confirmed by AniList. */
    static final String PENDING = "pending.";
    static final String DONE = "done.";
    /** Marked content IDs whose episodes are not known yet, to the time of the mark. */
    static final String MARK = "mark.";
    /** Episode to "mediaId:episode:season". */
    static final String MATCH = "match.";
    /** Season to its original-language season; the keys below use the latter. */
    static final String ORIGINAL = "original.";
    /** "mediaId,mediaId:matched:episodes". */
    static final String SUMMARY = "summary.";
    /** The user's own choice: media IDs separated by commas, or OFF. */
    static final String CHOICE = "choice.";
    static final String TITLE = "title.";
    static final String OFF = "off";

    private final Callable<File> fileSupplier;
    private final Executor disk;
    private final LongSupplier clock;
    private final BiConsumer<String, Throwable> warn;

    private final Set<String> unmatched = ConcurrentHashMap.newKeySet();
    private final Map<String, Long> unmatchedSeasons = new ConcurrentHashMap<>();

    private Properties state;
    private volatile boolean stateLoaded;
    private volatile String connectedUser;
    private long stateVersion;
    private long savedVersion;

    AniListStore(Callable<File> fileSupplier, Executor disk, LongSupplier clock,
                 BiConsumer<String, Throwable> warn) {
        this.fileSupplier = fileSupplier;
        this.disk = disk;
        this.clock = clock;
        this.warn = warn;
    }

    private void syncUserCache() {
        connectedUser = state == null || state.getProperty(TOKEN) == null
                ? null : state.getProperty(USER);
    }

    private synchronized Properties state() {
        if (state == null) {
            Properties loaded = new Properties();
            try {
                File file = fileSupplier.call();
                if (file.exists()) {
                    try (InputStream in = new FileInputStream(file)) {
                        loaded.load(in);
                    } catch (IllegalArgumentException e) {
                        warn.accept("saved data was corrupt, resetting", e);
                        loaded.clear();
                        state = loaded;
                        stateLoaded = true;
                        syncUserCache();
                        markDirty();
                        return state;
                    }
                }
                state = loaded;
                stateLoaded = true;
                syncUserCache();
            } catch (Exception e) {
                warn.accept("could not read saved data", e);
                return loaded;
            }
        }
        return state;
    }

    private void markDirty() {
        if (!stateLoaded) return;
        stateVersion++;
        disk.execute(this::flushToDisk);
    }

    void flushToDisk() {
        Properties snapshot;
        long version;
        synchronized (this) {
            if (!stateLoaded || stateVersion == savedVersion) return;
            version = stateVersion;
            snapshot = new Properties();
            snapshot.putAll(state);
        }
        File next = null;
        try {
            File file = fileSupplier.call();
            if (snapshot.isEmpty()) {
                new File(file.getPath() + ".tmp").delete();
                if (!file.exists() || file.delete()) {
                    synchronized (this) {
                        if (version > savedVersion) savedVersion = version;
                    }
                    return;
                }
            }
            next = new File(file.getPath() + ".tmp");
            try (OutputStream out = new FileOutputStream(next)) {
                snapshot.store(out, null);
            }
            if (!next.renameTo(file)) throw new IOException("rename failed");
            synchronized (this) {
                if (version > savedVersion) savedVersion = version;
            }
        } catch (Exception e) {
            if (next != null) next.delete();
            warn.accept("could not save data", e);
        }
    }

    String user() {
        if (!stateLoaded) state();
        return connectedUser;
    }

    synchronized String get(String key) {
        return state().getProperty(key);
    }

    synchronized void put(String key, String value) {
        Properties props = state();
        if (value.equals(props.getProperty(key))) return;
        props.setProperty(key, value);
        syncUserCache();
        markDirty();
    }

    /** Saves sync data, unless the user disconnected while it was being worked out. */
    synchronized void record(Map<String, String> values) {
        if (get(TOKEN) == null) return;
        Properties props = state();
        boolean changed = false;
        for (Map.Entry<String, String> entry : values.entrySet()) {
            if (!entry.getValue().equals(props.getProperty(entry.getKey()))) {
                props.setProperty(entry.getKey(), entry.getValue());
                changed = true;
            }
        }
        if (changed) markDirty();
    }

    /** Records a season's canonical original season and migrates any offline OFF choice from a dub season. */
    synchronized void recordOriginal(String seasonId, String canonicalSeason) {
        if (get(TOKEN) == null) return;
        Properties props = state();
        boolean changed = false;
        String origKey = ORIGINAL + seasonId;
        if (!canonicalSeason.equals(props.getProperty(origKey))) {
            props.setProperty(origKey, canonicalSeason);
            changed = true;
        }
        String canonKey = ORIGINAL + canonicalSeason;
        if (!canonicalSeason.equals(props.getProperty(canonKey))) {
            props.setProperty(canonKey, canonicalSeason);
            changed = true;
        }
        if (!canonicalSeason.equals(seasonId) && OFF.equals(props.getProperty(CHOICE + seasonId))) {
            props.remove(CHOICE + seasonId);
            props.setProperty(CHOICE + canonicalSeason, OFF);
            forgetMatches(canonicalSeason);
            return;
        }
        if (changed) markDirty();
    }

    synchronized void finishSynced(Map<String, String> done) {
        if (get(TOKEN) == null) return;
        Properties props = state();
        for (Map.Entry<String, String> entry : done.entrySet()) {
            props.remove(PENDING + entry.getKey());
            props.setProperty(DONE + entry.getKey(), entry.getValue());
        }
        markDirty();
    }

    synchronized void dropPending(Collection<String> ids) {
        Properties props = state();
        boolean changed = false;
        for (String id : ids) {
            if (props.remove(PENDING + id) != null) changed = true;
        }
        if (changed) markDirty();
    }

    /** Replaces a season's saved matches atomically without wiping DONE markers. */
    synchronized void replaceSeasonMatches(String season, Map<String, String> saved) {
        if (get(TOKEN) == null) return;
        unmatchedSeasons.remove(season);
        state().remove(SUMMARY + season);
        state().entrySet().removeIf(entry -> ((String) entry.getKey()).startsWith(MATCH)
                && ((String) entry.getValue()).endsWith(":" + season));
        if (saved.isEmpty()) {
            unmatchedSeasons.put(season, clock.getAsLong() + UNMATCHED_SEASON_TTL_MS);
        } else {
            state().putAll(saved);
        }
        markDirty();
    }

    /** Drops the saved matches of a season, so its episodes can sync to another entry. */
    synchronized void forgetMatches(String season) {
        if (get(TOKEN) == null) return;
        unmatchedSeasons.remove(season);
        state().remove(SUMMARY + season);
        state().entrySet().removeIf(entry -> {
            String key = (String) entry.getKey();
            String value = (String) entry.getValue();
            return key.startsWith(MATCH) && value.endsWith(":" + season)
                    || key.startsWith(DONE) && value.equals(season);
        });
        markDirty();
    }

    synchronized void remove(String key) {
        if (state().remove(key) != null) {
            syncUserCache();
            markDirty();
        }
    }

    Collection<String> pending() {
        return withPrefix(PENDING);
    }

    Collection<String> marks() {
        return withPrefix(MARK);
    }

    private synchronized Collection<String> withPrefix(String prefix) {
        List<String> ids = new ArrayList<>();
        for (String key : state().stringPropertyNames()) {
            if (key.startsWith(prefix)) ids.add(key.substring(prefix.length()));
        }
        return ids;
    }

    synchronized void connect(String token, String user) {
        // Another account has its own progress.
        if (!user.equals(get(USER))) {
            state().keySet().removeIf(key -> ((String) key).startsWith(DONE)
                    || ((String) key).startsWith(PENDING) || ((String) key).startsWith(MARK));
        }
        state().setProperty(TOKEN, token);
        state().setProperty(USER, user);
        syncUserCache();
        markDirty();
    }

    /** Signs out but keeps unsent episodes, for when the token expired. */
    void disconnect() {
        remove(TOKEN);
    }

    /** Signs out and deletes everything saved. */
    synchronized void deleteAll() {
        unmatched.clear();
        unmatchedSeasons.clear();
        state = new Properties();
        stateLoaded = true;
        syncUserCache();
        markDirty();
    }

    // Session-scoped unmatched caches.

    boolean isUnmatched(String id) {
        return unmatched.contains(id);
    }

    void markUnmatched(String id) {
        unmatched.add(id);
    }

    void markUnmatchedAll(Collection<String> ids) {
        unmatched.addAll(ids);
    }

    void clearUnmatched() {
        unmatched.clear();
    }

    boolean isUnmatchedSeason(String season) {
        Long until = unmatchedSeasons.get(season);
        if (until == null) return false;
        if (clock.getAsLong() < until) return true;
        unmatchedSeasons.remove(season, until);
        return false;
    }

    // Season status queries used by the UI.

    String canonical(String seasonId) {
        if (seasonId == null) return null;
        String original = get(ORIGINAL + seasonId);
        return original != null ? original : seasonId;
    }

    /** Whether a check, a sync or the user has already decided about this season. */
    boolean isDecided(String seasonId) {
        String season = canonical(seasonId);
        return season != null && (get(SUMMARY + season) != null || OFF.equals(get(CHOICE + season))
                || isUnmatchedSeason(season));
    }

    /** What is saved about a season, without any request. */
    String describe(String seasonId) {
        if (!isDecided(seasonId)) return "AniList: tap to check match";
        String season = canonical(seasonId);
        if (OFF.equals(get(CHOICE + season))) return "AniList: sync off for this season";
        String summary = get(SUMMARY + season);
        if (summary == null) return "AniList: no match, won't sync \u00b7 tap to change";
        String[] parts = summary.split(":");
        StringBuilder titles = new StringBuilder();
        for (String id : parts[0].split(",")) {
            String title = get(TITLE + id);
            titles.append(titles.length() == 0 ? "" : " + ").append(title == null ? "AniList " + id : title);
        }
        int skipped = Integer.parseInt(parts[2]) - Integer.parseInt(parts[1]);
        return "AniList: " + titles + " \u00b7 " + parts[1] + " of " + parts[2] + " episodes"
                + (skipped == 0 ? "" : ", " + skipped + " skipped");
    }

    boolean isOff(String seasonId) {
        String season = canonical(seasonId);
        return season != null && OFF.equals(get(CHOICE + season));
    }

    /** The entries this season syncs to. */
    Set<Integer> currentEntries(String seasonId) {
        Set<Integer> entries = new LinkedHashSet<>();
        String season = canonical(seasonId);
        if (season == null) return entries;
        String choice = get(CHOICE + season);
        String summary = get(SUMMARY + season);
        if (choice == null && summary != null) choice = summary.split(":")[0];
        if (choice == null || choice.equals(OFF)) return entries;
        for (String id : choice.split(",")) entries.add(Integer.parseInt(id));
        return entries;
    }

    /** Returns the canonical season ID when turning sync OFF without a network lookup, or null. */
    String offlineOffTarget(String seasonId) {
        String target = get(ORIGINAL + seasonId);
        if (target == null && isDecided(seasonId)) target = canonical(seasonId);
        return target;
    }

    // Pure OAuth fragment and window checks.

    static String extractAccessToken(String encodedFragment) {
        if (encodedFragment == null || encodedFragment.isEmpty()) return null;
        for (String pair : encodedFragment.split("&")) {
            int eq = pair.indexOf('=');
            if (eq <= 0 || !"access_token".equals(pair.substring(0, eq))) continue;
            try {
                String value = URLDecoder.decode(pair.substring(eq + 1), "UTF-8");
                return value.isEmpty() ? null : value;
            } catch (Exception e) {
                return null;
            }
        }
        return null;
    }

    static boolean isLoginWindowValid(String started, long nowMs) {
        if (started == null) return false;
        try {
            long age = nowMs - Long.parseLong(started);
            return age >= 0 && age <= LOGIN_WINDOW_MS;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
