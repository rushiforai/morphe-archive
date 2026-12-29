/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 */
package app.morphe.extension.pinedrama.settings;

import java.util.ArrayList;
import java.util.List;

/**
 * Which settings a search finds, and in what order. Kept apart from the search page so the
 * matching can be checked against a handful of plain rows, without building eleven pages.
 *
 * <p>A row matches when the folded query (lower case, accents off, see {@link SearchText}) sits
 * anywhere in its folded title, summary or category. A hit on a whole word comes first, each
 * group in page order: "counts" listed Hide verified accounts and Blocked creators, where it
 * sits inside "accounts", above the rows that are about counts. Inside each group a hit in the
 * title comes before one only in the description: "original photos" listed Photo filename, whose
 * description names Download original photos, above that switch. A title typed whole comes before
 * all of them: "default playback speed" listed Use a default playback speed above the row itself.
 *
 * <p>A row's other name (its English title, in a translated language) isn't on the screen, so the
 * rows found only by it come after every row whose own text has the query: "arch" in German listed
 * eight rows for the "search" in their English names above Archiv ausblenden.
 */
public final class SearchMatch {
    private SearchMatch() {
    }

    /** What the ranking reads from one row, both already passed through {@link SearchText#normalize}. */
    public interface Row {
        /** The title, summary, category and any keywords, folded. */
        String searchedText();

        /** The title alone, folded. */
        String titleText();

        /** The names the row answers to without showing them, folded, one per line, or "" when it has none. */
        String otherNameText();
    }

    /** Whether {@code name} is one of the lines of {@code names}, both folded. */
    public static boolean isOneOf(String names, String name) {
        if (names == null || name == null || name.isEmpty()) return false;
        for (int start = 0; start <= names.length(); ) {
            int end = names.indexOf('\n', start);
            if (end < 0) end = names.length();
            if (end - start == name.length() && names.startsWith(name, start)) return true;
            start = end + 1;
        }
        return false;
    }

    /** The rows {@code query} finds, best first. A query that folds to nothing finds nothing. */
    public static <T extends Row> List<T> rank(List<T> rows, String query) {
        String folded = SearchText.normalize(query == null ? "" : query);
        List<T> found = new ArrayList<>();
        if (folded.isEmpty()) return found;
        List<T> titleWords = new ArrayList<>();
        List<T> words = new ArrayList<>();
        List<T> insideTitle = new ArrayList<>();
        List<T> inside = new ArrayList<>();
        List<T> wholeOther = new ArrayList<>();
        List<T> otherWords = new ArrayList<>();
        List<T> insideOther = new ArrayList<>();
        for (T row : rows) {
            String searched = row.searchedText();
            if (!searched.contains(folded)) {
                String other = row.otherNameText();
                if (isOneOf(other, folded)) wholeOther.add(row);
                else if (SearchText.containsWord(other, folded)) otherWords.add(row);
                else if (other.contains(folded)) insideOther.add(row);
                continue;
            }
            if (row.titleText().equals(folded)) {
                found.add(row);
            } else if (SearchText.containsWord(searched, folded)) {
                (SearchText.containsWord(row.titleText(), folded) ? titleWords : words).add(row);
            } else {
                (row.titleText().contains(folded) ? insideTitle : inside).add(row);
            }
        }
        found.addAll(titleWords);
        found.addAll(words);
        found.addAll(insideTitle);
        found.addAll(inside);
        found.addAll(wholeOther);
        found.addAll(otherWords);
        found.addAll(insideOther);
        return found;
    }
}
