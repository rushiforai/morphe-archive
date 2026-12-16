package app.saketh.extension.controls;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.StateListDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import app.saketh.extension.fonts.FontHooks;
import app.saketh.extension.theme.ThemeHooks;
import app.saketh.extension.theme.ThemeIcons;
import java.util.function.Consumer;

final class ControlsUi {
    final Context context;
    final int background, surface, text, muted, border, accent, accentSurface, onAccent;

    ControlsUi(Context context, boolean dark) {
        this.context = context;
        background = color("neutral_surface", dark ? 0xff0d0d10 : 0xfff4f5f7);
        surface = color("neutral_surface_medium", dark ? 0xff19191e : Color.WHITE);
        text = color("neutral_content", dark ? 0xfff5f5f7 : 0xff1c1c20);
        int defaultMuted = dark ? 0xffb3b3bf : 0xff595963;
        int defaultBorder = dark ? 0xff33333c : 0xffdedee5;
        if (PatchSettings.communityTheme() == null) {
            muted = defaultMuted;
            border = defaultBorder;
        } else {
            muted = color("neutral_content_medium", defaultMuted);
            border = color("neutral_opaque_border", defaultBorder);
        }
        accent = color("primary_content", dark ? 0xff28fff2 : 0xff006a62);
        accentSurface = blend(surface, accent, dark ? 0.14f : 0.08f);
        onAccent = Color.luminance(accent) > 0.4f ? 0xff1c1c20 : Color.WHITE;
    }

    int dp(int value) { return Math.round(value * context.getResources().getDisplayMetrics().density); }

    private int color(String name, int original) {
        int id = context.getResources().getIdentifier(name, "color", context.getPackageName());
        return id == 0 ? original : ThemeHooks.color(context, id, original);
    }

    LinearLayout column() {
        LinearLayout view = new LinearLayout(context);
        view.setOrientation(LinearLayout.VERTICAL);
        return view;
    }

    LinearLayout card(LinearLayout parent) {
        LinearLayout card = column();
        card.setBackground(shape(surface, border, 18));
        // Row ripples stay inside the rounded corners.
        card.setClipToOutline(true);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.bottomMargin = dp(12);
        parent.addView(card, params);
        return card;
    }

    TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(context);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setLineSpacing(dp(2), 1f);
        if (bold) view.setTypeface(null, Typeface.BOLD);
        if (PatchSettings.installed("custom_fonts")) FontHooks.apply(view);
        return view;
    }

    void section(LinearLayout parent, String title) {
        TextView heading = text(title, 12, accent, true);
        heading.setPadding(dp(6), dp(16), 0, dp(8));
        if (android.os.Build.VERSION.SDK_INT >= 28) heading.setAccessibilityHeading(true);
        parent.addView(heading);
    }

    void divider(LinearLayout parent) {
        View line = new View(context);
        line.setBackgroundColor(border);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, dp(1));
        params.setMargins(dp(16), 0, dp(16), 0);
        parent.addView(line, params);
    }

    /** A Material 3 pill button: filled accent when primary, outlined otherwise. */
    Button button(String label, boolean primary) {
        Button button = new Button(context);
        button.setText(label);
        button.setTextSize(14);
        button.setAllCaps(false);
        button.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        button.setTextColor(primary ? onAccent : accent);
        button.setMinHeight(dp(48));
        button.setMinimumHeight(dp(48));
        button.setPadding(dp(20), dp(8), dp(20), dp(8));
        // Theme.Material buttons raise themselves with an elevation animator, which draws a shadow
        // around the custom shape. These buttons sit flat on their card.
        button.setStateListAnimator(null);
        button.setElevation(0);
        int fill = primary ? accent : Color.TRANSPARENT;
        int stroke = primary ? accent : blend(surface, muted, 0.45f);
        int pressed = primary ? blend(accent, onAccent, 0.25f) : blend(surface, accent, 0.2f);
        // A transparent fill cannot mask the ripple, so the mask is an opaque pill of the same size.
        button.setBackground(new RippleDrawable(ColorStateList.valueOf(pressed),
                shape(fill, stroke, PILL), shape(Color.WHITE, Color.WHITE, PILL)));
        if (PatchSettings.installed("custom_fonts")) FontHooks.apply(button);
        return button;
    }

    // Larger than half of any button height, so GradientDrawable draws fully round ends.
    private static final int PILL = 100;

    Switch switchRow(LinearLayout card, String title, String summary, boolean checked, boolean enabled) {
        LinearLayout row = new LinearLayout(context);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(14), dp(12), dp(14));
        row.addView(copy(title, summary, enabled ? text : muted), new LinearLayout.LayoutParams(0, -2, 1f));
        Switch control = new Switch(context);
        control.setContentDescription(title);
        control.setTooltipText(summary);
        control.setChecked(checked);
        control.setEnabled(enabled);
        control.setMinHeight(dp(48));
        styleSwitch(control);
        row.addView(control, new LinearLayout.LayoutParams(-2, dp(48)));
        row.setOnClickListener(view -> { if (control.isEnabled()) control.setChecked(!control.isChecked()); });
        card.addView(row);
        return control;
    }

    /** A tappable row with the setting's current value on the right. Clicks receive the value view. */
    TextView valueRow(LinearLayout card, String title, String summary, Consumer<TextView> click) {
        LinearLayout row = new LinearLayout(context);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(56));
        row.setPadding(dp(16), dp(14), dp(16), dp(14));
        row.setBackground(ripple());
        row.addView(copy(title, summary, text), new LinearLayout.LayoutParams(0, -2, 1f));
        TextView value = text("", 14, accent, true);
        row.addView(value);
        row.setOnClickListener(view -> click.accept(value));
        card.addView(row);
        return value;
    }

    /** A hub entry: tinted WebNovel icon badge, title, one-line live summary and a chevron. */
    void hubRow(LinearLayout card, String icon, String title, String summary, Runnable open) {
        ImageView badge = icon(icon, accent);
        if (badge != null) {
            badge.setBackground(shape(accentSurface, accentSurface, 12));
            badge.setPadding(dp(8), dp(8), dp(8), dp(8));
        }
        hubRow(card, badge, title, summary, open);
    }

    /** A hub entry led by any 40 dp image, such as the current launcher icon. */
    void hubRow(LinearLayout card, View badge, String title, String summary, Runnable open) {
        LinearLayout row = new LinearLayout(context);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(64));
        row.setPadding(dp(14), dp(12), dp(14), dp(12));
        row.setBackground(ripple());
        if (badge != null) {
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(40), dp(40));
            params.setMarginEnd(dp(14));
            row.addView(badge, params);
        }
        LinearLayout copy = copy(title, summary, text);
        TextView line = (TextView) copy.getChildAt(copy.getChildCount() - 1);
        line.setSingleLine(true);
        line.setEllipsize(TextUtils.TruncateAt.END);
        row.addView(copy, new LinearLayout.LayoutParams(0, -2, 1f));
        row.addView(text("›", 22, muted, false));
        row.setContentDescription(title + ". " + summary);
        row.setOnClickListener(view -> open.run());
        if (card.getChildCount() > 0) divider(card);
        card.addView(row);
    }

    /** WebNovel's own drawable, following the selected icon pack, or null when the app lacks it. */
    ImageView icon(String name, int tint) {
        int id = context.getResources().getIdentifier(name, "drawable", context.getPackageName());
        if (id == 0) return null;
        ImageView view = new ImageView(context);
        view.setImageDrawable(ThemeIcons.drawable(context, id));
        view.setImageTintList(ColorStateList.valueOf(tint));
        view.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return view;
    }

    private LinearLayout copy(String title, String summary, int titleColor) {
        LinearLayout copy = column();
        copy.addView(text(title, 16, titleColor, true));
        if (summary != null) {
            TextView description = text(summary, 13, muted, false);
            description.setPadding(0, dp(3), dp(10), 0);
            copy.addView(description);
        }
        return copy;
    }

    private Drawable ripple() {
        return new RippleDrawable(ColorStateList.valueOf(blend(surface, accent, 0.2f)), null, null);
    }

    // Material 3 switch geometry: a 52 x 32 dp track; the thumb grows from 16 to 22 dp when checked.
    // Framework Switch makes the track twice the thumb drawable's width, so the thumb is 26 dp wide.
    private void styleSwitch(Switch control) {
        int disabledFill = blend(surface, muted, 0.08f);
        StateListDrawable track = new StateListDrawable();
        track.addState(new int[]{android.R.attr.state_checked, android.R.attr.state_enabled}, pill(accent, accent));
        track.addState(new int[]{android.R.attr.state_checked}, pill(blend(surface, accent, 0.3f), blend(surface, accent, 0.3f)));
        track.addState(new int[]{android.R.attr.state_enabled}, pill(blend(surface, muted, 0.12f), muted));
        track.addState(new int[0], pill(disabledFill, blend(surface, muted, 0.3f)));
        StateListDrawable thumb = new StateListDrawable();
        thumb.addState(new int[]{android.R.attr.state_checked}, knob(onAccent, 22));
        thumb.addState(new int[]{android.R.attr.state_enabled}, knob(muted, 16));
        thumb.addState(new int[0], knob(blend(surface, muted, 0.4f), 16));
        control.setTrackDrawable(track);
        control.setThumbDrawable(thumb);
        control.setTrackTintList(null);
        control.setThumbTintList(null);
        control.setSwitchMinWidth(dp(52));
        control.setShowText(false);
    }

    private Drawable pill(int fill, int stroke) {
        GradientDrawable shape = shape(fill, stroke, 16);
        shape.setStroke(dp(2), stroke);
        shape.setSize(dp(52), dp(32));
        return shape;
    }

    private Drawable knob(int color, int size) {
        GradientDrawable dot = new GradientDrawable();
        dot.setShape(GradientDrawable.OVAL);
        dot.setColor(color);
        dot.setSize(dp(size), dp(size));
        // Layer insets size the thumb without reporting padding, which Switch would subtract from its travel.
        LayerDrawable layer = new LayerDrawable(new Drawable[]{dot});
        int horizontal = (26 - size) / 2, vertical = (32 - size) / 2;
        layer.setLayerInset(0, dp(horizontal), dp(vertical), dp(horizontal), dp(vertical));
        return layer;
    }

    GradientDrawable shape(int fill, int stroke, int radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(fill);
        shape.setCornerRadius(dp(radius));
        shape.setStroke(dp(1), stroke);
        return shape;
    }

    private static int blend(int base, int overlay, float amount) {
        return Color.rgb(Math.round(Color.red(base) * (1 - amount) + Color.red(overlay) * amount),
                Math.round(Color.green(base) * (1 - amount) + Color.green(overlay) * amount),
                Math.round(Color.blue(base) * (1 - amount) + Color.blue(overlay) * amount));
    }
}
