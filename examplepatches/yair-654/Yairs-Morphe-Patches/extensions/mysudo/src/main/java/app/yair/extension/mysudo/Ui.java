package app.yair.extension.mysudo;

import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Builds the added screens. Colors are set by hand so the text is readable in both light and dark mode. */
final class Ui {
    /** The app's font draws "fi" and "ff" as one joined shape, which looks like a mistake in words like "file". */
    private static final String SEPARATE_LETTERS = "'liga' 0";

    private final Context context;
    final int background;
    final int text;
    final int dimText;
    private final int card;
    private final int accent;
    private final int onAccent;

    Ui(Context context) {
        this.context = context;
        boolean dark = (context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        background = dark ? Color.rgb(18, 18, 18) : Color.WHITE;
        text = dark ? Color.rgb(240, 240, 240) : Color.rgb(20, 20, 20);
        dimText = dark ? Color.rgb(185, 185, 185) : Color.rgb(85, 85, 85);
        card = dark ? Color.rgb(36, 36, 38) : Color.rgb(242, 243, 246);
        accent = dark ? Color.rgb(140, 180, 255) : Color.rgb(28, 88, 200);
        onAccent = dark ? Color.rgb(10, 30, 70) : Color.WHITE;
    }

    int dp(int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    LinearLayout column() {
        LinearLayout column = new LinearLayout(context);
        column.setOrientation(LinearLayout.VERTICAL);
        return column;
    }

    TextView text(String value, int sizeSp, int color) {
        TextView view = new TextView(context);
        view.setFontFeatureSettings(SEPARATE_LETTERS);
        view.setText(value);
        view.setTextColor(color);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        view.setLineSpacing(0, 1.15f);
        return view;
    }

    /** The app's own font has no bold version, so the letters are drawn thicker. */
    TextView title(String value, int sizeSp) {
        TextView view = text(value, sizeSp, text);
        view.getPaint().setFakeBoldText(true);
        view.setAccessibilityHeading(true);
        return view;
    }

    /** A rounded panel with a title, some text and numbered steps. More views can be added under them. */
    LinearLayout card(String title, String intro, String... steps) {
        LinearLayout panel = column();
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(card);
        shape.setCornerRadius(dp(16));
        panel.setBackground(shape);
        panel.setPadding(dp(18), dp(16), dp(18), dp(18));
        panel.addView(title(title, 18));
        if (intro != null) panel.addView(text(intro, 16, dimText), below(6));
        for (int i = 0; i < steps.length; i++) {
            LinearLayout row = new LinearLayout(context);
            TextView number = text((i + 1) + ".", 16, text);
            number.getPaint().setFakeBoldText(true);
            row.addView(number, new LinearLayout.LayoutParams(dp(26), ViewGroup.LayoutParams.WRAP_CONTENT));
            row.addView(text(steps[i], 16, text),
                    new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            panel.addView(row, below(10));
        }
        return panel;
    }

    Button button(String label, boolean main, View.OnClickListener onClick) {
        GradientDrawable shape = new GradientDrawable();
        shape.setCornerRadius(dp(26));
        if (main) {
            shape.setColor(accent);
        } else {
            shape.setColor(Color.TRANSPARENT);
            shape.setStroke(dp(1), accent);
        }
        GradientDrawable mask = new GradientDrawable();
        mask.setCornerRadius(dp(26));
        mask.setColor(Color.WHITE);
        Drawable look = new RippleDrawable(ColorStateList.valueOf(0x33888888), shape, mask);

        Button button = new Button(context);
        button.setFontFeatureSettings(SEPARATE_LETTERS);
        button.setText(label);
        button.setAllCaps(false);
        button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        button.setTextColor(main ? onAccent : accent);
        button.setBackground(look);
        button.setStateListAnimator(null);
        button.setGravity(Gravity.CENTER);
        button.setMinHeight(dp(52));
        button.setOnClickListener(onClick);
        return button;
    }

    LinearLayout.LayoutParams below(int spaceDp) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(spaceDp);
        return params;
    }
}
