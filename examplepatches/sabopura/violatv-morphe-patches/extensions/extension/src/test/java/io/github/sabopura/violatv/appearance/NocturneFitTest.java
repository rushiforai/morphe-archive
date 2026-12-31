package io.github.sabopura.violatv.appearance;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.graphics.Typeface;
import android.text.TextWatcher;
import android.text.method.TransformationMethod;
import android.text.style.MetricAffectingSpan;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Chronometer;
import android.widget.TextView;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/**
 * Twitch's texts sized for Roobert, in Nocturne's Inter. The widths are Twitch 32.2.0's Inter SemiBold (advances in
 * 1000ths of the text size, from the app's res/font) at the time's 13 sp on a 420 dpi screen: a 34 px text (a size
 * from a layout is whole pixels), a 41 px line, and the red dot (10 dp) and its gap (4 dp) before it, 37 px. Twitch
 * gives the time 4 lines' height, 164 px, so 127 px for its letters; "3:35:55" takes 129.1 there (measured on the
 * emulator: 129.0), the cut a Galaxy Z Fold7 showed. Its widest digit is 4: "4:44:44" takes 134.9.
 */
public class NocturneFitTest {
    static final float SIZE = 34f;
    static final int LINE = 41;
    static final int DOT = 37;
    static final int ROOM = 4 * LINE - DOT;
    /** Inter SemiBold's advances: the digits 0 to 9. */
    static final int[] INTER = {660, 423, 623, 636, 666, 629, 640, 576, 640, 640};

    private FitBench bench;

    @Before
    public void start() throws ReflectiveOperationException {
        Switches.reset();
        FitBench.reset();
        laid(true);
        bench = new FitBench(FitBench.letters(600));
    }

    @After
    public void stop() throws ReflectiveOperationException {
        bench.close();
        laid(false);
        FitBench.reset();
        Switches.reset();
    }

    /** Sets whether Nocturne's type is laid over the app. */
    static void laid(boolean laid) throws ReflectiveOperationException {
        Field field = Nocturne.class.getDeclaredField("laid");
        field.setAccessible(true);
        field.set(null, laid);
    }

    /** Twitch's time live: a Chronometer 4 ems wide, its dot on the left, whose tick listener is kept. */
    private FitBench.Text time(String shown) {
        FitBench.Text time = bench.new Text(Chronometer.class, FitBench.id("stream_uptime_label"), bench.inter, SIZE, shown);
        when(time.view.getMaxEms()).thenReturn(4);
        when(time.view.getMinEms()).thenReturn(4);
        when(time.view.getLineHeight()).thenReturn(LINE);
        when(time.view.getCompoundPaddingLeft()).thenReturn(DOT);
        Chronometer clock = (Chronometer) time.view;
        Chronometer.OnChronometerTickListener[] ticks = {null};
        when(clock.getOnChronometerTickListener()).thenAnswer(call -> ticks[0]);
        org.mockito.Mockito.doAnswer(call -> ticks[0] = call.getArgument(0)).when(clock).setOnChronometerTickListener(org.mockito.ArgumentMatchers.any());
        return time;
    }

    /** The subscribe button's text: as wide as its letters, to a most of [most] pixels (100 dp is 263). */
    private FitBench.Text button(String shown, int most) {
        FitBench.Text button = bench.new Text(TextView.class, FitBench.id("subscribe_text"), bench.inter, 44, shown);
        when(button.view.getMaxWidth()).thenReturn(most);
        return button;
    }

    /** A Chronometer's tick, as Android gives it after each second's new text: then what the tick posted. */
    private static void tick(FitBench.Text time) {
        Chronometer clock = (Chronometer) time.view;
        clock.getOnChronometerTickListener().onChronometerTick(clock);
        time.runPosted();
    }

    private void look(View... views) {
        NocturneFit.look(FitBench.activity(), FitBench.decor(bench.resources, views));
    }

    @Test public void selectedTabDecorationOnlyVisitsTheViewerNavigation() {
        when(bench.resources.getIdentifier("viewer_landing_bottom_navigation", "id", FitBench.OWNER)).thenReturn(871);
        ViewGroup bar = mock(ViewGroup.class);
        when(bar.getId()).thenReturn(871);
        try (org.mockito.MockedStatic<TabIndicator> tabs = org.mockito.Mockito.mockStatic(TabIndicator.class)) {
            look(mock(ViewGroup.class), bar);
            tabs.verify(() -> TabIndicator.style(bar));
            tabs.verifyNoMoreInteractions();
        }
    }

    @Test public void socialLinksShareOneLineWithoutCuttingTheLastLabelToOneLetter() throws Exception {
        when(bench.resources.getIdentifier("social_media_link_container", "id", FitBench.OWNER)).thenReturn(872);
        ViewGroup row = mock(ViewGroup.class);
        when(row.getId()).thenReturn(872);
        when(row.getChildCount()).thenReturn(5);
        when(row.getWidth()).thenReturn(996);
        String[] links = {"Twitter", "Bluesky", "YouTube", "Discord", "rtain.jp"};
        int[] widths = {120, 138, 153, 136, 121};
        bench.model = (text, size) -> new float[] {widths[java.util.Arrays.asList(links).indexOf(text.toString())], text.length() - 1};
        FitBench.Text[] labels = new FitBench.Text[links.length];
        for (int i = 0; i < labels.length; i++) {
            labels[i] = bench.new Text(TextView.class, 671, bench.interRegular, 37f, links[i]);
            when(labels[i].view.getLeft()).thenReturn(58);
            ViewGroup link = FitBench.decor(bench.resources, mock(View.class), labels[i].view);
            ViewGroup.MarginLayoutParams place = new ViewGroup.MarginLayoutParams(-2, -2);
            place.rightMargin = 21;
            when(link.getLayoutParams()).thenReturn(place);
            when(row.getChildAt(i)).thenReturn(link);
        }
        look(row);
        int pixels = 0;
        for (FitBench.Text label : labels) pixels += 58 + 21 + (int) Math.ceil(label.drawn());
        assertTrue("The last link must fit too: " + pixels, pixels <= 996);
        for (FitBench.Text label : labels) {
            assertEquals(labels[0].spacing, label.spacing, 0f);
            assertTrue(label.spacing >= -NocturneFit.MOST_STEPS * NocturneFit.STEP);
        }
        int measured = bench.desired;
        look(row);
        assertEquals(measured, bench.desired);
        when(row.getWidth()).thenReturn(1300);
        look(row);
        assertEquals(0f, labels[4].spacing, 0f);
        when(row.getWidth()).thenReturn(600);
        look(row);
        assertEquals(0f, labels[4].spacing, 0f);
        when(row.getWidth()).thenReturn(996);
        look(row);
        assertTrue(labels[0].spacing < 0f);
        // A spacing set by Twitch after the fit becomes its new original.
        labels[0].spacing = .003f;
        look(row);
        assertTrue(labels[0].spacing < 0f);
        laid(false);
        look(row);
        assertEquals(.003f, labels[0].spacing, 0f);
        for (int i = 1; i < labels.length; i++) assertEquals(0f, labels[i].spacing, 0f);
    }

    @Test
    public void theTimeTwitchSizedForRoobertFitsInInterWithOneSpacingForItsForm() throws Exception {
        FitBench.Text time = time("3:35:55");
        assertTrue("Inter cuts it as Twitch spaced it", time.drawn() > ROOM);
        look(time.view);
        // Worked out from its form at the widest digits, "4:44:44": the next seconds keep it without measuring again.
        assertEquals(-0.04f, time.spacing, 1e-6f);
        int measured = bench.desired;
        for (String next : new String[] {"3:35:56", "3:35:57", "3:36:00", "3:59:59", "1:11:11"}) {
            time.text = next;
            tick(time);
            assertTrue(time.drawn() <= ROOM);
        }
        assertEquals(1, time.spacings);
        assertEquals("a count that moves on is not measured again", measured, bench.desired);
        time.text = "1:01";
        tick(time);
        assertEquals("a form Inter fits as it is keeps Twitch's spacing", 0f, time.spacing, 0f);
    }

    @Test
    public void aDayOfSecondsChangesTheSpacingOnlyWhereTheTimesFormChanges() throws Exception {
        // The time live as Android's Chronometer writes it, every second of a day: mm:ss, h:mm:ss, then hh:mm:ss.
        FitBench.Text time = time("00:00");
        look(time.view);
        float before = time.spacing;
        List<String> changes = new ArrayList<>();
        boolean[] cut = new boolean[3];
        boolean[] whole = new boolean[3];
        for (int second = 1; second < 24 * 3600; second++) {
            int hours = second / 3600;
            time.text = hours == 0 ? String.format(Locale.ROOT, "%02d:%02d", second / 60, second % 60)
                : String.format(Locale.ROOT, "%d:%02d:%02d", hours, second / 60 % 60, second % 60);
            tick(time);
            // Mockito keeps every call to a mock: forget them as the day goes on.
            if (second % 600 == 0) org.mockito.Mockito.clearInvocations(time.view, time.paint);
            if (time.spacing != before) changes.add(time.text + " " + time.spacing);
            before = time.spacing;
            int form = hours == 0 ? 0 : hours < 10 ? 1 : 2;
            if (time.drawn() > ROOM) cut[form] = true;
            else whole[form] = true;
        }
        // From one hour "4:44:44" fits 0.04 em closer, and every second to ten hours fits. From ten "44:44:44"
        // (157.6 px) is past what the most closeness takes: Twitch's spacing comes back and stays all day, so the time
        // is drawn as Twitch draws it in Inter (cut, but for seconds of narrow digits such as "11:11:11").
        assertEquals("[1:00:00 -0.04, 10:00:00 0.0]", changes.toString());
        assertEquals("[false, false, true]", java.util.Arrays.toString(cut));
        assertEquals("[true, true, true]", java.util.Arrays.toString(whole));
    }

    @Test
    public void aTimeIsHeardByItsTickAndLookedAtAgainOnceANewStreamsTextIsIn() throws Exception {
        // The time is 4 ems wide whatever it says: from 59:59 to 1:00:00 Android lays nothing out again. It is heard
        // by its tick, never by a text watcher (which would turn its text into an Editable announced every second).
        FitBench.Text time = time("59:59");
        Chronometer clock = (Chronometer) time.view;
        look(time.view);
        assertEquals(0f, time.spacing, 0f);
        verify(time.view, never()).addTextChangedListener(org.mockito.ArgumentMatchers.any());
        time.text = "1:00:00";
        tick(time);
        assertTrue(time.spacing < 0 && time.drawn() <= ROOM);
        // Another stream: Chronometer.setBase ticks before it writes the new time. The tick's post looks again.
        clock.getOnChronometerTickListener().onChronometerTick(clock);
        assertEquals(1, time.posted.size());
        time.text = "12:00";
        time.runPosted();
        assertEquals(0f, time.spacing, 0f);
        // Heard once, however many layouts.
        for (int i = 0; i < 5; i++) look(time.view);
        verify(clock).setOnChronometerTickListener(org.mockito.ArgumentMatchers.any());
        // Nocturne stops: the next tick gives Twitch's spacing back, and the time is no longer heard.
        time.text = "1:00:00";
        tick(time);
        laid(false);
        time.text = "1:00:01";
        tick(time);
        assertEquals(0f, time.spacing, 0f);
        assertNull(clock.getOnChronometerTickListener());
        // A time whose ticks Twitch hears itself keeps Twitch's listener (and is fitted at its layouts).
        laid(true);
        Chronometer.OnChronometerTickListener twitchs = mock(Chronometer.OnChronometerTickListener.class);
        clock.setOnChronometerTickListener(twitchs);
        look(time.view);
        assertTrue(time.spacing < 0);
        assertSame(twitchs, clock.getOnChronometerTickListener());
        laid(false);
        look(time.view);
        assertSame(twitchs, clock.getOnChronometerTickListener());
        assertEquals(0f, time.spacing, 0f);
    }

    @Test
    public void anotherViewIsHeardByATextWatcherWhoseEditableDoesntStopTheFit() throws Exception {
        String gifts = "Inscrever-se Inscrever-se 12";
        FitBench.Text button = button("Follow", 700);
        look(button.view);
        ArgumentCaptor<TextWatcher> heard = ArgumentCaptor.forClass(TextWatcher.class);
        verify(button.view).addTextChangedListener(heard.capture());
        TextWatcher watcher = heard.getValue();
        // With a watcher, its text is an Editable with Android's own spans on it (TextView's ChangeWatcher).
        Object changeWatcher = new Object();
        watcher.beforeTextChanged("Follow", 0, 6, gifts.length());
        button.text = new FitBench.Typed(gifts, changeWatcher);
        watcher.onTextChanged(button.text, 0, 6, gifts.length());
        watcher.afterTextChanged(null);
        assertTrue(button.spacing < 0 && button.drawn() <= 700);
        int measured = bench.desired;
        button.text = new FitBench.Typed("Inscrever-se Inscrever-se 13", changeWatcher);
        watcher.afterTextChanged(null);
        assertEquals("the same form, the same spacing, nothing measured", measured, bench.desired);
        assertEquals(1, button.spacings);
        // A span that changes how it measures: Twitch's spacing, as Twitch draws it.
        button.text = new FitBench.Typed(gifts, mock(MetricAffectingSpan.class));
        watcher.afterTextChanged(null);
        assertEquals(0f, button.spacing, 0f);
        // A failure while heard stops the fit alone and gives Twitch's spacing back.
        button.text = gifts;
        watcher.afterTextChanged(null);
        assertTrue(button.spacing < 0);
        when(button.view.getText()).thenThrow(new IllegalStateException("a view in a bad state"));
        watcher.afterTextChanged(null);
        assertTrue(Guard.failed(Features.INTERFACE_NOCTURNE));
        assertEquals(0f, button.spacing, 0f);
        verify(button.view).removeTextChangedListener(watcher);
        // A failure at a tick too.
        Switches.reset();
        FitBench.Text other = time("1:00:00");
        look(other.view);
        when(other.view.getLetterSpacing()).thenThrow(new IllegalStateException("a view in a bad state"));
        tick(other);
        assertTrue(Guard.failed(Features.INTERFACE_NOCTURNE));
    }

    @Test
    public void aViewAsWideAsItsTextSettlesAtOnceAndGoesBackWhenItsTextIsShort() throws Exception {
        bench.model = (text, size) -> new float[] {text.length() * 22.5f, text.length() - 1};
        FitBench.Text button = button("Inscrever-se", 263);
        // The width it was given follows its letters: never the room.
        when(button.view.getWidth()).thenAnswer(call -> (int) Math.ceil(Math.min(263, button.drawn())));
        for (int i = 0; i < 20; i++) look(button.view);
        assertEquals(1, button.spacings);
        assertTrue(button.drawn() <= 263);
        verify(button.view, never()).getWidth();
        // "Follow" fits as Twitch spaced it: Twitch's spacing again.
        button.text = "Follow";
        look(button.view);
        assertEquals(0f, button.spacing, 0f);
    }

    @Test
    public void aNewSizeOrTypeIsWorkedOutAgain() throws Exception {
        FitBench.Text time = time("3:35:55");
        look(time.view);
        assertEquals(-0.04f, time.spacing, 1e-6f);
        // A larger text in the same room (its line height kept): "4:44:44" at 36 px is past the most, Twitch's.
        bench.paints.get(time.paint).size = 36f;
        when(time.view.getTextSize()).thenReturn(36f);
        look(time.view);
        assertEquals(0f, time.spacing, 0f);
        bench.paints.get(time.paint).size = SIZE;
        when(time.view.getTextSize()).thenReturn(SIZE);
        look(time.view);
        assertEquals(-0.04f, time.spacing, 1e-6f);
        // Twitch sets another of Nocturne's Inters, its letters a fifth narrower (the same form): no closeness needed.
        FitBench.Model semibold = bench.model;
        bench.model = (text, size) -> new float[] {0.8f * semibold.measure(text, size)[0], semibold.measure(text, size)[1]};
        bench.paints.get(time.paint).type = bench.interRegular;
        look(time.view);
        assertEquals("a type of narrower letters needs no closeness", 0f, time.spacing, 0f);
    }

    @Test
    public void onlyTheTablesViewsAreLookedAtAndNothingIsMeasuredWhileNothingChanged() throws Exception {
        List<View> views = new ArrayList<>();
        List<TextView> others = new ArrayList<>();
        for (int i = 0; i < 300; i++) {
            TextView other = mock(TextView.class);
            when(other.getVisibility()).thenReturn(View.VISIBLE);
            when(other.getId()).thenReturn(i % 3 == 0 ? View.NO_ID : i % 3 == 1 ? 0 : 0x7f0b9000 + i);
            others.add(other);
            views.add(other);
        }
        FitBench.Text time = time("3:35:55");
        views.add(time.view);
        View[] screen = views.toArray(new View[0]);
        look(screen);
        int measured = bench.desired;
        for (int i = 0; i < 100; i++) look(screen);
        assertEquals("a layout with the same text measures nothing", measured, bench.desired);
        for (TextView other : others) {
            verify(other, never()).getText();
            verify(other, never()).getPaint();
            verify(other, never()).setLetterSpacing(org.mockito.ArgumentMatchers.anyFloat());
        }
        // A view out of sight is not looked into.
        ViewGroup gone = FitBench.decor(bench.resources, time.view);
        when(gone.getVisibility()).thenReturn(View.GONE);
        NocturneFit.giveBack();
        look(gone);
        assertEquals(0f, time.spacing, 0f);
    }

    /** A view of ViolaTV's own in Twitch's screens. */
    public abstract static class OwnText extends TextView {
        public OwnText() {
            super(null);
        }
    }

    @Test
    public void onlyTwitchsTextInNocturnesInterOnOneLineLeftToRightIsFitted() throws Exception {
        List<FitBench.Text> left = new ArrayList<>();
        // Twitch's code set another font since (Roobert's own, the system's), or React Native draws it.
        for (Typeface other : new Typeface[] {bench.roobert, bench.roboto, null}) {
            FitBench.Text text = time("3:35:55");
            when(text.view.getPaint().getTypeface()).thenReturn(other);
            left.add(text);
        }
        // ViolaTV's own view (an id of its own): it would be fitted were it Twitch's.
        left.add(bench.new Text(OwnText.class, 0x00001234, bench.inter, 44, "Inscrever-se Inscrever-se"));
        when(left.get(3).view.getMaxWidth()).thenReturn(640);
        // Right to left; Hebrew (a right-to-left letter in a left-to-right view); Arabic letters (which join); Devanagari
        // (which Android doesn't space); more than one line; a height that holds two lines (it wraps, not cuts).
        FitBench.Text rtl = time("3:35:55");
        when(rtl.view.getLayoutDirection()).thenReturn(View.LAYOUT_DIRECTION_RTL);
        left.add(rtl);
        left.add(time("3:35:5ש"));
        left.add(time("٣:٣٥:٥٥"));
        left.add(time("नमस्ते नमस्ते"));
        FitBench.Text lines = time("3:35:55");
        when(lines.view.getMaxLines()).thenReturn(2);
        left.add(lines);
        FitBench.Text tall = time("3:35:55");
        when(tall.view.getMaxLines()).thenReturn(Integer.MAX_VALUE);
        tall.place.height = 2 * LINE;
        left.add(tall);
        List<View> views = new ArrayList<>();
        for (FitBench.Text text : left) views.add(text.view);
        look(views.toArray(new View[0]));
        for (FitBench.Text text : left) assertEquals(0, text.spacings);
        // The same in Nocturne's Inter, left to right, one line (or a height short of two): fitted.
        FitBench.Text fixed = time("3:35:55");
        when(fixed.view.getMaxLines()).thenReturn(Integer.MAX_VALUE);
        fixed.place.height = 2 * LINE - 1;
        FitBench.Text one = bench.new Text(TextView.class, FitBench.id("subscribe_text"), bench.inter, 44, "Inscrever-se Inscrever-se");
        when(one.view.getMaxWidth()).thenReturn(640);
        look(fixed.view, one.view);
        assertTrue(fixed.spacing < 0);
        assertTrue(one.spacing < 0);
    }

    @Test
    public void lettersWithMarksAreMeasuredAsAndroidSpacesThem() throws Exception {
        // Android spaces a letter and its marks once, and not at a line's ends: "é" made of two, three of them.
        bench.model = (text, size) -> {
            int clusters = 0;
            for (int i = 0; i < text.length(); i++) if (Character.getType(text.charAt(i)) != Character.NON_SPACING_MARK) clusters++;
            return new float[] {clusters * 40f, Math.max(0, clusters - 1)};
        };
        FitBench.Text text = time("ééé");
        look(text.view);
        // 120 in 127 fits; with more room taken it must close in by the spacings Android takes, not one per char.
        assertEquals(0, text.spacings);
        when(text.view.getCompoundPaddingLeft()).thenReturn(DOT + 9);
        NocturneFit.giveBack();
        look(text.view);
        assertTrue(text.drawn() <= ROOM - 9);
        float set = text.spacing;
        for (int i = 0; i < 10; i++) look(text.view);
        assertEquals("settled: never closer pass after pass", set, text.spacing, 0f);
        assertEquals(1, text.spacings);
    }

    @Test
    public void aTextTheMostClosenessDoesntFitKeepsTwitchsSpacing() throws Exception {
        // Finnish "Jaa" (share) in a callout's button 64 dp wide less 24 dp of padding (104 px), at twice the size:
        // 117.5 px, 0.096 em closer than it is: more than the most, so Twitch's spacing and Twitch's ellipsis.
        bench.model = (text, size) -> new float[] {117.51f * text.length() / 3f, text.length() - 1};
        FitBench.Text cta = bench.new Text(TextView.class, FitBench.id("pc_cta_button_as_text"), bench.inter, 68, "Jaa");
        cta.place.width = 168;
        when(cta.view.getCompoundPaddingLeft()).thenReturn(32);
        when(cta.view.getCompoundPaddingRight()).thenReturn(32);
        look(cta.view);
        assertEquals(0, cta.spacings);
        // 110 px: within the most.
        bench.model = (text, size) -> new float[] {110f * text.length() / 3f, text.length() - 1};
        cta.text = "Jab";
        look(cta.view);
        assertTrue(cta.spacing < 0 && cta.spacing >= -NocturneFit.MOST_STEPS * NocturneFit.STEP && cta.drawn() <= 104);
    }

    @Test
    public void theRoomIsReadFromWhatTheLayoutFixedNeverFromTheWidthGiven() throws Exception {
        FitBench.Text text = bench.new Text(TextView.class, FitBench.id("pc_cta_button_as_text"), bench.inter, 34, "Follow");
        when(text.view.getCompoundPaddingLeft()).thenReturn(12);
        when(text.view.getCompoundPaddingRight()).thenReturn(20);
        when(text.view.getWidth()).thenReturn(1);
        assertEquals(-1, NocturneFit.room(text.view, "width"));
        text.place.width = 168;
        assertEquals(136, NocturneFit.room(text.view, "width"));
        assertEquals(-1, NocturneFit.room(text.view, "maxWidth"));
        when(text.view.getMaxWidth()).thenReturn(263);
        assertEquals(231, NocturneFit.room(text.view, "maxWidth"));
        assertEquals(-1, NocturneFit.room(text.view, "ems"));
        when(text.view.getMaxEms()).thenReturn(4);
        when(text.view.getLineHeight()).thenReturn(41);
        assertEquals(132, NocturneFit.room(text.view, "ems"));
        assertEquals(-1, NocturneFit.room(text.view, "another kind"));
        verify(text.view, never()).getWidth();
    }

    @Test
    public void whenTheRhythmTakesTheTimesWidthOverTheTimeGetsTwitchsSpacingBack() throws Exception {
        FitBench.Text time = time("3:35:55");
        look(time.view);
        assertTrue(time.spacing < 0);
        assertNotSame("measured in Twitch's spacing", time.paint, NocturneFit.twitchPaint(time.view));
        assertEquals(0f, bench.paints.get(NocturneFit.twitchPaint(time.view)).spacing, 0f);
        // StreamRhythm widens it to its text (a most in pixels in place of 4 ems): its room is no longer fixed.
        when(time.view.getMaxEms()).thenReturn(-1);
        look(time.view);
        assertEquals(0f, time.spacing, 0f);
        assertSame(time.paint, NocturneFit.twitchPaint(time.view));
        for (int i = 0; i < 5; i++) look(time.view);
        assertEquals(2, time.spacings);
    }

    @Test
    public void aSpacingTwitchSetsIsTwitchsAndAllGoesBackWhenNocturneStopsOrFails() throws Exception {
        FitBench.Text time = time("3:35:55");
        look(time.view);
        float set = time.spacing;
        // Twitch sets its own: fitted from that one, and that one is what comes back.
        time.spacing = 0.02f;
        look(time.view);
        assertTrue(time.spacing <= 0.02f - NocturneFit.STEP && time.drawn() <= ROOM);
        assertTrue(set < 0);
        laid(false);
        look(time.view);
        assertEquals(0.02f, time.spacing, 0f);
        // A failure stops the fit alone, and gives the spacing back; Twitch's screen goes on.
        laid(true);
        look(time.view);
        assertTrue(time.spacing < 0.02f);
        when(time.view.getText()).thenThrow(new IllegalStateException("a view in a bad state"));
        look(time.view);
        assertTrue(Guard.failed(Features.INTERFACE_NOCTURNE));
        assertEquals(0.02f, time.spacing, 0f);
        // A spacing Twitch set since is left as it is.
        Switches.reset();
        FitBench.Text other = time("3:35:55");
        look(other.view);
        other.spacing = 0.01f;
        laid(false);
        look(other.view);
        assertEquals(0.01f, other.spacing, 0f);
    }

    @Test
    public void aFailureWhileGivingBackStillLeavesTwitchsScreenGoing() throws Exception {
        FitBench.Text time = time("3:35:55");
        look(time.view);
        assertTrue(time.spacing < 0);
        // The view can't even say its spacing: the fit stops, and the failure goes no further than Nocturne.
        when(time.view.getLetterSpacing()).thenThrow(new IllegalStateException("a view in a bad state"));
        look(time.view);
        assertTrue(Guard.failed(Features.INTERFACE_NOCTURNE));
    }

    @Test
    public void theTablesNamesTheAppLacksAreLeftOut() throws Exception {
        when(bench.resources.getIdentifier("subscribe_text", "id", FitBench.OWNER)).thenReturn(0);
        FitBench.Text button = button("Inscrever-se Inscrever-se", 640);
        FitBench.Text time = time("3:35:55");
        look(button.view, time.view);
        assertEquals(0, button.spacings);
        assertTrue(time.spacing < 0);
    }

    @Test
    public void aTextInCapitalsIsMeasuredAsDrawnAndDigitsAtTheWidestOfTheirScript() throws Exception {
        FitBench.Text text = time("follow");
        TransformationMethod caps = mock(TransformationMethod.class);
        when(caps.getTransformation("follow", text.view)).thenReturn("FOLLOW");
        when(text.view.getTransformationMethod()).thenReturn(caps);
        assertEquals("FOLLOW", NocturneFit.shown(text.view).toString());
        assertEquals("FOLLOW", NocturneFit.form(text.view));
        when(caps.getTransformation("follow", text.view)).thenReturn(null);
        assertEquals("", NocturneFit.shown(text.view).toString());
        text.text = null;
        assertEquals("", NocturneFit.shown(text.view).toString());
        assertEquals("4:44 x", NocturneFit.widestDigits("1:23 x", text.paint));
        assertEquals("Follow", NocturneFit.widestDigits("Follow", text.paint));
    }
}
