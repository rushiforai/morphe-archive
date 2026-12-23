package app.template.extension.ninjavpn;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class NinjaFavouritesTest {

    /** Mirrors the public fields read from app.ninjavpn.android.vpn.parcels.Country. */
    public static final class Country {
        public final String f;
        public final boolean G;

        Country(String code) {
            this(code, false);
        }

        Country(String code, boolean pro) {
            this.f = code;
            this.G = pro;
        }

        @Override
        public String toString() {
            return f;
        }
    }

    private static List<Object> countries(String... codes) {
        List<Object> list = new ArrayList<>();
        for (String code : codes) list.add(new Country(code));
        return list;
    }

    private static List<Object> items(Object... values) {
        return new ArrayList<>(Arrays.asList(values));
    }

    private static boolean country(Object item) {
        return item instanceof Country;
    }

    private static boolean panel(Object item, String name) {
        return item instanceof String && item.equals(name);
    }

    // --------------------------------------------------------------- parsing

    @Test
    public void parsesNormalisesDeduplicatesAndRejectsGarbage() {
        assertEquals(
                Arrays.asList("US", "DE", "LK"),
                NinjaFavourites.parseCodes(" us, de,US,,lk , 1A, X "));
        assertEquals(new ArrayList<>(), NinjaFavourites.parseCodes(null));
    }

    @Test
    public void serialisesInCanonicalOrder() {
        assertEquals("US,DE", NinjaFavourites.serialiseCodes(Arrays.asList("us", "DE", "US")));
        assertEquals("", NinjaFavourites.serialiseCodes(null));
    }

    // ---------------------------------------------------------------- pinning

    @Test
    public void movesFavouriteToFront() {
        List<Object> list = countries("US", "DE", "LK");
        NinjaFavourites.pinCountry(list, "lk");
        assertEquals("[LK, US, DE]", list.toString());
    }

    @Test
    public void leavesOrderWhenFavouriteIsAbsent() {
        List<Object> list = countries("US", "DE");
        NinjaFavourites.pinCountry(list, "JP");
        assertEquals("[US, DE]", list.toString());
    }

    @Test
    public void noFavouriteIsANoOp() {
        List<Object> list = countries("US", "DE");
        NinjaFavourites.pinCountry(list, "");
        NinjaFavourites.pinCountry(list, null);
        NinjaFavourites.pinCountry(null, "US");
        assertEquals("[US, DE]", list.toString());
    }

    @Test
    public void alreadyFirstListIsUntouched() {
        List<Object> list = countries("LK", "US");
        Object first = list.get(0);
        NinjaFavourites.pinCountry(list, "LK");
        assertTrue(first == list.get(0));
    }

    @Test
    public void multipleFavouritesKeepSavedOrder() {
        List<Object> list = countries("US", "DE", "LK");
        NinjaFavourites.pinCountries(list, Arrays.asList("DE", "LK"));
        assertEquals("[DE, LK, US]", list.toString());
    }

    // --------------------------------------------------------------- arranged

    @Test
    public void hidesAndPinsWhilePreservingPanelMarkers() {
        List<Object> list = items("CARD", new Country("US"), "GAPS", new Country("DE"), "FOOT");
        NinjaFavourites.arrangeInPlace(
                list,
                Arrays.asList("DE"),
                Arrays.asList("US"),
                NinjaFavouritesTest::country,
                NinjaFavouritesTest::panel);
        assertEquals("[CARD, DE, GAPS, FOOT]", list.toString());
    }

    @Test
    public void pinsSeveralFavouritesAfterCardInSavedOrder() {
        List<Object> list = items(
                "CARD", new Country("US"), new Country("DE"), "GAPS", new Country("LK"), "FOOT");
        NinjaFavourites.arrangeInPlace(
                list,
                Arrays.asList("LK", "DE"),
                new ArrayList<>(),
                NinjaFavouritesTest::country,
                NinjaFavouritesTest::panel);
        assertEquals("[CARD, LK, DE, US, GAPS, FOOT]", list.toString());
    }

    @Test
    public void insertsAfterLeadingDashMarker() {
        List<Object> list = items("CARD", "DASH", new Country("US"), "FOOT");
        NinjaFavourites.arrangeInPlace(
                list,
                Arrays.asList("US"),
                new ArrayList<>(),
                NinjaFavouritesTest::country,
                NinjaFavouritesTest::panel);
        assertEquals("[CARD, DASH, US, FOOT]", list.toString());
    }

    @Test
    public void malformedMarkersDoNotCrash() {
        List<Object> list = items(new Object(), new Country("US"));
        NinjaFavourites.arrangeInPlace(
                list,
                Arrays.asList("US"),
                new ArrayList<>(),
                NinjaFavouritesTest::country,
                NinjaFavouritesTest::panel);
        assertEquals(2, list.size());
    }

    // ------------------------------------------------------------- pro filter

    @Test
    public void removesProServersOnly() {
        List<Object> list = items(
                new Country("US", true), new Country("DE"), "CARD", new Country("LK", true));
        NinjaFavourites.filterProServersInPlace(
                list,
                NinjaFavouritesTest::country,
                item -> ((Country) item).G);
        assertEquals("[DE, CARD]", list.toString());
    }

    @Test
    public void proFilterComposesWithFavourites() {
        List<Object> list = items(
                "CARD", new Country("US", true), new Country("DE"), new Country("LK"), "FOOT");
        NinjaFavourites.arrangeInPlace(
                list,
                Arrays.asList("US", "DE"),
                new ArrayList<>(),
                NinjaFavouritesTest::country,
                NinjaFavouritesTest::panel);
        NinjaFavourites.filterProServersInPlace(
                list,
                NinjaFavouritesTest::country,
                item -> ((Country) item).G);
        assertEquals("[CARD, DE, LK, FOOT]", list.toString());
    }

    @Test
    public void missingProFieldFailsOpen() {
        assertEquals(false, NinjaFavourites.isProCountry(new Object()));
    }
}
