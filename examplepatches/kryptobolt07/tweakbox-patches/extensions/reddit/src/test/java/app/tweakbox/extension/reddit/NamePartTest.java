package app.tweakbox.extension.reddit;

import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import org.junit.Test;

public class NamePartTest {
    private static Set<String> chosen(String... names) {
        Set<String> out = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        out.addAll(Arrays.asList(names));
        return out;
    }

    @Test public void onlyWhatANameCouldHoldIsAPart() {
        assertEquals("*lap*", NamePart.of(" r/Lap "));
        assertEquals("*you.tube*", NamePart.of("you.tube"));
        assertNull(NamePart.of("l"));
        assertNull(NamePart.of("two words"));
        assertNull(NamePart.of("a*b"));
    }

    @Test public void partsAndNamesMix() {
        Set<String> chosen = chosen("Cats", "*lap*", "*top*");
        for (String name : Arrays.asList("cats", "LaptopIndia", "laps", "Desktops")) assertTrue(name, NamePart.covers(chosen, name));
        assertFalse(NamePart.covers(chosen, "Dogs"));
        assertFalse("an exact name is no part", NamePart.covers(chosen, "CatsStandingUp"));
        assertFalse(NamePart.covers(chosen(), "Cats"));
    }

    @Test public void theFilterShowsRowsAPartTakesIn() {
        FeedFilter filter = new FeedFilter();
        filter.communities.add("*lap*");
        assertTrue(filter.matches(new FeedFilter.Row("LaptopIndia", "", "", null, null, -1, -1), false));
        assertFalse(filter.matches(new FeedFilter.Row("Cats", "", "", null, null, -1, -1), false));
        assertFalse(filter.isDefault());
    }

    @Test public void thePickerOffersThePartFirst() {
        List<String> all = Arrays.asList("*lap*", "Cats", "LaptopIndia", "Laptops");
        SubredditPicker.Kind kind = SubredditPicker.Kind.COMMUNITY;
        assertSame(all, SubredditPicker.rows(kind, all, false, " "));
        assertEquals(Arrays.asList("*lap*", "LaptopIndia", "Laptops"), SubredditPicker.rows(kind, all, false, "Lap"));
        assertEquals(Arrays.asList("*laptops*", "Laptops"), SubredditPicker.rows(kind, all, true, "laptops"));
        assertEquals(Arrays.asList("*lapt*", "lapt", "LaptopIndia", "Laptops"), SubredditPicker.rows(kind, all, true, "lapt"));
        assertEquals(Collections.emptyList(), SubredditPicker.rows(kind, all, false, "two words"));
    }

    @Test public void buttonsNameThePart() {
        assertEquals("\u201clap\u201d", FilterPills.communityText(Arrays.asList("*lap*")));
        assertEquals("2 selected", FilterPills.communityText(Arrays.asList("*lap*", "Cats")));
        assertEquals("2 subreddits", FilterPills.communityText(Arrays.asList("Cats", "Dogs")));
        assertEquals("Contains \u201clap\u201d", SubredditPicker.Kind.COMMUNITY.label("*lap*"));
    }

    @Test public void redditIsNotAskedForNamesWhenAPartIsOn() {
        PersonalFilters.Selection chosen = PersonalFilters.none("posts")
                .choose(PersonalFilters.COMMUNITY_AXIS, Arrays.asList("Cats", "*lap*"))
                .choose(PersonalFilters.AUTHOR_AXIS, Arrays.asList("Ana"));
        assertEquals("author:\"Ana\"", SearchFilters.terms(chosen, false, false));
    }
}
