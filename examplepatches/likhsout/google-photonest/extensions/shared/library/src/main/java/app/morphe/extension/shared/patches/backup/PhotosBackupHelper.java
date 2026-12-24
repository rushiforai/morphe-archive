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
import app.morphe.extension.shared.diagnostics.DiagnosticRedactor;
import app.morphe.extension.shared.diagnostics.SafeLog;
import app.morphe.extension.shared.patches.toolkit.ToolkitBindings;
import app.morphe.extension.shared.settings.BaseSettings;
import app.morphe.extension.shared.settings.preference.LogBufferManager;

/** Backup settings sanitizer and registered-account resolver for GMS Core / MicroG compatibility. */
@SuppressWarnings("unused")
public class PhotosBackupHelper {
    public static final String BACKUP_TAG = "MORPHE_BACKUP";

    public static void logBackup(String message) {
        try { if (BaseSettings.DEBUG.get()) SafeLog.d(BACKUP_TAG, message); } catch (Throwable ignored) {}
    }

    public static void logBackupError(String message, Throwable t) {
        try {
            String full = (t != null && t.getMessage() != null) ? message + ": " + t.getMessage() : String.valueOf(message);
            if (t != null) SafeLog.e(BACKUP_TAG, message + ": " + t.getMessage(), t);
            else SafeLog.e(BACKUP_TAG, message);
            LogBufferManager.appendToLogBuffer("E/" + BACKUP_TAG + ": " + DiagnosticRedactor.sanitize(full));
        } catch (Throwable ignored) {}
    }

    public static Object sanitizeLudh(Object ludhObj) { return ludhObj; }
    public static Object sanitizeLudh(Object ludhObj, Context context) { return ludhObj; }

    // Bound at patch time by GmsCoreBackup via returnEarly(String)
    private static String getBoundEmailFieldName() { return "a"; }
    private static String getBoundEnabledFieldName() { return "b"; }
    private static String getBoundCellularFieldName() { return "c"; }
    private static String getBoundRoamingFieldName() { return "d"; }
    private static String getBoundSelectiveFieldName() { return "e"; }
    private static String getBoundFoldersFieldName() { return "f"; }
    private static String getBoundAccountHandlerClass() { return ""; }
    private static String getBoundAccountHandlerGetIdMethod() { return "d"; }
    private static String getBoundAccountStoreClass() { return ""; }
    private static String getBoundAccountStoreListMethod() { return "h"; }
    private static String getBoundAccountStoreIsValidMethod() { return "p"; }
    private static String getBoundAccountStoreGetAccountMethod() { return "e"; }
    private static String getBoundAccountGetStringMethod() { return "e"; }

    private static Object resolveServiceViaLocator(Context context, String targetClassName) {
        if (context == null || targetClassName == null || targetClassName.isEmpty()) return null;
        String locatorClass = ToolkitBindings.getServiceLocatorClass();
        if (locatorClass == null || locatorClass.isEmpty()) return null;
        String locatorMethod = ToolkitBindings.getServiceLocatorMethod();
        if (locatorMethod == null || locatorMethod.isEmpty()) locatorMethod = "e";
        try {
            ClassLoader cl = context.getClassLoader();
            return cl.loadClass(locatorClass).getMethod(locatorMethod, Context.class, Class.class)
                    .invoke(null, context, cl.loadClass(targetClassName));
        } catch (Throwable ignored) { return null; }
    }

    private static volatile Class<?> sCachedSettingsClass;
    private static volatile Field sEmailField, sEnabledField, sCellularField, sRoamingField, sSelectiveField, sFoldersField;
    private static volatile Constructor<?> sSettingsCtor;

    private static void ensureSettingsReflection(Class<?> uycClass) throws Exception {
        if (sCachedSettingsClass == uycClass && sSettingsCtor != null) return;
        Field[] fs = {
            uycClass.getDeclaredField(getBoundEmailFieldName()),
            uycClass.getDeclaredField(getBoundEnabledFieldName()),
            uycClass.getDeclaredField(getBoundCellularFieldName()),
            uycClass.getDeclaredField(getBoundRoamingFieldName()),
            uycClass.getDeclaredField(getBoundSelectiveFieldName()),
            uycClass.getDeclaredField(getBoundFoldersFieldName())
        };
        for (Field f : fs) f.setAccessible(true);
        Constructor<?> ctor = uycClass.getDeclaredConstructor(
                String.class, boolean.class, boolean.class, boolean.class, boolean.class, Set.class);
        ctor.setAccessible(true);
        sEmailField = fs[0]; sEnabledField = fs[1]; sCellularField = fs[2];
        sRoamingField = fs[3]; sSelectiveField = fs[4]; sFoldersField = fs[5];
        sSettingsCtor = ctor; sCachedSettingsClass = uycClass;
    }

    @SuppressWarnings("unchecked")
    public static Object sanitizeGmsBackupSettings(Object gmsSettings, Context context) {
        if (gmsSettings == null) return null;
        try {
            if (context == null) context = Utils.getContext();
            ensureSettingsReflection(gmsSettings.getClass());
            String email = (String) sEmailField.get(gmsSettings);
            boolean enabled = sEnabledField.getBoolean(gmsSettings);
            boolean cellular = sCellularField.getBoolean(gmsSettings);
            boolean roaming = sRoamingField.getBoolean(gmsSettings);
            boolean selective = sSelectiveField.getBoolean(gmsSettings);
            Set<String> folders = (Set<String>) sFoldersField.get(gmsSettings);
            if (folders == null) folders = Collections.emptySet();

            logBackup("[sanitizeGmsBackupSettings] INPUT: email=" + email + ", isBackupEnabled=" + enabled);
            if (context != null) {
                int backupAccountId = context.getSharedPreferences("photos.backup.backup_prefs", Context.MODE_PRIVATE)
                        .getInt("backup_prefs_account_id", -1);
                SharedPreferences accountsPrefs = context.getSharedPreferences("accounts", Context.MODE_PRIVATE);
                if (email == null || email.trim().isEmpty()) {
                    int lookupId = backupAccountId >= 0 ? backupAccountId : accountsPrefs.getInt("key.active-account-key", -1);
                    if (lookupId >= 0) {
                        String found = accountsPrefs.getString(lookupId + ".account_name", null);
                        if (found != null && !found.trim().isEmpty()) email = found;
                    }
                }
                enabled = backupAccountId >= 0;
            }
            Object sanitized = sSettingsCtor.newInstance(email, enabled, cellular, roaming, selective, folders);
            logBackup("[sanitizeGmsBackupSettings] SUCCESS: email=" + email + ", enabled=" + enabled);
            return sanitized;
        } catch (Throwable t) {
            logBackupError("[sanitizeGmsBackupSettings] Error sanitizing settings", t);
            return gmsSettings;
        }
    }

    public static int resolveRegisteredAccountId(Context context) { return resolveRegisteredAccountId(context, null); }
    public static int resolveRegisteredAccountId(Context context, int currentId) {
        return currentId >= 0 ? currentId : resolveRegisteredAccountId(context, null);
    }

    public static int resolveRegisteredAccountId(Context context, Object accountStore) {
        if (context == null) context = Utils.getContext();
        if (context == null) return -1;
        try {
            try {
                int backupAccountId = context.getSharedPreferences("photos.backup.backup_prefs", Context.MODE_PRIVATE)
                        .getInt("backup_prefs_account_id", -1);
                if (backupAccountId >= 0) return backupAccountId;
            } catch (Throwable ignored) {}

            SharedPreferences accountsPrefs = context.getSharedPreferences("accounts", Context.MODE_PRIVATE);
            int activeKey = accountsPrefs.getInt("key.active-account-key", -1);
            if (activeKey >= 0) {
                if (accountStore != null) {
                    try {
                        Boolean valid = (Boolean) accountStore.getClass().getMethod(getBoundAccountStoreIsValidMethod(), int.class)
                                .invoke(accountStore, activeKey);
                        if (Boolean.TRUE.equals(valid)) return activeKey;
                    } catch (Throwable ignored) { return activeKey; }
                } else {
                    return activeKey;
                }
            }
            for (Map.Entry<String, ?> e : accountsPrefs.getAll().entrySet()) {
                if (e.getKey().endsWith(".account_name") && e.getValue() instanceof String) {
                    try {
                        int id = Integer.parseInt(e.getKey().substring(0, e.getKey().indexOf('.')));
                        if (id >= 0) return id;
                    } catch (Throwable ignored) {}
                }
            }
            int fromParam = firstAccountIdFromStore(accountStore);
            if (fromParam >= 0) return fromParam;

            Object handler = resolveServiceViaLocator(context, getBoundAccountHandlerClass());
            if (handler != null) {
                try {
                    Integer id = (Integer) handler.getClass().getMethod(getBoundAccountHandlerGetIdMethod()).invoke(handler);
                    if (id != null && id >= 0) return id;
                } catch (Throwable ignored) {}
            }
            int fromLocator = firstAccountIdFromStore(resolveServiceViaLocator(context, getBoundAccountStoreClass()));
            if (fromLocator >= 0) return fromLocator;
        } catch (Throwable t) {
            logBackupError("Error resolving registered account ID", t);
        }
        return -1;
    }

    private static int firstAccountIdFromStore(Object store) {
        if (store == null) return -1;
        try {
            List<?> list = (List<?>) store.getClass().getMethod(getBoundAccountStoreListMethod()).invoke(store);
            if (list != null && !list.isEmpty() && list.get(0) instanceof Integer) {
                int id = (Integer) list.get(0);
                if (id >= 0) return id;
            }
        } catch (Throwable ignored) {}
        return -1;
    }

    public static int resolveRegisteredAccountFromEmail(String gmsEmail, Object accountStore, Context context) {
        if (accountStore == null && context != null) accountStore = resolveServiceViaLocator(context, getBoundAccountStoreClass());
        if (accountStore != null && gmsEmail != null && !gmsEmail.trim().isEmpty()) {
            try {
                List<?> ids = (List<?>) accountStore.getClass().getMethod(getBoundAccountStoreListMethod()).invoke(accountStore);
                if (ids != null && !ids.isEmpty()) {
                    Method getAccount = accountStore.getClass().getMethod(getBoundAccountStoreGetAccountMethod(), int.class);
                    String cleanGms = gmsEmail.trim().toLowerCase(Locale.US);
                    String strMethod = getBoundAccountGetStringMethod();
                    for (Object idObj : ids) {
                        if (!(idObj instanceof Integer)) continue;
                        int id = (Integer) idObj;
                        Object acc = getAccount.invoke(accountStore, id);
                        if (acc != null) {
                            String email = (String) acc.getClass().getMethod(strMethod, String.class).invoke(acc, "account_name");
                            if (email != null && email.trim().toLowerCase(Locale.US).equals(cleanGms)) return id;
                        }
                    }
                }
            } catch (Throwable t) { Logger.printException(() -> "Error resolving account from email", t); }
        }
        return resolveRegisteredAccountId(context, accountStore);
    }

    public static int resolveBackupAccount(int currentId, String gmsEmail, Object accountStore, Context context) {
        return currentId >= 0 ? currentId : resolveRegisteredAccountFromEmail(gmsEmail, accountStore, context);
    }

    public static void onAutoBackupSettingsActivityAttachBinder(Activity activity) {
        try {
            Intent intent = activity != null ? activity.getIntent() : null;
            logBackup("[AutoBackupSettingsActivity.onAttachBinder] activity=" + activity + " intent=" + intent
                    + " extras=" + (intent != null ? intent.getExtras() : null));
        } catch (Throwable t) { logBackupError("[AutoBackupSettingsActivity.onAttachBinder] Error", t); }
    }

    public static Object onLuvhAEntry(Object ludhObj, Boolean isConnected) { return ludhObj; }
    public static Object onLuvhAReturn(Object luvk) { return luvk; }

    public static boolean onCheckBackupAccountLinked(boolean originalVal, Object luslObj) {
        try { if (resolveRegisteredAccountId(Utils.getContext()) >= 0) return true; } catch (Throwable ignored) {}
        return originalVal;
    }
}
