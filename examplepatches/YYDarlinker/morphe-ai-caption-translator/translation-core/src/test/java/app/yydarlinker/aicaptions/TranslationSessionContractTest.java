package app.yydarlinker.aicaptions;

import static org.junit.Assert.*;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.LooperMode;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
@LooperMode(LooperMode.Mode.PAUSED)
public class TranslationSessionContractTest extends TranslationPlaybackFixture {
    @Test public void sourceSelectionRendersOriginalWithoutProviderCallsOrNativeOwnership() throws Exception {
        original();
        awaitText("Hello world.");
        assertEquals(0, server.getRequestCount());
        assertFalse(RebuildController.ownsNativeTrack());
    }

    @Test public void projectionDiagnosticsReportEachPhaseOncePerBlock() {
        var slot = new RebuildWorkSet.Slot();
        assertTrue(slot.firstProjection(true, true));
        for (int i = 0; i < 1000; i++) assertFalse(slot.firstProjection(true, true));
        assertTrue(slot.firstProjection(true, false));
        assertFalse(slot.firstProjection(true, false));
        assertEquals(1003, slot.projectionCount);
    }

    @Test public void directCompanionsShareOverlapHoldAndSeekBoundaries() {
        var windows = new DirectCaptionWindows(java.util.List.of(
                new CaptionDocument.Cue(0, 3000, "outer"),
                new CaptionDocument.Cue(500, 1000, "old"),
                new CaptionDocument.Cue(500, 1000, "inner"),
                new CaptionDocument.Cue(3999, 4100, "next"),
                new CaptionDocument.Cue(5100, 5200, "last"),
                new CaptionDocument.Cue(20000, 21000, "far")));
        assertEquals(3, windows.companions(0).size());
        for (long at : new long[]{0, 500, 1000, 3998, 3999, 5100, 600}) {
            var unit = windows.companions(at).get(0);
            assertEquals(windows.at(at).text(), unit.sourceText());
            assertEquals(windows.at(at).displayEnd(), unit.endMs());
        }
        assertEquals("inner", windows.at(500).text());
        assertEquals("outer", windows.at(1000).text());
        assertNull(windows.at(4100));
        assertTrue(windows.companions(5200).isEmpty());
        assertNull(windows.at(21000));
    }

    @Test public void sourceWindowsBridgeOnlyShortPausesAndPreserveOriginalBoundaries() throws Exception {
        var shortGap = RebuildPresentationSelection.SourceWindow.of(0, 500, "one", 1499);
        assertEquals(500, shortGap.end());
        assertEquals(1499, shortGap.displayEnd());
        for (long next : new long[]{-1, 350, 500, 1500}) {
            assertEquals(500, RebuildPresentationSelection.SourceWindow.of(0, 500, "one", next).displayEnd());
        }
        authored = true;
        source = """
                {"events":[{"tStartMs":0,"dDurationMs":2000,"segs":[{"utf8":"First\\nline"}]},
                {"tStartMs":2600,"dDurationMs":3000,"segs":[{"utf8":"Next"}]}]}
                """.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        original();
        await("timed source", () -> frames.stream().anyMatch(f -> f.start == 0 && f.end == 2600));
        at(2300);
        assertEquals("First\nline", frames.get(frames.size() - 1).text());
        at(2600);
        awaitText("Next");
        assertEquals(0, server.getRequestCount());
    }

    @Test public void translationPostsOnceAndPublishesASourceBoundCaption() throws Exception {
        activate();
        awaitText(TRANSLATION);
        assertEquals(1, requests.size());
        assertEquals("Hello world.", requests.get(0).getString("source_text"));
        assertTrue(RebuildController.ownsNativeTrack());
        assertTrue(guard.isValid());
        assertFalse(guard.session().isEmpty());
    }

    @Test public void repeatedActivationDoesNotOpenAnotherRequestWhilePending() throws Exception {
        var release = new CountDownLatch(1);
        reply = (request, payload) -> {
            assertTrue(release.await(5, TimeUnit.SECONDS));
            return envelope(response(payload, TRANSLATION));
        };
        try {
            activate();
            await("one pending provider request", () -> requests.size() == 1);
            for (int i = 0; i < 5; i++) activate();
            idle(350);
            assertEquals(1, requests.size());
        } finally {
            release.countDown();
        }
        awaitText(TRANSLATION);
        assertEquals(1, requests.size());
    }

    @Test public void stopRevokesTheRenderedCaptionAndNativeOwnership() throws Exception {
        activate();
        awaitText(TRANSLATION);
        var old = guard;
        RebuildController.stop();
        idle(300);
        assertFalse(old.isValid());
        assertFalse(RebuildController.visible());
        assertFalse(RebuildController.ownsNativeTrack());
    }

    @Test public void lateReplyCannotPublishAfterVideoAndTargetChange() throws Exception {
        var release = new CountDownLatch(1);
        reply = (request, payload) -> {
            boolean replacement = "ja".equals(payload.getString("language"));
            if (!replacement) assertTrue(release.await(5, TimeUnit.SECONDS));
            return envelope(response(payload, replacement ? "こんにちは、世界。" : TRANSLATION));
        };
        try {
            activate();
            await("first in-flight request and waiting caption", () -> !requests.isEmpty() && guard != null);
            var old = guard;
            replaceVideo();
            target = "ja";
            activate();
            awaitText("こんにちは、世界。");
            assertFalse(old.isValid());
        } finally {
            release.countDown();
        }
        idle(500);
        assertFalse(frames.stream().anyMatch(frame -> frame.text().equals(TRANSLATION)));
        assertEquals(2, requests.size());
    }

    @Test public void clearingTranslationCacheRetranslatesTheCurrentSelection() throws Exception {
        activate();
        awaitText(TRANSLATION);
        RebuildController.clearCache(context);
        await("cache clear and a replacement caption", () -> cleared.size() == 1 && requests.size() == 2
                && frames.stream().filter(f -> f.text().equals(TRANSLATION)).count() >= 2);
        assertEquals(Boolean.TRUE, cleared.get(0));
        assertTrue(RebuildController.ownsNativeTrack());
    }
}

