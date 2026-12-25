package app.purepatches.extension;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

public final class SettingsActivity extends Activity {
    private static final int BACKGROUND = 0xFF121212;
    private static final int CARD = 0xFF1E1E1E;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Prefs.setContext(this);
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(BACKGROUND);
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        int padding = dp(20);
        list.setPadding(padding, padding, padding, padding);
        scroll.addView(list);

        TextView title = new TextView(this);
        title.setText("Victorshx Patches");
        title.setTextColor(Color.WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24f);
        title.setPadding(0, dp(8), 0, dp(16));
        list.addView(title);

        addSwitch(list, "Disable analytics", "Stops usage tracking, advertising attribution and crash reports", Prefs.ANALYTICS);
        addSwitch(list, "Hide promotions", "Hides promotional cards, banners, suggestions and pop-ups", Prefs.PROMOTIONS);
        addSwitch(list, "Hide typing status", "Stops telling your chat partner when you are typing or recording", Prefs.TYPING);
        addSwitch(list, "Disable rating prompt", "Stops the app from asking you to rate it", Prefs.RATING);
        addSwitch(list, "Disable update prompt", "Hides the prompt to install a newer version", Prefs.UPDATE);
        addSwitch(list, "Notification support", "Restores push notifications when using microG", Prefs.NOTIFICATIONS);
        addSwitch(list, "Facebook sign-in support", "Signs in with Facebook through the browser instead of the Facebook app", Prefs.FACEBOOK);
        addSwitch(list, "Unlock premium", "Treats your account as fully subscribed in the app", Prefs.PREMIUM);

        setContentView(scroll);
    }

    private void addSwitch(LinearLayout parent, String titleText, String summaryText, final String key) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackgroundColor(CARD);
        int padding = dp(14);
        row.setPadding(padding, padding, padding, padding);
        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        );
        rowParams.bottomMargin = dp(10);
        row.setLayoutParams(rowParams);

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView title = new TextView(this);
        title.setText(titleText);
        title.setTextColor(Color.WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        title.setPadding(0, 0, dp(12), 0);

        TextView summary = new TextView(this);
        summary.setText(summaryText);
        summary.setTextColor(0xFFAAAAAA);
        summary.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        summary.setPadding(0, dp(2), dp(12), 0);

        texts.addView(title);
        texts.addView(summary);

        Switch toggle = new Switch(this);
        toggle.setChecked(Prefs.isEnabled(key));
        toggle.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                Prefs.setEnabled(buttonView.getContext(), key, isChecked);
            }
        });

        row.addView(texts);
        row.addView(toggle);
        parent.addView(row);
    }

    private int dp(int value) {
        return Math.round(TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value,
            getResources().getDisplayMetrics()
        ));
    }
}
