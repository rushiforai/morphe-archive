package app.morphe.extension.shared.patches;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Translucent bridge activity that runs legacy GoogleSignInClient
 * (com.google.android.gms.auth.GOOGLE_SIGN_IN / auth.api.signin.service.START)
 * for Morphe MicroG 8.0 compatibility instead of AndroidX CredentialManager /
 * Identity APIs that MicroG 8.0 does not yet support.
 */
@SuppressWarnings("unused")
public class LegacyGoogleSignInActivity extends Activity {
    private static final String TAG = "MorpheLegacyGsi";
    private static final int REQUEST_CODE_SIGN_IN = 0x5347;

    private static final String SIGN_IN_RESULT_GOOGLE_ID_CLASS =
            "com.Splitwise.SplitwiseMobile.features.login.GoogleSignInService$SignInResult$GoogleId";
    private static final String SIGN_IN_RESULT_CANCELLED_CLASS =
            "com.Splitwise.SplitwiseMobile.features.login.GoogleSignInService$SignInResult$SignInCancelled";
    private static final String SIGN_IN_RESULT_ERROR_CLASS =
            "com.Splitwise.SplitwiseMobile.features.login.GoogleSignInService$SignInResult$SignInError";
    private static final String TEXT_MODEL_CLASS =
            "com.Splitwise.SplitwiseMobile.features.shared.viewmodel.TextModel";
    private static final String TEXT_MODEL_TEXT_CLASS =
            "com.Splitwise.SplitwiseMobile.features.shared.viewmodel.TextModel$Text";

    private static final AtomicReference<Object> PENDING_CONTINUATION = new AtomicReference<>(null);

    /**
     * Modified during patching to match Splitwise's SERVER_ID constant.
     */
    @SuppressWarnings("SameReturnValue")
    private static String getServerClientId() {
        return "914255498415";
    }

    /**
     * Entry point injected into CredentialManagerGoogleSignInService.signInWithGoogle.
     */
    public static Object startSignIn(Activity activity, Object continuation) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return createError("Google Sign-In failed", "Activity is not available.");
        }

        Object previous = PENDING_CONTINUATION.getAndSet(continuation);
        if (previous != null && previous != continuation) {
            resumeContinuation(previous, createCancelled());
        }

        try {
            Intent intent = new Intent(activity, LegacyGoogleSignInActivity.class);
            activity.startActivity(intent);
            return getCoroutineSuspended();
        } catch (Throwable t) {
            Log.e(TAG, "Failed to launch LegacyGoogleSignInActivity", t);
            PENDING_CONTINUATION.compareAndSet(continuation, null);
            return createError("Google Sign-In failed", safeMessage(t));
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState != null) {
            return;
        }

        try {
            Class<?> gsoClass = Class.forName("com.google.android.gms.auth.api.signin.GoogleSignInOptions");
            Field defaultSignInField = gsoClass.getField("DEFAULT_SIGN_IN");
            Object defaultSignIn = defaultSignInField.get(null);

            Class<?> builderClass = Class.forName("com.google.android.gms.auth.api.signin.GoogleSignInOptions$Builder");
            Constructor<?> builderCtor = builderClass.getConstructor(gsoClass);
            Object builder = builderCtor.newInstance(defaultSignIn);

            builderClass.getMethod("requestIdToken", String.class)
                    .invoke(builder, getServerClientId());
            builderClass.getMethod("requestEmail").invoke(builder);
            builderClass.getMethod("requestProfile").invoke(builder);
            Object gso = builderClass.getMethod("build").invoke(builder);

            Class<?> googleSignInClass = Class.forName("com.google.android.gms.auth.api.signin.GoogleSignIn");
            Object client = googleSignInClass
                    .getMethod("getClient", Activity.class, gsoClass)
                    .invoke(null, this, gso);
            Intent signInIntent = (Intent) client.getClass()
                    .getMethod("getSignInIntent")
                    .invoke(client);

            startActivityForResult(signInIntent, REQUEST_CODE_SIGN_IN);
        } catch (Throwable t) {
            Log.e(TAG, "Failed to start legacy Google Sign-In", t);
            finishWithResult(createError("Google Sign-In failed", safeMessage(unwrap(t))));
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQUEST_CODE_SIGN_IN) {
            return;
        }

        if (resultCode == Activity.RESULT_CANCELED && data == null) {
            finishWithResult(createCancelled());
            return;
        }

        try {
            Class<?> googleSignInClass = Class.forName("com.google.android.gms.auth.api.signin.GoogleSignIn");
            Object task = googleSignInClass
                    .getMethod("getSignedInAccountFromIntent", Intent.class)
                    .invoke(null, data);

            Class<?> apiExceptionClass = Class.forName("com.google.android.gms.common.api.ApiException");
            Method getResultMethod = task.getClass().getMethod("getResult", Class.class);
            Object account = getResultMethod.invoke(task, apiExceptionClass);

            String idToken = (String) account.getClass().getMethod("getIdToken").invoke(account);
            Uri photoUri = (Uri) account.getClass().getMethod("getPhotoUrl").invoke(account);
            String photoUrl = photoUri != null ? photoUri.toString() : null;

            if (idToken == null || idToken.isEmpty()) {
                Log.w(TAG, "Legacy Google Sign-In succeeded without an ID token");
                finishWithResult(createError("Google Sign-In failed", "No ID token returned by MicroG."));
                return;
            }

            finishWithResult(createGoogleId(idToken, photoUrl));
        } catch (Throwable t) {
            Throwable cause = unwrap(t);
            if ("com.google.android.gms.common.api.ApiException".equals(cause.getClass().getName())) {
                int statusCode = getApiExceptionStatusCode(cause);
                if (statusCode == 12501) { // GoogleSignInStatusCodes.SIGN_IN_CANCELLED
                    finishWithResult(createCancelled());
                    return;
                }
                Log.e(TAG, "Google Sign-In ApiException status=" + statusCode, cause);
                finishWithResult(createError(
                        "Google Sign-In failed",
                        "GMS error " + statusCode + ": " + safeMessage(cause)
                ));
                return;
            }
            Log.e(TAG, "Google Sign-In result handling failed", cause);
            finishWithResult(createError("Google Sign-In failed", safeMessage(cause)));
        }
    }

    @Override
    protected void onDestroy() {
        if (isFinishing()) {
            Object continuation = PENDING_CONTINUATION.getAndSet(null);
            if (continuation != null) {
                resumeContinuation(continuation, createCancelled());
            }
        }
        super.onDestroy();
    }

    private void finishWithResult(Object signInResult) {
        Object continuation = PENDING_CONTINUATION.getAndSet(null);
        finish();
        if (continuation != null) {
            resumeContinuation(continuation, signInResult);
        }
    }

    private static void resumeContinuation(Object continuation, Object value) {
        try {
            Method resumeWith = continuation.getClass().getMethod("resumeWith", Object.class);
            resumeWith.invoke(continuation, value);
        } catch (Throwable t) {
            Log.e(TAG, "Failed to resume continuation", t);
        }
    }

    private static Object getCoroutineSuspended() throws Exception {
        Class<?> intrinsicsKt = Class.forName("kotlin.coroutines.intrinsics.IntrinsicsKt");
        return intrinsicsKt.getMethod("getCOROUTINE_SUSPENDED").invoke(null);
    }

    private static Object createGoogleId(String idToken, String photoUrl) throws Exception {
        Class<?> cls = Class.forName(SIGN_IN_RESULT_GOOGLE_ID_CLASS);
        Constructor<?> ctor = cls.getConstructor(String.class, String.class);
        return ctor.newInstance(idToken, photoUrl);
    }

    private static Object createCancelled() {
        try {
            Class<?> cls = Class.forName(SIGN_IN_RESULT_CANCELLED_CLASS);
            return cls.getField("INSTANCE").get(null);
        } catch (Throwable t) {
            Log.e(TAG, "Failed to get SignInCancelled.INSTANCE", t);
            return null;
        }
    }

    private static Object createError(String title, String message) {
        try {
            Class<?> textModelClass = Class.forName(TEXT_MODEL_CLASS);
            Class<?> textClass = Class.forName(TEXT_MODEL_TEXT_CLASS);
            Constructor<?> textCtor = textClass.getConstructor(String.class);
            Object titleModel = textCtor.newInstance(title);
            Object messageModel = message != null ? textCtor.newInstance(message) : null;

            Class<?> errorClass = Class.forName(SIGN_IN_RESULT_ERROR_CLASS);
            Constructor<?> errorCtor = errorClass.getConstructor(textModelClass, textModelClass);
            return errorCtor.newInstance(titleModel, messageModel);
        } catch (Throwable t) {
            Log.e(TAG, "Failed to construct SignInError", t);
            return createCancelled();
        }
    }

    private static int getApiExceptionStatusCode(Throwable apiException) {
        try {
            Object status = apiException.getClass().getMethod("getStatusCode").invoke(apiException);
            return status instanceof Integer ? (Integer) status : -1;
        } catch (Throwable ignored) {
            return -1;
        }
    }

    private static Throwable unwrap(Throwable t) {
        if (t instanceof InvocationTargetException && t.getCause() != null) {
            return t.getCause();
        }
        return t;
    }

    private static String safeMessage(Throwable t) {
        String msg = t.getLocalizedMessage();
        return (msg != null && !msg.isEmpty()) ? msg : t.getClass().getSimpleName();
    }
}
