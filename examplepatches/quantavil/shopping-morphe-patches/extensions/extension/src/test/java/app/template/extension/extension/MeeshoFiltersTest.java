package app.template.extension.extension;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.json.JSONObject;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

/**
 * Fixtures are the real bodies captured on device (Meesho 30.2):
 * page-1 POST /api/3.0/catalogs, the sheet-toggle preview POST, the
 * sheet-apply POST ("kurta" + Category=Kurta Sets(306) + Gender=Women(443)),
 * the sort-sheet POST, and the Clear POST (isClearFilterClicked=true).
 */
public class MeeshoFiltersTest {

    private static final String P306 = "eyJmaWVsZCI6ImxhYmVscy4xIiwib3AiOiJpbiIsInZhbHVlIjoiMzA2In0=";
    private static final String P443 = "eyJmaWVsZCI6ImxhYmVscy45Iiwib3AiOiJpbiIsInZhbHVlIjoiNDQzIn0=";

    private static String page1Json() {
        return "{\"filter\":{\"type\":\"text_search\",\"sort_option\":null,"
            + "\"selected_filters\":[],\"current_row_filters\":[],\"session_state\":null,"
            + "\"selectedFilterIds\":[],\"isClearFilterClicked\":false,\"query\":\"kurta\","
            + "\"intent_payload\":null,\"is_voice_search\":false,\"is_autocorrect_reverted\":false,"
            + "\"enabled_mid_feed_filters\":false,\"mid_feed_filter_variant\":null,"
            + "\"selected_mid_feed_filter_priority\":null,\"hvf_ui_version\":null,\"hvf_config\":null,"
            + "\"selected_iso_ids\":[],\"current_row_iso_ids\":[]},"
            + "\"search_session_id\":null,\"cursor\":null,\"offset\":0,\"limit\":20,"
            + "\"supplier_id\":null,\"featured_collection_type\":null,"
            + "\"meta\":{\"recent_searches\":[\"kurta\"]},\"retry_count\":0,\"product_listing_page_id\":null}";
    }

    private static String appliedJson() {
        return page1Json().replace("\"selected_filters\":[]",
                "\"selected_filters\":[\"" + P306 + "\",\"" + P443 + "\"]")
            .replace("\"selectedFilterIds\":[]", "\"selectedFilterIds\":[306,443]")
            .replace("\"current_row_filters\":[]", "\"current_row_filters\":[446,443]")
            .replace("\"search_session_id\":null", "\"search_session_id\":\"ctx_1_uid_x_txt_-1_t_1\"");
    }

    private static String sortFilterResponse() {
        return "{\"count\":2,\"all_filters\":["
            + "{\"label_id\":1,\"label\":\"Category\",\"type\":\"list\",\"search_enabled\":false,"
            + "\"values\":[{\"label_value_id\":306,\"display_name\":\"Kurta Sets\","
            + "\"payload\":\"" + P306 + "\",\"image_url\":\"\",\"selected\":true}]},"
            + "{\"label_id\":9,\"label\":\"Gender\",\"type\":\"list\",\"search_enabled\":false,"
            + "\"values\":[{\"label_value_id\":443,\"display_name\":\"Women\","
            + "\"payload\":\"" + P443 + "\",\"image_url\":\"\",\"selected\":true}]}"
            + "],\"sort_options\":[]}";
    }

    @Before
    public void reset() {
        FilterMemory.forTest();
    }

    @Test
    public void freshSearchInjectsRememberedFiltersOnRepeat() throws Exception {
        // First visit: apply Category + Gender in the sheet (captures).
        assertNull(MeeshoFilters.transformBodyJson(appliedJson()));
        assertEquals(P306 + "," + P443, FilterMemory.get("meesho", "kurta"));

        // Repeat search for the same term: page 1 has no selections yet.
        String out = MeeshoFilters.transformBodyJson(page1Json());
        JSONObject root = new JSONObject(out);
        JSONObject filter = root.getJSONObject("filter");
        assertEquals("kurta", filter.getString("query"));
        assertEquals(2, filter.getJSONArray("selected_filters").length());
        assertEquals(P306, filter.getJSONArray("selected_filters").getString(0));
        assertEquals(P443, filter.getJSONArray("selected_filters").getString(1));
        assertEquals(306, filter.getJSONArray("selectedFilterIds").getInt(0));
        assertEquals(443, filter.getJSONArray("selectedFilterIds").getInt(1));
        assertEquals("https://www.meesho.com/search?q=kurta", FilterMemory.activeBaseUrl());
    }

    @Test
    public void panelParsesPayloadsWithLearnedLabelNames() {
        MeeshoFilters.noteLabelsFromResponse(sortFilterResponse());
        MeeshoFilters.transformBodyJson(appliedJson());

        List<FilterMemory.FilterItem> items = FilterMemory.activeItems();
        assertEquals(2, items.size());
        assertEquals(2, FilterMemory.activeSelectionCount());
        assertEquals("Category", items.get(0).category);
        assertEquals("Category: Kurta Sets", items.get(0).label);
        assertEquals("Gender", items.get(1).category);
        assertEquals("Gender: Women", items.get(1).label);
    }

    @Test
    public void togglePreviewThenApplyOverwritesSavedSelection() {
        String preview = page1Json().replace("\"selected_filters\":[]",
                "\"selected_filters\":[\"" + P306 + "\"]")
            .replace("\"selectedFilterIds\":[]", "\"selectedFilterIds\":[306]");
        assertNull(MeeshoFilters.transformBodyJson(preview));
        assertEquals(P306, FilterMemory.get("meesho", "kurta"));

        assertNull(MeeshoFilters.transformBodyJson(appliedJson()));
        assertEquals(P306 + "," + P443, FilterMemory.get("meesho", "kurta"));
    }

    @Test
    public void paginationInjectsAndPreservesSortOption() throws Exception {
        MeeshoFilters.transformBodyJson(appliedJson());
        String paged = page1Json()
            .replace("\"sort_option\":null",
                "\"sort_option\":{\"selected\":true,\"display_name\":\"Most rated\","
                    + "\"sort_by\":\"most_relevant\",\"sort_order\":\"desc\"}")
            .replace("\"offset\":0", "\"offset\":20")
            .replace("\"cursor\":null", "\"cursor\":\"abc\"");
        JSONObject root = new JSONObject(MeeshoFilters.transformBodyJson(paged));
        JSONObject filter = root.getJSONObject("filter");
        assertEquals(2, filter.getJSONArray("selected_filters").length());
        assertEquals("Most rated", filter.getJSONObject("sort_option").getString("display_name"));
        assertEquals(20, root.getInt("offset"));
    }

    @Test
    public void clearClickRemovesSavedFilters() {
        MeeshoFilters.transformBodyJson(appliedJson());
        assertEquals(P306 + "," + P443, FilterMemory.get("meesho", "kurta"));

        String clear = page1Json().replace("\"isClearFilterClicked\":false",
            "\"isClearFilterClicked\":true");
        assertNull(MeeshoFilters.transformBodyJson(clear));
        assertNull(FilterMemory.get("meesho", "kurta"));
        assertEquals(0, FilterMemory.activeCount());
        // A later fresh search stays unfiltered.
        assertNull(MeeshoFilters.transformBodyJson(page1Json()));
    }

    @Test
    public void bodiesWithoutASearchQueryAreLeftAlone() {
        assertNull(MeeshoFilters.transformBodyJson("{\"filter\":{\"type\":\"for_you\"}}"));
        assertNull(MeeshoFilters.transformBodyJson("{\"events\":[]}"));
        assertNull(MeeshoFilters.transformBodyJson("not json"));
        assertNull(MeeshoFilters.transformBodyJson(null));
        assertNull(MeeshoFilters.transformBodyJson(page1Json()));
    }

    @Test
    public void decodesRealPayloadShape() {
        MeeshoFilters.Payload p = MeeshoFilters.decodePayload(P306);
        assertEquals("1", p.labelId);
        assertEquals("306", p.valueId);
        assertEquals(P306, p.raw);
        MeeshoFilters.Payload q = MeeshoFilters.decodePayload(P443);
        assertEquals("9", q.labelId);
        assertEquals("443", q.valueId);
        assertTrue(MeeshoFilters.isCatalogsUrl("https://prod.meeshoapi.com/api/3.0/catalogs"));
        assertTrue(!MeeshoFilters.isCatalogsUrl(
            "https://prod.meeshoapi.com/api/2.0/catalogs/sort-filter"));
        assertTrue(MeeshoFilters.isSortFilterUrl(
            "https://prod.meeshoapi.com/api/2.0/catalogs/sort-filter"));
        assertTrue(MeeshoFilters.isSortFilterUrl(
            "https://prod.meeshoapi.com/api/1.0/catalogs/filters"));
        assertTrue(MeeshoFilters.isTargetUrl(
            "https://prod.meeshoapi.com/api/2.0/catalogs/sort-filter"));
    }

    @Test
    public void sortFilterRequestInjectsRememberedFiltersAndPaginationDoesNotOverwrite() throws Exception {
        MeeshoFilters.transformBodyJson(appliedJson());
        String sortFilterReq = "{\"type\":\"text_search\",\"sort_option\":null,"
            + "\"selected_filters\":[],\"current_row_filters\":[],\"session_state\":null,"
            + "\"selectedFilterIds\":[],\"isClearFilterClicked\":false,\"query\":\"kurta\"}";
        String out = MeeshoFilters.transformBodyJson(sortFilterReq);
        JSONObject root = new JSONObject(out);
        assertEquals(2, root.getJSONArray("selected_filters").length());
        assertEquals(P306, root.getJSONArray("selected_filters").getString(0));
        assertEquals(306, root.getJSONArray("selectedFilterIds").getInt(0));

        // User clears in FilterPanel; pagination carrying stale in-memory filters must not re-save.
        FilterMemory.clearCurrent();
        assertNull(FilterMemory.get("meesho", "kurta"));
        String stalePaged = appliedJson()
            .replace("\"offset\":0", "\"offset\":20")
            .replace("\"cursor\":null", "\"cursor\":\"abc\"");
        assertNull(MeeshoFilters.transformBodyJson(stalePaged));
        assertNull(FilterMemory.get("meesho", "kurta"));
    }
}
