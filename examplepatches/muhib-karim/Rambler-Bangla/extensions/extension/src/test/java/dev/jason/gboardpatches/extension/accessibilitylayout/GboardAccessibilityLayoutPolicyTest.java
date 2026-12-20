package dev.jason.gboardpatches.extension.accessibilitylayout;
import org.junit.*;
import static org.junit.Assert.*;
public final class GboardAccessibilityLayoutPolicyTest {
    @Test public void forcesOnlyPkSimulatorAndNeverTheStockSetting() {
        assertEquals(Boolean.TRUE, GboardAccessibilityLayoutPolicy.maybeForce("enable_pk_simulator", Boolean.FALSE, true));
        assertSame(Boolean.FALSE, GboardAccessibilityLayoutPolicy.maybeForce("enable_pk_simulator", Boolean.FALSE, false));
        assertSame(Boolean.FALSE, GboardAccessibilityLayoutPolicy.maybeForce("enable_pk_simulator_setting", Boolean.FALSE, true));
    }
}
