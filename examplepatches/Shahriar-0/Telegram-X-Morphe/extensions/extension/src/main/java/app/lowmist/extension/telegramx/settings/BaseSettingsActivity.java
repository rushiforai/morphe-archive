package app.lowmist.extension.telegramx.settings;

import android.app.Activity;
import android.os.Build;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.Utils;

/**
 * A screen with the style of the Android settings. It uses nothing of Telegram X, so it cannot break with an update.
 */
public abstract class BaseSettingsActivity extends Activity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        // Before anything else, as the theme is used while creating the activity.
        setTheme(Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
                ? android.R.style.Theme_DeviceDefault_DayNight
                : android.R.style.Theme_DeviceDefault_Light);
        super.onCreate(savedInstanceState);

        // Android can open this activity again without opening the app first.
        if (!Utils.isContextSet()) Utils.setContext(getApplicationContext());

        if (getActionBar() != null) getActionBar().setDisplayHomeAsUpEnabled(true);

        // Newer Android versions draw the app behind the navigation bar and keyboard.
        View content = findViewById(android.R.id.content);
        content.setOnApplyWindowInsetsListener((view, insets) -> {
            view.setPadding(
                    insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                    insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom()
            );
            return insets.consumeSystemWindowInsets();
        });
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
