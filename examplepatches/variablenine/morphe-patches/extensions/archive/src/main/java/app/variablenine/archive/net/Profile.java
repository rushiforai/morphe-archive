package app.variablenine.archive.net;

import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import app.variablenine.archive.core.Log;
import app.variablenine.archive.core.Notice;
import app.variablenine.archive.core.Own;
import app.variablenine.archive.core.Switches;
import app.variablenine.archive.core.Switches.Switch;
import app.variablenine.archive.core.Viewer;
import app.variablenine.archive.gql.Comments;
import app.variablenine.archive.gql.Community;
import app.variablenine.archive.gql.Feed;
import app.variablenine.archive.gql.LookupAnswer;
import app.variablenine.archive.gql.Notes;
import app.variablenine.archive.gql.Page;
import app.variablenine.archive.gql.Posts;
import app.variablenine.archive.merge.Cursor;
import app.variablenine.archive.merge.Merger;
import app.variablenine.archive.shift.ArcticShift;
import app.variablenine.archive.shift.Thing;
import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Loads one page of a list on a profile, or of a community's list of posts: Reddit's
 * page and the archive's, asked for at the same time and put together.
 *
 * <p>The rule everything here follows: the app must never be worse off than without
 * the patch. Whatever goes wrong on our side, the app gets Reddit's own answer, exactly
 * as Reddit sent it. The one thing that is passed on as a failure is a failure of
 * Reddit's own request, because that is what the app would have seen anyway.</p>
 */
final class Profile {

    /**
     * How long a page that has rows of Reddit's waits for the archive. The archive often
     * has to be asked more than once: see {@link ArcticShift.Search}. This is time for
     * three tries as a rule. A search that takes longer goes on without the page.
     */
    private static final long ARCHIVE_NS = TimeUnit.MILLISECONDS.toNanos(7_000);
    /**
     * How long a page waits that has nothing of Reddit's to show: the first page of a
     * hidden profile, or a page past the end of Reddit's list. Whoever looks at it is
     * looking at an empty screen either way, and the archive is all there is to wait for.
     */
    private static final long ALONE_NS = TimeUnit.MILLISECONDS.toNanos(15_000);
    /** How long a page then waits for what is asked about the rows that were added. */
    private static final long DETAILS_NS = TimeUnit.MILLISECONDS.toNanos(3_000);
    /**
     * How long a page of a community's list waits for the archive. Such a list is looked
     * at in passing, and most of what is on it is Reddit's own: it does not wait as long
     * as a profile that was opened for what the archive has.
     */
    private static final long COMMUNITY_NS = TimeUnit.MILLISECONDS.toNanos(3_000);
    /** The waits above. Tests make them shorter. */
    static volatile long archiveNs = ARCHIVE_NS;
    static volatile long aloneNs = ALONE_NS;
    static volatile long detailsNs = DETAILS_NS;
    static volatile long communityNs = COMMUNITY_NS;
    /**
     * Things Reddit is asked about in one question. The app itself asks about the posts
     * of a list 35 at a time, so that many are known to be answered.
     */
    private static final int LOOKUP_AT_ONCE = 35;
    static final long SLICE_NS = TimeUnit.MILLISECONDS.toNanos(100);
    /** How often a page that turned out empty is merged once more before it is given up. */
    private static final int EXTRA_ROUNDS = 3;

    private static final Feed COMMENTS = new Comments();
    private static final Feed POSTS = new Posts();
    private static final Feed COMMUNITY = new Community();
    private static final Feed GONE_ONLY = new Community(true);

    /**
     * Stops the questions to Reddit about things by their ids for a while when Reddit
     * keeps turning them down, or keeps not answering them in the time a page can wait.
     * They are built here and not by the app, so Reddit's server may stop taking them
     * one day. Asking on regardless would be of no use.
     */
    private static final class Breaker {
        private static final int TRIES = 3;
        private static final long PAUSE_NS = TimeUnit.MINUTES.toNanos(10);

        private int failures;
        private long pausedUntil;

        synchronized boolean open() {
            if (failures < TRIES) return true;
            long now = System.nanoTime();
            if (now - pausedUntil < 0) return false;
            // One more try after the pause, and one only, though a page asks several
            // questions at once: until it is known how the one went, the pause is on again.
            pausedUntil = now + PAUSE_NS;
            return true;
        }

        synchronized void failed() {
            if (failures < TRIES) failures++;
            if (failures >= TRIES) pausedUntil = System.nanoTime() + PAUSE_NS;
        }

        synchronized void worked() {
            failures = 0;
        }

        /** For tests: the pause is over. */
        synchronized void pauseOver() {
            pausedUntil = System.nanoTime();
        }
    }

    private static final Breaker COMMENT_LOOKUPS = new Breaker();
    private static final Breaker POST_LOOKUPS = new Breaker();

    /** For tests: forgets what was learned about Reddit's answers, and waits as long as in the app again. */
    static void reset() {
        COMMENT_LOOKUPS.worked();
        POST_LOOKUPS.worked();
        archiveNs = ARCHIVE_NS;
        aloneNs = ALONE_NS;
        detailsNs = DETAILS_NS;
        communityNs = COMMUNITY_NS;
    }

    /** For tests: the time for which Reddit is not asked about things by their ids is over. */
    static void pauseOver() {
        COMMENT_LOOKUPS.pauseOver();
        POST_LOOKUPS.pauseOver();
    }

    private Profile() {
    }

    /**
     * Created with the first profile that is opened, not when the app starts. A page of
     * comments needs seven threads at the most: one for the archive, three for the
     * questions to Reddit about the comments, and three for the ones about the posts
     * they are under. A page of posts needs four. The app can load the two lists of a
     * profile at the same time, and a search of the archive that a page stopped waiting
     * for keeps its thread until it is over, which is the better part of a minute at the
     * most. Work for which no thread is free is not done, and the page is put together
     * without it.
     */
    static final class Pool {
        static final ExecutorService THREADS = new ThreadPoolExecutor(0, 16, 30, TimeUnit.SECONDS,
                new SynchronousQueue<Runnable>(), new ThreadFactory() {
            @Override
            public Thread newThread(Runnable work) {
                return new Worker(work);
            }
        });
    }

    /** A thread of ours. */
    private static final class Worker extends Thread {
        /**
         * While the thread runs the call of a {@link Question}: what that call has to
         * send. Read and written by the thread itself and by no other.
         */
        Request sending;

        Worker(Runnable work) {
            super(work, "ProfileArchive");
            setDaemon(true);
        }
    }

    /** The call was given up by the app: the person left the screen. */
    static final class Canceled extends Exception {
        Canceled() {
            super(null, null, false, false);
        }
    }

    private interface Work<T> {
        T run(ArcticShift.Call call) throws Exception;
    }

    /** Something that is being asked while a page waits for the answer. */
    private abstract static class Asking<T> {
        Future<T> future;

        /** Gives the request up, wherever it has got to. */
        abstract void stop();

        /** Gives up what is not answered yet. */
        final void cancel() {
            Future<T> f = future;
            if (f == null || !f.isDone()) stop();
        }
    }

    /** The archive is being asked about the posts that comments are under. */
    private static final class OfArchive<T> extends Asking<T> {
        final ArcticShift.Call call = new ArcticShift.Call();

        @Override
        void stop() {
            call.cancel();
            Future<T> f = future;
            if (f != null) f.cancel(true);
        }
    }

    /** A search of the archive, and a page that waits for its answer. */
    private static final class Waiting {
        final ArcticShift.Search search;
        /** The page does not wait any more. */
        private boolean left;
        /** The page gave up waiting while the search went on, and said that word will follow. */
        boolean promised;

        Waiting(ArcticShift.Search search) {
            this.search = search;
        }

        /** The page has what it waited for, or does not want it any more. */
        void leave() {
            if (left) return;
            left = true;
            search.leave();
        }

        /** The page cannot wait any longer. If the search is still on its way, word follows when it is over. */
        void leaveLate(ArcticShift.Late then) {
            if (left) return;
            left = true;
            promised = search.leaveLate(then);
        }
    }

    /**
     * Says how a search ended that a page could not wait for. The page said that word
     * would follow, and this is the word.
     */
    private static final class Word implements ArcticShift.Late {
        private final String user;
        private final boolean community;

        Word(String user, boolean community) {
            this.user = user;
            this.community = community;
        }

        @Override
        public void over(ArcticShift.Search search) {
            ArcticShift.Page page = search.page();
            if (page != null) {
                // The answer is kept for a while: the page takes it when it is loaded again.
                Notice.show(page.things.isEmpty() ? Messages.nothingMore(user, community)
                        : Messages.answered(user, community));
                return;
            }
            ArcticShift.Trouble trouble = search.trouble();
            if (trouble != ArcticShift.Trouble.GIVEN_UP) Notice.show(Messages.later(trouble));
        }
    }

    /**
     * Reddit is being asked about some things by their ids.
     *
     * <p>The question is a call of its own, made from the app's call for the list, so
     * that it goes through the app's network code like any request of the app. It is not
     * sent down the chain of the call that waits for the list: the app's network code
     * waits for an answer for as long as it takes, and the one way to end that wait is
     * to give up the call that waits. Giving up the app's own call would lose the list.
     * A call of our own can be given up, and is, when the page can wait no longer.</p>
     */
    private static final class Question extends Asking<LookupAnswer> {
        /** What is asked about, without t1_ or t3_. */
        final List<String> ids;
        final okhttp3.Call call;

        Question(List<String> ids, okhttp3.Call call) {
            this.ids = ids;
            this.call = call;
        }

        /**
         * Runs the call, on a thread of ours. The call is a copy of the app's call, so
         * it arrives at {@link #load} with the app's request for the list. The thread
         * carries what is to be sent in its place, and that is how the two are told apart.
         *
         * @return what Reddit says. Null: Reddit did not answer the question.
         */
        LookupAnswer ask(Request request, Feed feed) throws Exception {
            Worker worker = (Worker) Thread.currentThread();
            Response response = null;
            worker.sending = request;
            try {
                response = call.execute();
                if (!response.isSuccessful() || isMultipart(response)) return null;
                return feed.readLookup(response.body().string());
            } catch (Exception e) {
                if (!call.isCanceled()) Log.w("lookup", e);
                throw e;
            } finally {
                worker.sending = null;
                if (response != null) {
                    try {
                        response.close();
                    } catch (Throwable ignored) {
                        // Nothing depends on it.
                    }
                }
            }
        }

        @Override
        void stop() {
            // Given up the way the app gives up a request. The thread is not interrupted:
            // it is inside the app's network code, which ends the call by itself.
            call.cancel();
        }
    }

    /** What a request of the app asks for, as far as it concerns us. */
    private static final class Plan {
        final Feed feed;
        final GqlRequest gql;
        /** Whose list it is: a person's name, or for a community's list the name of the community. */
        final String user;
        /** Where the list stands. Null: the app sent a cursor of ours that cannot be read. */
        final Cursor state;
        final boolean first;
        /** What Reddit is asked. Null: nothing, Reddit's own list has ended. */
        final Request live;

        Plan(Feed feed, GqlRequest gql, String user, Cursor state, boolean first, Request live) {
            this.feed = feed;
            this.gql = gql;
            this.user = user;
            this.state = state;
            this.first = first;
            this.live = live;
        }

        /** @return null for a request that is passed on untouched */
        static Plan of(Request request, String operation) {
            try {
                Feed feed = Comments.OPERATION.equals(operation) ? COMMENTS
                        : Posts.OPERATION.equals(operation) ? POSTS
                        : Community.OPERATION.equals(operation) ? COMMUNITY : null;
                if (feed == null) return null;
                GqlRequest gql = GqlRequest.parse(request, operation);
                if (gql == null) return null;
                // Asked of every first page of a community's list, whatever its order.
                if (feed == COMMUNITY && Community.goneOnly(gql.variables)) feed = GONE_ONLY;
                // With its entry switched off, a list that was read that way is one by New again.
                if (feed == GONE_ONLY && !Switches.on(Switch.COMMUNITY_REMOVED)) feed = COMMUNITY;
                String user = feed.user(gql.variables);
                if (feed.community() ? !ArcticShift.isCommunityName(user) : !ArcticShift.isUserName(user)) return null;

                Object after = gql.variables.opt("after");
                if (after == null || after == JSONObject.NULL) {
                    // Switched off: the list starts as Reddit's own and stays that way. A list
                    // that was started before goes on as it is, to its end.
                    if (!Switches.on(feed.community() ? Switch.COMMUNITY_NEW : Switch.PROFILE) && feed != GONE_ONLY) {
                        return null;
                    }
                    if (!feed.community()) {
                        // The person's own profile is nobody else's business: see Own. Decided
                        // here, where a list starts, and not again for its later pages.
                        Boolean own = feed.own(gql.variables);
                        if (own != null) Own.said(user, own);
                        if (Own.is(user)) return null;
                    }
                    return new Plan(feed, gql, user, Cursor.start(), true, request);
                }
                // A cursor of Reddit's: a list whose first page was handed on untouched. It stays that way.
                if (!(after instanceof String) || !Cursor.isOurs((String) after)) return null;
                Cursor state = Cursor.decode((String) after);
                if (state == null) return new Plan(feed, gql, user, null, false, null);
                Request live = state.liveDone ? null : gql.with("after", state.live);
                return new Plan(feed, gql, user, state, false, live);
            } catch (Throwable t) {
                Log.w("request not understood", t);
                return null;
            }
        }
    }

    /**
     * A question of our own on its way out: see {@link Question}.
     *
     * @return what to send in the place of the app's request. Null: this is not such a call.
     */
    static Request ours() {
        Thread thread = Thread.currentThread();
        if (!(thread instanceof Worker)) return null;
        Worker worker = (Worker) thread;
        Request ours = worker.sending;
        worker.sending = null;
        return ours;
    }

    /**
     * Asks Reddit about some things by their ids and waits for the answer, on this
     * thread, which must be one of {@link Pool}'s.
     *
     * @param call a copy of the app's call, which nothing else runs
     * @return what Reddit says. Null: Reddit did not answer the question.
     */
    static LookupAnswer askReddit(okhttp3.Call call, Request request, Feed feed, List<String> ids)
            throws Exception {
        return new Question(ids, call).ask(request, feed);
    }

    static Response load(Interceptor.Chain chain, Request request, String operation) throws IOException {
        Request ours = ours();
        if (ours != null) return chain.proceed(ours);

        final Plan plan = Plan.of(request, operation);
        if (plan == null) return chain.proceed(request);
        if (plan.state == null) return fresh(request, plan, null);

        // The archive and Reddit are asked at the same time.
        long started = System.nanoTime();
        Waiting archive = search(plan, plan.state.before);

        Response live = null;
        String text = null;
        MediaType type = null;
        if (plan.live != null) {
            try {
                live = chain.proceed(plan.live);
            } catch (Throwable t) {
                archive.leave();
                throw t;
            }
            if (!live.isSuccessful() || isMultipart(live)) {
                archive.leave();
                return live;
            }
            try {
                ResponseBody body = live.body();
                type = body.contentType();
                text = body.string();
            } catch (IOException e) {
                archive.leave();
                throw e;
            } catch (RuntimeException e) {
                archive.leave();
                throw new IOException("unreadable response");
            } finally {
                // Reading closes what is read from, not the response. Left open, it would
                // block every further request of this call.
                try {
                    live.close();
                } catch (Throwable ignored) {
                    // Nothing depends on it.
                }
            }
        }

        // From here on Reddit's answer is in our hands. It is handed on, changed or not.
        String out = null;
        boolean canceled = false;
        try {
            out = merge(plan, chain, text, archive, started);
        } catch (Canceled e) {
            canceled = true;
        } catch (Throwable t) {
            Log.w("page not merged", t);
        } finally {
            archive.leave();
        }
        if (canceled) throw new IOException("Canceled");

        if (live == null) return fresh(request, plan, out);
        try {
            return Responses.replace(live, out != null ? out : text, type);
        } catch (Throwable t) {
            Log.w("answer not built", t);
            throw new IOException("Profile archive: answer not built");
        }
    }

    /** The answer to a request that Reddit was not asked. Without a text, the end of the list. */
    private static Response fresh(Request request, Plan plan, String out) throws IOException {
        try {
            if (out == null) {
                out = plan.feed.write(plan.feed.none(), new Merger.Result<String, Thing>(), new Notes());
            }
            return Responses.fresh(request, out);
        } catch (Throwable t) {
            Log.w("answer not built", t);
            throw new IOException("Profile archive: answer not built");
        }
    }

    /**
     * @param text    Reddit's answer. Null: Reddit was not asked.
     * @param archive the search of the archive that was begun together with the request to Reddit
     * @param started when that was
     * @return the answer for the app. Null: Reddit's answer as it is, or without one, the end of the list.
     */
    private static String merge(Plan plan, Interceptor.Chain chain, String text,
                                Waiting archive, long started) throws Exception {
        Feed feed = plan.feed;
        Page page = text == null ? feed.none() : feed.read(text);
        if (page == null) return null;

        Cursor state = plan.state;
        List<Merger.Live<String>> entries = page.entries;
        boolean hasNext = page.hasNext;

        // The search that was asked last, which is the one that says why there is no answer.
        Waiting asked = archive;
        // How long this list waits for the archive, each time it is asked.
        // A community's list is somebody's reading, which is not held up for long. Where
        // the archive is all there is to show, there is nothing to hold up.
        boolean quick = feed.community() && plan.live != null && !feed.archiveOnly();
        long patience = quick ? communityNs : archiveNs;
        ArcticShift.Page answer = await(archive,
                started + (quick ? communityNs : bare(entries) ? aloneNs : archiveNs), chain, plan);

        Merger.Result<String, Thing> result = null;
        Notes notes = new Notes();
        boolean sorted = true;
        // The archive answered every time it was asked, and there is still nothing to show.
        boolean nothing = false;
        int keptBack = 0;
        // There is no answer from Reddit of the kind it takes before the archive's rows can
        // be shown: about all of them, about some. Reddit did not answer, or answered in a
        // way that is not understood, or could not be asked.
        boolean unanswered = false;
        boolean someUnanswered = false;
        for (int round = 0; answer != null; round++) {
            result = Merger.merge(state, entries, hasNext, page.next, answer.things, answer.more);
            if (result == null) {
                sorted = false;
                break;
            }
            Taken taken = describe(plan, chain, result, notes);
            keptBack += taken.keptBack;
            if (taken.unanswered > 0 && result.added == 0) {
                // Nothing of the archive's is left for this page, and for want of an answer,
                // not because of what it is. The page is put together as if the archive
                // had not answered, and the person is told: on a first page the list stays
                // Reddit's own, after the end of Reddit's list it ends here, and in between
                // Reddit's rows go on without the archive's for this stretch. Looking
                // further down the archive now would only ask more of an archive whose
                // rows cannot be shown.
                unanswered = true;
                result = null;
                break;
            }
            if (taken.unanswered > 0) someUnanswered = true;
            // A page without rows that is not the last would have the app ask for the next
            // at once. What it would get is put together here and now instead.
            Cursor next = result.next;
            if (!result.rows.isEmpty() || next == null || !(next.again || next.liveDone)) break;
            state = next;
            result = null;
            if (round >= EXTRA_ROUNDS) {
                nothing = true;
                break;
            }
            if (state.liveDone) {
                entries = Collections.emptyList();
                hasNext = false;
            }
            asked = search(plan, state.before);
            try {
                answer = await(asked, System.nanoTime() + patience, chain, plan);
            } finally {
                asked.leave();
            }
        }

        String what = feed.posts() ? "posts" : "comments";
        // The archive had rows for this page, and every one of them is kept from this person.
        boolean allKeptBack = !unanswered && keptBack > 0 && (result == null || result.added == 0);
        if (allKeptBack) {
            Notice.show(Messages.keptBack(what));
        } else if (someUnanswered && result != null) {
            Notice.show(Messages.someLeftOut(what));
        }

        if (result == null) {
            // An empty page that claims to have a next one is never made here: at the top
            // of a list the app would wait on it for good, further down it would ask on and on.
            // So where nothing was promised yet, the list stays Reddit's own, from this page
            // to its end. After the end of Reddit's list it ends here. In between, Reddit's
            // rows go on.
            Messages.Place place = plan.first && (nothing || state == plan.state) ? Messages.Place.TOP
                    : state.liveDone ? Messages.Place.END : Messages.Place.BETWEEN;
            if (unanswered) {
                Notice.show(Messages.allLeftOut(what));
            } else if (!nothing && sorted && !allKeptBack) {
                // The archive gave no answer, or none yet.
                Notice.show(said(asked, place));
            }
            if (place == Messages.Place.TOP) {
                if (feed.archiveOnly() && nothing) {
                    // Nothing failed: what was asked for is not there. The list says so by being empty.
                    Notice.show(Messages.noneGone(plan.user));
                    return feed.write(page, ended(), new Notes());
                }
                return null;
            }
            if (place == Messages.Place.END) {
                return state == plan.state ? null : feed.write(page, ended(), new Notes());
            }
            result = Merger.withoutArchive(state, entries, hasNext, page.next);
        }
        if (feed.posts()) {
            List<String> ids = new ArrayList<>();
            for (Merger.Row<String, Thing> row : result.rows) {
                if (row.archived != null) ids.add(row.archived.id);
            }
            Hydration.remember(ids);
        }
        if (feed.archiveOnly() && plan.first) {
            if (result.added > 0) {
                // The app's own sort bar goes on saying "New".
                Notice.show(Messages.goneOnly(plan.user));
            } else if (!allKeptBack && !someUnanswered) {
                Notice.show(Messages.noneGone(plan.user));
            }
        }
        return feed.write(page, result, notes);
    }

    /**
     * Whether Reddit's page has nothing of the person's on it: no post and no comment. The
     * line that says a person keeps their posts hidden is an entry of the page, and so is
     * an advertisement. Neither is anything to look at while the archive is waited for.
     */
    private static boolean bare(List<Merger.Live<String>> entries) {
        for (Merger.Live<String> entry : entries) {
            if (entry.id != null) return false;
        }
        return true;
    }

    /** What {@link #describe} took out of a page. */
    private static final class Taken {
        /** Rows that Reddit keeps from this person. */
        int keptBack;
        /**
         * Rows that were left out for one reason only: there is no answer from Reddit
         * about their posts that is understood. With one they might have been shown.
         */
        int unanswered;
    }

    /**
     * Finds out what is to be known about the rows that come from the archive, and takes
     * out the ones this person is not to be shown.
     *
     * <p>Reddit keeps some things from some people: by law, because of their age, or
     * because they have not shown their age. It says so when it is asked about a post,
     * and about nothing else. And a person who has mature content switched off in the
     * app is not shown any. So:</p>
     * <ul>
     * <li>what Reddit keeps from this person is never shown;</li>
     * <li>what is mature, or may be for all anybody said, is shown only where the app
     * shows mature content, and only if Reddit was asked about the post and answered:
     * without that answer nobody knows whether this person may see it;</li>
     * <li>where the app shows no mature content, nothing is shown without that answer.
     * Only Reddit knows how a post is marked today, and marks are often set later than
     * the archive looked.</li>
     * </ul>
     * <p>What is left out is left out without a word in its place: a line saying that
     * something is missing would say that there is something to look for.</p>
     */
    private static Taken describe(Plan plan, Interceptor.Chain chain, Merger.Result<String, Thing> result,
                                  Notes notes) throws Canceled {
        Taken taken = new Taken();
        List<Thing> added = new ArrayList<>();
        for (Merger.Row<String, Thing> row : result.rows) {
            if (row.archived != null) added.add(row.archived);
        }
        if (added.isEmpty()) return taken;
        // Asked once for the page: the answer must not change between two of its rows.
        boolean shown = Viewer.mature();
        try {
            details(plan, chain, added, notes);
        } catch (Canceled e) {
            throw e;
        } catch (Throwable t) {
            Log.w("details", t);
        }
        Feed feed = plan.feed;
        for (java.util.Iterator<Merger.Row<String, Thing>> rows = result.rows.iterator(); rows.hasNext(); ) {
            Thing thing = rows.next().archived;
            if (thing == null) continue;
            if (feed.withheld(thing, notes)) {
                rows.remove();
                result.added--;
                taken.keptBack++;
                continue;
            }
            Boolean marked = feed.mature(thing, notes);
            boolean mature = marked == null || marked;
            boolean answered = feed.answered(thing, notes);
            if (feed.unwanted(thing, notes)) {
                rows.remove();
                result.added--;
                // Without Reddit's word about it, it might have been one for this list.
                if (!answered) taken.unanswered++;
                continue;
            }
            if (shown ? mature && !answered : mature || !answered) {
                rows.remove();
                result.added--;
                // Whether an answer would have made a difference. It would not for somebody
                // who is shown no mature content, about a thing that is known to be mature.
                if (!answered && (shown || !Boolean.TRUE.equals(marked))) taken.unanswered++;
            }
        }
        return taken;
    }

    private static Merger.Result<String, Thing> ended() {
        return new Merger.Result<>();
    }

    /** Reddit is asked about some things by their ids, with one of the app's own questions. */
    private static final class Lookup {
        /** Whose question it is. */
        final Feed feed;
        final Breaker breaker;
        /** The things, without t1_ or t3_. */
        final List<String> ids;
        /** Where the answers go: what Reddit answered about, and what it returned. */
        final Set<String> asked;
        final Map<String, JSONObject> now;
        final List<Question> questions = new ArrayList<>();

        Lookup(Feed feed, List<String> ids, Set<String> asked, Map<String, JSONObject> now) {
            this.feed = feed;
            this.breaker = feed.posts() ? POST_LOOKUPS : COMMENT_LOOKUPS;
            this.ids = ids;
            this.asked = asked;
            this.now = now;
        }

        void cancel() {
            for (Question question : questions) question.cancel();
        }
    }

    /**
     * What is known only by asking again: what Reddit says today about the added things
     * and, for comments, about the posts they are under; and what the archive has about
     * those posts where it stored a comment without it.
     */
    private static void details(Plan plan, Interceptor.Chain chain, List<Thing> added, Notes notes)
            throws Canceled {
        long deadline = System.nanoTime() + detailsNs;
        Feed feed = plan.feed;

        List<String> ids = new ArrayList<>();
        for (Thing thing : added) ids.add(thing.id);
        Lookup things = new Lookup(feed, ids, notes.asked, notes.now);

        Lookup under = null;
        Asking<Map<String, ArcticShift.About>> records = null;
        if (!feed.posts()) {
            // Reddit says of a post, and of nothing else, whether it keeps it from this
            // person and how it is marked today. So it is asked about the posts as well.
            Set<String> posts = new LinkedHashSet<>();
            // Which posts the archive is asked about depends on its own records alone, and
            // not on anything about the person who is looking: this question is not to
            // tell it what somebody has switched on.
            final Set<String> wanted = new LinkedHashSet<>();
            for (Thing comment : added) {
                if (!Thing.isId(comment.linkId)) continue;
                posts.add(comment.linkId);
                if (comment.linkTitle == null || !comment.over18Known) wanted.add(comment.linkId);
            }
            if (!posts.isEmpty()) under = new Lookup(POSTS, new ArrayList<>(posts), notes.postsAsked, notes.posts);
            if (!wanted.isEmpty()) {
                records = ask(new Work<Map<String, ArcticShift.About>>() {
                    @Override
                    public Map<String, ArcticShift.About> run(ArcticShift.Call call) throws Exception {
                        return ArcticShift.posts(call, wanted);
                    }
                });
            }
        }

        try {
            // All the questions of a page go out together: a page of a hundred things is
            // three of them, and one after the other they would take three times as long.
            send(plan, chain, things);
            if (under != null) send(plan, chain, under);
            take(things, deadline, chain);
            if (under != null) take(under, deadline, chain);
            Map<String, ArcticShift.About> found = await(records, deadline, chain);
            if (found != null) {
                for (Map.Entry<String, ArcticShift.About> post : found.entrySet()) {
                    ArcticShift.About about = post.getValue();
                    if (about.title != null) notes.titles.put(post.getKey(), about.title);
                    if (about.mature != null) notes.mature.put(post.getKey(), about.mature);
                }
            }
        } finally {
            cancel(records);
            things.cancel();
            if (under != null) under.cancel();
        }
    }

    /**
     * Sends the questions of a lookup, as many as it takes: each asks Reddit about some
     * things by their ids, with one of the app's own operations, sent the way the app
     * sends it.
     */
    private static void send(Plan plan, Interceptor.Chain chain, Lookup lookup) throws Canceled {
        List<String> ids = lookup.ids;
        for (int from = 0; from < ids.size(); from += LOOKUP_AT_ONCE) {
            if (chain.call().isCanceled()) throw new Canceled();
            if (!lookup.breaker.open()) break;
            Question question = question(plan, chain, lookup.feed,
                    ids.subList(from, Math.min(ids.size(), from + LOOKUP_AT_ONCE)));
            // Not asked, which is not Reddit's doing and is not counted against it.
            if (question == null) break;
            lookup.questions.add(question);
        }
    }

    /** Waits for the answers to the questions of a lookup, and takes in the ones that come in time. */
    private static void take(Lookup lookup, long deadline, Interceptor.Chain chain) throws Canceled {
        for (Question question : lookup.questions) {
            LookupAnswer now = await(question, deadline, chain);
            if (now == null) {
                // Turned down, failed, or not answered in time.
                if (!Thread.currentThread().isInterrupted()) lookup.breaker.failed();
                continue;
            }
            lookup.breaker.worked();
            note(question.ids, now, lookup);
        }
    }

    /** Sends one question to Reddit. @return null if it cannot be sent now */
    private static Question question(Plan plan, Interceptor.Chain chain, final Feed feed, List<String> some) {
        try {
            final Request request = plan.gql.other(feed.lookupOperation(), feed.lookupId(),
                    feed.lookupVariables(some));
            final Question question = new Question(some, chain.call().clone());
            question.future = Pool.THREADS.submit(new Callable<LookupAnswer>() {
                @Override
                public LookupAnswer call() throws Exception {
                    return question.ask(request, feed);
                }
            });
            return question;
        } catch (Throwable t) {
            // No thread is free, or the question cannot be put into words.
            return null;
        }
    }

    /**
     * Takes in Reddit's answer about some things. A thing that is missing from the answer
     * counts as gone from Reddit, with two exceptions. If the answer holds the first ten
     * or more of the things asked about and none of the later ones, and has fewer places
     * than things were asked about, it may have been cut short. And if it holds
     * something that cannot be put next to one of the things asked about, that may stand
     * for any of the missing ones: something of a kind that is not known and that does
     * not say which thing it is about, a second word about the same thing, or a word
     * about a thing that was not asked about. Either way nothing is concluded about the
     * ones that are missing.
     */
    private static void note(List<String> asked, LookupAnswer answer, Lookup lookup) {
        Map<String, JSONObject> now = answer.byId;
        boolean open = answer.open(asked);
        for (String id : asked) {
            JSONObject said = now.get(id);
            if (said != null) lookup.now.put(id, said);
            if (said != null || !open) lookup.asked.add(id);
        }
    }

    /**
     * Begins a search of the archive for a page that waits for it from now on. It may be
     * one that is on its way for another page already, or one whose answer came too late
     * for the page that asked first, or one that is over before it began because the
     * archive is not asked now.
     */
    private static Waiting search(Plan plan, long notNewerThan) {
        final ArcticShift.Search search = plan.feed.community() ? ArcticShift.community(plan.user, notNewerThan)
                : ArcticShift.search(plan.feed.posts(), plan.user, notNewerThan);
        if (search.claim()) {
            try {
                Pool.THREADS.execute(new Runnable() {
                    @Override
                    public void run() {
                        search.run();
                    }
                });
            } catch (Throwable t) {
                // No thread is free.
                search.abandon();
            }
        }
        return new Waiting(search);
    }

    /**
     * Waits for the answer of a search. If none comes in time and the search is still on
     * its way, it goes on without the page, and whoever is looking is told how it ended.
     *
     * @return the answer, or null if there is none in time
     */
    private static ArcticShift.Page await(Waiting waiting, long deadline, Interceptor.Chain chain, Plan plan)
            throws Canceled {
        ArcticShift.Search search = waiting.search;
        try {
            while (!search.isDone()) {
                if (chain.call().isCanceled()) throw new Canceled();
                long left = deadline - System.nanoTime();
                if (left <= 0) break;
                search.await(Math.min(left, SLICE_NS));
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            waiting.leave();
            return null;
        }
        // An answer that is there is taken, however late it is looked at: the time may
        // have been used up by something else the page waited for.
        if (!search.isDone()) waiting.leaveLate(new Word(plan.user, plan.feed.community()));
        if (waiting.promised) return null;
        waiting.leave();
        return search.page();
    }

    /** What to say about a search that left a page without the archive's answer. */
    private static String said(Waiting waiting, Messages.Place place) {
        // The search is still asking, and word of how it ends will follow.
        if (waiting.promised) return Messages.FOLLOWS;
        ArcticShift.Trouble trouble = waiting.search.trouble();
        // The archive is not asked now. When it will be again says more than where the page is.
        if (trouble == ArcticShift.Trouble.PAUSED || trouble == ArcticShift.Trouble.RESTING) {
            return Messages.notNow(trouble, ArcticShift.pauseLeft());
        }
        return Messages.noAnswer(trouble, place);
    }

    /**
     * Asks the archive about the posts that comments are under.
     *
     * @return null if the archive is being left alone, or too much is being asked of it already
     */
    private static <T> Asking<T> ask(final Work<T> work) {
        try {
            if (!ArcticShift.available()) return null;
            final OfArchive<T> asking = new OfArchive<>();
            asking.future = Pool.THREADS.submit(new Callable<T>() {
                @Override
                public T call() throws Exception {
                    return work.run(asking.call);
                }
            });
            return asking;
        } catch (Throwable t) {
            return null;
        }
    }

    /**
     * Waits for an answer, and gives up the request if none comes.
     *
     * @return the answer, or null if there is none in time
     */
    private static <T> T await(Asking<T> asking, long deadline, Interceptor.Chain chain) throws Canceled {
        if (asking == null) return null;
        try {
            while (true) {
                if (chain.call().isCanceled()) throw new Canceled();
                long left = deadline - System.nanoTime();
                if (left <= 0) {
                    // An answer that is there is taken, however late it is looked at: the
                    // time may have been used up by something else the page waited for.
                    if (asking.future.isDone()) return asking.future.get();
                    return null;
                }
                try {
                    return asking.future.get(Math.min(left, SLICE_NS), TimeUnit.NANOSECONDS);
                } catch (TimeoutException notYet) {
                    // Look whether the app still wants the page, then wait on.
                }
            }
        } catch (Canceled e) {
            throw e;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        } catch (Throwable t) {
            // The request failed. Where failures are counted, the one who made it has counted it.
            return null;
        } finally {
            asking.cancel();
        }
    }

    private static void cancel(Asking<?> asking) {
        if (asking != null) asking.cancel();
    }

    /** An answer that arrives in parts. The app asks for those in one place only, and not on a profile. */
    static boolean isMultipart(Response response) {
        String type = response.header("Content-Type");
        return type != null && type.trim().toLowerCase(java.util.Locale.ROOT).startsWith("multipart/");
    }
}
