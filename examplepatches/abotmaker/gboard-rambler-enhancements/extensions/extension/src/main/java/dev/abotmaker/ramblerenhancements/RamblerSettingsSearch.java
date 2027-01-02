package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Settings search. It reads the texts of the real pages, so a new row is found without being listed
 * anywhere, and adds what those pages don't show: the texts of their pop-ups, search words from
 * {@link RamblerSettingsCatalog}, and the words, prompts and dictations the user saved.
 */
final class RamblerSettingsSearch {
    static final String KEY_HISTORY_TEXT = "dictation_history_text";
    static final String TAG_HEADER = "settings_header";
    static final String TAG_NOTE = "settings_note";
    static final String TAG_ACTION_BAR = "settings_action_bar";

    private static final int EXCERPT_LENGTH = 90;
    private static final int SHORTEST_JOINED_WORD = 4;
    private static final Pattern PLACEHOLDER = Pattern.compile("%(\\d+\\$)?[sd]");
    private static final Pattern ACCENTS = Pattern.compile("[\\u0300-\\u036f]+");

    private RamblerSettingsSearch() {
    }

    /** One place a search can lead to: a row, a card or a button. */
    static final class Entry {
        final String section;
        final String sectionLabel;
        final String key;
        final String title;
        final String summary;
        String fallbackKey;
        RamblerUiKit.IconType iconType;
        /** The row itself, only while its page is on screen. */
        View row;

        /** Other texts of the row and its pop-up, shown as the reason for a match. */
        private final Set<String> lines = new LinkedHashSet<>();
        /** Headings and search words. They match but are not shown. */
        private final Set<String> hiddenTexts = new LinkedHashSet<>();

        private Field titleField;
        private Field summaryField;
        private Field labelField;
        private List<Field> lineFields;
        private List<Field> hiddenFields;

        Entry(String section, String sectionLabel, String key, String title, String summary,
                RamblerUiKit.IconType iconType) {
            this.section = section;
            this.sectionLabel = sectionLabel == null ? "" : sectionLabel;
            this.key = key;
            this.title = title == null ? "" : title;
            this.summary = summary == null ? "" : summary;
            this.iconType = iconType;
        }

        void addLine(String text) {
            addLines(lines, text);
            lineFields = null;
        }

        void addHidden(String text) {
            addLines(hiddenTexts, text);
            hiddenFields = null;
        }

        private static void addLines(Set<String> target, String text) {
            if (text == null) {
                return;
            }
            for (String line : text.split("\n")) {
                String trimmed = line.trim();
                if (!trimmed.isEmpty()) {
                    target.add(trimmed);
                }
            }
        }

        private void prepare() {
            if (titleField == null) {
                titleField = new Field(title);
                summaryField = new Field(summary);
                labelField = new Field(sectionLabel);
            }
            if (lineFields == null) {
                lineFields = Field.all(lines);
            }
            if (hiddenFields == null) {
                hiddenFields = Field.all(hiddenTexts);
            }
        }
    }

    static final class Match {
        final Entry entry;
        /** What to show under the title: the summary, or the text that matched. */
        final String shown;
        final boolean shownIsFromInside;
        private final int score;

        Match(Entry entry, String shown, boolean shownIsFromInside, int score) {
            this.entry = entry;
            this.shown = shown;
            this.shownIsFromInside = shownIsFromInside;
            this.score = score;
        }

        int score() {
            return score;
        }
    }

    static final class Result {
        final List<Match> matches;
        /** False when nothing contained every word, and these are only the closest settings. */
        final boolean exact;
        /** True when results came from natural-language intent matching. */
        final boolean intentMatched;

        Result(List<Match> matches, boolean exact) {
            this(matches, exact, false);
        }

        Result(List<Match> matches, boolean exact, boolean intentMatched) {
            this.matches = matches;
            this.exact = exact;
            this.intentMatched = intentMatched;
        }
    }

    /** A text prepared for comparing. */
    private static final class Field {
        final String original;
        /** Starts with a space, so " word" finds the start of a word. */
        final String spaced;
        final String joined;

        Field(String original) {
            this.original = original;
            String normalized = normalize(original);
            this.spaced = " " + normalized;
            this.joined = normalized.replace(" ", "");
        }

        static List<Field> all(Set<String> texts) {
            List<Field> fields = new ArrayList<>(texts.size());
            for (String text : texts) {
                fields.add(new Field(text));
            }
            return fields;
        }

        /** 0 when missing, {@code whole} at the start of a word, less inside one. */
        int score(String token, int whole) {
            if (spaced.contains(" " + token)) {
                return whole;
            }
            if (spaced.contains(token)
                    || token.length() >= SHORTEST_JOINED_WORD && joined.contains(token)) {
                return Math.max(1, whole * 6 / 10);
            }
            return 0;
        }

        boolean hasTypoOf(String token) {
            for (String word : spaced.trim().split(" ")) {
                if (isTypo(token, word)) {
                    return true;
                }
            }
            return false;
        }
    }

    // ---------------------------------------------------------------------
    // Finding
    // ---------------------------------------------------------------------

    static Result find(List<Entry> entries, String rawQuery) {
        String query = normalize(rawQuery);
        if (query.isEmpty()) {
            return new Result(findSymbols(entries, rawQuery), true);
        }
        String[] tokens = query.split(" ");
        List<Match> matches = find(entries, query, tokens, false, tokens.length);
        if (!matches.isEmpty()) {
            return new Result(matches, true);
        }
        matches = find(entries, query, tokens, true, tokens.length);
        if (!matches.isEmpty()) {
            return new Result(matches, false);
        }

        // Natural-language fallback: combine multilingual intent matching + stop-word-stripped /
        // CJK-bigram closest matches so "describe what you want" works in en/ru/uk/zh-Hant.
        List<Match> intentMatches = RamblerSmartSearch.matchIntents(entries, rawQuery);
        List<String> contentList = RamblerSmartSearch.extractContentTokens(rawQuery);
        String[] closestTokens = !contentList.isEmpty()
                ? contentList.toArray(new String[0])
                : tokens;
        // One real word can be left of several, as in "please kubernetes".
        List<Match> closest = (tokens.length > 1 || closestTokens.length > 1
                || RamblerSmartSearch.containsCjk(query))
                ? findClosest(entries, closestTokens)
                : Collections.<Match>emptyList();

        if (!intentMatches.isEmpty()) {
            List<Match> merged = mergeMatches(intentMatches, closest);
            return new Result(merged, false, true);
        }
        if (!closest.isEmpty()) {
            return new Result(closest, false, false);
        }
        return new Result(Collections.<Match>emptyList(), false, false);
    }

    private static List<Match> mergeMatches(List<Match> primary, List<Match> secondary) {
        final int intentPriorityFloor = 100_000;
        Map<Entry, Match> byEntry = new LinkedHashMap<Entry, Match>();
        for (Match m : primary) {
            byEntry.put(m.entry, new Match(
                    m.entry, m.shown, m.shownIsFromInside, intentPriorityFloor + m.score));
        }
        for (Match m : secondary) {
            Match existing = byEntry.get(m.entry);
            if (existing == null) {
                byEntry.put(m.entry, m);
            } else {
                // Boost entries confirmed by both intent matching and token overlap
                byEntry.put(m.entry, new Match(
                        existing.entry, existing.shown, existing.shownIsFromInside,
                        existing.score + Math.min(80, m.score)));
            }
        }
        List<Match> merged = new ArrayList<Match>(byEntry.values());
        Collections.sort(merged, (a, b) -> Integer.compare(b.score, a.score));
        return merged;
    }

    private static List<Match> find(
            List<Entry> entries, String query, String[] tokens, boolean allowTypos, int needed) {
        List<Match> matches = new ArrayList<>();
        for (Entry entry : entries) {
            Match match = match(entry, query, tokens, allowTypos, needed);
            if (match != null) {
                matches.add(match);
            }
        }
        Collections.sort(matches, (a, b) -> Integer.compare(b.score, a.score));
        return matches;
    }

    /**
     * For "turn off vibration": no setting has all three words, so the rarest word counts most, and
     * only settings close to the best one are kept.
     */
    private static List<Match> findClosest(List<Entry> entries, String[] tokens) {
        Map<Entry, Double> scores = new LinkedHashMap<>();
        for (String token : tokens) {
            List<Match> matches = find(entries, token, new String[]{token}, true, 1);
            for (Match match : matches) {
                double rarity = Math.log(1 + (double) entries.size() / matches.size());
                Double before = scores.get(match.entry);
                scores.put(match.entry, (before == null ? 0 : before)
                        + rarity * rarity * Math.min(match.score, 60));
            }
        }
        double best = 0;
        for (double score : scores.values()) {
            best = Math.max(best, score);
        }
        List<Match> closest = new ArrayList<>();
        for (Map.Entry<Entry, Double> scored : scores.entrySet()) {
            if (scored.getValue() >= best / 2) {
                Match match = match(scored.getKey(), String.join(" ", tokens), tokens, true, 1);
                closest.add(new Match(match.entry, match.shown, match.shownIsFromInside,
                        (int) (scored.getValue() * 10)));
            }
        }
        Collections.sort(closest, (a, b) -> Integer.compare(b.score, a.score));
        return closest;
    }

    private static Match match(
            Entry entry, String query, String[] tokens, boolean allowTypos, int needed) {
        entry.prepare();
        int matched = 0;
        int score = 0;
        List<String> notShown = new ArrayList<>();
        Field visibleSummary = new Field(shorten(entry.summary, EXCERPT_LENGTH));
        for (String token : tokens) {
            int best = entry.titleField.score(token, 60);
            best = Math.max(best, entry.summaryField.score(token, 30));
            best = Math.max(best, entry.labelField.score(token, 5));
            best = Math.max(best, bestScore(entry.hiddenFields, token, 22));
            best = Math.max(best, bestScore(entry.lineFields, token, 20));
            if (best == 0 && allowTypos) {
                best = typoScore(entry, token);
            }
            if (best == 0) {
                continue;
            }
            matched++;
            score += best;
            if (entry.titleField.score(token, 60) == 0 && visibleSummary.score(token, 30) == 0) {
                notShown.add(token);
            }
        }
        if (matched < needed) {
            return null;
        }
        String title = entry.titleField.spaced;
        if (title.equals(" " + query)) {
            score += 200;
        } else if (title.startsWith(" " + query)) {
            score += 120;
        } else if (title.contains(" " + query)) {
            score += 80;
        } else if (title.contains(query)) {
            score += 50;
        } else if (entry.summaryField.spaced.contains(query)) {
            score += 25;
        }
        Field reason = notShown.isEmpty() ? null : reasonFor(entry, notShown, allowTypos);
        return new Match(
                entry,
                reason == null ? entry.summary : excerpt(reason.original, notShown.get(0)),
                reason != null && reason != entry.summaryField,
                score);
    }

    private static int bestScore(List<Field> fields, String token, int whole) {
        int best = 0;
        for (Field field : fields) {
            best = Math.max(best, field.score(token, whole));
            if (best == whole) {
                break;
            }
        }
        return best;
    }

    private static int typoScore(Entry entry, String token) {
        if (entry.titleField.hasTypoOf(token)) {
            return 30;
        }
        if (entry.summaryField.hasTypoOf(token)) {
            return 12;
        }
        for (Field field : entry.hiddenFields) {
            if (field.hasTypoOf(token)) {
                return 8;
            }
        }
        for (Field field : entry.lineFields) {
            if (field.hasTypoOf(token)) {
                return 6;
            }
        }
        return 0;
    }

    /** The text inside the row or its pop-up that has most of the words the user can't see yet. */
    private static Field reasonFor(Entry entry, List<String> tokens, boolean allowTypos) {
        Field best = null;
        int bestCount = 0;
        List<Field> candidates = new ArrayList<>();
        candidates.add(entry.summaryField);
        candidates.addAll(entry.lineFields);
        for (Field field : candidates) {
            int count = 0;
            for (String token : tokens) {
                if (field.score(token, 10) > 0 || allowTypos && field.hasTypoOf(token)) {
                    count++;
                }
            }
            if (count > bestCount) {
                best = field;
                bestCount = count;
            }
        }
        return best;
    }

    /** Things like "★" have no letters to compare, so they are looked up as typed. */
    private static List<Match> findSymbols(List<Entry> entries, String rawQuery) {
        String raw = rawQuery == null ? "" : rawQuery.trim();
        List<Match> matches = new ArrayList<>();
        if (raw.isEmpty()) {
            return matches;
        }
        for (Entry entry : entries) {
            if (entry.title.contains(raw) || entry.summary.contains(raw)) {
                matches.add(new Match(entry, entry.summary, false, 0));
                continue;
            }
            for (String line : entry.lines) {
                if (line.contains(raw)) {
                    matches.add(new Match(entry, excerpt(line, raw), true, 0));
                    break;
                }
            }
        }
        return matches;
    }

    /** True when the texts together contain every word of the query. An empty query fits all. */
    static boolean containsAllWords(String rawQuery, String... texts) {
        String query = normalize(rawQuery);
        StringBuilder all = new StringBuilder();
        for (String text : texts) {
            all.append(text == null ? "" : text).append('\n');
        }
        if (query.isEmpty()) {
            return rawQuery == null || all.toString().contains(rawQuery.trim());
        }
        Field field = new Field(all.toString());
        for (String token : query.split(" ")) {
            if (field.score(token, 10) == 0) {
                return false;
            }
        }
        return true;
    }

    // ---------------------------------------------------------------------
    // Comparing texts
    // ---------------------------------------------------------------------

    /** Lower case, no accents, and only single spaces between words. */
    static String normalize(String text) {
        return normalize(text, null);
    }

    /** Also notes in {@code origins} which character of {@code text} each result character is from. */
    private static String normalize(String text, List<Integer> origins) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        StringBuilder out = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); ) {
            int c = text.codePointAt(i);
            String plain = new String(Character.toChars(c));
            if (c > 127) {
                plain = ACCENTS.matcher(Normalizer.normalize(plain, Normalizer.Form.NFD))
                        .replaceAll("");
            }
            plain = plain.toLowerCase(Locale.ROOT);
            int before = out.length();
            if (isPartOfWord(c)) {
                out.append(plain);
            } else if (before > 0 && out.charAt(before - 1) != ' ') {
                out.append(' ');
            }
            for (int added = before; origins != null && added < out.length(); added++) {
                origins.add(i);
            }
            i += Character.charCount(c);
        }
        return out.toString().trim();
    }

    private static boolean isPartOfWord(int c) {
        int type = Character.getType(c);
        return Character.isLetterOrDigit(c)
                || type == Character.NON_SPACING_MARK
                || type == Character.COMBINING_SPACING_MARK;
    }

    /**
     * Start and end of every part of {@code text} that a query matched, for marking it. With
     * {@code allowTypos}, a word that only resembles the query is marked as a whole.
     */
    static List<int[]> matchedParts(String text, String rawQuery, boolean allowTypos) {
        List<int[]> parts = new ArrayList<>();
        String query = normalize(rawQuery);
        if (text == null || query.isEmpty()) {
            return parts;
        }
        List<Integer> origins = new ArrayList<>();
        String plain = normalize(text, origins);
        StringBuilder joined = new StringBuilder();
        List<Integer> joinedOrigins = new ArrayList<>();
        for (int i = 0; i < plain.length(); i++) {
            if (plain.charAt(i) != ' ') {
                joined.append(plain.charAt(i));
                joinedOrigins.add(origins.get(i));
            }
        }
        for (String token : query.split(" ")) {
            int before = parts.size();
            addParts(parts, text, plain, origins, token);
            if (parts.size() == before && token.length() >= SHORTEST_JOINED_WORD) {
                addParts(parts, text, joined.toString(), joinedOrigins, token);
            }
            if (parts.size() == before && allowTypos) {
                int start = 0;
                for (String word : plain.split(" ")) {
                    if (isTypo(token, word)) {
                        parts.add(part(text, origins, start, start + word.length()));
                    }
                    start += word.length() + 1;
                }
            }
        }
        return parts;
    }

    private static void addParts(
            List<int[]> parts, String text, String plain, List<Integer> origins, String token) {
        for (int at = plain.indexOf(token); at >= 0; at = plain.indexOf(token, at + token.length())) {
            parts.add(part(text, origins, at, at + token.length()));
        }
    }

    private static int[] part(String text, List<Integer> origins, int from, int to) {
        int end = origins.get(to - 1);
        end += Character.charCount(text.codePointAt(end));
        // An accent stored as its own character belongs to the letter before it.
        while (end < text.length() && Character.getType(text.charAt(end)) == Character.NON_SPACING_MARK) {
            end++;
        }
        return new int[]{origins.get(from), end};
    }

    /** The first letter has to be right, or short words match far too much. Also compares with the start of a longer word, for a word that is still being typed. */
    static boolean isTypo(String typed, String word) {
        if (typed.length() < SHORTEST_JOINED_WORD || word.length() < typed.length() - 1
                || typed.charAt(0) != word.charAt(0)) {
            return false;
        }
        int allowed = typed.length() >= 8 ? 2 : 1;
        if (distance(typed, word) <= allowed) {
            return true;
        }
        return word.length() > typed.length()
                && distance(typed, word.substring(0, typed.length())) <= allowed;
    }

    /** Edits between two words, where swapping two neighbouring letters is one edit. */
    private static int distance(String a, String b) {
        int[] beforeLast = new int[b.length() + 1];
        int[] last = new int[b.length() + 1];
        for (int j = 0; j <= b.length(); j++) {
            last[j] = j;
        }
        for (int i = 1; i <= a.length(); i++) {
            int[] row = new int[b.length() + 1];
            row[0] = i;
            for (int j = 1; j <= b.length(); j++) {
                int change = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
                row[j] = Math.min(Math.min(row[j - 1], last[j]) + 1, last[j - 1] + change);
                if (i > 1 && j > 1
                        && a.charAt(i - 1) == b.charAt(j - 2)
                        && a.charAt(i - 2) == b.charAt(j - 1)) {
                    row[j] = Math.min(row[j], beforeLast[j - 2] + 1);
                }
            }
            beforeLast = last;
            last = row;
        }
        return last[b.length()];
    }

    private static String shorten(String text, int length) {
        return text.length() <= length ? text : text.substring(0, length);
    }

    private static String excerpt(String text, String token) {
        if (text.length() <= EXCERPT_LENGTH) {
            return text;
        }
        int at = Math.max(0, text.toLowerCase(Locale.ROOT).indexOf(token));
        int start = Math.max(0, Math.min(at - 24, text.length() - EXCERPT_LENGTH));
        if (start > 0) {
            int space = text.indexOf(' ', start);
            start = space >= 0 && space < at ? space + 1 : start;
        }
        int end = Math.min(text.length(), start + EXCERPT_LENGTH);
        return (start > 0 ? "…" : "") + text.substring(start, end).trim()
                + (end < text.length() ? "…" : "");
    }

    // ---------------------------------------------------------------------
    // Reading a page
    // ---------------------------------------------------------------------

    /** Turns a built page into entries, including rows that are folded away or switched off. */
    static List<Entry> readPage(
            ViewGroup page,
            String section,
            String sectionLabel,
            RamblerUiKit.IconType iconType,
            Map<View, String> keysByRow) {
        PageReader reader = new PageReader(section, sectionLabel, iconType, keysByRow);
        reader.read(page);
        return reader.entries;
    }

    private static final class PageReader {
        final String section;
        final String sectionLabel;
        final RamblerUiKit.IconType iconType;
        final Map<View, String> keysByRow;
        final List<Entry> entries = new ArrayList<>();
        final List<String> headings = new ArrayList<>();
        /** How many of them a row already has. A note after that row belongs to the next one. */
        private int headingsUsed;

        PageReader(String section, String sectionLabel, RamblerUiKit.IconType iconType,
                Map<View, String> keysByRow) {
            this.section = section;
            this.sectionLabel = sectionLabel;
            this.iconType = iconType;
            this.keysByRow = keysByRow;
        }

        void read(ViewGroup parent) {
            boolean isGroup = RamblerUiKit.isCardGroup(parent);
            for (int i = 0; i < parent.getChildCount(); i++) {
                View child = parent.getChildAt(i);
                if (TAG_HEADER.equals(child.getTag())) {
                    headings.subList(0, headingsUsed).clear();
                    headingsUsed = 0;
                    headings.add(textOf(child));
                } else if (TAG_NOTE.equals(child.getTag())) {
                    headings.add(textOf(child));
                } else if (isGroup || child.isClickable() || keysByRow.containsKey(child)) {
                    addRow(child);
                } else if (child instanceof ViewGroup) {
                    if (RamblerUiKit.isCardGroup(child)
                            || TAG_ACTION_BAR.equals(child.getTag())
                            || holdsRows((ViewGroup) child)) {
                        read((ViewGroup) child);
                    } else {
                        addRow(child);
                    }
                } else if (!textOf(child).isEmpty() && !entries.isEmpty()) {
                    // A loose line of help belongs to what is above it.
                    entries.get(entries.size() - 1).addLine(textOf(child));
                }
            }
        }

        private boolean holdsRows(ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                View child = group.getChildAt(i);
                if (RamblerUiKit.isCardGroup(child) || TAG_HEADER.equals(child.getTag())) {
                    return true;
                }
            }
            return false;
        }

        private void addRow(View row) {
            List<TextView> texts = new ArrayList<>();
            collectTexts(row, texts);
            if (texts.isEmpty()) {
                return;
            }
            TextView title = texts.get(0);
            TextView summary = null;
            for (TextView text : texts) {
                if (text != title && isBodyText(text, row)) {
                    summary = text;
                    break;
                }
            }
            Entry entry = new Entry(section, sectionLabel, keysByRow.get(row),
                    textOf(title), summary == null ? "" : textOf(summary), iconType);
            entry.row = row;
            for (TextView text : texts) {
                if (text != title && text != summary) {
                    entry.addLine(textOf(text));
                }
            }
            entry.addLine(RamblerUiKit.readSearchText(row));
            for (String heading : headings) {
                entry.addHidden(heading);
            }
            headingsUsed = headings.size();
            entries.add(entry);
        }

        /** Rows put the title and badge on one line and the summary on a full line of its own. */
        private static boolean isBodyText(TextView text, View row) {
            if (text.isClickable() || !(text.getParent() instanceof ViewGroup)) {
                return false;
            }
            ViewGroup.LayoutParams params = text.getLayoutParams();
            return text.getParent() == row
                    || params != null && params.width == ViewGroup.LayoutParams.MATCH_PARENT;
        }
    }

    private static void collectTexts(View view, List<TextView> out) {
        if (RamblerUiKit.NEW_LABEL_TAG.equals(view.getTag())) {
            return;
        }
        if (view instanceof TextView) {
            if (!normalize(textOf(view)).isEmpty()) {
                out.add((TextView) view);
            }
        } else if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                collectTexts(group.getChildAt(i), out);
            }
        }
    }

    private static String textOf(View view) {
        if (!(view instanceof TextView)) {
            return "";
        }
        CharSequence text = ((TextView) view).getText();
        if (text == null || text.length() == 0) {
            text = ((TextView) view).getHint();
        }
        return text == null ? "" : text.toString().trim();
    }

    // ---------------------------------------------------------------------
    // Adding what the pages don't show
    // ---------------------------------------------------------------------

    static List<Entry> fromCatalog(List<RamblerSettingsCatalog.SettingSearchItem> items) {
        List<Entry> entries = new ArrayList<>();
        for (RamblerSettingsCatalog.SettingSearchItem item : items) {
            entries.add(fromCatalogItem(item));
        }
        return entries;
    }

    private static Entry fromCatalogItem(RamblerSettingsCatalog.SettingSearchItem item) {
        Entry entry = new Entry(item.section, item.sectionLabel, item.key, item.title,
                item.summary, item.iconType);
        entry.fallbackKey = item.fallbackKey;
        entry.addHidden(item.keywords);
        return entry;
    }

    /** Completes the entries read from the pages. */
    static List<Entry> complete(Context context, List<Entry> pageEntries) {
        List<Entry> all = new ArrayList<>(pageEntries);
        List<RamblerSettingsCatalog.SettingSearchItem> english =
                RamblerSettingsCatalog.allSearchableSettings(null);
        for (RamblerSettingsCatalog.SettingSearchItem item
                : RamblerSettingsCatalog.allSearchableSettings(context)) {
            Entry target = byKey(all, item.section, item.key);
            if (target != null) {
                target.iconType = item.iconType;
                target.fallbackKey = item.fallbackKey;
            }
            if (target != null && target.summary.isEmpty()) {
                // A card without a title of its own, such as the row of waveform looks.
                Entry titled = fromCatalogItem(item);
                titled.addLine(target.title);
                titled.lines.addAll(target.lines);
                titled.hiddenTexts.addAll(target.hiddenTexts);
                all.set(all.indexOf(target), titled);
                target = titled;
            } else if (target == null || !target.title.equals(item.title)) {
                target = fromCatalogItem(item);
                all.add(target);
            } else {
                target.addHidden(item.keywords);
                target.addHidden(item.summary);
            }
            for (RamblerSettingsCatalog.SettingSearchItem other : english) {
                if (other.key.equals(item.key)) {
                    target.addHidden(other.title);
                    target.addHidden(other.summary);
                }
            }
        }
        addPopupTexts(context, all);
        addSavedTexts(context, all);
        return all;
    }

    private static void addPopupTexts(Context context, List<Entry> all) {
        Set<String> titles = new LinkedHashSet<>();
        for (Entry entry : all) {
            titles.add(entry.title);
        }
        for (RamblerSettingsPopupTexts.Popup popup : RamblerSettingsPopupTexts.ALL) {
            Entry target = byKey(all, popup.section, popup.key);
            if (target == null) {
                continue;
            }
            for (int id : popup.textIds) {
                String text = withoutPlaceholders(RamblerText.get(context, id));
                if (!titles.contains(text)) {
                    target.addLine(text);
                }
                target.addHidden(withoutPlaceholders(RamblerText.getInLanguage(id, "en")));
            }
        }
        Entry language = byKey(all, null, RamblerSettingsCatalog.KEY_UI_LANGUAGE);
        if (language != null) {
            for (String tag : RamblerText.supportedLanguageTags()) {
                language.addLine(RamblerText.displayNameForLanguageTag(context, tag));
            }
        }
    }

    /** What the user saved. API keys are never read here. */
    private static void addSavedTexts(Context context, List<Entry> all) {
        Entry words = byKey(all, RamblerEnhancementsActivity.SECTION_DICTIONARY, "stored_words");
        List<String> stored = words == null ? null : RamblerMuseStatsBridge.readWords(context);
        if (stored != null) {
            for (String word : stored) {
                words.addLine(word);
            }
        }
        Entry fixes = byKey(all, RamblerEnhancementsActivity.SECTION_DICTIONARY, "learned_fixes");
        if (fixes != null) {
            for (RamblerLearnedFixes.FixRecord record : RamblerLearnedFixes.readRecords(context)) {
                fixes.addLine(record.heard + " → " + record.meant);
            }
        }
        if (byKey(all, RamblerEnhancementsActivity.SECTION_HISTORY, "dictation_history") == null) {
            return;
        }
        List<RamblerTextPipeline.HistoryEntry> history = RamblerTextPipeline.readHistory(context);
        if (!history.isEmpty()) {
            Entry past = new Entry(
                    RamblerEnhancementsActivity.SECTION_HISTORY_LIST,
                    RamblerText.get(context, R.string.rambler_section_history),
                    KEY_HISTORY_TEXT,
                    RamblerText.get(context, R.string.rambler_hist_sec_recent),
                    RamblerText.get(context, R.string.rambler_hist_view_nonempty),
                    RamblerUiKit.IconType.HISTORY);
            for (RamblerTextPipeline.HistoryEntry entry : history) {
                past.addLine(entry.text);
            }
            all.add(past);
        }
    }

    static String withoutPlaceholders(String template) {
        return template == null
                ? ""
                : PLACEHOLDER.matcher(template).replaceAll("…").replace("%%", "%")
                        .replaceAll("[ \\t]+", " ").trim();
    }

    static Entry byKey(List<Entry> entries, String section, String key) {
        for (Entry entry : entries) {
            if (key != null && key.equals(entry.key)
                    && (section == null ? entry.section == null : section.equals(entry.section))) {
                return entry;
            }
        }
        return null;
    }
}
