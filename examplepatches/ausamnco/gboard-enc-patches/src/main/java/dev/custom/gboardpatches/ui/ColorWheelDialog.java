package dev.custom.gboardpatches.ui;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;

/**
 * Interactive HSV Color Wheel Picker Dialog for Gboard glide typing trail.
 * Features Light/Dark adaptive styling, live tapered trail preview, tap-to-edit hex input,
 * brightness slider, and quick-selection presets.
 */
public class ColorWheelDialog {

    private static final String PREF_KEY_CUSTOM_COLOR = GlideTrailPreferences.PREF_CUSTOM_COLOR;

    public static void show(final Context context, final Object preference) {
        showInternal(context, preference, PREF_KEY_CUSTOM_COLOR, "Trail Color Wheel", 0xFF00E5FF, true);
    }

    public static void showForKey(final Context context, final Object preference, final String prefKey) {
        if (context == null || prefKey == null) return;
        String title = "Choose Color";
        int fallback = 0xFF1C2333;
        if (GlideTrailPreferences.PREF_COLOR_BG.equals(prefKey)) {
            title = "Keyboard Background Color";
            fallback = 0xFF141824;
        } else if (GlideTrailPreferences.PREF_COLOR_HEADER.equals(prefKey)) {
            title = "Toolbar / Header Color";
            fallback = 0xFF1A2030;
        } else if (GlideTrailPreferences.PREF_COLOR_KEY.equals(prefKey)) {
            title = "Letter Key Color";
            fallback = 0xFF2B3245;
        } else if (GlideTrailPreferences.PREF_COLOR_MODIFIER.equals(prefKey)) {
            title = "Modifier & Function Key Color";
            fallback = 0xFF212838;
        } else if (GlideTrailPreferences.PREF_COLOR_SPACEBAR.equals(prefKey)) {
            title = "Spacebar Color";
            fallback = 0xFF2B3245;
        } else if (GlideTrailPreferences.PREF_COLOR_ACTION.equals(prefKey)) {
            title = "Enter / Action Key Color";
            fallback = 0xFF4C8BF5;
        } else if (GlideTrailPreferences.PREF_COLOR_TEXT.equals(prefKey)) {
            title = "Key Text & Icon Color";
            fallback = 0xFFFFFFFF;
        } else if (GlideTrailPreferences.PREF_COLOR_ACTION_TEXT.equals(prefKey)) {
            title = "Enter / Action Icon Color";
            fallback = 0xFFFFFFFF;
        }
        showInternal(context, preference, prefKey, title, fallback, false);
    }

    private static void showInternal(
        final Context context,
        final Object preference,
        final String prefKey,
        final String dialogTitle,
        final int fallbackColor,
        final boolean isGlideTrail
    ) {
        if (context == null) return;

        int initialColor = GlideTrailPreferences.getPrefInt(context, prefKey, 0);
        if (initialColor == 0) {
            initialColor = fallbackColor;
        }
        final int currentOpacityPct = GlideTrailPreferences.getPrefInt(context, GlideTrailPreferences.PREF_OPACITY, 98);
        final int currentWidthDp = GlideTrailPreferences.getPrefInt(context, GlideTrailPreferences.PREF_WIDTH_DP, 13);

        final float[] hsv = new float[3];
        Color.colorToHSV(initialColor, hsv);

        ScrollView scrollView = new ScrollView(context);
        final LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        int padding = UiThemeHelper.dpToPx(context, 16);
        layout.setPadding(padding, padding, padding, padding);
        layout.setGravity(Gravity.CENTER_HORIZONTAL);
        scrollView.addView(layout);

        // 1. Preview Row: Color Swatch + Clickable Hex Badge
        final LinearLayout previewRow = new LinearLayout(context);
        previewRow.setOrientation(LinearLayout.HORIZONTAL);
        previewRow.setGravity(Gravity.CENTER_VERTICAL);
        previewRow.setLayoutParams(new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        final View colorSwatch = new View(context);
        int swatchSize = UiThemeHelper.dpToPx(context, 42);
        LinearLayout.LayoutParams swatchLp = new LinearLayout.LayoutParams(swatchSize, swatchSize);
        swatchLp.rightMargin = UiThemeHelper.dpToPx(context, 12);
        colorSwatch.setLayoutParams(swatchLp);
        updateSwatch(context, colorSwatch, initialColor);

        final TextView hexText = new TextView(context);
        hexText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        hexText.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        hexText.setTextColor(UiThemeHelper.primaryText(context));
        hexText.setText(formatHex(initialColor));

        final TextView hexHint = new TextView(context);
        hexHint.setText("Tap to edit hex");
        hexHint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        hexHint.setTextColor(UiThemeHelper.mutedText(context));

        LinearLayout hexCol = new LinearLayout(context);
        hexCol.setOrientation(LinearLayout.VERTICAL);
        hexCol.setPadding(
            UiThemeHelper.dpToPx(context, 12),
            UiThemeHelper.dpToPx(context, 6),
            UiThemeHelper.dpToPx(context, 12),
            UiThemeHelper.dpToPx(context, 6)
        );
        hexCol.setBackground(UiThemeHelper.makePillDrawable(context, false, 10));
        hexCol.setClickable(true);
        hexCol.addView(hexText);
        hexCol.addView(hexHint);
        LinearLayout.LayoutParams hexLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        hexCol.setLayoutParams(hexLp);

        previewRow.addView(colorSwatch);
        previewRow.addView(hexCol);
        layout.addView(previewRow);

        // 1b. Live Tapered Trail Preview Card (only for Glide Trail color wheel)
        final TrailPreviewView trailPreview;
        if (isGlideTrail) {
            trailPreview = new TrailPreviewView(context, initialColor, currentOpacityPct, currentWidthDp);
            LinearLayout.LayoutParams tpLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, UiThemeHelper.dpToPx(context, 52));
            tpLp.topMargin = UiThemeHelper.dpToPx(context, 10);
            trailPreview.setLayoutParams(tpLp);
            layout.addView(trailPreview);
        } else {
            trailPreview = null;
        }

        // 2. Interactive HSV Color Wheel View
        int wheelSize = UiThemeHelper.dpToPx(context, 224);
        final ColorWheelView wheelView = new ColorWheelView(context, wheelSize, hsv[0], hsv[1]);
        LinearLayout.LayoutParams wheelLp = new LinearLayout.LayoutParams(wheelSize, wheelSize);
        wheelLp.topMargin = UiThemeHelper.dpToPx(context, 12);
        wheelLp.bottomMargin = UiThemeHelper.dpToPx(context, 10);
        wheelView.setLayoutParams(wheelLp);
        layout.addView(wheelView);

        // 3. Brightness / Value Label & SeekBar
        final TextView valLabel = new TextView(context);
        valLabel.setText("Brightness: " + Math.round(hsv[2] * 100) + "%");
        valLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        valLabel.setTextColor(UiThemeHelper.secondaryText(context));
        layout.addView(valLabel);

        final SeekBar valSeekBar = new SeekBar(context);
        valSeekBar.setMax(100);
        valSeekBar.setProgress(Math.round(hsv[2] * 100));
        LinearLayout.LayoutParams seekLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        seekLp.topMargin = UiThemeHelper.dpToPx(context, 4);
        seekLp.bottomMargin = UiThemeHelper.dpToPx(context, 10);
        valSeekBar.setLayoutParams(seekLp);
        layout.addView(valSeekBar);

        final Runnable colorUpdater = new Runnable() {
            @Override
            public void run() {
                hsv[0] = wheelView.getHue();
                hsv[1] = wheelView.getSaturation();
                hsv[2] = valSeekBar.getProgress() / 100.0f;
                int chosen = Color.HSVToColor(hsv);
                updateSwatch(context, colorSwatch, chosen);
                hexText.setText(formatHex(chosen));
                valLabel.setText("Brightness: " + valSeekBar.getProgress() + "%");
                if (trailPreview != null) {
                    trailPreview.setTrailColor(chosen);
                }
            }
        };

        wheelView.setOnColorChangeListener(colorUpdater);
        valSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                colorUpdater.run();
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Tap-to-edit Hex dialog
        hexCol.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showHexInputDialog(context, hexText.getText().toString(), new HexColorCallback() {
                    @Override
                    public void onColorParsed(int parsedColor) {
                        Color.colorToHSV(parsedColor, hsv);
                        wheelView.setHueAndSaturation(hsv[0], hsv[1]);
                        valSeekBar.setProgress(Math.round(hsv[2] * 100));
                        colorUpdater.run();
                    }
                });
            }
        });

        // 4. Quick Preset Chips
        TextView presetLabel = new TextView(context);
        presetLabel.setText("Quick presets:");
        presetLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        presetLabel.setTextColor(UiThemeHelper.mutedText(context));
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        plp.topMargin = UiThemeHelper.dpToPx(context, 4);
        plp.bottomMargin = UiThemeHelper.dpToPx(context, 6);
        presetLabel.setLayoutParams(plp);
        layout.addView(presetLabel);

        HorizontalScrollView presetScroll = new HorizontalScrollView(context);
        presetScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout presetContainer = new LinearLayout(context);
        presetContainer.setOrientation(LinearLayout.HORIZONTAL);
        presetScroll.addView(presetContainer);

        final int[] presets = isGlideTrail
            ? new int[] {
                0xFF00E5FF, // Neon Cyan
                0xFF2979FF, // Electric Blue
                0xFFD500F9, // Electric Purple
                0xFFFF4081, // Hot Pink
                0xFFFF1744, // Vibrant Red
                0xFFFF6D00, // Neon Orange
                0xFFFFD600, // Golden Yellow
                0xFF00E676, // Electric Green
                0xFFFFFFFF  // Pure White
            }
            : new int[] {
                0xFF0B0E14, // Deep Obsidian
                0xFF161B26, // Midnight Slate
                0xFF1E293B, // Glass Navy
                0xFF2D3748, // Charcoal Glass
                0xFF3B82F6, // Sapphire Accent
                0xFF8B5CF6, // Amethyst
                0xFF06B6D4, // Ice Cyan
                0xFF10B981, // Emerald
                0xFFF43F5E, // Rose
                0xFFF8FAFC, // Frosted Snow
                0xFFFFFFFF  // Pure White
            };

        for (final int pColor : presets) {
            View chip = new View(context);
            int chipSize = UiThemeHelper.dpToPx(context, 32);
            LinearLayout.LayoutParams chipLp = new LinearLayout.LayoutParams(chipSize, chipSize);
            chipLp.rightMargin = UiThemeHelper.dpToPx(context, 10);
            chip.setLayoutParams(chipLp);
            updateSwatch(context, chip, pColor);
            chip.setClickable(true);
            chip.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Color.colorToHSV(pColor, hsv);
                    wheelView.setHueAndSaturation(hsv[0], hsv[1]);
                    valSeekBar.setProgress(Math.round(hsv[2] * 100));
                    colorUpdater.run();
                }
            });
            presetContainer.addView(chip);
        }
        layout.addView(presetScroll);

        // Build and display AlertDialog
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(dialogTitle);
        builder.setView(scrollView);

        builder.setPositiveButton("Apply", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                hsv[0] = wheelView.getHue();
                hsv[1] = wheelView.getSaturation();
                hsv[2] = valSeekBar.getProgress() / 100.0f;
                int finalColor = Color.HSVToColor(hsv);
                if (isGlideTrail) {
                    GlideTrailPreferences.saveCustomColor(context, preference, finalColor);
                    updatePreferenceSummary(preference, finalColor);
                } else {
                    GlideTrailPreferences.saveColorSlot(context, preference, prefKey, finalColor);
                }
            }
        });

        builder.setNeutralButton("Reset to Theme", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                if (isGlideTrail) {
                    GlideTrailPreferences.saveCustomColor(context, preference, 0);
                    updatePreferenceSummary(preference, 0);
                } else {
                    GlideTrailPreferences.saveColorSlot(context, preference, prefKey, 0);
                }
            }
        });

        builder.setNegativeButton("Cancel", null);
        builder.create().show();
    }

    private interface HexColorCallback {
        void onColorParsed(int color);
    }

    private static void showHexInputDialog(final Context context, String currentHex, final HexColorCallback callback) {
        LinearLayout container = new LinearLayout(context);
        container.setOrientation(LinearLayout.VERTICAL);
        int pad = UiThemeHelper.dpToPx(context, 18);
        container.setPadding(pad, UiThemeHelper.dpToPx(context, 10), pad, 0);

        final EditText input = new EditText(context);
        input.setText(currentHex);
        input.setHint("#00E5FF");
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setTypeface(Typeface.MONOSPACE);
        input.setSelection(input.getText().length());
        container.addView(input);

        final TextView errorText = new TextView(context);
        errorText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        errorText.setTextColor(0xFFEF5350);
        errorText.setVisibility(View.GONE);
        container.addView(errorText);

        AlertDialog.Builder b = new AlertDialog.Builder(context);
        b.setTitle("Enter Hex Color");
        b.setView(container);
        b.setPositiveButton("Set", null);
        b.setNegativeButton("Cancel", null);

        final AlertDialog d = b.create();
        d.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface dialogInterface) {
                d.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        String raw = input.getText().toString().trim().replace("#", "");
                        if (raw.length() == 3) {
                            raw = "" + raw.charAt(0) + raw.charAt(0)
                                + raw.charAt(1) + raw.charAt(1)
                                + raw.charAt(2) + raw.charAt(2);
                        }
                        if (raw.length() == 6 || raw.length() == 8) {
                            try {
                                int parsed = Color.parseColor("#" + raw);
                                // Always store opaque RGB; opacity is controlled separately
                                callback.onColorParsed(0xFF000000 | (parsed & 0x00FFFFFF));
                                d.dismiss();
                                return;
                            } catch (IllegalArgumentException ignored) {}
                        }
                        errorText.setText("Enter a valid 6-digit hex code (e.g. #FF4081)");
                        errorText.setVisibility(View.VISIBLE);
                    }
                });
            }
        });
        d.show();
    }

    public static void updateSummary(Context context, Object preference) {
        if (context == null || preference == null) return;
        int color = GlideTrailPreferences.getPrefInt(context, PREF_KEY_CUSTOM_COLOR, 0);
        updatePreferenceSummary(preference, color);
    }

    private static void updatePreferenceSummary(Object preference, int color) {
        if (preference == null) return;
        String summary;
        if (color != 0) {
            summary = "Active color: " + formatHex(color) + " (Tap to change)";
        } else {
            summary = "Using Gboard stock theme color (Tap to pick custom)";
        }
        GlideTrailPreferences.setSummary(preference, summary);
    }

    private static String formatHex(int color) {
        return String.format("#%06X", (0xFFFFFF & color));
    }

    private static void updateSwatch(Context context, View view, int color) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(color);
        gd.setCornerRadius(UiThemeHelper.dpToPx(context, 8));
        gd.setStroke(UiThemeHelper.dpToPx(context, 1), UiThemeHelper.chipStroke(context, false));
        view.setBackground(gd);
    }

    /**
     * Renders a miniature tapered glide trail stroke preview using the selected color, width, and opacity.
     */
    public static class TrailPreviewView extends View {
        private int trailColor;
        private int opacityPct;
        private int widthDp;
        private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        public TrailPreviewView(Context context, int color, int opacityPct, int widthDp) {
            super(context);
            this.trailColor = color;
            this.opacityPct = opacityPct;
            this.widthDp = widthDp;
            bgPaint.setColor(UiThemeHelper.previewSurface(context));
            strokePaint.setStyle(Paint.Style.STROKE);
            strokePaint.setStrokeCap(Paint.Cap.ROUND);
            strokePaint.setStrokeJoin(Paint.Join.ROUND);
        }

        public void setTrailColor(int color) {
            this.trailColor = color;
            invalidate();
        }

        public void setOpacityPct(int opacityPct) {
            this.opacityPct = opacityPct;
            invalidate();
        }

        public void setWidthDp(int widthDp) {
            this.widthDp = widthDp;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth();
            float h = getHeight();
            if (w <= 0 || h <= 0) return;

            float radius = UiThemeHelper.dpToPx(getContext(), 12);
            canvas.drawRoundRect(new android.graphics.RectF(0, 0, w, h), radius, radius, bgPaint);

            float maxStroke = Math.min(h * 0.62f, UiThemeHelper.dpToPx(getContext(), Math.max(2, widthDp)));
            int maxAlpha = Math.max(25, Math.min(255, (opacityPct * 255) / 100));
            int rgb = trailColor & 0x00FFFFFF;

            int segments = 28;
            float padX = w * 0.12f;
            float spanX = w - (2f * padX);
            float ampY = h * 0.22f;
            float midY = h * 0.5f;

            float prevX = padX;
            float prevY = midY;
            for (int i = 1; i <= segments; i++) {
                float t = i / (float) segments; // 0 = faded tail, 1 = fingertip head
                float x = padX + spanX * t;
                float y = midY - (float) Math.sin(t * Math.PI * 1.65) * ampY;

                strokePaint.setStrokeWidth(Math.max(1.5f, maxStroke * t));
                strokePaint.setColor((Math.round(maxAlpha * t) << 24) | rgb);
                canvas.drawLine(prevX, prevY, x, y, strokePaint);
                prevX = x;
                prevY = y;
            }
        }
    }

    /**
     * Custom View that paints an HSV Color Wheel and handles drag/touch reticle.
     */
    public static class ColorWheelView extends View {
        private final int size;
        private float hue;
        private float saturation;
        private final Paint wheelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint reticlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint reticleInnerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private Bitmap wheelBitmap;
        private Runnable onColorChangeListener;

        public ColorWheelView(Context context, int size, float initialHue, float initialSat) {
            super(context);
            this.size = size;
            this.hue = initialHue;
            this.saturation = initialSat;

            reticlePaint.setStyle(Paint.Style.STROKE);
            reticlePaint.setStrokeWidth(4f);
            reticlePaint.setColor(Color.WHITE);

            reticleInnerPaint.setStyle(Paint.Style.STROKE);
            reticleInnerPaint.setStrokeWidth(2f);
            reticleInnerPaint.setColor(Color.BLACK);
        }

        public void setOnColorChangeListener(Runnable listener) {
            this.onColorChangeListener = listener;
        }

        public float getHue() {
            return hue;
        }

        public float getSaturation() {
            return saturation;
        }

        public void setHueAndSaturation(float h, float s) {
            this.hue = h;
            this.saturation = Math.max(0f, Math.min(1f, s));
            invalidate();
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            setMeasuredDimension(size, size);
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            if (w > 0 && h > 0) {
                generateWheelBitmap(w, h);
            }
        }

        private void generateWheelBitmap(int w, int h) {
            wheelBitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(wheelBitmap);
            float cx = w / 2f;
            float cy = h / 2f;
            float r = Math.min(cx, cy) - 10f;

            int[] colors = new int[] {
                Color.RED, Color.YELLOW, Color.GREEN,
                Color.CYAN, Color.BLUE, Color.MAGENTA, Color.RED
            };
            SweepGradient sweep = new SweepGradient(cx, cy, colors, null);
            wheelPaint.setShader(sweep);
            c.drawCircle(cx, cy, r, wheelPaint);

            RadialGradient radial = new RadialGradient(cx, cy, r, Color.WHITE, 0x00FFFFFF, Shader.TileMode.CLAMP);
            Paint satPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            satPaint.setShader(radial);
            c.drawCircle(cx, cy, r, satPaint);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            if (wheelBitmap != null) {
                canvas.drawBitmap(wheelBitmap, 0, 0, null);
            }

            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;
            float r = Math.min(cx, cy) - 10f;

            double rad = Math.toRadians(hue);
            float dist = saturation * r;
            float rx = cx + (float) (dist * Math.cos(rad));
            float ry = cy + (float) (dist * Math.sin(rad));

            canvas.drawCircle(rx, ry, 12f, reticlePaint);
            canvas.drawCircle(rx, ry, 10f, reticleInnerPaint);
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            ViewParent parent = getParent();
            if (parent != null) {
                int action = event.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_MOVE) {
                    parent.requestDisallowInterceptTouchEvent(true);
                } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    parent.requestDisallowInterceptTouchEvent(false);
                }
            }

            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;
            float r = Math.min(cx, cy) - 10f;

            float dx = event.getX() - cx;
            float dy = event.getY() - cy;
            double dist = Math.hypot(dx, dy);

            saturation = Math.min(1.0f, (float) (dist / r));
            double deg = Math.toDegrees(Math.atan2(dy, dx));
            hue = (float) ((deg + 360.0) % 360.0);

            invalidate();
            if (onColorChangeListener != null) {
                onColorChangeListener.run();
            }
            return true;
        }
    }
}
