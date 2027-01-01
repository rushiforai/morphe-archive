package app.voidhack.extension.applemusic.appearance;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.InsetDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import java.util.List;
import java.util.function.IntConsumer;

/** Single-choice list styled like Apple Music's Theme screen. */
public final class ChoiceSettingsPage extends SettingsPage {
    public ChoiceSettingsPage(Activity activity, String title, String backLabel, List<String> choices,
                              int selected, String hint, IntConsumer onChange) {
        super(activity);
        dialog.setTitle(title);
        addBackButton(backLabel);
        LinearLayout body = createScrollBody();
        body.setPadding(dp(20), 0, dp(20), dp(24));
        RadioGroup group = new RadioGroup(activity);
        group.setBackground(round(resolveColor("secondary_background_color", cardFill), 14));
        group.setClipToOutline(true);
        body.addView(group, new LinearLayout.LayoutParams(-1, -2));

        int layout = resourceId("layout", "radiobutton_preference_layout");
        int fill = resolveColor("quaternary_fill_color", separator);
        ColorStateList colors = new ColorStateList(new int[][]{{android.R.attr.state_checked}, {}},
                new int[]{accent, (fill & 0x00ffffff) | 0x29000000});
        for (int index = 0; index < choices.size(); index++) {
            RadioButton row = (RadioButton) activity.getLayoutInflater().inflate(layout, group, false);
            row.setId(View.generateViewId());
            row.setChecked(index == selected);
            row.setClickable(true);
            row.setFocusable(true);
            row.setBackground(ripple(null));
            row.setMinimumHeight(dp(66));
            row.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            row.setText(choices.get(index));
            row.setTextColor(primary);
            row.setTextSize(16);
            row.setTypeface(regular);
            row.setAllCaps(false);

            // Move the native indicator to the trailing edge and keep one checkable touch target.
            Drawable indicator = row.getButtonDrawable().mutate();
            row.setButtonDrawable(null);
            indicator.setTintList(colors);
            row.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null, indicator, null);
            row.setCompoundDrawablePadding(dp(12));
            row.setPaddingRelative(dp(16), dp(8), dp(28) - indicator.getIntrinsicWidth() / 2, dp(8));
            group.addView(row, new RadioGroup.LayoutParams(-1, -2));
        }
        group.setOnCheckedChangeListener((parent, id) -> {
            if (id != View.NO_ID) onChange.accept(parent.indexOfChild(parent.findViewById(id)));
        });

        TextView description = text(hint, 14, false, secondary);
        description.setPaddingRelative(dp(16), dp(8), dp(16), 0);
        body.addView(description);
    }

    private void addBackButton(String backLabel) {
        FrameLayout toolbar = new FrameLayout(activity);
        ImageButton back = new ImageButton(activity, null, 0);
        back.setImageResource(resourceId("drawable", "ic_arrow_back_black_24"));
        back.setScaleType(ImageView.ScaleType.CENTER);
        back.setImageTintList(ColorStateList.valueOf(primary));
        back.setImageAlpha(204);
        if (activity.getResources().getConfiguration().getLayoutDirection() == View.LAYOUT_DIRECTION_RTL) {
            back.setScaleX(-1f);
        }
        Drawable circle = activity.getDrawable(resourceId("drawable", "bg_apple_material")).mutate();
        circle.setAlpha(70);
        back.setBackground(new InsetDrawable(ripple(circle), dp(5)));
        back.setContentDescription(backLabel);
        back.setOnClickListener(v -> dialog.dismiss());
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(dp(48), dp(48),
                Gravity.START | Gravity.CENTER_VERTICAL);
        params.setMarginStart(dp(5));
        toolbar.addView(back, params);
        root.addView(toolbar, new LinearLayout.LayoutParams(-1, dp(64)));
    }
}
