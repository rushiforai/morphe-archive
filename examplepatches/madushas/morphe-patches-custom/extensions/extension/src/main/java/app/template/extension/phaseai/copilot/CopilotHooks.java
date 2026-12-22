package app.template.extension.phaseai.copilot;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;

import app.template.extension.phaseai.PhaseAiSettings;
import app.template.extension.phaseai.shared.GoogleAccountBridge;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.concurrent.Executor;

/** Entry points Microsoft Copilot's patches call. All hooks fail open to stock behavior. */
public final class CopilotHooks {
    private CopilotHooks() {}

    /** True stops Microsoft Aria/ACT, UCS, AppCenter/MERP, Sentry and Singular clients. */
    public static boolean telemetryDisabled() {
        try {
            return CopilotSettingsStatus.telemetry()
                    && PhaseAiSettings.effectiveBoolean(PhaseAiSettings.TELEMETRY, true);
        } catch (Throwable failure) {
            return false;
        }
    }

    private static boolean telemetryFamily(String key) {
        try {
            return telemetryDisabled() && PhaseAiSettings.effectiveBoolean(key, true);
        } catch (Throwable failure) {
            return false;
        }
    }

    /** Blocks Microsoft UcsLoggerInstaller telemetry. */
    public static boolean telemetryUcsDisabled() {
        return telemetryFamily(PhaseAiSettings.COPILOT_TELEMETRY_UCS);
    }

    /** Blocks native Office Diagnostics structured trace telemetry (and its crash path). */
    public static boolean telemetryDiagnosticsDisabled() {
        return telemetryFamily(PhaseAiSettings.COPILOT_TELEMETRY_DIAGNOSTICS);
    }

    /** Blocks Aria/ACT ILogger and LogManager telemetry. */
    public static boolean telemetryAriaDisabled() {
        return telemetryFamily(PhaseAiSettings.COPILOT_TELEMETRY_ARIA);
    }

    /** Blocks Microsoft AppCenter/MERP TelemetryManager and TelemetryHelper logging. */
    public static boolean telemetryAppCenterDisabled() {
        return telemetryFamily(PhaseAiSettings.COPILOT_TELEMETRY_APPCENTER);
    }

    /** Blocks the optional Sentry telemetry initializer. */
    public static boolean telemetrySentryDisabled() {
        return telemetryFamily(PhaseAiSettings.COPILOT_TELEMETRY_SENTRY);
    }

    /** Blocks the Singular attribution SDK and its event/init calls. */
    public static boolean telemetrySingularDisabled() {
        return telemetryFamily(PhaseAiSettings.COPILOT_TELEMETRY_SINGULAR);
    }

    /** True suppresses Microsoft's forced/optional app upgrade dialogs and Play update nudge. */
    public static boolean updatePromptsDisabled() {
        try {
            return CopilotSettingsStatus.updatePrompts()
                    && PhaseAiSettings.effectiveBoolean(PhaseAiSettings.COPILOT_UPDATE_PROMPTS, true);
        } catch (Throwable failure) {
            return false;
        }
    }

    /** True hides client-side Copilot AI upsell nudges and feature upsell sheets. */
    public static boolean upsellsHidden() {
        try {
            return CopilotSettingsStatus.hideUpsells()
                    && PhaseAiSettings.effectiveBoolean(PhaseAiSettings.COPILOT_HIDE_UPSELLS, false);
        } catch (Throwable failure) {
            return false;
        }
    }

    /** True skips Copilot's own first-run/welcome FRE decision pipeline. */
    public static boolean skipOnboarding() {
        try {
            return CopilotSettingsStatus.skipOnboarding()
                    && PhaseAiSettings.effectiveBoolean(PhaseAiSettings.COPILOT_SKIP_ONBOARDING, false);
        } catch (Throwable failure) {
            return false;
        }
    }

    /**
     * The hidden Fluid developer settings activity finishes itself on production when
     * APKIdentifier.d()/g() are true. This hook returns true (blocked) unless the runtime
     * developer-tools switch is enabled; it does not change APKIdentifier globally.
     */
    public static boolean developerSettingsBlocked() {
        try {
            return !(CopilotSettingsStatus.developerTools()
                    && PhaseAiSettings.effectiveBoolean(PhaseAiSettings.COPILOT_DEV_SETTINGS, false));
        } catch (Throwable failure) {
            return true;
        }
    }

    /** Clears only Copilot's hidden debug SharedPreferences, leaving sign-in/chat data alone. */
    public static void resetHiddenDebugSettings(Context context) {
        if (context == null) return;
        try {
            context.getSharedPreferences("fluid_developer_settings", Context.MODE_PRIVATE)
                    .edit().clear().apply();
            context.getSharedPreferences("discoverDebugSettings", Context.MODE_PRIVATE)
                    .edit().clear().apply();
        } catch (Throwable ignored) {
        }
    }

    /** True when the Google ID-token request should be answered through MicroG's picker. */
    public static boolean shouldHandleGoogleSignIn(Object request) {
        try {
            return CopilotSettingsStatus.googleSignIn()
                    && PhaseAiSettings.effectiveBoolean(
                            PhaseAiSettings.COPILOT_GOOGLE_MICROG_SIGNIN, true)
                    && GoogleAccountBridge.isGoogleIdTokenRequest(request);
        } catch (Throwable failure) {
            return false;
        }
    }

    private static Object pendingCallback;
    private static Executor pendingExecutor;
    private static String pendingNonce;
    private static String pendingClientId;

    /**
     * Entry point for Copilot's patched androidx.credentials.m.b: captures the callback
     * and request options, then starts the MicroG account picker in a transparent activity.
     */
    public static void startNativeGoogleSignIn(
            Context context,
            Object request,
            Object cancellationSignal,
            Object executor,
            Object callback) {
        if (context == null || callback == null) return;
        try {
            pendingCallback = callback;
            pendingExecutor = executor instanceof Executor
                    ? (Executor) executor : new Handler(Looper.getMainLooper())::post;
            String[] values = GoogleAccountBridge.requestClientAndNonce(request);
            pendingClientId = values[0];
            pendingNonce = values[1];
            if (pendingClientId == null || pendingClientId.isEmpty()) {
                deliverNativeSignInResult(Activity.RESULT_CANCELED, null,
                        "Google sign-in request has no server client id");
                return;
            }
            Intent intent = new Intent().setClassName(
                    context.getPackageName(), CopilotGoogleSignInActivity.class.getName());
            if (!(context instanceof Activity)) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Throwable failure) {
            deliverNativeSignInResult(Activity.RESULT_CANCELED, null,
                    failure.getMessage() == null
                            ? "Google sign-in could not be started" : failure.getMessage());
        }
    }

    /** Called by the adapter activity; MicroG embeds the nonce hash in the ID token. */
    public static String readPendingNonce() {
        return pendingNonce;
    }

    public static String readPendingClientId() {
        return pendingClientId;
    }

    public static void deliverNativeSignInResult(int resultCode, Intent data, String error) {
        Object callback = pendingCallback;
        Executor executor = pendingExecutor;
        pendingNonce = null;
        pendingClientId = null;
        pendingCallback = null;
        pendingExecutor = null;
        if (callback == null || executor == null) return;
        executor.execute(() -> {
            try {
                Object account = data == null ? null : data.getParcelableExtra("googleSignInAccount");
                if (account != null && error == null) {
                    invokeResult(callback, createCredentialResponse(account));
                } else {
                    boolean canceled = resultCode == Activity.RESULT_CANCELED;
                    invokeError(callback, createCredentialException(canceled,
                            error == null ? "Google sign-in was not completed" : error));
                }
            } catch (Throwable failure) {
                try {
                    invokeError(callback, new IllegalStateException(
                            "Google sign-in failed", failure));
                } catch (Throwable ignored) {
                    // Fail open: never crash the host app's credential callback path.
                }
            }
        });
    }

    /**
     * Builds Copilot's androidx response: googleid.c is the googleid CustomCredential
     * (bundle fields + ID token) and androidx.credentials.x wraps it for the callback.
     */
    private static Object createCredentialResponse(Object account) throws Exception {
        GoogleAccountBridge.AccountData accountData =
                GoogleAccountBridge.parcelAccount(account);
        String id = requiredValue(accountData.id, "id");
        String idToken = requiredValue(accountData.idToken, "idToken");
        Uri photo = accountData.photoUri == null || accountData.photoUri.isEmpty()
                ? null : Uri.parse(accountData.photoUri);
        Class<?> credentialClass = Class.forName(
                "com.google.android.libraries.identity.googleid.c");
        Constructor<?> credentialConstructor = credentialClass.getDeclaredConstructor(
                String.class, String.class, String.class, String.class, String.class,
                Uri.class, String.class);
        credentialConstructor.setAccessible(true);
        Object credential = credentialConstructor.newInstance(
                id, idToken,
                accountData.displayName, accountData.familyName, accountData.givenName,
                photo, null);
        Class<?> responseClass = Class.forName("androidx.credentials.x");
        for (Constructor<?> candidate : responseClass.getDeclaredConstructors()) {
            Class<?>[] parameters = candidate.getParameterTypes();
            if (parameters.length == 1 && parameters[0].isAssignableFrom(credentialClass)) {
                candidate.setAccessible(true);
                return candidate.newInstance(credential);
            }
        }
        throw new NoSuchMethodException("No matching androidx.credentials.x constructor");
    }

    private static String requiredValue(String value, String what) {
        if (value == null || value.isEmpty()) {
            throw new IllegalStateException("Google account has no " + what);
        }
        return value;
    }

    /** Builds the matching androidx GetCredential exception for the callback. */
    private static Object createCredentialException(boolean canceled, String message) throws Exception {
        String[] candidates = canceled
                ? new String[]{
                        "androidx.credentials.exceptions.GetCredentialCancellationException",
                        "androidx.credentials.exceptions.GetCredentialUnknownException"}
                : new String[]{
                        "androidx.credentials.exceptions.NoCredentialException",
                        "androidx.credentials.exceptions.GetCredentialUnknownException"};
        for (String name : candidates) {
            try {
                Class<?> exceptionClass = Class.forName(name);
                for (Constructor<?> candidate : exceptionClass.getDeclaredConstructors()) {
                    Class<?>[] parameters = candidate.getParameterTypes();
                    if (parameters.length == 1
                            && (parameters[0] == CharSequence.class
                                    || parameters[0] == String.class)) {
                        candidate.setAccessible(true);
                        return candidate.newInstance(message);
                    }
                }
                for (Constructor<?> candidate : exceptionClass.getDeclaredConstructors()) {
                    Class<?>[] parameters = candidate.getParameterTypes();
                    if (parameters.length == 0) {
                        candidate.setAccessible(true);
                        return candidate.newInstance();
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        throw new IllegalStateException(message);
    }

    private static void invokeResult(Object callback, Object response) throws Exception {
        invokeCallback(callback, new String[]{"onResult"}, response);
    }

    private static void invokeError(Object callback, Object failure) throws Exception {
        invokeCallback(callback, new String[]{"onError", "d", "p"}, failure);
    }

    private static void invokeCallback(Object callback, String[] names, Object argument)
            throws Exception {
        for (String name : names) {
            for (Class<?> type = callback.getClass(); type != null && type != Object.class;
                    type = type.getSuperclass()) {
                if (tryInvoke(type, callback, name, argument)) return;
            }
            for (Class<?> iface : callback.getClass().getInterfaces()) {
                if (tryInvoke(iface, callback, name, argument)) return;
            }
        }
        throw new NoSuchMethodException("No matching callback method on " + callback.getClass().getName());
    }

    private static boolean tryInvoke(Class<?> type, Object callback, String name, Object argument)
            throws Exception {
        for (Method method : type.getDeclaredMethods()) {
            if (!name.equals(method.getName())) continue;
            Class<?>[] parameters = method.getParameterTypes();
            if (parameters.length == 1 && parameters[0].isAssignableFrom(argument.getClass())) {
                method.setAccessible(true);
                method.invoke(callback, argument);
                return true;
            }
        }
        return false;
    }
}
