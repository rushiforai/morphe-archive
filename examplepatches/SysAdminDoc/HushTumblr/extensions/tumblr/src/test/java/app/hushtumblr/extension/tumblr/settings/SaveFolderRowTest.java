/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.Intent;
import android.net.Uri;
import android.preference.Preference;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowActivity;
import org.robolectric.shadows.ShadowAlertDialog;
import org.robolectric.shadows.ShadowLooper;

import java.util.EnumSet;

import app.hushtumblr.extension.shared.SettingsContextRule;
import app.hushtumblr.extension.shared.Utils;
import app.hushtumblr.extension.shared.settings.FailingStore;
import app.hushtumblr.extension.tumblr.ui.FakeFolder;
import app.hushtumblr.extension.tumblr.ui.SaveFolder;

/** The Save folder row under Download all photos: Downloads, or a folder from Android's picker. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class SaveFolderRowTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private static final String ROW = HushTumblrPreferenceFragment.SAVE_FOLDER_ROW;
    private static final String DOWNLOADS = "Download all photos and saved videos go to Downloads. Tap to change.";
    private static final String FOLDER = "Download all photos and saved videos go to Tumblr. Tap to change.";

    @Before
    public void startClean() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        PatchFamily.capabilitiesForTests = null;
        ShadowAlertDialog.reset();
        FakeFolder.install();
    }

    @After
    public void restore() throws Exception {
        settle();
        TextSettings.SAVE_FOLDER.resetToDefault();
        PatchFamily.inBuildForTests = null;
    }

    @Test
    public void aFolderPickedInAndroidsPickerIsKept() throws Exception {
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTumblrPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            assertEquals(DOWNLOADS, summary(page));

            ShadowActivity.IntentForResult started = tapFolder(activity, page);
            assertEquals(HushTumblrPreferenceFragment.SAVE_FOLDER, started.requestCode);
            assertEquals(Intent.ACTION_OPEN_DOCUMENT_TREE, started.intent.getAction());
            int asked = Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION;
            assertEquals("access that lasts past a restart", asked, started.intent.getFlags() & asked);

            deliver(activity, started, FakeFolder.PICKED);
            assertEquals(FOLDER, summary(page));
            assertEquals(SaveFolder.saved(FakeFolder.PICKED, "Tumblr"), TextSettings.SAVE_FOLDER.persistedValue());
            assertTrue(SaveFolder.allowed(app(), FakeFolder.PICKED));
            assertNull(SettingsFeedbackTest.message(page.findPreference(ROW)));
        }
    }

    @Test
    public void goingBackToDownloadsGivesTheFolderBack() throws Exception {
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTumblrPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            deliver(activity, tapFolder(activity, page), FakeFolder.PICKED);

            AlertDialog places = tap(page);
            assertEquals("the folder is the marked one", 1, places.getListView().getCheckedItemPosition());
            places.getListView().performItemClick(null, 0, 0);
            settle();
            assertEquals(DOWNLOADS, summary(page));
            assertEquals("", TextSettings.SAVE_FOLDER.persistedValue());
            assertFalse("Tumblr keeps no access it doesn't use", SaveFolder.allowed(app(), FakeFolder.PICKED));
        }
    }

    @Test
    public void aCancelledPickerChangesNothing() throws Exception {
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTumblrPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            deliver(activity, tapFolder(activity, page), FakeFolder.PICKED);
            shadowOf(activity).receiveResult(tapFolder(activity, page).intent, Activity.RESULT_CANCELED, null);
            settle();
            assertEquals(FOLDER, summary(page));
            assertTrue(SaveFolder.allowed(app(), FakeFolder.PICKED));
        }
    }

    /** Files go to the Download folder without a copy, so picking it is the same as Downloads. */
    @Test
    public void theDownloadFolderItselfIsDownloads() throws Exception {
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTumblrPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            deliver(activity, tapFolder(activity, page), Uri.parse("content://folder-test/tree/primary%3ADownload"));
            assertEquals("", TextSettings.SAVE_FOLDER.persistedValue());
            assertEquals(DOWNLOADS, summary(page));
        }
    }

    @Test
    public void aFolderWithNoNameIsYourFolder() throws Exception {
        FakeFolder.name = null;
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTumblrPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            deliver(activity, tapFolder(activity, page), FakeFolder.PICKED);
            assertEquals("Download all photos and saved videos go to your folder. Tap to change.", summary(page));
        }
    }

    @Test
    public void accessTakenBackShowsOnTheRow() throws Exception {
        TextSettings.SAVE_FOLDER.save(SaveFolder.saved(FakeFolder.PICKED, "Tumblr"));
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTumblrPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(controller.get()));
            assertEquals("Tumblr can't save to Tumblr anymore, so files go to Downloads. Tap to pick a folder again.", summary(page));
        }
    }

    @Test
    public void aRefusedSaveKeepsTheFolderInUse() throws Exception {
        Uri other = Uri.parse("content://folder-test/tree/card%3AOther");
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            HushTumblrPreferenceFragment page = SettingsL10nTest.pageOf(SettingsL10nTest.show(activity));
            deliver(activity, tapFolder(activity, page), FakeFolder.PICKED);
            try (FailingStore ignored = FailingStore.install(FailingStore.Fault.COMMIT_FALSE)) {
                deliver(activity, tapFolder(activity, page), other);
            }
            assertEquals("Couldn't use that folder. Try another one.", SettingsFeedbackTest.message(page.findPreference(ROW)));
            assertEquals(FOLDER, summary(page));
            assertTrue(SaveFolder.allowed(app(), FakeFolder.PICKED));
            assertFalse("the folder that wasn't kept", SaveFolder.allowed(app(), other));
        }
    }

    /** Android's access to a folder belongs to this phone, so a settings file can't carry it. */
    @Test
    public void aBackupLeavesTheFolderOut() {
        assertFalse(SettingsBackup.TEXT_ALLOWLIST.contains(TextSettings.SAVE_FOLDER));
    }

    private static AlertDialog tap(HushTumblrPreferenceFragment page) throws Exception {
        Preference row = page.findPreference(ROW);
        assertNotNull("no such row", row);
        SettingsL10nTest.openPageOf(page, ROW);
        row.getOnPreferenceClickListener().onPreferenceClick(row);
        settle();
        AlertDialog places = ShadowAlertDialog.getLatestAlertDialog();
        assertNotNull("the tap opened no list", places);
        assertTrue(places.isShowing());
        assertEquals("Downloads", String.valueOf(places.getListView().getAdapter().getItem(0)));
        assertEquals("Choose a folder", String.valueOf(places.getListView().getAdapter().getItem(1)));
        return places;
    }

    private static ShadowActivity.IntentForResult tapFolder(Activity activity, HushTumblrPreferenceFragment page) throws Exception {
        tap(page).getListView().performItemClick(null, 1, 1);
        settle();
        ShadowActivity.IntentForResult started = shadowOf(activity).getNextStartedActivityForResult();
        assertNotNull("no picker opened", started);
        return started;
    }

    private static void deliver(Activity activity, ShadowActivity.IntentForResult started, Uri folder) throws Exception {
        shadowOf(activity).receiveResult(started.intent, Activity.RESULT_OK, new Intent().setData(folder));
        settle();
    }

    private static String summary(HushTumblrPreferenceFragment page) {
        return String.valueOf(page.findPreference(ROW).getSummary());
    }

    private static void settle() throws Exception {
        for (int round = 0; round < 3; round++) {
            Utils.awaitBackgroundTasksForTests();
            ShadowLooper.idleMainLooper();
        }
    }

    private static Application app() {
        return RuntimeEnvironment.getApplication();
    }
}
