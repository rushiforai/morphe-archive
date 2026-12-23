/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.notifications;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import app.hushtumblr.extension.shared.SettingsContextRule;
import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.shared.settings.BooleanSetting;
import app.hushtumblr.extension.shared.settings.HushTumblrPause;
import app.hushtumblr.extension.shared.settings.PauseForTests;
import app.hushtumblr.extension.tumblr.settings.PatchFamily;
import app.hushtumblr.extension.tumblr.settings.PatchFamilyForTests;
import app.hushtumblr.extension.tumblr.settings.Settings;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class ActivityNotificationsTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @Before public void setUp() {
        PatchFamilyForTests.inBuild(EnumSet.allOf(PatchFamily.class));
        PatchFamilyForTests.capabilities(EnumSet.allOf(PatchFamily.Capability.class));
        reset();
    }

    @After public void restore() {
        reset();
        PatchFamilyForTests.inBuild(null);
        PatchFamilyForTests.capabilities(null);
    }

    private void reset() {
        for (BooleanSetting setting : switches()) setting.resetToDefault();
        PauseForTests.resume();
        ActivityNotifications.request(null);
        HookStatus.clear();
    }

    @Test public void allSwitchesStartOffAndNothingChangesUntilOneIsEnabled() {
        List<?> page = Arrays.asList(item("Like"), item("Reblog"), item("Reply"), item("Follower"),
                item("UserMention"), item("Ask"), item("Boop"));
        for (BooleanSetting setting : switches()) assertFalse(setting.key, setting.get());
        assertSame(page, ActivityNotifications.filter(page));
        assertNull(ActivityNotifications.filter(null));
        List<?> empty = Collections.emptyList();
        assertSame(empty, ActivityNotifications.filter(empty));
    }

    @Test public void eachSwitchHidesItsSingleAndRollupTypesWhileOthersStayInOrder() {
        String[][] groups = {
                {"Like", "LikeRollup"}, {"Reblog", "ReblogNaked", "ReblogNakedRollup"},
                {"Reply", "ReplyToComment"}, {"Follower", "FollowerRollup"},
                {"NoteMention", "UserMention"}, {"Ask", "AskAnswer"}, {"Boop", "BoopRollup"}
        };
        for (int selected = 0; selected < groups.length; selected++) {
            reset();
            switches().get(selected).save(true);
            List<Object> page = new ArrayList<>();
            List<Object> expected = new ArrayList<>();
            for (int group = 0; group < groups.length; group++) {
                for (String type : groups[group]) {
                    Object notification = item(type);
                    page.add(notification);
                    if (group != selected) expected.add(notification);
                }
            }
            List<Object> original = new ArrayList<>(page);
            assertEquals("switch " + selected, expected, ActivityNotifications.filter(page));
            assertEquals(original, page);
        }
    }

    @Test public void independentSwitchesCanHideAWholePageWithoutMutatingAnImmutableList() {
        Settings.HIDE_NOTIFICATION_LIKES.save(true);
        Settings.HIDE_NOTIFICATION_REBLOGS.save(true);
        List<?> page = Collections.unmodifiableList(Arrays.asList(item("LikeRollup"), item("ReblogNaked")));
        assertTrue(ActivityNotifications.filter(page).isEmpty());
        assertEquals(2, page.size());
        assertTrue(HookStatus.report().get(0).contains("notification removed 2"));
    }

    @Test public void unknownNullUnreadableAndNonInteractionItemsStayBesideKnownTypes() {
        for (BooleanSetting setting : switches()) setting.save(true);
        HushActivityNotification broken = () -> { throw new IllegalStateException("unreadable"); };
        Object ordinary = new Object();
        List<?> survivors = Arrays.asList(null, ordinary, item(null), item("Unknown"), item("FutureType"), broken,
                item("Conversational"), item("ConversationalRollup"), item("PostFlagged"), item("MilestoneLike"));
        List<Object> page = new ArrayList<>(survivors);
        page.add(2, item("Like"));
        assertEquals(survivors, ActivityNotifications.filter(page));
        assertTrue(HookStatus.report().get(0).contains("activity type"));
    }

    @Test public void noMatchingTypesReturnsTheSameList() {
        Settings.HIDE_NOTIFICATION_LIKES.save(true);
        List<?> page = Arrays.asList(item("Reply"), item("FutureType"));
        assertSame(page, ActivityNotifications.filter(page));
    }

    @Test public void pauseStartupAndMissingCapabilityKeepTheOriginalPageAndSavedChoice() {
        Settings.HIDE_NOTIFICATION_LIKES.save(true);
        List<?> page = Collections.singletonList(item("Like"));
        for (HushTumblrPause.Reason reason : HushTumblrPause.Reason.values()) {
            if (reason == HushTumblrPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            assertSame(reason.name(), page, ActivityNotifications.filter(page));
            assertTrue(Settings.HIDE_NOTIFICATION_LIKES.savedValue());
            PauseForTests.resume();
        }
        SettingsContextRule.withoutContext(() -> assertSame(page, ActivityNotifications.filter(page)));
        SettingsContextRule.beforeThePauseIsDecided(() -> assertSame(page, ActivityNotifications.filter(page)));
        PatchFamilyForTests.capabilities(EnumSet.noneOf(PatchFamily.Capability.class));
        assertSame(page, ActivityNotifications.filter(page));
        PatchFamilyForTests.capabilities(EnumSet.allOf(PatchFamily.Capability.class));
        PatchFamilyForTests.inBuild(EnumSet.noneOf(PatchFamily.class));
        assertSame(page, ActivityNotifications.filter(page));
    }

    @Test public void aListFailureAfterAnEarlierRemovalReturnsTheEntireOriginalPage() {
        Settings.HIDE_NOTIFICATION_LIKES.save(true);
        List<Object> page = new AbstractList<Object>() {
            @Override public int size() { return 2; }
            @Override public Object get(int index) {
                if (index == 0) return item("Like");
                throw new IllegalStateException("unreadable page");
            }
        };
        assertSame(page, ActivityNotifications.filter(page));
        assertFalse(HookStatus.report().get(0).contains("notification removed"));
    }

    @Test public void onlyFromMutualsKeepsTheirItemsAndWhateverNamesNobody() {
        Settings.ACTIVITY_FROM_MUTUALS.save(true);
        List<Object> kept = new ArrayList<>();
        List<Object> page = new ArrayList<>();
        for (String type : new String[] {"Like", "Reblog", "ReblogNaked", "Reply", "ReplyToComment", "Follower",
                "NoteMention", "UserMention", "Ask", "AskAnswer", "Boop"}) {
            Object friend = from(type, true);
            page.add(from(type, false));
            page.add(friend);
            kept.add(friend);
        }
        // A group doesn't say which of its blogs are mutuals, and the rest aren't about a blog's action.
        for (Object other : Arrays.asList(item("LikeRollup"), item("FollowerRollup"), item("Conversational"),
                item("PostFlagged"), item("MilestoneLike"), from("FutureType", false))) {
            page.add(other);
            kept.add(other);
        }
        assertEquals(kept, ActivityNotifications.filter(page));
        assertTrue(HookStatus.report().get(0).contains("notification removed 11"));
    }

    @Test public void aHiddenKindIsHiddenFromMutualsToo() {
        Settings.ACTIVITY_FROM_MUTUALS.save(true);
        Settings.HIDE_NOTIFICATION_LIKES.save(true);
        Object reblog = from("Reblog", true);
        assertEquals(Collections.singletonList(reblog),
                ActivityNotifications.filter(Arrays.asList(from("Like", true), reblog, from("Reblog", false))));
    }

    @Test public void anItemThatCannotSayWhoItIsFromStays() {
        Settings.ACTIVITY_FROM_MUTUALS.save(true);
        Object broken = new Item("Like", false) {
            @Override public boolean hushFromMutual() { throw new IllegalStateException("unreadable"); }
        };
        List<?> page = Collections.singletonList(broken);
        assertSame(page, ActivityNotifications.filter(page));
    }

    @Test public void theRequestAsksForSingleItemsOnlyWhileMutualsAreFiltered() {
        Map<String, String> options = new HashMap<>();
        assertSame("off: the options stay Tumblr's", options, ActivityNotifications.request(options));
        assertTrue(options.isEmpty());
        options.put("rollups", "true");
        options.put("types[0]", "like");
        Map<String, String> sealed = Collections.unmodifiableMap(options);
        assertSame("off: the Custom filter's grouping stays", sealed, ActivityNotifications.request(sealed));
        Settings.ACTIVITY_FROM_MUTUALS.save(true);
        Map<String, String> sent = ActivityNotifications.request(sealed);
        assertEquals("false", sent.get("rollups"));
        assertEquals("like", sent.get("types[0]"));
        assertEquals("Tumblr's own options stay as they were", "true", options.get("rollups"));
        assertNull(ActivityNotifications.request(null));
    }

    @Test public void aPageThatLostEverythingGoesOnToTheNextOne() {
        assertTrue("nothing was hidden", ActivityNotifications.showsEmpty(true, "/next"));
        Settings.HIDE_NOTIFICATION_LIKES.save(true);
        assertTrue(ActivityNotifications.filter(Collections.singletonList(item("Like"))).isEmpty());
        assertFalse(ActivityNotifications.showsEmpty(true, "/next"));
        assertEquals("/next", ActivityNotifications.nextPage("/next"));
        assertTrue("there's no page after it", ActivityNotifications.showsEmpty(true, null));
        assertTrue("there's no page after it", ActivityNotifications.showsEmpty(true, ""));
        assertFalse("a list with items is Tumblr's to show", ActivityNotifications.showsEmpty(false, "/next"));

        ActivityNotifications.filter(Arrays.asList(item("Like"), item("Reply")));
        assertTrue("an empty page Tumblr's server sent stays its own", ActivityNotifications.showsEmpty(true, "/next"));
    }

    @Test public void aListWithEverythingHiddenStopsAskingUntilARefresh() {
        Settings.ACTIVITY_FROM_MUTUALS.save(true);
        List<?> strangers = Collections.singletonList(from("Like", false));
        for (int page = 1; page < ActivityNotifications.LIMIT; page++) {
            ActivityNotifications.filter(strangers);
            assertFalse("page " + page, ActivityNotifications.showsEmpty(true, "/next"));
            assertEquals("page " + page, "/next", ActivityNotifications.nextPage("/next"));
        }
        ActivityNotifications.filter(strangers);
        assertTrue(ActivityNotifications.showsEmpty(true, "/next"));
        assertNull(ActivityNotifications.nextPage("/next"));

        PauseForTests.pause(HushTumblrPause.Reason.SWITCH);
        assertEquals("paused, the list is Tumblr's", "/next", ActivityNotifications.nextPage("/next"));
        PauseForTests.resume();

        ActivityNotifications.request(new HashMap<>());
        assertEquals("/next", ActivityNotifications.nextPage("/next"));
        ActivityNotifications.filter(strangers);
        assertFalse(ActivityNotifications.showsEmpty(true, "/next"));
    }

    @Test public void oneItemLeftOnAPageStartsTheCountOver() {
        Settings.ACTIVITY_FROM_MUTUALS.save(true);
        for (int page = 0; page < ActivityNotifications.LIMIT * 3; page++) {
            ActivityNotifications.filter(Arrays.asList(from("Like", false), from("Like", page % 5 == 4)));
            assertEquals("page " + page, "/next", ActivityNotifications.nextPage("/next"));
        }
    }

    @Test public void theFilterButtonSaysWhenOnlyMutualsAreListed() {
        assertEquals("All Activity", ActivityNotifications.label("All Activity"));
        Settings.ACTIVITY_FROM_MUTUALS.save(true);
        assertEquals("All Activity, only mutuals", ActivityNotifications.label("All Activity"));
        assertNull(ActivityNotifications.label(null));
        assertEquals("", ActivityNotifications.label(""));
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.ACTIVITY_NOTIFICATION_LIST));
        assertEquals("All Activity", ActivityNotifications.label("All Activity"));
        List<?> page = Collections.singletonList(from("Like", false));
        assertSame(page, ActivityNotifications.filter(page));
    }

    @Test public void activityOnAPostMutedInTumblrGoesWhateverItsKind() {
        Settings.HIDE_MUTED_ACTIVITY.save(true);
        List<Object> kept = new ArrayList<>();
        List<Object> page = new ArrayList<>();
        for (String type : new String[] {"Like", "LikeRollup", "Reblog", "ReblogNaked", "ReblogNakedRollup", "Reply",
                "ReplyToComment", "CommunityReactionCount"}) {
            Object heard = on(type, false, "12");
            page.add(on(type, true, "11"));
            page.add(heard);
            kept.add(heard);
        }
        // Someone naming the account, a follow, a conversation and a notice aren't activity on a post.
        for (Object other : Arrays.asList(item("NoteMention"), item("Follower"), item("Conversational"), item("PostFlagged"))) {
            page.add(other);
            kept.add(other);
        }
        assertEquals(kept, ActivityNotifications.filter(page));
        assertTrue(HookStatus.report().get(0).contains("notification removed 8"));
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.ACTIVITY_NOTIFICATION_LIST));
        assertSame(page, ActivityNotifications.filter(page));
    }

    @Test public void anItemThatCannotSayWhetherItsPostIsMutedStays() {
        Settings.HIDE_MUTED_ACTIVITY.save(true);
        List<?> page = Collections.singletonList(new Post("Like", false, "11") {
            @Override public boolean hushPostMuted() { throw new IllegalStateException("unreadable"); }
        });
        assertSame(page, ActivityNotifications.filter(page));
    }

    /** For PausedHooksTest: whether a like on a post muted in Tumblr leaves the list. */
    public static boolean hidesAMutedPost() {
        return ActivityNotifications.filter(Collections.singletonList(on("Like", true, "11"))).isEmpty();
    }

    private static class Post implements HushActivityNotification, HushMutedActivity {
        private final String type, post;
        private final boolean muted;
        Post(String type, boolean muted, String post) { this.type = type; this.muted = muted; this.post = post; }
        @Override public String hushNotificationType() { return type; }
        @Override public boolean hushPostMuted() { return muted; }
        @Override public String hushTargetPost() { return post; }
    }

    /** One item on the account's post [post], [muted] or not in Tumblr. */
    public static Object on(String type, boolean muted, String post) { return new Post(type, muted, post); }

    /** For PausedHooksTest: whether a stranger's like leaves the list. */
    public static boolean hidesAStranger() {
        return ActivityNotifications.filter(Collections.singletonList(from("Like", false))).isEmpty();
    }

    /** For PausedHooksTest: whether a request asks for single items. */
    public static boolean asksForSingleItems() {
        return "false".equals(ActivityNotifications.request(new HashMap<>()).get("rollups"));
    }

    private static class Item implements HushActivityNotification, HushMutualActivity {
        private final String type;
        private final boolean mutual;
        Item(String type, boolean mutual) { this.type = type; this.mutual = mutual; }
        @Override public String hushNotificationType() { return type; }
        @Override public boolean hushFromMutual() { return mutual; }
    }

    private static Object from(String type, boolean mutual) { return new Item(type, mutual); }

    private static HushActivityNotification item(String type) { return () -> type; }

    private static List<BooleanSetting> switches() {
        return Arrays.asList(Settings.HIDE_NOTIFICATION_LIKES, Settings.HIDE_NOTIFICATION_REBLOGS,
                Settings.HIDE_NOTIFICATION_REPLIES, Settings.HIDE_NOTIFICATION_FOLLOWS,
                Settings.HIDE_NOTIFICATION_MENTIONS, Settings.HIDE_NOTIFICATION_ASKS,
                Settings.HIDE_NOTIFICATION_BOOPS, Settings.ACTIVITY_FROM_MUTUALS, Settings.HIDE_MUTED_ACTIVITY);
    }
}
