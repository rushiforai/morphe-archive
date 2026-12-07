/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.TlJsonSamples.Kind;
import org.telegram.tgnet.TlJsonSamples.TL_keyed;
import org.telegram.tgnet.TlJsonSamples.TL_named;
import org.telegram.tgnet.TlJsonSamples.TL_oddConstructor;
import org.telegram.tgnet.TlJsonSamples.TL_sample;

/** View JSON's writer (#144): a TL object's fields by reflection, as JSON Android's own parser reads back. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class TlJsonTest {
    private static List<String> keys(JSONObject object) {
        List<String> keys = new ArrayList<>();
        for (Iterator<String> each = object.keys(); each.hasNext(); ) keys.add(each.next());
        return keys;
    }

    private static TL_oddConstructor small(int value) {
        TL_oddConstructor small = new TL_oddConstructor();
        small.value = value;
        return small;
    }

    @Test public void aTlObjectComesOutUnderItsSchemaNamesBaseClassFirst() throws Exception {
        TL_sample sample = new TL_sample();
        sample.id = 42;
        sample.message = "hi";
        sample.zeta = 9L;
        sample.alpha = true;
        sample.ratio = 0.5;
        sample.scale = Float.NaN;
        sample.bytes = new byte[] {1, 2, 3};
        sample.numbers = new int[] {1, 2};
        sample.kind = Kind.PHOTO;
        sample.helper = new StringBuilder("not Telegram's");
        sample.networkType = 3;
        JSONObject json = new JSONObject(TlJson.of(sample));
        assertEquals("the name, the constructor, the base's fields, then the class's own, each in name order; "
                        + "statics, transients and TLObject's own bookkeeping left out",
                Arrays.asList("_", "constructor", "id", "message", "alpha", "bytes", "extra", "helper", "items", "kind",
                        "linked", "numbers", "ratio", "scale", "zeta"), keys(json));
        assertEquals("TL_sample", json.getString("_"));
        assertEquals("0x94345242", json.getString("constructor"));
        assertEquals(42, json.getInt("id"));
        assertEquals("hi", json.getString("message"));
        assertTrue(json.getBoolean("alpha"));
        assertEquals("AQID", json.getString("bytes"));
        assertTrue(json.isNull("extra"));
        assertEquals("anything that isn't Telegram's is named, never walked", "<StringBuilder>", json.getString("helper"));
        assertEquals(0, json.getJSONArray("items").length());
        assertEquals("PHOTO", json.getString("kind"));
        assertEquals("[1,2]", json.getJSONArray("numbers").toString());
        assertEquals(0.5, json.getDouble("ratio"), 0);
        assertEquals("NaN", json.getString("scale"));
        assertEquals(9L, json.getLong("zeta"));
    }

    @Test public void theTextIsIndentedTwoSpacesALevel() {
        assertEquals("a constructor field that isn't an int is left out",
                "{\n  \"_\": \"TL_oddConstructor\",\n  \"value\": 3\n}", TlJson.of(small(3)));
        Map<String, Object> parts = new LinkedHashMap<>();
        parts.put("user", small(3));
        parts.put("full", null);
        assertEquals("{\n  \"user\": {\n    \"_\": \"TL_oddConstructor\",\n    \"value\": 3\n  },\n  \"full\": null\n}",
                TlJson.named(parts));
        assertEquals("{}", TlJson.named(new LinkedHashMap<>()));
        assertEquals("null", TlJson.of(null));
    }

    @Test public void aMessageWalksIntoItsMediaAndLists() throws Exception {
        TLRPC.Message message = new TLRPC.Message();
        message.id = 77;
        TLRPC.TL_peerUser peer = new TLRPC.TL_peerUser();
        peer.user_id = 5;
        message.peer_id = peer;
        TLRPC.TL_messageMediaPhoto media = new TLRPC.TL_messageMediaPhoto();
        media.photo = new TLRPC.Photo();
        TLRPC.TL_photoSize size = new TLRPC.TL_photoSize();
        size.type = "x";
        media.photo.sizes.add(size);
        message.media = media;
        JSONObject json = new JSONObject(TlJson.of(message));
        assertEquals("Message", json.getString("_"));
        assertEquals(77, json.getInt("id"));
        assertEquals("TL_peerUser", json.getJSONObject("peer_id").getString("_"));
        assertEquals(5, json.getJSONObject("peer_id").getLong("user_id"));
        JSONObject read = json.getJSONObject("media");
        assertEquals("TL_messageMediaPhoto", read.getString("_"));
        assertTrue("a field the base class declares", read.isNull("document"));
        JSONObject first = read.getJSONObject("photo").getJSONArray("sizes").getJSONObject(0);
        assertEquals("TL_photoSize", first.getString("_"));
        assertEquals("x", first.getString("type"));
        assertTrue(json.isNull("reactions"));
    }

    @Test public void loopsLongListsBigBytesAndDeepChainsStopWithANote() throws Exception {
        TL_sample sample = new TL_sample();
        sample.linked = sample;
        for (int i = 0; i < TlJson.MAX_ITEMS + 5; i++) sample.items.add(i);
        sample.bytes = new byte[TlJson.MAX_BYTES + 1];
        TL_oddConstructor shared = small(1);
        sample.extra = new LinkedHashMap<>();
        sample.extra.put("first", shared);
        sample.extra.put("second", shared);
        JSONObject json = new JSONObject(TlJson.of(sample));
        assertEquals("<TL_sample again>", json.getString("linked"));
        JSONArray items = json.getJSONArray("items");
        assertEquals(TlJson.MAX_ITEMS + 1, items.length());
        assertEquals(TlJson.MAX_ITEMS - 1, items.getInt(TlJson.MAX_ITEMS - 1));
        assertEquals("<5 more>", items.getString(TlJson.MAX_ITEMS));
        assertEquals("<" + (TlJson.MAX_BYTES + 1) + " bytes>", json.getString("bytes"));
        assertEquals("an object met twice off its own path is written both times",
                1, json.getJSONObject("extra").getJSONObject("second").getInt("value"));
        assertEquals(1, json.getJSONObject("extra").getJSONObject("first").getInt("value"));

        TL_sample top = new TL_sample();
        TL_sample at = top;
        for (int depth = 1; depth <= TlJson.MAX_DEPTH + 5; depth++) {
            TL_sample next = new TL_sample();
            next.id = depth;
            at.linked = next;
            at = next;
        }
        JSONObject level = new JSONObject(TlJson.of(top));
        for (int depth = 1; depth < TlJson.MAX_DEPTH; depth++) {
            level = level.getJSONObject("linked");
            assertEquals(depth, level.getInt("id"));
        }
        assertEquals("<deeper than " + TlJson.MAX_DEPTH + " levels>", level.getString("linked"));
    }

    @Test public void textIsEscapedAndReadsBackTheSame() throws Exception {
        String text = "quote \" back \\ line\n tab\t return\r " + (char) 1 + " separator" + (char) 0x2028 + " done";
        TL_sample sample = new TL_sample();
        sample.message = text;
        String written = TlJson.of(sample);
        assertEquals(text, new JSONObject(written).getString("message"));
        assertTrue(written, written.contains("\\" + "u0001"));
        assertTrue(written, written.contains("\\" + "u2028"));
        for (String line : written.split("\n")) assertFalse("each line stays one line: " + line, line.indexOf('\r') >= 0);
    }

    private static TL_keyed keyed() {
        TL_keyed keyed = new TL_keyed();
        keyed.id = 42;
        keyed.access_hash = -1234567890123L;
        keyed.file_reference = new byte[] {1, 2, 3};
        keyed.key = new byte[] {4, 5};
        keyed.iv = new byte[] {6};
        keyed.thumb_reference = new byte[] {7};
        keyed.named = new TL_named();
        keyed.named.key = "colour";
        return keyed;
    }

    @Test public void keyFieldsAreHiddenUnlessAskedFor() throws Exception {
        String hidden = TlJson.of(keyed());
        assertEquals("the one-argument form hides them", hidden, TlJson.of(keyed(), false));
        JSONObject json = new JSONObject(hidden);
        assertEquals(42, json.getLong("id"));
        for (String field : Arrays.asList("access_hash", "file_reference", "key", "iv")) {
            assertEquals(field, TlJson.HIDDEN, json.getString(field));
        }
        assertFalse(hidden, hidden.contains("1234567890123"));
        assertEquals("a field that only looks like one stays", "Bw==", json.getString("thumb_reference"));
        assertTrue(json.isNull("nothing_hidden"));
        assertEquals("text named key is a name, not a key", "colour", json.getJSONObject("named").getString("key"));
        assertTrue("nothing to hide stays null", json.getJSONObject("named").isNull("file_reference"));

        JSONObject shown = new JSONObject(TlJson.of(keyed(), true));
        assertEquals(-1234567890123L, shown.getLong("access_hash"));
        assertEquals("AQID", shown.getString("file_reference"));
        assertEquals("BAU=", shown.getString("key"));
        assertEquals("Bg==", shown.getString("iv"));

        Map<String, Object> parts = new LinkedHashMap<>();
        parts.put("user", keyed());
        Map<String, Object> loose = new LinkedHashMap<>();
        loose.put("access_hash", 5L);
        parts.put("full", loose);
        JSONObject named = new JSONObject(TlJson.named(parts));
        assertEquals(TlJson.HIDDEN, named.getJSONObject("user").getString("access_hash"));
        assertEquals("a map's entry by that name too", TlJson.HIDDEN, named.getJSONObject("full").getString("access_hash"));
        JSONObject namedShown = new JSONObject(TlJson.named(parts, true));
        assertEquals(-1234567890123L, namedShown.getJSONObject("user").getLong("access_hash"));
        assertEquals(5L, namedShown.getJSONObject("full").getLong("access_hash"));
    }

    @Test public void theSearchKeepsMatchingLinesAsTheyWereIndented() {
        TL_sample sample = new TL_sample();
        sample.id = 42;
        sample.message = "Hello there";
        String json = TlJson.of(sample);
        assertEquals("case aside", "  \"message\": \"Hello there\",", TlJson.filter(json, "HELLO"));
        assertEquals("every matching line in order, the query trimmed", "  \"id\": 42,\n  \"items\": [],", TlJson.filter(json, " \"i"));
        assertSame(json, TlJson.filter(json, ""));
        assertSame(json, TlJson.filter(json, "   "));
        assertSame(json, TlJson.filter(json, null));
        assertEquals("", TlJson.filter(json, "nothing like this"));
    }
}
