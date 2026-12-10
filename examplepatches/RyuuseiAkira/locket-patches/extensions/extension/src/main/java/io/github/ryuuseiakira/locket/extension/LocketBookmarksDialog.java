// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketBookmarksDialog.java
// Java / Android API 26+ / Locket-styled Bookmarks Vault bottom sheet with offline thumbnails, search, save & share

package io.github.ryuuseiakira.locket.extension;

import android.app.Activity;
import android.app.Dialog;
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
import java.lang.reflect.Method;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Native Bookmarks Vault bottom sheet for {@link LocketPatchFeature#BOOKMARKS_VAULT}.
 * Displays offline cached bookmarked moments with inline search (caption + friend display name),
 * background thumbnail decoding, gallery export to {@code DCIM/Locket/Bookmarks}, sharing, and removal.
 */
@SuppressWarnings("unused")
public final class LocketBookmarksDialog extends LocketBaseSheetDialog {

    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("MMM d, yyyy · HH:mm", Locale.US)
                    .withZone(ZoneId.systemDefault());

    private static final ExecutorService THUMB_EXECUTOR = Executors.newFixedThreadPool(2, r -> {
        Thread t = new Thread(r, "LocketBookmarkThumbs");
        t.setDaemon(true);
        return t;
    });

    private static final long SEARCH_DEBOUNCE_MS = 150L;

    private final Runnable onChanged;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final List<ImageView> activeThumbViews = new ArrayList<>();
    private final List<Bitmap> activeThumbBitmaps = new ArrayList<>();
    private final Runnable searchDebounceRunnable = this::renderList;

    private TextView countSubtitle;
    private EditText searchInput;
    private LinearLayout listCard;
    private List<LocketBookmarksStore.BookmarkEntry> allEntries = new ArrayList<>();
    private String currentQuery = "";
    private int renderGeneration = 0;
    private boolean dismissed = false;

    public static void show(Activity hostActivity) {
        show(hostActivity, null);
    }

    public static void show(Activity hostActivity, Runnable onChanged) {
        if (hostActivity == null || hostActivity.isFinishing() || hostActivity.isDestroyed()) {
            return;
        }
        new LocketBookmarksDialog(hostActivity, new LocketTheme(hostActivity), onChanged).show();
    }

    public LocketBookmarksDialog(Activity hostActivity, LocketTheme theme) {
        this(hostActivity, theme, null);
    }

    public LocketBookmarksDialog(Activity hostActivity, LocketTheme theme, Runnable onChanged) {
        super(hostActivity, theme);
        this.onChanged = onChanged;
        LocketBookmarksStore.init(hostActivity);
        LocketFriendMuteStore.init(hostActivity);
        buildUi();
        reloadBookmarks();
    }

    @Override
    protected float getEntranceOffsetPx() {
        return theme.dp(56);
    }

    @Override
    protected long getEntranceDurationMs() {
        return 200L;
    }

    private void buildUi() {
        FrameLayout backdrop = new FrameLayout(hostActivity);
        backdrop.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        backdrop.setOnClickListener(v -> dismiss());
        this.backdropView = backdrop;

        LinearLayout sheet = new LinearLayout(hostActivity);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setClickable(true);
        sheet.setBackground(theme.buildSheetBackground());
        FrameLayout.LayoutParams sheetLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        sheetLp.topMargin = theme.dp(48);
        sheet.setLayoutParams(sheetLp);
        this.sheetContainer = sheet;

        sheet.addView(ui.buildGrabber());
        sheet.addView(buildHeader());

        // Search bar
        LinearLayout searchWrap = new LinearLayout(hostActivity);
        searchWrap.setPadding(theme.dp(16), theme.dp(4), theme.dp(16), theme.dp(8));
        LinearLayout searchBox = ui.buildCard();
        searchBox.setPadding(theme.dp(14), theme.dp(9), theme.dp(14), theme.dp(9));
        searchInput = new EditText(hostActivity);
        searchInput.setHint("Search bookmarks by caption or friend...");
        searchInput.setHintTextColor(LocketTheme.COLOR_WHITE_50);
        searchInput.setTextColor(LocketTheme.COLOR_WHITE);
        searchInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        searchInput.setTypeface(theme.fontMedium);
        searchInput.setSingleLine(true);
        searchInput.setInputType(InputType.TYPE_CLASS_TEXT);
        searchInput.setBackground(null);
        searchInput.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentQuery = s != null ? s.toString().trim().toLowerCase(Locale.US) : "";
                mainHandler.removeCallbacks(searchDebounceRunnable);
                mainHandler.postDelayed(searchDebounceRunnable, SEARCH_DEBOUNCE_MS);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
        searchBox.addView(searchInput);
        searchWrap.addView(searchBox);
        sheet.addView(searchWrap);

        ScrollView scroll = new ScrollView(hostActivity);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        scroll.setVerticalScrollBarEnabled(false);

        LinearLayout content = new LinearLayout(hostActivity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(theme.dp(16), theme.dp(4), theme.dp(16), theme.dp(24));

        listCard = ui.buildCard();
        listCard.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        content.addView(listCard);

        scroll.addView(content);
        sheet.addView(scroll);
        backdrop.addView(sheet);
        setContentView(backdrop);
    }

    private View buildHeader() {
        LinearLayout header = new LinearLayout(hostActivity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(theme.dp(20), theme.dp(8), theme.dp(16), theme.dp(8));

        LinearLayout col = new LinearLayout(hostActivity);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView title = new TextView(hostActivity);
        title.setText("Bookmarks Vault");
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
        title.setTypeface(theme.fontBold);
        col.addView(title);

        countSubtitle = new TextView(hostActivity);
        countSubtitle.setTextColor(LocketTheme.COLOR_WHITE_60);
        countSubtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        countSubtitle.setTypeface(theme.fontMedium);
        col.addView(countSubtitle);

        header.addView(col);

        TextView viewInFeedBtn = new TextView(hostActivity);
        viewInFeedBtn.setText("View in Feed");
        viewInFeedBtn.setTextColor(LocketTheme.COLOR_GOLD);
        viewInFeedBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        viewInFeedBtn.setTypeface(theme.fontBold);
        viewInFeedBtn.setGravity(Gravity.CENTER);
        viewInFeedBtn.setMinimumHeight(theme.dp(36));
        viewInFeedBtn.setPadding(theme.dp(12), theme.dp(7), theme.dp(12), theme.dp(7));
        GradientDrawable feedBg = new GradientDrawable();
        feedBg.setColor(LocketTheme.COLOR_GOLD_TINT);
        feedBg.setCornerRadius(theme.dp(16));
        feedBg.setStroke(theme.dp(1), LocketTheme.COLOR_GOLD_STROKE);
        viewInFeedBtn.setBackground(feedBg);
        viewInFeedBtn.setClickable(true);
        viewInFeedBtn.setFocusable(true);
        viewInFeedBtn.setContentDescription("View bookmarked moments in History feed");
        LinearLayout.LayoutParams feedLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        feedLp.rightMargin = theme.dp(6);
        viewInFeedBtn.setLayoutParams(feedLp);
        viewInFeedBtn.setOnClickListener(v -> {
            LocketHistoryFilterDialog.setBookmarksFeedMode(hostActivity, true);
            try {
                Toast.makeText(hostActivity, "Bookmarks feed", Toast.LENGTH_SHORT).show();
            } catch (RuntimeException ignored) {
            }
            dismiss();
        });
        header.addView(viewInFeedBtn);

        header.addView(ui.buildCloseButton("Close", this::dismiss));
        return header;
    }

    @Override
    protected void onSheetDismissed() {
        dismissed = true;
        renderGeneration++;
        mainHandler.removeCallbacks(searchDebounceRunnable);
        recycleActiveThumbnails();
    }

    private void recycleActiveThumbnails() {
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

    private void reloadBookmarks() {
        allEntries = new ArrayList<>(LocketBookmarksStore.listBookmarks(hostActivity));
        int count = allEntries.size();
        countSubtitle.setText(count == 1 ? "1 saved moment" : count + " saved moments");
        renderList();
    }

    private void renderList() {
        recycleActiveThumbnails();
        final int gen = ++renderGeneration;
        listCard.removeAllViews();
        List<LocketBookmarksStore.BookmarkEntry> filtered = new ArrayList<>();
        for (LocketBookmarksStore.BookmarkEntry entry : allEntries) {
            if (currentQuery.isEmpty()) {
                filtered.add(entry);
                continue;
            }
            String senderName = resolveSenderLabel(entry.userUid).toLowerCase(Locale.US);
            String cap = entry.caption.toLowerCase(Locale.US);
            if (cap.contains(currentQuery) || senderName.contains(currentQuery)) {
                filtered.add(entry);
            }
        }

        if (filtered.isEmpty()) {
            TextView empty = new TextView(hostActivity);
            empty.setText(allEntries.isEmpty()
                    ? "No bookmarked moments yet.\nOpen any moment's Share menu in History and tap Bookmark."
                    : "No bookmarks match \"" + currentQuery + "\".");
            empty.setTextColor(LocketTheme.COLOR_WHITE_60);
            empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            empty.setTypeface(theme.fontMedium);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(theme.dp(20), theme.dp(32), theme.dp(20), theme.dp(32));
            listCard.addView(empty);
            return;
        }

        for (int i = 0; i < filtered.size(); i++) {
            if (i > 0) {
                View divider = new View(hostActivity);
                divider.setBackgroundColor(LocketTheme.COLOR_WHITE_08);
                LinearLayout.LayoutParams divLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, theme.dp(1));
                divLp.leftMargin = theme.dp(82);
                divider.setLayoutParams(divLp);
                listCard.addView(divider);
            }
            listCard.addView(buildBookmarkRow(filtered.get(i), gen));
        }
    }

    private View buildBookmarkRow(final LocketBookmarksStore.BookmarkEntry entry, final int gen) {
        LinearLayout row = new LinearLayout(hostActivity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(theme.dp(14), theme.dp(12), theme.dp(14), theme.dp(12));

        // Thumbnail preview box (56dp)
        FrameLayout thumbBox = new FrameLayout(hostActivity);
        int thumbPx = theme.dp(56);
        LinearLayout.LayoutParams thumbLp = new LinearLayout.LayoutParams(thumbPx, thumbPx);
        thumbLp.rightMargin = theme.dp(12);
        thumbBox.setLayoutParams(thumbLp);
        GradientDrawable thumbBg = new GradientDrawable();
        thumbBg.setColor(LocketTheme.COLOR_SUBCARD_BG);
        thumbBg.setCornerRadius(theme.dp(12));
        thumbBg.setStroke(theme.dp(1), LocketTheme.COLOR_WHITE_08);
        thumbBox.setBackground(thumbBg);
        thumbBox.setClipToOutline(true);

        final ImageView thumbIv = new ImageView(hostActivity);
        thumbIv.setScaleType(ImageView.ScaleType.CENTER_CROP);
        thumbIv.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        thumbBox.addView(thumbIv);

        final ImageView placeholderIv = ui.buildTintedIcon(
                entry.isVideo() ? "ic_videocam" : "ic_photo_library",
                LocketTheme.COLOR_WHITE_50,
                theme.dp(22)
        );
        if (placeholderIv != null) {
            FrameLayout.LayoutParams phLp = new FrameLayout.LayoutParams(theme.dp(22), theme.dp(22));
            phLp.gravity = Gravity.CENTER;
            placeholderIv.setLayoutParams(phLp);
            thumbBox.addView(placeholderIv);
        }

        loadThumbnailAsync(entry.localImagePath, thumbPx, thumbIv, placeholderIv, gen);
        row.addView(thumbBox);

        // Metadata column
        LinearLayout col = new LinearLayout(hostActivity);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        LinearLayout topLine = new LinearLayout(hostActivity);
        topLine.setOrientation(LinearLayout.HORIZONTAL);
        topLine.setGravity(Gravity.CENTER_VERTICAL);

        TextView senderTv = new TextView(hostActivity);
        senderTv.setText(resolveSenderLabel(entry.userUid));
        senderTv.setTextColor(LocketTheme.COLOR_WHITE);
        senderTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        senderTv.setTypeface(theme.fontSemibold);
        senderTv.setSingleLine(true);
        senderTv.setEllipsize(TextUtils.TruncateAt.END);
        senderTv.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        topLine.addView(senderTv);

        TextView badge = new TextView(hostActivity);
        badge.setText(entry.isVideo() ? "VIDEO" : "PHOTO");
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10);
        badge.setTypeface(theme.fontBold);
        badge.setTextColor(entry.isVideo() ? LocketTheme.COLOR_GOLD : LocketTheme.COLOR_WHITE_88);
        badge.setPadding(theme.dp(6), theme.dp(2), theme.dp(6), theme.dp(2));
        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setCornerRadius(theme.dp(6));
        badgeBg.setColor(entry.isVideo() ? LocketTheme.COLOR_GOLD_TINT : LocketTheme.COLOR_WHITE_08);
        badge.setBackground(badgeBg);
        topLine.addView(badge);
        col.addView(topLine);

        TextView dateTv = new TextView(hostActivity);
        long tsMs = entry.dateSeconds > 0L ? entry.dateSeconds * 1000L : entry.bookmarkedAtMs;
        dateTv.setText(tsMs > 0L ? DATE_FMT.format(Instant.ofEpochMilli(tsMs)) : "Saved moment");
        dateTv.setTextColor(LocketTheme.COLOR_WHITE_50);
        dateTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        dateTv.setTypeface(theme.fontMedium);
        col.addView(dateTv);

        if (!entry.caption.isEmpty()) {
            TextView capTv = new TextView(hostActivity);
            capTv.setText(entry.caption);
            capTv.setTextColor(LocketTheme.COLOR_WHITE_88);
            capTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            capTv.setTypeface(theme.fontMedium);
            capTv.setMaxLines(2);
            capTv.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams capLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            capLp.topMargin = theme.dp(2);
            capTv.setLayoutParams(capLp);
            col.addView(capTv);
        }

        row.addView(col);
        row.setOnClickListener(v -> openBookmarkActions(entry));
        return row;
    }

    private void openBookmarkActions(final LocketBookmarksStore.BookmarkEntry entry) {
        if (hostActivity == null || hostActivity.isFinishing() || hostActivity.isDestroyed()) {
            return;
        }
        new BookmarkDetailDialog(hostActivity, theme, entry, () -> {
            reloadBookmarks();
            if (onChanged != null) {
                try {
                    onChanged.run();
                } catch (RuntimeException ignored) {
                }
            }
        }).show();
    }

    private String resolveSenderLabel(String userUid) {
        if (userUid == null || userUid.isEmpty()) {
            return "Locket Moment";
        }
        String resolved = LocketFriendMuteStore.resolveDisplayName(hostActivity, userUid);
        if (resolved != null && !resolved.trim().isEmpty()) {
            return resolved.trim();
        }
        return userUid.length() > 12 ? userUid.substring(0, 12) + "\u2026" : userUid;
    }

    private void loadThumbnailAsync(final String path, final int targetPx, final ImageView iv, final View placeholder, final int gen) {
        if (path == null || path.isEmpty() || dismissed) {
            return;
        }
        THUMB_EXECUTOR.execute(() -> {
            if (dismissed || gen != renderGeneration) {
                return;
            }
            final File file = new File(path);
            if (!file.isFile() || file.length() <= 0L) {
                return;
            }
            final Bitmap bmp = decodeSampledBitmap(file, targetPx, targetPx);
            if (bmp != null) {
                mainHandler.post(() -> {
                    if (dismissed || gen != renderGeneration
                            || hostActivity.isFinishing() || hostActivity.isDestroyed()) {
                        if (!bmp.isRecycled()) {
                            bmp.recycle();
                        }
                        return;
                    }
                    iv.setImageBitmap(bmp);
                    activeThumbViews.add(iv);
                    activeThumbBitmaps.add(bmp);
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

    /** Guarded child bottom sheet showing preview & Save / Share / Remove actions for a bookmark. */
    private static final class BookmarkDetailDialog extends LocketBaseSheetDialog {

        private final LocketBookmarksStore.BookmarkEntry entry;
        private final Runnable onRemoved;
        private final Handler mainHandler = new Handler(Looper.getMainLooper());
        private ImageView previewView;
        private Bitmap previewBitmap;
        private boolean detailDismissed = false;

        BookmarkDetailDialog(
                Activity hostActivity,
                LocketTheme theme,
                LocketBookmarksStore.BookmarkEntry entry,
                Runnable onRemoved
        ) {
            super(hostActivity, theme);
            this.entry = entry;
            this.onRemoved = onRemoved;
            buildDetailUi();
        }

        @Override
        protected void onSheetDismissed() {
            detailDismissed = true;
            if (previewView != null) {
                previewView.setImageDrawable(null);
                previewView = null;
            }
            if (previewBitmap != null) {
                if (!previewBitmap.isRecycled()) {
                    previewBitmap.recycle();
                }
                previewBitmap = null;
            }
        }

        @Override
        protected long getEntranceDurationMs() {
            return 180L;
        }

        private void buildDetailUi() {
            FrameLayout backdrop = new FrameLayout(hostActivity);
            backdrop.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            backdrop.setOnClickListener(v -> dismiss());
            this.backdropView = backdrop;

            LinearLayout sheet = new LinearLayout(hostActivity);
            sheet.setOrientation(LinearLayout.VERTICAL);
            sheet.setClickable(true);
            sheet.setBackground(theme.buildSheetBackground());
            FrameLayout.LayoutParams sheetLp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            sheetLp.gravity = Gravity.BOTTOM;
            sheet.setLayoutParams(sheetLp);
            this.sheetContainer = sheet;

            sheet.addView(ui.buildGrabber());

            LinearLayout content = new LinearLayout(hostActivity);
            content.setOrientation(LinearLayout.VERTICAL);
            content.setPadding(theme.dp(16), theme.dp(8), theme.dp(16), theme.dp(22));

            // Preview image if locally cached
            final String localImgPath = entry.localImagePath;
            if (!localImgPath.isEmpty()) {
                final ImageView preview = new ImageView(hostActivity);
                preview.setScaleType(ImageView.ScaleType.CENTER_CROP);
                preview.setVisibility(View.GONE);
                int h = theme.dp(220);
                LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, h);
                pLp.bottomMargin = theme.dp(12);
                preview.setLayoutParams(pLp);
                content.addView(preview);
                this.previewView = preview;
                THUMB_EXECUTOR.execute(() -> {
                    if (detailDismissed) {
                        return;
                    }
                    final File localImg = new File(localImgPath);
                    if (!localImg.isFile() || localImg.length() <= 0L) {
                        return;
                    }
                    final Bitmap bmp = decodeSampledBitmap(localImg, theme.dp(320), h);
                    if (bmp != null) {
                        mainHandler.post(() -> {
                            if (detailDismissed || hostActivity.isFinishing() || hostActivity.isDestroyed()) {
                                if (!bmp.isRecycled()) {
                                    bmp.recycle();
                                }
                                return;
                            }
                            previewBitmap = bmp;
                            preview.setImageBitmap(bmp);
                            preview.setVisibility(View.VISIBLE);
                        });
                    }
                });
            }

            String sender = LocketFriendMuteStore.resolveDisplayName(hostActivity, entry.userUid);
            if (sender == null || sender.trim().isEmpty()) {
                sender = entry.userUid.isEmpty() ? "Locket Moment" : entry.userUid;
            }
            TextView title = new TextView(hostActivity);
            title.setText(sender + (entry.isVideo() ? " · Video" : " · Photo"));
            title.setTextColor(LocketTheme.COLOR_WHITE);
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
            title.setTypeface(theme.fontBold);
            content.addView(title);

            if (!entry.caption.isEmpty()) {
                TextView cap = new TextView(hostActivity);
                cap.setText(entry.caption);
                cap.setTextColor(LocketTheme.COLOR_WHITE_88);
                cap.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                cap.setTypeface(theme.fontMedium);
                LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                cLp.topMargin = theme.dp(4);
                cap.setLayoutParams(cLp);
                content.addView(cap);
            }

            boolean cachedOffline = (entry.isVideo()
                    ? (!entry.localVideoPath.isEmpty() && new File(entry.localVideoPath).isFile())
                    : (!entry.localImagePath.isEmpty() && new File(entry.localImagePath).isFile()));
            TextView status = new TextView(hostActivity);
            status.setText(cachedOffline ? "Cached offline" : "Online backup");
            status.setTextColor(cachedOffline ? LocketTheme.COLOR_LIVE_TEXT : LocketTheme.COLOR_WHITE_50);
            status.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            status.setTypeface(theme.fontMedium);
            LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            sLp.topMargin = theme.dp(4);
            sLp.bottomMargin = theme.dp(12);
            status.setLayoutParams(sLp);
            content.addView(status);

            LinearLayout actionsCard = ui.buildCard();
            ui.addActionRow(
                    actionsCard,
                    "ic_save",
                    LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT,
                    "Save to Gallery",
                    "Export to DCIM/Locket/Bookmarks",
                    LocketTheme.COLOR_WHITE,
                    () -> LocketBookmarksStore.saveBookmarkToGallery(hostActivity, entry, (ok, msg) -> {
                        try {
                            Toast.makeText(hostActivity, msg, Toast.LENGTH_SHORT).show();
                        } catch (RuntimeException ignored) {
                        }
                    })
            );
            ui.addActionRow(
                    actionsCard,
                    "ic_share",
                    LocketTheme.COLOR_WHITE,
                    LocketTheme.COLOR_WHITE_08,
                    "Share",
                    "Share cached media via Android Sharesheet",
                    LocketTheme.COLOR_WHITE,
                    this::shareEntry
            );
            ui.addActionRow(
                    actionsCard,
                    "ic_delete",
                    LocketTheme.COLOR_DANGER,
                    LocketTheme.COLOR_DANGER_TINT,
                    "Remove bookmark",
                    "Remove from Bookmarks Vault & delete offline cache",
                    LocketTheme.COLOR_DANGER,
                    () -> {
                        LocketBookmarksStore.removeBookmark(hostActivity, entry.canonicalUid);
                        try {
                            Toast.makeText(hostActivity, "Removed bookmark", Toast.LENGTH_SHORT).show();
                        } catch (RuntimeException ignored) {
                        }
                        dismiss();
                        if (onRemoved != null) {
                            onRemoved.run();
                        }
                    }
            );
            content.addView(actionsCard);

            sheet.addView(content);
            backdrop.addView(sheet);
            setContentView(backdrop);
        }

        private void shareEntry() {
            File target = entry.isVideo() && !entry.localVideoPath.isEmpty()
                    ? new File(entry.localVideoPath)
                    : (!entry.localImagePath.isEmpty() ? new File(entry.localImagePath) : null);
            String mime = (entry.isVideo() && !entry.localVideoPath.isEmpty()) ? "video/mp4" : "image/jpeg";
            if (target != null && target.isFile()) {
                Uri contentUri = resolveFileProviderUri(target);
                if (contentUri != null) {
                    try {
                        Intent share = new Intent(Intent.ACTION_SEND);
                        share.setType(mime);
                        share.putExtra(Intent.EXTRA_STREAM, contentUri);
                        if (!entry.caption.isEmpty()) {
                            share.putExtra(Intent.EXTRA_TEXT, entry.caption);
                        }
                        share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        hostActivity.startActivity(Intent.createChooser(share, "Share bookmark"));
                        return;
                    } catch (RuntimeException ignored) {
                    }
                }
            }
            // Safe fallback when FileProvider authority does not cover files/locket_bookmarks:
            // save to DCIM/Locket/Bookmarks or share caption/URL text.
            String fallbackText = !entry.caption.isEmpty()
                    ? entry.caption
                    : (entry.isVideo() ? entry.videoUrl : entry.thumbnailUrl);
            if (fallbackText != null && !fallbackText.isEmpty()) {
                try {
                    Intent textShare = new Intent(Intent.ACTION_SEND);
                    textShare.setType("text/plain");
                    textShare.putExtra(Intent.EXTRA_TEXT, fallbackText);
                    hostActivity.startActivity(Intent.createChooser(textShare, "Share bookmark"));
                    return;
                } catch (RuntimeException ignored) {
                }
            }
            try {
                Toast.makeText(hostActivity, "Use Save to Gallery to export media first", Toast.LENGTH_SHORT).show();
            } catch (RuntimeException ignored) {
            }
        }

        private Uri resolveFileProviderUri(File file) {
            try {
                Class<?> fpClass = Class.forName("androidx.core.content.FileProvider");
                Method getUri = fpClass.getMethod("getUriForFile", android.content.Context.class, String.class, File.class);
                String pkg = hostActivity.getPackageName();
                String[] authorities = {
                        pkg + ".fileprovider",
                        pkg + ".provider",
                        pkg + ".FileProvider",
                        pkg + ".rnshare.fileprovider"
                };
                for (String auth : authorities) {
                    try {
                        Object uri = getUri.invoke(null, hostActivity, auth, file);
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
}
