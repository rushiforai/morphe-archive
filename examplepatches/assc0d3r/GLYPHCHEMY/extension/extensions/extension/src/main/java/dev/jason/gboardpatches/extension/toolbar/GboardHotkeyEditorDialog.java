package dev.jason.gboardpatches.extension.toolbar;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.util.Log;
import android.util.TypedValue;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;

/**
 * The composite hotkey editor: the slot's text field above the bundled icon grid, with Save as the
 * only writer. Tap-outside, Back and Cancel discard both halves.
 */
final class GboardHotkeyEditorDialog {
    private static final String TAG = "GboardPatches";
    private static final int COLUMNS = 4;
    private static final int CELL_DP = 48;
    private static final int TILE_PADDING_DP = 8;
    private static final float SELECTED_ALPHA = 0.35f;

    private GboardHotkeyEditorDialog() {
    }

    static void show(GboardPatchesSettingsContract.FeatureHost host, int slot, String title,
            String hint, String iconLabel, String saveLabel, String cancelLabel,
            Runnable onSaved) {
        if (host == null || host.getContext() == null) {
            return;
        }
        Context context = host.getContext();
        GboardPatchesSettingsContract.showManagedDialog(host, onDismiss -> {
            try {
                return showDialog(context, slot, title, hint, iconLabel, saveLabel, cancelLabel,
                        onSaved, onDismiss);
            } catch (Throwable throwable) {
                Log.w(TAG, "Failed to open hotkey editor", throwable);
                onDismiss.run();
                return false;
            }
        });
    }

    private static boolean showDialog(Context context, int slot, String title, String hint,
            String iconLabel, String saveLabel, String cancelLabel, Runnable onSaved,
            Runnable onDismiss) {
        LinearLayout column = new LinearLayout(context);
        column.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(context, 16);
        column.setPadding(pad, dp(context, 8), pad, 0);

        EditText field = new EditText(context);
        field.setSingleLine(true);
        field.setHint(hint);
        field.setText(Hotkeys.textOf(context, slot));
        field.setSelection(field.length());
        column.addView(field, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView heading = new TextView(context);
        heading.setText(iconLabel);
        heading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        LinearLayout.LayoutParams headingParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        headingParams.topMargin = dp(context, 14);
        column.addView(heading, headingParams);

        String seed = Hotkeys.currentIconToken(context, slot);
        final String[] pending = {seed};
        List<ImageView> tiles = new ArrayList<>();
        List<String> names = new ArrayList<>();
        GridLayout grid = new GridLayout(context);
        grid.setColumnCount(COLUMNS);
        for (String name : Hotkeys.choices()) {
            Drawable glyph = Hotkeys.drawableOf(context, name);
            if (glyph == null) {
                continue;
            }
            boolean selected = name.equals(seed);
            ImageView tile = new ImageView(context);
            tile.setImageDrawable(glyph);
            tile.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            tile.setContentDescription(name);
            tile.setPadding(dp(context, TILE_PADDING_DP), dp(context, TILE_PADDING_DP),
                    dp(context, TILE_PADDING_DP), dp(context, TILE_PADDING_DP));
            tile.setBackground(tileBackground(selected));
            tile.setAlpha(selected ? SELECTED_ALPHA : 1f);
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.height = dp(context, CELL_DP);
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1, 1f);
            params.setMargins(dp(context, 4), dp(context, 4), dp(context, 4), dp(context, 4));
            grid.addView(tile, params);
            tiles.add(tile);
            names.add(name);
        }
        ScrollView scroll = new ScrollView(context);
        scroll.addView(grid);
        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        scrollParams.topMargin = dp(context, 4);
        column.addView(scroll, scrollParams);

        final AlertDialog dialog = new AlertDialog.Builder(context)
                .setTitle(title)
                .setView(column)
                .setNegativeButton(cancelLabel, null)
                .setPositiveButton(saveLabel, null)
                .create();
        dialog.setOnShowListener(ignored -> {
            for (int index = 0; index < tiles.size(); index++) {
                final int selectedIndex = index;
                tiles.get(index).setOnClickListener(view -> {
                    pending[0] = names.get(selectedIndex);
                    for (int other = 0; other < tiles.size(); other++) {
                        boolean isSelected = other == selectedIndex;
                        tiles.get(other).setAlpha(isSelected ? SELECTED_ALPHA : 1f);
                        tiles.get(other).setBackground(tileBackground(isSelected));
                    }
                });
            }
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
                try {
                    Hotkeys.setText(context, slot, field.getText().toString());
                    if (!pending[0].equals(seed)) {
                        Hotkeys.setIconToken(context, slot, pending[0]);
                    }
                } catch (Throwable throwable) {
                    Log.w(TAG, "Failed to save hotkey", throwable);
                }
                dialog.dismiss();
                if (onSaved != null) {
                    onSaved.run();
                }
            });
        });
        dialog.setOnDismissListener(ignored -> onDismiss.run());
        dialog.show();
        return true;
    }

    private static Drawable tileBackground(boolean selected) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setCornerRadius(12f);
        drawable.setColor(selected ? Color.argb(0x26, 0x1A, 0x73, 0xE8) : Color.TRANSPARENT);
        drawable.setStroke(selected ? 3 : 1,
                selected ? Color.parseColor("#FF1A73E8") : Color.argb(0x33, 0x00, 0x00, 0x00));
        return drawable;
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}