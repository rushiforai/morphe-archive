package app.template.extension.runna;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import java.util.Locale;

/**
 * Colour picker: an HSV wheel for hue and saturation, a brightness slider, a hex
 * field and a row of quick picks. Built in code so it wears the surrounding
 * palette and keeps the extension free of resource dependencies.
 */
public final class RunnaColourPickerDialog {
    private final Context context;
    private final String title;
    private final int initial;
    private final int[] quickPicks;

    public RunnaColourPickerDialog(Context context, String title, int initial, int[] quickPicks) {
        this.context = context;
        this.title = title;
        this.initial = initial;
        this.quickPicks = quickPicks;
    }

    /** Shows the picker; the callback receives 0xAARRGGBB or -1 when cancelled. */
    public void show(IntResult onPick) {
        float[] hsv = RunnaColourMath.hsv(initial);
        float[] state = {hsv[0], hsv[1], hsv[2]};

        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(16);
        root.setPadding(pad, pad / 2, pad, 0);

        WheelView wheel = new WheelView(context, state);
        LinearLayout.LayoutParams wheelParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(220));
        wheelParams.bottomMargin = dp(12);
        root.addView(wheel, wheelParams);

        LinearLayout brightness = new LinearLayout(context);
        brightness.setOrientation(LinearLayout.HORIZONTAL);
        brightness.setGravity(Gravity.CENTER_VERTICAL);
        TextView brightnessLabel = new TextView(context);
        brightnessLabel.setText("Brightness");
        brightnessLabel.setTextColor(0xFFB6BDC7);
        brightnessLabel.setTextSize(12);
        brightness.addView(brightnessLabel, new LinearLayout.LayoutParams(
                dp(72), LinearLayout.LayoutParams.WRAP_CONTENT));
        SeekBar value = new SeekBar(context);
        value.setMax(255);
        value.setProgress(Math.round(state[2] * 255));
        brightness.addView(value, new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        root.addView(brightness, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        LinearLayout hexRow = new LinearLayout(context);
        hexRow.setOrientation(LinearLayout.HORIZONTAL);
        hexRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView swatch = new TextView(context);
        swatch.setText("  ");
        swatch.setBackgroundColor(0xFF000000 | initial);
        hexRow.addView(swatch, new LinearLayout.LayoutParams(dp(40), dp(32)));

        EditText hex = new EditText(context);
        hex.setText(RunnaColourMath.toHex(initial));
        hex.setInputType(InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
        hex.setTextColor(0xFFF2F4F8);
        hex.setTextSize(14);
        hex.setSingleLine(true);
        hex.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams hexParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        hexParams.leftMargin = dp(12);
        hexRow.addView(hex, hexParams);
        root.addView(hexRow, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        Runnable sync = () -> {
            int colour = RunnaColourMath.argb(state[0], state[1], state[2]);
            swatch.setBackgroundColor(colour);
            hex.setText(RunnaColourMath.toHex(colour));
            wheel.invalidate();
        };
        wheel.setListener(sync);
        value.setOnSeekBarChangeListener(new SimpleSeekListener(progress -> {
            state[2] = progress / 255f;
            sync.run();
        }));

        if (quickPicks != null && quickPicks.length > 0) {
            LinearLayout quick = new LinearLayout(context);
            quick.setOrientation(LinearLayout.HORIZONTAL);
            quick.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams quickParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            quickParams.topMargin = dp(12);
            for (int colour : quickPicks) {
                TextView chip = new TextView(context);
                chip.setText("  ");
                chip.setBackgroundColor(colour);
                int size = dp(28);
                LinearLayout.LayoutParams chipParams = new LinearLayout.LayoutParams(size, size);
                chipParams.rightMargin = dp(8);
                chip.setOnClickListener(v -> {
                    float[] picked = RunnaColourMath.hsv(colour);
                    state[0] = picked[0];
                    state[1] = picked[1];
                    state[2] = picked[2];
                    value.setProgress(Math.round(picked[2] * 255));
                    sync.run();
                    wheel.invalidate();
                });
                quick.addView(chip, chipParams);
            }
            root.addView(quick, quickParams);
        }

        new AlertDialog.Builder(context)
                .setTitle(title)
                .setView(root)
                .setNegativeButton("Cancel", (dialog, which) -> onPick.result(-1))
                .setPositiveButton("Use", (dialog, which) -> {
                    String typed = hex.getText() == null ? "" : hex.getText().toString().trim();
                    int result = RunnaColourMath.parseHex(typed);
                    if (result == -1) {
                        result = RunnaColourMath.argb(state[0], state[1], state[2]);
                    }
                    onPick.result(result);
                })
                .show();
    }

    /** Hue/saturation wheel; the brightness stays on the slider. */
    private static final class WheelView extends View {
        private final float[] state;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
        private Runnable listener;
        private float cx;
        private float cy;
        private float radius;

        WheelView(Context context, float[] state) {
            super(context);
            this.state = state;
        }

        void setListener(Runnable listener) {
            this.listener = listener;
        }

        @Override
        protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
            cx = width / 2f;
            cy = height / 2f;
            radius = Math.min(cx, cy) - dp(6);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            if (radius <= 0) return;
            float[] hsv = {0f, 1f, 1f};
            float bar = radius / 180f;
            for (int hue = 0; hue < 360; hue += 2) {
                hsv[0] = hue / 360f;
                for (float r = radius; r > radius - bar * 12; r -= bar) {
                    hsv[1] = 1f - ((radius - r) / (bar * 12));
                    paint.setColor(Color.HSVToColor(hsv));
                    float angle = (float) Math.toRadians(hue);
                    float inner = r - bar;
                    canvas.drawLine(
                            cx + (float) Math.cos(angle) * r, cy + (float) Math.sin(angle) * r,
                            cx + (float) Math.cos(angle) * inner,
                            cy + (float) Math.sin(angle) * inner, paint);
                }
            }
            float angle = (float) Math.toRadians(state[0] * 360f);
            float rr = radius - (bar * 12) * (1f - state[1]);
            dot.setColor(0xFFFFFFFF);
            canvas.drawCircle(cx + (float) Math.cos(angle) * rr, cy + (float) Math.sin(angle) * rr,
                    dp(7), dot);
            dot.setColor(0xFF000000);
            canvas.drawCircle(cx + (float) Math.cos(angle) * rr, cy + (float) Math.sin(angle) * rr,
                    dp(4), dot);
        }

        @Override
        public boolean onTouchEvent(android.view.MotionEvent event) {
            if (event.getAction() != android.view.MotionEvent.ACTION_DOWN
                    && event.getAction() != android.view.MotionEvent.ACTION_MOVE) {
                return true;
            }
            float dx = event.getX() - cx;
            float dy = event.getY() - cy;
            float distance = (float) Math.sqrt(dx * dx + dy * dy);
            float outer = radius - dp(2);
            float inner = radius - dp(48);
            float hueDeg = (float) Math.toDegrees(Math.atan2(dy, dx));
            if (hueDeg < 0) hueDeg += 360f;
            float saturation = 1f - Math.max(0f, Math.min(1f, (distance - inner) / (outer - inner)));
            state[0] = hueDeg / 360f;
            state[1] = saturation;
            if (listener != null) listener.run();
            invalidate();
            return true;
        }

        private float dp(float value) {
            return value * getResources().getDisplayMetrics().density;
        }
    }

    private int dp(float value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    /** Callback so the caller does not need a SAM interface name of its own. */
    public interface IntResult {
        void result(int colour);
    }

    private interface SeekConsumer {
        void onProgress(int progress);
    }

    private static final class SimpleSeekListener implements SeekBar.OnSeekBarChangeListener {
        private final SeekConsumer consumer;

        SimpleSeekListener(SeekConsumer consumer) {
            this.consumer = consumer;
        }

        @Override
        public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
            consumer.onProgress(progress);
        }

        @Override
        public void onStartTrackingTouch(SeekBar bar) {
        }

        @Override
        public void onStopTrackingTouch(SeekBar bar) {
        }
    }
}