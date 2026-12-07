package app.saurabh.extension.flipkart;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

import app.saurabh.extension.flipkart.AdSettings.Page;

/**
 * Tiny settings screen with one switch per ad type. Built in code so the patch does not have to
 * add any layout or string resources to the APK.
 * <p>
 * Registered in the manifest by {@code AdBlockSettingsPatch.kt} as an extra launcher entry named
 * "Ad Blocker", so it shows up next to the normal Flipkart icon in the app drawer.
 * <p>
 * The theme has no action bar (see the manifest patch): the title is drawn as part of the content,
 * and the content is padded by the system bar insets, because on newer Android versions apps draw
 * edge-to-edge, under the status bar and navigation bar.
 */
public class AdSettingsActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle("Flipkart Ad Blocker");

        final Context ctx = this;
        final int pad = dp(16);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad, pad, pad);

        TextView title = new TextView(this);
        title.setText("Flipkart Ad Blocker");
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 26);
        title.setPadding(0, dp(8), 0, dp(12));
        root.addView(title);

        TextView header = new TextView(this);
        header.setText("Choose which ads to remove. Changes apply the next time a page loads "
                + "(pull down to refresh the page).");
        header.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        header.setPadding(0, 0, 0, dp(24));
        root.addView(header);

        boolean anyShown = false;
        for (final Page page : Page.values()) {
            if (!page.isPatchedIn()) continue; // that patch was not selected when patching
            anyShown = true;

            Switch toggle = new Switch(this);
            toggle.setText(page.title);
            toggle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
            toggle.setTypeface(Typeface.DEFAULT_BOLD);
            toggle.setChecked(AdSettings.getStoredValue(ctx, page));
            toggle.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton button, boolean isChecked) {
                    AdSettings.setBlockingEnabled(ctx, page, isChecked);
                }
            });
            root.addView(toggle, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

            TextView summary = new TextView(this);
            summary.setText(page.summary);
            summary.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            summary.setTextColor(Color.GRAY);
            summary.setPadding(0, dp(2), 0, dp(20));
            root.addView(summary);
        }

        if (!anyShown) {
            TextView none = new TextView(this);
            none.setText("No ad-block patches are included in this build.");
            none.setGravity(Gravity.CENTER);
            root.addView(none);
        }

        ScrollView scroll = new ScrollView(this);
        scroll.setClipToPadding(false); // content may scroll under the navigation bar area
        scroll.addView(root);

        // Keep the content clear of the status bar / navigation bar / display cutout.
        scroll.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            @SuppressWarnings("deprecation")
            public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                v.setPadding(
                        insets.getSystemWindowInsetLeft(),
                        insets.getSystemWindowInsetTop(),
                        insets.getSystemWindowInsetRight(),
                        insets.getSystemWindowInsetBottom());
                return insets;
            }
        });

        setContentView(scroll);
        scroll.requestApplyInsets();
    }

    private int dp(int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics()));
    }
}
