package app.yydarlinker.aicaptions.host;

import app.yydarlinker.aicaptions.SourceSelection;
import app.yydarlinker.aicaptions.SourceSelection.Kind;

import java.util.List;

import org.junit.Test;

import static app.yydarlinker.aicaptions.host.CaptionSecondaryRouter.*;
import static app.yydarlinker.aicaptions.host.CaptionSecondaryRouter.Mode.*;
import static org.junit.Assert.*;

public class CaptionSecondaryRouterTest {
    private static SourceSelection track(String language, Kind kind) {
        return new SourceSelection("video", kind + language, language, "fixture", kind, true, 1, "");
    }

    private static final SourceSelection EN = track("en", Kind.ASR);
    private static final SourceSelection ZH = track("zh-HK", Kind.MANUAL);
    private static final SourceSelection DE = track("de", Kind.MANUAL);

    private static Decision ready(String target, SourceSelection... tracks) {
        return decide(target, "en", "zh-Hant", true, true, List.of(tracks), null);
    }

    @Test public void b01To05And14RequireAnExecutableSource() {
        for (var d : List.of(ready("zh-Hant", EN), ready("zh-Hant"))) {
            assertEquals(UNAVAILABLE, d.choice().mode());
            assertEquals("ORIGINAL_TRACK_UNAVAILABLE", d.fallback());
        }
        var original = ready("zh-Hant", track("zh-Hant", Kind.ASR), ZH);
        assertEquals(A_TRACK, original.choice().mode());
        assertSame(ZH, original.track());
        assertEquals(A_SOURCE, decide("zh-Hant", "zh-Hant", "en", true,
                false, List.of(), null).choice().mode());
        assertEquals(C_TRACK, ready("de", DE).choice().mode());
        assertEquals(ONLINE, ready("de", track("de", Kind.ASR)).choice().mode());
    }

    @Test public void b06To08CatalogAndSourceMayArriveInEitherOrder() {
        var tracks = List.of(DE);
        var pending = decide("de", "en", "de", true, false, tracks, null);
        assertEquals(WAIT, pending.choice().mode());
        assertEquals(A_TRACK, decide("de", "en", "de", true, true, tracks, null).choice().mode());
        var early = decide("de", "", "de", false, true, tracks, null);
        assertEquals(A_TRACK, early.choice().mode());
        assertEquals(A_SOURCE, decide("de", "de", "de", true, true, tracks, null).choice().mode());
        var guessed = decide("de", "de", "de", false, false, tracks, null);
        assertEquals(WAIT, guessed.choice().mode());
        assertNotEquals(guessed.choice(), pending.choice());
        assertNotEquals(pending.choice(), decide("de", "en", "de", true, true,
                List.of(), null).choice());
    }

    @Test public void b09To11ScriptAndRegion() {
        for (String hant : List.of("zh-Hant", "zh-TW", "zh-HK", "zh-MO")) {
            assertTrue(SourceSelection.sameWritingLanguage(hant, "zh-HK"));
            assertSame(ZH, ready(hant, ZH).track());
            for (String other : List.of("zh", "zh-CN", "zh-SG", "zh-Hans"))
                assertFalse(SourceSelection.sameWritingLanguage(hant, other));
        }
        assertFalse(SourceSelection.sameWritingLanguage("zh", "zh-Hans"));
        var gb = track("en-GB", Kind.MANUAL);
        var us = track("en-US", Kind.MANUAL);
        assertTrue(SourceSelection.sameWritingLanguage("en-US", "en-GB"));
        assertSame(gb, decide("en-US", "fr", "", true, true, List.of(gb), null).track());
        assertSame(us, decide("en-US", "fr", "", true, true, List.of(gb, us), null).track());
    }

    @Test public void failedTracksStayFailedWhenSourceBecomesKnown() {
        var tracks = List.of(DE);
        for (String original : List.of("de", "en")) {
            var failed = decide("de", "", original, false, true, tracks, null).choice();
            assertEquals(original.equals("de") ? A_TRACK : C_TRACK, failed.mode());
            var retry = decide("de", "en", original, true, true, tracks, failed);
            assertEquals(UNAVAILABLE, retry.choice().mode());
            assertEquals("TRACK_LOAD_FAILED", retry.fallback());
        }
    }

    @Test public void b12And13FailedTracksAndExhaustiveSourceInvariant() {
        var flags = List.of(false, true);
        for (boolean units : flags) for (boolean complete : flags)
            for (String target : List.of("en", "de", "zh-Hant", "it"))
                for (String original : List.of("", "en", "de", "zh-TW"))
                    for (var tracks : List.of(List.of(EN), List.of(DE, ZH, EN))) {
                        String source = "en";
                        boolean same = SourceSelection.sameWritingLanguage(source, target);
                        var first = decide(target, source, original, units, complete, tracks, null);
                        var retry = decide(target, source, original, units, complete, tracks, first.choice());
                        if (first.choice().mode() == C_TRACK) assertEquals(UNAVAILABLE, retry.choice().mode());
                        if (first.choice().mode() == A_TRACK)
                            assertEquals(UNAVAILABLE, retry.choice().mode());
                        for (var d : List.of(first, retry)) {
                            if (same) assertEquals(units ? A_SOURCE : WAIT, d.choice().mode());
                            switch (d.choice().mode()) {
                                case A_SOURCE -> assertTrue(units && same);
                                case A_TRACK, C_TRACK -> {
                                    assertTrue(complete && tracks.contains(d.track()));
                                    assertTrue(SourceSelection.sameWritingLanguage(target, d.track().language));
                                    if (d.choice().mode() == C_TRACK) assertEquals(Kind.MANUAL, d.track().kind);
                                }
                                case ONLINE -> {
                                    assertTrue(complete && units && !same);
                                    assertFalse(SourceSelection.sameWritingLanguage(original, target));
                                    assertNull(d.track());
                                    assertFalse(tracks.stream().anyMatch(track -> track.kind == Kind.MANUAL
                                            && SourceSelection.sameWritingLanguage(target, track.language)));
                                }
                                case WAIT -> assertTrue(!complete || same && !units);
                                case UNAVAILABLE -> assertTrue(complete && !same);
                            }
                        }
                    }
    }
}
