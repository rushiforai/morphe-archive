package io.github.sabopura.violatv.chat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Patched;
import io.github.sabopura.violatv.core.Switches;

/** The chat's preview follows each chat feature as the chat itself draws it. */
public class ChatSampleTest {
    private static final int TEXT = 0xFFEFEFF1;

    @Before
    @After
    public void reset() {
        Switches.reset();
    }

    private static boolean has(ChatSample.Line line, int kind) {
        for (ChatSample.Part part : line.parts) if (part.kind == kind) return true;
        return false;
    }

    @Test
    public void asTwitchDrawsItWhileEveryFeatureIsOff() {
        for (int feature : new int[] {Features.CHAT_FILTERS, Features.CHAT_LOOK, Features.CHAT_FIRST_MESSAGE,
                Features.CHAT_DELETED_MESSAGES, Features.EMOTES_THIRD_PARTY}) {
            Switches.set(feature, false);
        }
        List<ChatSample.Line> lines = ChatSample.lines(true, TEXT);
        assertEquals(6, lines.size());
        assertEquals(ChatSample.BADGE, lines.get(0).parts.get(0).kind);
        assertTrue(has(lines.get(0), ChatSample.EMOTE));
        assertFalse(has(lines.get(2), ChatSample.THIRD_PARTY_EMOTE));
        assertEquals("<メッセージが削除されました>", lines.get(5).parts.get(lines.get(5).parts.size() - 1).text);
        for (ChatSample.Line line : lines) assertEquals(0, line.background);
        assertEquals(1f, ChatSample.scale(), 0f);
        assertEquals(1f, ChatSample.spacing(), 0f);
        assertEquals(0, ChatSample.gap(40f));
        assertEquals("<message deleted>", ChatSample.lines(false, TEXT).get(5).parts.get(ChatSample.lines(false, TEXT).get(5).parts.size() - 1).text);
    }

    @Test
    public void eachFeatureShowsAsItDrawsInTheChat() {
        for (int feature : new int[] {Features.CHAT_TIMESTAMPS, Features.CHAT_HIDE_BADGES, Features.CHAT_EMOTES_AS_TEXT, Features.CHAT_THIRD_PARTY_BADGES,
                Features.CHAT_PRONOUNS, Features.EMOTES_THIRD_PARTY, Features.CHAT_DELETED_MESSAGES, Features.CHAT_FIRST_MESSAGE, Features.CHAT_FILTERS,
                Features.CHAT_LOOK}) {
            Switches.set(feature, true);
        }
        Switches.choose(Features.CHOICE_CHAT_LOOK_TEXT_SIZE, "larger");
        Switches.choose(Features.CHOICE_CHAT_LOOK_SPACING, "roomier");
        List<ChatSample.Line> lines = ChatSample.lines(false, TEXT);
        assertEquals("21:04 ", lines.get(0).parts.get(0).text);
        assertEquals(Timestamps.GREY, lines.get(0).parts.get(0).color);
        assertFalse("badges hidden, the bot badge is the only one", has(lines.get(0), ChatSample.BADGE));
        assertEquals(ChatSample.BOT, lines.get(2).parts.get(1).color);
        assertFalse(has(lines.get(0), ChatSample.EMOTE));
        assertTrue(has(lines.get(2), ChatSample.THIRD_PARTY_EMOTE));
        assertEquals("(He/Him) ", lines.get(1).parts.get(2).text);
        assertTrue(lines.get(5).parts.get(lines.get(5).parts.size() - 1).struck);
        assertEquals(RowPaint.FIRST, lines.get(3).background);
        assertEquals(RowPaint.HIGHLIGHT, lines.get(4).background);
        assertEquals(ChatLook.tint(TEXT), lines.get(1).background);
        assertEquals(1.3f, ChatSample.scale(), 0f);
        assertEquals(1.4f, ChatSample.spacing(), 0f);
        assertEquals(16, ChatSample.gap(40f));
    }
}
