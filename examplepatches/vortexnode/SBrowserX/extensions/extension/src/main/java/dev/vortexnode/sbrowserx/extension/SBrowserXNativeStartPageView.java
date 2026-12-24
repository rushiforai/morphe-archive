package dev.vortexnode.sbrowserx.extension;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.text.TextUtils;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.net.URI;
import java.util.Collections;
import java.util.Locale;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Full-native Android Start Page embedded directly inside Samsung Internet's QuickAccessPageView
 * (internet-native://newtab/). Eliminates local HTTP server latency, black Chromium flashes,
 * "Address null unavailable" errors, History pollution, and Back-button issues.
 */
public final class SBrowserXNativeStartPageView extends FrameLayout {
    private static final String TAG = "SBrowserXNativeSP";
    private static final String VIEW_TAG = "sbrowserx_native_start_page_overlay";

    private static final Handler sMainHandler = new Handler(Looper.getMainLooper());
    private static final ExecutorService sBgExecutor = Executors.newCachedThreadPool();
    private static final Set<SBrowserXNativeStartPageView> sAttachedViews =
            Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));

    private static volatile String sCachedWpBitmapKey;
    private static volatile Bitmap sCachedWpBitmap;
    private static final ConcurrentHashMap<String, Bitmap> sFaviconBitmapCache = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Integer> sFaviconOrigMaxDim = new ConcurrentHashMap<>();

    private final WeakReference<ViewGroup> mHostRef;
    private final ImageView mWallpaperView;
    private final View mDimView;
    private final LinearLayout mTopSearchBar;
    private final TextView mTopSearchHint;
    private final LinearLayout mWeatherCard;
    private final LinearLayout mWxHeaderRow;
    private final ImageView mWxIconView;
    private final TextView mWxTemp;
    private final LinearLayout mWxLeft;
    private final TextView mWxCity;
    private final TextView mWxDesc;
    private final TextView mWxSub;
    private final LinearLayout mWxForecastBox;
    private String mLastWeatherJson;
    private int mLastWeatherCode = 0;
    private boolean mLastWeatherIsDay = true;
    private final ScrollView mScrollView;
    private final LinearLayout mContentWrap;
    private final LinearLayout mWxRight;
    private final LinearLayout mGridContainer;

    // Drag-to-reorder state (One UI Home style: continuous single-gesture drag into & out of folders)
    private static final int DRAG_NONE = 0;
    private static final int DRAG_GRID = 1;
    private static final int DRAG_FOLDER = 2;
    private boolean mDragActive = false;
    private int mDragMode = DRAG_NONE;
    private int mDragCurrentIdx = -1;
    private int mDragDropFolderIdx = -1;
    private Runnable mFolderHoverOpenRunnable = null;
    private int mDragCols = 4;
    public static final String KEY_TILE_FILL_STYLE = "start_page_tile_fill_style";
    public static int getTileFillStyle(Context ctx) {
        if (ctx == null) return 1;
        try {
            int v = ctx.getSharedPreferences(SBrowserXPrefs.PREFS_NAME, Context.MODE_PRIVATE)
                    .getInt(KEY_TILE_FILL_STYLE, 1);
            return (v == 0) ? 0 : 1;
        } catch (Throwable ignored) {
            return 1;
        }
    }
    public static void setTileFillStyle(Context ctx, int style) {
        if (ctx == null) return;
        try {
            ctx.getSharedPreferences(SBrowserXPrefs.PREFS_NAME, Context.MODE_PRIVATE)
                    .edit().putInt(KEY_TILE_FILL_STYLE, style).apply();
        } catch (Throwable ignored) {}
    }
    private static final class HybridTileEntry {
        final boolean multiColor;
        final int dominantColor;
        final boolean lowContrast;
        final Bitmap blurredBg;
        HybridTileEntry(boolean multiColor, int dominantColor, boolean lowContrast, Bitmap blurredBg) {
            this.multiColor = multiColor;
            this.dominantColor = dominantColor;
            this.lowContrast = lowContrast;
            this.blurredBg = blurredBg;
        }
    }
    private static final android.util.LruCache<String, HybridTileEntry> sHybridTileCache =
            new android.util.LruCache<>(64);
    private boolean mDragTileFill = false;
    private boolean mDragHideLabels = false;
    private int mDragTileSize = 54;
    private int mDragGlassOpacity = 42;
    private ImageView mDragGhostView = null;
    private float mDragGhostOffsetX = 0f;
    private float mDragGhostOffsetY = 0f;
    private final java.util.List<View> mRenderedTiles = new java.util.ArrayList<>();
    private final java.util.List<Runnable> mPendingFaviconRetries = new java.util.ArrayList<>();

    // Inline One UI Folder Overlay (Layer 3, same Window as Start Page for unbroken touch stream)
    private FrameLayout mFolderOverlay = null;
    private LinearLayout mFolderCard = null;
    private int mOpenFolderIdx = -1;
    private int mDragFolderItemIdx = -1;
    private final java.util.List<View> mOpenFolderCells = new java.util.ArrayList<>();
    private Runnable mRebuildOpenFolderGrid = null;
    private final LinearLayout mTopActions;
    private final TextView mBtnAdd;
    private final TextView mBtnCfg;
    private String mLastFabPos = "";
    private String mLastVisualSig = "";

    private JSONArray mShortcuts = new JSONArray();
    private String mLastRenderedStateSig = "";
    private String mLastWpSig = "";

    public SBrowserXNativeStartPageView(Context context, ViewGroup host) {
        super(context);
        mHostRef = new WeakReference<>(host);
        setTag(VIEW_TAG);
        setBackgroundColor(Color.BLACK);
        setClickable(true);
        setFocusable(false);
        setFocusableInTouchMode(false);

        // Layer 0: Edge-to-edge wallpaper
        mWallpaperView = new ImageView(context);
        mWallpaperView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        mWallpaperView.setLayoutParams(new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        mWallpaperView.setVisibility(View.GONE);
        addView(mWallpaperView);

        // Layer 1: Dimming overlay
        mDimView = new View(context);
        mDimView.setBackgroundColor(Color.BLACK);
        mDimView.setAlpha(0f);
        mDimView.setLayoutParams(new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        addView(mDimView);

        // Layer 2: Scrollable content (weather + shortcuts)
        ScrollView scrollView = new ScrollView(context);
        mScrollView = scrollView;
        scrollView.setLayoutParams(new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        scrollView.setVerticalScrollBarEnabled(false);
        scrollView.setOverScrollMode(View.OVER_SCROLL_NEVER);
        scrollView.setFillViewport(true);

        int statusBarH = getStatusBarHeightPx(context);
        scrollView.setFillViewport(true);
        mContentWrap = new LinearLayout(context);
        LinearLayout contentWrap = mContentWrap;
        mContentWrap.setClickable(true);
        mContentWrap.setOnLongClickListener(v -> {
            v.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
            showAddMenuDialog(true);
            return true;
        });
        contentWrap.setOrientation(LinearLayout.VERTICAL);
        contentWrap.setGravity(Gravity.CENTER_HORIZONTAL);
        contentWrap.setLayoutParams(new FrameLayout.LayoutParams(
                LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        contentWrap.setPadding(dp(14), statusBarH + dp(24), dp(14), dp(128));
        scrollView.addView(contentWrap);
        addView(scrollView);

        // Weather glass pill card
        mWeatherCard = new LinearLayout(context);
        mWeatherCard.setOrientation(LinearLayout.HORIZONTAL);
        mWeatherCard.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable wxBg = new GradientDrawable();
        wxBg.setColor(0x8A12141C);
        wxBg.setCornerRadius(dp(24));
        wxBg.setStroke(dp(1), 0x24FFFFFF);
        mWeatherCard.setBackground(wxBg);
        mWeatherCard.setPadding(dp(20), dp(14), dp(20), dp(14));
        LinearLayout.LayoutParams wxLp = new LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT,
                LayoutParams.WRAP_CONTENT);
        wxLp.bottomMargin = dp(24);
        mWeatherCard.setLayoutParams(wxLp);
        mWeatherCard.setVisibility(View.GONE);
        mWeatherCard.setOnClickListener(v -> refreshWeatherManually());

        mWeatherCard.setOrientation(LinearLayout.VERTICAL);
        mWxHeaderRow = new LinearLayout(context);
        mWxHeaderRow.setOrientation(LinearLayout.HORIZONTAL);
        mWxHeaderRow.setGravity(Gravity.CENTER_VERTICAL);
        mWxHeaderRow.setLayoutParams(new LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        mWxLeft = new LinearLayout(context);
        LinearLayout wxLeft = mWxLeft;
        wxLeft.setOrientation(LinearLayout.HORIZONTAL);
        wxLeft.setGravity(Gravity.CENTER_VERTICAL);
        wxLeft.setLayoutParams(new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));

        mWxIconView = new ImageView(context);
        mWxIconView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(dp(30), dp(30));
        iconLp.rightMargin = dp(10);
        mWxIconView.setLayoutParams(iconLp);
        wxLeft.addView(mWxIconView);

        mWxTemp = new TextView(context);
        mWxTemp.setTextSize(TypedValue.COMPLEX_UNIT_SP, 28f);
        mWxTemp.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        mWxTemp.setTextColor(Color.WHITE);
        mWxTemp.setSingleLine(true);
        wxLeft.addView(mWxTemp);
        mWxHeaderRow.addView(wxLeft);

        mWxRight = new LinearLayout(context);
        LinearLayout wxRight = mWxRight;
        wxRight.setOrientation(LinearLayout.VERTICAL);
        wxRight.setGravity(Gravity.END);
        wxRight.setLayoutParams(new LinearLayout.LayoutParams(
                LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));

        mWxCity = new TextView(context);
        mWxCity.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        mWxCity.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        mWxCity.setTextColor(Color.WHITE);
        mWxCity.setGravity(Gravity.END);
        wxRight.addView(mWxCity);

        mWxDesc = new TextView(context);
        mWxDesc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        mWxDesc.setTextColor(0xE6FFFFFF);
        mWxDesc.setGravity(Gravity.END);
        mWxDesc.setPadding(0, dp(1), 0, 0);
        mWxDesc.setVisibility(View.GONE);
        wxRight.addView(mWxDesc);

        mWxSub = new TextView(context);
        mWxSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        mWxSub.setTextColor(0xB8FFFFFF);
        mWxSub.setGravity(Gravity.END);
        mWxSub.setPadding(0, dp(2), 0, 0);
        wxRight.addView(mWxSub);
        mWxHeaderRow.addView(wxRight);
        mWeatherCard.addView(mWxHeaderRow);

        mWxForecastBox = new LinearLayout(context);
        mWxForecastBox.setOrientation(LinearLayout.VERTICAL);
        mWxForecastBox.setLayoutParams(new LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        mWxForecastBox.setVisibility(View.GONE);
        mWeatherCard.addView(mWxForecastBox);

        contentWrap.addView(mWeatherCard);

        // Search bar pill between Weather & Shortcuts (shown ONLY in Standard top-bar layout, Issue #19)
        mTopSearchBar = new LinearLayout(context);
        mTopSearchBar.setOrientation(LinearLayout.HORIZONTAL);
        mTopSearchBar.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable sbBg = new GradientDrawable();
        sbBg.setColor(0x8A12141C);
        sbBg.setCornerRadius(dp(26));
        sbBg.setStroke(dp(1), 0x24FFFFFF);
        mTopSearchBar.setBackground(sbBg);
        mTopSearchBar.setPadding(dp(18), dp(13), dp(18), dp(13));
        LinearLayout.LayoutParams sbLp = new LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT,
                LayoutParams.WRAP_CONTENT);
        sbLp.bottomMargin = dp(20);
        mTopSearchBar.setLayoutParams(sbLp);
        mTopSearchBar.setVisibility(View.GONE);
        mTopSearchBar.setOnClickListener(v -> triggerNativeUrlEditMode(v));

        View sbIcon = new View(context);
        sbIcon.setBackground(createMonochromeSearchDrawable(0xD8FFFFFF));
        int iconSz = dp(18);
        mTopSearchBar.addView(sbIcon, new LinearLayout.LayoutParams(iconSz, iconSz));

        mTopSearchHint = new TextView(context);
        mTopSearchHint.setText(SBrowserXStrings.get(SBrowserXStrings.SP_SEARCH_HINT));
        mTopSearchHint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        mTopSearchHint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        mTopSearchHint.setTextColor(0xE6FFFFFF);
        mTopSearchHint.setGravity(Gravity.CENTER);
        mTopSearchHint.setSingleLine(true);
        mTopSearchBar.addView(mTopSearchHint, new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));

        // Right spacer matching icon width so "Search or URL" is visually dead-center
        View sbSpacer = new View(context);
        mTopSearchBar.addView(sbSpacer, new LinearLayout.LayoutParams(iconSz, iconSz));

        contentWrap.addView(mTopSearchBar);

        // Shortcuts grid container
        mGridContainer = new LinearLayout(context);
        mGridContainer.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams gridLp = new LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT,
                LayoutParams.WRAP_CONTENT);
        gridLp.topMargin = dp(8);
        mGridContainer.setLayoutParams(gridLp);
        contentWrap.addView(mGridContainer);

        // Layer 3: Configurable 4-corner floating action buttons (+ and settings)
        mTopActions = new LinearLayout(context);
        mTopActions.setOrientation(LinearLayout.HORIZONTAL);

        mBtnAdd = createFabButton(context, "+", 20f);
        mBtnAdd.setOnClickListener(v -> showAddMenuDialog(false));
        LinearLayout.LayoutParams addLp = new LinearLayout.LayoutParams(dp(38), dp(38));
        addLp.rightMargin = dp(8);
        mBtnAdd.setLayoutParams(addLp);
        mTopActions.addView(mBtnAdd);

        mBtnCfg = createFabButton(context, "\u2699", 18f);
        mBtnCfg.setOnClickListener(v -> openStartPageSettings());
        mBtnCfg.setLayoutParams(new LinearLayout.LayoutParams(dp(38), dp(38)));
        mTopActions.addView(mBtnCfg);

        applyFabPosition(context, SBrowserXPrefs.getStartPageFabPos(context));
        addView(mTopActions);

        sAttachedViews.add(this);
        refreshContent(true);
    }

    private int mLastAppliedConstraintW = -1;
    private int mLastOrientation = -1;

    private void applyContentWidthConstraint(int w) {
        if (w <= 0) return;
        int availW = w - dp(28);
        int targetW = (availW > dp(480)) ? dp(480) : LayoutParams.MATCH_PARENT;
        boolean changed = false;

        ViewGroup.LayoutParams wxLp = mWeatherCard.getLayoutParams();
        if (wxLp != null && !"compact".equals(SBrowserXPrefs.getStartPageWeatherStyle(getContext()))) {
            if (wxLp.width != targetW) {
                wxLp.width = targetW;
                mWeatherCard.setLayoutParams(wxLp);
                changed = true;
            }
        }
        ViewGroup.LayoutParams sbLp = mTopSearchBar != null ? mTopSearchBar.getLayoutParams() : null;
        if (sbLp != null && sbLp.width != targetW) {
            sbLp.width = targetW;
            mTopSearchBar.setLayoutParams(sbLp);
            changed = true;
        }
        ViewGroup.LayoutParams gridLp = mGridContainer.getLayoutParams();
        if (gridLp != null && gridLp.width != targetW) {
            gridLp.width = targetW;
            mGridContainer.setLayoutParams(gridLp);
            changed = true;
        }
        if (changed) {
            mContentWrap.requestLayout();
            mScrollView.requestLayout();
            mWeatherCard.requestLayout();
            invalidate();
        }
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w > 0 && (w != oldw || h != oldh)) {
            post(() -> {
                int curW = getWidth();
                if (curW <= 0) curW = w;
                int curOrient = getResources().getConfiguration().orientation;
                boolean orientChanged = (mLastOrientation != -1 && mLastOrientation != curOrient);
                mLastOrientation = curOrient;
                if (curW != mLastAppliedConstraintW || orientChanged) {
                    mLastAppliedConstraintW = curW;
                    Context ctx = getContext();
                    int topOffset = SBrowserXPrefs.getStartPageTopOffset(ctx);
                    int statusBarH = getStatusBarHeightPx(ctx);
                    mContentWrap.setPadding(dp(14), statusBarH + dp(topOffset), dp(14), dp(128));
                    applyContentWidthConstraint(curW);
                    if (orientChanged) {
                        mScrollView.scrollTo(0, 0);
                        mContentWrap.requestLayout();
                    }
                }
            });
        }
    }

    @Override
    protected void onConfigurationChanged(android.content.res.Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (newConfig == null) return;
        final int newOrient = newConfig.orientation;
        post(() -> {
            mLastOrientation = newOrient;
            int curW = getWidth() > 0 ? getWidth() : getScreenWidthPx(getContext());
            mLastAppliedConstraintW = curW;
            Context ctx = getContext();
            int topOffset = SBrowserXPrefs.getStartPageTopOffset(ctx);
            int statusBarH = getStatusBarHeightPx(ctx);
            mContentWrap.setPadding(dp(14), statusBarH + dp(topOffset), dp(14), dp(128));
            applyContentWidthConstraint(curW);
            mScrollView.scrollTo(0, 0);
            mContentWrap.requestLayout();
        });
    }

    /**
     * Entry point hooked from QuickAccessPageView (initializeIfNeeded, onAttachedToWindow, reload).
     * Toggles seamlessly between SBrowserX Native Start Page and stock Samsung Quick Access.
     */
    /**
     * Deferred entry point for QuickAccessPageView.onAttachedToWindow() so we never mutate
     * ViewGroup children (addView/bringToFront) synchronously during dispatchAttachedToWindow().
     */
    public static void syncOnQuickAccessViewDeferred(final ViewGroup qaView) {
        if (qaView == null) return;
        qaView.post(() -> {
            if (qaView.isAttachedToWindow()) {
                syncOnQuickAccessView(qaView);
            }
        });
    }

    /**
     * Removes the native Start Page overlay cleanly when QuickAccessPageView.destroy() runs
     * so no orphan black clickable view remains attached.
     */
    public static void cleanupOnDestroy(ViewGroup qaView) {
        if (qaView == null) return;
        try {
            View existing = qaView.findViewWithTag(VIEW_TAG);
            if (existing != null) {
                qaView.removeView(existing);
                Log.i(TAG, "cleanupOnDestroy removed overlay from qaView=" + Integer.toHexString(System.identityHashCode(qaView)));
            }
        } catch (Throwable t) {
            Log.w(TAG, "cleanupOnDestroy failed", t);
        }
    }

    public static void syncOnQuickAccessView(ViewGroup qaView) {
        if (qaView == null) return;
        try {
            Context ctx = qaView.getContext();
            if (ctx == null) return;
            View existing = qaView.findViewWithTag(VIEW_TAG);

            if (!SBrowserXPrefs.isStartPageEnabled(ctx)) {
                if (existing != null) {
                    qaView.removeView(existing);
                }
                qaView.setBackground(null);
                for (int i = 0; i < qaView.getChildCount(); i++) {
                    View child = qaView.getChildAt(i);
                    if (child != null) {
                        if (child.getAlpha() != 1f) child.setAlpha(1f);
                        if (child.getImportantForAccessibility() != View.IMPORTANT_FOR_ACCESSIBILITY_AUTO) {
                            child.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_AUTO);
                        }
                        if (child instanceof ViewGroup) {
                            ViewGroup vg = (ViewGroup) child;
                            if (vg.getDescendantFocusability() != ViewGroup.FOCUS_AFTER_DESCENDANTS) {
                                vg.setDescendantFocusability(ViewGroup.FOCUS_AFTER_DESCENDANTS);
                            }
                        }
                    }
                }
                return;
            }


            // Keep stock QuickAccessMainLayout VISIBLE (alpha=0f, never INVISIBLE/GONE) so Samsung's
            // isShown()/onVisibilityChanged/MultiTab transitions never stall or lock Bottombar/Toolbar,
            // while blocking keyboard/accessibility focus from ever leaking into the hidden stock layer.
            qaView.setBackgroundColor(Color.BLACK);
            for (int i = 0; i < qaView.getChildCount(); i++) {
                View child = qaView.getChildAt(i);
                if (child != null && child != existing) {
                    if (child.getAlpha() != 0f) {
                        child.setAlpha(0f);
                    }
                    if (child.getImportantForAccessibility() != View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS) {
                        child.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
                    }
                    if (child instanceof ViewGroup) {
                        ViewGroup vg = (ViewGroup) child;
                        if (vg.getDescendantFocusability() != ViewGroup.FOCUS_BLOCK_DESCENDANTS) {
                            vg.setDescendantFocusability(ViewGroup.FOCUS_BLOCK_DESCENDANTS);
                        }
                    }
                }
            }
            SBrowserXNativeStartPageView overlay;
            if (existing instanceof SBrowserXNativeStartPageView) {
                overlay = (SBrowserXNativeStartPageView) existing;
                if (overlay.getVisibility() != View.VISIBLE) {
                    overlay.setVisibility(View.VISIBLE);
                }
                if (qaView.getChildAt(qaView.getChildCount() - 1) != overlay) {
                    overlay.bringToFront();
                }
                overlay.refreshContent(false);
            } else {
                overlay = new SBrowserXNativeStartPageView(ctx, qaView);
                qaView.addView(overlay, new FrameLayout.LayoutParams(
                        LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
                Log.i(TAG, "syncOnQuickAccessView attached overlay to qaView=" + Integer.toHexString(System.identityHashCode(qaView)));
            }
        } catch (Throwable t) {
            Log.w(TAG, "syncOnQuickAccessView failed", t);
        }
    }

    public static void refreshAllAttachedViews() {
        sMainHandler.post(() -> {
            java.util.ArrayList<SBrowserXNativeStartPageView> snapshot;
            synchronized (sAttachedViews) {
                snapshot = new java.util.ArrayList<>(sAttachedViews);
            }
            for (SBrowserXNativeStartPageView view : snapshot) {
                if (view == null || !view.isAttachedToWindow()) continue;
                try {
                    ViewGroup host = view.mHostRef != null ? view.mHostRef.get() : null;
                    if (host != null && !SBrowserXPrefs.isStartPageEnabled(view.getContext())) {
                        syncOnQuickAccessView(host);
                    } else {
                        view.refreshContent(true);
                    }
                } catch (Throwable ignored) {}
            }
        });
    }

    public static void invalidateFaviconHost(String host) {
        if (host != null && !host.isEmpty()) {
            String key = host.trim().toLowerCase(Locale.US);
            sFaviconBitmapCache.remove(key);
            sFaviconOrigMaxDim.remove(key);
        }
    }

    public static void invalidateWallpaperBitmapCache() {
        sCachedWpBitmapKey = null;
        sCachedWpBitmap = null;
    }

    public static void prewarmWallpaper(Context ctx) {
        if (ctx == null) return;
        final Context appCtx = ctx.getApplicationContext();
        sBgExecutor.execute(() -> {
            try {

                String mode = SBrowserXPrefs.getStartPageWallpaperMode(appCtx);
                if (SBrowserXStartPageServer.WALLPAPER_AMOLED.equals(mode)) return;
                decodeCachedWallpaper(appCtx);
            } catch (Throwable ignored) {}
        });
    }

    private static Bitmap decodeCachedWallpaper(Context ctx) {
        if (ctx == null) return null;
        String mode = SBrowserXPrefs.getStartPageWallpaperMode(ctx);
        int ver = SBrowserXPrefs.getStartPageWallpaperVersion(ctx);
        String extra = "";
        if (SBrowserXStartPageServer.WALLPAPER_SAMSUNG.equals(mode)) {
            java.io.File sf = SBrowserXStartPageServer.getSamsungWallpaperFile(ctx);
            if (sf != null && sf.exists()) extra = ":" + sf.lastModified() + ":" + sf.length();
        }
        String key = mode + ":" + ver + extra;
        Bitmap cached = sCachedWpBitmap;
        if (cached != null && !cached.isRecycled() && key.equals(sCachedWpBitmapKey)) {
            return cached;
        }
        byte[] bytes = SBrowserXStartPageServer.loadWallpaperBytesPublic(ctx);
        if (bytes == null || bytes.length == 0) return null;
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(bytes, 0, bytes.length, bounds);
        int sample = 1;
        int maxDim = 2560;
        try {
            android.util.DisplayMetrics dm = ctx.getResources().getDisplayMetrics();
            int screenLong = Math.max(dm.widthPixels, dm.heightPixels);
            if (screenLong > 0) maxDim = Math.max(1440, Math.min(3200, screenLong));
        } catch (Throwable ignored) {}
        while (bounds.outWidth / sample > maxDim || bounds.outHeight / sample > maxDim) {
            sample *= 2;
        }
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inSampleSize = sample;
        opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
        Bitmap bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.length, opts);
        if (bmp != null) {
            sCachedWpBitmapKey = key;
            sCachedWpBitmap = bmp;
        }
        return bmp;
    }

    @Override
    public void onWindowFocusChanged(boolean hasWindowFocus) {
        super.onWindowFocusChanged(hasWindowFocus);
        if (hasWindowFocus && getVisibility() == View.VISIBLE && isAttachedToWindow()) {
            syncSystemBarsForVisibleStartPage();
        }
    }

    @Override
    protected void onVisibilityChanged(View changedView, int visibility) {
        super.onVisibilityChanged(changedView, visibility);
        if (visibility == View.VISIBLE && isAttachedToWindow()) {
            post(this::syncSystemBarsForVisibleStartPage);
            post(this::retryMissingFavicons);
        }
    }

    private void retryMissingFavicons() {
        if (mPendingFaviconRetries.isEmpty()) return;
        for (Runnable r : new java.util.ArrayList<>(mPendingFaviconRetries)) {
            try { r.run(); } catch (Throwable ignored) {}
        }
    }

    private void syncSystemBarsForVisibleStartPage() {
        Context ctx = getContext();
        if (ctx != null && SBrowserXPrefs.isStartPageEnabled(ctx)) {
            String mode = SBrowserXPrefs.getStartPageWallpaperMode(ctx);
            int dim = SBrowserXPrefs.getStartPageWallpaperDim(ctx);
            boolean isAmoled = SBrowserXStartPageServer.WALLPAPER_AMOLED.equals(mode);
            SBrowserXHooks.syncStartPageStatusBarIconsFromBitmap(isAmoled ? null : sCachedWpBitmap, dim, isAmoled);
            SBrowserXHooks.ensureCompactStartPageNavBar();
        }
    }

    public void refreshContent(boolean force) {
        Context ctx = getContext();
        if (ctx == null) return;

        // 1. Wallpaper & dim
        String mode = SBrowserXPrefs.getStartPageWallpaperMode(ctx);
        int ver = SBrowserXPrefs.getStartPageWallpaperVersion(ctx);
        int dim = SBrowserXPrefs.getStartPageWallpaperDim(ctx);
        String wpExtra = "";
        if (SBrowserXStartPageServer.WALLPAPER_SAMSUNG.equals(mode)) {
            java.io.File sf = SBrowserXStartPageServer.getSamsungWallpaperFile(ctx);
            if (sf != null && sf.exists()) wpExtra = ":" + sf.lastModified() + ":" + sf.length();
        }
        String wpSig = mode + ":" + ver + ":" + dim + wpExtra;
        if (force || !wpSig.equals(mLastWpSig)) {
            mLastWpSig = wpSig;
            if (SBrowserXStartPageServer.WALLPAPER_AMOLED.equals(mode)) {
                mWallpaperView.setImageDrawable(null);
                mWallpaperView.setVisibility(View.GONE);
                mDimView.setAlpha(0f);
                SBrowserXHooks.syncStartPageStatusBarIconsFromBitmap(null, 0, true);
            } else {
                float alpha = Math.max(0, Math.min(80, dim)) / 100f;
                mDimView.setAlpha(alpha);
                String key = mode + ":" + ver + wpExtra;
                Bitmap ramBmp = sCachedWpBitmap;
                if (ramBmp != null && !ramBmp.isRecycled() && key.equals(sCachedWpBitmapKey)) {
                    mWallpaperView.setImageBitmap(ramBmp);
                    mWallpaperView.setVisibility(View.VISIBLE);
                    SBrowserXHooks.syncStartPageStatusBarIconsFromBitmap(ramBmp, dim, false);
                    mWallpaperView.post(SBrowserXHooks::requestNativePageBlurUpdate);
                    mWallpaperView.postDelayed(SBrowserXHooks::requestNativePageBlurUpdate, 120L);
                } else {
                    final Context appCtx = ctx.getApplicationContext();
                    sBgExecutor.execute(() -> {
                        Bitmap decoded = decodeCachedWallpaper(appCtx);
                        sMainHandler.post(() -> {
                            if (decoded != null && !decoded.isRecycled()) {
                                mWallpaperView.setImageBitmap(decoded);
                                mWallpaperView.setVisibility(View.VISIBLE);
                                SBrowserXHooks.syncStartPageStatusBarIconsFromBitmap(decoded, dim, false);
                                mWallpaperView.post(SBrowserXHooks::requestNativePageBlurUpdate);
                                mWallpaperView.postDelayed(SBrowserXHooks::requestNativePageBlurUpdate, 120L);
                            } else {
                                mWallpaperView.setVisibility(View.GONE);
                                mDimView.setAlpha(0f);
                            }
                        });
                    });
                }
            }
        }

        // 2. Shortcuts grid & visual customization
        String rawShortcuts = SBrowserXPrefs.getStartPageShortcutsJson(ctx);
        int cols = SBrowserXPrefs.getStartPageGridColumns(ctx) == 5 ? 5 : 4;
        boolean tileFill = SBrowserXPrefs.isStartPageTileFillEnabled(ctx);
        boolean hideLabels = SBrowserXPrefs.isStartPageHideLabels(ctx);
        int tileSize = SBrowserXPrefs.getStartPageTileSize(ctx);
        int topOffset = SBrowserXPrefs.getStartPageTopOffset(ctx);
        int glassOpacity = SBrowserXPrefs.getStartPageGlassOpacity(ctx);
        String wxStyle = SBrowserXPrefs.getStartPageWeatherStyle(ctx);
        String wxForecast = SBrowserXPrefs.getStartPageWeatherForecast(ctx);
        boolean wxDynBg = SBrowserXPrefs.isStartPageWeatherDynamicBg(ctx);
        boolean hideFabs = SBrowserXPrefs.isStartPageHideFabs(ctx);

        boolean stdTopBar = isStandardTopBarLayout(ctx);
        String visualSig = topOffset + "|" + glassOpacity + "|" + wxStyle + "|" + wxForecast + "|" + wxDynBg + "|" + hideFabs + "|" + stdTopBar;
        if (force || !visualSig.equals(mLastVisualSig)) {
            mLastVisualSig = visualSig;
            applyVisualStyle(ctx, topOffset, glassOpacity, wxStyle, hideFabs);
        }

        String stateSig = rawShortcuts + "|" + cols + "|" + tileFill + "|" + hideLabels + "|" + tileSize + "|" + glassOpacity + "|" + getTileFillStyle(ctx) + "|" + isNightUi(ctx);
        if (force || !stateSig.equals(mLastRenderedStateSig)) {
            mLastRenderedStateSig = stateSig;
            try {
                mShortcuts = new JSONArray(rawShortcuts);
            } catch (Throwable ignored) {
                mShortcuts = new JSONArray();
            }
            renderShortcutsGrid(cols, tileFill, hideLabels, tileSize, glassOpacity);
        }

        // 2b. FAB corner position
        String fabPos = SBrowserXPrefs.getStartPageFabPos(ctx);
        if (force || !fabPos.equals(mLastFabPos)) {
            applyFabPosition(ctx, fabPos);
        }

        // 3. Weather widget
        boolean wxOn = SBrowserXPrefs.isStartPageWeatherEnabled(ctx);
        if (!wxOn) {
            mWeatherCard.setVisibility(View.GONE);
        } else {
            String cachedWx = SBrowserXStartPageServer.getCachedWeatherJson(ctx);
            if (cachedWx != null) {
                applyWeatherJson(cachedWx);
            }
            if (!SBrowserXStartPageServer.isWeatherCacheFreshPublic(ctx)) {
                final Context appCtx = ctx.getApplicationContext();
                sBgExecutor.execute(() -> {
                    String fresh = SBrowserXStartPageServer.fetchWeatherJsonPublic(appCtx);
                    sMainHandler.post(() -> applyWeatherJson(fresh));
                });
            }
        }
    }

    private static void applyRoundedFaviconOutline(ImageView iv, final float cornerFraction) {
        iv.setOutlineProvider(new android.view.ViewOutlineProvider() {
            @Override
            public void getOutline(View view, android.graphics.Outline outline) {
                int w = view.getWidth();
                int h = view.getHeight();
                if (w > 0 && h > 0) {
                    outline.setRoundRect(0, 0, w, h, Math.min(w, h) * cornerFraction);
                }
            }
        });
        iv.setClipToOutline(true);
    }


    private static final int FAV_FLAG_TRANSPARENT = 1;
    private static final int FAV_FLAG_LIGHT_ONLY = 2;

    private static int inspectFaviconFlags(Bitmap bmp) {
        if (bmp == null || bmp.isRecycled()) return 0;
        int w = bmp.getWidth();
        int h = bmp.getHeight();
        if (w <= 0 || h <= 0) return 0;
        int flags = 0;
        try {
            int insetX = Math.min(2, Math.max(0, w / 20));
            int insetY = Math.min(2, Math.max(0, h / 20));
            int[][] probes = {
                    {insetX, insetY},
                    {w - 1 - insetX, insetY},
                    {insetX, h - 1 - insetY},
                    {w - 1 - insetX, h - 1 - insetY},
                    {w / 2, insetY},
                    {w / 2, h - 1 - insetY},
                    {insetX, h / 2},
                    {w - 1 - insetX, h / 2}
            };
            for (int[] p : probes) {
                int a = (bmp.getPixel(p[0], p[1]) >>> 24) & 0xFF;
                if (a < 215) {
                    flags |= FAV_FLAG_TRANSPARENT;
                    break;
                }
            }
            if ((flags & FAV_FLAG_TRANSPARENT) != 0) {
                long lumSum = 0;
                int visibleCount = 0;
                int darkCount = 0;
                int steps = 8;
                for (int gy = 0; gy < steps; gy++) {
                    int y = Math.min(h - 1, (gy * h) / steps + h / (steps * 2));
                    for (int gx = 0; gx < steps; gx++) {
                        int x = Math.min(w - 1, (gx * w) / steps + w / (steps * 2));
                        int px = bmp.getPixel(x, y);
                        int a = (px >>> 24) & 0xFF;
                        if (a >= 128) {
                            int r = (px >>> 16) & 0xFF;
                            int g = (px >>> 8) & 0xFF;
                            int b = px & 0xFF;
                            int lum = (r * 299 + g * 587 + b * 114) / 1000;
                            lumSum += lum;
                            visibleCount++;
                            if (lum < 170) darkCount++;
                        }
                    }
                }
                if (visibleCount > 0 && (lumSum / visibleCount) > 222 && (darkCount * 10) < visibleCount) {
                    flags |= FAV_FLAG_LIGHT_ONLY;
                }
            }
        } catch (Throwable ignored) {}
        return flags;
    }

    private static boolean isMultiColorIcon(Bitmap bmp) {
        if (bmp == null || bmp.isRecycled()) return false;
        try {
            Bitmap s = Bitmap.createScaledBitmap(bmp, 24, 24, true);
            int sw = s.getWidth(), sh = s.getHeight();
            int[] buckets = new int[6];
            int satTotal = 0;
            float[] hsv = new float[3];
            for (int y = 0; y < sh; y++) {
                for (int x = 0; x < sw; x++) {
                    int px = s.getPixel(x, y);
                    if (Color.alpha(px) < 180) continue;
                    Color.colorToHSV(px, hsv);
                    if (hsv[1] >= 0.42f && hsv[2] >= 0.28f) {
                        int b = Math.min(5, Math.max(0, (int) (hsv[0] / 60f)));
                        buckets[b]++;
                        satTotal++;
                    }
                }
            }
            if (s != bmp) s.recycle();
            if (satTotal < 16) return false;
            int distinct = 0;
            int minBucket = Math.max(4, Math.round(satTotal * 0.10f));
            for (int c : buckets) {
                if (c >= minBucket) distinct++;
            }
            return distinct >= 3;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static int extractSmartTileColor(Bitmap bmp) {
        if (bmp == null || bmp.isRecycled()) return 0;
        int w = bmp.getWidth();
        int h = bmp.getHeight();
        if (w <= 0 || h <= 0) return 0;
        try {
            // Downsample for fast pixel analysis
            Bitmap s = Bitmap.createScaledBitmap(bmp, 24, 24, true);
            int sw = s.getWidth();
            int sh = s.getHeight();
            long rSum = 0, gSum = 0, bSum = 0, cnt = 0;
            // First try vibrant/opaque pixels across the icon
            long vrSum = 0, vgSum = 0, vbSum = 0, vcnt = 0;
            for (int y = 0; y < sh; y++) {
                for (int x = 0; x < sw; x++) {
                    int px = s.getPixel(x, y);
                    int a = Color.alpha(px);
                    if (a < 180) continue;
                    int r = Color.red(px);
                    int g = Color.green(px);
                    int b = Color.blue(px);
                    rSum += r; gSum += g; bSum += b; cnt++;
                    int maxC = Math.max(r, Math.max(g, b));
                    int minC = Math.min(r, Math.min(g, b));
                    if (maxC - minC >= 36) {
                        vrSum += r; vgSum += g; vbSum += b; vcnt++;
                    }
                }
            }
            if (s != bmp) s.recycle();
            if (vcnt >= 8) {
                return Color.rgb((int) (vrSum / vcnt), (int) (vgSum / vcnt), (int) (vbSum / vcnt));
            }
            if (cnt >= 16) {
                int r = (int) (rSum / cnt);
                int g = (int) (gSum / cnt);
                int b = (int) (bSum / cnt);
                // If nearly pure white/gray neutral, let theme surface handle it cleanly
                int lum = (int) (0.299f * r + 0.587f * g + 0.114f * b);
                if (lum > 225) return 0;
                return Color.rgb(r, g, b);
            }
        } catch (Throwable ignored) {}
        return 0;
    }

    private static int dimIfTooBright(int color) {
        int r = Color.red(color);
        int g = Color.green(color);
        int b = Color.blue(color);
        float lum = (0.299f * r + 0.587f * g + 0.114f * b) / 255f;
        if (lum > 0.72f) {
            return adjustRgbBrightness(color, 0.52f);
        }
        if (lum > 0.55f) {
            return adjustRgbBrightness(color, 0.72f);
        }
        return color;
    }

    private static int adjustRgbBrightness(int color, float factor) {
        int r = Math.max(0, Math.min(255, Math.round(Color.red(color) * factor)));
        int g = Math.max(0, Math.min(255, Math.round(Color.green(color) * factor)));
        int b = Math.max(0, Math.min(255, Math.round(Color.blue(color) * factor)));
        return Color.rgb(r, g, b);
    }

    private static boolean hasLowContrastAgainst(Bitmap bmp, int bgColor) {
        if (bmp == null || bmp.isRecycled()) return false;
        try {
            Bitmap s = Bitmap.createScaledBitmap(bmp, 20, 20, true);
            int sw = s.getWidth(), sh = s.getHeight();
            int bgR = Color.red(bgColor), bgG = Color.green(bgColor), bgB = Color.blue(bgColor);
            int total = 0, close = 0;
            for (int y = 0; y < sh; y++) {
                for (int x = 0; x < sw; x++) {
                    int px = s.getPixel(x, y);
                    if (Color.alpha(px) < 160) continue;
                    total++;
                    int dr = Color.red(px) - bgR;
                    int dg = Color.green(px) - bgG;
                    int db = Color.blue(px) - bgB;
                    if (dr * dr + dg * dg + db * db < 68 * 68) {
                        close++;
                    }
                }
            }
            if (s != bmp) s.recycle();
            return total >= 8 && ((float) close / total) > 0.60f;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private LayerDrawable buildAmbientBlurSquircleBg(Context ctx, Bitmap bmp, int boxSize, boolean night) {
        int radius = Math.round(boxSize * 0.31f);
        int fallbackTop = night ? 0xFF282E3A : 0xFFF4F5F8;
        int fallbackBot = night ? 0xFF191D26 : 0xFFE8ECF2;
        if (bmp == null || bmp.isRecycled()) {
            return buildElevatedSquircleBg(boxSize, fallbackTop, fallbackBot,
                    night ? Color.argb(46, 0xFF, 0xFF, 0xFF) : Color.argb(26, 0x00, 0x00, 0x00));
        }
        try {
            // Render icon onto tiny square canvas filled with theme surface, then 2-pass box blur
            int sz = 24;
            Bitmap small = Bitmap.createBitmap(sz, sz, Bitmap.Config.ARGB_8888);
            android.graphics.Canvas c = new android.graphics.Canvas(small);
            c.drawColor(night ? 0xFF1D212B : 0xFFECEFF4);
            android.graphics.Rect dst = new android.graphics.Rect(-2, -2, sz + 2, sz + 2);
            android.graphics.Paint p = new android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG);
            c.drawBitmap(bmp, null, dst, p);

            int[] pix = new int[sz * sz];
            int[] tmp = new int[sz * sz];
            small.getPixels(pix, 0, sz, 0, 0, sz, sz);
            int rad = 3;
            for (int pass = 0; pass < 2; pass++) {
                // Horizontal pass
                for (int y = 0; y < sz; y++) {
                    for (int x = 0; x < sz; x++) {
                        int rs = 0, gs = 0, bs = 0, cnt = 0;
                        for (int k = -rad; k <= rad; k++) {
                            int xx = Math.max(0, Math.min(sz - 1, x + k));
                            int col = pix[y * sz + xx];
                            rs += Color.red(col); gs += Color.green(col); bs += Color.blue(col); cnt++;
                        }
                        tmp[y * sz + x] = Color.rgb(rs / cnt, gs / cnt, bs / cnt);
                    }
                }
                // Vertical pass
                for (int y = 0; y < sz; y++) {
                    for (int x = 0; x < sz; x++) {
                        int rs = 0, gs = 0, bs = 0, cnt = 0;
                        for (int k = -rad; k <= rad; k++) {
                            int yy = Math.max(0, Math.min(sz - 1, y + k));
                            int col = tmp[yy * sz + x];
                            rs += Color.red(col); gs += Color.green(col); bs += Color.blue(col); cnt++;
                        }
                        pix[y * sz + x] = Color.rgb(rs / cnt, gs / cnt, bs / cnt);
                    }
                }
            }
            small.setPixels(pix, 0, sz, 0, 0, sz, sz);
            Bitmap blurred = Bitmap.createScaledBitmap(small, Math.max(48, boxSize), Math.max(48, boxSize), true);
            if (blurred != small) small.recycle();

            // Clip blurred bitmap to squircle corners directly AND restore Classic convex sheen + rim
            int outSz = Math.max(48, boxSize);
            Bitmap rounded = Bitmap.createBitmap(outSz, outSz, Bitmap.Config.ARGB_8888);
            android.graphics.Canvas rc = new android.graphics.Canvas(rounded);
            android.graphics.Paint rp = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG | android.graphics.Paint.FILTER_BITMAP_FLAG);
            android.graphics.RectF rect = new android.graphics.RectF(0, 0, outSz, outSz);
            rc.drawRoundRect(rect, radius, radius, rp);
            rp.setXfermode(new android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.SRC_IN));
            rc.drawBitmap(blurred, null, new android.graphics.Rect(0, 0, outSz, outSz), rp);
            if (blurred != rounded) blurred.recycle();

            GradientDrawable outlineBase = new GradientDrawable();
            outlineBase.setColor(night ? 0xFF1A1E26 : 0xFFECEFF4);
            outlineBase.setCornerRadius(radius);

            android.graphics.drawable.BitmapDrawable bd = new android.graphics.drawable.BitmapDrawable(ctx.getResources(), rounded);
            bd.setFilterBitmap(true);

            GradientDrawable scrim = new GradientDrawable();
            scrim.setColor(night ? Color.argb(88, 0x10, 0x12, 0x18) : Color.argb(0, 0xFF, 0xFF, 0xFF));
            scrim.setCornerRadius(radius);

            GradientDrawable sheen = new GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM,
                    new int[]{Color.argb(32, 0xFF, 0xFF, 0xFF), Color.argb(0, 0xFF, 0xFF, 0xFF), Color.argb(20, 0x00, 0x00, 0x00)});
            sheen.setCornerRadius(radius);

            GradientDrawable rim = new GradientDrawable();
            rim.setColor(Color.TRANSPARENT);
            rim.setCornerRadius(radius);
            rim.setStroke(Math.max(1, dp(1)), night ? Color.argb(46, 0xFF, 0xFF, 0xFF) : Color.argb(30, 0x00, 0x00, 0x00));

            return new LayerDrawable(new android.graphics.drawable.Drawable[]{outlineBase, bd, scrim, sheen, rim});
        } catch (Throwable ignored) {
            return buildElevatedSquircleBg(boxSize, fallbackTop, fallbackBot,
                    night ? Color.argb(46, 0xFF, 0xFF, 0xFF) : Color.argb(26, 0x00, 0x00, 0x00));
        }
    }

    private LayerDrawable buildElevatedSquircleBg(int boxSize, int topColor, int botColor, int strokeColor) {
        int radius = Math.round(boxSize * 0.31f);
        GradientDrawable base = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{topColor, botColor});
        base.setCornerRadius(radius);

        GradientDrawable sheen = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{Color.argb(30, 0xFF, 0xFF, 0xFF), Color.argb(0, 0xFF, 0xFF, 0xFF), Color.argb(18, 0x00, 0x00, 0x00)});
        sheen.setCornerRadius(radius);

        GradientDrawable rim = new GradientDrawable();
        rim.setColor(Color.TRANSPARENT);
        rim.setCornerRadius(radius);
        if (Color.alpha(strokeColor) > 0) {
            rim.setStroke(Math.max(1, dp(1)), strokeColor);
        }

        return new LayerDrawable(new android.graphics.drawable.Drawable[]{base, sheen, rim});
    }

    private LayerDrawable buildConvexForeground(int boxSize) {
        int radius = Math.round(boxSize * 0.31f);
        GradientDrawable gloss = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{Color.argb(26, 0xFF, 0xFF, 0xFF), Color.argb(0, 0xFF, 0xFF, 0xFF), Color.argb(16, 0x00, 0x00, 0x00)});
        gloss.setCornerRadius(radius);

        GradientDrawable edge = new GradientDrawable();
        edge.setColor(Color.TRANSPARENT);
        edge.setCornerRadius(radius);
        edge.setStroke(Math.max(1, dp(1)), Color.argb(28, 0xFF, 0xFF, 0xFF));

        return new LayerDrawable(new android.graphics.drawable.Drawable[]{gloss, edge});
    }

    private static int clampRgbChannel(int v) {
        return v < 0 ? 0 : (Math.min(v, 255));
    }

    private static int scaleRgbBrightness(int color, float factor) {
        return Color.rgb(
                clampRgbChannel(Math.round(Color.red(color) * factor)),
                clampRgbChannel(Math.round(Color.green(color) * factor)),
                clampRgbChannel(Math.round(Color.blue(color) * factor)));
    }

    private static int clampBrightForDark(int color) {
        float lum = (0.299f * Color.red(color) + 0.587f * Color.green(color) + 0.114f * Color.blue(color)) / 255f;
        if (lum > 0.72f) return scaleRgbBrightness(color, 0.52f);
        if (lum > 0.55f) return scaleRgbBrightness(color, 0.72f);
        return color;
    }

    private static Bitmap buildRoundedAmbientBlur(Bitmap src, int boxSize, boolean night) {
        int outSz = Math.max(48, boxSize);
        int radius = Math.round(outSz * 0.31f);
        int sz = 24;
        Bitmap small = Bitmap.createBitmap(sz, sz, Bitmap.Config.ARGB_8888);
        android.graphics.Canvas c = new android.graphics.Canvas(small);
        c.drawColor(night ? 0xFF1A1E28 : 0xFFEFF2F7);
        android.graphics.Paint p = new android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG);
        c.drawBitmap(src, null, new android.graphics.Rect(-2, -2, sz + 2, sz + 2), p);

        int[] pix = new int[sz * sz];
        int[] tmp = new int[sz * sz];
        small.getPixels(pix, 0, sz, 0, 0, sz, sz);
        int rad = 3;
        for (int pass = 0; pass < 2; pass++) {
            for (int y = 0; y < sz; y++) {
                int row = y * sz;
                for (int x = 0; x < sz; x++) {
                    int rs = 0, gs = 0, bs = 0, cnt = 0;
                    for (int k = -rad; k <= rad; k++) {
                        int xx = x + k;
                        if (xx < 0) xx = 0;
                        else if (xx >= sz) xx = sz - 1;
                        int col = pix[row + xx];
                        rs += (col >>> 16) & 0xFF;
                        gs += (col >>> 8) & 0xFF;
                        bs += col & 0xFF;
                        cnt++;
                    }
                    tmp[row + x] = Color.rgb(rs / cnt, gs / cnt, bs / cnt);
                }
            }
            for (int y = 0; y < sz; y++) {
                for (int x = 0; x < sz; x++) {
                    int rs = 0, gs = 0, bs = 0, cnt = 0;
                    for (int k = -rad; k <= rad; k++) {
                        int yy = y + k;
                        if (yy < 0) yy = 0;
                        else if (yy >= sz) yy = sz - 1;
                        int col = tmp[yy * sz + x];
                        rs += (col >>> 16) & 0xFF;
                        gs += (col >>> 8) & 0xFF;
                        bs += col & 0xFF;
                        cnt++;
                    }
                    pix[y * sz + x] = Color.rgb(rs / cnt, gs / cnt, bs / cnt);
                }
            }
        }
        small.setPixels(pix, 0, sz, 0, 0, sz, sz);

        Bitmap blurred = Bitmap.createScaledBitmap(small, outSz, outSz, true);
        if (blurred != small) small.recycle();

        Bitmap rounded = Bitmap.createBitmap(outSz, outSz, Bitmap.Config.ARGB_8888);
        android.graphics.Canvas rc = new android.graphics.Canvas(rounded);
        android.graphics.Paint rp = new android.graphics.Paint(
                android.graphics.Paint.ANTI_ALIAS_FLAG | android.graphics.Paint.FILTER_BITMAP_FLAG);
        rc.drawRoundRect(new android.graphics.RectF(0, 0, outSz, outSz), radius, radius, rp);
        rp.setXfermode(new android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.SRC_IN));
        rc.drawBitmap(blurred, null, new android.graphics.Rect(0, 0, outSz, outSz), rp);
        if (blurred != rounded) blurred.recycle();
        return rounded;
    }

    private static HybridTileEntry getOrBuildHybridTileEntry(Bitmap bmp, int boxSize, boolean night) {
        if (bmp == null || bmp.isRecycled()) return null;
        String key = bmp.getGenerationId() + ":" + bmp.getWidth() + "x" + bmp.getHeight() + ":" + boxSize + ":" + (night ? 1 : 0);
        HybridTileEntry cached = sHybridTileCache.get(key);
        if (cached != null) return cached;

        try {
            // Single 24x24 downsample + single bulk getPixels() pass
            final int sz = 24;
            Bitmap s = Bitmap.createScaledBitmap(bmp, sz, sz, true);
            int[] pxArr = new int[sz * sz];
            s.getPixels(pxArr, 0, sz, 0, 0, sz, sz);
            if (s != bmp) s.recycle();

            int[] hueBuckets = new int[6];
            int satTotal = 0;
            float[] hsv = new float[3];
            long rSum = 0, gSum = 0, bSum = 0, opaqueCnt = 0;
            long vrSum = 0, vgSum = 0, vbSum = 0, vibrantCnt = 0;

            for (int px : pxArr) {
                int a = (px >>> 24) & 0xFF;
                if (a < 180) continue;
                int r = (px >>> 16) & 0xFF;
                int g = (px >>> 8) & 0xFF;
                int b = px & 0xFF;
                rSum += r; gSum += g; bSum += b; opaqueCnt++;

                int maxC = Math.max(r, Math.max(g, b));
                int minC = Math.min(r, Math.min(g, b));
                if (maxC - minC >= 36) {
                    vrSum += r; vgSum += g; vbSum += b; vibrantCnt++;
                }

                Color.RGBToHSV(r, g, b, hsv);
                if (hsv[1] >= 0.42f && hsv[2] >= 0.28f) {
                    int bucket = Math.min(5, Math.max(0, (int) (hsv[0] / 60f)));
                    hueBuckets[bucket]++;
                    satTotal++;
                }
            }

            boolean multiColor = false;
            if (satTotal >= 16) {
                int distinct = 0;
                int minBucket = Math.max(4, Math.round(satTotal * 0.10f));
                for (int c : hueBuckets) {
                    if (c >= minBucket) distinct++;
                }
                multiColor = (distinct >= 3);
            }

            int dom = 0;
            if (vibrantCnt >= 8) {
                dom = Color.rgb((int) (vrSum / vibrantCnt), (int) (vgSum / vibrantCnt), (int) (vbSum / vibrantCnt));
            } else if (opaqueCnt >= 16) {
                int r = (int) (rSum / opaqueCnt);
                int g = (int) (gSum / opaqueCnt);
                int b = (int) (bSum / opaqueCnt);
                int lum = (r * 299 + g * 587 + b * 114) / 1000;
                if (lum <= 225) dom = Color.rgb(r, g, b);
            }

            boolean lowContrast = false;
            if (dom != 0) {
                int bgR = Color.red(dom), bgG = Color.green(dom), bgB = Color.blue(dom);
                int total = 0, close = 0;
                for (int px : pxArr) {
                    if (((px >>> 24) & 0xFF) < 160) continue;
                    total++;
                    int dr = ((px >>> 16) & 0xFF) - bgR;
                    int dg = ((px >>> 8) & 0xFF) - bgG;
                    int db = (px & 0xFF) - bgB;
                    if (dr * dr + dg * dg + db * db < 68 * 68) close++;
                }
                lowContrast = (total >= 8 && ((float) close / total) > 0.60f);
            }

            Bitmap blurredBg = multiColor ? buildRoundedAmbientBlur(bmp, boxSize, night) : null;
            HybridTileEntry entry = new HybridTileEntry(multiColor, dom, lowContrast, blurredBg);
            sHybridTileCache.put(key, entry);
            return entry;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private LayerDrawable buildAmbientBlurDrawable(Context ctx, Bitmap roundedBlur, int boxSize, boolean night) {
        int radius = Math.round(boxSize * 0.31f);
        GradientDrawable base = new GradientDrawable();
        base.setColor(night ? 0xFF1A1E28 : 0xFFEFF2F7);
        base.setCornerRadius(radius);

        android.graphics.drawable.BitmapDrawable bd = new android.graphics.drawable.BitmapDrawable(ctx.getResources(), roundedBlur);
        bd.setFilterBitmap(true);

        GradientDrawable scrim = new GradientDrawable();
        scrim.setColor(night ? Color.argb(96, 0x10, 0x14, 0x1C) : Color.argb(38, 0xFF, 0xFF, 0xFF));
        scrim.setCornerRadius(radius);

        GradientDrawable sheen = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{Color.argb(night ? 32 : 44, 0xFF, 0xFF, 0xFF), Color.argb(0, 0xFF, 0xFF, 0xFF), Color.argb(night ? 22 : 12, 0x00, 0x00, 0x00)});
        sheen.setCornerRadius(radius);

        GradientDrawable rim = new GradientDrawable();
        rim.setColor(Color.TRANSPARENT);
        rim.setCornerRadius(radius);
        rim.setStroke(Math.max(1, dp(1)), night ? Color.argb(44, 0xFF, 0xFF, 0xFF) : Color.argb(28, 0x00, 0x00, 0x00));

        return new LayerDrawable(new android.graphics.drawable.Drawable[]{base, bd, scrim, sheen, rim});
    }

    private void applyClassicSquircleBg(FrameLayout iconBox, int boxSize, boolean tileFill, int glassOpacity) {
        // Exact pre-1.6.3 translucent dark squircle (no white plate).
        GradientDrawable boxBg = new GradientDrawable();
        boxBg.setCornerRadius(Math.round(boxSize * 0.31f));
        int alphaFull = Math.max(0, Math.min(230, Math.round(glassOpacity * 2.55f)));
        int strokeAlpha = glassOpacity <= 5 ? 0 : Math.min(48, Math.max(18, Math.round(glassOpacity * 0.55f)));
        if (tileFill) {
            boxBg.setColor(Color.argb(alphaFull / 2, 0x14, 0x16, 0x1E));
        } else {
            boxBg.setColor(Color.argb(alphaFull, 0x14, 0x16, 0x1E));
            if (strokeAlpha > 0) boxBg.setStroke(dp(1), Color.argb(strokeAlpha, 0xFF, 0xFF, 0xFF));
        }
        iconBox.setBackground(boxBg);
        iconBox.setForeground(null);
        iconBox.setElevation(0f);
    }

    private void applyTileIconPresentation(FrameLayout iconBox, ImageView iconIv, Bitmap bmp,
                                           int origMaxDim, int boxSize, boolean tileFill, int glassOpacity) {
        int flags = inspectFaviconFlags(bmp);
        boolean isTransparent = (flags & FAV_FLAG_TRANSPARENT) != 0;
        boolean isLightOnly = (flags & FAV_FLAG_LIGHT_ONLY) != 0;
        boolean isLowRes = origMaxDim > 0 && origMaxDim <= 48;
        int fillStyle = getTileFillStyle(iconBox.getContext());

        if (fillStyle == 0) {
            // Classic (pre-1.6.3)
            applyClassicSquircleBg(iconBox, boxSize, tileFill, glassOpacity);
            if (tileFill && !isTransparent && !isLowRes) {
                iconIv.setLayoutParams(new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
                iconIv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                iconIv.setOutlineProvider(null);
                iconIv.setClipToOutline(false);
            } else {
                float frac = tileFill ? (isLowRes ? 0.56f : 0.72f) : 0.58f;
                int inner = Math.max(dp(24), Math.round(boxSize * frac));
                iconIv.setLayoutParams(new LayoutParams(inner, inner, Gravity.CENTER));
                iconIv.setScaleType(ImageView.ScaleType.FIT_CENTER);
                if (!isTransparent) {
                    applyRoundedFaviconOutline(iconIv, tileFill ? 0.24f : 0.26f);
                } else {
                    iconIv.setOutlineProvider(null);
                    iconIv.setClipToOutline(false);
                }
            }
            iconBox.setClipToOutline(true);
            return;
        }

        // Hybrid (One UI Adaptive, single-pass analyzed & cached)
        boolean nightUi = isNightUi(iconBox.getContext());
        int alphaFull = Math.max(0, Math.min(230, Math.round(glassOpacity * 2.55f)));
        int strokeAlpha = glassOpacity <= 5 ? 0 : Math.min(54, Math.max(20, Math.round(glassOpacity * 0.58f)));

        if (tileFill) {
            if (!isTransparent && !isLowRes) {
                iconBox.setBackground(buildElevatedSquircleBg(
                        boxSize,
                        Color.argb(alphaFull, 0x1E, 0x22, 0x2B),
                        Color.argb(alphaFull, 0x10, 0x12, 0x18),
                        Color.argb(22, 0xFF, 0xFF, 0xFF)));
                iconBox.setForeground(buildConvexForeground(boxSize));
                iconBox.setElevation(dp(3));
                iconIv.setLayoutParams(new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
                iconIv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                iconIv.setOutlineProvider(null);
                iconIv.setClipToOutline(false);
            } else {
                HybridTileEntry entry = getOrBuildHybridTileEntry(bmp, boxSize, nightUi);
                if (isLightOnly) {
                    // Always protect light-only glyphs with a sleek dark One UI squircle plate.
                    iconBox.setBackground(buildElevatedSquircleBg(
                            boxSize, 0xFF282E3A, 0xFF191D26, Color.argb(46, 0xFF, 0xFF, 0xFF)));
                } else if (entry != null && entry.multiColor && entry.blurredBg != null && !entry.blurredBg.isRecycled()) {
                    iconBox.setBackground(buildAmbientBlurDrawable(iconBox.getContext(), entry.blurredBg, boxSize, nightUi));
                } else if (entry != null && entry.dominantColor != 0) {
                    int adj = entry.lowContrast
                            ? (nightUi ? 0xFF20252F : 0xFFE8ECF2)
                            : (nightUi ? clampBrightForDark(entry.dominantColor) : entry.dominantColor);
                    int topCol = scaleRgbBrightness(adj, nightUi ? 1.09f : 1.06f);
                    int botCol = scaleRgbBrightness(adj, nightUi ? 0.84f : 0.90f);
                    int rimCol = nightUi ? Color.argb(44, 0xFF, 0xFF, 0xFF) : Color.argb(26, 0x00, 0x00, 0x00);
                    iconBox.setBackground(buildElevatedSquircleBg(boxSize, topCol, botCol, rimCol));
                } else {
                    int topCol = nightUi ? 0xFF282E3A : 0xFFFFFFFF;
                    int botCol = nightUi ? 0xFF191D26 : 0xFFEEF1F6;
                    int rimCol = nightUi ? Color.argb(46, 0xFF, 0xFF, 0xFF) : Color.argb(26, 0x00, 0x00, 0x00);
                    iconBox.setBackground(buildElevatedSquircleBg(boxSize, topCol, botCol, rimCol));
                }
                iconBox.setForeground(null);
                iconBox.setElevation(dp(3));

                float frac = isLowRes ? 0.56f : 0.70f;
                int inner = Math.max(dp(24), Math.round(boxSize * frac));
                iconIv.setLayoutParams(new LayoutParams(inner, inner, Gravity.CENTER));
                iconIv.setScaleType(ImageView.ScaleType.FIT_CENTER);
                if (!isTransparent) {
                    applyRoundedFaviconOutline(iconIv, 0.24f);
                } else {
                    iconIv.setOutlineProvider(null);
                    iconIv.setClipToOutline(false);
                }
            }
        } else {
            int topAlpha = Math.min(240, alphaFull + (alphaFull > 0 ? 12 : 0));
            iconBox.setBackground(buildElevatedSquircleBg(
                    boxSize,
                    Color.argb(topAlpha, 0x20, 0x24, 0x2F),
                    Color.argb(alphaFull, 0x11, 0x13, 0x1A),
                    Color.argb(strokeAlpha, 0xFF, 0xFF, 0xFF)));
            iconBox.setForeground(buildConvexForeground(boxSize));
            iconBox.setElevation(dp(3));
            int inner = Math.max(dp(24), Math.round(boxSize * 0.58f));
            iconIv.setLayoutParams(new LayoutParams(inner, inner, Gravity.CENTER));
            iconIv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            if (!isTransparent) {
                applyRoundedFaviconOutline(iconIv, 0.26f);
            } else {
                iconIv.setOutlineProvider(null);
                iconIv.setClipToOutline(false);
            }
        }
        iconBox.setClipToOutline(true);
    }

    private void renderShortcutsGrid(int cols, boolean tileFill, boolean hideLabels, int tileSize, int glassOpacity) {
        mDragCols = cols;
        mDragTileFill = tileFill;
        mDragHideLabels = hideLabels;
        mDragTileSize = tileSize;
        mDragGlassOpacity = glassOpacity;
        mGridContainer.removeAllViews();
        mRenderedTiles.clear();
        mPendingFaviconRetries.clear();
        int count = mShortcuts != null ? mShortcuts.length() : 0;
        if (count == 0) {
            mGridContainer.setVisibility(View.GONE);
            return;
        }
        mGridContainer.setVisibility(View.VISIBLE);
        mGridContainer.setClipChildren(false);
        mGridContainer.setClipToPadding(false);
        Context ctx = getContext();

        int rows = (count + cols - 1) / cols;
        int tileSlotW = dp(tileSize) + dp(8);
        for (int r = 0; r < rows; r++) {
            LinearLayout row = new LinearLayout(ctx);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.TOP);
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                    LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
            if (r > 0) rowLp.topMargin = dp(16);
            row.setLayoutParams(rowLp);
            row.setClipChildren(false);
            row.setClipToPadding(false);

            for (int c = 0; c < cols; c++) {
                if (c > 0) {
                    View gap = new View(ctx);
                    gap.setLayoutParams(new LinearLayout.LayoutParams(0, dp(1), 1f));
                    row.addView(gap);
                }
                int idx = r * cols + c;
                if (idx < count) {
                    JSONObject item = mShortcuts.optJSONObject(idx);
                    View tile = isFolderItem(item)
                            ? createFolderTile(ctx, item, idx, hideLabels, tileSize, glassOpacity)
                            : createShortcutTile(ctx, item, idx, tileFill, hideLabels, tileSize, glassOpacity);
                    LinearLayout.LayoutParams cellLp = new LinearLayout.LayoutParams(tileSlotW, LayoutParams.WRAP_CONTENT);
                    tile.setLayoutParams(cellLp);
                    if (mDragActive && idx == mDragCurrentIdx) {
                        tile.setAlpha(0.18f);
                    }
                    mRenderedTiles.add(tile);
                    row.addView(tile);
                } else {
                    View emptySlot = new View(ctx);
                    emptySlot.setLayoutParams(new LinearLayout.LayoutParams(tileSlotW, dp(1)));
                    row.addView(emptySlot);
                }
            }
            mGridContainer.addView(row);
        }
    }

    private View createShortcutTile(Context ctx, JSONObject item, final int idx, final boolean tileFill, final boolean hideLabels, final int tileSize, final int glassOpacity) {
        final String url = item != null ? item.optString("url", "") : "";
        final String host = extractHost(url);
        final String title = (item != null && !item.optString("title", "").isEmpty())
                ? item.optString("title") : (!host.isEmpty() ? host : url);
        final String letter = title.isEmpty() ? "?" : title.substring(0, 1).toUpperCase(Locale.US);

        LinearLayout tile = new LinearLayout(ctx);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setGravity(Gravity.CENTER_HORIZONTAL);
        tile.setPadding(dp(4), dp(2), dp(4), dp(2));
        tile.setClipChildren(false);
        tile.setClipToPadding(false);

        int boxSize = dp(tileSize);
        FrameLayout iconBox = new FrameLayout(ctx);
        iconBox.setLayoutParams(new LinearLayout.LayoutParams(boxSize, boxSize));
        int alphaFull = Math.max(0, Math.min(230, Math.round(glassOpacity * 2.55f)));
        int strokeAlpha = glassOpacity <= 5 ? 0 : Math.min(54, Math.max(20, Math.round(glassOpacity * 0.58f)));
        int topAlpha = Math.min(240, alphaFull + (alphaFull > 0 ? 12 : 0));
        iconBox.setBackground(buildElevatedSquircleBg(
                boxSize,
                Color.argb(topAlpha, 0x20, 0x24, 0x2F),
                Color.argb(alphaFull, 0x11, 0x13, 0x1A),
                Color.argb(strokeAlpha, 0xFF, 0xFF, 0xFF)));
        iconBox.setForeground(buildConvexForeground(boxSize));
        iconBox.setElevation(dp(3));
        iconBox.setClipToOutline(true);

        TextView fallbackTv = new TextView(ctx);
        fallbackTv.setText(letter);
        fallbackTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f);
        fallbackTv.setTypeface(Typeface.DEFAULT_BOLD);
        fallbackTv.setTextColor(0xFF93C5FD);
        fallbackTv.setGravity(Gravity.CENTER);
        fallbackTv.setLayoutParams(new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        iconBox.addView(fallbackTv);

        ImageView iconIv = new ImageView(ctx);
        int initInner = Math.max(dp(24), Math.round(boxSize * (tileFill ? 0.72f : 0.58f)));
        LayoutParams ivLp = new LayoutParams(initInner, initInner, Gravity.CENTER);
        iconIv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        iconIv.setLayoutParams(ivLp);
        iconIv.setVisibility(View.GONE);
        iconBox.addView(iconIv);

        if (!host.isEmpty()) {
            Bitmap cachedIcon = sFaviconBitmapCache.get(host);
            if (cachedIcon != null && !cachedIcon.isRecycled()) {
                Integer origDim = sFaviconOrigMaxDim.get(host);
                applyTileIconPresentation(iconBox, iconIv, cachedIcon,
                        origDim != null ? origDim : Math.max(cachedIcon.getWidth(), cachedIcon.getHeight()),
                        boxSize, tileFill, glassOpacity);
                iconIv.setImageBitmap(cachedIcon);
                iconIv.setVisibility(View.VISIBLE);
                fallbackTv.setVisibility(View.GONE);
            } else {
                final Context appCtx = ctx.getApplicationContext();
                final Runnable fetchTask = () -> sBgExecutor.execute(() -> {
                    byte[] iconBytes = SBrowserXStartPageServer.loadOrFetchFaviconPublic(appCtx, host, url);
                    if (iconBytes != null && iconBytes.length > 32) {
                        Bitmap rawBmp = BitmapFactory.decodeByteArray(iconBytes, 0, iconBytes.length);
                        if (rawBmp != null) {
                            final int rawMaxDim = Math.max(rawBmp.getWidth(), rawBmp.getHeight());
                            final Bitmap bmp = SBrowserXStartPageServer.enhanceSmallFaviconIfNeeded(rawBmp);
                            if (rawBmp.getWidth() >= 16 || rawBmp.getHeight() >= 16) {
                                if (sFaviconBitmapCache.size() >= 64) {
                                    sFaviconBitmapCache.clear();
                                    sFaviconOrigMaxDim.clear();
                                }
                                sFaviconBitmapCache.put(host, bmp);
                                sFaviconOrigMaxDim.put(host, rawMaxDim);
                            }
                            if (bmp != rawBmp && !rawBmp.isRecycled()) rawBmp.recycle();
                            sMainHandler.post(() -> {
                                applyTileIconPresentation(iconBox, iconIv, bmp, rawMaxDim, boxSize, tileFill, glassOpacity);
                                iconIv.setImageBitmap(bmp);
                                iconIv.setVisibility(View.VISIBLE);
                                fallbackTv.setVisibility(View.GONE);
                            });
                        }
                    }
                });
                mPendingFaviconRetries.add(() -> {
                    if (iconIv.getVisibility() != View.VISIBLE) {
                        fetchTask.run();
                    }
                });
                fetchTask.run();
            }
        }

        tile.addView(iconBox);

        TextView label = new TextView(ctx);
        label.setText(title);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        label.setTextColor(0xFFF5F5F7);
        label.setSingleLine(false);
        label.setMaxLines(2);
        label.setEllipsize(TextUtils.TruncateAt.END);
        label.setGravity(Gravity.CENTER_HORIZONTAL);
        label.setLineSpacing(0f, 1.08f);
        label.setShadowLayer(4f, 0f, 1f, 0xC0000000);
        LinearLayout.LayoutParams lblLp = new LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        lblLp.topMargin = dp(6);
        label.setLayoutParams(lblLp);
        if (hideLabels) {
            label.setVisibility(View.GONE);
        }
        tile.addView(label);

        attachTileDragAndPress(tile, idx, () -> navigateToUrl(url), () -> showShortcutDialog(idx));
        return tile;
    }

    private void attachTileDragAndPress(final View tile, final int idx, final Runnable onTap, final Runnable onLongPressMenu) {
        final int touchSlop = android.view.ViewConfiguration.get(tile.getContext()).getScaledTouchSlop();
        final int dragStartSlop = Math.max(dp(10), touchSlop);
        final long longPressDelay = android.view.ViewConfiguration.getLongPressTimeout();

        final float[] downRaw = new float[2];
        final boolean[] armed = new boolean[] { false };
        final boolean[] dragging = new boolean[] { false };
        final boolean[] movedBeforeArm = new boolean[] { false };

        final Runnable armRunnable = () -> {
            if (movedBeforeArm[0] || !tile.isAttachedToWindow()) return;
            armed[0] = true;
            tile.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
            tile.animate().scaleX(1.07f).scaleY(1.07f).setDuration(110).start();
            android.view.ViewParent p = tile.getParent();
            if (p != null) p.requestDisallowInterceptTouchEvent(true);
            if (mScrollView != null) mScrollView.requestDisallowInterceptTouchEvent(true);
        };

        tile.setOnTouchListener((v, ev) -> {
            int action = ev.getActionMasked();
            if (action == android.view.MotionEvent.ACTION_DOWN) {
                downRaw[0] = ev.getRawX();
                downRaw[1] = ev.getRawY();
                armed[0] = false;
                dragging[0] = false;
                movedBeforeArm[0] = false;
                sMainHandler.removeCallbacks(armRunnable);
                sMainHandler.postDelayed(armRunnable, longPressDelay);
                return true;
            } else if (action == android.view.MotionEvent.ACTION_MOVE) {
                float dx = ev.getRawX() - downRaw[0];
                float dy = ev.getRawY() - downRaw[1];
                float dist = (float) Math.hypot(dx, dy);
                if (!armed[0]) {
                    if (dist > touchSlop) {
                        movedBeforeArm[0] = true;
                        sMainHandler.removeCallbacks(armRunnable);
                        return false;
                    }
                    return true;
                }
                if (!dragging[0]) {
                    if (dist >= dragStartSlop) {
                        dragging[0] = true;
                        startTileDrag(v, idx, ev.getRawX(), ev.getRawY());
                    }
                    return true;
                }
                updateTileDrag(ev.getRawX(), ev.getRawY());
                return true;
            } else if (action == android.view.MotionEvent.ACTION_UP || action == android.view.MotionEvent.ACTION_CANCEL) {
                sMainHandler.removeCallbacks(armRunnable);
                if (mDragActive) {
                    // Drag lifecycle is owned by root dispatchTouchEvent so live grid rebuilds never cancel the drag
                    dragging[0] = false;
                    armed[0] = false;
                    if (action == android.view.MotionEvent.ACTION_UP) {
                        finishTileDrag();
                    }
                    return true;
                }
                android.view.ViewParent p = v.getParent();
                if (p != null) p.requestDisallowInterceptTouchEvent(false);
                if (mScrollView != null) mScrollView.requestDisallowInterceptTouchEvent(false);
                v.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
                if (armed[0]) {
                    armed[0] = false;
                    if (action == android.view.MotionEvent.ACTION_UP && onLongPressMenu != null) {
                        onLongPressMenu.run();
                    }
                    return true;
                }
                if (action == android.view.MotionEvent.ACTION_UP && !movedBeforeArm[0] && onTap != null) {
                    onTap.run();
                }
                return true;
            }
            return false;
        });
    }

    public static boolean closeOpenFolderIfAny() {
        boolean closed = false;
        synchronized (sAttachedViews) {
            for (SBrowserXNativeStartPageView v : sAttachedViews) {
                if (v != null && v.mFolderOverlay != null) {
                    v.dismissFolderOverlay(true);
                    closed = true;
                }
            }
        }
        return closed;
    }

    @Override
    public boolean dispatchTouchEvent(android.view.MotionEvent ev) {
        if (mDragActive && ev != null) {
            int action = ev.getActionMasked();
            if (action == android.view.MotionEvent.ACTION_MOVE) {
                if (mDragMode == DRAG_FOLDER) {
                    updateFolderItemDrag(ev.getRawX(), ev.getRawY());
                } else {
                    updateTileDrag(ev.getRawX(), ev.getRawY());
                }
                return true;
            } else if (action == android.view.MotionEvent.ACTION_UP || action == android.view.MotionEvent.ACTION_CANCEL) {
                finishTileDrag();
                return true;
            }
        }
        return super.dispatchTouchEvent(ev);
    }

    private void startTileDrag(View tile, int idx, float rawX, float rawY) {
        if (mShortcuts == null || idx < 0 || idx >= mShortcuts.length()) return;
        mDragActive = true;
        mDragMode = DRAG_GRID;
        mDragCurrentIdx = idx;
        mDragDropFolderIdx = -1;
        cancelFolderHoverOpen();

        createDragGhostFromView(tile, rawX, rawY);
        tile.setAlpha(0.18f);
    }

    private void startFolderItemDrag(View cell, int folderIdx, int itemIdx, float rawX, float rawY) {
        if (mShortcuts == null || folderIdx < 0 || folderIdx >= mShortcuts.length()) return;
        mDragActive = true;
        mDragMode = DRAG_FOLDER;
        mOpenFolderIdx = folderIdx;
        mDragFolderItemIdx = itemIdx;
        mDragCurrentIdx = -1;
        mDragDropFolderIdx = -1;
        cancelFolderHoverOpen();

        createDragGhostFromView(cell, rawX, rawY);
        cell.setAlpha(0.18f);
    }

    private void createDragGhostFromView(View sourceView, float rawX, float rawY) {
        int w = sourceView.getWidth();
        int h = sourceView.getHeight();
        if (w <= 0 || h <= 0) return;

        Bitmap snap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        android.graphics.Canvas canvas = new android.graphics.Canvas(snap);
        sourceView.draw(canvas);

        int[] tileLoc = new int[2];
        int[] rootLoc = new int[2];
        sourceView.getLocationOnScreen(tileLoc);
        getLocationOnScreen(rootLoc);

        mDragGhostOffsetX = rawX - tileLoc[0];
        mDragGhostOffsetY = rawY - tileLoc[1];

        removeDragGhost();
        ImageView ghost = new ImageView(getContext());
        ghost.setImageBitmap(snap);
        ghost.setAlpha(0.94f);
        ghost.setScaleX(1.10f);
        ghost.setScaleY(1.10f);
        ghost.setElevation(dp(24));
        LayoutParams gLp = new LayoutParams(w, h);
        ghost.setLayoutParams(gLp);
        ghost.setX(tileLoc[0] - rootLoc[0]);
        ghost.setY(tileLoc[1] - rootLoc[1]);
        addView(ghost);
        ghost.bringToFront();
        mDragGhostView = ghost;
    }

    private void moveDragGhost(float rawX, float rawY) {
        if (mDragGhostView != null) {
            int[] rootLoc = new int[2];
            getLocationOnScreen(rootLoc);
            mDragGhostView.setX(rawX - rootLoc[0] - mDragGhostOffsetX);
            mDragGhostView.setY(rawY - rootLoc[1] - mDragGhostOffsetY);
            mDragGhostView.bringToFront();
        }
    }

    private void cancelFolderHoverOpen() {
        if (mFolderHoverOpenRunnable != null) {
            sMainHandler.removeCallbacks(mFolderHoverOpenRunnable);
            mFolderHoverOpenRunnable = null;
        }
    }

    private void updateTileDrag(final float rawX, final float rawY) {
        if (!mDragActive || mDragMode != DRAG_GRID) return;
        moveDragGhost(rawX, rawY);

        // Gentle edge auto-scroll inside mScrollView
        if (mScrollView != null) {
            int[] svLoc = new int[2];
            mScrollView.getLocationOnScreen(svLoc);
            int topEdge = svLoc[1] + dp(72);
            int botEdge = svLoc[1] + mScrollView.getHeight() - dp(96);
            if (rawY < topEdge) {
                mScrollView.scrollBy(0, -dp(8));
            } else if (rawY > botEdge) {
                mScrollView.scrollBy(0, dp(8));
            }
        }

        // Hit-test finger against rendered tile slots
        int targetIdx = -1;
        int[] loc = new int[2];
        for (int i = 0; i < mRenderedTiles.size(); i++) {
            View t = mRenderedTiles.get(i);
            if (t == null || !t.isAttachedToWindow()) continue;
            t.getLocationOnScreen(loc);
            int tw = t.getWidth();
            int th = t.getHeight();
            if (rawX >= loc[0] && rawX <= loc[0] + tw
                    && rawY >= loc[1] && rawY <= loc[1] + th) {
                targetIdx = i;
                break;
            }
        }

        boolean draggedIsFolder = (mShortcuts != null && mDragCurrentIdx >= 0 && mDragCurrentIdx < mShortcuts.length()
                && isFolderItem(mShortcuts.optJSONObject(mDragCurrentIdx)));
        boolean targetIsFolder = (mShortcuts != null && targetIdx >= 0 && targetIdx < mShortcuts.length()
                && targetIdx != mDragCurrentIdx && isFolderItem(mShortcuts.optJSONObject(targetIdx)));

        if (!draggedIsFolder && targetIsFolder) {
            if (mDragDropFolderIdx != targetIdx) {
                clearFolderDropHighlight();
                cancelFolderHoverOpen();
                mDragDropFolderIdx = targetIdx;
                View folderView = mRenderedTiles.get(targetIdx);
                if (folderView != null) {
                    folderView.animate().scaleX(1.14f).scaleY(1.14f).setDuration(110).start();
                }
                performHapticFeedback(android.view.HapticFeedbackConstants.CLOCK_TICK);

                // One UI Home: hold over folder for 420ms -> auto-open inline folder WITHOUT lifting finger!
                final int hoverFolderIdx = targetIdx;
                mFolderHoverOpenRunnable = () -> {
                    mFolderHoverOpenRunnable = null;
                    if (!mDragActive || mDragMode != DRAG_GRID || mDragDropFolderIdx != hoverFolderIdx) return;
                    int siteIdx = mDragCurrentIdx;
                    if (siteIdx < 0 || siteIdx == hoverFolderIdx || mShortcuts == null) return;
                    clearFolderDropHighlight();
                    dropDraggedSiteIntoFolder(siteIdx, hoverFolderIdx);
                    int adjustedFolderIdx = (siteIdx < hoverFolderIdx) ? (hoverFolderIdx - 1) : hoverFolderIdx;
                    JSONObject fObj = (adjustedFolderIdx >= 0 && adjustedFolderIdx < mShortcuts.length())
                            ? mShortcuts.optJSONObject(adjustedFolderIdx) : null;
                    JSONArray fItems = fObj != null ? fObj.optJSONArray("items") : null;
                    int newItemIdx = (fItems != null && fItems.length() > 0) ? (fItems.length() - 1) : 0;

                    mDragMode = DRAG_FOLDER;
                    mDragCurrentIdx = -1;
                    mOpenFolderIdx = adjustedFolderIdx;
                    mDragFolderItemIdx = newItemIdx;

                    renderShortcutsGrid(mDragCols, mDragTileFill, mDragHideLabels, mDragTileSize, mDragGlassOpacity);
                    performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
                    showFolderDialog(adjustedFolderIdx);
                    if (mDragGhostView != null) {
                        mDragGhostView.bringToFront();
                    }
                };
                sMainHandler.postDelayed(mFolderHoverOpenRunnable, 420L);
            }
            return;
        }

        if (mDragDropFolderIdx >= 0) {
            clearFolderDropHighlight();
            cancelFolderHoverOpen();
        }

        if (targetIdx >= 0 && targetIdx != mDragCurrentIdx && mShortcuts != null && targetIdx < mShortcuts.length()) {
            reorderShortcutsItem(mDragCurrentIdx, targetIdx);
            mDragCurrentIdx = targetIdx;
            performHapticFeedback(android.view.HapticFeedbackConstants.CLOCK_TICK);
            renderShortcutsGrid(mDragCols, mDragTileFill, mDragHideLabels, mDragTileSize, mDragGlassOpacity);
        }
    }

    private void updateFolderItemDrag(float rawX, float rawY) {
        if (!mDragActive || mDragMode != DRAG_FOLDER) return;
        moveDragGhost(rawX, rawY);

        if (mFolderCard == null || mOpenFolderIdx < 0 || mShortcuts == null || mOpenFolderIdx >= mShortcuts.length()) {
            return;
        }
        JSONObject folder = mShortcuts.optJSONObject(mOpenFolderIdx);
        JSONArray items = folder != null ? folder.optJSONArray("items") : null;
        if (folder == null || items == null) return;

        // Check if user dragged the shortcut OUTSIDE the open folder card -> pull out to Start Page!
        int[] cardLoc = new int[2];
        mFolderCard.getLocationOnScreen(cardLoc);
        int margin = dp(18);
        boolean outsideCard = (rawX < cardLoc[0] - margin || rawX > cardLoc[0] + mFolderCard.getWidth() + margin
                || rawY < cardLoc[1] - margin || rawY > cardLoc[1] + mFolderCard.getHeight() + margin);

        if (outsideCard && mDragFolderItemIdx >= 0 && mDragFolderItemIdx < items.length()) {
            try {
                JSONObject pulledSite = items.optJSONObject(mDragFolderItemIdx);
                if (pulledSite != null) {
                    JSONArray newItems = new JSONArray();
                    for (int i = 0; i < items.length(); i++) {
                        if (i != mDragFolderItemIdx) newItems.put(items.get(i));
                    }
                    folder.put("items", newItems);

                    // Insert pulled site right after the folder on the main Start Page
                    int insertPos = Math.min(mShortcuts.length(), mOpenFolderIdx + 1);
                    java.util.List<Object> topList = new java.util.ArrayList<>(mShortcuts.length() + 1);
                    for (int i = 0; i < mShortcuts.length(); i++) topList.add(mShortcuts.get(i));
                    topList.add(insertPos, pulledSite);
                    JSONArray newTop = new JSONArray();
                    for (Object o : topList) newTop.put(o);
                    mShortcuts = newTop;

                    // Seamlessly switch to GRID drag mode without breaking the touch stream!
                    dismissFolderOverlay(false);
                    mDragMode = DRAG_GRID;
                    mDragCurrentIdx = insertPos;
                    mDragFolderItemIdx = -1;
                    performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
                    renderShortcutsGrid(mDragCols, mDragTileFill, mDragHideLabels, mDragTileSize, mDragGlassOpacity);
                    if (mDragGhostView != null) {
                        mDragGhostView.bringToFront();
                    }
                }
            } catch (Throwable ignored) {}
            return;
        }

        // Inside the open folder card -> live-reorder items inside the folder
        int hit = -1;
        int[] loc = new int[2];
        for (int i = 0; i < mOpenFolderCells.size(); i++) {
            View cellV = mOpenFolderCells.get(i);
            if (cellV == null || !cellV.isAttachedToWindow()) continue;
            cellV.getLocationOnScreen(loc);
            if (rawX >= loc[0] && rawX <= loc[0] + cellV.getWidth()
                    && rawY >= loc[1] && rawY <= loc[1] + cellV.getHeight()) {
                hit = i;
                break;
            }
        }
        if (hit >= 0 && hit != mDragFolderItemIdx && hit < items.length() && mDragFolderItemIdx >= 0 && mDragFolderItemIdx < items.length()) {
            try {
                int len = items.length();
                java.util.List<Object> tmp = new java.util.ArrayList<>(len);
                for (int i = 0; i < len; i++) tmp.add(items.get(i));
                Object moved = tmp.remove(mDragFolderItemIdx);
                tmp.add(hit, moved);
                JSONArray reordered = new JSONArray();
                for (Object o : tmp) reordered.put(o);
                folder.put("items", reordered);
                mDragFolderItemIdx = hit;
                performHapticFeedback(android.view.HapticFeedbackConstants.CLOCK_TICK);
                if (mRebuildOpenFolderGrid != null) mRebuildOpenFolderGrid.run();
                if (mDragGhostView != null) mDragGhostView.bringToFront();
            } catch (Throwable ignored) {}
        }
    }

    private void reorderShortcutsItem(int fromIdx, int toIdx) {
        if (mShortcuts == null || fromIdx == toIdx) return;
        int len = mShortcuts.length();
        if (fromIdx < 0 || fromIdx >= len || toIdx < 0 || toIdx >= len) return;
        try {
            java.util.List<Object> list = new java.util.ArrayList<>(len);
            for (int i = 0; i < len; i++) {
                list.add(mShortcuts.get(i));
            }
            Object moved = list.remove(fromIdx);
            list.add(toIdx, moved);
            JSONArray updated = new JSONArray();
            for (Object o : list) updated.put(o);
            mShortcuts = updated;
        } catch (Throwable ignored) {}
    }

    private void clearFolderDropHighlight() {
        if (mDragDropFolderIdx >= 0 && mDragDropFolderIdx < mRenderedTiles.size()) {
            View fv = mRenderedTiles.get(mDragDropFolderIdx);
            if (fv != null) {
                fv.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
            }
        }
        mDragDropFolderIdx = -1;
    }

    private void dropDraggedSiteIntoFolder(int siteIdx, int folderIdx) {
        if (mShortcuts == null || siteIdx == folderIdx) return;
        int len = mShortcuts.length();
        if (siteIdx < 0 || siteIdx >= len || folderIdx < 0 || folderIdx >= len) return;
        try {
            JSONObject site = mShortcuts.optJSONObject(siteIdx);
            JSONObject folder = mShortcuts.optJSONObject(folderIdx);
            if (site == null || folder == null || isFolderItem(site) || !isFolderItem(folder)) return;
            JSONArray items = folder.optJSONArray("items");
            if (items == null) {
                items = new JSONArray();
                folder.put("items", items);
            }
            items.put(site);
            JSONArray updated = new JSONArray();
            for (int i = 0; i < len; i++) {
                if (i == siteIdx) continue;
                updated.put(mShortcuts.get(i));
            }
            mShortcuts = updated;
        } catch (Throwable ignored) {}
    }

    private void finishTileDrag() {
        cancelFolderHoverOpen();
        int mode = mDragMode;
        int draggedIdx = mDragCurrentIdx;
        int dropFolderIdx = mDragDropFolderIdx;
        clearFolderDropHighlight();
        mDragActive = false;
        mDragMode = DRAG_NONE;
        mDragCurrentIdx = -1;
        mDragFolderItemIdx = -1;
        if (mScrollView != null) mScrollView.requestDisallowInterceptTouchEvent(false);
        removeDragGhost();

        // Quick drop onto folder (released before 420ms hover-open)
        if (mode == DRAG_GRID && dropFolderIdx >= 0 && draggedIdx >= 0 && dropFolderIdx != draggedIdx) {
            dropDraggedSiteIntoFolder(draggedIdx, dropFolderIdx);
            performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
        }

        Context ctx = getContext();
        if (ctx != null && mShortcuts != null) {
            SBrowserXPrefs.setStartPageShortcutsJson(ctx, mShortcuts.toString());
        }
        renderShortcutsGrid(mDragCols, mDragTileFill, mDragHideLabels, mDragTileSize, mDragGlassOpacity);
        if (mFolderOverlay != null && mRebuildOpenFolderGrid != null) {
            mRebuildOpenFolderGrid.run();
        }
    }

    private void removeDragGhost() {
        if (mDragGhostView != null) {
            try {
                if (mDragGhostView.getParent() instanceof ViewGroup) {
                    ((ViewGroup) mDragGhostView.getParent()).removeView(mDragGhostView);
                }
            } catch (Throwable ignored) {}
            mDragGhostView = null;
        }
    }

    private void dismissFolderOverlay(boolean animate) {
        final FrameLayout overlay = mFolderOverlay;
        final LinearLayout card = mFolderCard;
        mFolderOverlay = null;
        mFolderCard = null;
        mOpenFolderIdx = -1;
        mOpenFolderCells.clear();
        mRebuildOpenFolderGrid = null;
        if (mActiveBlurDialogs == 0) {
            setBackdropBlur(false);
        }
        if (overlay == null) return;
        if (animate && card != null) {
            overlay.animate().alpha(0f).setDuration(140).start();
            card.animate().scaleX(0.92f).scaleY(0.92f).setDuration(140).withEndAction(() -> {
                try {
                    if (overlay.getParent() instanceof ViewGroup) {
                        ((ViewGroup) overlay.getParent()).removeView(overlay);
                    }
                } catch (Throwable ignored) {}
            }).start();
        } else {
            try {
                if (overlay.getParent() instanceof ViewGroup) {
                    ((ViewGroup) overlay.getParent()).removeView(overlay);
                }
            } catch (Throwable ignored) {}
        }
    }

    private void navigateToUrl(String url) {
        if (url == null || url.trim().isEmpty()) return;
        String target = url.trim();
        if (!target.startsWith("http://") && !target.startsWith("https://")) {
            target = "https://" + target;
        }
        try {
            ViewGroup host = mHostRef.get();
            if (host != null) {
                Object listener = host.getClass().getMethod("getListener").invoke(host);
                if (listener != null) {
                    Method onLoadUrl = listener.getClass().getMethod("onLoadUrl", String.class, int.class, int.class);
                    onLoadUrl.invoke(listener, target, 0, 0);
                    return;
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "NativePageListener.onLoadUrl fallback", t);
        }
        // Fallback: load directly on current tab
        try {
            Context ctx = getContext();
            if (ctx instanceof Activity) {
                Object tab = ctx.getClass().getMethod("getCurrentTab").invoke(ctx);
                if (tab != null) {
                    tab.getClass().getMethod("loadUrl", String.class).invoke(tab, target);
                    return;
                }
            }
        } catch (Throwable ignored) {}
        SBrowserXHooks.openInternalUrl(getContext(), target);
    }

    private void openStartPageSettings() {
        try {
            Context ctx = getContext();
            Intent intent = new Intent(ctx, dev.vortexnode.sbrowserx.extension.settings.SBrowserXStartPageSettingsActivity.class);
            if (!(ctx instanceof Activity)) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            ctx.startActivity(intent);
        } catch (Throwable ignored) {}
    }

    private int mActiveBlurDialogs = 0;

    private boolean isNightUi(Context ctx) {
        try {
            return SBrowserXHooks.isBrowserNightMode(ctx);
        } catch (Throwable ignored) {
            return (ctx.getResources().getConfiguration().uiMode
                    & android.content.res.Configuration.UI_MODE_NIGHT_MASK)
                    == android.content.res.Configuration.UI_MODE_NIGHT_YES;
        }
    }

    private int parseFolderColor(JSONObject folder) {
        if (folder == null) return 0;
        String hex = folder.optString("color", "");
        if (hex == null || hex.isEmpty()) return 0;
        try {
            return Color.parseColor(hex);
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private static String colorToHex(int color) {
        if (color == 0) return "";
        int a = Color.alpha(color);
        if (a == 255) {
            return String.format(Locale.US, "#%06X", (0xFFFFFF & color));
        }
        return String.format(Locale.US, "#%08X", color);
    }

    private static String colorToRgbHex(int color) {
        return String.format(Locale.US, "#%06X", (0xFFFFFF & color));
    }

    private static float colorLuminance(int color) {
        float r = Color.red(color) / 255f;
        float g = Color.green(color) / 255f;
        float b = Color.blue(color) / 255f;
        return 0.299f * r + 0.587f * g + 0.114f * b;
    }

    private static int resolveFolderForegroundColor(int folderColor, boolean night) {
        if (folderColor == 0 || Color.alpha(folderColor) < 105) {
            return night ? Color.WHITE : 0xFF14161D;
        }
        return colorLuminance(folderColor) > 0.56f ? 0xFF14161D : Color.WHITE;
    }

    private static int blendColor(int base, int tint, float ratio) {
        int a = Color.alpha(base);
        int r = Math.round(Color.red(base) * (1f - ratio) + Color.red(tint) * ratio);
        int g = Math.round(Color.green(base) * (1f - ratio) + Color.green(tint) * ratio);
        int b = Math.round(Color.blue(base) * (1f - ratio) + Color.blue(tint) * ratio);
        return Color.argb(a, Math.max(0, Math.min(255, r)), Math.max(0, Math.min(255, g)), Math.max(0, Math.min(255, b)));
    }

    private void setBackdropBlur(boolean enabled) {
        if (android.os.Build.VERSION.SDK_INT >= 31) {
            try {
                android.graphics.RenderEffect fx = enabled
                        ? android.graphics.RenderEffect.createBlurEffect(
                                24f, 24f, android.graphics.Shader.TileMode.CLAMP)
                        : null;
                if (mWallpaperView != null) mWallpaperView.setRenderEffect(fx);
                if (mDimView != null) mDimView.setRenderEffect(fx);
                if (mScrollView != null) mScrollView.setRenderEffect(fx);
                if (mTopActions != null) mTopActions.setRenderEffect(fx);
            } catch (Throwable ignored) {}
        }
    }

    private void dismissWithAnim(final android.app.Dialog dlg, final View cardView) {
        if (dlg == null || !dlg.isShowing()) return;
        if (cardView == null) {
            dlg.dismiss();
            return;
        }
        cardView.animate()
                .scaleX(0.86f)
                .scaleY(0.86f)
                .alpha(0f)
                .setDuration(130L)
                .withEndAction(() -> {
                    try {
                        if (dlg.isShowing()) dlg.dismiss();
                    } catch (Throwable ignored) {}
                })
                .start();
    }

    private android.app.Dialog showOneUiGlassDialog(Context ctx, final View cardView, int maxWidthDp, boolean withBackdropBlur) {
        final android.app.Dialog dlg = new android.app.Dialog(ctx);
        dlg.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
        dlg.setCanceledOnTouchOutside(true);

        boolean night = isNightUi(ctx);
        FrameLayout wrapper = new FrameLayout(ctx);
        wrapper.setPadding(dp(18), dp(24), dp(18), dp(24));
        wrapper.setOnClickListener(v -> dismissWithAnim(dlg, cardView));
        cardView.setClickable(true);

        int screenW = ctx.getResources().getDisplayMetrics().widthPixels;
        int cardW = Math.min(screenW - dp(36), dp(maxWidthDp));
        FrameLayout.LayoutParams cLp = new FrameLayout.LayoutParams(cardW, LayoutParams.WRAP_CONTENT, Gravity.CENTER);
        wrapper.addView(cardView, cLp);

        dlg.setContentView(wrapper);
        if (dlg.getWindow() != null) {
            dlg.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
            dlg.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            dlg.getWindow().setGravity(Gravity.CENTER);
            dlg.getWindow().setDimAmount(night ? 0.38f : 0.24f);
            dlg.getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }
        if (withBackdropBlur) {
            mActiveBlurDialogs++;
            setBackdropBlur(true);
            dlg.setOnDismissListener(d -> {
                mActiveBlurDialogs = Math.max(0, mActiveBlurDialogs - 1);
                if (mActiveBlurDialogs == 0 && mFolderOverlay == null) {
                    setBackdropBlur(false);
                }
            });
        }

        cardView.setScaleX(0.84f);
        cardView.setScaleY(0.84f);
        cardView.setAlpha(0f);
        dlg.show();
        cardView.animate()
                .scaleX(1f)
                .scaleY(1f)
                .alpha(1f)
                .setDuration(220L)
                .setInterpolator(new android.view.animation.OvershootInterpolator(0.7f))
                .start();
        return dlg;
    }

    private LinearLayout createGlassCardContainer(Context ctx, int radiusDp, int accentTint) {
        boolean night = isNightUi(ctx);
        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(radiusDp));
        int baseBg;
        int strokeCol;
        if (accentTint != 0) {
            int a = Math.max(28, Color.alpha(accentTint));
            baseBg = Color.argb(a, Color.red(accentTint), Color.green(accentTint), Color.blue(accentTint));
            boolean fgLight = resolveFolderForegroundColor(accentTint, night) == Color.WHITE;
            strokeCol = fgLight ? 0x38FFFFFF : 0x26000000;
        } else {
            baseBg = night ? 0xE8171A24 : 0xF0FAFAFC;
            strokeCol = night ? 0x2EFFFFFF : 0xCCFFFFFF;
        }
        bg.setColor(baseBg);
        bg.setStroke(dp(1), strokeCol);
        card.setBackground(bg);
        card.setElevation(dp(14));
        return card;
    }

    private EditText createOneUiPillInput(Context ctx, String hint, int inputType) {
        boolean night = isNightUi(ctx);
        EditText et = new EditText(ctx);
        et.setHint(hint);
        et.setSingleLine(true);
        if (inputType != 0) et.setInputType(inputType);
        et.setTextColor(night ? Color.WHITE : 0xFF14161D);
        et.setHintTextColor(night ? 0x77FFFFFF : 0x7714161D);
        et.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        et.setPadding(dp(16), dp(13), dp(16), dp(13));
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(16));
        bg.setColor(night ? 0x1CFFFFFF : 0x10000000);
        bg.setStroke(dp(1), night ? 0x24FFFFFF : 0x1A000000);
        et.setBackground(bg);
        return et;
    }

    private TextView createOneUiPillButton(Context ctx, String text, int bgColor, int textColor, boolean bold) {
        TextView btn = new TextView(ctx);
        btn.setText(text);
        btn.setSingleLine(true);
        btn.setEllipsize(TextUtils.TruncateAt.END);
        btn.setGravity(Gravity.CENTER);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        btn.setTypeface(bold ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        btn.setTextColor(textColor);
        btn.setPadding(dp(12), dp(12), dp(12), dp(12));
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(20));
        bg.setColor(bgColor);
        btn.setBackground(bg);
        return btn;
    }

    // --- One UI 8.5 / 9 Vector Icons (Canvas Drawable, rounded 2dp strokes) ---
    private static final int IC_PLUS = 1;
    private static final int IC_FOLDER = 2;
    private static final int IC_SETTINGS = 3;
    private static final int IC_EDIT = 4;
    private static final int IC_LEFT = 5;
    private static final int IC_RIGHT = 6;
    private static final int IC_FOLDER_OUT = 7;
    private static final int IC_TRASH = 8;
    private static final int IC_MORE = 9;
    private static final int IC_PALETTE = 10;
    private static final int IC_CIRCLE_PLUS = 11;
    private static final int IC_RESET = 12;
    private static final int IC_WALLPAPER = 13;

    private android.graphics.drawable.Drawable createOneUiIconDrawable(final int iconType, final int color) {
        return new android.graphics.drawable.Drawable() {
            private final android.graphics.Paint p = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
            @Override
            public void draw(android.graphics.Canvas c) {
                android.graphics.Rect b = getBounds();
                float w = b.width();
                float h = b.height();
                if (w <= 0 || h <= 0) return;
                float cx = b.left + w * 0.5f;
                float cy = b.top + h * 0.5f;
                float s = Math.min(w, h);
                float stroke = Math.max(1.8f, s * 0.072f);

                p.reset();
                p.setAntiAlias(true);
                p.setColor(color);
                p.setStyle(android.graphics.Paint.Style.STROKE);
                p.setStrokeWidth(stroke);
                p.setStrokeCap(android.graphics.Paint.Cap.ROUND);
                p.setStrokeJoin(android.graphics.Paint.Join.ROUND);

                switch (iconType) {
                    case IC_PLUS: {
                        float r = s * 0.29f;
                        c.drawLine(cx - r, cy, cx + r, cy, p);
                        c.drawLine(cx, cy - r, cx, cy + r, p);
                        break;
                    }
                    case IC_FOLDER: {
                        android.graphics.Path path = new android.graphics.Path();
                        float l = b.left + s * 0.13f;
                        float r = b.left + s * 0.87f;
                        float t = b.top + s * 0.21f;
                        float bt = b.top + s * 0.79f;
                        float tabEnd = b.left + s * 0.42f;
                        float bodyTop = b.top + s * 0.32f;
                        float rad = s * 0.11f;
                        path.moveTo(l, t + rad);
                        path.quadTo(l, t, l + rad, t);
                        path.lineTo(tabEnd - s * 0.04f, t);
                        path.cubicTo(tabEnd + s * 0.02f, t, tabEnd + s * 0.04f, bodyTop, tabEnd + s * 0.10f, bodyTop);
                        path.lineTo(r - rad, bodyTop);
                        path.quadTo(r, bodyTop, r, bodyTop + rad);
                        path.lineTo(r, bt - rad);
                        path.quadTo(r, bt, r - rad, bt);
                        path.lineTo(l + rad, bt);
                        path.quadTo(l, bt, l, bt - rad);
                        path.close();
                        c.drawPath(path, p);
                        break;
                    }
                    case IC_SETTINGS: {
                        // Official One UI 6-lobed continuous scalloped gear outline + inner ring
                        c.drawCircle(cx, cy, s * 0.135f, p);
                        android.graphics.Path gear = new android.graphics.Path();
                        int steps = 72;
                        float rMid = s * 0.315f;
                        float rAmp = s * 0.068f;
                        for (int i = 0; i <= steps; i++) {
                            double ang = (2.0 * Math.PI * i) / steps;
                            float rad = rMid + (float) (rAmp * Math.cos(6.0 * ang));
                            float gx = cx + (float) (Math.cos(ang) * rad);
                            float gy = cy + (float) (Math.sin(ang) * rad);
                            if (i == 0) gear.moveTo(gx, gy);
                            else gear.lineTo(gx, gy);
                        }
                        gear.close();
                        c.drawPath(gear, p);
                        break;
                    }
                    case IC_EDIT: {
                        android.graphics.Path path = new android.graphics.Path();
                        path.moveTo(b.left + s * 0.20f, b.top + s * 0.80f);
                        path.lineTo(b.left + s * 0.25f, b.top + s * 0.62f);
                        path.lineTo(b.left + s * 0.68f, b.top + s * 0.19f);
                        path.lineTo(b.left + s * 0.81f, b.top + s * 0.32f);
                        path.lineTo(b.left + s * 0.38f, b.top + s * 0.75f);
                        path.close();
                        c.drawPath(path, p);
                        break;
                    }
                    case IC_LEFT: {
                        c.drawLine(b.left + s * 0.75f, cy, b.left + s * 0.26f, cy, p);
                        c.drawLine(b.left + s * 0.45f, b.top + s * 0.30f, b.left + s * 0.25f, cy, p);
                        c.drawLine(b.left + s * 0.45f, b.top + s * 0.70f, b.left + s * 0.25f, cy, p);
                        break;
                    }
                    case IC_RIGHT: {
                        c.drawLine(b.left + s * 0.25f, cy, b.left + s * 0.74f, cy, p);
                        c.drawLine(b.left + s * 0.55f, b.top + s * 0.30f, b.left + s * 0.75f, cy, p);
                        c.drawLine(b.left + s * 0.55f, b.top + s * 0.70f, b.left + s * 0.75f, cy, p);
                        break;
                    }
                    case IC_FOLDER_OUT: {
                        c.drawRoundRect(new android.graphics.RectF(
                                b.left + s * 0.16f, b.top + s * 0.26f,
                                b.left + s * 0.84f, b.top + s * 0.80f), s * 0.12f, s * 0.12f, p);
                        c.drawLine(cx, b.top + s * 0.58f, cx, b.top + s * 0.16f, p);
                        c.drawLine(cx - s * 0.14f, b.top + s * 0.30f, cx, b.top + s * 0.15f, p);
                        c.drawLine(cx + s * 0.14f, b.top + s * 0.30f, cx, b.top + s * 0.15f, p);
                        break;
                    }
                    case IC_TRASH: {
                        c.drawLine(b.left + s * 0.18f, b.top + s * 0.28f, b.left + s * 0.82f, b.top + s * 0.28f, p);
                        c.drawLine(b.left + s * 0.38f, b.top + s * 0.18f, b.left + s * 0.62f, b.top + s * 0.18f, p);
                        c.drawRoundRect(new android.graphics.RectF(
                                b.left + s * 0.26f, b.top + s * 0.28f,
                                b.left + s * 0.74f, b.top + s * 0.84f), s * 0.10f, s * 0.10f, p);
                        c.drawLine(b.left + s * 0.42f, b.top + s * 0.44f, b.left + s * 0.42f, b.top + s * 0.68f, p);
                        c.drawLine(b.left + s * 0.58f, b.top + s * 0.44f, b.left + s * 0.58f, b.top + s * 0.68f, p);
                        break;
                    }
                    case IC_MORE: {
                        p.setStyle(android.graphics.Paint.Style.FILL);
                        float r = Math.max(2f, s * 0.08f);
                        c.drawCircle(cx, b.top + s * 0.26f, r, p);
                        c.drawCircle(cx, cy, r, p);
                        c.drawCircle(cx, b.top + s * 0.74f, r, p);
                        break;
                    }
                    case IC_PALETTE: {
                        c.drawCircle(cx, cy, s * 0.36f, p);
                        p.setStyle(android.graphics.Paint.Style.FILL);
                        float r = s * 0.065f;
                        c.drawCircle(cx - s * 0.14f, cy - s * 0.10f, r, p);
                        c.drawCircle(cx + s * 0.02f, cy - s * 0.16f, r, p);
                        c.drawCircle(cx + s * 0.15f, cy - s * 0.04f, r, p);
                        c.drawCircle(cx - s * 0.10f, cy + s * 0.12f, r, p);
                        break;
                    }
                    case IC_CIRCLE_PLUS: {
                        c.drawCircle(cx, cy, s * 0.40f, p);
                        float rp = s * 0.20f;
                        c.drawLine(cx - rp, cy, cx + rp, cy, p);
                        c.drawLine(cx, cy - rp, cx, cy + rp, p);
                        break;
                    }
                    case IC_RESET: {
                        android.graphics.RectF oval = new android.graphics.RectF(
                                cx - s * 0.33f, cy - s * 0.33f, cx + s * 0.33f, cy + s * 0.33f);
                        c.drawArc(oval, -50f, 290f, false, p);
                        float ax = cx - s * 0.15f;
                        float ay = cy - s * 0.30f;
                        c.drawLine(ax, ay, ax - s * 0.14f, ay + s * 0.02f, p);
                        c.drawLine(ax, ay, ax + s * 0.03f, ay - s * 0.14f, p);
                        break;
                    }
                    case IC_WALLPAPER: {
                        // One UI rounded squircle photo/wallpaper frame with mountain ridge + sun
                        float l = b.left + s * 0.14f;
                        float t = b.top + s * 0.16f;
                        float r = b.left + s * 0.86f;
                        float bt = b.top + s * 0.84f;
                        float rad = s * 0.18f;
                        c.drawRoundRect(new android.graphics.RectF(l, t, r, bt), rad, rad, p);
                        // Sun circle in upper right
                        c.drawCircle(b.left + s * 0.67f, b.top + s * 0.36f, s * 0.065f, p);
                        // Smooth mountain ridge
                        android.graphics.Path mtn = new android.graphics.Path();
                        mtn.moveTo(l + s * 0.04f, bt - s * 0.10f);
                        mtn.lineTo(b.left + s * 0.38f, b.top + s * 0.48f);
                        mtn.lineTo(b.left + s * 0.54f, b.top + s * 0.64f);
                        mtn.lineTo(b.left + s * 0.66f, b.top + s * 0.54f);
                        mtn.lineTo(r - s * 0.04f, bt - s * 0.10f);
                        c.drawPath(mtn, p);
                        break;
                    }
                }
            }
            @Override public void setAlpha(int alpha) {}
            @Override public void setColorFilter(android.graphics.ColorFilter cf) {}
            @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
        };
    }

    private FrameLayout createRoundIconBtn(Context ctx, int iconType, int bgColor, int iconColor, int sizeDp) {
        FrameLayout box = new FrameLayout(ctx);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(bgColor);
        box.setBackground(bg);
        ImageView iv = new ImageView(ctx);
        iv.setImageDrawable(createOneUiIconDrawable(iconType, iconColor));
        int icSz = dp(Math.round(sizeDp * 0.56f));
        box.addView(iv, new LayoutParams(icSz, icSz, Gravity.CENTER));
        return box;
    }

    private android.graphics.drawable.Drawable createFolderColorCircleDrawable(final int folderColor, final boolean night, final int contrastBgColor) {
        return new android.graphics.drawable.Drawable() {
            private final android.graphics.Paint p = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
            @Override
            public void draw(android.graphics.Canvas c) {
                android.graphics.Rect b = getBounds();
                float w = b.width();
                float h = b.height();
                if (w <= 0 || h <= 0) return;
                float cx = b.left + w * 0.5f;
                float cy = b.top + h * 0.5f;
                float s = Math.min(w, h);
                float stroke = Math.max(2f, s * 0.095f);

                float bgLum = colorLuminance(contrastBgColor);
                int ringColor;

                p.reset();
                p.setAntiAlias(true);

                if (folderColor != 0) {
                    int fillAlpha = Color.alpha(folderColor);
                    int drawFill = Color.argb(fillAlpha, Color.red(folderColor), Color.green(folderColor), Color.blue(folderColor));
                    int blendedForLum = blendColor(contrastBgColor, 0xFF000000 | (folderColor & 0x00FFFFFF), fillAlpha / 255f);
                    float fillLum = colorLuminance(blendedForLum);
                    if (fillLum > 0.58f) {
                        ringColor = 0xE614161D;
                    } else if (fillLum < 0.32f) {
                        ringColor = 0xF2FFFFFF;
                    } else {
                        ringColor = (bgLum < 0.50f) ? 0xF0FFFFFF : 0xE014161D;
                    }
                    p.setStyle(android.graphics.Paint.Style.FILL);
                    p.setColor(drawFill);
                    c.drawCircle(cx, cy, s * 0.38f, p);
                } else {
                    // Default / no custom color: transparent inside, clean contrasting ring only
                    ringColor = (bgLum < 0.50f) ? 0xF2FFFFFF : 0xE614161D;
                }

                p.setStyle(android.graphics.Paint.Style.STROKE);
                p.setStrokeWidth(stroke);
                p.setColor(ringColor);
                c.drawCircle(cx, cy, s * 0.40f, p);
            }
            @Override public void setAlpha(int alpha) {}
            @Override public void setColorFilter(android.graphics.ColorFilter cf) {}
            @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
        };
    }

    private void showOneUiActionSheet(Context ctx, String headerTitle, int[] iconTypes, String[] labels, boolean[] danger, final java.util.function.IntConsumer onPick) {
        showOneUiActionSheet(ctx, headerTitle, iconTypes, null, labels, danger, onPick);
    }

    private void showOneUiActionSheet(Context ctx, String headerTitle, int[] iconTypes, android.graphics.drawable.Drawable[] customIcons, String[] labels, boolean[] danger, final java.util.function.IntConsumer onPick) {
        boolean night = isNightUi(ctx);
        final LinearLayout card = createGlassCardContainer(ctx, 26, 0);
        card.setPadding(dp(10), dp(10), dp(10), dp(10));

        int textPrimary = night ? Color.WHITE : 0xFF14161D;
        int textMuted = night ? 0xCCFFFFFF : 0xAA14161D;
        int accentIcon = night ? 0xFF93C5FD : 0xFF0381FE;
        int dangerCol = night ? 0xFFFF7A7A : 0xFFE53935;
        int divCol = night ? 0x16FFFFFF : 0x14000000;

        if (headerTitle != null && !headerTitle.isEmpty()) {
            TextView hTv = new TextView(ctx);
            hTv.setText(headerTitle);
            hTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
            hTv.setTypeface(Typeface.DEFAULT_BOLD);
            hTv.setTextColor(textMuted);
            hTv.setPadding(dp(14), dp(8), dp(14), dp(10));
            card.addView(hTv);

            View div = new View(ctx);
            div.setBackgroundColor(divCol);
            card.addView(div, new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, dp(1)));
        }

        final android.app.Dialog[] dlgRef = new android.app.Dialog[1];
        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            if (i > 0) {
                View sep = new View(ctx);
                sep.setBackgroundColor(divCol);
                LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, dp(1));
                sLp.leftMargin = dp(14);
                sLp.rightMargin = dp(14);
                card.addView(sep, sLp);
            }
            LinearLayout row = new LinearLayout(ctx);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(14), dp(14), dp(14), dp(14));

            boolean isDanger = danger != null && i < danger.length && danger[i];
            int color = isDanger ? dangerCol : textPrimary;

            android.graphics.drawable.Drawable customD = (customIcons != null && i < customIcons.length) ? customIcons[i] : null;
            if (customD != null) {
                ImageView ic = new ImageView(ctx);
                ic.setImageDrawable(customD);
                LinearLayout.LayoutParams icLp = new LinearLayout.LayoutParams(dp(22), dp(22));
                icLp.rightMargin = dp(14);
                row.addView(ic, icLp);
            } else if (iconTypes != null && i < iconTypes.length && iconTypes[i] > 0) {
                ImageView ic = new ImageView(ctx);
                ic.setImageDrawable(createOneUiIconDrawable(iconTypes[i], isDanger ? dangerCol : accentIcon));
                LinearLayout.LayoutParams icLp = new LinearLayout.LayoutParams(dp(22), dp(22));
                icLp.rightMargin = dp(14);
                row.addView(ic, icLp);
            }

            TextView tv = new TextView(ctx);
            tv.setText(labels[i]);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
            tv.setTextColor(color);
            row.addView(tv, new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));

            row.setOnClickListener(v -> {
                onPick.accept(idx);
                if (dlgRef[0] != null) dlgRef[0].dismiss();
            });
            card.addView(row);
        }

        dlgRef[0] = showOneUiGlassDialog(ctx, card, 320, true);
    }

    private void showShortcutDialog(final int editIdx) {
        Context ctx = getContext();
        if (ctx == null) return;
        boolean night = isNightUi(ctx);
        boolean ru = SBrowserXStrings.getAppLang().startsWith("ru");
        int textPrimary = night ? Color.WHITE : 0xFF14161D;
        int accentBlue = night ? 0xFF3B82F6 : 0xFF0381FE;
        int softAccentBg = night ? 0x2260A5FA : 0x1A0381FE;
        int softAccentText = night ? 0xFF93C5FD : 0xFF0381FE;
        int pillBg = night ? 0x20FFFFFF : 0x12000000;
        int pillDisabledBg = night ? 0x0FFFFFFF : 0x08000000;
        int pillDisabledTxt = night ? 0x44FFFFFF : 0x44000000;
        int dangerBg = night ? 0x28FF5252 : 0x1AE53935;
        int dangerTxt = night ? 0xFFFF7A7A : 0xFFE53935;

        final LinearLayout card = createGlassCardContainer(ctx, 28, 0);
        card.setPadding(dp(20), dp(18), dp(20), dp(18));
        final android.app.Dialog[] dlgRef = new android.app.Dialog[1];

        LinearLayout header = new LinearLayout(ctx);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(2), 0, 0, dp(14));

        TextView titleTv = new TextView(ctx);
        titleTv.setText(editIdx >= 0 ? (ru ? "Изменить ярлык" : "Edit shortcut") : SBrowserXStrings.get("sp_add_site"));
        titleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18.5f);
        titleTv.setTypeface(Typeface.DEFAULT_BOLD);
        titleTv.setTextColor(textPrimary);
        header.addView(titleTv, new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));

        if (editIdx >= 0) {
            FrameLayout btnDel = createRoundIconBtn(ctx, IC_TRASH, dangerBg, dangerTxt, 36);
            btnDel.setOnClickListener(v -> {
                try {
                    JSONArray oldArr = new JSONArray(SBrowserXPrefs.getStartPageShortcutsJson(ctx));
                    JSONArray newArr = new JSONArray();
                    for (int i = 0; i < oldArr.length(); i++) {
                        if (i != editIdx) {
                            newArr.put(oldArr.get(i));
                        } else {
                            JSONObject delObj = oldArr.optJSONObject(i);
                            if (delObj != null) {
                                SBrowserXStartPageServer.invalidateFaviconForHost(ctx, extractHost(delObj.optString("url", "")));
                            }
                        }
                    }
                    SBrowserXPrefs.setStartPageShortcutsJson(ctx, newArr.toString());
                    refreshAllAttachedViews();
                } catch (Throwable ignored) {}
                dismissWithAnim(dlgRef[0], card);
            });
            header.addView(btnDel, new LinearLayout.LayoutParams(dp(36), dp(36)));
        }
        card.addView(header);

        final EditText inName = createOneUiPillInput(ctx, ru ? "Название" : "Title", 0);
        final EditText inUrl = createOneUiPillInput(ctx, "https://example.com",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);

        if (editIdx >= 0 && mShortcuts != null && editIdx < mShortcuts.length()) {
            JSONObject cur = mShortcuts.optJSONObject(editIdx);
            if (cur != null) {
                inName.setText(cur.optString("title", ""));
                inUrl.setText(cur.optString("url", ""));
            }
        }

        card.addView(inName, new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams urlLp = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        urlLp.topMargin = dp(10);
        card.addView(inUrl, urlLp);

        if (editIdx >= 0 && mShortcuts != null && mShortcuts.length() > 1) {
            LinearLayout moveRow = new LinearLayout(ctx);
            moveRow.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams mrLp = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
            mrLp.topMargin = dp(12);
            moveRow.setLayoutParams(mrLp);

            boolean canLeft = editIdx > 0;
            TextView btnLeft = createOneUiPillButton(ctx, SBrowserXStrings.get("sp_move_left"),
                    canLeft ? pillBg : pillDisabledBg, canLeft ? softAccentText : pillDisabledTxt, false);
            btnLeft.setEnabled(canLeft);
            if (canLeft) {
                btnLeft.setOnClickListener(v -> {
                    swapShortcuts(ctx, editIdx, editIdx - 1);
                    dismissWithAnim(dlgRef[0], card);
                });
            }
            LinearLayout.LayoutParams lLp = new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
            lLp.rightMargin = dp(6);
            moveRow.addView(btnLeft, lLp);

            boolean canRight = editIdx < mShortcuts.length() - 1;
            TextView btnRight = createOneUiPillButton(ctx, SBrowserXStrings.get("sp_move_right"),
                    canRight ? pillBg : pillDisabledBg, canRight ? softAccentText : pillDisabledTxt, false);
            btnRight.setEnabled(canRight);
            if (canRight) {
                btnRight.setOnClickListener(v -> {
                    swapShortcuts(ctx, editIdx, editIdx + 1);
                    dismissWithAnim(dlgRef[0], card);
                });
            }
            LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
            rLp.leftMargin = dp(6);
            moveRow.addView(btnRight, rLp);
            card.addView(moveRow);
        }

        if (editIdx >= 0) {
            TextView btnMoveFolder = createOneUiPillButton(ctx, SBrowserXStrings.get("sp_move_to_folder"),
                    softAccentBg, softAccentText, false);
            btnMoveFolder.setOnClickListener(v -> {
                showMoveToFolderDialog(editIdx);
                if (dlgRef[0] != null) dlgRef[0].dismiss();
            });
            LinearLayout.LayoutParams mfLp = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
            mfLp.topMargin = dp(10);
            card.addView(btnMoveFolder, mfLp);
        }

        LinearLayout btnBar = new LinearLayout(ctx);
        btnBar.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams bbLp = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        bbLp.topMargin = dp(16);
        btnBar.setLayoutParams(bbLp);

        TextView btnCancel = createOneUiPillButton(ctx, ru ? "Отмена" : "Cancel", pillBg, textPrimary, false);
        btnCancel.setOnClickListener(v -> dismissWithAnim(dlgRef[0], card));
        LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
        cLp.rightMargin = dp(6);
        btnBar.addView(btnCancel, cLp);

        TextView btnSave = createOneUiPillButton(ctx, ru ? "Сохранить" : "Save", accentBlue, Color.WHITE, true);
        btnSave.setOnClickListener(v -> {
            String u = inUrl.getText().toString().trim();
            String n = inName.getText().toString().trim();
            if (u.isEmpty()) return;
            if (!u.startsWith("http://") && !u.startsWith("https://")) u = "https://" + u;
            if (n.isEmpty()) {
                n = extractHost(u);
                if (n.isEmpty()) n = u;
            }
            try {
                JSONArray arr = new JSONArray(SBrowserXPrefs.getStartPageShortcutsJson(ctx));
                JSONObject obj = new JSONObject();
                obj.put("title", n);
                obj.put("url", u);
                if (editIdx >= 0 && editIdx < arr.length()) arr.put(editIdx, obj);
                else arr.put(obj);
                SBrowserXStartPageServer.invalidateFaviconForHost(ctx, extractHost(u));
                SBrowserXPrefs.setStartPageShortcutsJson(ctx, arr.toString());
                refreshAllAttachedViews();
            } catch (Throwable ignored) {}
            dismissWithAnim(dlgRef[0], card);
        });
        LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
        sLp.leftMargin = dp(6);
        btnBar.addView(btnSave, sLp);

        card.addView(btnBar);
        dlgRef[0] = showOneUiGlassDialog(ctx, card, 350, true);
    }

    private static boolean isFolderItem(JSONObject item) {
        return item != null && "folder".equals(item.optString("type", ""));
    }

    private void showAddMenuDialog(final boolean includeSettings) {
        Context ctx = getContext();
        if (ctx == null) return;
        if (includeSettings) {
            showOneUiActionSheet(ctx, null,
                    new int[] { IC_PLUS, IC_FOLDER, IC_WALLPAPER, IC_SETTINGS },
                    new String[] {
                            SBrowserXStrings.get("sp_add_site"),
                            SBrowserXStrings.get("sp_create_folder"),
                            SBrowserXStrings.get("sp_change_online_wp"),
                            SBrowserXStrings.get(SBrowserXStrings.SP_TITLE)
                    },
                    null,
                    which -> {
                        if (which == 0) showShortcutDialog(-1);
                        else if (which == 1) showCreateOrRenameFolderDialog(-1, -1);
                        else if (which == 2) changeOnlineWallpaperFromMenu(ctx);
                        else openStartPageSettings();
                    });
        } else {
            showOneUiActionSheet(ctx, null,
                    new int[] { IC_PLUS, IC_FOLDER },
                    new String[] {
                            SBrowserXStrings.get("sp_add_site"),
                            SBrowserXStrings.get("sp_create_folder")
                    },
                    null,
                    which -> {
                        if (which == 0) showShortcutDialog(-1);
                        else showCreateOrRenameFolderDialog(-1, -1);
                    });
        }
    }

    private void changeOnlineWallpaperFromMenu(Context ctx) {
        if (ctx == null) return;
        SBrowserXWallpaperPickerDialog.show(ctx, () -> {
            invalidateWallpaperBitmapCache();
            refreshAllAttachedViews();
        });
    }

    private void loadFaviconInto(Context ctx, String host, final ImageView iv, final View fallback) {
        if (host == null || host.isEmpty()) return;
        Bitmap cached = sFaviconBitmapCache.get(host);
        if (cached != null && !cached.isRecycled()) {
            iv.setImageBitmap(cached);
            iv.setVisibility(View.VISIBLE);
            if (fallback != null) fallback.setVisibility(View.GONE);
            return;
        }
        final Context appCtx = ctx.getApplicationContext();
        sBgExecutor.execute(() -> {
            byte[] iconBytes = SBrowserXStartPageServer.loadOrFetchFaviconPublic(appCtx, host);
            if (iconBytes != null && iconBytes.length > 32) {
                Bitmap rawBmp = BitmapFactory.decodeByteArray(iconBytes, 0, iconBytes.length);
                if (rawBmp != null) {
                    final Bitmap bmp = SBrowserXStartPageServer.enhanceSmallFaviconIfNeeded(rawBmp);
                    if (rawBmp.getWidth() >= 16 || rawBmp.getHeight() >= 16) {
                        if (sFaviconBitmapCache.size() >= 64) {
                            sFaviconBitmapCache.clear();
                            sFaviconOrigMaxDim.clear();
                        }
                        sFaviconBitmapCache.put(host, bmp);
                        sFaviconOrigMaxDim.put(host, Math.max(rawBmp.getWidth(), rawBmp.getHeight()));
                    }
                    if (bmp != rawBmp && !rawBmp.isRecycled()) rawBmp.recycle();
                    sMainHandler.post(() -> {
                        iv.setImageBitmap(bmp);
                        iv.setVisibility(View.VISIBLE);
                        if (fallback != null) fallback.setVisibility(View.GONE);
                    });
                }
            }
        });
    }

    private View createFolderTile(Context ctx, JSONObject folder, final int folderIdx, final boolean hideLabels, final int tileSize, final int glassOpacity) {
        final String title = folder != null ? folder.optString("title", "Folder") : "Folder";
        final JSONArray items = folder != null ? folder.optJSONArray("items") : null;
        final int folderColor = parseFolderColor(folder);
        int itemCount = items != null ? items.length() : 0;

        LinearLayout tile = new LinearLayout(ctx);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setGravity(Gravity.CENTER_HORIZONTAL);
        tile.setPadding(dp(4), dp(2), dp(4), dp(2));

        int boxSize = dp(tileSize);
        FrameLayout iconBox = new FrameLayout(ctx);
        iconBox.setLayoutParams(new LinearLayout.LayoutParams(boxSize, boxSize));
        GradientDrawable boxBg = new GradientDrawable();
        boxBg.setCornerRadius(Math.round(boxSize * 0.31f));
        int alphaFull = Math.max(36, Math.min(230, Math.round(glassOpacity * 2.55f)));
        int strokeAlpha = Math.min(80, Math.max(28, Math.round(glassOpacity * 0.70f)));
        int baseTile = Color.argb(alphaFull, 0x1A, 0x1D, 0x28);
        int strokeCol = Color.argb(strokeAlpha, 0xFF, 0xFF, 0xFF);
        if (folderColor != 0) {
            int fAlpha = Math.max(36, Color.alpha(folderColor));
            baseTile = Color.argb(fAlpha, Color.red(folderColor), Color.green(folderColor), Color.blue(folderColor));
            boolean darkFg = (fAlpha >= 105 && colorLuminance(folderColor) > 0.58f);
            strokeCol = darkFg ? 0x33000000 : 0x44FFFFFF;
        }
        boxBg.setColor(baseTile);
        boxBg.setStroke(dp(1), strokeCol);
        iconBox.setBackground(boxBg);
        iconBox.setClipToOutline(true);

        if (itemCount == 0) {
            ImageView emptyIcon = new ImageView(ctx);
            int emptyCol = 0xCC93C5FD;
            if (folderColor != 0) {
                int fAlpha = Math.max(36, Color.alpha(folderColor));
                emptyCol = (fAlpha >= 105 && colorLuminance(folderColor) > 0.58f) ? 0xCC14161D : 0xEEFFFFFF;
            }
            emptyIcon.setImageDrawable(createOneUiIconDrawable(IC_FOLDER, emptyCol));
            int icSz = Math.max(dp(24), Math.round(boxSize * 0.48f));
            iconBox.addView(emptyIcon, new LayoutParams(icSz, icSz, Gravity.CENTER));
        } else {
            LinearLayout miniGrid = new LinearLayout(ctx);
            miniGrid.setOrientation(LinearLayout.VERTICAL);
            miniGrid.setGravity(Gravity.CENTER);
            int pad = Math.max(dp(6), Math.round(boxSize * 0.14f));
            miniGrid.setPadding(pad, pad, pad, pad);
            int gap = Math.max(dp(3), Math.round(boxSize * 0.06f));
            int cellSize = Math.max(dp(14), (boxSize - pad * 2 - gap) / 2);

            for (int r = 0; r < 2; r++) {
                LinearLayout row = new LinearLayout(ctx);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER);
                LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(
                        LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
                if (r > 0) rLp.topMargin = gap;
                row.setLayoutParams(rLp);

                for (int c = 0; c < 2; c++) {
                    int k = r * 2 + c;
                    FrameLayout cell = new FrameLayout(ctx);
                    LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(cellSize, cellSize);
                    if (c > 0) cLp.leftMargin = gap;
                    cell.setLayoutParams(cLp);

                    if (k < itemCount) {
                        JSONObject ch = items.optJSONObject(k);
                        String u = ch != null ? ch.optString("url", "") : "";
                        String h = extractHost(u);
                        String t = ch != null ? ch.optString("title", h) : "";
                        String chLetter = (t != null && !t.isEmpty()) ? t.substring(0, 1).toUpperCase(Locale.US) : "?";

                        GradientDrawable cBg = new GradientDrawable();
                        cBg.setCornerRadius(Math.round(cellSize * 0.28f));
                        cBg.setColor(0x552A3142);
                        cell.setBackground(cBg);
                        cell.setClipToOutline(true);

                        TextView fb = new TextView(ctx);
                        fb.setText(chLetter);
                        fb.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9f);
                        fb.setTypeface(Typeface.DEFAULT_BOLD);
                        fb.setTextColor(0xFF93C5FD);
                        fb.setGravity(Gravity.CENTER);
                        cell.addView(fb, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));

                        ImageView iv = new ImageView(ctx);
                        int ivSz = Math.max(dp(10), Math.round(cellSize * 0.72f));
                        iv.setLayoutParams(new LayoutParams(ivSz, ivSz, Gravity.CENTER));
                        iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                        applyRoundedFaviconOutline(iv, 0.28f);
                        iv.setVisibility(View.GONE);
                        cell.addView(iv);
                        loadFaviconInto(ctx, h, iv, fb);
                    }
                    row.addView(cell);
                }
                miniGrid.addView(row);
            }
            iconBox.addView(miniGrid, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        }

        tile.addView(iconBox);

        TextView label = new TextView(ctx);
        label.setText(title);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        label.setTextColor(0xFFF5F5F7);
        label.setSingleLine(false);
        label.setMaxLines(2);
        label.setEllipsize(TextUtils.TruncateAt.END);
        label.setGravity(Gravity.CENTER_HORIZONTAL);
        label.setLineSpacing(0f, 1.08f);
        label.setShadowLayer(4f, 0f, 1f, 0xC0000000);
        LinearLayout.LayoutParams lblLp = new LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        lblLp.topMargin = dp(6);
        label.setLayoutParams(lblLp);
        if (hideLabels) label.setVisibility(View.GONE);
        tile.addView(label);

        attachTileDragAndPress(tile, folderIdx, () -> showFolderDialog(folderIdx), () -> showFolderOptionsDialog(folderIdx));
        return tile;
    }

    private void showFolderDialog(final int folderIdx) {
        Context ctx = getContext();
        if (ctx == null || mShortcuts == null || folderIdx < 0 || folderIdx >= mShortcuts.length()) return;
        JSONObject folder = mShortcuts.optJSONObject(folderIdx);
        if (!isFolderItem(folder)) return;

        dismissFolderOverlay(false);
        mOpenFolderIdx = folderIdx;

        boolean night = isNightUi(ctx);
        int folderColor = parseFolderColor(folder);
        int fgColor = resolveFolderForegroundColor(folderColor, night);
        boolean fgLight = (fgColor == Color.WHITE);
        int tileBg = fgLight ? 0x441B2030 : 0x16000000;
        int tileStroke = fgLight ? 0x28FFFFFF : 0x1C000000;
        int cardBgContrast = (folderColor != 0)
                ? blendColor(night ? 0xFF171A24 : 0xFFFAFAFC, 0xFF000000 | (folderColor & 0x00FFFFFF), Math.max(0.25f, Color.alpha(folderColor) / 255f))
                : (night ? 0xFF171A24 : 0xFFFAFAFC);

        final String folderTitle = folder.optString("title", "Folder");

        setBackdropBlur(true);
        // Full-screen dimmed backdrop inside SBrowserXNativeStartPageView (Layer 3)
        final FrameLayout overlay = new FrameLayout(ctx);
        overlay.setBackgroundColor(0x88000000);
        overlay.setClickable(true);
        overlay.setFocusable(true);
        overlay.setLayoutParams(new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        overlay.setOnClickListener(v -> dismissFolderOverlay(true));

        final LinearLayout root = createGlassCardContainer(ctx, 30, folderColor);
        root.setPadding(dp(20), dp(20), dp(20), dp(24));
        root.setClickable(true);

        int screenW = ctx.getResources().getDisplayMetrics().widthPixels;
        int cardW = Math.min(dp(404), Math.max(dp(280), screenW - dp(24)));
        LayoutParams cardLp = new LayoutParams(cardW, LayoutParams.WRAP_CONTENT, Gravity.CENTER);
        root.setLayoutParams(cardLp);
        overlay.addView(root);

        LinearLayout header = new LinearLayout(ctx);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(6), 0, dp(2), dp(16));

        TextView titleTv = new TextView(ctx);
        titleTv.setText(folderTitle);
        titleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
        titleTv.setTypeface(Typeface.DEFAULT_BOLD);
        titleTv.setTextColor(fgColor);
        titleTv.setSingleLine(true);
        titleTv.setEllipsize(TextUtils.TruncateAt.END);
        titleTv.setOnClickListener(v -> {
            dismissFolderOverlay(false);
            showCreateOrRenameFolderDialog(folderIdx, -1);
        });
        header.addView(titleTv, new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));

        // 1. One UI Launcher circle-plus button
        FrameLayout btnAdd = new FrameLayout(ctx);
        ImageView addIv = new ImageView(ctx);
        addIv.setImageDrawable(createOneUiIconDrawable(IC_CIRCLE_PLUS, fgColor));
        btnAdd.addView(addIv, new LayoutParams(dp(24), dp(24), Gravity.CENTER));
        LinearLayout.LayoutParams addLp = new LinearLayout.LayoutParams(dp(36), dp(36));
        addLp.rightMargin = dp(4);
        btnAdd.setOnClickListener(v -> {
            dismissFolderOverlay(false);
            showFolderItemDialog(folderIdx, -1);
        });
        header.addView(btnAdd, addLp);

        // 2. One UI Launcher folder color circle button
        FrameLayout btnColor = new FrameLayout(ctx);
        ImageView colIv = new ImageView(ctx);
        colIv.setImageDrawable(createFolderColorCircleDrawable(folderColor, night, cardBgContrast));
        btnColor.addView(colIv, new LayoutParams(dp(24), dp(24), Gravity.CENTER));
        LinearLayout.LayoutParams colLp = new LinearLayout.LayoutParams(dp(36), dp(36));
        colLp.rightMargin = dp(2);
        btnColor.setOnClickListener(v -> {
            dismissFolderOverlay(false);
            showFolderColorPickerDialog(folderIdx, true);
        });
        header.addView(btnColor, colLp);

        // 3. Three dots menu button
        FrameLayout btnMore = new FrameLayout(ctx);
        ImageView moreIv = new ImageView(ctx);
        moreIv.setImageDrawable(createOneUiIconDrawable(IC_MORE, fgColor));
        btnMore.addView(moreIv, new LayoutParams(dp(22), dp(22), Gravity.CENTER));
        LinearLayout.LayoutParams moreLp = new LinearLayout.LayoutParams(dp(32), dp(36));
        btnMore.setOnClickListener(v -> {
            dismissFolderOverlay(false);
            showFolderOptionsDialog(folderIdx);
        });
        header.addView(btnMore, moreLp);
        root.addView(header);

        final ScrollView scroll = new ScrollView(ctx);
        scroll.setVerticalScrollBarEnabled(false);
        final LinearLayout gridBox = new LinearLayout(ctx);
        gridBox.setOrientation(LinearLayout.VERTICAL);
        gridBox.setMinimumHeight(dp(180));

        final int fTouchSlop = android.view.ViewConfiguration.get(ctx).getScaledTouchSlop();
        final int fDragSlop = Math.max(dp(10), fTouchSlop);
        final long fLongDelay = android.view.ViewConfiguration.getLongPressTimeout();

        mRebuildOpenFolderGrid = () -> {
            gridBox.removeAllViews();
            mOpenFolderCells.clear();
            JSONObject curFolder = (mShortcuts != null && mOpenFolderIdx >= 0 && mOpenFolderIdx < mShortcuts.length())
                    ? mShortcuts.optJSONObject(mOpenFolderIdx) : null;
            JSONArray curItems = curFolder != null ? curFolder.optJSONArray("items") : null;
            int curCount = curItems != null ? curItems.length() : 0;
            if (curCount == 0) {
                TextView empty = new TextView(ctx);
                empty.setText("+ " + SBrowserXStrings.get("sp_add_site"));
                empty.setTextColor(fgLight ? 0xCCFFFFFF : 0xFF0381FE);
                empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
                empty.setGravity(Gravity.CENTER);
                empty.setPadding(dp(12), dp(36), dp(12), dp(36));
                empty.setOnClickListener(v -> {
                    int fi = mOpenFolderIdx;
                    dismissFolderOverlay(false);
                    if (fi >= 0) showFolderItemDialog(fi, -1);
                });
                gridBox.addView(empty);
                return;
            }
            int cols = 4;
            int tileSize = Math.min(58, Math.max(50, SBrowserXPrefs.getStartPageTileSize(ctx)));
            int rows = (curCount + cols - 1) / cols;
            for (int r = 0; r < rows; r++) {
                LinearLayout row = new LinearLayout(ctx);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.TOP);
                LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(
                        LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
                if (r > 0) rLp.topMargin = dp(16);
                row.setLayoutParams(rLp);

                for (int c = 0; c < cols; c++) {
                    final int itemIdx = r * cols + c;
                    if (itemIdx < curCount) {
                        JSONObject ch = curItems.optJSONObject(itemIdx);
                        final String u = ch != null ? ch.optString("url", "") : "";
                        final String h = extractHost(u);
                        final String t = (ch != null && !ch.optString("title", "").isEmpty())
                                ? ch.optString("title") : (!h.isEmpty() ? h : u);
                        final String letter = t.isEmpty() ? "?" : t.substring(0, 1).toUpperCase(Locale.US);

                        LinearLayout cell = new LinearLayout(ctx);
                        cell.setOrientation(LinearLayout.VERTICAL);
                        cell.setGravity(Gravity.CENTER_HORIZONTAL);
                        cell.setPadding(dp(3), dp(2), dp(3), dp(2));

                        int boxPx = dp(tileSize);
                        FrameLayout ib = new FrameLayout(ctx);
                        ib.setLayoutParams(new LinearLayout.LayoutParams(boxPx, boxPx));
                        GradientDrawable ibBg = new GradientDrawable();
                        ibBg.setCornerRadius(Math.round(boxPx * 0.31f));
                        ibBg.setColor(tileBg);
                        ibBg.setStroke(dp(1), tileStroke);
                        ib.setBackground(ibBg);
                        ib.setClipToOutline(true);

                        TextView fb = new TextView(ctx);
                        fb.setText(letter);
                        fb.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19f);
                        fb.setTypeface(Typeface.DEFAULT_BOLD);
                        fb.setTextColor(fgLight ? 0xFF93C5FD : 0xFF0381FE);
                        fb.setGravity(Gravity.CENTER);
                        ib.addView(fb, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));

                        ImageView iv = new ImageView(ctx);
                        int inner = Math.max(dp(22), Math.round(boxPx * 0.56f));
                        iv.setLayoutParams(new LayoutParams(inner, inner, Gravity.CENTER));
                        iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                        applyRoundedFaviconOutline(iv, 0.28f);
                        iv.setVisibility(View.GONE);
                        ib.addView(iv);
                        loadFaviconInto(ctx, h, iv, fb);
                        cell.addView(ib);

                        TextView lbl = new TextView(ctx);
                        lbl.setText(t);
                        lbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
                        lbl.setTextColor(fgColor);
                        lbl.setMaxLines(2);
                        lbl.setEllipsize(TextUtils.TruncateAt.END);
                        lbl.setGravity(Gravity.CENTER_HORIZONTAL);
                        LinearLayout.LayoutParams lLp = new LinearLayout.LayoutParams(
                                LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
                        lLp.topMargin = dp(5);
                        cell.addView(lbl, lLp);

                        if (mDragActive && mDragMode == DRAG_FOLDER && itemIdx == mDragFolderItemIdx) {
                            cell.setAlpha(0.18f);
                        }

                        final float[] cDown = new float[2];
                        final boolean[] cArmed = new boolean[] { false };
                        final boolean[] cMoved = new boolean[] { false };
                        final Runnable cArmRun = () -> {
                            if (cMoved[0] || !cell.isAttachedToWindow()) return;
                            cArmed[0] = true;
                            cell.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
                            cell.animate().scaleX(1.08f).scaleY(1.08f).setDuration(110).start();
                            scroll.requestDisallowInterceptTouchEvent(true);
                        };
                        cell.setOnTouchListener((v, ev) -> {
                            int act = ev.getActionMasked();
                            if (act == android.view.MotionEvent.ACTION_DOWN) {
                                cDown[0] = ev.getRawX();
                                cDown[1] = ev.getRawY();
                                cArmed[0] = false;
                                cMoved[0] = false;
                                sMainHandler.removeCallbacks(cArmRun);
                                sMainHandler.postDelayed(cArmRun, fLongDelay);
                                return true;
                            } else if (act == android.view.MotionEvent.ACTION_MOVE) {
                                float dist = (float) Math.hypot(ev.getRawX() - cDown[0], ev.getRawY() - cDown[1]);
                                if (!cArmed[0]) {
                                    if (dist > fTouchSlop) {
                                        cMoved[0] = true;
                                        sMainHandler.removeCallbacks(cArmRun);
                                        return false;
                                    }
                                    return true;
                                }
                                if (!mDragActive && dist >= fDragSlop) {
                                    startFolderItemDrag(v, mOpenFolderIdx, itemIdx, ev.getRawX(), ev.getRawY());
                                }
                                return true;
                            } else if (act == android.view.MotionEvent.ACTION_UP || act == android.view.MotionEvent.ACTION_CANCEL) {
                                sMainHandler.removeCallbacks(cArmRun);
                                scroll.requestDisallowInterceptTouchEvent(false);
                                v.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
                                if (mDragActive) return true;
                                if (cArmed[0]) {
                                    cArmed[0] = false;
                                    if (act == android.view.MotionEvent.ACTION_UP) {
                                        int fi = mOpenFolderIdx;
                                        dismissFolderOverlay(false);
                                        if (fi >= 0) showFolderItemDialog(fi, itemIdx);
                                    }
                                    return true;
                                }
                                if (act == android.view.MotionEvent.ACTION_UP && !cMoved[0]) {
                                    dismissFolderOverlay(true);
                                    navigateToUrl(u);
                                }
                                return true;
                            }
                            return false;
                        });

                        mOpenFolderCells.add(cell);
                        row.addView(cell, new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
                    } else {
                        View spacer = new View(ctx);
                        row.addView(spacer, new LinearLayout.LayoutParams(0, dp(1), 1f));
                    }
                }
                gridBox.addView(row);
            }
        };
        mRebuildOpenFolderGrid.run();

        int maxScrollH = Math.round(ctx.getResources().getDisplayMetrics().heightPixels * 0.56f);
        scroll.addView(gridBox);
        root.addView(scroll, new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        scroll.post(() -> {
            if (scroll.getHeight() > maxScrollH) {
                ViewGroup.LayoutParams lp = scroll.getLayoutParams();
                lp.height = maxScrollH;
                scroll.setLayoutParams(lp);
            }
        });

        mFolderOverlay = overlay;
        mFolderCard = root;
        addView(overlay);
        if (mDragGhostView != null) {
            mDragGhostView.bringToFront();
        }
        overlay.setAlpha(0f);
        root.setScaleX(0.90f);
        root.setScaleY(0.90f);
        overlay.animate().alpha(1f).setDuration(160).start();
        root.animate().scaleX(1f).scaleY(1f).setDuration(200)
                .setInterpolator(new android.view.animation.OvershootInterpolator(1.1f)).start();
    }

    // --- One UI Folder Color Picker (Swatches 11x10 + 2D Spectrum + Brightness + Opacity + Hex/RGB + Recent) ---
    private static final int[][] ONEUI_SWATCH_GRID = buildOneUiSwatchGrid();

    private static int[][] buildOneUiSwatchGrid() {
        int rows = 10;
        int cols = 11;
        int[][] g = new int[rows][cols];
        float[] hues = new float[] { 0f, 28f, 56f, 112f, 148f, 182f, 208f, 238f, 272f, 304f };
        float[] sats = new float[] { 0.24f, 0.44f, 0.68f, 0.88f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f };
        float[] vals = new float[] { 1.0f,  1.0f,  1.0f,  1.0f,  1.0f, 0.85f, 0.70f, 0.55f, 0.40f, 0.25f };
        float[] hsv = new float[3];
        for (int r = 0; r < rows; r++) {
            int gray = Math.round(255f * (1f - (r / (float) (rows - 1))));
            g[r][0] = Color.rgb(gray, gray, gray);
            for (int c = 1; c < cols; c++) {
                hsv[0] = hues[c - 1];
                hsv[1] = sats[r];
                hsv[2] = vals[r];
                g[r][c] = Color.HSVToColor(hsv);
            }
        }
        return g;
    }

    private static void drawCheckerboard(android.graphics.Canvas c, android.graphics.RectF rect, float cellPx, android.graphics.Paint p) {
        int cols = (int) Math.ceil(rect.width() / cellPx);
        int rows = (int) Math.ceil(rect.height() / cellPx);
        p.setStyle(android.graphics.Paint.Style.FILL);
        for (int r = 0; r < rows; r++) {
            for (int col = 0; col < cols; col++) {
                p.setColor(((r + col) & 1) == 0 ? 0xFF424652 : 0xFF2D303A);
                float l = rect.left + col * cellPx;
                float t = rect.top + r * cellPx;
                c.drawRect(l, t, Math.min(rect.right, l + cellPx), Math.min(rect.bottom, t + cellPx), p);
            }
        }
    }

    private void showFolderColorPickerDialog(final int folderIdx, final boolean reopenFolderOnDone) {
        final Context ctx = getContext();
        if (ctx == null || mShortcuts == null || folderIdx < 0 || folderIdx >= mShortcuts.length()) return;
        JSONObject folder = mShortcuts.optJSONObject(folderIdx);
        if (!isFolderItem(folder)) return;

        final boolean night = isNightUi(ctx);
        final int initialRaw = parseFolderColor(folder);
        final int initialColor = (initialRaw != 0) ? initialRaw : (night ? 0xE8171A24 : 0xF0FAFAFC);

        final float[] hsv = new float[3];
        Color.colorToHSV(initialColor, hsv);
        final int[] alphaRef = new int[] { Color.alpha(initialColor) };
        final int[] activeTabRef = new int[] { 0 }; // 0 = Swatches, 1 = Spectrum
        final int[] selRowCol = new int[] { -1, -1 };

        int textPrimary = night ? Color.WHITE : 0xFF14161D;
        int textSecondary = night ? 0x99FFFFFF : 0x8814161D;
        int tabActiveBg = night ? 0x26FFFFFF : 0x16000000;
        int tabActiveTxt = night ? 0xFFB8CEFF : 0xFF0381FE;
        int divCol = night ? 0x24FFFFFF : 0x1C000000;

        final LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setCornerRadius(dp(28));
        cardBg.setColor(night ? 0xF41E2028 : 0xF7FAFAFC);
        cardBg.setStroke(dp(1), night ? 0x2AFFFFFF : 0xCCFFFFFF);
        card.setBackground(cardBg);
        card.setElevation(dp(16));
        card.setPadding(dp(18), dp(16), dp(18), dp(14));

        final android.app.Dialog[] dlgRef = new android.app.Dialog[1];

        // --- Top 2-tab pill bar: Swatches | Spectrum ---
        LinearLayout tabBar = new LinearLayout(ctx);
        tabBar.setOrientation(LinearLayout.HORIZONTAL);
        tabBar.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams tbLp = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        tbLp.bottomMargin = dp(14);
        tabBar.setLayoutParams(tbLp);

        final TextView tabSwatches = new TextView(ctx);
        tabSwatches.setText(SBrowserXStrings.get("sp_color_swatches"));
        tabSwatches.setSingleLine(true);
        tabSwatches.setEllipsize(TextUtils.TruncateAt.END);
        tabSwatches.setGravity(Gravity.CENTER);
        tabSwatches.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        tabSwatches.setPadding(dp(12), dp(9), dp(12), dp(9));

        final TextView tabSpectrum = new TextView(ctx);
        tabSpectrum.setText(SBrowserXStrings.get("sp_color_spectrum"));
        tabSpectrum.setSingleLine(true);
        tabSpectrum.setEllipsize(TextUtils.TruncateAt.END);
        tabSpectrum.setGravity(Gravity.CENTER);
        tabSpectrum.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        tabSpectrum.setPadding(dp(12), dp(9), dp(12), dp(9));

        tabBar.addView(tabSwatches, new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
        tabBar.addView(tabSpectrum, new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
        card.addView(tabBar);

        // --- Dynamic UI references ---
        final Runnable[] syncAllRef = new Runnable[1];

        // --- Tab 1: Swatch Grid 11x10 ---
        final View swatchView = new View(ctx) {
            private final android.graphics.Paint p = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
            private final android.graphics.Path clipPath = new android.graphics.Path();
            @Override
            protected void onDraw(android.graphics.Canvas c) {
                int w = getWidth();
                int h = getHeight();
                if (w <= 0 || h <= 0) return;
                int rows = ONEUI_SWATCH_GRID.length;
                int cols = ONEUI_SWATCH_GRID[0].length;
                float cw = w / (float) cols;
                float ch = h / (float) rows;

                c.save();
                clipPath.reset();
                clipPath.addRoundRect(new android.graphics.RectF(0, 0, w, h), dp(10), dp(10), android.graphics.Path.Direction.CW);
                c.clipPath(clipPath);
                p.setStyle(android.graphics.Paint.Style.FILL);
                for (int r = 0; r < rows; r++) {
                    for (int col = 0; col < cols; col++) {
                        p.setColor(ONEUI_SWATCH_GRID[r][col]);
                        c.drawRect(col * cw, r * ch, (col + 1) * cw + 0.5f, (r + 1) * ch + 0.5f, p);
                    }
                }
                c.restore();

                if (selRowCol[0] >= 0 && selRowCol[1] >= 0) {
                    int sr = selRowCol[0];
                    int sc = selRowCol[1];
                    int colVal = ONEUI_SWATCH_GRID[sr][sc];
                    float pad = dp(2);
                    android.graphics.RectF selR = new android.graphics.RectF(
                            Math.max(0, sc * cw - pad), Math.max(0, sr * ch - pad),
                            Math.min(w, (sc + 1) * cw + pad), Math.min(h, (sr + 1) * ch + pad));
                    p.setStyle(android.graphics.Paint.Style.FILL);
                    p.setColor(colVal);
                    c.drawRoundRect(selR, dp(3), dp(3), p);
                    p.setStyle(android.graphics.Paint.Style.STROKE);
                    p.setStrokeWidth(dp(2));
                    p.setColor(colorLuminance(colVal) > 0.6f ? 0xDD14161D : 0xF5FFFFFF);
                    c.drawRoundRect(selR, dp(3), dp(3), p);
                }
            }
            @Override
            public boolean onTouchEvent(android.view.MotionEvent ev) {
                int act = ev.getAction();
                if (act == android.view.MotionEvent.ACTION_DOWN) {
                    if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                }
                if (act == android.view.MotionEvent.ACTION_DOWN || act == android.view.MotionEvent.ACTION_MOVE) {
                    int w = getWidth();
                    int h = getHeight();
                    if (w > 0 && h > 0) {
                        int col = Math.max(0, Math.min(10, (int) (ev.getX() / (w / 11f))));
                        int row = Math.max(0, Math.min(9, (int) (ev.getY() / (h / 10f))));
                        selRowCol[0] = row;
                        selRowCol[1] = col;
                        Color.colorToHSV(ONEUI_SWATCH_GRID[row][col], hsv);
                        if (syncAllRef[0] != null) syncAllRef[0].run();
                    }
                    return true;
                }
                return super.onTouchEvent(ev);
            }
        };

        // --- Tab 2: 2D Spectrum View (Hue X, Saturation Y from white top to pure bottom) ---
        final View spectrumView = new View(ctx) {
            private final android.graphics.Paint p = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
            private final android.graphics.Path clipPath = new android.graphics.Path();
            @Override
            protected void onDraw(android.graphics.Canvas c) {
                int w = getWidth();
                int h = getHeight();
                if (w <= 0 || h <= 0) return;

                c.save();
                clipPath.reset();
                clipPath.addRoundRect(new android.graphics.RectF(0, 0, w, h), dp(10), dp(10), android.graphics.Path.Direction.CW);
                c.clipPath(clipPath);

                int[] rainbow = new int[] { 0xFFFF0000, 0xFFFFFF00, 0xFF00FF00, 0xFF00FFFF, 0xFF0000FF, 0xFFFF00FF, 0xFFFF0000 };
                p.setStyle(android.graphics.Paint.Style.FILL);
                p.setShader(new android.graphics.LinearGradient(0, 0, w, 0, rainbow, null, android.graphics.Shader.TileMode.CLAMP));
                c.drawRect(0, 0, w, h, p);

                p.setShader(new android.graphics.LinearGradient(0, 0, 0, h, 0xFFFFFFFF, 0x00FFFFFF, android.graphics.Shader.TileMode.CLAMP));
                c.drawRect(0, 0, w, h, p);
                p.setShader(null);
                c.restore();

                float tx = Math.max(dp(10), Math.min(w - dp(10), (hsv[0] / 360f) * w));
                float ty = Math.max(dp(10), Math.min(h - dp(10), hsv[1] * h));
                p.setStyle(android.graphics.Paint.Style.FILL);
                p.setColor(0x55000000);
                c.drawCircle(tx, ty + dp(1), dp(12), p);
                p.setColor(Color.WHITE);
                c.drawCircle(tx, ty, dp(11), p);
                p.setStyle(android.graphics.Paint.Style.STROKE);
                p.setStrokeWidth(dp(1));
                p.setColor(0x44000000);
                c.drawCircle(tx, ty, dp(11), p);
            }
            @Override
            public boolean onTouchEvent(android.view.MotionEvent ev) {
                int act = ev.getAction();
                if (act == android.view.MotionEvent.ACTION_DOWN) {
                    if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                }
                if (act == android.view.MotionEvent.ACTION_DOWN || act == android.view.MotionEvent.ACTION_MOVE) {
                    int w = getWidth();
                    int h = getHeight();
                    if (w > 0 && h > 0) {
                        hsv[0] = Math.max(0f, Math.min(359.9f, (ev.getX() / (float) w) * 360f));
                        hsv[1] = Math.max(0f, Math.min(1f, ev.getY() / (float) h));
                        selRowCol[0] = -1;
                        selRowCol[1] = -1;
                        if (syncAllRef[0] != null) syncAllRef[0].run();
                    }
                    return true;
                }
                return super.onTouchEvent(ev);
            }
        };

        FrameLayout pickerArea = new FrameLayout(ctx);
        pickerArea.addView(swatchView, new FrameLayout.LayoutParams(LayoutParams.MATCH_PARENT, dp(208)));
        pickerArea.addView(spectrumView, new FrameLayout.LayoutParams(LayoutParams.MATCH_PARENT, dp(208)));
        spectrumView.setVisibility(View.GONE);
        card.addView(pickerArea, new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, dp(208)));

        // --- Brightness Slider (shown on Spectrum tab, matching One UI) ---
        final LinearLayout brightRow = new LinearLayout(ctx);
        brightRow.setOrientation(LinearLayout.HORIZONTAL);
        brightRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams brLp = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        brLp.topMargin = dp(14);
        brightRow.setLayoutParams(brLp);
        brightRow.setVisibility(View.GONE);

        final TextView brightPctTv = new TextView(ctx);
        brightPctTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        brightPctTv.setTextColor(textPrimary);
        brightPctTv.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);

        final View brightSlider = new View(ctx) {
            private final android.graphics.Paint p = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
            @Override
            protected void onDraw(android.graphics.Canvas c) {
                int w = getWidth();
                int h = getHeight();
                if (w <= 0 || h <= 0) return;
                float r = dp(9);
                float cy = h * 0.5f;
                float left = r;
                float right = w - r;
                android.graphics.RectF track = new android.graphics.RectF(left, cy - r, right, cy + r);
                int brightCol = Color.HSVToColor(new float[] { hsv[0], hsv[1], 1f });
                p.setStyle(android.graphics.Paint.Style.FILL);
                p.setShader(new android.graphics.LinearGradient(left, 0, right, 0, 0xFF000000, brightCol, android.graphics.Shader.TileMode.CLAMP));
                c.drawRoundRect(track, r, r, p);
                p.setShader(null);
                p.setStyle(android.graphics.Paint.Style.STROKE);
                p.setStrokeWidth(dp(1));
                p.setColor(night ? 0x33FFFFFF : 0x22000000);
                c.drawRoundRect(track, r, r, p);

                float tx = left + hsv[2] * (right - left);
                p.setStyle(android.graphics.Paint.Style.FILL);
                p.setColor(0x55000000);
                c.drawCircle(tx, cy + dp(1), dp(10), p);
                p.setColor(Color.WHITE);
                c.drawCircle(tx, cy, dp(9), p);
                p.setStyle(android.graphics.Paint.Style.STROKE);
                p.setStrokeWidth(dp(1));
                p.setColor(0x44000000);
                c.drawCircle(tx, cy, dp(9), p);
            }
            @Override
            public boolean onTouchEvent(android.view.MotionEvent ev) {
                int act = ev.getAction();
                if (act == android.view.MotionEvent.ACTION_DOWN) {
                    if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                }
                if (act == android.view.MotionEvent.ACTION_DOWN || act == android.view.MotionEvent.ACTION_MOVE) {
                    int w = getWidth();
                    float r = dp(9);
                    if (w > r * 2) {
                        hsv[2] = Math.max(0f, Math.min(1f, (ev.getX() - r) / (w - r * 2)));
                        if (syncAllRef[0] != null) syncAllRef[0].run();
                    }
                    return true;
                }
                return super.onTouchEvent(ev);
            }
        };
        brightRow.addView(brightSlider, new LinearLayout.LayoutParams(0, dp(28), 1f));
        LinearLayout.LayoutParams bpLp = new LinearLayout.LayoutParams(dp(46), LayoutParams.WRAP_CONTENT);
        bpLp.leftMargin = dp(8);
        brightRow.addView(brightPctTv, bpLp);
        card.addView(brightRow);

        // --- Opacity Slider (shown on BOTH tabs, with checkerboard + gradient) ---
        LinearLayout alphaRow = new LinearLayout(ctx);
        alphaRow.setOrientation(LinearLayout.HORIZONTAL);
        alphaRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams arLp = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        arLp.topMargin = dp(12);
        alphaRow.setLayoutParams(arLp);

        final TextView alphaPctTv = new TextView(ctx);
        alphaPctTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        alphaPctTv.setTextColor(textPrimary);
        alphaPctTv.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);

        final View alphaSlider = new View(ctx) {
            private final android.graphics.Paint p = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
            private final android.graphics.Path clipPath = new android.graphics.Path();
            @Override
            protected void onDraw(android.graphics.Canvas c) {
                int w = getWidth();
                int h = getHeight();
                if (w <= 0 || h <= 0) return;
                float r = dp(9);
                float cy = h * 0.5f;
                float left = r;
                float right = w - r;
                android.graphics.RectF track = new android.graphics.RectF(left, cy - r, right, cy + r);
                int pureCol = Color.HSVToColor(hsv);
                int transpCol = pureCol & 0x00FFFFFF;

                c.save();
                clipPath.reset();
                clipPath.addRoundRect(track, r, r, android.graphics.Path.Direction.CW);
                c.clipPath(clipPath);
                drawCheckerboard(c, track, dp(5), p);
                p.setStyle(android.graphics.Paint.Style.FILL);
                p.setShader(new android.graphics.LinearGradient(left, 0, right, 0, transpCol, pureCol, android.graphics.Shader.TileMode.CLAMP));
                c.drawRect(track, p);
                p.setShader(null);
                c.restore();

                p.setStyle(android.graphics.Paint.Style.STROKE);
                p.setStrokeWidth(dp(1));
                p.setColor(night ? 0x33FFFFFF : 0x22000000);
                c.drawRoundRect(track, r, r, p);

                float frac = alphaRef[0] / 255f;
                float tx = left + frac * (right - left);
                p.setStyle(android.graphics.Paint.Style.FILL);
                p.setColor(0x55000000);
                c.drawCircle(tx, cy + dp(1), dp(10), p);
                p.setColor(Color.WHITE);
                c.drawCircle(tx, cy, dp(9), p);
                p.setStyle(android.graphics.Paint.Style.STROKE);
                p.setStrokeWidth(dp(1));
                p.setColor(0x44000000);
                c.drawCircle(tx, cy, dp(9), p);
            }
            @Override
            public boolean onTouchEvent(android.view.MotionEvent ev) {
                int act = ev.getAction();
                if (act == android.view.MotionEvent.ACTION_DOWN) {
                    if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                }
                if (act == android.view.MotionEvent.ACTION_DOWN || act == android.view.MotionEvent.ACTION_MOVE) {
                    int w = getWidth();
                    float r = dp(9);
                    if (w > r * 2) {
                        float frac = Math.max(0f, Math.min(1f, (ev.getX() - r) / (w - r * 2)));
                        alphaRef[0] = Math.round(frac * 255f);
                        if (syncAllRef[0] != null) syncAllRef[0].run();
                    }
                    return true;
                }
                return super.onTouchEvent(ev);
            }
        };
        alphaRow.addView(alphaSlider, new LinearLayout.LayoutParams(0, dp(28), 1f));
        LinearLayout.LayoutParams apLp = new LinearLayout.LayoutParams(dp(46), LayoutParams.WRAP_CONTENT);
        apLp.leftMargin = dp(8);
        alphaRow.addView(alphaPctTv, apLp);
        card.addView(alphaRow);

        // --- Split Preview + Hex + R / G / B Row ---
        LinearLayout infoRow = new LinearLayout(ctx);
        infoRow.setOrientation(LinearLayout.HORIZONTAL);
        infoRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams irLp = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        irLp.topMargin = dp(14);
        infoRow.setLayoutParams(irLp);

        final View splitPreview = new View(ctx) {
            private final android.graphics.Paint p = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
            private final android.graphics.Path clipPath = new android.graphics.Path();
            @Override
            protected void onDraw(android.graphics.Canvas c) {
                int w = getWidth();
                int h = getHeight();
                if (w <= 0 || h <= 0) return;
                android.graphics.RectF rect = new android.graphics.RectF(0, 0, w, h);
                int curArgb = Color.HSVToColor(alphaRef[0], hsv);
                c.save();
                clipPath.reset();
                clipPath.addRoundRect(rect, dp(10), dp(10), android.graphics.Path.Direction.CW);
                c.clipPath(clipPath);
                drawCheckerboard(c, rect, dp(5), p);
                p.setStyle(android.graphics.Paint.Style.FILL);
                p.setColor(initialColor);
                c.drawRect(0, 0, w * 0.5f, h, p);
                p.setColor(curArgb);
                c.drawRect(w * 0.5f, 0, w, h, p);
                p.setColor(0x44FFFFFF);
                c.drawRect(w * 0.5f - 0.5f, 0, w * 0.5f + 0.5f, h, p);
                c.restore();
                p.setStyle(android.graphics.Paint.Style.STROKE);
                p.setStrokeWidth(dp(1));
                p.setColor(night ? 0x44FFFFFF : 0x33000000);
                c.drawRoundRect(rect, dp(10), dp(10), p);
            }
        };
        infoRow.addView(splitPreview, new LinearLayout.LayoutParams(dp(54), dp(38)));

        final TextView hexValTv = new TextView(ctx);
        final TextView rValTv = new TextView(ctx);
        final TextView gValTv = new TextView(ctx);
        final TextView bValTv = new TextView(ctx);

        String[] colTitles = new String[] {
                "Hex",
                SBrowserXStrings.get("sp_color_red"),
                SBrowserXStrings.get("sp_color_green"),
                SBrowserXStrings.get("sp_color_blue")
        };
        TextView[] valTvs = new TextView[] { hexValTv, rValTv, gValTv, bValTv };
        float[] weights = new float[] { 1.45f, 0.85f, 0.85f, 0.85f };
        for (int i = 0; i < 4; i++) {
            LinearLayout colBox = new LinearLayout(ctx);
            colBox.setOrientation(LinearLayout.VERTICAL);
            colBox.setGravity(Gravity.CENTER_HORIZONTAL);
            TextView lbl = new TextView(ctx);
            lbl.setText(colTitles[i]);
            lbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            lbl.setTextColor(textSecondary);
            lbl.setSingleLine(true);
            colBox.addView(lbl);

            TextView val = valTvs[i];
            val.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            val.setTextColor(textPrimary);
            val.setSingleLine(true);
            val.setPadding(0, dp(2), 0, 0);
            colBox.addView(val);

            if (i == 0) {
                colBox.setOnClickListener(v -> {
                    LinearLayout hexCard = createGlassCardContainer(ctx, 24, 0);
                    hexCard.setPadding(dp(18), dp(16), dp(18), dp(16));
                    final android.app.Dialog[] hDlg = new android.app.Dialog[1];
                    EditText hexIn = createOneUiPillInput(ctx, "#RRGGBB", 0);
                    hexIn.setText(colorToRgbHex(Color.HSVToColor(hsv)));
                    hexCard.addView(hexIn, new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
                    LinearLayout hb = new LinearLayout(ctx);
                    hb.setOrientation(LinearLayout.HORIZONTAL);
                    LinearLayout.LayoutParams hblp = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
                    hblp.topMargin = dp(12);
                    hb.setLayoutParams(hblp);
                    TextView hc = createOneUiPillButton(ctx, SBrowserXStrings.get("sp_color_cancel"), night ? 0x20FFFFFF : 0x12000000, textPrimary, false);
                    hc.setOnClickListener(v2 -> dismissWithAnim(hDlg[0], hexCard));
                    LinearLayout.LayoutParams hclp = new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
                    hclp.rightMargin = dp(6);
                    hb.addView(hc, hclp);
                    TextView ho = createOneUiPillButton(ctx, SBrowserXStrings.get("sp_color_done"), night ? 0xFF3B82F6 : 0xFF0381FE, Color.WHITE, true);
                    ho.setOnClickListener(v2 -> {
                        try {
                            String raw = hexIn.getText().toString().trim();
                            if (!raw.startsWith("#")) raw = "#" + raw;
                            int parsed = Color.parseColor(raw);
                            Color.colorToHSV(parsed, hsv);
                            if (raw.length() == 9) alphaRef[0] = Color.alpha(parsed);
                            selRowCol[0] = -1;
                            selRowCol[1] = -1;
                            if (syncAllRef[0] != null) syncAllRef[0].run();
                        } catch (Throwable ignored) {}
                        dismissWithAnim(hDlg[0], hexCard);
                    });
                    LinearLayout.LayoutParams holp = new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
                    holp.leftMargin = dp(6);
                    hb.addView(ho, holp);
                    hexCard.addView(hb);
                    hDlg[0] = showOneUiGlassDialog(ctx, hexCard, 280, true);
                });
            }

            LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, weights[i]);
            if (i == 0) cLp.leftMargin = dp(8);
            infoRow.addView(colBox, cLp);
        }
        card.addView(infoRow);

        // --- Recently used colors label + 5 circles + Reset button ---
        TextView recentLbl = new TextView(ctx);
        recentLbl.setText(SBrowserXStrings.get("sp_color_recent"));
        recentLbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        recentLbl.setTextColor(textSecondary);
        LinearLayout.LayoutParams rlLp = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        rlLp.topMargin = dp(14);
        rlLp.bottomMargin = dp(8);
        card.addView(recentLbl, rlLp);

        LinearLayout recentRow = new LinearLayout(ctx);
        recentRow.setOrientation(LinearLayout.HORIZONTAL);
        recentRow.setGravity(Gravity.CENTER_VERTICAL);
        int[] recents = SBrowserXPrefs.getFolderRecentColors(ctx);
        int swSize = dp(34);
        for (int i = 0; i < 5; i++) {
            final int rc = recents[i];
            View dot = new View(ctx);
            GradientDrawable gd = new GradientDrawable();
            gd.setShape(GradientDrawable.OVAL);
            if (rc != 0) {
                gd.setColor(0xFF000000 | (rc & 0x00FFFFFF));
                gd.setStroke(dp(1), night ? 0x44FFFFFF : 0x33000000);
                dot.setOnClickListener(v -> {
                    Color.colorToHSV(rc, hsv);
                    alphaRef[0] = Color.alpha(rc);
                    selRowCol[0] = -1;
                    selRowCol[1] = -1;
                    if (syncAllRef[0] != null) syncAllRef[0].run();
                });
            } else {
                gd.setColor(night ? 0xFF333640 : 0xFFE3E7F0);
                gd.setStroke(dp(1), night ? 0x26FFFFFF : 0x1A000000);
            }
            dot.setBackground(gd);
            LinearLayout.LayoutParams dLp = new LinearLayout.LayoutParams(swSize, swSize);
            if (i > 0) dLp.leftMargin = dp(9);
            recentRow.addView(dot, dLp);
        }

        // Spacer + Reset to default glass button (replaces eyedropper)
        View sp = new View(ctx);
        recentRow.addView(sp, new LinearLayout.LayoutParams(0, dp(1), 1f));

        FrameLayout btnReset = new FrameLayout(ctx);
        GradientDrawable rBg = new GradientDrawable();
        rBg.setShape(GradientDrawable.OVAL);
        rBg.setColor(night ? 0x1CFFFFFF : 0x12000000);
        btnReset.setBackground(rBg);
        ImageView resetIv = new ImageView(ctx);
        resetIv.setImageDrawable(createOneUiIconDrawable(IC_RESET, textPrimary));
        btnReset.addView(resetIv, new LayoutParams(dp(20), dp(20), Gravity.CENTER));
        btnReset.setOnClickListener(v -> {
            saveFolderColor(ctx, folderIdx, 0);
            if (reopenFolderOnDone) {
                showFolderDialog(folderIdx);
                if (dlgRef[0] != null) dlgRef[0].dismiss();
            } else {
                dismissWithAnim(dlgRef[0], card);
            }
        });
        recentRow.addView(btnReset, new LinearLayout.LayoutParams(swSize, swSize));
        card.addView(recentRow);

        // --- Bottom bar: Cancel | Done (One UI split text bar) ---
        LinearLayout bottomBar = new LinearLayout(ctx);
        bottomBar.setOrientation(LinearLayout.HORIZONTAL);
        bottomBar.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams bbLp = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        bbLp.topMargin = dp(16);
        bottomBar.setLayoutParams(bbLp);

        TextView btnCancel = new TextView(ctx);
        btnCancel.setText(SBrowserXStrings.get("sp_color_cancel"));
        btnCancel.setSingleLine(true);
        btnCancel.setEllipsize(TextUtils.TruncateAt.END);
        btnCancel.setGravity(Gravity.CENTER);
        btnCancel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        btnCancel.setTypeface(Typeface.DEFAULT_BOLD);
        btnCancel.setTextColor(textPrimary);
        btnCancel.setPadding(dp(8), dp(10), dp(8), dp(8));
        btnCancel.setOnClickListener(v -> {
            if (reopenFolderOnDone) {
                showFolderDialog(folderIdx);
                if (dlgRef[0] != null) dlgRef[0].dismiss();
            } else {
                dismissWithAnim(dlgRef[0], card);
            }
        });

        View vDiv = new View(ctx);
        vDiv.setBackgroundColor(divCol);

        TextView btnDone = new TextView(ctx);
        btnDone.setText(SBrowserXStrings.get("sp_color_done"));
        btnDone.setSingleLine(true);
        btnDone.setEllipsize(TextUtils.TruncateAt.END);
        btnDone.setGravity(Gravity.CENTER);
        btnDone.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        btnDone.setTypeface(Typeface.DEFAULT_BOLD);
        btnDone.setTextColor(textPrimary);
        btnDone.setPadding(dp(8), dp(10), dp(8), dp(8));
        btnDone.setOnClickListener(v -> {
            int chosen = Color.HSVToColor(alphaRef[0], hsv);
            SBrowserXPrefs.addFolderRecentColor(ctx, chosen);
            saveFolderColor(ctx, folderIdx, chosen);
            if (reopenFolderOnDone) {
                showFolderDialog(folderIdx);
                if (dlgRef[0] != null) dlgRef[0].dismiss();
            } else {
                dismissWithAnim(dlgRef[0], card);
            }
        });

        bottomBar.addView(btnCancel, new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
        bottomBar.addView(vDiv, new LinearLayout.LayoutParams(dp(1), dp(18)));
        bottomBar.addView(btnDone, new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
        card.addView(bottomBar);

        // --- Tab switching & Live Sync ---
        final Runnable updateTabs = () -> {
            boolean swActive = (activeTabRef[0] == 0);
            GradientDrawable activePill = new GradientDrawable();
            activePill.setCornerRadius(dp(20));
            activePill.setColor(tabActiveBg);
            tabSwatches.setBackground(swActive ? activePill : null);
            tabSwatches.setTextColor(swActive ? tabActiveTxt : textSecondary);
            tabSwatches.setTypeface(swActive ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);

            GradientDrawable activePill2 = new GradientDrawable();
            activePill2.setCornerRadius(dp(20));
            activePill2.setColor(tabActiveBg);
            tabSpectrum.setBackground(!swActive ? activePill2 : null);
            tabSpectrum.setTextColor(!swActive ? tabActiveTxt : textSecondary);
            tabSpectrum.setTypeface(!swActive ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);

            swatchView.setVisibility(swActive ? View.VISIBLE : View.GONE);
            spectrumView.setVisibility(swActive ? View.GONE : View.VISIBLE);
            brightRow.setVisibility(swActive ? View.GONE : View.VISIBLE);
        };

        tabSwatches.setOnClickListener(v -> {
            activeTabRef[0] = 0;
            updateTabs.run();
        });
        tabSpectrum.setOnClickListener(v -> {
            activeTabRef[0] = 1;
            updateTabs.run();
        });

        syncAllRef[0] = () -> {
            int rgb = Color.HSVToColor(hsv);
            hexValTv.setText(colorToRgbHex(rgb));
            rValTv.setText(String.valueOf(Color.red(rgb)));
            gValTv.setText(String.valueOf(Color.green(rgb)));
            bValTv.setText(String.valueOf(Color.blue(rgb)));
            brightPctTv.setText(Math.round(hsv[2] * 100f) + "%");
            alphaPctTv.setText(Math.round((alphaRef[0] / 255f) * 100f) + "%");
            swatchView.invalidate();
            spectrumView.invalidate();
            brightSlider.invalidate();
            alphaSlider.invalidate();
            splitPreview.invalidate();
        };

        updateTabs.run();
        syncAllRef[0].run();
        dlgRef[0] = showOneUiGlassDialog(ctx, card, 360, true);
    }

    private void saveFolderColor(Context ctx, int folderIdx, int argb) {
        try {
            JSONArray arr = new JSONArray(SBrowserXPrefs.getStartPageShortcutsJson(ctx));
            if (folderIdx >= 0 && folderIdx < arr.length()) {
                JSONObject fObj = arr.optJSONObject(folderIdx);
                if (fObj != null) {
                    fObj.put("color", colorToHex(argb));
                    arr.put(folderIdx, fObj);
                    SBrowserXPrefs.setStartPageShortcutsJson(ctx, arr.toString());
                    refreshAllAttachedViews();
                }
            }
        } catch (Throwable ignored) {}
    }

    private void showCreateOrRenameFolderDialog(final int editFolderIdx, final int moveShortcutIdx) {
        Context ctx = getContext();
        if (ctx == null) return;
        boolean night = isNightUi(ctx);
        boolean ru = SBrowserXStrings.getAppLang().startsWith("ru");
        int textPrimary = night ? Color.WHITE : 0xFF14161D;
        int accentBlue = night ? 0xFF3B82F6 : 0xFF0381FE;
        int pillBg = night ? 0x20FFFFFF : 0x12000000;

        String initialTitle = "";
        if (editFolderIdx >= 0 && mShortcuts != null && editFolderIdx < mShortcuts.length()) {
            JSONObject cur = mShortcuts.optJSONObject(editFolderIdx);
            if (cur != null) {
                initialTitle = cur.optString("title", "");
            }
        }

        final LinearLayout card = createGlassCardContainer(ctx, 28, 0);
        card.setPadding(dp(20), dp(18), dp(20), dp(18));

        TextView titleTv = new TextView(ctx);
        titleTv.setText(editFolderIdx >= 0
                ? SBrowserXStrings.get("sp_rename_folder")
                : SBrowserXStrings.get("sp_create_folder"));
        titleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18.5f);
        titleTv.setTypeface(Typeface.DEFAULT_BOLD);
        titleTv.setTextColor(textPrimary);
        titleTv.setPadding(dp(2), 0, dp(2), dp(14));
        card.addView(titleTv);

        final EditText inName = createOneUiPillInput(ctx, SBrowserXStrings.get("sp_folder_name"), 0);
        inName.setText(initialTitle);
        card.addView(inName, new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        final android.app.Dialog[] dlgRef = new android.app.Dialog[1];
        LinearLayout btnBar = new LinearLayout(ctx);
        btnBar.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams bbLp = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        bbLp.topMargin = dp(18);
        btnBar.setLayoutParams(bbLp);

        TextView btnCancel = createOneUiPillButton(ctx, ru ? "Отмена" : "Cancel", pillBg, textPrimary, false);
        btnCancel.setOnClickListener(v -> dismissWithAnim(dlgRef[0], card));
        LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
        cLp.rightMargin = dp(6);
        btnBar.addView(btnCancel, cLp);

        TextView btnSave = createOneUiPillButton(ctx, ru ? "Сохранить" : "Save", accentBlue, Color.WHITE, true);
        btnSave.setOnClickListener(v -> {
            String name = inName.getText().toString().trim();
            if (name.isEmpty()) return;
            try {
                JSONArray arr = new JSONArray(SBrowserXPrefs.getStartPageShortcutsJson(ctx));
                if (editFolderIdx >= 0 && editFolderIdx < arr.length()) {
                    JSONObject fObj = arr.optJSONObject(editFolderIdx);
                    if (fObj != null) {
                        fObj.put("title", name);
                        arr.put(editFolderIdx, fObj);
                    }
                } else {
                    JSONObject fObj = new JSONObject();
                    fObj.put("type", "folder");
                    fObj.put("title", name);
                    JSONArray items = new JSONArray();
                    if (moveShortcutIdx >= 0 && moveShortcutIdx < arr.length()) {
                        JSONObject sc = arr.optJSONObject(moveShortcutIdx);
                        if (sc != null && !isFolderItem(sc)) {
                            items.put(sc);
                            JSONArray nextArr = new JSONArray();
                            for (int i = 0; i < arr.length(); i++) {
                                if (i == moveShortcutIdx) {
                                    fObj.put("items", items);
                                    nextArr.put(fObj);
                                } else {
                                    nextArr.put(arr.get(i));
                                }
                            }
                            arr = nextArr;
                        } else {
                            fObj.put("items", items);
                            arr.put(fObj);
                        }
                    } else {
                        fObj.put("items", items);
                        arr.put(fObj);
                    }
                }
                SBrowserXPrefs.setStartPageShortcutsJson(ctx, arr.toString());
                refreshAllAttachedViews();
            } catch (Throwable ignored) {}
            dismissWithAnim(dlgRef[0], card);
        });
        LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
        sLp.leftMargin = dp(6);
        btnBar.addView(btnSave, sLp);

        card.addView(btnBar);
        dlgRef[0] = showOneUiGlassDialog(ctx, card, 350, true);
    }

    private void showFolderOptionsDialog(final int folderIdx) {
        Context ctx = getContext();
        if (ctx == null || mShortcuts == null || folderIdx < 0 || folderIdx >= mShortcuts.length()) return;
        JSONObject folder = mShortcuts.optJSONObject(folderIdx);
        if (!isFolderItem(folder)) return;

        boolean night = isNightUi(ctx);
        int folderColor = parseFolderColor(folder);
        int sheetBg = night ? 0xFF171A24 : 0xFFFAFAFC;

        java.util.List<Integer> icons = new java.util.ArrayList<>();
        java.util.List<android.graphics.drawable.Drawable> customIcons = new java.util.ArrayList<>();
        java.util.List<String> labels = new java.util.ArrayList<>();
        java.util.List<Boolean> dangers = new java.util.ArrayList<>();
        java.util.List<Integer> actions = new java.util.ArrayList<>();

        icons.add(IC_EDIT);
        customIcons.add(null);
        labels.add(SBrowserXStrings.get("sp_rename_folder"));
        dangers.add(false);
        actions.add(0);

        icons.add(0);
        customIcons.add(createFolderColorCircleDrawable(folderColor, night, sheetBg));
        labels.add(SBrowserXStrings.get("sp_folder_color"));
        dangers.add(false);
        actions.add(5);

        if (folderIdx > 0) {
            icons.add(IC_LEFT);
            customIcons.add(null);
            labels.add(SBrowserXStrings.get("sp_move_left").replace("← ", ""));
            dangers.add(false);
            actions.add(1);
        }
        if (folderIdx < mShortcuts.length() - 1) {
            icons.add(IC_RIGHT);
            customIcons.add(null);
            labels.add(SBrowserXStrings.get("sp_move_right").replace(" →", ""));
            dangers.add(false);
            actions.add(2);
        }
        icons.add(IC_FOLDER_OUT);
        customIcons.add(null);
        labels.add(SBrowserXStrings.get("sp_delete_folder_keep"));
        dangers.add(true);
        actions.add(3);

        icons.add(IC_TRASH);
        customIcons.add(null);
        labels.add(SBrowserXStrings.get("sp_delete_folder_all"));
        dangers.add(true);
        actions.add(4);

        int[] iconArr = new int[icons.size()];
        boolean[] dangerArr = new boolean[dangers.size()];
        for (int i = 0; i < icons.size(); i++) {
            iconArr[i] = icons.get(i);
            dangerArr[i] = dangers.get(i);
        }

        showOneUiActionSheet(ctx, folder.optString("title", "Folder"),
                iconArr,
                customIcons.toArray(new android.graphics.drawable.Drawable[0]),
                labels.toArray(new String[0]),
                dangerArr,
                which -> {
                    int act = actions.get(which);
                    if (act == 0) showCreateOrRenameFolderDialog(folderIdx, -1);
                    else if (act == 5) showFolderColorPickerDialog(folderIdx, false);
                    else if (act == 1) swapShortcuts(ctx, folderIdx, folderIdx - 1);
                    else if (act == 2) swapShortcuts(ctx, folderIdx, folderIdx + 1);
                    else if (act == 3 || act == 4) deleteFolder(ctx, folderIdx, act == 3);
                });
    }

    private void deleteFolder(Context ctx, int folderIdx, boolean keepItems) {
        try {
            JSONArray oldArr = new JSONArray(SBrowserXPrefs.getStartPageShortcutsJson(ctx));
            JSONArray newArr = new JSONArray();
            for (int i = 0; i < oldArr.length(); i++) {
                if (i == folderIdx) {
                    if (keepItems) {
                        JSONObject fObj = oldArr.optJSONObject(i);
                        JSONArray items = fObj != null ? fObj.optJSONArray("items") : null;
                        if (items != null) {
                            for (int k = 0; k < items.length(); k++) {
                                newArr.put(items.get(k));
                            }
                        }
                    }
                } else {
                    newArr.put(oldArr.get(i));
                }
            }
            SBrowserXPrefs.setStartPageShortcutsJson(ctx, newArr.toString());
            refreshAllAttachedViews();
        } catch (Throwable ignored) {}
    }

    private void showMoveToFolderDialog(final int shortcutIdx) {
        Context ctx = getContext();
        if (ctx == null || mShortcuts == null || shortcutIdx < 0 || shortcutIdx >= mShortcuts.length()) return;

        final java.util.List<Integer> folderIndices = new java.util.ArrayList<>();
        final java.util.List<Integer> icons = new java.util.ArrayList<>();
        final java.util.List<String> labels = new java.util.ArrayList<>();
        for (int i = 0; i < mShortcuts.length(); i++) {
            JSONObject obj = mShortcuts.optJSONObject(i);
            if (isFolderItem(obj)) {
                folderIndices.add(i);
                icons.add(IC_FOLDER);
                labels.add(obj.optString("title", "Folder"));
            }
        }
        icons.add(IC_PLUS);
        labels.add(SBrowserXStrings.get("sp_create_folder"));

        int[] iconArr = new int[icons.size()];
        for (int i = 0; i < icons.size(); i++) iconArr[i] = icons.get(i);

        showOneUiActionSheet(ctx, SBrowserXStrings.get("sp_move_to_folder"),
                iconArr,
                labels.toArray(new String[0]),
                null,
                which -> {
                    if (which == folderIndices.size()) {
                        showCreateOrRenameFolderDialog(-1, shortcutIdx);
                        return;
                    }
                    int targetFolderIdx = folderIndices.get(which);
                    try {
                        JSONArray oldArr = new JSONArray(SBrowserXPrefs.getStartPageShortcutsJson(ctx));
                        if (shortcutIdx < 0 || shortcutIdx >= oldArr.length() || targetFolderIdx < 0 || targetFolderIdx >= oldArr.length()) return;
                        JSONObject sc = oldArr.optJSONObject(shortcutIdx);
                        JSONObject fObj = oldArr.optJSONObject(targetFolderIdx);
                        if (sc == null || fObj == null || isFolderItem(sc) || !isFolderItem(fObj)) return;
                        JSONArray items = fObj.optJSONArray("items");
                        if (items == null) items = new JSONArray();
                        items.put(sc);
                        fObj.put("items", items);
                        JSONArray newArr = new JSONArray();
                        for (int i = 0; i < oldArr.length(); i++) {
                            if (i == shortcutIdx) continue;
                            newArr.put(i == targetFolderIdx ? fObj : oldArr.get(i));
                        }
                        SBrowserXPrefs.setStartPageShortcutsJson(ctx, newArr.toString());
                        refreshAllAttachedViews();
                    } catch (Throwable ignored) {}
                });
    }

    private void showFolderItemDialog(final int folderIdx, final int itemIdx) {
        Context ctx = getContext();
        if (ctx == null || mShortcuts == null || folderIdx < 0 || folderIdx >= mShortcuts.length()) return;
        JSONObject folder = mShortcuts.optJSONObject(folderIdx);
        if (!isFolderItem(folder)) return;
        JSONArray curItems = folder.optJSONArray("items");
        int curCount = curItems != null ? curItems.length() : 0;

        boolean night = isNightUi(ctx);
        boolean ru = SBrowserXStrings.getAppLang().startsWith("ru");
        int textPrimary = night ? Color.WHITE : 0xFF14161D;
        int accentBlue = night ? 0xFF3B82F6 : 0xFF0381FE;
        int softAccentBg = night ? 0x2260A5FA : 0x1A0381FE;
        int softAccentText = night ? 0xFF93C5FD : 0xFF0381FE;
        int pillBg = night ? 0x20FFFFFF : 0x12000000;
        int pillDisabledBg = night ? 0x0FFFFFFF : 0x08000000;
        int pillDisabledTxt = night ? 0x44FFFFFF : 0x44000000;
        int dangerBg = night ? 0x28FF5252 : 0x1AE53935;
        int dangerTxt = night ? 0xFFFF7A7A : 0xFFE53935;

        final LinearLayout card = createGlassCardContainer(ctx, 28, 0);
        card.setPadding(dp(20), dp(18), dp(20), dp(18));
        final android.app.Dialog[] dlgRef = new android.app.Dialog[1];

        LinearLayout header = new LinearLayout(ctx);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(2), 0, 0, dp(14));

        TextView titleTv = new TextView(ctx);
        titleTv.setText(itemIdx >= 0 ? (ru ? "Изменить ярлык" : "Edit shortcut") : SBrowserXStrings.get("sp_add_site"));
        titleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18.5f);
        titleTv.setTypeface(Typeface.DEFAULT_BOLD);
        titleTv.setTextColor(textPrimary);
        header.addView(titleTv, new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));

        if (itemIdx >= 0) {
            FrameLayout btnDel = createRoundIconBtn(ctx, IC_TRASH, dangerBg, dangerTxt, 36);
            btnDel.setOnClickListener(v -> {
                try {
                    JSONArray arr = new JSONArray(SBrowserXPrefs.getStartPageShortcutsJson(ctx));
                    JSONObject fObj = arr.optJSONObject(folderIdx);
                    JSONArray oldItems = fObj != null ? fObj.optJSONArray("items") : null;
                    if (oldItems != null) {
                        JSONArray newItems = new JSONArray();
                        for (int i = 0; i < oldItems.length(); i++) {
                            if (i != itemIdx) {
                                newItems.put(oldItems.get(i));
                            } else {
                                JSONObject delObj = oldItems.optJSONObject(i);
                                if (delObj != null) {
                                    SBrowserXStartPageServer.invalidateFaviconForHost(ctx, extractHost(delObj.optString("url", "")));
                                }
                            }
                        }
                        fObj.put("items", newItems);
                        arr.put(folderIdx, fObj);
                        SBrowserXPrefs.setStartPageShortcutsJson(ctx, arr.toString());
                        refreshAllAttachedViews();
                    }
                } catch (Throwable ignored) {}
                showFolderDialog(folderIdx);
                if (dlgRef[0] != null) dlgRef[0].dismiss();
            });
            header.addView(btnDel, new LinearLayout.LayoutParams(dp(36), dp(36)));
        }
        card.addView(header);

        final EditText inName = createOneUiPillInput(ctx, ru ? "Название" : "Title", 0);
        final EditText inUrl = createOneUiPillInput(ctx, "https://example.com",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);

        if (itemIdx >= 0 && curItems != null && itemIdx < curCount) {
            JSONObject cur = curItems.optJSONObject(itemIdx);
            if (cur != null) {
                inName.setText(cur.optString("title", ""));
                inUrl.setText(cur.optString("url", ""));
            }
        }
        card.addView(inName, new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams urlLp = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        urlLp.topMargin = dp(10);
        card.addView(inUrl, urlLp);

        if (itemIdx >= 0 && curCount > 1) {
            LinearLayout moveRow = new LinearLayout(ctx);
            moveRow.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams mrLp = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
            mrLp.topMargin = dp(12);
            moveRow.setLayoutParams(mrLp);

            boolean canLeft = itemIdx > 0;
            TextView btnLeft = createOneUiPillButton(ctx, SBrowserXStrings.get("sp_move_left"),
                    canLeft ? pillBg : pillDisabledBg, canLeft ? softAccentText : pillDisabledTxt, false);
            btnLeft.setEnabled(canLeft);
            if (canLeft) {
                btnLeft.setOnClickListener(v -> {
                    swapFolderItems(ctx, folderIdx, itemIdx, itemIdx - 1);
                    showFolderDialog(folderIdx);
                    if (dlgRef[0] != null) dlgRef[0].dismiss();
                });
            }
            LinearLayout.LayoutParams lLp = new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
            lLp.rightMargin = dp(6);
            moveRow.addView(btnLeft, lLp);

            boolean canRight = itemIdx < curCount - 1;
            TextView btnRight = createOneUiPillButton(ctx, SBrowserXStrings.get("sp_move_right"),
                    canRight ? pillBg : pillDisabledBg, canRight ? softAccentText : pillDisabledTxt, false);
            btnRight.setEnabled(canRight);
            if (canRight) {
                btnRight.setOnClickListener(v -> {
                    swapFolderItems(ctx, folderIdx, itemIdx, itemIdx + 1);
                    showFolderDialog(folderIdx);
                    if (dlgRef[0] != null) dlgRef[0].dismiss();
                });
            }
            LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
            rLp.leftMargin = dp(6);
            moveRow.addView(btnRight, rLp);
            card.addView(moveRow);
        }

        if (itemIdx >= 0) {
            TextView btnOut = createOneUiPillButton(ctx, SBrowserXStrings.get("sp_remove_from_folder"),
                    softAccentBg, softAccentText, false);
            btnOut.setOnClickListener(v -> {
                moveItemOutOfFolder(ctx, folderIdx, itemIdx);
                dismissWithAnim(dlgRef[0], card);
            });
            LinearLayout.LayoutParams oLp = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
            oLp.topMargin = dp(10);
            card.addView(btnOut, oLp);
        }

        LinearLayout btnBar = new LinearLayout(ctx);
        btnBar.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams bbLp = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        bbLp.topMargin = dp(16);
        btnBar.setLayoutParams(bbLp);

        TextView btnCancel = createOneUiPillButton(ctx, ru ? "Отмена" : "Cancel", pillBg, textPrimary, false);
        btnCancel.setOnClickListener(v -> dismissWithAnim(dlgRef[0], card));
        LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
        cLp.rightMargin = dp(6);
        btnBar.addView(btnCancel, cLp);

        TextView btnSave = createOneUiPillButton(ctx, ru ? "Сохранить" : "Save", accentBlue, Color.WHITE, true);
        btnSave.setOnClickListener(v -> {
            String u = inUrl.getText().toString().trim();
            String n = inName.getText().toString().trim();
            if (u.isEmpty()) return;
            if (!u.startsWith("http://") && !u.startsWith("https://")) u = "https://" + u;
            if (n.isEmpty()) {
                n = extractHost(u);
                if (n.isEmpty()) n = u;
            }
            try {
                JSONArray arr = new JSONArray(SBrowserXPrefs.getStartPageShortcutsJson(ctx));
                if (folderIdx >= 0 && folderIdx < arr.length()) {
                    JSONObject fObj = arr.optJSONObject(folderIdx);
                    if (fObj != null) {
                        JSONArray items = fObj.optJSONArray("items");
                        if (items == null) items = new JSONArray();
                        JSONObject obj = new JSONObject();
                        obj.put("title", n);
                        obj.put("url", u);
                        if (itemIdx >= 0 && itemIdx < items.length()) items.put(itemIdx, obj);
                        else items.put(obj);
                        SBrowserXStartPageServer.invalidateFaviconForHost(ctx, extractHost(u));
                        fObj.put("items", items);
                        arr.put(folderIdx, fObj);
                        SBrowserXPrefs.setStartPageShortcutsJson(ctx, arr.toString());
                        refreshAllAttachedViews();
                    }
                }
            } catch (Throwable ignored) {}
            showFolderDialog(folderIdx);
            if (dlgRef[0] != null) dlgRef[0].dismiss();
        });
        LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
        sLp.leftMargin = dp(6);
        btnBar.addView(btnSave, sLp);

        card.addView(btnBar);
        dlgRef[0] = showOneUiGlassDialog(ctx, card, 350, true);
    }

    private void swapFolderItems(Context ctx, int folderIdx, int i, int j) {
        try {
            JSONArray arr = new JSONArray(SBrowserXPrefs.getStartPageShortcutsJson(ctx));
            JSONObject fObj = arr.optJSONObject(folderIdx);
            JSONArray items = fObj != null ? fObj.optJSONArray("items") : null;
            if (items == null || i < 0 || j < 0 || i >= items.length() || j >= items.length()) return;
            Object tmp = items.get(i);
            items.put(i, items.get(j));
            items.put(j, tmp);
            fObj.put("items", items);
            arr.put(folderIdx, fObj);
            SBrowserXPrefs.setStartPageShortcutsJson(ctx, arr.toString());
            refreshAllAttachedViews();
        } catch (Throwable ignored) {}
    }

    private void moveItemOutOfFolder(Context ctx, int folderIdx, int itemIdx) {
        try {
            JSONArray arr = new JSONArray(SBrowserXPrefs.getStartPageShortcutsJson(ctx));
            JSONObject fObj = arr.optJSONObject(folderIdx);
            JSONArray oldItems = fObj != null ? fObj.optJSONArray("items") : null;
            if (oldItems == null || itemIdx < 0 || itemIdx >= oldItems.length()) return;
            Object moved = oldItems.get(itemIdx);
            JSONArray newItems = new JSONArray();
            for (int i = 0; i < oldItems.length(); i++) {
                if (i != itemIdx) newItems.put(oldItems.get(i));
            }
            fObj.put("items", newItems);
            arr.put(folderIdx, fObj);
            arr.put(moved);
            SBrowserXPrefs.setStartPageShortcutsJson(ctx, arr.toString());
            refreshAllAttachedViews();
        } catch (Throwable ignored) {}
    }

    private void applyWeatherJson(String json) {
        if (json == null || json.isEmpty()) return;
        try {
            JSONObject w = new JSONObject(json);
            if (!w.optBoolean("enabled", false)) {
                mWeatherCard.setVisibility(View.GONE);
                return;
            }
            boolean ru = SBrowserXStrings.getAppLang().startsWith("ru");
            int code = w.optInt("code", 0);
            boolean isDay = w.optBoolean("isDay", true);
            String unit = w.optString("unit", "°C");

            mLastWeatherCode = code;
            mLastWeatherIsDay = isDay;
            mWxIconView.setImageDrawable(createOneUiWeatherDrawable(code, isDay));
            mWxTemp.setText(w.optLong("temp", 0) + unit);
            mWxCity.setText(w.optString("city", ""));
            mWxDesc.setText(weatherDescription(code, ru));
            StringBuilder sub = new StringBuilder();
            sub.append(ru ? "Ощущается " : "Feels like ").append(w.optLong("feels", 0)).append(unit);
            if (w.has("hi") && w.has("lo")) {
                sub.append(" \u2022 ").append(w.optLong("lo")).append("° / ").append(w.optLong("hi")).append("°");
            }
            mWxSub.setText(sub.toString());
            mLastWeatherJson = json;
            Context ctx = getContext();
            if (ctx != null) {
                String st = SBrowserXPrefs.getStartPageWeatherStyle(ctx);
                applyWeatherCardBackground(ctx, SBrowserXPrefs.getStartPageGlassOpacity(ctx), "compact".equals(st), "hero".equals(st));
            }
            renderWeatherForecast(w);
            mWeatherCard.setVisibility(View.VISIBLE);
        } catch (Throwable ignored) {}
    }

    private void renderWeatherForecast(JSONObject w) {
        if (mWxForecastBox == null) return;
        Context ctx = getContext();
        if (ctx == null || w == null) {
            mWxForecastBox.setVisibility(View.GONE);
            return;
        }
        String wxStyle = SBrowserXPrefs.getStartPageWeatherStyle(ctx);
        String fcMode = SBrowserXPrefs.getStartPageWeatherForecast(ctx);
        if (!"hero".equals(wxStyle) || "off".equals(fcMode)) {
            mWxForecastBox.removeAllViews();
            mWxForecastBox.setVisibility(View.GONE);
            return;
        }
        boolean showHourly = "hourly".equals(fcMode) || "both".equals(fcMode);
        boolean showDaily = "daily".equals(fcMode) || "both".equals(fcMode);
        JSONArray hourly = showHourly ? w.optJSONArray("hourly") : null;
        JSONArray daily = showDaily ? w.optJSONArray("daily") : null;
        boolean hasH = hourly != null && hourly.length() > 0;
        boolean hasD = daily != null && daily.length() > 0;
        if (!hasH && !hasD) {
            mWxForecastBox.removeAllViews();
            mWxForecastBox.setVisibility(View.GONE);
            return;
        }

        mWxForecastBox.removeAllViews();
        View topDiv = new View(ctx);
        LinearLayout.LayoutParams tdLp = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, dp(1));
        tdLp.topMargin = dp(10);
        tdLp.bottomMargin = dp(8);
        topDiv.setLayoutParams(tdLp);
        topDiv.setBackgroundColor(0x28FFFFFF);
        mWxForecastBox.addView(topDiv);

        if (hasH) {
            LinearLayout hRow = new LinearLayout(ctx);
            hRow.setOrientation(LinearLayout.HORIZONTAL);
            hRow.setWeightSum(hourly.length());
            hRow.setLayoutParams(new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
            for (int i = 0; i < hourly.length(); i++) {
                JSONObject it = hourly.optJSONObject(i);
                if (it == null) continue;
                LinearLayout col = new LinearLayout(ctx);
                col.setOrientation(LinearLayout.VERTICAL);
                col.setGravity(Gravity.CENTER_HORIZONTAL);
                col.setLayoutParams(new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));

                TextView tvTime = new TextView(ctx);
                tvTime.setText(it.optString("t", ""));
                tvTime.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
                tvTime.setTextColor(0xCCFFFFFF);
                tvTime.setGravity(Gravity.CENTER);
                col.addView(tvTime);

                ImageView ivMini = new ImageView(ctx);
                ivMini.setScaleType(ImageView.ScaleType.FIT_CENTER);
                ivMini.setImageDrawable(createOneUiWeatherDrawable(it.optInt("code", 0), it.optBoolean("isDay", true)));
                LinearLayout.LayoutParams imLp = new LinearLayout.LayoutParams(dp(24), dp(24));
                imLp.topMargin = dp(3);
                imLp.bottomMargin = dp(3);
                ivMini.setLayoutParams(imLp);
                col.addView(ivMini);

                TextView tvTemp = new TextView(ctx);
                tvTemp.setText(it.optLong("temp", 0) + "°");
                tvTemp.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
                tvTemp.setTypeface(Typeface.DEFAULT_BOLD);
                tvTemp.setTextColor(0xFFFFFFFF);
                tvTemp.setGravity(Gravity.CENTER);
                col.addView(tvTemp);

                hRow.addView(col);
            }
            mWxForecastBox.addView(hRow);
        }

        if (hasH && hasD) {
            View midDiv = new View(ctx);
            LinearLayout.LayoutParams mdLp = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, dp(1));
            mdLp.topMargin = dp(10);
            mdLp.bottomMargin = dp(10);
            midDiv.setLayoutParams(mdLp);
            midDiv.setBackgroundColor(0x1AFFFFFF);
            mWxForecastBox.addView(midDiv);
        }

        if (hasD) {
            LinearLayout dRow = new LinearLayout(ctx);
            dRow.setOrientation(LinearLayout.HORIZONTAL);
            dRow.setWeightSum(daily.length());
            dRow.setLayoutParams(new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
            for (int i = 0; i < daily.length(); i++) {
                JSONObject it = daily.optJSONObject(i);
                if (it == null) continue;
                LinearLayout col = new LinearLayout(ctx);
                col.setOrientation(LinearLayout.VERTICAL);
                col.setGravity(Gravity.CENTER_HORIZONTAL);
                col.setLayoutParams(new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));

                TextView tvDay = new TextView(ctx);
                tvDay.setText(formatShortWeekday(it.optString("d", ""), i));
                tvDay.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
                tvDay.setTextColor(0xCCFFFFFF);
                tvDay.setGravity(Gravity.CENTER);
                col.addView(tvDay);

                ImageView ivMini = new ImageView(ctx);
                ivMini.setScaleType(ImageView.ScaleType.FIT_CENTER);
                ivMini.setImageDrawable(createOneUiWeatherDrawable(it.optInt("code", 0), true));
                LinearLayout.LayoutParams imLp = new LinearLayout.LayoutParams(dp(24), dp(24));
                imLp.topMargin = dp(3);
                imLp.bottomMargin = dp(3);
                ivMini.setLayoutParams(imLp);
                col.addView(ivMini);

                TextView tvHi = new TextView(ctx);
                tvHi.setText(it.optLong("hi", 0) + "°");
                tvHi.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
                tvHi.setTypeface(Typeface.DEFAULT_BOLD);
                tvHi.setTextColor(0xFFFFFFFF);
                tvHi.setGravity(Gravity.CENTER);
                col.addView(tvHi);

                TextView tvLo = new TextView(ctx);
                tvLo.setText(it.optLong("lo", 0) + "°");
                tvLo.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
                tvLo.setTextColor(0xB8FFFFFF);
                tvLo.setGravity(Gravity.CENTER);
                col.addView(tvLo);

                dRow.addView(col);
            }
            mWxForecastBox.addView(dRow);
        }

        mWxForecastBox.setVisibility(View.VISIBLE);
    }

    private static String formatShortWeekday(String isoDate, int dayIndex) {
        try {
            if (isoDate != null && isoDate.length() >= 10) {
                java.text.SimpleDateFormat inFmt = new java.text.SimpleDateFormat("yyyy-MM-dd", Locale.US);
                java.util.Date dt = inFmt.parse(isoDate.substring(0, 10));
                if (dt != null) {
                    java.text.SimpleDateFormat outFmt = new java.text.SimpleDateFormat("EEE", Locale.getDefault());
                    String s = outFmt.format(dt);
                    if (s != null && !s.isEmpty()) {
                        return s.substring(0, 1).toUpperCase(Locale.getDefault()) + s.substring(1);
                    }
                }
            }
        } catch (Throwable ignored) {}
        return "+" + dayIndex + "d";
    }

    private void applyWeatherCardBackground(Context ctx, int glassOpacity, boolean isCompact, boolean isHero) {
        int bgAlpha = Math.max(0, Math.min(230, Math.round(glassOpacity * 2.55f)));
        int strokeAlpha = glassOpacity <= 5 ? 0 : Math.min(60, Math.max(22, Math.round(glassOpacity * 0.65f)));
        boolean dynBg = SBrowserXPrefs.isStartPageWeatherDynamicBg(ctx);
        GradientDrawable wxBg;
        if (dynBg) {
            int[] baseCols = resolveWeatherGradientColors(mLastWeatherCode, mLastWeatherIsDay);
            int dynAlpha = Math.max(150, Math.min(238, Math.round(glassOpacity * 2.4f + 58)));
            int cTop = Color.argb(dynAlpha, Color.red(baseCols[0]), Color.green(baseCols[0]), Color.blue(baseCols[0]));
            int cBot = Color.argb(dynAlpha, Color.red(baseCols[1]), Color.green(baseCols[1]), Color.blue(baseCols[1]));
            wxBg = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[] { cTop, cBot });
            wxBg.setStroke(dp(1), Color.argb(Math.max(42, strokeAlpha), 0xFF, 0xFF, 0xFF));
        } else {
            wxBg = new GradientDrawable();
            wxBg.setColor(Color.argb(bgAlpha, 0x12, 0x14, 0x1C));
            if (strokeAlpha > 0) wxBg.setStroke(dp(1), Color.argb(strokeAlpha, 0xFF, 0xFF, 0xFF));
        }
        wxBg.setCornerRadius(isCompact ? dp(999) : (isHero ? dp(26) : dp(24)));
        mWeatherCard.setBackground(wxBg);
    }

    private static int[] resolveWeatherGradientColors(int code, boolean isDay) {
        if (code == 0) {
            return isDay ? new int[] { 0xFF1A84E6, 0xFF47A9F5 } : new int[] { 0xFF0E1D42, 0xFF213C73 };
        }
        if (code <= 2) {
            return isDay ? new int[] { 0xFF2182DB, 0xFF53A8EA } : new int[] { 0xFF182A4D, 0xFF2E4775 };
        }
        if (code == 3 || code <= 48) {
            return isDay ? new int[] { 0xFF4A627C, 0xFF6B849E } : new int[] { 0xFF233042, 0xFF394A60 };
        }
        if (code <= 67 || (code >= 80 && code <= 82)) {
            return isDay ? new int[] { 0xFF2A5485, 0xFF4C79A6 } : new int[] { 0xFF182C47, 0xFF2D4669 };
        }
        if (code <= 77) {
            return isDay ? new int[] { 0xFF588DBB, 0xFF8AB8DC } : new int[] { 0xFF283E59, 0xFF446182 };
        }
        return new int[] { 0xFF25244A, 0xFF443E73 };
    }

    /**
     * Crisp One UI 8.5 / 9 flat-layered vector weather icon drawn directly on Canvas
     * (replaces chunky Android system emojis).
     */
    private static android.graphics.drawable.Drawable createOneUiWeatherDrawable(final int code, final boolean isDay) {
        return new android.graphics.drawable.Drawable() {
            private final android.graphics.Paint p = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);

            private void drawSun(android.graphics.Canvas c, float cx, float cy, float r) {
                p.setStyle(android.graphics.Paint.Style.FILL);
                p.setColor(0xFFFFCA28);
                c.drawCircle(cx, cy, r, p);
                p.setColor(0xFFFFD54F);
                c.drawCircle(cx - r * 0.12f, cy - r * 0.12f, r * 0.72f, p);
            }

            private void drawMoon(android.graphics.Canvas c, float cx, float cy, float r) {
                int save = c.saveLayer(cx - r * 1.4f, cy - r * 1.4f, cx + r * 1.4f, cy + r * 1.4f, null);
                p.setStyle(android.graphics.Paint.Style.FILL);
                p.setColor(0xFFFFE082);
                c.drawCircle(cx, cy, r, p);
                p.setXfermode(new android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.CLEAR));
                c.drawCircle(cx + r * 0.42f, cy - r * 0.28f, r * 0.85f, p);
                p.setXfermode(null);
                c.restoreToCount(save);
            }

            private void drawCloud(android.graphics.Canvas c, float left, float top, float w, float h, int color) {
                p.setStyle(android.graphics.Paint.Style.FILL);
                p.setColor(color);
                float baseH = h * 0.48f;
                float baseTop = top + h - baseH;
                c.drawRoundRect(new android.graphics.RectF(left, baseTop, left + w, top + h),
                        baseH * 0.5f, baseH * 0.5f, p);
                c.drawCircle(left + w * 0.36f, baseTop + baseH * 0.08f, h * 0.36f, p);
                c.drawCircle(left + w * 0.66f, baseTop + baseH * 0.20f, h * 0.28f, p);
            }

            @Override
            public void draw(android.graphics.Canvas c) {
                android.graphics.Rect b = getBounds();
                float s = Math.min(b.width(), b.height());
                if (s <= 0) return;
                float ox = b.left + (b.width() - s) * 0.5f;
                float oy = b.top + (b.height() - s) * 0.5f;

                if (code == 0) {
                    if (isDay) drawSun(c, ox + s * 0.50f, oy + s * 0.50f, s * 0.34f);
                    else drawMoon(c, ox + s * 0.50f, oy + s * 0.50f, s * 0.33f);
                    return;
                }
                if (code <= 2) {
                    if (isDay) drawSun(c, ox + s * 0.64f, oy + s * 0.36f, s * 0.22f);
                    else drawMoon(c, ox + s * 0.65f, oy + s * 0.34f, s * 0.21f);
                    drawCloud(c, ox + s * 0.14f, oy + s * 0.34f, s * 0.68f, s * 0.44f, 0xFFF5F8FC);
                    return;
                }
                if (code == 3) {
                    drawCloud(c, ox + s * 0.24f, oy + s * 0.22f, s * 0.60f, s * 0.38f, 0xFFD0DCE8);
                    drawCloud(c, ox + s * 0.12f, oy + s * 0.36f, s * 0.72f, s * 0.44f, 0xFFF5F8FC);
                    return;
                }
                if (code <= 48) {
                    drawCloud(c, ox + s * 0.16f, oy + s * 0.18f, s * 0.68f, s * 0.40f, 0xFFE6EEF6);
                    p.setStyle(android.graphics.Paint.Style.STROKE);
                    p.setStrokeCap(android.graphics.Paint.Cap.ROUND);
                    p.setStrokeWidth(s * 0.065f);
                    p.setColor(0xCCF0F4F8);
                    c.drawLine(ox + s * 0.18f, oy + s * 0.70f, ox + s * 0.82f, oy + s * 0.70f, p);
                    c.drawLine(ox + s * 0.26f, oy + s * 0.84f, ox + s * 0.74f, oy + s * 0.84f, p);
                    return;
                }
                if (code <= 67 || (code >= 80 && code <= 82)) {
                    drawCloud(c, ox + s * 0.14f, oy + s * 0.14f, s * 0.72f, s * 0.44f, 0xFFF0F6FC);
                    p.setStyle(android.graphics.Paint.Style.STROKE);
                    p.setStrokeCap(android.graphics.Paint.Cap.ROUND);
                    p.setStrokeWidth(s * 0.065f);
                    p.setColor(0xFF90CAF9);
                    c.drawLine(ox + s * 0.34f, oy + s * 0.68f, ox + s * 0.26f, oy + s * 0.84f, p);
                    c.drawLine(ox + s * 0.54f, oy + s * 0.68f, ox + s * 0.46f, oy + s * 0.84f, p);
                    c.drawLine(ox + s * 0.74f, oy + s * 0.68f, ox + s * 0.66f, oy + s * 0.84f, p);
                    return;
                }
                if (code <= 77) {
                    drawCloud(c, ox + s * 0.14f, oy + s * 0.14f, s * 0.72f, s * 0.44f, 0xFFF5F8FC);
                    p.setStyle(android.graphics.Paint.Style.FILL);
                    p.setColor(0xFFE1F5FE);
                    float dr = s * 0.055f;
                    c.drawCircle(ox + s * 0.32f, oy + s * 0.72f, dr, p);
                    c.drawCircle(ox + s * 0.50f, oy + s * 0.80f, dr, p);
                    c.drawCircle(ox + s * 0.68f, oy + s * 0.72f, dr, p);
                    return;
                }
                // Thunderstorm
                drawCloud(c, ox + s * 0.14f, oy + s * 0.12f, s * 0.72f, s * 0.44f, 0xFFE2E8F0);
                android.graphics.Path bolt = new android.graphics.Path();
                bolt.moveTo(ox + s * 0.52f, oy + s * 0.54f);
                bolt.lineTo(ox + s * 0.38f, oy + s * 0.73f);
                bolt.lineTo(ox + s * 0.50f, oy + s * 0.73f);
                bolt.lineTo(ox + s * 0.43f, oy + s * 0.90f);
                bolt.lineTo(ox + s * 0.64f, oy + s * 0.68f);
                bolt.lineTo(ox + s * 0.52f, oy + s * 0.68f);
                bolt.close();
                p.setStyle(android.graphics.Paint.Style.FILL);
                p.setColor(0xFFFFD54F);
                c.drawPath(bolt, p);
            }

            @Override public void setAlpha(int alpha) { p.setAlpha(alpha); }
            @Override public void setColorFilter(android.graphics.ColorFilter cf) { p.setColorFilter(cf); }
            @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
        };
    }

    private static String weatherEmoji(int code, boolean isDay) {
        if (code == 0) return isDay ? "\u2600\uFE0F" : "\uD83C\uDF19";
        if (code <= 2) return isDay ? "\u26C5" : "\u2601\uFE0F";
        if (code == 3) return "\u2601\uFE0F";
        if (code <= 48) return "\uD83C\uDF2B\uFE0F";
        if (code <= 67) return "\uD83C\uDF27\uFE0F";
        if (code <= 77) return "\u2744\uFE0F";
        if (code <= 82) return "\uD83C\uDF26\uFE0F";
        return "\u26C8\uFE0F";
    }

    private static String weatherDescription(int code, boolean ru) {
        if (code == 0) return SBrowserXStrings.get("sp_wx_clear");
        if (code <= 2) return SBrowserXStrings.get("sp_wx_partly");
        if (code == 3) return SBrowserXStrings.get("sp_wx_cloudy");
        if (code <= 48) return SBrowserXStrings.get("sp_wx_fog");
        if (code <= 67) return SBrowserXStrings.get("sp_wx_rain");
        if (code <= 77) return SBrowserXStrings.get("sp_wx_snow");
        if (code <= 82) return SBrowserXStrings.get("sp_wx_showers");
        return SBrowserXStrings.get("sp_wx_storm");
    }

    private static void swapShortcuts(Context ctx, int fromIdx, int toIdx) {
        try {
            JSONArray arr = new JSONArray(SBrowserXPrefs.getStartPageShortcutsJson(ctx));
            if (fromIdx < 0 || toIdx < 0 || fromIdx >= arr.length() || toIdx >= arr.length()) return;
            Object a = arr.get(fromIdx);
            Object b = arr.get(toIdx);
            arr.put(fromIdx, b);
            arr.put(toIdx, a);
            SBrowserXPrefs.setStartPageShortcutsJson(ctx, arr.toString());
            refreshAllAttachedViews();
        } catch (Throwable ignored) {}
    }

    private void refreshWeatherManually() {
        Context ctx = getContext();
        if (ctx == null) return;
        mWeatherCard.setAlpha(0.55f);
        final Context appCtx = ctx.getApplicationContext();
        final boolean ru = SBrowserXStrings.getAppLang().startsWith("ru");
        SBrowserXStartPageServer.invalidateWeatherCache();
        sBgExecutor.execute(() -> {
            String fresh = SBrowserXStartPageServer.fetchWeatherJsonPublic(appCtx);
            sMainHandler.post(() -> {
                mWeatherCard.setAlpha(1f);
                if (fresh != null && !fresh.isEmpty()) {
                    applyWeatherJson(fresh);
                    try {
                        Toast.makeText(appCtx, SBrowserXStrings.get("sp_wx_updated"), Toast.LENGTH_SHORT).show();
                    } catch (Throwable ignored) {}
                }
            });
        });
    }

    private void applyVisualStyle(Context ctx, int topOffset, int glassOpacity, String wxStyle, boolean hideFabs) {
        int statusBarH = getStatusBarHeightPx(ctx);
        mContentWrap.setPadding(dp(14), statusBarH + dp(topOffset), dp(14), dp(128));

        int bgAlpha = Math.max(0, Math.min(230, Math.round(glassOpacity * 2.55f)));
        int strokeAlpha = glassOpacity <= 5 ? 0 : Math.min(54, Math.max(20, Math.round(glassOpacity * 0.6f)));
        boolean isCompact = "compact".equals(wxStyle);
        boolean isHero = "hero".equals(wxStyle);

        // Weather card glass or One UI dynamic weather gradient + 3 styles (standard / compact / hero)
        applyWeatherCardBackground(ctx, glassOpacity, isCompact, isHero);

        int viewW = getWidth() > 0 ? getWidth() : getScreenWidthPx(ctx);
        LinearLayout.LayoutParams wxLp;
        mWeatherCard.setOrientation(LinearLayout.VERTICAL);
        if (isCompact) {
            mWeatherCard.setGravity(Gravity.CENTER);
            mWeatherCard.setPadding(dp(16), dp(9), dp(18), dp(9));
            wxLp = new LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
            mWxHeaderRow.setLayoutParams(new LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));
            mWxLeft.setLayoutParams(new LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));
            mWxLeft.setGravity(Gravity.CENTER_VERTICAL);
            mWxRight.setLayoutParams(new LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));
            mWxRight.setGravity(Gravity.END);
            mWxRight.setPadding(dp(12), 0, 0, 0);
            LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(dp(22), dp(22));
            ilp.rightMargin = dp(8);
            mWxIconView.setLayoutParams(ilp);
            mWxTemp.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19f);
            mWxCity.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            mWxCity.setGravity(Gravity.END);
            mWxDesc.setVisibility(View.GONE);
            mWxSub.setVisibility(View.GONE);
        } else if (isHero) {
            // One UI 8.5 / 9 sleek wide horizontal header + full-width bottom forecast rows
            mWeatherCard.setGravity(Gravity.CENTER_HORIZONTAL);
            mWeatherCard.setPadding(dp(18), dp(14), dp(18), dp(14));
            wxLp = new LinearLayout.LayoutParams(
                    LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
            mWxHeaderRow.setLayoutParams(new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
            mWxLeft.setLayoutParams(new LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));
            mWxLeft.setGravity(Gravity.CENTER_VERTICAL);
            mWxRight.setLayoutParams(new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
            mWxRight.setGravity(Gravity.END);
            mWxRight.setPadding(dp(8), 0, 0, 0);
            LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(dp(40), dp(40));
            ilp.rightMargin = dp(8);
            mWxIconView.setLayoutParams(ilp);
            mWxTemp.setTextSize(TypedValue.COMPLEX_UNIT_SP, 36f);
            mWxCity.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16.5f);
            mWxCity.setTextColor(0xFFFFFFFF);
            mWxCity.setGravity(Gravity.END);
            mWxDesc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            mWxDesc.setTextColor(0xF2FFFFFF);
            mWxDesc.setPadding(0, dp(1), 0, 0);
            mWxDesc.setGravity(Gravity.END);
            mWxDesc.setVisibility(View.VISIBLE);
            mWxSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            mWxSub.setTextColor(0xE0FFFFFF);
            mWxSub.setPadding(0, dp(2), 0, 0);
            mWxSub.setGravity(Gravity.END);
            mWxSub.setVisibility(View.VISIBLE);
        } else {
            mWeatherCard.setGravity(Gravity.CENTER_VERTICAL);
            mWeatherCard.setPadding(dp(18), dp(13), dp(18), dp(13));
            wxLp = new LinearLayout.LayoutParams(
                    LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
            mWxHeaderRow.setLayoutParams(new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
            mWxLeft.setLayoutParams(new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
            mWxLeft.setGravity(Gravity.CENTER_VERTICAL);
            mWxRight.setLayoutParams(new LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));
            mWxRight.setGravity(Gravity.END);
            mWxRight.setPadding(dp(8), 0, 0, 0);
            LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(dp(30), dp(30));
            ilp.rightMargin = dp(10);
            mWxIconView.setLayoutParams(ilp);
            mWxTemp.setTextSize(TypedValue.COMPLEX_UNIT_SP, 28f);
            mWxCity.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
            mWxCity.setGravity(Gravity.END);
            mWxDesc.setVisibility(View.GONE);
            mWxSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            mWxSub.setGravity(Gravity.END);
            mWxSub.setVisibility(View.VISIBLE);
        }
        wxLp.bottomMargin = dp(22);
        mWeatherCard.setLayoutParams(wxLp);
        if (mLastWeatherJson != null) {
            try { renderWeatherForecast(new JSONObject(mLastWeatherJson)); } catch (Throwable ignored) {}
        } else if (mWxForecastBox != null && !isHero) {
            mWxForecastBox.setVisibility(View.GONE);
        }

        // FAB buttons glass + visibility
        int fabAlpha = Math.max(0, Math.min(230, Math.round(glassOpacity * 2.15f)));
        for (TextView btn : new TextView[] { mBtnAdd, mBtnCfg }) {
            if (btn == null) continue;
            GradientDrawable bg = new GradientDrawable();
            bg.setShape(GradientDrawable.OVAL);
            bg.setColor(Color.argb(fabAlpha, 0x10, 0x12, 0x18));
            if (strokeAlpha > 0) bg.setStroke(dp(1), Color.argb(strokeAlpha, 0xFF, 0xFF, 0xFF));
            btn.setBackground(bg);
        }
        mTopActions.setVisibility(hideFabs ? View.GONE : View.VISIBLE);

        // Standard top-bar layout search pill (Issue #19)
        if (mTopSearchBar != null) {
            boolean showSearchPill = isStandardTopBarLayout(ctx);
            mTopSearchBar.setVisibility(showSearchPill ? View.VISIBLE : View.GONE);
            if (showSearchPill) {
                GradientDrawable sbBg = new GradientDrawable();
                sbBg.setColor(Color.argb(Math.max(48, bgAlpha), 0x12, 0x14, 0x1C));
                sbBg.setCornerRadius(dp(24));
                if (strokeAlpha > 0) sbBg.setStroke(dp(1), Color.argb(strokeAlpha, 0xFF, 0xFF, 0xFF));
                mTopSearchBar.setBackground(sbBg);
                LinearLayout.LayoutParams sbLp = new LinearLayout.LayoutParams(
                        LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
                sbLp.bottomMargin = dp(18);
                mTopSearchBar.setLayoutParams(sbLp);
                if (mTopSearchHint != null) {
                    mTopSearchHint.setText(SBrowserXStrings.get(SBrowserXStrings.SP_SEARCH_HINT));
                }
            }
        }
    }

    private android.graphics.drawable.Drawable createMonochromeSearchDrawable(final int color) {
        final float strokePx = Math.max(2f, dp(2) * 0.9f);
        return new android.graphics.drawable.Drawable() {
            private final android.graphics.Paint p = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
            {
                p.setColor(color);
                p.setStyle(android.graphics.Paint.Style.STROKE);
                p.setStrokeWidth(strokePx);
                p.setStrokeCap(android.graphics.Paint.Cap.ROUND);
            }
            @Override
            public void draw(android.graphics.Canvas c) {
                android.graphics.Rect b = getBounds();
                float w = b.width();
                float h = b.height();
                if (w <= 0 || h <= 0) return;
                float r = Math.min(w, h) * 0.34f;
                float cx = b.left + w * 0.42f;
                float cy = b.top + h * 0.42f;
                c.drawCircle(cx, cy, r, p);
                float startX = cx + r * 0.72f;
                float startY = cy + r * 0.72f;
                float endX = b.left + w * 0.90f;
                float endY = b.top + h * 0.90f;
                c.drawLine(startX, startY, endX, endY, p);
            }
            @Override public void setAlpha(int alpha) { p.setAlpha(alpha); }
            @Override public void setColorFilter(android.graphics.ColorFilter cf) { p.setColorFilter(cf); }
            @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
        };
    }

    private static boolean isStandardTopBarLayout(Context ctx) {
        if (ctx == null) return false;
        try {
            Class<?> dlu = Class.forName("com.sec.android.app.sbrowser.common.device.DeviceLayoutUtil");
            Object focus = dlu.getMethod("isFocusLayoutType", Context.class).invoke(null, ctx);
            if (Boolean.TRUE.equals(focus)) return false;
            Object compact = dlu.getMethod("isCompactLayoutType", Context.class).invoke(null, ctx);
            if (Boolean.TRUE.equals(compact)) return false;
            return true;
        } catch (Throwable ignored) {}
        return false;
    }

    private void triggerNativeUrlEditMode(View anchor) {
        try {
            android.view.ViewParent p = getParent();
            while (p != null) {
                try {
                    Method m = p.getClass().getMethod("requestUrlEditMode", View.class);
                    m.invoke(p, anchor);
                    return;
                } catch (NoSuchMethodException ignored) {}
                p = p.getParent();
            }
            ViewGroup host = mHostRef != null ? mHostRef.get() : null;
            if (host != null) {
                int resId = host.getResources().getIdentifier("quickaccess_url_bar", "id", host.getContext().getPackageName());
                if (resId != 0) {
                    View dummy = host.findViewById(resId);
                    if (dummy != null && dummy.performClick()) return;
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "triggerNativeUrlEditMode failed", t);
        }
    }

    private void applyFabPosition(Context ctx, String pos) {
        if (mTopActions == null || ctx == null) return;
        mLastFabPos = pos != null ? pos : "top_right";
        int statusBarH = getStatusBarHeightPx(ctx);
        boolean compact = SBrowserXHooks.isCompactLayoutActivePublic();
        int bottomOffset = compact ? dp(104) : dp(138);
        LayoutParams lp = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        if ("bottom_right".equals(mLastFabPos)) {
            lp.gravity = Gravity.BOTTOM | Gravity.END;
            lp.bottomMargin = bottomOffset;
            lp.rightMargin = dp(14);
        } else if ("top_left".equals(mLastFabPos)) {
            lp.gravity = Gravity.TOP | Gravity.START;
            lp.topMargin = statusBarH + dp(12);
            lp.leftMargin = dp(14);
        } else if ("bottom_left".equals(mLastFabPos)) {
            lp.gravity = Gravity.BOTTOM | Gravity.START;
            lp.bottomMargin = bottomOffset;
            lp.leftMargin = dp(14);
        } else {
            lp.gravity = Gravity.TOP | Gravity.END;
            lp.topMargin = statusBarH + dp(12);
            lp.rightMargin = dp(14);
        }
        mTopActions.setLayoutParams(lp);
    }

    private TextView createFabButton(Context ctx, String symbol, float textSp) {
        TextView btn = new TextView(ctx);
        btn.setText(symbol);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, textSp);
        btn.setTextColor(0xCCFFFFFF);
        btn.setGravity(Gravity.CENTER);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(0x6E101218);
        bg.setStroke(dp(1), 0x26FFFFFF);
        btn.setBackground(bg);
        return btn;
    }

    private static String extractHost(String url) {
        if (url == null || url.isEmpty()) return "";
        try {
            String host = URI.create(url.trim()).getHost();
            return host != null ? host.toLowerCase(Locale.US) : "";
        } catch (Throwable ignored) {
            return "";
        }
    }

    private int dp(int v) {
        float d = getResources().getDisplayMetrics().density;
        return Math.round(v * (d > 0f ? d : 3f));
    }

    private static int getStatusBarHeightPx(Context ctx) {
        try {
            int id = ctx.getResources().getIdentifier("status_bar_height", "dimen", "android");
            if (id > 0) return ctx.getResources().getDimensionPixelSize(id);
        } catch (Throwable ignored) {}
        return Math.round(28f * ctx.getResources().getDisplayMetrics().density);
    }

    private static int getScreenWidthPx(Context ctx) {
        try {
            return ctx.getResources().getDisplayMetrics().widthPixels;
        } catch (Throwable ignored) {
            return 1080;
        }
    }
}
