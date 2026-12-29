package app.voidhack.extension.applemusic.library;

import org.junit.Test;
import org.w3c.dom.Element;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Pattern;
import javax.xml.parsers.DocumentBuilderFactory;

import app.voidhack.extension.applemusic.library.SmartPlaylistCollage.Song;

import static app.voidhack.extension.applemusic.library.SmartPlaylistCollage.slotIndices;
import static org.junit.Assert.*;

public class SmartPlaylistCollageTest {
    private static Song song(String name, String album) {
        return new Song(name, name, "Artist", album, album, "", "", "");
    }

    @Test public void fullSquareCheckerboardAndFourCorners() {
        assertArrayEquals(new int[]{0}, slotIndices(1));
        assertArrayEquals(new int[]{0, 1, 1, 0}, slotIndices(2));
        assertArrayEquals(new int[]{0, 1, 2, 0}, slotIndices(3));
        assertArrayEquals(new int[]{0, 1, 2, 3}, slotIndices(4));
        assertThrows(IllegalArgumentException.class, () -> slotIndices(0));
        assertThrows(IllegalArgumentException.class, () -> slotIndices(5));
    }

    @Test public void replacementPreservesOtherCornersAndMatchesAcrossSources() {
        var choice = new SmartPlaylistCollage();
        Song a = song("Dawn", "A"), b = song("Noon", "B"), c = song("Night", "C");
        Song d = song("Ocean", "D"), e = song("Waves", "E");
        choice.autoPick(List.of(a, b, c, d));
        choice.toggle(e);
        assertEquals(List.of(a, b, c, d), choice.selected());
        choice.tapSlot(1);
        assertNull(choice.at(1));
        assertEquals(2, choice.indexOf(c));
        choice.toggle(e);
        assertEquals(List.of(a, e, c, d), choice.selected());
        choice.toggle(song("Dawn", "A"));
        assertEquals(List.of(e, c, d), choice.selected());
    }

    @Test public void autoPickPrefersDistinctAlbumsThenBackfillsInSourceOrder() {
        var choice = new SmartPlaylistCollage();
        Song a = song("Dawn", "A"), b = song("Noon", "A"), c = song("Night", "B");
        Song d = song("Ocean", "C"), e = song("Waves", "D");
        choice.autoPick(List.of(a, a, b, c, d, e));
        assertEquals(List.of(a, c, d, e), choice.selected());
        choice.autoPick(List.of(a, a, b, c));
        assertEquals(List.of(a, c, b), choice.selected());
        choice.autoPick(List.of());
        assertTrue(choice.selected().isEmpty());
        choice.tapSlot(3);
        choice.toggle(e);
        assertSame(e, choice.at(3));
    }

    @Test public void englishAndJapaneseHaveMatchingKeysAndArguments() throws Exception {
        var en = strings("values");
        assertTrue(en.containsKey("voidhack_library_smart_cover_collage"));
        assertEquals(List.of("%1$d"), en.get("voidhack_library_smart_download_started"));
        assertTrue(en.containsKey("voidhack_library_smart_download_already"));
        assertEquals(en, strings("values-ja"));
    }

    private static Map<String, List<String>> strings(String dir) throws Exception {
        var args = Pattern.compile("%(?:[0-9]+\\$)?[a-zA-Z]");
        Map<String, List<String>> result = new TreeMap<>();
        try (var xml = SmartPlaylistCollageTest.class.getResourceAsStream(
                "/applemusic/smartplaylists/" + dir + "/strings.xml")) {
            assertNotNull(xml);
            var nodes = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xml).getElementsByTagName("string");
            for (int i = 0; i < nodes.getLength(); i++) {
                Element node = (Element) nodes.item(i);
                String name = node.getAttribute("name");
                assertNull(name, result.put(name, args.matcher(node.getTextContent()).results()
                        .map(match -> match.group()).sorted().collect(java.util.stream.Collectors.toList())));
            }
        }
        return result;
    }
}
