package app.morphe.extension.syncforreddit.http.undelete;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import androidx.annotation.Nullable;

import com.laurencedawson.reddit_sync.provider.RedditProvider;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.syncforreddit.translate.Stored;

/**
 * Asks the archive for what a thread had taken down, and writes it into the comments where they
 * already sit when the answer comes too late to go in with them.
 *
 * <p><b>Why the comments are not held.</b> The interceptor used to keep a thread from Sync until
 * the archive had answered, so whatever the archive took was time with no comments on the screen.
 * A large old thread full of removed comments sat blank for fifteen seconds and more. Now the
 * archive is given {@link #IN_TIME_MS}, and past that the comments go to Sync as Reddit sent them.
 *
 * <p><b>How they are written in afterwards.</b> Sync keeps a thread's comments as rows of its own
 * database and draws the comments screen from a live query over them, so a row written and
 * announced is a comment drawn again where it sits. That is exactly how translation replaces a
 * comment's text in place, and how Sync collapses one. Each restored row is written the way
 * Sync's own parse writes it: the text with Reddit's entities taken off, then put through Sync's
 * markdown renderer, so what is drawn is what would have been drawn had the archive answered in
 * time.
 *
 * <p><b>The rows may not be there yet, or may be written over.</b> Sync stores a thread after it
 * has parsed it, which can be after the archive answers, and a post's own row is already there
 * from the feed and is written again when the thread is stored. So what was written is read back
 * and written again until it has stayed put, for a few seconds at most.
 */
final class RestoreInPlace {
    /**
     * How long the comments wait for the archive before going to Sync without it.
     *
     * <p>Long enough that a thread with a few removed comments, which the archive answers in
     * well under a second, is drawn restored from the start with nothing changing under the
     * reader; short enough that a thread the archive is slow about is barely held at all.
     */
    private static final long IN_TIME_MS = 1_500;

    /** How often the rows are read back while waiting for them to settle. */
    private static final long CHECK_EVERY_MS = 400;

    /** How long the rows are waited for before giving up on them. */
    private static final long SETTLE_FOR_MS = 8_000;

    /** How many readings in a row must find everything written before it counts as settled. */
    private static final int SETTLED_AFTER = 2;

    private static final ExecutorService background = Executors.newCachedThreadPool(job -> {
        Thread thread = new Thread(job, "sync-up-undelete");
        thread.setDaemon(true);
        thread.setPriority(Thread.MIN_PRIORITY);
        return thread;
    });

    /** What the archive answered: the post, where it was asked about, and each comment it has. */
    static final class Archived {
        @Nullable
        final JSONObject submission;
        final Map<String, JSONObject> comments;

        Archived(@Nullable JSONObject submission, Map<String, JSONObject> comments) {
            this.submission = submission;
            this.comments = comments;
        }
    }

    private static final Archived NOTHING = new Archived(null, Collections.emptyMap());

    /** One question to the archive, which can be waited on briefly and then handed on. */
    static final class Asking {
        private final CountDownLatch done = new CountDownLatch(1);
        private volatile Archived answer = NOTHING;
        private Runnable afterwards;
        private boolean finished;

        /**
         * @return The archive's answer if it came in time, which is nothing at all where it
         *         failed, or null where it is still being waited for.
         */
        @Nullable
        Archived within() {
            try {
                if (done.await(IN_TIME_MS, TimeUnit.MILLISECONDS)) {
                    return answer;
                }
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
            return null;
        }

        private void answered(Archived answer) {
            this.answer = answer;
            Runnable next;
            synchronized (this) {
                finished = true;
                next = afterwards;
            }
            done.countDown();
            if (next != null) {
                next.run();
            }
        }

        /** Runs this once the archive has answered, on the thread that asked it. */
        private void then(Runnable next) {
            synchronized (this) {
                if (!finished) {
                    afterwards = next;
                    return;
                }
            }
            background.execute(next);
        }
    }

    private RestoreInPlace() {}

    /**
     * Starts asking the archive.
     *
     * @param submissionId The post, where it has been taken down itself, or null.
     * @param commentIds   Each comment that came back taken down.
     */
    static Asking ask(@Nullable String submissionId, Collection<String> commentIds) {
        Asking asking = new Asking();
        List<String> ids = new ArrayList<>(commentIds);
        background.execute(() -> {
            Archived answer = NOTHING;
            try {
                JSONObject post = submissionId == null
                        ? null : ArcticShift.getSubmission(submissionId);
                Map<String, JSONObject> comments = ids.isEmpty()
                        ? Collections.emptyMap() : ArcticShift.getComments(ids);
                answer = new Archived(post, comments);
            } catch (Throwable ex) {
                // These are free community services, and one being slow or briefly down is not
                // a fault worth putting in front of the reader.
                Logger.printInfo(() -> "Arctic Shift request failed: " + ex);
            }
            asking.answered(answer);
        });
        return asking;
    }

    /**
     * Writes what the archive holds into the thread where it sits, once it has answered.
     *
     * @param submission The post as Reddit sent it, where it was taken down itself, or null.
     * @param removed    Each comment that came back taken down, as Reddit sent it, by id.
     */
    static void later(Asking asking, String thread, @Nullable JSONObject submission,
                      Map<String, JSONObject> removed) {
        Logger.printInfo(() -> "Thread " + thread + ": showing the comments without waiting for"
                + " the archive, " + removed.size() + " to put back when it answers");
        asking.then(() -> {
            try {
                inPlace(thread, submission, removed, asking.answer);
            } catch (Throwable ex) {
                Logger.printInfo(() -> "Could not put back what thread " + thread
                        + " had taken down: " + ex);
            }
        });
    }

    private static void inPlace(String thread, @Nullable JSONObject submission,
                                Map<String, JSONObject> removed, Archived found)
            throws Exception {
        Context context = Utils.getContext();
        if (context == null) {
            return;
        }

        // Each row to write, by id, and the one column that says whether it has been written.
        Map<String, ContentValues> rows = new LinkedHashMap<>();
        Map<String, String[]> proof = new HashMap<>();

        if (submission != null && found.submission != null) {
            // Only what was taken down is written, so a link post's empty body or a title that
            // was never touched is left exactly as Sync stored it.
            boolean titleWasGone = UndeleteRedditPatch.isRemoved(submission, "title");
            boolean bodyWasGone = UndeleteRedditPatch.isRemoved(submission, "selftext");
            int restored = UndeleteRedditPatch.restoreSubmission(submission, found.submission);
            if (restored != 0) {
                String title = titleWasGone && !UndeleteRedditPatch.isRemoved(submission, "title")
                        ? wc.p.a(submission.optString("title", "")) : null;
                String body = bodyWasGone && !UndeleteRedditPatch.isRemoved(submission, "selftext")
                        ? wc.p.a(submission.optString("selftext", "")) : null;
                ContentValues values = new ContentValues();
                Stored.into(values, false, title, body);
                putAuthor(values, submission, restored);
                String id = submission.optString("id", "");
                rows.put(id, values);
                proof.put(id, body != null ? new String[] {"selftext_raw", body}
                        : title != null ? new String[] {"title", title}
                        : new String[] {"author", values.getAsString("author")});
            }
        }

        for (Map.Entry<String, JSONObject> each : removed.entrySet()) {
            JSONObject comment = each.getValue();
            int restored = UndeleteRedditPatch.restoreOne(comment,
                    found.comments.get(each.getKey()));
            if (restored == 0) {
                continue;
            }
            ContentValues values = new ContentValues();
            if ((restored & UndeleteRedditPatch.TEXT) != 0) {
                // Exactly what Sync's parse does with a comment's body.
                String written = wc.p.a(comment.optString("body", ""));
                values.put("body_raw", written);
                values.put("body_processed", d7.f.r(null, written));
                proof.put(each.getKey(), new String[] {"body_raw", written});
            }
            putAuthor(values, comment, restored);
            if (!proof.containsKey(each.getKey())) {
                proof.put(each.getKey(), new String[] {"author", values.getAsString("author")});
            }
            rows.put(each.getKey(), values);
        }

        ContentResolver resolver = context.getContentResolver();
        if (rows.isEmpty()) {
            // Nothing to write, but a note may have been made about a deleted account, and the
            // rows that carry it want drawing again to show it.
            resolver.notifyChange(RedditProvider.B, null);
            return;
        }

        long giveUpAt = System.currentTimeMillis() + SETTLE_FOR_MS;
        int settled = 0;
        int written = 0;
        while (settled < SETTLED_AFTER && System.currentTimeMillis() < giveUpAt) {
            Map<String, String[]> stored = read(resolver, rows.keySet());
            boolean allThere = stored != null && stored.keySet().containsAll(rows.keySet());
            boolean wroteAny = false;
            if (stored != null) {
                for (Map.Entry<String, ContentValues> row : rows.entrySet()) {
                    String[] now = stored.get(row.getKey());
                    if (now == null || holds(now, proof.get(row.getKey()))) {
                        continue;
                    }
                    resolver.update(RedditProvider.q, row.getValue(), row.getKey(), null);
                    wroteAny = true;
                    written++;
                }
            }
            if (wroteAny) {
                resolver.notifyChange(RedditProvider.B, null);
            }
            int writes = written;
            boolean rewrote = wroteAny;
            boolean everyRow = allThere;
            Map<String, String[]> reading = stored;
            Logger.printDebug(() -> "Thread " + thread + ": read back "
                    + (reading == null ? "nothing (the query failed)" : reading.size() + " of "
                    + rows.size() + (everyRow ? "" : ", missing " + missing(rows.keySet(), reading)))
                    + (rewrote ? ", wrote again (" + writes + " writes so far)" : ""));
            settled = allThere && !wroteAny ? settled + 1 : 0;
            if (settled < SETTLED_AFTER) {
                Thread.sleep(CHECK_EVERY_MS);
            }
        }

        int wrote = written;
        boolean done = settled >= SETTLED_AFTER;
        Logger.printInfo(() -> "Thread " + thread + ": put back " + rows.size() + " in place ("
                + wrote + " writes)" + (done ? "" : ", not all of them settled"));
    }

    private static String missing(Collection<String> wanted, Map<String, String[]> stored) {
        List<String> gone = new ArrayList<>();
        for (String id : wanted) {
            if (!stored.containsKey(id)) {
                gone.add(id);
            }
        }
        return gone.toString();
    }

    private static void putAuthor(ContentValues values, JSONObject restored, int what) {
        if ((what & UndeleteRedditPatch.NAME) != 0) {
            values.put("author", restored.optString("author", "").trim());
        }
    }

    /** @return Whether the row already holds what was written into it. */
    private static boolean holds(String[] row, String[] wanted) {
        if (wanted == null) {
            return true;
        }
        String now;
        switch (wanted[0]) {
            case "body_raw":
                now = row[1];
                break;
            case "title":
                now = row[2];
                break;
            case "selftext_raw":
                now = row[4];
                break;
            default:
                now = row[3];
                break;
        }
        return wanted[1] == null ? now == null : wanted[1].equals(now);
    }

    /**
     * @return Each of those rows Sync has stored, by id, as its comment body, title, author, and
     *         post body, or null where they could not be read.
     */
    @Nullable
    private static Map<String, String[]> read(ContentResolver resolver, Collection<String> ids) {
        StringBuilder in = new StringBuilder();
        for (String id : ids) {
            // Ids are Reddit's base 36, and anything else has no business in the selection.
            if (!id.matches("[a-z0-9]+")) {
                continue;
            }
            in.append(in.length() == 0 ? "'" : ",'").append(id).append('\'');
        }
        if (in.length() == 0) {
            return null;
        }
        String[] columns = {"tbl_posts._id", "tbl_posts.body_raw", "tbl_posts.title",
                "tbl_posts.author", "tbl_posts.selftext_raw"};
        try (Cursor cursor = resolver.query(RedditProvider.B, columns,
                "tbl_posts._id IN (" + in + ")", null, null)) {
            if (cursor == null) {
                return null;
            }
            Map<String, String[]> found = new HashMap<>();
            while (cursor.moveToNext()) {
                found.put(cursor.getString(0), new String[] {cursor.getString(0),
                        cursor.getString(1), cursor.getString(2), cursor.getString(3),
                        cursor.getString(4)});
            }
            return found;
        } catch (Throwable ex) {
            Logger.printInfo(() -> "Could not read back the restored rows: " + ex);
            return null;
        }
    }
}
