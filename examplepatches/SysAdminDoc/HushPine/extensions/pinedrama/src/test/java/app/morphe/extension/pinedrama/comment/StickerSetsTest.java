/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Modified for HushPine (PineDrama), 2026.
 */
package app.morphe.extension.pinedrama.comment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

import app.morphe.extension.shared.diagnostics.HookStatus;
import app.morphe.extension.pinedrama.SettingsContextRule;
import app.morphe.extension.pinedrama.SignedInUser;
import app.morphe.extension.pinedrama.settings.Settings;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.Arrays;
import java.util.List;

/**
 * TikTok's own sticker sets in PineDrama's sticker panel: with the switch on the panel's sets lose
 * the ones TikTok's sticker accounts made and the curated ones nobody you know made, and keep
 * every set you made or added. The fake sets carry StickerSetInfo's field names, which Gson keeps.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class StickerSetsTest {
    private static final int CURATED = 1;
    private static final long ME = 42;
    private static final long ARTIST = 99;
    /** TikTok Features, the author of most of TikTok's own sets. */
    private static final long TIKTOK_FEATURES = 7176841825176847366L;

    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    /** StickerSetInfo's fields this reads, under the same names and types. */
    static final class FakeSet {
        Long setId;
        String name;
        Integer setKind;
        Boolean viewerHasAdded;
        Long authorUid;
        Object creatorUserInfo;
        String tierId;

        FakeSet(long id, Integer kind, Long author) {
            setId = id;
            name = "set " + id;
            setKind = kind;
            authorUid = author;
        }
    }

    @Before public void signIn() {
        SignedInUser.idForTests = String.valueOf(ME);
    }

    @After public void restore() {
        HookStatus.clear();
        StickerSets.resetForTests();
        Settings.HIDE_TIKTOK_STICKER_SETS.resetToDefault();
        SignedInUser.idForTests = null;
    }

    @Test public void withTheSwitchOnTikToksOwnSetsLeaveAndYoursStay() {
        Settings.HIDE_TIKTOK_STICKER_SETS.save(true);
        FakeSet features = new FakeSet(1, null, TIKTOK_FEATURES);
        FakeSet curated = new FakeSet(2, CURATED, null);
        FakeSet added = new FakeSet(3, null, ARTIST);
        FakeSet mine = new FakeSet(4, CURATED, ME);
        FakeSet addedFeatures = new FakeSet(5, null, TIKTOK_FEATURES);
        addedFeatures.viewerHasAdded = true;

        assertEquals(Arrays.asList(added, mine, addedFeatures),
                StickerSets.panelSets(Arrays.asList(features, added, curated, mine, addedFeatures)));
    }

    @Test public void withTheSwitchOffThePanelGetsPineDramasOwnList() {
        List<FakeSet> sets = Arrays.asList(new FakeSet(1, CURATED, TIKTOK_FEATURES), new FakeSet(2, null, ME));
        assertSame(sets, StickerSets.panelSets(sets));
    }
}
