/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavinhoque33, 2026-12-04.
 */
package app.morphe.extension.youtube.patches.components;

import static app.morphe.extension.shared.patches.components.Filter.FilterContentType.IDENTIFIER;
import static app.morphe.extension.shared.patches.components.Filter.FilterContentType.PATH;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.pm.PackageInfo;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.util.List;

import app.morphe.extension.shared.patches.components.Filter;
import app.morphe.extension.shared.patches.components.Filter.FilterContentType;
import app.morphe.extension.shared.patches.components.LazyBufferFilter.Buffer;
import app.morphe.extension.shared.patches.components.StringFilterGroup;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.PlayerType;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class VisitTheCommunityFilterTest {
    private static final String ENTRY_ID = "communities_entrypoint.eml-fe|1a2b";
    private static final String ENTRY_PATH =
            "comment_thread.e|5e6f|CellType|communities_entrypoint.e|1a2b|CellType|";
    private static final String NO_COMMENTS_PATH = "comment_zero_state.e|3c4d|CellType|";
    private static final String POST_ID = "images_post_root_slim.eml-fe|a1";
    private static final String POST_PATH = POST_ID + "|CellType|";
    private static final Buffer NO_BUFFER = () -> new byte[0];

    /** Where a video is watched from, which the legacy rule of the entry followed. */
    private static final String[] BROWSE_IDS = {"FEwhat_to_watch", "FEsubscriptions", "UCexample"};

    private FeedComponentsFilter feedFilter;
    private CommentsFilter commentsFilter;

    @Before
    public void setUp() {
        var application = RuntimeEnvironment.getApplication();
        PackageInfo packageInfo = new PackageInfo();
        packageInfo.packageName = application.getPackageName();
        packageInfo.versionName = "21.45.90";
        packageInfo.applicationInfo = application.getApplicationInfo();
        Shadows.shadowOf(application.getPackageManager()).installPackage(packageInfo);

        Utils.setContext(application);
        FeedComponentsFilter.setBrowseId("FEwhat_to_watch");
        PlayerType.setFromString("WATCH_WHILE_MAXIMIZED");
        setPostSettings(true, false, false);
        Settings.HIDE_COMMENTS_VISIT_THE_COMMUNITY_SECTION.save(false);
        Settings.HIDE_COMMENTS_ZERO_STATE.save(false);
        Settings.HIDE_LIVE_STREAMS.save(false);
        Settings.HIDE_CAROUSEL_SHELF_HOME.save(false);
        Settings.HIDE_LATEST_POSTS.save(false);

        feedFilter = new FeedComponentsFilter();
        commentsFilter = new CommentsFilter();
    }

    @Test
    public void entryFollowsOnlyItsOwnSwitchWhateverTheSettingsOfThePostsAre() {
        for (String browseId : BROWSE_IDS) {
            FeedComponentsFilter.setBrowseId(browseId);
            for (boolean visitTheCommunity : new boolean[]{false, true}) {
                Settings.HIDE_COMMENTS_VISIT_THE_COMMUNITY_SECTION.save(visitTheCommunity);

                for (int posts = 0; posts < 8; posts++) {
                    setPostSettings((posts & 1) != 0, (posts & 2) != 0, (posts & 4) != 0);

                    assertEquals("Entry in " + browseId + " with posts " + posts,
                            visitTheCommunity, isHiddenByComments(ENTRY_ID, ENTRY_PATH));
                    assertFalse("The feed no longer hides the entry in " + browseId + " with posts " + posts,
                            isHiddenByFeed(ENTRY_ID, ENTRY_PATH));
                }
            }
        }
    }

    @Test
    public void entryIsHiddenInTheCommentsOfAPlayerThatIsMinimizedOrFullscreenToo() {
        Settings.HIDE_COMMENTS_VISIT_THE_COMMUNITY_SECTION.save(true);
        setPostSettings(false, false, false);

        for (String playerType : new String[]{"WATCH_WHILE_FULLSCREEN", "WATCH_WHILE_MAXIMIZED", "NONE"}) {
            PlayerType.setFromString(playerType);
            assertTrue(playerType, isHiddenByComments(ENTRY_ID, ENTRY_PATH));
        }
    }

    @Test
    public void noCommentsYetKeepsItsOwnSwitchBothWays() {
        for (boolean visitTheCommunity : new boolean[]{false, true}) {
            Settings.HIDE_COMMENTS_VISIT_THE_COMMUNITY_SECTION.save(visitTheCommunity);

            Settings.HIDE_COMMENTS_ZERO_STATE.save(false);
            assertFalse(isHiddenByComments("comment_zero_state.e|3c4d", NO_COMMENTS_PATH));
            assertEquals(visitTheCommunity, isHiddenByComments(ENTRY_ID, ENTRY_PATH));

            Settings.HIDE_COMMENTS_ZERO_STATE.save(true);
            assertTrue(isHiddenByComments("comment_zero_state.e|3c4d", NO_COMMENTS_PATH));
            assertEquals(visitTheCommunity, isHiddenByComments(ENTRY_ID, ENTRY_PATH));
        }
    }

    @Test
    public void postsOfTheFeedKeepTheirSettingsWhateverTheSwitchOfTheEntryIs() {
        PlayerType.setFromString("NONE");

        for (boolean visitTheCommunity : new boolean[]{false, true}) {
            Settings.HIDE_COMMENTS_VISIT_THE_COMMUNITY_SECTION.save(visitTheCommunity);

            setPostSettings(true, false, false);
            assertTrue(isHiddenByFeed(POST_ID, POST_PATH));
            assertFalse(isHiddenByComments(POST_ID, POST_PATH));

            setPostSettings(false, false, false);
            assertFalse(isHiddenByFeed(POST_ID, POST_PATH));
        }
    }

    private static void setPostSettings(boolean homeAndRelated, boolean subscriptions, boolean channel) {
        Settings.HIDE_COMMUNITY_POSTS_HOME_RELATED_VIDEOS.save(homeAndRelated);
        Settings.HIDE_COMMUNITY_POSTS_SUBSCRIPTIONS.save(subscriptions);
        Settings.HIDE_COMMUNITY_POSTS_CHANNEL.save(channel);
    }

    private boolean isHiddenByComments(String identifier, String path) {
        return isHidden(commentsFilter, identifier, path, (group, type, index) ->
                commentsFilter.isFilteredLazy(null, "", "", path, NO_BUFFER, group, type, index));
    }

    private boolean isHiddenByFeed(String identifier, String path) {
        return isHidden(feedFilter, identifier, path, (group, type, index) ->
                feedFilter.isFilteredLazy(path, "", "", NO_BUFFER, group, type, index));
    }

    /** The decision of the filter once a group matched a component. */
    private interface Decision {
        boolean isFiltered(StringFilterGroup group, FilterContentType type, int matchedIndex);
    }

    /**
     * Runs a component through the callbacks of a filter like the Litho hook does:
     * the group that matches is found first, and the filter then decides.
     */
    private static boolean isHidden(Filter filter, String identifier, String path, Decision decision) {
        return matches(filter, "identifierCallbacks", identifier, IDENTIFIER, decision)
                || matches(filter, "pathCallbacks", path, PATH, decision);
    }

    @SuppressWarnings("unchecked")
    private static boolean matches(Filter filter, String callbacksField, String input,
                                   FilterContentType type, Decision decision) {
        try {
            Field field = Filter.class.getDeclaredField(callbacksField);
            field.setAccessible(true);
            for (StringFilterGroup group : (List<StringFilterGroup>) field.get(filter)) {
                var result = group.check(input);
                if (result.isFiltered() && decision.isFiltered(group, type, result.getMatchedIndex())) {
                    return true;
                }
            }
            return false;
        } catch (ReflectiveOperationException ex) {
            throw new AssertionError(ex);
        }
    }
}
