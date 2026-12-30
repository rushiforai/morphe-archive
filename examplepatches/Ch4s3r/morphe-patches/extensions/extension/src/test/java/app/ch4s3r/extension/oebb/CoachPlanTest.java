package app.ch4s3r.extension.oebb;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class CoachPlanTest {
    private static List<SeatMapCoach> railjet() throws Exception {
        return SeatMapParser.parse(TestFormations.resource("/oebb/seatmap-rjx186-railjet.json"));
    }

    private static List<SeatMapCoach> kiss() throws Exception {
        return SeatMapParser.parse(TestFormations.resource("/oebb/seatmap-ic645-kiss.json"));
    }

    @Test
    public void railjetCoachHasDoorsAtBothEndsUnlessTheEndIsAnOpenGangway() throws Exception {
        SeatMapCoach coach35 = railjet().stream().filter(coach -> coach.number == 35).findFirst().orElseThrow(AssertionError::new);
        SeatMapCoach coach31 = railjet().stream().filter(coach -> coach.number == 31).findFirst().orElseThrow(AssertionError::new);

        assertEquals(2, coach35.doorPositions.size());
        assertEquals(1, coach31.doorPositions.size());
    }

    @Test
    public void bothSeatMapFormatsMarkLuggageRacksAndTables() throws Exception {
        for (List<SeatMapCoach> train : Arrays.asList(railjet(), kiss())) {
            long luggageRacks = train.stream().flatMap(coach -> coach.features.stream())
                    .filter(feature -> feature.kind == SeatMapCoach.FeatureKind.LUGGAGE).count();
            long tables = train.stream().flatMap(coach -> coach.features.stream())
                    .filter(feature -> feature.kind == SeatMapCoach.FeatureKind.TABLE).count();

            assertTrue(luggageRacks > 0);
            assertTrue(tables > 0);
        }
    }

    @Test
    public void luggageRacksSurviveTheStore() throws Exception {
        CoachPlan plan = CoachPlan.of(railjet(), 35, Collections.singletonList("106"));

        CoachPlan restored = CoachPlan.fromEntry(plan.toEntry());

        assertTrue(restored.features.stream().anyMatch(feature -> feature.kind == SeatMapCoach.FeatureKind.LUGGAGE));
    }

    @Test
    public void kissCoachDoorsComeFromTheEntryElements() throws Exception {
        SeatMapCoach coach1 = kiss().get(0);

        assertEquals(1, coach1.number);
        assertEquals(2, coach1.doorPositions.size());
        assertTrue(coach1.widthInLayoutUnits > 0);
    }

    @Test
    public void seatNearTheVestibuleIsAtTheEndAwayFromTheNextCoach() throws Exception {
        CoachPlan seat106 = CoachPlan.of(railjet(), 35, Collections.singletonList("106"));
        CoachPlan seat14 = CoachPlan.of(railjet(), 35, Collections.singletonList("14"));

        assertEquals(36, seat106.neighbourCoachNumber);
        assertTrue(seat106.fractionTowardsNeighbour(seat106.firstReservedSeat().centerX()) < 0.25);
        assertTrue(seat14.fractionTowardsNeighbour(seat14.firstReservedSeat().centerX()) > 0.75);
    }

    @Test
    public void lastCoachIsMeasuredTowardsThePreviousCoach() throws Exception {
        List<SeatMapCoach> coaches = railjet();
        SeatMapCoach lastCoach = coaches.get(coaches.size() - 1);
        String anySeat = lastCoach.seats.keySet().iterator().next();

        CoachPlan plan = CoachPlan.of(coaches, lastCoach.number, Collections.singletonList(anySeat));

        assertEquals(coaches.get(coaches.size() - 2).number, plan.neighbourCoachNumber);
        assertFalse(plan.highXTowardsNeighbour);
    }

    @Test
    public void unknownSeatHasNoPlan() throws Exception {
        assertNull(CoachPlan.of(railjet(), 35, Collections.singletonList("999")));
    }

    @Test
    public void storedPlanSurvivesSerialization() throws Exception {
        CoachPlan plan = CoachPlan.of(railjet(), 35, Arrays.asList("106", "104"));

        CoachPlan restored = CoachPlan.fromEntry(plan.toEntry());

        assertEquals(35, restored.coachNumber);
        assertEquals(plan.seats.size(), restored.seats.size());
        assertEquals(Arrays.asList("106", "104"), restored.reservedSeats);
        assertEquals(plan.doorPositions, restored.doorPositions);
    }

    @Test
    public void storedPlanMarksAllReservedSeatsOfTheSameCoach() throws Exception {
        CoachPlan stored = CoachPlan.of(railjet(), 35, Collections.singletonList("106"));

        CoachPlan withBothSeats = stored.withReservedSeats(Arrays.asList("106", "104", "999"));

        assertEquals(Arrays.asList("106", "104"), withBothSeats.reservedSeats);
    }

    @Test
    public void railjetLayoutLearnedFromOneTrainFitsTheSamePositionInAnotherSet() throws Exception {
        CoachPlan coach33Layout = CoachPlan.layoutOf(railjet(), 33);

        CoachPlan coach23 = coach33Layout.forCoach(23).withReservedSeats(Collections.singletonList("45"));

        assertEquals(23, coach23.coachNumber);
        assertEquals(24, coach23.neighbourCoachNumber);
        assertEquals(Collections.singletonList("45"), coach23.reservedSeats);
    }
}
