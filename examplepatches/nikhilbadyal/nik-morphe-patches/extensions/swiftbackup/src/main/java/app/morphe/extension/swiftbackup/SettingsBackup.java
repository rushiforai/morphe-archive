package app.morphe.extension.swiftbackup;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;
import org.json.JSONObject;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.List;

/** Opt-in native settings snapshots; all cloud I/O is delegated to LocalDb's serialized transport. */
public final class SettingsBackup {
    private static final String TAG = "MorpheSettingsBackup";
    private static final String MODEL = "org.swiftapps.swiftbackup.settings.SwiftBackupSettingsHelper$SettingsData";
    private static final String KEY = "morphe_cloud_settings_backup";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    // Pause capture only while inspecting a restore candidate; cancellation must preserve the user's saved opt-in.
    private static volatile boolean restorePending;

    private SettingsBackup() {}

    /** Use an independent preference file so native settings exports do not include backup-control bookkeeping. */
    private static SharedPreferences preferences() throws Exception {
        Context context = (Context) Class.forName("android.app.ActivityThread")
                .getMethod("currentApplication").invoke(null);
        return context.getSharedPreferences("morphe_settings_backup", Context.MODE_PRIVATE);
    }

    /** Capture the same model and Gson configuration as the app's native settings export, off the main thread. */
    private static String capture() throws Exception {
        Object model = Class.forName(MODEL).getConstructor().newInstance();
        String json = AppBridge.toJson(model);
        validateSettings(new JSONObject(json));
        return json;
    }

    /** Reject partial/malformed snapshots before replacing a known-good backup or invoking the native importer. */
    static void validateSettings(JSONObject settings) throws Exception {
        settings.getJSONObject("settings");
        for (String key : new String[]{"favorites", "blacklist"}) {
            if (settings.has(key) && !settings.isNull(key)) settings.getJSONObject(key);
        }
    }

    /** Read the cloud envelope strictly; metadata from another feature must never be imported as app settings. */
    private static JSONObject decode(String raw) throws Exception {
        if (raw == null) throw new IllegalStateException("No saved settings backup was found in this cloud");
        JSONObject backup = new JSONObject(raw);
        if (backup.getInt("version") != 1 || backup.getLong("updatedAt") <= 0) {
            throw new IllegalStateException("Unsupported settings backup");
        }
        JSONObject settings = backup.getJSONObject("settings");
        validateSettings(settings);
        return settings;
    }

    /** Detect changes at each normal cloud tick, including blacklist/favorite edits that bypass Firebase. */
    public static void tick() throws Exception {
        if (!restorePending && preferences().getBoolean("enabled", false)) backup(false);
    }

    /** Only mark a snapshot captured after its journal commit; failed uploads remain pending for the next tick. */
    private static void backup(boolean force) throws Exception {
        String json = capture();
        SharedPreferences prefs = preferences();
        if (force || !json.equals(prefs.getString("lastSnapshot", null))) {
            LocalDb.storeSettingsBackup(json);
            if (!prefs.edit().putString("lastSnapshot", json).commit()) {
                throw new IllegalStateException("Could not save settings backup status");
            }
        }
    }

    /** Keep Android UI operations on the main thread; native export/import and cloud work run in the executor. */
    private static void message(Context context, String text) {
        MAIN.post(() -> Toast.makeText(context, text, Toast.LENGTH_LONG).show());
    }

    /** Use the native importer, which restores settings/favorites/blacklist and then restarts Swift Backup. */
    private static void restore(String snapshot) throws Exception {
        Class<?> model = Class.forName(MODEL);
        Object data = AppBridge.fromJson(decode(snapshot).toString(), model);
        model.getMethod("restore").invoke(data);
    }

    /** Temporarily pause capture during preview, and persist disabling only when the user confirms restoration. */
    private static void requestRestore(Context context) {
        if (restorePending) return;
        restorePending = true;
        try {
            LocalDb.runSettingsTask(() -> {
                try {
                    if (!LocalDb.syncSettingsNow()) throw new IllegalStateException("Connect your cloud and try again");
                    String snapshot = LocalDb.settingsBackup();
                    decode(snapshot);
                    String savedAt = java.text.DateFormat.getDateTimeInstance().format(
                            new java.util.Date(new JSONObject(snapshot).getLong("updatedAt")));
                    MAIN.post(() -> new AlertDialog.Builder(context)
                            .setTitle("Restore saved settings?")
                            .setMessage("This restores the settings snapshot saved on "
                                    + savedAt
                                    + ". App settings, favorites, and blacklist data are restored using Swift Backup's importer, then the app restarts. Automatic backup stays off until you enable it again.")
                            .setNegativeButton("Cancel", null)
                            .setOnDismissListener(dialog -> restorePending = false)
                            .setPositiveButton("Restore", (dialog, which) -> {
                                try {
                                    if (!preferences().edit().putBoolean("enabled", false).commit()) {
                                        throw new IllegalStateException("Could not pause automatic backup");
                                    }
                                    LocalDb.runSettingsTask(() -> {
                                        try { restore(snapshot); }
                                        catch (Exception error) { message(context, "Restore failed: " + error.getMessage()); }
                                    });
                                } catch (Exception error) { restorePending = false; message(context, error.getMessage()); }
                            }).show());
                } catch (Exception error) { restorePending = false; message(context, "Cannot restore settings: " + error.getMessage()); }
            });
        } catch (Exception error) { restorePending = false; message(context, error.getMessage()); }
    }

    /** Present opt-in automatic backup and explicit backup/restore without changing account authentication. */
    private static void show(Context context) {
        try {
            boolean enabled = preferences().getBoolean("enabled", false);
            new AlertDialog.Builder(context)
                    .setTitle("Cloud settings backup")
                    .setMultiChoiceItems(new String[]{"Automatically back up settings"}, new boolean[]{enabled}, (dialog, which, checked) -> {
                        try {
                            if (!preferences().edit().putBoolean("enabled", checked).commit()) {
                                throw new IllegalStateException("Could not save backup option");
                            }
                            // Opting in from Settings must start capture even when Firebase has never attached.
                            if (checked) LocalDb.runSettingsTask(() -> {
                                try { tick(); }
                                catch (Exception error) { message(context, "Automatic capture failed: " + error.getMessage()); }
                            });
                            message(context, checked ? "Automatic settings backup enabled. Current settings replace the saved copy on the next sync." : "Automatic settings backup disabled");
                        } catch (Exception error) { message(context, error.getMessage()); }
                    })
                    .setPositiveButton("Back up now", (dialog, which) -> {
                        try {
                            LocalDb.runSettingsTask(() -> {
                                try {
                                    backup(true);
                                    boolean synced = LocalDb.syncSettingsNow();
                                    message(context, synced ? "Settings backed up to cloud" : "Settings saved locally; waiting for a cloud connection");
                                } catch (Exception error) { message(context, "Backup failed: " + error.getMessage()); }
                            });
                        } catch (Exception error) { message(context, error.getMessage()); }
                    })
                    .setNeutralButton("Restore from cloud", (dialog, which) -> requestRestore(context))
                    .setNegativeButton("Close", null).show();
        } catch (Exception error) { message(context, error.getMessage()); }
    }

    // Indexes into AppBridge.preferenceFields().
    private static final int PREF_KEY = 0, PREF_TITLE = 1, PREF_SUMMARY = 2, PREF_ICON = 3, PREF_ICON_RES = 4,
            PREF_MANAGER = 5, PREF_LISTENER = 6, PREF_PARENT = 7, PREF_HAS_ID = 8, GROUP_CHILDREN = 9;

    /** Finds a member by name in the class hierarchy; androidx members are R8-renamed, so names come from AppBridge. */
    private static Field field(Object target, String name) throws Exception {
        for (Class<?> current = target.getClass(); current != null; current = current.getSuperclass()) {
            try {
                Field field = current.getDeclaredField(name);
                // R8 finalized constructor-only preference fields after removing setters; this new instance is not yet published.
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
            }
        }
        throw new NoSuchFieldException(name + " in " + target.getClass().getName());
    }

    /**
     * Gives the row export_settings' presentation: layout and widget resources, order, the segmented-card flags the
     * settings fragment sets on every row, enabled/visible state. Only primitives are copied, so no list, listener or
     * parent is shared; the id flag stays unset so attaching assigns the row its own stable id.
     */
    private static void copyPresentation(Class<?> preference, Object from, Object to, String idFlag) throws Exception {
        for (Field field : preference.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) || field.getName().equals(idFlag)) continue;
            Class<?> type = field.getType();
            if (type != int.class && type != boolean.class) continue;
            field.setAccessible(true);
            field.set(to, field.get(from));
        }
    }

    /** Attach after native preference construction; retain original register allocation and all existing controls. */
    public static void attach(Object fragment) {
        MAIN.post(() -> {
            try {
                String[] names = AppBridge.preferenceFields();
                Object export = AppBridge.findPreference(fragment, "export_settings");
                if (export == null) return;
                Object parent = field(export, names[PREF_PARENT]).get(export);
                if (parent == null) return;
                List children = (List) field(parent, names[GROUP_CHILDREN]).get(parent);
                for (Object child : children) if (KEY.equals(field(child, names[PREF_KEY]).get(child))) return;
                Method actMethod = fragment.getClass().getMethod("getActivity");
                actMethod.setAccessible(true);
                Context context = (Context) actMethod.invoke(fragment);
                if (context == null) return;
                Class<?> preference = Class.forName("androidx.preference.Preference");
                Object row = preference.getConstructor(Context.class).newInstance(context);

                // Swift Backup renders preference sections inside MaterialCardView cards via preference_segmented;
                // matching export_settings keeps this row inside the card instead of splitting the section.
                copyPresentation(preference, export, row, names[PREF_HAS_ID]);
                field(row, names[PREF_KEY]).set(row, KEY);
                field(row, names[PREF_TITLE]).set(row, "Cloud settings backup");
                field(row, names[PREF_SUMMARY]).set(row, "Automatic backup, back up now, or restore saved settings");

                // Swift Backup's preference adapter checks for "cloud" in the key to give this icon its circular
                // blue badge background and matching tint.
                int iconRes = context.getResources().getIdentifier("ic_cloud_upload", "drawable", context.getPackageName());
                if (iconRes == 0) {
                    iconRes = context.getResources().getIdentifier("ic_cloud_filled", "drawable", context.getPackageName());
                }
                field(row, names[PREF_ICON_RES]).setInt(row, iconRes);
                field(row, names[PREF_ICON]).set(row, null);
                if (iconRes != 0) {
                    try {
                        field(row, names[PREF_ICON]).set(row, context.getDrawable(iconRes));
                    } catch (Throwable ignored) {}
                }

                // Attach to the hierarchy manager so lifecycle and preference ids are managed consistently.
                AppBridge.preferenceAttach(row, field(export, names[PREF_MANAGER]).get(export));
                field(row, names[PREF_PARENT]).set(row, parent);
                Class<?> listener = AppBridge.preferenceClickListener();
                String callback = AppBridge.preferenceClickMethod();
                field(row, names[PREF_LISTENER]).set(row, Proxy.newProxyInstance(listener.getClassLoader(), new Class<?>[]{listener}, (proxy, method, args) -> {
                    if (method.getName().equals(callback)) { show(context); return true; }
                    if (method.getName().equals("hashCode")) return System.identityHashCode(proxy);
                    if (method.getName().equals("equals")) return proxy == args[0];
                    return "Morphe cloud settings backup";
                }));
                children.add(row);
                AppBridge.preferenceHierarchyChanged(export);
            } catch (Exception error) { Log.e(TAG, "Cannot attach cloud settings backup control", error); }
        });
    }
}
