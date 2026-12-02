/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/2182
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavinhoque33, 2026-11-17, 2026-11-20 and 2026-12-01.
 */

package app.morphe.extension.youtube.patches;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapRegionDecoder;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Point;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.SurfaceView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.Locale;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.ResourceUtils;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.PlayerType;
import app.morphe.extension.youtube.shared.ShortsPlayerState;
import app.morphe.extension.youtube.shared.VideoInformation;

@SuppressWarnings("unused")
public class SeekbarThumbnailPreviewPatch {

    private record SeekbarViews(
            FrameLayout previewFrame,
            ImageView thumbnailPreview,
            TextView timestampPreview,
            TextView heatMapPeakPointPreview,
            TextView chapterPreview,
            PopupWindow thumbnailPreviewPopup
    ) {}

    private static ViewOutlineProvider createRoundRectOutlineProvider(final int topOffset) {
        return new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(
                        0,
                        topOffset,
                        view.getWidth(),
                        view.getHeight(),
                        THUMBNAIL_PREVIEW_INNER_RADIUS_DP
                );
            }
        };
    }
    private static GradientDrawable labelBackground() {
        final GradientDrawable shape = new GradientDrawable();
        shape.setColor(Color.argb(153, 0, 0, 0));
        shape.setCornerRadius(Utils.dipToPixels(100));
        return shape;
    }

    private static final int DIP15 = Utils.dipToPixels(15);
    private static final int DIP8 = Utils.dipToPixels(8);
    private static final int THUMBNAIL_PREVIEW_LONG_SIDE = Utils.dipToPixels(160);
    private static final int THUMBNAIL_PREVIEW_DEFAULT_SHORT_SIDE = Utils.dipToPixels(160 * 9.0f / 16);
    private static final LinearLayout.LayoutParams THUMBNAIL_PREVIEW_DEFAULT_PARAMS =
            new LinearLayout.LayoutParams(
                    THUMBNAIL_PREVIEW_LONG_SIDE,
                    THUMBNAIL_PREVIEW_DEFAULT_SHORT_SIDE
            );
    private static final int THUMBNAIL_PREVIEW_DISTANCE_FULLSCREEN_DP = DIP15;
    private static final int THUMBNAIL_PREVIEW_DISTANCE_PORTRAIT_DP = -1 * Utils.dipToPixels(20);
    private static final int THUMBNAIL_PREVIEW_TEXT_ONLY_HEIGHT_DP = Utils.dipToPixels(30);
    private static final int THUMBNAIL_PREVIEW_TEXT_WITH_CHAPTER_HEIGHT_DP =
            THUMBNAIL_PREVIEW_TEXT_ONLY_HEIGHT_DP * 2;
    private static final int THUMBNAIL_PREVIEW_CORNER_RADIUS_DP = Utils.dipToPixels(8);
    private static final int THUMBNAIL_PREVIEW_BORDER_WIDTH_DP = Utils.dipToPixels(2);
    private static final int THUMBNAIL_PREVIEW_INNER_RADIUS_DP = Math.max(
            0,
            THUMBNAIL_PREVIEW_CORNER_RADIUS_DP - THUMBNAIL_PREVIEW_BORDER_WIDTH_DP
    );
    private static final String heatMapPeakPointDescription =
            ResourceUtils.getString("morphe_seekbar_thumbnail_heatmap_peak_point");
    private static final ViewOutlineProvider heatMapPeakPointFullOutline =
            createRoundRectOutlineProvider(0);
    private static final ViewOutlineProvider heatMapPeakPointHalfOutline =
            createRoundRectOutlineProvider(-THUMBNAIL_PREVIEW_INNER_RADIUS_DP);
    private static final int semitransparentWhiteBackgroundColor =
            Color.argb(180, 255, 255, 255);
    private static final ColorDrawable transparentBackgroundDrawable =
            new ColorDrawable(Color.TRANSPARENT);
    private static final int semitransparentBlackBackgroundColor =
            Color.argb(180, 0, 0, 0);

    @SuppressLint("StaticFieldLeak")
    private static SeekbarViews seekbarViews;
    private static Bitmap fineScrubbingPreviewBitmap;
    private static boolean scalePreviewFrame = true;
    // Stock fills this synchronously on the UI thread; reuse it for eligible moves only.
    private static final Point previewPoint = new Point();
    @SuppressLint("StaticFieldLeak")
    private static View pointOwner;
    @SuppressLint("StaticFieldLeak")
    private static View touchOwner;
    @SuppressLint("StaticFieldLeak")
    private static View seekbarOwner;
    private static int previewWidthPx = -1;
    private static int previewHeightPx = -1;
    // Id of the thumbnail container of the scrub preview of the app, resolved at the first use.
    private static int shortsPreviewContainerId;
    private static Bitmap lastAppliedBitmap;
    private static int lastX = -1;
    // Cache the weak identity across taps; only an active preview owns attached views.
    private static WeakReference<View> touchCandidate = new WeakReference<>(null);
    private static long touchDownTime = -1;
    private static float touchEventInitialX;
    private static float touchEventInitialY;

    private static final View.OnAttachStateChangeListener previewAttachment = new View.OnAttachStateChangeListener() {
        @Override
        public void onViewAttachedToWindow(View view) {}

        @Override
        public void onViewDetachedFromWindow(View view) {
            if (view == touchOwner || view == seekbarOwner) {
                endThumbnailPreview();
            }
        }
    };

    /**
     * Injection point.
     */
    public static void setFineScrubbingPreviewBitmap(Bitmap bitmap) {
        if (!Settings.THUMBNAIL_PREVIEW.get() ||
                !PlayerType.getCurrent().isMaximizedOrFullscreen() ||
                ShortsPlayerState.getCurrent().isOpen() ||
                bitmap == null) {
            lastAppliedBitmap = null;
            return;
        }

        fineScrubbingPreviewBitmap = bitmap;
    }

    /**
     * Injection point.
     * The app cuts each storyboard frame at its column and row times the frame size of the
     * storyboard spec, and 1 pixel smaller. The frames of the storyboard image can be larger
     * (spec 159x90, image frames 160x90), so every frame after the first one of a row also shows
     * the side of the frame before it, by 1 more pixel per column.
     * Cut the frame with the frame size of the image instead.
     */
    public static void fixStoryboardFrameRect(Rect frame, BitmapRegionDecoder decoder) {
        try {
            final int specWidth = frame.width() + 1;
            final int specHeight = frame.height() + 1;
            // The last image of a storyboard can have fewer columns and rows.
            final int columns = Math.round((float) decoder.getWidth() / specWidth);
            final int rows = Math.round((float) decoder.getHeight() / specHeight);
            if (columns <= 0 || rows <= 0) return;

            final float frameWidth = (float) decoder.getWidth() / columns;
            final float frameHeight = (float) decoder.getHeight() / rows;
            final int column = Math.round((float) frame.left / specWidth);
            final int row = Math.round((float) frame.top / specHeight);
            frame.set(
                    Math.round(column * frameWidth),
                    Math.round(row * frameHeight),
                    Math.round((column + 1) * frameWidth),
                    Math.round((row + 1) * frameHeight)
            );
        } catch (Exception ex) {
            Logger.printException(() -> "fixStoryboardFrameRect failure", ex);
        }
    }

    /**
     * Injection point, before any RVX coordinate lookup in the stock touch handlers.
     */
    @Nullable
    public static Point prepareThumbnailPreview(View view, MotionEvent event) {
        try {
            if (isThumbnailMotionActive(view, event)) {
                // The slide proxy can have no active bar and leave the Point untouched.
                previewPoint.set(0, 0);
                pointOwner = null;
                return previewPoint;
            }
        } catch (Exception ex) {
            Logger.printException(() -> "prepareThumbnailPreview failure", ex);
        }
        return null;
    }

    /**
     * Injection point in the concrete timebar's point writer. On the slide-to-seek path the
     * interface can be a proxy. Bind the bounds to the view that actually writes this point.
     */
    public static void bindThumbnailCoordinates(View seekbar, Point point) {
        if (point == previewPoint) {
            pointOwner = seekbar;
        }
    }

    private static SeekbarViews setThumbnailPreviewRef(View trackBall) {
        final Context context = trackBall.getRootView().getContext();

        if (seekbarViews != null &&
                seekbarViews.previewFrame().getContext() == context) {
            return seekbarViews;
        }

        seekbarViews = null;

        final LinearLayout containerLayout = new LinearLayout(context);
        containerLayout.setOrientation(LinearLayout.VERTICAL);
        containerLayout.setGravity(Gravity.CENTER_HORIZONTAL);

        final FrameLayout previewFrame = createPreviewFrame(context);
        final ImageView thumbnailPreview = createThumbnailImageView(context);

        previewFrame.setLayoutParams(new LinearLayout.LayoutParams(
                THUMBNAIL_PREVIEW_LONG_SIDE,
                THUMBNAIL_PREVIEW_DEFAULT_SHORT_SIDE
        ));
        previewFrame.addView(thumbnailPreview);
        containerLayout.addView(previewFrame);

        final TextView timestampPreview = createTimestampPreview(context);
        containerLayout.addView(timestampPreview);

        final TextView heatMapPeakPoint = createHeatMapPeakPointPreview(context);
        previewFrame.addView(heatMapPeakPoint);

        final TextView chapterPreview = createChapterPreview(context);
        containerLayout.addView(chapterPreview);

        final PopupWindow thumbnailPreviewPopup = new PopupWindow(containerLayout,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT, false);
        thumbnailPreviewPopup.setTouchable(false);
        thumbnailPreviewPopup.setBackgroundDrawable(transparentBackgroundDrawable);
        thumbnailPreviewPopup.setOnDismissListener(SeekbarThumbnailPreviewPatch::endThumbnailPreview);

        return seekbarViews = new SeekbarViews(
                previewFrame,
                thumbnailPreview,
                timestampPreview,
                heatMapPeakPoint,
                chapterPreview,
                thumbnailPreviewPopup
        );
    }

    // Border is a filled rounded rect + padding (not a stroke) to keep outer/inner corners concentric.
    @SuppressWarnings({"SameParameterValue", "SuspiciousNameCombination"})
    private static FrameLayout createPreviewFrame(Context context) {
        final GradientDrawable frameBackground = new GradientDrawable();
        frameBackground.setColor(semitransparentWhiteBackgroundColor);
        frameBackground.setCornerRadius(THUMBNAIL_PREVIEW_CORNER_RADIUS_DP);

        final FrameLayout previewFrame = new FrameLayout(context);
        previewFrame.setBackground(frameBackground);
        previewFrame.setPadding(
                THUMBNAIL_PREVIEW_BORDER_WIDTH_DP,
                THUMBNAIL_PREVIEW_BORDER_WIDTH_DP,
                THUMBNAIL_PREVIEW_BORDER_WIDTH_DP,
                THUMBNAIL_PREVIEW_BORDER_WIDTH_DP
        );

        return previewFrame;
    }

    @SuppressWarnings("SameParameterValue")
    private static ImageView createThumbnailImageView(Context context) {
        final ImageView thumbnailPreview = new ImageView(context);
        thumbnailPreview.setScaleType(ImageView.ScaleType.CENTER_CROP);
        thumbnailPreview.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(
                        0,
                        0,
                        view.getWidth(),
                        view.getHeight(),
                        THUMBNAIL_PREVIEW_INNER_RADIUS_DP
                );
            }
        });
        thumbnailPreview.setClipToOutline(true);
        thumbnailPreview.setLayoutParams(new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
        ));

        return thumbnailPreview;
    }

    private static TextView createHeatMapPeakPointPreview(Context context) {
        final FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
        );
        params.gravity = Gravity.BOTTOM;

        final TextView heatMapPeakPoint = new TextView(context);
        heatMapPeakPoint.setText(heatMapPeakPointDescription);
        heatMapPeakPoint.setTextColor(Color.WHITE);
        heatMapPeakPoint.setTextSize(10);
        heatMapPeakPoint.setGravity(Gravity.CENTER);
        heatMapPeakPoint.setBackgroundColor(semitransparentBlackBackgroundColor);
        heatMapPeakPoint.setSingleLine(true);
        heatMapPeakPoint.setEllipsize(TextUtils.TruncateAt.END);
        heatMapPeakPoint.setHorizontallyScrolling(false);
        heatMapPeakPoint.setIncludeFontPadding(false);
        heatMapPeakPoint.setPadding(0, Utils.dipToPixels(2), 0, Utils.dipToPixels(2));
        heatMapPeakPoint.setClipToOutline(true);
        heatMapPeakPoint.setLayoutParams(params);

        return heatMapPeakPoint;
    }

    private static TextView createTimestampPreview(Context context) {
        final LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        params.topMargin = Utils.dipToPixels(4);

        final TextView timestampPreview = new TextView(context);
        timestampPreview.setTextColor(Color.WHITE);
        timestampPreview.setTextSize(12);
        timestampPreview.setPadding(Utils.dipToPixels(6), Utils.dipToPixels(2), Utils.dipToPixels(6), Utils.dipToPixels(2));
        timestampPreview.setBackground(labelBackground());
        timestampPreview.setLayoutParams(params);

        return timestampPreview;
    }

    private static TextView createChapterPreview(Context context) {
        final LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        params.topMargin = Utils.dipToPixels(4);

        final TextView chapterPreview = new TextView(context);
        chapterPreview.setTextColor(Color.WHITE);
        chapterPreview.setTextSize(12);
        chapterPreview.setPadding(Utils.dipToPixels(6), Utils.dipToPixels(2), Utils.dipToPixels(6), Utils.dipToPixels(2));
        chapterPreview.setMaxWidth(THUMBNAIL_PREVIEW_LONG_SIDE);
        chapterPreview.setSingleLine(true);
        chapterPreview.setEllipsize(TextUtils.TruncateAt.END);
        chapterPreview.setGravity(Gravity.CENTER_HORIZONTAL);
        chapterPreview.setBackground(labelBackground());
        chapterPreview.setLayoutParams(params);

        return chapterPreview;
    }

    // Match the preview's aspect ratio to the bitmap (which mirrors the video).
    private static void applyBitmapAspectRatio(FrameLayout previewFrame, Bitmap bitmap) {
        final int bitmapWidth = bitmap.getWidth();
        final int bitmapHeight = bitmap.getHeight();

        if (bitmapWidth <= 0 || bitmapHeight <= 0) {
            return;
        }

        final int newWidth;
        final int newHeight;
        if (bitmapWidth >= bitmapHeight) {
            newWidth = THUMBNAIL_PREVIEW_LONG_SIDE;
            newHeight = THUMBNAIL_PREVIEW_LONG_SIDE * bitmapHeight / bitmapWidth;
        } else {
            newHeight = THUMBNAIL_PREVIEW_LONG_SIDE;
            newWidth = THUMBNAIL_PREVIEW_LONG_SIDE * bitmapWidth / bitmapHeight;
        }

        previewFrame.setLayoutParams(
                new LinearLayout.LayoutParams(
                        newWidth, newHeight
                )
        );
    }

    private static String formatSeekTime(int totalSeconds) {
        final int hours = totalSeconds / 3600;
        final int minutes = (totalSeconds % 3600) / 60;
        final int seconds = totalSeconds % 60;

        return (hours > 0)
                ? String.format(Locale.getDefault(), "%d:%02d:%02d", hours, minutes, seconds)
                : String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);
    }

    private static void endThumbnailPreview() {
        if (touchDownTime == -1) {
            return;
        }

        final boolean hadActivePreview = touchOwner != null;
        if (hadActivePreview) {
            touchOwner.removeOnAttachStateChangeListener(previewAttachment);
        }
        if (seekbarOwner != null && seekbarOwner != touchOwner) {
            seekbarOwner.removeOnAttachStateChangeListener(previewAttachment);
        }
        touchOwner = null;
        seekbarOwner = null;
        pointOwner = null;
        touchDownTime = -1;
        lastX = -1;
        fineScrubbingPreviewBitmap = null;
        lastAppliedBitmap = null;
        scalePreviewFrame = true;
        previewWidthPx = -1;
        previewHeightPx = -1;

        final SeekbarViews views = seekbarViews;
        if (hadActivePreview && views != null) {
            if (views.thumbnailPreviewPopup.isShowing()) {
                views.thumbnailPreviewPopup.dismiss();
            }
            views.thumbnailPreview.setImageDrawable(null);
            views.timestampPreview.setVisibility(View.GONE);
            views.heatMapPeakPointPreview.setVisibility(View.GONE);
            views.chapterPreview.setVisibility(View.GONE);
        }
    }

    private static boolean isThumbnailMotionActive(View view, MotionEvent event) {
        final int action = event.getActionMasked();
        if (!Settings.THUMBNAIL_PREVIEW.get()
                || !PlayerType.getCurrent().isMaximizedOrFullscreen()
                || ShortsPlayerState.getCurrent().isOpen()) {
            endThumbnailPreview();
            return false;
        }

        final long downTime = event.getDownTime();
        final View candidate = touchCandidate.get();
        if (action == MotionEvent.ACTION_DOWN) {
            if (touchDownTime == downTime && candidate == view) {
                return false;
            }

            endThumbnailPreview();
            if (view != null && view.isAttachedToWindow()) {
                if (candidate != view) {
                    touchCandidate = new WeakReference<>(view);
                }
                touchDownTime = downTime;
                touchEventInitialX = event.getX();
                touchEventInitialY = event.getY();
            }
            return false;
        }

        if (candidate == null || candidate != view || touchDownTime != downTime) {
            return false;
        }

        if (event.getPointerCount() > 1
                || action == MotionEvent.ACTION_UP
                || action == MotionEvent.ACTION_CANCEL
                || action == MotionEvent.ACTION_POINTER_DOWN
                || (action == MotionEvent.ACTION_MOVE && touchEventInitialY - event.getY() > DIP15)) {
            endThumbnailPreview();
            return false;
        }

        if (action != MotionEvent.ACTION_MOVE || touchEventInitialX <= -1 || touchEventInitialY <= -1) {
            return false;
        }

        if (touchOwner == null && Math.abs(event.getX() - touchEventInitialX) > DIP15) {
            if (!view.isAttachedToWindow()) {
                endThumbnailPreview();
                return false;
            }
            touchOwner = view;
            touchOwner.addOnAttachStateChangeListener(previewAttachment);
        }
        return touchOwner != null;
    }

    private static boolean bindSeekbarOwner(@Nullable View seekbar) {
        if (seekbar == null || !seekbar.isAttachedToWindow()
                || (seekbarOwner != null && seekbarOwner != seekbar)) {
            if (seekbarOwner != null) {
                endThumbnailPreview();
            }
            return false;
        }

        if (seekbarOwner == null) {
            seekbarOwner = seekbar;
            if (seekbar != touchOwner) {
                seekbar.addOnAttachStateChangeListener(previewAttachment);
            }
        }
        return true;
    }

    /**
     * Injection point.
     */
    public static void updateThumbnailPreview(View trackBall, Point trackballPos) {
        final View seekbar = trackballPos == previewPoint ? pointOwner : null;
        pointOwner = null;

        try {
            if (touchOwner == trackBall && bindSeekbarOwner(seekbar)) {
                final int trackballPosX = trackballPos.x;
                final int trackballPosY = trackballPos.y;

                final boolean awaitingFirstBitmap = lastAppliedBitmap == null && fineScrubbingPreviewBitmap != null;
                if ((trackballPosX == lastX && !awaitingFirstBitmap)
                        || (trackballPosX == 0 && trackballPosY == 0)) {
                    return;
                }
                lastX = trackballPosX;

                final SeekbarViews views = setThumbnailPreviewRef(trackBall);

                if (fineScrubbingPreviewBitmap != null) {
                    if (fineScrubbingPreviewBitmap != lastAppliedBitmap) {
                        views.thumbnailPreview.setImageBitmap(fineScrubbingPreviewBitmap);
                        lastAppliedBitmap = fineScrubbingPreviewBitmap;
                    }

                    if (scalePreviewFrame) {
                        applyBitmapAspectRatio(views.previewFrame, fineScrubbingPreviewBitmap);
                        previewWidthPx = -1;
                        previewHeightPx = -1;
                        scalePreviewFrame = false;
                    }
                } else {
                    views.previewFrame.setLayoutParams(THUMBNAIL_PREVIEW_DEFAULT_PARAMS);
                }

                if (trackballPosX >= 0) {
                    final int seekbarWidth = seekbar.getWidth();
                    final long totalVideoMillis = VideoInformation.getVideoLength();

                    if (totalVideoMillis > 0 && seekbarWidth > 0) {
                        final int relativeTrackballPosX = Utils.clamp(
                                trackballPosX - seekbar.getLeft(),
                                0,
                                seekbarWidth
                        );
                        final long currentMillis = (((long) relativeTrackballPosX) * totalVideoMillis) / seekbarWidth;
                        final int currentSeconds = Math.round((float) currentMillis / 1000.0f);
                        final int totalVideoSeconds = Math.round((float) totalVideoMillis / 1000.0f);
                        final String timestampText =
                                formatSeekTime(currentSeconds) +
                                " / " +
                                formatSeekTime(totalVideoSeconds);

                        views.timestampPreview.setText(timestampText);
                        views.timestampPreview.setVisibility(View.VISIBLE);

                        final int previewFrameHeight = views.previewFrame.getHeight();
                        final int heatMapPeakPointHeight = views.heatMapPeakPointPreview.getHeight();
                        views.heatMapPeakPointPreview.setOutlineProvider(
                                (previewFrameHeight > 0 && heatMapPeakPointHeight > 0 &&
                                        (previewFrameHeight - heatMapPeakPointHeight > DIP8))
                                                ? heatMapPeakPointHalfOutline
                                                : heatMapPeakPointFullOutline
                        );

                        views.heatMapPeakPointPreview.setVisibility(
                                ChaptersHookPatch.getHeatMapPeakPoint() ? View.VISIBLE : View.GONE
                        );

                        final CharSequence chapterTitle = ChaptersHookPatch.getChapterTitleAtTime(currentMillis);
                        if (chapterTitle != null) {
                            views.chapterPreview.setText(chapterTitle);
                            views.chapterPreview.setVisibility(View.VISIBLE);
                        } else {
                            views.chapterPreview.setVisibility(View.GONE);
                        }
                    }
                }

                final int previewDistance = PlayerType.getCurrent() == PlayerType.WATCH_WHILE_FULLSCREEN
                        ? THUMBNAIL_PREVIEW_DISTANCE_FULLSCREEN_DP
                        : THUMBNAIL_PREVIEW_DISTANCE_PORTRAIT_DP;
                final int textHeight = views.chapterPreview.getVisibility() == View.VISIBLE
                        ? THUMBNAIL_PREVIEW_TEXT_WITH_CHAPTER_HEIGHT_DP
                        : THUMBNAIL_PREVIEW_TEXT_ONLY_HEIGHT_DP;

                // Wait until the first bitmap so the previewFrame shows immediately with the correct
                // aspect ratio and Y offset, avoiding a jump from a default 16:9 position.
                views.previewFrame.setVisibility(
                        lastAppliedBitmap != null
                                ? View.VISIBLE
                                : View.INVISIBLE
                );

                final ViewGroup.LayoutParams previewParams = views.previewFrame.getLayoutParams();
                if (previewWidthPx < 0) {
                    previewWidthPx = previewParams.width;
                }
                if (previewHeightPx < 0) {
                    previewHeightPx = previewParams.height;
                }

                final PopupWindow thumbnailPreviewPopup = views.thumbnailPreviewPopup;
                final View rootView = trackBall.getRootView();
                final int screenWidth = rootView.getContext().getResources().getDisplayMetrics().widthPixels;
                final int targetX = Utils.clamp(
                        trackballPosX - (previewWidthPx / 2),
                        0,
                        screenWidth - previewWidthPx
                );
                final int targetY =
                        trackballPosY -
                        previewHeightPx -
                        previewDistance -
                        textHeight;

                if (!thumbnailPreviewPopup.isShowing()) {
                    // Wait until the first bitmap so the popup shows immediately with the correct
                    // aspect ratio and Y offset, avoiding a jump from a default 16:9 position.
                    if (rootView.getWindowToken() != null && lastAppliedBitmap != null) {
                        // Keep the frame padding and image outline; only hide the white fill.
                        views.previewFrame.getBackground().setAlpha(
                                Settings.HIDE_THUMBNAIL_PREVIEW_BORDER.get() ? 0 : 255
                        );

                        thumbnailPreviewPopup.showAtLocation(rootView, Gravity.NO_GRAVITY, targetX, targetY);
                    }
                } else {
                    thumbnailPreviewPopup.update(targetX, targetY, thumbnailPreviewPopup.getWidth(),
                            thumbnailPreviewPopup.getHeight());
                }
            }
        } catch (Exception ex) {
            Logger.printException(() -> "updateThumbnailPreview failure", ex);
        }
    }

    /**
     * Injection point.
     * Called when the full screen seek preview is shown.
     * <p>
     * The app fits the preview in the player, so the sides of a video zoomed to fill the screen
     * stay visible next to it. Scale the preview to the size of the video instead.
     */
    public static void setBigBoardScale(@Nullable ImageView preview) {
        if (preview == null) return;

        // The preview is laid out after it is shown the first time, and after the screen rotates.
        preview.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                preview.getViewTreeObserver().removeOnPreDrawListener(this);
                try {
                    float scaleX = 1;
                    float scaleY = 1;
                    // The app crops the preview of vertical videos to their zoom itself.
                    if (preview.getScaleType() == ImageView.ScaleType.FIT_CENTER
                            && preview.getRootView().findViewById(ResourceUtils.getIdIdentifier("player_view"))
                            instanceof ViewGroup playerView) {
                        // The video renderers are in one child of the player, sized to the video and to the
                        // zoom of the app. The renderers it does not use keep an old size, so use that child.
                        View video = Utils.getChildView(playerView, true, view -> view instanceof SurfaceView);
                        while (video != null && video.getParent() != playerView) {
                            video = video.getParent() instanceof View parent ? parent : null;
                        }

                        final int width = preview.getWidth();
                        final int height = preview.getHeight();
                        if (video != null && width > 0 && height > 0
                                && video.getWidth() > 0 && video.getHeight() > 0) {
                            // Size of the video on the screen, also when the player is scaled
                            // (Restore pinch to zoom, Fullscreen video scale).
                            final float[] videoSize = {video.getWidth(), video.getHeight()};
                            // The app lays out only its last renderer. Include the transforms between
                            // its video surface and that child too (the app sets none on 21.43 - 21.45).
                            if (video instanceof ViewGroup group && group.getChildCount() > 0) {
                                View renderer = group.getChildAt(group.getChildCount() - 1);
                                View surface = renderer instanceof ViewGroup rendererGroup
                                        ? Utils.getChildView(rendererGroup, true, view -> view instanceof SurfaceView)
                                        : renderer;
                                for (View view = surface; view != null && view != video;
                                     view = view.getParent() instanceof View parent ? parent : null) {
                                    view.getMatrix().mapVectors(videoSize);
                                }
                            }
                            for (View view = video; view != null;
                                 view = view.getParent() instanceof View parent ? parent : null) {
                                view.getMatrix().mapVectors(videoSize);
                            }
                            // Scale of the views that hold the preview.
                            final float[] parentScale = {1, 1};
                            for (ViewParent parent = preview.getParent(); parent instanceof View view;
                                 parent = view.getParent()) {
                                view.getMatrix().mapVectors(parentScale);
                            }

                            // Size of the video when it fits in the preview.
                            final float fitWidth = Math.min(
                                    width, (float) height * video.getWidth() / video.getHeight());
                            final float fitHeight = fitWidth * video.getHeight() / video.getWidth();
                            scaleX = Math.max(1, Math.abs(videoSize[0] / parentScale[0]) / fitWidth);
                            scaleY = Math.max(1, Math.abs(videoSize[1] / parentScale[1]) / fitHeight);
                        }
                    }

                    preview.setScaleX(scaleX);
                    preview.setScaleY(scaleY);
                } catch (Exception ex) {
                    Logger.printException(() -> "setBigBoardScale failure", ex);
                }
                return true;
            }
        });
    }

    /**
     * Injection point.
     */
    public static boolean disableBigBoardUpdate() {
        return Settings.THUMBNAIL_PREVIEW.get();
    }

    /**
     * Injection point.
     */
    public static boolean disableShortsSeekbarThumbnails(boolean original) {
        if (Settings.THUMBNAIL_PREVIEW.get()) {
            return false;
        }
        return original;
    }

    /**
     * Injection point.
     * The Shorts scrub preview is the preview of the app, not the popup of this patch. The app draws its white
     * border as the background of the thumbnail container, so hide that background the same way the popup does.
     * Called at every move of the seekbar, so the setting also applies to a preview that is already inflated.
     */
    public static void updateShortsPreviewBorder(View shortsPreview) {
        try {
            if (shortsPreviewContainerId == 0) {
                shortsPreviewContainerId = ResourceUtils.getIdIdentifier("thumbnail_container");
            }

            final View container = shortsPreview.findViewById(shortsPreviewContainerId);
            if (container != null) {
                setPreviewBorderHidden(container.getBackground(), isPreviewBorderHidden());
            }
        } catch (Exception ex) {
            Logger.printException(() -> "updateShortsPreviewBorder failure", ex);
        }
    }

    /**
     * The option sits below the thumbnail preview option and is unavailable while that one is off.
     */
    private static boolean isPreviewBorderHidden() {
        return Settings.HIDE_THUMBNAIL_PREVIEW_BORDER.isAvailable()
                && Settings.HIDE_THUMBNAIL_PREVIEW_BORDER.get();
    }

    /**
     * Keep the padding and the outline of the container, so the thumbnail keeps its size and rounded corners.
     */
    private static void setPreviewBorderHidden(@Nullable Drawable border, boolean hidden) {
        final int alpha = hidden ? 0 : 255;
        if (border != null && border.getAlpha() != alpha) {
            border.mutate().setAlpha(alpha);
        }
    }

}
