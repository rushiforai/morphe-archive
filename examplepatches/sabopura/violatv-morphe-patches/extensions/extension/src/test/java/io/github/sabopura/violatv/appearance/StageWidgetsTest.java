package io.github.sabopura.violatv.appearance;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.RETURNS_SELF;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

import android.animation.ValueAnimator;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.pm.ApplicationInfo;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewPropertyAnimator;
import android.view.Window;
import android.widget.LinearLayout;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

import io.github.sabopura.violatv.Fields;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.MemoryPreferences;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.core.Switches;
import io.github.sabopura.violatv.playback.Tools;

/** Clear Stage's buttons (their face, press and words) and its More sheet (its cards, its taps, Edit pins). */
public class StageWidgetsTest {
    private final Context context = mock(Context.class);
    private final Resources resources = mock(Resources.class);
    private MockedStatic<Tools> tools;
    private MockedStatic<TextUtils> textUtils;
    private Object preferencesBefore;
    private Locale localeBefore;

    @Before
    public void start() {
        Switches.reset();
        localeBefore = Locale.getDefault();
        Locale.setDefault(Locale.ENGLISH);
        ids().clear();
        preferencesBefore = Fields.read(Settings.class, "preferences");
        Fields.write(Settings.class, "preferences", new MemoryPreferences());
        DisplayMetrics metrics = new DisplayMetrics();
        metrics.density = 2.5f;
        when(resources.getDisplayMetrics()).thenReturn(metrics);
        when(context.getResources()).thenReturn(resources);
        when(context.getPackageName()).thenReturn("tv.twitch.android.app");
        when(context.getApplicationInfo()).thenReturn(new ApplicationInfo());
        tools = mockStatic(Tools.class);
        tools.when(() -> Tools.title(anyString())).thenAnswer(call -> "T " + call.getArgument(0));
        textUtils = mockStatic(TextUtils.class);
        textUtils.when(() -> TextUtils.equals(any(), any())).thenAnswer(call -> Objects.equals(call.getArgument(0), call.getArgument(1)));
        textUtils.when(() -> TextUtils.ellipsize(any(), any(), anyFloat(), any())).thenAnswer(call -> call.getArgument(0));
    }

    @After
    public void stop() {
        tools.close();
        textUtils.close();
        Fields.write(Settings.class, "preferences", preferencesBefore);
        Switches.reset();
        ids().clear();
        Locale.setDefault(localeBefore);
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Integer> ids() {
        return (Map<String, Integer>) Fields.read(StageColors.class, "IDS");
    }

    private StageButton button(int kind) {
        StageButton made = spy(new StageButton(context, kind, new StageColors(context)));
        doReturn(resources).when(made).getResources();
        doReturn(120).when(made).getWidth();
        doReturn(120).when(made).getHeight();
        return made;
    }

    /** The sizes [kind]'s button sets its words in, at a font scale of [scale]. */
    private float[] wordSizes(int kind, float scale) {
        resources.getDisplayMetrics().scaledDensity = 2.5f * scale;
        try (MockedConstruction<android.text.TextPaint> paints = mockConstruction(android.text.TextPaint.class)) {
            new StageButton(context, kind, new StageColors(context));
            java.util.List<Float> sizes = paints.constructed().stream()
                    .flatMap(paint -> org.mockito.Mockito.mockingDetails(paint).getInvocations().stream())
                    .filter(call -> call.getMethod().getName().equals("setTextSize"))
                    .map(call -> (Float) call.getArgument(0)).collect(java.util.stream.Collectors.toList());
            // The name's, then the state's.
            assertEquals(2, sizes.size());
            return new float[] {sizes.get(0), sizes.get(1)};
        }
    }

    @Test
    public void theWordsGrowWithTheFontSizeUpToATimesAndAFifth() {
        // Android's font at 100%: the words are their own size.
        assertEquals(11.5f * 2.5f, wordSizes(StageButton.THUMB, 1)[0], 0.01f);
        assertEquals(12.5f * 2.5f, wordSizes(StageButton.THUMB, 1)[1], 0.01f);
        // At 110% they grow with it; at 200% they stop at 1.2 times, so they stay inside the face.
        assertEquals(11.5f * 2.5f * 1.1f, wordSizes(StageButton.THUMB, 1.1f)[0], 0.01f);
        assertEquals(14f * 2.5f * 1.2f, wordSizes(StageButton.CARD, 2)[0], 0.01f);
        assertEquals(12.5f * 2.5f * 1.2f, wordSizes(StageButton.CARD, 2)[1], 0.01f);
    }

    @Test
    public void aButtonSaysWhatItIsAndRedrawsOnlyWhenThatChanges() {
        StageButton thumb = button(StageButton.THUMB);
        assertTrue(thumb.show(Tools.SLEEP, "Sleep", "15 min left", false, null));
        assertEquals(Tools.SLEEP, thumb.tool());
        verify(thumb).setContentDescription("Sleep");
        assertFalse(thumb.show(Tools.SLEEP, "Sleep", "15 min left", false, null));
        assertTrue(thumb.show(Tools.DANMAKU, "Danmaku", "On", true, null));
        verify(thumb).setContentDescription("Danmaku, On");
        StageButton card = button(StageButton.CARD);
        card.show(Tools.RELOAD, "Reload", "Now", false, true);
        verify(card).setContentDescription("Reload, Now, pinned");
        card.show(Tools.RELOAD, "Reload", "Now", false, false);
        verify(card).setContentDescription("Reload, Now, tap to pin");
        card.show(Tools.LOCK, "Lock", null, false, null);
        verify(card).setContentDescription("Lock");
        assertEquals("android.widget.Button", card.getAccessibilityClassName());
    }

    @Test
    public void everyKindOfButtonDraws() {
        Canvas canvas = mock(Canvas.class);
        StageButton thumb = button(StageButton.THUMB);
        thumb.show(Tools.RELOAD, "Reload", "Now", false, null);
        thumb.onDraw(canvas);
        StageButton tile = button(StageButton.TILE);
        tile.show(Tools.QUALITY, "Quality", null, false, null);
        tile.onDraw(canvas);
        StageButton card = button(StageButton.CARD);
        card.show(Tools.SLEEP, "Sleep", "Off", false, true);
        card.onDraw(canvas);
        card.show(Tools.SLEEP, "Sleep", null, false, null);
        card.onDraw(canvas);
        verify(canvas, atLeastOnce()).drawRoundRect(any(RectF.class), anyFloat(), anyFloat(), any(Paint.class));
        verify(canvas, atLeastOnce()).drawText(anyString(), anyFloat(), anyFloat(), any(Paint.class));
        assertTrue(thumb.verifyDrawable((android.graphics.drawable.Drawable) read(thumb, "icon")));
        assertTrue(thumb.verifyDrawable((android.graphics.drawable.Drawable) read(thumb, "pin")));
        assertFalse(thumb.verifyDrawable(mock(android.graphics.drawable.Drawable.class)));
    }

    @Test
    public void whatAToolIsSetToTakesTwoLinesWhenOneIsTooShort() {
        // Q8-9: "1080p60 (source)" was cut to "1080p60 (s…" on the sheet's card. Here a letter is 10px wide.
        android.text.TextPaint paint = mock(android.text.TextPaint.class);
        when(paint.measureText(anyString())).thenAnswer(call -> 10f * ((String) call.getArgument(0)).length());
        when(paint.breakText(anyString(), org.mockito.ArgumentMatchers.anyBoolean(), anyFloat(), org.mockito.ArgumentMatchers.isNull()))
                .thenAnswer(call -> Math.min(((String) call.getArgument(0)).length(), (int) ((float) call.getArgument(2) / 10)));
        assertArrayEquals(new String[] {"1080p60", "(source)"}, StageButton.twoLines("1080p60 (source)", paint, 100));
        assertArrayEquals(new String[] {"Off"}, StageButton.twoLines("Off", paint, 100));
        // Words without spaces break where the room ends.
        assertArrayEquals(new String[] {"abcdefghij", "klmno"}, StageButton.twoLines("abcdefghijklmno", paint, 100));
        // Drawn in two lines on the card.
        Canvas canvas = mock(Canvas.class);
        StageButton card = button(StageButton.CARD);
        try (MockedStatic<StageButton> lines = mockStatic(StageButton.class, CALLS_REAL_METHODS)) {
            lines.when(() -> StageButton.twoLines(anyString(), any(), anyFloat())).thenReturn(new String[] {"1080p60", "(source)"});
            card.show(Tools.QUALITY, "Quality", "1080p60 (source)", false, null);
            card.onDraw(canvas);
        }
        verify(canvas).drawText(org.mockito.ArgumentMatchers.eq("1080p60"), anyFloat(), anyFloat(), any(Paint.class));
        verify(canvas).drawText(org.mockito.ArgumentMatchers.eq("(source)"), anyFloat(), anyFloat(), any(Paint.class));
    }

    @Test
    public void aNameTooLongForTheFaceIsDrawnSmallerDownToItsSizeAt100Percent() {
        // Q8-9: "再読み込み" was cut to "再読み…" with Android's font at 130%.
        resources.getDisplayMetrics().scaledDensity = 2.5f * 1.3f;
        try (MockedConstruction<android.text.TextPaint> paints = mockConstruction(android.text.TextPaint.class, (paint, made) -> {
            when(paint.measureText(anyString())).thenReturn(1000f);
            when(paint.getTextSize()).thenReturn(42f);
        })) {
            StageButton card = spy(new StageButton(context, StageButton.CARD, new StageColors(context)));
            doReturn(resources).when(card).getResources();
            doReturn(120).when(card).getWidth();
            doReturn(120).when(card).getHeight();
            card.show(Tools.RELOAD, "再読み込み", "今すぐ", false, null);
            card.onDraw(mock(Canvas.class));
            android.text.TextPaint name = paints.constructed().get(0);
            org.mockito.InOrder order = org.mockito.Mockito.inOrder(name);
            order.verify(name).setTextSize(14f * 2.5f);
            order.verify(name).setTextSize(42f);
        }
    }

    @Test
    public void aNameALittleTooLongIsDrawnJustSmallEnough() {
        // Q12-R6: the test above clamps at the size at 100%; here the name needs 88 px of the face's 80 (120 less the
        // insets and sides, 2 x 8 dp at 2.5): it is drawn at 80/88 of its size, not at the smallest.
        resources.getDisplayMetrics().scaledDensity = 2.5f * 1.3f;
        try (MockedConstruction<android.text.TextPaint> paints = mockConstruction(android.text.TextPaint.class, (paint, made) -> {
            when(paint.measureText(anyString())).thenReturn(88f);
            when(paint.getTextSize()).thenReturn(42f);
        })) {
            StageButton card = spy(new StageButton(context, StageButton.CARD, new StageColors(context)));
            doReturn(resources).when(card).getResources();
            doReturn(120).when(card).getWidth();
            doReturn(120).when(card).getHeight();
            card.show(Tools.RELOAD, "再読み込み", null, false, null);
            card.onDraw(mock(Canvas.class));
            android.text.TextPaint name = paints.constructed().get(0);
            org.mockito.InOrder order = org.mockito.Mockito.inOrder(name);
            order.verify(name).setTextSize(42f * 80f / 88f);
            order.verify(name).setTextSize(42f);
        }
    }

    @Test
    public void bothLinesOfWhatAToolIsSetToShowAtOneSize() {
        // Q12-R8: a second line still too long was shrunk alone, under a first line at full size. A letter here is half
        // the text's size wide; the room is 100 px.
        float[] size = {15f};
        android.text.TextPaint paint = mock(android.text.TextPaint.class);
        when(paint.getTextSize()).thenAnswer(call -> size[0]);
        doAnswer(call -> size[0] = call.getArgument(0)).when(paint).setTextSize(anyFloat());
        when(paint.measureText(anyString())).thenAnswer(call -> ((String) call.getArgument(0)).length() * size[0] / 2);
        when(paint.breakText(anyString(), org.mockito.ArgumentMatchers.anyBoolean(), anyFloat(), org.mockito.ArgumentMatchers.isNull()))
                .thenAnswer(call -> Math.min(((String) call.getArgument(0)).length(), (int) ((float) call.getArgument(2) / (size[0] / 2))));
        String detail = "aaaaaaaaaa bbbbbbbbbbbbbb";
        assertArrayEquals(new String[] {"aaaaaaaaaa", "bbbbbbbbbbbbbb"}, StageButton.fitDetail(detail, paint, 100, 12.5f));
        assertEquals("both lines at the size the longer one fits", 15f * 100 / 105, size[0], 0.001f);
        // Down to the smallest, and no further.
        size[0] = 15f;
        StageButton.fitDetail("aaaaaaaaaa bbbbbbbbbbbbbbbbbbbbbbbbbbbbbb", paint, 100, 12.5f);
        assertEquals(12.5f, size[0], 0.001f);
        // What fits keeps its size.
        size[0] = 15f;
        assertArrayEquals(new String[] {"Off"}, StageButton.fitDetail("Off", paint, 100, 12.5f));
        assertEquals(15f, size[0], 0);
    }

    @Test
    public void aPressShrinksTheFaceAndTicks() {
        StageButton thumb = button(StageButton.THUMB);
        MotionEvent down = mock(MotionEvent.class);
        when(down.getActionMasked()).thenReturn(MotionEvent.ACTION_DOWN);
        MotionEvent up = mock(MotionEvent.class);
        when(up.getActionMasked()).thenReturn(MotionEvent.ACTION_UP);
        MotionEvent cancel = mock(MotionEvent.class);
        when(cancel.getActionMasked()).thenReturn(MotionEvent.ACTION_CANCEL);
        MotionEvent move = mock(MotionEvent.class);
        when(move.getActionMasked()).thenReturn(MotionEvent.ACTION_MOVE);
        // Android's animations off: the press shows at once.
        thumb.onTouchEvent(down);
        assertEquals(1f, (float) read(thumb, "press"), 0);
        thumb.onTouchEvent(move);
        thumb.onTouchEvent(up);
        assertEquals(0f, (float) read(thumb, "press"), 0);
        thumb.performClick();
        verify(thumb).performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
        try (MockedStatic<ValueAnimator> animators = mockStatic(ValueAnimator.class)) {
            ValueAnimator easing = mock(ValueAnimator.class);
            animators.when(ValueAnimator::areAnimatorsEnabled).thenReturn(true);
            animators.when(() -> ValueAnimator.ofFloat(any(float[].class))).thenReturn(easing);
            thumb.onTouchEvent(down);
            verify(easing).setDuration(120);
            verify(easing).start();
            ArgumentCaptor<ValueAnimator.AnimatorUpdateListener> step = ArgumentCaptor.forClass(ValueAnimator.AnimatorUpdateListener.class);
            verify(easing).addUpdateListener(step.capture());
            ValueAnimator at = mock(ValueAnimator.class);
            when(at.getAnimatedValue()).thenReturn(0.5f);
            thumb.pressed(at);
            assertEquals(0.5f, (float) read(thumb, "press"), 0);
            thumb.onTouchEvent(cancel);
            verify(easing).cancel();
            thumb.onDetachedFromWindow();
            assertEquals(0f, (float) read(thumb, "press"), 0);
        }
        StageButton still = button(StageButton.THUMB);
        still.onDetachedFromWindow();
    }

    private static Object read(Object owner, String name) {
        for (Class<?> type = owner.getClass(); type != null; type = type.getSuperclass()) {
            try {
                java.lang.reflect.Field field = type.getDeclaredField(name);
                field.setAccessible(true);
                return field.get(owner);
            } catch (NoSuchFieldException next) {
                // Look in the class it extends (a spy extends the class it spies on).
            } catch (IllegalAccessException blocked) {
                throw new AssertionError(blocked);
            }
        }
        throw new AssertionError("no field " + name);
    }

    /** The sheet with its window, its layouts' animations and their posts working as Android's would. */
    private static final class Sheet implements AutoCloseable {
        final MockedConstruction<Dialog> dialogs;
        final MockedConstruction<LinearLayout> layouts;
        final Window window = mock(Window.class);
        final ViewPropertyAnimator animator = mock(ViewPropertyAnimator.class, withSettings().defaultAnswer(RETURNS_SELF));

        Sheet() {
            dialogs = mockConstruction(Dialog.class, (dialog, made) -> when(dialog.getWindow()).thenReturn(window));
            layouts = mockConstruction(LinearLayout.class, (layout, made) -> {
                when(layout.animate()).thenReturn(animator);
                when(layout.post(any(Runnable.class))).thenAnswer(call -> {
                    ((Runnable) call.getArgument(0)).run();
                    return true;
                });
            });
        }

        /** The dialog of the sheet made last. */
        Dialog dialog() {
            return dialogs.constructed().get(dialogs.constructed().size() - 1);
        }

        @Override
        public void close() {
            dialogs.close();
            layouts.close();
        }
    }

    @Test
    public void theSheetListsTheToolsThatCanBeUsedWithThePinsMarked() {
        for (String tool : new String[] {Tools.QUALITY, Tools.RELOAD, Tools.SLEEP, Tools.DANMAKU, Tools.SPEED}) {
            tools.when(() -> Tools.available(tool)).thenReturn(true);
        }
        Runnable closed = mock(Runnable.class);
        try (Sheet sheet = new Sheet()) {
            StageSheet.open(context, closed);
            verify(sheet.dialog()).show();
            verify(sheet.window).setGravity(android.view.Gravity.BOTTOM);
            verify(sheet.window).setDimAmount(0.5f);
            StageSheet shown = open(closed);
            assertEquals(5, ((java.util.List<?>) read(shown, "cards")).size());
            shown.fill();
            shown.dismissed(mock(DialogInterface.class));
            verify(closed).run();
            org.mockito.Mockito.doThrow(new IllegalStateException("bar gone")).when(closed).run();
            shown.dismissed(mock(DialogInterface.class));
            assertTrue(Guard.failed(Features.INTERFACE_CLEAR_STAGE));
        }
    }

    /** A sheet made as More makes it, its cards laid. */
    private StageSheet open(Runnable closed) {
        StageSheet shown = new StageSheet(context, closed);
        shown.fill();
        return shown;
    }

    @Test
    public void aTapClosesTheSheetAndRunsTheToolOrFlipsItInPlace() {
        tools.when(() -> Tools.available(Tools.RELOAD)).thenReturn(true);
        tools.when(() -> Tools.available(Tools.DANMAKU)).thenReturn(true);
        tools.when(() -> Tools.flips(Tools.DANMAKU)).thenReturn(true);
        Runnable closed = mock(Runnable.class);
        try (Sheet sheet = new Sheet()) {
            StageSheet shown = open(closed);
            java.util.List<?> cards = (java.util.List<?>) read(shown, "cards");
            StageButton reload = (StageButton) cards.get(0);
            StageButton danmaku = (StageButton) cards.get(1);
            shown.cardTapped(danmaku);
            tools.verify(() -> Tools.tap(Tools.DANMAKU, danmaku));
            verify(sheet.dialog(), never()).dismiss();
            verify(closed).run();
            shown.cardTapped(reload);
            verify(sheet.dialog()).dismiss();
            tools.verify(() -> Tools.tap(Tools.RELOAD, reload));
            // Gone once only.
            shown.cardTapped(reload);
            tools.verify(() -> Tools.tap(Tools.RELOAD, reload));
            shown.cardTapped(mock(View.class));
            assertTrue(Guard.failed(Features.INTERFACE_CLEAR_STAGE));
        }
    }

    @Test
    public void withAnimationsTheSheetRisesAndLowersBeforeTheToolRuns() {
        tools.when(() -> Tools.available(Tools.RELOAD)).thenReturn(true);
        try (Sheet sheet = new Sheet(); MockedStatic<ValueAnimator> animators = mockStatic(ValueAnimator.class, CALLS_REAL_METHODS)) {
            animators.when(ValueAnimator::areAnimatorsEnabled).thenReturn(true);
            StageSheet.open(context, mock(Runnable.class));
            verify(sheet.animator).setDuration(280);
            StageSheet shown = open(mock(Runnable.class));
            StageButton reload = (StageButton) ((java.util.List<?>) read(shown, "cards")).get(0);
            shown.cardTapped(reload);
            verify(sheet.animator).setDuration(200);
            tools.verify(() -> Tools.tap(any(), any()), never());
            ArgumentCaptor<Runnable> end = ArgumentCaptor.forClass(Runnable.class);
            verify(sheet.animator).withEndAction(end.capture());
            end.getValue().run();
            verify(sheet.dialog()).dismiss();
            tools.verify(() -> Tools.tap(Tools.RELOAD, reload));
            org.mockito.Mockito.doThrow(new IllegalStateException("gone")).when(sheet.dialog()).dismiss();
            shown.gone();
            assertTrue(Guard.failed(Features.INTERFACE_CLEAR_STAGE));
        }
    }

    @Test
    public void editPinsPinsTheToolTapped() {
        for (String tool : new String[] {Tools.QUALITY, Tools.RELOAD, Tools.SLEEP}) {
            tools.when(() -> Tools.available(tool)).thenReturn(true);
        }
        Runnable closed = mock(Runnable.class);
        try (Sheet sheet = new Sheet()) {
            StageSheet shown = open(closed);
            View link = mock(View.class);
            shown.editTapped(link);
            verify(link).performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            StageButton quality = (StageButton) ((java.util.List<?>) read(shown, "cards")).get(0);
            shown.cardTapped(quality);
            assertEquals(Arrays.asList(Tools.RELOAD, Tools.QUALITY), ClearStage.pins());
            verify(closed).run();
            tools.verify(() -> Tools.tap(any(), any()), never());
            shown.cardTapped(quality);
            assertEquals("tapping a pinned tool unpins it", java.util.Collections.singletonList(Tools.RELOAD), ClearStage.pins());
            shown.editTapped(link);
            // In row mode, Edit pins and the pin footer stay hidden and edit mode closes (QA 1.1.0, Q21-3).
            Switches.choose(Features.CHOICE_INTERFACE_CLEAR_STAGE_PLACE, ClearStage.ROW);
            shown.editTapped(link);
            shown.fill();
            assertEquals(false, read(shown, "editing"));
            Switches.choose(Features.CHOICE_INTERFACE_CLEAR_STAGE_PLACE, ClearStage.BAR);
            when(link.performHapticFeedback(anyInt())).thenThrow(new IllegalStateException("gone"));
            shown.editTapped(link);
            assertTrue(Guard.failed(Features.INTERFACE_CLEAR_STAGE));
        }
    }
}
