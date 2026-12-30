package app.template.extension.guardian;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** With stand-ins that have the fields of the app's models (and the patch's mark), built inside out as the app does. */
public class HideHeadlinesTest {
    private enum Design { COLLECTION_DESIGN_REGULAR, COLLECTION_DESIGN_TITLEPIECE }

    private static class Article {
        private final String title;
        private final String kicker;
        private final String trail_text;

        Article(String title, String kicker, String trailText) {
            this.title = title;
            this.kicker = kicker;
            this.trail_text = trailText;
        }
    }

    private static class Card {
        private final Article article;
        private final List<Article> sublinks;

        Card(Article article, Article... sublinks) {
            List<Article> list = new ArrayList<>(Arrays.asList(sublinks));
            this.article = article;
            HideHeadlines.hideArticles(this, list);
            this.sublinks = list;
        }
    }

    private static class Column {
        public transient boolean hevalEmptied;
        private final List<Card> cards;

        Column(Card... cards) {
            List<Card> list = new ArrayList<>(Arrays.asList(cards));
            HideHeadlines.hideCards(this, list);
            this.cards = list;
        }
    }

    private static class Row {
        public transient boolean hevalEmptied;
        private final Object thrasher;
        private final List<Column> columns;

        Row(Column... columns) {
            this(null, columns);
        }

        Row(Object thrasher, Column... columns) {
            List<Column> list = new ArrayList<>(Arrays.asList(columns));
            this.thrasher = thrasher;
            HideHeadlines.dropEmptyColumns(this, list);
            this.columns = list;
        }
    }

    private static class Collection {
        public transient boolean hevalEmptied;
        private final Design design;
        private final List<Row> rows;

        Collection(Row... rows) {
            this(Design.COLLECTION_DESIGN_REGULAR, rows);
        }

        Collection(Design design, Row... rows) {
            List<Row> list = new ArrayList<>(Arrays.asList(rows));
            this.design = design;
            HideHeadlines.dropEmptyRows(this, list);
            this.rows = list;
        }
    }

    private static Card card(String title) {
        return new Card(new Article(title, null, null));
    }

    private static Row hiddenRow() {
        return new Row(new Column(card("Trump")), new Column(card("Trump again"), card("More Trump")));
    }

    private static Row shownRow() {
        return new Row(new Column(card("Weather")));
    }

    @Before
    public void chooseWords() {
        HideHeadlines.setWords("trump");
    }

    @After
    public void clearWords() {
        HideHeadlines.setWords("");
    }

    @Test
    public void titleKickerAndTrailTextCount() {
        Card title = card("Trump speaks");
        Card kicker = new Card(new Article("Speech", "Donald Trump", null));
        Card trail = new Card(new Article("Speech", null, "What <b>Trump</b> said"));
        Card other = new Card(new Article("Weather", "Rain", "More rain"));
        Card puzzle = new Card(null);
        assertEquals(Arrays.asList(other, puzzle), new Column(title, kicker, other, trail, puzzle).cards);
    }

    @Test
    public void aRelatedArticleGoesWithoutItsCard() {
        Article keep = new Article("Weather", null, null);
        assertEquals(Arrays.asList(keep), new Card(keep, new Article("Trump", null, null), keep).sublinks);
    }

    @Test
    public void aColumnEmptiedHereGoes() {
        Column keep = new Column(card("Weather"));
        assertEquals(Arrays.asList(keep), new Row(new Column(card("Trump")), keep, new Column(card("Trump 2"))).columns);
    }

    @Test
    public void aColumnSentEmptyStays() {
        Column empty = new Column();
        assertEquals(Arrays.asList(empty), new Row(new Column(card("Trump")), empty).columns);

        // With nothing hidden, and beside something hidden.
        Row sentEmpty = new Row(empty);
        assertEquals(Arrays.asList(empty), sentEmpty.columns);
        Collection collection = new Collection(sentEmpty, hiddenRow());
        assertEquals(Arrays.asList(sentEmpty), collection.rows);
        assertFalse(HideHeadlines.isHidden(collection));
    }

    @Test
    public void aRowWithAWebBlockStaysAsItIs() {
        Column empty = new Column();
        Column emptied = new Column(card("Trump"));
        Row web = new Row("web block", empty);
        Row webWithCards = new Row("web block", emptied);
        Row webAlone = new Row("web block");
        assertEquals(Arrays.asList(empty), web.columns);
        assertEquals(Arrays.asList(emptied), webWithCards.columns);
        for (Row row : new Row[] {web, webWithCards, webAlone}) {
            Collection collection = new Collection(row);
            assertEquals(Arrays.asList(row), collection.rows);
            assertFalse(HideHeadlines.isHidden(collection));
        }
    }

    @Test
    public void aRowAndACollectionEmptiedHereGo() {
        Row keep = shownRow();
        Collection some = new Collection(hiddenRow(), keep, hiddenRow());
        assertEquals(Arrays.asList(keep), some.rows);
        assertFalse(HideHeadlines.isHidden(some));

        assertTrue(HideHeadlines.isHidden(new Collection(hiddenRow())));
        assertTrue(HideHeadlines.isHidden(new Collection(hiddenRow(), hiddenRow())));
    }

    @Test
    public void aTitlePieceAlwaysStays() {
        assertFalse("rows without cards", HideHeadlines.isHidden(new Collection(Design.COLLECTION_DESIGN_TITLEPIECE, new Row(new Column()), new Row())));
        assertFalse("no rows", HideHeadlines.isHidden(new Collection(Design.COLLECTION_DESIGN_TITLEPIECE)));
        Collection hidden = new Collection(Design.COLLECTION_DESIGN_TITLEPIECE, hiddenRow());
        assertFalse("its cards are hidden", HideHeadlines.isHidden(hidden));
        assertEquals("the app draws it only with a row", 1, hidden.rows.size());
        assertFalse("sent without rows", HideHeadlines.isHidden(new Collection()));
        assertFalse("sent without cards", HideHeadlines.isHidden(new Collection(new Row(new Column()))));
        assertTrue("no design", HideHeadlines.isHidden(new Collection((Design) null, hiddenRow())));
    }

    @Test
    public void aMix() {
        Row web = new Row("web block", new Column());
        Row sentEmpty = new Row(new Column());
        Row noColumns = new Row();
        Row keep = shownRow();
        Row[] rows = {hiddenRow(), web, sentEmpty, hiddenRow(), noColumns, keep};
        List<Row> left = Arrays.asList(web, sentEmpty, noColumns, keep);
        assertEquals(left, new Collection(rows).rows);

        List<Row> list = new ArrayList<>(Arrays.asList(rows));
        HideHeadlines.dropEmptyListRows(new Object(), list);
        assertEquals(left, list);
        list = new ArrayList<>(Arrays.asList(hiddenRow()));
        HideHeadlines.dropEmptyListRows(new Object(), list);
        assertEquals(Collections.emptyList(), list);
    }

    @Test
    public void withoutAMatchNothingChanges() {
        for (String words : new String[] {"", "budget"}) {
            HideHeadlines.setWords(words);
            Card one = card("Trump");
            Column column = new Column(one, one);
            Column empty = new Column();
            Row row = new Row(column, empty);
            Row emptyRow = new Row(empty);
            Collection collection = new Collection(row, emptyRow);
            assertEquals(Arrays.asList(one, one), column.cards);
            assertEquals(Arrays.asList(column, empty), row.columns);
            assertEquals(Arrays.asList(row, emptyRow), collection.rows);
            assertFalse(HideHeadlines.isHidden(collection));
        }
    }
}
