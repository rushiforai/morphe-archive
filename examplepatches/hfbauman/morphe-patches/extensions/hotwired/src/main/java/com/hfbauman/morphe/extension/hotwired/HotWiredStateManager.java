package com.hfbauman.morphe.extension.hotwired;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Tracks paired HotWired gear zones, live BLE state, and sequential reconnection for Android Auto screens.
 */
public final class HotWiredStateManager {
    private static final String TAG = HotWiredBridge.TAG;
    private static final long OPTIMISTIC_HOLD_MS = 1200L;
    private static final long CONNECT_STEP_TIMEOUT_MS = 4500L;

    public interface Listener {
        void onStateChanged();
    }

    public static final class DeviceState {
        public boolean on = false;
        public int level = 0;
        public int batteryBars = -1;
        public long lastCommandMs = 0L;
    }

    public static final class GearZone {
        public final String id;
        public final String displayName;
        public final List<HotWiredBridge.PairedGear> devices = new ArrayList<>();

        public GearZone(String id, String displayName) {
            this.id = id;
            this.displayName = displayName;
        }
    }

    private static HotWiredStateManager instance;

    private final Context appContext;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final Map<String, DeviceState> stateByMac = new HashMap<>();
    private final CopyOnWriteArrayList<Listener> listeners = new CopyOnWriteArrayList<>();
    private final Queue<String> connectQueue = new ArrayDeque<>();

    private List<GearZone> zones = new ArrayList<>();
    private boolean receiverRegistered = false;
    private boolean connectingInProgress = false;
    private String lastError = null;

    private final Runnable connectTimeoutRunnable = new Runnable() {
        @Override
        public void run() {
            connectingInProgress = false;
            processConnectQueue();
            notifyListeners();
        }
    };

    private final BroadcastReceiver bleReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent == null || intent.getAction() == null) return;
            String action = intent.getAction();
            if (HotWiredBridge.ACTION_LINK_STATUS.equals(action)) {
                String connectedMac = intent.getStringExtra("gattC");
                String disconnectedMac = intent.getStringExtra("gattD");
                if (connectedMac != null && !connectedMac.isEmpty()) {
                    Log.i(TAG, "BLE connected: " + connectedMac);
                    lastError = null;
                    mainHandler.removeCallbacks(connectTimeoutRunnable);
                    connectingInProgress = false;
                    processConnectQueue();
                    notifyListeners();
                }
                if (disconnectedMac != null && !disconnectedMac.isEmpty()) {
                    Log.i(TAG, "BLE disconnected: " + disconnectedMac);
                    DeviceState st = getOrCreateState(disconnectedMac);
                    st.on = false;
                    st.level = 0;
                    notifyListeners();
                }
            } else if (HotWiredBridge.ACTION_MSG.equals(action)) {
                String mac = intent.getStringExtra("gatt");
                if (mac == null || mac.isEmpty()) return;
                DeviceState st = getOrCreateState(mac);
                long now = System.currentTimeMillis();

                String status = intent.getStringExtra("status");
                String temps = intent.getStringExtra("temps");
                String battery = intent.getStringExtra("battery");

                if (battery != null && !battery.isEmpty()) {
                    st.batteryBars = HotWiredBridge.parseBatteryBars(battery);
                }

                // Ignore stale notifications briefly right after the user sends a command
                if (now - st.lastCommandMs >= OPTIMISTIC_HOLD_MS) {
                    if ("00".equals(status)) {
                        st.on = false;
                        st.level = 0;
                    } else if ("01".equals(status)) {
                        st.on = true;
                    }
                    if (temps != null && !temps.isEmpty()) {
                        try {
                            int parsed = Integer.parseInt(temps, 16);
                            st.level = Math.max(0, Math.min(10, parsed));
                            if (st.level > 0) {
                                st.on = true;
                            }
                        } catch (NumberFormatException ignored) {
                        }
                    }
                }
                notifyListeners();
            }
        }
    };

    private HotWiredStateManager(Context context) {
        this.appContext = context.getApplicationContext();
    }

    public static synchronized HotWiredStateManager getInstance(Context context) {
        if (instance == null) {
            instance = new HotWiredStateManager(context);
        }
        return instance;
    }

    public void addListener(Listener listener) {
        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
        ensureReceiverRegistered();
    }

    public void removeListener(Listener listener) {
        listeners.remove(listener);
        if (listeners.isEmpty()) {
            unregisterReceiverSafe();
        }
    }

    private void ensureReceiverRegistered() {
        if (receiverRegistered) return;
        try {
            IntentFilter filter = new IntentFilter();
            filter.addAction(HotWiredBridge.ACTION_LINK_STATUS);
            filter.addAction(HotWiredBridge.ACTION_MSG);
            if (Build.VERSION.SDK_INT >= 33) {
                appContext.registerReceiver(bleReceiver, filter, Context.RECEIVER_EXPORTED);
            } else {
                appContext.registerReceiver(bleReceiver, filter);
            }
            receiverRegistered = true;
        } catch (Throwable t) {
            Log.e(TAG, "Failed to register BLE receiver", t);
        }
    }

    private void unregisterReceiverSafe() {
        if (!receiverRegistered) return;
        try {
            appContext.unregisterReceiver(bleReceiver);
        } catch (Throwable ignored) {
        }
        receiverRegistered = false;
    }

    public void reloadPairedDevices() {
        List<HotWiredBridge.PairedGear> raw = HotWiredBridge.getPairedDevices(appContext);
        Map<String, GearZone> grouped = new LinkedHashMap<>();

        HotWiredBridge.PairedGear leftGear = null;
        HotWiredBridge.PairedGear rightGear = null;

        for (HotWiredBridge.PairedGear gear : raw) {
            String loc = gear.location != null ? gear.location.trim() : "";
            String lower = loc.toLowerCase(Locale.US);
            if ("left".equals(lower) || lower.contains("left")) {
                leftGear = gear;
            } else if ("right".equals(lower) || lower.contains("right")) {
                rightGear = gear;
            } else {
                String label = !loc.isEmpty() ? loc : (!gear.name.isEmpty() ? gear.name : gear.mac);
                String id = !loc.isEmpty() ? lower : gear.mac.toUpperCase(Locale.US);
                GearZone zone = grouped.get(id);
                if (zone == null) {
                    zone = new GearZone(id, label);
                    grouped.put(id, zone);
                }
                zone.devices.add(gear);
            }
        }

        if (leftGear != null && rightGear != null) {
            GearZone pairZone = new GearZone("left_right", "Left & Right");
            pairZone.devices.add(leftGear);
            pairZone.devices.add(rightGear);
            grouped.put("left_right", pairZone);
        } else if (leftGear != null) {
            GearZone z = new GearZone("left", leftGear.location);
            z.devices.add(leftGear);
            grouped.put("left", z);
        } else if (rightGear != null) {
            GearZone z = new GearZone("right", rightGear.location);
            z.devices.add(rightGear);
            grouped.put("right", z);
        }

        this.zones = new ArrayList<>(grouped.values());
    }

    public List<GearZone> getZones() {
        return zones;
    }

    public GearZone findZone(String zoneId) {
        for (GearZone z : zones) {
            if (z.id.equals(zoneId)) return z;
        }
        return null;
    }

    public String getLastError() {
        return lastError;
    }

    public boolean isConnecting() {
        return connectingInProgress || !connectQueue.isEmpty();
    }

    public DeviceState getOrCreateState(String mac) {
        String key = mac.toUpperCase(Locale.US);
        DeviceState st = stateByMac.get(key);
        if (st == null) {
            st = new DeviceState();
            stateByMac.put(key, st);
        }
        return st;
    }

    public boolean isZoneConnected(GearZone zone) {
        for (HotWiredBridge.PairedGear g : zone.devices) {
            if (HotWiredBridge.isConnected(g.mac)) return true;
        }
        return false;
    }

    public boolean isZoneOn(GearZone zone) {
        for (HotWiredBridge.PairedGear g : zone.devices) {
            if (HotWiredBridge.isConnected(g.mac) && getOrCreateState(g.mac).on) {
                return true;
            }
        }
        return false;
    }

    public int getZoneLevel(GearZone zone) {
        int maxLevel = 0;
        for (HotWiredBridge.PairedGear g : zone.devices) {
            if (HotWiredBridge.isConnected(g.mac)) {
                DeviceState st = getOrCreateState(g.mac);
                if (st.on && st.level > maxLevel) {
                    maxLevel = st.level;
                }
            }
        }
        return maxLevel;
    }

    public int getZoneBatteryBars(GearZone zone) {
        int minBars = Integer.MAX_VALUE;
        for (HotWiredBridge.PairedGear g : zone.devices) {
            if (HotWiredBridge.isConnected(g.mac)) {
                int bars = getOrCreateState(g.mac).batteryBars;
                if (bars >= 0 && bars < minBars) {
                    minBars = bars;
                }
            }
        }
        return minBars == Integer.MAX_VALUE ? -1 : minBars;
    }

    public String formatZoneSummary(GearZone zone) {
        int connectedCount = 0;
        for (HotWiredBridge.PairedGear g : zone.devices) {
            if (HotWiredBridge.isConnected(g.mac)) connectedCount++;
        }
        if (connectedCount == 0) {
            return isConnecting() ? "Connecting..." : "Disconnected • Tap to connect";
        }
        boolean on = isZoneOn(zone);
        int level = getZoneLevel(zone);
        StringBuilder sb = new StringBuilder();
        if (on) {
            sb.append("ON • Level ").append(level).append("/10");
        } else {
            sb.append("OFF");
        }
        if (zone.devices.size() > 1) {
            sb.append(" (").append(connectedCount).append("/").append(zone.devices.size()).append(")");
        }
        int bars = getZoneBatteryBars(zone);
        if (bars >= 0) {
            sb.append(" • Batt ").append(bars * 25).append("%");
        }
        return sb.toString();
    }

    public void connectZone(GearZone zone) {
        for (HotWiredBridge.PairedGear g : zone.devices) {
            if (!HotWiredBridge.isConnected(g.mac) && !connectQueue.contains(g.mac)) {
                connectQueue.add(g.mac);
            }
        }
        processConnectQueue();
        notifyListeners();
    }

    public void connectAllDisconnected() {
        for (GearZone z : zones) {
            for (HotWiredBridge.PairedGear g : z.devices) {
                if (!HotWiredBridge.isConnected(g.mac) && !connectQueue.contains(g.mac)) {
                    connectQueue.add(g.mac);
                }
            }
        }
        processConnectQueue();
        notifyListeners();
    }

    private void processConnectQueue() {
        if (connectingInProgress) return;
        while (!connectQueue.isEmpty()) {
            String nextMac = connectQueue.poll();
            if (nextMac == null || HotWiredBridge.isConnected(nextMac)) {
                continue;
            }
            try {
                boolean started = HotWiredBridge.connect(nextMac);
                if (started) {
                    connectingInProgress = true;
                    lastError = null;
                    mainHandler.removeCallbacks(connectTimeoutRunnable);
                    mainHandler.postDelayed(connectTimeoutRunnable, CONNECT_STEP_TIMEOUT_MS);
                    return;
                } else {
                    lastError = "Bluetooth is off or unavailable";
                }
            } catch (SecurityException se) {
                Log.e(TAG, "Missing Bluetooth permission", se);
                lastError = "Open HotWired on your phone to grant Bluetooth permission";
                connectQueue.clear();
                connectingInProgress = false;
                return;
            }
        }
    }

    public boolean setZoneLevel(GearZone zone, boolean on, int level) {
        boolean anySent = false;
        long now = System.currentTimeMillis();
        int clamped = on ? Math.max(1, Math.min(10, level)) : 0;
        for (HotWiredBridge.PairedGear g : zone.devices) {
            if (HotWiredBridge.sendControl(g.mac, on, clamped)) {
                DeviceState st = getOrCreateState(g.mac);
                st.on = on;
                st.level = clamped;
                st.lastCommandMs = now;
                anySent = true;
            }
        }
        if (anySent) {
            notifyListeners();
        }
        return anySent;
    }

    public void turnAllOff() {
        for (GearZone z : zones) {
            setZoneLevel(z, false, 0);
        }
    }

    private void notifyListeners() {
        mainHandler.post(new Runnable() {
            @Override
            public void run() {
                for (Listener l : listeners) {
                    l.onStateChanged();
                }
            }
        });
    }
}
