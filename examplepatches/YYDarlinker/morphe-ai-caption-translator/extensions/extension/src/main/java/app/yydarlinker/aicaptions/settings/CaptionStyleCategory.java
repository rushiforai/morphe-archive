package app.yydarlinker.aicaptions.settings;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceCategory;
import android.util.AttributeSet;

import app.yydarlinker.aicaptions.appearance.MorpheCaptionStyleMirror;

/** Framework preferences have no visibility flag. Keep detached rows with their original order. */
@SuppressWarnings("deprecation")
public final class CaptionStyleCategory extends PreferenceCategory
        implements SharedPreferences.OnSharedPreferenceChangeListener {
    private final SharedPreferences preferences;
    private CaptionSettingsPreference follow, size, opacity;

    public CaptionStyleCategory(Context context, AttributeSet attrs) {
        super(context, attrs);
        preferences = context.getSharedPreferences("morphe_prefs", Context.MODE_PRIVATE);
    }

    @Override protected void onAttachedToActivity() {
        if (follow == null) {
            follow = (CaptionSettingsPreference) findPreference("ai_caption_follow_official");
            size = (CaptionSettingsPreference) findPreference("ai_caption_text_size");
            opacity = (CaptionSettingsPreference) findPreference("ai_caption_background_opacity");
        }
        preferences.registerOnSharedPreferenceChangeListener(this);
        updateRows();
        super.onAttachedToActivity();
    }

    @Override protected void onPrepareForRemoval() {
        preferences.unregisterOnSharedPreferenceChangeListener(this);
        super.onPrepareForRemoval();
    }

    @Override public void onSharedPreferenceChanged(SharedPreferences prefs, String key) {
        if (key == null || MorpheCaptionStyleMirror.ENABLED.equals(key)
                || MorpheCaptionStyleMirror.ANDROID_STYLE.equals(key)) updateRows();
    }

    private void updateRows() {
        var mirror = MorpheCaptionStyleMirror.get(getContext());
        mirror.refresh();
        boolean mirrored = mirror.snapshot() != null;
        show(follow, mirrored);
        show(size, !mirrored);
        show(opacity, !mirrored);
    }

    private void show(CaptionSettingsPreference row, boolean visible) {
        if (visible) {
            if (row.getParent() == null) addPreference(row);
            row.refresh();
        } else if (row.getParent() == this) removePreference(row);
    }
}
