/*
 * Copyright (C) 2026 toidicakhia, RyuuseiAkira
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
package me.toidicakhia.extension.locket.history;

import static me.toidicakhia.extension.locket.ui.LocketUiKit.toast;
import static me.toidicakhia.extension.locket.ui.LocketUiKit.dp;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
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
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.ui.LocketBottomSheetChrome;
import me.toidicakhia.extension.locket.ui.LocketUiKit;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectMethod;

/**
 * Dark rounded bottom sheet displaying offline cached bookmarked moments with inline search,
 * off-thread thumbnail decoding, gallery export, Android Sharesheet sharing (clone-safe
 * {@code context.getPackageName()} authority), and bookmark removal.
 *
 * <p>Adapted from {@code RyuuseiAkira/locket-patches} (GPL-3.0).
 */
@SuppressWarnings("unused")
public final class LocketBookmarksDialog extends Dialog {

    private static final int COLOR_SHEET_BG = 0xFF171717;
    private static final int COLOR_CARD_BG = 0xFF242326;
    private static final int COLOR_SUBCARD_BG = 0xFF1B1A1D;
    private static final int COLOR_STROKE = 0x1AFFFFFF;
    private static final int COLOR_GOLD = 0xFFFFB800;
    private static final int COLOR_GOLD_TINT = 0x26FFB800;
    private static final int COLOR_LIVE_TEXT = 0xFF4ADE80;
    private static final int COLOR_DANGER = 0xFFFF453A;
    private static final int COLOR_DANGER_TINT = 0x26FF453A;
    private static final int COLOR_WHITE = 0xFFFFFFFF;
    private static final int COLOR_WHITE_88 = 0xE0FFFFFF;
    private static final int COLOR_WHITE_60 = 0x99FFFFFF;
    private static final int COLOR_WHITE_50 = 0x80FFFFFF;
    private static final int COLOR_WHITE_08 = 0x14FFFFFF;

    private static final long SEARCH_DEBOUNCE_MS = 150L;
    private static final int PAGE_SIZE = 40;

    private static final ExecutorService THUMB_EXECUTOR = Executors.newFixedThreadPool(2, r -> {
        Thread t = new Thread(r, "LocketBookmarkThumbs");
        t.setDaemon(true);
        return t;
    });

    private final WeakReference<Activity> hostRef;
    private final Runnable onChanged;
    private final float d;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final List<ImageView> activeThumbViews = new ArrayList<>();
    private final Runnable searchDebounceRunnable = this::renderList;

    private FrameLayout backdropView;
    private LinearLayout sheetView;
    private TextView countSubtitle;
    private LinearLayout listCard;
    private List<LocketBookmarksStore.BookmarkEntry> allEntries = new ArrayList<>();
    private List<LocketBookmarksStore.BookmarkEntry> filteredEntries = new ArrayList<>();
    private int renderedCount = 0;
    private View loadMoreRow;
    private String currentQuery = "";
    private volatile int renderGeneration = 0;
    private volatile boolean dismissed = false;
    private DetailSheet activeDetailSheet;

    public static Dialog show(Activity hostActivity) {
        return show(hostActivity, null);
    }

    public static Dialog show(Activity hostActivity, Runnable onChanged) {
        if (!isAlive(hostActivity)) {
            return null;
        }
        LocketBookmarksDialog dialog = new LocketBookmarksDialog(hostActivity, onChanged);
        try {
            dialog.show();
            LocketUiKit.trackDialogForLifecycle(hostActivity, dialog);
            return dialog.isShowing() ? dialog : null;
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    private LocketBookmarksDialog(Activity hostActivity, Runnable onChanged) {
        super(hostActivity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostRef = new WeakReference<>(hostActivity);
        this.onChanged = onChanged;
        this.d = density(hostActivity);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        LocketBookmarksStore.init(hostActivity);
        buildUi(hostActivity);
        reloadBookmarksAsync();
    }

    @Override
    protected void onStart() {
        super.onStart();
        LocketBottomSheetChrome.configureWindow(getWindow(), backdropView, sheetView, dp(d, 48), dp(d, 20), true);
    }

    private void buildUi(Activity activity) {
        FrameLayout backdrop = new FrameLayout(activity);
        backdrop.setLayoutParams(
                new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        backdrop.setBackgroundColor(0x99000000);
        backdrop.setOnClickListener(v -> dismiss());

        LinearLayout sheet = new LinearLayout(activity);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setClickable(true);
        sheet.setBackground(LocketBottomSheetChrome.buildSheetBackground(d, COLOR_SHEET_BG, COLOR_STROKE));
        FrameLayout.LayoutParams sheetLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT, Gravity.BOTTOM);
        sheetLp.topMargin = dp(d, 48);
        sheet.setLayoutParams(sheetLp);
        sheet.setPadding(0, dp(d, 10), 0, dp(d, 20));

        sheet.addView(LocketBottomSheetChrome.buildGrabber(activity, d, 0x4DFFFFFF));
        sheet.addView(buildHeader(activity));

        // Search input
        LinearLayout searchWrap = new LinearLayout(activity);
        searchWrap.setPadding(dp(d, 16), dp(d, 4), dp(d, 16), dp(d, 8));
        LinearLayout searchBox = LocketBottomSheetChrome.buildCard(activity, d, COLOR_CARD_BG, COLOR_STROKE);
        searchBox.setPadding(dp(d, 14), dp(d, 9), dp(d, 14), dp(d, 9));
        EditText searchInput = new EditText(activity);
        searchInput.setHint(LocketStrings.t("locket.search_bookmarks_by_caption_or_friend"));
        searchInput.setHintTextColor(COLOR_WHITE_50);
        searchInput.setTextColor(COLOR_WHITE);
        searchInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        searchInput.setTypeface(LocketVipDialog.resolveTypeface(activity, false));
        searchInput.setSingleLine(true);
        searchInput.setInputType(InputType.TYPE_CLASS_TEXT);
        searchInput.setBackground(null);
        searchInput.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void afterTextChanged(Editable s) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentQuery = s != null ? s.toString().trim().toLowerCase(Locale.ROOT) : "";
                mainHandler.removeCallbacks(searchDebounceRunnable);
                mainHandler.postDelayed(searchDebounceRunnable, SEARCH_DEBOUNCE_MS);
            }
        });
        searchBox.addView(searchInput);
        searchWrap.addView(searchBox);
        sheet.addView(searchWrap);

        ScrollView scroll = new ScrollView(activity);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        scroll.setVerticalScrollBarEnabled(false);

        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(d, 16), dp(d, 4), dp(d, 16), dp(d, 24));

        listCard = LocketBottomSheetChrome.buildCard(activity, d, COLOR_CARD_BG, COLOR_STROKE);
        content.addView(listCard);

        scroll.addView(content);
        sheet.addView(scroll);
        backdrop.addView(sheet);
        this.backdropView = backdrop;
        this.sheetView = sheet;
        setContentView(backdrop);

        setOnShowListener(ignored -> LocketBottomSheetChrome.animateEntrance(sheet, d));
        setOnDismissListener(ignored -> cleanupOnDismiss());
    }

    private View buildHeader(Activity activity) {
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(d, 20), dp(d, 6), dp(d, 16), dp(d, 8));

        LinearLayout col = new LinearLayout(activity);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView title = new TextView(activity);
        title.setText(LocketStrings.t("locket.bookmarks_vault"));
        title.setTextColor(COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
        title.setTypeface(LocketVipDialog.resolveTypeface(activity, true));
        col.addView(title);

        countSubtitle = new TextView(activity);
        countSubtitle.setText(LocketStrings.t("locket.loading"));
        countSubtitle.setTextColor(COLOR_WHITE_60);
        countSubtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        countSubtitle.setTypeface(LocketVipDialog.resolveTypeface(activity, false));
        col.addView(countSubtitle);
        header.addView(col);

        TextView viewInFeedBtn = new TextView(activity);
        viewInFeedBtn.setText(LocketStrings.t("locket.view_in_feed"));
        viewInFeedBtn.setTextColor(COLOR_GOLD);
        viewInFeedBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        viewInFeedBtn.setTypeface(LocketVipDialog.resolveTypeface(activity, true));
        viewInFeedBtn.setGravity(Gravity.CENTER);
        viewInFeedBtn.setPadding(dp(d, 12), dp(d, 7), dp(d, 12), dp(d, 7));
        GradientDrawable feedBg = new GradientDrawable();
        feedBg.setColor(COLOR_GOLD_TINT);
        feedBg.setCornerRadius(dp(d, 16));
        feedBg.setStroke(dp(d, 1), 0x4DFFB800);
        viewInFeedBtn.setBackground(feedBg);
        LinearLayout.LayoutParams feedLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        feedLp.rightMargin = dp(d, 8);
        viewInFeedBtn.setLayoutParams(feedLp);
        viewInFeedBtn.setOnClickListener(v -> {
            Activity a = hostRef.get();
            if (!isAlive(a)) return;
            LocketHistoryFilterDialog.setBookmarksFeedMode(true);
            toast(a, LocketStrings.t("locket.bookmarks_feed_active"));
            dismiss();
            notifyChanged();
        });
        header.addView(viewInFeedBtn);

        header.addView(LocketBottomSheetChrome.buildCloseButton(activity, d, COLOR_WHITE_88, COLOR_WHITE_08,
                LocketStrings.t("locket.close_bookmarks"), this::dismiss));
        return header;
    }

    private void cleanupOnDismiss() {
        dismissed = true;
        renderGeneration++;
        mainHandler.removeCallbacks(searchDebounceRunnable);
        if (activeDetailSheet != null) {
            DetailSheet child = activeDetailSheet;
            activeDetailSheet = null;
            try {
                if (child.isShowing()) {
                    child.dismiss();
                }
            } catch (RuntimeException ignored) {
            }
        }
        clearActiveThumbnails();
    }

    private void clearActiveThumbnails() {
        for (ImageView iv : activeThumbViews) {
            if (iv != null) {
                iv.setImageDrawable(null);
            }
        }
        activeThumbViews.clear();
    }

    private void reloadBookmarksAsync() {
        final Activity act = hostRef.get();
        if (!isAlive(act)) {
            return;
        }
        final Context appCtx = act.getApplicationContext() != null ? act.getApplicationContext() : act;
        LocketBookmarksStore.executeIo(() -> {
            List<LocketBookmarksStore.BookmarkEntry> loaded = LocketBookmarksStore.listBookmarks(appCtx);
            mainHandler.post(() -> {
                Activity a = hostRef.get();
                if (dismissed || !isAlive(a)) {
                    return;
                }
                allEntries = new ArrayList<>(loaded);
                int count = allEntries.size();
                countSubtitle.setText(count == 1 ? LocketStrings.t("locket.1_saved_moment") : LocketStrings.t("locket.d_saved_moments", count));
                renderList();
            });
        });
    }

    private void renderList() {
        Activity activity = hostRef.get();
        if (dismissed || !isAlive(activity)) {
            return;
        }
        clearActiveThumbnails();
        final int gen = ++renderGeneration;
        listCard.removeAllViews();
        renderedCount = 0;
        loadMoreRow = null;

        List<LocketBookmarksStore.BookmarkEntry> filtered = new ArrayList<>();
        for (LocketBookmarksStore.BookmarkEntry entry : allEntries) {
            if (currentQuery.isEmpty()) {
                filtered.add(entry);
                continue;
            }
            String sender = resolveSenderLabel(entry).toLowerCase(Locale.ROOT);
            String cap = entry.caption.toLowerCase(Locale.ROOT);
            if (cap.contains(currentQuery) || sender.contains(currentQuery)) {
                filtered.add(entry);
            }
        }
        filteredEntries = filtered;

        if (filtered.isEmpty()) {
            TextView empty = new TextView(activity);
            empty.setText(
                    allEntries.isEmpty()
                            ? LocketStrings.t("locket.no_bookmarked_moments_yet_tap_the_bookmark_ribbon_in_history")
                            : LocketStrings.t("locket.no_bookmarks_match_s", currentQuery));
            empty.setTextColor(COLOR_WHITE_60);
            empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            empty.setTypeface(LocketVipDialog.resolveTypeface(activity, false));
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(dp(d, 20), dp(d, 32), dp(d, 20), dp(d, 32));
            listCard.addView(empty);
            return;
        }

        appendNextPage(activity, gen);
    }

    private void appendNextPage(Activity activity, int gen) {
        if (dismissed || gen != renderGeneration || !isAlive(activity)) {
            return;
        }
        if (loadMoreRow != null) {
            listCard.removeView(loadMoreRow);
            loadMoreRow = null;
        }
        int end = Math.min(filteredEntries.size(), renderedCount + PAGE_SIZE);
        for (int i = renderedCount; i < end; i++) {
            if (i > 0) {
                View divider = new View(activity);
                divider.setBackgroundColor(COLOR_WHITE_08);
                LinearLayout.LayoutParams divLp =
                        new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(d, 1)));
                divLp.leftMargin = dp(d, 82);
                listCard.addView(divider, divLp);
            }
            listCard.addView(buildBookmarkRow(activity, filteredEntries.get(i), gen));
        }
        renderedCount = end;

        int remaining = filteredEntries.size() - renderedCount;
        if (remaining > 0) {
            LinearLayout moreContainer = new LinearLayout(activity);
            moreContainer.setOrientation(LinearLayout.VERTICAL);

            View divider = new View(activity);
            divider.setBackgroundColor(COLOR_WHITE_08);
            moreContainer.addView(divider,
                    new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(d, 1))));

            TextView loadMoreBtn = new TextView(activity);
            loadMoreBtn.setText(LocketStrings.t("locket.load_more_d_remaining", remaining));
            loadMoreBtn.setTextColor(COLOR_GOLD);
            loadMoreBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            loadMoreBtn.setTypeface(LocketVipDialog.resolveTypeface(activity, true));
            loadMoreBtn.setGravity(Gravity.CENTER);
            loadMoreBtn.setPadding(dp(d, 16), dp(d, 14), dp(d, 16), dp(d, 14));
            loadMoreBtn.setOnClickListener(v -> {
                Activity a = hostRef.get();
                if (isAlive(a)) {
                    appendNextPage(a, gen);
                }
            });
            moreContainer.addView(
                    loadMoreBtn,
                    new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            loadMoreRow = moreContainer;
            listCard.addView(moreContainer);
        }
    }

    private View buildBookmarkRow(Activity activity, LocketBookmarksStore.BookmarkEntry entry, int gen) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(d, 14), dp(d, 12), dp(d, 14), dp(d, 12));

        // Thumbnail box (56dp)
        FrameLayout thumbBox = new FrameLayout(activity);
        int thumbPx = dp(d, 56);
        LinearLayout.LayoutParams thumbLp = new LinearLayout.LayoutParams(thumbPx, thumbPx);
        thumbLp.rightMargin = dp(d, 12);
        thumbBox.setLayoutParams(thumbLp);
        GradientDrawable thumbBg = new GradientDrawable();
        thumbBg.setColor(COLOR_SUBCARD_BG);
        thumbBg.setCornerRadius(dp(d, 12));
        thumbBg.setStroke(dp(d, 1), COLOR_WHITE_08);
        thumbBox.setBackground(thumbBg);
        thumbBox.setClipToOutline(true);

        ImageView thumbIv = new ImageView(activity);
        thumbIv.setScaleType(ImageView.ScaleType.CENTER_CROP);
        thumbIv.setLayoutParams(
                new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        thumbBox.addView(thumbIv);

        TextView ph = new TextView(activity);
        ph.setText(entry.isVideo() ? "\u25B6" : "\uD83D\uDDBC");
        ph.setTextColor(COLOR_WHITE_50);
        ph.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        ph.setGravity(Gravity.CENTER);
        thumbBox.addView(ph);

        loadThumbnailAsync(entry.localImagePath, thumbPx, thumbIv, ph, gen);
        row.addView(thumbBox);

        // Metadata
        LinearLayout col = new LinearLayout(activity);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        LinearLayout topLine = new LinearLayout(activity);
        topLine.setOrientation(LinearLayout.HORIZONTAL);
        topLine.setGravity(Gravity.CENTER_VERTICAL);

        TextView senderTv = new TextView(activity);
        senderTv.setText(resolveSenderLabel(entry));
        senderTv.setTextColor(COLOR_WHITE);
        senderTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        senderTv.setTypeface(LocketVipDialog.resolveTypeface(activity, true));
        senderTv.setSingleLine(true);
        senderTv.setEllipsize(TextUtils.TruncateAt.END);
        senderTv.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        topLine.addView(senderTv);

        TextView badge = new TextView(activity);
        badge.setText(entry.isVideo() ? LocketStrings.t("locket.video") : LocketStrings.t("locket.photo"));
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10);
        badge.setTypeface(LocketVipDialog.resolveTypeface(activity, true));
        badge.setTextColor(entry.isVideo() ? COLOR_GOLD : COLOR_WHITE_88);
        badge.setPadding(dp(d, 6), dp(d, 2), dp(d, 6), dp(d, 2));
        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setCornerRadius(dp(d, 6));
        badgeBg.setColor(entry.isVideo() ? COLOR_GOLD_TINT : COLOR_WHITE_08);
        badge.setBackground(badgeBg);
        topLine.addView(badge);
        col.addView(topLine);

        TextView dateTv = new TextView(activity);
        long tsMs = entry.dateSeconds > 0L ? entry.dateSeconds * 1000L : entry.bookmarkedAtMs;
        dateTv.setText(
                tsMs > 0L
                        ? new SimpleDateFormat("MMM d, yyyy · HH:mm", (LocketStrings.isVietnamese() ? new Locale("vi", "VN") : Locale.US)).format(new Date(tsMs))
                        : LocketStrings.t("locket.saved_moment"));
        dateTv.setTextColor(COLOR_WHITE_50);
        dateTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        dateTv.setTypeface(LocketVipDialog.resolveTypeface(activity, false));
        col.addView(dateTv);

        if (!entry.caption.isEmpty()) {
            TextView capTv = new TextView(activity);
            capTv.setText(entry.caption);
            capTv.setTextColor(COLOR_WHITE_88);
            capTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            capTv.setTypeface(LocketVipDialog.resolveTypeface(activity, false));
            capTv.setMaxLines(2);
            capTv.setEllipsize(TextUtils.TruncateAt.END);
            col.addView(capTv);
        }

        row.addView(col);
        row.setOnClickListener(v -> showDetailSheet(entry));
        return row;
    }

    private void showDetailSheet(LocketBookmarksStore.BookmarkEntry entry) {
        Activity activity = hostRef.get();
        if (!isAlive(activity)) {
            return;
        }
        if (activeDetailSheet != null) {
            try {
                if (activeDetailSheet.isShowing()) {
                    activeDetailSheet.dismiss();
                }
            } catch (RuntimeException ignored) {
            }
        }
        DetailSheet sheet = new DetailSheet(activity, entry, () -> {
            reloadBookmarksAsync();
            notifyChanged();
        });
        activeDetailSheet = sheet;
        try {
            sheet.show();
        } catch (RuntimeException ignored) {
            activeDetailSheet = null;
            return;
        }
        LocketUiKit.trackDialogForLifecycle(activity, sheet);
    }

    private String resolveSenderLabel(LocketBookmarksStore.BookmarkEntry entry) {
        String resolved = LocketVipStore.resolveFriendDisplayName(entry.userUid, entry.senderName);
        if (!resolved.isEmpty() && !"friend".equals(resolved)) {
            return resolved;
        }
        if (!entry.senderName.isEmpty()) {
            return entry.senderName;
        }
        return entry.userUid.isEmpty() ? LocketStrings.t("locket.locket_moment") : entry.userUid;
    }

    private void loadThumbnailAsync(String path, int targetPx, ImageView iv, View placeholder, int gen) {
        if (path == null || path.isEmpty() || dismissed) {
            return;
        }
        THUMB_EXECUTOR.execute(() -> {
            if (dismissed || gen != renderGeneration) {
                return;
            }
            File file = LocketBookmarksStore.resolveLocalMediaFile(hostRef.get(), path);
            if (file == null) {
                return;
            }
            Bitmap bmp = decodeSampledBitmap(file, targetPx, targetPx);
            if (bmp != null) {
                mainHandler.post(() -> {
                    Activity a = hostRef.get();
                    if (dismissed || gen != renderGeneration || !isAlive(a)) {
                        if (!bmp.isRecycled()) {
                            bmp.recycle();
                        }
                        return;
                    }
                    iv.setImageBitmap(bmp);
                    activeThumbViews.add(iv);
                    if (placeholder != null) {
                        placeholder.setVisibility(View.GONE);
                    }
                });
            }
        });
    }

    static Bitmap decodeSampledBitmap(File file, int reqWidth, int reqHeight) {
        if (file == null || !file.isFile()) {
            return null;
        }
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(file.getAbsolutePath(), bounds);
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                return null;
            }
            int sample = 1;
            int halfW = bounds.outWidth / 2;
            int halfH = bounds.outHeight / 2;
            int targetW = Math.max(1, reqWidth);
            int targetH = Math.max(1, reqHeight);
            while ((halfW / sample) >= targetW && (halfH / sample) >= targetH) {
                sample *= 2;
            }
            BitmapFactory.Options decode = new BitmapFactory.Options();
            decode.inSampleSize = sample;
            return BitmapFactory.decodeFile(file.getAbsolutePath(), decode);
        } catch (RuntimeException | OutOfMemoryError ignored) {
            return null;
        }
    }

    private void notifyChanged() {
        if (onChanged != null) {
            try {
                onChanged.run();
            } catch (RuntimeException ignored) {
            }
        }
    }

    private static final class DetailSheet extends Dialog {

        private final WeakReference<Activity> hostRef;
        private final LocketBookmarksStore.BookmarkEntry entry;
        private final Runnable onRemoved;
        private final float d;
        private final Handler mainHandler = new Handler(Looper.getMainLooper());
        private FrameLayout backdropView;
        private LinearLayout sheetView;
        private ImageView previewView;
        private volatile boolean detailDismissed;

        DetailSheet(Activity activity, LocketBookmarksStore.BookmarkEntry entry, Runnable onRemoved) {
            super(activity, android.R.style.Theme_Translucent_NoTitleBar);
            this.hostRef = new WeakReference<>(activity);
            this.entry = entry;
            this.onRemoved = onRemoved;
            this.d = density(activity);
            requestWindowFeature(Window.FEATURE_NO_TITLE);
            buildDetailUi(activity);
        }

        @Override
        protected void onStart() {
            super.onStart();
            LocketBottomSheetChrome.configureWindow(getWindow(), backdropView, sheetView, dp(d, 48), dp(d, 22), false);
        }

        private void buildDetailUi(Activity activity) {
            FrameLayout backdrop = new FrameLayout(activity);
            backdrop.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            backdrop.setBackgroundColor(0x99000000);
            backdrop.setOnClickListener(v -> dismiss());

            LinearLayout sheet = new LinearLayout(activity);
            sheet.setOrientation(LinearLayout.VERTICAL);
            sheet.setClickable(true);
            sheet.setBackground(LocketBottomSheetChrome.buildSheetBackground(d, COLOR_SHEET_BG, COLOR_STROKE));
            sheet.setLayoutParams(new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM));
            sheet.setPadding(0, dp(d, 10), 0, dp(d, 22));
            sheet.addView(LocketBottomSheetChrome.buildGrabber(activity, d, 0x4DFFFFFF));

            LinearLayout body = new LinearLayout(activity);
            body.setOrientation(LinearLayout.VERTICAL);
            body.setPadding(dp(d, 16), 0, dp(d, 16), 0);

            if (!entry.localImagePath.isEmpty()) {
                ImageView preview = new ImageView(activity);
                preview.setScaleType(ImageView.ScaleType.CENTER_CROP);
                preview.setVisibility(View.GONE);
                int h = dp(d, 220);
                LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, h);
                pLp.bottomMargin = dp(d, 12);
                preview.setLayoutParams(pLp);
                body.addView(preview);
                this.previewView = preview;
                THUMB_EXECUTOR.execute(() -> {
                    if (detailDismissed) return;
                    File f = LocketBookmarksStore.resolveLocalMediaFile(hostRef.get(), entry.localImagePath);
                    if (f == null) return;
                    Bitmap bmp = decodeSampledBitmap(f, dp(d, 320), h);
                    if (bmp != null) {
                        mainHandler.post(() -> {
                            Activity a = hostRef.get();
                            if (detailDismissed || !isAlive(a)) {
                                if (!bmp.isRecycled()) {
                                    bmp.recycle();
                                }
                                return;
                            }
                            preview.setImageBitmap(bmp);
                            preview.setVisibility(View.VISIBLE);
                        });
                    }
                });
            }

            String sender = LocketVipStore.resolveFriendDisplayName(entry.userUid, entry.senderName);
            TextView title = new TextView(activity);
            title.setText(sender + (entry.isVideo()
                    ? LocketStrings.t("locket.video_2")
                    : LocketStrings.t("locket.photo_2")));
            title.setTextColor(COLOR_WHITE);
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
            title.setTypeface(LocketVipDialog.resolveTypeface(activity, true));
            body.addView(title);

            if (!entry.caption.isEmpty()) {
                TextView cap = new TextView(activity);
                cap.setText(entry.caption);
                cap.setTextColor(COLOR_WHITE_88);
                cap.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                cap.setTypeface(LocketVipDialog.resolveTypeface(activity, false));
                cap.setPadding(0, dp(d, 4), 0, dp(d, 8));
                body.addView(cap);
            }

            LinearLayout actionsCard = LocketBottomSheetChrome.buildCard(activity, d, COLOR_CARD_BG, COLOR_STROKE);
            LinearLayout.LayoutParams acLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            acLp.topMargin = dp(d, 10);
            actionsCard.setLayoutParams(acLp);

            addActionRow(
                    activity,
                    actionsCard,
                    LocketStrings.t("locket.save_to_gallery"),
                    LocketStrings.t("locket.export_to_s", LocketBookmarksStore.BOOKMARKS_GALLERY_DIR),
                    COLOR_GOLD,
                    false,
                    () -> {
                        Activity a = hostRef.get();
                        if (!isAlive(a)) return;
                        LocketBookmarksStore.saveBookmarkToGalleryLocalized(a, entry, (ok, msg) -> {
                            Activity cur = hostRef.get();
                            if (isAlive(cur)) toast(cur, msg);
                        });
                    });
            addActionRow(activity, actionsCard, LocketStrings.t("locket.share"), LocketStrings.t("locket.share_cached_media_via_android_sharesheet"), COLOR_WHITE,
                    true, this::shareEntry);
            addActionRow(
                    activity,
                    actionsCard,
                    LocketStrings.t("locket.remove_bookmark"),
                    LocketStrings.t("locket.delete_from_bookmarks_vault_offline_cache"),
                    COLOR_DANGER,
                    true,
                    () -> {
                        Activity a = hostRef.get();
                        dismiss();
                        if (isAlive(a)) {
                            LocketBookmarksStore.removeBookmarkAsync(a, entry.canonicalUid, () -> {
                                Activity cur = hostRef.get();
                                if (isAlive(cur)) {
                                    toast(cur, LocketStrings.t("locket.removed_bookmark"));
                                }
                                if (onRemoved != null) {
                                    onRemoved.run();
                                }
                            });
                        } else if (onRemoved != null) {
                            onRemoved.run();
                        }
                    });
            body.addView(actionsCard);
            sheet.addView(body);

            backdrop.addView(sheet);
            this.backdropView = backdrop;
            this.sheetView = sheet;
            setContentView(backdrop);
            setOnShowListener(ignored -> LocketBottomSheetChrome.animateEntrance(sheet, d));
            setOnDismissListener(ignored -> {
                detailDismissed = true;
                if (previewView != null) {
                    previewView.setImageDrawable(null);
                    previewView = null;
                }
            });
        }

        private void addActionRow(Activity activity, LinearLayout parent, String titleText, String subText,
                int titleColor, boolean withDivider, Runnable action) {
            if (withDivider) {
                View div = new View(activity);
                div.setBackgroundColor(COLOR_WHITE_08);
                parent.addView(div,
                        new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(d, 1))));
            }
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.VERTICAL);
            row.setPadding(dp(d, 16), dp(d, 13), dp(d, 16), dp(d, 13));
            TextView t = new TextView(activity);
            t.setText(LocketStrings.t(titleText));
            t.setTextColor(titleColor);
            t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            t.setTypeface(LocketVipDialog.resolveTypeface(activity, true));
            row.addView(t);

            TextView s = new TextView(activity);
            s.setText(LocketStrings.t(subText));
            s.setTextColor(COLOR_WHITE_60);
            s.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            s.setTypeface(LocketVipDialog.resolveTypeface(activity, false));
            row.addView(s);
            row.setOnClickListener(v -> action.run());
            parent.addView(row);
        }

        private void shareEntry() {
            Activity activity = hostRef.get();
            if (!isAlive(activity)) {
                return;
            }
            String rawTarget =
                    entry.isVideo() && !entry.localVideoPath.isEmpty() ? entry.localVideoPath : entry.localImagePath;
            File target = LocketBookmarksStore.resolveLocalMediaFile(activity, rawTarget);
            String mime = (entry.isVideo() && !entry.localVideoPath.isEmpty()) ? "video/mp4" : "image/jpeg";
            if (target != null && target.isFile()) {
                Uri contentUri = resolveFileProviderUri(activity, target);
                if (contentUri != null) {
                    try {
                        Intent share = new Intent(Intent.ACTION_SEND);
                        share.setType(mime);
                        share.putExtra(Intent.EXTRA_STREAM, contentUri);
                        if (!entry.caption.isEmpty()) {
                            share.putExtra(Intent.EXTRA_TEXT, entry.caption);
                        }
                        share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        activity.startActivity(Intent.createChooser(share, LocketStrings.t("locket.share_bookmark")));
                        return;
                    } catch (RuntimeException ignored) {
                    }
                }
            }
            String fallback =
                    !entry.caption.isEmpty() ? entry.caption : (entry.isVideo() ? entry.videoUrl : entry.thumbnailUrl);
            if (fallback != null && !fallback.isEmpty()) {
                try {
                    Intent textShare = new Intent(Intent.ACTION_SEND);
                    textShare.setType("text/plain");
                    textShare.putExtra(Intent.EXTRA_TEXT, fallback);
                    activity.startActivity(Intent.createChooser(textShare, LocketStrings.t("locket.share_bookmark")));
                    return;
                } catch (RuntimeException ignored) {
                }
            }
            toast(activity, LocketStrings.t("locket.use_save_to_gallery_to_export_media_first"));
        }

        private static Uri resolveFileProviderUri(Activity activity, File file) {
            try {
                Class<?> fpClass = Reflect.loadClass("androidx.core.content.FileProvider");
                ReflectMethod getUri;
                try {
                    getUri = Reflect.method(fpClass, "getUriForFile", Context.class, String.class, File.class);
                } catch (Throwable renamed) {
                    // 2.6.2 renames getUriForFile to c.
                    getUri = Reflect.method(fpClass, "c", Context.class, String.class, File.class);
                }
                String pkg = activity.getPackageName();
                // Only the cropper provider's paths cover all of filesDir, where bookmark media lives.
                String[] authorities = {pkg + ".cropper.fileprovider", pkg + ".photos"};
                for (String auth : authorities) {
                    try {
                        Object uri = getUri.invoke(null, activity, auth, file);
                        if (uri instanceof Uri) {
                            return (Uri) uri;
                        }
                    } catch (Exception ignored) {
                    }
                }
            } catch (Exception ignored) {
            }
            return null;
        }
    }


    private static float density(Context ctx) {
        float d = ctx.getResources().getDisplayMetrics().density;
        return d > 0f ? d : 1f;
    }


    private static boolean isAlive(Activity a) {
        return a != null && !a.isFinishing() && !a.isDestroyed();
    }
}
