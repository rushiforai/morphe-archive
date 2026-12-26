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

import android.text.Spannable;
import android.text.Spanned;
import android.text.style.LeadingMarginSpan;
import android.text.style.StyleSpan;

import com.tumblr.rumblr.model.post.blocks.TextBlock;
import com.tumblr.rumblr.model.post.blocks.format.SpoilerFormat;

import java.util.Collections;
import java.util.EnumSet;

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
import app.hushtumblr.extension.tumblr.settings.TextSettings;

/** Y/N in a paragraph shows as the name set, with the paragraph's formats where the post put them. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class ReaderNameTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private final Spannable.Factory stock = Spannable.Factory.getInstance();

    @Before
    public void aBuildWithThePatch() {
        PatchFamilyForTests.inBuild(EnumSet.allOf(PatchFamily.class));
        PatchFamilyForTests.capabilities(EnumSet.allOf(PatchFamily.Capability.class));
        HookStatus.clear();
        Settings.FILL_READER_NAME.save(true);
        TextSettings.READER_NAME.save("Samantha");
    }

    @After
    public void restore() {
        PauseForTests.resume();
        PatchFamilyForTests.inBuild(null);
        PatchFamilyForTests.capabilities(null);
        Settings.FILL_READER_NAME.resetToDefault();
        TextSettings.READER_NAME.resetToDefault();
        HookStatus.clear();
    }

    /** What Tumblr does with a paragraph: makes its text, then puts a format on it at the post's places. */
    private Spannable made(String written, Object block) {
        Spannable.Factory factory = ReaderName.factory(stock, block);
        return factory.newSpannable(written);
    }

    @Test
    public void aYnStandingAloneShowsAsTheNameAndTheFormatsLandWhereThePostPutThem() {
        String written = "Then Y/N smiled. (Y/N) and y/n, not Y/Nx or a/Y/N.";
        Spannable text = made(written, new TextBlock(written));
        assertEquals("Then Samantha smiled. Samantha and Samantha, not Y/Nx or a/Y/N.", text.toString());

        StyleSpan bold = new StyleSpan(1), named = new StyleSpan(2);
        LeadingMarginSpan margin = new LeadingMarginSpan.Standard(4);
        text.setSpan(bold, written.indexOf("smiled"), written.indexOf("smiled") + 6, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        text.setSpan(named, written.indexOf("(Y/N)"), written.indexOf("(Y/N)") + 5, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        text.setSpan(margin, 0, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        assertEquals("smiled", text.subSequence(text.getSpanStart(bold), text.getSpanEnd(bold)).toString());
        assertEquals("Samantha", text.subSequence(text.getSpanStart(named), text.getSpanEnd(named)).toString());
        assertEquals(0, text.getSpanStart(margin));
        assertEquals(text.length(), text.getSpanEnd(margin));

        // A shorter name keeps the text as long as it was, so a format to the post's end stays at the end.
        TextSettings.READER_NAME.save("Al");
        Spannable shorter = made("Hi Y/N, bye", new TextBlock("Hi Y/N, bye"));
        assertEquals("Hi Al, bye", shorter.toString().replace(String.valueOf(ReaderName.PAD), ""));
        assertEquals("Hi Y/N, bye".length(), shorter.length());
        StyleSpan bye = new StyleSpan(1);
        shorter.setSpan(bye, 8, 11, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        assertEquals("bye", shorter.subSequence(shorter.getSpanStart(bye), shorter.getSpanEnd(bye)).toString());
    }

    @Test
    public void offPausedNamelessOrWithASpoilerTheTextStaysAsWritten() {
        String written = "Y/N laughed.";
        assertEquals("a spoiler's places would move", written,
                made(written, new TextBlock(written, Collections.singletonList(new SpoilerFormat()))).toString());
        assertEquals("formats it can't read could hide a spoiler", written, made(written, new Object()).toString());

        PauseForTests.pause(HushTumblrPause.Reason.SWITCH);
        assertSame(stock, ReaderName.factory(stock, new TextBlock(written)));
        PauseForTests.resume();
        TextSettings.READER_NAME.save("   ");
        assertSame(stock, ReaderName.factory(stock, new TextBlock(written)));
        TextSettings.READER_NAME.save("Sam");
        Settings.FILL_READER_NAME.save(false);
        assertSame(stock, ReaderName.factory(stock, new TextBlock(written)));
        assertFalse(Settings.FILL_READER_NAME.defaultValue);

        assertEquals("Sam", ReaderName.clean("  Sam  "));
        assertNull("two lines", ReaderName.clean("Sam\nWise"));
        assertNull("too long", ReaderName.clean("Samantha Wilhelmina Featherstonehaugh-Smith"));
    }
}
