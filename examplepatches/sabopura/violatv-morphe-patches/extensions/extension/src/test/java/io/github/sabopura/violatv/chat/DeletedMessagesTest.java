package io.github.sabopura.violatv.chat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.text.SpannableStringBuilder;
import android.text.SpannedString;
import android.text.style.ForegroundColorSpan;
import android.text.style.StrikethroughSpan;

import java.util.HashMap;
import java.util.Map;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedConstruction;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/** E7: a deleted line keeps its message struck through, and a clear of the whole chat clears no one. */
public class DeletedMessagesTest {
    private static final String LINE = "viewer: hello there";
    private final Object name = new Object();

    @Before
    @After
    public void reset() {
        Switches.reset();
    }

    private static SpannedString line(String text, Object name, int nameEnd) {
        SpannedString line = mock(SpannedString.class);
        when(line.length()).thenReturn(text.length());
        when(line.toString()).thenReturn(text);
        when(line.subSequence(anyInt(), anyInt())).thenAnswer(call -> text.subSequence(call.getArgument(0), call.getArgument(1)));
        when(line.getSpanEnd(name)).thenReturn(nameEnd);
        return line;
    }

    private static SpannableStringBuilder copy(String text) {
        SpannableStringBuilder builder = mock(SpannableStringBuilder.class);
        when(builder.length()).thenReturn(text.length());
        when(builder.toString()).thenReturn(text);
        return builder;
    }

    @Test
    public void theWholeLineStaysStruckThroughWhileOn() {
        SpannedString deleted = line(LINE, name, 6);
        assertEquals(6, DeletedMessages.nameEnd(deleted, name));
        Switches.set(Features.CHAT_DELETED_MESSAGES, true);
        assertEquals(LINE.length(), DeletedMessages.nameEnd(deleted, name));
        // The placeholder's own builders append as usual.
        SpannableStringBuilder other = copy("<message deleted>");
        DeletedMessages.append(other, "x");
        verify(other).append("x");
        SpannableStringBuilder whole = copy(LINE);
        try (MockedConstruction<StrikethroughSpan> strikes = mockConstruction(StrikethroughSpan.class);
             MockedConstruction<ForegroundColorSpan> dims = mockConstruction(ForegroundColorSpan.class)) {
            assertSame(whole, DeletedMessages.append(whole, "<message deleted>"));
            verify(whole).setSpan(eq(strikes.constructed().get(0)), eq(8), eq(LINE.length()), anyInt());
            verify(whole).setSpan(eq(dims.constructed().get(0)), eq(8), eq(LINE.length()), anyInt());
        }
        verify(whole, never()).append(any(CharSequence.class));
        // A name with nothing after it: nothing to strike through.
        SpannedString empty = line("viewer", name, 6);
        DeletedMessages.nameEnd(empty, name);
        SpannableStringBuilder bare = copy("viewer");
        DeletedMessages.append(bare, "<message deleted>");
        verify(bare, never()).setSpan(any(), anyInt(), anyInt(), anyInt());
        // Without a name span, Twitch's way.
        assertEquals(-1, DeletedMessages.nameEnd(line(LINE, name, -1), name));
    }

    @Test
    public void aClearOfTheWholeChatClearsNoOne() {
        Map<String, String> clearAll = new HashMap<>();
        assertNull(DeletedMessages.clearTag(clearAll, DeletedMessages.CLEARED_USER));
        Switches.set(Features.CHAT_DELETED_MESSAGES, true);
        assertEquals("0", DeletedMessages.clearTag(clearAll, DeletedMessages.CLEARED_USER));
        clearAll.put(DeletedMessages.CLEARED_USER, "");
        assertEquals("0", DeletedMessages.clearTag(clearAll, DeletedMessages.CLEARED_USER));
        clearAll.put(DeletedMessages.CLEARED_USER, "42");
        assertEquals("42", DeletedMessages.clearTag(clearAll, DeletedMessages.CLEARED_USER));
        assertNull(DeletedMessages.clearTag(clearAll, "room-id"));
    }

    @Test
    public void aFailureRedrawsAsTwitchWould() {
        Switches.set(Features.CHAT_DELETED_MESSAGES, true);
        SpannedString broken = mock(SpannedString.class);
        when(broken.getSpanEnd(name)).thenThrow(new IllegalStateException("once")).thenReturn(3);
        assertEquals(3, DeletedMessages.nameEnd(broken, name));
        assertTrue(Guard.failed(Features.CHAT_DELETED_MESSAGES));
        Switches.reset();
        Switches.set(Features.CHAT_DELETED_MESSAGES, true);
        DeletedMessages.nameEnd(line(LINE, name, 6), name);
        SpannableStringBuilder failing = copy(LINE);
        org.mockito.Mockito.doThrow(new IllegalStateException("no")).when(failing).setSpan(any(), anyInt(), anyInt(), anyInt());
        DeletedMessages.append(failing, "<message deleted>");
        verify(failing, times(1)).append("<message deleted>");
        Map<String, String> failingTags = new HashMap<String, String>() {
            int asked;

            @Override
            public String get(Object key) {
                if (asked++ == 0) throw new IllegalStateException("busy");
                return "1";
            }
        };
        assertEquals("1", DeletedMessages.clearTag(failingTags, DeletedMessages.CLEARED_USER));
    }
}
