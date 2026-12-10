package io.github.sabopura.violatv.playback;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.res.Resources;
import android.os.Handler;
import android.text.TextPaint;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Chronometer;
import android.widget.TextView;

import java.util.Locale;
import java.util.Map;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.appearance.NocturneFit;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Switches;
import io.github.sabopura.violatv.watch.Rhythm;

/**
 * The live controls' row: the time (from 100, 4 ems of 20 px, so 80 wide) and the viewers ("1.2K", 8 px after it), a
 * button on the right. Letters are 10 px wide, the digit 1 only 6. The rhythm after the time is " · usually 3h" or
 * " · ~3h"; the delay after the viewers "  9.9s delay" (kept while the player hasn't said it) or "  9.9s".
 * Each plan's width: long rhythm and whole delay 368, short rhythm 298, no rhythm 248, brief delay 188, nothing 128.
 */
public class RowRoomTest {
    private ViewGroup row;
    private Chronometer uptime;
    private TextView stats;
    private View button;
    private final Rhythm rhythm = mock(Rhythm.class);
    private Locale locale;

    private static View placed(View view, int left, int right) {
        when(view.getLeft()).thenReturn(left);
        when(view.getRight()).thenReturn(right);
        when(view.getTop()).thenReturn(0);
        when(view.getBottom()).thenReturn(40);
        when(view.getHeight()).thenReturn(40);
        when(view.getVisibility()).thenReturn(View.VISIBLE);
        return view;
    }

    private static ViewGroup.MarginLayoutParams margins(int start, int end) {
        ViewGroup.MarginLayoutParams margins = mock(ViewGroup.MarginLayoutParams.class);
        when(margins.getMarginStart()).thenReturn(start);
        when(margins.getMarginEnd()).thenReturn(end);
        return margins;
    }

    @Before
    public void start() {
        locale = Locale.getDefault();
        Locale.setDefault(Locale.ENGLISH);
        Switches.reset();
        Switches.set(Features.PLAYBACK_LATENCY, true);
        Switches.set(Features.PLAYBACK_STREAM_RHYTHM, true);
        clear();
        TextPaint paint = mock(TextPaint.class);
        when(paint.measureText(anyString())).thenAnswer(call -> {
            float width = 0;
            for (char c : ((String) call.getArgument(0)).toCharArray()) width += c == '1' ? 6 : 10;
            return width;
        });
        row = mock(ViewGroup.class);
        Context context = mock(Context.class);
        Resources resources = mock(Resources.class);
        when(context.getResources()).thenReturn(resources);
        when(row.getContext()).thenReturn(context);
        when(row.getWidth()).thenReturn(1000);
        uptime = (Chronometer) placed(mock(Chronometer.class), 100, 180);
        when(uptime.getText()).thenReturn("1:01:46");
        when(uptime.getMinEms()).thenReturn(4);
        when(uptime.getMaxEms()).thenReturn(4);
        when(uptime.getLineHeight()).thenReturn(20);
        when(uptime.getTextSize()).thenReturn(16f);
        when(uptime.getPaint()).thenReturn(paint);
        when(uptime.getParent()).thenReturn(row);
        ViewGroup.MarginLayoutParams timeMargins = margins(0, 8);
        when(uptime.getLayoutParams()).thenReturn(timeMargins);
        stats = (TextView) placed(mock(TextView.class), 188, 228);
        when(stats.getText()).thenReturn("1.2K");
        when(stats.getTextSize()).thenReturn(16f);
        when(stats.getPaint()).thenReturn(paint);
        when(stats.getParent()).thenReturn(row);
        ViewGroup.MarginLayoutParams statsMargins = margins(0, 0);
        when(stats.getLayoutParams()).thenReturn(statsMargins);
        button = placed(mock(View.class), 600, 700);
        View label = placed(mock(View.class), 0, 90);
        View below = placed(mock(View.class), 120, 900);
        when(below.getTop()).thenReturn(50);
        when(below.getBottom()).thenReturn(90);
        View[] children = {label, uptime, stats, button, below};
        when(row.getChildCount()).thenReturn(children.length);
        for (int i = 0; i < children.length; i++) when(row.getChildAt(i)).thenReturn(children[i]);
        when(row.findViewById(anyInt())).thenAnswer(call -> (int) call.getArgument(0) == PlayerEvents.id(row, StreamRhythm.STATS) ? stats : uptime);
        when(resources.getIdentifier(StreamRhythm.STATS, "id", null)).thenReturn(11);
        when(resources.getIdentifier(StreamRhythm.UPTIME, "id", null)).thenReturn(12);
        when(rhythm.after(anyLong(), anyBoolean(), eq(false))).thenReturn(" · usually 3h");
        when(rhythm.after(anyLong(), anyBoolean(), eq(true))).thenReturn(" · ~3h");
    }

    @After
    public void stop() {
        Locale.setDefault(locale);
        clear();
        Switches.reset();
    }

    private static void clear() {
        ((Map<?, ?>) PlayerFixture.read(RowRoom.class, "SHOWN")).clear();
        ((Map<?, ?>) PlayerFixture.read(Latency.class, "FOLLOWED")).clear();
        ((Map<?, ?>) PlayerFixture.read(StreamRhythm.class, "OFFERED")).clear();
        ((Map<?, ?>) PlayerFixture.read(Ids.class, "KNOWN")).clear();
    }

    /** The button's left edge at [left]: the room for the time and the viewers is [left] - 100. */
    private void buttonAt(int left) {
        when(button.getLeft()).thenReturn(left);
        when(button.getRight()).thenReturn(left + 100);
    }

    /** What StreamRhythm and Latency show now: the rhythm's text after the time, the delay's after the viewers. */
    private String[] shown(Latency.Follow follow) {
        String after = StreamRhythm.fitting(uptime, rhythm, 0);
        return new String[] {after, follow.fitting(2345)};
    }

    @Test
    public void theRhythmGivesWayFirstThenTheDelayAndALongerTextComesBackOnlyWithRoomToSpare() {
        Latency.stats(stats);
        Latency.Follow follow = Latency.follower(stats);
        buttonAt(600);
        assertEquals(" · usually 3h|  2.3s delay", String.join("|", shown(follow)));
        buttonAt(400);
        assertEquals(" · ~3h|  2.3s delay", String.join("|", shown(follow)));
        buttonAt(350);
        assertEquals("null|  2.3s delay", String.join("|", String.valueOf(shown(follow)[0]), shown(follow)[1]));
        buttonAt(300);
        assertNull(shown(follow)[0]);
        assertEquals("  2.3s", follow.fitting(2345));
        buttonAt(250);
        assertEquals("", follow.fitting(2345));
        // Room for the brief delay (188) but not with 12 to spare: nothing still, until there is.
        buttonAt(295);
        assertEquals("", follow.fitting(2345));
        buttonAt(300);
        assertEquals("  2.3s", follow.fitting(2345));
        // Less room again: at once.
        buttonAt(287);
        assertEquals("", follow.fitting(2345));
        // Not laid out yet: the whole delay, and the rhythm by the screen's width.
        when(row.getWidth()).thenReturn(0);
        assertEquals("  2.3s delay", follow.fitting(2345));
        assertEquals(-1, RowRoom.rhythm(uptime));
    }

    /** Sets what the live player says its delay is. */
    private static void live(Rhythm rhythm) {
        try {
            java.lang.reflect.Field live = Rhythm.class.getDeclaredField("live");
            live.setAccessible(true);
            live.setLong(rhythm, 1L);
        } catch (ReflectiveOperationException unreadable) {
            throw new AssertionError(unreadable);
        }
    }

    @Test
    public void aDelayOnTheEdgeGoingBackAndForthMovesNothingForAMinute() {
        // 300 of room: the short rhythm with the whole delay takes 298 at "9.9s" and 308 at "10.0s"; without the
        // rhythm, 248 and 258. Each second both features tick, the rhythm first, the delay one way then the other.
        buttonAt(400);
        live(rhythm);
        Latency.stats(stats);
        Latency.Follow follow = Latency.follower(stats);
        String[] format = {null};
        when(uptime.getFormat()).thenAnswer(call -> format[0]);
        org.mockito.Mockito.doAnswer(call -> format[0] = call.getArgument(0)).when(uptime).setFormat(org.mockito.ArgumentMatchers.any());
        long[] delay = {10_000};
        java.util.List<String> seen = new java.util.ArrayList<>();
        try (MockedStatic<Latency> latency = mockStatic(Latency.class, CALLS_REAL_METHODS)) {
            latency.when(Latency::delay).thenAnswer(call -> delay[0]);
            for (int second = 0; second < 60; second++) {
                delay[0] = second % 2 == 0 ? 10_000 : 9_900;
                StreamRhythm.show(uptime, rhythm, 0);
                String after = follow.fitting(delay[0]);
                seen.add(format[0] + "|" + (after.endsWith("delay") ? "whole" : after.isEmpty() ? "none" : "brief"));
            }
        }
        assertEquals("[null|whole]", new java.util.TreeSet<>(seen).toString());
    }

    @Test
    public void aTimeOrCountTwitchHasNotLaidOutYetKeepsTheRowsPlan() {
        buttonAt(400);
        Latency.stats(stats);
        Latency.Follow follow = Latency.follower(stats);
        assertEquals(" · ~3h", StreamRhythm.fitting(uptime, rhythm, 0));
        // Twitch shows the time again: visible, laid out at the next pass (no height, no place yet).
        placed(uptime, 0, 0);
        when(uptime.getHeight()).thenReturn(0);
        when(uptime.getBottom()).thenReturn(0);
        assertEquals("  2.3s delay", follow.fitting(2345));
        assertEquals("the plan with the short rhythm, kept", 1, ((Map<?, ?>) PlayerFixture.read(RowRoom.class, "SHOWN")).get(row));
        assertEquals(" · ~3h", StreamRhythm.fitting(uptime, rhythm, 0));
        // Never laid out: nothing kept yet, so as before the first layout.
        ((Map<?, ?>) PlayerFixture.read(RowRoom.class, "SHOWN")).clear();
        assertEquals(-1, RowRoom.delay(stats));
    }

    @Test
    public void theGapIsTheTimesEndMarginAndTheViewersStartMargin() {
        buttonAt(400);
        Latency.stats(stats);
        assertEquals(" · ~3h", StreamRhythm.fitting(uptime, rhythm, 0));
        // 10 more before the viewers: the short rhythm's 298 is 308, past the 300.
        ((Map<?, ?>) PlayerFixture.read(RowRoom.class, "SHOWN")).clear();
        ViewGroup.MarginLayoutParams wider = margins(10, 0);
        when(stats.getLayoutParams()).thenReturn(wider);
        assertNull(StreamRhythm.fitting(uptime, rhythm, 0));
    }

    @Test
    public void countsAndTimesAreMeasuredAtTheirWidestDigits() {
        assertEquals(RowRoom.width(stats, "8.8K  8.8s delay"), RowRoom.width(stats, "1.1K  1.1s delay"));
        assertEquals(160, RowRoom.width(stats, "1.1K  1.1s delay"));
        // The time alone takes Twitch's 4 ems; with a rhythm, its letters (and at least the 4 ems).
        assertEquals(80, RowRoom.timeWidth(uptime, ""));
        assertEquals(200, RowRoom.timeWidth(uptime, " · usually 3h"));
        assertEquals(80, RowRoom.timeWidth(uptime, "x"));
        // The rhythm Twitch shows already isn't counted twice.
        when(uptime.getFormat()).thenReturn("%s · usually 3h");
        when(uptime.getText()).thenReturn("1:01:46 · usually 3h");
        assertEquals("1:01:46", RowRoom.timeOf(uptime));
        // Measured in Twitch's spacing, where NocturneFit set the time's closer.
        TextPaint twitch = mock(TextPaint.class);
        when(twitch.measureText(anyString())).thenAnswer(call -> 12f * ((String) call.getArgument(0)).length());
        try (MockedStatic<NocturneFit> fit = mockStatic(NocturneFit.class, CALLS_REAL_METHODS)) {
            fit.when(() -> NocturneFit.twitchPaint(uptime)).thenReturn(twitch);
            assertEquals(240, RowRoom.timeWidth(uptime, " · usually 3h"));
        }
    }

    @Test
    public void theDelaysRoomIsKeptBeforeThePlayerSaysItAndTheRhythmCountsWithIt() {
        buttonAt(400);
        // Latency not following the viewers (off, or not live): the long rhythm has room (248 in 300).
        assertEquals(" · usually 3h", StreamRhythm.fitting(uptime, rhythm, 0));
        ((Map<?, ?>) PlayerFixture.read(RowRoom.class, "SHOWN")).clear();
        // Followed, the delay not known yet: it shows nothing, but its room is kept, so the rhythm is the short one
        // now rather than the long one taken back a moment later.
        Latency.stats(stats);
        Latency.Follow follow = Latency.follower(stats);
        assertEquals(" · ~3h", StreamRhythm.fitting(uptime, rhythm, 0));
        assertEquals("", follow.fitting(-1));
        assertEquals("  2.3s delay", follow.fitting(2345));
        assertEquals(" · ~3h", StreamRhythm.fitting(uptime, rhythm, 0));
        // Latency's ticks see the rhythm's texts too: the delay keeps whole, either feature first.
        assertEquals("  2.3s delay", follow.fitting(2345));
        // Off: neither counts what the other no longer shows.
        Switches.set(Features.PLAYBACK_LATENCY, false);
        ((Map<?, ?>) PlayerFixture.read(RowRoom.class, "SHOWN")).clear();
        assertEquals(" · usually 3h", StreamRhythm.fitting(uptime, rhythm, 0));
        Switches.set(Features.PLAYBACK_STREAM_RHYTHM, false);
        assertNull(StreamRhythm.offered(uptime));
    }

    @Test
    public void aRightToLeftRowStartsOnTheRightWithItsButtonsOnTheLeft() {
        // Arabic: the time at the right (820 to 900), the viewers on its left, the buttons at the left.
        when(row.getLayoutDirection()).thenReturn(View.LAYOUT_DIRECTION_RTL);
        placed(uptime, 820, 900);
        placed(stats, 732, 812);
        placed(button, 0, 300);
        Latency.stats(stats);
        Latency.Follow follow = Latency.follower(stats);
        assertEquals(" · usually 3h", StreamRhythm.fitting(uptime, rhythm, 0));
        assertEquals("  2.3s delay", follow.fitting(2345));
        // The buttons come nearer (to 600 on the left): 300 of room, the short rhythm.
        placed(button, 0, 600);
        assertEquals(" · ~3h", StreamRhythm.fitting(uptime, rhythm, 0));
        assertEquals("  2.3s delay", follow.fitting(2345));
        // Without the time, the viewers start the row.
        when(uptime.getVisibility()).thenReturn(View.GONE);
        placed(button, 0, 400);
        ((Map<?, ?>) PlayerFixture.read(RowRoom.class, "SHOWN")).clear();
        assertEquals("  2.3s delay", follow.fitting(2345));
        placed(button, 0, 700);
        assertEquals("  2.3s", follow.fitting(2345));
    }
}
