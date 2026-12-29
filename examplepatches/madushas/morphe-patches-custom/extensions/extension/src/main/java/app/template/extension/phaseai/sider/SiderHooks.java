package app.template.extension.phaseai.sider;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Parcelable;
import android.util.Log;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.concurrent.Executor;

/**
 * Entry points injected into Sider: the settings shortcut publish, the runtime
 * gates, and the Credential Manager interception that answers both androidx
 * providers from native MicroG sign-in.
 */
public final class SiderHooks {
    private static final String TAG = "MorpheSiderAuth";
    private static final String GOOGLEID_TYPE =
            "com.google.android.libraries.identity.googleid.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL";
    private static Object pendingCallback;
    private static Executor pendingExecutor;
    private static String pendingNonce;
    private static volatile boolean settingsRouteVisible;

    private SiderHooks() {}

    /**
     * Called at the entry of Sider's tab-selection method with the selected home
     * tab route. The shared FAB is shown only while the Profile/settings tab is
     * active (4.2.1 route a8d; 4.1.0 route h5d), so it never covers the main Home
     * screen or bottom navigation.
     */
    public static void onTab(Object tab) {
        try {
            String name = tab == null ? null : tab.getClass().getName();
            settingsRouteVisible = isSettingsRouteName(name);
        } catch (Throwable ignored) {
            settingsRouteVisible = false;
        }
        try {
            app.template.extension.shared.settings.MorpheMenuController
                    .setSettingsRouteVisible(settingsRouteVisible);
        } catch (Throwable ignored) {
            // Fail open: the launcher shortcut remains available.
        }
    }

    static boolean isSettingsRouteName(String name) {
        return "a8d".equals(name) || "h5d".equals(name);
    }

    public static boolean settingsRouteVisible() {
        return settingsRouteVisible;
    }

    /** Entry point for Sider's patched MainActivity: publishes the long-press shortcut. */
    public static void publishLauncherShortcut(Context context) {
        try {
            app.template.extension.shared.settings.MorpheMenuController.resetSettingsRoute();
        } catch (Throwable ignored) {
            // Fail open.
        }
        app.template.extension.phaseai.PhaseAiSettingsEntry.publishLauncherShortcut(
                context, SiderSettingsActivity.class);
    }

    /** Runtime telemetry gate: true suppresses the tracker calls the patch hooks. */
    public static boolean telemetryDisabled() {
        try {
            return SiderSettingsStatus.telemetry()
                    && app.template.extension.phaseai.PhaseAiSettings.effectiveBoolean(
                            app.template.extension.phaseai.PhaseAiSettings.TELEMETRY, true);
        } catch (Throwable failure) {
            return false; // fail open: run Sider's original behavior
        }
    }

    /** Firebase Analytics gate: drops every event/user-property dispatch. */
    public static boolean firebaseAnalyticsDisabled() {
        try {
            return SiderSettingsStatus.firebaseAnalytics()
                    && app.template.extension.phaseai.PhaseAiSettings.effectiveBoolean(
                            app.template.extension.phaseai.PhaseAiSettings.FIREBASE_ANALYTICS, true);
        } catch (Throwable failure) {
            return false; // fail open: run Sider's original behavior
        }
    }

    /** AWS Amplify Clickstream gate: drops Clickstream event recording. */
    public static boolean awsAnalyticsDisabled() {
        try {
            return SiderSettingsStatus.awsAnalytics()
                    && app.template.extension.phaseai.PhaseAiSettings.effectiveBoolean(
                            app.template.extension.phaseai.PhaseAiSettings.AWS_ANALYTICS, true);
        } catch (Throwable failure) {
            return false; // fail open: run Sider's original behavior
        }
    }

    /** Push gate: true stops the FCM startup initializer (no token registration). */
    public static boolean pushDisabled() {
        try {
            return SiderSettingsStatus.push()
                    && app.template.extension.phaseai.PhaseAiSettings.effectiveBoolean(
                            app.template.extension.phaseai.PhaseAiSettings.PUSH_NOTIFICATIONS, true);
        } catch (Throwable failure) {
            return false; // fail open: run Sider's original push registration
        }
    }

    /**
     * Prompt-promotion gate: drops upgrade-screen navigation events.
     *
     * PROMOTIONS_MODE is a String enum key (AUTO/ON/OFF); reading it as a boolean
     * threw ClassCastException and made AUTO behave like OFF. AUTO is the shared
     * default for a mode selector and preserves the default-on patch behavior;
     * only OFF (or Pause) lets prompts through again.
     */
    public static boolean promotionsSuppressed() {
        try {
            if (!SiderSettingsStatus.promotions()) return false;
            if (app.template.extension.phaseai.PhaseAiSettings.isPaused()) return false;
            String mode = app.template.extension.phaseai.PhaseAiSettings.savedString(
                    app.template.extension.phaseai.PhaseAiSettings.PROMOTIONS_MODE, "AUTO");
            return !"OFF".equals(mode);
        } catch (Throwable failure) {
            return false; // fail open: run Sider's original behavior
        }
    }

    /** Intent factory replacement used by the patched direct upgrade navigation path. */
    public static Intent suppressedUpgradeIntent(Context context) {
        if (context == null) return null;
        return new Intent(context, SiderNoopActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
    }

    /** Called from both patched androidx.providers instead of their original bodies. */
    public static void interceptGetCredential(
            Context context, Object request, Object cancellationSignal,
            Executor executor, Object callback) {
        try {
            synchronized (SiderHooks.class) {
                pendingCallback = callback;
                pendingExecutor = executor;
                pendingNonce = null;
            }
            String[] clientAndNonce =
                    app.template.extension.phaseai.shared.GoogleAccountBridge
                            .requestClientAndNonce(request);
            if (clientAndNonce != null && clientAndNonce.length == 2) {
                pendingNonce = clientAndNonce[1];
            }
            Intent intent = new Intent(context, SiderGoogleSignInActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Throwable failure) {
            Log.e(TAG, "Could not start native sign-in", failure);
            Executor deliveryExecutor = null;
            synchronized (SiderHooks.class) {
                deliveryExecutor = pendingExecutor;
                pendingCallback = null;
                pendingExecutor = null;
                pendingNonce = null;
            }
            final Object failedCallback = callback;
            final String message = failure.getMessage();
            if (deliveryExecutor != null) {
                deliveryExecutor.execute(() -> deliverError(failedCallback, message));
            } else {
                deliverError(failedCallback, message);
            }
        }
    }

    /** Current pending nonce for the MicroG sign-in configuration. */
    public static String readPendingNonce() {
        synchronized (SiderHooks.class) {
            return pendingNonce;
        }
    }

    /** Delivers MicroG's account result through the app's stored provider callback. */
    @SuppressWarnings("unchecked")
    public static void deliverNativeSignInResult(int resultCode, Intent data, String error) {
        Object callback;
        synchronized (SiderHooks.class) {
            callback = pendingCallback;
            pendingCallback = null;
            pendingNonce = null;
        }
        if (callback == null) {
            Log.e(TAG, "No pending callback; dropping result");
            return;
        }
        if (resultCode != Activity.RESULT_OK || data == null) {
            deliverError(callback, "User cancelled or no account returned");
            return;
        }
        try {
            Parcelable accountObj = data.getParcelableExtra("googleSignInAccount");
            if (accountObj == null) {
                deliverError(callback, "Sign-in returned no account");
                return;
            }
            app.template.extension.phaseai.shared.GoogleAccountBridge.AccountData account =
                    app.template.extension.phaseai.shared.GoogleAccountBridge
                            .parcelAccount(accountObj);
            // GoogleIdTokenCredential (4.2.1: sf7; 4.1.0: ve7) is CustomCredential(type,
            // bundle); constructor order: id, idToken, displayName, familyName, givenName,
            // profilePictureUri, phoneNumber.
            Class<?> credentialClass = loadFirst("sf7", "ve7");
            Constructor<?> credentialCtor = credentialClass.getDeclaredConstructor(
                    String.class, String.class, String.class, String.class, String.class,
                    Uri.class, String.class);
            credentialCtor.setAccessible(true);
            Object credential = credentialCtor.newInstance(
                    account.id,
                    account.idToken,
                    account.displayName,
                    account.familyName,
                    account.givenName,
                    account.photoUri == null ? null : Uri.parse(account.photoUri),
                    null);
            if (credential instanceof android.credentials.Credential) {
                throw new IllegalStateException("Unexpected framework credential type");
            }
            // GetCredentialResponse (4.2.1: zd7; 4.1.0: bd7) wraps the credential; its
            // declared constructor parameter type may be the credential base class, so
            // pick the single-argument constructor and let newInstance widen.
            Class<?> responseClass = loadFirst("zd7", "bd7");
            Constructor<?> responseCtor = null;
            for (Constructor<?> candidate : responseClass.getDeclaredConstructors()) {
                if (candidate.getParameterTypes().length == 1) {
                    responseCtor = candidate;
                    break;
                }
            }
            if (responseCtor == null) throw new NoSuchMethodException("No response single-arg ctor");
            responseCtor.setAccessible(true);
            Object response = responseCtor.newInstance(credential);
            // The app callback (obfuscated o05) exposes onResult(Object) as b(Object).
            Method onResult = findCallbackMethod(callback, "b");
            if (onResult == null) throw new NoSuchMethodException("No onResult on callback");
            onResult.setAccessible(true);
            Executor executor;
            synchronized (SiderHooks.class) {
                executor = pendingExecutor;
                pendingExecutor = null;
            }
            if (executor != null) {
                final Object cb = callback;
                final Object resp = response;
                executor.execute(() -> {
                    try {
                        onResult.invoke(cb, resp);
                    } catch (Throwable failure) {
                        Log.e(TAG, "Result delivery failed", failure);
                    }
                });
            } else {
                onResult.invoke(callback, response);
            }
        } catch (Throwable failure) {
            Log.e(TAG, "Could not deliver sign-in result", failure);
            deliverError(callback, failure.getMessage());
        }
    }

    /** Best-effort error delivery through the app callback's onError(Object). The app
     *  adapter receives android.credentials.GetCredentialException from the framework
     *  path, so the same type is built here; failures fall back to a plain exception. */
    private static void deliverError(Object callback, String message) {
        String text = message == null ? "Morphe native sign-in failed" : message;
        try {
            Method onError = findCallbackMethod(callback, "a");
            if (onError == null) return;
            onError.setAccessible(true);
            Object exception;
            try {
                Class<?> frameworkException =
                        Class.forName("android.credentials.GetCredentialException");
                exception = frameworkException.getConstructor(String.class)
                        .newInstance("androidx.credentials.errors.NO_CREDENTIAL");
            } catch (Throwable buildFailure) {
                exception = new Exception(text);
            }
            onError.invoke(callback, exception);
        } catch (Throwable failure) {
            Log.e(TAG, "Error delivery failed", failure);
        }
    }


    /** Resolves a host class by trying the current release name, then legacy names. */
    private static Class<?> loadFirst(String... names) throws ClassNotFoundException {
        ClassNotFoundException last = null;
        for (String name : names) {
            try {
                return Class.forName(name);
            } catch (ClassNotFoundException missing) {
                last = missing;
            }
        }
        throw last != null ? last : new ClassNotFoundException("No class name supplied");
    }

    private static Method findCallbackMethod(Object callback, String name) {
        for (Class<?> type = callback.getClass(); type != null && type != Object.class;
                type = type.getSuperclass()) {
            for (Method method : type.getDeclaredMethods()) {
                if (method.getName().equals(name)
                        && method.getParameterTypes().length == 1
                        && method.getParameterTypes()[0] == Object.class) {
                    return method;
                }
            }
        }
        return null;
    }
}
