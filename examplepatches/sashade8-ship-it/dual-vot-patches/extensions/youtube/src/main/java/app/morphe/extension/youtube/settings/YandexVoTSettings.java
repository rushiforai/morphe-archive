/*
 * Copyright 2026 Dual VoT Patches contributors.
 *
 * Licensed under the GNU General Public License v3.0.
 */

package app.morphe.extension.youtube.settings;

import static java.lang.Boolean.FALSE;
import static java.lang.Boolean.TRUE;
import static app.morphe.extension.shared.settings.Setting.parent;

import app.morphe.extension.shared.settings.BooleanSetting;
import app.morphe.extension.shared.settings.IntegerSetting;
import app.morphe.extension.shared.settings.StringSetting;
import app.morphe.extension.shared.settings.preference.SeekBarPreference;
import app.morphe.extension.shared.settings.preference.SeekBarPreference.SeekBarConfig;

/** Yandex preferences registered with the same keys as previous Dual VoT versions. */
public final class YandexVoTSettings {
    private YandexVoTSettings() {}

    public static final BooleanSetting DUAL_VOT_YANDEX_ENABLED = new BooleanSetting("dualvot_yandex_enabled", FALSE);
    public static final StringSetting DUAL_VOT_YANDEX_TIMER_POSITION = new StringSetting("dualvot_yandex_timer_position", "inside", false, parent(DUAL_VOT_YANDEX_ENABLED));
    public static final BooleanSetting DUAL_VOT_YANDEX_PROGRESS_RING_ENABLED = new BooleanSetting("dualvot_yandex_progress_ring_enabled", TRUE, false, parent(DUAL_VOT_YANDEX_ENABLED));
    public static final StringSetting DUAL_VOT_YANDEX_PROGRESS_RING_COLOR = new StringSetting("dualvot_yandex_progress_ring_color", "#FFC107", false, parent(DUAL_VOT_YANDEX_PROGRESS_RING_ENABLED));
    public static final IntegerSetting DUAL_VOT_YANDEX_PROGRESS_RING_THICKNESS = new IntegerSetting("dualvot_yandex_progress_ring_thickness", 2, false, parent(DUAL_VOT_YANDEX_PROGRESS_RING_ENABLED));
    public static final StringSetting DUAL_VOT_YANDEX_SOURCE_LANGUAGE = new StringSetting("dualvot_yandex_source_language", "auto", false, parent(DUAL_VOT_YANDEX_ENABLED));
    public static final StringSetting DUAL_VOT_YANDEX_TARGET_LANGUAGE = new StringSetting("dualvot_yandex_target_language", "ru", false, parent(DUAL_VOT_YANDEX_ENABLED));
    public static final IntegerSetting DUAL_VOT_YANDEX_TRANSLATION_VOLUME = new IntegerSetting("dualvot_yandex_translation_volume", 100, false, parent(DUAL_VOT_YANDEX_ENABLED));
    public static final IntegerSetting DUAL_VOT_YANDEX_ORIGINAL_AUDIO_VOLUME = new IntegerSetting("dualvot_yandex_original_audio_volume", 30, false, parent(DUAL_VOT_YANDEX_ENABLED));
    public static final BooleanSetting DUAL_VOT_YANDEX_AUDIO_PROXY_ENABLED = new BooleanSetting("dualvot_yandex_audio_proxy_enabled", TRUE, false, parent(DUAL_VOT_YANDEX_ENABLED));
    public static final StringSetting DUAL_VOT_YANDEX_PROXY_URL = new StringSetting("dualvot_yandex_proxy_url", "vot-worker.eu.cc", false, parent(DUAL_VOT_YANDEX_ENABLED));
    public static final BooleanSetting DUAL_VOT_YANDEX_USE_LIVE_VOICES = new BooleanSetting("dualvot_yandex_use_live_voices", TRUE, false, parent(DUAL_VOT_YANDEX_ENABLED));
    public static final StringSetting DUAL_VOT_YANDEX_OAUTH_TOKEN = new StringSetting("dualvot_yandex_oauth_token", "", false, parent(DUAL_VOT_YANDEX_ENABLED));

    static {
        SeekBarPreference.register(new SeekBarConfig(DUAL_VOT_YANDEX_ORIGINAL_AUDIO_VOLUME,
                0, 100, 1, "%"));
        SeekBarPreference.register(new SeekBarConfig(DUAL_VOT_YANDEX_TRANSLATION_VOLUME,
                0, 100, 1, "%"));
        SeekBarPreference.register(new SeekBarConfig(DUAL_VOT_YANDEX_PROGRESS_RING_THICKNESS,
                1, 6, 1, "dp"));
    }

    /** Called at the end of the Morphe Settings initializer, before import or export. */
    @SuppressWarnings("unused")
    public static void initialize() {
        // Preserve the Dual VoT step for the official sliders after Morphe registers them.
        SeekBarPreference.register(new SeekBarConfig(Settings.VOT_ORIGINAL_AUDIO_VOLUME,
                0, 100, 5, "%"));
        SeekBarPreference.register(new SeekBarConfig(Settings.VOT_TRANSLATION_VOLUME,
                0, 100, 5, "%"));
    }
}
