package io.github.jordanwoodson.extension.shared;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.accounts.AuthenticatorException;
import android.accounts.OperationCanceledException;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.os.Bundle;
import android.widget.Toast;

import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

import io.github.jordanwoodson.extension.shared.settings.Settings;

/**
 * "Google sign-in": Google Play services only signs an app in to Google when its package name and signing
 * certificate are the ones its developer registered, which a re-signed app doesn't have. While the switch is on
 * and microG (MicroG RE) is installed, the app's sign-in requests go to microG instead. microG reads the original
 * package name and certificate from the manifest entries the patch adds. Every other request still goes to Google
 * Play services, and an app that still has its original signature (a root mount install) is left alone.
 */
@SuppressWarnings("unused")
public final class GoogleSignIn {
    static final String KEY = "google_sign_in";

    private static final String PLAY_SERVICES = "com.google.android.gms";
    private static final String MICROG = "app.revanced.android.gms";
    private static final String MICROG_ACCOUNT_TYPE = "app.revanced";
    /** The manifest entry with the SHA-1 of the app's original certificate, which microG reads too. */
    private static final String ORIGINAL_CERTIFICATE = MICROG + ".SPOOFED_PACKAGE_SIGNATURE";

    /** The two services of Play services that sign in: Credential Manager's (Twitch) and Google Sign-In's (Kick). */
    private static final List<String> SERVICES = Arrays.asList(
            PLAY_SERVICES + ".auth.api.identity.service.signin.START",
            PLAY_SERVICES + ".auth.api.signin.service.START");
    private static final String SIGN_IN_SCREEN = PLAY_SERVICES + ".auth.GOOGLE_SIGN_IN";

    /** microG may show its permission screen first, so this leaves time to answer it. */
    private static final long TOKEN_TIMEOUT_S = 120;

    static final String NEEDS_MICROG = Strings.later("Google sign-in in a patched app needs MicroG RE");

    /** Whether the app was signed again. It can't change while the app runs. */
    private static volatile Boolean resigned;

    private GoogleSignIn() {
    }

    /** The patch puts this on the app's "sign in with Google" option for Credential Manager. */
    public interface Option {
    }

    /** Injection point: microG's service for a sign-in service of Play services, or null for the app's own way. */
    public static Intent service(String action) {
        if (!SERVICES.contains(action) || !throughMicroG(false)) return null;
        return new Intent(microG(action)).setPackage(MICROG);
    }

    /** Injection point: the intent that opens Google's account screen, sent to microG's. */
    public static Intent screen(Intent stock) {
        if (!SIGN_IN_SCREEN.equals(stock.getAction()) || !throughMicroG(true)) return stock;
        return new Intent(stock).setAction(microG(SIGN_IN_SCREEN)).setPackage(MICROG);
    }

    /**
     * Injection point: whether Credential Manager has to ask through Play services' library, which reaches
     * {@link #service}, instead of through Android, which only knows the real Play services. Only for a request
     * that asks for nothing but a Google account: saved passwords and passkeys stay with Android.
     */
    public static boolean throughLibrary(List<?> options) {
        if (options.isEmpty()) return false;
        for (Object option : options) {
            if (!(option instanceof Option)) return false;
        }
        return throughMicroG(true);
    }

    /** Injection point: the access token of the account that just signed in, or null for the app's own way. */
    public static String accessToken(Context context, Account account, String scopes) throws IOException {
        if (!throughMicroG(false)) return null;
        try {
            Bundle result = AccountManager.get(context)
                    .getAuthToken(new Account(account.name, MICROG_ACCOUNT_TYPE), scopes, null,
                            Settings.resumedActivity(), null, null)
                    .getResult(TOKEN_TIMEOUT_S, TimeUnit.SECONDS);
            String token = result.getString(AccountManager.KEY_AUTHTOKEN);
            if (token != null) return token;
        } catch (OperationCanceledException | AuthenticatorException e) {
            Logger.w("Google sign-in: no access token from microG, " + e.getClass().getSimpleName());
        }
        throw new IOException("microG gave no access token");
    }

    private static String microG(String action) {
        return MICROG + action.substring(PLAY_SERVICES.length());
    }

    /** {@code asked} is a sign-in someone just started: only then a missing microG is worth a message. */
    private static boolean throughMicroG(boolean asked) {
        Context context = Settings.appContext();
        if (context == null || !Settings.isEnabled(KEY) || !resigned(context)) return false;
        boolean installed = installed(context);
        if (asked) {
            Logger.i("Google sign-in: " + (installed ? "through microG" : "microG isn't installed"));
            if (!installed) {
                Guarded.handler("Google sign-in").post(() ->
                        Toast.makeText(context, Strings.t(NEEDS_MICROG), Toast.LENGTH_LONG).show());
            }
        }
        return installed;
    }

    private static boolean installed(Context context) {
        try {
            return context.getPackageManager().getApplicationInfo(MICROG, 0).enabled;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    private static boolean resigned(Context context) {
        Boolean known = resigned;
        if (known == null) resigned = known = !hasOriginalSignature(context);
        return known;
    }

    /** True as well when it can't be told: the app's own way is the safe one. */
    @SuppressWarnings("deprecation")
    private static boolean hasOriginalSignature(Context context) {
        try {
            PackageManager packages = context.getPackageManager();
            Bundle entries = packages.getApplicationInfo(context.getPackageName(), PackageManager.GET_META_DATA).metaData;
            String original = entries == null ? null : entries.getString(ORIGINAL_CERTIFICATE);
            PackageInfo own = packages.getPackageInfo(context.getPackageName(), PackageManager.GET_SIGNATURES);
            if (original == null || own.signatures == null) return true;
            for (Signature signature : own.signatures) {
                if (original.equalsIgnoreCase(sha1(signature.toByteArray()))) return true;
            }
            return false;
        } catch (PackageManager.NameNotFoundException | NoSuchAlgorithmException e) {
            Logger.w("Google sign-in: can't read the app's signature", e);
            return true;
        }
    }

    private static String sha1(byte[] bytes) throws NoSuchAlgorithmException {
        StringBuilder hex = new StringBuilder();
        for (byte b : MessageDigest.getInstance("SHA-1").digest(bytes)) {
            hex.append(Character.forDigit(b >> 4 & 15, 16)).append(Character.forDigit(b & 15, 16));
        }
        return hex.toString();
    }
}
