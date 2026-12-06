/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.oauth;


import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Base64;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.NetworkResponse;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Locale;
import java.util.Objects;

import org.json.JSONException;
import org.json.JSONObject;

import app.mix.extension.syncforreddit.settings.SyncPreferences;
import app.morphe.extension.shared.Utils;

@SuppressWarnings("unused")
public final class OAuthClientSettings {
    private static final String PREFIX = "morphe_oauth_";
    private static final String[] FIELDS = {"client_id", "user_agent", "redirect_uri"};
    private static final String[] TITLES = {"Client ID", "User-Agent", "Redirect URI"};
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static volatile Configuration configuration;
    private static volatile Configuration loginConfiguration;

    public static String defaultClientId() {
        return "";
    }

    public static String defaultUserAgent() {
        return "";
    }

    public static String defaultRedirectUri() {
        return "";
    }

    private OAuthClientSettings() {
    }

    private static SharedPreferences preferences() {
        return SyncPreferences.global();
    }

    private static Configuration configuration() {
        Configuration current = configuration;
        if (current == null) {
            synchronized (OAuthClientSettings.class) {
                current = configuration;
                if (current == null) {
                    SharedPreferences prefs = preferences();
                    current = new Configuration(prefs.getString(PREFIX + FIELDS[0], defaultClientId()),
                            prefs.getString(PREFIX + FIELDS[1], defaultUserAgent()),
                            prefs.getString(PREFIX + FIELDS[2], defaultRedirectUri()));
                    configuration = current;
                }
            }
        }
        return current;
    }

    public static boolean enabled() {
        return false;
    }

    public static boolean isConfigured() {
        return configuration().valid();
    }

    public static String userAgent() {
        return configuration().userAgent;
    }

    public static String basicAuthorization() {
        return "Basic " + Base64.encodeToString((configuration().clientId + ':')
                .getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP);
    }

    public static String redirectUri() {
        Configuration current = loginConfiguration;
        if (current == null) current = configuration();
        return current.valid() ? current.redirectUri : "morphe-unconfigured://oauth-disabled";
    }

    public static boolean isRedirect(String value) {
        if (value == null || !isConfigured()) return false;
        Uri expected = Uri.parse(redirectUri());
        Uri actual = Uri.parse(value);
        String scheme = expected.getScheme();
        String host = expected.getHost();
        if (scheme == null || host == null) return false;
        // Reddit appends "#_" to OAuth redirects.
        String fragment = actual.getFragment();
        return actual.isHierarchical() && actual.getUserInfo() == null
                && (fragment == null || fragment.isEmpty() || "_".equals(fragment))
                && scheme.equalsIgnoreCase(actual.getScheme())
                && host.equalsIgnoreCase(actual.getHost())
                && expected.getPort() == actual.getPort()
                && Objects.equals(expected.getEncodedPath(), actual.getEncodedPath());
    }

    public static void endLoginFor(Object fragment) {
        if (loginFragmentClass().isInstance(fragment)) loginConfiguration = null;
    }

    public static Class<?> loginFragmentClass() {
        return Object.class;
    }

    public static boolean allowsRefreshToken(String token) {
        return isConfigured() && configuration().clientId.equals(
                preferences().getString(PREFIX + "token_" + digest(token), ""));
    }

    public static void rememberRefreshToken(String token) {
        if (token == null || token.isEmpty() || !isConfigured()) return;
        preferences().edit()
                .putString(PREFIX + "token_" + digest(token), configuration().clientId)
                .apply();
    }

    public static void recordTokenResponse(Request<?> request, NetworkResponse response) {
        if (response.statusCode != 200) return;
        try {
            org.json.JSONObject json = new org.json.JSONObject(new String(response.data, StandardCharsets.UTF_8));
            String token = json.optString("refresh_token", "");
            if (token.isEmpty()) {
                byte[] body = request.getBody();
                String payload = body == null ? "" : new String(body, StandardCharsets.UTF_8);
                String prefix = "grant_type=refresh_token&refresh_token=";
                if (payload.startsWith(prefix)) token = payload.substring(prefix.length());
            }
            if (!token.isEmpty() && !json.optString("access_token", "").isEmpty()) {
                preferences().edit().putString(PREFIX + "token_" + digest(token), configuration().clientId).apply();
            }
        } catch (org.json.JSONException | AuthFailureError ignored) {
            // Sync's parser delivers the malformed-response error.
        }
    }

    public static String authorizeUrl(String state, String scopes) {
        if (!isConfigured()) {
            toast("Configure Spoof client in Morphe Settings first");
            return "about:blank";
        }
        Configuration current = configuration();
        loginConfiguration = current;
        return new Uri.Builder().scheme("https").authority("www.reddit.com")
                .path("api/v1/authorize.compact")
                .appendQueryParameter("client_id", current.clientId)
                .appendQueryParameter("response_type", "code")
                .appendQueryParameter("state", state)
                .appendQueryParameter("redirect_uri", current.redirectUri)
                .appendQueryParameter("duration", "permanent")
                .appendQueryParameter("scope", scopes).build().toString();
    }

    public static String tokenCacheKey(Request<?> request) {
        try {
            byte[] body = request.getBody();
            String payload = body == null ? "" : new String(body, StandardCharsets.UTF_8);
            Configuration current = configuration();
            return request.getUrl() + "#morphe:" + digest(current.clientId + '\n' + current.userAgent + '\n' + payload);
        } catch (AuthFailureError exception) {
            return request.getUrl() + "#morphe:unconfigured";
        }
    }

    public static boolean isStoredKey(String key) {
        return key != null && key.startsWith(PREFIX);
    }

    public static void addToBackup(JSONObject backup) throws JSONException {
        SharedPreferences prefs = preferences();
        for (String field : FIELDS) {
            String key = PREFIX + field;
            if (prefs.contains(key)) backup.put(key, prefs.getString(key, ""));
        }
    }

    public static void restoreFromBackup(JSONObject backup) throws JSONException {
        SharedPreferences.Editor editor = preferences().edit();
        boolean changed = false;
        for (String field : FIELDS) {
            String key = PREFIX + field;
            if (!backup.has(key) || backup.isNull(key)) continue;
            editor.putString(key, backup.getString(key)).remove(PREFIX + "draft_" + field);
            changed = true;
        }
        if (changed) {
            editor.apply();
            configuration = null;
        }
    }

    public static void resetStoredSettings() {
        SharedPreferences.Editor editor = preferences().edit();
        for (String field : FIELDS) {
            editor.remove(PREFIX + field).remove(PREFIX + "draft_" + field);
        }
        editor.apply();
        configuration = null;
    }

    public static String title(int field) {
        return TITLES[field];
    }

    public static String draft(int field) {
        return preferences().getString(PREFIX + "draft_" + FIELDS[field],
                preferences().getString(PREFIX + FIELDS[field],
                        field == 0 ? defaultClientId() : field == 1 ? defaultUserAgent() : defaultRedirectUri()));
    }

    public static void saveDraft(int field, String value) {
        preferences().edit().putString(PREFIX + "draft_" + FIELDS[field], value.trim()).apply();
    }

    public static String summary(int field) {
        String value = draft(field);
        String saved = switch (field) {
            case 0 -> configuration().clientId;
            case 1 -> configuration().userAgent;
            default -> configuration().redirectUri;
        };
        String summary = value.isEmpty() ? "Not configured" : value;
        return value.equals(saved) ? summary : "Unsaved · " + summary;
    }

    public static void apply() {
        Configuration next = new Configuration(draft(0), draft(1), draft(2));
        String error = next.validationError();
        if (error != null) {
            toast(error);
            return;
        }
        if (loginConfiguration != null) {
            toast("Finish or close the login screen before saving");
            return;
        }
        boolean clientChanged = !configuration().clientId.equals(next.clientId);
        String restoredToken = clientChanged ? savedAccountToken(next.clientId) : null;
        String message = clientChanged && restoredToken == null
                ? "Saved. Sign in again with your configured client" : "Saved";
        SharedPreferences.Editor editor = preferences().edit();
        editor.putString(PREFIX + FIELDS[0], next.clientId)
                .putString(PREFIX + FIELDS[1], next.userAgent)
                .putString(PREFIX + FIELDS[2], next.redirectUri);
        if (clientChanged) {
            if (restoredToken == null) editor.remove("refresh_token");
            else editor.putString("refresh_token", restoredToken);
        }
        if (!editor.commit()) {
            toast("Could not save OAuth settings");
            return;
        }
        configuration = next;
        if (clientChanged) updateCachedRefreshToken(restoredToken);
        toast(message);
    }

    private static String savedAccountToken(String clientId) {
        String username = preferences().getString("username", null);
        if (username == null || "Logged out".equals(username)) return null;
        try (Cursor cursor = Utils.getContext().getContentResolver().query(accountsUri(),
                new String[]{"account_refresh_token"}, "account_name = ? COLLATE NOCASE",
                new String[]{username}, null)) {
            if (cursor == null || !cursor.moveToFirst()) return null;
            String token = cursor.getString(0);
            return token != null && !token.isEmpty()
                    && clientId.equals(preferences().getString(PREFIX + "token_" + digest(token), ""))
                    ? token : null;
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    public static Uri accountsUri() {
        throw new UnsupportedOperationException();
    }

    public static void updateCachedRefreshToken(String token) {
        throw new UnsupportedOperationException();
    }

    private static void toast(String message) {
        MAIN.post(() -> Toast.makeText(Utils.getContext(), message, Toast.LENGTH_LONG).show());
    }

    private static String digest(String value) {
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder result = new StringBuilder(bytes.length * 2);
            for (byte item : bytes) result.append(String.format(Locale.ROOT, "%02x", item & 255));
            return result.toString();
        } catch (java.security.NoSuchAlgorithmException impossible) {
            throw new AssertionError(impossible);
        }
    }

    private static final class Configuration {
        final String clientId;
        final String userAgent;
        final String redirectUri;
        final String error;

        Configuration(String clientId, String userAgent, String redirectUri) {
            this.clientId = clientId;
            this.userAgent = userAgent;
            this.redirectUri = redirectUri;
            this.error = validate();
        }

        boolean valid() {
            return error == null;
        }

        String validationError() {
            return error;
        }

        private String validate() {
            if (!clientId.matches("[A-Za-z0-9_-]+")) return "Enter a valid client ID";
            if (userAgent.isEmpty()) return "Enter a User-Agent";
            for (int i = 0; i < userAgent.length(); i++) {
                char character = userAgent.charAt(i);
                if (character < 32 || character > 126) return "User-Agent must contain printable ASCII only";
            }
            Uri uri = Uri.parse(redirectUri);
            if (uri.getScheme() == null || !uri.isHierarchical() || uri.getHost() == null
                    || uri.getFragment() != null || uri.getQuery() != null || uri.getUserInfo() != null
                    || "javascript".equalsIgnoreCase(uri.getScheme())
                    || "file".equalsIgnoreCase(uri.getScheme())
                    || redirectUri.matches(".*\\s.*")) return "Enter a valid redirect URI";
            return null;
        }
    }
}
