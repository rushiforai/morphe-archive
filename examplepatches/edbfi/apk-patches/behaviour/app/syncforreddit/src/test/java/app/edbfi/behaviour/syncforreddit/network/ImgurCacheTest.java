// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.syncforreddit.network;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.Test;

public class ImgurCacheTest {
    private static final List<String> NONE = Collections.emptyList();

    private static List<String> fields(String... values) {
        return Arrays.asList(values);
    }

    @Test
    public void cachesASuccessThatSaysNothingForAnHour() {
        assertEquals("max-age=3600", ImgurCache.cacheControl(200, NONE, NONE, false));
    }

    @Test
    public void leavesOtherAnswersAndOwnPoliciesAlone() {
        for (int status : new int[] {204, 304, 403, 404, 429, 503}) assertNull(ImgurCache.cacheControl(status, NONE, NONE, false));
        assertNull(ImgurCache.cacheControl(200, fields("max-age=60"), NONE, false));
        assertNull(ImgurCache.cacheControl(200, NONE, NONE, true));
        assertNull(ImgurCache.cacheControl(200, NONE, fields("x-fixture"), false));
    }

    @Test
    public void forbidsStorageOrReuseWhateverTheCaseOrField() {
        assertEquals("no-store", ImgurCache.cacheControl(200, fields("No-Store", "max-age=3600"), NONE, false));
        assertEquals("no-store", ImgurCache.cacheControl(403, fields("max-age=60, NO-STORE"), NONE, false));
        assertEquals("no-store", ImgurCache.cacheControl(200, fields("No-Cache"), fields("no-store"), false));
        assertEquals("no-cache", ImgurCache.cacheControl(200, fields("public", "No-Cache"), NONE, false));
        assertEquals("no-cache", ImgurCache.cacheControl(200, fields("no-cache=\"Set-Cookie\""), NONE, true));
        assertEquals("no-cache", ImgurCache.cacheControl(200, NONE, fields("No-Cache"), false));
        assertEquals("no-cache", ImgurCache.cacheControl(200, fields("private; no-cache"), NONE, false));
    }

    @Test
    public void combinesRepeatedFieldsIntoTheOneVolleyKeeps() {
        assertEquals("public, max-age=60", ImgurCache.cacheControl(200, fields("public", "max-age=60"), NONE, false));
        assertEquals("max-age=60, private", ImgurCache.cacheControl(404, fields("max-age=60", "private"), NONE, true));
    }

    @Test
    public void readsDirectivesNotTheirValues() {
        assertNull(ImgurCache.cacheControl(200, fields("private=\"no-store, no-cache\""), NONE, false));
        assertNull(ImgurCache.cacheControl(200, fields("x=\t\"a, no-store, b\""), NONE, false));
        assertNull(ImgurCache.cacheControl(200, fields("x-no-store, no-cachex"), NONE, false));
        assertNull(ImgurCache.cacheControl(200, fields("x=no-cache"), NONE, false));
    }
}
