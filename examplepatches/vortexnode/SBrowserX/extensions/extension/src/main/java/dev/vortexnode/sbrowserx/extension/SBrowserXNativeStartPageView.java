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

    private final WeakReference<ViewGroup> mHostRef;
    private final ImageView mWallpaperView;
    private final View mDimView;
    private final LinearLayout mWeatherCard;
    private final TextView mWxIcon;
    private final TextView mWxTemp;
    private final LinearLayout mWxLeft;
    private final TextView mWxCity;
    private final TextView mWxDesc;
    private final TextView mWxSub;
    private final LinearLayout mContentWrap;
    private final LinearLayout mWxRight;
    private final LinearLayout mGridContainer;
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
        scrollView.setLayoutParams(new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        scrollView.setVerticalScrollBarEnabled(false);
        scrollView.setOverScrollMode(View.OVER_SCROLL_NEVER);
        scrollView.setFillViewport(true);

        int statusBarH = getStatusBarHeightPx(context);
        mContentWrap = new LinearLayout(context);
        LinearLayout contentWrap = mContentWrap;
        contentWrap.setOrientation(LinearLayout.VERTICAL);
        contentWrap.setGravity(Gravity.CENTER_HORIZONTAL);
        contentWrap.setLayoutParams(new FrameLayout.LayoutParams(
                LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        contentWrap.setPadding(dp(18), statusBarH + dp(56), dp(18), dp(128));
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
                Math.min(getScreenWidthPx(context) - dp(36), dp(340)),
                LayoutParams.WRAP_CONTENT);
        wxLp.bottomMargin = dp(24);
        mWeatherCard.setLayoutParams(wxLp);
        mWeatherCard.setVisibility(View.GONE);
        mWeatherCard.setOnClickListener(v -> refreshWeatherManually());

        mWxLeft = new LinearLayout(context);
        LinearLayout wxLeft = mWxLeft;
        wxLeft.setOrientation(LinearLayout.HORIZONTAL);
        wxLeft.setGravity(Gravity.CENTER_VERTICAL);
        wxLeft.setLayoutParams(new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));

        mWxIcon = new TextView(context);
        mWxIcon.setTextSize(TypedValue.COMPLEX_UNIT_SP, 28f);
        mWxIcon.setTextColor(Color.WHITE);
        mWxIcon.setPadding(0, 0, dp(10), 0);
        wxLeft.addView(mWxIcon);

        mWxTemp = new TextView(context);
        mWxTemp.setTextSize(TypedValue.COMPLEX_UNIT_SP, 28f);
        mWxTemp.setTypeface(Typeface.DEFAULT_BOLD);
        mWxTemp.setTextColor(Color.WHITE);
        wxLeft.addView(mWxTemp);
        mWeatherCard.addView(wxLeft);

        mWxRight = new LinearLayout(context);
        LinearLayout wxRight = mWxRight;
        wxRight.setOrientation(LinearLayout.VERTICAL);
        wxRight.setGravity(Gravity.END);
        wxRight.setLayoutParams(new LinearLayout.LayoutParams(
                LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));

        mWxCity = new TextView(context);
        mWxCity.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        mWxCity.setTypeface(Typeface.DEFAULT_BOLD);
        mWxCity.setTextColor(Color.WHITE);
        mWxCity.setGravity(Gravity.END);
        wxRight.addView(mWxCity);

        mWxDesc = new TextView(context);
        mWxDesc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        mWxDesc.setTextColor(0xDCFFFFFF);
        mWxDesc.setGravity(Gravity.CENTER_HORIZONTAL);
        mWxDesc.setPadding(0, dp(2), 0, 0);
        mWxDesc.setVisibility(View.GONE);
        wxRight.addView(mWxDesc);

        mWxSub = new TextView(context);
        mWxSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        mWxSub.setTextColor(0xB8FFFFFF);
        mWxSub.setGravity(Gravity.END);
        mWxSub.setPadding(0, dp(2), 0, 0);
        wxRight.addView(mWxSub);
        mWeatherCard.addView(wxRight);

        contentWrap.addView(mWeatherCard);

        // Shortcuts grid container
        mGridContainer = new LinearLayout(context);
        mGridContainer.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams gridLp = new LinearLayout.LayoutParams(
                Math.min(getScreenWidthPx(context) - dp(24), dp(460)),
                LayoutParams.WRAP_CONTENT);
        gridLp.topMargin = dp(8);
        mGridContainer.setLayoutParams(gridLp);
        contentWrap.addView(mGridContainer);

        // Layer 3: Configurable 4-corner floating action buttons (+ and settings)
        mTopActions = new LinearLayout(context);
        mTopActions.setOrientation(LinearLayout.HORIZONTAL);

        mBtnAdd = createFabButton(context, "+", 20f);
        mBtnAdd.setOnClickListener(v -> showShortcutDialog(-1));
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

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w > 0 && w != oldw) {
            ViewGroup.LayoutParams wxLp = mWeatherCard.getLayoutParams();
            if (wxLp != null && !"compact".equals(SBrowserXPrefs.getStartPageWeatherStyle(getContext()))) {
                wxLp.width = Math.min(w - dp(36), dp(340));
                mWeatherCard.setLayoutParams(wxLp);
            }
            ViewGroup.LayoutParams gridLp = mGridContainer.getLayoutParams();
            if (gridLp != null) {
                gridLp.width = Math.min(w - dp(24), dp(460));
                mGridContainer.setLayoutParams(gridLp);
            }
        }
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
                    view.refreshContent(true);
                } catch (Throwable ignored) {}
            }
        });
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
        String key = mode + ":" + ver;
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
        int maxDim = 1440;
        while (bounds.outWidth / sample > maxDim || bounds.outHeight / sample > maxDim) {
            sample *= 2;
        }
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inSampleSize = sample;
        opts.inPreferredConfig = Bitmap.Config.RGB_565;
        Bitmap bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.length, opts);
        if (bmp != null) {
            sCachedWpBitmapKey = key;
            sCachedWpBitmap = bmp;
        }
        return bmp;
    }

    public void refreshContent(boolean force) {
        Context ctx = getContext();
        if (ctx == null) return;

        // 1. Wallpaper & dim
        String mode = SBrowserXPrefs.getStartPageWallpaperMode(ctx);
        int ver = SBrowserXPrefs.getStartPageWallpaperVersion(ctx);
        int dim = SBrowserXPrefs.getStartPageWallpaperDim(ctx);
        String wpSig = mode + ":" + ver + ":" + dim;
        if (force || !wpSig.equals(mLastWpSig)) {
            mLastWpSig = wpSig;
            if (SBrowserXStartPageServer.WALLPAPER_AMOLED.equals(mode)) {
                mWallpaperView.setImageDrawable(null);
                mWallpaperView.setVisibility(View.GONE);
                mDimView.setAlpha(0f);
            } else {
                float alpha = Math.max(0, Math.min(80, dim)) / 100f;
                mDimView.setAlpha(alpha);
                String key = mode + ":" + ver;
                Bitmap ramBmp = sCachedWpBitmap;
                if (ramBmp != null && !ramBmp.isRecycled() && key.equals(sCachedWpBitmapKey)) {
                    mWallpaperView.setImageBitmap(ramBmp);
                    mWallpaperView.setVisibility(View.VISIBLE);
                } else {
                    final Context appCtx = ctx.getApplicationContext();
                    sBgExecutor.execute(() -> {
                        Bitmap decoded = decodeCachedWallpaper(appCtx);
                        sMainHandler.post(() -> {
                            if (decoded != null && !decoded.isRecycled()) {
                                mWallpaperView.setImageBitmap(decoded);
                                mWallpaperView.setVisibility(View.VISIBLE);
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
        boolean hideFabs = SBrowserXPrefs.isStartPageHideFabs(ctx);

        String visualSig = topOffset + "|" + glassOpacity + "|" + wxStyle + "|" + hideFabs;
        if (force || !visualSig.equals(mLastVisualSig)) {
            mLastVisualSig = visualSig;
            applyVisualStyle(ctx, topOffset, glassOpacity, wxStyle, hideFabs);
        }

        String stateSig = rawShortcuts + "|" + cols + "|" + tileFill + "|" + hideLabels + "|" + tileSize + "|" + glassOpacity;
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
            String cachedWx = SBrowserXStartPageServer.getCachedWeatherJson();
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

    private void renderShortcutsGrid(int cols, boolean tileFill, boolean hideLabels, int tileSize, int glassOpacity) {
        mGridContainer.removeAllViews();
        int count = mShortcuts != null ? mShortcuts.length() : 0;
        if (count == 0) {
            mGridContainer.setVisibility(View.GONE);
            return;
        }
        mGridContainer.setVisibility(View.VISIBLE);
        Context ctx = getContext();

        int rows = (count + cols - 1) / cols;
        for (int r = 0; r < rows; r++) {
            LinearLayout row = new LinearLayout(ctx);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setWeightSum(cols);
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                    LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
            if (r > 0) rowLp.topMargin = dp(16);
            row.setLayoutParams(rowLp);

            for (int c = 0; c < cols; c++) {
                int idx = r * cols + c;
                if (idx < count) {
                    JSONObject item = mShortcuts.optJSONObject(idx);
                    View tile = createShortcutTile(ctx, item, idx, tileFill, hideLabels, tileSize, glassOpacity);
                    LinearLayout.LayoutParams cellLp = new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
                    tile.setLayoutParams(cellLp);
                    row.addView(tile);
                } else {
                    View spacer = new View(ctx);
                    spacer.setLayoutParams(new LinearLayout.LayoutParams(0, dp(1), 1f));
                    row.addView(spacer);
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

        int boxSize = dp(tileSize);
        FrameLayout iconBox = new FrameLayout(ctx);
        iconBox.setLayoutParams(new LinearLayout.LayoutParams(boxSize, boxSize));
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
        LayoutParams ivLp;
        if (tileFill) {
            ivLp = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT);
            iconIv.setScaleType(ImageView.ScaleType.CENTER_CROP);
        } else {
            int innerIcon = Math.max(dp(24), Math.round(boxSize * 0.54f));
            ivLp = new LayoutParams(innerIcon, innerIcon, Gravity.CENTER);
            iconIv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        }
        iconIv.setLayoutParams(ivLp);
        iconIv.setVisibility(View.GONE);
        iconBox.addView(iconIv);

        if (!host.isEmpty()) {
            Bitmap cachedIcon = sFaviconBitmapCache.get(host);
            if (cachedIcon != null && !cachedIcon.isRecycled()) {
                iconIv.setImageBitmap(cachedIcon);
                iconIv.setVisibility(View.VISIBLE);
                fallbackTv.setVisibility(View.GONE);
            } else {
                final Context appCtx = ctx.getApplicationContext();
                sBgExecutor.execute(() -> {
                    byte[] iconBytes = SBrowserXStartPageServer.loadOrFetchFaviconPublic(appCtx, host);
                    if (iconBytes != null && iconBytes.length > 32) {
                        Bitmap bmp = BitmapFactory.decodeByteArray(iconBytes, 0, iconBytes.length);
                        if (bmp != null) {
                            if (sFaviconBitmapCache.size() >= 64) sFaviconBitmapCache.clear();
                            sFaviconBitmapCache.put(host, bmp);
                            sMainHandler.post(() -> {
                                iconIv.setImageBitmap(bmp);
                                iconIv.setVisibility(View.VISIBLE);
                                fallbackTv.setVisibility(View.GONE);
                            });
                        }
                    }
                });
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

        tile.setOnClickListener(v -> navigateToUrl(url));
        tile.setOnLongClickListener(v -> {
            showShortcutDialog(idx);
            return true;
        });
        return tile;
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

    private void showShortcutDialog(final int editIdx) {
        Context ctx = getContext();
        if (ctx == null) return;
        boolean ru = SBrowserXStrings.getAppLang().startsWith("ru");

        LinearLayout form = new LinearLayout(ctx);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(22), dp(14), dp(22), dp(4));

        final EditText inName = new EditText(ctx);
        inName.setHint(ru ? "Название" : "Title");
        inName.setSingleLine(true);
        inName.setTextColor(Color.WHITE);
        inName.setHintTextColor(0x88FFFFFF);

        final EditText inUrl = new EditText(ctx);
        inUrl.setHint("https://example.com");
        inUrl.setSingleLine(true);
        inUrl.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        inUrl.setTextColor(Color.WHITE);
        inUrl.setHintTextColor(0x88FFFFFF);

        if (editIdx >= 0 && mShortcuts != null && editIdx < mShortcuts.length()) {
            JSONObject cur = mShortcuts.optJSONObject(editIdx);
            if (cur != null) {
                inName.setText(cur.optString("title", ""));
                inUrl.setText(cur.optString("url", ""));
            }
        }

        form.addView(inName);
        form.addView(inUrl);

        final AlertDialog[] dlgRef = new AlertDialog[1];
        if (editIdx >= 0 && mShortcuts != null && mShortcuts.length() > 1) {
            LinearLayout moveRow = new LinearLayout(ctx);
            moveRow.setOrientation(LinearLayout.HORIZONTAL);
            moveRow.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams mrLp = new LinearLayout.LayoutParams(
                    LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
            mrLp.topMargin = dp(12);
            moveRow.setLayoutParams(mrLp);

            TextView btnLeft = new TextView(ctx);
            btnLeft.setText(SBrowserXStrings.get("sp_move_left"));
            btnLeft.setGravity(Gravity.CENTER);
            btnLeft.setPadding(dp(12), dp(8), dp(12), dp(8));
            btnLeft.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            boolean canLeft = editIdx > 0;
            btnLeft.setTextColor(canLeft ? 0xFF60A5FA : 0x55FFFFFF);
            btnLeft.setEnabled(canLeft);
            if (canLeft) {
                btnLeft.setOnClickListener(v -> {
                    swapShortcuts(ctx, editIdx, editIdx - 1);
                    if (dlgRef[0] != null) dlgRef[0].dismiss();
                });
            }
            moveRow.addView(btnLeft, new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));

            TextView btnRight = new TextView(ctx);
            btnRight.setText(SBrowserXStrings.get("sp_move_right"));
            btnRight.setGravity(Gravity.CENTER);
            btnRight.setPadding(dp(12), dp(8), dp(12), dp(8));
            btnRight.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            boolean canRight = editIdx < mShortcuts.length() - 1;
            btnRight.setTextColor(canRight ? 0xFF60A5FA : 0x55FFFFFF);
            btnRight.setEnabled(canRight);
            if (canRight) {
                btnRight.setOnClickListener(v -> {
                    swapShortcuts(ctx, editIdx, editIdx + 1);
                    if (dlgRef[0] != null) dlgRef[0].dismiss();
                });
            }
            moveRow.addView(btnRight, new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
            form.addView(moveRow);
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(ctx, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(editIdx >= 0 ? (ru ? "Изменить ярлык" : "Edit shortcut") : (ru ? "Новый ярлык" : "Add shortcut"))
                .setView(form)
                .setNegativeButton(ru ? "Отмена" : "Cancel", null)
                .setPositiveButton(ru ? "Сохранить" : "Save", (d, w) -> {
                    String u = inUrl.getText().toString().trim();
                    String n = inName.getText().toString().trim();
                    if (u.isEmpty()) return;
                    if (!u.startsWith("http://") && !u.startsWith("https://")) {
                        u = "https://" + u;
                    }
                    if (n.isEmpty()) {
                        n = extractHost(u);
                        if (n.isEmpty()) n = u;
                    }
                    try {
                        JSONArray arr = new JSONArray(SBrowserXPrefs.getStartPageShortcutsJson(ctx));
                        JSONObject obj = new JSONObject();
                        obj.put("title", n);
                        obj.put("url", u);
                        if (editIdx >= 0 && editIdx < arr.length()) {
                            arr.put(editIdx, obj);
                        } else {
                            arr.put(obj);
                        }
                        SBrowserXPrefs.setStartPageShortcutsJson(ctx, arr.toString());
                        refreshAllAttachedViews();
                    } catch (Throwable ignored) {}
                });

        if (editIdx >= 0) {
            builder.setNeutralButton(ru ? "Удалить" : "Delete", (d, w) -> {
                try {
                    JSONArray oldArr = new JSONArray(SBrowserXPrefs.getStartPageShortcutsJson(ctx));
                    JSONArray newArr = new JSONArray();
                    for (int i = 0; i < oldArr.length(); i++) {
                        if (i != editIdx) newArr.put(oldArr.get(i));
                    }
                    SBrowserXPrefs.setStartPageShortcutsJson(ctx, newArr.toString());
                    refreshAllAttachedViews();
                } catch (Throwable ignored) {}
            });
        }
        dlgRef[0] = builder.show();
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

            mWxIcon.setText(weatherEmoji(code, isDay));
            mWxTemp.setText(w.optLong("temp", 0) + unit);
            mWxCity.setText(w.optString("city", ""));
            mWxDesc.setText(weatherDescription(code, ru));
            StringBuilder sub = new StringBuilder();
            sub.append(ru ? "Ощущается " : "Feels like ").append(w.optLong("feels", 0)).append(unit);
            if (w.has("hi") && w.has("lo")) {
                sub.append(" \u2022 ").append(w.optLong("lo")).append("° / ").append(w.optLong("hi")).append("°");
            }
            mWxSub.setText(sub.toString());
            mWeatherCard.setVisibility(View.VISIBLE);
        } catch (Throwable ignored) {}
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
        mContentWrap.setPadding(dp(18), statusBarH + dp(topOffset), dp(18), dp(128));

        int bgAlpha = Math.max(0, Math.min(230, Math.round(glassOpacity * 2.55f)));
        int strokeAlpha = glassOpacity <= 5 ? 0 : Math.min(54, Math.max(20, Math.round(glassOpacity * 0.6f)));
        boolean isCompact = "compact".equals(wxStyle);
        boolean isHero = "hero".equals(wxStyle);

        // Weather card glass + 3 styles (standard / compact / hero)
        GradientDrawable wxBg = new GradientDrawable();
        wxBg.setColor(Color.argb(bgAlpha, 0x12, 0x14, 0x1C));
        wxBg.setCornerRadius(isCompact ? dp(999) : (isHero ? dp(28) : dp(24)));
        if (strokeAlpha > 0) wxBg.setStroke(dp(1), Color.argb(strokeAlpha, 0xFF, 0xFF, 0xFF));
        mWeatherCard.setBackground(wxBg);

        int viewW = getWidth() > 0 ? getWidth() : getScreenWidthPx(ctx);
        LinearLayout.LayoutParams wxLp;
        if (isCompact) {
            mWeatherCard.setOrientation(LinearLayout.HORIZONTAL);
            mWeatherCard.setGravity(Gravity.CENTER_VERTICAL);
            mWeatherCard.setPadding(dp(16), dp(9), dp(18), dp(9));
            wxLp = new LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
            mWxLeft.setLayoutParams(new LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));
            mWxLeft.setGravity(Gravity.CENTER_VERTICAL);
            mWxRight.setLayoutParams(new LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));
            mWxRight.setGravity(Gravity.END);
            mWxRight.setPadding(dp(12), 0, 0, 0);
            mWxIcon.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19f);
            mWxTemp.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19f);
            mWxCity.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            mWxCity.setGravity(Gravity.END);
            mWxDesc.setVisibility(View.GONE);
            mWxSub.setVisibility(View.GONE);
        } else if (isHero) {
            mWeatherCard.setOrientation(LinearLayout.VERTICAL);
            mWeatherCard.setGravity(Gravity.CENTER_HORIZONTAL);
            mWeatherCard.setPadding(dp(24), dp(20), dp(24), dp(20));
            wxLp = new LinearLayout.LayoutParams(
                    Math.min(viewW - dp(36), dp(340)), LayoutParams.WRAP_CONTENT);
            mWxLeft.setLayoutParams(new LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));
            mWxLeft.setGravity(Gravity.CENTER);
            mWxRight.setLayoutParams(new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
            mWxRight.setGravity(Gravity.CENTER_HORIZONTAL);
            mWxRight.setPadding(0, dp(6), 0, 0);
            mWxIcon.setTextSize(TypedValue.COMPLEX_UNIT_SP, 40f);
            mWxTemp.setTextSize(TypedValue.COMPLEX_UNIT_SP, 46f);
            mWxCity.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f);
            mWxCity.setGravity(Gravity.CENTER_HORIZONTAL);
            mWxDesc.setVisibility(View.VISIBLE);
            mWxSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            mWxSub.setGravity(Gravity.CENTER_HORIZONTAL);
            mWxSub.setVisibility(View.VISIBLE);
        } else {
            mWeatherCard.setOrientation(LinearLayout.HORIZONTAL);
            mWeatherCard.setGravity(Gravity.CENTER_VERTICAL);
            mWeatherCard.setPadding(dp(20), dp(14), dp(20), dp(14));
            wxLp = new LinearLayout.LayoutParams(
                    Math.min(viewW - dp(36), dp(340)), LayoutParams.WRAP_CONTENT);
            mWxLeft.setLayoutParams(new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
            mWxLeft.setGravity(Gravity.CENTER_VERTICAL);
            mWxRight.setLayoutParams(new LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));
            mWxRight.setGravity(Gravity.END);
            mWxRight.setPadding(0, 0, 0, 0);
            mWxIcon.setTextSize(TypedValue.COMPLEX_UNIT_SP, 28f);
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
