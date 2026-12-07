package app.morphe.extension.mfp.signin;

import android.accounts.Account;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Parcel;
import android.os.Parcelable;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;

import app.morphe.extension.mfp.patches.GmsCoreSupportPatch;
import app.morphe.extension.mfp.Reflection;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceUtils;

/**
 * Google sign-in through GmsCore (microG).
 * <p>
 * The sign-in screen uses Google One Tap, which GmsCore does not provide. This runs the
 * classic Google sign-in screen instead, which GmsCore does provide, and passes the signed
 * in account to the sign-in screen as One Tap would. Declared in the manifest by the
 * GmsCore support patch.
 */
@SuppressWarnings({"deprecation", "unused"})
public class GoogleSignInBridgeActivity extends Activity {
    private static final int REQUEST_SIGN_IN = 0x4D46;
    private static final String CLASS_OPTIONS = "com.google.android.gms.auth.api.signin.GoogleSignInOptions";
    private static final String CLASS_CONFIGURATION = "com.google.android.gms.auth.api.signin.internal.SignInConfiguration";
    private static final String CLASS_HUB = "com.google.android.gms.auth.api.signin.internal.SignInHubActivity";
    private static final String CLASS_SCOPE = "com.google.android.gms.common.api.Scope";
    private static final String CLASS_GOOGLE_DATA = "com.myfitnesspal.feature.registration.model.GoogleData";

    private static WeakReference<Activity> loginActivity = new WeakReference<>(null);
    private static boolean loginFlag;

    /** "view model getter,view model method": the sign-in screen's handler of a Google account. */
    private static String handlerNames() {
        return ""; // Modified during patching.
    }

    /**
     * Injection point. Called when Google sign-in starts on the sign-in screen.
     *
     * @return If the sign-in was started here instead of with One Tap.
     */
    public static boolean startSignIn(Activity activity, boolean flag) {
        if (!GmsCoreSupportPatch.isPatchIncluded() || !GmsCoreSupportPatch.isGmsCoreInstalled(activity)
                || GmsCoreSupportPatch.isGmsCoreOutdated(activity)) {
            return false;
        }
        loginActivity = new WeakReference<>(activity);
        loginFlag = flag;
        activity.startActivity(new Intent(activity, GoogleSignInBridgeActivity.class));
        return true;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState != null) return;
        try {
            startActivityForResult(signInIntent(), REQUEST_SIGN_IN);
        } catch (Exception ex) {
            Logger.printException(() -> "GoogleSignInBridgeActivity start failure", ex);
            fail();
        }
    }

    /** The classic sign-in screen, asking for an ID token for MyFitnessPal's server. */
    private Intent signInIntent() throws Exception {
        ClassLoader loader = getClassLoader();
        Constructor<?> scope = Class.forName(CLASS_SCOPE, true, loader).getConstructor(int.class, String.class);
        ArrayList<Object> scopes = new ArrayList<>();
        for (String name : new String[]{"openid", "profile", "email"}) scopes.add(scope.newInstance(1, name));

        String serverClientId = getString(ResourceUtils.getStringIdentifier("server_client_id"));
        // GoogleSignInOptions(version, scopes, account, idTokenRequested, serverAuthCodeRequested,
        //                     forceCodeForRefreshToken, serverClientId, hostedDomain, extensions, logSessionId)
        Constructor<?> options = Class.forName(CLASS_OPTIONS, true, loader).getConstructor(
                int.class, ArrayList.class, Account.class, boolean.class, boolean.class, boolean.class,
                String.class, String.class, HashMap.class, String.class);
        Object signInOptions = options.newInstance(3, scopes, null, true, false, false,
                serverClientId, null, new HashMap<>(), null);

        Class<?> configurationClass = Class.forName(CLASS_CONFIGURATION, true, loader);
        Object configuration = configurationClass.getConstructor(String.class, signInOptions.getClass())
                .newInstance(getPackageName(), signInOptions);
        Bundle bundle = new Bundle();
        bundle.putParcelable("config", (Parcelable) configuration);
        Intent intent = new Intent("com.google.android.gms.auth.GOOGLE_SIGN_IN");
        intent.setClassName(this, CLASS_HUB);
        intent.putExtra("config", bundle);
        return intent;
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQUEST_SIGN_IN) return;
        try {
            Parcelable account = null;
            if (data != null) {
                data.setExtrasClassLoader(getClassLoader());
                account = data.getParcelableExtra("googleSignInAccount");
            }
            if (account == null) {
                // Cancelled, or failed: GmsCore shows its own errors.
                Logger.printInfo(() -> "Google sign-in returned no account, result " + resultCode);
                finish();
                return;
            }
            deliver(account);
        } catch (Exception ex) {
            Logger.printException(() -> "GoogleSignInBridgeActivity result failure", ex);
            fail();
            return;
        }
        finish();
    }

    /**
     * Passes the account to the sign-in screen as One Tap's credential would be:
     * GoogleData(idToken, email, displayName, givenName, familyName, photoUrl, password).
     */
    private void deliver(Parcelable account) throws Exception {
        Activity login = loginActivity.get();
        if (login == null || login.isFinishing()) return;
        SignInAccount values = SignInAccount.read(account);
        // MyFitnessPal's server signs in with the ID token, so the account is no use without one.
        if (values.idToken == null || values.idToken.isEmpty()) {
            throw new IllegalStateException("Google account has no ID token");
        }
        Object googleData = Class.forName(CLASS_GOOGLE_DATA, true, getClassLoader())
                .getConstructor(String.class, String.class, String.class, String.class, String.class,
                        String.class, String.class)
                .newInstance(values.idToken, values.email, values.displayName, values.givenName,
                        values.familyName, values.photoUrl, null);

        String[] names = handlerNames().split(",");
        if (names.length != 2) throw new IllegalStateException("Sign-in handler names missing");
        Method getter = Reflection.method(login.getClass(), names[0], 0);
        Object viewModel = getter.invoke(login);
        Method handler = Reflection.method(viewModel.getClass(), names[1], 2);
        handler.invoke(viewModel, loginFlag, googleData);
    }

    /**
     * The values of a GoogleSignInAccount. Its fields have obfuscated names, so they are read
     * from its parcel instead. GoogleSignInAccount is a SafeParcelable: each value is stored
     * under a fixed number, which is how GmsCore sends it to the app.
     */
    static final class SignInAccount {
        /** The field number of a SafeParcelable's header. */
        private static final int OBJECT_HEADER = 0x4F45;
        private static final int ID_TOKEN = 3;
        private static final int EMAIL = 4;
        private static final int DISPLAY_NAME = 5;
        private static final int PHOTO_URL = 6;
        private static final int GIVEN_NAME = 11;
        private static final int FAMILY_NAME = 12;

        String idToken, email, displayName, photoUrl, givenName, familyName;

        /** @throws IllegalArgumentException If the parcel is not a SafeParcelable as expected. */
        static SignInAccount read(Parcelable account) {
            SignInAccount values = new SignInAccount();
            Parcel parcel = Parcel.obtain();
            try {
                account.writeToParcel(parcel, 0);
                parcel.setDataPosition(0);
                int objectHeader = parcel.readInt();
                if ((objectHeader & 0xFFFF) != OBJECT_HEADER) {
                    throw new IllegalArgumentException("Not a SafeParcelable: header " + Integer.toHexString(objectHeader));
                }
                int end = checkedEnd(parcel, readSize(parcel, objectHeader), parcel.dataSize());
                while (parcel.dataPosition() < end) {
                    int header = parcel.readInt();
                    int size = readSize(parcel, header);
                    int start = parcel.dataPosition();
                    checkedEnd(parcel, size, end);
                    switch (header & 0xFFFF) {
                        case ID_TOKEN -> values.idToken = parcel.readString();
                        case EMAIL -> values.email = parcel.readString();
                        case DISPLAY_NAME -> values.displayName = parcel.readString();
                        case PHOTO_URL -> {
                            Uri photo = Uri.CREATOR.createFromParcel(parcel);
                            values.photoUrl = photo == null ? null : photo.toString();
                        }
                        case GIVEN_NAME -> values.givenName = parcel.readString();
                        case FAMILY_NAME -> values.familyName = parcel.readString();
                        default -> { }
                    }
                    parcel.setDataPosition(start + size);
                }
            } finally {
                parcel.recycle();
            }
            return values;
        }

        /**
         * @return Where a value of this size that starts here ends.
         * @throws IllegalArgumentException If it would end past the limit.
         */
        private static int checkedEnd(Parcel parcel, int size, int limit) {
            int end = parcel.dataPosition() + size;
            if (size < 0 || end > limit) throw new IllegalArgumentException("Bad SafeParcelable size " + size);
            return end;
        }

        /** A SafeParcelable field size: in the header, or in the next int when too large. */
        private static int readSize(Parcel parcel, int header) {
            return (header & 0xFFFF0000) == 0xFFFF0000 ? parcel.readInt() : (header >>> 16) & 0xFFFF;
        }
    }

    private void fail() {
        Toast.makeText(this, "Google sign-in failed", Toast.LENGTH_LONG).show();
        finish();
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(0, 0);
    }
}
