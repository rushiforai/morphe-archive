package app.lowmist.extension.telegramx.settings;

import android.os.Bundle;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.ResourceUtils;

public final class LowMistSettingsActivity extends BaseSettingsActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle(ResourceUtils.getString("lowmist_settings_title"));

        // Android adds the fragment again by itself if the activity is created again.
        if (savedInstanceState == null) {
            getFragmentManager()
                    .beginTransaction()
                    .replace(android.R.id.content, new LowMistSettingsFragment())
                    .commit();
        }
    }
}
