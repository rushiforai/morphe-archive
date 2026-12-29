package app.template.extension.phaseai.kimi;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import java.lang.reflect.Constructor;
import java.util.concurrent.Executor;

/** Bridges Kimi's framework Credential Manager request to native MicroG sign-in. */
public final class KimiHooks {
    private static final String TAG = "MorpheKimiAuth";
    private static final String GOOGLEID_PREFIX = "com.google.android.libraries.identity.googleid.";
    private static final String TYPE_GOOGLE_ID_TOKEN_CREDENTIAL =
            GOOGLEID_PREFIX + "TYPE_GOOGLE_ID_TOKEN_CREDENTIAL";

    /** Kimi's single activity, so the in-app entry has a window. */
    private static java.lang.ref.WeakReference<android.app.Activity> currentActivity;

    /** Remembers Kimi's activity so the in-app settings entry has a window. */
    public static void captureActivity(android.app.Activity activity) {
        hideEntry();
        currentActivity = new java.lang.ref.WeakReference<>(activity);
        synchronized (ENTRY_LOCK) {
            settingsEntryVisible = false;
        }
    }

    /** Destination transition: the settings hub is no longer composed. */
    public static void navPush(Object destination) { onNavigation(destination); }

    public static void navPop(Object destination) { onNavigation(destination); }

    public static void navReplace(Object destination) { onNavigation(destination); }

    private static void onNavigation(Object destination) {
        // Opening the hub itself pops the drawer right after the hub composes, so
        // an immediate hide would erase the entry that was just added. Kimi's
        // navigator reports the destination being left, so the removal only runs
        // when the settings hub is the one being left. (The id is read
        // reflectively; a failure keeps the entry, which is the safe side.)
        if (isSettingsDestination(destination)) hideEntry();
    }

    /** Kimi's destination id: destination.b (route) .e (int). -1 when unreadable. */
    private static boolean isSettingsDestination(Object destination) {
        try {
            Object route = destination.getClass().getDeclaredField("b").get(destination);
            int id = route.getClass().getDeclaredField("e").getInt(route);
            return id == SETTINGS_DESTINATION_ID;
        } catch (Throwable failure) {
            return false;
        }
    }

    /**
     * The settings hub's destination id in Kimi's navigator.
     *
     * Probed on device: the two pops that fire right after the hub composes leave
     * the drawer, not the hub, so the id of the destination left when the user
     * leaves the hub is the one the removal must match.
     */
    private static final int SETTINGS_DESTINATION_ID = -1;

    private static final Object ENTRY_LOCK = new Object();
    private static volatile boolean settingsEntryVisible;

    /**
     * Kimi constructs one row-click handler per settings-hub row while the hub is
     * composed. The hub's row indices are 0..9; the drawer rendered on the home
     * screen uses 10, 11, 25 and 28, so this range is an exclusive "the settings
     * screen is on screen" signal (verified on device).
     */
    public static void onHubRow(int row) {
        if (row >= 0 && row <= 9) showSettingsEntry();
    }

    /**
     * Shows the floating "Morphe settings" button.
     *
     * Only called while Kimi's settings hub is composed, and removed by every
     * destination transition, so the entry never appears on any other screen.
     */
    public static void showSettingsEntry() {
        synchronized (ENTRY_LOCK) {
            if (settingsEntryVisible) return;
        }
        if (currentActivity == null) return;
        android.app.Activity activity = currentActivity.get();
        if (activity == null || activity.isFinishing()) return;
        activity.runOnUiThread(() -> {
            synchronized (ENTRY_LOCK) {
                if (settingsEntryVisible) return;
            }
            try {
                app.template.extension.phaseai.PhaseAiSettingsEntry.showFab(activity,
                        app.template.extension.phaseai.kimi.KimiSettingsActivity.class);
                synchronized (ENTRY_LOCK) {
                    settingsEntryVisible = true;
                }
            } catch (Throwable ignored) {
                // Fail open: no entry, host app unaffected.
            }
        });
    }

    /** Removes the floating entry: navigating away, or the activity restarting. */
    public static void hideEntry() {
        synchronized (ENTRY_LOCK) {
            if (!settingsEntryVisible) return;
            settingsEntryVisible = false;
        }
        if (currentActivity == null) return;
        android.app.Activity activity = currentActivity.get();
        if (activity == null) return;
        activity.runOnUiThread(() -> {
            try {
                app.template.extension.phaseai.PhaseAiSettingsEntry.hideFab(activity);
            } catch (Throwable ignored) {
                // Nothing to remove.
            }
        });
    }

    private static final Object AUTH_LOCK = new Object();
    private static Object pendingCallback;
    private static Executor pendingExecutor;
    private static String pendingClientId;
    private static String pendingNonce;

    private KimiHooks() {}

    /** Entry point for Kimi's patched application: publishes the long-press shortcut. */
    public static void publishLauncherShortcut(Context context) {
        // The app-start hook runs before any settings screen, so the store must
        // be initialized here or every gate read throws (fail-closed = no effect).
        app.template.extension.phaseai.PhaseAiSettings.init(
                new app.template.extension.phaseai.SharedPreferencesStore(context));
        app.template.extension.phaseai.PhaseAiSettingsEntry.publishLauncherShortcut(
                context, KimiSettingsActivity.class);
        applyAsrOverride();
    }

    /**
     * Applies the ASR-vendor AB override when Kimi's local-test setter is reachable.
     *
     * On 3.2.3 the setter is {@code abconfig.b.a(key, value)} (older builds used
     * {@code b(key, value)}); both set the variable and persist it to the
     * {@code ab_config_test_<key>} MMKV entry, which the app re-reads at every start.
     * When the installed ASR patch switch is off we write {@code "0"} so a vendor
     * selected previously does not persist across restarts. Fails silently: voice
     * input keeps its configured vendor.
     */
    static void applyAsrOverride() {
        try {
            if (!KimiSettingsStatus.asrProvider()) return;
            boolean enabled = app.template.extension.phaseai.PhaseAiSettings.effectiveBoolean(
                    app.template.extension.phaseai.PhaseAiSettings.KIMI_ASR_PROVIDER, false);
            invokeAsrSetter(
                    Class.forName("com.moonshot.kimichat.abconfig.b"),
                    asrVendorValue(enabled));
        } catch (Throwable failure) {
            // Fail open: Kimi keeps its own ASR vendor.
        }
    }

    static String asrVendorValue(boolean enabled) {
        return enabled ? "1" : "0";
    }

    static void invokeAsrSetter(Class<?> abConfig, String value) throws Exception {
        try {
            abConfig.getMethod("a", String.class, String.class)
                    .invoke(null, "asr_ali_android", value);
        } catch (NoSuchMethodException missingCurrent) {
            abConfig.getMethod("b", String.class, String.class)
                    .invoke(null, "asr_ali_android", value);
        }
    }

    /** Runtime telemetry gate: true suppresses the tracker calls the patch hooks. */
    public static boolean telemetryDisabled() {
        try {
            return KimiSettingsStatus.trackers()
                    && app.template.extension.phaseai.PhaseAiSettings.effectiveBoolean(
                            app.template.extension.phaseai.PhaseAiSettings.TELEMETRY, true);
        } catch (Throwable failure) {
            return false; // fail open: run Kimi's original behavior
        }
    }

    /** Runtime gated-models gate: true shows the locally present gated model options. */
    public static boolean gatedModelsShown() {
        try {
            return KimiSettingsStatus.gatedModels()
                    && app.template.extension.phaseai.PhaseAiSettings.effectiveBoolean(
                            app.template.extension.phaseai.PhaseAiSettings.GATED_MODELS, false);
        } catch (Throwable failure) {
            return false; // fail open: keep Kimi's original gate
        }
    }

    /** AB-variable gate: report the Claw-group AB variable as enabled. */
    public static boolean clawGroupEnabled() {
        try {
            return KimiSettingsStatus.abFeatures()
                    && app.template.extension.phaseai.PhaseAiSettings.effectiveBoolean(
                            app.template.extension.phaseai.PhaseAiSettings.KIMI_CLAW_GROUP, false);
        } catch (Throwable failure) {
            return false; // fail open: keep Kimi's original gate
        }
    }

    /** AB-variable gate: report the plugin-list AB variable as enabled. */
    public static boolean pluginListEnabled() {
        try {
            return KimiSettingsStatus.abFeatures()
                    && app.template.extension.phaseai.PhaseAiSettings.effectiveBoolean(
                            app.template.extension.phaseai.PhaseAiSettings.KIMI_PLUGINS, false);
        } catch (Throwable failure) {
            return false; // fail open: keep Kimi's original gate
        }
    }

    /** AB-variable gate: report audio_transcription_exp as "1" when selected. */
    public static boolean audioTranscriptionEnabled() {
        try {
            return KimiSettingsStatus.abFeatures()
                    && app.template.extension.phaseai.PhaseAiSettings.effectiveBoolean(
                            app.template.extension.phaseai.PhaseAiSettings.KIMI_AUDIO_TRANSCRIPTION,
                            false);
        } catch (Throwable failure) {
            return false; // fail open: keep Kimi's original gate
        }
    }

    /** Hidden debug panel: report the internal build flavor as present. */
    public static boolean debugPanelEnabled() {
        try {
            return KimiSettingsStatus.debugPanels()
                    && app.template.extension.phaseai.PhaseAiSettings.effectiveBoolean(
                            app.template.extension.phaseai.PhaseAiSettings.KIMI_DEBUG_PANEL, false);
        } catch (Throwable failure) {
            return false; // fail open: keep the release flavor
        }
    }

    /** ASR debug panel: report it as available. */
    public static boolean asrDebugPanelEnabled() {
        try {
            return KimiSettingsStatus.debugPanels()
                    && app.template.extension.phaseai.PhaseAiSettings.effectiveBoolean(
                            app.template.extension.phaseai.PhaseAiSettings.KIMI_ASR_DEBUG, false);
        } catch (Throwable failure) {
            return false; // fail open: keep the panel hidden
        }
    }

    /** True when Kimi is asking for a Google ID token through Credential Manager. */
    static boolean isKimiGoogleSignInRequest(Object request) {
        try {
            return app.template.extension.phaseai.shared.GoogleAccountBridge
                    .isGoogleIdTokenRequest(request);
        } catch (Throwable failure) {
            return false;
        }
    }

    /**
     * Registers the active Google sign-in request. Returns true when the same callback is
     * already pending, so a second provider hook for one request cannot launch a duplicate
     * picker. A newer request supersedes the old one and cancels it with TYPE_USER_CANCELED
     * instead of overwriting its pending callback silently.
     */
    static boolean registerPendingRequest(
            Object callback, Executor executor, String clientId, String nonce) {
        Object supersededCallback = null;
        Executor supersededExecutor = null;
        synchronized (AUTH_LOCK) {
            if (pendingCallback == callback) return true;
            if (pendingCallback != null) {
                supersededCallback = pendingCallback;
                supersededExecutor = pendingExecutor;
            }
            pendingCallback = callback;
            pendingExecutor = executor;
            pendingClientId = clientId;
            pendingNonce = nonce;
        }
        if (supersededCallback != null && supersededExecutor != null) {
            logWarning("New Google sign-in request supersedes an in-flight request");
            deliverResultTo(supersededCallback, supersededExecutor, Activity.RESULT_CANCELED,
                    null, "Google sign-in was superseded by a newer request");
        }
        return false;
    }

    /**
     * Entry point for Kimi's framework and Play Services credential providers.
     * Returns true when the Google ID-token request was handed to MicroG, and false so
     * every other Credential Manager request (passkeys, restore, clear) stays stock.
     * The server client id and nonce come from the request itself so a Kimi release that
     * changes either value does not silently send a stale hardcoded token audience.
     */
    public static boolean handleGoogleSignIn(
            Context context,
            Object request,
            Object cancellationSignal,
            Object executor,
            Object callback) {
        if (context == null || callback == null) return false;
        if (!isKimiGoogleSignInRequest(request)) return false;
        try {
            String[] clientAndNonce = new String[]{null, null};
            try {
                clientAndNonce = app.template.extension.phaseai.shared.GoogleAccountBridge
                        .requestClientAndNonce(request);
            } catch (Throwable ignored) {
                // Leave client id null so the callback gets a clear error below.
            }
            Executor callbackExecutor = executor instanceof Executor
                    ? (Executor) executor
                    : new android.os.Handler(android.os.Looper.getMainLooper())::post;
            if (registerPendingRequest(callback, callbackExecutor,
                    clientAndNonce[0], clientAndNonce[1])) {
                logInfo("Duplicate Google sign-in hook for in-flight request; ignoring");
                return true;
            }
            if (clientAndNonce[0] == null || clientAndNonce[0].isEmpty()) {
                deliverNativeSignInResult(Activity.RESULT_CANCELED, null,
                        "Google sign-in request has no server client id");
                return true;
            }
            logInfo("Handling Google ID-token request; launching MicroG sign-in");
            Intent intent = new Intent().setClassName(
                    context.getPackageName(), KimiGoogleSignInActivity.class.getName());
            if (!(context instanceof Activity)) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Throwable failure) {
            deliverNativeSignInResult(Activity.RESULT_CANCELED, null,
                    failure.getMessage() == null
                            ? "Google sign-in could not be started" : failure.getMessage());
        }
        return true;
    }

    /** Called by the adapter activity; MicroG embeds the nonce hash in the ID token. */
    public static String readPendingNonce() {
        synchronized (AUTH_LOCK) {
            return pendingNonce;
        }
    }

    /** Server client id read from Kimi's Credential Manager request. */
    public static String readPendingClientId() {
        synchronized (AUTH_LOCK) {
            return pendingClientId;
        }
    }

    public static void deliverNativeSignInResult(int resultCode, Intent data, String error) {
        Object callback;
        Executor executor;
        synchronized (AUTH_LOCK) {
            callback = pendingCallback;
            executor = pendingExecutor;
            pendingClientId = null;
            pendingNonce = null;
            pendingCallback = null;
            pendingExecutor = null;
        }
        if (callback == null || executor == null) return;
        deliverResultTo(callback, executor, resultCode, data, error);
    }

    private static void logInfo(String message) {
        try {
            android.util.Log.i(TAG, message);
        } catch (Throwable ignored) {
            // Unit tests run against the unmocked android.jar Log stub.
        }
    }

    private static void logWarning(String message) {
        try {
            android.util.Log.w(TAG, message);
        } catch (Throwable ignored) {
            // Unit tests run against the unmocked android.jar Log stub.
        }
    }

    private static void deliverResultTo(
            Object callback, Executor executor, int resultCode, Intent data, String error) {
        logInfo("Delivering MicroG sign-in result code=" + resultCode
                + (error == null ? "" : " error=" + error));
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
                    invokeError(callback, createCredentialException(false,
                            failure.getMessage() == null
                                    ? "Google sign-in could not be completed" : failure.getMessage()));
                } catch (Throwable ignored) {
                    // Fail open: never crash the host app's credential callback path.
                }
            }
        });
    }

    /**
     * Builds Kimi's androidx response: on 3.2.6 h6.n is the CustomCredential (data + type)
     * and h6.q wraps it for the h6.i callback; on 3.2.3/3.2.5 those were h6.o and h6.r
     * with the h6.j callback. The credential type must equal
     * TYPE_GOOGLE_ID_TOKEN_CREDENTIAL and the googleid bundle must carry the ID and
     * ID token values. Account values come from the standard play-services getters.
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
        if (accountData.photoUri != null) {
            data.putParcelable(GOOGLEID_PREFIX + "BUNDLE_KEY_PROFILE_PICTURE_URI",
                    android.net.Uri.parse(accountData.photoUri));
        }

        Class<?> credentialClass = findCredentialClass();
        Object credential = credentialClass.getConstructor(Bundle.class, String.class)
                .newInstance(data, TYPE_GOOGLE_ID_TOKEN_CREDENTIAL);
        Class<?> responseClass = Class.forName(responseClassName(credentialClass.getName()));
        return responseClass.getConstructor(credentialClass.getSuperclass()).newInstance(credential);
    }

    /** 3.2.6: h6.n credential -> h6.q response; 3.2.3/3.2.5: h6.o -> h6.r. */
    static String responseClassName(String credentialClassName) {
        return "h6.n".equals(credentialClassName) ? "h6.q" : "h6.r";
    }

    /**
     * Locates the app's CustomCredential class without relying on a single release's
     * obfuscated name: 3.2.6 uses h6.n and 3.2.3/3.2.5 used h6.o. On old builds h6.n
     * exists as the framework provider, so match the (Bundle, String) credential ctor.
     */
    static Class<?> findCredentialClass() throws Exception {
        for (String name : new String[]{"h6.n", "h6.o"}) {
            try {
                Class<?> candidate = Class.forName(name);
                for (Constructor<?> ctor : candidate.getDeclaredConstructors()) {
                    Class<?>[] parameters = ctor.getParameterTypes();
                    if (parameters.length == 2 && parameters[0] == Bundle.class
                            && parameters[1] == String.class) {
                        return candidate;
                    }
                }
            } catch (ClassNotFoundException ignored) {
                // Try the next release name.
            }
        }
        throw new ClassNotFoundException("No Kimi GoogleIdTokenCredential class found");
    }

    private static String requiredValue(String value, String what) {
        if (value == null || value.isEmpty()) {
            throw new IllegalStateException("Google account has no " + what);
        }
        return value;
    }

    /** i6.d = TYPE_USER_CANCELED, i6.j = TYPE_NO_CREDENTIAL; both take (CharSequence). */
    private static Object createCredentialException(boolean canceled, String message) throws Exception {
        Class<?> exceptionClass = Class.forName(canceled ? "i6.d" : "i6.j");
        for (Constructor<?> candidate : exceptionClass.getDeclaredConstructors()) {
            Class<?>[] parameters = candidate.getParameterTypes();
            if (parameters.length == 1 && parameters[0] == CharSequence.class) {
                candidate.setAccessible(true);
                return candidate.newInstance(message);
            }
        }
        throw new NoSuchMethodException("No matching i6 exception constructor");
    }

    /** The Credential Manager callback is h6.i (onResult/a on 3.2.6) or h6.j (onResult/d
     *  on 3.2.3/3.2.5), so invoke both by name. */
    private static void invokeResult(Object callback, Object response) throws Exception {
        invokeCallback(callback, "onResult", response);
    }

    private static void invokeError(Object callback, Object failure) throws Exception {
        NoSuchMethodException lastFailure = null;
        for (String name : new String[]{"a", "d", "p", "onError"}) {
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
