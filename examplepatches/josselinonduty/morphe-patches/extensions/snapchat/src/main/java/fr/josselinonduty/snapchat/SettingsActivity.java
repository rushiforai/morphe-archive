package fr.josselinonduty.snapchat;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Lists a control for each patch present in the build, styled like Snapchat's own Settings. A
 * patch declares itself with a {@code <meta-data>} flag in the manifest, so absent patches get no
 * control.
 */
public final class SettingsActivity extends Activity {
    static final String META_PREFIX = "fr.josselinonduty.snapchat.feature.";

    private static final String[][][] SECTIONS = {
        {
            {"Appearance"},
            {Features.AMOLED, "AMOLED black", "Makes the dark theme true black"},
        },
        {
            {"Tabs"},
            {StartTab.KEY, "Default tab", "Opens when Snapchat starts"},
            {Features.MAP_TAB, "Map tab", "Shown in the tab bar"},
            {Features.STORIES_TAB, "Stories tab", "Shown in the tab bar"},
            {Features.SPOTLIGHT_TAB, "Spotlight tab", "Shown in the tab bar"},
            {Features.GAMES_TAB, "Games tab", "Shown in the tab bar"},
        },
        {
            {"Camera"},
            {Cameras.DEFAULT, "Default camera", "Opens when Snapchat starts"},
            {Cameras.FRONT, "Front camera", "Snapchat acts as if it had none"},
            {Cameras.BACK, "Back camera", "Snapchat acts as if it had none"},
        },
        {
            {"Chat"},
            {Features.MY_AI, "Hide My AI", "Removes it from the Chat list, the shortcuts and the contacts"},
            {Features.HIDE_GAMES, "Hide Games", "Removes the shortcut at the top of the Chat list"},
            {Features.TEAM_SNAPCHAT, "Hide Team Snapchat", "Removes it from the Chat list and the contacts"},
        },
        {
            {"Snapchat+"},
            {Features.PLUS, "Unlock Snapchat+ locally",
                    "Only unlocks what the app does on the phone. Subscription requests and analytics are blocked"},
        },
        {
            {"Developer"},
            {Features.DEVELOPER, "Developer mode",
                    "Logs screens, taps and every request to logcat (tag SnapDev). Nothing is sent anywhere"},
        },
        {
            {"Privacy"},
            {Features.ADS, "Disable ads", "Also blocks analytics uploads"},
            {Features.LOCATION, "Disable location", "Stops Snapchat reading your location"},
        },
    };

    /** Switches that store a removal, so they are shown on while their tab is kept. */
    private static final List<String> REMOVALS = Arrays.asList(
            Features.MAP_TAB, Features.STORIES_TAB, Features.SPOTLIGHT_TAB, Features.GAMES_TAB);

    private int background;
    private int text;
    private int detail;
    private int track;
    private int menu;
    private TextView note;
    private TextView button;
    private Spinner startTab;
    private Spinner defaultCamera;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        boolean night = (getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        boolean amoled = metaData(this).getBoolean(META_PREFIX + Features.AMOLED, false)
                && Features.isOn(Features.AMOLED);
        background = night ? (amoled ? 0xFF000000 : 0xFF121212) : 0xFFFFFFFF;
        text = night ? 0xFFF5F5F5 : 0xFF16191C;
        detail = night ? 0xFF9BA1A8 : 0xFF656D78;
        track = night ? 0xFF4A4E54 : 0xFFD6D9DE;
        menu = night ? 0xFF242629 : 0xFFFFFFFF;
        getWindow().setStatusBarColor(background);
        getWindow().setNavigationBarColor(background);
        getWindow().getDecorView().setSystemUiVisibility(night ? 0
                : View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);

        LinearLayout list = column();
        list.setPadding(dp(16), dp(4), dp(16), dp(24));
        addSections(list);
        list.addView(restartButton());

        ScrollView scroll = new ScrollView(this);
        scroll.addView(list);

        LinearLayout page = column();
        page.setBackgroundColor(background);
        page.setFitsSystemWindows(true);
        page.addView(header(), new LinearLayout.LayoutParams(-1, dp(56)));
        page.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(page);
    }

    private void addSections(LinearLayout list) {
        SharedPreferences prefs = Features.prefs(this);
        Bundle flags = metaData(this);
        for (String[][] section : SECTIONS) {
            boolean titled = false;
            for (int i = 1; i < section.length; i++) {
                String[] row = section[i];
                if (!flags.getBoolean(META_PREFIX + row[0], false)) continue;
                if (!titled) {
                    TextView title = label(section[0][0], 16, text, Style.DEMI);
                    title.setPadding(0, dp(20), 0, dp(8));
                    list.addView(title);
                    titled = true;
                }
                list.addView(control(prefs, row));
            }
        }
    }

    private View control(SharedPreferences prefs, String[] entry) {
        switch (entry[0]) {
            case StartTab.KEY:
                startTab = spinner(entry[1]);
                fillStartTab(prefs);
                return spinnerRow(entry, startTab);
            case Cameras.DEFAULT:
                defaultCamera = spinner(entry[1]);
                fillDefaultCamera(prefs);
                return spinnerRow(entry, defaultCamera);
            default:
                return row(prefs, entry);
        }
    }

    private View header() {
        FrameLayout bar = new FrameLayout(this);
        TextView title = label("Patch settings", 20, text, Style.DEMI);
        title.setGravity(Gravity.CENTER);
        bar.addView(title, new FrameLayout.LayoutParams(-1, -1));

        View back = new Chevron();
        back.setContentDescription("Back");
        back.setOnClickListener(v -> finish());
        bar.addView(back, new FrameLayout.LayoutParams(dp(56), -1, Gravity.START));
        return bar;
    }

    private View row(SharedPreferences prefs, String[] entry) {
        Switch toggle = new Switch(this);
        toggle.setShowText(false);
        toggle.setTrackDrawable(states(size(48, 28, track), size(48, 28, Style.BLUE)));
        GradientDrawable thumb = size(24, 24, 0xFFFFFFFF);
        toggle.setThumbDrawable(new InsetDrawable(thumb, dp(2)));
        toggle.setThumbTintList(ColorStateList.valueOf(0xFFFFFFFF));
        toggle.setBackground(null);
        toggle.setContentDescription(entry[1]);
        boolean removal = REMOVALS.contains(entry[0]);
        toggle.setChecked(prefs.getBoolean(entry[0], Features.defaultOn(entry[0])) != removal);
        toggle.setOnCheckedChangeListener(
                (view, checked) -> {
                    prefs.edit().putBoolean(entry[0], checked != removal).commit();
                    fillStartTab(prefs);
                    fillDefaultCamera(prefs);
                    updateRestartTexts();
                });

        View row = entryRow(entry, toggle);
        row.setOnClickListener(v -> toggle.toggle());
        return row;
    }

    private Spinner spinner(String description) {
        Spinner spinner = new Spinner(this, Spinner.MODE_DROPDOWN);
        spinner.setContentDescription(description);
        spinner.setPopupBackgroundDrawable(Style.pill(menu, dp(12)));
        spinner.getBackground().setTint(detail);
        return spinner;
    }

    private View spinnerRow(String[] entry, Spinner spinner) {
        View row = entryRow(entry, spinner);
        row.setOnClickListener(v -> spinner.performClick());
        return row;
    }

    private void fillDefaultCamera(SharedPreferences prefs) {
        if (defaultCamera == null) return;
        List<String> names = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        names.add(null);
        labels.add("Automatic");
        if (prefs.getBoolean(Cameras.FRONT, true)) {
            names.add(Cameras.FRONT_FACING);
            labels.add("Front");
        }
        if (prefs.getBoolean(Cameras.BACK, true)) {
            names.add(Cameras.BACK_FACING);
            labels.add("Back");
        }
        fill(defaultCamera, prefs, Cameras.DEFAULT, names, labels);
    }

    private void fillStartTab(SharedPreferences prefs) {
        if (startTab == null) return;
        List<String> names = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        names.add(null);
        labels.add("Automatic");
        for (String[] tab : StartTab.available(metaData(this))) {
            names.add(tab[0]);
            labels.add(tab[1]);
        }
        fill(startTab, prefs, StartTab.KEY, names, labels);
    }

    /** Offers {@code labels} in a dropdown that stores the matching name, or nothing for a null one. */
    private void fill(Spinner spinner, SharedPreferences prefs, String key,
            List<String> names, List<String> labels) {
        int chosen = names.indexOf(prefs.getString(key, null));
        if (chosen < 0) {
            prefs.edit().remove(key).commit();
            chosen = 0;
        }

        spinner.setOnItemSelectedListener(null);
        spinner.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, labels) {
            @Override
            public View getView(int position, View recycled, ViewGroup parent) {
                return style(super.getView(position, recycled, parent));
            }

            @Override
            public View getDropDownView(int position, View recycled, ViewGroup parent) {
                TextView item = style(super.getView(position, recycled, parent));
                item.setMinWidth(dp(160));
                item.setPadding(dp(16), dp(12), dp(16), dp(12));
                return item;
            }

            private TextView style(View view) {
                TextView item = (TextView) view;
                item.setTextSize(16);
                item.setTextColor(text);
                Style.font(item, Style.MEDIUM);
                return item;
            }
        });
        spinner.setSelection(chosen, false);
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                prefs.edit().putString(key, names.get(position)).commit();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private View entryRow(String[] entry, View control) {
        LinearLayout texts = column();
        texts.addView(label(entry[1], 16, text, Style.MEDIUM));
        texts.addView(label(entry[2], 13, detail, Style.REGULAR));

        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(56));
        row.setPadding(0, dp(8), 0, dp(8));
        row.addView(texts, new LinearLayout.LayoutParams(0, -2, 1));
        row.addView(control);
        return row;
    }

    private View restartButton() {
        note = label("", 13, detail, Style.REGULAR);
        note.setGravity(Gravity.CENTER);
        note.setPadding(0, dp(24), 0, dp(12));

        button = label("", 17, 0xFF000000, Style.DEMI);
        updateRestartTexts();
        button.setGravity(Gravity.CENTER);
        button.setBackground(Style.pill(Style.YELLOW, dp(26)));
        button.setOnClickListener(this::restart);

        LinearLayout block = column();
        block.addView(note);
        block.addView(button, new LinearLayout.LayoutParams(-1, dp(52)));
        return block;
    }

    private LinearLayout column() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        return layout;
    }

    private TextView label(String value, int size, int color, String font) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        Style.font(view, font);
        return view;
    }

    private GradientDrawable size(int width, int height, int color) {
        GradientDrawable shape = Style.pill(color, dp(height) / 2f);
        shape.setSize(dp(width), dp(height));
        return shape;
    }

    private static StateListDrawable states(GradientDrawable off, GradientDrawable on) {
        StateListDrawable drawable = new StateListDrawable();
        drawable.addState(new int[] {android.R.attr.state_checked}, on);
        drawable.addState(new int[0], off);
        return drawable;
    }

    static Bundle metaData(Context context) {
        try {
            ApplicationInfo info = context.getPackageManager()
                    .getApplicationInfo(context.getPackageName(), PackageManager.GET_META_DATA);
            if (info.metaData != null) return info.metaData;
        } catch (PackageManager.NameNotFoundException ignored) {
            // Our own package always exists.
        }
        return new Bundle();
    }

    /**
     * Android only revokes a permission once the app is gone, so closing is the only way to
     * apply "Disable location" while a location permission is granted.
     */
    private boolean mustClose() {
        return metaData(this).getBoolean(META_PREFIX + Features.LOCATION, false)
                && !LocationPolicy.toRevoke(this).isEmpty();
    }

    private void updateRestartTexts() {
        if (mustClose()) {
            note.setText("Snapchat will close. Reopen it after a few seconds.");
            button.setText("Close Snapchat");
        } else {
            note.setText("Restart Snapchat to apply changes.");
            button.setText("Restart Snapchat");
        }
    }

    private void restart(View view) {
        if (mustClose()) {
            try {
                LocationPolicy.apply(getApplicationContext());
            } catch (Exception error) {
                Log.e("PatchSettings", "location policy failed", error);
            }
            finishAffinity();
            Runtime.getRuntime().exit(0);
        }
        Intent launch = getPackageManager().getLaunchIntentForPackage(getPackageName());
        if (launch == null) return;
        startActivity(Intent.makeRestartActivityTask(launch.getComponent()));
        Runtime.getRuntime().exit(0);
    }

    private int dp(int value) {
        return Style.dp(this, value);
    }

    private final class Chevron extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        Chevron() {
            super(SettingsActivity.this);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(2) * 1.2f);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            paint.setColor(text);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float x = dp(18);
            float y = getHeight() / 2f;
            Path path = new Path();
            path.moveTo(x + dp(8), y - dp(8));
            path.lineTo(x, y);
            path.lineTo(x + dp(8), y + dp(8));
            canvas.drawPath(path, paint);
        }
    }
}
