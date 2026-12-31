package dev.jason.gboardpatches.extension.keyeffects;

import android.app.AlertDialog;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/**
 * Full Keys Cafe-style visual Effects Studio embedded inside the Key Press Effects screen:
 * 1. Live interactive 4-key mini-keyboard preview (A S D F) with true Keys Cafe Z-order:
 *    Keyboard effect UNDER keys, Key Color ON keycap UNDER letter, Key Motion on keycap.
 * 2. 3 pill tabs: Keyboard | Key color | Key motion.
 * 3. 3-column grid of LIVE-ANIMATED visual effect preview tiles with purple One UI selection ring.
 * 4. 2-column grid of 4-overlapping-circle color palettes (hidden on Key motion tab!).
 * 5. Visual HSV 4-Color Picker dialog (4 clickable circles + Hue/Saturation/Brightness sliders).
 */
public final class GboardKeyEffectsStudioView {
    private static final int TAB_KEYBOARD = 0;
    private static final int TAB_KEY_COLOR = 1;
    private static final int TAB_MOTION = 2;

    private static final int ACCENT_PURPLE = 0xFF9C72E8;
    private static final int ACCENT_PURPLE_PILL = 0xFF5A458C;

    private GboardKeyEffectsStudioView() {
    }

    public static View create(GboardPatchesSettingsContract.FeatureHost host) {
        return new StudioController(host.getContext()).root;
    }

    private static final class StudioController {
        final Context context;
        final boolean dark;
        final float density;
        final LinearLayout root;
        final LivePreviewView previewView;
        final TextView[] tabButtons = new TextView[2];
        final LinearLayout effectGridContainer;
        final TextView paletteHeader;
        final LinearLayout paletteGridContainer;
        final PaletteTileView[] paletteTiles = new PaletteTileView[10];

        int activeTab = TAB_KEYBOARD;

        StudioController(Context context) {
            this.context = context;
            int night = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
            this.dark = night == Configuration.UI_MODE_NIGHT_YES;
            this.density = context.getResources().getDisplayMetrics().density;

            root = new LinearLayout(context);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            int padH = dp(4);
            root.setPadding(padH, dp(4), padH, dp(8));

            // 1. Live interactive mini-keyboard preview (A S D F)
            previewView = new LivePreviewView(context, dark);
            LinearLayout.LayoutParams previewLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(104));
            previewLp.bottomMargin = dp(14);
            root.addView(previewView, previewLp);

            // 2. Pill tabs row: Keyboard | Key color | Key motion
            LinearLayout tabRow = new LinearLayout(context);
            tabRow.setOrientation(LinearLayout.HORIZONTAL);
            tabRow.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams tabRowLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            tabRowLp.bottomMargin = dp(14);

            int[] tabTitles = {
                    R.string.gboard_patches_key_effects_tab_keyboard,
                    R.string.gboard_patches_key_effects_tab_keycolor
            };
            for (int i = 0; i < 2; i++) {
                final int tabIndex = i;
                TextView tab = new TextView(context);
                tab.setText(GboardSettingsText.get(context, tabTitles[i]));
                tab.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
                tab.setTypeface(Typeface.DEFAULT_BOLD);
                tab.setGravity(Gravity.CENTER);
                tab.setPadding(dp(12), dp(8), dp(12), dp(8));
                tab.setOnClickListener(v -> {
                    activeTab = tabIndex;
                    updateTabStyles();
                    rebuildEffectGrid();
                    updatePaletteVisibility();
                    refreshPaletteSelection();
                });
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                if (i > 0) lp.leftMargin = dp(6);
                tabRow.addView(tab, lp);
                tabButtons[i] = tab;
            }
            root.addView(tabRow, tabRowLp);

            // 3. 3-column live-animated effect tiles container
            effectGridContainer = new LinearLayout(context);
            effectGridContainer.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams gridLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            gridLp.bottomMargin = dp(16);
            root.addView(effectGridContainer, gridLp);

            // 4. Color palette header + 2-column 4-circle palette grid (hidden on Key motion tab)
            paletteHeader = new TextView(context);
            paletteHeader.setText(GboardSettingsText.get(
                    context, R.string.gboard_patches_key_effects_palette_title));
            paletteHeader.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            paletteHeader.setTypeface(Typeface.DEFAULT_BOLD);
            paletteHeader.setTextColor(dark ? 0xFFE5E7EB : 0xFF1F2937);
            LinearLayout.LayoutParams phLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            phLp.bottomMargin = dp(10);
            phLp.leftMargin = dp(4);
            root.addView(paletteHeader, phLp);

            paletteGridContainer = new LinearLayout(context);
            paletteGridContainer.setOrientation(LinearLayout.VERTICAL);
            buildPaletteGrid();
            root.addView(paletteGridContainer);

            updateTabStyles();
            rebuildEffectGrid();
            updatePaletteVisibility();
        }

        private void updatePaletteVisibility() {
            int vis = (activeTab == TAB_MOTION) ? View.GONE : View.VISIBLE;
            paletteHeader.setVisibility(vis);
            paletteGridContainer.setVisibility(vis);
            if (activeTab == TAB_KEYBOARD) {
                paletteHeader.setText(GboardSettingsText.get(
                        context, R.string.gboard_patches_key_effects_palette_title)
                        + " · " + GboardSettingsText.get(
                        context, R.string.gboard_patches_key_effects_tab_keyboard));
            } else if (activeTab == TAB_KEY_COLOR) {
                paletteHeader.setText(GboardSettingsText.get(
                        context, R.string.gboard_patches_key_effects_palette_title)
                        + " · " + GboardSettingsText.get(
                        context, R.string.gboard_patches_key_effects_tab_keycolor));
            }
        }

        private void updateTabStyles() {
            for (int i = 0; i < 2; i++) {
                boolean selected = (i == activeTab);
                GradientDrawable bg = new GradientDrawable();
                bg.setCornerRadius(dp(18));
                if (selected) {
                    bg.setColor(dark ? ACCENT_PURPLE_PILL : 0xFFEDE4FF);
                    tabButtons[i].setTextColor(dark ? 0xFFFFFFFF : 0xFF4C2E91);
                } else {
                    bg.setColor(Color.TRANSPARENT);
                    tabButtons[i].setTextColor(dark ? 0xFF9CA3AF : 0xFF6B7280);
                }
                tabButtons[i].setBackground(bg);
            }
        }

        private void rebuildEffectGrid() {
            effectGridContainer.removeAllViews();
            final int[] modes;
            final int[] labels;
            final int currentSelected;

            if (activeTab == TAB_KEYBOARD) {
                modes = new int[] {
                        GboardKeyEffectsSettings.EFFECT_OFF,
                        GboardKeyEffectsSettings.EFFECT_SPLASH,
                        GboardKeyEffectsSettings.EFFECT_BUBBLES,
                        GboardKeyEffectsSettings.EFFECT_WATERCOLOR,
                        GboardKeyEffectsSettings.EFFECT_SOFT_HALO,
                        GboardKeyEffectsSettings.EFFECT_WATERCOLOR_WAVE,
                        GboardKeyEffectsSettings.EFFECT_COLOR_WAVE,
                        GboardKeyEffectsSettings.EFFECT_COLOR_SWEEP,
                        GboardKeyEffectsSettings.EFFECT_BLOSSOM
                };
                labels = new int[] {
                        R.string.gboard_patches_key_effects_mode_off,
                        R.string.gboard_patches_key_effects_mode_splash,
                        R.string.gboard_patches_key_effects_mode_bubbles,
                        R.string.gboard_patches_key_effects_mode_watercolor,
                        R.string.gboard_patches_key_effects_mode_soft_halo,
                        R.string.gboard_patches_key_effects_mode_watercolor_wave,
                        R.string.gboard_patches_key_effects_mode_color_wave,
                        R.string.gboard_patches_key_effects_mode_color_sweep,
                        R.string.gboard_patches_key_effects_mode_blossom
                };
                currentSelected = GboardKeyEffectsSettings.getEffectMode(context);
            } else if (activeTab == TAB_KEY_COLOR) {
                modes = new int[] {
                        GboardKeyEffectsSettings.KEY_COLOR_OFF,
                        GboardKeyEffectsSettings.KEY_COLOR_PAW,
                        GboardKeyEffectsSettings.KEY_COLOR_SOLID,
                        GboardKeyEffectsSettings.KEY_COLOR_WATERCOLOR,
                        GboardKeyEffectsSettings.KEY_COLOR_INK_DROP,
                        GboardKeyEffectsSettings.KEY_COLOR_GRADIENT,
                        GboardKeyEffectsSettings.KEY_COLOR_GRADIENT_TOP,
                        GboardKeyEffectsSettings.KEY_COLOR_BORDER
                };
                labels = new int[] {
                        R.string.gboard_patches_key_effects_mode_off,
                        R.string.gboard_patches_key_effects_keycolor_paw,
                        R.string.gboard_patches_key_effects_keycolor_solid,
                        R.string.gboard_patches_key_effects_keycolor_watercolor,
                        R.string.gboard_patches_key_effects_keycolor_ink_drop,
                        R.string.gboard_patches_key_effects_keycolor_gradient,
                        R.string.gboard_patches_key_effects_keycolor_gradient_top,
                        R.string.gboard_patches_key_effects_keycolor_border
                };
                currentSelected = GboardKeyEffectsSettings.getKeyColorMode(context);
            } else {
                modes = new int[] {
                        GboardKeyEffectsSettings.KEY_MOTION_OFF,
                        GboardKeyEffectsSettings.KEY_MOTION_TILT,
                        GboardKeyEffectsSettings.KEY_MOTION_SLIDE,
                        GboardKeyEffectsSettings.KEY_MOTION_SHRINK,
                        GboardKeyEffectsSettings.KEY_MOTION_GROW,
                        GboardKeyEffectsSettings.KEY_MOTION_BOUNCE
                };
                labels = new int[] {
                        R.string.gboard_patches_key_effects_mode_off,
                        R.string.gboard_patches_key_effects_motion_tilt,
                        R.string.gboard_patches_key_effects_motion_slide,
                        R.string.gboard_patches_key_effects_motion_shrink,
                        R.string.gboard_patches_key_effects_motion_grow,
                        R.string.gboard_patches_key_effects_motion_bounce
                };
                currentSelected = GboardKeyEffectsSettings.getKeyMotionMode(context);
            }

            int cols = 3;
            int rows = (modes.length + cols - 1) / cols;
            for (int r = 0; r < rows; r++) {
                LinearLayout row = new LinearLayout(context);
                row.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                if (r > 0) rLp.topMargin = dp(10);

                for (int c = 0; c < cols; c++) {
                    int idx = r * cols + c;
                    if (idx < modes.length) {
                        final int modeVal = modes[idx];
                        boolean selected = (modeVal == currentSelected);
                        LinearLayout cell = new LinearLayout(context);
                        cell.setOrientation(LinearLayout.VERTICAL);
                        cell.setGravity(Gravity.CENTER_HORIZONTAL);

                        EffectTileView tile = new EffectTileView(
                                context, dark, activeTab, modeVal, selected, idx);
                        LinearLayout.LayoutParams tileLp = new LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT, dp(82));
                        cell.addView(tile, tileLp);

                        TextView caption = new TextView(context);
                        caption.setText(GboardSettingsText.get(context, labels[idx]));
                        caption.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
                        caption.setGravity(Gravity.CENTER);
                        caption.setMaxLines(2);
                        caption.setTextColor(selected
                                ? (dark ? 0xFFC4B5FD : 0xFF6D28D9)
                                : (dark ? 0xFFB0B7C3 : 0xFF4B5563));
                        LinearLayout.LayoutParams capLp = new LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                        capLp.topMargin = dp(4);
                        cell.addView(caption, capLp);

                        cell.setOnClickListener(v -> {
                            if (activeTab == TAB_KEYBOARD) {
                                GboardKeyEffectsSettings.writeEffectMode(context, modeVal);
                            } else if (activeTab == TAB_KEY_COLOR) {
                                GboardKeyEffectsSettings.writeKeyColorMode(context, modeVal);
                            } else {
                                GboardKeyEffectsSettings.writeKeyMotionMode(context, modeVal);
                            }
                            if (modeVal != 0 && !GboardKeyEffectsSettings.isEffectsMasterEnabled(context)) {
                                GboardKeyEffectsSettings.writeEffectsMasterEnabled(context, true);
                            }
                            rebuildEffectGrid();
                            previewView.triggerDemo();
                        });

                        LinearLayout.LayoutParams cellLp = new LinearLayout.LayoutParams(
                                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                        if (c > 0) cellLp.leftMargin = dp(8);
                        row.addView(cell, cellLp);
                    } else {
                        View spacer = new View(context);
                        LinearLayout.LayoutParams spLp = new LinearLayout.LayoutParams(
                                0, dp(82), 1f);
                        if (c > 0) spLp.leftMargin = dp(8);
                        row.addView(spacer, spLp);
                    }
                }
                effectGridContainer.addView(row, rLp);
            }
        }

        private void buildPaletteGrid() {
            paletteGridContainer.removeAllViews();
            int currentPalette = GboardKeyEffectsSettings.getEffectPalette(context);
            for (int r = 0; r < 5; r++) {
                LinearLayout row = new LinearLayout(context);
                row.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                if (r > 0) rLp.topMargin = dp(8);

                for (int c = 0; c < 2; c++) {
                    final int paletteIdx = r * 2 + c;
                    PaletteTileView tile = new PaletteTileView(
                            context, dark, paletteIdx, paletteIdx == currentPalette);
                    tile.setOnClickListener(v -> {
                        if (paletteIdx == GboardKeyEffectsSettings.PALETTE_CUSTOM) {
                            showVisualCustomColorPicker();
                        } else {
                            if (activeTab == TAB_KEY_COLOR) {
                                GboardKeyEffectsSettings.writeKeyColorPalette(context, paletteIdx);
                            } else {
                                GboardKeyEffectsSettings.writeEffectPalette(context, paletteIdx);
                            }
                            refreshPaletteSelection();
                            rebuildEffectGrid();
                            previewView.triggerDemo();
                        }
                    });
                    paletteTiles[paletteIdx] = tile;
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                            0, dp(48), 1f);
                    if (c > 0) lp.leftMargin = dp(8);
                    row.addView(tile, lp);
                }
                paletteGridContainer.addView(row, rLp);
            }
        }

        private void refreshPaletteSelection() {
            boolean forKey = (activeTab == TAB_KEY_COLOR);
            int current = forKey
                    ? GboardKeyEffectsSettings.getKeyColorPalette(context)
                    : GboardKeyEffectsSettings.getEffectPalette(context);
            for (int i = 0; i < paletteTiles.length; i++) {
                if (paletteTiles[i] != null) {
                    paletteTiles[i].setSelectedState(i == current, forKey);
                    paletteTiles[i].invalidate();
                }
            }
        }

        private void showVisualCustomColorPicker() {
            final boolean forKey = (activeTab == TAB_KEY_COLOR);
            final int[] colors = GboardKeyEffectsSettings.parseCustomColors(
                    forKey
                            ? GboardKeyEffectsSettings.getKeyColorCustomColorsRaw(context)
                            : GboardKeyEffectsSettings.getCustomColorsRaw(context));
            final int[] activeSlot = {0};
            final float[] hsv = new float[3];
            Color.colorToHSV(colors[0], hsv);

            LinearLayout container = new LinearLayout(context);
            container.setOrientation(LinearLayout.VERTICAL);
            container.setPadding(dp(20), dp(16), dp(20), dp(12));

            // 4 clickable color circles at the top
            LinearLayout circlesRow = new LinearLayout(context);
            circlesRow.setOrientation(LinearLayout.HORIZONTAL);
            circlesRow.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams crLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            crLp.bottomMargin = dp(18);

            final ColorSlotView[] slotViews = new ColorSlotView[4];
            final SeekBar hueBar = new SeekBar(context);
            final SeekBar satBar = new SeekBar(context);
            final SeekBar valBar = new SeekBar(context);
            final boolean[] updating = {false};

            Runnable syncSliders = () -> {
                updating[0] = true;
                Color.colorToHSV(colors[activeSlot[0]], hsv);
                hueBar.setProgress(Math.round(hsv[0]));
                satBar.setProgress(Math.round(hsv[1] * 100f));
                valBar.setProgress(Math.round(hsv[2] * 100f));
                for (int i = 0; i < 4; i++) {
                    slotViews[i].setColorAndSelected(colors[i], i == activeSlot[0]);
                }
                updating[0] = false;
            };

            for (int i = 0; i < 4; i++) {
                final int idx = i;
                ColorSlotView slot = new ColorSlotView(context, colors[i], i == 0);
                slot.setOnClickListener(v -> {
                    activeSlot[0] = idx;
                    syncSliders.run();
                });
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(48), dp(48));
                if (i > 0) lp.leftMargin = dp(12);
                circlesRow.addView(slot, lp);
                slotViews[i] = slot;
            }
            container.addView(circlesRow, crLp);

            // Rainbow Hue strip visual
            View rainbowStrip = new View(context) {
                private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
                private final RectF rf = new RectF();
                @Override
                protected void onDraw(Canvas canvas) {
                    int[] rainbow = {0xFFFF0000, 0xFFFFFF00, 0xFF00FF00, 0xFF00FFFF,
                            0xFF0000FF, 0xFFFF00FF, 0xFFFF0000};
                    p.setShader(new LinearGradient(0, 0, getWidth(), 0,
                            rainbow, null, Shader.TileMode.CLAMP));
                    rf.set(0, 0, getWidth(), getHeight());
                    canvas.drawRoundRect(rf, getHeight() / 2f, getHeight() / 2f, p);
                }
            };
            LinearLayout.LayoutParams rsLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(14));
            rsLp.bottomMargin = dp(6);
            container.addView(rainbowStrip, rsLp);

            hueBar.setMax(360);
            satBar.setMax(100);
            valBar.setMax(100);

            SeekBar.OnSeekBarChangeListener listener = new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    if (updating[0]) return;
                    hsv[0] = hueBar.getProgress();
                    hsv[1] = satBar.getProgress() / 100f;
                    hsv[2] = valBar.getProgress() / 100f;
                    colors[activeSlot[0]] = Color.HSVToColor(hsv);
                    slotViews[activeSlot[0]].setColorAndSelected(colors[activeSlot[0]], true);
                }
                @Override public void onStartTrackingTouch(SeekBar seekBar) {}
                @Override public void onStopTrackingTouch(SeekBar seekBar) {}
            };
            hueBar.setOnSeekBarChangeListener(listener);
            satBar.setOnSeekBarChangeListener(listener);
            valBar.setOnSeekBarChangeListener(listener);

            addSliderRow(container,
                    GboardSettingsText.get(context, R.string.gboard_patches_key_effects_picker_hue),
                    hueBar);
            addSliderRow(container,
                    GboardSettingsText.get(context, R.string.gboard_patches_key_effects_picker_sat),
                    satBar);
            addSliderRow(container,
                    GboardSettingsText.get(context, R.string.gboard_patches_key_effects_picker_val),
                    valBar);

            syncSliders.run();

            new AlertDialog.Builder(context)
                    .setTitle(GboardSettingsText.get(
                            context, R.string.gboard_patches_key_effects_palette_custom))
                    .setView(container)
                    .setNegativeButton(
                            dev.jason.gboardpatches.extension.settings.GboardSettingsText.get(
                                    context, dev.jason.gboardpatches.extension.R.string.gboard_patches_dialog_cancel),
                            null)
                    .setPositiveButton(android.R.string.ok, (d, w) -> {
                        if (forKey) {
                            GboardKeyEffectsSettings.writeKeyColorCustomColors(context, colors);
                            GboardKeyEffectsSettings.writeKeyColorPalette(
                                    context, GboardKeyEffectsSettings.PALETTE_CUSTOM);
                        } else {
                            GboardKeyEffectsSettings.writeCustomColors(context, colors);
                            GboardKeyEffectsSettings.writeEffectPalette(
                                    context, GboardKeyEffectsSettings.PALETTE_CUSTOM);
                        }
                        refreshPaletteSelection();
                        rebuildEffectGrid();
                        previewView.triggerDemo();
                    })
                    .show();
        }

        private void addSliderRow(LinearLayout parent, String labelText, SeekBar bar) {
            TextView label = new TextView(context);
            label.setText(labelText);
            label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            label.setTextColor(dark ? 0xFFD1D5DB : 0xFF374151);
            LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            llp.topMargin = dp(8);
            parent.addView(label, llp);

            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            parent.addView(bar, blp);
        }

        private int dp(int v) {
            return Math.round(v * density);
        }
    }

    /**
     * Live interactive 4-key mini-keyboard preview (A S D F) using the EXACT same Keys Cafe
     * Z-order as the real keyboard:
     *  1) Keyboard panel background
     *  2) Layer 1 (Keyboard effect) drawn UNDERNEATH all 4 keys
     *  3) Layer 3 (Key Motion) transform applied to the active key
     *  4) Keycap shape + Layer 2 (Key Color) drawn ON the keycap UNDER the letter
     *  5) Crisp white A / S / D / F label drawn ON TOP!
     */
    private static final class LivePreviewView extends View {
        private static final String[] KEYS = {"A", "S", "D", "F"};
        private final boolean dark;
        private final float density;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF panelRect = new RectF();
        private final RectF tempRect = new RectF();
        private final RectF[] keyRects = {new RectF(), new RectF(), new RectF(), new RectF()};
        private final Path clipPath = new Path();
        private final Path panelClip = new Path();

        private int activeKey = 1;
        private long animStartMs = 0L;
        private int colorStep = 0;
        private final Runnable autoDemo = new Runnable() {
            @Override
            public void run() {
                if (!canRunDemo()) return;
                activeKey = (activeKey + 1) % KEYS.length;
                colorStep++;
                animStartMs = SystemClock.uptimeMillis();
                invalidate();
                postDelayed(this, 1050L);
            }
        };

        private boolean canRunDemo() {
            return isAttachedToWindow() && getWindowVisibility() == VISIBLE && isShown();
        }

        private void syncAutoDemoState(long initialDelayMs) {
            removeCallbacks(autoDemo);
            if (canRunDemo()) {
                postDelayed(autoDemo, initialDelayMs);
            }
        }

        LivePreviewView(Context context, boolean dark) {
            super(context);
            this.dark = dark;
            this.density = context.getResources().getDisplayMetrics().density;
            textPaint.setTypeface(Typeface.DEFAULT_BOLD);
            textPaint.setTextAlign(Paint.Align.CENTER);
            textPaint.setTextSize(17f * density);
            animStartMs = SystemClock.uptimeMillis();
        }

        void triggerDemo() {
            colorStep++;
            animStartMs = SystemClock.uptimeMillis();
            invalidate();
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            syncAutoDemoState(450L);
        }

        @Override
        protected void onDetachedFromWindow() {
            removeCallbacks(autoDemo);
            super.onDetachedFromWindow();
        }

        @Override
        protected void onWindowVisibilityChanged(int visibility) {
            super.onWindowVisibilityChanged(visibility);
            if (visibility == VISIBLE) {
                syncAutoDemoState(450L);
            } else {
                removeCallbacks(autoDemo);
            }
        }

        @Override
        protected void onVisibilityChanged(View changedView, int visibility) {
            super.onVisibilityChanged(changedView, visibility);
            if (visibility == VISIBLE) {
                syncAutoDemoState(450L);
            } else {
                removeCallbacks(autoDemo);
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
                float x = event.getX();
                for (int i = 0; i < keyRects.length; i++) {
                    if (x >= keyRects[i].left - 6 * density && x <= keyRects[i].right + 6 * density) {
                        activeKey = i;
                        colorStep++;
                        animStartMs = SystemClock.uptimeMillis();
                        invalidate();
                        return true;
                    }
                }
            }
            return super.onTouchEvent(event);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;

            panelRect.set(0, 0, w, h);
            float panelRadius = 18f * density;
            paint.setShader(null);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(dark ? 0xFF14161D : 0xFFE5E9F0);
            canvas.drawRoundRect(panelRect, panelRadius, panelRadius, paint);

            float padX = 16f * density;
            float gap = 10f * density;
            float keyW = (w - padX * 2f - gap * 3f) / 4f;
            float keyH = 48f * density;
            float top = (h - keyH) * 0.5f;
            for (int i = 0; i < 4; i++) {
                float left = padX + i * (keyW + gap);
                keyRects[i].set(left, top, left + keyW, top + keyH);
            }

            Context ctx = getContext();
            int bgMode = GboardKeyEffectsSettings.getEffectMode(ctx);
            int keyColorMode = GboardKeyEffectsSettings.getKeyColorMode(ctx);
            int motionMode = GboardKeyEffectsSettings.getKeyMotionMode(ctx);
            int bgPalette = GboardKeyEffectsSettings.getEffectPalette(ctx);
            int keyPalette = GboardKeyEffectsSettings.getKeyColorPalette(ctx);
            float alphaScale = GboardKeyEffectsSettings.getEffectIntensity(ctx) / 100f;

            long elapsed = SystemClock.uptimeMillis() - animStartMs;
            float p = Math.min(1f, Math.max(0f, elapsed / 760f));
            boolean animRunning = elapsed < 760L;

            int c1 = GboardKeyEffectsBackgroundDrawable.pickColor(ctx, bgPalette, colorStep, false);
            int c2 = GboardKeyEffectsBackgroundDrawable.pickColor(ctx, bgPalette, colorStep + 1, false);
            int c3 = GboardKeyEffectsBackgroundDrawable.pickColor(ctx, bgPalette, colorStep + 2, false);
            int kc1 = GboardKeyEffectsBackgroundDrawable.pickColor(ctx, keyPalette, colorStep, true);
            int kc2 = GboardKeyEffectsBackgroundDrawable.pickColor(ctx, keyPalette, colorStep + 1, true);

            int panelSave = canvas.save();
            panelClip.reset();
            panelClip.addRoundRect(panelRect, panelRadius, panelRadius, Path.Direction.CW);
            canvas.clipPath(panelClip);

            // LAYER 1: Keyboard underlay effect drawn UNDERNEATH all 4 keys!
            if (bgMode != GboardKeyEffectsSettings.EFFECT_OFF && animRunning) {
                RectF activeRect = keyRects[activeKey];
                GboardKeyEffectsBackgroundDrawable.drawEffect(
                        canvas, paint, tempRect,
                        activeRect.centerX(), activeRect.centerY(),
                        52f * density, w, h,
                        bgMode, c1, c2, c3, p, alphaScale,
                        animStartMs ^ (colorStep * 131L), density);
            }

            // LAYER 2 & 3: Draw the 4 keycaps ON TOP of the keyboard underlay!
            float keyRadius = 10f * density;
            for (int i = 0; i < 4; i++) {
                RectF kr = keyRects[i];
                int keySave = canvas.save();



                // Base keycap background
                paint.setShader(null);
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(dark ? 0xFF282C38 : 0xFFFFFFFF);
                canvas.drawRoundRect(kr, keyRadius, keyRadius, paint);

                // Layer 2: Key Color effect ON keycap, UNDER letter
                if (i == activeKey && keyColorMode != GboardKeyEffectsSettings.KEY_COLOR_OFF && elapsed < 520L) {
                    float kp = Math.min(1f, elapsed / 520f);
                    GboardKeyCapEffectDrawable.drawKeyColorEffect(
                            canvas, paint, clipPath, kr, keyRadius,
                            keyColorMode, kc1, kc2, kp, alphaScale,
                            animStartMs, density);
                }

                // Crisp key letter ON TOP
                textPaint.setColor(dark ? 0xFFF3F4F6 : 0xFF1F2937);
                Paint.FontMetrics fm = textPaint.getFontMetrics();
                float textY = kr.centerY() - (fm.ascent + fm.descent) * 0.5f;
                canvas.drawText(KEYS[i], kr.centerX(), textY, textPaint);

                canvas.restoreToCount(keySave);
            }

            canvas.restoreToCount(panelSave);

            // Panel border
            paint.setShader(null);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(1f * density);
            paint.setColor(dark ? 0xFF2D3140 : 0xFFCBD5E1);
            canvas.drawRoundRect(panelRect, panelRadius, panelRadius, paint);

            if (animRunning && canRunDemo()) {
                postInvalidateOnAnimation();
            }
        }
    }

    private static void applyPreviewMotionTransform(
            Canvas canvas, RectF rect, int motionMode, float progress, float density) {
        // Smooth bell curve: peaks around p=0.28 and springs back to 0 at p=1.0
        float impulse = (float) Math.sin(Math.min(1f, progress) * Math.PI);
        float damped = impulse * (1f - 0.25f * progress);
        switch (motionMode) {
            case GboardKeyEffectsSettings.KEY_MOTION_TILT:
                canvas.rotate(-12f * damped, rect.centerX(), rect.centerY());
                break;
            case GboardKeyEffectsSettings.KEY_MOTION_SLIDE:
                float wave = (float) Math.sin(progress * Math.PI * 2.0) * (1f - progress);
                canvas.translate(5.5f * density * wave, 0f);
                break;
            case GboardKeyEffectsSettings.KEY_MOTION_SHRINK: {
                float s = 1f - 0.22f * damped;
                canvas.scale(s, s, rect.centerX(), rect.centerY());
                break;
            }
            case GboardKeyEffectsSettings.KEY_MOTION_GROW: {
                float s = 1f + 0.18f * damped;
                canvas.scale(s, s, rect.centerX(), rect.centerY());
                break;
            }
            case GboardKeyEffectsSettings.KEY_MOTION_BOUNCE:
                canvas.translate(0f, -7.5f * density * damped);
                break;
            default:
                break;
        }
    }

    /**
     * LIVE-ANIMATED visual tile (1-to-1 like Samsung Keys Cafe) for Keyboard, Key Color, and Key Motion.
     */
    private static final class EffectTileView extends View {
        private static final long CYCLE_MS = 1600L;

        private final boolean dark;
        private final int tab;
        private final int mode;
        private final boolean selected;
        private final int phaseIndex;
        private final float density;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF cardRect = new RectF();
        private final RectF keyRect = new RectF();
        private final RectF tempRect = new RectF();
        private final Path clipPath = new Path();
        private final Path cardClip = new Path();

        EffectTileView(Context context, boolean dark, int tab, int mode, boolean selected, int phaseIndex) {
            super(context);
            this.dark = dark;
            this.tab = tab;
            this.mode = mode;
            this.selected = selected;
            this.phaseIndex = phaseIndex;
            this.density = context.getResources().getDisplayMetrics().density;
            textPaint.setTypeface(Typeface.DEFAULT_BOLD);
            textPaint.setTextAlign(Paint.Align.CENTER);
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            if (mode != 0) {
                postInvalidateOnAnimation();
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;

            float pad = 3f * density;
            cardRect.set(pad, pad, w - pad, h - pad);
            float cardRadius = 14f * density;

            // Card base background
            paint.setShader(null);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(dark ? 0xFF1D202A : 0xFFF3F4F6);
            canvas.drawRoundRect(cardRect, cardRadius, cardRadius, paint);

            // Compute animation phase [0..1] (with subtle stagger per tile so they look organic)
            long now = SystemClock.uptimeMillis() + phaseIndex * 180L;
            long cycleNum = now / CYCLE_MS;
            float cyclePos = (now % CYCLE_MS) / (float) CYCLE_MS;
            // Active animation runs during [0.0..0.72], short rest [0.72..1.0]
            float animP = Math.min(1f, cyclePos / 0.72f);
            boolean animActive = (mode != 0) && (cyclePos < 0.72f);

            Context ctx = getContext();
            boolean forKey = (tab == TAB_KEY_COLOR);
            int palette = forKey
                    ? GboardKeyEffectsSettings.getKeyColorPalette(ctx)
                    : GboardKeyEffectsSettings.getEffectPalette(ctx);
            int step = (int) (cycleNum % 8) + phaseIndex;
            int c1 = GboardKeyEffectsBackgroundDrawable.pickColor(ctx, palette, step, forKey);
            int c2 = GboardKeyEffectsBackgroundDrawable.pickColor(ctx, palette, step + 1, forKey);
            int c3 = GboardKeyEffectsBackgroundDrawable.pickColor(ctx, palette, step + 2, forKey);

            float kw = Math.min(w, h) * 0.44f;
            float kh = kw * 1.02f;
            keyRect.set(w * 0.5f - kw * 0.5f, h * 0.5f - kh * 0.5f,
                    w * 0.5f + kw * 0.5f, h * 0.5f + kh * 0.5f);
            float keyRadius = 7.5f * density;

            int cardSave = canvas.save();
            cardClip.reset();
            cardClip.addRoundRect(cardRect, cardRadius, cardRadius, Path.Direction.CW);
            canvas.clipPath(cardClip);

            if (mode == 0) {
                // Off tile: neutral mini keycap with crisp X
                paint.setColor(dark ? 0xFF2B2F3D : 0xFFE5E7EB);
                canvas.drawRoundRect(keyRect, keyRadius, keyRadius, paint);
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(2f * density);
                paint.setStrokeCap(Paint.Cap.ROUND);
                paint.setColor(dark ? 0xFF6B7280 : 0xFF9CA3AF);
                float r = 6f * density;
                canvas.drawLine(w * 0.5f - r, h * 0.5f - r, w * 0.5f + r, h * 0.5f + r, paint);
                canvas.drawLine(w * 0.5f + r, h * 0.5f - r, w * 0.5f - r, h * 0.5f + r, paint);
                paint.setStyle(Paint.Style.FILL);
            } else if (tab == TAB_KEYBOARD) {
                // LAYER 1 TILE: Live animated Keyboard effect UNDERNEATH the mini "A" keycap!
                if (animActive) {
                    GboardKeyEffectsBackgroundDrawable.drawEffect(
                            canvas, paint, tempRect,
                            w * 0.5f, h * 0.5f,
                            Math.min(w, h) * 0.34f,
                            cardRect.width(), cardRect.height(),
                            mode, c1, c2, c3, animP, 1.0f,
                            cycleNum * 97L + phaseIndex, density);
                }
                // Mini keycap ON TOP of the underlay effect
                paint.setShader(null);
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(dark ? 0xFF2E3240 : 0xFFFFFFFF);
                canvas.drawRoundRect(keyRect, keyRadius, keyRadius, paint);
                drawKeyLetter(canvas, keyRect, dark ? 0xFFE5E7EB : 0xFF334155, 14f * density);
            } else if (tab == TAB_KEY_COLOR) {
                // LAYER 2 TILE: Base mini keycap + LIVE animated Key Color effect UNDER "A"!
                paint.setShader(null);
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(dark ? 0xFF2E3240 : 0xFFFFFFFF);
                canvas.drawRoundRect(keyRect, keyRadius, keyRadius, paint);
                if (animActive) {
                    GboardKeyCapEffectDrawable.drawKeyColorEffect(
                            canvas, paint, clipPath, keyRect, keyRadius,
                            mode, c1, c2, animP, 1.0f,
                            cycleNum * 53L + phaseIndex, density);
                }
                drawKeyLetter(canvas, keyRect, dark ? 0xFFFFFFFF : 0xFF1E293B, 14f * density);
            } else {
                // LAYER 3 TILE: LIVE animated Key Motion on the mini "A" keycap!
                int ks = canvas.save();
                if (animActive) {
                    applyPreviewMotionTransform(canvas, keyRect, mode, animP, density);
                }
                paint.setShader(null);
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(dark ? 0xFF34394A : 0xFFFFFFFF);
                canvas.drawRoundRect(keyRect, keyRadius, keyRadius, paint);
                drawKeyLetter(canvas, keyRect, dark ? 0xFFF3F4F6 : 0xFF1E293B, 14f * density);
                canvas.restoreToCount(ks);
            }

            canvas.restoreToCount(cardSave);

            // Selection purple border & top-right checkmark badge (like Keys Cafe)
            if (selected) {
                paint.setShader(null);
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(2.2f * density);
                paint.setColor(ACCENT_PURPLE);
                canvas.drawRoundRect(cardRect, cardRadius, cardRadius, paint);

                float br = 9.5f * density;
                float bx = cardRect.right - 2f * density;
                float by = cardRect.top + 2f * density;
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(ACCENT_PURPLE);
                canvas.drawCircle(bx, by, br, paint);

                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(2f * density);
                paint.setStrokeCap(Paint.Cap.ROUND);
                paint.setStrokeJoin(Paint.Join.ROUND);
                paint.setColor(0xFFFFFFFF);
                Path check = new Path();
                check.moveTo(bx - 4f * density, by + 0.5f * density);
                check.lineTo(bx - 1f * density, by + 3.5f * density);
                check.lineTo(bx + 4.5f * density, by - 3f * density);
                canvas.drawPath(check, paint);
                paint.setStyle(Paint.Style.FILL);
            }

            if (mode != 0 && isAttachedToWindow() && getWindowVisibility() == VISIBLE && isShown()) {
                postInvalidateOnAnimation();
            }
        }

        @Override
        protected void onWindowVisibilityChanged(int visibility) {
            super.onWindowVisibilityChanged(visibility);
            if (visibility == VISIBLE && mode != 0 && isAttachedToWindow()) {
                postInvalidateOnAnimation();
            }
        }

        private void drawKeyLetter(Canvas canvas, RectF rect, int color, float textSizePx) {
            textPaint.setColor(color);
            textPaint.setTextSize(textSizePx);
            Paint.FontMetrics fm = textPaint.getFontMetrics();
            float ty = rect.centerY() - (fm.ascent + fm.descent) * 0.5f;
            canvas.drawText("A", rect.centerX(), ty, textPaint);
        }
    }

    /**
     * Keys Cafe-style 4-overlapping-circle palette tile (Rainbow, 8 presets, or Custom dashed tile).
     */
    private static final class PaletteTileView extends View {
        private final boolean dark;
        private final int paletteIdx;
        private boolean selected;
        private boolean forKeyColor = false;
        private final float density;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint dashPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF cardRect = new RectF();

        PaletteTileView(Context context, boolean dark, int paletteIdx, boolean selected) {
            super(context);
            this.dark = dark;
            this.paletteIdx = paletteIdx;
            this.selected = selected;
            this.density = context.getResources().getDisplayMetrics().density;
            dashPaint.setStyle(Paint.Style.STROKE);
            dashPaint.setStrokeWidth(1.5f * density);
            dashPaint.setPathEffect(new DashPathEffect(new float[] {4f * density, 3f * density}, 0f));
        }

        void setSelectedState(boolean selected, boolean forKeyColor) {
            this.selected = selected;
            this.forKeyColor = forKeyColor;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;

            float pad = 2.5f * density;
            cardRect.set(pad, pad, w - pad, h - pad);
            float cardRadius = 12f * density;

            paint.setShader(null);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(dark ? 0xFF1D202A : 0xFFF3F4F6);
            canvas.drawRoundRect(cardRect, cardRadius, cardRadius, paint);

            float r = Math.min(h * 0.32f, 14f * density);
            float step = r * 1.15f;
            float totalW = r * 2f + step * 3f;
            float startX = (w - totalW) * 0.5f + r;
            float cy = h * 0.5f;

            if (paletteIdx == GboardKeyEffectsSettings.PALETTE_RAINBOW) {
                int[] sweep = {0xFFFF4D6D, 0xFFFFD166, 0xFF06D6A0, 0xFF118AB2,
                        0xFF8338EC, 0xFFFF4D6D};
                for (int i = 0; i < 4; i++) {
                    float cx = startX + i * step;
                    paint.setShader(new SweepGradient(cx, cy, sweep, null));
                    canvas.drawCircle(cx, cy, r, paint);
                }
                paint.setShader(null);
            } else if (paletteIdx == GboardKeyEffectsSettings.PALETTE_CUSTOM) {
                int[] custom = GboardKeyEffectsSettings.parseCustomColors(
                        forKeyColor
                                ? GboardKeyEffectsSettings.getKeyColorCustomColorsRaw(getContext())
                                : GboardKeyEffectsSettings.getCustomColorsRaw(getContext()));
                dashPaint.setColor(dark ? 0xFFD1D5DB : 0xFF6B7280);
                for (int i = 0; i < 4; i++) {
                    float cx = startX + i * step;
                    paint.setColor((custom[i] & 0x00FFFFFF) | 0xB8000000);
                    canvas.drawCircle(cx, cy, r - 1f * density, paint);
                    canvas.drawCircle(cx, cy, r, dashPaint);
                }
                float lastCx = startX + 3 * step;
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(1.8f * density);
                paint.setStrokeCap(Paint.Cap.ROUND);
                paint.setColor(0xFFFFFFFF);
                canvas.drawLine(lastCx - 4f * density, cy + 4f * density,
                        lastCx + 4f * density, cy - 4f * density, paint);
                paint.setStyle(Paint.Style.FILL);
            } else {
                int[] stops = GboardKeyEffectsSettings.resolvePaletteColors(getContext(), paletteIdx);
                for (int i = 0; i < 4; i++) {
                    float cx = startX + i * step;
                    paint.setColor(stops[i % stops.length]);
                    canvas.drawCircle(cx, cy, r, paint);
                }
            }

            if (selected) {
                paint.setShader(null);
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(2.2f * density);
                paint.setColor(ACCENT_PURPLE);
                canvas.drawRoundRect(cardRect, cardRadius, cardRadius, paint);
                paint.setStyle(Paint.Style.FILL);
            }
        }
    }

    /** Clickable circular color slot inside the visual HSV 4-color picker dialog. */
    private static final class ColorSlotView extends View {
        private int color;
        private boolean selected;
        private final float density;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        ColorSlotView(Context context, int color, boolean selected) {
            super(context);
            this.color = color;
            this.selected = selected;
            this.density = context.getResources().getDisplayMetrics().density;
        }

        void setColorAndSelected(int color, boolean selected) {
            this.color = color;
            this.selected = selected;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float cx = getWidth() * 0.5f;
            float cy = getHeight() * 0.5f;
            float r = Math.min(cx, cy) - 4f * density;
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(color);
            canvas.drawCircle(cx, cy, r, paint);
            if (selected) {
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(3f * density);
                paint.setColor(ACCENT_PURPLE);
                canvas.drawCircle(cx, cy, r + 2.5f * density, paint);
            }
        }
    }
}
