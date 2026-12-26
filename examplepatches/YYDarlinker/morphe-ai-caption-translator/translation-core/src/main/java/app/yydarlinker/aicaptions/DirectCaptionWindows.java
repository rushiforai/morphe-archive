package app.yydarlinker.aicaptions;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;
import java.util.TreeSet;

import app.yydarlinker.aicaptions.RebuildPresentationSelection.SourceWindow;

/** Built on source IO. Primary selection and the bounded auxiliary feed share these intervals. */
final class DirectCaptionWindows {
    private final List<SourceWindow> windows;

    static DirectCaptionWindows build(TranslationSourceAccess.Source raw, RebuildSource source,
            CaptionLanguageContext language, boolean machineMade) {
        if (!machineMade) return new DirectCaptionWindows(raw.document.cues());
        var cues = new ArrayList<CaptionDocument.Cue>();
        for (var page : SourceReadingWindows.build(source, language.renderSpec, language))
            cues.add(new CaptionDocument.Cue(page.start, page.end, source.text(page.from, page.to)));
        return new DirectCaptionWindows(cues);
    }

    DirectCaptionWindows(List<CaptionDocument.Cue> input) {
        // Later starts win, with document order breaking ties. Resume an outer cue after a
        // nested one expires. Do not publish text hidden by an overlapping primary.
        var cues = new ArrayList<>(input);
        cues.sort(Comparator.comparingLong(cue -> cue.startMs));
        var edges = new TreeSet<Long>();
        for (var cue : cues) {
            edges.add(cue.startMs);
            edges.add(cue.endMs);
        }
        var active = new PriorityQueue<Integer>(Comparator.reverseOrder());
        var segments = new ArrayList<SourceWindow>();
        int next = 0, previous = -1;
        long start = 0;
        for (long at : edges) {
            while (next < cues.size() && cues.get(next).startMs <= at) active.add(next++);
            while (!active.isEmpty() && cues.get(active.peek()).endMs <= at) active.remove();
            int index = active.isEmpty() ? -1 : active.peek();
            if (previous == index) continue;
            if (previous >= 0) {
                String text = cues.get(previous).text.replace("\u200B", "")
                        .replace("\u2060", "").replace("\uFEFF", "").strip();
                long following = index >= 0 ? at : next < cues.size() ? cues.get(next).startMs : -1;
                if (!text.isEmpty()) segments.add(SourceWindow.of(start, at, text, following));
            }
            previous = index;
            start = at;
        }
        windows = List.copyOf(segments);
    }

    private int firstUnexpired(long at) {
        int lo = 0, hi = windows.size();
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (windows.get(mid).displayEnd() <= at) lo = mid + 1;
            else hi = mid;
        }
        return lo;
    }

    SourceWindow at(long time) {
        int i = firstUnexpired(time);
        return i < windows.size() && windows.get(i).start() <= time ? windows.get(i) : null;
    }

    List<CaptionSourceUnits.Unit> companions(long time) {
        var result = new ArrayList<CaptionSourceUnits.Unit>(3);
        for (int i = firstUnexpired(time); i < windows.size() && result.size() < 3; i++) {
            var cue = windows.get(i);
            if (cue.start() > time + 8000) break;
            result.add(new CaptionSourceUnits.Unit("direct-" + i, cue.start(), cue.displayEnd(),
                    cue.text(), List.of()));
        }
        return result;
    }
}
