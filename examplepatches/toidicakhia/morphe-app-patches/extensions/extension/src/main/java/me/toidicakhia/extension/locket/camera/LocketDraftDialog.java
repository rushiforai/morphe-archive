/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Native dark bottom-sheet dialog for browsing, editing notes on, reloading, and deleting Moment drafts.

package me.toidicakhia.extension.locket.camera;

import android.app.Activity;
import android.app.Dialog;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.graphics.Outline;
import android.graphics.PorterDuff;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.media.ExifInterface;
import android.media.MediaMetadataRetriever;
import android.os.Handler;
import android.os.Looper;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.Window;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.lang.ref.WeakReference;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import me.toidicakhia.extension.locket.LocketFonts;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.ui.LocketBottomSheetChrome;
import me.toidicakhia.extension.locket.ui.LocketUiKit;

/**
 * Interactive dark bottom sheet presenting locally saved photo and video Moment drafts with async
 * rounded thumbnails, {@code PHOTO} / {@code VIDEO} badges, caption notes, and Open / Edit note /
 * Delete / Clear all actions.
 */
@SuppressWarnings("unused")
public final class LocketDraftDialog extends Dialog {

    private static final String LOG_TAG = "LocketDraftDialog";

    private static final int COLOR_SCRIM = LocketUiKit.COLOR_SCRIM;
    private static final int COLOR_SHEET_BG = LocketUiKit.COLOR_CARD;
    private static final int COLOR_CARD_BG = 0xFF262629;
    private static final int COLOR_SUBCARD_BG = LocketUiKit.COLOR_SURFACE;
    private static final int COLOR_WHITE = LocketUiKit.COLOR_TEXT_PRIMARY;
    private static final int COLOR_WHITE_60 = LocketUiKit.COLOR_TEXT_SECONDARY;
    private static final int COLOR_WHITE_50 = LocketUiKit.COLOR_TEXT_TERTIARY;
    private static final int COLOR_WHITE_20 = LocketUiKit.COLOR_STROKE;
    private static final int COLOR_WHITE_12 = 0x1FFFFFFF;
    private static final int COLOR_WHITE_08 = 0x14FFFFFF;
    private static final int COLOR_GOLD = LocketUiKit.COLOR_ACCENT;
    private static final int COLOR_GOLD_LIGHT = 0xFFF4CE6A;
    private static final int COLOR_GOLD_TINT = LocketUiKit.COLOR_ACCENT_TINT;
    private static final int COLOR_GOLD_STROKE = LocketUiKit.COLOR_ACCENT_STROKE;
    private static final int COLOR_ON_GOLD = LocketUiKit.COLOR_ACCENT_TEXT;
    private static final int COLOR_DANGER = LocketUiKit.COLOR_DANGER;
    private static final int COLOR_DANGER_TINT = LocketUiKit.COLOR_DANGER_TINT;
    private static final int COLOR_DANGER_STROKE = LocketUiKit.COLOR_DANGER_STROKE;

    private static final ExecutorService THUMB_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "LocketDraftThumbs");
        t.setDaemon(true);
        return t;
    });

    private static final class AppMainHandlerHolder {
        static final Handler INSTANCE = new Handler(Looper.getMainLooper());
    }

    private static WeakReference<LocketDraftDialog> activeDialogRef = new WeakReference<>(null);

    private final Activity hostActivity;
    private final Runnable onChanged;
    private final float density;
    private final Typeface fontBold;
    private final Typeface fontMedium;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final List<ImageView> activeThumbViews = new ArrayList<>();
    private final List<Bitmap> activeThumbBitmaps = new ArrayList<>();

    private View backdropView;
    private View sheetContainer;
    private TextView countPillView;
    private LinearLayout listContainer;
    private volatile boolean dismissed;
    private volatile boolean dismissingAnimated;
    private volatile int renderGeneration;

    public static Dialog show(Activity activity) {
        return show(activity, null);
    }

    public static Dialog show(Activity activity, Runnable onChanged) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return null;
        }
        if (Looper.myLooper() != Looper.getMainLooper()) {
            final WeakReference<Activity> ref = new WeakReference<>(activity);
            new Handler(Looper.getMainLooper()).post(() -> {
                Activity host = ref.get();
                if (host != null && !host.isFinishing() && !host.isDestroyed()) {
                    show(host, onChanged);
                }
            });
            return null;
        }
        LocketDraftDialog existing = activeDialogRef.get();
        if (existing != null
                && existing.isShowing()
                && existing.hostActivity == activity
                && !existing.hostActivity.isFinishing()
                && !existing.hostActivity.isDestroyed()) {
            existing.refreshListAsync();
            return existing;
        }
        if (existing != null) {
            try {
                existing.dismiss();
            } catch (RuntimeException ignored) {
            }
        }
        LocketDraftStore.init(activity);
        LocketDraftDialog dialog = new LocketDraftDialog(activity, onChanged);
        activeDialogRef = new WeakReference<>(dialog);
        dialog.setOnDismissListener(ignored -> dialog.handleDismissed());
        dialog.show();
        return dialog.isShowing() ? dialog : null;
    }

    private LocketDraftDialog(Activity activity, Runnable onChanged) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostActivity = activity;
        this.onChanged = onChanged;
        DisplayMetrics dm = activity.getResources().getDisplayMetrics();
        this.density = dm.density > 0f ? dm.density : 1f;
        this.fontBold = LocketFonts.brandBold(activity);
        this.fontMedium = LocketFonts.brandMedium(activity);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCancelable(true);
        setCanceledOnTouchOutside(true);
        setContentView(buildContent());
    }

    private int dp(float value) {
        return Math.round(value * density);
    }

    @Override
    protected void onStart() {
        super.onStart();
        dismissed = false;
        dismissingAnimated = false;
        configureWindow();
        animateSheetEntrance();
        showLoadingPlaceholder();
        refreshListAsync();
    }

    @Override
    protected void onStop() {
        dismissed = true;
        renderGeneration++;
        mainHandler.removeCallbacksAndMessages(null);
        releaseActiveThumbnails();
        super.onStop();
    }

    @Override
    public void show() {
        if (hostActivity == null || hostActivity.isFinishing() || hostActivity.isDestroyed()) {
            return;
        }
        try {
            super.show();
            LocketUiKit.trackDialogForLifecycle(hostActivity, this);
        } catch (RuntimeException ex) {
            handleDismissed();
            LocketLogger.w(LOG_TAG, "Failed to show LocketDraftDialog: " + ex.getMessage());
        }
    }

    @Override
    public void dismiss() {
        handleDismissed();
        try {
            if (isShowing()) {
                super.dismiss();
            }
        } catch (RuntimeException ignored) {
        }
    }

    private void handleDismissed() {
        dismissed = true;
        renderGeneration++;
        mainHandler.removeCallbacksAndMessages(null);
        releaseActiveThumbnails();
        clearActiveRefIfSelf();
    }

    private void clearActiveRefIfSelf() {
        WeakReference<LocketDraftDialog> ref = activeDialogRef;
        if (ref != null && ref.get() == this) {
            activeDialogRef = new WeakReference<>(null);
        }
    }

    private void releaseActiveThumbnails() {
        for (ImageView iv : activeThumbViews) {
            if (iv != null) {
                iv.setImageDrawable(null);
            }
        }
        activeThumbViews.clear();
        for (Bitmap bmp : activeThumbBitmaps) {
            if (bmp != null && !bmp.isRecycled()) {
                bmp.recycle();
            }
        }
        activeThumbBitmaps.clear();
    }

    private void animateAndDismiss() {
        if (dismissingAnimated || dismissed) {
            return;
        }
        dismissingAnimated = true;
        LocketBottomSheetChrome.animateDismiss(sheetContainer, density, this::dismiss);
    }

    private void configureWindow() {
        LocketBottomSheetChrome.configureWindow(getWindow(), backdropView, sheetContainer, dp(32), dp(20), false);
        LocketBottomSheetChrome.applyTabletMaxWidth(sheetContainer);
    }

    private void animateSheetEntrance() {
        LocketBottomSheetChrome.animateEntrance(sheetContainer, density);
    }

    private View buildContent() {
        FrameLayout backdrop = new FrameLayout(getContext());
        backdrop.setBackgroundColor(COLOR_SCRIM);
        backdrop.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        backdrop.setLayoutParams(
                new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        backdrop.setOnClickListener(v -> animateAndDismiss());
        this.backdropView = backdrop;

        LinearLayout sheet = new LinearLayout(getContext());
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setClickable(true);
        sheet.setBackground(buildSheetBackground());
        sheet.setPaddingRelative(0, dp(10), 0, dp(20));
        FrameLayout.LayoutParams sheetLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        sheetLp.topMargin = dp(32);
        sheet.setLayoutParams(sheetLp);
        this.sheetContainer = sheet;

        sheet.addView(buildGrabber());

        LinearLayout header = new LinearLayout(getContext());
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPaddingRelative(dp(20), dp(4), dp(12), dp(12));

        TextView title = new TextView(getContext());
        title.setText(LocketStrings.t("locket.saved_drafts_2"));
        title.setTextColor(COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
        title.setTypeface(fontBold);
        title.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        LocketUiKit.setHeadingRole(title);
        header.addView(title);

        countPillView = buildGoldPill("0 / " + LocketDraftStore.MAX_DRAFTS, 11.5f);
        LinearLayout.LayoutParams pillLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pillLp.setMarginStart(dp(10));
        countPillView.setLayoutParams(pillLp);
        header.addView(countPillView);

        View spacer = new View(getContext());
        spacer.setLayoutParams(new LinearLayout.LayoutParams(0, 1, 1f));
        header.addView(spacer);

        header.addView(buildCloseButton());
        sheet.addView(header);

        ScrollView scroll = new ScrollView(getContext()) {
            @Override
            protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                DisplayMetrics dm = getResources().getDisplayMetrics();
                int maxScrollHeight = Math.max(dp(200), Math.round(dm.heightPixels * 0.68f));
                int cappedHeight = maxScrollHeight;
                if (MeasureSpec.getMode(heightMeasureSpec) != MeasureSpec.UNSPECIFIED) {
                    int available = MeasureSpec.getSize(heightMeasureSpec);
                    if (available > 0) {
                        int headerAllowance = dp(84);
                        int remaining = available > headerAllowance ? available - headerAllowance : available;
                        cappedHeight = Math.min(maxScrollHeight, Math.max(1, remaining));
                    }
                }
                super.onMeasure(widthMeasureSpec, MeasureSpec.makeMeasureSpec(cappedHeight, MeasureSpec.AT_MOST));
            }
        };
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        listContainer = new LinearLayout(getContext());
        listContainer.setOrientation(LinearLayout.VERTICAL);
        listContainer.setPaddingRelative(dp(16), dp(4), dp(16), dp(12));
        scroll.addView(listContainer);

        sheet.addView(scroll);
        backdrop.addView(sheet);
        return backdrop;
    }

    private GradientDrawable buildSheetBackground() {
        return LocketBottomSheetChrome.buildSheetBackground(density, COLOR_SHEET_BG, COLOR_WHITE_12);
    }

    private LinearLayout buildCard() {
        return LocketBottomSheetChrome.buildCard(getContext(), density, COLOR_CARD_BG, COLOR_WHITE_08);
    }

    private View buildGrabber() {
        return LocketBottomSheetChrome.buildGrabber(getContext(), density, COLOR_WHITE_20,
                sheetContainer, this::dismiss);
    }

    private View buildCloseButton() {
        return LocketBottomSheetChrome.buildCloseButton(getContext(), density, COLOR_WHITE_60, COLOR_WHITE_08,
                LocketStrings.t("locket.close_saved_drafts"), this::animateAndDismiss);
    }

    private TextView buildGoldPill(String text, float textSp) {
        TextView pill = new TextView(getContext());
        pill.setText(text);
        pill.setTextColor(COLOR_GOLD);
        pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, textSp);
        pill.setTypeface(fontBold);
        pill.setPaddingRelative(dp(7), dp(2), dp(7), dp(2));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(COLOR_GOLD_TINT);
        bg.setCornerRadius(dp(8));
        bg.setStroke(dp(1), COLOR_GOLD_STROKE);
        pill.setBackground(bg);
        return pill;
    }

    private void showLoadingPlaceholder() {
        if (listContainer == null) {
            return;
        }
        listContainer.removeAllViews();
        LinearLayout card = buildCard();
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setPaddingRelative(dp(22), dp(28), dp(22), dp(28));

        ProgressBar spinner = new ProgressBar(getContext());
        spinner.setIndeterminate(true);
        spinner.setIndeterminateTintList(ColorStateList.valueOf(COLOR_GOLD));
        LinearLayout.LayoutParams spLp = new LinearLayout.LayoutParams(dp(28), dp(28));
        spLp.bottomMargin = dp(12);
        card.addView(spinner, spLp);

        TextView label = new TextView(getContext());
        label.setText(LocketStrings.t("locket.loading_saved_drafts"));
        label.setTextColor(COLOR_WHITE_60);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        label.setTypeface(fontMedium);
        label.setGravity(Gravity.CENTER_HORIZONTAL);
        label.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        card.addView(label);

        listContainer.addView(card);
    }

    private void refreshListAsync() {
        LocketDraftStore.executeIo(() -> {
            if (dismissed) {
                return;
            }
            final List<LocketDraftStore.DraftRecord> drafts = LocketDraftStore.listDrafts();
            mainHandler.post(() -> {
                if (dismissed || hostActivity.isFinishing() || hostActivity.isDestroyed() || !isShowing()) {
                    return;
                }
                renderDrafts(drafts);
            });
        });
    }

    private void renderDrafts(List<LocketDraftStore.DraftRecord> drafts) {
        renderGeneration++;
        int count = drafts != null ? drafts.size() : 0;
        if (countPillView != null) {
            countPillView.setText(count + " / " + LocketDraftStore.MAX_DRAFTS);
        }
        releaseActiveThumbnails();
        listContainer.removeAllViews();

        if (count == 0) {
            listContainer.addView(buildEmptyStateCard());
            return;
        }

        long nowMs = System.currentTimeMillis();
        for (LocketDraftStore.DraftRecord draft : drafts) {
            listContainer.addView(buildDraftCard(draft, nowMs));
        }

        TextView clearAllBtn = new TextView(getContext());
        clearAllBtn.setText(LocketStrings.t("locket.clear_all_drafts"));
        clearAllBtn.setMinimumHeight(dp(LocketUiKit.TOUCH_TARGET_DP));
        clearAllBtn.setTextColor(COLOR_DANGER);
        clearAllBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        clearAllBtn.setTypeface(fontBold);
        clearAllBtn.setGravity(Gravity.CENTER);
        clearAllBtn.setPaddingRelative(dp(16), dp(12), dp(16), dp(12));
        int clearRadius = dp(14);
        GradientDrawable clearBg = LocketUiKit.roundedRect(COLOR_DANGER_TINT, clearRadius, dp(1), COLOR_DANGER_STROKE);
        clearAllBtn.setBackground(LocketUiKit.rippleBackground(clearBg, clearRadius, LocketUiKit.COLOR_RIPPLE));
        clearAllBtn.setClickable(true);
        LocketUiKit.setButtonRole(clearAllBtn);
        LinearLayout.LayoutParams clearLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clearLp.topMargin = dp(4);
        clearAllBtn.setLayoutParams(clearLp);
        final int draftCount = count;
        clearAllBtn.setOnClickListener(v -> confirmClearAll(draftCount));
        listContainer.addView(clearAllBtn);
    }

    static String resolveEmptyStateHint(boolean draftsActive, boolean pillEnabled) {
        if (!draftsActive) {
            return "Moment drafts is currently turned OFF or paused. Enable it in Locket Extra settings to save drafts.";
        }
        if (!pillEnabled) {
            return "The floating DRAFT pill is turned OFF. Turn on \"Show floating DRAFT pill\" in Locket Extra settings to save moments after capture.";
        }
        return "Tap DRAFT in the top-start of the post-capture screen after taking a photo or video to save it here.";
    }

    private static String resolveEmptyStateHintLocalized(boolean draftsActive, boolean pillEnabled) {
        if (!draftsActive) {
            return LocketStrings.t("locket.moment_drafts_is_currently_turned_off_or_paused_enable_it_in");
        }
        if (!pillEnabled) {
            return LocketStrings.t("locket.the_floating_draft_pill_is_turned_off_turn_on_show_floating");
        }
        return LocketStrings.t("locket.tap_draft_in_the_top_start_of_the_post_capture_screen_after");
    }

    private View buildEmptyStateCard() {
        LinearLayout card = buildCard();
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setPaddingRelative(dp(22), dp(28), dp(22), dp(28));

        FrameLayout badge = new FrameLayout(getContext());
        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setShape(GradientDrawable.OVAL);
        badgeBg.setColor(COLOR_GOLD_TINT);
        badgeBg.setStroke(dp(1), COLOR_GOLD_STROKE);
        badge.setBackground(badgeBg);
        LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(dp(46), dp(46));
        badgeLp.bottomMargin = dp(12);
        badge.setLayoutParams(badgeLp);

        ImageView icon = buildTintedFrameworkIcon(android.R.drawable.ic_menu_save, COLOR_GOLD);
        if (icon != null) {
            badge.addView(icon, new FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER));
        }
        card.addView(badge);

        boolean draftsActive = LocketSettings.MOMENT_DRAFTS.isActive();
        boolean pillEnabled = LocketSettings.MOMENT_DRAFTS_SHOW_PILL.get();

        TextView title = new TextView(getContext());
        title.setText(draftsActive
                ? LocketStrings.t("locket.no_saved_drafts_yet_2")
                : LocketStrings.t("locket.moment_drafts_is_off"));
        title.setTextColor(COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        title.setTypeface(fontBold);
        title.setGravity(Gravity.CENTER_HORIZONTAL);
        card.addView(title);

        TextView hint = new TextView(getContext());
        hint.setText(resolveEmptyStateHintLocalized(draftsActive, pillEnabled));
        hint.setTextColor(COLOR_WHITE_60);
        hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        hint.setTypeface(fontMedium);
        hint.setGravity(Gravity.CENTER_HORIZONTAL);
        hint.setLineSpacing(dp(2), 1.0f);
        hint.setPaddingRelative(0, dp(6), 0, 0);
        card.addView(hint);

        return card;
    }

    private View buildDraftCard(final LocketDraftStore.DraftRecord draft, long nowMs) {
        LinearLayout card = buildCard();
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPaddingRelative(dp(12), dp(12), dp(12), dp(12));
        LinearLayout.LayoutParams cardLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.bottomMargin = dp(10);
        card.setLayoutParams(cardLp);

        // Top content row: 64dp rounded thumbnail + metadata + caption preview
        LinearLayout topRow = new LinearLayout(getContext());
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);

        final int thumbSizePx = dp(64);
        final int thumbRadiusPx = dp(14);
        FrameLayout thumbBox = new FrameLayout(getContext());
        thumbBox.setLayoutParams(new LinearLayout.LayoutParams(thumbSizePx, thumbSizePx));
        GradientDrawable thumbBg = new GradientDrawable();
        thumbBg.setColor(COLOR_SUBCARD_BG);
        thumbBg.setCornerRadius(thumbRadiusPx);
        thumbBg.setStroke(dp(1), COLOR_WHITE_08);
        thumbBox.setBackground(thumbBg);
        thumbBox.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), thumbRadiusPx);
            }
        });
        thumbBox.setClipToOutline(true);

        ImageView placeholder = buildTintedFrameworkIcon(
                draft.isVideo() ? android.R.drawable.ic_menu_slideshow : android.R.drawable.ic_menu_gallery,
                COLOR_WHITE_50);
        if (placeholder != null) {
            thumbBox.addView(placeholder, new FrameLayout.LayoutParams(dp(24), dp(24), Gravity.CENTER));
        }

        final ImageView thumbImage = new ImageView(getContext());
        thumbImage.setLayoutParams(
                new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        thumbImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
        thumbImage.setContentDescription(draft.isVideo()
                ? LocketStrings.t("locket.video_draft_thumbnail")
                : LocketStrings.t("locket.photo_draft_thumbnail"));
        thumbImage.setTag(draft.id);
        thumbBox.addView(thumbImage);
        topRow.addView(thumbBox);

        loadThumbnailAsync(draft, thumbImage, placeholder, thumbSizePx);

        LinearLayout infoCol = new LinearLayout(getContext());
        infoCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams infoLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        infoLp.setMarginStart(dp(12));
        infoCol.setLayoutParams(infoLp);

        LinearLayout badgeRow = new LinearLayout(getContext());
        badgeRow.setOrientation(LinearLayout.HORIZONTAL);
        badgeRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView mediaBadge = buildGoldPill(draft.isVideo()
                ? LocketStrings.t("locket.video")
                : LocketStrings.t("locket.photo"), 11f);
        badgeRow.addView(mediaBadge);

        StringBuilder meta = new StringBuilder();
        if (draft.isVideo() && draft.durationMs > 0L) {
            meta.append(formatDuration(draft.durationMs)).append(" \u00B7 ");
        }
        meta.append(formatRelativeTimeLocalized(draft.updatedAtMs, nowMs));
        if (draft.fileSize > 0L) {
            meta.append(" \u00B7 ").append(formatFileSize(draft.fileSize));
        }

        TextView metaText = new TextView(getContext());
        metaText.setText(meta.toString());
        metaText.setTextColor(COLOR_WHITE_60);
        metaText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        metaText.setTypeface(fontMedium);
        metaText.setSingleLine(true);
        metaText.setEllipsize(TextUtils.TruncateAt.END);
        metaText.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        LinearLayout.LayoutParams metaLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        metaLp.setMarginStart(dp(6));
        metaText.setLayoutParams(metaLp);
        badgeRow.addView(metaText);
        infoCol.addView(badgeRow);

        TextView captionView = new TextView(getContext());
        boolean hasCaption = draft.caption != null && !draft.caption.trim().isEmpty();
        captionView.setText(hasCaption ? draft.caption.trim() : LocketStrings.t("locket.no_caption_note"));
        captionView.setTextColor(hasCaption ? COLOR_WHITE : COLOR_WHITE_50);
        captionView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        captionView.setTypeface(hasCaption ? fontBold : fontMedium);
        captionView.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        captionView.setMaxLines(2);
        captionView.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams capLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        capLp.topMargin = dp(5);
        captionView.setLayoutParams(capLp);
        infoCol.addView(captionView);

        topRow.addView(infoCol);
        card.addView(topRow);

        // Bottom actions row: Open + Edit note + Delete
        LinearLayout actionsRow = new LinearLayout(getContext());
        actionsRow.setOrientation(LinearLayout.HORIZONTAL);
        actionsRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams actionsLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        actionsLp.topMargin = dp(10);
        actionsRow.setLayoutParams(actionsLp);

        TextView openBtn = buildCardActionButton(LocketStrings.t("locket.open"), ActionStyle.PRIMARY);
        openBtn.setContentDescription(LocketStrings.t("locket.open_draft_in_composer"));
        openBtn.setOnClickListener(v -> openDraft(draft));
        LinearLayout.LayoutParams openLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.15f);
        openLp.setMarginEnd(dp(8));
        actionsRow.addView(openBtn, openLp);

        TextView editNoteBtn = buildCardActionButton(LocketStrings.t("locket.edit_note"), ActionStyle.SECONDARY);
        editNoteBtn.setContentDescription(LocketStrings.t("locket.edit_draft_note"));
        editNoteBtn.setOnClickListener(v -> promptEditNote(draft));
        LinearLayout.LayoutParams editLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        editLp.setMarginEnd(dp(8));
        actionsRow.addView(editNoteBtn, editLp);

        TextView deleteBtn = buildCardActionButton(LocketStrings.t("locket.delete"), ActionStyle.DANGER);
        deleteBtn.setContentDescription(LocketStrings.t("locket.delete_draft"));
        deleteBtn.setOnClickListener(v -> confirmDeleteDraft(draft));
        LinearLayout.LayoutParams delLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.85f);
        actionsRow.addView(deleteBtn, delLp);

        card.addView(actionsRow);
        return card;
    }

    private enum ActionStyle {
        PRIMARY,
        SECONDARY,
        DANGER
    }

    private TextView buildCardActionButton(String label, ActionStyle style) {
        TextView btn = new TextView(getContext());
        btn.setText(label);
        btn.setGravity(Gravity.CENTER);
        btn.setSingleLine(true);
        btn.setMinimumHeight(dp(LocketUiKit.TOUCH_TARGET_DP));
        btn.setPaddingRelative(dp(10), dp(12), dp(10), dp(12));
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        btn.setTypeface(fontBold);
        GradientDrawable bg;
        if (style == ActionStyle.PRIMARY) {
            btn.setTextColor(COLOR_ON_GOLD);
            bg = new GradientDrawable(
                    GradientDrawable.Orientation.LEFT_RIGHT, new int[] {COLOR_GOLD_LIGHT, COLOR_GOLD});
        } else if (style == ActionStyle.DANGER) {
            btn.setTextColor(COLOR_DANGER);
            bg = new GradientDrawable();
            bg.setColor(COLOR_DANGER_TINT);
            bg.setStroke(dp(1), COLOR_DANGER_STROKE);
        } else {
            btn.setTextColor(COLOR_WHITE);
            bg = new GradientDrawable();
            bg.setColor(COLOR_WHITE_08);
            bg.setStroke(dp(1), COLOR_WHITE_20);
        }
        int radius = dp(12);
        bg.setCornerRadius(radius);
        btn.setBackground(LocketUiKit.rippleBackground(bg, radius, LocketUiKit.COLOR_RIPPLE));
        btn.setClickable(true);
        LocketUiKit.setButtonRole(btn);
        return btn;
    }

    private ImageView buildTintedFrameworkIcon(int drawableRes, int color) {
        try {
            Drawable raw = getContext().getDrawable(drawableRes);
            if (raw == null) {
                return null;
            }
            Drawable icon = raw.mutate();
            icon.setColorFilter(color, PorterDuff.Mode.SRC_IN);
            ImageView iv = new ImageView(getContext());
            iv.setImageDrawable(icon);
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            iv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            return iv;
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    private void openDraft(final LocketDraftStore.DraftRecord draft) {
        if (!LocketSettings.MOMENT_DRAFTS.isActive()) {
            Toast.makeText(hostActivity.getApplicationContext(),
                            LocketStrings.t("locket.moment_drafts_is_disabled_or_paused"), Toast.LENGTH_SHORT)
                    .show();
            return;
        }
        LocketDraftController.loadDraftIntoComposer(hostActivity, draft, null);
        dismiss();
    }

    private void promptEditNote(final LocketDraftStore.DraftRecord draft) {
        if (!LocketUiKit.isActivityAlive(hostActivity)) {
            return;
        }
        LinearLayout body = new LinearLayout(hostActivity);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPaddingRelative(dp(20), dp(22), dp(20), dp(16));

        TextView title = new TextView(hostActivity);
        title.setText(LocketStrings.t("locket.edit_draft_note"));
        title.setTextColor(COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
        title.setTypeface(fontBold);
        title.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        LocketUiKit.setHeadingRole(title);
        body.addView(title);

        EditText input = new EditText(hostActivity);
        input.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        input.setMinLines(2);
        input.setMaxLines(4);
        input.setGravity(Gravity.TOP | Gravity.START);
        input.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        input.setTextColor(COLOR_WHITE);
        input.setHintTextColor(COLOR_WHITE_50);
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        input.setTypeface(fontMedium);
        input.setHint(LocketStrings.t("locket.add_a_note_or_caption"));
        input.setContentDescription(LocketStrings.t("locket.draft_note"));
        input.setMinimumHeight(dp(LocketUiKit.TOUCH_TARGET_DP));
        input.setPaddingRelative(dp(14), dp(12), dp(14), dp(12));
        input.setBackground(LocketUiKit.roundedRect(LocketUiKit.COLOR_CARD_ELEVATED, dp(12), dp(1), COLOR_WHITE_20));
        input.setFilters(new InputFilter[] {new InputFilter.LengthFilter(LocketDraftStore.MAX_CAPTION_LENGTH)});
        String existing = draft.caption != null ? draft.caption : "";
        input.setText(existing);
        input.setSelection(existing.length());
        LinearLayout.LayoutParams inputLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        inputLp.topMargin = dp(14);
        body.addView(input, inputLp);

        final Dialog[] dlgRef = new Dialog[1];
        LinearLayout actions = new LinearLayout(hostActivity);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams actLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        actLp.topMargin = dp(18);
        actions.setLayoutParams(actLp);

        TextView cancelBtn =
                LocketUiKit.buildModalButton(hostActivity, LocketStrings.t("locket.cancel"), LocketUiKit.BUTTON_TEXT_SECONDARY, () -> {
                    if (dlgRef[0] != null) {
                        dlgRef[0].dismiss();
                    }
                });
        LinearLayout.LayoutParams cancelLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cancelLp.setMarginEnd(dp(LocketUiKit.BUTTON_GAP_DP));
        actions.addView(cancelBtn, cancelLp);

        TextView saveBtn = LocketUiKit.buildModalButton(hostActivity, LocketStrings.t("locket.save"), LocketUiKit.BUTTON_PRIMARY, () -> {
            final String updated = input.getText() != null ? input.getText().toString() : "";
            if (dlgRef[0] != null) {
                dlgRef[0].dismiss();
            }
            LocketDraftStore.executeIo(() -> {
                final boolean ok = LocketDraftStore.updateCaption(draft.id, updated);
                AppMainHandlerHolder.INSTANCE.post(() -> {
                    if (!ok) {
                        if (LocketUiKit.isActivityAlive(hostActivity)) {
                            Toast.makeText(hostActivity.getApplicationContext(),
                                            LocketStrings.t("locket.could_not_update_note"), Toast.LENGTH_SHORT)
                                    .show();
                        }
                        return;
                    }
                    LocketDraftOverlay.refresh();
                    notifyChanged();
                    if (!dismissed && LocketUiKit.isActivityAlive(hostActivity) && isShowing()) {
                        refreshListAsync();
                    }
                });
            });
        });
        actions.addView(saveBtn);
        body.addView(actions);

        try {
            Dialog editDialog = LocketUiKit.createDarkDialog(hostActivity, body, true);
            dlgRef[0] = editDialog;
            LocketUiKit.showIfAlive(hostActivity, editDialog);
        } catch (RuntimeException ex) {
            LocketLogger.w(LOG_TAG, "Failed showing edit note dialog: " + ex.getMessage());
        }
    }

    private void confirmDeleteDraft(final LocketDraftStore.DraftRecord draft) {
        if (!LocketUiKit.isActivityAlive(hostActivity)) {
            return;
        }
        String label = draft.isVideo()
                ? LocketStrings.t("locket.video_draft")
                : LocketStrings.t("locket.photo_draft");
        String captionSnippet =
                draft.caption != null && !draft.caption.trim().isEmpty() ? " (\"" + draft.caption.trim() + "\")" : "";
        LocketUiKit.showConfirmDialog(hostActivity, LocketStrings.t("locket.delete_draft_2"),
                LocketStrings.t("locket.this_permanently_deletes_this_s_s_and_its_local_media_file", label, captionSnippet),
                LocketStrings.t("locket.delete"), true, () -> deleteDraftAsync(draft));
    }

    private void deleteDraftAsync(final LocketDraftStore.DraftRecord draft) {
        LocketDraftStore.deleteDraftAsync(
                draft.id,
                () -> AppMainHandlerHolder.INSTANCE.post(() -> {
                    LocketDraftOverlay.refresh();
                    notifyChanged();
                    if (!dismissed && LocketUiKit.isActivityAlive(hostActivity) && isShowing()) {
                        refreshListAsync();
                    }
                }));
    }

    private void confirmClearAll(int count) {
        if (!LocketUiKit.isActivityAlive(hostActivity)) {
            return;
        }
        String message = count == 1
                ? LocketStrings.t("locket.this_permanently_deletes_all_1_saved_draft_and_its_local_med")
                : LocketStrings.t("locket.this_permanently_deletes_all_d_saved_drafts_and_their_local", count);
        LocketUiKit.showConfirmDialog(
                hostActivity,
                LocketStrings.t("locket.clear_all_drafts_2"),
                message,
                LocketStrings.t("locket.clear_all"),
                true,
                () -> LocketDraftStore.clearAllAsync(() -> AppMainHandlerHolder.INSTANCE.post(() -> {
                    LocketDraftOverlay.refresh();
                    notifyChanged();
                    if (LocketUiKit.isActivityAlive(hostActivity)) {
                        Toast.makeText(hostActivity.getApplicationContext(), LocketStrings.t("locket.cleared_all_drafts"), Toast.LENGTH_SHORT)
                                .show();
                    }
                    if (!dismissed && LocketUiKit.isActivityAlive(hostActivity) && isShowing()) {
                        refreshListAsync();
                    }
                })));
    }

    private void notifyChanged() {
        if (onChanged == null) {
            return;
        }
        try {
            onChanged.run();
        } catch (Throwable error) {
            LocketLogger.w(LOG_TAG, "Draft dialog onChanged callback failed: " + error.getMessage());
        }
    }

    private void loadThumbnailAsync(final LocketDraftStore.DraftRecord draft, final ImageView targetView,
            final View placeholderView, final int targetPx) {
        final File imageFile = LocketDraftStore.getImageFile(draft);
        final File videoFile = draft.isVideo() ? LocketDraftStore.getVideoFile(draft) : null;
        if (imageFile == null && videoFile == null) {
            return;
        }
        final int expectedGen = renderGeneration;
        THUMB_EXECUTOR.execute(() -> {
            if (dismissed || expectedGen != renderGeneration) {
                return;
            }
            Bitmap decoded = null;
            if (draft.isVideo() && videoFile != null) {
                decoded = decodeVideoThumbnail(videoFile, targetPx);
            }
            if (decoded == null && imageFile != null) {
                decoded = decodeImageThumbnail(imageFile, targetPx);
            }
            if (decoded == null) {
                return;
            }
            final Bitmap bmp = decoded;
            mainHandler.post(() -> {
                if (dismissed
                        || expectedGen != renderGeneration
                        || hostActivity.isFinishing()
                        || hostActivity.isDestroyed()
                        || !isShowing()
                        || !draft.id.equals(targetView.getTag())) {
                    bmp.recycle();
                    return;
                }
                targetView.setImageBitmap(bmp);
                activeThumbViews.add(targetView);
                activeThumbBitmaps.add(bmp);
                if (placeholderView != null) {
                    placeholderView.setVisibility(View.GONE);
                }
            });
        });
    }

    private static Bitmap decodeImageThumbnail(File file, int targetPx) {
        if (file == null || !file.isFile()) {
            return null;
        }
        try {
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(file.getAbsolutePath(), opts);
            if (opts.outWidth <= 0 || opts.outHeight <= 0) {
                return null;
            }
            int sampleSize = 1;
            int minSide = Math.min(opts.outWidth, opts.outHeight);
            int desired = Math.max(64, targetPx);
            while ((minSide / (sampleSize * 2)) >= desired) {
                sampleSize *= 2;
            }
            opts.inJustDecodeBounds = false;
            opts.inSampleSize = sampleSize;
            Bitmap decoded = BitmapFactory.decodeFile(file.getAbsolutePath(), opts);
            if (decoded == null) {
                return null;
            }
            return applyExifOrientation(file, decoded);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Bitmap applyExifOrientation(File file, Bitmap source) {
        int orientation;
        try {
            ExifInterface exif = new ExifInterface(file.getAbsolutePath());
            orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
        } catch (Throwable ignored) {
            return source;
        }
        Matrix matrix = new Matrix();
        switch (orientation) {
            case ExifInterface.ORIENTATION_FLIP_HORIZONTAL:
                matrix.setScale(-1f, 1f);
                break;
            case ExifInterface.ORIENTATION_ROTATE_180:
                matrix.setRotate(180f);
                break;
            case ExifInterface.ORIENTATION_FLIP_VERTICAL:
                matrix.setRotate(180f);
                matrix.postScale(-1f, 1f);
                break;
            case ExifInterface.ORIENTATION_TRANSPOSE:
                matrix.setRotate(90f);
                matrix.postScale(-1f, 1f);
                break;
            case ExifInterface.ORIENTATION_ROTATE_90:
                matrix.setRotate(90f);
                break;
            case ExifInterface.ORIENTATION_TRANSVERSE:
                matrix.setRotate(-90f);
                matrix.postScale(-1f, 1f);
                break;
            case ExifInterface.ORIENTATION_ROTATE_270:
                matrix.setRotate(270f);
                break;
            default:
                return source;
        }
        try {
            Bitmap transformed = Bitmap.createBitmap(source, 0, 0, source.getWidth(), source.getHeight(), matrix, true);
            if (transformed != source) {
                source.recycle();
            }
            return transformed;
        } catch (Throwable ignored) {
            return source;
        }
    }

    private static Bitmap decodeVideoThumbnail(File file, int targetPx) {
        if (file == null || !file.isFile()) {
            return null;
        }
        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
        Bitmap frame = null;
        try {
            retriever.setDataSource(file.getAbsolutePath());
            frame = retriever.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC);
            if (frame == null) {
                frame = retriever.getFrameAtTime();
            }
            if (frame == null) {
                return null;
            }
            int w = frame.getWidth();
            int h = frame.getHeight();
            int maxDim = Math.max(w, h);
            int desiredMax = Math.max(128, targetPx * 2);
            if (maxDim > desiredMax && w > 0 && h > 0) {
                float scale = (float) desiredMax / (float) maxDim;
                int dstW = Math.max(1, Math.round(w * scale));
                int dstH = Math.max(1, Math.round(h * scale));
                Bitmap scaled = Bitmap.createScaledBitmap(frame, dstW, dstH, true);
                if (scaled != frame) {
                    frame.recycle();
                }
                frame = null;
                return scaled;
            }
            Bitmap result = frame;
            frame = null;
            return result;
        } catch (Throwable ignored) {
            if (frame != null && !frame.isRecycled()) {
                frame.recycle();
            }
            return null;
        } finally {
            try {
                retriever.release();
            } catch (Throwable ignored) {
            }
        }
    }

    static String formatDuration(long durationMs) {
        int totalSec = Math.max(0, (int) Math.round(durationMs / 1000.0d));
        int mins = totalSec / 60;
        int secs = totalSec % 60;
        return String.format(Locale.US, "%d:%02d", mins, secs);
    }

    private static String formatRelativeTimeLocalized(long timestampMs, long nowMs) {
        if (timestampMs <= 0L) {
            return LocketStrings.t("locket.saved_2");
        }
        long diffMs = Math.max(0L, nowMs - timestampMs);
        long minutes = diffMs / 60_000L;
        if (minutes < 1L) {
            return LocketStrings.t("locket.just_now");
        }
        if (minutes < 60L) {
            return LocketStrings.t("locket.d_m_ago", minutes);
        }
        long hours = minutes / 60L;
        if (hours < 24L) {
            return LocketStrings.t("locket.d_h_ago", hours);
        }
        long days = hours / 24L;
        if (days < 7L) {
            return LocketStrings.t("locket.d_d_ago", days);
        }
        Locale locale = LocketStrings.isVietnamese() ? new Locale("vi", "VN") : Locale.US;
        return new SimpleDateFormat("MMM d", locale).format(new Date(timestampMs));
    }

    static String formatRelativeTime(long timestampMs, long nowMs) {
        if (timestampMs <= 0L) {
            return "Saved";
        }
        long diffMs = Math.max(0L, nowMs - timestampMs);
        long minutes = diffMs / 60_000L;
        if (minutes < 1L) {
            return "Just now";
        }
        if (minutes < 60L) {
            return minutes + "m ago";
        }
        long hours = minutes / 60L;
        if (hours < 24L) {
            return hours + "h ago";
        }
        long days = hours / 24L;
        if (days < 7L) {
            return days + "d ago";
        }
        return new SimpleDateFormat("MMM d", Locale.US).format(new Date(timestampMs));
    }

    static String formatFileSize(long bytes) {
        if (bytes < 1024L) {
            return Math.max(0L, bytes) + " B";
        }
        double kb = bytes / 1024.0d;
        if (kb < 1024.0d) {
            return Math.round(kb) + " KB";
        }
        double mb = kb / 1024.0d;
        return String.format(Locale.US, "%.1f MB", mb);
    }
}
