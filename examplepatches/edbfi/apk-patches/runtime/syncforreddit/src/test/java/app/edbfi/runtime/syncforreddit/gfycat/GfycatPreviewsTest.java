// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.syncforreddit.gfycat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.database.Cursor;
import java.lang.reflect.Proxy;
import java.net.URI;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import org.json.JSONObject;
import org.junit.Test;

public class GfycatPreviewsTest {
    private static final String GFYCAT = "https://gfycat.com/HappyRedCat";
    private static final String OTHER = "https://example.org/story";
    private static final String POSTER = "https://thumbs.gfycat.com/HappyRedCat-poster.jpg";
    private static final String REDDIT = "https://external-preview.redd.it/a.jpg?width=640&s=1";

    private final List<String> asked = new ArrayList<>();
    /** Sync 23033's check, y7.c.h: a host without a dot gets www. and .com, as Android's URLUtil guesses it. */
    private final GfycatPreviews.Links sync = link -> {
        asked.add(link);
        if (Arrays.asList("http://gfycat.com", "http://gfycat.com/", "https://gfycat.com", "https://gfycat.com/").contains(link)) return false;
        String host = URI.create(link.contains("://") ? link : "http://" + link).getHost();
        if (host == null) return false;
        if (host.indexOf('.') < 0) host = "www." + host + ".com";
        return host.toLowerCase(Locale.ENGLISH).endsWith("gfycat.com");
    };

    /** Each row: saved type, link, saved preview, then the type and preview the post gets and the type its row gets. */
    @Test
    public void correctsSavedPosts() {
        Object[][] table = {
            // A plain link, as the patched parser saves it.
            {3, GFYCAT, null, 3, null, 3},
            {3, GFYCAT, "", 3, "", 3},
            // Marked as a spoiler in Sync, which makes the post a plain link and leaves its preview.
            {3, GFYCAT, GFYCAT, 3, null, 3},
            {3, GFYCAT, POSTER, 3, null, 3},
            {3, GFYCAT, REDDIT, 3, REDDIT, 3},
            // A video, as Sync saves it without the patch.
            {4, GFYCAT, null, 3, null, 3},
            {4, GFYCAT, "", 3, "", 3},
            {4, GFYCAT, GFYCAT, 3, null, 3},
            {4, GFYCAT, POSTER, 3, null, 3},
            {4, GFYCAT, REDDIT, 9, REDDIT, 9},
            // A plain link with a preview, as the patched parser saves it over an older row.
            {9, GFYCAT, null, 3, null, 3},
            {9, GFYCAT, "", 3, "", 3},
            {9, GFYCAT, GFYCAT, 3, null, 3},
            {9, GFYCAT, POSTER, 3, null, 3},
            {9, GFYCAT, REDDIT, 9, REDDIT, 9},
        };
        for (Object[] row : table) {
            String name = Arrays.toString(row);
            int type = (int) row[0];
            String link = (String) row[1];
            String preview = (String) row[2];
            assertEquals(name, row[3], GfycatPreviews.type(sync, type, link, preview));
            assertEquals(name, row[4], GfycatPreviews.preview(sync, type, link, preview));
            assertEquals(name, row[5], GfycatPreviews.rowType(sync, row(type, link, preview), 0));
        }
    }

    @Test
    public void leavesOtherPostsAlone() {
        for (int type : new int[] {3, 4, 9}) {
            for (String link : new String[] {OTHER, "https://gfycat.com/", "https://example.org/gfycat.com", "", null}) {
                for (String preview : new String[] {null, "", OTHER, POSTER, REDDIT}) {
                    String name = type + " " + link + " " + preview;
                    assertEquals(name, type, GfycatPreviews.type(sync, type, link, preview));
                    assertEquals(name, preview, GfycatPreviews.preview(sync, type, link, preview));
                    assertEquals(name, type, GfycatPreviews.rowType(sync, row(type, link, preview), 0));
                }
            }
        }
    }

    @Test
    public void asksSyncOnlyAboutLinksThatNameGfycat() {
        for (int type : new int[] {3, 4, 9}) {
            GfycatPreviews.type(sync, type, OTHER, REDDIT);
            GfycatPreviews.preview(sync, type, OTHER, REDDIT);
            GfycatPreviews.rowType(sync, row(type, OTHER, REDDIT), 0);
        }
        // Images, self posts, albums and comments are never Gfycat posts.
        for (int type : new int[] {1, 2, 6, 7, 10, 11, 15, 17}) {
            assertEquals(type, GfycatPreviews.type(sync, type, GFYCAT, POSTER));
            assertEquals(POSTER, GfycatPreviews.preview(sync, type, GFYCAT, POSTER));
            assertEquals(type, GfycatPreviews.rowType(sync, row(type, GFYCAT, POSTER), 0));
        }
        assertEquals(new ArrayList<String>(), asked);
    }

    /** Every link Sync's check passes must reach it. */
    @Test
    public void missesNoLinkSyncTakesForGfycat() {
        for (String link : new String[] {GFYCAT, "http://GFYCAT.com/a", "https://www.gFyCat.CoM/a", "https://notgfycat.com/a",
                "gfycat.com/a", "gfycat", "GFYCAT/a", "https://user@gfycat.com:443/a?b#c", "https://gfycat.com/?x"}) {
            assertTrue(link, sync.isGfycat(link));
            assertEquals(link, 3, GfycatPreviews.type(sync, 4, link, null));
        }
    }

    @Test
    public void readsARowWithoutTheColumns() {
        assertEquals(4, GfycatPreviews.rowType(sync, row(4), 0));
        assertEquals(3, GfycatPreviews.rowType(sync, row(4, GFYCAT), 0));
    }

    @Test
    public void parsesGfycatPostsAsPlainLinks() throws Exception {
        assertEquals(3, GfycatPreviews.parsedType(sync, new JSONObject().put("url", GFYCAT), 4));
        assertEquals(4, GfycatPreviews.parsedType(sync, new JSONObject().put("url", OTHER), 4));
        assertEquals(11, GfycatPreviews.parsedType(sync, new JSONObject(), 11));
        assertEquals(4, GfycatPreviews.parsedType(sync, null, 4));
    }

    @Test
    public void hidesTheInlinePreviewOfGfycatLinks() {
        assertFalse(GfycatPreviews.showsPreview(sync, GFYCAT, true));
        assertTrue(GfycatPreviews.showsPreview(sync, "https://gfycat.com/", true));
        assertTrue(GfycatPreviews.showsPreview(sync, "https://i.imgur.com/a.jpg", true));
        assertFalse(GfycatPreviews.showsPreview(sync, "https://i.imgur.com/a.jpg", false));
    }

    /** A saved post's row: its type, then as many of its link and preview as given. */
    private static Cursor row(Object... values) {
        List<String> columns = Arrays.asList("sync_type", "raw_url", "preview_url").subList(0, values.length);
        return (Cursor) Proxy.newProxyInstance(Cursor.class.getClassLoader(), new Class<?>[] {Cursor.class}, (cursor, method, args) -> {
            switch (method.getName()) {
                case "getColumnIndex":
                    return columns.indexOf(args[0]);
                case "getInt":
                case "getString":
                    return values[(int) args[0]];
                default:
                    throw new UnsupportedOperationException(method.getName());
            }
        });
    }
}
