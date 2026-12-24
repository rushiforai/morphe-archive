package app.tweakbox.extension.reddit;

import android.annotation.SuppressLint;
import android.content.Context;
import android.net.ConnectivityManager;
import android.os.SystemClock;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/**
 * One room list, published index and history reader per active session. All state changes run on one writer thread.
 * Older messages are requested only while an open search needs them, one request at a time.
 */
final class ChatDirectory {
    /** What a search can tell the user about work in its scope. */
    enum Progress { IDLE, LISTING, LOADING, WAITING, PAUSED, FULL }

    /** Where the current search stands. */
    static final class Work {
        static final Work NONE = new Work(Progress.IDLE, 0, false);
        final Progress state;
        /** Everything newer has been searched. Zero when unknown or when nothing is missing. */
        final long reached;
        /** Older messages in scope have not been read. The results on screen may still be all that is needed. */
        final boolean more;

        private Work(Progress state, long reached, boolean more) {
            this.state = state;
            this.reached = reached;
            this.more = more;
        }
    }

    private static final long RETRY_MS = 60_000;
    private static final long MAX_RETRY_MS = 1_800_000;
    private static final long LOCAL_REFRESH_MS = 30_000;
    /** Leaves room for a query or a request between two batches. */
    private static final long COPY_GAP_MS = 60;
    private static final long PUBLISH_MS = 700;
    /** Pause between requests. */
    private static final long GAP_MS = 200;
    /** Messages kept in memory. Saved messages beyond it are searched in storage. */
    private static final long BUDGET = Math.max(16L << 20, Runtime.getRuntime().maxMemory() / 6);

    private final ScheduledExecutorService writer = Executors.newSingleThreadScheduledExecutor();
    final ChatStorage storage = new ChatStorage(BUDGET);
    private final ChatCatalog catalog = new ChatCatalog();
    private final ChatRoomPages pages = new ChatRoomPages();
    private final Set<Runnable> listeners = new HashSet<>();
    /** Visible views. True means a search is open. */
    private final Map<Object, Boolean> viewers = new HashMap<>();
    /** Rooms that refused or broke in this session. Never ask again and again. */
    private final Set<String> skipped = new HashSet<>();
    /** Groups whose member list was asked for in this session. */
    private final Set<String> listed = new HashSet<>();
    /** Requests sent for the last message of a chat. A chat with nothing but other events must not ask for ever. */
    private final Map<String, Integer> glances = new HashMap<>();
    private static final int GLANCES = 3;
    private volatile List<String> glancing = Collections.emptyList();
    private boolean pinsRead;
    private ScheduledFuture<?> next;
    private long nextAt;
    private long refreshAt;
    private int listFailures;
    private int failures;
    private String logged;
    private long published;
    private long publishCost;
    private Context app;
    private Object session;
    private volatile ChatPreferences.Keep keep = ChatPreferences.Keep.SAVED;
    /** A settings change is waiting for the writer. Stop long work early. */
    private volatile boolean changing;
    private volatile long retryAt;
    private volatile boolean revoked;
    private Object asking;
    private volatile ChatDemand demand;
    private String lastKey;
    private volatile long notBefore;
    private volatile int spent;
    /** Show the first answer to a new search at once. */
    private volatile boolean eager;
    private volatile boolean stale;
    volatile Work work = Work.NONE;
    volatile boolean preparing;
    volatile boolean incomplete;
    volatile ChatRooms.Report report;
    volatile ChatCache snapshot;

    synchronized void prepare(Context context, Object active) {
        if (revoked || preparing || SystemClock.elapsedRealtime() < refreshAt) return;
        app = context.getApplicationContext();
        session = active;
        preparing = true;
        writer.execute(this::load);
    }

    synchronized void watch(Runnable ready) { if (!revoked) listeners.add(ready); }
    synchronized void unwatch(Runnable ready) { listeners.remove(ready); }

    /** Call when a view appears on or leaves the screen. Nothing is requested while no view is visible. */
    synchronized void attend(Object viewer, boolean visible, boolean searching) {
        if (revoked) return;
        if (!visible) {
            viewers.remove(viewer);
            return;
        }
        viewers.put(viewer, searching);
        if (searching && stale) writer.execute(this::commit);
        wake(0);
    }

    /**
     * Say what the open search needs, or null for nothing. A new search may wait {@code delay} so that typing does not
     * start requests for every letter.
     */
    synchronized void demand(Object viewer, ChatDemand next, long delay) {
        if (revoked) return;
        if (next == null) {
            if (asking != viewer) return;
            asking = demand = null;
            work = Work.NONE;
            return;
        }
        boolean fresh = demand == null || !demand.key.equals(next.key);
        asking = viewer;
        demand = next;
        if (fresh) {
            if (!next.key.equals(lastKey)) spent = 0;
            lastKey = next.key;
            boolean waiting = next.settled == 0 && !next.rooms.isEmpty() && keep != ChatPreferences.Keep.OFF;
            work = waiting ? new Work(Progress.LOADING, 0, true) : Work.NONE;
            notBefore = SystemClock.elapsedRealtime() + delay;
            eager = true;
        }
        wake(fresh ? delay : 0);
    }

    /** These chats are on screen. Show their last message, and ask Reddit only where it is missing or too old. */
    synchronized void glance(List<String> rooms) {
        if (revoked || rooms.equals(glancing)) return;
        glancing = rooms;
        wake(0);
    }

    /** The user asked to look further back than one search does by itself. */
    synchronized void further() {
        spent = 0;
        if (work.state == Progress.PAUSED) work = new Work(Progress.LOADING, work.reached, true);
        wake(0);
    }

    private synchronized boolean searching() { return viewers.containsValue(true); }
    private synchronized boolean visible() { return !viewers.isEmpty(); }

    /** Reddit's own manifest grants the network permission. */
    @SuppressLint("MissingPermission")
    private boolean metered() {
        ConnectivityManager network = (ConnectivityManager) app.getSystemService(Context.CONNECTIVITY_SERVICE);
        return network == null || network.isActiveNetworkMetered();
    }

    /** Run the next step after {@code delay}, or earlier when one is already due before that. */
    private synchronized void wake(long delay) {
        if (revoked || session == null) return;
        long due = SystemClock.elapsedRealtime() + delay;
        if (next != null) {
            if (nextAt <= due) return;
            next.cancel(false);
        }
        nextAt = due;
        next = writer.schedule(this::step, delay, TimeUnit.MILLISECONDS);
    }

    Progress progress() {
        if (revoked || keep == ChatPreferences.Keep.OFF) return Progress.IDLE;
        boolean waiting = SystemClock.elapsedRealtime() < retryAt;
        if (preparing && !pages.resting()) return waiting ? Progress.WAITING : Progress.LISTING;
        Progress state = work.state;
        return state == Progress.LOADING && waiting ? Progress.WAITING : state;
    }

    /** True when network history reads are permitted by the current retention setting. */
    boolean canFetch() {
        return !revoked && keep != ChatPreferences.Keep.OFF;
    }

    private void report(Progress state, ChatHistory.Step next) {
        long reached = next == null || next.page.time == Long.MAX_VALUE ? 0 : next.page.time;
        Work before = work;
        synchronized (this) {
            if (demand == null) return;
            work = new Work(state, reached, next != null);
        }
        if (before.state == state && before.more == (next != null)) return;
        // Results first, so a finished search never looks empty for a moment.
        if (state != Progress.LOADING && stale && searching()) commit();
        else publish(snapshot);
    }

    /** Apply the current setting. Saved files of every account go when asked, or when saving is turned off. */
    synchronized void apply(Context context, boolean erase, Runnable done) {
        if (revoked) return;
        Context target = context.getApplicationContext();
        changing = true;
        writer.execute(() -> {
            changing = false;
            ChatPreferences.Keep next = ChatPreferences.keep(target);
            boolean wipe = erase || next != ChatPreferences.Keep.SAVED;
            try {
                if (wipe) {
                    storage.close();
                    storage.error = false;
                    if (!ChatStorage.deleteAll(target)) ChatSearch.logFailure("Could not delete saved history", null);
                }
                keep = next;
                if (snapshot != null) {
                    // Deleted rows must count as missing. A new file would otherwise record them as read without having them.
                    if (wipe) {
                        catalog.clearHistory();
                        skipped.clear();
                        catalog.seed();
                    }
                    if (next == ChatPreferences.Keep.SAVED) save();
                    commit();
                }
            } catch (RuntimeException failure) {
                storageFailed();
            }
            // A list that was never read, because search was off, loads the next time Chats or search is open.
            incomplete = next != ChatPreferences.Keep.OFF && !pages.resting();
            refreshAt = 0;
            wake(0);
            done.run();
        });
    }

    /** The user changed how much may be saved. */
    synchronized void limit(Context context, Runnable done) {
        if (revoked) return;
        Context target = context.getApplicationContext();
        writer.execute(() -> {
            try {
                storage.limit(target, catalog);
            } catch (RuntimeException failure) {
                storageFailed();
            }
            wake(0);
            done.run();
        });
    }

    /** Saving stopped. Messages that were only in the file count as missing again, so search can ask for them. */
    private void storageFailed() {
        storage.failure();
        if (catalog.floor == 0) return;
        catalog.clearHistory();
        skipped.clear();
        catalog.seed();
        if (snapshot != null) commitSoon();
    }

    private void save() {
        try {
            storage.begin(app, snapshot.currentUserId, catalog, pages);
        } catch (RuntimeException failure) {
            storageFailed();
        }
    }

    synchronized void revoke() {
        revoked = true;
        listeners.clear();
        viewers.clear();
        snapshot = null;
        // Pending tasks check revocation before reading, publishing or writing.
        writer.execute(storage::close);
        writer.shutdown();
    }

    private void publish(ChatCache cache) {
        if (revoked) return;
        if (cache != null && cache.browse == null) {
            try {
                cache.prepareBrowse();
            } catch (InterruptedException cancelled) {
                Thread.currentThread().interrupt();
                return;
            }
        }
        synchronized (this) {
            if (revoked) return;
            snapshot = cache;
            for (Runnable listener : listeners) listener.run();
        }
    }

    private void check(String user) throws InterruptedException, IOException {
        if (revoked || user == null || !user.equals(ChatCache.safeCurrentUserId(session))) {
            throw new InterruptedException();
        }
        if (changing) throw new IOException();
    }

    private void load() {
        if (revoked) return;
        keep = ChatPreferences.keep(app);
        boolean localReady = false;
        try {
            ChatCache local = ChatCache.loadGlobal(app, session);
            String me = local.currentUserId;
            if (me == null || me.isEmpty()) throw new IOException();
            check(me);
            // Oldest evidence first: saved rooms, then the native cache, then the server.
            if (keep == ChatPreferences.Keep.SAVED) {
                try {
                    storage.open(app, me);
                    storage.directory(catalog, pages);
                } catch (RuntimeException error) {
                    storageFailed();
                }
            }
            catalog.local(session, local);
            localReady = true;
            try {
                storage.preload(catalog);
            } catch (RuntimeException error) {
                storageFailed();
            }
            boolean traversing = false;
            if (keep != ChatPreferences.Keep.OFF) {
                if (pages.resting() && System.currentTimeMillis() >= pages.due) pages.restart();
                traversing = !pages.resting();
                // Never publish the SDK-only list before applying account pins.
                pins(me, traversing);
                if (snapshot == null || traversing && storage.saving()) commit();
                // A chat that is already open does not wait for the whole list.
                if (traversing) catalog.seed();
                if (!pages.partial() || traversing) list(me);
            }
            check(me);
            catalog.seed();
            syncStorage();
            incomplete = false;
            listFailures = 0;
            commit();
        } catch (InterruptedException cancelled) {
            // Account changed or signed out.
        } catch (IOException | JSONException | RuntimeException error) {
            incomplete = true;
            listFailures++;
            delayed(error);
            if (!revoked) {
                ChatSearch.logFailure("Room directory incomplete" + reason(error), null);
                if (localReady) {
                    try {
                        catalog.seed();
                        syncStorage();
                        commit();
                    } catch (RuntimeException unavailable) {
                        ChatSearch.logFailure("Local history unavailable", null);
                    }
                }
            }
        } finally {
            synchronized (this) {
                preparing = false;
                refreshAt = SystemClock.elapsedRealtime() + (incomplete ? backoff(listFailures) : LOCAL_REFRESH_MS);
                publish(snapshot);
                wake(0);
            }
            String counts = !Diagnostics.RECORDING || report == null ? null : report.toString();
            if (!revoked && counts != null && !counts.equals(logged)) ChatSearch.logCounts(counts);
            logged = counts;
        }
    }

    private void list(String me) throws IOException, JSONException, InterruptedException {
        pages.collect(catalog, cursor -> {
            check(me);
            JSONObject page = ChatDirectoryClient.read(session, cursor);
            check(me);
            return page;
        }, () -> {
            savedDirectory();
            commitSoon();
            ChatDemand wanted = demand;
            if (wanted == null || !wanted.whole || SystemClock.elapsedRealtime() < retryAt) return;
            try {
                advance(me, wanted);
            } catch (IOException failure) {
                delayed(failure);
            } catch (InterruptedException cancelled) {
                // The traversal makes the same check before its next page.
            }
        });
    }

    private void pins(String me, boolean traversing) throws InterruptedException, IOException {
        if (pinsRead || (!traversing && catalog.hasSyncedPins())) return;
        check(me);
        try {
            catalog.pins(ChatDirectoryClient.pins(session, me));
            pinsRead = true;
        } catch (IOException | JSONException failure) {
            // Pin reads must never block room discovery or history.
            int code = code(failure);
            pinsRead = code == 404 || code == 405;
            delayed(failure);
            ChatSearch.logFailure("Using synced account pins" + reason(failure), null);
        }
    }

    private void delayed(Exception error) {
        if (code(error) == 429) {
            retryAt = SystemClock.elapsedRealtime() + ((ChatDirectoryClient.Failure) error).delayMs;
        }
    }

    private static long backoff(int failures) {
        return Math.min(MAX_RETRY_MS, RETRY_MS << Math.min(5, Math.max(0, failures - 1)));
    }

    private static int code(Exception error) {
        return error instanceof ChatDirectoryClient.Failure ? ((ChatDirectoryClient.Failure) error).code : 0;
    }

    private static String reason(Exception error) {
        int code = code(error);
        return code == 0 ? "" : " (HTTP " + code + ")";
    }

    private void savedDirectory() {
        if (revoked) return;
        try {
            storage.saveDirectory(catalog, pages);
        } catch (RuntimeException error) {
            storageFailed();
        }
    }

    private void syncStorage() {
        if (revoked) return;
        try {
            storage.sync(catalog, pages);
        } catch (RuntimeException error) {
            storageFailed();
        }
    }

    /** Rebuilding a large index takes time. Spend only a small part of the writer on it. */
    private void commitSoon() {
        stale = true;
        if (!searching()) return;
        if (eager || SystemClock.elapsedRealtime() - published >= Math.max(PUBLISH_MS, publishCost * 6)) commit();
    }

    private void commit() {
        if (revoked || !catalog.ready()) return;
        long start = SystemClock.elapsedRealtime();
        eager = false;
        if (Diagnostics.RECORDING) report = catalog.rooms.report(pages.complete);
        ChatCache next = catalog.snapshot();
        next.stored = storage.older(catalog);
        stale = false;
        publish(next);
        published = SystemClock.elapsedRealtime();
        publishCost = published - start;
    }

    /** One unit of work, then make room for other tasks. Stops by itself when nothing is needed or nobody looks. */
    private void step() {
        synchronized (this) { next = null; }
        if (revoked || changing || preparing || !visible()) return;
        long now = SystemClock.elapsedRealtime();
        if (incomplete && now >= refreshAt && now >= retryAt) {
            prepare(app, session);
            return;
        }
        if (snapshot == null) {
            if (incomplete) wake(Math.max(1000, Math.max(refreshAt, retryAt) - now));
            return;
        }
        if (keep == ChatPreferences.Keep.OFF) return;
        if (now < retryAt) {
            publish(snapshot);
            wake(retryAt - now);
            return;
        }
        if (demand != null && now < notBefore) {
            wake(notBefore - now);
            return;
        }
        long delay = -1;
        try {
            String me = snapshot.currentUserId;
            check(me);
            if (searching() && (glance(me) || advance(me, demand) || identify(me))) {
                delay = GAP_MS;
                commitSoon();
            }
            failures = 0;
        } catch (InterruptedException cancelled) {
            return;
        } catch (IOException | RuntimeException error) {
            failures++;
            retryAt = SystemClock.elapsedRealtime() + Math.min(MAX_RETRY_MS, 5000L << Math.min(8, failures - 1));
            delayed(error);
            if (!revoked && !changing) ChatSearch.logFailure("History paused" + reason(error), null);
            delay = Math.max(GAP_MS + 1, retryAt - SystemClock.elapsedRealtime());
        }
        if (delay != GAP_MS) {
            if (stale && searching()) commit();
            else if (delay > 0) publish(snapshot);
        }
        if (delay < 0) {
            // Search comes first. Saving what Reddit has cached fills the quiet time.
            try {
                if (storage.copy(catalog)) {
                    wake(COPY_GAP_MS);
                    return;
                }
            } catch (RuntimeException unavailable) {
                storageFailed();
            }
            // Nothing is needed. Try the list again later if it did not finish.
            if (!incomplete) return;
            delay = Math.max(1000, refreshAt - SystemClock.elapsedRealtime());
        }
        wake(delay);
    }

    /** Answer the open search with at most one request. Returns false when it needs none. */
    private boolean advance(String me, ChatDemand wanted) throws IOException, InterruptedException {
        if (wanted == null) return false;
        if (wanted.rooms.isEmpty()) {
            report(Progress.IDLE, null);
            return false;
        }
        if (wanted.whole && (resolve(me, wanted.rooms) || name(me, wanted.rooms))) return true;
        Set<String> rooms = catalog.within(wanted.rooms, wanted.query);
        ChatHistory.Step step = catalog.next(rooms, wanted.window, skipped);
        // The dates that were asked for are complete. The rest of the chat still loads, but no result waits for it.
        boolean rest = step == null && wanted.whole && wanted.window != ChatHistoryCursor.Window.ALL;
        if (rest) step = catalog.next(wanted.rooms, ChatHistoryCursor.Window.ALL, skipped);
        if (step == null) {
            // Their messages, if any can be read, join the search with the next step.
            if (resolve(me, wanted.rooms)) return true;
            report(Progress.IDLE, null);
            return false;
        }
        if (step.page.time <= wanted.settled) {
            report(Progress.IDLE, step);
            return false;
        }
        // Saving lets memory shrink. Without it, or with a limit on what is saved, memory can fill up.
        if (catalog.weight >= BUDGET) {
            report(Progress.FULL, rest ? null : step);
            return false;
        }
        if (spent >= wanted.budget(metered())) {
            report(rest ? Progress.IDLE : Progress.PAUSED, rest ? null : step);
            return false;
        }
        report(rest ? Progress.IDLE : Progress.LOADING, rest ? null : step);
        // One small answer can spare reading a whole group that these people were never in.
        if (wanted.query != null && wanted.query.bySender(me) && people(me, step.history.state.room.id)) return true;
        spent++;
        read(me, step);
        return true;
    }

    /** One newer last message at most. These answers are kept like any other, so a search never asks for them again. */
    private boolean glance(String me) throws IOException, InterruptedException {
        int known = catalog.glanced();
        for (String room : glancing) {
            if (skipped.contains(room) || glances.getOrDefault(room, 0) >= GLANCES) continue;
            ChatHistory.Step step = catalog.last(room, storage.older(catalog));
            if (step == null || catalog.weight >= BUDGET) continue;
            glances.merge(room, 1, Integer::sum);
            read(me, step);
            return true;
        }
        if (catalog.glanced() != known) commitSoon();
        return false;
    }

    private void read(String me, ChatHistory.Step step) throws IOException, InterruptedException {
        ChatHistory history = step.history;
        String room = history.state.room.id;
        ask(me, room, () -> {
            JSONObject page = ChatDirectoryClient.events(session, room, step.cursor.parameters(step.page));
            check(me);
            JSONArray events = page.optJSONArray("events");
            if (events == null) events = page.optJSONArray("chunk");
            long before = history.weight;
            history.ingest(events, step.cursor);
            catalog.weight += history.weight - before;
        });
        try {
            if (catalog.rooms.lost(room)) storage.purge(catalog, pages);
            else if (!skipped.contains(room)) storage.savePage(catalog, history);
        } catch (RuntimeException unavailable) {
            storageFailed();
        }
    }

    /** Small lookups that make every chat readable and findable by name. Each chat is asked once, ever. */
    private boolean identify(String me) throws IOException, InterruptedException {
        return name(me, Collections.emptySet()) || resolve(me, Collections.emptySet());
    }

    private boolean resolve(String me, Set<String> scope) throws IOException, InterruptedException {
        for (String room : catalog.unresolved(scope, Integer.MAX_VALUE)) {
            if (skipped.contains(room)) continue;
            ask(me, room, () -> {
                // Ask for state only. This returns no messages, and the answer is never requested twice.
                JSONObject state = ChatDirectoryClient.events(session, room, "before=0&after=0&include=state");
                check(me);
                catalog.resolve(room, state);
                catalog.seedRooms();
            });
            savedDirectory();
            return true;
        }
        return false;
    }

    private boolean name(String me, Set<String> scope) throws IOException, InterruptedException {
        for (String room : catalog.anonymous(scope, Integer.MAX_VALUE)) {
            if (skipped.contains(room)) continue;
            members(me, room, answer -> catalog.members(room, answer));
            catalog.rooms.asked(room);
            savedDirectory();
            return true;
        }
        return false;
    }

    /** Read who is in a group before its messages. Returns false when that is known, or was asked before. */
    private boolean people(String me, String room) throws IOException, InterruptedException {
        ChatRooms.Room group = catalog.rooms.get(room);
        if (group == null || group.people() != null || listed.contains(room)
                || group.type() == ChatRooms.Type.DIRECT || group.type() == ChatRooms.Type.COMMUNITY) return false;
        members(me, room, answer -> catalog.people(room, answer));
        listed.add(room);
        savedDirectory();
        return true;
    }

    private interface Answer { void use(JSONObject json) throws IOException, JSONException; }

    private void members(String me, String room, Answer answer) throws IOException, InterruptedException {
        ask(me, room, () -> {
            JSONObject members;
            try {
                members = ChatDirectoryClient.members(session, room);
            } catch (ChatDirectoryClient.Failure refused) {
                // This says nothing about the messages, so it must not count as lost access.
                if (refused.code == 403 || refused.code == 404) return;
                throw refused;
            }
            check(me);
            answer.use(members);
        });
        skipped.remove(room);
    }

    private interface Request { void run() throws IOException, JSONException, InterruptedException; }

    /** Connection, session and server problems stop the download. Anything else only concerns this room. */
    private void ask(String me, String room, Request request) throws IOException, InterruptedException {
        check(me);
        try {
            request.run();
        } catch (ChatDirectoryClient.Failure error) {
            if (error.code == 401 || error.code == 429 || error.code >= 500) throw error;
            if (error.code == 403 || error.code == 404) catalog.deny(room);
            else skipped.add(room);
        } catch (ChatDirectoryClient.Unreachable error) {
            throw error;
        } catch (IOException | JSONException malformed) {
            if (changing) throw new IOException();
            skipped.add(room);
        }
    }
}
