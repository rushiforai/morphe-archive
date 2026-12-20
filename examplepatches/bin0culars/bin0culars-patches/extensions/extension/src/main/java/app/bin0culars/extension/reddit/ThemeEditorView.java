/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/6649
 * Modified for bin0culars-patches.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.bin0culars.extension.reddit;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.SweepGradient;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.TextUtils;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.Switch;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import app.bin0culars.extension.reddit.ThemePatch.ThemeAccent;
import app.bin0culars.extension.reddit.ThemePatch.ThemeBackground;
import app.bin0culars.extension.reddit.ThemePreview.Part;
import app.bin0culars.extension.reddit.settings.BinocularsMods;

public final class ThemeEditorView extends LinearLayout {

    private static final String TAG = "bin0culars";
    private static final String KEY_INDENT_COLORS = "comment_line_colors";
    private static final String KEY_INDENT_PALETTE = "comment_line_palette";

    private static final String[] INDENT_VALUES = {"rainbow", "pastel", "muted"};
    private static final String[] INDENT_LABEL_KEYS = {
            "bin0culars_theme_preview_indent_rainbow",
            "bin0culars_theme_preview_indent_pastel",
            "bin0culars_theme_preview_indent_muted"
    };

    private static final int TRACK_ALPHA = 0x24;
    private static final double MIN_CONTRAST = 4.5;
    private static final double DARK_LUMINANCE = 0.5;
    private static final float DIVIDER_BLEND = 0.14f;
    private static final int DEFAULT_RING_GREY = 0xFF8E9399;
    private static final int[] RAINBOW_COLORS = {
            0xFFFF0000, 0xFFFFFF00, 0xFF00FF00, 0xFF00FFFF,
            0xFF0000FF, 0xFFFF00FF, 0xFFFF0000
    };

    private static final View.AccessibilityDelegate CHECKABLE_DELEGATE = new View.AccessibilityDelegate() {
        @Override
        public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
            super.onInitializeAccessibilityNodeInfo(host, info);
            info.setClassName(RadioButton.class.getName());
            info.setCheckable(true);
            info.setChecked(host.isSelected());
        }
    };

    private enum Role {
        CANVAS(Part.CANVAS, "bin0culars_theme_role_canvas", "bin0culars_theme_role_canvas_hint",
                ThemePatch.KEY_LIGHT_CANVAS, ThemePatch.KEY_DARK_CANVAS),
        BACKGROUND(Part.BACKGROUND, "bin0culars_theme_role_background", "bin0culars_theme_role_background_hint",
                ThemePatch.KEY_LIGHT, ThemePatch.KEY_DARK),
        BOXES(Part.BOXES, "bin0culars_theme_role_boxes", "bin0culars_theme_role_boxes_hint",
                ThemePatch.KEY_LIGHT_SECONDARY, ThemePatch.KEY_DARK_SECONDARY),
        ACCENT(Part.ACCENT, "bin0culars_theme_role_accent", "bin0culars_theme_role_accent_hint",
                ThemePatch.KEY_ACCENT, ThemePatch.KEY_ACCENT);

        final Part part;
        final String titleKey;
        final String hintKey;
        final String lightKey;
        final String darkKey;

        Role(Part part, String titleKey, String hintKey, String lightKey, String darkKey) {
            this.part = part;
            this.titleKey = titleKey;
            this.hintKey = hintKey;
            this.lightKey = lightKey;
            this.darkKey = darkKey;
        }

        String settingKey(boolean dark) {
            return dark ? darkKey : lightKey;
        }

        String title(Context context) {
            return BinocularsMods.getString(context, titleKey);
        }

        String hint(Context context) {
            return BinocularsMods.getString(context, hintKey);
        }
    }

    private static final class ChipViews {
        final LinearLayout container;
        final SwatchView dot;
        final TextView title;
        final TextView subtitle;

        ChipViews(LinearLayout container, SwatchView dot, TextView title, TextView subtitle) {
            this.container = container;
            this.dot = dot;
            this.title = title;
            this.subtitle = subtitle;
        }
    }

    private static final class Swatch {
        final String label;
        final int color;
        final boolean selected;
        final SwatchView.Mode mode;
        final Runnable onClick;

        Swatch(String label, int color, boolean selected, SwatchView.Mode mode, Runnable onClick) {
            this.label = label;
            this.color = color;
            this.selected = selected;
            this.mode = mode;
            this.onClick = onClick;
        }
    }

    private final int textColor;
    private final int secondaryColor;
    private final int bgColor;
    private final int dividerColor;
    private final int surfaceColor;
    private final int surfaceDividerColor;
    private final boolean darkSurface;

    private ThemeCardsView cardsView;
    private TextView comparePill;
    private TextView lightButton;
    private TextView darkButton;
    private ThemePreview preview;

    private final Map<Role, ChipViews> chips = new EnumMap<>(Role.class);
    private LinearLayout pickerPanel;
    private TextView pickerTitle;
    private TextView pickerHint;
    private FrameLayout resetRoleButton;
    private TextView resetRoleLabel;
    private LinearLayout linkedRow;
    private Switch linkedSwitch;
    private TextView linkedLabel;
    private TextView wallpaperHeader;
    private LinearLayout wallpaperRow;
    private TextView colorsHeader;
    private LinearLayout colorsRow;
    private ThemeColorPickerView colorPicker;
    private TextView readabilityStrip;
    private TextView resetAllButton;

    private final List<SwatchView> wallpaperSwatches = new ArrayList<>();
    private final List<SwatchView> colorSwatches = new ArrayList<>();

    private boolean darkMode;
    private Role selectedRole = Role.CANVAS;
    private boolean linked = computeInitialLinked();
    private boolean showStock;
    private boolean updatingLinkedSwitch;
    private boolean updatingColorPicker;
    private Role builtPickerRole;
    private boolean builtPickerDarkMode;
    private Role syncedPickerRole;
    private boolean syncedPickerDarkMode;
    private Integer lastEmittedPickerColor;
    private boolean refreshPosted;

    private final Runnable refreshRunnable = () -> {
        refreshPosted = false;
        updateAll();
    };

    public ThemeEditorView(Context context) {
        super(context);
        boolean night = isNightMode(context);
        darkMode = night;

        int primary = resolveColor(context, android.R.attr.textColorPrimary);
        textColor = primary != 0 ? primary : (night ? Color.WHITE : Color.BLACK);
        int secondary = resolveColor(context, android.R.attr.textColorSecondary);
        secondaryColor = secondary != 0 ? secondary : textColor;
        int bg = resolveColor(context, android.R.attr.colorBackground);
        if (bg == 0) {
            bg = resolveColor(context, android.R.attr.windowBackground);
        }
        bgColor = bg != 0 ? bg : (night ? 0xFF0E1113 : Color.WHITE);
        dividerColor = ThemeColorMath.setAlphaComponent(
                ThemeColorMath.blendARGB(bgColor, textColor, DIVIDER_BLEND), 255);
        darkSurface = ThemeColorMath.calculateLuminance(bgColor) < DARK_LUMINANCE;
        surfaceColor = darkSurface
                ? ThemeColorMath.blendARGB(bgColor, Color.WHITE, 0.06f)
                : Color.WHITE;
        surfaceDividerColor = ThemeColorMath.setAlphaComponent(
                ThemeColorMath.blendARGB(surfaceColor, textColor, DIVIDER_BLEND), 255);

        setOrientation(VERTICAL);

        try {
            cardsView = new ThemeCardsView(
                    context, textColor, secondaryColor, dividerColor, darkMode, CHECKABLE_DELEGATE);
            addView(cardsView, lp(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            LinearLayout body = new LinearLayout(context);
            body.setOrientation(VERTICAL);
            body.setPaddingRelative(dp(context, 16), dp(context, 8), dp(context, 16), dp(context, 12));

            body.addView(createPreviewHeader(context), lp(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            preview = new ThemePreview(context);
            preview.setDarkMode(darkMode);
            preview.setShowStock(false);
            preview.setSelectedPart(selectedRole.part);
            preview.setOnPartClickListener(this::onPartClick);
            LinearLayout.LayoutParams previewParams = lp(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            previewParams.topMargin = dp(context, 8);
            body.addView(preview, previewParams);

            LinearLayout chipsGrid = createChipsGrid(context);
            LinearLayout.LayoutParams chipsParams = lp(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            chipsParams.topMargin = dp(context, 12);
            body.addView(chipsGrid, chipsParams);

            pickerPanel = createPickerPanel(context);
            LinearLayout.LayoutParams pickerParams = lp(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            pickerParams.topMargin = dp(context, 12);
            body.addView(pickerPanel, pickerParams);

            LinearLayout footer = createFooter(context);
            LinearLayout.LayoutParams footerParams = lp(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            footerParams.topMargin = dp(context, 8);
            body.addView(footer, footerParams);

            addView(body, lp(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            builtPickerRole = null;
            syncedPickerRole = null;
            lastEmittedPickerColor = null;
            updateAll();
        } catch (Exception ex) {
            Log.e(TAG, "ThemeEditorView build failure", ex);
        }
    }

    public static boolean isSupported() {
        return ThemePreview.isSupported();
    }

    public void refresh() {
        if (refreshPosted) {
            return;
        }
        refreshPosted = true;
        if (!post(refreshRunnable)) {
            refreshPosted = false;
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        showStock = false;
        if (preview != null) {
            preview.setShowStock(false);
        }
        removeCallbacks(refreshRunnable);
        refreshPosted = false;
        super.onDetachedFromWindow();
    }

    @SuppressLint("ClickableViewAccessibility")
    private LinearLayout createPreviewHeader(Context context) {
        LinearLayout header = new LinearLayout(context);
        header.setOrientation(HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView label = new TextView(context);
        label.setText(BinocularsMods.getString(context, "bin0culars_theme_preview_title"));
        label.setTextSize(13);
        label.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        label.setTextColor(textColor);
        label.setSingleLine(true);
        label.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        labelParams.setMarginEnd(dp(context, 8));
        header.addView(label, labelParams);

        FrameLayout compareWrapper = new FrameLayout(context);
        compareWrapper.setMinimumHeight(dp(context, 44));
        compareWrapper.setContentDescription(BinocularsMods.getString(context, "bin0culars_theme_compare"));
        comparePill = new TextView(context);
        comparePill.setText(BinocularsMods.getString(context, "bin0culars_theme_compare"));
        comparePill.setTextSize(12);
        comparePill.setSingleLine(true);
        comparePill.setEllipsize(TextUtils.TruncateAt.END);
        comparePill.setPadding(dp(context, 12), dp(context, 6), dp(context, 12), dp(context, 6));
        comparePill.setGravity(Gravity.CENTER);
        compareWrapper.addView(comparePill, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        compareWrapper.setOnTouchListener((v, event) -> {
            try {
                int action = event.getActionMasked();
                ViewParent parent = v.getParent();
                if (action == MotionEvent.ACTION_DOWN) {
                    if (parent != null) {
                        parent.requestDisallowInterceptTouchEvent(true);
                    }
                    setShowStock(true);
                    return true;
                }
                if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    if (parent != null) {
                        parent.requestDisallowInterceptTouchEvent(false);
                    }
                    setShowStock(false);
                    return true;
                }
            } catch (Exception ex) {
                Log.e(TAG, "compare touch failure", ex);
            }
            return false;
        });
        LinearLayout.LayoutParams compareParams = lp(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        compareParams.setMarginEnd(dp(context, 8));
        header.addView(compareWrapper, compareParams);

        LinearLayout switchTrack = new LinearLayout(context);
        switchTrack.setOrientation(HORIZONTAL);
        int pad4 = dp(context, 4);
        switchTrack.setPadding(pad4, pad4, pad4, pad4);
        switchTrack.setBackground(createRoundedBackground(
                context, 22, ThemeColorMath.setAlphaComponent(secondaryColor, TRACK_ALPHA)));

        lightButton = createSwitchOption(
                context, BinocularsMods.getString(context, "bin0culars_theme_preview_light"), false);
        darkButton = createSwitchOption(
                context, BinocularsMods.getString(context, "bin0culars_theme_preview_dark"), true);
        int switchHeight = dp(context, 36);
        switchTrack.addView(lightButton, lp(ViewGroup.LayoutParams.WRAP_CONTENT, switchHeight));
        switchTrack.addView(darkButton, lp(ViewGroup.LayoutParams.WRAP_CONTENT, switchHeight));
        header.addView(switchTrack, lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        return header;
    }

    private TextView createSwitchOption(Context context, String label, boolean dark) {
        TextView option = new TextView(context);
        option.setText(label);
        option.setTextSize(13);
        option.setGravity(Gravity.CENTER);
        option.setSingleLine(true);
        option.setEllipsize(TextUtils.TruncateAt.END);
        int pad12 = dp(context, 12);
        option.setPadding(pad12, 0, pad12, 0);
        option.setOnClickListener(v -> {
            try {
                setDarkMode(dark);
            } catch (Exception ex) {
                Log.e(TAG, "mode switch failure", ex);
            }
        });
        option.setAccessibilityDelegate(CHECKABLE_DELEGATE);
        return option;
    }

    private LinearLayout createChipsGrid(Context context) {
        chips.clear();
        LinearLayout grid = new LinearLayout(context);
        grid.setOrientation(VERTICAL);

        LinearLayout row1 = new LinearLayout(context);
        row1.setOrientation(HORIZONTAL);
        row1.addView(createChip(context, Role.CANVAS), chipLayoutParams(context, false));
        row1.addView(createChip(context, Role.BACKGROUND), chipLayoutParams(context, true));
        grid.addView(row1, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout row2 = new LinearLayout(context);
        row2.setOrientation(HORIZONTAL);
        row2.addView(createChip(context, Role.BOXES), chipLayoutParams(context, false));
        row2.addView(ThemePatch.isAccentSupported() ? createChip(context, Role.ACCENT) : new View(context),
                chipLayoutParams(context, true));
        LinearLayout.LayoutParams row2Params = lp(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        row2Params.topMargin = dp(context, 8);
        grid.addView(row2, row2Params);

        return grid;
    }

    private static LinearLayout.LayoutParams chipLayoutParams(Context context, boolean endColumn) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        if (endColumn) {
            params.setMarginStart(dp(context, 8));
        }
        return params;
    }

    private LinearLayout createChip(Context context, Role role) {
        LinearLayout chip = new LinearLayout(context);
        chip.setOrientation(HORIZONTAL);
        chip.setGravity(Gravity.CENTER_VERTICAL);
        chip.setMinimumHeight(dp(context, 56));
        chip.setPaddingRelative(dp(context, 12), dp(context, 8), dp(context, 12), dp(context, 8));
        chip.setClickable(true);
        chip.setFocusable(true);
        chip.setAccessibilityDelegate(CHECKABLE_DELEGATE);
        chip.setOnClickListener(v -> {
            try {
                selectRole(role);
            } catch (Exception ex) {
                Log.e(TAG, "chip click failure", ex);
            }
        });

        int dotSize = dp(context, 30);
        SwatchView dot = new SwatchView(context, dotSize, dotSize);
        chip.addView(dot, lp(dotSize, dotSize));

        LinearLayout textCol = new LinearLayout(context);
        textCol.setOrientation(VERTICAL);
        LinearLayout.LayoutParams textColParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        textColParams.setMarginStart(dp(context, 10));

        TextView title = new TextView(context);
        title.setText(role.title(context));
        title.setTextSize(13);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        title.setMaxLines(2);
        title.setEllipsize(TextUtils.TruncateAt.END);
        textCol.addView(title, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView subtitle = new TextView(context);
        subtitle.setTextSize(12);
        subtitle.setSingleLine(true);
        subtitle.setEllipsize(TextUtils.TruncateAt.END);
        textCol.addView(subtitle, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        chip.addView(textCol, textColParams);
        chips.put(role, new ChipViews(chip, dot, title, subtitle));
        return chip;
    }

    @SuppressLint("ClickableViewAccessibility")
    private LinearLayout createPickerPanel(Context context) {
        LinearLayout panel = new LinearLayout(context);
        panel.setOrientation(VERTICAL);
        int pad16 = dp(context, 16);
        panel.setPadding(pad16, pad16, pad16, pad16);

        LinearLayout header = new LinearLayout(context);
        header.setOrientation(HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout titleCol = new LinearLayout(context);
        titleCol.setOrientation(VERTICAL);
        pickerTitle = new TextView(context);
        pickerTitle.setTextSize(15);
        pickerTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        titleCol.addView(pickerTitle, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        pickerHint = new TextView(context);
        pickerHint.setTextSize(12);
        LinearLayout.LayoutParams hintParams = lp(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hintParams.topMargin = dp(context, 2);
        titleCol.addView(pickerHint, hintParams);

        LinearLayout.LayoutParams titleColParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        titleColParams.setMarginEnd(dp(context, 8));
        header.addView(titleCol, titleColParams);

        resetRoleButton = new FrameLayout(context);
        int minTouch = dp(context, 44);
        resetRoleButton.setMinimumHeight(minTouch);
        resetRoleButton.setMinimumWidth(minTouch);
        resetRoleButton.setClickable(true);
        resetRoleButton.setFocusable(true);
        resetRoleButton.setOnClickListener(v -> resetSelectedRole());

        resetRoleLabel = new TextView(context);
        resetRoleLabel.setText(BinocularsMods.getString(context, "bin0culars_theme_picker_reset"));
        resetRoleLabel.setTextSize(12);
        resetRoleLabel.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        resetRoleLabel.setPadding(dp(context, 12), dp(context, 6), dp(context, 12), dp(context, 6));
        resetRoleLabel.setSingleLine(true);
        resetRoleButton.addView(resetRoleLabel, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        header.addView(resetRoleButton, lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        panel.addView(header, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        linkedRow = new LinearLayout(context);
        linkedRow.setOrientation(HORIZONTAL);
        linkedRow.setGravity(Gravity.CENTER_VERTICAL);
        linkedRow.setMinimumHeight(minTouch);
        linkedRow.setClickable(true);
        linkedRow.setFocusable(true);

        linkedLabel = new TextView(context);
        linkedLabel.setText(BinocularsMods.getString(context, "bin0culars_theme_picker_linked"));
        linkedLabel.setTextSize(14);
        LinearLayout.LayoutParams linkedLabelParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        linkedLabelParams.setMarginEnd(dp(context, 12));
        linkedRow.addView(linkedLabel, linkedLabelParams);

        linkedSwitch = new Switch(context);
        linkedSwitch.setShowText(false);
        linkedSwitch.setFocusable(false);
        linkedSwitch.setClickable(false);
        linkedRow.addView(linkedSwitch, lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        linkedRow.setOnClickListener(v -> {
            try {
                if (!updatingLinkedSwitch) {
                    linked = !linked;
                    updateAll();
                }
            } catch (Exception ex) {
                Log.e(TAG, "linked switch failure", ex);
            }
        });
        panel.addView(linkedRow, panelSectionParams(context));

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            wallpaperHeader = createSectionHeader(context, "bin0culars_theme_picker_wallpaper");
            panel.addView(wallpaperHeader, panelSectionParams(context));
            wallpaperRow = new LinearLayout(context);
            panel.addView(wrapHorizontalScroll(context, wallpaperRow), scrollParams(context));
        }

        colorsHeader = createSectionHeader(context, "bin0culars_theme_picker_colors");
        panel.addView(colorsHeader, panelSectionParams(context));
        colorsRow = new LinearLayout(context);
        panel.addView(wrapHorizontalScroll(context, colorsRow), scrollParams(context));

        colorPicker = new ThemeColorPickerView(context);
        colorPicker.setVisibility(View.GONE);
        colorPicker.setOnTouchListener((v, event) -> {
            ViewParent parent = v.getParent();
            int action = event.getActionMasked();
            if (parent != null) {
                if (action == MotionEvent.ACTION_DOWN) {
                    parent.requestDisallowInterceptTouchEvent(true);
                } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    parent.requestDisallowInterceptTouchEvent(false);
                }
            }
            return false;
        });
        colorPicker.setOnColorChangedListener(this::onInlineColorChanged);
        panel.addView(colorPicker, panelSectionParams(context));

        readabilityStrip = new TextView(context);
        readabilityStrip.setTextSize(12);
        readabilityStrip.setPadding(dp(context, 12), dp(context, 10), dp(context, 12), dp(context, 10));
        panel.addView(readabilityStrip, panelSectionParams(context));

        return panel;
    }

    private static TextView createSectionHeader(Context context, String stringKey) {
        TextView header = new TextView(context);
        header.setText(BinocularsMods.getString(context, stringKey));
        header.setTextSize(12);
        header.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        return header;
    }

    private static HorizontalScrollView wrapHorizontalScroll(Context context, LinearLayout row) {
        row.setOrientation(HORIZONTAL);
        HorizontalScrollView scroll = new HorizontalScrollView(context);
        scroll.setHorizontalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        scroll.addView(row, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return scroll;
    }

    private static LinearLayout.LayoutParams scrollParams(Context context) {
        LinearLayout.LayoutParams params = lp(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(context, 8);
        return params;
    }

    private static LinearLayout.LayoutParams panelSectionParams(Context context) {
        LinearLayout.LayoutParams params = lp(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(context, 14);
        return params;
    }

    private LinearLayout createFooter(Context context) {
        LinearLayout footer = new LinearLayout(context);
        footer.setOrientation(HORIZONTAL);
        footer.setGravity(Gravity.CENTER_VERTICAL);

        resetAllButton = new TextView(context);
        resetAllButton.setText(BinocularsMods.getString(context, "bin0culars_theme_reset_all"));
        resetAllButton.setTextSize(14);
        resetAllButton.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        resetAllButton.setMinimumHeight(dp(context, 44));
        resetAllButton.setGravity(Gravity.CENTER_VERTICAL);
        resetAllButton.setPaddingRelative(dp(context, 8), 0, dp(context, 8), 0);
        resetAllButton.setClickable(true);
        resetAllButton.setFocusable(true);
        resetAllButton.setOnClickListener(v -> confirmResetAll());
        footer.addView(resetAllButton, lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        return footer;
    }

    private void setShowStock(boolean stock) {
        if (this.showStock == stock) {
            return;
        }
        this.showStock = stock;
        if (preview != null) {
            preview.setShowStock(stock);
        }
        updateComparePill();
    }

    private void setDarkMode(boolean dark) {
        if (darkMode == dark) {
            return;
        }
        darkMode = dark;
        if (cardsView != null) {
            cardsView.setDarkMode(dark);
        }
        if (preview != null) {
            preview.setDarkMode(dark);
        }
        updateAll();
    }

    private void selectRole(Role role) {
        if (role == Role.ACCENT && !ThemePatch.isAccentSupported()) {
            return;
        }
        selectedRole = role;
        if (preview != null) {
            preview.setSelectedPart(role.part);
        }
        updateAll();
    }

    private void updateAll() {
        try {
            if (cardsView != null) {
                cardsView.refresh();
            }
            if (preview != null) {
                preview.refresh();
                preview.setSelectedPart(selectedRole.part);
            }
            updateSwitchState();
            updateComparePill();
            updateChips();
            updatePickerPanel();
            updateFooter();
        } catch (Exception ex) {
            Log.e(TAG, "updateAll failure", ex);
        }
    }

    private void updateComparePill() {
        if (comparePill == null) {
            return;
        }
        Context context = getContext();
        String key = showStock ? "bin0culars_theme_compare_active" : "bin0culars_theme_compare";
        comparePill.setText(BinocularsMods.getString(context, key));
        if (showStock) {
            comparePill.setTextColor(bgColor);
            comparePill.setBackground(createRoundedBackground(context, 18, textColor));
        } else {
            comparePill.setTextColor(textColor);
            comparePill.setBackground(createBorderedBackground(context, 18, Color.TRANSPARENT, 1, dividerColor));
        }
    }

    private void updateSwitchState() {
        if (lightButton == null || darkButton == null) {
            return;
        }
        updateSwitchOption(lightButton, !darkMode);
        updateSwitchOption(darkButton, darkMode);
    }

    private void updateSwitchOption(TextView option, boolean selected) {
        option.setSelected(selected);
        option.setTextColor(selected ? bgColor : secondaryColor);
        option.setTypeface(selected ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        option.setBackground(selected ? createRoundedBackground(getContext(), 18, textColor) : null);
    }

    private void updateChips() {
        if (preview == null || chips.isEmpty()) {
            return;
        }
        Context context = getContext();

        for (Map.Entry<Role, ChipViews> entry : chips.entrySet()) {
            Role role = entry.getKey();
            ChipViews views = entry.getValue();
            boolean selected = role == selectedRole;

            views.container.setSelected(selected);
            views.container.setBackground(createBorderedBackground(
                    context, 14, surfaceColor, selected ? 2 : 1, selected ? textColor : surfaceDividerColor));
            views.title.setTextColor(textColor);
            views.subtitle.setTextColor(secondaryColor);

            if (isRoleDefault(role, darkMode)) {
                views.dot.setDefaultRing(surfaceDividerColor);
            } else {
                int partColor = preview.getPartColor(role.part);
                views.dot.setColorFill(partColor,
                        isCloseToSurface(partColor, surfaceColor) ? surfaceDividerColor : Color.TRANSPARENT);
            }
            views.subtitle.setText(getRoleChoiceText(context, role, darkMode));
        }
    }

    private void updatePickerPanel() {
        if (pickerPanel == null || preview == null) {
            return;
        }
        Context context = getContext();

        pickerPanel.setBackground(createBorderedBackground(context, 14, surfaceColor, 1, surfaceDividerColor));

        String roleName = selectedRole.title(context);
        if (pickerTitle != null) {
            String titleKey = (selectedRole == Role.ACCENT || linked)
                    ? "bin0culars_theme_picker_both"
                    : (darkMode ? "bin0culars_theme_picker_dark" : "bin0culars_theme_picker_light");
            String format = BinocularsMods.getString(context, titleKey);
            pickerTitle.setText(format.isEmpty() ? roleName : String.format(Locale.getDefault(), format, roleName));
            pickerTitle.setTextColor(textColor);
        }

        if (pickerHint != null) {
            pickerHint.setText(selectedRole.hint(context));
            pickerHint.setTextColor(secondaryColor);
        }

        if (resetRoleButton != null && resetRoleLabel != null) {
            boolean alreadyDefault = isResetButtonDisabled();
            resetRoleButton.setEnabled(!alreadyDefault);
            resetRoleButton.setAlpha(alreadyDefault ? 0.45f : 1f);
            resetRoleLabel.setTextColor(textColor);
            resetRoleLabel.setBackground(
                    createBorderedBackground(context, 18, Color.TRANSPARENT, 1, surfaceDividerColor));
        }

        if (linkedRow != null && linkedSwitch != null && linkedLabel != null) {
            linkedRow.setVisibility(selectedRole == Role.ACCENT ? View.GONE : View.VISIBLE);
            linkedLabel.setTextColor(textColor);
            updatingLinkedSwitch = true;
            linkedSwitch.setChecked(linked);
            updatingLinkedSwitch = false;
            styleInlineSwitch(linkedSwitch);
        }

        if (wallpaperHeader != null) {
            wallpaperHeader.setTextColor(secondaryColor);
        }
        if (colorsHeader != null) {
            colorsHeader.setTextColor(secondaryColor);
        }

        List<Swatch> wpSwatches = wallpaperRow != null ? buildSwatches(context, true) : new ArrayList<>();
        List<Swatch> colSwatches = colorsRow != null ? buildSwatches(context, false) : new ArrayList<>();

        if (builtPickerRole != selectedRole || builtPickerDarkMode != darkMode) {
            if (wallpaperRow != null) {
                rebuildSwatchRow(context, wallpaperRow, wallpaperSwatches, wpSwatches);
            }
            if (colorsRow != null) {
                rebuildSwatchRow(context, colorsRow, colorSwatches, colSwatches);
            }
            builtPickerRole = selectedRole;
            builtPickerDarkMode = darkMode;
        }
        updateSwatchRow(wallpaperSwatches, wpSwatches);
        updateSwatchRow(colorSwatches, colSwatches);
        updateInlineColorPicker(context);
        updateReadabilityStrip(context);
    }

    private List<Swatch> buildSwatches(Context context, boolean wallpaper) {
        List<Swatch> list = new ArrayList<>();
        if (selectedRole == Role.ACCENT) {
            ThemeAccent current = ThemePatch.getAccent();
            if (wallpaper) {
                for (ThemeAccent accent : ThemeAccent.values()) {
                    if (accent.isMaterialYou() && accent.isAvailable()) {
                        list.add(accentSwatch(context, accent, accent == current));
                    }
                }
            } else {
                list.add(accentSwatch(context, ThemeAccent.APP_DEFAULT, current == ThemeAccent.APP_DEFAULT));
                for (ThemeAccent accent : ThemeAccent.values()) {
                    if (accent != ThemeAccent.APP_DEFAULT && !accent.isMaterialYou()
                            && accent != ThemeAccent.CUSTOM && accent.isAvailable()) {
                        list.add(accentSwatch(context, accent, accent == current));
                    }
                }
                list.add(accentSwatch(context, ThemeAccent.CUSTOM, current == ThemeAccent.CUSTOM));
            }
            return list;
        }

        String key = selectedRole.settingKey(darkMode);
        ThemeBackground current = ThemePatch.getBackgroundSetting(key);
        if (!current.isAvailable(darkMode)) {
            current = ThemeBackground.APP_DEFAULT;
        }
        if (wallpaper) {
            for (ThemeBackground bg : ThemeBackground.values()) {
                if (bg.isMaterialYou() && bg.isAvailable(darkMode)) {
                    list.add(backgroundSwatch(context, bg, bg == current, key));
                }
            }
        } else {
            list.add(backgroundSwatch(context, ThemeBackground.APP_DEFAULT,
                    current == ThemeBackground.APP_DEFAULT, key));
            for (ThemeBackground bg : ThemeBackground.values()) {
                if (bg != ThemeBackground.APP_DEFAULT && !bg.isMaterialYou()
                        && bg != ThemeBackground.CUSTOM && bg.isAvailable(darkMode)) {
                    list.add(backgroundSwatch(context, bg, bg == current, key));
                }
            }
            list.add(backgroundSwatch(context, ThemeBackground.CUSTOM,
                    current == ThemeBackground.CUSTOM, key));
        }
        return list;
    }

    private Swatch backgroundSwatch(Context context, ThemeBackground bg, boolean selected, String key) {
        SwatchView.Mode mode = swatchMode(bg == ThemeBackground.APP_DEFAULT, bg == ThemeBackground.CUSTOM);
        int color = mode == SwatchView.Mode.SOLID ? bg.getColor(context, darkMode, key) : 0;
        if (mode == SwatchView.Mode.SOLID && selectedRole == Role.BOXES) {
            color = ThemePreview.getSecondarySwatchColor(color, darkMode);
        }
        return new Swatch(getBackgroundEntryName(context, key, bg), color, selected, mode,
                () -> {
                    saveRole(selectedRole, bg);
                    updateAll();
                });
    }

    private Swatch accentSwatch(Context context, ThemeAccent accent, boolean selected) {
        SwatchView.Mode mode = swatchMode(accent == ThemeAccent.APP_DEFAULT, accent == ThemeAccent.CUSTOM);
        int color = mode == SwatchView.Mode.SOLID ? accent.getColor(context) : 0;
        return new Swatch(getAccentEntryName(context, accent), color, selected, mode,
                () -> {
                    saveAccent(accent);
                    updateAll();
                });
    }

    private static SwatchView.Mode swatchMode(boolean isDefault, boolean isCustom) {
        if (isDefault) {
            return SwatchView.Mode.DEFAULT_RING;
        }
        return isCustom ? SwatchView.Mode.RAINBOW_RING : SwatchView.Mode.SOLID;
    }

    private static void rebuildSwatchRow(Context context, LinearLayout row,
                                         List<SwatchView> target, List<Swatch> swatches) {
        row.removeAllViews();
        target.clear();
        int size = dp(context, 44);
        int diameter = dp(context, 34);
        int gap = dp(context, 10);
        for (Swatch swatch : swatches) {
            SwatchView view = new SwatchView(context, size, diameter);
            view.setContentDescription(swatch.label);
            view.setClickable(true);
            view.setFocusable(true);
            view.setAccessibilityDelegate(CHECKABLE_DELEGATE);
            view.setOnClickListener(v -> {
                try {
                    swatch.onClick.run();
                } catch (Exception ex) {
                    Log.e(TAG, "swatch click failure", ex);
                }
            });
            LinearLayout.LayoutParams params = lp(size, size);
            if (!target.isEmpty()) {
                params.setMarginStart(gap);
            }
            row.addView(view, params);
            target.add(view);
        }
    }

    private void updateSwatchRow(List<SwatchView> views, List<Swatch> swatches) {
        int count = Math.min(views.size(), swatches.size());
        for (int i = 0; i < count; i++) {
            SwatchView view = views.get(i);
            Swatch swatch = swatches.get(i);
            view.setSelected(swatch.selected);
            view.setSelectionState(swatch.selected, textColor);
            switch (swatch.mode) {
                case DEFAULT_RING:
                    view.setDefaultRing(surfaceDividerColor);
                    break;
                case RAINBOW_RING:
                    view.setRainbowRing();
                    break;
                case SOLID:
                    view.setColorFill(swatch.color,
                            isCloseToSurface(swatch.color, surfaceColor) ? surfaceDividerColor : Color.TRANSPARENT);
                    break;
                default:
                    break;
            }
        }
    }

    private void updateInlineColorPicker(Context context) {
        if (colorPicker == null) {
            return;
        }
        boolean isCustom;
        int color;
        if (selectedRole == Role.ACCENT) {
            isCustom = ThemePatch.getAccent() == ThemeAccent.CUSTOM;
            color = ThemeAccent.CUSTOM.getColor(context);
        } else {
            String key = selectedRole.settingKey(darkMode);
            isCustom = ThemePatch.getBackgroundSetting(key) == ThemeBackground.CUSTOM;
            color = ThemeBackground.CUSTOM.getColor(context, darkMode, key);
        }

        colorPicker.setVisibility(isCustom ? View.VISIBLE : View.GONE);
        if (!isCustom) {
            syncedPickerRole = null;
            lastEmittedPickerColor = null;
            return;
        }

        boolean roleOrModeChanged = syncedPickerRole != selectedRole || syncedPickerDarkMode != darkMode;
        boolean savedDiffersFromEmitted = lastEmittedPickerColor == null || lastEmittedPickerColor != color;
        if (roleOrModeChanged || savedDiffersFromEmitted) {
            updatingColorPicker = true;
            try {
                colorPicker.setColor(color);
            } finally {
                updatingColorPicker = false;
            }
            syncedPickerRole = selectedRole;
            syncedPickerDarkMode = darkMode;
            lastEmittedPickerColor = color;
        }
    }

    private void updateReadabilityStrip(Context context) {
        if (readabilityStrip == null || preview == null) {
            return;
        }
        double contrast;
        if (selectedRole == Role.ACCENT) {
            int accentColor = preview.getPartColor(Part.ACCENT) | 0xFF000000;
            int backgroundColor = preview.getPartColor(Part.BACKGROUND) | 0xFF000000;
            contrast = ThemeColorMath.calculateContrast(accentColor, backgroundColor);
        } else {
            int roleColor = getSelectedRoleRawColor(context) | 0xFF000000;
            int fg = ThemeColorMath.calculateLuminance(roleColor) < DARK_LUMINANCE
                    ? Color.WHITE
                    : Color.BLACK;
            contrast = ThemeColorMath.calculateContrast(fg, roleColor);
        }

        boolean good = contrast >= MIN_CONTRAST;
        String ratio = String.format(Locale.getDefault(), "%.1f", contrast);
        String key = good
                ? "bin0culars_theme_contrast_good"
                : (selectedRole == Role.ACCENT
                ? "bin0culars_theme_contrast_bad_accent"
                : "bin0culars_theme_contrast_bad");

        int stripBg;
        int stripFg;
        if (good) {
            stripBg = darkSurface ? ThemeColorMath.blendARGB(surfaceColor, 0xFF4CAF50, 0.18f) : 0xFFE8F5E9;
            stripFg = darkSurface ? 0xFF81C784 : 0xFF1B5E20;
        } else {
            stripBg = darkSurface ? ThemeColorMath.blendARGB(surfaceColor, 0xFFF44336, 0.18f) : 0xFFFDECEA;
            stripFg = darkSurface ? 0xFFE57373 : 0xFFB71C1C;
        }

        readabilityStrip.setBackground(createRoundedBackground(context, 10, stripBg));
        String format = BinocularsMods.getString(context, key);
        readabilityStrip.setText(format.isEmpty() ? ratio : String.format(Locale.getDefault(), format, ratio));
        readabilityStrip.setTextColor(stripFg);
    }

    private int getSelectedRoleRawColor(Context context) {
        if (preview == null) {
            return Color.BLACK;
        }
        String key = selectedRole.settingKey(darkMode);
        ThemeBackground bg = ThemePatch.getBackgroundSetting(key);
        if (bg == ThemeBackground.APP_DEFAULT || !bg.isAvailable(darkMode)) {
            return preview.getPartColor(selectedRole.part);
        }
        return bg.getColor(context, darkMode, key);
    }

    private void updateFooter() {
        if (resetAllButton != null) {
            resetAllButton.setTextColor(darkSurface ? 0xFFF28B82 : 0xFFC62828);
        }
    }

    private void saveRole(Role role, ThemeBackground value) {
        boolean changed = false;
        String previewKey = role.settingKey(darkMode);
        if (ThemePatch.getBackgroundSetting(previewKey) != value) {
            BinocularsMods.putStoredString(previewKey, value.name().toLowerCase(Locale.ROOT));
            changed = true;
        }
        if (linked) {
            String otherKey = role.settingKey(!darkMode);
            ThemeBackground otherValue = (!darkMode || value != ThemeBackground.PURE_BLACK)
                    ? value
                    : ThemeBackground.APP_DEFAULT;
            if (ThemePatch.getBackgroundSetting(otherKey) != otherValue) {
                BinocularsMods.putStoredString(otherKey, otherValue.name().toLowerCase(Locale.ROOT));
                changed = true;
            }
            if (value == ThemeBackground.CUSTOM) {
                int currentColor = ThemeBackground.CUSTOM.getColor(getContext(), darkMode, previewKey);
                if (saveCustomColors(role, currentColor)) {
                    changed = true;
                }
            }
        }
        if (changed) {
            BinocularsMods.notifyChanged(previewKey);
        }
    }

    private static void saveAccent(ThemeAccent value) {
        if (ThemePatch.getAccent() != value) {
            BinocularsMods.putStoredString(ThemePatch.KEY_ACCENT, value.name().toLowerCase(Locale.ROOT));
            BinocularsMods.notifyChanged(ThemePatch.KEY_ACCENT);
        }
    }

    private void saveCustom(Role role, int color) {
        if (saveCustomColors(role, color)) {
            BinocularsMods.notifyChanged(role.settingKey(darkMode));
        }
    }

    private boolean saveCustomColors(Role role, int color) {
        String hex = ThemeColorPickerView.getColorString(color, false);
        if (role == Role.ACCENT) {
            if (!hex.equalsIgnoreCase(BinocularsMods.getChoiceText(ThemePatch.KEY_ACCENT))) {
                BinocularsMods.putStoredString(ThemePatch.KEY_ACCENT + "_text", hex);
                return true;
            }
            return false;
        }

        boolean changed = false;
        String previewKey = role.settingKey(darkMode);
        if (!hex.equalsIgnoreCase(BinocularsMods.getChoiceText(previewKey))) {
            BinocularsMods.putStoredString(previewKey + "_text", hex);
            changed = true;
        }
        if (linked) {
            float[] hsl = new float[3];
            ThemeColorMath.colorToHSL(color | 0xFF000000, hsl);
            hsl[2] = 1f - hsl[2];
            String mirroredHex = ThemeColorPickerView.getColorString(ThemeColorMath.HSLToColor(hsl), false);
            String otherKey = role.settingKey(!darkMode);
            if (!mirroredHex.equalsIgnoreCase(BinocularsMods.getChoiceText(otherKey))) {
                BinocularsMods.putStoredString(otherKey + "_text", mirroredHex);
                changed = true;
            }
            if (ThemePatch.getBackgroundSetting(otherKey) != ThemeBackground.CUSTOM) {
                BinocularsMods.putStoredString(otherKey, ThemeBackground.CUSTOM.name().toLowerCase(Locale.ROOT));
                changed = true;
            }
        }
        return changed;
    }

    private void onInlineColorChanged(int color) {
        if (updatingColorPicker) {
            return;
        }
        try {
            lastEmittedPickerColor = color | 0xFF000000;
            saveCustom(selectedRole, color);
        } catch (Exception ex) {
            Log.e(TAG, "onInlineColorChanged failure", ex);
        }
    }

    private void resetSelectedRole() {
        try {
            if (selectedRole == Role.ACCENT) {
                saveAccent(ThemeAccent.APP_DEFAULT);
            } else {
                saveRole(selectedRole, ThemeBackground.APP_DEFAULT);
            }
            updateAll();
        } catch (Exception ex) {
            Log.e(TAG, "resetSelectedRole failure", ex);
        }
    }

    private void confirmResetAll() {
        try {
            Context context = getContext();
            new AlertDialog.Builder(context)
                    .setTitle(BinocularsMods.getString(context, "bin0culars_theme_reset_all_title"))
                    .setMessage(BinocularsMods.getString(context, "bin0culars_theme_reset_all_message"))
                    .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                        try {
                            if (!ThemeColorPreset.REDDIT.matches()) {
                                ThemeColorPreset.REDDIT.apply();
                                BinocularsMods.notifyChanged(ThemePatch.KEY_DARK);
                            }
                            updateAll();
                        } catch (Exception ex) {
                            Log.e(TAG, "resetAll failure", ex);
                        }
                    })
                    .setNegativeButton(android.R.string.cancel, null)
                    .show();
        } catch (Exception ex) {
            Log.e(TAG, "confirmResetAll failure", ex);
        }
    }

    private void onPartClick(Part part, boolean dark) {
        try {
            switch (part) {
                case BACKGROUND:
                    selectRole(Role.BACKGROUND);
                    break;
                case CANVAS:
                    selectRole(Role.CANVAS);
                    break;
                case BOXES:
                    selectRole(Role.BOXES);
                    break;
                case ACCENT:
                    if (ThemePatch.isAccentSupported()) {
                        selectRole(Role.ACCENT);
                    } else if (preview != null) {
                        preview.setSelectedPart(selectedRole.part);
                    }
                    break;
                case LOGO:
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        BinocularsMods.openSetting(ThemePatch.KEY_LOGO);
                    }
                    if (preview != null) {
                        preview.setSelectedPart(selectedRole.part);
                    }
                    break;
                case INDENT:
                    if (BinocularsMods.hasSetting(KEY_INDENT_COLORS)) {
                        showIndentDialog();
                    } else if (preview != null) {
                        preview.setSelectedPart(selectedRole.part);
                    }
                    break;
                default:
                    break;
            }
        } catch (Exception ex) {
            Log.e(TAG, "onPartClick failure", ex);
        }
    }

    private void showIndentDialog() {
        Context context = getContext();
        CharSequence[] labels = new CharSequence[INDENT_VALUES.length + 1];
        labels[0] = BinocularsMods.getString(context, "bin0culars_theme_preview_indent_off");
        for (int i = 0; i < INDENT_VALUES.length; i++) {
            labels[i + 1] = BinocularsMods.getString(context, INDENT_LABEL_KEYS[i]);
        }

        int checked = 0;
        if (BinocularsMods.isEnabled(KEY_INDENT_COLORS)) {
            String current = BinocularsMods.getChoice(KEY_INDENT_PALETTE);
            checked = 1;
            for (int i = 0; i < INDENT_VALUES.length; i++) {
                if (INDENT_VALUES[i].equals(current)) {
                    checked = i + 1;
                    break;
                }
            }
        }

        String title = BinocularsMods.getString(context, "bin0culars_comment_line_colors_title");
        AlertDialog dialog = new AlertDialog.Builder(context)
                .setTitle(title)
                .setSingleChoiceItems(labels, checked, (d, which) -> {
                    try {
                        if (which == 0) {
                            BinocularsMods.setEnabled(KEY_INDENT_COLORS, false);
                        } else {
                            BinocularsMods.putStoredString(KEY_INDENT_PALETTE, INDENT_VALUES[which - 1]);
                            BinocularsMods.setEnabled(KEY_INDENT_COLORS, true);
                        }
                        refresh();
                    } catch (Exception ex) {
                        Log.e(TAG, "indent selection failure", ex);
                    }
                    d.dismiss();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .create();
        dialog.setOnDismissListener(d -> {
            if (preview != null) {
                preview.setSelectedPart(selectedRole.part);
            }
        });
        dialog.show();
    }

    private boolean isResetButtonDisabled() {
        if (selectedRole == Role.ACCENT || !linked) {
            return isRoleDefault(selectedRole, darkMode);
        }
        return isRoleDefault(selectedRole, false) && isRoleDefault(selectedRole, true);
    }

    private static boolean isRoleDefault(Role role, boolean dark) {
        if (role == Role.ACCENT) {
            return ThemePatch.getAccent() == ThemeAccent.APP_DEFAULT;
        }
        ThemeBackground bg = ThemePatch.getBackgroundSetting(role.settingKey(dark));
        return bg == ThemeBackground.APP_DEFAULT || !bg.isAvailable(dark);
    }

    private static boolean computeInitialLinked() {
        return sameChoice(
                ThemePatch.getBackgroundSetting(ThemePatch.KEY_LIGHT),
                ThemePatch.getBackgroundSetting(ThemePatch.KEY_DARK))
                && sameChoice(
                ThemePatch.getBackgroundSetting(ThemePatch.KEY_LIGHT_CANVAS),
                ThemePatch.getBackgroundSetting(ThemePatch.KEY_DARK_CANVAS))
                && sameChoice(
                ThemePatch.getBackgroundSetting(ThemePatch.KEY_LIGHT_SECONDARY),
                ThemePatch.getBackgroundSetting(ThemePatch.KEY_DARK_SECONDARY));
    }

    private static boolean sameChoice(ThemeBackground light, ThemeBackground dark) {
        return light == dark || (light == ThemeBackground.APP_DEFAULT && dark == ThemeBackground.PURE_BLACK);
    }

    private static String getRoleChoiceText(Context context, Role role, boolean dark) {
        if (role == Role.ACCENT) {
            ThemeAccent accent = ThemePatch.getAccent();
            if (accent == ThemeAccent.CUSTOM) {
                String hex = ThemeColorPickerView.getColorString(accent.getColor(context), false);
                return formatCustomValue(context, hex);
            }
            return getAccentEntryName(context, accent);
        }
        String key = role.settingKey(dark);
        ThemeBackground bg = ThemePatch.getBackgroundSetting(key);
        if (!bg.isAvailable(dark)) {
            bg = ThemeBackground.APP_DEFAULT;
        }
        if (bg == ThemeBackground.CUSTOM) {
            String hex = ThemeColorPickerView.getColorString(bg.getColor(context, dark, key), false);
            return formatCustomValue(context, hex);
        }
        return getBackgroundEntryName(context, key, bg);
    }

    private static String formatCustomValue(Context context, String hex) {
        String format = BinocularsMods.getString(context, "bin0culars_theme_picker_custom_value");
        return format.isEmpty() ? hex : String.format(Locale.getDefault(), format, hex);
    }

    private static String getBackgroundEntryName(Context context, String key, ThemeBackground background) {
        if (background == ThemeBackground.APP_DEFAULT) {
            return BinocularsMods.getString(context, "bin0culars_theme_picker_default");
        }
        if (background == ThemeBackground.CUSTOM) {
            return BinocularsMods.getString(context, "bin0culars_theme_picker_custom");
        }
        String value = background.name().toLowerCase(Locale.ROOT);
        String label = BinocularsMods.getString(context, "bin0culars_" + key + "_choice_" + value);
        return label.isEmpty() ? value : label;
    }

    private static String getAccentEntryName(Context context, ThemeAccent accent) {
        if (accent == ThemeAccent.APP_DEFAULT) {
            return BinocularsMods.getString(context, "bin0culars_theme_picker_default");
        }
        if (accent == ThemeAccent.CUSTOM) {
            return BinocularsMods.getString(context, "bin0culars_theme_picker_custom");
        }
        String value = accent.name().toLowerCase(Locale.ROOT);
        String label = BinocularsMods.getString(context, "bin0culars_" + ThemePatch.KEY_ACCENT + "_choice_" + value);
        return label.isEmpty() ? value : label;
    }

    private void styleInlineSwitch(Switch toggle) {
        int[][] states = {{android.R.attr.state_checked}, {}};
        toggle.setThumbTintList(new ColorStateList(states, new int[]{bgColor, secondaryColor}));
        toggle.setTrackTintList(new ColorStateList(states, new int[]{textColor, surfaceDividerColor}));
    }

    private static boolean isCloseToSurface(int color, int surface) {
        return ThemeColorMath.calculateContrast(color | 0xFF000000, surface | 0xFF000000) < 1.15;
    }

    private static LinearLayout.LayoutParams lp(int width, int height) {
        return new LinearLayout.LayoutParams(width, height);
    }

    private static GradientDrawable createRoundedBackground(Context context, int radiusDp, int fillColor) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setCornerRadius(dp(context, radiusDp));
        drawable.setColor(fillColor);
        return drawable;
    }

    private static GradientDrawable createBorderedBackground(
            Context context, int radiusDp, int fillColor, int strokeDp, int strokeColor) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setCornerRadius(dp(context, radiusDp));
        drawable.setColor(fillColor);
        drawable.setStroke(dp(context, strokeDp), strokeColor);
        return drawable;
    }

    private static boolean isNightMode(Context context) {
        return (context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    private static int resolveColor(Context context, int attr) {
        TypedValue typedValue = new TypedValue();
        if (context.getTheme().resolveAttribute(attr, typedValue, true)) {
            if (typedValue.type >= TypedValue.TYPE_FIRST_COLOR_INT
                    && typedValue.type <= TypedValue.TYPE_LAST_COLOR_INT) {
                return typedValue.data;
            }
            if (typedValue.resourceId != 0) {
                try {
                    return context.getColor(typedValue.resourceId);
                } catch (Throwable ignored) {
                }
            }
        }
        return 0;
    }

    private static int dp(Context context, float value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                value,
                context.getResources().getDisplayMetrics()));
    }

    private static final class SwatchView extends View {
        enum Mode {
            SOLID,
            DEFAULT_RING,
            RAINBOW_RING
        }

        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        private final float circleDiameter;
        private final float selectStrokeWidth;
        private final float defaultOuterStrokeWidth;
        private final float defaultInnerStrokeWidth;
        private final float rainbowStrokeWidth;

        private Mode mode = Mode.SOLID;
        private int fillColor;
        private int outlineColor;
        private boolean showSelectionRing;
        private int selectionColor;
        private SweepGradient rainbowGradient;

        SwatchView(Context context, int sizePx, int circleDiameterPx) {
            super(context);
            this.circleDiameter = circleDiameterPx;
            selectStrokeWidth = dp(context, 2f);
            defaultOuterStrokeWidth = dp(context, 1f);
            defaultInnerStrokeWidth = dp(context, 2f);
            rainbowStrokeWidth = dp(context, 5f);
            strokePaint.setStyle(Paint.Style.STROKE);
            setMinimumWidth(sizePx);
            setMinimumHeight(sizePx);
        }

        void setSelectionState(boolean selected, int selectionColor) {
            this.showSelectionRing = selected;
            this.selectionColor = selectionColor;
            invalidate();
        }

        void setColorFill(int fillColor, int outlineColor) {
            this.mode = Mode.SOLID;
            this.fillColor = fillColor;
            this.outlineColor = outlineColor;
            invalidate();
        }

        void setDefaultRing(int outerGreyColor) {
            this.mode = Mode.DEFAULT_RING;
            this.outlineColor = outerGreyColor == Color.TRANSPARENT ? DEFAULT_RING_GREY : outerGreyColor;
            invalidate();
        }

        void setRainbowRing() {
            this.mode = Mode.RAINBOW_RING;
            invalidate();
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            if (w > 0 && h > 0) {
                rainbowGradient = new SweepGradient(w / 2f, h / 2f, RAINBOW_COLORS, null);
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            try {
                int w = getWidth();
                int h = getHeight();
                if (w <= 0 || h <= 0) {
                    return;
                }
                float cx = w / 2f;
                float cy = h / 2f;
                float radius = circleDiameter / 2f;

                switch (mode) {
                    case SOLID:
                        fillPaint.setColor(fillColor);
                        canvas.drawCircle(cx, cy, radius, fillPaint);
                        if (Color.alpha(outlineColor) != 0) {
                            strokePaint.setShader(null);
                            strokePaint.setColor(outlineColor);
                            strokePaint.setStrokeWidth(defaultOuterStrokeWidth);
                            canvas.drawCircle(cx, cy, radius - defaultOuterStrokeWidth / 2f, strokePaint);
                        }
                        break;
                    case DEFAULT_RING:
                        strokePaint.setShader(null);
                        strokePaint.setColor(Color.WHITE);
                        strokePaint.setStrokeWidth(defaultInnerStrokeWidth);
                        canvas.drawCircle(cx, cy,
                                radius - defaultOuterStrokeWidth - defaultInnerStrokeWidth / 2f, strokePaint);

                        strokePaint.setColor(DEFAULT_RING_GREY);
                        strokePaint.setStrokeWidth(defaultOuterStrokeWidth);
                        canvas.drawCircle(cx, cy, radius - defaultOuterStrokeWidth / 2f, strokePaint);
                        break;
                    case RAINBOW_RING:
                        if (rainbowGradient != null) {
                            strokePaint.setShader(rainbowGradient);
                            strokePaint.setStrokeWidth(rainbowStrokeWidth);
                            canvas.drawCircle(cx, cy, radius - rainbowStrokeWidth / 2f, strokePaint);
                            strokePaint.setShader(null);
                        }
                        break;
                    default:
                        break;
                }

                if (showSelectionRing) {
                    float selRadius = Math.min(cx, cy) - selectStrokeWidth / 2f;
                    strokePaint.setShader(null);
                    strokePaint.setColor(selectionColor);
                    strokePaint.setStrokeWidth(selectStrokeWidth);
                    canvas.drawCircle(cx, cy, selRadius, strokePaint);
                }
            } catch (Exception ex) {
                Log.e(TAG, "SwatchView onDraw failure", ex);
            }
        }
    }
}
