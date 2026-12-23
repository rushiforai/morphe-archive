/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import com.tumblr.rumblr.model.post.blocks.format.ColorFormat;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import app.hushtumblr.extension.shared.SettingsContextRule;
import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.shared.settings.HushTumblrPause;
import app.hushtumblr.extension.shared.settings.PauseForTests;
import app.hushtumblr.extension.tumblr.settings.PatchFamily;
import app.hushtumblr.extension.tumblr.settings.PatchFamilyForTests;
import app.hushtumblr.extension.tumblr.settings.Settings;

/** Post text without the fonts and colors its author picked, with sizes, links and code left alone. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class PlainPostTextTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    /** Tumblr's fonts and paragraph styles, by the names R8 leaves in their enums. */
    private enum Font { SOURCE_CODE_PRO, CALLUNA, FAIRWATER, FAVORIT, FAVORIT_MEDIUM }

    private enum Style { REGULAR, HEADER, QUOTE, CHAT, QUIRKY, CODE }

    /** Some other format, like bold or a link. */
    private static final class LinkFormat { }

    @Before
    public void aBuildWithThePatch() throws Exception {
        PatchFamilyForTests.inBuild(EnumSet.allOf(PatchFamily.class));
        PatchFamilyForTests.capabilities(EnumSet.allOf(PatchFamily.Capability.class));
        HookStatus.clear();
        Settings.PLAIN_POST_TEXT.save(true);
    }

    @After
    public void restore() {
        PauseForTests.resume();
        PatchFamilyForTests.inBuild(null);
        PatchFamilyForTests.capabilities(null);
        Settings.PLAIN_POST_TEXT.resetToDefault();
        HookStatus.clear();
    }

    @Test
    public void aStyleWithAFontOfItsOwnIsDrawnInTumblrsOwnFont() {
        assertSame(Font.FAVORIT, PlainPostText.font(Style.QUIRKY, Font.FAIRWATER));
        assertSame(Font.FAVORIT, PlainPostText.font(Style.QUOTE, Font.CALLUNA));
        assertSame(Font.FAVORIT, PlainPostText.font(Style.CHAT, Font.SOURCE_CODE_PRO));
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains(PlainPostText.FONT + " 3"));
    }

    @Test
    public void codeAndTumblrsOwnFontsStay() {
        assertSame("code's columns only line up in its own font",
                Font.SOURCE_CODE_PRO, PlainPostText.font(Style.CODE, Font.SOURCE_CODE_PRO));
        assertSame(Font.FAVORIT, PlainPostText.font(Style.REGULAR, Font.FAVORIT));
        assertSame(Font.FAVORIT_MEDIUM, PlainPostText.font(Style.HEADER, Font.FAVORIT_MEDIUM));
    }

    @Test
    public void aFontOrStyleOfAnotherKindIsHandedBack() {
        assertNull(PlainPostText.font(Style.CHAT, null));
        assertEquals("calluna", PlainPostText.font(Style.CHAT, "calluna"));
        assertSame("no style to tell code by", Font.CALLUNA, PlainPostText.font(null, Font.CALLUNA));
        assertSame("no plain font in this enum", Style.CHAT, PlainPostText.font(Style.QUIRKY, Style.CHAT));
    }

    @Test
    public void theColorsAreLeftOutOfACopyAndTheRestStaysInOrder() {
        Object link = new LinkFormat();
        Object other = new LinkFormat();
        List<Object> picked = Collections.unmodifiableList(
                Arrays.asList(new ColorFormat(), link, new ColorFormat(), null, other));
        assertEquals(Arrays.asList(link, null, other), PlainPostText.formats(picked));
        assertEquals("the post keeps its own formats", 5, picked.size());
    }

    @Test
    public void textWithoutColorsKeepsItsOwnList() {
        List<Object> links = Collections.singletonList(new LinkFormat());
        assertSame(links, PlainPostText.formats(links));
        assertSame(Collections.emptyList(), PlainPostText.formats(Collections.emptyList()));
        assertNull(PlainPostText.formats(null));
    }

    @Test
    public void withTheSwitchOffOrPausedTheAuthorsPicksStay() throws Exception {
        List<Object> colors = Collections.singletonList(new ColorFormat());
        PauseForTests.pause(HushTumblrPause.Reason.SWITCH);
        assertSame(Font.FAIRWATER, PlainPostText.font(Style.QUIRKY, Font.FAIRWATER));
        assertSame(colors, PlainPostText.formats(colors));
        PauseForTests.resume();
        Settings.PLAIN_POST_TEXT.save(false);
        assertSame(Font.FAIRWATER, PlainPostText.font(Style.QUIRKY, Font.FAIRWATER));
        assertSame(colors, PlainPostText.formats(colors));
    }

    @Test
    public void withoutItsHooksTheSwitchDoesNothing() {
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.READABLE_TEXT));
        assertSame(Font.FAIRWATER, PlainPostText.font(Style.QUIRKY, Font.FAIRWATER));
    }

    @Test
    public void itStartsOffAndNeedsNoRestart() {
        assertFalse(Settings.PLAIN_POST_TEXT.defaultValue);
        assertFalse("read as each paragraph is drawn", Settings.PLAIN_POST_TEXT.rebootApp);
    }
}
