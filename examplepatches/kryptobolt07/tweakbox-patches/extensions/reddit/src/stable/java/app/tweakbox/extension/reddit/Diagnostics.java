package app.tweakbox.extension.reddit;

/** Stable bundles have no recorder, patch inventory, touch hook or diagnostic controls. */
final class Diagnostics {
    private Diagnostics() {}
    static boolean available() { return false; }
    static boolean enabled() { return false; }
    static void event(String ignored) {}
    static final boolean RECORDING = false;
    static void watch(android.view.View view, String role) {}
    static void delegated(android.view.View view, String role) {}
    static void dialog(android.app.AlertDialog dialog) {}
    static void fill(SettingsPage page, android.widget.LinearLayout list) {}
}
