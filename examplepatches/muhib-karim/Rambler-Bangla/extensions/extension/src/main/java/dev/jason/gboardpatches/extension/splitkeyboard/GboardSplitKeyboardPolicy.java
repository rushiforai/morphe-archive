package dev.jason.gboardpatches.extension.splitkeyboard;

import java.util.*;

public final class GboardSplitKeyboardPolicy {
    public static final String SPLIT_ACCESS_POINT = "split";
    public static final int ENABLED_ACCESS_POINT_STATE = 2, UNAVAILABLE_ACCESS_POINT_STATE = 5, SPLIT_KEYBOARD_MODE = 4;
    private GboardSplitKeyboardPolicy() {}

    public static boolean resolveDeviceEligibility(boolean stockEligible, boolean enabled) { return stockEligible || enabled; }
    public static boolean resolveWidthEligibility(boolean stockEligible, boolean stockDeviceEligible, boolean admittedDeviceEligible, int availableWidth) {
        return stockEligible || (!stockDeviceEligible && admittedDeviceEligible && availableWidth > 0);
    }
    public static int forceAccessPointState(String name, int stockState, boolean enabled) {
        return enabled && SPLIT_ACCESS_POINT.equals(name) && stockState == UNAVAILABLE_ACCESS_POINT_STATE ? ENABLED_ACCESS_POINT_STATE : stockState;
    }
    public static List<String> appendSplitAccessPoint(List<?> stockOrder, boolean enabled) {
        List<String> result = new ArrayList<>();
        if (stockOrder != null) for (Object item : stockOrder) if (item instanceof String && !result.contains(item)) result.add((String) item);
        if (enabled && !result.contains(SPLIT_ACCESS_POINT)) result.add(SPLIT_ACCESS_POINT);
        return result;
    }
    public static boolean shouldSwitchToSplit(boolean splitEnabled, boolean autoSplitEnabled, boolean stockEligible, int currentMode) {
        return splitEnabled && autoSplitEnabled && stockEligible && currentMode != SPLIT_KEYBOARD_MODE;
    }
    public static boolean shouldRedirectSplitActionToRestore(boolean splitEnabled, int currentMode) {
        return splitEnabled && currentMode == SPLIT_KEYBOARD_MODE;
    }
}
