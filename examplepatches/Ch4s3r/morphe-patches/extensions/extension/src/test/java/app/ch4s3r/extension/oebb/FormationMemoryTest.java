package app.ch4s3r.extension.oebb;

import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import org.junit.Test;

import java.util.Collections;

public class FormationMemoryTest {
    private static final String TRAIN = "live.oebb.at?trainNr=186";

    private static TrainFormation withCoaches() {
        return new TrainFormation("8", Collections.singletonList(new Coach(23, 26, false)), null);
    }

    private static TrainFormation empty() {
        return new TrainFormation("8", Collections.emptyList(), null);
    }

    @Test
    public void aFreshFormationWithSeatingIsShownAndRemembered() {
        FormationMemory memory = new FormationMemory();
        TrainFormation loaded = withCoaches();

        assertSame(loaded, memory.keepLastKnownSeating(TRAIN, loaded));
    }

    @Test
    public void aRefreshThatLoadsNothingKeepsShowingTheLastKnownSeating() {
        FormationMemory memory = new FormationMemory();
        TrainFormation lastKnown = withCoaches();
        memory.keepLastKnownSeating(TRAIN, lastKnown);

        assertSame(lastKnown, memory.keepLastKnownSeating(TRAIN, null));
    }

    @Test
    public void aRefreshThatLoadsAnEmptyTrainDoesNotBlankTheLastKnownSeating() {
        FormationMemory memory = new FormationMemory();
        TrainFormation lastKnown = withCoaches();
        memory.keepLastKnownSeating(TRAIN, lastKnown);

        assertSame(lastKnown, memory.keepLastKnownSeating(TRAIN, empty()));
    }

    @Test
    public void withoutAnyPreviousSeatingThereIsNothingToShowYet() {
        FormationMemory memory = new FormationMemory();

        assertNull(memory.keepLastKnownSeating(TRAIN, null));
        assertNull(memory.recall(TRAIN));
    }

    @Test
    public void recallReturnsTheLastSeatingWithoutForgettingOrChangingIt() {
        FormationMemory memory = new FormationMemory();
        TrainFormation lastKnown = withCoaches();
        memory.keepLastKnownSeating(TRAIN, lastKnown);

        assertSame(lastKnown, memory.recall(TRAIN));
        assertSame(lastKnown, memory.recall(TRAIN));
    }
}
