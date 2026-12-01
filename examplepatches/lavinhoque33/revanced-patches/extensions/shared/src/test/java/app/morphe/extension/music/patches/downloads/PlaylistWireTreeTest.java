/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-01.
 */
package app.morphe.extension.music.patches.downloads;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class PlaylistWireTreeTest {
    private static final int SHELF = 175_617_300;
    private static final int ROW = 161_429_595;

    @Test public void listsPathsWireTypesLengthsAndShortText() {
        byte[] row = new ProtoWriter().int32(2, 5).toByteArray();
        byte[] rows = new ProtoWriter().message(ROW, row).toByteArray();
        byte[] shelf = new ProtoWriter().string(1, "RDTMAKtest").message(3, rows).toByteArray();
        byte[] continuation = new ProtoWriter().message(SHELF, shelf).toByteArray();
        byte[] answer = new ProtoWriter().message(10, continuation).toByteArray();

        assertEquals(List.of(
                "(" + answer.length + " bytes)",
                "10 LEN " + continuation.length,
                "10." + SHELF + " LEN " + shelf.length,
                "10." + SHELF + ".1 LEN 10 \"RDTMAKtest\"",
                "10." + SHELF + ".3 LEN " + rows.length,
                "10." + SHELF + ".3." + ROW + " LEN " + row.length,
                "10." + SHELF + ".3." + ROW + ".2 VARINT 5"),
                PlaylistWireTree.lines(answer));
    }

    @Test public void showsNumbersNegativeVarintsAndFixedWidthFields() {
        byte[] answer = new ProtoWriter().int64(1, -1).fixed32(2, 7).fixed64(3, 9).int32(4, 300).toByteArray();

        assertEquals(List.of(
                "(" + answer.length + " bytes)", "1 VARINT -1", "2 I32", "3 I64", "4 VARINT 300"),
                PlaylistWireTree.lines(answer));
    }

    @Test public void showsOnlyTheLengthOfLongTextAndEscapesWhatIsNotPlainAscii() {
        String sixty = "a".repeat(PlaylistWireTree.MAX_TEXT);
        String sixtyOne = "b".repeat(PlaylistWireTree.MAX_TEXT + 1);
        String accented = "caf\u00e9 \"x\"";
        byte[] answer = new ProtoWriter().string(1, sixty).string(2, sixtyOne).string(3, accented).toByteArray();

        List<String> lines = PlaylistWireTree.lines(answer);

        assertEquals("1 LEN 60 \"" + sixty + "\"", lines.get(1));
        assertEquals("2 LEN 61 text", lines.get(2));
        int accentedBytes = accented.getBytes(StandardCharsets.UTF_8).length;
        assertEquals("3 LEN " + accentedBytes + " \"caf\\u00e9 \\u0022x\\u0022\"", lines.get(3));
    }

    @Test public void showsAnEmptyFieldAndBytesThatAreNeitherTextNorAMessage() {
        byte[] binary = {(byte) 0xff, (byte) 0xfe, 0x01};
        byte[] answer = new ProtoWriter().message(1, new byte[0]).message(2, binary).toByteArray();

        assertEquals(List.of("(" + answer.length + " bytes)", "1 LEN 0", "2 LEN 3 bytes"),
                PlaylistWireTree.lines(answer));
    }

    @Test public void expandsOnlyTheFirstOccurrencesOfARepeatedFieldAndCountsTheRest() {
        byte[] row = new ProtoWriter().int32(2, 1).toByteArray();
        ProtoWriter writer = new ProtoWriter();
        for (int i = 0; i < 5; i++) writer.message(3, row);
        byte[] answer = writer.int32(9, 1).toByteArray();

        assertEquals(List.of(
                "(" + answer.length + " bytes)",
                "3 LEN " + row.length, "3.2 VARINT 1", "3 LEN " + row.length, "3.2 VARINT 1",
                "9 VARINT 1",
                "3 x5 (first " + PlaylistWireTree.MAX_REPEATS + " shown)"),
                PlaylistWireTree.lines(answer));
    }

    @Test public void saysSoWhenTheAnswerIsNotAMessage() {
        byte[] answer = {(byte) 0xff};

        assertEquals(List.of("(1 bytes, not a protobuf message)"), PlaylistWireTree.lines(answer));
    }

    @Test public void stopsAtTheLineLimitAndSaysSo() {
        ProtoWriter writer = new ProtoWriter();
        for (int number = 1; number <= PlaylistWireTree.MAX_LINES + 500; number++) writer.int32(number, 1);

        List<String> lines = PlaylistWireTree.lines(writer.toByteArray());

        assertEquals(PlaylistWireTree.MAX_LINES + 1, lines.size());
        assertEquals("... cut at " + PlaylistWireTree.MAX_LINES + " lines", lines.get(lines.size() - 1));
    }

    @Test public void showsMessagesNestedBeyondTheDepthLimitAsBytes() {
        byte[] nested = new ProtoWriter().int32(1, 1).toByteArray();
        for (int level = 0; level < PlaylistWireTree.MAX_DEPTH + 6; level++) {
            nested = new ProtoWriter().message(1, nested).toByteArray();
        }

        List<String> lines = PlaylistWireTree.lines(nested);

        assertTrue(lines.get(lines.size() - 1), lines.get(lines.size() - 1).endsWith(" bytes"));
        assertEquals(PlaylistWireTree.MAX_DEPTH + 2, lines.size());
    }

    @Test public void joinsLinesIntoEntriesWithinTheLimitWithoutSplittingALine() {
        List<String> lines = new ArrayList<>();
        for (int i = 0; i < 40; i++) lines.add("line " + i + " " + "x".repeat(20));

        List<String> chunks = PlaylistWireTree.chunks(lines, 100);

        assertTrue(chunks.size() > 1);
        for (String chunk : chunks) assertTrue(chunk, chunk.length() <= 100);
        assertEquals(lines, List.of(String.join("\n", chunks).split("\n")));
    }

    @Test public void cutsALineThatIsLongerThanAnEntry() {
        List<String> chunks = PlaylistWireTree.chunks(List.of("a".repeat(250), "b"), 100);

        assertEquals(List.of("a".repeat(100), "a".repeat(100), "a".repeat(50) + "\nb"), chunks);
    }

    @Test public void givesNoEntriesForNoLines() {
        assertEquals(List.of(), PlaylistWireTree.chunks(List.of(), 100));
    }
}
