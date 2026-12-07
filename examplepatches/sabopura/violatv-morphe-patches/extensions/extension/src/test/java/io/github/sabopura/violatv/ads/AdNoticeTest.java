package io.github.sabopura.violatv.ads;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.text.Annotation;
import android.text.Spanned;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InOrder;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.core.Switches;

/**
 * Twitch's line under the video about an ad is hidden when a break is avoided or covered, looked at again while the
 * ad bar shows, and only what was hidden comes back.
 */
public class AdNoticeTest {
    private static final String BEFORE = "Thanks for watching this ad to support ";
    private final CharSequence thanks = text("たぬき忍者 (tanukininja)");
    private final TextView line = mock(TextView.class);
    private final ViewGroup bar = mock(ViewGroup.class);
    /** The checks the line was handed, in order. */
    private final List<Runnable> checks = new ArrayList<>();

    @Before
    @After
    public void reset() throws ReflectiveOperationException {
        Switches.reset();
        AdNotice.show(line, true);
        StitchedAds.avoidedAt = 0;
        StitchedAds.AVOIDED_ON.clear();
        breaks().clear();
        checks.clear();
    }

    @Before
    public void onScreen() {
        when(line.getParent()).thenReturn(bar);
        when(line.isAttachedToWindow()).thenReturn(true);
        when(bar.isShown()).thenReturn(true);
        when(line.post(any())).thenAnswer(call -> checks.add(call.getArgument(0)));
        when(line.postDelayed(any(), eq(AdNotice.CHECK_MILLIS))).thenAnswer(call -> checks.add(call.getArgument(0)));
    }

    /** Twitch's text with [name] marked as its channel, as Twitch writes it (an annotation over the name). */
    static CharSequence text(String name) {
        String whole = BEFORE + name + ".";
        int start = BEFORE.length();
        int end = start + name.length();
        Spanned text = mock(Spanned.class);
        Annotation mark = mock(Annotation.class);
        when(mark.getValue()).thenReturn(AdNotice.CHANNEL);
        when(text.length()).thenReturn(whole.length());
        when(text.toString()).thenReturn(whole);
        when(text.getSpans(0, whole.length(), Annotation.class)).thenReturn(new Annotation[] {mark});
        when(text.getSpanStart(mark)).thenReturn(start);
        when(text.getSpanEnd(mark)).thenReturn(end);
        when(text.subSequence(start, end)).thenReturn(name);
        return text;
    }

    @SuppressWarnings("unchecked")
    private static Map<Object, StreamAds.Break> breaks() throws ReflectiveOperationException {
        Field field = StreamAds.class.getDeclaredField("BREAKS");
        field.setAccessible(true);
        return (Map<Object, StreamAds.Break>) field.get(null);
    }

    /** A2 covers a break on a player. */
    private static void covered() throws ReflectiveOperationException {
        breaks().put("player", new StreamAds.Break(false, () -> { }));
    }

    /** Runs the checks waiting now (not the ones they hand on). */
    private void runChecks() {
        List<Runnable> due = new ArrayList<>(checks);
        checks.clear();
        for (Runnable check : due) check.run();
    }

    @Test
    public void theLineIsHiddenWhenABreakIsAvoidedAndGetsTwitchsText() {
        StitchedAds.avoided("tanukininja", System.currentTimeMillis());
        AdNotice.text(line, thanks);
        AdNotice.text(line, thanks);
        InOrder order = inOrder(line);
        order.verify(line).setVisibility(View.GONE);
        order.verify(line, times(2)).setText(thanks);
        verify(line, times(1)).setVisibility(View.GONE);
        // The first write's checks end at the second write; the second's go on while the ad bar shows.
        assertEquals(2, checks.size());
        runChecks();
        assertEquals(1, checks.size());
        verify(line, never()).setVisibility(View.VISIBLE);
    }

    @Test
    public void aCoveredBreakHidesItTooEvenWithAvoidingOff() throws ReflectiveOperationException {
        covered();
        assertTrue(AdNotice.hides(thanks));
        Switches.set(Features.ADS_STITCHED, false);
        assertTrue(AdNotice.hides(thanks));
        Switches.set(Features.ADS_STITCHED, true);
        Switches.set(Features.ADS_COVER, false);
        assertFalse("a covered break counts only while covering works", AdNotice.hides(thanks));
    }

    @Test
    public void anAdThatPlaysAsTwitchsKeepsItsLineUntilABreakIsCoveredAndAfter() throws ReflectiveOperationException {
        // A video's ad, or a break no session without ads was found for: it plays, and so does its line.
        AdNotice.text(line, thanks);
        verify(line, never()).setVisibility(View.GONE);
        runChecks();
        verify(line, never()).setVisibility(View.GONE);
        // A2 covers it a moment after Twitch wrote the line: the next check hides it.
        covered();
        runChecks();
        verify(line).setVisibility(View.GONE);
        // The break ends, but Twitch may leave the line: it stays hidden.
        breaks().clear();
        runChecks();
        verify(line, never()).setVisibility(View.VISIBLE);
        assertEquals(1, checks.size());
    }

    @Test
    public void theLineComesBackDuringTheBreakWhenItNoLongerGoes() {
        StitchedAds.avoided("tanukininja", System.currentTimeMillis());
        AdNotice.text(line, thanks);
        Switches.set(Features.ADS_AD_NOTICE, false);
        runChecks();
        verify(line).setVisibility(View.VISIBLE);
        Switches.set(Features.ADS_AD_NOTICE, true);
        runChecks();
        verify(line, times(2)).setVisibility(View.GONE);
        // Both features off: the ads play as Twitch's.
        Switches.set(Features.ADS_STITCHED, false);
        Switches.set(Features.ADS_COVER, false);
        runChecks();
        verify(line, times(2)).setVisibility(View.VISIBLE);
        Switches.reset();
        SupportTest.support("tanukininja");
        runChecks();
        verify(line, times(2)).setVisibility(View.VISIBLE);
        assertFalse(AdNotice.hides(thanks));
    }

    /**
     * Another player avoids a break of its channel (multiview's small player, say) while the stream on screen plays an
     * ad: the line names the stream's channel, so it stays (QA 1.1.0, Q11).
     */
    @Test
    public void anotherChannelsAvoidedBreakLeavesTheLine() {
        StitchedAds.avoided("someone_else", System.currentTimeMillis());
        assertFalse(AdNotice.hides(thanks));
        assertTrue("a line that names no channel goes with any avoided break", AdNotice.hides(BEFORE + "tanukininja."));
        StitchedAds.avoided("TanukiNinja", System.currentTimeMillis());
        assertTrue("its own channel's, by the user name in its brackets", AdNotice.hides(thanks));
        StitchedAds.avoided(null, System.currentTimeMillis());
        assertEquals("a break of no known channel is noted only as any", 2, StitchedAds.AVOIDED_ON.size());
        StitchedAds.avoided("later", System.currentTimeMillis() + StitchedAds.AVOIDING_MILLIS);
        assertEquals("the channels long done are let go", 1, StitchedAds.AVOIDED_ON.size());
        assertFalse(StitchedAds.avoiding(null));
    }

    @Test
    public void onlyTheChannelsNameIsReadNotTheWordsAroundIt() {
        StitchedAds.avoided("tanukininja", System.currentTimeMillis());
        SupportTest.support("this", "ad", "thanks", "support", "watching");
        assertTrue("streamers named like the text's words don't keep it", AdNotice.hides(thanks));
        SupportTest.support("TanukiNinja");
        assertFalse("the user name in a display name's brackets", AdNotice.hides(thanks));
        assertFalse("a name as it is", AdNotice.hides(text("tanukininja")));
        StitchedAds.avoided("someone_else", System.currentTimeMillis());
        assertTrue(AdNotice.hides(text("someone_else")));
        assertTrue("text without spans names no one", AdNotice.hides(BEFORE + "tanukininja."));
        assertTrue(AdNotice.hides(null));
        assertNull(AdNotice.inParentheses("tanukininja"));
        assertEquals("tanukininja", AdNotice.inParentheses("たぬき忍者 (tanukininja)"));

        // Other annotations, and spans Twitch's text can't have, name no channel.
        Spanned odd = mock(Spanned.class);
        Annotation bold = mock(Annotation.class);
        Annotation empty = mock(Annotation.class);
        Annotation outside = mock(Annotation.class);
        when(bold.getValue()).thenReturn("other");
        when(empty.getValue()).thenReturn(AdNotice.CHANNEL);
        when(outside.getValue()).thenReturn(AdNotice.CHANNEL);
        when(odd.length()).thenReturn(10);
        when(odd.getSpans(0, 10, Annotation.class)).thenReturn(new Annotation[] {bold, empty, outside});
        when(odd.getSpanStart(empty)).thenReturn(3);
        when(odd.getSpanEnd(empty)).thenReturn(3);
        when(odd.getSpanStart(outside)).thenReturn(-1);
        assertFalse(AdNotice.namesSupported(odd));
        assertFalse("no spans at all", AdNotice.namesSupported(mock(Spanned.class)));

        Guard.failed(Features.ADS_AD_NOTICE, new IllegalStateException("stopped"));
        assertFalse(AdNotice.hides(text("someone_else")));
    }

    @Test
    public void theChecksEndWhenTheAdBarIsGoneOrLongAfter() throws ReflectiveOperationException {
        AdNotice.text(line, thanks);
        when(bar.isShown()).thenReturn(false);
        runChecks();
        assertTrue("the bar hidden", checks.isEmpty());
        when(bar.isShown()).thenReturn(true);
        AdNotice.text(line, thanks);
        when(line.isAttachedToWindow()).thenReturn(false);
        runChecks();
        assertTrue("the line left the screen", checks.isEmpty());
        when(line.isAttachedToWindow()).thenReturn(true);
        AdNotice.text(line, thanks);
        when(line.getParent()).thenReturn(null);
        runChecks();
        assertTrue("no parent", checks.isEmpty());
        when(line.getParent()).thenReturn(bar);
        AdNotice.Written old = new AdNotice.Written(thanks, System.currentTimeMillis() - AdNotice.WATCH_MILLIS - 1);
        AdNotice.text(line, thanks);
        checks.clear();
        AdNotice.check(line, old);
        assertTrue("a write that isn't the latest", checks.isEmpty());
        Field field = AdNotice.class.getDeclaredField("WRITTEN");
        field.setAccessible(true);
        @SuppressWarnings("unchecked") Map<TextView, AdNotice.Written> written = (Map<TextView, AdNotice.Written>) field.get(null);
        written.put(line, old);
        AdNotice.check(line, old);
        assertTrue("longer than the longest break", checks.isEmpty());
        assertFalse(written.containsKey(line));
    }

    @Test
    public void aFailureShowsTheLineAndTwitchsTextStillGoesIn() {
        StitchedAds.avoided("tanukininja", System.currentTimeMillis());
        AdNotice.text(line, thanks);
        try (MockedStatic<Settings> settings = mockStatic(Settings.class)) {
            settings.when(() -> Settings.enabled(Features.ADS_AD_NOTICE)).thenThrow(new IllegalStateException("not loaded"));
            settings.when(() -> Settings.enabled(Features.CORE_SELF_REPAIR)).thenReturn(true);
            AdNotice.text(line, thanks);
        }
        verify(line).setVisibility(View.VISIBLE);
        verify(line, times(2)).setText(thanks);
        assertTrue(Guard.failed(Features.ADS_AD_NOTICE));

        // A check that fails stops the feature and shows the line.
        Switches.reset();
        AdNotice.text(line, thanks);
        verify(line, times(2)).setVisibility(View.GONE);
        when(bar.isShown()).thenThrow(new IllegalStateException("detached"));
        runChecks();
        verify(line, times(2)).setVisibility(View.VISIBLE);
        assertTrue(Guard.failed(Features.ADS_AD_NOTICE));

        // A line whose visibility can't be set: the failure is ViolaTV's, the text still Twitch's, and the line isn't
        // taken as hidden.
        Switches.reset();
        TextView broken = mock(TextView.class);
        doThrow(new IllegalStateException("detached")).when(broken).setVisibility(anyInt());
        AdNotice.text(broken, thanks);
        verify(broken).setText(thanks);
        assertTrue(Guard.failed(Features.ADS_AD_NOTICE));
        AdNotice.show(broken, true);
        verify(broken, times(1)).setVisibility(anyInt());

        // A hidden line that can't be shown again when the feature fails: that failure is caught too.
        Switches.reset();
        TextView stuck = mock(TextView.class);
        AdNotice.text(stuck, thanks);
        verify(stuck).setVisibility(View.GONE);
        doThrow(new IllegalStateException("detached")).when(stuck).setVisibility(View.VISIBLE);
        try (MockedStatic<Settings> settings = mockStatic(Settings.class)) {
            settings.when(() -> Settings.enabled(Features.ADS_AD_NOTICE)).thenThrow(new IllegalStateException("not loaded"));
            settings.when(() -> Settings.enabled(Features.CORE_SELF_REPAIR)).thenReturn(true);
            AdNotice.text(stuck, thanks);
        }
        verify(stuck, times(2)).setText(thanks);
        assertTrue(Guard.failed(Features.ADS_AD_NOTICE));
    }
}
