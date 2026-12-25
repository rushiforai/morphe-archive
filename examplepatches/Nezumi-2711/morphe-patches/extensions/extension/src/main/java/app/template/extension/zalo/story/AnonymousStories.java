package app.template.extension.zalo.story;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Map;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.shared.ZaloEnv;

/**
 * "View stories anonymously": Zalo's "Story seen" reports are not sent. The server then keeps answering that those
 * Stories are unseen, so their ids are kept here and Zalo's Story data is corrected before Zalo reads it.
 */
@SuppressWarnings("unused")
public final class AnonymousStories {
    private AnonymousStories() { }

    private static final Patch PATCH = Patch.VIEW_STORIES_ANONYMOUSLY;
    /** "account|story id" to the time it was seen. */
    private static final String SEEN_FILE = "nezumi_seen_stories";
    /** A Story lives for 24 hours. */
    private static final long KEEP_MS = 48 * 60 * 60 * 1000L;

    public static boolean isEnabled() {
        return NezumiPrefs.bool(ZaloEnv.appContext(PATCH), NezumiPrefs.VIEW_STORIES_ANONYMOUSLY, true);
    }

    /** Whether the "seen" report of this Story must not be sent; the Story is then remembered as seen on this phone. */
    public static boolean skipSeenReport(String storyId) {
        if (!isEnabled()) return false;
        try {
            remember(storyId);
        } catch (RuntimeException failure) {
            NezumiLog.e(PATCH, "AnonymousStories", "seen story not remembered", failure);
        }
        return true;
    }

    private static void remember(String storyId) {
        SharedPreferences prefs = seen();
        String account = ZaloEnv.currentAccount(PATCH);
        if (prefs == null || account == null) return;
        long now = System.currentTimeMillis();
        SharedPreferences.Editor editor = prefs.edit();
        for (Map.Entry<String, ?> entry : prefs.getAll().entrySet()) {
            if (isExpired(entry.getValue(), now)) editor.remove(entry.getKey());
        }
        editor.putLong(account + '|' + storyId, now).apply();
    }

    static boolean isExpired(Object seenAt, long now) {
        return !(seenAt instanceof Long) || now - (Long) seenAt > KEEP_MS;
    }

    /** One Story, before Zalo reads it: marks it seen when it was seen on this phone. */
    public static void correctStory(JSONObject story) {
        try {
            if (story != null && !story.optBoolean("seen") && isSeen(story)) story.put("seen", true);
        } catch (JSONException | RuntimeException failure) {
            NezumiLog.swallowedOnce(PATCH, "AnonymousStories", "story not corrected", failure);
        }
    }

    /** One person in the Story list, before Zalo reads it: "listStory" holds the unseen Stories, "seen" drives the ring. */
    public static void correctOwner(JSONObject owner) {
        try {
            String unseen = owner == null ? "" : owner.optString("listStory");
            if (unseen.isEmpty()) return;
            JSONArray stories = new JSONArray(unseen);
            JSONArray left = new JSONArray();
            for (int index = 0; index < stories.length(); index++) {
                JSONObject story = stories.getJSONObject(index);
                if (!isSeen(story)) left.put(story);
            }
            if (left.length() == stories.length()) return;
            owner.put("listStory", left.toString());
            if (left.length() == 0) owner.put("seen", true);
        } catch (JSONException | RuntimeException failure) {
            NezumiLog.swallowedOnce(PATCH, "AnonymousStories", "story list not corrected", failure);
        }
    }

    private static boolean isSeen(JSONObject story) {
        SharedPreferences prefs = seen();
        return prefs != null && prefs.contains(ZaloEnv.currentAccount(PATCH) + '|' + story.optString("id").trim());
    }

    private static SharedPreferences seen() {
        Context context = ZaloEnv.appContext(PATCH);
        return context == null ? null : context.getSharedPreferences(SEEN_FILE, Context.MODE_PRIVATE);
    }
}
