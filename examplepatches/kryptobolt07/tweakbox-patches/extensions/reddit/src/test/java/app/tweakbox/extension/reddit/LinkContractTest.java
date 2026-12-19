package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/** Runs every recovered-content builder for a community post and a profile post through {@link LinkContract}. */
public class LinkContractTest {
    private static final ArchiveModel.Icons ICONS = name -> "https://example.com/" + name + ".png";

    private static JSONObject post(String community) throws Exception {
        JSONObject image = new JSONObject().put("url", "https://preview.redd.it/x.jpg?width=640").put("width", 640)
                .put("height", 480);
        return new JSONObject().put("id", "abc").put("title", "Hello").put("author", "alex")
                .put("author_fullname", "t2_alex").put("subreddit", community).put("subreddit_id", "t5_b")
                .put("created_utc", 1594905519L).put("num_comments", 2).put("url", "https://i.redd.it/x.jpg")
                .put("post_hint", "image").put("is_reddit_media_domain", true).put("domain", "i.redd.it")
                .put("preview", new JSONObject().put("images", new JSONArray().put(new JSONObject()
                        .put("source", image).put("resolutions", new JSONArray().put(image)))));
    }

    private static JSONObject comment(String community) throws Exception {
        return new JSONObject().put("id", "c1").put("link_id", "t3_abc").put("parent_id", "t3_abc")
                .put("author", "sam").put("author_fullname", "t2_sam").put("subreddit", community)
                .put("subreddit_id", "t5_b").put("body", "A reply").put("created_utc", 1594905600L)
                .put("link_title", "Hello");
    }

    private static JSONObject layout() throws Exception {
        return new JSONObject().put("trackingContext", new JSONObject());
    }

    /** Everything a builder returns for one post, so the walker sees each surface's own shape. */
    private static List<Object> surfaces(String community) throws Exception {
        JSONObject record = post(community);
        JSONObject full = ArchiveModel.post(record, null, ICONS);
        JSONObject row = new JSONObject(record.toString()).put("public_post", full);
        ActivityIndex.Item item = new ActivityIndex.Item("t3_abc", "abc", "Hello", community, 1594905519L,
                ActivityIndex.Source.ARCHIVE, false);
        ActivityIndex.Item reply = new ActivityIndex.Item("t1_c1", "abc", "A reply", community, 1594905600L,
                ActivityIndex.Source.ARCHIVE, false);
        List<Object> out = new ArrayList<>();
        out.add(ArchiveModel.card(record, null, true, ICONS));
        out.add(ArchiveModel.card(record, null, false, ICONS));
        out.add(full);
        out.add(ArchiveModel.pagePost(record, null));
        out.add(ArchiveModel.commentsPage(record, null, new JSONObject().put("trees", new JSONArray())));
        out.add(ArchiveModel.comment(comment(community), record, ICONS));
        out.add(ProfileRecovery.node(comment(community), null));
        out.add(SearchRows.mediaChild(item, row, layout(), true));
        out.add(SearchRows.child(item, row, null, layout()));
        out.add(SearchRows.child(reply, comment(community), record, layout()));
        return out;
    }

    @Test public void everyRecoveredNameOpensWhatItNames() throws Exception {
        for (String community : new String[]{"news", "u_alex"}) {
            List<Object> surfaces = surfaces(community);
            for (int i = 0; i < surfaces.size(); i++) {
                assertNotNull(community + " surface " + i + " was not built", surfaces.get(i));
                assertEquals(community + " surface " + i, new ArrayList<String>(),
                        LinkContract.violations(surfaces.get(i)));
            }
        }
    }

    @Test public void theContractCatchesMislinkedNames() throws Exception {
        JSONObject header = new JSONObject().put("__typename", "MetadataCell").put("detailsString", "u/alex")
                .put("detailsLink", "u_alex");
        JSONObject label = new JSONObject().put("__typename", "Subreddit").put("name", "u_alex")
                .put("prefixedName", "r/u_alex");
        JSONObject tap = new JSONObject().put("__typename", "SearchCommunityNavigationBehavior").put("name", "r/news");
        assertEquals(1, LinkContract.violations(header).size());
        assertFalse(LinkContract.violations(label).isEmpty());
        assertEquals(1, LinkContract.violations(tap).size());
    }

    @Test public void profileCommunityRoutesAcceptRedditsSpellings() {
        assertEquals("alex", ProfileLinks.owner("u_alex"));
        assertEquals("alex", ProfileLinks.owner("r/u_alex"));
        assertEquals("alex", ProfileLinks.owner("/r/U_alex"));
        assertNull(ProfileLinks.owner("news"));
        assertNull(ProfileLinks.owner("u_"));
        assertNull(ProfileLinks.owner("u_a/b"));
        assertNull(ProfileLinks.owner(null));
    }
}
