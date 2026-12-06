package app.voidhack.extension.applemusic.discord;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.widget.Toast;

import app.voidhack.extension.applemusic.library.DiscordSettings;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.List;

public final class DiscordLoginActivity extends Activity {
    private static final String CALLBACK = ":/authorize/callback";
    private static final String TABS = "android.support.customtabs.action.CustomTabsService";
    private static final int LOGIN = 1;
    private static final SecureRandom RANDOM = new SecureRandom();
    private String launchedState;

    public static void open(Activity activity) {
        activity.startActivity(new Intent(activity, DiscordLoginActivity.class));
    }

    private DiscordSecrets transaction() { return new DiscordSecrets(this, "login"); }

    private String id() {
        return DiscordSettings.applicationId(DiscordSettings.preferences(this), DiscordSettings.defaultId(this));
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        Intent intent = getIntent();
        if (Intent.ACTION_VIEW.equals(intent.getAction())) {
            complete(intent.getData());
        } else if (!getClass().getName().equals(intent.getComponent().getClassName())) {
            finish();
        } else if (state == null) begin();
        else launchedState = state.getString("oauth_state");
    }

    private void begin() {
        String id = id();
        if (!DiscordSettings.usesOAuth(DiscordSettings.preferences(this))) { finish(); return; }
        String scheme = "discord-" + id;
        String redirect = scheme + CALLBACK;
        try {
            String provider = authTabProvider();
            if (provider == null && !id.equals(DiscordSettings.defaultId(this))) {
                problem(id, "browser_needed");
                return;
            }
            String verifier = random(), state = random();
            launchedState = state;
            String challenge = encode(MessageDigest.getInstance("SHA-256").digest(verifier.getBytes(StandardCharsets.US_ASCII)));
            transaction().write(new JSONObject().put("id", id).put("state", state).put("verifier", verifier)
                    .put("expires", System.currentTimeMillis() + 600_000));
            DiscordOAuth.get(this).note(id, null);
            Uri url = Uri.parse("https://discord.com/oauth2/authorize").buildUpon()
                    .appendQueryParameter("client_id", id).appendQueryParameter("response_type", "code")
                    .appendQueryParameter("scope", "openid sdk.social_layer_presence")
                    .appendQueryParameter("redirect_uri", redirect).appendQueryParameter("state", state)
                    .appendQueryParameter("code_challenge_method", "S256").appendQueryParameter("code_challenge", challenge)
                    .build();
            Intent browser = new Intent(Intent.ACTION_VIEW, url);
            if (provider == null) {
                startActivity(browser);
                finish();
            } else {
                Bundle extras = new Bundle();
                extras.putBinder("android.support.customtabs.extra.SESSION", null);
                browser.putExtras(extras).setPackage(provider)
                        .putExtra("androidx.browser.auth.extra.LAUNCH_AUTH_TAB", true)
                        .putExtra("androidx.browser.auth.extra.REDIRECT_SCHEME", scheme);
                startActivityForResult(browser, LOGIN);
            }
        } catch (IOException | JSONException | NoSuchAlgorithmException | RuntimeException error) {
            problem(id, "link_failed");
        }
    }

    private String authTabProvider() {
        PackageManager pm = getPackageManager();
        ResolveInfo preferred = pm.resolveActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://example.org")),
                PackageManager.MATCH_DEFAULT_ONLY);
        String browser = preferred == null ? null : preferred.activityInfo.packageName;
        List<ResolveInfo> services = pm.queryIntentServices(new Intent(TABS), PackageManager.GET_RESOLVED_FILTER);
        String first = null;
        for (ResolveInfo info : services) {
            if (info.filter == null || !info.filter.hasCategory("androidx.browser.auth.category.AuthTab")) continue;
            String name = info.serviceInfo.packageName;
            if (name.equals(browser)) return name;
            if (first == null) first = name;
        }
        return first;
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request == LOGIN && result == RESULT_OK && data != null) complete(data.getData());
        else {
            try {
                if (launchedState != null && launchedState.equals(transaction().read().optString("state")))
                    transaction().write(new JSONObject());
            } catch (IOException ignored) {}
            finish();
        }
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putString("oauth_state", launchedState);
    }

    private void complete(Uri uri) {
        String id = id();
        try {
            SharedPreferences prefs = DiscordSettings.preferences(this);
            if (uri == null || !uri.isHierarchical() || !DiscordSettings.usesOAuth(prefs)
                    || !("discord-" + id).equals(uri.getScheme()) || uri.getEncodedAuthority() != null
                    || !"/authorize/callback".equals(uri.getEncodedPath()) || uri.getFragment() != null) return;
            JSONObject pending = transaction().read();
            if (!id.equals(pending.optString("id")) || pending.optLong("expires") < System.currentTimeMillis()
                    || !pending.getString("state").equals(uri.getQueryParameter("state"))) return;
            String issuer = uri.getQueryParameter("iss");
            if (issuer != null && !"https://discord.com".equals(issuer)) return;
            transaction().write(new JSONObject());
            String error = uri.getQueryParameter("error");
            if (error != null) {
                problem(id, authorizationError(error));
                return;
            }
            String code = uri.getQueryParameter("code");
            if (code == null || code.isEmpty()) {
                problem(id, "missing_code");
                return;
            }
            DiscordOAuth.get(this).exchange(id, code, pending.getString("verifier"), "discord-" + id + CALLBACK);
        } catch (IOException | JSONException | RuntimeException error) {
            problem(id, "link_failed");
        } finally { finish(); }
    }

    private static String authorizationError(String error) {
        switch (error) {
            case "access_denied":
            case "invalid_scope":
            case "invalid_request":
            case "unauthorized_client":
            case "invalid_client":
                return error;
            case "server_error":
            case "temporarily_unavailable":
                return "authorization_unavailable";
            default:
                return "not_authorized";
        }
    }

    private void problem(String id, String key) {
        DiscordOAuth.get(this).note(id, key);
        Toast.makeText(this, DiscordSettings.text(this, key), Toast.LENGTH_LONG).show();
        finish();
    }

    private static String random() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return encode(bytes);
    }

    private static String encode(byte[] bytes) {
        return Base64.encodeToString(bytes, Base64.URL_SAFE | Base64.NO_WRAP | Base64.NO_PADDING);
    }
}
