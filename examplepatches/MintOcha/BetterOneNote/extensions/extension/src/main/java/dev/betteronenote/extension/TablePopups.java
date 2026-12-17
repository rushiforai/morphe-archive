package dev.betteronenote.extension;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.res.Configuration;
import java.lang.reflect.Method;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

public final class TablePopups {
    private static final int MAX_ROWS = 6;
    private static final int MAX_COLS = 8;

    // Official OneNote table shading palette (ARGB)
    private static final int[] SHADING_COLORS = {
        0xFFC00000, // Dark Red
        0xFFFF0000, // Red
        0xFFFFC000, // Gold
        0xFFFFFF00, // Yellow
        0xFF92D050, // Lime
        0xFF00B050, // Dark Green
        0xFF00B0F0, // Turquoise
        0xFF0070C0, // Navy Blue
        0xFF002060, // Dark Blue
        0xFF7030A0, // Dark Purple
        0xFFFFFFFF, // White
        0xFFD9D9D9, // Light Gray
        0xFF808080, // Gray
        0xFF333333, // Charcoal
        0xFFFCE4D6, // Soft Peach
        0xFFD9E1F2, // Soft Blue
        0xFFE2EFDA, // Soft Green
        0xFFFFF2CC, // Soft Yellow
        0xFFEDEDED, // Soft Gray
        0xFFEADCF8, // Soft Purple
    };

    private TablePopups() {}

    public interface OnTableInserted {
        void onInserted();
    }

    public static PopupWindow showInsertTablePicker(
        Activity activity,
        View anchor,
        boolean showAbove,
        OnTableInserted onInserted,
        Runnable onOpenTableTab
    ) {
        boolean dark = isDark(activity);
        int bg = dark ? 0xF5242428 : 0xF7FFFFFF;
        int border = dark ? 0x33FFFFFF : 0x22000000;
        int fg = dark ? 0xFFF3F3F7 : 0xFF1B1B1F;
        int sub = dark ? 0xFFA8A8B3 : 0xFF5F5F6B;
        int accent = 0xFF7719AA;
        int cellIdle = dark ? 0xFF34343B : 0xFFF0F0F5;
        int cellBorder = dark ? 0xFF4A4A54 : 0xFFD0D0DA;
        int cellActive = dark ? 0xFF9B4DCA : 0xFF7719AA;

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(activity, 14), dp(activity, 12), dp(activity, 14), dp(activity, 12));
        root.setBackground(new LiquidGlassDrawable(activity, dark, LiquidGlassDrawable.Variant.POPUP, 16f));
        root.setElevation(dp(activity, 14));

        // Header row: title + live size badge
        LinearLayout headerRow = new LinearLayout(activity);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = new TextView(activity);
        title.setText("Insert Table");
        title.setTextColor(fg);
        title.setTextSize(14f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        headerRow.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        final TextView sizeLabel = new TextView(activity);
        sizeLabel.setText("3 × 3");
        sizeLabel.setTextColor(dark ? 0xFFC896FF : accent);
        sizeLabel.setTextSize(13f);
        sizeLabel.setTypeface(Typeface.DEFAULT_BOLD);
        headerRow.addView(sizeLabel);
        root.addView(headerRow, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, dp(activity, 8)));

        final int[] selected = {3, 3}; // [rows, cols]
        final View[][] cells = new View[MAX_ROWS][MAX_COLS];
        final Switch headerSwitch = new Switch(activity);
        headerSwitch.setChecked(false);

        final Runnable refreshGrid = () -> {
            sizeLabel.setText(selected[0] + " × " + selected[1]);
            for (int r = 0; r < MAX_ROWS; r++) {
                for (int c = 0; c < MAX_COLS; c++) {
                    boolean active = r < selected[0] && c < selected[1];
                    cells[r][c].setBackground(roundedBox(
                        active ? cellActive : cellIdle,
                        active ? cellActive : cellBorder,
                        dp(activity, 4),
                        dp(activity, 1)
                    ));
                }
            }
        };

        final PopupWindow popup = new PopupWindow(root, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, true);
        popup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        popup.setOutsideTouchable(true);
        popup.setElevation(dp(activity, 12));

        // Interactive 6x8 grid
        GridLayout grid = new GridLayout(activity);
        grid.setRowCount(MAX_ROWS);
        grid.setColumnCount(MAX_COLS);
        int cellSize = dp(activity, 26);
        int cellGap = dp(activity, 3);
        for (int r = 0; r < MAX_ROWS; r++) {
            for (int c = 0; c < MAX_COLS; c++) {
                final int row = r + 1;
                final int col = c + 1;
                View cell = new View(activity);
                GridLayout.LayoutParams glp = new GridLayout.LayoutParams();
                glp.width = cellSize;
                glp.height = cellSize;
                glp.setMargins(cellGap, cellGap, cellGap, cellGap);
                cell.setLayoutParams(glp);
                cell.setOnClickListener(v -> {
                    selected[0] = row;
                    selected[1] = col;
                    refreshGrid.run();
                });
                cells[r][c] = cell;
                grid.addView(cell);
            }
        }
        // Support drag-to-select across the grid
        grid.setOnTouchListener((v, ev) -> {
            int action = ev.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_MOVE) {
                int step = cellSize + cellGap * 2;
                int c = Math.max(1, Math.min(MAX_COLS, (int) (ev.getX() / step) + 1));
                int r = Math.max(1, Math.min(MAX_ROWS, (int) (ev.getY() / step) + 1));
                if (r != selected[0] || c != selected[1]) {
                    selected[0] = r;
                    selected[1] = c;
                    refreshGrid.run();
                }
                return true;
            }
            return false;
        });
        refreshGrid.run();
        root.addView(grid, lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, dp(activity, 10)));

        // Quick preset chips: 2x2, 3x3, 4x4
        LinearLayout presetRow = new LinearLayout(activity);
        presetRow.setOrientation(LinearLayout.HORIZONTAL);
        presetRow.setGravity(Gravity.CENTER_VERTICAL);
        int[][] presets = {{2, 2}, {3, 3}, {4, 4}};
        for (int i = 0; i < presets.length; i++) {
            final int[] p = presets[i];
            Button chip = chipButton(activity, p[0] + "×" + p[1], fg, cellIdle, cellBorder);
            chip.setOnClickListener(v -> {
                selected[0] = p[0];
                selected[1] = p[1];
                refreshGrid.run();
            });
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, dp(activity, 32), 1f);
            if (i < presets.length - 1) clp.rightMargin = dp(activity, 6);
            presetRow.addView(chip, clp);
        }
        root.addView(presetRow, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, dp(activity, 10)));

        // Dedicated Header Row toggle so the switch is never squeezed
        LinearLayout headerToggleRow = new LinearLayout(activity);
        headerToggleRow.setOrientation(LinearLayout.HORIZONTAL);
        headerToggleRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView headerLbl = new TextView(activity);
        headerLbl.setText("Header row");
        headerLbl.setTextColor(fg);
        headerLbl.setTextSize(13f);
        headerToggleRow.addView(headerLbl, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        headerToggleRow.addView(headerSwitch, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(headerToggleRow, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, dp(activity, 2), 0, 0, dp(activity, 10)));

        // Action row: "Edit Table" + Primary "Insert R×C" button
        LinearLayout actions = new LinearLayout(activity);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);

        if (onOpenTableTab != null) {
            Button editBtn = chipButton(activity, "Table Tools", fg, cellIdle, cellBorder);
            editBtn.setOnClickListener(v -> {
                popup.dismiss();
                onOpenTableTab.run();
            });
            actions.addView(editBtn, lp(ViewGroup.LayoutParams.WRAP_CONTENT, dp(activity, 34), 0, 0, dp(activity, 8), 0));
        }

        Button insertBtn = chipButton(activity, "Insert Table", Color.WHITE, accent, accent);
        insertBtn.setTypeface(Typeface.DEFAULT_BOLD);
        insertBtn.setOnClickListener(v -> {
            popup.dismiss();
            boolean ok = BetterPageBridge.insertTable(selected[0], selected[1], headerSwitch.isChecked());
            if (ok) {
                if (onInserted != null) onInserted.onInserted();
            } else {
                Toast.makeText(activity, "Tap inside the page first to place the cursor", Toast.LENGTH_SHORT).show();
            }
        });
        actions.addView(insertBtn, lp(ViewGroup.LayoutParams.WRAP_CONTENT, dp(activity, 34), 0, 0, 0, 0));
        root.addView(actions);

        showAnchored(popup, root, anchor, showAbove);
        return popup;
    }

    public static PopupWindow showCellShadingPicker(Activity activity, View anchor, boolean showAbove) {
        boolean dark = isDark(activity);
        int bg = dark ? 0xF5242428 : 0xF7FFFFFF;
        int border = dark ? 0x33FFFFFF : 0x22000000;
        int fg = dark ? 0xFFF3F3F7 : 0xFF1B1B1F;
        int chipBg = dark ? 0xFF34343B : 0xFFF0F0F5;
        int chipBorder = dark ? 0xFF4A4A54 : 0xFFD0D0DA;
        int currentArgb = BetterPageBridge.getTableCellArgb();

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(activity, 14), dp(activity, 12), dp(activity, 14), dp(activity, 12));
        root.setBackground(new LiquidGlassDrawable(activity, dark, LiquidGlassDrawable.Variant.POPUP, 16f));
        root.setElevation(dp(activity, 14));

        TextView title = new TextView(activity);
        title.setText("Cell Shading");
        title.setTextColor(fg);
        title.setTextSize(14f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(title, lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, dp(activity, 10)));

        final PopupWindow popup = new PopupWindow(root, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, true);
        popup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        popup.setOutsideTouchable(true);
        popup.setElevation(dp(activity, 12));

        GridLayout grid = new GridLayout(activity);
        grid.setColumnCount(5);
        int swatchSize = dp(activity, 32);
        int gap = dp(activity, 5);
        for (int color : SHADING_COLORS) {
            View swatch = new View(activity);
            boolean selected = currentArgb != 0 && (currentArgb & 0x00FFFFFF) == (color & 0x00FFFFFF);
            int strokeColor = selected ? 0xFF7719AA : (dark ? 0x55FFFFFF : 0x33000000);
            int strokeWidth = dp(activity, selected ? 3 : 1);
            GradientDrawable gd = new GradientDrawable();
            gd.setShape(GradientDrawable.OVAL);
            gd.setColor(color);
            gd.setStroke(strokeWidth, strokeColor);
            swatch.setBackground(gd);

            GridLayout.LayoutParams glp = new GridLayout.LayoutParams();
            glp.width = swatchSize;
            glp.height = swatchSize;
            glp.setMargins(gap, gap, gap, gap);
            swatch.setLayoutParams(glp);
            swatch.setOnClickListener(v -> {
                popup.dismiss();
                BetterPageBridge.setTableCellShadingArgb(color);
            });
            grid.addView(swatch);
        }
        root.addView(grid, lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, dp(activity, 10)));

        Button clearBtn = chipButton(activity, "No Fill", fg, chipBg, chipBorder);
        clearBtn.setOnClickListener(v -> {
            popup.dismiss();
            BetterPageBridge.setTableCellShadingArgb(0);
        });
        root.addView(clearBtn, lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(activity, 34), 0, 0, 0, 0));

        showAnchored(popup, root, anchor, showAbove);
        return popup;
    }

    public static void confirmDeleteTable(Activity activity, Runnable onDeleted) {
        new AlertDialog.Builder(activity)
            .setTitle("Delete Table?")
            .setMessage("This removes the entire table and its contents.")
            .setPositiveButton("Delete", (d, w) -> {
                BetterPageBridge.deleteTable();
                if (onDeleted != null) onDeleted.run();
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    static void showAnchored(PopupWindow popup, View content, View anchor, boolean showAbove) {
        int fixedW = popup.getWidth();
        int fixedH = popup.getHeight();
        int wSpec = fixedW > 0
            ? View.MeasureSpec.makeMeasureSpec(fixedW, View.MeasureSpec.EXACTLY)
            : View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
        int hSpec = fixedH > 0
            ? View.MeasureSpec.makeMeasureSpec(fixedH, View.MeasureSpec.EXACTLY)
            : View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
        content.measure(wSpec, hSpec);
        int pw = fixedW > 0 ? fixedW : content.getMeasuredWidth();
        int ph = fixedH > 0 ? fixedH : content.getMeasuredHeight();

        // showAtLocation(anchor, Gravity.NO_GRAVITY, x, y) positions the sub-window relative to
        // anchor's parent window (same frame as AOSP PopupWindow.findDropDownPosition). Using
        // getLocationInWindow + rootView dimensions avoids double-counting the window's screen
        // offset in freeform / multi-window mode.
        int[] loc = new int[2];
        anchor.getLocationInWindow(loc);
        View rootView = anchor.getRootView();
        int winW = (rootView != null && rootView.getWidth() > 0)
            ? rootView.getWidth()
            : anchor.getResources().getDisplayMetrics().widthPixels;
        int margin = dp(anchor.getContext(), 8);
        int maxX = Math.max(margin, winW - pw - margin);
        int x = Math.max(margin, Math.min(loc[0] + (anchor.getWidth() - pw) / 2, maxX));
        int y = showAbove ? (loc[1] - ph - margin) : (loc[1] + anchor.getHeight() + margin);
        if (y < dp(anchor.getContext(), 24)) {
            y = loc[1] + anchor.getHeight() + margin;
        }
        popup.showAtLocation(anchor, Gravity.NO_GRAVITY, x, y);
    }

    static Button chipButton(Context ctx, String text, int textColor, int bgColor, int borderColor) {
        Button b = new Button(ctx);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextColor(textColor);
        b.setTextSize(12.5f);
        b.setMinWidth(0);
        b.setMinHeight(0);
        b.setMinimumWidth(0);
        b.setMinimumHeight(0);
        b.setStateListAnimator(null);
        b.setPadding(dp(ctx, 12), 0, dp(ctx, 12), 0);
        b.setBackground(roundedBox(bgColor, borderColor, dp(ctx, 10), dp(ctx, 1)));
        return b;
    }

    static GradientDrawable roundedBox(int fill, int stroke, int radiusPx, int strokePx) {
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.RECTANGLE);
        gd.setCornerRadius(radiusPx);
        gd.setColor(fill);
        if (strokePx > 0) gd.setStroke(strokePx, stroke);
        return gd;
    }

    static LinearLayout.LayoutParams lp(int w, int h, int l, int t, int r, int b) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(w, h);
        p.setMargins(l, t, r, b);
        return p;
    }

    private static volatile Method cachedOnmDarkModeMethod;
    private static volatile boolean onmDarkModeLookupDone = false;

    static boolean isDark(Context ctx) {
        try {
            if (!onmDarkModeLookupDone) {
                onmDarkModeLookupDone = true;
                ClassLoader cl = ctx != null ? ctx.getClassLoader() : TablePopups.class.getClassLoader();
                Class<?> cls = Class.forName("com.microsoft.office.onenote.ui.utils.ONMCommonUtils", false, cl);
                cachedOnmDarkModeMethod = cls.getMethod("isDarkModeEnabled");
            }
            if (cachedOnmDarkModeMethod != null) {
                Object res = cachedOnmDarkModeMethod.invoke(null);
                if (res instanceof Boolean) {
                    return (Boolean) res;
                }
            }
        } catch (Throwable ignored) {}
        return (ctx.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    static int dp(Context ctx, int value) {
        return Math.round(value * ctx.getResources().getDisplayMetrics().density);
    }
}
