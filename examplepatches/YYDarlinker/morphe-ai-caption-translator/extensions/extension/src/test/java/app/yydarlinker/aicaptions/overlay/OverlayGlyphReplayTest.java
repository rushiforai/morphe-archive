package app.yydarlinker.aicaptions.overlay;

import static org.junit.Assert.*;

import android.view.Choreographer;
import android.util.DisplayMetrics;
import app.yydarlinker.aicaptions.CaptionAuxiliaryTimeline;
import app.yydarlinker.aicaptions.CaptionDocument;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.Queue;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.*;
import org.robolectric.shadow.api.Shadow;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, shadows = OverlayGlyphReplayTest.Frames.class)
public class OverlayGlyphReplayTest {
    @Test public void watchPortraitAppliesTheSpFloorBeforeTheUserScale() {
        DisplayMetrics metrics = new DisplayMetrics();
        metrics.density = metrics.scaledDensity = 3;
        metrics.widthPixels = 1080;
        metrics.heightPixels = 2400;
        assertEquals(39.00, SubtitleStyleMetrics.officialSizePx(1080, 608, 100, metrics), .01f);
        assertEquals(53.24, SubtitleStyleMetrics.officialSizePx(2400, 1080, 100, metrics), .01f);
        assertEquals(50.20, SubtitleStyleMetrics.officialSizePx(1080, 2400, 100, metrics), .01f);
        assertEquals(19.50, SubtitleStyleMetrics.officialSizePx(1080, 608, 50, metrics), .01f);
        assertEquals(75.30, SubtitleStyleMetrics.officialSizePx(1080, 2400, 150, metrics), .01f);
        metrics.scaledDensity = 4.5f;
        assertEquals(58.50, SubtitleStyleMetrics.officialSizePx(1080, 608, 100, metrics), .01f);
    }

    @Test public void auxiliaryRawIntervalsRemainIndependentOfTheGlyphTransition() throws Exception {
        byte[] vtt = """
                WEBVTT

                00:00:01.000 --> 00:00:05.000
                Original line

                00:00:02.000 --> 00:00:03.000
                Authored
                second line
                """.getBytes(StandardCharsets.UTF_8);
        CaptionAuxiliaryTimeline timeline = CaptionDocument.parse(vtt, "text/vtt").auxiliaryTimeline();
        assertEquals("", timeline.at(999));
        assertEquals("Original line", timeline.at(1000));
        assertTrue(timeline.at(2000).contains("second line"));
        assertEquals("Original line", timeline.at(3000));
        assertEquals("", timeline.at(5000));
        CaptionOverlay.resetGlyphForTests();
        try {
            CaptionOverlay.noteGlyphTargetForTests(40);
            CaptionOverlay.noteGlyphTargetForTests(50);
            CaptionOverlay.advanceDisplayedGlyph(0);
            CaptionOverlay.setAuxiliaryTimeline(timeline, "en");
            CaptionOverlay.advanceDisplayedGlyph(90_000_000);
            assertEquals(45, CaptionOverlay.displayedGlyphPx(), .01f);
            CaptionOverlay.setAuxiliaryTimeline(null, "");
            CaptionOverlay.advanceDisplayedGlyph(180_000_000);
            assertEquals(50, CaptionOverlay.displayedGlyphPx(), .01f);
        } finally {
            CaptionOverlay.resetGlyphForTests();
            Frames.pending.clear();
        }
    }
    @Implements(Choreographer.class)
    public static class Frames {
        static final Choreographer clock = Shadow.newInstanceOf(Choreographer.class);
        static final Queue<Choreographer.FrameCallback> pending = new ArrayDeque<>();
        static int posts;

        @Implementation protected static Choreographer getInstance() {
            return clock;
        }

        @Implementation protected void postFrameCallback(Choreographer.FrameCallback callback) {
            posts++;
            pending.add(callback);
        }
    }

    @Test public void capturedOverlayAnimationPreservesPaintedSizeAndFrameRequests() throws Exception {
        String trace;
        try (InputStream in = getClass().getResourceAsStream("/glyph-transition-v1.tsv")) {
            assertNotNull(in);
            trace = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        String[] lines = trace.split("\\R");
        assertTrue(lines.length > 80);
        String previous = "";
        try {
            for (int row = 1; row < lines.length; row++) {
                String[] step = lines[row].split("\t");
                if (!previous.equals(step[0])) {
                    CaptionOverlay.resetGlyphForTests();
                    Frames.pending.clear();
                    Frames.posts = 0;
                    previous = step[0];
                }
                String needs = "-";
                switch (step[1]) {
                    case "N": CaptionOverlay.noteGlyphTargetForTests(Float.parseFloat(step[2])); break;
                    case "A": needs = Boolean.toString(CaptionOverlay.advanceDisplayedGlyph(Long.parseLong(step[2]))); break;
                    case "F":
                        Choreographer.FrameCallback frame = Frames.pending.poll();
                        if (frame != null) frame.doFrame(Long.parseLong(step[2]));
                        break;
                    case "R": CaptionOverlay.resetGlyphForTests(); break;
                    case "S": CaptionOverlay.settleDisplayedGlyphForTests(); break;
                    default: throw new AssertionError(lines[row]);
                }
                String label = "glyph replay row " + row + " " + step[0];
                assertEquals(label, step[3], Integer.toHexString(Float.floatToIntBits(CaptionOverlay.displayedGlyphPx())));
                assertEquals(label, step[4], needs);
                assertEquals(label, Integer.parseInt(step[6]), Frames.posts);
                assertEquals(label, Integer.parseInt(step[7]), Frames.pending.size());
            }
        } finally {
            CaptionOverlay.resetGlyphForTests();
            Frames.pending.clear();
        }
    }
}
