package app.ch4s3r.extension.oebb;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

public class CoachLayoutLibraryTest {
    private static List<StoredLayout> railjetLayouts() throws Exception {
        List<SeatMapCoach> coaches = SeatMapParser.parse(TestFormations.resource("/oebb/seatmap-rjx186-railjet.json"));
        List<StoredLayout> layouts = new ArrayList<>();
        for (SeatMapCoach coach : coaches) {
            layouts.add(StoredLayout.learnedFrom(coach, CoachPlan.layoutOf(coaches, coach.number), "RJX 186 2026-12-06"));
        }
        return layouts;
    }

    @Test
    public void secondClassCoachWithEightySeatsGetsAnEightySeatSecondClassLayout() throws Exception {
        StoredLayout match = CoachLayoutLibrary.bestMatch(railjetLayouts(), new SeatCapacity(0, 80, 0), 23);

        assertEquals(79, match.seatCount);
        assertEquals("1713", match.layoutId);
    }

    @Test
    public void businessCoachOnlyMatchesALayoutWithBusinessSeats() throws Exception {
        StoredLayout match = CoachLayoutLibrary.bestMatch(railjetLayouts(), new SeatCapacity(32, 0, 6), 27);

        assertEquals("1807", match.layoutId);
    }

    @Test
    public void coachTooDifferentFromEveryKnownLayoutHasNoMatch() throws Exception {
        assertNull(CoachLayoutLibrary.bestMatch(railjetLayouts(), new SeatCapacity(0, 120, 0), 21));
    }

    @Test
    public void storedLayoutSurvivesSerialization() throws Exception {
        StoredLayout layout = railjetLayouts().get(2);

        StoredLayout restored = StoredLayout.fromEntry(layout.toEntry());

        assertEquals(layout.layoutId, restored.layoutId);
        assertEquals(layout.seatCount, restored.seatCount);
        assertEquals(layout.classes, restored.classes);
        assertEquals(layout.plan.seats.size(), restored.plan.seats.size());
    }
}
