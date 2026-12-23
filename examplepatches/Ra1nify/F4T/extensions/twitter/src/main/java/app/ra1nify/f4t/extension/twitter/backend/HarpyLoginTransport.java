package app.ra1nify.f4t.extension.twitter.backend;

import org.json.JSONObject;

/**
 * Host-free facade for the logged-out OCF login transport. The stock layer installs
 * the implementation; UI code never imports or reflects host/OkHttp classes directly.
 */
public final class HarpyLoginTransport {

    public static final class HttpResult {
        public final int code;
        public final boolean ok;
        public final JSONObject json;
        public final String error;
        public final String att;

        public HttpResult(int code, boolean ok, JSONObject json, String error, String att) {
            this.code = code;
            this.ok = ok;
            this.json = json;
            this.error = error;
            this.att = att;
        }
    }

    public interface Impl {
        Object resolveCallFactory();

        boolean seedHostGuestToken(Object callFactory, String guestToken);

        boolean clearHostGuestToken(Object callFactory);

        void runBackground(Runnable task);

        HttpResult postLoginJson(Object callFactory, String url, String jsonBody,
                                 String att, String guestToken);

        HttpResult activateGuest(Object callFactory, String url);

        /** Returns a host device-attestation token, triggering host generation when needed. */
        String acquireHostAttestationToken(Object callFactory);

        /** Ensures the logged-out host transport has an OAuth2 Bearer grant. */
        boolean ensureOAuth2BearerGrant(Object callFactory);

        /** Best-effort trigger for logged-out hardware attestation before login starts. */
        void primeHardwareAttestation(Object callFactory);
    }

    private static volatile Impl impl;

    private HarpyLoginTransport() {
    }

    public static void install(Impl implementation) {
        if (implementation != null) impl = implementation;
    }

    public static boolean isReady() {
        return impl != null;
    }

    private static Impl getImpl() {
        return impl;
    }

    public static Object resolveCallFactory() {
        Impl current = getImpl();
        return current == null ? null : current.resolveCallFactory();
    }

    public static boolean seedHostGuestToken(Object callFactory, String guestToken) {
        Impl current = getImpl();
        return current != null && current.seedHostGuestToken(callFactory, guestToken);
    }

    public static boolean clearHostGuestToken(Object callFactory) {
        Impl current = getImpl();
        return current != null && current.clearHostGuestToken(callFactory);
    }

    public static void runBackground(Runnable task) {
        Impl current = getImpl();
        if (current == null) {
            if (task != null) task.run();
            return;
        }
        current.runBackground(task);
    }

    public static HttpResult postLoginJson(Object callFactory, String url, String jsonBody,
                                           String att, String guestToken) {
        Impl current = getImpl();
        if (current == null) {
            return new HttpResult(0, false, null, "login transport unavailable", null);
        }
        return current.postLoginJson(callFactory, url, jsonBody, att, guestToken);
    }

    public static HttpResult activateGuest(Object callFactory, String url) {
        Impl current = getImpl();
        if (current == null) {
            return new HttpResult(0, false, null, "login transport unavailable", null);
        }
        return current.activateGuest(callFactory, url);
    }

    public static String acquireHostAttestationToken(Object callFactory) {
        Impl current = getImpl();
        if (current == null) return null;
        try {
            return current.acquireHostAttestationToken(callFactory);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static boolean ensureOAuth2BearerGrant(Object callFactory) {
        Impl current = getImpl();
        if (current == null) return false;
        try {
            return current.ensureOAuth2BearerGrant(callFactory);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void primeHardwareAttestation(Object callFactory) {
        Impl current = getImpl();
        if (current == null) return;
        try {
            current.primeHardwareAttestation(callFactory);
        } catch (Throwable ignored) {
        }
    }
}
