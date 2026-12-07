package io.github.sabopura.violatv.layout;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature "Hide channels and categories from recommendations". The React Native home's feed and a category's pages
 * are drawn from the answers to a few GraphQL queries, which come through React Native's shared hooks; the feed's
 * first page alone is fetched ahead by the app and handed over as text. In those answers, the items of a listed
 * channel, and in the feed those of a listed category too, leave their list.
 *
 * Only the items of a list are looked at (an answer's edges, and the items of a shelf in the feed), each by what it
 * is about: the stream, clip or video of the item, its channel (broadcaster or owner) and its category (game). What
 * an item holds besides (a stream's collaborators or guests, say) is left alone, as is every other part of an answer.
 * How an item leaves follows how Twitch pages on: a category's streams, clips and videos page from the cursor of
 * their last edge and skip an edge with no item, so a hidden item's edge stays without its item (as Twitch hides
 * blocked channels there); the feed pages from a cursor of its own and takes an edge's item as there, so a hidden
 * item's edge goes, and a shelf left with nothing goes with it.
 */
public final class Recommendations {
    private static final int FEATURE = Features.INTERFACE_HIDE_RECOMMENDED;
    /** Home's feed, its first page (as React Native asks for it again) and its later pages: channels and categories leave. */
    static final Set<String> FEED = new HashSet<>(Arrays.asList("MwebVerticalFeedItemsQuery", "MwebDiscoveryFeedPreloadQuery"));
    /**
     * A category's own pages: they show that category, so only listed channels leave them. The clips recommended
     * there come as a feed's page; the shelf of its clips pages no further.
     */
    static final Set<String> CATEGORY_FEED = new HashSet<>(Arrays.asList("BrowseCategoryRecommendedClips"));
    static final Set<String> CATEGORY_LISTS = new HashSet<>(Arrays.asList("BrowseCategoryStreams", "BrowseCategoryClips", "BrowseCategoryVideos"));
    static final Set<String> CATEGORY_SHELF = new HashSet<>(Arrays.asList("CategoryClipsShelf"));
    /** Every query whose answer this changes, as Twitch 32.2.0's bundle names them. Search, channel pages and Following are not. */
    static final Set<String> OPERATIONS = new HashSet<>();

    static {
        OPERATIONS.addAll(FEED);
        OPERATIONS.addAll(CATEGORY_FEED);
        OPERATIONS.addAll(CATEGORY_LISTS);
        OPERATIONS.addAll(CATEGORY_SHELF);
    }

    /** The largest answer read: a page of the feed or of a category is a small part of it. */
    static final int MAX_LENGTH = 4 << 20;
    /** The most items of one list looked at: a page has tens of them. A longer list is left as it came. */
    static final int MAX_ITEMS = 1000;

    private static volatile Names lastNames;

    private Recommendations() {
    }

    /** From React Native's shared hooks (ReactAnswers): an answer's body without the hidden items. */
    static byte[] response(byte[] body) {
        try {
            Names names = names();
            if (names == null || body == null || body.length > MAX_LENGTH || !GqlAnswers.json(body)
                    || !GqlAnswers.answers(body, OPERATIONS)) return body;
            String changed = changed(new String(body, StandardCharsets.UTF_8), answer -> names.prune(answer, GqlAnswers.operation(answer)));
            return changed == null ? body : changed.getBytes(StandardCharsets.UTF_8);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return body;
        }
    }

    /**
     * Hook (ReplaceReturn of the feed's first page, fetched ahead and handed to React Native as text, both when it is
     * ready as React Native mounts and when React Native waits for it; while waiting, it is not yet text).
     */
    public static Object preload(Object page) {
        try {
            Names names = names();
            if (names == null || !(page instanceof String)) return page;
            String body = (String) page;
            if (body.length() > MAX_LENGTH || !GqlAnswers.json(body)) return page;
            // It is the feed's own answer, whether or not it still says which query it answers. The app writes the
            // query's data itself (feedItems at the top), not wrapped in "data" as a response is.
            String changed = changed(body, answer -> {
                JSONObject data = answer.optJSONObject("data");
                return names.feed(data != null ? data : answer, true);
            });
            return changed == null ? page : changed;
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return page;
        }
    }

    /** [body] with [change] made, or null when it changed nothing or [body] is no answer that can be read. */
    private static String changed(String body, GqlAnswers.Change change) {
        try {
            return GqlAnswers.each(body, change);
        } catch (JSONException | StackOverflowError broken) {
            // Cut off, or nested past what can be read: Twitch gets it as it came and decides what to do with it.
            return null;
        }
    }

    /** The lists as they are now, or null while the feature is off or both lists are empty. */
    private static Names names() {
        if (!Settings.enabled(FEATURE) || Guard.failed(FEATURE)) return null;
        String[] channels = Settings.words(Features.LIST_INTERFACE_HIDE_RECOMMENDED_CHANNELS);
        String[] categories = Settings.words(Features.LIST_INTERFACE_HIDE_RECOMMENDED_CATEGORIES);
        if (channels.length == 0 && categories.length == 0) return null;
        Names last = lastNames;
        // Settings hands out the same arrays until a list is saved, so the lists are made into sets once.
        if (last != null && last.channelWords == channels && last.categoryWords == categories) return last;
        return lastNames = new Names(channels, categories);
    }

    /**
     * A channel's name as it is compared: Twitch's user names are letters, digits and _ in any case, so only case,
     * full width, spaces around it and an @ in front are let go (Settings.name); a display name is compared the same way.
     */
    static String channel(String name) {
        return Settings.name(name);
    }

    /** A category's name as it is compared: case and the spaces around and between its words let go. */
    static String category(String name) {
        return Settings.oneSpace(name).toLowerCase(Locale.ROOT);
    }

    /**
     * A category's name as Twitch writes it in its slug: accents dropped, lower case, words joined by -, other signs
     * left out ("Tom Clancy's Rainbow Six Siege" is tom-clancys-rainbow-six-siege, "Just Chatting" just-chatting).
     */
    static String slug(String name) {
        String plain = Normalizer.normalize(name, Normalizer.Form.NFD).toLowerCase(Locale.ROOT);
        StringBuilder slug = new StringBuilder(plain.length());
        boolean gap = false;
        for (int i = 0; i < plain.length(); ) {
            int c = plain.codePointAt(i);
            i += Character.charCount(c);
            if (Character.getType(c) == Character.NON_SPACING_MARK) continue;
            if (Character.isLetterOrDigit(c)) {
                if (gap && slug.length() > 0) slug.append('-');
                gap = false;
                slug.appendCodePoint(c);
            } else if (Character.isWhitespace(c) || c == '-') {
                gap = true;
            }
        }
        return slug.toString();
    }

    /** The listed channels and categories, as compared. */
    static final class Names {
        final String[] channelWords, categoryWords;
        private final Set<String> channels = new HashSet<>(), categories = new HashSet<>(), slugs = new HashSet<>();

        Names(String[] channelWords, String[] categoryWords) {
            this.channelWords = channelWords;
            this.categoryWords = categoryWords;
            for (String word : channelWords) add(channels, channel(word));
            for (String word : categoryWords) {
                add(categories, category(word));
                add(slugs, slug(word));
            }
        }

        private static void add(Set<String> to, String name) {
            if (!name.isEmpty()) to.add(name);
        }

        /** Takes the hidden items out of an answer to [operation]: true when it took any. */
        boolean prune(JSONObject answer, String operation) throws JSONException {
            if (operation == null) return false;
            JSONObject data = answer.optJSONObject("data");
            if (FEED.contains(operation)) return feed(data, true);
            if (CATEGORY_FEED.contains(operation)) return feed(data, false);
            JSONObject game = data == null ? null : data.optJSONObject("game");
            if (game == null) return false;
            if (CATEGORY_SHELF.contains(operation)) return connection(game.optJSONObject("clips"), false);
            if (!CATEGORY_LISTS.contains(operation)) return false;
            // An answer has the one list it asked for; the others are not there.
            return connection(game.optJSONObject("streams"), true) | connection(game.optJSONObject("clips"), true)
                    | connection(game.optJSONObject("videos"), true);
        }

        /**
         * A page of a feed (data.feedItems): a hidden item's edge goes, and in a shelf a hidden item goes, the shelf
         * too when nothing is left in it. The feed pages on from feedItems.fallbackCursor, which stays.
         */
        boolean feed(JSONObject data, boolean byCategory) throws JSONException {
            JSONObject feed = data == null ? null : data.optJSONObject("feedItems");
            JSONArray edges = feed == null ? null : feed.optJSONArray("edges");
            if (edges == null || edges.length() > MAX_ITEMS) return false;
            // The same query pages a category's own clips (its page, or its part of home): a page all of listed
            // categories is that, which the person opened, so only listed channels leave it.
            if (byCategory && !categories.isEmpty() && allOfListedCategories(edges)) byCategory = false;
            JSONArray kept = new JSONArray();
            boolean changed = false;
            for (int i = 0; i < edges.length(); i++) {
                Object edge = edges.opt(i);
                JSONObject node = edge instanceof JSONObject ? ((JSONObject) edge).optJSONObject("node") : null;
                if (node != null && hides(about(node), byCategory)) {
                    changed = true;
                    continue;
                }
                JSONArray items = node == null ? null : node.optJSONArray("items");
                if (items != null && items.length() > 0 && items.length() <= MAX_ITEMS) {
                    JSONArray shown = new JSONArray();
                    for (int j = 0; j < items.length(); j++) {
                        Object item = items.opt(j);
                        if (!(item instanceof JSONObject && hides(about((JSONObject) item), byCategory))) shown.put(item);
                    }
                    if (shown.length() < items.length()) {
                        changed = true;
                        // An empty shelf would be drawn as an empty row.
                        if (shown.length() == 0) continue;
                        node.put("items", shown);
                    }
                }
                kept.put(edge);
            }
            if (changed) feed.put("edges", kept);
            return changed;
        }

        /** A category's list (a connection): a hidden item leaves its edge, which keeps its cursor; or the edge goes. */
        private boolean connection(JSONObject list, boolean keepEdges) throws JSONException {
            JSONArray edges = list == null ? null : list.optJSONArray("edges");
            if (edges == null || edges.length() > MAX_ITEMS) return false;
            JSONArray kept = keepEdges ? null : new JSONArray();
            boolean changed = false;
            for (int i = 0; i < edges.length(); i++) {
                Object edge = edges.opt(i);
                JSONObject node = edge instanceof JSONObject ? ((JSONObject) edge).optJSONObject("node") : null;
                boolean hidden = node != null && hides(about(node), false);
                changed |= hidden;
                if (hidden && keepEdges) ((JSONObject) edge).put("node", JSONObject.NULL);
                if (!hidden && kept != null) kept.put(edge);
            }
            if (changed && kept != null) list.put("edges", kept);
            return changed;
        }

        /**
         * What an item is about: the item itself when it names its channel (a category's stream, clip or video), else
         * the content it wraps (a feed's stream or clip), or a feed video's video; null for an ad, a recap or a shelf.
         */
        static JSONObject about(JSONObject item) {
            if (item.has("broadcaster") || item.has("owner")) return item;
            JSONObject content = item.optJSONObject("content");
            if (content != null) return content;
            return item.optJSONObject("video");
        }

        /** Whether every item on a page that names its category names a listed one (and one at least does). */
        private boolean allOfListedCategories(JSONArray edges) {
            int listed = 0;
            for (int i = 0; i < edges.length(); i++) {
                Object edge = edges.opt(i);
                JSONObject node = edge instanceof JSONObject ? ((JSONObject) edge).optJSONObject("node") : null;
                JSONObject subject = node == null ? null : about(node);
                JSONObject game = subject == null ? null : subject.optJSONObject("game");
                if (game == null) continue;
                if (!listedCategory(game)) return false;
                listed++;
            }
            return listed > 0;
        }

        /** Whether [subject] is of a listed channel, or ([byCategory]) of a listed category. */
        boolean hides(JSONObject subject, boolean byCategory) {
            if (subject == null) return false;
            if (!channels.isEmpty() && (listedChannel(subject.optJSONObject("broadcaster")) || listedChannel(subject.optJSONObject("owner")))) {
                return true;
            }
            return byCategory && !categories.isEmpty() && listedCategory(subject.optJSONObject("game"));
        }

        private boolean listedChannel(JSONObject user) {
            return listed(channels, GqlAnswers.text(user, "login"), true) || listed(channels, GqlAnswers.text(user, "displayName"), true);
        }

        private boolean listedCategory(JSONObject game) {
            if (game == null) return false;
            if (listed(categories, GqlAnswers.text(game, "name"), false) || listed(categories, GqlAnswers.text(game, "displayName"), false)) return true;
            String slug = GqlAnswers.text(game, "slug");
            return slug != null && slugs.contains(slug.toLowerCase(Locale.ROOT));
        }

        private static boolean listed(Set<String> names, String name, boolean asChannel) {
            return name != null && !name.isEmpty() && names.contains(asChannel ? channel(name) : category(name));
        }
    }
}
