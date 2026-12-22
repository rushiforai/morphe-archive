/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Modified for HushPine (PineDrama), 2026.
 */
package app.morphe.extension.pinedrama.repost;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import app.morphe.extension.pinedrama.follow.FollowDiagnostics;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.settings.BaseSettings;
import app.morphe.extension.shared.settings.preference.LogBufferManager;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class RepostDiagnosticsTest {
    private boolean previousDebug;

    public static final class Request {
        private final String path;
        Request(String path) { this.path = path; }
        public String getPath() { return path; }
    }

    /**
     * PineDrama 48.2.3's raw response (LX/0N2T): the HTTP status is its one int field, beside the
     * URL, the reason and the headers.
     */
    public static final class RawResponse {
        public final String url = "https://example.invalid/tiktok/v1/upvote/publish";
        public final int status;
        public final String reason = "OK";
        RawResponse(int status) { this.status = status; }
    }

    /**
     * And its parsed response (LX/0QpB): the raw response in a field of that class, the body in
     * its one Object field. The names are R8's and move every build, so neither is read by name.
     */
    public static final class Parsed {
        public final RawResponse raw;
        public final Object body;
        Parsed(Object body) { this(200, body); }
        Parsed(int code, Object body) { raw = new RawResponse(code); this.body = body; }
    }

    /** BaseResponse, which every repost answer extends, declares the two codes. */
    public static class BaseResponse {
        public int status_code;
        public int error_code;
        public String status_msg;
    }

    public static final class Body extends BaseResponse {
        public final List<Item> upvoteLists;
        Body(int status, String message, List<Item> items) {
            status_code = status;
            error_code = 0;
            status_msg = message;
            upvoteLists = items;
        }
    }

    public static final class Item {
        public final String itemId;
        Item(String id) { itemId = id; }
    }

    public static final class ServerRefusal extends RuntimeException {
        ServerRefusal() { super("private repost note"); }
        public int getErrorCode() { return 2098; }
    }

    public static final class HttpFailure extends RuntimeException {
        HttpFailure() { super("private repost note"); }
        public int getStatusCode() { return 503; }
    }

    @Before public void setUp() {
        Utils.setContext(RuntimeEnvironment.getApplication());
        previousDebug = BaseSettings.DEBUG.get();
        BaseSettings.DEBUG.save(true);
    }

    @After public void tearDown() {
        BaseSettings.DEBUG.save(previousDebug);
    }

    @Test public void onlyRepostWritesAndReadbacksAreObserved() {
        assertEquals("publish", RepostDiagnostics.pathKind(new Request("/tiktok/v1/upvote/publish")));
        assertEquals("publish", RepostDiagnostics.pathKind(new Request("/tiktok/v1/upvote/batch_publish")));
        assertEquals("batch_list", RepostDiagnostics.pathKind(new Request("/tiktok/v1/upvote/batch_list")));
        assertEquals("item/list", RepostDiagnostics.pathKind(new Request("/tiktok/v1/upvote/item/list")));
        assertNull(RepostDiagnostics.pathKind(new Request("/tiktok/v1/upvote/publish_comment")));
        assertNull(RepostDiagnostics.pathKind(new Request("/aweme/v1/comment/list")));
        assertNull(RepostDiagnostics.pathKind(new Object()));
        assertNull(RepostDiagnostics.pathKind(null));
    }

    @Test public void requestRefusalAndReadbackAreLoggedWithoutTheVideoIdOrNote() {
        String itemId = "9876543210123456789";
        String note = "private repost note";
        RepostDiagnostics.onPublishRequested(itemId, note);
        RepostDiagnostics.onNetworkRequest(new Request("/tiktok/v1/upvote/publish"));
        RepostDiagnostics.onParsedResponse(new Request("/tiktok/v1/upvote/publish"),
                new Parsed(new Body(2098, note, null)));
        RepostDiagnostics.onParsedResponse(new Request("/tiktok/v1/upvote/batch_list"),
                new Parsed(new Body(0, "", Arrays.asList(new Item("other"), new Item(itemId)))));

        String report = LogBufferManager.snapshotForCrash(100_000);
        assertTrue(report, report.contains("PineDrama RepostProbe] request itemHash="));
        assertTrue(report, report.contains("status_code=2098"));
        assertTrue(report, report.contains("outcome=server_refused"));
        assertTrue(report, report.contains("RepostProbe] readback"));
        assertTrue(report, report.contains("items=2"));
        assertTrue(report, report.contains("target=found"));
        assertFalse(report, report.contains(itemId));
        assertFalse(report, report.contains(note));
    }

    @Test public void statusAndPartialReadbacksStayHonest() {
        assertEquals("transport_refused", RepostDiagnostics.outcome("403", "false", "0", "0"));
        assertEquals("transport_refused", RepostDiagnostics.outcome("n/a", "n/a", "0", "0"));
        assertEquals("unknown_body", RepostDiagnostics.outcome("200", "true", "null", "null"));
        assertEquals("server_accepted", RepostDiagnostics.outcome("200", "true", "0", "0"));
        assertEquals("server_refused", RepostDiagnostics.outcome("200", "true", "0", "14"));

        String hash = FollowDiagnostics.pseudonym("123");
        assertEquals("not_in_page", RepostDiagnostics.readbackTarget(
                new Body(0, "", Collections.emptyList()), hash, 100L, 101L));
        assertEquals("no_recent_request", RepostDiagnostics.readbackTarget(
                new Body(0, "", Collections.emptyList()), hash, 100L, 120_101L));
        assertEquals("unknown", RepostDiagnostics.readbackTarget(new Object(), hash, 100L, 101L));
    }

    @Test public void theRawResponseAndHttpFailureNameTheirCodes() {
        assertEquals("2098", RepostDiagnostics.errorStatus(new ServerRefusal()));
        assertEquals("503", RepostDiagnostics.errorStatus(new HttpFailure()));
        assertEquals("unknown", RepostDiagnostics.errorStatus(new RuntimeException()));

        RepostDiagnostics.onNetworkResponse(new Request("/tiktok/v1/upvote/publish"), new RawResponse(200));
        RepostDiagnostics.onParseThrowable(new Request("/tiktok/v1/upvote/publish"), new HttpFailure());
        String report = LogBufferManager.snapshotForCrash(100_000);
        assertTrue(report, report.contains("network response id="));
        assertTrue(report, report.contains("http=200"));
        assertTrue(report, report.contains("parse error id="));
        assertTrue(report, report.contains("status_code=503"));
        assertFalse(report, report.contains("private repost note"));
    }

    @Test public void theParsedResponseIsReadThroughItsRawResponse() {
        RepostDiagnostics.onParsedResponse(new Request("/tiktok/v1/upvote/publish"),
                new Parsed(403, new Body(0, "", null)));
        String report = LogBufferManager.snapshotForCrash(100_000);
        assertTrue(report, report.contains("http=403"));
        assertTrue(report, report.contains("outcome=transport_refused"));
    }

    @Test public void nothingIsLoggedWithDiagnosticLoggingOff() {
        BaseSettings.DEBUG.save(false);
        String before = LogBufferManager.snapshotForCrash(100_000);
        RepostDiagnostics.onPublishRequested("5550001112223334445", "a note");
        RepostDiagnostics.onParsedResponse(new Request("/tiktok/v1/upvote/publish"),
                new Parsed(new Body(7, "", null)));
        String after = LogBufferManager.snapshotForCrash(100_000);
        assertEquals(before, after);
    }
}
