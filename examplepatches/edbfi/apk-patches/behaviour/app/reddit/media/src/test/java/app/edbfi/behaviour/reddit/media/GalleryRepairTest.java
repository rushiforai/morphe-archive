// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.reddit.media;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;

public class GalleryRepairTest {
    private static final String FAILED = "{\"status\":\"failed\"}";
    private static final String VALID = "{\"status\":\"valid\",\"e\":\"Image\",\"m\":\"image/jpg\","
            + "\"s\":{\"u\":\"https://preview.redd.it/ok.jpg\",\"x\":10,\"y\":10}}";

    // Two posts as Reddit sent them, trimmed to what the repair reads and with two previews per entry.

    /** Every image failed. The thumbnail is a preview of the first. */
    private static final String POST_1XNX8TW = json("{'id':'1xnx8tw','is_gallery':true,"
            + "'thumbnail':'https://preview.redd.it/d9rxacv8cnzh1.jpeg?width=140&height=140&crop=1:1,smart&auto=webp"
            + "&s=d65794952dc1d33574b7bce6cd775fd72e0a0143',"
            + "'gallery_data':{'items':[{'is_deleted':false,'media_id':'d9rxacv8cnzh1','id':1088114687},"
            + "{'is_deleted':false,'media_id':'xwhuxnx8cnzh1','id':1088114688}]},"
            + "'media_metadata':{'d9rxacv8cnzh1':{'status':'failed'},'xwhuxnx8cnzh1':{'status':'failed'}}}");

    /** The middle image is unprocessed. The thumbnail is a preview of the first. */
    private static final String POST_1XWZQ2O = json("{'id':'1xwzq2o','is_gallery':true,"
            + "'thumbnail':'https://preview.redd.it/1k2ptv41zs1i1.jpeg?width=140&height=64&auto=webp"
            + "&s=ec036ae83b76bac17a4368f1073d8410ca4b7ca1',"
            + "'gallery_data':{'items':[{'is_deleted':false,'media_id':'1k2ptv41zs1i1','id':1096831367},"
            + "{'is_deleted':false,'media_id':'bxsou3a1zs1i1','id':1096831368},"
            + "{'is_deleted':false,'media_id':'7myoefe1zs1i1','id':1096831369}]},"
            + "'media_metadata':{"
            + "'1k2ptv41zs1i1':{'status':'valid','e':'Image','m':'image/jpeg','p':["
            + "{'y':49,'x':108,'u':'https://preview.redd.it/1k2ptv41zs1i1.jpeg?width=108&crop=smart&auto=webp"
            + "&s=f9927aa7dfc5ab22319fa9dcc8bcc3a98f603af9'},"
            + "{'y':498,'x':1080,'u':'https://preview.redd.it/1k2ptv41zs1i1.jpeg?width=1080&crop=smart&auto=webp"
            + "&s=df4232d0410660f7e40fc05425e794b49e37e087'}],"
            + "'s':{'y':1848,'x':4000,'u':'https://preview.redd.it/1k2ptv41zs1i1.jpeg?width=4000&format=pjpg"
            + "&auto=webp&s=f4565925c340fb3a4fb6921823839d4afc1a7208'},'id':'1k2ptv41zs1i1'},"
            + "'bxsou3a1zs1i1':{'status':'unprocessed'},"
            + "'7myoefe1zs1i1':{'status':'valid','e':'Image','m':'image/jpeg','p':["
            + "{'y':216,'x':108,'u':'https://preview.redd.it/7myoefe1zs1i1.jpeg?width=108&crop=smart&auto=webp"
            + "&s=a768ea5994734308f05e37d0c70c4cabf394ca15'},"
            + "{'y':2160,'x':1080,'u':'https://preview.redd.it/7myoefe1zs1i1.jpeg?width=1080&crop=smart&auto=webp"
            + "&s=861a89081984193a5ebc6bb762494cd6858d2247'}],"
            + "'s':{'y':4000,'x':1848,'u':'https://preview.redd.it/7myoefe1zs1i1.jpeg?width=1848&format=pjpg"
            + "&auto=webp&s=ed51c76b59dc79b3b30b97b17f857ec05b33c4e4'},'id':'7myoefe1zs1i1'}}}");

    private static String json(String singleQuoted) {
        return singleQuoted.replace('\'', '"');
    }

    /** Answers HEAD requests for the URLs it was given, and notes each one asked. */
    private static final class FakeProbe implements GalleryRepair.Probe {
        final Set<String> existing;
        final List<String> asked = new ArrayList<>();
        boolean offline;

        FakeProbe(String... existing) {
            this.existing = new HashSet<>(Arrays.asList(existing));
        }

        @Override
        public boolean exists(String url) throws IOException {
            asked.add(url);
            if (offline) throw new IOException("offline");
            return existing.contains(url);
        }
    }

    private static JSONObject gallery(String media, String... ids) throws JSONException {
        JSONArray items = new JSONArray();
        for (String id : ids) items.put(new JSONObject().put("media_id", id));
        return new JSONObject().put("id", "1xnx8tw").put("thumbnail", "self")
                .put("media_metadata", new JSONObject("{" + media + "}"))
                .put("gallery_data", new JSONObject().put("items", items));
    }

    private static List<String> items(JSONObject post) throws JSONException {
        JSONArray items = post.getJSONObject("gallery_data").getJSONArray("items");
        List<String> ids = new ArrayList<>();
        for (int i = 0; i < items.length(); i++) ids.add(items.getJSONObject(i).getString("media_id"));
        return ids;
    }

    private static String source(JSONObject post, String id) throws JSONException {
        return post.getJSONObject("media_metadata").getJSONObject(id).getJSONObject("s").getString("u");
    }

    // From Morphe rif's GalleriesTest.

    @Test
    public void leavesAGalleryWithAllImagesAlone() throws JSONException {
        JSONObject post = gallery("\"a\":" + VALID + ",\"b\":" + VALID, "a", "b");
        String before = post.toString();
        FakeProbe probe = new FakeProbe();
        assertFalse(GalleryRepair.repair(post, probe));
        assertEquals(before, post.toString());
        assertTrue(probe.asked.isEmpty());
    }

    @Test
    public void leavesAPostThatIsntAGalleryAlone() throws JSONException {
        JSONObject post = new JSONObject().put("media_metadata", new JSONObject("{\"v\":" + FAILED + "}"));
        String before = post.toString();
        assertFalse(GalleryRepair.repair(post, new FakeProbe()));
        assertEquals(before, post.toString());
    }

    @Test
    public void findsFailedImagesTheLastExtensionThatWorkedFirst() throws JSONException {
        JSONObject post = gallery("\"a\":" + VALID + ",\"b\":" + FAILED + ",\"c\":" + FAILED, "a", "b", "c");
        FakeProbe probe = new FakeProbe("https://i.redd.it/b.png", "https://i.redd.it/c.png");
        assertTrue(GalleryRepair.repair(post, probe));
        assertEquals(Arrays.asList("a", "b", "c"), items(post));
        JSONObject b = post.getJSONObject("media_metadata").getJSONObject("b");
        assertEquals("https://i.redd.it/b.png", b.getJSONObject("s").getString("u"));
        assertEquals("Image", b.getString("e"));
        assertEquals("image/png", b.getString("m"));
        assertSame(b, GalleryRepair.shown(b));
        assertEquals(Arrays.asList("https://i.redd.it/b.jpg", "https://i.redd.it/b.jpeg", "https://i.redd.it/b.png",
                "https://i.redd.it/c.png"), probe.asked);
    }

    @Test
    public void takesTheExtensionFromWhatRedditSentWithoutLookups() throws JSONException {
        JSONObject post = gallery("\"d9rxacv8cnzh1\":" + FAILED + ",\"b\":{\"status\":\"failed\",\"m\":\"image/gif\"}",
                "d9rxacv8cnzh1", "b");
        post.put("thumbnail", "https://preview.redd.it/d9rxacv8cnzh1.jpeg?width=140&height=140&crop=1:1,smart&s=x");
        FakeProbe probe = new FakeProbe();
        GalleryRepair.repair(post, probe);
        assertTrue(probe.asked.isEmpty());
        JSONObject media = post.getJSONObject("media_metadata");
        assertEquals("https://i.redd.it/d9rxacv8cnzh1.jpeg", source(post, "d9rxacv8cnzh1"));
        JSONObject gif = media.getJSONObject("b");
        assertEquals("AnimatedImage", gif.getString("e"));
        assertEquals("https://i.redd.it/b.gif", gif.getJSONObject("s").getString("gif"));
    }

    @Test
    public void ignoresAThumbnailOfAnotherImageOrHost() {
        assertNull(GalleryRepair.extension(null, "a", "https://preview.redd.it/b.jpeg?s=x"));
        assertNull(GalleryRepair.extension(null, "a", "https://example.com/a.jpeg"));
        assertNull(GalleryRepair.extension(null, "a", "https://preview.redd.it/a.exe"));
        assertNull(GalleryRepair.extension(null, "a", "nsfw"));
        assertNull(GalleryRepair.extension(null, "a", null));
        assertNull(GalleryRepair.extension(new JSONObject(), "a", "self"));
        assertEquals("png", GalleryRepair.extension(null, "a", "https://i.redd.it/a.png"));
    }

    @Test
    public void leavesOutImagesNotFoundAndBrokenEntriesNoItemShows() throws JSONException {
        JSONObject post = gallery("\"a\":" + VALID + ",\"b\":" + FAILED + ",\"x\":" + FAILED, "a", "b", "a");
        GalleryRepair.repair(post, new FakeProbe());
        assertEquals(Arrays.asList("a", "a"), items(post));
        JSONObject media = post.getJSONObject("media_metadata");
        assertFalse(media.has("b"));
        assertFalse(media.has("x"));
        assertTrue(media.has("a"));
    }

    @Test
    public void leavesAGalleryWithNoImageFoundForTheAppToReport() throws JSONException {
        JSONObject post = gallery("\"b\":" + FAILED + ",\"c\":{\"status\":\"unprocessed\"}", "b", "c");
        String before = post.toString();
        assertFalse(GalleryRepair.repair(post, new FakeProbe()));
        assertEquals(before, post.toString());
    }

    @Test
    public void neverProbesAMediaIdThatIsntAPlainName() throws JSONException {
        JSONObject post = gallery("\"a\":" + VALID + ",\"../x\":" + FAILED, "a", "../x");
        FakeProbe probe = new FakeProbe();
        GalleryRepair.repair(post, probe);
        assertTrue(probe.asked.isEmpty());
        assertEquals(Arrays.asList("a"), items(post));
    }

    @Test
    public void stopsLookingWithoutANetwork() throws JSONException {
        JSONObject post = gallery("\"a\":" + VALID + ",\"b\":" + FAILED + ",\"c\":" + FAILED, "a", "b", "c");
        FakeProbe probe = new FakeProbe();
        probe.offline = true;
        GalleryRepair.repair(post, probe);
        assertEquals(1, probe.asked.size());
        assertEquals(Arrays.asList("a"), items(post));
    }

    @Test
    public void capsTheLookupsPerGallery() throws JSONException {
        StringBuilder media = new StringBuilder("\"a\":" + VALID);
        List<String> ids = new ArrayList<>(Arrays.asList("a"));
        for (int i = 0; i < 20; i++) {
            media.append(",\"f").append(i).append("\":").append(FAILED);
            ids.add("f" + i);
        }
        FakeProbe probe = new FakeProbe();
        GalleryRepair.repair(gallery(media.toString(), ids.toArray(new String[0])), probe);
        assertEquals(GalleryRepair.MAX_PROBES, probe.asked.size());
    }

    /**
     * Rewritten from Morphe rif's seesAnImageInASourceOrASizedPreview, which counted an entry with only a sized
     * preview as shown: rif's gallery adapter reads the entry's source, so such an entry crashed it.
     */
    @Test
    public void seesAnImageOnlyInARedditMediaSource() throws JSONException {
        assertNotNull(GalleryRepair.shown(new JSONObject(VALID)));
        assertNotNull(GalleryRepair.shown(new JSONObject("{\"s\":{\"mp4\":\"https://v.redd.it/a.mp4\"}}")));
        assertNull(GalleryRepair.shown(new JSONObject(
                "{\"p\":[{\"x\":108,\"y\":50,\"u\":\"https://preview.redd.it/a.jpg\"}]}")));
        assertNull(GalleryRepair.shown(new JSONObject(FAILED)));
        assertNull(GalleryRepair.shown(new JSONObject("{\"s\":{\"x\":10,\"y\":10}}")));
        for (String url : new String[] {"http://i.redd.it/a.jpg", "https://example.com/a.jpg",
                "https://i.redd.it:8443/a.jpg", "https://user@i.redd.it/a.jpg", "https://i.redd.it.example/a.jpg",
                "not a url"}) {
            assertNull(url, GalleryRepair.shown(new JSONObject().put("s", new JSONObject().put("u", url))));
        }
    }

    // From Reseam's GalleryRequestsTest.

    @Test
    public void keepsItemOrderAndUsesLargestValidPreviewForFailedImage() throws JSONException {
        JSONObject post = new JSONObject(json("{"
                + "'gallery_data':{'items':[{'media_id':'good','caption':'first'},{'media_id':'gone'},"
                + "{'media_id':'preview','caption':'last'}]},"
                + "'media_metadata':{"
                + "'good':{'status':'valid','e':'Image','s':{'u':'https://i.redd.it/good.jpg','x':1000,'y':800}},"
                + "'gone':{'status':'failed','e':'Image'},"
                + "'preview':{'status':'failed','e':'Image','p':["
                + "{'u':'https://preview.redd.it/preview-small.jpg','x':200,'y':100},"
                + "{'u':'https://preview.redd.it/preview-large.jpg','x':400,'y':200}]}}}"));
        assertTrue(GalleryRepair.repair(post, new FakeProbe()));
        JSONArray items = post.getJSONObject("gallery_data").getJSONArray("items");
        assertEquals(2, items.length());
        assertEquals("first", items.getJSONObject(0).getString("caption"));
        assertEquals("last", items.getJSONObject(1).getString("caption"));
        assertFalse(post.getJSONObject("media_metadata").has("gone"));
        assertEquals("https://preview.redd.it/preview-large.jpg", source(post, "preview"));
        assertEquals("https://i.redd.it/good.jpg", source(post, "good"));
    }

    // New.

    @Test
    public void promotesAPreviewBeforeLookingTheImageUp() throws JSONException {
        JSONObject post = gallery("\"a\":" + VALID + ",\"b\":{\"status\":\"failed\",\"m\":\"image/png\",\"p\":["
                + "{\"x\":0,\"y\":0,\"u\":\"https://preview.redd.it/unsized.jpg\"},"
                + "{\"x\":999,\"y\":999,\"u\":\"https://example.com/big.jpg\"},"
                + "{\"x\":108,\"y\":50,\"u\":\"https://preview.redd.it/b.jpg\"}]}", "a", "b");
        FakeProbe probe = new FakeProbe("https://i.redd.it/b.png");
        assertTrue(GalleryRepair.repair(post, probe));
        assertTrue(probe.asked.isEmpty());
        assertEquals("https://preview.redd.it/b.jpg", source(post, "b"));
        assertEquals("failed", post.getJSONObject("media_metadata").getJSONObject("b").getString("status"));
    }

    @Test
    public void looksUpAnEntryWithNoUsablePreview() throws JSONException {
        JSONObject post = gallery("\"a\":" + VALID + ",\"b\":{\"status\":\"failed\",\"p\":["
                + "{\"x\":0,\"y\":0,\"u\":\"https://preview.redd.it/unsized.jpg\"},"
                + "{\"x\":999,\"y\":999,\"u\":\"https://example.com/big.jpg\"}]}", "a", "b");
        FakeProbe probe = new FakeProbe("https://i.redd.it/b.jpg");
        assertTrue(GalleryRepair.repair(post, probe));
        assertEquals("https://i.redd.it/b.jpg", source(post, "b"));
    }

    @Test
    public void givesAnAnimatedSourceItsGifAsTheUrl() throws JSONException {
        JSONObject post = gallery("\"a\":{\"status\":\"valid\",\"e\":\"AnimatedImage\","
                + "\"s\":{\"gif\":\"https://i.redd.it/a.gif\",\"x\":10,\"y\":10}}", "a");
        assertTrue(GalleryRepair.repair(post, new FakeProbe()));
        JSONObject source = post.getJSONObject("media_metadata").getJSONObject("a").getJSONObject("s");
        assertEquals("https://i.redd.it/a.gif", source.getString("u"));
        assertEquals("https://i.redd.it/a.gif", source.getString("gif"));
    }

    @Test
    public void dropsItemsWhoseEntryIsMissing() throws JSONException {
        JSONObject post = gallery("\"a\":" + VALID, "a", "missing", "a");
        post.getJSONObject("gallery_data").getJSONArray("items").put(new JSONObject());
        FakeProbe probe = new FakeProbe();
        assertTrue(GalleryRepair.repair(post, probe));
        assertEquals(Arrays.asList("a", "a"), items(post));
        assertTrue(probe.asked.isEmpty());
    }

    @Test
    public void looksUpAnImageUsedTwiceOnce() throws JSONException {
        JSONObject post = gallery("\"a\":" + VALID + ",\"b\":" + FAILED, "a", "b", "b");
        FakeProbe probe = new FakeProbe();
        GalleryRepair.repair(post, probe);
        assertEquals(GalleryRepair.EXTENSIONS.size(), probe.asked.size());
        assertEquals(Arrays.asList("a"), items(post));
    }

    @Test
    public void changesNothingWhenNoItemIsLeft() throws JSONException {
        JSONObject post = gallery("\"b\":{\"status\":\"valid\",\"s\":{\"gif\":\"https://i.redd.it/b.gif\"}},"
                + "\"c\":" + FAILED, "missing", "c");
        String before = post.toString();
        assertFalse(GalleryRepair.repair(post, new FakeProbe()));
        assertEquals(before, post.toString());
    }

    @Test
    public void repairsAGalleryWhoseImagesAllFailed() throws JSONException {
        JSONObject post = new JSONObject(POST_1XNX8TW);
        FakeProbe probe = new FakeProbe("https://i.redd.it/xwhuxnx8cnzh1.png");
        assertTrue(GalleryRepair.repair(post, probe));
        assertEquals(Arrays.asList("d9rxacv8cnzh1", "xwhuxnx8cnzh1"), items(post));
        // The first from the thumbnail, the second by lookup.
        assertEquals("https://i.redd.it/d9rxacv8cnzh1.jpeg", source(post, "d9rxacv8cnzh1"));
        assertEquals("https://i.redd.it/xwhuxnx8cnzh1.png", source(post, "xwhuxnx8cnzh1"));
        assertEquals(Arrays.asList("https://i.redd.it/xwhuxnx8cnzh1.jpg", "https://i.redd.it/xwhuxnx8cnzh1.jpeg",
                "https://i.redd.it/xwhuxnx8cnzh1.png"), probe.asked);
    }

    @Test
    public void leavesOutAnUnprocessedImageThatIsntFound() throws JSONException {
        JSONObject post = new JSONObject(POST_1XWZQ2O);
        JSONObject first = post.getJSONObject("media_metadata").getJSONObject("1k2ptv41zs1i1");
        String firstBefore = first.toString();
        FakeProbe probe = new FakeProbe();
        assertTrue(GalleryRepair.repair(post, probe));
        assertEquals(Arrays.asList("1k2ptv41zs1i1", "7myoefe1zs1i1"), items(post));
        assertFalse(post.getJSONObject("media_metadata").has("bxsou3a1zs1i1"));
        assertEquals(firstBefore, post.getJSONObject("media_metadata").getJSONObject("1k2ptv41zs1i1").toString());
        assertEquals(GalleryRepair.EXTENSIONS.size(), probe.asked.size());
    }

    @Test
    public void findsAnUnprocessedImageByLookup() throws JSONException {
        JSONObject post = new JSONObject(POST_1XWZQ2O);
        FakeProbe probe = new FakeProbe("https://i.redd.it/bxsou3a1zs1i1.jpeg");
        assertTrue(GalleryRepair.repair(post, probe));
        assertEquals(Arrays.asList("1k2ptv41zs1i1", "bxsou3a1zs1i1", "7myoefe1zs1i1"), items(post));
        assertEquals("https://i.redd.it/bxsou3a1zs1i1.jpeg", source(post, "bxsou3a1zs1i1"));
    }
}
