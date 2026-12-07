package io.github.sabopura.violatv.chat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;

import org.junit.Test;

/** A live message's text from Twitch's tokens as they print, and names found in it as whole words or anywhere. */
public class ChatTextTest {
    /** A text token's flags as Twitch prints them (AutoMod's levels), in each of its two token kinds. */
    static final String FLAGS = ", flags=AutoModFlags(identityLevel=0, sexualLevel=0, aggressiveLevel=0, profanityLevel=0)";
    static final String MESSAGE_FLAGS = ", flags=AutoModMessageFlags(identityLevel=0, sexualLevel=1, aggressiveLevel=0, profanityLevel=-1)";

    /** A censored token as Twitch 32.2.0 prints it (fpp): the word it hid, twice (o86 passes one string for both). */
    public static String censored(String word) {
        return "CensoredTextToken(text=" + word + ", trackingInfo=CensoredMessageTrackingInfo(originalMessagePart=" + word
                + ", chatFiltersTriggered=ChatFiltersTriggered(identityLanguageDetected=false, sexuallyExplicitLanguageDetected=false, "
                + "aggressiveLanguageDetected=false, profanityDetected=true)))";
    }

    /**
     * Every token kind Twitch 32.2.0 prints, with what it shows (seen, copied, searched, translated) and what the
     * viewer's lists match: the live tokens (lpp's seven kinds), the ones Twitch makes itself (dpp's six, MessageToken's
     * six), and kinds not known here (QA 1.1.0, Q6-W1).
     */
    static final String[][] KINDS = {
            // printed, shown, matched
            {"TextToken(text=hi there)", "hi there", "hi there"},
            {"TextToken(text=hi" + FLAGS + ")", "hi", "hi"},
            {censored("badword"), "*******", "badword"},
            {"MentionToken(text=@sora, userName=sora, isLocalUser=false)", "@sora", "@sora"},
            {"MentionToken(text=@sora, username=sora, isLocalUser=true)", "@sora", "@sora"},
            {"EmoteToken(id=25, text=Kappa)", "Kappa", "Kappa"},
            {"EmoteToken(text=Kappa, id=25)", "Kappa", "Kappa"},
            {"EmoticonToken(text=Kappa, id=25)", "Kappa", "Kappa"},
            {"GifToken(text=wave, id=7, url=https://g.example/7.gif)", "wave", "wave"},
            {"UrlToken(url=https://x.example, hidden=false)", "https://x.example", "https://x.example"},
            // A link Twitch hides is drawn as "link deleted": it is not shown, but the lists still match it.
            {"UrlToken(url=https://x.example, hidden=true)", null, "https://x.example"},
            {"BitsToken(cheermote=Cheermote(prefix=cheer), numBits=100)", null, null},
            {"BitsToken(prefix=cheer, numBits=100)", null, null},
            // Kinds not known here are skipped, never printed whole.
            {"StickerToken(text=hi, id=1)", null, null},
            {"CensoredTextToken(text=badword, trackingInfo=Something(else=1))", "***", null},
    };

    @Test
    public void everyKindOfTokenPrintsItsText() {
        assertEquals("hi, @sora Kappa https://x.y  gif?", ChatText.matched(Arrays.asList(
                "TextToken(text=hi, " + FLAGS + ")", "MentionToken(text=@sora, userName=sora, isLocalUser=false)",
                "TextToken(text= " + FLAGS + ")", "EmoticonToken(text=Kappa, id=25)", "TextToken(text= " + MESSAGE_FLAGS + ")",
                "UrlToken(url=https://x.y, hidden=false)", "TextToken(text= " + FLAGS + ")", "BitsToken(prefix=cheer, numBits=100)",
                "TextToken(text= " + FLAGS + ")", "GifToken(text=gif?, id=1, url=https://g)")));
        // A live message's own tokens.
        assertEquals("where is (your) badge, LUL @x", ChatText.matched(Arrays.asList(
                "TextToken(text=where is (your) badge, )", "EmoteToken(id=425618, text=LUL)", "TextToken(text= )",
                "MentionToken(text=@x, userName=x, isLocalUser=false)", "BitsToken(cheermote=Cheermote(prefix=cheer), numBits=100)")));
        // Twitch's other mention spells its field "username" (QA 1.1.0, R2-51).
        assertEquals("@sora", ChatText.part("MentionToken(text=@sora, username=sora, isLocalUser=false)"));
        assertNull(ChatText.part("EmoteToken(id=1)"));
        assertNull(ChatText.part("EmoteToken(id=1, text=x"));
        assertEquals("", ChatText.matched(null));
        assertNull(ChatText.part("SomethingNew(text=x)"));
        assertNull(ChatText.part("TextToken(text=cut off"));
        assertNull("cut off in its flags", ChatText.part("TextToken(text=a" + FLAGS.substring(0, FLAGS.length() - 1)));
        // The emote token Twitch makes prints its text first (yop in 32.2.0).
        assertEquals("LUL", ChatText.part("EmoteToken(text=LUL, id=425618)"));
    }

    @Test
    public void eachKindOfTokenShowsAndMatchesItsOwnWay() {
        for (String[] kind : KINDS) {
            assertEquals("shown: " + kind[0], kind[1], ChatText.part(kind[0]));
            assertEquals("matched: " + kind[0], kind[2] == null ? "" : kind[2], ChatText.matched(Collections.singletonList(kind[0])));
        }
    }

    @Test
    public void theWordTwitchHidIsNeverShown() {
        // Twitch draws a censored word as a star for each of its characters (u76); its token holds the word itself
        // (QA 1.1.0, Q6-W1, S23-16).
        java.util.List<String> said = Arrays.asList("TextToken(text=you )", censored("badword"), "TextToken(text= again)");
        assertEquals("*******", ChatText.part(censored("badword")));
        assertEquals("you badword again", ChatText.matched(said));
        // The word may hold the very field names around it: it is found by its length and never leaks the tracking.
        String odd = "a, trackingInfo=b";
        assertEquals(ChatText.stars(odd.length()), ChatText.part(censored(odd)));
        assertEquals(odd, ChatText.censored(censored(odd)));
        assertNull("its two copies differ", ChatText.censored(censored("ab").replace("originalMessagePart=ab", "originalMessagePart=xy")));
        assertNull(ChatText.censored("TextToken(text=x)"));
        assertEquals("****", ChatText.part(censored("😀😀")));
        assertEquals("", ChatText.part(censored("")));
    }

    @Test
    public void twitchsEmotesAreFoundEitherWayTheyPrint() {
        assertEquals("25", ChatText.emoteId("EmoteToken(id=25, text=Kappa)"));
        assertEquals("25", ChatText.emoteId("EmoteToken(text=Kappa, id=25)"));
        assertEquals("25", ChatText.emoteId("EmoticonToken(text=Kappa, id=25)"));
        assertNull(ChatText.emoteId("EmoteToken(id=25)"));
        assertNull(ChatText.emoteId("EmoteToken(id=25, text=Kappa"));
        assertNull(ChatText.emoteId("EmoticonToken(text=Kappa)"));
        assertNull(ChatText.emoteId("TextToken(text=Kappa)"));
    }

    @Test
    public void aLiveMessageSayingFlagsKeepsItsWholeText() {
        // A live text token has no flags: its text runs to the end, whatever it says (QA 1.1.0, Q6-V8).
        assertEquals("watch out, flags=spoiler the end", ChatText.matched(Collections.singletonList("TextToken(text=watch out, flags=spoiler the end)")));
        assertEquals("a, flags=0", ChatText.part("TextToken(text=a, flags=0)"));
        assertEquals("ok, flags=" + FLAGS.substring(", flags=".length()),
                ChatText.part("TextToken(text=ok, flags=" + FLAGS.substring(", flags=".length()) + FLAGS + ")"));
    }

    @Test
    public void aLongMessageIsCutAtTwitchsLimit() {
        char[] long501 = new char[501];
        Arrays.fill(long501, 'a');
        String text = ChatText.matched(Collections.singletonList("TextToken(text=" + new String(long501) + FLAGS + ")"));
        assertEquals(ChatText.LONGEST, text.length());
        // An emoji is two chars: the cut never leaves half of one at the end (QA 1.1.0, R2-08, R2-20).
        StringBuilder emoji = new StringBuilder("a");
        for (int i = 0; i < 600; i++) emoji.append("😀");
        String cut = ChatText.matched(Collections.singletonList("TextToken(text=" + emoji + ")"));
        assertEquals(ChatText.LONGEST, cut.codePointCount(0, cut.length()));
        assertFalse(Character.isHighSurrogate(cut.charAt(cut.length() - 1)));
    }

    @Test
    public void aMessageOfManyEmojiKeepsItsLastWord() {
        // Twitch counts an emoji as one of its 500: 300 of them and a word are a whole message (QA 1.1.0, Q6-V8).
        StringBuilder emoji = new StringBuilder();
        for (int i = 0; i < 300; i++) emoji.append("😀");
        String text = ChatText.matched(Arrays.asList("TextToken(text=" + emoji + " )", "TextToken(text=spoiler)"));
        assertTrue(text.endsWith(" spoiler"));
    }
}
