package me.toidicakhia.extension.locket.camera;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Rect;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.Locale;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.ui.LocketUiKit;

public final class LocketZoomPill extends LinearLayout {
    private static final String TAG = "locket_zoom_pill";
    private final TextView[] buttons = new TextView[3];
    private final Runnable refresh = this::refresh;
    private final FrameLayout content;
    private boolean overMax;

    private LocketZoomPill(Activity activity, FrameLayout content) {
        super(activity);
        this.content = content;
        setTag(TAG);
        setGravity(Gravity.CENTER);
        int pad = dp(4);
        setPadding(pad, pad, pad, pad);
        setBackground(LocketUiKit.roundedRect(0x55444444, dp(30), dp(2), 0x33FFFFFF));
        for (int i = 0; i < buttons.length; i++) {
            final int slot = i;
            TextView button = new TextView(activity);
            button.setGravity(Gravity.CENTER);
            button.setTextSize(16);
            button.setTypeface(null, android.graphics.Typeface.BOLD);
            button.setOnClickListener(view -> LocketZoomPicker.applyStop(overMax ? 1f : stops()[slot]));
            buttons[i] = button;
            addView(button, new LinearLayout.LayoutParams(dp(58), dp(44)));
        }
        setVisibility(INVISIBLE);
    }

    public static void install(Activity activity) {
        if (!LocketSettings.ZOOM_PILL_STOPS.isApplied()) return;
        View root = activity.findViewById(android.R.id.content);
        if (!(root instanceof FrameLayout) || root.findViewWithTag(TAG) != null) return;
        FrameLayout content = (FrameLayout) root;
        content.addView(new LocketZoomPill(activity, content),
                new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.LEFT));
    }

    private int dp(int value) { return LocketUiKit.dp(getContext(), value); }

    static float[] parseStops(String text) {
        String[] values = text.split(",", -1);
        if (values.length != 3) throw new IllegalArgumentException();
        float[] result = new float[3];
        for (int i = 0; i < 3; i++) {
            result[i] = Float.parseFloat(values[i].trim());
            if (!Float.isFinite(result[i]) || result[i] <= 0 || result[i] > 100
                    || (i > 0 && result[i] <= result[i - 1])) throw new IllegalArgumentException();
        }
        return result;
    }

    static boolean isOverMax(float current, float[] stops) {
        return current > stops[stops.length - 1] + .05f;
    }

    private static float[] stops() {
        try { return parseStops(LocketSettings.ZOOM_PILL_STOPS.get()); }
        catch (IllegalArgumentException error) { return new float[] {0.5f, 1f, 2f}; }
    }

    private static String label(float value) {
        return String.format(Locale.US, "%s×", new java.math.BigDecimal(Float.toString(value))
                .stripTrailingZeros().toPlainString());
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        post(refresh);
    }

    @Override protected void onDetachedFromWindow() {
        removeCallbacks(refresh);
        super.onDetachedFromWindow();
    }

    private void refresh() {
        Rect preview = LocketCameraControls.findNamedPreviewRect(content, this);
        boolean show = !LocketSettings.isPaused() && LocketCameraControls.isControlsVisible()
                && preview != null && preview.width() >= dp(200) && hasWindowFocus();
        setVisibility(show ? VISIBLE : INVISIBLE);
        if (show) {
            int[] origin = new int[2];
            content.getLocationOnScreen(origin);
            setX(preview.exactCenterX() - origin[0] - getWidth() / 2f);
            setY(preview.bottom - origin[1] - getHeight() - dp(16));
            float current = LocketZoomPicker.displayedRatio();
            float[] values = stops();
            overMax = isOverMax(current, values);
            for (int i = 0; i < 3; i++) {
                TextView button = buttons[i];
                if (overMax) {
                    boolean last = i == 2;
                    button.setVisibility(last ? VISIBLE : GONE);
                    if (last) {
                        String text = label(Math.round(current * 10f) / 10f);
                        button.setEnabled(true);
                        button.setAlpha(1f);
                        button.setText(text);
                        button.setContentDescription(text);
                        button.setTextColor(0xFF001820);
                        button.setBackground(LocketUiKit.roundedRect(0xFF78D4F5, dp(24)));
                    }
                    continue;
                }
                button.setVisibility(VISIBLE);
                boolean selected = Math.abs(values[i] - current) < .03f;
                boolean enabled = LocketZoomPicker.supportsStop(values[i]);
                button.setEnabled(enabled);
                button.setAlpha(enabled ? 1f : .4f);
                button.setText(label(values[i]));
                button.setContentDescription(label(values[i]));
                button.setSelected(selected);
                button.setTextColor(selected ? 0xFF001820 : 0xFFFFFFFF);
                button.setBackground(selected ? LocketUiKit.roundedRect(0xFF78D4F5, dp(24)) : null);
            }
        }
        postDelayed(refresh, 150);
    }

    public static void edit(Activity activity, Runnable onSaved) {
        LinearLayout form = new LinearLayout(activity);
        form.setOrientation(VERTICAL);
        int padding = LocketUiKit.dp(activity, 24);
        form.setPadding(padding, padding, padding, 0);
        EditText[] inputs = new EditText[3];
        float[] values = stops();
        for (int i = 0; i < 3; i++) {
            EditText input = new EditText(activity);
            input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
            input.setText(Float.toString(values[i]));
            input.setContentDescription(LocketStrings.t("locket.zoom_stop") + " " + (i + 1));
            inputs[i] = input;
            form.addView(input);
        }
        AlertDialog dialog = new AlertDialog.Builder(activity).setTitle(LocketStrings.t("locket.zoom_pill"))
                .setView(form).setNegativeButton(LocketStrings.t("locket.cancel"), null)
                .setPositiveButton(LocketStrings.t("locket.save"), null).create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
            String value = inputs[0].getText() + "," + inputs[1].getText() + "," + inputs[2].getText();
            try {
                parseStops(value);
                LocketSettings.ZOOM_PILL_STOPS.set(activity, value);
                onSaved.run();
                dialog.dismiss();
            } catch (IllegalArgumentException error) {
                inputs[2].setError(LocketStrings.t("locket.zoom_three_valid"));
            }
        }));
        LocketUiKit.showIfAlive(activity, dialog);
    }
}
