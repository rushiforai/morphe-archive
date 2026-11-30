// JVM unit tests of sync/AutoSyncPatch (plain Java, no JUnit). Run from the repo root:
//   python scripts/cd/unit_tests.py SyncLogicTest
package app.hoitruyenchu.extension.itruyenchu.patches.sync;

import android.util.Log;

import com.sun.net.httpserver.HttpServer;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.GZIPOutputStream;

import app.hoitruyenchu.extension.itruyenchu.patches.shared.AppInfo;
import app.hoitruyenchu.extension.itruyenchu.patches.shared.HtcSettings;

/**
 * Plain standalone test runner for {@link AutoSyncPatch} (no JUnit required).
 */
public class SyncLogicTest {

    @FunctionalInterface
    private interface ThrowingTest {
        void run() throws Exception;
    }

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        // merge
        runTest("merge: union by slug", SyncLogicTest::testMergeUnionBySlug);
        runTest("merge: server wins only on higher chapter and keeps local metadata",
                SyncLogicTest::testMergeHigherChapterAndKeepMetadata);
        runTest("merge: numeric and string chapters compare equal", SyncLogicTest::testMergeChapterTypesEqual);
        runTest("merge: duplicate local slugs keep first and skip missing/null",
                SyncLogicTest::testMergeDuplicatesAndMissingSlugs);
        runTest("merge: capped at 20 items", SyncLogicTest::testMergeMaxItems);
        runTest("merge: sorted newest first when all have updatedAt", SyncLogicTest::testMergeSortedByUpdatedAt);
        runTest("merge: keeps local-first order when an entry lacks updatedAt",
                SyncLogicTest::testMergeMissingUpdatedAtKeepsOrder);

        // withoutDeleted
        runTest("withoutDeleted: drops deleted at/below chapter, keeps higher and others, logs",
                SyncLogicTest::testWithoutDeletedDropsAndKeeps);
        runTest("withoutDeleted: missing, empty, or {} storage keeps all entries",
                SyncLogicTest::testWithoutDeletedEmptyStorage);
        runTest("withoutDeleted: invalid JSON in storage drops nothing",
                SyncLogicTest::testWithoutDeletedInvalidJson);

        // onSyncButton
        runTest("onSyncButton: map answer respects newestFirst true and false",
                SyncLogicTest::testOnSyncButtonMapNewestFirst);
        runTest("onSyncButton: array answer (sync-books form)", SyncLogicTest::testOnSyncButtonArrayForm);
        runTest("onSyncButton: null, empty, or {} pulled keeps local entries",
                SyncLogicTest::testOnSyncButtonEmptyPulled);
        runTest("onSyncButton: message format with 0 and +N added books",
                SyncLogicTest::testOnSyncButtonMessage);
        runTest("onSyncButton: deleted books excluded from result", SyncLogicTest::testOnSyncButtonExcludesDeleted);
        runTest("onSyncButton: local titles and unreplaced chapterTitles never lost",
                SyncLogicTest::testOnSyncButtonPreservesTitles);

        // fillBookInfo + end-to-end (local HTTP server)
        runTest("fillBookInfo: fills title, categories, totalChapter, and gzipped chapterTitle",
                SyncLogicTest::testFillBookInfoComplete);
        runTest("fillBookInfo: non-empty local title is never overwritten",
                SyncLogicTest::testFillBookInfoPreservesLocalTitle);
        runTest("fillBookInfo: HTTP 404 sets totalChapter to currentChapter",
                SyncLogicTest::testFillBookInfo404SetsTotalChapter);
        runTest("fillBookInfo: falls back to second STATIC_URLS host when first refuses",
                SyncLogicTest::testFillBookInfoFallbackHost);
        runTest("fillBookInfo: plain (non-gzipped) chapter list works",
                SyncLogicTest::testFillBookInfoPlainChapterList);
        runTest("onSyncButton: end-to-end fills server-only entry from local server",
                SyncLogicTest::testOnSyncButtonEndToEndWithServer);

        System.out.println("Summary: " + passed + " passed, " + failed + " failed.");
        if (failed > 0) {
            System.exit(1);
        }
    }

    // ---------------------------------------------------------------------------------------------
    // merge tests

    private static void testMergeUnionBySlug() throws Exception {
        JSONArray local = new JSONArray()
                .put(entry("a", 5))
                .put(entry("b", 3));
        JSONArray remote = new JSONArray()
                .put(entry("b", 7))
                .put(entry("c", 2));

        JSONArray merged = AutoSyncPatch.merge(local, remote);
        assertSlugs(merged, "a", "b", "c");
        assertEq(5, merged.getJSONObject(0).getInt("currentChapter"), "a chapter");
        assertEq(7, merged.getJSONObject(1).getInt("currentChapter"), "b chapter");
        assertEq(2, merged.getJSONObject(2).getInt("currentChapter"), "c chapter");
    }

    private static void testMergeHigherChapterAndKeepMetadata() throws Exception {
        JSONArray local = new JSONArray()
                .put(fullEntry("a", "A local", 10, "Ch 10 local", 100, "Hành Động"))
                .put(fullEntry("b", "B local", 3, "Ch 3 local", 200, "Tiên Hiệp"))
                .put(fullEntry("c", "C local", 8, "Ch 8 local", 50, "Đô Thị"));

        JSONObject remoteA = fullEntry("a", "A remote", 5, "Ch 5 remote", 150, "Khác");
        JSONObject remoteB = new JSONObject()
                .put("slug", "b")
                .put("title", "")
                .put("categories", new JSONArray())
                .put("currentChapter", 7)
                .put("chapterTitle", "");
        JSONObject remoteC = fullEntry("c", "C remote", 8, "Ch 8 remote", 99, "Khác");
        JSONArray remote = new JSONArray().put(remoteA).put(remoteB).put(remoteC);

        JSONArray merged = AutoSyncPatch.merge(local, remote);
        assertSlugs(merged, "a", "b", "c");

        JSONObject outA = merged.getJSONObject(0);
        assertEq(10, outA.getInt("currentChapter"), "a keeps higher local chapter");
        assertEq("A local", outA.getString("title"), "a keeps local title");
        assertEq("Ch 10 local", outA.getString("chapterTitle"), "a keeps local chapterTitle");

        JSONObject outB = merged.getJSONObject(1);
        assertEq(7, outB.getInt("currentChapter"), "b takes higher remote chapter");
        assertEq("B local", outB.getString("title"), "b keeps local title when remote empty");
        assertEq(200, outB.getInt("totalChapter"), "b keeps local totalChapter when remote empty");
        assertEq(1, outB.getJSONArray("categories").length(), "b keeps local categories");
        assertEq("Tiên Hiệp", outB.getJSONArray("categories").getString(0), "b category value");

        JSONObject outC = merged.getJSONObject(2);
        assertEq(8, outC.getInt("currentChapter"), "c equal chapter");
        assertEq("C local", outC.getString("title"), "c equal keeps local title");
        assertEq("Ch 8 local", outC.getString("chapterTitle"), "c equal keeps local chapterTitle");
    }

    private static void testMergeChapterTypesEqual() throws Exception {
        JSONArray local = new JSONArray()
                .put(fullEntry("s-str", "Local Str", "92", "Local Ch 92 Str", 100))
                .put(fullEntry("s-dbl", "Local Dbl", 92.0, "Local Ch 92 Dbl", 100))
                .put(fullEntry("s-int", "Local Int", 92, "Local Ch 92 Int", 100));
        JSONArray remote = new JSONArray()
                .put(fullEntry("s-str", "Remote 1", 92, "Remote Ch", 100))
                .put(fullEntry("s-dbl", "Remote 2", "92", "Remote Ch", 100))
                .put(fullEntry("s-int", "Remote 3", 92.0, "Remote Ch", 100));

        JSONArray merged = AutoSyncPatch.merge(local, remote);
        assertSlugs(merged, "s-str", "s-dbl", "s-int");
        assertEq("Local Ch 92 Str", merged.getJSONObject(0).getString("chapterTitle"), "string 92 == int 92");
        assertEq("Local Ch 92 Dbl", merged.getJSONObject(1).getString("chapterTitle"), "double 92.0 == string 92");
        assertEq("Local Ch 92 Int", merged.getJSONObject(2).getString("chapterTitle"), "int 92 == double 92.0");
    }

    private static void testMergeDuplicatesAndMissingSlugs() throws Exception {
        JSONArray local = new JSONArray()
                .put(JSONObject.NULL)
                .put(new JSONObject().put("title", "No slug").put("currentChapter", 1))
                .put(fullEntry("a", "First A", 5, "Ch 5", 50))
                .put(fullEntry("a", "Second A", 99, "Ch 99", 100));
        JSONArray remote = new JSONArray()
                .put(JSONObject.NULL)
                .put(new JSONObject().put("title", "Remote no slug").put("currentChapter", 10))
                .put(fullEntry("b", "B", 3, "Ch 3", 30));

        JSONArray merged = AutoSyncPatch.merge(local, remote);
        assertSlugs(merged, "a", "b");
        assertEq(5, merged.getJSONObject(0).getInt("currentChapter"), "first duplicate local kept");
        assertEq("First A", merged.getJSONObject(0).getString("title"), "first duplicate title kept");
    }

    private static void testMergeMaxItems() throws Exception {
        JSONArray local = new JSONArray();
        for (int i = 0; i < 15; i++) {
            local.put(entry("l" + i, i + 1));
        }
        JSONArray remote = new JSONArray();
        for (int i = 0; i < 10; i++) {
            remote.put(entry("r" + i, i + 1));
        }

        JSONArray merged = AutoSyncPatch.merge(local, remote);
        assertEq(20, merged.length(), "capped at 20");
        assertEq("l0", merged.getJSONObject(0).getString("slug"), "first item");
        assertEq("r4", merged.getJSONObject(19).getString("slug"), "20th item");
    }

    private static void testMergeSortedByUpdatedAt() throws Exception {
        JSONArray local = new JSONArray()
                .put(entry("old-num", 1).put("updatedAt", 1700000001000L))
                .put(entry("mid-num", 2).put("updatedAt", 1700000005000L));
        JSONArray remote = new JSONArray()
                .put(entry("newest-iso", 3).put("updatedAt", "2025-01-02T03:04:05Z"))
                .put(entry("oldest-iso", 4).put("updatedAt", "2020-01-01T00:00:00Z"));

        JSONArray merged = AutoSyncPatch.merge(local, remote);
        assertSlugs(merged, "newest-iso", "mid-num", "old-num", "oldest-iso");
    }

    private static void testMergeMissingUpdatedAtKeepsOrder() throws Exception {
        JSONArray local = new JSONArray()
                .put(entry("a", 1).put("updatedAt", 1700000001000L))
                .put(entry("b", 2));
        JSONArray remote = new JSONArray()
                .put(entry("c", 3).put("updatedAt", 1700000009000L));

        JSONArray merged = AutoSyncPatch.merge(local, remote);
        assertSlugs(merged, "a", "b", "c");
    }

    // ---------------------------------------------------------------------------------------------
    // withoutDeleted tests

    private static void testWithoutDeletedDropsAndKeeps() throws Exception {
        HtcSettings.STORAGE.put("htc_sync_deleted", "{\"a\":10}");
        JSONArray remote = new JSONArray()
                .put(entry("a", 10))
                .put(entry("a", 9))
                .put(entry("a", 11))
                .put(entry("b", 1));

        JSONArray kept = AutoSyncPatch.withoutDeleted(remote);
        assertSlugs(kept, "a", "b");
        assertEq(11, kept.getJSONObject(0).getInt("currentChapter"), "kept a with higher chapter");
        assertEq(1, kept.getJSONObject(1).getInt("currentChapter"), "kept other slug");

        boolean foundLog = false;
        for (String line : Log.lines) {
            if (line.contains("not pulled back")) {
                foundLog = true;
                break;
            }
        }
        assertTrue(foundLog, "expected log line mentioning 'not pulled back'");
    }

    private static void testWithoutDeletedEmptyStorage() throws Exception {
        JSONArray remote = new JSONArray().put(entry("a", 5)).put(entry("b", 9));

        // 1. No key in storage
        JSONArray resNone = AutoSyncPatch.withoutDeleted(remote);
        assertSlugs(resNone, "a", "b");

        // 2. Empty string
        HtcSettings.STORAGE.put("htc_sync_deleted", "   ");
        JSONArray resEmpty = AutoSyncPatch.withoutDeleted(remote);
        assertSlugs(resEmpty, "a", "b");

        // 3. Empty JSON object {}
        HtcSettings.STORAGE.put("htc_sync_deleted", "{}");
        JSONArray resObj = AutoSyncPatch.withoutDeleted(remote);
        assertSlugs(resObj, "a", "b");
    }

    private static void testWithoutDeletedInvalidJson() throws Exception {
        HtcSettings.STORAGE.put("htc_sync_deleted", "{not valid json");
        JSONArray remote = new JSONArray().put(entry("a", 5)).put(entry("b", 9));

        JSONArray kept = AutoSyncPatch.withoutDeleted(remote);
        assertSlugs(kept, "a", "b");
    }

    // ---------------------------------------------------------------------------------------------
    // onSyncButton tests (authorization always null)

    private static void testOnSyncButtonMapNewestFirst() throws Exception {
        String pulled = "{\"recentReads\":{\"old\":4,\"new\":9}}";

        JSONObject newest = new JSONObject(AutoSyncPatch.onSyncButton(new JSONArray(), pulled, null, true));
        assertSlugs(newest.getJSONArray("recentReads"), "new", "old");

        JSONObject oldest = new JSONObject(AutoSyncPatch.onSyncButton(new JSONArray(), pulled, null, false));
        assertSlugs(oldest.getJSONArray("recentReads"), "old", "new");
    }

    private static void testOnSyncButtonArrayForm() throws Exception {
        JSONArray remoteItems = new JSONArray()
                .put(fullEntry("s1", "Truyện S1", 5, "Ch 5", 20))
                .put(fullEntry("s2", "Truyện S2", 8, "Ch 8", 30));
        String pulled = new JSONObject().put("recentReads", remoteItems).toString();

        JSONObject res = new JSONObject(AutoSyncPatch.onSyncButton(new JSONArray(), pulled, null, true));
        JSONArray list = res.getJSONArray("recentReads");
        assertSlugs(list, "s1", "s2");
        assertEq("Truyện S1", list.getJSONObject(0).getString("title"), "s1 title");
        assertEq(8, list.getJSONObject(1).getInt("currentChapter"), "s2 chapter");
    }

    private static void testOnSyncButtonEmptyPulled() throws Exception {
        JSONArray local = new JSONArray()
                .put(fullEntry("a", "A", 5, "Ch 5", 20))
                .put(fullEntry("b", "B", 3, "Ch 3", 10));

        for (String pulled : new String[]{null, "", "{}"}) {
            JSONObject res = new JSONObject(AutoSyncPatch.onSyncButton(local, pulled, null, true));
            assertSlugs(res.getJSONArray("recentReads"), "a", "b");
            assertEq("Đồng bộ truyện thành công", res.getString("message"), "message for pulled=" + pulled);
        }
    }

    private static void testOnSyncButtonMessage() throws Exception {
        JSONArray local = new JSONArray().put(fullEntry("a", "A", 5, "Ch 5", 20));

        JSONObject res0 = new JSONObject(AutoSyncPatch.onSyncButton(
                local, "{\"recentReads\":{\"a\":6}}", null, true));
        assertEq("Đồng bộ truyện thành công", res0.getString("message"), "0 added message");

        JSONObject res2 = new JSONObject(AutoSyncPatch.onSyncButton(
                local, "{\"recentReads\":{\"b\":2,\"c\":4}}", null, true));
        assertEq("Đồng bộ truyện thành công (+2 truyện)", res2.getString("message"), "+2 added message");
    }

    private static void testOnSyncButtonExcludesDeleted() throws Exception {
        HtcSettings.STORAGE.put("htc_sync_deleted", "{\"del\":10}");
        String pulled = "{\"recentReads\":{\"del\":10,\"keep\":3}}";

        JSONObject res = new JSONObject(AutoSyncPatch.onSyncButton(new JSONArray(), pulled, null, true));
        assertSlugs(res.getJSONArray("recentReads"), "keep");
    }

    private static void testOnSyncButtonPreservesTitles() throws Exception {
        JSONArray local = new JSONArray()
                .put(fullEntry("a", "Truyện A", 5, "Chương 5", 100, "Tiên Hiệp"))
                .put(fullEntry("b", "Truyện B", 10, "Chương 10", 50, "Kiếm Hiệp"));
        String pulled = "{\"recentReads\":{\"a\":12,\"b\":8}}";

        JSONObject res = new JSONObject(AutoSyncPatch.onSyncButton(local, pulled, null, true));
        JSONArray list = res.getJSONArray("recentReads");
        assertSlugs(list, "a", "b");

        JSONObject outA = list.getJSONObject(0);
        assertEq(12, outA.getInt("currentChapter"), "a updated to server chapter");
        assertEq("Truyện A", outA.getString("title"), "a local title preserved despite server higher chapter");

        JSONObject outB = list.getJSONObject(1);
        assertEq(10, outB.getInt("currentChapter"), "b kept local chapter");
        assertEq("Truyện B", outB.getString("title"), "b local title preserved");
        assertEq("Chương 10", outB.getString("chapterTitle"), "b local chapterTitle preserved");
    }

    // ---------------------------------------------------------------------------------------------
    // fillBookInfo + end-to-end tests (local HTTP server)

    private static void testFillBookInfoComplete() throws Exception {
        Map<String, byte[]> routes = new HashMap<>();
        routes.put("/books/s1.json",
                "{\"title\":\"Truyện S1\",\"categories\":[{\"name\":\"Tiên Hiệp\"}],\"currentChapter\":120}"
                        .getBytes(StandardCharsets.UTF_8));
        routes.put("/chapters/s1.json.gz", gzip("{\"92\":{\"title\":\"Chương 92: Ma Thần\"}}"));

        HttpServer server = startServer(routes);
        try {
            AppInfo.STATIC_URLS[0] = "http://127.0.0.1:" + server.getAddress().getPort();
            JSONObject item = new JSONObject()
                    .put("slug", "s1")
                    .put("title", "")
                    .put("currentChapter", 92)
                    .put("chapterTitle", "");
            JSONArray items = new JSONArray().put(item);

            int filled = AutoSyncPatch.fillBookInfo(items, 5_000, true);
            assertEq(1, filled, "fillBookInfo return count");
            assertEq("Truyện S1", item.getString("title"), "filled title");
            assertEq(120, item.getInt("totalChapter"), "filled totalChapter");
            assertEq("Chương 92: Ma Thần", item.getString("chapterTitle"), "filled chapterTitle");
            assertEq(1, item.getJSONArray("categories").length(), "filled categories length");
            assertEq("Tiên Hiệp", item.getJSONArray("categories").getJSONObject(0).getString("name"),
                    "filled category name");
        } finally {
            server.stop(0);
        }
    }

    private static void testFillBookInfoPreservesLocalTitle() throws Exception {
        Map<String, byte[]> routes = new HashMap<>();
        routes.put("/books/s2.json",
                "{\"title\":\"Truyện Server S2\",\"categories\":[{\"name\":\"Huyền Huyễn\"}],\"currentChapter\":200}"
                        .getBytes(StandardCharsets.UTF_8));

        HttpServer server = startServer(routes);
        try {
            AppInfo.STATIC_URLS[0] = "http://127.0.0.1:" + server.getAddress().getPort();
            JSONObject item = new JSONObject()
                    .put("slug", "s2")
                    .put("title", "Truyện Local S2")
                    .put("currentChapter", 50)
                    .put("totalChapter", 50)
                    .put("chapterTitle", "Chương 50");
            JSONArray items = new JSONArray().put(item);

            int filled = AutoSyncPatch.fillBookInfo(items, 5_000, true);
            assertEq(1, filled, "totalChapter updated");
            assertEq("Truyện Local S2", item.getString("title"), "local title not overwritten");
            assertEq(200, item.getInt("totalChapter"), "totalChapter updated to 200");
        } finally {
            server.stop(0);
        }
    }

    private static void testFillBookInfo404SetsTotalChapter() throws Exception {
        HttpServer server = startServer(new HashMap<>());
        try {
            AppInfo.STATIC_URLS[0] = "http://127.0.0.1:" + server.getAddress().getPort();
            JSONObject item = new JSONObject()
                    .put("slug", "s3")
                    .put("title", "")
                    .put("currentChapter", 77)
                    .put("chapterTitle", "");
            JSONArray items = new JSONArray().put(item);

            int filled = AutoSyncPatch.fillBookInfo(items, 5_000, true);
            assertEq(0, filled, "nothing fetched on 404");
            assertEq(77, item.getInt("totalChapter"), "totalChapter falls back to currentChapter");
        } finally {
            server.stop(0);
        }
    }

    private static void testFillBookInfoFallbackHost() throws Exception {
        Map<String, byte[]> routes = new HashMap<>();
        routes.put("/books/s4.json",
                "{\"title\":\"Fallback S4\",\"categories\":[],\"currentChapter\":80}"
                        .getBytes(StandardCharsets.UTF_8));
        routes.put("/chapters/s4.json.gz", gzip("{\"15\":{\"title\":\"Chương 15: Thử thách\"}}"));

        HttpServer server = startServer(routes);
        try {
            // Leave STATIC_URLS[0] at default http://127.0.0.1:9 (connection refused)
            AppInfo.STATIC_URLS[1] = "http://127.0.0.1:" + server.getAddress().getPort();
            JSONObject item = new JSONObject()
                    .put("slug", "s4")
                    .put("title", "")
                    .put("currentChapter", 15)
                    .put("chapterTitle", "");
            JSONArray items = new JSONArray().put(item);

            int filled = AutoSyncPatch.fillBookInfo(items, 5_000, true);
            assertEq(1, filled, "filled via fallback host");
            assertEq("Fallback S4", item.getString("title"), "title from fallback host");
            assertEq(80, item.getInt("totalChapter"), "totalChapter from fallback host");
            assertEq("Chương 15: Thử thách", item.getString("chapterTitle"), "chapterTitle from fallback host");
        } finally {
            server.stop(0);
        }
    }

    private static void testFillBookInfoPlainChapterList() throws Exception {
        Map<String, byte[]> routes = new HashMap<>();
        routes.put("/books/s5.json",
                "{\"title\":\"Truyện S5\",\"categories\":[],\"currentChapter\":50}"
                        .getBytes(StandardCharsets.UTF_8));
        routes.put("/chapters/s5.json.gz",
                "{\"10\":{\"title\":\"Chương 10: Khởi đầu\"}}".getBytes(StandardCharsets.UTF_8));

        HttpServer server = startServer(routes);
        try {
            AppInfo.STATIC_URLS[0] = "http://127.0.0.1:" + server.getAddress().getPort();
            JSONObject item = new JSONObject()
                    .put("slug", "s5")
                    .put("title", "")
                    .put("currentChapter", 10)
                    .put("chapterTitle", "");
            JSONArray items = new JSONArray().put(item);

            int filled = AutoSyncPatch.fillBookInfo(items, 5_000, true);
            assertEq(1, filled, "plain chapter list filled");
            assertEq("Chương 10: Khởi đầu", item.getString("chapterTitle"), "plain JSON chapterTitle");
        } finally {
            server.stop(0);
        }
    }

    private static void testOnSyncButtonEndToEndWithServer() throws Exception {
        Map<String, byte[]> routes = new HashMap<>();
        routes.put("/books/s6.json",
                "{\"title\":\"Truyện S6\",\"categories\":[{\"name\":\"Võng Du\"}],\"currentChapter\":300}"
                        .getBytes(StandardCharsets.UTF_8));
        routes.put("/chapters/s6.json.gz", gzip("{\"15\":{\"title\":\"Chương 15: Lên đường\"}}"));

        HttpServer server = startServer(routes);
        try {
            AppInfo.STATIC_URLS[0] = "http://127.0.0.1:" + server.getAddress().getPort();
            JSONArray local = new JSONArray()
                    .put(fullEntry("loc1", "Local 1", 5, "Chương 5", 40, "Tiên Hiệp"));
            String pulled = "{\"recentReads\":{\"s6\":15}}";

            JSONObject res = new JSONObject(AutoSyncPatch.onSyncButton(local, pulled, null, true));
            assertEq("Đồng bộ truyện thành công (+1 truyện)", res.getString("message"), "e2e message");

            JSONArray list = res.getJSONArray("recentReads");
            assertSlugs(list, "loc1", "s6");

            JSONObject s6 = list.getJSONObject(1);
            assertEq(15, s6.getInt("currentChapter"), "s6 chapter");
            assertEq("Truyện S6", s6.getString("title"), "s6 title filled");
            assertEq(300, s6.getInt("totalChapter"), "s6 totalChapter filled");
            assertEq("Chương 15: Lên đường", s6.getString("chapterTitle"), "s6 chapterTitle filled");
        } finally {
            server.stop(0);
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Helpers

    private static void runTest(String name, ThrowingTest test) {
        HtcSettings.reset();
        AppInfo.reset();
        Log.lines.clear();
        try {
            test.run();
            pass(name);
        } catch (Throwable t) {
            String msg = t.getMessage();
            fail(name, (msg == null || msg.isEmpty()) ? t.toString() : t.getClass().getSimpleName() + ": " + msg);
        }
    }

    private static JSONObject entry(String slug, Object chapter) throws Exception {
        return new JSONObject()
                .put("slug", slug)
                .put("currentChapter", chapter);
    }

    private static JSONObject fullEntry(String slug, String title, Object chapter, String chapterTitle,
                                        int totalChapter, String... categories) throws Exception {
        JSONArray cats = new JSONArray();
        for (String c : categories) cats.put(c);
        return new JSONObject()
                .put("slug", slug)
                .put("title", title)
                .put("categories", cats)
                .put("currentChapter", chapter)
                .put("chapterTitle", chapterTitle)
                .put("totalChapter", totalChapter);
    }

    private static HttpServer startServer(Map<String, byte[]> routes) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            try (InputStream in = exchange.getRequestBody()) {
                byte[] buf = new byte[256];
                while (in.read(buf) != -1) {
                    // drain request body
                }
            }
            String path = exchange.getRequestURI().getPath();
            byte[] body = routes.get(path);
            if (body == null) {
                exchange.sendResponseHeaders(404, -1);
                exchange.close();
                return;
            }
            exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
            exchange.sendResponseHeaders(200, body.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(body);
            }
        });
        server.start();
        return server;
    }

    private static byte[] gzip(String text) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (GZIPOutputStream gz = new GZIPOutputStream(baos)) {
            gz.write(text.getBytes(StandardCharsets.UTF_8));
        }
        return baos.toByteArray();
    }

    private static void assertSlugs(JSONArray items, String... expected) throws Exception {
        if (items.length() != expected.length) {
            throw new AssertionError("expected " + expected.length + " items " + java.util.Arrays.toString(expected)
                    + ", got " + items.length() + ": " + items);
        }
        for (int i = 0; i < expected.length; i++) {
            String actual = items.getJSONObject(i).optString("slug", null);
            if (!expected[i].equals(actual)) {
                throw new AssertionError("at index " + i + ": expected slug '" + expected[i]
                        + "', got '" + actual + "' in " + items);
            }
        }
    }

    private static void assertEq(Object expected, Object actual, String what) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(what + ": expected <" + expected + ">, got <" + actual + ">");
        }
    }

    private static void assertTrue(boolean condition, String what) {
        if (!condition) {
            throw new AssertionError(what);
        }
    }

    private static void pass(String name) {
        passed++;
        System.out.println("PASS: " + name);
    }

    private static void fail(String name, String reason) {
        failed++;
        System.out.println("FAIL: " + name + " - " + reason);
    }
}
