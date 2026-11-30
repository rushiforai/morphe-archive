package app.eviepatches.extension;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import java.util.function.IntPredicate;

final class SizeEditor {
    private SizeEditor() {}

    static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    private static TextView text(Context context, String value, int size, boolean secondary) {
        TextView text = new TextView(context);
        text.setText(value);
        EvieAppearance.text(text, size, secondary);
        text.setLineSpacing(dp(context, 2), 1);
        return text;
    }

    static void show(Context context, String title, String previewTitle, String description,
            View preview, int initial, IntPredicate save) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        Context themed = builder.getContext();
        LinearLayout content = new LinearLayout(themed);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(context, 24), dp(context, 8), dp(context, 24), 0);
        LinearLayout heading = new LinearLayout(themed);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        FrameLayout frame = new FrameLayout(themed);
        if (EvieAppearance.available(themed)) {
            GradientDrawable surface = new GradientDrawable();
            surface.setColor(EvieAppearance.attribute(themed, "loadMenuField"));
            surface.setCornerRadius(dp(context, 20));
            frame.setBackground(surface);
        }
        frame.addView(preview, new FrameLayout.LayoutParams(dp(context, 64), dp(context, 64), Gravity.CENTER));
        heading.addView(frame, new LinearLayout.LayoutParams(dp(context, 104), dp(context, 104)));
        LinearLayout caption = new LinearLayout(themed);
        caption.setOrientation(LinearLayout.VERTICAL);
        caption.setPadding(dp(context, 16), 0, 0, 0);
        TextView name = text(themed, previewTitle, 16, false);
        name.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        caption.addView(name);
        TextView hint = text(themed, "Live preview", 14, true);
        hint.setPadding(0, dp(context, 4), 0, 0);
        caption.addView(hint);
        heading.addView(caption, new LinearLayout.LayoutParams(0, -2, 1));
        LinearLayout.LayoutParams headingLayout = new LinearLayout.LayoutParams(-1, -2);
        headingLayout.bottomMargin = dp(context, 24);
        content.addView(heading, headingLayout);
        LinearLayout size = new LinearLayout(themed);
        size.setGravity(Gravity.CENTER_VERTICAL);
        size.addView(text(themed, "Size", 14, true), new LinearLayout.LayoutParams(0, -2, 1));
        TextView value = text(themed, "", 18, false);
        value.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        size.addView(value);
        content.addView(size);
        SeekBar slider = new SeekBar(themed);
        slider.setContentDescription(title);
        slider.setMax(15);
        slider.setProgress((initial - 50) / 5);
        content.addView(slider, new LinearLayout.LayoutParams(-1, dp(context, 48)));
        LinearLayout endpoints = new LinearLayout(themed);
        endpoints.addView(text(themed, "50%", 12, true), new LinearLayout.LayoutParams(0, -2, 1));
        endpoints.addView(text(themed, "125%", 12, true));
        content.addView(endpoints);
        TextView detail = text(themed, description, 14, true);
        LinearLayout.LayoutParams detailLayout = new LinearLayout.LayoutParams(-1, -2);
        detailLayout.topMargin = dp(context, 20);
        detailLayout.bottomMargin = dp(context, 8);
        content.addView(detail, detailLayout);
        Button reset = new Button(themed, null, android.R.attr.buttonBarButtonStyle);
        reset.setText("Reset to default");
        reset.setAllCaps(false);
        reset.setOnClickListener(view -> slider.setProgress(10));
        content.addView(reset, new LinearLayout.LayoutParams(-2, dp(context, 48)));
        Runnable refresh = () -> {
            int percent = 50 + slider.getProgress() * 5;
            value.setText(percent + "%");
            preview.setScaleX(percent / 100f);
            preview.setScaleY(percent / 100f);
        };
        slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onStartTrackingTouch(SeekBar bar) {}
            public void onStopTrackingTouch(SeekBar bar) {}
            public void onProgressChanged(SeekBar bar, int progress, boolean user) { refresh.run(); }
        });
        refresh.run();
        ScrollView scroll = new ScrollView(themed);
        scroll.addView(content);
        AlertDialog dialog = builder.setTitle(title).setView(scroll)
                .setNegativeButton("Cancel", null).setPositiveButton("Save", null).create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
            if (save.test(50 + slider.getProgress() * 5)) dialog.dismiss();
        }));
        dialog.show();
    }
}
