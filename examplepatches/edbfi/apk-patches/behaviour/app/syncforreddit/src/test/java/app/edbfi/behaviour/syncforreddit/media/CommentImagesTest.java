// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.syncforreddit.media;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.util.List;
import org.json.JSONObject;
import org.junit.Test;

public class CommentImagesTest {
    private static final String CAT = link("cat1", 720);
    private static final String DOG = link("dog2", 1080);

    private static String link(String id, int width) {
        return "https://preview.redd.it/" + id + ".jpeg?width=" + width + "&amp;format=pjpg&amp;auto=webp&amp;s=0a1b";
    }

    private static String anchor(String link) {
        return "<a href=\"" + link + "\">" + link + "</a>";
    }

    private static String sized(String link, String size) {
        return "<a href=\"" + link + "\" edbfi=\"" + size + "\">" + link + "</a>";
    }

    private static String image(String id, int width, int height) {
        return "\"" + id + "\":{\"status\":\"valid\",\"e\":\"Image\",\"m\":\"image/jpeg\",\"s\":{\"x\":" + width + ",\"y\":" + height + "}}";
    }

    private static JSONObject comment(String... media) throws Exception {
        return new JSONObject("{\"media_metadata\":{" + String.join(",", media) + "}}");
    }

    private static String catSized(int width, int height) throws Exception {
        String html = CommentImages.addSizes(comment(image("cat1", width, height)), anchor(CAT));
        return html.equals(anchor(CAT)) ? null : html.replaceAll(".* edbfi=\"([^\"]*)\".*", "$1");
    }

    @Test
    public void addsTheSizeBesideTheLink() throws Exception {
        String html = "<p>Look: " + anchor(CAT) + " and more</p>";
        assertEquals("<p>Look: " + sized(CAT, "720x509") + " and more</p>", CommentImages.addSizes(comment(image("cat1", 720, 509)), html));
    }

    @Test
    public void addsEachImagesOwnSizeAlsoTwice() throws Exception {
        String html = anchor(CAT) + anchor(DOG) + anchor(CAT);
        String expected = sized(CAT, "720x509") + sized(DOG, "1080x1350") + sized(CAT, "720x509");
        assertEquals(expected, CommentImages.addSizes(comment(image("cat1", 720, 509), image("dog2", 1080, 1350)), html));
    }

    @Test
    public void addsTheSizeAfterATable() throws Exception {
        String table = "<table><tr><td>" + anchor(CAT) + "</td></tr></table>";
        assertEquals(table + sized(CAT, "720x509"), CommentImages.addSizes(comment(image("cat1", 720, 509)), table + anchor(CAT)));
    }

    @Test
    public void leavesOtherLinks() throws Exception {
        JSONObject comment = comment(image("cat1", 720, 509));
        for (String html : List.of(
                "",
                "<p>text</p>",
                "<code>" + CAT + "</code>",
                "<a href=\"" + CAT + "\">my cat</a>",
                anchor(DOG),
                anchor(CAT + "&amp;height=5"),
                anchor(CAT + "&amp;edbfi_width=5"),
                anchor(CAT + "#top"),
                "<table><tr><td>" + anchor(CAT) + "</td></tr></table>",
                anchor("https://preview.redd.it/cat1.jpeg"),
                anchor("https://preview.redd.it/"),
                anchor("https://i.redd.it/cat1.jpeg?width=720"),
                anchor("https://example.com/https://preview.redd.it/cat1.jpeg?width=720"),
                "<a href=\"" + CAT)) {
            assertEquals(html, CommentImages.addSizes(comment, html));
        }
    }

    @Test
    public void leavesImagesWithoutAUsableSize() throws Exception {
        String html = anchor(CAT);
        for (String json : List.of(
                "{}",
                "{\"media_metadata\":null}",
                "{\"media_metadata\":[]}",
                "{\"media_metadata\":{}}",
                "{\"media_metadata\":{\"cat1\":null}}",
                "{\"media_metadata\":{\"cat1\":{\"status\":\"valid\",\"e\":\"Image\"}}}",
                "{\"media_metadata\":{\"cat1\":{\"status\":\"valid\",\"e\":\"Image\",\"s\":{\"x\":720}}}}",
                "{\"media_metadata\":{\"cat1\":{\"status\":\"valid\",\"e\":\"Image\",\"s\":{\"x\":\"wide\",\"y\":-1}}}}",
                "{\"media_metadata\":{\"cat1\":{\"status\":\"failed\",\"e\":\"Image\",\"s\":{\"x\":720,\"y\":509}}}}",
                "{\"media_metadata\":{\"cat1\":{\"status\":\"valid\",\"e\":\"AnimatedImage\",\"s\":{\"x\":720,\"y\":509}}}}")) {
            assertEquals(json, html, CommentImages.addSizes(new JSONObject(json), html));
        }
        assertEquals(html, CommentImages.addSizes(null, html));
        assertNull(CommentImages.addSizes(comment(image("cat1", 720, 509)), null));
    }

    @Test
    public void keepsLargeImagesBelowSyncsLimit() throws Exception {
        assertEquals("1999x1999", catSized(1999, 1999));
        assertEquals("1999x1999", catSized(2000, 2000));
        assertEquals("1499x1999", catSized(3024, 4032));
        assertEquals("1999x1499", catSized(4032, 3024));
        assertEquals("666x1999", catSized(1000, 3000));
    }

    @Test
    public void leavesShapesThatTakeTooMuchMemory() throws Exception {
        assertNull(catSized(1000, 3001));
        assertNull(catSized(100, 301));
        assertEquals("100x300", catSized(100, 300));
        assertNull(catSized(301, 100));
        assertEquals("300x100", catSized(300, 100));
    }

    @Test
    public void movesTheSizeIntoTheLinkOnlyToDraw() {
        String html = "<p>" + sized(CAT, "720x509") + "</p>" + sized(DOG, "1499x1999") + anchor(DOG);
        String drawn = "<p><a href=\"" + CAT + "&amp;height=509&amp;edbfi_width=720\">" + CAT + "</a></p>"
                + "<a href=\"" + DOG + "&amp;height=1999&amp;edbfi_width=1499\">" + DOG + "</a>" + anchor(DOG);
        assertEquals(drawn, CommentImages.show(html, true));
        assertEquals(html, CommentImages.show(html, false));
        assertEquals("<p>text</p>", CommentImages.show("<p>text</p>", true));
        assertNull(CommentImages.show(null, true));
    }
}
