/*
 * Copyright (C) 2026 brosssh / Jellyfinsta
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.jellyfinsta.extension.instagram.patches.mobileconfig;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import app.jellyfinsta.extension.instagram.patches.reels.ForceVideoSeekbar;
import app.morphe.extension.shared.Logger;

@SuppressWarnings("unused")
public final class OverrideMobileConfigBooleanFlagPatch {
    private static final Map<String, Boolean> OVERRIDES;
    private static volatile Map<String, Boolean> seekbarOverrides;

    // Populated at patch time.
    // The BOGUS key ensures clinit has enough local registers without cloning.
    static {
        OVERRIDES = new HashMap<>();

        OVERRIDES.put("BOGUS", true);
    }

    private static Map<String, Boolean> getSeekbarOverrides() {
        Map<String, Boolean> map = seekbarOverrides;
        if (map != null) {
            return map;
        }
        Map<String, Boolean> created = new HashMap<>();
        // ig_android_reels_litho_migration
        created.put("81973::2", true);  // enable_video_scrubber_item
        created.put("81973::8", true);  // enable_video_scrubber_item_for_ads
        // ig_android_iv_video_scrubber
        created.put("82799::1", false); // enable_scrubber_based_on_video_duration
        // Keep both 82799::6 and 82799::7 false: in Reels Litho scrubber binding, either flag
        // enables View.setEnabled(isPlaying) on the SeekBar, which leaves the bar visible but
        // unresponsive when a Reel mounts before playback starts or while buffering.
        // Do not force 103692::15 (enable_force_scrubber_on_buffering) on either, so unready
        // Reels are not routed into the delayed fallback wrapper.
        created.put("82799::6", false); // enable_scrubber_on_media_playing
        created.put("82799::7", false); // disable_scrubber_on_media_buffering
        created.put("82799::14", false); // enable_scrubber_based_on_video_duration_ads_only
        // ig_android_audio_trends
        created.put("95522::1", false); // skip_scrubber_with_saved_audio
        // ig_android_photos_and_carousels
        created.put("129047::10", true); // enable_segmented_scrubber
        created.put("129047::14", true); // homecoming_enable_segmented_scrubber
        // ig_android_reels_ads_video_scrubber_keyframe_v2
        created.put("71772::0", true);  // is_video_scrubber_enabled
        seekbarOverrides = Collections.unmodifiableMap(created);
        return seekbarOverrides;
    }

    public static long getMobileConfigFlagId(long mobileConfigSpecifier) {
        long shifted = mobileConfigSpecifier >>> 16;
        boolean flag = ((mobileConfigSpecifier >>> 62) & 1L) == 1L;
        return flag ? (shifted & 0xffff) : (shifted & 0xfff);
    }

    // Injection point
    public static Boolean overrideBooleanFlag(
            long mobileConfigSpecifier,
            int mobileConfigCategoryId
    ) {
        String configId = mobileConfigCategoryId + "::" + getMobileConfigFlagId(mobileConfigSpecifier);
        Boolean override = OVERRIDES.getOrDefault(configId, null);
        if (override == null && ForceVideoSeekbar.shouldForceSeekbar()) {
            override = getSeekbarOverrides().getOrDefault(configId, null);
        }
        if (override != null) {
            Boolean logged = override;
            Logger.printInfo(() -> "Overriding flag " + configId + " -> " + logged + ". Original config: " + mobileConfigSpecifier);
        }
        return override;
    }
}
