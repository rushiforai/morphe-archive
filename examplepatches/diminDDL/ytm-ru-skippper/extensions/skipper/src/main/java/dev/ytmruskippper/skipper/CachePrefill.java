package dev.ytmruskippper.skipper;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.util.Log;

import org.json.JSONException;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

/**
 * Slowly looks up the artists of the library's playlists, so that they are cached before they play.
 * <p>
 * This runs whenever the app's process does: while music plays, and when Android wakes the app in
 * the background, which it does a few times a day to refresh smart downloads. Every few days the
 * playlists are read. Artists that are not cached yet, or that have to be confirmed again, are
 * then looked up one at a time with long pauses, and only so many a day. What is left is stored
 * after every step, since Android can end the process at any time.
 */
public final class CachePrefill {
    private static final String TAG = "YtmRuSkipper";
    private static final String PREFERENCES = "ytm_ru_skippper_prefill";
    private static final String KEY_LISTED = "listed";
    private static final String KEY_PLAYLISTS = "playlists";
    private static final String KEY_PLAYLIST_COUNT = "playlist_count";
    private static final String KEY_ARTISTS = "artists";
    private static final String KEY_PENDING = "pending";
    private static final String KEY_DAY = "day";
    private static final String KEY_LOOKUPS = "lookups";
    private static final String KEY_FAILURES = "failures";
    private static final String KEY_EARLIER_LOOKUPS = "earlier_lookups";
    private static final String KEY_EARLIER_DAYS = "earlier_days";

    private static final String AUTHORIZATION = "Authorization";
    /** These tell which account and channel a request is for. */
    private static final String[] ACCOUNT_HEADERS = {AUTHORIZATION, "X-Goog-PageId", "X-Goog-Visitor-Id"};

    private static final long LIST_INTERVAL_MS = TimeUnit.DAYS.toMillis(3);
    private static final long LIST_RETRY_MS = TimeUnit.HOURS.toMillis(2);
    private static final long START_DELAY_MS = TimeUnit.SECONDS.toMillis(20);
    private static final long PLAYLIST_INTERVAL_MS = TimeUnit.SECONDS.toMillis(5);
    private static final long LOOKUP_INTERVAL_MS = TimeUnit.SECONDS.toMillis(30);
    private static final long FAILURE_PAUSE_MS = TimeUnit.MINUTES.toMillis(1);
    private static final long IDLE_INTERVAL_MS = TimeUnit.MINUTES.toMillis(15);
    private static final int LOOKUPS_PER_DAY = 150;

    private static final ScheduledExecutorService WORKER = Executors.newSingleThreadScheduledExecutor();
    private static ScheduledFuture<?> next;
    /** Why the last step failed, or null. */
    private static volatile String lastError;
    private static volatile Map<String, String> accountHeaders;

    private CachePrefill() {}

    /** Called for every request of the app, from any thread. */
    public static void onRequest(String url, Map<String, String> headers) {
        try {
            if (url == null || headers == null || !url.startsWith(PlaylistClient.API_URL)) return;
            if (!SkipperSettings.prefillEnabled()) {
                accountHeaders = null;
                return;
            }
            if (headers.get(AUTHORIZATION) == null) {
                // The app browses without an account once the user signed out or went incognito.
                if (url.startsWith("browse", PlaylistClient.API_URL.length())) accountHeaders = null;
                return;
            }
            Map<String, String> account = new HashMap<>();
            for (String name : ACCOUNT_HEADERS) {
                String value = headers.get(name);
                if (value != null) account.put(name, value);
            }
            boolean first = accountHeaders == null;
            accountHeaders = account;
            if (first) start();
        } catch (RuntimeException error) {
            Log.w(TAG, "Could not read the account headers", error);
        }
    }

    /** Runs the next step soon. Called when the app starts and when a setting changes. */
    static void start() {
        schedule(START_DELAY_MS);
    }

    private static synchronized void schedule(long delayMs) {
        if (next != null) next.cancel(false);
        next = WORKER.schedule(CachePrefill::step, delayMs, TimeUnit.MILLISECONDS);
    }

    private static void step() {
        long delay = FAILURE_PAUSE_MS;
        try {
            delay = runStep();
            lastError = null;
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        } catch (ExecutionException error) {
            // MusicBrainz often refuses requests while it is busy.
            Throwable cause = error.getCause();
            lastError = cause == null || cause.getMessage() == null ? "lookup failed" : cause.getMessage();
            countFailure();
            Log.d(TAG, "Cache prefill paused, lookup failed: " + cause);
        } catch (IOException | JSONException | RuntimeException error) {
            // Without the details, since they can contain the user's library.
            lastError = "could not read the playlists";
            Log.d(TAG, "Cache prefill paused: " + error.getClass().getSimpleName());
        }
        schedule(delay);
    }

    /** Returns the time until the next step. */
    private static long runStep() throws IOException, JSONException, InterruptedException, ExecutionException {
        Context context = SkipperSettings.context();
        SharedPreferences state = state();
        if (!SkipperSettings.prefillEnabled()) {
            if (!state.getAll().isEmpty()) state.edit().clear().apply();
            return IDLE_INTERVAL_MS;
        }
        if (isMetered(context)) return IDLE_INTERVAL_MS;

        long now = System.currentTimeMillis();
        long sinceListed = now - state.getLong(KEY_LISTED, 0);
        Map<String, String> account = accountHeaders;
        if (account != null && (sinceListed >= LIST_INTERVAL_MS || sinceListed < 0)) {
            // If this fails, it is tried again after the retry time.
            state.edit().putLong(KEY_LISTED, now - LIST_INTERVAL_MS + LIST_RETRY_MS).apply();
            Set<String> playlists = new PlaylistClient(context, account).playlists();
            Log.i(TAG, "Cache prefill: reading " + playlists.size() + " playlists");
            state.edit().putLong(KEY_LISTED, now).putStringSet(KEY_PLAYLISTS, playlists)
                    .putInt(KEY_PLAYLIST_COUNT, playlists.size())
                    .putStringSet(KEY_ARTISTS, state.getStringSet(KEY_PENDING, Collections.emptySet())).apply();
            return PLAYLIST_INTERVAL_MS;
        }
        if (account != null && !state.getStringSet(KEY_PLAYLISTS, Collections.emptySet()).isEmpty()) {
            readPlaylist(state, new PlaylistClient(context, account));
            return PLAYLIST_INTERVAL_MS;
        }
        return lookUpNext(state);
    }

    private static void readPlaylist(SharedPreferences state, PlaylistClient client)
            throws IOException, JSONException, InterruptedException, ExecutionException {
        Set<String> playlists = new HashSet<>(state.getStringSet(KEY_PLAYLISTS, Collections.emptySet()));
        String playlist = playlists.iterator().next();
        playlists.remove(playlist);
        // Removed first, so a playlist that cannot be read does not block the others.
        state.edit().putStringSet(KEY_PLAYLISTS, playlists).apply();

        Set<String> artists = client.artists(playlist);
        Set<String> pending = new HashSet<>(state.getStringSet(KEY_PENDING, Collections.emptySet()));
        pending.addAll(TrackSkipper.artistsToLookUp(artists));
        Set<String> all = new HashSet<>(state.getStringSet(KEY_ARTISTS, Collections.emptySet()));
        all.addAll(artists);
        state.edit().putStringSet(KEY_PENDING, pending).putStringSet(KEY_ARTISTS, all).apply();
        Log.i(TAG, "Cache prefill: playlist with " + artists.size() + " artists, " + pending.size() + " to look up");
    }

    private static long lookUpNext(SharedPreferences state) throws InterruptedException, ExecutionException {
        Set<String> pending = new HashSet<>(state.getStringSet(KEY_PENDING, Collections.emptySet()));
        startDay(state);
        int lookups = state.getInt(KEY_LOOKUPS, 0);
        if (pending.isEmpty() || lookups >= LOOKUPS_PER_DAY) return IDLE_INTERVAL_MS;

        // Any of them, so that one that always fails does not block the others.
        String artist = new ArrayList<>(pending).get(ThreadLocalRandom.current().nextInt(pending.size()));
        TrackSkipper.cacheArtist(artist);
        pending.remove(artist);
        state.edit().putStringSet(KEY_PENDING, pending).putInt(KEY_LOOKUPS, lookups + 1).apply();
        Log.d(TAG, "Cache prefill: " + pending.size() + " artists left");
        return LOOKUP_INTERVAL_MS;
    }

    private static long today() {
        return LocalDate.now().toEpochDay();
    }

    /** Moves the counts of an earlier day to the average. */
    private static void startDay(SharedPreferences state) {
        long day = state.getLong(KEY_DAY, 0);
        if (day == today()) return;
        SharedPreferences.Editor editor = state.edit().putLong(KEY_DAY, today()).putInt(KEY_LOOKUPS, 0).putInt(KEY_FAILURES, 0);
        if (day != 0) {
            editor.putInt(KEY_EARLIER_LOOKUPS, state.getInt(KEY_EARLIER_LOOKUPS, 0) + state.getInt(KEY_LOOKUPS, 0))
                    .putInt(KEY_EARLIER_DAYS, state.getInt(KEY_EARLIER_DAYS, 0) + (int) Math.max(1, today() - day));
        }
        editor.apply();
    }

    private static void countFailure() {
        SharedPreferences state = state();
        startDay(state);
        state.edit().putInt(KEY_FAILURES, state.getInt(KEY_FAILURES, 0) + 1).apply();
    }

    private static SharedPreferences state() {
        return SkipperSettings.context().getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }

    /** Clears the cache and the statistics, and reads the playlists again. */
    static void clearCache() {
        WORKER.execute(() -> {
            TrackSkipper.clearCache();
            Statistics.clear();
            lastError = null;
            // Keeps today's counts, so clearing does not get around the daily limit.
            state().edit().remove(KEY_LISTED).remove(KEY_PLAYLISTS).remove(KEY_PLAYLIST_COUNT)
                    .remove(KEY_ARTISTS).remove(KEY_PENDING).apply();
            Log.i(TAG, "Artist cache cleared");
            schedule(PLAYLIST_INTERVAL_MS);
        });
    }

    static PrefillStatus status() {
        SharedPreferences state = state();
        long now = System.currentTimeMillis();
        boolean countsAreFromToday = state.getLong(KEY_DAY, 0) == today();
        PrefillStatus status = new PrefillStatus();
        status.listed = state.contains(KEY_PLAYLIST_COUNT) ? state.getLong(KEY_LISTED, 0) : 0;
        status.nextListing = state.getLong(KEY_LISTED, 0) + LIST_INTERVAL_MS;
        status.playlists = state.getInt(KEY_PLAYLIST_COUNT, 0);
        status.playlistsLeft = state.getStringSet(KEY_PLAYLISTS, Collections.emptySet()).size();
        status.pending = state.getStringSet(KEY_PENDING, Collections.emptySet()).size();
        status.artists = Math.max(status.pending, state.getStringSet(KEY_ARTISTS, Collections.emptySet()).size());
        status.lookupsToday = countsAreFromToday ? state.getInt(KEY_LOOKUPS, 0) : 0;
        status.failuresToday = countsAreFromToday ? state.getInt(KEY_FAILURES, 0) : 0;
        status.dailyLimit = LOOKUPS_PER_DAY;
        status.earlierLookups = state.getInt(KEY_EARLIER_LOOKUPS, 0);
        status.earlierDays = state.getInt(KEY_EARLIER_DAYS, 0);
        status.error = lastError;
        synchronized (CachePrefill.class) {
            if (next != null) status.nextStepMs = next.getDelay(TimeUnit.MILLISECONDS);
        }
        status.state = currentState(status, now);
        return status;
    }

    private static PrefillStatus.State currentState(PrefillStatus status, long now) {
        if (!SkipperSettings.prefillEnabled()) return PrefillStatus.State.OFF;
        if (isMetered(SkipperSettings.context())) return PrefillStatus.State.METERED;
        if (status.error != null) return PrefillStatus.State.RETRYING;
        boolean reading = status.playlistsLeft > 0 || now >= status.nextListing;
        if (reading && accountHeaders != null) return PrefillStatus.State.READING;
        // Without the account, the artists that are already known are still looked up.
        if (status.pending == 0) return reading ? PrefillStatus.State.WAITING_FOR_ACCOUNT : PrefillStatus.State.DONE;
        return status.lookupsToday >= status.dailyLimit ? PrefillStatus.State.DAILY_LIMIT : PrefillStatus.State.LOOKING_UP;
    }

    private static boolean isMetered(Context context) {
        return context.getSystemService(ConnectivityManager.class).isActiveNetworkMetered();
    }
}
