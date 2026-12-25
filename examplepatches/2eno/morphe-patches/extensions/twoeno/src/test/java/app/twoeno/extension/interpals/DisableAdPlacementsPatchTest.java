package app.twoeno.extension.interpals;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class DisableAdPlacementsPatchTest {
    @Test
    void disablesPlacementsInPlainJson() {
        String json = "{\"placements\":[{\"id\":\"banner\",\"enabled\":true},"
                + "{\"id\":\"interstitial\",\"enabled\": false},"
                + "{\"id\":\"rewarded\",\"enabled\": true}]}";
        Object[] result = DisableAdPlacementsPatch.disablePlacements(json);
        assertEquals("{\"placements\":[{\"id\":\"banner\",\"enabled\":false},"
                + "{\"id\":\"interstitial\",\"enabled\": false},"
                + "{\"id\":\"rewarded\",\"enabled\": false}]}", result[0]);
        assertEquals(2, result[1]);
    }

    @Test
    void disablesPlacementsWithEscapedQuotes() {
        // The ad config can arrive escaped inside another JSON string.
        String json = "{\\\"placements\\\":[{\\\"id\\\":\\\"banner\\\",\\\"enabled\\\":true},"
                + "{\\\"id\\\":\\\"native\\\",\\\"enabled\\\": false}]}";
        Object[] result = DisableAdPlacementsPatch.disablePlacements(json);
        assertEquals("{\\\"placements\\\":[{\\\"id\\\":\\\"banner\\\",\\\"enabled\\\":false},"
                + "{\\\"id\\\":\\\"native\\\",\\\"enabled\\\": false}]}", result[0]);
        assertEquals(1, result[1]);
    }

    @Test
    void countsOnlyTheDisabledPlacements() {
        String json = "{\"a\":{\"enabled\":true},\"b\":{\"enabled\":false},\"c\":{\"enabled\":true}}";
        Object[] result = DisableAdPlacementsPatch.disablePlacements(json);
        assertEquals("{\"a\":{\"enabled\":false},\"b\":{\"enabled\":false},\"c\":{\"enabled\":false}}",
                result[0]);
        assertEquals(2, result[1]);
    }

    @Test
    void toleratesWhitespaceAroundTheColon() {
        String json = "{\"placement\" : true,\"enabled\"  :  true}";
        Object[] result = DisableAdPlacementsPatch.disablePlacements(json);
        assertEquals("{\"placement\" : true,\"enabled\"  :  false}", result[0]);
        assertEquals(1, result[1]);
    }

    @Test
    void leavesJsonWithoutPlacementsUntouched() {
        String json = "{\"version\":3,\"ads\":true}";
        Object[] result = DisableAdPlacementsPatch.disablePlacements(json);
        assertEquals(json, result[0]);
        assertEquals(0, result[1]);
    }
}
