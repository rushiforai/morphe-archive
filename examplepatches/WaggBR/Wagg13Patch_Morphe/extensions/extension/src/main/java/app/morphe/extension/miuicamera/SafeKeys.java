package app.morphe.extension.miuicamera;

import android.hardware.camera2.CameraCharacteristics;

/**
 * Null-safe {@link CameraCharacteristics#get(CameraCharacteristics.Key)}.
 *
 * The Xiaomi camera resolves many CameraCharacteristics constants by reflection
 * ({@code p133dq.a.a(name)} reads fields by name). On stock Android 13 those fields do not
 * exist, so the Key objects stay null, and {@code characteristics.get(nullKey)} throws a
 * NullPointerException ("getNativeKey on a null object") instead of returning null for an
 * absent key. Callers already null-check the RESULT of get() (a key can legitimately be
 * absent on a device), so returning null for a null key preserves their logic.
 */
public final class SafeKeys {
    private SafeKeys() {
    }

    public static Object get(CameraCharacteristics characteristics, CameraCharacteristics.Key<?> key) {
        if (characteristics == null || key == null) {
            return null;
        }
        return characteristics.get(key);
    }
}
