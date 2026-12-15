package app.morphe.extension.shared.settings.lock;

import static app.morphe.extension.shared.settings.Setting.parentNot;

import app.morphe.extension.shared.settings.EnumSetting;
import app.morphe.extension.shared.settings.IntegerSetting;
import app.morphe.extension.shared.settings.StringSetting;
import app.morphe.extension.shared.settings.lock.SettingsLockMode.LockScope;
import app.morphe.extension.shared.settings.lock.SettingsLockMode.UnlockMethod;

/**
 * Settings declarations for the standalone Settings Lock add-on extension.
 * Defining these outside {@code SharedSettings} keeps the add-on decoupled
 * while registering each setting with Morphe's {@code Setting} registry.
 */
public final class SettingsLockSettings {
    public static final EnumSetting<LockScope> SCOPE =
            new EnumSetting<>("morphe_settings_lock_scope", LockScope.OFF);
    public static final EnumSetting<UnlockMethod> METHOD =
            new EnumSetting<>("morphe_settings_lock_method", UnlockMethod.PIN);
    public static final StringSetting PIN_HASH =
            new StringSetting("morphe_settings_lock_pin_hash", "", false, false);
    public static final IntegerSetting DELAY_SECONDS =
            new IntegerSetting("morphe_settings_lock_delay_seconds", 30, false, parentNot(METHOD, UnlockMethod.PIN));
    public static final StringSetting KEYS =
            new StringSetting("morphe_settings_lock_keys", "");
    public static final StringSetting PENDING_UNLOCKS =
            new StringSetting("morphe_settings_lock_pending_unlocks", "", false, false);

    private SettingsLockSettings() {
    }

    /**
     * Ensures static setting fields are registered before preference inflation or export/import.
     */
    public static void init() {
        // Class initialization registers all Setting instances above.
    }
}
