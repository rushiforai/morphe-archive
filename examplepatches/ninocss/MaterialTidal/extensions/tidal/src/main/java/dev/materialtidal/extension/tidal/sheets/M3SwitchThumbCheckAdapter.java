package dev.materialtidal.extension.tidal.sheets;

/**
 * Pure-SDK Compose {@code Function2} placeholder for the Material 3 Switch checked thumb icon.
 * {@code ExpressiveSheetsAndMenusPatch} attaches TIDAL's obfuscated {@code Function2} interface
 * and replaces {@link #invoke(Object, Object)} with a Compose lambda drawing {@code ic_check}.
 */
@SuppressWarnings("unused")
public final class M3SwitchThumbCheckAdapter {
    public static final M3SwitchThumbCheckAdapter INSTANCE_ENABLED = new M3SwitchThumbCheckAdapter(true);
    public static final M3SwitchThumbCheckAdapter INSTANCE_DISABLED = new M3SwitchThumbCheckAdapter(false);

    public final boolean enabled;

    private M3SwitchThumbCheckAdapter(boolean enabled) {
        this.enabled = enabled;
    }

    public Object invoke(Object composer, Object changed) {
        return null;
    }
}
