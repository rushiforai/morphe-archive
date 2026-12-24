package app.morphe.extension.shared.patches.toolkit;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;
import android.os.Build;
import android.os.PowerManager;

import app.morphe.extension.shared.Logger;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Adaptive hardware thermal governor for Morphe Toolkit operations.
 *
 * Continuously samples device temperatures (Linux sysfs CPU sensors, battery thermistor,
 * and Android 10+ PowerManager thermal status) and dynamically throttles or expands
 * concurrent worker threads to prevent device overheating and thermal throttling.
 */
public class ThermalGovernor {

    private final int maxWorkers;
    private final AtomicInteger activeRunningCount = new AtomicInteger(0);
    private volatile int targetConcurrency;
    private volatile float currentTempC = 0.0f;
    private volatile int currentThermalStatus = 0;
    private volatile String stateLabel = "Cool";
    private volatile int pacingDelayMs = 0;
    private volatile long lastSampleMs = 0L;

    public ThermalGovernor(int maxWorkers) {
        this.maxWorkers = Math.max(1, maxWorkers);
        this.targetConcurrency = this.maxWorkers;
    }

    /**
     * Reads battery temperature in degrees Celsius via sticky Intent.
     */
    public static float readBatteryTemperature(Context context) {
        if (context == null) return 0.0f;
        try {
            Intent intent = context.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            if (intent != null) {
                int tempRaw = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0);
                if (tempRaw > 0) {
                    return tempRaw / 10.0f;
                }
            }
        } catch (Throwable ignored) {}
        return 0.0f;
    }

    /**
     * Reads the highest CPU thermal sensor from /sys/class/thermal.
     */
    public static float readCpuTemperature() {
        float maxTemp = 0.0f;
        try {
            File dir = new File("/sys/class/thermal");
            File[] zones = dir.listFiles((d, name) -> name.startsWith("thermal_zone"));
            if (zones != null) {
                for (File zone : zones) {
                    try {
                        File typeFile = new File(zone, "type");
                        File tempFile = new File(zone, "temp");
                        if (!typeFile.canRead() || !tempFile.canRead()) continue;

                        String type;
                        try (BufferedReader br = new BufferedReader(new FileReader(typeFile))) {
                            type = br.readLine();
                        }
                        if (type == null) continue;
                        type = type.toLowerCase(Locale.US);

                        // Match CPU/SoC clusters
                        boolean isCpuZone = type.contains("cpu") || type.contains("gold")
                                || type.contains("silv") || type.contains("soc")
                                || type.contains("tsens") || type.contains("cluster")
                                || type.contains("ap");
                        if (!isCpuZone) continue;

                        String tempStr;
                        try (BufferedReader br = new BufferedReader(new FileReader(tempFile))) {
                            tempStr = br.readLine();
                        }
                        if (tempStr == null) continue;

                        float temp = Float.parseFloat(tempStr.trim());
                        if (temp > 1000.0f) {
                            temp /= 1000.0f; // millidegrees to degrees C
                        }
                        if (temp >= 20.0f && temp <= 110.0f && temp > maxTemp) {
                            maxTemp = temp;
                        }
                    } catch (Throwable ignored) {}
                }
            }
        } catch (Throwable ignored) {}
        return maxTemp;
    }

    /**
     * Reads Android 10+ (API 29) system thermal status.
     */
    public static int readThermalStatus(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && context != null) {
            try {
                PowerManager pm = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
                if (pm != null) {
                    return pm.getCurrentThermalStatus();
                }
            } catch (Throwable ignored) {}
        }
        return 0; // THERMAL_STATUS_NONE
    }

    /**
     * Updates telemetry and recalculates target concurrency.
     * Rate-limited to at most once every 1.5 seconds to avoid polling overhead.
     */
    public void update(Context context) {
        long now = System.currentTimeMillis();
        if (now - lastSampleMs < 1500L && lastSampleMs != 0L) {
            return;
        }
        lastSampleMs = now;

        float batteryTemp = readBatteryTemperature(context);
        float cpuTemp = readCpuTemperature();
        int status = readThermalStatus(context);

        // Evaluate battery/skin temperature and SoC/CPU die temperature on their own physical scales.
        // Modern flagship SoCs (e.g. Snapdragon/Exynos) routinely sit at 48-60°C under normal I/O
        // while the battery stays cool (~34-38°C), so comparing CPU die temp against battery thresholds
        // causes premature throttling to 1-2 workers.
        // Severity tier: 0 = Cool, 1 = Mild, 2 = Warm, 3 = Hot, 4 = Critical
        int batTier = 0;
        if (batteryTemp >= 46.0f) batTier = 4;
        else if (batteryTemp >= 43.0f) batTier = 3;
        else if (batteryTemp >= 40.5f) batTier = 2;
        else if (batteryTemp >= 38.0f) batTier = 1;

        int cpuTier = 0;
        if (cpuTemp >= 85.0f) cpuTier = 4;
        else if (cpuTemp >= 78.0f) cpuTier = 3;
        else if (cpuTemp >= 70.0f) cpuTier = 2;
        else if (cpuTemp >= 62.0f) cpuTier = 1;

        int osTier = Math.min(4, Math.max(0, status));
        int effectiveTier = Math.max(osTier, Math.max(batTier, cpuTier));

        // Report battery temp for user-facing display when available; fall back to CPU temp otherwise.
        this.currentTempC = batteryTemp > 0.0f ? batteryTemp : cpuTemp;
        this.currentThermalStatus = status;

        int newTarget;
        String label;
        int delay;

        if (effectiveTier >= 4) {
            newTarget = 1;
            label = "Critical";
            delay = 500;
        } else if (effectiveTier == 3) {
            newTarget = Math.min(2, maxWorkers);
            label = "Hot";
            delay = 200;
        } else if (effectiveTier == 2) {
            newTarget = Math.min(3, maxWorkers);
            label = "Warm";
            delay = 0;
        } else if (effectiveTier == 1) {
            newTarget = Math.min(4, maxWorkers);
            label = "Mild";
            delay = 0;
        } else {
            newTarget = maxWorkers;
            label = "Cool";
            delay = 0;
        }

        this.pacingDelayMs = delay;
        this.stateLabel = label;

        if (newTarget != this.targetConcurrency) {
            final float logBat = batteryTemp;
            final float logCpu = cpuTemp;
            Logger.printInfo(() -> String.format(Locale.US,
                    "ThermalGovernor: Scaling concurrency %d -> %d (bat=%.1f°C, cpu=%.1f°C, status=%d, mode=%s)",
                    targetConcurrency, newTarget, logBat, logCpu, currentThermalStatus, stateLabel));
            setTargetConcurrency(newTarget);
        }
    }

    /**
     * Blocks worker until a slot is available under the dynamic concurrency limit or isCancelled is set.
     */
    public synchronized boolean acquireSlot(boolean[] isCancelled) {
        while (!isCancelled[0]) {
            if (activeRunningCount.get() < targetConcurrency) {
                activeRunningCount.incrementAndGet();
                return true;
            }
            try {
                wait(500);
            } catch (InterruptedException e) {
                return false;
            }
        }
        return false;
    }

    /**
     * Releases an active slot and wakes any waiting workers.
     */
    public synchronized void releaseSlot() {
        activeRunningCount.decrementAndGet();
        notifyAll();
    }

    public synchronized void setTargetConcurrency(int target) {
        this.targetConcurrency = Math.max(1, Math.min(maxWorkers, target));
        notifyAll();
    }

    public int getTargetConcurrency() {
        return targetConcurrency;
    }

    public int getActiveRunningCount() {
        return activeRunningCount.get();
    }

    public float getCurrentTempC() {
        return currentTempC;
    }

    public String getStateLabel() {
        return stateLabel;
    }

    public int getPacingDelayMs() {
        return pacingDelayMs;
    }
}
