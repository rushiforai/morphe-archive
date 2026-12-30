package app.template.extension.hevalcontrols.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import app.template.extension.hevalcontrols.Continents;
import app.template.extension.hevalcontrols.HevalSettings;

/** The tree of a list with groups: the order, what an open group shows, and the search. */
public class OptionTreeTest {
    private static final String LIST = "tree.test";

    @Before
    public void names() {
        HevalSettings.setOptionGroupProvider(LIST, new HevalSettings.OptionGroupProvider() {
            @Override
            public String groupOf(String key, String label) {
                return null;
            }

            @Override
            public String groupLabel(String group) {
                return group.equals("football") ? "Football" : group.endsWith("/women") ? "Women" : null;
            }

            @Override
            public String wholeGroupLabel(String group) {
                return group.endsWith("/women") ? "All women's competitions" : null;
            }

            @Override
            public String groupIcon(String group) {
                return null;
            }

            @Override
            public int groupOrder(String group) {
                return group.equals("football") || group.endsWith("/leagues") ? 0 : 1;
            }
        });
    }

    @After
    public void forget() {
        HevalSettings.setOptionGroupProvider(LIST, null);
    }

    private static ListPicker.Option option(String key, String label, String group) {
        return new ListPicker.Option(key, label, null, null, group);
    }

    private static final List<ListPicker.Option> OPTIONS = Arrays.asList(
            option("1", "ATP Paris", "tennis/atp"), option("2", "England · Premier League", "football/leagues"),
            option("3", "England · WSL", "football/women"), option("4", "Old one", null), option("5", "Spain · Liga F", "football/women"));

    private static String text(List<OptionTree.Row> rows) {
        StringBuilder out = new StringBuilder();
        for (OptionTree.Row row : rows) {
            for (int i = 0; i < row.depth; i++) out.append('.');
            out.append(row.type == OptionTree.GROUP ? (row.open ? "- " : "+ ") + row.title : row.type == OptionTree.HEADING ? "# " + row.title : row.option.label);
            out.append('\n');
        }
        return out.toString();
    }

    private static Set<String> open(String... groups) {
        return new HashSet<>(Arrays.asList(groups));
    }

    @Test
    public void aLongFootballGroupFoldsByContinent() {
        List<ListPicker.Option> options = new java.util.ArrayList<>();
        String[] countries = {"England", "Italy", "San Marino", "Brazil", "Morocco", "World"};
        for (String country : countries) {
            for (int i = 1; i <= 3; i++) options.add(new ListPicker.Option(country + i, country + " " + i, null, null, "football/leagues", Continents.place(country)));
        }
        String leagues = "football/leagues";
        assertEquals("- Football\n.- leagues\n..- Europe\n...England 1\n...England 2\n...England 3\n...Italy 1\n...Italy 2\n...Italy 3\n"
                + "...San Marino 1\n...San Marino 2\n...San Marino 3\n..+ South America\n..+ Africa\n..+ International\n",
                text(OptionTree.browse(LIST, options, new HashSet<>(Arrays.asList(leagues, leagues + "/europe")))));
        assertTrue(OptionTree.in(options.get(0), leagues + "/europe"));
        assertTrue(OptionTree.in(options.get(0), leagues));
        assertFalse(OptionTree.in(options.get(9), leagues + "/europe"));
        // A short group and one from a single continent stay flat.
        assertFalse(text(OptionTree.browse(LIST, options.subList(3, 12), Collections.singleton(leagues))).contains("Europe"));
    }

    /** FotMob writes "Timor-Leste (East Timor)"; one name nobody knows must not split Asia. */
    @Test
    public void aContinentOfTheCountryPickerStaysFlat() {
        List<ListPicker.Option> options = new java.util.ArrayList<>();
        for (int i = 0; i < 20; i++) options.add(new ListPicker.Option("A" + i, "Japan " + i, null, null, "asia", Continents.place("Japan")));
        options.add(new ListPicker.Option("X", "Nowhere", null, null, "asia", Continents.place("Nowhere")));
        assertFalse(text(OptionTree.browse(LIST, options, Collections.singleton("asia"))).contains("Other countries"));
    }

    @Test
    public void closedTreeShowsTheTopGroupsWithTheUnsortedLast() {
        assertEquals("+ Football\n+ tennis\n+ Not sorted yet\n", text(OptionTree.browse(LIST, OPTIONS, open())));
    }

    @Test
    public void openGroupsShowTheirItemsAndTheWholeGroupRow() {
        assertEquals("- Football\n.+ leagues\n.- Women\n..All women's competitions\n..England · WSL\n..Spain · Liga F\n+ tennis\n- Not sorted yet\n.Old one\n",
                text(OptionTree.browse(LIST, OPTIONS, open("football", "football/women", ""))));
    }

    @Test
    public void aClosedSportHidesItsOpenKinds() {
        assertEquals("+ Football\n+ tennis\n+ Not sorted yet\n", text(OptionTree.browse(LIST, OPTIONS, open("football/women"))));
    }

    @Test
    public void oneSportIsOpenFromTheStart() {
        assertEquals("- Football\n.+ Women\n", text(OptionTree.browse(LIST, Collections.singletonList(OPTIONS.get(2)), open())));
        // It can be closed and opened again.
        Set<String> open = open();
        OptionTree.toggle(open, OptionTree.browse(LIST, Collections.singletonList(OPTIONS.get(2)), open).get(0));
        assertEquals("+ Football\n", text(OptionTree.browse(LIST, Collections.singletonList(OPTIONS.get(2)), open)));
        OptionTree.toggle(open, OptionTree.browse(LIST, Collections.singletonList(OPTIONS.get(2)), open).get(0));
        assertEquals("- Football\n.+ Women\n", text(OptionTree.browse(LIST, Collections.singletonList(OPTIONS.get(2)), open)));
        assertEquals("", text(OptionTree.browse(LIST, Collections.<ListPicker.Option>emptyList(), open())));
    }

    @Test
    public void searchFindsNamesAndWholeGroups() {
        assertEquals("# Football · leagues\nEngland · Premier League\n# Football · Women\nEngland · WSL\n",
                text(OptionTree.search(LIST, OPTIONS, "england")));
        assertEquals("# Football · Women\nAll women's competitions\nEngland · WSL\nSpain · Liga F\n", text(OptionTree.search(LIST, OPTIONS, "women")));
        assertEquals("", text(OptionTree.search(LIST, OPTIONS, "nothing")));
    }

    @Test
    public void aGroupHoldsItselfAndWhatIsBelowIt() {
        assertTrue(OptionTree.in(OPTIONS.get(1), "football"));
        assertTrue(OptionTree.in(OPTIONS.get(1), "football/leagues"));
        assertFalse(OptionTree.in(OPTIONS.get(1), "foot"));
        assertFalse(OptionTree.in(OPTIONS.get(1), OptionTree.UNSORTED));
        assertTrue(OptionTree.in(OPTIONS.get(3), OptionTree.UNSORTED));
    }
}
