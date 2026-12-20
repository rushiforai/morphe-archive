package dev.jason.gboardpatches.extension.splitkeyboard;

import android.content.SharedPreferences;
import java.lang.reflect.Method;
import java.util.*;
import dev.jason.gboardpatches.extension.core.GboardReflect;
import dev.jason.gboardpatches.extension.flagsettings.GboardFlagRuntimeContext;

public final class GboardSplitKeyboardRuntime {
    private static final String IMMUTABLE_LIST_CLASS = "wns";
    private static final ThreadLocal<Boolean> NATIVE_AUTO_SPLIT_DECISION = new ThreadLocal<>();
    private GboardSplitKeyboardRuntime() {}

    public static boolean applyDeviceEligibility(boolean stockEligible) {
        if (stockEligible) return true;
        if (Boolean.TRUE.equals(NATIVE_AUTO_SPLIT_DECISION.get())) return false;
        try {
            SharedPreferences prefs = GboardFlagRuntimeContext.preferencesOrNull();
            return prefs != null && GboardSplitKeyboardPolicy.resolveDeviceEligibility(stockEligible, GboardSplitKeyboardSettings.readEnabled(prefs));
        } catch (Throwable ignored) { return stockEligible; }
    }

    public static boolean applyWidthEligibility(boolean stockEligible, boolean stockDeviceEligible, boolean admittedDeviceEligible, int availableWidth) {
        return Boolean.TRUE.equals(NATIVE_AUTO_SPLIT_DECISION.get()) ? stockEligible
                : GboardSplitKeyboardPolicy.resolveWidthEligibility(stockEligible, stockDeviceEligible, admittedDeviceEligible, availableWidth);
    }

    public static int applyAccessPointState(String accessPointName, int stockState) {
        try {
            SharedPreferences prefs = GboardFlagRuntimeContext.preferencesOrNull();
            return prefs == null ? stockState : GboardSplitKeyboardPolicy.forceAccessPointState(
                    accessPointName, stockState, GboardSplitKeyboardSettings.readEnabled(prefs));
        } catch (Throwable ignored) { return stockState; }
    }

    public static Object includeAccessPointInOrder(Object stockOrder) {
        try {
            if (!(stockOrder instanceof List<?>)) return stockOrder;
            SharedPreferences prefs = GboardFlagRuntimeContext.preferencesOrNull();
            if (prefs == null || !GboardSplitKeyboardSettings.readEnabled(prefs)) return stockOrder;
            List<String> enforced = GboardSplitKeyboardPolicy.appendSplitAccessPoint((List<?>) stockOrder, true);
            if (enforced.equals(stockOrder)) return stockOrder;
            Method copy = GboardReflect.findMethod(Class.forName(IMMUTABLE_LIST_CLASS, false, stockOrder.getClass().getClassLoader()), "o", Collection.class);
            return copy != null ? copy.invoke(null, enforced) : stockOrder;
        } catch (Throwable ignored) { return stockOrder; }
    }

    public static void afterModeEnvironmentChanged(Object controller) {
        try {
            SharedPreferences prefs = controller == null ? null : GboardFlagRuntimeContext.preferencesOrNull();
            if (prefs == null) return;
            boolean split = GboardSplitKeyboardSettings.readEnabled(prefs), auto = GboardSplitKeyboardSettings.readAutoSplitEnabled(prefs);
            NATIVE_AUTO_SPLIT_DECISION.set(Boolean.TRUE);
            boolean eligible;
            try { eligible = Boolean.TRUE.equals(GboardReflect.invoke(controller, "au")); } finally { NATIVE_AUTO_SPLIT_DECISION.remove(); }
            Integer mode = (Integer) GboardReflect.invoke(controller, "G");
            if (mode != null && GboardSplitKeyboardPolicy.shouldSwitchToSplit(split, auto, eligible, mode)) {
                GboardReflect.invokeWith(controller, "ag", new Class<?>[] { int.class, boolean.class, boolean.class },
                        GboardSplitKeyboardPolicy.SPLIT_KEYBOARD_MODE, false, false);
            }
        } catch (Throwable ignored) {}
    }

    public static boolean interceptSplitAction(Object controller) {
        try {
            SharedPreferences prefs = controller == null ? null : GboardFlagRuntimeContext.preferencesOrNull();
            if (prefs == null) return false;
            Integer mode = (Integer) GboardReflect.invoke(controller, "G");
            if (mode == null || !GboardSplitKeyboardPolicy.shouldRedirectSplitActionToRestore(GboardSplitKeyboardSettings.readEnabled(prefs), mode)) return false;
            GboardReflect.invoke(controller, "O"); return true;
        } catch (Throwable ignored) { return false; }
    }
}
