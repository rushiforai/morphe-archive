package me.toidicakhia.extension.locket.friends;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import me.toidicakhia.extension.locket.privacy.LocketPrivateUpload;
import org.junit.jupiter.api.Test;

class LocketPinsTest {
    public static final class Row {
        public final String a;

        Row(String id) {
            a = id;
        }
    }

    /** Same shape as Locket's obfuscated states: fields named in constructor order. */
    public static final class State {
        public final List<?> a;
        public final boolean b;
        public final String A;

        public State(List<?> list, boolean flag, String text) {
            a = list;
            b = flag;
            A = text;
        }

        public State(String text) {
            this(null, false, text);
        }
    }

    private static List<Row> rows(String... ids) {
        return Arrays.stream(ids).map(Row::new).collect(Collectors.toList());
    }

    private static String ids(List<?> rows) {
        return rows.stream().map(LocketPins::idOf).collect(Collectors.joining(","));
    }

    @Test
    void pinnedRowsComeFirstInPinOrderAndOthersKeepTheirs() {
        assertEquals("d,b,a,c", ids(LocketPins.sort(rows("a", "b", "c", "d"), Arrays.asList("d", "gone", "b"))));
    }

    @Test
    void noPinsReturnsTheSameList() {
        List<Row> stock = rows("a", "b");
        assertSame(stock, LocketPins.sort(stock, Collections.emptyList()));
    }

    @Test
    void unpinningRestoresTheStockOrder() {
        List<?> sorted = LocketPins.sort(rows("a", "b", "c"), Collections.singletonList("c"));
        assertEquals("c,a,b", ids(sorted));
        assertEquals("a,b,c", ids(LocketPins.sort(sorted, Collections.emptyList())));
        assertEquals("b,a,c", ids(LocketPins.sort(sorted, Collections.singletonList("b"))));
    }

    @Test
    void onlyMeTileStaysAheadOfPins() {
        assertEquals(LocketPrivateUpload.ONLY_ME + ",b,a",
                ids(LocketPins.sort(rows(LocketPrivateUpload.ONLY_ME, "a", "b"), Collections.singletonList("b"))));
    }

    @Test
    void parseIgnoresBlanksAndDuplicates() {
        assertEquals("a,b", String.join(",", LocketPins.parse(" a,,b,a ")));
        assertEquals(0, LocketPins.parse(null).size());
    }

    @Test
    void copyKeepsEveryFieldInConstructorOrder() throws Exception {
        State state = new State(rows("a"), true, "text");
        State copy = (State) LocketPins.copyOf(state);
        assertNotSame(state, copy);
        assertSame(state.a, copy.a);
        assertEquals(true, copy.b);
        assertEquals("text", copy.A);
    }

    @Test
    void rowLineUsesUsernameAndUid() {
        assertEquals("dinokhoa - UID:abcxyz", LocketFriendRows.format("dinokhoa", "abcxyz"));
        assertEquals("UID:abcxyz", LocketFriendRows.format("", "abcxyz"));
    }
}
