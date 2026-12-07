package io.github.sabopura.violatv.layout;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature "Live channels you follow in your order". The React Native home draws the live channels you follow from
 * two GraphQL answers, as they come and without sorting them again: the Following tab's (MwebFollowingTabSections,
 * all of them at once, a hundred at most) and the row at the top of the feed (MwebFeedFollowedChannelsRecs, whose
 * first six it shows). In those lists the live channels are put in the order the person chose: their favorites first,
 * as they listed them, then by viewers or by name, or as Twitch had them. Ties keep Twitch's order.
 *
 * Only the places of live channels are dealt out again; an offline channel, an account that is gone and anything
 * that is no channel keep their places, so the row's live and offline channels stay where Twitch put them. The lists
 * do not page on, so no cursor is touched.
 */
public final class FollowingOrder {
    private static final int FEATURE = Features.INTERFACE_FOLLOWING_ORDER;
    static final String FOLLOWING = "MwebFollowingTabSections";
    static final String FEED_ROW = "MwebFeedFollowedChannelsRecs";
    /** The id of the feed row's section of channels you follow (the bundle names the first; the others are recommendations). */
    static final String FOLLOWED_SECTION = "provider-side-nav-followed-channels";
    static final Set<String> OPERATIONS = new HashSet<>(Arrays.asList(FOLLOWING, FEED_ROW));
    static final String TWITCH = "twitch", MOST_VIEWERS = "most_viewers", FEWEST_VIEWERS = "fewest_viewers", NAME = "name";
    /** The largest answer read: the Following tab's, with its categories and videos, is far smaller. */
    static final int MAX_LENGTH = 4 << 20;
    /** The most channels of one list looked at: Twitch asks for a hundred. A longer list is left as it came. */
    static final int MAX_ITEMS = 1000;

    private static volatile Order lastOrder;

    private FollowingOrder() {
    }

    /** From React Native's shared hooks (ReactAnswers): an answer's body with the live channels in the chosen order. */
    static byte[] response(byte[] body) {
        try {
            Order order = order();
            if (order == null || body == null || body.length > MAX_LENGTH || !GqlAnswers.json(body)
                    || !GqlAnswers.answers(body, OPERATIONS)) return body;
            String changed = GqlAnswers.each(new String(body, StandardCharsets.UTF_8), answer -> order.apply(answer, GqlAnswers.operation(answer)));
            return changed == null ? body : changed.getBytes(StandardCharsets.UTF_8);
        } catch (JSONException | StackOverflowError broken) {
            // Cut off, or nested past what can be read: Twitch gets it as it came and decides what to do with it.
            return body;
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return body;
        }
    }

    /** The order as it is now, or null while the feature is off or would change nothing. */
    private static Order order() {
        if (!Settings.enabled(FEATURE) || Guard.failed(FEATURE)) return null;
        String sort = Settings.choice(Features.CHOICE_INTERFACE_FOLLOWING_ORDER_SORT);
        String[] favorites = Settings.words(Features.LIST_INTERFACE_FOLLOWING_ORDER_FAVORITES);
        if (favorites.length == 0 && !MOST_VIEWERS.equals(sort) && !FEWEST_VIEWERS.equals(sort) && !NAME.equals(sort)) return null;
        Order last = lastOrder;
        // Settings hands out the same array until the list is saved, so it is made into a map once.
        if (last != null && last.words == favorites && Objects.equals(last.sort, sort)) return last;
        return lastOrder = new Order(favorites, sort);
    }

    /** One live channel of a list, as it is compared. */
    private static final class Live {
        final Object edge;
        final int favorite;
        final long viewers;
        final String name;

        Live(Object edge, int favorite, long viewers, String name) {
            this.edge = edge;
            this.favorite = favorite;
            this.viewers = viewers;
            this.name = name;
        }
    }

    /** The favorites, by their place in the list, and what comes after them. */
    static final class Order {
        final String[] words;
        final String sort;
        private final Map<String, Integer> favorites = new HashMap<>();

        Order(String[] words, String sort) {
            this.words = words;
            this.sort = sort;
            for (int i = 0; i < words.length; i++) {
                String name = Recommendations.channel(words[i]);
                // A name listed twice keeps its first place.
                if (!name.isEmpty() && !favorites.containsKey(name)) favorites.put(name, i);
            }
        }

        /** Puts the live channels of an answer to [operation] in order: true when any moved. */
        boolean apply(JSONObject answer, String operation) throws JSONException {
            JSONObject data = answer.optJSONObject("data");
            if (data == null) return false;
            if (FOLLOWING.equals(operation)) {
                JSONObject user = data.optJSONObject("user");
                return reorder(user == null ? null : user.optJSONObject("followedLiveUsers"));
            }
            if (!FEED_ROW.equals(operation)) return false;
            JSONObject nav = data.optJSONObject("sideNav");
            JSONObject sections = nav == null ? null : nav.optJSONObject("sections");
            JSONArray edges = sections == null ? null : sections.optJSONArray("edges");
            if (edges == null || edges.length() > MAX_ITEMS) return false;
            boolean changed = false;
            for (int i = 0; i < edges.length(); i++) {
                JSONObject edge = edges.optJSONObject(i);
                JSONObject section = edge == null ? null : edge.optJSONObject("node");
                String id = GqlAnswers.text(section, "id");
                // The row's other sections are recommendations, in Twitch's order.
                if (id != null && id.startsWith(FOLLOWED_SECTION)) changed |= reorder(section.optJSONObject("content"));
            }
            return changed;
        }

        /** Puts the live channels of a list (a connection's edges) in order, each in a place a live channel had. */
        private boolean reorder(JSONObject list) throws JSONException {
            JSONArray edges = list == null ? null : list.optJSONArray("edges");
            if (edges == null || edges.length() > MAX_ITEMS) return false;
            List<Integer> places = new ArrayList<>();
            List<Live> live = new ArrayList<>();
            for (int i = 0; i < edges.length(); i++) {
                Object edge = edges.opt(i);
                Live channel = edge instanceof JSONObject ? live(edge, ((JSONObject) edge).optJSONObject("node")) : null;
                if (channel == null) continue;
                places.add(i);
                live.add(channel);
            }
            List<Live> sorted = new ArrayList<>(live);
            // A stable sort: channels alike keep Twitch's order.
            sorted.sort(comparator());
            if (sorted.equals(live)) return false;
            JSONArray ordered = new JSONArray();
            for (int i = 0; i < edges.length(); i++) ordered.put(edges.opt(i));
            for (int i = 0; i < places.size(); i++) ordered.put(places.get(i), sorted.get(i).edge);
            list.put("edges", ordered);
            return true;
        }

        /**
         * The live channel of a list's [node], or null when it is none: the Following tab's node is a user with its
         * stream, the feed row's a stream (live) or a user (offline).
         */
        private Live live(Object edge, JSONObject node) {
            JSONObject stream = node == null ? null : node.has("broadcaster") ? node : node.optJSONObject("stream");
            JSONObject broadcaster = stream == null ? null : stream.optJSONObject("broadcaster");
            if (broadcaster == null) return null;
            String login = GqlAnswers.text(broadcaster, "login"), shown = GqlAnswers.text(broadcaster, "displayName");
            Object count = stream.opt("viewersCount");
            long viewers = count instanceof Number ? ((Number) count).longValue() : -1;
            return new Live(edge, favorite(login, shown), viewers, shown != null && !shown.isEmpty() ? shown : login == null ? "" : login);
        }

        /** The place of a channel in the favorites, by its user name or its display name; past the last when it is none. */
        private int favorite(String login, String shown) {
            Integer byLogin = login == null ? null : favorites.get(Recommendations.channel(login));
            Integer byName = shown == null ? null : favorites.get(Recommendations.channel(shown));
            if (byLogin == null && byName == null) return Integer.MAX_VALUE;
            if (byLogin == null) return byName;
            return byName == null ? byLogin : Math.min(byLogin, byName);
        }

        private Comparator<Live> comparator() {
            Comparator<Live> first = Comparator.comparingInt(channel -> channel.favorite);
            // A count Twitch did not give goes last either way.
            if (MOST_VIEWERS.equals(sort)) return first.thenComparing(channel -> channel.viewers < 0 ? Long.MAX_VALUE : -channel.viewers);
            if (FEWEST_VIEWERS.equals(sort)) return first.thenComparing(channel -> channel.viewers < 0 ? Long.MAX_VALUE : channel.viewers);
            if (NAME.equals(sort)) {
                Collator names = Collator.getInstance();
                names.setStrength(Collator.SECONDARY);
                return first.thenComparing(channel -> channel.name, names);
            }
            return first;
        }
    }
}
