/*
 * [INPUT]: 起訖毫秒與文字
 * [OUTPUT]: 可依時間排序的字幕片段
 * [POS]: 解析器與時間軸的交換資料
 * [PROTOCOL]: 变更时更新此头部，然后检查 CLAUDE.md
 */
package io.github.nekoouo.extension.netflix.dualsubs;

/**
 * Immutable subtitle cue spanning [startMs, endMs).
 */
public final class SubtitleCue implements Comparable<SubtitleCue> {
    public final long startMs;
    public final long endMs;
    public final String text;

    public SubtitleCue(long startMs, long endMs, String text) {
        this.startMs = startMs;
        this.endMs = endMs;
        this.text = text == null ? "" : text;
    }

    @Override
    public int compareTo(SubtitleCue other) {
        int cmp = Long.compare(this.startMs, other.startMs);
        if (cmp != 0) {
            return cmp;
        }
        return Long.compare(this.endMs, other.endMs);
    }

    @Override
    public String toString() {
        return "[" + startMs + ".." + endMs + "] " + text;
    }
}
