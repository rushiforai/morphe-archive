/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.actions;

import static app.hushpinterest.extension.pinterest.actions.MediaHostForTests.ORIGINALS;
import static app.hushpinterest.extension.pinterest.actions.MediaHostForTests.STAND_IN;
import static org.junit.Assert.*;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.net.SocketTimeoutException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class OriginalLookupTest {
    private final PinMedia.Source standIn = new PinMedia.Source(STAND_IN, "image/jpeg", ".jpg");
    private MediaHostForTests host;

    @Before public void install() { host = MediaHostForTests.install(); }

    @After public void restore() { host.close(); }

    @Test public void theFirstOriginalTheMediaHostHasWinsAndEveryQuestionIsAHeadWithoutRedirects() {
        host.answer(ORIGINALS + ".png", 200, "image/png");
        PinMedia.Source found = OriginalLookup.find(standIn);
        assertEquals(ORIGINALS + ".png", found.url);
        assertEquals("image/png", found.mime);
        assertEquals(".png", found.suffix);
        assertEquals(List.of(ORIGINALS + ".jpg", ORIGINALS + ".png"), addresses());
        for (MediaHostForTests.Head head : host.asked) {
            assertEquals("HEAD", head.method());
            assertFalse(head.followsRedirects());
            assertEquals(5000, head.connectTimeout());
            assertTrue(head.disconnected);
        }
    }

    @Test public void anAnswerThatIsntTheNamedImageTypeOrIsARedirectDoesNotCount() {
        host.answer(ORIGINALS + ".jpg", 200, "text/html")
                .answer(ORIGINALS + ".png", 302, "image/png")
                .answer(ORIGINALS + ".gif", 200, "image/png");
        assertSame(standIn, OriginalLookup.find(standIn));
        assertEquals(List.of(ORIGINALS + ".jpg", ORIGINALS + ".png", ORIGINALS + ".gif", ORIGINALS + ".webp"), addresses());
        host.asked.clear();
        host.answer(ORIGINALS + ".webp", 200, "Image/WebP; charset=binary");
        assertEquals(ORIGINALS + ".webp", OriginalLookup.find(standIn).url);
    }

    @Test public void anUnreachableHostStopsAtTheFirstFailureAndKeepsTheStandIn() {
        host.fail(ORIGINALS + ".jpg", new SocketTimeoutException("slow"))
                .answer(ORIGINALS + ".png", 200, "image/png");
        assertSame(standIn, OriginalLookup.find(standIn));
        assertEquals(List.of(ORIGINALS + ".jpg"), addresses());
        assertFalse("asking again later may find it", OriginalLookup.look(standIn).settled);
    }

    /** A server error or a rate limit says the host is busy, not that the original isn't there. */
    @Test public void aBusyHostStopsLikeAnUnreachableOneAndLeavesTheAnswerUnsettled() {
        for (int status : new int[]{500, 503, 429}) {
            host.asked.clear();
            host.answer(ORIGINALS + ".jpg", status, "image/jpeg").answer(ORIGINALS + ".png", 200, "image/png");
            OriginalLookup.Found found = OriginalLookup.look(standIn);
            assertSame(standIn, found.source);
            assertFalse(String.valueOf(status), found.settled);
            assertEquals(List.of(ORIGINALS + ".jpg"), addresses());
        }
    }

    @Test public void anOriginalFoundOrRefusedEverywhereSettlesTheAnswer() {
        OriginalLookup.Found refused = OriginalLookup.look(standIn);
        assertSame(standIn, refused.source);
        assertTrue("four 403s are an answer", refused.settled);
        host.answer(ORIGINALS + ".png", 200, "image/png");
        assertTrue(OriginalLookup.look(standIn).settled);
    }

    @Test public void allCandidatesShareOneDeadlineAndATimeoutCanBeRetried() {
        AtomicLong clock = new AtomicLong();
        OriginalLookup.connection = uri -> {
            clock.addAndGet(6000);
            return host.open(uri);
        };
        OriginalLookup.Found timedOut = OriginalLookup.look(standIn, clock::get, 10000);
        assertSame(standIn, timedOut.source);
        assertFalse("a deadline is not evidence that originals are absent", timedOut.settled);
        assertEquals(List.of(ORIGINALS + ".jpg", ORIGINALS + ".png"), addresses());
        assertTrue(host.asked.stream().allMatch(head -> head.disconnected));

        OriginalLookup.connection = host;
        host.answer(ORIGINALS + ".png", 200, "image/png");
        assertEquals(ORIGINALS + ".png", OriginalLookup.look(standIn).source.url);
    }

    @Test public void anAddressWithoutTheHashPathIsNeverAskedAbout() {
        for (String url : new String[]{"https://i.pinimg.com/736x/preview.jpg",
                "https://i.pinimg.com/originals/0b/b2/5b/0bb25b05de960e1fee5da5e9c4e8f12e.jpg",
                "https://i.pinimg.com/150x150/0b/b2/5b/0bb25b05de960e1fee5da5e9c4e8f12e.jpg",
                "https://i.pinimg.com/736x/aa/b2/5b/0bb25b05de960e1fee5da5e9c4e8f12e.jpg",
                "https://i.pinimg.com/736x/0b/b2/5b/0bb25b05de960e1fee5da5e9c4e8f12e.jpg#frag",
                "https://i.pinimg.com/736x/0b/b2/5b/0BB25B05DE960E1FEE5DA5E9C4E8F12E.jpg",
                "https://example.com/736x/0b/b2/5b/0bb25b05de960e1fee5da5e9c4e8f12e.jpg"}) {
            PinMedia.Source source = new PinMedia.Source(url, "image/jpeg", ".jpg");
            assertTrue(url, PinMedia.originals(source).isEmpty());
            assertSame(url, source, OriginalLookup.find(source));
        }
        assertTrue(host.asked.isEmpty());
    }

    /** #71: query parameters on a display size URL are stripped rather than blocking the clean /originals/ lookup. */
    @Test public void aQueryOnASizedAddressStillLooksUpTheCleanOriginal() {
        PinMedia.Source withQuery = new PinMedia.Source(
                "https://i.pinimg.com/236x/0b/b2/5b/0bb25b05de960e1fee5da5e9c4e8f12e.jpg?auto=webp&v=1",
                "image/jpeg", ".jpg");
        host.answer(ORIGINALS + ".jpg", 200, "image/jpg");
        PinMedia.Source found = OriginalLookup.find(withQuery);
        assertEquals(ORIGINALS + ".jpg", found.url);
        assertEquals(List.of(ORIGINALS + ".jpg"), addresses());
    }

    /** #71: a 236x-only closeup tries /originals/ first, then falls back to /736x/ before settling for 236x. */
    @Test public void aNarrowStandInFallsBackTo736xWhenOriginalsAreAbsent() {
        PinMedia.Source small = new PinMedia.Source(
                "https://i.pinimg.com/236x/0b/b2/5b/0bb25b05de960e1fee5da5e9c4e8f12e.jpg", "image/jpeg", ".jpg");
        host.answer(STAND_IN, 200, "image/jpeg");
        OriginalLookup.Found found = OriginalLookup.look(small);
        assertEquals(STAND_IN, found.source.url);
        assertTrue(found.settled);
        assertEquals(List.of(ORIGINALS + ".jpg", ORIGINALS + ".png", ORIGINALS + ".gif", ORIGINALS + ".webp", STAND_IN),
                addresses());
    }

    /** #71: every fallback path emits a distinct diagnostic counter so reports tell why the stand-in was used. */
    @Test public void fallbackPathsEmitDiagnosticCounters() {
        HookStatus.clear();
        PinMedia.Source noHash = new PinMedia.Source("https://i.pinimg.com/236x/preview.jpg", "image/jpeg", ".jpg");
        assertSame(noHash, OriginalLookup.find(noHash));
        String skipped = String.join("\n", HookStatus.report());
        assertTrue(skipped, skipped.contains("original lookup skipped: no hash path 1"));

        HookStatus.clear();
        PinMedia.Source small = new PinMedia.Source(
                "https://i.pinimg.com/236x/0b/b2/5b/0bb25b05de960e1fee5da5e9c4e8f12e.jpg", "image/jpeg", ".jpg");
        assertSame(small, OriginalLookup.find(small));
        String absent = String.join("\n", HookStatus.report());
        assertTrue(absent, absent.contains("original image absent, fell back to stand-in 1"));

        HookStatus.clear();
        host.fail(ORIGINALS + ".jpg", new SocketTimeoutException("slow"));
        assertSame(small, OriginalLookup.find(small));
        String unreachable = String.join("\n", HookStatus.report());
        assertTrue(unreachable, unreachable.contains("original image lookup unreachable 1"));
        HookStatus.clear();
    }

    private List<String> addresses() {
        List<String> found = new ArrayList<>();
        for (MediaHostForTests.Head head : host.asked) found.add(head.address());
        return found;
    }
}
