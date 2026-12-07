package io.github.sabopura.violatv.layout;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockStatic;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import java.lang.reflect.Field;
import java.util.AbstractList;
import java.util.Arrays;
import java.util.List;

import io.github.sabopura.violatv.core.Applied;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;
import tv.twitch.android.models.feed.DiscoveryFeedPage.FeedLocationPage;
import tv.twitch.android.models.feed.DiscoveryFeedPage.FollowingPage;
import tv.twitch.android.models.feed.FeedLocation;

/** Home's shared hooks: the tabs the features hide leave Home's list, and Home still opens on a page it has. */
public class HomeTabsTest {
    private final Object following = new FollowingPage();
    private final Object live = new FeedLocationPage(new FeedLocation.Live());
    private final Object clips = new FeedLocationPage(new FeedLocation.Clips());
    private final Object signedIn = new Object(), signedOut = new Object();
    private MockedStatic<Applied> ledger;
    private MockedStatic<HomeTabs> tabs;

    @Before
    public void setUp() throws ReflectiveOperationException {
        Switches.reset();
        forget();
        ledger = mockStatic(Applied.class);
        ledger.when(Applied::json).thenReturn(
                "{\"twitch\":\"32.2.0\",\"applied\":{\"interface.hide_home_sections\":[],\"interface.hide_clips\":[]},\"skipped\":{}}");
        // The bridge to FeedLocationPage.getFeedLocation(), which the patch fills in Twitch.
        tabs = mockStatic(HomeTabs.class, CALLS_REAL_METHODS);
        tabs.when(() -> HomeTabs.locationOf(any())).thenAnswer(call -> ((FeedLocationPage) call.getArgument(0)).getFeedLocation());
        HomeTabs.opening(following);
    }

    @After
    public void tearDown() throws ReflectiveOperationException {
        tabs.close();
        ledger.close();
        forget();
        Switches.reset();
    }

    /** The ledger is read once per process; each test reads its own. */
    private static void forget() throws ReflectiveOperationException {
        Field patched = HomeTabs.class.getDeclaredField("patched");
        patched.setAccessible(true);
        patched.set(null, null);
    }

    private List<Object> signedInTabs() {
        return Arrays.asList(following, live, clips);
    }

    private static void hideLive() {
        Switches.set(Features.INTERFACE_HIDE_HOME_SECTIONS, true);
        Switches.tick(Features.CHECK_INTERFACE_HIDE_HOME_SECTIONS_RECOMMENDED, true);
    }

    @Test
    public void withNothingHiddenHomeKeepsTwitchsList() {
        List<Object> made = signedInTabs();
        assertSame(made, HomeTabs.pages(signedIn, made));
        assertEquals(1, HomeTabs.firstPage(signedIn, 1));
        // The other parts of Hide parts of Home keep the Live tab.
        Switches.set(Features.INTERFACE_HIDE_HOME_SECTIONS, true);
        Switches.tick(Features.CHECK_INTERFACE_HIDE_HOME_SECTIONS_EXTRAS, true);
        assertSame(made, HomeTabs.pages(signedIn, made));
    }

    @Test
    public void hidingLiveFallsBackToTheFirstPage() {
        hideLive();
        assertEquals(Arrays.asList(following, clips), HomeTabs.pages(signedIn, signedInTabs()));
        // Twitch's fallback is Live (place 1); it is gone, so Home opens on Following.
        assertEquals(0, HomeTabs.firstPage(signedIn, 1));
        assertEquals(1, HomeTabs.firstPage(signedIn, 2));
    }

    @Test
    public void hidingClipsKeepsTheFallbackOnLive() {
        Switches.set(Features.INTERFACE_HIDE_CLIPS, true);
        assertEquals(Arrays.asList(following, live), HomeTabs.pages(signedIn, signedInTabs()));
        assertEquals(1, HomeTabs.firstPage(signedIn, 1));
        hideLive();
        assertEquals(Arrays.asList(following), HomeTabs.pages(signedIn, signedInTabs()));
        assertEquals(0, HomeTabs.firstPage(signedIn, 1));
    }

    @Test
    public void signedOutHomeKeepsAPage() {
        // Q3-3: signed out, Home has only Live and Clips; with both hidden, Live stays and Clips still goes.
        hideLive();
        Switches.set(Features.INTERFACE_HIDE_CLIPS, true);
        List<Object> made = Arrays.asList(live, clips);
        assertEquals(Arrays.asList(live), HomeTabs.pages(signedOut, made));
        assertEquals(0, HomeTabs.firstPage(signedOut, 0));
        assertEquals(0, HomeTabs.firstPage(signedOut, 1));
        // Opened on Clips, Clips stays and Live goes, as signed in.
        HomeTabs.opening(clips);
        assertEquals(Arrays.asList(clips), HomeTabs.pages(signedOut, made));
        // Home without Live, all hidden: Twitch's list stays.
        HomeTabs.opening(following);
        List<Object> clipsOnly = Arrays.asList(clips);
        assertSame(clipsOnly, HomeTabs.pages(signedOut, clipsOnly));
    }

    @Test
    public void homeOpenedOnClipsKeepsClips() {
        Switches.set(Features.INTERFACE_HIDE_CLIPS, true);
        assertSame(clips, HomeTabs.opening(clips));
        assertEquals(signedInTabs(), HomeTabs.pages(signedIn, signedInTabs()));
        // A clip category opens on the Clips tab too.
        HomeTabs.opening(new FeedLocationPage(new FeedLocation.ClipsCategory()));
        assertEquals(signedInTabs(), HomeTabs.pages(signedIn, signedInTabs()));
        // Live is where Home opens when nothing is asked for, so it keeps nothing.
        hideLive();
        HomeTabs.opening(live);
        assertEquals(Arrays.asList(following), HomeTabs.pages(signedIn, signedInTabs()));
    }

    @Test
    public void theFallbackOfAnotherListOrOutOfRangeStays() {
        hideLive();
        HomeTabs.pages(signedIn, signedInTabs());
        assertEquals(1, HomeTabs.firstPage(signedOut, 1));
        assertEquals(5, HomeTabs.firstPage(signedIn, 5));
        assertEquals(-1, HomeTabs.firstPage(signedIn, -1));
    }

    @Test
    public void featuresThePatchLeftOutHideNothing() throws ReflectiveOperationException {
        ledger.when(Applied::json).thenReturn("{\"twitch\":\"32.2.0\",\"applied\":{},\"skipped\":{}}");
        forget();
        hideLive();
        Switches.set(Features.INTERFACE_HIDE_CLIPS, true);
        List<Object> made = signedInTabs();
        assertSame(made, HomeTabs.pages(signedIn, made));
    }

    @Test
    public void pagesAreToldApartByTheirLocation() {
        assertEquals(HomeTabs.Kind.OTHER, HomeTabs.kind(null));
        assertEquals(HomeTabs.Kind.OTHER, HomeTabs.kind(following));
        assertEquals(HomeTabs.Kind.OTHER, HomeTabs.kind(new FeedLocationPage(null)));
        assertEquals(HomeTabs.Kind.OTHER, HomeTabs.kind(new FeedLocationPage(new FeedLocation.Esports())));
        assertEquals(HomeTabs.Kind.LIVE, HomeTabs.kind(new FeedLocationPage(new FeedLocation.LiveCategory())));
        assertEquals(HomeTabs.Kind.LIVE, HomeTabs.kind(new FeedLocationPage(new FeedLocation.LiveCollection())));
        assertEquals(HomeTabs.Kind.CLIPS, HomeTabs.kind(clips));
    }

    @Test
    public void aFailureLeavesTwitchsAnswers() {
        Switches.set(Features.CORE_SELF_REPAIR, false);
        tabs.when(() -> HomeTabs.locationOf(any())).thenThrow(new IllegalStateException("changed"));
        assertSame(live, HomeTabs.opening(live));
        List<Object> made = signedInTabs();
        hideLive();
        assertSame(made, HomeTabs.pages(signedIn, made));
        // A list that breaks while the fallback is looked up.
        tabs.when(() -> HomeTabs.locationOf(any())).thenAnswer(call -> ((FeedLocationPage) call.getArgument(0)).getFeedLocation());
        List<Object> broken = new AbstractList<Object>() {
            @Override
            public Object get(int index) {
                throw new IllegalStateException("gone");
            }

            @Override
            public int size() {
                return 1;
            }
        };
        HomeTabs.pages(signedIn, Arrays.asList(following, live));
        setField("lastMade", broken);
        assertEquals(0, HomeTabs.firstPage(signedIn, 0));
        assertFalse(Guard.failed(Features.CORE_HOME_TABS));
        Switches.set(Features.CORE_SELF_REPAIR, true);
        assertNull(HomeTabs.pages(signedIn, null));
        assertTrue(Guard.failed(Features.CORE_HOME_TABS));
    }

    @Test
    public void theBridgeIsEmptyUntilPatched() {
        tabs.close();
        assertNull(HomeTabs.locationOf(live));
        tabs = mockStatic(HomeTabs.class, CALLS_REAL_METHODS);
    }

    private static void setField(String name, Object value) {
        try {
            Field field = HomeTabs.class.getDeclaredField(name);
            field.setAccessible(true);
            field.set(null, value);
        } catch (ReflectiveOperationException missing) {
            throw new AssertionError(missing);
        }
    }
}
