package app.yydarlinker.aicaptions;

import java.util.ArrayList;

/** An auxiliary Unit or authored cue before measuring it in the secondary row. */
public record CaptionAuxiliaryCue(String id, long start, long end, String text,
        boolean authored, CaptionSourceUnits.Unit source) {
    public CaptionEventTimeline timeline() {
        if (source == null || source.words().size() < 2) return null;
        var offsets = new ArrayList<Integer>();
        var times = new ArrayList<Long>();
        offsets.add(0);
        times.add(start);
        for (var word : source.words()) {
            if (word.offset() > offsets.get(offsets.size() - 1) && word.offset() < text.length()
                    && word.startMs() > times.get(times.size() - 1) && word.startMs() < end) {
                offsets.add(word.offset());
                times.add(word.startMs());
            }
        }
        offsets.add(text.length());
        times.add(end);
        return new CaptionEventTimeline(offsets.stream().mapToInt(Integer::intValue).toArray(),
                times.subList(0, times.size() - 1).stream().mapToLong(Long::longValue).toArray(),
                times.subList(1, times.size()).stream().mapToLong(Long::longValue).toArray(), null);
    }
}
