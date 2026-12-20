package app.variablenine.archive.shift;

import org.json.JSONArray;
import org.json.JSONObject;

import app.variablenine.archive.merge.Merger;

/**
 * A comment or post as the archive holds it.
 *
 * <p>The archive stores what Reddit's own data interface returned when the thing was
 * new, and looks once more about a day and a half later. Field names below are
 * Reddit's.</p>
 */
public final class Thing implements Merger.Archived {

    /** Id without the t1_ or t3_ in front. */
    public final String id;
    public final boolean post;
    /** Seconds since 1970 UTC. */
    public final long created;
    public final String author;
    /** Community name without r/, or u_name for a post on a profile. */
    public final String subreddit;
    /** With r/ or u/ in front. */
    public final String subredditPrefixed;
    public final long score;

    /** Comments: the text, as markdown. */
    public final String body;
    /** Comments: id of the post it is under, without t3_. */
    public final String linkId;
    /** Comments: title of that post. Null where the archive has none. */
    public final String linkTitle;
    /**
     * Comments: what the comment answers, in Reddit's long form: t1_ and the id of a
     * comment, or t3_ and the id of the post. Null where the record does not say.
     */
    public final String parentId;

    /** The author's own id, t2_ in front. Null where the record has none, as for an account that is gone. */
    public final String authorId;
    /** The words the community shows next to the author's name. Null: none, or not stored. */
    public final String authorFlair;
    /** "moderator" or "admin" where the author wrote it as one. Otherwise null. */
    public final String distinguished;
    /**
     * When its author last changed the text, in seconds since 1970 UTC, by Reddit's word
     * at the archive's look. 0: it was not changed by then, or the record does not say.
     */
    public final long edited;
    /**
     * The archive found the text changed when it looked again. The text it keeps is the
     * one of its first look.
     */
    public final boolean changed;

    /** Posts. */
    public final String title;
    public final String selftext;
    public final String url;
    public final String domain;
    public final String permalink;
    public final boolean self;
    /**
     * Marked as mature when the archive saw it. For a comment this is the mark of the
     * post it is under, and only some records carry it: see {@link #over18Known}.
     */
    public final boolean over18;
    /**
     * Whether the record says anything about that mark. Of the records that were looked
     * at while this was written, every post's did, and of the comments' only the newer
     * ones, which carry the title of their post as well. Nothing relies on either: a
     * record that does not say counts as one of a thing that may be mature.
     */
    public final boolean over18Known;
    public final boolean spoiler;
    public final long comments;
    /** Posts: what Reddit took the post for: image, link, hosted:video ... Null where it did not say. */
    public final String hint;
    /** Posts: a picture of the post made by Reddit, about as wide as a phone. Null: none. */
    public final Picture picture;
    /** Posts: the small picture next to a link. Null: none. */
    public final Picture thumbnail;

    /**
     * Posts: who had removed it when the archive first saw it, in Reddit's words
     * (moderator, deleted, reddit ...). Null: nobody.
     */
    public final String removedByCategory;
    /** "legal" where Reddit took the thing down on a legal request. Otherwise null. */
    public final String removalReason;
    /**
     * What the archive found when its two looks at the thing differed: deleted, removed,
     * removed by reddit for a comment, one of Reddit's categories for a post. Null: no
     * difference seen. Which way round it changed is in the two fields below.
     */
    public final String archiveRemovalType;
    /** The thing was there at first and gone when the archive looked again. */
    public final boolean deletedLater;
    /** The thing was gone at first and there again when the archive looked again. */
    public final boolean deletedInitially;
    /** When the archive first looked, in seconds since 1970 UTC. 0: not recorded. */
    public final long retrieved;
    /** Whether the archive looked a second time. For a good part of the newest things it has not yet. */
    public final boolean lookedAgain;

    /** A picture on one of Reddit's own picture servers. */
    public static final class Picture {
        public final String url;
        public final int width;
        public final int height;

        Picture(String url, int width, int height) {
            this.url = url;
            this.width = width;
            this.height = height;
        }
    }

    private Thing(JSONObject o, boolean post, String id, long created) {
        this.post = post;
        this.id = id;
        this.created = created;
        author = text(o, "author");
        subreddit = text(o, "subreddit");
        String prefixed = text(o, "subreddit_name_prefixed");
        subredditPrefixed = prefixed != null ? prefixed : subreddit == null ? null : "r/" + subreddit;
        score = number(o, "score", 0);

        body = text(o, "body");
        linkId = bare(text(o, "link_id"), "t3_");
        linkTitle = text(o, "link_title");
        parentId = text(o, "parent_id");
        authorId = fullId(text(o, "author_fullname"), "t2_");
        authorFlair = text(o, "author_flair_text");
        distinguished = text(o, "distinguished");
        // Reddit writes false where nothing was changed, and the time where something was.
        edited = Math.max(0, number(o, "edited", 0));

        title = text(o, "title");
        selftext = text(o, "selftext");
        url = text(o, "url");
        domain = text(o, "domain");
        permalink = text(o, "permalink");
        self = o.optBoolean("is_self", false);
        Boolean mark = mark(o);
        over18 = Boolean.TRUE.equals(mark);
        over18Known = mark != null;
        spoiler = o.optBoolean("spoiler", false);
        comments = number(o, "num_comments", 0);
        hint = text(o, "post_hint");
        picture = post ? preview(o) : null;
        thumbnail = post ? picture(text(o, "thumbnail"), number(o, "thumbnail_width", 0),
                number(o, "thumbnail_height", 0)) : null;

        removedByCategory = text(o, "removed_by_category");
        removalReason = text(o, "removal_reason");
        JSONObject meta = o.optJSONObject("_meta");
        archiveRemovalType = meta == null ? null : text(meta, "removal_type");
        deletedLater = meta != null && meta.optBoolean("was_deleted_later", false);
        deletedInitially = meta != null && meta.optBoolean("was_initially_deleted", false);
        retrieved = Math.max(0, number(o, "retrieved_on", 0));
        lookedAgain = meta != null && number(meta, "retrieved_2nd_on", 0) > 0;
        changed = meta != null && meta.optBoolean("is_edited", false);
    }

    /**
     * What a record says about the mark for mature content. A yes is taken in any form
     * a record might put it in. A no is taken only as JSON's own false: anything else is
     * no word at all, and no word is never read as a no.
     *
     * @return null if the record does not say
     */
    static Boolean mark(JSONObject o) {
        Object said = o.opt("over_18");
        if (said instanceof Boolean) return (Boolean) said;
        if (said instanceof Number) return ((Number) said).doubleValue() != 0 ? Boolean.TRUE : null;
        if (said instanceof String) {
            String word = ((String) said).trim();
            return word.equalsIgnoreCase("true") || word.equals("1") ? Boolean.TRUE : null;
        }
        return null;
    }

    /** @return null if the object lacks what every row needs: a usable id and a time */
    public static Thing comment(JSONObject o) {
        return of(o, false);
    }

    /** @return null if the object lacks what every row needs: a usable id and a time */
    public static Thing post(JSONObject o) {
        return of(o, true);
    }

    /** The last second of the year 9999. The app reads a year of four digits and no other. */
    static final long LAST_SECOND = 253_402_300_799L;
    /** How far ahead of this phone's clock a thing may claim to have been made. */
    private static final long AHEAD_S = 24 * 3600;
    /** For tests: the time it is taken to be, in seconds since 1970 UTC. 0: what the clock says. */
    static volatile long clock;

    /** The time, in seconds since 1970 UTC. */
    static long clock() {
        return clock != 0 ? clock : System.currentTimeMillis() / 1000;
    }

    private static Thing of(JSONObject o, boolean post) {
        if (o == null) return null;
        String id = text(o, "id");
        if (!isId(id)) return null;
        long created = number(o, "created_utc", Long.MIN_VALUE);
        // A time that cannot be. The archive stores seconds, and a single record in
        // milliseconds, or from the future, would stand above everything else on every
        // visit. Past the year 9999 the app could not even read the time, and a time it
        // cannot read fails the whole page, Reddit's own rows included.
        if (created <= 0 || created > LAST_SECOND) return null;
        if (created > clock() + AHEAD_S) return null;
        Thing thing = new Thing(o, post, id, created);
        // A comment row cannot be shown, or opened, without the post it belongs to.
        if (!post && !isId(thing.linkId)) return null;
        return thing;
    }

    /**
     * Ids are base 36. The Reddit app checks ids too, and one that it refuses takes
     * the whole page down with it, so nothing else is ever let through.
     */
    public static boolean isId(String id) {
        if (id == null || id.isEmpty() || id.length() > 20) return false;
        for (int i = 0; i < id.length(); i++) {
            char c = id.charAt(i);
            if (!((c >= '0' && c <= '9') || (c >= 'a' && c <= 'z'))) return false;
        }
        return true;
    }

    @Override
    public String id() {
        return id;
    }

    @Override
    public long created() {
        return created;
    }

    /** Most of what a phone shows across. Wider pictures are a waste of the person's data. */
    private static final int WIDEST = 1080;

    /** The widest of Reddit's ready-made sizes of the post's picture that is not wider than a phone. */
    private static Picture preview(JSONObject o) {
        try {
            JSONObject preview = o.optJSONObject("preview");
            JSONArray images = preview == null ? null : preview.optJSONArray("images");
            JSONObject image = images == null ? null : images.optJSONObject(0);
            if (image == null) return null;
            Picture best = null;
            JSONArray sizes = image.optJSONArray("resolutions");
            for (int i = 0; sizes != null && i < sizes.length(); i++) {
                Picture p = picture(sizes.optJSONObject(i));
                if (p != null && p.width <= WIDEST && (best == null || p.width > best.width)) best = p;
            }
            if (best == null) {
                // A small picture has no other sizes.
                Picture p = picture(image.optJSONObject("source"));
                if (p != null && p.width <= WIDEST) best = p;
            }
            return best;
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static Picture picture(JSONObject size) {
        if (size == null) return null;
        return picture(text(size, "url"), number(size, "width", 0), number(size, "height", 0));
    }

    /**
     * @return null unless the picture is on one of Reddit's own picture servers and has
     * a size. The app loads the pictures of a row by itself, as soon as the row is on
     * screen. An address from anywhere else would tell a stranger who is looking.
     */
    static Picture picture(String url, long width, long height) {
        if (url == null || width <= 0 || height <= 0 || width > 20_000 || height > 20_000) return null;
        // Reddit's data interface hands out addresses with the & written as in a web page.
        url = url.replace("&amp;", "&");
        if (!url.startsWith("https://") || url.length() > 2_000) return null;
        int end = url.length();
        for (int i = 8; i < url.length(); i++) {
            char c = url.charAt(i);
            if (c == '/' || c == '?' || c == '#') {
                end = i;
                break;
            }
            // Anything but a plain host name: a port, a user name, an escape, a space.
            if (!((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '.' || c == '-')) return null;
        }
        String host = url.substring(8, end);
        if (!(host.endsWith(".redd.it") || host.endsWith(".redditmedia.com"))) return null;
        for (int i = end; i < url.length(); i++) {
            char c = url.charAt(i);
            if (c <= ' ' || c == '"' || c == '\\' || c == '<' || c == '>' || c > '~') return null;
        }
        return new Picture(url, (int) width, (int) height);
    }

    private static String bare(String id, String prefix) {
        return id != null && id.startsWith(prefix) ? id.substring(prefix.length()) : id;
    }

    /** An id in Reddit's long form, if it is one of the kind that is wanted. Otherwise null. */
    private static String fullId(String id, String prefix) {
        return id != null && id.startsWith(prefix) && isId(id.substring(prefix.length())) ? id : null;
    }

    /**
     * Whether an id is one the archive takes: a number of at most 64 bits, written in
     * base 36. It turns a whole question down for one id that is not (tried on
     * 2026-12-13: "'ids' must be a 64-bit base36-encoded number").
     */
    public static boolean isNumber(String id) {
        if (!isId(id) || id.length() > LARGEST.length()) return false;
        // Reddit writes no id with a zero in front. One that has one is not Reddit's.
        if (id.length() > 1 && id.charAt(0) == '0') return false;
        return id.length() < LARGEST.length() || id.compareTo(LARGEST) <= 0;
    }

    /** The largest number of 64 bits, in base 36. Digits sort before letters there as they do in text. */
    private static final String LARGEST = "3w5e11264sgsf";

    /** A member as text. Null when it is missing, JSON null, or not text. */
    private static String text(JSONObject o, String name) {
        Object value = o.opt(name);
        return value instanceof String ? (String) value : null;
    }

    /** Reddit writes times and counts as whole numbers, as numbers with .0, and now and then as text. */
    private static long number(JSONObject o, String name, long fallback) {
        Object value = o.opt(name);
        double d;
        if (value instanceof Number) {
            d = ((Number) value).doubleValue();
        } else if (value instanceof String) {
            try {
                d = Double.parseDouble((String) value);
            } catch (NumberFormatException e) {
                return fallback;
            }
        } else {
            return fallback;
        }
        // "NaN" and "Infinity" are numbers to the one who parses them, and so is 1e400.
        return Double.isNaN(d) || Double.isInfinite(d) ? fallback : (long) Math.floor(d);
    }
}
