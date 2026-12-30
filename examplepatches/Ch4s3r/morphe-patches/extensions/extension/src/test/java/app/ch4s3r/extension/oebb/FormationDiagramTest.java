package app.ch4s3r.extension.oebb;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

public class FormationDiagramTest {
    @Test
    public void reservedCoachIsDrawnInsideSectorD() throws Exception {
        FormationDiagram diagram = FormationDiagram.of(TestFormations.railjetAtViennaPlatform8(), 23);

        FormationDiagram.CoachBox reserved = diagram.coaches.stream()
                .filter(coach -> coach.kind == FormationDiagram.CoachKind.RESERVED_COACH)
                .findFirst().orElseThrow(AssertionError::new);
        FormationDiagram.SectorBox sectorD = diagram.sectors.get(3);
        double reservedMiddle = reserved.startInMeters + reserved.lengthInMeters / 2;

        assertEquals("D", sectorD.name);
        assertTrue(reservedMiddle > sectorD.startInMeters);
        assertTrue(reservedMiddle < sectorD.startInMeters + sectorD.lengthInMeters);
    }

    @Test
    public void locomotivesAreMarkedSoTheyCanBeDrawnDifferently() throws Exception {
        FormationDiagram diagram = FormationDiagram.of(TestFormations.railjetAtViennaPlatform8(), null);

        assertEquals(FormationDiagram.CoachKind.LOCOMOTIVE, diagram.coaches.get(0).kind);
        assertEquals(FormationDiagram.CoachKind.COACH, diagram.coaches.get(1).kind);
    }

    @Test
    public void onlySectorsAlongsideTheTrainAreShown() throws Exception {
        FormationDiagram diagram = FormationDiagram.of(TestFormations.railjetAtViennaPlatform8(), 23);

        assertEquals(diagram.coaches.get(0).startInMeters, diagram.firstMeter, 0.001);
        assertEquals("A", diagram.sectors.get(0).name);
        assertEquals(diagram.firstMeter, diagram.sectors.get(0).startInMeters, 0.001);
    }

    @Test
    public void diagramWidthCoversTheTrainEvenWhenItOverhangsThePlatform() {
        PlatformLayout shortPlatform = new PlatformLayout(
                Arrays.asList(new PlatformSector("A", 40), new PlatformSector("B", 40)),
                10, PlatformLayout.StoppingPointPosition.TOP, true);
        TrainFormation longTrain = new TrainFormation("2", Arrays.asList(
                new Coach(1, 50, false), new Coach(2, 50, false)), shortPlatform);

        FormationDiagram diagram = FormationDiagram.of(longTrain, null);

        assertEquals(10, diagram.firstMeter, 0.001);
        assertEquals(110, diagram.lastMeter, 0.001);
        assertEquals(2, diagram.sectors.size());
    }

    @Test
    public void reservedSeatIsPlacedInsideItsCoachOnThePlatform() throws Exception {
        List<SeatMapCoach> seatMap = SeatMapParser.parse(TestFormations.resource("/oebb/seatmap-rjx186-railjet.json"));
        CoachPlan seat106InCoach35 = CoachPlan.of(seatMap, 35, java.util.Collections.singletonList("106"));
        PlatformLayout platform = new PlatformLayout(
                Arrays.asList(new PlatformSector("A", 100), new PlatformSector("B", 100)),
                0, PlatformLayout.StoppingPointPosition.TOP, true);
        TrainFormation formation = new TrainFormation("4", Arrays.asList(
                new Coach(34, 25, false), new Coach(35, 25, false), new Coach(36, 25, false)), platform);

        FormationDiagram diagram = FormationDiagram.of(formation, 35, seat106InCoach35);

        assertTrue(diagram.reservedSeatInMeters > 25 && diagram.reservedSeatInMeters < 31);
        assertTrue(diagram.nearestDoorInMeters < diagram.reservedSeatInMeters);
        assertTrue(diagram.coachPlanHighXOnRight);
        assertEquals("Door nearest your seat: towards sector A", CoachLocationText.boardingHint(diagram, false));
    }

    @Test
    public void seatLineReadsLikeASentence() {
        assertEquals("Coach 23 · seat 72 (window), 78 (aisle)",
                CoachLocationText.seatLine("Coach 23, accomm. 72 (window), 78 (aisle)", false));
    }

    @Test
    public void describesTheLocationOnThePlatform() {
        CoachLocation location = new CoachLocation("8", "D", "A", 10, 14);

        assertEquals("Platform 8 · Sector D · 10th of 14 coaches from sector A", CoachLocationText.describe(location, false));
        assertEquals("Bahnsteig 8 · Sektor D · 10. von 14 Wagen ab Sektor A", CoachLocationText.describe(location, true));
    }
}
