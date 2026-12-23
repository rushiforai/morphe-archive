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
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;
import static app.hushtumblr.extension.tumblr.ui.PhotoPressForTests.FIRST;
import static app.hushtumblr.extension.tumblr.ui.PhotoPressForTests.SECOND;
import static app.hushtumblr.extension.tumblr.ui.PhotoPressForTests.TUMBLRS;
import static app.hushtumblr.extension.tumblr.ui.PhotoPressForTests.asked;
import static app.hushtumblr.extension.tumblr.ui.PhotoPressForTests.card;
import static app.hushtumblr.extension.tumblr.ui.PhotoPressForTests.photo;
import static app.hushtumblr.extension.tumblr.ui.PhotoPressForTests.reblogged;

import android.app.DownloadManager;
import android.content.Context;
import android.os.Bundle;
import android.view.View;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadow.api.Shadow;
import org.robolectric.shadows.ShadowDownloadManager;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowToast;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;

import app.hushtumblr.extension.shared.SettingsContextRule;
import app.hushtumblr.extension.shared.Utils;
import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.shared.settings.HushTumblrPause;
import app.hushtumblr.extension.shared.settings.PauseForTests;
import app.hushtumblr.extension.tumblr.settings.PatchFamily;
import app.hushtumblr.extension.tumblr.settings.PatchFamilyForTests;
import app.hushtumblr.extension.tumblr.settings.Settings;
import app.hushtumblr.extension.tumblr.timeline.HushPost;

/** Download all photos: the choice a post with several photos gets in the photo menu, and what it saves. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class PhotoPressTest {
    private static final String THIRD = "https://64.media.tumblr.com/c3/s1280x1920/tumblr_third.gifv";

    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private View view;

    @Before public void setUp() {
        PatchFamilyForTests.inBuild(EnumSet.allOf(PatchFamily.class));
        PatchFamilyForTests.capabilities(EnumSet.allOf(PatchFamily.Capability.class));
        Settings.SAVE_ALL_PHOTOS.save(true);
        PauseForTests.resume();
        HookStatus.clear();
        ShadowToast.reset();
        view = new View(RuntimeEnvironment.getApplication());
    }

    @After public void restore() throws Exception {
        Utils.awaitBackgroundTasksForTests();
        Settings.SAVE_ALL_PHOTOS.resetToDefault();
        Settings.SAVE_NAMES_BY_POST.resetToDefault();
        PatchFamilyForTests.inBuild(null);
        PatchFamilyForTests.capabilities(null);
        PauseForTests.resume();
        HookStatus.clear();
        PhotoPress.forgetForTests();
        MediaSaves.forgetForTests();
    }

    @Test public void aPostWithSeveralPhotosGetsOneMoreChoiceLast() {
        PhotoPress.pressed(view, card("staff", "1", null, photo(FIRST), "some text", photo(SECOND)));
        String[] choices = PhotoPress.choices(TUMBLRS, asked(SECOND));
        assertArrayEquals(new String[] {"Download photo", "Share photo", "Download all 2 photos"}, choices);
        assertEquals("Tumblr's own list is left alone", 2, TUMBLRS.length);
    }

    @Test public void everyOtherMenuStaysTumblrs() {
        PhotoPress.pressed(view, card("staff", "1", null, photo(FIRST)));
        assertSame("one photo", TUMBLRS, PhotoPress.choices(TUMBLRS, asked(FIRST)));
        PhotoPress.pressed(view, card("staff", "1", null, photo(FIRST), photo(FIRST)));
        assertSame("the same photo twice", TUMBLRS, PhotoPress.choices(TUMBLRS, asked(FIRST)));
        PhotoPress.pressed(view, card("staff", "1", null, photo(FIRST), photo("content://media/external/images/1")));
        assertSame("a photo that isn't on the web", TUMBLRS, PhotoPress.choices(TUMBLRS, asked(FIRST)));
        PhotoPress.pressed(view, card("staff", "1", null, photo(FIRST), photo(SECOND)));
        assertSame("a photo from somewhere else, as the full-screen viewer's", TUMBLRS, PhotoPress.choices(TUMBLRS, asked(THIRD)));
        assertSame("no photo named", TUMBLRS, PhotoPress.choices(TUMBLRS, new Bundle()));
        assertSame(TUMBLRS, PhotoPress.choices(TUMBLRS, null));
        assertNull(PhotoPress.choices(null, asked(FIRST)));
        PhotoPress.pressed(view, "a card that isn't a post");
        assertSame(TUMBLRS, PhotoPress.choices(TUMBLRS, asked(FIRST)));
        PhotoPress.pressed(view, null);
        assertSame(TUMBLRS, PhotoPress.choices(TUMBLRS, asked(FIRST)));
    }

    @Test public void offOrPausedTheMenuStaysTumblrs() {
        Object card = card("staff", "1", null, photo(FIRST), photo(SECOND));
        Settings.SAVE_ALL_PHOTOS.save(false);
        PhotoPress.pressed(view, card);
        assertSame(TUMBLRS, PhotoPress.choices(TUMBLRS, asked(FIRST)));
        Settings.SAVE_ALL_PHOTOS.save(true);
        assertSame("a press made while it was off", TUMBLRS, PhotoPress.choices(TUMBLRS, asked(FIRST)));

        PhotoPress.pressed(view, card);
        assertEquals(3, PhotoPress.choices(TUMBLRS, asked(FIRST)).length);
        PauseForTests.pause(HushTumblrPause.Reason.SWITCH);
        assertSame(TUMBLRS, PhotoPress.choices(TUMBLRS, asked(FIRST)));
    }

    @Test public void theChoiceSavesEveryPhotoAndTheOthersStayTumblrs() throws Exception {
        PhotoPress.pressed(view, card("staff", "1", null, photo(FIRST), photo(SECOND), photo(THIRD)));
        Bundle asked = asked(FIRST);
        PhotoPress.choices(TUMBLRS, asked);
        assertFalse(PhotoPress.picked(0, asked));
        assertFalse(PhotoPress.picked(1, asked));
        assertFalse("a cancelled menu", PhotoPress.picked(-1, asked));
        settle();
        assertEquals(0, downloads().getRequestCount());

        assertTrue(PhotoPress.picked(2, asked));
        settle();
        assertEquals(3, downloads().getRequestCount());
        assertRequest(0, FIRST, "tumblr_first.jpg", "image/jpeg");
        assertRequest(1, SECOND.replace(".pnj", ".png"), "tumblr_second.png", "image/png");
        assertRequest(2, THIRD.replace(".gifv", ".gif"), "tumblr_third.gif", "image/gif");
        assertEquals("Saving photos to Downloads", ShadowToast.getTextOfLatestToast());
    }

    /** Android rebuilds an open menu from its arguments alone after closing Tumblr in the background. */
    @Test public void aMenuAndroidRebuiltStillSaves() throws Exception {
        PhotoPress.pressed(view, card("staff", "1", null, photo(FIRST), photo(SECOND)));
        Bundle asked = asked(FIRST);
        PhotoPress.choices(TUMBLRS, asked);
        PhotoPress.forgetForTests();
        assertTrue(PhotoPress.picked(2, asked));
        settle();
        assertEquals(2, downloads().getRequestCount());
    }

    @Test public void theReblogsPhotosComeFirstAsTheCardShowsThem() {
        List<?> trail = Arrays.asList(reblogged(photo(SECOND), "words"), "not a post", reblogged(photo(THIRD)));
        HushPost post = (HushPost) card("staff", "1", trail, photo(FIRST), photo(SECOND)).hushBlockPost();
        assertEquals(Arrays.asList(SECOND, THIRD, FIRST), PhotoPress.photos(post));
        assertEquals("its largest size with an address", Collections.singletonList(SECOND), PhotoPress.photos(
                (HushPost) card("staff", "1", null, photo(null, SECOND, FIRST), photo()).hushBlockPost()));
    }

    @Test public void theNamesCanSayWhichPostThePhotosCameFrom() {
        Object card = card("staff", "7654321", null, photo(FIRST), photo(SECOND));
        assertEquals(Arrays.asList("tumblr_first.jpg", "tumblr_second.png"), names(card));
        Settings.SAVE_NAMES_BY_POST.save(true);
        assertEquals(Arrays.asList("staff_7654321_1.jpg", "staff_7654321_2.png"), names(card));
        assertEquals("a post with no id keeps their own names", Arrays.asList("tumblr_first.jpg", "tumblr_second.png"),
                names(card("staff", null, null, photo(FIRST), photo(SECOND))));
        assertEquals("a name that isn't a blog's stays out of the file's", Arrays.asList("tumblr_first.jpg", "tumblr_second.png"),
                names(card("../up", "7654321", null, photo(FIRST), photo(SECOND))));
    }

    @Test public void aNameWithNoPhotoEndingGetsOne() {
        assertEquals("abc.jpg", PhotoPress.ownName("https://64.media.tumblr.com/x/abc"));
        assertEquals("tumblr_photo.jpg", PhotoPress.ownName("https://64.media.tumblr.com/"));
        assertEquals("abc.webp", PhotoPress.ownName("https://64.media.tumblr.com/x/abc.webp?size=1"));
        assertEquals("image/webp", PhotoPress.mimeType("abc.WEBP"));
    }

    private List<String> names(Object card) {
        PhotoPress.pressed(view, card);
        Bundle asked = asked(FIRST);
        assertEquals(3, PhotoPress.choices(TUMBLRS, asked).length);
        return asked.getStringArrayList(PhotoPress.NAMES);
    }

    private static void assertRequest(long id, String address, String name, String mime) {
        ShadowDownloadManager.ShadowRequest request = Shadow.extract(downloads().getRequest(id));
        assertEquals(address, request.getUri().toString());
        assertEquals(name, request.getDestination().getLastPathSegment());
        assertEquals(mime, request.getMimeType());
        assertEquals("one notification for each photo only while it downloads",
                DownloadManager.Request.VISIBILITY_VISIBLE, request.getNotificationVisibility());
    }

    private static void settle() throws Exception {
        Utils.awaitBackgroundTasksForTests();
        ShadowLooper.idleMainLooper();
    }

    private static ShadowDownloadManager downloads() {
        return shadowOf((DownloadManager) RuntimeEnvironment.getApplication().getSystemService(Context.DOWNLOAD_SERVICE));
    }
}
