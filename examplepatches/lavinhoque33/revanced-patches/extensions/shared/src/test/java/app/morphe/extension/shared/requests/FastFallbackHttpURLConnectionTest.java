/*
 * Copyright 2026 lavin33.
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.shared.requests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.ConnectException;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ProtocolException;
import java.net.Proxy;
import java.net.Socket;
import java.net.SocketAddress;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import javax.net.SocketFactory;

import app.morphe.extension.youtube.patches.utils.requests.PlaylistTransport;
import app.morphe.extension.youtube.testing.RecordingHttpServer;
import app.morphe.extension.youtube.testing.RecordingHttpServer.Reply;
import app.morphe.extension.youtube.testing.RecordingHttpServer.Request;

import rvx.http.okhttp3.Cookie;
import rvx.http.okhttp3.HttpUrl;
import rvx.http.okhttp3.OkHttpClient;

public class FastFallbackHttpURLConnectionTest {
    private RecordingHttpServer server;
    private InetAddress ipv4;

    @Before
    public void setUp() throws IOException {
        ipv4 = InetAddress.getByAddress(new byte[]{127, 0, 0, 1});
    }

    @After
    public void stopListening() {
        if (server != null) server.stop();
    }

    @Test(timeout = 7000)
    public void stalledIpv6DoesNotDelayIpv4OrReplayPost() throws Exception {
        server = new RecordingHttpServer(ipv4, request -> reply(201, "saved"));
        var sockets = new StalledIpv6SocketFactory(ipv4);
        byte[] ipv6Loopback = new byte[16];
        ipv6Loopback[15] = 1;
        InetAddress ipv6 = InetAddress.getByAddress(ipv6Loopback);
        OkHttpClient client = clientBuilder().dns(host -> List.of(ipv6, ipv4)).socketFactory(sockets).build();

        HttpURLConnection connection = open("/write", client);
        try {
            writePost(connection, "one write");
            assertEquals(201, connection.getResponseCode());
            assertEquals("saved", new String(connection.getInputStream().readAllBytes(), StandardCharsets.UTF_8));
            List<Request> received = server.requests();
            assertEquals(1, received.size());
            assertEquals("POST", received.get(0).method);
            assertEquals("/write", received.get(0).path);
            assertEquals("one write", received.get(0).body);
            assertTrue("IPv4 must connect before the IPv6 attempt finishes", sockets.overlapped.get());
            assertTrue("The losing socket must be closed", sockets.ipv6Closed.await(1, TimeUnit.SECONDS));
        } finally {
            connection.disconnect();
        }
    }

    @Test
    public void postWithoutOutputFlagSendsFixedLengthBody() throws Exception {
        server = new RecordingHttpServer(ipv4, request -> reply(201, "saved"));

        HttpURLConnection connection = open("/visitor_id", clientBuilder().build());
        try {
            String json = "{\"context\":{}}";
            byte[] body = json.getBytes(StandardCharsets.UTF_8);
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setFixedLengthStreamingMode(body.length);
            connection.getOutputStream().write(body);

            assertEquals(201, connection.getResponseCode());
            List<Request> received = server.requests();
            assertEquals(1, received.size());
            assertEquals("POST", received.get(0).method);
            assertEquals(json, received.get(0).body);
        } finally {
            connection.disconnect();
        }
    }

    @Test
    public void publicRangeRedirectPreservesRangeAndFinalUrl() throws Exception {
        server = new RecordingHttpServer(ipv4, request -> switch (request.path) {
            case "/redirect" -> reply(302, "").header("Location", "http://alternate.test:" + port() + "/result");
            case "/result" -> reply(206, "response").header("Content-Range", "bytes 3-10/20");
            default -> reply(404, "");
        });

        HttpURLConnection connection = open("/redirect", clientBuilder().build());
        try {
            connection.setRequestProperty("Range", "bytes=3-10");
            assertEquals(206, connection.getResponseCode());
            assertEquals("alternate.test", connection.getURL().getHost());
            assertEquals("bytes 3-10/20", connection.getHeaderField("content-range"));
            assertEquals("response", new String(connection.getInputStream().readAllBytes(), StandardCharsets.UTF_8));
            List<Request> received = server.requests();
            assertEquals(2, received.size());
            assertEquals("bytes=3-10", received.get(1).headers.get("range"));
        } finally {
            connection.disconnect();
        }
    }

    @Test
    public void disablingRedirectsLeavesTheRedirectResponseUntouched() throws Exception {
        server = new RecordingHttpServer(ipv4, request -> "/redirect".equals(request.path)
                ? reply(302, "").header("Location", "/missing") : reply(404, ""));

        HttpURLConnection connection = open("/redirect", clientBuilder().build());
        try {
            connection.setInstanceFollowRedirects(false);
            assertEquals(302, connection.getResponseCode());
            assertEquals("/missing", connection.getHeaderField("Location"));
        } finally {
            connection.disconnect();
        }
    }

    @Test
    public void playlistRevokedDuringDnsCannotSendCaptionsOrAccountHeaders() throws Exception {
        server = new RecordingHttpServer(ipv4, request -> reply(200, "{\"ok\":true}"));
        for (boolean revoke : new boolean[] {true, false}) {
            for (boolean signed : new boolean[] {false, true}) {
                AtomicBoolean revoked = new AtomicBoolean();
                var client = clientBuilder().dns(host -> {
                    revoked.set(revoke);
                    return List.of(ipv4);
                }).build();
                var transport = new PlaylistTransport(new Object(), () -> {}, () -> {
                    if (revoked.get()) throw new CancellationException();
                });
                HttpURLConnection connection = open(signed ? "/browse" : "/captions", client);
                byte[] body = signed ? "{}".getBytes(StandardCharsets.UTF_8) : null;
                if (signed) {
                    connection.setRequestMethod("POST");
                    connection.setDoOutput(true);
                    connection.setRequestProperty("Authorization", "Bearer local-test");
                }
                if (revoke) {
                    assertThrows(CancellationException.class, () -> transport.json(connection, body));
                    assertTrue(server.requests().isEmpty());
                } else {
                    assertTrue(transport.json(connection, body).getBoolean("ok"));
                }
            }
        }
        List<Request> received = server.requests();
        assertEquals(2, received.size());
        assertEquals("GET", received.get(0).method);
        assertEquals("/captions", received.get(0).path);
        assertNull(received.get(0).headers.get("authorization"));
        assertEquals("POST", received.get(1).method);
        assertEquals("/browse", received.get(1).path);
        assertEquals("Bearer local-test", received.get(1).headers.get("authorization"));
        assertEquals("{}", received.get(1).body);
    }

    @Test
    public void redirectCannotReplayAWriteOrForwardAnAuthorizationHeader() throws Exception {
        server = new RecordingHttpServer(ipv4, request -> switch (request.path) {
            case "/write" -> reply(307, "").header("Location", "/unexpected");
            case "/private" -> reply(302, "").header("Location", "http://alternate.test:" + port() + "/unexpected");
            default -> reply(200, "unexpected");
        });

        OkHttpClient client = clientBuilder().build();
        HttpURLConnection write = open("/write", client);
        HttpURLConnection authenticated = open("/private", client);
        try {
            writePost(write, "side effect");
            assertThrows(ProtocolException.class, write::getResponseCode);
            authenticated.setRequestProperty("Authorization", "Bearer private");
            assertThrows(ProtocolException.class, authenticated::getResponseCode);
            List<Request> received = server.requests();
            assertEquals(2, received.size());
            assertEquals("/write", received.get(0).path);
            assertEquals("/private", received.get(1).path);
        } finally {
            write.disconnect();
            authenticated.disconnect();
        }
    }

    @Test
    public void retryAfterZeroDoesNotResubmitPostAndErrorBodyRemainsReadable() throws Exception {
        server = new RecordingHttpServer(ipv4, request -> reply(503, "retry manually").header("Retry-After", "0"));

        HttpURLConnection connection = open("/busy", clientBuilder().build());
        try {
            writePost(connection, "once");
            assertEquals(503, connection.getResponseCode());
            assertThrows(IOException.class, connection::getInputStream);
            byte[] error = connection.getErrorStream().readAllBytes();
            assertEquals("retry manually", new String(error, StandardCharsets.UTF_8));
            List<Request> received = server.requests();
            assertEquals(1, received.size());
            assertEquals("POST", received.get(0).method);
            assertEquals("once", received.get(0).body);
        } finally {
            connection.disconnect();
        }
    }

    @Test
    public void incompleteFixedLengthBodyIsNotSent() throws Exception {
        server = new RecordingHttpServer(ipv4, request -> reply(200, "unexpected"));

        HttpURLConnection connection = open("/write", clientBuilder().build());
        try {
            connection.setDoOutput(true);
            connection.setFixedLengthStreamingMode(2);
            try (var stream = connection.getOutputStream()) {
                stream.write('a');
            }
            assertThrows(ProtocolException.class, connection::getResponseCode);
            assertTrue(server.requests().isEmpty());
        } finally {
            connection.disconnect();
        }
    }

    @Test
    public void httpProxyReceivesTheAbsoluteUrlWithoutOriginDns() throws Exception {
        server = new RecordingHttpServer(ipv4, request -> reply(200, "proxied"));
        Proxy proxy = new Proxy(Proxy.Type.HTTP, new InetSocketAddress(ipv4, port()));
        OkHttpClient client = clientBuilder().proxy(proxy).dns(host -> {
            throw new AssertionError("Unexpected DNS lookup of " + host);
        }).build();

        HttpURLConnection connection = open("/via-proxy", client);
        try {
            assertEquals(200, connection.getResponseCode());
            List<Request> received = server.requests();
            assertEquals(1, received.size());
            assertEquals("http://example.test:" + port() + "/via-proxy", received.get(0).path);
            assertTrue(connection.usingProxy());
        } finally {
            connection.disconnect();
        }
    }

    @Test
    public void disconnectBeforeFirstIoNeverSendsARequest() throws Exception {
        server = new RecordingHttpServer(ipv4, request -> reply(200, "unexpected"));

        HttpURLConnection connection = open("/cancelled", clientBuilder().build());
        connection.disconnect();

        assertThrows(IOException.class, connection::getResponseCode);
        assertTrue(server.requests().isEmpty());
    }

    @Test(timeout = 6000)
    public void disconnectInterruptsWaitingForResponseHeaders() throws Exception {
        CountDownLatch requestArrived = new CountDownLatch(1);
        CountDownLatch releaseResponse = new CountDownLatch(1);
        server = new RecordingHttpServer(ipv4, request -> {
            requestArrived.countDown();
            try {
                releaseResponse.await();
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
            return reply(200, "too late");
        });

        HttpURLConnection connection = open("/stalled", clientBuilder().build());
        connection.setReadTimeout(30_000);
        ExecutorService worker = Executors.newSingleThreadExecutor();
        try {
            Future<Integer> transfer = worker.submit(connection::getResponseCode);
            assertTrue(requestArrived.await(2, TimeUnit.SECONDS));
            connection.disconnect();

            ExecutionException failure = assertThrows(ExecutionException.class,
                    () -> transfer.get(2, TimeUnit.SECONDS));
            assertTrue(failure.getCause() instanceof IOException);
        } finally {
            releaseResponse.countDown();
            connection.disconnect();
            worker.shutdownNow();
        }
    }

    @Test(timeout = 7000)
    public void disconnectFromAnotherThreadEndsAReadWithoutDrainingTheBody() throws Exception {
        server = new RecordingHttpServer(ipv4, request -> reply(200, "x".repeat(16_384)));
        AtomicBoolean readingBody = new AtomicBoolean();
        CountDownLatch readingSocket = new CountDownLatch(1);
        CountDownLatch resumeRead = new CountDownLatch(1);
        SocketFactory sockets = new UnconnectedSocketFactory() {
            @Override
            public Socket createSocket() {
                return new Socket() {
                    @Override
                    public InputStream getInputStream() throws IOException {
                        return new FilterInputStream(super.getInputStream()) {
                            @Override
                            public int read(byte[] bytes, int offset, int length) throws IOException {
                                if (readingBody.get()) {
                                    // Okio's timed read is active until this underlying read returns.
                                    readingSocket.countDown();
                                    try {
                                        if (!resumeRead.await(5, TimeUnit.SECONDS)) {
                                            throw new AssertionError("Disconnect did not finish");
                                        }
                                    } catch (InterruptedException ex) {
                                        Thread.currentThread().interrupt();
                                        throw new IOException(ex);
                                    }
                                }
                                return super.read(bytes, offset, length);
                            }
                        };
                    }
                };
            }
        };

        HttpURLConnection connection = open("/body", clientBuilder().socketFactory(sockets).build());
        connection.setReadTimeout(30_000);
        ExecutorService worker = Executors.newSingleThreadExecutor();
        try {
            Future<byte[]> transfer = worker.submit(() -> {
                try (InputStream body = connection.getInputStream()) {
                    readingBody.set(true);
                    return body.readAllBytes();
                } finally {
                    connection.disconnect();
                }
            });
            assertTrue("Reader must reach the socket", readingSocket.await(2, TimeUnit.SECONDS));
            connection.disconnect();
            resumeRead.countDown();

            ExecutionException failure = assertThrows(ExecutionException.class,
                    () -> transfer.get(2, TimeUnit.SECONDS));
            assertTrue(String.valueOf(failure.getCause()), failure.getCause() instanceof IOException);
        } finally {
            resumeRead.countDown();
            connection.disconnect();
            worker.shutdownNow();
        }
    }

    @Test
    public void relocatedCookieParserStillEnforcesPublicSuffixRestrictions() {
        HttpUrl url = HttpUrl.get("https://www.example.co.uk/");
        assertNull(Cookie.parse(url, "session=no; Domain=co.uk"));
        assertNotNull(Cookie.parse(url, "session=yes; Domain=example.co.uk"));
    }

    private int port() {
        return server.port();
    }

    private OkHttpClient.Builder clientBuilder() {
        return FastFallbackHttpURLConnection.newClientBuilder().proxy(Proxy.NO_PROXY).dns(host -> List.of(ipv4));
    }

    private HttpURLConnection open(String path, OkHttpClient client) throws IOException {
        var connection = new FastFallbackHttpURLConnection(new URL("http://example.test:" + port() + path), client);
        connection.setConnectTimeout(2000);
        connection.setReadTimeout(2000);
        return connection;
    }

    private static void writePost(HttpURLConnection connection, String text) throws IOException {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        connection.setRequestMethod("POST");
        connection.setDoOutput(true);
        connection.setFixedLengthStreamingMode(bytes.length);
        try (var stream = connection.getOutputStream()) {
            stream.write(bytes);
        }
    }

    private static Reply reply(int status, String body) {
        return new Reply(status, "text/plain", body);
    }

    private static final class StalledIpv6SocketFactory extends UnconnectedSocketFactory {
        final CountDownLatch ipv6Started = new CountDownLatch(1);
        final CountDownLatch ipv6Closed = new CountDownLatch(1);
        final AtomicBoolean overlapped = new AtomicBoolean();
        final InetAddress ipv4;

        StalledIpv6SocketFactory(InetAddress ipv4) {
            this.ipv4 = ipv4;
        }

        @Override
        public Socket createSocket() {
            return new Socket() {
                private volatile boolean stalled;

                @Override
                public void connect(SocketAddress endpoint, int timeout) throws IOException {
                    if (ipv4.equals(((InetSocketAddress) endpoint).getAddress())) {
                        overlapped.set(await(ipv6Started, 1) && ipv6Closed.getCount() != 0);
                        super.connect(endpoint, timeout);
                        return;
                    }
                    stalled = true;
                    ipv6Started.countDown();
                    await(ipv6Closed, 4);
                    throw new ConnectException("Simulated unreachable IPv6 route");
                }

                @Override
                public void close() throws IOException {
                    if (stalled) ipv6Closed.countDown();
                    super.close();
                }
            };
        }

        private static boolean await(CountDownLatch signal, int seconds) throws IOException {
            try {
                return signal.await(seconds, TimeUnit.SECONDS);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                throw new IOException(ex);
            }
        }
    }

    private abstract static class UnconnectedSocketFactory extends SocketFactory {
        @Override
        public Socket createSocket(String host, int port) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Socket createSocket(String host, int port, InetAddress bind, int bindPort) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Socket createSocket(InetAddress host, int port) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Socket createSocket(InetAddress host, int port, InetAddress bind, int bindPort) {
            throw new UnsupportedOperationException();
        }
    }
}
