package app.template.extension.samsungkeyboard.controls;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** What the keyboard's own pages of Patch settings share: the title bar, cards, texts and buttons, in the screen's colours. */
abstract class KeyboardPage {
    /** Positions in the colours of the Patch settings screen (HevalControlsActivity.pageColors). */
    static final int BACKGROUND = 0, SURFACE = 1, TEXT = 3, SECONDARY = 4, ACCENT = 5;

    final Activity activity;
    final Runnable close;
    final int[] colors;

    KeyboardPage(Activity activity, Runnable close, int[] colors) {
        this.activity = activity;
        this.close = close;
        this.colors = colors;
    }

    /** The whole page: the title bar with [content] scrolling below it. */
    final View page(String title, View content) {
        LinearLayout page = column();
        page.addView(titleBar(title));
        ScrollView scroll = new ScrollView(activity);
        scroll.addView(content);
        page.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        return page;
    }

    /** The column under the title bar, starting with [intro]. */
    final LinearLayout content(String intro) {
        LinearLayout content = column();
        content.setPadding(dp(16), 0, dp(16), dp(24));
        TextView text = text(intro, 14, colors[SECONDARY]);
        text.setPadding(dp(4), dp(4), dp(4), dp(16));
        content.addView(text);
        return content;
    }

    /** A rounded box of rows with thin gaps between them. */
    final LinearLayout card() {
        LinearLayout card = column();
        GradientDrawable shape = new GradientDrawable();
        shape.setCornerRadius(dp(22));
        shape.setColor(colors[SURFACE]);
        card.setBackground(shape);
        card.setClipToOutline(true);
        GradientDrawable gap = new GradientDrawable();
        gap.setColor(colors[BACKGROUND]);
        gap.setSize(0, dp(2));
        card.setDividerDrawable(gap);
        card.setShowDividers(LinearLayout.SHOW_DIVIDER_MIDDLE);
        return card;
    }

    private View titleBar(String name) {
        LinearLayout bar = new LinearLayout(activity);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setMinimumHeight(dp(56));
        bar.setPaddingRelative(dp(4), 0, dp(16), 0);
        bar.addView(iconButton(EditGlyph.LEFT, "Back", true, view -> close.run()));
        TextView title = text(name, 20, colors[TEXT]);
        title.setAccessibilityHeading(true);
        title.setPaddingRelative(dp(8), 0, 0, 0);
        bar.addView(title);
        return bar;
    }

    /** A wide button with an outline, a little below what is above it. */
    final TextView outlineButton(String label, View.OnClickListener action) {
        TextView button = text(label, 16, colors[ACCENT]);
        button.setGravity(Gravity.CENTER);
        button.setMinHeight(dp(48));
        GradientDrawable shape = new GradientDrawable();
        shape.setCornerRadius(dp(24));
        shape.setStroke(Math.max(1, dp(1)), colors[ACCENT]);
        button.setBackground(ripple(shape, null));
        button.setOnClickListener(action);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(24);
        button.setLayoutParams(params);
        return button;
    }

    final ImageView iconButton(String glyph, String label, boolean mirrors, View.OnClickListener action) {
        ImageView button = new ImageView(activity);
        button.setImageDrawable(glyph(glyph, mirrors));
        button.setScaleType(ImageView.ScaleType.CENTER);
        button.setContentDescription(label);
        GradientDrawable mask = new GradientDrawable();
        mask.setShape(GradientDrawable.OVAL);
        mask.setColor(Color.WHITE);
        button.setBackground(ripple(new ColorDrawable(Color.TRANSPARENT), mask));
        button.setOnClickListener(action);
        button.setLayoutParams(new LinearLayout.LayoutParams(dp(48), dp(48)));
        return button;
    }

    final RippleDrawable ripple(Drawable content, Drawable mask) {
        return new RippleDrawable(ColorStateList.valueOf((colors[TEXT] & 0x00FFFFFF) | 0x22000000), content, mask);
    }

    final EditGlyph glyph(String glyph, boolean mirrors) {
        boolean rightToLeft = activity.getResources().getConfiguration().getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        return new EditGlyph(glyph, colors[TEXT], dp(EditGlyph.SIZE_DP), rightToLeft && mirrors);
    }

    final LinearLayout column() {
        LinearLayout column = new LinearLayout(activity);
        column.setOrientation(LinearLayout.VERTICAL);
        return column;
    }

    final TextView text(String value, int size, int color) {
        TextView text = new TextView(activity);
        text.setText(value);
        text.setTextSize(size);
        text.setTextColor(color);
        return text;
    }

    final int dp(int value) {
        return Math.round(value * activity.getResources().getDisplayMetrics().density);
    }
}
