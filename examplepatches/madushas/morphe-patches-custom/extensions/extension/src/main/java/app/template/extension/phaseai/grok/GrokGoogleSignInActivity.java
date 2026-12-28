package app.template.extension.phaseai.grok;

import android.accounts.Account;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import app.template.extension.extension.GmsCoreSupportPatch;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;

/** Starts MicroG's classic account UI and adapts its result to Grok's credential model. */
public final class GrokGoogleSignInActivity extends Activity {
    private static final int REQUEST_SIGN_IN = 0x6d47;
    private static final String CLIENT_ID =
            "455662147616-fai32tqkrc0mqkouoe6l0suk287lkb1k.apps.googleusercontent.com";

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            Intent intent = createSignInIntent(this);
            startActivityForResult(intent, REQUEST_SIGN_IN);
        } catch (Throwable failure) {
            GrokHooks.deliverNativeSignInResult(null, failure);
            finish();
        }
    }

    private static Intent createSignInIntent(Context context) throws Exception {
        Class<?> scopeClass = Class.forName("com.google.android.gms.common.api.Scope");
        ArrayList<Object> scopes = new ArrayList<>();
        for (String name : new String[]{"openid", "profile", "email"}) {
            scopes.add(scopeClass.getConstructor(int.class, String.class).newInstance(1, name));
        }
        Object options = Class.forName("com.google.android.gms.auth.api.signin.GoogleSignInOptions")
                .getConstructor(int.class, ArrayList.class, Account.class, boolean.class,
                        boolean.class, boolean.class, String.class, String.class,
                        HashMap.class, String.class)
                .newInstance(3, scopes, null, true, false, false,
                        CLIENT_ID, null, new HashMap<String, Object>(), null);
        Object configuration = Class.forName(
                        "com.google.android.gms.auth.api.signin.internal.SignInConfiguration")
                .getConstructor(String.class,
                        Class.forName("com.google.android.gms.auth.api.signin.GoogleSignInOptions"))
                .newInstance(context.getPackageName(), options);
        String microgPackage = GmsCoreSupportPatch.getGmsCorePackageName();
        return new Intent(microgPackage + ".auth.GOOGLE_SIGN_IN")
                .setPackage(microgPackage)
                .putExtra("config", (android.os.Parcelable) configuration);
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQUEST_SIGN_IN) return;
        try {
            if (resultCode != RESULT_OK || data == null) {
                throw new IllegalStateException("Google sign-in was cancelled");
            }
            Object account = data.getParcelableExtra("googleSignInAccount");
            if (account == null) throw new IllegalStateException("No Google account was returned");
            String idToken = stringField(account, "b");
            if (idToken == null || idToken.isEmpty()) {
                throw new IllegalStateException("MicroG returned no Google ID token");
            }
            Bundle credential = new Bundle();
            credential.putString("com.google.android.libraries.identity.googleid.BUNDLE_KEY_ID",
                    requiredField(account, "a"));
            credential.putString("com.google.android.libraries.identity.googleid.BUNDLE_KEY_ID_TOKEN",
                    idToken);
            putOptional(credential, "BUNDLE_KEY_DISPLAY_NAME", stringField(account, "c"));
            putOptional(credential, "BUNDLE_KEY_FAMILY_NAME", stringField(account, "k"));
            putOptional(credential, "BUNDLE_KEY_GIVEN_NAME", stringField(account, "j"));
            credential.putParcelable("com.google.android.libraries.identity.googleid." +
                    "BUNDLE_KEY_PROFILE_PICTURE_URI", (Uri) field(account, "e"));
            GrokHooks.deliverNativeSignInResult(credential, null);
        } catch (Throwable failure) {
            GrokHooks.deliverNativeSignInResult(null, failure);
        } finally {
            finish();
        }
    }

    private static void putOptional(Bundle bundle, String shortKey, String value) {
        if (value != null) {
            bundle.putString("com.google.android.libraries.identity.googleid." + shortKey, value);
        }
    }

    private static String requiredField(Object target, String name) throws Exception {
        String value = stringField(target, name);
        if (value == null || value.isEmpty()) {
            throw new IllegalStateException("Google account has no stable ID");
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
