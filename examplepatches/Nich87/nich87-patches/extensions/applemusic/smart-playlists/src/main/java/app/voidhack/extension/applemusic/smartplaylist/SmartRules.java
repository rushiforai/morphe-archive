package app.voidhack.extension.applemusic.smartplaylist;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TimeZone;
import java.util.function.Function;
import java.util.function.Predicate;

final class SmartRules {
    private SmartRules() {}

    enum Op {
        IS, IS_NOT, CONTAINS, NOT_CONTAINS, STARTS, ENDS, GREATER, LESS, BETWEEN,
        BEFORE, AFTER, IN_LAST, NOT_IN_LAST, EMPTY, NOT_EMPTY
    }

    enum Kind {
        PLAYLIST(Op.IS, Op.IS_NOT),
        TEXT(Op.IS, Op.IS_NOT, Op.CONTAINS, Op.NOT_CONTAINS, Op.STARTS, Op.ENDS, Op.EMPTY, Op.NOT_EMPTY),
        NUMBER(Op.IS, Op.IS_NOT, Op.GREATER, Op.LESS, Op.BETWEEN, Op.EMPTY, Op.NOT_EMPTY),
        DATE(Op.IS, Op.IS_NOT, Op.BEFORE, Op.AFTER, Op.BETWEEN, Op.IN_LAST, Op.NOT_IN_LAST, Op.EMPTY, Op.NOT_EMPTY),
        FLAG(Op.IS, Op.IS_NOT);

        final List<Op> operators;

        Kind(Op... operators) {
            this.operators = Collections.unmodifiableList(Arrays.asList(operators));
        }
    }

    enum Field {
        PLAYLIST(Kind.PLAYLIST), TITLE(Kind.TEXT), ARTIST(Kind.TEXT), ALBUM(Kind.TEXT),
        COMPOSER(Kind.TEXT), GENRE(Kind.TEXT), YEAR(Kind.NUMBER), PLAYS(Kind.NUMBER),
        DURATION(Kind.NUMBER), ADDED(Kind.DATE), PLAYED(Kind.DATE), FAVORITE(Kind.FLAG),
        DOWNLOADED(Kind.FLAG), EXPLICIT(Kind.FLAG);

        final Kind kind;

        Field(Kind kind) { this.kind = kind; }
    }

    enum Unit {
        ITEMS(1), MINUTES(60), HOURS(3600), MB(1_000_000), GB(1_000_000_000);

        final long multiplier;

        Unit(long multiplier) { this.multiplier = multiplier; }
    }

    enum Order {
        SOURCE(null, false), NEWEST(Field.ADDED, true), OLDEST(Field.ADDED, false), RANDOM(null, false),
        TITLE(Field.TITLE, false), ARTIST(Field.ARTIST, false), ALBUM(Field.ALBUM, false),
        MOST_PLAYED(Field.PLAYS, true), LEAST_PLAYED(Field.PLAYS, false),
        RECENTLY_PLAYED(Field.PLAYED, true), LEAST_RECENTLY_PLAYED(Field.PLAYED, false),
        SHORTEST(Field.DURATION, false), LONGEST(Field.DURATION, true);

        final Field field;
        final boolean descending;

        Order(Field field, boolean descending) {
            this.field = field;
            this.descending = descending;
        }
    }

    interface Metadata {
        // Long seconds for duration, epoch milliseconds for dates, null for unavailable values.
        Object value(String key, Field field);
        long bytes(String key);
    }

    static List<Op> operators(Field field) {
        return field.kind.operators;
    }

    static final class Node {
        final Field field;
        final Op op;
        final String value, upper;
        final boolean all;
        final List<Node> children;

        Node(boolean all, List<Node> children) {
            if (children == null || children.isEmpty()) throw new IllegalArgumentException("Empty rule group");
            List<Node> copy = new ArrayList<>(children);
            if (copy.contains(null)) throw new IllegalArgumentException("Missing rule");
            this.all = all;
            this.children = Collections.unmodifiableList(copy);
            field = null;
            op = null;
            value = upper = "";
        }

        Node(Field field, Op op, String value, String upper) {
            if (field == null || !operators(field).contains(op)) throw new IllegalArgumentException("Invalid operator");
            this.field = field;
            this.op = op;
            this.value = value == null ? "" : value.trim();
            this.upper = upper == null ? "" : upper.trim();
            all = false;
            children = Collections.emptyList();
            validate();
        }

        private void validate() {
            if (op == Op.EMPTY || op == Op.NOT_EMPTY) return;
            switch (field.kind) {
                case PLAYLIST:
                    if (Long.parseLong(value) == 0) throw new IllegalArgumentException("Invalid playlist ID");
                    break;
                case TEXT:
                    if (normalize(value).isEmpty()) throw new IllegalArgumentException("Empty search text");
                    break;
                case FLAG:
                    if (!"true".equals(value)) throw new IllegalArgumentException("Invalid flag");
                    break;
                case NUMBER:
                    long number = Long.parseLong(value);
                    if (number < 0 || (op == Op.BETWEEN && Long.parseLong(upper) < number)) {
                        throw new IllegalArgumentException("Invalid number or range");
                    }
                    break;
                case DATE:
                    if (op == Op.IN_LAST || op == Op.NOT_IN_LAST) {
                        if (Integer.parseInt(value) <= 0) throw new IllegalArgumentException("Invalid interval");
                        calendarUnit(upper);
                    } else {
                        long date = parseDay(value);
                        if (op == Op.BETWEEN && parseDay(upper) < date) {
                            throw new IllegalArgumentException("Invalid date range");
                        }
                    }
                    break;
            }
        }

        // Resolve every playlist before short-circuiting any group, including exclusions.
        private Predicate<String> compile(Map<Long, Set<String>> playlists, Metadata metadata, long now) {
            if (field == null) {
                List<Predicate<String>> rules = new ArrayList<>();
                for (Node child : children) rules.add(child.compile(playlists, metadata, now));
                return key -> {
                    for (Predicate<String> rule : rules) {
                        if (rule.test(key) != all) return !all;
                    }
                    return all;
                };
            }
            if (field == Field.PLAYLIST) {
                Set<String> members = playlists == null ? null : playlists.get(Long.parseLong(value));
                if (members == null) throw new IllegalArgumentException("Missing source playlist " + value);
                return key -> members.contains(key) == (op == Op.IS);
            }
            if (op == Op.EMPTY || op == Op.NOT_EMPTY) {
                return key -> (read(metadata, key, field) == null) == (op == Op.EMPTY);
            }
            Predicate<Object> test = comparison(now);
            return key -> {
                Object actual = read(metadata, key, field);
                return actual != null && test.test(actual);
            };
        }

        private Predicate<Object> comparison(long now) {
            switch (field.kind) {
                case TEXT:
                    String term = normalize(value);
                    switch (op) {
                        case STARTS: return text -> ((String) text).startsWith(term);
                        case ENDS: return text -> ((String) text).endsWith(term);
                        case CONTAINS: return text -> ((String) text).contains(term);
                        case NOT_CONTAINS: return text -> !((String) text).contains(term);
                        default: return text -> term.equals(text) == (op == Op.IS);
                    }
                case FLAG:
                    return flag -> (Boolean) flag == (op == Op.IS);
                case NUMBER:
                    long number = Long.parseLong(value);
                    long high = op == Op.BETWEEN ? Long.parseLong(upper) : number;
                    return actual -> compare((Long) actual, number, high);
                case DATE:
                    GregorianCalendar local = new GregorianCalendar();
                    if (op == Op.IN_LAST || op == Op.NOT_IN_LAST) {
                        // The last N days include today. Calendar arithmetic also handles DST and leap years.
                        local.setTimeInMillis(now);
                        long today = day(local);
                        local.add(calendarUnit(upper), -Integer.parseInt(value));
                        // An interval extending past the representable epoch can wrap Calendar forward.
                        long cutoff = local.getTimeInMillis() < now ? day(local) : Long.MIN_VALUE;
                        return actual -> {
                            local.setTimeInMillis((Long) actual);
                            long date = day(local);
                            return (date > cutoff && date <= today) == (op == Op.IN_LAST);
                        };
                    }
                    long start = parseDay(value);
                    long end = op == Op.BETWEEN ? parseDay(upper) : start;
                    return actual -> {
                        local.setTimeInMillis((Long) actual);
                        return compare(day(local), start, end);
                    };
                default: throw new AssertionError(field);
            }
        }

        private boolean compare(long actual, long start, long end) {
            switch (op) {
                case IS: return actual == start;
                case IS_NOT: return actual != start;
                case GREATER: case AFTER: return actual > start;
                case LESS: case BEFORE: return actual < start;
                case BETWEEN: return actual >= start && actual <= end;
                default: throw new AssertionError(op);
            }
        }
    }

    static final class Limit {
        final int amount;
        final Unit unit;
        final Order order;

        Limit(int amount, Unit unit, Order order) {
            if (amount <= 0 || unit == null || order == null) throw new IllegalArgumentException("Invalid limit");
            this.amount = amount;
            this.unit = unit;
            this.order = order;
        }
    }

    static Set<Field> requiredFields(Node root, Limit limit) {
        Set<Field> fields = EnumSet.noneOf(Field.class);
        if (root != null) collect(root, fields);
        if (limit != null) {
            if (limit.order.field != null) fields.add(limit.order.field);
            if (limit.unit == Unit.MINUTES || limit.unit == Unit.HOURS) fields.add(Field.DURATION);
        }
        return fields;
    }

    private static void collect(Node node, Set<Field> fields) {
        if (node.field != null && node.field != Field.PLAYLIST) fields.add(node.field);
        for (Node child : node.children) collect(child, fields);
    }

    static List<String> select(Node root, Limit limit, List<String> candidates, Map<Long, Set<String>> playlists,
                               Metadata metadata, long nowMillis, long seed) {
        Predicate<String> matches = root == null ? key -> true : root.compile(playlists, metadata, nowMillis);
        List<String> result = new ArrayList<>();
        for (String key : candidates) {
            if (key != null && !key.isEmpty() && matches.test(key)) result.add(key);
        }
        if (limit == null) return result;

        Order order = limit.order;
        if (order == Order.RANDOM) {
            Collections.shuffle(result, new Random(seed));
        } else if (order.field != null) {
            if (order.field.kind == Kind.TEXT) {
                sort(result, key -> (String) read(metadata, key, order.field), order.descending);
            } else {
                sort(result, key -> (Long) read(metadata, key, order.field), order.descending);
            }
        }
        if (limit.unit == Unit.ITEMS) {
            if (result.size() > limit.amount) result.subList(limit.amount, result.size()).clear();
            return result;
        }

        long remaining = limit.amount * limit.unit.multiplier;
        List<String> selected = new ArrayList<>();
        for (String key : result) {
            long cost;
            if (limit.unit == Unit.MINUTES || limit.unit == Unit.HOURS) {
                Long seconds = (Long) read(metadata, key, Field.DURATION);
                if (seconds == null) continue;
                cost = seconds;
            } else {
                if (metadata == null) continue;
                cost = metadata.bytes(key);
            }
            if (cost <= 0 || cost > remaining) continue;
            selected.add(key);
            remaining -= cost;
            if (remaining == 0) break;
        }
        return selected;
    }

    private static <T extends Comparable<T>> void sort(List<String> keys, Function<String, T> lookup,
                                                        boolean descending) {
        // Read reflected metadata once per song, never from the comparator.
        Map<String, T> values = new HashMap<>();
        for (String key : keys) values.put(key, lookup.apply(key));
        Comparator<T> order = descending ? Comparator.reverseOrder() : Comparator.naturalOrder();
        keys.sort(Comparator.comparing(values::get, Comparator.nullsLast(order)));
    }

    private static Object read(Metadata metadata, String key, Field field) {
        Object raw = metadata == null ? null : metadata.value(key, field);
        switch (field.kind) {
            case TEXT:
                if (!(raw instanceof String)) return null;
                String text = normalize((String) raw);
                return text.isEmpty() ? null : text;
            case NUMBER: return raw instanceof Long && (Long) raw >= 0 ? raw : null;
            case DATE: return raw instanceof Long ? raw : null;
            case FLAG: return raw instanceof Boolean ? raw : null;
            default: throw new AssertionError(field);
        }
    }

    private static String normalize(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFKC).trim().toLowerCase(Locale.ROOT);
    }

    private static int calendarUnit(String unit) {
        switch (unit) {
            case "DAYS": return Calendar.DAY_OF_MONTH;
            case "WEEKS": return Calendar.WEEK_OF_YEAR;
            case "MONTHS": return Calendar.MONTH;
            case "YEARS": return Calendar.YEAR;
            default: throw new IllegalArgumentException("Invalid interval unit");
        }
    }

    private static long parseDay(String value) {
        if (!value.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")) throw new IllegalArgumentException("Invalid date");
        GregorianCalendar date = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        date.clear();
        date.setLenient(false);
        date.set(Integer.parseInt(value.substring(0, 4)), Integer.parseInt(value.substring(5, 7)) - 1,
                Integer.parseInt(value.substring(8)));
        return day(date);
    }

    private static long day(Calendar calendar) {
        long year = calendar.get(Calendar.YEAR);
        if (calendar.get(Calendar.ERA) == GregorianCalendar.BC) year = 1 - year;
        return year * 10000 + (calendar.get(Calendar.MONTH) + 1) * 100
                + calendar.get(Calendar.DAY_OF_MONTH);
    }
}
