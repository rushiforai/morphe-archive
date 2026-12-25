package io.github.forsigh.waze.extension.audioapps.settings;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import io.github.forsigh.waze.extension.audioapps.Brand;

/**
 * The patches a build carries that have nothing to switch: the ones that run on their own.
 *
 * <p>They used to sit inline at the bottom of the panel, where a dozen dead names competed with the
 * rows a tap can change. Their titles and states come in as extras from the panel, so this screen
 * never grows its own copy of the catalogue and cannot disagree with it.
 */
public final class RuntimePatchesActivity extends Activity {

    public static final String EXTRA_TITLES = "runtime_titles";
    public static final String EXTRA_BUILT = "runtime_built";
    /** One line per title saying what the patch does; null entries fall back to the build status. */
    public static final String EXTRA_WHAT = "runtime_what";

    private Brand.Palette palette;
    private boolean night;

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

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        Tr.init(this);
        KeepWazeForeground.apply(this);
        palette = Brand.palette(this, getIntent());
        night = palette.night;

        getWindow().setStatusBarColor(panelColor());
        getWindow().setNavigationBarColor(panelColor());
        int ui = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        if (android.os.Build.VERSION.SDK_INT >= 26) {
            ui |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        }
        getWindow().getDecorView().setSystemUiVisibility(night ? 0 : ui);

        String[] titles = getIntent().getStringArrayExtra(EXTRA_TITLES);
        String[] whats = getIntent().getStringArrayExtra(EXTRA_WHAT);
        boolean[] built = getIntent().getBooleanArrayExtra(EXTRA_BUILT);
        if (titles == null || built == null || built.length != titles.length) {
            titles = new String[0];
            built = new boolean[0];
        }

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setBackgroundColor(panelColor());

        page.addView(header());

        ScrollView scroll = new ScrollView(this);
        scroll.setClipToPadding(false);
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(0, dp(4), 0, dp(24));

        list.addView(paragraph(Tr.t("These patches are wired into Waze and have no switch. Rebuild the APK with different options to change them.")));

        if (hasBuilt(built)) {
            list.addView(section(Tr.t("Built into this APK")));
            for (int i = 0; i < titles.length; i++) {
                if (built[i]) {
                    list.addView(row(titles[i], what(whats, i), true));
                }
            }
        }
        if (hasMissing(built)) {
            list.addView(section(Tr.t("Not in this build")));
            for (int i = 0; i < titles.length; i++) {
                if (!built[i]) {
                    list.addView(row(titles[i], what(whats, i), false));
                }
            }
        }

        scroll.addView(list);
        page.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(panelColor());
        final ScrollView scrolling = scroll;
        final int padBottom = dp(24);
        root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public android.view.WindowInsets onApplyWindowInsets(View view, android.view.WindowInsets insets) {
                int top = insets.getSystemWindowInsetTop();
                int bottom = insets.getSystemWindowInsetBottom();
                view.setPadding(0, top, 0, 0);
                scrolling.setPadding(0, 0, 0, padBottom + bottom);
                return insets;
            }
        });
        root.addView(page, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        setContentView(root);
    }

    private boolean hasBuilt(boolean[] built) {
        for (boolean b : built) {
            if (b) {
                return true;
            }
        }
        return false;
    }

    private boolean hasMissing(boolean[] built) {
        for (boolean b : built) {
            if (!b) {
                return true;
            }
        }
        return false;
    }

    private View header() {
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(8), dp(8), dp(20), dp(8));

        TextView back = new TextView(this);
        back.setText("\u2039");
        back.setTextSize(28);
        back.setTextColor(textColor());
        back.setGravity(Gravity.CENTER);
        back.setContentDescription(Tr.t("Back"));
        back.setPadding(dp(12), dp(8), dp(12), dp(8));
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        header.addView(back, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView title = new TextView(this);
        title.setText(Tr.t("Runtime patches"));
        title.setTextSize(20);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(textColor());
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        params.leftMargin = dp(4);
        header.addView(title, params);
        return header;
    }

    private View paragraph(String text) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(14);
        view.setTextColor(mutedColor());
        view.setPadding(dp(20), dp(4), dp(20), dp(12));
        return view;
    }

    private View section(String label) {
        TextView view = new TextView(this);
        view.setText(Tr.upper(label));
        view.setTextSize(12);
        view.setLetterSpacing(0.08f);
        view.setTextColor(mutedColor());
        view.setPadding(dp(20), dp(18), dp(20), dp(6));
        return view;
    }

    private static String what(String[] whats, int i) {
        return whats == null || i >= whats.length ? null : whats[i];
    }

    private View row(String title, String what, boolean built) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(dp(20), dp(12), dp(20), dp(12));
        row.setMinimumHeight(dp(52));

        TextView name = new TextView(this);
        name.setText(title);
        name.setTextSize(16);
        name.setTextColor(textColor());
        if (!built) {
            name.setAlpha(0.75f);
        }
        row.addView(name);

        TextView sub = new TextView(this);
        sub.setText(built ? (what != null ? what : Tr.t("Built in. No switch."))
                : (what != null ? what + " " + Tr.t("Not in this build.") : Tr.t("Not in this build.")));
        sub.setTextSize(13);
        sub.setTextColor(mutedColor());
        sub.setPadding(0, dp(3), 0, 0);
        row.addView(sub);

        View line = new View(this);
        line.setBackgroundColor(palette.divider);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(0.5f)));
        lp.leftMargin = dp(20);
        row.addView(line, lp);
        return row;
    }
}
