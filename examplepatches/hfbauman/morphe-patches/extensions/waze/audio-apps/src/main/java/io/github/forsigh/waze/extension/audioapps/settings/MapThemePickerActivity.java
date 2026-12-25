package io.github.forsigh.waze.extension.audioapps.settings;

import android.app.Activity;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import io.github.forsigh.waze.extension.audioapps.Brand;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/**
 * Picks the map theme for one slot (day or night).
 *
 * <p>The list is the whole catalogue plus Stock. A pick only writes the preference; the skins are
 * read while Waze starts, so the panel's restart bar is what applies it. Waze's own settings screen
 * cannot host this, so the screen is built here in the same visual language as the panel.
 */
public final class MapThemePickerActivity extends Activity {

    private Brand.Palette palette;

    private boolean night;
    private String slot;
    private String current;
    private boolean picked;

    private int dp(float value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                getResources().getDisplayMetrics()));
    }

    private int panelColor() {
        return palette.bg;
    }

    private int textColor() {
        return palette.text;
    }

    private int mutedColor() {
        return palette.muted;
    }

    private int dividerColor() {
        return palette.divider;
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        Tr.init(this);
        KeepWazeForeground.apply(this);
        palette = Brand.palette(this, getIntent());
        night = palette.night;
        slot = getIntent() == null ? MapThemeHook.KEY_DAY : getIntent().getStringExtra("slot");
        if (!MapThemeHook.KEY_NIGHT.equals(slot)) {
            slot = MapThemeHook.KEY_DAY;
        }
        current = ForsighSettings.text(this, slot, MapThemeHook.STOCK);

        getWindow().setStatusBarColor(panelColor());
        getWindow().setNavigationBarColor(panelColor());
        int ui = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        if (android.os.Build.VERSION.SDK_INT >= 26) {
            ui |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        }
        getWindow().getDecorView().setSystemUiVisibility(night ? 0 : ui);

        final FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(panelColor());
        root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public android.view.WindowInsets onApplyWindowInsets(View view, android.view.WindowInsets insets) {
                view.setPadding(0, insets.getSystemWindowInsetTop(), 0,
                        insets.getSystemWindowInsetBottom());
                return insets;
            }
        });

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);

        page.addView(header());
        page.addView(subtitle());

        ScrollView scroll = new ScrollView(this);
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);

        List<String> names = new ArrayList<>();
        names.add(MapThemeHook.STOCK);
        names.addAll(MapThemeHook.names());
        boolean first = true;
        for (String name : names) {
            if (!first) {
                View hairline = new View(this);
                hairline.setBackgroundColor(dividerColor());
                list.addView(hairline, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, 1));
            }
            first = false;
            list.addView(row(name));
        }
        scroll.addView(list);
        page.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        root.addView(page, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        setContentView(root);
    }

    private View header() {
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(8), dp(10), dp(16), dp(10));

        TextView back = text("\u2039", 30, textColor(), false);
        back.setGravity(Gravity.CENTER);
        back.setContentDescription(Tr.t("Back"));
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        header.addView(back, new LinearLayout.LayoutParams(dp(48), dp(48)));

        TextView title = text(MapThemeHook.KEY_NIGHT.equals(slot) ? Tr.t("Night map") : Tr.t("Day map"),
                20, textColor(), true);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        params.leftMargin = dp(8);
        header.addView(title, params);
        return header;
    }

    private View subtitle() {
        TextView view = text(Tr.t("Picked here, applied when Waze restarts."), 13, mutedColor(), false);
        view.setPadding(dp(20), 0, dp(20), dp(10));
        return view;
    }

    private View row(String name) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(56));
        row.setPadding(dp(20), dp(10), dp(20), dp(10));
        row.setBackgroundColor(panelColor());

        String display = MapThemeHook.STOCK.equals(name) ? Tr.t(MapThemeHook.STOCK) : name;
        TextView label = text(display, 17, textColor(), false);
        row.addView(label, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        if (name.equals(current)) {
            TextView check = text("\u2713", 18, palette.accent, true);
            check.setTypeface(check.getTypeface(), Typeface.BOLD);
            row.addView(check);
        }

        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (picked) {
                    return;
                }
                picked = true;
                ForsighSettings.setText(MapThemePickerActivity.this, slot, name);
                ForsighSettings.markPending(MapThemePickerActivity.this, slot);
                // Write the palette now, while nothing is reading it: Waze runs its own skin unpack
                // during start-up, so a launch-time rewrite can land in the middle of that and leave
                // the map surface blank. Picking is the one moment the files are ours to touch.
                // Off the main thread (eight skin files), and the panel closes only once they are written.
                final android.content.Context app = getApplicationContext();
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        MapThemeHook.prepare(app);
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                setResult(RESULT_OK);
                                finish();
                            }
                        });
                    }
                }, "forsigh-map-theme").start();
            }
        });
        return row;
    }

    private TextView text(String value, float size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, size);
        view.setTextColor(color);
        if (bold) {
            view.setTypeface(view.getTypeface(), Typeface.BOLD);
        }
        return view;
    }
}
