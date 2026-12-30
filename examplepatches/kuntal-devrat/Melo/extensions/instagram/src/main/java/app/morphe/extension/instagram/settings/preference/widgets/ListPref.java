/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
*/


package app.morphe.extension.instagram.settings.preference.widgets;

import android.content.Context;
import android.preference.ListPreference;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import app.morphe.extension.instagram.settings.Settings;
import app.morphe.extension.shared.ResourceUtils;
import android.preference.Preference;
import app.morphe.extension.instagram.settings.preference.Helper;

public class ListPref extends ListPreference {
    private static Helper helper;

    public ListPref(Context context) {
        super(InstagramPreferenceStyle.dialogContext(context));
        helper = new Helper(context);
        init();
    }

    public ListPref(Context context, AttributeSet attrs) {
        super(context, attrs);
        helper = new Helper(context);
        init();
    }

    public ListPref(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        helper = new Helper(context);
        init();
    }

    private void init() {
        setOnPreferenceChangeListener(new OnPreferenceChangeListener() {
            @Override
            public boolean onPreferenceChange(Preference preference, Object newValue) {
                helper.setValue(preference,newValue);
                return true;
            }
        });
    }

    @Override
    protected void onSetInitialValue(boolean restoreValue, Object defaultValue) {
        super.onSetInitialValue(restoreValue, defaultValue);
        String key = getKey();

        CharSequence[] entries = new CharSequence[]{};
        CharSequence[] entriesValues = new CharSequence[]{};
        // Flag codes doesnt have _ in them
        if(key.contains("_")){
            if (key == Settings.CUSTOMISE_STORY_TIMESTAMP.key) {
                entries = ResourceUtils.getStringArray("piko_array_customise_story_timestamp");
                entriesValues = ResourceUtils.getStringArray("piko_array_customise_story_timestamp_val");
            } else if (Settings.DOWNLOAD_CONFLICT_POLICY.key.equals(key)) {
                entries = ResourceUtils.getStringArray("piko_array_download_conflict_policy");
                entriesValues = ResourceUtils.getStringArray("piko_array_download_conflict_policy_val");
            } else if (Settings.GLASS_BLUR_RADIUS.key.equals(key)) {
                entries = ResourceUtils.getStringArray("piko_array_glass_blur_radius");
                entriesValues = ResourceUtils.getStringArray("piko_array_glass_blur_radius_val");
            } else if (Settings.GLASS_REFRACTION.key.equals(key)) {
                entries = ResourceUtils.getStringArray("piko_array_glass_refraction");
                entriesValues = ResourceUtils.getStringArray("piko_array_glass_refraction_val");
            } else if (Settings.GLASS_OPACITY.key.equals(key)) {
                entries = ResourceUtils.getStringArray("piko_array_glass_opacity");
                entriesValues = ResourceUtils.getStringArray("piko_array_glass_opacity_val");
            } else if (Settings.GLASS_TINT.key.equals(key)) {
                entries = ResourceUtils.getStringArray("piko_array_glass_tint");
                entriesValues = ResourceUtils.getStringArray("piko_array_glass_tint_val");
            } else if (Settings.GLASS_PILL_HEIGHT.key.equals(key)) {
                entries = ResourceUtils.getStringArray("piko_array_glass_height");
                entriesValues = ResourceUtils.getStringArray("piko_array_glass_height_val");
            } else if (Settings.GLASS_SIDE_MARGIN.key.equals(key)) {
                entries = ResourceUtils.getStringArray("piko_array_glass_side_margin");
                entriesValues = ResourceUtils.getStringArray("piko_array_glass_side_margin_val");
            } else if (Settings.GLASS_ROUNDNESS.key.equals(key)) {
                entries = ResourceUtils.getStringArray("piko_array_glass_roundness");
                entriesValues = ResourceUtils.getStringArray("piko_array_glass_roundness_val");
            } else if (Settings.REEL_SEEK_BAR_OFFSET_DP.key.equals(key)) {
                entries = ResourceUtils.getStringArray("piko_array_reel_seek_bar_offset");
                entriesValues = ResourceUtils.getStringArray("piko_array_reel_seek_bar_offset_val");
            } else if (Settings.REEL_SEEK_BAR_TOUCH_HEIGHT.key.equals(key)) {
                entries = ResourceUtils.getStringArray("piko_array_reel_seek_bar_touch_height");
                entriesValues = ResourceUtils.getStringArray("piko_array_reel_seek_bar_touch_height_val");
            } else if (Settings.APP_LOCK_TIMEOUT.key.equals(key)) {
                entries = ResourceUtils.getStringArray("piko_array_app_lock_timeout");
                entriesValues = ResourceUtils.getStringArray("piko_array_app_lock_timeout_val");
            } else if (Settings.UPLOAD_QUALITY_APPLIES_TO.key.equals(key)) {
                entries = ResourceUtils.getStringArray("piko_array_upload_quality_applies_to");
                entriesValues = ResourceUtils.getStringArray("piko_array_upload_quality_applies_to_val");
            } else if (Settings.UPLOAD_VIDEO_BITRATE.key.equals(key)) {
                entries = ResourceUtils.getStringArray("piko_array_upload_video_bitrate");
                entriesValues = ResourceUtils.getStringArray("piko_array_upload_video_bitrate_val");
            } else if (Settings.UPLOAD_VIDEO_RESOLUTION.key.equals(key)) {
                entries = ResourceUtils.getStringArray("piko_array_upload_video_resolution");
                entriesValues = ResourceUtils.getStringArray("piko_array_upload_video_resolution_val");
            } else if (Settings.UPLOAD_FRAME_RATE.key.equals(key)) {
                entries = ResourceUtils.getStringArray("piko_array_upload_frame_rate");
                entriesValues = ResourceUtils.getStringArray("piko_array_upload_frame_rate_val");
            } else if (Settings.UPLOAD_PHOTO_QUALITY.key.equals(key)) {
                entries = ResourceUtils.getStringArray("piko_array_upload_photo_quality");
                entriesValues = ResourceUtils.getStringArray("piko_array_upload_photo_quality_val");
            } else if (Settings.UPLOAD_PHOTO_SIZE.key.equals(key)) {
                entries = ResourceUtils.getStringArray("piko_array_upload_photo_size");
                entriesValues = ResourceUtils.getStringArray("piko_array_upload_photo_size_val");
            } else if (Settings.INSTANTS_TRANSCODE_BITRATE.key.equals(key)) {
                entries = ResourceUtils.getStringArray("piko_array_instants_transcode_bitrate");
                entriesValues = ResourceUtils.getStringArray("piko_array_instants_transcode_bitrate_val");
            } else if (Settings.INSTANTS_TRANSCODE_FRAME_RATE.key.equals(key)) {
                entries = ResourceUtils.getStringArray("piko_array_instants_transcode_frame_rate");
                entriesValues = ResourceUtils.getStringArray("piko_array_instants_transcode_frame_rate_val");
            } else if (Settings.ROUNDED_POST_CORNER_RADIUS.key.equals(key)
                    || Settings.ROUNDED_STORY_CORNER_RADIUS.key.equals(key)
                    || Settings.ROUNDED_REEL_CORNER_RADIUS.key.equals(key)) {
                entries = ResourceUtils.getStringArray("piko_array_rounded_corner_radius");
                entriesValues = ResourceUtils.getStringArray("piko_array_rounded_corner_radius_val");
            } else if (key == Settings.CHANGE_LIKE_ANIMATION.key) {
                entries = ResourceUtils.getStringArray("piko_array_change_like_animation");
                entriesValues = ResourceUtils.getStringArray("piko_array_change_like_animation_val");
            }
        } else {
            entries = ResourceUtils.getStringArray("piko_array_recmd_flag_states");
            entriesValues = ResourceUtils.getStringArray("piko_array_recmd_flag_states_val");
        }

        setEntries(entries);
        setEntryValues(entriesValues);
    }

    @Override
    protected View onCreateView(ViewGroup parent) {
        return InstagramPreferenceStyle.createPreferenceView(getContext(), InstagramPreferenceStyle.TRAILING_CHEVRON);
    }

    @Override
    protected void onBindView(View view) {
        InstagramPreferenceStyle.bindText(this, view);
    }
}
