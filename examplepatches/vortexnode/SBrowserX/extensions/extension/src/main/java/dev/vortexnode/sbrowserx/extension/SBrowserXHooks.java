package dev.vortexnode.sbrowserx.extension;

import android.app.Activity;
import android.app.Dialog;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import java.lang.reflect.Proxy;
import android.widget.TextView;
import android.widget.ImageView;
import android.view.ViewGroup;
import android.view.MenuItem;
import android.view.Menu;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.content.res.Configuration;
import android.graphics.Shader;
import android.graphics.Paint;
import android.graphics.LinearGradient;
import android.graphics.Color;
import android.graphics.Canvas;
import android.graphics.Bitmap;
import android.os.Process;
import android.util.Log;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

import dev.vortexnode.sbrowserx.extension.settings.SBrowserXTranslateSettingsActivity;
import dev.vortexnode.sbrowserx.extension.settings.SBrowserXExtensionsActivity;

public final class SBrowserXHooks {
    private static final String TAG = "SBrowserXHooks";

    /** Patched to true at build time by SBrowserXCorePatch when gradle.properties version contains "-test". */
    public static boolean isTestBuild() {
        return false;
    }

    // --- v1.0.0: Hot-path Reflection Caches (Zero per-frame Class.forName / getMethod overhead) ---
    private static volatile Object sDmuInstance;
    private static volatile Method sDmuIsDarkMode;
    private static volatile Method sDmuIsNightMode;
    private static volatile Method sDmuIsHighContrast;
    private static volatile Method sDmuIsApplyDefaultDark;
    private static volatile boolean sDmuInitDone;

    private static volatile Object sDfuInstance;
    private static volatile Method sDfuIsCompact;
    private static volatile boolean sDfuInitDone;

    private static volatile Method sDluIsFocus;
    private static volatile Method sDluIsLandscapeOrTablet;
    private static volatile boolean sDluInitDone;

    private static volatile Field sCompactFieldOffset;
    private static volatile Field sCompactFieldTopBar;
    private static volatile Method sCompactMethodShowTopBar;
    private static boolean sCompactNeedsRegionSync;
    private static float sCompactLastRegionSyncTy = -1.0f;
    private static volatile Object sBitmapLayerBottom;
    private static volatile Class<?> sBitmapLayerEnumCls;
    private static volatile Method sTabMethodUpdateBitmapLayer;
    private static volatile Method sTabMethodIsFullScreen;
    private static volatile Method sTabMethodIsLoading;
    private static volatile Class<?> sCachedTabDelegateCls;

    private static volatile Field sFieldTabWebDarkHandler;
    private static volatile Method sMethodWebDarkEvalJs;

    private static volatile Method sActGetCurrentTab;
    private static volatile Method sTabIsNewQuickAccess;
    private static volatile Method sTabGetUrl;
    private static volatile String sCachedBackdropKey;
    private static volatile Bitmap sCachedBackdropBitmap;
    private static volatile Bitmap sCachedBackdropBlurred;
    private static volatile boolean sStartPageBackdropActive;
    private static volatile boolean sStartPageTopBright;
    private static volatile int sStartPageTopAvgColor;
    private static volatile int sStartPageBotAvgColor;

    private static volatile boolean sSemBlurInitDone;
    private static volatile boolean sSemBlurUnsupported;
    private static volatile int sSemBlurModeWindow;
    private static volatile java.lang.reflect.Constructor<?> sSemBlurBuilderCtor;
    private static volatile Method sSemBlurSetRadius;
    private static volatile Method sSemBlurSetBgColor;
    private static volatile Method sSemBlurSetCornerRadius;
    private static volatile Method sSemBlurBuild;
    private static volatile Method sMajoSetBlurInfo;
    private static volatile Method sViewUtilClearBlur;
    private static volatile boolean sViewUtilClearBlurInitDone;

    private static void ensureDarkModeUtilsCache() {
        if (sDmuInitDone) return;
        sDmuInitDone = true;
        try {
            Class<?> dmu = Class.forName("com.sec.android.app.sbrowser.common.device.DarkModeUtils");
            sDmuInstance = dmu.getMethod("getInstance").invoke(null);
            sDmuIsDarkMode = dmu.getMethod("isDarkModeEnabled");
            sDmuIsNightMode = dmu.getMethod("isNightModeEnabled");
            sDmuIsHighContrast = dmu.getMethod("isHighContrastModeEnabled");
            sDmuIsApplyDefaultDark = dmu.getMethod("isApplyDefaultDarkModeEnabled");
        } catch (Throwable ignored) {}
    }
    private static volatile Object sActiveTransService;
    private static volatile WeakReference<Activity> sMainActivityRef = new WeakReference<>(null);

    private SBrowserXHooks() {}

    private static boolean isMainBrowserProcess() {
        try {
            if (Process.isIsolated()) return false;
            String processName = Application.getProcessName();
            return processName == null || !processName.contains(":");
        } catch (Throwable t) {
            return false;
        }
    }

    public static void onApplicationCreate(Application app) {
        if (app == null || !isMainBrowserProcess()) return;
        try {
            SBrowserXPrefs.init(app);
            onCommandLineCustomFeatures();
            SBrowserXStartPageServer.ensureStarted(app);
            SBrowserXSearchEngineManager.syncSearchEnginesJson(app);
            SBrowserXRestartManager.init(app);
            SBrowserXWebRtcManager.applyToProfile(app);
            SBrowserXBackupManager.runAutoBackupIfDue(app);
            SBrowserXGoogleTranslator.warmUpIfNeeded(app);
            new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
                try { SBrowserXBookmarkBackup.fetchMissingBookmarkIconsAsync(app); } catch (Throwable ignored) {}
            }, 4000L);
        } catch (Throwable t) {
            Log.e(TAG, "onApplicationCreate failed", t);
        }
    }

    private static final String COMPACT_STATUS_SCRIM_TAG = "sbrowserx_compact_status_scrim";
    private static volatile boolean sInCommandLineInit = false;
    private static volatile boolean sCommandLineCustomFeaturesApplied = false;
    private static volatile boolean sBlinkForceDarkAtBoot = false;
    private static int sLastMainWindowBgColor = 0;
    private static WeakReference<android.view.Window> sLastMainWindowRef = new WeakReference<>(null);

    public static void onMainActivityResume(Activity activity) {
        if (activity != null) {
            sMainActivityRef = new WeakReference<>(activity);
            SBrowserXStrings.updateUiContext(activity);
            syncDarkSplashAndWindowBackground(activity);
            applyCompactSystemBarPolish(activity);
            consumePendingHomepageNavigation(activity);
            ensureTerraceAutofillEnabled(activity);
            View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
            if (decor != null) {
                SBrowserXLogManager.installCrashHandler(activity);
                decor.postDelayed(() -> {
                    SBrowserXStartPageServer.onBrowserActivityResume(activity);
                    SBrowserXChangelogDialog.showIfNeeded(activity);
                    SBrowserXUpdateDialog.checkAndShowIfNeeded(activity);
                    SBrowserXLogManager.showPendingCrashDialogIfNeeded(activity);
                }, 950L);
            }
        }
    }

    public static boolean tryOpenNativeExtensionsManager(Activity activity, String extensionId) {
        // Only intercept the Extensions popup gear icon (null/empty extensionId); keep specific ?id=... WebUI intact
        if (activity == null || (extensionId != null && !extensionId.isEmpty())) return false;
        try {
            Intent intent = new Intent(activity, dev.vortexnode.sbrowserx.extension.settings.SBrowserXExtensionsActivity.class);
            activity.startActivity(intent);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    public static void handleMoreMenuExtensionsClick(Object appMenuMore) {
        if (appMenuMore == null) return;
        try {
            if (tryShowExtensionsPopupFromMoreMenu(appMenuMore)) {
                return;
            }
            appMenuMore.getClass().getMethod("launchExtensionsActivity").invoke(appMenuMore);
        } catch (Throwable t) {
            Log.w(TAG, "handleMoreMenuExtensionsClick failed", t);
        }
    }

    private static boolean tryShowExtensionsPopupFromMoreMenu(Object appMenuMore) {
        try {
            Activity act = null;
            Class<?> c = appMenuMore.getClass();
            while (c != null && c != Object.class && act == null) {
                try {
                    Field f = c.getDeclaredField("mActivity");
                    f.setAccessible(true);
                    Object o = f.get(appMenuMore);
                    if (o instanceof Activity) act = (Activity) o;
                } catch (NoSuchFieldException ignored) {}
                c = c.getSuperclass();
            }
            if (act == null || act.isFinishing() || act.isDestroyed()) return false;
            int anchorId = act.getResources().getIdentifier("action_more", "id", act.getPackageName());
            View anchor = anchorId != 0 ? act.findViewById(anchorId) : null;
            if (anchor == null && act.getWindow() != null) {
                anchor = act.getWindow().getDecorView();
            }
            Class<?> coord = Class.forName("com.sec.android.app.sbrowser.extensions.ExtensionsMenuCoordinator");
            Method show = coord.getMethod("show", Activity.class, View.class);
            Object res = show.invoke(null, act, anchor);
            return Boolean.TRUE.equals(res);
        } catch (Throwable t) {
            Log.w(TAG, "tryShowExtensionsPopupFromMoreMenu failed", t);
            return false;
        }
    }

    private static boolean isWindowOnQuickAccess(android.view.Window window) {
        try {
            Activity act = sMainActivityRef.get();
            if (act == null || act.isFinishing() || act.isDestroyed()) return false;
            if (window != null && act.getWindow() != window) return false;
            Method getTab = sActGetCurrentTab;
            if (getTab == null || !getTab.getDeclaringClass().isInstance(act)) {
                getTab = act.getClass().getMethod("getCurrentTab");
                sActGetCurrentTab = getTab;
            }
            Object tab = getTab.invoke(act);
            if (tab == null) return false;
            Method getUrl = sTabGetUrl;
            if (getUrl == null || !getUrl.getDeclaringClass().isInstance(tab)) {
                getUrl = tab.getClass().getMethod("getUrl");
                sTabGetUrl = getUrl;
            }
            Object urlObj = getUrl.invoke(tab);
            if (!(urlObj instanceof String)) return false;
            String u = (String) urlObj;
            return isNativeNewTabUrl(u) || isStartPageOmniboxUrl(u);
        } catch (Throwable ignored) {}
        return false;
    }

    private static void syncDarkSplashAndWindowBackground(Activity activity) {
        if (activity == null) return;
        try {
            boolean night = isBrowserNightMode(activity);
            if (night) {
                if (android.os.Build.VERSION.SDK_INT >= 33) {
                    try {
                        int themeId = activity.getResources().getIdentifier(
                                "SplashScreenTheme_Dark", "style", activity.getPackageName());
                        if (themeId == 0) {
                            themeId = activity.getResources().getIdentifier(
                                    "SplashScreenTheme.Dark", "style", activity.getPackageName());
                        }
                        if (themeId != 0) {
                            activity.getSplashScreen().setSplashScreenTheme(themeId);
                        }
                    } catch (Throwable ignored) {}
                }
                int darkBg = isAmoledBlackEnabled() ? 0xFF000000 : 0xFF17171A;
                syncMainWindowBackground(activity.getWindow(), darkBg);
            } else {
                if (android.os.Build.VERSION.SDK_INT >= 33) {
                    try {
                        activity.getSplashScreen().setSplashScreenTheme(0);
                    } catch (Throwable ignored) {}
                }
            }
        } catch (Throwable ignored) {}
    }

    private static void syncMainWindowBackground(android.view.Window window, int color) {
        if (window == null || color == 0) return;
        if (sStartPageBackdropActive) return;
        try {
            if (sLastMainWindowRef.get() != window || sLastMainWindowBgColor != color) {
                sLastMainWindowRef = new WeakReference<>(window);
                sLastMainWindowBgColor = color;
                window.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(color));
            }
        } catch (Throwable ignored) {}
    }

    private static final class CenterCropWallpaperDrawable extends android.graphics.drawable.Drawable {
        private final Bitmap bmp;
        private final int dimAlpha;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);

        CenterCropWallpaperDrawable(Bitmap bmp, int dimPercent) {
            this.bmp = bmp;
            this.dimAlpha = Math.max(0, Math.min(255, Math.round(dimPercent * 2.55f)));
        }

        @Override
        public void draw(Canvas canvas) {
            android.graphics.Rect b = getBounds();
            if (b.width() <= 0 || b.height() <= 0) return;
            if (bmp != null && !bmp.isRecycled()) {
                int bw = bmp.getWidth();
                int bh = bmp.getHeight();
                if (bw > 0 && bh > 0) {
                    float scale = Math.max((float) b.width() / bw, (float) b.height() / bh);
                    float dw = bw * scale;
                    float dh = bh * scale;
                    float left = b.left + (b.width() - dw) * 0.5f;
                    float top = b.top + (b.height() - dh) * 0.5f;
                    android.graphics.RectF dst = new android.graphics.RectF(left, top, left + dw, top + dh);
                    canvas.drawBitmap(bmp, null, dst, paint);
                }
            } else {
                canvas.drawColor(0xFF000000);
            }
            if (dimAlpha > 0) {
                canvas.drawColor(Color.argb(dimAlpha, 0, 0, 0));
            }
        }

        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
        @Override public void setColorFilter(android.graphics.ColorFilter cf) { paint.setColorFilter(cf); }
        @Override public int getOpacity() { return android.graphics.PixelFormat.OPAQUE; }
    }

    /**
     * Draws a pixel-aligned slice of the full-screen CENTER_CROP wallpaper directly onto
     * Samsung's status_bar_background (top) or navigation_bar_background (bottom, pre-blurred + frosted glass tint).
     */
    private static final class WindowSliceWallpaperDrawable extends android.graphics.drawable.Drawable {
        private final Bitmap bmp;
        private final int dimAlpha;
        private final int glassTintColor;
        private final boolean alignBottom;
        private final int fullW;
        private final int fullH;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);

        WindowSliceWallpaperDrawable(Bitmap bmp, int dimPercent, int glassTintColor, boolean alignBottom, int fullW, int fullH) {
            this.bmp = bmp;
            this.dimAlpha = Math.max(0, Math.min(255, Math.round(dimPercent * 2.55f)));
            this.glassTintColor = glassTintColor;
            this.alignBottom = alignBottom;
            this.fullW = Math.max(1, fullW);
            this.fullH = Math.max(1, fullH);
        }

        @Override
        public void draw(Canvas canvas) {
            android.graphics.Rect b = getBounds();
            if (b.width() <= 0 || b.height() <= 0) return;
            canvas.save();
            canvas.clipRect(b);
            if (bmp != null && !bmp.isRecycled()) {
                int bw = bmp.getWidth();
                int bh = bmp.getHeight();
                if (bw > 0 && bh > 0) {
                    int sw = Math.max(b.width(), fullW);
                    int sh = Math.max(b.height(), fullH);
                    float scale = Math.max((float) sw / bw, (float) sh / bh);
                    float dw = bw * scale;
                    float dh = bh * scale;
                    float left = (sw - dw) * 0.5f;
                    float top = (sh - dh) * 0.5f;
                    if (alignBottom) {
                        top -= (sh - b.height());
                    }
                    android.graphics.RectF dst = new android.graphics.RectF(left, top, left + dw, top + dh);
                    canvas.drawBitmap(bmp, null, dst, paint);
                }
            } else {
                canvas.drawColor(0xFF000000);
            }
            if (dimAlpha > 0) {
                canvas.drawColor(Color.argb(dimAlpha, 0, 0, 0));
            }
            if (glassTintColor != 0) {
                canvas.drawColor(glassTintColor);
            }
            canvas.restore();
        }

        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
        @Override public void setColorFilter(android.graphics.ColorFilter cf) { paint.setColorFilter(cf); }
        @Override public int getOpacity() { return android.graphics.PixelFormat.OPAQUE; }
    }

    private static Bitmap createFastBlurredBitmap(Bitmap src) {
        if (src == null || src.isRecycled()) return null;
        try {
            int tw = Math.max(20, src.getWidth() / 16);
            int th = Math.max(20, src.getHeight() / 16);
            Bitmap small = Bitmap.createScaledBitmap(src, tw, th, true);
            Bitmap out = small.copy(Bitmap.Config.ARGB_8888, true);
            if (small != src) small.recycle();
            int w = out.getWidth();
            int h = out.getHeight();
            int[] pix = new int[w * h];
            int[] tmp = new int[w * h];
            out.getPixels(pix, 0, w, 0, 0, w, h);
            // 2-pass 5x5 box blur on 1/12th scale gives silky ~60px frosted-glass blur in <3ms
            for (int pass = 0; pass < 3; pass++) {
                for (int y = 0; y < h; y++) {
                    int row = y * w;
                    for (int x = 0; x < w; x++) {
                        int r = 0, g = 0, b = 0, c = 0;
                        for (int dx = -2; dx <= 2; dx++) {
                            int nx = Math.max(0, Math.min(w - 1, x + dx));
                            int p = pix[row + nx];
                            r += (p >> 16) & 0xFF;
                            g += (p >> 8) & 0xFF;
                            b += p & 0xFF;
                            c++;
                        }
                        tmp[row + x] = 0xFF000000 | ((r / c) << 16) | ((g / c) << 8) | (b / c);
                    }
                }
                for (int y = 0; y < h; y++) {
                    for (int x = 0; x < w; x++) {
                        int r = 0, g = 0, b = 0, c = 0;
                        for (int dy = -2; dy <= 2; dy++) {
                            int ny = Math.max(0, Math.min(h - 1, y + dy));
                            int p = tmp[ny * w + x];
                            r += (p >> 16) & 0xFF;
                            g += (p >> 8) & 0xFF;
                            b += p & 0xFF;
                            c++;
                        }
                        pix[y * w + x] = 0xFF000000 | ((r / c) << 16) | ((g / c) << 8) | (b / c);
                    }
                }
            }
            out.setPixels(pix, 0, w, 0, 0, w, h);
            return out;
        } catch (Throwable ignored) {
            return src;
        }
    }

    private static Bitmap loadStartPageBackdropBitmap(Context ctx, java.io.File file) {
        try {
            String key = file.getAbsolutePath() + ":" + file.lastModified() + ":" + file.length();
            if (key.equals(sCachedBackdropKey) && sCachedBackdropBitmap != null && !sCachedBackdropBitmap.isRecycled()) {
                return sCachedBackdropBitmap;
            }
            android.graphics.BitmapFactory.Options opts = new android.graphics.BitmapFactory.Options();
            opts.inJustDecodeBounds = true;
            android.graphics.BitmapFactory.decodeFile(file.getAbsolutePath(), opts);
            int maxDim = 1440;
            int sample = 1;
            while (opts.outWidth / sample > maxDim || opts.outHeight / sample > maxDim) {
                sample *= 2;
            }
            android.graphics.BitmapFactory.Options dec = new android.graphics.BitmapFactory.Options();
            dec.inSampleSize = sample;
            dec.inPreferredConfig = Bitmap.Config.RGB_565;
            Bitmap bmp = android.graphics.BitmapFactory.decodeFile(file.getAbsolutePath(), dec);
            if (bmp != null) {
                sCachedBackdropKey = key;
                sCachedBackdropBitmap = bmp;
                sCachedBackdropBlurred = createFastBlurredBitmap(bmp);
            }
            return bmp;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static int computeStripBlendedColor(Bitmap bmp, boolean bottom, int dimPercent, int overlayArgb) {
        if (bmp == null || bmp.isRecycled()) return 0xFF000000;
        try {
            int w = bmp.getWidth();
            int h = bmp.getHeight();
            if (w <= 0 || h <= 0) return 0xFF000000;
            int stripH = Math.max(1, Math.round(h * 0.08f));
            int yStart = bottom ? Math.max(0, h - stripH) : 0;
            int yEnd = bottom ? h : stripH;
            int stepX = Math.max(1, w / 24);
            int stepY = Math.max(1, stripH / 6);
            long rSum = 0L, gSum = 0L, bSum = 0L;
            int count = 0;
            for (int y = yStart; y < yEnd; y += stepY) {
                for (int x = 0; x < w; x += stepX) {
                    int px = bmp.getPixel(x, y);
                    rSum += (px >> 16) & 0xFF;
                    gSum += (px >> 8) & 0xFF;
                    bSum += px & 0xFF;
                    count++;
                }
            }
            if (count == 0) return 0xFF000000;
            float dimF = 1.0f - Math.max(0, Math.min(80, dimPercent)) / 100.0f;
            float r = (rSum / (float) count) * dimF;
            float g = (gSum / (float) count) * dimF;
            float b = (bSum / (float) count) * dimF;
            if (overlayArgb != 0) {
                float oa = ((overlayArgb >>> 24) & 0xFF) / 255.0f;
                int or = (overlayArgb >> 16) & 0xFF;
                int og = (overlayArgb >> 8) & 0xFF;
                int ob = overlayArgb & 0xFF;
                r = r * (1f - oa) + or * oa;
                g = g * (1f - oa) + og * oa;
                b = b * (1f - oa) + ob * oa;
            }
            return Color.rgb(clampByte(Math.round(r)), clampByte(Math.round(g)), clampByte(Math.round(b)));
        } catch (Throwable ignored) {
            return 0xFF000000;
        }
    }

    private static boolean isTopStripBright(Bitmap bmp, int dimPercent) {
        if (bmp == null || bmp.isRecycled()) return false;
        try {
            int w = bmp.getWidth();
            int h = bmp.getHeight();
            if (w <= 0 || h <= 0) return false;
            int stripH = Math.max(1, Math.round(h * 0.08f));
            int stepX = Math.max(1, w / 24);
            int stepY = Math.max(1, stripH / 8);
            long lumSum = 0L;
            int samples = 0;
            for (int y = 0; y < stripH; y += stepY) {
                for (int x = 0; x < w; x += stepX) {
                    int px = bmp.getPixel(x, y);
                    int r = (px >> 16) & 0xFF;
                    int g = (px >> 8) & 0xFF;
                    int b = px & 0xFF;
                    lumSum += (r * 299L + g * 587L + b * 114L) / 1000L;
                    samples++;
                }
            }
            if (samples == 0) return false;
            float avgLum = (float) lumSum / samples;
            float factor = 1.0f - Math.max(0, Math.min(80, dimPercent)) / 100.0f;
            return (avgLum * factor) >= 165.0f;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean shouldTreatAsArticleForReaderButton(boolean isArticle) {
        if (isArticle) return true;
        try {
            Context ctx = SBrowserXPrefs.getAppContext();
            if (ctx != null && SBrowserXPrefs.isForceReaderModeEnabled(ctx)) {
                return true;
            }
        } catch (Throwable ignored) {}
        return false;
    }

    public static boolean tryHandleCloseLastTabToStartPage(Object tabObj) {
        try {
            Activity act = sMainActivityRef.get();
            if (act == null || act.isFinishing() || act.isDestroyed()) return false;
            if (!SBrowserXPrefs.isCloseLastTabStartPageEnabled(act)) return false;
            if (tabObj == null) return false;

            String url = null;
            try {
                Object uObj = tabObj.getClass().getMethod("getUrl").invoke(tabObj);
                if (uObj instanceof String) url = (String) uObj;
            } catch (Throwable ignored) {}
            if (isNativeNewTabUrl(url) || isStartPageOmniboxUrl(url)) {
                return false;
            }

            Field fMain = act.getClass().getDeclaredField("mMainView");
            fMain.setAccessible(true);
            Object mainView = fMain.get(act);
            if (mainView == null) return false;

            Object tabManager = mainView.getClass().getMethod("getTabManager").invoke(mainView);
            if (tabManager == null) return false;

            boolean isIncognito = false;
            try {
                isIncognito = Boolean.TRUE.equals(tabObj.getClass().getMethod("isIncognito").invoke(tabObj));
            } catch (Throwable ignored) {}

            Object listObj = tabManager.getClass().getMethod("getTabList", boolean.class).invoke(tabManager, isIncognito);
            if (!(listObj instanceof java.util.List<?>) || ((java.util.List<?>) listObj).size() > 1) {
                return false;
            }

            mainView.getClass().getMethod("loadHomePageWithNewTab", boolean.class, int.class)
                    .invoke(mainView, isIncognito, 0);
            try {
                Object showing = mainView.getClass().getMethod("isMultiTabShowing").invoke(mainView);
                if (showing instanceof Boolean && (Boolean) showing) {
                    mainView.getClass().getMethod("finishMultiTabMode").invoke(mainView);
                }
            } catch (Throwable ignored) {}
            return false;
        } catch (Throwable ignored) {}
        return false;
    }

    public static boolean tryHandleForcedReaderClick() {
        try {
            Activity act = sMainActivityRef.get();
            if (act == null || act.isFinishing() || act.isDestroyed()) return false;
            if (!SBrowserXPrefs.isForceReaderModeEnabled(act)) return false;
            Object curTab = act.getClass().getMethod("getCurrentTab").invoke(act);
            if (curTab != null) {
                try {
                    Object isReader = curTab.getClass().getMethod("isReaderPage").invoke(curTab);
                    if (Boolean.TRUE.equals(isReader)) return false;
                } catch (Throwable ignored) {}
                try {
                    Object isArt = curTab.getClass().getMethod("isArticleAvailable").invoke(curTab);
                    if (Boolean.TRUE.equals(isArt)) return false;
                } catch (Throwable ignored) {}
            }
            SBrowserXReaderMode.toggle(act);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void onSearchWindowVisibilityChanged(boolean showing) {
        try {

            if (!isCompactLayoutActive()) return;
            Activity act = sMainActivityRef.get();
            if (act == null || act.isFinishing() || act.isDestroyed()) return;
            android.view.Window win = act.getWindow();
            if (win == null) return;
            View decor = win.getDecorView();
            if (decor == null) return;
            int stId = act.getResources().getIdentifier("status_bar_background", "id", act.getPackageName());
            if (stId != 0) {
                View stView = decor.findViewById(stId);
                if (stView != null) {
                    stView.setAlpha(showing ? 0f : 1f);
                }
            }
            if (showing) {
                boolean night = isBrowserNightMode(act);
                syncStatusBarIconAppearance(win, !night);
            } else if (sStartPageBackdropActive) {
                syncStatusBarIconAppearance(win, sStartPageTopBright);
            }
        } catch (Throwable ignored) {}
    }

    public static void syncStartPageStatusBarIconsFromBitmap(Bitmap bmp, int dimPercent, boolean isAmoled) {
        try {
            boolean darkIcons = !isAmoled && bmp != null && !bmp.isRecycled() && isTopStripBright(bmp, dimPercent);
            sStartPageTopBright = darkIcons;
            Activity act = sMainActivityRef.get();
            if (act == null || act.isFinishing() || act.isDestroyed()) return;
            android.view.Window win = act.getWindow();
            if (win != null) {
                syncStatusBarIconAppearance(win, darkIcons);
            }
            if (sStartPageBackdropActive) {
                applyStartPageSystemBarViews(act, true, darkIcons);
            }
        } catch (Throwable ignored) {}
    }

    public static void refreshStartPageBackdropIfActive() {
        try {
            if (!sStartPageBackdropActive) return;
            sCachedBackdropKey = null;
            Activity act = sMainActivityRef.get();
            if (act == null || act.isFinishing() || act.isDestroyed()) return;
            if (android.os.Looper.myLooper() == android.os.Looper.getMainLooper()) {
                syncStartPageWindowBackdrop(true);
            } else {
                act.runOnUiThread(() -> syncStartPageWindowBackdrop(true));
            }
        } catch (Throwable ignored) {}
    }

    public static void ensureCompactStartPageNavBar() {
        try {
            if (!isCompactLayoutActive()) return;
            Activity act = sMainActivityRef.get();
            if (act == null || act.isFinishing() || act.isDestroyed()) return;
            if (!SBrowserXPrefs.isStartPageEnabled(act)) return;
            if (!sStartPageBackdropActive) {
                syncStartPageWindowBackdrop(true);
                return;
            }
            android.view.Window win = act.getWindow();
            if (win == null || win.getDecorView() == null) return;
            int navId = act.getResources().getIdentifier("navigation_bar_background", "id", act.getPackageName());
            if (navId != 0) {
                View navView = win.getDecorView().findViewById(navId);
                if (navView != null) {
                    android.graphics.drawable.Drawable bg = navView.getBackground();
                    boolean ok = (bg instanceof WindowSliceWallpaperDrawable)
                            || (sCachedBackdropBitmap == null
                                && bg instanceof android.graphics.drawable.ColorDrawable
                                && ((android.graphics.drawable.ColorDrawable) bg).getColor() == 0xFF000000);
                    if (!ok) {
                        applyStartPageSystemBarViews(act, true, sStartPageTopBright);
                    }
                }
            }
        } catch (Throwable ignored) {}
    }

    private static void syncStatusBarIconAppearance(android.view.Window window, boolean darkIcons) {
        if (window == null) return;
        try {
            if (android.os.Build.VERSION.SDK_INT >= 30) {
                android.view.WindowInsetsController wic = window.getInsetsController();
                if (wic != null) {
                    int mask = android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS;
                    wic.setSystemBarsAppearance(darkIcons ? mask : 0, mask);
                }
            } else {
                View decor = window.getDecorView();
                if (decor != null) {
                    int flags = decor.getSystemUiVisibility();
                    if (darkIcons) {
                        flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                    } else {
                        flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                    }
                    decor.setSystemUiVisibility(flags);
                }
            }
        } catch (Throwable ignored) {}
    }

    private static int getStartPageNavGlassColor(Context ctx) {
        if (!isBottomBarBlurEnabled() || isCompactLayoutActive()) {
            return 0x00000000;
        }
        int rgb = normalizeGlassBaseRgb(0xFF000000);
        int navAlpha = clampByte(Math.round(getGlassBaseAlpha() * 1.08f));
        return withAlpha(rgb, navAlpha);
    }

    private static volatile boolean sNavBlurResolved;
    private static volatile Method sNavSetBlurInfoMethod;
    private static volatile java.lang.reflect.Constructor<?> sNavBlurBuilderCtor;
    private static volatile Method sNavBlurSetRadiusMethod;
    private static volatile Method sNavBlurSetBgColorMethod;
    private static volatile Method sNavBlurBuildMethod;

    private static void ensureNavBlurReflection() {
        if (sNavBlurResolved) return;
        synchronized (SBrowserXHooks.class) {
            if (sNavBlurResolved) return;
            try {
                Class<?> infoCls = Class.forName("android.view.SemBlurInfo");
                Method setBlur = View.class.getMethod("semSetBlurInfo", infoCls);
                Class<?> builderCls = Class.forName("android.view.SemBlurInfo$Builder");
                java.lang.reflect.Constructor<?> ctor = builderCls.getConstructor(int.class);
                Method setRadius = null;
                Method setBg = null;
                try { setRadius = builderCls.getMethod("setRadius", int.class); } catch (Throwable ignored) {}
                try { setBg = builderCls.getMethod("setBackgroundColor", int.class); } catch (Throwable ignored) {}
                Method build = builderCls.getMethod("build");

                sNavSetBlurInfoMethod = setBlur;
                sNavBlurBuilderCtor = ctor;
                sNavBlurSetRadiusMethod = setRadius;
                sNavBlurSetBgColorMethod = setBg;
                sNavBlurBuildMethod = build;
            } catch (Throwable ignored) {
                // Device does not expose SemBlurInfo API.
            } finally {
                sNavBlurResolved = true;
            }
        }
    }

    private static void applyOneUiNavBlur(View navView, boolean enable, int tintColor) {
        if (navView == null) return;
        try {
            ensureNavBlurReflection();
            Method setBlur = sNavSetBlurInfoMethod;
            if (setBlur == null) return;
            if (!enable) {
                setBlur.invoke(navView, new Object[] { null });
                return;
            }
            java.lang.reflect.Constructor<?> ctor = sNavBlurBuilderCtor;
            Method build = sNavBlurBuildMethod;
            if (ctor == null || build == null) return;
            Object builder = ctor.newInstance(0); // BLUR_MODE_WINDOW = 0
            Method setRadius = sNavBlurSetRadiusMethod;
            if (setRadius != null) {
                try { setRadius.invoke(builder, 64); } catch (Throwable ignored) {}
            }
            Method setBg = sNavBlurSetBgColorMethod;
            if (setBg != null) {
                try { setBg.invoke(builder, tintColor); } catch (Throwable ignored) {}
            }
            Object info = build.invoke(builder);
            setBlur.invoke(navView, info);
        } catch (Throwable ignored) {}
    }

    private static void applyStartPageSystemBarViews(Activity act, boolean onStartPage, boolean brightTop) {
        if (act == null) return;
        try {
            android.view.Window win = act.getWindow();
            if (win == null) return;
            if (android.os.Build.VERSION.SDK_INT >= 29) {
                win.setStatusBarContrastEnforced(false);
                win.setNavigationBarContrastEnforced(false);
            }
            View decor = win.getDecorView();
            String pkg = act.getPackageName();
            if (onStartPage) {
                int navColor = getStartPageNavGlassColor(act);
                win.setStatusBarColor(0x00000000);
                win.setNavigationBarColor(0x00000000);
                syncStatusBarIconAppearance(win, brightTop);
                syncSystemBarIconAppearance(win, true); // white nav buttons on dark frosted glass
                if (decor != null && pkg != null) {
                    int fullW = decor.getWidth() > 0 ? decor.getWidth() : act.getResources().getDisplayMetrics().widthPixels;
                    int fullH = decor.getHeight() > 0 ? decor.getHeight() : act.getResources().getDisplayMetrics().heightPixels;
                    int dim = SBrowserXPrefs.getStartPageWallpaperDim(act);
                    Bitmap bmp = sCachedBackdropBitmap;
                    Bitmap blurred = sCachedBackdropBlurred != null ? sCachedBackdropBlurred : bmp;

                    int stId = act.getResources().getIdentifier("status_bar_background", "id", pkg);
                    if (stId != 0) {
                        View stView = decor.findViewById(stId);
                        if (stView != null) {
                            boolean compactSt = isCompactLayoutActive();
                            if (bmp != null && !bmp.isRecycled()) {
                                stView.setBackground(new WindowSliceWallpaperDrawable(bmp, dim, 0, false, fullW, fullH));
                            } else {
                                stView.setBackgroundColor(compactSt ? 0xFF000000 : 0x00000000);
                            }
                        }
                    }
                    int navId = act.getResources().getIdentifier("navigation_bar_background", "id", pkg);
                    if (navId != 0) {
                        View navView = decor.findViewById(navId);
                        if (navView == null && isCompactLayoutActive()) {
                            try {
                                Class<?> dlu = Class.forName("com.sec.android.app.sbrowser.common.device.DeviceLayoutUtil");
                                Method getNav = dlu.getDeclaredMethod("getNavigationBarView", android.view.Window.class);
                                getNav.setAccessible(true);
                                Object v = getNav.invoke(null, win);
                                if (v instanceof View) navView = (View) v;
                            } catch (Throwable ignored) {}
                        }
                        if (navView != null) {
                            if (android.os.Build.VERSION.SDK_INT >= 31) {
                                try { navView.setRenderEffect(null); } catch (Throwable ignored) {}
                            }
                            applyOneUiNavBlur(navView, false, 0);
                            boolean compact = isCompactLayoutActive();
                            if (!compact && isBottomBarBlurEnabled()) {
                                // Bottombar already extends down behind the system nav buttons with live Chromium blur.
                                // Keep navigation_bar_background 100% transparent so the blur continues seamlessly to the bottom edge.
                                navView.setBackgroundColor(0x00000000);
                            } else if (compact && bmp != null && !bmp.isRecycled()) {
                                navView.setBackground(new WindowSliceWallpaperDrawable(bmp, dim, 0x26000000, true, fullW, fullH));
                            } else if (compact) {
                                navView.setBackgroundColor(0xFF000000);
                            } else {
                                navView.setBackgroundColor(0x00000000);
                            }
                        }
                    }
                }
            } else {
                boolean night = isBrowserNightMode(act);
                int c = night ? (isAmoledBlackEnabled() ? 0xFF000000 : 0xFF141418) : 0xFFFFFFFF;
                boolean transparentForBlur = !isCompactLayoutActive() && isBottomBarBlurEnabled();
                int stBg = transparentForBlur ? 0x00000000 : c;
                int navBg = transparentForBlur ? 0x00000000 : c;
                win.setStatusBarColor(stBg);
                win.setNavigationBarColor(navBg);
                syncStatusBarIconAppearance(win, !night);
                syncSystemBarIconAppearance(win, night);
                if (decor != null && pkg != null) {
                    int stId = act.getResources().getIdentifier("status_bar_background", "id", pkg);
                    if (stId != 0) {
                        View stView = decor.findViewById(stId);
                        if (stView != null) stView.setBackgroundColor(stBg);
                    }
                    int navId = act.getResources().getIdentifier("navigation_bar_background", "id", pkg);
                    if (navId != 0) {
                        View navView = decor.findViewById(navId);
                        if (navView != null) {
                            if (android.os.Build.VERSION.SDK_INT >= 31) {
                                try { navView.setRenderEffect(null); } catch (Throwable ignored) {}
                            }
                            applyOneUiNavBlur(navView, false, 0);
                            navView.setBackgroundColor(navBg);
                        }
                    }
                }
            }
        } catch (Throwable ignored) {}
    }

    private static final java.util.concurrent.ExecutorService sBackdropExecutor =
            java.util.concurrent.Executors.newSingleThreadExecutor();

    public static void syncStartPageWindowBackdrop(final boolean onStartPage) {
        try {
            final Activity act = sMainActivityRef.get();
            if (act == null || act.isFinishing() || act.isDestroyed()) return;
            if (!onStartPage) {
                final boolean wasActive = sStartPageBackdropActive;
                act.runOnUiThread(() -> {
                    try {
                        android.view.Window win = act.getWindow();
                        if (win == null) return;
                        boolean night = isBrowserNightMode(act);
                        if (!wasActive && !sStartPageBackdropActive) {
                            syncStatusBarIconAppearance(win, !night);
                            return;
                        }
                        sStartPageBackdropActive = false;
                        sLastMainWindowBgColor = 0;
                        int c = night ? (isAmoledBlackEnabled() ? 0xFF000000 : 0xFF121212) : 0xFFFFFFFF;
                        win.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(c));
                        sLastMainWindowBgColor = c;
                        applyStartPageSystemBarViews(act, false, false);
                    } catch (Throwable ignored) {}
                });
                return;
            }
            final Context appCtx = act.getApplicationContext();
            sBackdropExecutor.execute(() -> {
                try {
                    String mode = SBrowserXPrefs.getStartPageWallpaperMode(appCtx);
                    if (SBrowserXStartPageServer.WALLPAPER_AMOLED.equals(mode)) {
                        sCachedBackdropBitmap = null;
                        sCachedBackdropBlurred = null;
                        sStartPageTopAvgColor = 0xFF000000;
                        sStartPageBotAvgColor = 0xFF000000;
                        act.runOnUiThread(() -> {
                            try {
                                if (act.isFinishing() || act.isDestroyed()) return;
                                android.view.Window win = act.getWindow();
                                if (win == null) return;
                                sStartPageBackdropActive = true;
                                sStartPageTopBright = false;
                                sLastMainWindowBgColor = 0;
                                win.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(0xFF000000));
                                applyStartPageSystemBarViews(act, true, false);
                                View dView = win.getDecorView();
                                if (dView != null) {
                                    dView.postDelayed(() -> {
                                        if (sStartPageBackdropActive) {
                                            applyStartPageSystemBarViews(act, true, sStartPageTopBright);
                                        }
                                    }, 140L);
                                }
                            } catch (Throwable ignored) {}
                        });
                        return;
                    }
                    java.io.File wpFile = null;
                    if (SBrowserXStartPageServer.WALLPAPER_LOCAL.equals(mode)) {
                        wpFile = SBrowserXStartPageServer.getLocalWallpaperFile(appCtx);
                    } else if (SBrowserXStartPageServer.WALLPAPER_ONLINE.equals(mode)) {
                        wpFile = SBrowserXStartPageServer.getOnlineWallpaperFile(appCtx);
                    } else if (SBrowserXStartPageServer.WALLPAPER_SAMSUNG.equals(mode)) {
                        wpFile = SBrowserXStartPageServer.getSamsungWallpaperFile(appCtx);
                    }
                    if (wpFile == null || !wpFile.exists() || wpFile.length() == 0L) return;
                    final Bitmap bmp = loadStartPageBackdropBitmap(appCtx, wpFile);
                    if (bmp == null) return;
                    final int dim = SBrowserXPrefs.getStartPageWallpaperDim(appCtx);
                    final boolean brightTop = isTopStripBright(bmp, dim);
                    final int navOverlay = getStartPageNavGlassColor(appCtx);
                    sStartPageTopAvgColor = computeStripBlendedColor(bmp, false, dim, 0);
                    sStartPageBotAvgColor = computeStripBlendedColor(bmp, true, dim, navOverlay);
                    act.runOnUiThread(() -> {
                        try {
                            if (act.isFinishing() || act.isDestroyed()) return;
                            android.view.Window win = act.getWindow();
                            if (win == null) return;
                            sStartPageBackdropActive = true;
                            sStartPageTopBright = brightTop;
                            sLastMainWindowBgColor = 0;
                            win.setBackgroundDrawable(new CenterCropWallpaperDrawable(bmp, dim));
                            applyStartPageSystemBarViews(act, true, brightTop);
                            View dView = win.getDecorView();
                            if (dView != null) {
                                dView.postDelayed(() -> {
                                    if (sStartPageBackdropActive) {
                                        applyStartPageSystemBarViews(act, true, sStartPageTopBright);
                                    }
                                }, 140L);
                            }
                        } catch (Throwable ignored) {}
                    });
                } catch (Throwable ignored) {}
            });
        } catch (Throwable ignored) {}
    }

    private static void syncSystemBarIconAppearance(android.view.Window window, boolean darkBg) {
        if (window == null) return;
        try {
            if (android.os.Build.VERSION.SDK_INT >= 30) {
                android.view.WindowInsetsController wic = window.getInsetsController();
                if (wic != null) {
                    int mask = android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                    wic.setSystemBarsAppearance(darkBg ? 0 : mask, mask);
                }
            }
            View decor = window.getDecorView();
            if (decor != null) {
                int flags = decor.getSystemUiVisibility();
                if (darkBg) {
                    flags &= ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                } else {
                    flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                }
                decor.setSystemUiVisibility(flags);
            }
        } catch (Throwable ignored) {}
    }

    public static boolean shouldPreserveStartPageSystemBars(android.view.Window window) {
        if (!sStartPageBackdropActive || window == null) return false;
        try {
            Activity act = sMainActivityRef.get();
            if (act == null || act.getWindow() != window) return false;
            return isWindowOnQuickAccess(window);
        } catch (Throwable ignored) {}
        return false;
    }

    public static int adjustApi35NavBarColor(android.view.Window window, int stockColor) {
        try {
            if (window != null) {
                if (android.os.Build.VERSION.SDK_INT >= 28) {
                    window.setNavigationBarDividerColor(0x00000000);
                }
                if (android.os.Build.VERSION.SDK_INT >= 29) {
                    window.setNavigationBarContrastEnforced(false);
                }
            }
            Context ctx = window != null ? window.getContext() : SBrowserXPrefs.getAppContext();
            boolean night = isBrowserNightMode(ctx);
            if (isWindowOnQuickAccess(window)) {
                if (isCompactLayoutActive() && !sStartPageBackdropActive && ctx != null && SBrowserXPrefs.isStartPageEnabled(ctx)) {
                    syncStartPageWindowBackdrop(true);
                } else if (sStartPageBackdropActive && window != null && window.getDecorView() != null) {
                    final Activity act = sMainActivityRef.get();
                    if (act != null) {
                        window.getDecorView().post(() -> {
                            if (sStartPageBackdropActive) {
                                applyStartPageSystemBarViews(act, true, sStartPageTopBright);
                            }
                        });
                    }
                }
                return 0x00000000;
            }
            if (isCompactLayoutActive()) {
                syncSystemBarIconAppearance(window, night);
                clearSystemBarFadeWindow(window);
                if (window != null && window.getDecorView() != null) {
                    final android.view.Window wRef = window;
                    window.getDecorView().post(() -> clearSystemBarFadeWindow(wRef));
                }
                int c = night
                        ? (isAmoledBlackEnabled() ? 0xFF000000 : 0xFF121212)
                        : 0xFFFFFFFF;
                syncMainWindowBackground(window, c);
                return c;
            }
            if (isBottomBarBlurEnabled()) {
                // Keep navigation_bar_background transparent so Bottombar's live Chromium blur extends to the bottom edge.
                syncSystemBarIconAppearance(window, night);
                return 0x00000000;
            }
            if (night) {
                return isAmoledBlackEnabled() ? 0xFF000000 : 0xFF141418;
            }
        } catch (Throwable ignored) {}
        return stockColor;
    }

    public static boolean adjustApi35NavBarDarkIconFlag(boolean stockDarkIcon) {
        try {
            if (isCompactLayoutActive()) {
                if (sStartPageBackdropActive) return false;
                Context ctx = SBrowserXPrefs.getAppContext();
                return !isBrowserNightMode(ctx);
            }
        } catch (Throwable ignored) {}
        return stockDarkIcon;
    }

    public static int adjustApi35StatusBarColor(android.view.Window window, int stockColor) {
        try {
            if (window != null && android.os.Build.VERSION.SDK_INT >= 29) {
                window.setStatusBarContrastEnforced(false);
            }
            Context ctx = window != null ? window.getContext() : SBrowserXPrefs.getAppContext();
            if (isWindowOnQuickAccess(window)) {
                if (sStartPageBackdropActive && window != null && window.getDecorView() != null) {
                    final Activity act = sMainActivityRef.get();
                    if (act != null) {
                        window.getDecorView().post(() -> {
                            if (sStartPageBackdropActive) {
                                applyStartPageSystemBarViews(act, true, sStartPageTopBright);
                            }
                        });
                    }
                    if (!isCompactLayoutActive() && sStartPageTopAvgColor != 0) {
                        return sStartPageTopAvgColor;
                    }
                }
                return 0x00000000;
            }
            boolean night = isBrowserNightMode(ctx);
            if (isCompactLayoutActive()) {
                clearSystemBarFadeWindow(window);
                if (window != null && window.getDecorView() != null) {
                    final android.view.Window wRef = window;
                    window.getDecorView().post(() -> clearSystemBarFadeWindow(wRef));
                }
                int c = night
                        ? (isAmoledBlackEnabled() ? 0xFF000000 : 0xFF121212)
                        : 0xFFFFFFFF;
                syncStatusBarIconAppearance(window, !night);
                syncMainWindowBackground(window, c);
                return c;
            }
            if (stockColor == 0 && isBottomBarBlurEnabled()) {
                // Preserve stock transparent status bar so Chromium's live BITMAP_LAYER_TOPBAR blur shows on scroll
                syncStatusBarIconAppearance(window, !night);
                return 0x00000000;
            }
            if (night) {
                syncStatusBarIconAppearance(window, false);
                return isAmoledBlackEnabled() ? 0xFF000000 : 0xFF141418;
            }
            boolean brightStock = (stockColor == 0)
                    || ((stockColor >>> 24) >= 0x80
                        && ((((stockColor >> 16) & 0xFF) * 299
                            + ((stockColor >> 8) & 0xFF) * 587
                            + (stockColor & 0xFF) * 114) / 1000) >= 150);
            syncStatusBarIconAppearance(window, brightStock);
        } catch (Throwable ignored) {}
        return stockColor;
    }

    public static void setStatusBarViewBgIfNotStartPage(View view, int color) {
        if (view == null) return;
        try {
            if (sStartPageBackdropActive) {
                android.graphics.drawable.Drawable bg = view.getBackground();
                if (bg instanceof WindowSliceWallpaperDrawable) {
                    return;
                }
                if (bg instanceof android.graphics.drawable.ColorDrawable
                        && ((android.graphics.drawable.ColorDrawable) bg).getColor() == 0xFF000000) {
                    return;
                }
            }
        } catch (Throwable ignored) {}
        view.setBackgroundColor(color);
    }

    public static void clearSystemBarFadeContext(Context ctx) {
        if (ctx == null) return;
        try {
            Activity act = null;
            if (ctx instanceof Activity) {
                act = (Activity) ctx;
            } else {
                Class<?> au = Class.forName("com.sec.android.app.sbrowser.common.device.ActivityUtil");
                Object a = au.getMethod("getActivity", Context.class).invoke(null, ctx);
                if (a instanceof Activity) act = (Activity) a;
            }
            if (act != null) {
                clearSystemBarFadeWindow(act.getWindow());
            }
        } catch (Throwable ignored) {}
    }

    public static void clearSystemBarFadeWindow(android.view.Window win) {
        if (win == null) return;
        try {
            if (android.os.Build.VERSION.SDK_INT >= 28) {
                win.setNavigationBarDividerColor(0x00000000);
            }
            if (android.os.Build.VERSION.SDK_INT >= 29) {
                win.setNavigationBarContrastEnforced(false);
                win.setStatusBarContrastEnforced(false);
            }
            View decor = win.getDecorView();
            if (decor == null) return;
            Context ctx = win.getContext();
            String pkg = ctx != null ? ctx.getPackageName() : null;
            if (pkg == null) return;
            for (String idName : new String[] {
                    "navigation_bar_background_for_multi_tab",
                    "status_bar_background_for_multi_tab",
                    "toolbar_shadow"
            }) {
                int id = ctx.getResources().getIdentifier(idName, "id", pkg);
                if (id != 0) {
                    View barView = decor.findViewById(id);
                    if (barView != null) {
                        barView.setBackgroundColor(0x00000000);
                        barView.setVisibility(View.GONE);
                    }
                }
            }
            if (decor instanceof android.view.ViewGroup && isCompactLayoutActive()) {
                sweepCompactBarOverlays(decor, ctx, pkg);
            }
            if (decor instanceof android.view.ViewGroup) {
                applyMaterialYouToBrowserBars(decor, ctx, pkg);
            }
        } catch (Throwable ignored) {}
    }

    private static void sweepCompactBarOverlays(View root, Context ctx, String pkg) {
        if (!(root instanceof android.view.ViewGroup) || ctx == null || pkg == null) return;
        android.view.ViewGroup decor = (android.view.ViewGroup) root;
        int decorW = decor.getWidth();
        int decorH = decor.getHeight();
        float density = ctx.getResources().getDisplayMetrics().density;
        int maxBarH = Math.round(120f * density);
        int edgeTol = Math.round(12f * density);
        int navId = ctx.getResources().getIdentifier("navigation_bar_background", "id", pkg);
        int statusId = ctx.getResources().getIdentifier("status_bar_background", "id", pkg);
        int mainLayoutId = ctx.getResources().getIdentifier("main_layout", "id", pkg);
        int contentLayoutId = ctx.getResources().getIdentifier("content_layout", "id", pkg);
        int tabHolderId = ctx.getResources().getIdentifier("sbrowser_tab_holder", "id", pkg);
        int toolbarId = ctx.getResources().getIdentifier("toolbar_main_layout", "id", pkg);
        int bottombarId = ctx.getResources().getIdentifier("bottombar_layout", "id", pkg);
        int bottombarMainId = ctx.getResources().getIdentifier("bottombar_main_layout", "id", pkg);
        int toolbarCompactId = ctx.getResources().getIdentifier("toolbar_compact", "id", pkg);

        java.util.ArrayDeque<View> queue = new java.util.ArrayDeque<>();
        queue.add(decor);
        while (!queue.isEmpty()) {
            View v = queue.poll();
            if (v == null) continue;
            if (v != decor) {
                int vid = v.getId();
                boolean protectedId = (vid == android.R.id.content || vid == navId || vid == statusId
                        || vid == mainLayoutId || vid == contentLayoutId || vid == tabHolderId
                        || vid == toolbarCompactId);
                if (vid == android.R.id.navigationBarBackground || vid == android.R.id.statusBarBackground) {
                    v.setBackgroundColor(0x00000000);
                    v.setVisibility(View.GONE);
                } else if (!protectedId) {
                    android.graphics.drawable.Drawable bg = v.getBackground();
                    android.graphics.drawable.Drawable fg = v.getForeground();
                    boolean isOverlayBg = isSuspiciousOverlayDrawable(bg);
                    boolean isOverlayFg = isSuspiciousOverlayDrawable(fg);
                    if (isOverlayBg || isOverlayFg) {
                        int vw = v.getWidth();
                        int vh = v.getHeight();
                        int[] loc = new int[2];
                        v.getLocationInWindow(loc);
                        int bottom = loc[1] + vh;
                        boolean isDecorDirect = (v.getParent() == decor && !(v instanceof android.view.ViewGroup));
                        boolean isBottomStrip = (decorW > 0 && decorH > 0
                                && vw >= (decorW * 9) / 10
                                && vh > 0 && vh <= maxBarH
                                && (bottom >= decorH - edgeTol || loc[1] <= edgeTol));
                        if (isDecorDirect || isBottomStrip) {
                            if (isOverlayBg) v.setBackgroundColor(0x00000000);
                            if (isOverlayFg) v.setForeground(null);
                            if (!(v instanceof android.view.ViewGroup)) {
                                v.setVisibility(View.GONE);
                            }
                        }
                    }
                }
            }
            if (v instanceof android.view.ViewGroup) {
                android.view.ViewGroup vg = (android.view.ViewGroup) v;
                int cnt = vg.getChildCount();
                for (int i = 0; i < cnt; i++) {
                    queue.add(vg.getChildAt(i));
                }
            }
        }
    }

    private static boolean isSuspiciousOverlayDrawable(android.graphics.drawable.Drawable d) {
        if (d == null) return false;
        return (d instanceof android.graphics.drawable.GradientDrawable
                || d instanceof android.graphics.drawable.BitmapDrawable
                || d instanceof android.graphics.drawable.LayerDrawable
                || d instanceof android.graphics.drawable.NinePatchDrawable
                || d instanceof android.graphics.drawable.InsetDrawable
                || d instanceof android.graphics.drawable.StateListDrawable
                || d instanceof android.graphics.drawable.DrawableWrapper);
    }

    private static void disableAutofillTree(View v) {
        if (v == null || android.os.Build.VERSION.SDK_INT < 26) return;
        try {
            if (v instanceof android.widget.EditText) {
                v.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
                v.setAutofillHints((String[]) null);
            } else if (v instanceof ViewGroup) {
                v.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS);
                ViewGroup vg = (ViewGroup) v;
                for (int i = 0; i < vg.getChildCount(); i++) {
                    disableAutofillTree(vg.getChildAt(i));
                }
            }
        } catch (Throwable ignored) {}
    }

    public static void disableAutofillOnUrlBar(View v) {
        if (v == null || android.os.Build.VERSION.SDK_INT < 26) return;
        try {
            v.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
            v.setAutofillHints((String[]) null);
        } catch (Throwable ignored) {}
    }

    public static void disableAutofillOnLocationBar(Object locationBarObj) {
        if (locationBarObj == null || android.os.Build.VERSION.SDK_INT < 26) return;
        try {
            Object target = locationBarObj;
            try {
                target = locationBarObj.getClass().getMethod("getLocationBar").invoke(locationBarObj);
                if (target == null) target = locationBarObj;
            } catch (NoSuchMethodException ignored) {}
            Object parentObj = target.getClass().getMethod("getUrlBarParent").invoke(target);
            if (parentObj instanceof View) {
                disableAutofillTree((View) parentObj);
            }
        } catch (Throwable ignored) {}
    }

    private static volatile boolean sCachedAutofillEnabled = false;
    private static volatile long sCachedAutofillCheckMs = 0L;

    private static boolean hasActiveSystemAutofillService(Context ctx) {
        long now = android.os.SystemClock.uptimeMillis();
        if (sCachedAutofillCheckMs != 0L && (now - sCachedAutofillCheckMs) < 3000L) {
            return sCachedAutofillEnabled;
        }
        boolean enabled = false;
        Context[] candidates = new Context[] { ctx, sMainActivityRef.get(), SBrowserXPrefs.getAppContext() };
        for (Context c : candidates) {
            if (c == null) continue;
            try {
                android.view.autofill.AutofillManager afm = c.getSystemService(android.view.autofill.AutofillManager.class);
                if (afm != null && afm.isEnabled()) {
                    enabled = true;
                    break;
                }
            } catch (Throwable ignored) {}
        }
        sCachedAutofillEnabled = enabled;
        sCachedAutofillCheckMs = now;
        return enabled;
    }

    public static boolean shouldEnableAutofillManagerWrapper(boolean isDisabled) {
        return !isDisabled;
    }

    public static boolean shouldUseTerraceAutofill(View view, boolean stockPersonalDataSyncFlag) {
        if (!sTerracePersonalDataSyncSynced) {
            ensureTerraceAutofillEnabled(view != null ? view.getContext() : null);
        }
        if (stockPersonalDataSyncFlag) return true;
        return hasActiveSystemAutofillService(view != null ? view.getContext() : null);
    }

    public static boolean adjustImportantForAutofill(View view, boolean stockImportant) {
        if (stockImportant) return true;
        return hasActiveSystemAutofillService(view != null ? view.getContext() : null);
    }

    public static boolean shouldHideMultiTabNavFade(View view, boolean forMultiTab) {
        return forMultiTab && isCompactLayoutActive();
    }

    private static volatile boolean sTerracePersonalDataSyncSynced = false;
    private static volatile boolean sTerraceAutofillRetryPosted = false;

    private static boolean isTerraceInitialized() {
        try {
            Class<?> helperCls = Class.forName("com.sec.terrace.TerraceHelper");
            Object helper = helperCls.getMethod("getInstance").invoke(null);
            if (helper == null) return false;
            return Boolean.TRUE.equals(helperCls.getMethod("isInitialized").invoke(helper));
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void ensureTerraceAutofillEnabled(Context ctx) {
        if (sTerracePersonalDataSyncSynced) return;
        if (!hasActiveSystemAutofillService(ctx)) return;
        if (!isTerraceInitialized()) {
            if (!sTerraceAutofillRetryPosted) {
                sTerraceAutofillRetryPosted = true;
                try {
                    new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
                        sTerraceAutofillRetryPosted = false;
                        ensureTerraceAutofillEnabled(null);
                    }, 800L);
                } catch (Throwable ignored) {
                    sTerraceAutofillRetryPosted = false;
                }
            }
            return;
        }
        try {
            Class<?> bridge = Class.forName("com.sec.terrace.browser.prefs.TerracePrefServiceBridge");
            Method setSyncFlag = bridge.getMethod("setPersonalDataSyncSetFlag", boolean.class);
            setSyncFlag.invoke(null, true);
            sTerracePersonalDataSyncSynced = true;
        } catch (Throwable ignored) {}
    }

    public static boolean adjustPersonalDataSyncSetFlag(boolean stockValue) {
        if (stockValue) return true;
        return hasActiveSystemAutofillService(null);
    }

    public static boolean shouldSuppressSamsungPasswordUi(Context ctx) {
        return hasActiveSystemAutofillService(ctx);
    }

    public static boolean adjustSuggestPasswordStore(boolean stockSuggest) {
        if (hasActiveSystemAutofillService(null)) return false;
        return stockSuggest;
    }

    private static void applyCompactSystemBarPolish(Activity activity) {
        try {
            if (android.os.Build.VERSION.SDK_INT >= 24 && activity.isInMultiWindowMode()) {
                return;
            }
            android.view.Window win = activity.getWindow();
            if (win == null) return;
            if (android.os.Build.VERSION.SDK_INT >= 29) {
                // Eliminates Android 15/16 translucent white/grey contrast scrims at top & bottom bars
                win.setNavigationBarContrastEnforced(false);
                win.setStatusBarContrastEnforced(false);
            }
            boolean compact = isCompactLayoutActive();
            if (compact) {
                boolean qa = isWindowOnQuickAccess(win);
                if ((qa || sStartPageBackdropActive) && SBrowserXPrefs.isStartPageEnabled(activity)) {
                    clearSystemBarFadeWindow(win);
                    if (sStartPageBackdropActive) {
                        applyStartPageSystemBarViews(activity, true, sStartPageTopBright);
                    } else {
                        syncStartPageWindowBackdrop(true);
                    }
                    View decorQa = win.getDecorView();
                    if (decorQa != null) {
                        decorQa.postDelayed(() -> {
                            clearSystemBarFadeWindow(win);
                            if (sStartPageBackdropActive) {
                                applyStartPageSystemBarViews(activity, true, sStartPageTopBright);
                            } else if (isWindowOnQuickAccess(win)) {
                                syncStartPageWindowBackdrop(true);
                            }
                        }, 150L);
                    }
                } else {
                    boolean night = isBrowserNightMode(activity);
                    int themeColor = night
                            ? (isAmoledBlackEnabled() ? 0xFF000000 : 0xFF121212)
                            : 0xFFFFFFFF;
                    int barColor = qa ? 0x00000000 : themeColor;
                    syncSystemBarIconAppearance(win, night);
                    syncStatusBarIconAppearance(win, !night);
                    syncMainWindowBackground(win, themeColor);
                    win.setNavigationBarColor(barColor);
                    win.setStatusBarColor(barColor);
                    clearSystemBarFadeWindow(win);
                    View decor = win.getDecorView();
                    String pkg = activity.getPackageName();
                    if (decor != null && pkg != null) {
                        int navId = activity.getResources().getIdentifier("navigation_bar_background", "id", pkg);
                        if (navId != 0) {
                            View navView = decor.findViewById(navId);
                            if (navView != null) navView.setBackgroundColor(barColor);
                        }
                        int stId = activity.getResources().getIdentifier("status_bar_background", "id", pkg);
                        if (stId != 0) {
                            View stView = decor.findViewById(stId);
                            if (stView != null) stView.setBackgroundColor(barColor);
                        }
                        decor.post(() -> clearSystemBarFadeWindow(win));
                    }
                }
            }
            View decorObj = win.getDecorView();
            if (decorObj instanceof android.view.ViewGroup) {
                View existing = ((android.view.ViewGroup) decorObj).findViewWithTag(COMPACT_STATUS_SCRIM_TAG);
                if (existing != null && existing.getParent() instanceof android.view.ViewGroup) {
                    ((android.view.ViewGroup) existing.getParent()).removeView(existing);
                }
            }
        } catch (Throwable ignored) {}
    }

    public static boolean openInternalUrl(Context context, String url) {
        if (context == null || url == null) return false;
        try {
            Activity main = sMainActivityRef.get();
            if (main != null && !main.isFinishing() && !main.isDestroyed()) {
                try {
                    Method loadNew = main.getClass().getMethod("loadUrlInNewTab", String.class);
                    loadNew.invoke(main, url);
                    Intent bringFront = new Intent(context, main.getClass());
                    bringFront.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    if (!(context instanceof Activity)) {
                        bringFront.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    }
                    context.startActivity(bringFront);
                    return true;
                } catch (Throwable t) {
                    Log.w(TAG, "Direct loadUrlInNewTab failed, using explicit MainActivity intent", t);
                }
            }
            Class<?> mainCls = Class.forName("com.sec.android.app.sbrowser.SBrowserMainActivity");
            Intent intent = new Intent(context, mainCls);
            intent.putExtra("create_new_tab", true);
            intent.putExtra("com.android.browser.application_id", context.getPackageName());
            intent.setData(Uri.parse(url));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            context.startActivity(intent);
            return true;
        } catch (Throwable t) {
            Log.e(TAG, "openInternalUrl failed for " + url, t);
            return false;
        }
    }

    public static void onCommandLineCustomFeatures() {
        if (!isMainBrowserProcess() || sCommandLineCustomFeaturesApplied) return;
        try {
            Context ctx = SBrowserXPrefs.getAppContext();
            if (ctx == null) {
                try {
                    Object appObj = Class.forName("android.app.ActivityThread")
                            .getMethod("currentApplication").invoke(null);
                    if (appObj instanceof Context) {
                        ctx = ((Context) appObj).getApplicationContext();
                    }
                } catch (Throwable ignored) {}
            }

            boolean fpEnabled = (ctx == null) || SBrowserXPrefs.isFingerprintProtectionEnabled(ctx);

            java.util.LinkedHashSet<String> features = new java.util.LinkedHashSet<>();
            if (fpEnabled) {
                features.add("WebAudioAntiFingerprint");
                features.add("ScreenAntiFingerprint");
                features.add("EnableScreenAntiFingerprintingV2");
            }
            features.add("ParallelDownloading");
            features.add("BackForwardCache");
            features.add("Prerender2");
            features.add("SpeculationRulesPrefetchFuture");
            features.add("GlobalPrivacyControl");
            features.add("OptimizeBackgroundPlayback");

            try {
                Class<?> tcl = Class.forName("com.sec.terrace.TerraceCommandLine");
                try {
                    if (!Boolean.TRUE.equals(tcl.getMethod("isInitialized").invoke(null))) {
                        return;
                    }
                } catch (Throwable ignored) {}
                Method hasSwitch = tcl.getMethod("hasSwitch", String.class);
                Method appendSwitch = tcl.getMethod("appendSwitch", String.class);
                if (!Boolean.TRUE.equals(hasSwitch.invoke(null, "enable-gpu-rasterization"))) {
                    appendSwitch.invoke(null, "enable-gpu-rasterization");
                }
                if (!Boolean.TRUE.equals(hasSwitch.invoke(null, "enable-zero-copy"))) {
                    appendSwitch.invoke(null, "enable-zero-copy");
                }
                if (!Boolean.TRUE.equals(hasSwitch.invoke(null, "enable-smooth-scrolling"))) {
                    appendSwitch.invoke(null, "enable-smooth-scrolling");
                }

                String existing = null;
                try {
                    Object exObj = tcl.getMethod("getSwitchValue", String.class).invoke(null, "enable-features");
                    if (exObj instanceof String) existing = (String) exObj;
                } catch (Throwable ignored) {}

                java.util.LinkedHashSet<String> merged = new java.util.LinkedHashSet<>();
                if (existing != null && !existing.trim().isEmpty()) {
                    for (String part : existing.split(",")) {
                        String p = part.trim();
                        if (!p.isEmpty()) merged.add(p);
                    }
                }
                merged.addAll(features);
                StringBuilder sb = new StringBuilder();
                for (String f : merged) {
                    if (sb.length() > 0) sb.append(',');
                    sb.append(f);
                }
                tcl.getMethod("appendSwitchWithValue", String.class, String.class)
                        .invoke(null, "enable-features", sb.toString());
            } catch (Throwable t) {
                Log.w(TAG, "TerraceCommandLine switches failed", t);
            }
            // Native Blink CIELAB Force Dark is wired directly to live setNightMode() inside libterrace.so
            // (ApplyWebPreferences 0x5ca3648), while setForceDarkBehavior(2) keeps Samsung's VAX shader off
            // and preserves prefers-color-scheme: dark/light dynamically with zero command-line flags.
            sBlinkForceDarkAtBoot = false;
            sCommandLineCustomFeaturesApplied = true;
        } catch (Throwable t) {
            Log.e(TAG, "onCommandLineCustomFeatures failed", t);
        }
    }

    public static boolean isToolbarBlurAllowed(boolean stockSupported) {
        try {
            Context ctx = SBrowserXPrefs.getAppContext();
            if (ctx == null) return stockSupported;
            return SBrowserXPrefs.isBottomBarBlurEnabled(ctx);
        } catch (Throwable t) {
            return stockSupported;
        }
    }

    public static boolean isBottomBarBlurEnabled() {
        try {
            Context ctx = SBrowserXPrefs.getAppContext();
            return ctx == null || SBrowserXPrefs.isBottomBarBlurEnabled(ctx);
        } catch (Throwable t) {
            return true;
        }
    }

    public static boolean isAmoledBlackEnabled() {
        try {
            Context ctx = SBrowserXPrefs.getAppContext();
            if (ctx == null) return false;
            return SBrowserXPrefs.isAmoledBlackEnabled(ctx);
        } catch (Throwable t) {
            return false;
        }
    }

    /**
     * Checks Samsung Internet's actual active dark mode (honoring BOTH system dark theme
     * AND the in-browser "Dark mode -> On/Off" override in DarkModeUtils).
     */
    public static boolean isBrowserNightMode(Context ctx) {
        try {
            ensureDarkModeUtilsCache();
            if (sDmuInstance != null && sDmuIsDarkMode != null) {
                Object res = sDmuIsDarkMode.invoke(sDmuInstance);
                if (res instanceof Boolean) return (Boolean) res;
            }
        } catch (Throwable ignored) {}
        if (ctx != null) {
            try {
                return (ctx.getResources().getConfiguration().uiMode
                        & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
            } catch (Throwable ignored) {}
        }
        return false;
    }

    private static int getGlassBaseAlpha() {
        try {
            Context ctx = SBrowserXPrefs.getAppContext();
            int transparency = ctx != null ? SBrowserXPrefs.getBottomBarTransparency(ctx) : 50;
            int opacity = 100 - transparency; // 15..85
            if (ctx != null && !isBrowserNightMode(ctx) && opacity < 60) {
                opacity = 60; // Milky frosted Light-mode floor so dark text/icons stay crisp over dark wallpapers/sites
            }
            return clampByte(Math.round(255f * opacity / 100f));
        } catch (Throwable t) {
            return 0x80;
        }
    }

    private static int clampByte(int v) {
        return Math.max(0, Math.min(255, v));
    }

    private static int withAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | (clampByte(alpha) << 24);
    }

    private static boolean isDarkColor(int color) {
        int r = Color.red(color);
        int g = Color.green(color);
        int b = Color.blue(color);
        // Perceived luminance < 96
        return (r * 299 + g * 587 + b * 114) < 96000;
    }

    private static int normalizeGlassBaseRgb(int baseColor) {
        Context ctx = SBrowserXPrefs.getAppContext();
        if (isBrowserNightMode(ctx)) {
            return isAmoledBlackEnabled() ? 0xFF000000 : 0xFF141418;
        }
        if (isAmoledBlackEnabled() && isDarkColor(baseColor)) {
            return 0xFF000000;
        }
        return baseColor | 0xFF000000;
    }

    private static boolean isFocusLayout(Context ctx) {
        if (ctx == null) return false;
        try {
            if (!sDluInitDone) {
                sDluInitDone = true;
                Class<?> cls = Class.forName("com.sec.android.app.sbrowser.common.device.DeviceLayoutUtil");
                sDluIsFocus = cls.getMethod("isFocusLayoutType", Context.class);
                sDluIsLandscapeOrTablet = cls.getMethod("isLandscapeOrTabletStyle", Context.class);
            }
            if (sDluIsFocus == null || !Boolean.TRUE.equals(sDluIsFocus.invoke(null, ctx))) return false;
            return sDluIsLandscapeOrTablet == null || !Boolean.TRUE.equals(sDluIsLandscapeOrTablet.invoke(null, ctx));
        } catch (Throwable t) {
            return false;
        }
    }

    public static int getAmoledBottomBarColor() {
        try {
            Context ctx = SBrowserXPrefs.getAppContext();
            boolean blurOn = ctx == null || SBrowserXPrefs.isBottomBarBlurEnabled(ctx);
            return blurOn ? withAlpha(0x000000, getGlassBaseAlpha()) : 0xFF000000;
        } catch (Throwable t) {
            return 0x80000000;
        }
    }

    public static GradientDrawable createToolbarGlassDrawable(Context ctx, int baseColor) {
        if (isCompactLayoutActive()) {
            GradientDrawable clear = new GradientDrawable();
            clear.setColor(0x00000000);
            return clear;
        }
        if (!isBottomBarBlurEnabled()) return null;
        try {
            int rgb = normalizeGlassBaseRgb(baseColor);
            int baseAlpha = getGlassBaseAlpha();
            int edgeAlpha = clampByte(Math.round(baseAlpha * 0.62f));
            int midAlpha = clampByte(Math.round(baseAlpha * 0.88f));
            int solidAlpha = clampByte(Math.round(baseAlpha * 1.06f));

            GradientDrawable gd = new GradientDrawable();
            gd.setOrientation(GradientDrawable.Orientation.TOP_BOTTOM);
            if (isFocusLayout(ctx)) {
                // Address bar sits directly above Bottombar: use unified glass alpha for one monolithic sheet
                gd.setColors(new int[] { withAlpha(rgb, midAlpha), withAlpha(rgb, midAlpha) });
            } else {
                // Address bar is at top: denser near status bar, softer toward page
                gd.setColors(new int[] { withAlpha(rgb, solidAlpha), withAlpha(rgb, edgeAlpha) });
            }
            return gd;
        } catch (Throwable t) {
            return null;
        }
    }

    public static GradientDrawable createBottombarGlassDrawable(Context ctx, int baseColor) {
        if (isCompactLayoutActive()) {
            GradientDrawable clear = new GradientDrawable();
            clear.setColor(0x00000000);
            return clear;
        }
        try {
            int rgb = normalizeGlassBaseRgb(baseColor);
            GradientDrawable gd = new GradientDrawable();
            gd.setOrientation(GradientDrawable.Orientation.TOP_BOTTOM);
            if (!isBottomBarBlurEnabled()) {
                gd.setColors(new int[] { withAlpha(rgb, 0xFF), withAlpha(rgb, 0xFF) });
                return gd;
            }
            int baseAlpha = getGlassBaseAlpha();
            int edgeAlpha = clampByte(Math.round(baseAlpha * 0.62f));
            int midAlpha = clampByte(Math.round(baseAlpha * 0.88f));
            int botAlpha = clampByte(Math.round(baseAlpha * 1.08f));
            if (isFocusLayout(ctx)) {
                // Exact same uniform glass alpha as Focus Toolbar above it, continuing seamlessly behind ≡ ○ ↩
                gd.setColors(new int[] { withAlpha(rgb, midAlpha), withAlpha(rgb, midAlpha) });
            } else {
                // Standalone bottom navigation bar: soft edge at top, slightly denser at bottom
                gd.setColors(new int[] { withAlpha(rgb, edgeAlpha), withAlpha(rgb, botAlpha) });
            }
            return gd;
        } catch (Throwable t) {
            GradientDrawable fallback = new GradientDrawable();
            fallback.setColor(baseColor);
            return fallback;
        }
    }

    public static Bitmap createGlassGradientBitmapOrNull(int baseColor, int width, int height, boolean fadeToBottom) {
        if (width <= 0 || height <= 0) return null;
        if (isCompactLayoutActive()) {
            return Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888);
        }
        if (!isBottomBarBlurEnabled()) return null;
        try {
            int rgb = normalizeGlassBaseRgb(baseColor);
            int baseAlpha = getGlassBaseAlpha();
            int softAlpha = clampByte(Math.round(baseAlpha * 0.65f));
            int denseAlpha = clampByte(Math.round(baseAlpha * 1.04f));
            int cTop = fadeToBottom ? withAlpha(rgb, denseAlpha) : withAlpha(rgb, softAlpha);
            int cBot = fadeToBottom ? withAlpha(rgb, softAlpha) : withAlpha(rgb, denseAlpha);

            Bitmap bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bmp);
            Paint paint = new Paint();
            paint.setShader(new LinearGradient(0f, 0f, 0f, height, cTop, cBot, Shader.TileMode.CLAMP));
            canvas.drawRect(0f, 0f, width, height, paint);
            return bmp;
        } catch (Throwable t) {
            return null;
        }
    }

    public static boolean isCompactLayoutActivePublic() {
        return isCompactLayoutActive();
    }

    private static volatile WeakReference<Object> sActiveNativePageBlur = new WeakReference<>(null);

    public static boolean isNativePageBlurAllowed(Object nativePageToolbarBlur) {
        if (nativePageToolbarBlur != null) {
            sActiveNativePageBlur = new WeakReference<>(nativePageToolbarBlur);
        }
        if (isCompactLayoutActive()) return false;
        try {
            if (nativePageToolbarBlur != null) {
                Field f = nativePageToolbarBlur.getClass().getDeclaredField("mDelegate");
                f.setAccessible(true);
                Object del = f.get(nativePageToolbarBlur);
                if (del != null) {
                    Object res = del.getClass().getMethod("isBlurEffectEnabled").invoke(del);
                    return Boolean.TRUE.equals(res);
                }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    public static void requestNativePageBlurUpdate() {
        try {
            if (isCompactLayoutActive()) return;
            Object blur = sActiveNativePageBlur.get();
            if (blur == null) return;
            blur.getClass().getMethod("updateBlurIfNeeded").invoke(blur);
        } catch (Throwable ignored) {}
    }

    public static int adjustMaxTabCount(int stockMax) {
        try {
            Context ctx = SBrowserXPrefs.getAppContext();
            if (ctx != null && SBrowserXPrefs.isUnlimitedTabsEnabled(ctx)) {
                return 9999;
            }
        } catch (Throwable ignored) {}
        return stockMax;
    }

    private static boolean isBlockedRussianEngineText(String raw) {
        if (raw == null || raw.isEmpty()) return false;
        String s = raw.toLowerCase(java.util.Locale.ROOT);
        return s.contains("yandex") || s.contains("\u044f\u043d\u0434\u0435\u043a\u0441")
                || s.contains("mail.ru") || s.contains("mail_ru") || s.contains("mailru") || s.contains("@mail")
                || s.contains("rambler") || s.contains("\u0440\u0430\u043c\u0431\u043b\u0435\u0440")
                || s.contains("sputnik") || s.contains("dzen.ru") || s.contains("vk.com") || s.contains("rutube");
    }

    private static final int EDIT_SEARCH_ENGINE_ADD_ID = 0x7f0b7771;

    public static String[] augmentSearchEngineList(String[] stock) {
        return SBrowserXSearchEngineManager.augmentAddSearchEngineList(stock);
    }

    public static void ensureEditSearchEngineBottomPadding(Object fragment) {
        if (fragment == null) return;
        try {
            java.lang.reflect.Field f = fragment.getClass().getDeclaredField("mRecyclerView");
            f.setAccessible(true);
            Object rvObj = f.get(fragment);
            if (!(rvObj instanceof android.view.ViewGroup)) return;
            android.view.ViewGroup rv = (android.view.ViewGroup) rvObj;
            android.content.Context ctx = rv.getContext();
            if (ctx == null) return;
            float d = ctx.getResources().getDisplayMetrics().density;
            int navH = 0;
            try {
                android.view.WindowInsets wi = rv.getRootWindowInsets();
                if (wi != null) {
                    if (android.os.Build.VERSION.SDK_INT >= 30) {
                        navH = wi.getInsets(android.view.WindowInsets.Type.navigationBars()).bottom;
                    } else {
                        navH = wi.getSystemWindowInsetBottom();
                    }
                }
            } catch (Throwable ignored) {}
            if (navH <= 0) {
                int resId = ctx.getResources().getIdentifier("navigation_bar_height", "dimen", "android");
                if (resId > 0) navH = ctx.getResources().getDimensionPixelSize(resId);
            }
            if (navH <= 0) navH = Math.round(48 * d);
            int overflowBelow = 0;
            try {
                int[] loc = new int[2];
                rv.getLocationOnScreen(loc);
                android.view.View root = rv.getRootView();
                int winH = (root != null && root.getHeight() > 0)
                        ? root.getHeight()
                        : ctx.getResources().getDisplayMetrics().heightPixels;
                int rvBottom = loc[1] + rv.getHeight();
                if (rv.getHeight() > 0 && winH > 0) {
                    overflowBelow = Math.max(0, rvBottom - winH);
                }
            } catch (Throwable ignored) {}
            int minBottom = overflowBelow + navH + Math.round(56 * d);
            if (rv.getClipToPadding()) {
                rv.setClipToPadding(false);
            }
            if (rv.getPaddingBottom() < minBottom) {
                rv.setPadding(rv.getPaddingLeft(), rv.getPaddingTop(), rv.getPaddingRight(), minBottom);
            }
        } catch (Throwable ignored) {}
    }

    public static int fixEditSearchEngineBottomPadding(android.view.View rv, int stockBottom) {
        if (rv == null) return stockBottom;
        try {
            if (rv instanceof android.view.ViewGroup && ((android.view.ViewGroup) rv).getClipToPadding()) {
                ((android.view.ViewGroup) rv).setClipToPadding(false);
            }
            android.content.Context ctx = rv.getContext();
            if (ctx == null) return stockBottom;
            float d = ctx.getResources().getDisplayMetrics().density;
            int navH = 0;
            try {
                android.view.WindowInsets wi = rv.getRootWindowInsets();
                if (wi != null) {
                    if (android.os.Build.VERSION.SDK_INT >= 30) {
                        navH = wi.getInsets(android.view.WindowInsets.Type.navigationBars()).bottom;
                    } else {
                        navH = wi.getSystemWindowInsetBottom();
                    }
                }
            } catch (Throwable ignored) {}
            if (navH <= 0) {
                int resId = ctx.getResources().getIdentifier("navigation_bar_height", "dimen", "android");
                if (resId > 0) navH = ctx.getResources().getDimensionPixelSize(resId);
            }
            if (navH <= 0) navH = Math.round(48 * d);
            int overflowBelow = 0;
            try {
                int[] loc = new int[2];
                rv.getLocationOnScreen(loc);
                android.view.View root = rv.getRootView();
                int winH = (root != null && root.getHeight() > 0)
                        ? root.getHeight()
                        : ctx.getResources().getDisplayMetrics().heightPixels;
                int rvBottom = loc[1] + rv.getHeight();
                if (rv.getHeight() > 0 && winH > 0) {
                    overflowBelow = Math.max(0, rvBottom - winH);
                }
            } catch (Throwable ignored) {}
            int minBottom = overflowBelow + navH + Math.round(56 * d);
            return Math.max(stockBottom, minBottom);
        } catch (Throwable ignored) {
            return stockBottom;
        }
    }

    public static void onSearchEngineScreenResumed(Object fragment) {
        if (fragment == null) return;
        try {
            android.app.Activity act = (android.app.Activity) fragment.getClass().getMethod("getActivity").invoke(fragment);
            if (act == null || act.isFinishing()) return;
            Method getScreen = fragment.getClass().getMethod("getPreferenceScreen");
            Object screen = getScreen.invoke(fragment);
            if (screen == null) return;
            Method findPref = fragment.getClass().getMethod("findPreference", CharSequence.class);
            Object suggestPref = findPref.invoke(fragment, "search_suggestions");

            String lang = SBrowserXStrings.getAppLang(act);
            String title = loc20(lang,
                    "Custom search engine",
                    "Пользоват. поисковая система",
                    "Користув. пошукова система",
                    "Benutzerdefinierte Suchmaschine",
                    "Moteur de recherche personnalisé",
                    "Motor de búsqueda personalizado",
                    "Motore di ricerca personalizzato",
                    "Mecanismo de busca personalizado",
                    "Niestandardowa wyszukiwarka",
                    "Özel arama motoru",
                    "Aangepaste zoekmachine",
                    "محرك بحث مخصص",
                    "कस्टम खोज इंजन",
                    "カスタム検索エンジン",
                    "사용자 지정 검색 엔진",
                    "自定义搜索引擎",
                    "Công cụ tìm kiếm tùy chỉnh",
                    "Injini ya utafutaji maalum",
                    "Mesin pencari kustom",
                    "موتور جستجوی سفارشی");

            java.util.List<SBrowserXSearchEngineManager.CustomEngine> list = SBrowserXSearchEngineManager.getCustomEngines(act);
            SBrowserXSearchEngineManager.CustomEngine active = null;
            if (!list.isEmpty()) {
                String activeId = SBrowserXPrefs.getActiveCustomSearchEngineId(act);
                if (activeId != null && !activeId.isEmpty()) {
                    for (SBrowserXSearchEngineManager.CustomEngine ce : list) {
                        if (activeId.equals(ce.id)) {
                            active = ce;
                            break;
                        }
                    }
                }
                if (active == null) active = list.get(list.size() - 1);
            }
            boolean enabled = SBrowserXPrefs.isCustomSearchEngineEnabled(act) && active != null;
            String summary = active != null ? active.label
                    : loc20(lang,
                            "Not configured", "Не настроено", "Не налаштовано",
                            "Nicht konfiguriert", "Non configuré", "No configurado",
                            "Non configurato", "Não configurado", "Nie skonfigurowano",
                            "Yapılandırılmadı", "Niet geconfigureerd", "غير مُهيأ",
                            "कॉन्फ़िगर नहीं किया गया", "未設定", "구성되지 않음",
                            "未配置", "Chưa cấu hình", "Haijasanidiwa",
                            "Belum dikonfigurasi", "پیکربندی نشده");

            Class<?> prefCls = Class.forName("androidx.preference.Preference");
            Class<?> catCls = Class.forName("androidx.preference.PreferenceCategory");
            Method addPrefM = screen.getClass().getMethod("addPreference", prefCls);

            Object existingCat1 = findPref.invoke(fragment, "sbrowserx_custom_se_cat");
            if (existingCat1 == null) {
                Object cat = catCls.getConstructor(Context.class).newInstance(act);
                catCls.getMethod("setKey", String.class).invoke(cat, "sbrowserx_custom_se_cat");
                addPrefM.invoke(screen, cat);
                existingCat1 = cat;
            }

            Object existingPref = findPref.invoke(fragment, "sbrowserx_custom_se");
            if (existingPref == null) {
                // Native One UI SeslSwitchPreferenceScreen (split divider + toggle + clickable row)
                Class<?> swCls = Class.forName("androidx.preference.SeslSwitchPreferenceScreen");
                Object sw = swCls.getConstructor(Context.class).newInstance(act);
                swCls.getMethod("setKey", String.class).invoke(sw, "sbrowserx_custom_se");
                swCls.getMethod("setTitle", CharSequence.class).invoke(sw, title);
                swCls.getMethod("setSummary", CharSequence.class).invoke(sw, summary);
                swCls.getMethod("setChecked", boolean.class).invoke(sw, enabled);
                addPrefM.invoke(screen, sw);
                existingPref = sw;
            } else {
                existingPref.getClass().getMethod("setTitle", CharSequence.class).invoke(existingPref, title);
                existingPref.getClass().getMethod("setSummary", CharSequence.class).invoke(existingPref, summary);
                existingPref.getClass().getMethod("setChecked", boolean.class).invoke(existingPref, enabled);
            }

            Object existingCat2 = findPref.invoke(fragment, "sbrowserx_suggest_cat");
            if (existingCat2 == null) {
                Object cat2 = catCls.getConstructor(Context.class).newInstance(act);
                catCls.getMethod("setKey", String.class).invoke(cat2, "sbrowserx_suggest_cat");
                addPrefM.invoke(screen, cat2);
                existingCat2 = cat2;
            }

            // Explicit sequential ordering so ALL search engines stay in one card,
            // Custom search engine sits in its own card, and Suggestions sit in their own card below.
            try {
                Method getCountM = screen.getClass().getMethod("getPreferenceCount");
                Method getPrefM = screen.getClass().getMethod("getPreference", int.class);
                Method getKeyM = prefCls.getMethod("getKey");
                Method setOrderM = prefCls.getMethod("setOrder", int.class);
                int count = (Integer) getCountM.invoke(screen);
                java.util.List<Object> enginePrefs = new java.util.ArrayList<>();
                java.util.List<Object> tailPrefs = new java.util.ArrayList<>();
                Object recentPref = findPref.invoke(fragment, "save_recent_searches");
                for (int i = 0; i < count; i++) {
                    Object p = getPrefM.invoke(screen, i);
                    if (p == null) continue;
                    String k = "";
                    try { Object ko = getKeyM.invoke(p); if (ko != null) k = ko.toString(); } catch (Throwable ignored) {}
                    if ("sbrowserx_custom_se_cat".equals(k)
                            || "sbrowserx_custom_se".equals(k)
                            || "sbrowserx_suggest_cat".equals(k)
                            || "search_suggestions".equals(k)
                            || "save_recent_searches".equals(k)) {
                        continue;
                    }
                    if ("empty_category_for_bottom_space".equals(k) || k.startsWith("empty_") || k.startsWith("filler")) {
                        tailPrefs.add(p);
                    } else if (p.getClass().getName().contains("PreferenceCategory")) {
                        CharSequence ct = null;
                        try { ct = (CharSequence) prefCls.getMethod("getTitle").invoke(p); } catch (Throwable ignored) {}
                        if (ct != null && ct.length() > 0 && enginePrefs.isEmpty()) {
                            enginePrefs.add(p);
                        } else if (ct != null && ct.length() > 0) {
                            // Keep the main "Search engine" category header at index 0 above Google
                            enginePrefs.add(0, p);
                        } else {
                            tailPrefs.add(p);
                        }
                    } else {
                        enginePrefs.add(p);
                    }
                }
                int ord = 0;
                for (Object ep : enginePrefs) {
                    setOrderM.invoke(ep, ord++);
                }
                setOrderM.invoke(existingCat1, ord++);
                setOrderM.invoke(existingPref, ord++);
                setOrderM.invoke(existingCat2, ord++);
                if (suggestPref != null) setOrderM.invoke(suggestPref, ord++);
                if (recentPref != null) setOrderM.invoke(recentPref, ord++);
                for (Object tp : tailPrefs) {
                    setOrderM.invoke(tp, ord++);
                }
            } catch (Throwable ignored) {}

            final Object prefRef = existingPref;
            bindNativeClick(prefRef, () -> {
                try {
                    android.content.Intent i = new android.content.Intent();
                    i.setClassName(act.getPackageName(),
                            "dev.vortexnode.sbrowserx.extension.settings.SBrowserXCustomSearchActivity");
                    act.startActivity(i);
                } catch (Throwable ignored) {}
            });

            Method setChange = null;
            for (Method m : prefRef.getClass().getMethods()) {
                if ("setOnPreferenceChangeListener".equals(m.getName()) && m.getParameterTypes().length == 1) {
                    setChange = m;
                    break;
                }
            }
            if (setChange != null) {
                Class<?> iface = setChange.getParameterTypes()[0];
                Object proxy = Proxy.newProxyInstance(
                        iface.getClassLoader(),
                        new Class<?>[] { iface },
                        (p, method, args) -> {
                            if (args != null && args.length == 2 && args[1] instanceof Boolean) {
                                boolean wantOn = (Boolean) args[1];
                                java.util.List<SBrowserXSearchEngineManager.CustomEngine> cur =
                                        SBrowserXSearchEngineManager.getCustomEngines(act);
                                if (wantOn && cur.isEmpty()) {
                                    android.content.Intent i = new android.content.Intent();
                                    i.setClassName(act.getPackageName(),
                                            "dev.vortexnode.sbrowserx.extension.settings.SBrowserXCustomSearchActivity");
                                    act.startActivity(i);
                                    return Boolean.FALSE;
                                }
                                SBrowserXPrefs.setCustomSearchEngineEnabled(act, wantOn);
                                SBrowserXSearchEngineManager.syncSearchEnginesJson(act);
                                SBrowserXRestartManager.markDirtyFromUi();
                                return Boolean.TRUE;
                            }
                            return Boolean.TRUE;
                        });
                setChange.invoke(prefRef, proxy);
            }
        } catch (Throwable t) {
            Log.w(TAG, "onSearchEngineScreenResumed failed", t);
        }
    }

    public static void onEditSearchEngineMenuCreated(Object fragment, android.view.Menu menu) {
        if (menu == null) return;
        try {
            if (menu.findItem(EDIT_SEARCH_ENGINE_ADD_ID) != null) return;
            Context ctx = SBrowserXPrefs.getAppContext();
            String seLang = SBrowserXStrings.getAppLang(ctx);
            android.view.MenuItem item = menu.add(0, EDIT_SEARCH_ENGINE_ADD_ID, 0, loc20(seLang,
                    "+ Add", "+ Добавить", "+ Додати", "+ Hinzufügen", "+ Ajouter",
                    "+ Añadir", "+ Aggiungi", "+ Adicionar", "+ Dodaj", "+ Ekle",
                    "+ Toevoegen", "+ إضافة", "+ जोड़ें", "+ 追加", "+ 추가",
                    "+ 添加", "+ Thêm", "+ Ongeza", "+ Tambah", "+ افزودن"));
            item.setShowAsAction(android.view.MenuItem.SHOW_AS_ACTION_ALWAYS);
        } catch (Throwable ignored) {}
    }

    public static boolean onEditSearchEngineMenuItemSelected(Object fragment, android.view.MenuItem item) {
        if (item == null || item.getItemId() != EDIT_SEARCH_ENGINE_ADD_ID) return false;
        try {
            final android.app.Activity act = (android.app.Activity) fragment.getClass().getMethod("getActivity").invoke(fragment);
            if (act == null || act.isFinishing()) return true;
            String seLang = SBrowserXStrings.getAppLang(act);
            float d = act.getResources().getDisplayMetrics().density;
            int pad = Math.round(18 * d);
            android.widget.LinearLayout box = new android.widget.LinearLayout(act);
            box.setOrientation(android.widget.LinearLayout.VERTICAL);
            box.setPadding(pad, Math.round(10 * d), pad, Math.round(4 * d));

            android.widget.EditText etName = new android.widget.EditText(act);
            etName.setHint(loc20(seLang,
                    "Name (e.g. SearXNG)", "Название (например, SearXNG)", "Назва (наприклад, SearXNG)",
                    "Name (z. B. SearXNG)", "Nom (ex. SearXNG)", "Nombre (ej. SearXNG)",
                    "Nome (es. SearXNG)", "Nome (ex. SearXNG)", "Nazwa (np. SearXNG)",
                    "Ad (örn. SearXNG)", "Naam (bijv. SearXNG)", "الاسم (مثل SearXNG)",
                    "नाम (उदा. SearXNG)", "名前（例: SearXNG）", "이름(예: SearXNG)",
                    "名称（例如 SearXNG）", "Tên (vd. SearXNG)", "Jina (mf. SearXNG)",
                    "Nama (mis. SearXNG)", "نام (مثلاً SearXNG)"));
            etName.setSingleLine(true);
            box.addView(etName);

            android.widget.EditText etUrl = new android.widget.EditText(act);
            etUrl.setHint("https://example.com/search?q=%s");
            etUrl.setSingleLine(true);
            etUrl.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_URI);
            box.addView(etUrl);

            new android.app.AlertDialog.Builder(act)
                    .setTitle(loc20(seLang,
                            "Add custom search engine", "Добавить поисковую систему", "Додати пошукову систему",
                            "Suchmaschine hinzufügen", "Ajouter un moteur de recherche", "Añadir motor de búsqueda",
                            "Aggiungi motore di ricerca", "Adicionar mecanismo de busca", "Dodaj wyszukiwarkę",
                            "Özel arama motoru ekle", "Zoekmachine toevoegen", "إضافة محرك بحث مخصص",
                            "कस्टम खोज इंजन जोड़ें", "カスタム検索エンジンを追加", "사용자 지정 검색 엔진 추가",
                            "添加自定义搜索引擎", "Thêm công cụ tìm kiếm", "Ongeza injini ya utafutaji",
                            "Tambah mesin pencari kustom", "افزودن موتور جستجوی سفارشی"))
                    .setMessage(loc20(seLang,
                            "Enter a search URL with %s for the query.",
                            "Укажите URL поиска с %s на месте запроса.",
                            "Вкажіть URL пошуку з %s замість запиту.",
                            "Gib eine Such-URL mit %s für die Anfrage ein.",
                            "Saisissez une URL de recherche avec %s pour la requête.",
                            "Introduce una URL de búsqueda con %s para la consulta.",
                            "Inserisci un URL di ricerca con %s per la query.",
                            "Informe uma URL de pesquisa com %s para a consulta.",
                            "Podaj adres URL wyszukiwania z %s zamiast zapytania.",
                            "Sorgu için %s içeren bir arama URL'si girin.",
                            "Voer een zoek-URL in met %s voor de zoekopdracht.",
                            "أدخل عنوان URL للبحث مع %s لموضع الاستعلام.",
                            "क्वेरी के लिए %s वाला खोज URL दर्ज करें।",
                            "クエリの位置に %s を含む検索 URL を入力してください。",
                            "검색어 위치에 %s가 포함된 검색 URL을 입력하세요.",
                            "请输入包含 %s 作为查询词的搜索 URL。",
                            "Nhập URL tìm kiếm có %s cho từ khóa.",
                            "Weka URL ya utafutaji yenye %s kwa hoja.",
                            "Masukkan URL pencarian dengan %s untuk kueri.",
                            "نشانی جستجو را با %s در جای عبارت وارد کنید."))
                    .setView(box)
                    .setPositiveButton(loc20(seLang,
                            "Add", "Добавить", "Додати", "Hinzufügen", "Ajouter",
                            "Añadir", "Aggiungi", "Adicionar", "Dodaj", "Ekle",
                            "Toevoegen", "إضافة", "जोड़ें", "追加", "추가",
                            "添加", "Thêm", "Ongeza", "Tambah", "افزودن"), (dlg, w) -> {
                        String err = SBrowserXSearchEngineManager.addCustomEngine(
                                act, etName.getText().toString(), etUrl.getText().toString());
                        if (err == null) {
                            android.widget.Toast.makeText(act,
                                    loc20(seLang,
                                            "Added!", "Добавлено!", "Додано!", "Hinzugefügt!", "Ajouté !",
                                            "¡Añadido!", "Aggiunto!", "Adicionado!", "Dodano!", "Eklendi!",
                                            "Toegevoegd!", "تمت الإضافة!", "जोड़ा गया!", "追加しました！", "추가됨!",
                                            "已添加！", "Đã thêm!", "Imeongezwa!", "Ditambahkan!", "افزوده شد!"),
                                    android.widget.Toast.LENGTH_SHORT).show();
                            try { act.recreate(); } catch (Throwable ignored) {}
                        } else if ("BLOCKED_RU".equals(err)) {
                            android.widget.Toast.makeText(act,
                                    loc20(seLang,
                                            "Removed Russian search engines are not allowed",
                                            "Российские поисковые системы заблокированы в SBrowserX",
                                            "Російські пошукові системи заблоковано в SBrowserX",
                                            "Entfernte russische Suchmaschinen sind nicht erlaubt",
                                            "Les moteurs de recherche russes supprimés ne sont pas autorisés",
                                            "No se permiten los motores de búsqueda rusos eliminados",
                                            "I motori di ricerca russi rimossi non sono consentiti",
                                            "Mecanismos de busca russos removidos não são permitidos",
                                            "Usunięte rosyjskie wyszukiwarki są niedozwolone",
                                            "Kaldırılan Rus arama motorlarına izin verilmez",
                                            "Verwijderde Russische zoekmachines zijn niet toegestaan",
                                            "محركات البحث الروسية المحذوفة غير مسموح بها",
                                            "हटाए गए रूसी खोज इंजन की अनुमति नहीं है",
                                            "削除されたロシアの検索エンジンは許可されていません",
                                            "제거된 러시아 검색 엔진은 허용되지 않습니다",
                                            "不允许使用已移除的俄罗斯搜索引擎",
                                            "Không cho phép công cụ tìm kiếm Nga đã xóa",
                                            "Injini za utafutaji za Kirusi zilizoondolewa haziruhusiwi",
                                            "Mesin pencari Rusia yang dihapus tidak diizinkan",
                                            "موتورهای جستجوی روسی حذف‌شده مجاز نیستند"),
                                    android.widget.Toast.LENGTH_LONG).show();
                        } else {
                            android.widget.Toast.makeText(act, err, android.widget.Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton(android.R.string.cancel, null)
                    .show();
            return true;
        } catch (Throwable t) {
            Log.e(TAG, "onEditSearchEngineMenuItemSelected failed", t);
            return false;
        }
    }

    public static void filterBlockedSearchEngines(List<?> list) {
        if (list == null || list.isEmpty()) return;
        try {
            java.util.Iterator<?> it = list.iterator();
            while (it.hasNext()) {
                Object item = it.next();
                if (item == null) continue;
                boolean blocked = false;
                if (item instanceof String) {
                    blocked = isBlockedRussianEngineText((String) item);
                } else {
                    if (isBlockedRussianEngineText(item.toString())) {
                        blocked = true;
                    } else {
                        String[] fieldNames = new String[] {"mName", "mTitle", "mKeyword", "mSearchUrl", "mLabel"};
                        for (String fn : fieldNames) {
                            try {
                                Field f = item.getClass().getDeclaredField(fn);
                                f.setAccessible(true);
                                Object v = f.get(item);
                                if (v != null && isBlockedRussianEngineText(String.valueOf(v))) {
                                    blocked = true;
                                    break;
                                }
                            } catch (Throwable ignored) {}
                        }
                        if (!blocked) {
                            String[] getters = new String[] {"getTitle", "getName", "getKeyword", "getSearchUrl", "getLabel"};
                            for (String gn : getters) {
                                try {
                                    Object v = item.getClass().getMethod(gn).invoke(item);
                                    if (v != null && isBlockedRussianEngineText(String.valueOf(v))) {
                                        blocked = true;
                                        break;
                                    }
                                } catch (Throwable ignored) {}
                            }
                        }
                    }
                }
                if (blocked) {
                    it.remove();
                }
            }
        } catch (Throwable ignored) {}
    }

    public static void recordPrivacyFragment(Object fragment) {
        sPrivacyFragmentTL.set(fragment);
    }

    public static void localizePrivacyFragmentFromTL() {
        Object fragment = sPrivacyFragmentTL.get();
        sPrivacyFragmentTL.remove();
        if (fragment != null) {
            localizeCustomPreferences(fragment);
        }
    }

    public static boolean handleBrowsingAssistForActivity(Activity targetActivity) {
        return handleBrowsingAssistInternal(targetActivity, null);
    }

    public static boolean handleBrowsingAssistClick(Object appMenuHandler) {
        return handleBrowsingAssistInternal(sMainActivityRef.get(), appMenuHandler);
    }

    private static boolean handleBrowsingAssistInternal(Activity targetActivity, Object appMenuHandler) {
        try {
            Activity act = targetActivity != null ? targetActivity : sMainActivityRef.get();
            Context ctx = act != null ? act : SBrowserXPrefs.getAppContext();
            if (ctx == null) return false;

            String key = SBrowserXPrefs.getTranslateApiKey(ctx);
            if (key == null || key.trim().isEmpty()) {
                Intent i = new Intent(ctx, dev.vortexnode.sbrowserx.extension.settings.SBrowserXAiSummaryActivity.class);
                if (!(ctx instanceof Activity)) i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                ctx.startActivity(i);
                return true;
            }

            Object terrace = null;
            String pageUrl = "";
            // Always prefer the live active tab from MainActivity first (avoids stale mTabDelegate after Google News redirect)
            if (act != null) {
                try {
                    Object curTab = act.getClass().getMethod("getCurrentTab").invoke(act);
                    if (curTab != null) {
                        terrace = curTab.getClass().getMethod("getTerrace").invoke(curTab);
                        try {
                            Object u = curTab.getClass().getMethod("getUrl").invoke(curTab);
                            if (u != null) pageUrl = String.valueOf(u);
                        } catch (Throwable ignored) {}
                    }
                } catch (Throwable ignored) {}
            }
            if (terrace == null && appMenuHandler != null) {
                try {
                    Field fTd = appMenuHandler.getClass().getDeclaredField("mTabDelegate");
                    fTd.setAccessible(true);
                    Object td = fTd.get(appMenuHandler);
                    if (td != null) {
                        terrace = td.getClass().getMethod("getTerrace").invoke(td);
                        try {
                            Object u = td.getClass().getMethod("getCurrentUrl").invoke(td);
                            if (u != null) pageUrl = String.valueOf(u);
                        } catch (Throwable ignored) {}
                    }
                } catch (Throwable ignored) {}
            }

            if (terrace != null) {
                String pageTitle = "";
                try {
                    Object tObj = terrace.getClass().getMethod("getTitle").invoke(terrace);
                    if (tObj != null) pageTitle = String.valueOf(tObj);
                } catch (Throwable ignored) {}

                final String fTitle = pageTitle;
                final String fUrl = pageUrl;
                final Context launchCtx = ctx;
                Class<?> cbCls = Class.forName("com.sec.terrace.TerraceJavaScriptCallback");
                Object proxyCb = Proxy.newProxyInstance(
                        cbCls.getClassLoader(),
                        new Class<?>[] { cbCls },
                        (proxy, method, args) -> {
                            if (args != null && args.length == 1) {
                                String jsonText = args[0] != null ? String.valueOf(args[0]) : "";
                                String extracted = "";
                                try {
                                    if (!jsonText.isEmpty() && !"null".equals(jsonText)) {
                                        extracted = new org.json.JSONArray("[" + jsonText + "]").optString(0, "");
                                    }
                                } catch (Throwable ignored) {
                                    extracted = jsonText;
                                }
                                Intent i = new Intent(launchCtx, dev.vortexnode.sbrowserx.extension.settings.SBrowserXAiSummaryActivity.class);
                                i.putExtra(dev.vortexnode.sbrowserx.extension.settings.SBrowserXAiSummaryActivity.EXTRA_PAGE_TITLE, fTitle);
                                i.putExtra(dev.vortexnode.sbrowserx.extension.settings.SBrowserXAiSummaryActivity.EXTRA_PAGE_URL, fUrl);
                                i.putExtra(dev.vortexnode.sbrowserx.extension.settings.SBrowserXAiSummaryActivity.EXTRA_PAGE_TEXT, extracted);
                                if (!(launchCtx instanceof Activity)) i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                launchCtx.startActivity(i);
                            }
                            return null;
                        });
                String js = "(function(){var best=null,bestLen=0;var cands=document.querySelectorAll('article,main,[role=main]');"                        + "for(var i=0;i<cands.length;i++){var r=cands[i].getBoundingClientRect();if(r.width<=0||r.height<=0)continue;"                        + "var t=(cands[i].innerText||'').trim();if(t.length>bestLen){bestLen=t.length;best=t;}}"                        + "if(bestLen>=400)return best.slice(0,9500);"                        + "return document.body?(document.body.innerText||'').trim().slice(0,9500):'';})()";
                terrace.getClass().getMethod("evaluateJavaScript", String.class, cbCls).invoke(terrace, js, proxyCb);
                return true;
            }

            Intent i = new Intent(ctx, dev.vortexnode.sbrowserx.extension.settings.SBrowserXBrowsingAssistActivity.class);
            if (!(ctx instanceof Activity)) i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(i);
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "handleBrowsingAssistClick failed", t);
            return false;
        }
    }

    private static boolean isCompactLayoutActive() {
        try {
            if (!sDfuInitDone) {
                sDfuInitDone = true;
                Class<?> dfu = Class.forName("com.sec.android.app.sbrowser.common.device.DeviceFeatureUtils");
                sDfuInstance = dfu.getMethod("getInstance").invoke(null);
                sDfuIsCompact = dfu.getMethod("isCompactLayoutType");
            }
            return sDfuInstance != null && sDfuIsCompact != null
                    && Boolean.TRUE.equals(sDfuIsCompact.invoke(sDfuInstance));
        } catch (Throwable t) {
            return false;
        }
    }

    public static int adjustCompactBarColor(int stockColor) {
        try {
            Context ctx = SBrowserXPrefs.getAppContext();
            boolean enabled = ctx == null || SBrowserXPrefs.isCompactBarBlurEnabled(ctx);
            int rgb = normalizeGlassBaseRgb(stockColor);
            if (!enabled) {
                return withAlpha(rgb, 0xFF);
            }
            int transparency = ctx != null ? SBrowserXPrefs.getCompactBarTransparency(ctx) : 50;
            int opacity = 100 - transparency; // 15..85
            boolean light = ctx != null && !isBrowserNightMode(ctx);
            if (light && opacity < 60) {
                opacity = 60;
            }
            int alpha = clampByte(Math.round(255f * opacity / 100f) + (light ? 36 : 28));
            return withAlpha(rgb, alpha);
        } catch (Throwable t) {
            return stockColor;
        }
    }

    public static float adjustToolbarBlurRadius(float stockRadius) {
        try {
            Context ctx = SBrowserXPrefs.getAppContext();
            if (isCompactLayoutActive()) {
                if (ctx != null && !SBrowserXPrefs.isCompactBarBlurEnabled(ctx)) return stockRadius;
                int transparency = ctx != null ? SBrowserXPrefs.getCompactBarTransparency(ctx) : 50;
                return 40f + (transparency * 0.34f);
            }
            if (!isBottomBarBlurEnabled()) return stockRadius;
            int transparency = ctx != null ? SBrowserXPrefs.getBottomBarTransparency(ctx) : 50;
            return 40f + (transparency * 0.34f);
        } catch (Throwable t) {
            return 56f;
        }
    }

    public static int adjustToolbarBlurTintColor(int stockColor) {
        try {
            Context ctx = SBrowserXPrefs.getAppContext();
            if (isCompactLayoutActive()) {
                if (ctx != null && !SBrowserXPrefs.isCompactBarBlurEnabled(ctx)) return stockColor;
                int rgb = normalizeGlassBaseRgb(stockColor);
                int transparency = ctx != null ? SBrowserXPrefs.getCompactBarTransparency(ctx) : 50;
                int op = 100 - transparency;
                boolean light = !isBrowserNightMode(ctx);
                if (light && op < 60) op = 60;
                int baseAlpha = clampByte(Math.round(255f * op / 100f));
                int tintAlpha = clampByte(Math.round(baseAlpha * (light ? 0.56f : 0.40f)));
                return withAlpha(rgb, tintAlpha);
            }
            if (!isBottomBarBlurEnabled()) return stockColor;
            int rgb = normalizeGlassBaseRgb(stockColor);
            int tintAlpha = clampByte(Math.round(getGlassBaseAlpha() * 0.42f));
            return withAlpha(rgb, tintAlpha);
        } catch (Throwable t) {
            return stockColor;
        }
    }


    /**
     * Fixes Samsung's Compact-mode MoreMenuHandler.getHeight() oscillation bug:
     * stock code compared (mRecyclerView.getHeight() + mHeaderLayout.getHeight()) < maxH
     * while omitting mBottomMenuLayout, so once laid out at maxH the RecyclerView was
     * always shorter than maxH, flipping the dialog to WRAP_CONTENT (-2) and back in a loop.
     */
    public static int computeStableCompactMenuHeight(Object handler) {
        if (handler == null) return 0;
        try {
            Class<?> cls = handler.getClass();

            Field fCtx = cls.getDeclaredField("mContext");
            fCtx.setAccessible(true);
            Context ctx = (Context) fCtx.get(handler);
            if (!(ctx instanceof Activity)) return 0;
            Activity act = (Activity) ctx;

            Method mGetYOffset = cls.getDeclaredMethod("getYOffset");
            mGetYOffset.setAccessible(true);
            int yOffset = (Integer) mGetYOffset.invoke(handler);

            View decor = act.getWindow().getDecorView();
            int decorH = decor.getHeight();
            if (decorH <= 0) return 0;

            android.content.res.Resources res = ctx.getResources();
            String pkg = ctx.getPackageName();

            int multiWinMargin = 0;
            try {
                Class<?> dsCls = Class.forName("com.sec.android.app.sbrowser.common.device.DeviceSettings");
                boolean inMulti = Boolean.TRUE.equals(dsCls.getMethod("isInMultiWindowMode", Activity.class).invoke(null, act));
                if (inMulti) {
                    int id = res.getIdentifier("toolbar_option_menu_compact_dialog_top_margin_multi_window", "dimen", pkg);
                    if (id != 0) multiWinMargin = res.getDimensionPixelOffset(id);
                }
            } catch (Throwable ignored) {}

            int statusBarH = 0;
            int navBarH = 0;
            try {
                Class<?> dluCls = Class.forName("com.sec.android.app.sbrowser.common.device.DeviceLayoutUtil");
                statusBarH = (Integer) dluCls.getMethod("getStatusBarHeight", View.class).invoke(null, decor);
                navBarH = (Integer) dluCls.getMethod("getNavigationBarHeight", View.class).invoke(null, decor);
            } catch (Throwable ignored) {}

            int availH = decorH - yOffset - multiWinMargin - statusBarH - navBarH;
            int maxDimenId = res.getIdentifier("toolbar_option_menu_compact_dialog_max_height", "dimen", pkg);
            int maxDimenH = maxDimenId != 0 ? res.getDimensionPixelOffset(maxDimenId) : availH;
            int maxH = Math.min(availH, maxDimenH);
            if (maxH <= 0) return 0;

            int itemHId = res.getIdentifier("toolbar_option_menu_compact_list_item_height", "dimen", pkg);
            int itemH = itemHId != 0 ? res.getDimensionPixelOffset(itemHId)
                    : Math.round(48f * res.getDisplayMetrics().density);

            int itemCount = 0;
            Field fAdapter = cls.getDeclaredField("mMenuAdapter");
            fAdapter.setAccessible(true);
            Object adapter = fAdapter.get(handler);
            if (adapter != null) {
                itemCount = (Integer) adapter.getClass().getMethod("getItemCount").invoke(adapter);
            }

            int headerH = 0;
            try {
                Method mCalcHeader = cls.getDeclaredMethod("calculateHeaderHeight");
                mCalcHeader.setAccessible(true);
                headerH = (Integer) mCalcHeader.invoke(handler);
            } catch (Throwable ignored) {}
            try {
                Field fHeader = cls.getDeclaredField("mHeaderLayout");
                fHeader.setAccessible(true);
                View hv = (View) fHeader.get(handler);
                if (hv != null && hv.getVisibility() == View.VISIBLE && hv.getHeight() > headerH) {
                    headerH = hv.getHeight();
                }
            } catch (Throwable ignored) {}

            int bottomH = 0;
            try {
                Field fBottom = cls.getDeclaredField("mBottomMenuLayout");
                fBottom.setAccessible(true);
                View bv = (View) fBottom.get(handler);
                if (bv != null && bv.getVisibility() == View.VISIBLE) {
                    int minBottom = Math.round(56f * res.getDisplayMetrics().density);
                    bottomH = Math.max(bv.getHeight(), minBottom);
                }
            } catch (Throwable ignored) {}

            int totalContentH = (itemH * itemCount) + headerH + bottomH;
            if (totalContentH > 0 && totalContentH < maxH) {
                return -2; // ViewGroup.LayoutParams.WRAP_CONTENT
            }
            return maxH;
        } catch (Throwable t) {
            Log.w(TAG, "computeStableCompactMenuHeight fallback to stock", t);
            return 0;
        }
    }


    /**
     * Syncs the side popup More Menu (3-dots menu) translucency & One UI window blur
     * with the active layout's transparency setting (Compact bar in Compact mode,
     * Bottom bar in Standard/Bottom mode) and AMOLED black dark theme.
     */
    private static void clearSemBlurEffect(View target) {
        if (target == null) return;
        try {
            if (!sViewUtilClearBlurInitDone) {
                sViewUtilClearBlurInitDone = true;
                Class<?> vu = Class.forName("com.sec.android.app.sbrowser.common.utils.ViewUtil");
                sViewUtilClearBlur = vu.getMethod("clearBlurEffect", View.class);
            }
            if (sViewUtilClearBlur != null) {
                sViewUtilClearBlur.invoke(null, target);
            }
        } catch (Throwable ignored) {}
    }

    private static boolean isOneUiWindowBlurHardwareSupported() {
        if (sSemBlurUnsupported) return false;
        try {
            Class<?> vu = Class.forName("com.sec.android.app.sbrowser.common.utils.ViewUtil");
            Object sup = vu.getMethod("supportBlurEffect").invoke(null);
            if (!Boolean.TRUE.equals(sup)) return false;
        } catch (Throwable t) {
            return false;
        }
        try {
            Class<?> ff = Class.forName("com.sec.sbrowser.spl.wrapper.FloatingFeature");
            Object hw = ff.getMethod("getEnableStatus", String.class)
                    .invoke(null, "SEC_FLOATING_FEATURE_GRAPHICS_SUPPORT_3D_SURFACE_TRANSITION_FLAG");
            return Boolean.TRUE.equals(hw);
        } catch (Throwable t) {
            return false;
        }
    }

    private static boolean isAndroidCrossWindowBlurEnabled(Context ctx) {
        if (ctx == null || android.os.Build.VERSION.SDK_INT < 31) return false;
        try {
            Object wm = ctx.getSystemService(Context.WINDOW_SERVICE);
            if (wm == null) return false;
            Object res = wm.getClass().getMethod("isCrossWindowBlurEnabled").invoke(wm);
            return Boolean.TRUE.equals(res);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean applySemBlurInfoPublic(View target, int blurRadius, int tintColor, float cornerPx) {
        return applySemBlurInfo(target, blurRadius, tintColor, cornerPx);
    }

    public static int getPillGlassColorPublic(Context ctx, boolean night) {
        int baseAlpha = getGlassBaseAlpha();
        int alpha = Math.max(night ? 218 : 228, Math.min(244, Math.round(baseAlpha * 1.15f)));
        int rgb = night ? normalizeGlassBaseRgb(0xFF16181E) : 0xFFF4F6FA;
        return withAlpha(rgb, alpha);
    }

    public static boolean applyPillWindowBlur(View target, boolean night, float cornerPx) {
        if (target == null) return false;
        Context ctx = target.getContext();
        float d = ctx != null ? ctx.getResources().getDisplayMetrics().density : 3f;
        int baseRgb = night ? (isAmoledBlackEnabled() ? 0x000000 : 0x1E1E22) : 0xF6F6F8;
        int baseAlpha = getGlassBaseAlpha();
        int targetAlpha = clampByte(Math.round(baseAlpha * (night ? 0.85f : 0.92f)));
        boolean semBlurApplied = false;
        if (isOneUiWindowBlurHardwareSupported()) {
            int tintColor = withAlpha(baseRgb, targetAlpha);
            semBlurApplied = applySemBlurInfo(target, 120, tintColor, cornerPx);
        } else {
            clearSemBlurEffect(target);
        }
        int strokePx = Math.max(1, Math.round(d * 0.85f));
        int strokeColor = night ? 0x38FFFFFF : 0x55FFFFFF;
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.RECTANGLE);
        gd.setCornerRadius(cornerPx);
        gd.setColor(semBlurApplied ? 0x00000000 : withAlpha(baseRgb, Math.max(220, targetAlpha)));
        gd.setStroke(strokePx, strokeColor);
        target.setBackground(gd);
        target.setClipToOutline(true);
        return semBlurApplied;
    }

    private static boolean applySemBlurInfo(View target, int blurRadius, int tintColor, float cornerPx) {
        if (target == null || sSemBlurUnsupported) return false;
        try {
            if (!sSemBlurInitDone) {
                sSemBlurInitDone = true;
                Class<?> semBlurCls = Class.forName("com.sec.sbrowser.spl.wrapper.SemBlurInfo");
                Object modeField = semBlurCls.getField("BLUR_MODE_WINDOW").get(null);
                sSemBlurModeWindow = (Integer) modeField.getClass().getMethod("get").invoke(modeField);
                Class<?> builderCls = Class.forName("com.sec.sbrowser.spl.wrapper.SemBlurInfo$Builder");
                sSemBlurBuilderCtor = builderCls.getConstructor(int.class);
                sSemBlurSetRadius = builderCls.getMethod("setRadius", int.class);
                sSemBlurSetBgColor = builderCls.getMethod("setBackgroundColor", int.class);
                sSemBlurSetCornerRadius = builderCls.getMethod("setBackgroundCornerRadius", float.class);
                sSemBlurBuild = builderCls.getMethod("build");
                Class<?> majoCls = Class.forName("com.sec.sbrowser.spl.wrapper.MajoView");
                sMajoSetBlurInfo = majoCls.getMethod("semSetBlurInfo", View.class, Object.class);
            }
            if (sSemBlurBuilderCtor == null || sMajoSetBlurInfo == null) {
                sSemBlurUnsupported = true;
                return false;
            }
            Object builder = sSemBlurBuilderCtor.newInstance(sSemBlurModeWindow);
            sSemBlurSetRadius.invoke(builder, blurRadius);
            sSemBlurSetBgColor.invoke(builder, tintColor);
            sSemBlurSetCornerRadius.invoke(builder, cornerPx);
            Object blurInfo = sSemBlurBuild.invoke(builder);
            sMajoSetBlurInfo.invoke(null, target, blurInfo);
            return true;
        } catch (Throwable t) {
            sSemBlurUnsupported = true;
            return false;
        }
    }

    private static void stripMoreMenuInnerStockLayers(View node, View rootCard) {
        if (node == null) return;
        String clsName = node.getClass().getName();
        boolean isRv = clsName.contains("RecyclerView") || node instanceof android.widget.ListView;
        clearSemBlurEffect(node);
        if (isRv || clsName.contains("ViewPager") || (node instanceof ViewGroup && node.getBackground() != null)) {
            int tw = rootCard != null ? rootCard.getWidth() : 0;
            int nw = node.getWidth();
            int nh = node.getHeight();
            boolean isFullCardWrapper = isRv || clsName.contains("ViewPager")
                    || (tw <= 0 && nh != 1 && nh != 2 && nh != 3)
                    || (tw > 0 && nw >= (tw * 8) / 10 && nh >= 48);
            if (isFullCardWrapper) {
                node.setBackground(null);
            }
        }
        if (isRv) return;
        if (node instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) node;
            for (int i = 0; i < vg.getChildCount(); i++) {
                stripMoreMenuInnerStockLayers(vg.getChildAt(i), rootCard);
            }
        }
    }

    public static void applyMoreMenuGlassStyle(Dialog dialog) {
        if (dialog == null || dialog.getWindow() == null) return;
        try {
            Context appCtx = SBrowserXPrefs.getAppContext();
            boolean compact = isCompactLayoutActive();
            boolean enabled = appCtx == null || SBrowserXPrefs.isMoreMenuBlurEnabled(appCtx);

            android.view.Window win = dialog.getWindow();
            if (compact && sStartPageBackdropActive) {
                try {
                    win.setNavigationBarColor(0x00000000);
                    if (android.os.Build.VERSION.SDK_INT >= 29) {
                        win.setNavigationBarContrastEnforced(false);
                    }
                } catch (Throwable ignored) {}
            }

            // Always apply Material You accent tinting on first open (even when More Menu blur is OFF)
            try {
                final View menuDecor = win.getDecorView();
                final Context menuCtx = dialog.getContext();
                if (menuDecor != null && menuCtx != null) {
                    final Runnable applyTint = () -> {
                        int cur = getMaterialYouAccentColor(menuCtx);
                        if (cur != 0) {
                            tintMoreMenuIconsSafely(menuDecor, menuCtx, cur);
                        } else {
                            revertMoreMenuIconsSafely(menuDecor);
                        }
                    };
                    applyTint.run();
                    menuDecor.post(applyTint);
                    menuDecor.postDelayed(applyTint, 60L);
                    menuDecor.postDelayed(applyTint, 150L);
                    if (!Boolean.TRUE.equals(menuDecor.getTag(TAG_MY_MENU_WATCH))) {
                        menuDecor.setTag(TAG_MY_MENU_WATCH, Boolean.TRUE);
                        menuDecor.getViewTreeObserver().addOnPreDrawListener(() -> {
                            applyTint.run();
                            return true;
                        });
                    }
                }
            } catch (Throwable ignored) {}

            if (!enabled) {
                return;
            }

            try {
                win.setDimAmount(0f);
                win.setFormat(android.graphics.PixelFormat.TRANSLUCENT);
            } catch (Throwable ignored) {}
        } catch (Throwable t) {
            Log.w(TAG, "applyMoreMenuGlassStyle failed", t);
        }
    }

    public static void applyExtensionsPopupGlassStyle(Object popupController) {
        if (popupController == null) return;
        try {
            Class<?> cls = popupController.getClass();
            Field fAct = cls.getDeclaredField("mActivity");
            fAct.setAccessible(true);
            Context ctx = (Context) fAct.get(popupController);
            Field fView = cls.getDeclaredField("mExtensionView");
            fView.setAccessible(true);
            View extView = (View) fView.get(popupController);
            Field fPopup = cls.getDeclaredField("mPopupWindow");
            fPopup.setAccessible(true);
            android.widget.PopupWindow popup = (android.widget.PopupWindow) fPopup.get(popupController);
            if (ctx == null || extView == null) return;

            Context appCtx = SBrowserXPrefs.getAppContext();
            boolean enabled = appCtx == null || SBrowserXPrefs.isExtensionsPopupBlurEnabled(appCtx);
            int transparency = appCtx != null ? SBrowserXPrefs.getExtensionsPopupTransparency(appCtx) : 50;

            android.content.res.Resources res = ctx.getResources();
            String pkg = ctx.getPackageName();
            boolean night = isBrowserNightMode(ctx);
            float density = res.getDisplayMetrics().density;
            int radiusId = res.getIdentifier("toolbar_option_menu_dialog_radius", "dimen", pkg);
            if (radiusId == 0) radiusId = res.getIdentifier("search_window_popup_radius", "dimen", pkg);
            int cornerPx = radiusId != 0 ? res.getDimensionPixelOffset(radiusId) : Math.round(26f * density);
            int baseRgb = night ? (isAmoledBlackEnabled() ? 0x000000 : 0x1E1E22) : 0xF6F6F8;
            int strokePx = Math.max(1, Math.round(density * 0.75f));
            int strokeColor = night ? 0x26FFFFFF : 0x66FFFFFF;

            if (popup != null) {
                popup.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(0x00000000));
            }

            if (!enabled) {
                clearSemBlurEffect(extView);
                GradientDrawable solid = new GradientDrawable();
                solid.setShape(GradientDrawable.RECTANGLE);
                solid.setCornerRadius(cornerPx);
                solid.setColor(withAlpha(baseRgb, 0xFF));
                solid.setStroke(strokePx, strokeColor);
                extView.setBackground(solid);
                applyExtensionsPopupIconContrast(extView, res, pkg, night, density);
                return;
            }

            // Full linear dynamic range matching More Menu: 15% -> ~93% dense, 60% -> ~43% glass, 95% -> ~5% clear
            float tNorm = Math.max(0f, Math.min(1f, (transparency - 15f) / 80f));
            int targetAlpha = night
                    ? clampByte(Math.round(238f - 226f * tNorm))
                    : clampByte(Math.round(240f - 130f * tNorm));
            boolean semBlurApplied = false;

            if (isOneUiWindowBlurHardwareSupported()) {
                int blurRadius = Math.round(60f + transparency * 1.4f); // 81..193
                int tintColor = withAlpha(baseRgb, targetAlpha);
                semBlurApplied = applySemBlurInfo(extView, blurRadius, tintColor, (float) cornerPx);
            } else {
                clearSemBlurEffect(extView);
            }

            GradientDrawable gd = new GradientDrawable();
            gd.setShape(GradientDrawable.RECTANGLE);
            gd.setCornerRadius(cornerPx);
            gd.setColor(semBlurApplied ? 0x00000000 : withAlpha(baseRgb, 0xFF));
            gd.setStroke(strokePx, strokeColor);
            extView.setBackground(gd);
            extView.setClipToOutline(true);

            // Ensure header & row action icons (gear, close, pin, overflow) stay high-contrast
            // in both Dark and Light browser themes over any wallpaper.
            applyExtensionsPopupIconContrast(extView, res, pkg, night, density);
        } catch (Throwable t) {
            Log.w(TAG, "applyExtensionsPopupGlassStyle failed", t);
        }
    }

    private static final java.util.WeakHashMap<View, int[]> sExtRvColorMap = new java.util.WeakHashMap<>();
    private static final java.util.WeakHashMap<View, Boolean> sExtRvListenerAttached = new java.util.WeakHashMap<>();

    private static void disableRecyclerViewItemAnimator(ViewGroup rv) {
        if (rv == null) return;
        try {
            for (Method m : rv.getClass().getMethods()) {
                if ("setItemAnimator".equals(m.getName()) && m.getParameterTypes().length == 1) {
                    m.invoke(rv, new Object[]{null});
                    break;
                }
            }
        } catch (Throwable ignored) {}
    }

    private static void tintExtensionImageView(android.widget.ImageView iv, int tintColor, boolean addPillBg, boolean night, float density) {
        if (iv == null) return;
        android.content.res.ColorStateList existing = iv.getImageTintList();
        boolean tintMatches = existing != null && existing.getDefaultColor() == tintColor
                && iv.getColorFilter() != null;
        boolean pillMatches = !addPillBg || (iv.getBackground() instanceof GradientDrawable);
        if (tintMatches && pillMatches) return;
        iv.setImageTintMode(android.graphics.PorterDuff.Mode.SRC_IN);
        iv.setImageTintList(android.content.res.ColorStateList.valueOf(tintColor));
        iv.setColorFilter(tintColor, android.graphics.PorterDuff.Mode.SRC_IN);
        iv.setAlpha(1.0f);
        if (addPillBg) {
            GradientDrawable pill = new GradientDrawable();
            pill.setShape(GradientDrawable.OVAL);
            pill.setColor(night ? 0x38FFFFFF : 0x1A000000);
            iv.setBackground(pill);
            int pad = Math.round(4f * density);
            iv.setPadding(pad, pad, pad, pad);
        }
    }

    private static boolean isExtensionAppIcon(android.widget.ImageView iv, View row) {
        if (iv == null) return true;
        if (iv instanceof android.widget.ImageButton) return false;
        try {
            int id = iv.getId();
            if (id != View.NO_ID) {
                String name = iv.getResources().getResourceEntryName(id).toLowerCase(java.util.Locale.ROOT);
                if (name.contains("pin") || name.contains("more") || name.contains("overflow")
                        || name.contains("menu") || name.contains("option") || name.contains("close")
                        || name.contains("manage") || name.contains("setting") || name.contains("btn")
                        || name.contains("button")) {
                    return false;
                }
                if (name.contains("icon") || name.contains("logo") || name.contains("favicon") || name.contains("image")) {
                    return true;
                }
            }
        } catch (Throwable ignored) {}
        if (iv.isClickable()) return false;
        if (row != null && row.getWidth() > 0 && iv.getLeft() > row.getWidth() / 2) {
            return false;
        }
        return true;
    }

    private static void walkAndTintExtensionPopup(View node, boolean insideRecycler, View currentRow, int iconColor, boolean night, float density) {
        if (node == null) return;
        boolean isRv = node.getClass().getName().contains("RecyclerView");
        if (isRv && node instanceof ViewGroup) {
            ViewGroup rv = (ViewGroup) node;
            for (int i = 0; i < rv.getChildCount(); i++) {
                View row = rv.getChildAt(i);
                walkAndTintExtensionPopup(row, true, row, iconColor, night, density);
            }
            return;
        }
        if (node instanceof android.widget.ImageView) {
            android.widget.ImageView iv = (android.widget.ImageView) node;
            if (!insideRecycler) {
                tintExtensionImageView(iv, iconColor, true, night, density);
            } else if (!isExtensionAppIcon(iv, currentRow)) {
                tintExtensionImageView(iv, iconColor, false, night, density);
            }
            return;
        }
        if (node instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) node;
            for (int i = 0; i < vg.getChildCount(); i++) {
                walkAndTintExtensionPopup(vg.getChildAt(i), insideRecycler, currentRow, iconColor, night, density);
            }
        }
    }

    private static ViewGroup findRecyclerViewInTree(View node) {
        if (node == null) return null;
        if (node.getClass().getName().contains("RecyclerView") && node instanceof ViewGroup) {
            return (ViewGroup) node;
        }
        if (node instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) node;
            for (int i = 0; i < vg.getChildCount(); i++) {
                ViewGroup found = findRecyclerViewInTree(vg.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    private static void applyExtensionsPopupIconContrast(
            final View extView,
            final android.content.res.Resources res,
            final String pkg,
            final boolean night,
            final float density) {
        if (extView == null) return;
        int _myEp = getMaterialYouAccentColor(extView != null ? extView.getContext() : null);
        final int iconColor = _myEp != 0 ? _myEp : (night ? 0xFFFFFFFF : 0xFF000000);

        final Runnable tintTree = () -> {
            try {
                walkAndTintExtensionPopup(extView, false, null, iconColor, night, density);
            } catch (Throwable ignored) {}
        };

        ViewGroup rv = findRecyclerViewInTree(extView);
        if (rv != null) {
            disableRecyclerViewItemAnimator(rv);
            sExtRvColorMap.put(rv, new int[]{iconColor, night ? 1 : 0});
            if (!Boolean.TRUE.equals(sExtRvListenerAttached.get(rv))) {
                sExtRvListenerAttached.put(rv, Boolean.TRUE);
                final boolean[] scheduled = new boolean[1];
                final Runnable deferredTint = () -> {
                    scheduled[0] = false;
                    try {
                        int[] cfg = sExtRvColorMap.get(rv);
                        int curColor = cfg != null ? cfg[0] : iconColor;
                        boolean curNight = cfg != null ? cfg[1] == 1 : night;
                        walkAndTintExtensionPopup(extView, false, null, curColor, curNight, density);
                    } catch (Throwable ignored) {}
                };
                rv.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
                    if (!scheduled[0]) {
                        scheduled[0] = true;
                        v.post(deferredTint);
                    }
                });
            }
        }

        tintTree.run();
        extView.post(tintTree);
        extView.postDelayed(tintTree, 80L);
    }


    private static final ThreadLocal<Object> sCustomizeMenuModelTL = new ThreadLocal<>();
    private static final ThreadLocal<Object> sDarkModeFragmentTL = new ThreadLocal<>();
    private static final ThreadLocal<Object> sPrivacyFragmentTL = new ThreadLocal<>();

    // --- Fix #1, #2, #4: Unified Dark Mode + True Colors + Pure AMOLED Websites ---

    /**
     * Returns:
     *   1 -> force web content dark mode ON
     *   0 -> force web content dark mode OFF
     *  -1 -> fall back to stock DarkModeUtils
     * Unified logic: whenever the browser itself is in Dark Mode (system OR manual),
     * websites follow Dark Mode; whenever browser is in Light Mode, websites stay Light
     * (unless Force Day Dark is explicitly turned ON).
     */
    private static volatile int sManualContentDarkState = -1; // -1=auto, 0=light sites, 1=dark sites
    private static volatile int sManualContentDarkTheme = -1; // browser night state when manual toggle was made
    private static volatile java.lang.ref.WeakReference<Object> sActiveWebDarkHandlerRef = new java.lang.ref.WeakReference<>(null);

    public static void onManualContentDarkModeToggled(final boolean enabled) {
        try {
            Context ctx = SBrowserXPrefs.getAppContext();
            boolean browserNight = isBrowserNightMode(ctx);
            sManualContentDarkState = enabled ? 1 : 0;
            sManualContentDarkTheme = browserNight ? 1 : 0;
        } catch (Throwable ignored) {
            sManualContentDarkState = enabled ? 1 : 0;
        }
        // Immediately strip or apply AMOLED CSS on the currently open tab so headers/nav bars don't stay black
        try {
            final Object handler = sActiveWebDarkHandlerRef.get();
            if (handler != null) {
                new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                    try {
                        if (enabled) {
                            applyAmoledAndColorFixCss(handler);
                        } else {
                            forceStripAmoledCssNow(handler);
                        }
                    } catch (Throwable ignored) {}
                });
            }
        } catch (Throwable ignored) {}
    }

    private static void forceStripAmoledCssNow(Object webDarkHandler) {
        if (webDarkHandler == null) return;
        try {
            Method evalM = sMethodWebDarkEvalJs;
            if (evalM == null) {
                evalM = webDarkHandler.getClass().getMethod("evaluateJavaScript", String.class);
                sMethodWebDarkEvalJs = evalM;
            }
            evalM.invoke(webDarkHandler, sBlinkForceDarkAtBoot ? SBROWSERX_FORCE_LIGHT_JS : SBROWSERX_REMOVE_AMOLED_JS);
        } catch (Throwable ignored) {}
    }

    public static void onBrowserNightModeChanged(boolean nightEnabled) {
        sManualContentDarkState = -1;
        sManualContentDarkTheme = -1;
        try {
            ensureDarkModeUtilsCache();
            if (sDmuInstance != null) {
                Class<?> bpCls = Class.forName("com.sec.android.app.sbrowser.common.device.setting_preference.BrowserPreferences");
                bpCls.getMethod("persistBoolean", String.class, boolean.class)
                        .invoke(sDmuInstance, "pref_content_dark_mode", nightEnabled);
            }
            Context ctx = SBrowserXPrefs.getAppContext();
            if (ctx != null) {
                ctx.getSharedPreferences(ctx.getPackageName() + "_preferences", Context.MODE_PRIVATE)
                        .edit().putInt("sbx_last_night_theme", nightEnabled ? 1 : 0).apply();
            }
        } catch (Throwable ignored) {}
    }

    public static void ensureDarkModeMenuItemEnabled(android.view.MenuItem item) {
        if (item == null) return;
        try {
            ensureDarkModeUtilsCache();
            boolean highContrast = sDmuInstance != null && sDmuIsHighContrast != null
                    && Boolean.TRUE.equals(sDmuIsHighContrast.invoke(sDmuInstance));
            Class<?> vuCls = Class.forName("com.sec.android.app.sbrowser.common.utils.ViewUtil");
            vuCls.getMethod("setMenuItemEnabled", android.view.MenuItem.class, boolean.class)
                    .invoke(null, item, !highContrast);
        } catch (Throwable ignored) {}
    }

    public static boolean isContentDarkModeActive(Context ctx) {
        try {
            ensureDarkModeUtilsCache();
            if (sDmuInstance != null) {
                Method m = sDmuInstance.getClass().getMethod("isContentDarkModeEnabled");
                Object res = m.invoke(sDmuInstance);
                if (res instanceof Boolean) return (Boolean) res;
            }
        } catch (Throwable ignored) {}
        return isBrowserNightMode(ctx) || isForceAdaptiveDarkEnabled();
    }

    public static int resolveContentDarkModeOverride(Object darkModeUtils) {
        try {
            if (darkModeUtils != null) {
                ensureDarkModeUtilsCache();
                boolean highContrast = sDmuIsHighContrast != null
                        && Boolean.TRUE.equals(sDmuIsHighContrast.invoke(darkModeUtils));
                if (highContrast) return 0;

                boolean browserNight = sDmuIsNightMode != null
                        && Boolean.TRUE.equals(sDmuIsNightMode.invoke(darkModeUtils));
                int curTheme = browserNight ? 1 : 0;

                // Always honor manual Light/Dark sites toggle from the More menu within the current browser theme
                if (sManualContentDarkState >= 0) {
                    if (sManualContentDarkTheme == -1 || sManualContentDarkTheme == curTheme) {
                        return sManualContentDarkState;
                    }
                    sManualContentDarkState = -1;
                    sManualContentDarkTheme = -1;
                }

                if (isForceAdaptiveDarkEnabled()) return 1;
                if (browserNight) {
                    try {
                        Context ctx = SBrowserXPrefs.getAppContext();
                        android.content.SharedPreferences sp = ctx != null
                                ? ctx.getSharedPreferences(ctx.getPackageName() + "_preferences", Context.MODE_PRIVATE)
                                : null;
                        int lastTheme = sp != null ? sp.getInt("sbx_last_night_theme", -1) : -1;
                        Class<?> bpCls = Class.forName("com.sec.android.app.sbrowser.common.device.setting_preference.BrowserPreferences");
                        // If the browser switched to Dark automatically via system theme without calling
                        // onBrowserNightModeChanged(true), heal the stale false persisted from Light Mode.
                        if (lastTheme == 0) {
                            bpCls.getMethod("persistBoolean", String.class, boolean.class)
                                    .invoke(darkModeUtils, "pref_content_dark_mode", true);
                            sp.edit().putInt("sbx_last_night_theme", 1).apply();
                            return 1;
                        }
                        if (sp != null && lastTheme == -1) {
                            sp.edit().putInt("sbx_last_night_theme", 1).apply();
                        }
                        Object persisted = bpCls.getMethod("getPersistedBoolean", String.class, boolean.class)
                                .invoke(darkModeUtils, "pref_content_dark_mode", true);
                        if (persisted instanceof Boolean) {
                            return ((Boolean) persisted) ? 1 : 0;
                        }
                    } catch (Throwable ignored) {}
                    return 1;
                }
                return 0;
            }
        } catch (Throwable ignored) {}
        return -1;
    }

    private static boolean isBrowserNightModeAtStartup(Context ctx) {
        try {
            if (ctx != null) {
                android.content.SharedPreferences sp = ctx.getSharedPreferences(
                        ctx.getPackageName() + "_preferences", Context.MODE_PRIVATE);
                boolean sysDefault = sp.getBoolean("pref_manage_dark_mode_system_default", true);
                if (sysDefault) {
                    int ui = ctx.getResources().getConfiguration().uiMode
                            & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
                    return ui == android.content.res.Configuration.UI_MODE_NIGHT_YES;
                }
                return sp.getBoolean("pref_night_mode", false);
            }
        } catch (Throwable ignored) {}
        return isBrowserNightMode(ctx);
    }

    private static boolean isApplyDefaultDarkSitesAtStartup(Context ctx) {
        try {
            if (ctx != null) {
                android.content.SharedPreferences sp = ctx.getSharedPreferences(
                        ctx.getPackageName() + "_preferences", Context.MODE_PRIVATE);
                return sp.getBoolean("pref_apply_default_dark_mode", true);
            }
        } catch (Throwable ignored) {}
        return isApplyDefaultDarkSitesEnabled();
    }

    private static void syncChromiumForceDarkSwitches(boolean enable) {
        try {
            Class<?> tcl = Class.forName("com.sec.terrace.TerraceCommandLine");
            if (enable) {
                tcl.getMethod("appendSwitchWithValue", String.class, String.class)
                        .invoke(null, "blink-settings", "forceDarkModeEnabled=true");
            } else if (sInCommandLineInit) {
                tcl.getMethod("removeSwitch", String.class).invoke(null, "blink-settings");
            }
        } catch (Throwable ignored) {}
    }

    public static int getTerraceBackgroundColorOverride(Context ctx) {
        try {
            Context c = ctx != null ? ctx : SBrowserXPrefs.getAppContext();
            boolean darkActive = isContentDarkModeActive(c);
            if (darkActive) {
                return isAmoledBlackEnabled() ? 0xFF000000 : 0xFF121212;
            }
        } catch (Throwable ignored) {}
        return 0;
    }

    public static void onTabLoadFinishedDarkCss(Object tabEventHandler) {
        if (tabEventHandler == null) return;
        try {
            Field f = sFieldTabWebDarkHandler;
            if (f == null) {
                f = tabEventHandler.getClass().getDeclaredField("mWebDarkCustomHandler");
                f.setAccessible(true);
                sFieldTabWebDarkHandler = f;
            }
            Object handler = f.get(tabEventHandler);
            if (handler != null) {
                applyAmoledAndColorFixCss(handler);
            }
        } catch (Throwable ignored) {}
        try {
            Context ctx = SBrowserXPrefs.getAppContext();
            if (ctx != null && SBrowserXPrefs.isTextReflowOnZoomEnabled(ctx)) {
                Field f = sFieldTabWebDarkHandler;
                if (f != null) {
                    Object handler = f.get(tabEventHandler);
                    if (handler != null) {
                        Method evalM = sMethodWebDarkEvalJs;
                        if (evalM == null) {
                            evalM = handler.getClass().getMethod("evaluateJavaScript", String.class);
                            sMethodWebDarkEvalJs = evalM;
                        }
                        evalM.invoke(handler, SBROWSERX_TEXT_REFLOW_JS);
                    }
                }
            }
        } catch (Throwable ignored) {}
        try {
            if (isGoogleTranslateEnabled()) {
                SBrowserXDomTranslator.maybeAutoTranslateOnLoad();
            }
        } catch (Throwable ignored) {}
    }

    private static boolean isApplyDefaultDarkSitesEnabled() {
        try {
            ensureDarkModeUtilsCache();
            if (sDmuInstance != null && sDmuIsApplyDefaultDark != null) {
                Object res = sDmuIsApplyDefaultDark.invoke(sDmuInstance);
                if (res instanceof Boolean) return (Boolean) res;
            }
        } catch (Throwable ignored) {}
        return true;
    }

    public static boolean adjustTerraceNightMode(boolean requested) {
        try {
            Class<?> bridge = Class.forName("com.sec.terrace.browser.prefs.TerracePrefServiceBridge");
            // Behavior 2 disables Samsung's VAX hue-shifting shader and preserves native prefers-color-scheme: dark.
            // Our ARM64 patch wires WebPreferences.night_mode_enabled directly into Blink's SetForceDarkModeEnabled.
            bridge.getMethod("setForceDarkBehavior", int.class).invoke(null, 2);
            bridge.getMethod("setUseNightDim", boolean.class, int.class).invoke(null, false, 0);
            if (isDarkBrightImagesEnabled()) {
                bridge.getMethod("setVAXContrastFactor", int.class).invoke(null, 100);
            }
        } catch (Throwable ignored) {}
        return requested;
    }

    private static final String SBROWSERX_TEXT_REFLOW_JS =
            "(function(){"
            + "if(window.__sbxReflowInit)return;window.__sbxReflowInit=1;"
            + "var reflowed=[];var active=false;var pinching=false;var touchCount=0;var midX=-1;var midY=-1;var tm=null;"
            + "var reset=function(){"
            + "if(!active&&!reflowed.length)return;"
            + "for(var i=0;i<reflowed.length;i++){try{var s=reflowed[i].style;s.maxWidth='';s.boxSizing='';s.tableLayout='';s.wordBreak='';}catch(e){}}"
            + "reflowed=[];active=false;"
            + "};"
            + "var recordMid=function(e){"
            + "if(!e.touches||e.touches.length<2)return;"
            + "midX=(e.touches[0].clientX+e.touches[1].clientX)/2;"
            + "midY=(e.touches[0].clientY+e.touches[1].clientY)/2;"
            + "};"
            + "var applyReflow=function(){"
            + "try{"
            + "if(pinching)return;"
            + "var vv=window.visualViewport;if(!vv)return;"
            + "if(vv.scale<=1.04){reset();return;}"
            + "var focalEl=null;"
            + "if(midX>=0&&midY>=0){"
            + "try{var hit=document.elementFromPoint(midX,midY);"
            + "if(hit)focalEl=hit.closest('p,h1,h2,h3,h4,h5,h6,li,blockquote,td,th,article,section,div')||hit;}catch(err){}"
            + "}"
            + "var targetW=Math.max(170,Math.floor(vv.width-16));"
            + "var els=document.querySelectorAll('h1,h2,h3,h4,h5,h6,p,li,dd,dt,blockquote,figcaption,pre,table,td,th,article,section,div');"
            + "var lim=Math.min(els.length,1200);"
            + "for(var i=0;i<lim;i++){"
            + "var el=els[i];var tn=el.tagName;"
            + "if(tn==='DIV'||tn==='SECTION'||tn==='ARTICLE'){"
            + "var hasTxt=false;for(var c=0;c<el.childNodes.length;c++){if(el.childNodes[c].nodeType===3&&el.childNodes[c].nodeValue.trim().length>16){hasTxt=true;break;}}"
            + "if(!hasTxt)continue;"
            + "}"
            + "var r=el.getBoundingClientRect();"
            + "if(r.width<=0)continue;"
            + "if(tn==='TABLE'&&r.width>targetW+6){"
            + "el.style.maxWidth=targetW+'px';el.style.tableLayout='fixed';el.style.boxSizing='border-box';"
            + "if(reflowed.indexOf(el)<0)reflowed.push(el);"
            + "}else if((tn==='TD'||tn==='TH')&&r.width>targetW/2){"
            + "el.style.wordBreak='break-word';el.style.boxSizing='border-box';"
            + "if(reflowed.indexOf(el)<0)reflowed.push(el);"
            + "}else if(r.width>targetW+8){"
            + "el.style.maxWidth=targetW+'px';el.style.boxSizing='border-box';el.style.wordBreak='break-word';"
            + "if(reflowed.indexOf(el)<0)reflowed.push(el);"
            + "}"
            + "}"
            + "active=true;"
            + "if(focalEl&&focalEl.isConnected){"
            + "try{focalEl.scrollIntoView({behavior:'instant',block:'nearest',inline:'start'});}"
            + "catch(se){try{focalEl.scrollIntoView(true);}catch(se2){}}"
            + "}"
            + "}catch(e){}};"
            + "var sched=function(){"
            + "if(pinching)return;"
            + "var vv=window.visualViewport;"
            + "if(vv&&vv.scale<=1.04){if(tm){clearTimeout(tm);tm=null;}reset();return;}"
            + "if(tm)clearTimeout(tm);tm=setTimeout(applyReflow,140);"
            + "};"
            + "window.addEventListener('touchstart',function(e){if(e.touches){touchCount=Math.max(touchCount,e.touches.length);if(e.touches.length>=2){pinching=true;if(tm){clearTimeout(tm);tm=null;}recordMid(e);}}},{passive:true});"
            + "window.addEventListener('touchmove',function(e){if(e.touches&&e.touches.length>=2){pinching=true;recordMid(e);}},{passive:true});"
            + "window.addEventListener('touchend',function(e){if(!e.touches||e.touches.length===0){var wasPinch=(touchCount>=2||pinching);touchCount=0;pinching=false;if(wasPinch)sched();}},{passive:true});"
            + "window.addEventListener('touchcancel',function(){touchCount=0;pinching=false;},{passive:true});"
            + "if(window.visualViewport){window.visualViewport.addEventListener('resize',sched);}"
            + "})();";

    private static final String SBROWSERX_AMOLED_JS =
            "(function(){"
            + "var olm=document.getElementById('sbrowserx-only-light-meta');if(olm&&olm.parentNode)olm.parentNode.removeChild(olm);"
            + "var olc=document.getElementById('sbrowserx-only-light-css');if(olc&&olc.parentNode)olc.parentNode.removeChild(olc);"
            + "var id='sbrowserx-amoled-css';"
            + "var root=document.head||document.documentElement;"
            + "if(!root)return;"
            + "var st=document.getElementById(id);"
            + "if(!st){st=document.createElement('style');st.id=id;root.appendChild(st);}"
            + "var css='img,picture,video,canvas{filter:none !important;opacity:1 !important;}';"
            + "var amoled=__AMOLED__;"
            + "var sel='body,main,article,section,header,footer,nav,aside,ul,li,div,table,tr,td,th';"
            + "if(amoled){"
            + "css+='html,body{background-color:#000000 !important;}';"
            + "var paintEl=function(el){"
            + "if(!el||el.nodeType!==1||el.getAttribute('data-sbx-amoled'))return;"
            + "var cs=getComputedStyle(el);"
            + "if(cs.backgroundImage&&cs.backgroundImage!=='none')return;"
            + "var bg=cs.backgroundColor;"
            + "if(!bg||bg==='transparent'||bg==='rgba(0, 0, 0, 0)')return;"
            + "var m=bg.match(/^rgba?\\((\\d+),\\s*(\\d+),\\s*(\\d+)(?:,\\s*([\\d.]+))?/);"
            + "if(!m)return;"
            + "if(m[4]!==undefined&&parseFloat(m[4])<0.7)return;"
            + "var r=+m[1],g=+m[2],b=+m[3];"
            + "var mx=Math.max(r,g,b),mn=Math.min(r,g,b),sat=mx-mn;"
            + "var isDarkNeutral=(mx<=64&&sat<=18);"
            + "var isLightNeutral=(mn>=200&&sat<=20);"
            + "if(!isDarkNeutral&&!isLightNeutral)return;"
            + "if(isLightNeutral){"
            + "var tn=el.tagName;"
            + "if(tn==='BUTTON'||tn==='INPUT'||tn==='SELECT'||tn==='TEXTAREA'||el.getAttribute('role')==='button')return;"
            + "if(el.offsetWidth>0&&el.offsetHeight>0&&(el.offsetWidth<48||el.offsetHeight<32))return;"
            + "}"
            + "el.setAttribute('data-sbx-amoled','1');"
            + "el.style.setProperty('background-color','#000000','important');"
            + "};"
            + "var queue=[];var qTimer=null;var queued=typeof WeakSet!=='undefined'?new WeakSet():null;"
            + "var pushOne=function(el){"
            + "if(!el||el.nodeType!==1||el.getAttribute('data-sbx-amoled'))return;"
            + "if(queued){if(queued.has(el))return;queued.add(el);}"
            + "queue.push(el);"
            + "if(!qTimer){qTimer=setTimeout(flush,120);}"
            + "};"
            + "var flush=function(){"
            + "qTimer=null;"
            + "try{"
            + "var processed=0;"
            + "while(queue.length&&processed<600){"
            + "var node=queue.shift();"
            + "if(queued)queued.delete(node);"
            + "if(!node||!node.isConnected)continue;"
            + "paintEl(node);processed++;"
            + "}"
            + "if(queue.length){qTimer=setTimeout(flush,80);}"
            + "}catch(e){}"
            + "};"
            + "var enqueueSubtree=function(n){"
            + "if(!n||n.nodeType!==1)return;"
            + "pushOne(n);"
            + "if(n.querySelectorAll){"
            + "var kids=n.querySelectorAll(sel);"
            + "for(var k=0;k<kids.length;k++){pushOne(kids[k]);}"
            + "}"
            + "};"
            + "var paintAll=function(){"
            + "try{"
            + "var els=document.querySelectorAll(sel);"
            + "for(var i=0;i<els.length;i++){pushOne(els[i]);}"
            + "}catch(e){}"
            + "};"
            + "paintAll();"
            + "if(!window.__sbxAmoledObs){"
            + "var mo=new MutationObserver(function(muts){"
            + "for(var i=0;i<muts.length;i++){"
            + "var added=muts[i].addedNodes;"
            + "if(!added)continue;"
            + "for(var j=0;j<added.length;j++){"
            + "var an=added[j];"
            + "if(an&&an.nodeType===1)enqueueSubtree(an);"
            + "}"
            + "}"
            + "});"
            + "if(document.documentElement)mo.observe(document.documentElement,{childList:true,subtree:true});"
            + "window.__sbxAmoledObs=mo;"
            + "if(document.readyState==='loading'){document.addEventListener('DOMContentLoaded',paintAll,{once:true});}"
            + "window.addEventListener('load',paintAll,{once:true});"
            + "setTimeout(paintAll,350);setTimeout(paintAll,1200);"
            + "}"
            + "}else{"
            + "try{if(window.__sbxAmoledObs){window.__sbxAmoledObs.disconnect();window.__sbxAmoledObs=null;}}catch(e){}"
            + "try{var prev=document.querySelectorAll('[data-sbx-amoled]');for(var j=0;j<prev.length;j++){prev[j].style.removeProperty('background-color');prev[j].removeAttribute('data-sbx-amoled');}}catch(e){}"
            + "}"
            + "st.textContent=css;"
            + "})();";

    private static final String SBROWSERX_REMOVE_AMOLED_JS =
            "(function(){try{if(window.__sbxAmoledObs){window.__sbxAmoledObs.disconnect();window.__sbxAmoledObs=null;}}catch(e){}var st=document.getElementById('sbrowserx-amoled-css');if(st&&st.parentNode)st.parentNode.removeChild(st);try{var prev=document.querySelectorAll('[data-sbx-amoled]');for(var j=0;j<prev.length;j++){prev[j].style.removeProperty('background-color');prev[j].removeAttribute('data-sbx-amoled');}}catch(e){}})();";

    private static final String SBROWSERX_FORCE_LIGHT_JS =
            "(function(){"
            + "try{if(window.__sbxAmoledObs){window.__sbxAmoledObs.disconnect();window.__sbxAmoledObs=null;}}catch(e){}"
            + "var st=document.getElementById('sbrowserx-amoled-css');if(st&&st.parentNode)st.parentNode.removeChild(st);"
            + "try{var prev=document.querySelectorAll('[data-sbx-amoled]');for(var j=0;j<prev.length;j++){prev[j].style.removeProperty('background-color');prev[j].removeAttribute('data-sbx-amoled');}}catch(e){}"
            + "var root=document.head||document.documentElement;if(!root)return;"
            + "var m=document.getElementById('sbrowserx-only-light-meta');"
            + "if(!m){m=document.createElement('meta');m.id='sbrowserx-only-light-meta';m.name='color-scheme';m.content='only light';root.appendChild(m);}"
            + "var c=document.getElementById('sbrowserx-only-light-css');"
            + "if(!c){c=document.createElement('style');c.id='sbrowserx-only-light-css';c.textContent=':root,html,body{color-scheme:only light !important;}';root.appendChild(c);}"
            + "})();";

    public static void applyAmoledAndColorFixCss(Object webDarkHandler) {
        if (webDarkHandler == null) return;
        sActiveWebDarkHandlerRef = new java.lang.ref.WeakReference<>(webDarkHandler);
        try {
            Context ctx = SBrowserXPrefs.getAppContext();
            boolean darkActive = isContentDarkModeActive(ctx);
            if (!darkActive) {
                removeAmoledAndColorFixCss(webDarkHandler);
                return;
            }
            boolean amoled = isAmoledBlackEnabled();
            boolean forceLight = true;
            String js = SBROWSERX_AMOLED_JS
                    .replace("__AMOLED__", amoled ? "true" : "false")
                    .replace("__FORCE_LIGHT__", forceLight ? "true" : "false");
            Method evalM = sMethodWebDarkEvalJs;
            if (evalM == null) {
                evalM = webDarkHandler.getClass().getMethod("evaluateJavaScript", String.class);
                sMethodWebDarkEvalJs = evalM;
            }
            evalM.invoke(webDarkHandler, js);
        } catch (Throwable ignored) {}
    }

    public static void removeAmoledAndColorFixCss(Object webDarkHandler) {
        if (webDarkHandler == null) return;
        try {
            Context ctx = SBrowserXPrefs.getAppContext();
            // Never strip icon-protection / AMOLED CSS while browser Dark Mode is still active
            // (WebDarkCustomHandler.updateCustomCss(4) calls removeCustomCss() on tab switch when
            // "Use website dark theme" is ON, which previously deleted our <style> right away).
            if (isContentDarkModeActive(ctx)) {
                applyAmoledAndColorFixCss(webDarkHandler);
                return;
            }
            Method evalM = sMethodWebDarkEvalJs;
            if (evalM == null) {
                evalM = webDarkHandler.getClass().getMethod("evaluateJavaScript", String.class);
                sMethodWebDarkEvalJs = evalM;
            }
            evalM.invoke(webDarkHandler, sBlinkForceDarkAtBoot ? SBROWSERX_FORCE_LIGHT_JS : SBROWSERX_REMOVE_AMOLED_JS);
        } catch (Throwable ignored) {}
    }

    // --- Fix #1 (v0.9.2): Mutual exclusion between Vivid Images and Samsung Web Dark Mode Brightness ---

    public static void recordDarkModeFragment(Object fragment) {
        sDarkModeFragmentTL.set(fragment);
    }

    public static void syncDarkBrightnessExclusionFromTL() {
        Object fragment = sDarkModeFragmentTL.get();
        sDarkModeFragmentTL.remove();
        syncDarkBrightnessExclusion(fragment);
    }

    public static void syncDarkBrightnessExclusion(Object fragment) {
        if (fragment == null) return;
        try {
            Method findPref = fragment.getClass().getMethod("findPreference", CharSequence.class);
            // Permanently hide Samsung's obsolete Web Dark Mode Brightness slider & thumbnail
            for (String k : new String[] {
                    "pref_web_dark_mode_brightness_title",
                    "pref_web_dark_mode_brightness_thumbnail",
                    "pref_web_dark_mode_brightness"
            }) {
                Object p = findPref.invoke(fragment, k);
                if (p != null) {
                    p.getClass().getMethod("setVisible", boolean.class).invoke(p, false);
                }
            }

            // Hide Samsung's obsolete "Apply default dark mode" toggle; Blink CIELAB handles
            // native dark + light sites automatically, and users can switch individual sites via More -> Light mode.
            Object applyPref = findPref.invoke(fragment, "pref_apply_default_dark_mode");
            if (applyPref != null) {
                applyPref.getClass().getMethod("setVisible", boolean.class).invoke(applyPref, false);
            }
            Object amoledPref = findPref.invoke(fragment, "sbrowserx_dark_amoled");
            if (amoledPref != null) {
                amoledPref.getClass().getMethod("setVisible", boolean.class).invoke(amoledPref, true);
            }
        } catch (Throwable ignored) {}
    }

    public static void onNativeApplyDefaultDarkToggled(Object fragment, Object newValue) {
        try {
            syncDarkBrightnessExclusion(fragment);
        } catch (Throwable ignored) {}
    }

    private static volatile boolean sSyncingAutoHighContrast = false;

    /**
     * Issue #20: Automatically synchronizes Samsung's native High Contrast Mode with Dark Mode
     * (both manual and system-theme sync). Enables High Contrast when Dark Mode is active and
     * disables it when switching back to Light Mode.
     */
    public static void syncAutoHighContrastWithDarkMode(Object darkModeUtils) {
        if (sSyncingAutoHighContrast || darkModeUtils == null) return;
        Context ctx = SBrowserXPrefs.getAppContext();
        if (ctx == null || !SBrowserXPrefs.isAutoHighContrastInDarkEnabled(ctx)) return;
        sSyncingAutoHighContrast = true;
        try {
            boolean nightEnabled = Boolean.TRUE.equals(
                    darkModeUtils.getClass().getMethod("isNightModeEnabled").invoke(darkModeUtils));
            boolean currentHc = Boolean.TRUE.equals(
                    darkModeUtils.getClass().getMethod("isHighContrastModeEnabled").invoke(darkModeUtils));
            if (currentHc != nightEnabled) {
                Class<?> bpCls = Class.forName(
                        "com.sec.android.app.sbrowser.common.device.setting_preference.BrowserPreferences");
                bpCls.getMethod("persistBoolean", String.class, boolean.class)
                        .invoke(darkModeUtils, "pref_high_contrast_mode", nightEnabled);
                try {
                    Class<?> thCls = Class.forName("com.sec.terrace.TerraceHelper");
                    Object th = thCls.getMethod("getInstance").invoke(null);
                    if (Boolean.TRUE.equals(thCls.getMethod("isInitialized").invoke(th))) {
                        Class<?> bridge = Class.forName("com.sec.terrace.browser.prefs.TerracePrefServiceBridge");
                        bridge.getMethod("setHighContrastMode", boolean.class).invoke(null, nightEnabled);
                    }
                } catch (Throwable ignored) {}
            }
        } catch (Throwable t) {
            Log.w(TAG, "syncAutoHighContrastWithDarkMode skipped", t);
        } finally {
            sSyncingAutoHighContrast = false;
        }
    }

    private static void applyAutoHighContrastNow(Object fragment, Context ctx, boolean enabled) {
        try {
            Class<?> dmuCls = Class.forName("com.sec.android.app.sbrowser.common.device.DarkModeUtils");
            Object dmu = dmuCls.getMethod("getInstance").invoke(null);
            if (dmu != null) {
                boolean targetHc = false;
                if (enabled) {
                    targetHc = Boolean.TRUE.equals(dmuCls.getMethod("isNightModeEnabled").invoke(dmu));
                }
                Class<?> bpCls = Class.forName(
                        "com.sec.android.app.sbrowser.common.device.setting_preference.BrowserPreferences");
                bpCls.getMethod("persistBoolean", String.class, boolean.class)
                        .invoke(dmu, "pref_high_contrast_mode", targetHc);
                dmuCls.getMethod("setDefaultNightModeIfNeeded").invoke(dmu);

                if (fragment != null) {
                    Method findPref = fragment.getClass().getMethod("findPreference", CharSequence.class);
                    Object hcPref = findPref.invoke(fragment, "pref_high_contrast_mode");
                    if (hcPref != null) {
                        hcPref.getClass().getMethod("setChecked", boolean.class).invoke(hcPref, targetHc);
                    }

                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "applyAutoHighContrastNow skipped", t);
        }
    }

    // --- Fix #2 (v0.9.2): Zero-Jitter Compact Bar (Direct Android View Translation, No Bitmap Swap) ---

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static boolean handleCompactBottomOffsetY(Object handler, Object tabDelegate, float bottomControlsOffsetYPix) {
        if (handler == null || tabDelegate == null) return false;
        try {
            if (sCompactFieldOffset == null || sCompactFieldTopBar == null) {
                Class<?> baseCls = handler.getClass().getSuperclass();
                if (baseCls == null) return false;
                Field fOff = baseCls.getDeclaredField("mBottomControlsOffsetYPix");
                fOff.setAccessible(true);
                Field fTop = baseCls.getDeclaredField("mTopBar");
                fTop.setAccessible(true);
                Method mShow = baseCls.getMethod("showTopBar");
                sCompactFieldOffset = fOff;
                sCompactFieldTopBar = fTop;
                sCompactMethodShowTopBar = mShow;
            }

            sCompactFieldOffset.setFloat(handler, bottomControlsOffsetYPix);
            Object topBar = sCompactFieldTopBar.get(handler);
            if (!(topBar instanceof View)) return false;
            View topBarView = (View) topBar;

            Class<?> tdCls = tabDelegate.getClass();
            if (sCachedTabDelegateCls != tdCls) {
                if (sBitmapLayerEnumCls == null) {
                    sBitmapLayerEnumCls = Class.forName("com.sec.terrace.content.browser.TerraceBitmapLayer$BitmapLayer");
                    sBitmapLayerBottom = Enum.valueOf((Class<Enum>) sBitmapLayerEnumCls, "BITMAP_LAYER_BOTTOMBAR");
                }
                sTabMethodUpdateBitmapLayer = tdCls.getMethod("updateBitmapToolbarLayerVisibility", sBitmapLayerEnumCls, boolean.class);
                sTabMethodIsFullScreen = tdCls.getMethod("isFullScreenMode");
                sTabMethodIsLoading = tdCls.getMethod("isLoading");
                sCachedTabDelegateCls = tdCls;
            }

            try {
                if (sTabMethodUpdateBitmapLayer != null && sBitmapLayerBottom != null) {
                    sTabMethodUpdateBitmapLayer.invoke(tabDelegate, sBitmapLayerBottom, false);
                }
            } catch (Throwable ignored) {}

            if (sTabMethodIsFullScreen != null && Boolean.TRUE.equals(sTabMethodIsFullScreen.invoke(tabDelegate))) {
                return true;
            }

            boolean loading = sTabMethodIsLoading != null
                    && Boolean.TRUE.equals(sTabMethodIsLoading.invoke(tabDelegate));

            if (topBarView.getVisibility() != View.VISIBLE && sCompactMethodShowTopBar != null) {
                sCompactMethodShowTopBar.invoke(handler);
            }

            // Deadzone (4px) + loading lock + 0.25px dedup for silky 120Hz scrolling with zero reflection overhead
            float prevTy = topBarView.getTranslationY();
            float ty = (loading || bottomControlsOffsetYPix <= 4.0f) ? 0.0f : bottomControlsOffsetYPix;
            if (Math.abs(prevTy - ty) >= 0.25f) {
                topBarView.setTranslationY(ty);
            }
            if (ty > 4.0f) {
                // While translated off-screen, a layout traversal (e.g. YouTube PiP closing -> updateToolbarButtons)
                // can shrink SurfaceFlinger's visible region to just the status bar (0..102).
                // Resync transparent region when sliding back onto the screen.
                sCompactNeedsRegionSync = true;
                if (ty < prevTy && (sCompactLastRegionSyncTy < 0.0f || Math.abs(ty - sCompactLastRegionSyncTy) >= 24.0f)) {
                    sCompactLastRegionSyncTy = ty;
                    syncCompactTransparentRegion(topBarView);
                }
            } else if (sCompactNeedsRegionSync || prevTy > 0.25f) {
                sCompactNeedsRegionSync = false;
                sCompactLastRegionSyncTy = -1.0f;
                syncCompactTransparentRegion(topBarView);
                topBarView.invalidate();
            }
            if (topBarView.getAlpha() != 1.0f) topBarView.setAlpha(1.0f);
            if (topBarView.getScaleX() != 1.0f) topBarView.setScaleX(1.0f);
            if (topBarView.getScaleY() != 1.0f) topBarView.setScaleY(1.0f);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    private static void syncCompactTransparentRegion(View topBarView) {
        if (topBarView == null) return;
        try {
            android.view.ViewParent parent = topBarView.getParent();
            if (parent != null) {
                parent.requestTransparentRegion(topBarView);
            }
        } catch (Throwable ignored) {}
    }

    public static void resetCompactBarTranslation(Object handler) {
        if (handler == null) return;
        try {
            if (sCompactFieldTopBar == null) {
                Class<?> baseCls = handler.getClass().getSuperclass();
                if (baseCls == null) return;
                Field fTop = baseCls.getDeclaredField("mTopBar");
                fTop.setAccessible(true);
                sCompactFieldTopBar = fTop;
            }
            Object topBar = sCompactFieldTopBar.get(handler);
            if (topBar instanceof View) {
                View v = (View) topBar;
                v.setTranslationY(0.0f);
                v.setAlpha(1.0f);
                v.setScaleX(1.0f);
                v.setScaleY(1.0f);
                sCompactNeedsRegionSync = false;
                sCompactLastRegionSyncTy = -1.0f;
                syncCompactTransparentRegion(v);
                v.invalidate();
            }
        } catch (Throwable ignored) {}
    }

    public static void onCompactHandlerShow(Object handler, Object tabDelegate) {
        if (handler == null || tabDelegate == null) return;
        try {
            Class<?> tdCls = tabDelegate.getClass();
            if (Boolean.TRUE.equals(tdCls.getMethod("isFullScreenMode").invoke(tabDelegate))) return;
            try {
                if (Boolean.TRUE.equals(tdCls.getMethod("isFullscreenVideoMode").invoke(tabDelegate))) return;
            } catch (Throwable ignored) {}

            Class<?> baseCls = handler.getClass().getSuperclass();
            if (baseCls == null) return;

            Field fCtx = baseCls.getDeclaredField("mContext");
            fCtx.setAccessible(true);
            Object ctx = fCtx.get(handler);
            if (ctx instanceof Context) {
                try {
                    Class<?> dlu = Class.forName("com.sec.android.app.sbrowser.common.device.DeviceLayoutUtil");
                    if (Boolean.TRUE.equals(dlu.getMethod("isImmersiveMode", Context.class).invoke(null, ctx))) {
                        return;
                    }
                } catch (Throwable ignored) {}
            }

            Field fDel = baseCls.getDeclaredField("mDelegate");
            fDel.setAccessible(true);
            Object delegate = fDel.get(handler);
            if (delegate != null) {
                Class<?> delCls = delegate.getClass();
                if (Boolean.TRUE.equals(delCls.getMethod("isFindOnPageRunning").invoke(delegate))) return;
                if (Boolean.TRUE.equals(delCls.getMethod("isResultViewShowing").invoke(delegate))) return;
                if (Boolean.TRUE.equals(delCls.getMethod("isLocationBarEditMode").invoke(delegate))) return;
                if (Boolean.TRUE.equals(delCls.getMethod("isMultiTabShowing").invoke(delegate))) return;
                if (!Boolean.TRUE.equals(delCls.getMethod("shouldTopBarShow").invoke(delegate))) return;
            }

            try {
                if (sBitmapLayerEnumCls == null) {
                    sBitmapLayerEnumCls = Class.forName("com.sec.terrace.content.browser.TerraceBitmapLayer$BitmapLayer");
                    sBitmapLayerBottom = Enum.valueOf((Class<Enum>) sBitmapLayerEnumCls, "BITMAP_LAYER_BOTTOMBAR");
                }
                tdCls.getMethod("updateBitmapToolbarLayerVisibility", sBitmapLayerEnumCls, boolean.class)
                        .invoke(tabDelegate, sBitmapLayerBottom, false);
            } catch (Throwable ignored) {}

            Field fOff = baseCls.getDeclaredField("mBottomControlsOffsetYPix");
            fOff.setAccessible(true);
            fOff.setFloat(handler, 0.0f);

            resetCompactBarTranslation(handler);
            baseCls.getMethod("showTopBar").invoke(handler);
        } catch (Throwable ignored) {}
    }

    public static boolean restoreCompactBarOnResume(Object manager) {
        if (manager == null) return false;
        try {
            Class<?> mgrCls = manager.getClass();
            Field fHandler = mgrCls.getDeclaredField("mHandler");
            fHandler.setAccessible(true);
            Object handler = fHandler.get(manager);
            if (handler == null || !"HideToolbarHandlerCompact".equals(handler.getClass().getSimpleName())) {
                return false;
            }

            Field fDel = mgrCls.getDeclaredField("mDelegate");
            fDel.setAccessible(true);
            Object delegate = fDel.get(manager);
            if (delegate == null) return false;

            Class<?> delCls = delegate.getClass();
            Object tab = delCls.getMethod("getCurrentTab").invoke(delegate);
            if (tab == null) return false;

            Class<?> tabIface = Class.forName("com.sec.android.app.sbrowser.common.model.sbrowser_tab.SBrowserTabDelegate");
            Method mInvalid = mgrCls.getMethod("isInvalidTab", tabIface);
            if (Boolean.TRUE.equals(mInvalid.invoke(manager, tab))) return false;

            Class<?> tdCls = tab.getClass();
            if (Boolean.TRUE.equals(tdCls.getMethod("isFullScreenMode").invoke(tab))) return false;
            try {
                if (Boolean.TRUE.equals(tdCls.getMethod("isFullscreenVideoMode").invoke(tab))) return false;
            } catch (Throwable ignored) {}

            Field fCtx = mgrCls.getDeclaredField("mContext");
            fCtx.setAccessible(true);
            Object ctx = fCtx.get(manager);
            if (ctx instanceof Context) {
                try {
                    Class<?> dlu = Class.forName("com.sec.android.app.sbrowser.common.device.DeviceLayoutUtil");
                    if (Boolean.TRUE.equals(dlu.getMethod("isImmersiveMode", Context.class).invoke(null, ctx))) {
                        return false;
                    }
                } catch (Throwable ignored) {}
            }

            if (Boolean.TRUE.equals(delCls.getMethod("isFindOnPageRunning").invoke(delegate))) return false;
            if (Boolean.TRUE.equals(delCls.getMethod("isResultViewShowing").invoke(delegate))) return false;
            if (Boolean.TRUE.equals(delCls.getMethod("isLocationBarEditMode").invoke(delegate))) return false;
            if (Boolean.TRUE.equals(delCls.getMethod("isMultiTabShowing").invoke(delegate))) return false;
            if (!Boolean.TRUE.equals(delCls.getMethod("shouldTopBarShow").invoke(delegate))) return false;

            // Reset native Compact pill state & disable stale GPU bitmap layer
            onCompactHandlerShow(handler, tab);

            // Force Chromium browser controls to SHOWN (1) immediately so stuck offset=464 resets to 0,
            // then restore BOTH (3) on the next frame (setBrowserControlsState auto-respects isToolbarFixed()).
            Method mSetState = mgrCls.getMethod("setBrowserControlsState", tabIface, int.class, boolean.class);
            mSetState.invoke(manager, tab, 1, false);

            Class<?> baseCls = handler.getClass().getSuperclass();
            Object topBarObj = null;
            if (baseCls != null) {
                Field fTop = baseCls.getDeclaredField("mTopBar");
                fTop.setAccessible(true);
                topBarObj = fTop.get(handler);
            }
            final Object finalManager = manager;
            final Object finalTab = tab;
            final Method finalSetState = mSetState;
            final Object finalHandler = handler;
            Runnable restoreBoth = new Runnable() {
                @Override
                public void run() {
                    try {
                        resetCompactBarTranslation(finalHandler);
                        finalSetState.invoke(finalManager, finalTab, 3, false);
                    } catch (Throwable ignored) {}
                }
            };
            if (topBarObj instanceof View) {
                ((View) topBarObj).postDelayed(restoreBoth, 80L);
            } else {
                new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(restoreBoth, 80L);
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void notifyCompactToolbarUpdated() {
        try {
            Class<?> ctm = Class.forName("com.sec.android.app.sbrowser.common.customize_toolbar.CustomizeToolbarManager");
            Object inst = ctm.getMethod("getInstance").invoke(null);
            ctm.getMethod("reloadMenu").invoke(inst);
        } catch (Throwable t) {
            Log.w(TAG, "notifyCompactToolbarUpdated failed", t);
        }
    }

    // --- Fix #3: Stabilize Compact Bar on Refresh/Load + Replace Galaxy AI Icon ---

    public static boolean shouldStabilizeCompactBarOnLoad(Object handler, Object tabDelegate) {
        if (handler == null || tabDelegate == null) return false;
        try {
            // Never let Samsung's unfinished 0.85x shrink/fade jitter run on Compact pill
            Class<?> baseCls = handler.getClass().getSuperclass();
            if (baseCls != null) {
                Field fTop = baseCls.getDeclaredField("mTopBar");
                fTop.setAccessible(true);
                Object topBar = fTop.get(handler);
                if (topBar != null) {
                    topBar.getClass().getMethod("setAlpha", float.class).invoke(topBar, 1.0f);
                    topBar.getClass().getMethod("setScaleX", float.class).invoke(topBar, 1.0f);
                    topBar.getClass().getMethod("setScaleY", float.class).invoke(topBar, 1.0f);
                }
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void recordCustomizeMenuModel(Object model) {
        sCustomizeMenuModelTL.set(model);
    }

    private static List<MenuItem> stripCompactExtensionButtons(List<MenuItem> items, android.content.res.Resources res, String pkg) {
        if (items == null || items.isEmpty() || res == null || pkg == null) return items;
        int extId = res.getIdentifier("action_extensions", "id", pkg);
        int origExtId = res.getIdentifier("action_origin_toolbar_extensions", "id", pkg);
        if (extId == 0 && origExtId == 0) return items;
        java.util.Iterator<MenuItem> itClean = items.iterator();
        while (itClean.hasNext()) {
            MenuItem mi = itClean.next();
            if (mi == null) { itClean.remove(); continue; }
            int id = mi.getItemId();
            if ((extId != 0 && id == extId) || (origExtId != 0 && id == origExtId)) {
                itClean.remove();
            }
        }
        return items;
    }

    @SuppressWarnings("unchecked")
    public static List<MenuItem> replaceCompactAiButton(List<MenuItem> items) {
        Object model = sCustomizeMenuModelTL.get();
        sCustomizeMenuModelTL.remove();
        if (items == null || items.isEmpty() || !isCompactLayoutActive()) return items;
        try {
            Context ctx = SBrowserXPrefs.getAppContext();
            if (ctx == null) return items;
            String pkg = ctx.getPackageName();
            android.content.res.Resources res = ctx.getResources();
            int aiId = res.getIdentifier("action_browsing_assist", "id", pkg);

            int aiIdx = -1;
            if (aiId != 0) {
                for (int i = 0; i < items.size(); i++) {
                    MenuItem mi = items.get(i);
                    if (mi != null && mi.getItemId() == aiId) {
                        aiIdx = i;
                        break;
                    }
                }
            }

            List<MenuItem> copy = new ArrayList<>(items);
            if (aiIdx < 0) {
                return stripCompactExtensionButtons(copy, res, pkg);
            }

            String choice = SBrowserXPrefs.getCompactAiButton(ctx);
            if (SBrowserXPrefs.COMPACT_BTN_HIDE.equals(choice)) {
                copy.remove(aiIdx);
                return stripCompactExtensionButtons(copy, res, pkg);
            }

            String targetResName;
            if (SBrowserXPrefs.COMPACT_BTN_BOOKMARKS.equals(choice)) targetResName = "action_bookmarks";
            else if (SBrowserXPrefs.COMPACT_BTN_SHARE.equals(choice)) targetResName = "action_share";
            else if (SBrowserXPrefs.COMPACT_BTN_DOWNLOADS.equals(choice)) targetResName = "action_downloads";
            else if (SBrowserXPrefs.COMPACT_BTN_HISTORY.equals(choice)) targetResName = "action_history";
            else if (SBrowserXPrefs.COMPACT_BTN_HOME.equals(choice)) targetResName = "action_home";
            else targetResName = "action_new_tab";

            int targetId = res.getIdentifier(targetResName, "id", pkg);
            if (targetId == 0 || model == null) {
                copy.remove(aiIdx);
                return stripCompactExtensionButtons(copy, res, pkg);
            }

            // Avoid duplicate if already present in toolbar
            for (MenuItem mi : copy) {
                if (mi != null && mi.getItemId() == targetId) {
                    copy.remove(aiIdx);
                    return stripCompactExtensionButtons(copy, res, pkg);
                }
            }

            Field fMenu = model.getClass().getDeclaredField("mMenu");
            fMenu.setAccessible(true);
            Menu menu = (Menu) fMenu.get(model);
            MenuItem replacement = menu != null ? menu.findItem(targetId) : null;
            if (replacement != null) {
                replacement.setVisible(true);
                copy.set(aiIdx, replacement);
            } else {
                copy.remove(aiIdx);
            }
            // Only strip dynamic extension / add-ons buttons from Compact bar so user-chosen native toolbar buttons are preserved.
            return stripCompactExtensionButtons(copy, res, pkg);
        } catch (Throwable t) {
            Log.w(TAG, "replaceCompactAiButton failed", t);
            return items;
        }
    }

    // --- Fix monochrome Translate icon inheriting More Menu Material You tint in CustomizeToolsMenuAdapter ---

    public static void fixCustomizeToolsExtensionIcon(Object viewHolder) {
        if (viewHolder == null) return;
        try {
            Field fIcon = viewHolder.getClass().getDeclaredField("mIcon");
            fIcon.setAccessible(true);
            Object iconObj = fIcon.get(viewHolder);
            if (!(iconObj instanceof ImageView)) return;
            ImageView iv = (ImageView) iconObj;
            android.graphics.drawable.Drawable d = iv.getDrawable();
            if (d == null || !isMonochromeDrawable(d)) return;
            Context ctx = iv.getContext();
            int targetColor;
            int resId = ctx.getResources().getIdentifier(
                    "customize_toolbar_tools_item_icon_color", "color", ctx.getPackageName());
            if (resId != 0) {
                targetColor = ctx.getColor(resId);
            } else {
                targetColor = isBrowserNightMode(ctx) ? 0xFFE9E9EC : 0xFF252528;
            }
            // Clear any ColorFilter/TintList inherited from More Menu without mutating shared Drawable state.
            iv.setImageTintList(null);
            iv.clearColorFilter();
            if (d instanceof android.graphics.drawable.BitmapDrawable) {
                android.graphics.Bitmap bmp = ((android.graphics.drawable.BitmapDrawable) d).getBitmap();
                if (bmp != null && !bmp.isRecycled()) {
                    android.graphics.drawable.BitmapDrawable copy =
                            new android.graphics.drawable.BitmapDrawable(ctx.getResources(), bmp);
                    copy.setColorFilter(targetColor, android.graphics.PorterDuff.Mode.SRC_IN);
                    iv.setImageDrawable(copy);
                    return;
                }
            }
            iv.setColorFilter(targetColor, android.graphics.PorterDuff.Mode.SRC_IN);
        } catch (Throwable ignored) {}
    }

    // --- Fix #5: Crisp, High-Contrast Typography & Icons in Side More Menu ---

    public static void enhanceMoreMenuItemCrispness(Object viewHolder) {
        if (viewHolder == null) return;
        try {
            Field fItemView = viewHolder.getClass().getField("itemView");
            View root = (View) fItemView.get(viewHolder);
            if (root == null) return;
            boolean night = isBrowserNightMode(root.getContext());
            boolean enabled = root.isEnabled();
            int activeColor = night ? 0xFFFFFFFF : 0xFF000000;
            int disabledColor = night ? 0x99FFFFFF : 0x8A000000;
            int targetColor = enabled ? activeColor : disabledColor;
            int myAccent = getMaterialYouAccentColor(root.getContext());
            int iconColor = targetColor;
            if (myAccent != 0) {
                iconColor = enabled ? myAccent : ((myAccent & 0x00FFFFFF) | 0x80000000);
            }
            Typeface mediumTf = Typeface.create("sans-serif-medium", Typeface.NORMAL);
            applyCrispMenuRecursive(root, targetColor, iconColor, mediumTf);
        } catch (Throwable ignored) {}
    }

    private static void applyCrispMenuRecursive(View v, int textColor, int iconColor, Typeface tf) {
        if (v instanceof TextView) {
            TextView tv = (TextView) v;
            tv.setTypeface(tf);
            tv.setTextColor(textColor);
        } else if (v instanceof ImageView) {
            ImageView iv = (ImageView) v;
            if (iv.getDrawable() != null && !isSemanticColoredBarIcon(iv, iv.getContext())) {
                android.graphics.drawable.Drawable d = iv.getDrawable().mutate();
                d.setTintList(null);
                d.setColorFilter(iconColor, android.graphics.PorterDuff.Mode.SRC_IN);
                iv.setImageTintList(android.content.res.ColorStateList.valueOf(iconColor));
                iv.setColorFilter(iconColor, android.graphics.PorterDuff.Mode.SRC_IN);
                iv.invalidate();
            }
        } else if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                applyCrispMenuRecursive(vg.getChildAt(i), textColor, iconColor, tf);
            }
        }
    }

    public static void applyUrlBarGlassStyle(Object locationBarObj) {
        if (locationBarObj == null) return;
        disableAutofillOnLocationBar(locationBarObj);
        try {
            Context ctx = SBrowserXPrefs.getAppContext();
            if (ctx != null && !SBrowserXPrefs.isUrlBarBlurEnabled(ctx)) return;

            View urlBarParent = (View) locationBarObj.getClass().getMethod("getUrlBarParent").invoke(locationBarObj);
            if (urlBarParent == null) return;
            Drawable bg = urlBarParent.getBackground();
            if (bg == null) return;
            Drawable current = bg.getCurrent();
            if (current == null) return;
            Drawable mutated = current.mutate();

            boolean isEdit = false;
            try {
                Object res = locationBarObj.getClass().getMethod("isEditMode").invoke(locationBarObj);
                isEdit = Boolean.TRUE.equals(res);
            } catch (Throwable ignored) {}

            int transparency = ctx != null ? SBrowserXPrefs.getUrlBarTransparency(ctx) : 50;
            int opacity = 100 - transparency; // 15..85
            int alpha = clampByte(Math.round(255f * opacity / 100f));
            if (isEdit) {
                alpha = Math.max(alpha, 215);
            }
            mutated.setAlpha(alpha);

            if (mutated instanceof GradientDrawable && !isEdit && alpha < 220) {
                Context vCtx = urlBarParent.getContext();
                boolean night = isBrowserNightMode(vCtx);
                int strokePx = Math.max(1, Math.round(vCtx.getResources().getDisplayMetrics().density * 0.75f));
                int strokeColor = night ? 0x26FFFFFF : 0x1A000000;
                ((GradientDrawable) mutated).setStroke(strokePx, strokeColor);
            }
        } catch (Throwable t) {
            Log.w(TAG, "applyUrlBarGlassStyle failed", t);
        }
    }


    public static boolean isHideSamsungAdBlockersEnabled() {
        try {
            Context ctx = SBrowserXPrefs.getAppContext();
            return ctx != null && SBrowserXPrefs.isHideSamsungAdBlockersEnabled(ctx);
        } catch (Throwable t) {
            return false;
        }
    }

    // --- Native Auto-Close Unused Tabs (adds "After 1 day" at index 1) ---

    public static List<String> getAutoCloseKeys() {
        return Arrays.asList(
                "close_never",
                "close_after_1day",
                "close_after_7days",
                "close_after_30days",
                "close_automatically"
        );
    }

    public static List<String> insertAutoClose1DayTitle(List<String> stockTitles) {
        List<String> out = new ArrayList<>();
        if (stockTitles != null && !stockTitles.isEmpty()) {
            out.add(stockTitles.get(0)); // Never
            out.add(SBrowserXStrings.get(SBrowserXStrings.AUTOCLOSE_1D_OPTION)); // After 1 day
            for (int i = 1; i < stockTitles.size(); i++) {
                out.add(stockTitles.get(i));
            }
        } else {
            out.add("Never");
            out.add(SBrowserXStrings.get(SBrowserXStrings.AUTOCLOSE_1D_OPTION));
            out.add("After 7 days");
            out.add("After 30 days");
            out.add("With smart tab management");
        }
        return out;
    }

    public static int getAutoCloseTabStatus(long lastUsedTime, int settingValue) {
        if (settingValue == 0) return 1; // Never -> keep
        if (settingValue == 4) return 2; // Smart tab management
        long days = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis() - lastUsedTime);
        if (settingValue == 1) return days < 1L ? 1 : 0; // 1 day
        if (settingValue == 2) return days < 7L ? 1 : 0; // 7 days
        if (settingValue == 3) return days < 30L ? 1 : 0; // 30 days
        return 1;
    }

    // --- External Download Manager ---


    /**
     * Forwards context-menu downloads ("Save image", "Save video", "Save link")
     * to the configured external download manager. Skips data:/blob: URLs so
     * stock browser handles inline/in-memory blobs safely.
     */
    private static boolean isImageExtension(String s) {
        if (s == null) return false;
        String lower = s.toLowerCase(java.util.Locale.US);
        int q = lower.indexOf('?');
        if (q >= 0) lower = lower.substring(0, q);
        int h = lower.indexOf('#');
        if (h >= 0) lower = lower.substring(0, h);
        return lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".png")
                || lower.endsWith(".webp") || lower.endsWith(".gif") || lower.endsWith(".avif")
                || lower.endsWith(".bmp") || lower.endsWith(".svg") || lower.endsWith(".heic")
                || lower.endsWith(".heif") || lower.endsWith(".ico");
    }

    private static boolean isVideoOrAudioExtension(String s) {
        if (s == null) return false;
        String lower = s.toLowerCase(java.util.Locale.US);
        int q = lower.indexOf('?');
        if (q >= 0) lower = lower.substring(0, q);
        return lower.endsWith(".mp4") || lower.endsWith(".webm") || lower.endsWith(".mkv")
                || lower.endsWith(".mov") || lower.endsWith(".avi") || lower.endsWith(".m3u8")
                || lower.endsWith(".mp3") || lower.endsWith(".m4a") || lower.endsWith(".ogg")
                || lower.endsWith(".flac") || lower.endsWith(".wav") || lower.endsWith(".aac");
    }

    private static boolean isLikelyImageDownload(String url, String mime, String filename, boolean isContextMedia) {
        if (mime != null && mime.toLowerCase(java.util.Locale.US).startsWith("image/")) return true;
        if (isImageExtension(filename) || isImageExtension(url)) return true;
        // Context-menu downloadImage passes isMedia=true; if it's not explicitly video/audio, treat as image
        return isContextMedia && !isVideoOrAudioExtension(url) && !isVideoOrAudioExtension(filename);
    }

    public static boolean tryHandOffDirectUrlDownload(String url, boolean isMedia) {
        if (url == null || !(url.startsWith("http://") || url.startsWith("https://"))) {
            return false;
        }
        try {
            Context ctx = SBrowserXPrefs.getAppContext();
            if (ctx == null || !SBrowserXPrefs.isExternalDownloaderEnabled(ctx)) return false;
            if (!SBrowserXPrefs.shouldHandOffToExternalDownloader(ctx, -1L, isLikelyImageDownload(url, null, null, isMedia))) {
                return false;
            }

            Activity host = sMainActivityRef.get();
            Context launchCtx = (host != null && !host.isFinishing() && !host.isDestroyed()) ? host : ctx;

            String filename = null;
            try {
                String seg = Uri.parse(url).getLastPathSegment();
                if (seg != null && !seg.isEmpty() && seg.length() < 128) filename = seg;
            } catch (Throwable ignored) {}

            Intent viewIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            if (filename != null) {
                viewIntent.putExtra(Intent.EXTRA_TITLE, filename);
            }
            viewIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

            String targetPkg = SBrowserXPrefs.getExternalDownloaderPackage(ctx);
            if (targetPkg != null && !targetPkg.isEmpty()) {
                viewIntent.setPackage(targetPkg);
                try {
                    launchCtx.startActivity(viewIntent);
                    return true;
                } catch (Throwable viewErr) {
                    Intent sendIntent = new Intent(Intent.ACTION_SEND);
                    sendIntent.setType("text/plain");
                    sendIntent.putExtra(Intent.EXTRA_TEXT, url);
                    if (filename != null) {
                        sendIntent.putExtra(Intent.EXTRA_TITLE, filename);
                    }
                    sendIntent.setPackage(targetPkg);
                    sendIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    launchCtx.startActivity(sendIntent);
                    return true;
                }
            }

            Intent chooser = Intent.createChooser(viewIntent, SBrowserXStrings.get(SBrowserXStrings.EXT_DL_CHOOSER));
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            launchCtx.startActivity(chooser);
            return true;
        } catch (Throwable t) {
            Log.e(TAG, "tryHandOffDirectUrlDownload failed, falling back to stock", t);
            return false;
        }
    }

    public static boolean isForceAdaptiveDarkEnabled() {
        try {
            Context ctx = SBrowserXPrefs.getAppContext();
            return ctx != null && SBrowserXPrefs.isForceAdaptiveDarkEnabled(ctx);
        } catch (Throwable t) {
            return false;
        }
    }

    public static boolean isDarkBrightImagesEnabled() {
        return true;
    }

    public static boolean adjustNightDimEnabled(boolean stockEnabled) {
        if (isDarkBrightImagesEnabled()) {
            return false; // Completely disable Samsung's NightDim grey veil over images
        }
        return stockEnabled;
    }

    public static int adjustNightDimGain(int stockGain) {
        if (isDarkBrightImagesEnabled()) {
            return 0;
        }
        return stockGain;
    }

    public static int adjustVaxContrastFactor(int stockFactor) {
        if (isDarkBrightImagesEnabled()) {
            return 100; // Full 100% vibrancy instead of Samsung's washed-out 50%
        }
        return stockFactor;
    }

    public static int adjustForceDarkBehavior(int stockBehavior) {
        // Behavior 2 keeps Samsung's VAX hue-shifting shader off and lets native prefers-color-scheme: dark
        // work alongside our live libterrace.so Blink Force Dark wiring.
        return 2;
    }

    public static void applyDarkBrightImagesNow(boolean enabled) {
        try {
            Class<?> bridge = Class.forName("com.sec.terrace.browser.prefs.TerracePrefServiceBridge");
            if (enabled) {
                bridge.getMethod("setUseNightDim", boolean.class, int.class).invoke(null, false, 0);
                bridge.getMethod("setVAXContrastFactor", int.class).invoke(null, 100);
            } else {
                bridge.getMethod("setVAXContrastFactor", int.class).invoke(null, 50);
            }
        } catch (Throwable t) {
            Log.w(TAG, "applyDarkBrightImagesNow skipped", t);
        }
    }

    public static void applyForceAdaptiveDarkNow(boolean enabled) {
        try {
            Class<?> bridge = Class.forName("com.sec.terrace.browser.prefs.TerracePrefServiceBridge");
            Class<?> dmu = Class.forName("com.sec.android.app.sbrowser.common.device.DarkModeUtils");
            Object inst = dmu.getMethod("getInstance").invoke(null);
            if (enabled) {
                bridge.getMethod("setForceDarkBehavior", int.class).invoke(null, 1);
                bridge.getMethod("setNightMode", boolean.class).invoke(null, true);
            } else {
                boolean useSiteOnly = Boolean.TRUE.equals(dmu.getMethod("isUseWebsiteDarkThemeEnabled").invoke(inst));
                bridge.getMethod("setForceDarkBehavior", int.class).invoke(null, useSiteOnly ? 2 : 1);
                boolean stockDark = Boolean.TRUE.equals(dmu.getMethod("isContentDarkModeEnabled").invoke(inst));
                bridge.getMethod("setNightMode", boolean.class).invoke(null, stockDark);
            }
        } catch (Throwable t) {
            Log.w(TAG, "applyForceAdaptiveDarkNow skipped", t);
        }
    }

    private static boolean launchSendDownloadIntent(Context ctx, String targetPkg, String url, String filename) {
        try {
            Intent sendIntent = new Intent(Intent.ACTION_SEND);
            sendIntent.setType("text/plain");
            sendIntent.putExtra(Intent.EXTRA_TEXT, url);
            if (filename != null && !filename.isEmpty()) {
                sendIntent.putExtra(Intent.EXTRA_TITLE, filename);
                sendIntent.putExtra(Intent.EXTRA_SUBJECT, filename);
            }
            sendIntent.setPackage(targetPkg);
            sendIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(sendIntent);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean launchViewDownloadIntent(Context ctx, String targetPkg, String url, String mime, String filename) {
        try {
            Intent viewIntent = new Intent(Intent.ACTION_VIEW);
            if (mime != null && !mime.isEmpty() && !mime.equals("application/octet-stream")) {
                viewIntent.setDataAndType(Uri.parse(url), mime);
            } else {
                viewIntent.setData(Uri.parse(url));
            }
            if (filename != null && !filename.isEmpty()) {
                viewIntent.putExtra(Intent.EXTRA_TITLE, filename);
            }
            viewIntent.setPackage(targetPkg);
            viewIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(viewIntent);
            return true;
        } catch (Throwable ignored) {
            // Retry plain ACTION_VIEW without MIME (some managers like ABDM/1DM reject specific MIME types)
            try {
                Intent plainView = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                if (filename != null && !filename.isEmpty()) {
                    plainView.putExtra(Intent.EXTRA_TITLE, filename);
                }
                plainView.setPackage(targetPkg);
                plainView.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                ctx.startActivity(plainView);
                return true;
            } catch (Throwable ignored2) {
                return false;
            }
        }
    }

    public static boolean tryHandOffDownload(Object downloadHandler, Activity activity) {
        if (downloadHandler == null || activity == null) return false;
        try {
            Context ctx = SBrowserXPrefs.getAppContext();
            if (ctx == null || !SBrowserXPrefs.isExternalDownloaderEnabled(ctx)) return false;

            Field f = downloadHandler.getClass().getDeclaredField("mPreDownloadInfo");
            f.setAccessible(true);
            Object info = f.get(downloadHandler);
            if (info == null) return false;

            String url = (String) info.getClass().getMethod("getUrl").invoke(info);
            if (url == null || !(url.startsWith("http://") || url.startsWith("https://"))) {
                return false;
            }
            if (url.contains("webapk-cdn.internet.apps.samsung.com") || url.contains("webapk-api.internet.apps.samsung.com")) {
                return false;
            }
            String mime = (String) info.getClass().getMethod("getMimetype").invoke(info);
            String filename = (String) info.getClass().getMethod("getFilename").invoke(info);
            long fileSizeBytes = -1L;
            try {
                Object sz = info.getClass().getMethod("getFilesize").invoke(info);
                if (sz instanceof Number) fileSizeBytes = ((Number) sz).longValue();
            } catch (Throwable ignored) {}
            if (!SBrowserXPrefs.shouldHandOffToExternalDownloader(ctx, fileSizeBytes, isLikelyImageDownload(url, mime, filename, false))) {
                return false;
            }

            String targetPkg = SBrowserXPrefs.getExternalDownloaderPackage(ctx);
            if (targetPkg != null && !targetPkg.isEmpty()) {
                String lowPkg = targetPkg.toLowerCase(java.util.Locale.US);
                boolean preferSend = lowPkg.contains("abdownloadmanager") || lowPkg.contains("abdm") || lowPkg.contains("seal");
                if (preferSend && launchSendDownloadIntent(activity, targetPkg, url, filename)) {
                    return true;
                }
                if (launchViewDownloadIntent(activity, targetPkg, url, mime, filename)) {
                    return true;
                }
                if (!preferSend && launchSendDownloadIntent(activity, targetPkg, url, filename)) {
                    return true;
                }
                return false;
            }

            Intent viewIntent = new Intent(Intent.ACTION_VIEW);
            if (mime != null && !mime.isEmpty() && !mime.equals("application/octet-stream")) {
                viewIntent.setDataAndType(Uri.parse(url), mime);
            } else {
                viewIntent.setData(Uri.parse(url));
            }
            if (filename != null && !filename.isEmpty()) {
                viewIntent.putExtra(Intent.EXTRA_TITLE, filename);
            }
            viewIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

            Intent chooser = Intent.createChooser(viewIntent, SBrowserXStrings.get(SBrowserXStrings.EXT_DL_CHOOSER));
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            activity.startActivity(chooser);
            return true;
        } catch (Throwable t) {
            Log.e(TAG, "tryHandOffDownload failed, falling back to stock downloader", t);
            return false;
        }
    }

    // --- Google Translate Hooks ---

    public static int getBottomBarIconColorOverride(Context ctx) {
        try {
            if (ctx == null) return 0;
            return getMaterialYouAccentColor(ctx);
        } catch (Throwable ignored) {}
        return 0;
    }

    public static int getExtensionToolbarIconColorOverride(Context ctx, boolean isBottombar, boolean isMoreMenu) {
        try {
            if (ctx == null) return 0;
            if (isBottombar || isMoreMenu) {
                int my = getMaterialYouAccentColor(ctx);
                if (my != 0) return my;
            }
            if (isBrowserNightMode(ctx)) {
                return 0xFFE9E9EC;
            }
        } catch (Throwable ignored) {}
        return 0;
    }

    public static boolean isGoogleTranslateEnabled() {
        try {
            Context ctx = SBrowserXPrefs.getAppContext();
            return ctx == null || SBrowserXPrefs.isGoogleTranslateEnabled(ctx);
        } catch (Throwable t) {
            return true;
        }
    }

    public static void setActiveTransService(Object sixTransService) {
        sActiveTransService = sixTransService;
    }

    public static boolean tryTransGetSupport(Object service, long cb) {
        return SBrowserXGoogleTranslator.handleGetSupport(service, cb);
    }

    public static boolean tryTransGetMode(Object service, long cb) {
        return SBrowserXGoogleTranslator.handleGetMode(service, cb);
    }

    public static boolean tryTransCreate(Object service, long cb) {
        return SBrowserXGoogleTranslator.handleCreateTrans(service, cb);
    }

    public static boolean tryTransGetLangList(Object service, String direction, long cb) {
        return SBrowserXGoogleTranslator.handleGetLangList(service, direction, cb);
    }

    public static boolean tryTransDetectLang(Object service, String text, long cb) {
        return SBrowserXGoogleTranslator.handleDetectionLang(service, text, cb);
    }

    public static boolean tryGoogleTranslate(
            String sourceLang,
            String targetLang,
            String[] textList,
            long nativeCallback
    ) {
        return SBrowserXGoogleTranslator.handleTranslate(
                sActiveTransService, sourceLang, targetLang, textList, nativeCallback);
    }

    public static boolean tryOpenTranslateSettings(Object service) {
        if (!isGoogleTranslateEnabled()) return false;
        try {
            Context ctx = SBrowserXPrefs.getAppContext();
            Activity main = sMainActivityRef.get();
            Context launchCtx = main != null ? main : ctx;
            if (launchCtx == null) return false;
            Intent intent = new Intent(launchCtx, SBrowserXTranslateSettingsActivity.class);
            if (!(launchCtx instanceof Activity)) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            launchCtx.startActivity(intent);
            return true;
        } catch (Throwable t) {
            Log.e(TAG, "tryOpenTranslateSettings failed", t);
            return false;
        }
    }

    public static void localizeCustomPreferences(Object fragment) {
        if (fragment == null) return;
        try {
            Context ctx = SBrowserXPrefs.getAppContext();
            if (ctx == null) return;
            Method findPref = fragment.getClass().getMethod("findPreference", CharSequence.class);

            Object extDl = findPref.invoke(fragment, "sbrowserx_external_downloader");
            if (extDl != null) {
                extDl.getClass().getMethod("setTitle", CharSequence.class)
                        .invoke(extDl, SBrowserXStrings.get(SBrowserXStrings.EXT_DL_TITLE));
                setAccentSummary(extDl, ctx, getExternalDownloaderSummary(ctx));
            }

            Object webrtc = findPref.invoke(fragment, "sbrowserx_privacy_webrtc");
            if (webrtc != null) {
                webrtc.getClass().getMethod("setTitle", CharSequence.class)
                        .invoke(webrtc, SBrowserXStrings.get(SBrowserXStrings.WEBRTC_TITLE));
                setAccentSummary(webrtc, ctx, SBrowserXStrings.webrtcLabel(SBrowserXPrefs.getWebRtcPolicy(ctx)));
            }

            Object extPref = findPref.invoke(fragment, "sbrowserx_settings_extensions");
            if (extPref != null) {
                String lang = SBrowserXStrings.getAppLang();
                String extSum = loc20(lang,
                        "Manage extensions & Chrome Web Store",
                        "Управление расширениями и Chrome Web Store",
                        "Керування розширеннями та Chrome Web Store",
                        "Erweiterungen & Chrome Web Store verwalten",
                        "Gérer les extensions et Chrome Web Store",
                        "Gestionar extensiones y Chrome Web Store",
                        "Gestisci estensioni e Chrome Web Store",
                        "Gerenciar extensões e Chrome Web Store",
                        "Zarządzaj rozszerzeniami i Chrome Web Store",
                        "Uzantıları ve Chrome Web Store'u yönet",
                        "Extensies en Chrome Web Store beheren",
                        "إدارة الإضافات ومتجر Chrome الإلكتروني",
                        "एक्सटेंशन और Chrome Web Store प्रबंधित करें",
                        "拡張機能とChromeウェブストアを管理",
                        "확장 프로그램 및 Chrome 웹 스토어 관리",
                        "管理扩展程序和 Chrome 应用商店",
                        "Quản lý tiện ích và Chrome Web Store",
                        "Dhibiti viendelezi na Chrome Web Store",
                        "Kelola ekstensi & Chrome Web Store",
                        "مدیریت افزونه‌ها و فروشگاه Chrome");
                setAccentSummary(extPref, ctx, extSum);
            }

            Object bmPref = findPref.invoke(fragment, "sbrowserx_settings_bookmarks");
            if (bmPref != null) {
                String lang = SBrowserXStrings.getAppLang();
                String bmTitle = loc20(lang,
                        "Bookmarks", "Закладки", "Закладки", "Lesezeichen", "Favoris",
                        "Marcadores", "Segnalibri", "Favoritos", "Zakładki", "Yer imleri",
                        "Bladwijzers", "الإشارات المرجعية", "बुकमार्क", "ブックマーク", "북마크",
                        "书签", "Dấu trang", "Alamisho", "Markah", "نشانک‌ها");
                String bmSum = loc20(lang,
                        "Quick access", "Быстрый переход", "Швидкий перехід",
                        "Schnellzugriff", "Accès rapide", "Acceso rápido",
                        "Accesso rapido", "Acesso rápido", "Szybki dostęp",
                        "Hızlı erişim", "Snelle toegang", "وصول سريع",
                        "त्वरित पहुँच", "クイックアクセス", "빠른 액세스",
                        "快速访问", "Truy cập nhanh", "Ufikiaji wa haraka",
                        "Akses cepat", "دسترسی سریع");
                bmPref.getClass().getMethod("setTitle", CharSequence.class).invoke(bmPref, bmTitle);
                setAccentSummary(bmPref, ctx, bmSum);
            }

            Object hub = findPref.invoke(fragment, "sbrowserx_settings_hub");
            if (hub != null) {
                String lang = SBrowserXStrings.getAppLang();
                String summary = loc20(lang,
                        "Logs • New badges • Restart",
                        "Логи • Подсветка новинок • Перезапуск",
                        "Логи • Підсвічування новинок • Перезапуск",
                        "Protokolle • Neu-Markierungen • Neustart",
                        "Journaux • Badges Nouveauté • Redémarrer",
                        "Registros • Insignias nuevas • Reiniciar",
                        "Log • Badge novità • Riavvia",
                        "Registros • Selos novos • Reiniciar",
                        "Logi • Nowości • Restart",
                        "Günlükler • Yeni rozetler • Yeniden başlat",
                        "Logboeken • Nieuw-badges • Herstarten",
                        "السجلات • شارات الجديد • إعادة التشغيل",
                        "लॉग • नए बैज • पुनः प्रारंभ करें",
                        "ログ • 新着バッジ • 再起動",
                        "로그 • 새 항목 표시 • 다시 시작",
                        "日志 • 新功能角标 • 重启",
                        "Nhật ký • Nhãn mới • Khởi động lại",
                        "Kumbukumbu • Beji mpya • Anza upya",
                        "Log • Lencana baru • Mulai ulang",
                        "گزارش‌ها • نشان‌های جدید • راه‌اندازی مجدد");
                hub.getClass().getMethod("setTitle", CharSequence.class)
                        .invoke(hub, titleWithTealDot("SBrowserX", SBrowserXPrefs.isAnyHubFeatureNew(ctx)));
                setAccentSummary(hub, ctx, summary);
            }

            Object extTopPref = findPref.invoke(fragment, "sbrowserx_settings_extensions");
            if (extTopPref != null) {
                boolean extNew = SBrowserXPrefs.isFeatureNew(ctx, SBrowserXPrefs.FEATURE_EXT_PACK)
                        || SBrowserXPrefs.isFeatureNew(ctx, SBrowserXPrefs.FEATURE_EXT_INSTALLER);
                applyTealDotToExistingTitle(extTopPref, extNew);
                String langExt = SBrowserXStrings.getAppLang();
                String extSummary = loc20(langExt,
                        "Extension pack • Install from file • Chrome Web Store",
                        "Набор расширений • Установка из файла • Chrome Web Store",
                        "Набір розширень • Встановлення з файлу • Chrome Web Store",
                        "Erweiterungspaket • Aus Datei installieren • Chrome Web Store",
                        "Pack d'extensions • Installer depuis un fichier • Chrome Web Store",
                        "Paquete de extensiones • Instalar desde archivo • Chrome Web Store",
                        "Pacchetto estensioni • Installa da file • Chrome Web Store",
                        "Pacote de extensões • Instalar de arquivo • Chrome Web Store",
                        "Pakiet rozszerzeń • Instaluj z pliku • Chrome Web Store",
                        "Uzantı paketi • Dosyadan yükle • Chrome Web Store",
                        "Extensiepakket • Installeren uit bestand • Chrome Web Store",
                        "حزمة الإضافات • تثبيت من ملف • متجر Chrome الإلكتروني",
                        "एक्सटेंशन पैक • फ़ाइल से इंस्टॉल करें • Chrome Web Store",
                        "拡張機能パック • ファイルからインストール • Chromeウェブストア",
                        "확장 프로그램 팩 • 파일에서 설치 • Chrome 웹 스토어",
                        "扩展包 • 从文件安装 • Chrome 应用商店",
                        "Gói tiện ích • Cài đặt từ tệp • Chrome Web Store",
                        "Kifurushi cha viendelezi • Sakinisha kutoka faili • Chrome Web Store",
                        "Paket ekstensi • Pasang dari file • Chrome Web Store",
                        "بسته افزونه‌ها • نصب از فایل • فروشگاه Chrome");
                setAccentSummary(extTopPref, ctx, extSummary);
            }

            // Teal "New" dots clear only when the user actually toggles the setting or after highlight_days expires.

            // Mirror teal dots onto main Settings stock rows containing unviewed SBrowserX features
            applyTealDotToKey(findPref, fragment, "pref_auto_close_unused_tabs",
                    SBrowserXPrefs.isFeatureNew(ctx, SBrowserXPrefs.FEATURE_AUTO_CLOSE_1DAY));
            applyTealDotToKey(findPref, fragment, "layout_and_menu",
                    (SBrowserXPrefs.isFeatureNew(ctx, SBrowserXPrefs.FEATURE_BOTTOM_BLUR)
                            || SBrowserXPrefs.isFeatureNew(ctx, SBrowserXPrefs.FEATURE_MORE_MENU_BLUR)
                            || SBrowserXPrefs.isFeatureNew(ctx, SBrowserXPrefs.FEATURE_EXT_POPUP_BLUR)
                            || SBrowserXPrefs.isFeatureNew(ctx, SBrowserXPrefs.FEATURE_TABS_LONG_PRESS)
                            || SBrowserXPrefs.isFeatureNew(ctx, SBrowserXPrefs.FEATURE_MATERIAL_YOU)
                            || SBrowserXPrefs.isFeatureNew(ctx, SBrowserXPrefs.FEATURE_BLUR_SLIDERS_163)
                            || SBrowserXPrefs.isFeatureNew(ctx, SBrowserXPrefs.FEATURE_AMOLED_164)));
            applyTealDotToKey(findPref, fragment, "privacy",
                    SBrowserXPrefs.isFeatureNew(ctx, SBrowserXPrefs.FEATURE_WEBRTC)
                            || SBrowserXPrefs.isFeatureNew(ctx, SBrowserXPrefs.FEATURE_FINGERPRINT));
            applyTealDotToKey(findPref, fragment, "sites_and_contents",
                    SBrowserXPrefs.isFeatureNew(ctx, SBrowserXPrefs.FEATURE_EXT_DOWNLOADER)
                            || SBrowserXPrefs.isFeatureNew(ctx, SBrowserXPrefs.FEATURE_EXT_DOWNLOADER_163));
            applyTealDotToKey(findPref, fragment, "useful_features",
                    SBrowserXPrefs.isFeatureNew(ctx, SBrowserXPrefs.FEATURE_TRANSLATE_164));
            applyTealDotToKey(findPref, fragment, "sbrowserx_settings_bookmarks",
                    SBrowserXPrefs.isFeatureNew(ctx, SBrowserXPrefs.FEATURE_BOOKMARKS_V163));
            applyTealDotToKey(findPref, fragment, "sbrowserx_material_you_accent",
                    SBrowserXPrefs.isFeatureNew(ctx, SBrowserXPrefs.FEATURE_MATERIAL_YOU));
            applyTealDotToKey(findPref, fragment, "sbrowserx_custom_se",
                    SBrowserXPrefs.isFeatureNew(ctx, SBrowserXPrefs.FEATURE_SEARCH_ENGINE_CHC));
            applyTealDotToKey(findPref, fragment, "default_search_engine",
                    SBrowserXPrefs.isFeatureNew(ctx, SBrowserXPrefs.FEATURE_SEARCH_ENGINE_CHC));
            try {
                boolean spNew = SBrowserXPrefs.isFeatureNew(ctx, SBrowserXPrefs.FEATURE_ONLINE_WP_GALLERY)
                        || SBrowserXPrefs.isFeatureNew(ctx, SBrowserXPrefs.FEATURE_ONLINE_WP_SOURCE_165)
                        || SBrowserXPrefs.isFeatureNew(ctx, SBrowserXPrefs.FEATURE_ONLINE_WP_INTERVAL_165)
                        || SBrowserXPrefs.isFeatureNew(ctx, SBrowserXPrefs.FEATURE_ONLINE_WP_GALLERY_165)
                        || SBrowserXPrefs.isFeatureNew(ctx, SBrowserXPrefs.FEATURE_START_PAGE_ICONS_163)
                        || SBrowserXPrefs.isFeatureNew(ctx, SBrowserXPrefs.FEATURE_TILE_FILL_STYLE_164);
                Object mainScreen = fragment.getClass().getMethod("getPreferenceScreen").invoke(fragment);
                Object hpPref = findHomepagePreferenceRecursive(mainScreen);
                if (hpPref != null) {
                    applyTealDotToExistingTitle(hpPref, spNew);
                }
            } catch (Throwable ignored) {}

            // Bottom "About SBrowserX" items with One UI accent summaries & direct URL click handlers
            Object aboutVer = findPref.invoke(fragment, "sbrowserx_about_version");
            if (aboutVer != null) {
                aboutVer.getClass().getMethod("setTitle", CharSequence.class).invoke(aboutVer, "SBrowserX");
                setAccentSummary(aboutVer, ctx, "v" + SBrowserXChangelogDialog.CURRENT_VERSION + " • GitHub");
                bindUrlClick(aboutVer, ctx, "https://github.com/vortexnode/SBrowserX");
            }
            Object aboutMorphe = findPref.invoke(fragment, "sbrowserx_about_morphe");
            if (aboutMorphe != null) {
                String lang = SBrowserXStrings.getAppLang();
                String mTitle = loc20(lang,
                        "Morphe patch source",
                        "Источник патчей для Morphe",
                        "Джерело патчів для Morphe",
                        "Morphe-Patch-Quelle",
                        "Source de correctifs Morphe",
                        "Fuente de parches de Morphe",
                        "Sorgente patch Morphe",
                        "Fonte de patches Morphe",
                        "Źródło łatek Morphe",
                        "Morphe yama kaynağı",
                        "Morphe-patchbron",
                        "مصدر تصحيحات Morphe",
                        "Morphe पैच स्रोत",
                        "Morpheパッチソース",
                        "Morphe 패치 소스",
                        "Morphe 补丁源",
                        "Nguồn bản vá Morphe",
                        "Chanzo cha viraka vya Morphe",
                        "Sumber patch Morphe",
                        "منبع پچ‌های Morphe");
                String mSum = loc20(lang,
                        "Official repository",
                        "Официальный репозиторий",
                        "Офіційний репозиторій",
                        "Offizielles Repository",
                        "Dépôt officiel",
                        "Repositorio oficial",
                        "Repository ufficiale",
                        "Repositório oficial",
                        "Oficjalne repozytorium",
                        "Resmi depo",
                        "Officiële repository",
                        "المستودع الرسمي",
                        "आधिकारिक रिपॉज़िटरी",
                        "公式リポジトリ",
                        "공식 저장소",
                        "官方仓库",
                        "Kho lưu trữ chính thức",
                        "Hazina rasmi",
                        "Repositori resmi",
                        "مخزن رسمی");
                aboutMorphe.getClass().getMethod("setTitle", CharSequence.class).invoke(aboutMorphe, mTitle);
                setAccentSummary(aboutMorphe, ctx, mSum);
                bindUrlClick(aboutMorphe, ctx, "https://morphe.software/add-source?github=vortexnode/SBrowserX");
            }
            Object aboutSupport = findPref.invoke(fragment, "sbrowserx_about_support");
            if (aboutSupport != null) {
                boolean showDot = SBrowserXPrefs.isSupportBadgeVisible(ctx);
                CharSequence sTitle = titleWithColorDot(SBrowserXStrings.getSupportTitle(), showDot, 0xFF00BFA5);
                aboutSupport.getClass().getMethod("setTitle", CharSequence.class).invoke(aboutSupport, sTitle);
                setAccentSummary(aboutSupport, ctx, SBrowserXStrings.getSupportSubtitle() + " \u2615 \u2764\uFE0F");
                bindSupportDialogClick(aboutSupport, fragment, ctx);
            }
            Object aboutScreenPref = findPref.invoke(fragment, "sbrowserx_about_screen");
            if (aboutScreenPref != null) {
                String langAb = SBrowserXStrings.getAppLang();
                String abTitle = loc20(langAb,
                        "About SBrowserX", "О SBrowserX", "Про SBrowserX",
                        "Über SBrowserX", "À propos de SBrowserX", "Acerca de SBrowserX",
                        "Info su SBrowserX", "Sobre o SBrowserX", "O SBrowserX",
                        "SBrowserX hakkında", "Over SBrowserX", "حول SBrowserX",
                        "SBrowserX के बारे में", "SBrowserXについて", "SBrowserX 정보",
                        "关于 SBrowserX", "Giới thiệu về SBrowserX", "Kuhusu SBrowserX",
                        "Tentang SBrowserX", "درباره SBrowserX");
                String abSum = loc20(langAb,
                        "Version • Updates • GitHub • Telegram • Morphe",
                        "Версия • Обновления • GitHub • Telegram • Morphe",
                        "Версія • Оновлення • GitHub • Telegram • Morphe",
                        "Version • Updates • GitHub • Telegram • Morphe",
                        "Version • Mises à jour • GitHub • Telegram • Morphe",
                        "Versión • Actualizaciones • GitHub • Telegram • Morphe",
                        "Versione • Aggiornamenti • GitHub • Telegram • Morphe",
                        "Versão • Atualizações • GitHub • Telegram • Morphe",
                        "Wersja • Aktualizacje • GitHub • Telegram • Morphe",
                        "Sürüm • Güncellemeler • GitHub • Telegram • Morphe",
                        "Versie • Updates • GitHub • Telegram • Morphe",
                        "الإصدار • التحديثات • GitHub • Telegram • Morphe",
                        "संस्करण • अपडेट • GitHub • Telegram • Morphe",
                        "バージョン • 更新 • GitHub • Telegram • Morphe",
                        "버전 • 업데이트 • GitHub • Telegram • Morphe",
                        "版本 • 更新 • GitHub • Telegram • Morphe",
                        "Phiên bản • Cập nhật • GitHub • Telegram • Morphe",
                        "Toleo • Masasisho • GitHub • Telegram • Morphe",
                        "Versi • Pembaruan • GitHub • Telegram • Morphe",
                        "نسخه • به‌روزرسانی‌ها • GitHub • Telegram • Morphe");
                aboutScreenPref.getClass().getMethod("setTitle", CharSequence.class).invoke(aboutScreenPref, abTitle);
                applyTealDotToExistingTitle(aboutScreenPref,
                        SBrowserXPrefs.isFeatureNew(ctx, SBrowserXPrefs.FEATURE_ABOUT_SCREEN)
                                || SBrowserXPrefs.isFeatureNew(ctx, SBrowserXPrefs.FEATURE_UPDATE_DIALOG_163));
                setAccentSummary(aboutScreenPref, ctx, abSum);
            }
            Object whatsNewPref = findPref.invoke(fragment, "sbrowserx_about_whats_new");
            if (whatsNewPref != null) {
                String langWn = SBrowserXStrings.getAppLang();
                String wnVer = SBrowserXChangelogDialog.CURRENT_VERSION;
                String wnTitle = loc20(langWn,
                        "What's new in v" + wnVer,
                        "Что нового в v" + wnVer,
                        "Що нового у v" + wnVer,
                        "Neu in v" + wnVer,
                        "Nouveautés de la v" + wnVer,
                        "Novedades en v" + wnVer,
                        "Novità nella v" + wnVer,
                        "Novidades na v" + wnVer,
                        "Co nowego w v" + wnVer,
                        "v" + wnVer + " yenilikleri",
                        "Nieuw in v" + wnVer,
                        "ما الجديد في v" + wnVer,
                        "v" + wnVer + " में नया क्या है",
                        "v" + wnVer + " の新機能",
                        "v" + wnVer + "의 새로운 기능",
                        "v" + wnVer + " 新功能",
                        "Có gì mới trong v" + wnVer,
                        "Kipi kipya kwenye v" + wnVer,
                        "Apa yang baru di v" + wnVer,
                        "چه چیز جدید در v" + wnVer);
                String wnSum = loc20(langWn,
                        "New features • Improvements • Fixes",
                        "Новые функции • Улучшения • Исправления",
                        "Нові функції • Покращення • Виправлення",
                        "Neue Funktionen • Verbesserungen • Fehlerbehebungen",
                        "Nouvelles fonctions • Améliorations • Correctifs",
                        "Nuevas funciones • Mejoras • Correcciones",
                        "Nuove funzioni • Miglioramenti • Correzioni",
                        "Novos recursos • Melhorias • Correções",
                        "Nowe funkcje • Ulepszenia • Poprawki",
                        "Yeni özellikler • İyileştirmeler • Düzeltmeler",
                        "Nieuwe functies • Verbeteringen • Oplossingen",
                        "ميزات جديدة • تحسينات • إصلاحات",
                        "नई सुविधाएँ • सुधार • फ़िक्स",
                        "新機能 • 改善 • 修正",
                        "새 기능 • 개선 사항 • 수정 사항",
                        "新功能 • 改进 • 修复",
                        "Tính năng mới • Cải tiến • Bản vá",
                        "Vipengele vipya • Maboresho • Marekebisho",
                        "Fitur baru • Peningkatan • Perbaikan",
                        "قابلیت‌های جدید • بهبودها • رفع اشکال");
                whatsNewPref.getClass().getMethod("setTitle", CharSequence.class).invoke(whatsNewPref, wnTitle);
                applyTealDotToExistingTitle(whatsNewPref,
                        SBrowserXPrefs.isFeatureNew(ctx, SBrowserXPrefs.FEATURE_WHATS_NEW_MENU));
                setAccentSummary(whatsNewPref, ctx, wnSum);
                bindChangelogClick(whatsNewPref, fragment, false);
            }
            Object verHistPref = findPref.invoke(fragment, "sbrowserx_about_version_history");
            if (verHistPref != null) {
                String langVh = SBrowserXStrings.getAppLang();
                String vhTitle = loc20(langVh,
                        "Version history", "История версий", "Історія версій",
                        "Versionsverlauf", "Historique des versions", "Historial de versiones",
                        "Cronologia versioni", "Histórico de versões", "Historia wersji",
                        "Sürüm geçmişi", "Versiegeschiedenis", "سجل الإصدارات",
                        "संस्करण इतिहास", "バージョン履歴", "버전 기록",
                        "版本历史", "Lịch sử phiên bản", "Historia ya matoleo",
                        "Riwayat versi", "تاریخچه نسخه‌ها");
                String vhSum = loc20(langVh,
                        "Log of previous updates", "Журнал прошлых обновлений", "Журнал попередніх оновлень",
                        "Protokoll früherer Updates", "Journal des mises à jour précédentes",
                        "Registro de actualizaciones anteriores", "Registro degli aggiornamenti precedenti",
                        "Registro de atualizações anteriores", "Dziennik poprzednich aktualizacji",
                        "Önceki güncellemelerin günlüğü", "Logboek van eerdere updates",
                        "سجل التحديثات السابقة", "पिछले अपडेट का लॉग",
                        "以前の更新履歴", "이전 업데이트 기록", "历史更新日志",
                        "Nhật ký các bản cập nhật trước", "Kumbukumbu ya masasisho ya awali",
                        "Catatan pembaruan sebelumnya", "گزارش به‌روزرسانی‌های قبلی");
                verHistPref.getClass().getMethod("setTitle", CharSequence.class).invoke(verHistPref, vhTitle);
                applyTealDotToExistingTitle(verHistPref,
                        SBrowserXPrefs.isFeatureNew(ctx, SBrowserXPrefs.FEATURE_WHATS_NEW_MENU));
                setAccentSummary(verHistPref, ctx, vhSum);
                bindChangelogClick(verHistPref, fragment, true);
            }
            Object testLangPref = findPref.invoke(fragment, "sbrowserx_test_language");
            if (testLangPref != null) {
                if (isTestBuild()) {
                    String lang = SBrowserXStrings.getAppLang();
                    String tTitle = loc20(lang,
                            "Test language", "Тестовый язык", "Тестова мова",
                            "Testsprache", "Langue de test", "Idioma de prueba",
                            "Lingua di test", "Idioma de teste", "Język testowy",
                            "Test dili", "Testtaal", "لغة الاختبار",
                            "परीक्षण भाषा", "テスト言語", "테스트 언어",
                            "测试语言", "Ngôn ngữ thử nghiệm", "Lugha ya majaribio",
                            "Bahasa uji", "زبان آزمایشی");
                    testLangPref.getClass().getMethod("setTitle", CharSequence.class).invoke(testLangPref, tTitle);
                    setAccentSummary(testLangPref, ctx, getCurrentTestLanguageLabel(ctx));
                    bindTestLanguageClick(testLangPref, fragment, ctx);
                } else {
                    try {
                        testLangPref.getClass().getMethod("setVisible", boolean.class).invoke(testLangPref, false);
                    } catch (Throwable ignored) {}
                }
            }

            String onLbl = SBrowserXStrings.get(SBrowserXStrings.BTN_ENABLE);
            String offLbl = SBrowserXStrings.get(SBrowserXStrings.BTN_DISABLE);

            bindNativeSwitch(findPref, fragment, "sbrowserx_privacy_fingerprint",
                    SBrowserXStrings.get(SBrowserXStrings.FINGERPRINT_TITLE),
                    SBrowserXStrings.get(SBrowserXStrings.FINGERPRINT_SUMMARY),
                    SBrowserXPrefs.isFingerprintProtectionEnabled(ctx),
                    checked -> SBrowserXPrefs.setFingerprintProtectionEnabled(ctx, checked));

            Object extDlMinPref = findPref.invoke(fragment, "sbrowserx_external_downloader_min_size");
            if (extDlMinPref != null) {
                boolean dlEnabled = SBrowserXPrefs.isExternalDownloaderEnabled(ctx);
                extDlMinPref.getClass().getMethod("setTitle", CharSequence.class)
                        .invoke(extDlMinPref, getExternalDownloaderMinSizeTitle());
                applyTealDotToExistingTitle(extDlMinPref,
                        SBrowserXPrefs.isFeatureNew(ctx, SBrowserXPrefs.FEATURE_EXT_DOWNLOADER_163));
                if (dlEnabled) {
                    setAccentSummary(extDlMinPref, ctx, getExternalDownloaderMinSizeSummary(ctx));
                } else {
                    extDlMinPref.getClass().getMethod("setSummary", CharSequence.class)
                            .invoke(extDlMinPref, getExternalDownloaderMinSizeSummary(ctx));
                }
                extDlMinPref.getClass().getMethod("setEnabled", boolean.class)
                        .invoke(extDlMinPref, dlEnabled);
                bindNativeClick(extDlMinPref, () -> {
                    Activity hostAct = null;
                    try {
                        Object a = fragment.getClass().getMethod("getActivity").invoke(fragment);
                        if (a instanceof Activity) hostAct = (Activity) a;
                    } catch (Throwable ignored) {}
                    if (hostAct != null) {
                        showExternalDownloaderMinSizeDialog(hostAct, () -> {
                            try {
                                setAccentSummary(extDlMinPref, ctx, getExternalDownloaderMinSizeSummary(ctx));
                            } catch (Throwable ignored) {}
                        });
                    }
                });
            }

            bindNativeSwitch(findPref, fragment, "sbrowserx_dark_amoled",
                    formatExperimentalTitle(SBrowserXStrings.get(SBrowserXStrings.AMOLED_TITLE)),
                    SBrowserXStrings.get(SBrowserXStrings.AMOLED_SUMMARY),
                    SBrowserXPrefs.isAmoledBlackEnabled(ctx),
                    checked -> SBrowserXPrefs.setAmoledBlackEnabled(ctx, checked));

            Object autoHcPref = findPref.invoke(fragment, "sbrowserx_auto_high_contrast_dark");
            if (autoHcPref != null) {
                // Keep both High Contrast toggles in one unified One UI card with readable inline summaries
                Object hcPref = findPref.invoke(fragment, "pref_high_contrast_mode");
                Object hcCap = findPref.invoke(fragment, "pref_high_contrast_mode_caption");
                if (hcPref != null && hcCap != null) {
                    Object capTitle = hcCap.getClass().getMethod("getTitle").invoke(hcCap);
                    if (capTitle instanceof CharSequence && ((CharSequence) capTitle).length() > 0) {
                        hcPref.getClass().getMethod("setSummary", CharSequence.class).invoke(hcPref, capTitle);
                    }
                    hcCap.getClass().getMethod("setVisible", boolean.class).invoke(hcCap, false);
                }
                boolean autoHcEnabled = SBrowserXPrefs.isAutoHighContrastInDarkEnabled(ctx);
                bindNativeSwitch(findPref, fragment, "sbrowserx_auto_high_contrast_dark",
                        SBrowserXStrings.get(SBrowserXStrings.AUTO_HIGH_CONTRAST_TITLE),
                        SBrowserXStrings.get(SBrowserXStrings.AUTO_HIGH_CONTRAST_SUMMARY),
                        autoHcEnabled,
                        checked -> {
                            SBrowserXPrefs.setAutoHighContrastInDarkEnabled(ctx, checked);
                            applyAutoHighContrastNow(fragment, ctx, checked);
                        });
            }



            syncDarkBrightnessExclusion(fragment);

            boolean isCompact = isCompactLayoutActive();
            bindInlineBlurRow(findPref, fragment, ctx,
                    "sbrowserx_blur_bottom_sw", "sbrowserx_blur_bottom_seek",
                    SBrowserXStrings.get(SBrowserXStrings.BOTTOM_BLUR_TITLE),
                    !isCompact, SBrowserXStrings.get(SBrowserXStrings.LAYOUT_ONLY_STANDARD),
                    SBrowserXPrefs.isBottomBarBlurEnabled(ctx),
                    SBrowserXPrefs.getBottomBarTransparency(ctx), 85,
                    enabled -> SBrowserXPrefs.setBottomBarBlurEnabled(ctx, enabled),
                    pct -> SBrowserXPrefs.setBottomBarTransparency(ctx, pct));
            bindInlineBlurRow(findPref, fragment, ctx,
                    "sbrowserx_blur_url_sw", "sbrowserx_blur_url_seek",
                    SBrowserXStrings.get(SBrowserXStrings.URL_BAR_BLUR_TITLE),
                    !isCompact, SBrowserXStrings.get(SBrowserXStrings.LAYOUT_ONLY_STANDARD),
                    SBrowserXPrefs.isUrlBarBlurEnabled(ctx),
                    SBrowserXPrefs.getUrlBarTransparency(ctx), 85,
                    enabled -> SBrowserXPrefs.setUrlBarBlurEnabled(ctx, enabled),
                    pct -> SBrowserXPrefs.setUrlBarTransparency(ctx, pct));
            bindInlineBlurRow(findPref, fragment, ctx,
                    "sbrowserx_blur_compact_sw", "sbrowserx_blur_compact_seek",
                    SBrowserXStrings.get(SBrowserXStrings.COMPACT_BAR_BLUR_TITLE),
                    isCompact, SBrowserXStrings.get(SBrowserXStrings.LAYOUT_ONLY_COMPACT),
                    SBrowserXPrefs.isCompactBarBlurEnabled(ctx),
                    SBrowserXPrefs.getCompactBarTransparency(ctx), 85,
                    enabled -> SBrowserXPrefs.setCompactBarBlurEnabled(ctx, enabled),
                    pct -> SBrowserXPrefs.setCompactBarTransparency(ctx, pct));
            bindNativeSwitch(findPref, fragment, "sbrowserx_blur_menu_sw",
                    SBrowserXStrings.get(SBrowserXStrings.MORE_MENU_BLUR_TITLE),
                    null,
                    SBrowserXPrefs.isMoreMenuBlurEnabled(ctx),
                    checked -> SBrowserXPrefs.setMoreMenuBlurEnabled(ctx, checked));
            {
                String _lang = SBrowserXStrings.getAppLang();
                String _myTitle = SBrowserXStrings.get(SBrowserXStrings.MATERIAL_YOU_TITLE);
                String _mySum = SBrowserXStrings.get(SBrowserXStrings.MATERIAL_YOU_SUMMARY);
                bindNativeSwitch(findPref, fragment, "sbrowserx_material_you_accent",
                        formatExperimentalTitle(_myTitle),
                        _mySum,
                        SBrowserXPrefs.isMaterialYouAccentEnabled(ctx),
                        checked -> {
                            SBrowserXPrefs.setMaterialYouAccentEnabled(ctx, checked);
                            invalidateSamsungPaletteCache();
                            try {
                                Object _act = fragment.getClass().getMethod("getActivity").invoke(fragment);
                                if (_act instanceof Activity) {
                                    syncSettingsMaterialYouNow((Activity) _act);
                                }
                            } catch (Throwable ignored) {}
                        });
            }
            bindInlineBlurRow(findPref, fragment, ctx,
                    "sbrowserx_blur_ext_sw", "sbrowserx_blur_ext_seek",
                    SBrowserXStrings.get(SBrowserXStrings.EXT_POPUP_BLUR_TITLE),
                    true, null,
                    SBrowserXPrefs.isExtensionsPopupBlurEnabled(ctx),
                    SBrowserXPrefs.getExtensionsPopupTransparency(ctx), 95,
                    enabled -> SBrowserXPrefs.setExtensionsPopupBlurEnabled(ctx, enabled),
                    pct -> SBrowserXPrefs.setExtensionsPopupTransparency(ctx, pct));
            boolean blurSlidersNew = SBrowserXPrefs.isFeatureNew(ctx, SBrowserXPrefs.FEATURE_BLUR_SLIDERS_163);
            applyTealDotToKey(findPref, fragment, "sbrowserx_blur_bottom_sw",
                    SBrowserXPrefs.isFeatureNew(ctx, SBrowserXPrefs.FEATURE_BOTTOM_BLUR) || blurSlidersNew);
            applyTealDotToKey(findPref, fragment, "sbrowserx_blur_url_sw", blurSlidersNew);
            applyTealDotToKey(findPref, fragment, "sbrowserx_blur_compact_sw", blurSlidersNew);
            applyTealDotToKey(findPref, fragment, "sbrowserx_blur_menu_sw",
                    SBrowserXPrefs.isFeatureNew(ctx, SBrowserXPrefs.FEATURE_MORE_MENU_BLUR) || blurSlidersNew);
            applyTealDotToKey(findPref, fragment, "sbrowserx_blur_ext_sw",
                    SBrowserXPrefs.isFeatureNew(ctx, SBrowserXPrefs.FEATURE_EXT_POPUP_BLUR) || blurSlidersNew);
            Object compactBtnPref = findPref.invoke(fragment, "sbrowserx_layout_compact_button");
            if (compactBtnPref != null) {
                compactBtnPref.getClass().getMethod("setTitle", CharSequence.class)
                        .invoke(compactBtnPref, SBrowserXStrings.get(SBrowserXStrings.COMPACT_AI_BTN_TITLE));
                compactBtnPref.getClass().getMethod("setSummary", CharSequence.class)
                        .invoke(compactBtnPref, isCompact
                                ? SBrowserXStrings.compactButtonLabel(SBrowserXPrefs.getCompactAiButton(ctx))
                                : SBrowserXStrings.get(SBrowserXStrings.LAYOUT_ONLY_COMPACT));
                compactBtnPref.getClass().getMethod("setEnabled", boolean.class)
                        .invoke(compactBtnPref, isCompact);
            }

            bindNativeSwitch(findPref, fragment, "sbrowserx_home_long_press_close_bg",
                    SBrowserXStrings.get(SBrowserXStrings.HOME_LONG_PRESS_TITLE),
                    SBrowserXStrings.get(SBrowserXStrings.HOME_LONG_PRESS_SUMMARY),
                    SBrowserXPrefs.isHomeLongPressCloseBgEnabled(ctx),
                    checked -> SBrowserXPrefs.setHomeLongPressCloseBgEnabled(ctx, checked));

            bindNativeSwitch(findPref, fragment, "sbrowserx_tabs_long_press_close_bg",
                    SBrowserXStrings.get(SBrowserXStrings.TABS_LONG_PRESS_TITLE),
                    SBrowserXStrings.get(SBrowserXStrings.TABS_LONG_PRESS_SUMMARY),
                    SBrowserXPrefs.isTabsLongPressCloseBgEnabled(ctx),
                    checked -> SBrowserXPrefs.setTabsLongPressCloseBgEnabled(ctx, checked));
            applyTealDotToKey(findPref, fragment, "sbrowserx_tabs_long_press_close_bg",
                    SBrowserXPrefs.isFeatureNew(ctx, SBrowserXPrefs.FEATURE_TABS_LONG_PRESS));


            // Always bind every SBrowserX settings intent to the live runtime package name
            // so arbitrary custom package names (e.g. com.sec.android.app.sbrowsers) never crash.
            String livePkg = ctx.getPackageName();
            String[] intentKeys = new String[] {
                    "sbrowserx_settings_hub", "sbrowserx_sync_backup", "sbrowserx_browsing_assist",
                    "sbrowserx_settings_bookmarks", "sbrowserx_settings_extensions", "sbrowserx_privacy_webrtc",
                    "sbrowserx_external_downloader", "sbrowserx_layout_transparency",
                    "sbrowserx_layout_compact_button", "sbrowserx_useful_translate", "sbrowserx_about_screen"
            };
            for (String ik : intentKeys) {
                try {
                    Object p = findPref.invoke(fragment, ik);
                    if (p == null) continue;
                    Object itObj = p.getClass().getMethod("getIntent").invoke(p);
                    if (itObj instanceof Intent) {
                        Intent it = (Intent) itObj;
                        android.content.ComponentName cn = it.getComponent();
                        if (cn != null && !livePkg.equals(cn.getPackageName())) {
                            it.setClassName(livePkg, cn.getClassName());
                        }
                    }
                } catch (Throwable ignored) {}
            }

            String transSum = (SBrowserXPrefs.isGoogleTranslateEnabled(ctx) ? onLbl : offLbl)
                    + " • " + SBrowserXGoogleTranslator.getLanguageDisplayName(SBrowserXPrefs.getTranslateTargetLang(ctx));
            setNativePref(findPref, fragment, "sbrowserx_useful_translate",
                    SBrowserXStrings.get(SBrowserXStrings.GTRANS_SETTINGS_TITLE),
                    transSum);

            applyTealDotToKey(findPref, fragment, "sbrowserx_privacy_webrtc",
                    SBrowserXPrefs.isFeatureNew(ctx, SBrowserXPrefs.FEATURE_WEBRTC));
            applyTealDotToKey(findPref, fragment, "sbrowserx_privacy_fingerprint",
                    SBrowserXPrefs.isFeatureNew(ctx, SBrowserXPrefs.FEATURE_FINGERPRINT));
            applyTealDotToKey(findPref, fragment, "sbrowserx_external_downloader",
                    SBrowserXPrefs.isFeatureNew(ctx, SBrowserXPrefs.FEATURE_EXT_DOWNLOADER)
                            || SBrowserXPrefs.isFeatureNew(ctx, SBrowserXPrefs.FEATURE_EXT_DOWNLOADER_163));
            applyTealDotToKey(findPref, fragment, "sbrowserx_dark_amoled",
                    SBrowserXPrefs.isFeatureNew(ctx, SBrowserXPrefs.FEATURE_AMOLED)
                            || SBrowserXPrefs.isFeatureNew(ctx, SBrowserXPrefs.FEATURE_AMOLED_164));
            applyTealDotToKey(findPref, fragment, "sbrowserx_layout_transparency",
                    (SBrowserXPrefs.isFeatureNew(ctx, SBrowserXPrefs.FEATURE_BOTTOM_BLUR)
                            || SBrowserXPrefs.isFeatureNew(ctx, SBrowserXPrefs.FEATURE_MORE_MENU_BLUR)
                            || SBrowserXPrefs.isFeatureNew(ctx, SBrowserXPrefs.FEATURE_EXT_POPUP_BLUR)
                            || SBrowserXPrefs.isFeatureNew(ctx, SBrowserXPrefs.FEATURE_BLUR_SLIDERS_163)));
            applyTealDotToKey(findPref, fragment, "sbrowserx_useful_translate",
                    SBrowserXPrefs.isFeatureNew(ctx, SBrowserXPrefs.FEATURE_GOOGLE_TRANSLATE)
                            || SBrowserXPrefs.isFeatureNew(ctx, SBrowserXPrefs.FEATURE_TRANSLATE_164));

            bindNativeSwitch(findPref, fragment, "sbrowserx_unlimited_tabs",
                    SBrowserXStrings.get(SBrowserXStrings.UNLIMITED_TABS_TITLE),
                    SBrowserXStrings.get(SBrowserXStrings.UNLIMITED_TABS_SUMMARY),
                    SBrowserXPrefs.isUnlimitedTabsEnabled(ctx),
                    checked -> SBrowserXPrefs.setUnlimitedTabsEnabled(ctx, checked));

            bindNativeSwitch(findPref, fragment, "sbrowserx_va_long_press_speed",
                    SBrowserXVideoLocales.get(SBrowserXVideoLocales.HOLD_2X_TITLE),
                    SBrowserXVideoLocales.get(SBrowserXVideoLocales.HOLD_2X_SUMMARY),
                    SBrowserXPrefs.isVaLongPressSpeedEnabled(ctx),
                    checked -> SBrowserXPrefs.setVaLongPressSpeedEnabled(ctx, checked));

            bindNativeSwitch(findPref, fragment, "sbrowserx_va_remember_brightness",
                    SBrowserXVideoLocales.get(SBrowserXVideoLocales.REMEMBER_BRIGHTNESS_TITLE),
                    SBrowserXVideoLocales.get(SBrowserXVideoLocales.REMEMBER_BRIGHTNESS_SUMMARY),
                    SBrowserXPrefs.isVaRememberBrightnessEnabled(ctx),
                    checked -> SBrowserXPrefs.setVaRememberBrightnessEnabled(ctx, checked));

            bindNativeSwitch(findPref, fragment, "sbrowserx_va_experimental_pip",
                    SBrowserXVideoLocales.getExperimentalPipTitle(),
                    SBrowserXVideoLocales.getExperimentalPipSummary(),
                    SBrowserXPrefs.isVaExperimentalPipEnabled(ctx),
                    checked -> {
                        SBrowserXPrefs.setVaExperimentalPipEnabled(ctx, checked);
                    });
            applyTealDotToKey(findPref, fragment, "sbrowserx_va_experimental_pip",
                    SBrowserXPrefs.isFeatureNew(ctx, SBrowserXPrefs.FEATURE_VA_EXPERIMENTAL_PIP));

            bindNativeSwitch(findPref, fragment, "sbrowserx_va_pip_ignore_audio_focus",
                    SBrowserXVideoLocales.getPipIgnoreAudioFocusTitle(),
                    SBrowserXVideoLocales.getPipIgnoreAudioFocusSummary(),
                    SBrowserXPrefs.isVaPipIgnoreAudioFocusEnabled(ctx),
                    checked -> SBrowserXPrefs.setVaPipIgnoreAudioFocusEnabled(ctx, checked));
            applyTealDotToKey(findPref, fragment, "sbrowserx_va_pip_ignore_audio_focus",
                    SBrowserXPrefs.isFeatureNew(ctx, SBrowserXPrefs.FEATURE_VA_PIP_IGNORE_AUDIO_FOCUS));

            try {
                final Object stepPref = findPref.invoke(fragment, "sbrowserx_va_double_tap_step");
                if (stepPref != null) {
                    int curSec = SBrowserXPrefs.getVaDoubleTapSeekSec(ctx);
                    stepPref.getClass().getMethod("setTitle", CharSequence.class).invoke(
                            stepPref,
                            SBrowserXVideoLocales.get(SBrowserXVideoLocales.DTAP_TITLE)
                    );
                    stepPref.getClass().getMethod("setSummary", CharSequence.class).invoke(
                            stepPref,
                            curSec + " " + SBrowserXVideoLocales.get(SBrowserXVideoLocales.SEC_UNIT)
                    );
                    try {
                        stepPref.getClass().getMethod("seslSetSummaryColor", int.class).invoke(stepPref, getUiAccentColor(ctx));
                    } catch (Throwable ignored) {}
                    Method setClickMethod = null;
                    for (Method m : stepPref.getClass().getMethods()) {
                        if ("setOnPreferenceClickListener".equals(m.getName()) && m.getParameterTypes().length == 1) {
                            setClickMethod = m;
                            break;
                        }
                    }
                    if (setClickMethod != null) {
                        Class<?> clickIface = setClickMethod.getParameterTypes()[0];
                        Object clickProxy = Proxy.newProxyInstance(
                                clickIface.getClassLoader(),
                                new Class<?>[]{clickIface},
                                (proxy, method, args) -> {
                                    if (method.getReturnType() == boolean.class) {
                                        Context dlgCtx = null;
                                        try {
                                            Object actObj = fragment.getClass().getMethod("getActivity").invoke(fragment);
                                            if (actObj instanceof Context) dlgCtx = (Context) actObj;
                                        } catch (Throwable ignored) {}
                                        if (dlgCtx == null) dlgCtx = ctx;
                                        final Context fDlgCtx = dlgCtx;
                                        SBrowserXVideoHelper.showDoubleTapStepDialog(fDlgCtx, () -> {
                                            try {
                                                int updated = SBrowserXVideoHelper.getDoubleTapSeekSec(fDlgCtx);
                                                stepPref.getClass().getMethod("setSummary", CharSequence.class).invoke(
                                                        stepPref,
                                                        updated + " " + SBrowserXVideoLocales.get(SBrowserXVideoLocales.SEC_UNIT)
                                                );
                                            } catch (Throwable ignored) {}
                                        });
                                        return true;
                                    }
                                    return null;
                                }
                        );
                        setClickMethod.invoke(stepPref, clickProxy);
                    }
                }
            } catch (Throwable ignored) {}

            try {
                final Object pillTimeoutPref = findPref.invoke(fragment, "sbrowserx_va_pill_timeout");
                if (pillTimeoutPref != null) {
                    int curTimeout = SBrowserXVideoHelper.getPillTimeoutSec(ctx);
                    pillTimeoutPref.getClass().getMethod("setTitle", CharSequence.class).invoke(
                            pillTimeoutPref,
                            SBrowserXVideoLocales.getPillTimeoutTitle()
                    );
                    pillTimeoutPref.getClass().getMethod("setSummary", CharSequence.class).invoke(
                            pillTimeoutPref,
                            SBrowserXVideoLocales.getPillTimeoutSummary(curTimeout)
                    );
                    try {
                        pillTimeoutPref.getClass().getMethod("seslSetSummaryColor", int.class).invoke(pillTimeoutPref, getUiAccentColor(ctx));
                    } catch (Throwable ignored) {}
                    Method setClickMethod = null;
                    for (Method m : pillTimeoutPref.getClass().getMethods()) {
                        if ("setOnPreferenceClickListener".equals(m.getName()) && m.getParameterTypes().length == 1) {
                            setClickMethod = m;
                            break;
                        }
                    }
                    if (setClickMethod != null) {
                        Class<?> clickIface = setClickMethod.getParameterTypes()[0];
                        Object clickProxy = Proxy.newProxyInstance(
                                clickIface.getClassLoader(),
                                new Class<?>[]{clickIface},
                                (proxy, method, args) -> {
                                    if (method.getReturnType() == boolean.class) {
                                        Context dlgCtx = null;
                                        try {
                                            Object actObj = fragment.getClass().getMethod("getActivity").invoke(fragment);
                                            if (actObj instanceof Context) dlgCtx = (Context) actObj;
                                        } catch (Throwable ignored) {}
                                        if (dlgCtx == null) dlgCtx = ctx;
                                        final Context fDlgCtx = dlgCtx;
                                        SBrowserXVideoHelper.showPillTimeoutDialog(fDlgCtx, () -> {
                                            try {
                                                int updated = SBrowserXVideoHelper.getPillTimeoutSec(fDlgCtx);
                                                pillTimeoutPref.getClass().getMethod("setSummary", CharSequence.class).invoke(
                                                        pillTimeoutPref,
                                                        SBrowserXVideoLocales.getPillTimeoutSummary(updated)
                                                );
                                            } catch (Throwable ignored) {}
                                        });
                                        return true;
                                    }
                                    return null;
                                }
                        );
                        setClickMethod.invoke(pillTimeoutPref, clickProxy);
                    }
                    applyTealDotToKey(findPref, fragment, "sbrowserx_va_pill_timeout",
                            SBrowserXPrefs.isFeatureNew(ctx, SBrowserXPrefs.FEATURE_VA_PILL_TIMEOUT));
                }
            } catch (Throwable ignored) {}

            bindNativeSwitch(findPref, fragment, "sbrowserx_text_reflow_zoom",
                    SBrowserXStrings.get(SBrowserXStrings.TEXT_REFLOW_TITLE),
                    SBrowserXStrings.get(SBrowserXStrings.TEXT_REFLOW_SUMMARY),
                    SBrowserXPrefs.isTextReflowOnZoomEnabled(ctx),
                    checked -> SBrowserXPrefs.setTextReflowOnZoomEnabled(ctx, checked));

            bindNativeSwitch(findPref, fragment, "sbrowserx_force_reader_mode",
                    SBrowserXStrings.get(SBrowserXStrings.FORCE_READER_TITLE),
                    SBrowserXStrings.get(SBrowserXStrings.FORCE_READER_SUMMARY),
                    SBrowserXPrefs.isForceReaderModeEnabled(ctx),
                    checked -> {
                        SBrowserXPrefs.setForceReaderModeEnabled(ctx, checked);
                    });
            applyTealDotToKey(findPref, fragment, "sbrowserx_force_reader_mode",
                    SBrowserXPrefs.isFeatureNew(ctx, SBrowserXPrefs.FEATURE_FORCE_READER_MODE));

            bindNativeSwitch(findPref, fragment, "sbrowserx_close_last_tab_sp",
                    SBrowserXStrings.get(SBrowserXStrings.CLOSE_LAST_TAB_SP_TITLE),
                    SBrowserXStrings.get(SBrowserXStrings.CLOSE_LAST_TAB_SP_SUMMARY),
                    SBrowserXPrefs.isCloseLastTabStartPageEnabled(ctx),
                    checked -> {
                        SBrowserXPrefs.setCloseLastTabStartPageEnabled(ctx, checked);
                    });
            applyTealDotToKey(findPref, fragment, "sbrowserx_close_last_tab_sp",
                    SBrowserXPrefs.isFeatureNew(ctx, SBrowserXPrefs.FEATURE_CLOSE_LAST_TAB_SP));

            bindNativeSwitch(findPref, fragment, "sbrowserx_per_site_zoom",
                    SBrowserXStrings.get(SBrowserXStrings.PER_SITE_ZOOM_TITLE),
                    SBrowserXStrings.get(SBrowserXStrings.PER_SITE_ZOOM_SUMMARY),
                    SBrowserXPrefs.isPerSiteZoomEnabled(ctx),
                    checked -> {
                        SBrowserXPrefs.setPerSiteZoomEnabled(ctx, checked);
                    });
            applyTealDotToKey(findPref, fragment, "sbrowserx_per_site_zoom",
                    SBrowserXPrefs.isFeatureNew(ctx, SBrowserXPrefs.FEATURE_PER_SITE_ZOOM));

            String langShort = SBrowserXStrings.getAppLang();
            String backupShort = loc20(langShort,
                    "Local backup • Google Drive",
                    "Локальное копирование • Google Диск",
                    "Локальне копіювання • Google Диск",
                    "Lokales Backup • Google Drive",
                    "Sauvegarde locale • Google Drive",
                    "Copia local • Google Drive",
                    "Backup locale • Google Drive",
                    "Backup local • Google Drive",
                    "Kopia lokalna • Dysk Google",
                    "Yerel yedekleme • Google Drive",
                    "Lokale back-up • Google Drive",
                    "نسخ احتياطي محلي • Google Drive",
                    "स्थानीय बैकअप • Google Drive",
                    "ローカルバックアップ • Google ドライブ",
                    "로컬 백업 • Google 드라이브",
                    "本地备份 • Google 云端硬盘",
                    "Sao lưu cục bộ • Google Drive",
                    "Hifadhi ya ndani • Google Drive",
                    "Cadangan lokal • Google Drive",
                    "پشتیبان محلی • Google Drive");
            String assistShort = loc20(langShort,
                    "AI assistant • Translator",
                    "ИИ-помощник • Переводчик",
                    "ШІ-помічник • Перекладач",
                    "KI-Assistent • Übersetzer",
                    "Assistant IA • Traducteur",
                    "Asistente IA • Traductor",
                    "Assistente IA • Traduttore",
                    "Assistente IA • Tradutor",
                    "Asystent AI • Tłumacz",
                    "YZ asistanı • Çevirmen",
                    "AI-assistent • Vertaler",
                    "مساعد الذكاء الاصطناعي • المترجم",
                    "AI सहायक • अनुवादक",
                    "AIアシスタント • 翻訳",
                    "AI 어시스턴트 • 번역기",
                    "AI 助手 • 翻译",
                    "Trợ lý AI • Trình dịch",
                    "Msaidizi wa AI • Mtafsiri",
                    "Asisten AI • Penerjemah",
                    "دستیار هوش مصنوعی • مترجم");

            Object sbPref = findPref.invoke(fragment, "sbrowserx_sync_backup");
            if (sbPref != null) {
                sbPref.getClass().getMethod("setTitle", CharSequence.class)
                        .invoke(sbPref, SBrowserXStrings.get(SBrowserXStrings.SYNC_BACKUP_TITLE));
                setAccentSummary(sbPref, ctx, backupShort);
            }
            Object baPref = findPref.invoke(fragment, "sbrowserx_browsing_assist");
            if (baPref != null) {
                boolean needsGuide = !SBrowserXPrefs.isTranslateGuideAcked(ctx);
                if (needsGuide) {
                    int red = isBrowserNightMode(ctx) ? 0xFFFF5252 : 0xFFD32F2F;
                    String rawTitle = SBrowserXStrings.get(SBrowserXStrings.ASSIST_TITLE) + "  !";
                    android.text.SpannableString ts = new android.text.SpannableString(rawTitle);
                    ts.setSpan(new android.text.style.ForegroundColorSpan(red), 0, rawTitle.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    ts.setSpan(new android.text.style.UnderlineSpan(), 0, SBrowserXStrings.get(SBrowserXStrings.ASSIST_TITLE).length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    ts.setSpan(new android.text.style.StyleSpan(android.graphics.Typeface.BOLD), rawTitle.length() - 1, rawTitle.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    baPref.getClass().getMethod("setTitle", CharSequence.class).invoke(baPref, ts);
                    android.text.SpannableString ss = new android.text.SpannableString(assistShort);
                    ss.setSpan(new android.text.style.ForegroundColorSpan(red), 0, assistShort.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    baPref.getClass().getMethod("setSummary", CharSequence.class).invoke(baPref, ss);
                } else {
                    baPref.getClass().getMethod("setTitle", CharSequence.class)
                            .invoke(baPref, titleWithTealDot(
                                    SBrowserXStrings.get(SBrowserXStrings.ASSIST_TITLE),
                                    SBrowserXPrefs.isFeatureNew(ctx, SBrowserXPrefs.FEATURE_GOOGLE_TRANSLATE)));
                    setAccentSummary(baPref, ctx, assistShort);
                }
            }

            if (hub != null) {
                applySBrowserXSettingsTitle(fragment);
            }

            try {
                Object _a = fragment.getClass().getMethod("getActivity").invoke(fragment);
                if (_a instanceof Activity) attachMaterialYouSettingsTint((Activity) _a);
            } catch (Throwable ignored2) {}

            String[] deadKeys = new String[] {
                    "cloud_sync", "pref_browsing_assist", "pref_drawing_assist",
                    "pref_shopping_assistant", "pref_read_aloud", "pref_contact_us", "pref_leave_internet",
                    "sbrowserx_stock_privacy_cat", "pref_privacy_notice", "notice_board",
                    "pref_permissions", "debug_settings", "about"
            };
            for (String dk : deadKeys) {
                try {
                    Object dp = findPref.invoke(fragment, dk);
                    if (dp != null) {
                        dp.getClass().getMethod("setVisible", boolean.class).invoke(dp, false);
                    }
                } catch (Throwable ignored2) {}
            }

            scrollAndHighlightFromSearchIfNeeded(fragment);
        } catch (Throwable ignored) {}
    }

    /**
     * Exact scroll + native One UI ripple pulse for SBrowserX settings search targets.
     * Bypasses Samsung's FragmentCommonHelper.getIndexOfPreferenceScreen() which miscomputes
     * indices when custom PreferenceCategories/sliders/visibility toggles are present.
     */
    private static void scrollAndHighlightFromSearchIfNeeded(final Object fragment) {
        if (fragment == null) return;
        try {
            String targetKey = null;
            boolean isStockSearchKey = false;
            android.os.Bundle args = null;
            try {
                Object argsObj = fragment.getClass().getMethod("getArguments").invoke(fragment);
                if (argsObj instanceof android.os.Bundle) {
                    args = (android.os.Bundle) argsObj;
                    targetKey = args.getString(SBrowserXSettingsSearch.EXTRA_SCROLL_TO_KEY);
                    if (targetKey == null || targetKey.isEmpty()) {
                        String stockKey = args.getString("setting_search_key");
                        if (stockKey != null && !stockKey.isEmpty()) {
                            targetKey = stockKey;
                            isStockSearchKey = true;
                        }
                    }
                }
            } catch (Throwable ignored) {}
            Activity act = null;
            try {
                Object actObj = fragment.getClass().getMethod("getActivity").invoke(fragment);
                if (actObj instanceof Activity) act = (Activity) actObj;
            } catch (Throwable ignored) {}
            if ((targetKey == null || targetKey.isEmpty()) && act != null && act.getIntent() != null) {
                targetKey = act.getIntent().getStringExtra(SBrowserXSettingsSearch.EXTRA_SCROLL_TO_KEY);
                if (targetKey != null && !targetKey.isEmpty()) {
                    act.getIntent().removeExtra(SBrowserXSettingsSearch.EXTRA_SCROLL_TO_KEY);
                }
            } else if (!isStockSearchKey && targetKey != null && !targetKey.isEmpty() && args != null) {
                args.remove(SBrowserXSettingsSearch.EXTRA_SCROLL_TO_KEY);
                if (act != null && act.getIntent() != null) {
                    act.getIntent().removeExtra(SBrowserXSettingsSearch.EXTRA_SCROLL_TO_KEY);
                }
            }
            if (targetKey == null || targetKey.isEmpty()) return;

            final String finalKey = targetKey;
            // For Samsung stock search keys (like "Labs" in UsefulFeaturesPreferenceFragment),
            // run slightly after Samsung's 200ms FragmentCommonHelper pass so our exact
            // centered scroll + One UI ripple has the final word!
            final long delayMs = isStockSearchKey ? 420L : 220L;
            final android.os.Handler h = new android.os.Handler(android.os.Looper.getMainLooper());
            h.postDelayed(() -> attemptExactScrollAndRipple(fragment, finalKey, h, 0), delayMs);
        } catch (Throwable ignored) {}
    }

    private static int findFlatVisiblePrefPosition(Object prefGroup, String targetKey, int[] counter) {
        if (prefGroup == null || targetKey == null) return -1;
        try {
            int count = (Integer) prefGroup.getClass().getMethod("getPreferenceCount").invoke(prefGroup);
            for (int i = 0; i < count; i++) {
                Object p = prefGroup.getClass().getMethod("getPreference", int.class).invoke(prefGroup, i);
                if (p == null) continue;
                boolean visible = true;
                try {
                    Object v = p.getClass().getMethod("isVisible").invoke(p);
                    if (v instanceof Boolean) visible = (Boolean) v;
                } catch (Throwable ignored) {}
                if (!visible) continue;

                Object keyObj = null;
                try {
                    keyObj = p.getClass().getMethod("getKey").invoke(p);
                } catch (Throwable ignored) {}
                if (targetKey.equals(keyObj)) {
                    return counter[0];
                }
                counter[0]++;

                // Recurse into nested PreferenceGroup (e.g., PreferenceCategory / PreferenceScreen)
                try {
                    p.getClass().getMethod("getPreferenceCount");
                    int nested = findFlatVisiblePrefPosition(p, targetKey, counter);
                    if (nested >= 0) return nested;
                } catch (NoSuchMethodException ignored) {}
            }
        } catch (Throwable ignored) {}
        return -1;
    }

    private static void triggerNativeOneUiRipple(final android.view.View itemView,
                                                 final android.os.Handler h) {
        if (itemView == null) return;
        try {
            final android.graphics.drawable.Drawable bg = itemView.getBackground();
            final float cx = itemView.getWidth() * 0.5f;
            final float cy = itemView.getHeight() * 0.5f;
            try {
                itemView.drawableHotspotChanged(cx, cy);
            } catch (Throwable ignored) {}
            if (bg instanceof android.graphics.drawable.LayerDrawable
                    || bg instanceof android.graphics.drawable.StateListDrawable) {
                try {
                    bg.setHotspot(cx, cy);
                } catch (Throwable ignored) {}
                bg.setState(new int[] {
                        android.R.attr.state_pressed,
                        android.R.attr.state_enabled
                });
                h.postDelayed(() -> {
                    try {
                        bg.setState(new int[0]);
                    } catch (Throwable ignored) {}
                }, 600L);
            }
            itemView.setPressed(true);
            h.postDelayed(() -> {
                try {
                    itemView.setPressed(false);
                } catch (Throwable ignored) {}
            }, 600L);
        } catch (Throwable ignored) {}
    }

    private static void attemptExactScrollAndRipple(final Object fragment, final String key,
                                                    final android.os.Handler h, final int attempt) {
        try {
            Object lvObj = fragment.getClass().getMethod("getListView").invoke(fragment);
            if (!(lvObj instanceof android.view.ViewGroup)) {
                if (attempt < 5) h.postDelayed(() -> attemptExactScrollAndRipple(fragment, key, h, attempt + 1), 160L);
                return;
            }
            final android.view.ViewGroup listView = (android.view.ViewGroup) lvObj;
            if (!listView.isShown() || listView.getHeight() == 0) {
                if (attempt < 5) h.postDelayed(() -> attemptExactScrollAndRipple(fragment, key, h, attempt + 1), 160L);
                return;
            }

            // 1. Resolve exact flat visible adapter position (no R8-sensitive APIs)
            int pos = -1;
            try {
                Object screen = fragment.getClass().getMethod("getPreferenceScreen").invoke(fragment);
                if (screen != null) {
                    pos = findFlatVisiblePrefPosition(screen, key, new int[] { 0 });
                }
            } catch (Throwable ignored) {}
            if (pos < 0) {
                if (attempt < 3) h.postDelayed(() -> attemptExactScrollAndRipple(fragment, key, h, attempt + 1), 200L);
                return;
            }

            // 2. Scroll target item directly to vertical center of the RecyclerView viewport
            final int finalPos = pos;
            final int approxRowH = Math.round(72f * listView.getResources().getDisplayMetrics().density);
            final int centerOffset = Math.max(0, (listView.getHeight() - approxRowH) / 2);
            boolean scrolledWithOffset = false;
            try {
                Object lm = listView.getClass().getMethod("getLayoutManager").invoke(listView);
                if (lm != null) {
                    lm.getClass().getMethod("scrollToPositionWithOffset", int.class, int.class)
                            .invoke(lm, finalPos, centerOffset);
                    scrolledWithOffset = true;
                }
            } catch (Throwable ignored) {}
            if (!scrolledWithOffset) {
                try {
                    listView.getClass().getMethod("scrollToPosition", int.class).invoke(listView, finalPos);
                } catch (Throwable ignored) {}
            }

            // 3. Fine-tune exact vertical center using real measured itemView height + fire native One UI ripple
            h.postDelayed(() -> {
                try {
                    Object vh = listView.getClass()
                            .getMethod("findViewHolderForAdapterPosition", int.class)
                            .invoke(listView, finalPos);
                    if (vh == null) return;
                    java.lang.reflect.Field f = vh.getClass().getField("itemView");
                    Object itemObj = f.get(vh);
                    if (!(itemObj instanceof android.view.View)) return;
                    final android.view.View itemView = (android.view.View) itemObj;

                    int itemCenter = (itemView.getTop() + itemView.getBottom()) / 2;
                    int viewCenter = listView.getHeight() / 2;
                    int dy = itemCenter - viewCenter;
                    if (Math.abs(dy) > 24) {
                        try {
                            listView.getClass().getMethod("smoothScrollBy", int.class, int.class)
                                    .invoke(listView, 0, dy);
                        } catch (Throwable ignored) {}
                    }
                    h.postDelayed(() -> triggerNativeOneUiRipple(itemView, h), 180L);
                } catch (Throwable ignored) {}
            }, 140L);
        } catch (Throwable ignored) {}
    }

    private static void applySBrowserXSettingsTitle(Object fragment) {
        try {
            Object actObj = fragment.getClass().getMethod("getActivity").invoke(fragment);
            if (actObj instanceof Activity) SBrowserXStrings.updateUiContext((Activity) actObj);
            if (!(actObj instanceof Activity)) return;
            final Activity act = (Activity) actObj;
            final String title = SBrowserXStrings.getSettingsScreenTitle();
            Runnable apply = () -> {
                try {
                    act.setTitle(title);
                } catch (Throwable ignored) {}
            };
            act.runOnUiThread(apply);
            View decor = act.getWindow() != null ? act.getWindow().getDecorView() : null;
            if (decor != null) decor.postDelayed(apply, 90L);
        } catch (Throwable ignored) {}
    }

    private interface NativeSwitchCallback { void onChanged(boolean checked); }

    private static void syncSwitchChecked(Method findPref, Object fragment, String key, boolean checked) {
        try {
            Object pref = findPref.invoke(fragment, key);
            if (pref != null) {
                pref.getClass().getMethod("setChecked", boolean.class).invoke(pref, checked);
            }
        } catch (Throwable ignored) {}
    }

    public static CharSequence formatExperimentalTitle(String baseTitle) {
        if (baseTitle == null) return "";
        try {
            String tag = SBrowserXStrings.get("badge_experimental");
            String normalized = tag != null ? tag.replace("•", "●") : "";
            android.text.SpannableString ss = new android.text.SpannableString(baseTitle + normalized);
            int start = baseTitle.length();
            int end = ss.length();
            ss.setSpan(new android.text.style.ForegroundColorSpan(0xFFF59E0B), start, end, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            int dotPos = normalized.indexOf("●");
            if (dotPos >= 0) {
                int labelStart = start + dotPos + 1;
                if (labelStart < end) {
                    ss.setSpan(new android.text.style.StyleSpan(android.graphics.Typeface.BOLD_ITALIC), labelStart, end, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    ss.setSpan(new android.text.style.RelativeSizeSpan(0.80f), labelStart, end, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                }
            } else {
                ss.setSpan(new android.text.style.StyleSpan(android.graphics.Typeface.BOLD_ITALIC), start, end, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                ss.setSpan(new android.text.style.RelativeSizeSpan(0.80f), start, end, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            return ss;
        } catch (Throwable ignored) {
            return baseTitle;
        }
    }

    public static String getExternalDownloaderMinSizeTitle() {
        String lang = SBrowserXStrings.getAppLang();
        return loc20(lang,
                "Minimum size for download manager",
                "Минимальный размер для менеджера",
                "Мінімальний розмір для менеджера",
                "Mindestgröße für Download-Manager",
                "Taille minimale pour le gestionnaire",
                "Tamaño mínimo para el gestor",
                "Dimensione minima per il gestore",
                "Tamanho mínimo para o gerenciador",
                "Minimalny rozmiar dla menedżera",
                "İndirme yöneticisi için en küçük boyut",
                "Minimale grootte voor downloadbeheer",
                "الحد الأدنى لحجم مدير التنزيل",
                "डाउनलोड मैनेजर के लिए न्यूनतम आकार",
                "ダウンローダーの最小サイズ",
                "다운로드 관리자 최소 크기",
                "下载管理器最小文件大小",
                "Kích thước tối thiểu cho trình tải",
                "Ukubwa wa chini kwa meneja wa upakuaji",
                "Ukuran minimum untuk pengelola unduhan",
                "حداقل اندازه برای مدیر دانلود");
    }

    public static String getExternalDownloaderMinSizeSummary(Context ctx) {
        String lang = SBrowserXStrings.getAppLang();
        long minBytes = SBrowserXPrefs.getExternalDownloaderMinSizeBytes(ctx);
        String sizeStr = SBrowserXPrefs.formatFileSizeThreshold(minBytes, lang);
        if (minBytes <= 0L) {
            return sizeStr;
        }
        return loc20(lang,
                "From " + sizeStr + " (smaller stay in browser)",
                "От " + sizeStr + " (меньшие качает браузер)",
                "Від " + sizeStr + " (менші качає браузер)",
                "Ab " + sizeStr + " (kleinere lädt der Browser)",
                "À partir de " + sizeStr + " (plus petits dans le navigateur)",
                "Desde " + sizeStr + " (menores en el navegador)",
                "Da " + sizeStr + " (più piccoli nel browser)",
                "A partir de " + sizeStr + " (menores no navegador)",
                "Od " + sizeStr + " (mniejsze w przeglądarce)",
                sizeStr + " ve üzeri (küçükler tarayıcıda kalır)",
                "Vanaf " + sizeStr + " (kleiner blijft in browser)",
                "من " + sizeStr + " (الأصغر يبقى في المتصفح)",
                sizeStr + " से (छोटे ब्राउज़र में रहते हैं)",
                sizeStr + " 以上（未満はブラウザで取得）",
                sizeStr + " 이상 (미만은 브라우저에서 다운로드)",
                "从 " + sizeStr + " 起（更小的留在浏览器）",
                "Từ " + sizeStr + " (nhỏ hơn tải bằng trình duyệt)",
                "Kuanzia " + sizeStr + " (ndogo hubaki kwenye kivinjari)",
                "Mulai " + sizeStr + " (lebih kecil tetap di browser)",
                "از " + sizeStr + " (کوچک‌تر در مرورگر می‌ماند)");
    }

    public static void showExternalDownloaderMinSizeDialog(Activity act, Runnable onChanged) {
        if (act == null || act.isFinishing() || act.isDestroyed()) return;
        final String lang = SBrowserXStrings.getAppLang();

        final long[] presetBytes = new long[]{
                0L,
                500L * 1024L,
                1024L * 1024L,
                5L * 1024L * 1024L,
                10L * 1024L * 1024L,
                50L * 1024L * 1024L,
                100L * 1024L * 1024L
        };
        final String[] labels = new String[presetBytes.length + 1];
        long current = SBrowserXPrefs.getExternalDownloaderMinSizeBytes(act);
        int checked = presetBytes.length;
        for (int i = 0; i < presetBytes.length; i++) {
            labels[i] = SBrowserXPrefs.formatFileSizeThreshold(presetBytes[i], lang);
            if (presetBytes[i] == current) checked = i;
        }
        labels[presetBytes.length] = loc20(lang,
                "Custom size...", "Свой размер...", "Власний розмір...",
                "Eigene Größe...", "Taille personnalisée...", "Tamaño personalizado...",
                "Dimensione personalizzata...", "Tamanho personalizado...", "Własny rozmiar...",
                "Özel boyut...", "Aangepaste grootte...", "حجم مخصص...",
                "कस्टम आकार...", "カスタムサイズ...", "사용자 지정 크기...",
                "自定义大小...", "Kích thước tùy chỉnh...", "Ukubwa maalum...",
                "Ukuran kustom...", "اندازه دلخواه...");

        new android.app.AlertDialog.Builder(act)
                .setTitle(getExternalDownloaderMinSizeTitle())
                .setSingleChoiceItems(labels, checked, (dialog, which) -> {
                    dialog.dismiss();
                    if (which < presetBytes.length) {
                        SBrowserXPrefs.setExternalDownloaderMinSizeBytes(act, presetBytes[which]);
                        if (onChanged != null) onChanged.run();
                    } else {
                        showCustomMinSizeInputDialog(act, onChanged);
                    }
                })
                .setNegativeButton(loc20(lang,
                        "Cancel", "Отмена", "Скасувати", "Abbrechen", "Annuler",
                        "Cancelar", "Annulla", "Cancelar", "Anuluj", "İptal",
                        "Annuleren", "إلغاء", "रद्द करें", "キャンセル", "취소",
                        "取消", "Hủy", "Ghairi", "Batal", "لغو"), null)
                .show();
    }

    private static void showCustomMinSizeInputDialog(Activity act, Runnable onChanged) {
        final String lang = SBrowserXStrings.getAppLang();
        final boolean night = isBrowserNightMode(act);

        float density = act.getResources().getDisplayMetrics().density;
        int padH = Math.round(24 * density);
        int padTop = Math.round(16 * density);
        int padBot = Math.round(8 * density);
        int dp4 = Math.round(4 * density);
        int dp8 = Math.round(8 * density);
        int dp12 = Math.round(12 * density);
        int dp14 = Math.round(14 * density);
        int dp40 = Math.round(40 * density);
        int dp48 = Math.round(48 * density);

        int textPrimary = night ? 0xFFF3F4F6 : 0xFF111827;
        int textSecondary = night ? 0xFF9CA3AF : 0xFF6B7280;
        int inputBgColor = night ? 0xFF262A31 : 0xFFF3F4F6;
        int inputStrokeColor = night ? 0xFF3F4652 : 0xFFD1D5DB;
        int chipOffBgColor = night ? 0xFF262A31 : 0xFFEDEFF3;
        int chipOffTextColor = night ? 0xFFD1D5DB : 0xFF374151;
        int chipOnBgColor = 0xFF387AFF;
        int chipOnTextColor = 0xFFFFFFFF;

        android.widget.LinearLayout box = new android.widget.LinearLayout(act);
        box.setOrientation(android.widget.LinearLayout.VERTICAL);
        box.setPadding(padH, padTop, padH, padBot);

        android.widget.EditText input = new android.widget.EditText(act);
        input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        input.setSingleLine(true);
        input.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 16f);
        input.setTextColor(textPrimary);
        input.setHintTextColor(textSecondary);
        input.setHint(loc20(lang,
                "e.g. 2", "Например, 2", "Наприклад, 2", "z. B. 2", "ex. 2",
                "ej. 2", "es. 2", "ex. 2", "np. 2", "örn. 2",
                "bijv. 2", "مثال: 2", "उदा. 2", "例: 2", "예: 2",
                "例如 2", "vd. 2", "mf. 2", "mis. 2", "مثلاً 2"));
        input.setGravity(android.view.Gravity.CENTER_VERTICAL);
        input.setPadding(dp14, 0, dp14, 0);
        input.setMinHeight(dp48);
        android.graphics.drawable.GradientDrawable inputBg = new android.graphics.drawable.GradientDrawable();
        inputBg.setColor(inputBgColor);
        inputBg.setCornerRadius(dp12);
        inputBg.setStroke(Math.max(1, Math.round(density)), inputStrokeColor);
        input.setBackground(inputBg);
        android.widget.LinearLayout.LayoutParams inputLp = new android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.MATCH_PARENT, dp48);
        box.addView(input, inputLp);

        boolean cyrUnits = "ru".equalsIgnoreCase(lang) || "uk".equalsIgnoreCase(lang);
        String[] units = new String[]{
                cyrUnits ? "КБ" : "KB",
                cyrUnits ? "МБ" : "MB",
                cyrUnits ? "ГБ" : "GB"
        };
        final int[] selectedUnit = new int[]{1};
        long current = SBrowserXPrefs.getExternalDownloaderMinSizeBytes(act);
        if (current >= 1024L * 1024L * 1024L && current % (1024L * 1024L * 1024L) == 0L) {
            input.setText(String.valueOf(current / (1024L * 1024L * 1024L)));
            selectedUnit[0] = 2;
        } else if (current >= 1024L * 1024L && current % (1024L * 1024L) == 0L) {
            input.setText(String.valueOf(current / (1024L * 1024L)));
            selectedUnit[0] = 1;
        } else if (current >= 1024L) {
            input.setText(String.valueOf(current / 1024L));
            selectedUnit[0] = 0;
        } else {
            input.setText("1");
            selectedUnit[0] = 1;
        }
        try {
            input.setSelection(input.getText().length());
        } catch (Throwable ignored) {
        }

        android.widget.LinearLayout unitRow = new android.widget.LinearLayout(act);
        unitRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        android.widget.LinearLayout.LayoutParams unitRowLp = new android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT);
        unitRowLp.topMargin = dp12;

        final android.widget.TextView[] unitButtons = new android.widget.TextView[units.length];
        final Runnable refreshUnitButtons = () -> {
            for (int i = 0; i < unitButtons.length; i++) {
                boolean active = (i == selectedUnit[0]);
                android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
                bg.setColor(active ? chipOnBgColor : chipOffBgColor);
                bg.setCornerRadius(dp12);
                unitButtons[i].setBackground(bg);
                unitButtons[i].setTextColor(active ? chipOnTextColor : chipOffTextColor);
                unitButtons[i].setTypeface(null, active ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);
            }
        };

        for (int i = 0; i < units.length; i++) {
            final int idx = i;
            android.widget.TextView btn = new android.widget.TextView(act);
            btn.setText(units[i]);
            btn.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 14f);
            btn.setGravity(android.view.Gravity.CENTER);
            btn.setMinHeight(dp40);
            btn.setClickable(true);
            btn.setFocusable(true);
            btn.setOnClickListener(v -> {
                selectedUnit[0] = idx;
                refreshUnitButtons.run();
            });
            unitButtons[i] = btn;
            android.widget.LinearLayout.LayoutParams btnLp = new android.widget.LinearLayout.LayoutParams(
                    0, dp40, 1f);
            if (i > 0) btnLp.leftMargin = dp4;
            if (i < units.length - 1) btnLp.rightMargin = dp4;
            unitRow.addView(btn, btnLp);
        }
        refreshUnitButtons.run();
        box.addView(unitRow, unitRowLp);

        android.widget.TextView hint = new android.widget.TextView(act);
        hint.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 12f);
        hint.setTextColor(textSecondary);
        hint.setPadding(0, dp12, 0, dp4);
        hint.setText(loc20(lang,
                "0 = forward all files (including images). If size is unknown, images stay in browser.",
                "0 = передавать все файлы (включая картинки). Если сервер не сообщил размер, картинки качает браузер.",
                "0 = передавати всі файли (включно з картинками). Якщо розмір невідомий, картинки качає браузер.",
                "0 = alle Dateien weiterleiten (inkl. Bilder). Bei unbekannter Größe bleiben Bilder im Browser.",
                "0 = tout transférer (images incluses). Si la taille est inconnue, les images restent dans le navigateur.",
                "0 = enviar todos los archivos (incl. imágenes). Si el tamaño es desconocido, quedan en el navegador.",
                "0 = inoltra tutti i file (incl. immagini). Se la dimensione è sconosciuta, restano nel browser.",
                "0 = encaminhar todos os arquivos (incl. imagens). Se o tamanho for desconhecido, ficam no navegador.",
                "0 = przekazuj wszystkie pliki (ze zdjęciami). Przy nieznanym rozmiarze obrazy zostają w przeglądarce.",
                "0 = tüm dosyaları aktar (resimler dahil). Boyut bilinmiyorsa resimler tarayıcıda kalır.",
                "0 = alle bestanden doorsturen (incl. afbeeldingen). Bij onbekende grootte blijven afbeeldingen in browser.",
                "0 = تحويل كل الملفات (بما فيها الصور). إذا كان الحجم مجهولاً تبقى الصور في المتصفح.",
                "0 = सभी फ़ाइलें भेजें (छवियों सहित)। यदि आकार अज्ञात हो, तो छवियाँ ब्राउज़र में रहती हैं।",
                "0 = すべてのファイルを転送（画像含む）。サイズ不明の画像はブラウザに残ります。",
                "0 = 모든 파일 전달(이미지 포함). 크기를 알 수 없으면 이미지는 브라우저에 남습니다.",
                "0 = 转发所有文件（含图片）。若大小未知，图片留在浏览器中。",
                "0 = chuyển tiếp mọi tệp (gồm ảnh). Nếu không rõ kích thước, ảnh ở lại trình duyệt.",
                "0 = peleka faili zote (pamoja na picha). Ikiwa ukubwa haujulikani, picha hubaki kwenye kivinjari.",
                "0 = teruskan semua file (termasuk gambar). Jika ukuran tidak diketahui, gambar tetap di browser.",
                "0 = ارسال همه فایل‌ها (شامل تصاویر). اگر اندازه نامشخص باشد، تصاویر در مرورگر می‌مانند."));
        box.addView(hint);

        new android.app.AlertDialog.Builder(act)
                .setTitle(getExternalDownloaderMinSizeTitle())
                .setView(box)
                .setPositiveButton(loc20(lang,
                        "Save", "Сохранить", "Зберегти", "Speichern", "Enregistrer",
                        "Guardar", "Salva", "Salvar", "Zapisz", "Kaydet",
                        "Opslaan", "حفظ", "सहेजें", "保存", "저장",
                        "保存", "Lưu", "Hifadhi", "Simpan", "ذخیره"), (d, w) -> {
                    String raw = input.getText() != null ? input.getText().toString().trim() : "";
                    long num = 0L;
                    if (!raw.isEmpty()) {
                        try {
                            num = Long.parseLong(raw);
                        } catch (Throwable ignored) {
                            num = 0L;
                        }
                    }
                    int pos = selectedUnit[0];
                    long mult = (pos == 0) ? 1024L : (pos == 1 ? 1024L * 1024L : 1024L * 1024L * 1024L);
                    long bytes = (num <= 0L) ? 0L : (num > (SBrowserXPrefs.MAX_EXTERNAL_DOWNLOADER_MIN_SIZE_BYTES / mult)
                            ? SBrowserXPrefs.MAX_EXTERNAL_DOWNLOADER_MIN_SIZE_BYTES : num * mult);
                    SBrowserXPrefs.setExternalDownloaderMinSizeBytes(act, bytes);
                    if (onChanged != null) onChanged.run();
                })
                .setNegativeButton(loc20(lang,
                        "Cancel", "Отмена", "Скасувати", "Abbrechen", "Annuler",
                        "Cancelar", "Annulla", "Cancelar", "Anuluj", "İptal",
                        "Annuleren", "إلغاء", "रद्द करें", "キャンセル", "취소",
                        "取消", "Hủy", "Ghairi", "Batal", "لغو"), null)
                .show();
    }

    private static void bindNativeClick(Object pref, Runnable onClick) {
        try {
            Method setListener = null;
            for (Method m : pref.getClass().getMethods()) {
                if ("setOnPreferenceClickListener".equals(m.getName()) && m.getParameterTypes().length == 1) {
                    setListener = m;
                    break;
                }
            }
            if (setListener != null) {
                Class<?> iface = setListener.getParameterTypes()[0];
                Object proxy = Proxy.newProxyInstance(
                        iface.getClassLoader(),
                        new Class<?>[] { iface },
                        (p, method, args) -> {
                            if (onClick != null) onClick.run();
                            return Boolean.TRUE;
                        });
                setListener.invoke(pref, proxy);
            }
        } catch (Throwable t) {
            Log.w(TAG, "bindNativeClick failed", t);
        }
    }

    private static void bindNativeSwitch(
            Method findPref, Object fragment, String key,
            CharSequence title, String summary, boolean initialChecked,
            NativeSwitchCallback cb
    ) {
        try {
            Object pref = findPref.invoke(fragment, key);
            if (pref == null) return;
            pref.getClass().getMethod("setTitle", CharSequence.class).invoke(pref, title);
            pref.getClass().getMethod("setSummary", CharSequence.class).invoke(pref, summary);
            pref.getClass().getMethod("setChecked", boolean.class).invoke(pref, initialChecked);

            // R8-safe reflection: locate setOnPreferenceChangeListener(obfuscatedInterface)
            Method setListener = null;
            for (Method m : pref.getClass().getMethods()) {
                if ("setOnPreferenceChangeListener".equals(m.getName()) && m.getParameterTypes().length == 1) {
                    setListener = m;
                    break;
                }
            }
            if (setListener != null) {
                Class<?> iface = setListener.getParameterTypes()[0];
                Object proxy = Proxy.newProxyInstance(
                        iface.getClassLoader(),
                        new Class<?>[] { iface },
                        (p, method, args) -> {
                            if (args != null && args.length == 2 && args[1] instanceof Boolean) {
                                cb.onChanged((Boolean) args[1]);
                                return Boolean.TRUE;
                            }
                            return Boolean.TRUE;
                        });
                setListener.invoke(pref, proxy);
            }
        } catch (Throwable t) {
            Log.w(TAG, "bindNativeSwitch failed for " + key, t);
        }
    }

    private static void setNativePref(Method findPref, Object fragment, String key, String title, String summary) {
        try {
            Object pref = findPref.invoke(fragment, key);
            if (pref != null) {
                pref.getClass().getMethod("setTitle", CharSequence.class).invoke(pref, title);
                pref.getClass().getMethod("setSummary", CharSequence.class).invoke(pref, summary);
            }
        } catch (Throwable ignored) {}
    }

    public static String getExternalDownloaderSummary(Context ctx) {
        if (ctx == null || !SBrowserXPrefs.isExternalDownloaderEnabled(ctx)) {
            return SBrowserXStrings.get(SBrowserXStrings.BTN_DISABLE);
        }
        String pkg = SBrowserXPrefs.getExternalDownloaderPackage(ctx);
        if (pkg == null || pkg.isEmpty()) {
            return SBrowserXStrings.get(SBrowserXStrings.EXT_DL_CHOOSER);
        }
        try {
            android.content.pm.PackageManager pm = ctx.getPackageManager();
            CharSequence label = pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0));
            if (label != null && label.length() > 0) return label.toString();
        } catch (Throwable ignored) {}
        return pkg;
    }

    public static String[] getGoogleTranslateLangCodes() {
        if (!isGoogleTranslateEnabled()) return null;
        String[][] langs = SBrowserXGoogleTranslator.SUPPORTED_LANGUAGES;
        String[] out = new String[langs.length];
        for (int i = 0; i < langs.length; i++) {
            out[i] = langs[i][0];
        }
        return out;
    }

    public static String getGoogleTranslateTargetLangOrNull() {
        if (!isGoogleTranslateEnabled()) return null;
        Context ctx = SBrowserXPrefs.getAppContext();
        return ctx != null ? SBrowserXPrefs.getTranslateTargetLang(ctx) : "en";
    }

    public static void onTransBarTargetLangSelected(String code) {
        if (code == null || code.isEmpty() || "add_lang".equals(code)) return;
        try {
            Context ctx = SBrowserXPrefs.getAppContext();
            if (ctx != null && SBrowserXPrefs.isGoogleTranslateEnabled(ctx)) {
                SBrowserXPrefs.setTranslateTargetLang(ctx, code);
            }
        } catch (Throwable ignored) {}
    }

    public static boolean openNativeExtensionsActivity(Context context) {
        if (context == null) return false;
        try {
            Intent intent = new Intent(context, SBrowserXExtensionsActivity.class);
            Activity main = sMainActivityRef.get();
            if (main != null) {
                try {
                    Class<?> mim = Class.forName("com.sec.android.app.sbrowser.multi_instance.MultiInstanceManager");
                    Object inst = mim.getMethod("getInstance").invoke(null);
                    String id = (String) mim.getMethod("getMainActivityId", Activity.class).invoke(inst, main);
                    if (id != null) intent.putExtra("SBrowserMainActivityContextId", id);
                } catch (Throwable ignored) {}
            }
            if (!(context instanceof Activity)) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            context.startActivity(intent);
            return true;
        } catch (Throwable t) {
            Log.e(TAG, "openNativeExtensionsActivity failed", t);
            return false;
        }
    }

    public static String resolveTransLangDisplayName(Object service, String code) {
        if (code == null || code.isEmpty()) return "";
        if (isGoogleTranslateEnabled()) {
            // TransBarLangListHandler.getDisplayName() expects a BCP-47 locale tag (e.g. "ru", "en", "zh-CN"),
            // NOT a pre-translated display name!
            return code.replace('_', '-');
        }
        if (service != null) {
            try {
                Field f = service.getClass().getDeclaredField("mSupportLangMap");
                f.setAccessible(true);
                Object map = f.get(service);
                if (map instanceof java.util.Map) {
                    Object val = ((java.util.Map<?, ?>) map).get(code);
                    if (val instanceof String) return (String) val;
                }
            } catch (Throwable ignored) {}
        }
        return code;
    }

    public static boolean isStartPageOmniboxUrl(String url) {
        if (url == null) return false;
        String trimmed = url.trim();
        return SBrowserXStartPageServer.isStartPageUrl(trimmed)
                || "127.0.0.1".equals(trimmed)
                || trimmed.startsWith("127.0.0.1:")
                || trimmed.startsWith("http://127.0.0.1:")
                || trimmed.startsWith("https://127.0.0.1:");
    }

    private static android.graphics.Bitmap extractLiveTabFavicon(Object tab) {
        if (tab == null) return null;
        try {
            Object bmp = tab.getClass().getMethod("getFavicon").invoke(tab);
            if (bmp instanceof android.graphics.Bitmap) {
                android.graphics.Bitmap b = (android.graphics.Bitmap) bmp;
                if (!b.isRecycled() && (b.getWidth() > 16 || b.getHeight() > 16)) return b;
            }
        } catch (Throwable ignored) {}
        try {
            Object terrace = tab.getClass().getMethod("getTerrace").invoke(tab);
            if (terrace != null) {
                Object bmp = terrace.getClass().getMethod("getFavicon").invoke(terrace);
                if (bmp instanceof android.graphics.Bitmap) {
                    android.graphics.Bitmap b = (android.graphics.Bitmap) bmp;
                    if (!b.isRecycled() && (b.getWidth() > 16 || b.getHeight() > 16)) return b;
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }

    /**
     * Override AddToMenu.canAddToQuickAccess() when SBrowserX Start Page is enabled.
     * Returns 1 (force true), 0 (force false), or -1 (fall through to stock Quick Access).
     */
    /**
     * Override SBrowserViewModel.canAddQuickAccess(url) result inside AddToMenu.getAddToAvailable()
     * so any http/https page can be added to the SBrowserX Start Page even when stock Quick Access rejects it.
     */
    public static boolean overrideCanAddQuickAccessForUrl(String url, boolean stockResult) {
        try {
            Context ctx = SBrowserXPrefs.getAppContext();
            Activity act = sMainActivityRef.get();
            if (ctx == null && act != null) ctx = act.getApplicationContext();
            if (ctx == null || !SBrowserXPrefs.isStartPageEnabled(ctx)) {
                return stockResult;
            }
            if (url == null) return false;
            String trimmed = url.trim();
            if (trimmed.isEmpty()
                    || SBrowserXStartPageServer.isStartPageUrl(trimmed)
                    || trimmed.startsWith("about:")
                    || trimmed.startsWith("internet-native://")
                    || trimmed.startsWith("chrome-native://")) {
                return false;
            }
            if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
                if (!stockResult) {
                    android.util.Log.i("SBrowserXAddTo", "overrideCanAddQuickAccessForUrl: allow url=" + trimmed);
                }
                return true;
            }
            return stockResult;
        } catch (Throwable ignored) {
            return stockResult;
        }
    }

    public static int overrideCanAddToQuickAccess(Object addToMenu) {
        try {
            Context ctx = SBrowserXPrefs.getAppContext();
            Activity act = sMainActivityRef.get();
            if (ctx == null && act != null) ctx = act.getApplicationContext();
            if (ctx == null || !SBrowserXPrefs.isStartPageEnabled(ctx)) {
                return -1;
            }
            if (addToMenu == null) return -1;
            Method getTab = addToMenu.getClass().getDeclaredMethod("getCurrentTab");
            getTab.setAccessible(true);
            Object tab = getTab.invoke(addToMenu);
            if (tab == null) return 0;
            String url = null;
            Object u = tab.getClass().getMethod("getUrl").invoke(tab);
            if (u instanceof String) url = ((String) u).trim();
            if (url == null || url.isEmpty()
                    || SBrowserXStartPageServer.isStartPageUrl(url)
                    || url.startsWith("about:")
                    || url.startsWith("internet-native://")
                    || url.startsWith("chrome-native://")) {
                return 0;
            }
            int res = (url.startsWith("http://") || url.startsWith("https://")) ? 1 : 0;
            android.util.Log.i("SBrowserXAddTo", "overrideCanAddToQuickAccess url=" + url + " -> " + res);
            return res;
        } catch (Throwable ignored) {
            return -1;
        }
    }

    public static boolean tryAddCurrentPageToStartPage(Object addToMenu) {
        try {
            Context ctx = SBrowserXPrefs.getAppContext();
            Activity act = sMainActivityRef.get();
            if (ctx == null && act != null) ctx = act.getApplicationContext();
            if (ctx == null || !SBrowserXPrefs.isStartPageEnabled(ctx)) {
                return false;
            }
            if (addToMenu == null) return false;
            Method getTab = addToMenu.getClass().getDeclaredMethod("getCurrentTab");
            getTab.setAccessible(true);
            Object tab = getTab.invoke(addToMenu);
            if (tab == null) return true;

            String url = null;
            String title = null;
            try {
                Object u = tab.getClass().getMethod("getUrl").invoke(tab);
                if (u instanceof String) url = ((String) u).trim();
            } catch (Throwable ignored) {}
            try {
                Object t = tab.getClass().getMethod("getTitle").invoke(tab);
                if (t instanceof String) title = ((String) t).trim();
            } catch (Throwable ignored) {}

            if (url == null || url.isEmpty()
                    || SBrowserXStartPageServer.isStartPageUrl(url)
                    || url.startsWith("about:")
                    || url.startsWith("internet-native://")
                    || url.startsWith("chrome-native://")) {
                return true;
            }

            if (title == null || title.isEmpty()) {
                try {
                    String host = android.net.Uri.parse(url).getHost();
                    if (host != null && !host.isEmpty()) {
                        title = host.startsWith("www.") ? host.substring(4) : host;
                    }
                } catch (Throwable ignored) {}
            }
            if (title == null || title.isEmpty()) title = url;

            String raw = SBrowserXPrefs.getStartPageShortcutsJson(ctx);
            org.json.JSONArray arr;
            try {
                arr = new org.json.JSONArray(raw != null ? raw : "[]");
            } catch (Throwable t) {
                arr = new org.json.JSONArray();
            }

            String normTarget = url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
            boolean exists = false;
            for (int i = 0; i < arr.length(); i++) {
                org.json.JSONObject obj = arr.optJSONObject(i);
                if (obj == null) continue;
                String existing = obj.optString("url", "").trim();
                String normEx = existing.endsWith("/") ? existing.substring(0, existing.length() - 1) : existing;
                if (normTarget.equalsIgnoreCase(normEx)) {
                    exists = true;
                    break;
                }
            }

            // Capture live tab favicon bitmap right away (works even behind Akamai/Cloudflare)
            try {
                android.graphics.Bitmap tabFav = extractLiveTabFavicon(tab);
                if (tabFav != null && SBrowserXStartPageServer.saveFaviconBitmapForUrl(ctx, url, tabFav)) {
                    String host = android.net.Uri.parse(url).getHost();
                    if (host != null && !host.isEmpty()) {
                        SBrowserXNativeStartPageView.invalidateFaviconHost(host);
                    }
                }
            } catch (Throwable ignored) {}

            if (!exists) {
                org.json.JSONObject item = new org.json.JSONObject();
                item.put("title", title);
                item.put("url", url);
                arr.put(item);
                SBrowserXPrefs.setStartPageShortcutsJson(ctx, arr.toString());
                SBrowserXNativeStartPageView.refreshAllAttachedViews();
            }

            final Context toastCtx = act != null ? act : ctx;
            final boolean alreadyExists = exists;
            final String scLang = SBrowserXStrings.getAppLang();
            final String msg = alreadyExists
                    ? loc20(scLang,
                            "Shortcut is already on your Start Page.",
                            "Ярлык уже добавлен на стартовую страницу.",
                            "Ярлик уже додано на стартову сторінку.",
                            "Verknüpfung ist bereits auf der Startseite.",
                            "Le raccourci est déjà sur la page d'accueil.",
                            "El acceso directo ya está en la página de inicio.",
                            "La scorciatoia è già nella pagina iniziale.",
                            "O atalho já está na página inicial.",
                            "Skrót jest już na stronie startowej.",
                            "Kısayol zaten başlangıç sayfasında.",
                            "Snelkoppeling staat al op de startpagina.",
                            "الاختصار موجود بالفعل في صفحة البداية.",
                            "शॉर्टकट पहले से आपके स्टार्ट पेज पर है।",
                            "ショートカットは既にスタートページにあります。",
                            "바로가기가 이미 시작 페이지에 있습니다.",
                            "快捷方式已在起始页上。",
                            "Lối tắt đã có trên trang bắt đầu.",
                            "Njia ya mkato tayari ipo kwenye ukurasa wa mwanzo.",
                            "Pintasan sudah ada di halaman awal.",
                            "میان‌بر از قبل در صفحه شروع است.")
                    : loc20(scLang,
                            "Quick access shortcut saved.",
                            "Ярлык быстрого доступа сохранён.",
                            "Ярлик швидкого доступу збережено.",
                            "Schnellzugriffs-Verknüpfung gespeichert.",
                            "Raccourci d'accès rapide enregistré.",
                            "Acceso directo guardado.",
                            "Scorciatoia di accesso rapido salvata.",
                            "Atalho de acesso rápido salvo.",
                            "Zapisano skrót szybkiego dostępu.",
                            "Hızlı erişim kısayolu kaydedildi.",
                            "Snelkoppeling opgeslagen.",
                            "تم حفظ اختصار الوصول السريع.",
                            "त्वरित पहुँच शॉर्टकट सहेजा गया।",
                            "クイックアクセスショートカットを保存しました。",
                            "빠른 실행 바로가기가 저장되었습니다.",
                            "已保存快速访问快捷方式。",
                            "Đã lưu lối tắt truy cập nhanh.",
                            "Njia ya mkato ya ufikiaji wa haraka imehifadhiwa.",
                            "Pintasan akses cepat disimpan.",
                            "میان‌بر دسترسی سریع ذخیره شد.");
            new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                try {
                    android.widget.Toast.makeText(toastCtx, msg, android.widget.Toast.LENGTH_SHORT).show();
                } catch (Throwable ignored) {}
            });
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean isNativeNewTabUrl(String url) {
        if (url == null) return false;
        String t = url.trim().toLowerCase(java.util.Locale.US);
        return t.startsWith("internet-native://");
    }

    public static boolean shouldForceBlankOmnibox(String url, boolean origForceBlank) {
        return origForceBlank || isStartPageOmniboxUrl(url) || isNativeNewTabUrl(url);
    }

    private static volatile long sAllowStartPagePreviewUntilMs;
    private static volatile long sLastAutoRedirectMs;
    private static volatile String sPendingHomepageNavUrl;
    private static volatile boolean sPendingNavOnlyFromQuickAccess;
    private static volatile boolean sPendingNavOnlyFromStartPage;
    private static volatile boolean sPendingCleanStartTab;

    public static String filterHomepageRadioSummary(Object pref, String summary) {
        if (pref == null) return summary;
        try {
            Context ctx = SBrowserXPrefs.getAppContext();
            if (ctx != null && !SBrowserXPrefs.isStartPageEnabled(ctx)) return summary;
            Object key = pref.getClass().getMethod("getKey").invoke(pref);
            if ("quick_access".equals(key)) {
                return SBrowserXStrings.get(SBrowserXStrings.SP_SUMMARY);
            }
        } catch (Throwable ignored) {}
        return summary;
    }

    public static boolean tryOpenStartPageSettingsFromDialog(Object fragment) {
        try {
            Context ctx = SBrowserXPrefs.getAppContext();
            if (ctx == null && fragment != null) {
                ctx = (Context) fragment.getClass().getMethod("getContext").invoke(fragment);
            }
            if (ctx == null || !SBrowserXPrefs.isStartPageEnabled(ctx)) return false;
            Intent intent = new Intent(ctx, dev.vortexnode.sbrowserx.extension.settings.SBrowserXStartPageSettingsActivity.class);
            if (!(ctx instanceof Activity)) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            ctx.startActivity(intent);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean isTabQuickAccessOrNewTab(Object tab) {
        if (tab == null) return false;
        try {
            Method isQa = sTabIsNewQuickAccess;
            if (isQa == null || !isQa.getDeclaringClass().isInstance(tab)) {
                isQa = tab.getClass().getMethod("isNewQuickAccessPage");
                sTabIsNewQuickAccess = isQa;
            }
            if (Boolean.TRUE.equals(isQa.invoke(tab))) return true;
        } catch (Throwable ignored) {}
        try {
            Object nat = tab.getClass().getMethod("isNativePage").invoke(tab);
            if (Boolean.TRUE.equals(nat)) return true;
        } catch (Throwable ignored) {}
        try {
            Method getUrl = sTabGetUrl;
            if (getUrl == null || !getUrl.getDeclaringClass().isInstance(tab)) {
                getUrl = tab.getClass().getMethod("getUrl");
                sTabGetUrl = getUrl;
            }
            Object uObj = getUrl.invoke(tab);
            if (uObj instanceof String) {
                String u = ((String) uObj).trim();
                if (u.isEmpty() || u.startsWith("internet-native://") || "about:blank".equalsIgnoreCase(u)) {
                    return true;
                }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    private static void consumePendingHomepageNavigation(final Activity act) {
        if (act == null || act.isFinishing() || act.isDestroyed()) return;
        sPendingHomepageNavUrl = null;
        sPendingNavOnlyFromQuickAccess = false;
        sPendingNavOnlyFromStartPage = false;

        android.view.View decor = act.getWindow() != null ? act.getWindow().getDecorView() : null;
        Runnable task = () -> {
            try {
                if (act.isFinishing() || act.isDestroyed()) return;
                Context ctx = act.getApplicationContext();
                boolean spEnabled = SBrowserXPrefs.isStartPageEnabled(ctx);
                if (spEnabled) {
                    SBrowserXStartPageServer.ensureStarted(ctx);
                    if (!SBrowserXPrefs.isStartPageDefaultApplied(ctx)) {
                        SBrowserXPrefs.markStartPageDefaultApplied(ctx);
                        applyStartPageHomepageSetting(ctx, true);
                    }
                }
                Method getTab = sActGetCurrentTab;
                if (getTab == null || !getTab.getDeclaringClass().isInstance(act)) {
                    getTab = act.getClass().getMethod("getCurrentTab");
                    sActGetCurrentTab = getTab;
                }
                Object tab = getTab.invoke(act);
                if (tab == null) return;
                Method getUrl = sTabGetUrl;
                if (getUrl == null || !getUrl.getDeclaringClass().isInstance(tab)) {
                    getUrl = tab.getClass().getMethod("getUrl");
                    sTabGetUrl = getUrl;
                }
                Object curUrlObj = getUrl.invoke(tab);
                String curUrl = curUrlObj instanceof String ? ((String) curUrlObj).trim() : "";

                // Native Start Page lives directly inside QuickAccessPageView (internet-native://newtab/).
                // Migrate any legacy 127.0.0.1 Start Page tabs cleanly to internet-native://newtab/.
                if (!isCompactLayoutActive() || !isNativeNewTabUrl(curUrl)) {
                    syncStartPageWindowBackdrop(false);
                } else {
                    syncStartPageWindowBackdrop(true);
                }
                if (isStartPageOmniboxUrl(curUrl)) {
                    tab.getClass().getMethod("loadUrl", String.class).invoke(tab, "internet-native://newtab/");
                }
            } catch (Throwable t) {
                Log.w(TAG, "consumePendingHomepageNavigation failed", t);
            }
        };
        if (decor != null) {
            decor.postDelayed(task, 180L);
        } else {
            act.runOnUiThread(task);
        }
    }

    public static void onReadyToCreateTabStart(Object mainViewTabManager, String initialLaunchUrl, Intent intent) {
        sPendingCleanStartTab = false;
        if (mainViewTabManager == null) return;
        try {
            if (initialLaunchUrl != null && !initialLaunchUrl.trim().isEmpty()) return;
            if (intent != null) {
                if (Intent.ACTION_VIEW.equals(intent.getAction()) && intent.getData() != null) return;
                try {
                    Method isTearing = mainViewTabManager.getClass().getDeclaredMethod("isTabTearingIntent", Intent.class);
                    isTearing.setAccessible(true);
                    if (Boolean.TRUE.equals(isTearing.invoke(mainViewTabManager, intent))) return;
                } catch (Throwable ignored) {}
            }
            Field fCtx = mainViewTabManager.getClass().getDeclaredField("mContext");
            fCtx.setAccessible(true);
            Object ctxObj = fCtx.get(mainViewTabManager);
            if (!(ctxObj instanceof Context)) return;
            Context ctx = (Context) ctxObj;
            if (!"clean_start_page".equals(SBrowserXPrefs.getStartPageStartupMode(ctx))) return;

            try {
                Field fAct = mainViewTabManager.getClass().getDeclaredField("mActivity");
                fAct.setAccessible(true);
                Object actObj = fAct.get(mainViewTabManager);
                if (actObj instanceof Activity) {
                    Class<?> mimCls = Class.forName(
                            "com.sec.android.app.sbrowser.multi_instance.MultiInstanceManager",
                            false,
                            mainViewTabManager.getClass().getClassLoader());
                    Object mim = mimCls.getMethod("getInstance").invoke(null);
                    if (mim != null) {
                        Object rec = mimCls.getMethod("isRecreating", Activity.class).invoke(mim, actObj);
                        if (Boolean.TRUE.equals(rec)) return;
                    }
                }
            } catch (Throwable ignored) {}

            try {
                Method isSecret = mainViewTabManager.getClass().getDeclaredMethod("isSecretModeEnabled");
                isSecret.setAccessible(true);
                if (Boolean.TRUE.equals(isSecret.invoke(mainViewTabManager))) return;
            } catch (Throwable ignored) {}

            sPendingCleanStartTab = true;
        } catch (Throwable t) {
            sPendingCleanStartTab = false;
            Log.w(TAG, "onReadyToCreateTabStart failed", t);
        }
    }

    public static boolean shouldHideStockQuickAccessInSearchWindow() {
        try {
            Context ctx = SBrowserXPrefs.getAppContext();
            return ctx != null && SBrowserXPrefs.isStartPageEnabled(ctx);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static final String TAG_SBX_ADDR_SHORTCUTS = "sbrowserx_addr_bar_shortcuts_panel";
    private static final java.util.WeakHashMap<View, Boolean> sSearchWindowLayoutHooked =
            new java.util.WeakHashMap<>();
    private static final java.util.concurrent.ExecutorService sAddrScExecutor =
            java.util.concurrent.Executors.newCachedThreadPool();

    public static boolean adjustSearchWindowVisibility(boolean visible) {
        if (visible) return true;
        try {
            Context ctx = SBrowserXPrefs.getAppContext();
            if (!shouldShowAddressBarShortcuts(ctx)) return false;
            String rawJson = SBrowserXPrefs.getStartPageShortcutsJson(ctx);
            if (rawJson == null || rawJson.isEmpty()) return false;
            org.json.JSONArray arr = new org.json.JSONArray(rawJson);
            return arr.length() > 0;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean shouldShowAddressBarShortcuts(Context ctx) {
        if (ctx == null) return false;
        return SBrowserXPrefs.isStartPageEnabled(ctx)
                && SBrowserXPrefs.isStartPageAddressBarShortcutsEnabled(ctx);
    }

    public static boolean hasSearchWindowItems(Object searchWindowView) {
        if (searchWindowView == null) return false;
        try {
            if (searchWindowView instanceof View) {
                View panel = ((View) searchWindowView).findViewWithTag(TAG_SBX_ADDR_SHORTCUTS);
                if (panel != null && panel.getVisibility() == View.VISIBLE) {
                    return true;
                }
            }
            Field bindingField = searchWindowView.getClass().getDeclaredField("mBinding");
            bindingField.setAccessible(true);
            Object binding = bindingField.get(searchWindowView);
            if (binding != null) {
                Field contentsField = binding.getClass().getField("contents");
                Object rv = contentsField.get(binding);
                if (rv != null) {
                    Object adapter = rv.getClass().getMethod("getAdapter").invoke(rv);
                    if (adapter != null) {
                        Object cnt = adapter.getClass().getMethod("getItemCount").invoke(adapter);
                        if (cnt instanceof Integer && ((Integer) cnt) > 0) {
                            return true;
                        }
                    }
                }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    public static void onSearchWindowAdapterChanged(Object searchWindowView, Integer type) {
        if (!(searchWindowView instanceof View)) return;
        final View rootView = (View) searchWindowView;
        final int tagAutofillDisabled = 0x7F0B9921;
        if (!Boolean.TRUE.equals(rootView.getTag(tagAutofillDisabled))) {
            disableAutofillTree(rootView);
            rootView.setTag(tagAutofillDisabled, Boolean.TRUE);
        }
        rootView.post(() -> {
            applySearchWindowShortcutsUi(searchWindowView, rootView, type);
        });
    }

    private static boolean isSearchWindowToolbarAtBottom(Context ctx) {
        try {
            Class<?> cls = Class.forName("com.sec.android.app.sbrowser.common.device.DeviceLayoutUtil");
            Object res = cls.getMethod("isToolbarAtBottom", Context.class).invoke(null, ctx);
            if (res instanceof Boolean) return (Boolean) res;
        } catch (Throwable ignored) {}
        return false;
    }

    private static void ensureSearchWindowLivePositionSync(Object searchWindowView, View rootView) {
        if (sSearchWindowLayoutHooked.containsKey(rootView)) return;
        sSearchWindowLayoutHooked.put(rootView, Boolean.TRUE);
        final java.lang.ref.WeakReference<Object> swRef = new java.lang.ref.WeakReference<>(searchWindowView);
        final java.lang.ref.WeakReference<View> rvRef = new java.lang.ref.WeakReference<>(rootView);
        final int[] lastState = new int[]{Integer.MIN_VALUE, Integer.MIN_VALUE};
        final int[] loc = new int[2];

        Field cachedAnchorField = null;
        Method cachedUpdateMethod = null;
        try {
            cachedAnchorField = searchWindowView.getClass().getDeclaredField("mAnchorView");
            cachedAnchorField.setAccessible(true);
            cachedUpdateMethod = searchWindowView.getClass().getMethod("updatePopupPosition");
        } catch (Throwable ignored) {}
        final Field anchorFieldFinal = cachedAnchorField;
        final Method updateMethodFinal = cachedUpdateMethod;

        rootView.getViewTreeObserver().addOnGlobalLayoutListener(() -> {
            try {
                Object sw = swRef.get();
                View rv = rvRef.get();
                if (sw == null || rv == null || !rv.isAttachedToWindow()) return;
                if (anchorFieldFinal == null || updateMethodFinal == null) return;

                View card = rv.findViewWithTag(TAG_SBX_ADDR_SHORTCUTS);
                if (card == null || card.getVisibility() != View.VISIBLE) return;

                Object anchorObj = anchorFieldFinal.get(sw);
                if (!(anchorObj instanceof View)) return;
                ((View) anchorObj).getLocationInWindow(loc);
                int anchorY = loc[1];
                int parentH = (rv.getParent() instanceof View) ? ((View) rv.getParent()).getHeight() : 0;

                if (anchorY != lastState[0] || parentH != lastState[1]) {
                    lastState[0] = anchorY;
                    lastState[1] = parentH;
                    updateMethodFinal.invoke(sw);
                }
            } catch (Throwable ignored) {}
        });
    }

    private static void applySearchWindowShortcutsUi(Object searchWindowView, View rootView, Integer type) {
        try {
            if (!(rootView instanceof ViewGroup)) return;
            ViewGroup hostFrame = (ViewGroup) rootView;
            Context ctx = rootView.getContext();
            Field bindingField = searchWindowView.getClass().getDeclaredField("mBinding");
            bindingField.setAccessible(true);
            Object binding = bindingField.get(searchWindowView);
            if (binding == null) return;

            ViewGroup innerLayout = (ViewGroup) binding.getClass().getField("innerLayout").get(binding);
            View contentsRv = (View) binding.getClass().getField("contents").get(binding);
            if (innerLayout == null) return;

            View existing = hostFrame.findViewWithTag(TAG_SBX_ADDR_SHORTCUTS);
            boolean isTypingSuggestions = (type != null && type == 2);

            if (!shouldShowAddressBarShortcuts(ctx) || isTypingSuggestions) {
                if (existing != null) existing.setVisibility(View.GONE);
                innerLayout.setVisibility(View.VISIBLE);
                if (contentsRv != null) contentsRv.setVisibility(View.VISIBLE);
                try {
                    searchWindowView.getClass().getMethod("updatePopupPosition").invoke(searchWindowView);
                } catch (Throwable ignored) {}
                return;
            }

            String rawJson = SBrowserXPrefs.getStartPageShortcutsJson(ctx);
            org.json.JSONArray arr = (rawJson != null && !rawJson.isEmpty())
                    ? new org.json.JSONArray(rawJson) : new org.json.JSONArray();
            if (arr.length() == 0) {
                if (existing != null) existing.setVisibility(View.GONE);
                innerLayout.setVisibility(View.VISIBLE);
                if (contentsRv != null) contentsRv.setVisibility(View.VISIBLE);
                return;
            }

            if (existing != null) {
                hostFrame.removeView(existing);
            }

            float dp = ctx.getResources().getDisplayMetrics().density;
            boolean night = isBrowserNightMode(ctx);
            boolean amoled = night && isAmoledBlackEnabled();
            int cardBg = amoled ? 0xFF000000 : (night ? 0xFF1F1F23 : 0xFFF7F7FA);
            int tileBg = amoled ? 0xFF161618 : (night ? 0xFF2B2B30 : 0xFFFFFFFF);
            int textColor = night ? 0xFFEAEAEA : 0xFF1C1C1E;
            int strokeColor = night ? 0x26FFFFFF : 0x18000000;

            boolean toolbarAtBottom = isSearchWindowToolbarAtBottom(ctx);
            int topMarginPx = (int) (8 * dp);
            if (toolbarAtBottom) {
                int statusBarH = 0;
                int resId = ctx.getResources().getIdentifier("status_bar_height", "dimen", "android");
                if (resId > 0) statusBarH = ctx.getResources().getDimensionPixelSize(resId);
                if (statusBarH <= 0) statusBarH = (int) (32 * dp);
                topMarginPx = statusBarH + (int) (12 * dp);
            }

            android.widget.ScrollView scroll = new android.widget.ScrollView(ctx);
            scroll.setTag(TAG_SBX_ADDR_SHORTCUTS);
            scroll.setVerticalScrollBarEnabled(false);
            android.widget.FrameLayout.LayoutParams sLp = new android.widget.FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    android.view.Gravity.TOP | android.view.Gravity.CENTER_HORIZONTAL);
            int mH = (int) (12 * dp);
            int mB = (int) (8 * dp);
            sLp.setMargins(mH, topMarginPx, mH, mB);
            scroll.setLayoutParams(sLp);

            android.graphics.drawable.GradientDrawable cardShape = new android.graphics.drawable.GradientDrawable();
            cardShape.setColor(cardBg);
            cardShape.setCornerRadius(22f * dp);
            cardShape.setStroke((int) Math.max(1, dp), strokeColor);
            scroll.setBackground(cardShape);
            scroll.setElevation(4f * dp);

            int cols = SBrowserXPrefs.getStartPageGridColumns(ctx) == 5 ? 5 : 4;
            android.widget.GridLayout grid = new android.widget.GridLayout(ctx);
            grid.setColumnCount(cols);
            int pad = (int) (12 * dp);
            grid.setPadding(pad, pad, pad, pad);
            scroll.addView(grid, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            int iconBoxPx = (int) (46 * dp);
            int innerIconPx = (int) (26 * dp);
            android.os.Handler mainH = new android.os.Handler(android.os.Looper.getMainLooper());
            Context appCtx = ctx.getApplicationContext();

            java.util.List<org.json.JSONObject> flatItems = new java.util.ArrayList<>();
            for (int i = 0; i < arr.length(); i++) {
                org.json.JSONObject it = arr.optJSONObject(i);
                if (it == null) continue;
                if ("folder".equals(it.optString("type", ""))) {
                    org.json.JSONArray sub = it.optJSONArray("items");
                    if (sub != null) {
                        for (int j = 0; j < sub.length(); j++) {
                            org.json.JSONObject ch = sub.optJSONObject(j);
                            if (ch != null && !ch.optString("url", "").isEmpty()) flatItems.add(ch);
                        }
                    }
                } else if (!it.optString("url", "").isEmpty()) {
                    flatItems.add(it);
                }
            }
            for (int i = 0; i < flatItems.size(); i++) {
                org.json.JSONObject item = flatItems.get(i);
                String title = item.optString("title", "");
                String url = item.optString("url", "");
                if (url.isEmpty()) continue;

                String host = "";
                try {
                    String normalized = url.contains("://") ? url : ("https://" + url);
                    host = android.net.Uri.parse(normalized).getHost();
                    if (host == null) host = "";
                } catch (Throwable ignored) {}
                if (title.isEmpty()) title = host.isEmpty() ? url : host;

                android.widget.LinearLayout cell = new android.widget.LinearLayout(ctx);
                cell.setOrientation(android.widget.LinearLayout.VERTICAL);
                cell.setGravity(android.view.Gravity.CENTER_HORIZONTAL);
                int cPadV = (int) (6 * dp);
                int cPadH = (int) (4 * dp);
                cell.setPadding(cPadH, cPadV, cPadH, cPadV);

                android.widget.GridLayout.LayoutParams gLp = new android.widget.GridLayout.LayoutParams();
                gLp.width = 0;
                gLp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                gLp.columnSpec = android.widget.GridLayout.spec(android.widget.GridLayout.UNDEFINED, 1f);
                cell.setLayoutParams(gLp);

                android.widget.FrameLayout iconBox = new android.widget.FrameLayout(ctx);
                android.graphics.drawable.GradientDrawable tileShape = new android.graphics.drawable.GradientDrawable();
                tileShape.setColor(tileBg);
                tileShape.setCornerRadius(14f * dp);
                tileShape.setStroke((int) Math.max(1, dp * 0.7f), strokeColor);
                iconBox.setBackground(tileShape);
                cell.addView(iconBox, new android.widget.LinearLayout.LayoutParams(iconBoxPx, iconBoxPx));

                TextView fallbackTv = new TextView(ctx);
                fallbackTv.setText(title.substring(0, 1).toUpperCase(java.util.Locale.ROOT));
                fallbackTv.setTextSize(18f);
                fallbackTv.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
                fallbackTv.setTextColor(textColor);
                fallbackTv.setGravity(android.view.Gravity.CENTER);
                iconBox.addView(fallbackTv, new android.widget.FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

                android.widget.ImageView iconIv = new android.widget.ImageView(ctx);
                iconIv.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
                iconIv.setOutlineProvider(new android.view.ViewOutlineProvider() {
                    @Override
                    public void getOutline(View view, android.graphics.Outline outline) {
                        int w = view.getWidth();
                        int h = view.getHeight();
                        if (w > 0 && h > 0) {
                            outline.setRoundRect(0, 0, w, h, Math.min(w, h) * 0.28f);
                        }
                    }
                });
                iconIv.setClipToOutline(true);
                iconIv.setVisibility(View.GONE);
                iconBox.addView(iconIv, new android.widget.FrameLayout.LayoutParams(
                        innerIconPx, innerIconPx, android.view.Gravity.CENTER));

                if (!host.isEmpty()) {
                    final String fHost = host;
                    sAddrScExecutor.execute(() -> {
                        try {
                            byte[] bytes = SBrowserXStartPageServer.loadOrFetchFaviconPublic(appCtx, fHost);
                            if (bytes != null && bytes.length > 32) {
                                android.graphics.Bitmap bmp = android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
                                if (bmp != null) {
                                    mainH.post(() -> {
                                        iconIv.setImageBitmap(bmp);
                                        iconIv.setVisibility(View.VISIBLE);
                                        fallbackTv.setVisibility(View.GONE);
                                    });
                                }
                            }
                        } catch (Throwable ignored) {}
                    });
                }

                TextView label = new TextView(ctx);
                label.setText(title);
                label.setTextSize(11.5f);
                label.setTextColor(textColor);
                label.setGravity(android.view.Gravity.CENTER_HORIZONTAL);
                label.setMaxLines(2);
                label.setEllipsize(android.text.TextUtils.TruncateAt.END);
                android.widget.LinearLayout.LayoutParams lLp = new android.widget.LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lLp.topMargin = (int) (5 * dp);
                cell.addView(label, lLp);

                final String targetUrl = url.contains("://") ? url : ("https://" + url);
                cell.setOnClickListener(v -> {
                    try {
                        android.view.inputmethod.InputMethodManager imm =
                                (android.view.inputmethod.InputMethodManager) ctx.getSystemService(Context.INPUT_METHOD_SERVICE);
                        if (imm != null) imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
                    } catch (Throwable ignored) {}
                    try {
                        Field vmField = searchWindowView.getClass().getDeclaredField("mSearchWindowViewModel");
                        vmField.setAccessible(true);
                        Object vm = vmField.get(searchWindowView);
                        if (vm != null) {
                            vm.getClass().getMethod("onDismissRequested").invoke(vm);
                        }
                    } catch (Throwable ignored) {}
                    try {
                        searchWindowView.getClass().getMethod("dismiss").invoke(searchWindowView);
                    } catch (Throwable ignored) {}
                    try {
                        Context actCtx = ctx;
                        while (actCtx instanceof android.content.ContextWrapper && !(actCtx instanceof android.app.Activity)) {
                            actCtx = ((android.content.ContextWrapper) actCtx).getBaseContext();
                        }
                        if (actCtx instanceof android.app.Activity) {
                            Object tab = actCtx.getClass().getMethod("getCurrentTab").invoke(actCtx);
                            if (tab != null) {
                                tab.getClass().getMethod("loadUrl", String.class).invoke(tab, targetUrl);
                                return;
                            }
                        }
                    } catch (Throwable ignored) {}
                    openInternalUrl(ctx, targetUrl);
                });

                grid.addView(cell);
            }

            innerLayout.setVisibility(View.GONE);
            hostFrame.addView(scroll);
            ensureSearchWindowLivePositionSync(searchWindowView, rootView);
            try {
                searchWindowView.getClass().getMethod("updatePopupPosition").invoke(searchWindowView);
            } catch (Throwable ignored) {}
            rootView.postDelayed(() -> {
                try {
                    if (scroll.getVisibility() == View.VISIBLE && rootView.isAttachedToWindow()) {
                        searchWindowView.getClass().getMethod("updatePopupPosition").invoke(searchWindowView);
                    }
                } catch (Throwable ignored) {}
            }, 220L);
        } catch (Throwable t) {
            Log.w(TAG, "onSearchWindowAdapterChanged skipped", t);
        }
    }

    public static boolean shouldSetActiveTabOnRestore(boolean setActiveTab) {
        if (setActiveTab && sPendingCleanStartTab) {
            return false;
        }
        return setActiveTab;
    }

    private static boolean isExplicitStartPageTab(Object tab) {
        if (tab == null) return false;
        try {
            Method isQa = sTabIsNewQuickAccess;
            if (isQa == null || !isQa.getDeclaringClass().isInstance(tab)) {
                isQa = tab.getClass().getMethod("isNewQuickAccessPage");
                sTabIsNewQuickAccess = isQa;
            }
            if (Boolean.TRUE.equals(isQa.invoke(tab))) return true;
        } catch (Throwable ignored) {}
        try {
            Method getUrl = sTabGetUrl;
            if (getUrl == null || !getUrl.getDeclaringClass().isInstance(tab)) {
                getUrl = tab.getClass().getMethod("getUrl");
                sTabGetUrl = getUrl;
            }
            Object uObj = getUrl.invoke(tab);
            if (uObj instanceof String) {
                String u = ((String) uObj).trim().toLowerCase(java.util.Locale.US);
                if (u.startsWith("internet-native://")) return true;
            }
        } catch (Throwable ignored) {}
        return false;
    }

    private static boolean isTabGroupedOrLocked(Object tab) {
        if (tab == null) return false;
        try {
            Object gidObj = tab.getClass().getMethod("getGroupId").invoke(tab);
            if (gidObj instanceof Integer && ((Integer) gidObj) > 0) return true;
        } catch (Throwable ignored) {}
        try {
            Object lockedObj = tab.getClass().getMethod("isLocked").invoke(tab);
            if (Boolean.TRUE.equals(lockedObj)) return true;
        } catch (Throwable ignored) {}
        return false;
    }

    public static boolean tryReuseEmptyStartPageTab(Object mainViewImpl, boolean isIncognito) {
        if (mainViewImpl == null) return false;
        try {
            try {
                Object multiTab = mainViewImpl.getClass().getMethod("isMultiTabShowing").invoke(mainViewImpl);
                if (Boolean.TRUE.equals(multiTab)) return false;
            } catch (Throwable ignored) {}

            Object currentTab = null;
            try {
                currentTab = mainViewImpl.getClass().getMethod("getCurrentTab").invoke(mainViewImpl);
            } catch (Throwable ignored) {}
            if (currentTab != null && isExplicitStartPageTab(currentTab) && !isTabGroupedOrLocked(currentTab)) {
                return true;
            }

            Object tm = null;
            try {
                tm = mainViewImpl.getClass().getMethod("getTabManager").invoke(mainViewImpl);
            } catch (Throwable ignored) {}
            if (tm == null) return false;

            Object listObj = tm.getClass().getMethod("getTabList", boolean.class).invoke(tm, isIncognito);
            if (!(listObj instanceof java.util.List)) return false;
            java.util.List<?> tabs = (java.util.List<?>) listObj;

            Class<?> tabClass = Class.forName(
                    "com.sec.android.app.sbrowser.sbrowser_tab.SBrowserTab",
                    false,
                    mainViewImpl.getClass().getClassLoader());
            Method setCurrent = tm.getClass().getMethod("setCurrentTab", tabClass);

            for (int i = tabs.size() - 1; i >= 0; i--) {
                Object tab = tabs.get(i);
                if (tab == null || isTabGroupedOrLocked(tab)) continue;
                boolean isStart = isExplicitStartPageTab(tab);
                if (!isStart) {
                    try {
                        Object uObj = tab.getClass().getMethod("getUrl").invoke(tab);
                        if (uObj instanceof String && isStartPageOmniboxUrl((String) uObj)) {
                            isStart = true;
                        }
                    } catch (Throwable ignored) {}
                }
                if (isStart) {
                    setCurrent.invoke(tm, tab);
                    return true;
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "tryReuseEmptyStartPageTab failed", t);
        }
        return false;
    }

    public static void onMainViewTabStateLoaded(final Object mainViewImpl) {
        if (!sPendingCleanStartTab) return;
        sPendingCleanStartTab = false;
        if (mainViewImpl == null) return;
        // Post to next UI frame so TabBarController.notifyTabStateLoaded() finishes laying out restored tabs first;
        // restoreTabs(false) already prevents the previous site tab from flashing.
        new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
            try {
                try {
                    Object secret = mainViewImpl.getClass().getMethod("isSecretModeEnabled").invoke(mainViewImpl);
                    if (Boolean.TRUE.equals(secret)) return;
                } catch (Throwable ignored) {}

                Object currentTab = mainViewImpl.getClass().getMethod("getCurrentTab").invoke(mainViewImpl);
                if (currentTab != null && isExplicitStartPageTab(currentTab)) return;

                // If restoreTabs(false) ran and the last restored normal tab is already a Start Page,
                // reuse it instead of creating a duplicate empty Start Page tab.
                if (currentTab == null) {
                    try {
                        Object tm = null;
                        Class<?> cls = mainViewImpl.getClass();
                        while (cls != null && tm == null) {
                            try {
                                Field f = cls.getDeclaredField("mTabManager");
                                f.setAccessible(true);
                                tm = f.get(mainViewImpl);
                            } catch (NoSuchFieldException ignored) {
                                cls = cls.getSuperclass();
                            }
                        }
                        if (tm != null) {
                            Object listObj = tm.getClass().getMethod("getTabList", boolean.class).invoke(tm, false);
                            if (listObj instanceof java.util.List) {
                                java.util.List<?> tabs = (java.util.List<?>) listObj;
                                if (!tabs.isEmpty()) {
                                    Object lastTab = tabs.get(tabs.size() - 1);
                                    if (isExplicitStartPageTab(lastTab)) {
                                        Class<?> tabClass = Class.forName(
                                                "com.sec.android.app.sbrowser.sbrowser_tab.SBrowserTab",
                                                false,
                                                mainViewImpl.getClass().getClassLoader());
                                        tm.getClass().getMethod("setCurrentTab", tabClass).invoke(tm, lastTab);
                                        return;
                                    }
                                }
                            }
                        }
                    } catch (Throwable ignored) {}
                }

                mainViewImpl.getClass()
                        .getMethod("loadHomePageWithNewTab", boolean.class, int.class)
                        .invoke(mainViewImpl, false, 0);
            } catch (Throwable t) {
                Log.w(TAG, "onMainViewTabStateLoaded failed", t);
            }
        });
    }

    public static void onHomepageFragmentUpdated(Object fragment) {
        if (fragment == null) return;
        try {
            // Ensure default_index is -1 when Default option is hidden so pinned_index (0) is never misidentified
            try {
                Field fDef = fragment.getClass().getDeclaredField("default_index");
                fDef.setAccessible(true);
                fDef.setInt(fragment, -1);
            } catch (Throwable ignored) {}

            // Clear any legacy 127.0.0.1 URL from mOtherURL
            try {
                Field fOther = fragment.getClass().getDeclaredField("mOtherURL");
                fOther.setAccessible(true);
                Object curOther = fOther.get(fragment);
                if (curOther instanceof String && isStartPageOmniboxUrl((String) curOther)) {
                    fOther.set(fragment, "");
                }
            } catch (Throwable ignored) {}

            int pinnedIdx = -1;
            try {
                Field fPin = fragment.getClass().getDeclaredField("pinned_index");
                fPin.setAccessible(true);
                pinnedIdx = fPin.getInt(fragment);
            } catch (Throwable ignored) {}

            Object screen = fragment.getClass().getMethod("getPreferenceScreen").invoke(fragment);
            if (screen != null) {
                int count = (Integer) screen.getClass().getMethod("getPreferenceCount").invoke(screen);
                Method getPref = screen.getClass().getMethod("getPreference", int.class);
                for (int i = 0; i < count; i++) {
                    Object pref = getPref.invoke(screen, i);
                    if (pref == null) continue;
                    String key = null;
                    try {
                        key = (String) pref.getClass().getMethod("getKey").invoke(pref);
                    } catch (Throwable ignored) {}
                    Context hpCtx = SBrowserXPrefs.getAppContext();
                    boolean spOn = (hpCtx == null) || SBrowserXPrefs.isStartPageEnabled(hpCtx);
                    if (spOn && ("quick_access".equals(key) || (pinnedIdx >= 0 && i == pinnedIdx))) {
                        String spTitle = SBrowserXStrings.get(SBrowserXStrings.SP_TITLE);
                        boolean showWpDot = hpCtx != null && (
                                SBrowserXPrefs.isFeatureNew(hpCtx, SBrowserXPrefs.FEATURE_ONLINE_WP_GALLERY)
                                || SBrowserXPrefs.isFeatureNew(hpCtx, SBrowserXPrefs.FEATURE_ONLINE_WP_SOURCE_165)
                                || SBrowserXPrefs.isFeatureNew(hpCtx, SBrowserXPrefs.FEATURE_ONLINE_WP_INTERVAL_165)
                                || SBrowserXPrefs.isFeatureNew(hpCtx, SBrowserXPrefs.FEATURE_ONLINE_WP_GALLERY_165));
                        CharSequence spTitleDisplay = showWpDot ? titleWithTealDot(spTitle, true) : spTitle;
                        String spSummary = SBrowserXStrings.get(SBrowserXStrings.SP_SUMMARY);
                        try {
                            Field fTitle = pref.getClass().getDeclaredField("mTitle");
                            fTitle.setAccessible(true);
                            if (fTitle.getType() == String.class) {
                                fTitle.set(pref, spTitle);
                            } else {
                                fTitle.set(pref, spTitleDisplay);
                            }
                        } catch (Throwable ignored) {}
                        try {
                            pref.getClass().getMethod("setTitle", CharSequence.class).invoke(pref, spTitleDisplay);
                        } catch (Throwable ignored) {}
                        try {
                            Field fTitleView = pref.getClass().getDeclaredField("mTitleView");
                            fTitleView.setAccessible(true);
                            Object tv = fTitleView.get(pref);
                            if (tv instanceof TextView) {
                                ((TextView) tv).setText(spTitleDisplay);
                            }
                        } catch (Throwable ignored) {}
                        try {
                            pref.getClass().getMethod("setPreferenceSummary", String.class).invoke(pref, spSummary);
                        } catch (Throwable ignored) {}
                        try {
                            pref.getClass().getMethod("setSummary", CharSequence.class).invoke(pref, spSummary);
                        } catch (Throwable ignored) {}
                        try {
                            Field fSumView = pref.getClass().getDeclaredField("mSummaryView");
                            fSumView.setAccessible(true);
                            Object sv = fSumView.get(pref);
                            if (sv instanceof TextView) {
                                ((TextView) sv).setText(spSummary);
                            }
                        } catch (Throwable ignored) {}
                        try {
                            pref.getClass().getMethod("setVisibilityOfImageView", boolean.class).invoke(pref, true);
                            pref.getClass().getMethod("setTintOfImageView", boolean.class).invoke(pref, true);
                            pref.getClass().getMethod("setQuickAccessImageView", boolean.class).invoke(pref, true);
                            if (hpCtx != null && SBrowserXPrefs.isMaterialYouAccentEnabled(hpCtx)) {
                                int accent = getUiAccentColor(hpCtx);
                                try {
                                    Field fImg = pref.getClass().getDeclaredField("mImageView");
                                    fImg.setAccessible(true);
                                    Object imgObj = fImg.get(pref);
                                    if (imgObj instanceof android.widget.ImageView) {
                                        ((android.widget.ImageView) imgObj).setImageTintList(
                                                android.content.res.ColorStateList.valueOf(accent));
                                    }
                                } catch (Throwable ignored2) {}
                            }
                        } catch (Throwable ignored) {}
                        try {
                            final Object fragRef = fragment;
                            View.OnClickListener gearClick = v -> openStartPageSettingsFromHomepage(fragRef);
                            pref.getClass().getMethod("setOnIconClickListener", View.OnClickListener.class).invoke(pref, gearClick);
                        } catch (Throwable ignored) {}
                        try {
                            Class<?> pCls = Class.forName("androidx.preference.Preference");
                            Method notifyM = pCls.getDeclaredMethod("notifyChanged");
                            notifyM.setAccessible(true);
                            notifyM.invoke(pref);
                        } catch (Throwable ignored) {}
                    } else {
                        try {
                            Field fSum = pref.getClass().getDeclaredField("mSummary");
                            fSum.setAccessible(true);
                            Object sumObj = fSum.get(pref);
                            if (sumObj instanceof String && isStartPageOmniboxUrl((String) sumObj)) {
                                pref.getClass().getMethod("setPreferenceSummary", String.class).invoke(pref, "");
                            }
                        } catch (Throwable ignored) {}
                    }
                }

                // Inject master toggle card right below Samsung's radio card so users can toggle
                // SBrowserX Start Page <-> Stock Samsung Start Page directly from Homepage Settings!
                try {
                    Method findPrefM = screen.getClass().getMethod("findPreference", CharSequence.class);
                    Object existingToggle = findPrefM.invoke(screen, "sbrowserx_hp_master_toggle");
                    Context fragCtx = (Context) fragment.getClass().getMethod("getContext").invoke(fragment);
                    if (fragCtx != null) {
                        boolean curEnabled = SBrowserXPrefs.isStartPageEnabled(fragCtx);
                        if (existingToggle == null) {
                            Class<?> catCls = Class.forName("androidx.preference.PreferenceCategory");
                            Class<?> prefCls = Class.forName("androidx.preference.Preference");
                            Class<?> swCls = Class.forName("androidx.preference.SwitchPreferenceCompat");
                            Object cat = catCls.getConstructor(Context.class).newInstance(fragCtx);
                            catCls.getMethod("setKey", String.class).invoke(cat, "sbrowserx_hp_master_cat");
                            catCls.getMethod("setOrder", int.class).invoke(cat, 900);
                            screen.getClass().getMethod("addPreference", prefCls).invoke(screen, cat);

                            Object sw = swCls.getConstructor(Context.class).newInstance(fragCtx);
                            swCls.getMethod("setKey", String.class).invoke(sw, "sbrowserx_hp_master_toggle");
                            swCls.getMethod("setTitle", CharSequence.class).invoke(sw, SBrowserXStrings.get(SBrowserXStrings.SP_MASTER_TITLE));
                            swCls.getMethod("setSummary", CharSequence.class).invoke(sw, SBrowserXStrings.get(SBrowserXStrings.SP_MASTER_SUMMARY));
                            swCls.getMethod("setPersistent", boolean.class).invoke(sw, false);
                            swCls.getMethod("setChecked", boolean.class).invoke(sw, curEnabled);
                            swCls.getMethod("setOrder", int.class).invoke(sw, 901);

                            // Find OnPreferenceChangeListener interface on Preference.setOnPreferenceChangeListener
                            Method setChangeM = null;
                            for (Method m : prefCls.getMethods()) {
                                if ("setOnPreferenceChangeListener".equals(m.getName()) && m.getParameterTypes().length == 1) {
                                    setChangeM = m;
                                    break;
                                }
                            }
                            if (setChangeM != null) {
                                Class<?> listenerIface = setChangeM.getParameterTypes()[0];
                                final Object fragRef2 = fragment;
                                final Context ctxRef = fragCtx.getApplicationContext();
                                Object proxy = java.lang.reflect.Proxy.newProxyInstance(
                                        listenerIface.getClassLoader(),
                                        new Class<?>[] { listenerIface },
                                        (pObj, mObj, args) -> {
                                            if (args != null && args.length >= 2 && args[1] instanceof Boolean) {
                                                boolean nextVal = (Boolean) args[1];
                                                SBrowserXPrefs.setStartPageEnabled(ctxRef, nextVal);
                                                SBrowserXNativeStartPageView.refreshAllAttachedViews();
                                                try {
                                                    Object actObj = fragRef2.getClass().getMethod("getActivity").invoke(fragRef2);
                                                    if (actObj instanceof Activity) {
                                                        ((Activity) actObj).recreate();
                                                    }
                                                } catch (Throwable ignored) {}
                                                return Boolean.TRUE;
                                            }
                                            return Boolean.TRUE;
                                        });
                                setChangeM.invoke(sw, proxy);
                            }
                            catCls.getMethod("addPreference", prefCls).invoke(cat, sw);
                        } else {
                            existingToggle.getClass().getMethod("setChecked", boolean.class).invoke(existingToggle, curEnabled);
                        }
                    }
                } catch (Throwable ignored) {}
            }
        } catch (Throwable ignored) {}
    }

    public static void allowStartPagePreviewBriefly() {
        sAllowStartPagePreviewUntilMs = System.currentTimeMillis() + 12000L;
    }

    private static String resolveNativeHomepageUrl() {
        try {
            Class<?> hpsCls = Class.forName("com.sec.android.app.sbrowser.homepage.HomePageSettings");
            Object inst = hpsCls.getMethod("getInstance").invoke(null);
            if (inst != null) {
                Object typeObj = hpsCls.getMethod("getHomePageType").invoke(inst);
                if ("quick_access".equals(typeObj)) {
                    return "internet-native://newtab/";
                }
                Object urlObj = hpsCls.getMethod("getHomePage").invoke(inst);
                if (urlObj instanceof String) {
                    String u = ((String) urlObj).trim();
                    if (!u.isEmpty() && !isStartPageOmniboxUrl(u)) return u;
                }
            }
        } catch (Throwable ignored) {}
        return "internet-native://newtab/";
    }

    public static void navigateCurrentTabIfOnStartPage(final String targetUrl) {
        if (targetUrl == null || targetUrl.isEmpty()) return;
        try {
            final Activity act = sMainActivityRef.get();
            if (act == null || act.isFinishing() || act.isDestroyed()) return;
            act.runOnUiThread(() -> {
                try {
                    Method getTab = sActGetCurrentTab;
                    if (getTab == null || !getTab.getDeclaringClass().isInstance(act)) {
                        getTab = act.getClass().getMethod("getCurrentTab");
                        sActGetCurrentTab = getTab;
                    }
                    Object tab = getTab.invoke(act);
                    if (tab == null) return;
                    Method getUrl = sTabGetUrl;
                    if (getUrl == null || !getUrl.getDeclaringClass().isInstance(tab)) {
                        getUrl = tab.getClass().getMethod("getUrl");
                        sTabGetUrl = getUrl;
                    }
                    Object curUrlObj = getUrl.invoke(tab);
                    String curUrl = curUrlObj instanceof String ? (String) curUrlObj : "";
                    if (isStartPageOmniboxUrl(curUrl) && !targetUrl.equals(curUrl)) {
                        tab.getClass().getMethod("loadUrl", String.class).invoke(tab, targetUrl);
                    }
                } catch (Throwable ignored) {}
            });
        } catch (Throwable ignored) {}
    }

    private static void navigateCurrentTabIfOnQuickAccess(final String targetUrl) {
        if (targetUrl == null || targetUrl.isEmpty()) return;
        try {
            final Activity act = sMainActivityRef.get();
            if (act == null || act.isFinishing() || act.isDestroyed()) return;
            act.runOnUiThread(() -> {
                try {
                    Method getTab = sActGetCurrentTab;
                    if (getTab == null || !getTab.getDeclaringClass().isInstance(act)) {
                        getTab = act.getClass().getMethod("getCurrentTab");
                        sActGetCurrentTab = getTab;
                    }
                    Object tab = getTab.invoke(act);
                    if (tab == null) return;
                    Method isQa = sTabIsNewQuickAccess;
                    if (isQa == null || !isQa.getDeclaringClass().isInstance(tab)) {
                        isQa = tab.getClass().getMethod("isNewQuickAccessPage");
                        sTabIsNewQuickAccess = isQa;
                    }
                    if (Boolean.TRUE.equals(isQa.invoke(tab))) {
                        tab.getClass().getMethod("loadUrl", String.class).invoke(tab, targetUrl);
                    }
                } catch (Throwable ignored) {}
            });
        } catch (Throwable ignored) {}
    }

    public static String sanitizeOmniboxUrl(String url) {
        if (url == null) return "";
        if (isNativeNewTabUrl(url)) {
            if (isCompactLayoutActive()) {
                syncStartPageWindowBackdrop(true);
            } else if (sStartPageBackdropActive) {
                syncStartPageWindowBackdrop(false);
            }
            return "";
        }
        if (isStartPageOmniboxUrl(url)) {
            Context ctx = SBrowserXPrefs.getAppContext();
            long now = System.currentTimeMillis();
            if (ctx != null && !SBrowserXPrefs.isStartPageEnabled(ctx)
                    && now > sAllowStartPagePreviewUntilMs
                    && (now - sLastAutoRedirectMs) > 1500L) {
                sLastAutoRedirectMs = now;
                syncStartPageWindowBackdrop(false);
                navigateCurrentTabIfOnStartPage(resolveNativeHomepageUrl());
                return "";
            }
            syncStartPageWindowBackdrop(true);
            return "";
        }
        if (sStartPageBackdropActive && !url.trim().isEmpty()) {
            syncStartPageWindowBackdrop(false);
        }
        return url;
    }

    public static String formatStartPageDisplayUrl(String url) {
        if (url != null && isStartPageOmniboxUrl(url)) {
            return SBrowserXStrings.get(SBrowserXStrings.SP_TITLE);
        }
        return url;
    }

    private static volatile boolean sUpdatingHomepageInternally;

    public static void applyStartPageHomepageSetting(Context ctx, boolean enable) {
        if (ctx == null) return;
        sUpdatingHomepageInternally = true;
        try {
            SBrowserXStartPageServer.ensureStarted(ctx);
            Class<?> hpsCls = Class.forName("com.sec.android.app.sbrowser.homepage.HomePageSettings");
            Object inst = hpsCls.getMethod("getInstance").invoke(null);
            if (inst == null) return;
            if (enable) {
                // Native Start Page embeds directly inside QuickAccessPageView (internet-native://newtab/)
                try {
                    Object otherObj = hpsCls.getMethod("getOtherHomePage").invoke(inst);
                    if (otherObj instanceof String && isStartPageOmniboxUrl((String) otherObj)) {
                        hpsCls.getMethod("setOtherHomePage", String.class).invoke(inst, "https://www.google.com/");
                    }
                } catch (Throwable ignored) {}
                try {
                    hpsCls.getMethod("setHomepageAsQuickAccess").invoke(inst);
                } catch (Throwable fallback) {
                    hpsCls.getMethod("setHomePageType", String.class).invoke(inst, "quick_access");
                    hpsCls.getMethod("setHomePage", String.class).invoke(inst, "internet-native://newtab/");
                }
                syncStartPageWindowBackdrop(false);
                SBrowserXNativeStartPageView.refreshAllAttachedViews();
                sPendingHomepageNavUrl = "internet-native://newtab/";
                sPendingNavOnlyFromQuickAccess = false;
                sPendingNavOnlyFromStartPage = false;
            } else {
                try {
                    Object otherObj = hpsCls.getMethod("getOtherHomePage").invoke(inst);
                    if (otherObj instanceof String && isStartPageOmniboxUrl((String) otherObj)) {
                        hpsCls.getMethod("setOtherHomePage", String.class).invoke(inst, "https://www.google.com/");
                    }
                } catch (Throwable ignored) {}
                try {
                    hpsCls.getMethod("setHomepageAsQuickAccess").invoke(inst);
                } catch (Throwable fallback) {
                    hpsCls.getMethod("setHomePageType", String.class).invoke(inst, "quick_access");
                    hpsCls.getMethod("setHomePage", String.class).invoke(inst, "internet-native://newtab/");
                }
                syncStartPageWindowBackdrop(false);
                SBrowserXNativeStartPageView.refreshAllAttachedViews();
                sPendingHomepageNavUrl = "internet-native://newtab/";
                sPendingNavOnlyFromQuickAccess = false;
                sPendingNavOnlyFromStartPage = true;
            }
        } catch (Throwable t) {
            Log.w(TAG, "applyStartPageHomepageSetting failed", t);
        } finally {
            sUpdatingHomepageInternally = false;
        }
    }

    private static void clearLeakedLoopbackOtherHomepage() {
        sUpdatingHomepageInternally = true;
        try {
            Class<?> hpsCls = Class.forName("com.sec.android.app.sbrowser.homepage.HomePageSettings");
            Object inst = hpsCls.getMethod("getInstance").invoke(null);
            if (inst != null) {
                Object otherObj = hpsCls.getMethod("getOtherHomePage").invoke(inst);
                if (otherObj instanceof String && isStartPageOmniboxUrl((String) otherObj)) {
                    hpsCls.getMethod("setOtherHomePage", String.class).invoke(inst, "https://www.google.com/");
                }
            }
        } catch (Throwable ignored) {
        } finally {
            sUpdatingHomepageInternally = false;
        }
    }

    public static void onNativeHomepageTypeChanged(String type) {
        if (sUpdatingHomepageInternally || type == null) return;
        try {
            Context ctx = SBrowserXPrefs.getAppContext();
            if (ctx != null && !"quick_access".equals(type) && SBrowserXPrefs.isStartPageEnabled(ctx)) {
                SBrowserXPrefs.setStartPageEnabled(ctx, false);
                clearLeakedLoopbackOtherHomepage();
                syncStartPageWindowBackdrop(false);
                String target = "quick_access".equals(type) ? "internet-native://newtab/" : resolveNativeHomepageUrl();
                sPendingHomepageNavUrl = target;
                sPendingNavOnlyFromQuickAccess = false;
                sPendingNavOnlyFromStartPage = true;
            }
        } catch (Throwable ignored) {}
    }

    public static void onNativeHomepageUrlChanged(String url) {
        if (sUpdatingHomepageInternally || url == null || url.trim().isEmpty()) return;
        try {
            Context ctx = SBrowserXPrefs.getAppContext();
            if (ctx != null && !"internet-native://newtab/".equals(url.trim()) && !isStartPageOmniboxUrl(url) && SBrowserXPrefs.isStartPageEnabled(ctx)) {
                SBrowserXPrefs.setStartPageEnabled(ctx, false);
                clearLeakedLoopbackOtherHomepage();
                syncStartPageWindowBackdrop(false);
                sPendingHomepageNavUrl = url;
                sPendingNavOnlyFromQuickAccess = false;
                sPendingNavOnlyFromStartPage = true;
            }
        } catch (Throwable ignored) {}
    }

    public static Object getHomepageRadioPreference(Object prefGroup, int logicalIndex) {
        if (prefGroup == null) return null;
        try {
            int count = (Integer) prefGroup.getClass().getMethod("getPreferenceCount").invoke(prefGroup);
            Method getPref = prefGroup.getClass().getMethod("getPreference", int.class);
            Class<?> radioCls = Class.forName("com.sec.android.app.sbrowser.settings.CheckBoxPreferenceRadio");
            int seen = 0;
            for (int i = 0; i < count; i++) {
                Object p = getPref.invoke(prefGroup, i);
                if (radioCls.isInstance(p)) {
                    if (seen == logicalIndex) return p;
                    seen++;
                }
            }
            if (logicalIndex >= 0 && logicalIndex < count) {
                return getPref.invoke(prefGroup, logicalIndex);
            }
        } catch (Throwable ignored) {}
        return null;
    }

    public static void injectStartPageIntoHomepageSettings(Object fragment) {
        onHomepageFragmentUpdated(fragment);
    }

    public static void openStartPageSettingsFromHomepage(Object fragment) {
        try {
            Context ctx = null;
            if (fragment != null) {
                try {
                    ctx = (Context) fragment.getClass().getMethod("getActivity").invoke(fragment);
                } catch (Throwable ignored) {}
                if (ctx == null) {
                    try {
                        ctx = (Context) fragment.getClass().getMethod("getContext").invoke(fragment);
                    } catch (Throwable ignored) {}
                }
            }
            if (ctx == null) ctx = SBrowserXPrefs.getAppContext();
            if (ctx == null) return;
            Intent intent = new Intent(ctx, dev.vortexnode.sbrowserx.extension.settings.SBrowserXStartPageSettingsActivity.class);
            if (!(ctx instanceof Activity)) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            ctx.startActivity(intent);
        } catch (Throwable ignored) {}
    }

    public static String formatMainSettingsHomepageSummary(String stockSummary) {
        try {
            Class<?> hpsCls = Class.forName("com.sec.android.app.sbrowser.homepage.HomePageSettings");
            Context spCtx = SBrowserXPrefs.getAppContext();
            if (spCtx != null && !SBrowserXPrefs.isStartPageEnabled(spCtx)) {
                return stockSummary;
            }
            Object inst = hpsCls.getMethod("getInstance").invoke(null);
            if (inst != null) {
                Object typeObj = hpsCls.getMethod("getHomePageType").invoke(inst);
                if ("quick_access".equals(typeObj)) {
                    return SBrowserXStrings.get(SBrowserXStrings.SP_TITLE);
                }
            }
        } catch (Throwable ignored) {}
        Context spCtx2 = SBrowserXPrefs.getAppContext();
        if ((spCtx2 == null || SBrowserXPrefs.isStartPageEnabled(spCtx2))
                && stockSummary != null
                && (isStartPageOmniboxUrl(stockSummary) || "internet-native://newtab/".equals(stockSummary.trim()))) {
            return SBrowserXStrings.get(SBrowserXStrings.SP_TITLE);
        }
        return stockSummary;
    }

    public static Activity getMainActivity() {
        return sMainActivityRef.get();
    }

    public static void onTransBarTranslatePage(boolean translate) {
        if (!isGoogleTranslateEnabled()) return;
        if (translate) {
            Context ctx = SBrowserXPrefs.getAppContext();
            String tl = ctx != null ? SBrowserXPrefs.getTranslateTargetLang(ctx) : "ru";
            SBrowserXDomTranslator.translateCurrentTab("auto", tl);
        } else {
            SBrowserXDomTranslator.revertCurrentTab();
        }
    }

    public static void onTransBarTargetItemSelected(Object transBarInfo) {
        if (transBarInfo == null || !isGoogleTranslateEnabled()) return;
        try {
            String code = (String) transBarInfo.getClass().getMethod("getCode").invoke(transBarInfo);
            if (code == null || code.isEmpty() || "add_lang".equals(code)) return;
            Context ctx = SBrowserXPrefs.getAppContext();
            if (ctx != null) {
                SBrowserXPrefs.setTranslateTargetLang(ctx, code);
            }
            SBrowserXDomTranslator.translateCurrentTab("auto", code);
        } catch (Throwable t) {
            Log.e(TAG, "onTransBarTargetItemSelected failed", t);
        }
    }

    public static void onTransBarSourceItemSelected(Object transBarInfo) {
        if (transBarInfo == null || !isGoogleTranslateEnabled()) return;
        try {
            String code = (String) transBarInfo.getClass().getMethod("getCode").invoke(transBarInfo);
            Context ctx = SBrowserXPrefs.getAppContext();
            String tl = ctx != null ? SBrowserXPrefs.getTranslateTargetLang(ctx) : "ru";
            SBrowserXDomTranslator.translateCurrentTab(code != null ? code : "auto", tl);
        } catch (Throwable t) {
            Log.e(TAG, "onTransBarSourceItemSelected failed", t);
        }
    }

    public static void onTransBarClose() {
        if (!isGoogleTranslateEnabled()) return;
        SBrowserXDomTranslator.revertCurrentTab();
    }

    public static void onTransBarLoadFinished() {
        if (!isGoogleTranslateEnabled()) return;
        SBrowserXDomTranslator.maybeAutoTranslateOnLoad();
    }

    private static final int CUSTOM_TAB_MENU_TRANSLATE_ID = 0x5B580001;
    private static final int CUSTOM_TAB_MENU_SUMMARIZE_ID = 0x5B580002;
    private static final int CUSTOM_TAB_MENU_READER_ID = 0x5B580003;

    public static void applySettingsSystemBars(Activity act, int bgColor, boolean night) {
        if (act == null || act.getWindow() == null) return;
        try {
            android.view.Window w = act.getWindow();
            attachMaterialYouSettingsTint(act);
            w.addFlags(android.view.WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            w.setStatusBarColor(bgColor);
            w.setNavigationBarColor(bgColor);
            if (android.os.Build.VERSION.SDK_INT >= 30) {
                android.view.WindowInsetsController ctrl = w.getInsetsController();
                if (ctrl != null) {
                    int mask = android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                            | android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                    ctrl.setSystemBarsAppearance(night ? 0 : mask, mask);
                }
            } else {
                int flags = w.getDecorView().getSystemUiVisibility();
                if (!night) {
                    flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                    if (android.os.Build.VERSION.SDK_INT >= 26) {
                        flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                    }
                } else {
                    flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                    if (android.os.Build.VERSION.SDK_INT >= 26) {
                        flags &= ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                    }
                }
                w.getDecorView().setSystemUiVisibility(flags);
            }
        } catch (Throwable ignored) {}
    }
    private static volatile WeakReference<Activity> sCustomTabActivityRef = new WeakReference<>(null);

    public static void onCustomTabResume(Activity activity) {
        if (activity != null) {
            sCustomTabActivityRef = new WeakReference<>(activity);
        }
    }

    public static void onCustomTabLoadFinished(Activity activity, String url) {
        if (activity == null || !isGoogleTranslateEnabled()) return;
        sCustomTabActivityRef = new WeakReference<>(activity);
        SBrowserXDomTranslator.maybeAutoTranslateActivity(activity, true);
    }

    public static void onCustomTabMenuInitialized(Object toolbar) {
        if (toolbar == null || !isGoogleTranslateEnabled()) return;
        try {
            Field f = toolbar.getClass().getDeclaredField("mMenuPopup");
            f.setAccessible(true);
            Object popup = f.get(toolbar);
            if (popup == null) return;
            android.view.Menu menu = (android.view.Menu) popup.getClass().getMethod("getMenu").invoke(popup);
            if (menu == null) return;
            if (menu.findItem(CUSTOM_TAB_MENU_TRANSLATE_ID) == null) {
                String label = SBrowserXStrings.getTranslateMenuLabel();
                menu.add(0, CUSTOM_TAB_MENU_TRANSLATE_ID, 2, label);
            }
            String lang = SBrowserXStrings.getAppLang();
            if (menu.findItem(CUSTOM_TAB_MENU_SUMMARIZE_ID) == null) {
                String sumLabel = loc20(lang,
                        "Summarize (Gemini AI)", "Сводка (Gemini AI)", "Підсумок (Gemini AI)",
                        "Zusammenfassen (Gemini AI)", "Résumer (Gemini AI)", "Resumir (Gemini AI)",
                        "Riassumi (Gemini AI)", "Resumir (Gemini AI)", "Podsumuj (Gemini AI)",
                        "Özetle (Gemini AI)", "Samenvatten (Gemini AI)", "تلخيص (Gemini AI)",
                        "सारांश (Gemini AI)", "要約 (Gemini AI)", "요약 (Gemini AI)",
                        "摘要 (Gemini AI)", "Tóm tắt (Gemini AI)", "Fupisha (Gemini AI)",
                        "Ringkas (Gemini AI)", "خلاصه (Gemini AI)");
                menu.add(0, CUSTOM_TAB_MENU_SUMMARIZE_ID, 3, sumLabel);
            }
            if (menu.findItem(CUSTOM_TAB_MENU_READER_ID) == null) {
                String readerLabel = loc20(lang,
                        "Reader Mode", "Режим чтения", "Режим читання",
                        "Lesemodus", "Mode lecture", "Modo lectura",
                        "Modalità lettura", "Modo leitura", "Tryb czytania",
                        "Okuyucu modu", "Leesmodus", "وضع القراءة",
                        "रीडर मोड", "リーダーモード", "읽기 모드",
                        "阅读模式", "Chế độ đọc", "Hali ya kusoma",
                        "Mode baca", "حالت مطالعه");
                menu.add(0, CUSTOM_TAB_MENU_READER_ID, 4, readerLabel);
            }
        } catch (Throwable t) {
            Log.e(TAG, "onCustomTabMenuInitialized failed", t);
        }
    }

    public static boolean tryHandleCustomTabMenuItem(Object coordinator, android.view.MenuItem item) {
        if (item == null) return false;
        int id = item.getItemId();
        if (id != CUSTOM_TAB_MENU_TRANSLATE_ID
                && id != CUSTOM_TAB_MENU_SUMMARIZE_ID
                && id != CUSTOM_TAB_MENU_READER_ID) return false;
        try {
            Activity ct = null;
            if (coordinator != null) {
                try {
                    Field f = coordinator.getClass().getDeclaredField("mActivity");
                    f.setAccessible(true);
                    Object a = f.get(coordinator);
                    if (a instanceof Activity) ct = (Activity) a;
                } catch (Throwable ignored) {}
            }
            if (ct == null) ct = sCustomTabActivityRef.get();
            if (ct != null) {
                if (id == CUSTOM_TAB_MENU_TRANSLATE_ID) {
                    String tl = SBrowserXPrefs.getTranslateTargetLang(ct);
                    SBrowserXDomTranslator.translateTab(ct, "auto", tl, true);
                } else if (id == CUSTOM_TAB_MENU_SUMMARIZE_ID) {
                    handleBrowsingAssistForActivity(ct);
                } else {
                    SBrowserXReaderMode.toggle(ct);
                }
            }
            return true;
        } catch (Throwable t) {
            Log.e(TAG, "tryHandleCustomTabMenuItem failed", t);
            return false;
        }
    }

    public static boolean tryInterceptToolbarExtensionAction(String extId) {
        if (!"khmmfcceknncifmkiimjnnjldibgajpl".equals(extId)) return false;
        if (!isGoogleTranslateEnabled()) return false;
        try {
            Activity main = sMainActivityRef.get();
            if (main != null) {
                String tl = SBrowserXPrefs.getTranslateTargetLang(main);
                SBrowserXDomTranslator.translateTab(main, "auto", tl, true);
                return true;
            }
        } catch (Throwable t) {
            Log.e(TAG, "tryInterceptToolbarExtensionAction failed", t);
        }
        return false;
    }

    public static boolean tryHandleMainTranslateClick(Object menuHelper, Object delegate) {
        if (!isGoogleTranslateEnabled()) return false;
        try {
            if (delegate != null) {
                try {
                    delegate.getClass().getMethod("closeOptionsMenu").invoke(delegate);
                } catch (Throwable ignored) {}
            }
            Activity main = sMainActivityRef.get();
            if (main == null && menuHelper != null) {
                try {
                    Field f = menuHelper.getClass().getDeclaredField("mActivity");
                    f.setAccessible(true);
                    Object a = f.get(menuHelper);
                    if (a instanceof Activity) main = (Activity) a;
                } catch (Throwable ignored) {}
            }
            if (main != null) {
                String tl = SBrowserXPrefs.getTranslateTargetLang(main);
                SBrowserXDomTranslator.translateTab(main, "auto", tl, true);
                return true;
            }
        } catch (Throwable t) {
            Log.e(TAG, "tryHandleMainTranslateClick failed", t);
        }
        return false;
    }

    /**
     * Hooked at entry of ToolbarEventHandler.performToolbarButtonLongClick(I)Z.
     * When enabled in SBrowserX Settings, long-pressing the Home button (~500 ms):
     * 1. Closes all background tabs in the current mode (normal or secret).
     * 2. Navigates to or reloads the active Start Page / Homepage, whether the user
     *    was on a website or already on the Start Page.
     */
    public static boolean onToolbarButtonLongClick(Object handler, int menuId) {
        if (handler == null || menuId == 0) return false;
        try {
            Context ctx = null;
            Activity activity = null;
            try {
                Field fAct = handler.getClass().getDeclaredField("mActivity");
                fAct.setAccessible(true);
                Object a = fAct.get(handler);
                if (a instanceof Activity) {
                    activity = (Activity) a;
                    ctx = activity;
                }
            } catch (Throwable ignored) {}
            if (ctx == null) {
                try {
                    Field fCtx = handler.getClass().getDeclaredField("mContext");
                    fCtx.setAccessible(true);
                    Object c = fCtx.get(handler);
                    if (c instanceof Context) ctx = (Context) c;
                } catch (Throwable ignored) {}
            }
            if (ctx == null) ctx = SBrowserXPrefs.getAppContext();
            if (ctx == null) return false;

            if (!SBrowserXPrefs.isHomeLongPressCloseBgEnabled(ctx)) {
                return false;
            }

            int actionHomeId = ctx.getResources().getIdentifier("action_home", "id", ctx.getPackageName());
            if (actionHomeId == 0) {
                actionHomeId = ctx.getResources().getIdentifier("action_home", "id", "com.sec.android.app.sbrowser");
            }
            if (actionHomeId == 0) {
                try {
                    actionHomeId = Class.forName("com.sec.android.app.sbrowser.R$id").getField("action_home").getInt(null);
                } catch (Throwable ignored) {}
            }
            if (actionHomeId == 0 || menuId != actionHomeId) {
                return false;
            }
            return performCloseBgTabsAndOpenStartPage(handler, ctx, activity);
        } catch (Throwable t) {
            Log.e(TAG, "onToolbarButtonLongClick failed", t);
            return false;
        }
    }

    public static boolean onToolbarTabsLongClick(Object handler) {
        if (handler == null) return false;
        try {
            Context ctx = null;
            Activity activity = null;
            try {
                Field fAct = handler.getClass().getDeclaredField("mActivity");
                fAct.setAccessible(true);
                Object a = fAct.get(handler);
                if (a instanceof Activity) {
                    activity = (Activity) a;
                    ctx = activity;
                }
            } catch (Throwable ignored) {}
            if (ctx == null) {
                try {
                    Field fCtx = handler.getClass().getDeclaredField("mContext");
                    fCtx.setAccessible(true);
                    Object c = fCtx.get(handler);
                    if (c instanceof Context) ctx = (Context) c;
                } catch (Throwable ignored) {}
            }
            if (ctx == null) ctx = SBrowserXPrefs.getAppContext();
            if (ctx == null) return false;
            if (!SBrowserXPrefs.isTabsLongPressCloseBgEnabled(ctx)) {
                return false;
            }
            return performCloseBgTabsAndOpenStartPage(handler, ctx, activity);
        } catch (Throwable t) {
            Log.e(TAG, "onToolbarTabsLongClick failed", t);
            return false;
        }
    }

    public static String applyAmoledToReaderThemeJs(String js) {
        if (js == null || !isAmoledBlackEnabled()) return js;
        return js + ";(function(){function sbxApplyReaderAmoled(){try{"
                + "var b=document.body,h=document.documentElement;if(!b)return;"
                + "var bg=getComputedStyle(b).backgroundColor||(h?getComputedStyle(h).backgroundColor:'')||'';"
                + "var m=bg.match(/\\d+/g);"
                + "if(m&&m.length>=3){"
                + "var r=+m[0],g=+m[1],bl=+m[2];"
                + "var st=document.getElementById('sbx-reader-amoled');"
                + "if(r<80&&g<80&&bl<80){"
                + "if(!st){st=document.createElement('style');st.id='sbx-reader-amoled';"
                + "st.textContent='html,body,#container,#content,.article,[class*=\"reader\"]{background-color:#000000 !important;background:#000000 !important;}body{-webkit-font-smoothing:antialiased !important;text-rendering:optimizeLegibility !important;}';"
                + "(document.head||h).appendChild(st);}"
                + "}else if(st){st.remove();}"
                + "}"
                + "}catch(e){}}sbxApplyReaderAmoled();setTimeout(sbxApplyReaderAmoled,50);})();";
    }

    private static boolean performCloseBgTabsAndOpenStartPage(Object handler, Context ctx, Activity activity) {
        try {
            // Subtle haptic feedback on the window decor view
            if (activity != null && activity.getWindow() != null) {
                try {
                    View decor = activity.getWindow().getDecorView();
                    if (decor != null) {
                        decor.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
                    }
                } catch (Throwable ignored) {}
            }

            Field fMain = handler.getClass().getDeclaredField("mMainViewInterface");
            fMain.setAccessible(true);
            Object mainView = fMain.get(handler);
            if (mainView == null) return false;

            try {
                mainView.getClass().getMethod("clearFocusUrlBar").invoke(mainView);
            } catch (Throwable ignored) {}

            // Ensure Homepage URL is never null/legacy 127.0.0.1 while respecting Custom Page if selected
            if (false) {
                try {
                    Class<?> hpsCls = Class.forName("com.sec.android.app.sbrowser.homepage.HomePageSettings");
                    Object inst = hpsCls.getMethod("getInstance").invoke(null);
                    if (inst != null) {
                        Object curHp = hpsCls.getMethod("getHomePage").invoke(inst);
                        if (!(curHp instanceof String) || ((String) curHp).trim().isEmpty() || "null".equalsIgnoreCase(((String) curHp).trim())) {
                            hpsCls.getMethod("setHomePage", String.class).invoke(inst, "internet-native://newtab/");
                        }
                    }
                } catch (Throwable ignored) {}
            }

            int closedBgTabs = 0;
            boolean isIncognito = false;
            Object tabManager = null;
            Object oldCurrentTab = null;

            try {
                tabManager = mainView.getClass().getMethod("getTabManager").invoke(mainView);
                if (tabManager != null) {
                    oldCurrentTab = tabManager.getClass().getMethod("getCurrentTab").invoke(tabManager);
                    if (oldCurrentTab != null) {
                        isIncognito = ((Boolean) oldCurrentTab.getClass().getMethod("isIncognito").invoke(oldCurrentTab)).booleanValue();
                        try {
                            Object listObj = tabManager.getClass().getMethod("getTabList", boolean.class).invoke(tabManager, isIncognito);
                            if (listObj instanceof java.util.List<?>) {
                                closedBgTabs = ((java.util.List<?>) listObj).size();
                            }
                        } catch (Throwable ignored) {}
                    }
                }
            } catch (Throwable t) {
                Log.w(TAG, "onToolbarButtonLongClick: inspect tabs error", t);
            }

            // Open a brand-new clean Home tab (zero Back history) and close ALL previous tabs (including the old active tab)
            boolean openedCleanTab = false;
            try {
                // Pass groupId=0 (no tab group) so Samsung does NOT create a blue tab group (-1)
                mainView.getClass().getMethod("loadHomePageWithNewTab", boolean.class, int.class)
                        .invoke(mainView, isIncognito, 0);
                if (tabManager != null) {
                    Object newTab = tabManager.getClass().getMethod("getCurrentTab").invoke(tabManager);
                    if (newTab != null && newTab != oldCurrentTab) {
                        int newTabId = ((Integer) newTab.getClass().getMethod("getTabId").invoke(newTab)).intValue();
                        tabManager.getClass()
                                .getMethod("closeOtherTabs", int.class, boolean.class)
                                .invoke(tabManager, newTabId, isIncognito);
                        openedCleanTab = true;
                    }
                }
            } catch (Throwable t) {
                Log.w(TAG, "onToolbarButtonLongClick: loadHomePageWithNewTab fallback", t);
            }

            if (!openedCleanTab) {
                // Safe fallback if new-tab API unavailable
                try {
                    if (tabManager != null && oldCurrentTab != null) {
                        int oldId = ((Integer) oldCurrentTab.getClass().getMethod("getTabId").invoke(oldCurrentTab)).intValue();
                        if (closedBgTabs > 1) {
                            tabManager.getClass()
                                    .getMethod("closeOtherTabs", int.class, boolean.class)
                                    .invoke(tabManager, oldId, isIncognito);
                            closedBgTabs = closedBgTabs - 1;
                        } else {
                            closedBgTabs = 0;
                        }
                    }
                    mainView.getClass().getMethod("loadHomePage").invoke(mainView);
                } catch (Throwable t) {
                    Log.w(TAG, "onToolbarButtonLongClick: fallback loadHomePage error", t);
                }
            }

            // Clear any stuck blue selection/highlight state on the bottom-left Tab button after new-tab + closeOtherTabs
            try {
                final Object mvRef = mainView;
                final android.os.Handler h = new android.os.Handler(android.os.Looper.getMainLooper());
                Runnable resetTabBtn = () -> {
                    try {
                        Object actObj = mvRef.getClass().getMethod("getActivity").invoke(mvRef);
                        if (actObj instanceof android.app.Activity) {
                            android.app.Activity a = (android.app.Activity) actObj;
                            android.view.View decor = a.getWindow() != null ? a.getWindow().getDecorView() : null;
                            if (decor != null) {
                                int[] ids = new int[] {
                                    a.getResources().getIdentifier("tab_button", "id", a.getPackageName()),
                                    a.getResources().getIdentifier("bottombar_tab_button", "id", a.getPackageName()),
                                    a.getResources().getIdentifier("tabs_button", "id", a.getPackageName())
                                };
                                for (int id : ids) {
                                    if (id == 0) continue;
                                    android.view.View v = decor.findViewById(id);
                                    if (v != null) {
                                        v.setSelected(false);
                                        v.setPressed(false);
                                        v.setActivated(false);
                                        v.refreshDrawableState();
                                        v.invalidate();
                                    }
                                }
                            }
                        }
                        try { mvRef.getClass().getMethod("updateToolbarColor").invoke(mvRef); } catch (Throwable ignored) {}
                        try {
                            Object tb = mvRef.getClass().getMethod("getToolbar").invoke(mvRef);
                            if (tb != null) {
                                try { tb.getClass().getMethod("updateToolbarColor").invoke(tb); } catch (Throwable ignored) {}
                            }
                        } catch (Throwable ignored) {}
                        try {
                            Object bb = mvRef.getClass().getMethod("getBottombar").invoke(mvRef);
                            if (bb != null) {
                                try { bb.getClass().getMethod("updateBottombarColor").invoke(bb); } catch (Throwable ignored) {}
                                try { bb.getClass().getMethod("invalidate").invoke(bb); } catch (Throwable ignored) {}
                            }
                        } catch (Throwable ignored) {}
                    } catch (Throwable ignored) {}
                };
                h.postDelayed(resetTabBtn, 120L);
                h.postDelayed(resetTabBtn, 420L);
            } catch (Throwable ignored) {}

            try {
                String msg = closedBgTabs > 0
                        ? String.format(SBrowserXStrings.getAppLocale(),
                                SBrowserXStrings.get(SBrowserXStrings.HOME_LONG_PRESS_TOAST_CLOSED), closedBgTabs)
                        : SBrowserXStrings.get(SBrowserXStrings.HOME_LONG_PRESS_TOAST_RELOADED);
                android.widget.Toast.makeText(ctx, msg, android.widget.Toast.LENGTH_SHORT).show();
            } catch (Throwable ignored) {}

            return true;
        } catch (Throwable t) {
            Log.e(TAG, "performCloseBgTabsAndOpenStartPage failed", t);
            return false;
        }
    }

    /**
     * Styles a short One UI preference summary in the native Samsung One UI accent blue.
     */
    private static int[] sCachedSamsungPalette = null;
    public static void invalidateSamsungPaletteCache() {
        sCachedSamsungPalette = null;
        sCachedSamsungPaletteTime = 0L;
    }
    private static long sCachedSamsungPaletteTime = 0L;

    private static int[] getSamsungWallpaperPalette(Context ctx) {
        if (ctx == null) return null;
        long now = android.os.SystemClock.uptimeMillis();
        if (sCachedSamsungPalette != null && (now - sCachedSamsungPaletteTime) < 1500L) {
            return sCachedSamsungPalette;
        }
        try {
            android.content.ContentResolver cr = ctx.getContentResolver();
            int state = android.provider.Settings.System.getInt(cr, "wallpapertheme_state", 0);
            if (state != 1) {
                sCachedSamsungPalette = null;
                sCachedSamsungPaletteTime = now;
                return null;
            }
            String raw = android.provider.Settings.System.getString(cr, "wallpapertheme_color");
            if (raw == null || raw.isEmpty()) return null;
            raw = raw.trim();
            if (raw.startsWith("[")) raw = raw.substring(1);
            if (raw.endsWith("]")) raw = raw.substring(0, raw.length() - 1);
            String[] parts = raw.split(",");
            if (parts.length < 13) return null;
            int[] pal = new int[13];
            for (int i = 0; i < 13; i++) {
                pal[i] = (Integer.parseInt(parts[i].trim()) | 0xFF000000);
            }
            sCachedSamsungPalette = pal;
            sCachedSamsungPaletteTime = now;
            return pal;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * Exact Samsung One UI 8 accent color for text, links, titles, summary values, and icons.
     * Matches One UI Settings directly via wallpapertheme_color[8] (shade 600) in light mode
     * and wallpapertheme_color[5] (shade 300) in dark mode.
     */
    public static int getMaterialYouAccentColor(Context ctx) {
        if (ctx == null || android.os.Build.VERSION.SDK_INT < 31) return 0;
        try {
            if (!SBrowserXPrefs.isMaterialYouAccentEnabled(ctx)) return 0;
            boolean night = isBrowserNightMode(ctx);
            int[] pal = getSamsungWallpaperPalette(ctx);
            if (pal != null) {
                return night ? pal[5] : pal[8];
            }
            int resId = night
                    ? android.R.color.system_accent1_300
                    : android.R.color.system_accent1_600;
            return (ctx.getColor(resId) | 0xFF000000);
        } catch (Throwable ignored) {
            return 0;
        }
    }

    /**
     * Exact Samsung One UI 8 control color for active Switch tracks, Slider active progress,
     * and Slider thumb ring. Matches One UI 8 Settings screenshots directly via
     * wallpapertheme_color[5] (shade 300).
     */
    public static int getMaterialYouControlColor(Context ctx) {
        if (ctx == null || android.os.Build.VERSION.SDK_INT < 31) return 0;
        try {
            if (!SBrowserXPrefs.isMaterialYouAccentEnabled(ctx)) return 0;
            int[] pal = getSamsungWallpaperPalette(ctx);
            if (pal != null) {
                return pal[5];
            }
            return (ctx.getColor(android.R.color.system_accent1_300) | 0xFF000000);
        } catch (Throwable ignored) {
            return 0;
        }
    }

    /**
     * Soft inactive track background color for One UI 8 sliders.
     */
    public static int getMaterialYouTrackBgColor(Context ctx, boolean night) {
        if (ctx == null || android.os.Build.VERSION.SDK_INT < 31) return 0;
        try {
            if (!SBrowserXPrefs.isMaterialYouAccentEnabled(ctx)) return 0;
            int[] pal = getSamsungWallpaperPalette(ctx);
            if (pal != null) {
                if (night) {
                    return (pal[5] & 0x00FFFFFF) | 0x38000000;
                }
                return pal[3];
            }
            int base = ctx.getColor(android.R.color.system_accent1_100) | 0xFF000000;
            return night ? ((base & 0x00FFFFFF) | 0x38000000) : base;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    public static int getUiAccentColor(Context ctx) {
        int my = getMaterialYouAccentColor(ctx);
        if (my != 0) return my;
        boolean night = ctx != null && isBrowserNightMode(ctx);
        return night ? 0xFF3E91FF : 0xFF0381FE;
    }

    private static final java.util.WeakHashMap<Activity, Boolean> sMySettingsAttached = new java.util.WeakHashMap<>();
    private static final int TAG_MY_TINT_KEY = 0x53425821;
    public static final int TAG_ONEUI_SWITCH_KEY = 0x53425822;
    public static final int TAG_ONEUI_SEEKBAR_KEY = 0x53425824;
    private static final int TAG_MY_MENU_WATCH = 0x53425825;
    private static final int TAG_MY_ORIG_COLOR = 0x53425826;
    private static final int TAG_SB_LAST_PROG = 0x53425827;
    private static final int TAG_MY_DECOR_ACCENT = 0x53425828;
    private static final int TAG_SB_LIVE_TOUCH = 0x53425829;
    private static java.lang.reflect.Method sCachedGetProgressMethod = null;
    private static int sCachedMyKey = 0;
    private static android.content.res.ColorStateList sCachedTrackCsl = null;
    private static android.content.res.ColorStateList sCachedThumbCsl = null;
    private static android.content.res.ColorStateList sCachedSolidCsl = null;

    private static void ensureMyTintCache(int accent, boolean night) {
        int key = accent ^ (night ? 0x00010101 : 0);
        if (sCachedMyKey == key && sCachedTrackCsl != null && sCachedThumbCsl != null && sCachedSolidCsl != null) {
            return;
        }
        int[][] states = new int[][] {
            new int[] { android.R.attr.state_checked },
            new int[] {}
        };
        int uncheckedTrack = night ? 0xFF5A5A63 : 0xFF8D8D94;
        sCachedTrackCsl = new android.content.res.ColorStateList(states, new int[] { accent, uncheckedTrack });
        sCachedThumbCsl = android.content.res.ColorStateList.valueOf(0xFFFFFFFF);
        sCachedSolidCsl = android.content.res.ColorStateList.valueOf(accent);
        sCachedMyKey = key;
    }

    private static boolean isOneUiBlueColor(int color) {
        int a = (color >>> 24) & 0xFF;
        if (a < 0x80) return false;
        int r = (color >>> 16) & 0xFF;
        int g = (color >>> 8) & 0xFF;
        int b = color & 0xFF;
        return (r <= 140) && (b >= 115) && (b - r >= 45) && (b - g >= 18);
    }

    private static boolean isSemanticColoredBarIcon(View v, Context ctx) {
        try {
            int id = v.getId();
            if (id == View.NO_ID || ctx == null) return false;
            String name = ctx.getResources().getResourceEntryName(id);
            if (name == null) return false;
            String low = name.toLowerCase(java.util.Locale.ROOT);
            return low.contains("adblock") || low.contains("blocker") || low.contains("ad_block")
                    || low.contains("shield") || low.contains("protect") || low.contains("security")
                    || low.contains("privacy") || low.contains("favicon") || low.contains("badge")
                    || low.contains("logo") || low.contains("dot")
                    || low.contains("extension_icon") || low.contains("extension_button")
                    || low.contains("search_icon") || low.contains("engine_icon")
                    || low.contains("search_engine_icon") || low.contains("drag_grab_handle");
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static final int TAG_MY_BAR_WATCH = 0x53425823;

    private static boolean isMoreMenuExtensionOrColoredRow(View v, Context ctx) {
        if (v == null || ctx == null) return false;
        try {
            int id = v.getId();
            if (id != View.NO_ID) {
                String name = ctx.getResources().getResourceEntryName(id);
                if (name != null) {
                    String low = name.toLowerCase(java.util.Locale.ROOT);
                    if (low.contains("extension") || low.contains("addon") || low.contains("favicon")
                            || low.contains("header") || low.contains("share")
                            || low.contains("adblock") || low.contains("blocker")
                            || low.contains("shield") || low.contains("protect")
                            || low.contains("security") || low.contains("privacy")) {
                        return true;
                    }
                }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    private static boolean isMonochromeDrawable(android.graphics.drawable.Drawable d) {
        if (d == null) return false;
        if (!(d instanceof android.graphics.drawable.BitmapDrawable)) return true;
        try {
            android.graphics.Bitmap bmp = ((android.graphics.drawable.BitmapDrawable) d).getBitmap();
            if (bmp == null || bmp.isRecycled()) return true;
            int w = bmp.getWidth();
            int h = bmp.getHeight();
            if (w <= 0 || h <= 0) return true;
            int stepX = Math.max(1, w / 6);
            int stepY = Math.max(1, h / 6);
            int colored = 0;
            int opaque = 0;
            for (int y = 0; y < h; y += stepY) {
                for (int x = 0; x < w; x += stepX) {
                    int px = bmp.getPixel(x, y);
                    int a = (px >>> 24) & 0xFF;
                    if (a < 80) continue;
                    opaque++;
                    int r = (px >>> 16) & 0xFF;
                    int g = (px >>> 8) & 0xFF;
                    int b = px & 0xFF;
                    int maxDiff = Math.max(Math.abs(r - g), Math.max(Math.abs(r - b), Math.abs(g - b)));
                    if (maxDiff > 28) colored++;
                }
            }
            if (opaque == 0) return true;
            return colored * 4 < opaque;
        } catch (Throwable ignored) {
            return true;
        }
    }

    private static void revertMoreMenuIconsSafely(View node) {
        if (node == null) return;
        if (node instanceof android.widget.ImageView) {
            android.widget.ImageView iv = (android.widget.ImageView) node;
            if (iv.getTag(TAG_MY_TINT_KEY) != null) {
                iv.setTag(TAG_MY_TINT_KEY, null);
                try {
                    iv.clearColorFilter();
                    iv.setImageTintList(null);
                    android.graphics.drawable.Drawable d = iv.getDrawable();
                    if (d != null) {
                        d = d.mutate();
                        d.clearColorFilter();
                        d.setTintList(null);
                    }
                    iv.invalidate();
                } catch (Throwable ignored) {}
            }
            return;
        }
        if (node instanceof android.view.ViewGroup) {
            android.view.ViewGroup vg = (android.view.ViewGroup) node;
            for (int i = 0; i < vg.getChildCount(); i++) {
                revertMoreMenuIconsSafely(vg.getChildAt(i));
            }
        }
    }

    private static void tintMoreMenuIconsSafely(View node, Context ctx, int accent) {
        if (node == null || ctx == null || accent == 0) return;
        if (isMoreMenuExtensionOrColoredRow(node, ctx)) return;
        if (node instanceof android.widget.ImageView) {
            android.widget.ImageView iv = (android.widget.ImageView) node;
            if (!isSemanticColoredBarIcon(iv, ctx) && iv.getDrawable() != null) {
                if (!isMonochromeDrawable(iv.getDrawable())) return;
                boolean enabled = iv.isEnabled();
                if (iv.getParent() instanceof View && !((View) iv.getParent()).isEnabled()) {
                    enabled = false;
                }
                int iconColor = enabled ? accent : ((accent & 0x00FFFFFF) | 0x80000000);
                Integer key = Integer.valueOf(iconColor);
                android.content.res.ColorStateList curTl = iv.getImageTintList();
                boolean mmMismatch = (curTl == null || curTl.getDefaultColor() != iconColor || iv.getColorFilter() == null);
                if (mmMismatch || !key.equals(iv.getTag(TAG_MY_TINT_KEY))) {
                    iv.setTag(TAG_MY_TINT_KEY, key);
                    android.graphics.drawable.Drawable d = iv.getDrawable().mutate();
                    d.setTintList(null);
                    d.setColorFilter(iconColor, android.graphics.PorterDuff.Mode.SRC_IN);
                    iv.setImageTintList(android.content.res.ColorStateList.valueOf(iconColor));
                    iv.setColorFilter(iconColor, android.graphics.PorterDuff.Mode.SRC_IN);
                    iv.invalidate();
                }
            }
            return;
        }
        if (node instanceof android.view.ViewGroup) {
            android.view.ViewGroup vg = (android.view.ViewGroup) node;
            for (int i = 0; i < vg.getChildCount(); i++) {
                tintMoreMenuIconsSafely(vg.getChildAt(i), ctx, accent);
            }
        }
    }

    private static void runBrowserBarTintPass(View decor, Context ctx, String pkg) {
        if (decor == null || ctx == null || pkg == null) return;
        int accent = getMaterialYouAccentColor(ctx);
        try {
            String[] barNames = new String[] {
                "bottombar_layout", "bottombar_main_layout", "toolbar_compact",
                "bottombar_button_container", "bottombar_option_menu_container",
                "bottombar_settings_container", "bottombar_browsing_assist_container"
            };
            int tabBtnId = ctx.getResources().getIdentifier("bottombar_tab_button", "id", pkg);
            int tabBtnId2 = ctx.getResources().getIdentifier("tab_button", "id", pkg);
            int tabBtnId3 = ctx.getResources().getIdentifier("tabs_button", "id", pkg);
            int tabBtnId4 = ctx.getResources().getIdentifier("bottombar_button", "id", pkg);
            int tabsIconId = ctx.getResources().getIdentifier("tabs_icon", "id", pkg);
            int optMenuId = ctx.getResources().getIdentifier("bottombar_option_menu", "id", pkg);
            int settingsId = ctx.getResources().getIdentifier("bottombar_settings", "id", pkg);
            int assistId = ctx.getResources().getIdentifier("bottombar_browsing_assist", "id", pkg);
            for (String bn : barNames) {
                int bid = ctx.getResources().getIdentifier(bn, "id", pkg);
                if (bid == 0) continue;
                View bar = decor.findViewById(bid);
                if (bar == null) continue;
                Object prevTag = bar.getTag(TAG_MY_DECOR_ACCENT);
                int prevAccent = (prevTag instanceof Integer) ? ((Integer) prevTag).intValue() : 0;
                if (accent != 0) {
                    bar.setTag(TAG_MY_DECOR_ACCENT, Integer.valueOf(accent));
                    tintBrowserBarIconsRecursive(bar, ctx, accent, tabBtnId, tabBtnId2, tabBtnId3, tabBtnId4, false);
                    tintBottombarSpecialBackgrounds(bar, accent, tabsIconId, optMenuId, settingsId, assistId);
                } else if (prevAccent != 0) {
                    bar.setTag(TAG_MY_DECOR_ACCENT, Integer.valueOf(0));
                    revertBrowserBarIconsRecursive(bar);
                    revertBottombarSpecialBackgrounds(bar, tabsIconId, optMenuId, settingsId, assistId);
                }
            }
        } catch (Throwable ignored) {}
    }

    private static void tintBottombarSpecialBackgrounds(
            View root, int accent, int tabsIconId, int optMenuId, int settingsId, int assistId
    ) {
        if (root == null || accent == 0) return;
        int[] ids = new int[] { tabsIconId, optMenuId, settingsId, assistId };
        for (int id : ids) {
            if (id == 0) continue;
            View v = root.findViewById(id);
            if (v == null) continue;
            try {
                int color = v.isEnabled() ? accent : ((accent & 0x00FFFFFF) | 0x80000000);
                Integer key = Integer.valueOf(color);
                android.graphics.drawable.Drawable bg = v.getBackground();
                if (bg != null && !key.equals(v.getTag(TAG_MY_TINT_KEY))) {
                    v.setTag(TAG_MY_TINT_KEY, key);
                    bg = bg.mutate();
                    bg.setTintList(null);
                    bg.setTint(color);
                    v.setBackground(bg);
                }
                if (v instanceof android.widget.TextView) {
                    android.widget.TextView tv = (android.widget.TextView) v;
                    if (tv.getTag(TAG_MY_ORIG_COLOR) == null) {
                        tv.setTag(TAG_MY_ORIG_COLOR, Integer.valueOf(tv.getCurrentTextColor()));
                    }
                    if (tv.getCurrentTextColor() != color) {
                        tv.setTextColor(color);
                    }
                }
                v.invalidate();
            } catch (Throwable ignored) {}
        }
    }

    private static void revertBottombarSpecialBackgrounds(
            View root, int tabsIconId, int optMenuId, int settingsId, int assistId
    ) {
        if (root == null) return;
        int[] ids = new int[] { tabsIconId, optMenuId, settingsId, assistId };
        for (int id : ids) {
            if (id == 0) continue;
            View v = root.findViewById(id);
            if (v == null) continue;
            try {
                v.setTag(TAG_MY_TINT_KEY, null);
                android.graphics.drawable.Drawable bg = v.getBackground();
                if (bg != null) {
                    bg = bg.mutate();
                    bg.setTintList(null);
                    bg.clearColorFilter();
                    v.setBackground(bg);
                }
                if (v instanceof android.widget.TextView) {
                    Object orig = v.getTag(TAG_MY_ORIG_COLOR);
                    if (orig instanceof Integer) {
                        ((android.widget.TextView) v).setTextColor(((Integer) orig).intValue());
                    }
                }
                v.invalidate();
            } catch (Throwable ignored) {}
        }
    }

    public static void attachMaterialYouBrowserBars(final Activity act) {
        if (act == null || act.getWindow() == null) return;
        try {
            View decor = act.getWindow().getDecorView();
            String pkg = act.getPackageName();
            if (decor != null && pkg != null) {
                applyMaterialYouToBrowserBars(decor, act, pkg);
            }
        } catch (Throwable ignored) {}
    }

    private static void applyMaterialYouToBrowserBars(final View decor, final Context ctx, final String pkg) {
        if (decor == null || ctx == null || pkg == null) return;
        try {
            runBrowserBarTintPass(decor, ctx, pkg);
            decor.post(() -> runBrowserBarTintPass(decor, ctx, pkg));
            if (!Boolean.TRUE.equals(decor.getTag(TAG_MY_BAR_WATCH))) {
                decor.setTag(TAG_MY_BAR_WATCH, Boolean.TRUE);
                decor.getViewTreeObserver().addOnPreDrawListener(() -> {
                    runBrowserBarTintPass(decor, ctx, pkg);
                    return true;
                });
            }
        } catch (Throwable ignored) {}
    }

    private static boolean isTabCounterText(CharSequence cs) {
        if (cs == null) return false;
        String s = cs.toString().trim();
        if (s.isEmpty() || s.length() > 3) return false;
        if (":D".equals(s) || "∞".equals(s)) return true;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < '0' || c > '9') return false;
        }
        return true;
    }

    private static void revertBrowserBarIconsRecursive(View node) {
        if (node == null) return;
        if (node instanceof android.widget.ImageView) {
            android.widget.ImageView iv = (android.widget.ImageView) node;
            if (iv.getTag(TAG_MY_TINT_KEY) != null) {
                iv.setTag(TAG_MY_TINT_KEY, null);
                try {
                    iv.clearColorFilter();
                    iv.setImageTintList(null);
                    android.graphics.drawable.Drawable d = iv.getDrawable();
                    if (d != null) {
                        d = d.mutate();
                        d.clearColorFilter();
                        d.setTintList(null);
                    }
                    iv.invalidate();
                } catch (Throwable ignored) {}
            }
        } else if (node instanceof android.widget.TextView) {
            android.widget.TextView tv = (android.widget.TextView) node;
            if (tv.getTag(TAG_MY_TINT_KEY) != null) {
                tv.setTag(TAG_MY_TINT_KEY, null);
                try {
                    Object origObj = tv.getTag(TAG_MY_ORIG_COLOR);
                    if (origObj instanceof Integer) {
                        tv.setTextColor(((Integer) origObj).intValue());
                    }
                    tv.setCompoundDrawableTintList(null);
                    android.graphics.drawable.Drawable[] cdsRel = tv.getCompoundDrawablesRelative();
                    if (cdsRel != null) {
                        for (android.graphics.drawable.Drawable cd : cdsRel) {
                            if (cd != null) cd.mutate().clearColorFilter();
                        }
                    }
                    android.graphics.drawable.Drawable[] cdsAbs = tv.getCompoundDrawables();
                    if (cdsAbs != null) {
                        for (android.graphics.drawable.Drawable cd : cdsAbs) {
                            if (cd != null) cd.mutate().clearColorFilter();
                        }
                    }
                    tv.invalidate();
                } catch (Throwable ignored) {}
            }
        }
        if (node instanceof android.view.ViewGroup) {
            android.view.ViewGroup vg = (android.view.ViewGroup) node;
            for (int i = 0; i < vg.getChildCount(); i++) {
                revertBrowserBarIconsRecursive(vg.getChildAt(i));
            }
        }
    }

    private static void tintBrowserBarIconsRecursive(
            View node, Context ctx, int accent,
            int tabBtnId, int tabBtnId2, int tabBtnId3, int tabBtnId4,
            boolean insideTabBtn
    ) {
        if (node == null) return;
        int nid = node.getId();
        if (nid != View.NO_ID && isSemanticColoredBarIcon(node, ctx)) {
            return;
        }
        boolean inTab = insideTabBtn || (nid != View.NO_ID && (
                nid == tabBtnId || nid == tabBtnId2 || nid == tabBtnId3 || nid == tabBtnId4));
        if (node instanceof android.widget.ImageView) {
            android.widget.ImageView iv = (android.widget.ImageView) node;
            android.graphics.drawable.Drawable dRaw = iv.getDrawable();
            if (dRaw != null && isMonochromeDrawable(dRaw)) {
                boolean enabled = iv.isEnabled();
                int color = enabled ? accent : ((accent & 0x00FFFFFF) | 0x80000000);
                Integer key = Integer.valueOf(color);
                android.content.res.ColorStateList curTl = iv.getImageTintList();
                boolean tintMismatch = (curTl == null || curTl.getDefaultColor() != color);
                if (tintMismatch || iv.getColorFilter() == null || !key.equals(iv.getTag(TAG_MY_TINT_KEY))) {
                    iv.setTag(TAG_MY_TINT_KEY, key);
                    try {
                        android.graphics.drawable.Drawable d = dRaw.mutate();
                        d.setTintList(null);
                        d.setColorFilter(color, android.graphics.PorterDuff.Mode.SRC_IN);
                        iv.setImageTintMode(android.graphics.PorterDuff.Mode.SRC_IN);
                        iv.setImageTintList(android.content.res.ColorStateList.valueOf(color));
                        iv.setColorFilter(color, android.graphics.PorterDuff.Mode.SRC_IN);
                        iv.invalidate();
                    } catch (Throwable ignored) {}
                }
            }
        } else if (node instanceof android.widget.TextView) {
            android.widget.TextView tv = (android.widget.TextView) node;
            boolean enabled = tv.isEnabled();
            int color = enabled ? accent : ((accent & 0x00FFFFFF) | 0x80000000);
            Integer key = Integer.valueOf(color);
            if (inTab || isTabCounterText(tv.getText())) {
                if (tv.getTag(TAG_MY_ORIG_COLOR) == null) {
                    tv.setTag(TAG_MY_ORIG_COLOR, Integer.valueOf(tv.getCurrentTextColor()));
                }
                if (tv.getCurrentTextColor() != color || !key.equals(tv.getTag(TAG_MY_TINT_KEY))) {
                    tv.setTag(TAG_MY_TINT_KEY, key);
                    try {
                        tv.setTextColor(color);
                        tv.invalidate();
                    } catch (Throwable ignored) {}
                }
            }
            try {
                android.graphics.drawable.Drawable[] cdsRel = tv.getCompoundDrawablesRelative();
                boolean hasCd = false;
                if (cdsRel != null) {
                    for (android.graphics.drawable.Drawable cd : cdsRel) {
                        if (cd != null && isMonochromeDrawable(cd)) {
                            cd.mutate().setColorFilter(color, android.graphics.PorterDuff.Mode.SRC_IN);
                            hasCd = true;
                        }
                    }
                }
                android.graphics.drawable.Drawable[] cdsAbs = tv.getCompoundDrawables();
                if (cdsAbs != null) {
                    for (android.graphics.drawable.Drawable cd : cdsAbs) {
                        if (cd != null && isMonochromeDrawable(cd)) {
                            cd.mutate().setColorFilter(color, android.graphics.PorterDuff.Mode.SRC_IN);
                            hasCd = true;
                        }
                    }
                }
                if (hasCd) {
                    tv.setTag(TAG_MY_TINT_KEY, key);
                    tv.setCompoundDrawableTintList(android.content.res.ColorStateList.valueOf(color));
                    tv.invalidate();
                }
            } catch (Throwable ignored) {}
        }
        if (node instanceof android.view.ViewGroup) {
            android.view.ViewGroup vg = (android.view.ViewGroup) node;
            for (int i = 0; i < vg.getChildCount(); i++) {
                tintBrowserBarIconsRecursive(vg.getChildAt(i), ctx, accent, tabBtnId, tabBtnId2, tabBtnId3, tabBtnId4, inTab);
            }
        }
    }

    public static void syncSettingsMaterialYouNow(final Activity act) {
        if (act == null || act.getWindow() == null || act.isFinishing() || act.isDestroyed()) return;
        try {
            final View decor = act.getWindow().getDecorView();
            if (decor == null) return;
            final boolean night = isBrowserNightMode(act);
            final int cur = getMaterialYouAccentColor(act);
            Integer prev = (decor.getTag(TAG_MY_DECOR_ACCENT) instanceof Integer)
                    ? (Integer) decor.getTag(TAG_MY_DECOR_ACCENT) : null;
            int prevVal = prev != null ? prev.intValue() : -1;
            int curKey = cur ^ (night ? 0x00010101 : 0);
            if (cur != 0) {
                decor.setTag(TAG_MY_DECOR_ACCENT, Integer.valueOf(curKey));
                applyMaterialYouToSettingsTree(decor, cur, night);
            } else if (prevVal != 0 && prevVal != -1) {
                decor.setTag(TAG_MY_DECOR_ACCENT, Integer.valueOf(0));
                revertMaterialYouSettingsTree(decor, night);
            }
            // Always enforce exact One UI 8 geometry for ALL sliders & switches AND live percent sync (ON or OFF)
            enforceOneUi8ControlsAndLiveSliders(decor, cur, night);
        } catch (Throwable ignored) {}
    }

    private static void enforceOneUi8ControlsAndLiveSliders(View node, int myAccent, boolean night) {
        if (node == null) return;
        String clsName = node.getClass().getName();
        if (clsName.contains("SeekBar")) {
            int sbKey = myAccent ^ (night ? 0x00010101 : 0);
            Object curTag = node.getTag(TAG_ONEUI_SEEKBAR_KEY);
            if (!(curTag instanceof Integer) || ((Integer) curTag).intValue() != sbKey) {
                dev.vortexnode.sbrowserx.extension.settings.SBrowserXSettingsActivity
                        .styleAnyOneUiSeekBarView(node, night);
            }
            attachLiveSeekBarTouchSync(node);
            syncSeekBarLivePercent(node);
            return;
        }
        if (node instanceof android.widget.CompoundButton && (node instanceof android.widget.Switch || clsName.contains("Switch"))) {
            android.widget.CompoundButton cb = (android.widget.CompoundButton) node;
            int onCol = (myAccent != 0) ? getMaterialYouControlColor(cb.getContext()) : 0;
            if (onCol == 0) onCol = night ? 0xFF3E91FF : 0xFF0381FE;
            int offCol = night ? 0xFF5A5A63 : 0xFF8D8D94;
            int swStateKey = (onCol ^ (night ? 0x00010101 : 0))
                    ^ (cb.isChecked() ? 0x00202020 : 0)
                    ^ (cb.isEnabled() ? 0 : 0x00404040);
            Object curSwTag = cb.getTag(TAG_ONEUI_SWITCH_KEY);
            if (!(curSwTag instanceof Integer) || ((Integer) curSwTag).intValue() != swStateKey) {
                cb.setTag(TAG_ONEUI_SWITCH_KEY, Integer.valueOf(swStateKey));
                dev.vortexnode.sbrowserx.extension.settings.SBrowserXSettingsActivity
                        .applyOneUi8SwitchDrawables(cb, onCol, offCol, night);
            }
            return;
        }
        if (myAccent == 0 && node instanceof android.widget.TextView) {
            android.widget.TextView tv = (android.widget.TextView) node;
            int stockBlue = night ? 0xFF3E91FF : 0xFF0381FE;
            int curColor = tv.getCurrentTextColor();
            if (curColor != stockBlue && isOneUiBlueColor(curColor)) {
                tv.setTextColor(stockBlue);
                tv.setLinkTextColor(stockBlue);
                tv.invalidate();
            } else {
                android.content.res.ColorStateList lc = tv.getLinkTextColors();
                if (lc != null) {
                    int lcol = lc.getDefaultColor();
                    if (lcol != stockBlue && isOneUiBlueColor(lcol)) {
                        tv.setLinkTextColor(stockBlue);
                    }
                }
            }
            CharSequence cs = tv.getText();
            if (cs instanceof android.text.Spanned) {
                android.text.Spanned sd = (android.text.Spanned) cs;
                android.text.style.ForegroundColorSpan[] spans = sd.getSpans(
                        0, sd.length(), android.text.style.ForegroundColorSpan.class);
                if (spans != null && spans.length > 0) {
                    boolean needReplace = false;
                    for (android.text.style.ForegroundColorSpan span : spans) {
                        int sc = span.getForegroundColor();
                        if (sc != stockBlue && isOneUiBlueColor(sc)) {
                            needReplace = true;
                            break;
                        }
                    }
                    if (needReplace) {
                        android.text.Spannable sp = (cs instanceof android.text.Spannable)
                                ? (android.text.Spannable) cs
                                : new android.text.SpannableString(cs);
                        for (android.text.style.ForegroundColorSpan span : spans) {
                            int sc = span.getForegroundColor();
                            if (sc != stockBlue && isOneUiBlueColor(sc)) {
                                int st = sp.getSpanStart(span);
                                int en = sp.getSpanEnd(span);
                                int fl = sp.getSpanFlags(span);
                                if (st >= 0 && en > st) {
                                    sp.removeSpan(span);
                                    sp.setSpan(new android.text.style.ForegroundColorSpan(stockBlue), st, en, fl);
                                }
                            }
                        }
                        if (!(cs instanceof android.text.Spannable)) {
                            tv.setText(sp);
                        }
                        tv.invalidate();
                    }
                }
            }
            return;
        }
        if (node instanceof android.view.ViewGroup) {
            android.view.ViewGroup vg = (android.view.ViewGroup) node;
            for (int i = 0; i < vg.getChildCount(); i++) {
                enforceOneUi8ControlsAndLiveSliders(vg.getChildAt(i), myAccent, night);
            }
        }
    }

    private static void attachLiveSeekBarTouchSync(final View sb) {
        if (sb == null || Boolean.TRUE.equals(sb.getTag(TAG_SB_LIVE_TOUCH))) return;
        sb.setTag(TAG_SB_LIVE_TOUCH, Boolean.TRUE);
        try {
            sb.setOnTouchListener((v, ev) -> {
                if (ev != null) {
                    int a = ev.getActionMasked();
                    if (a == android.view.MotionEvent.ACTION_MOVE
                            || a == android.view.MotionEvent.ACTION_DOWN
                            || a == android.view.MotionEvent.ACTION_UP) {
                        syncSeekBarLivePercent(v);
                        v.postOnAnimation(() -> syncSeekBarLivePercent(v));
                    }
                }
                return false;
            });
        } catch (Throwable ignored) {}
    }

    private static void syncSeekBarLivePercent(View sb) {
        try {
            int curProg;
            if (sb instanceof android.widget.ProgressBar) {
                curProg = ((android.widget.ProgressBar) sb).getProgress();
            } else {
                if (sCachedGetProgressMethod == null) {
                    sCachedGetProgressMethod = sb.getClass().getMethod("getProgress");
                }
                Object res = sCachedGetProgressMethod.invoke(sb);
                if (!(res instanceof Integer)) return;
                curProg = ((Integer) res).intValue();
            }
            Object lastObj = sb.getTag(TAG_SB_LAST_PROG);
            if (lastObj instanceof Integer && ((Integer) lastObj).intValue() == curProg) {
                return;
            }
            sb.setTag(TAG_SB_LAST_PROG, Integer.valueOf(curProg));
            // Find sibling summary TextView whose text ends with '%' in the preference row
            android.view.ViewParent parent = sb.getParent();
            for (int depth = 0; depth < 3 && parent instanceof android.view.ViewGroup; depth++) {
                android.widget.TextView pctTv = findPercentSummaryTextView((android.view.ViewGroup) parent);
                if (pctTv != null) {
                    String newTxt = (curProg + 15) + "%";
                    if (!newTxt.contentEquals(pctTv.getText())) {
                        pctTv.setText(newTxt);
                        pctTv.invalidate();
                    }
                    return;
                }
                parent = parent.getParent();
            }
        } catch (Throwable ignored) {}
    }

    private static android.widget.TextView findPercentSummaryTextView(android.view.ViewGroup vg) {
        if (vg == null) return null;
        for (int i = 0; i < vg.getChildCount(); i++) {
            View ch = vg.getChildAt(i);
            if (ch instanceof android.widget.TextView) {
                CharSequence t = ((android.widget.TextView) ch).getText();
                if (t != null) {
                    String s = t.toString().trim();
                    if (s.length() >= 2 && s.length() <= 4 && s.endsWith("%")) {
                        boolean digits = true;
                        for (int k = 0; k < s.length() - 1; k++) {
                            char c = s.charAt(k);
                            if (c < '0' || c > '9') { digits = false; break; }
                        }
                        if (digits) return (android.widget.TextView) ch;
                    }
                }
            } else if (ch instanceof android.view.ViewGroup) {
                android.widget.TextView found = findPercentSummaryTextView((android.view.ViewGroup) ch);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static void revertMaterialYouSettingsTree(View node, boolean night) {
        if (node == null) return;
        int stockBlue = night ? 0xFF3E91FF : 0xFF0381FE;
        int offColor = night ? 0xFF5A5A63 : 0xFF8D8D94;
        try {
            if (node.getClass().getName().contains("SeekBar")) {
                return;
            }
            if (node instanceof android.widget.CompoundButton) {
                android.widget.CompoundButton cb = (android.widget.CompoundButton) node;
                Object swTag = node.getTag(TAG_ONEUI_SWITCH_KEY);
                Object myTag = node.getTag(TAG_MY_TINT_KEY);
                if (swTag != null || myTag != null) {
                    node.setTag(TAG_MY_TINT_KEY, null);
                    node.setTag(TAG_ONEUI_SWITCH_KEY, null);
                    String clsName = cb.getClass().getName();
                    if (cb instanceof android.widget.Switch || clsName.contains("Switch")) {
                        dev.vortexnode.sbrowserx.extension.settings.SBrowserXSettingsActivity
                                .applyOneUi8SwitchDrawables(cb, stockBlue, offColor, night);
                    } else {
                        int col = cb.isChecked() ? stockBlue : offColor;
                        android.content.res.ColorStateList btnCsl = android.content.res.ColorStateList.valueOf(col);
                        cb.setButtonTintList(btnCsl);
                        cb.setButtonTintMode(android.graphics.PorterDuff.Mode.SRC_IN);
                        try {
                            android.graphics.drawable.Drawable bd = cb.getButtonDrawable();
                            if (bd != null) {
                                bd = bd.mutate();
                                bd.setTintList(null);
                                bd.setColorFilter(col, android.graphics.PorterDuff.Mode.SRC_IN);
                                android.graphics.drawable.Drawable curBd = bd.getCurrent();
                                if (curBd != null && curBd != bd) {
                                    curBd = curBd.mutate();
                                    curBd.setTintList(null);
                                    curBd.setColorFilter(col, android.graphics.PorterDuff.Mode.SRC_IN);
                                }
                            }
                        } catch (Throwable ignored) {}
                    }
                    cb.invalidate();
                }
            } else if (node instanceof android.widget.ImageView) {
                android.widget.ImageView iv = (android.widget.ImageView) node;
                if (iv.getTag(TAG_MY_TINT_KEY) != null) {
                    iv.setTag(TAG_MY_TINT_KEY, null);
                    iv.clearColorFilter();
                    iv.setImageTintList(null);
                    android.graphics.drawable.Drawable d = iv.getDrawable();
                    if (d != null) {
                        d = d.mutate();
                        d.clearColorFilter();
                        d.setTintList(null);
                    }
                    iv.invalidate();
                }
            } else if (node instanceof android.widget.TextView) {
                android.widget.TextView tv = (android.widget.TextView) node;
                Object origObj = tv.getTag(TAG_MY_ORIG_COLOR);
                boolean hadTag = tv.getTag(TAG_MY_TINT_KEY) != null;
                if (origObj instanceof Integer) {
                    int orig = ((Integer) origObj).intValue();
                    tv.setTag(TAG_MY_TINT_KEY, null);
                    tv.setTextColor(isOneUiBlueColor(orig) ? stockBlue : orig);
                    tv.setLinkTextColor(stockBlue);
                    if (tv.getClass().getName().contains("ActionMenuItemView")) {
                        tv.setCompoundDrawableTintList(null);
                        android.graphics.drawable.Drawable[] cdsRel = tv.getCompoundDrawablesRelative();
                        if (cdsRel != null) {
                            for (android.graphics.drawable.Drawable cd : cdsRel) {
                                if (cd != null) cd.mutate().clearColorFilter();
                            }
                        }
                        android.graphics.drawable.Drawable[] cdsAbs = tv.getCompoundDrawables();
                        if (cdsAbs != null) {
                            for (android.graphics.drawable.Drawable cd : cdsAbs) {
                                if (cd != null) cd.mutate().clearColorFilter();
                            }
                        }
                    }
                    tv.invalidate();
                } else if (hadTag || isOneUiBlueColor(tv.getCurrentTextColor())) {
                    tv.setTag(TAG_MY_TINT_KEY, null);
                    tv.setTextColor(stockBlue);
                    tv.setLinkTextColor(stockBlue);
                    tv.invalidate();
                }
                CharSequence cs = tv.getText();
                if (cs instanceof android.text.Spanned) {
                    android.text.Spanned sd = (android.text.Spanned) cs;
                    android.text.style.ForegroundColorSpan[] spans = sd.getSpans(
                            0, sd.length(), android.text.style.ForegroundColorSpan.class);
                    if (spans != null && spans.length > 0) {
                        boolean needReplace = false;
                        for (android.text.style.ForegroundColorSpan span : spans) {
                            if (isOneUiBlueColor(span.getForegroundColor())) {
                                needReplace = true;
                                break;
                            }
                        }
                        if (needReplace) {
                            android.text.Spannable sp = (cs instanceof android.text.Spannable)
                                    ? (android.text.Spannable) cs
                                    : new android.text.SpannableString(cs);
                            for (android.text.style.ForegroundColorSpan span : spans) {
                                if (isOneUiBlueColor(span.getForegroundColor())) {
                                    int st = sp.getSpanStart(span);
                                    int en = sp.getSpanEnd(span);
                                    int fl = sp.getSpanFlags(span);
                                    if (st >= 0 && en > st) {
                                        sp.removeSpan(span);
                                        sp.setSpan(new android.text.style.ForegroundColorSpan(stockBlue), st, en, fl);
                                    }
                                }
                            }
                            if (!(cs instanceof android.text.Spannable)) {
                                tv.setText(sp);
                            }
                            tv.invalidate();
                        }
                    }
                }
            }
        } catch (Throwable ignored) {}
        if (node instanceof android.view.ViewGroup) {
            android.view.ViewGroup vg = (android.view.ViewGroup) node;
            for (int i = 0; i < vg.getChildCount(); i++) {
                revertMaterialYouSettingsTree(vg.getChildAt(i), night);
            }
        }
    }

    public static void attachMaterialYouSettingsTint(final Activity act) {
        if (act == null || act.getWindow() == null) return;
        try {
            final View decor = act.getWindow().getDecorView();
            if (decor == null) return;
            decor.post(() -> syncSettingsMaterialYouNow(act));
            decor.postDelayed(() -> syncSettingsMaterialYouNow(act), 140L);
            synchronized (sMySettingsAttached) {
                if (Boolean.TRUE.equals(sMySettingsAttached.get(act))) return;
                sMySettingsAttached.put(act, Boolean.TRUE);
            }
            decor.getViewTreeObserver().addOnGlobalLayoutListener(() -> syncSettingsMaterialYouNow(act));
            decor.getViewTreeObserver().addOnScrollChangedListener(() -> syncSettingsMaterialYouNow(act));
            decor.getViewTreeObserver().addOnPreDrawListener(() -> {
                syncSettingsMaterialYouNow(act);
                return true;
            });
        } catch (Throwable ignored) {}
    }

    private static void applyDirectSwitchColors(android.widget.CompoundButton cb, int accent, boolean night) {
        int offColor = night ? 0xFF5A5A63 : 0xFF8D8D94;
        String clsName = cb.getClass().getName();
        if (cb instanceof android.widget.Switch || clsName.contains("Switch")) {
            dev.vortexnode.sbrowserx.extension.settings.SBrowserXSettingsActivity
                    .applyOneUi8SwitchDrawables(cb, accent, offColor, night);
            return;
        }
        boolean checked = cb.isChecked();
        int trackColor = checked ? accent : offColor;
        boolean handledTrack = false;
        try {
            android.graphics.drawable.Drawable track = null;
            if (cb instanceof android.widget.Switch) {
                track = ((android.widget.Switch) cb).getTrackDrawable();
                if (track != null) {
                    ((android.widget.Switch) cb).setTrackTintList(null);
                    ((android.widget.Switch) cb).setThumbTintList(null);
                }
            } else {
                Object td = cb.getClass().getMethod("getTrackDrawable").invoke(cb);
                if (td instanceof android.graphics.drawable.Drawable) {
                    track = (android.graphics.drawable.Drawable) td;
                }
                try {
                    cb.getClass().getMethod("setTrackTintList", android.content.res.ColorStateList.class)
                            .invoke(cb, (Object) null);
                } catch (Throwable ignored) {}
                try {
                    cb.getClass().getMethod("setThumbTintList", android.content.res.ColorStateList.class)
                            .invoke(cb, (Object) null);
                } catch (Throwable ignored) {}
            }
            if (track != null) {
                track = track.mutate();
                track.setTintList(null);
                track.setColorFilter(trackColor, android.graphics.PorterDuff.Mode.SRC_IN);
                android.graphics.drawable.Drawable curTrack = track.getCurrent();
                if (curTrack != null && curTrack != track) {
                    curTrack = curTrack.mutate();
                    curTrack.setTintList(null);
                    curTrack.setColorFilter(trackColor, android.graphics.PorterDuff.Mode.SRC_IN);
                }
                handledTrack = true;
            }
            android.graphics.drawable.Drawable thumb = null;
            if (cb instanceof android.widget.Switch) {
                thumb = ((android.widget.Switch) cb).getThumbDrawable();
            } else {
                try {
                    Object th = cb.getClass().getMethod("getThumbDrawable").invoke(cb);
                    if (th instanceof android.graphics.drawable.Drawable) {
                        thumb = (android.graphics.drawable.Drawable) th;
                    }
                } catch (Throwable ignored) {}
            }
            if (thumb != null) {
                thumb = thumb.mutate();
                thumb.setTintList(null);
                thumb.setColorFilter(0xFFFFFFFF, android.graphics.PorterDuff.Mode.SRC_IN);
                android.graphics.drawable.Drawable curThumb = thumb.getCurrent();
                if (curThumb != null && curThumb != thumb) {
                    curThumb = curThumb.mutate();
                    curThumb.setTintList(null);
                    curThumb.setColorFilter(0xFFFFFFFF, android.graphics.PorterDuff.Mode.SRC_IN);
                }
            }
        } catch (Throwable ignored) {}
        if (!handledTrack) {
            android.content.res.ColorStateList btnCsl = android.content.res.ColorStateList.valueOf(trackColor);
            cb.setButtonTintList(btnCsl);
            cb.setButtonTintMode(android.graphics.PorterDuff.Mode.SRC_IN);
            try {
                android.graphics.drawable.Drawable bd = cb.getButtonDrawable();
                if (bd != null) {
                    bd = bd.mutate();
                    bd.setTintList(null);
                    bd.setColorFilter(trackColor, android.graphics.PorterDuff.Mode.SRC_IN);
                    android.graphics.drawable.Drawable curBd = bd.getCurrent();
                    if (curBd != null && curBd != bd) {
                        curBd = curBd.mutate();
                        curBd.setTintList(null);
                        curBd.setColorFilter(trackColor, android.graphics.PorterDuff.Mode.SRC_IN);
                    }
                }
            } catch (Throwable ignored) {}
        }
        cb.invalidate();
    }

    private static boolean isSettingsToolbarView(View v) {
        if (v == null) return false;
        String cls = v.getClass().getName();
        if (cls.contains("Toolbar") || cls.contains("ActionBarContainer") || cls.contains("CollapsingToolbarLayout")) {
            return true;
        }
        try {
            int id = v.getId();
            if (id != View.NO_ID) {
                String entry = v.getResources().getResourceEntryName(id);
                if (entry != null) {
                    String low = entry.toLowerCase(java.util.Locale.ROOT);
                    if (low.equals("toolbar") || low.equals("action_bar") || low.contains("action_bar_title")
                            || low.contains("sesl_floating_toolbar") || low.contains("collapsing_app_bar")) {
                        return true;
                    }
                }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    private static boolean isInsideScrollList(View v) {
        if (v == null) return false;
        android.view.ViewParent vp = v.getParent();
        while (vp != null) {
            if (vp instanceof android.widget.AbsListView
                    || vp.getClass().getName().contains("RecyclerView")) {
                return true;
            }
            vp = vp.getParent();
        }
        return false;
    }

    private static boolean isToolbarNavOrSearchControl(View v) {
        if (v == null) return false;
        // Never treat list rows, search engine icons, or drag handles inside RecyclerView/ListView as toolbar controls.
        if (isSemanticColoredBarIcon(v, v.getContext()) || isInsideScrollList(v)) return false;
        String cls = v.getClass().getName();
        if (cls.contains("ActionMenuItemView")) return true;
        try {
            CharSequence cd = v.getContentDescription();
            if (cd != null) {
                String low = cd.toString().toLowerCase(java.util.Locale.ROOT);
                if (low.contains("search") || low.contains("поиск")
                        || low.contains("navigate up") || low.contains("back") || low.contains("назад")
                        || low.contains("перейти вверх")) {
                    return true;
                }
            }
            int id = v.getId();
            if (id != View.NO_ID) {
                String entry = v.getResources().getResourceEntryName(id);
                if (entry != null) {
                    String low = entry.toLowerCase(java.util.Locale.ROOT);
                    if (low.contains("search") || low.contains("back") || low.contains("up_btn")
                            || low.contains("navigation") || low.contains("home")
                            || low.contains("action_search") || low.contains("menu_search")
                            || low.contains("floating_search") || low.contains("search_button")) {
                        return true;
                    }
                }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    private static void tintSettingsToolbarRecursive(View node, int accent, Integer tintKey) {
        if (node == null || accent == 0) return;
        try {
            if (node instanceof android.widget.ImageView) {
                android.widget.ImageView iv = (android.widget.ImageView) node;
                if (isSemanticColoredBarIcon(iv, iv.getContext()) || isInsideScrollList(iv)) {
                    return;
                }
                android.graphics.drawable.Drawable d = iv.getDrawable();
                if (d != null && isMonochromeDrawable(d)) {
                    android.content.res.ColorStateList tl = iv.getImageTintList();
                    if (tl == null || tl.getDefaultColor() != accent || !tintKey.equals(iv.getTag(TAG_MY_TINT_KEY))) {
                        iv.setTag(TAG_MY_TINT_KEY, tintKey);
                        d = d.mutate();
                        d.setTintList(null);
                        d.setColorFilter(accent, android.graphics.PorterDuff.Mode.SRC_IN);
                        iv.setImageTintList(android.content.res.ColorStateList.valueOf(accent));
                        iv.setColorFilter(accent, android.graphics.PorterDuff.Mode.SRC_IN);
                        iv.invalidate();
                    }
                }
            } else if (node instanceof android.widget.TextView) {
                android.widget.TextView tv = (android.widget.TextView) node;
                String cls = tv.getClass().getName();
                if (cls.contains("ActionMenuItemView")) {
                    tv.setTextColor(accent);
                    tv.setCompoundDrawableTintList(android.content.res.ColorStateList.valueOf(accent));
                    tv.setCompoundDrawableTintMode(android.graphics.PorterDuff.Mode.SRC_IN);
                    android.graphics.drawable.Drawable[] cdsRel = tv.getCompoundDrawablesRelative();
                    if (cdsRel != null) {
                        for (android.graphics.drawable.Drawable cd : cdsRel) {
                            if (cd != null) {
                                cd = cd.mutate();
                                cd.setTintList(null);
                                cd.setColorFilter(accent, android.graphics.PorterDuff.Mode.SRC_IN);
                            }
                        }
                    }
                    android.graphics.drawable.Drawable[] cdsAbs = tv.getCompoundDrawables();
                    if (cdsAbs != null) {
                        for (android.graphics.drawable.Drawable cd : cdsAbs) {
                            if (cd != null) {
                                cd = cd.mutate();
                                cd.setTintList(null);
                                cd.setColorFilter(accent, android.graphics.PorterDuff.Mode.SRC_IN);
                            }
                        }
                    }
                    try {
                        java.lang.reflect.Field fIcon = null;
                        Class<?> c = tv.getClass();
                        while (c != null && fIcon == null) {
                            try { fIcon = c.getDeclaredField("mIcon"); } catch (NoSuchFieldException ignored) {}
                            c = c.getSuperclass();
                        }
                        if (fIcon != null) {
                            fIcon.setAccessible(true);
                            Object ico = fIcon.get(tv);
                            if (ico instanceof android.graphics.drawable.Drawable) {
                                android.graphics.drawable.Drawable idr = ((android.graphics.drawable.Drawable) ico).mutate();
                                idr.setTintList(null);
                                idr.setColorFilter(accent, android.graphics.PorterDuff.Mode.SRC_IN);
                            }
                        }
                    } catch (Throwable ignored) {}
                    tv.invalidate();
                } else {
                    if (tv.getTag(TAG_MY_ORIG_COLOR) == null) {
                        tv.setTag(TAG_MY_ORIG_COLOR, Integer.valueOf(tv.getCurrentTextColor()));
                    }
                    if (tv.getCurrentTextColor() != accent) {
                        tv.setTag(TAG_MY_TINT_KEY, tintKey);
                        tv.setTextColor(accent);
                        tv.invalidate();
                    }
                }
            }
        } catch (Throwable ignored) {}
        if (node instanceof android.view.ViewGroup) {
            android.view.ViewGroup vg = (android.view.ViewGroup) node;
            for (int i = 0; i < vg.getChildCount(); i++) {
                tintSettingsToolbarRecursive(vg.getChildAt(i), accent, tintKey);
            }
        }
    }

    private static void applyMaterialYouToSettingsTree(View node, int accent, boolean night) {
        if (node == null || accent == 0) return;
        ensureMyTintCache(accent, night);
        final Integer tintKey = Integer.valueOf(sCachedMyKey);
        try {
            if (isSettingsToolbarView(node)) {
                tintSettingsToolbarRecursive(node, accent, tintKey);
                return;
            }
            if (isToolbarNavOrSearchControl(node)) {
                if (node instanceof android.widget.ImageView
                        || node.getClass().getName().contains("ActionMenuItemView")) {
                    tintSettingsToolbarRecursive(node, accent, tintKey);
                    return;
                }
            }
            if (node.getClass().getName().contains("SeekBar")) {
                Object customSbTag = node.getTag(TAG_ONEUI_SEEKBAR_KEY);
                if (!(customSbTag instanceof Integer) || !tintKey.equals(customSbTag)) {
                    dev.vortexnode.sbrowserx.extension.settings.SBrowserXSettingsActivity
                            .styleAnyOneUiSeekBarView(node, night);
                }
                return;
            }
            if (node instanceof android.widget.CompoundButton) {
                android.widget.CompoundButton cb = (android.widget.CompoundButton) node;
                // Preserve custom One UI 8 StateListDrawable switches styled by SBrowserXSettingsActivity
                Object customSwTag = node.getTag(TAG_ONEUI_SWITCH_KEY);
                if (customSwTag instanceof Integer && node instanceof android.widget.Switch) {
                    if (!tintKey.equals(customSwTag)) {
                        dev.vortexnode.sbrowserx.extension.settings.SBrowserXSettingsActivity
                                .styleOneUiBlueSwitch((android.widget.Switch) node, night);
                    }
                } else {
                    int stateKey = sCachedMyKey ^ (cb.isChecked() ? 0x00202020 : 0) ^ (cb.isEnabled() ? 0 : 0x00404040);
                    Integer stateKeyObj = Integer.valueOf(stateKey);
                    Object applied = node.getTag(TAG_MY_TINT_KEY);
                    if (!stateKeyObj.equals(applied)) {
                        node.setTag(TAG_MY_TINT_KEY, stateKeyObj);
                        int ctrlCol = getMaterialYouControlColor(cb.getContext());
                        applyDirectSwitchColors(cb, ctrlCol != 0 ? ctrlCol : accent, night);
                    }
                }
            } else if (node instanceof android.widget.ProgressBar) {
                android.widget.ProgressBar pb = (android.widget.ProgressBar) node;
                if (pb instanceof android.widget.SeekBar) {
                    Object customSbTag = node.getTag(TAG_ONEUI_SEEKBAR_KEY);
                    if (!(customSbTag instanceof Integer) || !tintKey.equals(customSbTag)) {
                        dev.vortexnode.sbrowserx.extension.settings.SBrowserXSettingsActivity
                                .styleOneUiSeekBar((android.widget.SeekBar) pb, night);
                    }
                    return;
                }
                Object applied = node.getTag(TAG_MY_TINT_KEY);
                if (!tintKey.equals(applied)) {
                    node.setTag(TAG_MY_TINT_KEY, tintKey);
                    pb.setProgressTintList(sCachedSolidCsl);
                    pb.setIndeterminateTintList(sCachedSolidCsl);
                    if (pb instanceof android.widget.AbsSeekBar) {
                        android.widget.AbsSeekBar sb = (android.widget.AbsSeekBar) pb;
                        sb.setThumbTintList(sCachedSolidCsl);
                        android.graphics.drawable.Drawable thumb = sb.getThumb();
                        if (thumb != null) {
                            thumb = thumb.mutate();
                            thumb.setTintList(sCachedSolidCsl);
                            thumb.setColorFilter(accent, android.graphics.PorterDuff.Mode.SRC_IN);
                        }
                    }
                    android.graphics.drawable.Drawable pd = pb.getProgressDrawable();
                    if (pd != null) {
                        pd = pd.mutate();
                        if (pd instanceof android.graphics.drawable.LayerDrawable) {
                            android.graphics.drawable.LayerDrawable ld = (android.graphics.drawable.LayerDrawable) pd;
                            android.graphics.drawable.Drawable prog = ld.findDrawableByLayerId(android.R.id.progress);
                            if (prog != null) {
                                prog = prog.mutate();
                                prog.setTintList(null);
                                prog.setColorFilter(accent, android.graphics.PorterDuff.Mode.SRC_IN);
                                if (prog instanceof android.graphics.drawable.DrawableWrapper) {
                                    android.graphics.drawable.Drawable inner = ((android.graphics.drawable.DrawableWrapper) prog).getDrawable();
                                    if (inner != null) {
                                        inner = inner.mutate();
                                        inner.setTintList(null);
                                        inner.setColorFilter(accent, android.graphics.PorterDuff.Mode.SRC_IN);
                                    }
                                }
                            }
                            android.graphics.drawable.Drawable sec = ld.findDrawableByLayerId(android.R.id.secondaryProgress);
                            if (sec != null) {
                                sec = sec.mutate();
                                sec.setTintList(sCachedSolidCsl);
                            }
                        }
                        pb.setProgressDrawable(pd);
                    }
                    pb.setProgressTintMode(android.graphics.PorterDuff.Mode.SRC_IN);
                    pb.refreshDrawableState();
                    pb.invalidate();
                }
            } else if (node instanceof android.widget.ImageView) {
                android.widget.ImageView iv = (android.widget.ImageView) node;
                Object applied = node.getTag(TAG_MY_TINT_KEY);
                if (!tintKey.equals(applied)) {
                    if (isSemanticColoredBarIcon(iv, iv.getContext())) {
                        return;
                    }
                    boolean shouldTint = false;
                    android.content.res.ColorStateList tl = iv.getImageTintList();
                    if (tl != null && isOneUiBlueColor(tl.getDefaultColor())) {
                        shouldTint = true;
                    } else {
                        // Top toolbar / floating search magnifying glass / back / info icons in top 110dp
                        // Skip rows inside RecyclerView / AbsListView so scrolling never permanently tints list/favicon icons.
                        try {
                            boolean insideScrollList = false;
                            android.view.ViewParent vp = iv.getParent();
                            while (vp != null) {
                                String pn = vp.getClass().getName();
                                if (vp instanceof android.widget.AbsListView
                                        || pn.contains("RecyclerView")) {
                                    insideScrollList = true;
                                    break;
                                }
                                vp = vp.getParent();
                            }
                            if (!insideScrollList) {
                                float d = iv.getResources().getDisplayMetrics().density;
                                int w = iv.getWidth();
                                int h = iv.getHeight();
                                if (w > 0 && h > 0 && w <= Math.round(56f * d) && h <= Math.round(56f * d)) {
                                    int[] loc = new int[2];
                                    iv.getLocationInWindow(loc);
                                    if (loc[1] >= 0 && loc[1] <= Math.round(110f * d) && isMonochromeDrawable(iv.getDrawable())) {
                                        shouldTint = true;
                                    }
                                }
                            }
                        } catch (Throwable ignored) {}
                        try {
                            int id = iv.getId();
                            if (id != View.NO_ID) {
                                String entry = iv.getResources().getResourceEntryName(id);
                                if (entry != null) {
                                    String low = entry.toLowerCase(java.util.Locale.ROOT);
                                    if (low.contains("setting") || low.contains("gear")
                                            || low.contains("quick_access_icon")
                                            || low.contains("radio_icon")
                                            || low.contains("icon_widget")
                                            || low.contains("option")
                                            || low.contains("widget_frame")) {
                                        shouldTint = true;
                                    }
                                }
                            }
                        } catch (Throwable ignored) {}
                    }
                    if (shouldTint) {
                        node.setTag(TAG_MY_TINT_KEY, tintKey);
                        android.graphics.drawable.Drawable d = iv.getDrawable();
                        if (d != null) {
                            d = d.mutate();
                            d.setTintList(null);
                            d.setColorFilter(accent, android.graphics.PorterDuff.Mode.SRC_IN);
                        }
                        iv.setImageTintList(sCachedSolidCsl);
                        iv.setColorFilter(accent, android.graphics.PorterDuff.Mode.SRC_IN);
                        iv.invalidate();
                    }
                }
            } else if (node instanceof android.widget.TextView) {
                android.widget.TextView tv = (android.widget.TextView) node;
                boolean changedTv = false;
                int curColor = tv.getCurrentTextColor();
                android.content.res.ColorStateList textCsl = tv.getTextColors();
                if (isOneUiBlueColor(curColor)
                        || (textCsl != null && isOneUiBlueColor(textCsl.getDefaultColor()))) {
                    if (tv.getTag(TAG_MY_ORIG_COLOR) == null) {
                        tv.setTag(TAG_MY_ORIG_COLOR, Integer.valueOf(curColor));
                    }
                    tv.setTag(TAG_MY_TINT_KEY, tintKey);
                    tv.setTextColor(accent);
                    changedTv = true;
                }
                android.content.res.ColorStateList linkColors = tv.getLinkTextColors();
                if (linkColors != null && isOneUiBlueColor(linkColors.getDefaultColor())) {
                    tv.setLinkTextColor(accent);
                    changedTv = true;
                }
                CharSequence cs = tv.getText();
                if (cs instanceof android.text.Spanned) {
                    android.text.Spanned sd = (android.text.Spanned) cs;
                    android.text.style.ForegroundColorSpan[] spans = sd.getSpans(
                            0, sd.length(), android.text.style.ForegroundColorSpan.class);
                    if (spans != null && spans.length > 0) {
                        boolean needSpanReplace = false;
                        for (android.text.style.ForegroundColorSpan span : spans) {
                            if (isOneUiBlueColor(span.getForegroundColor())) {
                                needSpanReplace = true;
                                break;
                            }
                        }
                        if (needSpanReplace) {
                            android.text.Spannable sp = (cs instanceof android.text.Spannable)
                                    ? (android.text.Spannable) cs
                                    : new android.text.SpannableString(cs);
                            for (android.text.style.ForegroundColorSpan span : spans) {
                                if (isOneUiBlueColor(span.getForegroundColor())) {
                                    int st = sp.getSpanStart(span);
                                    int en = sp.getSpanEnd(span);
                                    int fl = sp.getSpanFlags(span);
                                    if (st >= 0 && en > st) {
                                        sp.removeSpan(span);
                                        sp.setSpan(new android.text.style.ForegroundColorSpan(accent), st, en, fl);
                                    }
                                }
                            }
                            if (!(cs instanceof android.text.Spannable)) {
                                tv.setText(sp);
                            }
                            changedTv = true;
                        }
                    }
                }
                if (changedTv) {
                    tv.invalidate();
                }
            }
        } catch (Throwable ignored) {}
        if (node instanceof android.view.ViewGroup) {
            android.view.ViewGroup vg = (android.view.ViewGroup) node;
            for (int i = 0; i < vg.getChildCount(); i++) {
                applyMaterialYouToSettingsTree(vg.getChildAt(i), accent, night);
            }
        }
    }

    private static CharSequence oneUiAccentSummary(Context ctx, String text) {
        if (text == null) return "";
        try {
            int color = getUiAccentColor(ctx);
            android.text.SpannableString sp = new android.text.SpannableString(text);
            sp.setSpan(new android.text.style.ForegroundColorSpan(color), 0, text.length(),
                    android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            return sp;
        } catch (Throwable ignored) {
            return text;
        }
    }

    private static void setAccentSummary(Object pref, Context ctx, String text) {
        try {
            Method setSum = pref.getClass().getMethod("setSummary", CharSequence.class);
            setSum.invoke(pref, "");
            setSum.invoke(pref, oneUiAccentSummary(ctx, text));
        } catch (Throwable ignored) {}
    }
    private static CharSequence titleWithColorDot(String base, boolean showDot, int dotColor) {
        if (base == null) return "";
        if (!showDot) return base;
        try {
            android.text.SpannableString sp = new android.text.SpannableString(base + "  \u25CF");
            sp.setSpan(new android.text.style.ForegroundColorSpan(dotColor),
                    sp.length() - 1, sp.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            return sp;
        } catch (Throwable ignored) {
            return base;
        }
    }

    private static void bindChangelogClick(Object pref, Object fragment, boolean scrollToHistory) {
        if (pref == null) return;
        try {
            Method setClick = null;
            for (Method m : pref.getClass().getMethods()) {
                if ("setOnPreferenceClickListener".equals(m.getName()) && m.getParameterTypes().length == 1) {
                    setClick = m;
                    break;
                }
            }
            if (setClick != null) {
                Class<?> iface = setClick.getParameterTypes()[0];
                Object proxy = Proxy.newProxyInstance(
                        iface.getClassLoader(),
                        new Class<?>[] { iface },
                        (p, m, args) -> {
                            try {
                                Object actObj = fragment.getClass().getMethod("getActivity").invoke(fragment);
                                if (actObj instanceof Activity) {
                                    if (scrollToHistory) {
                                        SBrowserXChangelogDialog.showVersionHistory((Activity) actObj);
                                    } else {
                                        SBrowserXChangelogDialog.showWhatsNew((Activity) actObj);
                                    }
                                }
                            } catch (Throwable ignored) {}
                            return Boolean.TRUE;
                        });
                setClick.invoke(pref, proxy);
            }
        } catch (Throwable ignored) {}
    }

    private static void bindInlineBlurRow(
            Method findPref, Object fragment, Context ctx,
            String swKey, String seekKey,
            String title, boolean applicable, String disabledHint,
            boolean initialOn, int initialPct, int maxPct,
            java.util.function.Consumer<Boolean> onToggle,
            java.util.function.IntConsumer onSlide
    ) {
        try {
            Object swPref = findPref.invoke(fragment, swKey);
            Object seekPref = findPref.invoke(fragment, seekKey);
            if (swPref == null) return;

            String sum = applicable ? null : disabledHint;
            swPref.getClass().getMethod("setTitle", CharSequence.class).invoke(swPref, title);
            swPref.getClass().getMethod("setSummary", CharSequence.class).invoke(swPref, sum);
            swPref.getClass().getMethod("setEnabled", boolean.class).invoke(swPref, applicable);
            swPref.getClass().getMethod("setChecked", boolean.class).invoke(swPref, initialOn);

            if (seekPref != null) {
                String lang = SBrowserXStrings.getAppLang();
                String opLbl = loc20(lang,
                        "Opacity", "Прозрачность", "Прозорість", "Deckkraft", "Opacité",
                        "Opacidad", "Opacità", "Opacidade", "Przezroczystość", "Opaklık",
                        "Dekking", "الشفافية", "अपारदर्शिता", "不透明度", "불투명도",
                        "不透明度", "Độ mờ", "Uwazi", "Opasitas", "شفافیت");
                seekPref.getClass().getMethod("setTitle", CharSequence.class).invoke(seekPref, opLbl);
                setAccentSummary(seekPref, ctx, initialPct + "%");
                seekPref.getClass().getMethod("setEnabled", boolean.class).invoke(seekPref, applicable);
                seekPref.getClass().getMethod("setVisible", boolean.class).invoke(seekPref, applicable && initialOn);
                try {
                    seekPref.getClass().getMethod("setUpdatesContinuously", boolean.class).invoke(seekPref, true);
                } catch (Throwable ignored) {}
                try {
                    int initVal = Math.max(0, Math.min(maxPct - 15, initialPct - 15));
                    seekPref.getClass().getMethod("g", int.class, boolean.class).invoke(seekPref, initVal, false);
                } catch (Throwable ignored) {}

                Method setChangeSeek = null;
                for (Method m : seekPref.getClass().getMethods()) {
                    if ("setOnPreferenceChangeListener".equals(m.getName()) && m.getParameterTypes().length == 1) {
                        setChangeSeek = m;
                        break;
                    }
                }
                if (setChangeSeek != null) {
                    Class<?> iface = setChangeSeek.getParameterTypes()[0];
                    Object proxy = Proxy.newProxyInstance(
                            iface.getClassLoader(),
                            new Class<?>[] { iface },
                            (p, m, args) -> {
                                if (args != null && args.length >= 2 && args[1] instanceof Integer) {
                                    int val = (Integer) args[1];
                                    int pct = Math.max(15, Math.min(maxPct, val + 15));
                                    onSlide.accept(pct);
                                    setAccentSummary(seekPref, ctx, pct + "%");
                                }
                                return Boolean.TRUE;
                            });
                    setChangeSeek.invoke(seekPref, proxy);
                }
            }

            Method setChangeSw = null;
            for (Method m : swPref.getClass().getMethods()) {
                if ("setOnPreferenceChangeListener".equals(m.getName()) && m.getParameterTypes().length == 1) {
                    setChangeSw = m;
                    break;
                }
            }
            if (setChangeSw != null) {
                Class<?> iface = setChangeSw.getParameterTypes()[0];
                Object proxy = Proxy.newProxyInstance(
                        iface.getClassLoader(),
                        new Class<?>[] { iface },
                        (p, m, args) -> {
                            if (args != null && args.length >= 2 && args[1] instanceof Boolean) {
                                boolean checked = (Boolean) args[1];
                                onToggle.accept(checked);
                                if (seekPref != null) {
                                    try {
                                        seekPref.getClass().getMethod("setVisible", boolean.class)
                                                .invoke(seekPref, applicable && checked);
                                    } catch (Throwable ignored) {}
                                }
                            }
                            return Boolean.TRUE;
                        });
                setChangeSw.invoke(swPref, proxy);
            }
        } catch (Throwable ignored) {}
    }

    private static void bindSupportDialogClick(Object pref, Object fragment, Context ctx) {
        if (pref == null) return;
        try {
            Method setClick = null;
            for (Method m : pref.getClass().getMethods()) {
                if ("setOnPreferenceClickListener".equals(m.getName()) && m.getParameterTypes().length == 1) {
                    setClick = m;
                    break;
                }
            }
            if (setClick != null) {
                Class<?> iface = setClick.getParameterTypes()[0];
                Object proxy = Proxy.newProxyInstance(
                        iface.getClassLoader(),
                        new Class<?>[] { iface },
                        (p, m, args) -> {
                            try {
                                Object actObj = fragment.getClass().getMethod("getActivity").invoke(fragment);
                                if (actObj instanceof Activity) {
                                    SBrowserXSupportDialog.show((Activity) actObj, () -> {
                                        try {
                                            pref.getClass().getMethod("setTitle", CharSequence.class)
                                                    .invoke(pref, SBrowserXStrings.getSupportTitle());
                                        } catch (Throwable ignored2) {}
                                    });
                                }
                            } catch (Throwable ignored) {}
                            return Boolean.TRUE;
                        });
                setClick.invoke(pref, proxy);
            }
        } catch (Throwable ignored) {}
    }

    private static final String[][] TEST_LANG_OPTIONS = new String[][] {
        { "", "System default" },
        { "en", "English (en)" },
        { "ru", "Русский (ru)" },
        { "uk", "Українська (uk)" },
        { "es", "Español (es)" },
        { "pt", "Português (pt)" },
        { "de", "Deutsch (de)" },
        { "fr", "Français (fr)" },
        { "it", "Italiano (it)" },
        { "pl", "Polski (pl)" },
        { "tr", "Türkçe (tr)" },
        { "ar", "العربية (ar)" },
        { "fa", "فارسی (fa)" },
        { "hi", "हिन्दी (hi)" },
        { "zh-CN", "中文 (zh-CN)" },
        { "ja", "日本語 (ja)" },
        { "ko", "한국어 (ko)" },
        { "id", "Bahasa Indonesia (id)" },
        { "vi", "Tiếng Việt (vi)" },
        { "nl", "Nederlands (nl)" },
        { "sw", "Kiswahili (sw)" }
    };

    private static String getActiveAppLocaleTag(Context ctx) {
        try {
            if (ctx != null && android.os.Build.VERSION.SDK_INT >= 33) {
                android.app.LocaleManager lm = (android.app.LocaleManager) ctx.getSystemService(Context.LOCALE_SERVICE);
                if (lm != null) {
                    android.os.LocaleList locs = lm.getApplicationLocales();
                    if (locs != null && !locs.isEmpty()) {
                        return locs.get(0).toLanguageTag();
                    }
                }
            }
        } catch (Throwable ignored) {}
        return "";
    }

    public static String getCurrentTestLanguageLabel(Context ctx) {
        String active = getActiveAppLocaleTag(ctx);
        if (active == null || active.isEmpty()) return "System default";
        String low = active.toLowerCase(java.util.Locale.US);
        for (int i = 1; i < TEST_LANG_OPTIONS.length; i++) {
            String tag = TEST_LANG_OPTIONS[i][0].toLowerCase(java.util.Locale.US);
            if (low.equals(tag) || low.startsWith(tag + "-") || tag.startsWith(low + "-")) {
                return TEST_LANG_OPTIONS[i][1];
            }
        }
        return active;
    }

    private static void bindTestLanguageClick(Object pref, Object fragment, Context ctx) {
        if (pref == null) return;
        try {
            Method setClick = null;
            for (Method m : pref.getClass().getMethods()) {
                if ("setOnPreferenceClickListener".equals(m.getName()) && m.getParameterTypes().length == 1) {
                    setClick = m;
                    break;
                }
            }
            if (setClick != null) {
                Class<?> iface = setClick.getParameterTypes()[0];
                Object proxy = Proxy.newProxyInstance(
                        iface.getClassLoader(),
                        new Class<?>[] { iface },
                        (p, m, args) -> {
                            try {
                                Object actObj = fragment.getClass().getMethod("getActivity").invoke(fragment);
                                if (actObj instanceof Activity) {
                                    showTestLanguagePicker((Activity) actObj);
                                }
                            } catch (Throwable ignored) {}
                            return Boolean.TRUE;
                        });
                setClick.invoke(pref, proxy);
            }
        } catch (Throwable ignored) {}
    }

    public static void showTestLanguagePicker(Activity act) {
        if (act == null || act.isFinishing() || act.isDestroyed()) return;
        String[] labels = new String[TEST_LANG_OPTIONS.length];
        String active = getActiveAppLocaleTag(act).toLowerCase(java.util.Locale.US);
        int checked = 0;
        for (int i = 0; i < TEST_LANG_OPTIONS.length; i++) {
            labels[i] = TEST_LANG_OPTIONS[i][1];
            if (i > 0 && !active.isEmpty()) {
                String tag = TEST_LANG_OPTIONS[i][0].toLowerCase(java.util.Locale.US);
                if (active.equals(tag) || active.startsWith(tag + "-") || tag.startsWith(active + "-")) {
                    checked = i;
                }
            }
        }
        String lang = SBrowserXStrings.getAppLang();
        String title = loc20(lang,
                "Test language", "Тестовый язык", "Тестова мова",
                "Testsprache", "Langue de test", "Idioma de prueba",
                "Lingua di test", "Idioma de teste", "Język testowy",
                "Test dili", "Testtaal", "لغة الاختبار",
                "परीक्षण भाषा", "テスト言語", "테스트 언어",
                "测试语言", "Ngôn ngữ thử nghiệm", "Lugha ya majaribio",
                "Bahasa uji", "زبان آزمایشی");
        String cancel = loc20(lang,
                "Cancel", "Отмена", "Скасувати", "Abbrechen", "Annuler",
                "Cancelar", "Annulla", "Cancelar", "Anuluj", "İptal",
                "Annuleren", "إلغاء", "रद्द करें", "キャンセル", "취소",
                "取消", "Hủy", "Ghairi", "Batal", "لغو");
        new android.app.AlertDialog.Builder(act)
                .setTitle(title)
                .setSingleChoiceItems(labels, checked, (dialog, which) -> {
                    dialog.dismiss();
                    if (which < 0 || which >= TEST_LANG_OPTIONS.length) return;
                    String tag = TEST_LANG_OPTIONS[which][0];
                    if (android.os.Build.VERSION.SDK_INT >= 33) {
                        try {
                            android.app.LocaleManager lm = (android.app.LocaleManager) act.getSystemService(Context.LOCALE_SERVICE);
                            if (lm != null) {
                                android.os.LocaleList list = tag.isEmpty()
                                        ? android.os.LocaleList.getEmptyLocaleList()
                                        : android.os.LocaleList.forLanguageTags(tag);
                                lm.setApplicationLocales(list);
                            }
                        } catch (Throwable ignored) {}
                    }
                    act.recreate();
                })
                .setNegativeButton(cancel, null)
                .show();
    }


    private static CharSequence titleWithTealDot(CharSequence rawTitle, boolean showDot) {
        String base = rawTitle != null ? rawTitle.toString() : "";
        int dotIdx = base.indexOf("  ●");
        if (dotIdx >= 0) base = base.substring(0, dotIdx);
        if (!showDot) return base;
        try {
            String full = base + "  ●";
            android.text.SpannableString sp = new android.text.SpannableString(full);
            sp.setSpan(new android.text.style.ForegroundColorSpan(0xFF00C9A7),
                    full.length() - 1, full.length(),
                    android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            return sp;
        } catch (Throwable ignored) {
            return base;
        }
    }

    private static void applyTealDotToExistingTitle(Object pref, boolean showDot) {
        if (pref == null) return;
        try {
            Object t = pref.getClass().getMethod("getTitle").invoke(pref);
            if (t instanceof CharSequence) {
                CharSequence updated = titleWithTealDot((CharSequence) t, showDot);
                Method setT = pref.getClass().getMethod("setTitle", CharSequence.class);
                setT.invoke(pref, "");
                setT.invoke(pref, updated);
            }
        } catch (Throwable ignored) {}
    }

    private static Object findHomepagePreferenceRecursive(Object group) {
        if (group == null) return null;
        try {
            int cnt = (Integer) group.getClass().getMethod("getPreferenceCount").invoke(group);
            Method getP = group.getClass().getMethod("getPreference", int.class);
            for (int i = 0; i < cnt; i++) {
                Object p = getP.invoke(group, i);
                if (p == null) continue;
                try {
                    Object frag = p.getClass().getMethod("getFragment").invoke(p);
                    if (frag instanceof String && ((String) frag).toLowerCase(java.util.Locale.US).contains("homepage")) {
                        return p;
                    }
                    Object k = p.getClass().getMethod("getKey").invoke(p);
                    if (k instanceof String) {
                        String ks = ((String) k).toLowerCase(java.util.Locale.US);
                        if ("home_page".equals(ks) || "homepage".equals(ks) || "pref_home_page".equals(ks) || "pref_homepage".equals(ks)) {
                            return p;
                        }
                    }
                } catch (Throwable ignored) {}
                try {
                    p.getClass().getMethod("getPreferenceCount");
                    Object nested = findHomepagePreferenceRecursive(p);
                    if (nested != null) return nested;
                } catch (Throwable ignored) {}
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static void applyTealDotToKey(Method findPref, Object fragment, String key, boolean showDot) {
        try {
            Object pref = findPref.invoke(fragment, key);
            if (pref != null) applyTealDotToExistingTitle(pref, showDot);
        } catch (Throwable ignored) {}
    }

    private static void bindUrlClick(Object pref, Context ctx, String url) {
        try {
            Method setClick = null;
            for (Method m : pref.getClass().getMethods()) {
                if ("setOnPreferenceClickListener".equals(m.getName()) && m.getParameterTypes().length == 1) {
                    setClick = m;
                    break;
                }
            }
            if (setClick != null) {
                Class<?> iface = setClick.getParameterTypes()[0];
                Object proxy = Proxy.newProxyInstance(
                        iface.getClassLoader(),
                        new Class<?>[] { iface },
                        (p, method, args) -> {
                            try {
                                Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                                if (!(ctx instanceof Activity)) {
                                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                }
                                ctx.startActivity(i);
                            } catch (Throwable ignored) {}
                            return Boolean.TRUE;
                        });
                setClick.invoke(pref, proxy);
            }
        } catch (Throwable ignored) {}
    }

    /**
     * Adds Permissions, Privacy Notice History, and Debug Settings buttons neatly under
     * Open Source Licenses inside Samsung's AboutFragment ("About Samsung Browser").
     */
    public static void onAboutFragmentViewCreated(Object fragment, View rootView) {
        if (fragment == null || rootView == null) return;
        try {
            Context ctx = rootView.getContext();
            if (ctx == null) return;
            int licId = ctx.getResources().getIdentifier("open_source_license", "id", ctx.getPackageName());
            if (licId == 0) return;
            View licBtn = rootView.findViewById(licId);
            if (!(licBtn instanceof android.widget.Button)) return;
            android.view.ViewParent parent = licBtn.getParent();
            if (!(parent instanceof android.widget.LinearLayout)) return;
            android.widget.LinearLayout container = (android.widget.LinearLayout) parent;
            if (container.findViewWithTag("sbrowserx_about_extras") != null) return;

            final Activity act = (ctx instanceof Activity) ? (Activity) ctx
                    : (fragment.getClass().getMethod("getActivity").invoke(fragment) instanceof Activity
                            ? (Activity) fragment.getClass().getMethod("getActivity").invoke(fragment) : null);
            if (act == null) return;

            android.widget.Button template = (android.widget.Button) licBtn;
            String lang = SBrowserXStrings.getAppLang();

            String[][] entries = new String[][] {
                    { "Debug settings",
                      "com.sec.android.app.sbrowser.settings.debug.DebugSettingsFragment" }
            };

            float density = ctx.getResources().getDisplayMetrics().density;
            int topMargin = (int) (12f * density + 0.5f);

            for (int i = 0; i < entries.length; i++) {
                final String label = entries[i][0];
                final String fragClass = entries[i][1];
                android.widget.Button btn = new android.widget.Button(ctx);
                if (i == 0) btn.setTag("sbrowserx_about_extras");
                btn.setText(label);
                btn.setAllCaps(false);
                btn.setTextColor(template.getTextColors());
                btn.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, template.getTextSize());
                btn.setTypeface(template.getTypeface());
                btn.setMinWidth(template.getMinWidth());
                btn.setMinHeight(template.getMinHeight());
                btn.setPadding(template.getPaddingLeft(), template.getPaddingTop(),
                        template.getPaddingRight(), template.getPaddingBottom());
                btn.setGravity(android.view.Gravity.CENTER);
                Drawable bg = template.getBackground();
                if (bg != null && bg.getConstantState() != null) {
                    btn.setBackground(bg.getConstantState().newDrawable(ctx.getResources()));
                }
                android.widget.LinearLayout.LayoutParams lp = new android.widget.LinearLayout.LayoutParams(
                        android.widget.LinearLayout.LayoutParams.WRAP_CONTENT,
                        android.widget.LinearLayout.LayoutParams.WRAP_CONTENT);
                lp.gravity = android.view.Gravity.CENTER_HORIZONTAL;
                lp.topMargin = topMargin;
                btn.setLayoutParams(lp);
                btn.setOnClickListener(v -> {
                    try {
                        Class<?> helper = Class.forName("com.sec.android.app.sbrowser.settings.FragmentCommonHelper");
                        for (Method m : helper.getDeclaredMethods()) {
                            if ("startFragment".equals(m.getName()) && m.getParameterTypes().length == 3) {
                                m.setAccessible(true);
                                m.invoke(null, act, fragClass, null);
                                return;
                            }
                        }
                    } catch (Throwable t) {
                        Log.w(TAG, "open About extra fragment failed: " + fragClass, t);
                    }
                });
                container.addView(btn);
            }
        } catch (Throwable t) {
            Log.w(TAG, "onAboutFragmentViewCreated failed", t);
        }
    }

    /**
     * Prevents Back gesture on SBrowserX Start Page from popping back to stock internet-native://newtab/.
     */
    public static boolean shouldSkipBackOnStartPage(Object currentTab) {
        if (SBrowserXNativeStartPageView.closeOpenFolderIfAny()) return true;
        if (currentTab == null) return false;
        try {
            Context ctx = SBrowserXPrefs.getAppContext();
            if (ctx == null || !SBrowserXPrefs.isStartPageEnabled(ctx)) return false;
            String spBase = SBrowserXStartPageServer.getBaseUrl();
            if (spBase == null || spBase.isEmpty()) return false;
            Object urlObj = currentTab.getClass().getMethod("getUrl").invoke(currentTab);
            if (!(urlObj instanceof String)) return false;
            String curUrl = (String) urlObj;
            if (!curUrl.startsWith(spBase)) return false;

            Object terrace = currentTab.getClass().getMethod("getTerrace").invoke(currentTab);
            if (terrace != null) {
                Object history = terrace.getClass().getMethod("getNavigationHistory").invoke(terrace);
                if (history != null) {
                    int idx = ((Integer) history.getClass().getMethod("getCurrentEntryIndex").invoke(history)).intValue();
                    if (idx <= 0) return true;
                    Object prevEntry = history.getClass().getMethod("getEntryAtIndex", int.class).invoke(history, idx - 1);
                    if (prevEntry != null) {
                        Object prevUrlObj = prevEntry.getClass().getMethod("getUrl").invoke(prevEntry);
                        String prevUrl = prevUrlObj != null ? String.valueOf(prevUrlObj) : "";
                        if (prevUrl.isEmpty()
                                || prevUrl.startsWith("internet-native://")
                                || prevUrl.startsWith("about:blank")
                                || prevUrl.startsWith(spBase)) {
                            return true;
                        }
                    }
                }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    /**
     * Ensures soft keyboard hides reliably on non-Samsung devices (e.g. OnePlus + Gboard) after pressing Enter.
     */
    public static long clampKeyboardDelay(long delayMs) {
        return Math.min(delayMs, 16L);
    }

    public static void forceHideKeyboardCompat(android.app.Activity activity) {
        if (activity == null) return;
        // Samsung One UI already hides IME via WindowInsetsControllerCompat.hide(IME).
        // Double-firing legacy hideSoftInputFromWindow cancels the active animation and lags close.
        if (android.os.Build.MANUFACTURER != null
                && android.os.Build.MANUFACTURER.equalsIgnoreCase("samsung")) {
            return;
        }
        try {
            android.view.inputmethod.InputMethodManager imm =
                    (android.view.inputmethod.InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm == null) return;
            android.view.View focused = activity.getCurrentFocus();
            if (focused != null && focused.getWindowToken() != null) {
                imm.hideSoftInputFromWindow(focused.getWindowToken(), 0);
                return;
            }
            android.view.Window win = activity.getWindow();
            if (win != null && win.getDecorView() != null && win.getDecorView().getWindowToken() != null) {
                imm.hideSoftInputFromWindow(win.getDecorView().getWindowToken(), 0);
            }
        } catch (Throwable ignored) {}
    }

    /**
     * Guarantees HomePageSettings.getHomePage() never returns null, empty, or literal "null".
     */
    public static String ensureValidHomepageUrl(String url) {
        if (url == null) return "internet-native://newtab/";
        String trimmed = url.trim();
        if (trimmed.isEmpty() || "null".equalsIgnoreCase(trimmed) || isLoopbackStartPageUrl(trimmed)) {
            return "internet-native://newtab/";
        }
        return url;
    }

    private static final java.util.concurrent.ConcurrentHashMap<Integer, Long> sStartPageFailRetryTs =
            new java.util.concurrent.ConcurrentHashMap<>();

    private static boolean isNullOrBrokenUrl(String url) {
        if (url == null) return false;
        String t = url.trim().toLowerCase(java.util.Locale.US);
        return "null".equals(t)
                || "http://null".equals(t)
                || "http://null/".equals(t)
                || "https://null".equals(t)
                || "https://null/".equals(t)
                || "about:null".equals(t);
    }

    private static boolean isLoopbackStartPageUrl(String url) {
        if (url == null) return false;
        String t = url.trim().toLowerCase(java.util.Locale.US);
        return t.startsWith("http://127.0.0.1:") || t.startsWith("http://localhost:");
    }

    /**
     * Intercepts every navigation URL before Chromium/Terrace loads it:
     * replaces null / "null" / "http://null/" and any legacy 127.0.0.1 Start Page URLs
     * directly with Samsung Internet's native internet-native://newtab/ page.
     */
    public static String sanitizeNavigationUrl(String url) {
        try {
            if (isNullOrBrokenUrl(url) || isLoopbackStartPageUrl(url)) {
                return "internet-native://newtab/";
            }
        } catch (Throwable ignored) {}
        return url;
    }

    /**
     * Auto-recovers if a restored legacy 127.0.0.1 or "null" tab ever fails to load.
     */
    public static void onTabLoadFailed(Object tab, boolean isProvisionalLoad, boolean isMainFrame, int errorCode, String failingUrl) {
        if (tab == null || !isMainFrame) return;
        try {
            if (!isNullOrBrokenUrl(failingUrl) && !isLoopbackStartPageUrl(failingUrl)) return;
            int key = System.identityHashCode(tab);
            long now = System.currentTimeMillis();
            Long prev = sStartPageFailRetryTs.get(key);
            if (prev != null && (now - prev) < 2000L) return;
            if (sStartPageFailRetryTs.size() > 64) sStartPageFailRetryTs.clear();
            sStartPageFailRetryTs.put(key, now);

            final Object tabRef = tab;
            new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
                try {
                    tabRef.getClass().getMethod("loadUrl", String.class).invoke(tabRef, "internet-native://newtab/");
                } catch (Throwable ignored) {}
            }, 60L);
        } catch (Throwable ignored) {}
    }

    /**
     * Strips local SBrowserX Start Page (http://127.0.0.1:...) entries from the browser History list.
     */
    public static void filterStartPageFromHistory(java.util.List<?> itemList) {
        if (itemList == null || itemList.isEmpty()) return;
        try {
            java.util.Iterator<?> it = itemList.iterator();
            while (it.hasNext()) {
                Object item = it.next();
                if (item == null) continue;
                try {
                    Object urlObj = item.getClass().getMethod("getUrl").invoke(item);
                    if (urlObj instanceof String) {
                        String u = ((String) urlObj).trim().toLowerCase(java.util.Locale.US);
                        if (u.startsWith("http://127.0.0.1:") || u.startsWith("http://localhost:")) {
                            it.remove();
                        }
                    }
                } catch (Throwable ignored) {}
            }
        } catch (Throwable ignored) {}
    }

    private static final ThreadLocal<Boolean> sApplyingPerSiteZoom = new ThreadLocal<>();

    private static String normalizeZoomDomain(String url) {
        if (url == null || url.isEmpty()) return null;
        try {
            android.net.Uri uri = android.net.Uri.parse(url);
            String scheme = uri.getScheme();
            if (scheme == null) return null;
            String s = scheme.toLowerCase(java.util.Locale.US);
            if (!"http".equals(s) && !"https".equals(s)) return null;
            String host = uri.getHost();
            if (host == null) return null;
            host = host.trim().toLowerCase(java.util.Locale.US);
            if (host.startsWith("www.") && host.length() > 4) {
                host = host.substring(4);
            }
            return host.isEmpty() ? null : host;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object getTabFromZoomFactor(Object zoomFactor) {
        if (zoomFactor == null) return null;
        try {
            java.lang.reflect.Field fDel = zoomFactor.getClass().getDeclaredField("mDelegate");
            fDel.setAccessible(true);
            Object del = fDel.get(zoomFactor);
            if (del == null) return null;
            java.lang.reflect.Field fOwner = del.getClass().getDeclaredField("mOwner");
            fOwner.setAccessible(true);
            return fOwner.get(del);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void setZoomFactorThisTabOnlyField(Object zoomFactor, Object tab, boolean value) {
        if (zoomFactor == null) return;
        try {
            boolean isDex = false;
            if (tab != null) {
                try {
                    Object res = tab.getClass().getMethod("isDesktopMode").invoke(tab);
                    if (res instanceof Boolean) isDex = (Boolean) res;
                } catch (Throwable ignored) {}
            }
            String fieldName = isDex ? "mIsZoomApplyToThisTabOnlyDex" : "mIsZoomApplyToThisTabOnly";
            java.lang.reflect.Field f = zoomFactor.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.setBoolean(zoomFactor, value);
        } catch (Throwable ignored) {}
    }

    public static void onConfirmedZoomValueChanged(Object zoomFactor, double zoomValue) {
        if (zoomFactor == null || Boolean.TRUE.equals(sApplyingPerSiteZoom.get())) return;
        try {
            Context ctx = SBrowserXPrefs.getAppContext();
            if (ctx == null || !SBrowserXPrefs.isPerSiteZoomEnabled(ctx)) return;
            Object tab = getTabFromZoomFactor(zoomFactor);
            if (tab == null) return;
            try {
                Object inc = tab.getClass().getMethod("isIncognito").invoke(tab);
                if (inc instanceof Boolean && (Boolean) inc) return;
            } catch (Throwable ignored) {}
            Object urlObj = tab.getClass().getMethod("getUrl").invoke(tab);
            String domain = normalizeZoomDomain(urlObj instanceof String ? (String) urlObj : null);
            if (domain == null) return;
            SBrowserXPrefs.setPerSiteZoom(ctx, domain, zoomValue);
            setZoomFactorThisTabOnlyField(zoomFactor, tab, true);
        } catch (Throwable ignored) {}
    }

    public static boolean tryApplyPerSiteZoomFromZoomFactor(Object zoomFactor) {
        if (zoomFactor == null || Boolean.TRUE.equals(sApplyingPerSiteZoom.get())) return false;
        try {
            Context ctx = SBrowserXPrefs.getAppContext();
            if (ctx == null || !SBrowserXPrefs.isPerSiteZoomEnabled(ctx)) return false;
            Object tab = getTabFromZoomFactor(zoomFactor);
            if (tab == null) return false;
            Object urlObj = tab.getClass().getMethod("getUrl").invoke(tab);
            String domain = normalizeZoomDomain(urlObj instanceof String ? (String) urlObj : null);
            if (domain == null) return false;
            double saved = SBrowserXPrefs.getPerSiteZoom(ctx, domain);
            if (saved <= 0.0) return false;
            sApplyingPerSiteZoom.set(Boolean.TRUE);
            try {
                setZoomFactorThisTabOnlyField(zoomFactor, tab, true);
                tab.getClass().getMethod("setZoomValue", double.class).invoke(tab, saved);
            } finally {
                sApplyingPerSiteZoom.remove();
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void onTabUrlOrLoadUpdated(Object tab) {
        if (tab == null || Boolean.TRUE.equals(sApplyingPerSiteZoom.get())) return;
        try {
            Context ctx = SBrowserXPrefs.getAppContext();
            if (ctx == null || !SBrowserXPrefs.isPerSiteZoomEnabled(ctx)) return;
            Object urlObj = tab.getClass().getMethod("getUrl").invoke(tab);
            String domain = normalizeZoomDomain(urlObj instanceof String ? (String) urlObj : null);
            if (domain == null) return;
            double saved = SBrowserXPrefs.getPerSiteZoom(ctx, domain);
            if (saved > 0.0) {
                double current = 1.0;
                try {
                    Object curObj = tab.getClass().getMethod("getZoomValue").invoke(tab);
                    if (curObj instanceof Double) current = (Double) curObj;
                } catch (Throwable ignored) {}
                if (Math.abs(current - saved) > 0.001) {
                    sApplyingPerSiteZoom.set(Boolean.TRUE);
                    try {
                        tab.getClass().getMethod("setZoomApplyToThisTabOnly", boolean.class).invoke(tab, true);
                        tab.getClass().getMethod("setZoomValue", double.class).invoke(tab, saved);
                    } finally {
                        sApplyingPerSiteZoom.remove();
                    }
                }
            } else {
                Object onlyObj = tab.getClass().getMethod("isZoomApplyToThisTabOnly").invoke(tab);
                if (onlyObj instanceof Boolean && (Boolean) onlyObj) {
                    sApplyingPerSiteZoom.set(Boolean.TRUE);
                    try {
                        tab.getClass().getMethod("setZoomApplyToThisTabOnly", boolean.class).invoke(tab, false);
                        tab.getClass().getMethod("updateZoomValue").invoke(tab);
                    } finally {
                        sApplyingPerSiteZoom.remove();
                    }
                }
            }
        } catch (Throwable ignored) {}
    }

    // ======================== Local WebAPK Installer (bypass Samsung signature) ========================

    public static void onWebApkTabEventHandler(Object tabEventHandler) {
        dev.vortexnode.sbrowserx.extension.webapk.SBrowserXWebApkInstaller.setActiveTabEventHandler(tabEventHandler);
    }

    public static boolean tryInstallLocalWebApk(Object tabObj, int type, int source) {
        if (type != 5 || tabObj == null) return false;
        try {
            Context ctx = SBrowserXPrefs.getAppContext();
            if (ctx == null) return false;
            Object terrace = tabObj.getClass().getMethod("getTerrace").invoke(tabObj);
            Object urlObj = tabObj.getClass().getMethod("getUrl").invoke(tabObj);
            Object titleObj = tabObj.getClass().getMethod("getTitle").invoke(tabObj);
            String url = urlObj instanceof String ? (String) urlObj : null;
            String title = titleObj instanceof String ? (String) titleObj : "";
            if (terrace == null || url == null) return false;
            dev.vortexnode.sbrowserx.extension.webapk.SBrowserXWebApkInstaller.installFromTab(ctx, terrace, url, title, source);
            return true;
        } catch (Throwable t) {
            android.util.Log.e("SBrowserXWebApk", "tryInstallLocalWebApk failed", t);
            return false;
        }
    }

    public static boolean isSBrowserXWebApkSignature(byte[] certBytes) {
        if (certBytes == null || certBytes.length == 0) return false;
        try {
            byte[] expected = dev.vortexnode.sbrowserx.extension.webapk.SBrowserXWebApkTemplate.getCertDer();
            return java.security.MessageDigest.isEqual(certBytes, expected);
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Allow a valid SBrowserX-signed WebAPK to handle its own host even when the server
     * redirects to a different path prefix (e.g. Google multi-account /u/1/app?pli=1).
     */
    public static boolean forceCanWebApkHandleUrl(android.content.Context ctx, String webApkPkg, String url) {
        if (ctx == null || webApkPkg == null || webApkPkg.isEmpty() || url == null || url.isEmpty()) {
            return false;
        }
        try {
            String hostPkg = ctx.getPackageName();
            if (!webApkPkg.startsWith(hostPkg + ".webapk")) return false;
            android.content.pm.PackageInfo pi = ctx.getPackageManager().getPackageInfo(
                    webApkPkg, android.content.pm.PackageManager.GET_META_DATA | android.content.pm.PackageManager.GET_SIGNATURES);
            if (pi == null || pi.signatures == null || pi.signatures.length == 0) return false;
            if (!isSBrowserXWebApkSignature(pi.signatures[0].toByteArray())) return false;
            if (pi.applicationInfo == null || pi.applicationInfo.metaData == null) return false;
            String startUrl = pi.applicationInfo.metaData.getString("com.sec.terrace.browser.webapk.shell_apk.startUrl");
            if (startUrl == null || startUrl.isEmpty()) return false;
            String startHost = android.net.Uri.parse(startUrl).getHost();
            String urlHost = android.net.Uri.parse(url).getHost();
            if (startHost == null || urlHost == null) return false;
            boolean sameHost = startHost.equalsIgnoreCase(urlHost);
            if (sameHost) {
                android.util.Log.i("SBrowserXWebApk", "forceCanWebApkHandleUrl: allow pkg=" + webApkPkg + " url=" + url);
            }
            return sameHost;
        } catch (Throwable t) {
            android.util.Log.w("SBrowserXWebApk", "forceCanWebApkHandleUrl error: " + t.getMessage());
            return false;
        }
    }

    /**
     * Drop-in replacement for TinWebApkValidator.canWebApkHandleUrl(ctx, pkg, url) inside TerraceWebApkValidator.
     * Allows a valid SBrowserX-signed WebAPK to handle URLs on its own host even after path redirects.
     */
    public static boolean canWebApkHandleUrlOrSameHost(android.content.Context ctx, String webApkPkg, String url) {
        if (forceCanWebApkHandleUrl(ctx, webApkPkg, url)) {
            return true;
        }
        try {
            Class<?> tinValCls = Class.forName("com.sec.terrace.browser.webapps.TinWebApkValidator");
            return Boolean.TRUE.equals(
                    tinValCls.getMethod("canWebApkHandleUrl", android.content.Context.class, String.class, String.class)
                            .invoke(null, ctx, webApkPkg, url));
        } catch (Throwable t) {
            android.util.Log.w("SBrowserXWebApk", "canWebApkHandleUrl fallback error: " + t.getMessage());
            return false;
        }
    }

    public static void logWebappManagerLaunch(Activity activity) {
        if (activity == null) return;
        try {
            android.content.Intent intent = activity.getIntent();
            if (intent == null) {
                android.util.Log.i("SBrowserXWebApk", "WebappManager launch: intent=null");
                return;
            }
            Class<?> iuCls = Class.forName("com.sec.terrace.browser.browserservices.intents.TerraceWebappIntentUtils");
            String pkg = (String) iuCls.getMethod("getWebApkPackageName", android.content.Intent.class).invoke(null, intent);
            String url = (String) iuCls.getMethod("getUrl", android.content.Intent.class).invoke(null, intent);
            int bringToFront = intent.getIntExtra("BRING_TAB_TO_FRONT", -1);
            boolean hasRelaunch = intent.hasExtra("com.sec.terrace.browser.webapk.relaunch");
            android.util.Log.i("SBrowserXWebApk",
                    "WebappManager launch: action=" + intent.getAction()
                    + " hostPkg=" + activity.getPackageName()
                    + " webApkPkg=" + pkg
                    + " url=" + url
                    + " bringToFront=" + bringToFront
                    + " hasRelaunch=" + hasRelaunch);
            if (pkg != null && !pkg.isEmpty()) {
                android.content.Context appCtx = activity.getApplicationContext();
                Class<?> valCls = Class.forName("com.sec.terrace.browser.webapps.TerraceWebApkValidator");
                boolean canHandle = Boolean.TRUE.equals(
                        valCls.getMethod("canWebApkHandleUrl", android.content.Context.class, String.class, String.class)
                                .invoke(null, appCtx, pkg, url));
                Class<?> tinValCls = Class.forName("com.sec.terrace.browser.webapps.TinWebApkValidator");
                boolean isValid = Boolean.TRUE.equals(
                        tinValCls.getMethod("isValidWebApk", android.content.Context.class, String.class)
                                .invoke(null, appCtx, pkg));
                android.content.pm.PackageInfo pi = appCtx.getPackageManager().getPackageInfo(
                        pkg, android.content.pm.PackageManager.GET_META_DATA | android.content.pm.PackageManager.GET_SIGNATURES);
                String metaStart = (pi.applicationInfo != null && pi.applicationInfo.metaData != null)
                        ? pi.applicationInfo.metaData.getString("com.sec.terrace.browser.webapk.shell_apk.startUrl")
                        : null;
                boolean sigOk = false;
                if (pi.signatures != null && pi.signatures.length > 0) {
                    sigOk = isSBrowserXWebApkSignature(pi.signatures[0].toByteArray());
                }
                android.util.Log.i("SBrowserXWebApk",
                        "WebappManager check: canHandle=" + canHandle
                        + " isValidWebApk=" + isValid
                        + " pkgStartsWithHostWebApk=" + pkg.startsWith(appCtx.getPackageName() + ".webapk")
                        + " metaStartUrl=" + metaStart
                        + " sigMatch=" + sigOk);
            }
        } catch (Throwable t) {
            android.util.Log.e("SBrowserXWebApk", "logWebappManagerLaunch error", t);
        }
    }

    public static void applyWebappDarkWindowBackground(Activity activity) {
        if (activity == null) return;
        try {
            int darkBg = getTerraceBackgroundColorOverride(activity);
            if (darkBg != 0 && activity.getWindow() != null) {
                activity.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(darkBg));
                activity.getWindow().setStatusBarColor(darkBg);
                activity.getWindow().setNavigationBarColor(darkBg);
                syncSystemBarIconAppearance(activity.getWindow(), true);
            }
        } catch (Throwable ignored) {}
    }

    public static int adjustWebappSplashBackground(Activity activity, int stockColor) {
        try {
            int darkBg = getTerraceBackgroundColorOverride(activity);
            if (darkBg != 0) {
                if (activity != null && activity.getWindow() != null) {
                    activity.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(darkBg));
                    activity.getWindow().setStatusBarColor(darkBg);
                    activity.getWindow().setNavigationBarColor(darkBg);
                    syncSystemBarIconAppearance(activity.getWindow(), true);
                }
                int r = (stockColor >> 16) & 0xFF;
                int g = (stockColor >> 8) & 0xFF;
                int b = stockColor & 0xFF;
                double lum = (0.299 * r + 0.587 * g + 0.114 * b) / 255.0;
                if (lum > 0.35 || isAmoledBlackEnabled()) {
                    return darkBg;
                }
            }
        } catch (Throwable ignored) {}
        return stockColor;
    }

    public static int forceAddToMenuWebApk(int pwaType) {
        return 5;
    }

    private static final Object sToolbarPerfLock = new Object();
    private static final java.util.WeakHashMap<Object, Long> sLastForceCaptureMs = new java.util.WeakHashMap<>();
    private static int sLastCtlTabIdentity = 0;
    private static int sLastCtlState = -1;
    private static boolean sLastCtlAnimate = false;
    private static long sLastCtlMs = 0L;

    public static boolean shouldSkipForceCapture(Object helper) {
        if (helper == null) return false;
        long now = android.os.SystemClock.uptimeMillis();
        synchronized (sToolbarPerfLock) {
            Long prev = sLastForceCaptureMs.get(helper);
            if (prev != null && (now - prev) >= 0L && (now - prev) < 180L) {
                return true;
            }
            sLastForceCaptureMs.put(helper, now);
            return false;
        }
    }

    public static boolean shouldSkipControlsState(Object tab, int state, boolean animate) {
        if (tab == null) return false;
        long now = android.os.SystemClock.uptimeMillis();
        int id = System.identityHashCode(tab);
        synchronized (sToolbarPerfLock) {
            if (id == sLastCtlTabIdentity && state == sLastCtlState && animate == sLastCtlAnimate
                    && (now - sLastCtlMs) >= 0L && (now - sLastCtlMs) < 48L) {
                return true;
            }
            sLastCtlTabIdentity = id;
            sLastCtlState = state;
            sLastCtlAnimate = animate;
            sLastCtlMs = now;
            return false;
        }
    }

    public static String coerceToString(Object o) {
        return o == null ? null : o.toString();
    }

    private static String loc20(String langRaw,
                                String en, String ru, String uk, String de, String fr,
                                String es, String it, String pt, String pl, String tr,
                                String nl, String ar, String hi, String ja, String ko,
                                String zh, String vi, String sw, String id, String fa) {
        String l = langRaw == null ? "en" : langRaw.toLowerCase(java.util.Locale.ROOT);
        switch (l) {
            case "ru": return ru;
            case "uk": return uk;
            case "de": return de;
            case "fr": return fr;
            case "es": return es;
            case "it": return it;
            case "pt": return pt;
            case "pl": return pl;
            case "tr": return tr;
            case "nl": return nl;
            case "ar": return ar;
            case "hi": return hi;
            case "ja": return ja;
            case "ko": return ko;
            case "zh": return zh;
            case "vi": return vi;
            case "sw": return sw;
            case "id": return id;
            case "fa": return fa;
            default: return en;
        }
    }
}
