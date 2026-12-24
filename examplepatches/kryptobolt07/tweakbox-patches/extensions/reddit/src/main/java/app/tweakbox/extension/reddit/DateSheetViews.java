package app.tweakbox.extension.reddit;

import static app.tweakbox.extension.reddit.ChatSearchUi.attribute;
import static app.tweakbox.extension.reddit.ChatSearchUi.dp;
import static app.tweakbox.extension.reddit.ChatSearchUi.icon;
import static app.tweakbox.extension.reddit.ChatSearchUi.text;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

/** The small controls of {@link DateSheet}: arrows, month and year chips, grid cells and preset chips. */
final class DateSheetViews {
    private final Context context;

    DateSheetViews(Context context) {
        this.context = context;
    }

    ImageButton navButton(String iconName, int tint) {
        ImageButton btn = new ImageButton(context);
        btn.setImageResource(icon(context, iconName));
        btn.setImageTintList(ColorStateList.valueOf(tint));
        btn.setBackgroundResource(attribute(context, android.R.attr.selectableItemBackgroundBorderless));
        return btn;
    }

    TextView selectorButton(int fg, int bgColor) {
        TextView btn = text(context, "Body.Small");
        btn.setTypeface(btn.getTypeface(), Typeface.BOLD);
        btn.setTextColor(fg);
        btn.setGravity(Gravity.CENTER);
        btn.setSingleLine(true);
        btn.setEllipsize(android.text.TextUtils.TruncateAt.END);
        btn.setPaddingRelative(dp(context, 10), 0, dp(context, 8), 0);
        android.graphics.drawable.Drawable arrow = context.getDrawable(icon(context, "icon_chevron_down")).mutate();
        arrow.setTint(fg);
        arrow.setBounds(0, 0, dp(context, 16), dp(context, 16));
        btn.setCompoundDrawablesRelative(null, null, arrow, null);
        btn.setCompoundDrawablePadding(dp(context, 4));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(dp(context, 18));
        bg.setStroke(Math.max(1, dp(context, 1)), (fg & 0x00ffffff) | 0x24000000);
        btn.setBackground(bg);
        btn.setClipToOutline(true);
        btn.setForeground(context.getDrawable(attribute(context, android.R.attr.selectableItemBackground)));
        return btn;
    }

    TextView gridChoiceCell(String label, boolean selected, boolean disabled,
                                    int brand, int fg, int fieldBg) {
        TextView cell = text(context, "Body");
        cell.setText(label);
        cell.setGravity(Gravity.CENTER);
        cell.setTypeface(cell.getTypeface(), selected ? Typeface.BOLD : Typeface.NORMAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(context, 14));
        if (selected) {
            bg.setColor(brand);
            cell.setBackground(bg);
            cell.setTextColor(Color.WHITE);
        } else {
            bg.setColor(disabled ? Color.TRANSPARENT : fieldBg);
            cell.setBackground(bg);
            cell.setTextColor(fg);
            cell.setAlpha(disabled ? 0.28f : 1f);
            if (!disabled) {
                cell.setForeground(context.getDrawable(attribute(context, android.R.attr.selectableItemBackground)));
            }
        }
        return cell;
    }

    void addPresetChip(LinearLayout parent, String label, int bgColor, int textColor, Runnable onClick) {
        TextView chip = text(context, "Meta");
        chip.setText(label);
        chip.setTextColor(textColor);
        chip.setTypeface(chip.getTypeface(), Typeface.BOLD);
        chip.setGravity(Gravity.CENTER);
        chip.setSingleLine(true);
        chip.setMinHeight(dp(context, 34));
        chip.setPaddingRelative(dp(context, 8), dp(context, 4), dp(context, 8), dp(context, 4));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(dp(context, 17));
        chip.setBackground(bg);
        chip.setForeground(context.getDrawable(attribute(context, android.R.attr.selectableItemBackground)));
        if (Diagnostics.RECORDING) Diagnostics.watch(chip, "date.chip");
        chip.setOnClickListener(v -> onClick.run());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(context, 34), 1f);
        if (parent.getChildCount() > 0) lp.setMarginStart(dp(context, 6));
        parent.addView(chip, lp);
    }
}
