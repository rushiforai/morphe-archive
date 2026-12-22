/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.ui;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/**
 * #21: a save with more than 20 new images goes up as a draft of the first 20, then an edit with the
 * rest and the first 20 as Tumblr stored them. The JSON here has the shape the app sent on
 * 47.4.1.100 (2026-12-08): one image block per picture, newest picked last, a rows layout listing them
 * newest first, and a media map from each picture's identifier to its file.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class UploadSplitTest {
    private static String id(int picture) {
        return String.format("0000000%d-0000-3000-8000-000000000000", 100 + picture).substring(0, 36);
    }

    private static JSONObject image(int picture) throws Exception {
        JSONObject media = new JSONObject().put("url", "content://media/external/images/media/" + picture)
                .put("width", 240).put("height", 240).put("identifier", id(picture));
        return new JSONObject().put("type", "image").put("media", new JSONArray().put(media));
    }

    /** A post the way the app writes it: a text block first, then [pictures] images, the layout newest first. */
    private static JSONObject post(int pictures, String state) throws Exception {
        JSONArray content = new JSONArray().put(new JSONObject().put("type", "text").put("text", "hello"));
        JSONObject media = new JSONObject();
        for (int k = 0; k < pictures; k++) {
            content.put(image(k));
            media.put(id(k), "content://media/external/images/media/" + k);
        }
        JSONArray rows = new JSONArray();
        for (int block = pictures; block >= 0; block--) {
            rows.put(new JSONObject().put("blocks", new JSONArray().put(block)).put("mode", new JSONObject().put("type", "weighted")));
        }
        JSONArray layout = new JSONArray().put(new JSONObject().put("type", "rows").put("display", rows));
        return new JSONObject().put("type", "blocks").put("context", "Canvas").put("state", state).put("tags", "")
                .put("content", content).put("layout", layout).put("media", media).put("is_commercial", false);
    }

    private static Set<String> parts(int pictures) {
        Set<String> parts = new LinkedHashSet<>();
        for (int k = 0; k < pictures; k++) parts.add(id(k));
        return parts;
    }

    /** What Tumblr hands back for [sent]: each image block as it stored it, with a media key in place of the file. */
    private static String fetched(JSONArray sent) throws Exception {
        JSONArray content = new JSONArray();
        for (int k = 0; k < sent.length(); k++) {
            JSONObject block = sent.getJSONObject(k);
            if (!block.getString("type").equals("image")) {
                content.put(block);
                continue;
            }
            JSONObject media = block.getJSONArray("media").getJSONObject(0);
            JSONObject stored = new JSONObject().put("media_key", "key-" + media.optString("identifier", media.optString("media_key")))
                    .put("type", "image/png").put("width", 240).put("height", 240).put("url", "https://64.media.tumblr.com/x/s240x240/" + k + ".png");
            content.put(new JSONObject().put("type", "image").put("media", new JSONArray().put(stored)));
        }
        return new JSONObject().put("meta", new JSONObject().put("status", 200).put("msg", "OK"))
                .put("response", new JSONObject().put("object_type", "post").put("id", 835472638962974720L)
                        .put("id_string", "835472638962974720").put("content", content)).toString();
    }

    private static List<Integer> rowBlocks(JSONObject json) throws Exception {
        List<Integer> blocks = new ArrayList<>();
        JSONArray display = json.getJSONArray("layout").getJSONObject(0).getJSONArray("display");
        for (int k = 0; k < display.length(); k++) {
            JSONArray row = display.getJSONObject(k).getJSONArray("blocks");
            for (int b = 0; b < row.length(); b++) blocks.add(row.getInt(b));
        }
        return blocks;
    }

    @Test
    public void twentyOrFewerFilesGoAsTheAppSentThem() throws Exception {
        assertNull(UploadSplit.of(post(20, "published").toString(), parts(20)));
        assertNull(UploadSplit.of(post(5, "published").toString(), parts(5)));
    }

    @Test
    public void twentyOneImagesGoUpAsTwentyThenOne() throws Exception {
        UploadSplit split = UploadSplit.of(post(21, "published").toString(), parts(21));
        assertEquals(2, split.steps());
        assertEquals(new LinkedHashSet<>(parts(20)), split.files(0));
        assertEquals(Collections.singleton(id(20)), split.files(1));
    }

    @Test
    public void thirtyImagesGoUpAsTwentyThenTen() throws Exception {
        UploadSplit split = UploadSplit.of(post(30, "published").toString(), parts(30));
        assertEquals(2, split.steps());
        assertEquals(20, split.files(0).size());
        assertEquals(10, split.files(1).size());
        assertTrue(split.files(1).contains(id(29)));
    }

    @Test
    public void aNewPostsFirstTurnIsADraftOfTheFirstTwentyWithTheTextAndItsLayout() throws Exception {
        JSONObject post = post(21, "private");
        post.put("publish_on", "2026-12-25T10:00:00-05:00");
        UploadSplit split = UploadSplit.of(post.toString(), parts(21));
        JSONObject first = split.request(0, true);

        assertEquals("draft", first.getString("state"));
        assertFalse(first.has("publish_on"));
        JSONArray content = first.getJSONArray("content");
        assertEquals(21, content.length());
        assertEquals("text", content.getJSONObject(0).getString("type"));
        assertEquals(id(19), content.getJSONObject(20).getJSONArray("media").getJSONObject(0).getString("identifier"));
        // The rows still list every block sent once, newest first, with picture 20's row gone.
        List<Integer> blocks = rowBlocks(first);
        assertEquals(21, blocks.size());
        assertEquals(Integer.valueOf(20), blocks.get(0));
        assertEquals(Integer.valueOf(0), blocks.get(20));
        assertEquals(20, first.getJSONObject("media").length());
        assertFalse(first.getJSONObject("media").has(id(20)));
        assertEquals("Canvas", first.getString("context"));
        assertFalse(first.getBoolean("is_commercial"));
    }

    @Test
    public void theLastTurnIsThePostAsWrittenWithTheFirstTwentyAsTumblrStoredThem() throws Exception {
        JSONObject post = post(21, "private");
        post.put("publish_on", "2026-12-25T10:00:00-05:00");
        UploadSplit split = UploadSplit.of(post.toString(), parts(21));
        JSONObject first = split.request(0, true);
        assertTrue(split.took(0, fetched(first.getJSONArray("content"))));

        JSONObject last = split.request(1, true);
        assertEquals("private", last.getString("state"));
        assertEquals("2026-12-25T10:00:00-05:00", last.getString("publish_on"));
        JSONArray content = last.getJSONArray("content");
        assertEquals(22, content.length());
        assertEquals("text", content.getJSONObject(0).getString("type"));
        for (int k = 1; k <= 20; k++) {
            JSONObject media = content.getJSONObject(k).getJSONArray("media").getJSONObject(0);
            assertEquals("key-" + id(k - 1), media.getString("media_key"));
            assertFalse(media.has("identifier"));
        }
        assertEquals(id(20), content.getJSONObject(21).getJSONArray("media").getJSONObject(0).getString("identifier"));
        assertEquals(post.getJSONArray("layout").toString(), last.getJSONArray("layout").toString());
        assertEquals(1, last.getJSONObject("media").length());
        assertTrue(last.getJSONObject("media").has(id(20)));
    }

    @Test
    public void anEditKeepsItsStateInEveryTurn() throws Exception {
        UploadSplit split = UploadSplit.of(post(25, "published").toString(), parts(25));
        JSONObject first = split.request(0, false);
        assertEquals("published", first.getString("state"));
        assertTrue(split.took(0, fetched(first.getJSONArray("content"))));
        assertEquals("published", split.request(1, false).getString("state"));
    }

    @Test
    public void storedBlocksThatDontLineUpAreRefusedAndNothingIsTaken() throws Exception {
        UploadSplit split = UploadSplit.of(post(21, "published").toString(), parts(21));
        JSONArray sent = split.request(0, true).getJSONArray("content");

        JSONArray short1 = new JSONArray(sent.toString());
        short1.remove(short1.length() - 1);
        assertFalse(split.took(0, fetched(short1)));

        JSONObject swapped = new JSONObject(fetched(sent));
        swapped.getJSONObject("response").getJSONArray("content").put(3, new JSONObject().put("type", "text").put("text", "x"));
        assertFalse(split.took(0, swapped.toString()));

        assertFalse(split.took(0, "{\"meta\":{\"status\":200},\"response\":{}}"));
        // Nothing was taken, so the last turn still carries the app's own first twenty.
        JSONArray last = split.request(1, true).getJSONArray("content");
        assertEquals(id(0), last.getJSONObject(1).getJSONArray("media").getJSONObject(0).getString("identifier"));
    }

    @Test
    public void storedContentIsReadFromEachShapeOfAnswer() throws Exception {
        JSONArray content = new JSONArray().put(new JSONObject().put("type", "text"));
        JSONObject direct = new JSONObject().put("response", new JSONObject().put("content", content));
        JSONObject wrapped = new JSONObject().put("response", new JSONObject().put("post", new JSONObject().put("content", content)));
        JSONObject listed = new JSONObject().put("response", new JSONObject().put("posts", new JSONArray().put(new JSONObject().put("content", content))));
        assertEquals(1, UploadSplit.storedContent(direct).length());
        assertEquals(1, UploadSplit.storedContent(wrapped).length());
        assertEquals(1, UploadSplit.storedContent(listed).length());
        assertNull(UploadSplit.storedContent(new JSONObject().put("response", new JSONArray())));
    }

    @Test
    public void aLayoutKeepsOnlyTheBlocksSentAtTheirNewPlaces() throws Exception {
        JSONArray rows = new JSONArray()
                .put(new JSONObject().put("blocks", new JSONArray().put(0).put(3)))
                .put(new JSONObject().put("blocks", new JSONArray().put(2)))
                .put(new JSONObject().put("blocks", new JSONArray().put(1).put(4)));
        JSONArray layout = new JSONArray()
                .put(new JSONObject().put("type", "rows").put("display", rows).put("truncate_after", 2))
                .put(new JSONObject().put("type", "ask").put("blocks", new JSONArray().put(0).put(1))
                        .put("attribution", new JSONObject().put("type", "blog")))
                .put(new JSONObject().put("type", "condensed").put("blocks", new JSONArray().put(0)));
        // Blocks 2 and 4 wait for a later turn.
        JSONArray out = UploadSplit.layout(layout, Arrays.asList(0, 1, 3));

        assertEquals(2, out.length());
        JSONObject kept = out.getJSONObject(0);
        assertEquals("[{\"blocks\":[0,2]},{\"blocks\":[1]}]", kept.getJSONArray("display").toString());
        assertEquals("Keep reading moves to the last block sent before it", 1, kept.getInt("truncate_after"));
        assertEquals("[0,1]", out.getJSONObject(1).getJSONArray("blocks").toString());
        assertEquals("blog", out.getJSONObject(1).getJSONObject("attribution").getString("type"));

        JSONArray early = UploadSplit.layout(new JSONArray().put(new JSONObject().put("type", "rows")
                .put("display", new JSONArray().put(new JSONObject().put("blocks", new JSONArray().put(4)))).put("truncate_after", 0)), Arrays.asList(1, 4));
        assertFalse("nothing sent sits before it, so Keep reading waits for the last turn", early.getJSONObject(0).has("truncate_after"));
        assertEquals(0, UploadSplit.layout(layout, Collections.emptyList()).length());
    }

    @Test
    public void savesThatCantBeSplitSafelyGoAsTheAppSentThem() throws Exception {
        JSONObject reblog = post(21, "published").put("parent_post_id", "1").put("reblog_key", "k");
        assertNull(UploadSplit.of(reblog.toString(), parts(21)));

        Set<String> extra = parts(21);
        extra.add("not-in-the-content");
        assertNull("a file no block names", UploadSplit.of(post(21, "published").toString(), extra));

        JSONObject twice = post(21, "published");
        twice.getJSONArray("content").put(image(3));
        assertNull("one file named by two blocks", UploadSplit.of(twice.toString(), parts(21)));

        assertNull(UploadSplit.of(new JSONObject().put("state", "draft").toString(), parts(21)));
    }

    @Test
    public void onlyTumblrPostSavesAreSplit() {
        assertTrue(UploadSplit.savesPost("POST", "api-http2.tumblr.com", "/v2/blog/someblog/posts"));
        assertTrue(UploadSplit.savesPost("PUT", "api.tumblr.com", "/v2/blog/someblog/posts/835472638962974720"));
        assertFalse(UploadSplit.savesPost("PUT", "api.tumblr.com", "/v2/blog/someblog/posts"));
        assertFalse(UploadSplit.savesPost("GET", "api.tumblr.com", "/v2/blog/someblog/posts/1"));
        assertFalse(UploadSplit.savesPost("POST", "api.tumblr.com", "/v2/blog/someblog/post/delete"));
        assertFalse(UploadSplit.savesPost("PUT", "api.tumblr.com", "/v2/blog/someblog/posts/12ab"));
        assertFalse(UploadSplit.savesPost("POST", "eviltumblr.com", "/v2/blog/someblog/posts"));
        assertFalse(UploadSplit.savesPost("POST", "api.tumblr.com", "/v2/user/posts"));
        assertEquals("someblog", UploadSplit.blog("/v2/blog/someblog/posts"));
        assertNull(UploadSplit.editedId("/v2/blog/someblog/posts"));
        assertEquals("835472638962974720", UploadSplit.editedId("/v2/blog/someblog/posts/835472638962974720"));
    }

    @Test
    public void partsAreToldApartByTheirContentDisposition() {
        String file = "form-data; name=\"62cb1e52-ea95-354e-8c44-36cdbfb55e75\"; filename=\"ht21-17.png\"";
        assertEquals("62cb1e52-ea95-354e-8c44-36cdbfb55e75", UploadSplit.partName(file));
        assertTrue(UploadSplit.isFile(file));
        assertEquals("json", UploadSplit.partName("form-data; name=\"json\""));
        assertFalse(UploadSplit.isFile("form-data; name=\"json\""));
        assertNull(UploadSplit.partName(null));
        assertNull(UploadSplit.partName("form-data"));
    }

    @Test
    public void theCreatedIdAndAnswerAreReadAndWritten() throws Exception {
        assertEquals("835472638962974720", UploadSplit.createdId(
                "{\"meta\":{\"status\":201},\"response\":{\"id\":835472638962974720,\"id_string\":\"835472638962974720\"}}"));
        assertEquals("12", UploadSplit.createdId("{\"response\":{\"id\":12}}"));
        assertNull(UploadSplit.createdId("{\"response\":{\"id\":\"x\"}}"));
        assertNull(UploadSplit.createdId("{\"response\":[]}"));
        JSONObject created = new JSONObject(UploadSplit.asCreated(
                "{\"meta\":{\"status\":200,\"msg\":\"OK\"},\"response\":{\"id\":\"12\",\"state\":\"private\"}}"));
        assertEquals(201, created.getJSONObject("meta").getInt("status"));
        assertEquals("Created", created.getJSONObject("meta").getString("msg"));
        assertEquals("private", created.getJSONObject("response").getString("state"));
        JSONObject failure = new JSONObject(UploadSplit.failure("why"));
        assertEquals(400, failure.getJSONObject("meta").getInt("status"));
        assertEquals("why", failure.getJSONArray("errors").getJSONObject(0).getString("detail"));
    }

    // A body and sink shaped like Tumblr's renamed Okio: writeTo takes an interface of obfuscated methods.

    public interface Sink {
        Sink a(byte[] bytes, int offset, int count);

        Sink b(String text);

        Sink c(Bytes string);

        Sink d(byte[] bytes);

        Sink e(String text, java.nio.charset.Charset charset);

        Sink f(long value);

        Sink g(Object byteString);

        void flush();
    }

    /** Like a segmented byte string: its own array is empty, the full copy comes from another method. */
    public static final class Bytes {
        private final byte[] all;

        Bytes(byte[] all) {
            this.all = all;
        }

        public byte[] data() {
            return new byte[0];
        }

        public byte[] copy() {
            return all.clone();
        }
    }

    public interface Write {
        void to(Sink sink);
    }

    public static final class Body {
        private final Write write;

        Body(Write write) {
            this.write = write;
        }

        public void writeTo(Sink sink) {
            write.to(sink);
        }
    }

    @Test
    public void aBodysBytesAreReadThroughEachKindOfWrite() throws Exception {
        byte[] json = "{\"state\":\"draft\"}".getBytes(StandardCharsets.UTF_8);
        assertArrayEquals(json, UploadSplit.bytesOf(new Body(sink -> sink.a(json, 0, json.length).flush())));
        assertArrayEquals(json, UploadSplit.bytesOf(new Body(sink -> sink.a(new byte[]{9, 9}, 0, 0).d(json))));
        assertArrayEquals(json, UploadSplit.bytesOf(new Body(sink -> sink.b("{\"state\":").b("\"draft\"}"))));
        assertArrayEquals(json, UploadSplit.bytesOf(new Body(sink -> sink.c(new Bytes(json)))));
        assertArrayEquals(json, UploadSplit.bytesOf(new Body(sink -> sink.e("{\"state\":\"draft\"}", StandardCharsets.UTF_8))));
    }

    @Test
    public void aBodyOfAClassThatIsntPublicIsReadToo() throws Exception {
        byte[] json = "{\"state\":\"private\"}".getBytes(StandardCharsets.UTF_8);
        assertArrayEquals(json, UploadSplit.bytesOf(app.hushtumblr.extension.tumblr.ui.bodies.HiddenBodies.of(json)));
    }

    @Test
    public void aByteStringOfAClassThatIsntPublicIsReadToo() throws Exception {
        byte[] json = "{\"state\":\"draft\"}".getBytes(StandardCharsets.UTF_8);
        Object string = app.hushtumblr.extension.tumblr.ui.bodies.HiddenBodies.byteString(json);
        assertArrayEquals(json, UploadSplit.bytesOf(new Body(sink -> sink.g(string))));
    }

    /** Like a byte string with a view that throws (an unsupported conversion) next to one that works. */
    public static final class Partial {
        private final byte[] all;

        Partial(byte[] all) {
            this.all = all;
        }

        public byte[] asNative() {
            throw new UnsupportedOperationException("no native view");
        }

        public byte[] copy() {
            return all.clone();
        }
    }

    @Test
    public void aByteStringViewThatThrowsDoesntStopTheOthers() throws Exception {
        byte[] json = "{\"state\":\"draft\"}".getBytes(StandardCharsets.UTF_8);
        assertArrayEquals(json, UploadSplit.bytesOf(new Body(sink -> sink.g(new Partial(json)))));
    }

    @Test
    public void mediaThePostAlreadyHadGoesInEveryTurnAndOnlyAnotherTurnsNewFilesStayOut() throws Exception {
        JSONObject post = post(25, "private");
        post.getJSONObject("media").put("existing-media", "https://64.media.tumblr.com/x/s640x640/old.png");
        UploadSplit split = UploadSplit.of(post.toString(), parts(25));
        JSONObject first = split.request(0, true);
        assertTrue(first.getJSONObject("media").has("existing-media"));
        assertEquals(21, first.getJSONObject("media").length());
        for (int k = 20; k < 25; k++) assertFalse(first.getJSONObject("media").has(id(k)));
        assertTrue(split.took(0, fetched(first.getJSONArray("content"))));
        JSONObject last = split.request(1, true);
        assertTrue(last.getJSONObject("media").has("existing-media"));
        assertEquals(6, last.getJSONObject("media").length());
        for (int k = 0; k < 20; k++) assertFalse(last.getJSONObject("media").has(id(k)));
    }

    @Test
    public void aWriteThatIsntBytesOrTextStopsTheRead() {
        assertThrows(UnsupportedOperationException.class, () -> UploadSplit.bytesOf(new Body(sink -> sink.f(7L))));
        assertThrows(IllegalStateException.class, () -> UploadSplit.bytesOf(new Object()));
    }
}
