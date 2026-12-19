package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.*;

public class ThreadRecoveryTest {
    @Test public void latePlaceholderKeepsCachedMediaAndAuthor() throws Exception {
        JSONObject meta = new JSONObject("{'img1':{'status':'valid','e':'Image','m':'image/png',"
                + "'s':{'x':10,'y':10,'u':'https://i.redd.it/img1.png'}}}");
        JSONObject row = record("abc123").put("body", "**Photo**\n\n![img](img1)").put("media_metadata", meta);
        Archive owner = Archive.session();
        owner.rememberThread("t3_abc", Collections.singletonList(row));
        owner.rememberThread("t3_abc", Collections.singletonList(record("abc123").put("body", "[deleted]")));
        ThreadRecovery.Plan small = plan(deleted().put("id", "t1_abc123"));
        assertEquals(1, ThreadRecovery.apply(small, owner.knownComments(small.ids()), null, "Source"));
        JSONObject restored = small.gaps.get(0).tree.getJSONObject("node");
        assertEquals("archived", restored.getJSONObject("authorInfo").getString("name"));
        assertEquals(1, restored.getJSONObject("content").getJSONArray("richtextMedia").length());
        assertTrue(restored.getJSONObject("content").getString("richtext").contains("img1"));
        assertTrue(restored.getBoolean("isArchived"));
        small.postId = "t3_wrong";
        assertEquals(0, ThreadRecovery.apply(small, owner.knownComments(small.ids()), null, "Source"));
    }

    private static JSONObject comment(String id) throws Exception {
        return new JSONObject().put("__typename", "Comment").put("id", "t1_" + id)
                .put("authorInfo", new JSONObject().put("__typename", "Redditor")
                        .put("name", "original").put("id", "t2_old").put("prefixedName", "u/original"))
                .put("isLocked", false).put("isArchived", false).put("isSaved", true)
                .put("content", new JSONObject().put("markdown", "live").put("preview", "live")
                        .put("richtextMedia", new JSONArray().put("live-media")));
    }

    private static JSONObject deleted() throws Exception {
        return new JSONObject().put("__typename", "DeletedComment").put("createdAt", "1970-01-01T00:01:00Z");
    }

    private static ThreadRecovery.Plan plan(JSONObject... nodes) throws Exception {
        JSONArray trees = new JSONArray();
        for (JSONObject node : nodes) trees.put(new JSONObject().put("parentId", "t3_abc").put("node", node));
        return ThreadRecovery.plan(new JSONObject().put("postInfoById",
                new JSONObject().put("id", "t3_abc").put("trees", trees)));
    }

    private static JSONObject record(String id) throws Exception {
        return new JSONObject().put("id", id).put("link_id", "t3_abc").put("parent_id", "t3_abc")
                .put("created_utc", 60).put("author", "archived").put("body", "quoted \"reply\"");
    }

    private static JSONObject tree(int depth, String parent, JSONObject node, JSONObject more) throws Exception {
        return new JSONObject().put("depth", depth).put("parentId", parent == null ? JSONObject.NULL : parent)
                .put("childCount", 0).put("node", node == null ? JSONObject.NULL : node)
                .put("more", more == null ? JSONObject.NULL : more);
    }

    private static ThreadRecovery.Plan forest(JSONObject... trees) throws Exception {
        return ThreadRecovery.plan(new JSONObject().put("postInfoById", new JSONObject().put("id", "t3_abc")
                .put("commentCount", 9).put("commentForest", new JSONObject().put("trees", new JSONArray(Arrays.asList(trees))))));
    }

    private static JSONObject reply(String id, String parent, long created) throws Exception {
        return record(id).put("parent_id", parent).put("created_utc", created).put("body", "archived " + id);
    }

    @Test public void deletedCommentTakesTheIdItsRepliesName() throws Exception {
        ThreadRecovery.Plan plan = forest(tree(0, null, deleted(), null),
                tree(1, "t1_gone", null, new JSONObject().put("count", 3).put("cursor", "c")),
                tree(0, null, comment("a"), null));
        assertEquals(Collections.singletonList("t1_gone"), plan.ids());
        assertNull(plan.window());
        assertEquals(1, ThreadRecovery.apply(plan, Collections.singletonMap("t1_gone", record("gone")), null, "Source"));
        assertEquals("t1_gone", plan.gaps.get(0).tree.getJSONObject("node").getString("id"));
    }

    @Test public void discoverLeftOutRepliesOnlyWhereRedditSentEveryReply() throws Exception {
        ThreadRecovery.Plan plan = forest(tree(0, null, comment("a"), null), tree(1, "t1_a", comment("b"), null),
                tree(0, null, comment("c"), null),
                tree(1, "t1_c", null, new JSONObject().put("count", 2).put("cursor", "c")));
        int added = ThreadRecovery.discover(plan, Arrays.asList(
                reply("b", "t1_a", 70), reply("x", "t1_a", 80), reply("y", "t1_x", 90),
                reply("z", "t1_c", 85), reply("top", "t3_abc", 95),
                reply("gone", "t1_a", 99).put("body", "[deleted]")), "Source", true);
        assertEquals(3, added);
        JSONArray trees = plan.forests.get(0);
        assertEquals("t1_x", trees.getJSONObject(2).getJSONObject("node").getString("id"));
        assertEquals(1, trees.getJSONObject(2).getInt("depth"));
        assertEquals("t1_y", trees.getJSONObject(3).getJSONObject("node").getString("id"));
        assertEquals(2, trees.getJSONObject(3).getInt("depth"));
        assertEquals("t1_x", trees.getJSONObject(3).getString("parentId"));
        assertFalse(trees.toString().contains("t1_z"));
        assertEquals("t1_top", trees.getJSONObject(trees.length() - 1).getJSONObject("node").getString("id"));
    }

    @Test public void discoverTopLevelWhenTheWholeFirstLevelArrived() throws Exception {
        ThreadRecovery.Plan plan = forest(tree(0, null, comment("a"), null));
        assertEquals(1, ThreadRecovery.discover(plan, Collections.singletonList(reply("top", "t3_abc", 95)),
                "Source", true));
        assertEquals(0, plan.forests.get(0).getJSONObject(1).getInt("depth"));
        ThreadRecovery.Plan focused = forest(tree(0, null, comment("a"), null));
        assertEquals(0, ThreadRecovery.discover(focused, Collections.singletonList(reply("top", "t3_abc", 95)),
                "Source", false));
    }

    @Test public void keepExistingRowsAndMarkEveryTextRepresentation() throws Exception {
        JSONObject live = comment("a"), removed = comment("b").put("removedByCategory", "MODERATOR");
        ThreadRecovery.Plan plan = plan(live, removed);
        assertEquals(Collections.singletonList("t1_b"), plan.ids());
        assertEquals(1, ThreadRecovery.apply(plan, Collections.singletonMap("t1_b", record("b")), null, "Source"));
        assertTrue(removed.isNull("removedByCategory"));
        JSONObject content = removed.getJSONObject("content");
        assertTrue(content.getString("markdown").startsWith("Source"));
        assertTrue(content.getString("preview").startsWith("Source"));
        assertEquals(2, new JSONObject(content.getString("richtext")).getJSONArray("document").length());
        assertEquals("live", live.getJSONObject("content").getString("markdown"));
    }

    @Test public void rebuildOnlyUniqueMatchesAndNeverInheritIdentity() throws Exception {
        ThreadRecovery.Plan plan = plan(comment("a"), deleted());
        assertArrayEquals(new long[]{59, 61}, plan.window());
        assertEquals(1, ThreadRecovery.apply(plan, Collections.emptyMap(),
                Arrays.asList(record("a"), record("b")), "Source"));
        JSONObject node = plan.gaps.get(0).tree.getJSONObject("node");
        assertEquals("t1_b", node.getString("id"));
        assertTrue(node.getBoolean("isArchived"));
        assertFalse(node.getBoolean("isSaved"));
        assertFalse(node.toString().contains("original"));
        assertFalse(node.toString().contains("live-media"));
    }

    @Test public void collisionsMissingTemplateAndWrongPostLeavePlaceholder() throws Exception {
        for (ThreadRecovery.Plan plan : Arrays.asList(plan(comment("a"), deleted(), deleted()), plan(deleted()))) {
            assertEquals(0, ThreadRecovery.apply(plan, Collections.emptyMap(),
                    Collections.singletonList(record("b")), "Source"));
        }
        ThreadRecovery.Plan plan = plan(comment("a"), deleted());
        assertEquals(0, ThreadRecovery.apply(plan, Collections.emptyMap(),
                Arrays.asList(record("b"), record("c")), "Source"));
        assertEquals(0, ThreadRecovery.apply(plan, Collections.emptyMap(),
                Collections.singletonList(record("b").put("link_id", "t3_other")), "Source"));
    }

    @Test public void recoveredAuthorUsesTheirOwnAvatar() throws Exception {
        ThreadRecovery.Plan plan = plan(deleted().put("id", "t1_abc123"));
        ArchiveModel.Icons icons = name -> "archived".equals(name)
                ? "https://styles.redditmedia.com/t5_archived.png" : null;
        assertEquals(1, ThreadRecovery.apply(plan, Collections.singletonMap("t1_abc123", record("abc123")),
                null, "Source", icons));
        JSONObject author = plan.gaps.get(0).tree.getJSONObject("node").getJSONObject("authorInfo");
        assertEquals("https://styles.redditmedia.com/t5_archived.png",
                author.getJSONObject("iconSmall").getString("url"));

        ThreadRecovery.Plan fallback = plan(deleted().put("id", "t1_abc123"));
        assertEquals(1, ThreadRecovery.apply(fallback, Collections.singletonMap("t1_abc123", record("abc123")),
                null, "Source"));
        assertTrue(fallback.gaps.get(0).tree.getJSONObject("node").getJSONObject("authorInfo")
                .getJSONObject("iconSmall").getString("url")
                .startsWith("https://www.redditstatic.com/avatars/defaults/v2/avatar_default_"));
    }

    @Test public void skipTakedownsAndUnusableBodies() throws Exception {
        assertTrue(plan(deleted().put("isAdminTakedown", true),
                deleted().put("removedByCategory", "REDDIT")).gaps.isEmpty());
        ThreadRecovery.Plan plan = plan(comment("a").put("isRemoved", true));
        for (JSONObject record : Arrays.asList(record("a").put("body", "[deleted]"),
                record("a").put("removed_by_category", "reddit"), record("wrong"))) {
            assertEquals(0, ThreadRecovery.apply(plan, Collections.singletonMap("t1_a", record), null, "Source"));
        }
    }
}
