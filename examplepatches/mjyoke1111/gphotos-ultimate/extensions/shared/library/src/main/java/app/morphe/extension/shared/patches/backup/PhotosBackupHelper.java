package app.morphe.extension.shared.patches.backup;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.diagnostics.SafeLog;
import app.morphe.extension.shared.settings.BaseSettings;

@SuppressWarnings("unused")
public class PhotosBackupHelper {
    public static final String BACKUP_TAG = "MORPHE_BACKUP";

    public static void logBackup(String message) {
        try {
            if (BaseSettings.DEBUG.get()) {
                SafeLog.d(BACKUP_TAG, message);
            }
        } catch (Throwable ignored) {}
    }

    public static void logBackupError(String message, Throwable t) {
        try {
            String full = (t != null && t.getMessage() != null)
                    ? message + ": " + t.getMessage()
                    : String.valueOf(message);
            if (t != null) {
                SafeLog.e(BACKUP_TAG, message + ": " + t.getMessage(), t);
            } else {
                SafeLog.e(BACKUP_TAG, message);
            }
            // GPHU: Feed sanitized error into LogBufferManager so Backup Health surfaces real backup errors.
            String safe = app.morphe.extension.shared.diagnostics.DiagnosticRedactor.sanitize(full);
            app.morphe.extension.shared.settings.preference.LogBufferManager.appendToLogBuffer(
                    "E/" + BACKUP_TAG + ": " + safe);
        } catch (Throwable ignored) {}
    }

    public static Object sanitizeLudh(Object ludhObj) {
        return ludhObj;
    }

    public static Object sanitizeLudh(Object ludhObj, Context context) {
        return ludhObj;
    }

    // Bound at patch time by GmsCoreBackup via returnEarly(String)
    private static String getBoundEmailFieldName() { return "a"; }
    private static String getBoundEnabledFieldName() { return "b"; }
    private static String getBoundCellularFieldName() { return "c"; }
    private static String getBoundRoamingFieldName() { return "d"; }
    private static String getBoundSelectiveFieldName() { return "e"; }
    private static String getBoundFoldersFieldName() { return "f"; }

    // Bound at patch time by GmsCoreBackup via returnEarly(String)
    private static String getBoundAccountHandlerClass() { return ""; }
    private static String getBoundAccountHandlerGetIdMethod() { return "d"; }
    private static String getBoundAccountStoreClass() { return ""; }
    private static String getBoundAccountStoreListMethod() { return "h"; }
    private static String getBoundAccountStoreIsValidMethod() { return "p"; }
    private static String getBoundAccountStoreGetAccountMethod() { return "e"; }
    private static String getBoundAccountGetStringMethod() { return "e"; }

    private static Object resolveServiceViaLocator(Context context, String targetClassName) {
        if (context == null || targetClassName == null || targetClassName.isEmpty()) return null;
        String locatorClass = app.morphe.extension.shared.patches.toolkit.ToolkitBindings.getServiceLocatorClass();
        if (locatorClass == null || locatorClass.isEmpty()) return null;
        String locatorMethod = app.morphe.extension.shared.patches.toolkit.ToolkitBindings.getServiceLocatorMethod();
        if (locatorMethod == null || locatorMethod.isEmpty()) locatorMethod = "e";
        try {
            ClassLoader cl = context.getClassLoader();
            Class<?> locClass = cl.loadClass(locatorClass);
            Method getService = locClass.getMethod(locatorMethod, Context.class, Class.class);
            Class<?> targetClass = cl.loadClass(targetClassName);
            return getService.invoke(null, context, targetClass);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static volatile Class<?> sCachedSettingsClass;
    private static volatile Field sEmailField, sEnabledField, sCellularField, sRoamingField, sSelectiveField, sFoldersField;
    private static volatile Constructor<?> sSettingsCtor;

    private static void ensureSettingsReflection(Class<?> uycClass) throws Exception {
        if (sCachedSettingsClass == uycClass && sSettingsCtor != null) {
            return;
        }
        Field f0 = uycClass.getDeclaredField(getBoundEmailFieldName());
        Field f1 = uycClass.getDeclaredField(getBoundEnabledFieldName());
        Field f2 = uycClass.getDeclaredField(getBoundCellularFieldName());
        Field f3 = uycClass.getDeclaredField(getBoundRoamingFieldName());
        Field f4 = uycClass.getDeclaredField(getBoundSelectiveFieldName());
        Field f5 = uycClass.getDeclaredField(getBoundFoldersFieldName());
        f0.setAccessible(true);
        f1.setAccessible(true);
        f2.setAccessible(true);
        f3.setAccessible(true);
        f4.setAccessible(true);
        f5.setAccessible(true);
        Constructor<?> ctor = uycClass.getDeclaredConstructor(
                String.class, boolean.class, boolean.class, boolean.class, boolean.class, Set.class
        );
        ctor.setAccessible(true);
        sEmailField = f0;
        sEnabledField = f1;
        sCellularField = f2;
        sRoamingField = f3;
        sSelectiveField = f4;
        sFoldersField = f5;
        sSettingsCtor = ctor;
        sCachedSettingsClass = uycClass;
    }

    /**
     * Sanitizes GMS Core backup settings (uyc/vci) for MicroG and non-certified devices.
     * When GMS Core returns empty/disabled settings or null selective backup sets,
     * this resolves the configured backup account from Google Photos preferences
     * and guarantees a non-null folder set, preventing NullPointerException and fallback to disabled state.
     */
    public static Object sanitizeGmsBackupSettings(Object gmsSettings, Context context) {
        if (gmsSettings == null) {
            return null;
        }
        try {
            if (context == null) {
                context = Utils.getContext();
            }
            Class<?> uycClass = gmsSettings.getClass();
            ensureSettingsReflection(uycClass);

            String email = (String) sEmailField.get(gmsSettings);
            boolean isBackupEnabled = sEnabledField.getBoolean(gmsSettings);
            boolean cellularPhotos = sCellularField.getBoolean(gmsSettings);
            boolean roaming = sRoamingField.getBoolean(gmsSettings);
            boolean selectiveBackup = sSelectiveField.getBoolean(gmsSettings);
            @SuppressWarnings("unchecked")
            Set<String> folders = (Set<String>) sFoldersField.get(gmsSettings);
            if (folders == null) {
                folders = Collections.emptySet();
            }

            logBackup("[sanitizeGmsBackupSettings] INPUT: email=" + email + ", isBackupEnabled=" + isBackupEnabled + ", cellular=" + cellularPhotos + ", roaming=" + roaming + ", selective=" + selectiveBackup);

            if (context != null) {
                SharedPreferences backupPrefs = context.getSharedPreferences("photos.backup.backup_prefs", Context.MODE_PRIVATE);
                int backupAccountId = backupPrefs.getInt("backup_prefs_account_id", -1);
                SharedPreferences accountsPrefs = context.getSharedPreferences("accounts", Context.MODE_PRIVATE);

                if (email == null || email.trim().isEmpty()) {
                    if (backupAccountId >= 0) {
                        String configuredEmail = accountsPrefs.getString(backupAccountId + ".account_name", null);
                        if (configuredEmail != null && !configuredEmail.trim().isEmpty()) {
                            email = configuredEmail;
                        }
                    } else {
                        int activeKey = accountsPrefs.getInt("key.active-account-key", -1);
                        if (activeKey >= 0) {
                            String activeEmail = accountsPrefs.getString(activeKey + ".account_name", null);
                            if (activeEmail != null && !activeEmail.trim().isEmpty()) {
                                email = activeEmail;
                            }
                        }
                    }
                }

                if (backupAccountId >= 0) {
                    isBackupEnabled = true;
                } else {
                    isBackupEnabled = false;
                }
            }

            Object sanitized = sSettingsCtor.newInstance(email, isBackupEnabled, cellularPhotos, roaming, selectiveBackup, folders);
            final String finalEmail = email;
            final boolean finalEnabled = isBackupEnabled;
            logBackup("[sanitizeGmsBackupSettings] SUCCESS: email=" + finalEmail + ", enabled=" + finalEnabled);
            return sanitized;
        } catch (Throwable t) {
            logBackupError("[sanitizeGmsBackupSettings] Error sanitizing settings", t);
            return gmsSettings;
        }
    }

    public static int resolveRegisteredAccountId(Context context) {
        return resolveRegisteredAccountId(context, null);
    }

    public static int resolveRegisteredAccountId(Context context, int currentId) {
        if (currentId >= 0) {
            return currentId;
        }
        return resolveRegisteredAccountId(context, null);
    }

    public static int resolveRegisteredAccountId(Context context, Object accountStore) {
        if (context == null) {
            context = Utils.getContext();
        }
        if (context == null) return -1;
        try {
            try {
                SharedPreferences backupPrefs = context.getSharedPreferences("photos.backup.backup_prefs", Context.MODE_PRIVATE);
                int backupAccountId = backupPrefs.getInt("backup_prefs_account_id", -1);
                if (backupAccountId >= 0) {
                    logBackup("Resolved active backup account ID from backup_prefs: " + backupAccountId);
                    return backupAccountId;
                }
            } catch (Throwable ignored) {}

            SharedPreferences accountsPrefs = context.getSharedPreferences("accounts", Context.MODE_PRIVATE);
            int activeKey = accountsPrefs.getInt("key.active-account-key", -1);
            if (activeKey >= 0) {
                if (accountStore != null) {
                    try {
                        Method isValidMethod = accountStore.getClass().getMethod(getBoundAccountStoreIsValidMethod(), int.class);
                        Boolean isValid = (Boolean) isValidMethod.invoke(accountStore, activeKey);
                        if (isValid != null && isValid) {
                            logBackup("Resolved registered active account key: " + activeKey);
                            return activeKey;
                        }
                    } catch (Throwable ignored) {
                        logBackup("Resolved active account key from prefs: " + activeKey);
                        return activeKey;
                    }
                } else {
                    logBackup("Resolved active account key from prefs: " + activeKey);
                    return activeKey;
                }
            }

            for (Map.Entry<String, ?> entry : accountsPrefs.getAll().entrySet()) {
                if (entry.getKey().endsWith(".account_name") && entry.getValue() instanceof String) {
                    try {
                        int id = Integer.parseInt(entry.getKey().substring(0, entry.getKey().indexOf('.')));
                        if (id >= 0) {
                            logBackup("Resolved account ID from prefs map: " + id + " (" + entry.getValue() + ")");
                            return id;
                        }
                    } catch (Throwable ignored) {}
                }
            }

            if (accountStore != null) {
                try {
                    Method listMethod = accountStore.getClass().getMethod(getBoundAccountStoreListMethod());
                    List<?> list = (List<?>) listMethod.invoke(accountStore);
                    if (list != null && !list.isEmpty()) {
                        Object first = list.get(0);
                        if (first instanceof Integer) {
                            logBackup("Resolved first registered account key: " + first);
                            return (Integer) first;
                        }
                    }
                } catch (Throwable ignored) {}
            }

            Object handler = resolveServiceViaLocator(context, getBoundAccountHandlerClass());
            if (handler != null) {
                try {
                    Method getIdMethod = handler.getClass().getMethod(getBoundAccountHandlerGetIdMethod());
                    Integer id = (Integer) getIdMethod.invoke(handler);
                    if (id != null && id >= 0) {
                        logBackup("Resolved active account ID via bound AccountHandler: " + id);
                        return id;
                    }
                } catch (Throwable ignored) {}
            }

            Object store = resolveServiceViaLocator(context, getBoundAccountStoreClass());
            if (store != null) {
                try {
                    Method listMethod = store.getClass().getMethod(getBoundAccountStoreListMethod());
                    List<?> list = (List<?>) listMethod.invoke(store);
                    if (list != null && !list.isEmpty()) {
                        Object first = list.get(0);
                        if (first instanceof Integer && ((Integer) first) >= 0) {
                            logBackup("Resolved registered account ID via bound AccountStore: " + first);
                            return (Integer) first;
                        }
                    }
                } catch (Throwable ignored) {}
            }
        } catch (Throwable t) {
            logBackupError("Error resolving registered account ID", t);
        }
        return -1;
    }

    public static int resolveRegisteredAccountFromEmail(String gmsEmail, Object accountStore, Context context) {
        if (accountStore == null && context != null) {
            accountStore = resolveServiceViaLocator(context, getBoundAccountStoreClass());
        }
        if (accountStore != null) {
            try {
                Method listMethod = accountStore.getClass().getMethod(getBoundAccountStoreListMethod());
                List<?> accountIds = (List<?>) listMethod.invoke(accountStore);
                if (accountIds != null && !accountIds.isEmpty()) {
                    Method getAccountMethod = accountStore.getClass().getMethod(getBoundAccountStoreGetAccountMethod(), int.class);
                    if (gmsEmail != null && !gmsEmail.trim().isEmpty()) {
                        String cleanGms = gmsEmail.trim().toLowerCase(Locale.US);
                        String getStrMethodName = getBoundAccountGetStringMethod();
                        for (Object idObj : accountIds) {
                            if (idObj instanceof Integer) {
                                int id = (Integer) idObj;
                                Object account = getAccountMethod.invoke(accountStore, id);
                                if (account != null) {
                                    Method getStrMethod = account.getClass().getMethod(getStrMethodName, String.class);
                                    String email = (String) getStrMethod.invoke(account, "account_name");
                                    if (email != null && email.trim().toLowerCase(Locale.US).equals(cleanGms)) {
                                        Logger.printInfo(() -> "Resolved GMS Core email " + gmsEmail + " to Photos account " + id);
                                        return id;
                                    }
                                }
                            }
                        }
                    }
                }
            } catch (Throwable t) {
                Logger.printException(() -> "Error resolving account from email", t);
            }
        }
        return resolveRegisteredAccountId(context, accountStore);
    }

    public static int resolveBackupAccount(int currentId, String gmsEmail, Object accountStore, Context context) {
        if (currentId >= 0) {
            return currentId;
        }
        return resolveRegisteredAccountFromEmail(gmsEmail, accountStore, context);
    }

    public static void onAutoBackupSettingsActivityAttachBinder(Activity activity) {
        try {
            Intent intent = activity != null ? activity.getIntent() : null;
            Bundle extras = intent != null ? intent.getExtras() : null;
            logBackup("[AutoBackupSettingsActivity.onAttachBinder] activity=" + activity + " intent=" + intent + " extras=" + extras);
        } catch (Throwable t) {
            logBackupError("[AutoBackupSettingsActivity.onAttachBinder] Error", t);
        }
    }

    public static Object onLuvhAEntry(Object ludhObj, Boolean isConnected) {
        return ludhObj;
    }

    public static Object onLuvhAReturn(Object luvk) {
        return luvk;
    }

    public static boolean onCheckBackupAccountLinked(boolean originalVal, Object luslObj) {
        try {
            int activeId = resolveRegisteredAccountId(Utils.getContext());
            if (activeId >= 0) {
                logBackup("[Lusl.b CHECK] Suppressing auto-account-switcher popup (active registered account id=" + activeId + ")");
                return true;
            }
        } catch (Throwable ignored) {}
        return originalVal;
    }
}
