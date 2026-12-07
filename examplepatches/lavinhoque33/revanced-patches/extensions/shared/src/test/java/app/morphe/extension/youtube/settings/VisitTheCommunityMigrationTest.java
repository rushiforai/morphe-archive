/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavinhoque33, 2026-12-04.
 */

package app.morphe.extension.youtube.settings;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.pm.PackageInfo;

import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import app.morphe.extension.shared.utils.Utils;

@RunWith(RobolectricTestRunner.class)
// Run startup migration in its own sandbox before any test in this class initializes Settings.
@Config(manifest = Config.NONE, sdk = 28,
        instrumentedPackages = "app.morphe.extension.youtube.settings.VisitTheCommunityMigrationTest")
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class VisitTheCommunityMigrationTest {
    private static final String SUBSCRIPTIONS_KEY = "revanced_hide_community_posts_subscriptions";

    @Before
    public void setUp() throws ReflectiveOperationException {
        var app = RuntimeEnvironment.getApplication();
        var info = new PackageInfo();
        info.packageName = app.getPackageName();
        info.applicationInfo = app.getApplicationInfo();
        info.versionName = "21.45.90";
        Shadows.shadowOf(app.getPackageManager()).installPackage(info);
        // Avoid touching any settings before the startup test writes the old preferences.
        var contextField = Utils.class.getDeclaredField("context");
        contextField.setAccessible(true);
        contextField.set(null, app);
    }

    @Test
    public void aUserWhoHidPostsEverywhereHasTheSectionHiddenAfterTheUpdate() {
        // The posts of the Home feed are hidden by default, so this is a user who also hid the Subscriptions.
        RuntimeEnvironment.getApplication().getSharedPreferences("revanced", 0)
                .edit().putBoolean(SUBSCRIPTIONS_KEY, true).apply();

        assertTrue(Settings.HIDE_COMMENTS_VISIT_THE_COMMUNITY_SECTION.get());
        assertTrue(Settings.COMMENTS_VISIT_THE_COMMUNITY_MIGRATED.get());
    }

    @Test
    public void defaultsAndMixedChoicesLeaveTheSectionShown() {
        // Home and related videos on, Subscriptions and channels off: the defaults of a fresh install.
        assertSectionAfterMigration(false, true, false, false);
        // Posts hidden only in one of the two places that a video is watched from.
        assertSectionAfterMigration(false, false, true, false);
        assertSectionAfterMigration(false, true, false, true);
        // Channel pages never showed the section of the comments.
        assertSectionAfterMigration(false, false, false, true);
        assertSectionAfterMigration(false, false, false, false);
    }

    @Test
    public void hidingPostsEverywhereHidesTheSectionWhateverTheChannelSettingIs() {
        assertSectionAfterMigration(true, true, true, false);
        assertSectionAfterMigration(true, true, true, true);
    }

    @Test
    public void migrationRunsOnlyOnceSoALaterChoiceIsKept() {
        resetMigration(true, true, false);
        Settings.migrateCommentsVisitTheCommunity();
        assertTrue(Settings.HIDE_COMMENTS_VISIT_THE_COMMUNITY_SECTION.get());

        // The user shows the section again, then hides the posts everywhere once more.
        Settings.HIDE_COMMENTS_VISIT_THE_COMMUNITY_SECTION.save(false);
        Settings.HIDE_COMMUNITY_POSTS_HOME_RELATED_VIDEOS.save(true);
        Settings.HIDE_COMMUNITY_POSTS_SUBSCRIPTIONS.save(true);
        Settings.migrateCommentsVisitTheCommunity();

        assertFalse(Settings.HIDE_COMMENTS_VISIT_THE_COMMUNITY_SECTION.get());
    }

    @Test
    public void migrationNeverTurnsAnExplicitChoiceOff() {
        resetMigration(false, true, false);
        Settings.HIDE_COMMENTS_VISIT_THE_COMMUNITY_SECTION.save(true);

        Settings.migrateCommentsVisitTheCommunity();

        assertTrue(Settings.HIDE_COMMENTS_VISIT_THE_COMMUNITY_SECTION.get());
    }

    @Test
    public void onlyAPostsSettingInEveryPlaceCountsAsHiddenEverywhere() {
        assertTrue(Settings.wasVisitTheCommunityHiddenEverywhere(true, true));
        assertFalse(Settings.wasVisitTheCommunityHiddenEverywhere(true, false));
        assertFalse(Settings.wasVisitTheCommunityHiddenEverywhere(false, true));
        assertFalse(Settings.wasVisitTheCommunityHiddenEverywhere(false, false));
    }

    private static void assertSectionAfterMigration(boolean expectedHidden, boolean homeAndRelated,
                                                    boolean subscriptions, boolean channel) {
        resetMigration(homeAndRelated, subscriptions, channel);

        Settings.migrateCommentsVisitTheCommunity();

        String message = "Home " + homeAndRelated + ", Subscriptions " + subscriptions + ", channel " + channel;
        if (expectedHidden) {
            assertTrue(message, Settings.HIDE_COMMENTS_VISIT_THE_COMMUNITY_SECTION.get());
        } else {
            assertFalse(message, Settings.HIDE_COMMENTS_VISIT_THE_COMMUNITY_SECTION.get());
        }
        assertTrue(message, Settings.COMMENTS_VISIT_THE_COMMUNITY_MIGRATED.get());
    }

    /** Puts the settings in the state of an app that did not migrate yet. */
    private static void resetMigration(boolean homeAndRelated, boolean subscriptions, boolean channel) {
        Settings.COMMENTS_VISIT_THE_COMMUNITY_MIGRATED.save(false);
        Settings.HIDE_COMMENTS_VISIT_THE_COMMUNITY_SECTION.save(false);
        Settings.HIDE_COMMUNITY_POSTS_HOME_RELATED_VIDEOS.save(homeAndRelated);
        Settings.HIDE_COMMUNITY_POSTS_SUBSCRIPTIONS.save(subscriptions);
        Settings.HIDE_COMMUNITY_POSTS_CHANNEL.save(channel);
    }
}
