package dev.jason.gboardpatches.extension.shiftdelete;

import android.content.Context;
import android.os.SystemClock;
import android.view.MotionEvent;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import dev.jason.gboardpatches.extension.swiftkey.GboardSwiftKeyRuntime;

public final class GboardShiftDeleteRuntime {
    private static final ShiftDeleteSession SESSION = new ShiftDeleteSession();
    private static final ShiftDeleteEnabledCache ENABLED = new ShiftDeleteEnabledCache();
    private static final GboardShiftDeleteEventBinding.KeyMapper SESSION_MAPPER = SESSION::key;
    private static volatile GboardShiftDeleteEventBinding binding;
    private static volatile Throwable failure;
    private GboardShiftDeleteRuntime() {}

    public static Object remapInput(Object service, Object event) {
        if (event == null || failure != null || !(service instanceof Context context)) return event;
        try {
            boolean swiftKey = false;
            try { swiftKey = GboardSwiftKeyRuntime.shouldObserveSoftKeys(service); } catch (Throwable ignored) {}
            boolean shiftDelete = isEnabled(context);
            if (!swiftKey && !shiftDelete) return event;
            GboardShiftDeleteEventBinding resolved = bindingFor(event.getClass());
            Object current = event;
            if (swiftKey) {
                try {
                    Object obs = resolved.observeSoftKey(event, (a, c, p) -> GboardSwiftKeyRuntime.onSoftKeyEvent(service, a, c, p));
                    if (obs != null && obs.getClass() == event.getClass()) current = obs;
                } catch (Throwable ignored) {}
            }
            if (!shiftDelete) return current;
            Object mapped = resolved.remap(current, SESSION_MAPPER);
            return mapped != null && mapped.getClass() == event.getClass() ? mapped : current;
        } catch (Throwable error) { failure = error; SESSION.cancel(); return event; }
    }

    public static void onTouchEvent(MotionEvent event) {
        if (event == null || failure != null) return;
        try {
            int action = event.getActionMasked();
            try { GboardSwiftKeyRuntime.onTouch(action); } catch (Throwable ignored) {}
            onTouch(action);
        } catch (Throwable error) { failure = error; SESSION.cancel(); }
    }

    public static Throwable failure() { return failure; }

    public static boolean isEnabled(Context context) {
        Boolean cached = ENABLED.cached();
        return cached != null ? cached : ENABLED.get(SystemClock.elapsedRealtime(),
                () -> GboardPatchesSettings.readRuntimeSetting(context, GboardShiftDeleteSettings::enabled, (Boolean) null));
    }

    public static boolean hasDefiniteSetting() { return ENABLED.cached() != null; }
    public static int mapKey(String action, int code) { return SESSION.key(action, code); }
    public static void onTouch(int actionMasked) {
        if (SESSION.isShiftHeld() && (actionMasked == MotionEvent.ACTION_DOWN || actionMasked == MotionEvent.ACTION_CANCEL)) SESSION.cancel();
    }
    public static void reset() { SESSION.cancel(); }

    private static GboardShiftDeleteEventBinding bindingFor(Class<?> cls) throws ReflectiveOperationException {
        GboardShiftDeleteEventBinding cur = binding;
        return cur != null && cur.eventType() == cls ? cur : (binding = GboardShiftDeleteEventBinding.resolve(cls));
    }
}
