package app.variablenine.archive.net;

import org.json.JSONArray;

import java.io.IOException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import app.variablenine.archive.core.Log;
import app.variablenine.archive.core.Notice;
import app.variablenine.archive.core.Viewer;
import app.variablenine.archive.gql.Forest;
import app.variablenine.archive.gql.PostText;
import app.variablenine.archive.shift.ArcticShift;
import app.variablenine.archive.shift.Records;
import app.variablenine.archive.shift.Thing;
import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Loads the comments of a post: Reddit's answer first, and then what the archive has
 * about the comments in it that Reddit shows without their text or their author. The
 * post itself goes the same way where Reddit shows it without its text.
 *
 * <p>The rule is the one of {@link Profile}: the app must never be worse off than
 * without the patch. Whatever goes wrong here, it gets Reddit's own answer as Reddit
 * sent it. What this costs is time: the archive can only be asked once Reddit has
 * said which comments there are, so comments that the archive is asked about are shown
 * later by as long as it takes to answer, and by {@link #waitNs} at the most. A list of
 * comments without anything to ask about is handed on at once.</p>
 */
final class PostPage {

    /**
     * How long comments wait for the archive. Its answer to a question of this kind
     * took 1.1 to 1.4 seconds when this was written (2026-12-13), over a fast line.
     * A question that takes longer goes on without the comments, and what it brings is
     * kept for the next time they are loaded.
     */
    private static final long WAIT_NS = TimeUnit.MILLISECONDS.toNanos(3_000);
    /** Tests wait less. */
    static volatile long waitNs = WAIT_NS;

    /**
     * Which posts Reddit marks as mature, by id. It says so with the first comments of
     * a post and not with the ones the app loads after them.
     */
    private static final Map<String, Boolean> MARKS = new LinkedHashMap<String, Boolean>(64, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Boolean> eldest) {
            return size() > 200;
        }
    };

    private PostPage() {
    }

    /** For tests: nothing was seen yet, and comments wait as long as in the app again. */
    static void reset() {
        synchronized (MARKS) {
            MARKS.clear();
        }
        waitNs = WAIT_NS;
    }

    static Response load(Interceptor.Chain chain, Request request, String operation) throws IOException {
        Response live = chain.proceed(request);
        if (!live.isSuccessful() || Profile.isMultipart(live)) return live;
        String text;
        MediaType type;
        try {
            ResponseBody body = live.body();
            type = body.contentType();
            text = body.string();
        } catch (RuntimeException e) {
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

        // From here on Reddit's answer is in our hands. It is handed on, changed or not.
        String out = null;
        boolean canceled = false;
        try {
            out = merge(chain, request, operation, text);
        } catch (Profile.Canceled e) {
            canceled = true;
        } catch (Throwable t) {
            Log.w("answer not merged", t);
        }
        if (canceled) throw new IOException("Canceled");
        try {
            return Responses.replace(live, out != null ? out : text, type);
        } catch (Throwable t) {
            Log.w("answer not built", t);
            throw new IOException("Profile archive: answer not built");
        }
    }

    /** @return the answer for the app. Null: Reddit's answer as it is. */
    private static String merge(Interceptor.Chain chain, Request request, String operation, String text)
            throws Exception {
        if (PostText.OPERATION.equals(operation)) return post(chain, text);
        Forest forest = Forest.read(text);
        if (forest == null) return null;
        Set<String> wanted = forest.wanted();
        if (wanted.isEmpty() && !forest.marks()) return null;

        Map<String, Thing> things = Collections.emptyMap();
        if (!wanted.isEmpty() && shown(forest, request, operation)) {
            Records.Found found = ask(wanted, chain, forest.gaps() > 0);
            if (found != null) {
                things = found.things;
                // Said only where something is missing that can be seen to be missing.
                if (found.trouble != null && forest.gaps() > 0) Notice.show(said(found.trouble, true));
            }
        }
        return forest.write(things).text;
    }

    /** Whether a request for posts by their ids asks about exactly one. Never throws. */
    static boolean alone(Request request) {
        try {
            GqlRequest gql = GqlRequest.parse(request, PostText.OPERATION);
            if (gql == null) return false;
            JSONArray ids = gql.variables.optJSONArray("ids");
            return ids != null && ids.length() == 1;
        } catch (Throwable t) {
            return false;
        }
    }

    /**
     * The post itself, where Reddit shows it without its text.
     *
     * @return the answer for the app. Null: Reddit's answer as it is.
     */
    private static String post(Interceptor.Chain chain, String text) throws Exception {
        PostText post = PostText.read(text);
        if (post == null) return null;
        if (post.mature != null) {
            synchronized (MARKS) {
                MARKS.put(post.id, post.mature);
            }
        }
        // The same rule as for the comments under it: without Reddit's word that the post
        // is not marked, nothing is added where the app shows no mature content.
        if (!Viewer.mature() && !Boolean.FALSE.equals(post.mature)) return null;

        final String id = post.id;
        final ArcticShift.Call call = new ArcticShift.Call();
        Records.Post found = await(new Callable<Records.Post>() {
            @Override
            public Records.Post call() {
                return Records.post(call, id);
            }
        }, chain, Messages.POST_LATE);
        if (found == null) return null;
        if (found.thing == null) {
            if (found.trouble != null) Notice.show(said(found.trouble, false));
            return null;
        }
        // What the archive saw marked stays out as well, whatever Reddit says today.
        if (found.thing.over18 && !Viewer.mature()) return null;
        return post.write(found.thing);
    }

    /**
     * Whether whoever is looking may be shown what the archive has under this post. A
     * comment has no mark of its own and counts by its post. Where the app shows no
     * mature content, nothing is added under a post unless Reddit says that it is not
     * marked: the first comments of a post come with that word, and for the ones loaded
     * later it is remembered.
     */
    private static boolean shown(Forest forest, Request request, String operation) {
        if (forest.post != null && forest.mature != null) {
            synchronized (MARKS) {
                MARKS.put(forest.post, forest.mature);
            }
        }
        if (Viewer.mature()) return true;
        Boolean marked = forest.mature;
        if (marked == null) {
            String post = forest.post != null ? forest.post : asked(request, operation);
            if (post != null) {
                synchronized (MARKS) {
                    marked = MARKS.get(post);
                }
            }
        }
        return Boolean.FALSE.equals(marked);
    }

    /** The post a request asks for the comments of, without t3_. Null: it does not name one. */
    private static String asked(Request request, String operation) {
        if (!Forest.POST.equals(operation)) return null;
        try {
            GqlRequest gql = GqlRequest.parse(request, operation);
            if (gql == null) return null;
            Object id = gql.variables.opt("id");
            if (!(id instanceof String) || !((String) id).startsWith("t3_")) return null;
            String bare = ((String) id).substring(3);
            return Thing.isNumber(bare) ? bare : null;
        } catch (Throwable t) {
            return null;
        }
    }

    /**
     * Asks the archive about some comments and waits for the answer, for so long.
     *
     * @param notable whether it is worth a word if no answer comes in time
     * @return null if there is no answer in time, or the archive cannot be asked now
     */
    private static Records.Found ask(final Set<String> ids, Interceptor.Chain chain, boolean notable)
            throws Profile.Canceled {
        final ArcticShift.Call call = new ArcticShift.Call();
        return await(new Callable<Records.Found>() {
            @Override
            public Records.Found call() {
                return Records.comments(call, ids);
            }
        }, chain, notable ? Messages.COMMENTS_LATE : null);
    }

    /**
     * Asks the archive something and waits for the answer, for {@link #waitNs}.
     *
     * @param late what to say if no answer comes in time. Null: nothing.
     * @return null if there is no answer in time, or the archive cannot be asked now
     */
    private static <T> T await(Callable<T> question, Interceptor.Chain chain, String late)
            throws Profile.Canceled {
        Future<T> future;
        try {
            future = Profile.Pool.THREADS.submit(question);
        } catch (Throwable t) {
            // No thread is free.
            return null;
        }
        long deadline = System.nanoTime() + waitNs;
        try {
            while (true) {
                // The question is not given up with the call. It is a small one, and its
                // answer is kept: whoever left the post may well come back to it.
                if (chain.call().isCanceled()) throw new Profile.Canceled();
                long left = deadline - System.nanoTime();
                if (left <= 0) {
                    if (future.isDone()) return future.get();
                    if (late != null) Notice.show(late);
                    return null;
                }
                try {
                    return future.get(Math.min(left, Profile.SLICE_NS), TimeUnit.NANOSECONDS);
                } catch (TimeoutException notYet) {
                    // Look whether the app still wants the comments, then wait on.
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        } catch (ExecutionException e) {
            Log.w("archive not asked", e.getCause());
            return null;
        }
    }

    /** What to say about an archive that gave no answer, about comments or about a post. */
    private static String said(ArcticShift.Trouble trouble, boolean comments) {
        if (trouble == ArcticShift.Trouble.PAUSED || trouble == ArcticShift.Trouble.RESTING) {
            return Messages.notNow(trouble, ArcticShift.pauseLeft());
        }
        return comments ? Messages.noComments(trouble) : Messages.noPost(trouble);
    }
}
