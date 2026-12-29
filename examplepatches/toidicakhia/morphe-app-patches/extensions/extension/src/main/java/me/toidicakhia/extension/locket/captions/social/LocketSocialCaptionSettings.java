/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 */
package me.toidicakhia.extension.locket.captions.social;

import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.settings.FeatureBoolSetting;
import me.toidicakhia.extension.locket.settings.FeatureStringSetting;
import me.toidicakhia.extension.locket.settings.LocketPreferences;

/** Isolated default-off switches and plain, user-authored social-caption fields. */
@SuppressWarnings("unused")
public final class LocketSocialCaptionSettings {
    public static final String MAP_FEATURE_ID = "mapLocationCaption";
    public static final String INSTAGRAM_FEATURE_ID = "instagramCaption";

    public static final FeatureBoolSetting MAP_LOCATION_CAPTION = new FeatureBoolSetting(
            "locket_extra_map_location_caption_enabled", false,
            LocketPreferences.PROVIDER, MAP_FEATURE_ID).desc("Custom local Map URL/coordinate caption; default off");
    public static final FeatureStringSetting MAP_URL = new FeatureStringSetting(
            "locket_extra_map_location_caption_url", "",
            LocketPreferences.PROVIDER, MAP_FEATURE_ID);
    public static final FeatureStringSetting MAP_LATITUDE = new FeatureStringSetting(
            "locket_extra_map_location_caption_latitude", "",
            LocketPreferences.PROVIDER, MAP_FEATURE_ID);
    public static final FeatureStringSetting MAP_LONGITUDE = new FeatureStringSetting(
            "locket_extra_map_location_caption_longitude", "",
            LocketPreferences.PROVIDER, MAP_FEATURE_ID);
    public static final FeatureStringSetting MAP_LABEL = new FeatureStringSetting(
            "locket_extra_map_location_caption_label", "",
            LocketPreferences.PROVIDER, MAP_FEATURE_ID);

    public static final FeatureBoolSetting INSTAGRAM_CAPTION = new FeatureBoolSetting(
            "locket_extra_instagram_caption_enabled", false,
            LocketPreferences.PROVIDER, INSTAGRAM_FEATURE_ID).desc("Custom local branded text with optional opaque ID; default off");
    public static final FeatureStringSetting INSTAGRAM_USERNAME = new FeatureStringSetting(
            "locket_extra_instagram_caption_username", "",
            LocketPreferences.PROVIDER, INSTAGRAM_FEATURE_ID);
    public static final FeatureStringSetting INSTAGRAM_ID = new FeatureStringSetting(
            "locket_extra_instagram_caption_id", "",
            LocketPreferences.PROVIDER, INSTAGRAM_FEATURE_ID);

    private LocketSocialCaptionSettings() {}

    /** Small public marker for the parent to forward from LocketSettings. */
    public static void markMapLocationCaptionPatchApplied() {
        LocketSettings.markApplied(MAP_FEATURE_ID);
    }

    /** Small public marker for the parent to forward from LocketSettings. */
    public static void markInstagramCaptionPatchApplied() {
        LocketSettings.markApplied(INSTAGRAM_FEATURE_ID);
    }

    public static void openSettings(android.app.Activity activity) {
        LocketSocialCaptionDialog.show(activity);
    }

    public static boolean isMapEnabled() {
        return MAP_LOCATION_CAPTION.isActive();
    }

    public static boolean isInstagramEnabled() {
        return INSTAGRAM_CAPTION.isActive();
    }

    public static MapLocationCaption.Spec mapSpec() {
        return new MapLocationCaption.Spec(
                MAP_URL.get(), MAP_LATITUDE.get(), MAP_LONGITUDE.get(), MAP_LABEL.get());
    }

    public static InstagramCaption.Spec instagramSpec() {
        return new InstagramCaption.Spec(INSTAGRAM_USERNAME.get(), INSTAGRAM_ID.get());
    }
}
