package app.variablenine.archive.net;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import app.variablenine.archive.core.Log;
import app.variablenine.archive.core.Notice;
import app.variablenine.archive.gql.Comments;
import app.variablenine.archive.gql.Feed;
import app.variablenine.archive.gql.Forest;
import app.variablenine.archive.gql.LookupAnswer;
import app.variablenine.archive.shift.ArcticShift;
import app.variablenine.archive.shift.Records;
import app.variablenine.archive.shift.Thing;
import okhttp3.Request;

/**
 * Comments that Reddit no longer lists under a post at all. A removed or deleted comment
 * keeps its place only while something that is still shown answers it; one that nobody
 * answered is left out of the list, and nothing in Reddit's answer says that it was there.
 *
 * <p>So there is nothing to ask the archive about by id. It is asked for the comments it
 * has of the post, and Reddit is then asked, by id, about the ones that are not in its
 * list: a comment may be missing only because the app has not loaded it yet. A comment
 * is put back only if Reddit itself says that it is gone, or does not return it.</p>
 *
 * <p>None of this is waited for. It begins when comments of a post are handed to the
 * app, runs behind the app's back, and what it finds is put in the next time comments of
 * that post are loaded, which a message says. The price is paid elsewhere: the archive
 * is asked about every post whose comments are opened, whether or not anything is gone
 * under it, and Reddit is asked a question or two more.</p>
 */
final class Unlisted {

    /** How long what is known about a post is kept. After that it is looked at afresh. */
    private static final long KEPT_MS = TimeUnit.MINUTES.toMillis(10);
    /** How many comments Reddit is asked about in one question: as for a profile. */
    private static final int AT_ONCE = 35;
    /** How many questions Reddit is asked each time comments of a post are loaded. */
    private static final int QUESTIONS = 2;
    /** How many comments of one post Reddit is asked about while the post is kept. */
    private static final int MOST = 210;

    private static final Feed FEED = new Comments();

    /** What is known about one post. Read and written under the lock of {@link #POSTS}. */
    private static final class Post {
        final long sinceMs = now();
        /** What Reddit lists, in all that was loaded. The empty text: the start was among it. */
        final Set<String> listed = new HashSet<>();
        /** Under what Reddit listed everything it shows. */
        final Set<String> complete = new HashSet<>();
        /** What Reddit was asked about. */
        final Set<String> asked = new HashSet<>();
        final Map<String, Forest.Leaf> leaves = new LinkedHashMap<>();
        /** What the archive has of the post. Null: it has not said yet. */
        List<Thing> archive;
        boolean looking;
    }

    private static final Map<String, Post> POSTS = new LinkedHashMap<String, Post>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Post> eldest) {
            return size() > 30;
        }
    };

    private Unlisted() {
    }

    /** For tests: nothing is known. */
    static void reset() {
        synchronized (POSTS) {
            POSTS.clear();
        }
    }

    /** For tests: whether something is still being looked for. */
    static boolean busy() {
        synchronized (POSTS) {
            for (Post post : POSTS.values()) {
                if (post.looking) return true;
            }
        }
        return false;
    }

    /** What was found under a post so far. Never throws. */
    static List<Forest.Leaf> known(String id) {
        try {
            synchronized (POSTS) {
                Post post = POSTS.get(id);
                if (post == null || post.leaves.isEmpty() || now() - post.sinceMs > KEPT_MS) {
                    return Collections.emptyList();
                }
                return new ArrayList<>(post.leaves.values());
            }
        } catch (Throwable t) {
            return Collections.emptyList();
        }
    }

    /**
     * Takes note of what Reddit lists under a post, and begins to look for what it does
     * not, unless that is under way or enough was asked. Never throws and never waits.
     *
     * @param first whether these are the comments a post begins with
     * @param gql   the app's request for the comments, after which the questions are made
     * @param call  the app's call. Each question is sent by a copy of it.
     */
    static void look(final String id, Forest forest, boolean first, final GqlRequest gql,
                     final okhttp3.Call call) {
        try {
            final Post post;
            synchronized (POSTS) {
                Post kept = POSTS.get(id);
                if (kept == null || now() - kept.sinceMs > KEPT_MS) POSTS.put(id, kept = new Post());
                post = kept;
                post.listed.addAll(forest.listed());
                post.complete.addAll(forest.complete(first));
                if (first) post.listed.add("");
                if (post.looking || post.asked.size() >= MOST) return;
                post.looking = true;
            }
            try {
                Profile.Pool.THREADS.execute(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            search(id, post, gql, call);
                        } catch (Throwable t) {
                            if (!call.isCanceled()) Log.w("unlisted comments", t);
                        } finally {
                            synchronized (POSTS) {
                                post.looking = false;
                            }
                        }
                    }
                });
            } catch (Throwable t) {
                // No thread is free.
                synchronized (POSTS) {
                    post.looking = false;
                }
            }
        } catch (Throwable t) {
            Log.w("unlisted comments", t);
        }
    }

    private static void search(String id, Post post, GqlRequest gql, okhttp3.Call call) throws Exception {
        List<Thing> archive;
        synchronized (POSTS) {
            archive = post.archive;
        }
        if (archive == null) {
            Records.Under under = Records.under(new ArcticShift.Call(), id);
            // Nothing is said about it: nothing that can be seen is missing for it, and
            // the next comments that are loaded ask again.
            if (under.trouble != null) return;
            archive = under.things;
            synchronized (POSTS) {
                post.archive = archive;
            }
        }

        int found = 0;
        for (int round = 0; round < QUESTIONS; round++) {
            List<Thing> some;
            synchronized (POSTS) {
                int most = Math.min(AT_ONCE, MOST - post.asked.size());
                if (most <= 0) break;
                // What answers a comment that was found is not listed either.
                Set<String> complete = new HashSet<>(post.complete);
                complete.addAll(post.leaves.keySet());
                some = Forest.missing(archive, post.listed, complete, post.asked, most);
            }
            if (some.isEmpty()) break;
            List<String> ids = new ArrayList<>(some.size());
            for (Thing thing : some) ids.add(thing.id);

            Request request = gql.other(FEED.lookupOperation(), FEED.lookupId(), FEED.lookupVariables(ids));
            LookupAnswer answer = Profile.askReddit(call.clone(), request, FEED, ids);
            if (answer == null) break;
            boolean open = answer.open(ids);
            synchronized (POSTS) {
                for (Thing thing : some) {
                    post.asked.add(thing.id);
                    JSONObject said = answer.byId.get(thing.id);
                    // Not in an answer that may be short of something: nothing is known.
                    if (said == null && open) continue;
                    Forest.Leaf leaf = Forest.Leaf.of(thing, said);
                    if (leaf != null && post.leaves.put(thing.id, leaf) == null) found++;
                }
            }
        }
        if (found > 0) Notice.show(Messages.unlisted(found));
    }

    private static long now() {
        return System.nanoTime() / 1_000_000;
    }
}
