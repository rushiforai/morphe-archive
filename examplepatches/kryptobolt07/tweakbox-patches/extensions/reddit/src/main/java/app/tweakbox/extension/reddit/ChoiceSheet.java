package app.tweakbox.extension.reddit;

import static app.tweakbox.extension.reddit.ChatSearchUi.accent;
import static app.tweakbox.extension.reddit.ChatSearchUi.attribute;
import static app.tweakbox.extension.reddit.ChatSearchUi.color;
import static app.tweakbox.extension.reddit.ChatSearchUi.dp;
import static app.tweakbox.extension.reddit.ChatSearchUi.icon;
import static app.tweakbox.extension.reddit.ChatSearchUi.text;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.function.IntConsumer;

/**
 * Reddit-style bottom sheet with one choice per row and a checkmark on the current value.
 * Lives inside the activity content over the settings page so Back closes the sheet before the page.
 */
final class ChoiceSheet {
    private final FrameLayout scrim;
    private final LinearLayout sheet;
    private final ChatBackGuard back;
    private boolean closed;

    private ChoiceSheet(Activity activity, CharSequence title, CharSequence[] labels, int selected,
                        IntConsumer onChoose) {
        int surface = color(activity, "rdt_body_color");
        int line = color(activity, "rdt_line_color");
        int fg = color(activity, "rdt_ds_color_tone1");
        int brand = accent(activity);

        scrim = new FrameLayout(activity);
        scrim.setBackgroundColor(Color.argb(0x66, 0, 0, 0));
        scrim.setClickable(true);
        scrim.setOnClickListener(v -> dismiss());

        sheet = new LinearLayout(activity);
        sheet.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable background = new GradientDrawable();
        background.setColor(surface);
        float radius = dp(activity, 20);
        background.setCornerRadii(new float[]{radius, radius, radius, radius, 0, 0, 0, 0});
        sheet.setBackground(background);
        sheet.setElevation(dp(activity, 16));
        sheet.setClickable(true);
        sheet.setPaddingRelative(0, 0, 0, dp(activity, 12));

        View handle = new View(activity);
        GradientDrawable handleBackground = new GradientDrawable();
        handleBackground.setColor(line);
        handleBackground.setCornerRadius(dp(activity, 2));
        handle.setBackground(handleBackground);
        LinearLayout.LayoutParams handleParams = new LinearLayout.LayoutParams(dp(activity, 36), dp(activity, 4));
        handleParams.gravity = Gravity.CENTER_HORIZONTAL;
        handleParams.topMargin = dp(activity, 10);
        handleParams.bottomMargin = dp(activity, 6);
        sheet.addView(handle, handleParams);

        TextView heading = text(activity, "Body.H4");
        heading.setText(title);
        heading.setTextColor(fg);
        heading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        heading.setTypeface(heading.getTypeface(), Typeface.BOLD);
        heading.setPaddingRelative(dp(activity, 20), dp(activity, 4), dp(activity, 20), dp(activity, 8));
        sheet.addView(heading, new LinearLayout.LayoutParams(-1, -2));

        for (int i = 0; i < labels.length; i++) {
            final int index = i;
            LinearLayout row = new LinearLayout(activity);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(dp(activity, 56));
            row.setPaddingRelative(dp(activity, 20), 0, dp(activity, 20), 0);
            row.setBackgroundResource(attribute(activity, android.R.attr.selectableItemBackground));
            row.setClickable(true);
            row.setFocusable(true);
            row.setSelected(i == selected);
            TextView label = text(activity, "Body");
            label.setText(labels[i]);
            label.setTextColor(fg);
            label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            row.addView(label, new LinearLayout.LayoutParams(0, -2, 1f));
            if (i == selected) {
                ImageView tick = new ImageView(activity);
                tick.setImageResource(icon(activity, "icon_checkmark"));
                tick.setColorFilter(brand);
                tick.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                row.addView(tick, new LinearLayout.LayoutParams(dp(activity, 24), dp(activity, 24)));
            }
            row.setOnClickListener(v -> {
                if (closed) return;
                dismiss();
                onChoose.accept(index);
            });
            sheet.addView(row, new LinearLayout.LayoutParams(-1, -2));
        }

        scrim.addView(sheet, new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM));
        back = new ChatBackGuard(activity, this::dismiss);
    }

    /** Shows a sheet; returns null when the activity cannot host it. */
    static ChoiceSheet show(Activity activity, CharSequence title, CharSequence[] labels, int selected,
                            IntConsumer onChoose) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return null;
        ViewGroup host = activity.findViewById(android.R.id.content);
        if (host == null) return null;
        ChoiceSheet choice = new ChoiceSheet(activity, title, labels, selected, onChoose);
        host.addView(choice.scrim, new FrameLayout.LayoutParams(-1, -1));
        choice.back.register(choice.scrim);
        if (android.animation.ValueAnimator.areAnimatorsEnabled()) {
            choice.scrim.setAlpha(0f);
            choice.scrim.animate().alpha(1f).setDuration(160).start();
            choice.sheet.setTranslationY(dp(activity, 280));
            choice.sheet.animate().translationY(0f).setDuration(220)
                    .setInterpolator(new DecelerateInterpolator()).start();
        }
        return choice;
    }

    boolean isOpen() {
        return !closed && scrim.isAttachedToWindow();
    }

    void dismiss() {
        if (closed) return;
        closed = true;
        back.unregister();
        scrim.animate().cancel();
        sheet.animate().cancel();
        ViewParent parent = scrim.getParent();
        if (parent instanceof ViewGroup) ((ViewGroup) parent).removeView(scrim);
    }
}
