package app.variablenine.archive.gql;

import org.json.JSONObject;
import org.json.JSONTokener;

import java.util.List;

import app.variablenine.archive.core.Text;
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
 * <p>Left alone: a post Reddit answers about with a note that it is deleted
 * ({@code DeletedSubredditPost}, {@code DeletedProfilePost}) instead of with the post.
 * The app writes the text of such a note itself, and a post would have to be made up
 * whole in its place.</p>
 */
public final class PostText {

    /** The question. The app asks it about many posts at once as well; those answers are not read here. */
    public static final String OPERATION = "PostsByIds";

    private final String text;
    /** Where the value of the post's {@code content} is. */
    private final int[] content;
    /** Reddit's word for who took the post down. Null: it says none. */
    private final String category;
    /** What Reddit left where the text was. Null: nothing. */
    private final String left;
    /** What Reddit sends of the pictures in the text, as JSON. It is kept. */
    private final String media;
    /** Whether Reddit names the author. */
    private final boolean named;

    /** The post's id, without t3_. */
    public final String id;
    /** Whether Reddit marks the post or its community as mature. Null: it does not say. */
    public final Boolean mature;

    private PostText(String text, int[] content, String id, Boolean mature, String category, String left,
                     String media, boolean named) {
        this.text = text;
        this.content = content;
        this.id = id;
        this.mature = mature;
        this.category = category;
        this.left = left;
        this.media = media;
        this.named = named;
    }

    /**
     * @param text Reddit's answer
     * @return null unless the answer is about one post, which is there, is gone for others,
     * and has no text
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
        // No word about the text at all: not the question that is known here.
        int[] content = JsonText.member(text, post, "content");
        if (content == null) return null;

        String left = null;
        String media = null;
        if (isObject(text, content)) {
            int[] markdown = JsonText.member(text, content, "markdown");
            left = string(text, markdown);
            // A text that is there is Reddit's to show, whatever else it says about the post.
            if (left == null ? markdown != null && !JsonText.isNull(text, markdown) : !Fate.isPlaceholder(left)) {
                return null;
            }
            int[] kept = JsonText.member(text, content, "richtextMedia");
            if (kept != null) media = text.substring(kept[0], kept[1]);
        } else if (!JsonText.isNull(text, content)) {
            return null;
        }
        String category = string(text, JsonText.member(text, post, "removedByCategory"));
        boolean placeholder = left != null && !left.trim().isEmpty();
        // A post without a text that nobody took down is a post without a text.
        if (category == null && !placeholder) return null;

        return new PostText(text, content, id, mature(text, post), category, left, media, named(text, post));
    }

    private static Boolean mature(String text, int[] post) {
        Object marked = value(text, JsonText.member(text, post, "isNsfw"));
        Object place = null;
        int[] subreddit = JsonText.member(text, post, "subreddit");
        if (isObject(text, subreddit)) place = value(text, JsonText.member(text, subreddit, "isNsfw"));
        if (Boolean.TRUE.equals(marked) || Boolean.TRUE.equals(place)) return Boolean.TRUE;
        return marked instanceof Boolean ? (Boolean) marked : null;
    }

    private static boolean named(String text, int[] post) {
        int[] author = JsonText.member(text, post, "authorInfo");
        if (!isObject(text, author)) return false;
        String type = string(text, JsonText.member(text, author, "__typename"));
        String name = string(text, JsonText.member(text, author, "name"));
        return "Redditor".equals(type) && ArcticShift.isUserName(name);
    }

    /**
     * @param post what the archive has of the post. Null: nothing.
     * @return the answer with the archive's text in it. Null: the archive has no text for
     * this post, and the answer stays as it is.
     */
    public String write(Thing post) throws Exception {
        if (post == null || !post.post || !id.equals(post.id)) return null;
        String stored = post.selftext;
        // Taken down before the archive looked: it has the same nothing that Reddit has.
        // The same goes for a post that never had a text: a picture, a link.
        if (stored == null || stored.trim().isEmpty() || Fate.isPlaceholder(stored)) return null;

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

        Splice splice = new Splice(text);
        splice.put(content, written.toString());
        return splice.done();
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
