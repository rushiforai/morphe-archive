package app.mrcool.extension.smartlauncher;

import android.app.AlertDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.provider.Settings;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

public final class HomeScreenAutoLock extends BroadcastReceiver
        implements SharedPreferences.OnSharedPreferenceChangeListener {
    private static final String PREVENT_CHANGES = "PreventChanges";
    private static final String UNLOCKED_AT = "unlockedAt";
    private static final String BOOT_COUNT = "bootCount";
    private static final String ENABLED = "enabled";
    private static final String ALLOW_APP_MENUS_WHILE_LOCKED = "allowAppMenusWhileLocked";
    private static final String TIMEOUT_MINUTES = "timeoutMinutes";
    private static final String LOCK_ON_SCREEN_OFF = "lockOnScreenOff";
    private static HomeScreenAutoLock instance;

    private final SharedPreferences launcherPrefs;
    private final SharedPreferences sessionPrefs;
    private final PowerManager power;
    private final int bootCount;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable timeout = this::checkTimeout;
    private boolean enabled;
    private int timeoutMinutes;
    private boolean lockOnScreenOff;
    private boolean allowAppMenusWhileLocked;
    private long unlockedAt;

    public static void install(Context context, int timeoutMinutes, boolean lockOnScreenOff) {
        instance = new HomeScreenAutoLock(context, timeoutMinutes, lockOnScreenOff);
    }

    public static boolean allowAppMenusWhileLocked() {
        return instance != null && instance.allowAppMenusWhileLocked && instance.isLocked();
    }

    private HomeScreenAutoLock(Context context, int timeoutMinutes, boolean lockOnScreenOff) {
        launcherPrefs = context.getSharedPreferences(context.getPackageName(), Context.MODE_PRIVATE);
        sessionPrefs = context.getSharedPreferences("mrcool_home_screen_auto_lock", Context.MODE_PRIVATE);
        power = context.getSystemService(PowerManager.class);
        this.timeoutMinutes = sessionPrefs.getInt(TIMEOUT_MINUTES, timeoutMinutes);
        this.lockOnScreenOff = sessionPrefs.getBoolean(LOCK_ON_SCREEN_OFF, lockOnScreenOff);
        this.allowAppMenusWhileLocked = sessionPrefs.getBoolean(ALLOW_APP_MENUS_WHILE_LOCKED, false);
        enabled = sessionPrefs.getBoolean(ENABLED, this.timeoutMinutes > 0 || this.lockOnScreenOff);
        bootCount = Settings.Global.getInt(context.getContentResolver(), Settings.Global.BOOT_COUNT, -1);

        IntentFilter filter = new IntentFilter(Intent.ACTION_SCREEN_OFF);
        filter.addAction(Intent.ACTION_SCREEN_ON);
        context.registerReceiver(this, filter);
        launcherPrefs.registerOnSharedPreferenceChangeListener(this);

        unlockedAt = sessionPrefs.getLong(UNLOCKED_AT, -1);
        if (!enabled || isLocked()) {
            endSession();
        } else if (unlockedAt < 0) {
            startSession();
        } else if (this.lockOnScreenOff || sessionPrefs.getInt(BOOT_COUNT, -1) != bootCount) {
            // A new process may have missed screen-off, and elapsed time resets on reboot.
            lock();
        } else {
            checkTimeout();
        }
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        if (!enabled) return;
        if (lockOnScreenOff && Intent.ACTION_SCREEN_OFF.equals(intent.getAction())) {
            lock();
        } else if (Intent.ACTION_SCREEN_ON.equals(intent.getAction())) {
            checkTimeout();
        }
    }

    @Override
    public void onSharedPreferenceChanged(SharedPreferences preferences, String key) {
        if (key != null && !PREVENT_CHANGES.equals(key)) return;

        if (!enabled || isLocked()) {
            endSession();
        } else {
            startSession();
        }
    }

    private void startSession() {
        if (lockOnScreenOff && !power.isInteractive()) {
            lock();
            return;
        }
        unlockedAt = SystemClock.elapsedRealtime();
        sessionPrefs.edit().putLong(UNLOCKED_AT, unlockedAt).putInt(BOOT_COUNT, bootCount).apply();
        checkTimeout();
    }

    private void endSession() {
        handler.removeCallbacks(timeout);
        sessionPrefs.edit().remove(UNLOCKED_AT).remove(BOOT_COUNT).apply();
        unlockedAt = -1;
    }

    private void checkTimeout() {
        handler.removeCallbacks(timeout);
        if (!enabled || timeoutMinutes == 0 || unlockedAt < 0 || isLocked()) return;

        long remaining = unlockedAt + timeoutMinutes * 60_000L - SystemClock.elapsedRealtime();
        if (remaining <= 0) {
            lock();
        } else {
            handler.postDelayed(timeout, remaining);
        }
    }

    private boolean isLocked() {
        try {
            return launcherPrefs.getBoolean(PREVENT_CHANGES, false);
        } catch (ClassCastException legacyValue) {
            return Boolean.parseBoolean(String.valueOf(launcherPrefs.getAll().get(PREVENT_CHANGES)));
        }
    }

    private void lock() {
        if (!isLocked()) {
            launcherPrefs.edit().putBoolean(PREVENT_CHANGES, true).apply();
        }
    }

    private void saveSettings(boolean enabled, int timeoutMinutes, boolean lockOnScreenOff,
                              boolean allowAppMenusWhileLocked) {
        this.enabled = enabled;
        this.timeoutMinutes = timeoutMinutes;
        this.lockOnScreenOff = lockOnScreenOff;
        this.allowAppMenusWhileLocked = allowAppMenusWhileLocked;
        sessionPrefs.edit()
                .putBoolean(ENABLED, enabled)
                .putInt(TIMEOUT_MINUTES, timeoutMinutes)
                .putBoolean(LOCK_ON_SCREEN_OFF, lockOnScreenOff)
                .putBoolean(ALLOW_APP_MENUS_WHILE_LOCKED, allowAppMenusWhileLocked)
                .apply();

        if (!enabled || isLocked()) {
            endSession();
        } else if (unlockedAt < 0) {
            startSession();
        } else {
            checkTimeout();
        }
    }

    private void showSettings(Context context) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        Context theme = builder.getContext();
        int padding = Math.round(24 * theme.getResources().getDisplayMetrics().density);
        int touchHeight = Math.round(48 * theme.getResources().getDisplayMetrics().density);
        LinearLayout form = new LinearLayout(theme);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(padding, 0, padding, padding / 2);
        form.setFocusableInTouchMode(true);

        Switch automatic = new Switch(theme);
        automatic.setText("Auto-lock editing");
        automatic.setMinHeight(touchHeight);
        automatic.setChecked(enabled);
        form.addView(automatic);

        Switch screenOff = new Switch(theme);
        screenOff.setText("Re-lock when the screen turns off");
        screenOff.setMinHeight(touchHeight);
        screenOff.setChecked(lockOnScreenOff);
        form.addView(screenOff);

        EditText minutes = new EditText(theme);
        minutes.setId(View.generateViewId());
        minutes.setInputType(InputType.TYPE_CLASS_NUMBER);
        minutes.setSingleLine(true);
        minutes.setText(Integer.toString(timeoutMinutes));
        TextView label = new TextView(theme);
        label.setText("Re-lock after (minutes)");
        label.setLabelFor(minutes.getId());
        form.addView(label);
        form.addView(minutes);
        TextView help = new TextView(theme);
        help.setText("Set to 0 to turn off the timer.");
        form.addView(help);

        Switch appMenus = new Switch(theme);
        appMenus.setText("Allow app menus while locked");
        appMenus.setMinHeight(touchHeight);
        appMenus.setChecked(allowAppMenusWhileLocked);
        form.addView(appMenus);
        TextView appMenusHelp = new TextView(theme);
        appMenusHelp.setText("Long-press apps on the home screen or in the app drawer. The layout stays locked.");
        form.addView(appMenusHelp);

        screenOff.setEnabled(enabled);
        minutes.setEnabled(enabled);
        automatic.setOnCheckedChangeListener((button, checked) -> {
            screenOff.setEnabled(checked);
            minutes.setEnabled(checked);
            minutes.setError(null);
        });

        ScrollView scroll = new ScrollView(theme);
        scroll.addView(form);
        AlertDialog dialog = builder.setTitle("Auto-lock home screen editing")
                .setView(scroll)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton("Save", null)
                .create();
        dialog.show();
        form.requestFocus();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
            int selectedMinutes = timeoutMinutes;
            if (automatic.isChecked()) {
                try {
                    selectedMinutes = Integer.parseInt(minutes.getText().toString());
                    if (selectedMinutes < 0) throw new NumberFormatException();
                } catch (NumberFormatException invalid) {
                    minutes.setError("Enter a whole number of minutes (0 or more).");
                    minutes.requestFocus();
                    return;
                }
                if (selectedMinutes == 0 && !screenOff.isChecked()) {
                    minutes.setError("Set a timeout or turn on screen-off locking.");
                    minutes.requestFocus();
                    return;
                }
            }
            saveSettings(automatic.isChecked(), selectedMinutes, screenOff.isChecked(),
                    appMenus.isChecked());
            dialog.dismiss();
        });
    }

    // The patch supplies the bridge to the launcher's obfuscated Compose interfaces.
    public static final class SettingsRow {}

    public static final class SettingsAction {
        private final Context context;

        public SettingsAction(Context context) {
            this.context = context;
        }

        public void open() {
            if (instance != null) instance.showSettings(context);
        }
    }

    private static List<Object> insertSettingsRow(List<?> stockRows, Object row) {
        List<Object> rows = new ArrayList<>(stockRows);
        rows.add(3, row);
        return rows;
    }
}
