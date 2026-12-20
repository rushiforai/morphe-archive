package dev.jason.gboardpatches.extension.webclipboard;

import org.json.JSONObject;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

public final class ClipboardSyncLoopbackIngressClient {
    private static final String LOOPBACK_HOST = "127.0.0.1", STATUS_PATH = "/status", INGRESS_PATH = "/phone-clipboard",
            IMAGE_INGRESS_PATH = "/phone-clipboard-image", LOOPBACK_INGRESS_TOKEN_HEADER = "X-Loopback-Ingress-Token", FILE_NAME_HEADER = "X-File-Name";
    private static final int DEFAULT_TIMEOUT_MS = 750, DEFAULT_IMAGE_TIMEOUT_MS = 4_000, LOOPBACK_CHALLENGE_BYTES = 16;
    private static final SecureRandom LOOPBACK_CHALLENGE_RANDOM = new SecureRandom();

    private ClipboardSyncLoopbackIngressClient() {}

    public static boolean submitPhoneClipboard(String text, int port, String token) { return submitPhoneClipboard(text, port, token, DEFAULT_TIMEOUT_MS); }

    public static boolean submitPhoneClipboardImage(byte[] imageBytes, String mimeType, String fileName, int port, String token) {
        return submitPhoneClipboardImage(imageBytes, mimeType, fileName, port, token, DEFAULT_IMAGE_TIMEOUT_MS);
    }

    static boolean submitPhoneClipboardImage(byte[] imageBytes, String mimeType, String fileName, int port, String token, int timeoutMs) {
        if (imageBytes == null || imageBytes.length == 0 || imageBytes.length > WebClipboardMediaStore.MAX_IMAGE_BYTES) return false;
        String resolvedMime = WebClipboardMediaStore.detectMimeType(imageBytes, mimeType);
        if (resolvedMime == null || !ClipboardSyncLoopbackAuth.isUsableToken(token)) return false;
        int safeTimeoutMs = Math.max(250, timeoutMs);
        String safeFileName = WebClipboardMediaStore.sanitizeFileName(fileName, resolvedMime, "image");
        return postLoopback(WebClipboardPreferences.sanitizePort(port), IMAGE_INGRESS_PATH, resolvedMime, token,
                FILE_NAME_HEADER + ": " + safeFileName + "\r\n", imageBytes, Math.min(safeTimeoutMs, DEFAULT_TIMEOUT_MS), safeTimeoutMs);
    }

    public static boolean isExpectedPortal(int port, String token) { return isExpectedPortal(port, token, DEFAULT_TIMEOUT_MS); }

    public static boolean isExpectedPortal(int port, String token, int timeoutMs) {
        return ClipboardSyncLoopbackAuth.isUsableToken(token)
                && verifyExpectedPortal(WebClipboardPreferences.sanitizePort(port), token, Math.max(100, timeoutMs));
    }

    static boolean submitPhoneClipboard(String text, int port, String token, int timeoutMs) {
        if (text == null || text.isEmpty() || !ClipboardSyncLoopbackAuth.isUsableToken(token)) return false;
        int safePort = WebClipboardPreferences.sanitizePort(port), safeTimeoutMs = Math.max(100, timeoutMs);
        try {
            byte[] body = new JSONObject().put("text", text).toString().getBytes(StandardCharsets.UTF_8);
            return postLoopback(safePort, INGRESS_PATH, "application/json; charset=utf-8", token, "", body, safeTimeoutMs, safeTimeoutMs);
        } catch (Throwable ignored) { return false; }
    }

    private static boolean postLoopback(int port, String path, String contentType, String token,
            String extraHeaders, byte[] body, int probeTimeoutMs, int writeTimeoutMs) {
        try {
            if (!isExpectedPortal(port, token, probeTimeoutMs)) return false;
            try (Socket s = openSocket(port, writeTimeoutMs)) {
                BufferedWriter w = new BufferedWriter(new OutputStreamWriter(s.getOutputStream(), StandardCharsets.UTF_8));
                w.write("POST " + path + " HTTP/1.1\r\nHost: " + LOOPBACK_HOST + ":" + port + "\r\nContent-Type: " + contentType
                        + "\r\n" + LOOPBACK_INGRESS_TOKEN_HEADER + ": " + token + "\r\n" + extraHeaders + "Content-Length: " + body.length + "\r\nConnection: close\r\n\r\n");
                w.flush(); s.getOutputStream().write(body); s.getOutputStream().flush();
                String statusLine = new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8)).readLine();
                return statusLine != null && statusLine.contains(" 200 ");
            }
        } catch (Throwable ignored) { return false; }
    }

    private static boolean verifyExpectedPortal(int port, String token, int timeoutMs) {
        byte[] bytes = new byte[LOOPBACK_CHALLENGE_BYTES]; LOOPBACK_CHALLENGE_RANDOM.nextBytes(bytes);
        String challenge = ClipboardSyncLoopbackAuth.hex(bytes), path = STATUS_PATH + "?" + ClipboardSyncLoopbackAuth.CHALLENGE_QUERY + "=" + challenge;
        try (Socket s = openSocket(port, timeoutMs)) {
            BufferedWriter w = new BufferedWriter(new OutputStreamWriter(s.getOutputStream(), StandardCharsets.UTF_8));
            w.write("GET " + path + " HTTP/1.1\r\nHost: " + LOOPBACK_HOST + ":" + port + "\r\nAccept: application/json\r\nConnection: close\r\n\r\n"); w.flush();
            BufferedReader r = new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
            String statusLine = r.readLine(), line;
            while ((line = r.readLine()) != null && !line.isEmpty()) {}
            StringBuilder body = new StringBuilder();
            while ((line = r.readLine()) != null) body.append(line).append('\n');
            if (parseStatusCode(statusLine) != 200) return false;
            return ClipboardSyncLoopbackAuth.proofMatches(token, challenge, new JSONObject(body.toString()).optString(ClipboardSyncLoopbackAuth.PROOF_FIELD, ""));
        } catch (Throwable ignored) { return false; }
    }

    private static Socket openSocket(int port, int timeoutMs) throws IOException {
        Socket s = new Socket(); s.connect(new InetSocketAddress(LOOPBACK_HOST, port), timeoutMs); s.setSoTimeout(timeoutMs); return s;
    }

    private static int parseStatusCode(String statusLine) {
        if (statusLine == null) return 0;
        String[] parts = statusLine.split(" ");
        try { return parts.length >= 2 ? Integer.parseInt(parts[1]) : 0; } catch (Throwable ignored) { return 0; }
    }
}
