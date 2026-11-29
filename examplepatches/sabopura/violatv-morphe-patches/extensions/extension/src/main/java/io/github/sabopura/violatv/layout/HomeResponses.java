package io.github.sabopura.violatv.layout;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.nio.charset.StandardCharsets;

/**
 * The parts of the React Native screens that ViolaTV changes, as they arrive in Twitch's GraphQL answers.
 * Hide parts of Home: Continue Watching and the offline channels of Following. A hidden part is emptied, the
 * answer an account with nothing in it gets, so the home leaves it out the way it does for that account. The
 * rules are Sabopura's (measured on Twitch 31.9.0); Twitch 32.2.0's bundle still asks for these fields.
 * Upsells: Turbo's button (on an empty Following tab, by live channels you follow, and in the player during an
 * ad) shows while its query's answer has an offer you are eligible for; each offer says you are not.
 */
final class HomeResponses {
    /** Continue Watching: the videos you began, in Following's sections and in the feed's card. */
    static final String VIDEOS = "viewedVideos";
    /** What only the offline channels list asks of each followed channel. */
    static final String OFFLINE = "lastBroadcast";
    /** The feed's Continue Watching card asks for one video by this query. */
    static final String VIDEO_CARD = "ContinueWatchingFeedVod";
    /** The query of Turbo's button, the only one of Turbo's that asks whether an offer is open to you. */
    static final String TURBO_BUTTON = "TurboUpsellButton";

    /** A change to one answer: true when it changed something. */
    private interface Change {
        boolean apply(JSONObject answer) throws JSONException;
    }

    private HomeResponses() {
    }

    /**
     * [body] without the hidden parts, or [body] itself when it holds none of them. Every React Native
     * response passes here, so most (feeds, flags, events) come back after a look at their bytes, unparsed.
     */
    static byte[] without(byte[] body) throws JSONException {
        // Twitch's answers are a JSON object or a list of them.
        if (body == null || body.length < 2 || body[0] != '{' && body[0] != '[') return body;
        if (!holds(body, VIDEOS) && !holds(body, OFFLINE)) return body;
        return changed(body, without(new String(body, StandardCharsets.UTF_8)));
    }

    /** [body] with no Turbo offer open to you, or [body] itself when it is no answer about Turbo's button. */
    static byte[] withoutTurboOffers(byte[] body) throws JSONException {
        if (body == null || body.length < 2 || body[0] != '{' && body[0] != '[') return body;
        if (!holds(body, TURBO_BUTTON)) return body;
        return changed(body, each(new String(body, StandardCharsets.UTF_8), HomeResponses::noTurboOffer));
    }

    private static byte[] changed(byte[] body, String changed) {
        return changed == null ? body : changed.getBytes(StandardCharsets.UTF_8);
    }

    /** True when [body] has [name] as a quoted word, which every JSON key is. */
    static boolean holds(byte[] body, String name) {
        int length = name.length(), last = body.length - length - 2;
        char first = name.charAt(0);
        for (int i = 0; i <= last; i++) {
            if (body[i] != '"' || body[i + 1] != first || body[i + length + 1] != '"') continue;
            int matched = 1;
            while (matched < length && body[i + 1 + matched] == name.charAt(matched)) matched++;
            if (matched == length) return true;
        }
        return false;
    }

    /** [body] without the hidden parts, or null when it holds none of them. */
    static String without(String body) throws JSONException {
        return each(body, HomeResponses::strip);
    }

    /** [body] with [change] made to each answer in it, or null when it changed none. */
    private static String each(String body, Change change) throws JSONException {
        JSONTokener text = new JSONTokener(body);
        Object root = text.nextValue();
        // More after the first value is not one answer: written back, the rest would be lost.
        if (text.nextClean() != 0) return null;
        boolean changed = false;
        if (root instanceof JSONObject) {
            changed = change.apply((JSONObject) root);
        } else if (root instanceof JSONArray) {
            // Queries sent together are answered as a list.
            JSONArray answers = (JSONArray) root;
            for (int i = 0; i < answers.length(); i++) {
                JSONObject answer = answers.optJSONObject(i);
                if (answer != null) changed |= change.apply(answer);
            }
        }
        return changed ? root.toString() : null;
    }

    private static boolean strip(JSONObject answer) throws JSONException {
        JSONObject data = answer.optJSONObject("data");
        if (data == null) return false;
        boolean changed = false;
        JSONObject user = data.optJSONObject("user");
        if (user != null) {
            // Following asks for its sections together with the live channels; the same videos asked for by
            // another screen are that screen's business.
            if (user.has("followedLiveUsers")) changed |= empty(user.optJSONObject(VIDEOS), "edges");
            changed |= dropOffline(user.optJSONObject("follows"));
        }
        JSONObject current = data.optJSONObject("currentUser");
        if (current != null && VIDEO_CARD.equals(operation(answer))) changed |= empty(current.optJSONObject(VIDEOS), "edges");
        return changed;
    }

    /** In the answer to Turbo's button, each offer you are eligible for says you are not. */
    private static boolean noTurboOffer(JSONObject answer) throws JSONException {
        JSONObject data = answer.optJSONObject("data");
        JSONObject product = data == null ? null : data.optJSONObject("subscriptionProduct");
        JSONArray offers = product == null ? null : product.optJSONArray("offers");
        if (offers == null || !TURBO_BUTTON.equals(operation(answer))) return false;
        boolean changed = false;
        for (int i = 0; i < offers.length(); i++) {
            JSONObject offer = offers.optJSONObject(i);
            JSONObject eligibility = offer == null ? null : offer.optJSONObject("eligibility");
            if (eligibility == null || !eligibility.optBoolean("isEligible")) continue;
            eligibility.put("isEligible", false);
            changed = true;
        }
        return changed;
    }

    /** The name of the query an answer is for, which Twitch's server repeats in every answer. */
    private static String operation(JSONObject answer) {
        JSONObject extensions = answer.optJSONObject("extensions");
        return extensions == null ? null : extensions.optString("operationName", null);
    }

    private static boolean empty(JSONObject holder, String list) throws JSONException {
        JSONArray items = holder == null ? null : holder.optJSONArray(list);
        if (items == null || items.length() == 0) return false;
        holder.put(list, new JSONArray());
        return true;
    }

    /**
     * The followed channels come a page at a time, live ones among them, and the home lists the ones
     * without a stream. Those are dropped, and the page says it is the last one: the pages after it would
     * only bring more channels to drop.
     */
    private static boolean dropOffline(JSONObject follows) throws JSONException {
        JSONArray edges = follows == null ? null : follows.optJSONArray("edges");
        if (edges == null) return false;
        JSONArray live = new JSONArray();
        boolean channels = false;
        for (int i = 0; i < edges.length(); i++) {
            JSONObject edge = edges.optJSONObject(i);
            // Following also asks whether anyone is followed at all: edges that name no channel, left alone.
            if (edge == null || !edge.has("node")) return false;
            JSONObject channel = edge.optJSONObject("node");
            // An account that is gone has no channel to show, live or not.
            if (channel == null) continue;
            if (!channel.has(OFFLINE)) return false;
            channels = true;
            if (!channel.isNull("stream")) live.put(edge);
        }
        if (!channels || live.length() == edges.length()) return false;
        follows.put("edges", live);
        JSONObject page = follows.optJSONObject("pageInfo");
        if (page != null && page.has("hasNextPage")) page.put("hasNextPage", false);
        return true;
    }
}
