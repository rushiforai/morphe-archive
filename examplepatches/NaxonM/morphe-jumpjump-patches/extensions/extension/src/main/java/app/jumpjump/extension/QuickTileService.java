package app.jumpjump.extension;

import android.annotation.SuppressLint;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.net.VpnService;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;
import android.util.Log;

@SuppressWarnings({"unused", "deprecation"})
public final class QuickTileService extends TileService {

    private static final String TAG = "JJ_QS";
    private static final String VPN_SERVICE_CLASS = "app.jumpjumpvpn.jumpjumpvpn.vpn.service.V2RayVpnService";
    private static final String MAIN_ACTIVITY_CLASS = "app.jumpjumpvpn.jumpjumpvpn.MainActivity";
    private static final long ACTION_DEBOUNCE_MS = 1200L;
    private static final long[] POLL_DELAYS_MS = {600L, 1500L, 3500L, 6500L, 11000L, 18000L};
    private static final long[] STOP_POLL_DELAYS_MS = {350L, 800L, 1600L, 3000L, 5000L};

    private final Handler handler = new Handler(Looper.getMainLooper());
    private int pollGeneration = 0;
    private long lastActionUptimeMs = 0L;
    private ConnectivityManager.NetworkCallback vpnCallback;

    private String currentState() {
        return VpnStateBridge.getOwnVpnState(this);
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

    private void syncFromState(String ownState) {
        if (VpnStateBridge.STATE_CONNECTED.equals(ownState)) {
            syncTileState(Tile.STATE_ACTIVE, tileText("qs_connected", "Connected"));
        } else if (VpnStateBridge.STATE_CONNECTING.equals(ownState)) {
            syncTileState(Tile.STATE_ACTIVE, tileText("qs_connecting", "Connecting…"));
        } else if (VpnStateBridge.STATE_DISCONNECTING.equals(ownState)) {
            syncTileState(Tile.STATE_INACTIVE, tileText("notif_disconnecting", "Disconnecting…"));
        } else {
            syncTileState(Tile.STATE_INACTIVE, tileText("qs_disconnected", "Disconnected"));
        }
    }

    private void scheduleConnectVerification() {
        final int gen = ++pollGeneration;
        for (int i = 0; i < POLL_DELAYS_MS.length; i++) {
            final boolean isLast = (i == POLL_DELAYS_MS.length - 1);
            handler.postDelayed(() -> {
                if (gen != pollGeneration) {
                    return;
                }
                String own = currentState();
                if (VpnStateBridge.STATE_CONNECTED.equals(own)) {
                    pollGeneration++;
                    syncFromState(own);
                } else if (VpnStateBridge.STATE_DISCONNECTED.equals(own) || isLast) {
                    pollGeneration++;
                    syncFromState(VpnStateBridge.STATE_DISCONNECTED);
                } else {
                    syncFromState(own);
                }
            }, POLL_DELAYS_MS[i]);
        }
    }

    private void scheduleDisconnectVerification() {
        final int gen = ++pollGeneration;
        for (int i = 0; i < STOP_POLL_DELAYS_MS.length; i++) {
            final boolean isLast = (i == STOP_POLL_DELAYS_MS.length - 1);
            handler.postDelayed(() -> {
                if (gen != pollGeneration) {
                    return;
                }
                String own = currentState();
                if (VpnStateBridge.STATE_DISCONNECTED.equals(own) || isLast) {
                    pollGeneration++;
                    syncFromState(own);
                } else {
                    syncFromState(own);
                }
            }, STOP_POLL_DELAYS_MS[i]);
        }
    }

    private void registerVpnCallback() {
        if (vpnCallback != null) {
            return;
        }
        try {
            ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) {
                return;
            }
            NetworkRequest req = new NetworkRequest.Builder()
                    .addTransportType(NetworkCapabilities.TRANSPORT_VPN)
                    .removeCapability(NetworkCapabilities.NET_CAPABILITY_NOT_VPN)
                    .build();
            ConnectivityManager.NetworkCallback cb = new ConnectivityManager.NetworkCallback() {
                @Override
                public void onAvailable(Network network) {
                    handler.post(() -> syncFromState(currentState()));
                }

                @Override
                public void onLost(Network network) {
                    handler.post(() -> syncFromState(currentState()));
                }
            };
            cm.registerNetworkCallback(req, cb);
            vpnCallback = cb;
        } catch (Throwable t) {
            Log.w(TAG, "registerNetworkCallback skipped: " + t.getClass().getSimpleName());
        }
    }

    private void unregisterVpnCallback() {
        ConnectivityManager.NetworkCallback cb = vpnCallback;
        vpnCallback = null;
        if (cb == null) {
            return;
        }
        try {
            ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm != null) {
                cm.unregisterNetworkCallback(cb);
            }
        } catch (Throwable ignored) {
        }
    }

    private boolean invokeStopVpn() {
        return VpnStateBridge.stopVpn(this);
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
        long now = SystemClock.uptimeMillis();
        if (lastActionUptimeMs > 0L && now - lastActionUptimeMs < ACTION_DEBOUNCE_MS) {
            return;
        }
        String ownState = currentState();
        if (VpnStateBridge.STATE_DISCONNECTING.equals(ownState)) {
            syncFromState(ownState);
            return;
        }
        if (VpnStateBridge.STATE_CONNECTED.equals(ownState)) {
            lastActionUptimeMs = now;
            pollGeneration++;
            if (invokeStopVpn()) {
                syncFromState(VpnStateBridge.STATE_DISCONNECTING);
                scheduleDisconnectVerification();
                return;
            }
            Log.w(TAG, "invokeStopVpn failed; opening MainActivity");
            openMainActivity();
            return;
        }
        if (VpnStateBridge.STATE_CONNECTING.equals(ownState)) {
            // Avoid spawning duplicate startForegroundService calls while a connection attempt is in flight.
            syncFromState(ownState);
            return;
        }

        Intent prepare = VpnService.prepare(this);
        if (prepare == null) {
            SharedPreferences corePrefs = getSharedPreferences("xvpn_core", Context.MODE_MULTI_PROCESS);
            String startOptions = corePrefs.getString("connectorStartOptions", "");
            if (startOptions != null && !startOptions.isEmpty()) {
                lastActionUptimeMs = now;
                Intent serviceIntent = new Intent();
                serviceIntent.setClassName(this, VPN_SERVICE_CLASS);
                serviceIntent.putExtra("from_qs", true);
                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        startForegroundService(serviceIntent);
                    } else {
                        startService(serviceIntent);
                    }
                    syncFromState(VpnStateBridge.STATE_CONNECTING);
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
        registerVpnCallback();
        syncFromState(currentState());
    }

    @Override
    public void onStopListening() {
        pollGeneration++;
        handler.removeCallbacksAndMessages(null);
        unregisterVpnCallback();
        super.onStopListening();
    }
}
