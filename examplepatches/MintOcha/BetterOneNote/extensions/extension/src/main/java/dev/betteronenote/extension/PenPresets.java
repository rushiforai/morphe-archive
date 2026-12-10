package dev.betteronenote.extension;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;

/**
 * Persistent custom Pen & Highlighter tray + Liquid Glass Add/Edit popover.
 */
public final class PenPresets {
    private static final String PREFS_NAME = "better_onenote_prefs";
    private static final String KEY_PRESETS = "custom_pen_presets_v1";

    public static final int[] INK_PALETTE = {
        0xFF1A1A1E, // Obsidian Black
        0xFFF2F2F7, // Snow White
        0xFFE5484D, // Crimson Red
        0xFFFF7A2F, // Tangerine
        0xFFF5D033, // Sunburst Gold
        0xFF30A46C, // Emerald Green
        0xFF12A594, // Teal
        0xFF38BDF8, // Sky Cyan
        0xFF3B82F6, // Cobalt Blue
        0xFF6366F1, // Indigo
        0xFF9333EA, // Iris Purple
        0xFFEC4899, // Rose Pink
        0xFFA855F7, // Orchid
        0xFF84CC16, // Lime
        0xFF92400E, // Espresso Brown
        0xFF64748B, // Cool Slate
    };

    private static final String[] SIZE_LABELS = {"XS", "S", "M", "L", "XL"};

    public static final class Preset {
        public boolean isHighlighter;
        public int argbColor;
        public int sizeIdx; // 0..4

        public Preset(boolean isHighlighter, int argbColor, int sizeIdx) {
            this.isHighlighter = isHighlighter;
            this.argbColor = argbColor;
            this.sizeIdx = Math.max(0, Math.min(4, sizeIdx));
        }
    }

    private PenPresets() {}

    public static List<Preset> load(Context ctx) {
        List<Preset> list = new ArrayList<>();
        SharedPreferences p = prefs(ctx);
        String raw = p != null ? p.getString(KEY_PRESETS, null) : null;
        if (raw != null && !raw.isEmpty()) {
            for (String token : raw.split(";")) {
                String[] parts = token.split(",");
                if (parts.length == 3) {
                    try {
                        boolean hl = "H".equals(parts[0]);
                        int color = (int) Long.parseLong(parts[1], 16);
                        int size = Integer.parseInt(parts[2]);
                        list.add(new Preset(hl, color, size));
                    } catch (Throwable ignored) {}
                }
            }
        }
        if (list.isEmpty()) {
            // Sensible defaults matching iPadOS OneNote
            boolean dark = TablePopups.isDark(ctx);
            list.add(new Preset(false, dark ? 0xFFF2F2F7 : 0xFF1A1A1E, 1));
            list.add(new Preset(false, 0xFFE5484D, 1));
            list.add(new Preset(false, 0xFF30A46C, 1));
            list.add(new Preset(false, 0xFF3B82F6, 1));
            list.add(new Preset(true, 0xFFF5D033, 2));
            list.add(new Preset(true, 0xFF38BDF8, 2));
        }
        return list;
    }

    public static void save(Context ctx, List<Preset> presets) {
        SharedPreferences p = prefs(ctx);
        if (p == null) return;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < presets.size(); i++) {
            Preset pr = presets.get(i);
            if (i > 0) sb.append(';');
            sb.append(pr.isHighlighter ? 'H' : 'P')
              .append(',')
              .append(Integer.toHexString(pr.argbColor))
              .append(',')
              .append(pr.sizeIdx);
        }
        p.edit().putString(KEY_PRESETS, sb.toString()).apply();
    }

    private static SharedPreferences prefs(Context ctx) {
        if (ctx == null) return null;
        Context target = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
        return target.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public interface OnPresetSaved {
        void onSaved(Preset preset, boolean deleted);
        default void onMove(int delta) {}
    }

    public static PopupWindow showEditor(
        Activity activity,
        View anchor,
        Preset existing, // null = Add new
        boolean canDelete,
        boolean canMoveLeft,
        boolean canMoveRight,
        OnPresetSaved callback
    ) {
        boolean dark = TablePopups.isDark(activity);
        int fg = dark ? 0xFFF3F3F8 : 0xFF1A1A20;
        int sub = dark ? 0xFFA0A0AE : 0xFF60606E;
        int chipBg = dark ? 0xFF2D2D36 : 0xFFECECF2;
        int chipBorder = dark ? 0x33FFFFFF : 0x22000000;
        int accent = dark ? 0xFF8B46E5 : 0xFF7719AA;

        final boolean[] isHl = {existing != null && existing.isHighlighter};
        final int[] color = {existing != null ? existing.argbColor : 0xFF9333EA};
        final int[] sizeIdx = {existing != null ? existing.sizeIdx : 1};

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(TablePopups.dp(activity, 16), TablePopups.dp(activity, 14), TablePopups.dp(activity, 16), TablePopups.dp(activity, 14));
        root.setBackground(new LiquidGlassDrawable(activity, dark, LiquidGlassDrawable.Variant.POPUP, 16f));
        root.setElevation(TablePopups.dp(activity, 14));

        // Header row: Title + optional Move Left / Move Right reorder buttons
        LinearLayout headerRow = new LinearLayout(activity);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView title = new TextView(activity);
        title.setText(existing == null ? "Add Ink Tool" : "Customize Tool");
        title.setTextColor(fg);
        title.setTextSize(14f);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        headerRow.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        final PopupWindow[] popupHolder = new PopupWindow[1];
        if (existing != null && (canMoveLeft || canMoveRight)) {
            Button leftBtn = TablePopups.chipButton(activity, "←", canMoveLeft ? fg : sub, chipBg, chipBorder);
            leftBtn.setEnabled(canMoveLeft);
            leftBtn.setAlpha(canMoveLeft ? 1f : 0.4f);
            leftBtn.setPadding(TablePopups.dp(activity, 10), 0, TablePopups.dp(activity, 10), 0);
            leftBtn.setOnClickListener(v -> {
                if (popupHolder[0] != null) popupHolder[0].dismiss();
                if (callback != null) callback.onMove(-1);
            });
            headerRow.addView(leftBtn, TablePopups.lp(ViewGroup.LayoutParams.WRAP_CONTENT, TablePopups.dp(activity, 28), 0, 0, TablePopups.dp(activity, 6), 0));

            Button rightBtn = TablePopups.chipButton(activity, "→", canMoveRight ? fg : sub, chipBg, chipBorder);
            rightBtn.setEnabled(canMoveRight);
            rightBtn.setAlpha(canMoveRight ? 1f : 0.4f);
            rightBtn.setPadding(TablePopups.dp(activity, 10), 0, TablePopups.dp(activity, 10), 0);
            rightBtn.setOnClickListener(v -> {
                if (popupHolder[0] != null) popupHolder[0].dismiss();
                if (callback != null) callback.onMove(1);
            });
            headerRow.addView(rightBtn, TablePopups.lp(ViewGroup.LayoutParams.WRAP_CONTENT, TablePopups.dp(activity, 28), 0, 0, 0, 0));
        }
        root.addView(headerRow, TablePopups.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, TablePopups.dp(activity, 10)));

        // Pen / Highlighter segmented toggle
        LinearLayout typeRow = new LinearLayout(activity);
        typeRow.setOrientation(LinearLayout.HORIZONTAL);
        Button penTypeBtn = TablePopups.chipButton(activity, "Pen", fg, chipBg, chipBorder);
        Button hlTypeBtn = TablePopups.chipButton(activity, "Highlighter", fg, chipBg, chipBorder);
        typeRow.addView(penTypeBtn, new LinearLayout.LayoutParams(0, TablePopups.dp(activity, 34), 1f));
        View gap = new View(activity);
        typeRow.addView(gap, new LinearLayout.LayoutParams(TablePopups.dp(activity, 8), 1));
        typeRow.addView(hlTypeBtn, new LinearLayout.LayoutParams(0, TablePopups.dp(activity, 34), 1f));
        root.addView(typeRow, TablePopups.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, TablePopups.dp(activity, 10)));

        // Stroke thickness selector
        LinearLayout sizeRow = new LinearLayout(activity);
        sizeRow.setOrientation(LinearLayout.HORIZONTAL);
        sizeRow.setGravity(Gravity.CENTER_VERTICAL);
        Button[] sizeBtns = new Button[5];
        for (int i = 0; i < 5; i++) {
            final int idx = i;
            Button sb = TablePopups.chipButton(activity, SIZE_LABELS[i], fg, chipBg, chipBorder);
            sb.setPadding(TablePopups.dp(activity, 6), 0, TablePopups.dp(activity, 6), 0);
            sizeBtns[i] = sb;
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(0, TablePopups.dp(activity, 32), 1f);
            if (i > 0) slp.leftMargin = TablePopups.dp(activity, 5);
            sizeRow.addView(sb, slp);
        }
        root.addView(sizeRow, TablePopups.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, TablePopups.dp(activity, 12)));

        // 16-color swatch grid (4 rows x 4 cols -> or 2 rows x 8 cols)
        GridLayout colorGrid = new GridLayout(activity);
        colorGrid.setColumnCount(8);
        View[] swatches = new View[INK_PALETTE.length];
        int swSize = TablePopups.dp(activity, 28);
        int swGap = TablePopups.dp(activity, 4);

        final Runnable refreshUi = () -> {
            penTypeBtn.setBackground(isHl[0] ? TablePopups.roundedBox(chipBg, chipBorder, TablePopups.dp(activity, 10), 1) : new LiquidGlassDrawable(activity, dark, LiquidGlassDrawable.Variant.ACTIVE_PILL, 10f));
            penTypeBtn.setTextColor(isHl[0] ? fg : Color.WHITE);
            hlTypeBtn.setBackground(!isHl[0] ? TablePopups.roundedBox(chipBg, chipBorder, TablePopups.dp(activity, 10), 1) : new LiquidGlassDrawable(activity, dark, LiquidGlassDrawable.Variant.ACTIVE_PILL, 10f));
            hlTypeBtn.setTextColor(!isHl[0] ? fg : Color.WHITE);

            for (int i = 0; i < 5; i++) {
                boolean active = (i == sizeIdx[0]);
                sizeBtns[i].setBackground(active ? new LiquidGlassDrawable(activity, dark, LiquidGlassDrawable.Variant.ACTIVE_PILL, 9f) : TablePopups.roundedBox(chipBg, chipBorder, TablePopups.dp(activity, 9), 1));
                sizeBtns[i].setTextColor(active ? Color.WHITE : fg);
            }
            for (int i = 0; i < INK_PALETTE.length; i++) {
                boolean sel = (INK_PALETTE[i] & 0x00FFFFFF) == (color[0] & 0x00FFFFFF);
                GradientDrawable gd = new GradientDrawable();
                gd.setShape(GradientDrawable.OVAL);
                gd.setColor(INK_PALETTE[i]);
                gd.setStroke(TablePopups.dp(activity, sel ? 3 : 1), sel ? Color.WHITE : (dark ? 0x55FFFFFF : 0x33000000));
                swatches[i].setBackground(gd);
                swatches[i].setScaleX(sel ? 1.12f : 1f);
                swatches[i].setScaleY(sel ? 1.12f : 1f);
            }
        };

        penTypeBtn.setOnClickListener(v -> { isHl[0] = false; refreshUi.run(); });
        hlTypeBtn.setOnClickListener(v -> { isHl[0] = true; refreshUi.run(); });
        for (int i = 0; i < 5; i++) {
            final int idx = i;
            sizeBtns[i].setOnClickListener(v -> { sizeIdx[0] = idx; refreshUi.run(); });
        }

        for (int i = 0; i < INK_PALETTE.length; i++) {
            final int c = INK_PALETTE[i];
            View sw = new View(activity);
            GridLayout.LayoutParams glp = new GridLayout.LayoutParams();
            glp.width = swSize;
            glp.height = swSize;
            glp.setMargins(swGap, swGap, swGap, swGap);
            sw.setLayoutParams(glp);
            sw.setOnClickListener(v -> { color[0] = c; refreshUi.run(); });
            swatches[i] = sw;
            colorGrid.addView(sw);
        }
        root.addView(colorGrid, TablePopups.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, TablePopups.dp(activity, 12)));

        final PopupWindow popup = new PopupWindow(root, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, true);
        popupHolder[0] = popup;
        popup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        popup.setOutsideTouchable(true);
        popup.setElevation(TablePopups.dp(activity, 14));

        // Bottom actions (Delete if editing + Save/Add)
        LinearLayout actions = new LinearLayout(activity);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        if (existing != null && canDelete) {
            Button delBtn = TablePopups.chipButton(activity, "Remove", 0xFFE05A5A, chipBg, chipBorder);
            delBtn.setOnClickListener(v -> {
                popup.dismiss();
                if (callback != null) callback.onSaved(existing, true);
            });
            actions.addView(delBtn, TablePopups.lp(ViewGroup.LayoutParams.WRAP_CONTENT, TablePopups.dp(activity, 34), 0, 0, TablePopups.dp(activity, 8), 0));
        }

        Button saveBtn = TablePopups.chipButton(activity, existing == null ? "Add Tool" : "Save", Color.WHITE, accent, accent);
        saveBtn.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        saveBtn.setOnClickListener(v -> {
            popup.dismiss();
            if (callback != null) callback.onSaved(new Preset(isHl[0], color[0], sizeIdx[0]), false);
        });
        actions.addView(saveBtn, TablePopups.lp(ViewGroup.LayoutParams.WRAP_CONTENT, TablePopups.dp(activity, 34), 0, 0, 0, 0));
        root.addView(actions);

        refreshUi.run();
        TablePopups.showAnchored(popup, root, anchor, false);
        return popup;
    }
}
