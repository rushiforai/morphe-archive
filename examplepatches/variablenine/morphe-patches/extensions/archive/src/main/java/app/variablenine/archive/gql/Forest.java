package app.variablenine.archive.gql;

import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.variablenine.archive.core.Switches;
import app.variablenine.archive.core.Switches.Switch;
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
        /** Where the whole entry is in the text. Null: it is not one that is understood. */
        int[] tree;
        /** A line that stands for answers that are not loaded. */
        boolean more;
        /** How many answers Reddit counts under it. -1: it does not say. */
        int children = -1;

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
    /** Where the list of entries is in the text. */
    private int[] trees;
    /** The answer is about a post's comments, and not about one comment and what answers it. */
    private boolean ofPost;
    /** Whether Reddit says that more of the post's comments follow. Null: it does not say. */
    private Boolean follows;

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
        boolean ofPost = isObject(text, post);
        if (ofPost) {
            list = JsonText.member(text, post, "commentForest");
        } else {
            int[] comment = JsonText.member(text, data, "commentById");
            if (!isObject(text, comment)) return null;
            post = JsonText.member(text, comment, "postInfo");
            list = JsonText.member(text, comment, "children");
        }
        if (!isObject(text, list)) return null;
        int[] all = JsonText.member(text, list, "trees");
        List<int[]> trees = JsonText.elements(text, all);
        if (trees == null) return null;

        String postId = null;
        Boolean mature = null;
        if (isObject(text, post)) {
            postId = bare(string(text, JsonText.member(text, post, "id")), "t3_");
            Object marked = value(text, JsonText.member(text, post, "isNsfw"));
            if (marked instanceof Boolean) mature = (Boolean) marked;
        }
        Forest forest = new Forest(text, postId, mature);
        forest.trees = all;
        forest.ofPost = ofPost;
        int[] page = JsonText.member(text, list, "pageInfo");
        if (isObject(text, page)) {
            Object follows = value(text, JsonText.member(text, page, "hasNextPage"));
            if (follows instanceof Boolean) forest.follows = (Boolean) follows;
        }
        for (int[] tree : trees) forest.entries.add(forest.entry(tree));
        forest.nameGaps();
        forest.limit();
        return forest;
    }

    /** What was switched off is not looked for from here on, and so not asked about. */
    private void limit() {
        boolean comments = Switches.on(Switch.COMMENTS);
        boolean names = Switches.on(Switch.NAMES);
        boolean edits = Switches.on(Switch.EDITS);
        if (comments && names && edits) return;
        for (Entry entry : entries) {
            if (!comments) {
                entry.gap = false;
                entry.textless = false;
            }
            if (!names) {
                entry.nameless = false;
                entry.suspended = false;
            }
            if (!edits) entry.edited = false;
        }
    }

    private Entry entry(int[] tree) {
        if (!isObject(text, tree)) return new Entry(null, 0, null);
        Object depth = value(text, JsonText.member(text, tree, "depth"));
        int[] node = JsonText.member(text, tree, "node");
        Entry entry = new Entry(isObject(text, node) ? node : null,
                depth instanceof Number ? Math.max(0, ((Number) depth).intValue()) : 0,
                string(text, JsonText.member(text, tree, "parentId")));
        entry.tree = tree;
        entry.more = isObject(text, JsonText.member(text, tree, "more"));
        Object children = value(text, JsonText.member(text, tree, "childCount"));
        if (children instanceof Number) entry.children = ((Number) children).intValue();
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

    // ---- comments Reddit no longer lists at all ----------------------------------------------------

    /**
     * Every comment this answer has an entry for, without t1_: the ones it shows, and the
     * gaps as far as it is known which comments they are.
     */
    public Set<String> listed() {
        Set<String> ids = new HashSet<>();
        for (Entry entry : entries) {
            if (entry.id != null) ids.add(entry.id);
        }
        return ids;
    }

    /**
     * The comments under which this answer lists every answer Reddit shows anyone: no
     * line stands under them for answers that are not loaded, and Reddit counts no more
     * answers under them than are here. A comment that answers one of these and is not
     * here is one Reddit no longer lists.
     *
     * @param first whether this is the start of a post's comments, not narrowed down to
     *              some of them. Only then can all of the post's own answers be here.
     * @return ids without t1_, and the empty text for the post itself
     */
    public Set<String> complete(boolean first) {
        Set<String> open = new HashSet<>();
        boolean topOpen = false;
        for (int i = 0; i < entries.size(); i++) {
            Entry more = entries.get(i);
            if (!more.more) continue;
            if (more.depth == 0) topOpen = true;
            String named = bare(more.parent, "t1_");
            if (named != null) open.add(named);
            // And whatever it stands under, should it name something else.
            for (int j = i - 1; j >= 0; j--) {
                Entry above = entries.get(j);
                if (above.depth >= more.depth) continue;
                if (above.id != null) open.add(above.id);
                break;
            }
        }
        Set<String> complete = new HashSet<>();
        for (int i = 0; i < entries.size(); i++) {
            Entry entry = entries.get(i);
            if (entry.id == null || entry.more || open.contains(entry.id)) continue;
            int below = 0;
            for (int j = i + 1; j < entries.size() && entries.get(j).depth > entry.depth; j++) below++;
            if (entry.children > below) continue;
            complete.add(entry.id);
        }
        if (first && ofPost && !topOpen && Boolean.FALSE.equals(follows)) complete.add("");
        return complete;
    }

    /** What a comment answers: the id of a comment without t1_, the empty text for the post. Null: not known. */
    private static String answers(Thing thing) {
        if (thing.parentId == null) return null;
        return thing.parentId.startsWith("t3_") ? "" : bare(thing.parentId, "t1_");
    }

    /**
     * Of the comments the archive has of a post, the ones to ask Reddit about: they are
     * not listed, and what they answer is. First the ones that would be here if Reddit
     * still showed them: they answer something under which everything is listed
     * ({@link #complete}), or one of these comments. Then the ones that may just not be
     * loaded yet. Whether a comment is gone is for Reddit to say, of each of them.
     *
     * @param listed   what Reddit lists, and the empty text if the start of the post's
     *                 comments was seen
     * @param complete under what everything Reddit shows is listed
     * @param known    what Reddit was asked about already
     * @param most     no more than this many. The oldest first, in both halves.
     */
    public static List<Thing> missing(List<Thing> archive, Set<String> listed, Set<String> complete,
                                      Set<String> known, int most) {
        List<Thing> byAge = new ArrayList<>(archive);
        Collections.sort(byAge, new Comparator<Thing>() {
            @Override
            public int compare(Thing one, Thing other) {
                return Long.compare(one.created, other.created);
            }
        });
        List<Thing> missing = new ArrayList<>();
        Set<String> picked = new HashSet<>();
        for (int round = 0; round < 2; round++) {
            for (Thing thing : byAge) {
                if (missing.size() >= most) return missing;
                if (thing.post || listed.contains(thing.id) || known.contains(thing.id)) continue;
                if (picked.contains(thing.id) || Fate.isPlaceholder(thing.body)) continue;
                String answers = answers(thing);
                if (answers == null) continue;
                boolean here = complete.contains(answers) || picked.contains(answers);
                if (!here && (round == 0 || !listed.contains(answers))) continue;
                picked.add(thing.id);
                missing.add(thing);
            }
        }
        return missing;
    }

    /** A comment Reddit no longer lists, and what Reddit says became of it. */
    public static final class Leaf {
        public final Thing thing;
        final String words;

        private Leaf(Thing thing, String words) {
            this.thing = thing;
            this.words = words;
        }

        /**
         * @param said what Reddit returned when it was asked about the comment by its
         *             id. Null: nothing, in an answer that is all there.
         * @return null if Reddit shows the comment to whoever asks, or what it says is not understood
         */
        public static Leaf of(Thing thing, JSONObject said) {
            String words = Fate.unlisted(said);
            return words == null ? null : new Leaf(thing, words);
        }
    }

    /**
     * Puts comments that Reddit no longer lists back under what they answered, behind
     * the answers Reddit lists there: nothing says where among them they stood.
     *
     * @param first whether this is the start of a post's comments. Only there are the
     *              ones that answered the post itself put in.
     * @return how many were put in
     */
    private int add(Splice splice, List<Leaf> leaves, boolean first) throws Exception {
        if (leaves.isEmpty() || trees == null) return 0;
        Set<String> listed = listed();
        Map<String, Integer> at = new HashMap<>();
        for (int i = 0; i < entries.size(); i++) {
            Entry entry = entries.get(i);
            if (entry.id != null && !entry.more && entry.tree != null) at.put(entry.id, i);
        }
        Map<String, List<Leaf>> under = new LinkedHashMap<>();
        Set<String> ours = new HashSet<>();
        for (Leaf leaf : leaves) {
            String answers = answers(leaf.thing);
            if (answers == null || listed.contains(leaf.thing.id) || !ours.add(leaf.thing.id)) continue;
            List<Leaf> group = under.get(answers);
            if (group == null) under.put(answers, group = new ArrayList<>());
            group.add(leaf);
        }

        int added = 0;
        List<Object[]> puts = new ArrayList<>();
        for (Map.Entry<String, List<Leaf>> group : under.entrySet()) {
            String answers = group.getKey();
            // Written together with the one of ours it answers.
            if (ours.contains(answers)) continue;
            int depth;
            String parent;
            // The entries among which the new ones go: from, to and not including.
            int from;
            int to;
            if (answers.isEmpty()) {
                if (!first || !ofPost) continue;
                depth = 0;
                parent = null;
                for (Entry entry : entries) {
                    if (entry.depth == 0 && !entry.more && entry.parent != null) parent = entry.parent;
                }
                from = 0;
                to = entries.size();
            } else {
                Integer index = at.get(answers);
                if (index == null) continue;
                depth = entries.get(index).depth + 1;
                parent = "t1_" + answers;
                from = index + 1;
                to = from;
                while (to < entries.size() && entries.get(to).depth >= depth) to++;
            }
            // In front of the line for answers that are not loaded, which the app expects last.
            int line = -1;
            for (int i = from; i < to; i++) {
                if (entries.get(i).more && entries.get(i).depth == depth) line = i;
            }
            StringBuilder written = new StringBuilder();
            int count = entries(written, group.getValue(), depth, parent, under, new HashSet<String>());
            if (count == 0) continue;
            int where;
            if (line >= 0) {
                if (entries.get(line).tree == null) continue;
                where = entries.get(line).tree[0];
                written.append(',');
            } else if (to == 0) {
                // No entry at all: into the empty list.
                if (text.charAt(trees[0]) != '[') continue;
                where = trees[0] + 1;
            } else {
                if (entries.get(to - 1).tree == null) continue;
                where = entries.get(to - 1).tree[1];
                written.insert(0, ',');
            }
            puts.add(new Object[]{where, depth, written});
            added += count;
        }
        // Two groups can end at the same place: the answers to the last comment of a
        // list and what follows that comment one step further out. The deeper ones go first.
        Collections.sort(puts, new Comparator<Object[]>() {
            @Override
            public int compare(Object[] one, Object[] other) {
                int byPlace = Integer.compare((Integer) one[0], (Integer) other[0]);
                return byPlace != 0 ? byPlace : Integer.compare((Integer) other[1], (Integer) one[1]);
            }
        });
        for (Object[] put : puts) {
            int where = (Integer) put[0];
            splice.put(new int[]{where, where}, (CharSequence) put[2]);
        }
        return added;
    }

    /** Writes entries for some comments, each followed by the ones of ours that answer it. */
    private int entries(StringBuilder out, List<Leaf> leaves, int depth, String parent,
                        Map<String, List<Leaf>> under, Set<String> seen) throws Exception {
        int count = 0;
        for (Leaf leaf : leaves) {
            // A chain that is deeper than any comments are is not one.
            if (depth > 50 || !seen.add(leaf.thing.id)) continue;
            JSONObject entry = new JSONObject();
            entry.put("depth", depth);
            entry.put("more", JSONObject.NULL);
            entry.put("parentId", parent == null ? JSONObject.NULL : parent);
            entry.put("node", node(leaf.thing, leaf.words, null));
            entry.put("childCount", 0);
            if (out.length() > 0) out.append(',');
            out.append(entry);
            count++;
            List<Leaf> answers = under.get(leaf.thing.id);
            if (answers != null) count += entries(out, answers, depth + 1, "t1_" + leaf.thing.id, under, seen);
        }
        return count;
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
        /** Comments Reddit no longer lists, put back under what they answered. */
        public int added;
    }

    /**
     * @param things what the archive has, by id without t1_. Without the comments that are
     *               not to be shown to whoever is looking.
     */
    public Written write(Map<String, Thing> things) throws Exception {
        return write(things, Collections.<Leaf>emptyList(), false);
    }

    /**
     * @param leaves comments Reddit no longer lists under this post, as far as that is known
     * @param first  whether this is the start of the post's comments
     */
    public Written write(Map<String, Thing> things, List<Leaf> leaves, boolean first) throws Exception {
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
            if (entry.suspended) changed |= mark(text, splice, entry.node, SUSPENDED_ACCOUNT);
            if (thing == null) continue;
            if (entry.nameless && name(text, splice, entry.node, thing)) written.named++;
            if (entry.edited && earlier(splice, entry, thing)) written.earlier++;
        }
        written.added = add(splice, leaves, first);
        if (changed || written.restored + written.named + written.earlier + written.added > 0) {
            written.text = splice.done();
        }
        return written;
    }

    // ---- a gap, and a comment without its text ---------------------------------------------------

    /** Puts the archive's comment where Reddit shows a gap. */
    private boolean fill(Splice splice, Entry entry, Thing thing) throws Exception {
        String words = Fate.inPlace(string(text, JsonText.member(text, entry.node, "removedByCategory")),
                false, false, null);
        String created = string(text, JsonText.member(text, entry.node, "createdAt"));
        splice.put(entry.node, node(thing, words, created).toString());
        return true;
    }

    /**
     * A comment from the archive, as the app reads a comment of Reddit's.
     *
     * @param words   what became of it, which goes in front of its text
     * @param created Reddit's own word for when it was made, where it gave one. Null: the archive's.
     */
    private JSONObject node(Thing thing, String words, String created) throws Exception {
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
        return node;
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

    /**
     * Gives a comment whose author's account is deleted the name the archive saw it under.
     * A post on its own page is written the same way, and is given its name here too.
     *
     * @param node where the comment or the post is in the text
     */
    static boolean name(String text, Splice splice, int[] node, Thing thing) throws Exception {
        int[] author = JsonText.member(text, node, "authorInfo");
        Object name = author(thing);
        if (author == null || name == JSONObject.NULL) return false;
        splice.put(author, name.toString());
        mark(text, splice, node, DELETED_ACCOUNT);
        return true;
    }

    /**
     * Puts words next to the author's name, where a community's words for the author go.
     * If the author has such words, ours are put in front of them.
     */
    static boolean mark(String text, Splice splice, int[] node, String words) throws Exception {
        int[] flair = JsonText.member(text, node, "authorFlair");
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
     * The line above the earlier text, of a comment or of a post. It says when the archive
     * first looked, which is all that is known: its text is from that look, or, for a comment
     * that was gone at that look and back at the next, from a day and a half later.
     */
    static String seen(Thing thing) {
        long after = thing.retrieved - thing.created;
        if (after < 0) return "Earlier text, from the archive:";
        String span;
        if (after < 90) span = after <= 1 ? "a second" : after + " seconds";
        else if (after < 90 * 60) span = Math.round(after / 60.0) + " minutes";
        else if (after < 36 * 3600) span = Math.round(after / 3600.0) + " hours";
        else span = Math.round(after / 86400.0) + " days";
        return "Earlier text, from the archive, which first saw this " + (thing.post ? "post " : "comment ") + span
                + " after it was posted:";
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
