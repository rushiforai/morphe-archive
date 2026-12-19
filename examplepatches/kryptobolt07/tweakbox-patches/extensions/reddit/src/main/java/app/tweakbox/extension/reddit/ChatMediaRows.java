package app.tweakbox.extension.reddit;

import java.util.ArrayList;
import java.util.List;

/** Reddit Search's two-column media layout. A lone last result keeps one column. */
final class ChatMediaRows {
    static final int MOST = 2;
    private ChatMediaRows() {}

    static final class Row<T> {
        final List<T> cells;
        Row(List<T> items) { cells = new ArrayList<>(items); }
    }

    static <T> List<Row<T>> pack(List<T> items) {
        List<Row<T>> rows = new ArrayList<>((items.size() + MOST - 1) / MOST);
        for (int i = 0; i < items.size(); i += MOST)
            rows.add(new Row<>(items.subList(i, Math.min(items.size(), i + MOST))));
        return rows;
    }

    static int size(int width, int gap) { return Math.max(1, (width - gap) / MOST); }
}
