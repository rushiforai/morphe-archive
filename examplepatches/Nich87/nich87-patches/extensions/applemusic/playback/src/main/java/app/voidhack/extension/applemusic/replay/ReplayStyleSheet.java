package app.voidhack.extension.applemusic.replay;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import app.voidhack.extension.applemusic.appearance.MaterialYouAccent;
import app.voidhack.extension.applemusic.shared.DialogBack;

import java.lang.ref.WeakReference;
import java.util.Locale;

/**
 * Apple Music-styled dark bottom sheet for choosing the Replay highlight reel generation
 * (2025 / 2024 / 2023 / 2026 Default), toggling past-year application, or hiding the trigger pill.
 *
 * <p>Uses explicit dark-mode colors and {@code forceDarkAllowed = false} so OEM themes never
 * degrade button or label contrast.
 */
final class ReplayStyleSheet {

    interface Callbacks {
        void onApply(int styleYear, boolean applyToPast);

        void onHideButton();
    }

    // Apple Music Dark Mode palette (aligned with AudioQualitySheet).
    private static final int SCRIM_COLOR = 0x7A000000;
    private static final int SURFACE_SHEET = 0xFF1C1C1E;
    private static final int SURFACE_CARD = 0xFF262629;
    private static final int SURFACE_ELEVATED = 0xFF2C2C2E;
    private static final int STROKE_HAIRLINE = 0x1AFFFFFF;
    private static final int DIVIDER_COLOR = 0x1AFFFFFF;
    private static final int GRABBER_COLOR = 0x42FFFFFF;
    private static final int TEXT_PRIMARY = 0xFFFFFFFF;
    private static final int TEXT_BUTTON_SECONDARY = 0xFFF2F2F7;
    private static final int TEXT_SECONDARY = 0xFF98989F;
    private static final int TEXT_DISABLED_TITLE = 0xFF636366;
    private static final int TEXT_DISABLED_SUB = 0xFF545458;
    private static final int APPLE_MUSIC_RED = 0xFFFA2D48;
    private static final int BADGE_RED_TEXT = 0xFFFF697B;
    private static final int SWITCH_ON_GREEN = 0xFF30D158;
    private static final int SWITCH_OFF_TRACK = 0xFF3A3A3C;
    private static final int SWITCH_DISABLED_TRACK = 0xFF2E2E30;

    private static WeakReference<Dialog> currentDialog = new WeakReference<>(null);

    private final Context context;
    private final int accent;
    private final Dialog dialog;
    private final FrameLayout scrim;
    private final LinearLayout sheet;
    private final Typeface fontRegular;
    private final Typeface fontMedium;
    private final Typeface fontSemibold;
    private final Typeface fontBold;
    private final Callbacks callbacks;

    private final int[] optionStyles = new int[]{
            ReplayBundleRewriter.STYLE_2025,
            ReplayBundleRewriter.STYLE_2024,
            ReplayBundleRewriter.STYLE_2023,
            ReplayBundleRewriter.STYLE_ORIGINAL,
    };
    private final CheckmarkView[] checkmarks = new CheckmarkView[4];
    private final View[] optionRows = new View[4];

    private LinearLayout pastRow;
    private TextView pastTitle;
    private TextView pastSubtitle;
    private AppleSwitchView pastSwitch;

    private int selectedStyle;
    private boolean applyToPast;
    private boolean dismissing;

    static void show(Context rawContext, int initialStyle, boolean initialApplyPast, Callbacks callbacks) {
        if (rawContext == null || callbacks == null) {
            return;
        }
        Activity activity = unwrapActivity(rawContext);
        if (activity != null && (activity.isFinishing() || activity.isDestroyed())) {
            return;
        }
        Dialog existing = currentDialog.get();
        if (existing != null && existing.isShowing()) {
            try {
                existing.dismiss();
            } catch (Throwable ignored) {
            }
        }
        Context hostContext = activity != null ? activity : rawContext;
        new ReplayStyleSheet(hostContext, initialStyle, initialApplyPast, callbacks).present();
    }

    static Typeface resolveAppleFont(Context context, String name, Typeface fallback) {
        if (context == null || name == null) {
            return fallback;
        }
        try {
            int resId = context.getResources().getIdentifier(name, "font", context.getPackageName());
            if (resId != 0) {
                Typeface tf = context.getResources().getFont(resId);
                if (tf != null) {
                    return tf;
                }
            }
        } catch (Throwable ignored) {
        }
        return fallback;
    }

    static View createChevronDownView(Context context, int sizeDp, int color) {
        ChevronDownView chevron = new ChevronDownView(context, color);
        int sizePx = dp(context, sizeDp);
        chevron.setLayoutParams(new LinearLayout.LayoutParams(sizePx, sizePx));
        return chevron;
    }

    private ReplayStyleSheet(Context context, int initialStyle, boolean initialApplyPast, Callbacks callbacks) {
        this.context = context;
        this.accent = MaterialYouAccent.forSurface(context, true, APPLE_MUSIC_RED);
        this.selectedStyle = ReplayBundleRewriter.normalizeStyleYear(initialStyle);
        this.applyToPast = initialApplyPast;
        this.callbacks = callbacks;

        this.fontRegular = resolveAppleFont(context, "regular", Typeface.SANS_SERIF);
        this.fontMedium = resolveAppleFont(context, "medium",
                Typeface.create("sans-serif-medium", Typeface.NORMAL));
        this.fontSemibold = resolveAppleFont(context, "semibold",
                Typeface.create("sans-serif-medium", Typeface.BOLD));
        this.fontBold = resolveAppleFont(context, "bold", Typeface.DEFAULT_BOLD);

        int themeId = resolveResId("style", "AppTheme.FullScreenDialog");
        if (themeId == 0) {
            themeId = android.R.style.Theme_Translucent_NoTitleBar;
        }
        this.dialog = new Dialog(context, themeId);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);

        boolean ja = isJapanese();

        scrim = new FrameLayout(context);
        scrim.setBackgroundColor(SCRIM_COLOR);
        if (Build.VERSION.SDK_INT >= 29) {
            scrim.setForceDarkAllowed(false);
        }
        scrim.setOnClickListener(v -> dismissAnimated(null));

        int maxSheetHeight = Math.round(context.getResources().getDisplayMetrics().heightPixels * 0.86f);
        sheet = new LinearLayout(context) {
            @Override
            protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                int height = MeasureSpec.getMode(heightMeasureSpec) == MeasureSpec.UNSPECIFIED
                        ? maxSheetHeight
                        : Math.min(MeasureSpec.getSize(heightMeasureSpec), maxSheetHeight);
                super.onMeasure(widthMeasureSpec, MeasureSpec.makeMeasureSpec(height, MeasureSpec.AT_MOST));
            }
        };
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setClickable(true);
        sheet.setBackground(buildSheetBackground());
        sheet.setClipToOutline(true);
        sheet.setElevation(dp(18));
        if (Build.VERSION.SDK_INT >= 29) {
            sheet.setForceDarkAllowed(false);
        }

        if (Build.VERSION.SDK_INT >= 30) {
            scrim.setOnApplyWindowInsetsListener((view, insets) -> {
                android.graphics.Insets bars = insets.getInsets(
                        WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                scrim.setPadding(bars.left, bars.top, bars.right, 0);
                sheet.setPadding(0, 0, 0, bars.bottom + dp(12));
                return insets;
            });
        } else {
            sheet.setPadding(0, 0, 0, dp(18));
        }

        // Top drag handle + header bar
        LinearLayout headerWrap = new LinearLayout(context);
        headerWrap.setOrientation(LinearLayout.VERTICAL);
        installDragToDismiss(headerWrap);

        View grabber = new View(context);
        grabber.setBackground(solidPill(GRABBER_COLOR));
        LinearLayout.LayoutParams grabLp = new LinearLayout.LayoutParams(dp(36), dp(4));
        grabLp.gravity = Gravity.CENTER_HORIZONTAL;
        grabLp.topMargin = dp(10);
        grabLp.bottomMargin = dp(8);
        headerWrap.addView(grabber, grabLp);

        LinearLayout headerRow = new LinearLayout(context);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);
        headerRow.setPadding(dp(20), dp(2), dp(14), dp(12));

        LinearLayout titleCol = new LinearLayout(context);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        TextView titleTv = makeLabel(
                ja ? "Replay ハイライトリール" : "Replay Highlight Reel",
                19f, fontBold, TEXT_PRIMARY);
        titleCol.addView(titleTv);

        TextView subtitleTv = makeLabel(
                ja ? "表示するリール形式を選択" : "Choose highlight reel style",
                13f, fontRegular, TEXT_SECONDARY);
        subtitleTv.setPadding(0, dp(2), 0, 0);
        titleCol.addView(subtitleTv);
        headerRow.addView(titleCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        ImageButton closeBtn = createCloseButton(ja ? "閉じる" : "Close");
        headerRow.addView(closeBtn, new LinearLayout.LayoutParams(dp(44), dp(44)));

        headerWrap.addView(headerRow, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        sheet.addView(headerWrap, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Scrollable content body
        ScrollView scroll = new ScrollView(context);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);

        LinearLayout body = new LinearLayout(context);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(20), 0, dp(20), dp(8));

        // Card 1: Grouped style options (Apple Music inset grouped list)
        LinearLayout stylesCard = createGroupedCard();
        String[] titles = ja
                ? new String[]{"2025 形式", "2024 形式", "2023 形式", "2026 標準"}
                : new String[]{"2025 Style", "2024 Style", "2023 Style", "2026 Default"};
        String[] subtitles = ja
                ? new String[]{
                        "Skottie アニメーション・動画 / 画像シェア対応",
                        "Skottie アニメーション・動画 / 画像シェア対応",
                        "初期クラシック・画像シェア対応",
                        "Apple 公式オリジナルデザイン",
                }
                : new String[]{
                        "Skottie animation · Video & Image share",
                        "Skottie animation · Video & Image share",
                        "Early classic style · Image share",
                        "Original Apple Music design",
                };

        for (int i = 0; i < optionStyles.length; i++) {
            if (i > 0) {
                stylesCard.addView(createInsetDivider());
            }
            final int styleValue = optionStyles[i];
            String badge = (i == 0) ? (ja ? "推奨" : "Recommended") : null;
            LinearLayout row = createStyleRow(i, titles[i], subtitles[i], badge, styleValue);
            optionRows[i] = row;
            stylesCard.addView(row, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        body.addView(stylesCard, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Card 2: Apply to earlier years toggle
        LinearLayout pastCard = createGroupedCard();
        pastRow = new LinearLayout(context);
        pastRow.setOrientation(LinearLayout.HORIZONTAL);
        pastRow.setGravity(Gravity.CENTER_VERTICAL);
        pastRow.setMinimumHeight(dp(58));
        pastRow.setPadding(dp(16), dp(12), dp(16), dp(12));
        pastRow.setBackground(ripple(new ColorDrawable(Color.TRANSPARENT), 16));
        pastRow.setClickable(true);
        pastRow.setFocusable(true);

        LinearLayout pastTextCol = new LinearLayout(context);
        pastTextCol.setOrientation(LinearLayout.VERTICAL);
        pastTitle = makeLabel(
                ja ? "過去年（2022–2025）にも適用" : "Also apply to earlier years (2022–2025)",
                15f, fontMedium, TEXT_PRIMARY);
        pastTextCol.addView(pastTitle);
        pastSubtitle = makeLabel(
                ja ? "過去の Replay も選んだ形式で再生" : "Render past Replay years in this style",
                12.5f, fontRegular, TEXT_SECONDARY);
        pastSubtitle.setPadding(0, dp(2), 0, 0);
        pastTextCol.addView(pastSubtitle);

        LinearLayout.LayoutParams pastTextLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        pastTextLp.setMarginEnd(dp(12));
        pastRow.addView(pastTextCol, pastTextLp);

        pastSwitch = new AppleSwitchView(context);
        pastRow.addView(pastSwitch, new LinearLayout.LayoutParams(dp(48), dp(28)));

        pastRow.setOnClickListener(v -> {
            if (selectedStyle == ReplayBundleRewriter.STYLE_ORIGINAL) {
                return;
            }
            applyToPast = !applyToPast;
            refreshSelectionUi();
        });

        pastCard.addView(pastRow, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams pastCardLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pastCardLp.topMargin = dp(12);
        body.addView(pastCard, pastCardLp);

        scroll.addView(body, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        sheet.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // Footer actions (fixed below scroll so buttons are always crisp and visible)
        LinearLayout footer = new LinearLayout(context);
        footer.setOrientation(LinearLayout.VERTICAL);
        footer.setPadding(dp(20), dp(10), dp(20), dp(6));

        // Primary Apple Music Red CTA button
        TextView applyBtn = new TextView(context);
        applyBtn.setText(ja ? "適用して再読み込み" : "Apply & Reload");
        applyBtn.setTextColor(MaterialYouAccent.foregroundOnAccent(context, accent));
        applyBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        applyBtn.setTypeface(fontSemibold);
        applyBtn.setIncludeFontPadding(false);
        applyBtn.setGravity(Gravity.CENTER);
        applyBtn.setSingleLine(true);
        applyBtn.setBackground(ripple(flatRounded(accent, 0, 14), 14));
        applyBtn.setClickable(true);
        applyBtn.setFocusable(true);
        applyBtn.setOnClickListener(v -> dismissAnimated(() -> callbacks.onApply(selectedStyle, applyToPast)));
        footer.addView(applyBtn, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(50)));

        // Secondary action row: Hide Button + Cancel (crisp white-on-elevated-dark)
        LinearLayout secondaryRow = new LinearLayout(context);
        secondaryRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams secRowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        secRowLp.topMargin = dp(10);

        TextView hideBtn = createSecondaryButton(ja ? "ボタンを隠す" : "Hide Button");
        hideBtn.setOnClickListener(v -> dismissAnimated(callbacks::onHideButton));
        LinearLayout.LayoutParams hideLp = new LinearLayout.LayoutParams(0, dp(44), 1f);
        hideLp.setMarginEnd(dp(10));
        secondaryRow.addView(hideBtn, hideLp);

        TextView cancelBtn = createSecondaryButton(ja ? "キャンセル" : "Cancel");
        cancelBtn.setOnClickListener(v -> dismissAnimated(null));
        LinearLayout.LayoutParams cancelLp = new LinearLayout.LayoutParams(0, dp(44), 1f);
        secondaryRow.addView(cancelBtn, cancelLp);

        footer.addView(secondaryRow, secRowLp);
        sheet.addView(footer, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        DisplayMetrics dm = context.getResources().getDisplayMetrics();
        int maxSheetWidth = Math.min(dm.widthPixels, dp(520));
        FrameLayout.LayoutParams sheetLp = new FrameLayout.LayoutParams(
                dm.widthPixels > dp(560) ? maxSheetWidth : ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL
        );
        scrim.addView(sheet, sheetLp);

        dialog.setContentView(scrim);
        dialog.setOnKeyListener((d, keyCode, event) -> {
            if (keyCode == KeyEvent.KEYCODE_BACK && event.getAction() == KeyEvent.ACTION_UP) {
                dismissAnimated(null);
                return true;
            }
            return false;
        });
        dialog.setOnDismissListener(d -> {
            if (currentDialog.get() == d) {
                currentDialog = new WeakReference<>(null);
            }
        });

        refreshSelectionUi();
    }

    private LinearLayout createGroupedCard() {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(flatRounded(SURFACE_CARD, STROKE_HAIRLINE, 16));
        card.setClipToOutline(true);
        return card;
    }

    private View createInsetDivider() {
        View div = new View(context);
        div.setBackgroundColor(DIVIDER_COLOR);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(1)));
        lp.setMarginStart(dp(16));
        div.setLayoutParams(lp);
        return div;
    }

    private LinearLayout createStyleRow(int index, String title, String subtitle, String badgeText, int styleValue) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(56));
        row.setPadding(dp(16), dp(12), dp(16), dp(12));
        row.setBackground(ripple(new ColorDrawable(Color.TRANSPARENT), 0));
        row.setClickable(true);
        row.setFocusable(true);

        LinearLayout textCol = new LinearLayout(context);
        textCol.setOrientation(LinearLayout.VERTICAL);

        LinearLayout titleLine = new LinearLayout(context);
        titleLine.setOrientation(LinearLayout.HORIZONTAL);
        titleLine.setGravity(Gravity.CENTER_VERTICAL);

        TextView titleTv = makeLabel(title, 15.5f, fontSemibold, TEXT_PRIMARY);
        titleLine.addView(titleTv);

        if (badgeText != null) {
            int badgeColor = MaterialYouAccent.forSurface(context, true, BADGE_RED_TEXT);
            TextView badge = makeLabel(badgeText, 11f, fontSemibold, badgeColor);
            badge.setBackground(flatRounded((accent & 0x00ffffff) | 0x2e000000, 0, 999));
            badge.setPadding(dp(8), dp(2), dp(8), dp(2));
            LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            badgeLp.setMarginStart(dp(8));
            titleLine.addView(badge, badgeLp);
        }
        textCol.addView(titleLine);

        TextView subTv = makeLabel(subtitle, 12.5f, fontRegular, TEXT_SECONDARY);
        subTv.setPadding(0, dp(2), 0, 0);
        textCol.addView(subTv);

        LinearLayout.LayoutParams textLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        textLp.setMarginEnd(dp(12));
        row.addView(textCol, textLp);

        CheckmarkView check = new CheckmarkView(context, accent);
        checkmarks[index] = check;
        row.addView(check, new LinearLayout.LayoutParams(dp(20), dp(20)));

        row.setOnClickListener(v -> {
            selectedStyle = styleValue;
            refreshSelectionUi();
        });
        return row;
    }

    private TextView createSecondaryButton(String label) {
        TextView btn = new TextView(context);
        btn.setText(label);
        btn.setTextColor(TEXT_BUTTON_SECONDARY);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        btn.setTypeface(fontSemibold);
        btn.setIncludeFontPadding(false);
        btn.setGravity(Gravity.CENTER);
        btn.setSingleLine(true);
        btn.setBackground(ripple(flatRounded(SURFACE_ELEVATED, STROKE_HAIRLINE, 12), 12));
        btn.setClickable(true);
        btn.setFocusable(true);
        return btn;
    }

    private ImageButton createCloseButton(String contentDesc) {
        ImageButton btn = new ImageButton(context);
        btn.setContentDescription(contentDesc);
        btn.setScaleType(ImageView.ScaleType.CENTER);
        btn.setPadding(dp(6), dp(6), dp(6), dp(6));

        Drawable icon = loadAppleDrawable("sf_xmark_monochrome_medium_medium", TEXT_BUTTON_SECONDARY);
        if (icon != null) {
            btn.setImageDrawable(icon);
        } else {
            btn.setImageDrawable(new CloseIconDrawable(context, TEXT_BUTTON_SECONDARY, dp(13)));
        }

        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(SURFACE_ELEVATED);
        circle.setStroke(Math.max(1, dp(1)), STROKE_HAIRLINE);
        LayerDrawable insetCircle = new LayerDrawable(new Drawable[]{circle});
        int inset = dp(6);
        insetCircle.setLayerInset(0, inset, inset, inset, inset);
        btn.setBackground(ripple(insetCircle, 22));
        btn.setOnClickListener(v -> dismissAnimated(null));
        return btn;
    }

    private void refreshSelectionUi() {
        for (int i = 0; i < optionStyles.length; i++) {
            boolean isSelected = optionStyles[i] == selectedStyle;
            checkmarks[i].setVisibility(isSelected ? View.VISIBLE : View.INVISIBLE);
            optionRows[i].setSelected(isSelected);
        }
        boolean pastEnabled = selectedStyle != ReplayBundleRewriter.STYLE_ORIGINAL;
        pastRow.setEnabled(pastEnabled);
        pastRow.setClickable(pastEnabled);
        pastTitle.setTextColor(pastEnabled ? TEXT_PRIMARY : TEXT_DISABLED_TITLE);
        pastSubtitle.setTextColor(pastEnabled ? TEXT_SECONDARY : TEXT_DISABLED_SUB);
        pastSwitch.setEnabledState(pastEnabled);
        pastSwitch.setChecked(applyToPast && pastEnabled);
    }

    private void present() {
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS
                    | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                    | WindowManager.LayoutParams.FLAG_LAYOUT_INSET_DECOR);
            if (Build.VERSION.SDK_INT >= 30) {
                window.setDecorFitsSystemWindows(false);
            }
            window.setStatusBarColor(Color.TRANSPARENT);
            window.setNavigationBarColor(Color.TRANSPARENT);
        }
        currentDialog = new WeakReference<>(dialog);
        dialog.show();
        DialogBack.attachSheet(dialog, sheet, () -> !dismissing, () -> dismissAnimated(null));
        if (window != null) {
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        }
        scrim.requestApplyInsets();

        scrim.setAlpha(0f);
        sheet.setTranslationY(dp(96));
        scrim.animate()
                .alpha(1f)
                .setDuration(200L)
                .setInterpolator(new DecelerateInterpolator())
                .start();
        sheet.animate()
                .translationY(0f)
                .setDuration(280L)
                .setInterpolator(new PathInterpolator(0.22f, 1f, 0.36f, 1f))
                .start();
    }

    private void dismissAnimated(Runnable afterDismiss) {
        if (dismissing) {
            return;
        }
        dismissing = true;
        DialogBack.cancel(dialog);
        float targetY = Math.max(sheet.getHeight(), dp(280));
        scrim.animate()
                .alpha(0f)
                .setDuration(180L)
                .setInterpolator(new DecelerateInterpolator())
                .start();
        sheet.animate()
                .translationY(targetY)
                .setDuration(200L)
                .setInterpolator(new PathInterpolator(0.4f, 0f, 1f, 1f))
                .setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        if (dialog.isShowing()) {
                            try {
                                dialog.dismiss();
                            } catch (Throwable ignored) {
                            }
                        }
                        if (afterDismiss != null) {
                            afterDismiss.run();
                        }
                    }
                })
                .start();
    }

    private void installDragToDismiss(View handle) {
        final int touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        final float[] downY = {0f};
        final boolean[] dragging = {false};
        handle.setOnTouchListener((v, event) -> {
            if (dismissing) return true;
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    downY[0] = event.getRawY();
                    dragging[0] = false;
                    return true;
                case MotionEvent.ACTION_MOVE:
                    float dy = event.getRawY() - downY[0];
                    if (!dragging[0] && dy > touchSlop) {
                        DialogBack.cancel(dialog);
                        dragging[0] = true;
                    }
                    if (dragging[0]) {
                        float clamped = Math.max(0f, dy);
                        sheet.setTranslationY(clamped);
                        float frac = Math.min(1f, clamped / Math.max(dp(240), sheet.getHeight() * 0.55f));
                        scrim.setAlpha(1f - 0.65f * frac);
                    }
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    if (dragging[0]) {
                        float dyUp = event.getRawY() - downY[0];
                        if (dyUp > dp(90)) {
                            dismissAnimated(null);
                        } else {
                            sheet.animate().translationY(0f).setDuration(200L)
                                    .setInterpolator(new PathInterpolator(0.22f, 1f, 0.36f, 1f)).start();
                            scrim.animate().alpha(1f).setDuration(180L).start();
                        }
                    }
                    return true;
                default:
                    return false;
            }
        });
    }

    private TextView makeLabel(String text, float sp, Typeface tf, int color) {
        TextView tv = new TextView(context);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        tv.setTypeface(tf);
        tv.setTextColor(color);
        tv.setIncludeFontPadding(false);
        return tv;
    }

    private Drawable buildSheetBackground() {
        float r = dp(24);
        float[] radii = new float[]{r, r, r, r, 0f, 0f, 0f, 0f};

        GradientDrawable fill = new GradientDrawable();
        fill.setColor(SURFACE_SHEET);
        fill.setCornerRadii(radii);

        GradientDrawable border = new GradientDrawable();
        border.setCornerRadii(radii);
        border.setColor(Color.TRANSPARENT);
        border.setStroke(Math.max(1, dp(1)), STROKE_HAIRLINE);

        LayerDrawable layer = new LayerDrawable(new Drawable[]{fill, border});
        layer.setLayerInset(1, 0, 0, 0, -dp(2));
        return layer;
    }

    private GradientDrawable flatRounded(int fillColor, int strokeColor, int radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fillColor);
        d.setCornerRadius(dp(radiusDp));
        if (strokeColor != 0) {
            d.setStroke(Math.max(1, dp(1)), strokeColor);
        }
        return d;
    }

    private GradientDrawable solidPill(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.RECTANGLE);
        d.setCornerRadius(dp(999));
        d.setColor(color);
        return d;
    }

    private RippleDrawable ripple(Drawable content, int radiusDp) {
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(Color.WHITE);
        mask.setCornerRadius(dp(radiusDp));
        return new RippleDrawable(ColorStateList.valueOf(0x28FFFFFF), content, mask);
    }

    private Drawable loadAppleDrawable(String name, int tintColor) {
        int resId = resolveResId("drawable", name);
        if (resId == 0) {
            return null;
        }
        try {
            Drawable d = context.getDrawable(resId);
            if (d == null) {
                return null;
            }
            Drawable copy = d.mutate();
            copy.setTint(tintColor);
            return copy;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private int resolveResId(String type, String name) {
        try {
            return context.getResources().getIdentifier(name, type, context.getPackageName());
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private int dp(int value) {
        return dp(context, value);
    }

    private static int dp(Context context, int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, context.getResources().getDisplayMetrics()));
    }

    private static boolean isJapanese() {
        return "ja".equalsIgnoreCase(Locale.getDefault().getLanguage());
    }

    private static Activity unwrapActivity(Context ctx) {
        Context current = ctx;
        while (current instanceof ContextWrapper) {
            if (current instanceof Activity) {
                return (Activity) current;
            }
            current = ((ContextWrapper) current).getBaseContext();
        }
        return null;
    }

    private static final class CheckmarkView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();

        CheckmarkView(Context context, int color) {
            super(context);
            float density = context.getResources().getDisplayMetrics().density;
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            paint.setStrokeWidth(2.3f * density);
            paint.setColor(color);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }
            path.reset();
            path.moveTo(w * 0.18f, h * 0.52f);
            path.lineTo(w * 0.41f, h * 0.75f);
            path.lineTo(w * 0.84f, h * 0.27f);
            canvas.drawPath(path, paint);
        }
    }

    private static final class ChevronDownView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();

        ChevronDownView(Context context, int color) {
            super(context);
            float density = context.getResources().getDisplayMetrics().density;
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            paint.setStrokeWidth(1.7f * density);
            paint.setColor(color);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }
            path.reset();
            path.moveTo(w * 0.22f, h * 0.36f);
            path.lineTo(w * 0.50f, h * 0.66f);
            path.lineTo(w * 0.78f, h * 0.36f);
            canvas.drawPath(path, paint);
        }
    }

    private static final class CloseIconDrawable extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int sizePx;

        CloseIconDrawable(Context context, int color, int sizePx) {
            this.sizePx = sizePx;
            float density = context.getResources().getDisplayMetrics().density;
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeWidth(2.0f * density);
            paint.setColor(color);
        }

        @Override
        public void draw(Canvas canvas) {
            android.graphics.Rect b = getBounds();
            float pad = Math.min(b.width(), b.height()) * 0.18f;
            canvas.drawLine(b.left + pad, b.top + pad, b.right - pad, b.bottom - pad, paint);
            canvas.drawLine(b.right - pad, b.top + pad, b.left + pad, b.bottom - pad, paint);
        }

        @Override
        public int getIntrinsicWidth() {
            return sizePx;
        }

        @Override
        public int getIntrinsicHeight() {
            return sizePx;
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(android.graphics.ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
        }

        @Override
        public int getOpacity() {
            return android.graphics.PixelFormat.TRANSLUCENT;
        }
    }

    private static final class AppleSwitchView extends View {
        private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint thumbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int checkedTrack;
        private final int checkedThumb;
        private boolean checked;
        private boolean enabledState = true;

        AppleSwitchView(Context context) {
            super(context);
            checkedTrack = MaterialYouAccent.forSurface(context, true, SWITCH_ON_GREEN);
            checkedThumb = MaterialYouAccent.foregroundOnAccent(context, checkedTrack);
            trackPaint.setStyle(Paint.Style.FILL);
            thumbPaint.setStyle(Paint.Style.FILL);
        }

        void setChecked(boolean checked) {
            if (this.checked != checked) {
                this.checked = checked;
                invalidate();
            }
        }

        void setEnabledState(boolean enabled) {
            if (this.enabledState != enabled) {
                this.enabledState = enabled;
                invalidate();
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }
            float r = h * 0.5f;
            if (!enabledState) {
                trackPaint.setColor(SWITCH_DISABLED_TRACK);
                thumbPaint.setColor(0x88FFFFFF);
            } else {
                trackPaint.setColor(checked ? checkedTrack : SWITCH_OFF_TRACK);
                thumbPaint.setColor(checked ? checkedThumb : Color.WHITE);
            }
            canvas.drawRoundRect(0f, 0f, w, h, r, r, trackPaint);

            float pad = h * 0.08f;
            float thumbRadius = r - pad;
            float cx = checked ? (w - r) : r;
            canvas.drawCircle(cx, r, thumbRadius, thumbPaint);
        }
    }
}
