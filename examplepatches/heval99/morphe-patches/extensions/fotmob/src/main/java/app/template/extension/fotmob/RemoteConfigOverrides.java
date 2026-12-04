package app.template.extension.fotmob;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * Patched in at the start of FotMob's Remote Config boolean getter (String key, boolean default).
 * Answers 0 or 1 when a Patch settings switch forces the key (see RemoteConfigRules), else -1 and the
 * getter runs its stock code. Any failure answers -1.
 */
@SuppressWarnings("unused")
public final class RemoteConfigOverrides {
    private RemoteConfigOverrides() {
    }

    public static int get(String key) {
        try {
            String feature = RemoteConfigRules.featureFor(key);
            if (feature == null) return -1;
            return HevalSettings.isEnabled(feature) ? RemoteConfigRules.valueFor(key) : -1;
        } catch (Throwable ignored) {
            return -1;
        }
    }
}
