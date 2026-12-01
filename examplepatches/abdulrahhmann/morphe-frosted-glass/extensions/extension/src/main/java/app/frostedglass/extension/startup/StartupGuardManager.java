package app.frostedglass.extension.startup;

import android.app.Activity;
import android.app.Application;
import android.util.TypedValue;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;

import java.util.concurrent.atomic.AtomicBoolean;

import app.frostedglass.extension.hub.UniversalHub;

/**
 * Runtime companion for Universal Disable Boot Auto-Start & Background Trackers (#7).
 * Displays patch-time neutralization stats in its own "Startup" tab in UniversalHub.
 */
@SuppressWarnings("unused")
public final class StartupGuardManager {

    private static final AtomicBoolean INSTALLED = new AtomicBoolean(false);

    private StartupGuardManager() {
    }

    /** Patched at patch time via returnEarly(). */
    public static int getBootPermissionsRemoved() {
        return 0;
    }

    /** Patched at patch time via returnEarly(). */
    public static int getReceiversDisabled() {
        return 0;
    }

    /** Patched at patch time via returnEarly(). */
    public static int getServicesDisabled() {
        return 0;
    }

    public static void install(Application app) {
        if (app == null || !INSTALLED.compareAndSet(false, true)) {
            return;
        }
        UniversalHub.ensureInstalled(app);
        UniversalHub.registerTab(new UniversalHub.TabProvider() {
            @Override
            public String getTabTitle() {
                return "Startup";
            }

            @Override
            public int getOrder() {
                return 30;
            }

            @Override
            public View createContentView(Activity activity, Runnable refreshHub) {
                return buildStartupTab(activity);
            }
        });
    }

    private static View buildStartupTab(Activity activity) {
        float density = activity.getResources().getDisplayMetrics().density;
        int gap = Math.round(10f * density);

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);

        TextView header = new TextView(activity);
        header.setText("Boot Auto-Start & Background Tracker Guard");
        header.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        header.setPadding(0, gap / 2, 0, gap);
        root.addView(header);

        int perms = getBootPermissionsRemoved();
        int receivers = getReceiversDisabled();
        int services = getServicesDisabled();

        TextView stats = new TextView(activity);
        stats.setText(
                "\u2022 Boot permissions stripped: " + perms + "\n"
                        + "\u2022 Boot & analytics receivers disabled: " + receivers + "\n"
                        + "\u2022 Background telemetry services disabled: " + services
        );
        stats.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        stats.setLineSpacing(Math.round(4f * density), 1.0f);
        stats.setPadding(0, 0, 0, gap);
        root.addView(stats);

        TextView note = new TextView(activity);
        note.setText("These components were disabled in AndroidManifest.xml at patch time, so this app cannot auto-start on boot or wake up analytics receivers in the background.");
        note.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        note.setAlpha(0.75f);
        note.setPadding(0, 0, 0, gap);
        root.addView(note);

        Switch buttonSwitch = new Switch(activity);
        buttonSwitch.setText("Show floating controls button");
        buttonSwitch.setChecked(UniversalHub.isShowFloatingButton(activity));
        buttonSwitch.setOnCheckedChangeListener((b, checked) -> UniversalHub.setShowFloatingButton(activity, checked));
        root.addView(buttonSwitch);

        return root;
    }
}
