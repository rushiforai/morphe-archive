package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Locale;

/**
 * Bottom-sheet color picker: SV square, hue and alpha gradient sliders,
 * preview swatch and hex field. Hex uses trailing alpha: "#rrggbb" when
 * opaque, "#rrggbbaa" otherwise (alpha in the last two digits). Parsing
 * accepts both forms, with or without a leading '#'.
 */
final class ColorPickerDialog {

    interface Listener {
        void onColorPicked(int argb);

        void onColorCanceled();
    }

    private static final String OVERLAY_TAG = "f4t_color_picker";
    private static final int SCRIM_COLOR = 0x99000000;

    private final Activity activity;
    private final HarpyTheme theme;
    private final Listener listener;
    private final FrameLayout overlay;
    private final View scrim;
    private final LinearLayout panel;

    private final float[] hsv = new float[3];
    private final boolean enableAlpha;
    private int alpha;

    private SvView svView;
    private GradientSliderView hueSlider;
    private GradientSliderView alphaSlider;
    private GradientDrawable previewBg;
    private EditText hexEdit;
    private boolean dismissed;

    private ColorPickerDialog(Activity activity, HarpyTheme theme, String title,
                              int initialColor, Listener listener) {
        this(activity, theme, title, initialColor, listener, true);
    }

    private ColorPickerDialog(Activity activity, HarpyTheme theme, String title,
                              int initialColor, Listener listener, boolean enableAlpha) {
        this.activity = activity;
        this.theme = theme;
        this.listener = listener;
        this.enableAlpha = enableAlpha;
        alpha = enableAlpha ? Color.alpha(initialColor) : 255;
        Color.colorToHSV(initialColor, hsv);

        overlay = new FrameLayout(activity);
        overlay.setTag(OVERLAY_TAG);
        overlay.setFocusable(true);
        overlay.setFocusableInTouchMode(true);
        overlay.setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                if (keyCode == KeyEvent.KEYCODE_BACK
                        && event.getAction() == KeyEvent.ACTION_UP) {
                    finish(false, 0);
                    return true;
                }
                return false;
            }
        });
        overlay.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        scrim = new View(activity);
        scrim.setBackgroundColor(SCRIM_COLOR);
        scrim.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(false, 0);
            }
        });
        overlay.addView(scrim, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        panel = new LinearLayout(activity);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(0, 0, 0, dp(16));
        panel.setClickable(true);
        GradientDrawable panelBg = new GradientDrawable();
        panelBg.setColor(theme.solidCard1);
        panelBg.setCornerRadius(dp(12));
        panel.setBackground(panelBg);

        svView = new SvView(activity);
        panel.addView(svView, topMarginParams(
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT), 0));

        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(16), dp(16), dp(16), 0);

        hueSlider = new GradientSliderView(activity, false);
        alphaSlider = new GradientSliderView(activity, true);
        body.addView(buildSlidersWithSwatchRow());
        body.addView(buildHexField(), topMarginParams(14));
        body.addView(buildButtonsRow(), topMarginParams(16));
        panel.addView(body, new LinearLayout.LayoutParams(-1, -2));

        FrameLayout.LayoutParams panelParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER);
        int margin = dp(24);
        panelParams.setMargins(margin, margin, margin, margin);
        overlay.addView(panel, panelParams);

        refreshFromControls();
    }

    static boolean dismissIfOpen(Activity activity) {
        if (activity == null || activity.getWindow() == null) return false;
        View decorView = activity.getWindow().getDecorView();
        if (!(decorView instanceof ViewGroup)) return false;
        ViewGroup decor = (ViewGroup) decorView;
        View existing = decor.findViewWithTag(OVERLAY_TAG);
        if (existing == null) return false;
        decor.removeView(existing);
        return true;
    }

    static void show(Activity activity, HarpyTheme theme, String title,
                     int initialColor, Listener listener) {
        show(activity, theme, title, initialColor, listener, true);
    }

    static void show(Activity activity, HarpyTheme theme, String title,
                     int initialColor, Listener listener, boolean enableAlpha) {
        if (activity == null || theme == null) return;
        if (activity.getWindow() == null) return;
        View decorView = activity.getWindow().getDecorView();
        if (!(decorView instanceof ViewGroup)) return;
        ViewGroup decor = (ViewGroup) decorView;
        if (decor.findViewWithTag(OVERLAY_TAG) != null) return;
        ColorPickerDialog dialog = new ColorPickerDialog(
                activity, theme, title == null ? "" : title, initialColor, listener,
                enableAlpha);
        dialog.attach(decor);
    }

    private void attach(ViewGroup decor) {
        decor.addView(overlay);
        overlay.requestFocus();
        scrim.setAlpha(0f);
        panel.setAlpha(0f);
        panel.setScaleX(0.95f);
        panel.setScaleY(0.95f);
        panel.post(new Runnable() {
            @Override
            public void run() {
                if (dismissed) return;
                panel.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(180).start();
                scrim.animate().alpha(1f).setDuration(180).start();
            }
        });
    }

    private View buildSlidersWithSwatchRow() {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        View swatch = new View(activity);
        previewBg = new GradientDrawable();
        previewBg.setShape(GradientDrawable.OVAL);
        previewBg.setStroke(Math.max(1, dp(1)), theme.divider);
        swatch.setBackground(previewBg);
        swatch.setLayoutParams(new LinearLayout.LayoutParams(dp(40), dp(40)));
        row.addView(swatch);

        LinearLayout sliders = new LinearLayout(activity);
        sliders.setOrientation(LinearLayout.VERTICAL);
        sliders.addView(hueSlider, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(28)));
        alphaSlider.setVisibility(enableAlpha ? View.VISIBLE : View.GONE);
        sliders.addView(alphaSlider, topMarginParams(
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, dp(28)), 8));

        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(0, -2, 1f);
        sp.leftMargin = dp(14);
        row.addView(sliders, sp);
        return row;
    }

    private View buildHexField() {
        hexEdit = new EditText(activity);
        hexEdit.setSingleLine(true);
        hexEdit.setTextSize(15);
        hexEdit.setTypeface(Fonts.openSans(activity, false));
        hexEdit.setTextColor(theme.text);
        hexEdit.setHintTextColor(theme.subtext);
        hexEdit.setHint(enableAlpha ? "#rrggbbaa" : "#rrggbb");
        hexEdit.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        hexEdit.setImeOptions(EditorInfo.IME_ACTION_DONE);
        hexEdit.setPadding(dp(12), dp(10), dp(12), dp(10));
        hexEdit.setBackground(hexBoxBg(false));
        hexEdit.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                boolean done = actionId == EditorInfo.IME_ACTION_DONE;
                boolean enter = event != null
                        && event.getAction() == KeyEvent.ACTION_DOWN
                        && event.getKeyCode() == KeyEvent.KEYCODE_ENTER;
                if (!done && !enter) return false;
                commitHex();
                hexEdit.clearFocus();
                return true;
            }
        });
        hexEdit.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                hexEdit.setBackground(hexBoxBg(hasFocus));
                if (!hasFocus) commitHex();
            }
        });
        return hexEdit;
    }

    private GradientDrawable hexBoxBg(boolean focused) {
        GradientDrawable hexBg = new GradientDrawable();
        hexBg.setColor(0x00000000);
        hexBg.setCornerRadius(dp(12));
        hexBg.setStroke(Math.max(1, dp(focused ? 2 : 1)),
                focused ? theme.primary : theme.divider);
        return hexBg;
    }

    private View buildButtonsRow() {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        TextView cancel = new TextView(activity);
        cancel.setText(HarpyI18n.t("theme_custom.discard", "discard"));
        cancel.setTextSize(15);
        cancel.setTypeface(Fonts.comfortaa(activity, false));
        cancel.setTextColor(theme.accent);
        cancel.setGravity(Gravity.CENTER);
        cancel.setPadding(dp(16), dp(12), dp(16), dp(12));
        cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(false, 0);
            }
        });
        FrameLayout cancelWrap = new FrameLayout(activity);
        cancelWrap.addView(cancel, new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER));
        row.addView(cancelWrap, new LinearLayout.LayoutParams(0, -2, 1f));

        TextView select = new TextView(activity);
        select.setText(HarpyI18n.t("common.select", "select"));
        select.setTextSize(15);
        select.setTypeface(Fonts.comfortaa(activity, false));
        select.setTextColor(theme.onPrimary);
        select.setGravity(Gravity.CENTER);
        select.setPadding(dp(24), dp(10), dp(24), dp(10));
        GradientDrawable selectBg = new GradientDrawable();
        selectBg.setColor(theme.accent);
        selectBg.setCornerRadius(dp(24));
        select.setBackground(selectBg);
        select.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(true, currentArgb());
            }
        });
        FrameLayout selectWrap = new FrameLayout(activity);
        selectWrap.addView(select, new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER));
        row.addView(selectWrap, new LinearLayout.LayoutParams(0, -2, 1f));
        return row;
    }

    private int currentArgb() {
        return Color.HSVToColor(alpha, hsv);
    }

    private void refreshFromControls() {
        if (previewBg != null) previewBg.setColor(currentArgb());
        if (hexEdit != null && !hexEdit.hasFocus()) {
            String text = formatHex(currentArgb());
            hexEdit.setText(text);
            hexEdit.setSelection(text.length());
        }
        if (svView != null) svView.invalidate();
        if (hueSlider != null) hueSlider.invalidate();
        if (alphaSlider != null) alphaSlider.invalidate();
    }

    private void commitHex() {
        if (dismissed || hexEdit == null) return;
        Integer parsed = parseHex(hexEdit.getText().toString());
        if (parsed == null) {
            String text = formatHex(currentArgb());
            hexEdit.setText(text);
            hexEdit.setSelection(text.length());
            return;
        }
        alpha = enableAlpha ? Color.alpha(parsed.intValue()) : 255;
        Color.colorToHSV(parsed.intValue(), hsv);
        String text = formatHex(parsed.intValue());
        hexEdit.setText(text);
        hexEdit.setSelection(text.length());
        if (previewBg != null) previewBg.setColor(parsed.intValue());
        if (svView != null) svView.invalidate();
        if (hueSlider != null) hueSlider.invalidate();
        if (alphaSlider != null) alphaSlider.invalidate();
    }

    private void finish(boolean picked, int argb) {
        if (dismissed) return;
        dismissed = true;
        scrim.animate().cancel();
        panel.animate().cancel();
        float target = panel.getHeight();
        if (target <= 0f) target = panel.getTranslationY();
        if (target <= 0f) {
            target = activity.getResources().getDisplayMetrics().heightPixels;
        }
        panel.animate().alpha(0f).setDuration(150).start();
        scrim.animate().alpha(0f).setDuration(150).withEndAction(new Runnable() {
            @Override
            public void run() {
                if (overlay.getParent() instanceof ViewGroup) {
                    ((ViewGroup) overlay.getParent()).removeView(overlay);
                }
            }
        }).start();
        scrim.setClickable(false);
        panel.setClickable(false);
        if (listener != null) {
            if (picked) {
                listener.onColorPicked(argb);
            } else {
                listener.onColorCanceled();
            }
        }
    }

    private String formatHex(int argb) {
        int r = Color.red(argb);
        int g = Color.green(argb);
        int b = Color.blue(argb);
        int a = Color.alpha(argb);
        if (!enableAlpha) {
            return String.format(Locale.US, "#%02x%02x%02x", r, g, b);
        }
        return String.format(Locale.US, "#%02x%02x%02x%02x", r, g, b, a);
    }

    private static Integer parseHex(String raw) {
        if (raw == null) return null;
        String s = raw.trim();
        if (s.startsWith("#")) s = s.substring(1);
        if (s.length() != 6 && s.length() != 8) return null;
        long value;
        try {
            value = Long.parseLong(s, 16);
        } catch (NumberFormatException ignored) {
            return null;
        }
        int a = 255;
        int r;
        int g;
        int b;
        if (s.length() == 8) {
            r = (int) (value >>> 24) & 0xFF;
            g = (int) (value >>> 16) & 0xFF;
            b = (int) (value >>> 8) & 0xFF;
            a = (int) value & 0xFF;
        } else {
            r = (int) (value >>> 16) & 0xFF;
            g = (int) (value >>> 8) & 0xFF;
            b = (int) value & 0xFF;
        }
        return Integer.valueOf(Color.argb(a, r, g, b));
    }

    private static float clamp01(float value) {
        if (value < 0f) return 0f;
        if (value > 1f) return 1f;
        return value;
    }

    private LinearLayout.LayoutParams topMarginParams(int dpValue) {
        return topMarginParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
                dpValue);
    }

    private LinearLayout.LayoutParams topMarginParams(
            LinearLayout.LayoutParams params, int dpValue) {
        params.topMargin = dp(dpValue);
        return params;
    }

    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }

    private final class SvView extends View {

        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        SvView(Activity context) {
            super(context);
            // Square SV area (capped), per spec palette geometry.
            initTouch();
        }

        @Override
        protected void onMeasure(int widthSpec, int heightSpec) {
            super.onMeasure(widthSpec, heightSpec);
            int w = MeasureSpec.getSize(widthSpec);
            int h = Math.min(w, ColorPickerDialog.this.dp(320));
            setMeasuredDimension(w, h);
        }

        void initTouch() {
            setOnTouchListener(new View.OnTouchListener() {
                @Override
                public boolean onTouch(View v, MotionEvent event) {
                    int action = event.getAction();
                    if (action != MotionEvent.ACTION_DOWN
                            && action != MotionEvent.ACTION_MOVE) {
                        return action == MotionEvent.ACTION_UP
                                || action == MotionEvent.ACTION_CANCEL;
                    }
                    int[] loc = new int[2];
                    v.getLocationOnScreen(loc);
                    float x = event.getRawX() - loc[0];
                    float y = event.getRawY() - loc[1];
                    int w = Math.max(1, v.getWidth());
                    int h = Math.max(1, v.getHeight());
                    hsv[1] = clamp01(x / w);
                    hsv[2] = clamp01(1f - y / h);
                    refreshFromControls();
                    return true;
                }
            });
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;
            float radius = ColorPickerDialog.this.dp(12);
            int hueColor = Color.HSVToColor(255, new float[]{hsv[0], 1f, 1f});

            Path clip = new Path();
            clip.addRoundRect(new RectF(0, 0, w, h),
                    new float[]{radius, radius, radius, radius, 0f, 0f, 0f, 0f},
                    Path.Direction.CW);
            canvas.save();
            canvas.clipPath(clip);
            paint.setShader(new LinearGradient(0, 0, w, 0,
                    Color.WHITE, hueColor, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, w, h, paint);
            paint.setShader(new LinearGradient(0, 0, 0, h,
                    0x00000000, 0xFF000000, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, w, h, paint);
            paint.setShader(null);
            canvas.restore();

            float thumbR = ColorPickerDialog.this.dp(12);
            float cx = hsv[1] * w;
            float cy = (1f - hsv[2]) * h;
            cx = Math.max(thumbR, Math.min(w - thumbR, cx));
            cy = Math.max(thumbR, Math.min(h - thumbR, cy));

            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(ColorPickerDialog.this.dp(2));
            paint.setColor(0xFF000000);
            canvas.drawCircle(cx, cy, thumbR, paint);
            paint.setColor(Color.WHITE);
            canvas.drawCircle(cx, cy, thumbR, paint);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(ColorPickerDialog.this.currentArgb());
            canvas.drawCircle(cx, cy, thumbR - ColorPickerDialog.this.dp(2), paint);
            paint.setStyle(Paint.Style.FILL);
        }
    }

    private final class GradientSliderView extends View {

        private final boolean alphaSlider;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        GradientSliderView(Activity context, boolean alphaSlider) {
            super(context);
            this.alphaSlider = alphaSlider;
            setOnTouchListener(new View.OnTouchListener() {
                @Override
                public boolean onTouch(View v, MotionEvent event) {
                    int action = event.getAction();
                    if (action != MotionEvent.ACTION_DOWN
                            && action != MotionEvent.ACTION_MOVE) {
                        return action == MotionEvent.ACTION_UP
                                || action == MotionEvent.ACTION_CANCEL;
                    }
                    int[] loc = new int[2];
                    v.getLocationOnScreen(loc);
                    float x = event.getRawX() - loc[0];
                    float thumbR = ColorPickerDialog.this.dp(10);
                    float span = Math.max(1f, v.getWidth() - 2f * thumbR);
                    float fraction = clamp01((x - thumbR) / span);
                    if (GradientSliderView.this.alphaSlider) {
                        ColorPickerDialog.this.alpha = Math.round(fraction * 255f);
                    } else {
                        float hue = fraction * 360f;
                        hsv[0] = hue >= 360f ? 0f : hue;
                    }
                    refreshFromControls();
                    return true;
                }
            });
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;
            float thumbR = ColorPickerDialog.this.dp(10);
            float left = thumbR;
            float right = w - thumbR;
            if (right <= left) return;
            float trackH = ColorPickerDialog.this.dp(12);
            float top = (h - trackH) / 2f;
            float bottom = top + trackH;
            float trackRadius = trackH / 2f;

            Path clip = new Path();
            clip.addRoundRect(new RectF(left, top, right, bottom),
                    trackRadius, trackRadius, Path.Direction.CW);
            canvas.save();
            canvas.clipPath(clip);
            if (alphaSlider) {
                drawCheckerboard(canvas, left, top, right, bottom);
                int rgb = ColorPickerDialog.this.currentArgb() & 0x00FFFFFF;
                paint.setShader(new LinearGradient(left, top, right, top,
                        rgb, rgb | 0xFF000000, Shader.TileMode.CLAMP));
            } else {
                int[] rainbow = new int[]{
                        Color.HSVToColor(255, new float[]{0f, 1f, 1f}),
                        Color.HSVToColor(255, new float[]{60f, 1f, 1f}),
                        Color.HSVToColor(255, new float[]{120f, 1f, 1f}),
                        Color.HSVToColor(255, new float[]{180f, 1f, 1f}),
                        Color.HSVToColor(255, new float[]{240f, 1f, 1f}),
                        Color.HSVToColor(255, new float[]{300f, 1f, 1f}),
                        Color.HSVToColor(255, new float[]{360f, 1f, 1f})};
                paint.setShader(new LinearGradient(left, top, right, top,
                        rainbow, null, Shader.TileMode.CLAMP));
            }
            canvas.drawRect(left, top, right, bottom, paint);
            paint.setShader(null);
            canvas.restore();

            float fraction;
            int thumbColor;
            if (alphaSlider) {
                fraction = ColorPickerDialog.this.alpha / 255f;
                thumbColor = ColorPickerDialog.this.currentArgb();
            } else {
                fraction = hsv[0] >= 360f ? 0f : hsv[0] / 360f;
                thumbColor = Color.HSVToColor(255, new float[]{hsv[0], 1f, 1f});
            }
            float tx = left + fraction * (right - left);
            float cy = h / 2f;

            paint.setStyle(Paint.Style.FILL);
            paint.setColor(thumbColor);
            canvas.drawCircle(tx, cy, thumbR, paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(ColorPickerDialog.this.dp(2));
            paint.setColor(Color.WHITE);
            canvas.drawCircle(tx, cy, thumbR, paint);
            paint.setColor(0xFF000000);
            paint.setStrokeWidth(Math.max(1, ColorPickerDialog.this.dp(1)));
            canvas.drawCircle(tx, cy, thumbR + paint.getStrokeWidth() / 2f, paint);
            paint.setStyle(Paint.Style.FILL);
        }

        private void drawCheckerboard(Canvas canvas, float left, float top,
                                      float right, float bottom) {
            int cell = Math.max(1, ColorPickerDialog.this.dp(6));
            paint.setStyle(Paint.Style.FILL);
            int row = 0;
            for (float y = top; y < bottom; y += cell, row++) {
                int col = 0;
                for (float x = left; x < right; x += cell, col++) {
                    paint.setColor((row + col) % 2 == 0 ? 0xFFEEEEEE : 0xFF9E9E9E);
                    canvas.drawRect(x, y, Math.min(x + cell, right),
                            Math.min(y + cell, bottom), paint);
                }
            }
        }
    }
}
