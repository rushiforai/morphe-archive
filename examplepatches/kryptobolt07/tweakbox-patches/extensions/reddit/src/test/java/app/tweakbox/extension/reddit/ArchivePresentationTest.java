package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Test;

import static org.junit.Assert.*;

public class ArchivePresentationTest {
    @After public void resetPolicy() { NsfwPolicy.reset(); }

    private static void preferences(boolean show, boolean blur) throws Exception {
        JSONObject values = new JSONObject().put("isNsfwContentShown", show).put("isNsfwMediaBlocked", blur);
        NsfwPolicy.read(new JSONObject().put("data", new JSONObject().put("identity",
                new JSONObject().put("preferences", values))));
    }

    private static boolean communityWarning() throws Exception {
        return ActivityHeaders.community("test", "t5_a", null, 500,
                new JSONObject().put("over18", true), false).getBoolean("isNsfw");
    }

    @Test public void headerRespectsPreferencesAndLeavesPostPolicySeparate() throws Exception {
        JSONObject record = new JSONObject().put("over_18", true);
        assertFalse(communityWarning());
        preferences(true, true);
        assertFalse(communityWarning());
        assertTrue(NsfwPolicy.visible(record));
        assertTrue(NsfwPolicy.obfuscate(true, false));
        preferences(true, false);
        assertFalse(NsfwPolicy.obfuscate(true, false));
        assertTrue(NsfwPolicy.obfuscate(false, true));
        preferences(false, false);
        assertFalse(NsfwPolicy.visible(record));
        assertTrue(NsfwPolicy.visible(new JSONObject()));
        assertTrue(communityWarning());
        NsfwPolicy.reset();
        assertTrue(NsfwPolicy.obfuscate(true, false));
        assertFalse(communityWarning());
    }

    @Test public void noPlainImageFallbackAndSameSignedVariantOnFeedAndDetail() throws Exception {
        JSONObject image = new JSONObject().put("width", 640).put("height", 480).put("url", "https://i.redd.it/a.jpg");
        JSONObject item = new JSONObject().put("source", image);
        JSONObject post = new JSONObject().put("id", "abc").put("url", image.getString("url"))
                .put("preview", new JSONObject().put("images", new JSONArray().put(item)));
        assertNull(ArchiveMedia.cell(post, "t3_abc", true, "t5_x"));
        String url = "https://preview.redd.it/blur.jpg";
        item.put("variants", new JSONObject().put("obfuscated", new JSONObject()
                .put("source", new JSONObject(image.toString()).put("url", url))));
        JSONObject feed = ArchiveMedia.cell(post, "t3_abc", true, "t5_x");
        assertEquals(url, feed.getJSONObject("media").getString("obfuscatedPath"));
        JSONObject detail = (JSONObject) ArchiveMedia.media(post);
        assertEquals(url, detail.getJSONObject("obfuscated_still").getJSONObject("source").getString("url"));
    }

    @Test public void deletedPlaceholdersAreFilledLikeMissingPosts() throws Exception {
        JSONArray posts = new JSONArray()
                .put(JSONObject.NULL)
                .put(new JSONObject().put("__typename", "DeletedProfilePost"))
                .put(new JSONObject().put("__typename", "DeletedSubredditPost"))
                .put(new JSONObject().put("__typename", "ProfilePost").put("id", "t3_a"))
                .put(new JSONObject().put("__typename", "SubredditPost").put("id", "t3_b"));
        assertTrue(ArchivePages.absent(posts, 0));
        assertTrue(ArchivePages.absent(posts, 1));
        assertTrue(ArchivePages.absent(posts, 2));
        assertFalse("Reddit's live post wins", ArchivePages.absent(posts, 3));
        assertFalse("Reddit's live post wins", ArchivePages.absent(posts, 4));
    }

    @Test public void homeNeverEntersArchiveDetailRouting() {
        assertFalse(ArchivePages.OPERATIONS.contains("HomeFeedPostsByIds"));
        assertTrue(ArchivePages.OPERATIONS.contains("PostsByIds"));
    }
}
