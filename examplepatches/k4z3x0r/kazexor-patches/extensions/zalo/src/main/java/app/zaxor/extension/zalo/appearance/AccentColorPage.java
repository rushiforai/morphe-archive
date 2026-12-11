/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.appearance;

import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ComposeShader;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Locale;

import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.settings.RestartPrompt;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * The "Accent color" rows of Zaxor Settings and the color picker they open (saturation/value
 * square, hue bar, hex field and a live preview of the header and a primary button). The same
 * picker edits the accent and the header gradient end (or sets it back to "Auto"). Changes are tracked by
 * {@link RestartPrompt}, which offers the restart when Zaxor Settings closes.
 */
public final class AccentColorPage {
    private AccentColorPage() { }

    private static String hex(int color) {
        return String.format(Locale.US, "#%06X", color & 0xFFFFFF);
    }

    private static GradientDrawable swatch(Context context, int color, boolean darkMode) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.OVAL);
        drawable.setColor(color);
        drawable.setStroke(ZaloUi.px(context, 1), ZaloUi.divider(context, darkMode));
        return drawable;
    }

    /** Whether the "Custom accent color" switch is on; absent means on when a color is stored. */
    private static boolean isEnabled(SharedPreferences prefs) {
        return prefs.getBoolean(ZaxorPrefs.ACCENT_ENABLED, prefs.contains(ZaxorPrefs.ACCENT_COLOR));
    }

    /** The stored colors whether or not the switch is on, or null when no accent color is stored. */
    private static AccentColor.Choice stored(Context context) {
        SharedPreferences prefs = ZaxorPrefs.of(context);
        if (!prefs.contains(ZaxorPrefs.ACCENT_COLOR)) return null;
        int accent = ZaxorPrefs.integer(context, ZaxorPrefs.ACCENT_COLOR, AccentPalette.ZALO_BLUE);
        boolean custom = prefs.getBoolean(ZaxorPrefs.ACCENT_HEADER_END_CUSTOM, false);
        int end = ZaxorPrefs.integer(context, ZaxorPrefs.ACCENT_HEADER_END, AccentPalette.autoHeaderEnd(accent));
        return new AccentColor.Choice(accent, custom, end);
    }

    /**
     * Adds the accent rows to the Appearance group of the settings page: the "Custom accent color"
     * switch with the accent and header gradient end rows linked under it while it is on. Off shows
     * Zalo's colors but keeps the stored ones, so turning it on again brings them back.
     */
    public static void addRows(LinearLayout list, Context context, boolean darkMode, boolean vietnamese) {
        String title = vietnamese ? "Màu chủ đạo" : "Accent color";
        int secondary = ZaloUi.secondaryText(darkMode);
        int pendingColor = ZaloUi.accentColor(darkMode);
        if (!AccentColor.isSupported()) {
            View row = ZaloUi.row(context, title, swatch(context, AccentPalette.ZALO_BLUE, darkMode), false, darkMode, null);
            ZaloUi.setRowNote(ZaloUi.rowTitle(row), title, vietnamese ? "Cần Android 11 trở lên" : "Requires Android 11 or later", secondary);
            row.setAlpha(0.6f);
            row.setOnClickListener(view -> Toast.makeText(context,
                vietnamese ? "Cần Android 11 trở lên" : "Requires Android 11 or later", Toast.LENGTH_SHORT).show());
            list.addView(row);
            return;
        }

        SharedPreferences prefs = ZaxorPrefs.of(context);
        LinearLayout group = ZaloUi.linkedRows(list, context, darkMode);
        Runnable[] update = { null };
        String switchLabel = vietnamese ? "Tùy chỉnh màu chủ đạo" : "Custom accent color";
        View switchRow = ZaloUi.toggleRow(group, context, switchLabel, "edit", isEnabled(prefs), darkMode,
            (button, checked) -> {
                if (isEnabled(prefs) == checked) return;
                prefs.edit().putBoolean(ZaxorPrefs.ACCENT_ENABLED, checked).apply();
                AccentColor.changed(context);
                update[0].run();
            });

        GradientDrawable accentSwatch = swatch(context, AccentPalette.ZALO_BLUE, darkMode);
        View accentRow = ZaloUi.row(context, title, accentSwatch, true, darkMode, null);
        group.addView(accentRow);

        String endTitle = vietnamese ? "Màu cuối thanh tiêu đề" : "Header gradient end";
        String pickAccentFirst = vietnamese ? "Chọn màu chủ đạo trước" : "Pick an accent color first";
        GradientDrawable endSwatch = swatch(context, AccentPalette.ZALO_HEADER_END, darkMode);
        View endRow = ZaloUi.row(context, endTitle, endSwatch, true, darkMode, null);
        group.addView(endRow);
        // Dim the content, not the row: showing/hiding a child row animates the row's own alpha.
        View endContent = (View) ZaloUi.rowTitle(endRow).getParent();

        update[0] = () -> {
            boolean enabled = isEnabled(prefs);
            AccentColor.Choice choice = stored(context);
            boolean pending = RestartPrompt.isPending(AccentColor.RESTART_KEY);
            String switchNote;
            if (enabled) {
                switchNote = choice != null ? (vietnamese ? "Đang dùng " : "Using ") + hex(choice.accent)
                    : (vietnamese ? "Chưa chọn màu, vẫn dùng màu của Zalo" : "No color picked yet, Zalo colors stay");
            } else {
                switchNote = choice != null
                    ? (vietnamese ? "Đã lưu " + hex(choice.accent) + ", đang dùng màu của Zalo"
                        : "Saved " + hex(choice.accent) + ", using Zalo colors")
                    : (vietnamese ? "Đang dùng màu của Zalo" : "Using Zalo colors");
            }
            if (pending) switchNote += vietnamese ? " · chờ khởi động lại" : " · waiting for restart";
            ZaloUi.setRowNote(ZaloUi.rowTitle(switchRow), switchLabel, switchNote, pending ? pendingColor : secondary);

            accentSwatch.setColor(choice != null ? choice.accent : AccentPalette.ZALO_BLUE);
            ZaloUi.setRowNote(ZaloUi.rowTitle(accentRow), title,
                choice != null ? hex(choice.accent) : (vietnamese ? "Mặc định Zalo" : "Zalo default"), secondary);

            String endNote;
            if (choice == null) {
                endSwatch.setColor(AccentPalette.ZALO_HEADER_END);
                endNote = pickAccentFirst;
            } else {
                endSwatch.setColor(choice.headerEnd());
                endNote = choice.customEnd ? hex(choice.headerEnd())
                    : (vietnamese ? "Tự động theo màu chủ đạo · " : "Auto, follows the accent · ") + hex(choice.headerEnd());
            }
            ZaloUi.setRowNote(ZaloUi.rowTitle(endRow), endTitle, endNote, secondary);
            endContent.setAlpha(choice == null ? 0.6f : 1f);

            ZaloUi.setChildRowVisible(list, accentRow, enabled, true);
            ZaloUi.setChildRowVisible(list, endRow, enabled, true);
        };
        accentRow.setOnClickListener(view -> {
            AccentColor.Choice choice = stored(context);
            showPicker(context, darkMode, vietnamese, false, choice == null ? AccentPalette.ZALO_BLUE : choice.accent, update[0]);
        });
        endRow.setOnClickListener(view -> {
            AccentColor.Choice choice = stored(context);
            if (choice == null) {
                Toast.makeText(context, pickAccentFirst, Toast.LENGTH_SHORT).show();
                return;
            }
            showPicker(context, darkMode, vietnamese, true, choice.headerEnd(), update[0]);
        });

        // First render without animation: hide the rows while the switch is off.
        boolean enabled = isEnabled(prefs);
        accentRow.setVisibility(enabled ? View.VISIBLE : View.GONE);
        endRow.setVisibility(enabled ? View.VISIBLE : View.GONE);
        update[0].run();
    }

    // ==================== picker ====================

    /**
     * The shared picker. {@code headerEnd} edits the header gradient end; otherwise the accent.
     * Save stores the color (a header end also turns custom on), records it for the restart prompt
     * and runs {@code onSaved}. In header-end mode, "Auto" makes the end follow the accent again and
     * keeps the stored end color.
     */
    /** Public entry point for Aurora X0R v5.0 Command Studios Deck. */
    public static void show(Context context, boolean darkMode, boolean vietnamese, Runnable onSaved) {
        if (!AccentColor.isSupported()) {
            Toast.makeText(context, vietnamese ? "Cần Android 11 trở lên" : "Requires Android 11 or later", Toast.LENGTH_SHORT).show();
            return;
        }
        int initial = ZaxorPrefs.integer(context, ZaxorPrefs.ACCENT_COLOR, AccentPalette.ZALO_BLUE);
        showPicker(context, darkMode, vietnamese, false, initial, onSaved != null ? onSaved : () -> {});
    }

    private static void showPicker(Context context, boolean darkMode, boolean vietnamese, boolean headerEnd,
            int initial, Runnable onSaved) {
        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        AccentColor.Choice saved = stored(context);
        float[] hsv = new float[3];
        Color.colorToHSV(initial, hsv);

        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = ZaloUi.px(context, 20);
        box.setPadding(pad, pad, pad, ZaloUi.px(context, 16));
        GradientDrawable background = new GradientDrawable();
        background.setColor(ZaloUi.dialogColor(context, darkMode));
        background.setCornerRadius(ZaloUi.px(context, 12));

        TextView heading = ZaloUi.text(context, headerEnd
            ? (vietnamese ? "Màu cuối thanh tiêu đề" : "Header gradient end")
            : (vietnamese ? "Màu chủ đạo" : "Accent color"), darkMode);
        heading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        heading.setTypeface(Typeface.create(heading.getTypeface(), Typeface.BOLD));
        box.addView(heading, matchWrap());

        // Preview: a header with a title and subtitle, and a primary button on the page below.
        LinearLayout preview = new LinearLayout(context);
        preview.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable previewFrame = new GradientDrawable();
        previewFrame.setColor(ZaloUi.surface(context, darkMode));
        previewFrame.setStroke(ZaloUi.px(context, 1), ZaloUi.divider(context, darkMode));
        previewFrame.setCornerRadius(ZaloUi.px(context, 10));
        preview.setBackground(previewFrame);
        preview.setClipToOutline(true);
        LinearLayout header = new LinearLayout(context);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(ZaloUi.px(context, 14), 0, ZaloUi.px(context, 14), 0);
        GradientDrawable headerBackground = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, new int[] { 0, 0 });
        float corner = ZaloUi.px(context, 10);
        headerBackground.setCornerRadii(new float[] { corner, corner, corner, corner, 0, 0, 0, 0 });
        header.setBackground(headerBackground);
        TextView headerTitle = ZaloUi.text(context, "Zalo", darkMode);
        headerTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        headerTitle.setTypeface(Typeface.create(headerTitle.getTypeface(), Typeface.BOLD));
        TextView headerSubtitle = ZaloUi.text(context, vietnamese ? "Tin nhắn" : "Messages", darkMode);
        headerSubtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        header.addView(headerTitle, matchWrap());
        header.addView(headerSubtitle, matchWrap());
        preview.addView(header, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ZaloUi.px(context, 56)));
        LinearLayout body = new LinearLayout(context);
        body.setGravity(Gravity.CENTER);
        body.setPadding(0, ZaloUi.px(context, 12), 0, ZaloUi.px(context, 12));
        TextView primary = ZaloUi.text(context, vietnamese ? "Nút chính" : "Primary button", darkMode);
        primary.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        primary.setGravity(Gravity.CENTER);
        primary.setPadding(ZaloUi.px(context, 20), ZaloUi.px(context, 8), ZaloUi.px(context, 20), ZaloUi.px(context, 8));
        GradientDrawable primaryBackground = new GradientDrawable();
        primaryBackground.setCornerRadius(ZaloUi.px(context, 18));
        primary.setBackground(primaryBackground);
        body.addView(primary);
        preview.addView(body, matchWrap());
        LinearLayout.LayoutParams previewParams = matchWrap();
        previewParams.topMargin = ZaloUi.px(context, 12);
        box.addView(preview, previewParams);

        SaturationValueView square = new SaturationValueView(context);
        LinearLayout.LayoutParams squareParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ZaloUi.px(context, 160));
        squareParams.topMargin = ZaloUi.px(context, 14);
        box.addView(square, squareParams);
        HueView hue = new HueView(context);
        LinearLayout.LayoutParams hueParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ZaloUi.px(context, 28));
        hueParams.topMargin = ZaloUi.px(context, 12);
        box.addView(hue, hueParams);

        LinearLayout hexRow = new LinearLayout(context);
        hexRow.setGravity(Gravity.CENTER_VERTICAL);
        View current = new View(context);
        GradientDrawable currentSwatch = swatch(context, initial, darkMode);
        current.setBackground(currentSwatch);
        hexRow.addView(current, new LinearLayout.LayoutParams(ZaloUi.px(context, 28), ZaloUi.px(context, 28)));
        EditText hexField = new EditText(context);
        hexField.setSingleLine(true);
        hexField.setTypeface(Typeface.MONOSPACE);
        hexField.setTextColor(ZaloUi.primaryText(context, darkMode));
        hexField.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
            | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);
        hexField.setFilters(new InputFilter[] { new InputFilter.LengthFilter(7) });
        LinearLayout.LayoutParams hexParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        hexParams.leftMargin = ZaloUi.px(context, 12);
        hexRow.addView(hexField, hexParams);
        LinearLayout.LayoutParams hexRowParams = matchWrap();
        hexRowParams.topMargin = ZaloUi.px(context, 8);
        box.addView(hexRow, hexRowParams);

        LinearLayout actions = new LinearLayout(context);
        actions.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        TextView cancel = ZaloUi.button(context, vietnamese ? "Hủy" : "Cancel", false, darkMode);
        TextView save = ZaloUi.button(context, vietnamese ? "Lưu" : "Save", true, darkMode);
        if (headerEnd) {
            TextView auto = ZaloUi.button(context, vietnamese ? "Tự động" : "Auto", false, darkMode);
            actions.addView(auto);
            actions.addView(new View(context), new LinearLayout.LayoutParams(0, 0, 1));
            auto.setOnClickListener(view -> {
                ZaxorPrefs.of(context).edit().putBoolean(ZaxorPrefs.ACCENT_HEADER_END_CUSTOM, false).apply();
                AccentColor.changed(context);
                dialog.dismiss();
                if (onSaved != null) onSaved.run();
            });
        }
        actions.addView(cancel);
        LinearLayout.LayoutParams saveParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        saveParams.leftMargin = ZaloUi.px(context, 8);
        actions.addView(save, saveParams);
        LinearLayout.LayoutParams actionsParams = matchWrap();
        actionsParams.topMargin = ZaloUi.px(context, 16);
        box.addView(actions, actionsParams);

        boolean[] typing = { false };
        Runnable refresh = () -> {
            int color = Color.HSVToColor(hsv);
            int accent;
            int end;
            if (headerEnd) {
                accent = saved == null ? AccentPalette.ZALO_BLUE : saved.accent;
                end = color;
            } else {
                accent = color;
                end = saved != null && saved.customEnd ? saved.end : AccentPalette.autoHeaderEnd(color);
            }
            headerBackground.setColors(new int[] { accent, end });
            int onHeader = AccentPalette.onGradient(accent, end);
            headerTitle.setTextColor(onHeader);
            headerSubtitle.setTextColor(AccentPalette.withAlpha(onHeader, 0xB3));
            primaryBackground.setColor(accent);
            primary.setTextColor(AccentPalette.onColor(accent));
            currentSwatch.setColor(color);
            square.set(hsv);
            hue.set(hsv[0]);
            if (!typing[0]) {
                typing[0] = true;
                hexField.setText(hex(color));
                hexField.setSelection(hexField.getText().length());
                typing[0] = false;
            }
        };
        square.listener = (saturation, value) -> {
            hsv[1] = saturation;
            hsv[2] = value;
            refresh.run();
        };
        hue.listener = degrees -> {
            hsv[0] = degrees;
            refresh.run();
        };
        hexField.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence text, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence text, int start, int before, int count) { }
            @Override public void afterTextChanged(Editable text) {
                if (typing[0]) return;
                String value = text.toString().trim();
                if (!value.startsWith("#")) value = "#" + value;
                if (!value.matches("#[0-9a-fA-F]{6}")) return;
                Color.colorToHSV(Color.parseColor(value), hsv);
                typing[0] = true;
                refresh.run();
                typing[0] = false;
            }
        });
        cancel.setOnClickListener(view -> dialog.dismiss());
        save.setOnClickListener(view -> {
            int color = 0xFF000000 | Color.HSVToColor(hsv);
            SharedPreferences.Editor editor = ZaxorPrefs.of(context).edit();
            if (headerEnd) editor.putInt(ZaxorPrefs.ACCENT_HEADER_END, color).putBoolean(ZaxorPrefs.ACCENT_HEADER_END_CUSTOM, true);
            else editor.putInt(ZaxorPrefs.ACCENT_COLOR, color);
            editor.apply();
            AccentColor.changed(context);
            dialog.dismiss();
            if (onSaved != null) onSaved.run();
        });
        refresh.run();

        ScrollView scroll = new ScrollView(context);
        scroll.setBackground(background);
        scroll.addView(box);
        dialog.setContentView(scroll);
        Window window = dialog.getWindow();
        window.setBackgroundDrawable(new ColorDrawable(0x00000000));
        dialog.show();
        int width = Math.min(context.getResources().getDisplayMetrics().widthPixels - ZaloUi.px(context, 32),
            ZaloUi.px(context, 360));
        window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private static LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    // ==================== picker views ====================

    private interface SaturationValueListener {
        void changed(float saturation, float value);
    }

    private interface HueListener {
        void changed(float hue);
    }

    /** Saturation left to right, value top to bottom, for the current hue. */
    private static final class SaturationValueView extends View {
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF bounds = new RectF();
        private final float radius;
        private float hue;
        private float saturation;
        private float value;
        private int shaderWidth;
        private int shaderHeight;
        private float shaderHue = -1;
        SaturationValueListener listener;

        SaturationValueView(Context context) {
            super(context);
            radius = ZaloUi.px(context, 8);
            ring.setStyle(Paint.Style.STROKE);
            ring.setStrokeWidth(ZaloUi.px(context, 2));
        }

        void set(float[] hsv) {
            hue = hsv[0];
            saturation = hsv[1];
            value = hsv[2];
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int width = getWidth();
            int height = getHeight();
            if (width == 0 || height == 0) return;
            if (width != shaderWidth || height != shaderHeight || hue != shaderHue) {
                Shader values = new LinearGradient(0, 0, 0, height, 0xFFFFFFFF, 0xFF000000, Shader.TileMode.CLAMP);
                Shader saturations = new LinearGradient(0, 0, width, 0, 0xFFFFFFFF,
                    Color.HSVToColor(new float[] { hue, 1, 1 }), Shader.TileMode.CLAMP);
                fill.setShader(new ComposeShader(values, saturations, PorterDuff.Mode.MULTIPLY));
                shaderWidth = width;
                shaderHeight = height;
                shaderHue = hue;
            }
            bounds.set(0, 0, width, height);
            float corner = radius;
            canvas.drawRoundRect(bounds, corner, corner, fill);
            float x = saturation * width;
            float y = (1 - value) * height;
            ring.setColor(value > 0.6f && saturation < 0.4f ? 0xFF000000 : 0xFFFFFFFF);
            canvas.drawCircle(x, y, radius, ring);
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            int action = event.getActionMasked();
            if (action != MotionEvent.ACTION_DOWN && action != MotionEvent.ACTION_MOVE && action != MotionEvent.ACTION_UP) {
                return super.onTouchEvent(event);
            }
            if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(action != MotionEvent.ACTION_UP);
            float newSaturation = Math.max(0, Math.min(1, event.getX() / Math.max(1, getWidth())));
            float newValue = 1 - Math.max(0, Math.min(1, event.getY() / Math.max(1, getHeight())));
            if (listener != null) listener.changed(newSaturation, newValue);
            return true;
        }
    }

    /** Rainbow hue bar with a vertical marker. */
    private static final class HueView extends View {
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint marker = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF bounds = new RectF();
        private int shaderWidth;
        private float hue;
        HueListener listener;

        HueView(Context context) {
            super(context);
            marker.setStyle(Paint.Style.STROKE);
            marker.setStrokeWidth(ZaloUi.px(context, 3));
            marker.setColor(0xFFFFFFFF);
            marker.setShadowLayer(ZaloUi.px(context, 2), 0, 0, 0x80000000);
        }

        void set(float value) {
            hue = value;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int width = getWidth();
            int height = getHeight();
            if (width == 0 || height == 0) return;
            if (width != shaderWidth) {
                int[] colors = new int[7];
                for (int index = 0; index < colors.length; index++) {
                    colors[index] = Color.HSVToColor(new float[] { index * 60f % 360f, 1, 1 });
                }
                colors[6] = 0xFFFF0000;
                fill.setShader(new LinearGradient(0, 0, width, 0, colors, null, Shader.TileMode.CLAMP));
                shaderWidth = width;
            }
            float corner = height / 2f;
            bounds.set(0, 0, width, height);
            canvas.drawRoundRect(bounds, corner, corner, fill);
            float x = Math.max(corner / 2, Math.min(width - corner / 2, hue / 360f * width));
            bounds.set(x - ZaloUi.px(getContext(), 4), 1, x + ZaloUi.px(getContext(), 4), height - 1);
            canvas.drawRoundRect(bounds, ZaloUi.px(getContext(), 3), ZaloUi.px(getContext(), 3), marker);
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            int action = event.getActionMasked();
            if (action != MotionEvent.ACTION_DOWN && action != MotionEvent.ACTION_MOVE && action != MotionEvent.ACTION_UP) {
                return super.onTouchEvent(event);
            }
            if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(action != MotionEvent.ACTION_UP);
            float value = Math.max(0, Math.min(1, event.getX() / Math.max(1, getWidth()))) * 360f;
            if (listener != null) listener.changed(value >= 360f ? 359.9f : value);
            return true;
        }
    }
}
