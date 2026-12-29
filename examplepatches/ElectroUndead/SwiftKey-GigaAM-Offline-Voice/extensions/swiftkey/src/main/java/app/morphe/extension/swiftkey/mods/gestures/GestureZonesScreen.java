package app.morphe.extension.swiftkey.mods.gestures;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

import app.morphe.extension.swiftkey.I18n;
import app.morphe.extension.swiftkey.ModUiStyle;

import java.util.ArrayList;
import java.util.List;

/**
 * Interactive Gesture Zones editor modal matching ModsSettingsScreen dark/light styling.
 */
@SuppressWarnings({"unused", "deprecation"})
public final class GestureZonesScreen {
    private static final int[] ZONE_PALETTE = {
            Color.parseColor("#4F7DF3"),
            Color.parseColor("#10B981"),
            Color.parseColor("#F59E0B"),
            Color.parseColor("#EC4899"),
            Color.parseColor("#8B5CF6"),
            Color.parseColor("#06B6D4")
    };

    private GestureZonesScreen() {
    }

    public static void open(Activity activity) {
        showDialog(activity);
    }

    public static void showDialog(Activity activity) {
        if (activity == null || activity.isFinishing()) return;

        final boolean dark = ModUiStyle.isDark(activity);
        final int bgColor = dark ? Color.parseColor("#16181F") : Color.parseColor("#FFFFFF");
        final int cardBg = ModUiStyle.cardBgColor(activity);
        final int primaryText = ModUiStyle.primaryTextColor(activity);
        final int secondaryText = ModUiStyle.secondaryTextColor(activity);
        final int strokeColor = ModUiStyle.strokeColor(activity);

        final List<GestureZone> workingZones = GestureZonesManager.loadZones(activity);
        final boolean[] masterEnabled = {GestureZonesManager.isEnabled(activity)};
        final int[] selectedIndex = {workingZones.isEmpty() ? -1 : 0};

        final boolean isLandscape =
                activity.getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;

        ScrollView scrollView = new ScrollView(activity);
        scrollView.setFillViewport(true);
        scrollView.setBackgroundColor(bgColor);

        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setBackgroundColor(bgColor);
        content.setPadding(
                ModUiStyle.dp(activity, 16),
                ModUiStyle.dp(activity, 14),
                ModUiStyle.dp(activity, 16),
                ModUiStyle.dp(activity, 14)
        );
        scrollView.addView(content, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Title
        TextView titleView = new TextView(activity);
        titleView.setText(I18n.tr("Зоны жестов", "Gesture zones", "Zonas de gestos"));
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        titleView.setTextColor(primaryText);
        content.addView(titleView);

        TextView subtitleView = new TextView(activity);
        subtitleView.setText(I18n.tr(
                "Нажмите на зону, перетащите центр или углы, либо проведите по пустому месту для новой зоны.",
                "Tap a zone, drag its center or corners, or drag on empty space to create a new zone.",
                "Toca una zona, arrastra su centro o esquinas, o arrastra en espacio vacío para crear una."
        ));
        subtitleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        subtitleView.setTextColor(secondaryText);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subLp.topMargin = ModUiStyle.dp(activity, 4);
        subLp.bottomMargin = ModUiStyle.dp(activity, 10);
        content.addView(subtitleView, subLp);

        // Master toggle card
        LinearLayout masterRow = createCardRow(activity, cardBg, strokeColor);
        TextView masterLabel = new TextView(activity);
        masterLabel.setText(I18n.tr("Использовать зоны", "Use zones", "Usar zonas"));
        masterLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        masterLabel.setTypeface(Typeface.DEFAULT_BOLD);
        masterLabel.setTextColor(primaryText);
        masterRow.addView(masterLabel, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        Switch masterSwitch = new Switch(activity);
        masterSwitch.setChecked(masterEnabled[0]);
        masterSwitch.setOnCheckedChangeListener((btn, checked) -> masterEnabled[0] = checked);
        masterRow.addView(masterSwitch);
        LinearLayout.LayoutParams masterLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        masterLp.bottomMargin = ModUiStyle.dp(activity, 10);
        content.addView(masterRow, masterLp);

        // Selected zone controls references (populated below)
        final LinearLayout controlsCard = new LinearLayout(activity);
        final TextView selectedTitle = new TextView(activity);
        final Switch zoneEnabledSwitch = new Switch(activity);
        final TextView holdValueView = new TextView(activity);
        final TextView swipeUpValueView = new TextView(activity);
        final TextView swipeDownValueView = new TextView(activity);
        final Button deleteBtn = new Button(activity);
        final boolean[] bindingControls = {false};

        final Runnable[] refreshControlsRef = new Runnable[1];

        // Interactive keyboard canvas
        ZonesCanvasView canvasView = new ZonesCanvasView(activity, workingZones, new ZonesCanvasView.Listener() {
            @Override
            public void onSelectionChanged(int index) {
                selectedIndex[0] = index;
                if (refreshControlsRef[0] != null) refreshControlsRef[0].run();
            }

            @Override
            public void onZonesChanged() {
                if (refreshControlsRef[0] != null) refreshControlsRef[0].run();
            }
        });
        int canvasHeightDp = isLandscape ? 130 : 210;
        LinearLayout.LayoutParams canvasLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ModUiStyle.dp(activity, canvasHeightDp));
        canvasLp.bottomMargin = ModUiStyle.dp(activity, 10);
        content.addView(canvasView, canvasLp);

        // Action buttons row: + Zone, Delete, Reset
        LinearLayout btnRow = new LinearLayout(activity);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams btnRowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        btnRowLp.bottomMargin = ModUiStyle.dp(activity, 12);

        Button addBtn = new Button(activity);
        addBtn.setText(I18n.tr("+ Зона", "+ Zone", "+ Zona"));
        addBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        ModUiStyle.stylePrimaryButton(addBtn, activity, 10, app.morphe.extension.swiftkey.ModUiIcons.Icon.ADD);

        deleteBtn.setText(I18n.tr("Удалить", "Delete", "Eliminar"));
        deleteBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        ModUiStyle.styleDangerButton(deleteBtn, activity, 10, app.morphe.extension.swiftkey.ModUiIcons.Icon.DELETE);

        Button resetBtn = new Button(activity);
        resetBtn.setText(I18n.tr("Сброс", "Reset", "Restablecer"));
        resetBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        ModUiStyle.styleSecondaryButton(resetBtn, activity, 10, app.morphe.extension.swiftkey.ModUiIcons.Icon.RESET);

        LinearLayout.LayoutParams b1Lp = new LinearLayout.LayoutParams(0, ModUiStyle.dp(activity, 40), 1f);
        b1Lp.rightMargin = ModUiStyle.dp(activity, 6);
        LinearLayout.LayoutParams b2Lp = new LinearLayout.LayoutParams(0, ModUiStyle.dp(activity, 40), 1f);
        b2Lp.leftMargin = ModUiStyle.dp(activity, 3);
        b2Lp.rightMargin = ModUiStyle.dp(activity, 3);
        LinearLayout.LayoutParams b3Lp = new LinearLayout.LayoutParams(0, ModUiStyle.dp(activity, 40), 1f);
        b3Lp.leftMargin = ModUiStyle.dp(activity, 6);

        btnRow.addView(addBtn, b1Lp);
        btnRow.addView(deleteBtn, b2Lp);
        btnRow.addView(resetBtn, b3Lp);
        content.addView(btnRow, btnRowLp);

        // Selected zone editor card
        controlsCard.setOrientation(LinearLayout.VERTICAL);
        controlsCard.setBackground(ModUiStyle.roundedRect(
                cardBg, ModUiStyle.dp(activity, 12), ModUiStyle.dp(activity, 1), strokeColor));
        controlsCard.setPadding(
                ModUiStyle.dp(activity, 14),
                ModUiStyle.dp(activity, 12),
                ModUiStyle.dp(activity, 14),
                ModUiStyle.dp(activity, 12)
        );

        LinearLayout headerRow = new LinearLayout(activity);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);

        selectedTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        selectedTitle.setTypeface(Typeface.DEFAULT_BOLD);
        selectedTitle.setTextColor(primaryText);
        headerRow.addView(selectedTitle, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        zoneEnabledSwitch.setOnCheckedChangeListener((btn, checked) -> {
            if (bindingControls[0]) return;
            int idx = selectedIndex[0];
            if (idx >= 0 && idx < workingZones.size()) {
                workingZones.get(idx).enabled = checked;
                canvasView.invalidate();
            }
        });
        headerRow.addView(zoneEnabledSwitch);
        controlsCard.addView(headerRow);

        View holdRow = createActionPickerRow(
                activity,
                I18n.tr("Удержание", "Hold", "Mantener"),
                holdValueView,
                primaryText,
                secondaryText,
                strokeColor,
                () -> pickAction(activity, workingZones, selectedIndex[0], 0, refreshControlsRef[0])
        );
        View swipeUpRow = createActionPickerRow(
                activity,
                I18n.tr("↑ Свайп вверх", "↑ Swipe up", "↑ Deslizar arriba"),
                swipeUpValueView,
                primaryText,
                secondaryText,
                strokeColor,
                () -> pickAction(activity, workingZones, selectedIndex[0], 1, refreshControlsRef[0])
        );
        View swipeDownRow = createActionPickerRow(
                activity,
                I18n.tr("↓ Свайп вниз", "↓ Swipe down", "↓ Deslizar abajo"),
                swipeDownValueView,
                primaryText,
                secondaryText,
                strokeColor,
                () -> pickAction(activity, workingZones, selectedIndex[0], 2, refreshControlsRef[0])
        );

        controlsCard.addView(holdRow);
        controlsCard.addView(swipeUpRow);
        controlsCard.addView(swipeDownRow);
        content.addView(controlsCard);

        refreshControlsRef[0] = () -> {
            int idx = selectedIndex[0];
            boolean hasSelection = idx >= 0 && idx < workingZones.size();
            deleteBtn.setEnabled(hasSelection);
            deleteBtn.setAlpha(hasSelection ? 1f : 0.45f);
            controlsCard.setVisibility(hasSelection ? View.VISIBLE : View.GONE);
            canvasView.setSelectedIndex(idx);
            if (!hasSelection) return;

            GestureZone z = workingZones.get(idx);
            bindingControls[0] = true;
            selectedTitle.setText(I18n.tr("Зона ", "Zone ", "Zona ") + (idx + 1));
            zoneEnabledSwitch.setChecked(z.enabled);
            holdValueView.setText(GestureZone.localizedActionName(z.holdAction));
            swipeUpValueView.setText(GestureZone.localizedActionName(z.swipeUpAction));
            swipeDownValueView.setText(GestureZone.localizedActionName(z.swipeDownAction));
            bindingControls[0] = false;
        };

        addBtn.setOnClickListener(v -> {
            int nextId = nextZoneId(workingZones);
            float offset = (workingZones.size() % 4) * 0.06f;
            float left = Math.min(0.66f, 0.30f + offset);
            float top = Math.min(0.54f, 0.20f + offset);
            GestureZone created = new GestureZone(
                    nextId,
                    "Zone " + nextId,
                    true,
                    left, top, Math.min(0.98f, left + 0.28f), Math.min(0.92f, top + 0.34f),
                    GestureZone.ACTION_NONE,
                    GestureZone.ACTION_COPY,
                    GestureZone.ACTION_PASTE
            );
            workingZones.add(created);
            selectedIndex[0] = workingZones.size() - 1;
            refreshControlsRef[0].run();
            canvasView.invalidate();
        });

        deleteBtn.setOnClickListener(v -> {
            int idx = selectedIndex[0];
            if (idx < 0 || idx >= workingZones.size()) return;
            workingZones.remove(idx);
            if (workingZones.isEmpty()) {
                selectedIndex[0] = -1;
            } else {
                selectedIndex[0] = Math.min(idx, workingZones.size() - 1);
            }
            refreshControlsRef[0].run();
            canvasView.invalidate();
        });

        resetBtn.setOnClickListener(v -> {
            workingZones.clear();
            workingZones.addAll(GestureZonesManager.defaultZones());
            selectedIndex[0] = workingZones.isEmpty() ? -1 : 0;
            refreshControlsRef[0].run();
            canvasView.invalidate();
        });

        // Footer: Cancel / Save
        LinearLayout footer = new LinearLayout(activity);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams footerLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        footerLp.topMargin = ModUiStyle.dp(activity, 12);

        Button cancelBtn = new Button(activity);
        cancelBtn.setText(I18n.tr("Отмена", "Cancel", "Cancelar"));
        cancelBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        ModUiStyle.styleSecondaryButton(cancelBtn, activity, 12);

        Button saveBtn = new Button(activity);
        saveBtn.setText(I18n.tr("Сохранить", "Save", "Guardar"));
        saveBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        ModUiStyle.stylePrimaryButton(saveBtn, activity, 12, app.morphe.extension.swiftkey.ModUiIcons.Icon.SAVE);

        LinearLayout.LayoutParams cancelLp = new LinearLayout.LayoutParams(0, ModUiStyle.dp(activity, 44), 1f);
        cancelLp.rightMargin = ModUiStyle.dp(activity, 6);
        LinearLayout.LayoutParams saveLp = new LinearLayout.LayoutParams(0, ModUiStyle.dp(activity, 44), 1f);
        saveLp.leftMargin = ModUiStyle.dp(activity, 6);

        footer.addView(cancelBtn, cancelLp);
        footer.addView(saveBtn, saveLp);
        content.addView(footer, footerLp);

        refreshControlsRef[0].run();

        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setView(scrollView)
                .create();

        cancelBtn.setOnClickListener(v -> dialog.dismiss());
        saveBtn.setOnClickListener(v -> {
            GestureZonesManager.setEnabled(activity, masterEnabled[0]);
            GestureZonesManager.saveZones(activity, workingZones);
            dialog.dismiss();
        });

        dialog.show();
        Window w = dialog.getWindow();
        if (w != null) {
            w.setLayout(
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.WRAP_CONTENT
            );
        }
    }

    private static int nextZoneId(List<GestureZone> zones) {
        int max = 0;
        for (GestureZone z : zones) {
            if (z != null && z.id > max) max = z.id;
        }
        return max + 1;
    }

    private static LinearLayout createCardRow(Context context, int bgColor, int strokeColor) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackground(ModUiStyle.roundedRect(
                bgColor, ModUiStyle.dp(context, 12), ModUiStyle.dp(context, 1), strokeColor));
        row.setPadding(
                ModUiStyle.dp(context, 14),
                ModUiStyle.dp(context, 10),
                ModUiStyle.dp(context, 14),
                ModUiStyle.dp(context, 10)
        );
        return row;
    }

    private static View createActionPickerRow(
            Context context,
            String label,
            TextView valueView,
            int primaryText,
            int secondaryText,
            int strokeColor,
            Runnable onClick
    ) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(
                ModUiStyle.dp(context, 10),
                ModUiStyle.dp(context, 10),
                ModUiStyle.dp(context, 10),
                ModUiStyle.dp(context, 10)
        );
        row.setBackground(ModUiStyle.roundedRect(
                ModUiStyle.secondaryBgColor(context),
                ModUiStyle.dp(context, 10),
                ModUiStyle.dp(context, 1),
                strokeColor
        ));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = ModUiStyle.dp(context, 8);
        row.setLayoutParams(lp);

        TextView labelView = new TextView(context);
        labelView.setText(label);
        labelView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        labelView.setTextColor(primaryText);
        row.addView(labelView, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        valueView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        valueView.setTextColor(secondaryText);
        row.addView(valueView);

        row.setOnClickListener(v -> onClick.run());
        return row;
    }

    private static void pickAction(
            Activity activity,
            List<GestureZone> zones,
            int zoneIndex,
            int slot,
            Runnable onPicked
    ) {
        if (zoneIndex < 0 || zoneIndex >= zones.size()) return;
        GestureZone zone = zones.get(zoneIndex);

        String[] labels = new String[GestureZone.ALL_ACTIONS.length];
        String current = slot == 0 ? zone.holdAction : (slot == 1 ? zone.swipeUpAction : zone.swipeDownAction);
        int checkedItem = 0;
        for (int i = 0; i < GestureZone.ALL_ACTIONS.length; i++) {
            String id = GestureZone.ALL_ACTIONS[i];
            labels[i] = GestureZone.localizedActionName(id);
            if (id.equals(current)) checkedItem = i;
        }

        String title;
        if (slot == 0) {
            title = I18n.tr("Удержание", "Hold", "Mantener");
        } else if (slot == 1) {
            title = I18n.tr("↑ Свайп вверх", "↑ Swipe up", "↑ Deslizar arriba");
        } else {
            title = I18n.tr("↓ Свайп вниз", "↓ Swipe down", "↓ Deslizar abajo");
        }

        new AlertDialog.Builder(activity)
                .setTitle(title)
                .setSingleChoiceItems(labels, checkedItem, (dialog, which) -> {
                    String chosen = GestureZone.ALL_ACTIONS[which];
                    if (slot == 0) {
                        zone.holdAction = chosen;
                    } else if (slot == 1) {
                        zone.swipeUpAction = chosen;
                    } else {
                        zone.swipeDownAction = chosen;
                    }
                    if (onPicked != null) onPicked.run();
                    dialog.dismiss();
                })
                .setNegativeButton(I18n.tr("Отмена", "Cancel", "Cancelar"), null)
                .show();
    }

    /**
     * Interactive schematic keyboard canvas supporting tap-to-select, drag-to-move,
     * corner/edge drag-to-resize, and drag-on-empty-space to create a new zone.
     */
    static final class ZonesCanvasView extends View {
        interface Listener {
            void onSelectionChanged(int index);
            void onZonesChanged();
        }

        private static final int MODE_NONE = 0;
        private static final int MODE_MOVE = 1;
        private static final int MODE_RESIZE = 2;
        private static final int MODE_CREATE = 3;

        private static final int EDGE_LEFT = 1;
        private static final int EDGE_TOP = 2;
        private static final int EDGE_RIGHT = 4;
        private static final int EDGE_BOTTOM = 8;

        private final List<GestureZone> zones;
        private final Listener listener;
        private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint keyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint zoneFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint zoneStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint handlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF tempRect = new RectF();

        private final float density;
        private final float handleHitPx;
        private final float handleRadiusPx;

        private int selectedIndex = -1;
        private int dragMode = MODE_NONE;
        private int resizeEdges = 0;
        private float startX;
        private float startY;
        private float origLeft;
        private float origTop;
        private float origRight;
        private float origBottom;

        ZonesCanvasView(Context context, List<GestureZone> zones, Listener listener) {
            super(context);
            this.zones = zones;
            this.listener = listener;
            this.density = context.getResources().getDisplayMetrics().density;
            this.handleHitPx = 18f * density;
            this.handleRadiusPx = 5.5f * density;

            boolean dark = ModUiStyle.isDark(context);
            bgPaint.setColor(dark ? Color.parseColor("#111319") : Color.parseColor("#E8EDF5"));
            keyPaint.setColor(dark ? Color.parseColor("#232734") : Color.parseColor("#FFFFFF"));
            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setStrokeWidth(1.2f * density);
            borderPaint.setColor(ModUiStyle.strokeColor(context));

            zoneStrokePaint.setStyle(Paint.Style.STROKE);
            handlePaint.setStyle(Paint.Style.FILL);

            labelPaint.setColor(Color.WHITE);
            labelPaint.setTextSize(14f * density);
            labelPaint.setTypeface(Typeface.DEFAULT_BOLD);
            labelPaint.setTextAlign(Paint.Align.CENTER);
        }

        void setSelectedIndex(int index) {
            this.selectedIndex = index;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth();
            float h = getHeight();
            if (w <= 0f || h <= 0f) return;

            float radius = 12f * density;
            tempRect.set(0f, 0f, w, h);
            canvas.drawRoundRect(tempRect, radius, radius, bgPaint);

            drawSchematicKeyboard(canvas, w, h);

            for (int i = 0; i < zones.size(); i++) {
                GestureZone z = zones.get(i);
                int baseColor = ZONE_PALETTE[i % ZONE_PALETTE.length];
                boolean isSelected = (i == selectedIndex);

                float l = z.left * w;
                float t = z.top * h;
                float r = z.right * w;
                float b = z.bottom * h;
                tempRect.set(l, t, r, b);

                int fillAlpha = z.enabled ? (isSelected ? 108 : 74) : 34;
                zoneFillPaint.setColor(Color.argb(
                        fillAlpha, Color.red(baseColor), Color.green(baseColor), Color.blue(baseColor)));
                canvas.drawRoundRect(tempRect, 8f * density, 8f * density, zoneFillPaint);

                zoneStrokePaint.setStrokeWidth((isSelected ? 2.5f : 1.5f) * density);
                zoneStrokePaint.setColor(z.enabled
                        ? baseColor
                        : Color.argb(110, Color.red(baseColor), Color.green(baseColor), Color.blue(baseColor)));
                canvas.drawRoundRect(tempRect, 8f * density, 8f * density, zoneStrokePaint);

                // Zone number badge
                float cx = (l + r) * 0.5f;
                float cy = (t + b) * 0.5f - (labelPaint.descent() + labelPaint.ascent()) * 0.5f;
                canvas.drawText(String.valueOf(i + 1), cx, cy, labelPaint);

                if (isSelected) {
                    handlePaint.setColor(baseColor);
                    canvas.drawCircle(l, t, handleRadiusPx, handlePaint);
                    canvas.drawCircle(r, t, handleRadiusPx, handlePaint);
                    canvas.drawCircle(l, b, handleRadiusPx, handlePaint);
                    canvas.drawCircle(r, b, handleRadiusPx, handlePaint);
                }
            }

            tempRect.set(0.5f * density, 0.5f * density, w - 0.5f * density, h - 0.5f * density);
            canvas.drawRoundRect(tempRect, radius, radius, borderPaint);
        }

        private void drawSchematicKeyboard(Canvas canvas, float w, float h) {
            float padX = 8f * density;
            float padY = 8f * density;
            float gap = 4f * density;
            float innerW = w - padX * 2f;
            float innerH = h - padY * 2f;
            float rowH = (innerH - gap * 3f) / 4f;
            float keyR = 5f * density;

            int[] rowCounts = {10, 9, 9};
            for (int row = 0; row < 3; row++) {
                int cols = rowCounts[row];
                float y = padY + row * (rowH + gap);
                float rowInset = row == 1 ? innerW * 0.04f : 0f;
                float availW = innerW - rowInset * 2f;
                float keyW = (availW - gap * (cols - 1)) / cols;
                for (int c = 0; c < cols; c++) {
                    float x = padX + rowInset + c * (keyW + gap);
                    tempRect.set(x, y, x + keyW, y + rowH);
                    canvas.drawRoundRect(tempRect, keyR, keyR, keyPaint);
                }
            }

            // Bottom row with spacebar
            float y = padY + 3f * (rowH + gap);
            float sideW = innerW * 0.18f;
            float spaceW = innerW - sideW * 2f - gap * 2f;
            tempRect.set(padX, y, padX + sideW, y + rowH);
            canvas.drawRoundRect(tempRect, keyR, keyR, keyPaint);
            tempRect.set(padX + sideW + gap, y, padX + sideW + gap + spaceW, y + rowH);
            canvas.drawRoundRect(tempRect, keyR, keyR, keyPaint);
            tempRect.set(padX + sideW + gap + spaceW + gap, y, padX + innerW, y + rowH);
            canvas.drawRoundRect(tempRect, keyR, keyR, keyPaint);
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            float w = getWidth();
            float h = getHeight();
            if (w <= 0f || h <= 0f) return false;

            float x = Math.max(0f, Math.min(w, event.getX()));
            float y = Math.max(0f, Math.min(h, event.getY()));
            float nx = x / w;
            float ny = y / h;

            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    requestDisallowScroll(true);
                    startX = x;
                    startY = y;

                    // First check resize handles/edges on currently selected zone
                    if (selectedIndex >= 0 && selectedIndex < zones.size()) {
                        int edges = hitEdges(zones.get(selectedIndex), x, y, w, h);
                        if (edges != 0) {
                            GestureZone z = zones.get(selectedIndex);
                            dragMode = MODE_RESIZE;
                            resizeEdges = edges;
                            origLeft = z.left;
                            origTop = z.top;
                            origRight = z.right;
                            origBottom = z.bottom;
                            return true;
                        }
                    }

                    // Next check hit on any zone (top-most first)
                    int hitIdx = -1;
                    for (int i = zones.size() - 1; i >= 0; i--) {
                        if (zones.get(i).contains(nx, ny)) {
                            hitIdx = i;
                            break;
                        }
                    }

                    if (hitIdx >= 0) {
                        selectedIndex = hitIdx;
                        GestureZone z = zones.get(hitIdx);
                        int edges = hitEdges(z, x, y, w, h);
                        dragMode = edges != 0 ? MODE_RESIZE : MODE_MOVE;
                        resizeEdges = edges;
                        origLeft = z.left;
                        origTop = z.top;
                        origRight = z.right;
                        origBottom = z.bottom;
                        if (listener != null) listener.onSelectionChanged(selectedIndex);
                        invalidate();
                        return true;
                    }

                    // Empty space: prepare to create a new zone on drag
                    dragMode = MODE_CREATE;
                    origLeft = nx;
                    origTop = ny;
                    return true;

                case MotionEvent.ACTION_MOVE:
                    if (dragMode == MODE_MOVE && selectedIndex >= 0 && selectedIndex < zones.size()) {
                        GestureZone z = zones.get(selectedIndex);
                        float dnx = (x - startX) / w;
                        float dny = (y - startY) / h;
                        float zw = origRight - origLeft;
                        float zh = origBottom - origTop;
                        float newL = Math.max(0f, Math.min(1f - zw, origLeft + dnx));
                        float newT = Math.max(0f, Math.min(1f - zh, origTop + dny));
                        z.left = newL;
                        z.top = newT;
                        z.right = newL + zw;
                        z.bottom = newT + zh;
                        invalidate();
                        return true;
                    }
                    if (dragMode == MODE_RESIZE && selectedIndex >= 0 && selectedIndex < zones.size()) {
                        GestureZone z = zones.get(selectedIndex);
                        float dnx = (x - startX) / w;
                        float dny = (y - startY) / h;
                        if ((resizeEdges & EDGE_LEFT) != 0) {
                            z.left = Math.max(0f, Math.min(origRight - GestureZone.MIN_SIZE, origLeft + dnx));
                        }
                        if ((resizeEdges & EDGE_RIGHT) != 0) {
                            z.right = Math.min(1f, Math.max(origLeft + GestureZone.MIN_SIZE, origRight + dnx));
                        }
                        if ((resizeEdges & EDGE_TOP) != 0) {
                            z.top = Math.max(0f, Math.min(origBottom - GestureZone.MIN_SIZE, origTop + dny));
                        }
                        if ((resizeEdges & EDGE_BOTTOM) != 0) {
                            z.bottom = Math.min(1f, Math.max(origTop + GestureZone.MIN_SIZE, origBottom + dny));
                        }
                        invalidate();
                        return true;
                    }
                    if (dragMode == MODE_CREATE) {
                        float dist = (float) Math.hypot(x - startX, y - startY);
                        if (dist >= 14f * density) {
                            int nextId = nextZoneId(zones);
                            GestureZone created = new GestureZone(
                                    nextId,
                                    "Zone " + nextId,
                                    true,
                                    Math.min(origLeft, nx),
                                    Math.min(origTop, ny),
                                    Math.max(origLeft, nx),
                                    Math.max(origTop, ny),
                                    GestureZone.ACTION_NONE,
                                    GestureZone.ACTION_COPY,
                                    GestureZone.ACTION_PASTE
                            );
                            zones.add(created);
                            selectedIndex = zones.size() - 1;
                            dragMode = MODE_RESIZE;
                            resizeEdges = (nx >= origLeft ? EDGE_RIGHT : EDGE_LEFT)
                                    | (ny >= origTop ? EDGE_BOTTOM : EDGE_TOP);
                            origLeft = created.left;
                            origTop = created.top;
                            origRight = created.right;
                            origBottom = created.bottom;
                            if (listener != null) listener.onSelectionChanged(selectedIndex);
                            invalidate();
                        }
                        return true;
                    }
                    return false;

                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    requestDisallowScroll(false);
                    if (dragMode == MODE_MOVE || dragMode == MODE_RESIZE) {
                        if (listener != null) listener.onZonesChanged();
                    }
                    dragMode = MODE_NONE;
                    resizeEdges = 0;
                    return true;
            }
            return super.onTouchEvent(event);
        }

        private int hitEdges(GestureZone z, float x, float y, float w, float h) {
            float l = z.left * w;
            float t = z.top * h;
            float r = z.right * w;
            float b = z.bottom * h;

            if (x < l - handleHitPx || x > r + handleHitPx || y < t - handleHitPx || y > b + handleHitPx) {
                return 0;
            }
            int edges = 0;
            if (Math.abs(x - l) <= handleHitPx) edges |= EDGE_LEFT;
            else if (Math.abs(x - r) <= handleHitPx) edges |= EDGE_RIGHT;
            if (Math.abs(y - t) <= handleHitPx) edges |= EDGE_TOP;
            else if (Math.abs(y - b) <= handleHitPx) edges |= EDGE_BOTTOM;
            return edges;
        }

        private void requestDisallowScroll(boolean disallow) {
            ViewParent p = getParent();
            if (p != null) p.requestDisallowInterceptTouchEvent(disallow);
        }
    }
}
