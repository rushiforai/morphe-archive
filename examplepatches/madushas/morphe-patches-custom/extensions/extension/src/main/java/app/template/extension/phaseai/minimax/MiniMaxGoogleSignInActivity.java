package app.template.extension.phaseai.minimax;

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

/** Private transparent activity that launches MicroG's classic account UI for MiniMax. */
public class MiniMaxGoogleSignInActivity extends Activity {
    private static final String TAG = "MorpheMiniMaxAuth";
    private static final int REQUEST_SIGN_IN = 41024;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            startActivityForResult(createSignInIntent(), REQUEST_SIGN_IN);
        } catch (Exception failure) {
            Log.e(TAG, "Unable to launch native MicroG sign-in", failure);
            MiniMaxHooks.deliverNativeSignInResult(RESULT_CANCELED, null, failure.getMessage());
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
        // The server client id is extracted from MiniMax's own credential request at
        // runtime and carried through MicroMaxHooks.pendingClientId.
        String clientId = MiniMaxHooks.readPendingClientId();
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
        String nonce = MiniMaxHooks.readPendingNonce();
        if (nonce != null && !nonce.isEmpty()) {
            intent.putExtra("nonce", nonce);
        }
        return intent;
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQUEST_SIGN_IN) return;
        MiniMaxHooks.deliverNativeSignInResult(resultCode, data, null);
        finish();
    }
}
