package app.template.extension.phaseai.minimax;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import java.lang.reflect.Constructor;
import java.util.List;
import java.util.concurrent.Executor;

/** Bridges MiniMax's framework Credential Manager request to native MicroG sign-in. */
public final class MiniMaxHooks {
    private static final String TAG = "MorpheMiniMaxAuth";
    private static final String GOOGLEID_PREFIX = "com.google.android.libraries.identity.googleid.";
    private static final String TYPE_GOOGLE_ID_TOKEN_CREDENTIAL =
            GOOGLEID_PREFIX + "TYPE_GOOGLE_ID_TOKEN_CREDENTIAL";
    private static final String SERVER_CLIENT_ID_KEY =
            GOOGLEID_PREFIX + "BUNDLE_KEY_SERVER_CLIENT_ID";
    private static Object pendingCallback;
    private static Executor pendingExecutor;
    private static String pendingClientId;
    private static String pendingNonce;

    private MiniMaxHooks() {}

    /** Called by the adapter activity to pick up the request's server client id. */
    public static String readPendingClientId() {
        return pendingClientId;
    }

    /** Entry point for MiniMax's patched settings screen: shows the bottom-right Morphe FAB. */
    public static void decorateSettingsScreen(android.app.Activity activity) {
        app.template.extension.phaseai.PhaseAiSettingsEntry.showFab(
                activity, MiniMaxSettingsActivity.class);
    }

    /** Entry point for MiniMax's patched home activity: publishes the long-press shortcut. */
    public static void publishLauncherShortcut(android.content.Context context) {
        app.template.extension.phaseai.PhaseAiSettingsEntry.publishLauncherShortcut(
                context, MiniMaxSettingsActivity.class);
    }

    /** Master analytics gate: true suppresses all three independently switchable sinks. */
    public static boolean telemetryDisabled() {
        return sensorsDisabled() && webTelemetryDisabled() && networkLoggingDisabled();
    }

    /** Sensors/Meerkat analytics gate; switchable in Morphe settings. */
    public static boolean sensorsDisabled() {
        try {
            return MiniMaxSettingsStatus.telemetry()
                    && app.template.extension.phaseai.PhaseAiSettings.effectiveBoolean(
                            app.template.extension.phaseai.PhaseAiSettings.MINIMAX_SENSORS, true);
        } catch (Throwable failure) {
            return false; // fail open: run MiniMax's original behavior
        }
    }

    /** Web telemetry gate; switchable in Morphe settings. */
    public static boolean webTelemetryDisabled() {
        try {
            return MiniMaxSettingsStatus.telemetry()
                    && app.template.extension.phaseai.PhaseAiSettings.effectiveBoolean(
                            app.template.extension.phaseai.PhaseAiSettings.MINIMAX_WEB_TELEMETRY, true);
        } catch (Throwable failure) {
            return false; // fail open: run MiniMax's original behavior
        }
    }

    /** OkHttp request/response logging gate; switchable in Morphe settings. */
    public static boolean networkLoggingDisabled() {
        try {
            return MiniMaxSettingsStatus.telemetry()
                    && app.template.extension.phaseai.PhaseAiSettings.effectiveBoolean(
                            app.template.extension.phaseai.PhaseAiSettings.MINIMAX_NETWORK_LOG, true);
        } catch (Throwable failure) {
            return false; // fail open: run MiniMax's original behavior
        }
    }

    /** Bundled Next.js asset gate; when off the original remote-update path runs. */
    public static boolean bundledWebAssetsEnabled() {
        try {
            return MiniMaxSettingsStatus.bundledWebAssets()
                    && app.template.extension.phaseai.PhaseAiSettings.effectiveBoolean(
                            app.template.extension.phaseai.PhaseAiSettings.MINIMAX_BUNDLED_WEB_ASSETS,
                            true);
        } catch (Throwable failure) {
            return true; // keep the reviewed local bundle on failure
        }
    }

    /** Runtime gated-models gate: true exposes the local model/media picker options. */
    public static boolean gatedModelsShown() {
        try {
            return MiniMaxSettingsStatus.gatedModels()
                    && app.template.extension.phaseai.PhaseAiSettings.effectiveBoolean(
                            app.template.extension.phaseai.PhaseAiSettings.GATED_MODELS, false);
        } catch (Throwable failure) {
            return false; // fail open: keep MiniMax's original picker restriction
        }
    }

    /** Called by the adapter activity; MicroG embeds the nonce hash in the ID token. */
    public static String readPendingNonce() {
        return pendingNonce;
    }

    public static void startNativeSignIn(
            Context context,
            Object request,
            Object cancellationSignal,
            Object executor,
            Object callback) {
        if (context == null || callback == null) return;
        pendingCallback = callback;
        String[] clientAndNonce =
                app.template.extension.phaseai.shared.GoogleAccountBridge.requestClientAndNonce(request);
        pendingClientId = clientAndNonce[0];
        pendingNonce = clientAndNonce[1];
        pendingExecutor = executor instanceof Executor
                ? (Executor) executor : new android.os.Handler(android.os.Looper.getMainLooper())::post;
        Intent intent = new Intent().setClassName(
                context.getPackageName(), MiniMaxGoogleSignInActivity.class.getName());
        if (!(context instanceof Activity)) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
    }

    public static void deliverNativeSignInResult(int resultCode, Intent data, String error) {
        Object callback = pendingCallback;
        Executor executor = pendingExecutor;
        String clientId = pendingClientId;
        pendingCallback = null;
        pendingExecutor = null;
        pendingClientId = null;
        pendingNonce = null;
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
                Log.e(TAG, "Failed to deliver native sign-in result", failure);
            }
        });
        if (clientId != null) {
            Log.d(TAG, "native sign-in completed");
        }
    }

    /**
     * Builds MiniMax's androidx response: g0 is the CustomCredential (type + data) and
     * j0 wraps it for the InterfaceC1644m.onResult callback. The googleid bundle keys
     * are the same as Kimi; account values are read from the SafeParcelable
     * account parcel, which is identical across play-services and MicroG layouts.
     */
    private static Object createCredentialResponse(Object account) throws Exception {
        app.template.extension.phaseai.shared.GoogleAccountBridge.AccountData accountData =
                app.template.extension.phaseai.shared.GoogleAccountBridge.parcelAccount(account);
        String id = requiredValue(accountData.id, "id");
        String idToken = requiredValue(accountData.idToken, "idToken");

        Bundle data = new Bundle();
        data.putString(GOOGLEID_PREFIX + "BUNDLE_KEY_ID", id);
        data.putString(GOOGLEID_PREFIX + "BUNDLE_KEY_ID_TOKEN", idToken);
        data.putString(GOOGLEID_PREFIX + "BUNDLE_KEY_DISPLAY_NAME", accountData.displayName);
        data.putString(GOOGLEID_PREFIX + "BUNDLE_KEY_FAMILY_NAME", accountData.familyName);
        data.putString(GOOGLEID_PREFIX + "BUNDLE_KEY_GIVEN_NAME", accountData.givenName);
        data.putString(GOOGLEID_PREFIX + "BUNDLE_KEY_GOOGLE_ID_TOKEN_SUBTYPE",
                GOOGLEID_PREFIX + "TYPE_GOOGLE_ID_TOKEN_SIWG_CREDENTIAL");
        if (accountData.photoUri != null) {
            data.putParcelable(GOOGLEID_PREFIX + "BUNDLE_KEY_PROFILE_PICTURE_URI",
                    android.net.Uri.parse(accountData.photoUri));
        }

        Class<?> credentialClass = Class.forName("J0.g0");
        Object credential = credentialClass.getConstructor(String.class, Bundle.class)
                .newInstance(TYPE_GOOGLE_ID_TOKEN_CREDENTIAL, data);
        Class<?> responseClass = Class.forName("J0.j0");
        return responseClass.getConstructor(credentialClass.getSuperclass()).newInstance(credential);
    }

    private static String requiredValue(String value, String what) {
        if (value == null || value.isEmpty()) {
            throw new IllegalStateException("Google account has no " + what);
        }
        return value;
    }

    /** K0.o = TYPE_USER_CANCELED, K0.v = TYPE_NO_CREDENTIAL; both take (CharSequence). */
    private static Object createCredentialException(boolean canceled, String message) throws Exception {
        Class<?> exceptionClass = Class.forName(canceled ? "K0.o" : "K0.v");
        for (Constructor<?> candidate : exceptionClass.getDeclaredConstructors()) {
            Class<?>[] parameters = candidate.getParameterTypes();
            if (parameters.length == 1 && parameters[0] == CharSequence.class) {
                candidate.setAccessible(true);
                return candidate.newInstance(message);
            }
        }
        throw new NoSuchMethodException("No matching K0 exception constructor");
    }

    /** The Credential Manager callback is InterfaceC1644m (onResult/a). */
    private static void invokeResult(Object callback, Object response) throws Exception {
        invokeCallback(callback, "onResult", response);
    }

    private static void invokeError(Object callback, Object failure) throws Exception {
        NoSuchMethodException lastFailure = null;
        for (String name : new String[]{"a", "onError"}) {
            try {
                invokeCallback(callback, name, failure);
                return;
            } catch (NoSuchMethodException noMatch) {
                lastFailure = noMatch;
            }
        }
        throw lastFailure;
    }

    private static void invokeCallback(Object callback, String name, Object argument) throws Exception {
        for (Class<?> type = callback.getClass(); type != null; type = type.getSuperclass()) {
            for (java.lang.reflect.Method method : type.getDeclaredMethods()) {
                if (!name.equals(method.getName())) continue;
                Class<?>[] parameters = method.getParameterTypes();
                if (parameters.length == 1 && parameters[0].isAssignableFrom(argument.getClass())) {
                    method.setAccessible(true);
                    method.invoke(callback, argument);
                    return;
                }
            }
        }
        throw new NoSuchMethodException("No matching " + name + " on " + callback.getClass().getName());
    }
}
