package dev.vortexnode.sbrowserx.extension;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Lightweight Edge-style fullscreen Bing wallpaper carousel dialog.
 * Lazily instantiated only when opened from Start Page menu or Start Page settings.
 */
public final class SBrowserXWallpaperPickerDialog {

    private SBrowserXWallpaperPickerDialog() {}

    public static void show(Context context, Runnable onApplied) {
        if (context == null) return;
        SBrowserXPrefs.markFeatureViewed(context, SBrowserXPrefs.FEATURE_ONLINE_WP_GALLERY);
        new PickerSession(context, onApplied).open();
    }

    private static final class PickerSession {
        private final Context mContext;
        private final Runnable mOnApplied;
        private final Handler mMainHandler = new Handler(Looper.getMainLooper());
        private final ExecutorService mExecutor = Executors.newFixedThreadPool(3);
        private final Map<String, Bitmap> mPreviewCache = new ConcurrentHashMap<>();
        private final List<SBrowserXStartPageServer.BingWallpaperEntry> mEntries = new ArrayList<>();
        private final List<FrameLayout> mCardViews = new ArrayList<>();

        private Dialog mDialog;
        private SnappingCarouselView mCarousel;
        private LinearLayout mTrack;
        private ProgressBar mLoadingSpinner;
        private TextView mEmptyText;
        private View mBottomBar;
        private FrameLayout mDownloadBtn;
        private FrameLayout mApplyBtn;
        private ProgressBar mActionSpinner;

        private int mCardWidth;
        private int mCardHeight;
        private int mCardGap;
        private int mSidePadding;
        private int mSelectedIndex = 0;
        private volatile boolean mDismissed = false;
        private volatile boolean mBusy = false;
        private volatile int mLoadGen = 0;
        private String mActiveSource = SBrowserXStartPageServer.ONLINE_SRC_BING;
        private final List<TextView> mTabViews = new ArrayList<>();

        PickerSession(Context context, Runnable onApplied) {
            mContext = context;
            mOnApplied = onApplied;
            mActiveSource = SBrowserXPrefs.getStartPageOnlineWallpaperSource(context);
        }

        private int dp(int v) {
            return Math.round(v * mContext.getResources().getDisplayMetrics().density);
        }

        void open() {
            mDialog = new Dialog(mContext, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
            Window window = mDialog.getWindow();
            if (window != null) {
                window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
                window.setBackgroundDrawable(new GradientDrawable(
                        GradientDrawable.Orientation.TOP_BOTTOM,
                        new int[] { 0xF00B0D12, 0xF50E1118 }));
                window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
                window.setStatusBarColor(Color.TRANSPARENT);
                window.setNavigationBarColor(Color.TRANSPARENT);
                try {
                    window.setDecorFitsSystemWindows(false);
                } catch (Throwable ignored) {}
            }

            DisplayMetrics dm = mContext.getResources().getDisplayMetrics();
            int screenW = Math.max(1, dm.widthPixels);
            int screenH = Math.max(1, dm.heightPixels);
            mCardWidth = Math.round(screenW * 0.74f);
            mCardHeight = Math.min(Math.round(mCardWidth * 1.62f), Math.round(screenH * 0.60f));
            mCardGap = dp(14);
            mSidePadding = Math.max(dp(16), (screenW - mCardWidth) / 2);

            FrameLayout root = new FrameLayout(mContext);
            root.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            LinearLayout content = new LinearLayout(mContext);
            content.setOrientation(LinearLayout.VERTICAL);
            content.setLayoutParams(new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            root.setOnApplyWindowInsetsListener((v, insets) -> {
                int top = insets.getSystemWindowInsetTop();
                int bottom = insets.getSystemWindowInsetBottom();
                content.setPadding(0, top, 0, bottom);
                return insets;
            });

            // Header bar (centered title)
            FrameLayout header = new FrameLayout(mContext);
            LinearLayout.LayoutParams headerLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            headerLp.setMargins(dp(20), dp(2), dp(20), dp(2));
            header.setLayoutParams(headerLp);

            TextView titleView = new TextView(mContext);
            titleView.setText(SBrowserXStrings.get("sp_change_online_wp"));
            titleView.setTextColor(Color.WHITE);
            titleView.setTextSize(20f);
            titleView.setTypeface(Typeface.DEFAULT_BOLD);
            titleView.setGravity(Gravity.CENTER_HORIZONTAL);
            titleView.setSingleLine(true);
            titleView.setEllipsize(TextUtils.TruncateAt.END);
            FrameLayout.LayoutParams titleLp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            titleLp.gravity = Gravity.CENTER;
            header.addView(titleView, titleLp);

            content.addView(header);

            // Source tabs: Bing | Spotlight | NASA | Mix
            content.addView(buildSourceTabs());

            // Center carousel container
            FrameLayout centerArea = new FrameLayout(mContext);
            LinearLayout.LayoutParams centerLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
            centerArea.setLayoutParams(centerLp);

            mCarousel = new SnappingCarouselView(mContext);
            mCarousel.setHorizontalScrollBarEnabled(false);
            mCarousel.setOverScrollMode(View.OVER_SCROLL_NEVER);
            mCarousel.setClipToPadding(false);
            mCarousel.setPadding(mSidePadding, 0, mSidePadding, 0);

            mTrack = new LinearLayout(mContext);
            mTrack.setOrientation(LinearLayout.HORIZONTAL);
            mTrack.setGravity(Gravity.CENTER_VERTICAL);
            mCarousel.addView(mTrack, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT));

            centerArea.addView(mCarousel, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            mLoadingSpinner = new ProgressBar(mContext);
            FrameLayout.LayoutParams spinLp = new FrameLayout.LayoutParams(dp(40), dp(40));
            spinLp.gravity = Gravity.CENTER;
            centerArea.addView(mLoadingSpinner, spinLp);

            mEmptyText = new TextView(mContext);
            mEmptyText.setText(SBrowserXStrings.get("sp_wp_empty_gallery"));
            mEmptyText.setTextColor(0xB3FFFFFF);
            mEmptyText.setTextSize(15f);
            mEmptyText.setGravity(Gravity.CENTER);
            mEmptyText.setVisibility(View.GONE);
            FrameLayout.LayoutParams emptyLp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            emptyLp.gravity = Gravity.CENTER;
            emptyLp.setMargins(dp(32), 0, dp(32), 0);
            centerArea.addView(mEmptyText, emptyLp);

            content.addView(centerArea);

            // Bottom action bar: Close (X) + Download + Apply (checkmark)
            FrameLayout bottomWrap = new FrameLayout(mContext);
            LinearLayout.LayoutParams bottomWrapLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            bottomWrapLp.setMargins(0, dp(10), 0, dp(22));
            bottomWrap.setLayoutParams(bottomWrapLp);

            LinearLayout actions = new LinearLayout(mContext);
            actions.setOrientation(LinearLayout.HORIZONTAL);
            actions.setGravity(Gravity.CENTER);
            mBottomBar = actions;

            FrameLayout closeBtn = createIconCircleButton(dp(56), 0x26FFFFFF, 0x44FFFFFF, createCloseIcon());
            closeBtn.setOnClickListener(v -> dismiss());
            LinearLayout.LayoutParams closeLp = new LinearLayout.LayoutParams(dp(56), dp(56));
            closeLp.setMargins(0, 0, dp(22), 0);
            actions.addView(closeBtn, closeLp);

            mDownloadBtn = createIconCircleButton(dp(56), 0x26FFFFFF, 0x44FFFFFF, createDownloadIcon());
            mDownloadBtn.setOnClickListener(v -> onDownloadClicked());
            mDownloadBtn.setVisibility(View.INVISIBLE);
            LinearLayout.LayoutParams dlLp = new LinearLayout.LayoutParams(dp(56), dp(56));
            dlLp.setMargins(0, 0, dp(22), 0);
            actions.addView(mDownloadBtn, dlLp);

            int applyAccent = SBrowserXHooks.getUiAccentColor(mContext);
            if (applyAccent == 0) applyAccent = 0xFF0381FE;
            mApplyBtn = createIconCircleButton(dp(56), applyAccent, 0, createCheckIcon());
            mApplyBtn.setOnClickListener(v -> onApplyClicked());
            mApplyBtn.setVisibility(View.INVISIBLE);
            LinearLayout.LayoutParams applyLp = new LinearLayout.LayoutParams(dp(56), dp(56));
            actions.addView(mApplyBtn, applyLp);

            FrameLayout.LayoutParams actionsLp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            actionsLp.gravity = Gravity.CENTER;
            bottomWrap.addView(actions, actionsLp);

            mActionSpinner = new ProgressBar(mContext);
            mActionSpinner.setVisibility(View.GONE);
            FrameLayout.LayoutParams actSpinLp = new FrameLayout.LayoutParams(dp(36), dp(36));
            actSpinLp.gravity = Gravity.CENTER;
            bottomWrap.addView(mActionSpinner, actSpinLp);

            content.addView(bottomWrap);
            root.addView(content);

            mDialog.setContentView(root);
            mDialog.setOnDismissListener(d -> cleanup());
            mDialog.show();

            loadGallery();
        }

        private void dismiss() {
            if (mDialog != null && mDialog.isShowing()) {
                try {
                    mDialog.dismiss();
                } catch (Throwable ignored) {}
            }
        }

        private void cleanup() {
            mDismissed = true;
            try {
                mExecutor.shutdownNow();
            } catch (Throwable ignored) {}
            mPreviewCache.clear();
            mCardViews.clear();
        }

        private View buildSourceTabs() {
            HorizontalScrollView hsv = new HorizontalScrollView(mContext);
            hsv.setHorizontalScrollBarEnabled(false);
            hsv.setOverScrollMode(View.OVER_SCROLL_NEVER);
            hsv.setFillViewport(true);
            hsv.setClipToPadding(false);
            hsv.setPadding(dp(16), dp(12), dp(16), dp(4));

            LinearLayout row = new LinearLayout(mContext);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER);

            String[] keys = new String[] {
                    SBrowserXStartPageServer.ONLINE_SRC_BING,
                    SBrowserXStartPageServer.ONLINE_SRC_SPOTLIGHT,
                    SBrowserXStartPageServer.ONLINE_SRC_NASA,
                    SBrowserXStartPageServer.ONLINE_SRC_MIX
            };
            String[] labels = new String[] {
                    "Bing",
                    "Spotlight",
                    "NASA",
                    SBrowserXStrings.get(SBrowserXStrings.SP_ONLINE_TAB_MIX)
            };

            mTabViews.clear();
            for (int i = 0; i < keys.length; i++) {
                final String srcKey = keys[i];
                TextView tv = new TextView(mContext);
                tv.setTag(srcKey);
                tv.setText(labels[i]);
                tv.setTextSize(13f);
                tv.setTypeface(Typeface.DEFAULT_BOLD);
                tv.setSingleLine(true);
                tv.setPadding(dp(16), dp(8), dp(16), dp(8));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                if (i < keys.length - 1) lp.setMargins(0, 0, dp(8), 0);
                tv.setOnClickListener(v -> {
                    if (srcKey.equals(mActiveSource)) return;
                    mActiveSource = srcKey;
                    SBrowserXPrefs.setStartPageOnlineWallpaperSource(mContext, srcKey);
                    updateTabStyles();
                    loadGallery();
                });
                row.addView(tv, lp);
                mTabViews.add(tv);
            }
            updateTabStyles();
            hsv.addView(row);
            return hsv;
        }

        private void updateTabStyles() {
            int accent = SBrowserXHooks.getUiAccentColor(mContext);
            if (accent == 0) accent = 0xFF0381FE;
            for (TextView tv : mTabViews) {
                boolean active = mActiveSource.equals(tv.getTag());
                GradientDrawable bg = new GradientDrawable();
                bg.setCornerRadius(dp(18));
                if (active) {
                    bg.setColor(accent);
                    tv.setTextColor(Color.WHITE);
                } else {
                    bg.setColor(0x22FFFFFF);
                    bg.setStroke(dp(1), 0x33FFFFFF);
                    tv.setTextColor(0xCCFFFFFF);
                }
                tv.setBackground(bg);
            }
        }

        private void loadGallery() {
            final int gen = ++mLoadGen;
            final String src = mActiveSource;
            mEntries.clear();
            mCardViews.clear();
            mTrack.removeAllViews();
            mPreviewCache.clear();
            mDownloadBtn.setVisibility(View.INVISIBLE);
            mApplyBtn.setVisibility(View.INVISIBLE);
            mEmptyText.setVisibility(View.GONE);
            mLoadingSpinner.setVisibility(View.VISIBLE);

            mExecutor.execute(() -> {
                List<SBrowserXStartPageServer.BingWallpaperEntry> list =
                        SBrowserXStartPageServer.fetchOnlineWallpaperGallery(mContext, src, 20);
                if (mDismissed || gen != mLoadGen) return;
                mMainHandler.post(() -> {
                    if (mDismissed || gen != mLoadGen) return;
                    mLoadingSpinner.setVisibility(View.GONE);
                    if (list == null || list.isEmpty()) {
                        mEmptyText.setVisibility(View.VISIBLE);
                        return;
                    }
                    mEntries.clear();
                    mEntries.addAll(list);
                    buildCards();
                    mDownloadBtn.setVisibility(View.VISIBLE);
                    mApplyBtn.setVisibility(View.VISIBLE);
                });
            });
        }

        private void buildCards() {
            mTrack.removeAllViews();
            mCardViews.clear();

            String currentMode = SBrowserXPrefs.getStartPageWallpaperMode(mContext);
            String activeStory = SBrowserXStartPageServer.WALLPAPER_ONLINE.equals(currentMode)
                    ? SBrowserXPrefs.prefs(mContext).getString("sbx_bing_last_story", "")
                    : "";

            int initialIndex = 0;
            for (int i = 0; i < mEntries.size(); i++) {
                if (!activeStory.isEmpty() && activeStory.equals(mEntries.get(i).storyKey)) {
                    initialIndex = i;
                    break;
                }
            }
            mSelectedIndex = initialIndex;

            final int radius = dp(22);
            for (int i = 0; i < mEntries.size(); i++) {
                final int idx = i;
                final SBrowserXStartPageServer.BingWallpaperEntry entry = mEntries.get(i);
                boolean isCurrent = !activeStory.isEmpty() && activeStory.equals(entry.storyKey);

                FrameLayout card = new FrameLayout(mContext);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(mCardWidth, mCardHeight);
                if (i < mEntries.size() - 1) lp.setMargins(0, 0, mCardGap, 0);
                card.setLayoutParams(lp);
                card.setBackgroundColor(0xFF1A1D24);
                card.setClipToOutline(true);
                card.setOutlineProvider(new ViewOutlineProvider() {
                    @Override
                    public void getOutline(View view, Outline outline) {
                        outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radius);
                    }
                });

                ImageView iv = new ImageView(mContext);
                iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                card.addView(iv, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

                ProgressBar cardSpin = new ProgressBar(mContext);
                FrameLayout.LayoutParams csLp = new FrameLayout.LayoutParams(dp(28), dp(28));
                csLp.gravity = Gravity.CENTER;
                card.addView(cardSpin, csLp);

                if (isCurrent) {
                    TextView badge = new TextView(mContext);
                    badge.setText(SBrowserXStrings.get("sp_wp_current_badge"));
                    badge.setTextColor(Color.WHITE);
                    badge.setTextSize(12f);
                    badge.setTypeface(Typeface.DEFAULT_BOLD);
                    badge.setPadding(dp(12), dp(6), dp(12), dp(6));
                    GradientDrawable badgeBg = new GradientDrawable();
                    badgeBg.setColor(0xB3000000);
                    badgeBg.setCornerRadius(dp(16));
                    badge.setBackground(badgeBg);
                    FrameLayout.LayoutParams bLp = new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    bLp.gravity = Gravity.TOP | Gravity.START;
                    bLp.setMargins(dp(14), dp(14), dp(14), 0);
                    card.addView(badge, bLp);
                }

                // Bottom gradient + metadata
                LinearLayout metaBox = new LinearLayout(mContext);
                metaBox.setOrientation(LinearLayout.VERTICAL);
                metaBox.setPadding(dp(16), dp(36), dp(16), dp(16));
                metaBox.setBackground(new GradientDrawable(
                        GradientDrawable.Orientation.TOP_BOTTOM,
                        new int[] { 0x00000000, 0x99000000, 0xE0000000 }));

                if (!entry.dateFormatted.isEmpty()) {
                    TextView dateTv = new TextView(mContext);
                    dateTv.setText(entry.dateFormatted);
                    dateTv.setTextColor(0xCCFFFFFF);
                    dateTv.setTextSize(12f);
                    dateTv.setSingleLine(true);
                    metaBox.addView(dateTv);
                }

                if (!entry.title.isEmpty()) {
                    TextView titleTv = new TextView(mContext);
                    titleTv.setText(entry.title);
                    titleTv.setTextColor(Color.WHITE);
                    titleTv.setTextSize(16f);
                    titleTv.setTypeface(Typeface.DEFAULT_BOLD);
                    titleTv.setMaxLines(2);
                    titleTv.setEllipsize(TextUtils.TruncateAt.END);
                    LinearLayout.LayoutParams tLp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    tLp.setMargins(0, dp(3), 0, 0);
                    metaBox.addView(titleTv, tLp);
                }

                if (!entry.copyright.isEmpty()) {
                    TextView copyTv = new TextView(mContext);
                    copyTv.setText(entry.copyright);
                    copyTv.setTextColor(0xB3FFFFFF);
                    copyTv.setTextSize(12f);
                    copyTv.setMaxLines(2);
                    copyTv.setEllipsize(TextUtils.TruncateAt.END);
                    LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    cLp.setMargins(0, dp(4), 0, 0);
                    metaBox.addView(copyTv, cLp);
                }

                FrameLayout.LayoutParams metaLp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                metaLp.gravity = Gravity.BOTTOM;
                card.addView(metaBox, metaLp);

                card.setOnClickListener(v -> {
                    if (mSelectedIndex != idx) {
                        mCarousel.snapToIndex(idx, true);
                    }
                });

                mTrack.addView(card);
                mCardViews.add(card);
                loadCardPreview(entry, iv, cardSpin);
            }

            final int startIdx = initialIndex;
            mCarousel.post(() -> {
                if (mDismissed) return;
                mCarousel.snapToIndex(startIdx, false);
                updateCardTransforms(mCarousel.getScrollX());
            });
        }

        private void loadCardPreview(SBrowserXStartPageServer.BingWallpaperEntry entry,
                                     ImageView iv, ProgressBar spin) {
            Bitmap cached = mPreviewCache.get(entry.storyKey);
            if (cached != null && !cached.isRecycled()) {
                iv.setImageBitmap(cached);
                spin.setVisibility(View.GONE);
                return;
            }
            mExecutor.execute(() -> {
                if (mDismissed) return;
                byte[] bytes = SBrowserXStartPageServer.fetchPreviewBytes(entry.previewUrl);
                if (mDismissed || bytes == null || bytes.length == 0) {
                    mMainHandler.post(() -> {
                        if (!mDismissed) spin.setVisibility(View.GONE);
                    });
                    return;
                }
                Bitmap bmp = decodeSampledBitmap(bytes, mCardWidth, mCardHeight);
                if (bmp == null || mDismissed) return;
                mPreviewCache.put(entry.storyKey, bmp);
                mMainHandler.post(() -> {
                    if (mDismissed) return;
                    iv.setImageBitmap(bmp);
                    spin.setVisibility(View.GONE);
                });
            });
        }

        private static Bitmap decodeSampledBitmap(byte[] bytes, int reqW, int reqH) {
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inJustDecodeBounds = true;
            BitmapFactory.decodeByteArray(bytes, 0, bytes.length, opts);
            int inSampleSize = 1;
            int halfH = opts.outHeight / 2;
            int halfW = opts.outWidth / 2;
            while (reqW > 0 && reqH > 0
                    && (halfH / inSampleSize) >= reqH
                    && (halfW / inSampleSize) >= reqW) {
                inSampleSize *= 2;
            }
            opts.inJustDecodeBounds = false;
            opts.inSampleSize = Math.max(1, inSampleSize);
            opts.inPreferredConfig = Bitmap.Config.RGB_565;
            return BitmapFactory.decodeByteArray(bytes, 0, bytes.length, opts);
        }

        private void updateCardTransforms(int scrollX) {
            int step = mCardWidth + mCardGap;
            if (step <= 0) return;
            for (int i = 0; i < mCardViews.size(); i++) {
                View card = mCardViews.get(i);
                int cardCenterScroll = i * step;
                float dist = Math.min(1f, Math.abs(scrollX - cardCenterScroll) / (float) step);
                float scale = 1.0f - 0.10f * dist;
                float alpha = 1.0f - 0.28f * dist;
                card.setScaleX(scale);
                card.setScaleY(scale);
                card.setAlpha(alpha);
            }
        }

        private void setActionBusy(boolean busy) {
            mBusy = busy;
            mBottomBar.setVisibility(busy ? View.INVISIBLE : View.VISIBLE);
            mActionSpinner.setVisibility(busy ? View.VISIBLE : View.GONE);
        }

        private void onDownloadClicked() {
            if (mBusy || mEntries.isEmpty()) return;
            int idx = Math.max(0, Math.min(mSelectedIndex, mEntries.size() - 1));
            SBrowserXStartPageServer.BingWallpaperEntry entry = mEntries.get(idx);
            setActionBusy(true);
            mExecutor.execute(() -> {
                boolean ok = SBrowserXStartPageServer.saveBingWallpaperToGallery(mContext, entry);
                if (mDismissed) return;
                mMainHandler.post(() -> {
                    if (mDismissed) return;
                    setActionBusy(false);
                    Toast.makeText(mContext,
                            ok ? SBrowserXStrings.get("sp_wp_saved_gallery")
                                    : SBrowserXStrings.get("sp_wp_save_failed"),
                            Toast.LENGTH_SHORT).show();
                });
            });
        }

        private void onApplyClicked() {
            if (mBusy || mEntries.isEmpty()) return;
            int idx = Math.max(0, Math.min(mSelectedIndex, mEntries.size() - 1));
            SBrowserXStartPageServer.BingWallpaperEntry entry = mEntries.get(idx);
            setActionBusy(true);
            mExecutor.execute(() -> {
                boolean ok = SBrowserXStartPageServer.applyOnlineWallpaperEntry(mContext, entry);
                if (mDismissed) return;
                mMainHandler.post(() -> {
                    if (mDismissed) return;
                    setActionBusy(false);
                    Toast.makeText(mContext,
                            ok ? SBrowserXStrings.get(SBrowserXStrings.SP_WP_UPDATED)
                                    : SBrowserXStrings.get(SBrowserXStrings.SP_WP_ERROR),
                            Toast.LENGTH_SHORT).show();
                    if (ok) {
                        if (mOnApplied != null) mOnApplied.run();
                        dismiss();
                    }
                });
            });
        }

        private FrameLayout createIconCircleButton(int sizePx, int fillColor, int strokeColor, Drawable icon) {
            FrameLayout btn = new FrameLayout(mContext);
            GradientDrawable bg = new GradientDrawable();
            bg.setShape(GradientDrawable.OVAL);
            bg.setColor(fillColor);
            if (strokeColor != 0) bg.setStroke(dp(1), strokeColor);
            btn.setBackground(bg);

            ImageView iv = new ImageView(mContext);
            iv.setImageDrawable(icon);
            int iconSize = Math.round(sizePx * 0.44f);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(iconSize, iconSize);
            lp.gravity = Gravity.CENTER;
            btn.addView(iv, lp);
            return btn;
        }

        private Drawable createCloseIcon() {
            return new Drawable() {
                private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
                {
                    p.setColor(Color.WHITE);
                    p.setStyle(Paint.Style.STROKE);
                    p.setStrokeCap(Paint.Cap.ROUND);
                }
                @Override
                public void draw(Canvas canvas) {
                    int w = getBounds().width();
                    int h = getBounds().height();
                    p.setStrokeWidth(Math.max(2f, w * 0.11f));
                    float pad = w * 0.18f;
                    canvas.drawLine(pad, pad, w - pad, h - pad, p);
                    canvas.drawLine(w - pad, pad, pad, h - pad, p);
                }
                @Override public void setAlpha(int alpha) { p.setAlpha(alpha); }
                @Override public void setColorFilter(android.graphics.ColorFilter cf) { p.setColorFilter(cf); }
                @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
            };
        }

        private Drawable createDownloadIcon() {
            return new Drawable() {
                private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
                {
                    p.setColor(Color.WHITE);
                    p.setStyle(Paint.Style.STROKE);
                    p.setStrokeCap(Paint.Cap.ROUND);
                    p.setStrokeJoin(Paint.Join.ROUND);
                }
                @Override
                public void draw(Canvas canvas) {
                    int w = getBounds().width();
                    int h = getBounds().height();
                    p.setStrokeWidth(Math.max(2f, w * 0.10f));
                    float cx = w * 0.5f;
                    canvas.drawLine(cx, h * 0.14f, cx, h * 0.66f, p);
                    Path arrow = new Path();
                    arrow.moveTo(w * 0.28f, h * 0.46f);
                    arrow.lineTo(cx, h * 0.68f);
                    arrow.lineTo(w * 0.72f, h * 0.46f);
                    canvas.drawPath(arrow, p);
                    Path tray = new Path();
                    tray.moveTo(w * 0.18f, h * 0.70f);
                    tray.lineTo(w * 0.18f, h * 0.85f);
                    tray.lineTo(w * 0.82f, h * 0.85f);
                    tray.lineTo(w * 0.82f, h * 0.70f);
                    canvas.drawPath(tray, p);
                }
                @Override public void setAlpha(int alpha) { p.setAlpha(alpha); }
                @Override public void setColorFilter(android.graphics.ColorFilter cf) { p.setColorFilter(cf); }
                @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
            };
        }

        private Drawable createCheckIcon() {
            return new Drawable() {
                private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
                {
                    p.setColor(Color.WHITE);
                    p.setStyle(Paint.Style.STROKE);
                    p.setStrokeCap(Paint.Cap.ROUND);
                    p.setStrokeJoin(Paint.Join.ROUND);
                }
                @Override
                public void draw(Canvas canvas) {
                    int w = getBounds().width();
                    int h = getBounds().height();
                    p.setStrokeWidth(Math.max(2.5f, w * 0.11f));
                    Path check = new Path();
                    check.moveTo(w * 0.20f, h * 0.52f);
                    check.lineTo(w * 0.42f, h * 0.74f);
                    check.lineTo(w * 0.80f, h * 0.28f);
                    canvas.drawPath(check, p);
                }
                @Override public void setAlpha(int alpha) { p.setAlpha(alpha); }
                @Override public void setColorFilter(android.graphics.ColorFilter cf) { p.setColorFilter(cf); }
                @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
            };
        }

        private final class SnappingCarouselView extends HorizontalScrollView {
            private final GestureDetector mDetector;
            private boolean mFlingHandled = false;

            SnappingCarouselView(Context context) {
                super(context);
                mDetector = new GestureDetector(context, new GestureDetector.SimpleOnGestureListener() {
                    @Override
                    public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
                        if (Math.abs(velocityX) > 350f) {
                            mFlingHandled = true;
                            int target = mSelectedIndex + (velocityX < 0 ? 1 : -1);
                            snapToIndex(target, true);
                            return true;
                        }
                        return false;
                    }
                });
            }

            @Override
            public boolean onTouchEvent(MotionEvent ev) {
                mFlingHandled = false;
                boolean detectorHandled = mDetector.onTouchEvent(ev);
                if (detectorHandled) return true;
                boolean superHandled = super.onTouchEvent(ev);
                int action = ev.getActionMasked();
                if ((action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) && !mFlingHandled) {
                    int step = mCardWidth + mCardGap;
                    if (step > 0) {
                        int nearest = Math.round(getScrollX() / (float) step);
                        post(() -> snapToIndex(nearest, true));
                    }
                }
                return superHandled;
            }

            @Override
            protected void onScrollChanged(int l, int t, int oldl, int oldt) {
                super.onScrollChanged(l, t, oldl, oldt);
                updateCardTransforms(l);
            }

            void snapToIndex(int index, boolean smooth) {
                if (mEntries.isEmpty()) return;
                int clamped = Math.max(0, Math.min(index, mEntries.size() - 1));
                mSelectedIndex = clamped;
                int targetX = clamped * (mCardWidth + mCardGap);
                if (smooth) {
                    smoothScrollTo(targetX, 0);
                } else {
                    scrollTo(targetX, 0);
                }
            }
        }
    }
}
