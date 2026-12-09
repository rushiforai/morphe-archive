package io.github.sabopura.violatv.chat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockStatic;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Switches;
import io.github.sabopura.violatv.emotes.Emotes;

/** chat.layers' rule: which live messages are cheers the strip counts, and which are talk that stays a row. */
public class LayerRuleTest {
    private final LayerRule rule = new LayerRule();
    private MockedStatic<Emotes> emotes;

    @Before
    public void chat() {
        Switches.reset();
        Mentions.login = null;
        Mentions.displayName = null;
        emotes = mockStatic(Emotes.class, CALLS_REAL_METHODS);
        emotes.when(() -> Emotes.urlOf(anyString())).thenAnswer(call -> "KEKW".equals(call.getArgument(0)) ? "https://cdn.7tv.app/emote/1/2x.webp" : null);
    }

    @After
    public void reset() {
        emotes.close();
        Switches.reset();
        Mentions.login = null;
    }

    private static LayerRule.Message message(String user, Map<String, String> tags, String... tokens) {
        return new LayerRule.Message(tags, user, Arrays.asList((Object[]) tokens));
    }

    private static LayerRule.Message says(String user, String text) {
        return message(user, new HashMap<>(), text(text));
    }

    private static String text(String text) {
        return "TextToken(text=" + text + "" + ChatTextTest.FLAGS + ")";
    }

    private static Map<String, String> tags(String... pairs) {
        Map<String, String> tags = new HashMap<>();
        for (int i = 0; i < pairs.length; i += 2) tags.put(pairs[i], pairs[i + 1]);
        return tags;
    }

    private LayerRule.Cheer cheer(LayerRule.Message message) {
        return rule.cheer(message, 1_000);
    }

    @Test
    public void emotesAloneAreACheerOfTheEmoteNamedMost() {
        LayerRule.Cheer cheer = cheer(message("aoi", tags(), "EmoteToken(id=25, text=Kappa)", text(" "), "EmoteToken(id=9, text=LUL)",
                "EmoteToken(id=25, text=Kappa)"));
        assertEquals("emote:Kappa", cheer.key);
        assertEquals("Kappa", cheer.label);
        assertEquals("https://static-cdn.jtvnw.net/emoticons/v2/25/default/dark/2.0", cheer.image);
        LayerRule.Cheer old = cheer(message("sora", tags(), "EmoticonToken(text=PogChamp, id=88)", text(" !!")));
        assertEquals("emote:PogChamp", old.key);
        assertTrue(old.image.contains("/88/"));
        LayerRule.Cheer theirs = cheer(says("mochi", "KEKW KEKW"));
        assertEquals("emote:KEKW", theirs.key);
        // Words parted by a full-width or a no-break space are words too (QA 1.1.0, Q6-W8).
        assertEquals("emote:KEKW", cheer(says("mochi2", "KEKW\u3000KEKW\u00A0")).key);
        assertEquals("https://cdn.7tv.app/emote/1/2x.webp", theirs.image);
    }

    @Test
    public void laughterAndStockReactionsAreCheersCountedByKind() {
        assertEquals("laugh:w", cheer(says("a", "wwwwww")).key);
        assertEquals("laugh:w", cheer(says("b", "草")).key);
        assertEquals("laugh:w", cheer(says("c", "ｗｗｗ")).key);
        assertEquals("laugh:lol", cheer(says("d", "LMAOOOO")).key);
        assertEquals("laugh:lol", cheer(says("e", "kekw")).key);
        assertEquals("laugh:ㅋ", cheer(says("f", "ㅋㅋㅋ")).key);
        assertEquals("laugh:8", cheer(says("g", "88888")).key);
        assertEquals("www", cheer(says("h", "wwwwwwwww")).label);
        assertEquals("text:g", cheer(says("i", "GG")).key);
        assertEquals("text:pog", cheer(says("j", "Pog")).key);
        assertEquals("text:かわい", cheer(says("k", "かわいい")).key);
        assertEquals("text:no", cheer(says("l", "NOOOOO")).key);
        assertEquals("text:?", cheer(says("m", "?")).key);
        assertEquals("text:?", cheer(says("n", "???")).key);
        assertEquals("text:!", cheer(says("o", "!!!")).key);
    }

    @Test
    public void talkStaysARow() {
        assertNull(cheer(says("a", "what build are you running?")));
        assertNull(cheer(says("b", "is this the new patch or the old one")));
        assertNull(cheer(says("c", "なんでそこで止まったの？")));
        assertNull(cheer(says("d", "KEKW what")));
        assertNull("a question with an emote", cheer(message("e", tags(), "EmoteToken(id=25, text=Kappa)", text(" ?"))));
        assertNull("a link", cheer(says("f", "clip at twitch.tv/x")));
        assertNull("nothing at all", cheer(message("g", tags())));
        assertNull("a GIF", cheer(message("h", tags(), "GifToken(text=dance, id=1, url=u)")));
        assertNull("a link token", cheer(message("i", tags(), "UrlToken(url=example.org, hidden=false)")));
    }

    @Test
    public void whoSentItAndWhatItAnswersKeepItTalk() {
        assertTrue(LayerRule.alwaysTalk(message("a", tags("badges", "subscriber/3,moderator/1"), text("gg"))));
        assertTrue(LayerRule.alwaysTalk(message("a", tags("badges", "broadcaster/1"), text("gg"))));
        assertTrue(LayerRule.alwaysTalk(message("a", tags("badges", "vip/1"), text("gg"))));
        assertFalse(LayerRule.alwaysTalk(message("a", tags("badges", "subscriber/12,premium/1"), text("gg"))));
        assertTrue(LayerRule.alwaysTalk(message("a", tags("mod", "1"), text("gg"))));
        assertTrue(LayerRule.alwaysTalk(message("a", tags("reply-parent-msg-id", "x"), text("gg"))));
        assertTrue(LayerRule.alwaysTalk(message("a", tags("first-msg", "1"), text("gg"))));
        assertTrue(LayerRule.alwaysTalk(message("a", tags("bits", "100"), text("gg"))));
        assertTrue(LayerRule.alwaysTalk(message("a", tags(), "MentionToken(text=@sora, userName=sora, isLocalUser=false)", text(" gg"))));
        assertTrue(LayerRule.alwaysTalk(message("a", tags(), text("＠sora gg"))));
        assertTrue("no tags", LayerRule.alwaysTalk(message("a", null, text("gg"))));
        assertTrue("no tokens", LayerRule.alwaysTalk(new LayerRule.Message(tags(), "a", null)));
        assertNull(cheer(message("a", tags(), "BitsToken(cheermote=Cheer, numBits=100)")));
    }

    @Test
    public void theViewersOwnMessagesMentionsAndHighlightsAreTalk() {
        Mentions.login = "sora";
        assertNull("the viewer's own", cheer(says("sora", "gg")));
        assertNull("names the viewer", cheer(says("aoi", "sora gg")));
        assertNotNull(cheer(says("aoi", "gg")));
        Switches.list(Features.LIST_CHAT_FILTERS_HIGHLIGHT_WORDS, "gg");
        assertNull("the chat filters highlight it", cheer(message("aoi", tags("display-name", "Aoi"), text("gg"))));
        Switches.set(Features.CHAT_FILTERS, false);
        assertNotNull(cheer(message("aoi", tags("display-name", "Aoi"), text("gg"))));
    }

    @Test
    public void theSameWordsFromThreeOthersInTenSecondsAreAWave() {
        String words = "that dodge was clean";
        assertNull(rule.cheer(says("a", words), 0));
        assertNull("the same person again", rule.cheer(says("a", words), 100));
        assertNull(rule.cheer(says("b", words), 200));
        assertNull(rule.cheer(says("c", words), 300));
        LayerRule.Cheer wave = rule.cheer(says("d", "That dodge was CLEAN"), 400);
        assertEquals("text:that dodge was clean", wave.key);
        assertEquals("That dodge …", wave.label);
        assertNull("ten seconds on, the wave is over", rule.cheer(says("e", words), 10_401));
        rule.forget();
        assertNull(rule.cheer(says("f", words), 10_402));
    }

    @Test
    public void aShortAnswerIsTalkUntilItIsAWave() {
        for (String answer : new String[] {"yes", "no", "ok", "true", "real", "あ", "1", "2"}) {
            assertNull(answer, rule.cheer(says("first", answer), 0));
        }
        assertNull(rule.cheer(says("b", "yes"), 100));
        assertNull(rule.cheer(says("c", "Yes"), 200));
        assertNotNull("three others said it", rule.cheer(says("d", "yes"), 300));
        // A vote: 1 and 11 are different answers, 10 and 100 too.
        assertEquals("text:1", LayerRule.keyOf("1"));
        assertEquals("text:11", LayerRule.keyOf("11"));
        assertEquals("text:100", LayerRule.keyOf("100"));
        assertEquals("text:no", LayerRule.keyOf("nooo"));
    }

    @Test
    public void wavesAreOfShortWordsAndEmotesDontPushThemOut() {
        String words = "that dodge was clean";
        assertNull(rule.cheer(says("a", words), 0));
        assertNull(rule.cheer(says("b", words), 100));
        assertNull(rule.cheer(says("c", words), 200));
        for (int i = 0; i < LayerRule.WAVE_KEPT + 10; i++) assertNotNull(rule.cheer(says("e" + i, "KEKW"), 300));
        for (int i = 0; i < LayerRule.WAVE_KEPT + 10; i++) assertNotNull(rule.cheer(says("p" + i, "!!!"), 300));
        assertNotNull("the emotes and the punctuation didn't push the words out", rule.cheer(says("d", words), 400));
        String pasta = "this is a copypasta of more than forty characters";
        for (String user : new String[] {"a", "b", "c", "d"}) assertNull(user, rule.cheer(says(user, pasta), 500));
    }

    @Test
    public void aSharedChatsOtherStreamerAndModeratorsAreTalk() {
        assertTrue(LayerRule.alwaysTalk(message("a", tags("badges", "subscriber/1", "source-badges", "moderator/1"), text("gg"))));
        assertTrue(LayerRule.alwaysTalk(message("a", tags("source-badges", "broadcaster/1"), text("gg"))));
        assertFalse(LayerRule.alwaysTalk(message("a", tags("source-badges", "subscriber/3"), text("gg"))));
    }

    @Test
    public void wordsSplitAtAnyWidthOfSpaceAndTheResendMarkSaysNothing() {
        assertEquals("emote:KEKW", cheer(says("a", "KEKW\u3000KEKW")).key);
        assertEquals("emote:KEKW", cheer(says("b", "KEKW " + LayerRule.TAG_SPACE)).key);
        assertEquals(cheer(says("c", "gg")).key, cheer(says("d", "gg " + LayerRule.TAG_SPACE)).key);
    }

    @Test
    public void aLabelIsCutBetweenCharactersAsOneSeesThem() {
        StringBuilder faces = new StringBuilder();
        for (int i = 0; i < 7; i++) faces.append("\uD83D\uDE02\uD83D\uDE42");
        String label = LayerRule.label(faces.toString());
        assertEquals(faces.substring(0, 22) + "\u2026", label);
        assertEquals("twelve show whole", "abcdefghijkl", LayerRule.label("abcdefghijkl"));
        assertEquals("abcdefghijk\u2026", LayerRule.label("abcdefghijklm"));
        assertEquals("text:\u3057\u3087\u3053", LayerRule.keyOf("\u3057\u3087\u3053\u30fc\u301c~"));
        assertEquals("all of it a long ending", "text:\u30fc\u30fc", LayerRule.keyOf("\u30fc\u30fc"));
    }

    @Test
    public void theHelpersReadTokensAndKeys() {
        assertEquals("Kappa", LayerRule.mostOf(Arrays.asList("Kappa", "LUL")));
        assertEquals("LUL", LayerRule.mostOf(Arrays.asList("Kappa", "LUL", "LUL")));
        assertNull(LayerRule.mostOf(Arrays.asList()));
        assertEquals("laugh:lol", LayerRule.keyOf("hahaha"));
        assertEquals("text:clip it", LayerRule.keyOf("clip it"));
        assertEquals(LayerRule.keyOf("しょこ"), LayerRule.keyOf("しょこーーー"));
        assertEquals("abcdefghijk…", LayerRule.label("abcdefghijklmnop"));
        assertNull(LayerRule.tag(tags("a", ""), "a"));
        assertTrue(LayerRule.punctuation("!?…🙂"));
        assertFalse(LayerRule.punctuation("!a"));
        assertFalse(LayerRule.punctuation("草!"));
        assertFalse(LayerRule.punctuation(""));
    }

    /**
     * Android's regular expressions refuse UNICODE_CHARACTER_CLASS (the JVM takes it): a static pattern with it fails
     * its class as it loads, and the chat shows no row at all.
     */
    @Test
    public void itsPatternsUseNoFlagAndroidRefuses() throws IllegalAccessException {
        for (Class<?> type : new Class<?>[] {LayerRule.class, Layers.class, Strip.class, ChatText.class, ChatFilters.class}) {
            for (Field field : type.getDeclaredFields()) {
                if (!Modifier.isStatic(field.getModifiers()) || field.getType() != Pattern.class) continue;
                field.setAccessible(true);
                Pattern pattern = (Pattern) field.get(null);
                assertEquals(type.getSimpleName() + "." + field.getName(), 0, pattern.flags() & Pattern.UNICODE_CHARACTER_CLASS);
            }
        }
    }
}
