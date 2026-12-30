package app.ch4s3r.extension.oebb;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

public class CalendarReservationTest {
    private static final String CALENDAR_INFORMATION = "{\"ridesWithReservations\":[{\"name\":\"RJX 169\","
            + "\"connection\":{\"from\":{\"name\":\"Salzburg Hbf\",\"departure\":\"2026-04-19T20:07:00.000\"}},"
            + "\"reservations\":[{\"reservedPlacesDescriptions\":[{\"de\":\"Wagen 23, Platz 72 (Fenster), 78 (Gang)\","
            + "\"en\":\"Coach 23, accomm. 72 (window), 78 (aisle)\"}]}]}]}";

    @Test
    public void readsCoachAndSeatsOfEachReservedRide() throws Exception {
        List<CalendarReservation> reservations = CalendarReservation.parse(CALENDAR_INFORMATION, "en");

        CalendarReservation reservation = reservations.get(0);
        assertEquals(23, reservation.coachNumber);
        assertEquals(Arrays.asList("72", "78"), reservation.seatNumbers);
        assertEquals("Coach 23, accomm. 72 (window), 78 (aisle)", reservation.description);
    }

    @Test
    public void showsTheGermanTextOnGermanPhones() throws Exception {
        CalendarReservation reservation = CalendarReservation.parse(CALENDAR_INFORMATION, "de").get(0);

        assertEquals("Wagen 23, Platz 72 (Fenster), 78 (Gang)", reservation.description);
    }

    @Test
    public void reservationIsMatchedToTheTicketSectionOfTheSameTrainAndDeparture() throws Exception {
        CalendarReservation reservation = CalendarReservation.parse(CALENDAR_INFORMATION, "en").get(0);

        assertTrue(reservation.belongsTo("RJX 169", "2026-04-19T20:07"));
        assertFalse(reservation.belongsTo("RJX 169", "2026-04-20T20:07"));
        assertFalse(reservation.belongsTo("S1 1", "2026-04-19T22:30"));
    }

    @Test
    public void ticketWithoutReservationHasNoReservedRides() throws Exception {
        assertTrue(CalendarReservation.parse("{\"ridesWithReservations\":[]}", "en").isEmpty());
    }
}
