/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.Application;
import android.app.DownloadManager;
import android.content.Context;
import android.content.Intent;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadow.api.Shadow;
import org.robolectric.shadows.ShadowApplication;
import org.robolectric.shadows.ShadowDownloadManager;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowToast;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.TreeSet;

import app.hushtumblr.extension.shared.SettingsContextRule;
import app.hushtumblr.extension.shared.Utils;
import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.shared.settings.HushTumblrPause;
import app.hushtumblr.extension.shared.settings.PauseForTests;
import app.hushtumblr.extension.tumblr.settings.PatchFamily;
import app.hushtumblr.extension.tumblr.settings.PatchFamilyForTests;
import app.hushtumblr.extension.tumblr.settings.TextSettings;

/** Saving a set of files: one toast for all of them, and the folder they're copied into. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class MediaSavesTest {
    private static final MediaSaves.Item ONE = new MediaSaves.Item("https://64.media.tumblr.com/a/one.jpg", "one.jpg", "image/jpeg");
    private static final MediaSaves.Item TWO = new MediaSaves.Item("https://64.media.tumblr.com/b/two.png", "two.png", "image/png");
    private static final MediaSaves.Item CLIP = new MediaSaves.Item("https://va.media.tumblr.com/clip.mp4", "clip.mp4", "video/mp4");

    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @Before public void setUp() {
        PatchFamilyForTests.inBuild(EnumSet.allOf(PatchFamily.class));
        PatchFamilyForTests.capabilities(EnumSet.allOf(PatchFamily.Capability.class));
        PauseForTests.resume();
        HookStatus.clear();
        ShadowToast.reset();
        FakeFolder.install();
    }

    @After public void restore() throws Exception {
        settle();
        TextSettings.SAVE_FOLDER.resetToDefault();
        PatchFamilyForTests.inBuild(null);
        PatchFamilyForTests.capabilities(null);
        PauseForTests.resume();
        HookStatus.clear();
        MediaSaves.forgetForTests();
    }

    @Test public void oneToastSaysEveryPhotoIsIn() throws Exception {
        save(MediaSaves.Kind.PHOTOS, ONE, TWO);
        assertEquals("Saving photos to Downloads", ShadowToast.getTextOfLatestToast());
        ShadowToast.reset();
        finish(0, DownloadManager.STATUS_SUCCESSFUL);
        assertNull("one more to go", ShadowToast.getTextOfLatestToast());
        finish(1, DownloadManager.STATUS_SUCCESSFUL);
        assertEquals("Photos saved to Downloads", ShadowToast.getTextOfLatestToast());
        assertEquals(1, ShadowToast.shownToastCount());
        assertNull("stops listening once nothing is saving", listener());
    }

    @Test public void aPhotoThatFailedIsCountedOut() throws Exception {
        save(MediaSaves.Kind.PHOTOS, ONE, TWO);
        finish(0, DownloadManager.STATUS_FAILED);
        finish(1, DownloadManager.STATUS_SUCCESSFUL);
        assertEquals("Saved 1 of 2 photos", ShadowToast.getTextOfLatestToast());
    }

    @Test public void noPhotoInSaysSo() throws Exception {
        save(MediaSaves.Kind.PHOTOS, ONE, TWO);
        finish(1, DownloadManager.STATUS_FAILED);
        finish(0, DownloadManager.STATUS_FAILED);
        assertEquals("Couldn't save the photos", ShadowToast.getTextOfLatestToast());
    }

    @Test public void aSecondTapWhileTheyDownloadStartsNothingNew() throws Exception {
        save(MediaSaves.Kind.PHOTOS, ONE, TWO);
        save(MediaSaves.Kind.PHOTOS, ONE, TWO);
        assertEquals(2, downloads().getRequestCount());
        assertEquals("Already saving", ShadowToast.getTextOfLatestToast());
    }

    @Test public void photosStillInDownloadsArentFetchedAgain() throws Exception {
        save(MediaSaves.Kind.PHOTOS, ONE);
        FakeFolder.downloaded(0, "one");
        finish(0, DownloadManager.STATUS_SUCCESSFUL);
        save(MediaSaves.Kind.PHOTOS, ONE);
        assertEquals("Already saved", ShadowToast.getTextOfLatestToast());
        save(MediaSaves.Kind.PHOTOS, ONE, TWO);
        assertEquals("the one that isn't there yet", 2, downloads().getRequestCount());
    }

    @Test public void aFinishedPhotoMovesToTheFolder() throws Exception {
        pickFolder();
        save(MediaSaves.Kind.PHOTOS, ONE, TWO);
        assertEquals("Saving photos to Tumblr", ShadowToast.getTextOfLatestToast());
        FakeFolder.downloaded(0, "first");
        FakeFolder.downloaded(1, "second");
        finish(0, DownloadManager.STATUS_SUCCESSFUL);
        finish(1, DownloadManager.STATUS_SUCCESSFUL);
        assertEquals("Photos saved to Tumblr", ShadowToast.getTextOfLatestToast());
        assertEquals(new TreeSet<>(Arrays.asList("one.jpg", "two.png")), FakeFolder.names());
        assertEquals("first", FakeFolder.read("one.jpg"));
        assertEquals("second", FakeFolder.read("two.png"));
        assertEquals("their Downloads copies wait for Android's last update of them", 2, downloads().getRequestCount());
        later(MediaSaves.LEAVES_DOWNLOADS_AFTER_MS - 1);
        assertEquals(2, downloads().getRequestCount());
        later(1);
        assertEquals("their Downloads copies are gone", 0, downloads().getRequestCount());
        assertEquals(new TreeSet<>(Arrays.asList("one.jpg", "two.png")), FakeFolder.names());
    }

    /** With the folder turned off again, a copy about to leave Downloads isn't what the person asked for. */
    @Test public void aCopyAboutToGoDoesntCountAsSaved() throws Exception {
        pickFolder();
        save(MediaSaves.Kind.PHOTOS, ONE);
        FakeFolder.downloaded(0, "first");
        finish(0, DownloadManager.STATUS_SUCCESSFUL);
        TextSettings.SAVE_FOLDER.resetToDefault();
        save(MediaSaves.Kind.PHOTOS, ONE);
        assertEquals("Saving photos to Downloads", ShadowToast.getTextOfLatestToast());
        assertEquals(2, downloads().getRequestCount());
        later(MediaSaves.LEAVES_DOWNLOADS_AFTER_MS);
        assertEquals("only the first one goes", 1, downloads().getRequestCount());
        assertNotNull(downloads().getRequest(1));
    }

    @Test public void savedVideosGoToTheFolderToo() throws Exception {
        pickFolder();
        save(MediaSaves.Kind.VIDEO, CLIP);
        assertEquals("Saving to Tumblr", ShadowToast.getTextOfLatestToast());
        FakeFolder.downloaded(0, "clip");
        finish(0, DownloadManager.STATUS_SUCCESSFUL);
        assertEquals("Video saved to Tumblr", ShadowToast.getTextOfLatestToast());
        assertEquals("clip", FakeFolder.read("clip.mp4"));
    }

    @Test public void aPhotoTheFolderHasIsntFetchedAgain() throws Exception {
        pickFolder();
        FakeFolder.put("one.jpg");
        save(MediaSaves.Kind.PHOTOS, ONE);
        assertEquals("Already saved", ShadowToast.getTextOfLatestToast());
        assertEquals(0, downloads().getRequestCount());
    }

    @Test public void aFolderThatTakesNoFileLeavesThePhotoInDownloads() throws Exception {
        pickFolder();
        save(MediaSaves.Kind.PHOTOS, ONE);
        FakeFolder.downloaded(0, "first");
        FakeFolder.full = true;
        finish(0, DownloadManager.STATUS_SUCCESSFUL);
        assertEquals("the toast names where it is", "Photos saved to Downloads", ShadowToast.getTextOfLatestToast());
        assertEquals(1, downloads().getRequestCount());
        assertTrue(FakeFolder.names().isEmpty());
    }

    /** The download is gone by the time it's copied, so the file made for it goes too. */
    @Test public void aCopyThatStopsLeavesNoHalfFile() throws Exception {
        pickFolder();
        save(MediaSaves.Kind.PHOTOS, ONE);
        finish(0, DownloadManager.STATUS_SUCCESSFUL);
        assertTrue(FakeFolder.names().isEmpty());
        try {
            SaveFolder.copyIn(app(), FakeFolder.PICKED, "half.jpg", "image/jpeg", new java.io.InputStream() {
                @Override public int read() throws java.io.IOException { throw new java.io.IOException("gone"); }
            });
            org.junit.Assert.fail("the copy didn't say it stopped");
        } catch (java.io.IOException expected) {
            assertEquals("gone", expected.getMessage());
        }
        assertTrue(FakeFolder.names().isEmpty());
    }

    @Test public void accessTakenBackMeansDownloads() throws Exception {
        pickFolder();
        FakeFolder.refuse(app());
        save(MediaSaves.Kind.PHOTOS, ONE);
        assertEquals("Saving photos to Downloads", ShadowToast.getTextOfLatestToast());
        assertNull(SaveFolder.now(app()));
    }

    @Test public void pausedOrWithoutThePatchFilesGoToDownloads() {
        pickFolder();
        assertEquals(FakeFolder.PICKED, SaveFolder.now(app()));
        PauseForTests.pause(HushTumblrPause.Reason.SWITCH);
        assertNull(SaveFolder.now(app()));
        PauseForTests.resume();
        PatchFamilyForTests.capabilities(EnumSet.complementOf(EnumSet.of(PatchFamily.Capability.PHOTO_MENU)));
        assertNull(SaveFolder.now(app()));
    }

    private static void pickFolder() {
        FakeFolder.allow(app());
        TextSettings.SAVE_FOLDER.save(SaveFolder.saved(FakeFolder.PICKED, "Tumblr"));
    }

    private static void save(MediaSaves.Kind kind, MediaSaves.Item... items) throws Exception {
        List<MediaSaves.Item> all = items.length == 1 ? Collections.singletonList(items[0]) : Arrays.asList(items);
        MediaSaves.save(app(), kind, all);
        settle();
    }

    /** Android's download service says download [id] ended with [status]. */
    private static void finish(long id, int status) throws Exception {
        ShadowDownloadManager.ShadowRequest request = Shadow.extract(downloads().getRequest(id));
        request.setStatus(status);
        ShadowApplication.Wrapper listener = listener();
        assertNotNull("no download listener registered", listener);
        listener.broadcastReceiver.onReceive(app(),
                new Intent(DownloadManager.ACTION_DOWNLOAD_COMPLETE).putExtra(DownloadManager.EXTRA_DOWNLOAD_ID, id));
        settle();
    }

    private static ShadowApplication.Wrapper listener() {
        for (ShadowApplication.Wrapper registration : shadowOf(app()).getRegisteredReceivers()) {
            if (registration.intentFilter.hasAction(DownloadManager.ACTION_DOWNLOAD_COMPLETE)) return registration;
        }
        return null;
    }

    private static void settle() throws Exception {
        Utils.awaitBackgroundTasksForTests();
        ShadowLooper.idleMainLooper();
    }

    private static void later(long ms) throws Exception {
        ShadowLooper.idleMainLooper(ms, java.util.concurrent.TimeUnit.MILLISECONDS);
        settle();
    }

    private static ShadowDownloadManager downloads() {
        return shadowOf((DownloadManager) app().getSystemService(Context.DOWNLOAD_SERVICE));
    }

    private static Application app() {
        return RuntimeEnvironment.getApplication();
    }
}
