package app.template.extension.phaseai.deepseek;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.ref.WeakReference;
import java.util.concurrent.Executor;

/** Bridges DeepSeek's framework Credential Manager request to native MicroG sign-in. */
public final class DeepSeekHooks {
    private static final String TAG = "MorpheDeepSeekAuth";
    private static Object pendingCallback;
    private static Executor pendingExecutor;

    /** DeepSeek's main activity, so the in-app entry has a window. */
    private static WeakReference<android.app.Activity> currentActivity;

    private DeepSeekHooks() {}

    /** Entry point for DeepSeek's patched application: publishes the long-press shortcut. */
    public static void publishLauncherShortcut(android.content.Context context) {
        app.template.extension.phaseai.PhaseAiSettingsEntry.publishLauncherShortcut(
                context, DeepSeekSettingsActivity.class);
    }

    /** Remembers DeepSeek's activity so the in-app settings entry has a window. */
    public static void captureActivity(android.app.Activity activity) {
        currentActivity = new WeakReference<>(activity);
        // Any navigation hides the entry; the settings page's own composition
        // shows it again, so it only ever sits on the settings screen.
        hideEntry();
    }

    /**
     * Shows the in-app "Morphe settings" FAB.
     *
     * Only called while DeepSeek's settings page is composed, and removed on
     * every navigation and on foregrounding, so the entry never appears on any
     * other screen.
     */
    public static void showSettingsEntry() {
        if (currentActivity == null) return;
        android.app.Activity activity = currentActivity.get();
        if (activity == null || activity.isFinishing()) return;
        app.template.extension.phaseai.PhaseAiSettingsEntry.showFab(activity, DeepSeekSettingsActivity.class);
    }

    /** Removes the in-app FAB entry (navigation away, or activity start/foreground). */
    public static void hideEntry() {
        if (currentActivity == null) return;
        android.app.Activity activity = currentActivity.get();
        if (activity == null) return;
        app.template.extension.phaseai.PhaseAiSettingsEntry.hideFab(activity);
    }

    /**
     * Applies Morphe's local settings layer to DeepSeek's knobs.
     *
     * DeepSeek's remote-settings getters (scope "main", class {@code Lm03;}) check
     * {@code kv_settings_<name>} in the default MMKV store first — before any cache
     * and before the server value — so writing that key wins unconditionally and is
     * not cached. Called at app start and after every settings change.
     *
     * <p>Client-side only: upload/file limits change the local file picker and
     * upload validation, not DeepSeek's server-side caps.</p>
     */
    public static void applyLocalSettings(android.content.Context context) {
        try {
            if (!DeepSeekSettingsStatus.knobs()) return;
            Object mmkv = defaultMmkv(context);
            if (mmkv != null) applyLocalSettings(mmkv);
        } catch (Throwable failure) {
            // Fail open: DeepSeek keeps its own values.
        }
    }

    /**
     * Applies only settings the user has actually saved (present in the settings store);
     * an untouched default must not overwrite a server-pushed value on every launch.
     * Package-private so unit tests can supply a fake MMKV object.
     */
    static void applyLocalSettings(Object mmkv) {
        try {
            if (!DeepSeekSettingsStatus.knobs() || mmkv == null) return;
            java.util.Map<String, Object> present =
                    app.template.extension.phaseai.PhaseAiSettings.exportValues();
            if (present.containsKey(app.template.extension.phaseai.PhaseAiSettings.DS_UPLOAD_SIZE)) {
                writeInt(mmkv, "kv_settings_max_upload_file_size", uploadSizeBytes());
            }
            if (present.containsKey(app.template.extension.phaseai.PhaseAiSettings.DS_FILE_COUNT)) {
                writeInt(mmkv, "kv_settings_max_input_file_count", fileCount());
            }
            if (present.containsKey(app.template.extension.phaseai.PhaseAiSettings.DS_PLAIN_COPY)) {
                writeBool(mmkv, "kv_settings_disable_single_dollar_latex", plainCopy());
                writeBool(mmkv, "kv_settings_copy_text_without_markdown_syntax", plainCopy());
            }
            if (present.containsKey(app.template.extension.phaseai.PhaseAiSettings.DS_WEBVIEW_REPORT)) {
                writeBool(mmkv, "kv_settings_enable_webview_content_report",
                        !webviewReportDisabled());
            }
            if (present.containsKey(app.template.extension.phaseai.PhaseAiSettings.DS_FILE_WITH_SEARCH)) {
                writeBool(mmkv, "kv_settings_allow_file_with_search", filesWithSearch());
            }
            // Rendering and search switches: local values beat any server-pushed
            // value (the getters read the local key first, uncached), so these
            // both override remote config and restore app defaults on demand.
            if (present.containsKey(app.template.extension.phaseai.PhaseAiSettings.DS_PLAIN_SELECT)) {
                writeBool(mmkv, "kv_settings_select_text_without_markdown_syntax",
                        plainTextSelection());
            }
            if (present.containsKey(app.template.extension.phaseai.PhaseAiSettings.DS_OPTIMIZE_MARKDOWN)) {
                writeBool(mmkv, "kv_settings_optimize_markdown", markdownOptimized());
            }
            if (present.containsKey(app.template.extension.phaseai.PhaseAiSettings.DS_SSE_MANUAL_SCROLL)) {
                writeBool(mmkv, "kv_settings_sse_auto_scroll_one_screen_v2",
                        manualScrollStreaming());
            }
            if (present.containsKey(app.template.extension.phaseai.PhaseAiSettings.DS_OVERFLOW_GUARD)) {
                writeBool(mmkv, "kv_settings_markdown_overflow_guard_enabled",
                        overflowGuardEnabled());
            }
            if (present.containsKey(app.template.extension.phaseai.PhaseAiSettings.DS_CONVERSATION_SEARCH)) {
                writeBool(mmkv, "kv_settings_conversation_search_enabled",
                        conversationSearchEnabled());
            }
            if (present.containsKey(app.template.extension.phaseai.PhaseAiSettings.DS_ALERTS)) {
                if (alertsSuppressed()) {
                    // The alert/banner getters read only the remote keys and treat the
                    // literal string "null" as "no alert"; deleting the keys restores the
                    // server value.
                    writeString(mmkv, "kv_remote_settings_alert", "null");
                    writeString(mmkv, "kv_remote_settings_banner", "null");
                    writeString(mmkv, "kv_remote_settings_welcome_msg", "");
                } else {
                    remove(mmkv, "kv_remote_settings_alert");
                    remove(mmkv, "kv_remote_settings_banner");
                    remove(mmkv, "kv_remote_settings_welcome_msg");
                }
            }
        } catch (Throwable failure) {
            // Fail open: DeepSeek keeps its own values.
        }
    }

    private static int uploadSizeBytes() {
        int megabytes = app.template.extension.phaseai.PhaseAiSettings.savedInt(
                app.template.extension.phaseai.PhaseAiSettings.DS_UPLOAD_SIZE, 1024);
        return Math.max(1, megabytes) * 1024 * 1024;
    }

    private static int fileCount() {
        return app.template.extension.phaseai.PhaseAiSettings.savedInt(
                app.template.extension.phaseai.PhaseAiSettings.DS_FILE_COUNT, 200);
    }

    private static boolean plainCopy() {
        return app.template.extension.phaseai.PhaseAiSettings.savedBoolean(
                app.template.extension.phaseai.PhaseAiSettings.DS_PLAIN_COPY, true);
    }

    private static boolean webviewReportDisabled() {
        return app.template.extension.phaseai.PhaseAiSettings.savedBoolean(
                app.template.extension.phaseai.PhaseAiSettings.DS_WEBVIEW_REPORT, true);
    }

    private static boolean filesWithSearch() {
        return app.template.extension.phaseai.PhaseAiSettings.savedBoolean(
                app.template.extension.phaseai.PhaseAiSettings.DS_FILE_WITH_SEARCH, true);
    }

    private static boolean plainTextSelection() {
        return app.template.extension.phaseai.PhaseAiSettings.savedBoolean(
                app.template.extension.phaseai.PhaseAiSettings.DS_PLAIN_SELECT, true);
    }

    private static boolean markdownOptimized() {
        return app.template.extension.phaseai.PhaseAiSettings.savedBoolean(
                app.template.extension.phaseai.PhaseAiSettings.DS_OPTIMIZE_MARKDOWN, true);
    }

    private static boolean manualScrollStreaming() {
        return app.template.extension.phaseai.PhaseAiSettings.savedBoolean(
                app.template.extension.phaseai.PhaseAiSettings.DS_SSE_MANUAL_SCROLL, true);
    }

    private static boolean overflowGuardEnabled() {
        return app.template.extension.phaseai.PhaseAiSettings.savedBoolean(
                app.template.extension.phaseai.PhaseAiSettings.DS_OVERFLOW_GUARD, true);
    }

    private static boolean conversationSearchEnabled() {
        return app.template.extension.phaseai.PhaseAiSettings.savedBoolean(
                app.template.extension.phaseai.PhaseAiSettings.DS_CONVERSATION_SEARCH, true);
    }

    private static boolean alertsSuppressed() {
        return app.template.extension.phaseai.PhaseAiSettings.savedBoolean(
                app.template.extension.phaseai.PhaseAiSettings.DS_ALERTS, true);
    }

    /** DeepSeek app-start account hook, called after the default MMKV store is ready. */
    public static void onAccountsStart(android.content.Context context) {
        app.template.extension.phaseai.deepseek.DeepSeekAccounts.onAppStart(context);
    }

    /** DeepSeek session-save hook, called after {@code key_user_info} is written. */
    public static void onAccountsSaved(String session) {
        app.template.extension.phaseai.deepseek.DeepSeekAccounts.onSessionSaved(session);
    }

    /** MMKV's default instance through reflection (the extension does not bundle MMKV). */
    static Object defaultMmkv(android.content.Context context) throws Throwable {
        Class<?> clazz = Class.forName("com.tencent.mmkv.MMKV");
        return resolveDefaultInstanceMethod(clazz).invoke(null);
    }

    /**
     * Resolves MMKV's static no-arg singleton getter structurally: old builds name it l(),
     * newer builds rename it to m(). Hardcoding either name breaks the other version.
     */
    static java.lang.reflect.Method resolveDefaultInstanceMethod(Class<?> mmkvClass)
            throws NoSuchMethodException {
        for (java.lang.reflect.Method method : mmkvClass.getMethods()) {
            if (java.lang.reflect.Modifier.isStatic(method.getModifiers())
                    && method.getParameterTypes().length == 0
                    && mmkvClass.isAssignableFrom(method.getReturnType())) {
                return method;
            }
        }
        throw new NoSuchMethodException("No default MMKV singleton getter on " + mmkvClass.getName());
    }

    private static void writeBool(Object mmkv, String key, boolean value) throws Throwable {
        mmkv.getClass().getMethod("putBoolean", String.class, boolean.class)
                .invoke(mmkv, key, value);
    }

    private static void writeInt(Object mmkv, String key, int value) throws Throwable {
        mmkv.getClass().getMethod("putInt", String.class, int.class)
                .invoke(mmkv, key, value);
    }

    private static void writeString(Object mmkv, String key, String value) throws Throwable {
        mmkv.getClass().getMethod("putString", String.class, String.class)
                .invoke(mmkv, key, value);
    }

    private static void remove(Object mmkv, String key) throws Throwable {
        mmkv.getClass().getMethod("remove", String.class).invoke(mmkv, key);
    }

    /**
     * Model-picker gate for DeepSeek's Expert and Vision entries: the constructor
     * invokes this with the model type and its own switchable flag. Fail open to the
     * host flag unless the patch is installed and its setting is on.
     */
    public static boolean expertOrVisionSwitchable(String modelType, boolean switchable) {
        try {
            if (switchable) return true;
            if (!"expert".equals(modelType) && !"vision".equals(modelType)) return false;
            return DeepSeekSettingsStatus.expertVision()
                    && app.template.extension.phaseai.PhaseAiSettings.effectiveBoolean(
                            app.template.extension.phaseai.PhaseAiSettings.DS_EXPERT_VISION_MODELS, false);
        } catch (Throwable failure) {
            return switchable; // fail open: keep DeepSeek's original visibility
        }
    }

    /** Runtime update-prompt gate: true skips the automatic update check at launch/chat. */
    public static boolean updatePromptsDisabled() {
        try {
            return DeepSeekSettingsStatus.updatePrompts()
                    && app.template.extension.phaseai.PhaseAiSettings.effectiveBoolean(
                            app.template.extension.phaseai.PhaseAiSettings.DS_UPDATE_PROMPTS, true);
        } catch (Throwable failure) {
            return false; // fail open: keep DeepSeek's original update prompt behavior
        }
    }

    /** Runtime telemetry gate: true suppresses the tracker calls the patch hooks. */
    public static boolean telemetryDisabled() {
        try {
            return DeepSeekSettingsStatus.trackers()
                    && app.template.extension.phaseai.PhaseAiSettings.effectiveBoolean(
                            app.template.extension.phaseai.PhaseAiSettings.TELEMETRY, true);
        } catch (Throwable failure) {
            return false; // fail open: run DeepSeek's original behavior
        }
    }

    public static void startNativeSignIn(
            Context context,
            Object request,
            Object cancellationSignal,
            Object executor,
            Object callback) {
        if (context == null || callback == null) return;
        pendingCallback = callback;
        pendingExecutor = executor instanceof Executor
                ? (Executor) executor : new android.os.Handler(android.os.Looper.getMainLooper())::post;
        Intent intent = new Intent().setClassName(
                context.getPackageName(), DeepSeekGoogleSignInActivity.class.getName());
        if (!(context instanceof Activity)) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
    }

    public static void deliverNativeSignInResult(int resultCode, Intent data, String error) {
        Object callback = pendingCallback;
        Executor executor = pendingExecutor;
        pendingCallback = null;
        pendingExecutor = null;
        if (callback == null || executor == null) return;
        executor.execute(() -> {
            try {
                Object account = data == null ? null : data.getParcelableExtra("googleSignInAccount");
                if (account != null && error == null) {
                    invokeResult(callback, createCredentialResponse(account));
                } else {
                    String type = resultCode == Activity.RESULT_CANCELED
                            ? "android.credentials.GetCredentialException.TYPE_USER_CANCELED"
                            : "android.credentials.GetCredentialException.TYPE_NO_CREDENTIAL";
                    invokeError(callback, createCredentialException(type,
                            error == null ? "Google sign-in was not completed" : error));
                }
            } catch (Throwable failure) {
                Log.e(TAG, "Failed to deliver native sign-in result", failure);
            }
        });
    }

    /** First existing class from old/new obfuscated names (R8 renames across versions). */
    private static Class<?> firstClass(String... names) throws ClassNotFoundException {
        for (String name : names) {
            try {
                return Class.forName(name);
            } catch (ClassNotFoundException ignored) {
                // Try the next version's name.
            }
        }
        throw new ClassNotFoundException("None of " + java.util.Arrays.toString(names) + " found");
    }

    /**
     * Builds DeepSeek's own GetCredentialResponse: the GoogleIdTokenCredential
     * (2.10.0 z95, `.nov` hc5, genuine 2.10.4 nd5; id, idToken, displayName, familyName, givenName, photoUri,
     * phoneNumber) is wrapped by f85 / na5 / tb5, exactly what the Credential Manager callback
     * expects. Field mapping is MicroG's own GoogleSignInAccount JSON layout:
     * b=id, c=tokenId(JWT), d=email, e=displayName, f=photoUrl(Uri), g=serverAuthCode,
     * k=givenName, l=familyName.
     */
    private static Object createCredentialResponse(Object account) throws Exception {
        Class<?> credentialClass = firstCredentialClass("z95", "hc5", "nd5", "uj5");
        Object photoField = field(account, "f");
        android.net.Uri photoUri = photoField instanceof android.net.Uri
                ? (android.net.Uri) photoField
                : photoField instanceof String && !((String) photoField).isEmpty()
                        ? android.net.Uri.parse((String) photoField) : null;
        Object googleIdToken = credentialClass.getConstructor(
                String.class, String.class, String.class, String.class,
                String.class, android.net.Uri.class, String.class
        ).newInstance(
                requiredField(account, "b"),   // id (obfuscated account id)
                requiredField(account, "c"),   // idToken (tokenId)
                stringField(account, "e"),     // displayName
                stringField(account, "l"),     // familyName
                stringField(account, "k"),     // givenName
                photoUri,                      // photoUri
                null                           // phoneNumber
        );

        Class<?> responseClass = firstResponseClass(credentialClass, "f85", "na5", "tb5", "ai5");
        Constructor<?> responseConstructor = null;
        for (Constructor<?> candidate : responseClass.getDeclaredConstructors()) {
            Class<?>[] parameters = candidate.getParameterTypes();
            if (parameters.length == 1 && parameters[0].isAssignableFrom(credentialClass)) {
                responseConstructor = candidate;
                break;
            }
        }
        if (responseConstructor == null) {
            throw new NoSuchMethodException("No single-arg constructor on " + responseClass.getName());
        }
        responseConstructor.setAccessible(true);
        return responseConstructor.newInstance(googleIdToken);
    }

    /**
     * Builds the app's own GetCredentialException (2.10.0 b85, `.nov` ja5, genuine 2.10.4 ob5/nb8): the 2-arg
     * (type, message) constructor, so the app callback accepts it after its cast.
     */
    private static Object createCredentialException(String type, String message) throws Exception {
        for (String name : new String[]{"b85", "ja5"}) {
            try {
                Class<?> exceptionClass = Class.forName(name);
                for (Constructor<?> candidate : exceptionClass.getDeclaredConstructors()) {
                    Class<?>[] parameters = candidate.getParameterTypes();
                    if (parameters.length == 2 && parameters[0] == String.class
                            && parameters[1] == String.class) {
                        candidate.setAccessible(true);
                        return candidate.newInstance(type, message);
                    }
                }
            } catch (ClassNotFoundException ignored) {
                // Try the next version's name.
            }
        }
        // Genuine 2.10.4: ob5 is TYPE_USER_CANCELED, nb8 is TYPE_NO_CREDENTIAL;
        // 2.11.1: vh5 is TYPE_USER_CANCELED, ug8 is TYPE_NO_CREDENTIAL.
        // Both extend the abstract base with a one-arg message constructor.
        boolean userCanceled = type != null && type.contains("TYPE_USER_CANCELED");
        for (String fallback : userCanceled ? new String[]{"vh5", "ob5"} : new String[]{"ug8", "nb8"}) {
            try {
                Class<?> exceptionClass = Class.forName(fallback);
                Constructor<?> constructor = exceptionClass.getConstructor(String.class);
                constructor.setAccessible(true);
                return constructor.newInstance(message);
            } catch (ClassNotFoundException | NoSuchMethodException ignored) {
                // Try the next version's exception class.
            }
        }
        Class<?> exceptionClass = Class.forName("android.credentials.GetCredentialException");
        for (Constructor<?> candidate : exceptionClass.getDeclaredConstructors()) {
            Class<?>[] parameters = candidate.getParameterTypes();
            if (parameters.length == 2 && parameters[0] == String.class
                    && parameters[1] == String.class) {
                candidate.setAccessible(true);
                return candidate.newInstance(type, message);
            }
        }
        throw new NoSuchMethodException("No " + exceptionClass.getName() + " constructor");
    }

    /** Shape-matched credential response classes: old/new/fake and genuine 2.10.4 names collide. */
    private static Class<?> firstCredentialClass(String... names) throws Exception {
        for (String name : names) {
            try {
                Class<?> candidate = Class.forName(name);
                if (candidate.getConstructor(
                        String.class, String.class, String.class, String.class,
                        String.class, android.net.Uri.class, String.class) != null) {
                    return candidate;
                }
            } catch (ClassNotFoundException | NoSuchMethodException ignored) {
                // Name is unrelated in this build.
            }
        }
        throw new ClassNotFoundException("No shape-matched GoogleIdTokenCredential class");
    }

    private static Class<?> firstResponseClass(Class<?> credentialClass, String... names)
            throws Exception {
        for (String name : names) {
            try {
                Class<?> candidate = Class.forName(name);
                for (Constructor<?> constructor : candidate.getDeclaredConstructors()) {
                    Class<?>[] parameters = constructor.getParameterTypes();
                    if (parameters.length == 1 && parameters[0].isAssignableFrom(credentialClass)) {
                        return candidate;
                    }
                }
            } catch (ClassNotFoundException ignored) {
                // Name is unrelated in this build.
            }
        }
        throw new ClassNotFoundException("No shape-matched GetCredentialResponse class");
    }

    /** The Credential Manager callback exposes onResult; error is c() (old) / j() (new). */
    private static void invokeResult(Object callback, Object response) throws Exception {
        invokeCallback(callback, "onResult", response);
    }

    private static void invokeError(Object callback, Object failure) throws Exception {
        // Framework callbacks use onError; app callbacks use c(Object) or j(Object).
        NoSuchMethodException lastFailure = null;
        for (String name : new String[]{"onError", "j", "c", "f"}) {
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

    private static String requiredField(Object target, String name) throws Exception {
        String value = stringField(target, name);
        if (value == null || value.isEmpty()) {
            throw new IllegalStateException("Google account has no value for field " + name);
        }
        return value;
    }

    private static String stringField(Object target, String name) throws Exception {
        Object value = field(target, name);
        return value == null ? null : value.toString();
    }

    private static Object field(Object target, String name) throws Exception {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(target);
    }
}