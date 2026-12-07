package io.github.sabopura.violatv.emotes;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.json.JSONException;
import org.junit.Test;

/** The three services' answers, as their public APIs give them, become codes and image addresses. */
public class EmoteSetsTest {
    @Test
    public void betterTtvGivesItsGlobalListAndAChannelsOwnAndSharedEmotes() throws JSONException {
        Map<String, String> global = EmoteSets.bttv(" [{\"id\":\"1\",\"code\":\"KEKW\"}] ");
        assertEquals("https://cdn.betterttv.net/emote/1/2x", global.get("KEKW"));
        Map<String, String> channel = EmoteSets.bttv("{\"channelEmotes\":[{\"id\":\"2\",\"code\":\"cohhO\"}],\"sharedEmotes\":[{\"id\":\"3\",\"code\":\"catJAM\"}]}");
        assertEquals(2, channel.size());
        assertEquals("https://cdn.betterttv.net/emote/3/2x", channel.get("catJAM"));
        assertTrue(EmoteSets.bttv("{\"id\":\"x\"}").isEmpty());
    }

    @Test
    public void frankerFaceZTakesTheDoubleSizeImageWhereThereIsOne() throws JSONException {
        Map<String, String> emotes = EmoteSets.ffz("{\"room\":{},\"sets\":{\"1\":{\"emoticons\":["
                + "{\"name\":\"OMEGALUL\",\"urls\":{\"1\":\"https://cdn.frankerfacez.com/emote/1/1\",\"2\":\"https://cdn.frankerfacez.com/emote/1/2\"}},"
                + "{\"name\":\"ZreknarF\",\"urls\":{\"1\":\"//cdn.frankerfacez.com/emote/2/1\"}}]},\"2\":{}}}");
        assertEquals("https://cdn.frankerfacez.com/emote/1/2", emotes.get("OMEGALUL"));
        assertEquals("https://cdn.frankerfacez.com/emote/2/1", emotes.get("ZreknarF"));
        assertTrue(EmoteSets.ffz("{\"error\":\"No such room\"}").isEmpty());
    }

    @Test
    public void oneBrokenEntryLeavesOutThatEmoteOnly() throws JSONException {
        // A broken entry once dropped the service's whole list (QA 1.1.0, R2-43).
        Map<String, String> bttv = EmoteSets.bttv("[{\"id\":\"1\"},{\"id\":\"2\",\"code\":\"KEKW\"},7]");
        assertEquals(1, bttv.size());
        assertEquals("https://cdn.betterttv.net/emote/2/2x", bttv.get("KEKW"));
        Map<String, String> ffz = EmoteSets.ffz("{\"sets\":{\"1\":{\"emoticons\":[{\"name\":\"NoUrls\"},"
                + "{\"name\":\"OMEGALUL\",\"urls\":{\"1\":\"https://cdn.frankerfacez.com/emote/1/1\"}}]}}}");
        assertEquals(1, ffz.size());
        assertEquals("https://cdn.frankerfacez.com/emote/1/1", ffz.get("OMEGALUL"));
    }

    @Test
    public void aJsonNullOrABrokenSetLeavesOutThatPartOnly() throws JSONException {
        // Android reads a JSON null as the text "null"; one null set stopped the whole list (QA 1.1.0, Q6-V5).
        Map<String, String> ffz = EmoteSets.ffz("{\"sets\":{\"1\":null,\"2\":7,\"3\":{\"emoticons\":[{\"name\":\"A\",\"urls\":{\"1\":\"https://cdn.frankerfacez.com/emote/1/1\",\"2\":null}},"
                + "{\"name\":null,\"urls\":{\"1\":\"https://cdn.frankerfacez.com/emote/2/1\"}}]}}}");
        assertEquals(1, ffz.size());
        assertEquals("https://cdn.frankerfacez.com/emote/1/1", ffz.get("A"));
        Map<String, String> bttv = EmoteSets.bttv("[{\"id\":\"1\",\"code\":null},{\"id\":null,\"code\":\"B\"},{\"id\":\"3\",\"code\":\"C\"}]");
        assertEquals(java.util.Collections.singleton("C"), bttv.keySet());
        Map<String, String> seventv = EmoteSets.seventv("{\"emotes\":[{\"name\":null,\"data\":{\"host\":{\"url\":\"//cdn.7tv.app/emote/1\"}}},"
                + "{\"name\":\"D\",\"data\":{\"host\":{\"url\":null}}},{\"name\":\"E\",\"data\":{\"host\":{\"url\":\"//cdn.7tv.app/emote/3\"}}}]}", new java.util.HashSet<>());
        assertEquals(java.util.Collections.singleton("E"), seventv.keySet());
    }

    @Test
    public void sevenTvGivesAnEmoteSetOrAUsersSet() throws JSONException {
        String emote = "{\"name\":\"peepoHey\",\"data\":{\"host\":{\"url\":\"//cdn.7tv.app/emote/9\"}}}";
        assertEquals("https://cdn.7tv.app/emote/9/2x.webp", EmoteSets.seventv("{\"emotes\":[" + emote + "]}", new HashSet<>()).get("peepoHey"));
        String https = "{\"name\":\"Wave\",\"data\":{\"host\":{\"url\":\"https://cdn.7tv.app/emote/8\"}}}";
        assertEquals("https://cdn.7tv.app/emote/8/2x.webp", EmoteSets.seventv("{\"emote_set\":{\"emotes\":[" + https + "]}}", new HashSet<>()).get("Wave"));
        String animated = "{\"name\":\"PETPET\",\"data\":{\"animated\":true,\"host\":{\"url\":\"//cdn.7tv.app/emote/7\"}}}";
        assertEquals("an animated one's still frame", "https://cdn.7tv.app/emote/7/2x_static.webp", EmoteSets.seventv("{\"emotes\":[" + animated + "]}", new HashSet<>()).get("PETPET"));
        assertTrue(EmoteSets.seventv("{\"emote_set\":null}", new HashSet<>()).isEmpty());
        assertTrue(EmoteSets.seventv("{\"emote_set\":{}}", new HashSet<>()).isEmpty());
    }

    @Test
    public void sevenTvsZeroWidthEmotesAreNotedAndABrokenEntryIsLeftOut() throws JSONException {
        Set<String> overlays = new HashSet<>();
        Map<String, String> emotes = EmoteSets.seventv("{\"emotes\":["
                + "{\"name\":\"RainTime\",\"flags\":1,\"data\":{\"animated\":true,\"host\":{\"url\":\"//cdn.7tv.app/emote/1\"}}},"
                + "{\"name\":\"SantaHat\",\"flags\":0,\"data\":{\"flags\":256,\"host\":{\"url\":\"//cdn.7tv.app/emote/2\"}}},"
                + "{\"name\":\"broken\",\"data\":{}},"
                + "{\"name\":\"Wave\",\"flags\":2,\"data\":{\"flags\":1,\"host\":{\"url\":\"//cdn.7tv.app/emote/3\"}}}]}", overlays);
        assertEquals(3, emotes.size());
        assertEquals(new HashSet<>(java.util.Arrays.asList("RainTime", "SantaHat")), overlays);
    }

    @Test
    public void theChatTakesA7tvEmotesMovingImageAndOtherAddressesAsTheyAre() {
        assertEquals("https://cdn.7tv.app/emote/7/2x.webp", EmoteSets.moving("https://cdn.7tv.app/emote/7/2x_static.webp"));
        assertEquals("https://cdn.7tv.app/emote/8/2x.webp", EmoteSets.moving("https://cdn.7tv.app/emote/8/2x.webp"));
        assertEquals("https://cdn.betterttv.net/emote/1/2x", EmoteSets.moving("https://cdn.betterttv.net/emote/1/2x"));
        assertEquals("https://example.com/2x_static.webp", EmoteSets.moving("https://example.com/2x_static.webp"));
    }

    /** The review of R1a: an address with a port was taken, and one with its host in capitals was no longer known as 7TV's. */
    @Test
    public void anImageAddressNamesNoPortAndKeepsTheRegistrysSpellingOfItsHost() {
        assertEquals(null, EmoteSets.image("https://cdn.7tv.app:8443/emote/1", "cdn.7tv.app"));
        String still = EmoteSets.image("//CDN.7TV.APP/emote/1", "cdn.7tv.app") + EmoteSets.STILL;
        assertEquals("https://cdn.7tv.app/emote/1/2x.webp", EmoteSets.moving(still));
    }

    /** An image an answer places on another host, or over plain http, is left out: only the registry's hosts are asked (QA 1.1.0, R1a-2). */
    @Test
    public void imagesComeOnlyOverHttpsFromTheServicesOwnHosts() throws JSONException {
        Map<String, String> ffz = EmoteSets.ffz("{\"sets\":{\"1\":{\"emoticons\":["
                + "{\"name\":\"Plain\",\"urls\":{\"1\":\"http://cdn.frankerfacez.com/emote/1/1\"}},"
                + "{\"name\":\"Elsewhere\",\"urls\":{\"1\":\"https://tracker.example/emote/2/1\"}},"
                + "{\"name\":\"Posing\",\"urls\":{\"1\":\"https://cdn.frankerfacez.com@tracker.example/emote/3/1\"}},"
                + "{\"name\":\"Kept\",\"urls\":{\"1\":\"//cdn.frankerfacez.com/emote/4/1\"}}]}}}");
        assertEquals(java.util.Collections.singletonMap("Kept", "https://cdn.frankerfacez.com/emote/4/1"), ffz);
        Map<String, String> seventv = EmoteSets.seventv("{\"emotes\":["
                + "{\"name\":\"Plain\",\"data\":{\"host\":{\"url\":\"http://cdn.7tv.app/emote/1\"}}},"
                + "{\"name\":\"Elsewhere\",\"data\":{\"host\":{\"url\":\"//tracker.example/emote/2\"}}},"
                + "{\"name\":\"Unreadable\",\"data\":{\"host\":{\"url\":\"//cdn.7tv.app/emote/a b\"}}},"
                + "{\"name\":\"Kept\",\"data\":{\"host\":{\"url\":\"//cdn.7tv.app/emote/3\"}}}]}", new HashSet<>());
        assertEquals(java.util.Collections.singletonMap("Kept", "https://cdn.7tv.app/emote/3/2x.webp"), seventv);
    }
}
