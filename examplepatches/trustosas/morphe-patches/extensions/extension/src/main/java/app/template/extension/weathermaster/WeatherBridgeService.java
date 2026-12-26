package app.template.extension.weathermaster;

import android.app.Service;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Binder;
import android.os.IBinder;
import android.os.Process;

import app.template.extension.bridge.BridgeConstants;
import app.template.extension.bridge.BridgeLog;
import app.template.extension.bridge.IWeatherBridge;

/**
 * AIDL service bound by the patched Niagara Launcher to pull the latest forecast. Calls from any
 * other app are rejected.
 */
public class WeatherBridgeService extends Service {

    private final IWeatherBridge.Stub binder = new IWeatherBridge.Stub() {
        @Override
        public int getVersion() {
            enforceCaller();
            return BridgeConstants.VERSION;
        }

        @Override
        public String getWeatherJson() {
            enforceCaller();
            return WeatherMasterBridge.readPayload(WeatherBridgeService.this);
        }

        @Override
        public String refreshAndGetWeatherJson(long minAgeMillis) {
            enforceCaller();
            long started = System.currentTimeMillis();
            String result = WeatherMasterBridge.refreshIfStale(WeatherBridgeService.this, minAgeMillis);
            if (BridgeLog.enabled()) {
                BridgeLog.log("refresh request answered after "
                    + (System.currentTimeMillis() - started) + " ms");
            }
            return result;
        }
    };

    @Override
    public IBinder onBind(Intent intent) {
        BridgeLog.init(this);
        WeatherMasterBridge.lastBindAt = System.currentTimeMillis();
        BridgeLog.log("Niagara bound");
        return binder;
    }

    @Override
    public boolean onUnbind(Intent intent) {
        WeatherMasterBridge.lastUnbindAt = System.currentTimeMillis();
        BridgeLog.log("Niagara unbound");
        return false;
    }

    @Override
    public void onDestroy() {
        BridgeLog.log("service destroyed");
        super.onDestroy();
    }

    private void enforceCaller() {
        int uid = Binder.getCallingUid();
        if (uid == Process.myUid()) {
            return;
        }
        String[] packages = getPackageManager().getPackagesForUid(uid);
        if (packages != null) {
            for (String name : packages) {
                if (BridgeConstants.NIAGARA_PACKAGE.equals(name)) {
                    return;
                }
            }
        }
        throw new SecurityException("Caller " + uid + " may not read weather data");
    }
}
