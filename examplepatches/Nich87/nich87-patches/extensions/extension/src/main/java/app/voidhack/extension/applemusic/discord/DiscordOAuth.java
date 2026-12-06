package app.voidhack.extension.applemusic.discord;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.SystemClock;

import app.voidhack.extension.applemusic.library.DiscordSettings;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.Objects;

/** OAuth access, refresh and headless-session mutations share a single worker. */
public final class DiscordOAuth {
    private static final String LINKED = "oauth_linked_id";
    private static final String STATUS = "oauth_status";
    private static final String STATUS_ID = "oauth_status_id";
    private static final long RENEW_MS = 10 * 60_000L;
    private static final long SESSION_MS = 20 * 60_000L;
    private static DiscordOAuth instance;

    private final Context context;
    private final SharedPreferences prefs;
    private final DiscordSecrets secrets;
    private final Handler worker;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final Runnable publish = this::publish;
    private String desiredId, desired, sent;
    private long nextWrite, renewAt;
    private long retryMs = 2000;

    private DiscordOAuth(Context context) {
        this.context = context;
        prefs = DiscordSettings.preferences(context);
        secrets = new DiscordSecrets(context, "account");
        HandlerThread thread = new HandlerThread("AppleMusicDiscordOAuth");
        thread.start();
        worker = new Handler(thread.getLooper());
    }

    public static synchronized DiscordOAuth get(Context context) {
        if (instance == null) instance = new DiscordOAuth(context.getApplicationContext());
        return instance;
    }

    public static boolean linked(SharedPreferences prefs, String id) { return id.equals(prefs.getString(LINKED, "")); }
    public static String status(SharedPreferences prefs, String id) {
        return id.equals(prefs.getString(STATUS_ID, "")) ? prefs.getString(STATUS, null) : null;
    }

    void note(String id, String status) {
        if (Objects.equals(status(prefs, id), status)) return;
        prefs.edit().putString(STATUS_ID, id).putString(STATUS, status).apply();
        main.post(DiscordSettings::invalidate);
    }

    private String selectedId() {
        return DiscordSettings.applicationId(prefs, DiscordSettings.defaultId(context));
    }

    void exchange(String id, String code, String verifier, String redirect) {
        worker.post(() -> {
            if (!id.equals(selectedId()) || !DiscordSettings.usesOAuth(prefs)) return;
            try {
                JSONObject response = DiscordHttp.token("grant_type", "authorization_code", "client_id", id,
                        "code", code, "code_verifier", verifier, "redirect_uri", redirect);
                if (!id.equals(selectedId()) || !DiscordSettings.usesOAuth(prefs)) return;
                JSONObject grant = new JSONObject().put("id", id);
                applyToken(grant, response);
                clear(secrets.read());
                secrets.write(grant);
                prefs.edit().putString(LINKED, id).apply();
                sent = null;
                nextWrite = 0;
                note(id, "connected");
                main.post(DiscordSettings::invalidate);
                DiscordPresence.refreshSharing(context);
                publish();
            } catch (IOException | JSONException error) { note(id, "link_failed"); }
        });
    }

    public void unlink(String id) {
        worker.post(() -> {
            try {
                JSONObject grant = secrets.read();
                if (!id.equals(prefs.getString(LINKED, ""))) return;
                if (grant.length() == 0) { forget(id, null); return; }
                if (!id.equals(grant.getString("id"))) return;
                clear(grant);
                DiscordHttp.revoke(id, grant.optString("refresh", grant.getString("access")));
                forget(id, null);
            } catch (IOException | JSONException error) { note(id, "unlink_failed"); }
        });
    }

    private void forget(String id, String status) throws IOException {
        secrets.write(new JSONObject());
        prefs.edit().remove(LINKED).apply();
        sent = null;
        worker.removeCallbacks(publish);
        note(id, status);
        main.post(DiscordSettings::invalidate);
    }

    private static void applyToken(JSONObject grant, JSONObject response) throws JSONException {
        String access = response.getString("access_token");
        long ttl = response.getLong("expires_in");
        if (access.isEmpty() || ttl <= 0 || !"Bearer".equalsIgnoreCase(response.getString("token_type")))
            throw new JSONException("Invalid access token response");
        grant.put("access", access).put("expires", System.currentTimeMillis() + ttl * 1000L);
        if (response.has("refresh_token")) grant.put("refresh", response.getString("refresh_token"));
    }

    private String access(JSONObject grant) throws IOException, JSONException {
        if (System.currentTimeMillis() + 60_000 >= grant.optLong("expires")) {
            if (!grant.has("refresh")) throw new DiscordHttp.Failure(401, new JSONObject(), null);
            applyToken(grant, DiscordHttp.token("grant_type", "refresh_token", "client_id", grant.getString("id"),
                    "refresh_token", grant.getString("refresh")));
            secrets.write(grant);
        }
        return grant.getString("access");
    }

    void setActivity(String id, String activity) {
        worker.post(() -> {
            if (id.equals(desiredId) && Objects.equals(desired, activity)) return;
            desiredId = id;
            desired = activity;
            publish();
        });
    }

    private static void dropSession(JSONObject grant) {
        grant.remove("session");
        grant.remove("session_until");
    }

    private void clear(JSONObject grant) throws IOException, JSONException {
        if (!grant.has("session")) return;
        if (grant.optLong("session_until") > System.currentTimeMillis()) {
            try {
                DiscordHttp.session(access(grant), new JSONObject().put("token", grant.getString("session")), true);
            } catch (DiscordHttp.Failure error) {
                if (error.status != 404 && error.status != 401 && error.status != 403 && !error.invalidGrant) throw error;
            }
        }
        dropSession(grant);
        secrets.write(grant);
        sent = null;
    }

    private void later(long delay) {
        worker.removeCallbacks(publish);
        worker.postDelayed(publish, Math.max(1, delay));
    }

    private void publish() {
        worker.removeCallbacks(publish);
        String id = prefs.getString(LINKED, "");
        if (id.isEmpty()) return;
        try {
            JSONObject grant = secrets.read();
            if (!id.equals(grant.optString("id"))) { forget(id, "relink"); return; }
            if (desired == null || !id.equals(desiredId) || !id.equals(selectedId())
                    || !DiscordSettings.usesOAuth(prefs) || !DiscordSettings.sharing(prefs)) {
                clear(grant);
                return;
            }
            long now = SystemClock.elapsedRealtime();
            if (grant.optLong("session_until") <= System.currentTimeMillis()) dropSession(grant);
            if ("scope_error".equals(status(prefs, id))) return;
            long due = desired.equals(sent) && grant.has("session") ? renewAt : nextWrite;
            if (now < due) { later(due - now); return; }
            JSONObject body = new JSONObject().put("activities", new JSONArray().put(headlessActivity(id, desired)));
            if (grant.has("session")) body.put("token", grant.getString("session"));
            JSONObject response = DiscordHttp.session(access(grant), body, false);
            grant.put("session", response.getString("token")).put("session_until", System.currentTimeMillis() + SESSION_MS);
            secrets.write(grant);
            sent = desired;
            nextWrite = SystemClock.elapsedRealtime() + 4000;
            renewAt = SystemClock.elapsedRealtime() + RENEW_MS;
            retryMs = 2000;
            note(id, "connected");
            later(RENEW_MS);
        } catch (DiscordHttp.Failure error) {
            if (error.invalidGrant || error.status == 401) {
                try { forget(id, "relink"); } catch (IOException ignored) { note(id, "link_failed"); }
            } else if (error.status == 403) {
                note(id, "scope_error");
            } else if (error.status == 404) {
                try {
                    JSONObject grant = secrets.read();
                    boolean hadSession = grant.has("session");
                    dropSession(grant);
                    secrets.write(grant);
                    sent = null;
                    if (hadSession) later(2000);
                    else note(id, "publish_failed:" + error.diagnostic);
                } catch (IOException ignored) { note(id, "publish_failed"); }
            } else if (error.status == 400) {
                note(id, "publish_failed:" + error.diagnostic);
            } else retry(id, error.retryMs, "publish_failed:" + error.diagnostic);
        } catch (IOException error) { retry(id, 0, "publish_failed"); }
        catch (JSONException error) { retry(id, 0, "publish_invalid_data"); }
    }

    private void retry(String id, long minimum, String status) {
        note(id, status);
        nextWrite = SystemClock.elapsedRealtime() + Math.max(minimum, retryMs);
        later(Math.max(minimum, retryMs));
        retryMs = Math.min(60_000, retryMs * 2);
    }

    static JSONObject headlessActivity(String id, String ipc) throws JSONException {
        JSONObject activity = new JSONObject(ipc).put("application_id", id).put("platform", "android");
        JSONObject timestamps = activity.optJSONObject("timestamps");
        if (timestamps != null) {
            for (String key : new String[]{"start", "end"}) {
                if (timestamps.has(key)) timestamps.put(key, timestamps.getLong(key) * 1000L);
            }
        }
        return activity;
    }
}
