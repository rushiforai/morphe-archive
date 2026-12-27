package tw.maps;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.GeneralSecurityException;
import java.security.NoSuchProviderException;

import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;

/**
 * Connections of our own, with Android's own TLS and its usual checks of certificate and host name. Maps makes the
 * default of its process one that refuses to connect ("Blocked unpatched use of SSL stack") until Play services has
 * brought a newer TLS, which microG does not do.
 */
final class Https {
    /** Android's TLS by its name: without one, the first in the list is asked, where Maps has put its own. */
    private static final String ANDROID = "AndroidOpenSSL";

    private Https() {}

    /** Not connected yet. An http address is opened as it is. */
    static HttpURLConnection open(URL url) throws IOException {
        HttpURLConnection http = (HttpURLConnection) url.openConnection();
        if (http instanceof HttpsURLConnection) {
            try {
                SSLContext tls = context();
                tls.init(null, null, null);
                ((HttpsURLConnection) http).setSSLSocketFactory(tls.getSocketFactory());
            } catch (GeneralSecurityException e) {
                throw new IOException("no TLS", e);
            }
        }
        return http;
    }

    private static SSLContext context() throws GeneralSecurityException {
        try {
            return SSLContext.getInstance("TLS", ANDROID);
        } catch (NoSuchProviderException e) {
            return SSLContext.getInstance("TLS");
        }
    }
}
