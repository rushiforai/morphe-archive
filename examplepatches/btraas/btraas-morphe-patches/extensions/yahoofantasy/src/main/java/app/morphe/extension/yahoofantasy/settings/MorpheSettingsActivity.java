package app.morphe.extension.yahoofantasy.settings;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.TypedArray;
import android.graphics.Insets;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.Toolbar;

import app.morphe.extension.shared.Utils;

/**
 * Hosts the Morphe settings. Declared in the manifest by the settings patch
 * and opened from a row of the app's Settings screen.
 * <p>
 * The app bar is drawn in the layout instead of using the window action bar, because on
 * Android 15+ the app is drawn edge to edge and the window action bar then overlaps the list.
 */
@SuppressWarnings("deprecation")
public class MorpheSettingsActivity extends Activity {
    /**
     * Light or dark as the app shows it (Configuration.UI_MODE_NIGHT_*), or 0 if unknown.
     * Taken from the screen that opens the settings.
     */
    private static int appNightMode;

    public static void open(Context context) {
        int night = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        if (night != Configuration.UI_MODE_NIGHT_UNDEFINED) appNightMode = night;
        Intent intent = new Intent(context, MorpheSettingsActivity.class);
        if (!(context instanceof Activity)) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
    }

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(newBase);
        if (appNightMode != 0) {
            Configuration override = new Configuration();
            override.uiMode = (newBase.getResources().getConfiguration().uiMode
                    & ~Configuration.UI_MODE_NIGHT_MASK) | appNightMode;
            applyOverrideConfiguration(override);
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Utils.setContext(getApplicationContext());
        super.onCreate(savedInstanceState);

        String title = "Morphe settings";
        setTitle(title);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);

        Toolbar toolbar = new Toolbar(this);
        toolbar.setTitle(title);
        toolbar.setNavigationIcon(themeDrawable(android.R.attr.homeAsUpIndicator));
        toolbar.setNavigationContentDescription("Back");
        toolbar.setNavigationOnClickListener(v -> finish());
        root.addView(toolbar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        FrameLayout container = new FrameLayout(this);
        container.setId(View.generateViewId());
        root.addView(container, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        setContentView(root);

        // Status and navigation bar icons dark on a light screen, light on a dark one.
        WindowInsetsController controller = getWindow().getInsetsController();
        if (controller != null) {
            boolean light = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                    != Configuration.UI_MODE_NIGHT_YES;
            int bars = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                    | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
            controller.setSystemBarsAppearance(light ? bars : 0, bars);
        }

        // Keep the app bar below the status bar, and the list above the navigation bar.
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return WindowInsets.CONSUMED;
        });
        root.post(root::requestApplyInsets);

        if (savedInstanceState == null) {
            getFragmentManager()
                    .beginTransaction()
                    .replace(container.getId(), new YahooPreferenceFragment())
                    .commit();
        }
    }

    private Drawable themeDrawable(int attr) {
        TypedArray array = getTheme().obtainStyledAttributes(new int[]{attr});
        try {
            return array.getDrawable(0);
        } finally {
            array.recycle();
        }
    }
}
