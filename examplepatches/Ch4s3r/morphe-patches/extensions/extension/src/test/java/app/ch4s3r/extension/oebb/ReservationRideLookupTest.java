package app.ch4s3r.extension.oebb;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.time.LocalDateTime;

public class ReservationRideLookupTest {
    @Test
    public void searchForReservationsOnlyReturnsItsTravelAction() throws Exception {
        assertEquals("abfcf937479df5c2bf11f8bf92857b99",
                ReservationRideLookup.travelActionId(TestFormations.resource("/oebb/booking-travelaction.json")));
    }

    @Test
    public void connectionIsFoundByTrainNumberOrParallelNumberAndDeparture() throws Exception {
        String timetable = TestFormations.resource("/oebb/booking-timetable.json");

        String byParallelNumber = ReservationRideLookup.connectionId(timetable, "67", LocalDateTime.of(2026, 12, 5, 15, 7));
        String byMainNumber = ReservationRideLookup.connectionId(timetable, "13477", LocalDateTime.of(2026, 12, 5, 15, 7));

        assertEquals("b59ab66fd5279890bebb0d1772742edbbdafeb32bc8b5820f63a8df5ef88fa11", byParallelNumber);
        assertEquals(byParallelNumber, byMainNumber);
        assertNull(ReservationRideLookup.connectionId(timetable, "67", LocalDateTime.of(2026, 12, 5, 15, 30)));
    }

    @Test
    public void renumberedTrainIsFoundWhenItIsTheOnlyOneDepartingAtThatMinute() throws Exception {
        String timetable = TestFormations.resource("/oebb/booking-timetable.json");

        String[] match = ReservationRideLookup.timetableConnection(timetable, "999", LocalDateTime.of(2026, 12, 5, 16, 7));

        assertArrayEquals(new String[]{"512275fc8882e19de82ded932962690b2560e88a0ba563f5326feef27e5a9860", "165"}, match);
    }

    @Test
    public void secondClassReservationOfferIsPreferred() throws Exception {
        String[] offer = ReservationRideLookup.reservationOffer(TestFormations.resource("/oebb/booking-offers.json"));

        assertArrayEquals(new String[]{"d6c31ac4991082f264c8a8bb52d6453c", "2"}, offer);
    }

    @Test
    public void reservationDetailsGiveTheStationCodesOfTheReservationSystem() throws Exception {
        ReservationRide ride = ReservationRideLookup.ride(
                TestFormations.resource("/oebb/booking-reservation-details-rjx186.json"), "186");

        assertEquals("RJX", ride.category);
        assertEquals(8100462, ride.fromStation);
        assertEquals(8100100, ride.toStation);
        assertEquals(8300211, ride.originStation);
        assertEquals("2026-12-06T07:24:00+01:00", ride.originDeparture);
    }

    @Test
    public void requestsCarryNoPersonalData() throws Exception {
        String timetable = ReservationRideLookup.timetableRequest(
                TestFormations.resource("/oebb/booking-travelaction.json"), LocalDateTime.of(2026, 12, 6, 11, 57));
        String offers = ReservationRideLookup.offersRequest("connection");

        for (String request : new String[]{timetable, offers}) {
            assertTrue(request.contains("\"type\":\"ADULT\""));
            assertTrue(request.contains("\"cards\":[]"));
            assertFalse(request.contains("firstName"));
            assertFalse(request.contains("birthDate"));
        }
    }

    @Test
    public void timetableSearchUsesTheStationsOfTheTravelAction() throws Exception {
        String timetable = ReservationRideLookup.timetableRequest(
                TestFormations.resource("/oebb/booking-travelaction.json"), LocalDateTime.of(2026, 12, 6, 11, 57));

        assertTrue(timetable.contains("\"travelActionId\":\"abfcf937479df5c2bf11f8bf92857b99\""));
        assertTrue(timetable.contains("\"number\":1150101"));
        assertTrue(timetable.contains("\"datetimeDeparture\":\"2026-12-06T11:57:00.000\""));
    }
}
