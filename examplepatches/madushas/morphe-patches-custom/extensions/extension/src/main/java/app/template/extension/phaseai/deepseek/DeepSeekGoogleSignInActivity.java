package app.template.extension.phaseai.deepseek;

import android.accounts.Account;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Parcelable;
import android.util.Log;
import app.template.extension.extension.GmsCoreSupportPatch;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;

/** Private transparent activity that launches MicroG's classic account UI for DeepSeek. */
public class DeepSeekGoogleSignInActivity extends Activity {
    private static final String TAG = "MorpheDeepSeekAuth";
    private static final int REQUEST_SIGN_IN = 41021;
    private static final String CLIENT_ID =
            "205977709770-d5tq15okhed1frem9bm162csm4ro5rl8.apps.googleusercontent.com";
    private static final String ID_TOKEN_TYPE =
            "com.google.android.libraries.identity.googleid.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL";

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            startActivityForResult(createSignInIntent(), REQUEST_SIGN_IN);
        } catch (Exception failure) {
            Log.e(TAG, "Unable to launch native MicroG sign-in", failure);
            DeepSeekHooks.deliverNativeSignInResult(RESULT_CANCELED, null, failure.getMessage());
            finish();
        }
    }

    private Intent createSignInIntent() throws Exception {
        // MicroG rejects a scope-less token request (Error=BAD_REQUEST, MISSING_SCOPE);
        // an ID-token sign-in needs openid + profile + email, same as the verified Grok adapter.
        Class<?> scopeClass = Class.forName("com.google.android.gms.common.api.Scope");
        ArrayList<Object> scopes = new ArrayList<>();
        for (String name : new String[]{"openid", "profile", "email"}) {
            scopes.add(scopeClass.getConstructor(int.class, String.class).newInstance(1, name));
        }
        Class<?> optionsClass = Class.forName("com.google.android.gms.auth.api.signin.GoogleSignInOptions");
        Object options = optionsClass.getConstructor(
                int.class, ArrayList.class, Account.class,
                boolean.class, boolean.class, boolean.class,
                String.class, String.class, HashMap.class, String.class
        ).newInstance(
                3, scopes, null,
                true, false, false,
                CLIENT_ID, null, new HashMap<String, Object>(), null
        );
        Object configuration = Class.forName(
                "com.google.android.gms.auth.api.signin.internal.SignInConfiguration")
                .getConstructor(String.class, optionsClass)
                .newInstance(getPackageName(), options);
        String microgPackage = GmsCoreSupportPatch.getGmsCorePackageName();
        return new Intent(microgPackage + ".auth.GOOGLE_SIGN_IN")
                .setPackage(microgPackage)
                .putExtra("config", (Parcelable) configuration);
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQUEST_SIGN_IN) return;
        DeepSeekHooks.deliverNativeSignInResult(resultCode, data, null);
        finish();
    }
}
