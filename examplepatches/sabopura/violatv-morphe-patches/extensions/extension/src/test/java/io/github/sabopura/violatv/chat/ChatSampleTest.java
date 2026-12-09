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
        ChatLook.patched = Patched.parse("{\"twitch\":\"32.2.0\",\"applied\":{\"chat.image_size\":[]},\"skipped\":{}}");
    }

    private static boolean has(ChatSample.Line line, int kind) {
        for (ChatSample.Part part : line.parts) if (part.kind == kind) return true;
        return false;
    }

    @Test
    public void asTwitchDrawsItWhileEveryFeatureIsOff() {
        for (int feature : new int[] {Features.CHAT_FILTERS, Features.CHAT_LOOK, Features.CHAT_IMAGE_SIZE, Features.CHAT_FIRST_MESSAGE,
                Features.CHAT_DELETED_MESSAGES, Features.EMOTES_THIRD_PARTY, Features.CHAT_MENTIONS}) {
            Switches.set(feature, false);
        }
        List<ChatSample.Line> lines = ChatSample.lines(true, TEXT);
        assertEquals(6, lines.size());
        assertEquals(ChatSample.BADGE, lines.get(0).parts.get(0).kind);
        assertTrue(has(lines.get(0), ChatSample.EMOTE));
        assertFalse(has(lines.get(2), ChatSample.THIRD_PARTY_EMOTE));
        assertEquals("<メッセージが削除されました>", lines.get(5).parts.get(lines.get(5).parts.size() - 1).text);
        for (ChatSample.Line line : lines) assertEquals(0, line.background);
        for (ChatSample.Line line : lines) assertEquals(0, line.mark);
        assertEquals(1f, ChatSample.scale(), 0f);
        assertEquals(1f, ChatSample.spacing(), 0f);
        assertEquals(1f, ChatSample.emoteScale(), 0f);
        assertEquals(1f, ChatSample.badgeScale(), 0f);
        assertEquals(0, ChatSample.gap(40f));
        assertEquals("<message deleted>", ChatSample.lines(false, TEXT).get(5).parts.get(ChatSample.lines(false, TEXT).get(5).parts.size() - 1).text);
    }

    @Test
    public void eachFeatureShowsAsItDrawsInTheChat() {
        for (int feature : new int[] {Features.CHAT_TIMESTAMPS, Features.CHAT_HIDE_BADGES, Features.CHAT_EMOTES_AS_TEXT, Features.CHAT_THIRD_PARTY_BADGES,
                Features.CHAT_PRONOUNS, Features.EMOTES_THIRD_PARTY, Features.CHAT_DELETED_MESSAGES, Features.CHAT_FIRST_MESSAGE, Features.CHAT_FILTERS,
                Features.CHAT_LOOK, Features.CHAT_IMAGE_SIZE}) {
            Switches.set(feature, true);
        }
        Switches.choose(Features.CHOICE_CHAT_LOOK_TEXT_SIZE, "larger");
        Switches.choose(Features.CHOICE_CHAT_LOOK_SPACING, "roomier");
        Switches.choose(Features.CHOICE_CHAT_IMAGE_SIZE_EMOTE, "larger");
        Switches.choose(Features.CHOICE_CHAT_IMAGE_SIZE_BADGE, "small");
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
        assertEquals(RowPaint.MENTION, lines.get(4).background);
        assertEquals(RowPaint.MENTION_LINE, lines.get(4).mark);
        assertEquals(ChatLook.tint(TEXT), lines.get(1).background);
        Switches.set(Features.CHAT_MENTIONS, false);
        assertEquals(RowPaint.HIGHLIGHT, ChatSample.lines(false, TEXT).get(4).background);
        assertEquals(0, ChatSample.lines(false, TEXT).get(4).mark);
        Switches.set(Features.CHAT_STREAMER_NOTES, true);
        List<ChatSample.Line> noted = ChatSample.lines(true, TEXT);
        assertEquals(7, noted.size());
        assertEquals("● ", noted.get(0).parts.get(0).text);
        assertEquals(StreamerNotes.STREAMER, noted.get(0).parts.get(0).color);
        assertEquals("haruka_tv: ", noted.get(0).parts.get(1).text);
        assertEquals("みんな来てくれてありがとう！", noted.get(0).parts.get(2).text);
        assertEquals(StreamerNotes.DARK_CARD, noted.get(0).background);
        assertEquals(StreamerNotes.LIGHT_CARD, ChatSample.lines(true, StreamerNotes.DARK_TEXT).get(0).background);
        assertEquals(1.3f, ChatSample.scale(), 0f);
        assertEquals(1.4f, ChatSample.spacing(), 0f);
        assertEquals(1.6f, ChatSample.emoteScale(), 0f);
        assertEquals(0.8f, ChatSample.badgeScale(), 0f);
        assertEquals(16, ChatSample.gap(40f));
    }

    @Test
    public void theStripOfCheersIsTheTopLine() {
        Switches.set(Features.CHAT_LAYERS, true);
        Switches.set(Features.CHAT_STREAMER_NOTES, true);
        List<ChatSample.Line> lines = ChatSample.lines(true, TEXT);
        ChatSample.Line strip = lines.get(0);
        assertEquals(ChatSample.EMOTE, strip.parts.get(0).kind);
        assertEquals("×148   草 ×96   ", strip.parts.get(1).text);
        assertEquals("+9", strip.parts.get(4).text);
        assertEquals("● ", lines.get(1).parts.get(0).text);
        Switches.set(Features.CHAT_EMOTES_AS_TEXT, true);
        Switches.set(Features.EMOTES_THIRD_PARTY, false);
        strip = ChatSample.lines(false, TEXT).get(0);
        assertEquals("Kappa ", strip.parts.get(0).text);
        assertEquals("×148   LUL ×96   ", strip.parts.get(1).text);
        assertEquals("KEKW ", strip.parts.get(2).text);
        Switches.set(Features.EMOTES_THIRD_PARTY, true);
        assertEquals(ChatSample.THIRD_PARTY_EMOTE, ChatSample.lines(false, TEXT).get(0).parts.get(2).kind);
    }

    @Test
    public void emotesAndBadgesKeepTwitchsSizeWhereThePatchLeftTheirSizesOut() {
        Switches.set(Features.CHAT_IMAGE_SIZE, true);
        Switches.choose(Features.CHOICE_CHAT_IMAGE_SIZE_EMOTE, "larger");
        Switches.choose(Features.CHOICE_CHAT_IMAGE_SIZE_BADGE, "larger");
        assertEquals(1.6f, ChatSample.emoteScale(), 0f);
        ChatLook.patched = Patched.parse("{\"twitch\":\"32.2.0\",\"applied\":{},\"skipped\":{\"chat.image_size\":\"changed\"}}");
        assertEquals(1f, ChatSample.emoteScale(), 0f);
        assertEquals(1f, ChatSample.badgeScale(), 0f);
    }

    @Test
    public void translatingShowsAMessageInAnotherLanguageWithItsTranslationUnderIt() {
        assertEquals(6, ChatSample.lines(false, TEXT).size());
        Switches.set(Features.CHAT_TRANSLATE, true);
        for (boolean japanese : new boolean[] {true, false}) {
            List<ChatSample.Line> lines = ChatSample.lines(japanese, TEXT);
            assertEquals(7, lines.size());
            ChatSample.Part translation = lines.get(3).parts.get(lines.get(3).parts.size() - 1);
            assertEquals(ChatSample.TRANSLATION, translation.kind);
            assertTrue(translation.text.startsWith("\n" + Translate.ARROW));
            assertEquals((TEXT & 0x00FFFFFF) | Translate.DIM, translation.color);
        }
        assertEquals(Translate.SIZE, ChatSample.TRANSLATION_SIZE, 0f);

        // Every display format produces the expected parts in Japanese and English.
        Switches.choose(Features.CHOICE_CHAT_TRANSLATE_STYLE, Translate.REPLACE);
        assertEquals("今のは本当にいいプレイ！", ChatSample.translated(true, TEXT).parts.get(1).text);
        assertEquals(2, ChatSample.translated(false, TEXT).parts.size());

        Switches.choose(Features.CHOICE_CHAT_TRANSLATE_STYLE, Translate.ABOVE);
        ChatSample.Line above = ChatSample.translated(true, TEXT);
        assertEquals("今のは本当にいいプレイ！", above.parts.get(1).text);
        assertEquals("\n" + Translate.ARROW + "¡Qué jugada tan buena!", above.parts.get(2).text);

        Switches.choose(Features.CHOICE_CHAT_TRANSLATE_STYLE, Translate.INLINE);
        assertEquals(" （今のは本当にいいプレイ！）", ChatSample.translated(true, TEXT).parts.get(2).text);
        assertEquals(" (What a great play!)", ChatSample.translated(false, TEXT).parts.get(2).text);

        Switches.choose(Features.CHOICE_CHAT_TRANSLATE_STYLE, Translate.TAG);
        ChatSample.Line tag = ChatSample.translated(true, TEXT);
        assertEquals("[ES] ", tag.parts.get(1).text);
        assertEquals(ChatSample.TRANSLATION, tag.parts.get(1).kind);
        assertEquals("今のは本当にいいプレイ！", tag.parts.get(2).text);
    }
}
