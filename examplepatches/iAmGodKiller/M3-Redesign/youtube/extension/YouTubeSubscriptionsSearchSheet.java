package app.morphe.extension.youtube.patches.fullscreen;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import app.morphe.extension.shared.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Search dialog and slide-up results bottom sheet for Subscriptions tab search,
 * following official Morphe's SearchDialog + SearchResultsSheet design.
 */
final class YouTubeSubscriptionsSearchSheet {

    private static final int MAX_THUMBNAIL_CACHE_ENTRIES = 40;
    private static final int IMAGE_CONNECT_TIMEOUT_MS = 6_000;
    private static final int IMAGE_READ_TIMEOUT_MS = 8_000;
    private static final int THUMBNAIL_FADE_MS = 200;

    static final int MODE_VIDEOS = 0;
    static final int MODE_CHANNELS = 1;

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final ExecutorService IMAGE_EXECUTOR = Executors.newFixedThreadPool(3);

    interface SearchSubmitListener {
        void onSubmit(@NonNull String query);
    }

    interface SheetActionListener {
        void onModeChanged(int mode);

        void onEditQueryRequested(@NonNull String currentQuery);

        void onVideoSelected(@NonNull YouTubeSubscriptionsSearchRequest.VideoResult video);

        void onChannelSelected(@NonNull YouTubeSubscriptionsSearchRequest.ChannelResult channel);

        void onDismissed();
    }

    private YouTubeSubscriptionsSearchSheet() {
    }

    /**
     * Shows the compact rounded SearchDialog matching official Morphe's Channel/Playlist search.
     */
    static void showSearchDialog(
            @NonNull Activity activity,
            @Nullable String initialQuery,
            @NonNull SearchSubmitListener onSubmit
    ) {
        if (activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        try {
            ThemePalette palette = ThemePalette.of(activity);
            Dialog dialog = new Dialog(activity);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setCancelable(true);
            dialog.setCanceledOnTouchOutside(true);

            LinearLayout card = new LinearLayout(activity);
            card.setOrientation(LinearLayout.VERTICAL);
            int padH = dp(activity, 24);
            int padTop = dp(activity, 22);
            int padBottom = dp(activity, 16);
            card.setPadding(padH, padTop, padH, padBottom);
            card.setBackground(roundedRect(palette.dialogSurface, dp(activity, 28)));

            // Header row with icon + title
            LinearLayout titleRow = new LinearLayout(activity);
            titleRow.setOrientation(LinearLayout.HORIZONTAL);
            titleRow.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams titleRowLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            titleRowLp.bottomMargin = dp(activity, 16);
            card.addView(titleRow, titleRowLp);

            ImageView titleIcon = new ImageView(activity);
            titleIcon.setImageDrawable(new SubscriptionsSearchIconDrawable(palette.textPrimary));
            LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(
                    dp(activity, 22),
                    dp(activity, 22)
            );
            iconLp.rightMargin = dp(activity, 10);
            titleRow.addView(titleIcon, iconLp);

            TextView titleView = new TextView(activity);
            titleView.setText("Search subscriptions");
            titleView.setTextColor(palette.textPrimary);
            titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
            titleView.setTypeface(Typeface.DEFAULT_BOLD);
            titleRow.addView(titleView);

            // Search input box
            EditText input = new EditText(activity);
            input.setSingleLine(true);
            input.setMaxLines(1);
            input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
            input.setImeOptions(EditorInfo.IME_ACTION_SEARCH | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
            input.setHint("Search videos or channels...");
            input.setTextColor(palette.textPrimary);
            input.setHintTextColor(palette.textMuted);
            input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            input.setPadding(dp(activity, 14), dp(activity, 12), dp(activity, 14), dp(activity, 12));
            input.setBackground(roundedBorderRect(
                    palette.inputBackground,
                    palette.inputBorder,
                    dp(activity, 1),
                    dp(activity, 12)
            ));
            if (initialQuery != null && !initialQuery.isEmpty()) {
                input.setText(initialQuery);
                input.setSelection(initialQuery.length());
            }
            LinearLayout.LayoutParams inputLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            inputLp.bottomMargin = dp(activity, 18);
            card.addView(input, inputLp);

            // Actions row (Cancel + Search)
            LinearLayout actionsRow = new LinearLayout(activity);
            actionsRow.setOrientation(LinearLayout.HORIZONTAL);
            actionsRow.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
            card.addView(actionsRow, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            ));

            TextView cancelBtn = createDialogButton(activity, "Cancel", palette.textSecondary, Color.TRANSPARENT, palette.ripple);
            cancelBtn.setOnClickListener(v -> dialog.dismiss());
            LinearLayout.LayoutParams cancelLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            cancelLp.rightMargin = dp(activity, 8);
            actionsRow.addView(cancelBtn, cancelLp);

            TextView searchBtn = createDialogButton(
                    activity,
                    "Search",
                    palette.primaryButtonText,
                    palette.primaryButtonBg,
                    palette.ripple
            );
            Runnable submitAction = () -> {
                String trimmed = input.getText() != null ? input.getText().toString().trim() : "";
                if (trimmed.isEmpty()) {
                    return;
                }
                dialog.dismiss();
                onSubmit.onSubmit(trimmed);
            };
            searchBtn.setOnClickListener(v -> submitAction.run());
            actionsRow.addView(searchBtn, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            ));

            input.setOnEditorActionListener((v, actionId, event) -> {
                boolean isSearchKey = actionId == EditorInfo.IME_ACTION_SEARCH
                        || actionId == EditorInfo.IME_ACTION_DONE
                        || (event != null
                        && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                        && event.getAction() == KeyEvent.ACTION_DOWN);
                if (isSearchKey) {
                    submitAction.run();
                    return true;
                }
                return false;
            });

            dialog.setContentView(card);
            Window window = dialog.getWindow();
            if (window != null) {
                window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                int screenWidth = activity.getResources().getDisplayMetrics().widthPixels;
                int dialogWidth = Math.min(screenWidth - dp(activity, 40), dp(activity, 420));
                window.setLayout(dialogWidth, ViewGroup.LayoutParams.WRAP_CONTENT);
                window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
            }

            dialog.show();
            input.requestFocus();
        } catch (RuntimeException e) {
            Logger.printException(() -> "Failed to display subscriptions search dialog", e);
        }
    }

    /**
     * Slide-up bottom sheet rendering streamed Subscriptions video & channel results,
     * mirroring official Morphe's SearchResultsSheet.
     */
    static final class ResultsSheet {
        private final Activity activity;
        private final ThemePalette palette;
        private final SheetActionListener listener;
        private final AtomicBoolean cancelled = new AtomicBoolean(false);
        private final Map<String, Bitmap> thumbnailCache = new LinkedHashMap<String, Bitmap>(
                MAX_THUMBNAIL_CACHE_ENTRIES + 1, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, Bitmap> eldest) {
                return size() > MAX_THUMBNAIL_CACHE_ENTRIES;
            }
        };

        private final Dialog dialog;
        private final LinearLayout sheetRoot;
        private final TextView queryTitleView;
        private final TextView scopeSubtitleView;
        private final TextView videosChip;
        private final TextView channelsChip;
        private final ProgressBar inlineProgressBar;
        private final LinearLayout resultsContainer;

        private String currentQuery;
        private int currentMode;

        ResultsSheet(
                @NonNull Activity activity,
                @NonNull String initialQuery,
                int initialMode,
                @NonNull SheetActionListener listener
        ) {
            this.activity = activity;
            this.palette = ThemePalette.of(activity);
            this.listener = listener;
            this.currentQuery = initialQuery;
            this.currentMode = initialMode;

            this.dialog = new Dialog(activity);
            this.dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            this.dialog.setCancelable(true);
            this.dialog.setCanceledOnTouchOutside(true);

            this.sheetRoot = new LinearLayout(activity);
            this.sheetRoot.setOrientation(LinearLayout.VERTICAL);
            this.sheetRoot.setBackground(topRoundedRect(palette.sheetSurface, dp(activity, 20)));

            // 1. Top drag handle pill
            View dragHandle = new View(activity);
            dragHandle.setBackground(roundedRect(palette.handleColor, dp(activity, 2)));
            LinearLayout.LayoutParams handleLp = new LinearLayout.LayoutParams(
                    dp(activity, 36),
                    dp(activity, 4)
            );
            handleLp.gravity = Gravity.CENTER_HORIZONTAL;
            handleLp.topMargin = dp(activity, 10);
            handleLp.bottomMargin = dp(activity, 10);
            this.sheetRoot.addView(dragHandle, handleLp);

            // 2. Header row (tapping text edits the query, close icon dismisses)
            LinearLayout headerRow = new LinearLayout(activity);
            headerRow.setOrientation(LinearLayout.HORIZONTAL);
            headerRow.setGravity(Gravity.CENTER_VERTICAL);
            headerRow.setPadding(dp(activity, 16), dp(activity, 4), dp(activity, 12), dp(activity, 12));
            this.sheetRoot.addView(headerRow, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            ));

            LinearLayout headerTitleBlock = new LinearLayout(activity);
            headerTitleBlock.setOrientation(LinearLayout.HORIZONTAL);
            headerTitleBlock.setGravity(Gravity.CENTER_VERTICAL);
            headerTitleBlock.setBackground(createRipple(Color.TRANSPARENT, palette.ripple, dp(activity, 10)));
            headerTitleBlock.setPadding(dp(activity, 4), dp(activity, 4), dp(activity, 8), dp(activity, 4));
            headerTitleBlock.setOnClickListener(v -> {
                if (!cancelled.get()) {
                    listener.onEditQueryRequested(currentQuery);
                }
            });
            LinearLayout.LayoutParams titleBlockLp = new LinearLayout.LayoutParams(
                    0,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    1f
            );
            headerRow.addView(headerTitleBlock, titleBlockLp);

            ImageView headerIcon = new ImageView(activity);
            headerIcon.setImageDrawable(new SubscriptionsSearchIconDrawable(palette.textPrimary));
            LinearLayout.LayoutParams headerIconLp = new LinearLayout.LayoutParams(
                    dp(activity, 24),
                    dp(activity, 24)
            );
            headerIconLp.rightMargin = dp(activity, 12);
            headerTitleBlock.addView(headerIcon, headerIconLp);

            LinearLayout textColumn = new LinearLayout(activity);
            textColumn.setOrientation(LinearLayout.VERTICAL);
            headerTitleBlock.addView(textColumn, new LinearLayout.LayoutParams(
                    0,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    1f
            ));

            this.queryTitleView = new TextView(activity);
            this.queryTitleView.setText(initialQuery);
            this.queryTitleView.setTextColor(palette.textPrimary);
            this.queryTitleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
            this.queryTitleView.setTypeface(Typeface.DEFAULT_BOLD);
            this.queryTitleView.setSingleLine(true);
            this.queryTitleView.setEllipsize(TextUtils.TruncateAt.END);
            textColumn.addView(this.queryTitleView);

            this.scopeSubtitleView = new TextView(activity);
            this.scopeSubtitleView.setText("Subscription search results");
            this.scopeSubtitleView.setTextColor(palette.textMuted);
            this.scopeSubtitleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            this.scopeSubtitleView.setSingleLine(true);
            this.scopeSubtitleView.setEllipsize(TextUtils.TruncateAt.END);
            textColumn.addView(this.scopeSubtitleView);

            // Close button
            FrameLayout closeBtn = new FrameLayout(activity);
            closeBtn.setBackground(createBorderlessRipple(palette.ripple));
            closeBtn.setContentDescription("Close");
            closeBtn.setOnClickListener(v -> dismiss());
            TextView closeGlyph = new TextView(activity);
            closeGlyph.setText("\u2715");
            closeGlyph.setTextColor(palette.textSecondary);
            closeGlyph.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            closeGlyph.setGravity(Gravity.CENTER);
            closeBtn.addView(closeGlyph, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            ));
            headerRow.addView(closeBtn, new LinearLayout.LayoutParams(dp(activity, 40), dp(activity, 40)));

            // 3. Hairline divider
            View divider = new View(activity);
            divider.setBackgroundColor(palette.divider);
            this.sheetRoot.addView(divider, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    Math.max(1, dp(activity, 1))
            ));

            // 4. Mode chip row (Videos | Channels + inline background pagination spinner)
            LinearLayout chipRow = new LinearLayout(activity);
            chipRow.setOrientation(LinearLayout.HORIZONTAL);
            chipRow.setGravity(Gravity.CENTER_VERTICAL);
            chipRow.setPadding(dp(activity, 16), dp(activity, 10), dp(activity, 16), dp(activity, 10));
            this.sheetRoot.addView(chipRow, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            ));

            this.videosChip = createModeChip(activity, "Videos");
            this.videosChip.setOnClickListener(v -> selectMode(MODE_VIDEOS));
            LinearLayout.LayoutParams videoChipLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            videoChipLp.rightMargin = dp(activity, 8);
            chipRow.addView(this.videosChip, videoChipLp);

            this.channelsChip = createModeChip(activity, "Channels");
            this.channelsChip.setOnClickListener(v -> selectMode(MODE_CHANNELS));
            chipRow.addView(this.channelsChip, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            ));

            View spacer = new View(activity);
            chipRow.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1f));

            this.inlineProgressBar = new ProgressBar(activity, null, android.R.attr.progressBarStyleSmall);
            this.inlineProgressBar.setIndeterminate(true);
            this.inlineProgressBar.setIndeterminateTintList(ColorStateList.valueOf(palette.textMuted));
            this.inlineProgressBar.setVisibility(View.GONE);
            chipRow.addView(this.inlineProgressBar, new LinearLayout.LayoutParams(
                    dp(activity, 18),
                    dp(activity, 18)
            ));

            updateChipStyles();

            // 5. Scrollable results container capped at 60% screen height
            int maxScrollHeight = (int) (activity.getResources().getDisplayMetrics().heightPixels * 0.60f);
            MaxHeightScrollView scrollView = new MaxHeightScrollView(activity, maxScrollHeight);
            scrollView.setFillViewport(false);
            scrollView.setVerticalScrollBarEnabled(true);
            this.sheetRoot.addView(scrollView, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            ));

            this.resultsContainer = new LinearLayout(activity);
            this.resultsContainer.setOrientation(LinearLayout.VERTICAL);
            this.resultsContainer.setPadding(0, dp(activity, 4), 0, dp(activity, 20));
            scrollView.addView(this.resultsContainer, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            ));

            this.dialog.setContentView(this.sheetRoot);
            this.dialog.setOnDismissListener(d -> {
                cancelled.set(true);
                synchronized (thumbnailCache) {
                    thumbnailCache.clear();
                }
                listener.onDismissed();
            });

            Window window = this.dialog.getWindow();
            if (window != null) {
                window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                window.setGravity(Gravity.BOTTOM);
                window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                window.setDimAmount(0.55f);
            }
        }

        void show() {
            if (activity.isFinishing() || activity.isDestroyed()) {
                return;
            }
            try {
                dialog.show();
                sheetRoot.setTranslationY(dp(activity, 96));
                sheetRoot.setAlpha(0f);
                sheetRoot.animate()
                        .translationY(0f)
                        .alpha(1f)
                        .setDuration(220)
                        .setInterpolator(new DecelerateInterpolator())
                        .start();
            } catch (RuntimeException e) {
                Logger.printException(() -> "Failed to show subscriptions results sheet", e);
            }
        }

        void dismiss() {
            cancelled.set(true);
            try {
                if (dialog.isShowing()) {
                    dialog.dismiss();
                }
            } catch (RuntimeException e) {
                Logger.printDebug(() -> "Error dismissing subscriptions results sheet: " + e.getMessage());
            }
        }

        boolean isCancelled() {
            return cancelled.get() || activity.isFinishing() || activity.isDestroyed();
        }

        void setQuery(@NonNull String newQuery) {
            this.currentQuery = newQuery;
            this.queryTitleView.setText(newQuery);
        }

        void showLoading() {
            if (isCancelled()) {
                return;
            }
            scopeSubtitleView.setText(currentMode == MODE_VIDEOS
                    ? "Searching subscription videos..."
                    : "Searching subscribed channels...");
            inlineProgressBar.setVisibility(View.VISIBLE);
            resultsContainer.removeAllViews();

            FrameLayout spinnerWrap = new FrameLayout(activity);
            spinnerWrap.setPadding(0, dp(activity, 48), 0, dp(activity, 48));
            ProgressBar spinner = new ProgressBar(activity);
            spinner.setIndeterminate(true);
            spinner.setIndeterminateTintList(ColorStateList.valueOf(palette.textSecondary));
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    dp(activity, 36),
                    dp(activity, 36),
                    Gravity.CENTER
            );
            spinnerWrap.addView(spinner, lp);
            resultsContainer.addView(spinnerWrap, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            ));
        }

        void showVideos(@Nullable List<YouTubeSubscriptionsSearchRequest.VideoResult> videos, boolean isLoadingMore) {
            if (isCancelled() || currentMode != MODE_VIDEOS) {
                return;
            }
            inlineProgressBar.setVisibility(isLoadingMore ? View.VISIBLE : View.GONE);

            if (videos == null) {
                scopeSubtitleView.setText("Subscription search results");
                showMessage("Could not search subscriptions. Check your connection and try again.");
                return;
            }

            if (videos.isEmpty()) {
                if (isLoadingMore) {
                    showLoading();
                } else {
                    scopeSubtitleView.setText("0 matching videos");
                    showMessage("No matching videos found in your Subscriptions feed.");
                }
                return;
            }

            int count = videos.size();
            scopeSubtitleView.setText(isLoadingMore
                    ? count + (count == 1 ? " video found so far..." : " videos found so far...")
                    : count + (count == 1 ? " video in Subscriptions" : " videos in Subscriptions"));

            // Reuse already-bound rows by tag so streaming updates never flicker thumbnails.
            Map<String, View> existingRows = collectTaggedRows();
            resultsContainer.removeAllViews();

            for (int i = 0; i < videos.size(); i++) {
                YouTubeSubscriptionsSearchRequest.VideoResult video = videos.get(i);
                String tag = "v:" + video.videoId;
                View row = existingRows.get(tag);
                if (row == null) {
                    row = buildVideoRow(video);
                    row.setTag(tag);
                }
                resultsContainer.addView(row);
            }

            if (isLoadingMore) {
                resultsContainer.addView(createFooterSpinner());
            }
        }

        void showChannels(@Nullable List<YouTubeSubscriptionsSearchRequest.ChannelResult> channels, boolean isLoadingMore) {
            if (isCancelled() || currentMode != MODE_CHANNELS) {
                return;
            }
            inlineProgressBar.setVisibility(isLoadingMore ? View.VISIBLE : View.GONE);

            if (channels == null) {
                scopeSubtitleView.setText("Subscribed channels");
                showMessage("Could not load subscribed channels. Check your connection and try again.");
                return;
            }

            if (channels.isEmpty()) {
                if (isLoadingMore) {
                    showLoading();
                } else {
                    scopeSubtitleView.setText("0 matching channels");
                    showMessage("No matching subscribed channels found.");
                }
                return;
            }

            int count = channels.size();
            scopeSubtitleView.setText(isLoadingMore
                    ? count + (count == 1 ? " channel found so far..." : " channels found so far...")
                    : count + (count == 1 ? " subscribed channel" : " subscribed channels"));

            Map<String, View> existingRows = collectTaggedRows();
            resultsContainer.removeAllViews();

            for (int i = 0; i < channels.size(); i++) {
                YouTubeSubscriptionsSearchRequest.ChannelResult ch = channels.get(i);
                String tag = "c:" + ch.channelId;
                View row = existingRows.get(tag);
                if (row == null) {
                    row = buildChannelRow(ch);
                    row.setTag(tag);
                }
                resultsContainer.addView(row);
            }

            if (isLoadingMore) {
                resultsContainer.addView(createFooterSpinner());
            }
        }

        private void selectMode(int mode) {
            if (currentMode == mode) {
                return;
            }
            currentMode = mode;
            updateChipStyles();
            listener.onModeChanged(mode);
        }

        private void updateChipStyles() {
            styleModeChip(videosChip, currentMode == MODE_VIDEOS);
            styleModeChip(channelsChip, currentMode == MODE_CHANNELS);
        }

        private void styleModeChip(@NonNull TextView chip, boolean selected) {
            int bg = selected ? palette.chipActiveBg : palette.chipInactiveBg;
            int fg = selected ? palette.chipActiveText : palette.chipInactiveText;
            chip.setTextColor(fg);
            chip.setBackground(createRipple(bg, palette.ripple, dp(activity, 8)));
        }

        private void showMessage(@NonNull String message) {
            resultsContainer.removeAllViews();
            TextView tv = new TextView(activity);
            tv.setText(message);
            tv.setTextColor(palette.textMuted);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            tv.setGravity(Gravity.CENTER);
            tv.setPadding(dp(activity, 24), dp(activity, 42), dp(activity, 24), dp(activity, 42));
            resultsContainer.addView(tv, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            ));
        }

        private Map<String, View> collectTaggedRows() {
            Map<String, View> map = new HashMap<>();
            for (int i = 0; i < resultsContainer.getChildCount(); i++) {
                View child = resultsContainer.getChildAt(i);
                Object tag = child.getTag();
                if (tag instanceof String) {
                    map.put((String) tag, child);
                }
            }
            return map;
        }

        private View buildVideoRow(@NonNull YouTubeSubscriptionsSearchRequest.VideoResult video) {
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(activity, 16), dp(activity, 8), dp(activity, 16), dp(activity, 8));
            row.setBackground(createRipple(Color.TRANSPARENT, palette.ripple, 0));
            row.setOnClickListener(v -> {
                dismiss();
                listener.onVideoSelected(video);
            });

            // 120dp x 68dp rounded 8dp thumbnail matching official SearchResultsSheet
            FrameLayout thumbFrame = new FrameLayout(activity);
            thumbFrame.setBackground(roundedRect(palette.placeholderBg, dp(activity, 8)));
            thumbFrame.setClipToOutline(true);
            thumbFrame.setOutlineProvider(new RoundedOutlineProvider(dp(activity, 8)));
            LinearLayout.LayoutParams thumbLp = new LinearLayout.LayoutParams(
                    dp(activity, 120),
                    dp(activity, 68)
            );
            thumbLp.rightMargin = dp(activity, 12);
            row.addView(thumbFrame, thumbLp);

            ImageView thumbView = new ImageView(activity);
            thumbView.setScaleType(ImageView.ScaleType.CENTER_CROP);
            thumbFrame.addView(thumbView, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            ));
            loadImageAsync(video.thumbnailUrl, thumbView, false);

            // Text block
            LinearLayout textCol = new LinearLayout(activity);
            textCol.setOrientation(LinearLayout.VERTICAL);
            row.addView(textCol, new LinearLayout.LayoutParams(
                    0,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    1f
            ));

            TextView titleTv = new TextView(activity);
            titleTv.setText(video.title);
            titleTv.setTextColor(palette.textPrimary);
            titleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            titleTv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            titleTv.setMaxLines(2);
            titleTv.setEllipsize(TextUtils.TruncateAt.END);
            textCol.addView(titleTv);

            if (!video.metadata.isEmpty()) {
                TextView metaTv = new TextView(activity);
                metaTv.setText(video.metadata);
                metaTv.setTextColor(video.isLive ? 0xFFFF4E45 : palette.textMuted);
                metaTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                metaTv.setSingleLine(true);
                metaTv.setEllipsize(TextUtils.TruncateAt.END);
                LinearLayout.LayoutParams metaLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );
                metaLp.topMargin = dp(activity, 3);
                textCol.addView(metaTv, metaLp);
            }

            return row;
        }

        private View buildChannelRow(@NonNull YouTubeSubscriptionsSearchRequest.ChannelResult channel) {
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(activity, 16), dp(activity, 9), dp(activity, 16), dp(activity, 9));
            row.setBackground(createRipple(Color.TRANSPARENT, palette.ripple, 0));
            row.setOnClickListener(v -> {
                dismiss();
                listener.onChannelSelected(channel);
            });

            // 48dp circular avatar with monogram fallback
            int avatarSize = dp(activity, 48);
            FrameLayout avatarFrame = new FrameLayout(activity);
            avatarFrame.setBackground(circleDrawable(avatarFallbackColor(channel.name)));
            avatarFrame.setClipToOutline(true);
            avatarFrame.setOutlineProvider(new CircleOutlineProvider());
            LinearLayout.LayoutParams avatarLp = new LinearLayout.LayoutParams(avatarSize, avatarSize);
            avatarLp.rightMargin = dp(activity, 14);
            row.addView(avatarFrame, avatarLp);

            TextView monogram = new TextView(activity);
            monogram.setText(extractInitial(channel.name));
            monogram.setTextColor(Color.WHITE);
            monogram.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
            monogram.setTypeface(Typeface.DEFAULT_BOLD);
            monogram.setGravity(Gravity.CENTER);
            avatarFrame.addView(monogram, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            ));

            ImageView avatarView = new ImageView(activity);
            avatarView.setScaleType(ImageView.ScaleType.CENTER_CROP);
            avatarFrame.addView(avatarView, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            ));
            if (!channel.avatarUrl.isEmpty()) {
                loadImageAsync(channel.avatarUrl, avatarView, true);
            }

            // Channel title & subtitle
            LinearLayout textCol = new LinearLayout(activity);
            textCol.setOrientation(LinearLayout.VERTICAL);
            row.addView(textCol, new LinearLayout.LayoutParams(
                    0,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    1f
            ));

            TextView nameTv = new TextView(activity);
            nameTv.setText(channel.name);
            nameTv.setTextColor(palette.textPrimary);
            nameTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
            nameTv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            nameTv.setSingleLine(true);
            nameTv.setEllipsize(TextUtils.TruncateAt.END);
            textCol.addView(nameTv);

            String sub = !channel.subtitle.isEmpty() ? channel.subtitle : channel.handle;
            if (!sub.isEmpty()) {
                TextView subTv = new TextView(activity);
                subTv.setText(sub);
                subTv.setTextColor(palette.textMuted);
                subTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                subTv.setSingleLine(true);
                subTv.setEllipsize(TextUtils.TruncateAt.END);
                LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );
                subLp.topMargin = dp(activity, 2);
                textCol.addView(subTv, subLp);
            }

            return row;
        }

        private View createFooterSpinner() {
            FrameLayout wrap = new FrameLayout(activity);
            wrap.setPadding(0, dp(activity, 14), 0, dp(activity, 14));
            ProgressBar pb = new ProgressBar(activity);
            pb.setIndeterminate(true);
            pb.setIndeterminateTintList(ColorStateList.valueOf(palette.textMuted));
            wrap.addView(pb, new FrameLayout.LayoutParams(
                    dp(activity, 24),
                    dp(activity, 24),
                    Gravity.CENTER
            ));
            return wrap;
        }

        private void loadImageAsync(@NonNull String url, @NonNull ImageView target, boolean isAvatar) {
            if (url.isEmpty()) {
                return;
            }
            Bitmap cached;
            synchronized (thumbnailCache) {
                cached = thumbnailCache.get(url);
            }
            if (cached != null && !cached.isRecycled()) {
                target.setImageBitmap(cached);
                return;
            }

            target.setTag(url);
            IMAGE_EXECUTOR.execute(() -> {
                if (isCancelled()) {
                    return;
                }
                Bitmap bmp = downloadBitmap(url, isAvatar);
                if (bmp == null) {
                    return;
                }
                synchronized (thumbnailCache) {
                    if (!cancelled.get()) {
                        thumbnailCache.put(url, bmp);
                    }
                }
                MAIN_HANDLER.post(() -> {
                    if (isCancelled() || !url.equals(target.getTag())) {
                        return;
                    }
                    target.setAlpha(0f);
                    target.setImageBitmap(bmp);
                    target.animate().alpha(1f).setDuration(THUMBNAIL_FADE_MS).start();
                });
            });
        }

        @Nullable
        private Bitmap downloadBitmap(@NonNull String urlStr, boolean isAvatar) {
            HttpURLConnection conn = null;
            try {
                conn = (HttpURLConnection) new URL(urlStr).openConnection();
                conn.setConnectTimeout(IMAGE_CONNECT_TIMEOUT_MS);
                conn.setReadTimeout(IMAGE_READ_TIMEOUT_MS);
                conn.setUseCaches(true);
                int code = conn.getResponseCode();
                if (code < 200 || code >= 300) {
                    return null;
                }
                try (InputStream is = conn.getInputStream()) {
                    BitmapFactory.Options opts = new BitmapFactory.Options();
                    opts.inPreferredConfig = Bitmap.Config.RGB_565;
                    if (isAvatar) {
                        opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
                    }
                    return BitmapFactory.decodeStream(is, null, opts);
                }
            } catch (IOException | RuntimeException e) {
                Logger.printDebug(() -> "Thumbnail load failed: " + urlStr + " (" + e.getMessage() + ")");
                return null;
            } finally {
                if (conn != null) {
                    conn.disconnect();
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // Vector icon drawable (exact match for res/drawable/morphe_subscriptions_search_button.xml)
    // -------------------------------------------------------------------------

    /**
     * Renders the exact 24x24 Subscriptions search icon: official Morphe outer magnifying glass
     * with YouTube's Subscriptions tab icon centered inside the lens.
     */
    static final class SubscriptionsSearchIconDrawable extends Drawable {
        private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path cardPath = new Path();
        private final RectF cardRect = new RectF();
        private int color;

        SubscriptionsSearchIconDrawable(int color) {
            this.color = color;
            strokePaint.setStyle(Paint.Style.STROKE);
            strokePaint.setStrokeCap(Paint.Cap.ROUND);
            strokePaint.setStrokeJoin(Paint.Join.ROUND);

            barPaint.setStyle(Paint.Style.STROKE);
            barPaint.setStrokeCap(Paint.Cap.ROUND);

            fillPaint.setStyle(Paint.Style.FILL);
            cardPath.setFillType(Path.FillType.EVEN_ODD);
            applyColor();
        }

        void setIconColor(int newColor) {
            if (this.color != newColor) {
                this.color = newColor;
                applyColor();
                invalidateSelf();
            }
        }

        private void applyColor() {
            strokePaint.setColor(color);
            barPaint.setColor(color);
            fillPaint.setColor(color);
        }

        @Override
        public void draw(@NonNull Canvas canvas) {
            Rect bounds = getBounds();
            if (bounds.isEmpty()) {
                return;
            }
            float size = Math.min(bounds.width(), bounds.height());
            float scale = size / 24f;
            float dx = bounds.left + (bounds.width() - size) * 0.5f;
            float dy = bounds.top + (bounds.height() - size) * 0.5f;

            canvas.save();
            canvas.translate(dx, dy);

            // Outer magnifying glass (exact official Morphe geometry: center (11, 11), r = 8)
            strokePaint.setStrokeWidth(2.0f * scale);
            canvas.drawCircle(11f * scale, 11f * scale, 8f * scale, strokePaint);
            canvas.drawLine(16.66f * scale, 16.66f * scale, 21f * scale, 21f * scale, strokePaint);

            // Subscriptions top two stacked bars
            barPaint.setStrokeWidth(1.2f * scale);
            canvas.drawLine(8.5f * scale, 6.8f * scale, 13.5f * scale, 6.8f * scale, barPaint);
            canvas.drawLine(7.5f * scale, 8.4f * scale, 14.5f * scale, 8.4f * scale, barPaint);

            // Subscriptions bottom rounded video card with centered play triangle cutout
            cardPath.reset();
            cardRect.set(6.7f * scale, 9.9f * scale, 15.3f * scale, 15.2f * scale);
            cardPath.addRoundRect(cardRect, 0.9f * scale, 0.9f * scale, Path.Direction.CW);

            cardPath.moveTo(10.0f * scale, 11.15f * scale);
            cardPath.lineTo(10.0f * scale, 13.95f * scale);
            cardPath.lineTo(12.55f * scale, 12.55f * scale);
            cardPath.close();

            canvas.drawPath(cardPath, fillPaint);
            canvas.restore();
        }

        @Override
        public void setAlpha(int alpha) {
            strokePaint.setAlpha(alpha);
            barPaint.setAlpha(alpha);
            fillPaint.setAlpha(alpha);
            invalidateSelf();
        }

        @Override
        public void setColorFilter(@Nullable ColorFilter colorFilter) {
            strokePaint.setColorFilter(colorFilter);
            barPaint.setColorFilter(colorFilter);
            fillPaint.setColorFilter(colorFilter);
            invalidateSelf();
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    // -------------------------------------------------------------------------
    // Theme & UI helpers
    // -------------------------------------------------------------------------

    static final class ThemePalette {
        final int dialogSurface;
        final int sheetSurface;
        final int inputBackground;
        final int inputBorder;
        final int textPrimary;
        final int textSecondary;
        final int textMuted;
        final int divider;
        final int handleColor;
        final int ripple;
        final int primaryButtonBg;
        final int primaryButtonText;
        final int chipActiveBg;
        final int chipActiveText;
        final int chipInactiveBg;
        final int chipInactiveText;
        final int placeholderBg;

        private ThemePalette(boolean isDark) {
            if (isDark) {
                dialogSurface = 0xFF212121;
                sheetSurface = 0xFF181818;
                inputBackground = 0xFF2B2B2B;
                inputBorder = 0x33FFFFFF;
                textPrimary = 0xFFF1F1F1;
                textSecondary = 0xFFCCCCCC;
                textMuted = 0xFFAAAAAA;
                divider = 0x1FFFFFFF;
                handleColor = 0x38FFFFFF;
                ripple = 0x26FFFFFF;
                primaryButtonBg = 0xFFF1F1F1;
                primaryButtonText = 0xFF0F0F0F;
                chipActiveBg = 0xFFF1F1F1;
                chipActiveText = 0xFF0F0F0F;
                chipInactiveBg = 0xFF2B2B2B;
                chipInactiveText = 0xFFF1F1F1;
                placeholderBg = 0xFF2B2B2B;
            } else {
                dialogSurface = 0xFFFFFFFF;
                sheetSurface = 0xFFFFFFFF;
                inputBackground = 0xFFF2F2F2;
                inputBorder = 0x24000000;
                textPrimary = 0xFF0F0F0F;
                textSecondary = 0xFF3F3F3F;
                textMuted = 0xFF606060;
                divider = 0x1F000000;
                handleColor = 0x38000000;
                ripple = 0x1F000000;
                primaryButtonBg = 0xFF0F0F0F;
                primaryButtonText = 0xFFFFFFFF;
                chipActiveBg = 0xFF0F0F0F;
                chipActiveText = 0xFFFFFFFF;
                chipInactiveBg = 0xFFF2F2F2;
                chipInactiveText = 0xFF0F0F0F;
                placeholderBg = 0xFFE5E5E5;
            }
        }

        static ThemePalette of(@NonNull Context context) {
            int uiMode = context.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK;
            return new ThemePalette(uiMode == Configuration.UI_MODE_NIGHT_YES);
        }
    }

    private static final class MaxHeightScrollView extends ScrollView {
        private final int maxHeightPx;

        MaxHeightScrollView(@NonNull Context context, int maxHeightPx) {
            super(context);
            this.maxHeightPx = maxHeightPx;
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int constrained = MeasureSpec.makeMeasureSpec(maxHeightPx, MeasureSpec.AT_MOST);
            super.onMeasure(widthMeasureSpec, constrained);
        }
    }

    private static final class RoundedOutlineProvider extends ViewOutlineProvider {
        private final float radiusPx;

        RoundedOutlineProvider(float radiusPx) {
            this.radiusPx = radiusPx;
        }

        @Override
        public void getOutline(View view, Outline outline) {
            outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radiusPx);
        }
    }

    private static final class CircleOutlineProvider extends ViewOutlineProvider {
        @Override
        public void getOutline(View view, Outline outline) {
            outline.setOval(0, 0, view.getWidth(), view.getHeight());
        }
    }

    private static TextView createDialogButton(
            @NonNull Context context,
            @NonNull String label,
            int textColor,
            int bgColor,
            int rippleColor
    ) {
        TextView btn = new TextView(context);
        btn.setText(label);
        btn.setTextColor(textColor);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        btn.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        btn.setPadding(dp(context, 18), dp(context, 10), dp(context, 18), dp(context, 10));
        btn.setBackground(createRipple(bgColor, rippleColor, dp(context, 20)));
        return btn;
    }

    private static TextView createModeChip(@NonNull Context context, @NonNull String label) {
        TextView chip = new TextView(context);
        chip.setText(label);
        chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        chip.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        chip.setPadding(dp(context, 14), dp(context, 7), dp(context, 14), dp(context, 7));
        return chip;
    }

    private static GradientDrawable roundedRect(int color, float radiusPx) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(color);
        gd.setCornerRadius(radiusPx);
        return gd;
    }

    private static GradientDrawable topRoundedRect(int color, float radiusPx) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(color);
        gd.setCornerRadii(new float[]{
                radiusPx, radiusPx,
                radiusPx, radiusPx,
                0f, 0f,
                0f, 0f
        });
        return gd;
    }

    private static GradientDrawable roundedBorderRect(int bgColor, int strokeColor, int strokeWidthPx, float radiusPx) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(bgColor);
        gd.setStroke(strokeWidthPx, strokeColor);
        gd.setCornerRadius(radiusPx);
        return gd;
    }

    private static GradientDrawable circleDrawable(int color) {
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.OVAL);
        gd.setColor(color);
        return gd;
    }

    private static Drawable createRipple(int bgColor, int rippleColor, float radiusPx) {
        GradientDrawable content = roundedRect(bgColor, radiusPx);
        GradientDrawable mask = roundedRect(Color.WHITE, radiusPx);
        return new RippleDrawable(ColorStateList.valueOf(rippleColor), content, mask);
    }

    private static Drawable createBorderlessRipple(int rippleColor) {
        return new RippleDrawable(ColorStateList.valueOf(rippleColor), null, null);
    }

    private static int avatarFallbackColor(@NonNull String name) {
        final int[] palette = {
                0xFFD32F2F, 0xFFC2185B, 0xFF7B1FA2, 0xFF512DA8,
                0xFF1976D2, 0xFF00796B, 0xFF388E3C, 0xFFE64A19
        };
        return palette[Math.abs(name.hashCode()) % palette.length];
    }

    private static String extractInitial(@NonNull String name) {
        String trimmed = name.trim();
        if (trimmed.isEmpty()) {
            return "?";
        }
        return trimmed.substring(0, 1).toUpperCase(Locale.ROOT);
    }

    static int dp(@NonNull Context context, float dp) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                dp,
                context.getResources().getDisplayMetrics()
        ));
    }
}
