package app.variablenine.archive.gql;

import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.util.List;

import app.variablenine.archive.core.Switches;
import app.variablenine.archive.core.Switches.Switch;
import app.variablenine.archive.core.Text;
import app.variablenine.archive.core.Times;
import app.variablenine.archive.shift.ArcticShift;
import app.variablenine.archive.shift.Thing;

/**
 * Reddit's answer to the question a post's page asks about its post, where the post is
 * there and its text is not: taken down or deleted, with nothing or a "[removed]" where
 * the text was. The archive's text is put in that place, under a line that says what
 * Reddit says became of the post.
 *
 * <p>Nothing else of the answer is touched. The post stays marked as Reddit marks it,
 * so the app goes on saying that it was removed.</p>
 *
 * <p>Three more things are read, each on its own or together with the others. A post
 * that has its text and was edited: the text the archive has from before the change is
 * put below Reddit's, which stays as it is. A post that is up, by an account that is
 * deleted since: it gets the name the archive saw it under, with words next to it that
 * say so. And a post by a suspended account, which Reddit still names: it gets words
 * next to the name, for which nobody is asked.</p>
 *
 * <p>Left alone: a post Reddit answers about with a note that it is deleted
 * ({@code DeletedSubredditPost}, {@code DeletedProfilePost}) instead of with the post.
 * The app writes the text of such a note itself, and a post would have to be made up
 * whole in its place.</p>
 */
public final class PostText {

    /** The question. The app asks it about many posts at once as well; those answers are not read here. */
    public static final String OPERATION = "PostsByIds";

    private final String text;
    /** Where the post is. */
    private final int[] node;

    /** The post's id, without t3_. */
    public final String id;
    /** Whether Reddit marks the post or its community as mature. Null: it does not say. */
    public final Boolean mature;

    // What follows is found while the answer is read, and not changed afterwards.

    /** The text is gone: none, or one of Reddit's words for it. */
    private boolean gone;
    /** The text is there and was changed. */
    private boolean edited;
    /** Reddit says that the author's account is deleted. */
    private boolean nameless;
    /** Reddit says that the author's account is suspended. */
    private boolean suspended;

    /** Where the value of the post's {@code content} is. */
    private int[] content;
    /** Reddit's word for who took the post down. Null: it says none. */
    private String category;
    /** What Reddit has where the text is: the text, or what it left of it. Null: nothing. */
    private String left;
    /** What Reddit sends of the pictures in the text, as JSON. It is kept. */
    private String media;
    /** Whether Reddit names the author. */
    private boolean named;
    /** For an edited post: where the text is that the app draws. */
    private int[] rich;
    /** For an edited post: when Reddit says the text was last changed, in seconds. */
    private long changed;

    /** Whether the last {@link #write} put a text where none was. */
    private boolean filled;

    private PostText(String text, int[] node, String id, Boolean mature) {
        this.text = text;
        this.node = node;
        this.id = id;
        this.mature = mature;
    }

    /** Whether the post's text is gone. Only then is something missing that can be seen to be missing. */
    public boolean gone() {
        return gone;
    }

    /** Whether this is a post with its text, which was edited. */
    public boolean edited() {
        return edited;
    }

    /** Whether the archive has to be asked: for a text, an earlier text or a name. */
    public boolean asks() {
        return gone || edited || nameless;
    }

    /** Whether the last {@link #write} put the archive's text where the post's was gone. */
    public boolean filled() {
        return filled;
    }

    /**
     * @param text Reddit's answer
     * @return null unless the answer is about one post, which is there, and something about
     * it can be added: its text is gone, it was edited, or its author's account is deleted
     * or suspended
     */
    public static PostText read(String text) {
        JsonText.check(text);
        List<int[]> posts = JsonText.elements(text, JsonText.find(text, "data", "postsInfoByIds"));
        if (posts == null || posts.size() != 1) return null;
        int[] post = posts.get(0);
        if (!isObject(text, post)) return null;
        String type = string(text, JsonText.member(text, post, "__typename"));
        if (type == null || type.startsWith("Deleted") || type.startsWith("Unavailable")) return null;
        String id = bare(string(text, JsonText.member(text, post, "id")));
        if (id == null) return null;

        PostText read = new PostText(text, post, id, mature(text, post));
        read.author();
        read.body();
        // Where the text is gone, Reddit's word about the author says no more than that:
        // it shows no author for a post its author deleted, whatever became of the account.
        // The name then goes in front of the text (fill).
        if (read.gone) read.nameless = false;
        if (!read.gone && !read.edited && !read.nameless && !read.suspended) return null;
        // What was switched off is not looked for from here on, and so not asked about.
        if (!Switches.on(Switch.POST_TEXT)) read.gone = false;
        if (!Switches.on(Switch.EDITS)) read.edited = false;
        if (!Switches.on(Switch.NAMES)) {
            read.nameless = false;
            read.suspended = false;
        }
        return read;
    }

    /** What Reddit says of the author. */
    private void author() {
        int[] author = JsonText.member(text, node, "authorInfo");
        if (!isObject(text, author)) return;
        String type = string(text, JsonText.member(text, author, "__typename"));
        String name = string(text, JsonText.member(text, author, "name"));
        named = "Redditor".equals(type) && ArcticShift.isUserName(name);
        nameless = "DeletedRedditor".equals(type);
        suspended = "UnavailableRedditor".equals(type);
    }

    /** What Reddit says of the text. */
    private void body() {
        // No word about the text at all: not the question that is known here.
        int[] content = JsonText.member(text, node, "content");
        if (content == null) return;

        String left = null;
        String media = null;
        if (isObject(text, content)) {
            int[] markdown = JsonText.member(text, content, "markdown");
            left = string(text, markdown);
            // A text that is there is Reddit's to show, whatever else it says about the post.
            // What can be added is what it said before it was changed.
            if (left == null ? markdown != null && !JsonText.isNull(text, markdown) : !Fate.isPlaceholder(left)) {
                if (left != null) changedText(content, left);
                return;
            }
            int[] kept = JsonText.member(text, content, "richtextMedia");
            if (kept != null) media = text.substring(kept[0], kept[1]);
        } else if (!JsonText.isNull(text, content)) {
            return;
        }
        String category = string(text, JsonText.member(text, node, "removedByCategory"));
        boolean placeholder = left != null && !left.trim().isEmpty();
        // A post without a text that nobody took down is a post without a text.
        if (category == null && !placeholder) return;

        this.gone = true;
        this.content = content;
        this.category = category;
        this.left = left;
        this.media = media;
    }

    /** A post with its text. Taken only if Reddit says when it was edited and sends a text to draw. */
    private void changedText(int[] content, String now) {
        long changed;
        try {
            changed = Times.parse(string(text, JsonText.member(text, node, "editedAt")));
        } catch (RuntimeException e) {
            return;
        }
        int[] rich = JsonText.member(text, content, "richtext");
        if (string(text, rich) == null) return;
        this.edited = true;
        this.content = content;
        this.left = now;
        this.rich = rich;
        this.changed = changed;
    }

    private static Boolean mature(String text, int[] post) {
        Object marked = value(text, JsonText.member(text, post, "isNsfw"));
        Object place = null;
        int[] subreddit = JsonText.member(text, post, "subreddit");
        if (isObject(text, subreddit)) place = value(text, JsonText.member(text, subreddit, "isNsfw"));
        if (Boolean.TRUE.equals(marked) || Boolean.TRUE.equals(place)) return Boolean.TRUE;
        return marked instanceof Boolean ? (Boolean) marked : null;
    }

    /**
     * @param post what the archive has of the post. Null: nothing, or it was not asked.
     * @return the answer with what can be added to it. Null: nothing can, and the answer
     * stays as it is.
     */
    public String write(Thing post) throws Exception {
        filled = false;
        Splice splice = new Splice(text);
        boolean any = false;
        // Reddit says this itself. The words next to the name need nobody's answer.
        if (suspended) any |= Forest.mark(text, splice, node, Forest.SUSPENDED_ACCOUNT);
        if (post != null && post.post && id.equals(post.id)) {
            if (nameless) any |= Forest.name(text, splice, node, post);
            if (gone) {
                filled = fill(splice, post);
                any |= filled;
            } else if (edited) {
                any |= earlier(splice, post);
            }
        }
        return any ? splice.done() : null;
    }

    /** Puts the archive's text where the post's is gone. */
    private boolean fill(Splice splice, Thing post) throws Exception {
        String stored = post.selftext;
        // Taken down before the archive looked: it has the same nothing that Reddit has.
        // The same goes for a post that never had a text: a picture, a link.
        if (stored == null || stored.trim().isEmpty() || Fate.isPlaceholder(stored)) return false;

        String label = "[" + Fate.inPlace(category, false, false, left) + "]";
        String note = label + " Text from the archive.";
        // Whose it was, where Reddit no longer says. Written the way a name is written in
        // a text, which the app shows as a name that can be tapped.
        String by = !named && ArcticShift.isUserName(post.author) ? "Posted by u/" + post.author : null;

        JSONObject written = new JSONObject();
        written.put("markdown", Text.unescape(stored));
        // What the app draws. It reads it from a text, not from an object.
        written.put("richtext", RichText.document(note, by == null ? stored : by + "\n\n" + stored));
        written.put("html", html(by == null ? note : note + " " + by + ".", Text.unescape(stored)));
        written.put("richtextMedia", media == null ? JSONObject.NULL : new JSONTokener(media).nextValue());
        written.put("preview", label + " " + Text.preview(stored));
        splice.put(content, written.toString());
        return true;
    }

    /**
     * Puts the archive's text below Reddit's, under a line that says where it is from.
     * The rule is the one for an edited comment ({@link Forest}): only if the archive
     * first looked before the text was last changed, and only if its words differ.
     */
    private boolean earlier(Splice splice, Thing post) throws Exception {
        String stored = post.selftext;
        if (stored == null || stored.trim().isEmpty() || Fate.isPlaceholder(stored)) return false;
        if (post.retrieved <= 0 || post.retrieved >= changed) return false;
        if (Forest.same(left, stored)) return false;
        JSONObject document;
        try {
            document = new JSONObject(string(text, rich));
        } catch (Exception e) {
            return false;
        }
        JSONArray blocks = document.optJSONArray("document");
        if (blocks == null) return false;

        blocks.put(new JSONObject().put("e", "hr"));
        blocks.put(RichText.note(Forest.seen(post)));
        JSONArray before = RichText.blocksOf(null, stored);
        for (int i = 0; i < before.length(); i++) blocks.put(before.get(i));
        splice.put(rich, JSONObject.quote(document.toString()));
        return true;
    }

    /**
     * The text for whatever part of the app shows a post from HTML: the words as they
     * were typed, a paragraph for each, the marks of markdown left as they are.
     */
    static String html(String note, String markdown) {
        StringBuilder out = new StringBuilder(markdown.length() + 128);
        out.append("<div class=\"md\"><p><em>");
        escape(out, note);
        out.append("</em></p>");
        for (String paragraph : markdown.split("\\n[ \\t]*\\n")) {
            String words = paragraph.trim();
            if (words.isEmpty()) continue;
            out.append("\n<p>");
            escape(out, words);
            out.append("</p>");
        }
        return out.append("\n</div>").toString();
    }

    private static void escape(StringBuilder out, String words) {
        for (int i = 0; i < words.length(); i++) {
            char c = words.charAt(i);
            if (c == '&') out.append("&amp;");
            else if (c == '<') out.append("&lt;");
            else if (c == '>') out.append("&gt;");
            else if (c == '"') out.append("&quot;");
            else if (c == '\n') out.append("<br/>\n");
            else if (c >= ' ' || c == '\t') out.append(c);
        }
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

    /** A post's id without t3_. Null: it is not one. */
    private static String bare(String full) {
        if (full == null || !full.startsWith("t3_")) return null;
        String id = full.substring(3);
        return Thing.isNumber(id) ? id : null;
    }
}
