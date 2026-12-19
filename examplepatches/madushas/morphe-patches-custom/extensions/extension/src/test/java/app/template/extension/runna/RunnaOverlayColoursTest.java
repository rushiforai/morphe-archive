package app.template.extension.runna;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import org.junit.Test;

/** Unit tests for the overlay colour table and the byte-level SVG rewrite. */
public class RunnaOverlayColoursTest {

    private static byte[] bytes(String svg) {
        return svg.getBytes(StandardCharsets.US_ASCII);
    }

    private static String ascii(byte[] value) {
        return new String(value, StandardCharsets.US_ASCII);
    }

    @Test
    public void normaliseHex_accepts3And6Digits() {
        assertEquals("#FFFFFF", RunnaOverlayColours.normaliseHex("#fff"));
        assertEquals("#FFFFFF", RunnaOverlayColours.normaliseHex("FFFFFF"));
        assertEquals("#35CCB6", RunnaOverlayColours.normaliseHex("#35ccb6"));
        assertEquals("#35CCB6", RunnaOverlayColours.normaliseHex("  #35CCB6  "));
    }

    @Test
    public void normaliseHex_rejectsMalformedValues() {
        assertNull(RunnaOverlayColours.normaliseHex(null));
        assertNull(RunnaOverlayColours.normaliseHex(""));
        assertNull(RunnaOverlayColours.normaliseHex("#35ccb"));
        assertNull(RunnaOverlayColours.normaliseHex("#35ccbg"));
        assertNull(RunnaOverlayColours.normaliseHex("teal"));
    }

    @Test
    public void apply_rewritesFillAndStopColorTokens() {
        RunnaOverlayColours.Table table =
                RunnaOverlayColours.parse("{\"global\":{\"#35ccb6\":\"#ff5c8a\","
                        + "\"#f07561\":\"#88c0d0\"}}");
        assertNotNull(table);

        byte[] result = RunnaOverlayColours.apply(
                "assets_skiasvgs_shareyourrun_gradient",
                bytes("<path fill=\"#35ccb6\"/><stop stop-color=\"#f07561\"/>"),
                table);
        assertEquals("<path fill=\"#FF5C8A\"/><stop stop-color=\"#88C0D0\"/>",
                ascii(result));
    }

    @Test
    public void apply_matchesTokensCaseInsensitively() {
        RunnaOverlayColours.Table table =
                RunnaOverlayColours.parse("{\"global\":{\"#35ccb6\":\"#ff5c8a\"}}");
        byte[] upper = RunnaOverlayColours.apply(null, bytes("<path fill=\"#35CCB6\"/>"), table);
        byte[] lower = RunnaOverlayColours.apply(null, bytes("<path fill=\"#35ccb6\"/>"), table);
        assertEquals("<path fill=\"#FF5C8A\"/>", ascii(upper));
        assertEquals(ascii(lower), ascii(upper));
    }

    @Test
    public void apply_expandsThreeDigitTokens() {
        RunnaOverlayColours.Table table =
                RunnaOverlayColours.parse("{\"global\":{\"#ffffff\":\"#101010\"}}");
        byte[] result = RunnaOverlayColours.apply(null, bytes("<path fill=\"#fff\"/>"), table);
        assertEquals("<path fill=\"#101010\"/>", ascii(result));
    }

    @Test
    public void apply_returnsNullWhenNothingMatches() {
        RunnaOverlayColours.Table table =
                RunnaOverlayColours.parse("{\"global\":{\"#35ccb6\":\"#ff5c8a\"}}");
        assertNull(RunnaOverlayColours.apply(null, bytes("<path fill=\"#123456\"/>"), table));
    }

    @Test
    public void apply_returnsNullForMissingTable() {
        assertNull(RunnaOverlayColours.apply(null, bytes("<path fill=\"#fff\"/>"), null));
    }

    @Test
    public void apply_doesNotTouchSvgReferences() {
        RunnaOverlayColours.Table table =
                RunnaOverlayColours.parse("{\"global\":{\"#aaaaaa\":\"#101010\","
                        + "\"#35ccb6\":\"#ff5c8a\"}}");
        // A 6-digit hex reference (url(#aaaaaa)) must survive byte for byte, while
        // a real colour token in the same file still rewrites.
        byte[] result = RunnaOverlayColours.apply(
                null,
                bytes("<linearGradient id=\"g1\"><path fill=\"url(#aaaaaa)\"/>"
                        + "<path fill=\"#35ccb6\"/></linearGradient>"),
                table);
        assertEquals("<linearGradient id=\"g1\"><path fill=\"url(#aaaaaa)\"/>"
                + "<path fill=\"#FF5C8A\"/></linearGradient>", ascii(result));

        // When the only occurrence is the reference, nothing changes at all.
        assertNull(RunnaOverlayColours.apply(
                null, bytes("<path fill=\"url(#aaaaaa)\"/>"), table));
    }

    @Test
    public void apply_perOverlayOverrideBeatsGlobal() {
        RunnaOverlayColours.Table parsed = RunnaOverlayColours.parse("{\"global\":{\"#35ccb6\":"
                + "\"#ff5c8a\"},\"overlays\":{\"assets_skiasvgs_shareyourrun_gradient\":"
                + "{\"#35ccb6\":\"#00ff00\"}}}");

        byte[] own = RunnaOverlayColours.apply(
                "assets_skiasvgs_shareyourrun_gradient",
                bytes("<path fill=\"#35ccb6\"/>"), parsed);
        byte[] other = RunnaOverlayColours.apply(
                "assets_skiasvgs_confetti", bytes("<path fill=\"#35ccb6\"/>"), parsed);
        assertEquals("<path fill=\"#00FF00\"/>", ascii(own));
        assertEquals("<path fill=\"#FF5C8A\"/>", ascii(other));
    }

    @Test
    public void parse_dropsMalformedEntriesAndSelfMappings() {
        RunnaOverlayColours.Table table = RunnaOverlayColours.parse(
                "{\"global\":{\"#35ccb6\":\"#ff5c8a\",\"#000000\":\"nonsense\","
                        + "\"nope\":\"#ffffff\",\"#edeeef\":\"#EDEEEF\"}}");
        assertNotNull(table);
        assertEquals(1, table.global.size());
        assertEquals("#FF5C8A", table.global.get("#35ccb6"));
        assertTrue(table.mappingFor("anything").toString().contains("#35ccb6"));
    }

    @Test
    public void parse_rejectsGarbageAndEmpty() {
        assertNull(RunnaOverlayColours.parse(null));
        assertNull(RunnaOverlayColours.parse(""));
        assertNull(RunnaOverlayColours.parse("not json"));
        assertNull(RunnaOverlayColours.parse("{\"global\":{}}"));
        assertNull(RunnaOverlayColours.parse("{}"));
    }

    @Test
    public void encode_roundTripsTheTable() {
        RunnaOverlayColours.Table table = RunnaOverlayColours.empty();
        table.global.put("#35CCB6", "#FF5C8A");
        table.overlays.put("assets_skiasvgs_confetti", Map.of("#ffffff", "#101010"));

        String json = RunnaOverlayColours.encode(table);
        RunnaOverlayColours.Table restored = RunnaOverlayColours.parse(json);
        assertNotNull(restored);
        assertEquals("#FF5C8A", restored.global.get("#35ccb6"));
        assertEquals("#101010", restored.overlays.get("assets_skiasvgs_confetti").get("#ffffff"));
        assertEquals("", RunnaOverlayColours.encode(RunnaOverlayColours.empty()));
    }

    @Test
    public void tokens_listsEveryDistinctColourOnceInOrder() {
        byte[] svg = bytes("<path fill=\"#35ccb6\"/><stop stop-color=\"#fff\"/>"
                + "<path fill=\"#35CCB6\"/><path fill=\"#f07561\"/>");
        List<String> tokens = RunnaOverlayColours.tokens(svg);
        assertEquals(List.of("#35CCB6", "#FFFFFF", "#F07561"), tokens);
    }

    @Test
    public void tokens_skipsReferences() {
        List<String> tokens = RunnaOverlayColours.tokens(
                bytes("<clipPath id=\"a\"/><path fill=\"url(#a)\"/>"));
        assertTrue(tokens.isEmpty());
    }

    @Test
    public void brandMap_routesRecurringColoursToThePalette() {
        Map<String, String> map = RunnaOverlayColours.brandMap(
                "#88C0D0", "#2E3440", "#3B4252", "#ECEFF4", "#81A1C1");
        // Ten recurring brand colours; none of these equal their target slot.
        assertEquals(10, map.size());
        assertEquals("#88C0D0", map.get("#35ccb6"));
        assertEquals("#88C0D0", map.get("#f07561"));
        assertEquals("#81A1C1", map.get("#967bb6"));
        assertEquals("#81A1C1", map.get("#8993a5"));
        assertEquals("#ECEFF4", map.get("#edeeef"));
        assertEquals("#2E3440", map.get("#161616"));
        assertEquals("#3B4252", map.get("#313131"));
        assertEquals("#ECEFF4", map.get("#ffffff"));
        assertEquals("#2E3440", map.get("#000000"));
        assertEquals("#ECEFF4", map.get("#f2f4fc"));
    }

    @Test
    public void brandMap_dropsSelfMappings() {
        Map<String, String> stock = RunnaOverlayColours.brandMap(
                "#35CCB6", "#181B21", "#252B34", "#E2E8F0", "#64748B");
        // The stock accent maps to itself, so it is dropped entirely.
        assertTrue(!stock.containsKey("#35ccb6"));
        assertNotNull(stock.get("#edeeef"));
    }
}