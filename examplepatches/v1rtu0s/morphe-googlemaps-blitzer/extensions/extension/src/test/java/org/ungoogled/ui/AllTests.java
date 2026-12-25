package org.ungoogled.ui;

/**
 * Main JVM test runner for all Google Maps Blitzer.de unit and loopback integration tests.
 */
public final class AllTests {
    private AllTests() {}

    public static void main(String[] args) {
        long start = System.currentTimeMillis();
        try {
            runSuite("BlitzerApiClientTest", 1);
            runSuite("OsmRoadMatcherTest", 2);
            runSuite("TransitAndNavLifecycleTest", 3);
            runSuite("RouteProjectionAndWarningTest", 4);
            long elapsed = System.currentTimeMillis() - start;
            System.out.println("ALL 4 JAVA TEST SUITES PASSED in " + elapsed + " ms");
        } catch (Throwable t) {
            System.err.println("JAVA TEST SUITE FAILED:");
            t.printStackTrace(System.err);
            System.exit(1);
        }
    }

    private static void runSuite(String name, int id) throws Exception {
        long t0 = System.currentTimeMillis();
        switch (id) {
            case 1: BlitzerApiClientTest.runAll(); break;
            case 2: OsmRoadMatcherTest.runAll(); break;
            case 3: TransitAndNavLifecycleTest.runAll(); break;
            case 4: RouteProjectionAndWarningTest.runAll(); break;
            default: throw new IllegalArgumentException("Unknown suite: " + id);
        }
        System.out.println("  PASS: " + name + " (" + (System.currentTimeMillis() - t0) + " ms)");
    }
}
