package app.yair.extension.runcam;

import android.app.Activity;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.view.WindowInsets;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * The screen behind Profile -> More services -> "Privacy patches".
 * Lists what the patches changed, plus the connection log for troubleshooting.
 * Colors are set by hand so the text is readable in both light and dark mode.
 */
@SuppressWarnings({"unused", "deprecation"})
public final class PatchInfoActivity extends Activity {
    private static final String[] CHANGES = {
            "No Google. The original app checked its license through the Play Store every time it opened. "
                    + "That check and the built-in Google code are removed.",
            "No location.",
            "RunCam doesn't connect to the internet, but it still needs the Network permission. Android requires it "
                    + "for any connection, even to your camera over Wi-Fi. If you turn it off, the camera won't connect. "
                    + "Links open in other apps, and only after you confirm.",
            "No access to your phone's camera or system settings.",
    };

    private int textColor;
    private int dimTextColor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        boolean dark = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        setTheme(dark ? android.R.style.Theme_Material_NoActionBar : android.R.style.Theme_Material_Light_NoActionBar);
        super.onCreate(savedInstanceState);
        setTitle("Privacy patches");

        int background = dark ? Color.rgb(18, 18, 18) : Color.WHITE;
        textColor = dark ? Color.rgb(240, 240, 240) : Color.rgb(20, 20, 20);
        dimTextColor = dark ? Color.rgb(180, 180, 180) : Color.rgb(90, 90, 90);
        getWindow().getDecorView().setBackgroundColor(background);
        if (!dark) {
            // Dark status bar icons on the white background.
            int flags = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            if (Build.VERSION.SDK_INT >= 26) flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            getWindow().getDecorView().setSystemUiVisibility(flags);
        }

        int padding = dp(24);
        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(padding, padding, padding, padding);
        column.setBackgroundColor(background);

        TextView title = text("Privacy patches", 30, textColor);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        column.addView(title);

        TextView intro = text("These changes were made by Yair's Morphe Patches, not by RunCam:", 18, textColor);
        intro.setPadding(0, dp(12), 0, dp(12));
        column.addView(intro);

        for (String change : CHANGES) {
            TextView item = text("•  " + change, 18, textColor);
            item.setPadding(0, 0, 0, dp(10));
            column.addView(item);
        }

        TextView logTitle = text("Connection log", 20, textColor);
        logTitle.setTypeface(Typeface.DEFAULT_BOLD);
        logTitle.setPadding(0, dp(28), 0, dp(4));
        column.addView(logTitle);

        column.addView(text("Never sent anywhere. You can select and copy it.", 14, dimTextColor));

        TextView log = text(ConnectionLog.text(), 13, textColor);
        log.setTypeface(Typeface.MONOSPACE);
        log.setTextIsSelectable(true);
        log.setPadding(0, dp(10), 0, 0);
        column.addView(log);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(background);
        scroll.addView(column);
        // Keep the text clear of the status and navigation bars on edge-to-edge screens.
        scroll.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsets onApplyWindowInsets(View view, WindowInsets insets) {
                view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                        insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
                return insets;
            }
        });
        setContentView(scroll);
    }

    private TextView text(String value, int sizeSp, int color) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextColor(color);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        view.setLineSpacing(0, 1.15f);
        return view;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
