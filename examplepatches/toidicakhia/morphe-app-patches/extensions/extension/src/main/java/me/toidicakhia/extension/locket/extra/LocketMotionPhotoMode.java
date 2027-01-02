package me.toidicakhia.extension.locket.extra;

import android.content.Context;
import android.content.SharedPreferences;

import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.settings.FeatureBoolSetting;
import me.toidicakhia.extension.locket.settings.LocketPreferences;

import static me.toidicakhia.extension.locket.LocketSettings.MOTION_PHOTO_STILL;
import static me.toidicakhia.extension.locket.LocketSettings.MOTION_PHOTO_VIDEO;

enum LocketMotionPhotoMode {
    DEFAULT("locket.motion_photos_default", null),
    STILL("locket.motion_photos_still", MOTION_PHOTO_STILL),
    VIDEO("locket.motion_photos_video", MOTION_PHOTO_VIDEO);

    private final String labelKey;
    private final FeatureBoolSetting override;

    LocketMotionPhotoMode(String labelKey, FeatureBoolSetting override) {
        this.labelKey = labelKey;
        this.override = override;
    }

    static LocketMotionPhotoMode current() {
        if (STILL.isAvailable() && MOTION_PHOTO_STILL.get()) return STILL;
        if (VIDEO.isAvailable() && MOTION_PHOTO_VIDEO.get()) return VIDEO;
        return DEFAULT;
    }

    boolean isAvailable() {
        return override == null || override.isApplied();
    }

    String label() {
        return LocketStrings.t(labelKey);
    }

    void save(Context host) {
        if (!isAvailable()) return;
        SharedPreferences prefs = LocketPreferences.getForWrite(host);
        if (prefs == null) return;
        SharedPreferences.Editor editor = prefs.edit();
        if (STILL.isAvailable()) editor.putBoolean(MOTION_PHOTO_STILL.key(), this == STILL);
        if (VIDEO.isAvailable()) editor.putBoolean(MOTION_PHOTO_VIDEO.key(), this == VIDEO);
        editor.apply();
    }
}
