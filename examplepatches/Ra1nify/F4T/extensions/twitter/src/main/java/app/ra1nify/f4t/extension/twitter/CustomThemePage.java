package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Custom theme editor with gradient background and color controls. */
final class CustomThemePage implements HarpyPage {

    interface Host {
        void onCustomThemeSaved(HarpyTheme theme);

        void onCustomThemeClose();
    }

    private static final int KIND_PRIMARY = 0;
    private static final int KIND_SECONDARY = 1;
    private static final int KIND_CARD = 2;
    private static final int KIND_STATUS = 3;
    private static final int KIND_NAV = 4;
    private static final int MAX_BACKGROUND = 5;
    private static final String DISCARD_TAG = "f4t_custom_theme_discard";

    private final Activity activity;
    private final Host host;
    private final int topInsetPx;
    private HarpyTheme theme;

    private final List<Integer> bgColors = new ArrayList<>();
    private int primary;
    private int secondary;
    private int cardColor;
    private int statusBarColor;
    private int navBarColor;
    private String draftName;
    private String initialName;
    private int initialPrimary;
    private int initialSecondary;
    private int initialCard;
    private int initialStatus;
    private int initialNav;
    private final List<Integer> initialBg = new ArrayList<>();
    private android.widget.ImageView saveIcon;
    private ImageView closeIcon;
    private TextView headerTitle;
    private TextView nameCounterView;
    private TextView bgSectionLabel;

    private String headerTitleText;

    void setHeaderTitleText(String text) {
        this.headerTitleText = text;
        if (headerTitle != null && text != null && !text.isEmpty()) {
            headerTitle.setText(text);
        }
    }

    private ScrollView rootView;
    private LinearLayout content;
    private GradientDrawable liveRootBg;
    private EditText nameEdit;
    private LinearLayout bgList;

    CustomThemePage(Activity activity, Host host, HarpyTheme baseTheme,
                    String initialName, int[] initialBackground, int initialPrimary,
                    int initialSecondary, int initialCard,
                    int initialStatus, int initialNav, int topInsetPx) {
        this.activity = activity;
        this.host = host;
        this.theme = baseTheme != null ? baseTheme : HarpyTheme.predefined(0);
        this.topInsetPx = topInsetPx;

        int[] source = initialBackground;
        if (source == null || source.length == 0) {
            source = this.theme.backgroundColors;
        }
        int count = source == null ? 0 : Math.min(source.length, MAX_BACKGROUND);
        for (int i = 0; i < count; i++) {
            bgColors.add(Integer.valueOf(source[i]));
        }
        if (bgColors.isEmpty()) {
            bgColors.add(Integer.valueOf(0xFF000000));
        }

        primary = initialPrimary != 0 ? initialPrimary : this.theme.primary;
        secondary = initialSecondary != 0 ? initialSecondary : this.theme.secondary;
        cardColor = initialCard != 0 ? initialCard : this.theme.cardColor;
        statusBarColor = initialStatus;
        navBarColor = initialNav;
        draftName = initialName != null && initialName.trim().length() > 0
                ? initialName : "custom";
        this.initialName = draftName;
        this.initialPrimary = primary;
        this.initialSecondary = secondary;
        this.initialCard = cardColor;
        this.initialStatus = statusBarColor;
        this.initialNav = navBarColor;
        this.initialBg.addAll(bgColors);
    }

    @Override
    public View onCreateView() {
        if (rootView != null) return rootView;
        ScrollView scroll = new ScrollView(activity);
        liveRootBg = new GradientDrawable();
        liveRootBg.setOrientation(GradientDrawable.Orientation.TOP_BOTTOM);
        liveRootBg.setColors(previewColors());
        scroll.setBackground(liveRootBg);
        content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), 0, dp(16), dp(24));
        scroll.addView(content, new ScrollView.LayoutParams(-1, -2));
        rootView = scroll;
        buildContent();
        return rootView;
    }

    private void buildContent() {
        nameEdit = null;
        closeIcon = null;
        headerTitle = null;
        nameCounterView = null;
        bgSectionLabel = null;
        bgList = null;

        View topSpacer = new View(activity);
        topSpacer.setLayoutParams(new LinearLayout.LayoutParams(-1, topInsetPx));
        content.addView(topSpacer);

        content.addView(buildHeader(), topMarginParams(4));

        content.addView(buildNameField(), topMarginParams(12));
        nameCounterView = new TextView(activity);
        nameCounterView.setText((draftName != null ? draftName.length() : 0) + "/20");
        nameCounterView.setTextSize(12);
        nameCounterView.setTypeface(Fonts.openSans(activity, false));
        nameCounterView.setTextColor(contrastSubOnBg());
        nameCounterView.setGravity(Gravity.END);
        content.addView(nameCounterView, topMarginParams(4));

        content.addView(buildColorRow(KIND_PRIMARY,
                        HarpyI18n.t("theme_custom.primary", "primary"),
                        HarpyI18n.t("theme_custom.primary", "primary")),
                topMarginParams(12));
        content.addView(buildColorRow(KIND_SECONDARY,
                        HarpyI18n.t("theme_custom.secondary", "secondary"),
                        HarpyI18n.t("theme_custom.secondary", "secondary")),
                topMarginParams(12));
        content.addView(buildColorRow(KIND_CARD,
                        HarpyI18n.t("theme_custom.card", "card"),
                        HarpyI18n.t("theme_custom.card_color", "card color")),
                topMarginParams(12));
        content.addView(buildColorRow(KIND_STATUS,
                        HarpyI18n.t("theme_custom.status_bar", "status bar"),
                        HarpyI18n.t("theme_custom.status_bar", "status bar")),
                topMarginParams(12));
        content.addView(buildColorRow(KIND_NAV,
                        HarpyI18n.t("theme_custom.navigation_bar", "navigation bar"),
                        HarpyI18n.t("theme_custom.navigation_bar", "navigation bar")),
                topMarginParams(12));

        bgSectionLabel = new TextView(activity);
        bgSectionLabel.setText(HarpyI18n.t("theme_custom.background_colors",
                "background colors"));
        bgSectionLabel.setTextSize(17);
        bgSectionLabel.setTypeface(Fonts.comfortaaLight(activity));
        bgSectionLabel.setTextColor(contrastSubOnBg());
        content.addView(bgSectionLabel, topMarginParams(20));
        bgList = new LinearLayout(activity);
        bgList.setOrientation(LinearLayout.VERTICAL);
        content.addView(bgList, topMarginParams(10));
        rebuildBackgroundRows();

        updateChromeContrast();
        updateSaveState();
    }

    private View buildHeader() {
        FrameLayout header = new FrameLayout(activity);
        header.setMinimumHeight(dp(56));

        closeIcon = HarpyIcons.create(activity,
                HarpyIcons.Icon.BACK_CHEVRON, dp(20), contrastOnBg());
        closeIcon.setScaleType(ImageView.ScaleType.CENTER);
        closeIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                tryClose();
            }
        });
        header.addView(closeIcon, new FrameLayout.LayoutParams(
                dp(44), dp(44), Gravity.START | Gravity.CENTER_VERTICAL));

        headerTitle = new TextView(activity);
        headerTitle.setText(headerTitleText != null && !headerTitleText.isEmpty()
                ? headerTitleText : HarpyI18n.t("theme_custom.title", "custom theme"));
        headerTitle.setTextSize(20);
        headerTitle.setTypeface(Fonts.comfortaaLight(activity));
        headerTitle.setTextColor(contrastOnBg());
        headerTitle.setGravity(Gravity.CENTER);
        headerTitle.setSingleLine(true);
        headerTitle.setEllipsize(TextUtils.TruncateAt.END);
        headerTitle.setPadding(dp(48), 0, dp(48), 0);
        header.addView(headerTitle, new FrameLayout.LayoutParams(
                -1, -2, Gravity.CENTER));

        saveIcon = HarpyIcons.create(activity, HarpyIcons.Icon.CHECK, dp(20), primary);
        saveIcon.setScaleType(ImageView.ScaleType.CENTER);
        saveIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (canSave()) saveTheme();
            }
        });
        header.addView(saveIcon, new FrameLayout.LayoutParams(
                dp(44), dp(44), Gravity.END | Gravity.CENTER_VERTICAL));
        return header;
    }

    private boolean isNameValid() {
        String name = draftName != null ? draftName.trim() : "";
        return name.length() > 0 && name.matches("[A-Za-z0-9\\-_ ]+");
    }

    private boolean isModified() {
        String name = draftName != null ? draftName.trim() : "";
        String initial = initialName != null ? initialName.trim() : "";
        if (!name.equals(initial)) return true;
        if (primary != initialPrimary || secondary != initialSecondary
                || cardColor != initialCard || statusBarColor != initialStatus
                || navBarColor != initialNav) return true;
        if (bgColors.size() != initialBg.size()) return true;
        for (int i = 0; i < bgColors.size(); i++) {
            if (!bgColors.get(i).equals(initialBg.get(i))) return true;
        }
        return false;
    }

    private boolean canSave() {
        return isModified() && isNameValid();
    }

    private void updateSaveState() {
        if (saveIcon != null) {
            saveIcon.setAlpha(canSave() ? 1f : 0.38f);
        }
    }

    private void tryClose() {
        if (isModified()) {
            showDiscardDialog();
        } else if (host != null) {
            host.onCustomThemeClose();
        }
    }

    private void showDiscardDialog() {
        if (activity.getWindow() == null) return;
        android.view.View decorView = activity.getWindow().getDecorView();
        if (!(decorView instanceof android.view.ViewGroup)) return;
        android.view.ViewGroup decor = (android.view.ViewGroup) decorView;
        if (decor.findViewWithTag(DISCARD_TAG) != null) return;

        final android.widget.FrameLayout overlay = new android.widget.FrameLayout(activity);
        overlay.setTag(DISCARD_TAG);
        overlay.setFocusable(true);
        overlay.setFocusableInTouchMode(true);
        overlay.setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                if (keyCode == KeyEvent.KEYCODE_BACK
                        && event.getAction() == KeyEvent.ACTION_UP) {
                    dismissOverlay(overlay);
                    return true;
                }
                return false;
            }
        });
        overlay.setLayoutParams(new android.widget.FrameLayout.LayoutParams(-1, -1));
        android.view.View scrim = new android.view.View(activity);
        scrim.setBackgroundColor(0x99000000);
        scrim.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismissOverlay(overlay);
            }
        });
        overlay.addView(scrim, new android.widget.FrameLayout.LayoutParams(-1, -1));

        LinearLayout panel = new LinearLayout(activity);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(20), dp(24), dp(20), dp(16));
        panel.setClickable(true);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.solidCard1);
        bg.setCornerRadius(dp(12));
        panel.setBackground(bg);

        TextView title = new TextView(activity);
        title.setText(HarpyI18n.t("theme_custom.discard_title", "discard changes?"));
        title.setTextSize(20);
        title.setTypeface(Fonts.comfortaaLight(activity));
        title.setTextColor(theme.text);
        title.setGravity(Gravity.CENTER);
        panel.addView(title);

        LinearLayout buttons = new LinearLayout(activity);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        buttons.setGravity(Gravity.CENTER_VERTICAL);
        TextView cancel = new TextView(activity);
        cancel.setText(HarpyI18n.t("common.cancel", "cancel"));
        cancel.setTextSize(15);
        cancel.setTypeface(Fonts.comfortaa(activity, false));
        cancel.setTextColor(theme.accent);
        cancel.setGravity(Gravity.CENTER);
        cancel.setPadding(dp(16), dp(12), dp(16), dp(12));
        cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismissOverlay(overlay);
            }
        });
        FrameLayout cancelWrap = new FrameLayout(activity);
        cancelWrap.addView(cancel, new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER));
        buttons.addView(cancelWrap, new LinearLayout.LayoutParams(0, -2, 1f));

        TextView discard = new TextView(activity);
        discard.setText(HarpyI18n.t("theme_custom.discard", "discard"));
        discard.setTextSize(15);
        discard.setTypeface(Fonts.comfortaa(activity, false));
        discard.setTextColor(theme.error);
        discard.setGravity(Gravity.CENTER);
        discard.setPadding(dp(16), dp(12), dp(16), dp(12));
        discard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismissOverlay(overlay);
                if (host != null) host.onCustomThemeClose();
            }
        });
        FrameLayout discardWrap = new FrameLayout(activity);
        discardWrap.addView(discard, new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER));
        buttons.addView(discardWrap, new LinearLayout.LayoutParams(0, -2, 1f));
        LinearLayout.LayoutParams buttonsParams = new LinearLayout.LayoutParams(-1, -2);
        buttonsParams.topMargin = dp(20);
        panel.addView(buttons, buttonsParams);

        android.widget.FrameLayout.LayoutParams panelParams =
                new android.widget.FrameLayout.LayoutParams(
                        android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                        android.view.ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
        int margin = dp(40);
        panelParams.setMargins(margin, margin, margin, margin);
        overlay.addView(panel, panelParams);
        decor.addView(overlay);
        overlay.requestFocus();
    }

    private static void dismissOverlay(View overlay) {
        if (overlay != null && overlay.getParent() instanceof android.view.ViewGroup) {
            ((android.view.ViewGroup) overlay.getParent()).removeView(overlay);
        }
    }

    private View buildNameField() {
        nameEdit = new EditText(activity);
        nameEdit.setText(draftName);
        nameEdit.setSelection(nameEdit.getText().length());
        nameEdit.setSingleLine(true);
        nameEdit.setTextSize(16);
        nameEdit.setTypeface(Fonts.openSans(activity, false));
        nameEdit.setTextColor(contrastOnBg());
        nameEdit.setHintTextColor(contrastSubOnBg());
        nameEdit.setHint(HarpyI18n.t("theme_custom.custom", "custom"));
        nameEdit.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        nameEdit.setFilters(new InputFilter[]{
                new InputFilter.LengthFilter(20)});
        nameEdit.setPadding(dp(16), dp(12), dp(16), dp(12));
        nameEdit.setBackground(nameFieldBg(false));
        nameEdit.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                nameEdit.setBackground(nameFieldBg(hasFocus));
            }
        });
        nameEdit.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                draftName = s == null ? "" : s.toString();
                if (nameCounterView != null) {
                    nameCounterView.setText(draftName.length() + "/20");
                }
                String trimmed = draftName.trim();
                if (trimmed.length() > 0 && !trimmed.matches("[A-Za-z0-9\\-_ ]+")) {
                    nameEdit.setError(
                    HarpyI18n.t("theme_custom.invalid_name", "invalid name"));
                } else {
                    nameEdit.setError(null);
                }
                updateSaveState();
            }
        });
        return nameEdit;
    }

    private GradientDrawable nameFieldBg(boolean focused) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0x00000000);
        bg.setCornerRadius(dp(12));
        bg.setStroke(Math.max(1, dp(focused ? 2 : 1)),
                focused ? primary : dividerOnBg());
        return bg;
    }

    private View buildColorRow(final int kind, String label, final String pickerTitle) {
        final int color = colorOf(kind);
        final int onColor = contrastTextFor(color);
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(12), dp(16), dp(12));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(color);
        bg.setCornerRadius(dp(12));
        bg.setStroke(Math.max(1, dp(1)), dividerOnBg());
        row.setBackground(bg);
        row.setTag("color_row_" + kind);
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ColorPickerDialog.show(activity, theme, pickerTitle, colorOf(kind),
                        new ColorPickerDialog.Listener() {
                            @Override
                            public void onColorPicked(int argb) {
                                setColor(kind, argb);
                                refreshDraft();
                            }

                            @Override
                            public void onColorCanceled() {
                            }
                        }, kindUsesAlpha(kind));
            }
        });

        LinearLayout column = new LinearLayout(activity);
        column.setOrientation(LinearLayout.VERTICAL);
        TextView titleView = new TextView(activity);
        titleView.setText(label);
        titleView.setTextSize(16);
        titleView.setTypeface(Fonts.comfortaaLight(activity));
        titleView.setTextColor(onColor);
        column.addView(titleView);

        TextView hexView = new TextView(activity);
        hexView.setText(kindUsesAlpha(kind) ? formatSpecHex(color) : formatHex(color));
        hexView.setTextSize(13);
        hexView.setTypeface(Fonts.openSans(activity, false));
        hexView.setTextColor(onColor);
        column.addView(hexView, topMarginParams(2));
        row.addView(column, new LinearLayout.LayoutParams(0, -2, 1f));
        return row;
    }

    private void rebuildBackgroundRows() {
        if (bgList == null) return;
        bgList.removeAllViews();
        for (int i = 0; i < bgColors.size(); i++) {
            View row = buildBackgroundRow(i);
            if (i == 0) {
                bgList.addView(row);
            } else {
                bgList.addView(row, topMarginParams(8));
            }
        }
        if (bgColors.size() < MAX_BACKGROUND) {
            bgList.addView(buildAddColorRow(), topMarginParams(8));
        }
    }

    private View buildBackgroundRow(final int position) {
        int color = bgColors.get(position).intValue();
        int onRow = contrastTextFor(color);
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(12), dp(12), dp(12), dp(12));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(color);
        bg.setCornerRadius(dp(12));
        bg.setStroke(Math.max(1, dp(1)), dividerOnBg());
        row.setBackground(bg);
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int current = position < bgColors.size()
                        ? bgColors.get(position).intValue() : 0xFF000000;
                ColorPickerDialog.show(activity, theme,
                        HarpyI18n.t("theme_custom.background_color", "background color"), current,
                        new ColorPickerDialog.Listener() {
                            @Override
                            public void onColorPicked(int argb) {
                                if (position < bgColors.size()) {
                                    bgColors.set(position, Integer.valueOf(argb));
                                }
                                refreshDraft();
                            }

                            @Override
                            public void onColorCanceled() {
                            }
                        }, false);
            }
        });

        if (bgColors.size() > 1) {
            ImageView remove = HarpyIcons.create(activity,
                    HarpyIcons.Icon.CLOSE, dp(18), onRow);
            remove.setScaleType(ImageView.ScaleType.CENTER);
            remove.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (bgColors.size() > 1 && position < bgColors.size()) {
                        bgColors.remove(position);
                    }
                    refreshDraft();
                }
            });
            row.addView(remove, new LinearLayout.LayoutParams(dp(36), dp(36)));
        }

        TextView hexView = new TextView(activity);
        hexView.setText(formatHex(color));
        hexView.setTextSize(15);
        hexView.setTypeface(Fonts.openSans(activity, false));
        hexView.setTextColor(onRow);
        hexView.setGravity(Gravity.CENTER);
        row.addView(hexView, new LinearLayout.LayoutParams(0, -2, 1f));

        if (bgColors.size() > 1) {
            row.addView(reorderIcon(HarpyIcons.Icon.ARROW_UP, position > 0, onRow,
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            if (position > 0 && position < bgColors.size()) {
                                Integer moved = bgColors.remove(position);
                                bgColors.add(position - 1, moved);
                                refreshDraft();
                            }
                        }
                    }));
            row.addView(reorderIcon(HarpyIcons.Icon.CHEVRON_DOWN,
                    position < bgColors.size() - 1, onRow,
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            if (position >= 0 && position < bgColors.size() - 1) {
                                Integer moved = bgColors.remove(position);
                                bgColors.add(position + 1, moved);
                                refreshDraft();
                            }
                        }
                    }));
        }
        return row;
    }

    private ImageView reorderIcon(HarpyIcons.Icon icon, boolean enabled, int tint,
                                  View.OnClickListener onClick) {
        ImageView btn = HarpyIcons.create(activity, icon, dp(18), tint);
        btn.setScaleType(ImageView.ScaleType.CENTER);
        btn.setAlpha(enabled ? 1f : 0.25f);
        btn.setEnabled(enabled);
        btn.setLayoutParams(new LinearLayout.LayoutParams(dp(32), dp(36)));
        if (enabled) btn.setOnClickListener(onClick);
        return btn;
    }

    private View buildAddColorRow() {
        int fg = contrastOnBg();
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(14), dp(16), dp(14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0x00000000);
        bg.setCornerRadius(dp(12));
        bg.setStroke(Math.max(1, dp(1)), dividerOnBg());
        row.setBackground(bg);

        ImageView plus = HarpyIcons.create(activity,
                HarpyIcons.Icon.PLUS, dp(18), fg);
        row.addView(plus, new LinearLayout.LayoutParams(dp(20), dp(20)));

        TextView add = new TextView(activity);
        add.setText(HarpyI18n.t("theme_custom.add_color", "add color"));
        add.setTextSize(16);
        add.setTypeface(Fonts.comfortaaLight(activity));
        add.setTextColor(fg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
        lp.leftMargin = dp(12);
        row.addView(add, lp);

        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (bgColors.size() > 0 && bgColors.size() < MAX_BACKGROUND) {
                    bgColors.add(bgColors.get(bgColors.size() - 1));
                }
                refreshDraft();
            }
        });
        return row;
    }

    private void refreshDraft() {
        if (liveRootBg != null) {
            liveRootBg.setOrientation(GradientDrawable.Orientation.TOP_BOTTOM);
            liveRootBg.setColors(previewColors());
            if (rootView != null) rootView.invalidate();
        }
        updateChromeContrast();
        rebuildBackgroundRows();
        rebuildColorRows();
        updateSaveState();
    }

    private void updateChromeContrast() {
        int onBg = contrastOnBg();
        int subBg = contrastSubOnBg();
        if (closeIcon != null) HarpyIcons.setColor(closeIcon, onBg);
        if (saveIcon != null) HarpyIcons.setColor(saveIcon, primary);
        if (headerTitle != null) headerTitle.setTextColor(onBg);
        if (nameCounterView != null) nameCounterView.setTextColor(subBg);
        if (bgSectionLabel != null) bgSectionLabel.setTextColor(subBg);
        if (nameEdit != null) {
            nameEdit.setTextColor(onBg);
            nameEdit.setHintTextColor(subBg);
            nameEdit.setBackground(nameFieldBg(nameEdit.hasFocus()));
        }
    }

    private int contrastOnBg() {
        if (bgColors.isEmpty()) return contrastTextFor(theme.background);
        long r = 0, g = 0, b = 0;
        for (int i = 0; i < bgColors.size(); i++) {
            int c = bgColors.get(i).intValue();
            r += Color.red(c);
            g += Color.green(c);
            b += Color.blue(c);
        }
        int avg = Color.rgb((int) (r / bgColors.size()),
                (int) (g / bgColors.size()), (int) (b / bgColors.size()));
        double lum = HarpyTheme.luminanceOf(avg);
        double vsWhite = 1.05 / (lum + 0.05);
        double vsBlack = (lum + 0.05) / 0.05;
        return vsWhite >= vsBlack ? 0xFFFFFFFF : 0xFF000000;
    }

    private int contrastSubOnBg() {
        return HarpyTheme.withAlpha(contrastOnBg(), 0xB0);
    }

    private int dividerOnBg() {
        return HarpyTheme.withAlpha(contrastOnBg(), 0x33);
    }

    private void rebuildColorRows() {
        if (content == null) return;
        int[] kinds = {KIND_PRIMARY, KIND_SECONDARY, KIND_CARD, KIND_STATUS, KIND_NAV};
        String[] labels = {
                HarpyI18n.t("theme_custom.primary", "primary"),
                HarpyI18n.t("theme_custom.secondary", "secondary"),
                HarpyI18n.t("theme_custom.card", "card"),
                HarpyI18n.t("theme_custom.status_bar", "status bar"),
                HarpyI18n.t("theme_custom.navigation_bar", "navigation bar")};
        String[] titles = {
                HarpyI18n.t("theme_custom.primary", "primary"),
                HarpyI18n.t("theme_custom.secondary", "secondary"),
                HarpyI18n.t("theme_custom.card_color", "card color"),
                HarpyI18n.t("theme_custom.status_bar", "status bar"),
                HarpyI18n.t("theme_custom.navigation_bar", "navigation bar")};
        for (int k = 0; k < kinds.length; k++) {
            String tag = "color_row_" + kinds[k];
            for (int i = 0; i < content.getChildCount(); i++) {
                View child = content.getChildAt(i);
                if (tag.equals(child.getTag())) {
                    android.view.ViewGroup.LayoutParams oldParams = child.getLayoutParams();
                    content.removeViewAt(i);
                    content.addView(buildColorRow(kinds[k], labels[k], titles[k]),
                            i, oldParams);
                    break;
                }
            }
        }
    }

    private int[] previewColors() {
        int[] colors = new int[Math.max(1, bgColors.size())];
        for (int i = 0; i < bgColors.size(); i++) {
            colors[i] = bgColors.get(i).intValue();
        }
        if (colors.length == 1) {
            return new int[]{colors[0], colors[0]};
        }
        return colors;
    }

    private int colorOf(int kind) {
        if (kind == KIND_PRIMARY) return primary;
        if (kind == KIND_SECONDARY) return secondary;
        if (kind == KIND_STATUS) return statusBarColor;
        if (kind == KIND_NAV) return navBarColor;
        return cardColor;
    }

    private void setColor(int kind, int argb) {
        if (kind == KIND_PRIMARY) {
            primary = argb;
        } else if (kind == KIND_SECONDARY) {
            secondary = argb;
        } else if (kind == KIND_STATUS) {
            statusBarColor = argb;
        } else if (kind == KIND_NAV) {
            navBarColor = argb;
        } else {
            cardColor = argb;
        }
    }

    private static boolean kindUsesAlpha(int kind) {
        return kind == KIND_CARD || kind == KIND_STATUS || kind == KIND_NAV;
    }

    private static String formatSpecHex(int argb) {
        int a = Color.alpha(argb);
        if (a == 0) return HarpyI18n.t("theme_custom.transparent", "transparent");
        if (a == 255) return formatHex(argb);
        int pct = Math.round(a * 100f / 255f);
        return String.format(Locale.US, "#%02x%02x%02x \u00B7 %d%%",
                Color.red(argb), Color.green(argb), Color.blue(argb), pct);
    }

    private int contrastTextFor(int color) {
        int composited = HarpyTheme.compositeOver(color, theme.background);
        double lum = HarpyTheme.luminanceOf(composited);
        double vsWhite = 1.05 / (lum + 0.05);
        double vsBlack = (lum + 0.05) / 0.05;
        return vsWhite >= vsBlack ? 0xFFFFFFFF : 0xFF000000;
    }

    private void saveTheme() {
        String name = draftName;
        if (nameEdit != null && nameEdit.getText() != null) {
            name = nameEdit.getText().toString();
        }
        name = name == null ? "" : name.trim();
        draftName = name;
        if (!isNameValid()) {
            if (nameEdit != null) nameEdit.setError(
                    HarpyI18n.t("theme_custom.invalid_name", "invalid name"));
            updateSaveState();
            return;
        }
        int[] bgArray = new int[bgColors.size()];
        for (int i = 0; i < bgColors.size(); i++) {
            bgArray[i] = bgColors.get(i).intValue();
        }
        // Placeholder theme index.
        HarpyTheme saved = HarpyTheme.custom(100, name, bgArray,
                primary, secondary, cardColor, statusBarColor, navBarColor);
        if (host != null) host.onCustomThemeSaved(saved);
    }

    @Override
    public boolean onBackPressed() {
        if (ColorPickerDialog.dismissIfOpen(activity)) {
            return true;
        }
        if (activity.getWindow() != null) {
            View decor = activity.getWindow().getDecorView();
            if (decor instanceof android.view.ViewGroup) {
                View discard = ((android.view.ViewGroup) decor).findViewWithTag(DISCARD_TAG);
                if (discard != null) {
                    dismissOverlay(discard);
                    return true;
                }
            }
        }
        tryClose();
        return true;
    }

    @Override
    public void onThemeChanged(HarpyTheme newTheme) {
        if (newTheme == null) return;
        // Apply base theme to editor.
        if (nameEdit != null && nameEdit.getText() != null) {
            draftName = nameEdit.getText().toString();
        }
        theme = newTheme;
        if (content == null) return;
        content.removeAllViews();
        buildContent();
    }

    private TextView sectionLabel(String value) {
        TextView label = new TextView(activity);
        label.setText(value);
        label.setTextSize(13);
        label.setTypeface(Fonts.openSans(activity, false));
        label.setTextColor(theme.subtext);
        return label;
    }

    private static String formatHex(int argb) {
        int r = Color.red(argb);
        int g = Color.green(argb);
        int b = Color.blue(argb);
        int a = Color.alpha(argb);
        if (a == 255) {
            return String.format(Locale.US, "#%02x%02x%02x", r, g, b);
        }
        return String.format(Locale.US, "#%02x%02x%02x%02x", r, g, b, a);
    }

    private LinearLayout.LayoutParams topMarginParams(int dpValue) {
        return topMarginParams(
                new LinearLayout.LayoutParams(-1, -2), dpValue);
    }

    private LinearLayout.LayoutParams topMarginParams(
            LinearLayout.LayoutParams params, int dpValue) {
        params.topMargin = dp(dpValue);
        return params;
    }

    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }
}
