/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.apkpure;

import android.app.Activity;
import android.app.Fragment;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Parcelable;
import android.util.Log;

import org.json.JSONObject;

import java.lang.reflect.Method;

import app.fakh.extension.shared.GmsCoreCheck;

/**
 * Google sign-in through GmsCore (microG RE). APKPure's own sign-in code is in a plugin it downloads at runtime, out of
 * a patch's reach, so the app's calls into the plugin come here instead. The Play services classes that go in and out of
 * GmsCore are reached through the plugin's class loader, which is its own in some releases and the app's in others.
 */
@SuppressWarnings("deprecation")
public final class GmsCore {
    private static final String TAG = "FakhPatches";
    private static final String GMS_CORE = "app.revanced.android.gms";
    private static final String SIGN_IN = "com.google.android.gms.auth.api.signin.";
    /** The OAuth client of APKPure's server, which the ID token is issued for. The plugin asks for the same one. */
    private static final String SERVER_CLIENT_ID = "445297986467-palrvcjdafooi4pu4cg7hdua3jkjr54q.apps.googleusercontent.com";

    private GmsCore() {
    }

    /**
     * Called in place of the plugin's {@code IGoogleAuth.signIn}.
     *
     * @param auth     the plugin's IGoogleAuth
     * @param context  the login activity
     * @param listener the app's IUserInfoLister, which gets the account or the error
     */
    public static void signIn(Object auth, Context context, Object listener) {
        GmsCoreCheck.require("Continue with Google");
        try {
            SignInFragment fragment = new SignInFragment();
            fragment.auth = auth;
            fragment.listener = listener;
            fragment.request = request(auth.getClass().getClassLoader(), context.getPackageName());
            ((Activity) context).getFragmentManager().beginTransaction().add(fragment, TAG).commitAllowingStateLoss();
        } catch (Exception e) {
            fail(listener, e);
        }
    }

    /** The intent the Play services auth library starts for an ID token and the email address, aimed at GmsCore. */
    private static Intent request(ClassLoader plugin, String packageName) throws ReflectiveOperationException {
        Class<?> options = plugin.loadClass(SIGN_IN + "GoogleSignInOptions");
        Class<?> builder = plugin.loadClass(SIGN_IN + "GoogleSignInOptions$Builder");
        Object request = builder.getConstructor(options).newInstance(options.getField("DEFAULT_SIGN_IN").get(null));
        builder.getMethod("requestIdToken", String.class).invoke(request, SERVER_CLIENT_ID);
        builder.getMethod("requestEmail").invoke(request);
        Object config = plugin.loadClass(SIGN_IN + "internal.SignInConfiguration").getConstructor(String.class, options)
                .newInstance(packageName, builder.getMethod("build").invoke(request));
        return new Intent(GMS_CORE + ".auth.GOOGLE_SIGN_IN").setPackage(GMS_CORE).putExtra("config", (Parcelable) config);
    }

    /** Reads the account out of a SignInAccount. Newer versions of the auth library obfuscate the getter's name. */
    private static Object account(Object signInAccount) throws ReflectiveOperationException {
        for (Method method : signInAccount.getClass().getMethods()) {
            if (method.getParameterTypes().length == 0 && method.getReturnType().getName().equals(SIGN_IN + "GoogleSignInAccount")) {
                return method.invoke(signInAccount);
            }
        }
        throw new NoSuchMethodException("SignInAccount has no GoogleSignInAccount getter");
    }

    /** Hands an error to the app, which closes its loading dialog and shows it. */
    private static void fail(Object listener, Exception error) {
        Log.w(TAG, "APKPure: Google sign-in failed", error);
        try {
            call(listener, "onError", Exception.class, error);
        } catch (ReflectiveOperationException e) {
            Log.w(TAG, "APKPure: login listener failed", e);
        }
    }

    /** Calls the one-parameter method {@code name} of a plugin or app object. */
    private static Object call(Object target, String name, Class<?> type, Object argument) throws ReflectiveOperationException {
        return target.getClass().getMethod(name, type).invoke(target, argument);
    }

    /** Starts GmsCore's account picker and receives its result, without touching the login activity's own results. */
    public static final class SignInFragment extends Fragment {
        private Object auth;
        private Object listener;
        private Intent request;

        @Override
        public void onCreate(Bundle state) {
            super.onCreate(state);
            // Keeps the listener when the activity is recreated, such as on folding the phone.
            setRetainInstance(true);
            // Null when the system restores the fragment in a new process, where the sign-in is lost.
            if (request == null) return;
            try {
                startActivityForResult(request, 1);
            } catch (Exception e) {
                finish();
                fail(listener, e);
            }
        }

        @Override
        public void onActivityResult(int requestCode, int resultCode, Intent data) {
            finish();
            if (listener == null) return;
            try {
                if (data != null) data.setExtrasClassLoader(auth.getClass().getClassLoader());
                Object result = data == null ? null : data.getParcelableExtra("signInAccount");
                Object account = result == null ? null : account(result);
                if (account == null) {
                    throw new Exception("Google sign-in returned no account (result " + resultCode + ")");
                }
                // The plugin reads the account from this extra and turns it into the JSON the app expects.
                data.putExtra("googleSignInAccount", (Parcelable) account);
                call(listener, "onSuccess", JSONObject.class, call(auth, "getGoogleSignInAccount", Intent.class, data));
            } catch (Exception e) {
                fail(listener, e);
            }
        }

        /** Removes this fragment, which is done after one result. */
        private void finish() {
            if (getFragmentManager() != null) getFragmentManager().beginTransaction().remove(this).commitAllowingStateLoss();
        }
    }
}
