package app.template.extension.hevalcontrols;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** The table of "Copy match statistics". {@code _} stands for the figure space the values are padded with. */
public class StatsTextTest {
    private static StatsText table() {
        return new StatsText("Arsenal", "Brighton & Hove Albion", "2-1", "1st half");
    }

    private static String shown(StatsText table) {
        return table.text().replace('\u2007', '_');
    }

    @Test
    public void theValuesAreColumnsAndTheNamesComeLast() {
        StatsText table = table();
        table.group("Match overview");
        table.row("Ball possession", "64%", "36%");
        table.row("Accurate passes", "412/480 (86%)", "98/151 (65%)");
        table.row("Shots from inside the penalty area", "9", "11");
        table.group("Shots");
        table.row("Total shots", "14", "6");
        assertEquals("Arsenal 2-1 Brighton & Hove Albion\n1st half\n\nMatch overview\n"
                + "__________64% | 36%_________ | Ball possession\n"
                + "412/480 (86%) | 98/151 (65%) | Accurate passes\n"
                + "____________9 | 11__________ | Shots from inside the penalty area\n"
                + "\nShots\n14 | 6 | Total shots", shown(table));
    }

    @Test
    public void aMissingValueIsADash() {
        StatsText table = table();
        table.row("Big chances", "12", null);
        table.row("Saves", " ", "3");
        table.row("Neither side", null, "");
        table.row(null, "1", "2");
        assertEquals("Arsenal 2-1 Brighton & Hove Albion\n1st half\n\n12 | - | Big chances\n_- | 3 | Saves", shown(table));
    }

    @Test
    public void groupsWithoutTitleAreSetApartAndEmptyOnesLeftOut() {
        StatsText table = new StatsText("A", "B", null, null);
        table.group("Empty");
        table.group(null);
        table.row("Corners", "5", "4");
        table.group(" ");
        table.row("Fouls", "10", "8");
        table.group("Empty too");
        assertEquals("A vs B\n\n5 | 4 | Corners\n\n10 | 8 | Fouls", shown(table));
    }

    @Test
    public void nothingToCopyIsNull() {
        assertNull(table().text());
        StatsText nameless = new StatsText("Arsenal", null, "2-1", null);
        nameless.row("Corners", "5", "4");
        assertNull(nameless.text());
        assertFalse(table().copy(null));
    }

    @Test
    public void aLineBreakInTheDataStaysInItsLine() {
        StatsText table = new StatsText("A", "B", null, null);
        table.row("Total\n shots", "1\u00a02", "\t3 ");
        assertEquals("A vs B\n\n1\u00a02 | 3 | Total shots", shown(table));
    }

    @Test
    public void homeStaysOnTheLeftInARightToLeftLine() {
        StatsText table = new StatsText("\u0627\u0644\u0647\u0644\u0627\u0644", "\u0627\u0644\u0646\u0635\u0631", "2-1", null);
        table.row("\u062a\u0633\u062f\u064a\u062f\u0627\u062a", "14", "6");
        table.row("xG", "1.20", "0.80");
        String[] lines = shown(table).split("\n");
        assertEquals("\u200e\u0627\u0644\u0647\u0644\u0627\u0644\u200e 2-1 \u200e\u0627\u0644\u0646\u0635\u0631", lines[0]);
        assertEquals("\u200e__\u200e14\u200e | \u200e6\u200e___\u200e | \u200e\u062a\u0633\u062f\u064a\u062f\u0627\u062a", lines[2]);
        assertEquals("a line without such text has no marks", "1.20 | 0.80 | xG", lines[3]);
        assertTrue(lines.length == 4);
    }
}
