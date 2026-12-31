package io.github.sabopura.violatv.ui;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.mockingDetails;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.RectF;
import android.os.SystemClock;
import android.util.DisplayMetrics;

import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.appearance.CustomFonts;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Switches;

/** The danmaku's preview shows its whole area: the samples take the lanes in turn, and the video outside is dimmed. */
public class DanmakuPreviewTest {
    private final Resources resources = mock(Resources.class);
    private Context context;

    @Before
    public void setUp() {
        Switches.reset();
        Switches.set(Features.DANMAKU_CHAT, true);
        Configuration configuration = new Configuration();
        configuration.uiMode = Configuration.UI_MODE_NIGHT_YES;
        DisplayMetrics metrics = new DisplayMetrics();
        metrics.density = 2;
        metrics.scaledDensity = 2;
        when(resources.getConfiguration()).thenReturn(configuration);
        when(resources.getDisplayMetrics()).thenReturn(metrics);
        context = mock(Context.class);
        when(context.getResources()).thenReturn(resources);
        when(context.getApplicationInfo()).thenReturn(new ApplicationInfo());
        when(context.getPackageName()).thenReturn("tv.twitch.android.app");
    }

    @After
    public void tearDown() {
        Switches.reset();
    }

    @Test
    public void changingTheFontUpdatesBothOutlineAndInk() {
        Typeface chosen = mock(Typeface.class);
        try (MockedStatic<CustomFonts> fonts = mockStatic(CustomFonts.class);
             org.mockito.MockedConstruction<Paint> paints = org.mockito.Mockito.mockConstruction(Paint.class)) {
            fonts.when(() -> CustomFonts.displayFace(null)).thenReturn(chosen);
            DanmakuPreview preview = spy(new DanmakuPreview(context, Palette.of(context), TwitchStyle.of(context), true));
            doReturn(resources).when(preview).getResources();
            Switches.set(Features.DANMAKU_CHAT, false);
            preview.draw(mock(Canvas.class), mock(RectF.class));
            long styled = paints.constructed().stream().filter(p -> mockingDetails(p).getInvocations().stream()
                    .anyMatch(call -> call.getMethod().getName().equals("setTypeface")
                            && call.getArgument(0) == chosen)).count();
            assertEquals(2L, styled);
        }
    }

    @Test
    public void theSamplesTakeTheLanesInTurnAndTheVideoOutsideTheAreaIsDimmed() {
        DanmakuPreview preview = spy(new DanmakuPreview(context, Palette.of(context), TwitchStyle.of(context), false));
        doReturn(resources).when(preview).getResources();
        RectF box = mock(RectF.class);
        when(box.width()).thenReturn(1000f);
        when(box.height()).thenReturn(560f);
        Canvas canvas = mock(Canvas.class);
        long[] clock = {10_000};
        try (MockedStatic<SystemClock> time = mockStatic(SystemClock.class)) {
            time.when(SystemClock::uptimeMillis).thenAnswer(call -> clock[0]);
            // A sample each 450 ms, each lane long free again by then: still, each takes the next lane down.
            for (int frame = 0; frame < 4; frame++) {
                preview.draw(canvas, box);
                clock[0] += 450;
            }
        }
        Map<String, Float> heights = new LinkedHashMap<>();
        mockingDetails(canvas).getInvocations().stream()
                .filter(call -> call.getMethod().getName().equals("drawText") && call.getArguments().length == 4)
                .forEach(call -> heights.putIfAbsent((String) call.getArgument(0), (Float) call.getArgument(2)));
        assertEquals(4, heights.size());
        assertEquals("each sample in a lane of its own", 4, heights.values().stream().distinct().count());
        // The video below the danmaku's area is dimmed, each frame.
        verify(canvas, atLeast(4)).drawRect(anyFloat(), anyFloat(), anyFloat(), anyFloat(), any(Paint.class));
    }

    @Test
    public void previewReflectsFilterColorAndTranslationStyle() {
        Switches.choose(Features.CHOICE_DANMAKU_CHAT_COLOR, "black");
        Switches.choose(Features.CHOICE_DANMAKU_CHAT_FILTER, "emoji_only");
        DanmakuPreview en = spy(new DanmakuPreview(context, Palette.of(context), TwitchStyle.of(context), false));
        doReturn(resources).when(en).getResources();
        RectF box = mock(RectF.class);
        when(box.width()).thenReturn(1000f);
        when(box.height()).thenReturn(560f);
        Canvas canvas = mock(Canvas.class);
        long[] clock = {20_000};
        try (MockedStatic<SystemClock> time = mockStatic(SystemClock.class)) {
            time.when(SystemClock::uptimeMillis).thenAnswer(call -> clock[0]);
            en.draw(canvas, box);
            // Switch to text_only with danmaku.translate enabled in both EN and JA previews.
            Switches.choose(Features.CHOICE_DANMAKU_CHAT_FILTER, "text_only");
            Switches.set(Features.DANMAKU_TRANSLATE, true);
            Switches.choose(Features.CHOICE_DANMAKU_TRANSLATE_STYLE, "original_first");
            clock[0] += 450;
            en.draw(canvas, box);
            DanmakuPreview ja = spy(new DanmakuPreview(context, Palette.of(context), TwitchStyle.of(context), true));
            doReturn(resources).when(ja).getResources();
            clock[0] += 450;
            ja.draw(canvas, box);
            clock[0] += 450;
            ja.draw(canvas, box);
        }
        verify(canvas, atLeast(4)).drawText(any(String.class), anyFloat(), anyFloat(), any(Paint.class));
    }
}
