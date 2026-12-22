package app.template.extension.phaseai.pixelstudio;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.content.Context;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Entry points Pixel Studio's patches call. */
public final class PixelStudioHooks {
    private PixelStudioHooks() {}

    /** Entry point for Pixel Studio's patched application: publishes the long-press shortcut. */
    public static void publishLauncherShortcut(Context context) {
        app.template.extension.phaseai.PhaseAiSettingsEntry.publishLauncherShortcut(
                context, PixelStudioSettingsActivity.class);
    }

    /**
     * Replaces the bundled GMS GoogleAuth (AANG) account-list request with the accounts
     * visible through Android's AccountManager (MicroG registers them as "com.google").
     * The app's OneGoogle/TikTok account layer uses this to map an account id to an
     * obfuscated Gaia account object; MicroG does not implement the AANG service, so the
     * stock client would fail with API_DISABLED and show the generic account error screen.
     */
    public static Object googleAuthAccounts(Object client, Object request) {
        try {
            Context context = contextFromGoogleApiClient(client);
            String accountType = stringField(request, "a", "com.google");
            if (accountType == null || accountType.isEmpty()) accountType = "com.google";
            Account[] raw = AccountManager.get(context).getAccountsByType(accountType);
            Class<?> accountClass = Class.forName("jxu");
            Constructor<?> accountConstructor = accountClass.getConstructor(
                    String.class, String.class, String.class);
            List<Object> accounts = new ArrayList<>();
            if (raw != null) {
                for (Account account : raw) {
                    if (account == null || account.name == null) continue;
                    String type = account.type == null ? accountType : account.type;
                    // jxu.a obfuscated gaia id, jxu.b account type, jxu.c account name.
                    accounts.add(accountConstructor.newInstance(account.name, type, account.name));
                }
            }
            Class<?> responseClass = Class.forName("jxp");
            Object response = responseClass.getConstructor(List.class, List.class)
                    .newInstance(accounts, Collections.emptyList());
            return completedGoogleAuthTask(response);
        } catch (Throwable failure) {
            try {
                Class<?> responseClass = Class.forName("jxp");
                return completedGoogleAuthTask(responseClass.getConstructor(List.class, List.class)
                        .newInstance(Collections.emptyList(), Collections.emptyList()));
            } catch (Throwable ignored) {
                throw new IllegalStateException("Unable to build GoogleAuth accounts response", failure);
            }
        }
    }

    /**
     * Replaces the bundled GMS GoogleAuth capability check. MicroG has no AANG capability
     * backend; report the requested account capability enabled (1), which is the app's
     * opt-in value for its adult/age-qualified account gate, instead of failing with
     * API_DISABLED (or reporting the account ineligible and showing the 18+ requirement).
     */
    public static Object googleAuthCapabilities(Object client, Object request) {
        return completedGoogleAuthTask(Integer.valueOf(1));
    }

    /**
     * Replaces the bundled GMS GoogleAuth account-restriction query. Reports the account as
     * neither restricted nor hidden so OneGoogle's account menu does not show its fetch-failed
     * dialog when the AANG backend is absent.
     */
    public static Object googleAuthAccountRestriction(Object client, Object request) {
        try {
            Class<?> stateClass = Class.forName("jxk");
            Object state = stateClass.getConstructor(boolean.class, boolean.class)
                    .newInstance(false, false);
            Class<?> resultClass = Class.forName("jxi");
            Object result = resultClass.getConstructor(stateClass, Class.forName("jxj"))
                    .newInstance(state, null);
            return completedGoogleAuthTask(result);
        } catch (Throwable failure) {
            throw new IllegalStateException("Unable to build GoogleAuth restriction response", failure);
        }
    }

    private static Object completedGoogleAuthTask(Object result) {
        try {
            Class<?> sourceClass = Class.forName("kti");
            Object source = sourceClass.getDeclaredConstructor().newInstance();
            sourceClass.getMethod("o", Object.class).invoke(source, result);
            return source;
        } catch (Throwable failure) {
            throw new IllegalStateException("Unable to build completed GoogleAuth task", failure);
        }
    }

    private static Context contextFromGoogleApiClient(Object client) throws Exception {
        Class<?> type = client.getClass();
        while (type != null) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) continue;
                if (Context.class.isAssignableFrom(field.getType())) {
                    field.setAccessible(true);
                    Object value = field.get(client);
                    if (value instanceof Context) return (Context) value;
                }
            }
            type = type.getSuperclass();
        }
        throw new IllegalStateException("GoogleAuth client has no Context field");
    }

    private static String stringField(Object target, String name, String fallback) {
        if (target == null) return fallback;
        try {
            Field field = target.getClass().getDeclaredField(name);
            field.setAccessible(true);
            Object value = field.get(target);
            return value instanceof String ? (String) value : fallback;
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    /** Runtime telemetry gate: true skips the Clearcut upload, returning a completed future. */
    public static boolean telemetryDisabled() {
        try {
            return PixelStudioSettingsStatus.telemetry()
                    && app.template.extension.phaseai.PhaseAiSettings.effectiveBoolean(
                            app.template.extension.phaseai.PhaseAiSettings.TELEMETRY, true);
        } catch (Throwable failure) {
            return false; // fail open: run Pixel Studio's original upload path
        }
    }
}
