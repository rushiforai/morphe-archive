/*
 * Copyright 2026 icysymmetra/tiktok-patches-for-morphe contributors
 * https://github.com/icysymmetra/tiktok-patches-for-morphe
 */
package app.morphe.extension.pinedrama.navigation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

import android.app.Activity;
import android.os.Looper;
import android.view.View;
import android.widget.FrameLayout;

import app.morphe.extension.pinedrama.SettingsContextRule;
import app.morphe.extension.pinedrama.settings.Settings;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.settings.Setting;

import java.util.ArrayList;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

/**
 * The two tab lists: what stays, what a tab PineDrama adds later does, and the strip of names that
 * goes when it's asked to or when only one tab is left.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class NavigationTabsFilterTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    /** A tab the way PineDrama's nodes are: its tag behind tag(). */
    public static final class Tab {
        private final String tag;

        Tab(String tag) {
            this.tag = tag;
        }

        public String tag() {
            return tag;
        }
    }

    private static List<Tab> tabs(String... tags) {
        List<Tab> tabs = new ArrayList<>();
        for (String tag : tags) tabs.add(new Tab(tag));
        return tabs;
    }

    private static List<String> tags(List<?> tabs) {
        List<String> tags = new ArrayList<>();
        for (Object tab : tabs) tags.add(((Tab) tab).tag());
        return tags;
    }

    @Before @After public void reset() {
        for (Setting<?> setting : new Setting<?>[]{Settings.FEED_NAVIGATION, Settings.FEED_NAVIGATION_TABS,
                Settings.FEED_NAVIGATION_BLOCK_NEW_TABS, Settings.FEED_NAVIGATION_OBSERVED_TABS,
                Settings.BOTTOM_NAVIGATION, Settings.BOTTOM_NAVIGATION_TABS,
                Settings.BOTTOM_NAVIGATION_BLOCK_NEW_TABS, Settings.BOTTOM_NAVIGATION_OBSERVED_TABS,
                Settings.HIDE_FEED_TAB_STRIP}) {
            setting.resetToDefault();
        }
        NavigationTabsFilter.resetForTests();
    }

    @Test public void offTheListsAreUntouchedAndWhatTheyHeldIsRemembered() {
        List<Tab> top = tabs("homepage_ai_series", "Drama", "topic_food");
        assertSame(top, NavigationTabsFilter.filterTopTabs(top));
        assertEquals("AI_SERIES,SERIES,RAW:topic_food", Settings.FEED_NAVIGATION_OBSERVED_TABS.get());
        List<Tab> bottom = tabs("HOME", "SERIES_DISCOVER", "MY_LIST", "USER");
        assertSame(bottom, NavigationTabsFilter.filterBottomTabs(bottom));
        assertEquals("HOME,DISCOVER,MY_LIST,PROFILE", Settings.BOTTOM_NAVIGATION_OBSERVED_TABS.get());
        assertEquals(null, NavigationTabsFilter.filterTopTabs(null));
    }

    @Test public void noTopTabIsHeldOnAndAnEmptyFeedKeepsThemAll() {
        Settings.FEED_NAVIGATION_OBSERVED_TABS.save("HOT,SERIES");
        Settings.FEED_NAVIGATION.save(true);
        Settings.FEED_NAVIGATION_TABS.save("SERIES");
        assertEquals(List.of("Drama"), tags(NavigationTabsFilter.filterTopTabs(tabs("For You", "Drama"))));

        Settings.FEED_NAVIGATION_TABS.save("");
        List<Tab> both = tabs("For You", "Drama");
        assertSame("a home screen was left with no tab", both, NavigationTabsFilter.filterTopTabs(both));
    }

    @Test public void homeAndProfileStayWhateverIsUnticked() {
        Settings.BOTTOM_NAVIGATION_OBSERVED_TABS.save("HOME,DISCOVER,REWARDS,INBOX,PROFILE");
        Settings.BOTTOM_NAVIGATION.save(true);
        Settings.BOTTOM_NAVIGATION_TABS.save("DISCOVER");
        assertEquals(List.of("HOME", "SERIES_DISCOVER", "USER"), tags(NavigationTabsFilter.filterBottomTabs(
                tabs("HOME", "SERIES_DISCOVER", "INCENTIVE_COIN", "NOTIFICATION", "USER"))));
    }

    @Test public void aTabPineDramaAddsLaterStaysUnlessNewOnesAreBlocked() {
        Settings.FEED_NAVIGATION_OBSERVED_TABS.save("SERIES");
        Settings.FEED_NAVIGATION.save(true);
        Settings.FEED_NAVIGATION_TABS.save("SERIES");
        assertEquals(List.of("Drama", "topic_food"),
                tags(NavigationTabsFilter.filterTopTabs(tabs("Drama", "topic_food"))));
        assertEquals("SERIES,RAW:topic_food", Settings.FEED_NAVIGATION_TABS.get());

        Settings.FEED_NAVIGATION_BLOCK_NEW_TABS.save(true);
        assertEquals(List.of("Drama", "topic_food"),
                tags(NavigationTabsFilter.filterTopTabs(tabs("Drama", "topic_food", "topic_sports"))));
        assertEquals("a blocked tab was ticked", "SERIES,RAW:topic_food", Settings.FEED_NAVIGATION_TABS.get());
    }

    @Test public void theStripOfNamesGoesOnItsSwitchOrWithOneTabAndComesBack() {
        try (var owner = Robolectric.buildActivity(Activity.class).setup().visible()) {
            Activity activity = owner.get();
            Utils.setContext(activity);
            View strip = new View(activity);
            FrameLayout root = activity.findViewById(android.R.id.content);
            NavigationTabsFilter.onTabStrip(strip);
            root.addView(strip, new FrameLayout.LayoutParams(300, 40));
            idle();
            assertEquals(View.VISIBLE, strip.getVisibility());

            Settings.HIDE_FEED_TAB_STRIP.save(true);
            owner.windowFocusChanged(true);
            idle();
            assertEquals("the names stayed on the way back from the settings", View.GONE, strip.getVisibility());
            Settings.HIDE_FEED_TAB_STRIP.save(false);
            owner.windowFocusChanged(false).windowFocusChanged(true);
            idle();
            assertEquals("the names didn't come back", View.VISIBLE, strip.getVisibility());

            Settings.FEED_NAVIGATION_OBSERVED_TABS.save("HOT,SERIES");
            Settings.FEED_NAVIGATION.save(true);
            Settings.FEED_NAVIGATION_TABS.save("SERIES");
            NavigationTabsFilter.filterTopTabs(tabs("For You", "Drama"));
            idle();
            assertEquals("a lone tab kept its name", View.GONE, strip.getVisibility());
            Settings.FEED_NAVIGATION_TABS.save("SERIES,HOT");
            NavigationTabsFilter.filterTopTabs(tabs("For You", "Drama"));
            idle();
            assertEquals(View.VISIBLE, strip.getVisibility());

            // A strip PineDrama put away itself stays away.
            strip.setVisibility(View.GONE);
            NavigationTabsFilter.filterTopTabs(tabs("For You", "Drama"));
            idle();
            assertEquals(View.GONE, strip.getVisibility());
        }
    }

    private static void idle() {
        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }
}
