package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class ArchiveStoreTest {
    @Rule public TemporaryFolder temporary = new TemporaryFolder();

    @Test public void keepsAnswersForADayAndClears() throws Exception {
        File folder = new File(temporary.getRoot(), "store");
        ArchiveStore store = new ArchiveStore(folder);
        long now = System.currentTimeMillis();
        assertNull(store.read("https://example.test/a", now));
        store.write("https://example.test/a", new JSONArray().put(new JSONObject().put("id", "x")));
        assertEquals("x", store.read("https://example.test/a", now).getJSONObject(0).getString("id"));
        assertNull(store.read("https://example.test/b", now));
        assertNull(store.read("https://example.test/a", now + ArchiveStore.KEEP_MS + 60_000L));
        store.clear();
        assertNull(store.read("https://example.test/a", now));
    }

    @Test public void keepsOnlyTheNewest() throws Exception {
        ArchiveStore store = new ArchiveStore(temporary.newFolder("trim"));
        for (int i = 0; i < ArchiveStore.KEEP + 5; i++) store.write("https://example.test/" + i, new JSONArray());
        assertEquals(ArchiveStore.KEEP, temporary.getRoot().toPath().resolve("trim").toFile().list().length);
    }

    @Test public void coldPostLookupSharesFeedDataOnlyWithSameOwner() throws Exception {
        File folder = temporary.newFolder("pages");
        String owner = ArchiveStore.digest("a") + "-";
        ArchiveStore store = new ArchiveStore(folder, owner);
        String address = "https://example.test/api/posts/search?limit=10";
        store.write(address, new JSONArray().put(new JSONObject().put("id", "abc")));
        long now = System.currentTimeMillis();
        ArchiveStore cold = new ArchiveStore(folder, owner);
        assertEquals("abc", cold.post("abc", now).getString("id"));
        assertNull(cold.post("xyz", now));
        ArchiveStore other = new ArchiveStore(folder, ArchiveStore.digest("b") + "-");
        assertNull(other.post("abc", now));
        assertNull(other.read(address, now));
        assertNull(cold.post("abc", now + ArchiveStore.KEEP_MS + 60000));
        store.clear();
        assertNull(new ArchiveStore(folder, owner).post("abc", now));
    }
}
