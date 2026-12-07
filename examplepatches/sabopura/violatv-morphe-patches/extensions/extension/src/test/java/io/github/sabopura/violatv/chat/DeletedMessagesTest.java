package io.github.sabopura.violatv.chat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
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
        when(line.charAt(anyInt())).thenAnswer(call -> text.charAt(call.getArgument(0)));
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
    public void aLineInARightToLeftLanguageStaysStruckThroughToo() {
        // Twitch starts it with the right-to-left isolate, and copies it from after that mark.
        String rtl = "⁧" + "viewer: שלום";
        SpannedString deleted = line(rtl, name, 7);
        Switches.set(Features.CHAT_DELETED_MESSAGES, true);
        assertEquals(rtl.length(), DeletedMessages.nameEnd(deleted, name));
        SpannableStringBuilder whole = copy(rtl.substring(1));
        try (MockedConstruction<StrikethroughSpan> strikes = mockConstruction(StrikethroughSpan.class);
             MockedConstruction<ForegroundColorSpan> dims = mockConstruction(ForegroundColorSpan.class)) {
            assertSame(whole, DeletedMessages.append(whole, "<message deleted>"));
            verify(whole).setSpan(eq(strikes.constructed().get(0)), eq(8), eq(rtl.length() - 1), anyInt());
        }
        verify(whole, never()).append(any(CharSequence.class));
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
        // Twitch's own read is made once, and its error goes on to Twitch.
        SpannedString broken = mock(SpannedString.class);
        IllegalStateException twitchs = new IllegalStateException("once");
        when(broken.getSpanEnd(name)).thenThrow(twitchs).thenReturn(3);
        try {
            DeletedMessages.nameEnd(broken, name);
            org.junit.Assert.fail("Twitch's own error is Twitch's");
        } catch (IllegalStateException thrown) {
            assertSame(twitchs, thrown);
        }
        verify(broken, times(1)).getSpanEnd(name);
        assertFalse(Guard.failed(Features.CHAT_DELETED_MESSAGES));
        // A failure of ViolaTV's own redrawing stops the feature, and Twitch gets its end of the name.
        SpannedString odd = mock(SpannedString.class);
        when(odd.getSpanEnd(name)).thenReturn(3);
        when(odd.length()).thenThrow(new IllegalStateException("a newer Twitch"));
        assertEquals(3, DeletedMessages.nameEnd(odd, name));
        assertTrue(Guard.failed(Features.CHAT_DELETED_MESSAGES));
        Switches.reset();
        Switches.set(Features.CHAT_DELETED_MESSAGES, true);
        DeletedMessages.nameEnd(line(LINE, name, 6), name);
        SpannableStringBuilder failing = copy(LINE);
        org.mockito.Mockito.doThrow(new IllegalStateException("no")).when(failing).setSpan(any(), anyInt(), anyInt(), anyInt());
        DeletedMessages.append(failing, "<message deleted>");
        verify(failing, times(1)).append("<message deleted>");
        Switches.reset();
        Switches.set(Features.CHAT_DELETED_MESSAGES, true);
        int[] asked = {0};
        IllegalStateException busy = new IllegalStateException("busy");
        Map<String, String> failingTags = new HashMap<String, String>() {
            @Override
            public String get(Object key) {
                asked[0]++;
                throw busy;
            }
        };
        try {
            DeletedMessages.clearTag(failingTags, DeletedMessages.CLEARED_USER);
            org.junit.Assert.fail("Twitch's own error is Twitch's");
        } catch (IllegalStateException thrown) {
            assertSame(busy, thrown);
        }
        assertEquals("read once, as without ViolaTV", 1, asked[0]);
        assertFalse(Guard.failed(Features.CHAT_DELETED_MESSAGES));
        // A check that fails after the read stops the feature, and Twitch gets the tag as it is.
        Map<String, String> clearAll = new HashMap<>();
        clearAll.put(DeletedMessages.CLEARED_USER, "");
        try (org.mockito.MockedStatic<DeletedMessages> deleted = org.mockito.Mockito.mockStatic(DeletedMessages.class, org.mockito.Mockito.CALLS_REAL_METHODS)) {
            deleted.when(DeletedMessages::on).thenThrow(new IllegalStateException("a newer Twitch"));
            assertEquals("", DeletedMessages.clearTag(clearAll, DeletedMessages.CLEARED_USER));
        }
        assertTrue(Guard.failed(Features.CHAT_DELETED_MESSAGES));
    }
}
