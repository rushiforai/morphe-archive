package android.app;

/**
 * JVM ActivityThread shim providing currentApplication() for Shapes.appContext().
 */
public final class ActivityThread {
    private static volatile Application testApp;

    private ActivityThread() {}

    public static void setTestApplication(Application app) {
        testApp = app;
    }

    public static Application currentApplication() {
        return testApp;
    }
}
