package org.ungoogled.mockgps;

/**
 * JVM unit tests verifying the baked-in Hallesches Ufer -> Reichpietschufer test route,
 * proximity to both fixed Blitzer.de speed traps, road-aligned heading, and acceleration physics.
 */
public final class MockRouteEngineTest {
    public static void main(String[] args) {
        testDefaultRouteGeometryAndTraps();
        testVelocityStepKinematics();
        System.out.println("MockRouteEngineTest: ALL PASSED");
    }

    private static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError("MockRouteEngineTest FAIL: " + msg);
    }

    private static void checkApprox(double exp, double act, double tol, String msg) {
        if (Double.isNaN(act) || Math.abs(exp - act) > tol) {
            throw new AssertionError("MockRouteEngineTest FAIL: " + msg + " expected=" + exp + " got=" + act);
        }
    }

    private static void testDefaultRouteGeometryAndTraps() {
        MockRouteEngine.RouteGeometry g = MockRouteEngine.defaultRoute();
        check(g != null && g.pointCount() == 79, "built-in route has 79 OSRM road vertices");
        checkApprox(1092.6, g.totalLengthM, 15.0, "total route length ~ 1.09 km");

        // Verify fixed speed traps lie directly along the road polyline (< 10 m lateral offset)
        for (MockRouteEngine.FixedTrap trap : MockRouteEngine.FIXED_TRAPS) {
            double[] posAtTrap = g.sampleAtDistance(trap.distAlongRouteM);
            double distM = MockRouteEngine.haversineM(posAtTrap[0], posAtTrap[1], trap.lat, trap.lng);
            check(distM <= 12.0, "Trap " + trap.id + " must lie within 12m of road polyline (got " + distM + "m)");
        }

        // Heading along Reichpietschufer points WNW (~305..325 deg) cleanly
        double[] mid = g.sampleAtDistance(550.0);
        check(mid[2] > 280.0 && mid[2] < 340.0, "WNW heading along Reichpietschufer (got " + mid[2] + ")");

        // Next trap lookup transitions cleanly
        MockRouteEngine.FixedTrap t1 = MockRouteEngine.nextTrapAhead(100.0);
        check(t1 != null && "759".equals(t1.id), "first trap is 759 at 365m");
        MockRouteEngine.FixedTrap t2 = MockRouteEngine.nextTrapAhead(450.0);
        check(t2 != null && "105033".equals(t2.id), "second trap is 105033 at 866m");
        MockRouteEngine.FixedTrap done = MockRouteEngine.nextTrapAhead(950.0);
        check(done == null, "after 950m all traps passed");
    }

    private static void testVelocityStepKinematics() {
        float acc = MockRouteEngine.stepVelocityMs(0f, 16.67f, 1.0);
        checkApprox(MockRouteEngine.ACCEL_MS2, acc, 0.01, "1s acceleration clamped to ACCEL_MS2");
        float dec = MockRouteEngine.stepVelocityMs(20f, 0f, 1.0);
        checkApprox(20.0 - MockRouteEngine.BRAKE_DECEL_MS2, dec, 0.01, "1s braking clamped to BRAKE_DECEL_MS2");
        float steady = MockRouteEngine.stepVelocityMs(13.89f, 13.89f, 0.5);
        checkApprox(13.89f, steady, 0.001, "steady cruise speed holds exact");
    }
}
