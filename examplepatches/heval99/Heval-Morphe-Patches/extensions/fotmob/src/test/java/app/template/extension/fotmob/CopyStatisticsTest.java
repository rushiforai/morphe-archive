package app.template.extension.fotmob;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import java.lang.reflect.Field;
import java.text.NumberFormat;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import kotlin.jvm.functions.Function1;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import app.template.extension.hevalcontrols.StatsText;

/** The table of FotMob's Stats tab, on stand-ins for its four kinds of rows. */
public class CopyStatisticsTest {
    static class Header {
        final Integer a;
        final String b;

        Header(Integer a, String b) {
            this.a = a;
            this.b = b;
        }
    }

    /** The sub-heading above the expected goals. */
    static final class SubHeader extends Header {
        SubHeader(Integer a) {
            super(a, null);
        }
    }

    static final class Possession {
        final int a = 1;
        final float b = 63.6f, c = 36.4f;
        final NumberFormat d = decimals(0);
    }

    static final class Stat {
        final int a;
        final Number b, c;
        final NumberFormat d;
        final Function1<Integer, String> e;

        Stat(int a, Number b, Number c, NumberFormat d, Function1<Integer, String> e) {
            this.a = a;
            this.b = b;
            this.c = c;
            this.d = d;
            this.e = e;
        }
    }

    static final class Pair {
        final int a = 4;
        final List<Integer> b = Arrays.asList(412, 480), c = Arrays.asList(98, 151);

        String text(List<Integer> values) {
            return values.get(0) + " (" + values.get(0) * 100 / values.get(1) + "%)";
        }
    }

    /** A row of the tab that is no statistic. */
    static final class ShotMap {
    }

    private static NumberFormat decimals(int count) {
        NumberFormat format = NumberFormat.getInstance(Locale.US);
        format.setMinimumFractionDigits(count);
        format.setMaximumFractionDigits(count);
        return format;
    }

    /** What the patch would write for these stand-ins. */
    @Before
    public void patched() throws Exception {
        String own = CopyStatisticsTest.class.getName() + "$";
        names(FotMobModels.parse("HeaderRow.class=" + own + "Header;HeaderRow.id=a;HeaderRow.text=b",
                "PossessionRow.class=" + own + "Possession;PossessionRow.title=a;PossessionRow.home=b;PossessionRow.away=c;PossessionRow.format=d",
                "StatRow.class=" + own + "Stat;StatRow.title=a;StatRow.home=b;StatRow.away=c;StatRow.format=d;StatRow.words=e",
                "PairRow.class=" + own + "Pair;PairRow.title=a;PairRow.home=b;PairRow.away=c;PairRow.text=text"));
    }

    @After
    public void stock() throws Exception {
        names(null);
    }

    private static void names(Map<String, String> names) throws Exception {
        Field field = FotMobModels.class.getDeclaredField("names");
        field.setAccessible(true);
        field.set(null, names);
    }

    private static String table(Object... rows) throws Exception {
        StatsText table = new StatsText("Arsenal", "Chelsea", "2-1", "All");
        CopyStatistics.keep("1", Arrays.asList(rows), "ALL");
        CopyStatistics.fill(table, CopyStatistics.shownOf("1").rows, new CopyStatistics.Titles() {
            @Override
            public String of(int id) {
                return new String[] {"Top stats", "Ball possession", "Expected goals (xG)", "Distance", "Accurate passes"}[id];
            }
        });
        return table.text().replace('\u2007', '_');
    }

    @Test
    public void everyKindOfRowIsWrittenLikeItsView() throws Exception {
        assertEquals("Arsenal 2-1 Chelsea\nAll\n\nTop stats\n"
                + "______64% | 36%_____ | Ball possession\n"
                + "_____1.84 | 0.00____ | Expected goals (xG)\n"
                + "412 (85%) | 98 (64%) | Accurate passes\n"
                + "\nRunning\n105 km | 4 | Distance",
                table(new Header(0, null), new Possession(), new ShotMap(), new Stat(2, 1.84f, -1f, decimals(2), null), new Pair(),
                        new Header(null, "Running"), new Stat(3, 105, 4, null, new Function1<Integer, String>() {
                            @Override
                            public String invoke(Integer number) {
                                return number > 9 ? number + " km" : null;
                            }
                        })));
    }

    @Test
    public void aSubHeadingStartsItsOwnGroup() throws Exception {
        assertEquals("Arsenal 2-1 Chelsea\nAll\n\nTop stats\n7 | 4 | Distance\n\nExpected goals (xG)\n2 | 1 | Distance",
                table(new Header(0, null), new Stat(3, 7, 4, null, null), new SubHeader(2), new Stat(3, 2, 1, null, null)));
        CopyStatistics.keep("3", Arrays.<Object>asList(new Header(0, null), new SubHeader(2)), "ALL");
        assertNull("headings alone are no table", CopyStatistics.shownOf("3"));
    }

    @Test
    public void aMissingValueIsADash() throws Exception {
        assertEquals("Arsenal 2-1 Chelsea\nAll\n\n7 | - | Distance", table(new Stat(3, 7, null, null, null)));
    }

    @Test
    public void onlyMatchesWithStatisticsAreKept() {
        CopyStatistics.keep("2", Arrays.<Object>asList(new Header(0, null), new ShotMap()), "ALL");
        assertNull("a heading alone is no table", CopyStatistics.shownOf("2"));
        CopyStatistics.keep("2", Arrays.<Object>asList(new Possession()), "FIRST");
        assertEquals("FIRST", CopyStatistics.shownOf("2").period);
        CopyStatistics.keep("2", Arrays.<Object>asList(new ShotMap()), "SECOND");
        assertNull("a period without statistics does not keep the last one's", CopyStatistics.shownOf("2"));
        assertNull(CopyStatistics.shownOf(null));
    }

    @Test
    public void onlyTheLastFewMatchesAreKept() {
        for (int id = 10; id < 14; id++) CopyStatistics.keep("" + id, Arrays.<Object>asList(new Possession()), "ALL");
        assertNotNull(CopyStatistics.shownOf("10"));
        CopyStatistics.keep("14", Arrays.<Object>asList(new Possession()), "ALL");
        assertNull("the one that was not used for longest", CopyStatistics.shownOf("11"));
        assertNotNull(CopyStatistics.shownOf("10"));
    }
}
