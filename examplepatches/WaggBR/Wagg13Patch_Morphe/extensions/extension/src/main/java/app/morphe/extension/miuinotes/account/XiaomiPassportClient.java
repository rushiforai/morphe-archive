package app.morphe.extension.miuinotes.account;

import android.util.Log;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.List;
import java.util.Map;

/**
 * Exchanges the long-lived passToken for a per-service token, the way Xiaomi's web SSO does:
 * 1) GET /pass/serviceLogin?sid=..&_json=true with the passToken cookie -> ssecurity, nonce, location
 * 2) GET location&clientSign=base64(sha1("nonce=<nonce>&<ssecurity>")) -> Set-Cookie: serviceToken
 */
final class XiaomiPassportClient {
    private XiaomiPassportClient() {}

    private static final String LOGIN_URL = "https://account.xiaomi.com/pass/serviceLogin";
    private static final String JSON_PREFIX = "&&&START&&&";
    private static final String USER_AGENT =
            "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0 Mobile Safari/537.36";
    private static final int TIMEOUT_MS = 15_000;

    /** passToken is missing, expired or needs extra verification (captcha / 2FA): user must log in again. */
    @SuppressWarnings("serial")
    static final class NeedLoginException extends Exception {
        NeedLoginException(String message) {
            super(message);
        }
    }

    static final class Token {
        final String serviceToken;
        final String ssecurity;
        /** cUserId returned by the service endpoint, or "" when absent. */
        final String cUserId;
        /** New passToken when the server rotated it, or "". */
        final String passToken;

        Token(String serviceToken, String ssecurity, String cUserId, String passToken) {
            this.serviceToken = serviceToken;
            this.ssecurity = ssecurity;
            this.cUserId = cUserId;
            this.passToken = passToken;
        }

        /** Format the app parses (ExtendedAuthToken): "<serviceToken>,<ssecurity>". */
        String toAuthToken() {
            return serviceToken + "," + ssecurity;
        }
    }

    static Token fetchToken(String userId, String passToken, String deviceId, String sid)
            throws IOException, NeedLoginException {
        StringBuilder cookie = new StringBuilder("userId=").append(userId).append("; passToken=").append(passToken);
        if (deviceId != null && !deviceId.isEmpty()) cookie.append("; deviceId=").append(deviceId);

        String url = LOGIN_URL + "?sid=" + URLEncoder.encode(sid, "UTF-8") + "&_json=true";
        HttpURLConnection step1 = open(url, cookie.toString());
        String body = readBody(step1);
        step1.disconnect();

        JSONObject json = parseJson(body);
        int code = json.optInt("code", -1);
        String ssecurity = json.optString("ssecurity", "");
        String location = json.optString("location", "");
        Object nonceValue = json.opt("nonce");
        String nonce = nonceValue == null ? "" : String.valueOf(nonceValue);
        String rotated = json.optString("passToken", "");

        if (code != 0 || ssecurity.isEmpty() || location.isEmpty() || nonce.isEmpty()) {
            // Not logged in any more, or the account asks for extra verification (notificationUrl).
            Log.w(XiaomiAccounts.TAG, "serviceLogin sid=" + sid + " code=" + code
                    + " desc=" + json.optString("desc", "") + " hasNotification=" + json.has("notificationUrl"));
            throw new NeedLoginException("serviceLogin code " + code);
        }
        if (!location.startsWith("https://")) {
            throw new IOException("refusing non-https location");
        }

        String separator = location.contains("?") ? "&" : "?";
        String step2Url = location + separator + "clientSign=" + URLEncoder.encode(clientSign(nonce, ssecurity), "UTF-8");
        HttpURLConnection step2 = open(step2Url, null);
        step2.setInstanceFollowRedirects(false);
        step2.getResponseCode();
        Map<String, List<String>> headers = step2.getHeaderFields();
        step2.disconnect();

        String serviceToken = cookieValue(headers.get("Set-Cookie"), "serviceToken");
        if (serviceToken.isEmpty()) {
            throw new IOException("no serviceToken in response for sid=" + sid);
        }
        // cUserId is part of the serviceLogin JSON; the service cookie is only a fallback.
        String cUserId = json.optString("cUserId", "");
        if (cUserId.isEmpty()) cUserId = cookieValue(headers.get("Set-Cookie"), "cUserId");
        return new Token(serviceToken, ssecurity, cUserId, rotated);
    }

    static String clientSign(String nonce, String ssecurity) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-1")
                    .digest(("nonce=" + nonce + "&" + ssecurity).getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Value of the named cookie from Set-Cookie header lines, or "" when not present. */
    static String cookieValue(List<String> setCookieLines, String name) {
        if (setCookieLines == null) return "";
        String prefix = name + "=";
        for (String line : setCookieLines) {
            if (line == null || !line.startsWith(prefix)) continue;
            int end = line.indexOf(';');
            return (end < 0 ? line.substring(prefix.length()) : line.substring(prefix.length(), end)).trim();
        }
        return "";
    }

    /** The endpoint prefixes its JSON with "&&&START&&&". */
    static JSONObject parseJson(String body) throws IOException {
        String text = body.startsWith(JSON_PREFIX) ? body.substring(JSON_PREFIX.length()) : body;
        try {
            return new JSONObject(text);
        } catch (JSONException e) {
            throw new IOException("unexpected serviceLogin response");
        }
    }

    private static HttpURLConnection open(String url, String cookie) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setConnectTimeout(TIMEOUT_MS);
        connection.setReadTimeout(TIMEOUT_MS);
        connection.setRequestProperty("User-Agent", USER_AGENT);
        if (cookie != null) connection.setRequestProperty("Cookie", cookie);
        return connection;
    }

    private static String readBody(HttpURLConnection connection) throws IOException {
        int status = connection.getResponseCode();
        if (status != HttpURLConnection.HTTP_OK) throw new IOException("HTTP " + status);
        try (InputStream in = connection.getInputStream()) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            for (int n; (n = in.read(buffer)) > 0; ) out.write(buffer, 0, n);
            return out.toString("UTF-8");
        }
    }
}
