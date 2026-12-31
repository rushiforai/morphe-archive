package io.github.sabopura.violatv.playback;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public class CloudAsrTest {
    private long savedKeepAlive;
    private long savedBackoff;
    private CloudAsr.HttpOpener savedHttp;
    private CloudAsr.SocketOpener savedSocket;

    @Before
    public void setUp() {
        savedKeepAlive = CloudAsr.keepAliveMs;
        savedBackoff = CloudAsr.initialBackoffMs;
        savedHttp = CloudAsr.httpOpener;
        savedSocket = CloudAsr.socketOpener;
        CloudAsr.keepAliveMs = 60L;
        CloudAsr.initialBackoffMs = 40L;
    }

    @After
    public void tearDown() {
        CloudAsr.keepAliveMs = savedKeepAlive;
        CloudAsr.initialBackoffMs = savedBackoff;
        CloudAsr.httpOpener = savedHttp;
        CloudAsr.socketOpener = savedSocket;
    }

    private static byte[] tonePcm16(float seconds, float amp) {
        int n = (int) (AudioChunker.SAMPLE_RATE * seconds);
        byte[] out = new byte[n * 2];
        for (int i = 0; i < n; i++) {
            float v = (float) (amp * Math.sin(2.0 * Math.PI * 440.0 * i / AudioChunker.SAMPLE_RATE));
            int s = Math.max(-32768, Math.min(32767, Math.round(v * 32767f)));
            out[i * 2] = (byte) (s & 0xFF);
            out[i * 2 + 1] = (byte) ((s >> 8) & 0xFF);
        }
        return out;
    }

    private static void writeServerWsFrame(OutputStream out, int opcode, byte[] payload, boolean mask) throws IOException {
        out.write(0x80 | opcode);
        int len = payload.length;
        int mbit = mask ? 0x80 : 0;
        if (len <= 125) {
            out.write(mbit | len);
        } else if (len <= 65535) {
            out.write(mbit | 126);
            out.write((len >> 8) & 0xFF);
            out.write(len & 0xFF);
        } else {
            out.write(mbit | 127);
            for (int shift = 56; shift >= 0; shift -= 8) {
                out.write((int) (((long) len >> shift) & 0xFF));
            }
        }
        byte[] mk = new byte[]{1, 2, 3, 4};
        if (mask) out.write(mk);
        for (int i = 0; i < len; i++) {
            out.write(mask ? (payload[i] ^ mk[i & 3]) : payload[i]);
        }
        out.flush();
    }

    @Test
    public void wavEncodingAndJsonParsersCoverEdgeCases() throws Exception {
        float[] pcm = new float[]{0f, 0.5f, -0.5f, 1.0f, -1.0f};
        byte[] wav = CloudAsr.encodeWav16k(pcm);
        assertEquals(44 + pcm.length * 2, wav.length);
        assertEquals("RIFF", new String(wav, 0, 4, StandardCharsets.US_ASCII));
        assertEquals("WAVE", new String(wav, 8, 4, StandardCharsets.US_ASCII));

        assertEquals("Hello Twitch chat!", CloudAsr.parseDeepgramFinal(
                "{\"type\":\"Results\",\"is_final\":true,\"channel\":{\"alternatives\":[{\"transcript\":\"Hello Twitch chat!\"}]}}"));
        assertEquals("", CloudAsr.parseDeepgramFinal("{\"type\":\"Metadata\"}"));
        assertEquals("", CloudAsr.parseDeepgramFinal("{\"type\":\"Results\",\"is_final\":false}"));
        assertEquals("", CloudAsr.parseDeepgramFinal("{\"type\":\"Results\",\"is_final\":true}"));
        assertEquals("", CloudAsr.parseDeepgramFinal("{\"type\":\"Results\",\"is_final\":true,\"channel\":{\"alternatives\":[]}}"));
        assertEquals("", CloudAsr.parseDeepgramFinal("{bad"));

        assertEquals("Recap line.", CloudAsr.parseDeepgramPreRecorded(
                "{\"results\":{\"channels\":[{\"alternatives\":[{\"transcript\":\"Recap line.\"}]}]}}"));
        assertNull(CloudAsr.parseDeepgramPreRecorded("{}"));
        assertNull(CloudAsr.parseDeepgramPreRecorded("{\"results\":{\"channels\":[]}}"));
        assertNull(CloudAsr.parseDeepgramPreRecorded("{\"results\":{\"channels\":[{\"alternatives\":[]}]}}"));
        assertNull(CloudAsr.parseDeepgramPreRecorded("not-json"));
        assertNull(CloudAsr.parseDeepgramPreRecorded("{\"results\":{\"channels\":[{\"alternatives\":[{\"transcript\":null}]}]}}"));
        assertEquals("", CloudAsr.parseDeepgramPreRecorded("{\"results\":{\"channels\":[{\"alternatives\":[{\"transcript\":\"\"}]}]}}"));

        assertEquals("Testing OpenAI.", CloudAsr.parseOpenAiText("{\"text\":\"  Testing OpenAI.  \"}"));
        assertNull(CloudAsr.parseOpenAiText("bad"));
        assertNull(CloudAsr.parseOpenAiText("{\"text\":null}"));

        // openHttp configures timeouts without network I/O
        HttpURLConnection conn = CloudAsr.openHttp(CloudAsr.OPENAI_HTTPS);
        assertNotNull(conn);
        assertTrue(conn.getConnectTimeout() > 0);
        conn.disconnect();

        // openTlsSocket configures connect/soTimeout/HTTPS endpoint identification/SNI/handshake and verifies hostname
        javax.net.ssl.SSLSocketFactory sf = mock(javax.net.ssl.SSLSocketFactory.class);
        javax.net.ssl.SSLSocket sslSock = mock(javax.net.ssl.SSLSocket.class);
        javax.net.ssl.SSLSession okSession = mock(javax.net.ssl.SSLSession.class);
        javax.net.ssl.SSLParameters existingParams = mock(javax.net.ssl.SSLParameters.class);
        javax.net.ssl.HostnameVerifier verifier = mock(javax.net.ssl.HostnameVerifier.class);
        when(sf.createSocket()).thenReturn(sslSock);
        when(sslSock.getSSLParameters()).thenReturn(existingParams);
        when(sslSock.getSession()).thenReturn(okSession);
        when(verifier.verify("api.deepgram.com", okSession)).thenReturn(true);
        when(verifier.verify("127.0.0.1", okSession)).thenReturn(true);
        try (MockedStatic<javax.net.ssl.SSLSocketFactory> sfStatic = mockStatic(javax.net.ssl.SSLSocketFactory.class);
             MockedStatic<javax.net.ssl.HttpsURLConnection> httpsStatic = mockStatic(javax.net.ssl.HttpsURLConnection.class)) {
            sfStatic.when(javax.net.ssl.SSLSocketFactory::getDefault).thenReturn(sf);
            httpsStatic.when(javax.net.ssl.HttpsURLConnection::getDefaultHostnameVerifier).thenReturn(verifier);
            assertEquals(sslSock, CloudAsr.openTlsSocket("api.deepgram.com", 443));
            org.mockito.Mockito.verify(existingParams).setEndpointIdentificationAlgorithm("HTTPS");
            org.mockito.Mockito.verify(existingParams).setServerNames(org.mockito.ArgumentMatchers.anyList());
            org.mockito.Mockito.verify(sslSock).setSSLParameters(existingParams);
            org.mockito.Mockito.verify(sslSock).startHandshake();
            org.mockito.Mockito.verify(sslSock, org.mockito.Mockito.never()).close();

            // IPv4 literal host skips SNIHostName (RFC 6066 forbids IP literals in SNI).
            javax.net.ssl.SSLParameters ipParams = mock(javax.net.ssl.SSLParameters.class);
            when(sslSock.getSSLParameters()).thenReturn(ipParams);
            assertEquals(sslSock, CloudAsr.openTlsSocket("127.0.0.1", 443));
            org.mockito.Mockito.verify(ipParams).setEndpointIdentificationAlgorithm("HTTPS");
            org.mockito.Mockito.verify(ipParams, org.mockito.Mockito.never()).setServerNames(org.mockito.ArgumentMatchers.anyList());

            // Null SSLParameters allocates a fresh one, and hostname mismatch closes the socket (even if close() throws IOException!)
            // without masking SSLPeerUnverifiedException.
            javax.net.ssl.SSLSocket badTlsSock = mock(javax.net.ssl.SSLSocket.class);
            javax.net.ssl.SSLSession mismatchSession = mock(javax.net.ssl.SSLSession.class);
            org.mockito.Mockito.doThrow(new IOException("close error must not mask TLS error")).when(badTlsSock).close();
            when(sf.createSocket()).thenReturn(badTlsSock);
            when(badTlsSock.getSSLParameters()).thenReturn(null);
            when(badTlsSock.getSession()).thenReturn(mismatchSession);
            when(verifier.verify("api.deepgram.com", mismatchSession)).thenReturn(false);
            try {
                CloudAsr.openTlsSocket("api.deepgram.com", 443);
                org.junit.Assert.fail("Expected SSLPeerUnverifiedException");
            } catch (javax.net.ssl.SSLPeerUnverifiedException expected) {
                assertTrue(expected.getMessage().contains("api.deepgram.com"));
            }
            org.mockito.Mockito.verify(badTlsSock).setSSLParameters(org.mockito.ArgumentMatchers.any(javax.net.ssl.SSLParameters.class));
            org.mockito.Mockito.verify(badTlsSock).close();

            // Null host closes the created SSLSocket cleanly in finally when InetSocketAddress rejects null.
            javax.net.ssl.SSLSocket nullHostSock = mock(javax.net.ssl.SSLSocket.class);
            when(sf.createSocket()).thenReturn(nullHostSock);
            try {
                CloudAsr.openTlsSocket(null, 443);
                org.junit.Assert.fail("Expected IllegalArgumentException");
            } catch (IllegalArgumentException expected) {
                assertNotNull(expected.getMessage());
            }
            org.mockito.Mockito.verify(nullHostSock).close();
        }

        // openWebSocket closes the socket in finally if the HTTP 101 upgrade write or read throws IOException!
        Socket upgradeFailSock = mock(Socket.class);
        when(upgradeFailSock.getOutputStream()).thenThrow(new IOException("upgrade write failed"));
        CloudAsr.socketOpener = (h, p) -> upgradeFailSock;
        try {
            CloudAsr.openWebSocket("api.deepgram.com", 443, "/v1/listen", "Token k");
            org.junit.Assert.fail("Expected IOException");
        } catch (IOException expected) {
            assertEquals("upgrade write failed", expected.getMessage());
        }
        org.mockito.Mockito.verify(upgradeFailSock).close();
        CloudAsr.socketOpener = savedSocket;

        // writeWsFrame covers <=125, 126 (<=65535), and 127 (>65535) payload lengths
        java.security.SecureRandom rng = new java.security.SecureRandom();
        ByteArrayOutputStream frameBuf = new ByteArrayOutputStream();
        CloudAsr.writeWsFrame(frameBuf, 0x2, new byte[10], rng);
        CloudAsr.writeWsFrame(frameBuf, 0x2, new byte[200], rng);
        CloudAsr.writeWsFrame(frameBuf, 0x2, new byte[66_000], rng);
        assertTrue(frameBuf.size() > 66_200);

        // readWebSocketMessages covers 127-length frame + clean EOF + sleepQuietly interrupted
        ByteArrayOutputStream wsIn = new ByteArrayOutputStream();
        wsIn.write(0x81); // text frame
        wsIn.write(127);  // 64-bit length
        byte[] textPayload = "{\"type\":\"Results\",\"is_final\":true,\"channel\":{\"alternatives\":[{\"transcript\":\"LongLen\"}]}}".getBytes(StandardCharsets.UTF_8);
        for (int shift = 56; shift >= 0; shift -= 8) {
            wsIn.write((int) (((long) textPayload.length >> shift) & 0xFF));
        }
        wsIn.write(textPayload);
        List<String> got = new ArrayList<>();
        CloudAsr.Callback owner = new CloudAsr.Callback() {
            @Override public void onState(int state, String detail) {}
            @Override public void onCaption(String text, boolean isFinal, long seq) { got.add(text); }
            @Override public void onRecap(String text, long durationMs, String error) {}
        };
        CloudAsr reader = new CloudAsr(AsrClient.SVC_OPENAI, "k", "en", owner);
        reader.start();
        reader.readWebSocketMessages(new ByteArrayInputStream(wsIn.toByteArray()), owner);
        reader.resetStream(mock(CloudAsr.Callback.class), null);
        reader.readWebSocketMessages(new ByteArrayInputStream(wsIn.toByteArray()), owner);
        reader.stop();
        assertEquals(Collections.singletonList("LongLen"), got);

        Thread.currentThread().interrupt();
        assertTrue(!CloudAsr.sleepQuietly(50L));

        // Exercise closeSocketQuietly & finally sock.close & writeDeepgramFrames IOException catches + clean loop exit
        CountDownLatch txIoLatch = new CountDownLatch(1);
        CountDownLatch runLatch = new CountDownLatch(1);
        CountDownLatch releaseRead = new CountDownLatch(1);
        Socket badSock = mock(Socket.class);
        byte[] hdr101 = "HTTP/1.1 101 Switching Protocols\r\n\r\n".getBytes(StandardCharsets.US_ASCII);
        when(badSock.getInputStream()).thenReturn(new InputStream() {
            int pos = 0;
            @Override public int read() throws IOException {
                if (pos < hdr101.length) return hdr101[pos++] & 0xFF;
                try { releaseRead.await(2, TimeUnit.SECONDS); } catch (InterruptedException ignored) {}
                return -1;
            }
        });
        when(badSock.getOutputStream()).thenReturn(new OutputStream() {
            boolean handshakeDone = false;
            @Override public void write(int b) {}
            @Override public void write(byte[] b, int off, int len) throws IOException {
                if (!handshakeDone) {
                    handshakeDone = true;
                    return;
                }
                txIoLatch.countDown();
                throw new IOException("tx failed");
            }
        });
        org.mockito.Mockito.doThrow(new IOException("close fail")).when(badSock).close();
        CloudAsr.socketOpener = (h, p) -> badSock;
        CloudAsr errDg = new CloudAsr(AsrClient.SVC_DEEPGRAM, "dg-key", "en", new CloudAsr.Callback() {
            @Override public void onState(int state, String detail) {
                if (state == LocalAsrService.STATE_RUNNING) runLatch.countDown();
            }
            @Override public void onCaption(String text, boolean isFinal, long seq) {}
            @Override public void onRecap(String text, long durationMs, String error) {}
        });
        errDg.start();
        assertTrue(runLatch.await(3, TimeUnit.SECONDS));
        errDg.offerPcm(new byte[]{1, 2, 3, 4});
        assertTrue(txIoLatch.await(3, TimeUnit.SECONDS));
        errDg.stop(); // wsSocket is still open -> exercises closeSocketQuietly IOException catch!
        releaseRead.countDown();
        Thread.sleep(60);

        // Also exercise normal (non-throwing) closeSocketQuietly
        Socket okSock = mock(Socket.class);
        CountDownLatch runLatch2 = new CountDownLatch(1);
        CountDownLatch releaseRead2 = new CountDownLatch(1);
        when(okSock.getOutputStream()).thenReturn(new ByteArrayOutputStream());
        when(okSock.getInputStream()).thenReturn(new InputStream() {
            int pos = 0;
            @Override public int read() {
                if (pos < hdr101.length) return hdr101[pos++] & 0xFF;
                try { releaseRead2.await(2, TimeUnit.SECONDS); } catch (InterruptedException ignored) {}
                return -1;
            }
        });
        CloudAsr.socketOpener = (h, p) -> okSock;
        CloudAsr okDg = new CloudAsr(AsrClient.SVC_DEEPGRAM, "dg-key", "en", new CloudAsr.Callback() {
            @Override public void onState(int state, String detail) {
                if (state == LocalAsrService.STATE_RUNNING) runLatch2.countDown();
            }
            @Override public void onCaption(String text, boolean isFinal, long seq) {}
            @Override public void onRecap(String text, long durationMs, String error) {}
        });
        okDg.start();
        assertTrue(runLatch2.await(3, TimeUnit.SECONDS));
        okDg.stop();
        releaseRead2.countDown();
    }

    @Test
    public void openAiRecapKeepsHttpErrorsSeparateFromNetworkAndSilence() throws Exception {
        CloudAsr.Callback cb = mock(CloudAsr.Callback.class);
        LinkedBlockingQueue<String> responses = new LinkedBlockingQueue<>();
        org.mockito.Mockito.doAnswer(call -> responses.add(call.getArgument(2)))
                .when(cb).onRecap(anyString(), org.mockito.ArgumentMatchers.anyLong(), anyString());
        HttpURLConnection conn = mock(HttpURLConnection.class);
        when(conn.getOutputStream()).thenAnswer(i -> new ByteArrayOutputStream());
        when(conn.getResponseCode()).thenReturn(401, 429, 503, 200);
        when(conn.getInputStream()).thenReturn(new ByteArrayInputStream("{\"text\":\"\"}".getBytes(StandardCharsets.UTF_8)));
        CloudAsr.httpOpener = u -> conn;
        CloudAsr oa = new CloudAsr("openai", "dummy", "en", cb);
        oa.start();
        try {
            oa.offerPcm(tonePcm16(1.0f, 0.25f));
            for (String expected : new String[]{"HTTP_401", "HTTP_429", "HTTP_503", ""}) {
                oa.requestRecap30s();
                assertEquals(expected, responses.poll(3, TimeUnit.SECONDS));
            }
        } finally {
            oa.stop();
        }
    }

    @Test
    public void oversizedResponsesAreStoppedDuringReadForBothProviders() throws Exception {
        CloudAsr.socketOpener = (h, p) -> { throw new IOException("401"); };
        for (String service : new String[]{"openai", "deepgram"}) {
            CloudAsr.Callback cb = mock(CloudAsr.Callback.class);
            LinkedBlockingQueue<String> responses = new LinkedBlockingQueue<>();
            org.mockito.Mockito.doAnswer(call -> responses.add(call.getArgument(2)))
                    .when(cb).onRecap(anyString(), org.mockito.ArgumentMatchers.anyLong(), anyString());
            byte[] body = new byte[1024 * 1024];
            ByteArrayInputStream in = new ByteArrayInputStream(body);
            HttpURLConnection conn = mock(HttpURLConnection.class);
            when(conn.getOutputStream()).thenReturn(new ByteArrayOutputStream());
            when(conn.getResponseCode()).thenReturn(200);
            when(conn.getInputStream()).thenReturn(in);
            CloudAsr.httpOpener = u -> conn;
            CloudAsr asr = new CloudAsr(service, "dummy", "en", cb);
            asr.start();
            try {
                asr.offerPcm(tonePcm16(1.0f, 0.25f));
                asr.requestRecap30s();
                String error = responses.poll(3, TimeUnit.SECONDS);
                assertTrue("Oversized body read to EOF", in.available() > 0);
                assertEquals("INVALID_RESPONSE", error);
            } finally {
                asr.stop();
            }
        }
    }

    @Test
    public void deepgramRecapCoalescesTapsAndStopDiscardsReply() throws Exception {
        CloudAsr.socketOpener = (h, p) -> { throw new IOException("401"); };
        CloudAsr.Callback cb = mock(CloudAsr.Callback.class);
        CloudAsr dg = new CloudAsr("deepgram", "dummy", "en", cb);
        AtomicInteger requests = new AtomicInteger();
        AtomicReference<Thread> first = new AtomicReference<>();
        CountDownLatch ready = new CountDownLatch(1);
        CountDownLatch complete = new CountDownLatch(1);
        HttpURLConnection conn = mock(HttpURLConnection.class);
        when(conn.getOutputStream()).thenAnswer(i -> new ByteArrayOutputStream());
        when(conn.getResponseCode()).thenAnswer(i -> {
            ready.countDown();
            complete.await(3, TimeUnit.SECONDS);
            return 200;
        });
        when(conn.getInputStream()).thenAnswer(i -> new ByteArrayInputStream(
                "{\"results\":{\"channels\":[{\"alternatives\":[{\"transcript\":\"old\"}]}]}}".getBytes(StandardCharsets.UTF_8)));
        CloudAsr.httpOpener = u -> {
            if (requests.incrementAndGet() == 1) first.set(Thread.currentThread());
            return conn;
        };
        dg.start();
        try {
            dg.offerPcm(tonePcm16(1.0f, 0.25f));
            dg.requestRecap30s();
            assertTrue(ready.await(3, TimeUnit.SECONDS));
            assertFalse(dg.requestRecap30s());
        } finally {
            dg.stop();
            complete.countDown();
        }
        first.get().join(3000);
        assertFalse(first.get().isAlive());
        assertEquals(1, requests.get());
        org.mockito.Mockito.verify(cb, org.mockito.Mockito.never())
                .onRecap(anyString(), org.mockito.ArgumentMatchers.anyLong(), anyString());
    }

    @Test
    public void missingApiKeyReportsErrorImmediately() {
        List<String> states = new ArrayList<>();
        CloudAsr asr = new CloudAsr(AsrClient.SVC_DEEPGRAM, "  ", "", new CloudAsr.Callback() {
            @Override public void onState(int state, String detail) { states.add(state + ":" + detail); }
            @Override public void onCaption(String text, boolean isFinal, long seq) {}
            @Override public void onRecap(String text, long durationMs, String error) {}
        });
        asr.start();
        asr.offerPcm(new byte[]{1, 2});
        asr.requestRecap30s();
        assertEquals(Collections.singletonList(LocalAsrService.STATE_ERROR + ":API_KEY_MISSING"), states);
    }

    @Test
    public void deepgramWebSocketStreamsFramesKeepAliveAndRecap() throws Exception {
        CountDownLatch captionLatch = new CountDownLatch(2);
        CountDownLatch runningLatch = new CountDownLatch(1);
        CountDownLatch authErrLatch = new CountDownLatch(1);
        List<String> captions = Collections.synchronizedList(new ArrayList<>());

        try (ServerSocket server = new ServerSocket(0)) {
            int port = server.getLocalPort();
            Thread srv = new Thread(() -> {
                try {
                    // Connection 1: valid 101 handshake, read client frames, send 2 JSON frames (normal + masked 126-len) + Close
                    try (Socket s = server.accept()) {
                        InputStream in = s.getInputStream();
                        OutputStream out = s.getOutputStream();
                        // Read HTTP request header
                        ByteArrayOutputStream hdr = new ByteArrayOutputStream();
                        int st = 0, b;
                        while ((b = in.read()) >= 0) {
                            hdr.write(b);
                            if (b == '\r' && (st == 0 || st == 2)) st++;
                            else if (b == '\n' && (st == 1 || st == 3)) st++;
                            else st = 0;
                            if (st == 4) break;
                        }
                        out.write("HTTP/1.1 101 Switching Protocols\r\nUpgrade: websocket\r\nConnection: Upgrade\r\n\r\n".getBytes(StandardCharsets.US_ASCII));
                        out.flush();

                        String msg1 = "{\"type\":\"Results\",\"is_final\":true,\"channel\":{\"alternatives\":[{\"transcript\":\"Hello live!\"}]}}";
                        writeServerWsFrame(out, 0x1, msg1.getBytes(StandardCharsets.UTF_8), false);

                        String pad = new String(new char[130]).replace('\0', 'a');
                        String msg2 = "{\"type\":\"Results\",\"is_final\":true,\"channel\":{\"alternatives\":[{\"transcript\":\"" + pad + "\"}]}}";
                        writeServerWsFrame(out, 0x1, msg2.getBytes(StandardCharsets.UTF_8), true);

                        // Wait briefly so client writer sends binary PCM + KeepAlive
                        Thread.sleep(160);
                        writeServerWsFrame(out, 0x8, new byte[0], false);
                    }
                    // Connection 2: 401 Unauthorized to trigger AUTH_ERROR
                    try (Socket s2 = server.accept()) {
                        InputStream in2 = s2.getInputStream();
                        int st2 = 0, b2;
                        while ((b2 = in2.read()) >= 0) {
                            if (b2 == '\r' && (st2 == 0 || st2 == 2)) st2++;
                            else if (b2 == '\n' && (st2 == 1 || st2 == 3)) st2++;
                            else st2 = 0;
                            if (st2 == 4) break;
                        }
                        OutputStream out2 = s2.getOutputStream();
                        out2.write("HTTP/1.1 401 Unauthorized\r\n\r\n".getBytes(StandardCharsets.US_ASCII));
                        out2.flush();
                        Thread.sleep(60);
                    }
                } catch (Throwable ignored) {
                }
            });
            srv.setDaemon(true);
            srv.start();

            CloudAsr.socketOpener = (host, p) -> new Socket("127.0.0.1", port);

            CloudAsr dg = new CloudAsr(AsrClient.SVC_DEEPGRAM, "dg-key", "en", new CloudAsr.Callback() {
                @Override public void onState(int state, String detail) {
                    if (state == LocalAsrService.STATE_RUNNING) runningLatch.countDown();
                    if ("AUTH_ERROR".equals(detail)) authErrLatch.countDown();
                }
                @Override public void onCaption(String text, boolean isFinal, long seq) {
                    captions.add(text);
                    captionLatch.countDown();
                }
                @Override public void onRecap(String text, long durationMs, String error) {}
            });
            dg.start();
            assertTrue(runningLatch.await(3, TimeUnit.SECONDS));
            // Offer both small and medium (>125 byte) PCM frames, plus overflow > 48
            byte[] small = new byte[64];
            byte[] medium = new byte[400];
            dg.offerPcm(small);
            dg.offerPcm(medium);
            for (int i = 0; i < 52; i++) dg.offerPcm(small);
            assertTrue(captionLatch.await(3, TimeUnit.SECONDS));
            assertEquals("Hello live!", captions.get(0));
            assertTrue(authErrLatch.await(3, TimeUnit.SECONDS));
            dg.resetStream(mock(CloudAsr.Callback.class), "ja");
            dg.stop();
        }
    }

    @Test
    public void deepgramRecapCoversNoAudioSuccessHttpErrorAndNetworkError() throws Exception {
        List<String> results = Collections.synchronizedList(new ArrayList<>());
        CountDownLatch l1 = new CountDownLatch(1);
        CountDownLatch l2 = new CountDownLatch(1);
        CountDownLatch l3 = new CountDownLatch(1);
        CountDownLatch l4 = new CountDownLatch(1);
        int[] stage = {0};

        CloudAsr dg = new CloudAsr(AsrClient.SVC_DEEPGRAM, "dg-key", "auto", new CloudAsr.Callback() {
            @Override public void onState(int state, String detail) {}
            @Override public void onCaption(String text, boolean isFinal, long seq) {}
            @Override public void onRecap(String text, long durationMs, String error) {
                results.add(text + "|" + error);
                int s = ++stage[0];
                if (s == 1) l1.countDown();
                else if (s == 2) l2.countDown();
                else if (s == 3) l3.countDown();
                else if (s == 4) l4.countDown();
            }
        });

        CloudAsr.socketOpener = (host, p) -> { throw new IOException("401"); };
        dg.start();

        // 1. NO_AUDIO
        dg.requestRecap30s();
        assertTrue(l1.await(3, TimeUnit.SECONDS));
        assertEquals("|NO_AUDIO", results.get(0));

        // Feed 1s of audio
        dg.offerPcm(tonePcm16(1.0f, 0.25f));

        // 2. HTTP 200 success
        HttpURLConnection ok = mock(HttpURLConnection.class);
        when(ok.getOutputStream()).thenReturn(new ByteArrayOutputStream());
        when(ok.getResponseCode()).thenReturn(200);
        when(ok.getInputStream()).thenReturn(new ByteArrayInputStream(
                "{\"results\":{\"channels\":[{\"alternatives\":[{\"transcript\":\"Deepgram recap ok\"}]}]}}".getBytes(StandardCharsets.UTF_8)));
        CloudAsr.httpOpener = u -> ok;
        dg.requestRecap30s();
        assertTrue(l2.await(3, TimeUnit.SECONDS));
        assertEquals("Deepgram recap ok|", results.get(1));

        // 3. HTTP 500
        HttpURLConnection err = mock(HttpURLConnection.class);
        when(err.getOutputStream()).thenReturn(new ByteArrayOutputStream());
        when(err.getResponseCode()).thenReturn(500);
        CloudAsr.httpOpener = u -> err;
        dg.requestRecap30s();
        assertTrue(l3.await(3, TimeUnit.SECONDS));
        assertEquals("|HTTP_500", results.get(2));

        // 4. Network error
        CloudAsr.httpOpener = u -> { throw new IOException("offline"); };
        dg.requestRecap30s();
        assertTrue(l4.await(3, TimeUnit.SECONDS));
        assertEquals("|NETWORK", results.get(3));

        dg.stop();
    }

    @Test
    public void openAiLoopCoversCaptionsRecapAndAuthError() throws Exception {
        CountDownLatch captionLatch = new CountDownLatch(1);
        CountDownLatch recapNoAudio = new CountDownLatch(1);
        CountDownLatch recapOk = new CountDownLatch(1);
        CountDownLatch recapErr = new CountDownLatch(1);
        CountDownLatch authLatch = new CountDownLatch(1);
        List<String> captions = Collections.synchronizedList(new ArrayList<>());
        List<String> recaps = Collections.synchronizedList(new ArrayList<>());
        int[] recapCount = {0};

        HttpURLConnection ok = mock(HttpURLConnection.class);
        when(ok.getOutputStream()).thenAnswer(i -> new ByteArrayOutputStream());
        when(ok.getResponseCode()).thenReturn(200);
        when(ok.getInputStream()).thenAnswer(i -> new ByteArrayInputStream(
                "{\"text\":\"OpenAI says hi\"}".getBytes(StandardCharsets.UTF_8)));
        CloudAsr.httpOpener = u -> ok;

        CloudAsr oa = new CloudAsr(AsrClient.SVC_OPENAI, "sk-test", "en", new CloudAsr.Callback() {
            @Override public void onState(int state, String detail) {
                if ("AUTH_ERROR".equals(detail)) authLatch.countDown();
            }
            @Override public void onCaption(String text, boolean isFinal, long seq) {
                captions.add(text);
                captionLatch.countDown();
            }
            @Override public void onRecap(String text, long durationMs, String error) {
                recaps.add(text + "|" + error);
                int n = ++recapCount[0];
                if (n == 1) recapNoAudio.countDown();
                else if (n == 2) recapOk.countDown();
                else if (n == 3) recapErr.countDown();
            }
        });
        oa.start();

        // 1. Recap with no audio
        oa.requestRecap30s();
        assertTrue(recapNoAudio.await(3, TimeUnit.SECONDS));
        assertEquals("|NO_AUDIO", recaps.get(0));

        // 2. Speech + silence triggers VAD chunk -> OpenAI caption
        oa.offerPcm(tonePcm16(1.0f, 0.25f));
        oa.offerPcm(new byte[AudioChunker.SAMPLE_RATE * 2]);
        assertTrue(captionLatch.await(3, TimeUnit.SECONDS));
        assertEquals("OpenAI says hi", captions.get(0));

        // 3. Recap with audio succeeds
        oa.requestRecap30s();
        assertTrue(recapOk.await(3, TimeUnit.SECONDS));
        assertEquals("OpenAI says hi|", recaps.get(1));

        // 4. Recap network failure
        CloudAsr.httpOpener = u -> { throw new IOException("down"); };
        oa.requestRecap30s();
        assertTrue(recapErr.await(3, TimeUnit.SECONDS));
        assertEquals("|NETWORK", recaps.get(2));

        // 5. HTTP 401 during chunk triggers AUTH_ERROR and stops loop
        HttpURLConnection unauth = mock(HttpURLConnection.class);
        when(unauth.getOutputStream()).thenAnswer(i -> new ByteArrayOutputStream());
        when(unauth.getResponseCode()).thenReturn(401);
        CloudAsr.httpOpener = u -> unauth;
        oa.offerPcm(tonePcm16(1.0f, 0.25f));
        oa.offerPcm(new byte[AudioChunker.SAMPLE_RATE * 2]);
        assertTrue(authLatch.await(3, TimeUnit.SECONDS));

        oa.stop();
    }
}
