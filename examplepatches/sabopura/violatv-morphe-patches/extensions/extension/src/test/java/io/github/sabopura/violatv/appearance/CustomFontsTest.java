package io.github.sabopura.violatv.appearance;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.text.LineBreaker;
import android.text.Editable;
import android.text.InputType;
import android.text.Layout;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.text.method.TransformationMethod;
import android.text.style.ImageSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.ReplacementSpan;
import android.text.style.ScaleXSpan;
import android.util.DisplayMetrics;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import io.github.sabopura.violatv.Fields;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

public class CustomFontsTest {
    private final Typeface twitch = mock(Typeface.class);
    private final Typeface chosen = mock(Typeface.class);
    private final Typeface emoji = mock(Typeface.class);
    private final TextView label = mock(TextView.class);
    private final Object previousRequest = Fields.read(CustomFonts.class, "requested");
    private Typeface shown = twitch;
    private TransformationMethod method;

    @Before
    public void start() {
        Switches.reset();
        Fields.write(CustomFonts.class, "requested", false);
        Switches.set(Features.INTERFACE_CUSTOM_FONTS, true);
        when(label.getTypeface()).thenAnswer(call -> shown);
        doAnswer(call -> shown = call.getArgument(0)).when(label).setTypeface(any());
        when(label.getTransformationMethod()).thenAnswer(call -> method);
        doAnswer(call -> method = call.getArgument(0)).when(label).setTransformationMethod(any());
    }

    @After
    public void stop() {
        Fields.write(CustomFonts.class, "requested", previousRequest);
        CustomFonts.restore();
        Switches.reset();
    }

    @Test
    public void aRecycledViewerLabelStillUsesFixedMetricsAsItOpensFromOnePixel() {
        when(label.getId()).thenReturn(41);
        when(label.getWidth()).thenReturn(1);
        try (MockedStatic<StageColors> ids = Mockito.mockStatic(StageColors.class)) {
            ids.when(() -> StageColors.id(null, "id", "viewers")).thenReturn(41);
            CustomFonts.walk(label, chosen, null);
            assertSame(twitch, shown);
            assertEquals(1, ((CustomFonts.Display) method).limit);
            when(label.getWidth()).thenReturn(122);
            CustomFonts.walk(label, chosen, null);
            assertEquals(122, ((CustomFonts.Display) method).limit);
        }
    }

    @Test
    public void lateMountedFeedTextUpdatesWithEitherFileAloneAndReleasesAnEmptyFeed() {
        try (MockedStatic<FontFiles> files = Mockito.mockStatic(FontFiles.class)) {
            assertFalse(CustomFonts.feed(label));
            files.when(() -> FontFiles.get(false)).thenReturn(chosen);
            assertTrue(CustomFonts.feed(label));
            assertSame(chosen, ((CustomFonts.Display) method).text);
            files.when(() -> FontFiles.get(false)).thenReturn(null);
            files.when(() -> FontFiles.get(true)).thenReturn(emoji);
            assertTrue(CustomFonts.feed(label));
            assertSame(null, ((CustomFonts.Display) method).text);
            assertSame(emoji, ((CustomFonts.Display) method).emoji);
            Switches.set(Features.INTERFACE_CUSTOM_FONTS, false);
            assertFalse(CustomFonts.feed(label));
        }
    }

    @Test
    public void layoutsDoNotReapplyAndPausingRestoresTheLatestTwitchStyle() {
        TransformationMethod original = mock(TransformationMethod.class);
        method = original;
        ViewGroup parent = mock(ViewGroup.class);
        when(parent.getChildCount()).thenReturn(1);
        when(parent.getChildAt(0)).thenReturn(label);
        CustomFonts.walk(parent, chosen, emoji);
        CustomFonts.walk(parent, chosen, emoji);
        assertSame(chosen, shown);
        assertTrue(method instanceof CustomFonts.Display);
        verify(label).setTypeface(chosen);
        verify(label).setTransformationMethod(any());

        Typeface rebound = mock(Typeface.class);
        shown = rebound;
        CustomFonts.walk(parent, chosen, emoji);
        assertSame(chosen, shown);
        Switches.pause(true);
        CustomFonts.look(null, parent);
        assertSame(rebound, shown);
        assertSame(original, method);
    }

    @Test
    public void eitherFileCanBeChangedOrRemovedWithoutOverwritingANewTwitchTransformation() {
        CustomFonts.walk(label, chosen, emoji);
        CustomFonts.walk(label, null, emoji);
        assertSame(twitch, shown);
        assertSame(emoji, ((CustomFonts.Display) method).emoji);
        CustomFonts.walk(label, chosen, twitch);
        assertSame(twitch, ((CustomFonts.Display) method).emoji);
        TransformationMethod newMethod = mock(TransformationMethod.class);
        method = newMethod;
        CustomFonts.restore();
        assertSame(newMethod, method);
        assertSame(twitch, shown);
    }

    @Test
    public void fixedLabelsUseTheChosenTextFaceEvenWithoutAnEmojiFile() {
        TransformationMethod before = method = mock(TransformationMethod.class);
        String value = "Following";
        when(before.getTransformation(value, label)).thenReturn(value);
        when(label.getId()).thenReturn(17);
        try (MockedStatic<StageColors> resources = Mockito.mockStatic(StageColors.class);
                MockedConstruction<SpannableStringBuilder> copies = mockConstruction(SpannableStringBuilder.class)) {
            resources.when(() -> StageColors.id(null, "id", "viewers")).thenReturn(17);
            CustomFonts.walk(label, chosen, null);
            CustomFonts.walk(label, chosen, null);
            assertSame(twitch, shown);  // reference metrics, never replace React's base
            verify(label).setTransformationMethod(any());
            assertTrue(method instanceof CustomFonts.Display);
            CharSequence display = method.getTransformation(value, label);
            assertSame(copies.constructed().get(0), display);
            ArgumentCaptor<CustomFonts.Face> face = ArgumentCaptor.forClass(CustomFonts.Face.class);
            verify(copies.constructed().get(0)).setSpan(face.capture(), eq(0), eq(value.length()),
                    eq(Spanned.SPAN_EXCLUSIVE_EXCLUSIVE));
            TextPaint paint = mock(TextPaint.class);
            face.getValue().updateDrawState(paint);
            face.getValue().updateMeasureState(paint);
            verify(paint, times(2)).setTypeface(chosen);
            CustomFonts.restore();
            assertSame(before, method);
            assertSame(twitch, shown);
        }
    }

    @Test
    public void finalFontWinsOverRichTextButSkipsTheEmoteAndKeepsRecycledContentCurrent() {
        String source = "a*B";
        Spanned rich = mock(Spanned.class);
        when(rich.length()).thenReturn(source.length());
        when(rich.getSpans(0, 3, CustomFonts.Face.class)).thenReturn(new CustomFonts.Face[0]);
        when(rich.nextSpanTransition(anyInt(), eq(3), eq(ReplacementSpan.class)))
                .thenAnswer(call -> (int) call.getArgument(0) + 1);
        when(rich.getSpans(0, 1, ReplacementSpan.class)).thenReturn(new ReplacementSpan[0]);
        when(rich.getSpans(1, 2, ReplacementSpan.class)).thenReturn(new ReplacementSpan[]{mock(ImageSpan.class)});
        when(rich.getSpans(2, 3, ReplacementSpan.class)).thenReturn(new ReplacementSpan[0]);
        CustomFonts.walk(label, chosen, null);
        try (MockedConstruction<SpannableStringBuilder> copies = mockConstruction(SpannableStringBuilder.class)) {
            CharSequence shown = method.getTransformation(rich, label);
            SpannableStringBuilder copy = copies.constructed().get(0);
            assertSame(copy, shown);
            verify(copy, times(2)).setSpan(any(), anyInt(), anyInt(), anyInt());
            verify(copy).setSpan(any(CustomFonts.Face.class), eq(0), eq(1), anyInt());
            verify(copy).setSpan(any(CustomFonts.Face.class), eq(2), eq(3), anyInt());
            assertSame(source, method.getTransformation(source, label));
            when(rich.getSpans(0, 3, CustomFonts.Face.class)).thenReturn(new CustomFonts.Face[]{new CustomFonts.Face(chosen)});
            assertSame(rich, method.getTransformation(rich, label));
            assertEquals(1, copies.constructed().size());
        }
    }

    @Test
    public void widerLabelsFitTheOriginalMeasureWithoutStretchingNarrowOnes() {
        String title = "ライブ";
        TextPaint paint = mock(TextPaint.class);
        when(label.getPaint()).thenReturn(paint);
        SpannableStringBuilder longer = mock(SpannableStringBuilder.class);
        SpannableStringBuilder shorter = mock(SpannableStringBuilder.class);
        List<Float> scales = new ArrayList<>();
        try (MockedStatic<Layout> layout = Mockito.mockStatic(Layout.class);
                MockedConstruction<RelativeSizeSpan> size = mockConstruction(RelativeSizeSpan.class,
                        (span, args) -> scales.add((Float) args.arguments().get(0)));
                MockedConstruction<ScaleXSpan> width = mockConstruction(ScaleXSpan.class,
                        (span, args) -> scales.add((Float) args.arguments().get(0)))) {
            layout.when(() -> Layout.getDesiredWidth(title, paint)).thenReturn(102f);
            layout.when(() -> Layout.getDesiredWidth(longer, paint)).thenReturn(155f);
            layout.when(() -> Layout.getDesiredWidth(shorter, paint)).thenReturn(89f);
            CustomFonts.fit(label, title, longer, 0);
            CustomFonts.fit(label, title, shorter, 0);
            assertEquals(2, scales.size());
            assertTrue(scales.get(0) >= .86f);
            assertEquals(101f, scales.get(0) * scales.get(1) * 155f, .01f);
            verify(longer).setSpan(eq(size.constructed().get(0)), eq(0), eq(3), anyInt());
            verify(longer).setSpan(eq(width.constructed().get(0)), eq(0), eq(3), anyInt());
            verify(shorter, never()).setSpan(any(), anyInt(), anyInt(), anyInt());
            CustomFonts.fit(label, title, shorter, 78);
            assertEquals(77f, scales.get(2) * scales.get(3) * 89f, .01f);
            verify(shorter).removeSpan(width.constructed().get(1));
            assertTrue(scales.get(4) < scales.get(3));
        }
    }

    @Test
    public void skipsTextEntryAndPasswordsIncludingVisiblePasswordWithFlags() {
        EditText input = mock(EditText.class);
        CustomFonts.walk(input, chosen, emoji);
        verify(input, never()).setTypeface(any());
        verify(input, never()).setTransformationMethod(any());
        for (int type : new int[] {InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD,
                InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD}) {
            when(label.getInputType()).thenReturn(type);
            CustomFonts.walk(label, chosen, emoji);
        }
        verify(label, never()).setTypeface(any());
        verify(label, never()).setTransformationMethod(any());
    }

    @Test
    public void shapesCompleteGraphemesWithoutChangingOrdinaryDigitsAndTextSymbols() {
        String source = "A1 日本語 ☕ 1️⃣ #⃣ ©️ 👨‍👩‍👧‍👦 🏳️‍🌈 👋🏾 🇯🇵 ☝🏼 ❤︎";
        List<String> clusters = new ArrayList<>();
        try (MockedConstruction<SpannableStringBuilder> built = mockConstruction(SpannableStringBuilder.class,
                (builder, args) -> doAnswer(call -> {
                    clusters.add(source.substring(call.getArgument(1), call.getArgument(2)));
                    return null;
                }).when(builder).setSpan(any(CustomFonts.Face.class), anyInt(), anyInt(), eq(Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)))) {
            CharSequence styled = CustomFonts.styled(source, null, emoji);
            assertSame(built.constructed().get(0), styled);
            assertEquals(List.of("☕", "1️⃣", "#⃣", "©️", "👨‍👩‍👧‍👦", "🏳️‍🌈", "👋🏾", "🇯🇵", "☝🏼"), clusters);
        }
    }

    @Test
    public void theDisplayCopySkipsImagesAndUsesTheSameFaceToMeasureAndDraw() {
        Spanned line = mock(Spanned.class);
        String source = "😄😄";
        when(line.length()).thenReturn(source.length());
        when(line.getSpans(0, 4, CustomFonts.Face.class)).thenReturn(new CustomFonts.Face[0]);
        when(line.toString()).thenReturn(source);
        when(line.charAt(anyInt())).thenAnswer(call -> source.charAt(call.getArgument(0)));
        when(line.getSpans(0, 2, ReplacementSpan.class)).thenReturn(new ReplacementSpan[]{mock(ImageSpan.class)});
        when(line.getSpans(2, 4, ReplacementSpan.class)).thenReturn(new ReplacementSpan[0]);
        try (MockedConstruction<SpannableStringBuilder> built = mockConstruction(SpannableStringBuilder.class)) {
            CharSequence styled = CustomFonts.styled(line, null, emoji);
            SpannableStringBuilder copy = built.constructed().get(0);
            assertSame(copy, styled);
            verify(copy, times(1)).setSpan(any(), anyInt(), anyInt(), anyInt());
            ArgumentCaptor<CustomFonts.Face> face = ArgumentCaptor.forClass(CustomFonts.Face.class);
            verify(copy).setSpan(face.capture(), eq(2), eq(4), eq(Spanned.SPAN_EXCLUSIVE_EXCLUSIVE));
            TextPaint paint = mock(TextPaint.class);
            face.getValue().updateMeasureState(paint);
            face.getValue().updateDrawState(paint);
            verify(paint, times(2)).setTypeface(emoji);
        }
    }

    @Test
    public void flyingEmojiUseTheMeasuredSpanAndRestoreTheCanvasAfterBothPasses() {
        Paint fill = mock(Paint.class);
        Paint stroke = mock(Paint.class);
        TextPaint ink = mock(TextPaint.class);
        Canvas canvas = mock(Canvas.class);
        when(canvas.save()).thenReturn(42);
        StaticLayout layout = mock(StaticLayout.class);
        when(layout.getPaint()).thenReturn(ink);
        when(layout.getLineBaseline(0)).thenReturn(31);
        when(layout.getLineLeft(0)).thenReturn(2f);
        StaticLayout.Builder builder = mock(StaticLayout.Builder.class, Mockito.RETURNS_SELF);
        when(builder.build()).thenReturn(layout);
        try (MockedStatic<FontFiles> files = Mockito.mockStatic(FontFiles.class, Mockito.CALLS_REAL_METHODS);
             MockedConstruction<SpannableStringBuilder> copies = mockConstruction(SpannableStringBuilder.class);
             MockedStatic<Layout> metrics = Mockito.mockStatic(Layout.class);
             MockedStatic<StaticLayout.Builder> lines = Mockito.mockStatic(StaticLayout.Builder.class)) {
            files.when(() -> FontFiles.get(true)).thenReturn(emoji);
            assertSame(null, CustomFonts.emojiLine("GG 123", fill));
            metrics.when(() -> Layout.getDesiredWidth(any(CharSequence.class), any(TextPaint.class))).thenReturn(119.5f);
            lines.when(() -> StaticLayout.Builder.obtain(any(), eq(0), anyInt(), any(), eq(121))).thenReturn(builder);
            CustomFonts.EmojiLine mixed = CustomFonts.emojiLine("GG 🔥", fill);
            assertEquals(119.5f, mixed.width, 0);
            ArgumentCaptor<CustomFonts.Face> applied = ArgumentCaptor.forClass(CustomFonts.Face.class);
            verify(copies.constructed().get(0)).setSpan(applied.capture(), eq(3), eq(5), anyInt());
            applied.getValue().updateMeasureState(ink);
            verify(ink).setTypeface(emoji);
            mixed.draw(canvas, 12, 75, stroke, fill);
            verify(canvas).translate(10f, 44f);
            verify(ink).set(stroke);
            verify(ink).set(fill);
            verify(layout, times(2)).draw(canvas);
            verify(canvas).restoreToCount(42);
            Switches.set(Features.INTERFACE_CUSTOM_FONTS, false);
            assertSame(null, CustomFonts.emojiLine("GG 🔥", fill));
            verify(builder).build();
        }
    }

    @Test
    public void switchingOffStopsEmojiStylingBeforeTheNextLayout() {
        String source = "😀";
        CustomFonts.Display wrapper = new CustomFonts.Display(null, null, emoji, -1);
        try (MockedConstruction<SpannableStringBuilder> built = mockConstruction(SpannableStringBuilder.class)) {
            CharSequence styled = wrapper.getTransformation(source, label);
            assertSame(built.constructed().get(0), styled);
            Switches.set(Features.INTERFACE_CUSTOM_FONTS, false);
            assertSame(source, wrapper.getTransformation(source, label));
            assertEquals(1, built.constructed().size());
        }
    }

    @Test
    public void delegatesExistingTransformAndKeepsMutableAndPlainTextAsIs() {
        String plain = "hello 世界";
        TransformationMethod previous = mock(TransformationMethod.class);
        when(previous.getTransformation(plain, label)).thenReturn("HELLO 世界");
        CustomFonts.Display wrapped = new CustomFonts.Display(previous, null, emoji, -1);
        assertEquals("HELLO 世界", wrapped.getTransformation(plain, label));
        wrapped.onFocusChanged(label, plain, false, 0, null);
        verify(previous).onFocusChanged(label, plain, false, 0, null);
        Editable editable = mock(Editable.class);
        assertSame(editable, new CustomFonts.Display(null, null, emoji, -1).getTransformation(editable, label));
        assertSame(plain, CustomFonts.styled(plain, null, emoji));
    }

    @Test public void navigationUsesItsSlotAndPlayerTimesKeepTwitchMetrics() {
        Resources resources = mock(Resources.class);
        DisplayMetrics metrics = new DisplayMetrics();
        metrics.density = 2;
        when(resources.getDisplayMetrics()).thenReturn(metrics);
        when(label.getResources()).thenReturn(resources);
        ViewGroup container = mock(ViewGroup.class), tab = mock(ViewGroup.class);
        when(container.getId()).thenReturn(19);
        when(container.getParent()).thenReturn(tab);
        when(tab.getWidth()).thenReturn(210);
        try (MockedStatic<StageColors> ids = Mockito.mockStatic(StageColors.class)) {
            ids.when(() -> StageColors.id(null, "id", "navigation_bar_item_small_label_view")).thenReturn(21);
            ids.when(() -> StageColors.id(null, "id", "navigation_bar_item_large_label_view")).thenReturn(22);
            ids.when(() -> StageColors.id(null, "id", "navigation_bar_item_content_container")).thenReturn(19);
            ids.when(() -> StageColors.id(null, "id", "stream_stats_text")).thenReturn(31);
            ids.when(() -> StageColors.id(null, "id", "current_position_text")).thenReturn(32);
            ids.when(() -> StageColors.id(null, "id", "duration_text")).thenReturn(33);
            when(label.getId()).thenReturn(21);
            CustomFonts.walk(label, chosen, null);
            assertEquals(0, ((CustomFonts.Display) method).limit);
            when(label.getParent()).thenReturn(container);
            for (int id : new int[] {21, 22, 31, 32, 33}) {
                when(label.getId()).thenReturn(id);
                CustomFonts.walk(label, chosen, null);
                assertSame(twitch, shown);
                assertEquals(id < 30 ? 186 : 0, ((CustomFonts.Display) method).limit);
                assertSame(chosen, ((CustomFonts.Display) method).text);
            }
            when(label.getId()).thenReturn(48);
            CustomFonts.walk(label, chosen, null);
            assertSame(chosen, shown);
        }
    }

    private void loadOnWorker(Context screen, boolean broken) throws Exception {
        Context app = mock(Context.class);
        when(screen.getApplicationContext()).thenReturn(app);
        CompletableFuture<Thread> loading = new CompletableFuture<>();
        when(app.getNoBackupFilesDir()).thenAnswer(call -> {
            loading.complete(Thread.currentThread());
            if (broken) throw new IllegalStateException("storage lost");
            return null;
        });
        CustomFonts.look(screen, label);
        Thread worker = loading.get(5, TimeUnit.SECONDS);
        assertNotSame(Thread.currentThread(), worker);
        worker.join(5000);
        assertFalse(worker.isAlive());
        verify(screen, never()).getNoBackupFilesDir();
    }

    @Test public void repeatedLayoutsShareOneLoadAndRestoreTextAfterFailure() throws Exception {
        Context screen = mock(Context.class);
        loadOnWorker(screen, false);
        assertFalse(Guard.failed(Features.INTERFACE_CUSTOM_FONTS));
        try (MockedStatic<FontFiles> files = Mockito.mockStatic(FontFiles.class)) {
            files.when(() -> FontFiles.get(false)).thenReturn(chosen);
            CustomFonts.look(screen, label);
            assertSame(chosen, shown);
            files.when(() -> FontFiles.get(false)).thenThrow(new IllegalStateException("invalidated"));
            CustomFonts.look(screen, label);
            assertTrue(Guard.failed(Features.INTERFACE_CUSTOM_FONTS));
            assertSame(twitch, shown);
        }
        verify(screen).getApplicationContext();
    }

    @Test public void storageFailureStopsTheWorkerWithoutReplacingTheOriginalFace() throws Exception {
        loadOnWorker(mock(Context.class), true);
        assertTrue(Guard.failed(Features.INTERFACE_CUSTOM_FONTS));
        assertSame(twitch, shown);
    }

    @Test public void failedWatchDoesNotLeaveTheFeatureActive() {
        Mockito.doThrow(new IllegalStateException("detached")).when(label).addOnAttachStateChangeListener(any());
        CustomFonts.watch(label);
        assertTrue(Guard.failed(Features.INTERFACE_CUSTOM_FONTS));
        assertFalse(CustomFonts.feed(label));
    }

    @Test public void feedAndCanvasFallBackWhenTheEmojiSlotIsUnavailable() {
        try (MockedStatic<FontFiles> files = Mockito.mockStatic(FontFiles.class)) {
            files.when(() -> FontFiles.get(true)).thenThrow(new IllegalStateException("slot missing"));
            assertFalse(CustomFonts.feed(label));
            assertTrue(Guard.failed(Features.INTERFACE_CUSTOM_FONTS));
            Switches.unfail(Features.INTERFACE_CUSTOM_FONTS);
            assertNull(CustomFonts.emojiLine("🙂", mock(Paint.class)));
            assertTrue(Guard.failed(Features.INTERFACE_CUSTOM_FONTS));
        }
    }

    @Test public void failedStylingKeepsTheHostTransformationAndStopsChangingLineBreaks() {
        CustomFonts.wrap(label);
        Spanned value = mock(Spanned.class);
        when(value.length()).thenThrow(new IllegalStateException("span removed"));
        TransformationMethod original = mock(TransformationMethod.class);
        when(original.getTransformation("input", label)).thenReturn(value);
        CustomFonts.Display display = new CustomFonts.Display(original, chosen, emoji, 40);
        assertSame(value, display.getTransformation("input", label));
        assertTrue(Guard.failed(Features.INTERFACE_CUSTOM_FONTS));
        CustomFonts.wrap(label);
        verify(label).setBreakStrategy(LineBreaker.BREAK_STRATEGY_BALANCED);
    }
}
