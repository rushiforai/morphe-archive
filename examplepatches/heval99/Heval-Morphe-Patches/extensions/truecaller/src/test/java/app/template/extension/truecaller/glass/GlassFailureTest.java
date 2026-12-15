package app.template.extension.truecaller.glass;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class GlassFailureTest {

    @Test
    public void startsWithTheGlassRunning() {
        assertFalse(new GlassFailure().isFailed());
    }

    @Test
    public void firstFailureSwitchesToPassThroughAndIsReported() {
        GlassFailure failure = new GlassFailure();
        assertTrue(failure.fail());
        assertTrue(failure.isFailed());
    }

    @Test
    public void laterFailuresAreNotReportedAgainAndStayPassThrough() {
        GlassFailure failure = new GlassFailure();
        failure.fail();
        assertFalse(failure.fail());
        assertFalse(failure.fail());
        assertTrue(failure.isFailed());
    }
}
