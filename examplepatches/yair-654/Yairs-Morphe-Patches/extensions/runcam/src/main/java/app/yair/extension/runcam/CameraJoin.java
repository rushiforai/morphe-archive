package app.yair.extension.runcam;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.net.wifi.WifiNetworkSpecifier;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.nio.charset.StandardCharsets;

/**
 * Joins the Helmetcam2's Wi-Fi for the app.
 *
 * The app gives Android 30 seconds to find and join the camera's Wi-Fi, starting while the camera is still turning
 * it on, and then fails. The step right before that (asking for nearby networks) has no time limit, so the joining is
 * done there: with Android's own popup first and, when that doesn't find the camera, by letting the user join in
 * Wi-Fi settings. The app's own join request is then answered with what happened here.
 *
 * Everything runs on the main thread, except the network checks.
 */
@SuppressWarnings("unused")
public final class CameraJoin {
    /** The camera says its Wi-Fi is on a little before a phone can see it. */
    private static final long START_DELAY_MS = 3000;
    private static final long CHECK_EVERY_MS = 1000;

    private static final Handler main = new Handler(Looper.getMainLooper());

    /** The camera's Wi-Fi, as the camera sent it over Bluetooth. */
    private static volatile String name;
    private static volatile String password;

    /** The app's waiting "nearby networks" request, while joining. */
    private static Object waiting;
    private static ConnectivityManager connectivity;
    private static ConnectivityManager.NetworkCallback request;
    private static AlertDialog dialog;
    private static boolean checking;

    /** What to answer the app's own join request with. null: nothing happened here, let the app do it. */
    private static Boolean answer;

    private CameraJoin() {
    }

    // region Hooks

    /** flutter_blue_plus onCharacteristicReceived(): the camera sends {"ssid": ..., "password": ...}. */
    public static void bluetoothData(byte[] value) {
        try {
            if (value == null || value.length == 0 || value[0] != '{') return;
            JSONObject data = new JSONObject(new String(value, StandardCharsets.UTF_8));
            String ssid = data.optString("ssid");
            if (ssid.isEmpty()) return;
            name = ssid;
            password = data.optString("password");
            ConnectionLog.add("Bluetooth: the camera sent its Wi-Fi name, \"" + ssid + "\"");
        } catch (Throwable ignored) {
            // Not the Wi-Fi details.
        }
    }

    /** wifi_iot loadWifiList(): joins the camera's Wi-Fi, then answers the app. */
    public static void start(Object result) {
        try {
            stop();
            answer = null;
            Activity activity = LinkPolicy.screen();
            if (Build.VERSION.SDK_INT < 29 || activity == null || name == null) {
                FlutterCall.success(result, CameraNetwork.wifiList());
                return;
            }
            connectivity = (ConnectivityManager) activity.getSystemService(Context.CONNECTIVITY_SERVICE);
            waiting = result;
            main.post(check);
            main.postDelayed(ask, START_DELAY_MS);
        } catch (Throwable error) {
            ConnectionLog.add("Wi-Fi: joining failed, " + error);
            stop();
            FlutterCall.success(result, CameraNetwork.wifiList());
        }
    }

    /** plugin_wifi_connect onMethodCall(). True when the request was answered here. */
    public static boolean handled(Object methodCall, Object result) {
        try {
            String method = FlutterCall.method(methodCall);
            if ("disconnect".equals(method)) {
                boolean joined = Boolean.TRUE.equals(answer) || request != null;
                stop();
                answer = null;
                release();
                if (joined && connectivity != null) connectivity.bindProcessToNetwork(null);
                return false; // The plugin also undoes its own.
            }
            if (!"secureConnect".equals(method) || answer == null) return false;
            boolean joined = answer;
            if (!joined) answer = null;
            FlutterCall.success(result, joined);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    // endregion

    /** Android's popup: "RunCam wants to use a device". */
    private static final Runnable ask = new Runnable() {
        @Override
        public void run() {
            if (waiting == null) return;
            release();
            try {
                WifiNetworkSpecifier.Builder wifi = new WifiNetworkSpecifier.Builder()
                        .setSsid(name)
                        // Also calls the camera by name while searching. Without it Android only listens.
                        .setIsHiddenSsid(true);
                if (!password.isEmpty()) wifi.setWpa2Passphrase(password);
                NetworkRequest wanted = new NetworkRequest.Builder()
                        .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
                        .removeCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                        .setNetworkSpecifier(wifi.build())
                        .build();
                ConnectivityManager.NetworkCallback callback = new ConnectivityManager.NetworkCallback() {
                    @Override
                    public void onAvailable(Network network) {
                        if (request == this) joined(network, true);
                    }

                    @Override
                    public void onUnavailable() {
                        if (request != this) return;
                        request = null;
                        ConnectionLog.add("Wi-Fi: Android's popup didn't join the camera");
                        showOtherWays();
                    }
                };
                request = callback;
                ConnectionLog.add("Wi-Fi: asking Android to join \"" + name + "\"");
                connectivity.requestNetwork(wanted, callback, main);
            } catch (Throwable error) {
                request = null;
                ConnectionLog.add("Wi-Fi: Android refused the join request, " + error);
                showOtherWays();
            }
        }
    };

    /** Every second: did the phone get onto the camera's Wi-Fi some other way (saved before, or joined by hand)? */
    private static final Runnable check = new Runnable() {
        @Override
        public void run() {
            if (waiting == null) return;
            main.postDelayed(this, CHECK_EVERY_MS);
            if (checking) return;
            checking = true;
            final ConnectivityManager manager = connectivity;
            final Object forRequest = waiting;
            new Thread(new Runnable() {
                @Override
                public void run() {
                    Network camera = null;
                    try {
                        camera = CameraNetwork.findByHand(manager);
                    } catch (Throwable ignored) {
                    }
                    final Network found = camera;
                    main.post(new Runnable() {
                        @Override
                        public void run() {
                            checking = false;
                            if (found != null && waiting == forRequest) joined(found, false);
                        }
                    });
                }
            }).start();
        }
    };

    private static void joined(Network network, boolean byPopup) {
        if (waiting == null) return;
        if (!byPopup) release();
        main.removeCallbacks(check);
        closeDialog();
        ConnectionLog.add("Wi-Fi: on the camera's Wi-Fi" + (byPopup ? "" : " (joined outside the popup)"));
        if (connectivity.bindProcessToNetwork(network)) {
            ready(network);
        } else {
            checkBlocked(network);
        }
    }

    private static void ready(Network network) {
        CameraNetwork.joinedCamera(name, network);
        finish(true);
    }

    /** Android didn't let the app choose the camera's Wi-Fi. The camera can still be reachable, so try before giving up. */
    private static void checkBlocked(final Network network) {
        final Object forRequest = waiting;
        new Thread(new Runnable() {
            @Override
            public void run() {
                final String reason = CameraNetwork.whyBlocked(network);
                final boolean reachable = CameraNetwork.cameraAnswers();
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        if (waiting != forRequest) return;
                        if (reason == null) connectivity.bindProcessToNetwork(network);
                        if (reason == null || reachable) {
                            ready(network);
                        } else {
                            ConnectionLog.add("Wi-Fi: Android blocks RunCam from the camera's Wi-Fi: " + reason);
                            showBlocked(network, reason);
                        }
                    }
                });
            }
        }).start();
    }

    private static void finish(boolean joined) {
        Object result = waiting;
        stop();
        answer = joined;
        if (result != null) FlutterCall.success(result, CameraNetwork.wifiList());
    }

    /** Stops searching. Keeps a joined Wi-Fi. */
    private static void stop() {
        waiting = null;
        main.removeCallbacks(ask);
        main.removeCallbacks(check);
        closeDialog();
    }

    private static void closeDialog() {
        AlertDialog old = dialog;
        dialog = null;
        try {
            if (old != null) old.dismiss();
        } catch (Throwable ignored) {
        }
    }

    /** Gives back the Wi-Fi asked for with the popup, or cancels the popup. */
    private static void release() {
        ConnectivityManager.NetworkCallback old = request;
        request = null;
        try {
            if (old != null) connectivity.unregisterNetworkCallback(old);
        } catch (Throwable ignored) {
        }
    }

    // region Screens for when joining needs the user

    /** The popup didn't find the camera, or the user closed it. */
    private static void showOtherWays() {
        if (waiting == null || dialog != null) return;
        final Activity activity = LinkPolicy.screen();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            finish(false);
            return;
        }
        AlertDialog.Builder builder = builder(activity);
        LinearLayout column = column(builder.getContext(), "Android didn't join it. Search again, or join it in Wi-Fi "
                + "settings and come back: RunCam continues by itself.\n\nName: " + name + "\nPassword: " + password);
        column.addView(button(builder.getContext(), "Copy password and open Wi-Fi settings", new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openWifiSettings(activity);
            }
        }));
        column.addView(button(builder.getContext(), "Search again", new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                closeDialog();
                main.post(ask);
            }
        }));
        show(builder.setTitle("Join the camera's Wi-Fi").setView(column));
    }

    /** The phone is on the camera's Wi-Fi, but Android keeps the app off it. */
    private static void showBlocked(final Network network, String reason) {
        Activity activity = LinkPolicy.screen();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            finish(false);
            return;
        }
        String help = usesVpn()
                ? "RunCam goes through your VPN, so it can't reach the camera. Exclude RunCam in your VPN app. If it's "
                        + "already excluded, remove it from the list and add it again."
                : "If you use a VPN or a firewall app, exclude RunCam in it. Also check that RunCam's Network permission "
                        + "is allowed.";
        AlertDialog.Builder builder = builder(activity);
        LinearLayout column = column(builder.getContext(), "Your phone joined the camera's Wi-Fi, but Android doesn't let "
                + "RunCam use it.\n\n" + help + "\n\nAndroid's reason: " + reason);
        column.addView(button(builder.getContext(), "Try again", new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                closeDialog();
                if (connectivity.bindProcessToNetwork(network)) {
                    ready(network);
                } else {
                    checkBlocked(network);
                }
            }
        }));
        show(builder.setTitle("Android is blocking RunCam").setView(column));
    }

    /** Whether Android sends this app's traffic through a VPN. */
    private static boolean usesVpn() {
        Network active = connectivity.getActiveNetwork();
        NetworkCapabilities capabilities = active == null ? null : connectivity.getNetworkCapabilities(active);
        return capabilities != null && capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN);
    }

    private static AlertDialog.Builder builder(Activity activity) {
        boolean dark = (activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        return new AlertDialog.Builder(activity, dark
                ? android.R.style.Theme_DeviceDefault_Dialog_Alert
                : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert);
    }

    private static void show(AlertDialog.Builder builder) {
        dialog = builder.setCancelable(false)
                .setNegativeButton("Cancel", (view, which) -> {
                    dialog = null;
                    release();
                    finish(false);
                })
                .create();
        dialog.show();
    }

    private static LinearLayout column(Context context, String message) {
        int padding = Math.round(24 * context.getResources().getDisplayMetrics().density);
        LinearLayout column = new LinearLayout(context);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(padding, padding / 2, padding, 0);
        TextView text = new TextView(context);
        text.setTextSize(16);
        text.setTextIsSelectable(true);
        text.setText(message);
        text.setPadding(0, 0, 0, padding / 2);
        column.addView(text);
        return column;
    }

    private static Button button(Context context, String text, View.OnClickListener onClick) {
        Button button = new Button(context);
        button.setText(text);
        button.setAllCaps(false);
        button.setOnClickListener(onClick);
        return button;
    }

    private static void openWifiSettings(Activity activity) {
        try {
            ClipboardManager clipboard = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard != null) clipboard.setPrimaryClip(ClipData.newPlainText("Camera Wi-Fi password", password));
            activity.startActivity(new Intent(Settings.ACTION_WIFI_SETTINGS));
        } catch (Throwable error) {
            Toast.makeText(activity, "Open Android's Wi-Fi settings and join " + name, Toast.LENGTH_LONG).show();
        }
    }

    // endregion
}
