/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.os.SystemClock;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.method.MovementMethod;
import android.text.style.URLSpan;
import android.view.MotionEvent;
import android.view.ViewGroup;
import android.widget.TextView;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import java.util.EnumSet;

import app.hushtumblr.extension.shared.SettingsContextRule;
import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.shared.settings.PauseForTests;
import app.hushtumblr.extension.tumblr.settings.PatchFamily;
import app.hushtumblr.extension.tumblr.settings.PatchFamilyForTests;
import app.hushtumblr.extension.tumblr.settings.Settings;

/**
 * Select post text: a long press on a word in a post selects it, and Tumblr's own touches stay.
 * Real text measures (native graphics) put each touch on the word it's meant for.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class SelectableTextTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @Before
    public void aBuildWithThePatch() {
        PatchFamilyForTests.inBuild(EnumSet.allOf(PatchFamily.class));
        PatchFamilyForTests.capabilities(EnumSet.allOf(PatchFamily.Capability.class));
        HookStatus.clear();
    }

    @After
    public void restore() {
        PauseForTests.resume();
        SelectableText.useTextIdForTests(0);
        PatchFamilyForTests.inBuild(null);
        PatchFamilyForTests.capabilities(null);
        Settings.SELECT_POST_TEXT.resetToDefault();
        HookStatus.clear();
    }

    @Test
    public void aLongPressSelectsTheWordAndATapPutsTheParagraphBack() {
        Settings.SELECT_POST_TEXT.save(true);
        TextView text = SelectableTextForTests.postText("A quiet morning by the lake");
        MovementMethod tumblrs = text.getMovementMethod();
        boolean clickable = text.isClickable();
        long downTime = SystemClock.uptimeMillis();
        MotionEvent down = SelectableTextForTests.at(text, 4, MotionEvent.ACTION_DOWN, downTime);

        assertFalse("Tumblr's gesture code still hears the touch down", SelectableText.touch(null, text, down));
        assertTrue(SelectableText.longPress(down));
        assertEquals("quiet", text.getText().subSequence(text.getSelectionStart(), text.getSelectionEnd()).toString());
        assertSame("links keep Tumblr's way through the text", tumblrs, text.getMovementMethod());
        assertTrue("the lift that ends the long press never reaches Tumblr or the text",
                SelectableText.touch(null, text, SelectableTextForTests.at(text, 4, MotionEvent.ACTION_UP, downTime)));

        long tapTime = downTime + 2000;
        assertTrue("the next tap only puts the selection away",
                SelectableText.touch(null, text, SelectableTextForTests.at(text, 12, MotionEvent.ACTION_DOWN, tapTime)));
        assertFalse(text.hasSelection());
        assertFalse(text.isTextSelectable());
        assertSame(tumblrs, text.getMovementMethod());
        assertEquals(clickable, text.isClickable());
    }

    @Test
    public void onTheDashboardTheWordTakesFocusAndTheListBlocksFocusAgainAfter() {
        Settings.SELECT_POST_TEXT.save(true);
        TextView text = SelectableTextForTests.dashboardPostText("A quiet morning by the lake");
        ViewGroup fragment = (ViewGroup) text.getParent().getParent();
        long downTime = SystemClock.uptimeMillis();
        MotionEvent down = SelectableTextForTests.at(text, 4, MotionEvent.ACTION_DOWN, downTime);

        SelectableText.touch(null, text, down);
        assertTrue(SelectableText.longPress(down));
        assertTrue("Android shows handles and a toolbar only on a focused text", text.isFocused());
        assertEquals("quiet", text.getText().subSequence(text.getSelectionStart(), text.getSelectionEnd()).toString());
        SelectableText.touch(null, text, SelectableTextForTests.at(text, 4, MotionEvent.ACTION_UP, downTime));

        long tapTime = downTime + 2000;
        assertTrue(SelectableText.touch(null, text, SelectableTextForTests.at(text, 12, MotionEvent.ACTION_DOWN, tapTime)));
        assertFalse(text.hasSelection());
        assertFalse(text.isFocused());
        assertEquals("the list is back to how Tumblr made it", ViewGroup.FOCUS_BLOCK_DESCENDANTS, fragment.getDescendantFocusability());
    }

    @Test
    public void offOrOnALinkTheParagraphStaysAsTumblrMadeIt() {
        SpannableString shown = new SpannableString("Read the full story here");
        shown.setSpan(new URLSpan("https://www.tumblr.com/staff"), 9, 13, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        TextView text = SelectableTextForTests.postText(shown);
        long downTime = SystemClock.uptimeMillis();
        MotionEvent onWord = SelectableTextForTests.at(text, 1, MotionEvent.ACTION_DOWN, downTime);
        SelectableText.touch(null, text, onWord);
        assertFalse("off", SelectableText.longPress(onWord));

        Settings.SELECT_POST_TEXT.save(true);
        MotionEvent onLink = SelectableTextForTests.at(text, 10, MotionEvent.ACTION_DOWN, downTime + 1000);
        SelectableText.touch(null, text, onLink);
        assertFalse("Tumblr's link menu keeps a link's long press", SelectableText.longPress(onLink));
        assertFalse(text.isTextSelectable());
        assertFalse(text.hasSelection());
    }
}
