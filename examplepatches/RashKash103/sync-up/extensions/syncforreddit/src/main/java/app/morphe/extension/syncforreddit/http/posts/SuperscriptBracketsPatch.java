package app.morphe.extension.syncforreddit.http.posts;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.Iterator;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.requests.PatchedditInterceptor;
import okhttp3.HttpUrl;
import okhttp3.MediaType;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Draws a superscript holding brackets as the brackets, rather than as broken characters.
 *
 * <p><b>Sync's markdown mishandles a backslash escape inside `^( … )` and nowhere else.</b>
 * Measured against a device, one shape per line of one post's words:
 *
 * <table>
 *   <tr><th>written</th><th>drawn</th></tr>
 *   <tr><td>`^(\[2\])`</td><td>`\2])` — the `[` eaten, the `\` kept, the `)` leaked</td></tr>
 *   <tr><td>`[^(\[2\])](url)`</td><td>`\2])`, superscripted and linked</td></tr>
 *   <tr><td>`\[2\]`</td><td>`[2]`</td></tr>
 *   <tr><td>`[\[2\]](url)`</td><td>`[2]`, linked, <i>not</i> superscripted</td></tr>
 *   <tr><td>`[^([2])](url)`</td><td>`[2]`, superscripted and linked</td></tr>
 *   <tr><td>`[a \(b\) c](url)`</td><td>`a (b) c`</td></tr>
 * </table>
 *
 * <p>So an escape is read correctly everywhere but inside a superscript, and a bracket that was
 * never escaped is read correctly everywhere — inside a superscript, inside a link's words, and
 * in both at once. The whole of the correction is therefore to take the backslash off a bracket
 * that is inside a superscript, which leaves every other escape exactly as the reader wrote it.
 *
 * <p><b>What a reader meets is a Wikipedia citation.</b> Reddit carries them as
 * `[^(\[2\])](https://en.wikipedia.org/…)` — a superscript `[2]` that is also a link — and they
 * arrive in anything copied out of an article, which is most of r/wikipedia and a good deal
 * besides. Drawn as `\2])` it reads as the patches having eaten part of the sentence, which is
 * how it was reported.
 *
 * <p><b>Only brackets, and that is deliberate.</b> Unescaping anything else would change what
 * the words say: `\*` inside a superscript is a reader asking for an asterisk, and handing Sync
 * a bare `*` asks for emphasis instead. Brackets are the one pair measured to be read correctly
 * without their escape, and the one pair a citation is written with.
 *
 * @noinspection unused
 */
public class SuperscriptBracketsPatch extends PatchedditInterceptor {
    /** What opens a superscript that may hold several words. */
    private static final String OPENS = "^(";

    /** Both fields a post or a comment keeps its own words in. */
    private static final String[] THE_WORDS = {"selftext", "body"};

    /**
     * How deep to walk a reply tree before giving up.
     *
     * <p>A thread nests as far as Reddit allows and then carries a `more` in place of the rest,
     * so this is never reached in practice; it is here so that a shape nobody has seen cannot
     * turn an answer into a stack overflow on the reader's device.
     */
    private static final int DEEP_ENOUGH = 64;

    @Override
    public boolean isPatchIncluded() {
        // Overridden by patch.
        return false;
    }

    @NonNull
    @Override
    protected Response doIntercept(@NonNull Chain chain) throws IOException {
        Request request = chain.request();
        HttpUrl url = request.url();

        if (!url.host().endsWith("reddit.com")) {
            return chain.proceed(request);
        }

        Response response = chain.proceed(request);
        if (!response.isSuccessful() || response.body() == null) {
            return response;
        }

        MediaType contentType = response.body().contentType();
        if (contentType != null && !"text".equals(contentType.type())
                && !contentType.subtype().contains("json")) {
            // What a response calls itself is not to be relied on, so anything that could carry
            // words is read; only a picture is passed over.
            return response;
        }

        String original = response.body().string();
        response.close();

        // **Asked of the whole answer before anything is parsed.** Almost nothing carries a
        // superscript at all, and a listing is a large thing to parse and write out again for
        // no change. The two characters survive into the JSON as themselves, so this is the
        // same question the rewrite below would ask, asked for the price of a scan.
        if (!original.contains(OPENS)) {
            return rebuilt(response, request, contentType, original);
        }

        try {
            String rewritten = written(original);
            return rebuilt(response, request, contentType,
                    rewritten != null ? rewritten : original);
        } catch (Throwable ex) {
            // A citation drawn as Sync draws it is a far better outcome than a thread that does
            // not arrive at all.
            Logger.printInfo(() -> "Could not correct a superscript: " + ex);
            return rebuilt(response, request, contentType, original);
        }
    }

    /**
     * @return The rewritten answer, or null where nothing in it needed correcting.
     */
    @Nullable
    static String written(String body) throws JSONException {
        if (body.isEmpty()) {
            return null;
        }
        if (body.charAt(0) == '[') {
            JSONArray listings = new JSONArray(body);
            return walk(listings, 0) ? listings.toString() : null;
        }
        if (body.charAt(0) == '{') {
            JSONObject listing = new JSONObject(body);
            return walk(listing, 0) ? listing.toString() : null;
        }
        return null;
    }

    /**
     * Rewrites every set of words anywhere in the answer.
     *
     * <p><b>By name, wherever it is, rather than by walking to where a post is known to sit.</b>
     * The same words arrive in a listing, in a thread, in a profile, in a single post asked for
     * by id, and under `replies` nested as far as the thread goes — and a comment's `body` is
     * the same markdown as a post's `selftext`. Walking the whole answer for the two names is
     * shorter than knowing all of those shapes, and cannot miss one that is added later.
     */
    private static boolean walk(Object node, int depth) throws JSONException {
        if (depth > DEEP_ENOUGH) {
            return false;
        }
        boolean changed = false;
        if (node instanceof JSONArray) {
            JSONArray items = (JSONArray) node;
            for (int i = 0; i < items.length(); i++) {
                changed |= walk(items.opt(i), depth + 1);
            }
            return changed;
        }
        if (!(node instanceof JSONObject)) {
            return false;
        }
        JSONObject object = (JSONObject) node;

        for (String name : THE_WORDS) {
            String words = object.optString(name, "");
            if (words.isEmpty() || !words.contains(OPENS)) {
                continue;
            }
            String written = write(words);
            if (!written.equals(words)) {
                object.put(name, written);
                changed = true;
            }
        }

        for (Iterator<String> names = object.keys(); names.hasNext(); ) {
            Object value = object.opt(names.next());
            if (value instanceof JSONObject || value instanceof JSONArray) {
                changed |= walk(value, depth + 1);
            }
        }
        return changed;
    }

    /**
     * Takes the backslash off a bracket that is inside a superscript.
     *
     * <p>A superscript runs from `^(` to the first `)` that is not itself escaped, which is what
     * Sync reads; anything after that is ordinary words and is left alone. Inside it, `\[` and
     * `\]` become `[` and `]`, an escaped backslash is stepped over whole so that `\\[` is left
     * as the escaped backslash it is, and every other escape is left as written.
     */
    static String write(String text) {
        int opens = text.indexOf(OPENS);
        if (opens < 0) {
            return text;
        }

        StringBuilder out = new StringBuilder(text.length());
        int from = 0;
        while (opens >= 0) {
            int closes = closing(text, opens + OPENS.length());
            if (closes < 0) {
                // Nothing closes it, so there is no superscript here and nothing to correct.
                break;
            }
            String inside = text.substring(opens + OPENS.length(), closes);
            String bare = unescapedBrackets(inside);

            // **A bracket let out next to a parenthesis could end a link's words early**, which
            // would be a worse answer than the one being corrected. Nothing real writes it, and
            // refusing it costs only that one superscript.
            if (bare.contains("](")) {
                bare = inside;
            }

            out.append(text, from, opens + OPENS.length()).append(bare);
            from = closes;
            opens = text.indexOf(OPENS, closes);
        }
        out.append(text, from, text.length());
        return out.toString();
    }

    /** @return Where the superscript opened at that point ends, or -1 where nothing closes it. */
    private static int closing(String text, int from) {
        for (int at = from; at < text.length(); at++) {
            char character = text.charAt(at);
            if (character == '\\') {
                at++;
                continue;
            }
            if (character == '\n') {
                // A superscript does not run past the end of its line, and reading on would
                // take the rest of the post into one.
                return -1;
            }
            if (character == ')') {
                return at;
            }
        }
        return -1;
    }

    private static String unescapedBrackets(String inside) {
        if (inside.indexOf('\\') < 0) {
            return inside;
        }
        StringBuilder out = new StringBuilder(inside.length());
        for (int at = 0; at < inside.length(); at++) {
            char character = inside.charAt(at);
            if (character != '\\' || at + 1 >= inside.length()) {
                out.append(character);
                continue;
            }
            char escaped = inside.charAt(at + 1);
            if (escaped == '[' || escaped == ']') {
                out.append(escaped);
            } else {
                // Including an escaped backslash, which is stepped over whole so that the
                // bracket after one is not read as having been escaped.
                out.append(character).append(escaped);
            }
            at++;
        }
        return out.toString();
    }

    private static Response rebuilt(Response response, Request request, MediaType contentType,
                                    String body) {
        return response.newBuilder()
                .request(request)
                .body(ResponseBody.create(body, contentType))
                .build();
    }
}
