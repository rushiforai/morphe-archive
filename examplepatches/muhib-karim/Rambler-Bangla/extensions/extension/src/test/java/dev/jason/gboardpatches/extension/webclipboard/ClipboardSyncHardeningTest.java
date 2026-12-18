package dev.jason.gboardpatches.extension.webclipboard;

import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ContentValues;
import android.net.Uri;
import android.os.PersistableBundle;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.net.ssl.SSLServerSocket;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
public final class ClipboardSyncHardeningTest {
    private static final String LOOPBACK_TOKEN =
            "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";

    @Test
    public void sensitiveTextAndImageClipsAreDetected() {
        ClipData plainText = ClipData.newPlainText("label", "public");
        Assert.assertFalse(ClipboardSyncService.isSensitiveClip(plainText));
        Assert.assertFalse(GboardWebClipboardCaptureBootstrap.isSensitiveClip(plainText));

        ClipData sensitiveText = ClipData.newPlainText("label", "secret-otp");
        PersistableBundle extras = new PersistableBundle();
        extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
        sensitiveText.getDescription().setExtras(extras);
        Assert.assertTrue(ClipboardSyncService.isSensitiveClip(sensitiveText));
        Assert.assertTrue(GboardWebClipboardCaptureBootstrap.isSensitiveClip(sensitiveText));

        ClipDescription imageDesc = new ClipDescription("img", new String[] { "image/png" });
        imageDesc.setExtras(extras);
        ClipData sensitiveImage = new ClipData(
                imageDesc,
                new ClipData.Item(Uri.parse("content://example.provider/clipboard_image/1.png")));
        Assert.assertTrue(ClipboardSyncService.isSensitiveClip(sensitiveImage));
        Assert.assertTrue(GboardWebClipboardCaptureBootstrap.isSensitiveClip(sensitiveImage));

        ContentValues sensitiveRow = new ContentValues();
        sensitiveRow.put("sensitive", true);
        Assert.assertTrue(GboardWebClipboardCaptureBootstrap.isSensitiveInsert(sensitiveRow));

        ContentValues normalRow = new ContentValues();
        normalRow.put("sensitive", false);
        Assert.assertFalse(GboardWebClipboardCaptureBootstrap.isSensitiveInsert(normalRow));
    }

    @Test
    public void webPortalFieldInServiceIsVolatile() throws Exception {
        Field webPortal = ClipboardSyncService.class.getDeclaredField("webPortal");
        Assert.assertTrue(Modifier.isVolatile(webPortal.getModifiers()));
    }

    @Test
    public void excessiveRequestHeadersAndHeaderBytesReturn431() throws Exception {
        ClipboardSyncWebPortal portal = new ClipboardSyncWebPortal(
                0,
                0,
                text -> { },
                ClipboardSyncWebPortal.WebAssets.empty(),
                new ClipboardSyncWebPortal.SecurityConfig(false, "1234", LOOPBACK_TOKEN));
        portal.start();
        try {
            StringBuilder tooManyHeaders = new StringBuilder("GET /status HTTP/1.1\r\nHost: 127.0.0.1\r\n");
            for (int i = 0; i < ClipboardSyncWebPortal.MAX_REQUEST_HEADERS + 1; i++) {
                tooManyHeaders.append("X-Header-").append(i).append(": v\r\n");
            }
            tooManyHeaders.append("Connection: close\r\n\r\n");
            Assert.assertEquals(431, requestStatus(portal.getPort(), tooManyHeaders.toString(), true));

            StringBuilder tooLargeHeaders = new StringBuilder("GET /status HTTP/1.1\r\nHost: 127.0.0.1\r\n");
            String chunk = "a".repeat(2000);
            for (int i = 0; i < 10; i++) {
                tooLargeHeaders.append("X-Pad-").append(i).append(": ").append(chunk).append("\r\n");
            }
            tooLargeHeaders.append("Connection: close\r\n\r\n");
            Assert.assertEquals(431, requestStatus(portal.getPort(), tooLargeHeaders.toString(), true));
        } finally {
            portal.stop();
        }
    }

    @Test
    public void unauthenticatedLargePostRejectsBeforeReadingBody() throws Exception {
        ClipboardSyncWebPortal portal = new ClipboardSyncWebPortal(
                0,
                0,
                text -> { },
                ClipboardSyncWebPortal.WebAssets.empty(),
                new ClipboardSyncWebPortal.SecurityConfig(true, "1234", LOOPBACK_TOKEN));
        portal.start();
        try {
            // Do NOT send any body bytes and do NOT shutdownOutput; if the server tried
            // to buffer the declared 64 KB body before checking auth, this would stall until timeout.
            String unauthClipboardHeaders = "POST /clipboard HTTP/1.1\r\n"
                    + "Host: 127.0.0.1\r\n"
                    + "Content-Type: application/json\r\n"
                    + "Content-Length: 65536\r\n"
                    + "Connection: close\r\n\r\n";
            Assert.assertEquals(401, requestStatus(portal.getPort(), unauthClipboardHeaders, false));

            String unauthIngressHeaders = "POST /phone-clipboard HTTP/1.1\r\n"
                    + "Host: 127.0.0.1\r\n"
                    + "Content-Type: application/json\r\n"
                    + "Content-Length: 65536\r\n"
                    + "Connection: close\r\n\r\n";
            Assert.assertEquals(403, requestStatus(portal.getPort(), unauthIngressHeaders, false));
        } finally {
            portal.stop();
        }
    }

    @Test
    public void eventClientsAreCappedAtLimit() throws Exception {
        ClipboardSyncWebPortal portal = new ClipboardSyncWebPortal(
                0,
                0,
                text -> { },
                ClipboardSyncWebPortal.WebAssets.empty(),
                new ClipboardSyncWebPortal.SecurityConfig(false, "1234", LOOPBACK_TOKEN));
        portal.start();
        List<Socket> openSseSockets = new ArrayList<>();
        try {
            for (int i = 0; i < ClipboardSyncWebPortal.MAX_EVENT_CLIENTS; i++) {
                Socket socket = new Socket("127.0.0.1", portal.getPort());
                socket.setSoTimeout(5_000);
                BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(
                        socket.getOutputStream(), StandardCharsets.UTF_8));
                writer.write("GET /events?clientId=c-" + i + " HTTP/1.1\r\n"
                        + "Host: 127.0.0.1\r\n\r\n");
                writer.flush();
                BufferedReader reader = new BufferedReader(new InputStreamReader(
                        socket.getInputStream(), StandardCharsets.UTF_8));
                String status = reader.readLine();
                Assert.assertNotNull(status);
                Assert.assertTrue("Expected 200 for client " + i + ", got: " + status,
                        status.contains(" 200 "));
                // Wait for meta event so the server has registered the client.
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.startsWith("data:")) {
                        break;
                    }
                }
                openSseSockets.add(socket);
            }

            // attachEventClient() flushes the initial meta SSE frame before adding the client to
            // eventClients under clientsLock; wait until all clients are actually registered so
            // the overflow probe does not race the last registration.
            Field lockField = ClipboardSyncWebPortal.class.getDeclaredField("clientsLock");
            lockField.setAccessible(true);
            Object clientsLock = lockField.get(portal);
            Field clientsField = ClipboardSyncWebPortal.class.getDeclaredField("eventClients");
            clientsField.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<?> eventClients = (List<?>) clientsField.get(portal);
            long deadlineNanos = System.nanoTime() + 5_000_000_000L;
            int registered = 0;
            while (System.nanoTime() < deadlineNanos) {
                synchronized (clientsLock) {
                    registered = eventClients.size();
                }
                if (registered >= ClipboardSyncWebPortal.MAX_EVENT_CLIENTS) {
                    break;
                }
                Thread.sleep(10L);
            }
            Assert.assertEquals(
                    "All SSE clients should be registered before overflow probe",
                    ClipboardSyncWebPortal.MAX_EVENT_CLIENTS,
                    registered);

            int overflowStatus = requestStatus(
                    portal.getPort(),
                    "GET /events?clientId=c-overflow HTTP/1.1\r\nHost: 127.0.0.1\r\nConnection: close\r\n\r\n",
                    true);
            Assert.assertEquals(503, overflowStatus);
        } finally {
            for (Socket socket : openSseSockets) {
                try {
                    socket.close();
                } catch (Throwable ignored) {
                }
            }
            portal.stop();
        }
    }

    @Test
    public void revokedClientIdsUseBoundedLru() throws Exception {
        ClipboardSyncWebPortal portal = new ClipboardSyncWebPortal(
                0,
                0,
                text -> { },
                ClipboardSyncWebPortal.WebAssets.empty(),
                new ClipboardSyncWebPortal.SecurityConfig(false, "1234", LOOPBACK_TOKEN));
        Field field = ClipboardSyncWebPortal.class.getDeclaredField("revokedClientIds");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Boolean> revoked = (Map<String, Boolean>) field.get(portal);
        for (int i = 0; i < ClipboardSyncWebPortal.MAX_REVOKED_CLIENT_IDS + 50; i++) {
            revoked.put("client-" + i, Boolean.TRUE);
        }
        Assert.assertEquals(ClipboardSyncWebPortal.MAX_REVOKED_CLIENT_IDS, revoked.size());
        Assert.assertFalse(revoked.containsKey("client-0"));
        Assert.assertTrue(revoked.containsKey("client-" + (ClipboardSyncWebPortal.MAX_REVOKED_CLIENT_IDS + 49)));
    }

    @Test
    public void httpsSocketFactoryRestrictsProtocolsAndCipherSuites() throws Exception {
        try (ServerSocket raw = ClipboardSyncHttpsSocketFactory.createServerSocket(0)) {
            Assert.assertTrue(raw instanceof SSLServerSocket);
            SSLServerSocket sslSocket = (SSLServerSocket) raw;
            String[] protocols = sslSocket.getEnabledProtocols();
            Assert.assertTrue(protocols.length > 0);
            for (String protocol : protocols) {
                Assert.assertTrue("Unexpected TLS protocol: " + protocol,
                        "TLSv1.2".equals(protocol) || "TLSv1.3".equals(protocol));
            }
            String[] ciphers = sslSocket.getEnabledCipherSuites();
            Assert.assertTrue(ciphers.length > 0);
            for (String cipher : ciphers) {
                Assert.assertFalse("Static RSA cipher must not be enabled: " + cipher,
                        cipher.startsWith("TLS_RSA_") || cipher.startsWith("SSL_RSA_"));
                Assert.assertTrue("Expected AEAD/ephemeral cipher: " + cipher,
                        cipher.startsWith("TLS_AES_")
                                || cipher.startsWith("TLS_CHACHA20_")
                                || ((cipher.contains("_ECDHE_") || cipher.contains("_DHE_"))
                                        && (cipher.contains("_GCM_") || cipher.contains("_CHACHA20_"))));
            }
        }
    }

    private static int requestStatus(int port, String rawRequest, boolean shutdownOutput)
            throws Exception {
        try (Socket socket = new Socket("127.0.0.1", port)) {
            socket.setSoTimeout(3_000);
            BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(
                    socket.getOutputStream(), StandardCharsets.UTF_8));
            BufferedReader reader = new BufferedReader(new InputStreamReader(
                    socket.getInputStream(), StandardCharsets.UTF_8));
            writer.write(rawRequest);
            writer.flush();
            if (shutdownOutput) {
                socket.shutdownOutput();
            }
            String statusLine = reader.readLine();
            Assert.assertNotNull("Missing HTTP status line", statusLine);
            String[] parts = statusLine.split(" ");
            return parts.length > 1 ? Integer.parseInt(parts[1]) : 0;
        }
    }
}
