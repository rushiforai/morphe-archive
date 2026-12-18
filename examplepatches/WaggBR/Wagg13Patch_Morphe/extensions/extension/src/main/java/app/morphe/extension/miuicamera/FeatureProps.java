package app.morphe.extension.miuicamera;

/**
 * Forces the camera's hidden "lab" feature flags on, by replacing only the default value
 * of the sysprop read (a real device property still wins). Keys (verified against
 * 6.7.000500.0 callers):
 * <ul>
 *   <li>{@code camera.lab.options} — advanced settings page in CameraPreferenceActivity</li>
 *   <li>{@code camera.polaroid.mode.enabled} — Polaroid mode</li>
 *   <li>{@code camera.photo.manually.focus.enabled} — manual focus in photo mode</li>
 * </ul>
 * None of these depend on Xiaomi sensors/HAL; what each mode actually does still depends on
 * the Camera2 capabilities the host phone exposes.
 */
public final class FeatureProps {
    private FeatureProps() {
    }

    public static boolean bool(String key, boolean def) {
        switch (key) {
            case "camera.lab.options":
            case "camera.polaroid.mode.enabled":
            case "camera.photo.manually.focus.enabled":
                return true;
            default:
                return def;
        }
    }
}
