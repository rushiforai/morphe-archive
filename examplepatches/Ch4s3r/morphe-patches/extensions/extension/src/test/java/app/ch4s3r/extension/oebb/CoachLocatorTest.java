package app.ch4s3r.extension.oebb;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

public class CoachLocatorTest {
    @Test
    public void reservedCoachIsFoundInItsPlatformSectorWithItsPositionFromSectorA() throws Exception {
        TrainFormation formation = TestFormations.railjetAtViennaPlatform8();

        CoachLocation location = CoachLocator.locate(formation, 23);

        assertEquals("8", location.platformName);
        assertEquals("D", location.sectorName);
        assertEquals("A", location.firstSectorName);
        assertEquals(10, location.position);
        assertEquals(14, location.coachCount);
    }

    @Test
    public void locomotivesAreNotCountedAsCoaches() throws Exception {
        CoachLocation firstCoach = CoachLocator.locate(TestFormations.railjetAtViennaPlatform8(), 31);

        assertEquals(1, firstCoach.position);
        assertEquals("A", firstCoach.sectorName);
    }

    @Test
    public void trainDepartingBackwardsIsCountedFromTheOtherEnd() {
        PlatformLayout platform = new PlatformLayout(
                Arrays.asList(new PlatformSector("A", 50), new PlatformSector("B", 50)),
                0, PlatformLayout.StoppingPointPosition.TOP, false);
        TrainFormation formation = new TrainFormation("3", Arrays.asList(
                new Coach(1, 25, false), new Coach(2, 25, false), new Coach(3, 25, false), new Coach(4, 25, false)),
                platform);

        CoachLocation location = CoachLocator.locate(formation, 1);

        assertEquals(4, location.position);
        assertEquals("A", location.sectorName);
    }

    @Test
    public void withoutPlatformDataOnlyThePositionInTheTrainIsKnown() {
        TrainFormation formation = new TrainFormation("", Arrays.asList(
                new Coach(0, 19, true), new Coach(11, 26, false), new Coach(12, 26, false)), null);

        CoachLocation location = CoachLocator.locate(formation, 12);

        assertNull(location.sectorName);
        assertEquals(2, location.position);
        assertEquals(2, location.coachCount);
    }

    @Test
    public void coachMissingFromTheFormationHasNoLocation() {
        TrainFormation formation = new TrainFormation("1", Collections.singletonList(new Coach(11, 26, false)), null);

        assertNull(CoachLocator.locate(formation, 99));
    }
}
