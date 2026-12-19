package app.template.extension.extension;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

/**
 * Strava's own feature switches, listed with the names and descriptions they
 * ship with.
 *
 * The switches live in the app's preferences as {@code StravaFeature.<name>} and
 * Strava's server sync keeps rewriting those keys, so this screen writes
 * {@code MorpheFeature.<name>} instead. The read wrapper installed by the
 * internal-tools patch consults the Morphe namespace first, which makes an
 * override here authoritative — and it is why this patch depends on that one.
 *
 * Each row is three-state: leaving the switch in the middle (no override) keeps
 * whatever Strava decides for its build and account.
 */
public final class StravaFeatureSwitchActivity extends Activity {

    private static final String MORPHE_PREFIX = "MorpheFeature.";
    private static final String MORPHE_FEATURE_PREFIX = "MorpheFeature.";
    private static final String MORPHE_MASTER = "MorpheFeature.feature-switch-menu-android-prerelease";

    private EditText search;
    private LinearLayout rows;
    private final List<StravaFeatureSwitches.Entry> visible =
            new ArrayList<StravaFeatureSwitches.Entry>();
    private boolean[] overridden;

    private int textColorPrimary = Color.WHITE;
    private int textColorSecondary = Color.LTGRAY;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTheme(android.R.style.Theme_DeviceDefault);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setBackgroundColor(Color.BLACK);

        TextView title = new TextView(this);
        title.setText("Feature switches");
        title.setTextSize(20);
        title.setTextColor(textColorPrimary);
        title.setPadding(dp(20), dp(18), dp(20), dp(4));
        page.addView(title);

        TextView hint = new TextView(this);
        hint.setText("Middle = Strava's own value. Left = force off, right = force on.");
        hint.setTextSize(12);
        hint.setTextColor(textColorSecondary);
        hint.setPadding(dp(20), 0, dp(20), dp(8));
        page.addView(hint);

        search = new EditText(this);
        search.setHint("Filter switches");
        search.setHintTextColor(textColorSecondary);
        search.setTextColor(textColorPrimary);
        search.setSingleLine(true);
        search.setPadding(dp(16), dp(8), dp(16), dp(8));
        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {
            }

            @Override
            public void onTextChanged(CharSequence s, int a, int b, int c) {
                rebuild(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
        LinearLayout.LayoutParams searchParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        searchParams.setMargins(dp(12), dp(4), dp(12), dp(4));
        page.addView(search, searchParams);

        ScrollView scroll = new ScrollView(this);
        rows = new LinearLayout(this);
        rows.setOrientation(LinearLayout.VERTICAL);
        rows.setPadding(dp(16), dp(8), dp(16), dp(24));
        scroll.addView(rows, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        page.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        setContentView(page);
        rebuild("");
    }

    private void rebuild(String filter) {
        rows.removeAllViews();
        visible.clear();
        String needle = filter == null ? "" : filter.trim().toLowerCase();
        for (StravaFeatureSwitches.Entry entry : StravaFeatureSwitches.ENTRIES) {
            if (needle.length() > 0) {
                boolean inName = entry.key.toLowerCase().contains(needle);
                boolean inDescription =
                        entry.description != null && entry.description.toLowerCase().contains(needle);
                if (!inName && !inDescription) {
                    continue;
                }
            }
            visible.add(entry);
        }
        overridden = new boolean[visible.size()];
        int shown = 0;
        for (int index = 0; index < visible.size(); index++) {
            if (shown >= 250) {
                break;
            }
            StravaFeatureSwitches.Entry entry = visible.get(index);
            String morpheKey = MORPHE_FEATURE_PREFIX + entry.key;
            boolean hasOverride = containsOverride(morpheKey);
            overridden[index] = hasOverride;
            rows.addView(row(entry, morpheKey, hasOverride, index));
            shown++;
        }
        if (shown == 0) {
            rows.addView(empty("No switch matches \"" + needle + "\""));
        }
    }

    private View row(final StravaFeatureSwitches.Entry entry, final String morpheKey,
                     boolean hasOverride, final int index) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(0, dp(10), 0, dp(10));

        TextView name = new TextView(this);
        name.setText(entry.key);
        name.setTextSize(13);
        name.setTextColor(textColorPrimary);
        row.addView(name);

        TextView description = new TextView(this);
        description.setText(entry.description == null || entry.description.isEmpty()
                ? "(no description shipped)"
                : entry.description);
        description.setTextSize(12);
        description.setTextColor(textColorSecondary);
        description.setPadding(0, dp(2), 0, dp(4));
        row.addView(description);

        TextView state = new TextView(this);
        state.setText(stateText(hasOverride, entry));
        state.setTextSize(11);
        state.setTextColor(hasOverride ? 0xFF35CCB6 : textColorSecondary);
        state.setPadding(0, 0, 0, dp(4));
        row.addView(state);

        LinearLayout controls = new LinearLayout(this);
        controls.setOrientation(LinearLayout.HORIZONTAL);
        controls.setGravity(Gravity.CENTER_VERTICAL);

        TextView off = new TextView(this);
        off.setText("Force off");
        off.setTextSize(14);
        off.setTextColor(textColorPrimary);
        off.setPadding(0, 0, dp(16), 0);
        off.setClickable(true);
        off.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                set(morpheKey, false);
                overridden[index] = true;
                refresh();
            }
        });

        Switch sw = new Switch(this);
        sw.setChecked(hasOverride
                ? readOverride(morpheKey, entry.shippedDefault)
                : entry.shippedDefault);
        sw.setOnCheckedChangeListener((button, checked) -> {
            set(morpheKey, checked);
            overridden[index] = true;
            refresh();
        });

        TextView on = new TextView(this);
        on.setText("Force on");
        on.setTextSize(14);
        on.setTextColor(textColorPrimary);
        on.setPadding(dp(16), 0, 0, 0);
        on.setClickable(true);
        on.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                set(morpheKey, true);
                overridden[index] = true;
                refresh();
            }
        });

        TextView clear = new TextView(this);
        clear.setText("  Clear");
        clear.setTextSize(14);
        clear.setTextColor(textColorSecondary);
        clear.setClickable(true);
        clear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                clear(morpheKey);
                overridden[index] = false;
                refresh();
            }
        });

        controls.addView(off);
        controls.addView(sw);
        controls.addView(on);
        controls.addView(clear);
        row.addView(controls);

        row.setBackgroundColor(index % 2 == 0 ? 0xFF111111 : Color.BLACK);
        return row;
    }

    private String stateText(boolean hasOverride, StravaFeatureSwitches.Entry entry) {
        if (!hasOverride) {
            return "Middle — Strava ships this " + (entry.shippedDefault ? "ON" : "off");
        }
        return readOverride(MORPHE_FEATURE_PREFIX + entry.key, entry.shippedDefault)
                ? "Forced ON (overrides Strava and its server)"
                : "Forced OFF (overrides Strava and its server)";
    }

    private boolean containsOverride(String key) {
        return getSharedPreferences("com.strava_preferences", MODE_PRIVATE).contains(key);
    }

    private boolean readOverride(String key, boolean fallback) {
        return getSharedPreferences("com.strava_preferences", MODE_PRIVATE)
                .getBoolean(key, fallback);
    }

    private void set(String key, boolean value) {
        getSharedPreferences("com.strava_preferences", MODE_PRIVATE)
                .edit().putBoolean(key, value).apply();
    }

    private void clear(String key) {
        getSharedPreferences("com.strava_preferences", MODE_PRIVATE).edit().remove(key).apply();
    }

    private void refresh() {
        Toast.makeText(this, "Applies on the next Strava start", Toast.LENGTH_SHORT).show();
    }

    private TextView empty(String text) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextColor(textColorSecondary);
        view.setPadding(dp(8), dp(24), dp(8), dp(24));
        return view;
    }

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}