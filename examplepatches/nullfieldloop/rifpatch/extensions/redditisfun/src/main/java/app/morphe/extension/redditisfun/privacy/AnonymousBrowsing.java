/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE and NOTICE).
 */

package app.morphe.extension.redditisfun.privacy;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentProviderOperation;
import android.content.ContentProviderResult;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.util.Log;
import android.util.TypedValue;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.morphe.extension.shared.settings.OAuthSettings;
import app.morphe.extension.shared.settings.PatchSettings;
import okhttp3.HttpUrl;
import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Anonymous browsing mode + 3-dots Subreddit Search:
 * - Uses a userless Reddit OAuth installed_client token (device_id=DO_NOT_TRACK_THIS_DEVICE)
 *   on oauth.reddit.com, strips cookies, and blocks write actions.
 * - Suppresses RIF's REMEMBER_VISITED_SUBREDDITS / REMEMBER_NSFW_SUBREDDITS / history prefs
 *   and ContentProvider writes while Anonymous browsing is enabled.
 * - Adds a "Search subreddits" dialog to the 3-dots menu that lists matching subreddits.
 */
public final class AnonymousBrowsing implements Interceptor {
    public static final String PREF_KEY = "morphe_patch_anonymous_browsing";
    private static final String PREF_SUBREDDIT_SEARCH_NSFW = "morphe_subreddit_search_include_nsfw";
    private static final String TAG = "RifpatchAnon";
    private static final int MENU_ANON_ID = 0x7f0f9901;
    private static final String MENU_SUBREDDIT_SEARCH_ENTRY = "morphe_menu_search_subreddits";
    private static final String TOKEN_URL = "https://www.reddit.com/api/v1/access_token";
    private static final byte[] TOKEN_BODY =
            "grant_type=https://oauth.reddit.com/grants/installed_client&device_id=DO_NOT_TRACK_THIS_DEVICE"
                    .getBytes(StandardCharsets.UTF_8);
    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");
    private static final Set<String> SUPPRESSED_PREFS = new HashSet<>(Arrays.asList(
            "REMEMBER_VISITED_SUBREDDITS",
            "REMEMBER_NSFW_SUBREDDITS",
            "SAVE_NSFW_HISTORY",
            "REDDIT_VISITED_ENABLED",
            "SAVE_HISTORY"
    ));

    private static final Object TOKEN_LOCK = new Object();
    private static volatile String cachedToken;
    private static volatile long tokenExpiresAtMs;
    private static final ExecutorService SEARCH_EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    public static boolean isEnabled() {
        return PatchSettings.isEnabled(PREF_KEY, false);
    }

    public static boolean readBoolean(SharedPreferences prefs, String key, boolean defValue) {
        if (key != null && SUPPRESSED_PREFS.contains(key) && isEnabled()) {
            return false;
        }
        return prefs.getBoolean(key, defValue);
    }

    public static boolean shouldSuppressInsert(Uri uri) {
        if (!isEnabled() || uri == null) return false;
        String authority = uri.getAuthority();
        if (authority == null) return false;
        return authority.endsWith(".urihistoryprovider") || authority.endsWith(".redditprovider");
    }

    public static ContentProviderResult[] suppressBatchIfNeeded(ArrayList<ContentProviderOperation> operations) {
        if (!isEnabled() || operations == null || operations.isEmpty()) return null;
        for (ContentProviderOperation op : operations) {
            if (op != null && shouldSuppressInsert(op.getUri())) {
                return new ContentProviderResult[operations.size()];
            }
        }
        return null;
    }

    public static void clearToken() {
        synchronized (TOKEN_LOCK) {
            cachedToken = null;
            tokenExpiresAtMs = 0L;
        }
    }

    public static void onPrepareOptionsMenu(Menu menu) {
        if (menu == null) return;
        MenuItem anonItem = menu.findItem(MENU_ANON_ID);
        if (anonItem == null) {
            anonItem = menu.add(Menu.NONE, MENU_ANON_ID, Menu.NONE, "Anonymous browsing");
            anonItem.setCheckable(true);
            anonItem.setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        }
        anonItem.setChecked(isEnabled());
    }

    private static boolean isSubredditSearchItem(Activity activity, MenuItem item) {
        int id = item.getItemId();
        if (id == 0 || id == MENU_ANON_ID) return false;
        try {
            return MENU_SUBREDDIT_SEARCH_ENTRY.equals(activity.getResources().getResourceEntryName(id));
        } catch (Resources.NotFoundException ignored) {
            return false;
        }
    }

    public static boolean onOptionsItemSelected(Activity activity, MenuItem item) {
        if (item == null) return false;
        if (isSubredditSearchItem(activity, item)) {
            showSubredditSearchDialog(activity);
            return true;
        }
        if (item.getItemId() != MENU_ANON_ID) return false;
        boolean next = !isEnabled();
        PatchSettings.preferences(activity).edit().putBoolean(PREF_KEY, next).apply();
        if (!next) {
            clearToken();
        }
        item.setChecked(next);
        Toast.makeText(
                activity,
                next ? "Anonymous browsing enabled" : "Anonymous browsing disabled",
                Toast.LENGTH_SHORT
        ).show();
        return true;
    }

    private static void showSubredditSearchDialog(Activity activity) {
        int padH = Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 20, activity.getResources().getDisplayMetrics()));
        int padV = Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 8, activity.getResources().getDisplayMetrics()));

        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(padH, padV, padH, 0);

        EditText input = new EditText(activity);
        input.setHint("Subreddit name or topic...");
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setSingleLine(true);
        container.addView(input);

        SharedPreferences prefs = PatchSettings.preferences(activity);
        CheckBox nsfwCheck = new CheckBox(activity);
        nsfwCheck.setText("include NSFW results");
        nsfwCheck.setChecked(prefs.getBoolean(PREF_SUBREDDIT_SEARCH_NSFW, false));
        nsfwCheck.setOnCheckedChangeListener((buttonView, isChecked) ->
                prefs.edit().putBoolean(PREF_SUBREDDIT_SEARCH_NSFW, isChecked).apply());
        LinearLayout.LayoutParams cbLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        cbLp.topMargin = padV;
        nsfwCheck.setLayoutParams(cbLp);
        container.addView(nsfwCheck);

        new AlertDialog.Builder(activity)
                .setTitle("Search subreddits")
                .setView(container)
                .setPositiveButton("SEARCH", (d, w) -> {
                    String query = input.getText() == null ? "" : input.getText().toString().trim();
                    if (!query.isEmpty()) {
                        Intent intent = new Intent(activity, SubredditSearchActivity.class);
                        intent.putExtra(SubredditSearchActivity.EXTRA_QUERY, query);
                        intent.putExtra(SubredditSearchActivity.EXTRA_INCLUDE_NSFW, nsfwCheck.isChecked());
                        activity.startActivity(intent);
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    static String getAnonymousToken(String fallbackUserAgent) throws IOException {
        long now = System.currentTimeMillis();
        String token = cachedToken;
        if (token != null && now < tokenExpiresAtMs) {
            return token;
        }
        synchronized (TOKEN_LOCK) {
            now = System.currentTimeMillis();
            if (cachedToken != null && now < tokenExpiresAtMs) {
                return cachedToken;
            }
            HttpURLConnection conn = (HttpURLConnection) new URL(TOKEN_URL).openConnection();
            try {
                conn.setRequestMethod("POST");
                conn.setConnectTimeout(15_000);
                conn.setReadTimeout(15_000);
                conn.setDoOutput(true);
                conn.setRequestProperty("Authorization", OAuthSettings.getConfiguredBasicAuthorization());
                String userAgent = OAuthSettings.getConfiguredUserAgent();
                if (userAgent == null || userAgent.isEmpty()) {
                    userAgent = fallbackUserAgent;
                }
                if (userAgent != null && !userAgent.isEmpty()) {
                    conn.setRequestProperty("User-Agent", userAgent);
                }
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
                try (OutputStream out = conn.getOutputStream()) {
                    out.write(TOKEN_BODY);
                }
                int code = conn.getResponseCode();
                InputStream stream = code >= 200 && code < 300 ? conn.getInputStream() : conn.getErrorStream();
                String body = readStream(stream);
                if (code < 200 || code >= 300) {
                    throw new IOException("Anonymous OAuth token request failed with HTTP " + code);
                }
                JSONObject json = new JSONObject(body);
                String accessToken = json.optString("access_token", "");
                long expiresIn = json.optLong("expires_in", 3600L);
                if (accessToken.isEmpty()) {
                    throw new IOException("Anonymous OAuth response missing access_token");
                }
                cachedToken = accessToken;
                tokenExpiresAtMs = System.currentTimeMillis() + Math.max(60L, expiresIn - 60L) * 1000L;
                return accessToken;
            } catch (IOException e) {
                throw e;
            } catch (Exception e) {
                throw new IOException("Failed to parse anonymous OAuth token", e);
            } finally {
                conn.disconnect();
            }
        }
    }

    static String readStream(InputStream in) throws IOException {
        if (in == null) return "";
        try (InputStream stream = in; ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buf = new byte[4096];
            int n;
            while ((n = stream.read(buf)) != -1) {
                out.write(buf, 0, n);
            }
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request request = chain.request();
        if (!isEnabled()) {
            return chain.proceed(request);
        }

        HttpUrl url = request.url();
        String host = url.host();
        boolean isReddit = "reddit.com".equals(host) || host.endsWith(".reddit.com");
        if (!isReddit) {
            return chain.proceed(request);
        }

        String method = request.method();
        if (!"GET".equalsIgnoreCase(method) && !"HEAD".equalsIgnoreCase(method)) {
            return new Response.Builder()
                    .request(request)
                    .protocol(Protocol.HTTP_1_1)
                    .code(403)
                    .message("Forbidden")
                    .body(ResponseBody.create(
                            "{\"message\":\"Disabled while Anonymous browsing is enabled.\",\"error\":403}",
                            JSON))
                    .build();
        }

        String token;
        try {
            token = getAnonymousToken(request.header("User-Agent"));
        } catch (IOException e) {
            Log.w(TAG, "Failed to obtain anonymous OAuth token", e);
            throw e;
        }

        Request anonRequest = buildAnonymousRequest(request, url, host, token);
        Response response = chain.proceed(anonRequest);
        if (response.code() == 401) {
            response.close();
            clearToken();
            String freshToken = getAnonymousToken(request.header("User-Agent"));
            return chain.proceed(buildAnonymousRequest(request, url, host, freshToken));
        }
        return response;
    }

    private static Request buildAnonymousRequest(Request request, HttpUrl url, String host, String token) {
        Request.Builder builder = request.newBuilder()
                .removeHeader("Cookie")
                .header("Authorization", "Bearer " + token);

        String userAgent = OAuthSettings.getConfiguredUserAgent();
        if (userAgent != null && !userAgent.isEmpty()) {
            builder.header("User-Agent", userAgent);
        }

        if ("www.reddit.com".equals(host) || "reddit.com".equals(host) || "api.reddit.com".equals(host)) {
            HttpUrl.Builder urlBuilder = url.newBuilder().host("oauth.reddit.com");
            String path = url.encodedPath();
            if (path.contains("/search") && url.queryParameter("include_over_18") == null) {
                urlBuilder.addQueryParameter("include_over_18", "on");
            }
            builder.url(urlBuilder.build());
        } else if ("oauth.reddit.com".equals(host)) {
            String path = url.encodedPath();
            if (path.contains("/search") && url.queryParameter("include_over_18") == null) {
                builder.url(url.newBuilder().addQueryParameter("include_over_18", "on").build());
            }
        }
        return builder.build();
    }
}
