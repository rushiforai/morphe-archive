/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5200
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.utils;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Outline;
import android.graphics.Typeface;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.net.HttpURLConnection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import app.morphe.extension.shared.requests.Requester;
import app.morphe.extension.shared.settings.search.BaseSearchViewController;
import app.morphe.extension.shared.ui.CustomDialog;
import app.morphe.extension.shared.ui.Dim;
import app.morphe.extension.shared.ui.SheetBottomDialog;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.dearrow.DeArrowPatch;
import app.morphe.extension.youtube.patches.originaltitles.RestoreOriginalTitlesPatch;
import app.morphe.extension.youtube.patches.utils.requests.ChannelSearchRequest.ChannelSearchResult;
import app.morphe.extension.youtube.utils.ThemeUtils;

/**
 * Sheet with the videos found by a search inside a page, such as a channel or a playlist.
 * It is shown right away, with a loading animation until the search finds any video.
 */
public final class SearchResultsSheet {

    /**
     * Number of videos shown at first, and added each time "Show more" is tapped.
     * Every row has its own views and thumbnail, and the list is not recycled,
     * so thousands of results at once freeze the app.
     */
    private static final int VIDEO_BATCH_SIZE = 50;

    private static final int ANIMATION_DURATION_MILLISECONDS = 300;

    private static final int THUMBNAIL_WIDTH = Dim.dp(120);
    private static final int THUMBNAIL_HEIGHT = Dim.dp(68);
    private static final int THUMBNAIL_CORNER_RADIUS = Dim.dp(8);
    private static final int THUMBNAIL_TIMEOUT_MILLISECONDS = 10 * 1000;

    /**
     * Share of the screen height the results take up at most.
     */
    private static final int LIST_MAX_HEIGHT_PERCENT = 60;

    /**
     * Bitmaps are large, so they are kept only while a result list is open.
     */
    private static final Map<String, Bitmap> thumbnailCache = Collections.synchronizedMap(
            Utils.createSizeRestrictedMap(40));

    private final Activity activity;
    private final String scopeText;
    private final Consumer<String> onVideoPicked;
    private final SheetBottomDialog.SlideDialog dialog;
    private final TextView scopeView;
    private final LinearLayout listContainer;
    private final ScrollView scrollView;
    private boolean isScopeNameSet;
    private int visibleVideoCount = VIDEO_BATCH_SIZE;

    /**
     * Shows the sheet.
     *
     * @param scopeText     Tells the scope of the search under the words searched, such as
     *                      "Channel search results". The name of the scope is added after it once known.
     * @param bar           Shown between the header and the results, such as a button to sort the results.
     * @param onVideoPicked Called with the id of the picked video, after the sheet is closed.
     * @param onDismiss     Called when the sheet is closed.
     */
    public SearchResultsSheet(Activity activity, String query, String scopeText, @Nullable View bar,
                              Consumer<String> onVideoPicked, Runnable onDismiss) {
        this.activity = activity;
        this.scopeText = scopeText;
        this.onVideoPicked = onVideoPicked;

        LinearLayout mainLayout = SheetBottomDialog.createMainLayout(activity, null);
        scopeView = new TextView(activity);
        mainLayout.addView(createHeader(query));
        mainLayout.addView(createDivider());
        if (bar != null) {
            mainLayout.addView(bar);
        }

        listContainer = new LinearLayout(activity);
        listContainer.setOrientation(LinearLayout.VERTICAL);
        listContainer.setPadding(0, 0, 0, Dim.dp16);

        scrollView = SheetBottomDialog.createCappedScrollView(activity, LIST_MAX_HEIGHT_PERCENT);
        scrollView.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f));
        scrollView.addView(listContainer);
        mainLayout.addView(scrollView);
        showState(null);

        dialog = SheetBottomDialog.createSlideDialog(activity, mainLayout, ANIMATION_DURATION_MILLISECONDS);
        dialog.setOnDismissListener(dismissed -> {
            onDismiss.run();
            thumbnailCache.clear();
        });
        dialog.show();
    }

    public boolean isShowing() {
        return dialog.isShowing();
    }

    public void dismiss() {
        dialog.dismiss();
    }

    /**
     * Adds the name of the scope, such as the name of the channel, after the scope text.
     * Only the first name counts.
     */
    @SuppressLint("SetTextI18n")
    public void setScopeName(String name) {
        if (isScopeNameSet || name.isEmpty()) {
            return;
        }

        isScopeNameSet = true;
        scopeView.setText(scopeText + "  •  " + name);
    }

    /**
     * Replaces the results with a loading animation, or with a message.
     *
     * @param message Null to show that the results are loading.
     */
    public void showState(@Nullable String message) {
        listContainer.removeAllViews();

        if (message == null) {
            // Takes up the room of the results, so the dialog does not grow when they show.
            FrameLayout loading = new FrameLayout(activity);
            loading.addView(createLoadingView(activity), new FrameLayout.LayoutParams(
                    Dim.dp36, Dim.dp36, Gravity.CENTER));
            listContainer.addView(loading, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    Dim.getScreenHeight() * LIST_MAX_HEIGHT_PERCENT / 100));
            return;
        }

        TextView messageView = new TextView(activity);
        messageView.setText(message);
        messageView.setTextColor(ThemeUtils.getAppForegroundColor());
        messageView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        messageView.setAlpha(0.7f);
        messageView.setGravity(Gravity.CENTER);
        messageView.setPadding(Dim.dp32, Dim.dp36, Dim.dp32, Dim.dp28);
        listContainer.addView(messageView);
    }

    /**
     * Scrolls to the first result, and shows only the first videos again,
     * such as when the results are sorted differently.
     */
    public void scrollToTop() {
        scrollView.scrollTo(0, 0);
        visibleVideoCount = VIDEO_BATCH_SIZE;
    }

    /**
     * Shows the videos instead of the results that are shown, at the same scroll position. Only the
     * first videos are shown, followed by a button that shows more of them.
     *
     * @param isLoadingMore Whether more videos are still searched for, which shows a loading
     *                      animation after the videos.
     */
    public void showVideos(List<ChannelSearchResult> videos, boolean isLoadingMore) {
        final int scrollY = scrollView.getScrollY();
        final int visibleCount = Math.min(visibleVideoCount, videos.size());
        Map<String, View> existingRows = getRows();
        listContainer.removeAllViews();

        for (ChannelSearchResult video : videos.subList(0, visibleCount)) {
            // Rows of the same video are reused, so their thumbnail does not load again. Each row is reused
            // only once, as a playlist can have the same video twice.
            View row = existingRows.remove(video.videoId);
            listContainer.addView(row == null ? createVideoRow(video) : row);
        }

        if (visibleCount < videos.size()) {
            listContainer.addView(createShowMoreButton(videos, isLoadingMore));
        }

        if (isLoadingMore) {
            FrameLayout loading = new FrameLayout(activity);
            loading.setPadding(0, Dim.dp8, 0, Dim.dp8);
            loading.addView(createLoadingView(activity),
                    new FrameLayout.LayoutParams(Dim.dp24, Dim.dp24, Gravity.CENTER));
            listContainer.addView(loading);
        }

        if (scrollY > 0) {
            scrollView.scrollTo(0, scrollY);
        }
    }

    /**
     * @return The rows that are shown, by the id of their video.
     */
    private Map<String, View> getRows() {
        final int count = listContainer.getChildCount();
        Map<String, View> rows = new HashMap<>(2 * count);
        for (int i = 0; i < count; i++) {
            View child = listContainer.getChildAt(i);
            if (child.getTag() instanceof String videoId) {
                rows.put(videoId, child);
            }
        }
        return rows;
    }

    private View createShowMoreButton(List<ChannelSearchResult> videos, boolean isLoadingMore) {
        Button showMore = CustomDialog.createButton(activity, null, str("morphe_search_results_show_more"), () -> {
            visibleVideoCount += VIDEO_BATCH_SIZE;
            showVideos(videos, isLoadingMore);
        }, false, false);

        LinearLayout footer = new LinearLayout(activity);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, Dim.dp8, 0, Dim.dp8);
        footer.addView(showMore, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, Dim.dp36));
        return footer;
    }

    /**
     * The query alone reads like a global search, so the scope of the search is shown under it.
     */
    private View createHeader(String query) {
        final int foregroundColor = ThemeUtils.getAppForegroundColor();

        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(Dim.dp16, Dim.dp8, Dim.dp16, Dim.dp12);

        ImageView icon = new ImageView(activity);
        icon.setImageDrawable(BaseSearchViewController.getSearchIconDrawable());
        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(Dim.dp24, Dim.dp24);
        iconParams.setMarginEnd(Dim.dp16);
        icon.setLayoutParams(iconParams);
        header.addView(icon);

        LinearLayout text = new LinearLayout(activity);
        text.setOrientation(LinearLayout.VERTICAL);
        text.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        TextView queryView = new TextView(activity);
        queryView.setText(query);
        queryView.setTextColor(foregroundColor);
        queryView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        queryView.setTypeface(Typeface.DEFAULT_BOLD);
        queryView.setSingleLine();
        queryView.setEllipsize(TextUtils.TruncateAt.END);
        text.addView(queryView);

        scopeView.setText(scopeText);
        scopeView.setTextColor(foregroundColor);
        scopeView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        scopeView.setAlpha(0.7f);
        scopeView.setSingleLine();
        scopeView.setEllipsize(TextUtils.TruncateAt.END);
        text.addView(scopeView);

        header.addView(text);
        return header;
    }

    private View createDivider() {
        View divider = new View(activity);
        divider.setBackgroundColor(ThemeUtils.getAppForegroundColor());
        divider.setAlpha(0.12f);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Dim.dp1);
        params.setMargins(0, 0, 0, Dim.dp4);
        divider.setLayoutParams(params);
        return divider;
    }

    private View createVideoRow(ChannelSearchResult video) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(Dim.dp16, Dim.dp8, Dim.dp16, Dim.dp8);
        row.setBackgroundResource(ThemeUtils.getThemeResourceId(activity,
                android.R.attr.selectableItemBackground));
        row.addView(createVideoThumbnail(video));
        row.addView(createVideoText(video));

        String videoId = video.videoId;
        row.setTag(videoId);
        row.setOnClickListener(view -> {
            dialog.dismiss();
            Utils.runOnMainThreadDelayed(() -> onVideoPicked.accept(videoId), ANIMATION_DURATION_MILLISECONDS);
        });
        return row;
    }

    private View createVideoThumbnail(ChannelSearchResult video) {
        ImageView thumbnail = new ImageView(activity);
        thumbnail.setScaleType(ImageView.ScaleType.CENTER_CROP);
        thumbnail.setClipToOutline(true);
        thumbnail.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(),
                        THUMBNAIL_CORNER_RADIUS);
            }
        });
        LinearLayout.LayoutParams thumbnailParams =
                new LinearLayout.LayoutParams(THUMBNAIL_WIDTH, THUMBNAIL_HEIGHT);
        thumbnailParams.setMarginEnd(Dim.dp12);
        thumbnail.setLayoutParams(thumbnailParams);
        loadThumbnail(thumbnail, video.thumbnailUrl);

        return thumbnail;
    }

    private View createVideoText(ChannelSearchResult video) {
        LinearLayout text = new LinearLayout(activity);
        text.setOrientation(LinearLayout.VERTICAL);
        text.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        TextView title = new TextView(activity);
        title.setText(video.title);
        RestoreOriginalTitlesPatch.restoreOriginalTitle(title, video.videoId);
        title.setTextColor(ThemeUtils.getAppForegroundColor());
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        title.setMaxLines(2);
        text.addView(title);

        if (!video.metadata.isEmpty()) {
            TextView metadata = new TextView(activity);
            metadata.setText(video.metadata);
            metadata.setTextColor(ThemeUtils.getAppForegroundColor());
            metadata.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            metadata.setAlpha(0.7f);
            metadata.setSingleLine();
            text.addView(metadata);
        }

        return text;
    }

    public static ProgressBar createLoadingView(Activity activity) {
        ProgressBar loadingView = new ProgressBar(activity);
        loadingView.setIndeterminate(true);
        loadingView.setIndeterminateTintList(ColorStateList.valueOf(ThemeUtils.getAppForegroundColor()));
        return loadingView;
    }

    private static void loadThumbnail(ImageView view, String url) {
        if (url.isEmpty()) {
            return;
        }

        Bitmap cached = thumbnailCache.get(url);
        if (cached != null) {
            view.setAlpha(1.0f);
            view.setImageBitmap(cached);
            return;
        }

        WeakReference<ImageView> viewRef = new WeakReference<>(view);
        Utils.runOnBackgroundThread(() -> {
            try {
                // The thumbnail can be replaced by DeArrow, which can wait for DeArrow off the main thread.
                String replacementUrl = DeArrowPatch.overrideImageURL(url);
                Bitmap downloaded = downloadThumbnail(replacementUrl);
                if (downloaded == null && !replacementUrl.equals(url)) {
                    // The replacement can be not available, such as a still capture of a live stream.
                    downloaded = downloadThumbnail(url);
                }
                if (downloaded == null) {
                    return;
                }
                Bitmap bitmap = downloaded;

                thumbnailCache.put(url, bitmap);
                Utils.runOnMainThread(() -> {
                    ImageView target = viewRef.get();
                    if (target != null) {
                        target.setAlpha(0.0f);
                        target.setImageBitmap(bitmap);
                        target.animate().alpha(1.0f).setDuration(200).start();
                    }
                });
            } catch (Exception ex) {
                Logger.printException(() -> "loadThumbnail failure", ex);
            }
        });
    }

    /**
     * @return The thumbnail, or null if it could not be loaded.
     */
    @Nullable
    private static Bitmap downloadThumbnail(String url) {
        try {
            HttpURLConnection connection = Requester.openConnection(url);
            connection.setConnectTimeout(THUMBNAIL_TIMEOUT_MILLISECONDS);
            connection.setReadTimeout(THUMBNAIL_TIMEOUT_MILLISECONDS);
            // A response without an image, such as no content, is not decoded.
            if (connection.getResponseCode() != Requester.HTTP_STATUS_CODE_SUCCESS) {
                return null;
            }
            try (InputStream stream = connection.getInputStream()) {
                return BitmapFactory.decodeStream(stream);
            }
        } catch (Exception ex) {
            Logger.printInfo(() -> "Could not load thumbnail: " + url, ex);
            return null;
        }
    }
}
