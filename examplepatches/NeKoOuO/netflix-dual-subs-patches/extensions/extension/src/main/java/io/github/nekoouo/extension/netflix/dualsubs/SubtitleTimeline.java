/*
 * [INPUT]: SubtitleCue 清單與時間偏移
 * [OUTPUT]: 依播放時間查找重疊字幕
 * [POS]: 播放控制器查詢的時間索引
 * [PROTOCOL]: 变更时更新此头部，然后检查 CLAUDE.md
 */
package io.github.nekoouo.extension.netflix.dualsubs;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Immutable sorted cue timeline supporting overlapping cues via prefix max end time + binary search.
 */
public final class SubtitleTimeline {
    public static final SubtitleTimeline EMPTY = new SubtitleTimeline(Collections.<SubtitleCue>emptyList());

    private final SubtitleCue[] cues;
    private final long[] prefixMaxEnd;

    public SubtitleTimeline(List<SubtitleCue> rawCues) {
        List<SubtitleCue> filtered = new ArrayList<SubtitleCue>();
        if (rawCues != null) {
            for (int i = 0; i < rawCues.size(); i++) {
                SubtitleCue cue = rawCues.get(i);
                if (cue != null && cue.endMs > cue.startMs && cue.text != null && !cue.text.isEmpty()) {
                    filtered.add(cue);
                }
            }
        }
        Collections.sort(filtered);
        int n = filtered.size();
        this.cues = filtered.toArray(new SubtitleCue[n]);
        this.prefixMaxEnd = new long[n];
        long maxEnd = Long.MIN_VALUE;
        for (int i = 0; i < n; i++) {
            if (this.cues[i].endMs > maxEnd) {
                maxEnd = this.cues[i].endMs;
            }
            this.prefixMaxEnd[i] = maxEnd;
        }
    }

    public int size() {
        return cues.length;
    }

    public boolean isEmpty() {
        return cues.length == 0;
    }

    public SubtitleCue get(int index) {
        return cues[index];
    }

    public String getTextAt(long positionMs) {
        return getTextAt(positionMs, 0L);
    }

    /**
     * Returns all active cues at {@code positionMs + offsetMs} joined by newlines,
     * or empty string when no cue is active.
     */
    public String getTextAt(long positionMs, long offsetMs) {
        int n = cues.length;
        if (n == 0) {
            return "";
        }
        long t = positionMs + offsetMs;

        // Binary search for the last cue with startMs <= t.
        int lo = 0;
        int hi = n - 1;
        int lastStart = -1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            if (cues[mid].startMs <= t) {
                lastStart = mid;
                lo = mid + 1;
            } else {
                hi = mid - 1;
            }
        }
        if (lastStart < 0) {
            return "";
        }

        // Collect all overlapping cues walking backwards until prefixMaxEnd <= t.
        List<String> active = null;
        for (int i = lastStart; i >= 0; i--) {
            if (prefixMaxEnd[i] <= t) {
                break;
            }
            SubtitleCue cue = cues[i];
            if (t >= cue.startMs && t < cue.endMs) {
                if (active == null) {
                    active = new ArrayList<String>(2);
                }
                active.add(cue.text);
            }
        }
        if (active == null || active.isEmpty()) {
            return "";
        }
        if (active.size() == 1) {
            return active.get(0);
        }
        StringBuilder sb = new StringBuilder();
        for (int i = active.size() - 1; i >= 0; i--) {
            if (sb.length() > 0) {
                sb.append('\n');
            }
            sb.append(active.get(i));
        }
        return sb.toString();
    }
}
