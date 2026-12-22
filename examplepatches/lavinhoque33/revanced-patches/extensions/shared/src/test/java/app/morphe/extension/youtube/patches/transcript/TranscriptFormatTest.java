/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5783
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.transcript;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.List;

import app.morphe.extension.youtube.patches.transcript.CaptionTrackRequest.Line;
import app.morphe.extension.youtube.patches.transcript.TranscriptFormat.Chapter;

public class TranscriptFormatTest {

    private static Line line(long startMs, String text) {
        return new Line(startMs, 2_000, text);
    }

    private static final List<Line> LINES = List.of(
            line(0, "Hello"),
            line(4_000, "[Music]"),
            line(65_000, "again\nand again"),
            line(3_725_000, "much later")
    );

    private static String text(List<Line> lines, List<Chapter> chapters, boolean withTimestamps) {
        return TranscriptFormat.TEXT.format(lines, chapters, withTimestamps);
    }

    @Test
    public void textLeavesOutSoundDescriptions() {
        assertEquals("Hello\nagain and again\nmuch later", text(LINES, List.of(), false));
        assertEquals("", text(List.of(line(0, "[Music] [Applause]"), line(1, "(laughs)")), List.of(), false));
        assertEquals("(laughs) okay (laughs)", text(List.of(line(0, "(laughs) okay (laughs)")), List.of(), false));
    }

    @Test
    public void textHasTimesAndChapters() {
        // Starts exactly at a line, between two lines, and after the last line.
        List<Chapter> chapters = List.of(new Chapter(0, "Intro"), new Chapter(70_000, "Last"),
                new Chapter(9_000_000, "End"));

        assertEquals("[00:00] Intro\n[00:00] Hello\n[01:05] again and again\n\n[01:10] Last\n[1:02:05] much later",
                text(LINES, chapters, true));
        assertEquals("Intro\nHello\nagain and again\n\nLast\nmuch later", text(LINES, chapters, false));
    }

    @Test
    public void srtHasNumbersAndTimes() {
        assertEquals("1\n00:00:00,000 --> 00:00:02,000\nHello\n\n"
                        + "2\n01:02:05,250 --> 01:02:07,250\na < b\nsecond row\n\n",
                TranscriptFormat.SRT.format(
                        List.of(line(0, "Hello"), line(3_725_250, "a < b\n\nsecond row")), List.of(), true));
    }

    @Test
    public void webVttEscapesTheText() {
        assertEquals("WEBVTT\n\n00:00:04.000 --> 00:00:06.000\na &lt; b &amp; c\n\n",
                TranscriptFormat.WEBVTT.format(List.of(line(4_000, "a < b & c")), List.of(), false));
    }
}
