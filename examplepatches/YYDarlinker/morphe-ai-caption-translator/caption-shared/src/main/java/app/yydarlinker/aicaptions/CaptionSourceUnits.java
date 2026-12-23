package app.yydarlinker.aicaptions;

import java.util.List;

/** Immutable source window owned by a live translation session. */
public record CaptionSourceUnits(String video, long ownerEpoch, String sourceIdentity,
        long session, int generation, String sourceLanguage, List<Unit> units) {
    public CaptionSourceUnits {
        units = List.copyOf(units);
    }

    public record Word(long startMs, int offset) {}

    public record Unit(String unitId, long startMs, long endMs, String sourceText, List<Word> words) {
        public Unit {
            words = List.copyOf(words);
        }

        public String sourceOnPage(CaptionDisplayPage page) {
            if (page == null) return "";
            int from = page.start <= startMs ? 0 : offsetAt(page.start);
            int to = page.end >= endMs ? sourceText.length() : offsetAt(page.end);
            return sourceText.substring(from, to).strip();
        }

        private int offsetAt(long time) {
            int lo = 0, hi = words.size();
            while (lo < hi) {
                int mid = (lo + hi) >>> 1;
                if (words.get(mid).startMs() < time) lo = mid + 1;
                else hi = mid;
            }
            return lo == words.size() ? sourceText.length() : words.get(lo).offset();
        }
    }
}
