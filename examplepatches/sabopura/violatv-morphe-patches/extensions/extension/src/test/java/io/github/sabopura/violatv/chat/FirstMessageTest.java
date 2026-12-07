package io.github.sabopura.violatv.chat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.view.View;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/** E8: a first message's row turns green after Twitch binds it; others, and replies off, stay. */
public class FirstMessageTest {
    private final List<String> bound = new ArrayList<>();
    private final View row = mock(View.class);
    private Drawable background;

    @Before
    public void row() {
        Switches.reset();
        when(row.getBackground()).thenAnswer(call -> background);
        org.mockito.Mockito.doAnswer(call -> background = call.getArgument(0)).when(row).setBackground(any());
    }

    @After
    public void reset() {
        Switches.reset();
    }

    /** Binds [item], with the bridges reading tags from a Map item, failing for "broken" and finding no lambda for others. */
    private void bind(Object item) {
        try (MockedStatic<FirstMessage> first = mockStatic(FirstMessage.class, CALLS_REAL_METHODS);
             MockedConstruction<ColorDrawable> colors = org.mockito.Mockito.mockConstruction(ColorDrawable.class)) {
            first.when(() -> FirstMessage.rowBind(any(), any(), anyBoolean())).thenAnswer(call -> {
                if ("broken".equals(call.getArgument(1)) && !bound.contains("failed") && bound.add("failed")) throw new IllegalStateException("once");
                return bound.add(String.valueOf((Object) call.getArgument(1)));
            });
            first.when(() -> FirstMessage.itemView("holder")).thenReturn(row);
            first.when(() -> FirstMessage.makerOf(any())).thenAnswer(call -> call.getArgument(0));
            first.when(() -> FirstMessage.messageOf(any())).thenAnswer(call -> {
                if (!(call.getArgument(0) instanceof Map)) throw new ClassCastException("another lambda");
                return call.getArgument(0);
            });
            first.when(() -> FirstMessage.tagsOf(any())).thenAnswer(call -> call.getArgument(0));
            FirstMessage.bind("holder", item, false);
        }
    }

    @Test
    public void aFirstMessageTurnsGreenWhileOn() {
        Map<String, String> first = Collections.singletonMap(FirstMessage.TAG, "1");
        bind(first);
        assertNull(background);
        Switches.set(Features.CHAT_FIRST_MESSAGE, true);
        bind(first);
        assertTrue(background instanceof ColorDrawable);
        bind(Collections.singletonMap(FirstMessage.TAG, "0"));
        assertNull(background);
        bind("a notice row");
        assertEquals(4, bound.size());
    }

    @Test
    public void twitchsFailureGoesOnToTwitchOnceAndAFailedPaintStillBindsTheRow() {
        Switches.set(Features.CHAT_FIRST_MESSAGE, true);
        try {
            bind("broken");
            org.junit.Assert.fail("Twitch's own error is Twitch's");
        } catch (IllegalStateException thrown) {
            assertEquals("once", thrown.getMessage());
        }
        assertEquals("bound once, as without ViolaTV", List.of("failed"), bound);
        assertFalse(Guard.failed(Features.CHAT_FIRST_MESSAGE));
        Map<String, String> first = Collections.singletonMap(FirstMessage.TAG, "1");
        when(row.getBackground()).thenThrow(new IllegalStateException("a newer Twitch"));
        bind(first);
        assertEquals(List.of("failed", String.valueOf(first)), bound);
        assertTrue(Guard.failed(Features.CHAT_FIRST_MESSAGE));
        FirstMessage.rowBind("holder", "item", false);
        assertNull(FirstMessage.itemView("holder"));
        assertNull(FirstMessage.makerOf("item"));
        assertNull(FirstMessage.messageOf("maker"));
        assertNull(FirstMessage.tagsOf("message"));
    }

    @Test
    public void greenGoesBetweenTheHighlightAndTheStripe() {
        try (MockedConstruction<ColorDrawable> colors = org.mockito.Mockito.mockConstruction(ColorDrawable.class,
                (drawable, context) -> when(drawable.getColor()).thenReturn((Integer) context.arguments().get(0)))) {
            RowPaint.stripe(row, true, 0x10FFFFFF);
            RowPaint.first(row, true);
            assertEquals(RowPaint.over(RowPaint.FIRST, 0), ((ColorDrawable) background).getColor());
            RowPaint.highlight(row, true);
            assertEquals(RowPaint.over(RowPaint.HIGHLIGHT, 0), ((ColorDrawable) background).getColor());
        }
    }
}
