package app.voidhack.extension.applemusic.smartplaylist;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.voidhack.extension.applemusic.appearance.SettingsPage;
import app.voidhack.extension.applemusic.smartplaylist.SmartPlaylistIcon.Symbol;

final class SmartPlaylistStyle {
    final Activity activity;
    final boolean dark;
    final int canvas, card, rim, divider, primary, secondary, recessed, coral, rose, roseText, accent, link;
    private final float density;

    SmartPlaylistStyle(Activity activity) {
        this.activity = activity;
        density = activity.getResources().getDisplayMetrics().density;
        dark = Color.luminance(SettingsPage.resolveColor(activity, "background_color", Color.BLACK)) < .5;
        canvas = dark ? Color.BLACK : 0xFFF2F2F7;
        card = dark ? 0xFF1C1C1E : Color.WHITE;
        rim = dark ? 0xFF2F2F33 : 0xFFE5E5EA;
        divider = dark ? 0xFF2C2C2E : 0xFFE5E5EA;
        primary = dark ? Color.WHITE : Color.BLACK;
        secondary = dark ? 0xFF8E8E93 : 0xFF6E6E73;
        recessed = dark ? 0xFF141416 : 0xFFF2F2F7;
        coral = dark ? 0xFFFF453A : 0xFFD70015;
        rose = dark ? tint(coral, 46) : 0xFFFFF0EF;
        roseText = dark ? 0xFFFF6961 : 0xFFC41E1C;
        accent = SettingsPage.resolveColor(activity, "key_color", 0xFFFA2D48);
        // Keep custom key colors legible as small text on tinted backgrounds.
        int ink = accent;
        while (dark ? Color.luminance(ink) < .42 : Color.luminance(ink) > .13) {
            ink = Color.rgb((Color.red(ink) * 4 + Color.red(primary)) / 5,
                    (Color.green(ink) * 4 + Color.green(primary)) / 5,
                    (Color.blue(ink) * 4 + Color.blue(primary)) / 5);
        }
        link = ink;
    }

    int dp(int n) { return Math.round(n * density); }
    static int tint(int color, int alpha) { return color & 0x00FFFFFF | alpha << 24; }

    GradientDrawable shape(int fill, int radius, int stroke) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fill);
        d.setCornerRadius(dp(radius));
        if (stroke != 0) d.setStroke(dp(1), stroke);
        return d;
    }

    RippleDrawable button(int fill, int radius, int stroke) {
        return new RippleDrawable(ColorStateList.valueOf(tint(primary, 26)),
                shape(fill, radius, stroke), shape(Color.WHITE, radius, 0));
    }

    LinearLayout group(boolean vertical) {
        LinearLayout layout = new LinearLayout(activity);
        layout.setOrientation(vertical ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
        layout.setGravity(Gravity.CENTER_VERTICAL);
        return layout;
    }

    void divide(LinearLayout group, int inset) {
        View line = new View(activity);
        line.setBackgroundColor(divider);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, 1);
        p.setMarginStart(dp(inset));
        group.addView(line, p);
    }

    TextView label(String value, float sp, int color, boolean bold) {
        TextView text = new TextView(activity);
        text.setText(value);
        text.setTextSize(sp);
        text.setTypeface(bold ? Typeface.DEFAULT_BOLD : Typeface.create("sans-serif-medium", Typeface.NORMAL));
        text.setTextColor(color);
        text.setIncludeFontPadding(false);
        return text;
    }

    void placeholder(ImageView image, int size) {
        int id = activity.getResources().getIdentifier("placeholder_emptyplaylist", "drawable", activity.getPackageName());
        int inset = id == 0 ? size / 3 : 0;
        image.setPadding(inset, inset, inset, inset);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        if (id != 0) image.setImageResource(id);
        else image.setImageDrawable(new SmartPlaylistIcon(Symbol.LIST, secondary, size));
    }

    ImageView icon(Symbol symbol, int color, int size, int box) {
        ImageView view = new ImageView(activity);
        view.setImageDrawable(new SmartPlaylistIcon(symbol, color, dp(size)));
        int pad = dp(box - size) / 2;
        view.setPadding(pad, pad, pad, pad);
        view.setLayoutParams(new LinearLayout.LayoutParams(dp(box), dp(box)));
        view.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return view;
    }
}
