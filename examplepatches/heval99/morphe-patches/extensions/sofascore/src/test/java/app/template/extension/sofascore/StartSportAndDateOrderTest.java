package app.template.extension.sofascore;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import java.util.Locale;
import org.junit.Test;

public class StartSportAndDateOrderTest {

    @Test
    public void pickReturnsTheChosenSport() {
        assertEquals("tennis", StartSport.pick(s -> s.equals("tennis"), s -> false));
        assertEquals("ice-hockey", StartSport.pick(s -> s.equals("ice-hockey"), s -> false));
    }

    @Test
    public void pickIsStockWithoutChoiceOrWithAHiddenSport() {
        assertNull(StartSport.pick(s -> false, s -> false));
        assertNull(StartSport.pick(s -> s.equals("tennis"), s -> s.equals("tennis")));
    }

    @Test
    public void slugsAreUniqueKnownSports() {
        assertEquals(StartSport.SLUGS.length, java.util.Arrays.stream(StartSport.SLUGS).distinct().count());
    }

    @Test
    public void takeAnswersOnlyOnce() {
        // HevalSettings answers false without an app, so the first answer is stock too.
        assertNull(StartSport.take());
        assertNull(StartSport.take());
    }

    @Test
    public void onlyAStartSportReplacesTheStoredOneAndOnlyOnce() {
        StartSport.chosenByApp();
        assertEquals("football", StartSport.selected("football"));
        assertNull(StartSport.selected(null));
        StartSport.pendingForTests();
        assertNull(StartSport.selected("football"));
        assertEquals("football", StartSport.selected("football"));
        // A notification opened another sport first: that one stays.
        StartSport.pendingForTests();
        StartSport.chosenByApp();
        assertEquals("tennis", StartSport.selected("tennis"));
    }

    @Test
    public void dateOrderChoosesTheLocale() {
        Locale stock = Locale.GERMANY;
        assertSame(stock, DateOrder.choose(false, false, false, stock));
        assertEquals(Locale.UK, DateOrder.choose(true, false, false, stock));
        assertEquals(Locale.US, DateOrder.choose(false, true, false, stock));
        assertEquals("SE", DateOrder.choose(false, false, true, stock).getCountry());
        assertSame(stock, DateOrder.locale(stock));
    }
}
