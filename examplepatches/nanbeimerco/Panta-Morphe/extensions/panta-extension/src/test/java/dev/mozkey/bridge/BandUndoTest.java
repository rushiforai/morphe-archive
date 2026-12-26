package dev.mozkey.bridge;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.Test;

/** The band's 元に戻す after a join: only the join is taken back. */
public class BandUndoTest {
    private static final String[] JOINED = {"公園で会う", "予定"}, JOINED_R = {"こうえんであう", "よてい"};

    private static List<String[]> was(String... valueReading) {
        List<String[]> out = new ArrayList<>();
        for (int i = 0; i < valueReading.length; i += 2) {
            out.add(new String[] {valueReading[i], valueReading[i + 1]});
        }
        return out;
    }

    private static String text(List<String[]> segs) {
        StringBuilder b = new StringBuilder();
        for (String[] s : segs) b.append(s[0]).append('/').append(s[1]).append(' ');
        return b.toString().trim();
    }

    @Test
    public void whatWasTypedSinceStays() {
        assertEquals("公園で/こうえんで 合う/あう 予定/よてい", text(SegmentBand.takenBack(
            JOINED, JOINED_R, 0, was("公園で", "こうえんで", "合う", "あう"))));
    }

    @Test
    public void whatWasPickedSinceStays() {
        assertEquals("狂は/きょうは 公園で/こうえんで 合う/あう", text(SegmentBand.takenBack(
            new String[] {"狂は", "公園で会う"}, new String[] {"きょうは", "こうえんであう"}, 4,
            was("公園で", "こうえんで", "合う", "あう"))));
    }

    @Test
    public void aDragOverABoundary() {
        // ここで|は|着物を dragged to ここでは|着物を and beyond: the parts the engine cut again go.
        assertEquals("ここで/ここで 履物を/はきものを 買う/かう", text(SegmentBand.takenBack(
            new String[] {"ここでは", "きもの", "を", "買う"}, new String[] {"ここでは", "きもの", "を", "かう"}, 0,
            was("ここで", "ここで", "履物を", "はきものを"))));
    }

    @Test
    public void nothingToTakeBack() {
        List<String[]> was = was("公園で", "こうえんで", "合う", "あう");
        // The joined part has gone on: あう became あうよ.
        assertNull(SegmentBand.takenBack(new String[] {"公園で会うよ"}, new String[] {"こうえんであうよ"}, 0, was));
        // Another boundary where it began.
        assertNull(SegmentBand.takenBack(new String[] {"今日公園で会う"}, new String[] {"きょうこうえんであう"}, 3, was));
        // Deleted since.
        assertNull(SegmentBand.takenBack(new String[] {"公園で"}, new String[] {"こうえんで"}, 0, was));
        assertNull(SegmentBand.takenBack(new String[0], new String[0], 0, was));
    }

    @Test
    public void theReadingStaysTheSame() {
        List<String[]> r = SegmentBand.takenBack(JOINED, JOINED_R, 0, was("公園で", "こうえんで", "合う", "あう"));
        StringBuilder b = new StringBuilder();
        for (String[] s : r) b.append(s[1]);
        assertEquals(String.join("", JOINED_R), b.toString());
        assertArrayEquals(new String[] {"公園で会う", "予定"}, JOINED);
        assertEquals(3, r.size());
        assertEquals(2, Arrays.asList(JOINED).size());
    }
}
