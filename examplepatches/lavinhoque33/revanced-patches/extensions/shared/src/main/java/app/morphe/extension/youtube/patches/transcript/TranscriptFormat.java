/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5783
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.transcript;

import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

import app.morphe.extension.youtube.patches.transcript.CaptionTrackRequest.Line;

/**
 * Format of a copied or saved transcript.
 */
enum TranscriptFormat {
    TEXT("TXT", "txt"),
    SRT("SRT", "srt"),
    WEBVTT("WebVTT", "vtt");

    /**
     * @param startMs Start of the chapter. Chapters must be sorted by start.
     */
    record Chapter(long startMs, String title) {
    }

    /**
     * A line that is only sound descriptions, such as {@code [Music]} or {@code [Music] [Applause]},
     * and not a line that also has words, such as {@code (laughs) okay (laughs)}.
     */
    private static final Pattern SOUND_DESCRIPTION = Pattern.compile(
            "(?:\\[[^\\]]*\\]|\\([^)]*\\))(?:\\s*(?:\\[[^\\]]*\\]|\\([^)]*\\)))*");

    /**
     * An empty row ends a caption of a subtitle file.
     */
    private static final Pattern EMPTY_ROWS = Pattern.compile("\n\\s*\n");

    final String displayName;
    final String extension;

    TranscriptFormat(String displayName, String extension) {
        this.displayName = displayName;
        this.extension = extension;
    }

    /**
     * @param chapters       Chapters of the video to add to {@link #TEXT}, or empty.
     * @param withTimestamps If each line of {@link #TEXT} starts with its time.
     */
    String format(List<Line> lines, List<Chapter> chapters, boolean withTimestamps) {
        return this == TEXT
                ? formatText(lines, chapters, withTimestamps)
                : formatSubtitles(lines);
    }

    /**
     * A chapter is placed before the first line that starts at or after the chapter, after an empty row.
     */
    private static String formatText(List<Line> lines, List<Chapter> chapters, boolean withTimestamps) {
        StringBuilder builder = new StringBuilder();
        int nextChapter = 0;
        for (Line line : lines) {
            String text = line.text().replace('\n', ' ');
            if (SOUND_DESCRIPTION.matcher(text).matches()) continue;

            while (nextChapter < chapters.size() && chapters.get(nextChapter).startMs <= line.startMs()) {
                Chapter chapter = chapters.get(nextChapter++);
                if (builder.length() > 0) {
                    builder.append("\n\n");
                }
                appendText(builder, chapter.startMs, chapter.title, withTimestamps);
            }

            if (builder.length() > 0) {
                builder.append('\n');
            }
            appendText(builder, line.startMs(), text, withTimestamps);
        }
        return builder.toString();
    }

    private static void appendText(StringBuilder builder, long startMs, String text, boolean withTimestamps) {
        if (withTimestamps) {
            final long seconds = startMs / 1000;
            final long hours = seconds / 3600;
            final long minutes = seconds / 60 % 60;
            builder.append(hours > 0
                    ? String.format(Locale.ROOT, "[%d:%02d:%02d] ", hours, minutes, seconds % 60)
                    : String.format(Locale.ROOT, "[%02d:%02d] ", minutes, seconds % 60));
        }
        builder.append(text);
    }

    private String formatSubtitles(List<Line> lines) {
        final boolean isSrt = this == SRT;
        StringBuilder builder = new StringBuilder(isSrt ? "" : "WEBVTT\n\n");
        int number = 1;
        for (Line line : lines) {
            String text = EMPTY_ROWS.matcher(line.text()).replaceAll("\n");
            if (isSrt) {
                builder.append(number++).append('\n');
            } else {
                text = text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
            }
            builder.append(formatSubtitleTime(line.startMs())).append(" --> ")
                    .append(formatSubtitleTime(line.startMs() + line.durationMs())).append('\n')
                    .append(text).append("\n\n");
        }
        return builder.toString();
    }

    private String formatSubtitleTime(long timeMs) {
        return String.format(Locale.ROOT, "%02d:%02d:%02d%c%03d",
                timeMs / 3_600_000, timeMs / 60_000 % 60, timeMs / 1000 % 60,
                this == SRT ? ',' : '.', timeMs % 1000);
    }
}
