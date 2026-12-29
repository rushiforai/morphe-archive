/*
 * Copyright (C) 2026 toidicakhia
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package me.toidicakhia.extension.locket.captions.social;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import me.toidicakhia.extension.locket.InMemorySharedPreferences;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LocketSocialCaptionsNativeAndPreviewTest {
    private InMemorySharedPreferences prefs;
    private Object stock;

    @BeforeEach void setUp() throws Exception {
        prefs = new InMemorySharedPreferences();
        preferences("appContext", null);
        preferences("cachedPreferences", prefs);
        pausedOverride(false);
        clearPatches();
        Object stockItem = Class.forName("ve2").getDeclaredConstructor(String.class, String.class,
                List.class, String.class).newInstance("caption:standard", "stock text",
                Collections.emptyList(), "#FFFFFF");
        stock = Class.forName("qf2").getDeclaredConstructor(String.class, List.class).newInstance(
                "General", Arrays.asList(stockItem, "unknown non-native member"));
    }

    @AfterEach void tearDown() throws Exception {
        clearPatches();
        pausedOverride(null);
        preferences("cachedPreferences", null);
        preferences("appContext", null);
    }

    @Test void nativeFactoryMatchesFullContentAndPreviewProjection() throws Exception {
        configure();
        MapLocationCaption.Value map = MapLocationCaption.create(LocketSocialCaptionSettings.mapSpec());
        String shown = LocketSocialCaptions.mapSection(map).getJSONArray("items")
                .getJSONObject(0).getJSONObject("caption").getString("text");
        assertEquals(map.text(), shown);
        Object unknownIdentity = new Object();
        List<Object> input = new ArrayList<>(Arrays.asList(stock, unknownIdentity));
        List<?> off = (List<?>) LocketSocialCaptions.addMapLocationCaptions(input);
        assertEquals(2, off.size());
        assertSame(stock, off.get(0));
        assertSame(unknownIdentity, off.get(1));
        assertFalse(LocketSocialCaptions.mapSection(map).toString().contains("nativeMapCard"));
        assertTrue(LocketSocialCaptions.hasVerifiedNativeSchema());
    }

    private void configure() {
        prefs.edit().putString("locket_extra_map_location_caption_url",
                        "https://maps.google.com/?q=River+Park&notes=keep%2Cthis")
                .putString("locket_extra_map_location_caption_label", "River Park")
                .putString("locket_extra_instagram_caption_username", "river.park")
                .putString("locket_extra_instagram_caption_id", "12345678901234567890")
                .putBoolean("locket_extra_map_location_caption_enabled", true)
                .putBoolean("locket_extra_instagram_caption_enabled", true).commit();
    }

    @Test void missingPatchAppliedMarkersRemainDefaultOff() {
        configure();
        List<?> output = (List<?>) LocketSocialCaptions.addMapLocationCaptions(
                Collections.singletonList(stock));
        assertSame(stock, output.get(0));
        assertEquals(1, output.size());
    }

    @Test void bothEnabledOnceWithIdempotentHookPreservesNativeStockIdentity() throws Exception {
        configure();
        LocketSocialCaptionSettings.markMapLocationCaptionPatchApplied();
        LocketSocialCaptionSettings.markInstagramCaptionPatchApplied();
        List<Object> input = new ArrayList<>();
        input.add(stock);
        List<?> both = (List<?>) LocketSocialCaptions.addInstagramCaptions(
                LocketSocialCaptions.addMapLocationCaptions(input));
        assertEquals(3, both.size());
        assertSame(stock, both.get(0));
        Object map = caption(both.get(1));
        assertEquals("caption:morphe_social_map", field(map, "a"));
        Object instagram = caption(both.get(2));
        assertEquals("caption:morphe_social_instagram", field(instagram, "a"));
        assertEquals("Instagram\n@river.park\nID 12345678901234567890", field(instagram, "text"));
        assertEquals(Arrays.asList("#FF833AB4", "#FFFD1D1D", "#FFFCB045"),
                field(instagram, "colors"));
        String serialized = LocketSocialCaptions.instagramSection(
                InstagramCaption.create(LocketSocialCaptionSettings.instagramSpec()))
                .getJSONArray("items").getJSONObject(0).getJSONObject("caption").getString("text");
        assertEquals(field(instagram, "text"), serialized);
        assertEquals(1, input.size());
        List<?> repeat = (List<?>) LocketSocialCaptions.addMapLocationCaptions(both);
        assertEquals(3, repeat.size());
    }

    @Test void offRemovesOwnSectionsButNotStockAndIndependentSwitchSurvives() throws Exception {
        configure();
        List<?> both = enabledBoth();
        prefs.edit().putBoolean("locket_extra_map_location_caption_enabled", false).commit();
        List<?> onlyInstagram = (List<?>) LocketSocialCaptions.addMapLocationCaptions(both);
        assertEquals(2, onlyInstagram.size());
        assertSame(stock, onlyInstagram.get(0));
        assertEquals("caption:morphe_social_instagram", field(caption(onlyInstagram.get(1)), "a"));
        prefs.edit().putBoolean("locket_extra_instagram_caption_enabled", false).commit();
        List<?> off = (List<?>) LocketSocialCaptions.addInstagramCaptions(onlyInstagram);
        assertEquals(1, off.size());
        assertSame(stock, off.get(0));
    }

    @Test void pauseSuppressesOwnCaption() throws Exception {
        configure();
        pausedOverride(true);
        assertEquals(1, ((List<?>) LocketSocialCaptions.addMapLocationCaptions(enabledBoth())).size());
    }

    @Test void invalidInstagramCannotKeepDisabledMapAlive() {
        configure();
        List<?> both = enabledBoth();
        prefs.edit().putBoolean("locket_extra_map_location_caption_enabled", false)
                .putString("locket_extra_instagram_caption_username", "bad username").commit();
        List<?> restored = (List<?>) LocketSocialCaptions.addInstagramCaptions(both);
        assertEquals(1, restored.size());
        assertSame(stock, restored.get(0));
    }

    @Test void invalidMapDoesNotSuppressValidInstagram() throws Exception {
        configure();
        LocketSocialCaptionSettings.markMapLocationCaptionPatchApplied();
        LocketSocialCaptionSettings.markInstagramCaptionPatchApplied();
        prefs.edit().putString("locket_extra_map_location_caption_url", "not a URL").commit();
        List<?> result = (List<?>) LocketSocialCaptions.addInstagramCaptions(
                Collections.singletonList(stock));
        assertEquals(2, result.size());
        assertSame(stock, result.get(0));
        assertEquals("caption:morphe_social_instagram", field(caption(result.get(1)), "a"));
    }

    private List<?> enabledBoth() {
        LocketSocialCaptionSettings.markMapLocationCaptionPatchApplied();
        LocketSocialCaptionSettings.markInstagramCaptionPatchApplied();
        return (List<?>) LocketSocialCaptions.addMapLocationCaptions(
                new ArrayList<>(Collections.singleton(stock)));
    }

    private static Object caption(Object section) throws Exception {
        return ((List<?>) field(section, "b")).get(0);
    }

    private static Object field(Object target, String name) throws Exception {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(target);
    }

    private static void pausedOverride(Boolean value) throws Exception {
        Field field = LocketSettings.class.getDeclaredField("pausedOverrideForTest");
        field.setAccessible(true);
        field.set(null, value);
    }

    private static void preferences(String key, Object value) throws Exception {
        Field field = LocketPreferences.class.getDeclaredField(key);
        field.setAccessible(true);
        field.set(null, value);
    }

    private static void clearPatches() {
        LocketSettings.unmarkApplied(LocketSocialCaptionSettings.MAP_FEATURE_ID);
        LocketSettings.unmarkApplied(LocketSocialCaptionSettings.INSTAGRAM_FEATURE_ID);
    }
}
