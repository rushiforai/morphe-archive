package app.template.extension.extension;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/** The page script is a Java text block: check what actually reaches the WebView. */
public class AmazonSortScriptTest {

    private static final String JS = AmazonSortScript.JS;

    @Test
    public void backslashesAreSingleByTheTimeTheWebViewSeesThem() {
        // A doubled backslash would turn every regex in the script into a different one.
        // whitespace class (with a non-breaking space, written either as an escape or literally)
        assertTrue(JS.contains(".replace(/[\\s"));
        assertFalse(JS.contains("\\\\s"));
        assertFalse(JS.contains("\\\\u"));
    }

    @Test
    public void installsOneFloatingButtonWithAMenuAndIsIdempotent() {
        assertTrue(JS.startsWith("(function () {"));
        assertTrue(JS.contains("if (window.__morpheSort) { window.__morpheSort.refresh(); return; }"));
        for (String id : new String[]{"morphe-fab", "morphe-menu", "morphe-ranked-panel"}) {
            assertTrue(id, JS.contains("'" + id + "'"));
        }
        assertTrue(JS.contains("function compactRow("));
        assertTrue(JS.contains("compactBox(inlineRow, 'List'"));
        assertTrue(JS.contains("'✦ Ask AI'"));
        // The old stack of four pills is gone.
        assertFalse(JS.contains("morphe-sort-ratings"));
    }

    @Test
    public void rankedListIsASheetWithThumbnailsAndMergedColours() {
        assertTrue(JS.contains("function variantKey("));
        assertTrue(JS.contains("function thumbnail("));
        assertTrue(JS.contains(".s-product-image-container"));
        assertTrue(JS.contains("'" + TrashIcon.SVG_PATH + "'"));
        assertTrue(JS.contains("'aria-label', 'Clear ranked list'"));
        assertTrue(JS.contains("translateY(100%)"));
        assertTrue(JS.contains("' colours merged'"));
    }

    @Test
    public void everyRankedRowHasAPriceHistoryButton() {
        assertTrue(JS.contains("function priceHistory("));
        assertTrue(JS.contains("window.MorpheHistory.open(url)"));
        assertTrue(JS.contains("'aria-label', 'Price history'"));
        // the button must not open the product: the row's link is cancelled by tap()
        // an SVG line icon, the same shape as the native one, and no emoji
        assertTrue(JS.contains("'" + TrendIcon.SVG_PATH + "'"));
        assertFalse(JS.contains("\\uD83D"));
        assertFalse(JS.contains("📈"));
        assertTrue(JS.contains("tap(hist, function () { priceHistory(p.url); })"));
    }

    @Test
    public void offersAllModesAndMinFourFilter() {
        assertTrue(JS.contains("'count'") && JS.contains("'rating'") && JS.contains("'best'"));
        assertTrue(JS.contains("function bayes(r, n)"));
        assertTrue(JS.contains("MIN_RATING = 4"));
        assertTrue(JS.contains("window.__morpheKb"));
        assertTrue(JS.contains("accentTint:"));
        assertTrue(JS.contains("cmp(panel.mode, a, b)"));
        assertFalse(JS.contains("score(b)"));
        assertTrue(JS.contains("loadSeq++; panel.loadingMore = false; store.clear(); panel.lastPage = 0;"));
    }

    @Test
    public void addsMostAndTopRatedToAmazonsOwnSortSheet() {
        assertTrue(JS.contains("a[id^=\"sort/\"]"));
        assertTrue(JS.contains("'sort/morphe-' + mode"));
        // the new links load the default order, not a sort of their own
        assertTrue(JS.contains("searchParams.delete('s')"));
    }

    @Test
    public void writesTheScriptOutForExternalChecks() throws Exception {
        // `node --check` and a byte-for-byte comparison run against this file outside the JVM.
        File out = new File("build/amazon-sort.compiled.js");
        File dir = out.getParentFile();
        if (dir != null) dir.mkdirs();
        Files.write(out.toPath(), JS.getBytes(StandardCharsets.UTF_8));
        assertEquals(JS.length(), new String(Files.readAllBytes(out.toPath()), StandardCharsets.UTF_8).length());
    }

    @Test
    public void rememberedFiltersAutoApplyAndReportHrefChanges() {
        assertTrue(JS.contains("window.MorpheTools.amazonSavedUrl(location.href)"));
        assertTrue(JS.contains("location.replace(target)"));
        assertTrue(JS.contains("window.MorpheTools.amazonPageState(location.href, sig, !!initial)"));
        assertTrue(JS.contains("function collectAmazonLabels()"));
        assertTrue(JS.contains("window.MorpheTools.amazonLabels(JSON.stringify(collectAmazonLabels()))"));
        assertTrue(JS.contains("compactRow(m, 'Filters'"));
        assertTrue(JS.contains("window.MorpheTools.openFilters()"));
        assertTrue(JS.contains("amazonRhFacets().length"));
        assertFalse(JS.contains("diagLog"));
    }

    @Test
    public void aProductPageTurnsTheButtonIntoAPriceHistoryTrendLine() {
        // product path regex, single-backslashed as the WebView sees it
        assertTrue(JS.contains("/\\/(?:dp|gp\\/product)\\/([A-Z0-9]{10})(?:[\\/?]|$)/i"));
        assertTrue(JS.contains("function trendSvg(color, size)"));
        assertTrue(JS.contains("priceHistory(ui.product)"));
        assertTrue(JS.contains("'Price history'"));
        assertTrue(JS.contains("holdTimer = setTimeout"));
        assertTrue(JS.contains("function openPdpCard()"));
        assertTrue(JS.contains("window.MorpheTools"));
        assertTrue(JS.contains("'" + BookmarkIcon.SVG_PATH + "'"));
        assertTrue(JS.contains("compactBox(inlineRow, 'Saved'"));
        assertTrue(JS.contains("'Settings'"));
        assertTrue(JS.contains("https://pricehistoryapp.com/amazon-price-history"));
        assertFalse(JS.contains("\\\\/(?:dp"));
    }
}
