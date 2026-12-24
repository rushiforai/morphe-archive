package app.badminton.extension;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.GoogleAuthProvider;
import java.lang.reflect.Method;

/** Legacy Google Sign-In flow backed by MicroG-RE (Credential Manager is unsupported there). */
public final class MicroGLogin {
    private static final int REQUEST_CODE = 0x4247;

    private MicroGLogin() {}

    public static void signIn(Object identity, Activity activity, String requestId) {
        String webClientId = resolveWebClientId(activity);
        if (webClientId == null || webClientId.isEmpty()) {
            finish(identity, requestId, "failed");
            return;
        }
        GoogleSignInOptions options = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(webClientId)
                .requestEmail()
                .build();
        GoogleSignInClient client = GoogleSignIn.getClient(activity, options);
        client.silentSignIn().addOnCompleteListener(activity, task -> {
            if (task.isSuccessful() && task.getResult() != null && task.getResult().getIdToken() != null) {
                exchange(identity, requestId, task.getResult().getIdToken());
            } else {
                interactive(identity, activity, client, requestId);
            }
        });
    }

    private static void interactive(Object identity, Activity activity, GoogleSignInClient client, String requestId) {
        try {
            PickerFragment fragment = new PickerFragment();
            fragment.identity = identity;
            fragment.requestId = requestId;
            ((androidx.fragment.app.FragmentActivity) activity).getSupportFragmentManager()
                    .beginTransaction()
                    .add(fragment, "bino_microg_signin")
                    .commitNowAllowingStateLoss();
            fragment.start(client);
        } catch (Throwable t) {
            finish(identity, requestId, "failed");
        }
    }

    public static final class PickerFragment extends Fragment {
        Object identity;
        String requestId;

        void start(GoogleSignInClient client) {
            startActivityForResult(client.getSignInIntent(), REQUEST_CODE);
        }

        @Override
        public void onActivityResult(int requestCode, int resultCode, Intent data) {
            super.onActivityResult(requestCode, resultCode, data);
            if (requestCode != REQUEST_CODE) return;
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            task.addOnCompleteListener(t -> {
                if (t.isSuccessful() && t.getResult() != null && t.getResult().getIdToken() != null) {
                    exchange(identity, requestId, t.getResult().getIdToken());
                } else {
                    finish(identity, requestId, resultCode == Activity.RESULT_CANCELED ? "cancelled" : "failed");
                }
                try {
                    getParentFragmentManager().beginTransaction().remove(this).commitAllowingStateLoss();
                } catch (Throwable ignored) {}
            });
        }
    }

    private static void exchange(Object identity, String requestId, String idToken) {
        FirebaseAuth.getInstance().signInWithCredential(GoogleAuthProvider.getCredential(idToken, null))
                .addOnCompleteListener(task -> {
                    try {
                        Method method = identity.getClass().getDeclaredMethod(
                                "authenticate", String.class, Task.class, String.class);
                        method.setAccessible(true);
                        method.invoke(identity, requestId, task, "google");
                    } catch (Throwable t) {
                        finish(identity, requestId, "failed");
                    }
                });
    }

    private static void finish(Object identity, String requestId, String status) {
        try {
            Method method = identity.getClass().getDeclaredMethod("finish", String.class, String.class);
            method.setAccessible(true);
            method.invoke(identity, requestId, status);
        } catch (Throwable ignored) {}
    }

    private static String resolveWebClientId(Activity activity) {
        int id = activity.getResources().getIdentifier("default_web_client_id", "string", activity.getPackageName());
        return id == 0 ? null : activity.getString(id);
    }
}
