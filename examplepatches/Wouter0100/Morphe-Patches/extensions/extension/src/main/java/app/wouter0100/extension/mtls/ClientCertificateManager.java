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

import java.security.PrivateKey;
import java.security.cert.X509Certificate;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.KeyManager;
import javax.net.ssl.SSLContext;

/**
 * Presents a client certificate from the Android KeyChain when a server asks for one (mTLS).
 *
 * The user installs a PKCS#12 file once in Android (Settings, "VPN and app user certificate").
 * The first time a server requests a client certificate, the system certificate picker is shown.
 * The chosen alias is remembered, so later requests are answered without a prompt.
 *
 * Two network paths of the app are covered:
 * - The Capacitor WebView, through {@link #onReceivedClientCertRequest(WebView, ClientCertRequest)}.
 * - Native HttpsURLConnection calls (home screen widgets), through a default SSLSocketFactory
 *   that is installed by {@link #initialize(Context)} when the app process starts.
 */
@SuppressWarnings("unused")
public final class ClientCertificateManager {
    static final String TAG = "DonetickMtls";

    private static final String PREFERENCES = "mtls_client_certificate";
    private static final String KEY_ALIAS = "client_certificate_alias";

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static volatile Context applicationContext;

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
            sslContext.init(new KeyManager[]{new KeyChainKeyManager(applicationContext)}, null, null);
            HttpsURLConnection.setDefaultSSLSocketFactory(sslContext.getSocketFactory());
            Log.i(TAG, "Client certificate support initialized");
        } catch (Exception e) {
            Log.e(TAG, "Could not install client certificate socket factory", e);
        }
    }

    /**
     * Called from the patched Capacitor BridgeWebViewClient. Runs on the main thread.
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
