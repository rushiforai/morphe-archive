package app.yydarlinker.aicaptions;

import static org.junit.Assert.*;

import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class AuxiliaryPaginationTest {
    private static final String SOURCE = "The train leaves after breakfast, and it crosses the river. "
            + "Then we stop in a village to rest before continuing the journey. "
            + "The final stop is on the other side of the mountain.";
    private static final String GERMAN = "Der Zug fährt nach dem Frühstück ab und überquert den Fluss. "
            + "Im nächsten Dorf machen wir eine kurze Pause. "
            + "Die letzte Haltestelle liegt auf der anderen Seite des Berges.";

    @Test public void originalUnitPreservesEveryWordAndPagesOverItsOwnWindow() {
        var unit = new CaptionSourceUnits.Unit("0:0-33", 1000, 13000, SOURCE, List.of(
                new CaptionSourceUnits.Word(1000, 0),
                new CaptionSourceUnits.Word(5000, SOURCE.indexOf("Then")),
                new CaptionSourceUnits.Word(9000, SOURCE.indexOf("The final"))));
        var cue = new CaptionAuxiliaryCue(unit.unitId(), unit.startMs(), unit.endMs(), SOURCE, false, unit);
        assertPages(cue, "en", 275);
    }

    @Test public void thirdLanguageHasItsOwnPagesWithinTheSameTwelveSecondUnit() {
        assertPages(new CaptionAuxiliaryCue("0:0-33", 1000, 13000, GERMAN, false, null), "de", 265);
    }

    @Test public void uploadedCuePaginatesWithoutJoiningAcrossTheAuthorsPause() throws Exception {
        byte[] bytes = ("WEBVTT\n\n00:00:01.000 --> 00:00:13.000\n" + SOURCE
                + "\n\n00:00:16.000 --> 00:00:18.000\n<v Other>Another speaker.\n").getBytes(StandardCharsets.UTF_8);
        var parsed = CaptionDocument.parse(bytes, "text/vtt");
        var cues = TranslationPresentation.authoredCues(bytes, parsed,
                "https://www.youtube.com/api/timedtext?v=abcdefghijk&lang=en", "en");
        assertEquals(2, cues.size());
        assertPages(cues.get(0), "en", 275);
        assertEquals(13000, cues.get(0).end());
        assertEquals(16000, cues.get(1).start());
        assertTrue(cues.get(1).text().contains("Another speaker."));
    }

    private static void assertPages(CaptionAuxiliaryCue cue, String language, int width) {
        var spec = new CaptionRenderSpec(language, CaptionLanguageProfile.fromCode(language), false);
        if (cue.authored()) spec = spec.withAuthored();
        var budget = new CaptionPresentationBudget(width, 32, 32, spec);
        var pages = TranslationPresentation.pages(cue.text(), cue.start(), cue.end(), budget, spec, cue.timeline());
        assertTrue(pages.size() > 1);
        long previous = cue.start();
        int offset = 0;
        var restored = new StringBuilder();
        for (var page : pages) {
            assertEquals(previous, page.start);
            assertTrue(page.end > page.start);
            assertFalse(page.text.isBlank());
            assertNotNull(page.linePlan);
            assertEquals(offset, page.linePlan.fromUtf16);
            offset = page.linePlan.toUtf16;
            restored.append(cue.text(), page.linePlan.fromUtf16, offset);
            assertTrue(spec.fits(page.text, spec.layout(page.text, 32, width), width, 2));
            previous = page.end;
        }
        assertEquals(cue.end(), previous);
        assertEquals(cue.text(), restored.toString());
    }
}
