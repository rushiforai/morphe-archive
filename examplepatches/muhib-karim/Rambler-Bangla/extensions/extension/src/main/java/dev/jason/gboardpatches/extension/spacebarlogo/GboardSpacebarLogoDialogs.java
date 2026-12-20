package dev.jason.gboardpatches.extension.spacebarlogo;

import android.app.AlertDialog;
import android.content.Context;
import android.content.res.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.*;
import android.text.*;
import android.util.*;
import android.view.*;
import android.widget.*;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.*;
import java.util.Locale;

final class GboardSpacebarLogoDialogs {
    private static final String TAG = "GboardPatches";
    interface SelectionConsumer { void accept(String value); }
    private static final int ICON_TILE_HEIGHT_DP = 120, COLOR_TILE_HEIGHT_DP = 136;
    private static final int[] DARK_PALETTE = {0xFFF3F5F8, 0xFFAAB3C0, 0xFF121821, 0xFF161B22, 0x1FFFFFFF, 0xFF172554, 0xFF8AB4F8, 0x1F8AB4F8},
            LIGHT_PALETTE = {0xFF101828, 0xFF5F6B7A, 0xFFEEF3FB, Color.WHITE, 0x140F172A, 0xFFE8F0FE, 0xFF1A73E8, 0x141A73E8};

    private GboardSpacebarLogoDialogs() {}

    static GboardPatchesSettingsContract.ManagedDialogAction iconDialog(
            Context ctx, String title, String[] labels, String[] values, Drawable[] previews,
            String currentValue, SelectionConsumer consumer) {
        return gridDialog(ctx, title, 2, ICON_TILE_HEIGHT_DP, values.length, (i, dialogRef) -> {
            String value = values[i];
            boolean preserve = GboardSpacebarLogoContract.ICON_GOOGLE_G_COLOR.equals(value)
                    || GboardSpacebarLogoContract.ICON_CUSTOM_IMAGE.equals(value);
            LinearLayout tile = baseTile(ctx, value.equals(currentValue), ICON_TILE_HEIGHT_DP, Gravity.CENTER);
            tile.setContentDescription(labels[i]);
            ImageView image = new ImageView(ctx); image.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            image.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            try { if (previews[i] != null) { Drawable d = previews[i].mutate(); if (!preserve) d.setTint(palette(ctx)[0]); image.setImageDrawable(d); } }
            catch (Throwable ignored) {}
            tile.addView(image, new LinearLayout.LayoutParams(dp(ctx, 52), dp(ctx, 52)));
            tile.addView(label(ctx, labels[i], Gravity.CENTER, 13, palette(ctx)[0]), topMarginParams(ctx, 8));
            tile.setOnClickListener(v -> runSafely("handle icon selection", () -> {
                if (dialogRef[0] != null) dialogRef[0].dismiss();
                new Handler(Looper.getMainLooper()).post(() -> runSafely("apply icon selection", () -> consumer.accept(value)));
            }));
            return tile;
        });
    }

    static GboardPatchesSettingsContract.ManagedDialogAction paletteDialog(
            Context ctx, String title, String[] labels, String[] summaries, String[] values,
            String currentSelection, String customValue, Runnable customAction, SelectionConsumer consumer) {
        return gridDialog(ctx, title, 3, COLOR_TILE_HEIGHT_DP, values.length, (i, dialogRef) -> {
            String value = values[i], summary = summaries[i];
            boolean custom = customValue.equals(value), selected = value.equals(currentSelection);
            LinearLayout tile = baseTile(ctx, selected, COLOR_TILE_HEIGHT_DP, Gravity.CENTER_HORIZONTAL);
            tile.setContentDescription(labels[i] + (summary == null || summary.isEmpty() ? "" : ", " + summary));
            int[] pal = palette(ctx);
            TextView swatch = label(ctx, null, Gravity.CENTER, 18, pal[0]);
            String swatchColor = null;
            if (custom && (summary == null || summary.isEmpty())) swatch.setText("+");
            else if (GboardSpacebarLogoSettings.COLOR_VALUE_AUTO.equals(value)) swatch.setText("A");
            else swatchColor = custom ? summary : value;
            swatch.setBackground(gd(GradientDrawable.OVAL, swatchColor == null ? pal[2] : parseColor(swatchColor), 0,
                    dp(ctx, selected ? 3 : 1), selected ? pal[6] : pal[4]));
            tile.addView(swatch, new LinearLayout.LayoutParams(dp(ctx, 52), dp(ctx, 52)));
            tile.addView(label(ctx, labels[i], Gravity.CENTER, 13, pal[0]), topMarginParams(ctx, 8));
            TextView sub = label(ctx, summary == null ? "" : summary, Gravity.CENTER, 11, pal[1]);
            sub.setMinLines(2); sub.setMaxLines(2); tile.addView(sub);
            tile.setOnClickListener(v -> runSafely("handle color selection", () -> {
                if (dialogRef[0] != null) dialogRef[0].dismiss();
                if (custom) new Handler(Looper.getMainLooper()).post(() -> runSafely("open custom color picker", customAction));
                else consumer.accept(value);
            }));
            return tile;
        });
    }

    private interface TileFactory { View create(int index, AlertDialog[] dialogRef); }

    private static GboardPatchesSettingsContract.ManagedDialogAction gridDialog(
            Context ctx, String title, int columns, int tileHeightDp, int count, TileFactory factory) {
        return onDismiss -> {
            GridLayout grid = new GridLayout(ctx); grid.setColumnCount(columns);
            grid.setPadding(dp(ctx, 12), dp(ctx, 8), dp(ctx, 12), dp(ctx, 8));
            AlertDialog[] holder = new AlertDialog[1]; int m = dp(ctx, 4);
            for (int i = 0; i < count; i++) {
                GridLayout.LayoutParams p = new GridLayout.LayoutParams(); p.width = 0; p.height = dp(ctx, tileHeightDp);
                p.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1, 1f); p.setMargins(m, m, m, m);
                grid.addView(factory.create(i, holder), p);
            }
            ScrollView scroll = new ScrollView(ctx); scroll.addView(grid);
            AlertDialog dialog = new AlertDialog.Builder(ctx).setTitle(title).setView(scroll)
                    .setNegativeButton(GboardSettingsText.get(ctx, R.string.gboard_patches_dialog_cancel), null).create();
            holder[0] = dialog; bindDismiss(dialog, onDismiss); dialog.show(); return true;
        };
    }

    static GboardPatchesSettingsContract.ManagedDialogAction colorPickerDialog(
            Context ctx, String title, String opacityLabel, String codeLabel,
            String codeHint, String invalidMessage, String initialValue, SelectionConsumer consumer) {
        return onDismiss -> {
            int initColor = parseColor(initialValue); int[] alpha = {Color.alpha(initColor)}; boolean[] syncing = {false};
            LinearLayout content = new LinearLayout(ctx); content.setOrientation(LinearLayout.VERTICAL);
            content.setPadding(dp(ctx, 24), dp(ctx, 8), dp(ctx, 24), 0);
            GboardSpacebarLogoColorPickerView picker = new GboardSpacebarLogoColorPickerView(ctx); picker.setColor(initColor);
            content.addView(picker, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(ctx, 248)));
            content.addView(label(ctx, opacityLabel, Gravity.START, 13, palette(ctx)[0]), topMarginParams(ctx, 14));
            SeekBar alphaBar = new SeekBar(ctx); alphaBar.setMax(255); alphaBar.setProgress(alpha[0]); alphaBar.setMinimumHeight(dp(ctx, 48));
            content.addView(alphaBar);
            content.addView(label(ctx, codeLabel, Gravity.START, 13, palette(ctx)[0]));
            EditText input = new EditText(ctx); input.setSingleLine(true);
            input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);
            input.setHint(codeHint); input.setFilters(new InputFilter[] {new InputFilter.LengthFilter(9)});
            input.setText(formatColor(initColor)); input.setSelectAllOnFocus(true); input.setMinimumHeight(dp(ctx, 48));
            content.addView(input);

            Runnable syncInput = () -> runSafely("synchronize custom color input", () -> {
                if (syncing[0]) return; syncing[0] = true;
                try {
                    int rgb = picker.getColor();
                    input.setText(formatColor(Color.argb(alpha[0], Color.red(rgb), Color.green(rgb), Color.blue(rgb))));
                    input.setSelection(input.length());
                } finally { syncing[0] = false; }
            });
            picker.setListener(ignored -> syncInput.run());
            alphaBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override public void onProgressChanged(SeekBar sb, int p, boolean u) { alpha[0] = p; syncInput.run(); }
                @Override public void onStartTrackingTouch(SeekBar sb) {} @Override public void onStopTrackingTouch(SeekBar sb) {}
            });
            input.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
                @Override public void onTextChanged(CharSequence s, int a, int b, int c) {
                    runSafely("apply typed custom color", () -> {
                        if (syncing[0]) return; Integer parsed = tryParseColor(s == null ? null : s.toString());
                        if (parsed == null) return; syncing[0] = true;
                        try { alpha[0] = Color.alpha(parsed); alphaBar.setProgress(alpha[0]); picker.setColor(parsed); }
                        finally { syncing[0] = false; }
                    });
                }
                @Override public void afterTextChanged(Editable s) {}
            });
            AlertDialog dialog = new AlertDialog.Builder(ctx).setTitle(title).setView(content)
                    .setPositiveButton(GboardSettingsText.get(ctx, R.string.gboard_patches_dialog_save), null)
                    .setNegativeButton(GboardSettingsText.get(ctx, R.string.gboard_patches_dialog_cancel), null).create();
            dialog.setOnShowListener(ignored -> runSafely("initialize custom color dialog", () ->
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view ->
                            runSafely("save custom color", () -> {
                                String norm = GboardSpacebarLogoSettings.tryNormalizeColorHex(input.getText().toString());
                                if (norm == null) { input.setError(invalidMessage); return; }
                                consumer.accept(norm); dialog.dismiss();
                            }))));
            bindDismiss(dialog, onDismiss); dialog.show(); return true;
        };
    }

    private static LinearLayout baseTile(Context ctx, boolean selected, int heightDp, int gravity) {
        LinearLayout tile = new LinearLayout(ctx); tile.setOrientation(LinearLayout.VERTICAL); tile.setGravity(gravity);
        tile.setPadding(dp(ctx, 8), dp(ctx, 10), dp(ctx, 8), dp(ctx, 10)); tile.setMinimumHeight(dp(ctx, heightDp));
        tile.setClickable(true); tile.setFocusable(true); tile.setSelected(selected);
        int[] pal = palette(ctx); int r = dp(ctx, 16);
        tile.setBackground(new RippleDrawable(ColorStateList.valueOf(pal[7]),
                gd(GradientDrawable.RECTANGLE, selected ? pal[5] : pal[3], r, dp(ctx, selected ? 2 : 1), selected ? pal[6] : pal[4]),
                gd(GradientDrawable.RECTANGLE, Color.WHITE, r, 0, 0)));
        return tile;
    }

    private static GradientDrawable gd(int shape, int color, int radius, int strokeW, int strokeColor) {
        GradientDrawable d = new GradientDrawable(); d.setShape(shape); d.setColor(color);
        if (radius > 0) d.setCornerRadius(radius);
        if (strokeW > 0) d.setStroke(strokeW, strokeColor);
        return d;
    }
    private static LinearLayout.LayoutParams topMarginParams(Context ctx, int topDp) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        p.topMargin = dp(ctx, topDp); return p;
    }
    private static TextView label(Context ctx, String text, int gravity, int sp, int color) {
        TextView v = new TextView(ctx); if (text != null) v.setText(text);
        v.setGravity(gravity); v.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp); v.setTextColor(color); return v;
    }
    private static void bindDismiss(AlertDialog d, Runnable cb) { d.setOnDismissListener(ignored -> runSafely("dismiss spacebar logo dialog", cb)); }
    private static void runSafely(String op, Runnable a) {
        if (a == null) return; try { a.run(); } catch (Throwable t) { try { Log.w(TAG, "Failed to " + op, t); } catch (Throwable ignored) {} }
    }
    private static int parseColor(String v) { Integer p = tryParseColor(v); return p == null ? Color.parseColor("#4285F4") : p; }
    private static Integer tryParseColor(String v) {
        String n = GboardSpacebarLogoSettings.tryNormalizeColorHex(v); if (n == null) return null;
        try { return Color.parseColor(n); } catch (Throwable ignored) { return null; }
    }
    private static String formatColor(int c) {
        return Color.alpha(c) == 255 ? String.format(Locale.ROOT, "#%02X%02X%02X", Color.red(c), Color.green(c), Color.blue(c))
                : String.format(Locale.ROOT, "#%08X", c);
    }
    private static int dp(Context ctx, int v) { return Math.round(v * ctx.getResources().getDisplayMetrics().density); }
    private static int[] palette(Context ctx) {
        return (ctx.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
                ? DARK_PALETTE : LIGHT_PALETTE;
    }
}
