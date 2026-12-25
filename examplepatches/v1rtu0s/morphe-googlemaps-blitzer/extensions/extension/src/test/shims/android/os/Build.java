package android.os;

/**
 * Minimal Build shim avoiding android.jar Stub! initializer errors on JVM.
 */
public class Build {
    public static final String MANUFACTURER = "Google";
    public static final String MODEL = "Pixel 8";

    public static class VERSION {
        public static final int SDK_INT = 35;
    }

    public static class VERSION_CODES {
        public static final int O = 26;
        public static final int Q = 29;
        public static final int R = 30;
        public static final int S = 31;
        public static final int TIRAMISU = 33;
        public static final int VANILLA_ICE_CREAM = 35;
    }
}
