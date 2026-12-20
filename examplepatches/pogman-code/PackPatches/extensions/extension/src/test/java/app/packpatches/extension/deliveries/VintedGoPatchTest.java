package app.packpatches.extension.deliveries;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.util.Locale;
import java.util.TimeZone;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class VintedGoPatchTest {
    private TimeZone timeZone;

    @Before
    public void useParisTime() {
        timeZone = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("Europe/Paris"));
    }

    @After
    public void restoreTimeZone() {
        TimeZone.setDefault(timeZone);
    }

    private static String chunk(String data) {
        return "<script>self.__next_f.push([1,\"" + data.replace("\\", "\\\\").replace("\"", "\\\"") + "\"])</script>";
    }

    @Test
    public void readsTheEventsInLocalTime() {
        // The data may be cut anywhere between two chunks.
        String html = "<html>" + chunk("5:{\"pointInfo\":{\"name\":\"Shop\"},\"trackingEvents\":[{\"message\":\"Bordereau d'envoi créé\","
                + "\"timestamp\":\"$D2026-01-15T21:30:00.000Z\",\"metadata\":{}},{\"message\":\"Colis réa")
                + chunk("cheminé\",\"timestamp\":\"$D2026-07-25T13:15:00.000Z\",\"metadata\":{\"address\":\"1 Rue, Ville, FR\"}}]}") + "</html>";
        String[][] events = VintedGoPatch.events(html);
        assertEquals(2, events.length);
        assertArrayEquals(new String[]{"2026-01-15 22:30:00", "Bordereau d'envoi créé", null}, events[0]);
        assertArrayEquals(new String[]{"2026-07-25 15:15:00", "Colis réacheminé", "1 Rue, Ville, FR"}, events[1]);
    }

    @Test
    public void skipsIncompleteEvents() {
        assertEquals(0, VintedGoPatch.events(chunk("\"trackingEvents\":[{\"message\":null,\"timestamp\":\"$D2026-01-15T21:30:00.000Z\"},"
                + "{\"message\":\"x\",\"timestamp\":null}]")).length);
    }

    @Test
    public void unknownParcelHasNoEvents() {
        assertEquals(0, VintedGoPatch.events("<html>" + chunk("no parcel") + "</html>").length);
        assertEquals(0, VintedGoPatch.events(chunk("\"trackingEvents\":[{\"message\":")).length);
        assertEquals(0, VintedGoPatch.events(null).length);
    }

    @Test
    public void linkUsesTheLanguageOrEnglish() {
        assertEquals("https://vintedgo.com/fr/tracking/123", VintedGoPatch.link("123", Locale.FRANCE));
        assertEquals("https://vintedgo.com/en/tracking/123", VintedGoPatch.link("123", Locale.GERMANY));
        assertNull(VintedGoPatch.link("", Locale.FRANCE));
    }

    @Test
    public void readsTheNumberOfALink() {
        assertEquals("1234", VintedGoPatch.trackingNumber("https://vintedgo.com/fr/tracking/1234?country=fr&region=europe"));
        assertEquals("1234", VintedGoPatch.trackingNumber("https://www.vintedgo.com/tracking/1234"));
        assertNull(VintedGoPatch.trackingNumber("https://vintedgo.com/fr/tracking"));
        assertNull(VintedGoPatch.trackingNumber("https://example.com/fr/tracking/1234"));
    }
}
