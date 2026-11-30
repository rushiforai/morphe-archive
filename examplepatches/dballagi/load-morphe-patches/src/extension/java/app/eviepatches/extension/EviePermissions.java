package app.eviepatches.extension;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.admin.DevicePolicyManager;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.provider.Settings;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

public final class EviePermissions {
    private static final String LOCATION = EviePreferences.LOCATION_ENABLED;
    private EviePermissions() {}

    public static boolean locationEnabled(Context context) {
        return !offline(context) && EvieAppearance.preferences(context).getBoolean(LOCATION, false);
    }

    static boolean offline(Context context) {
        return !granted(context, Manifest.permission.INTERNET);
    }

    private static boolean granted(Context context, String permission) {
        return context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED;
    }

    private static boolean locationGranted(Context context) {
        return granted(context, Manifest.permission.ACCESS_COARSE_LOCATION)
                || granted(context, Manifest.permission.ACCESS_FINE_LOCATION);
    }

    private static Intent appSettings(Context context) {
        return new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + context.getPackageName()));
    }

    private static void open(Context context, Intent intent) {
        try {
            context.startActivity(intent);
        } catch (ActivityNotFoundException | SecurityException error) {
            Log.e("EviePatches", "Could not open " + intent.getAction(), error);
            Toast.makeText(context, "Could not open this system screen on your device.", Toast.LENGTH_LONG).show();
        }
    }

    public static Intent dialIntent(Context context, Intent intent) {
        if (Intent.ACTION_CALL.equals(intent.getAction()) && intent.getComponent() == null
                && !granted(context, Manifest.permission.CALL_PHONE)) {
            return new Intent(intent).setAction(Intent.ACTION_DIAL);
        }
        return intent;
    }

    public static boolean checkCall(Activity activity, Intent intent) {
        Intent dial = dialIntent(activity, intent);
        if (dial == intent) return true;
        open(activity, dial);
        return false;
    }

    private static void updateLocation(Context context, boolean enabled) {
        try {
            Class<?> type = Class.forName("com.voxel.simplesearchlauncher.api.LocationHandler");
            Object handler = type.getMethod("getInstance").invoke(null);
            if (enabled) {
                if (locationGranted(context)) type.getMethod("updateCurrentLocation").invoke(handler);
                else open(context, appSettings(context));
            } else {
                java.lang.reflect.Method stop = type.getDeclaredMethod("stopUpdates");
                stop.setAccessible(true);
                stop.invoke(handler);
                java.lang.reflect.Field last = type.getDeclaredField("mLastLocation");
                last.setAccessible(true);
                last.set(handler, null);
            }
        } catch (ReflectiveOperationException error) {
            Log.e("EviePatches", "Could not update location access.", error);
            Toast.makeText(context, "Could not update location access. Restart Evie.", Toast.LENGTH_LONG).show();
        }
    }

    private static TextView text(Context context, String value, int size, boolean secondary) {
        TextView text = new TextView(context);
        text.setText(value);
        EvieAppearance.text(text, size, secondary);
        text.setLineSpacing(SizeEditor.dp(context, 3), 1);
        return text;
    }

    private static TextView row(LinearLayout content, String title, Intent intent) {
        Context context = content.getContext();
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(0, SizeEditor.dp(context, 16), 0, SizeEditor.dp(context, 16));
        android.util.TypedValue selectable = new android.util.TypedValue();
        if (!context.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, selectable, true)) {
            throw new IllegalStateException("Missing settings row background.");
        }
        row.setBackgroundResource(selectable.resourceId);
        row.addView(text(context, title, 16, false));
        TextView detail = text(context, "", 14, true);
        detail.setPadding(0, SizeEditor.dp(context, 4), 0, 0);
        row.addView(detail);
        row.setOnClickListener(view -> open(context, intent));
        content.addView(row, new LinearLayout.LayoutParams(-1, -2));
        return detail;
    }

    public static void show(Context context) {
        if (MinimalLauncher.enabled()) {
            MinimalLauncher.privacy(context);
            return;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        Context themed = builder.getContext();
        LinearLayout content = new LinearLayout(themed);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(SizeEditor.dp(context, 24), SizeEditor.dp(context, 8), SizeEditor.dp(context, 24), 0);
        content.addView(text(themed, "No extra permissions are required to launch apps or use the app drawer. "
                + "Access below is optional and can be revoked in Android settings.", 14, true));
        boolean offline = offline(context);
        if (offline) {
            content.addView(text(themed, "Offline build: Evie has no network permission. Telemetry, ads, "
                    + "push messages and crash uploads are disabled. Links opened in other apps use those apps' network access.", 14, true));
        }
        LinearLayout locationRow = new LinearLayout(themed);
        locationRow.setGravity(Gravity.CENTER_VERTICAL);
        locationRow.setPadding(0, SizeEditor.dp(context, 20), 0, SizeEditor.dp(context, 8));
        locationRow.addView(text(themed, "Location features", 16, false), new LinearLayout.LayoutParams(0, -2, 1));
        Switch location = new Switch(themed);
        location.setContentDescription("Enable location features");
        location.setChecked(locationEnabled(context));
        location.setEnabled(!offline);
        locationRow.addView(location);
        content.addView(locationRow);
        content.addView(text(themed, offline ? "Unavailable in offline builds. Weather, nearby search and the online feed are disabled."
                : "Off by default. Enable only for local weather and nearby search. "
                + "Approximate location is sufficient. Home and analytics do not request location.", 14, true));
        TextView locationStatus = row(content, "Location permission", appSettings(context));
        TextView appStatus = row(content, "App permissions", appSettings(context));
        TextView notificationStatus = row(content, "Notification access",
                new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));
        TextView writeStatus = row(content, "Modify system settings",
                new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.parse("package:" + context.getPackageName())));
        TextView adminStatus = row(content, "Device admin", new Intent(Settings.ACTION_SECURITY_SETTINGS));
        content.addView(text(themed, "Local ZIP backups use Android's file picker, not broad storage access. "
                + "Voice search uses your assistant's microphone permission.", 14, true));
        Runnable refresh = () -> {
            locationStatus.setText((offline ? "Blocked by offline mode" : locationEnabled(context) ? "Enabled" : "Off") + " - "
                    + (locationGranted(context) ? "permission granted" : "permission not granted")
                    + "\nOpen App info > Permissions to grant or revoke.");
            appStatus.setText("Contacts: " + (granted(context, Manifest.permission.READ_CONTACTS) ? "granted" : "not granted")
                    + " - optional contact search.\nPhone: "
                    + (granted(context, Manifest.permission.CALL_PHONE) ? "granted" : "not granted")
                    + " - optional direct calls; otherwise opens the dialler.\nFiles and media: optional wallpaper access. "
                    + "Accounts: optional Gmail badges.\nOpen App info > Permissions.");
            String listeners = Settings.Secure.getString(context.getContentResolver(), "enabled_notification_listeners");
            boolean notifications = false;
            if (listeners != null) {
                for (String value : listeners.split(":")) {
                    ComponentName component = ComponentName.unflattenFromString(value);
                    if (component != null && component.getPackageName().equals(context.getPackageName())) notifications = true;
                }
            }
            notificationStatus.setText((notifications ? "Granted" : "Not granted") + " - optional unread badges and previews.");
            writeStatus.setText((Settings.System.canWrite(context) ? "Granted" : "Not granted")
                    + " - optional system-setting gestures.");
            DevicePolicyManager manager = (DevicePolicyManager) context.getSystemService(Context.DEVICE_POLICY_SERVICE);
            boolean admin = manager.isAdminActive(new ComponentName(context.getPackageName(),
                    "com.voxel.simplesearchlauncher.receiver.DeviceAdminReceiverSub"));
            adminStatus.setText((admin ? "Active" : "Not active") + " - optional legacy screen-lock gesture.");
            adminStatus.append("\nManage Device admin apps in Security settings.");
        };
        boolean[] restoring = {false};
        location.setOnCheckedChangeListener((button, checked) -> {
            if (restoring[0]) return;
            if (!EvieAppearance.save(context, EvieAppearance.preferences(context).edit().putBoolean(LOCATION, checked))) {
                restoring[0] = true;
                button.setChecked(locationEnabled(context));
                restoring[0] = false;
                return;
            }
            updateLocation(context, checked);
            refresh.run();
        });
        refresh.run();
        ScrollView scroll = new ScrollView(themed);
        scroll.addView(content);
        AlertDialog dialog = builder.setTitle("Permissions").setView(scroll).setPositiveButton("Close", null).create();
        dialog.setOnShowListener(ignored -> dialog.getWindow().getDecorView().getViewTreeObserver()
                .addOnWindowFocusChangeListener(focused -> { if (focused) refresh.run(); }));
        dialog.show();
    }
}
