package dalvik.system;

/**
 * Compile-only stub for Android ART's {@code dalvik.system.VMRuntime}.
 * Never packaged into {@code gboard_ui.dex}; provided by Android ART at runtime.
 */
public class VMRuntime {
    public static VMRuntime getRuntime() {
        throw new RuntimeException("Stub!");
    }

    public void setHiddenApiExemptions(String[] signaturePrefixes) {
        throw new RuntimeException("Stub!");
    }
}
