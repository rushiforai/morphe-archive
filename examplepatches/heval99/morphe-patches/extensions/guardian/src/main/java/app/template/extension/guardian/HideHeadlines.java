package app.template.extension.guardian;

import android.util.Log;

import java.lang.reflect.Field;
import java.util.Iterator;
import java.util.List;

/**
 * "Hide headlines with chosen words". The app's model constructors pass themselves and their list through here, inside out: a
 * column its cards, a row its columns, a collection or list its rows. An owner that loses all of its list here is marked in a
 * field the patch adds to it, and the next one out drops what is marked. So what the server sent empty stays. The model classes and
 * their fields keep their names (the patch checks them), their getters do not.
 */
@SuppressWarnings("unused") // Called from the code the patch inserts.
public final class HideHeadlines {
    private static final ModelField ARTICLE = new ModelField("article");
    private static final ModelField TITLE = new ModelField("title");
    private static final ModelField KICKER = new ModelField("kicker");
    private static final ModelField TRAIL_TEXT = new ModelField("trail_text");
    private static final ModelField THRASHER = new ModelField("thrasher");
    private static final ModelField DESIGN = new ModelField("design");
    private static final ModelField COLUMN_EMPTIED = new ModelField("hevalEmptied");
    private static final ModelField ROW_EMPTIED = new ModelField("hevalEmptied");
    private static final ModelField COLLECTION_EMPTIED = new ModelField("hevalEmptied");

    private static WordMatcher matcher = new WordMatcher(words());

    private HideHeadlines() {}

    /** The patch puts the chosen words here. */
    private static String words() {
        return "";
    }

    static void setWords(String words) {
        matcher = new WordMatcher(words);
    }

    /** The related articles under a card. */
    public static void hideArticles(Object card, List<?> articles) {
        try {
            for (Iterator<?> all = articles.iterator(); all.hasNext(); ) {
                if (isHiddenArticle(all.next())) all.remove();
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            failed(e);
        }
    }

    /** The cards of a column. A card without an article (a puzzle, a podcast, a web card) stays. */
    public static void hideCards(Object column, List<?> cards) {
        try {
            boolean any = false;
            for (Iterator<?> all = cards.iterator(); all.hasNext(); ) {
                if (!isHiddenArticle(ARTICLE.of(all.next()))) continue;
                all.remove();
                any = true;
            }
            if (any && cards.isEmpty()) COLUMN_EMPTIED.set(column, true);
        } catch (ReflectiveOperationException | RuntimeException e) {
            failed(e);
        }
    }

    /** The columns of a row. A row with a web block (thrasher) shows that, whatever its columns hold: it stays as it is. */
    public static void dropEmptyColumns(Object row, List<?> columns) {
        try {
            if (THRASHER.of(row) == null && dropMarked(columns, COLUMN_EMPTIED)) ROW_EMPTIED.set(row, true);
        } catch (ReflectiveOperationException | RuntimeException e) {
            failed(e);
        }
    }

    /** The rows of a list of articles. The list itself always stays. */
    public static void dropEmptyListRows(Object list, List<?> rows) {
        try {
            dropMarked(rows, ROW_EMPTIED);
        } catch (ReflectiveOperationException | RuntimeException e) {
            failed(e);
        }
    }

    /**
     * The rows of a front's collection. A title piece keeps them all: the app draws it from the collection, not from its
     * cards, but only when it has a row.
     */
    public static void dropEmptyRows(Object collection, List<?> rows) {
        try {
            if (!isTitlePiece(collection) && dropMarked(rows, ROW_EMPTIED)) COLLECTION_EMPTIED.set(collection, true);
        } catch (ReflectiveOperationException | RuntimeException e) {
            failed(e);
        }
    }

    /** Whether only the heading of a collection is left. */
    public static boolean isHidden(Object collection) {
        try {
            return (Boolean) COLLECTION_EMPTIED.of(collection);
        } catch (ReflectiveOperationException | RuntimeException e) {
            failed(e);
            return false;
        }
    }

    private static boolean isTitlePiece(Object collection) throws ReflectiveOperationException {
        Object design = DESIGN.of(collection);
        return design instanceof Enum && "COLLECTION_DESIGN_TITLEPIECE".equals(((Enum<?>) design).name());
    }

    private static boolean isHiddenArticle(Object article) throws ReflectiveOperationException {
        WordMatcher words = matcher;
        return article != null && (words.matches((String) TITLE.of(article)) || words.matches((String) KICKER.of(article))
                || words.matches((String) TRAIL_TEXT.of(article)));
    }

    /** True when something was dropped and nothing is left. */
    private static boolean dropMarked(List<?> list, ModelField mark) throws ReflectiveOperationException {
        boolean any = false;
        for (Iterator<?> all = list.iterator(); all.hasNext(); ) {
            if (!(Boolean) mark.of(all.next())) continue;
            all.remove();
            any = true;
        }
        return any && list.isEmpty();
    }

    /** The list stays as the app made it. */
    private static void failed(Exception e) {
        Log.w("HevalHeadlines", "headlines not filtered", e);
    }

    /** A field of a model class, looked up once. One instance serves one class. */
    private static final class ModelField {
        private final String name;
        private volatile Field field;

        ModelField(String name) {
            this.name = name;
        }

        Object of(Object owner) throws ReflectiveOperationException {
            return field(owner).get(owner);
        }

        void set(Object owner, Object value) throws ReflectiveOperationException {
            field(owner).set(owner, value);
        }

        private Field field(Object owner) throws ReflectiveOperationException {
            Field known = field;
            if (known == null) {
                known = owner.getClass().getDeclaredField(name);
                known.setAccessible(true);
                field = known;
            }
            return known;
        }
    }
}
