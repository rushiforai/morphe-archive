package io.github.sabopura.violatv.layout;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import android.os.Bundle;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.core.Switches;
import tv.twitch.android.shared.viewer.pub.FeedItem;

/** G3: each ticked part goes on its own, and nothing while off. */
public class HomeSectionsTest {
    private static final byte[] CONTINUE_WATCHING = ("{\"data\":{\"currentUser\":{\"id\":\"1\",\"viewedVideos\":{\"edges\":[{\"node\":{\"id\":\"v\"}}]}}},"
            + "\"extensions\":{\"operationName\":\"ContinueWatchingFeedVod\"}}").getBytes(StandardCharsets.UTF_8);

    @Before
    @After
    public void reset() {
        Switches.reset();
    }

    private static final int WATCHED = Features.CHECK_INTERFACE_HIDE_HOME_SECTIONS_WATCHED;
    private static final int EXTRAS = Features.CHECK_INTERFACE_HIDE_HOME_SECTIONS_EXTRAS;
    private static final int RECOMMENDED = Features.CHECK_INTERFACE_HIDE_HOME_SECTIONS_RECOMMENDED;

    /** Switches the feature on with the first parts ticked: "watched" the first, "extras" two, "followed_live" all three. */
    private static void hide(String what) {
        Switches.set(Features.INTERFACE_HIDE_HOME_SECTIONS, true);
        Switches.tick(WATCHED, true);
        Switches.tick(EXTRAS, !"watched".equals(what));
        Switches.tick(RECOMMENDED, "followed_live".equals(what));
    }

    @Test
    public void eachStepHidesMoreThanTheOneBefore() {
        List<String> items = Arrays.asList("a", "b");
        assertSame(items, HomeSections.resumeWatching(items));
        assertFalse(HomeSections.hides(1));
        hide("watched");
        assertTrue(HomeSections.resumeWatching(items).isEmpty());
        assertTrue(HomeSections.offline(items).isEmpty());
        assertFalse(HomeSections.hides(2));
        assertSame(items, HomeSections.recommended(items));
        assertFalse(HomeSections.hidesLiveTab());
        hide("extras");
        assertTrue(HomeSections.hides(2));
        assertSame(items, HomeSections.recommended(items));
        hide("followed_live");
        assertTrue(HomeSections.recommended(items).isEmpty());
        assertTrue(HomeSections.hidesLiveTab());
        assertTrue(HomeSections.offline(items).isEmpty());
    }

    @Test
    public void eachPartGoesWithoutTheOthers() {
        List<String> items = Arrays.asList("a");
        Switches.set(Features.INTERFACE_HIDE_HOME_SECTIONS, true);
        Switches.tick(WATCHED, false);
        Switches.tick(RECOMMENDED, true);
        assertTrue(HomeSections.recommended(items).isEmpty());
        assertTrue(HomeSections.hidesLiveTab());
        assertSame(items, HomeSections.resumeWatching(items));
        assertFalse(HomeSections.hides(2));
        Switches.tick(RECOMMENDED, false);
        Switches.tick(EXTRAS, true);
        assertTrue(HomeSections.hides(2));
        assertSame(items, HomeSections.offline(items));
        assertSame(items, HomeSections.recommended(items));
    }

    @Test
    public void theStoriesRowGoesFromTheSecondStep() {
        Bundle arguments = mock(Bundle.class);
        when(arguments.getBoolean(anyString())).thenReturn(true);
        assertTrue(HomeSections.flag(arguments, HomeSections.STORIES_FLAG));
        hide("watched");
        assertTrue(HomeSections.flag(arguments, HomeSections.STORIES_FLAG));
        hide("extras");
        assertFalse(HomeSections.flag(arguments, HomeSections.STORIES_FLAG));
        assertTrue(HomeSections.flag(arguments, "fromDeepLink"));
    }

    @Test
    public void recapCardsGoFromTheSecondStep() {
        Object recap = new Object();
        hide("watched");
        assertSame(recap, HomeSections.recap(recap));
        hide("extras");
        assertNull(HomeSections.recap(recap));
    }

    /** What the Live feed shows with the recaps shelf [front] of its [items], Twitch's join standing in for its own. */
    private static List<?> feed(Collection<?> front, List<?> items) {
        try (MockedStatic<HomeSections> sections = mockStatic(HomeSections.class, CALLS_REAL_METHODS)) {
            sections.when(() -> HomeSections.join(any(), any())).thenAnswer(call -> {
                ArrayList<Object> joined = new ArrayList<>((Collection<?>) call.getArgument(0));
                for (Object item : (Iterable<?>) call.getArgument(1)) joined.add(item);
                return joined;
            });
            return HomeSections.feedItems(front, items);
        }
    }

    @Test
    public void theRecapsShelfLeavesTheLiveFeed() {
        Object shelf = new FeedItem.StreamRecapsShelfItem(), card = new FeedItem.ContentItem();
        List<Object> items = Arrays.asList(card, card);
        assertEquals(Arrays.asList(shelf, card, card), feed(Arrays.asList(shelf), items));
        hide("extras");
        assertEquals(items, feed(Arrays.asList(shelf), items));
        // Something else in front of the feed stays.
        assertEquals(Arrays.asList(null, card, card, card), feed(Arrays.asList(null, card), items));
    }

    /** The items a channel page's shelf under [key] is drawn with. */
    private static List<?> drawn(String key, List<?> items) {
        List<List<?>> seen = new ArrayList<>();
        try (MockedStatic<HomeSections> sections = mockStatic(HomeSections.class, CALLS_REAL_METHODS)) {
            sections.when(() -> HomeSections.shelf(any(), anyString(), any(), any(), any(), anyInt()))
                    .thenAnswer(call -> seen.add(call.getArgument(2)));
            HomeSections.channelShelf(new Object(), key, items, null, null, 0);
        }
        return seen.get(0);
    }

    @Test
    public void aChannelPagesRecapsShelfIsDrawnEmpty() {
        List<String> recaps = Arrays.asList("r1", "r2");
        assertSame(recaps, drawn(HomeSections.RECAPS_SHELF_KEY, recaps));
        hide("extras");
        assertTrue(drawn(HomeSections.RECAPS_SHELF_KEY, recaps).isEmpty());
        assertSame(recaps, drawn("streamVideosShelfKey", recaps));
    }

    @Test
    public void reactNativeAnswersLoseWhatIsHidden() {
        assertSame(CONTINUE_WATCHING, HomeSections.response(CONTINUE_WATCHING));
        hide("watched");
        String changed = new String(HomeSections.response(CONTINUE_WATCHING), StandardCharsets.UTF_8);
        assertTrue(changed, changed.contains("\"edges\":[]"));
    }

    @Test
    public void theBridgesAreEmptyUntilPatched() {
        assertNull(HomeSections.join(new ArrayList<>(), new ArrayList<>()));
        HomeSections.shelf(null, "key", null, null, null, 0);
    }

    @Test
    public void aFailureLeavesTwitchsAnswers() {
        Bundle arguments = mock(Bundle.class);
        when(arguments.getBoolean(anyString())).thenReturn(true);
        Object recap = new Object(), shelf = new FeedItem.StreamRecapsShelfItem();
        List<?> recaps = Arrays.asList("r");
        try (MockedStatic<Settings> settings = mockStatic(Settings.class)) {
            settings.when(() -> Settings.enabled(Features.INTERFACE_HIDE_HOME_SECTIONS)).thenReturn(true);
            settings.when(() -> Settings.checked(org.mockito.ArgumentMatchers.anyInt())).thenThrow(new IllegalStateException("broken"));
            // Without self-repair each call fails on its own and answers as Twitch would.
            assertTrue(HomeSections.flag(arguments, HomeSections.STORIES_FLAG));
            assertSame(recaps, HomeSections.resumeWatching(recaps));
            assertSame(recaps, HomeSections.offline(recaps));
            assertSame(recaps, HomeSections.recommended(recaps));
            assertSame(recap, HomeSections.recap(recap));
            assertEquals(Arrays.asList(shelf, "x"), feed(Arrays.asList(shelf), Arrays.asList("x")));
            assertSame(recaps, drawn(HomeSections.RECAPS_SHELF_KEY, recaps));
            assertArrayEquals(CONTINUE_WATCHING, HomeSections.response(CONTINUE_WATCHING));
            assertFalse(Guard.failed(Features.INTERFACE_HIDE_HOME_SECTIONS));
            settings.when(() -> Settings.enabled(Features.CORE_SELF_REPAIR)).thenReturn(true);
            assertSame(recaps, HomeSections.resumeWatching(recaps));
        }
        assertTrue(Guard.failed(Features.INTERFACE_HIDE_HOME_SECTIONS));
    }
}
