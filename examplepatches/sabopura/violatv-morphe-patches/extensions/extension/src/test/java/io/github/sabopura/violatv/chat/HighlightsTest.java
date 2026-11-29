package io.github.sabopura.violatv.chat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import android.view.View;

import java.util.Arrays;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/** E9: hype trains and gift highlights are dropped, leaderboards come with every board off, extension icons hide. */
public class HighlightsTest {
    /** Twitch's leaderboard settings, as the bridges see them. */
    static final class Board {
        final String board;
        final boolean on;
        final String period;

        Board(String board, boolean on, String period) {
            this.board = board;
            this.on = on;
            this.period = period;
        }
    }

    private final View root = mock(View.class);
    private final AtomicInteger casts = new AtomicInteger();

    @Before
    public void on() {
        Switches.reset();
        Switches.set(Features.CHAT_HIDE_HIGHLIGHTS, true);
    }

    @After
    public void reset() {
        Switches.reset();
    }

    private <T> T bridged(java.util.concurrent.Callable<T> work) throws Exception {
        try (MockedStatic<Highlights> highlights = mockStatic(Highlights.class, CALLS_REAL_METHODS)) {
            highlights.when(() -> Highlights.modelOf(any())).thenAnswer(call -> {
                Object event = call.getArgument(0);
                if (!(event instanceof String[])) throw new ClassCastException("not an added highlight");
                return ((String[]) event).length == 0 ? null : event;
            });
            highlights.when(() -> Highlights.kindOf(any())).thenAnswer(call -> ((String[]) call.getArgument(0))[0]);
            highlights.when(() -> Highlights.idOf(any())).thenAnswer(call -> {
                if ("broken".equals(call.getArgument(0))) throw new IllegalStateException("a newer Twitch");
                return call.getArgument(0);
            });
            highlights.when(() -> Highlights.boardOf(any())).thenAnswer(call -> {
                casts.incrementAndGet();
                Object made = call.getArgument(0);
                if (!(made instanceof Board)) throw new ClassCastException("not the settings");
                return ((Board) made).board;
            });
            highlights.when(() -> Highlights.periodOf(any())).thenAnswer(call -> ((Board) call.getArgument(0)).period);
            highlights.when(() -> Highlights.settings(any(), anyBoolean(), anyBoolean(), anyBoolean(), any()))
                    .thenAnswer(call -> new Board(call.getArgument(0), call.<Boolean>getArgument(1) || call.<Boolean>getArgument(2), call.getArgument(4)));
            highlights.when(() -> Highlights.rootOf("icons")).thenReturn(root);
            return work.call();
        }
    }

    @Test
    public void hypeTrainsAndGiftsAreDroppedOthersStay() throws Exception {
        assertTrue(bridged(() -> Highlights.add(new String[] {"hype_train"})));
        assertTrue(bridged(() -> Highlights.add(new String[] {"gift_sub"})));
        assertFalse(bridged(() -> Highlights.add(new String[] {"polls"})));
        assertFalse(bridged(() -> Highlights.add(new String[0])));
        assertFalse(bridged(() -> Highlights.add("removed")));
        Switches.set(Features.CHAT_HIDE_HIGHLIGHTS, false);
        assertFalse(bridged(() -> Highlights.add(new String[] {"hype_train"})));
    }

    @Test
    public void leaderboardsComeWithEveryBoardOff() throws Exception {
        Board twitchs = new Board("weekly", true, "week");
        Board ours = (Board) bridged(() -> Highlights.leaderboard(twitchs));
        assertFalse(ours.on);
        assertEquals("week", ours.period);
        // Other things the lambda makes pass, and their class is cast once.
        assertSame("other", bridged(() -> Highlights.leaderboard("other")));
        assertSame("another", bridged(() -> Highlights.leaderboard("another")));
        assertEquals(2, casts.get());
        assertNull(bridged(() -> Highlights.leaderboard(null)));
        Switches.set(Features.CHAT_HIDE_HIGHLIGHTS, false);
        assertSame(twitchs, bridged(() -> Highlights.leaderboard(twitchs)));
    }

    @Test
    public void extensionIconsHide() throws Exception {
        assertTrue(bridged(() -> Highlights.extensions("icons")));
        verify(root).setVisibility(View.GONE);
        assertTrue(bridged(() -> Highlights.extensions("no view")));
        Switches.set(Features.CHAT_HIDE_HIGHLIGHTS, false);
        assertFalse(bridged(() -> Highlights.extensions("icons")));
        verify(root, times(1)).setVisibility(View.GONE);
    }

    @Test
    public void aFailureLetsTwitchShowThem() throws Exception {
        assertFalse(bridged(() -> Highlights.add(new String[] {"broken"})));
        assertTrue(Guard.failed(Features.CHAT_HIDE_HIGHLIGHTS));
        Switches.reset();
        Switches.set(Features.CHAT_HIDE_HIGHLIGHTS, true);
        try (MockedStatic<Highlights> highlights = mockStatic(Highlights.class, CALLS_REAL_METHODS)) {
            highlights.when(() -> Highlights.boardOf(any())).thenThrow(new IllegalStateException("a newer Twitch"));
            highlights.when(() -> Highlights.rootOf(any())).thenThrow(new IllegalStateException("a newer Twitch"));
            assertSame("made", Highlights.leaderboard("made"));
            Switches.reset();
            Switches.set(Features.CHAT_HIDE_HIGHLIGHTS, true);
            assertFalse(Highlights.extensions("icons"));
        }
        assertTrue(Guard.failed(Features.CHAT_HIDE_HIGHLIGHTS));
        for (Object bridge : Arrays.asList(Highlights.modelOf(1), Highlights.kindOf(1), Highlights.idOf(1), Highlights.boardOf(1),
                Highlights.periodOf(1), Highlights.settings(1, false, false, false, 1), Highlights.rootOf(1))) {
            assertNull(bridge);
        }
    }
}
