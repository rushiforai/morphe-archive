package app.morphed.extension.twitch.adblock;

import app.morphed.extension.twitch.hls.MasterPlaylist;
import app.morphed.extension.twitch.hls.MediaPlaylist;
import app.morphed.extension.twitch.hls.UrlKey;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletionService;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorCompletionService;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.LongSupplier;

/**
 * Finds an ad-free media playlist for the same channel and quality by requesting the stream
 * as other player types. Port of vaft's backup stream search, but all types are tried at once
 * so opening a channel during an ad does not wait on them one by one.
 */
public final class BackupStreamFinder {
    public static final class Result {
        public final String playerType;
        public final String playlist;
        /** Where the playlist came from; its relative URIs resolve against this. */
        public final String url;
        /** For example {@code 640x360}, or null for audio only. */
        public final String resolution;
        /** The quality (master playlist URL) this backup stands in for. */
        final String target;

        Result(String playerType, String playlist, String url, String resolution, String target) {
            this.playerType = playerType;
            this.playlist = playlist;
            this.url = url;
            this.resolution = resolution;
            this.target = target;
        }
    }

    /**
     * The other players whose copies of the stream are asked for, the most wanted first (see AccessTokenClient.Type).
     * Purple AdBlock's measurements: at pre-rolls, and joining a running break, the web types all had the ad, while
     * site@android (full quality, with the viewer's login) and picture-by-picture@android and autoplay (360p) had none.
     * At a pre-roll every logged-in ask can have the ad as well, so three Android types are asked logged out, last.
     * Purple's later measurements (2026-12-06) found picture-by-picture, on any platform, the one free of the ad most
     * often: the website's is asked too.
     */
    static final List<String> PLAYER_TYPES = Collections.unmodifiableList(Arrays.asList(
            "site@android", "site@ios", "site", "popout", "mobile_web", "embed", "picture-by-picture",
            "picture-by-picture@android", "picture-by-picture@ios", "autoplay", "site@android~anon", "picture-by-picture@android~anon",
            "autoplay~anon"));

    private static final long FAILED_TYPE_RETRY_MS = 15_000;
    /** With nothing ad-free found, the next search waits this long (more often floods Twitch with asks). */
    static final long EMPTY_SEARCH_COOLDOWN_MS = 4_000;
    /** How long a search may run in the background; the player does not wait for all of it. */
    static final long SEARCH_BUDGET_MS = 8_000;
    /**
     * How long a playlist poll waits for a search. Segments are 2 seconds long, so a longer wait
     * starves the player; the poll cuts the ad out instead and the next one uses what was found.
     */
    static final long PLAYER_WAIT_MS = 1_500;
    /**
     * How long a poll waits for the backup in use to be refreshed: a refresh slower than this is left to finish
     * while the poll gets the backup's last playlist, and the next poll takes it (a poll never waits long on it).
     */
    static final long REFRESH_WAIT_MS = 300;
    /** A refresh still not in after this long has failed. */
    static final long REFRESH_TIMEOUT_MS = 4_000;
    /**
     * Refreshes in a row that may fail before the backup in use is given up. One slow answer is
     * bridged by serving its last playlist; after that it has no new segments left to give.
     */
    static final int MAX_REFRESH_FAILURES = 2;
    /**
     * Requests that outlive their budget keep a thread until their own timeout; this caps how many. One per player
     * type, and room for the requests an ended search left still running (they don't stop when it does), so the next
     * search's types don't queue behind them.
     */
    private static final int MAX_THREADS = 18;

    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(MAX_THREADS, runnable -> {
        Thread thread = new Thread(runnable, "TwitchMorphed-backup");
        thread.setDaemon(true);
        return thread;
    });
    /** Refreshes of the backup in use, kept apart so a search's slow requests cannot delay them. */
    private static final ExecutorService REFRESHES = Executors.newFixedThreadPool(2, runnable -> {
        Thread thread = new Thread(runnable, "TwitchMorphed-refresh");
        thread.setDaemon(true);
        return thread;
    });
    /** Runs whole searches (one per stream at a time), which then fan out on {@link #EXECUTOR}. */
    private static final ExecutorService SEARCHES = Executors.newCachedThreadPool(runnable -> {
        Thread thread = new Thread(runnable, "TwitchMorphed-search");
        thread.setDaemon(true);
        return thread;
    });

    /** An ask ahead not made: a break (or its search) started before its turn came. */
    private static final class HeldOff extends IOException {
        HeldOff() {
            super("a break started before its turn");
        }
    }

    /** Outcome of trying one player type, computed off the session lock and applied afterwards. */
    private static final class Attempt {
        /** Master playlist to keep for next time, or null to forget the cached one. */
        String master;
        boolean failed;
        String error;
        Result result;
    }

    /** The other players' master playlists asked for ahead of a break (a few at a time, apart from searches). */
    private static final String AHEAD_THREAD = "TwitchMorphed-ahead";
    private static final ExecutorService AHEAD = Executors.newFixedThreadPool(3, runnable -> {
        Thread thread = new Thread(runnable, AHEAD_THREAD);
        thread.setDaemon(true);
        return thread;
    });

    private final Http http;
    private final AccessTokenClient tokens;
    private final Logger logger;
    private final LongSupplier clock;
    private final Problem.Reporter problems;

    public BackupStreamFinder(Http http, AccessTokenClient tokens, Logger logger, LongSupplier clock, Problem.Reporter problems) {
        this.http = http;
        this.tokens = tokens;
        this.logger = logger;
        this.clock = clock;
        this.problems = problems;
    }

    /**
     * A clean playlist for {@code target}, or null for now: when every player type has ads too, or
     * when the search takes longer than the player should wait. A search that runs over keeps going
     * in the background and stores what it finds, so the next poll (about 2 seconds later) uses it.
     */
    Result find(StreamSession session, MasterPlaylist.Variant target) {
        String key = UrlKey.of(target.url);
        Result committed = session.backupResults.get(key);
        if (committed != null) {
            // Own threads: a search's slow requests must not hold up the stream already being served.
            StreamSession.Refresh pending = session.refreshes.get(key);
            // A refresh that came in since the last poll: taken, and the next one started at once (so one is
            // always on its way: a slow one doesn't halve how often the backup moves on).
            String earlier = null;
            String earlierFailure = null; // (a refresh that came back failed: counted, as any failed refresh)
            if (pending != null && pending.url.equals(committed.url) && pending.future.isDone()) {
                try {
                    earlier = pending.future.get();
                    if (earlier == null) earlierFailure = "refresh failed";
                } catch (ExecutionException e) {
                    earlierFailure = "refresh crashed (" + e.getCause() + ")";
                    problems.report(Problem.PROCESSING_FAILED, "backup refresh: " + e.getCause());
                } catch (java.util.concurrent.CancellationException cancelled) {
                    earlier = null;
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return committed;
                }
                session.refreshes.remove(key, pending);
                pending = null;
            }
            if (pending == null || !pending.url.equals(committed.url)) {
                String url = committed.url;
                pending = new StreamSession.Refresh(url, REFRESHES.submit(() -> fetchPlaylist(url)), System.nanoTime());
                session.refreshes.put(key, pending);
            }
            String playlist;
            String failure = null;
            try {
                playlist = pending.future.get(REFRESH_WAIT_MS, TimeUnit.MILLISECONDS);
                session.refreshes.remove(key, pending);
                if (playlist == null && earlier != null) playlist = earlier; // (the one that came in meanwhile)
                else if (playlist == null) failure = "refresh failed";
            } catch (TimeoutException e) {
                if (earlier != null) {
                    playlist = earlier; // the fresh one is still on its way: the one that came in meanwhile now
                } else if (earlierFailure != null) {
                    playlist = null; // the one before failed: that counts now (the fresh one goes on meanwhile)
                    failure = earlierFailure;
                } else if ((System.nanoTime() - pending.startedAt) / 1_000_000 < REFRESH_TIMEOUT_MS) {
                    // Still on its way: the backup's last playlist now, the refresh on the next poll.
                    return committed;
                } else {
                    pending.future.cancel(true);
                    session.refreshes.remove(key, pending);
                    playlist = null;
                    failure = "too slow to refresh";
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return committed;
            } catch (ExecutionException e) {
                session.refreshes.remove(key, pending);
                playlist = null;
                failure = "refresh crashed (" + e.getCause() + ")";
                problems.report(Problem.PROCESSING_FAILED, "backup refresh: " + e.getCause());
            }
            if (failure != null) {
                int failures = session.refreshFailures.merge(key, 1, Integer::sum);
                if (failures < MAX_REFRESH_FAILURES) {
                    // Serving the last good backup playlist again keeps the stream on one source; cutting
                    // the ad instead would switch sources back and forth and stall the player.
                    logger.log("Backup " + committed.playerType + " " + failure + ", serving its last playlist");
                    return committed;
                }
                // Its last playlist has nothing new any more: the player would stall until the break ends.
                logger.log("Backup " + committed.playerType + " " + failure + " " + failures + " times in a row, looking for another");
                session.backupResults.remove(key);
                session.refreshFailures.remove(key);
            } else if (isClean(playlist)) {
                session.refreshFailures.remove(key);
                Result refreshed = new Result(committed.playerType, playlist, committed.url, committed.resolution, committed.target);
                session.backupResults.put(key, refreshed);
                return refreshed;
            } else {
                session.refreshFailures.remove(key);
                session.backupResults.remove(key);
            }
        }

        Future<Result> search;
        synchronized (session.searchLock) {
            if (session.pendingSearch != null && session.pendingSearch.isDone()) session.pendingSearch = null;
            if (session.pendingSearch == null) {
                // The player asks for a new playlist every couple of seconds. When no player type was
                // ad-free, searching again right away only floods Twitch with requests, which it
                // answers by throttling the whole app (chat included).
                if (clock.getAsLong() - session.lastEmptySearchAt < EMPTY_SEARCH_COOLDOWN_MS) {
                    logger.log("Backup search paused (nothing ad-free " + (clock.getAsLong() - session.lastEmptySearchAt) + "ms ago)");
                    return null;
                }
                session.pendingSearch = SEARCHES.submit(() -> search(session, target));
            }
            search = session.pendingSearch;
        }
        try {
            Result result = search.get(PLAYER_WAIT_MS, TimeUnit.MILLISECONDS);
            // A search started for another quality stored its result for that one.
            return result != null && key.equals(UrlKey.of(result.target)) ? result : null;
        } catch (TimeoutException e) {
            // A lower quality clean stream may already be in while better ones are still being asked.
            Result provisional = session.backupResults.get(key);
            logger.log("Backup search still running, " + (provisional == null ? "cutting the ad out meanwhile"
                    : "serving " + provisional.playerType + " " + provisional.resolution + " meanwhile"));
            return provisional;
        } catch (ExecutionException e) {
            // The search itself crashed: the ad is served empty instead, and the user is told.
            logger.log("Backup search failed: " + e.getCause());
            problems.report(Problem.PROCESSING_FAILED, "backup search: " + e.getCause());
            return null;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        }
    }

    /**
     * Tries every player type at once and stores the best clean one for {@code target}. A clean result
     * is stored as soon as it arrives, so polls can use it; a better quality one replaces it if it comes
     * in later. Nothing is stored when the ad break ended meanwhile.
     */
    private Result search(StreamSession session, MasterPlaylist.Variant target) {
        String key = UrlKey.of(target.url);
        int generation = session.breakGeneration.get();
        long deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(SEARCH_BUDGET_MS);
        CompletionService<Attempt> completions = new ExecutorCompletionService<>(EXECUTOR);
        Map<Future<Attempt>, Integer> rankOf = new HashMap<>();
        List<Future<Attempt>> futures = new ArrayList<>();
        for (int rank = 0; rank < PLAYER_TYPES.size(); rank++) {
            String playerType = PLAYER_TYPES.get(rank);
            Long failedAt = session.failedPlayerTypes.get(playerType);
            if (failedAt != null && clock.getAsLong() - failedAt < FAILED_TYPE_RETRY_MS) continue;
            String cachedMaster = session.backupMasters.get(playerType);
            Future<Attempt> future = completions.submit(() -> attempt(session, cachedMaster, target, playerType));
            rankOf.put(future, rank);
            futures.add(future);
        }
        if (futures.isEmpty()) return null;

        Result best = null;
        int bestRank = Integer.MAX_VALUE;
        boolean[] done = new boolean[PLAYER_TYPES.size()];
        for (int rank = 0; rank < done.length; rank++) done[rank] = !rankOf.containsValue(rank);
        int failed = 0;
        String lastError = null;

        for (int received = 0; received < futures.size(); received++) {
            Future<Attempt> finished;
            try {
                finished = completions.poll(Math.max(0, deadline - System.nanoTime()), TimeUnit.NANOSECONDS);
            } catch (InterruptedException e) {
                break;
            }
            if (finished == null) {
                logger.log("Backup search ran out of time");
                break;
            }
            int rank = rankOf.get(finished);
            String playerType = PLAYER_TYPES.get(rank);
            done[rank] = true;
            Attempt attempt;
            try {
                attempt = finished.get();
            } catch (ExecutionException e) {
                // A crash (for example an answer it could not read) counts as a failed type, so E2
                // still shows when every type fails this way.
                attempt = new Attempt();
                attempt.failed = true;
                attempt.error = playerType + ": " + e.getCause();
            } catch (InterruptedException e) {
                break;
            }
            // The break ended meanwhile: stop here, and drop the requests still running below.
            if (session.breakGeneration.get() != generation) break;

            if (attempt.failed) {
                session.failedPlayerTypes.put(playerType, clock.getAsLong());
                failed++;
                lastError = attempt.error;
                logger.log("Backup " + attempt.error);
            }
            if (attempt.master != null) session.backupMasters.put(playerType, attempt.master);
            else {
                session.backupMasters.remove(playerType);
                session.backupMastersAt.remove(playerType);
            }

            if (attempt.result != null && rank < bestRank) {
                best = attempt.result;
                bestRank = rank;
                session.backupResults.put(key, best);
                // A new backup starts with a clean slate; the old one's failed refreshes are not its own.
                session.refreshFailures.remove(key);
                // The break may have ended while it was stored: take it back out then.
                if (session.breakGeneration.get() != generation) {
                    session.backupResults.remove(key, best);
                    break;
                }
                logger.log("Clean " + playerType + " playlist " + best.resolution + " for " + session.channel);
            } else if (attempt.result == null && !attempt.failed) {
                logger.log("Backup " + playerType + " also has ads");
            }
            // Done once nothing better can still come in.
            if (best != null && allDone(done, bestRank)) break;
        }
        for (Future<Attempt> future : futures) future.cancel(true);

        if (session.breakGeneration.get() != generation) return null;
        // Every type erroring (rather than having ads) points at a changed token or usher API.
        if (best == null && failed == futures.size()) problems.report(Problem.BACKUPS_UNAVAILABLE, lastError);
        if (best != null) {
            logger.log("Using " + best.playerType + " playlist " + best.resolution + " for " + session.channel);
        } else {
            session.lastEmptySearchAt = clock.getAsLong();
        }
        return best;
    }

    private static boolean allDone(boolean[] done, int beforeRank) {
        for (int rank = 0; rank < beforeRank; rank++) {
            if (!done[rank]) return false;
        }
        return true;
    }

    /**
     * Every other player's master playlist for the stream, asked for while no break is on (a token asked inside a
     * break gets a pre-roll of its own: Purple AdBlock's measurements), kept in session.backupMasters for its breaks.
     */
    void askAhead(StreamSession session) {
        List<String> asked = new ArrayList<>();
        long now = clock.getAsLong();
        for (String playerType : PLAYER_TYPES) {
            if (session.pendingMasters.containsKey(playerType)) continue;
            // (one had from a search or a player before this one: its age counts from now)
            Long at = session.backupMasters.containsKey(playerType)
                    ? session.backupMastersAt.computeIfAbsent(playerType, k -> now) : null;
            boolean renew = at != null && now - at >= RENEW_MS;
            if (at != null && !renew) continue;
            Long failedAt = session.failedPlayerTypes.get(playerType); // (as a search leaves it a while)
            if (failedAt != null && clock.getAsLong() - failedAt < FAILED_TYPE_RETRY_MS) continue;
            java.util.concurrent.FutureTask<String> task = ask(session, playerType, true);
            if (session.pendingMasters.putIfAbsent(playerType, task) != null) continue;
            // (one that came in just now is kept before it stops being on its way: looked for once this one is)
            if (!renew && session.backupMasters.containsKey(playerType)) {
                session.pendingMasters.remove(playerType, task);
                continue;
            }
            asked.add(playerType);
            AHEAD.execute(task);
        }
        if (!asked.isEmpty()) logger.log("Asking Twitch's other players for " + session.channel + " ahead of its ad breaks");
    }

    /**
     * A master asked for ahead is asked for anew, outside a break, once this old: one unread for 20 minutes or more
     * often begins with a pre-roll of its own (Purple AdBlock's measurements).
     */
    static final long RENEW_MS = 10 * 60 * 1000;

    /**
     * How long an attempt waits for the same player's master playlist already on its way (asked ahead, or by an
     * earlier search still finishing) before asking itself: a slow ask never holds up a search for its whole time.
     */
    static final long PENDING_WAIT_MS = 2_000;

    /**
     * An ask for a player's master playlist that others can wait on while it's on its way (see
     * session.pendingMasters): what it gets is kept before it stops being on its way, so no one asks again between.
     */
    private java.util.concurrent.FutureTask<String> ask(StreamSession session, String playerType, boolean ahead) {
        return new java.util.concurrent.FutureTask<String>(() -> {
            // An ask ahead whose turn came only once a break (or its search) started is held off: asked inside a
            // break, a token gets a pre-roll of its own. A search that takes it over asks it (on its own thread).
            if (ahead && AHEAD_THREAD.equals(Thread.currentThread().getName())
                    && (session.inAdBreak || session.searching.get())) {
                throw new HeldOff();
            }
            return fetchMaster(session, playerType);
        }) {
            @Override
            protected void done() {
                try {
                    if (!isCancelled()) {
                        String master = get();
                        if (ahead) { // (asked outside a break: newer than the one it renews)
                            session.backupMasters.put(playerType, master);
                            session.backupMastersAt.put(playerType, clock.getAsLong());
                        } else {
                            session.backupMasters.putIfAbsent(playerType, master);
                        }
                    }
                } catch (ExecutionException e) {
                    if (ahead && !(e.getCause() instanceof HeldOff)) {
                        logger.log("Backup " + playerType + " not had ahead: " + e.getCause().getMessage());
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    session.pendingMasters.remove(playerType, this);
                }
            }
        };
    }

    /**
     * A player's master playlist for a search that has none: the one already on its way (waited for a while), the
     * one just come in, or asked for here (and marked on its way, so asking ahead doesn't ask for it again).
     */
    private String sharedMaster(StreamSession session, String playerType) throws IOException, InterruptedException {
        java.util.concurrent.FutureTask<String> task = ask(session, playerType, false);
        Future<String> pending = session.pendingMasters.putIfAbsent(playerType, task);
        if (pending == null) {
            // (one that came in just now is kept before it stops being on its way: looked for once this one is)
            String arrived = session.backupMasters.get(playerType);
            if (arrived != null) {
                session.pendingMasters.remove(playerType, task);
                return arrived;
            }
            pending = task;
        }
        // An ask not started yet (asking ahead waits its turn) is made here and now, not waited on and then made
        // twice; one already running elsewhere goes on there (run does nothing then).
        if (pending instanceof java.util.concurrent.FutureTask) ((java.util.concurrent.FutureTask<?>) pending).run();
        try {
            return pending.get(PENDING_WAIT_MS, TimeUnit.MILLISECONDS);
        } catch (ExecutionException e) {
            Throwable cause = e.getCause();
            // The search ended while this was asked for: nothing more is asked for it.
            if (cause instanceof java.io.InterruptedIOException || Thread.currentThread().isInterrupted()) {
                throw new InterruptedException("the search ended");
            }
            if (pending != task) return fetchMaster(session, playerType); // (another's failed: asked again here)
            if (cause instanceof IOException) throw (IOException) cause;
            if (cause instanceof RuntimeException) throw (RuntimeException) cause;
            throw new IOException(String.valueOf(cause));
        } catch (java.util.concurrent.CancellationException | java.util.concurrent.TimeoutException e) {
            if (Thread.currentThread().isInterrupted()) throw new InterruptedException("the search ended");
            return fetchMaster(session, playerType); // (slow elsewhere: asked again here)
        }
    }

    private Attempt attempt(StreamSession session, String cachedMaster, MasterPlaylist.Variant target, String playerType) {
        Attempt attempt = new Attempt();
        String master = cachedMaster;
        // A cached master playlist can expire; only then is it worth asking for a fresh token.
        // A playlist that merely has ads keeps its master: the ad is in the stream, not the token.
        for (int round = 0; round < 2; round++) {
            boolean fresh = master == null;
            if (fresh) {
                try {
                    // (a cached master that expired is asked for afresh: the shared one would be that same one)
                    master = round == 0 ? sharedMaster(session, playerType) : fetchMaster(session, playerType);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt(); // (the search is over: its time ran out, or the break ended)
                    attempt.failed = true;
                    attempt.error = playerType + ": the search ended while it was being asked for";
                    return attempt;
                } catch (IOException e) {
                    attempt.failed = true;
                    attempt.error = playerType + ": " + e.getMessage();
                    return attempt;
                }
            }
            attempt.master = master;

            MasterPlaylist.Variant variant = MasterPlaylist.parse(master).closestTo(target);
            if (variant == null) {
                // Audio only: this type simply has no audio rendition, the master stays good.
                if (target.resolution == null) return attempt;
                // A cached master may be an old or odd one: ask for a fresh one before giving up.
                if (!fresh) {
                    master = null;
                    continue;
                }
                // No video quality at all: not a usable master playlist, so neither an ad nor worth keeping.
                attempt.master = null;
                attempt.failed = true;
                attempt.error = playerType + ": no video quality in its master playlist";
                return attempt;
            }
            String url = resolve(session.masterUrl, variant.url);
            String playlist = fetchPlaylist(url);
            if (playlist != null) {
                if (isClean(playlist)) attempt.result = new Result(playerType, playlist, url, variant.resolution, target.url);
                return attempt;
            }

            // The media playlist could not be loaded: the cached master has expired.
            attempt.master = null;
            master = null;
            if (fresh) {
                // Not loaded even from a fresh master playlist: a failure, not an ad (counted towards E2).
                attempt.failed = true;
                attempt.error = playerType + ": its media playlist couldn't be loaded";
                break;
            }
        }
        return attempt;
    }

    private String fetchMaster(StreamSession session, String playerType) throws IOException {
        AccessTokenClient.Token token = tokens.fetch(session.channel, playerType);
        if (token == null) throw new IOException("no access token");
        Http.Response response = http.get(usherUrl(session.masterUrl, token), Collections.emptyMap());
        if (!response.isOk()) throw new IOException("usher returned " + response.status);
        return response.body;
    }

    /** The media playlist, or null when it could not be loaded. */
    private String fetchPlaylist(String url) {
        try {
            Http.Response response = http.get(url, Collections.emptyMap());
            return response.isOk() ? response.body : null;
        } catch (IOException e) {
            return null;
        }
    }

    /**
     * Ad-free: segments, none an ad, and no ad announced (Purple AdBlock's measurements: a copy that announces one
     * carries it on its next read; taken, it would be dropped again at once, the stream switching back and forth).
     */
    static boolean isClean(String playlist) {
        if (playlist == null || app.morphed.extension.twitch.hls.AdMarkers.hasStitchedAdTags(playlist)) return false;
        MediaPlaylist parsed = MediaPlaylist.parse(playlist);
        return !parsed.segments.isEmpty() && !parsed.hasAdSegments();
    }

    private static String resolve(String baseUrl, String url) {
        if (url.startsWith("http://") || url.startsWith("https://")) return url;
        try {
            return URI.create(baseUrl).resolve(url).toString();
        } catch (IllegalArgumentException e) {
            return url;
        }
    }

    /** The app's own usher URL with the token and signature swapped for the backup ones. */
    public static String usherUrl(String masterUrl, AccessTokenClient.Token token) {
        int queryStart = masterUrl.indexOf('?');
        String base = queryStart >= 0 ? masterUrl.substring(0, queryStart) : masterUrl;
        StringBuilder query = new StringBuilder();
        if (queryStart >= 0) {
            for (String parameter : masterUrl.substring(queryStart + 1).split("&")) {
                if (parameter.isEmpty() || parameter.startsWith("token=") || parameter.startsWith("sig=")) continue;
                query.append(parameter).append('&');
            }
        }
        query.append("sig=").append(encode(token.signature)).append("&token=").append(encode(token.value));
        return base + "?" + query;
    }

    private static String encode(String value) {
        try {
            return URLEncoder.encode(value, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            throw new IllegalStateException(e);
        }
    }
}
