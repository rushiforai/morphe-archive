package app.morphe.extension.torque;

import android.os.Process;

import java.util.Map;

@SuppressWarnings("unused")
public final class Arm64Patch {
    private Arm64Patch() {
    }

    /**
     * Injection point. Adds the surface plot to the list of chart types, except in a 64-bit
     * process: the library that draws it only exists for 32-bit.
     */
    public static Object putChart(Map<Object, Object> charts, Object name, Object chart) {
        if (Process.is64Bit()) return null;
        return charts.put(name, chart);
    }
}
