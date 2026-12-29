package app.jumpjump.extension;

import android.app.Activity;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@SuppressWarnings({"unused", "deprecation"})
public final class VpnNotificationHelper {

    public static final int NOTIFICATION_ID = 1;
    public static final String CHANNEL_ID = "jj_vpn_status_ch";
    public static final String ACTION_STOP = "app.jumpjump.action.VPN_STOP";
    public static final String ACTION_RESTART = "app.jumpjump.action.VPN_RESTART";

    private static final String TAG = "JJ_NOTIF";
    private static final String MAIN_ACTIVITY_CLASS = "app.jumpjumpvpn.jumpjumpvpn.MainActivity";
    private static final String PREFS_NAME = "morphe_mod_splash";
    private static final String KEY_PERM_REQUESTED = "jj_notif_perm_requested";
    private static final String POST_NOTIFICATIONS_PERM = "android.permission.POST_NOTIFICATIONS";
    private static final int REQ_CODE_NOTIF = 9912;

    private static final String IPWHO_URL = "https://ipwho.is/?fields=ip,country_code,city,success";
    private static final String IPIFY_URL = "https://api.ipify.org";

    private static volatile Context appContext;
    public static volatile boolean lookupEgressIp = true;
    private static volatile String currentState = "CONNECTING";
    private static volatile String currentProtocol = "";
    private static volatile String egressIp = "";
    private static volatile String egressCountryCode = "";
    private static volatile String egressCity = "";
    private static volatile long connectedSinceMs = 0L;
    private static volatile int sessionGen = 0;
    private static final Map<String, String> nodeProtocols = new HashMap<>();

    private VpnNotificationHelper() {
    }

    public static void requestPermissionIfNeeded(Activity activity) {
        if (activity == null || Build.VERSION.SDK_INT < 33) {
            return;
        }
        try {
            if (activity.checkSelfPermission(POST_NOTIFICATIONS_PERM) == PackageManager.PERMISSION_GRANTED) {
                return;
            }
            SharedPreferences prefs = activity.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            if (prefs.getBoolean(KEY_PERM_REQUESTED, false)) {
                return;
            }
            prefs.edit().putBoolean(KEY_PERM_REQUESTED, true).apply();
            activity.requestPermissions(new String[]{POST_NOTIFICATIONS_PERM}, REQ_CODE_NOTIF);
        } catch (Throwable t) {
            Log.w(TAG, "requestPermissionIfNeeded skipped: " + t.getClass().getSimpleName());
        }
    }

    public static void captureServerInfo(String optionsJson) {
        if (optionsJson == null || optionsJson.isEmpty()) {
            return;
        }
        try {
            JSONObject root = new JSONObject(optionsJson);
            JSONArray nodes = root.optJSONArray("nodes");
            if (nodes == null) {
                return;
            }
            synchronized (nodeProtocols) {
                nodeProtocols.clear();
                for (int i = 0; i < nodes.length(); i++) {
                    JSONObject node = nodes.optJSONObject(i);
                    if (node == null) {
                        continue;
                    }
                    String proto = extractProtocol(node);
                    String id = firstNonEmpty(node, "id", "nodeId", "name", "tag");
                    if (!id.isEmpty() && !proto.isEmpty()) {
                        nodeProtocols.put(id, proto);
                    }
                    if (i == 0 && currentProtocol.isEmpty() && !proto.isEmpty()) {
                        currentProtocol = proto;
                    }
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "captureServerInfo skipped: " + t.getClass().getSimpleName());
        }
    }

    public static void captureConnectResult(boolean success, String resultJson) {
        if (!success || resultJson == null || resultJson.isEmpty()) {
            return;
        }
        try {
            String proto = "";
            String trimmed = resultJson.trim();
            if (trimmed.startsWith("{")) {
                JSONObject obj = new JSONObject(trimmed);
                String nodeId = firstNonEmpty(obj, "id", "nodeId", "node_id", "name", "tag");
                proto = extractProtocol(obj);
                if (proto.isEmpty() && !nodeId.isEmpty()) {
                    synchronized (nodeProtocols) {
                        String mapped = nodeProtocols.get(nodeId);
                        if (mapped != null) {
                            proto = mapped;
                        }
                    }
                }
                if (proto.isEmpty()) {
                    String core = obj.optString("coreType", "").toUpperCase(Locale.US);
                    if (!core.isEmpty()) {
                        proto = core;
                    }
                }
            }
            if (!proto.isEmpty()) {
                currentProtocol = proto;
                refreshIfRunning();
            }
        } catch (Throwable t) {
            Log.w(TAG, "captureConnectResult skipped: " + t.getClass().getSimpleName());
        }
    }

    public static void updateState(Enum<?> state) {
        if (state == null) {
            return;
        }
        String name = state.name();
        if ("NODEMEASURESUCCESS".equals(name)) {
            return;
        }
        currentState = name;
        if ("CONNECTED".equals(name)) {
            if (connectedSinceMs == 0L) {
                connectedSinceMs = System.currentTimeMillis();
            }
            refreshIfRunning();
            startEgressLookup();
        } else if ("CONNECTING".equals(name)) {
            resetSessionInfo();
            refreshIfRunning();
        } else if ("DISCONNECTING".equals(name)) {
            refreshIfRunning();
        } else if ("DISCONNECTED".equals(name)) {
            resetSessionInfo();
            cancel();
        } else if ("CONNECTERROR".equals(name)) {
            resetSessionInfo();
            refreshIfRunning();
        }
    }

    public static void showRestarting(Context context) {
        if (context != null) {
            appContext = context.getApplicationContext();
        }
        currentState = "RESTARTING";
        resetSessionInfo();
        refreshIfRunning();
    }

    public static void syncAfterAbortedRestart(Context context) {
        if (context != null) {
            appContext = context.getApplicationContext();
        }
        Context ctx = appContext;
        if (ctx == null) {
            return;
        }
        String actual = VpnStateBridge.getOwnVpnState(ctx);
        if (VpnStateBridge.STATE_DISCONNECTED.equals(actual)) {
            resetSessionInfo();
            currentState = "DISCONNECTED";
            cancel();
        } else {
            currentState = actual;
            refreshIfRunning();
        }
    }

    public static void cancel() {
        Context ctx = appContext;
        if (ctx == null) {
            return;
        }
        try {
            NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm != null) {
                nm.cancel(NOTIFICATION_ID);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void resetSessionInfo() {
        sessionGen++;
        connectedSinceMs = 0L;
        egressIp = "";
        egressCountryCode = "";
        egressCity = "";
        currentProtocol = "";
    }

    private static void startEgressLookup() {
        if (!lookupEgressIp) {
            return;
        }
        final int gen = sessionGen;
        Thread t = new Thread(() -> {
            // Brief pause so tun0 routing settles before querying egress.
            sleepQuietly(800L);
            for (int attempt = 0; attempt < 2; attempt++) {
                if (gen != sessionGen || !"CONNECTED".equals(currentState)) {
                    return;
                }
                if (fetchIpWho(gen)) {
                    return;
                }
                if (fetchIpify(gen)) {
                    return;
                }
                sleepQuietly(2000L);
            }
        }, "jj-notif-egress");
        t.setDaemon(true);
        t.start();
    }

    private static boolean fetchIpWho(int gen) {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(IPWHO_URL).openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);
            conn.setUseCaches(false);
            if (conn.getResponseCode() != 200) {
                return false;
            }
            String body = readAll(conn);
            JSONObject obj = new JSONObject(body);
            if (!obj.optBoolean("success", false)) {
                return false;
            }
            String ip = obj.optString("ip", "").trim();
            String cc = obj.optString("country_code", "").trim();
            String city = obj.optString("city", "").trim();
            if (ip.isEmpty()) {
                return false;
            }
            if (gen == sessionGen && "CONNECTED".equals(currentState)) {
                egressIp = ip;
                egressCountryCode = cc;
                egressCity = city;
                Log.i(TAG, "Egress resolved");
                refreshIfRunning();
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private static boolean fetchIpify(int gen) {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(IPIFY_URL).openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);
            conn.setUseCaches(false);
            if (conn.getResponseCode() != 200) {
                return false;
            }
            String ip = readAll(conn).trim();
            if (ip.isEmpty() || ip.length() > 45) {
                return false;
            }
            if (gen == sessionGen && "CONNECTED".equals(currentState)) {
                egressIp = ip;
                Log.i(TAG, "Egress fallback resolved");
                refreshIfRunning();
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private static String readAll(HttpURLConnection conn) throws Exception {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            return sb.toString();
        }
    }

    private static void sleepQuietly(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException ignored) {
        }
    }

    public static Notification build(Context context) {
        if (context != null) {
            appContext = context.getApplicationContext();
        }
        Context ctx = context != null ? context : appContext;
        ensureChannel(ctx);

        ModCopy copy = new ModCopy(ctx);
        String state = currentState;
        String statusText;
        boolean showTimer = false;
        if ("CONNECTED".equals(state)) {
            statusText = copy.text("qs_connected");
            showTimer = true;
        } else if ("DISCONNECTING".equals(state)) {
            statusText = copy.text("notif_disconnecting");
        } else if ("RESTARTING".equals(state)) {
            statusText = copy.text("notif_restarting");
        } else if ("CONNECTERROR".equals(state)) {
            statusText = copy.text("notif_error");
        } else {
            statusText = copy.text("qs_connecting");
        }

        String title;
        String body;
        if ("CONNECTED".equals(state)) {
            String country = copy.countryName(egressCountryCode);
            String city = egressCity;
            String proto = currentProtocol;
            String ip = egressIp;

            if (!country.isEmpty() && !city.isEmpty()) {
                title = country + " · " + city;
            } else if (!country.isEmpty()) {
                title = country;
            } else if (!ip.isEmpty()) {
                title = ip;
            } else {
                title = "JumpJump MOD";
            }

            StringBuilder sb = new StringBuilder();
            if (!ip.isEmpty() && !title.equals(ip)) {
                sb.append(ip);
            } else {
                sb.append(statusText);
            }
            if (!proto.isEmpty()) {
                sb.append("  ·  ").append(proto);
            }
            if (sb.indexOf(statusText) < 0) {
                sb.append("  ·  ").append(statusText);
            }
            body = sb.toString();
        } else {
            title = "JumpJump MOD";
            body = statusText;
        }

        Notification.Builder builder = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                ? Api26Helper.newBuilder(ctx, CHANNEL_ID)
                : new Notification.Builder(ctx).setPriority(Notification.PRIORITY_LOW);

        int iconRes = resolveSmallIcon(ctx);
        builder.setSmallIcon(iconRes)
                .setColor(0xFF345EE1)
                .setContentTitle(title)
                .setContentText(body)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setVisibility(Notification.VISIBILITY_PUBLIC)
                .setContentIntent(openAppIntent(ctx));

        if (showTimer) {
            long when = connectedSinceMs > 0L ? connectedSinceMs : System.currentTimeMillis();
            builder.setShowWhen(true)
                    .setWhen(when)
                    .setUsesChronometer(true);
        } else {
            builder.setShowWhen(false)
                    .setUsesChronometer(false);
        }

        builder.addAction(new Notification.Action.Builder(
                android.R.drawable.ic_menu_close_clear_cancel,
                copy.text("notif_stop"),
                receiverIntent(ctx, ACTION_STOP, 101)
        ).build());
        builder.addAction(new Notification.Action.Builder(
                android.R.drawable.ic_popup_sync,
                copy.text("notif_restart"),
                receiverIntent(ctx, ACTION_RESTART, 102)
        ).build());

        return builder.build();
    }

    private static void refreshIfRunning() {
        Context ctx = appContext;
        if (ctx == null) {
            return;
        }
        try {
            NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm != null) {
                nm.notify(NOTIFICATION_ID, build(ctx));
            }
        } catch (Throwable t) {
            Log.w(TAG, "notify skipped: " + t.getClass().getSimpleName());
        }
    }

    private static void ensureChannel(Context ctx) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O || ctx == null) {
            return;
        }
        Api26Helper.ensureChannel(ctx, CHANNEL_ID, new ModCopy(ctx).text("notif_channel"));
    }

    private static int resolveSmallIcon(Context ctx) {
        int tileId = ctx.getResources().getIdentifier("ic_xvpn_tile", "drawable", ctx.getPackageName());
        if (tileId != 0) {
            return tileId;
        }
        int xvpnId = ctx.getResources().getIdentifier("ic_xvpn", "drawable", ctx.getPackageName());
        return xvpnId != 0 ? xvpnId : android.R.drawable.stat_sys_warning;
    }

    private static PendingIntent openAppIntent(Context ctx) {
        Intent intent = new Intent();
        intent.setClassName(ctx, MAIN_ACTIVITY_CLASS);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
        return PendingIntent.getActivity(ctx, 100, intent, flags);
    }

    private static PendingIntent receiverIntent(Context ctx, String action, int requestCode) {
        Intent intent = new Intent(ctx, VpnNotificationReceiver.class);
        intent.setAction(action);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
        return PendingIntent.getBroadcast(ctx, requestCode, intent, flags);
    }

    private static String extractProtocol(JSONObject node) {
        if (node == null) {
            return "";
        }
        String directProto = node.optString("protocol", "").trim().toUpperCase(Locale.US);
        if (!directProto.isEmpty() && !"NULL".equals(directProto)) {
            return directProto;
        }
        Object cfgObj = node.opt("coreConfig");
        try {
            JSONObject cfg = cfgObj instanceof String ? new JSONObject((String) cfgObj)
                    : (cfgObj instanceof JSONObject ? (JSONObject) cfgObj : null);
            if (cfg != null) {
                JSONArray outbounds = cfg.optJSONArray("outbounds");
                if (outbounds != null) {
                    for (int i = 0; i < outbounds.length(); i++) {
                        JSONObject o = outbounds.optJSONObject(i);
                        if (o == null) continue;
                        String proto = o.optString("protocol", "").toLowerCase(Locale.US);
                        if ("vless".equals(proto) || "trojan".equals(proto)
                                || "vmess".equals(proto) || "shadowsocks".equals(proto)) {
                            return proto.toUpperCase(Locale.US);
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return node.optString("coreType", "").trim().toUpperCase(Locale.US);
    }

    private static String firstNonEmpty(JSONObject obj, String... keys) {
        for (String key : keys) {
            String value = obj.optString(key, "").trim();
            if (!value.isEmpty() && !"null".equalsIgnoreCase(value)) {
                return value;
            }
        }
        return "";
    }

    private static final class Api26Helper {
        private Api26Helper() {
        }

        static Notification.Builder newBuilder(Context ctx, String channelId) {
            return new Notification.Builder(ctx, channelId);
        }

        static void ensureChannel(Context ctx, String channelId, String name) {
            NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) {
                return;
            }
            NotificationChannel existing = nm.getNotificationChannel(channelId);
            if (existing != null) {
                return;
            }
            NotificationChannel ch = new NotificationChannel(channelId, name, NotificationManager.IMPORTANCE_LOW);
            ch.setShowBadge(false);
            ch.enableLights(false);
            ch.enableVibration(false);
            ch.setSound(null, null);
            ch.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
            nm.createNotificationChannel(ch);
        }
    }
}
