/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.timeline;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import android.content.Intent;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowApplication;

import java.util.EnumSet;

import app.hushtumblr.extension.shared.SettingsContextRule;
import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.tumblr.settings.PatchFamily;
import app.hushtumblr.extension.tumblr.settings.PatchFamilyForTests;
import app.hushtumblr.extension.tumblr.settings.Settings;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class OpenExactReblogTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @Before
    public void on() {
        PatchFamilyForTests.inBuild(EnumSet.allOf(PatchFamily.class));
        PatchFamilyForTests.capabilities(EnumSet.allOf(PatchFamily.Capability.class));
        OpenExactReblog.restartForTests();
        Settings.OPEN_EXACT_REBLOG.save(true);
        HookStatus.clear();
    }

    @After
    public void restore() {
        OpenExactReblog.restartForTests();
        PatchFamilyForTests.inBuild(null);
        PatchFamilyForTests.capabilities(null);
        Settings.OPEN_EXACT_REBLOG.resetToDefault();
        HookStatus.clear();
    }

    @Test
    public void theNameAPostWasRebloggedFromOpensThatReblogAndAnythingElseGoesToTheBlog() {
        ShadowApplication app = Shadows.shadowOf(RuntimeEnvironment.getApplication());
        Object holder = new Object(), other = new Object();
        PostNote reblog = new PostNote(0, "12", "10", "some blog", "first", "11");
        OpenExactReblog.header((HushPostFacts) () -> reblog, holder);
        OpenExactReblog.header((HushPostFacts) () -> new PostNote(0, "20", "20", null, null), other);

        assertEquals(1, OpenExactReblog.open(holder, "some blog"));
        Intent opened = app.getNextStartedActivity();
        assertEquals(Intent.ACTION_VIEW, opened.getAction());
        assertEquals("https://www.tumblr.com/some%20blog/11", opened.getDataString());
        assertEquals(RuntimeEnvironment.getApplication().getPackageName(), opened.getPackage());

        // Another name in the header, an original post, a header it never saw, or the switch off: Tumblr opens the blog.
        assertEquals(0, OpenExactReblog.open(holder, "first"));
        assertEquals(0, OpenExactReblog.open(other, "some blog"));
        assertEquals(0, OpenExactReblog.open(new Object(), "some blog"));
        Settings.OPEN_EXACT_REBLOG.save(false);
        assertEquals(0, OpenExactReblog.open(holder, "some blog"));
        assertNull(app.getNextStartedActivity());
    }
}
