package io.github.sabopura.violatv.layout;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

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

    private HomeResponses() {
    }

    /**
     * [body] without the hidden parts, or [body] itself when it holds none of them. Every React Native
     * response passes here, so most (feeds, flags, events) come back after a look at their bytes, unparsed.
     */
    static byte[] without(byte[] body) throws JSONException {
        if (!GqlAnswers.json(body) || !GqlAnswers.holds(body, VIDEOS) && !GqlAnswers.holds(body, OFFLINE)) return body;
        return GqlAnswers.each(body, HomeResponses::strip);
    }

    /** [body] with no Turbo offer open to you, or [body] itself when it is no answer about Turbo's button. */
    static byte[] withoutTurboOffers(byte[] body) throws JSONException {
        if (!GqlAnswers.json(body) || !GqlAnswers.holds(body, TURBO_BUTTON)) return body;
        return GqlAnswers.each(body, HomeResponses::noTurboOffer);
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
        if (current != null && VIDEO_CARD.equals(GqlAnswers.operation(answer))) changed |= empty(current.optJSONObject(VIDEOS), "edges");
        return changed;
    }

    /** In the answer to Turbo's button, each offer you are eligible for says you are not. */
    private static boolean noTurboOffer(JSONObject answer) throws JSONException {
        JSONObject data = answer.optJSONObject("data");
        JSONObject product = data == null ? null : data.optJSONObject("subscriptionProduct");
        JSONArray offers = product == null ? null : product.optJSONArray("offers");
        if (offers == null || !TURBO_BUTTON.equals(GqlAnswers.operation(answer))) return false;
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
