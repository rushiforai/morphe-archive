package io.github.sabopura.violatv.playback;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.res.Resources;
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

/**
 * The live controls' row: the time (from 100, 4 ems of 20 px, so 80 wide) and the viewers ("1.2K", 8 px after it), a
 * button on the right. Letters are 10 px wide, the digit 1 only 6. The delay after the viewers is "  9.9s delay" or
 * "  9.9s". Each plan's width: whole delay 248, brief delay 188, nothing 128.
 */
public class RowRoomTest {
    private ViewGroup row;
    private Chronometer uptime;
    private TextView stats;
    private View button;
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
        when(row.findViewById(anyInt())).thenAnswer(call -> (int) call.getArgument(0) == 11 ? stats : uptime);
        when(resources.getIdentifier("stream_stats_text", "id", null)).thenReturn(11);
        when(resources.getIdentifier(RowRoom.UPTIME, "id", null)).thenReturn(12);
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
        ((Map<?, ?>) PlayerFixture.read(Ids.class, "KNOWN")).clear();
    }

    /** The button's left edge at [left]: the room for the time and the viewers is [left] - 100. */
    private void buttonAt(int left) {
        when(button.getLeft()).thenReturn(left);
        when(button.getRight()).thenReturn(left + 100);
    }

    @Test
    public void theDelayShortensAndComesBackOnlyWithRoomToSpare() {
        Latency.stats(stats);
        Latency.Follow follow = Latency.follower(stats);
        buttonAt(600);
        assertEquals("  2.3s delay", follow.fitting(2345));
        buttonAt(350);
        assertEquals("  2.3s delay", follow.fitting(2345));
        buttonAt(300);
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
        // Not laid out yet: the whole delay.
        when(row.getWidth()).thenReturn(0);
        assertEquals("  2.3s delay", follow.fitting(2345));
    }

    @Test
    public void aTimeOrCountTwitchHasNotLaidOutYetKeepsTheRowsPlan() {
        buttonAt(400);
        Latency.stats(stats);
        Latency.Follow follow = Latency.follower(stats);
        assertEquals("  2.3s delay", follow.fitting(2345));
        // Twitch shows the time again: visible, laid out at the next pass (no height, no place yet).
        placed(uptime, 0, 0);
        when(uptime.getHeight()).thenReturn(0);
        when(uptime.getBottom()).thenReturn(0);
        assertEquals("  2.3s delay", follow.fitting(2345));
        // Never laid out: nothing kept yet, so as before the first layout.
        ((Map<?, ?>) PlayerFixture.read(RowRoom.class, "SHOWN")).clear();
        assertEquals(-1, RowRoom.delay(stats));
    }

    @Test
    public void countsAndTimesAreMeasuredAtTheirWidestDigits() {
        assertEquals(RowRoom.width(stats, "8.8K  8.8s delay"), RowRoom.width(stats, "1.1K  1.1s delay"));
        assertEquals(160, RowRoom.width(stats, "1.1K  1.1s delay"));
        assertEquals(80, RowRoom.timeWidth(uptime));
        when(uptime.getMinEms()).thenReturn(0);
        when(uptime.getMaxEms()).thenReturn(0);
        TextPaint twitch = mock(TextPaint.class);
        when(twitch.measureText(anyString())).thenAnswer(call -> 12f * ((String) call.getArgument(0)).length());
        try (MockedStatic<NocturneFit> fit = mockStatic(NocturneFit.class, CALLS_REAL_METHODS)) {
            fit.when(() -> NocturneFit.twitchPaint(uptime)).thenReturn(twitch);
            assertEquals(84, RowRoom.timeWidth(uptime));
        }
    }

    @Test
    public void aRightToLeftRowStartsOnTheRightWithItsButtonsOnTheLeft() {
        when(row.getLayoutDirection()).thenReturn(View.LAYOUT_DIRECTION_RTL);
        placed(uptime, 820, 900);
        placed(stats, 732, 812);
        placed(button, 0, 300);
        Latency.stats(stats);
        Latency.Follow follow = Latency.follower(stats);
        assertEquals("  2.3s delay", follow.fitting(2345));
        when(uptime.getVisibility()).thenReturn(View.GONE);
        placed(button, 0, 400);
        ((Map<?, ?>) PlayerFixture.read(RowRoom.class, "SHOWN")).clear();
        assertEquals("  2.3s delay", follow.fitting(2345));
        placed(button, 0, 700);
        assertEquals("  2.3s", follow.fitting(2345));
    }
}
