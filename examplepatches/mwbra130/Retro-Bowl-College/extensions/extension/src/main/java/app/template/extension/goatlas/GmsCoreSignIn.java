package app.template.extension.goatlas;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.accounts.AccountManagerFuture;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Parcel;
import android.os.Process;
import android.util.Base64;
import android.util.Log;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.json.JSONObject;

@SuppressWarnings("unused")
public final class GmsCoreSignIn {

    private static final String TAG = "GmsCoreSignIn";
    private static final String ACCOUNT_TYPE = "app.morphe";
    private static final String MICROG_PACKAGE = "app.morphe.android.gms";
    private static final char MARKER = '\u0001';
    private static final Pattern MARKED_FIELD = Pattern.compile("(\\w+)=" + MARKER + "(\\d+)" + MARKER);
    private static final long TIMEOUT_MS = 120_000;
    private static final long RETRY_DELAY_MS = 4_000;

    private static volatile String lastServiceError;

    private GmsCoreSignIn() {
    }

    private static String shortError(Throwable throwable) {
        String message = String.valueOf(throwable.getMessage());
        if (message.length() > 160) {
            message = message.substring(0, 160);
        }
        return throwable.getClass().getName() + ": " + message;
    }

    public static void getCredential(Activity activity, String serverClientId, boolean useButtonFlow,
            boolean filterToAuthorized, Object callback, Class<?> successClass, Class<?> failureClass,
            Class<?> resultClass) {
        String authTokenType = serverClientId == null ? null
                : "audience:server:client_id:" + serverClientId.trim();
        TokenCallback tokenCallback = new TokenCallback(activity, authTokenType, callback, successClass,
                failureClass, resultClass);
        if (activity == null) {
            tokenCallback.fail("NO_ACTIVITY", "No activity available");
            return;
        }
        if (serverClientId == null || serverClientId.isEmpty()) {
            tokenCallback.fail("MISSING_SERVER_CLIENT_ID", "CredentialManager requires a serverClientId.");
            return;
        }
        if (!useButtonFlow) {
            tokenCallback.fail("NO_CREDENTIAL", "No authorized account");
            return;
        }
        lastServiceError = null;
        Handler mainHandler = new Handler(Looper.getMainLooper());
        mainHandler.postDelayed(() -> tokenCallback.fail("INTERRUPTED", "Google sign-in timed out"),
                TIMEOUT_MS);
        requestToken(activity, authTokenType, tokenCallback);
    }

    private static void requestToken(Activity activity, String authTokenType, TokenCallback tokenCallback) {
        try {
            AccountManager accountManager = AccountManager.get(activity);
            Account[] accounts = accountManager.getAccountsByType(ACCOUNT_TYPE);
            if (accounts.length > 0) {
                String accountName = accounts[0].name;
                new Thread(() -> requestTokenFromService(activity, accountName, authTokenType, tokenCallback),
                        "goatlas-token-service").start();
            } else {
                AccountManagerFuture<Bundle> future = accountManager.getAuthTokenByFeatures(ACCOUNT_TYPE,
                        authTokenType, null, activity, null, null, null, null);
                pollFuture(activity, authTokenType, tokenCallback, future);
            }
        } catch (Throwable throwable) {
            Log.e(TAG, "token request", throwable);
            tokenCallback.fail("UNKNOWN", String.valueOf(throwable.getMessage()));
        }
    }

    private static Bundle callTokenService(Activity activity, String accountName, String authTokenType)
            throws Exception {
        Intent serviceIntent = new Intent();
        serviceIntent.setComponent(new ComponentName(MICROG_PACKAGE,
                "com.google.android.gms.auth.GetToken"));
        AtomicReference<IBinder> binderRef = new AtomicReference<>();
        CountDownLatch connected = new CountDownLatch(1);
        ServiceConnection connection = new ServiceConnection() {
            @Override
            public void onServiceConnected(ComponentName name, IBinder service) {
                binderRef.set(service);
                connected.countDown();
            }

            @Override
            public void onServiceDisconnected(ComponentName name) {
            }
        };
        Context bindContext = activity.getApplicationContext();
        boolean bindResult = bindContext.bindService(serviceIntent, connection, Context.BIND_AUTO_CREATE);
        if (!bindResult) {
            throw new IllegalStateException("microG token service bind returned false");
        }
        try {
            boolean connectedInTime = connected.await(10, TimeUnit.SECONDS);
            if (!connectedInTime || binderRef.get() == null) {
                throw new IllegalStateException("microG token service did not connect");
            }
            Bundle extras = new Bundle();
            extras.putString("androidPackageName", activity.getPackageName());
            extras.putInt("callerUid", Process.myUid());
            extras.putInt("callerPid", Process.myPid());
            extras.putBoolean("handle_notification", false);
            Parcel data = Parcel.obtain();
            Parcel reply = Parcel.obtain();
            try {
                data.writeInterfaceToken("com.google.android.auth.IAuthManagerService");
                data.writeString(accountName);
                data.writeString(authTokenType);
                data.writeTypedObject(extras, 0);
                binderRef.get().transact(IBinder.FIRST_CALL_TRANSACTION, data, reply, 0);
                return readTokenServiceReply(reply);
            } finally {
                data.recycle();
                reply.recycle();
            }
        } finally {
            try {
                bindContext.unbindService(connection);
            } catch (Throwable throwable) {
                Log.e(TAG, "unbindService", throwable);
            }
        }
    }

    private static Bundle readTokenServiceReply(Parcel reply) {
        int start = reply.dataPosition();
        int size = reply.dataSize();
        int[] head = new int[4];
        int headCount = 0;
        try {
            while (headCount < head.length && reply.dataPosition() + 4 <= size) {
                head[headCount++] = reply.readInt();
            }
        } finally {
            reply.setDataPosition(start);
        }
        if (headCount >= 2 && head[1] == 0x4C444E42) {
            return reply.readBundle(GmsCoreSignIn.class.getClassLoader());
        }
        if (headCount >= 1 && head[0] == 0) {
            reply.readInt();
            if (headCount >= 3 && head[1] == 1 && head[3] == 0x4C444E42) {
                reply.readInt();
            }
            return reply.readBundle(GmsCoreSignIn.class.getClassLoader());
        }
        if (headCount >= 1 && head[0] < 0) {
            reply.readInt();
            String message = null;
            try {
                message = reply.readString();
            } catch (Throwable ignored) {
            }
            throw new IllegalStateException("microG token service exception code=" + head[0]
                    + (message == null ? "" : ": " + message));
        }
        return reply.readBundle(GmsCoreSignIn.class.getClassLoader());
    }

    private static void requestTokenFromService(Activity activity, String accountName, String authTokenType,
            TokenCallback tokenCallback) {
        long started = System.currentTimeMillis();
        boolean launched = false;
        while (!tokenCallback.completed.get()) {
            try {
                Bundle result = callTokenService(activity, accountName, authTokenType);
                String idToken = result == null ? null : result.getString(AccountManager.KEY_AUTHTOKEN);
                if (idToken != null) {
                    succeed(tokenCallback, idToken, result.getString(AccountManager.KEY_ACCOUNT_NAME));
                    return;
                }
                String error = result == null ? "null result" : result.getString("Error");
                lastServiceError = error;
                Intent recovery = result == null ? null : result.getParcelable("userRecoveryIntent");
                if (recovery != null && !launched) {
                    launched = true;
                    showAccountConfirmation(activity, accountName, recovery, tokenCallback);
                } else if (recovery == null) {
                    fallbackToAccountManager(activity, authTokenType, tokenCallback);
                    return;
                }
            } catch (Throwable throwable) {
                lastServiceError = shortError(throwable);
                Log.e(TAG, "token service call", throwable);
                fallbackToAccountManager(activity, authTokenType, tokenCallback);
                return;
            }
            if (System.currentTimeMillis() - started > TIMEOUT_MS - 10_000) {
                return;
            }
            try {
                Thread.sleep(RETRY_DELAY_MS);
            } catch (InterruptedException e) {
                return;
            }
        }
    }

    private static void showAccountConfirmation(Activity activity, String accountName, Intent recovery,
            TokenCallback tokenCallback) {
        new Handler(Looper.getMainLooper()).post(() -> {
            try {
                new AlertDialog.Builder(activity)
                        .setTitle("Continue with Google")
                        .setMessage(accountName
                                + "\n\nGoAtlas is asking microG for permission to sign in"
                                + " with this Google account.")
                        .setPositiveButton("Continue", (dialog, which) -> {
                            try {
                                activity.startActivity(recovery);
                            } catch (Throwable throwable) {
                                Log.e(TAG, "confirmation launch", throwable);
                                tokenCallback.fail("UNKNOWN", String.valueOf(throwable.getMessage()));
                            }
                        })
                        .setNegativeButton("Cancel", (dialog, which) -> tokenCallback.fail("NO_CREDENTIAL",
                                "Google sign-in cancelled"))
                        .setOnCancelListener(dialog -> tokenCallback.fail("NO_CREDENTIAL",
                                "Google sign-in cancelled"))
                        .show();
            } catch (Throwable throwable) {
                Log.e(TAG, "account confirmation", throwable);
                try {
                    activity.startActivity(recovery);
                } catch (Throwable launchThrowable) {
                    Log.e(TAG, "confirmation launch", launchThrowable);
                    tokenCallback.fail("UNKNOWN", String.valueOf(launchThrowable.getMessage()));
                }
            }
        });
    }

    private static void fallbackToAccountManager(Activity activity, String authTokenType,
            TokenCallback tokenCallback) {
        try {
            AccountManager accountManager = AccountManager.get(activity);
            Account[] accounts = accountManager.getAccountsByType(ACCOUNT_TYPE);
            if (accounts.length == 0) {
                tokenCallback.fail("NO_CREDENTIAL", "No microG account visible");
                return;
            }
            AccountManagerFuture<Bundle> future = accountManager.getAuthToken(accounts[0], authTokenType, null,
                    false, null, null);
            pollFuture(activity, authTokenType, tokenCallback, future);
        } catch (Throwable throwable) {
            Log.e(TAG, "fallback", throwable);
            tokenCallback.fail("UNKNOWN", String.valueOf(throwable.getMessage()));
        }
    }

    private static void pollFuture(Activity activity, String authTokenType, TokenCallback tokenCallback,
            AccountManagerFuture<Bundle> future) {
        new Thread(() -> {
            long started = System.currentTimeMillis();
            while (!tokenCallback.completed.get()) {
                if (future.isDone()) {
                    try {
                        handleResult(activity, authTokenType, tokenCallback, future.getResult());
                    } catch (Throwable throwable) {
                        Log.e(TAG, "future getResult", throwable);
                        tokenCallback.fail("UNKNOWN", String.valueOf(throwable.getMessage()));
                    }
                    return;
                }
                if (System.currentTimeMillis() - started > TIMEOUT_MS - 5_000) {
                    return;
                }
                try {
                    Thread.sleep(250);
                } catch (InterruptedException e) {
                    return;
                }
            }
        }, "goatlas-token-poll").start();
    }

    private static void handleResult(Activity activity, String authTokenType, TokenCallback tokenCallback,
            Bundle result) {
        String idToken = result.getString(AccountManager.KEY_AUTHTOKEN);
        if (idToken != null) {
            succeed(tokenCallback, idToken, result.getString(AccountManager.KEY_ACCOUNT_NAME));
            return;
        }
        Intent intent = result.getParcelable(AccountManager.KEY_INTENT);
        if (intent != null) {
            tokenCallback.fail("NO_CREDENTIAL",
                    "Morphe MicroG confirmation screen is not launchable from GoAtlas"
                            + (lastServiceError == null ? "" : "; token service error was " + lastServiceError));
            return;
        }
        tokenCallback.fail("NO_CREDENTIAL", "Morphe MicroG returned no token"
                + (lastServiceError == null ? "" : "; token service error was " + lastServiceError));
    }

    public static void completeUnit(Object callback, Class<?> resultClass) {
        try {
            complete(callback, resultClass, null);
        } catch (Throwable throwable) {
            Log.e(TAG, "Could not complete the request", throwable);
        }
    }

    private static void succeed(TokenCallback tokenCallback, String idToken, String accountName) {
        try {
            JSONObject claims = decodeClaims(idToken);
            String email = claims.optString("email", accountName);
            Map<String, String> fields = new HashMap<>();
            fields.put("displayName", claims.optString("name", null));
            fields.put("givenName", claims.optString("given_name", null));
            fields.put("familyName", claims.optString("family_name", null));
            fields.put("email", email);
            fields.put("uniqueId", claims.optString("sub", email));
            fields.put("id", claims.optString("sub", email));
            fields.put("idToken", idToken);
            fields.put("profilePictureUri", claims.optString("picture", null));
            Constructor<?> successConstructor = singleArgumentConstructor(tokenCallback.successClass);
            Object credential = newCredential(successConstructor.getParameterTypes()[0], fields);
            tokenCallback.complete(successConstructor.newInstance(credential));
        } catch (Throwable throwable) {
            Log.e(TAG, "deliver credential", throwable);
            tokenCallback.completed.set(false);
            tokenCallback.fail("UNKNOWN", String.valueOf(throwable.getMessage()));
        }
    }

    private static Object newCredential(Class<?> credentialClass, Map<String, String> fields) throws Exception {
        Constructor<?> constructor = stringConstructor(credentialClass);
        int parameterCount = constructor.getParameterTypes().length;
        String[] markers = new String[parameterCount];
        for (int i = 0; i < parameterCount; i++) {
            markers[i] = MARKER + Integer.toString(i) + MARKER;
        }
        String[] arguments = new String[parameterCount];
        Matcher matcher = MARKED_FIELD.matcher(constructor.newInstance((Object[]) markers).toString());
        while (matcher.find()) {
            arguments[Integer.parseInt(matcher.group(2))] = fields.get(matcher.group(1));
        }
        return constructor.newInstance((Object[]) arguments);
    }

    private static Constructor<?> stringConstructor(Class<?> type) throws NoSuchMethodException {
        for (Constructor<?> constructor : type.getConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            boolean allStrings = parameterTypes.length > 0;
            for (Class<?> parameterType : parameterTypes) {
                allStrings &= parameterType == String.class;
            }
            if (allStrings) {
                return constructor;
            }
        }
        throw new NoSuchMethodException(type.getName() + " has no String constructor");
    }

    private static Constructor<?> singleArgumentConstructor(Class<?> type) throws NoSuchMethodException {
        for (Constructor<?> constructor : type.getConstructors()) {
            if (constructor.getParameterTypes().length == 1) {
                return constructor;
            }
        }
        throw new NoSuchMethodException(type.getName() + " has no single-argument constructor");
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    private static Object enumValue(Class<?> typeClass, String name) {
        return Enum.valueOf((Class<Enum>) typeClass.asSubclass(Enum.class), name);
    }

    private static void complete(Object callback, Class<?> resultClass, Object value) throws Exception {
        Constructor<?> resultConstructor = resultClass.getDeclaredConstructor(Object.class);
        resultConstructor.setAccessible(true);
        Method invoke = callback.getClass().getMethod("invoke", Object.class);
        invoke.setAccessible(true);
        invoke.invoke(callback, resultConstructor.newInstance(value));
    }

    private static JSONObject decodeClaims(String idToken) {
        try {
            String[] parts = idToken.split("\\.");
            if (parts.length < 2) {
                return new JSONObject();
            }
            byte[] payload = Base64.decode(parts[1], Base64.URL_SAFE | Base64.NO_PADDING | Base64.NO_WRAP);
            return new JSONObject(new String(payload, StandardCharsets.UTF_8));
        } catch (Throwable throwable) {
            return new JSONObject();
        }
    }

    private static final class TokenCallback {

        private final Activity activity;
        private final String authTokenType;
        private final Object callback;
        private final Class<?> successClass;
        private final Class<?> failureClass;
        private final Class<?> resultClass;
        private final AtomicBoolean completed = new AtomicBoolean();

        TokenCallback(Activity activity, String authTokenType, Object callback, Class<?> successClass,
                Class<?> failureClass, Class<?> resultClass) {
            this.activity = activity;
            this.authTokenType = authTokenType;
            this.callback = callback;
            this.successClass = successClass;
            this.failureClass = failureClass;
            this.resultClass = resultClass;
        }

        void complete(Object value) {
            if (completed.compareAndSet(false, true)) {
                new Handler(Looper.getMainLooper()).post(() -> {
                    try {
                        GmsCoreSignIn.complete(callback, resultClass, value);
                    } catch (Throwable throwable) {
                        Log.e(TAG, "deliver success to Dart", throwable);
                    }
                });
            }
        }

        void fail(String type, String message) {
            if (!completed.compareAndSet(false, true)) {
                return;
            }
            new Handler(Looper.getMainLooper()).post(() -> deliverFailure(type, message));
        }

        private void deliverFailure(String type, String message) {
            try {
                Constructor<?> failureConstructor = null;
                for (Constructor<?> constructor : failureClass.getConstructors()) {
                    Class<?>[] parameterTypes = constructor.getParameterTypes();
                    if (parameterTypes.length == 3 && parameterTypes[0].isEnum()) {
                        failureConstructor = constructor;
                    }
                }
                if (failureConstructor == null) {
                    throw new NoSuchMethodException("No failure constructor");
                }
                Object failureType = enumValue(failureConstructor.getParameterTypes()[0], type);
                GmsCoreSignIn.complete(callback, resultClass,
                        failureConstructor.newInstance(failureType, message, null));
            } catch (Throwable throwable) {
                Log.e(TAG, "deliver failure to Dart", throwable);
            }
        }

    }
}
