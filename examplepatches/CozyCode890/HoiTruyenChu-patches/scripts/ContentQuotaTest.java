// JVM unit tests of shared/ContentQuota and its use by sync/AutoSyncPatch (plain Java, no JUnit).
// Run from the repo root:
//   python scripts/cd/unit_tests.py ContentQuotaTest
// The server answers below are assumptions based on what the app shows (HTTP 200 with a sentence instead
// of the link when the daily chapter reads are used up); no real server is called.
package app.hoitruyenchu.extension.itruyenchu.patches.sync;

import android.util.Log;

import com.sun.net.httpserver.HttpServer;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import app.hoitruyenchu.extension.itruyenchu.patches.shared.AppInfo;
import app.hoitruyenchu.extension.itruyenchu.patches.shared.ContentQuota;
import app.hoitruyenchu.extension.itruyenchu.patches.shared.HtcSettings;

public class ContentQuotaTest {

    @FunctionalInterface
    private interface ThrowingTest {
        void run() throws Exception;
    }

    private static final String REFUSAL = "Bạn đã đọc hết lượt chương trong hôm nay rồi, hãy quay lại vào ngày mai nhé";
    private static final String LINK = "https://r2.example/chuong-51.txt?X-Amz-Expires=900";
    /** 2026-12-05 23:59:59 in Vietnam (UTC+7). */
    private static final long LAST_SECOND_OF_DAY = 1796489999000L;

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        runTest("isContentPath: chapter content calls only", ContentQuotaTest::testIsContentPath);
        runTest("isRefusal: sentence in content or message, not a link, not session expiry",
                ContentQuotaTest::testIsRefusal);
        runTest("onResponse: counts every answer, refusal kept until a link comes back",
                ContentQuotaTest::testCountAndRefusal);
        runTest("onResponse: error statuses are counted but are no refusal", ContentQuotaTest::testErrorStatus);
        runTest("new day (Vietnam time): count back to 0 and refusal cleared", ContentQuotaTest::testNewDay);
        runTest("summary: count and the server's sentence", ContentQuotaTest::testSummary);
        runTest("sync button: refused recording is counted, later presses send nothing",
                ContentQuotaTest::testSyncButtonStopsAfterRefusal);
        runTest("sync button: recording that gets a link is counted, not refused",
                ContentQuotaTest::testSyncButtonRecordsWithLink);

        System.out.println("Summary: " + passed + " passed, " + failed + " failed.");
        if (failed > 0) System.exit(1);
    }

    // ---------------------------------------------------------------------------------------------

    private static void testIsContentPath() {
        assertTrue(ContentQuota.isContentPath("/chapters/a/content/51"), "/chapters/a/content/51");
        assertTrue(ContentQuota.isContentPath("/chapters/ten-truyen/content/51.5"), "decimal chapter");
        assertTrue(ContentQuota.isContentPath("/chapters/a/content/0"), "chapter 0 also uses a read");
        assertTrue(!ContentQuota.isContentPath("/free/a/chuong-1.txt"), "free chapter file");
        assertTrue(!ContentQuota.isContentPath("/chapters/a/content/51/x"), "longer path");
        assertTrue(!ContentQuota.isContentPath("/chapters/a.json.gz"), "chapter list");
        assertTrue(!ContentQuota.isContentPath("/users/sync-books-new"), "sync");
        assertTrue(!ContentQuota.isContentPath(null), "null");
    }

    private static void testIsRefusal() throws Exception {
        assertTrue(ContentQuota.isRefusal(200, json("content", REFUSAL)), "sentence in content");
        assertTrue(ContentQuota.isRefusal(200, json("message", REFUSAL)), "only a message");
        assertTrue(ContentQuota.isRefusal(201, json("error", "Cần gói hội viên")), "only an error");
        assertTrue(!ContentQuota.isRefusal(200, json("content", LINK)), "link");
        assertTrue(!ContentQuota.isRefusal(200, json("content", " HTTPS://R2.example/x ")), "link, other case");
        assertTrue(!ContentQuota.isRefusal(200,
                new JSONObject().put("content", LINK).put("message", "ok").toString()), "link and a message");
        assertTrue(!ContentQuota.isRefusal(200, json("content", "Phiên đăng nhập hết hạn, hãy đăng nhập lại")),
                "session expired");
        assertTrue(!ContentQuota.isRefusal(200, "<html>Bad gateway</html>"), "not JSON");
        assertTrue(!ContentQuota.isRefusal(200, "{broken"), "broken JSON");
        assertTrue(!ContentQuota.isRefusal(200, null), "no body");
        assertTrue(!ContentQuota.isRefusal(200, "{}"), "empty object");
        assertTrue(!ContentQuota.isRefusal(200, "{\"content\":null}"), "null content");
        assertTrue(!ContentQuota.isRefusal(500, json("message", REFUSAL)), "HTTP 500");
        assertTrue(!ContentQuota.isRefusal(429, json("message", REFUSAL)), "HTTP 429");
    }

    private static void testCountAndRefusal() throws Exception {
        ContentQuota.setNowForTest(LAST_SECOND_OF_DAY - 3_600_000L);
        assertEq(0, ContentQuota.countToday(), "start");
        ContentQuota.onResponse(200, json("content", LINK));
        assertEq(1, ContentQuota.countToday(), "after a link");
        assertTrue(!ContentQuota.isRefused(), "not refused after a link");
        ContentQuota.onResponse(200, json("content", REFUSAL));
        assertEq(2, ContentQuota.countToday(), "after the refusal");
        assertTrue(ContentQuota.isRefused(), "refused");
        assertEq(REFUSAL, ContentQuota.refusalMessage(), "server's sentence kept");
        ContentQuota.onResponse(200, "{}");
        assertTrue(ContentQuota.isRefused(), "still refused after an answer without link");
        ContentQuota.onResponse(200, json("content", LINK));
        assertEq(4, ContentQuota.countToday(), "four answers");
        assertTrue(!ContentQuota.isRefused(), "a link clears the refusal");

        StringBuilder longText = new StringBuilder();
        for (int i = 0; i < 50; i++) longText.append("hết lượt ");
        ContentQuota.onResponse(200, json("content", longText.toString()));
        assertEq(200, ContentQuota.refusalMessage().length(), "sentence cut to 200 characters");
    }

    private static void testErrorStatus() throws Exception {
        ContentQuota.setNowForTest(LAST_SECOND_OF_DAY - 60_000L);
        ContentQuota.onResponse(500, null);
        ContentQuota.onResponse(429, null);
        ContentQuota.onResponse(404, null);
        assertEq(3, ContentQuota.countToday(), "errors counted");
        assertTrue(!ContentQuota.isRefused(), "errors are no refusal");
    }

    private static void testNewDay() throws Exception {
        ContentQuota.setNowForTest(LAST_SECOND_OF_DAY);
        ContentQuota.onResponse(200, json("content", LINK));
        ContentQuota.onResponse(200, json("content", REFUSAL));
        assertEq(2, ContentQuota.countToday(), "23:59:59");
        assertTrue(ContentQuota.isRefused(), "refused at 23:59:59");
        ContentQuota.setNowForTest(LAST_SECOND_OF_DAY + 1000L);
        assertEq(0, ContentQuota.countToday(), "00:00:00 next day");
        assertTrue(!ContentQuota.isRefused(), "refusal cleared the next day");
        ContentQuota.onResponse(200, json("content", LINK));
        assertEq(1, ContentQuota.countToday(), "counting again");
    }

    private static void testSummary() throws Exception {
        ContentQuota.setNowForTest(LAST_SECOND_OF_DAY - 60_000L);
        assertEq("0 lượt (đếm trên máy này)", ContentQuota.summary(), "nothing yet");
        ContentQuota.onResponse(200, json("content", LINK));
        ContentQuota.onResponse(200, json("message", REFUSAL));
        assertEq("2 lượt (đếm trên máy này). Máy chủ đã từ chối: " + REFUSAL, ContentQuota.summary(), "refused");
    }

    private static void testSyncButtonStopsAfterRefusal() throws Exception {
        Map<String, String> answers = new ConcurrentHashMap<>();
        answers.put("/chapters/a/content/12", json("content", REFUSAL));
        answers.put("/chapters/b/content/7", json("content", LINK));
        Map<String, AtomicInteger> hits = new ConcurrentHashMap<>();
        HttpServer server = startServer(answers, hits);
        try {
            AppInfo.API_URL = "http://127.0.0.1:" + server.getAddress().getPort();
            AutoSyncPatch.onSyncButton(new JSONArray().put(entry("a", 12)), "{}", "Bearer test-token", true);
            assertEq(1, hitsOf(hits, "/chapters/a/content/12"), "a recorded once");
            assertEq(1, ContentQuota.countToday(), "the refused call is counted");
            assertTrue(ContentQuota.isRefused(), "refusal noticed");
            assertTrue(Log.lines.toString().contains("refused: " + REFUSAL), "refusal logged, not 'recorded'");

            AutoSyncPatch.onSyncButton(new JSONArray().put(entry("b", 7)), "{}", "Bearer test-token", true);
            assertEq(0, hitsOf(hits, "/chapters/b/content/7"), "no call after the refusal");
            assertEq(1, ContentQuota.countToday(), "still one");
        } finally {
            server.stop(0);
        }
    }

    private static void testSyncButtonRecordsWithLink() throws Exception {
        Map<String, String> answers = new ConcurrentHashMap<>();
        answers.put("/chapters/c/content/60", json("content", LINK));
        Map<String, AtomicInteger> hits = new ConcurrentHashMap<>();
        HttpServer server = startServer(answers, hits);
        try {
            AppInfo.API_URL = "http://127.0.0.1:" + server.getAddress().getPort();
            AutoSyncPatch.onSyncButton(new JSONArray().put(entry("c", 60)), "{}", "Bearer test-token", true);
            assertEq(1, hitsOf(hits, "/chapters/c/content/60"), "c recorded once");
            assertEq(1, ContentQuota.countToday(), "counted");
            assertTrue(!ContentQuota.isRefused(), "not refused");
            assertTrue(Log.lines.toString().contains("recorded chapter 60 of c"), "recorded logged");
        } finally {
            server.stop(0);
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Helpers

    private static void runTest(String name, ThrowingTest test) {
        HtcSettings.reset();
        AppInfo.reset();
        ContentQuota.resetForTest();
        ContentQuota.setNowForTest(LAST_SECOND_OF_DAY - 7_200_000L);
        Log.lines.clear();
        try {
            test.run();
            passed++;
            System.out.println("PASS: " + name);
        } catch (Throwable t) {
            failed++;
            String msg = t.getMessage();
            System.out.println("FAIL: " + name + " - "
                    + ((msg == null || msg.isEmpty()) ? t.toString() : t.getClass().getSimpleName() + ": " + msg));
        }
    }

    private static String json(String key, String value) throws Exception {
        return new JSONObject().put(key, value).toString();
    }

    private static JSONObject entry(String slug, int chapter) throws Exception {
        return new JSONObject().put("slug", slug).put("title", "Truyện " + slug).put("currentChapter", chapter);
    }

    private static int hitsOf(Map<String, AtomicInteger> hits, String path) {
        AtomicInteger n = hits.get(path);
        return n == null ? 0 : n.get();
    }

    private static HttpServer startServer(Map<String, String> answers, Map<String, AtomicInteger> hits)
            throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            try (InputStream in = exchange.getRequestBody()) {
                byte[] buf = new byte[256];
                while (in.read(buf) != -1) {
                    // drain request body
                }
            }
            String path = exchange.getRequestURI().getPath();
            hits.computeIfAbsent(path, k -> new AtomicInteger()).incrementAndGet();
            String answer = answers.get(path);
            if (answer == null) {
                exchange.sendResponseHeaders(404, -1);
                exchange.close();
                return;
            }
            byte[] body = answer.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
            exchange.sendResponseHeaders(200, body.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(body);
            }
        });
        server.start();
        return server;
    }

    private static void assertEq(Object expected, Object actual, String what) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(what + ": expected <" + expected + ">, got <" + actual + ">");
        }
    }

    private static void assertTrue(boolean condition, String what) {
        if (!condition) throw new AssertionError(what);
    }
}
