package app.variablenine.archive.shift;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Asks the archive for single things by their ids: the comments of a post that Reddit
 * shows without their text or without their author, and a post that is gone.
 *
 * <p>These are small questions, answered in about a second when this was written
 * (2026-12-13), and answered at the first try each time. What the archive is sent with
 * them: the ids, and nothing about who asks. It sees which comments, and so which post,
 * somebody is reading, from the network address the question comes from.</p>
 *
 * <p>What it answered is remembered for a while, so that a page that is loaded again,
 * or the next part of the same list of comments, does not ask about the same things
 * once more.</p>
 */
public final class Records {

    /**
     * What is asked for about a comment. The archive hands out only some of what it
     * stores this way, and what became of a comment (its {@code _meta}) is not among
     * it. The whole record is seven times the size, and Reddit says of a comment it
     * shows a gap for what became of it.
     */
    private static final String COMMENT_FIELDS = "id,author,author_fullname,author_flair_text,created_utc,"
            + "distinguished,retrieved_on,score,body,link_id,parent_id";

    /**
     * Ids asked about in one question. The archive takes 500, and the address of a
     * question with that many is some 7 000 letters long, which not every server on the
     * way is known to take.
     */
    static final int AT_ONCE = 300;

    /** How many comments are remembered, and how many letters of them. One comment can be 10 000 letters. */
    private static final int MOST_COMMENTS = 3_000;
    private static final long MOST_LETTERS = 2_000_000;
    private static final int MOST_POSTS = 40;
    /**
     * For how long it is remembered that the archive does not have a thing. Not for
     * good: it takes in a new thing within moments as a rule, and now and then later.
     */
    private static final long MISSING_FOR_MS = 5 * 60_000;
    static volatile long missingForMs = MISSING_FOR_MS;

    /** What the archive said about one id. */
    private static final class Kept {
        /** Null: it has no such thing, as far as was known until {@link #untilMs}. */
        final Thing thing;
        final long untilMs;

        Kept(Thing thing, long untilMs) {
            this.thing = thing;
            this.untilMs = untilMs;
        }

        int letters() {
            if (thing == null) return 0;
            int letters = 0;
            if (thing.body != null) letters += thing.body.length();
            if (thing.selftext != null) letters += thing.selftext.length();
            return letters;
        }
    }

    /** The comments that were asked about, the ones looked at longest ago first. */
    private static final LinkedHashMap<String, Kept> COMMENTS = new LinkedHashMap<>(256, 0.75f, true);
    private static final LinkedHashMap<String, Kept> POSTS = new LinkedHashMap<>(64, 0.75f, true);
    // With COMMENTS held.
    private static long letters;

    private Records() {
    }

    /** What the archive has about some things, and why it is not more. */
    public static final class Found {
        /** What the archive has, by id without t1_. A thing it does not have is not in here. */
        public final Map<String, Thing> things;
        /**
         * Why nothing is known about the rest of what was asked about. Null: the
         * archive answered about all of it, as far as it was asked: see {@link #left}.
         */
        public final ArcticShift.Trouble trouble;
        /** Things that were not asked about, because more were wanted than one question holds. */
        public final int left;

        Found(Map<String, Thing> things, ArcticShift.Trouble trouble, int left) {
            this.things = things;
            this.trouble = trouble;
            this.left = left;
        }
    }

    /**
     * Comments by their ids, the first of them first if there are more than one
     * question holds. Never throws: what cannot be had is not in the answer, and the
     * answer says why.
     *
     * @param ids ids without t1_. One that the archive would not take is left out.
     */
    public static Found comments(ArcticShift.Call call, Collection<String> ids) {
        Map<String, Thing> out = new HashMap<>();
        Set<String> ask = new LinkedHashSet<>();
        int left = 0;
        long nowMs = now();
        synchronized (COMMENTS) {
            for (String id : ids) {
                if (!Thing.isNumber(id) || out.containsKey(id) || ask.contains(id)) continue;
                Kept kept = COMMENTS.get(id);
                if (kept != null && kept.thing != null) {
                    out.put(id, kept.thing);
                } else if (kept != null && kept.untilMs - nowMs > 0) {
                    // Asked a moment ago, and the archive does not have it.
                    continue;
                } else if (ask.size() < AT_ONCE) {
                    ask.add(id);
                } else {
                    left++;
                }
            }
        }
        if (ask.isEmpty()) return new Found(out, null, left);

        ArcticShift.Trouble alone = ArcticShift.leftAlone();
        if (alone != null) return new Found(out, alone, left);

        StringBuilder url = new StringBuilder(ArcticShift.base).append("/api/comments/ids?fields=")
                .append(COMMENT_FIELDS).append("&ids=");
        boolean first = true;
        for (String id : ask) {
            if (!first) url.append(',');
            url.append(id);
            first = false;
        }
        JSONArray data;
        try {
            data = ArcticShift.lookup(call, url.toString());
        } catch (IOException e) {
            ArcticShift.Trouble why = ArcticShift.troubleOf(call, e);
            ArcticShift.lookupFailed(call, why);
            return new Found(out, why, left);
        }

        Map<String, Thing> found = new HashMap<>();
        for (int i = 0; i < data.length(); i++) {
            Thing thing = Thing.comment(data.optJSONObject(i));
            // Only what was asked about. An answer is not taken at its word about anything else.
            if (thing != null && ask.contains(thing.id)) found.put(thing.id, thing);
        }
        out.putAll(found);
        synchronized (COMMENTS) {
            long until = now() + missingForMs;
            for (String id : ask) keep(id, new Kept(found.get(id), until));
        }
        return new Found(out, null, left);
    }

    /** With COMMENTS held. */
    private static void keep(String id, Kept kept) {
        Kept before = COMMENTS.put(id, kept);
        if (before != null) letters -= before.letters();
        letters += kept.letters();
        Iterator<Map.Entry<String, Kept>> oldest = COMMENTS.entrySet().iterator();
        while ((COMMENTS.size() > MOST_COMMENTS || letters > MOST_LETTERS) && oldest.hasNext()) {
            Kept gone = oldest.next().getValue();
            // The one that was just put in is the last, and is not reached while there are others.
            if (gone == kept) break;
            letters -= gone.letters();
            oldest.remove();
        }
    }

    /** The archive's whole record of a post, or why there is none to be had. */
    public static final class Post {
        /** Null: the archive does not have the post, or did not say. */
        public final Thing thing;
        /** Why it did not say. Null: it answered. */
        public final ArcticShift.Trouble trouble;

        Post(Thing thing, ArcticShift.Trouble trouble) {
            this.thing = thing;
            this.trouble = trouble;
        }
    }

    /**
     * The archive's record of one post, all of it: what became of the post is in the
     * part that cannot be asked for on its own. Never throws.
     *
     * @param id the post's id without t3_
     */
    public static Post post(ArcticShift.Call call, String id) {
        if (!Thing.isNumber(id)) return new Post(null, null);
        long nowMs = now();
        synchronized (POSTS) {
            Kept kept = POSTS.get(id);
            if (kept != null && (kept.thing != null || kept.untilMs - nowMs > 0)) return new Post(kept.thing, null);
        }
        ArcticShift.Trouble alone = ArcticShift.leftAlone();
        if (alone != null) return new Post(null, alone);

        JSONArray data;
        try {
            data = ArcticShift.lookup(call, ArcticShift.base + "/api/posts/ids?ids=" + id);
        } catch (IOException e) {
            ArcticShift.Trouble why = ArcticShift.troubleOf(call, e);
            ArcticShift.lookupFailed(call, why);
            return new Post(null, why);
        }
        Thing found = null;
        for (int i = 0; i < data.length() && found == null; i++) {
            JSONObject o = data.optJSONObject(i);
            Thing thing = Thing.post(o);
            if (thing != null && id.equals(thing.id)) found = thing;
        }
        synchronized (POSTS) {
            POSTS.put(id, new Kept(found, now() + missingForMs));
            Iterator<Map.Entry<String, Kept>> oldest = POSTS.entrySet().iterator();
            while (POSTS.size() > MOST_POSTS && oldest.hasNext()) {
                oldest.next();
                oldest.remove();
            }
        }
        return new Post(found, null);
    }

    /** The comments the archive has of a post, or why it is not known which. */
    public static final class Under {
        /** The newest ones first, as many as the archive hands out at once. Empty where there is trouble. */
        public final List<Thing> things;
        /** Null: the archive answered. */
        public final ArcticShift.Trouble trouble;

        Under(List<Thing> things, ArcticShift.Trouble trouble) {
            this.things = things;
            this.trouble = trouble;
        }
    }

    /**
     * The comments of a post, the newest first: as many as the archive hands out for one
     * question, which is between a hundred and a thousand depending on how busy it is.
     * Of a post with more comments than that, the older ones are not in the answer.
     * Never throws. Nothing is kept here: whoever asks keeps the answer.
     *
     * @param post the post's id without t3_
     */
    public static Under under(ArcticShift.Call call, String post) {
        if (!Thing.isNumber(post)) return new Under(Collections.<Thing>emptyList(), null);
        ArcticShift.Trouble alone = ArcticShift.leftAlone();
        if (alone != null) return new Under(Collections.<Thing>emptyList(), alone);

        JSONArray data;
        try {
            data = ArcticShift.lookup(call, ArcticShift.base + "/api/comments/search?link_id=" + post
                    + "&limit=auto&sort=desc&fields=" + COMMENT_FIELDS);
        } catch (IOException e) {
            ArcticShift.Trouble why = ArcticShift.troubleOf(call, e);
            ArcticShift.lookupFailed(call, why);
            return new Under(Collections.<Thing>emptyList(), why);
        }
        List<Thing> things = new ArrayList<>(data.length());
        for (int i = 0; i < data.length(); i++) {
            Thing thing = Thing.comment(data.optJSONObject(i));
            // Only what was asked for. An answer is not taken at its word about anything else.
            if (thing != null && post.equals(thing.linkId)) things.add(thing);
        }
        return new Under(things, null);
    }

    /** For tests: nothing was asked yet. */
    static void reset() {
        synchronized (COMMENTS) {
            COMMENTS.clear();
            letters = 0;
        }
        synchronized (POSTS) {
            POSTS.clear();
        }
        missingForMs = MISSING_FOR_MS;
    }

    private static long now() {
        return System.nanoTime() / 1_000_000;
    }
}
