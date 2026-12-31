package io.github.sabopura.violatv.watch;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.json.JSONObject;
import org.junit.Test;

import io.github.sabopura.violatv.core.MemoryPreferences;

/** The channels as GQL tells them, what was told before, and what is worth a notification. */
public class SituationsTest {
    private static final String[] NONE = {};

    private static Live live(String login, String stream, String title, String game) {
        return new Live(login, login.toUpperCase(), stream, title, game, "");
    }

    @Test
    public void gqlsAnswerSkipsGoneAndBrokenUsersAndCutsLongTexts() throws Exception {
        StringBuilder longTitle = new StringBuilder();
        for (int i = 0; i < 300; i++) longTitle.append('x');
        JSONObject data = new JSONObject("{\"users\":[null,{\"login\":\"\"},{\"login\":\"nightowl\",\"displayName\":\"夜ふかし\",\"stream\":"
                + "{\"id\":\"42\",\"title\":\"" + longTitle + "\",\"game\":{\"name\":\"Overwatch\",\"displayName\":\"オーバーウォッチ\"}}},"
                + "{\"login\":\"shroud\",\"displayName\":null,\"stream\":null},{\"login\":\"x\",\"stream\":{\"id\":\"7\",\"title\":null,\"game\":null}}]}");
        List<Live> channels = Live.read(data);
        assertEquals(3, channels.size());
        Live nightowl = channels.get(0);
        assertEquals("夜ふかし", nightowl.name);
        assertEquals("42", nightowl.stream);
        assertEquals(Live.LONGEST, nightowl.title.length());
        assertEquals("オーバーウォッチ", nightowl.gameName());
        Live shroud = channels.get(1);
        assertEquals("shroud", shroud.name);
        assertNull(shroud.stream);
        assertEquals("", channels.get(2).game);
        assertEquals("", channels.get(2).gameName());
        assertTrue(Live.read(new JSONObject("{}")).isEmpty());
    }

    @Test
    public void noMoreThanTheMostChannelsAreRead() throws Exception {
        StringBuilder users = new StringBuilder("{\"users\":[");
        for (int i = 0; i < Watch.MOST + 5; i++) users.append(i == 0 ? "" : ",").append("{\"login\":\"c").append(i).append("\"}");
        assertEquals(Watch.MOST, Live.read(new JSONObject(users + "]}")).size());
    }

    @Test
    public void aGameOfTheListAWordOfTheTitleAndTwoTogetherEachTellOnce() {
        Seen seen = new Seen(1000);
        List<Live> channels = Arrays.asList(live("nightowl", "1", "【歌枠】まったり", "Overwatch 2"), live("noob", "2", "神切った", "Overwatch 2"),
                live("shroud", null, "", ""), live("solo", "3", "chill", ""));
        List<Situations.Note> notes = Situations.find(channels, new String[] {"overwatch-2"}, new String[] {"歌枠"}, true, seen, Situations.MOST);
        assertEquals(4, notes.size());
        assertEquals(Situations.GAME, notes.get(0).kind);
        assertEquals("NIGHTOWL が Overwatch 2 を配信中", notes.get(0).titleJa);
        assertEquals("NIGHTOWL is playing Overwatch 2", notes.get(0).titleEn);
        assertEquals(Situations.WORD, notes.get(1).kind);
        assertEquals("NIGHTOWL の題に「歌枠」", notes.get(1).titleJa);
        assertEquals(Situations.GAME, notes.get(2).kind);
        Situations.Note together = notes.get(3);
        assertEquals(Situations.TOGETHER, together.kind);
        assertEquals("nightowl", together.login);
        assertEquals("NIGHTOWL と NOOB が Overwatch 2 を配信中", together.titleJa);
        assertEquals("NIGHTOWL and NOOB are playing Overwatch 2", together.titleEn);
        assertEquals("お気に入りの 2 人が同じゲーム", together.textJa);
        // The same streams tell nothing again; a new stream of the same channel does.
        assertTrue(Situations.find(channels, new String[] {"overwatch-2"}, new String[] {"歌枠"}, true, seen, Situations.MOST).isEmpty());
        List<Live> next = Arrays.asList(live("nightowl", "9", "歌枠", "Overwatch 2"));
        assertEquals(2, Situations.find(next, new String[] {"Overwatch 2"}, new String[] {"歌枠"}, true, seen, Situations.MOST).size());
    }

    @Test
    public void twoInOneGameAreToldOnceWhateverOrderTheAnswerHas() {
        Seen seen = new Seen(1000);
        List<Live> first = Arrays.asList(live("nightowl", "1", "", "Chess"), live("noob", "2", "", "Chess"));
        assertEquals(1, Situations.find(first, NONE, NONE, true, seen, Situations.MOST).size());
        // The next look's answer lists the same two streams the other way round: nothing new.
        List<Live> turned = Arrays.asList(live("noob", "2", "", "Chess"), live("nightowl", "1", "", "Chess"));
        assertTrue(Situations.find(turned, NONE, NONE, true, seen, Situations.MOST).isEmpty());
    }

    @Test
    public void withoutTogetherTwoInOneGameTellNothing() {
        List<Live> channels = Arrays.asList(live("a", "1", "", "Chess"), live("b", "2", "", "Chess"), live("c", "3", "", "Chess"));
        assertTrue(Situations.find(channels, NONE, NONE, false, new Seen(0), Situations.MOST).isEmpty());
        List<Situations.Note> three = Situations.find(channels, NONE, NONE, true, new Seen(0), Situations.MOST);
        assertEquals("A, B and C are playing Chess", three.get(0).titleEn);
        assertEquals("A、B と C が Chess を配信中", three.get(0).titleJa);
    }

    @Test
    public void aGameInTheViewersLanguageCountsAndOneLookTellsFiveAtMost() {
        Live japanese = new Live("a", "A", "1", "", "Just Chatting", "雑談");
        assertTrue(Situations.listed(new String[] {"雑談"}, japanese));
        assertFalse(Situations.listed(new String[] {"", "Chess"}, japanese));
        List<Live> channels = new ArrayList<>();
        for (int i = 0; i < 8; i++) channels.add(live("c" + i, "s" + i, "karaoke", "Game" + i));
        Seen seen = new Seen(0);
        String[] words = {"KARAOKE"};
        assertEquals(Situations.MOST, Situations.find(channels, NONE, words, true, seen, Situations.MOST).size());
        List<Situations.Note> rest = Situations.find(channels, NONE, words, true, seen, Situations.MOST);
        assertEquals(3, rest.size());
        assertEquals("c5", rest.get(0).login);
        assertEquals("c7", rest.get(2).login);
        assertTrue(Situations.find(channels, NONE, words, true, seen, Situations.MOST).isEmpty());
        assertNull(Situations.word(new String[] {"歌枠"}, "chill"));
    }

    @Test
    public void theLimitCanFallBetweenTwoReasonsOrBeforeATogetherNote() {
        String[] games = {"Chess"};
        String[] words = {"match"};
        List<Live> channels = new ArrayList<>();
        for (int i = 0; i < 5; i++) channels.add(live("c" + i, "s" + i, "match", "Chess"));
        Seen seen = new Seen(0);
        List<Situations.Note> first = Situations.find(channels, games, words, true, seen, Situations.MOST);
        assertEquals(5, first.size());
        assertEquals(Situations.GAME, first.get(4).kind);
        List<Situations.Note> second = Situations.find(channels, games, words, true, seen, Situations.MOST);
        assertEquals(5, second.size());
        assertEquals("c2", second.get(0).login);
        assertEquals(Situations.WORD, second.get(0).kind);
        List<Situations.Note> third = Situations.find(channels, games, words, true, seen, Situations.MOST);
        assertEquals(1, third.size());
        assertEquals(Situations.TOGETHER, third.get(0).kind);
        assertTrue(Situations.find(channels, games, words, true, seen, Situations.MOST).isEmpty());
    }

    @Test
    public void togetherNotesBeyondTheLimitAreStillNewOnTheNextLook() {
        List<Live> channels = new ArrayList<>();
        for (int i = 0; i < 16; i++) channels.add(live("c" + i, "s" + i, "", "Game" + (i / 2)));
        Seen seen = new Seen(0);
        assertEquals(5, Situations.find(channels, NONE, NONE, true, seen, Situations.MOST).size());
        assertEquals(3, Situations.find(channels, NONE, NONE, true, seen, Situations.MOST).size());
        assertTrue(Situations.find(channels, NONE, NONE, true, seen, Situations.MOST).isEmpty());
    }

    /** Titles and games in full-width letters, as Japanese streams write them, match the plain words and back (QA 1.1.0, R1a-3). */
    @Test
    public void fullWidthLettersMatchTheirPlainForms() {
        assertEquals("APEX", Situations.word(new String[] {"APEX"}, "【ＡＰＥＸ】ランクマ"));
        assertEquals("ａｐｅｘ", Situations.word(new String[] {"ａｐｅｘ"}, "Apex ranked"));
        assertTrue(Situations.listed(new String[] {"Ａｐｅｘ Ｌｅｇｅｎｄｓ"}, new Live("a", "A", "1", "", "Apex Legends", "Apex Legends")));
    }

    @Test
    public void whatWasToldIsKeptTwoDaysOldestFirstAndUpToTheMost() throws Exception {
        MemoryPreferences store = new MemoryPreferences();
        long day = 24L * 60 * 60 * 1000;
        store.edit().putString(Seen.KEY, "{\"new\":" + (3 * day) + ",\"old\":" + day / 2 + ",\"mid\":" + (2 * day) + ",\"later\":" + (9 * day) + "}").apply();
        Seen seen = Seen.read(store, 3 * day);
        assertEquals(Arrays.asList("mid", "new"), new ArrayList<>(seen.told.keySet()));
        assertFalse(seen.first("mid"));
        for (int i = 0; i < Seen.MOST; i++) assertTrue(seen.first("k" + i));
        seen.write(store);
        Seen back = Seen.read(store, 3 * day);
        assertEquals(Seen.MOST, back.told.size());
        assertFalse(back.told.containsKey("mid"));
        assertFalse(back.told.containsKey("new"));
        store.edit().putString(Seen.KEY, "not json").apply();
        assertTrue(Seen.read(store, 0).told.isEmpty());
    }
}
