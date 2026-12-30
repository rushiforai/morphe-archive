package app.morphe.extension.newx.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ExploreTabFilterTest {
    private static final class FakeUrpTab {
        final String title;
        final String scribe;

        FakeUrpTab(String title, String scribe) {
            this.title = title;
            this.scribe = scribe;
        }
    }

    private static final ExploreTabFilter.ExploreTabInspector<FakeUrpTab> EXPLORE_INSPECTOR =
            new ExploreTabFilter.ExploreTabInspector<FakeUrpTab>() {
                @Override
                public String titleOf(FakeUrpTab tab) {
                    return tab.title;
                }

                @Override
                public String scribeConfigOf(FakeUrpTab tab) {
                    return tab.scribe;
                }
            };

    @Test
    public void filtersSelectedExploreTabsByScribeSectionAndTitle() {
        List<FakeUrpTab> tabs = Arrays.asList(
                new FakeUrpTab("For You", "ScribeConfig(page=explore, section=for_you)"),
                new FakeUrpTab("トレンド", "ScribeConfig(page=explore, section=trending)"),
                new FakeUrpTab("News", "ScribeConfig(page=explore, section=news)"),
                new FakeUrpTab("Sports", "ScribeConfig(page=explore, section=sports)"),
                new FakeUrpTab("Entertainment", "ScribeConfig(page=explore, section=entertainment)")
        );
        Set<String> hidden = new HashSet<>(Arrays.asList("trending", "sports"));

        List<FakeUrpTab> filtered = ExploreTabFilter.filterExploreList(tabs, hidden, EXPLORE_INSPECTOR);
        assertEquals(3, filtered.size());
        assertEquals("For You", filtered.get(0).title);
        assertEquals("News", filtered.get(1).title);
        assertEquals("Entertainment", filtered.get(2).title);
    }

    @Test
    public void keepsAllExploreTabsWhenHidingAllWouldLeaveListEmpty() {
        List<FakeUrpTab> tabs = Arrays.asList(
                new FakeUrpTab("For You", "ScribeConfig(page=explore, section=for_you)"),
                new FakeUrpTab("Trending", "ScribeConfig(page=explore, section=trending)")
        );
        Set<String> hideAll = new HashSet<>(Arrays.asList("for_you", "trending"));

        List<FakeUrpTab> filtered = ExploreTabFilter.filterExploreList(tabs, hideAll, EXPLORE_INSPECTOR);
        assertSame(tabs, filtered);
        assertEquals(2, filtered.size());
    }

    @Test
    public void leavesNonExploreUrpScreensUntouched() {
        List<FakeUrpTab> relationshipTabs = Arrays.asList(
                new FakeUrpTab("Verified Followers", "ScribeConfig(page=followers, section=verified)"),
                new FakeUrpTab("Followers", "ScribeConfig(page=followers, section=all)"),
                new FakeUrpTab("Following", "ScribeConfig(page=following, section=all)")
        );
        Set<String> hidden = new HashSet<>(Arrays.asList("for_you", "trending", "news"));

        List<FakeUrpTab> filtered = ExploreTabFilter.filterExploreList(
                relationshipTabs,
                hidden,
                EXPLORE_INSPECTOR
        );
        assertSame(relationshipTabs, filtered);
    }

    private enum FakeSearchType {
        Top,
        Latest,
        People,
        Media,
        Lists
    }

    private static final class FakeSearchTab {
        final FakeSearchType type;

        FakeSearchTab(FakeSearchType type) {
            this.type = type;
        }
    }

    @Test
    public void filtersNotificationTabsAndPreservesAtLeastOneTab() {
        List<String> tabs = Arrays.asList("All", "Verified", "Mentions");
        Set<String> hideVerified = Collections.singleton("Verified");

        List<String> filtered = ExploreTabFilter.filterNotificationList(
                tabs,
                hideVerified,
                tab -> tab
        );
        assertEquals(Arrays.asList("All", "Mentions"), filtered);

        Set<String> hideAll = new HashSet<>(Arrays.asList("All", "Verified", "Mentions", "Priority"));
        List<String> fallback = ExploreTabFilter.filterNotificationList(
                tabs,
                hideAll,
                tab -> tab
        );
        assertSame(tabs, fallback);
        assertEquals(3, fallback.size());
    }

    @Test
    public void filtersSearchTabsCaseInsensitivelyAndPreservesRuntimeArrayType() {
        FakeSearchTab[] tabs = new FakeSearchTab[] {
                new FakeSearchTab(FakeSearchType.Top),
                new FakeSearchTab(FakeSearchType.Latest),
                new FakeSearchTab(FakeSearchType.People),
                new FakeSearchTab(FakeSearchType.Media),
                new FakeSearchTab(FakeSearchType.Lists)
        };
        Set<String> hidden = new HashSet<>(Arrays.asList("top", "MEDIA"));

        Object[] filtered = ExploreTabFilter.filterSearchTabArray(
                tabs,
                hidden,
                tab -> ((FakeSearchTab) tab).type.name()
        );
        assertTrue(filtered instanceof FakeSearchTab[]);
        assertEquals(3, filtered.length);
        assertEquals(FakeSearchType.Latest, ((FakeSearchTab) filtered[0]).type);
        assertEquals(FakeSearchType.People, ((FakeSearchTab) filtered[1]).type);
        assertEquals(FakeSearchType.Lists, ((FakeSearchTab) filtered[2]).type);
    }

    @Test
    public void keepsAllSearchTabsWhenHidingAllWouldLeaveListEmpty() {
        FakeSearchTab[] tabs = new FakeSearchTab[] {
                new FakeSearchTab(FakeSearchType.Top),
                new FakeSearchTab(FakeSearchType.Latest),
                new FakeSearchTab(FakeSearchType.People),
                new FakeSearchTab(FakeSearchType.Media),
                new FakeSearchTab(FakeSearchType.Lists)
        };
        Set<String> hideAll = new HashSet<>(Arrays.asList("Top", "latest", "PEOPLE", "Media", "lists"));

        Object[] filtered = ExploreTabFilter.filterSearchTabArray(
                tabs,
                hideAll,
                tab -> ((FakeSearchTab) tab).type.name()
        );
        assertSame(tabs, filtered);
        assertEquals(5, filtered.length);
    }

    @Test
    public void resolvesInitialSearchTabWhenTopIsHidden() {
        List<FakeSearchTab> visibleTabs = Arrays.asList(
                new FakeSearchTab(FakeSearchType.Latest),
                new FakeSearchTab(FakeSearchType.People),
                new FakeSearchTab(FakeSearchType.Media)
        );

        assertSame(
                FakeSearchType.Latest,
                ExploreTabFilter.resolveInitialSearchTab(
                        FakeSearchType.Top,
                        visibleTabs,
                        tab -> tab.type
                )
        );
        assertSame(
                FakeSearchType.Media,
                ExploreTabFilter.resolveInitialSearchTab(
                        FakeSearchType.Media,
                        visibleTabs,
                        tab -> tab.type
                )
        );
        assertSame(
                FakeSearchType.Latest,
                ExploreTabFilter.resolveInitialSearchTab(
                        null,
                        visibleTabs,
                        tab -> tab.type
                )
        );
        assertSame(
                FakeSearchType.Top,
                ExploreTabFilter.resolveInitialSearchTab(
                        FakeSearchType.Top,
                        Collections.<FakeSearchTab>emptyList(),
                        tab -> tab.type
                )
        );
    }

    @Test
    public void canonicalSearchTabIdNormalizesKnownTabs() {
        assertEquals("Top", ExploreTabFilter.canonicalSearchTabId("top"));
        assertEquals("Latest", ExploreTabFilter.canonicalSearchTabId("  LATEST "));
        assertEquals("People", ExploreTabFilter.canonicalSearchTabId("People"));
        assertEquals("Media", ExploreTabFilter.canonicalSearchTabId("media"));
        assertEquals("Lists", ExploreTabFilter.canonicalSearchTabId("LISTS"));
        assertNull(ExploreTabFilter.canonicalSearchTabId("   "));
        assertNull(ExploreTabFilter.canonicalSearchTabId(null));
    }
}
