package app.template.extension.shared.settings;

import android.widget.LinearLayout;

/**
 * Native-themed Morphe settings surface for apps that do not need app-specific
 * runtime controls yet. The palette comes from the host app's own theme and the
 * shared activity draws a matching app bar. Real app-specific toggles can be
 * added later without changing the entry points (launcher shortcut / settings-screen FAB).
 */
public final class HostMorpheSettingsActivity extends MorpheSettingsActivity {

    @Override
    protected void onCreate(android.os.Bundle savedInstanceState) {
        try {
            MorpheSettings.init(this);
        } catch (Throwable ignored) {
            // Fail open: the screen still opens with recovery/about information.
        }
        super.onCreate(savedInstanceState);
    }

    @Override
    protected MorpheTheme theme() {
        return MorpheTheme.fromHostTheme(this);
    }

    @Override
    protected String appTitle() {
        return "Morphe settings";
    }

    @Override
    protected void buildContent(LinearLayout root) {
        String app = hostAppLabel();
        section("Morphe patches");
        note("This is the Morphe settings menu for " + app + ". Compatibility "
                + "changes are applied at patch time; runtime choices appear here "
                + "when the app exposes them.");
        section("Entry points");
        note("Long-press the " + app + " icon in the launcher and choose "
                + "\"Morphe settings\" to open this screen at any time.");
        pauseControl();
        backupControls();
        aboutControls();
    }

    @Override
    protected String aboutText() {
        return "Morphe patches for " + hostAppLabel() + "\n"
                + "Runtime controls, recovery, backup/restore and diagnostics.";
    }

    @Override
    protected void onQuickSetup(String name) {
        // Shared surface currently has no quick-setup presets for this app.
    }

    private String hostAppLabel() {
        try {
            CharSequence label = getApplicationInfo().loadLabel(getPackageManager());
            if (label != null && label.length() > 0) return label.toString();
        } catch (Throwable ignored) {
        }
        return getPackageName();
    }
}
