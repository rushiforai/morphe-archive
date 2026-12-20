package app.variablenine.archive.shift;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import app.variablenine.archive.core.Log;
import app.variablenine.archive.merge.Cursor;

/**
 * Asks the Arctic Shift archive what a person posted or commented.
 *
 * <p>Arctic Shift is a free service run by a volunteer, and a busy one. Asked on
 * 2026-12-12 the way this class asks it, it turned about every second question away
 * within a second or so, with status 422 and the words "Timeout. Maybe slow down a
 * bit": whatever the account, however many things were asked for and however far
 * apart the questions were, in runs of up to twenty seconds. The same question asked
 * again was answered, as a rule at the second try, now and then at the fourth. Its
 * own description says as much: "Sometimes the database needs to warm up, so if you
 * try again a second time, it might work."</p>
 *
 * <p>So a question that is turned away like that is asked again, a little later each
 * time, and eight times at the most: see {@link Search}. Everything else stays as
 * sparing as it can be: one search per page that is shown, a second question only
 * when something about the posts that comments are under is missing, the same search
 * never by two pages at once, and none at all for a while after the archive left
 * three searches in a row without an answer. Which posts the second question asks
 * about depends on what the archive's own records lack, and on nothing about the
 * person who is looking. How far down a list the archive is asked is another matter:
 * where nothing it returned for a page can be shown to that person, it is asked for
 * older things, a few times at the most.</p>
 *
 * <p>The requests go out over the platform's own connection, never through the Reddit
 * app's network stack. That stack adds the signed-in person's Reddit token and device
 * ids to everything that passes through it, and none of that may reach a third party.
 * What the archive is sent: the name of the profile that is being looked at, the time
 * from which on its things are wanted, the ids of posts that comments are under where
 * their titles or their marks are missing, and a name for this patch that is the same
 * on every phone. What it sees besides is the network address the request comes from,
 * as every server does.</p>
 */
public final class ArcticShift {

    /** Tests point this at a server on the same machine. */
    static volatile String base = "https://arctic-shift.photon-reddit.com";

    /**
     * Things asked for at once, the most the archive hands out with a fixed number. Fewer
     * would mean more requests for the same list, and asking for fewer did not make the
     * archive answer more often when that was tried. A hundred comments were up to half
     * a megabyte, a hundred posts up to one.
     */
    public static final int LIMIT = 100;
    /** Asked for instead when a hundred things were more than is taken in at once. */
    private static final int FEWER = 25;

    /** An answer took 1.7 to 3.5 seconds when this was written, over a fast line. */
    private static final int CONNECT_TIMEOUT_MS = 4_000;
    private static final int READ_TIMEOUT_MS = 8_000;
    /** A page of LIMIT things is up to about a megabyte. Far more than that is not taken in. */
    private static final int MAX_BYTES = 4 * 1024 * 1024;

    /**
     * How long a search waits after each try that the archive was too busy for, before
     * it asks again. One more try than there are waits. Tried against the archive with
     * these waits, six searches of which five were turned away at first were all
     * answered, after 2.5 to 7.5 seconds.
     */
    private static final long[] AGAIN_AFTER_MS = {500, 1_000, 2_000, 3_000, 4_000, 4_000, 4_000};
    /** Tests wait less. */
    static volatile long[] againAfterMs = AGAIN_AFTER_MS;
    /**
     * Tries of one search that may end otherwise than with the archive saying it is
     * busy: it cannot be reached, something on its side broke, or it asked for a rest.
     * Asking on and on helps less there, and costs a person on a bad connection more.
     */
    private static final int TRIES_OF_OTHER_KINDS = 3;
    /** No search begins another try after this long, whatever it has been waiting for. */
    private static final long LONGEST_SEARCH_MS = 45_000;
    static volatile long longestSearchMs = LONGEST_SEARCH_MS;
    /**
     * When the archive says "not now, come back in so many seconds", a search waits that
     * long, up to this, and asks again. The alternative is a list that ends early.
     */
    private static final long PATIENCE_MS = 30_000;

    /** How long an answer is kept that came when no page was waiting for it any more. */
    private static final long KEEP_MS = 3 * 60_000;
    static volatile long keepMs = KEEP_MS;
    /** How many such answers are kept at the most. One can be a megabyte of text. */
    private static final int KEPT = 4;

    /** The waits between the tries of the small question about posts. */
    private static final long[] LOOKUP_AGAIN_AFTER_MS = {400, 800};
    static volatile long[] lookupAgainAfterMs = LOOKUP_AGAIN_AFTER_MS;

    /**
     * After this many searches in a row that ended without an answer the archive is left
     * alone for a while, and for twice as long after every further one. Each of them has
     * asked up to eight times by then, so this is an archive that is down or cannot be
     * reached, and until it is back no page waits for it.
     */
    private static final int FAILURES_BEFORE_PAUSE = 3;
    private static final long PAUSE_MS = 30_000;
    private static final long LONGEST_PAUSE_MS = 5 * 60_000;
    /** The longest rest the archive is given when it asks for one. */
    private static final long LONGEST_REST_MS = 10 * 60_000;

    /** The archive takes up to 500 ids at once. */
    private static final int MOST_IDS = 400;

    /** No time at all: nothing is being waited for. */
    private static final long NEVER = Long.MIN_VALUE;

    /** What the archive has about a post that a comment is under. */
    public static final class About {
        /** Null: the archive has none. */
        public final String title;
        /** Whether the post was marked as mature when the archive saw it. Null: its record does not say. */
        public final Boolean mature;

        About(String title, Boolean mature) {
            this.title = title;
            this.mature = mature;
        }
    }

    /** A post the archive was asked about and does not have. */
    private static final About UNKNOWN = new About(null, null);

    /**
     * Posts that were asked about before. People comment under the same post many times,
     * and a list is scrolled page after page: without this the same posts would be
     * asked about with every page.
     */
    private static final Map<String, About> POSTS = new LinkedHashMap<String, About>(256, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, About> eldest) {
            return size() > 2_000;
        }
    };

    private static final Object LOCK = new Object();
    // With LOCK held.
    /** Searches in a row that ended without an answer. */
    private static int failures;
    /** Until when the archive is left alone because it did not answer. */
    private static long pausedUntil = NEVER;
    /** Until when the archive asked to be left alone. */
    private static long restUntil = NEVER;
    /** Goes up when tests start over: what was on its way before that tells nothing about the archive of now. */
    private static int generation;

    private ArcticShift() {
    }

    /** One answer of the archive. */
    public static final class Page {
        public final List<Thing> things;
        /** The archive returned as many things as were asked for, so it may hold older ones. */
        public final boolean more;

        Page(List<Thing> things, boolean more) {
            this.things = Collections.unmodifiableList(things);
            this.more = more;
        }
    }

    /** A request that can be given up from another thread. */
    public static final class Call {
        private final int generation;
        private volatile HttpURLConnection connection;
        private volatile boolean cancelled;

        public Call() {
            synchronized (LOCK) {
                generation = ArcticShift.generation;
            }
        }

        public void cancel() {
            cancelled = true;
            HttpURLConnection c = connection;
            if (c != null) {
                try {
                    c.disconnect();
                } catch (Throwable ignored) {
                    // Giving up cannot fail in a way that matters.
                }
            }
        }
    }

    /** Why a search ended without an answer. */
    public enum Trouble {
        /** The archive said it is too busy, every time it was asked. */
        BUSY,
        /** Something on the archive's side is broken. */
        DOWN,
        /** No connection to the archive, or no answer over it in time. */
        UNREACHABLE,
        /** The archive turned the question down as one it does not take. */
        REFUSED,
        /** The archive answered something that is not a list, or far too much. */
        UNREADABLE,
        /** The archive asked to be left alone for longer than a search waits. */
        RESTING,
        /** The archive is being left alone after searches without an answer. */
        PAUSED,
        /** Nobody wants the answer any more, or the search could not be run. */
        GIVEN_UP
    }

    /** Told when a search is over that somebody was promised word about. */
    public interface Late {
        void over(Search search);
    }

    /**
     * Searches that are on their way, and answers that came when no page was waiting for
     * them any more. What a {@link Search} keeps about how far it is, is read and written
     * with this held.
     */
    private static final Map<String, Search> SEARCHES = new LinkedHashMap<>();

    /**
     * One question to the archive about a person's things, asked until it is answered or
     * there is no point in asking on.
     *
     * <p>The archive turns many questions away at first and answers them a moment later,
     * so the question is asked again after a miss, with a longer wait each time. A page
     * waits for the answer as long as it can. If it cannot wait any longer, the search
     * goes on without it for a while: the answer is kept then, the person is told that
     * it has come, and the page takes it when it is loaded again. A second page that
     * wants the same answer while the search is on its way waits for the same search.</p>
     */
    public static final class Search {
        private final String key;
        private final boolean posts;
        /** Whose things, or with {@link #community} the community whose posts. */
        private final String author;
        /** Asked for the posts of a community, and not for a person's things. */
        private final boolean community;
        private final long notNewerThan;
        private final long startedMs = now();
        private final Call call = new Call();
        private final CountDownLatch over = new CountDownLatch(1);
        private final AtomicBoolean claimed = new AtomicBoolean();

        // With SEARCHES held.
        /** Pages that wait for the answer now. */
        private int waiting;
        /** Somebody was told that word would follow. */
        private Late late;
        private boolean done;
        private Page page;
        private Trouble trouble;
        private int tries;
        private long keptUntilMs;

        private Search(String key, boolean posts, String author, boolean community, long notNewerThan) {
            this.key = key;
            this.posts = posts;
            this.author = author;
            this.community = community;
            this.notNewerThan = notNewerThan;
        }

        /** A search that is over before it began: the archive is not asked now. */
        private static Search notAsked(Trouble why) {
            Search search = new Search(null, false, null, false, Cursor.NEWEST);
            search.claimed.set(true);
            search.done = true;
            search.trouble = why;
            search.over.countDown();
            return search;
        }

        /** @return true for the one caller that is to {@link #run} the search, on a thread that may wait */
        public boolean claim() {
            return claimed.compareAndSet(false, true);
        }

        public boolean isDone() {
            synchronized (SEARCHES) {
                return done;
            }
        }

        /** @return the archive's answer. Null: there is none, or none yet. */
        public Page page() {
            synchronized (SEARCHES) {
                return page;
            }
        }

        /** @return why the search ended without an answer. Null: it has not, or not yet. */
        public Trouble trouble() {
            synchronized (SEARCHES) {
                return trouble;
            }
        }

        /** @return how often the archive was asked */
        public int tries() {
            synchronized (SEARCHES) {
                return tries;
            }
        }

        /** Waits for the search to be over, for this long at the most. */
        public void await(long nanos) throws InterruptedException {
            over.await(nanos, TimeUnit.NANOSECONDS);
        }

        /**
         * A page that waited does not wait any longer: it has its answer, or the app gave
         * the page up. A search that nobody waits for and nobody was promised word about
         * is given up.
         */
        public void leave() {
            synchronized (SEARCHES) {
                waiting--;
                if (done || waiting > 0 || late != null) return;
                call.cancel();
                // Whoever wants the same answer from now on starts anew.
                if (key != null && SEARCHES.get(key) == this) SEARCHES.remove(key);
            }
        }

        /**
         * A page that waited cannot wait any longer, and tells the person that word will
         * follow. The search goes on.
         *
         * @return false if the search is over this very moment: then nothing is promised,
         *         and what it ended with is there to be read
         */
        public boolean leaveLate(Late then) {
            synchronized (SEARCHES) {
                waiting--;
                if (done) return false;
                late = then;
                return true;
            }
        }

        /** The search cannot be run: no thread is free for it. */
        public void abandon() {
            finish(null, Trouble.GIVEN_UP, 0);
        }

        /** Asks until there is an answer or no point in asking on. Never throws. */
        public void run() {
            Page got = null;
            Trouble why = Trouble.GIVEN_UP;
            int asked = 0;
            try {
                long[] waits = againAfterMs;
                int limit = LIMIT;
                int otherKinds = 0;
                while (!call.cancelled) {
                    long nowMs = now();
                    long spent = nowMs - startedMs;
                    if (asked > waits.length || spent > longestSearchMs) break;
                    long rest;
                    synchronized (LOCK) {
                        if (left(pausedUntil, nowMs) > 0) {
                            why = Trouble.PAUSED;
                            break;
                        }
                        rest = left(restUntil, nowMs);
                    }
                    if (rest > 0) {
                        why = Trouble.RESTING;
                        if (rest > PATIENCE_MS || spent + rest > longestSearchMs) break;
                        sleep(call, rest + 250);
                        continue;
                    }

                    asked++;
                    // How long to wait before the next try. Negative: there is none.
                    long wait;
                    try {
                        got = once(call, posts, author, community, notNewerThan, limit);
                        break;
                    } catch (Rest e) {
                        // The archive said for how long. The top of the loop waits, if that is not too long.
                        why = Trouble.RESTING;
                        wait = ++otherKinds < TRIES_OF_OTHER_KINDS ? 0 : -1;
                    } catch (Busy e) {
                        why = Trouble.BUSY;
                        wait = asked <= waits.length ? waits[asked - 1] : -1;
                    } catch (TooLarge e) {
                        why = Trouble.UNREADABLE;
                        wait = limit == FEWER ? -1 : 0;
                        limit = FEWER;
                    } catch (Refused e) {
                        why = Trouble.REFUSED;
                        wait = -1;
                    } catch (Unreadable e) {
                        why = Trouble.UNREADABLE;
                        wait = -1;
                    } catch (IOException e) {
                        why = e instanceof Down ? Trouble.DOWN : Trouble.UNREACHABLE;
                        wait = ++otherKinds < TRIES_OF_OTHER_KINDS && asked <= waits.length ? waits[asked - 1] : -1;
                    }
                    if (wait < 0 || call.cancelled) break;
                    sleep(call, wait);
                }
                if (got == null && call.cancelled) why = Trouble.GIVEN_UP;
            } catch (InterruptedException e) {
                why = Trouble.GIVEN_UP;
            } catch (Throwable t) {
                Log.w("search", t);
                why = Trouble.UNREADABLE;
            }
            try {
                if (got != null) {
                    succeeded(call);
                } else if (why != Trouble.GIVEN_UP && why != Trouble.PAUSED && why != Trouble.RESTING) {
                    // A rest the archive asked for is no failure of its: it said when to come back.
                    failed(call);
                }
            } finally {
                finish(got, why, asked);
            }
        }

        private void finish(Page got, Trouble why, int asked) {
            Late tell;
            synchronized (SEARCHES) {
                if (done) return;
                done = true;
                page = got;
                trouble = got == null ? why : null;
                tries = asked;
                // A page that waits now shows the answer, or says why there is none. The
                // word that was promised to an earlier one would say the same once more,
                // and "refresh" of a list that is just being filled.
                tell = waiting > 0 ? null : late;
                late = null;
                if (key != null && SEARCHES.get(key) == this) {
                    // An answer nobody is waiting for is kept for the page that asks next.
                    if (got != null && waiting <= 0 && keepMs > 0) {
                        keptUntilMs = now() + keepMs;
                        makeRoom();
                    } else {
                        SEARCHES.remove(key);
                    }
                }
            }
            over.countDown();
            if (tell == null || !current(call)) return;
            try {
                tell.over(this);
            } catch (Throwable ignored) {
                // Word that cannot be given is not worth more than that.
            }
        }
    }

    /** @return false while the archive is being left alone, after failures or because it asked for it */
    public static boolean available() {
        return pauseLeft() <= 0;
    }

    /** @return for how many more milliseconds the archive is being left alone, 0 if it is not */
    public static long pauseLeft() {
        synchronized (LOCK) {
            long nowMs = now();
            return Math.max(0, Math.max(left(pausedUntil, nowMs), left(restUntil, nowMs)));
        }
    }

    /** Whether a name can be a Reddit user name. Nothing else is ever put into an address. */
    public static boolean isUserName(String name) {
        if (name == null || name.isEmpty() || name.length() > 40) return false;
        for (int i = 0; i < name.length(); i++) {
            char c = name.charAt(i);
            boolean ok = (c >= '0' && c <= '9') || (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || c == '_' || c == '-';
            if (!ok) return false;
        }
        return true;
    }

    /**
     * The search for a person's things, for a page that waits for it from now on. It is
     * a new one, or one that is on its way for another page, or one whose answer came
     * when no page was waiting any more, or one that is over before it began because the
     * archive is not asked now.
     *
     * <p>Whoever gets a search that {@link Search#claim} says is theirs has to run it,
     * and whoever gets a search has to leave it again, once.</p>
     *
     * @param notNewerThan only things made in this second or earlier; {@link Cursor#NEWEST} for no bound
     */
    public static Search search(boolean posts, String author, long notNewerThan) {
        if (!isUserName(author)) return Search.notAsked(Trouble.GIVEN_UP);
        return search(posts, author, false, notNewerThan);
    }

    /**
     * Whether a name can be the name of a community. A person's profile is a community
     * to Reddit as well, by the name u_ and the person's name: that is not one for this.
     */
    public static boolean isCommunityName(String name) {
        if (name == null || name.length() < 2 || name.length() > 30 || !isUserName(name)) return false;
        return name.indexOf('-') < 0 && !name.toLowerCase(Locale.ROOT).startsWith("u_");
    }

    /**
     * The search for the posts of a community, newest first. Everything said of
     * {@link #search(boolean, String, long)} holds for it.
     */
    public static Search community(String name, long notNewerThan) {
        if (!isCommunityName(name)) return Search.notAsked(Trouble.GIVEN_UP);
        return search(true, name, true, notNewerThan);
    }

    private static Search search(boolean posts, String author, boolean community, long notNewerThan) {
        String key = (community ? "s:" : posts ? "p:" : "c:") + author.toLowerCase(Locale.ROOT) + ":" + notNewerThan;
        synchronized (SEARCHES) {
            long nowMs = now();
            for (Iterator<Search> all = SEARCHES.values().iterator(); all.hasNext(); ) {
                Search kept = all.next();
                if (kept.done && kept.keptUntilMs - nowMs <= 0) all.remove();
            }
            Search search = SEARCHES.get(key);
            if (search != null) {
                // A kept answer is taken once.
                if (search.done) SEARCHES.remove(key);
                search.waiting++;
                return search;
            }
            synchronized (LOCK) {
                if (left(pausedUntil, nowMs) > 0) return Search.notAsked(Trouble.PAUSED);
                // A shorter rest than that is waited out by the search itself.
                if (left(restUntil, nowMs) > PATIENCE_MS) return Search.notAsked(Trouble.RESTING);
            }
            search = new Search(key, posts, author, community, notNewerThan);
            search.waiting = 1;
            SEARCHES.put(key, search);
            return search;
        }
    }

    /** With SEARCHES held: of the answers that nobody came back for, the oldest make room for the newest. */
    private static void makeRoom() {
        int kept = 0;
        for (Search search : SEARCHES.values()) {
            if (search.done) kept++;
        }
        for (Iterator<Search> all = SEARCHES.values().iterator(); kept > KEPT && all.hasNext(); ) {
            if (all.next().done) {
                all.remove();
                kept--;
            }
        }
    }

    /** One try of a search. */
    private static Page once(Call call, boolean posts, String author, boolean community, long notNewerThan,
                             int limit) throws IOException {
        StringBuilder url = new StringBuilder(base).append("/api/").append(posts ? "posts" : "comments")
                .append(community ? "/search?subreddit=" : "/search?author=")
                .append(URLEncoder.encode(author, "UTF-8"))
                .append("&sort=desc&limit=").append(limit);
        // The archive's "before" leaves the named second out (tried on 2026-12-09), so the
        // second after is named. Should that ever change, whoever merges drops the surplus.
        if (notNewerThan != Cursor.NEWEST) url.append("&before=").append(notNewerThan + 1);

        JSONArray data = list(call, url.toString());
        List<Thing> things = new ArrayList<>(data.length());
        for (int i = 0; i < data.length(); i++) {
            JSONObject o = data.optJSONObject(i);
            Thing thing = posts ? Thing.post(o) : Thing.comment(o);
            // Asked for one person's things, and nothing else is ever put on that person's profile.
            // The same goes for a community and its list.
            if (thing != null && author.equalsIgnoreCase(community ? thing.subreddit : thing.author)) things.add(thing);
        }
        return new Page(things, data.length() >= limit);
    }

    /**
     * The posts that comments are under, for comments that the archive stored without
     * the title of their post or without its mark. A small question, which the archive
     * answered each time it was tried; should it be too busy for it, it is asked twice
     * more.
     *
     * @return what the archive has, by post id; posts it does not have are left out
     */
    public static Map<String, About> posts(Call call, Set<String> postIds) throws IOException {
        Map<String, About> out = new HashMap<>();
        Set<String> ids = new LinkedHashSet<>();
        synchronized (POSTS) {
            for (String id : postIds) {
                if (!Thing.isId(id)) continue;
                About known = POSTS.get(id);
                if (known == null) {
                    if (ids.size() < MOST_IDS) ids.add(id);
                } else if (known != UNKNOWN) {
                    out.put(id, known);
                }
            }
        }
        if (ids.isEmpty()) return out;
        if (!available()) throw new IOException("paused");

        StringBuilder url = new StringBuilder(base).append("/api/posts/ids?fields=id,title,over_18&ids=");
        boolean first = true;
        for (String id : ids) {
            if (!first) url.append(',');
            url.append(id);
            first = false;
        }
        JSONArray data = lookup(call, url.toString());
        Map<String, About> found = new HashMap<>();
        for (int i = 0; i < data.length(); i++) {
            JSONObject o = data.optJSONObject(i);
            if (o == null) continue;
            Object id = o.opt("id");
            // Only what was asked about. An answer is not taken at its word about anything else.
            if (!(id instanceof String) || !ids.contains(id)) continue;
            Object title = o.opt("title");
            found.put((String) id, new About(title instanceof String ? (String) title : null, Thing.mark(o)));
        }
        out.putAll(found);
        synchronized (POSTS) {
            // What the archive does not have is remembered too.
            for (String id : ids) POSTS.put(id, found.containsKey(id) ? found.get(id) : UNKNOWN);
        }
        return out;
    }

    /**
     * A small question about things by their ids. Should the archive be too busy for it,
     * or break over it, it is asked twice more.
     *
     * @throws IOException of one of the kinds below, or the network's own
     */
    static JSONArray lookup(Call call, String url) throws IOException {
        JSONArray data = null;
        long[] waits = lookupAgainAfterMs;
        for (int asked = 1; data == null; asked++) {
            try {
                data = list(call, url);
            } catch (IOException e) {
                boolean again = (e instanceof Busy || e instanceof Down) && asked <= waits.length && !call.cancelled;
                if (!again) throw e;
                try {
                    sleep(call, waits[asked - 1]);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    throw e;
                }
                if (call.cancelled) throw e;
            }
        }
        // An archive that answers is not one to be left alone.
        succeeded(call);
        return data;
    }

    /** How long what the archive says about its newest comment is taken to hold. */
    private static final long BEHIND_FOR_MS = 10 * 60_000L;
    private static final Object BEHIND = new Object();
    private static boolean behindAsked;
    private static long behindAskedAt;
    private static long behindBy = -1;

    /**
     * How far the archive is behind: how long ago the newest comment it has was written,
     * in seconds. The archive takes in what is written on Reddit as it is written, and
     * now and then it stops for hours or days. What is newer than that is not in it,
     * and whoever finds nothing there is better told why. Asked of the archive at most
     * every ten minutes. Never throws.
     *
     * @return -1 where the archive does not say
     */
    public static long behind() {
        long nowMs = now();
        synchronized (BEHIND) {
            if (behindAsked && nowMs - behindAskedAt < BEHIND_FOR_MS) return behindBy;
        }
        long seconds = -1;
        try {
            if (leftAlone() == null) {
                JSONArray data = list(new Call(), base + "/api/comments/search?limit=1&sort=desc&fields=created_utc");
                JSONObject newest = data.optJSONObject(0);
                long created = newest == null ? 0 : newest.optLong("created_utc", 0);
                if (created > 0) seconds = Math.max(0, Thing.clock() - created);
            }
        } catch (Throwable t) {
            // It does not say.
        }
        synchronized (BEHIND) {
            behindAsked = true;
            behindAskedAt = nowMs;
            behindBy = seconds;
        }
        return seconds;
    }

    /**
     * Why a question ended without an answer, from what it ended with.
     *
     * @param call the call the question was asked with
     */
    static Trouble troubleOf(Call call, IOException e) {
        if (call.cancelled) return Trouble.GIVEN_UP;
        if (e instanceof Busy) return Trouble.BUSY;
        if (e instanceof Down) return Trouble.DOWN;
        if (e instanceof Rest) return Trouble.RESTING;
        if (e instanceof Refused) return Trouble.REFUSED;
        if (e instanceof Unreadable || e instanceof TooLarge) return Trouble.UNREADABLE;
        return Trouble.UNREACHABLE;
    }

    /**
     * A question about things by their ids ended without an answer. It counts against the
     * archive the way a search without an answer does, unless nobody wanted the answer
     * any more or the archive itself said when to come back.
     */
    static void lookupFailed(Call call, Trouble why) {
        if (why != Trouble.GIVEN_UP && why != Trouble.RESTING && why != Trouble.PAUSED) failed(call);
    }

    /** @return why the archive is not asked now. Null: it is. */
    static Trouble leftAlone() {
        synchronized (LOCK) {
            long nowMs = now();
            if (left(pausedUntil, nowMs) > 0) return Trouble.PAUSED;
            if (left(restUntil, nowMs) > 0) return Trouble.RESTING;
            return null;
        }
    }

    /** @throws IOException of one of the kinds below, or the network's own */
    private static JSONArray list(Call call, String url) throws IOException {
        String text = get(call, url);
        JSONObject root;
        try {
            root = new JSONObject(text);
        } catch (Exception e) {
            throw new Unreadable();
        }
        JSONArray data = root.optJSONArray("data");
        if (data != null) return data;
        // A busy archive says so with status 422, which does not get this far. This is for
        // the same words sent as a success.
        Object error = root.opt("error");
        if (error instanceof String && saysBusy((String) error)) throw new Busy();
        throw new Unreadable();
    }

    /**
     * Whether these are the words of an archive that cannot answer right now. On
     * 2026-12-12 they were "Timeout. Maybe slow down a bit", with status 422; a question
     * it does not take, such as a number that is none, got status 400 and other words.
     *
     * @param words what the archive said. Null: that could not be read.
     */
    private static boolean saysBusy(String words) {
        if (words == null) return true;
        String said = words.toLowerCase(Locale.ROOT);
        return said.contains("timeout") || said.contains("timed out") || said.contains("slow down");
    }

    private static String get(Call call, String url) throws IOException {
        if (call.cancelled) throw new IOException("cancelled");
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        call.connection = connection;
        try {
            connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
            connection.setReadTimeout(READ_TIMEOUT_MS);
            connection.setUseCaches(false);
            connection.setInstanceFollowRedirects(false);
            connection.setRequestProperty("Accept", "application/json");
            // Without this the platform sends one of its own, which names the phone's model and system.
            connection.setRequestProperty("User-Agent", "ProfileArchive/1 (patch for the Reddit Android app)");

            int status = connection.getResponseCode();
            if (status == 429) {
                // "Seconds until reset", says the archive's documentation. The archive names
                // that number with every answer; it means "come back then" with this status only.
                long seconds = 60;
                try {
                    seconds = Long.parseLong(connection.getHeaderField("X-RateLimit-Reset").trim());
                } catch (Exception ignored) {
                    // No usable header: a minute.
                }
                seconds = Math.max(1, Math.min(LONGEST_REST_MS / 1_000, seconds));
                if (!call.cancelled) rest(call, seconds * 1_000);
                throw new Rest();
            }
            if (status == 408 || (status == 422 && saysBusy(words(connection)))) throw new Busy();
            if (status >= 500) throw new Down();
            if (status != 200) throw new Refused();

            try (InputStream in = connection.getInputStream()) {
                ByteArrayOutputStream bytes = new ByteArrayOutputStream(64 * 1024);
                byte[] chunk = new byte[16 * 1024];
                int n;
                while ((n = in.read(chunk)) != -1) {
                    if (bytes.size() + n > MAX_BYTES) throw new TooLarge();
                    bytes.write(chunk, 0, n);
                }
                return new String(bytes.toByteArray(), StandardCharsets.UTF_8);
            }
        } finally {
            call.connection = null;
            connection.disconnect();
        }
    }

    /** @return the beginning of what came with an error. Null: that could not be read. */
    private static String words(HttpURLConnection connection) {
        try (InputStream in = connection.getErrorStream()) {
            if (in == null) return null;
            byte[] some = new byte[2_048];
            int have = 0;
            int n;
            while (have < some.length && (n = in.read(some, have, some.length - have)) != -1) have += n;
            return new String(some, 0, have, StandardCharsets.UTF_8);
        } catch (Throwable t) {
            return null;
        }
    }

    /** Waits, and stops waiting when the call is given up. */
    private static void sleep(Call call, long ms) throws InterruptedException {
        long until = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(ms);
        while (!call.cancelled) {
            long left = until - System.nanoTime();
            if (left <= 0) return;
            TimeUnit.NANOSECONDS.sleep(Math.min(left, TimeUnit.MILLISECONDS.toNanos(100)));
        }
    }

    /** @return whether a call was made since tests last started over. In the app: always. */
    private static boolean current(Call call) {
        synchronized (LOCK) {
            return call.generation == generation;
        }
    }

    /** The archive answered. */
    private static void succeeded(Call call) {
        synchronized (LOCK) {
            if (call.generation != generation) return;
            failures = 0;
            pausedUntil = NEVER;
        }
    }

    /** A search ended without an answer, and not because it was given up. */
    private static void failed(Call call) {
        synchronized (LOCK) {
            if (call.generation != generation) return;
            failures++;
            if (failures < FAILURES_BEFORE_PAUSE) return;
            int doublings = Math.min(failures - FAILURES_BEFORE_PAUSE, 10);
            long until = now() + Math.min(LONGEST_PAUSE_MS, PAUSE_MS << doublings);
            if (pausedUntil == NEVER || until - pausedUntil > 0) pausedUntil = until;
        }
    }

    /** The archive said how long to stay away. */
    private static void rest(Call call, long ms) {
        synchronized (LOCK) {
            if (call.generation != generation) return;
            long until = now() + ms;
            if (restUntil == NEVER || until - restUntil > 0) restUntil = until;
        }
    }

    /** @return how many milliseconds are left until a moment, 0 or less if it has passed or there is none */
    private static long left(long until, long nowMs) {
        return until == NEVER ? 0 : until - nowMs;
    }

    /** The archive asked for fewer requests, and said for how long. */
    private static final class Rest extends IOException {
        Rest() {
            super("rest");
        }
    }

    /** The archive said it cannot answer this now. */
    private static final class Busy extends IOException {
        Busy() {
            super("busy");
        }
    }

    /** Something broke on the archive's side. */
    private static final class Down extends IOException {
        Down() {
            super("down");
        }
    }

    /** The archive does not take the question. */
    private static final class Refused extends IOException {
        Refused() {
            super("refused");
        }
    }

    /** Not a list. */
    private static final class Unreadable extends IOException {
        Unreadable() {
            super("unreadable");
        }
    }

    /** More than is taken in at once. */
    private static final class TooLarge extends IOException {
        TooLarge() {
            super("too large");
        }
    }

    /** For tests: forget failures, rests, searches and what was kept, and wait as long as in the app again. */
    static void reset() {
        synchronized (BEHIND) {
            behindAsked = false;
            behindBy = -1;
        }
        synchronized (SEARCHES) {
            for (Search search : SEARCHES.values()) {
                // Whatever is still on its way ends without a word to anybody.
                search.late = null;
                search.call.cancel();
            }
            SEARCHES.clear();
        }
        synchronized (LOCK) {
            generation++;
            failures = 0;
            pausedUntil = NEVER;
            restUntil = NEVER;
        }
        synchronized (POSTS) {
            POSTS.clear();
        }
        Records.reset();
        againAfterMs = AGAIN_AFTER_MS;
        lookupAgainAfterMs = LOOKUP_AGAIN_AFTER_MS;
        longestSearchMs = LONGEST_SEARCH_MS;
        keepMs = KEEP_MS;
    }

    /** For tests: the time for which the archive is left alone is over. How often it failed is not forgotten. */
    static void pauseOver() {
        synchronized (LOCK) {
            pausedUntil = NEVER;
            restUntil = NEVER;
        }
    }

    private static long now() {
        return System.nanoTime() / 1_000_000;
    }
}
