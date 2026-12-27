package app.jumpjump.extension;

import android.annotation.SuppressLint;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.VpnService;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;
import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.NetworkInterface;

@SuppressWarnings({"unused", "deprecation"})
public final class QuickTileService extends TileService {

    private static final String TAG = "JJ_QS";
    private static final String VPN_HELPER_CLASS = "app.jumpjumpvpn.jumpjumpvpn.vpn.service.h";
    private static final String VPN_SERVICE_CLASS = "app.jumpjumpvpn.jumpjumpvpn.vpn.service.V2RayVpnService";
    private static final String MAIN_ACTIVITY_CLASS = "app.jumpjumpvpn.jumpjumpvpn.MainActivity";
    private static final long[] POLL_DELAYS_MS = {1500L, 3500L, 6500L, 11000L, 18000L};

    private final Handler handler = new Handler(Looper.getMainLooper());
    private int pollGeneration = 0;

    private boolean isTunActive() {
        try {
            ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm != null) {
                Network[] networks = cm.getAllNetworks();
                if (networks != null) {
                    for (Network network : networks) {
                        NetworkCapabilities caps = cm.getNetworkCapabilities(network);
                        if (caps != null && caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) {
                            return true;
                        }
                    }
                    return false;
                }
            }
            NetworkInterface tun = NetworkInterface.getByName("tun0");
            return tun != null && tun.isUp();
        } catch (Exception ignored) {
            return false;
        }
    }

    private void syncTileState(int state, String subtitle) {
        Tile tile = getQsTile();
        if (tile == null) {
            return;
        }
        tile.setState(state);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.setSubtitle(subtitle);
        }
        tile.updateTile();
    }

    private String tileText(String key, String fallback) {
        try {
            return new ModCopy(this).text(key);
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private void syncTile(boolean active) {
        syncTileState(
                active ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE,
                active ? tileText("qs_connected", "Connected") : tileText("qs_disconnected", "Disconnected")
        );
    }

    private void scheduleConnectVerification() {
        final int gen = ++pollGeneration;
        for (int i = 0; i < POLL_DELAYS_MS.length; i++) {
            final boolean isLast = (i == POLL_DELAYS_MS.length - 1);
            handler.postDelayed(() -> {
                if (gen != pollGeneration) {
                    return;
                }
                if (isTunActive()) {
                    pollGeneration++;
                    syncTile(true);
                } else if (isLast) {
                    syncTile(false);
                }
            }, POLL_DELAYS_MS[i]);
        }
    }

    private boolean invokeStopVpn() {
        try {
            Class<?> helperClass = Class.forName(VPN_HELPER_CLASS);
            Field instanceField = helperClass.getField("a");
            Object instance = instanceField.get(null);
            Method stopMethod = helperClass.getMethod("y0", Context.class, int.class);
            stopMethod.invoke(instance, this, 0);
            return true;
        } catch (Exception ignored) {
            return false;
        }
    }

    private void openMainActivity() {
        try {
            Intent intent = new Intent();
            intent.setClassName(this, MAIN_ACTIVITY_CLASS);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                PendingIntent pi = PendingIntent.getActivity(
                        this,
                        0,
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
                );
                startActivityAndCollapse(pi);
            } else {
                startActivityAndCollapse(intent);
            }
        } catch (Exception ignored) {
        }
    }

    @SuppressLint("WorldReadableFiles")
    @Override
    public void onClick() {
        if (isTunActive()) {
            pollGeneration++;
            if (invokeStopVpn()) {
                syncTile(false);
                return;
            }
            Log.w(TAG, "invokeStopVpn failed; opening MainActivity");
            openMainActivity();
            return;
        }

        Intent prepare = VpnService.prepare(this);
        if (prepare == null) {
            SharedPreferences corePrefs = getSharedPreferences("xvpn_core", Context.MODE_MULTI_PROCESS);
            String startOptions = corePrefs.getString("connectorStartOptions", "");
            if (startOptions != null && !startOptions.isEmpty()) {
                Intent serviceIntent = new Intent();
                serviceIntent.setClassName(this, VPN_SERVICE_CLASS);
                serviceIntent.putExtra("from_qs", true);
                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        startForegroundService(serviceIntent);
                    } else {
                        startService(serviceIntent);
                    }
                    syncTileState(Tile.STATE_ACTIVE, tileText("qs_connecting", "Connecting…"));
                    scheduleConnectVerification();
                    return;
                } catch (Exception e) {
                    Log.w(TAG, "Failed to start V2RayVpnService from tile", e);
                }
            } else {
                Log.i(TAG, "connectorStartOptions empty; opening MainActivity");
            }
        } else {
            Log.i(TAG, "VpnService.prepare requires consent; opening MainActivity");
        }

        openMainActivity();
    }

    @Override
    public void onStartListening() {
        super.onStartListening();
        syncTile(isTunActive());
    }

    @Override
    public void onStopListening() {
        pollGeneration++;
        handler.removeCallbacksAndMessages(null);
        super.onStopListening();
    }
}
