package app.template.extension;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.function.IntConsumer;

/** Full screen picker: hex input, swatches, shade square and hue bar. */
final class ColorPicker {
    private static final int[] SWATCHES = {
            0xffc23f38, 0xffde742d, 0xfff6c443, 0xffafb446, 0xff5e9e52, 0xff456445, 0xff6ee5b8, 0xff3b877c,
            0xff51b4ce, 0xff2860a0, 0xff5f6bba, 0xff62519f, 0xff832ca5, 0xffc43360, 0xff76564a, 0xff596d79};

    private final float[] hsv = new float[3];
    private final Context c;
    private final float dp;
    private View preview;
    private EditText hex;
    private Area shades, hues;
    private boolean updating;

    private ColorPicker(Context c, int start) {
        this.c = c;
        dp = c.getResources().getDisplayMetrics().density;
        Color.colorToHSV(start, hsv);
    }

    static void show(Context c, int start, IntConsumer onSave) {
        new ColorPicker(c, start).open(onSave);
    }

    private int px(int value) {
        return (int) (value * dp);
    }

    private GradientDrawable box(int fill, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fill);
        d.setCornerRadius(px(radius));
        d.setStroke(px(1), 0x40ffffff);
        return d;
    }

    private void open(IntConsumer onSave) {
        Dialog dialog = new Dialog(c, android.R.style.Theme_DeviceDefault_NoActionBar);
        LinearLayout list = new LinearLayout(c);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setGravity(Gravity.CENTER_VERTICAL);
        list.setPadding(px(16), px(16), px(16), px(16));

        TextView title = new TextView(c);
        title.setText("Accent color");
        title.setTextSize(24);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);
        list.addView(title, -1, -2);

        LinearLayout top = new LinearLayout(c);
        top.setGravity(Gravity.CENTER_VERTICAL);
        preview = new View(c);
        top.addView(preview, px(56), px(56));
        hex = new EditText(c);
        hex.setSingleLine();
        hex.setTextColor(Color.WHITE);
        hex.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        hex.setFilters(new InputFilter[]{new InputFilter.LengthFilter(7)});
        hex.setBackground(box(Color.BLACK, 12));
        hex.setPadding(px(16), 0, px(16), 0);
        LinearLayout.LayoutParams input = new LinearLayout.LayoutParams(0, px(56), 1);
        input.leftMargin = px(12);
        top.addView(hex, input);
        add(list, top, -2);

        for (int row = 0; row < 2; row++) {
            LinearLayout line = new LinearLayout(c);
            for (int i = row * 8; i < row * 8 + 8; i++) {
                int color = SWATCHES[i];
                View swatch = new View(c);
                swatch.setBackground(box(color, 12));
                swatch.setOnClickListener(v -> set(color, true));
                LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, px(38), 1);
                p.setMargins(px(4), 0, px(4), 0);
                line.addView(swatch, p);
            }
            add(list, line, -2);
        }

        shades = new Area(c, false);
        add(list, shades, px(200));
        hues = new Area(c, true);
        add(list, hues, px(28));

        LinearLayout buttons = new LinearLayout(c);
        buttons.addView(button("Cancel", v -> dialog.dismiss()), new LinearLayout.LayoutParams(0, px(48), 1));
        LinearLayout.LayoutParams save = new LinearLayout.LayoutParams(0, px(48), 1);
        save.leftMargin = px(12);
        buttons.addView(button("Save", v -> {
            dialog.dismiss();
            onSave.accept(Color.HSVToColor(hsv));
        }), save);
        add(list, buttons, -2);

        hex.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int d) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int d) {}
            @Override public void afterTextChanged(Editable s) {
                String value = s.toString().replace("#", "");
                if (!updating && value.matches("[0-9a-fA-F]{6}")) {
                    set(0xff000000 | Integer.parseInt(value, 16), false);
                }
            }
        });

        ScrollView scroll = new ScrollView(c);
        scroll.setFillViewport(true);
        scroll.setFitsSystemWindows(true);
        scroll.addView(list);
        dialog.setContentView(scroll);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.BLACK));
        dialog.getWindow().setLayout(-1, -1);
        refresh(true);
        dialog.show();
    }

    private void add(LinearLayout list, View view, int height) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, height);
        p.topMargin = px(14);
        list.addView(view, p);
    }

    private Button button(String label, View.OnClickListener click) {
        Button b = new Button(c);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextColor(Color.WHITE);
        b.setBackground(box(Color.BLACK, 24));
        b.setOnClickListener(click);
        return b;
    }

    private void set(int color, boolean writeHex) {
        Color.colorToHSV(color, hsv);
        refresh(writeHex);
    }

    private void refresh(boolean writeHex) {
        int color = Color.HSVToColor(hsv);
        preview.setBackground(box(color, 28));
        if (writeHex) {
            updating = true;
            hex.setText(String.format("#%06X", color & 0xffffff));
            updating = false;
        }
        shades.invalidate();
        hues.invalidate();
    }

    /** The shade square (saturation across, brightness down) or the hue bar. */
    private final class Area extends View {
        private final boolean hueBar;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        Area(Context context, boolean hueBar) {
            super(context);
            this.hueBar = hueBar;
        }

        private void fill(Canvas canvas, Shader shader) {
            paint.setStyle(Paint.Style.FILL);
            paint.setShader(shader);
            canvas.drawRoundRect(new RectF(0, 0, getWidth(), getHeight()), px(12), px(12), paint);
            paint.setShader(null);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth(), h = getHeight(), x, y;
            if (hueBar) {
                fill(canvas, new LinearGradient(0, 0, w, 0, new int[]{Color.RED, Color.YELLOW, Color.GREEN,
                        Color.CYAN, Color.BLUE, Color.MAGENTA, Color.RED}, null, Shader.TileMode.CLAMP));
                x = hsv[0] / 360 * w;
                y = h / 2;
            } else {
                int pure = Color.HSVToColor(new float[]{hsv[0], 1, 1});
                fill(canvas, new LinearGradient(0, 0, w, 0, Color.WHITE, pure, Shader.TileMode.CLAMP));
                fill(canvas, new LinearGradient(0, 0, 0, h, 0, Color.BLACK, Shader.TileMode.CLAMP));
                x = hsv[1] * w;
                y = (1 - hsv[2]) * h;
            }
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(px(3));
            paint.setColor(Color.WHITE);
            canvas.drawCircle(Math.max(px(12), Math.min(w - px(12), x)),
                    Math.max(px(12), Math.min(h - px(12), y)), px(10), paint);
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            getParent().requestDisallowInterceptTouchEvent(true);
            float x = Math.max(0, Math.min(1, e.getX() / getWidth()));
            float y = Math.max(0, Math.min(1, e.getY() / getHeight()));
            if (hueBar) {
                hsv[0] = Math.min(359.9f, x * 360);
            } else {
                hsv[1] = x;
                hsv[2] = 1 - y;
            }
            refresh(true);
            return true;
        }
    }
}
