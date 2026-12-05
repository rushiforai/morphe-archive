// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.extension.syncforreddit.websitepreviews;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import app.edbfi.behaviour.web.previews.Refused;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.ProxySelector;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;
import javax.net.SocketFactory;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLSocketFactory;
import okhttp3.Address;
import okhttp3.Authenticator;
import okhttp3.Call;
import okhttp3.CertificatePinner;
import okhttp3.Connection;
import okhttp3.ConnectionSpec;
import okhttp3.Dns;
import okhttp3.Handshake;
import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import okhttp3.Route;
import okio.BufferedSource;
import org.junit.Test;

/**
 * {@link WebsitePreviews.Guard} as OkHttp calls a network interceptor: once connected to a route, before the request
 * is sent, and with the response before OkHttp follows a redirect.
 */
public final class GuardTest {
    private static final String PAGE = "https://example.org/post";
    private static final InetAddress PUBLIC = address("93.184.216.34");

    private static InetAddress address(String literal) {
        try {
            return InetAddress.getByName(literal);
        } catch (IOException error) {
            throw new AssertionError(error);
        }
    }

    private static Request request(String url, boolean previewing) {
        Request.Builder request = new Request.Builder().url(url);
        if (previewing) request.tag(WebsitePreviews.Guard.class, WebsitePreviews.Guard.ON);
        return request.build();
    }

    private static Route route(Proxy proxy, InetAddress to) {
        SSLSocketFactory tls = HttpsURLConnection.getDefaultSSLSocketFactory();
        Address address = new Address("example.org", 443, Dns.SYSTEM, SocketFactory.getDefault(), tls,
                HttpsURLConnection.getDefaultHostnameVerifier(), CertificatePinner.DEFAULT, Authenticator.NONE, proxy,
                List.of(Protocol.HTTP_1_1), List.of(ConnectionSpec.MODERN_TLS), ProxySelector.getDefault());
        return new Route(address, proxy, new InetSocketAddress(to, 443));
    }

    private static Route direct(InetAddress to) {
        return route(Proxy.NO_PROXY, to);
    }

    /** A body that notes it was closed: Guard must close a redirect it refuses. */
    private static final class Body extends ResponseBody {
        private final ResponseBody body = ResponseBody.create("", MediaType.get("text/html"));
        boolean closed;

        @Override
        public MediaType contentType() {
            return body.contentType();
        }

        @Override
        public long contentLength() {
            return body.contentLength();
        }

        @Override
        public BufferedSource source() {
            return body.source();
        }

        @Override
        public void close() {
            closed = true;
            body.close();
        }
    }

    /** The chain past the network interceptors: a connection on {@code route}, then a server that answers. */
    private static final class Chain implements Interceptor.Chain {
        private final Request request;
        private final Route route;
        private final int code;
        private final String location;
        final List<Request> sent = new ArrayList<>();
        final Body body = new Body();

        Chain(Request request, Route route, int code, String location) {
            this.request = request;
            this.route = route;
            this.code = code;
            this.location = location;
        }

        @Override
        public Request request() {
            return request;
        }

        @Override
        public Response proceed(Request request) {
            sent.add(request);
            Response.Builder response = new Response.Builder().request(request).protocol(Protocol.HTTP_1_1).code(code)
                    .message("").body(body);
            if (location != null) response.header("Location", location);
            return response.build();
        }

        @Override
        public Connection connection() {
            if (route == null) return null;
            return new Connection() {
                @Override
                public Route route() {
                    return route;
                }

                @Override
                public Socket socket() {
                    throw new UnsupportedOperationException();
                }

                @Override
                public Handshake handshake() {
                    return null;
                }

                @Override
                public Protocol protocol() {
                    return Protocol.HTTP_1_1;
                }
            };
        }

        @Override
        public Call call() {
            throw new UnsupportedOperationException();
        }

        @Override
        public int connectTimeoutMillis() {
            return 0;
        }

        @Override
        public Interceptor.Chain withConnectTimeout(int timeout, TimeUnit unit) {
            return this;
        }

        @Override
        public int readTimeoutMillis() {
            return 0;
        }

        @Override
        public Interceptor.Chain withReadTimeout(int timeout, TimeUnit unit) {
            return this;
        }

        @Override
        public int writeTimeoutMillis() {
            return 0;
        }

        @Override
        public Interceptor.Chain withWriteTimeout(int timeout, TimeUnit unit) {
            return this;
        }
    }

    private static IOException refused(Chain chain) {
        try {
            new WebsitePreviews.Guard().intercept(chain);
        } catch (IOException expected) {
            return expected;
        }
        fail("Expected Guard to refuse " + chain.request().url());
        return null;
    }

    @Test
    public void leavesOtherRequestsAlone() throws IOException {
        // Not a website preview: http, no connection and a private address all pass, as Sync's own requests do.
        Chain chain = new Chain(request("http://10.0.0.1/", false), null, 200, null);
        try (Response response = new WebsitePreviews.Guard().intercept(chain)) {
            assertEquals(200, response.code());
        }
        assertEquals(1, chain.sent.size());
    }

    @Test
    public void refusesHttp() {
        Chain chain = new Chain(request("http://example.org/post", true), direct(PUBLIC), 200, null);
        assertSame(WebsitePreviews.Answer.class, refused(chain).getClass());
        assertTrue(chain.sent.isEmpty());
    }

    @Test
    public void refusesBeforeSendingWithoutADirectConnection() {
        Chain unconnected = new Chain(request(PAGE, true), null, 200, null);
        assertSame(WebsitePreviews.Answer.class, refused(unconnected).getClass());
        assertTrue(unconnected.sent.isEmpty());
        for (Proxy.Type type : List.of(Proxy.Type.HTTP, Proxy.Type.SOCKS)) {
            Proxy proxy = new Proxy(type, InetSocketAddress.createUnresolved("proxy.example.net", 8080));
            Chain proxied = new Chain(request(PAGE, true), route(proxy, PUBLIC), 200, null);
            assertSame(WebsitePreviews.Answer.class, refused(proxied).getClass());
            assertTrue(proxied.sent.isEmpty());
        }
    }

    @Test
    public void refusesBeforeSendingToAPrivateAddress() {
        for (String literal : List.of("10.0.0.1", "::1")) {
            Chain chain = new Chain(request(PAGE, true), direct(address(literal)), 200, null);
            assertSame(literal, WebsitePreviews.Answer.class, refused(chain).getClass());
            assertTrue(literal, chain.sent.isEmpty());
        }
    }

    @Test
    public void refusesRedirectsItMayNotFollow() {
        // ftp:// doesn't resolve against the page; //10.0.0.1/ resolves to a private host.
        List<String> locations = List.of("http://example.net/", "https://10.0.0.1/", "https://[::1]/image",
                "https://printer.local/", "ftp://example.net/", "//10.0.0.1/secret");
        List<Class<?>> types = List.of(WebsitePreviews.Answer.class, Refused.class, Refused.class, Refused.class,
                WebsitePreviews.Answer.class, Refused.class);
        for (int i = 0; i < locations.size(); i++) {
            String location = locations.get(i);
            Chain chain = new Chain(request(PAGE, true), direct(PUBLIC), 302, location);
            assertSame(location, types.get(i), refused(chain).getClass());
            assertEquals(location, 1, chain.sent.size());
            assertTrue(location, chain.body.closed);
        }
    }

    /** Runs {@code check} with {@code selector} as the default ProxySelector, then puts the old one back. */
    private static void withSelector(ProxySelector selector, Check check) throws IOException {
        ProxySelector old = ProxySelector.getDefault();
        ProxySelector.setDefault(selector);
        try {
            check.run();
        } finally {
            ProxySelector.setDefault(old);
        }
    }

    private interface Check {
        void run() throws IOException;
    }

    private static ProxySelector selector(Proxy proxy) {
        return new ProxySelector() {
            @Override
            public List<Proxy> select(java.net.URI uri) {
                return Collections.singletonList(proxy);
            }

            @Override
            public void connectFailed(java.net.URI uri, java.net.SocketAddress address, IOException error) {
            }
        };
    }

    @Test
    public void refusesARedirectBehindAProxy() throws IOException {
        Proxy proxy = new Proxy(Proxy.Type.HTTP, InetSocketAddress.createUnresolved("proxy.example.net", 8080));
        withSelector(selector(proxy), () -> {
            Chain chain = new Chain(request(PAGE, true), direct(PUBLIC), 302, "https://images.example.net/cover");
            assertSame(WebsitePreviews.Answer.class, refused(chain).getClass());
            assertEquals(1, chain.sent.size());
            assertTrue(chain.body.closed);
        });
    }

    @Test
    public void passesARedirectToAPublicHttpsHost() throws IOException {
        withSelector(selector(Proxy.NO_PROXY), () -> {
            for (String location : List.of("https://images.example.net/cover", "/next")) {
                Chain chain = new Chain(request(PAGE, true), direct(PUBLIC), 302, location);
                try (Response response = new WebsitePreviews.Guard().intercept(chain)) {
                    assertEquals(location, 302, response.code());
                    assertFalse(location, chain.body.closed);
                }
                assertEquals(location, Collections.singletonList(chain.request()), chain.sent);
            }
        });
    }
}
