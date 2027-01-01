package app.mcpengu.extension.sbrpasskey;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.KeyguardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.hardware.biometrics.BiometricManager;
import android.hardware.biometrics.BiometricPrompt;
import android.os.Build;
import android.os.CancellationSignal;
import android.os.Handler;
import android.os.Looper;
import android.security.keystore.KeyPermanentlyInvalidatedException;
import android.security.keystore.UserNotAuthenticatedException;
import android.util.Log;
import android.widget.Toast;

import app.mcpengu.extension.sbraccount.SamsungAccountBridge;
import app.mcpengu.extension.sbraccount.SamsungPassBridge;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;

/**
 * Built-in non-root WebAuthn / Passkey Platform Authenticator and smart CredMan router.
 *
 * <p>Intercepts {@code org.chromium.components.webauthn.cred_man.CredManHelper} calls so that:
 * <ul>
 *   <li>When signed with Samsung's privileged permissions, stock behavior is untouched.</li>
 *   <li>In {@code MODE_AUTO} (default): delegates to a third-party Credential Manager provider
 *       (e.g., Bitwarden) if one is enabled, and transparently falls back to the
 *       built-in EC P-256 passkey vault on non-cancellation errors (e.g., allowlist signature
 *       rejection). If no third-party CredMan provider is active (e.g., stock Samsung Pass + GMS),
 *       handles passkeys directly using the built-in vault.</li>
 *   <li>In {@code MODE_BUILTIN}: always uses the built-in passkey vault.</li>
 *   <li>In {@code MODE_CREDMAN_ONLY}: always routes to Android Credential Manager.</li>
 *   <li>In {@code MODE_DISABLED}: disables WebAuthn / passkeys.</li>
 * </ul>
 */
public final class PasskeyAuthenticator {
    private static final String TAG = "app.mcpengu.sbr.Passkey";

    public static final int MODE_AUTO = 0;
    public static final int MODE_BUILTIN = 1;
    public static final int MODE_CREDMAN_ONLY = 2;
    public static final int MODE_DISABLED = 3;

    private static final String PREFS_NAME = "mcpengu_passkey_prefs";
    private static final String KEY_MODE = "passkey_mode";

    // org.chromium.blink.mojom.AuthenticatorStatus
    private static final int STATUS_SUCCESS = 0;
    private static final int STATUS_NOT_ALLOWED_ERROR = 2;
    private static final int STATUS_CREDENTIAL_EXCLUDED = 4;
    private static final int STATUS_UNKNOWN_ERROR = 30;

    // org.chromium.blink.mojom.AuthenticatorAttachment.PLATFORM = 1
    private static final int ATTACHMENT_PLATFORM = 1;
    // org.chromium.blink.mojom.AuthenticatorTransport.INTERNAL = 4
    private static final int TRANSPORT_INTERNAL = 4;
    // org.chromium.blink.mojom.UserVerificationRequirement.REQUIRED = 0
    private static final int UV_REQUIRED = 0;

    private static final class PendingMakeContext {
        final Object creationOptions;
        final String originString;
        final byte[] clientDataJson;
        final byte[] clientDataHash;

        PendingMakeContext(Object creationOptions, String originString, byte[] clientDataJson, byte[] clientDataHash) {
            this.creationOptions = creationOptions;
            this.originString = originString;
            this.clientDataJson = clientDataJson;
            this.clientDataHash = clientDataHash;
        }
    }

    private static final class PendingGetContext {
        final Object getCredentialOptions;
        final String originString;
        final byte[] clientDataJson;
        final byte[] clientDataHash;

        PendingGetContext(Object getCredentialOptions, String originString, byte[] clientDataJson, byte[] clientDataHash) {
            this.getCredentialOptions = getCredentialOptions;
            this.originString = originString;
            this.clientDataJson = clientDataJson;
            this.clientDataHash = clientDataHash;
        }
    }

    private static final WeakHashMap<Object, PendingMakeContext> PENDING_MAKE = new WeakHashMap<>();
    private static final WeakHashMap<Object, PendingGetContext> PENDING_GET = new WeakHashMap<>();
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private static final ConcurrentHashMap<String, Field> FIELD_CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Method> METHOD_CACHE = new ConcurrentHashMap<>();
    private static final Field MISSING_FIELD;
    private static final Method MISSING_METHOD;
    static {
        Field f = null;
        Method m = null;
        try {
            f = PasskeyAuthenticator.class.getDeclaredField("TAG");
            m = PasskeyAuthenticator.class.getDeclaredMethod("redactRpId", String.class);
        } catch (Throwable ignored) {
        }
        MISSING_FIELD = f;
        MISSING_METHOD = m;
    }

    private static volatile Class<?> sInfoCls;
    private static volatile Class<?> sMakeRespCls;
    private static volatile Class<?> sGetRespCls;
    private static volatile Class<?> sExtCls;
    private static volatile Class<?> sMetricsBuilderCls;
    private static volatile Class<?> sMetricsCls;
    private static volatile Class<?> sWrrCls;
    private static volatile Class<?> sAppStatusCls;

    private PasskeyAuthenticator() {
    }

    // --- Mode Configuration ---

    public static int getPasskeyMode(Context ctx) {
        if (ctx == null) ctx = SamsungAccountBridge.getApplicationContextSafe();
        if (ctx == null) return MODE_AUTO;
        try {
            return ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .getInt(KEY_MODE, MODE_AUTO);
        } catch (Throwable t) {
            return MODE_AUTO;
        }
    }

    public static void setPasskeyMode(Context ctx, int mode) {
        if (ctx == null) ctx = SamsungAccountBridge.getApplicationContextSafe();
        if (ctx == null) return;
        try {
            ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putInt(KEY_MODE, mode)
                    .apply();
        } catch (Throwable ignored) {
        }
    }

    public static boolean isWebAuthnEnabled(Context ctx) {
        int mode = getPasskeyMode(ctx);
        if (mode == MODE_DISABLED) return false;
        if (mode == MODE_CREDMAN_ONLY) {
            return SamsungPassBridge.hasThirdPartyCredManProviderPublic(ctx);
        }
        return true;
    }

    private static boolean shouldUseBuiltinDirectly(Context ctx) {
        int mode = getPasskeyMode(ctx);
        if (mode == MODE_BUILTIN) return true;
        if (mode == MODE_CREDMAN_ONLY || mode == MODE_DISABLED) return false;
        return !SamsungPassBridge.hasTrustedThirdPartyCredManProvider(ctx);
    }

    private static boolean shouldFallbackToBuiltinOnCredManError(Context ctx) {
        return getPasskeyMode(ctx) == MODE_AUTO;
    }

    private static boolean isInvalidStateError(String type) {
        return "androidx.credentials.TYPE_CREATE_PUBLIC_KEY_CREDENTIAL_DOM_EXCEPTION/androidx.credentials.TYPE_INVALID_STATE_ERROR"
                .equals(type);
    }

    private static boolean isExplicitTrustErrorMessage(String msg) {
        if (msg == null || msg.isEmpty()) return false;
        String low = msg.toLowerCase(java.util.Locale.US);
        return low.contains("signature")
                || low.contains("privileged")
                || low.contains("allowlist")
                || low.contains("origin")
                || low.contains("not supported")
                || low.contains("asset")
                || low.contains("calling app")
                || low.contains("unrecognized")
                || low.contains("securityexception");
    }

    private static boolean isTrustOrRejectionError(String type, String msg, boolean isGet) {
        if (isExplicitTrustErrorMessage(msg)) return true;
        if (type == null || type.isEmpty()) return true;
        if (isGet && "android.credentials.GetCredentialException.TYPE_NO_CREDENTIAL".equals(type)) {
            return false;
        }
        if ("android.credentials.CreateCredentialException.TYPE_USER_CANCELED".equals(type)
                || "android.credentials.GetCredentialException.TYPE_USER_CANCELED".equals(type)) {
            return false;
        }
        if (!isGet && isInvalidStateError(type)) {
            return false;
        }
        return true;
    }

    private static String extractExceptionMessage(Throwable ex) {
        if (ex == null) return "";
        try {
            String msg = ex.getMessage();
            return msg != null ? msg : "";
        } catch (Throwable t) {
            return "";
        }
    }

    // --- Hook Entry Points from CredManHelper ---

    public static boolean handleCredManStartMakeRequest(
            Object credManHelper,
            Object creationOptions,
            String originString,
            byte[] clientDataJson,
            byte[] clientDataHash) {
        Context ctx = resolveContext(credManHelper);
        if (SamsungPassBridge.hasPrivatePassPermissions(ctx)) return false;

        int mode = getPasskeyMode(ctx);
        if (mode == MODE_DISABLED) {
            completeMakeFailure(credManHelper, STATUS_NOT_ALLOWED_ERROR);
            return true;
        }

        if (shouldUseBuiltinDirectly(ctx)) {
            Log.i(TAG, "Handling makeCredential with built-in passkey vault");
            executeBuiltinMakeCredential(credManHelper, creationOptions, originString, clientDataJson, clientDataHash);
            return true;
        }

        if (mode == MODE_AUTO) {
            synchronized (PENDING_MAKE) {
                PENDING_MAKE.put(credManHelper, new PendingMakeContext(
                        creationOptions, originString, clientDataJson, clientDataHash));
            }
        }
        return false;
    }

    public static boolean handleCredManStartGetRequest(
            Object credManHelper,
            Object getCredentialOptions,
            String originString,
            byte[] clientDataJson,
            byte[] clientDataHash,
            boolean ignoreGpm) {
        Context ctx = resolveContext(credManHelper);
        if (SamsungPassBridge.hasPrivatePassPermissions(ctx) || getCredentialOptions == null) return false;

        Object publicKeyOpts = getField(getCredentialOptions, "publicKey");
        if (publicKeyOpts == null) {
            return false; // password-only immediate request
        }

        int mode = getPasskeyMode(ctx);
        if (mode == MODE_DISABLED) {
            completeGetFailure(credManHelper, STATUS_NOT_ALLOWED_ERROR);
            return true;
        }

        if (shouldUseBuiltinDirectly(ctx)) {
            Log.i(TAG, "Handling getCredential with built-in passkey vault");
            executeBuiltinGetAssertion(credManHelper, getCredentialOptions, originString, clientDataJson, clientDataHash);
            return true;
        }

        if (mode == MODE_AUTO) {
            synchronized (PENDING_GET) {
                PENDING_GET.put(credManHelper, new PendingGetContext(
                        getCredentialOptions, originString, clientDataJson, clientDataHash));
            }
        }
        return false;
    }

    public static boolean handleCredManStartPrefetchRequest(
            final Object credManHelper,
            final Object getCredentialOptions,
            final String originString,
            final byte[] clientDataJson,
            final byte[] clientDataHash,
            final Object barrier,
            final Runnable stopImmediateTimer,
            boolean ignoreGpm) {
        Context ctx = resolveContext(credManHelper);
        if (SamsungPassBridge.hasPrivatePassPermissions(ctx)) return false;
        if (getPasskeyMode(ctx) == MODE_DISABLED) {
            completeGetFailure(credManHelper, STATUS_NOT_ALLOWED_ERROR);
            return true;
        }
        if (!shouldUseBuiltinDirectly(ctx)) return false;

        return executeBuiltinPrefetchRequest(
                credManHelper,
                ctx,
                getCredentialOptions,
                originString,
                clientDataJson,
                clientDataHash,
                barrier,
                stopImmediateTimer);
    }

    private static boolean executeBuiltinPrefetchRequest(
            final Object credManHelper,
            final Context ctx,
            final Object getCredentialOptions,
            final String originString,
            final byte[] clientDataJson,
            final byte[] clientDataHash,
            final Object barrier,
            final Runnable stopImmediateTimer) {
        try {
            setField(credManHelper, "mBarrier", barrier);
            setIntField(credManHelper, "mCancellableUiState", 3);

            int mediation = getIntField(getCredentialOptions, "mediation", 0);
            Object publicKeyOpts = getField(getCredentialOptions, "publicKey");
            String rpId = publicKeyOpts != null ? (String) getField(publicKeyOpts, "relyingPartyId") : null;
            List<byte[]> allowIds = extractCredentialDescriptorIds(publicKeyOpts, "allowCredentials");
            final List<PasskeyCryptoStore.PasskeyRecord> matches =
                    PasskeyCryptoStore.findForRp(ctx, rpId, allowIds);
            final boolean hasMatches = !matches.isEmpty();

            if (mediation == 2) { // IMMEDIATE
                if (stopImmediateTimer != null) {
                    MAIN_HANDLER.post(stopImmediateTimer);
                }
                if (!hasMatches) {
                    completeGetFailure(credManHelper, STATUS_NOT_ALLOWED_ERROR);
                    return true;
                }
                Runnable onSuccess = () -> executeBuiltinGetAssertion(
                        credManHelper, getCredentialOptions, originString, clientDataJson, clientDataHash);
                invokeBarrierOnCredManSuccessful(barrier, onSuccess);
                return true;
            }

            // CONDITIONAL (mediation == 1)
            Object bridgeProvider = getField(credManHelper, "mBridgeProvider");
            final Object bridge = bridgeProvider != null ? bridgeProvider.getClass().getMethod("getBridge").invoke(bridgeProvider) : null;
            Object authCtxProvider = getField(credManHelper, "mAuthenticationContextProvider");
            final Object frameHost = authCtxProvider != null
                    ? authCtxProvider.getClass().getMethod("getRenderFrameHost").invoke(authCtxProvider)
                    : null;

            if (bridge == null || frameHost == null) {
                return false;
            }

            ClassLoader cl = PasskeyAuthenticator.class.getClassLoader();
            Class<?> cbCls = Class.forName("org.chromium.base.Callback", false, cl);
            final Object cbProxy = Proxy.newProxyInstance(
                    cl,
                    new Class<?>[]{cbCls},
                    (proxy, method, args) -> {
                        if ("onResult".equals(method.getName())) {
                            executeBuiltinGetAssertion(
                                    credManHelper, getCredentialOptions, originString, clientDataJson, clientDataHash);
                        }
                        return null;
                    });

            Runnable notifyConditional = () -> {
                try {
                    Class<?> rfhCls = Class.forName("org.chromium.content_public.browser.RenderFrameHost", false, cl);
                    bridge.getClass()
                            .getMethod("onCredManConditionalRequestPending", rfhCls, boolean.class, cbCls)
                            .invoke(bridge, frameHost, hasMatches, cbProxy);
                } catch (Throwable t) {
                    Log.w(TAG, "onCredManConditionalRequestPending failed", t);
                }
            };
            invokeBarrierOnCredManSuccessful(barrier, notifyConditional);
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "executeBuiltinPrefetchRequest failed", t);
            return false;
        }
    }

    public static boolean handleCredManPrefetchErrorFromReceiver(Object receiver, Throwable getCredEx) {
        Object credManHelper = getField(receiver, "this$0");
        if (credManHelper == null) return false;
        Context ctx = resolveContext(credManHelper);
        if (!shouldFallbackToBuiltinOnCredManError(ctx)) return false;

        String type = extractExceptionType(getCredEx);
        String msg = extractExceptionMessage(getCredEx);
        if (!isTrustOrRejectionError(type, msg, true)
                && "android.credentials.GetCredentialException.TYPE_USER_CANCELED".equals(type)) {
            return false;
        }
        if (isTrustOrRejectionError(type, msg, true)) {
            SamsungPassBridge.markActiveCredManRejected(ctx, type + ": " + msg);
        }

        Object options = getField(receiver, "val$options");
        String originString = (String) getField(receiver, "val$originString");
        byte[] clientDataJson = (byte[]) getField(receiver, "val$clientDataJson");
        byte[] clientDataHash = (byte[]) getField(receiver, "val$clientDataHash");
        Object barrier = getField(receiver, "val$localBarrier");
        Runnable stopImmediateTimer = (Runnable) getField(receiver, "val$stopImmediateTimer");

        Log.i(TAG, "CredMan prefetch failed (" + type + "), falling back to built-in passkey vault");
        return executeBuiltinPrefetchRequest(
                credManHelper, ctx, options, originString, clientDataJson, clientDataHash, barrier, stopImmediateTimer);
    }

    public static boolean handleCredManPrefetchResultFromReceiver(Object receiver, Object prepareResponse) {
        if (receiver == null || prepareResponse == null) return false;
        Object credManHelper = getField(receiver, "this$0");
        if (credManHelper == null) return false;
        Context ctx = resolveContext(credManHelper);
        if (SamsungPassBridge.hasPrivatePassPermissions(ctx) || !shouldFallbackToBuiltinOnCredManError(ctx)) {
            return false;
        }
        try {
            boolean hasPasskeys = Boolean.TRUE.equals(prepareResponse.getClass()
                    .getMethod("hasCredentialResults", String.class)
                    .invoke(prepareResponse, "androidx.credentials.TYPE_PUBLIC_KEY_CREDENTIAL"));
            boolean hasAuth = Boolean.TRUE.equals(prepareResponse.getClass()
                    .getMethod("hasAuthenticationResults")
                    .invoke(prepareResponse));
            if (hasPasskeys || hasAuth) {
                return false;
            }
            Object options = getField(receiver, "val$options");
            Object publicKeyOpts = getField(options, "publicKey");
            String rpId = publicKeyOpts != null ? (String) getField(publicKeyOpts, "relyingPartyId") : null;
            List<byte[]> allowIds = extractCredentialDescriptorIds(publicKeyOpts, "allowCredentials");
            if (PasskeyCryptoStore.findForRp(ctx, rpId, allowIds).isEmpty()) {
                return false;
            }

            String originString = (String) getField(receiver, "val$originString");
            byte[] clientDataJson = (byte[]) getField(receiver, "val$clientDataJson");
            byte[] clientDataHash = (byte[]) getField(receiver, "val$clientDataHash");
            Object barrier = getField(receiver, "val$localBarrier");
            Runnable stopImmediateTimer = (Runnable) getField(receiver, "val$stopImmediateTimer");

            Log.i(TAG, "CredMan prefetch returned empty; serving matching built-in passkeys for " + rpId);
            return executeBuiltinPrefetchRequest(
                    credManHelper, ctx, options, originString, clientDataJson, clientDataHash, barrier, stopImmediateTimer);
        } catch (Throwable t) {
            Log.w(TAG, "handleCredManPrefetchResultFromReceiver failed", t);
            return false;
        }
    }

    public static boolean handleConditionalCreateRequest(
            Object identityCredHelper,
            Object creationOptions,
            String originString,
            byte[] clientDataJson,
            byte[] clientDataHash) {
        Context ctx = resolveContext(identityCredHelper);
        if (SamsungPassBridge.hasPrivatePassPermissions(ctx)) return false;
        int mode = getPasskeyMode(ctx);
        if (mode == MODE_DISABLED) {
            completeMakeFailure(identityCredHelper, STATUS_NOT_ALLOWED_ERROR);
            return true;
        }
        if (mode == MODE_CREDMAN_ONLY) {
            return false;
        }
        Log.i(TAG, "Handling conditional createCredential with built-in passkey vault");
        executeBuiltinMakeCredential(identityCredHelper, creationOptions, originString, clientDataJson, clientDataHash);
        return true;
    }

    public static boolean handleCredManMakeErrorFromReceiver(Object receiver, Throwable createCredEx) {
        Object credManHelper = getField(receiver, "this$0");
        if (credManHelper == null) return false;

        PendingMakeContext pending;
        synchronized (PENDING_MAKE) {
            pending = PENDING_MAKE.remove(credManHelper);
        }
        Context ctx = resolveContext(credManHelper);
        if (pending == null || !shouldFallbackToBuiltinOnCredManError(ctx)) {
            return false;
        }
        String type = extractExceptionType(createCredEx);
        String msg = extractExceptionMessage(createCredEx);
        if (isInvalidStateError(type)) {
            return false;
        }
        if ("android.credentials.CreateCredentialException.TYPE_USER_CANCELED".equals(type)
                && !isExplicitTrustErrorMessage(msg)) {
            return false;
        }
        if (isTrustOrRejectionError(type, msg, false)) {
            SamsungPassBridge.markActiveCredManRejected(ctx, type + ": " + msg);
        }
        Log.i(TAG, "CredMan make failed (" + type + "), falling back to built-in passkey vault");
        executeBuiltinMakeCredential(
                credManHelper,
                pending.creationOptions,
                pending.originString,
                pending.clientDataJson,
                pending.clientDataHash);
        return true;
    }

    public static boolean handleCredManGetErrorFromReceiver(Object receiver, Throwable getCredEx) {
        Object credManHelper = getField(receiver, "this$0");
        if (credManHelper == null) return false;

        PendingGetContext pending;
        synchronized (PENDING_GET) {
            pending = PENDING_GET.remove(credManHelper);
        }
        Context ctx = resolveContext(credManHelper);
        if (pending == null || !shouldFallbackToBuiltinOnCredManError(ctx)) {
            return false;
        }
        String type = extractExceptionType(getCredEx);
        String msg = extractExceptionMessage(getCredEx);
        if ("android.credentials.GetCredentialException.TYPE_USER_CANCELED".equals(type)
                && !isExplicitTrustErrorMessage(msg)) {
            return false;
        }
        boolean trustRejected = isTrustOrRejectionError(type, msg, true);
        if (trustRejected) {
            SamsungPassBridge.markActiveCredManRejected(ctx, type + ": " + msg);
        }

        Object publicKeyOpts = getField(pending.getCredentialOptions, "publicKey");
        String rpId = publicKeyOpts != null ? (String) getField(publicKeyOpts, "relyingPartyId") : null;
        List<byte[]> allowIds = extractCredentialDescriptorIds(publicKeyOpts, "allowCredentials");
        List<PasskeyCryptoStore.PasskeyRecord> matches = PasskeyCryptoStore.findForRp(ctx, rpId, allowIds);
        if (!matches.isEmpty()) {
            Log.i(TAG, "CredMan get failed (" + type + "), falling back to built-in passkey vault (" + matches.size() + " match)");
            executeBuiltinGetAssertion(
                    credManHelper,
                    pending.getCredentialOptions,
                    pending.originString,
                    pending.clientDataJson,
                    pending.clientDataHash);
            return true;
        }
        if (trustRejected) {
            MAIN_HANDLER.post(() -> Toast.makeText(
                    ctx.getApplicationContext(),
                    "Passkey provider rejected browser signature. Switched to built-in vault.",
                    Toast.LENGTH_LONG).show());
            notifyBrowserClosed(credManHelper, false);
            completeGetFailure(credManHelper, STATUS_NOT_ALLOWED_ERROR);
            return true;
        }
        return false;
    }

    // --- Built-in MakeCredential Execution ---

    private static void executeBuiltinMakeCredential(
            final Object credManHelper,
            final Object creationOptions,
            final String originString,
            final byte[] clientDataJson,
            final byte[] clientDataHash) {
        final Context ctx = resolveContext(credManHelper);
        if (ctx == null || creationOptions == null || clientDataHash == null) {
            completeMakeFailure(credManHelper, STATUS_UNKNOWN_ERROR);
            return;
        }
        try {
            Object rpObj = getField(creationOptions, "relyingParty");
            Object userObj = getField(creationOptions, "user");
            final String rpId = rpObj != null ? (String) getField(rpObj, "id") : null;
            final String rpName = rpObj != null ? (String) getField(rpObj, "name") : rpId;
            final byte[] userId = userObj != null ? (byte[]) getField(userObj, "id") : new byte[0];
            final String userName = userObj != null ? (String) getField(userObj, "name") : "";
            final String userDisplayName = userObj != null ? (String) getField(userObj, "displayName") : userName;
            final boolean echoCredProps = getBooleanField(creationOptions, "credProps");

            if (!verifyOriginAndClientData(originString, rpId, clientDataJson, clientDataHash)) {
                completeMakeFailure(credManHelper, STATUS_NOT_ALLOWED_ERROR);
                return;
            }

            List<byte[]> excludeIds = extractCredentialDescriptorIds(creationOptions, "excludeCredentials");
            if (PasskeyCryptoStore.hasExcludedCredential(ctx, rpId, excludeIds)) {
                completeMakeFailure(credManHelper, STATUS_CREDENTIAL_EXCLUDED);
                return;
            }

            Object authSel = getField(creationOptions, "authenticatorSelection");
            int uvReq = authSel != null ? getIntField(authSel, "userVerification", 1) : 1;
            boolean allowWeakBiometric = !(PasskeyCryptoStore.isHardwareAuthGateEnabled(ctx)
                    && PasskeyCryptoStore.isDeviceSecure(ctx));

            String accountLabel = (userName != null && !userName.isEmpty()) ? userName : userDisplayName;
            String subtitle = accountLabel != null && !accountLabel.isEmpty()
                    ? rpId + " (" + accountLabel + ")"
                    : rpId;

            runUserVerification(
                    credManHelper,
                    "Save passkey",
                    subtitle,
                    uvReq == UV_REQUIRED,
                    allowWeakBiometric,
                    new VerificationCallback() {
                        @Override
                        public void onApproved(boolean userVerified) {
                            PasskeyCryptoStore.runOnVaultExecutor(() -> {
                                try {
                                    PasskeyCryptoStore.PasskeyRecord rec = PasskeyCryptoStore.createCredential(
                                            ctx, rpId, rpName, userId, userName, userDisplayName);
                                    Log.i(TAG, "Created passkey for " + redactRpId(rpId)
                                            + " backing=" + rec.securityLevel
                                            + " auth=" + rec.authBinding);
                                    byte[] credId = PasskeyCryptoStore.b64UrlDecode(rec.credentialIdB64);
                                    byte[] spki = PasskeyCryptoStore.b64UrlDecode(rec.publicKeySpkiB64);
                                    byte[] coseKey = PasskeyCryptoStore.encodeCoseEc2P256PublicKey(spki);
                                    boolean backupEligible = !rec.isHardwareBound();
                                    boolean backupState = backupEligible && PasskeyCryptoStore.isAutoBackupConfigured(ctx);
                                    byte[] authData = PasskeyCryptoStore.buildMakeCredentialAuthData(
                                            rpId, userVerified, backupEligible, backupState, rec.signCount, credId, coseKey);
                                    byte[] attestationObj = PasskeyCryptoStore.buildNoneAttestationObject(authData);

                                    Object resp = buildMakeCredentialMojoResponse(
                                            rec.credentialIdB64,
                                            credId,
                                            clientDataJson,
                                            authData,
                                            attestationObj,
                                            spki,
                                            echoCredProps);
                                    completeMakeSuccess(credManHelper, resp);
                                } catch (Throwable t) {
                                    Log.w(TAG, "Built-in makeCredential failed", t);
                                    completeMakeFailure(credManHelper, STATUS_UNKNOWN_ERROR);
                                }
                            });
                        }

                        @Override
                        public void onCancelled() {
                            completeMakeFailure(credManHelper, STATUS_NOT_ALLOWED_ERROR);
                        }
                    });
        } catch (Throwable t) {
            Log.w(TAG, "executeBuiltinMakeCredential error", t);
            completeMakeFailure(credManHelper, STATUS_UNKNOWN_ERROR);
        }
    }

    // --- Built-in GetAssertion Execution ---

    private static void executeBuiltinGetAssertion(
            final Object credManHelper,
            final Object getCredentialOptions,
            final String originString,
            final byte[] clientDataJson,
            final byte[] clientDataHash) {
        final Context ctx = resolveContext(credManHelper);
        if (ctx == null || getCredentialOptions == null || clientDataHash == null) {
            completeGetFailure(credManHelper, STATUS_UNKNOWN_ERROR);
            return;
        }
        try {
            Object publicKeyOpts = getField(getCredentialOptions, "publicKey");
            if (publicKeyOpts == null) {
                completeGetFailure(credManHelper, STATUS_NOT_ALLOWED_ERROR);
                return;
            }
            final String rpId = (String) getField(publicKeyOpts, "relyingPartyId");
            if (!verifyOriginAndClientData(originString, rpId, clientDataJson, clientDataHash)) {
                completeGetFailure(credManHelper, STATUS_NOT_ALLOWED_ERROR);
                return;
            }
            int uvReq = getIntField(publicKeyOpts, "userVerification", 1);
            List<byte[]> allowIds = extractCredentialDescriptorIds(publicKeyOpts, "allowCredentials");
            final List<PasskeyCryptoStore.PasskeyRecord> matches =
                    PasskeyCryptoStore.findForRp(ctx, rpId, allowIds);

            if (matches.isEmpty()) {
                completeGetFailure(credManHelper, STATUS_NOT_ALLOWED_ERROR);
                return;
            }

            final boolean uvRequired = (uvReq == UV_REQUIRED);
            if (matches.size() == 1) {
                verifyAndSignAssertion(
                        credManHelper, ctx, matches.get(0), rpId, clientDataJson, clientDataHash, uvRequired);
                return;
            }

            MAIN_HANDLER.post(() -> {
                Activity act = resolveActivity(credManHelper);
                if (act == null || act.isFinishing()) {
                    notifyBrowserClosed(credManHelper, false);
                    completeGetFailure(credManHelper, STATUS_NOT_ALLOWED_ERROR);
                    return;
                }
                String[] labels = new String[matches.size()];
                for (int i = 0; i < matches.size(); i++) {
                    PasskeyCryptoStore.PasskeyRecord r = matches.get(i);
                    String name = (r.userName != null && !r.userName.isEmpty()) ? r.userName : r.userDisplayName;
                    labels[i] = (name != null && !name.isEmpty()) ? name : ("Passkey " + (i + 1));
                }
                new AlertDialog.Builder(act)
                        .setTitle("Choose a passkey for " + rpId)
                        .setItems(labels, (DialogInterface d, int which) -> verifyAndSignAssertion(
                                credManHelper, ctx, matches.get(which), rpId, clientDataJson, clientDataHash, uvRequired))
                        .setNegativeButton(android.R.string.cancel, (d, w) -> {
                            notifyBrowserClosed(credManHelper, false);
                            completeGetFailure(credManHelper, STATUS_NOT_ALLOWED_ERROR);
                        })
                        .setOnCancelListener(d -> {
                            notifyBrowserClosed(credManHelper, false);
                            completeGetFailure(credManHelper, STATUS_NOT_ALLOWED_ERROR);
                        })
                        .show();
            });
        } catch (Throwable t) {
            Log.w(TAG, "executeBuiltinGetAssertion error", t);
            completeGetFailure(credManHelper, STATUS_UNKNOWN_ERROR);
        }
    }

    private static void verifyAndSignAssertion(
            final Object credManHelper,
            final Context ctx,
            final PasskeyCryptoStore.PasskeyRecord rec,
            final String rpId,
            final byte[] clientDataJson,
            final byte[] clientDataHash,
            final boolean uvRequired) {
        String label = (rec.userName != null && !rec.userName.isEmpty()) ? rec.userName : rec.userDisplayName;
        String subtitle = (label != null && !label.isEmpty()) ? rpId + " (" + label + ")" : rpId;

        if (rec.isBiometricCryptoBound() && Build.VERSION.SDK_INT >= 30) {
            final java.security.Signature hwSig;
            try {
                hwSig = PasskeyCryptoStore.initHardwareSignature(rec);
            } catch (KeyPermanentlyInvalidatedException | java.security.UnrecoverableKeyException invErr) {
                Log.w(TAG, "Hardware passkey invalidated for " + redactRpId(rpId), invErr);
                MAIN_HANDLER.post(() -> Toast.makeText(
                        ctx.getApplicationContext(),
                        "Passkey hardware key was invalidated. Please delete and re-register.",
                        Toast.LENGTH_LONG).show());
                notifyBrowserClosed(credManHelper, false);
                completeGetFailure(credManHelper, STATUS_NOT_ALLOWED_ERROR);
                return;
            } catch (Throwable t) {
                Log.w(TAG, "Failed to initialize hardware signature for " + redactRpId(rpId), t);
                notifyBrowserClosed(credManHelper, false);
                completeGetFailure(credManHelper, STATUS_UNKNOWN_ERROR);
                return;
            }

            runCryptoBiometricVerification(
                    credManHelper,
                    "Sign in with passkey",
                    subtitle,
                    hwSig,
                    new CryptoVerificationCallback() {
                        @Override
                        public void onApproved(java.security.Signature unlockedSig) {
                            PasskeyCryptoStore.runOnVaultExecutor(() -> {
                                try {
                                    long nextSignCount = Math.max(1L, rec.signCount + 1L);
                                    byte[] credId = PasskeyCryptoStore.b64UrlDecode(rec.credentialIdB64);
                                    byte[] userHandle = PasskeyCryptoStore.b64UrlDecode(rec.userIdB64);
                                    boolean backupEligible = !rec.isHardwareBound();
                                    boolean backupState = backupEligible && PasskeyCryptoStore.isAutoBackupConfigured(ctx);
                                    byte[] authData = PasskeyCryptoStore.buildGetAssertionAuthData(
                                            rpId, true, backupEligible, backupState, nextSignCount);
                                    java.security.Signature sigToUse = unlockedSig != null ? unlockedSig : hwSig;
                                    byte[] signature = PasskeyCryptoStore.finishSignature(
                                            sigToUse, authData, clientDataHash);
                                    PasskeyCryptoStore.incrementSignCount(ctx, rec.credentialIdB64);
                                    Log.i(TAG, "Signed assertion for " + redactRpId(rpId)
                                            + " backing=" + rec.securityLevel
                                            + " auth=" + rec.authBinding);

                                    Object resp = buildGetAssertionMojoResponse(
                                            rec.credentialIdB64,
                                            credId,
                                            clientDataJson,
                                            authData,
                                            signature,
                                            userHandle);
                                    notifyBrowserClosed(credManHelper, true);
                                    completeGetSuccess(credManHelper, resp);
                                } catch (Throwable t) {
                                    Log.w(TAG, "Built-in CryptoObject getAssertion signing failed", t);
                                    notifyBrowserClosed(credManHelper, false);
                                    completeGetFailure(credManHelper, STATUS_UNKNOWN_ERROR);
                                }
                            });
                        }

                        @Override
                        public void onCancelled() {
                            notifyBrowserClosed(credManHelper, false);
                            completeGetFailure(credManHelper, STATUS_NOT_ALLOWED_ERROR);
                        }
                    });
            return;
        }

        final boolean allowWeakBiometric = rec.isHardwareBound()
                ? !rec.isDeviceAuthBound()
                : !(PasskeyCryptoStore.isHardwareAuthGateEnabled(ctx) && PasskeyCryptoStore.isDeviceSecure(ctx));
        runUserVerification(
                credManHelper,
                "Sign in with passkey",
                subtitle,
                uvRequired,
                allowWeakBiometric,
                new VerificationCallback() {
                    @Override
                    public void onApproved(boolean userVerified) {
                        PasskeyCryptoStore.runOnVaultExecutor(() -> {
                            try {
                                long nextSignCount = Math.max(1L, rec.signCount + 1L);
                                byte[] credId = PasskeyCryptoStore.b64UrlDecode(rec.credentialIdB64);
                                byte[] userHandle = PasskeyCryptoStore.b64UrlDecode(rec.userIdB64);
                                boolean backupEligible = !rec.isHardwareBound();
                                boolean backupState = backupEligible && PasskeyCryptoStore.isAutoBackupConfigured(ctx);
                                byte[] authData = PasskeyCryptoStore.buildGetAssertionAuthData(
                                        rpId, userVerified, backupEligible, backupState, nextSignCount);
                                byte[] signature = PasskeyCryptoStore.signEcdsaP256(
                                        rec, authData, clientDataHash);
                                PasskeyCryptoStore.incrementSignCount(ctx, rec.credentialIdB64);
                                Log.i(TAG, "Signed assertion for " + redactRpId(rpId)
                                        + " backing=" + rec.securityLevel
                                        + " auth=" + rec.authBinding);

                                Object resp = buildGetAssertionMojoResponse(
                                        rec.credentialIdB64,
                                        credId,
                                        clientDataJson,
                                        authData,
                                        signature,
                                        userHandle);
                                notifyBrowserClosed(credManHelper, true);
                                completeGetSuccess(credManHelper, resp);
                            } catch (UserNotAuthenticatedException | KeyPermanentlyInvalidatedException authErr) {
                                Log.w(TAG, "Hardware authentication required/invalidated for " + redactRpId(rpId), authErr);
                                MAIN_HANDLER.post(() -> Toast.makeText(
                                        ctx.getApplicationContext(),
                                        "Hardware authentication failed or key invalidated.",
                                        Toast.LENGTH_LONG).show());
                                notifyBrowserClosed(credManHelper, false);
                                completeGetFailure(credManHelper, STATUS_NOT_ALLOWED_ERROR);
                            } catch (Throwable t) {
                                Log.w(TAG, "Built-in getAssertion signing failed", t);
                                notifyBrowserClosed(credManHelper, false);
                                completeGetFailure(credManHelper, STATUS_UNKNOWN_ERROR);
                            }
                        });
                    }

                    @Override
                    public void onCancelled() {
                        notifyBrowserClosed(credManHelper, false);
                        completeGetFailure(credManHelper, STATUS_NOT_ALLOWED_ERROR);
                    }
                });
    }

    // --- User Verification (BiometricPrompt or Confirm Dialog) ---

    private interface VerificationCallback {
        void onApproved(boolean userVerified);
        void onCancelled();
    }

    private interface CryptoVerificationCallback {
        void onApproved(java.security.Signature unlockedSignature);
        void onCancelled();
    }

    private static void runCryptoBiometricVerification(
            final Object credManHelper,
            final String title,
            final String subtitle,
            final java.security.Signature signature,
            final CryptoVerificationCallback cb) {
        MAIN_HANDLER.post(() -> {
            Activity act = resolveActivity(credManHelper);
            Context ctx = act != null ? act : resolveContext(credManHelper);
            if (ctx == null || Build.VERSION.SDK_INT < 30) {
                cb.onCancelled();
                return;
            }
            try {
                Executor mainExec = ctx.getMainExecutor();
                BiometricPrompt prompt = new BiometricPrompt.Builder(ctx)
                        .setTitle(title)
                        .setSubtitle(subtitle)
                        .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
                        .setNegativeButton(
                                ctx.getString(android.R.string.cancel),
                                mainExec,
                                (d, w) -> cb.onCancelled())
                        .build();
                CancellationSignal cancel = new CancellationSignal();
                prompt.authenticate(
                        new BiometricPrompt.CryptoObject(signature),
                        cancel,
                        mainExec,
                        new BiometricPrompt.AuthenticationCallback() {
                            @Override
                            public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                                java.security.Signature unlocked = null;
                                if (result != null && result.getCryptoObject() != null) {
                                    unlocked = result.getCryptoObject().getSignature();
                                }
                                cb.onApproved(unlocked);
                            }

                            @Override
                            public void onAuthenticationError(int errorCode, CharSequence errString) {
                                cb.onCancelled();
                            }

                            @Override
                            public void onAuthenticationFailed() {
                                // BiometricPrompt stays open for retry
                            }
                        });
            } catch (Throwable t) {
                Log.w(TAG, "CryptoObject BiometricPrompt failed", t);
                cb.onCancelled();
            }
        });
    }

    private static void runUserVerification(
            final Object credManHelper,
            final String title,
            final String subtitle,
            final boolean uvRequired,
            final VerificationCallback cb) {
        runUserVerification(credManHelper, title, subtitle, uvRequired, true, cb);
    }

    private static void runUserVerification(
            final Object credManHelper,
            final String title,
            final String subtitle,
            final boolean uvRequired,
            final boolean allowWeakBiometric,
            final VerificationCallback cb) {
        MAIN_HANDLER.post(() -> {
            Activity act = resolveActivity(credManHelper);
            Context ctx = act != null ? act : resolveContext(credManHelper);
            if (ctx == null) {
                cb.onCancelled();
                return;
            }

            if (Build.VERSION.SDK_INT >= 30 && canUseBiometricPrompt(ctx, allowWeakBiometric)) {
                try {
                    int authenticators = allowWeakBiometric
                            ? (BiometricManager.Authenticators.BIOMETRIC_STRONG
                                    | BiometricManager.Authenticators.BIOMETRIC_WEAK
                                    | BiometricManager.Authenticators.DEVICE_CREDENTIAL)
                            : (BiometricManager.Authenticators.BIOMETRIC_STRONG
                                    | BiometricManager.Authenticators.DEVICE_CREDENTIAL);
                    BiometricPrompt prompt = new BiometricPrompt.Builder(ctx)
                            .setTitle(title)
                            .setSubtitle(subtitle)
                            .setAllowedAuthenticators(authenticators)
                            .build();
                    Executor mainExec = ctx.getMainExecutor();
                    CancellationSignal cancel = new CancellationSignal();
                    prompt.authenticate(cancel, mainExec, new BiometricPrompt.AuthenticationCallback() {
                        @Override
                        public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                            cb.onApproved(true);
                        }

                        @Override
                        public void onAuthenticationError(int errorCode, CharSequence errString) {
                            cb.onCancelled();
                        }

                        @Override
                        public void onAuthenticationFailed() {
                            // BiometricPrompt stays open for retry
                        }
                    });
                    return;
                } catch (Throwable t) {
                    Log.w(TAG, "BiometricPrompt failed, falling back to dialog", t);
                }
            }

            if (uvRequired || PasskeyCryptoStore.isDeviceSecure(ctx) || act == null || act.isFinishing()) {
                cb.onCancelled();
                return;
            }

            String msg = subtitle + "\n\nNo screen lock is set on this device. Tap Continue to confirm.";
            new AlertDialog.Builder(act)
                    .setTitle(title)
                    .setMessage(msg)
                    .setPositiveButton("Continue", (d, w) -> cb.onApproved(false))
                    .setNegativeButton(android.R.string.cancel, (d, w) -> cb.onCancelled())
                    .setOnCancelListener(d -> cb.onCancelled())
                    .show();
        });
    }

    private static boolean canUseBiometricPrompt(Context ctx, boolean allowWeakBiometric) {
        if (Build.VERSION.SDK_INT < 30 || ctx == null) return false;
        try {
            KeyguardManager km = ctx.getSystemService(KeyguardManager.class);
            if (km == null || !km.isDeviceSecure()) return false;
            BiometricManager bm = ctx.getSystemService(BiometricManager.class);
            if (bm == null) return false;
            int authenticators = allowWeakBiometric
                    ? (BiometricManager.Authenticators.BIOMETRIC_STRONG
                            | BiometricManager.Authenticators.BIOMETRIC_WEAK
                            | BiometricManager.Authenticators.DEVICE_CREDENTIAL)
                    : (BiometricManager.Authenticators.BIOMETRIC_STRONG
                            | BiometricManager.Authenticators.DEVICE_CREDENTIAL);
            int res = bm.canAuthenticate(authenticators);
            return res == BiometricManager.BIOMETRIC_SUCCESS;
        } catch (Throwable t) {
            return false;
        }
    }

    // --- Mojo Response Construction & Completion ---

    private static Class<?> getCachedClass(String name, Class<?> current) throws ClassNotFoundException {
        if (current != null) return current;
        return Class.forName(name, false, PasskeyAuthenticator.class.getClassLoader());
    }

    private static Class<?> infoClass() throws ClassNotFoundException {
        Class<?> c = sInfoCls;
        if (c == null) {
            c = getCachedClass("org.chromium.blink.mojom.CommonCredentialInfo", null);
            sInfoCls = c;
        }
        return c;
    }

    private static Class<?> makeRespClass() throws ClassNotFoundException {
        Class<?> c = sMakeRespCls;
        if (c == null) {
            c = getCachedClass("org.chromium.blink.mojom.MakeCredentialAuthenticatorResponse", null);
            sMakeRespCls = c;
        }
        return c;
    }

    private static Class<?> getRespClass() throws ClassNotFoundException {
        Class<?> c = sGetRespCls;
        if (c == null) {
            c = getCachedClass("org.chromium.blink.mojom.GetAssertionAuthenticatorResponse", null);
            sGetRespCls = c;
        }
        return c;
    }

    private static Class<?> extClass() throws ClassNotFoundException {
        Class<?> c = sExtCls;
        if (c == null) {
            c = getCachedClass("org.chromium.blink.mojom.AuthenticationExtensionsClientOutputs", null);
            sExtCls = c;
        }
        return c;
    }

    private static Class<?> metricsBuilderClass() throws ClassNotFoundException {
        Class<?> c = sMetricsBuilderCls;
        if (c == null) {
            c = getCachedClass("org.chromium.components.webauthn.RequestMetrics$Builder", null);
            sMetricsBuilderCls = c;
        }
        return c;
    }

    private static Class<?> metricsClass() throws ClassNotFoundException {
        Class<?> c = sMetricsCls;
        if (c == null) {
            c = getCachedClass("org.chromium.components.webauthn.RequestMetrics", null);
            sMetricsCls = c;
        }
        return c;
    }

    private static Class<?> wrrClass() throws ClassNotFoundException {
        Class<?> c = sWrrCls;
        if (c == null) {
            c = getCachedClass("org.chromium.components.webauthn.WebauthnRequestResponse", null);
            sWrrCls = c;
        }
        return c;
    }

    private static Object buildMakeCredentialMojoResponse(
            String idB64,
            byte[] rawId,
            byte[] clientDataJson,
            byte[] authData,
            byte[] attestationObject,
            byte[] publicKeyDer,
            boolean echoCredProps) throws Exception {
        Class<?> infoCls = infoClass();
        Object info = infoCls.getDeclaredConstructor().newInstance();
        setPublicField(infoCls, info, "id", idB64);
        setPublicField(infoCls, info, "rawId", rawId);
        setPublicField(infoCls, info, "clientDataJson", clientDataJson);
        setPublicField(infoCls, info, "authenticatorData", authData);

        Class<?> respCls = makeRespClass();
        Object resp = respCls.getDeclaredConstructor().newInstance();
        setPublicField(respCls, resp, "info", info);
        setPublicIntField(respCls, resp, "authenticatorAttachment", ATTACHMENT_PLATFORM);
        setPublicField(respCls, resp, "attestationObject", attestationObject);
        setPublicField(respCls, resp, "transports", new int[]{TRANSPORT_INTERNAL});
        setPublicField(respCls, resp, "publicKeyDer", publicKeyDer);
        setPublicIntField(respCls, resp, "publicKeyAlgo", -7);
        setPublicBooleanField(respCls, resp, "echoCredProps", echoCredProps);
        setPublicBooleanField(respCls, resp, "hasCredPropsRk", echoCredProps);
        setPublicBooleanField(respCls, resp, "credPropsRk", echoCredProps);
        return resp;
    }

    private static Object buildGetAssertionMojoResponse(
            String idB64,
            byte[] rawId,
            byte[] clientDataJson,
            byte[] authData,
            byte[] signature,
            byte[] userHandle) throws Exception {
        Class<?> infoCls = infoClass();
        Object info = infoCls.getDeclaredConstructor().newInstance();
        setPublicField(infoCls, info, "id", idB64);
        setPublicField(infoCls, info, "rawId", rawId);
        setPublicField(infoCls, info, "clientDataJson", clientDataJson);
        setPublicField(infoCls, info, "authenticatorData", authData);

        Class<?> extCls = extClass();
        Object ext = extCls.getDeclaredConstructor().newInstance();

        Class<?> respCls = getRespClass();
        Object resp = respCls.getDeclaredConstructor().newInstance();
        setPublicField(respCls, resp, "info", info);
        setPublicIntField(respCls, resp, "authenticatorAttachment", ATTACHMENT_PLATFORM);
        setPublicField(respCls, resp, "signature", signature);
        setPublicField(respCls, resp, "userHandle", userHandle);
        setPublicField(respCls, resp, "extensions", ext);
        return resp;
    }

    private static Object buildEmptyMetrics(boolean isMake) throws Exception {
        Class<?> builderCls = metricsBuilderClass();
        Object builder = builderCls.getDeclaredConstructor().newInstance();
        Method build = getCachedMethod(builderCls, "build");
        return build != null ? build.invoke(builder) : null;
    }

    private static void completeMakeSuccess(final Object credManHelper, final Object makeResp) {
        MAIN_HANDLER.post(() -> {
            try {
                Object cb = getRequestCallback(credManHelper);
                if (cb == null) return;
                Class<?> wrrCls = wrrClass();
                Method factory = getCachedMethod(wrrCls, "forSuccessfulMakeCredential", makeRespClass(), metricsClass());
                Object wrr = factory.invoke(null, makeResp, buildEmptyMetrics(true));
                Method onComplete = getCachedMethod(cb.getClass(), "onComplete", wrrCls);
                if (onComplete != null) onComplete.invoke(cb, wrr);
            } catch (Throwable t) {
                Log.w(TAG, "completeMakeSuccess failed", t);
            }
        });
    }

    private static void completeMakeFailure(final Object credManHelper, final int status) {
        MAIN_HANDLER.post(() -> {
            try {
                Object cb = getRequestCallback(credManHelper);
                if (cb == null) return;
                Class<?> wrrCls = wrrClass();
                Method factory = getCachedMethod(wrrCls, "forFailedMakeCredential", int.class, metricsClass());
                Object wrr = factory.invoke(null, status, buildEmptyMetrics(true));
                Method onComplete = getCachedMethod(cb.getClass(), "onComplete", wrrCls);
                if (onComplete != null) onComplete.invoke(cb, wrr);
            } catch (Throwable t) {
                Log.w(TAG, "completeMakeFailure failed", t);
            }
        });
    }

    private static void completeGetSuccess(final Object credManHelper, final Object getResp) {
        MAIN_HANDLER.post(() -> {
            try {
                setIntField(credManHelper, "mCancellableUiState", 0);
                Object cb = getRequestCallback(credManHelper);
                if (cb == null) return;
                Class<?> wrrCls = wrrClass();
                Method factory = getCachedMethod(wrrCls, "forSuccessfulGetAssertion", getRespClass(), metricsClass());
                Object wrr = factory.invoke(null, getResp, buildEmptyMetrics(false));
                Method onComplete = getCachedMethod(cb.getClass(), "onComplete", wrrCls);
                if (onComplete != null) onComplete.invoke(cb, wrr);
            } catch (Throwable t) {
                Log.w(TAG, "completeGetSuccess failed", t);
            }
        });
    }

    private static void completeGetFailure(final Object credManHelper, final int status) {
        MAIN_HANDLER.post(() -> {
            try {
                setIntField(credManHelper, "mCancellableUiState", 0);
                Object cb = getRequestCallback(credManHelper);
                if (cb == null) return;
                Class<?> wrrCls = wrrClass();
                Method factory = getCachedMethod(wrrCls, "forFailedGetCredential", Integer.class, metricsClass());
                Object wrr = factory.invoke(null, Integer.valueOf(status), buildEmptyMetrics(false));
                Method onComplete = getCachedMethod(cb.getClass(), "onComplete", wrrCls);
                if (onComplete != null) onComplete.invoke(cb, wrr);
            } catch (Throwable t) {
                Log.w(TAG, "completeGetFailure failed", t);
            }
        });
    }

    private static boolean verifyOriginAndClientData(
            String originString, String rpId, byte[] clientDataJson, byte[] clientDataHash) {
        if (rpId == null || rpId.isEmpty() || clientDataHash == null || clientDataHash.length != 32) {
            return false;
        }
        if (clientDataJson != null) {
            try {
                byte[] computed = MessageDigest.getInstance("SHA-256").digest(clientDataJson);
                if (!MessageDigest.isEqual(computed, clientDataHash)) {
                    Log.w(TAG, "clientDataHash mismatch for " + redactRpId(rpId));
                    return false;
                }
            } catch (Throwable t) {
                return false;
            }
        }
        if (originString == null || originString.isEmpty()) {
            return true;
        }
        if (originString.startsWith("android:apk-key-hash:")) {
            return true;
        }
        String rest;
        boolean isHttps = false;
        if (originString.startsWith("https://")) {
            rest = originString.substring(8);
            isHttps = true;
        } else if (originString.startsWith("http://")) {
            rest = originString.substring(7);
        } else {
            return false;
        }
        int slash = rest.indexOf('/');
        if (slash >= 0) rest = rest.substring(0, slash);
        if (rest.startsWith("[")) {
            int close = rest.indexOf(']');
            if (close < 0) return false;
            rest = rest.substring(1, close);
        } else {
            int colon = rest.indexOf(':');
            if (colon >= 0) rest = rest.substring(0, colon);
        }
        String host = rest.toLowerCase(Locale.US);
        String rpLower = rpId.toLowerCase(Locale.US);
        if (!isHttps && !"localhost".equals(host) && !"127.0.0.1".equals(host)) {
            return false;
        }
        return host.equals(rpLower) || host.endsWith("." + rpLower);
    }

    private static String redactRpId(String rpId) {
        if (rpId == null || rpId.isEmpty()) return "<empty>";
        if (rpId.length() <= 4) return "***";
        return rpId.substring(0, 2) + "***" + rpId.substring(rpId.length() - 2);
    }

    // --- Reflection Helpers ---

    private static Context resolveContext(Object credManHelper) {
        if (credManHelper != null) {
            try {
                Object authCtxProvider = getField(credManHelper, "mAuthenticationContextProvider");
                if (authCtxProvider != null) {
                    Method m = getCachedMethod(authCtxProvider.getClass(), "getContext");
                    Object ctxObj = m != null ? m.invoke(authCtxProvider) : null;
                    if (ctxObj instanceof Context) {
                        return (Context) ctxObj;
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return SamsungAccountBridge.getApplicationContextSafe();
    }

    private static Activity resolveActivity(Object credManHelper) {
        Context ctx = resolveContext(credManHelper);
        if (ctx instanceof Activity) return (Activity) ctx;
        try {
            Class<?> appStatus = sAppStatusCls;
            if (appStatus == null) {
                appStatus = Class.forName("org.chromium.base.ApplicationStatus", false, PasskeyAuthenticator.class.getClassLoader());
                sAppStatusCls = appStatus;
            }
            Method m = getCachedMethod(appStatus, "getLastTrackedFocusedActivity");
            Object act = m != null ? m.invoke(null) : null;
            if (act instanceof Activity) return (Activity) act;
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static Object getRequestCallback(Object credManHelper) {
        try {
            Object authCtxProvider = getField(credManHelper, "mAuthenticationContextProvider");
            if (authCtxProvider != null) {
                Method m = getCachedMethod(authCtxProvider.getClass(), "getRequestCallback");
                return m != null ? m.invoke(authCtxProvider) : null;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static void notifyBrowserClosed(Object credManHelper, boolean success) {
        if (credManHelper == null) return;
        try {
            Method m = getCachedDeclaredMethod(credManHelper.getClass(), "notifyBrowserOnCredManClosed", boolean.class);
            if (m != null) m.invoke(credManHelper, success);
        } catch (Throwable ignored) {
        }
    }

    private static void invokeBarrierOnCredManSuccessful(Object barrier, Runnable runnable) {
        if (barrier == null) {
            if (runnable != null) runnable.run();
            return;
        }
        try {
            Method m = getCachedMethod(barrier.getClass(), "onCredManSuccessful", Runnable.class);
            if (m != null) {
                m.invoke(barrier, runnable);
            } else if (runnable != null) {
                runnable.run();
            }
        } catch (Throwable t) {
            Log.w(TAG, "barrier.onCredManSuccessful failed", t);
            if (runnable != null) runnable.run();
        }
    }

    private static List<byte[]> extractCredentialDescriptorIds(Object container, String fieldName) {
        List<byte[]> out = new ArrayList<>();
        if (container == null) return out;
        Object arr = getField(container, fieldName);
        if (arr == null || !arr.getClass().isArray()) return out;
        int len = Array.getLength(arr);
        for (int i = 0; i < len; i++) {
            Object desc = Array.get(arr, i);
            Object id = getField(desc, "id");
            if (id instanceof byte[]) {
                out.add((byte[]) id);
            }
        }
        return out;
    }

    private static String extractExceptionType(Throwable ex) {
        if (ex == null) return "";
        try {
            Method m = getCachedMethod(ex.getClass(), "getType");
            Object res = m != null ? m.invoke(ex) : null;
            return res != null ? res.toString() : "";
        } catch (Throwable t) {
            return ex.getClass().getName();
        }
    }

    private static Field getCachedDeclaredField(Class<?> cls, String name) {
        String key = cls.getName() + "#" + name;
        Field cached = FIELD_CACHE.get(key);
        if (cached == MISSING_FIELD) return null;
        if (cached != null) return cached;
        for (Class<?> c = cls; c != null; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                FIELD_CACHE.putIfAbsent(key, f);
                return f;
            } catch (NoSuchFieldException ignored) {
            } catch (Throwable t) {
                return null;
            }
        }
        FIELD_CACHE.putIfAbsent(key, MISSING_FIELD);
        return null;
    }

    private static Field getCachedPublicField(Class<?> cls, String name) {
        String key = cls.getName() + ".pub#" + name;
        Field cached = FIELD_CACHE.get(key);
        if (cached == MISSING_FIELD) return null;
        if (cached != null) return cached;
        try {
            Field f = cls.getField(name);
            f.setAccessible(true);
            FIELD_CACHE.putIfAbsent(key, f);
            return f;
        } catch (Throwable t) {
            FIELD_CACHE.putIfAbsent(key, MISSING_FIELD);
            return null;
        }
    }

    private static Method getCachedMethod(Class<?> cls, String name, Class<?>... params) {
        StringBuilder sb = new StringBuilder(cls.getName()).append('#').append(name);
        for (Class<?> p : params) sb.append(',').append(p.getName());
        String key = sb.toString();
        Method cached = METHOD_CACHE.get(key);
        if (cached == MISSING_METHOD) return null;
        if (cached != null) return cached;
        try {
            Method m = cls.getMethod(name, params);
            m.setAccessible(true);
            METHOD_CACHE.putIfAbsent(key, m);
            return m;
        } catch (Throwable t) {
            METHOD_CACHE.putIfAbsent(key, MISSING_METHOD);
            return null;
        }
    }

    private static Method getCachedDeclaredMethod(Class<?> cls, String name, Class<?>... params) {
        StringBuilder sb = new StringBuilder(cls.getName()).append(".decl#").append(name);
        for (Class<?> p : params) sb.append(',').append(p.getName());
        String key = sb.toString();
        Method cached = METHOD_CACHE.get(key);
        if (cached == MISSING_METHOD) return null;
        if (cached != null) return cached;
        for (Class<?> c = cls; c != null; c = c.getSuperclass()) {
            try {
                Method m = c.getDeclaredMethod(name, params);
                m.setAccessible(true);
                METHOD_CACHE.putIfAbsent(key, m);
                return m;
            } catch (NoSuchMethodException ignored) {
            } catch (Throwable t) {
                return null;
            }
        }
        METHOD_CACHE.putIfAbsent(key, MISSING_METHOD);
        return null;
    }

    private static void setPublicField(Class<?> cls, Object target, String name, Object value) throws Exception {
        Field f = getCachedPublicField(cls, name);
        if (f != null) f.set(target, value);
    }

    private static void setPublicIntField(Class<?> cls, Object target, String name, int value) throws Exception {
        Field f = getCachedPublicField(cls, name);
        if (f != null) f.setInt(target, value);
    }

    private static void setPublicBooleanField(Class<?> cls, Object target, String name, boolean value) throws Exception {
        Field f = getCachedPublicField(cls, name);
        if (f != null) f.setBoolean(target, value);
    }

    private static Object getField(Object target, String name) {
        if (target == null) return null;
        try {
            Field f = getCachedDeclaredField(target.getClass(), name);
            return f != null ? f.get(target) : null;
        } catch (Throwable t) {
            return null;
        }
    }

    private static boolean getBooleanField(Object target, String name) {
        Object val = getField(target, name);
        return val instanceof Boolean && (Boolean) val;
    }

    private static int getIntField(Object target, String name, int fallback) {
        Object val = getField(target, name);
        return val instanceof Integer ? (Integer) val : fallback;
    }

    private static void setField(Object target, String name, Object value) {
        if (target == null) return;
        try {
            Field f = getCachedDeclaredField(target.getClass(), name);
            if (f != null) f.set(target, value);
        } catch (Throwable ignored) {
        }
    }

    private static void setIntField(Object target, String name, int value) {
        if (target == null) return;
        try {
            Field f = getCachedDeclaredField(target.getClass(), name);
            if (f != null) f.setInt(target, value);
        } catch (Throwable ignored) {
        }
    }
}
