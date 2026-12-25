package com.hfbauman.morphe.extension.hotwired;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothGatt;
import android.content.Context;
import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Reflection bridge to com.hotwired.mec's existing BLE service and paired-device storage.
 * Keeps zero compile-time coupling to app classes so no app classes are ever duplicated in the .mpe DEX.
 */
public final class HotWiredBridge {
    public static final String TAG = "HotWiredAA";
    public static final String ACTION_LINK_STATUS = "linkstatus";
    public static final String ACTION_MSG = "msgss";

    private HotWiredBridge() {}

    public static final class PairedGear {
        public final String name;
        public final String mac;
        public final String location;

        public PairedGear(String name, String mac, String location) {
            this.name = name != null ? name : "";
            this.mac = mac != null ? mac : "";
            this.location = location != null ? location : "";
        }
    }

    public static List<PairedGear> getPairedDevices(Context context) {
        List<PairedGear> result = new ArrayList<>();
        try {
            Class<?> spUtils = Class.forName("com.hotwired.util.SPUtils");
            Method getDeviceList = spUtils.getMethod("getDeviceList", Context.class);
            Object listObj = getDeviceList.invoke(null, context);
            if (!(listObj instanceof List)) {
                return result;
            }
            List<?> rawList = (List<?>) listObj;
            for (Object item : rawList) {
                if (item == null) continue;
                Class<?> cls = item.getClass();
                String name = invokeString(cls, item, "getName");
                String mac = invokeString(cls, item, "getMac");
                // Note: the upstream app spells this getter "getLacation"
                String loc = invokeString(cls, item, "getLacation");
                if (mac != null && !mac.isEmpty()) {
                    result.add(new PairedGear(name, mac, loc));
                }
            }
        } catch (Throwable t) {
            Log.e(TAG, "Failed to read paired devices from SPUtils", t);
        }
        return result;
    }

    @SuppressWarnings("unchecked")
    public static List<BluetoothGatt> getConnectedGatts() {
        try {
            Class<?> bleSvc = Class.forName("com.hotwired.service.BluetoothService");
            Field listField = bleSvc.getField("bluetoothGattList");
            Object listObj = listField.get(null);
            if (listObj instanceof List) {
                return new ArrayList<>((List<BluetoothGatt>) listObj);
            }
        } catch (Throwable t) {
            Log.e(TAG, "Failed to read bluetoothGattList", t);
        }
        return Collections.emptyList();
    }

    public static BluetoothGatt findConnectedGatt(String mac) {
        if (mac == null || mac.isEmpty()) return null;
        for (BluetoothGatt gatt : getConnectedGatts()) {
            try {
                if (gatt != null && gatt.getDevice() != null
                        && mac.equalsIgnoreCase(gatt.getDevice().getAddress())) {
                    return gatt;
                }
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    public static boolean isConnected(String mac) {
        return findConnectedGatt(mac) != null;
    }

    /**
     * Initiates a BLE connection via HotWired's BluetoothService singleton.
     * Must be called on the main thread (BluetoothService creates Handlers on first init).
     */
    public static boolean connect(String mac) throws SecurityException {
        if (mac == null || mac.isEmpty()) return false;
        if (isConnected(mac)) return true;
        try {
            Class<?> bleSvc = Class.forName("com.hotwired.service.BluetoothService");
            Method getInstance = bleSvc.getMethod("getInstance");
            Object instance = getInstance.invoke(null);
            Method initBleAdapter = bleSvc.getMethod("initBleAdapter");
            initBleAdapter.invoke(instance);

            Field adapterField = bleSvc.getField("mbluetoothAdapter");
            BluetoothAdapter adapter = (BluetoothAdapter) adapterField.get(null);
            if (adapter == null) {
                adapter = BluetoothAdapter.getDefaultAdapter();
            }
            if (adapter == null || !adapter.isEnabled()) {
                return false;
            }

            Method connectMethod = bleSvc.getMethod("connect", String.class, BluetoothAdapter.class);
            Object res = connectMethod.invoke(instance, mac, adapter);
            return Boolean.TRUE.equals(res);
        } catch (java.lang.reflect.InvocationTargetException ite) {
            if (ite.getCause() instanceof SecurityException) {
                throw (SecurityException) ite.getCause();
            }
            Log.e(TAG, "Failed to connect to " + mac, ite);
            return false;
        } catch (Throwable t) {
            Log.e(TAG, "Failed to connect to " + mac, t);
            return false;
        }
    }

    /**
     * Sends a heat control command to the connected device.
     *
     * @param mac   Device MAC address
     * @param on    true to turn on, false to turn off
     * @param level Heat level 1..10 (ignored when on == false)
     */
    public static boolean sendControl(String mac, boolean on, int level) {
        BluetoothGatt gatt = findConnectedGatt(mac);
        if (gatt == null) {
            return false;
        }
        int clamped = on ? Math.max(1, Math.min(10, level)) : 0;
        String statusHex = on ? "01" : "00";
        String levelHex = String.format(Locale.US, "%02X", clamped);
        String packet = "AA" + statusHex + levelHex + "0000000055";
        try {
            Class<?> bleSvc = Class.forName("com.hotwired.service.BluetoothService");
            Method sendOrder = bleSvc.getMethod("sendOrder", String.class, BluetoothGatt.class);
            sendOrder.invoke(null, packet, gatt);
            return true;
        } catch (Throwable t) {
            Log.e(TAG, "Failed to send BLE order " + packet + " to " + mac, t);
            return false;
        }
    }

    /**
     * Parses HotWired's battery byte (hex string) into 0..4 bars, or -1 if not reported.
     */
    public static int parseBatteryBars(String batteryHex) {
        if (batteryHex == null || batteryHex.isEmpty()) return -1;
        try {
            int val = Integer.parseInt(batteryHex, 16) & 0xFF;
            int present = (val >> 4) & 0x0F;
            if (present == 0) return -1;
            return val & 0x07;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static String invokeString(Class<?> cls, Object target, String methodName) {
        try {
            Method m = cls.getMethod(methodName);
            Object v = m.invoke(target);
            return v != null ? v.toString() : "";
        } catch (Throwable ignored) {
            return "";
        }
    }
}
