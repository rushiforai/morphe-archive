/*
 * Copyright (C) 2026 toidicakhia
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package me.toidicakhia.extension.locket.captions.social;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.HashSet;
import java.util.Set;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.jupiter.api.Test;

class LocketSocialCaptionsTransportTest {
    private static final MapLocationCaption.Spec MAP = new MapLocationCaption.Spec(
            "https://maps.google.com/?q=River+Park&notes=keep%2Cthis", null, null, "River Park");
    private static final InstagramCaption.Spec INSTAGRAM =
            new InstagramCaption.Spec("river.park", "opaque-id:123");
    private static final MapLocationCaption.Spec COORDINATES = new MapLocationCaption.Spec(
            null, "-90.0", "+180.00", "Signed edge");

    @Test void staticContentSchemaAndContentRemainComplete() throws Exception {
        JSONArray merged = LocketSocialCaptions.mergeOverlayItems(stock(), MAP, true, INSTAGRAM, true);
        JSONObject map = item(merged, LocketSocialCaptions.MAP_ID);
        assertTrue(map.has("caption"));
        assertFalse(map.has("data"));
        assertFalse(map.has("kind"));
        JSONObject caption = map.getJSONObject("caption");
        assertEquals("static_content", caption.getString("type"));
        assertEquals("remote", map.getString("source"));
        assertEquals("River Park • Map\n" + MAP.url, caption.getString("text"));
        assertEquals("#FFFFFFFF", caption.getString("text_color"));
        assertEquals(2, caption.getJSONObject("background").getJSONArray("colors").length());
        assertEquals(3, caption.getInt("max_lines"));
        JSONObject instagram = item(merged, LocketSocialCaptions.INSTAGRAM_ID).getJSONObject("caption");
        assertEquals("Instagram\n@river.park\nID opaque-id:123", instagram.getString("text"));
        assertEquals(3, instagram.getJSONObject("background").getJSONArray("colors").length());
        assertFalse(caption.has("native_map_card"));
        assertFalse(instagram.has("native_instagram_card"));
        assertEquals(caption.getString("text"), MapLocationCaption.create(MAP).text());
        assertEquals(instagram.getString("text"), InstagramCaption.create(INSTAGRAM).text());
    }

    @Test void everyLocationAndProfileFormPreservesFullText() throws Exception {
        MapLocationCaption.Value coordinates = MapLocationCaption.create(COORDINATES);
        String text = LocketSocialCaptions.mapSection(coordinates).getJSONArray("items")
                .getJSONObject(0).getJSONObject("caption").getString("text");
        assertEquals("Signed edge • -90, 180\nhttps://www.google.com/maps/search/?api=1&query=-90%2C180", text);
        MapLocationCaption.Value geo = MapLocationCaption.create(
                new MapLocationCaption.Spec("geo:0,0?q=River%20Park", null, null, null));
        assertEquals("Open map\ngeo:0,0?q=River%20Park", LocketSocialCaptions.mapSection(geo)
                .getJSONArray("items").getJSONObject(0).getJSONObject("caption").getString("text"));
        InstagramCaption.Value simple = InstagramCaption.create(new InstagramCaption.Spec("@River_12", ""));
        String profile = LocketSocialCaptions.instagramSection(simple).getJSONArray("items")
                .getJSONObject(0).getJSONObject("caption").getString("text");
        assertEquals("Instagram\n@River_12", profile);
    }

    @Test void switchOffIsNullAndPreservesAllStockUnknownValues() throws Exception {
        JSONArray stock = stock();
        String before = stock.toString();
        assertNull(LocketSocialCaptions.mergeOverlayItems(stock, null, false, null, false));
        assertEquals(before, stock.toString());
        assertEquals(before, LocketSocialCaptions.mergeOverlayItemsJson(before, null, false, null, false));
        // Clone-on-write null means unchanged (previous convenience implementation was incorrect).
    }

    @Test void removalIsIndependentAndNeverDestroysStockOrUnknownMetadata() throws Exception {
        JSONArray merged = LocketSocialCaptions.mergeOverlayItems(stock(), MAP, true, INSTAGRAM, true);
        JSONObject map = item(merged, LocketSocialCaptions.MAP_ID);
        JSONObject caption = map.getJSONObject("caption");
        map.put("unknown_number", 3.25);
        caption.put("explicit_null", JSONObject.NULL);
        caption.put("unknown_object", new JSONObject().put("enabled", false));
        merged.getJSONObject(1).put("opaque_section", "keep me");
        JSONArray off = LocketSocialCaptions.mergeOverlayItems(merged, null, false, null, false);
        assertEquals(1212345, off.getJSONObject(0).getInt("opaque_integer"));
        assertEquals(1234567890123456789L, off.getJSONObject(0).getLong("opaque_long"));
        assertEquals(3.25d, off.getJSONObject(0).getDouble("opaque_decimal"));
        assertTrue(off.getJSONObject(0).has("opaque_boolean_false"));
        assertTrue(off.getJSONObject(0).getBoolean("opaque_boolean_false") == false);
        assertEquals(JSONObject.NULL, off.getJSONObject(0).get("opaque_null"));
        assertTrue(off.getJSONObject(0).getString("section").equals("General"));
        assertEquals(3, off.getJSONObject(0).getJSONArray("items").length());
        assertNull(off.getJSONObject(0).optString("unknown", null));
        assertEquals(2, off.length());
        assertEquals("Map location", off.getJSONObject(1).getString("section"));
        assertEquals("keep me", off.getJSONObject(1).getString("opaque_section"));
        assertEquals(0, off.getJSONObject(1).getJSONArray("items").length());
        assertNull(item(off, LocketSocialCaptions.INSTAGRAM_ID));
    }

    @Test void independentlyOffAndIdempotentPreservesUnknownOnGeneratedItem() throws Exception {
        JSONArray both = LocketSocialCaptions.mergeOverlayItems(stock(), MAP, true, INSTAGRAM, true);
        JSONObject kept = item(both, LocketSocialCaptions.MAP_ID).getJSONObject("caption");
        kept.put("unknown", new JSONArray().put("unchanged"));
        JSONArray mapOnly = LocketSocialCaptions.mergeOverlayItems(both, MAP, true, INSTAGRAM, false);
        assertEquals("unchanged", item(mapOnly, LocketSocialCaptions.MAP_ID)
                .getJSONObject("caption").getJSONArray("unknown").getString(0));
        assertNull(item(mapOnly, LocketSocialCaptions.INSTAGRAM_ID));
        assertNull(LocketSocialCaptions.mergeOverlayItems(mapOnly, MAP, true, INSTAGRAM, false));
        String before = stock().toString();
        assertEquals(before, LocketSocialCaptions.mergeOverlayItemsJson(before, null, false, null, false));
    }

    @Test void malformedConfigAndInvalidInputsFailClosed() throws Exception {
        assertThrows(Exception.class, () -> LocketSocialCaptions.mergeOverlayItemsJson(
                "{bad", MAP, true, INSTAGRAM, true));
        assertThrows(IllegalArgumentException.class, () -> LocketSocialCaptions.mergeOverlayItems(
                stock(), new MapLocationCaption.Spec(null, "90.01", "0", "invalid"), true,
                INSTAGRAM, false));
        assertThrows(IllegalArgumentException.class, () -> LocketSocialCaptions.mergeOverlayItems(
                stock(), MAP, true, new InstagramCaption.Spec("@in..valid", "x"), true));
    }

    private static JSONArray itemArray(JSONArray sections) throws Exception {
        JSONArray result = new JSONArray();
        for (int i = 0; i < sections.length(); i++) {
            JSONObject section = sections.getJSONObject(i);
            JSONArray items = section.getJSONArray("items");
            for (int j = 0; j < items.length(); j++) result.put(items.get(j));
        }
        return result;
    }

    private static JSONObject item(JSONArray sections, String id) throws Exception {
        JSONArray items = itemArray(sections);
        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.optJSONObject(i);
            if (item != null && id.equals(item.optString("overlay_id", null))) return item;
        }
        return null;
    }

    static JSONArray stock() throws Exception {
        JSONObject first = new JSONObject().put("overlay_id", "caption:standard")
                .put("caption", new JSONObject().put("type", "ticket"));
        JSONObject match = new JSONObject().put("overlay_id", "caption:music")
                .put("metadata", new JSONArray().put(false).put(JSONObject.NULL));
        return new JSONArray()
                .put(new JSONObject().put("section", "General").put("items", new JSONArray()
                        .put(first).put(match).put("untouched-non-object-item"))
                        .put("opaque_integer", 1212345)
                        .put("opaque_long", 1234567890123456789L)
                        .put("opaque_decimal", 3.25d)
                        .put("opaque_boolean_false", false)
                        .put("opaque_null", JSONObject.NULL));
    }
}
