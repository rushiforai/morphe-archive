package app.template.extension.phaseai.kimi;

import android.accounts.Account;
import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Parcelable;
import android.util.Log;
import app.template.extension.extension.GmsCoreSupportPatch;
import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.HashMap;

/** Private transparent activity that launches MicroG's classic account UI for Kimi. */
public class KimiGoogleSignInActivity extends Activity {
    private static final String TAG = "MorpheKimiAuth";
    private static final int REQUEST_SIGN_IN = 41023;
    private String clientId;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        clientId = KimiHooks.readPendingClientId();
        if (clientId == null || clientId.isEmpty()) {
            KimiHooks.deliverNativeSignInResult(RESULT_CANCELED, null,
                    "Google sign-in request has no server client id");
            finish();
            return;
        }
        try {
            startActivityForResult(createSignInIntent(), REQUEST_SIGN_IN);
        } catch (Exception failure) {
            Log.e(TAG, "Unable to launch MicroG sign-in ("
                    + GmsCoreSupportPatch.getGmsCorePackageName() + ")", failure);
            KimiHooks.deliverNativeSignInResult(RESULT_CANCELED, null, failure.getMessage());
            finish();
        }
    }

    private Intent createSignInIntent() throws Exception {
        Class<?> scopeClass = Class.forName("com.google.android.gms.common.api.Scope");
        ArrayList<Object> scopes = new ArrayList<>();
        for (String name : new String[]{"openid", "profile", "email"}) {
            scopes.add(scopeClass.getConstructor(int.class, String.class).newInstance(1, name));
        }
        Class<?> optionsClass = Class.forName(
                "com.google.android.gms.auth.api.signin.GoogleSignInOptions");
        // Bundled play-services versions differ: the 9th parameter is a Map in some
        // builds and an ArrayList in others; pick whichever accepts a HashMap.
        Constructor<?> chosen = null;
        for (Constructor<?> candidate : optionsClass.getDeclaredConstructors()) {
            Class<?>[] parameters = candidate.getParameterTypes();
            if (parameters.length != 10 || parameters[0] != int.class
                    || parameters[1] != ArrayList.class || parameters[2] != Account.class
                    || parameters[3] != boolean.class || parameters[4] != boolean.class
                    || parameters[5] != boolean.class || parameters[6] != String.class
                    || parameters[7] != String.class || parameters[9] != String.class) {
                continue;
            }
            if (parameters[8].isAssignableFrom(HashMap.class)) {
                chosen = candidate;
                break;
            }
        }
        if (chosen == null) throw new NoSuchMethodException("No matching GoogleSignInOptions constructor");
        chosen.setAccessible(true);
        Object options = chosen.newInstance(
                1, scopes, null,
                true, true, false,
                clientId, null, new HashMap<>(), null
        );
        Object configuration = Class.forName(
                "com.google.android.gms.auth.api.signin.internal.SignInConfiguration")
                .getConstructor(String.class, optionsClass)
                .newInstance(getPackageName(), options);
        String microgPackage = GmsCoreSupportPatch.getGmsCorePackageName();
        Intent intent = new Intent(microgPackage + ".auth.GOOGLE_SIGN_IN")
                .setPackage(microgPackage)
                .putExtra("config", (Parcelable) configuration);
        // MicroG's AuthSignInActivity reads the nonce from this extra and embeds its
        // hash in the returned ID token; the app's server validates it.
        String nonce = KimiHooks.readPendingNonce();
        if (nonce != null && !nonce.isEmpty()) {
            intent.putExtra("nonce", nonce);
        }
        return intent;
    }

    private int nonceRetries = 0;

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQUEST_SIGN_IN) return;
        continueDelivery(resultCode, data);
    }

    private void continueDelivery(int resultCode, Intent data) {
        // MicroG keys its ID-token cache on token_request_options, so a per-nonce cache
        // miss mints a fresh token. If the delivered token still lacks the expected
        // nonce, invalidate and retry to force a fresh one.
        String expectedNonce = KimiHooks.readPendingNonce();
        if (expectedNonce != null && nonceRetries < 2 && data != null) {
            try {
                Object account = data.getParcelableExtra("googleSignInAccount");
                String idToken = account == null ? null
                        : app.template.extension.phaseai.shared.GoogleAccountBridge
                                .parcelAccount(account).idToken;
                String tokenNonce = app.template.extension.phaseai.shared.GoogleAccountBridge
                        .tokenNonce(idToken);
                if (!expectedNonce.equals(tokenNonce)) {
                    nonceRetries++;
                    Log.w(TAG, "MicroG returned a token without the requested nonce; retry "
                            + nonceRetries);
                    android.accounts.AccountManager.get(this)
                            .invalidateAuthToken("com.google", idToken);
                    startActivityForResult(createSignInIntent(), REQUEST_SIGN_IN);
                    return;
                }
            } catch (Throwable nonceCheckFailure) {
                // Deliver the result as-is when the nonce cannot be inspected.
            }
        }
        if (expectedNonce != null && nonceRetries >= 2) {
            Log.w(TAG, "Delivering last MicroG sign-in result after nonce retries");
        }
        KimiHooks.deliverNativeSignInResult(resultCode, data, null);
        finish();
    }
}
