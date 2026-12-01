package app.rvzo.extension.settings;

import android.app.Activity;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import app.rvzo.extension.twitter.RefreshLimit;

/**
 * Settings screen for all RVZO6 patches. Opened from the launcher shortcut "RVZO6 settings".
 * The layout is built in code, so the patch needs no resources.
 */
@SuppressWarnings("unused")
public class RvzoSettingsActivity extends Activity {
    private EditText cooldownInput;
    private EditText olderPagesInput;
    private TextView statusText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setTheme(Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
                ? android.R.style.Theme_DeviceDefault_DayNight
                : android.R.style.Theme_DeviceDefault_Light);
        super.onCreate(savedInstanceState);
        setTitle("RVZO6 settings");

        int pad = dp(20);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad, pad, pad);

        root.addView(heading("Home timeline refresh limit"));
        root.addView(body("After the home timeline gets new posts, more refreshes are blocked "
                + "until the cooldown ends. Scrolling down is limited to a number of older pages "
                + "(about 40 posts each). 0 turns a limit off."));

        cooldownInput = numberInput(RvzoSettings.getInt(
                RvzoSettings.REFRESH_COOLDOWN_MINUTES, RvzoSettings.REFRESH_COOLDOWN_MINUTES_DEFAULT));
        root.addView(label("Refresh cooldown (minutes)"));
        root.addView(cooldownInput);

        olderPagesInput = numberInput(RvzoSettings.getInt(
                RvzoSettings.REFRESH_OLDER_PAGES, RvzoSettings.REFRESH_OLDER_PAGES_DEFAULT));
        root.addView(label("Older pages per refresh"));
        root.addView(olderPagesInput);

        statusText = body("");
        root.addView(statusText);

        Button save = new Button(this);
        save.setText("Save");
        save.setOnClickListener(v -> save());
        LinearLayout.LayoutParams saveParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        saveParams.gravity = Gravity.END;
        saveParams.topMargin = dp(16);
        root.addView(save, saveParams);

        ScrollView scroll = new ScrollView(this);
        scroll.setFitsSystemWindows(true);
        scroll.addView(root);
        setContentView(scroll);
        updateStatus();
    }

    private void save() {
        Integer cooldown = parse(cooldownInput);
        Integer olderPages = parse(olderPagesInput);
        if (cooldown == null || olderPages == null) {
            Toast.makeText(this, "Enter a whole number from 0 to 10000", Toast.LENGTH_SHORT).show();
            return;
        }
        RvzoSettings.putInt(RvzoSettings.REFRESH_COOLDOWN_MINUTES, cooldown);
        RvzoSettings.putInt(RvzoSettings.REFRESH_OLDER_PAGES, olderPages);
        updateStatus();
        Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show();
    }

    private void updateStatus() {
        long minutes = RefreshLimit.minutesUntilNextRefresh();
        statusText.setText(minutes > 0
                ? "Next refresh allowed in " + minutes + " min."
                : "A refresh is allowed now.");
    }

    private static Integer parse(EditText input) {
        try {
            int value = Integer.parseInt(input.getText().toString().trim());
            return value >= 0 && value <= 10_000 ? value : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private EditText numberInput(int value) {
        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setSingleLine(true);
        input.setText(String.valueOf(value));
        return input;
    }

    private TextView heading(String text) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        view.setTypeface(Typeface.DEFAULT_BOLD);
        return view;
    }

    private TextView label(String text) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        view.setPadding(0, dp(16), 0, 0);
        return view;
    }

    private TextView body(String text) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        view.setPadding(0, dp(8), 0, 0);
        return view;
    }

    private int dp(int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics()));
    }
}
