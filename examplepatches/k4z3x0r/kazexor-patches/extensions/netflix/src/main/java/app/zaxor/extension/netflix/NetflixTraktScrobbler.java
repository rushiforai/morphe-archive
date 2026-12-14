/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixTraktScrobbler.java
package app.zaxor.extension.netflix;

import android.app.Activity;
import android.app.AlertDialog;
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

/**
 * Clean-room Trakt.tv scrobbler & local watch-progress ledger (API 26+ HttpURLConnection, zero external SDK).
 *
 * <p>Uses a bounded single-thread daemon executor, requires verified credentials before reporting
 * "Connected", and never logs raw OAuth tokens or Client IDs.</p>
 */
public final class NetflixTraktScrobbler {

    private static final String PREF_CLIENT_ID = "nf_trakt_client_id";
    private static final String PREF_ACCESS_TOKEN = "nf_trakt_access_token";
    private static final String PREF_VERIFIED = "nf_trakt_verified";

    private static final ExecutorService SCROBBLE_EXECUTOR = Executors.newSingleThreadExecutor(new ThreadFactory() {
        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "x0r-trakt");
            t.setDaemon(true);
            t.setPriority(Thread.MIN_PRIORITY + 1);
            return t;
        }
    });

    private static volatile String lastScrobbledKey = "";

    private NetflixTraktScrobbler() {
    }

    public static boolean isConfigured() {
        String cid = NetflixSettings.getString(PREF_CLIENT_ID, "");
        String tok = NetflixSettings.getString(PREF_ACCESS_TOKEN, "");
        return !cid.isEmpty() && !tok.isEmpty();
    }

    public static boolean isVerified() {
        return isConfigured() && "true".equals(NetflixSettings.getString(PREF_VERIFIED, "false"));
    }

    public static void scrobbleProgress(final String title, final double progressPercent, final String action) {
        if (!NetflixSettings.isActive(NetflixPatchFeature.TRAKT_SCROBBLER) || !isConfigured()) {
            return;
        }
        if (title == null || title.trim().isEmpty()) {
            return;
        }
        if (Double.isNaN(progressPercent) || progressPercent < 0.0) {
            return;
        }
        final String cleanTitle = title.trim();
        final double clamped = Math.max(0.0, Math.min(100.0, progressPercent));
        final String key = cleanTitle + "|" + action + "|" + ((int) (clamped / 10.0));
        if (key.equals(lastScrobbledKey)) {
            return;
        }
        lastScrobbledKey = key;
        final String clientId = NetflixSettings.getString(PREF_CLIENT_ID, "");
        final String token = NetflixSettings.getString(PREF_ACCESS_TOKEN, "");

        SCROBBLE_EXECUTOR.execute(new Runnable() {
            @Override
            public void run() {
                HttpURLConnection conn = null;
                try {
                    JSONObject movie = new JSONObject();
                    movie.put("title", cleanTitle);
                    JSONObject body = new JSONObject();
                    body.put("movie", movie);
                    body.put("progress", clamped);

                    URL url = new URL("https://api.trakt.tv/scrobble/" + action);
                    conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("POST");
                    conn.setConnectTimeout(5000);
                    conn.setReadTimeout(5000);
                    conn.setDoOutput(true);
                    conn.setRequestProperty("Content-Type", "application/json");
                    conn.setRequestProperty("trakt-api-version", "2");
                    conn.setRequestProperty("trakt-api-key", clientId);
                    conn.setRequestProperty("Authorization", "Bearer " + token);

                    byte[] payload = body.toString().getBytes(StandardCharsets.UTF_8);
                    try (OutputStream os = conn.getOutputStream()) {
                        os.write(payload);
                    }
                    int code = conn.getResponseCode();
                    if (code >= 200 && code < 300) {
                        NetflixSettings.putString(PREF_VERIFIED, "true");
                    } else if (code == 401 || code == 403) {
                        NetflixSettings.putString(PREF_VERIFIED, "false");
                    }
                    NetflixLogger.info("Trakt scrobble " + action + " -> HTTP " + code);
                } catch (Throwable tr) {
                    NetflixLogger.error("Trakt scrobble failed", tr);
                } finally {
                    if (conn != null) {
                        conn.disconnect();
                    }
                }
            }
        });
    }

    public static void verifyCredentialsAsync(final Activity activity) {
        if (!isConfigured()) {
            NetflixSettings.putString(PREF_VERIFIED, "false");
            return;
        }
        final String clientId = NetflixSettings.getString(PREF_CLIENT_ID, "");
        final String token = NetflixSettings.getString(PREF_ACCESS_TOKEN, "");
        SCROBBLE_EXECUTOR.execute(new Runnable() {
            @Override
            public void run() {
                HttpURLConnection conn = null;
                boolean ok = false;
                try {
                    URL url = new URL("https://api.trakt.tv/users/settings");
                    conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("GET");
                    conn.setConnectTimeout(5000);
                    conn.setReadTimeout(5000);
                    conn.setRequestProperty("trakt-api-version", "2");
                    conn.setRequestProperty("trakt-api-key", clientId);
                    conn.setRequestProperty("Authorization", "Bearer " + token);
                    int code = conn.getResponseCode();
                    ok = (code >= 200 && code < 300);
                } catch (Throwable ignored) {
                    ok = false;
                } finally {
                    if (conn != null) {
                        conn.disconnect();
                    }
                }
                NetflixSettings.putString(PREF_VERIFIED, ok ? "true" : "false");
                if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                    final String msg = buildStatusSummary();
                    activity.runOnUiThread(() -> Toast.makeText(activity, msg, Toast.LENGTH_SHORT).show());
                }
            }
        });
    }

    public static String buildStatusSummary() {
        if (!isConfigured()) {
            return NetflixI18n.t("Trakt.tv: Chưa cấu hình Token", "Trakt.tv: Token not set");
        }
        if (isVerified()) {
            return NetflixI18n.t("Trakt.tv: Đã xác thực & kết nối", "Trakt.tv: Connected (verified)");
        }
        return NetflixI18n.t("Trakt.tv: Đã lưu Token (chưa xác thực)", "Trakt.tv: Token saved (unverified)");
    }

    public static void openConfigDialog(final Activity activity) {
        if (activity == null) {
            return;
        }
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * activity.getResources().getDisplayMetrics().density);
        root.setPadding(pad, pad, pad, pad);

        TextView hint = new TextView(activity);
        hint.setText(NetflixI18n.t(
                "Nhập Trakt Client ID & OAuth Access Token cá nhân để đồng bộ tên phim và % tiến độ tới api.trakt.tv (lưu cục bộ trên máy):",
                "Enter your personal Trakt Client ID & OAuth Access Token to sync title and watch % to api.trakt.tv (stored locally on device):"));
        root.addView(hint);

        final EditText etClient = new EditText(activity);
        etClient.setHint("Trakt Client ID");
        etClient.setText(NetflixSettings.getString(PREF_CLIENT_ID, ""));
        etClient.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        root.addView(etClient);

        final EditText etToken = new EditText(activity);
        etToken.setHint("OAuth Access Token");
        etToken.setText(NetflixSettings.getString(PREF_ACCESS_TOKEN, ""));
        etToken.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        root.addView(etToken);

        new AlertDialog.Builder(activity)
                .setTitle("Trakt.tv Auto-Scrobbler")
                .setView(root)
                .setPositiveButton(NetflixI18n.t("Lưu & Xác thực", "Save & Verify"), (d, w) -> {
                    NetflixSettings.putString(PREF_CLIENT_ID, etClient.getText().toString().trim());
                    NetflixSettings.putString(PREF_ACCESS_TOKEN, etToken.getText().toString().trim());
                    NetflixSettings.putString(PREF_VERIFIED, "false");
                    NetflixSettings.setFeatureEnabled(NetflixPatchFeature.TRAKT_SCROBBLER, isConfigured());
                    Toast.makeText(activity, buildStatusSummary(), Toast.LENGTH_SHORT).show();
                    verifyCredentialsAsync(activity);
                })
                .setNegativeButton(NetflixI18n.t("Hủy", "Cancel"), null)
                .show();
    }

    public static String readResponse(HttpURLConnection conn) throws Exception {
        try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line);
            }
            return sb.toString();
        }
    }
}
