package io.github.sabopura.violatv.layout;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature "Tidy up Continue Watching". The React Native home draws Continue Watching from two GraphQL answers: the
 * Following tab's row (MwebFollowingTabSections, the five videos you watched last) and the feed's card
 * (ContinueWatchingFeedVod, one video, the first it is given). Twitch has no way to take a video out of them (its
 * bundle has no such mutation), and people report the ones watched to the end staying; here the videos watched to the
 * end, and the videos listed, leave the answer, so the row shows the others and goes, as the card does, when none is
 * left. Twitch's record of what you watched stays.
 */
public final class ContinueWatching {
    private static final int FEATURE = Features.INTERFACE_CONTINUE_WATCHING;
    static final String FOLLOWING = "MwebFollowingTabSections";
    static final Set<String> OPERATIONS = new HashSet<>(Arrays.asList(FOLLOWING, HomeResponses.VIDEO_CARD));
    /** Watched to the end: less is left than the last 3% of the video, or than its last 2 minutes when that is longer. */
    static final double END_SHARE = 0.03;
    static final int END_SECONDS = 120;
    static final double END_MOST = 0.1;
    /** The largest answer read: the Following tab's, with its live channels and categories, is far smaller. */
    static final int MAX_LENGTH = 4 << 20;
    /** The most videos looked at: Twitch asks for five. A longer list is left as it came. */
    static final int MAX_ITEMS = 1000;

    private static volatile Rules lastRules;

    private ContinueWatching() {
    }

    /** From React Native's shared hooks (ReactAnswers): an answer's body without the videos that leave. */
    static byte[] response(byte[] body) {
        try {
            Rules rules = rules();
            if (rules == null || body == null || body.length > MAX_LENGTH || !GqlAnswers.json(body)
                    || !GqlAnswers.answers(body, OPERATIONS)) return body;
            String changed = GqlAnswers.each(new String(body, StandardCharsets.UTF_8), answer -> rules.apply(answer, GqlAnswers.operation(answer)));
            return changed == null ? body : changed.getBytes(StandardCharsets.UTF_8);
        } catch (JSONException | StackOverflowError broken) {
            // Cut off, or nested past what can be read: Twitch gets it as it came and decides what to do with it.
            return body;
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return body;
        }
    }

    /** The rules as they are now, or null while the feature is off or would take nothing out. */
    private static Rules rules() {
        if (!Settings.enabled(FEATURE) || Guard.failed(FEATURE)) return null;
        boolean finished = Settings.checked(Features.CHECK_INTERFACE_CONTINUE_WATCHING_FINISHED);
        String[] videos = Settings.words(Features.LIST_INTERFACE_CONTINUE_WATCHING_VIDEOS);
        if (!finished && videos.length == 0) return null;
        Rules last = lastRules;
        // Settings hands out the same array until the list is saved, so it is read into a set once.
        if (last != null && last.words == videos && last.finished == finished) return last;
        return lastRules = new Rules(videos, finished);
    }

    /**
     * The number of the video a line of the list names: a video's link (twitch.tv/videos/123, with anything after
     * it), the number itself, or it with a v in front (v123). Null when the line names none.
     */
    static String video(String line) {
        String word = Settings.trim(line);
        String lower = word.toLowerCase(java.util.Locale.ROOT);
        int at = -1;
        // twitch.tv/videos/123, twitch.tv/<channel>/video/123 and twitch.tv/v/123 all name video 123.
        for (String path : new String[] {"/videos/", "/video/", "/v/", "videos/"}) {
            int found = lower.indexOf(path);
            if (found >= 0) {
                at = found;
                word = word.substring(found + path.length());
                break;
            }
        }
        if (word.startsWith("v") || word.startsWith("V")) word = word.substring(1);
        int end = 0;
        while (end < word.length() && word.charAt(end) >= '0' && word.charAt(end) <= '9') end++;
        // A number alone is all digits; a link may go on (?t=1h2m).
        if (end == 0 || at < 0 && end < word.length()) return null;
        return word.substring(0, end);
    }

    /** Whether a video of [length] seconds, watched to [position], has less left than its end. */
    static boolean watchedToEnd(Object position, Object length) {
        if (!(position instanceof Number) || !(length instanceof Number)) return false;
        double at = ((Number) position).doubleValue(), seconds = ((Number) length).doubleValue();
        // The end is the last 2 minutes or 3%, whichever is longer, but never more than a tenth of the video: a
        // short clip of a minute and a half is not "watched to the end" as soon as it starts.
        double end = Math.min(Math.max(END_SECONDS, seconds * END_SHARE), seconds * END_MOST);
        return seconds > 0 && at > 0 && at >= seconds - end;
    }

    /** Which videos leave. */
    static final class Rules {
        final String[] words;
        final boolean finished;
        private final Set<String> videos = new HashSet<>();

        Rules(String[] words, boolean finished) {
            this.words = words;
            this.finished = finished;
            for (String word : words) {
                String video = video(word);
                if (video != null) videos.add(video);
            }
        }

        /** Takes the videos that leave out of an answer to [operation]: true when it took any. */
        boolean apply(JSONObject answer, String operation) throws JSONException {
            JSONObject data = answer.optJSONObject("data");
            if (data == null) return false;
            // The Following tab asks for them by its user, the feed's card by the current user.
            String by = FOLLOWING.equals(operation) ? "user" : HomeResponses.VIDEO_CARD.equals(operation) ? "currentUser" : null;
            JSONObject owner = by == null ? null : data.optJSONObject(by);
            JSONObject viewed = owner == null ? null : owner.optJSONObject(HomeResponses.VIDEOS);
            JSONArray edges = viewed == null ? null : viewed.optJSONArray("edges");
            if (edges == null || edges.length() > MAX_ITEMS) return false;
            JSONArray kept = new JSONArray();
            for (int i = 0; i < edges.length(); i++) {
                Object edge = edges.opt(i);
                if (!(edge instanceof JSONObject && leaves((JSONObject) edge))) kept.put(edge);
            }
            if (kept.length() == edges.length()) return false;
            viewed.put("edges", kept);
            return true;
        }

        /**
         * Whether a video leaves: listed, or watched to the end. The Following tab gives how far you watched as the
         * video's own history (node.self.viewingHistory), the feed's card as the edge's (history).
         */
        private boolean leaves(JSONObject edge) {
            JSONObject node = edge.optJSONObject("node");
            if (node == null) return false;
            String id = GqlAnswers.text(node, "id");
            if (id != null && videos.contains(id)) return true;
            if (!finished) return false;
            JSONObject history = edge.optJSONObject("history");
            if (history == null) {
                JSONObject self = node.optJSONObject("self");
                history = self == null ? null : self.optJSONObject("viewingHistory");
            }
            return history != null && watchedToEnd(history.opt("position"), node.opt("lengthSeconds"));
        }
    }
}
