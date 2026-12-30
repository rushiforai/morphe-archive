package app.morphe.extension.syncforreddit.ui.aipatterns;

import android.content.Context;
import android.util.Base64;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;

import app.morphe.extension.syncforreddit.settings.PrivateSettings;

/**
 * Asks an online service whether a picture was made with AI: OpenAI's content provenance check,
 * or Google Cloud's Verify AI. Both are paid for by the reader's own account, and both are only
 * asked where the reader chose them, since the picture is uploaded to do it.
 *
 * <p><b>OpenAI</b> takes the file as a multipart upload with an API key and answers, for a
 * picture, whether it found OpenAI's C2PA credentials and its SynthID watermark. It knows only
 * OpenAI's own pictures.
 *
 * <p><b>Google</b> wants a Google Cloud project allowed onto Verify AI, and an OAuth token, not
 * an API key: a service account's JSON key is pasted in, and the token is made from it here, a
 * JWT signed with the account's key and swapped for a token, as Google's libraries would. It
 * answers with a likelihood from VERY_LOW to VERY_HIGH, and any C2PA credentials it read.
 */
final class OnlineCheck {

    static final String OPENAI = "openai";
    static final String GOOGLE = "google";

    /** The keys, in a file of our own that no backup reads. */
    static final String OPENAI_KEY = "sync_up_ai_openai_key";
    static final String GOOGLE_ACCOUNT = "sync_up_ai_google_account";

    private static final int TIMEOUT_MS = 30_000;

    /** Google's token, kept until shortly before it runs out. */
    private static String token;
    private static long tokenUntil;
    private static String tokenFor;

    /** What a service said. */
    static final class Verdict {
        final boolean found;
        /** A short line for the panel's row. */
        final String says;
        /** A sentence or two for the dialog. */
        final String detail;

        Verdict(boolean found, String says, String detail) {
            this.found = found;
            this.says = says;
            this.detail = detail;
        }
    }

    private OnlineCheck() {}

    /** The service's name, as the reader sees it. */
    static String named(String service) {
        return GOOGLE.equals(service) ? "Google" : "OpenAI";
    }

    /** Whether the service has what it needs to be asked. */
    static boolean ready(Context context, String service) {
        if (OPENAI.equals(service)) return !PrivateSettings.text(context, OPENAI_KEY).isEmpty();
        if (GOOGLE.equals(service)) {
            return !PrivateSettings.text(context, GOOGLE_ACCOUNT).isEmpty();
        }
        return false;
    }

    /** Asks the service about a picture. */
    static Verdict ask(Context context, String service, byte[] picture, String mime)
            throws IOException {
        return GOOGLE.equals(service)
                ? google(context, picture, mime)
                : openai(context, picture, mime);
    }

    // ---------------------------------------------------------------------------------------
    // OpenAI

    private static Verdict openai(Context context, byte[] picture, String mime)
            throws IOException {
        String key = PrivateSettings.text(context, OPENAI_KEY).trim();
        if (key.isEmpty()) throw new Refused("no OpenAI API key is set");
        String boundary = "sync-up-" + Long.toHexString(System.nanoTime());
        ByteArrayOutputStream body = new ByteArrayOutputStream(picture.length + 512);
        String ending = mime.substring(mime.indexOf('/') + 1);
        body.write(("--" + boundary + "\r\n"
                + "Content-Disposition: form-data; name=\"file\"; filename=\"picture." + ending
                + "\"\r\nContent-Type: " + mime + "\r\n\r\n")
                .getBytes(StandardCharsets.UTF_8));
        body.write(picture);
        body.write(("\r\n--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));

        HttpURLConnection http = open("https://api.openai.com/v1/content_provenance_checks");
        http.setRequestProperty("Authorization", "Bearer " + key);
        http.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);
        JSONObject answer = send(http, body.toByteArray(), "OpenAI");

        JSONArray results = answer.optJSONArray("results");
        boolean c2pa = false, synthId = false;
        for (int i = 0; results != null && i < results.length(); i++) {
            JSONObject result = results.optJSONObject(i);
            if (result == null || !"detected".equals(result.optString("outcome"))) continue;
            if ("c2pa".equals(result.optString("type"))) c2pa = true;
            if ("synthid".equals(result.optString("type"))) synthId = true;
        }
        if (c2pa || synthId) {
            String what = synthId && c2pa ? "its SynthID watermark and its content credentials"
                    : synthId ? "its SynthID watermark" : "its content credentials";
            return new Verdict(true, "OpenAI: likely AI generated",
                    "OpenAI’s check found " + what + ", so this picture was made or "
                            + "edited with an OpenAI tool.");
        }
        return new Verdict(false, "OpenAI found no sign of its tools",
                "OpenAI’s check only knows pictures made with OpenAI’s own tools.");
    }

    // ---------------------------------------------------------------------------------------
    // Google

    private static Verdict google(Context context, byte[] picture, String mime)
            throws IOException {
        String account = PrivateSettings.text(context, GOOGLE_ACCOUNT).trim();
        if (account.isEmpty()) throw new Refused("no Google service account is set");
        JSONObject key;
        String project;
        try {
            key = new JSONObject(account);
            project = key.getString("project_id");
        } catch (Exception ex) {
            throw new Refused("the service account is not a JSON key file");
        }
        if (!mime.equals("image/jpeg") && !mime.equals("image/png")
                && !mime.equals("image/webp")) {
            throw new Refused("Google only checks JPEG, PNG, and WebP pictures");
        }
        String bearer = googleToken(key);
        HttpURLConnection http = open("https://aiplatform.googleapis.com/v1/projects/"
                + URLEncoder.encode(project, "UTF-8")
                + "/locations/global/publishers/google/models/ai-content-detection"
                + ":detectContent");
        http.setRequestProperty("Authorization", "Bearer " + bearer);
        http.setRequestProperty("X-Goog-User-Project", project);
        http.setRequestProperty("Content-Type", "application/json; charset=utf-8");
        String body;
        try {
            body = new JSONObject().put("content", new JSONObject().put("parts",
                    new JSONArray().put(new JSONObject().put("inlineData", new JSONObject()
                            .put("mimeType", mime)
                            .put("data", Base64.encodeToString(picture, Base64.NO_WRAP))))))
                    .toString();
        } catch (Exception ex) {
            throw new IOException(ex);
        }
        JSONObject answer = send(http, body.getBytes(StandardCharsets.UTF_8), "Google");

        String likelihood = answer.optString("aiGeneratedLikelihood", "");
        boolean made = false;
        JSONArray c2pa = answer.optJSONArray("c2pa");
        for (int i = 0; c2pa != null && i < c2pa.length(); i++) {
            JSONObject one = c2pa.optJSONObject(i);
            JSONObject manifest = one == null ? null : one.optJSONObject("manifest");
            if (manifest == null) continue;
            String types = String.valueOf(manifest.optJSONArray("creationTypes"))
                    + manifest.optJSONArray("actions");
            if (types.contains("GENAI_CREATION") || types.contains("USING_GENAI")) made = true;
        }
        String level = likelihood.replace("AI_GENERATED_LIKELIHOOD_UNSPECIFIED", "")
                .replace('_', ' ').toLowerCase(java.util.Locale.US);
        boolean likely = likelihood.equals("HIGH") || likelihood.equals("VERY_HIGH");
        if (likely || made) {
            return new Verdict(true, "Google: likely AI generated",
                    "Google’s Verify AI rated this picture’s chance of being made with "
                            + "AI as " + (level.isEmpty() ? "high" : level) + (made
                            ? ", and its content credentials say AI was used." : "."));
        }
        return new Verdict(false, level.isEmpty() ? "Google gave no answer"
                : "Google: " + level + " chance of AI",
                "Google’s Verify AI rated this picture’s chance of being made with AI as "
                        + (level.isEmpty() ? "unknown" : level) + ".");
    }

    /** An access token for the service account, made from its key and kept for an hour. */
    private static synchronized String googleToken(JSONObject key) throws IOException {
        String email = key.optString("client_email");
        if (token != null && email.equals(tokenFor) && System.currentTimeMillis() < tokenUntil) {
            return token;
        }
        String tokenUri = key.optString("token_uri", "https://oauth2.googleapis.com/token");
        long now = System.currentTimeMillis() / 1000;
        String assertion;
        try {
            String header = b64(new JSONObject().put("alg", "RS256").put("typ", "JWT")
                    .toString());
            String claims = b64(new JSONObject()
                    .put("iss", email)
                    .put("scope", "https://www.googleapis.com/auth/cloud-platform")
                    .put("aud", tokenUri)
                    .put("iat", now)
                    .put("exp", now + 3600)
                    .toString());
            String pem = key.getString("private_key")
                    .replaceAll("-----[A-Z ]+-----", "").replaceAll("\\s", "");
            PrivateKey signer = KeyFactory.getInstance("RSA").generatePrivate(
                    new PKCS8EncodedKeySpec(Base64.decode(pem, Base64.DEFAULT)));
            Signature signature = Signature.getInstance("SHA256withRSA");
            signature.initSign(signer);
            signature.update((header + "." + claims).getBytes(StandardCharsets.UTF_8));
            assertion = header + "." + claims + "."
                    + Base64.encodeToString(signature.sign(),
                    Base64.URL_SAFE | Base64.NO_WRAP | Base64.NO_PADDING);
        } catch (Exception ex) {
            throw new Refused("the service account's key could not be read");
        }
        HttpURLConnection http = open(tokenUri);
        http.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
        JSONObject answer = send(http, ("grant_type="
                + URLEncoder.encode("urn:ietf:params:oauth:grant-type:jwt-bearer", "UTF-8")
                + "&assertion=" + assertion).getBytes(StandardCharsets.UTF_8), "Google");
        token = answer.optString("access_token", null);
        if (token == null) throw new Refused("Google gave no access token");
        tokenFor = email;
        tokenUntil = System.currentTimeMillis()
                + Math.max(60, answer.optLong("expires_in", 3600) - 120) * 1000L;
        return token;
    }

    private static String b64(String text) {
        return Base64.encodeToString(text.getBytes(StandardCharsets.UTF_8),
                Base64.URL_SAFE | Base64.NO_WRAP | Base64.NO_PADDING);
    }

    // ---------------------------------------------------------------------------------------
    // Sending

    /** A refusal worth saying in the reader's words, such as a wrong key. */
    static final class Refused extends IOException {
        Refused(String why) {
            super(why);
        }
    }

    private static HttpURLConnection open(String address) throws IOException {
        HttpURLConnection http = (HttpURLConnection) new URL(address).openConnection();
        http.setConnectTimeout(TIMEOUT_MS);
        http.setReadTimeout(TIMEOUT_MS);
        http.setDoOutput(true);
        http.setRequestMethod("POST");
        return http;
    }

    private static JSONObject send(HttpURLConnection http, byte[] body, String who)
            throws IOException {
        try {
            http.setFixedLengthStreamingMode(body.length);
            try (OutputStream out = http.getOutputStream()) {
                out.write(body);
            }
            int code = http.getResponseCode();
            InputStream in = code < 400 ? http.getInputStream() : http.getErrorStream();
            String text = in == null ? "" : read(in);
            JSONObject answer;
            try {
                answer = text.isEmpty() ? new JSONObject() : new JSONObject(text);
            } catch (Exception ex) {
                answer = new JSONObject();
            }
            if (code >= 400) throw new Refused(why(code, answer, who));
            return answer;
        } finally {
            http.disconnect();
        }
    }

    /** What went wrong, in a few words a reader can act on. */
    private static String why(int code, JSONObject answer, String who) {
        String message = "";
        JSONObject error = answer.optJSONObject("error");
        if (error != null) message = error.optString("message", "");
        if (message.isEmpty()) message = answer.optString("error_description", "");
        switch (code) {
            case 401:
                return who + " refused the key";
            case 403:
                return "GOOGLE".equalsIgnoreCase(who)
                        ? "Google refused: the project may not be allowed onto Verify AI yet"
                        : who + " refused: " + shorten(message);
            case 404:
                return who + " said this account has no access to the check";
            case 429:
                return who + " says too many checks; try again later";
            default:
                return who + " answered " + code + (message.isEmpty() ? ""
                        : ": " + shorten(message));
        }
    }

    private static String shorten(String message) {
        return message.length() > 120 ? message.substring(0, 117) + "…" : message;
    }

    private static String read(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        for (int n; (n = in.read(buffer)) > 0; ) out.write(buffer, 0, n);
        return out.toString("UTF-8");
    }
}
