package io.github.sabopura.violatv.chat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;
import static org.mockito.Mockito.mockConstruction;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.drawable.ColorDrawable;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;
import io.github.sabopura.violatv.danmaku.Images;

/** chat.layers' strip: how the counts are tallied and ordered, and the strip over the live chat that shows them. */
public class StripTest {
    private final Context context = mock(Context.class);
    private final Configuration configuration = new Configuration();
    private final View list = mock(View.class);
    private final FrameLayout frame = mock(FrameLayout.class);
    private final List<View> children = new ArrayList<>();
    private MockedStatic<Images> images;

    @Before
    public void chat() {
        Switches.reset();
        Switches.set(Features.CHAT_LAYERS, true);
        Strip.forget();
        StreamerNotes.LISTS.clear();
        Resources resources = mock(Resources.class);
        DisplayMetrics metrics = new DisplayMetrics();
        metrics.density = 1f;
        when(resources.getDisplayMetrics()).thenReturn(metrics);
        when(resources.getConfiguration()).thenReturn(configuration);
        configuration.uiMode = Configuration.UI_MODE_NIGHT_YES;
        when(context.getResources()).thenReturn(resources);
        when(list.getContext()).thenReturn(context);
        when(list.getParent()).thenReturn(frame);
        when(list.isAttachedToWindow()).thenReturn(true);
        doAnswer(call -> children.add(call.getArgument(0))).when(frame).addView(any(View.class), any(ViewGroup.LayoutParams.class));
        when(frame.getChildCount()).thenAnswer(call -> children.size());
        when(frame.getChildAt(anyInt())).thenAnswer(call -> children.get((int) call.getArgument(0)));
        children.add(list);
        images = mockStatic(Images.class);
    }

    @After
    public void reset() {
        images.close();
        Strip.forget();
        StreamerNotes.LISTS.clear();
        Switches.reset();
    }

    private static LayerRule.Cheer cheer(String key) {
        return new LayerRule.Cheer(key, key.toUpperCase(), null);
    }

    private static void count(long at, String... keys) {
        for (String key : keys) Strip.count(cheer(key), at);
    }

    private static List<String> keys(Strip.Tally tally) {
        List<String> keys = new ArrayList<>();
        for (LayerRule.Cheer cheer : tally.cheers) keys.add(cheer.key);
        return keys;
    }

    @Test
    public void theMostCountedLeadAndKeepTheirPlacesForThreeSeconds() {
        count(0, "a", "b", "a", "c", "b", "a", "d", "e");
        Strip.Tally tally = Strip.tally(100);
        assertEquals(Arrays.asList("a", "b", "c", "d"), keys(tally));
        assertEquals(Arrays.asList(3, 2, 1, 1), tally.counts);
        assertEquals(1, tally.rest);
        count(1_000, "e", "e", "e", "e", "e");
        tally = Strip.tally(1_500);
        assertEquals("not three seconds yet", Arrays.asList("a", "b", "c", "d"), keys(tally));
        assertEquals(6, tally.rest);
        tally = Strip.tally(3_200);
        assertEquals(Arrays.asList("e", "a", "b", "c"), keys(tally));
        assertEquals(1, tally.rest);
        tally = Strip.tally(10_500);
        assertEquals("ten seconds on, only the later ones", Arrays.asList("e"), keys(tally));
        assertTrue(Strip.tally(20_000).empty());
        assertTrue(Strip.LOOKS.isEmpty());
    }

    @Test
    public void aChipThatEmptiesLeavesAndTheNextComesIn() {
        count(0, "a", "a", "b");
        Strip.tally(0);
        count(9_000, "c");
        Strip.Tally tally = Strip.tally(10_500);
        assertEquals(Arrays.asList("c"), keys(tally));
        for (int i = 0; i <= Strip.KEPT; i++) Strip.COUNTED.addLast(new Object[] {20_000L, "z"});
        count(20_000, "z");
        assertEquals(Strip.KEPT, Strip.COUNTED.size());
    }

    @Test
    public void theStripIsAddedOverTheListOnceThereIsSomethingToShow() {
        StreamerNotes.LISTS.put(list, Boolean.TRUE);
        Strip.show(true);
        assertEquals("nothing counted: no strip", 1, children.size());
        long now = System.currentTimeMillis();
        count(now, "a", "a", "b");
        assertEquals(2, children.size());
        Strip.Bar bar = (Strip.Bar) children.get(1);
        assertTrue(bar.shown);
        verify(list).setPadding(0, Strip.HEIGHT_DP, 0, 0);
        count(now, "b");
        Strip.show(true);
        assertEquals(1, children.stream().filter(child -> child instanceof Strip.Bar).count());
        Switches.set(Features.CHAT_LAYERS, false);
        Strip.show(true);
        assertFalse(bar.shown);
    }

    @Test
    public void aListElsewhereOrOffScreenGetsNoStrip() {
        View away = mock(View.class);
        when(away.getParent()).thenReturn(mock(ViewGroup.class));
        View hidden = mock(View.class);
        FrameLayout hiddenFrame = mock(FrameLayout.class);
        when(hidden.getParent()).thenReturn(hiddenFrame);
        StreamerNotes.LISTS.put(away, Boolean.TRUE);
        StreamerNotes.LISTS.put(hidden, Boolean.TRUE);
        count(System.currentTimeMillis(), "a");
        verify(hiddenFrame, never()).addView(any(View.class), any(ViewGroup.LayoutParams.class));
    }

    @Test
    public void chipsShowTheEmoteOrItsWordsAndTheCount() {
        Bitmap kappa = mock(Bitmap.class);
        images.when(() -> Images.get(anyString(), anyInt())).thenAnswer(call -> "kappa".equals(call.getArgument(0)) ? kappa : null);
        Strip.Bar bar = new Strip.Bar(context, list);
        long now = System.currentTimeMillis();
        Strip.count(new LayerRule.Cheer("emote:Kappa", "Kappa", "kappa"), now);
        Strip.count(new LayerRule.Cheer("emote:LUL", "LUL", "lul"), now);
        bar.render(now);
        assertTrue(bar.shown);
        assertEquals(Arrays.asList(1, 1), bar.shownCounts);
        Switches.set(Features.CHAT_EMOTES_AS_TEXT, true);
        bar.render(now);
        images.verify(() -> Images.get(anyString(), org.mockito.ArgumentMatchers.eq(Features.CHAT_LAYERS)), times(2));
        configuration.uiMode = Configuration.UI_MODE_NIGHT_NO;
        new Strip.Bar(context, list).render(now);
    }

    @Test
    public void theListsPaddingAndTheStreamersBarMoveAndComeBack() {
        Strip.Bar bar = spy(new Strip.Bar(context, list));
        View notes = mock(StreamerNotes.Bar.Card.class);
        children.add(notes);
        doReturn(frame).when(bar).getParent();
        when(list.getPaddingTop()).thenReturn(8);
        bar.place(true);
        verify(list).setPadding(0, 8 + Strip.HEIGHT_DP, 0, 0);
        verify(notes).setTranslationY(Strip.HEIGHT_DP);
        when(list.getPaddingTop()).thenReturn(8 + Strip.HEIGHT_DP);
        when(notes.getTranslationY()).thenReturn((float) Strip.HEIGHT_DP);
        bar.place(true);
        verify(list, times(1)).setPadding(anyInt(), anyInt(), anyInt(), anyInt());
        verify(notes, times(1)).setTranslationY(Strip.HEIGHT_DP);
        // Twitch set the list's padding again meanwhile: the strip adds to the new one.
        when(list.getPaddingTop()).thenReturn(12);
        bar.place(true);
        verify(list).setPadding(0, 12 + Strip.HEIGHT_DP, 0, 0);
        assertEquals(Integer.valueOf(12), bar.twitchTop);
        when(list.getPaddingTop()).thenReturn(8 + Strip.HEIGHT_DP);
        bar.twitchTop = 8;
        when(notes.getTranslationY()).thenReturn((float) Strip.HEIGHT_DP);
        bar.place(false);
        verify(list).setPadding(0, 8, 0, 0);
        verify(notes).setTranslationY(0);
        assertNull(bar.twitchTop);
        bar.place(true);
        when(list.getPaddingTop()).thenReturn(30);
        bar.place(false);
        verify(list, never()).setPadding(0, 30 - Strip.HEIGHT_DP, 0, 0);
        bar.place(false);
    }

    @Test
    public void chipsThatDoNotFitGiveTheirCountsToTheOthers() {
        Strip.Bar bar = spy(new Strip.Bar(context, list));
        long now = System.currentTimeMillis();
        count(now, "a", "a", "a", "b", "b", "c", "d");
        bar.render(now);
        View wide = mock(View.class);
        when(wide.getMeasuredWidth()).thenReturn(500);
        when(wide.getLayoutParams()).thenReturn(new ViewGroup.MarginLayoutParams(0, 0));
        View gone = mock(View.class);
        when(gone.getVisibility()).thenReturn(View.GONE);
        View plain = mock(View.class);
        when(plain.getLayoutParams()).thenReturn(new ViewGroup.LayoutParams(0, 0));
        doReturn(3).when(bar).getChildCount();
        doReturn(wide).when(bar).getChildAt(0);
        doReturn(gone).when(bar).getChildAt(1);
        doReturn(plain).when(bar).getChildAt(2);
        bar.fit(0);
        assertEquals("d, c and b leave (1 + 1 + 2); a stays", 4, bar.restCount);
        bar.fit(1_000);
        assertEquals("wider (turned, a Fold opened), they all come back", 0, bar.restCount);
        bar.fit(0);
        bar.onMeasure(0, 0);
        assertEquals("with no width given, all stay", 4, bar.restCount);
    }

    @Test
    public void takenOffTheScreenAndPutBackItCountsOnOrFolds() {
        // A spy copies the strip; its listeners still act on the strip itself ([real]).
        Strip.Bar real = new Strip.Bar(context, list);
        Strip.Bar bar = spy(real);
        ViewTreeObserver observer = mock(ViewTreeObserver.class);
        doReturn(observer).when(bar).getViewTreeObserver();
        ArgumentCaptor<Runnable> posted = ArgumentCaptor.forClass(Runnable.class);
        doReturn(true).when(bar).post(posted.capture());
        bar.onAttachedToWindow();
        verify(bar, never()).post(any());
        bar.onDetachedFromWindow();
        // Taken off the screen while it showed (the mini player, picture in picture, another screen), and put back.
        bar.shown = real.shown = true;
        count(System.currentTimeMillis(), "a");
        bar.onAttachedToWindow();
        posted.getValue().run();
        assertTrue("it counts on at once", real.shown);
        // Nothing counted in the last ten seconds: it folds, and the list's padding comes back.
        Strip.COUNTED.clear();
        bar.onAttachedToWindow();
        posted.getValue().run();
        assertFalse(real.shown);
    }

    /** A strip made for real (its constructor run), whose views Twitch's framework would give: mocked where asked. */
    private Strip.Bar made() {
        return mock(Strip.Bar.class, withSettings().useConstructor(context, list).defaultAnswer(CALLS_REAL_METHODS));
    }

    @Test
    public void theStreamersBarThatComesWhileTheStripShowsGoesUnderItAtTheNextFrame() {
        Strip.Bar bar = made();
        ViewTreeObserver observer = mock(ViewTreeObserver.class);
        doReturn(observer).when(bar).getViewTreeObserver();
        doReturn(frame).when(bar).getParent();
        bar.onAttachedToWindow();
        ArgumentCaptor<ViewTreeObserver.OnPreDrawListener> follow = ArgumentCaptor.forClass(ViewTreeObserver.OnPreDrawListener.class);
        verify(observer).addOnPreDrawListener(follow.capture());
        bar.shown = true;
        count(System.currentTimeMillis(), "a");
        // The streamer's bar comes while the strip shows, with nothing else changing: the next frame moves it under.
        View notes = mock(StreamerNotes.Bar.Card.class);
        children.add(notes);
        assertTrue(follow.getValue().onPreDraw());
        verify(notes).setTranslationY(Strip.HEIGHT_DP);
    }

    /** A chip [width] wide that keeps its visibility, as a real one would. */
    private static LinearLayout chip(int width) {
        LinearLayout chip = mock(LinearLayout.class);
        int[] visibility = {View.VISIBLE};
        when(chip.getVisibility()).thenAnswer(call -> visibility[0]);
        doAnswer(call -> visibility[0] = call.getArgument(0)).when(chip).setVisibility(anyInt());
        when(chip.getMeasuredWidth()).thenReturn(width);
        when(chip.getLayoutParams()).thenReturn(new ViewGroup.LayoutParams(0, 0));
        return chip;
    }

    @Test
    public void aStripGrownWiderTakesBackTheChipsANarrowerOneLeftOut() {
        Strip.Bar bar = spy(new Strip.Bar(context, list));
        long now = System.currentTimeMillis();
        count(now, "a", "a", "a", "b", "b", "c", "d");
        bar.render(now);
        List<View> line = new ArrayList<>();
        for (int i = 0; i < bar.shownCounts.size(); i++) {
            LinearLayout chip = chip(100);
            bar.chips.set(i, chip);
            line.add(chip);
        }
        doReturn(line.size()).when(bar).getChildCount();
        doAnswer(call -> line.get(call.getArgument(0))).when(bar).getChildAt(anyInt());
        bar.fit(250);
        assertEquals("c and d leave", Arrays.asList(View.VISIBLE, View.VISIBLE, View.GONE, View.GONE), visibilities(line));
        assertEquals(2, bar.restCount);
        bar.fit(1_000);
        assertEquals("wider (turned, a Fold opened), they come back", Arrays.asList(View.VISIBLE, View.VISIBLE, View.VISIBLE, View.VISIBLE), visibilities(line));
        assertEquals(0, bar.restCount);
        bar.onMeasure(0, 0);
        assertEquals("measured with no width given, none leave", Arrays.asList(View.VISIBLE, View.VISIBLE, View.VISIBLE, View.VISIBLE), visibilities(line));
        assertEquals(0, bar.restCount);
    }

    private static List<Integer> visibilities(List<View> views) {
        List<Integer> all = new ArrayList<>();
        for (View view : views) all.add(view.getVisibility());
        return all;
    }

    @Test
    public void talkBackReadsEachChipOnceAndTheOthersCountAndNoButton() {
        try (MockedConstruction<TextView> texts = mockConstruction(TextView.class);
             MockedConstruction<ImageView> pictures = mockConstruction(ImageView.class)) {
            Strip.Bar bar = made();
            verify(bar, never()).setClickable(true);
            assertTrue("it still takes the touches", bar.onTouchEvent(null));
            for (TextView count : bar.counts) verify(count).setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            for (ImageView image : bar.images) verify(image).setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            long now = System.currentTimeMillis();
            count(now, "a", "a", "a", "b", "b", "c", "d");
            bar.render(now);
            doReturn(4).when(bar).getChildCount();
            View wide = mock(View.class);
            when(wide.getMeasuredWidth()).thenReturn(500);
            when(wide.getLayoutParams()).thenReturn(new ViewGroup.LayoutParams(0, 0));
            doReturn(wide).when(bar).getChildAt(anyInt());
            bar.fit(0);
            ArgumentCaptor<CharSequence> said = ArgumentCaptor.forClass(CharSequence.class);
            verify(bar.rest).setContentDescription(said.capture());
            assertTrue("the +4 says what it is: " + said.getValue(), said.getValue().toString().matches("(ほかに 4|4 more)"));
        }
    }

    @Test
    public void aStripCanShowOverAChatListOnScreenOnly() {
        assertFalse(Strip.canShow());
        View away = mock(View.class);
        when(away.getParent()).thenReturn(mock(ViewGroup.class));
        StreamerNotes.LISTS.put(away, Boolean.TRUE);
        assertFalse(Strip.canShow());
        View hidden = mock(View.class);
        when(hidden.getParent()).thenReturn(mock(FrameLayout.class));
        StreamerNotes.LISTS.put(hidden, Boolean.TRUE);
        assertFalse("off the screen", Strip.canShow());
        StreamerNotes.LISTS.put(list, Boolean.TRUE);
        assertTrue(Strip.canShow());
    }

    @Test
    public void itTakesTheTouchesWithoutBeingAButton() {
        Strip.Bar bar = new Strip.Bar(context, list);
        assertTrue(bar.onTouchEvent(null));
        assertFalse(bar.isClickable());
    }

    @Test
    public void theStripFollowsTheSwitchEachFrameAndCountsEachSecond() {
        // A spy copies the strip; its listeners still act on the strip itself ([real]).
        Strip.Bar real = new Strip.Bar(context, list);
        Strip.Bar bar = spy(real);
        ViewTreeObserver observer = mock(ViewTreeObserver.class);
        doReturn(observer).when(bar).getViewTreeObserver();
        ArgumentCaptor<Runnable> ticks = ArgumentCaptor.forClass(Runnable.class);
        doReturn(true).when(bar).postDelayed(ticks.capture(), anyLong());
        bar.onAttachedToWindow();
        ArgumentCaptor<ViewTreeObserver.OnPreDrawListener> follow = ArgumentCaptor.forClass(ViewTreeObserver.OnPreDrawListener.class);
        verify(observer).addOnPreDrawListener(follow.capture());
        count(System.currentTimeMillis(), "a");
        bar.render(System.currentTimeMillis());
        ticks.getValue().run();
        assertTrue("each second it counts again", real.shown);
        assertTrue(follow.getValue().onPreDraw());
        assertTrue("on, it stays", real.shown);
        Switches.set(Features.CHAT_LAYERS, false);
        follow.getValue().onPreDraw();
        assertFalse(real.shown);
        follow.getValue().onPreDraw();
        bar.onDetachedFromWindow();
        verify(observer).removeOnPreDrawListener(follow.getValue());
    }

    @Test
    public void theBackgroundIsTheFirstPlainColourBehindTheList() {
        ColorDrawable glass = mock(ColorDrawable.class);
        when(glass.getColor()).thenReturn(0x80FFFFFF);
        ColorDrawable night = mock(ColorDrawable.class);
        when(night.getColor()).thenReturn(0xFF0C0B11);
        when(list.getBackground()).thenReturn(glass);
        when(frame.getBackground()).thenReturn(night);
        assertEquals(0xFF0C0B11, Strip.Bar.backgroundOf(list, 1));
        when(frame.getBackground()).thenReturn(null);
        assertEquals(1, Strip.Bar.backgroundOf(list, 1));
    }

    @Test
    public void theListClipsToPaddingAndMovesBelowATopOverlaySibling() {
        ViewGroup groupList = mock(ViewGroup.class);
        when(groupList.getContext()).thenReturn(context);
        when(groupList.getClipToPadding()).thenReturn(false);
        when(groupList.getPaddingTop()).thenReturn(8);
        LinearLayout wrap = mock(LinearLayout.class);
        FrameLayout main = mock(FrameLayout.class);
        View overlay = mock(View.class);
        when(overlay.getVisibility()).thenReturn(View.VISIBLE);
        when(overlay.getTop()).thenReturn(0);
        when(overlay.getBottom()).thenReturn(24);
        View gone = mock(View.class);
        when(gone.getVisibility()).thenReturn(View.GONE);
        when(frame.getParent()).thenReturn(wrap);
        when(wrap.getParent()).thenReturn(main);
        when(main.getChildCount()).thenReturn(3);
        when(main.getChildAt(0)).thenReturn(overlay);
        when(main.getChildAt(1)).thenReturn(gone);
        when(main.getChildAt(2)).thenReturn(wrap);
        Strip.Bar bar = spy(new Strip.Bar(context, groupList));
        doReturn(frame).when(bar).getParent();
        View notes = mock(StreamerNotes.Bar.Card.class);
        children.add(notes);
        bar.place(true);
        verify(bar).setTranslationY(24);
        verify(groupList).setPadding(0, 8 + 24 + Strip.HEIGHT_DP, 0, 0);
        verify(groupList).setClipToPadding(true);
        verify(notes).setTranslationY(24 + Strip.HEIGHT_DP);
        // Overlay grows while strip shows: cards() catches it on the next frame and moves strip + padding down.
        when(groupList.getPaddingTop()).thenReturn(8 + 24 + Strip.HEIGHT_DP);
        when(overlay.getBottom()).thenReturn(60);
        bar.cards(true);
        verify(bar).setTranslationY(60);
        verify(groupList).setPadding(0, 8 + 60 + Strip.HEIGHT_DP, 0, 0);
        // Hiding restores padding, clipToPadding, and translationY.
        when(groupList.getPaddingTop()).thenReturn(8 + 60 + Strip.HEIGHT_DP);
        bar.place(false);
        verify(bar).setTranslationY(0);
        verify(groupList).setPadding(0, 8, 0, 0);
        verify(groupList).setClipToPadding(false);
        // A list that already clipped to padding stays untouched.
        when(groupList.getClipToPadding()).thenReturn(true);
        bar.clip(true);
        bar.clip(false);
        verify(groupList, times(1)).setClipToPadding(true);
        verify(groupList, times(1)).setClipToPadding(false);
    }

    @Test
    public void aFailureStopsTheFeature() {
        Strip.safely(() -> {
            throw new IllegalStateException("broken");
        });
        assertTrue(Guard.failed(Features.CHAT_LAYERS));
    }
}
