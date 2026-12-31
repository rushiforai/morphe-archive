package io.github.sabopura.violatv.playback;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.RETURNS_SELF;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

import android.animation.ValueAnimator;
import android.app.Dialog;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.View;
import android.view.ViewPropertyAnimator;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.ScreenDialogs;

/** The sheet the sleep timer and the speed pick from: rows from the bottom, the one in use ticked, a tap closes it and picks. */
public class PickSheetTest {
    private Context context;
    private MockedConstruction<Dialog> dialogs;
    private MockedConstruction<LinearLayout> layouts;
    private MockedConstruction<TextView> texts;
    private final Window window = mock(Window.class);
    private final ViewPropertyAnimator animator = mock(ViewPropertyAnimator.class, withSettings().defaultAnswer(RETURNS_SELF));
    private final List<View.OnClickListener> taps = new ArrayList<>();
    private final Map<TextView, String> said = new HashMap<>();
    private final List<Integer> picks = new ArrayList<>();

    @Before
    public void setUp() {
        Resources resources = mock(Resources.class);
        DisplayMetrics metrics = new DisplayMetrics();
        metrics.density = 2f;
        when(resources.getDisplayMetrics()).thenReturn(metrics);
        when(resources.getConfiguration()).thenReturn(new Configuration());
        context = mock(Context.class);
        when(context.getResources()).thenReturn(resources);
        dialogs = mockConstruction(Dialog.class, (dialog, made) -> when(dialog.getWindow()).thenReturn(window));
        layouts = mockConstruction(LinearLayout.class, (layout, made) -> {
            when(layout.animate()).thenReturn(animator);
            when(layout.getHeight()).thenReturn(720);
            doAnswer(call -> taps.add(call.getArgument(0))).when(layout).setOnClickListener(any());
        });
        texts = mockConstruction(TextView.class, (text, made) ->
                doAnswer(call -> said.put(text, String.valueOf((Object) call.getArgument(0)))).when(text).setText(any(CharSequence.class)));
    }

    @After
    public void tearDown() {
        dialogs.close();
        layouts.close();
        texts.close();
    }

    @Test
    public void theRowsRiseFromTheBottomWithTheOneInUseTicked() {
        try (MockedStatic<ValueAnimator> animators = mockStatic(ValueAnimator.class, CALLS_REAL_METHODS)) {
            animators.when(ValueAnimator::areAnimatorsEnabled).thenReturn(true);
            try (MockedConstruction<android.graphics.drawable.RippleDrawable> ripples =
                         mockConstruction(android.graphics.drawable.RippleDrawable.class, (ripple, made) -> {
                             android.graphics.drawable.GradientDrawable mask =
                                     (android.graphics.drawable.GradientDrawable) made.arguments().get(2);
                             org.junit.Assert.assertNotNull(mask);
                             verify(mask).setColor(android.graphics.Color.WHITE);
                         });
                 MockedConstruction<android.graphics.drawable.GradientDrawable> shapes =
                         mockConstruction(android.graphics.drawable.GradientDrawable.class)) {
                PickSheet.show(context, Features.PLAYBACK_SLEEP_TIMER, "Sleep timer",
                        new String[] {"Off", "15 minutes", "30 minutes"}, 1, picks::add);
                assertEquals(3, ripples.constructed().size());
            }
        }
        Dialog dialog = dialogs.constructed().get(0);
        verify(dialog).show();
        verify(window).setGravity(Gravity.BOTTOM);
        LinearLayout sheet = layouts.constructed().get(0);
        org.mockito.ArgumentCaptor<View.OnLayoutChangeListener> firstLayout =
                org.mockito.ArgumentCaptor.forClass(View.OnLayoutChangeListener.class);
        verify(sheet).addOnLayoutChangeListener(firstLayout.capture());
        firstLayout.getValue().onLayoutChange(sheet, 0, 0, 640, 720, 0, 0, 0, 0);
        verify(sheet).removeOnLayoutChangeListener(firstLayout.getValue());
        verify(sheet).setTranslationY(720f);
        verify(animator).setDuration(280);
        List<String> shown = new ArrayList<>();
        for (TextView text : texts.constructed()) shown.add(said.get(text));
        assertEquals(List.of("Sleep timer", "Off", "", "15 minutes", "✓", "30 minutes", ""), shown);
        assertEquals(3, taps.size());
        taps.get(2).onClick(null);
        verify(sheet).performHapticFeedback(android.view.HapticFeedbackConstants.CLOCK_TICK);
        verify(dialog).dismiss();
        assertEquals(List.of(2), picks);
    }

    @Test
    public void withAnimationsOffItShowsAtOnce() {
        try (MockedConstruction<android.widget.ScrollView> scrolls = mockConstruction(android.widget.ScrollView.class);
             MockedStatic<android.graphics.Typeface> fonts = mockStatic(android.graphics.Typeface.class)) {
            android.graphics.Typeface medium = mock(android.graphics.Typeface.class);
            fonts.when(() -> android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL)).thenReturn(medium);
            PickSheet.show(context, Features.PLAYBACK_SPEED, "Playback speed", new String[] {"1x"}, 0, picks::add);
            verify(scrolls.constructed().get(0)).addView(layouts.constructed().get(1));
            verify(layouts.constructed().get(0)).addView(scrolls.constructed().get(0));
            verify(texts.constructed().get(2)).setTypeface(medium);
            verify(layouts.constructed().get(2)).setSelected(true);
        }
        verify(dialogs.constructed().get(0)).show();
        verify(layouts.constructed().get(0), never()).addOnLayoutChangeListener(any());
        verify(animator, never()).setDuration(280);
    }

    @Test
    public void theSheetIsClosedWithItsScreen() {
        // QA 1.1.0, R1b-1: open while the phone turned to night, the sheet was left on the screen Twitch made anew.
        try (MockedStatic<ScreenDialogs> screens = mockStatic(ScreenDialogs.class)) {
            PickSheet.show(context, Features.PLAYBACK_SLEEP_TIMER, "Sleep timer", new String[] {"Off"}, 0, picks::add);
            Dialog dialog = dialogs.constructed().get(0);
            screens.verify(() -> ScreenDialogs.keep(dialog, Features.PLAYBACK_SLEEP_TIMER));
        }
    }
}
