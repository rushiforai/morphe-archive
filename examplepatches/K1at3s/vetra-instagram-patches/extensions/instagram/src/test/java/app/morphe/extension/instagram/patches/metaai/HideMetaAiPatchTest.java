/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Adapted for Melo. See the included NOTICE file for GPLv3 §7(b) terms.
 */

package app.morphe.extension.instagram.patches.metaai;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.util.ReflectionHelpers;

import java.util.Map;

import app.morphe.extension.crimera.sharedPreference.SharedPref;
import app.morphe.extension.instagram.patches.devFlags.HookFlags;
import app.morphe.extension.instagram.settings.Settings;
import app.morphe.extension.instagram.settings.SettingsStatus;
import app.morphe.extension.shared.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, manifest = Config.NONE)
public class HideMetaAiPatchTest {
    private enum TestComposerButton {
        GALLERY,
        META_AI_DISCOVERY,
        META_AI_INVOCATION,
        META_AI_VOICE
    }

    private enum TestFeedUnitKind {
        MEDIA_OR_AD,
        VIBES_IN_FEED_UNIT,
        HATCH_IMMERSIVE_IN_FEED_UNIT,
        MEMU_IN_FEED_UNIT
    }

    private enum TestAttributionKind {
        MUSIC,
        META_AI_ATTRIBUTION
    }

    private static final class TestFeedItem {
        final TestFeedUnitKind kind;

        TestFeedItem(TestFeedUnitKind kind) {
            this.kind = kind;
        }
    }

    @Before
    public void setUp() {
        Utils.setContext(RuntimeEnvironment.getApplication());
        resetStore();
        SettingsStatus.hideMetaAi = true;
        SharedPref.setBooleanPref(Settings.HIDE_META_AI.key, true);
    }

    @After
    public void tearDown() {
        HideMetaAiPatch.promotionReader = HideMetaAiPatch::readPromotion;
        SettingsStatus.hideMetaAi = false;
        resetStore();
    }

    private static void resetStore() {
        ReflectionHelpers.setField(ReflectionHelpers.getStaticField(SharedPref.class, "INSTANCE"), "sp", null);
    }

    @Test
    public void hidesHomeAndComposerEntrypointsWhenEnabled() {
        assertNull(HideMetaAiPatch.homeButton("meta_ai"));
        assertNull(HideMetaAiPatch.homeButton("hatch"));
        assertEquals("create", HideMetaAiPatch.homeButton("create"));

        assertFalse(HideMetaAiPatch.composerButton(TestComposerButton.META_AI_DISCOVERY, 1));
        assertFalse(HideMetaAiPatch.composerButton(TestComposerButton.META_AI_INVOCATION, 1));
        assertFalse(HideMetaAiPatch.composerButton(TestComposerButton.META_AI_VOICE, 1));
        assertTrue(HideMetaAiPatch.composerButton(TestComposerButton.GALLERY, 1));
        assertFalse(HideMetaAiPatch.composerButton(TestComposerButton.GALLERY, 0));

        assertFalse(HideMetaAiPatch.shareTarget(1));
        assertTrue(HideMetaAiPatch.museBanner());
        assertTrue(HideMetaAiPatch.museButton());
        assertTrue(HideMetaAiPatch.blendButton());
    }

    @Test
    public void filtersOnlyMetaAiFeedUnitsAndCredits() {
        TestFeedItem post = new TestFeedItem(TestFeedUnitKind.MEDIA_OR_AD);
        assertSame(post, HideMetaAiPatch.filterFeedItem(post));
        assertNull(HideMetaAiPatch.filterFeedItem(new TestFeedItem(TestFeedUnitKind.VIBES_IN_FEED_UNIT)));
        assertNull(HideMetaAiPatch.filterFeedItem(new TestFeedItem(TestFeedUnitKind.HATCH_IMMERSIVE_IN_FEED_UNIT)));
        assertNull(HideMetaAiPatch.filterFeedItem(new TestFeedItem(TestFeedUnitKind.MEMU_IN_FEED_UNIT)));

        assertTrue(HideMetaAiPatch.storyCredit(TestAttributionKind.META_AI_ATTRIBUTION));
        assertFalse(HideMetaAiPatch.storyCredit(TestAttributionKind.MUSIC));
        assertTrue(HideMetaAiPatch.restyleByline("EDITS_AI_RESTYLE"));
        assertFalse(HideMetaAiPatch.restyleByline("EDITS_CAPTIONS"));
        assertTrue(HideMetaAiPatch.restylePill());
    }

    @Test
    public void dropsOnlyMusePromotionsOnHomeOrProfile() {
        Object promotion = new Object();
        HideMetaAiPatch.promotionReader = ignored -> new String[]{"PERSONAL_PROFILE", "Meet Muse", "Try it now", null};
        assertTrue(HideMetaAiPatch.dropsPromotion(promotion));

        HideMetaAiPatch.promotionReader = ignored -> new String[]{"MAIN_FEED", "Visit a museum", null, null};
        assertFalse(HideMetaAiPatch.dropsPromotion(promotion));

        HideMetaAiPatch.promotionReader = ignored -> new String[]{"STORY_TRAY", "Meet Muse", null, null};
        assertFalse(HideMetaAiPatch.dropsPromotion(promotion));
    }

    @Test
    public void preservesBehaviorWhenDisabled() {
        SharedPref.setBooleanPref(Settings.HIDE_META_AI.key, false);

        assertEquals("meta_ai", HideMetaAiPatch.homeButton("meta_ai"));
        assertTrue(HideMetaAiPatch.composerButton(TestComposerButton.META_AI_DISCOVERY, 1));
        assertTrue(HideMetaAiPatch.shareTarget(1));
        assertFalse(HideMetaAiPatch.museBanner());
        assertFalse(HideMetaAiPatch.museButton());
        assertFalse(HideMetaAiPatch.blendButton());
        assertFalse(HideMetaAiPatch.storyCredit(TestAttributionKind.META_AI_ATTRIBUTION));
        assertFalse(HideMetaAiPatch.restyleByline("EDITS_AI_RESTYLE"));
        assertFalse(HideMetaAiPatch.restylePill());

        TestFeedItem vibes = new TestFeedItem(TestFeedUnitKind.VIBES_IN_FEED_UNIT);
        assertSame(vibes, HideMetaAiPatch.filterFeedItem(vibes));
    }

    @Test
    @SuppressWarnings("unchecked")
    public void registersAndTogglesMetaAiHookFlags() {
        Map<String, Boolean> boolFlags = (Map<String, Boolean>) ReflectionHelpers.getStaticField(HookFlags.class, "BOOL_FLAGS");
        boolFlags.clear();
        ReflectionHelpers.callStaticMethod(HookFlags.class, "hideMetaAiFlags");

        assertEquals(Boolean.FALSE, boolFlags.get("59918::2"));
        assertEquals(Boolean.FALSE, boolFlags.get("74933::17"));
        assertEquals(Boolean.FALSE, boolFlags.get("109730"));
        assertEquals(Boolean.FALSE, boolFlags.get("80654"));
        assertEquals(Boolean.TRUE, boolFlags.get("92518::1"));
        assertEquals(Boolean.TRUE, boolFlags.get("136724::7"));
        assertNotNull(boolFlags.get("111509::3"));

        boolFlags.clear();
        SharedPref.setBooleanPref(Settings.HIDE_META_AI.key, false);
        ReflectionHelpers.callStaticMethod(HookFlags.class, "hideMetaAiFlags");
        assertTrue(boolFlags.isEmpty());
    }
}
