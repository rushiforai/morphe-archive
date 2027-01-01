package app.voidhack.extension.applemusic.smartplaylist;

import org.junit.Test;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;

import app.voidhack.extension.applemusic.smartplaylist.SmartRules.Field;
import app.voidhack.extension.applemusic.smartplaylist.SmartRules.Limit;
import app.voidhack.extension.applemusic.smartplaylist.SmartRules.Node;
import app.voidhack.extension.applemusic.smartplaylist.SmartRules.Op;
import app.voidhack.extension.applemusic.smartplaylist.SmartRules.Order;
import app.voidhack.extension.applemusic.smartplaylist.SmartRules.Unit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertThrows;

public class SmartRulesTest implements SmartRules.Metadata {
    private final List<String> tracks = List.of("a", "b", "c", "d", "e");
    private final Map<Field, Map<String, ?>> fields = new HashMap<>();
    private final Map<Long, Set<String>> playlists = Map.of(-5L, Set.of("a", "b"), 6L, Set.of("b", "d"));
    private final Map<String, Long> sizes = new HashMap<>();
    private long now;

    @Override public Object value(String key, Field field) {
        return fields.getOrDefault(field, Map.of()).get(key);
    }

    @Override public long bytes(String key) {
        return sizes.getOrDefault(key, -1L);
    }

    private List<String> select(Node node, Limit limit) {
        return SmartRules.select(node, limit, tracks, playlists, this, now, 123);
    }

    private List<String> match(Field field, Op op, String value) {
        return select(new Node(field, op, value, ""), null);
    }

    @Test public void nestedAnyAndAllRetainCandidateOrderAndDoNotMutateGroups() {
        fields.put(Field.FAVORITE, Map.of("c", true, "d", true, "e", false));
        List<Node> children = new ArrayList<>(List.of(
                new Node(Field.PLAYLIST, Op.IS, "-5", null),
                new Node(Field.FAVORITE, Op.IS, "true", null)));
        Node any = new Node(false, children);
        children.clear();
        assertThrows(UnsupportedOperationException.class, () -> any.children.clear());
        Node all = new Node(true, List.of(any, new Node(Field.PLAYLIST, Op.IS_NOT, "6", "")));
        assertEquals(List.of("a", "c"), select(all, null));
        assertEquals(List.of("e"), match(Field.FAVORITE, Op.IS_NOT, "true"));
        assertEquals(Set.of(Field.FAVORITE, Field.PLAYS, Field.DURATION),
                SmartRules.requiredFields(all, new Limit(10, Unit.MINUTES, Order.MOST_PLAYED)));
        assertEquals(Set.of(), SmartRules.requiredFields(null, null));
    }

    @Test public void missingPlaylistFailsEvenInAShortCircuitedBranchOrEmptyLibrary() {
        Node missing = new Node(Field.PLAYLIST, Op.IS_NOT, "77", "");
        Node any = new Node(false, List.of(new Node(Field.TITLE, Op.EMPTY, "", ""), missing));
        assertThrows(IllegalArgumentException.class, () -> select(any, null));
        assertThrows(IllegalArgumentException.class,
                () -> SmartRules.select(missing, null, List.of(), null, null, 0, 0));
        assertEquals(tracks, SmartRules.select(missing, null, tracks, Map.of(77L, Set.of()), null, 0, 0));
    }

    @Test public void normalizedTextAndNegationsDistinguishBlankAndUnknownValues() {
        fields.put(Field.TITLE, Map.of("a", "  ＡＢＣ CAFE\u0301", "b", "abc", "c", "　", "d", "Jazz"));
        assertEquals(List.of("a"), match(Field.TITLE, Op.IS, "abc café"));
        assertEquals(List.of("a", "b"), match(Field.TITLE, Op.STARTS, "aB"));
        assertEquals(List.of("a"), match(Field.TITLE, Op.ENDS, "É"));
        assertEquals(List.of("a", "b"), match(Field.TITLE, Op.CONTAINS, "Ｂ"));
        assertEquals(List.of("d"), match(Field.TITLE, Op.NOT_CONTAINS, "bc"));
        assertEquals(List.of("a", "d"), match(Field.TITLE, Op.IS_NOT, "abc"));
        assertEquals(List.of("c", "e"), match(Field.TITLE, Op.EMPTY, null));
        assertEquals(List.of("a", "b", "d"), match(Field.TITLE, Op.NOT_EMPTY, ""));
    }

    @Test public void numberRangesIncludeBothEndpointsAndDistinguishZeroFromUnknown() {
        fields.put(Field.PLAYS, Map.of("a", 0L, "b", 3L, "c", Long.MAX_VALUE, "d", -1L));
        assertEquals(List.of("a", "b"), select(new Node(Field.PLAYS, Op.BETWEEN, "0", "3"), null));
        assertEquals(List.of("a"), match(Field.PLAYS, Op.LESS, "3"));
        assertEquals(List.of("c"), match(Field.PLAYS, Op.GREATER, "3"));
        assertEquals(List.of("b", "c"), match(Field.PLAYS, Op.IS_NOT, "0"));
        assertEquals(List.of("d", "e"), match(Field.PLAYS, Op.EMPTY, ""));
        fields.put(Field.DURATION, Map.of("b", 180L, "d", "180"));
        assertEquals(List.of("b"), match(Field.DURATION, Op.IS, "180"));
    }

    @Test public void datesUseLocalDaysAcrossDaylightSavingAndExcludeFutureDaysFromLastN() {
        TimeZone original = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("America/Los_Angeles"));
            now = midnight("2024-03-11") + 1000;
            fields.put(Field.ADDED, Map.of("a", midnight("2024-03-10") - 1, "b", midnight("2024-03-10"),
                    "c", midnight("2024-03-11") - 1, "d", now, "e", midnight("2024-03-12")));
            assertEquals(List.of("b", "c"), match(Field.ADDED, Op.IS, "2024-03-10"));
            assertEquals(List.of("a"), match(Field.ADDED, Op.BEFORE, "2024-03-10"));
            assertEquals(List.of("d", "e"), match(Field.ADDED, Op.AFTER, "2024-03-10"));
            assertEquals(List.of("b", "c", "d"),
                    select(new Node(Field.ADDED, Op.BETWEEN, "2024-03-10", "2024-03-11"), null));
            assertEquals(List.of("b", "c", "d"), select(new Node(Field.ADDED, Op.IN_LAST, "2", "DAYS"), null));
            assertEquals(List.of("a", "e"), select(new Node(Field.ADDED, Op.NOT_IN_LAST, "2", "DAYS"), null));
        } finally {
            TimeZone.setDefault(original);
        }
    }

    @Test public void calendarIntervalsUseMonthsAndYearsAndReevaluateAtSelectionTime() {
        fields.put(Field.PLAYED, Map.of("a", midnight("2023-02-28"), "b", midnight("2023-03-01"),
                "c", midnight("2024-01-30"), "d", midnight("2024-02-29")));
        now = midnight("2024-02-29");
        Node month = new Node(Field.PLAYED, Op.IN_LAST, "1", "MONTHS");
        assertEquals(List.of("c", "d"), select(month, null));
        assertEquals(List.of("b", "c", "d"), select(new Node(Field.PLAYED, Op.IN_LAST, "1", "YEARS"), null));
        assertEquals(List.of("d"), select(new Node(Field.PLAYED, Op.IN_LAST, "1", "WEEKS"), null));
        assertEquals(List.of("a", "b", "c"), select(new Node(Field.PLAYED, Op.NOT_IN_LAST, "1", "WEEKS"), null));
        now = midnight("2024-03-31");
        assertEquals(List.of(), select(month, null));
    }

    @Test public void extremeDatesAndIntervalsDoNotOverflowIntoTheCurrentYear() {
        now = midnight("2024-03-31");
        fields.put(Field.PLAYED, Map.of("a", Long.MAX_VALUE, "b", Long.MIN_VALUE, "c", now));
        assertEquals(List.of("a"), match(Field.PLAYED, Op.AFTER, "9999-12-31"));
        assertEquals(List.of("b"), match(Field.PLAYED, Op.BEFORE, "0001-01-01"));
        fields.put(Field.PLAYED, Map.of("a", Long.MAX_VALUE, "b", 0L, "c", now));
        assertEquals(List.of("b", "c"), select(new Node(Field.PLAYED, Op.IN_LAST, "2147483647", "YEARS"), null));
    }

    private static long midnight(String iso) {
        return LocalDate.parse(iso).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }

    @Test public void limitsSortAfterFilteringWithStableTiesAndUnknownValuesLast() {
        assertEquals(tracks, select(null, null));
        assertEquals(List.of("a", "b"), select(null, new Limit(2, Unit.ITEMS, Order.SOURCE)));
        for (Order order : List.of(Order.TITLE, Order.ARTIST, Order.ALBUM)) {
            fields.put(order.field, Map.of("b", "Ｚ", "c", "z", "d", "aaa"));
            assertEquals(List.of("d", "b", "c", "a", "e"), select(null, new Limit(6, Unit.ITEMS, order)));
        }
        for (Field field : List.of(Field.PLAYS, Field.PLAYED, Field.ADDED, Field.DURATION)) {
            fields.put(field, Map.of("b", 20L, "c", 20L, "e", 10L));
        }
        for (Order order : List.of(Order.LONGEST, Order.MOST_PLAYED, Order.RECENTLY_PLAYED, Order.NEWEST)) {
            assertEquals(List.of("b", "c", "e", "a", "d"), select(null, new Limit(5, Unit.ITEMS, order)));
        }
        for (Order order : List.of(Order.SHORTEST, Order.LEAST_PLAYED, Order.LEAST_RECENTLY_PLAYED, Order.OLDEST)) {
            assertEquals(List.of("e", "b", "c", "a", "d"), select(null, new Limit(5, Unit.ITEMS, order)));
        }
        assertEquals(List.of("c", "e"), select(new Node(Field.PLAYLIST, Op.IS_NOT, "-5", ""),
                new Limit(2, Unit.ITEMS, Order.MOST_PLAYED)));
    }

    @Test public void shuffleUsesSeedWithoutMutatingSourceOrder() {
        Limit random = new Limit(5, Unit.ITEMS, Order.RANDOM);
        List<String> first = select(null, random);
        assertEquals(first, select(null, random));
        assertEquals(new HashSet<>(tracks), new HashSet<>(first));
        assertNotEquals(first, SmartRules.select(null, random, tracks, playlists, this, now, 321));
        assertEquals(first.subList(0, 2), select(null, new Limit(2, Unit.ITEMS, Order.RANDOM)));
        assertEquals(List.of("a", "b", "c", "d", "e"), tracks);
    }

    @Test public void budgetsSkipMissingOrOversizedTracksAndAcceptExactFits() {
        fields.put(Field.DURATION, Map.of("b", 40L, "c", 0L, "d", 30L, "e", 20L));
        assertEquals(List.of("b", "e"), select(null, new Limit(1, Unit.MINUTES, Order.SOURCE)));
        assertEquals(List.of("e", "d"), select(null, new Limit(1, Unit.MINUTES, Order.SHORTEST)));
        fields.put(Field.DURATION, Map.of("a", Long.MAX_VALUE, "c", 3600L));
        assertEquals(List.of("c"), select(null, new Limit(1, Unit.HOURS, Order.SOURCE)));
        sizes.putAll(Map.of("a", 0L, "b", 999_999L, "c", Long.MAX_VALUE, "d", 1L));
        assertEquals(List.of("b", "d"), select(null, new Limit(1, Unit.MB, Order.SOURCE)));
        sizes.put("e", 2_999_000_000L);
        assertEquals(List.of("b", "d", "e"), select(null, new Limit(3, Unit.GB, Order.SOURCE)));
    }

    @Test public void malformedRulesFailDuringConstruction() {
        assertThrows(IllegalArgumentException.class, () -> new Node(true, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new Node(false, Arrays.asList((Node) null)));
        assertThrows(IllegalArgumentException.class, () -> new Node(Field.YEAR, Op.CONTAINS, "1", ""));
        assertThrows(IllegalArgumentException.class, () -> new Node(Field.GENRE, Op.IS, "　", ""));
        assertThrows(IllegalArgumentException.class, () -> new Node(Field.PLAYLIST, Op.IS, "0", ""));
        assertThrows(IllegalArgumentException.class, () -> new Node(Field.PLAYLIST, Op.IS_NOT, "1.5", ""));
        assertThrows(IllegalArgumentException.class, () -> new Node(Field.EXPLICIT, Op.IS, "false", ""));
        assertThrows(IllegalArgumentException.class, () -> new Node(Field.PLAYS, Op.IS, "-1", ""));
        assertThrows(IllegalArgumentException.class, () -> new Node(Field.YEAR, Op.BETWEEN, "2020", "2019"));
        assertThrows(IllegalArgumentException.class, () -> new Node(Field.ADDED, Op.BEFORE, "2024-2-1", ""));
        assertThrows(IllegalArgumentException.class, () -> new Node(Field.ADDED, Op.IS, "2023-02-29", ""));
        assertThrows(IllegalArgumentException.class,
                () -> new Node(Field.PLAYED, Op.BETWEEN, "2024-02-29", "2023-01-01"));
        assertThrows(IllegalArgumentException.class, () -> new Node(Field.PLAYED, Op.IN_LAST, "0", "DAYS"));
        assertThrows(IllegalArgumentException.class, () -> new Node(Field.ADDED, Op.NOT_IN_LAST, "1", "HOURS"));
        assertThrows(IllegalArgumentException.class, () -> new Limit(-1, Unit.ITEMS, Order.SOURCE));
        assertThrows(IllegalArgumentException.class, () -> new Limit(1, null, Order.SOURCE));
        assertThrows(IllegalArgumentException.class, () -> new Limit(1, Unit.GB, null));
    }
}
