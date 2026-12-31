package io.github.sabopura.violatv.chat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.app.Activity;
import android.app.Application;
import android.content.res.Resources;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

import java.util.Arrays;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/**
 * E9: hype trains and gift highlights are dropped, the leaderboards and the extensions' icons hide by their views' names;
 * while ticked, pinned messages and shared chat notices are dropped too.
 */
public class HighlightsTest {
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
            return work.call();
        }
    }

    @Test
    public void hypeTrainsAndGiftsAreDroppedOthersStay() throws Exception {
        assertTrue(bridged(() -> Highlights.add(new String[] {"hype_train"})));
        assertTrue(bridged(() -> Highlights.add(new String[] {"gift_sub"})));
        // SUBtember's offers (Q2, 2026-11-30: they showed with the switch on).
        assertTrue(bridged(() -> Highlights.add(new String[] {"subtember"})));
        assertFalse(bridged(() -> Highlights.add(new String[] {"polls"})));
        assertFalse(bridged(() -> Highlights.add(new String[0])));
        assertFalse(bridged(() -> Highlights.add("removed")));
        Switches.set(Features.CHAT_HIDE_HIGHLIGHTS, false);
        assertFalse(bridged(() -> Highlights.add(new String[] {"hype_train"})));
    }

    @Test
    public void pinnedMessagesAndSharedChatNoticesGoWhileTicked() throws Exception {
        assertFalse(bridged(() -> Highlights.add(new String[] {Highlights.PINNED})));
        assertFalse(bridged(() -> Highlights.add(new String[] {Highlights.SHARED_CHAT})));
        Switches.tick(Features.CHECK_CHAT_HIDE_HIGHLIGHTS_PINNED, true);
        assertTrue(bridged(() -> Highlights.add(new String[] {Highlights.PINNED})));
        assertFalse(bridged(() -> Highlights.add(new String[] {Highlights.SHARED_CHAT})));
        Switches.tick(Features.CHECK_CHAT_HIDE_HIGHLIGHTS_SHARED_CHAT, true);
        assertTrue(bridged(() -> Highlights.add(new String[] {Highlights.SHARED_CHAT})));
        assertFalse(bridged(() -> Highlights.add(new String[] {"polls"})));
        Switches.set(Features.CHAT_HIDE_HIGHLIGHTS, false);
        assertFalse(bridged(() -> Highlights.add(new String[] {Highlights.PINNED})));
    }

    /** A view of [name] whose visibility is what was last set, starting at [visibility]. */
    private static View view(Class<? extends View> type, String name, int visibility) {
        View view = mock(type);
        when(view.getId()).thenReturn(name.hashCode());
        int[] now = {visibility};
        when(view.getVisibility()).thenAnswer(call -> now[0]);
        doAnswer(call -> {
            now[0] = call.getArgument(0);
            return null;
        }).when(view).setVisibility(anyInt());
        return view;
    }

    /** The chat's header as Twitch 32.2.0 lays it out: the extensions' icons and the leaderboards, side by side. */
    private View[] header(Activity activity) {
        Resources resources = mock(Resources.class);
        when(activity.getResources()).thenReturn(resources);
        when(resources.getIdentifier(anyString(), eq("id"), any())).thenAnswer(call -> call.<String>getArgument(0).hashCode());
        View icons = view(ViewGroup.class, "leaderboards_extensions_container", View.VISIBLE);
        View boards = view(ViewGroup.class, "leaderboards_container", View.VISIBLE);
        ViewGroup decor = (ViewGroup) view(ViewGroup.class, "leaderboards_with_extension_header", View.VISIBLE);
        when(decor.getChildCount()).thenReturn(2);
        when(decor.getChildAt(0)).thenReturn(icons);
        when(decor.getChildAt(1)).thenReturn(boards);
        return new View[] {decor, icons, boards};
    }

    /**
     * Without the strip above the chat (landscape, or a channel without leaderboards) Twitch draws the extensions'
     * icons in the chat header's own container, and in landscape a button that opens the leaderboards: they hide and
     * come back too (the review of Q16: the hooks that were taken out had kept them away).
     */
    @Test
    public void theHeadersOwnIconsAndTheLeaderboardsButtonHideAndComeBackToo() {
        Activity activity = mock(Activity.class);
        Resources resources = mock(Resources.class);
        when(activity.getResources()).thenReturn(resources);
        when(resources.getIdentifier(anyString(), eq("id"), any())).thenAnswer(call -> call.<String>getArgument(0).hashCode());
        View icons = view(ViewGroup.class, "extension_button_container", View.VISIBLE);
        View button = view(View.class, "leaderboards_icon", View.VISIBLE);
        ViewGroup header = (ViewGroup) view(ViewGroup.class, "chat_header", View.VISIBLE);
        when(header.getChildCount()).thenReturn(2);
        when(header.getChildAt(0)).thenReturn(icons);
        when(header.getChildAt(1)).thenReturn(button);
        Highlights.hide(activity, header);
        assertEquals(View.GONE, icons.getVisibility());
        assertEquals(View.GONE, button.getVisibility());
        assertEquals(View.VISIBLE, header.getVisibility());
        Switches.set(Features.CHAT_HIDE_HIGHLIGHTS, false);
        Highlights.hide(activity, header);
        assertEquals(View.VISIBLE, icons.getVisibility());
        assertEquals(View.VISIBLE, button.getVisibility());
    }

    /**
     * The leaderboards and the extensions' icons hide on the open stream, and come back on it once the switch is off
     * (Q16, 2026-12-03: the leaderboards came with every board off, which Twitch reads once a stream, so they stayed
     * hidden until the next stream; Q6-R2-39: the icons stayed gone until the screen was made again).
     */
    @Test
    public void theLeaderboardsAndTheExtensionsIconsComeBackOnTheSameStream() {
        Activity activity = mock(Activity.class);
        View[] header = header(activity);
        Highlights.hide(activity, header[0]);
        assertEquals(View.GONE, header[1].getVisibility());
        assertEquals(View.GONE, header[2].getVisibility());
        assertEquals(View.VISIBLE, header[0].getVisibility());
        Switches.set(Features.CHAT_HIDE_HIGHLIGHTS, false);
        Highlights.hide(activity, header[0]);
        assertEquals(View.VISIBLE, header[1].getVisibility());
        assertEquals(View.VISIBLE, header[2].getVisibility());
        Highlights.start(mock(Application.class));
    }

    @Test
    public void reactGiftOffersAndRankingsHideWithoutTakingDownTheRestOfTheCarousel() {
        Activity activity = mock(Activity.class);
        ViewGroup carousel = (ViewGroup) header(activity)[0];
        int tag = "react_test_id".hashCode();
        View offer = view(ViewGroup.class, "0x22E", View.VISIBLE);
        View ranking = view(ViewGroup.class, "0x244", View.VISIBLE);
        View notice = view(ViewGroup.class, "0x24A", View.VISIBLE);
        View offscreen = view(ViewGroup.class, "0x250", View.GONE);
        when(carousel.getTag(tag)).thenReturn("chat-top-banner-carousel-scroller");
        when(offer.getTag(tag)).thenReturn("channel-leaderboard-strip-pressable");
        when(ranking.getTag(tag)).thenReturn("channel-leaderboard-strip-pressable");
        when(notice.getTag(tag)).thenReturn("highlight-pinned-chat");
        when(offscreen.getTag(tag)).thenReturn("channel-leaderboard-strip-pressable");
        when(carousel.getChildCount()).thenReturn(4);
        when(carousel.getChildAt(0)).thenReturn(offer);
        when(carousel.getChildAt(1)).thenReturn(ranking);
        when(carousel.getChildAt(2)).thenReturn(notice);
        when(carousel.getChildAt(3)).thenReturn(offscreen);

        Highlights.hide(activity, carousel);
        assertEquals(View.GONE, offer.getVisibility());
        assertEquals(View.GONE, ranking.getVisibility());
        assertEquals(View.VISIBLE, carousel.getVisibility());
        assertEquals(View.VISIBLE, notice.getVisibility());
        Switches.set(Features.CHAT_HIDE_HIGHLIGHTS, false);
        Highlights.hide(activity, carousel);
        assertEquals(View.VISIBLE, offer.getVisibility());
        assertEquals(View.VISIBLE, ranking.getVisibility());
        assertEquals(View.GONE, offscreen.getVisibility());
    }

    @Test
    public void lateRankingsAndTheirUpdatesHideUntilTheSwitchIsOff() {
        Activity activity = mock(Activity.class);
        ViewGroup decor = (ViewGroup) header(activity)[0];
        ViewTreeObserver observer = mock(ViewTreeObserver.class);
        when(decor.isAttachedToWindow()).thenReturn(true);
        when(decor.getViewTreeObserver()).thenReturn(observer);
        when(observer.isAlive()).thenReturn(true);
        Highlights.hide(activity, decor);
        Highlights.hide(activity, decor);
        ArgumentCaptor<ViewTreeObserver.OnPreDrawListener> listener = ArgumentCaptor.forClass(ViewTreeObserver.OnPreDrawListener.class);
        verify(observer).addOnPreDrawListener(listener.capture());
        ViewTreeObserver.OnPreDrawListener draw = listener.getValue();
        assertTrue(draw.onPreDraw());
        assertTrue(draw.onPreDraw());
        // The tag without "-scroller" is on an empty sibling, not an ancestor of the pages.
        String id = "chat-top-banner-carousel-scroller";
        verify(decor).findViewWithTag(id);

        ViewGroup carousel = (ViewGroup) view(ViewGroup.class, "strip", View.VISIBLE);
        when(carousel.isAttachedToWindow()).thenReturn(true);
        when(carousel.getTag()).thenReturn(id);
        View page = view(ViewGroup.class, "rank", View.VISIBLE);
        when(page.getTag("react_test_id".hashCode())).thenReturn("channel-leaderboard-strip-pressable");
        when(carousel.getChildCount()).thenReturn(1);
        when(carousel.getChildAt(0)).thenReturn(page);
        when(decor.findViewWithTag(id)).thenReturn(carousel);
        when(decor.getDrawingTime()).thenReturn(1_000L);
        assertTrue(draw.onPreDraw());
        assertEquals(View.GONE, page.getVisibility());
        page.setVisibility(View.VISIBLE);
        assertTrue(draw.onPreDraw());
        assertEquals(View.GONE, page.getVisibility());
        verify(decor, times(2)).findViewWithTag(id);

        when(carousel.isAttachedToWindow()).thenReturn(false);
        page.setVisibility(View.VISIBLE);
        when(decor.findViewWithTag(id)).thenReturn(null);
        when(decor.getDrawingTime()).thenReturn(2_000L);
        assertTrue(draw.onPreDraw());
        assertEquals(View.VISIBLE, page.getVisibility());
        when(carousel.isAttachedToWindow()).thenReturn(true);
        when(decor.findViewWithTag(id)).thenReturn(carousel);
        when(decor.getDrawingTime()).thenReturn(3_000L);
        assertTrue(draw.onPreDraw());
        assertEquals(View.GONE, page.getVisibility());
        Switches.set(Features.CHAT_HIDE_HIGHLIGHTS, false);
        Highlights.hide(activity, decor);
        verify(observer).removeOnPreDrawListener(draw);
        assertEquals(View.VISIBLE, page.getVisibility());
        assertTrue(draw.onPreDraw());
        assertEquals(View.VISIBLE, page.getVisibility());
    }

    @Test
    public void aFailedCarouselLookupRestoresWhatWeHidAndLetsTheFrameDraw() {
        Activity activity = mock(Activity.class);
        View[] header = header(activity);
        View decor = header[0];
        ViewTreeObserver observer = mock(ViewTreeObserver.class);
        when(decor.isAttachedToWindow()).thenReturn(true);
        when(decor.getViewTreeObserver()).thenReturn(observer);
        when(observer.isAlive()).thenReturn(true);
        Highlights.hide(activity, decor);
        assertEquals(View.GONE, header[1].getVisibility());
        when(decor.findViewWithTag("chat-top-banner-carousel-scroller")).thenThrow(new IllegalStateException());
        ArgumentCaptor<ViewTreeObserver.OnPreDrawListener> listener = ArgumentCaptor.forClass(ViewTreeObserver.OnPreDrawListener.class);
        verify(observer).addOnPreDrawListener(listener.capture());
        assertTrue(listener.getValue().onPreDraw());
        assertTrue(Guard.failed(Features.CHAT_HIDE_HIGHLIGHTS));
        assertEquals(View.VISIBLE, header[1].getVisibility());
    }

    @Test
    public void aFailedLookPutsThemBack() {
        Activity activity = mock(Activity.class);
        View[] header = header(activity);
        Highlights.hide(activity, header[0]);
        assertEquals(View.GONE, header[2].getVisibility());
        when(((ViewGroup) header[0]).getChildCount()).thenThrow(new IllegalStateException("gone"));
        Highlights.hide(activity, header[0]);
        assertTrue(Guard.failed(Features.CHAT_HIDE_HIGHLIGHTS));
        assertEquals(View.VISIBLE, header[1].getVisibility());
        assertEquals(View.VISIBLE, header[2].getVisibility());
    }

    @Test
    public void aFailureLetsTwitchShowThem() throws Exception {
        assertFalse(bridged(() -> Highlights.add(new String[] {"broken"})));
        assertTrue(Guard.failed(Features.CHAT_HIDE_HIGHLIGHTS));
        Switches.reset();
        Switches.set(Features.CHAT_HIDE_HIGHLIGHTS, true);
        for (Object bridge : Arrays.asList(Highlights.modelOf(1), Highlights.kindOf(1), Highlights.idOf(1))) {
            assertNull(bridge);
        }
    }
}
