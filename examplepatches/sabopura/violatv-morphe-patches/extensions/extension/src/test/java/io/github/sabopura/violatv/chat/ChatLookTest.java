package io.github.sabopura.violatv.chat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ImageSpan;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Patched;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.core.Switches;

/** The chat's rows: text sized and spaced as chosen after each of Twitch's binds, every other row tinted. */
public class ChatLookTest {
    /** A text whose size and spacing behave like a TextView's. */
    private static final class Text {
        final TextView view = mock(TextView.class);
        float size;
        float spacing = 1f;
        int sets;

        Text(float size, int color) {
            this.size = size;
            when(view.getTextSize()).thenAnswer(call -> this.size);
            when(view.getLineSpacingMultiplier()).thenAnswer(call -> spacing);
            when(view.getLineSpacingExtra()).thenReturn(0f);
            when(view.getCurrentTextColor()).thenReturn(color);
            doAnswer(call -> {
                this.size = call.getArgument(1);
                sets++;
                return null;
            }).when(view).setTextSize(anyInt(), anyFloat());
            doAnswer(call -> {
                spacing = call.getArgument(1);
                return null;
            }).when(view).setLineSpacing(anyFloat(), anyFloat());
        }
    }

    /** A row: a group holding [texts], with a background that behaves like a View's. */
    private static final class Row {
        final ViewGroup view = mock(ViewGroup.class);
        Drawable background;
        int top = 6;
        int bottom = 6;
        int pads;

        Row(Text... texts) {
            when(view.getPaddingTop()).thenAnswer(call -> top);
            when(view.getPaddingBottom()).thenAnswer(call -> bottom);
            doAnswer(call -> {
                top = call.getArgument(1);
                bottom = call.getArgument(3);
                pads++;
                return null;
            }).when(view).setPadding(anyInt(), anyInt(), anyInt(), anyInt());
            when(view.getChildCount()).thenReturn(texts.length);
            for (int i = 0; i < texts.length; i++) when(view.getChildAt(i)).thenReturn(texts[i].view);
            when(view.getBackground()).thenAnswer(call -> background);
            doAnswer(call -> {
                background = call.getArgument(0);
                return null;
            }).when(view).setBackground(any());
        }
    }

    private final Map<View, Integer> positions = new HashMap<>();

    @Before
    @After
    public void reset() throws ReflectiveOperationException {
        Field failed = Guard.class.getDeclaredField("FAILED");
        failed.setAccessible(true);
        Arrays.fill((boolean[]) failed.get(null), false);
        boolean[] values = Features.DEFAULT_ON.clone();
        values[Features.CHAT_LOOK] = true;
        switches(values);
        choices(Features.CHOICE_DEFAULT.clone());
    }

    private static void switches(boolean[] values) throws ReflectiveOperationException {
        Field enabled = Settings.class.getDeclaredField("enabled");
        enabled.setAccessible(true);
        enabled.set(null, values);
    }

    private static void choices(String[] values) throws ReflectiveOperationException {
        Field chosen = Settings.class.getDeclaredField("chosen");
        chosen.setAccessible(true);
        chosen.set(null, values);
    }

    private static void choose(int choice, String value) throws ReflectiveOperationException {
        String[] values = Features.CHOICE_DEFAULT.clone();
        Field chosen = Settings.class.getDeclaredField("chosen");
        chosen.setAccessible(true);
        String[] now = (String[]) chosen.get(null);
        System.arraycopy(now, 0, values, 0, values.length);
        values[choice] = value;
        choices(values);
    }

    /** A chat list holding [rows], the first at [first] in Twitch's list. */
    private ViewGroup list(int first, List<Row> rows) {
        ViewGroup list = mock(ViewGroup.class);
        when(list.getChildCount()).thenReturn(rows.size());
        for (int i = 0; i < rows.size(); i++) {
            when(list.getChildAt(i)).thenReturn(rows.get(i).view);
            positions.put(rows.get(i).view, first + i);
        }
        return list;
    }

    /** One frame of [look]. */
    private void frame(ChatLook.Look look) {
        try (MockedStatic<ChatLook> chat = mockStatic(ChatLook.class, CALLS_REAL_METHODS)) {
            chat.when(() -> ChatLook.positionOf(any())).thenAnswer(call -> positions.getOrDefault(call.getArgument(0), -1));
            assertTrue(look.onPreDraw());
        }
    }

    @Test
    public void textIsSizedAsChosenAndAgainAfterTwitchSizesItAgain() throws ReflectiveOperationException {
        Text text = new Text(40f, 0xFFEFEFF1);
        ChatLook.Look look = new ChatLook.Look(list(0, Arrays.asList(new Row(text))));
        frame(look);
        assertEquals(46f, text.size, 0.01f);
        frame(look);
        assertEquals(1, text.sets);
        text.size = 40f;
        frame(look);
        assertEquals(46f, text.size, 0.01f);
        choose(Features.CHOICE_CHAT_LOOK_TEXT_SIZE, "larger");
        choose(Features.CHOICE_CHAT_LOOK_SPACING, "roomier");
        frame(look);
        assertEquals(52f, text.size, 0.01f);
        assertEquals(1.4f, text.spacing, 0.001f);
        choose(Features.CHOICE_CHAT_LOOK_TEXT_SIZE, "small");
        choose(Features.CHOICE_CHAT_LOOK_SPACING, "roomy");
        frame(look);
        assertEquals(34f, text.size, 0.01f);
        assertEquals(1.2f, text.spacing, 0.001f);
        choose(Features.CHOICE_CHAT_LOOK_TEXT_SIZE, "standard");
        choose(Features.CHOICE_CHAT_LOOK_SPACING, "standard");
        frame(look);
        assertEquals(40f, text.size, 0.01f);
        assertEquals(1f, text.spacing, 0.001f);
    }

    @Test
    public void theSpacingAlsoGivesEachRowRoomAboveAndBelowAndAgainAfterTwitchPadsItAgain() throws ReflectiveOperationException {
        Row row = new Row(new Text(40f, 0xFFEFEFF1));
        Row empty = new Row();
        ChatLook.Look look = new ChatLook.Look(list(0, Arrays.asList(row, empty)));
        frame(look);
        assertEquals(6, row.top);
        assertEquals(0, row.pads);
        choose(Features.CHOICE_CHAT_LOOK_SPACING, "roomier");
        frame(look);
        // The text is 46px (large), so 0.4 of it above and below.
        assertEquals(6 + 18, row.top);
        assertEquals(6 + 18, row.bottom);
        frame(look);
        assertEquals(1, row.pads);
        row.top = 6;
        row.bottom = 4;
        frame(look);
        assertEquals(6 + 18, row.top);
        assertEquals(4 + 18, row.bottom);
        choose(Features.CHOICE_CHAT_LOOK_SPACING, "standard");
        frame(look);
        assertEquals(6, row.top);
        assertEquals(4, row.bottom);
        assertEquals(6, empty.top);
    }

    @Test
    public void everyOtherRowIsTintedAndTwitchsOwnBackgroundsAreLeftAlone() throws ReflectiveOperationException {
        Row first = new Row(new Text(40f, 0xFFEFEFF1)), second = new Row(new Text(40f, 0xFFEFEFF1));
        Row highlighted = new Row(new Text(40f, 0xFFEFEFF1)), empty = new Row();
        Drawable twitch = new ColorDrawable(0);
        highlighted.background = twitch;
        ViewGroup list = list(10, Arrays.asList(first, second, highlighted, empty));
        ChatLook.Look look = new ChatLook.Look(list);
        frame(look);
        assertNull(first.background);
        assertTrue(second.background instanceof ColorDrawable);
        assertSame(twitch, highlighted.background);
        assertTrue(empty.background instanceof ColorDrawable);
        Drawable tint = second.background;
        frame(look);
        assertSame(tint, second.background);
        // The rows scroll by one: the tint moves with the parity.
        positions.put(first.view, 11);
        positions.put(second.view, 12);
        frame(look);
        assertTrue(first.background instanceof ColorDrawable);
        assertNull(second.background);
        choose(Features.CHOICE_CHAT_LOOK_ROWS, "plain");
        frame(look);
        assertNull(first.background);
        assertSame(twitch, highlighted.background);
    }

    @Test
    public void theTintFollowsTheTextsShade() {
        assertEquals(0x14FFFFFF, ChatLook.tint(0xFFEFEFF1));
        assertEquals(0x0E000000, ChatLook.tint(0xFF0E0E10));
        assertEquals(1f, ChatLook.scale("unknown"), 0f);
    }

    @Test
    public void offOrAfterAFailureNothingChanges() throws ReflectiveOperationException {
        Text text = new Text(40f, 0xFFEFEFF1);
        ChatLook.Look look = new ChatLook.Look(list(1, Arrays.asList(new Row(text))));
        boolean[] values = Features.DEFAULT_ON.clone();
        values[Features.CHAT_LOOK] = false;
        switches(values);
        frame(look);
        assertEquals(40f, text.size, 0f);
        switches(Arrays.copyOf(Features.DEFAULT_ON, Features.CHAT_LOOK));
        frame(look);
        assertEquals(40f, text.size, 0f);
        assertTrue(Guard.failed(Features.CHAT_LOOK));
    }

    @Test
    public void theListIsFollowedWhileOnOnly() throws ReflectiveOperationException {
        ViewGroup list = mock(ViewGroup.class);
        ViewTreeObserver observer = mock(ViewTreeObserver.class), floating = mock(ViewTreeObserver.class);
        when(observer.isAlive()).thenReturn(true);
        when(floating.isAlive()).thenReturn(true);
        when(list.getViewTreeObserver()).thenReturn(observer);
        when(list.isAttachedToWindow()).thenReturn(true);
        assertSame(list, ChatLook.list(list));
        verify(observer).addOnPreDrawListener(any(ChatLook.Look.class));
        // Closed with its stream: the list is taken off the main screen's observer it was put on, not the one a list
        // off its window hands out, which kept it there for every stream opened (QA 1.1.0, Q13b).
        org.mockito.ArgumentCaptor<View.OnAttachStateChangeListener> watch = org.mockito.ArgumentCaptor.forClass(View.OnAttachStateChangeListener.class);
        verify(list).addOnAttachStateChangeListener(watch.capture());
        when(list.getViewTreeObserver()).thenReturn(floating);
        watch.getValue().onViewDetachedFromWindow(list);
        verify(observer).removeOnPreDrawListener(any(ChatLook.Look.class));
        verify(floating, never()).removeOnPreDrawListener(any());
        // Back on screen (a stream opened again): followed on its window again.
        watch.getValue().onViewAttachedToWindow(list);
        verify(floating).addOnPreDrawListener(any(ChatLook.Look.class));
        View notAList = mock(View.class);
        assertSame(notAList, ChatLook.list(notAList));
        verify(notAList, never()).getViewTreeObserver();
        boolean[] values = Features.DEFAULT_ON.clone();
        values[Features.CHAT_LOOK] = false;
        switches(values);
        ViewGroup off = mock(ViewGroup.class);
        assertSame(off, ChatLook.list(off));
        verify(off, never()).getViewTreeObserver();
        switches(Features.DEFAULT_ON.clone());
        when(list.getViewTreeObserver()).thenThrow(new IllegalStateException("dead"));
        values = Features.DEFAULT_ON.clone();
        values[Features.CHAT_LOOK] = true;
        switches(values);
        assertSame(list, ChatLook.list(list));
        assertTrue(Guard.failed(Features.CHAT_LOOK));
        // A list that takes no listener at all: the hook catches it, and Twitch gets its list.
        io.github.sabopura.violatv.core.Switches.unfail(Features.CHAT_LOOK);
        ViewGroup refusing = mock(ViewGroup.class);
        org.mockito.Mockito.doThrow(new IllegalStateException("a newer Android")).when(refusing).addOnAttachStateChangeListener(any());
        assertSame(refusing, ChatLook.list(refusing));
        assertTrue(Guard.failed(Features.CHAT_LOOK));
    }
}
