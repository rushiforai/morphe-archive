package app.morphed.extension.twitch.settings;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import app.morphed.extension.twitch.ui.Squircle;
import app.morphed.extension.twitch.ui.Theme;
import app.morphed.extension.twitch.ui.TwitchFonts;

/** A full screen page of the Patch settings group: a back bar with its title over a scrolling body. */
final class SettingsPage {
    final Theme theme;
    final Dialog dialog;
    /** Where the page's content goes, under the bar. */
    final LinearLayout body;

    SettingsPage(Activity activity, String title) {
        theme = new Theme(activity);
        dialog = new Dialog(activity, theme.dark ? android.R.style.Theme_DeviceDefault_NoActionBar
                : android.R.style.Theme_DeviceDefault_Light_NoActionBar);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout page = new LinearLayout(activity);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setBackgroundColor(theme.background);
        page.setFitsSystemWindows(true);

        LinearLayout bar = new LinearLayout(activity);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(theme.dp(4), theme.dp(8), theme.dp(16), theme.dp(8));
        View back = new Chevron(activity, theme);
        back.setContentDescription("Back");
        back.setOnClickListener(v -> dialog.dismiss()); // (a second tap on a dismissed dialog does nothing)
        bar.addView(back);
        TextView name = new TextView(activity);
        name.setText(title);
        name.setTextColor(theme.text);
        name.setTextSize(20);
        name.setTypeface(TwitchFonts.semiBold(activity));
        name.setPadding(theme.dp(8), 0, 0, 0);
        bar.addView(name);
        page.addView(bar);

        ScrollView scroll = new ScrollView(activity);
        body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(theme.dp(16), theme.dp(8), theme.dp(16), theme.dp(24));
        scroll.addView(body);
        page.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        dialog.setContentView(page);
        Window window = dialog.getWindow();
        if (window != null) { // the status bar in the page's colors, its icons readable on them
            window.setStatusBarColor(theme.background);
            window.setNavigationBarColor(theme.background);
            if (!theme.dark && android.os.Build.VERSION.SDK_INT >= 26) {
                window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                        | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
            }
        }
    }

    /** A card for rows: the surface color in a squircle with a hairline edge. */
    LinearLayout card(Context context) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(new Squircle(theme.surface, theme.dpf(14)).border(theme.hairline, theme.dpf(1)));
        return card;
    }

    /** The hairline between two rows of a card. */
    View divider(Context context) {
        View line = new View(context);
        line.setBackgroundColor(theme.hairline);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Math.max(1, theme.dp(1) / 2));
        lp.leftMargin = theme.dp(16);
        line.setLayoutParams(lp);
        return line;
    }

    /** A back chevron, drawn. */
    static final class Chevron extends View {
        private final Theme theme;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        Chevron(Context context, Theme theme) {
            super(context);
            this.theme = theme;
            paint.setColor(theme.text);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(theme.dpf(2));
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            setClickable(true);
        }

        @Override
        protected void onMeasure(int w, int h) {
            setMeasuredDimension(theme.dp(48), theme.dp(48));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float cx = getWidth() / 2f, cy = getHeight() / 2f, r = theme.dpf(7);
            canvas.drawLine(cx + r / 2, cy - r, cx - r / 2, cy, paint);
            canvas.drawLine(cx - r / 2, cy, cx + r / 2, cy + r, paint);
        }
    }
}
