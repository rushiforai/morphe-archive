// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketDraftDialog.java
// Java / Android API 26+ / Locket-styled bottom sheet for browsing, reloading, and managing saved Moment drafts

package io.github.ryuuseiakira.locket.extension;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.graphics.Outline;
import android.graphics.drawable.GradientDrawable;
import android.media.ExifInterface;
import android.media.MediaMetadataRetriever;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.Window;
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

/**
 * Interactive bottom sheet presenting locally saved photo & video Moment drafts with async
 * rounded thumbnails, gold {@code DRAFT} badges, caption previews, and 1-tap Open / Delete actions.
 */
final class LocketDraftDialog extends Dialog {

    private static final ExecutorService THUMB_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "LocketDraftThumbs");
        t.setDaemon(true);
        return t;
    });

    private static WeakReference<LocketDraftDialog> activeDialogRef;

    private final Activity hostActivity;
    private final LocketTheme theme;
    private final LocketSheetComponents ui;
    private final Runnable onChanged;
    private final Runnable onLoaded;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private View backdropView;
    private View sheetContainer;
    private TextView countPillView;
    private LinearLayout listContainer;
    private float dragStartRawY;
    private boolean isDraggingSheet;
    private volatile boolean dismissed;

    public static void show(Activity activity) {
        show(activity, null, null);
    }

    public static void show(Activity activity, Runnable onChanged) {
        show(activity, onChanged, null);
    }

    public static void show(Activity activity, Runnable onChanged, Runnable onLoaded) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        LocketDraftDialog existing = activeDialogRef != null ? activeDialogRef.get() : null;
        if (existing != null
                && existing.isShowing()
                && existing.hostActivity == activity
                && !existing.hostActivity.isFinishing()
                && !existing.hostActivity.isDestroyed()) {
            existing.refreshListAsync();
            return;
        }
        if (existing != null) {
            try {
                existing.dismiss();
            } catch (RuntimeException ignored) {
            }
        }
        LocketDraftStore.init(activity);
        LocketDraftDialog dialog = new LocketDraftDialog(activity, onChanged, onLoaded);
        dialog.show();
    }

    private LocketDraftDialog(Activity activity, Runnable onChanged, Runnable onLoaded) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostActivity = activity;
        this.theme = new LocketTheme(activity);
        this.ui = new LocketSheetComponents(this.theme);
        this.onChanged = onChanged;
        this.onLoaded = onLoaded;
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCanceledOnTouchOutside(true);
        buildUi();
    }

    @Override
    public void show() {
        if (hostActivity == null || hostActivity.isFinishing() || hostActivity.isDestroyed()) {
            return;
        }
        try {
            super.show();
            activeDialogRef = new WeakReference<>(this);
            LocketLifecycle.registerDialog(this);
        } catch (RuntimeException ex) {
            clearActiveRefIfSelf();
            LocketPatchesLogger.warn("Drafts", "Failed to show LocketDraftDialog: " + ex.getMessage());
        }
    }

    private final List<ImageView> activeThumbViews = new ArrayList<>();
    private final List<Bitmap> activeThumbBitmaps = new ArrayList<>();

    @Override
    protected void onStop() {
        dismissed = true;
        releaseActiveThumbnails();
        clearActiveRefIfSelf();
        LocketLifecycle.unregisterDialog(this);
        super.onStop();
    }

    @Override
    public void dismiss() {
        dismissed = true;
        releaseActiveThumbnails();
        clearActiveRefIfSelf();
        LocketLifecycle.unregisterDialog(this);
        try {
            if (isShowing()) {
                super.dismiss();
            }
        } catch (RuntimeException ignored) {
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        dismissed = false;
        LocketSheetComponents.applyBottomSheetWindowInsets(
                getWindow(), backdropView, sheetContainer, theme.dp(32), 0, false);
        LocketSheetComponents.animateSheetEntrance(sheetContainer, theme.dp(48), 190L);
        refreshListAsync();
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

    private void clearActiveRefIfSelf() {
        WeakReference<LocketDraftDialog> ref = activeDialogRef;
        if (ref != null && ref.get() == this) {
            activeDialogRef = null;
        }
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
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        sheetLp.topMargin = theme.dp(32);
        sheet.setLayoutParams(sheetLp);
        this.sheetContainer = sheet;

        // Drag grabber + header
        LinearLayout dragHandle = new LinearLayout(hostActivity);
        dragHandle.setOrientation(LinearLayout.VERTICAL);
        dragHandle.addView(ui.buildGrabber());

        LinearLayout header = new LinearLayout(hostActivity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(theme.dp(20), theme.dp(4), theme.dp(16), theme.dp(12));

        TextView title = new TextView(hostActivity);
        title.setText("Saved Drafts");
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
        title.setTypeface(theme.fontBold);
        header.addView(title);

        countPillView = buildGoldPill("0 / " + LocketDraftStore.MAX_DRAFTS, 11.5f);
        LinearLayout.LayoutParams pillLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pillLp.leftMargin = theme.dp(10);
        countPillView.setLayoutParams(pillLp);
        header.addView(countPillView);

        View spacer = new View(hostActivity);
        spacer.setLayoutParams(new LinearLayout.LayoutParams(0, 1, 1f));
        header.addView(spacer);

        View closeBtn = ui.buildCloseButton("Close saved drafts", this::dismiss);
        header.addView(closeBtn);
        dragHandle.addView(header);
        attachSwipeToDismiss(dragHandle);
        sheet.addView(dragHandle);

        ScrollView scroll = new ScrollView(hostActivity);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        scroll.setLayoutParams(scrollLp);

        listContainer = new LinearLayout(hostActivity);
        listContainer.setOrientation(LinearLayout.VERTICAL);
        listContainer.setPadding(theme.dp(16), theme.dp(4), theme.dp(16), theme.dp(26));
        scroll.addView(listContainer);

        sheet.addView(scroll);
        backdrop.addView(sheet);
        setContentView(backdrop);
    }

    private void refreshListAsync() {
        THUMB_EXECUTOR.execute(() -> {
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

        // Clear all footer button
        TextView clearAllBtn = new TextView(hostActivity);
        clearAllBtn.setText("Clear all drafts");
        clearAllBtn.setMinimumHeight(theme.dp(48));
        clearAllBtn.setTextColor(LocketTheme.COLOR_DANGER);
        clearAllBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        clearAllBtn.setTypeface(theme.fontBold);
        clearAllBtn.setGravity(Gravity.CENTER);
        clearAllBtn.setPadding(theme.dp(16), theme.dp(12), theme.dp(16), theme.dp(12));
        GradientDrawable clearBg = new GradientDrawable();
        clearBg.setColor(LocketTheme.COLOR_DANGER_TINT);
        clearBg.setCornerRadius(theme.dp(14));
        clearBg.setStroke(theme.dp(1), 0x44FF453A);
        clearAllBtn.setBackground(clearBg);
        LinearLayout.LayoutParams clearLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clearLp.topMargin = theme.dp(6);
        clearAllBtn.setLayoutParams(clearLp);
        final int draftCount = count;
        clearAllBtn.setOnClickListener(v -> confirmClearAll(draftCount));
        listContainer.addView(clearAllBtn);
    }

    private View buildEmptyStateCard() {
        LinearLayout card = ui.buildCard();
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setPadding(theme.dp(22), theme.dp(28), theme.dp(22), theme.dp(28));

        View badge = ui.buildIconBadge(
                "ic_save", LocketTheme.COLOR_GOLD, LocketTheme.COLOR_GOLD_TINT, theme.dp(46), theme.dp(22));
        LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(theme.dp(46), theme.dp(46));
        badgeLp.bottomMargin = theme.dp(12);
        badge.setLayoutParams(badgeLp);
        card.addView(badge);

        TextView title = new TextView(hostActivity);
        title.setText("No saved drafts yet");
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        title.setTypeface(theme.fontBold);
        title.setGravity(Gravity.CENTER_HORIZONTAL);
        card.addView(title);

        TextView hint = new TextView(hostActivity);
        hint.setText("Tap DRAFT in the top-left of the post-capture screen after taking a photo or video to save it here.");
        hint.setTextColor(LocketTheme.COLOR_WHITE_60);
        hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        hint.setTypeface(theme.fontMedium);
        hint.setGravity(Gravity.CENTER_HORIZONTAL);
        hint.setLineSpacing(theme.dp(2), 1.0f);
        hint.setPadding(0, theme.dp(6), 0, 0);
        card.addView(hint);

        return card;
    }

    private View buildDraftCard(final LocketDraftStore.DraftRecord draft, long nowMs) {
        LinearLayout card = ui.buildCard();
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(theme.dp(12), theme.dp(12), theme.dp(12), theme.dp(12));
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.bottomMargin = theme.dp(10);
        card.setLayoutParams(cardLp);

        // 64x64 dp rounded thumbnail
        final int thumbSizePx = theme.dp(64);
        final int thumbRadiusPx = theme.dp(14);
        FrameLayout thumbBox = new FrameLayout(hostActivity);
        thumbBox.setLayoutParams(new LinearLayout.LayoutParams(thumbSizePx, thumbSizePx));
        GradientDrawable thumbBg = new GradientDrawable();
        thumbBg.setColor(LocketTheme.COLOR_SUBCARD_BG);
        thumbBg.setCornerRadius(thumbRadiusPx);
        thumbBg.setStroke(theme.dp(1), LocketTheme.COLOR_WHITE_08);
        thumbBox.setBackground(thumbBg);
        thumbBox.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), thumbRadiusPx);
            }
        });
        thumbBox.setClipToOutline(true);

        ImageView placeholder = ui.buildTintedIcon(
                draft.isVideo() ? "ic_videocam" : "ic_photo_library",
                LocketTheme.COLOR_WHITE_50,
                theme.dp(24)
        );
        if (placeholder != null) {
            FrameLayout.LayoutParams phLp = new FrameLayout.LayoutParams(theme.dp(24), theme.dp(24), Gravity.CENTER);
            placeholder.setLayoutParams(phLp);
            thumbBox.addView(placeholder);
        }

        final ImageView thumbImage = new ImageView(hostActivity);
        thumbImage.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        thumbImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
        thumbImage.setContentDescription(draft.isVideo() ? "Video draft thumbnail" : "Photo draft thumbnail");
        thumbImage.setTag(draft.id);
        thumbBox.addView(thumbImage);
        card.addView(thumbBox);

        loadThumbnailAsync(draft, thumbImage, placeholder, thumbSizePx);

        // Middle metadata + caption
        LinearLayout infoCol = new LinearLayout(hostActivity);
        infoCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams infoLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        infoLp.leftMargin = theme.dp(12);
        infoLp.rightMargin = theme.dp(10);
        infoCol.setLayoutParams(infoLp);

        LinearLayout badgeRow = new LinearLayout(hostActivity);
        badgeRow.setOrientation(LinearLayout.HORIZONTAL);
        badgeRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView draftBadge = buildGoldPill("DRAFT", 9.5f);
        badgeRow.addView(draftBadge);

        String mediaLabel = draft.isVideo()
                ? ("VIDEO \u00B7 " + formatDuration(draft.durationSec))
                : "PHOTO";
        String timeLabel = formatRelativeTime(draft.updatedAtMs, nowMs);

        TextView metaText = new TextView(hostActivity);
        metaText.setText(mediaLabel + " \u00B7 " + timeLabel);
        metaText.setTextColor(LocketTheme.COLOR_WHITE_60);
        metaText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        metaText.setTypeface(theme.fontSemibold);
        metaText.setSingleLine(true);
        metaText.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams metaLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        metaLp.leftMargin = theme.dp(6);
        metaText.setLayoutParams(metaLp);
        badgeRow.addView(metaText);
        infoCol.addView(badgeRow);

        TextView captionView = new TextView(hostActivity);
        boolean hasCaption = draft.caption != null && !draft.caption.trim().isEmpty();
        captionView.setText(hasCaption ? draft.caption.trim() : "No caption");
        captionView.setTextColor(hasCaption ? LocketTheme.COLOR_WHITE : LocketTheme.COLOR_WHITE_50);
        captionView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        captionView.setTypeface(hasCaption ? theme.fontSemibold : theme.fontMedium);
        captionView.setMaxLines(2);
        captionView.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams capLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        capLp.topMargin = theme.dp(5);
        captionView.setLayoutParams(capLp);
        infoCol.addView(captionView);
        card.addView(infoCol);

        // Right controls: Open gold pill CTA + Delete red icon button
        LinearLayout actionsRow = new LinearLayout(hostActivity);
        actionsRow.setOrientation(LinearLayout.HORIZONTAL);
        actionsRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView openBtn = new TextView(hostActivity);
        openBtn.setText("Open");
        openBtn.setContentDescription("Open draft");
        openBtn.setMinimumHeight(theme.dp(44));
        openBtn.setTextColor(LocketTheme.COLOR_SHEET_BG);
        openBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        openBtn.setTypeface(theme.fontBold);
        openBtn.setGravity(Gravity.CENTER);
        openBtn.setPadding(theme.dp(14), theme.dp(9), theme.dp(14), theme.dp(9));
        GradientDrawable openBg = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{LocketTheme.COLOR_GOLD_LIGHT, LocketTheme.COLOR_GOLD}
        );
        openBg.setCornerRadius(theme.dp(16));
        openBtn.setBackground(openBg);
        openBtn.setOnClickListener(v -> openDraft(draft));
        actionsRow.addView(openBtn);

        View deleteBtn = ui.buildIconTouchButton(
                "ic_delete",
                LocketTheme.COLOR_DANGER,
                LocketTheme.COLOR_DANGER_TINT,
                theme.dp(34),
                theme.dp(16),
                "Delete draft",
                () -> deleteDraftAsync(draft)
        );
        actionsRow.addView(deleteBtn);

        card.addView(actionsRow);
        return card;
    }

    private TextView buildGoldPill(String text, float textSp) {
        TextView pill = new TextView(hostActivity);
        pill.setText(text);
        pill.setTextColor(LocketTheme.COLOR_GOLD);
        pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, textSp);
        pill.setTypeface(theme.fontBold);
        pill.setPadding(theme.dp(7), theme.dp(2), theme.dp(7), theme.dp(2));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(LocketTheme.COLOR_GOLD_TINT);
        bg.setCornerRadius(theme.dp(8));
        bg.setStroke(theme.dp(1), LocketTheme.COLOR_GOLD_STROKE);
        pill.setBackground(bg);
        return pill;
    }

    private void openDraft(final LocketDraftStore.DraftRecord draft) {
        File mediaFile = LocketDraftStore.getMediaFile(draft);
        if (mediaFile == null || !mediaFile.isFile()) {
            Toast.makeText(
                    hostActivity.getApplicationContext(),
                    "Draft media file no longer exists",
                    Toast.LENGTH_SHORT
            ).show();
            deleteDraftAsync(draft);
            return;
        }
        String payload = LocketDraftStore.buildReloadPayloadJson(draft);
        if (payload == null || payload.isEmpty()) {
            Toast.makeText(
                    hostActivity.getApplicationContext(),
                    "Unable to load draft",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }
        LocketJsChannel.emit("navigate", "Home", 0.0d);
        LocketJsChannel.emitJson("draft", payload);
        dismiss();
        if (onLoaded != null) {
            onLoaded.run();
        }
    }

    private void deleteDraftAsync(final LocketDraftStore.DraftRecord draft) {
        LocketDraftStore.deleteDraftAsync(draft.id, () -> mainHandler.post(() -> {
            LocketGridDrawable.refreshAll();
            if (onChanged != null) {
                onChanged.run();
            }
            if (!dismissed && !hostActivity.isFinishing() && !hostActivity.isDestroyed() && isShowing()) {
                refreshListAsync();
            }
        }));
    }

    private void confirmClearAll(int count) {
        ui.showConfirmSheet(
                hostActivity,
                "Clear all drafts?",
                "This permanently deletes all " + count
                        + (count == 1 ? " saved draft" : " saved drafts")
                        + " and their local media files.",
                "Clear all",
                true,
                "Cancel",
                () -> LocketDraftStore.clearAllAsync(() -> mainHandler.post(() -> {
                    LocketGridDrawable.refreshAll();
                    if (onChanged != null) {
                        onChanged.run();
                    }
                    if (!hostActivity.isFinishing() && !hostActivity.isDestroyed()) {
                        Toast.makeText(
                                hostActivity.getApplicationContext(),
                                "Cleared all drafts",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                    if (!dismissed && !hostActivity.isFinishing() && !hostActivity.isDestroyed() && isShowing()) {
                        refreshListAsync();
                    }
                }))
        );
    }

    private void loadThumbnailAsync(
            final LocketDraftStore.DraftRecord draft,
            final ImageView targetView,
            final View placeholderView,
            final int targetPx
    ) {
        final File mediaFile = LocketDraftStore.getMediaFile(draft);
        if (mediaFile == null) {
            return;
        }
        THUMB_EXECUTOR.execute(() -> {
            if (dismissed) {
                return;
            }
            final Bitmap bmp = draft.isVideo()
                    ? decodeVideoThumbnail(mediaFile, targetPx)
                    : decodeImageThumbnail(mediaFile, targetPx);
            if (bmp == null) {
                return;
            }
            mainHandler.post(() -> {
                if (dismissed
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
        int rotationDeg = 0;
        try {
            ExifInterface exif = new ExifInterface(file.getAbsolutePath());
            int orientation = exif.getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
            );
            if (orientation == ExifInterface.ORIENTATION_ROTATE_90) {
                rotationDeg = 90;
            } else if (orientation == ExifInterface.ORIENTATION_ROTATE_180) {
                rotationDeg = 180;
            } else if (orientation == ExifInterface.ORIENTATION_ROTATE_270) {
                rotationDeg = 270;
            }
        } catch (Throwable ignored) {
            return source;
        }
        if (rotationDeg == 0) {
            return source;
        }
        try {
            Matrix m = new Matrix();
            m.postRotate(rotationDeg);
            Bitmap rotated = Bitmap.createBitmap(source, 0, 0, source.getWidth(), source.getHeight(), m, true);
            if (rotated != source) {
                source.recycle();
            }
            return rotated;
        } catch (Throwable ignored) {
            return source;
        }
    }

    private static Bitmap decodeVideoThumbnail(File file, int targetPx) {
        if (file == null || !file.isFile()) {
            return null;
        }
        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
        try {
            retriever.setDataSource(file.getAbsolutePath());
            Bitmap frame = retriever.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC);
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
                return scaled;
            }
            return frame;
        } catch (Throwable ignored) {
            return null;
        } finally {
            try {
                retriever.release();
            } catch (Throwable ignored) {
            }
        }
    }

    static String formatDuration(double durationSec) {
        int totalSec = Math.max(0, (int) Math.round(durationSec));
        int mins = totalSec / 60;
        int secs = totalSec % 60;
        return String.format(Locale.US, "%d:%02d", mins, secs);
    }

    static String formatRelativeTime(long timestampMs, long nowMs) {
        if (timestampMs <= 0L) {
            return "Saved";
        }
        long diffMs = Math.max(0L, nowMs - timestampMs);
        long minutes = diffMs / 60000L;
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

    private void attachSwipeToDismiss(View handle) {
        final int dismissThreshold = theme.dp(96);
        handle.setOnTouchListener((v, event) -> {
            if (sheetContainer == null) {
                return false;
            }
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    dragStartRawY = event.getRawY();
                    isDraggingSheet = true;
                    return true;
                case MotionEvent.ACTION_MOVE:
                    if (!isDraggingSheet) {
                        return false;
                    }
                    float dy = Math.max(0f, event.getRawY() - dragStartRawY);
                    sheetContainer.setTranslationY(dy);
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    if (!isDraggingSheet) {
                        return false;
                    }
                    isDraggingSheet = false;
                    float dragged = sheetContainer.getTranslationY();
                    if (dragged >= dismissThreshold) {
                        LocketSheetComponents.animateSheetDismiss(sheetContainer, this::dismiss);
                    } else {
                        LocketSheetComponents.animateSheetSnapBack(sheetContainer);
                    }
                    return true;
                default:
                    return false;
            }
        });
    }
}
