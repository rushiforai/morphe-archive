package io.github.sabopura.violatv.appearance;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import io.github.sabopura.violatv.core.OnWindow;
import org.mockito.MockedStatic;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import io.github.sabopura.violatv.Fields;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.MemoryPreferences;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.core.Switches;
import io.github.sabopura.violatv.playback.Tools;

/**
 * Clear Stage: laid by the message bar only where Twitch builds it, its buttons only while a player is on the stream
 * screen, upright and not typing, the box given its room and corners back when they go, and the pins remembered.
 */
public class ClearStageTest {
    private static final int CONTAINER = 10, PLACE = 11, BOX = 12, TEXT = 13, SEND = 14;
    private final Context context = mock(Context.class);
    private final Resources resources = mock(Resources.class);
    private final Configuration configuration = new Configuration();
    private final MemoryPreferences stored = new MemoryPreferences();
    private MockedStatic<Tools> tools;
    private Object preferencesBefore;
    private Locale localeBefore;

    // Twitch's message bar: its holder, the bar, the box's place, the box, its text and Send.
    private final FrameLayout holder = mock(FrameLayout.class);
    private final LinearLayout column = mock(LinearLayout.class);
    private final ViewGroup bar = mock(ViewGroup.class);
    private final View place = mock(View.class);
    private final View box = mock(View.class);
    private final TextView text = mock(TextView.class);
    private final View send = mock(View.class);
    private final ViewGroup.MarginLayoutParams margins = mock(ViewGroup.MarginLayoutParams.class);
    private final int[] marginEnd = {24};
    private final Drawable twitchFace = mock(Drawable.class);
    private final Drawable[] face = {twitchFace};

    @Before
    public void start() {
        Switches.reset();
        localeBefore = Locale.getDefault();
        Locale.setDefault(Locale.ENGLISH);
        ids().clear();
        preferencesBefore = Fields.read(Settings.class, "preferences");
        Fields.write(Settings.class, "preferences", stored);
        tools = mockStatic(Tools.class);
        tools.when(() -> Tools.title(anyString())).thenAnswer(call -> "T " + call.getArgument(0));
        tools.when(Tools::playerOnScreen).thenReturn(true);
        DisplayMetrics metrics = new DisplayMetrics();
        metrics.density = 2.5f;
        when(resources.getDisplayMetrics()).thenReturn(metrics);
        configuration.orientation = Configuration.ORIENTATION_PORTRAIT;
        when(resources.getConfiguration()).thenReturn(configuration);
        when(context.getResources()).thenReturn(resources);
        when(context.getPackageName()).thenReturn("tv.twitch.android.app");
        when(context.getApplicationInfo()).thenReturn(new ApplicationInfo());
        when(resources.getIdentifier(anyString(), eq("id"), anyString())).thenAnswer(call -> {
            switch ((String) call.getArgument(0)) {
                case ClearStage.CONTAINER:
                    return CONTAINER;
                case ClearStage.BOX_PLACE:
                    return PLACE;
                case ClearStage.BOX:
                    return BOX;
                case ClearStage.TEXT:
                    return TEXT;
                case "chat_message_send":
                    return SEND;
                default:
                    return 0;
            }
        });
        when(holder.getId()).thenReturn(CONTAINER);
        when(holder.getParent()).thenReturn(column);
        when(bar.getContext()).thenReturn(context);
        when(bar.getParent()).thenReturn(holder);
        when(bar.findViewById(PLACE)).thenReturn(place);
        when(bar.findViewById(BOX)).thenReturn(box);
        when(bar.findViewById(TEXT)).thenReturn(text);
        when(bar.findViewById(SEND)).thenReturn(send);
        when(send.getVisibility()).thenReturn(View.GONE);
        when(place.getLayoutParams()).thenReturn(margins);
        when(margins.getMarginEnd()).thenAnswer(call -> marginEnd[0]);
        doAnswer(call -> marginEnd[0] = call.getArgument(0)).when(margins).setMarginEnd(anyInt());
        when(box.getBackground()).thenAnswer(call -> face[0]);
        doAnswer(call -> face[0] = call.getArgument(0)).when(box).setBackground(any());
        when(box.getWidth()).thenReturn(400);
        when(box.getHeight()).thenReturn(110);
    }

    @After
    public void stop() {
        tools.close();
        Fields.write(Settings.class, "preferences", preferencesBefore);
        Switches.reset();
        ids().clear();
        Locale.setDefault(localeBefore);
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Integer> ids() {
        return (Map<String, Integer>) Fields.read(StageColors.class, "IDS");
    }

    /** A Stage whose view calls (stubs on the JVM) keep their children, visibility and place as Android would. */
    private ClearStage.Stage stage(String where) {
        ClearStage.Stage made = spy(new ClearStage.Stage(context, holder, bar, where));
        StageButton moreBtn = spy((StageButton) read(made, "more"));
        int[] moreVis = {View.VISIBLE};
        doAnswer(call -> moreVis[0]).when(moreBtn).getVisibility();
        doAnswer(call -> moreVis[0] = call.getArgument(0)).when(moreBtn).setVisibility(anyInt());
        try {
            java.lang.reflect.Field f = ClearStage.Stage.class.getDeclaredField("more");
            f.setAccessible(true);
            f.set(made, moreBtn);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
        List<View> kids = new ArrayList<>();
        kids.add(moreBtn);
        int[] visibility = {View.GONE};
        float[] moved = {0, 0};
        doReturn(context).when(made).getContext();
        doReturn(resources).when(made).getResources();
        doReturn(holder).when(made).getParent();
        doReturn(126).when(made).getHeight();
        doAnswer(call -> kids.size()).when(made).getChildCount();
        doAnswer(call -> kids.get((int) call.getArgument(0))).when(made).getChildAt(anyInt());
        doAnswer(call -> {
            kids.add((int) call.getArgument(1), call.getArgument(0));
            return null;
        }).when(made).addView(any(View.class), anyInt(), any(ViewGroup.LayoutParams.class));
        doAnswer(call -> kids.remove((int) call.getArgument(0))).when(made).removeViewAt(anyInt());
        doAnswer(call -> visibility[0]).when(made).getVisibility();
        doAnswer(call -> visibility[0] = call.getArgument(0)).when(made).setVisibility(anyInt());
        doAnswer(call -> moved[0]).when(made).getTranslationX();
        doAnswer(call -> moved[1]).when(made).getTranslationY();
        float[] alpha = {1};
        doAnswer(call -> alpha[0]).when(made).getAlpha();
        doAnswer(call -> alpha[0] = call.getArgument(0)).when(made).setAlpha(anyFloat());
        doAnswer(call -> moved[0] = call.getArgument(0)).when(made).setTranslationX(anyFloat());
        doAnswer(call -> moved[1] = call.getArgument(0)).when(made).setTranslationY(anyFloat());
        doAnswer(call -> {
            ((Runnable) call.getArgument(0)).run();
            return true;
        }).when(made).post(any(Runnable.class));
        return made;
    }

    private static Object read(Object owner, String name) {
        try {
            java.lang.reflect.Field field = owner.getClass().getSuperclass().getDeclaredField(name);
            field.setAccessible(true);
            return field.get(owner);
        } catch (ReflectiveOperationException missing) {
            try {
                java.lang.reflect.Field field = owner.getClass().getDeclaredField(name);
                field.setAccessible(true);
                return field.get(owner);
            } catch (ReflectiveOperationException none) {
                throw new AssertionError(none);
            }
        }
    }

    private void usable(String... names) {
        for (String tool : names) tools.when(() -> Tools.available(tool)).thenReturn(true);
    }

    @Test
    public void theHookHandsTheBackgroundBackAndLaysTheButtonsOnceOn() {
        View background = mock(View.class);
        when(background.getParent()).thenReturn(bar);
        when(background.post(any(Runnable.class))).thenAnswer(call -> {
            ((Runnable) call.getArgument(0)).run();
            return true;
        });
        // The screen closed before the bar was laid out: no buttons.
        assertSame(background, ClearStage.inputRow(background));
        verify(holder, never()).addView(any(View.class), any(ViewGroup.LayoutParams.class));
        when(background.isAttachedToWindow()).thenReturn(true);
        assertSame(background, ClearStage.inputRow(background));
        verify(holder).addView(any(ClearStage.Stage.class), any(FrameLayout.LayoutParams.class));
        assertNull(ClearStage.inputRow(null));
        Switches.set(Features.INTERFACE_CLEAR_STAGE, false);
        View off = mock(View.class);
        assertSame(off, ClearStage.inputRow(off));
        verify(off, never()).post(any(Runnable.class));
        Switches.set(Features.INTERFACE_CLEAR_STAGE, true);
        View broken = mock(View.class);
        when(broken.post(any(Runnable.class))).thenThrow(new IllegalStateException("gone"));
        assertSame(broken, ClearStage.inputRow(broken));
        assertTrue(Guard.failed(Features.INTERFACE_CLEAR_STAGE));
    }

    @Test
    public void onlyTwitchsMessageBarInItsHolderTakesTheButtons() {
        View loose = mock(View.class);
        ClearStage.install(loose);
        ViewGroup elsewhere = mock(ViewGroup.class);
        when(elsewhere.getContext()).thenReturn(context);
        ClearStage.install(elsewhere);
        FrameLayout other = mock(FrameLayout.class);
        when(elsewhere.getParent()).thenReturn(other);
        ClearStage.install(elsewhere);
        verify(other, never()).addView(any(View.class), any(ViewGroup.LayoutParams.class));
        // Laid once: a bar built again in the same holder finds its buttons there.
        ClearStage.Stage there = new ClearStage.Stage(context, holder, bar, ClearStage.BAR);
        when(holder.getChildCount()).thenReturn(1);
        when(holder.getChildAt(0)).thenReturn(there);
        ClearStage.install(bar);
        verify(holder, never()).addView(any(View.class), any(ViewGroup.LayoutParams.class));
        assertSame(there, ClearStage.find(holder));
        when(holder.getChildCount()).thenReturn(0);
        when(column.getChildCount()).thenReturn(2);
        when(column.getChildAt(0)).thenReturn(mock(View.class));
        when(column.getChildAt(1)).thenReturn(there);
        assertSame(there, ClearStage.find(holder));
        when(holder.getParent()).thenReturn(null);
        assertNull(ClearStage.find(holder));
        Switches.set(Features.INTERFACE_CLEAR_STAGE, false);
        ClearStage.install(bar);
        assertFalse(Guard.failed(Features.INTERFACE_CLEAR_STAGE));
    }

    @Test
    public void aRowGoesAboveTheBarWhereThereIsAColumn() {
        Switches.choose(Features.CHOICE_INTERFACE_CLEAR_STAGE_PLACE, ClearStage.ROW);
        when(column.indexOfChild(holder)).thenReturn(5);
        ClearStage.install(bar);
        verify(column).addView(any(ClearStage.Stage.class), eq(5), any(LinearLayout.LayoutParams.class));
        when(holder.getParent()).thenReturn(mock(FrameLayout.class));
        ClearStage.install(bar);
        when(bar.getParent()).thenThrow(new IllegalStateException("gone"));
        ClearStage.install(bar);
        assertTrue(Guard.failed(Features.INTERFACE_CLEAR_STAGE));
    }

    @Test
    public void pinsAreTwoAndTheNewestTakesTheOldersPlace() {
        assertEquals(Collections.singletonList(Tools.RELOAD), ClearStage.pins());
        ClearStage.pin(context, Tools.SLEEP);
        assertEquals("a second pin adds beside the first", Arrays.asList(Tools.RELOAD, Tools.SLEEP), ClearStage.pins());
        ClearStage.pin(context, Tools.DANMAKU);
        assertEquals(Arrays.asList(Tools.SLEEP, Tools.DANMAKU), ClearStage.pins());
        assertEquals(Tools.DANMAKU, stored.getString("interface.clear_stage.pin2", null));
        ClearStage.pin(context, Tools.SLEEP);
        assertEquals("tapping a pinned tool unpins it", Collections.singletonList(Tools.DANMAKU), ClearStage.pins());
        ClearStage.pin(context, Tools.DANMAKU);
        assertEquals("all pins can be cleared", Collections.emptyList(), ClearStage.pins());
        ClearStage.pin(context, Tools.QUALITY);
        assertEquals(Collections.singletonList(Tools.QUALITY), ClearStage.pins());
        Switches.choose(Features.CHOICE_INTERFACE_CLEAR_STAGE_PIN1, Tools.SLEEP);
        Switches.choose(Features.CHOICE_INTERFACE_CLEAR_STAGE_PIN2, Tools.SLEEP);
        assertEquals("both choices on one tool show it once", Collections.singletonList(Tools.SLEEP), ClearStage.pins());
    }

    @Test
    public void theBarShowsThePinsThatCanBeUsedAndARowFillsUp() {
        assertFalse(ClearStage.anyTool());
        assertEquals(Collections.emptyList(), ClearStage.shown(false, 2));
        usable(Tools.RELOAD, Tools.SLEEP, Tools.QUALITY, Tools.DANMAKU, Tools.SPEED);
        assertTrue(ClearStage.anyTool());
        assertEquals(Collections.singletonList(Tools.RELOAD), ClearStage.shown(false, 2));
        assertTrue(ClearStage.needsMore(false, 1));
        List<String> row5 = ClearStage.shown(true, ClearStage.ROW_MAX);
        assertEquals(Arrays.asList(Tools.QUALITY, Tools.RELOAD, Tools.SLEEP, Tools.DANMAKU, Tools.SPEED), row5);
        assertFalse("row hides More when all tools fit", ClearStage.needsMore(true, row5.size()));
        usable(Tools.RELOAD, Tools.SLEEP, Tools.QUALITY, Tools.DANMAKU, Tools.SPEED, Tools.LOCK);
        List<String> row6 = ClearStage.shown(true, ClearStage.ROW_MAX);
        assertEquals(Arrays.asList(Tools.QUALITY, Tools.RELOAD, Tools.SLEEP, Tools.DANMAKU), row6);
        assertTrue("row shows More only when more tools exist than fit", ClearStage.needsMore(true, row6.size()));
    }

    @Test
    public void inTheBarTheButtonsTakeTheBoxsEndAndGiveItBack() {
        usable(Tools.RELOAD, Tools.SLEEP);
        ClearStage.Stage stage = stage(ClearStage.BAR);
        stage.follow();
        assertEquals("the first frame lays the bar out anew: the buttons are clear in it", 0f, stage.getAlpha(), 0);
        assertEquals(View.VISIBLE, stage.getVisibility());
        assertEquals(2, stage.getChildCount());
        assertEquals(Tools.RELOAD, ((StageButton) stage.getChildAt(0)).tool());
        // Two buttons of 48 with a gap of 2, a gap of 4 before them, less the last face's inset of 2: 100dp at 2.5.
        assertEquals(24 + 250, marginEnd[0]);
        // Centred on the box: the box's top in the holder, and half the difference of their heights.
        assertEquals((110 - 126) / 2f, stage.getTranslationY(), 0.01f);
        assertEquals(400 + 10, stage.getTranslationX(), 0.01f);
        assertTrue("Nocturne rounds the box", face[0] instanceof GradientDrawable);
        Drawable rounded = face[0];
        stage.follow();
        assertEquals("laid out: they show", 1f, stage.getAlpha(), 0);
        // In a row above the box, More hides while all available tools fit (QA 1.1.0, Q21-4).
        ClearStage.Stage rowStage = stage(ClearStage.ROW);
        Switches.choose(Features.CHOICE_INTERFACE_CLEAR_STAGE_PLACE, ClearStage.ROW);
        rowStage.follow();
        assertEquals(View.GONE, ((View) read(rowStage, "more")).getVisibility());
        Switches.choose(Features.CHOICE_INTERFACE_CLEAR_STAGE_PLACE, ClearStage.BAR);
        // Twitch sets the box's background again: it is rounded again, and Twitch's latest comes back later.
        Drawable twitchAgain = mock(Drawable.class);
        face[0] = twitchAgain;
        stage.follow();
        assertSame(rounded, face[0]);
        // Typing (draft text, or Twitch's Send button): Twitch's bar as it was.
        when(text.length()).thenReturn(3);
        stage.follow();
        assertEquals(View.GONE, stage.getVisibility());
        assertEquals(24, marginEnd[0]);
        assertSame(twitchAgain, face[0]);
        stage.follow();
        assertEquals(View.GONE, stage.getVisibility());
        when(text.length()).thenReturn(0);
        when(send.getVisibility()).thenReturn(View.VISIBLE);
        stage.follow();
        assertEquals(View.GONE, stage.getVisibility());
        when(send.getVisibility()).thenReturn(View.GONE);
        stage.follow();
        assertEquals(View.VISIBLE, stage.getVisibility());
        // Focus left on the empty box after the keyboard closes must not hide the buttons (QA 1.1.0, Q19-1).
        when(text.hasFocus()).thenReturn(true);
        stage.follow();
        assertEquals(View.VISIBLE, stage.getVisibility());
        when(text.hasFocus()).thenReturn(false);
        // Lying down, or no player on the stream screen: gone too.
        configuration.orientation = Configuration.ORIENTATION_LANDSCAPE;
        stage.follow();
        assertEquals(View.GONE, stage.getVisibility());
        configuration.orientation = Configuration.ORIENTATION_PORTRAIT;
        tools.when(Tools::playerOnScreen).thenReturn(false);
        stage.follow();
        assertEquals(View.GONE, stage.getVisibility());
    }

    @Test
    public void whereTheNarrowerBoxCutsTwitchsHintItSaysTheShorterOne() {
        // Q3-6: the box made narrower cut "Send a message" to "Send a messag", with no ellipsis.
        android.widget.TextView input = mock(android.widget.TextView.class);
        CharSequence[] hint = {"Send a message"};
        int[] width = {200};
        when(input.getHint()).thenAnswer(call -> hint[0]);
        doAnswer(call -> hint[0] = call.getArgument(0)).when(input).setHint(any(CharSequence.class));
        when(input.getWidth()).thenAnswer(call -> width[0]);
        android.text.TextPaint paint = mock(android.text.TextPaint.class);
        when(paint.measureText(anyString())).thenAnswer(call -> 10f * ((String) call.getArgument(0)).length());
        when(input.getPaint()).thenReturn(paint);
        when(bar.findViewById(TEXT)).thenReturn(input);
        when(resources.getIdentifier(eq(ClearStage.HINT), eq("string"), anyString())).thenReturn(20);
        when(context.getString(20)).thenReturn("Send a message");
        usable(Tools.RELOAD, Tools.SLEEP);
        ClearStage.Stage stage = stage(ClearStage.BAR);
        stage.follow();
        stage.follow();
        assertEquals("it fits", "Send a message", hint[0]);
        width[0] = 100;
        stage.follow();
        assertEquals("Message", hint[0]);
        stage.follow();
        assertEquals("Message", hint[0]);
        // The buttons go (typing): Twitch's hint comes back.
        when(input.length()).thenReturn(1);
        stage.follow();
        assertEquals("Send a message", hint[0]);
        when(input.length()).thenReturn(0);
        // A chat mode's hint is Twitch's to say, cut or not; and one Twitch set while the shorter one showed stays.
        hint[0] = "Emote-only mode is on";
        stage.follow();
        stage.follow();
        assertEquals("Emote-only mode is on", hint[0]);
        when(input.length()).thenReturn(1);
        stage.follow();
        assertEquals("Emote-only mode is on", hint[0]);
        assertFalse(Guard.failed(Features.INTERFACE_CLEAR_STAGE));
    }

    @Test
    public void theShorterHintSpeaksTheBoxsLanguageGivesWayToAWiderBoxAndIsMeasuredOnce() {
        // Q12-R8: in every language but Japanese the box said the English "Message"; unfolded, it kept the shorter hint;
        // and the hint was measured before every frame.
        Locale.setDefault(Locale.GERMAN);
        android.widget.TextView input = mock(android.widget.TextView.class);
        CharSequence[] hint = {"Nachricht senden"};
        int[] width = {200};
        when(input.getHint()).thenAnswer(call -> hint[0]);
        doAnswer(call -> hint[0] = call.getArgument(0)).when(input).setHint(any(CharSequence.class));
        when(input.getWidth()).thenAnswer(call -> width[0]);
        android.text.TextPaint paint = mock(android.text.TextPaint.class);
        when(paint.measureText(anyString())).thenAnswer(call -> 10f * ((String) call.getArgument(0)).length());
        when(input.getPaint()).thenReturn(paint);
        when(bar.findViewById(TEXT)).thenReturn(input);
        when(resources.getIdentifier(eq(ClearStage.HINT), eq("string"), anyString())).thenReturn(20);
        when(context.getString(20)).thenReturn("Nachricht senden");
        usable(Tools.RELOAD, Tools.SLEEP);
        ClearStage.Stage stage = stage(ClearStage.BAR);
        stage.follow();
        stage.follow();
        assertEquals("Nachricht senden", hint[0]);
        width[0] = 100;
        stage.follow();
        assertEquals("Twitch's own words, cut with an ellipsis", "Nachricht…", hint[0]);
        org.mockito.Mockito.clearInvocations(paint);
        stage.follow();
        stage.follow();
        verify(paint, never()).measureText(anyString());
        // Wider again (the phone unfolded): Twitch's whole hint.
        width[0] = 200;
        stage.follow();
        assertEquals("Nachricht senden", hint[0]);
        // Japanese has its short word.
        Locale.setDefault(Locale.JAPANESE);
        hint[0] = "メッセージを送信する";
        when(context.getString(20)).thenReturn("メッセージを送信する");
        width[0] = 60;
        stage.follow();
        assertEquals("メッセージ", hint[0]);
        // Too narrow for any of it: an ellipsis alone.
        width[0] = 5;
        stage.follow();
        assertEquals("…", hint[0]);
        assertFalse(Guard.failed(Features.INTERFACE_CLEAR_STAGE));
    }

    @Test
    public void aPinThatCanNoLongerBeUsedLeavesTheBar() {
        usable(Tools.RELOAD, Tools.SLEEP);
        ClearStage.Stage stage = stage(ClearStage.BAR);
        stage.follow();
        tools.when(() -> Tools.available(Tools.SLEEP)).thenReturn(false);
        stage.refresh();
        assertEquals(2, stage.getChildCount());
        tools.when(() -> Tools.available(Tools.RELOAD)).thenReturn(false);
        stage.refresh();
        assertEquals("no tool can be used: no buttons", View.GONE, stage.getVisibility());
    }

    @Test
    public void inTwitchsLookTheBoxKeepsItsCornersAndABarWithoutItsBoxStaysPut() {
        Switches.set(Features.INTERFACE_NOCTURNE, false);
        usable(Tools.RELOAD);
        ClearStage.Stage stage = stage(ClearStage.BAR);
        stage.follow();
        assertSame(twitchFace, face[0]);
        face[0] = null;
        stage.refresh();
        when(place.getLayoutParams()).thenReturn(new ViewGroup.LayoutParams(1, 1));
        stage.refresh();
        when(bar.findViewById(BOX)).thenReturn(null);
        stage.refresh();
        when(bar.findViewById(PLACE)).thenReturn(null);
        stage.refresh();
        when(send.getVisibility()).thenReturn(View.VISIBLE);
        stage.refresh();
        assertEquals(View.GONE, stage.getVisibility());
    }

    @Test
    public void buttonsReturnWhenKeyboardClosesEvenIfMessageBoxKeepsFocus() {
        // QA 1.1.0, Q19-1: closing Android's keyboard leaves focus on message_input, so focus alone hid the buttons forever.
        usable(Tools.RELOAD, Tools.SLEEP);
        View root = mock(View.class);
        when(bar.getRootView()).thenReturn(root);
        when(root.getHeight()).thenReturn(2400);
        int[] visibleBottom = {2300};
        doAnswer(call -> {
            ((Rect) call.getArgument(0)).bottom = visibleBottom[0];
            return null;
        }).when(root).getWindowVisibleDisplayFrame(any(Rect.class));

        ClearStage.Stage stage = stage(ClearStage.BAR);
        stage.follow();
        assertEquals(View.VISIBLE, stage.getVisibility());

        // Keyboard opens while box gains focus: buttons hide.
        when(text.hasFocus()).thenReturn(true);
        visibleBottom[0] = 1300;
        stage.follow();
        assertEquals(View.GONE, stage.getVisibility());

        // Keyboard closes, box keeps focus (empty): buttons must come back.
        visibleBottom[0] = 2300;
        stage.follow();
        assertEquals(View.VISIBLE, stage.getVisibility());

        // API 30+ path reads WindowInsets.Type.ime() directly.
        Rect scratch = new Rect();
        WindowInsets shown = mock(WindowInsets.class);
        when(shown.isVisible(WindowInsets.Type.ime())).thenReturn(true);
        WindowInsets hidden = mock(WindowInsets.class);
        when(hidden.isVisible(WindowInsets.Type.ime())).thenReturn(false);
        when(bar.getRootWindowInsets()).thenReturn(null);
        assertFalse(ClearStage.Stage.imeVisible(bar, Build.VERSION_CODES.R, scratch));
        when(bar.getRootWindowInsets()).thenReturn(shown);
        assertTrue(ClearStage.Stage.imeVisible(bar, Build.VERSION_CODES.R, scratch));
        when(bar.getRootWindowInsets()).thenReturn(hidden);
        assertFalse(ClearStage.Stage.imeVisible(bar, Build.VERSION_CODES.R, scratch));

        // Pre-R fallback with no root, zero height, or zero display frame bottom stays false.
        when(bar.getRootView()).thenReturn(null);
        assertFalse(ClearStage.Stage.imeVisible(bar, Build.VERSION_CODES.Q, scratch));
        when(bar.getRootView()).thenReturn(root);
        when(root.getHeight()).thenReturn(0);
        assertFalse(ClearStage.Stage.imeVisible(bar, Build.VERSION_CODES.Q, scratch));
        when(root.getHeight()).thenReturn(2400);
        visibleBottom[0] = 0;
        assertFalse(ClearStage.Stage.imeVisible(bar, Build.VERSION_CODES.Q, scratch));
    }

    @Test
    public void aRowShowsFourToolsAndMore() {
        Switches.choose(Features.CHOICE_INTERFACE_CLEAR_STAGE_PLACE, ClearStage.ROW);
        usable(Tools.QUALITY, Tools.RELOAD, Tools.SLEEP, Tools.DANMAKU, Tools.SPEED);
        ClearStage.Stage stage = stage(ClearStage.ROW);
        stage.follow();
        assertEquals(6, stage.getChildCount());
        assertEquals("all 5 tools fit so More stays hidden", View.GONE, ((View) read(stage, "more")).getVisibility());
        assertEquals(24, marginEnd[0]);
        assertSame("a row leaves the box alone", twitchFace, face[0]);
        usable(Tools.QUALITY, Tools.RELOAD, Tools.SLEEP, Tools.DANMAKU, Tools.SPEED, Tools.LOCK);
        stage.refresh();
        assertEquals("with 6 tools, 4 fit beside More", 5, stage.getChildCount());
        assertEquals(View.VISIBLE, ((View) read(stage, "more")).getVisibility());
    }

    @Test
    public void switchedOffOrMovedTheButtonsLeaveTheBar() {
        usable(Tools.RELOAD);
        ClearStage.Stage stage = stage(ClearStage.BAR);
        stage.follow();
        Switches.set(Features.INTERFACE_CLEAR_STAGE, false);
        stage.follow();
        verify(holder).removeView(stage);
        assertEquals(24, marginEnd[0]);
        stage.follow();
        verify(holder).removeView(stage);
        // The place changed in the settings: laid anew, above the bar.
        Switches.set(Features.INTERFACE_CLEAR_STAGE, true);
        ClearStage.Stage moving = stage(ClearStage.BAR);
        Switches.choose(Features.CHOICE_INTERFACE_CLEAR_STAGE_PLACE, ClearStage.ROW);
        moving.follow();
        verify(holder).removeView(moving);
        verify(column).addView(any(ClearStage.Stage.class), anyInt(), any(LinearLayout.LayoutParams.class));
        // Already out of the window: nothing to leave.
        ClearStage.Stage loose = stage(ClearStage.BAR);
        doReturn(null).when(loose).getParent();
        Switches.choose(Features.CHOICE_INTERFACE_CLEAR_STAGE_PLACE, ClearStage.BAR);
        Switches.set(Features.INTERFACE_CLEAR_STAGE, false);
        loose.follow();
        verify(loose, never()).post(any(Runnable.class));
        loose.goFrom();
        assertTrue("a removal that fails turns Clear Stage off", Guard.failed(Features.INTERFACE_CLEAR_STAGE));
    }

    @Test
    public void aFailureBeforeAFrameTurnsClearStageOffAndGivesTheBarBack() {
        usable(Tools.RELOAD);
        ClearStage.Stage stage = stage(ClearStage.BAR);
        stage.follow();
        when(bar.findViewById(TEXT)).thenThrow(new IllegalStateException("broken"));
        stage.follow();
        assertTrue(Guard.failed(Features.INTERFACE_CLEAR_STAGE));
        assertEquals(View.GONE, stage.getVisibility());
        ClearStage.Stage giving = stage(ClearStage.BAR);
        when(bar.findViewById(PLACE)).thenThrow(new IllegalStateException("broken"));
        Switches.reset();
        Switches.set(Features.INTERFACE_CLEAR_STAGE, false);
        giving.follow();
    }

    @Test
    public void itFollowsTheFramesWhileInTheWindowOnly() {
        ArgumentCaptor<ViewTreeObserver.OnPreDrawListener> frames = ArgumentCaptor.forClass(ViewTreeObserver.OnPreDrawListener.class);
        @SuppressWarnings("unchecked")
        ArgumentCaptor<java.util.function.Consumer<Throwable>> failing = ArgumentCaptor.forClass(java.util.function.Consumer.class);
        
        try (MockedStatic<OnWindow> windows = mockStatic(OnWindow.class)) {
            stage(ClearStage.BAR);
            windows.verify(() -> OnWindow.preDraw(any(), frames.capture(), failing.capture()));
        }
        // Put on the window it is in, off the very one it was put on (QA 1.1.0, Q13b; see OnWindowTest). Every frame
        // is drawn (one not drawn showed a dark band over the player, Q12-band); an error of the listener's own turns
        // the feature off.
        assertTrue(frames.getValue().onPreDraw());
        failing.getValue().accept(new IllegalStateException("observer"));
        assertTrue(Guard.failed(Features.INTERFACE_CLEAR_STAGE));
        Arrays.fill((boolean[]) Fields.read(Guard.class, "FAILED"), false);
    }

    @Test
    public void aBarThatBreaksAsTheButtonsComeTurnsClearStageOffNotTwitch() {
        // Posted to the main thread, outside the hook's catch: an error there reached Twitch (QA 1.1.0, Q13c).
        View background = mock(View.class);
        when(background.getParent()).thenThrow(new IllegalStateException("broken"));
        ClearStage.install(background);
        assertTrue(Guard.failed(Features.INTERFACE_CLEAR_STAGE));
    }

    @Test
    public void aButtonsTapRunsItsToolAndMoreOpensTheSheet() {
        usable(Tools.RELOAD);
        ClearStage.Stage stage = stage(ClearStage.BAR);
        stage.follow();
        StageButton reload = (StageButton) stage.getChildAt(0);
        stage.tapTool(reload);
        tools.verify(() -> Tools.tap(Tools.RELOAD, reload));
        stage.tapTool(mock(View.class));
        assertTrue("a tap on something else is a failure of Clear Stage", Guard.failed(Features.INTERFACE_CLEAR_STAGE));
        Switches.reset();
        try (MockedStatic<StageSheet> sheet = mockStatic(StageSheet.class)) {
            View more = mock(View.class);
            when(more.getContext()).thenReturn(context);
            stage.openSheet(more);
            sheet.verify(() -> StageSheet.open(eq(context), any(Runnable.class)));
            sheet.when(() -> StageSheet.open(any(), any())).thenThrow(new IllegalStateException("no window"));
            stage.openSheet(more);
            assertTrue(Guard.failed(Features.INTERFACE_CLEAR_STAGE));
        }
    }
}
