package io.github.sabopura.violatv.appearance;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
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
import android.graphics.Typeface;
import android.text.TextPaint;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewPropertyAnimator;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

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
    private final View activePlayer = mock(View.class);
    private final Object activePresenter = new Object();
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
        android.content.res.Configuration config = new android.content.res.Configuration();
        config.screenHeightDp = 800;
        config.screenWidthDp = 390;
        when(resources.getConfiguration()).thenReturn(config);
        when(context.getResources()).thenReturn(resources);
        when(context.getPackageName()).thenReturn("tv.twitch.android.app");
        when(context.getApplicationInfo()).thenReturn(new ApplicationInfo());
        tools = mockStatic(Tools.class);
        tools.when(Tools::player).thenReturn(activePlayer);
        tools.when(Tools::presenter).thenReturn(activePresenter);
        tools.when(() -> Tools.samePlayer(any(), any())).thenCallRealMethod();
        tools.when(Tools::speeds).thenCallRealMethod();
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
        card.show(Tools.MUTE, "Mute", "On", true, null);
        verify(card).setSelected(true);
        card.show(Tools.RELOAD, "Reload", "Now", false, true);
        verify(card).setContentDescription("Reload, Now, pinned");
        card.show(Tools.RELOAD, "Reload", "Now", false, false);
        verify(card).setContentDescription("Reload, Now, tap to pin");
        card.show(Tools.LOCK, "Lock", null, false, null);
        verify(card).setContentDescription("Lock");
        assertEquals("android.widget.Button", card.getAccessibilityClassName());
    }

    @Test
    public void tallerCustomLettersAdjustTheSpaceUnderTheCardIcon() {
        android.graphics.Typeface tall = mock(android.graphics.Typeface.class);
        Switches.set(Features.INTERFACE_CUSTOM_FONTS, true);
        try (MockedStatic<FontFiles> fonts = mockStatic(FontFiles.class);
             MockedConstruction<android.text.TextPaint> paints = mockConstruction(android.text.TextPaint.class)) {
            fonts.when(() -> FontFiles.get(false)).thenReturn(tall);
            StageButton card = button(StageButton.CARD);
            card.show(Tools.SLEEP, "Sleep", null, false, null);
            android.text.TextPaint title = paints.constructed().get(0);
            verify(title).setTypeface(tall);
            when(title.getTypeface()).thenReturn(tall);
            when(title.ascent()).thenReturn(-30f);
            when(title.descent()).thenReturn(8f);
            Canvas canvas = mock(Canvas.class);
            card.onDraw(canvas);
            // With a taller ascent, the title moves, keeping the icon and the text centred as one block.
            when(title.ascent()).thenReturn(-40f);
            card.onDraw(canvas);
            ArgumentCaptor<Float> baseline = ArgumentCaptor.forClass(Float.class);
            verify(canvas, org.mockito.Mockito.times(2)).drawText(org.mockito.Mockito.eq("Sleep"),
                    anyFloat(), baseline.capture(), org.mockito.Mockito.eq(title));
            assertEquals(5f, baseline.getAllValues().get(1) - baseline.getAllValues().get(0), .001f);
        }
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
        verify(canvas, atLeastOnce()).drawRoundRect(any(RectF.class), eq(35f), eq(35f), any(Paint.class));
        verify(canvas, atLeastOnce()).drawRoundRect(any(RectF.class), eq(40f), eq(40f), any(Paint.class));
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
    public void hidingMenuItemsStillAllowsEditingPinsAndRestoringEveryItem() {
        Switches.set(Features.INTERFACE_CLEAR_STAGE, true);
        Switches.set(Features.INTERFACE_NOCTURNE, false);
        tools.when(() -> Tools.available(Tools.QUALITY)).thenReturn(true);
        tools.when(() -> Tools.available(Tools.SPEED)).thenReturn(true);
        tools.when(() -> Tools.samePlayer(any(), any())).thenReturn(true);
        Runnable refresh = mock(Runnable.class);
        Switches.list(Features.LIST_INTERFACE_CLEAR_STAGE_HIDDEN, Tools.QUALITY, Tools.SPEED);
        try (Sheet sheet = new Sheet(); MockedConstruction<MenuVisibility> editor = mockConstruction(MenuVisibility.class)) {
            StageSheet shown = open(refresh);
            assertTrue(((java.util.List<?>) read(shown, "cards")).isEmpty());
            assertEquals(null, read(shown, "speed"));
            shown.editTapped(mock(View.class));
            assertEquals(2, ((java.util.List<?>) read(shown, "cards")).size());
            shown.editTapped(mock(View.class));
            shown.visibilityTapped(null);
            when(sheet.dialog().isShowing()).thenReturn(true);
            shown.syncSpeed();
            assertEquals(1, editor.constructed().size());
            Switches.list(Features.LIST_INTERFACE_CLEAR_STAGE_HIDDEN);
            shown.visibilityTapped(null);
            assertEquals(1, ((java.util.List<?>) read(shown, "cards")).size());
            assertTrue(read(shown, "speed") instanceof StageScale);
            shown.visibilityTapped(null);
            org.mockito.Mockito.doThrow(new IllegalStateException("bar gone")).when(refresh).run();
            shown.visibilityTapped(null);
            assertTrue(Guard.failed(Features.INTERFACE_CLEAR_STAGE));
        }
    }

    @Test
    public void theSheetListsTheToolsThatCanBeUsedWithThePinsMarked() {
        Switches.set(Features.INTERFACE_NOCTURNE, false);
        assertEquals(2, StageSheet.columns(4, 359));
        assertEquals(4, StageSheet.columns(4, 360));
        assertEquals(3, StageSheet.columns(8, 359));
        assertEquals(4, StageSheet.columns(8, 360));
        for (String tool : new String[] {Tools.QUALITY, Tools.RELOAD, Tools.SLEEP, Tools.DANMAKU, Tools.SPEED}) {
            tools.when(() -> Tools.available(tool)).thenReturn(true);
        }
        Runnable closed = mock(Runnable.class);
        try (Sheet pad = new Sheet()) {
            resources.getConfiguration().screenWidthDp = 360;
            StageSheet wide = open(mock(Runnable.class));
            verify((LinearLayout) read(wide, "sheet")).setPadding(40, 20, 40, 40);
            resources.getConfiguration().screenWidthDp = 359;
            StageSheet narrow = open(mock(Runnable.class));
            verify((LinearLayout) read(narrow, "sheet")).setPadding(20, 20, 20, 40);
            Switches.reset();
            resources.getConfiguration().screenWidthDp = 390;
            Switches.set(Features.INTERFACE_NOCTURNE, false);
        }
        try (Sheet sheet = new Sheet()) {
            StageSheet.open(context, closed);
            verify(sheet.dialog()).show();
            verify(sheet.window).setGravity(android.view.Gravity.BOTTOM);
            verify(sheet.window).setDimAmount(0.24f);
            StageSheet shown = open(closed);
            assertEquals(4, ((java.util.List<?>) read(shown, "cards")).size());
            assertTrue(read(shown, "speed") instanceof StageScale);
            assertEquals(Tools.DANMAKU, ((StageButton) ((java.util.List<?>) read(shown, "cards")).get(3)).tool());
            shown.editTapped(mock(View.class));
            assertEquals(5, ((java.util.List<?>) read(shown, "cards")).size());
            assertEquals(null, read(shown, "speed"));
            verify((LinearLayout) read(shown, "adjustments"), atLeastOnce()).removeAllViews();
            shown.fill();
            shown.dismissed(mock(DialogInterface.class));
            verify(closed).run();
            shown.editTapped(mock(View.class));
            assertEquals(5, ((java.util.List<?>) read(shown, "cards")).size());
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
        tools.when(() -> Tools.available(Tools.MUTE)).thenReturn(true);
        tools.when(() -> Tools.available(Tools.DANMAKU)).thenReturn(true);
        tools.when(() -> Tools.flips(Tools.MUTE)).thenReturn(true);
        tools.when(() -> Tools.flips(Tools.DANMAKU)).thenReturn(true);
        Runnable closed = mock(Runnable.class);
        try (Sheet sheet = new Sheet()) {
            StageSheet shown = open(closed);
            java.util.List<?> cards = (java.util.List<?>) read(shown, "cards");
            StageButton reload = (StageButton) cards.get(0);
            StageButton mute = (StageButton) cards.get(2);
            StageButton danmaku = (StageButton) cards.get(1);
            shown.cardTapped(danmaku);
            tools.verify(() -> Tools.tap(Tools.DANMAKU, danmaku));
            verify(sheet.dialog(), never()).dismiss();
            verify(closed).run();
            // If presenter swaps on the same View before a card tap, dismiss stale sheet without acting on new stream.
            tools.when(Tools::presenter).thenReturn(new Object());
            shown.cardTapped(mute);
            tools.verify(() -> Tools.tap(eq(Tools.MUTE), any()), never());
            verify(sheet.dialog()).dismiss();
            tools.when(Tools::presenter).thenReturn(activePresenter);
            shown.cardTapped(reload);
            verify(sheet.dialog(), org.mockito.Mockito.times(2)).dismiss();
            tools.verify(() -> Tools.tap(Tools.RELOAD, reload));
            // Gone once only.
            shown.cardTapped(reload);
            tools.verify(() -> Tools.tap(Tools.RELOAD, reload));
            shown.cardTapped(mock(View.class));
            assertTrue(Guard.failed(Features.INTERFACE_CLEAR_STAGE));
        }
    }

    @Test
    public void sweepPreviewsWithTicksAndCancelRestoresTheActualRate() {
        TextView value = mock(TextView.class);
        java.util.function.IntConsumer commit = mock(java.util.function.IntConsumer.class);
        try (MockedConstruction<TextView> cells = mockConstruction(TextView.class)) {
            StageScale scale = spy(new StageScale(context, new StageColors(context), "Speed", Tools.speeds(), value, commit));
            doReturn(500).when(scale).getWidth();
            doReturn(120).when(scale).getHeight();
            scale.performClick();
            scale.show(null);
            scale.show("1x");
            verify(cells.constructed().get(1)).setSelected(true);
            MotionEvent touch = mock(MotionEvent.class);
            assertTrue(scale.onInterceptTouchEvent(touch));
            when(touch.getX()).thenReturn(350f);
            assertTrue(scale.onTouchEvent(touch));
            verify(value).setText("1.5×");
            scale.show("1x");
            when(touch.getActionMasked()).thenReturn(MotionEvent.ACTION_MOVE);
            when(touch.getX()).thenReturn(750f);
            scale.onTouchEvent(touch);
            verify(value).setText("2×");
            verify(scale, org.mockito.Mockito.times(2)).performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            when(touch.getActionMasked()).thenReturn(MotionEvent.ACTION_CANCEL);
            scale.onTouchEvent(touch);
            verify(value, org.mockito.Mockito.times(2)).setText("1×");
            when(touch.getActionMasked()).thenReturn(MotionEvent.ACTION_UP);
            scale.onTouchEvent(touch);
            verify(cells.constructed().get(4), never()).performClick();
            android.view.ViewParent parent = mock(android.view.ViewParent.class);
            doReturn(parent).when(scale).getParent();
            // Immediate parent intercept suppression on ACTION_DOWN (even before horizontal drag > 8dp!), deadband hold, and release on vertical exit.
            when(touch.getActionMasked()).thenReturn(MotionEvent.ACTION_DOWN);
            when(touch.getX()).thenReturn(150f);
            when(touch.getY()).thenReturn(-50f);
            scale.onTouchEvent(touch);
            verify(parent).requestDisallowInterceptTouchEvent(true);
            verify(value, org.mockito.Mockito.times(3)).setText("1×");
            when(touch.getActionMasked()).thenReturn(MotionEvent.ACTION_MOVE);
            when(touch.getX()).thenReturn(203f);
            when(touch.getY()).thenReturn(180f);
            scale.onTouchEvent(touch);
            scale.show("1.25x");
            verify(value, never()).setText("1.25×");
            when(touch.getY()).thenReturn(260f);
            scale.onTouchEvent(touch);
            verify(parent).requestDisallowInterceptTouchEvent(false);
            verify(value).setText("1.25×");
            when(touch.getY()).thenReturn(40f);
            when(touch.getActionMasked()).thenReturn(MotionEvent.ACTION_DOWN);
            when(touch.getX()).thenReturn(-50f);
            scale.onTouchEvent(touch);
            verify(value).setText("0.5×");
            // A live-edge refresh must not replace the preview, including the first tab (index 0).
            scale.show("1.75x");
            verify(value, never()).setText("1.75×");
            when(touch.getActionMasked()).thenReturn(MotionEvent.ACTION_UP);
            when(touch.getX()).thenReturn(650f);
            scale.onTouchEvent(touch);
            verify(cells.constructed().get(4)).performClick();
            when(touch.getActionMasked()).thenThrow(new IllegalStateException("gone"));
            scale.onTouchEvent(touch);
            assertTrue(Guard.failed(Features.INTERFACE_CLEAR_STAGE));
        }
    }

    @Test
    public void presetsAndSingleStepsUseTheActualRateAndKeepTheSameSheet() {
        Switches.set(Features.INTERFACE_CLEAR_STAGE, true);
        Switches.set(Features.INTERFACE_NOCTURNE, true);
        tools.when(() -> Tools.available(Tools.SPEED)).thenReturn(true);
        String[] rates = Tools.speeds();
        int[] at = {2};
        tools.when(() -> Tools.state(Tools.SPEED)).thenAnswer(c -> rates[at[0]]);
        tools.when(() -> Tools.adjustSpeed(eq(activePlayer), eq(activePresenter), anyInt())).thenAnswer(c -> {
            at[0] = c.getArgument(2);
            return null;
        });
        try (Sheet sheet = new Sheet(); MockedConstruction<TextView> labels = mockConstruction(TextView.class)) {
            StageSheet shown = open(mock(Runnable.class));
            StageScale scale = (StageScale) read(shown, "speed");
            TextView[] stops = (TextView[]) read(scale, "stops");
            assertEquals(5, stops.length);
            int[] expected = {0, 2, 3, 4, 6};
            for (int i = 0; i < expected.length; i++) {
                verify(stops[i]).setText(rates[expected[i]].replace('x', '×'));
                click(stops[i]);
                assertEquals(expected[i], at[0]);
            }
            verify(scale.decrease).setText("−");
            verify(scale.increase).setText("+");
            verify(scale.decrease).setFocusable(true);
            verify(scale.increase).setFocusable(true);
            verify(scale.decrease).setEnabled(false);
            verify(scale.increase).setEnabled(false);
            verify(scale.decrease).setAlpha(.38f);
            verify(scale.increase).setAlpha(.38f);
            click(scale.increase);
            assertEquals(6, at[0]);
            click(scale.decrease);
            assertEquals(5, at[0]);
            verify((TextView) read(scale, "readout")).setText("1.75×");
            for (TextView stop : stops) {
                verify(stop, org.mockito.Mockito.atLeastOnce()).setBackground(null);
                ArgumentCaptor<Boolean> selected = ArgumentCaptor.forClass(Boolean.class);
                verify(stop, atLeastOnce()).setSelected(selected.capture());
                assertFalse(selected.getValue());
            }
            at[0] = 2; // Live playback returned to 1× before the next UI refresh.
            click(scale.decrease);
            assertEquals(1, at[0]);
            verify((TextView) read(scale, "readout")).setText("0.75×");
            click(scale.decrease);
            click(scale.decrease);
            assertEquals(0, at[0]);
            click(scale.increase);
            assertEquals(1, at[0]);
            scale.reset(null);
            assertEquals(2, at[0]);
            click(scale.increase);
            assertEquals(3, at[0]);
            verify(sheet.dialog(), never()).dismiss();
            shown.visibilityTapped(null);
            click(scale.increase);
            assertEquals(3, at[0]);
        }
    }

    @Test
    public void theLightPaletteAlsoAppliesToTheReadoutAndPresetBackgrounds() {
        Switches.set(Features.INTERFACE_NOCTURNE, true);
        tools.when(() -> Tools.available(Tools.SPEED)).thenReturn(true);
        tools.when(() -> Tools.state(Tools.SPEED)).thenReturn("1x");
        ids().put("color/background_body", 91);
        ids().put("color/message_input_view_bg_color", 92);
        ids().put("color/text_base", 93);
        when(context.getColor(91)).thenReturn(Nocturne.DAY_BG);
        when(context.getColor(92)).thenReturn(Nocturne.DAY_S2);
        when(context.getColor(93)).thenReturn(Nocturne.DAY_TX1);
        try (Sheet sheet = new Sheet();
             MockedConstruction<TextView> labels = mockConstruction(TextView.class);
             MockedStatic<PlayerStyle> surfaces = mockStatic(PlayerStyle.class, CALLS_REAL_METHODS)) {
            StageSheet shown = open(mock(Runnable.class));
            StageScale scale = (StageScale) read(shown, "speed");
            verify((TextView) read(scale, "readout")).setTextColor(Nocturne.DAY_TX1);
            surfaces.verify(() -> PlayerStyle.face(eq(Nocturne.DAY_BG), anyInt(), eq(60f), eq(2.5f)));
            int card = StageColors.mix(Nocturne.DAY_BG, Nocturne.DAY_S2, .35f);
            surfaces.verify(() -> PlayerStyle.face(eq(card), anyInt(), eq(55f), eq(2.5f)));
        }
    }

    @Test
    public void theSelectedPresetSettlesOnlyWhenMotionIsEnabled() {
        try (MockedStatic<ValueAnimator> animations = mockStatic(ValueAnimator.class);
             MockedConstruction<TextView> labels = mockConstruction(TextView.class)) {
            StageScale scale = spy(new StageScale(context, new StageColors(context), "Speed", Tools.speeds(),
                    mock(TextView.class), i -> {}));
            doReturn(true).when(scale).isLaidOut();
            scale.show("1x");
            verify(labels.constructed().get(1), never()).startAnimation(any());
            animations.when(ValueAnimator::areAnimatorsEnabled).thenReturn(true);
            scale.show("1.25x");
            verify(labels.constructed().get(2)).startAnimation(any(android.view.animation.ScaleAnimation.class));
            scale.show("0.5x");
            verify(labels.constructed().get(0)).startAnimation(any(android.view.animation.ScaleAnimation.class));
            verify(scale.increase, org.mockito.Mockito.times(3)).setEnabled(true);
            scale.show("unavailable");
            verify(scale.increase).setEnabled(false);
            verify(scale.increase).setAlpha(.38f);
        }
    }

    @Test
    public void aFailedAdjustmentDoesNotEscapeTheButtonListener() {
        try (MockedConstruction<TextView> cells = mockConstruction(TextView.class)) {
            new StageScale(context, new StageColors(context), "Speed", Tools.speeds(), mock(TextView.class),
                    index -> { throw new IllegalStateException("gone"); });
            click(cells.constructed().get(0));
            assertTrue(Guard.failed(Features.INTERFACE_CLEAR_STAGE));
        }
    }

    @Test
    public void inlineSelectionsStayOpenAndFollowTheLiveEdge() {
        Switches.set(Features.INTERFACE_NOCTURNE, false);
        Switches.set(Features.INTERFACE_CLEAR_STAGE, true);
        View player = mock(View.class);
        Object presenter = new Object();
        tools.when(Tools::player).thenReturn(player);
        tools.when(Tools::presenter).thenReturn(presenter);
        tools.when(() -> Tools.available(Tools.SPEED)).thenReturn(false);
        tools.when(() -> Tools.available(Tools.DANMAKU)).thenReturn(true);
        try (Sheet speedOff = new Sheet(); MockedConstruction<TextView> offLabels = mockConstruction(TextView.class)) {
            // Even with Speed OFF, StageSheet.open must schedule player monitoring and dismiss on presenter swap.
            StageSheet.open(context, mock(Runnable.class));
            LinearLayout root = speedOff.layouts.constructed().get(0);
            ArgumentCaptor<Runnable> monitor = ArgumentCaptor.forClass(Runnable.class);
            verify(root).postDelayed(monitor.capture(), eq(1000L));
            when(speedOff.dialog().isShowing()).thenReturn(true);
            tools.when(() -> Tools.available(Tools.CATCH_UP)).thenReturn(true);
            monitor.getValue().run();
            tools.when(() -> Tools.state(Tools.CATCH_UP)).thenReturn("7s behind");
            monitor.getValue().run();
            tools.verify(() -> Tools.state(Tools.CATCH_UP), org.mockito.Mockito.atLeast(2));
            tools.when(() -> Tools.available(Tools.CATCH_UP)).thenReturn(false);
            monitor.getValue().run();
            verify(speedOff.dialog(), never()).dismiss();
            tools.when(Tools::presenter).thenReturn(new Object());
            monitor.getValue().run();
            verify(speedOff.dialog()).dismiss();
        }
        tools.when(Tools::presenter).thenReturn(presenter);
        tools.when(() -> Tools.available(Tools.SPEED)).thenReturn(true);
        tools.when(() -> Tools.state(Tools.SPEED)).thenReturn("1.5x");
        Runnable refresh = mock(Runnable.class);
        try (Sheet sheet = new Sheet(); MockedConstruction<TextView> labels = mockConstruction(TextView.class)) {
            StageSheet shown = open(refresh);
            TextView rate = ((TextView[]) read(read(shown, "speed"), "stops"))[2];
            View danmaku = (View) ((java.util.List<?>) read(shown, "cards")).get(0);
            verify(rate).setContentDescription("Playback speed, 1.25x");
            verify(rate).setFocusable(true);
            assertEquals(Tools.DANMAKU, ((StageButton) danmaku).tool());
            click(rate);
            tools.verify(() -> Tools.adjustSpeed(player, presenter, 3));
            tools.verify(() -> Tools.tap(eq(Tools.DANMAKU), any()), never());
            verify(refresh).run();
            verify(sheet.dialog(), never()).dismiss();
            tools.when(() -> Tools.state(Tools.SPEED)).thenReturn("1x");
            when(sheet.dialog().isShowing()).thenReturn(true);
            shown.syncSpeed();
            verify((TextView) read(read(shown, "speed"), "readout")).setText("1×");
            when(sheet.dialog().isShowing()).thenReturn(false);
            shown.syncSpeed();
            when(sheet.dialog().isShowing()).thenReturn(true);
            // Same View reused by new presenter: scale commit and toggle tap dismiss without touching new stream.
            tools.when(Tools::presenter).thenReturn(new Object());
            click(rate);
            verify(sheet.dialog()).dismiss();
            shown.cardTapped(danmaku);
            verify(sheet.dialog(), org.mockito.Mockito.times(2)).dismiss();
            tools.when(Tools::player).thenReturn(null);
            shown.syncSpeed();
            verify(sheet.dialog(), org.mockito.Mockito.times(3)).dismiss();
            when(sheet.dialog().isShowing()).thenThrow(new IllegalStateException("gone"));
            shown.syncSpeed();
            assertTrue(Guard.failed(Features.INTERFACE_CLEAR_STAGE));
        }
    }

    private static void click(TextView button) {
        ArgumentCaptor<View.OnClickListener> clicked = ArgumentCaptor.forClass(View.OnClickListener.class);
        verify(button).setOnClickListener(clicked.capture());
        clicked.getValue().onClick(button);
    }

    @Test
    public void shortWindowsScrollTheControlsWithTheGrid() {
        resources.getConfiguration().screenHeightDp = 300;
        try (Sheet sheet = new Sheet(); MockedConstruction<ScrollView> scrolls = mockConstruction(ScrollView.class)) {
            StageSheet shown = open(mock(Runnable.class));
            ArgumentCaptor<View> body = ArgumentCaptor.forClass(View.class);
            verify(scrolls.constructed().get(0)).addView(body.capture());
            verify((LinearLayout) body.getValue()).addView((View) read(shown, "adjustments"));
            verify((LinearLayout) body.getValue()).addView((View) read(shown, "grid"));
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
            // If presenter swaps during the 200ms closing animation, the queued tap must NOT hit the new stream.
            StageSheet switching = open(mock(Runnable.class));
            StageButton reloadNext = (StageButton) ((java.util.List<?>) read(switching, "cards")).get(0);
            switching.cardTapped(reloadNext);
            ArgumentCaptor<Runnable> endAll = ArgumentCaptor.forClass(Runnable.class);
            verify(sheet.animator, org.mockito.Mockito.times(2)).withEndAction(endAll.capture());
            tools.when(Tools::presenter).thenReturn(new Object());
            endAll.getAllValues().get(1).run();
            tools.verify(() -> Tools.tap(Tools.RELOAD, reloadNext), never());
            org.mockito.Mockito.doThrow(new IllegalStateException("gone")).when(sheet.dialog()).dismiss();
            switching.gone();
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

    @Test public void theScrollableGridKeepsTheEditActionInTheHeader() {
        Typeface regular = mock(Typeface.class);
        when(resources.getIdentifier("roobert_regular", "font", "tv.twitch.android.app")).thenReturn(12);
        when(resources.getFont(12)).thenReturn(regular);
        try (MockedConstruction<Dialog> dialogs = mockConstruction(Dialog.class);
                MockedConstruction<ScrollView> scrolls = mockConstruction(ScrollView.class);
                MockedConstruction<TextView> labels = mockConstruction(TextView.class,
                        (label, args) -> when(label.getResources()).thenReturn(resources))) {
            StageSheet shown = new StageSheet(context, mock(Runnable.class));
            assertEquals(1, scrolls.constructed().size());
            ScrollView scroll = scrolls.constructed().get(0);
            verify(scroll).addView(eq((View) read(shown, "grid")), any(FrameLayout.LayoutParams.class));
            TextView edit = (TextView) read(shown, "edit");
            verify(edit).setPadding(20, 0, 10, 0);
            verify((TextView) read(shown, "note")).setTypeface(regular);
            verify(edit).setClickable(true);
            verify(scroll, never()).addView(eq(edit), any(ViewGroup.LayoutParams.class));
            tools.when(() -> Tools.available(Tools.SPEED)).thenReturn(true);
            tools.when(() -> Tools.available(Tools.DANMAKU)).thenReturn(true);
            tools.when(() -> Tools.active(Tools.DANMAKU)).thenReturn(true);
            shown.fill();
            tools.when(() -> Tools.active(Tools.DANMAKU)).thenReturn(false);
            shown.fill();
            StageScale scale = (StageScale) read(shown, "speed");
            assertEquals(5, ((TextView[]) read(scale, "stops")).length);
            verify(scale.decrease).setContentDescription("Slower by 0.25×");
            verify(scale.increase).setContentDescription("Faster by 0.25×");
            TextView reset = labels.constructed().get(labels.constructed().indexOf(read(scale, "readout")) - 1);
            verify(reset).setText("Reset to 1×");
            click(reset);
            tools.verify(() -> Tools.adjustSpeed(activePlayer, activePresenter, RateDial.NORMAL));
        }
    }

    @Test public void aCardFitsTallDetailAndATileUsesItsToolName() {
        Canvas canvas = mock(Canvas.class);
        try (MockedConstruction<TextPaint> paints = mockConstruction(TextPaint.class)) {
            StageButton card = button(StageButton.CARD);
            card.show(Tools.SLEEP, "Sleep", "15 min left", false, null);
            TextPaint title = paints.constructed().get(0), detail = paints.constructed().get(1);
            when(title.getTypeface()).thenReturn(mock(Typeface.class));
            when(title.ascent()).thenReturn(-36f);
            when(title.descent()).thenReturn(7f);
            when(detail.ascent()).thenReturn(-26f);
            when(detail.descent()).thenReturn(6f);
            card.onDraw(canvas);
            verify(canvas, org.mockito.Mockito.times(2)).drawRoundRect(any(RectF.class), eq(40f), eq(40f), eq((Paint) read(card, "face")));
            verify(canvas).drawText(eq("15 min left"), anyFloat(), anyFloat(), eq(detail));
            StageButton tile = button(StageButton.TILE);
            tile.show(Tools.RELOAD, "Reload stream", "Now", true, null);
            tile.onDraw(canvas);
            verify(canvas).drawRoundRect(any(RectF.class), anyFloat(), anyFloat(), eq((Paint) read(tile, "face")));
            verify(canvas).drawText(eq("Reload stream"), anyFloat(), anyFloat(), any(Paint.class));
        }
    }
}
