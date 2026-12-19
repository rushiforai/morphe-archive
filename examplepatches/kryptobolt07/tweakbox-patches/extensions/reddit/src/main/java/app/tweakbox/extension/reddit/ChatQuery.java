package app.tweakbox.extension.reddit;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Compile search expressions and structured filters once, away from the UI thread. */
final class ChatQuery {
    enum ScopeKind { GLOBAL, DIRECT, GROUP }

    private static final Pattern TOKEN = Pattern.compile("(?:[^\\s\"]++|\"[^\"]*+\")++");
    private static final Pattern URL_PATTERN = Pattern.compile(
            "(?i)\\b(?:https?://|www\\.)[^\\s<>()\\[\\]{}\"']+");
    /** {@code from:} values that mean any deleted account. */
    private static final java.util.Set<String> DELETED = new java.util.HashSet<>(
            java.util.Arrays.asList("deleted", "[deleted]"));
    private static final String TRAILING_PUNCTUATION = ".,;:!?)'\"";

    private final List<List<Term>> alternatives = new ArrayList<>();
    private final List<Term> required = new ArrayList<>();
    final String highlight;
    final List<String> positiveTerms;
    final boolean plain;
    final boolean hasOperators;
    final boolean hasCriteria;
    final String warningKey;
    final String warningArg;

    /** Immutable structured filter selections from the anchored menu. */
    static final class FilterSpec {
        static final FilterSpec EMPTY = new FilterSpec(ChatSelections.EMPTY, ChatSelections.EMPTY, ChatSelections.EMPTY, Collections.emptySet(), null, null, null, ChatSelections.EMPTY);

        final ChatSelections rooms, senders, types;
        /** Room types and statuses. These narrow chats and need no message. */
        final ChatSelections kinds;
        final Set<LocalDate> days;
        final String inRoomId;
        final String inRoomLabel;
        final String fromSenderId;
        final String fromLabel;
        final String hasType;
        final LocalDate dateOn;
        final LocalDate dateRangeEnd;
        final LocalDate dateBefore;
        final LocalDate dateAfter;

        FilterSpec(ChatSelections rooms, ChatSelections senders,
                   ChatSelections types, Set<LocalDate> days, LocalDate dateRangeEnd,
                   LocalDate dateBefore, LocalDate dateAfter, ChatSelections kinds) {
            this.kinds = kinds;
            this.rooms = rooms;
            this.senders = senders;
            this.inRoomId = rooms.latest();
            this.inRoomLabel = rooms.label();
            this.fromSenderId = senders.latest();
            this.fromLabel = senders.label();
            this.types = types;
            this.hasType = types.latest();
            this.days = days;
            this.dateOn = days.isEmpty() ? null : days.iterator().next();
            this.dateRangeEnd = dateOn != null ? dateRangeEnd : null;
            this.dateBefore = dateBefore;
            this.dateAfter = dateAfter;
        }

        boolean isEmpty() {
            return activeCount() == 0;
        }

        int activeCount() {
            int n = 0;
            if (inRoomId != null) n++;
            if (fromSenderId != null) n++;
            if (hasType != null) n++;
            if (!kinds.ids().isEmpty()) n++;
            if (dateOn != null) n++;
            if (dateBefore != null) n++;
            if (dateAfter != null) n++;
            return n;
        }

        boolean hasMessageConstraint() {
            return fromSenderId != null || hasType != null || dateOn != null
                    || dateBefore != null || dateAfter != null || inRoomId != null;
        }

        FilterSpec withInRoom(String id, String label) {
            return new FilterSpec(rooms.toggle(id, label), senders,
                    types, days, dateRangeEnd, dateBefore, dateAfter, kinds);
        }

        FilterSpec withFrom(String id, String label) {
            return new FilterSpec(rooms, senders.toggle(id, label),
                    types, days, dateRangeEnd, dateBefore, dateAfter, kinds);
        }

        FilterSpec withHas(String type) {
            return new FilterSpec(rooms, senders,
                    types.toggle(type, type), days, dateRangeEnd, dateBefore, dateAfter, kinds);
        }

        FilterSpec withKind(String kind) {
            return new FilterSpec(rooms, senders, types, days, dateRangeEnd, dateBefore, dateAfter,
                    kinds.toggle(kind, kind));
        }

        /** Resolve room constraints to IDs, once per query. Messages carry no room type. */
        FilterSpec withRooms(ChatSelections resolved) {
            return new FilterSpec(resolved, senders, types, days, dateRangeEnd, dateBefore, dateAfter, kinds);
        }

        FilterSpec withOn(LocalDate start, LocalDate endInclusive) {
            return new FilterSpec(rooms, senders,
                    types, Collections.singleton(start), endInclusive, null, null, kinds);
        }

        FilterSpec withDays(Set<LocalDate> dates) {
            return new FilterSpec(rooms, senders, types,
                    Collections.unmodifiableSet(new java.util.TreeSet<>(dates)), null, null, null, kinds);
        }

        FilterSpec withBefore(LocalDate date) {
            return new FilterSpec(rooms, senders,
                    types, Collections.emptySet(), null, date, dateAfter, kinds);
        }

        FilterSpec withAfter(LocalDate date) {
            return new FilterSpec(rooms, senders,
                    types, Collections.emptySet(), null, dateBefore, date, kinds);
        }

        /** Returns true if before/after bounds leave zero possible days (before <= after + 1). */
        static boolean isEmptyInterval(LocalDate after, LocalDate before) {
            return after != null && before != null && !before.isAfter(after.plusDays(1));
        }

        String signature() {
            return (inRoomId == null ? "" : "in=" + rooms.signature())
                    + "|" + (fromSenderId == null ? "" : "from=" + senders.signature())
                    + "|" + (hasType == null ? "" : "has=" + types.signature())
                    + "|" + (dateOn == null ? "" : "on=" + days + (dateRangeEnd == null ? "" : ".." + dateRangeEnd))
                    + "|" + (dateBefore == null ? "" : "before=" + dateBefore)
                    + "|" + (dateAfter == null ? "" : "after=" + dateAfter)
                    + (kinds.ids().isEmpty() ? "" : "|kind=" + kinds.signature());
        }
    }

    static final class LinkHit {
        final String url;
        final String domain;
        final String display;

        LinkHit(String url, String domain, String display) {
            this.url = url;
            this.domain = domain;
            this.display = display;
        }
    }

    static final class Evaluation {
        final int position;
        final List<String> matchedTerms;

        Evaluation(int position, List<String> matchedTerms) {
            this.position = position;
            this.matchedTerms = matchedTerms;
        }
    }

    ChatQuery(String input) {
        this(input, FilterSpec.EMPTY, ScopeKind.GLOBAL, null, null, ZoneId.systemDefault());
    }

    ChatQuery(String input, FilterSpec filters, ScopeKind scopeKind, String lockedRoomId, String lockedRoomName) {
        this(input, filters, scopeKind, lockedRoomId, lockedRoomName, ZoneId.systemDefault());
    }

    ChatQuery(String input, FilterSpec filters, ScopeKind scopeKind,
              String lockedRoomId, String lockedRoomName, ZoneId zone) {
        FilterSpec spec = filters == null ? FilterSpec.EMPTY : filters;
        ZoneId tz = zone == null ? ZoneId.systemDefault() : zone;

        if (spec.inRoomId != null && scopeKind == ScopeKind.GLOBAL) {
            required.add(Term.roomId(spec.rooms));
        }
        if (spec.fromSenderId != null) {
            required.add(Term.senderId(spec.senders));
        }
        if (spec.hasType != null) {
            required.add(Term.has(spec.types));
        }
        if (spec.days.size() > 1) {
            required.add(Term.days(spec.days, tz));
        } else if (spec.dateOn != null) {
            LocalDate endDay = spec.dateRangeEnd != null && !spec.dateRangeEnd.isBefore(spec.dateOn)
                    ? spec.dateRangeEnd : spec.dateOn;
            required.add(Term.dateRange(spec.dateOn, endDay, tz));
        }
        if (spec.dateBefore != null) {
            required.add(Term.dateBefore(spec.dateBefore, tz));
        }
        if (spec.dateAfter != null) {
            required.add(Term.dateAfter(spec.dateAfter, tz));
        }

        String raw = input == null ? "" : input.trim();
        String first = "";
        String warnKey = null;
        String warnArg = null;
        Set<String> allPositive = new LinkedHashSet<>();
        List<Term> group = new ArrayList<>();
        Matcher words = TOKEN.matcher(raw);
        boolean negate = false;
        String lockedFolded = lockedRoomName == null ? "" : ChatSearchIndex.fold(lockedRoomName);

        while (words.find()) {
            String token = words.group();
            if ("OR".equals(token)) {
                if (!group.isEmpty()) alternatives.add(group);
                group = new ArrayList<>();
                continue;
            }
            if ("NOT".equals(token)) {
                negate = true;
                continue;
            }
            boolean minus = token.startsWith("-") && token.length() > 1;
            if (minus) token = token.substring(1);
            String cleaned = token.replace("\"", "");
            String word = ChatSearchIndex.fold(cleaned);
            if (word.isEmpty()) {
                negate = false;
                continue;
            }
            boolean isNegative = negate || minus;
            negate = false;

            int colon = word.indexOf(':');
            String field = colon > 0 ? word.substring(0, colon) : "";
            String value = colon > 0 ? word.substring(colon + 1) : word;

            if ("mentions".equals(field) || "mention".equals(field)) {
                if (warnKey == null) {
                    warnKey = "unsupported_field";
                    warnArg = field + ":";
                }
                group.add(Term.unsatisfiable());
                continue;
            }
            if ("in".equals(field) && scopeKind != ScopeKind.GLOBAL) {
                boolean matchesLocked = !value.isEmpty() && (lockedFolded.contains(value)
                        || (lockedRoomId != null && lockedRoomId.equalsIgnoreCase(value)));
                if (!matchesLocked) {
                    if (warnKey == null) {
                        warnKey = "scope_conflict";
                        warnArg = lockedRoomName != null && !lockedRoomName.isEmpty() ? lockedRoomName : "";
                    }
                    group.add(Term.unsatisfiable());
                }
                continue;
            }
            if ("has".equals(field) && !("link".equals(value) || "image".equals(value)
                    || "gif".equals(value) || "sticker".equals(value) || "thread".equals(value))) {
                if (warnKey == null) {
                    warnKey = "unsupported_has";
                    warnArg = value;
                }
                group.add(Term.unsatisfiable());
                continue;
            }
            if (("before".equals(field) || "after".equals(field) || "on".equals(field)) && !value.isEmpty()) {
                if (parseDate(value) == null && warnKey == null) {
                    warnKey = "invalid_date";
                    warnArg = value;
                }
            }

            Term term = Term.parse(field, value, isNegative, tz);
            group.add(term);
            if (!term.negative && term.kind == Term.KIND_TEXT) {
                if (first.isEmpty()) first = term.value;
                allPositive.add(term.value);
            }
        }
        if (!group.isEmpty()) alternatives.add(group);

        boolean operators = warnKey != null;
        for (List<Term> alternative : alternatives) {
            for (Term term : alternative) operators |= term.kind != Term.KIND_TEXT || term.negative;
        }
        hasOperators = operators;
        highlight = first;
        positiveTerms = allPositive.isEmpty() ? Collections.emptyList() : new ArrayList<>(allPositive);
        hasCriteria = !alternatives.isEmpty() || !required.isEmpty();
        plain = required.isEmpty() && alternatives.size() == 1 && alternatives.get(0).size() == 1
                && !first.isEmpty() && first.equals(ChatSearchIndex.fold(raw));
        warningKey = warnKey;
        warningArg = warnArg;
    }

    /**
     * Conditions that skip stored rows early. They may keep rows that do not match, never drop one that does, so
     * {@link #evaluate} still decides. SQLite folds ASCII only, and alternatives have no single required word.
     */
    void narrow(StringBuilder sql, List<String> values) {
        for (Term term : required) {
            switch (term.kind) {
                case Term.KIND_FROM_ID: in(sql, values, "m.sender", term.selection); break;
                case Term.KIND_IN_ID: in(sql, values, "n.name", term.selection); break;
                case Term.KIND_HAS:
                    if (!term.selection.contains("link") && !term.selection.contains("thread")) {
                        in(sql, values, "m.media", term.selection);
                    }
                    break;
                case Term.KIND_BEFORE: sql.append(" AND m.sent<").append(term.start); break;
                case Term.KIND_AFTER: sql.append(" AND m.sent>=").append(term.end); break;
                case Term.KIND_RANGE:
                    sql.append(" AND m.sent>=").append(term.start).append(" AND m.sent<").append(term.end);
                    break;
                case Term.KIND_DAYS:
                    sql.append(" AND m.sent>=").append(term.dayStarts[0]).append(" AND m.sent<")
                            .append(term.dayEnds[term.dayEnds.length - 1]);
                    break;
                default: break;
            }
        }
        if (alternatives.size() != 1) return;
        for (Term term : alternatives.get(0)) {
            if (term.kind != Term.KIND_TEXT || term.negative || term.value.isEmpty()) continue;
            boolean ascii = true;
            for (int i = 0; i < term.value.length(); i++) ascii &= term.value.charAt(i) < 128;
            if (!ascii) continue;
            sql.append(" AND (m.media IS NOT NULL OR m.body LIKE ? ESCAPE '\\')");
            values.add("%" + term.value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%");
        }
    }

    /** The dates a match can have. Alternatives may have different ones, so only a single group narrows. */
    ChatHistoryCursor.Window window() {
        long[] bounds = {0, Long.MAX_VALUE};
        for (Term term : required) term.narrow(bounds);
        if (alternatives.size() == 1) for (Term term : alternatives.get(0)) if (!term.negative) term.narrow(bounds);
        return new ChatHistoryCursor.Window(bounds[0], bounds[1]);
    }

    /** False only when no message in this chat can match, whoever wrote it and whenever. */
    boolean reaches(ChatPeople.Member room, String me, ChatNames names) {
        for (Term term : required) if (!term.reaches(room, me, names)) return false;
        if (alternatives.isEmpty()) return true;
        for (List<Term> alternative : alternatives) {
            boolean possible = true;
            for (Term term : alternative) possible &= term.negative || term.reaches(room, me, names);
            if (possible) return true;
        }
        return false;
    }

    /** A match must come from certain people, so knowing who is in a group can rule it out. */
    boolean bySender(String me) {
        for (Term term : required) {
            if (term.kind == Term.KIND_FROM_ID && !term.selection.contains(me)) return true;
        }
        if (alternatives.isEmpty()) return false;
        for (List<Term> alternative : alternatives) {
            boolean named = false;
            for (Term term : alternative) named |= term.kind == Term.KIND_FROM_TEXT && !term.negative;
            if (!named) return false;
        }
        return true;
    }

    private static void in(StringBuilder sql, List<String> values, String column, ChatSelections selection) {
        // SQLite limits bound values. A large selection is left to evaluate().
        if (selection.ids().isEmpty() || selection.ids().size() > 200) return;
        sql.append(" AND ").append(column).append(" IN (");
        for (String id : selection.ids()) {
            sql.append(sql.charAt(sql.length() - 1) == '(' ? "?" : ",?");
            values.add(id);
        }
        sql.append(')');
    }

    int position(ChatSearchIndex.Message message) {
        Evaluation eval = evaluate(message);
        return eval == null ? -1 : eval.position;
    }

    Evaluation evaluate(ChatSearchIndex.Message message) {
        for (Term filter : required) {
            if (filter.test(message) < 0) return null;
        }
        if (alternatives.isEmpty()) {
            return required.isEmpty() ? new Evaluation(0, Collections.emptyList())
                    : new Evaluation(0, Collections.emptyList());
        }
        for (List<Term> alternative : alternatives) {
            int firstPos = -1;
            boolean valid = true;
            List<String> matched = null;
            for (Term term : alternative) {
                int offset = term.test(message);
                if ((offset < 0) != term.negative) {
                    valid = false;
                    break;
                }
                if (!term.negative && term.kind == Term.KIND_TEXT) {
                    if (firstPos < 0) firstPos = offset;
                    if (matched == null) matched = new ArrayList<>(2);
                    matched.add(term.value);
                }
            }
            if (valid) {
                return new Evaluation(Math.max(0, firstPos),
                        matched == null ? Collections.emptyList() : matched);
            }
        }
        return null;
    }

    static LocalDate parseDate(String iso) {
        try {
            return LocalDate.parse(iso);
        } catch (DateTimeException | ArithmeticException invalid) {
            return null;
        }
    }

    /** Extracts normalized URLs from plain-text message bodies consistently for Has:Link and the Links tab. */
    static List<LinkHit> extractLinks(String body) {
        if (body == null || body.isEmpty()) return Collections.emptyList();
        Matcher matcher = URL_PATTERN.matcher(body);
        List<LinkHit> results = null;
        while (matcher.find()) {
            String raw = matcher.group();
            int end = raw.length();
            while (end > 0 && TRAILING_PUNCTUATION.indexOf(raw.charAt(end - 1)) >= 0) {
                end--;
            }
            if (end <= 4) continue;
            String trimmed = raw.substring(0, end);
            String normalized = trimmed.toLowerCase(Locale.ROOT).startsWith("www.")
                    ? "https://" + trimmed : trimmed;
            String domain = extractDomain(normalized);
            String display = shortenUrl(trimmed);
            if (results == null) results = new ArrayList<>(2);
            results.add(new LinkHit(normalized, domain, display));
        }
        return results == null ? Collections.emptyList() : results;
    }

    private static String extractDomain(String url) {
        int scheme = url.indexOf("://");
        int start = scheme >= 0 ? scheme + 3 : 0;
        int slash = url.indexOf('/', start);
        int query = url.indexOf('?', start);
        int end = url.length();
        if (slash >= 0 && slash < end) end = slash;
        if (query >= 0 && query < end) end = query;
        String host = url.substring(start, end).toLowerCase(Locale.ROOT);
        if (host.startsWith("www.")) host = host.substring(4);
        return host;
    }

    private static String shortenUrl(String url) {
        String clean = url;
        if (clean.regionMatches(true, 0, "https://", 0, 8)) clean = clean.substring(8);
        else if (clean.regionMatches(true, 0, "http://", 0, 7)) clean = clean.substring(7);
        if (clean.regionMatches(true, 0, "www.", 0, 4)) clean = clean.substring(4);
        if (clean.endsWith("/")) clean = clean.substring(0, clean.length() - 1);
        if (clean.length() > 64) clean = clean.substring(0, 61) + "\u2026";
        return clean;
    }

    private static final class Term {
        static final int KIND_TEXT = 0;
        static final int KIND_FROM_TEXT = 1;
        static final int KIND_FROM_ID = 2;
        static final int KIND_IN_TEXT = 3;
        static final int KIND_IN_ID = 4;
        static final int KIND_HAS = 5;
        static final int KIND_BEFORE = 6;
        static final int KIND_AFTER = 7;
        static final int KIND_RANGE = 8;
        static final int KIND_UNSATISFIABLE = 9;
        static final int KIND_DAYS = 10;

        final int kind;
        final String value;
        final ChatSelections selection;
        final boolean negative;
        final long start;
        final long end;

        private Term(int kind, String value, ChatSelections selection, boolean negative, long start, long end) {
            this.kind = kind;
            this.value = value;
            this.selection = selection;
            this.negative = negative;
            this.start = start;
            this.end = end;
        }

        static Term roomId(ChatSelections rooms) {
            return new Term(KIND_IN_ID, "", rooms, false, Long.MIN_VALUE, Long.MIN_VALUE);
        }

        static Term senderId(ChatSelections senders) {
            return new Term(KIND_FROM_ID, "", senders, false, Long.MIN_VALUE, Long.MIN_VALUE);
        }

        static Term has(ChatSelections types) {
            return new Term(KIND_HAS, "", types, false, Long.MIN_VALUE, Long.MIN_VALUE);
        }

        // Sorted local-day boundaries avoid converting each message to a date.
        private long[] dayStarts, dayEnds;

        static Term days(Set<LocalDate> sorted, ZoneId zone) {
            Term term = new Term(KIND_DAYS, "", null, false, 0, 0);
            term.dayStarts = new long[sorted.size()];
            term.dayEnds = new long[sorted.size()];
            int i = 0;
            for (LocalDate day : sorted) {
                term.dayStarts[i] = day.atStartOfDay(zone).toInstant().toEpochMilli();
                term.dayEnds[i++] = day.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli();
            }
            return term;
        }

        static Term dateRange(LocalDate startDay, LocalDate endDayInclusive, ZoneId zone) {
            long lower = startDay.atStartOfDay(zone).toInstant().toEpochMilli();
            long upper = endDayInclusive.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli();
            return new Term(KIND_RANGE, startDay.toString(), null, false, lower, upper);
        }

        static Term dateBefore(LocalDate day, ZoneId zone) {
            long lower = day.atStartOfDay(zone).toInstant().toEpochMilli();
            return new Term(KIND_BEFORE, day.toString(), null, false, lower, Long.MIN_VALUE);
        }

        static Term dateAfter(LocalDate day, ZoneId zone) {
            long upper = day.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli();
            return new Term(KIND_AFTER, day.toString(), null, false, Long.MIN_VALUE, upper);
        }

        static Term unsatisfiable() {
            return new Term(KIND_UNSATISFIABLE, "", null, false, Long.MIN_VALUE, Long.MIN_VALUE);
        }

        static Term parse(String field, String value, boolean negative, ZoneId zone) {
            switch (field) {
                case "from": {
                    String normalized = value.startsWith("u/") ? value.substring(2) : value;
                    return new Term(KIND_FROM_TEXT, normalized, null, negative, Long.MIN_VALUE, Long.MIN_VALUE);
                }
                case "in":
                    return new Term(KIND_IN_TEXT, value, null, negative, Long.MIN_VALUE, Long.MIN_VALUE);
                case "has":
                    return new Term(KIND_HAS, value, null, negative, Long.MIN_VALUE, Long.MIN_VALUE);
                case "before": {
                    LocalDate date = parseDate(value);
                    long lower = date == null ? Long.MIN_VALUE
                            : date.atStartOfDay(zone).toInstant().toEpochMilli();
                    return new Term(KIND_BEFORE, value, null, negative, lower, Long.MIN_VALUE);
                }
                case "after": {
                    LocalDate date = parseDate(value);
                    long upper = date == null ? Long.MIN_VALUE
                            : date.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli();
                    return new Term(KIND_AFTER, value, null, negative, Long.MIN_VALUE, upper);
                }
                case "on": {
                    LocalDate date = parseDate(value);
                    if (date == null) {
                        return new Term(KIND_RANGE, value, null, negative, Long.MIN_VALUE, Long.MIN_VALUE);
                    }
                    long lower = date.atStartOfDay(zone).toInstant().toEpochMilli();
                    long upper = date.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli();
                    return new Term(KIND_RANGE, value, null, negative, lower, upper);
                }
                default: {
                    String text = field.isEmpty() ? value : field + ":" + value;
                    return new Term(KIND_TEXT, text, null, negative, Long.MIN_VALUE, Long.MIN_VALUE);
                }
            }
        }

        void narrow(long[] bounds) {
            long from = kind == KIND_AFTER ? end : kind == KIND_RANGE ? start : kind == KIND_DAYS ? dayStarts[0]
                    : Long.MIN_VALUE;
            long until = kind == KIND_BEFORE ? start : kind == KIND_RANGE ? end
                    : kind == KIND_DAYS ? dayEnds[dayEnds.length - 1] : Long.MIN_VALUE;
            if (from != Long.MIN_VALUE) bounds[0] = Math.max(bounds[0], from);
            if (until != Long.MIN_VALUE) bounds[1] = Math.min(bounds[1], until);
        }

        /** Only its members write in a chat. Nothing is assumed about a chat whose members are unknown. */
        boolean reaches(ChatPeople.Member room, String me, ChatNames names) {
            Set<String> people = room.partner.isEmpty() ? room.people : Collections.singleton(room.partner);
            switch (kind) {
                case KIND_UNSATISFIABLE: return false;
                case KIND_IN_ID: return selection.contains(room.id);
                case KIND_IN_TEXT: return ChatSearchIndex.fold(room.name).contains(value);
                case KIND_FROM_ID:
                    if (me == null || people == null || selection.contains(me)) return true;
                    for (String id : selection.ids()) {
                        // A message without an account ID is matched by its author's name instead.
                        if (id.charAt(0) != '@' || people.contains(id)) return true;
                    }
                    return false;
                case KIND_FROM_TEXT:
                    if (me == null || people == null || wrote(me, names)) return true;
                    for (String id : people) if (names.deleted(id) || wrote(id, names)) return true;
                    return false;
                default: return true;
            }
        }

        /** Also true while the person's name is unknown. */
        private boolean wrote(String person, ChatNames names) {
            String name = names.get(person);
            return name == null || ChatSearchIndex.fold(name).equals(value)
                    || ChatSearchIndex.fold(person).equals(value);
        }

        int test(ChatSearchIndex.Message message) {
            boolean hit;
            switch (kind) {
                case KIND_UNSATISFIABLE:
                    return -1;
                case KIND_TEXT:
                    if (value.isEmpty()) return -1;
                    return message.find(value);
                case KIND_FROM_ID:
                    if (message.senderId != null && !message.senderId.isEmpty()) {
                        hit = selection.contains(message.senderId);
                    } else {
                        hit = selection.matchesAuthor(message.author);
                    }
                    break;
                case KIND_FROM_TEXT:
                    if (value.isEmpty()) return -1;
                    hit = message.author.equals(value) || (message.gone && DELETED.contains(value))
                            || (message.senderId != null && ChatSearchIndex.fold(message.senderId).equals(value));
                    break;
                case KIND_IN_ID:
                    hit = selection.contains(message.roomId);
                    break;
                case KIND_IN_TEXT:
                    if (value.isEmpty()) return -1;
                    hit = message.room.contains(value);
                    break;
                case KIND_HAS:
                    if (selection != null) {
                        hit = selection.contains(message.media) || (selection.contains("link") && message.hasLink())
                                || (message.threadRoot && selection.contains("thread"));
                    } else if ("thread".equals(value)) {
                        hit = message.threadRoot;
                    } else if ("link".equals(value)) {
                        hit = message.hasLink();
                    } else if ("image".equals(value)) {
                        hit = "image".equals(message.media);
                    } else {
                        hit = value.equals(message.media);
                    }
                    break;
                case KIND_BEFORE:
                    hit = start != Long.MIN_VALUE && message.timestamp < start;
                    break;
                case KIND_AFTER:
                    hit = end != Long.MIN_VALUE && message.timestamp >= end;
                    break;
                case KIND_DAYS:
                    int index = java.util.Arrays.binarySearch(dayStarts, message.timestamp);
                    if (index < 0) index = -index - 2;
                    hit = index >= 0 && message.timestamp < dayEnds[index];
                    break;
                case KIND_RANGE:
                    hit = start != Long.MIN_VALUE && end != Long.MIN_VALUE
                            && message.timestamp >= start && message.timestamp < end;
                    break;
                default:
                    return -1;
            }
            return hit ? 0 : -1;
        }
    }
}
