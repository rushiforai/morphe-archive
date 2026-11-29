package io.github.sabopura.violatv.layout;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.os.Bundle;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.AbstractList;
import java.util.Arrays;
import java.util.List;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;
import kotlin.enums.EnumEntries;

/** G4: a channel page's tabs lose Clips while on, unless the page was opened for a clip. */
public class ClipsTest {
    /** A channel page's tabs, as Twitch's enum names them. */
    enum Tab { HOME, ABOUT, CLIPS, VIDEOS, SCHEDULE, CHAT }

    /** Kotlin's entries of the enum, as getEntries() gives them. */
    static final class Entries extends AbstractList<Tab> implements EnumEntries<Tab> {
        private final List<Tab> tabs;

        Entries(Tab... tabs) {
            this.tabs = Arrays.asList(tabs);
        }

        @Override
        public Tab get(int index) {
            return tabs.get(index);
        }

        @Override
        public int size() {
            return tabs.size();
        }
    }

    @Before
    @After
    public void reset() {
        Switches.reset();
    }

    @Test
    public void theClipsTabLeavesAChannelPage() {
        Entries all = new Entries(Tab.values());
        assertSame(all, Clips.channelTabs(all, null));
        assertFalse(Clips.hidesHomeTab());
        Switches.set(Features.INTERFACE_HIDE_CLIPS, true);
        assertTrue(Clips.hidesHomeTab());
        Object tabs = Clips.channelTabs(all, mock(Bundle.class));
        assertTrue(tabs instanceof EnumEntries);
        List<?> list = (List<?>) tabs;
        assertEquals(Arrays.asList(Tab.HOME, Tab.ABOUT, Tab.VIDEOS, Tab.SCHEDULE, Tab.CHAT), list);
        // The page asks whether it has a tab before asking where it is.
        assertFalse(list.contains(Tab.CLIPS));
        assertEquals(2, list.indexOf(Tab.VIDEOS));
        assertEquals(Arrays.asList(Tab.HOME, Tab.ABOUT, Tab.VIDEOS, Tab.SCHEDULE, Tab.CHAT).hashCode(), list.hashCode());
        assertEquals("[HOME, ABOUT, VIDEOS, SCHEDULE, CHAT]", list.toString());
        try {
            list.get(9);
            fail("a tab past the end");
        } catch (IndexOutOfBoundsException expected) {
            // What a list says, not a reflection error.
        }
    }

    @Test
    public void aPageOpenedForAClipKeepsItsTab() {
        Switches.set(Features.INTERFACE_HIDE_CLIPS, true);
        Entries all = new Entries(Tab.values());
        Bundle clip = mock(Bundle.class);
        when(clip.getString("clipId")).thenReturn("FunnyClip-abc");
        assertSame(all, Clips.channelTabs(all, clip));
        Bundle content = mock(Bundle.class);
        when(content.getString("contentType")).thenReturn("clips_content");
        assertSame(all, Clips.channelTabs(all, content));
        Bundle scope = mock(Bundle.class);
        when(scope.getString("profileScope")).thenReturn("clips");
        assertSame(all, Clips.channelTabs(all, scope));
        Bundle videos = mock(Bundle.class);
        when(videos.getString("profileScope")).thenReturn("videos");
        assertFalse(((List<?>) Clips.channelTabs(all, videos)).contains(Tab.CLIPS));
    }

    @Test
    public void tabsWithoutClipsStayAsTheyAre() {
        Switches.set(Features.INTERFACE_HIDE_CLIPS, true);
        Entries some = new Entries(Tab.HOME, Tab.CHAT);
        assertSame(some, Clips.channelTabs(some, null));
    }

    @Test
    public void aFailureKeepsTwitchsTabs() {
        Switches.set(Features.INTERFACE_HIDE_CLIPS, true);
        // A changed Twitch whose entries are not a list.
        Object changed = new Object();
        assertSame(changed, Clips.channelTabs(changed, null));
        assertTrue(Guard.failed(Features.INTERFACE_HIDE_CLIPS));
    }
}
