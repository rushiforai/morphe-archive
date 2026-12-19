package app.variablenine.archive.gql;

import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.variablenine.archive.core.Text;
import app.variablenine.archive.core.Times;
import app.variablenine.archive.shift.ArcticShift;
import app.variablenine.archive.shift.Thing;

/**
 * The comments under a post, as Reddit sends them to the app, and what the archive can
 * add to them.
 *
 * <p>Reddit sends the comments as one list in reading order, each entry with its depth:
 * a comment, then what answers it one step deeper, and so on. A comment that was
 * removed or deleted and has answers stays in the list as a gap: an entry without text,
 * without author and without its id. (One without answers is not in the list at all,
 * and nothing here brings it back.) Four things are done with such a list:</p>
 * <ul>
 * <li>a gap is filled with the comment as the archive has it. Which comment it was is
 * read off the entries that answer it, which name what they answer;</li>
 * <li>a comment Reddit shows by an account that has been deleted since gets the name
 * the archive saw it under;</li>
 * <li>a comment that was edited gets, below its text, the text the archive has, if the
 * archive looked before the last change and its text is another one;</li>
 * <li>a comment by an account that is suspended is marked as such. Reddit still names
 * those, so nothing is asked for it.</li>
 * </ul>
 * <p>Everything else in Reddit's answer stays as it was sent, character for
 * character.</p>
 */
public final class Forest {

    /** The request for the comments of a post. */
    public static final String POST = "PostComments";
    /** The request for one comment and what answers it. */
    public static final String COMMENT = "GetCommentByIdWithChildren";

    /** The words next to the name of an account that is gone or suspended. */
    static final String DELETED_ACCOUNT = "\uD83D\uDDD1 deleted account";
    static final String SUSPENDED_ACCOUNT = "\uD83D\uDEAB suspended account";

    private static final class Entry {
        /** Where the comment is in the text. */
        final int[] node;
        final int depth;
        /** What it answers, as Reddit writes it: t1_ and a comment's id, or t3_ and the post's. */
        final String parent;
        /** A comment Reddit shows a gap for. */
        boolean gap;
        /** A comment Reddit shows with its author and the rest, and without its text. */
        boolean textless;
        /** Shown with its text, written by an account that is deleted. */
        boolean nameless;
        /** Shown, written by an account that is suspended. */
        boolean suspended;
        /** Shown with its text, which was changed after it was posted. */
        boolean edited;
        /** Without t1_. For a gap: read off what answers it. Null: not known. */
        String id;

        Entry(int[] node, int depth, String parent) {
            this.node = node;
            this.depth = depth;
            this.parent = parent;
        }
    }

    private final String text;
    private final List<Entry> entries = new ArrayList<>();
    /** The post's id without t3_. Null: the answer does not say. */
    public final String post;
    /** Whether the post is marked as mature. Null: the answer does not say. */
    public final Boolean mature;
    /** The address of a comment of this post up to the comment's own id. Null: none was seen. */
    private String address;

    private Forest(String text, String post, Boolean mature) {
        this.text = text;
        this.post = post;
        this.mature = mature;
    }

    /**
     * @param text Reddit's answer to one of the two requests above
     * @return null if there is no list of comments in it that is understood
     */
    public static Forest read(String text) {
        JsonText.check(text);
        int[] data = JsonText.find(text, "data");
        if (!isObject(text, data)) return null;
        int[] post = JsonText.member(text, data, "postInfoById");
        int[] list;
        if (isObject(text, post)) {
            list = JsonText.member(text, post, "commentForest");
        } else {
            int[] comment = JsonText.member(text, data, "commentById");
            if (!isObject(text, comment)) return null;
            post = JsonText.member(text, comment, "postInfo");
            list = JsonText.member(text, comment, "children");
        }
        if (!isObject(text, list)) return null;
        List<int[]> trees = JsonText.elements(text, JsonText.member(text, list, "trees"));
        if (trees == null) return null;

        String postId = null;
        Boolean mature = null;
        if (isObject(text, post)) {
            postId = bare(string(text, JsonText.member(text, post, "id")), "t3_");
            Object marked = value(text, JsonText.member(text, post, "isNsfw"));
            if (marked instanceof Boolean) mature = (Boolean) marked;
        }
        Forest forest = new Forest(text, postId, mature);
        for (int[] tree : trees) forest.entries.add(forest.entry(tree));
        forest.nameGaps();
        return forest;
    }

    private Entry entry(int[] tree) {
        if (!isObject(text, tree)) return new Entry(null, 0, null);
        Object depth = value(text, JsonText.member(text, tree, "depth"));
        int[] node = JsonText.member(text, tree, "node");
        Entry entry = new Entry(isObject(text, node) ? node : null,
                depth instanceof Number ? Math.max(0, ((Number) depth).intValue()) : 0,
                string(text, JsonText.member(text, tree, "parentId")));
        if (entry.node == null) return entry;

        String type = string(text, JsonText.member(text, node, "__typename"));
        if ("DeletedComment".equals(type)) {
            entry.gap = true;
            return entry;
        }
        if (!"Comment".equals(type)) return entry;
        String id = bare(string(text, JsonText.member(text, node, "id")), "t1_");
        if (id == null) return entry;
        entry.id = id;

        String permalink = string(text, JsonText.member(text, node, "permalink"));
        if (address == null && permalink != null && permalink.endsWith("/" + id + "/")) {
            address = permalink.substring(0, permalink.length() - id.length() - 1);
        }

        int[] content = JsonText.member(text, node, "content");
        // Not there at all: the app did not ask for the text, and none can be put in.
        if (content == null) return entry;
        String markdown = isObject(text, content) ? string(text, JsonText.member(text, content, "markdown")) : null;
        boolean marked = string(text, JsonText.member(text, node, "removedByCategory")) != null
                || Boolean.TRUE.equals(value(text, JsonText.member(text, node, "isRemoved")))
                || Boolean.TRUE.equals(value(text, JsonText.member(text, node, "isAdminTakedown")));
        // To its author and to moderators Reddit sends a removed comment with its text. That
        // one is theirs to see as Reddit shows it.
        if (marked ? Fate.isPlaceholder(markdown) : markdown != null && !markdown.trim().isEmpty()
                && Fate.isPlaceholder(markdown)) {
            entry.textless = true;
            return entry;
        }
        if (marked || markdown == null) return entry;

        int[] author = JsonText.member(text, node, "authorInfo");
        if (author != null) {
            String kind = isObject(text, author) ? string(text, JsonText.member(text, author, "__typename")) : null;
            // An author Reddit says nothing about is left that way: nobody knows why it does not.
            if ("DeletedRedditor".equals(kind)) entry.nameless = true;
            else if ("UnavailableRedditor".equals(kind)) entry.suspended = true;
        }
        int[] edited = JsonText.member(text, node, "editedAt");
        entry.edited = edited != null && !JsonText.isNull(text, edited);
        return entry;
    }

    /**
     * Finds out which comments the gaps are. A gap comes without its id. What answers it
     * is the next entry one step deeper, and that entry names what it answers.
     */
    private void nameGaps() {
        Set<String> known = new HashSet<>();
        for (Entry entry : entries) {
            if (entry.id != null) known.add(entry.id);
        }
        for (int i = 0; i < entries.size(); i++) {
            Entry gap = entries.get(i);
            if (!gap.gap) continue;
            for (int j = i + 1; j < entries.size(); j++) {
                Entry below = entries.get(j);
                if (below.depth <= gap.depth) break;
                if (below.depth != gap.depth + 1) continue;
                String id = bare(below.parent, "t1_");
                // A name that another entry goes by already cannot be this one's.
                if (id != null && known.add(id)) gap.id = id;
                break;
            }
        }
    }

    /**
     * The comments the archive is asked about, without t1_: the ones without text first,
     * then the ones without a name, then the ones that were edited. If there are more
     * than one question holds, the first are the ones that are asked about.
     */
    public Set<String> wanted() {
        Set<String> ids = new LinkedHashSet<>();
        for (Entry entry : entries) {
            if (entry.id != null && (entry.gap || entry.textless)) ids.add(entry.id);
        }
        for (Entry entry : entries) {
            if (entry.id != null && entry.nameless) ids.add(entry.id);
        }
        for (Entry entry : entries) {
            if (entry.id != null && entry.edited) ids.add(entry.id);
        }
        return ids;
    }

    /** Whether there is something to write for which nobody has to be asked. */
    public boolean marks() {
        for (Entry entry : entries) {
            if (entry.suspended) return true;
        }
        return false;
    }

    /** How many comments Reddit shows without their text, as far as it is known which ones they are. */
    public int gaps() {
        int gaps = 0;
        for (Entry entry : entries) {
            if (entry.id != null && (entry.gap || entry.textless)) gaps++;
        }
        return gaps;
    }

    /** What was put into an answer. */
    public static final class Written {
        /** The answer for the app. Null: Reddit's own, nothing was put in. */
        public String text;
        /** Comments that have their text back. */
        public int restored;
        /** Comments that have their author's name back. */
        public int named;
        /** Comments that show what they said before they were edited. */
        public int earlier;
    }

    /**
     * @param things what the archive has, by id without t1_. Without the comments that are
     *               not to be shown to whoever is looking.
     */
    public Written write(Map<String, Thing> things) throws Exception {
        Written written = new Written();
        Splice splice = new Splice(text);
        boolean changed = false;
        for (Entry entry : entries) {
            if (entry.node == null) continue;
            Thing thing = entry.id == null ? null : things.get(entry.id);
            if (entry.gap || entry.textless) {
                if (thing == null || Fate.isPlaceholder(thing.body)) continue;
                if (entry.gap ? fill(splice, entry, thing) : restore(splice, entry, thing)) written.restored++;
                continue;
            }
            if (entry.suspended) changed |= mark(splice, entry, SUSPENDED_ACCOUNT);
            if (thing == null) continue;
            if (entry.nameless && name(splice, entry, thing)) written.named++;
            if (entry.edited && earlier(splice, entry, thing)) written.earlier++;
        }
        if (changed || written.restored + written.named + written.earlier > 0) written.text = splice.done();
        return written;
    }

    // ---- a gap, and a comment without its text ---------------------------------------------------

    /** Puts the archive's comment where Reddit shows a gap. */
    private boolean fill(Splice splice, Entry entry, Thing thing) throws Exception {
        String words = Fate.inPlace(string(text, JsonText.member(text, entry.node, "removedByCategory")),
                false, false, null);
        String created = string(text, JsonText.member(text, entry.node, "createdAt"));

        JSONObject node = new JSONObject();
        node.put("__typename", "Comment");
        node.put("id", "t1_" + thing.id);
        // Reddit's own word where it gave one. The app refuses a time it cannot read.
        node.put("createdAt", created != null ? created : Times.format(thing.created));
        node.put("editedAt", JSONObject.NULL);
        // Not marked as removed: the app draws nothing of a comment that is, whatever
        // text comes with it. The words in front of the text say what became of it.
        node.put("isAdminTakedown", false);
        node.put("isRemoved", false);
        node.put("removedByCategory", JSONObject.NULL);
        node.put("isLocked", false);
        node.put("isGildable", false);
        node.put("isInitiallyCollapsed", false);
        node.put("initiallyCollapsedReason", JSONObject.NULL);
        node.put("content", content(words, thing));
        node.put("annotations", JSONObject.NULL);
        node.put("isTranslatable", false);
        node.put("languageCode", JSONObject.NULL);
        node.put("authorInfo", author(thing));
        node.put("authorCommunityBadge", JSONObject.NULL);
        node.put("score", ListPage.whole(thing.score, Integer.MIN_VALUE));
        node.put("voteState", "NONE");
        node.put("authorFlair", flair(thing.authorFlair == null ? "" : Text.line(thing.authorFlair)));
        node.put("isSaved", false);
        node.put("followedForNotificationsStatus", JSONObject.NULL);
        node.put("isStickied", false);
        node.put("isScoreHidden", false);
        node.put("awardings", new JSONArray());
        // The way Reddit marks a comment that is too old to vote on or answer. Neither
        // can be done with a comment that is gone, and the app does not offer it this way.
        node.put("isArchived", true);
        node.put("distinguishedAs", "moderator".equals(thing.distinguished) ? "MODERATOR"
                : "admin".equals(thing.distinguished) ? "ADMIN" : JSONObject.NULL);
        node.put("permalink", permalink(thing.id));
        node.put("moderationInfo", JSONObject.NULL);
        node.put("isOP", false);
        node.put("isCommercialCommunication", false);
        node.put("commentStats", JSONObject.NULL);
        splice.put(entry.node, node.toString());
        return true;
    }

    /** Puts the archive's text into a comment that Reddit shows without. */
    private boolean restore(Splice splice, Entry entry, Thing thing) throws Exception {
        int[] node = entry.node;
        int[] content = JsonText.member(text, node, "content");
        if (content == null) return false;
        String category = string(text, JsonText.member(text, node, "removedByCategory"));
        int[] removed = JsonText.member(text, node, "isRemoved");
        int[] takedown = JsonText.member(text, node, "isAdminTakedown");
        String left = isObject(text, content) ? string(text, JsonText.member(text, content, "markdown")) : null;
        String words = Fate.inPlace(category, Boolean.TRUE.equals(value(text, removed)),
                Boolean.TRUE.equals(value(text, takedown)), left);

        splice.put(content, content(words, thing).toString());
        // See fill() for these.
        if (removed != null) splice.put(removed, "false");
        if (takedown != null) splice.put(takedown, "false");
        put(splice, node, "removedByCategory", "null");
        put(splice, node, "isInitiallyCollapsed", "false");
        put(splice, node, "initiallyCollapsedReason", "null");
        put(splice, node, "isArchived", "true");

        int[] author = JsonText.member(text, node, "authorInfo");
        if (author != null) {
            String kind = isObject(text, author) ? string(text, JsonText.member(text, author, "__typename")) : null;
            Object name = author(thing);
            if ((JsonText.isNull(text, author) || "DeletedRedditor".equals(kind)) && name != JSONObject.NULL) {
                splice.put(author, name.toString());
            }
        }
        return true;
    }

    private void put(Splice splice, int[] node, String name, String value) {
        int[] member = JsonText.member(text, node, name);
        if (member != null) splice.put(member, value);
    }

    private static JSONObject content(String words, Thing thing) throws Exception {
        String label = "[" + words + "]";
        JSONObject content = new JSONObject();
        content.put("__typename", "Content");
        content.put("markdown", Text.unescape(thing.body));
        content.put("html", JSONObject.NULL);
        content.put("preview", label + " " + Text.preview(thing.body));
        // What the app draws. It reads it from a text, not from an object.
        content.put("richtext", RichText.document(label, thing.body));
        content.put("typeHint", "RTJSON");
        content.put("richtextMedia", JSONObject.NULL);
        content.put("translationInfo", JSONObject.NULL);
        return content;
    }

    /** The author as the archive saw them. {@link JSONObject#NULL}: it saw none, or a name that is none. */
    private static Object author(Thing thing) throws Exception {
        if (!ArcticShift.isUserName(thing.author)) return JSONObject.NULL;
        JSONObject author = new JSONObject();
        author.put("__typename", "Redditor");
        // The app insists on an id and takes an empty one. From an empty one it does what it
        // does for an account it knows nothing of: it picks one of its own pictures.
        author.put("id", thing.authorId != null ? thing.authorId : "");
        author.put("name", thing.author);
        author.put("isBlocked", false);
        author.put("isCakeDayNow", false);
        author.put("attributes", JSONObject.NULL);
        author.put("iconSmall", JSONObject.NULL);
        author.put("snoovatarIcon", JSONObject.NULL);
        author.put("profile", JSONObject.NULL);
        author.put("accountType", JSONObject.NULL);
        author.put("isPremiumAvatarTreatment", false);
        return author;
    }

    /** The words a community shows next to a name. {@link JSONObject#NULL} for none. */
    private static Object flair(String words) throws Exception {
        if (words.isEmpty()) return JSONObject.NULL;
        JSONObject flair = new JSONObject();
        flair.put("__typename", "AuthorFlair");
        flair.put("text", words);
        flair.put("richtext", JSONObject.NULL);
        flair.put("textColor", "DARK");
        flair.put("template", new JSONObject().put("id", JSONObject.NULL).put("backgroundColor", JSONObject.NULL));
        return flair;
    }

    private String permalink(String id) {
        if (address != null) return address + id + "/";
        // An address Reddit takes for any comment of any post.
        if (post != null) return "/comments/" + post + "/_/" + id + "/";
        return "";
    }

    // ---- a comment by an account that is gone ----------------------------------------------------

    /** Gives a comment whose author's account is deleted the name the archive saw it under. */
    private boolean name(Splice splice, Entry entry, Thing thing) throws Exception {
        int[] author = JsonText.member(text, entry.node, "authorInfo");
        Object name = author(thing);
        if (author == null || name == JSONObject.NULL) return false;
        splice.put(author, name.toString());
        mark(splice, entry, DELETED_ACCOUNT);
        return true;
    }

    /**
     * Puts words next to the author's name, where a community's words for the author go.
     * If the author has such words, ours are put in front of them.
     */
    private boolean mark(Splice splice, Entry entry, String words) throws Exception {
        int[] flair = JsonText.member(text, entry.node, "authorFlair");
        if (flair == null) return false;
        if (!isObject(text, flair)) {
            if (!JsonText.isNull(text, flair)) return false;
            splice.put(flair, flair(words).toString());
            return true;
        }
        int[] plain = JsonText.member(text, flair, "text");
        if (plain == null) return false;
        String theirs = string(text, plain);
        boolean none = theirs == null || theirs.trim().isEmpty();

        // The app draws the pieces if there are any, and the plain words otherwise.
        int[] rich = JsonText.member(text, flair, "richtext");
        Object stored = rich == null ? null : value(text, rich);
        if (stored instanceof String && !((String) stored).trim().isEmpty()) {
            JSONArray pieces;
            try {
                pieces = new JSONArray((String) stored);
            } catch (Exception e) {
                return false;
            }
            JSONArray out = new JSONArray();
            out.put(new JSONObject().put("e", "text").put("t", pieces.length() == 0 ? words : words + " \u00B7 "));
            for (int i = 0; i < pieces.length(); i++) out.put(pieces.get(i));
            splice.put(rich, JSONObject.quote(out.toString()));
        }
        splice.put(plain, JSONObject.quote(none ? words : words + " \u00B7 " + theirs));
        return true;
    }

    // ---- a comment that was edited ---------------------------------------------------------------

    /**
     * Puts the text the archive has below the text of today, if the two differ and the
     * archive first looked before the text was last changed. If it looked afterwards, its
     * text is the one of today, and whatever differs is a matter of how the two are written
     * down.
     */
    private boolean earlier(Splice splice, Entry entry, Thing thing) throws Exception {
        if (Fate.isPlaceholder(thing.body)) return false;
        String edited = string(text, JsonText.member(text, entry.node, "editedAt"));
        long changed;
        try {
            changed = Times.parse(edited);
        } catch (RuntimeException e) {
            return false;
        }
        if (thing.retrieved <= 0 || thing.retrieved >= changed) return false;
        int[] content = JsonText.member(text, entry.node, "content");
        if (!isObject(text, content)) return false;
        String now = string(text, JsonText.member(text, content, "markdown"));
        if (now == null || same(now, thing.body)) return false;
        int[] rich = JsonText.member(text, content, "richtext");
        Object stored = rich == null ? null : value(text, rich);
        if (!(stored instanceof String)) return false;
        JSONObject document;
        try {
            document = new JSONObject((String) stored);
        } catch (Exception e) {
            return false;
        }
        JSONArray blocks = document.optJSONArray("document");
        if (blocks == null) return false;

        blocks.put(new JSONObject().put("e", "hr"));
        blocks.put(RichText.note(seen(thing)));
        JSONArray before = RichText.blocksOf(null, thing.body);
        for (int i = 0; i < before.length(); i++) blocks.put(before.get(i));
        splice.put(rich, JSONObject.quote(document.toString()));
        return true;
    }

    /**
     * The line above the earlier text. It says when the archive first looked, which is
     * all that is known: its text is from that look, or, for a comment that was gone at
     * that look and back at the next, from a day and a half later.
     */
    static String seen(Thing thing) {
        long after = thing.retrieved - thing.created;
        if (after < 0) return "Earlier text, from the archive:";
        String span;
        if (after < 90) span = after <= 1 ? "a second" : after + " seconds";
        else if (after < 90 * 60) span = Math.round(after / 60.0) + " minutes";
        else if (after < 36 * 3600) span = Math.round(after / 3600.0) + " hours";
        else span = Math.round(after / 86400.0) + " days";
        return "Earlier text, from the archive, which first saw this comment " + span + " after it was posted:";
    }

    /**
     * Whether two texts are the same words. The archive stores a text with some of its
     * characters written as HTML entities, sometimes twice over, and line ends and
     * spaces differ between the two ways Reddit hands a text out.
     */
    static boolean same(String one, String other) {
        return words(one).equals(words(other));
    }

    private static String words(String stored) {
        String plain = Text.unescape(Text.unescape(stored));
        StringBuilder out = new StringBuilder(plain.length());
        boolean space = false;
        for (int i = 0; i < plain.length(); i++) {
            char c = plain.charAt(i);
            if (c <= ' ' || c == 0x7f || c == '\u200b' || c == '\u00a0') {
                space = out.length() > 0;
                continue;
            }
            if (space) out.append(' ');
            space = false;
            out.append(c);
        }
        return out.toString();
    }

    // ---- reading ---------------------------------------------------------------------------------

    private static boolean isObject(String text, int[] range) {
        return range != null && range[0] < text.length() && text.charAt(range[0]) == '{';
    }

    /** The JSON value in a range. Null: there is no range, or nothing in it that can be read. */
    private static Object value(String text, int[] range) {
        if (range == null) return null;
        try {
            return new JSONTokener(text.substring(range[0], range[1])).nextValue();
        } catch (Exception e) {
            return null;
        }
    }

    /** A text in a range. Null: there is none there. */
    private static String string(String text, int[] range) {
        if (range == null || text.charAt(range[0]) != '"') return null;
        Object value = value(text, range);
        return value instanceof String ? (String) value : null;
    }

    /** An id without what stands in front of it. Null: it is not an id of that kind. */
    private static String bare(String full, String prefix) {
        if (full == null || !full.startsWith(prefix)) return null;
        String id = full.substring(prefix.length());
        return Thing.isNumber(id) ? id : null;
    }
}
