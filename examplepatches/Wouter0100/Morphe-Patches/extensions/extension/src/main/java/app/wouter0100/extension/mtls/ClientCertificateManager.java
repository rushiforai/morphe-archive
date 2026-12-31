package app.wouter0100.extension.mtls;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.security.KeyChain;
import android.util.Log;
import android.webkit.ClientCertRequest;
import android.webkit.WebView;

import java.security.GeneralSecurityException;
import java.security.PrivateKey;
import java.security.cert.X509Certificate;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.KeyManager;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

/**
 * Presents a client certificate from the Android KeyChain when a server asks for one (mTLS).
 *
 * The user installs a PKCS#12 file once in Android (Settings, "VPN and app user certificate").
 * The first time a server requests a client certificate, the system certificate picker is shown.
 * The chosen alias is remembered, so later requests are answered without a prompt.
 *
 * Network paths that patches can route through this class:
 * - A WebView, through {@link #onReceivedClientCertRequest(WebView, ClientCertRequest)}.
 * - Native HttpsURLConnection calls, through a default SSLSocketFactory
 *   that is installed by {@link #initialize(Context)} when the app process starts.
 * - OkHttp, through {@link #createSslSocketFactory(X509TrustManager)}, which replaces
 *   OkHttp's Platform.newSslSocketFactory.
 *
 * Apps without a WebView certificate request (such as OkHttp-only apps) call
 * {@link #promptIfNeeded(Activity)} from their main activity to let the user pick a certificate.
 */
@SuppressWarnings("unused")
public final class ClientCertificateManager {
    static final String TAG = "MtlsClientCertificate";

    private static final String PREFERENCES = "mtls_client_certificate";
    private static final String KEY_ALIAS = "client_certificate_alias";

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static volatile Context applicationContext;
    private static volatile boolean prompting;

    private ClientCertificateManager() {
    }

    /**
     * Installs a default SSLSocketFactory for HttpsURLConnection that offers the chosen
     * client certificate. Safe to call more than once.
     */
    public static synchronized void initialize(Context context) {
        if (applicationContext != null || context == null) return;
        Context appContext = context.getApplicationContext();
        applicationContext = appContext != null ? appContext : context;

        try {
            SSLContext sslContext = SSLContext.getInstance("TLS");
            // Null trust managers keep the platform default, which honors the network security config.
            sslContext.init(new KeyManager[]{new KeyChainKeyManager()}, null, null);
            HttpsURLConnection.setDefaultSSLSocketFactory(sslContext.getSocketFactory());
            Log.i(TAG, "Client certificate support initialized");
        } catch (Exception e) {
            Log.e(TAG, "Could not install client certificate socket factory", e);
        }
    }

    static Context getContext() {
        return applicationContext;
    }

    /**
     * Replacement for OkHttp's Platform.newSslSocketFactory(X509TrustManager): the same
     * TLS context, but with a key manager that offers the chosen client certificate.
     */
    public static SSLSocketFactory createSslSocketFactory(X509TrustManager trustManager) {
        try {
            SSLContext sslContext = SSLContext.getInstance("TLS");
            sslContext.init(
                    new KeyManager[]{new KeyChainKeyManager()},
                    new TrustManager[]{trustManager},
                    null
            );
            return sslContext.getSocketFactory();
        } catch (GeneralSecurityException e) {
            throw new AssertionError("No System TLS: " + e, e);
        }
    }

    /**
     * Called from the main activity of apps whose network code never asks for a certificate
     * interactively. Shows the certificate picker if no certificate was chosen yet, or if the
     * chosen certificate is no longer available.
     */
    public static void promptIfNeeded(Activity activity) {
        initialize(activity);
        Context context = activity.getApplicationContext();
        String alias = getAlias(context);
        if (alias == null) {
            prompt(activity);
            return;
        }

        // KeyChain calls block, so check the saved certificate off the main thread.
        EXECUTOR.execute(() -> {
            if (isAvailable(context, alias)) return;
            Log.w(TAG, "Client certificate '" + alias + "' is no longer available");
            setAlias(context, null);
            MAIN.post(() -> {
                if (!activity.isFinishing() && !activity.isDestroyed()) prompt(activity);
            });
        });
    }

    private static void prompt(Activity activity) {
        // The activity can be recreated (for example on rotation) while the picker is open.
        if (prompting) return;
        prompting = true;

        Context context = activity.getApplicationContext();
        KeyChain.choosePrivateKeyAlias(
                activity,
                alias -> {
                    prompting = false;
                    if (alias == null) {
                        Log.i(TAG, "No client certificate chosen");
                        return;
                    }
                    setAlias(context, alias);
                    Log.i(TAG, "Client certificate '" + alias + "' chosen");
                },
                null,
                null,
                null,
                -1,
                null
        );
    }

    private static boolean isAvailable(Context context, String alias) {
        try {
            X509Certificate[] chain = KeyChain.getCertificateChain(context, alias);
            return chain != null && chain.length > 0 && KeyChain.getPrivateKey(context, alias) != null;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Called from a patched WebViewClient. Runs on the main thread.
     */
    public static void onReceivedClientCertRequest(WebView view, ClientCertRequest request) {
        Context context = view.getContext();
        initialize(context);

        String alias = getAlias(context);
        if (alias != null) {
            proceedWithAlias(context, request, alias, true);
        } else {
            promptForAlias(context, request);
        }
    }

    static String getAlias(Context context) {
        return preferences(context).getString(KEY_ALIAS, null);
    }

    private static void setAlias(Context context, String alias) {
        SharedPreferences.Editor editor = preferences(context).edit();
        if (alias == null) {
            editor.remove(KEY_ALIAS);
        } else {
            editor.putString(KEY_ALIAS, alias);
        }
        editor.apply();
    }

    private static SharedPreferences preferences(Context context) {
        Context appContext = context.getApplicationContext();
        return (appContext != null ? appContext : context)
                .getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }

    private static void promptForAlias(Context context, ClientCertRequest request) {
        Activity activity = findActivity(context);
        if (activity == null) {
            Log.w(TAG, "No activity to show the certificate picker, cancelling request");
            request.cancel();
            return;
        }

        KeyChain.choosePrivateKeyAlias(
                activity,
                alias -> {
                    if (alias == null) {
                        Log.i(TAG, "No client certificate chosen for " + request.getHost());
                        request.cancel();
                        return;
                    }
                    setAlias(context, alias);
                    proceedWithAlias(context, request, alias, false);
                },
                request.getKeyTypes(),
                request.getPrincipals(),
                request.getHost(),
                request.getPort(),
                null
        );
    }

    /**
     * KeyChain calls block and must not run on the main thread.
     */
    private static void proceedWithAlias(Context context, ClientCertRequest request,
                                         String alias, boolean promptOnFailure) {
        EXECUTOR.execute(() -> {
            try {
                PrivateKey privateKey = KeyChain.getPrivateKey(context, alias);
                X509Certificate[] chain = KeyChain.getCertificateChain(context, alias);
                if (privateKey != null && chain != null && chain.length > 0) {
                    request.proceed(privateKey, chain);
                    return;
                }
                Log.w(TAG, "Client certificate '" + alias + "' is no longer available");
            } catch (Exception e) {
                Log.w(TAG, "Could not load client certificate '" + alias + "'", e);
            }

            // The certificate was removed or access was revoked: forget it and ask again.
            setAlias(context, null);
            if (promptOnFailure) {
                MAIN.post(() -> promptForAlias(context, request));
            } else {
                request.cancel();
            }
        });
    }

    private static Activity findActivity(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }
}
