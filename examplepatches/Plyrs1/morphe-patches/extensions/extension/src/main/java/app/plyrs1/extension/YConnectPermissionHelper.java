package app.plyrs1.extension;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.le.BluetoothLeScanner;
import android.bluetooth.le.ScanCallback;
import android.bluetooth.le.ScanFilter;
import android.bluetooth.le.ScanSettings;
import android.util.Log;

import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * Runtime safety wrappers for Y-Connect optional-permissions patch.
 * Prevents SecurityException crashes when Android Bluetooth/Location permissions are denied.
 */
public final class YConnectPermissionHelper {
    private static final String TAG = "YConnectPermPatch";

    private YConnectPermissionHelper() {
    }

    public static void safeStartScan(BluetoothLeScanner scanner, ScanCallback callback) {
        if (scanner == null || callback == null) {
            return;
        }
        try {
            scanner.startScan(callback);
        } catch (SecurityException e) {
            Log.w(TAG, "Ignoring SecurityException in startScan: " + e.getMessage());
        }
    }

    public static void safeStartScan(
            BluetoothLeScanner scanner,
            List<ScanFilter> filters,
            ScanSettings settings,
            ScanCallback callback
    ) {
        if (scanner == null || callback == null) {
            return;
        }
        try {
            scanner.startScan(filters, settings, callback);
        } catch (SecurityException e) {
            Log.w(TAG, "Ignoring SecurityException in filtered startScan: " + e.getMessage());
        }
    }

    public static Set<BluetoothDevice> safeGetBondedDevices(BluetoothAdapter adapter) {
        if (adapter == null) {
            return Collections.emptySet();
        }
        try {
            Set<BluetoothDevice> devices = adapter.getBondedDevices();
            return devices != null ? devices : Collections.emptySet();
        } catch (SecurityException e) {
            Log.w(TAG, "Ignoring SecurityException in getBondedDevices: " + e.getMessage());
            return Collections.emptySet();
        }
    }
}
