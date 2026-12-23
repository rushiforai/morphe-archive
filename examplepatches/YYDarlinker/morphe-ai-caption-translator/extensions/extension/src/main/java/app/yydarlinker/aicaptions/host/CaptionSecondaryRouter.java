package app.yydarlinker.aicaptions.host;

import app.yydarlinker.aicaptions.SourceSelection;

import java.util.List;
import java.util.Locale;

import static app.yydarlinker.aicaptions.SourceSelection.sameWritingLanguage;

final class CaptionSecondaryRouter {
    enum Mode {
        A_SOURCE("A", "source"), A_TRACK("A", "original_track"),
        C_TRACK("C", "authored_track"), ONLINE("B", "online"),
        WAIT("WAIT", "waiting"), UNAVAILABLE("UNAVAILABLE", "unavailable");

        final String path, label;

        Mode(String path, String label) {
            this.path = path;
            this.label = label;
        }
    }

    record Choice(String language, Mode mode, String sourceLanguage, String trackId) {}
    record Decision(Choice choice, SourceSelection track, String fallback) {}

    static Decision decide(String language, String source, String original, boolean units,
            boolean complete, List<SourceSelection> tracks, Choice failed) {
        if (sameWritingLanguage(source, language))
            return new Decision(new Choice(language, units ? Mode.A_SOURCE : Mode.WAIT, source, ""), null, "");

        boolean originalTarget = sameWritingLanguage(original, language);
        SourceSelection best = null;
        int score = -1;
        if (complete) {
            for (var track : tracks) {
                boolean manual = track.kind == SourceSelection.Kind.MANUAL;
                if (!manual && !(originalTarget && track.kind == SourceSelection.Kind.ASR)) continue;
                if (!sameWritingLanguage(track.language, language)) continue;
                int rank = (manual ? 3 : 0) + specificity(track.language, language);
                if (rank > score) {
                    best = track;
                    score = rank;
                }
            }
        }
        String fallback = "";
        if (best != null) {
            var choice = new Choice(language, originalTarget ? Mode.A_TRACK : Mode.C_TRACK,
                    source, best.trackId);
            if (failed == null || choice.mode() != failed.mode()
                    || !choice.language().equals(failed.language()) || !choice.trackId().equals(failed.trackId()))
                return new Decision(choice, best, "");
            if (!originalTarget)
                return new Decision(new Choice(language, Mode.UNAVAILABLE, source, best.trackId),
                        best, "TRACK_LOAD_FAILED");
            fallback = "TRACK_LOAD_FAILED";
        } else if (complete && originalTarget) {
            fallback = "ORIGINAL_TRACK_UNAVAILABLE";
        }
        if (complete && !originalTarget && best == null && units && !source.isBlank())
            return new Decision(new Choice(language, Mode.ONLINE, source, ""), null, "");
        Mode mode = complete ? Mode.UNAVAILABLE : Mode.WAIT;
        return new Decision(new Choice(language, mode, source, ""), null, fallback);
    }

    private static int specificity(String offered, String wanted) {
        if (offered.equalsIgnoreCase(wanted)) return 2;
        String region = Locale.forLanguageTag(wanted).getCountry();
        return !region.isEmpty() && region.equals(Locale.forLanguageTag(offered).getCountry()) ? 1 : 0;
    }

    private CaptionSecondaryRouter() {}
}
