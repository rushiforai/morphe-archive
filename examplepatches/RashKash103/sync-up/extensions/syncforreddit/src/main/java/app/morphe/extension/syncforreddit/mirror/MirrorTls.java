package app.morphe.extension.syncforreddit.mirror;

import androidx.annotation.Nullable;

import java.io.IOException;
import java.net.Authenticator;
import java.net.InetAddress;
import java.net.PasswordAuthentication;
import java.net.Socket;
import java.util.Locale;

import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.X509TrustManager;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.redirects.ClientCertificate;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

/**
 * Offers an instance's client certificate wherever the app reaches for one of its addresses.
 *
 * <p><b>The thing this exists for.</b> Everything this bundle fetches itself — the post, the
 * comments, an account's own page, the picture beside a mirrored thread's name — goes through
 * our own code, which offers the certificate one connection at a time. <b>Media does not.</b>
 * Sync hands Glide a client of its own and the video player opens its own connections, and
 * neither had ever been told about the certificate: against an instance behind mutual TLS the
 * handshake was refused, so a reader saw the words of every post and <b>none of the pictures</b>
 * — including the profile pictures, which is how it was reported. The captions arriving
 * perfectly is what makes it read as the instance half-working rather than as a handshake.
 *
 * <p><b>Host aware, because a certificate names whoever holds it.</b> Setting a certificate on
 * a client would offer it to every host that client talks to — Reddit, Imgur, whoever a post
 * links — and a server can ask for one precisely in order to find out who is reading. So what
 * is installed is a factory that looks at the host it is being opened for and reaches for the
 * certificate only where that host is an instance the reader has attached one to. Everything
 * else is handed the platform's own factory, unchanged.
 *
 * <p>That is also what makes it safe to install as the default for `HttpsURLConnection`: the
 * video player builds its own connections out of reach of anything else here, and a factory
 * that can only ever offer the certificate to the reader's own server gives nothing away.
 *
 * @noinspection unused
 */
public final class MirrorTls {
    private MirrorTls() {}

    /** The one factory, which answers per connection and so never needs rebuilding. */
    private static final SSLSocketFactory OURS = new PerHost();

    /**
     * Stamps an instance's password on a request the app makes for itself.
     *
     * <p>The same hole as the certificate and for the same reason: every request this bundle
     * makes carries the password already, and none of the ones Sync makes for media do. An
     * instance behind a password therefore answered 401 to every picture while the words of
     * the post arrived perfectly.
     *
     * <p>Only for the reader's own instance, and only where the request does not carry one
     * already, so nothing is ever sent to anybody else.
     */
    public static Interceptor theirPassword() {
        return chain -> {
            Request request = chain.request();
            try {
                if (request.header("Authorization") == null) {
                    String said = passwordFor(request.url().host());
                    if (said != null) {
                        return chain.proceed(request.newBuilder()
                                .header("Authorization", said)
                                .build());
                    }
                }
            } catch (Throwable ex) {
                Logger.printInfo(() -> "mirror: could not offer the password: " + ex);
            }
            return chain.proceed(request);
        };
    }

    /**
     * Answers a password challenge for an instance, for what this bundle cannot reach.
     *
     * <p>The video player opens its own connections, so a mirrored video on an instance behind
     * a password could not be played at all. An authenticator is asked which host is
     * challenging, so this can answer for the reader's own instance and stay silent for every
     * other host — including the one a 401 might be forged by.
     */
    public static void answerChallenges() {
        try {
            Authenticator.setDefault(new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    try {
                        MirrorSite site = siteAt(getRequestingHost());
                        if (site == null) {
                            return null;
                        }
                        String user = MirrorServer.user(site);
                        String password = MirrorServer.password(site);
                        if (user == null || user.isEmpty()) {
                            return null;
                        }
                        return new PasswordAuthentication(user,
                                (password == null ? "" : password).toCharArray());
                    } catch (Throwable ex) {
                        Logger.printInfo(() -> "mirror: could not answer a challenge: " + ex);
                        return null;
                    }
                }
            });
        } catch (Throwable ex) {
            Logger.printInfo(() -> "mirror: could not set the authenticator: " + ex);
        }
    }

    /** @return The whole header value for that host, or null where it is not an instance. */
    @Nullable
    private static String passwordFor(@Nullable String host) {
        MirrorSite site = siteAt(host);
        return site == null ? null : MirrorServer.authorization(site);
    }

    /** @return The site whose instance is at that host, or null where none is. */
    @Nullable
    private static MirrorSite siteAt(@Nullable String host) {
        if (host == null || host.isEmpty()) {
            return null;
        }
        String asked = host.toLowerCase(Locale.ROOT);
        for (MirrorSite site : MirrorSites.all()) {
            try {
                String instance = MirrorAddress.instance(site);
                if (instance != null && !instance.isEmpty()
                        && asked.equals(MirrorAddress.hostOf(instance).toLowerCase(Locale.ROOT))) {
                    return site;
                }
            } catch (Throwable ex) {
                Logger.printInfo(() -> "mirror: could not read an address: " + ex);
            }
        }
        return null;
    }

    /**
     * Gives a client being built the host-aware factory, where any site has a certificate.
     *
     * <p>Called for every client this bundle touches, which is the one Sync hands Glide and the
     * one its own requests go through. A client with nothing to offer is left alone rather than
     * given a factory that would only ever delegate.
     */
    public static void offerOn(OkHttpClient.Builder building) {
        try {
            X509TrustManager trusting = ClientCertificate.platformTrust();
            if (trusting == null) {
                return;
            }
            building.sslSocketFactory(OURS, trusting);
            Logger.printDebug(() -> "mirror: this client can offer an instance's certificate");
        } catch (Throwable ex) {
            Logger.printInfo(() -> "mirror: could not offer the certificate on a client: " + ex);
        }
    }

    /**
     * Makes it the default for `HttpsURLConnection`, for what this bundle cannot reach.
     *
     * <p>The video player is the case: it opens its own connections, so a mirrored video on an
     * instance behind mutual TLS failed the handshake and was drawn as <i>COULD NOT LOAD
     * VIDEO</i>, which says nothing about why.
     */
    public static void offerEverywhere() {
        try {
            HttpsURLConnection.setDefaultSSLSocketFactory(OURS);
            Logger.printDebug(() -> "mirror: the certificate is offered where we cannot reach");
        } catch (Throwable ex) {
            Logger.printInfo(() -> "mirror: could not offer the certificate by default: " + ex);
        }
    }

    /**
     * @return The context to open a connection to that host with, or null to use the ordinary
     *         one. Matched on the host alone: a certificate is per host, never per path.
     */
    @Nullable
    private static SSLContext forHost(@Nullable String host) {
        if (host == null || host.isEmpty()) {
            return null;
        }
        String asked = host.toLowerCase(Locale.ROOT);
        for (MirrorSite site : MirrorSites.all()) {
            try {
                if (!MirrorServer.asksForACertificate(site)) {
                    continue;
                }
                String instance = MirrorAddress.instance(site);
                if (instance == null || instance.isEmpty()) {
                    continue;
                }
                if (!asked.equals(MirrorAddress.hostOf(instance).toLowerCase(Locale.ROOT))) {
                    continue;
                }
                String pasted = MirrorServer.certificate(site);
                if (!ClientCertificate.looksSet(pasted)) {
                    continue;
                }
                return ClientCertificate.contextFor(
                        pasted, MirrorServer.certificatePassword(site));
            } catch (Throwable ex) {
                Logger.printInfo(() -> "mirror: could not pick a certificate: " + ex);
            }
        }
        return null;
    }

    /**
     * A factory that answers for the host it is opened for.
     *
     * <p>Every overload that carries a name is answered from that name; the two that carry only
     * an address are handed to the ordinary factory, since nothing of ours is ever reached by
     * address alone and a certificate must not be offered to a host that cannot be checked.
     */
    private static final class PerHost extends SSLSocketFactory {
        private final SSLSocketFactory plain =
                (SSLSocketFactory) SSLSocketFactory.getDefault();

        private SSLSocketFactory forName(@Nullable String host) {
            SSLContext context = forHost(host);
            return context == null ? plain : context.getSocketFactory();
        }

        @Override
        public String[] getDefaultCipherSuites() {
            return plain.getDefaultCipherSuites();
        }

        @Override
        public String[] getSupportedCipherSuites() {
            return plain.getSupportedCipherSuites();
        }

        @Override
        public Socket createSocket(Socket socket, String host, int port, boolean autoClose)
                throws IOException {
            return forName(host).createSocket(socket, host, port, autoClose);
        }

        @Override
        public Socket createSocket(String host, int port) throws IOException {
            return forName(host).createSocket(host, port);
        }

        @Override
        public Socket createSocket(String host, int port, InetAddress from, int fromPort)
                throws IOException {
            return forName(host).createSocket(host, port, from, fromPort);
        }

        @Override
        public Socket createSocket(InetAddress host, int port) throws IOException {
            return plain.createSocket(host, port);
        }

        @Override
        public Socket createSocket(InetAddress host, int port, InetAddress from, int fromPort)
                throws IOException {
            return plain.createSocket(host, port, from, fromPort);
        }
    }
}
