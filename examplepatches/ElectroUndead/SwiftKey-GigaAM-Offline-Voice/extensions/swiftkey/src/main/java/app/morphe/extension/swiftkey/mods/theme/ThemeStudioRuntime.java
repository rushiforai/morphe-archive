package app.morphe.extension.swiftkey.mods.theme;

import android.app.Application;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Log;

import app.morphe.extension.swiftkey.I18n;
import app.morphe.extension.swiftkey.mods.settings.ModSettings;
import app.morphe.extension.swiftkey.mods.visual.KeyHintWatermark;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Runtime hook and persistent storage for Theme Studio.
 * <p>
 * {@link #transformStyleJson(String)} is called from SwiftKey's {@code style.json} loader
 * (patched by {@code ThemeStudioPatch}) before JSON parsing, so edits apply to every theme
 * without rebuilding the APK.
 */
@SuppressWarnings("unused")
public final class ThemeStudioRuntime {
    private static final String TAG = "SwiftKeyThemeStudio";
    private static final String DIR_NAME = "theme_studio";
    private static final String ACTIVE_SNAPSHOT_FILE = "active_snapshot";
    private static final String PORTABLE_STYLE_FILE = "portable_style";
    private static final String CONFIG_FILE = "config.json";
    private static final String CUSTOM_STYLE_FILE = "custom_style.json";
    private static final String CATALOG_SELECTION_FILE = "catalog_theme";
    private static final String CUSTOM_ASSETS_DIR = "custom_assets";
    private static final String CUSTOM_ICONS_DIR = "custom_icons";
    private static final String ICON_RULES_FILE = "rules.json";
    private static final String ICON_SCALE_FILE = "icon_scale";
    private static final String LANG_KEY_ICON_FILE = "lang_key.png";
    private static final String LANG_KEY_TINT_FILE = "lang_key_tint";
    private static final int DEFAULT_ICON_SCALE_PERCENT = 62;
    private static final int MAX_STYLE_BYTES = 2 * 1024 * 1024;
    static final int MAX_ASSET_BYTES = 4 * 1024 * 1024;
    private static final int MAX_ICON_DIM = 512;

    /** Display modes for custom key images. */
    public static final int ICON_MODE_ICON = 0;
    public static final int ICON_MODE_FILL = 1;
    public static final int ICON_MODE_BG_TEXT = 2;

    /** Label contrast color modes when drawing key text over a custom image. */
    public static final int LABEL_COLOR_AUTO = 0;
    public static final int LABEL_COLOR_THEME = 1;
    public static final int LABEL_COLOR_WHITE = 2;
    public static final int LABEL_COLOR_BLACK = 3;

    /** Single custom icon rule mapping one or more key text labels to a PNG bitmap. */
    public static final class KeyIconRule {
        public final String id;
        public final String label;
        public final String fileName;
        public final String[] matchKeys;
        public final boolean matchLangFamily;
        public final Bitmap bitmap;
        public final boolean fillKey;
        public final boolean keepLabel;
        public final int labelColorMode;
        public final boolean hasAlpha;
        public final boolean darkImage;
        /** Optional explicit ARGB tint color for icon mode ({@code null} = auto/default). */
        public final Integer tintColor;

        KeyIconRule(String id, String label, String fileName, String[] matchKeys,
                    boolean matchLangFamily, Bitmap bitmap, boolean fillKey, boolean keepLabel,
                    int labelColorMode, boolean hasAlpha, boolean darkImage) {
            this(id, label, fileName, matchKeys, matchLangFamily, bitmap, fillKey, keepLabel,
                    labelColorMode, hasAlpha, darkImage, null);
        }

        KeyIconRule(String id, String label, String fileName, String[] matchKeys,
                    boolean matchLangFamily, Bitmap bitmap, boolean fillKey, boolean keepLabel,
                    int labelColorMode, boolean hasAlpha, boolean darkImage, Integer tintColor) {
            this.id = id;
            this.label = label;
            this.fileName = fileName;
            this.matchKeys = matchKeys;
            this.matchLangFamily = matchLangFamily;
            this.bitmap = bitmap;
            this.fillKey = fillKey;
            this.keepLabel = keepLabel;
            this.labelColorMode = labelColorMode;
            this.hasAlpha = hasAlpha;
            this.darkImage = darkImage;
            this.tintColor = tintColor;
        }

        public int displayMode() {
            if (!fillKey) return ICON_MODE_ICON;
            return keepLabel ? ICON_MODE_BG_TEXT : ICON_MODE_FILL;
        }
    }

    public static final String GLOBAL_THEME_ID = "__global__";
    private static final String DEFAULT_STOCK_THEME_ID = "7c610bde-6840-4f22-824f-c3d71efffb61";
    private static final String BY_THEME_DIR = "by_theme";
    private static final String SELECTED_THEME_FILE = "selected_theme";
    private static final String PENDING_NATIVE_THEME_FILE = "pending_native_theme";

    /** Entry in Theme Studio's theme picker (global profile or a specific SwiftKey theme). */
    public static final class ThemeSlot {
        public final String id;
        public final String displayName;
        public final String assetDir;
        public final boolean isGlobal;
        public final boolean hasOverride;

        ThemeSlot(String id, String displayName, String assetDir, boolean isGlobal, boolean hasOverride) {
            this.id = id;
            this.displayName = displayName;
            this.assetDir = assetDir;
            this.isGlobal = isGlobal;
            this.hasOverride = hasOverride;
        }
    }

    private static volatile boolean initialized = false;
    private static volatile File studioDir;
    private static File storageRoot;
    private static volatile boolean portableStyle;
    private static volatile String cachedSelectedThemeId = GLOBAL_THEME_ID;
    private static volatile ThemeStudioEngine.ThemeConfig cachedConfig = new ThemeStudioEngine.ThemeConfig();
    private static volatile ThemeStudioEngine.ThemeConfig selectedConfig = new ThemeStudioEngine.ThemeConfig();
    private static volatile ThemeStudioEngine.ThemeConfig livePreviewOverride = null;
    private static volatile String previewingSlotId;
    private static volatile String cachedCustomStyle = null;
    private static volatile float cachedFontScale = 1.0f;
    private static volatile float cachedMainOffsetX = 0.0f;
    private static volatile float cachedMainOffsetY = 0.0f;
    private static volatile float cachedKeyGapH = 0.0f;
    private static volatile float cachedKeyGapV = 0.0f;
    private static volatile float cachedSecondaryFontScale = 1.0f;
    private static volatile float cachedSecondaryOffsetX = 0.0f;
    private static volatile float cachedSecondaryOffsetY = 0.0f;
    private static volatile float cachedSecondaryOpacity = 1.0f;
    private static volatile boolean cachedHideSecondary = false;
    private static volatile boolean cachedSeamlessOn = false;
    private static volatile Integer cachedSeamlessBorderColor = null;
    private static volatile float cachedSeamlessBorderWidthDp = 1.0f;
    private static volatile Integer cachedKeyTint = null;
    private static volatile Integer cachedFuncKeyTint = null;
    private static volatile Bitmap cachedLangKeyIcon = null;
    private static volatile KeyIconRule[] cachedIconRules = new KeyIconRule[0];
    private static volatile int cachedIconScalePercent = DEFAULT_ICON_SCALE_PERCENT;
    private static volatile float cachedIconScale = DEFAULT_ICON_SCALE_PERCENT / 100f;
    private static volatile int langKeyIconVersion = 0;
    private static volatile boolean cachedLangKeyTint = false;
    private static volatile String lastThemeName = "";
    private static volatile android.graphics.Typeface liveMainTypeface = null;
    private static volatile float liveMainTextSizeRatio = 0f;
    private static volatile float liveMainTextScaleX = 1f;
    private static volatile android.graphics.Typeface liveHintTypeface = null;
    private static volatile float liveHintTextSizeRatio = 0f;

    public static boolean hasCapturedLiveFont() {
        return liveMainTextSizeRatio > 0f && liveHintTextSizeRatio > 0f;
    }

    public static void captureLiveMainFont(android.graphics.Typeface tf, float sizeRatio, float scaleX) {
        if (sizeRatio > 0.15f && sizeRatio < 0.95f) {
            boolean first = liveMainTextSizeRatio <= 0f;
            liveMainTypeface = tf;
            liveMainTextSizeRatio = sizeRatio;
            if (scaleX > 0.5f && scaleX < 1.5f) liveMainTextScaleX = scaleX;
            if (first) ThemeStudioScreen.notifyActiveLayoutChanged();
        }
    }

    public static void captureLiveHintFont(android.graphics.Typeface tf, float sizeRatio) {
        if (sizeRatio > 0.08f && sizeRatio < 0.55f) {
            boolean first = liveHintTextSizeRatio <= 0f;
            liveHintTypeface = tf;
            liveHintTextSizeRatio = sizeRatio;
            if (first) ThemeStudioScreen.notifyActiveLayoutChanged();
        }
    }

    public static android.graphics.Typeface liveMainTypeface() { return liveMainTypeface; }
    public static float liveMainTextSizeRatio() { return liveMainTextSizeRatio; }
    public static float liveMainTextScaleX() { return liveMainTextScaleX; }
    public static android.graphics.Typeface liveHintTypeface() { return liveHintTypeface; }
    public static float liveHintTextSizeRatio() { return liveHintTextSizeRatio; }

    public interface NativeThemePreview {
        void patch_previewTheme(String id);
        void patch_selectTheme(String id);
    }

    public static void logThemeLoadFailure(Throwable t) {
        Log.e(TAG, "Native theme load failed", t);
    }

    public interface NativePagePreview {
        void patch_previewPage(int keyAction, int numberPosition);
    }

    private static volatile NativePagePreview nativePages;
    private static volatile int activePageAction = 2;
    private static volatile int requestedPreviewPage = 0;
    private static volatile Runnable mirrorListener;
    private static volatile String lastRenderedThemeId = null;
    private static volatile long themeSwitchSeq = 0L;
    private static volatile long drawnThemeSeq = 0L;

    public static long themeSwitchSeq() {
        return themeSwitchSeq;
    }
    private static volatile java.lang.ref.WeakReference<android.view.View> liveKeyboardFrameRef =
            new java.lang.ref.WeakReference<>(null);

    public static void rememberLiveKeyboardFrame(android.view.View frame) {
        if (frame != null && frame.getWidth() > 0 && frame.getHeight() > 0) {
            liveKeyboardFrameRef = new java.lang.ref.WeakReference<>(frame);
        }
    }

    public static android.view.View peekLiveKeyboardFrame() {
        android.view.View v = liveKeyboardFrameRef.get();
        return (v != null && v.getWidth() > 0 && v.getHeight() > 0) ? v : null;
    }

    public static void rememberNativePage(Object controller) {
        nativePages = (NativePagePreview) controller;
    }

    public static void rememberNativePageAction(int action) {
        activePageAction = action;
        if (action == 2) requestedPreviewPage = 0;
        else if (action == 6) requestedPreviewPage = 2;
    }

    public static void setMirrorListener(Runnable listener) {
        mirrorListener = listener;
    }

    public static boolean hasMirrorListener() {
        return mirrorListener != null;
    }

    public static void notifyLiveKeyboardDrawn() {
        drawnThemeSeq = themeSwitchSeq;
        Runnable r = mirrorListener;
        if (r != null) r.run();
    }

    static boolean canUseLiveMirrorForSelectedTheme() {
        if (drawnThemeSeq < themeSwitchSeq) return false;
        String selId = cachedSelectedThemeId;
        if (selId == null || GLOBAL_THEME_ID.equals(selId)) return true;
        String rendered = lastRenderedThemeId;
        return rendered != null && rendered.equals(selId);
    }

    static int currentKeyboardPage() {
        if (activePageAction == 2) return 0;
        if (activePageAction == 6) return 2;
        if (activePageAction == 5) return requestedPreviewPage == 3 ? 3 : 1;
        return requestedPreviewPage;
    }

    static boolean canSwitchKeyboardPage() {
        return nativePages != null;
    }

    static android.view.View findLiveKeyboardFrame() {
        android.view.View cached = peekLiveKeyboardFrame();
        if (cached != null && cached.isAttachedToWindow()) return cached;
        try {
            android.inputmethodservice.InputMethodService ims =
                    hooman.morphe.extension.swiftkey.gigaam.GigaAmVoiceHook.getActiveInputMethodService();
            if (ims != null && ims.getWindow() != null && ims.getWindow().getWindow() != null) {
                android.view.View decor = ims.getWindow().getWindow().getDecorView();
                if (decor != null) {
                    android.view.View byClass = findKeyboardFrameByClass(decor);
                    if (byClass != null) {
                        rememberLiveKeyboardFrame(byClass);
                        return byClass;
                    }
                    String pkg = ims.getPackageName();
                    String[] names = new String[]{"keyboard_frame", "keyboard_frame_keyboard_view", "keyboard_frame_flow_view"};
                    for (String name : names) {
                        int id = ims.getResources().getIdentifier(name, "id", pkg);
                        if (id != 0) {
                            android.view.View v = decor.findViewById(id);
                            if (v != null && v.getWidth() > 0 && v.getHeight() > 0) {
                                rememberLiveKeyboardFrame(v);
                                return v;
                            }
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return cached;
    }

    private static android.view.View findKeyboardFrameByClass(android.view.View v) {
        if (v == null) return null;
        if ("com.touchtype.keyboard.view.frames.KeyboardFrame".equals(v.getClass().getName())
                && v.getWidth() > 0 && v.getHeight() > 0) {
            return v;
        }
        if (v instanceof android.view.ViewGroup) {
            android.view.ViewGroup vg = (android.view.ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                android.view.View found = findKeyboardFrameByClass(vg.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    static void previewKeyboardPage(int page) {
        NativePagePreview controller = nativePages;
        if (controller == null) return;
        try {
            requestedPreviewPage = page;
            controller.patch_previewPage(page == 0 ? 2 : page == 2 ? 6 : 5,
                    page == 3 ? 3 : 1);
            notifyLiveKeyboardDrawn();
        } catch (RuntimeException e) {
            Log.w(TAG, "Could not switch the keyboard preview page", e);
        }
    }

    private static NativeThemePreview nativeThemes;
    private static String nativeThemeId;
    private static String themeBeforePreview;
    private static String previewingAssetDir;
    private static String pendingNativeThemeId;

    private static void clearCatalogSelectionFileLocked() {
        activeCatalogDir = null;
        if (studioDir != null) {
            File f = new File(studioDir, CATALOG_SELECTION_FILE);
            if (f.exists()) f.delete();
        }
    }

    public static synchronized void rememberNativeThemeManager(Object manager) {
        if (!(manager instanceof NativeThemePreview)) return;
        nativeThemes = (NativeThemePreview) manager;
        ensureInitialized(null);
        if (pendingNativeThemeId != null && !pendingNativeThemeId.isEmpty()) {
            final String toApply = pendingNativeThemeId;
            final NativeThemePreview previewRef = nativeThemes;
            setPendingNativeThemeLocked(null);
            clearCatalogSelectionFileLocked();
            Log.i(TAG, "Applying deferred native theme on manager init: " + toApply);
            new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                try {
                    previewRef.patch_selectTheme(toApply);
                } catch (Throwable t) {
                    Log.w(TAG, "Deferred native theme switch failed: " + toApply, t);
                }
            });
        }
    }

    public static synchronized void rememberNativeTheme(Object manager, String id) {
        if (!(manager instanceof NativeThemePreview)) return;
        nativeThemes = (NativeThemePreview) manager;
        ensureInitialized(null);
        if (pendingNativeThemeId != null && !pendingNativeThemeId.isEmpty()
                && !pendingNativeThemeId.equalsIgnoreCase(id)) {
            final String toApply = pendingNativeThemeId;
            final NativeThemePreview previewRef = nativeThemes;
            setPendingNativeThemeLocked(null);
            clearCatalogSelectionFileLocked();
            Log.i(TAG, "Applying deferred native theme on theme change: " + toApply);
            new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                try {
                    previewRef.patch_selectTheme(toApply);
                } catch (Throwable t) {
                    Log.w(TAG, "Deferred native theme switch failed: " + toApply, t);
                }
            });
        } else if (pendingNativeThemeId != null && pendingNativeThemeId.equalsIgnoreCase(id)) {
            setPendingNativeThemeLocked(null);
            clearCatalogSelectionFileLocked();
        }
        boolean changed = id != null && !id.equals(nativeThemeId);
        boolean switchedFromAnother = changed && nativeThemeId != null && !nativeThemeId.isEmpty();
        nativeThemeId = id;
        if (changed) {
            themeSwitchSeq++;
            if (switchedFromAnother && previewingSlotId == null) {
                livePreviewOverride = null;
                lastLiveHadStyleOverrides = false;
                activeStyle = null;
            }
            if (studioDir != null) updateEffectiveCacheLocked();
        }
    }

    static synchronized void tryOnTheme(ThemeSlot slot) {
        livePreviewOverride = null;
        lastLiveHadStyleOverrides = false;
        if (slot.isGlobal) {
            endThemePreview();
            return;
        }
        previewingSlotId = slot.id;
        previewingAssetDir = slot.assetDir != null ? slot.assetDir.trim() : "";
        themeSwitchSeq++;
        if (!previewingAssetDir.isEmpty() && nativeThemes != null) {
            if (themeBeforePreview == null && nativeThemeId != null) {
                themeBeforePreview = nativeThemeId;
            }
            updateEffectiveCacheLocked();
            nativeThemes.patch_previewTheme(previewingAssetDir);
        } else {
            updateEffectiveCacheLocked();
        }
    }

    private static boolean lastLiveHadStyleOverrides = false;

    static synchronized void endThemePreview() {
        String restore = themeBeforePreview;
        themeBeforePreview = null;
        previewingSlotId = null;
        previewingAssetDir = null;
        boolean hadLive = livePreviewOverride != null;
        livePreviewOverride = null;
        lastLiveHadStyleOverrides = false;
        themeSwitchSeq++;
        updateEffectiveCacheLocked();
        if (restore != null && nativeThemes != null) nativeThemes.patch_previewTheme(restore);
        else if (hadLive) refreshActiveTheme();
    }

    static synchronized void commitThemePreview() {
        String committedDir = previewingAssetDir;
        themeBeforePreview = null;
        previewingSlotId = null;
        previewingAssetDir = null;
        livePreviewOverride = null;
        lastLiveHadStyleOverrides = false;
        if (committedDir != null && !committedDir.isEmpty()) {
            clearCatalogSelectionFileLocked();
            if (nativeThemes != null) {
                setPendingNativeThemeLocked(null);
                nativeThemeId = committedDir;
                final NativeThemePreview host = nativeThemes;
                final String dir = committedDir;
                new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                    try {
                        host.patch_selectTheme(dir);
                        notifyLiveKeyboardDrawn();
                    } catch (Throwable t) {
                        Log.w(TAG, "Commit native theme select failed: " + dir, t);
                    }
                });
            } else {
                setPendingNativeThemeLocked(committedDir);
            }
        }
        updateEffectiveCacheLocked();
    }

    static synchronized void applyLivePreview(ThemeStudioEngine.ThemeConfig edited, boolean reloadStyle) {
        livePreviewOverride = edited != null ? edited.copy() : null;
        updateEffectiveCacheLocked();
        boolean hasStyle = cachedConfig != null && cachedConfig.enabled && cachedConfig.hasStyleJsonOverrides();
        if (reloadStyle || (lastLiveHadStyleOverrides && !hasStyle)) {
            lastLiveHadStyleOverrides = hasStyle;
            refreshActiveTheme();
        } else {
            invalidateLiveKeyboardView();
        }
    }

    public static void invalidateLiveKeyboardView() {
        try {
            android.view.View liveFrame = peekLiveKeyboardFrame();
            if (liveFrame != null) invalidateTree(liveFrame);
            android.inputmethodservice.InputMethodService ime =
                    hooman.morphe.extension.swiftkey.gigaam.GigaAmVoiceHook.getActiveInputMethodService();
            if (ime == null || !ime.isInputViewShown() || ime.getWindow() == null || ime.getWindow().getWindow() == null) return;
            android.view.View decor = ime.getWindow().getWindow().getDecorView();
            if (decor != null) invalidateTree(decor);
        } catch (Throwable ignored) {
        }
    }

    private static void invalidateTree(android.view.View view) {
        view.invalidate();
        if (view instanceof android.view.ViewGroup) {
            android.view.ViewGroup vg = (android.view.ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                invalidateTree(vg.getChildAt(i));
            }
        }
    }

    static synchronized void selectActiveThemeOnOpen(Context context) {
        ensureInitialized(context);
        if (studioDir == null) return;
        // Keep active gallery theme profile intact when opening Theme Studio.
        if (activeFolder != null) return;
        String targetId = null;
        List<ThemeSlot> slots = listThemes(context);
        String activeDir = (nativeThemeId != null && !nativeThemeId.isEmpty()) ? nativeThemeId : activeCatalogDir;
        if (activeDir != null && !activeDir.isEmpty()) {
            String normNative = normalizeThemeId(activeDir);
            for (ThemeSlot slot : slots) {
                if (!slot.isGlobal && (slot.assetDir.equals(activeDir) || slot.id.equals(normNative))) {
                    targetId = slot.id;
                    break;
                }
            }
        }
        if (targetId == null && lastThemeName != null && !lastThemeName.isEmpty()) {
            String normLast = normalizeThemeId(lastThemeName);
            for (ThemeSlot slot : slots) {
                if (!slot.isGlobal && slot.id.equals(normLast)) {
                    targetId = slot.id;
                    break;
                }
            }
        }
        if (targetId != null) {
            selectTheme(context, targetId);
        }
    }

    static synchronized void refreshActiveTheme() {
        if (nativeThemes != null && nativeThemeId != null) {
            nativeThemes.patch_previewTheme(nativeThemeId);
            notifyLiveKeyboardDrawn();
        }
    }
    private static final String LAST_RAW_STYLE_FILE = "last_raw_style.json";

    private ThemeStudioRuntime() {
    }

    /** Patched to return true by ThemeStudioPatch when the Morphe patch is enabled. */
    public static boolean isPatchEnabled() {
        return false;
    }

    /** Fast zero-allocation getter used by KeyDrawHook when drawing key label layers. */
    public static float fontScale() {
        return cachedFontScale;
    }

    /** Horizontal shift fraction (-0.30..0.30) for main key label layer. */
    public static float mainOffsetX() {
        return cachedMainOffsetX;
    }

    /** Vertical shift fraction (-0.30..0.30) for main key label layer. */
    public static float mainOffsetY() {
        return cachedMainOffsetY;
    }

    /** Horizontal visual gap adjustment between keys in dp (-4..12; 0 = theme default). */
    public static float keyGapH() {
        return cachedKeyGapH;
    }

    /** Vertical visual gap adjustment between keys in dp (-4..12; 0 = theme default). */
    public static float keyGapV() {
        return cachedKeyGapV;
    }

    /** True when either horizontal or vertical key gap override is non-zero. */
    public static boolean hasKeyGap() {
        return cachedKeyGapH != 0.0f || cachedKeyGapV != 0.0f;
    }

    public static boolean isSeamlessForced() {
        return cachedSeamlessOn;
    }

    public static Integer seamlessBorderColor() {
        return cachedSeamlessBorderColor;
    }

    public static float seamlessBorderWidthDp() {
        return cachedSeamlessBorderWidthDp;
    }

    public static boolean hasLiveBackgroundOverride() {
        return cachedSeamlessOn || cachedKeyTint != null || cachedFuncKeyTint != null;
    }

    public static Integer liveKeyTintColor(boolean isFunc) {
        return isFunc ? (cachedFuncKeyTint != null ? cachedFuncKeyTint : cachedKeyTint) : cachedKeyTint;
    }

    /** Scale multiplier (0.50..2.00) for secondary hint label layers. */
    public static float secondaryFontScale() {
        return cachedSecondaryFontScale;
    }

    /** Horizontal shift fraction (-0.30..0.50) for secondary hint label layers. */
    public static float secondaryOffsetX() {
        return cachedSecondaryOffsetX;
    }

    /** Vertical shift fraction (-0.30..0.50) for secondary hint label layers. */
    public static float secondaryOffsetY() {
        return cachedSecondaryOffsetY;
    }

    /** Opacity multiplier (0.0..1.0) for secondary hint label layers. */
    public static float secondaryOpacity() {
        return cachedSecondaryOpacity;
    }

    /** Returns true when any live label scale, offset, opacity, hideSecondary, or custom key icon override is active. */
    public static boolean hasLiveLabelTransforms() {
        return hasLabelOverrides() || cachedFontScale != 1.0f
                || cachedMainOffsetX != 0.0f
                || cachedMainOffsetY != 0.0f
                || cachedSecondaryFontScale != 1.0f
                || cachedSecondaryOffsetX != 0.0f
                || cachedSecondaryOffsetY != 0.0f
                || cachedSecondaryOpacity < 0.999f
                || (cachedConfig.enabled && cachedIconRules.length > 0);
    }

    public static Bitmap spaceImage() {
        KeyIconRule r = spaceIconRule();
        return r != null ? r.bitmap : null;
    }

    public static KeyIconRule spaceIconRule() {
        return cachedConfig.spaceImage ? findKeyIconRuleForLabel("SwiftKey") : null;
    }

    public static boolean replaceSpaceBrand() {
        return cachedConfig.enabled && (cachedConfig.showSpacebarBrand == ThemeStudioEngine.OFF || spaceIconRule() != null);
    }

    public static boolean hasCustomKeyIcons() {
        return cachedConfig.enabled && cachedIconRules.length > 0;
    }

    /** True when an imported custom style is active. Stock SwiftKey themes keep this empty. */
    public static boolean hasActiveCustomStyle() {
        return cachedCustomStyle != null && !cachedCustomStyle.isEmpty();
    }

    public static float keyIconScale() {
        return cachedIconScale;
    }

    public static int keyIconScalePercent() {
        return cachedIconScalePercent;
    }

    /** Matches a drawn key label string against all active custom PNG rules. */
    public static Bitmap findKeyIconForLabel(String drawnText) {
        KeyIconRule r = findKeyIconRuleForLabel(drawnText);
        return r != null ? r.bitmap : null;
    }

    /** Matches a drawn key label string against all active custom icon rules (returns full metadata). */
    public static KeyIconRule findKeyIconRuleForLabel(String drawnText) {
        return cachedConfig.enabled ? findSavedKeyIconRule(drawnText) : null;
    }

    static Bitmap findSavedKeyIcon(String drawnText) {
        KeyIconRule r = findSavedKeyIconRule(drawnText);
        return r != null ? r.bitmap : null;
    }

    static KeyIconRule findSavedKeyIconRule(String drawnText) {
        KeyIconRule[] rules = cachedIconRules;
        if (rules.length == 0 || drawnText == null) return null;
        String compact = compactLabel(drawnText);
        if (compact.isEmpty() || compact.length() > 12) return null;
        for (int i = 0; i < rules.length; i++) {
            KeyIconRule r = rules[i];
            if (r.bitmap == null || r.bitmap.isRecycled()) continue;
            if (r.matchLangFamily && isLangFamilyKey(compact)) {
                return r;
            }
            for (int j = 0; j < r.matchKeys.length; j++) {
                if (compact.equals(r.matchKeys[j])) {
                    return r;
                }
            }
        }
        return null;
    }

    /** Returns true when a custom icon rule should be solid-tinted to theme text color (never opaque photos or fill-key). */
    public static boolean shouldTintIconRule(KeyIconRule rule) {
        return rule != null && cachedLangKeyTint && rule.hasAlpha && !rule.fillKey;
    }

    /**
     * Resolves the tint color for a custom key icon rendered in icon mode ({@code !fillKey}),
     * preferring the rule's explicit {@code tintColor} over the global auto-tint toggle.
     */
    public static Integer resolveIconTintColor(KeyIconRule rule, int fallbackTextColor) {
        if (rule == null || rule.fillKey) return null;
        if (rule.tintColor != null) return rule.tintColor;
        return shouldTintIconRule(rule) ? fallbackTextColor : null;
    }

    /**
     * Resolves the contrast text color to draw on top of a key image, or {@code null} to preserve
     * the active theme's original text color.
     */
    public static Integer resolveRuleLabelColor(KeyIconRule rule) {
        if (rule == null || !rule.fillKey) return null;
        switch (rule.labelColorMode) {
            case LABEL_COLOR_THEME:
                return null;
            case LABEL_COLOR_WHITE:
                return 0xFFFFFFFF;
            case LABEL_COLOR_BLACK:
                return 0xFF141414;
            case LABEL_COLOR_AUTO:
            default:
                return rule.darkImage ? 0xFFFFFFFF : 0xFF141414;
        }
    }

    static String labelColorModeToString(int mode) {
        switch (mode) {
            case LABEL_COLOR_THEME: return "theme";
            case LABEL_COLOR_WHITE: return "white";
            case LABEL_COLOR_BLACK: return "black";
            case LABEL_COLOR_AUTO:
            default: return "auto";
        }
    }

    static int parseLabelColorMode(String raw) {
        if (raw == null) return LABEL_COLOR_AUTO;
        String s = raw.trim().toLowerCase(Locale.US);
        if ("theme".equals(s)) return LABEL_COLOR_THEME;
        if ("white".equals(s)) return LABEL_COLOR_WHITE;
        if ("black".equals(s)) return LABEL_COLOR_BLACK;
        return LABEL_COLOR_AUTO;
    }

    private static String compactLabel(String raw) {
        if (raw == null) return "";
        String s = raw.trim().toUpperCase(Locale.US);
        if (ThemeStudioEngine.isNumberPadLabel(s)) return s;
        if (s.startsWith("SYM:") && s.length() > 4) s = s.substring(4);
        if (s.isEmpty()) return "";
        if (s.length() == 1) return s;
        return s.replace(" ", "").replace("/", "").replace("-", "")
                .replace("·", "").replace("•", "").replace(".", "")
                .replace(",", "").replace("|", "").replace("\\", "")
                .replace("\n", "").replace("\r", "");
    }

    static boolean isLanguageLabel(String text) {
        return isLangFamilyKey(compactLabel(text));
    }

    public static boolean hasLabelOverrides() {
        return cachedConfig.enabled && (!cachedConfig.labelSizes.isEmpty()
                || !cachedConfig.labelOffsetsX.isEmpty() || !cachedConfig.labelOffsetsY.isEmpty()
                || !cachedConfig.hintSizes.isEmpty()
                || !cachedConfig.hintOffsetsX.isEmpty() || !cachedConfig.hintOffsetsY.isEmpty());
    }

    private static String scopedLabelKey(String text) {
        return ThemeStudioEngine.pageTarget(text, currentKeyboardPage(), false);
    }

    public static float labelOffsetX(String text) {
        return cachedConfig.enabled ? cachedConfig.effectiveLabelOffsetX(scopedLabelKey(text)) / 100f : 0f;
    }

    public static float labelOffsetY(String text) {
        return cachedConfig.enabled ? cachedConfig.effectiveLabelOffsetY(scopedLabelKey(text)) / 100f : 0f;
    }

    public static float labelScale(String text) {
        return cachedConfig.enabled ? cachedConfig.labelScale(scopedLabelKey(text)) : 1f;
    }

    public static float hintScale(String text) {
        return cachedConfig.enabled ? cachedConfig.hintScale(scopedLabelKey(text)) : 1f;
    }

    public static float hintOffsetX(String text) {
        return cachedConfig.enabled ? cachedConfig.hintOffsetX(scopedLabelKey(text)) / 100f : 0f;
    }

    public static float hintOffsetY(String text) {
        return cachedConfig.enabled ? cachedConfig.hintOffsetY(scopedLabelKey(text)) / 100f : 0f;
    }

    private static boolean isLangFamilyKey(String compact) {
        return "EN".equals(compact)
                || "RU".equals(compact)
                || "ENRU".equals(compact)
                || "RUEN".equals(compact)
                || "ENG".equals(compact)
                || "RUS".equals(compact)
                || "РУС".equals(compact)
                || "АНГ".equals(compact);
    }

    /** Fast zero-allocation getter for the custom PNG icon replacing the En/Ru language key. */
    public static Bitmap langKeyIcon() {
        return cachedConfig.enabled ? cachedLangKeyIcon : null;
    }

    public static int langKeyIconVersion() {
        return langKeyIconVersion;
    }

    public static boolean tintLangKeyIcon() {
        return cachedLangKeyTint;
    }

    /**
     * Secondary hint visibility is owned only by SwiftKey's own "Long-press symbols" switch
     * (and the optional watermark style layered on top); theme profiles never hide hints.
     */
    public static boolean hideSecondary() {
        return false;
    }

    public static String getLastThemeName() {
        return lastThemeName;
    }

    /**
     * Hooked into SwiftKey's theme loader right after reading {@code style.json} as UTF-8.
     * Always returns a valid JSON string (falls back to {@code rawJson} on any error).
     */
    public static synchronized String transformStyleJson(String rawJson) {
        if (rawJson == null || rawJson.isEmpty()) return rawJson;
        try {
            ensureInitialized(null);
            String baseRaw = rawJson;
            String catalogDir = activeCatalogDir;
            if (catalogDir != null) {
                String catalogStyle = readBuiltInStyle(getCurrentApplication(), catalogDir);
                if (catalogStyle != null && ThemeStudioEngine.isValidStyleJson(catalogStyle)) {
                    baseRaw = catalogStyle;
                }
            }
            // Save the active theme's original style.json so Studio can preview/export it.
            saveLastRawStyleAsync(baseRaw);
            lastThemeName = ThemeStudioEngine.extractThemeName(baseRaw, "");

            activeStyle = baseRaw;
            String liveId = activeId(baseRaw);
            lastRenderedThemeId = normalizeThemeId(liveId);
            ThemeStudioEngine.ThemeConfig cfg = resolveConfigForTheme(liveId);
            String custom = catalogDir != null ? null : cachedCustomStyle;
            boolean allowCustom = custom != null && !custom.isEmpty() && cfg.enabled
                    && (previewingSlotId == null || GLOBAL_THEME_ID.equals(previewingSlotId));

            String base = allowCustom
                    ? (portableStyle ? custom : ThemeStudioEngine.mergeStyleJson(baseRaw, custom))
                    : baseRaw;
            // Never let a saved theme profile hide secondary hints.
            ThemeStudioEngine.ThemeConfig tweakCfg = cfg;
            if (cfg.hideSecondary) {
                tweakCfg = cfg.copy();
                tweakCfg.hideSecondary = false;
            }
            if (!tweakCfg.enabled || !tweakCfg.hasStyleJsonOverrides()) {
                return base;
            }
            String result = ThemeStudioEngine.applyTweaks(base, tweakCfg);
            if (ModSettings.debug()) {
                Log.d(TAG, "Transformed style.json (" + lastThemeName + "), len="
                        + rawJson.length() + " -> " + (result != null ? result.length() : 0));
            }
            return result != null ? result : base;
        } catch (Throwable t) {
            Log.e(TAG, "Failed to transform style.json", t);
            return rawJson;
        }
    }

    public static synchronized void ensureInitialized(Context context) {
        if (initialized && studioDir != null) return;
        Context base = context != null ? context : getCurrentApplication();
        if (base == null) return;
        try {
            Context app = base.getApplicationContext() != null ? base.getApplicationContext() : base;
            Context storage = app.createDeviceProtectedStorageContext();
            File dir = new File(storage.getFilesDir(), DIR_NAME);
            if (!dir.exists()) dir.mkdirs();
            storageRoot = dir;
            String active = readTextFile(new File(dir, ACTIVE_SNAPSHOT_FILE));
            File snapshot = active != null && active.matches("snapshot-[a-f0-9-]{36}") ? new File(dir, active) : null;
            studioDir = snapshot != null && snapshot.isDirectory() ? snapshot : dir;
            initialized = true;
            reloadLocked();
        } catch (Throwable t) {
            if (studioDir == null) initialized = false;
            Log.e(TAG, "Theme Studio init failed", t);
        }
    }

    private static String normalizeThemeId(String raw) {
        if (raw == null) return GLOBAL_THEME_ID;
        String s = raw.trim().toLowerCase(Locale.US);
        if (s.isEmpty() || GLOBAL_THEME_ID.equals(s)) return GLOBAL_THEME_ID;
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '_' || c == '-') {
                sb.append(c);
            } else if (c == ' ' || c == '/' || c == '.') {
                sb.append('_');
            }
        }
        String res = sb.toString().replaceAll("_+", "_");
        while (res.startsWith("_")) res = res.substring(1);
        while (res.endsWith("_")) res = res.substring(0, res.length() - 1);
        return res.isEmpty() ? GLOBAL_THEME_ID : res;
    }

    private static File configFileForTheme(String themeId) {
        String id = normalizeThemeId(themeId);
        if (GLOBAL_THEME_ID.equals(id)) {
            return new File(studioDir, CONFIG_FILE);
        }
        File dir = new File(new File(studioDir, BY_THEME_DIR), id);
        return new File(dir, CONFIG_FILE);
    }

    private static ThemeStudioEngine.ThemeConfig profileFromDisk(String themeId) {
        if (studioDir == null || themeId == null) return new ThemeStudioEngine.ThemeConfig();
        File f = configFileForTheme(themeId);
        if (!f.isFile() || f.length() == 0) return new ThemeStudioEngine.ThemeConfig();
        String json = readTextFile(f);
        return (json != null && !json.trim().isEmpty())
                ? ThemeStudioEngine.configFromJson(json) : new ThemeStudioEngine.ThemeConfig();
    }

    private static ThemeStudioEngine.ThemeConfig galleryProfileFromDisk() {
        if (activeFolder == null) return new ThemeStudioEngine.ThemeConfig();
        File f = new File(activeFolder, "gallery-config.json");
        if (!f.isFile() || f.length() == 0) return new ThemeStudioEngine.ThemeConfig();
        String json = readTextFile(f);
        return (json != null && !json.trim().isEmpty())
                ? ThemeStudioEngine.configFromJson(json) : new ThemeStudioEngine.ThemeConfig();
    }

    private static String resolveSlotIdForAssetDir(Context context, String assetDir, String fallbackName) {
        if (assetDir != null && !assetDir.isEmpty()) {
            Context app = context != null ? context : getCurrentApplication();
            if (app != null) {
                for (ThemeSlot slot : listThemes(app)) {
                    if (!slot.isGlobal && (slot.assetDir.equalsIgnoreCase(assetDir)
                            || slot.id.equalsIgnoreCase(normalizeThemeId(assetDir)))) {
                        return slot.id;
                    }
                }
            }
        }
        String base = (fallbackName != null && !fallbackName.trim().isEmpty()) ? fallbackName : assetDir;
        String id = normalizeThemeId(base);
        return GLOBAL_THEME_ID.equals(id) ? normalizeThemeId(assetDir) : id;
    }

    private static String slotIdForNativeTheme(String nativeId) {
        if (previewingSlotId != null) return previewingSlotId;
        if (nativeId != null && !nativeId.isEmpty()) {
            return resolveSlotIdForAssetDir(null, nativeId, nativeId);
        }
        return cachedSelectedThemeId;
    }

    private static volatile String lastEffectiveBoundLayout = "";

    public static String getActiveBoundLayoutPreset() {
        ThemeStudioEngine.ThemeConfig cfg = cachedConfig;
        if (cfg != null && cfg.boundLayoutPreset != null && !cfg.boundLayoutPreset.isEmpty()) {
            return "none".equals(cfg.boundLayoutPreset) ? "" : cfg.boundLayoutPreset;
        }
        return "";
    }

    private static void updateEffectiveCacheLocked() {
        ThemeStudioEngine.ThemeConfig global = profileFromDisk(GLOBAL_THEME_ID);
        ThemeStudioEngine.ThemeConfig profile;
        if (livePreviewOverride != null) {
            profile = livePreviewOverride;
        } else if (activeFolder != null) {
            profile = galleryProfileFromDisk();
        } else if (previewingSlotId != null) {
            profile = profileFromDisk(previewingSlotId);
        } else if (nativeThemeId != null) {
            String liveId = slotIdForNativeTheme(nativeThemeId);
            profile = GLOBAL_THEME_ID.equals(liveId) ? global : profileFromDisk(liveId);
        } else {
            profile = selectedConfig;
        }
        cachedConfig = ThemeStudioEngine.ThemeConfig.composeConfig(global, profile);
        updateFastCaches(cachedConfig);
        String newBound = getActiveBoundLayoutPreset();
        if (!newBound.equals(lastEffectiveBoundLayout)) {
            lastEffectiveBoundLayout = newBound;
            new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                app.morphe.extension.swiftkey.CustomLayoutsRuntime.invalidateBoundLayoutCache();
                if (canSwitchKeyboardPage() && currentKeyboardPage() == 0) {
                    previewKeyboardPage(1);
                    previewKeyboardPage(0);
                }
                notifyLiveKeyboardDrawn();
            });
        }
    }

    static ThemeStudioEngine.ThemeConfig previewConfigFor(ThemeStudioEngine.ThemeConfig edited) {
        ensureInitialized(null);
        if (studioDir == null) return edited;
        ThemeStudioEngine.ThemeConfig global = profileFromDisk(GLOBAL_THEME_ID);
        return ThemeStudioEngine.ThemeConfig.composeConfig(global, edited);
    }

    private static ThemeStudioEngine.ThemeConfig resolveConfigForTheme(String themeName) {
        if (livePreviewOverride != null) return cachedConfig;
        if (portableStyle) return cachedConfig;
        if (activeFolder != null) {
            return ThemeStudioEngine.ThemeConfig.composeConfig(
                    profileFromDisk(GLOBAL_THEME_ID), galleryProfileFromDisk());
        }
        String id = (themeName != null && !themeName.isEmpty()) ? normalizeThemeId(themeName) : cachedSelectedThemeId;
        return ThemeStudioEngine.ThemeConfig.composeConfig(profileFromDisk(GLOBAL_THEME_ID), profileFromDisk(id));
    }

    public static synchronized String getSelectedThemeId(Context context) {
        ensureInitialized(context);
        return cachedSelectedThemeId;
    }

    public static synchronized boolean hasThemeOverride(Context context, String themeId) {
        ensureInitialized(context);
        if (studioDir == null) return false;
        File f = configFileForTheme(themeId);
        return f.isFile() && f.length() > 0;
    }

    public static synchronized void selectTheme(Context context, String themeId) {
        ensureInitialized(context);
        if (studioDir == null) return;
        String id = normalizeThemeId(themeId);
        if (!GLOBAL_THEME_ID.equals(id) && activeFolder != null) {
            try {
                new ThemeGallery(studioDir).select("");
            } catch (Exception e) {
                Log.w(TAG, "Cannot leave gallery when selecting built-in theme", e);
            }
            activeFolder = null;
            galleryLabel = null;
            cachedCustomStyle = null;
        }
        if (!id.equals(cachedSelectedThemeId)) {
            themeSwitchSeq++;
        }
        cachedSelectedThemeId = id;
        livePreviewOverride = null;
        lastLiveHadStyleOverrides = false;
        writeTextFileAtomic(new File(studioDir, SELECTED_THEME_FILE), id);
        File f = configFileForTheme(id);
        String json = f.isFile() ? readTextFile(f) : null;
        selectedConfig = ThemeStudioEngine.configFromJson(json);
        updateEffectiveCacheLocked();
    }

    private static String readAssetText(java.io.InputStream in, int maxBytes) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int total = 0;
        int n;
        while ((n = in.read(buf)) != -1) {
            total += n;
            if (total > maxBytes) return null;
            out.write(buf, 0, n);
        }
        return new String(out.toByteArray(), StandardCharsets.UTF_8);
    }

    private static volatile String activeStyle;
    private static volatile java.util.Map<String, ThemeSlot> catalog;

    static ThemeSlot matchStyle(Context app,String json) {
        if (catalog == null) listThemes(app);
        return catalog == null ? null : catalog.get(json.trim());
    }

    private static String activeId(String json) {
        ThemeSlot slot = matchStyle(null,json);
        return slot == null ? lastThemeName : slot.id;
    }

    public static synchronized List<ThemeSlot> listThemes(Context context) {
        java.util.Map<String,ThemeSlot> index = new java.util.LinkedHashMap<>();
        ensureInitialized(context);
        List<ThemeSlot> out = new ArrayList<>();
        boolean globalOverride = studioDir != null && new File(studioDir, CONFIG_FILE).isFile();
        out.add(new ThemeSlot(GLOBAL_THEME_ID, "All themes (global)", "", true, globalOverride));

        java.util.LinkedHashMap<String, ThemeSlot> seen = new java.util.LinkedHashMap<>();
        Context app = context != null ? context : getCurrentApplication();
        if (app != null) {
            try {
                android.content.res.AssetManager am = app.getAssets();
                String[] dirs = am.list("themes");
                if (dirs != null) {
                    Arrays.sort(dirs);
                    for (String dir : dirs) {
                        if (dir == null || dir.isEmpty()) continue;
                        String stylePath = "themes/" + dir + "/style.json";
                        try (java.io.InputStream in = am.open(stylePath)) {
                            String fullJson = readAssetText(in, 512 * 1024);
                            if (fullJson == null || fullJson.isEmpty()) continue;
                            String name = ThemeStudioEngine.extractThemeName(fullJson, "").trim();
                            if (name.isEmpty()) name = dir;
                            String id = normalizeThemeId(name);
                            if (GLOBAL_THEME_ID.equals(id)) id = normalizeThemeId(dir);
                            ThemeSlot first = seen.get(id);
                            if (first != null) {
                                String dupPrefix = I18n.tr("вариант ", "variant ", "variante ");
                                if (first.displayName.equals(name)) {
                                    seen.put(id,new ThemeSlot(id,name+" ("+dupPrefix+"1)",first.assetDir,false,first.hasOverride));
                                }
                                int variant = 2;
                                for (ThemeSlot slot : seen.values()) if (slot.displayName.startsWith(name+" ("+dupPrefix)) variant++;
                                name += " (" + dupPrefix + (variant-1) + ")";
                                id += "_" + normalizeThemeId(dir);
                            }
                            ThemeSlot entry = new ThemeSlot(id,name,dir,false,hasThemeOverride(app,id));
                            seen.put(id,entry);
                            index.put(fullJson.trim(),entry);
                        } catch (Throwable ignored) {
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        if (!index.isEmpty()) catalog = index;
        String last = lastThemeName;
        if (last != null && !last.isEmpty()) {
            String lastId = normalizeThemeId(last);
            if (!GLOBAL_THEME_ID.equals(lastId) && !seen.containsKey(lastId)) {
                seen.put(lastId, new ThemeSlot(lastId, last, "", false, hasThemeOverride(app, lastId)));
            }
        }
        List<ThemeSlot> sorted = new ArrayList<>(seen.values());
        sorted.sort((a, b) -> a.displayName.compareToIgnoreCase(b.displayName));
        out.addAll(sorted);
        return out;
    }

    public static synchronized File getStudioDir(Context context) {
        ensureInitialized(context);
        return studioDir;
    }

    public static synchronized void reloadFromDisk(Context context) {
        ensureInitialized(context);
        if (studioDir != null) {
            reloadLocked();
        }
    }

    private static java.lang.ref.WeakReference<Object> loader;
    private static Object currentRequest;
    private static String reloadMethod;
    private static volatile File activeFolder;
    private static volatile String activeCatalogDir;
    private static volatile String galleryLabel;

    public static synchronized void rememberLoader(Object manager, Object request, String method) {
        if (manager != null) loader = new java.lang.ref.WeakReference<>(manager);
        if (request != null) currentRequest = request;
        if (method != null && !method.isEmpty()) reloadMethod = method;
    }

    static boolean refreshKeyboard() {
        Object manager, request;
        String name;
        synchronized (ThemeStudioRuntime.class) {
            manager = loader == null ? null : loader.get();
            request = currentRequest;
            name = reloadMethod;
        }
        if (manager != null && request != null && name != null) {
            try {
                manager.getClass().getMethod(name, request.getClass()).invoke(manager, request);
                return true;
            } catch (Exception error) {
                Log.w(TAG, "Theme refresh unavailable", error);
            }
        }
        refreshActiveTheme();
        return true;
    }

    private static String readBuiltInStyle(Context context, String dir) {
        Context app = context != null ? context : getCurrentApplication();
        if (app == null || dir == null || !dir.matches("[A-Za-z0-9_.-]+") || dir.contains("..")) return null;
        try (java.io.InputStream in = app.getAssets().open("themes/" + dir + "/style.json")) {
            return readAssetText(in, 512 * 1024);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static synchronized boolean selectCatalogTheme(Context context, String assetDir) {
        ensureInitialized(context);
        if (studioDir == null || assetDir == null) return false;
        String dir = assetDir.trim();
        String json = readBuiltInStyle(context, dir);
        if (json == null || !ThemeStudioEngine.isValidStyleJson(json)) return false;
        try {
            new ThemeGallery(studioDir).select("");
        } catch (Exception e) {
            Log.e(TAG, "Cannot leave gallery", e);
            return false;
        }
        new File(studioDir, CATALOG_SELECTION_FILE).delete();
        activeCatalogDir = null;
        themeBeforePreview = null;
        previewingSlotId = null;
        previewingAssetDir = null;
        livePreviewOverride = null;
        lastLiveHadStyleOverrides = false;
        // Find matching ThemeSlot id for per-theme Studio profile tracking.
        String slotId = null;
        for (ThemeSlot s : listThemes(context)) {
            if (dir.equalsIgnoreCase(s.assetDir) || dir.equalsIgnoreCase(s.id)) {
                slotId = s.id;
                break;
            }
        }
        if (slotId != null) {
            selectTheme(context, slotId);
        }
        if (nativeThemes != null) {
            setPendingNativeThemeLocked(null);
            Log.i(TAG, "Catalog selecting native theme immediately: " + dir);
            nativeThemeId = dir;
            final NativeThemePreview host = nativeThemes;
            new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                try {
                    host.patch_selectTheme(dir);
                    notifyLiveKeyboardDrawn();
                } catch (Throwable t) {
                    Log.w(TAG, "Catalog native theme select failed: " + dir, t);
                }
            });
        } else {
            Log.i(TAG, "Catalog deferring native theme until manager init: " + dir);
            setPendingNativeThemeLocked(dir);
            writeTextFileAtomic(new File(studioDir, CATALOG_SELECTION_FILE), dir);
        }
        reloadLocked();
        return true;
    }

    public static synchronized boolean resetCatalogSelection(Context context) {
        ensureInitialized(context);
        if (studioDir == null) return false;
        try {
            new ThemeGallery(studioDir).select("");
        } catch (Exception e) {
            Log.e(TAG, "Cannot reset gallery", e);
            return false;
        }
        new File(studioDir, CATALOG_SELECTION_FILE).delete();
        activeCatalogDir = null;
        if (nativeThemes != null) {
            setPendingNativeThemeLocked(null);
            nativeThemeId = "light_dark_theme";
            final NativeThemePreview host = nativeThemes;
            new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                try {
                    host.patch_selectTheme("light_dark_theme");
                    notifyLiveKeyboardDrawn();
                } catch (Throwable t) {
                    Log.w(TAG, "Catalog native theme reset failed", t);
                }
            });
        }
        reloadLocked();
        return true;
    }

    public static synchronized String getActiveCatalogDir(Context context) {
        ensureInitialized(context);
        if (activeCatalogDir != null) return activeCatalogDir;
        return nativeThemeId;
    }

    private static void reloadLocked() {
        if (studioDir == null) return;
        portableStyle = new File(studioDir, PORTABLE_STYLE_FILE).isFile();
        if (pendingNativeThemeId == null) {
            String pending = readTextFile(new File(studioDir, PENDING_NATIVE_THEME_FILE));
            if (pending != null && !pending.trim().isEmpty()) {
                pendingNativeThemeId = pending.trim();
            }
        }
        String sel = readTextFile(new File(studioDir, SELECTED_THEME_FILE));
        cachedSelectedThemeId = normalizeThemeId(sel);
        activeFolder = null;
        activeCatalogDir = null;
        galleryLabel = null;
        File cfgFile = configFileForTheme(cachedSelectedThemeId);
        try {
            ThemeGallery gallery = new ThemeGallery(studioDir);
            activeFolder = gallery.dir(gallery.active());
            if (activeFolder != null) {
                galleryLabel = gallery.name(gallery.active());
                cachedSelectedThemeId = GLOBAL_THEME_ID;
                File profile = new File(activeFolder, "gallery-config.json");
                if (profile.exists()) cfgFile = profile;
            }
        } catch (Exception error) {
            Log.e(TAG, "Cannot load gallery", error);
        }
        if (activeFolder == null) {
            String catalog = readTextFile(new File(studioDir, CATALOG_SELECTION_FILE));
            catalog = catalog == null ? null : catalog.trim();
            String catalogStyle = readBuiltInStyle(null, catalog);
            if (catalogStyle != null && ThemeStudioEngine.isValidStyleJson(catalogStyle)) {
                activeCatalogDir = catalog;
                String catalogName = ThemeStudioEngine.extractThemeName(catalogStyle, catalog).trim();
                String catalogId = resolveSlotIdForAssetDir(null, catalog, catalogName);
                cachedSelectedThemeId = catalogId;
                cfgFile = configFileForTheme(catalogId);
            }
        }
        String cfgJson = cfgFile.isFile() ? readTextFile(cfgFile) : null;
        selectedConfig = ThemeStudioEngine.configFromJson(cfgJson);
        updateEffectiveCacheLocked();

        String custom = activeFolder == null ? null : readTextFile(new File(activeFolder, CUSTOM_STYLE_FILE));
        if (custom != null && ThemeStudioEngine.isValidStyleJson(custom)) {
            cachedCustomStyle = custom;
        } else {
            cachedCustomStyle = null;
        }

        File iconsDir = new File(studioDir, CUSTOM_ICONS_DIR);
        String tintRaw = readTextFile(new File(iconsDir, LANG_KEY_TINT_FILE));
        cachedLangKeyTint = "1".equals(tintRaw != null ? tintRaw.trim() : "");

        String scaleRaw = readTextFile(new File(iconsDir, ICON_SCALE_FILE));
        int parsedScale = DEFAULT_ICON_SCALE_PERCENT;
        if (scaleRaw != null) {
            try {
                parsedScale = Integer.parseInt(scaleRaw.trim());
            } catch (Throwable ignored) {
            }
        }
        cachedIconScalePercent = Math.max(40, Math.min(100, parsedScale));
        cachedIconScale = cachedIconScalePercent / 100f;

        reloadIconRulesLocked(iconsDir);
        langKeyIconVersion++;
    }

    private static void reloadIconRulesLocked(File iconsDir) {
        List<KeyIconRule> list = new ArrayList<>();
        File rulesFile = new File(iconsDir, ICON_RULES_FILE);
        String json = readTextFile(rulesFile);
        if (json != null && !json.trim().isEmpty()) {
            try {
                JSONArray arr = new JSONArray(json);
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject o = arr.optJSONObject(i);
                    if (o == null) continue;
                    String id = o.optString("id", "").trim();
                    String label = o.optString("label", "").trim();
                    String fileName = o.optString("file", "").trim();
                    if (id.isEmpty() || label.isEmpty() || fileName.isEmpty() || fileName.contains("..") || fileName.contains("/")) {
                        continue;
                    }
                    File f = new File(iconsDir, fileName);
                    if (!f.isFile() || f.length() == 0 || f.length() > MAX_ASSET_BYTES) continue;
                    Bitmap bmp = BitmapFactory.decodeFile(f.getAbsolutePath());
                    if (bmp == null) continue;
                    boolean hasAlpha = hasBitmapTransparency(bmp);
                    boolean fillKey = o.has("fillKey") ? o.optBoolean("fillKey", false) : !hasAlpha;
                    boolean keepLabel = fillKey && o.optBoolean("keepLabel", false);
                    int labelColorMode = parseLabelColorMode(o.optString("labelColor", "auto"));
                    Integer tintColor = (o.has("tintColor") && !o.isNull("tintColor")) ? o.optInt("tintColor") : null;
                    String[] explicitKeys = readJsonStringArray(o.optJSONArray("keys"));
                    list.add(buildRule(id, label, fileName, explicitKeys, bmp, fillKey, keepLabel, labelColorMode, hasAlpha, tintColor));
                }
            } catch (Throwable t) {
                Log.w(TAG, "Failed to parse custom icon rules", t);
            }
        } else {
            // Backward compatibility: auto-pick up legacy lang_key.png if rules.json does not exist yet.
            File langIconFile = new File(iconsDir, LANG_KEY_ICON_FILE);
            if (langIconFile.isFile() && langIconFile.length() > 0 && langIconFile.length() <= MAX_ASSET_BYTES) {
                Bitmap bmp = BitmapFactory.decodeFile(langIconFile.getAbsolutePath());
                if (bmp != null) {
                    boolean hasAlpha = hasBitmapTransparency(bmp);
                    list.add(buildRule("lang", "En / Ru", LANG_KEY_ICON_FILE, null, bmp, !hasAlpha, false, LABEL_COLOR_AUTO, hasAlpha));
                }
            }
        }
        cachedIconRules = list.toArray(new KeyIconRule[0]);
        cachedLangKeyIcon = findFirstLangBitmap(cachedIconRules);
    }

    private static String[] readJsonStringArray(JSONArray arr) {
        if (arr == null || arr.length() == 0) return null;
        List<String> out = new ArrayList<>(arr.length());
        for (int i = 0; i < arr.length(); i++) {
            String s = arr.optString(i, "");
            if (!s.isEmpty()) out.add(s);
        }
        return out.isEmpty() ? null : out.toArray(new String[0]);
    }

    /** Samples the bitmap grid and corners to detect meaningful alpha transparency (vs opaque photos). */
    static boolean hasBitmapTransparency(Bitmap bmp) {
        if (bmp == null || bmp.isRecycled()) return false;
        if (bmp.getConfig() == Bitmap.Config.RGB_565) return false;
        int w = bmp.getWidth();
        int h = bmp.getHeight();
        if (w <= 0 || h <= 0) return false;
        // Fast corner check first (transparent PNG icons almost always have transparent corners).
        int[] cx = {0, w - 1, 0, w - 1};
        int[] cy = {0, 0, h - 1, h - 1};
        for (int i = 0; i < 4; i++) {
            if (((bmp.getPixel(cx[i], cy[i]) >>> 24) & 0xFF) < 240) return true;
        }
        int stepX = Math.max(1, w / 12);
        int stepY = Math.max(1, h / 12);
        for (int y = 0; y < h; y += stepY) {
            for (int x = 0; x < w; x += stepX) {
                if (((bmp.getPixel(x, y) >>> 24) & 0xFF) < 240) return true;
            }
        }
        return false;
    }

    /**
     * Estimates perceived brightness (0..255) over the central 70% of the bitmap where the key
     * label sits, returning {@code true} for dark images that need light (white) text on top.
     */
    static boolean isDarkBitmap(Bitmap bmp) {
        if (bmp == null || bmp.isRecycled()) return true;
        int w = bmp.getWidth();
        int h = bmp.getHeight();
        if (w <= 0 || h <= 0) return true;
        int x0 = w > 4 ? (w * 15) / 100 : 0;
        int x1 = w > 4 ? Math.max(x0 + 1, (w * 85) / 100) : w;
        int y0 = h > 4 ? (h * 15) / 100 : 0;
        int y1 = h > 4 ? Math.max(y0 + 1, (h * 85) / 100) : h;
        int stepX = Math.max(1, (x1 - x0) / 10);
        int stepY = Math.max(1, (y1 - y0) / 10);
        double weightedLum = 0.0;
        double totalWeight = 0.0;
        for (int y = y0; y < y1; y += stepY) {
            for (int x = x0; x < x1; x += stepX) {
                int px = bmp.getPixel(x, y);
                int a = (px >>> 24) & 0xFF;
                if (a < 16) continue;
                int r = (px >> 16) & 0xFF;
                int g = (px >> 8) & 0xFF;
                int b = px & 0xFF;
                double lum = 0.299 * r + 0.587 * g + 0.114 * b;
                weightedLum += lum * a;
                totalWeight += a;
            }
        }
        if (totalWeight <= 0.0) return true;
        return (weightedLum / totalWeight) < 145.0;
    }

    private static KeyIconRule buildRule(String id, String label, String fileName, Bitmap bmp,
                                         boolean fillKey, boolean keepLabel, int labelColorMode, boolean hasAlpha) {
        return buildRule(id, label, fileName, null, bmp, fillKey, keepLabel, labelColorMode, hasAlpha, null);
    }

    private static KeyIconRule buildRule(String id, String label, String fileName, String[] explicitKeys, Bitmap bmp,
                                         boolean fillKey, boolean keepLabel, int labelColorMode, boolean hasAlpha) {
        return buildRule(id, label, fileName, explicitKeys, bmp, fillKey, keepLabel, labelColorMode, hasAlpha, null);
    }

    private static KeyIconRule buildRule(String id, String label, String fileName, String[] explicitKeys, Bitmap bmp,
                                         boolean fillKey, boolean keepLabel, int labelColorMode, boolean hasAlpha,
                                         Integer tintColor) {
        List<String> keys = new ArrayList<>();
        boolean langFamily = false;
        if (explicitKeys != null && explicitKeys.length > 0) {
            for (String p : explicitKeys) {
                String c = compactLabel(p);
                if (c.isEmpty()) continue;
                if (isLangFamilyKey(c)) langFamily = true;
                if (!keys.contains(c)) keys.add(c);
            }
        } else {
            String trimmed = label != null ? label.trim() : "";
            if (",".equals(trimmed)) {
                keys.add(",");
            } else {
                String[] parts = trimmed.split(",");
                for (String p : parts) {
                    String c = compactLabel(p);
                    if (c.isEmpty()) continue;
                    if (isLangFamilyKey(c)) langFamily = true;
                    if (!keys.contains(c)) keys.add(c);
                }
            }
        }
        boolean dark = isDarkBitmap(bmp);
        return new KeyIconRule(id, label, fileName, keys.toArray(new String[0]), langFamily, bmp,
                fillKey, fillKey && keepLabel, labelColorMode, hasAlpha, dark, tintColor);
    }

    private static Bitmap findFirstLangBitmap(KeyIconRule[] rules) {
        for (KeyIconRule r : rules) {
            if (r.matchLangFamily && r.bitmap != null) return r.bitmap;
        }
        return null;
    }

    private static boolean persistIconRulesLocked(File iconsDir, List<KeyIconRule> rules) {
        try {
            if (!iconsDir.exists()) iconsDir.mkdirs();
            JSONArray arr = new JSONArray();
            for (KeyIconRule r : rules) {
                JSONObject o = new JSONObject();
                o.put("id", r.id);
                o.put("label", r.label);
                o.put("file", r.fileName);
                o.put("fillKey", r.fillKey);
                o.put("keepLabel", r.keepLabel);
                o.put("labelColor", labelColorModeToString(r.labelColorMode));
                if (r.tintColor != null) {
                    o.put("tintColor", r.tintColor.intValue());
                }
                if (r.matchKeys.length > 1 || (r.matchKeys.length == 1 && ",".equals(r.matchKeys[0]))) {
                    JSONArray ka = new JSONArray();
                    for (String k : r.matchKeys) ka.put(k);
                    o.put("keys", ka);
                }
                arr.put(o);
            }
            return writeTextFileAtomic(new File(iconsDir, ICON_RULES_FILE), arr.toString(2));
        } catch (Throwable t) {
            Log.e(TAG, "Failed to persist icon rules", t);
            return false;
        }
    }

    public static synchronized List<KeyIconRule> listKeyIconRules(Context context) {
        ensureInitialized(context);
        if (cachedIconRules.length == 0) return Collections.emptyList();
        return new ArrayList<>(Arrays.asList(cachedIconRules));
    }

    public static synchronized boolean setKeyIconScalePercent(Context context, int percent) {
        ensureInitialized(context);
        if (studioDir == null) return false;
        int clamped = Math.max(40, Math.min(100, percent));
        File iconsDir = new File(studioDir, CUSTOM_ICONS_DIR);
        if (!iconsDir.exists()) iconsDir.mkdirs();
        boolean ok = writeTextFileAtomic(new File(iconsDir, ICON_SCALE_FILE), String.valueOf(clamped));
        if (ok) {
            cachedIconScalePercent = clamped;
            cachedIconScale = clamped / 100f;
            langKeyIconVersion++;
            invalidateLiveKeyboardView();
        }
        return ok;
    }

    public static synchronized boolean setKeyIconFillKey(Context context, String ruleId, boolean fillKey) {
        return setKeyIconMode(context, ruleId, fillKey ? ICON_MODE_FILL : ICON_MODE_ICON);
    }

    public static synchronized boolean setKeyIconMode(Context context, String ruleId, int displayMode) {
        ensureInitialized(context);
        if (studioDir == null || ruleId == null || ruleId.isEmpty()) return false;
        File iconsDir = new File(studioDir, CUSTOM_ICONS_DIR);
        List<KeyIconRule> current = new ArrayList<>(Arrays.asList(cachedIconRules));
        int idx = -1;
        for (int i = 0; i < current.size(); i++) {
            if (ruleId.equals(current.get(i).id)) {
                idx = i;
                break;
            }
        }
        if (idx < 0) return false;
        KeyIconRule old = current.get(idx);
        boolean fillKey = displayMode == ICON_MODE_FILL || displayMode == ICON_MODE_BG_TEXT;
        boolean keepLabel = displayMode == ICON_MODE_BG_TEXT;
        if (old.fillKey == fillKey && old.keepLabel == keepLabel) return true;
        current.set(idx, buildRule(old.id, old.label, old.fileName, old.matchKeys, old.bitmap,
                fillKey, keepLabel, old.labelColorMode, old.hasAlpha, old.tintColor));
        if (!persistIconRulesLocked(iconsDir, current)) return false;
        cachedIconRules = current.toArray(new KeyIconRule[0]);
        cachedLangKeyIcon = findFirstLangBitmap(cachedIconRules);
        langKeyIconVersion++;
        invalidateLiveKeyboardView();
        return true;
    }

    public static synchronized boolean setKeyIconLabelColorMode(Context context, String ruleId, int labelColorMode) {
        ensureInitialized(context);
        if (studioDir == null || ruleId == null || ruleId.isEmpty()) return false;
        File iconsDir = new File(studioDir, CUSTOM_ICONS_DIR);
        List<KeyIconRule> current = new ArrayList<>(Arrays.asList(cachedIconRules));
        int idx = -1;
        for (int i = 0; i < current.size(); i++) {
            if (ruleId.equals(current.get(i).id)) {
                idx = i;
                break;
            }
        }
        if (idx < 0) return false;
        KeyIconRule old = current.get(idx);
        int clamped = (labelColorMode >= LABEL_COLOR_AUTO && labelColorMode <= LABEL_COLOR_BLACK)
                ? labelColorMode : LABEL_COLOR_AUTO;
        if (old.labelColorMode == clamped) return true;
        current.set(idx, buildRule(old.id, old.label, old.fileName, old.matchKeys, old.bitmap,
                old.fillKey, old.keepLabel, clamped, old.hasAlpha, old.tintColor));
        if (!persistIconRulesLocked(iconsDir, current)) return false;
        cachedIconRules = current.toArray(new KeyIconRule[0]);
        cachedLangKeyIcon = findFirstLangBitmap(cachedIconRules);
        langKeyIconVersion++;
        invalidateLiveKeyboardView();
        return true;
    }

    /** Sets or clears ({@code null}) an explicit ARGB tint color for a custom key icon rule. */
    public static synchronized boolean setKeyIconTintColor(Context context, String ruleId, Integer tintColor) {
        ensureInitialized(context);
        if (studioDir == null || ruleId == null || ruleId.isEmpty()) return false;
        File iconsDir = new File(studioDir, CUSTOM_ICONS_DIR);
        List<KeyIconRule> current = new ArrayList<>(Arrays.asList(cachedIconRules));
        int idx = -1;
        for (int i = 0; i < current.size(); i++) {
            if (ruleId.equals(current.get(i).id)) {
                idx = i;
                break;
            }
        }
        if (idx < 0) return false;
        KeyIconRule old = current.get(idx);
        if (tintColor == null ? old.tintColor == null : tintColor.equals(old.tintColor)) return true;
        current.set(idx, buildRule(old.id, old.label, old.fileName, old.matchKeys, old.bitmap,
                old.fillKey, old.keepLabel, old.labelColorMode, old.hasAlpha, tintColor));
        if (!persistIconRulesLocked(iconsDir, current)) return false;
        cachedIconRules = current.toArray(new KeyIconRule[0]);
        cachedLangKeyIcon = findFirstLangBitmap(cachedIconRules);
        langKeyIconVersion++;
        invalidateLiveKeyboardView();
        return true;
    }

    public static synchronized boolean addKeyIconRule(Context context, String label, byte[] imageBytes) {
        return addKeyIconRule(context, label, imageBytes, null);
    }

    public static synchronized boolean addKeyIconRule(Context context, String label, byte[] imageBytes, Boolean forceBackgroundUnderText) {
        ensureInitialized(context);
        if (studioDir == null || imageBytes == null || imageBytes.length == 0 || imageBytes.length > MAX_ASSET_BYTES) {
            return false;
        }
        String cleanLabel = label != null ? label.trim() : "";
        if (cleanLabel.isEmpty()) cleanLabel = "En / Ru";
        try {
            Bitmap finalBmp = decodeAndResizeIcon(imageBytes);
            if (finalBmp == null) return false;
            boolean hasAlpha = hasBitmapTransparency(finalBmp);
            boolean fillKey = forceBackgroundUnderText != null ? forceBackgroundUnderText : !hasAlpha;
            boolean keepLabel = fillKey && !"SwiftKey".equalsIgnoreCase(cleanLabel);
            return saveKeyIconRuleLocked(cleanLabel, null, finalBmp, fillKey, keepLabel, LABEL_COLOR_AUTO, hasAlpha);
        } catch (Throwable t) {
            Log.e(TAG, "Failed to decode key icon", t);
            return false;
        }
    }

    public static synchronized boolean addKeyIconRuleForTargets(Context context, java.util.Collection<String> targets, byte[] imageBytes) {
        return addKeyIconRuleForTargets(context, targets, imageBytes, null);
    }

    public static synchronized boolean addKeyIconRuleForTargets(Context context, java.util.Collection<String> targets, byte[] imageBytes, Boolean forceBackgroundUnderText) {
        ensureInitialized(context);
        if (studioDir == null || targets == null || targets.isEmpty()
                || imageBytes == null || imageBytes.length == 0 || imageBytes.length > MAX_ASSET_BYTES) {
            return false;
        }
        List<String> display = new ArrayList<>();
        List<String> normalized = normalizeTargetsForIconRule(targets, display);
        if (normalized.isEmpty()) return false;
        try {
            Bitmap finalBmp = decodeAndResizeIcon(imageBytes);
            if (finalBmp == null) return false;
            boolean hasAlpha = hasBitmapTransparency(finalBmp);
            boolean fillKey = forceBackgroundUnderText != null ? forceBackgroundUnderText : !hasAlpha;
            boolean onlySpace = normalized.size() == 1 && "SWIFTKEY".equals(normalized.get(0));
            boolean keepLabel = fillKey && !onlySpace;
            String label = String.join(", ", display);
            return saveKeyIconRuleLocked(label, normalized.toArray(new String[0]),
                    finalBmp, fillKey, keepLabel, LABEL_COLOR_AUTO, hasAlpha);
        } catch (Throwable t) {
            Log.e(TAG, "Failed to decode batch key icon", t);
            return false;
        }
    }

    public static synchronized boolean reuseKeyIconRuleForTargets(Context context, java.util.Collection<String> targets, String sourceId) {
        return reuseKeyIconRuleForTargets(context, targets, sourceId, null);
    }

    public static synchronized boolean reuseKeyIconRuleForTargets(Context context, java.util.Collection<String> targets, String sourceId, Boolean forceBackgroundUnderText) {
        ensureInitialized(context);
        if (studioDir == null || targets == null || targets.isEmpty() || sourceId == null || sourceId.isEmpty()) {
            return false;
        }
        KeyIconRule source = null;
        for (KeyIconRule r : cachedIconRules) {
            if (sourceId.equals(r.id)) { source = r; break; }
        }
        if (source == null) {
            for (KeyIconRule r : unassignedIconFiles()) {
                if (sourceId.equals(r.id)) { source = r; break; }
            }
        }
        if (source == null || source.bitmap == null) return false;
        List<String> display = new ArrayList<>();
        List<String> normalized = normalizeTargetsForIconRule(targets, display);
        if (normalized.isEmpty()) return false;
        boolean onlySpace = normalized.size() == 1 && "SWIFTKEY".equals(normalized.get(0));
        boolean fillKey = forceBackgroundUnderText != null ? forceBackgroundUnderText : source.fillKey;
        boolean keepLabel = fillKey && (forceBackgroundUnderText != null
                ? !onlySpace
                : (source.keepLabel || (!onlySpace && !source.hasAlpha)));
        String label = String.join(", ", display);
        return saveKeyIconRuleLocked(label, normalized.toArray(new String[0]),
                source.bitmap, fillKey, keepLabel, source.labelColorMode, source.hasAlpha);
    }

    public static synchronized boolean hasAnyKeyIconRule(java.util.Collection<String> targets) {
        if (targets == null || targets.isEmpty() || cachedIconRules.length == 0) return false;
        for (String t : targets) {
            if (findSavedKeyIconRule(t) != null) return true;
        }
        return false;
    }

    public static synchronized boolean removeKeyIconRulesForTargets(Context context, java.util.Collection<String> targets) {
        ensureInitialized(context);
        if (studioDir == null || targets == null || targets.isEmpty()) return false;
        List<String> normalized = normalizeTargetsForIconRule(targets, null);
        if (normalized.isEmpty()) return false;
        File iconsDir = new File(studioDir, CUSTOM_ICONS_DIR);
        List<KeyIconRule> current = new ArrayList<>(Arrays.asList(cachedIconRules));
        List<String> droppedFiles = new ArrayList<>();
        boolean changed = stripKeysFromRules(current, new java.util.HashSet<>(normalized), droppedFiles);
        if (!changed) return false;
        if (!persistIconRulesLocked(iconsDir, current)) return false;
        for (String f : droppedFiles) deleteUnusedIcon(iconsDir, f, current);
        cachedIconRules = current.toArray(new KeyIconRule[0]);
        cachedLangKeyIcon = findFirstLangBitmap(cachedIconRules);
        langKeyIconVersion++;
        invalidateLiveKeyboardView();
        return true;
    }

    private static List<String> normalizeTargetsForIconRule(java.util.Collection<String> targets, List<String> displayOut) {
        List<String> out = new ArrayList<>();
        for (String raw : targets) {
            if (raw == null) continue;
            String trimmed = raw.trim();
            if (trimmed.isEmpty()) continue;
            String disp = trimmed.startsWith("sym:") && trimmed.length() > 4 ? trimmed.substring(4) : trimmed;
            String c = compactLabel(trimmed);
            if (c.isEmpty() || out.contains(c)) continue;
            out.add(c);
            if (displayOut != null) displayOut.add(disp);
        }
        return out;
    }

    private static boolean stripKeysFromRules(List<KeyIconRule> rules, java.util.Set<String> stripSet, List<String> droppedFiles) {
        boolean changed = false;
        boolean stripLang = false;
        for (String k : stripSet) {
            if (isLangFamilyKey(k)) { stripLang = true; break; }
        }
        for (int i = rules.size() - 1; i >= 0; i--) {
            KeyIconRule existing = rules.get(i);
            List<String> kept = new ArrayList<>(existing.matchKeys.length);
            boolean hit = false;
            for (String k : existing.matchKeys) {
                if (stripSet.contains(k) || (stripLang && isLangFamilyKey(k))) {
                    hit = true;
                } else {
                    kept.add(k);
                }
            }
            if (!hit) continue;
            changed = true;
            if (kept.isEmpty()) {
                rules.remove(i);
                droppedFiles.add(existing.fileName);
            } else {
                String rebuiltLabel = String.join(", ", kept);
                rules.set(i, buildRule(existing.id, rebuiltLabel, existing.fileName,
                        kept.toArray(new String[0]), existing.bitmap,
                        existing.fillKey, existing.keepLabel, existing.labelColorMode, existing.hasAlpha, existing.tintColor));
            }
        }
        return changed;
    }

    public static synchronized boolean reuseKeyIconRule(Context context, String label, String sourceId) {
        return reuseKeyIconRule(context, label, sourceId, null);
    }

    public static synchronized boolean reuseKeyIconRule(Context context, String label, String sourceId, Boolean forceBackgroundUnderText) {
        ensureInitialized(context);
        if (studioDir == null || label == null || label.trim().isEmpty()) return false;
        String clean = label.trim();
        for (KeyIconRule source : cachedIconRules) {
            if (source.id.equals(sourceId)) {
                if (forceBackgroundUnderText == null && compactLabel(source.label).equals(compactLabel(clean))) return true;
                boolean fillKey = forceBackgroundUnderText != null ? forceBackgroundUnderText : source.fillKey;
                boolean keepLabel = fillKey && (forceBackgroundUnderText != null
                        ? !"SwiftKey".equalsIgnoreCase(clean)
                        : (source.keepLabel || (!"SwiftKey".equalsIgnoreCase(clean) && !source.hasAlpha)));
                return saveKeyIconRuleLocked(clean, null, source.bitmap, fillKey, keepLabel, source.labelColorMode, source.hasAlpha);
            }
        }
        for (KeyIconRule source : unassignedIconFiles()) {
            if (source.id.equals(sourceId)) {
                boolean fillKey = forceBackgroundUnderText != null ? forceBackgroundUnderText : source.fillKey;
                boolean keepLabel = fillKey && !"SwiftKey".equalsIgnoreCase(clean);
                return saveKeyIconRuleLocked(clean, null, source.bitmap, fillKey, keepLabel, source.labelColorMode, source.hasAlpha);
            }
        }
        return false;
    }

    static synchronized List<KeyIconRule> listPickerIcons(Context context) {
        ensureInitialized(context);
        List<KeyIconRule> result = new ArrayList<>(Arrays.asList(cachedIconRules));
        result.addAll(unassignedIconFiles());
        return result;
    }

    private static List<KeyIconRule> unassignedIconFiles() {
        List<KeyIconRule> result = new ArrayList<>();
        if (studioDir == null) return result;
        File[] files = new File(studioDir, CUSTOM_ICONS_DIR).listFiles();
        if (files == null) return result;
        for (File file : files) {
            String name = file.getName();
            if (!name.toLowerCase(Locale.ROOT).endsWith(".png") || !file.isFile() || file.length() > MAX_ASSET_BYTES) continue;
            if (Arrays.stream(cachedIconRules).anyMatch(rule -> rule.fileName.equals(name))) continue;
            Bitmap bitmap = BitmapFactory.decodeFile(file.getAbsolutePath());
            if (bitmap != null) {
                boolean hasAlpha = hasBitmapTransparency(bitmap);
                result.add(buildRule("file:" + name, name, name, null, bitmap, !hasAlpha, !hasAlpha, LABEL_COLOR_AUTO, hasAlpha));
            }
        }
        return result;
    }

    private static boolean saveKeyIconRuleLocked(String cleanLabel, String[] explicitKeys, Bitmap finalBmp,
                                                 boolean fillKey, boolean keepLabel,
                                                 int labelColorMode, boolean hasAlpha) {
        try {
            File iconsDir = new File(studioDir, CUSTOM_ICONS_DIR);
            if (!iconsDir.exists()) iconsDir.mkdirs();

            List<KeyIconRule> current = new ArrayList<>(Arrays.asList(cachedIconRules));
            String fileName = "icon_" + UUID.randomUUID() + ".png";
            File target = new File(iconsDir, fileName);
            File tmp = new File(iconsDir, fileName + ".tmp");
            try (FileOutputStream out = new FileOutputStream(tmp)) {
                if (!finalBmp.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                    tmp.delete();
                    return false;
                }
                out.flush();
            }
            if (!tmp.renameTo(target)) {
                tmp.delete();
                return false;
            }

            KeyIconRule probeRule = buildRule("tmp", cleanLabel, fileName, explicitKeys, finalBmp,
                    fillKey, keepLabel, labelColorMode, hasAlpha);
            String ruleId = (probeRule.matchKeys.length == 1 && probeRule.matchLangFamily)
                    ? "lang" : UUID.randomUUID().toString().substring(0, 8);
            KeyIconRule newRule = buildRule(ruleId, cleanLabel, fileName, probeRule.matchKeys, finalBmp,
                    fillKey, keepLabel, labelColorMode, hasAlpha);

            List<String> droppedFiles = new ArrayList<>();
            stripKeysFromRules(current, new java.util.HashSet<>(Arrays.asList(newRule.matchKeys)), droppedFiles);
            current.add(newRule);

            if (!persistIconRulesLocked(iconsDir, current)) {
                target.delete();
                return false;
            }
            for (String oldFile : droppedFiles) deleteUnusedIcon(iconsDir, oldFile, current);
            cachedIconRules = current.toArray(new KeyIconRule[0]);
            cachedLangKeyIcon = findFirstLangBitmap(cachedIconRules);
            langKeyIconVersion++;
            invalidateLiveKeyboardView();
            Log.i(TAG, "Saved key icon rule: '" + cleanLabel + "' (" + newRule.matchKeys.length + " keys, "
                    + finalBmp.getWidth() + "x" + finalBmp.getHeight()
                    + ", fillKey=" + fillKey + ", keepLabel=" + keepLabel + ", dark=" + newRule.darkImage
                    + ", hasAlpha=" + hasAlpha + ")");
            return true;
        } catch (Throwable t) {
            Log.e(TAG, "Failed to save key icon rule", t);
            return false;
        }
    }

    public static synchronized boolean removeKeyIconRule(Context context, String id) {
        ensureInitialized(context);
        if (studioDir == null || id == null || id.isEmpty()) return false;
        File iconsDir = new File(studioDir, CUSTOM_ICONS_DIR);
        List<KeyIconRule> current = new ArrayList<>(Arrays.asList(cachedIconRules));
        KeyIconRule removed = null;
        for (int i = 0; i < current.size(); i++) {
            if (id.equals(current.get(i).id)) {
                removed = current.remove(i);
                break;
            }
        }
        if (removed == null) return false;
        if (!persistIconRulesLocked(iconsDir, current)) return false;
        deleteUnusedIcon(iconsDir, removed.fileName, current);
        cachedIconRules = current.toArray(new KeyIconRule[0]);
        cachedLangKeyIcon = findFirstLangBitmap(cachedIconRules);
        langKeyIconVersion++;
        invalidateLiveKeyboardView();
        return true;
    }

    private static Bitmap decodeAndResizeIcon(byte[] imageBytes) {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length, bounds);
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null;

        int sample = 1;
        while (bounds.outWidth / sample > MAX_ICON_DIM * 2 || bounds.outHeight / sample > MAX_ICON_DIM * 2) {
            sample *= 2;
        }
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inSampleSize = sample;
        Bitmap decoded = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length, opts);
        if (decoded == null) return null;

        int maxDim = Math.max(decoded.getWidth(), decoded.getHeight());
        if (maxDim > MAX_ICON_DIM) {
            float scale = (float) MAX_ICON_DIM / maxDim;
            int w = Math.max(1, Math.round(decoded.getWidth() * scale));
            int h = Math.max(1, Math.round(decoded.getHeight() * scale));
            Bitmap scaled = Bitmap.createScaledBitmap(decoded, w, h, true);
            if (scaled != decoded) decoded.recycle();
            return scaled;
        }
        return decoded;
    }

    public static synchronized boolean hasCustomLangKeyIcon(Context context) {
        ensureInitialized(context);
        return cachedLangKeyIcon != null;
    }

    public static synchronized boolean saveCustomLangKeyIcon(Context context, byte[] imageBytes) {
        return addKeyIconRule(context, "En / Ru", imageBytes);
    }

    public static synchronized boolean clearCustomLangKeyIcon(Context context) {
        ensureInitialized(context);
        if (studioDir == null) return false;
        boolean ok = removeKeyIconRule(context, "lang");
        File legacy = new File(new File(studioDir, CUSTOM_ICONS_DIR), LANG_KEY_ICON_FILE);
        if (legacy.exists()) legacy.delete();
        return ok;
    }

    public static synchronized boolean setTintLangKeyIcon(Context context, boolean tint) {
        ensureInitialized(context);
        if (studioDir == null) return false;
        File iconsDir = new File(studioDir, CUSTOM_ICONS_DIR);
        if (!iconsDir.exists()) iconsDir.mkdirs();
        boolean ok = writeTextFileAtomic(new File(iconsDir, LANG_KEY_TINT_FILE), tint ? "1" : "0");
        if (ok) {
            cachedLangKeyTint = tint;
            langKeyIconVersion++;
            invalidateLiveKeyboardView();
        }
        return ok;
    }

    private static void updateFastCaches(ThemeStudioEngine.ThemeConfig cfg) {
        if (cfg != null && cfg.enabled) {
            cachedFontScale = Math.max(0.7f, Math.min(1.8f, cfg.fontScalePercent / 100f));
            cachedMainOffsetX = Math.max(-0.3f, Math.min(0.3f, cfg.mainOffsetX / 100f));
            cachedMainOffsetY = Math.max(-0.3f, Math.min(0.3f, cfg.mainOffsetY / 100f));
            cachedKeyGapH = Math.max(-4f, Math.min(12f, cfg.keyGapH));
            cachedKeyGapV = Math.max(-4f, Math.min(12f, cfg.keyGapV));
            cachedSecondaryFontScale = Math.max(0.5f, Math.min(2.0f, cfg.secondaryFontScalePercent / 100f));
            cachedSecondaryOffsetX = Math.max(-0.3f, Math.min(0.5f, cfg.secondaryOffsetX / 100f));
            cachedSecondaryOffsetY = Math.max(-0.3f, Math.min(0.5f, cfg.secondaryOffsetY / 100f));
            cachedSecondaryOpacity = Math.max(0f, Math.min(1f, cfg.secondaryOpacityPercent / 100f));
            cachedHideSecondary = false;
            cachedSeamlessOn = cfg.seamless == ThemeStudioEngine.ON;
            if (cachedSeamlessOn && cfg.seamlessBorderColor != null) {
                int base = cfg.seamlessBorderColor;
                int origA = (base >>> 24) & 0xFF;
                int effA = Math.max(0, Math.min(255, Math.round(origA * (cfg.seamlessBorderOpacityPercent / 100f))));
                cachedSeamlessBorderColor = (effA << 24) | (base & 0x00FFFFFF);
            } else {
                cachedSeamlessBorderColor = null;
            }
            cachedSeamlessBorderWidthDp = Math.max(0.5f, Math.min(3.0f, cfg.seamlessBorderWidthDp));
            cachedKeyTint = !cfg.forceFlatColors ? cfg.keyBgColor : null;
            cachedFuncKeyTint = !cfg.forceFlatColors ? cfg.funcKeyBgColor : null;
        } else {
            cachedFontScale = 1.0f;
            cachedMainOffsetX = 0.0f;
            cachedMainOffsetY = 0.0f;
            cachedKeyGapH = 0.0f;
            cachedKeyGapV = 0.0f;
            cachedSecondaryFontScale = 1.0f;
            cachedSecondaryOffsetX = 0.0f;
            cachedSecondaryOffsetY = 0.0f;
            cachedSecondaryOpacity = 1.0f;
            cachedHideSecondary = false;
            cachedSeamlessOn = false;
            cachedSeamlessBorderColor = null;
            cachedSeamlessBorderWidthDp = 1.0f;
            cachedKeyTint = null;
            cachedFuncKeyTint = null;
        }
    }

    public static synchronized ThemeStudioEngine.ThemeConfig loadConfig(Context context) {
        ensureInitialized(context);
        return selectedConfig.copy();
    }

    public static synchronized boolean saveConfig(Context context, ThemeStudioEngine.ThemeConfig cfg) {
        ensureInitialized(context);
        if (studioDir == null || cfg == null) return false;
        File target = activeFolder == null
                ? configFileForTheme(cachedSelectedThemeId)
                : new File(activeFolder, "gallery-config.json");
        boolean ok;
        if (activeFolder == null && !GLOBAL_THEME_ID.equals(cachedSelectedThemeId) && !cfg.enabled && !cfg.hasAnyEffect()) {
            ok = !target.exists() || target.delete();
            File parent = target.getParentFile();
            if (parent != null && parent.isDirectory()) {
                String[] children = parent.list();
                if (children != null && children.length == 0) parent.delete();
            }
        } else {
            String json = ThemeStudioEngine.configToJson(cfg);
            File parent = target.getParentFile();
            if (parent != null && !parent.exists()) parent.mkdirs();
            ok = writeTextFileAtomic(target, json);
        }
        if (ok) {
            selectedConfig = cfg.copy();
            livePreviewOverride = null;
            updateEffectiveCacheLocked();
            refreshActiveTheme();
            invalidateLiveKeyboardView();
            Log.i(TAG, "Saved theme config (" + cachedSelectedThemeId + "): enabled=" + cfg.enabled
                    + " fontScale=" + cfg.fontScalePercent + "% padOverride=" + cfg.paddingOverride);
        }
        return ok;
    }

    /**
     * Applies a one-tap Quick Start preset from Mod Settings: optionally switches active theme,
     * enables Studio overrides, sets bound layout preset and auto-contrast, and refreshes immediately.
     */
    public static synchronized boolean applyQuickStartPreset(
            Context context,
            String themeId,
            String boundLayoutPreset,
            boolean autoContrast
    ) {
        return applyQuickStartPreset(context, themeId, boundLayoutPreset, autoContrast, 0);
    }

    public static synchronized boolean applyQuickStartPreset(
            Context context,
            String themeId,
            String boundLayoutPreset,
            boolean autoContrast,
            int fontScalePercent
    ) {
        if (context == null) return false;
        ensureInitialized(context);
        if (themeId != null && !themeId.isEmpty()) {
            ThemeSlot target = null;
            for (ThemeSlot s : listThemes(context)) {
                if (themeId.equalsIgnoreCase(s.id) || themeId.equalsIgnoreCase(s.assetDir)) {
                    target = s;
                    break;
                }
            }
            if (target != null) {
                selectTheme(context, target.id);
                if (nativeThemes != null && !target.assetDir.isEmpty()) {
                    setPendingNativeThemeLocked(null);
                    clearCatalogSelectionFileLocked();
                    themeBeforePreview = null;
                    previewingSlotId = null;
                    previewingAssetDir = null;
                    livePreviewOverride = null;
                    lastLiveHadStyleOverrides = false;
                    nativeThemeId = target.assetDir;
                    updateEffectiveCacheLocked();
                    Log.i(TAG, "QuickStart selecting native theme immediately: " + target.assetDir);
                    nativeThemes.patch_selectTheme(target.assetDir);
                } else if (!target.assetDir.isEmpty()) {
                    Log.i(TAG, "QuickStart deferring native theme until manager init: " + target.assetDir);
                    setPendingNativeThemeLocked(target.assetDir);
                }
            }
        } else {
            // Effect-only presets (Clean, Liquid Glass, Full FX) keep the user's active theme,
            // custom style, and bound layout intact instead of wiping them.
            selectActiveThemeOnOpen(context);
        }
        ThemeStudioEngine.ThemeConfig cfg = loadConfig(context);
        cfg.enabled = true;
        cfg.autoContrastTopAndSpace = autoContrast;
        if (boundLayoutPreset != null) {
            cfg.boundLayoutPreset = boundLayoutPreset;
            if (!boundLayoutPreset.isEmpty()) {
                app.morphe.extension.swiftkey.CustomLayoutsRuntime.resetManualCards();
            }
        }
        if (fontScalePercent >= 70 && fontScalePercent <= 180) {
            cfg.fontScalePercent = fontScalePercent;
        }
        app.morphe.extension.swiftkey.CustomLayoutsRuntime.invalidateBoundLayoutCache();
        boolean saved = saveConfig(context, cfg);
        app.morphe.extension.swiftkey.CustomLayoutsRuntime.invalidateBoundLayoutCache();
        return saved;
    }

    /** Resets only the currently selected profile (global or specific theme) to stock defaults and refreshes immediately. */
    public static synchronized boolean resetSelectedTheme(Context context) {
        ensureInitialized(context);
        if (studioDir == null) return false;
        File target = activeFolder == null
                ? configFileForTheme(cachedSelectedThemeId)
                : new File(activeFolder, "gallery-config.json");
        boolean ok = !target.exists() || target.delete();
        if (activeFolder == null && !GLOBAL_THEME_ID.equals(cachedSelectedThemeId)) {
            File parent = target.getParentFile();
            if (parent != null && parent.isDirectory()) {
                String[] children = parent.list();
                if (children != null && children.length == 0) parent.delete();
            }
        }
        selectedConfig = new ThemeStudioEngine.ThemeConfig();
        updateEffectiveCacheLocked();
        app.morphe.extension.swiftkey.CustomLayoutsRuntime.invalidateBoundLayoutCache();
        refreshActiveTheme();
        invalidateLiveKeyboardView();
        Log.i(TAG, "Reset selected theme profile (" + cachedSelectedThemeId + ") to default");
        return ok;
    }

    /**
     * Imports a theme (style.json + optional assets) into {@link ThemeGallery} as a dedicated
     * gallery slot and activates it, without overwriting legacy root {@code custom_style.json}.
     *
     * @return the unique gallery display name on success, or {@code null} on failure.
     */
    public static synchronized String importGalleryTheme(
            Context context,
            String label,
            String styleJson,
            Map<String, byte[]> assets
    ) {
        ensureInitialized(context);
        if (studioDir == null || !ThemeStudioEngine.isValidStyleJson(styleJson)) return null;
        try {
            ThemeGallery gallery = new ThemeGallery(studioDir);
            String baseLabel = (label != null && !label.trim().isEmpty())
                    ? label.trim()
                    : ThemeStudioEngine.extractThemeName(styleJson, "Custom");
            String uniqueLabel = gallery.unique(baseLabel);
            gallery.add(uniqueLabel, styleJson, assets != null ? assets : Collections.emptyMap(), null, null);
            reloadFromDisk(context);
            refreshActiveTheme();
            return uniqueLabel;
        } catch (Throwable t) {
            Log.e(TAG, "Failed to import theme into gallery", t);
            return null;
        }
    }

    /**
     * Resets all Theme Studio override configs (global, per-theme, and gallery-config.json)
     * without deleting imported gallery themes or their assets.
     */
    public static synchronized boolean resetAllOverrides(Context context) {
        ensureInitialized(context);
        if (studioDir == null) return false;
        File globalFile = new File(studioDir, CONFIG_FILE);
        if (globalFile.exists()) globalFile.delete();
        File byThemeDir = new File(studioDir, BY_THEME_DIR);
        if (byThemeDir.exists()) deleteRecursive(byThemeDir);
        try {
            ThemeGallery gallery = new ThemeGallery(studioDir);
            for (String id : gallery.ids()) {
                File dir = gallery.dir(id);
                if (dir != null) {
                    File gcfg = new File(dir, "gallery-config.json");
                    if (gcfg.exists()) gcfg.delete();
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "Failed to reset gallery override configs", t);
        }
        livePreviewOverride = null;
        lastLiveHadStyleOverrides = false;
        selectedConfig = new ThemeStudioEngine.ThemeConfig();
        updateEffectiveCacheLocked();
        refreshActiveTheme();
        return true;
    }

    private static void setPendingNativeThemeLocked(String assetDir) {
        pendingNativeThemeId = (assetDir != null && !assetDir.trim().isEmpty()) ? assetDir.trim() : null;
        if (studioDir == null) return;
        File f = new File(studioDir, PENDING_NATIVE_THEME_FILE);
        if (pendingNativeThemeId == null) {
            if (f.exists()) f.delete();
        } else {
            writeTextFileAtomic(f, pendingNativeThemeId);
        }
    }

    /** Resets all Theme Studio overrides (global profile, all per-theme profiles, custom style/assets, and custom PNG icons) and refreshes immediately. */
    public static synchronized boolean resetAllThemes(Context context) {
        return resetAllThemes(context, false);
    }

    /**
     * Resets all Theme Studio overrides and optionally switches SwiftKey's active native theme
     * (e.g. Tufi) back to the stock default theme.
     */
    public static synchronized boolean resetAllThemes(Context context, boolean resetNativeTheme) {
        ensureInitialized(context);
        if (studioDir == null) return false;
        if (storageRoot != null && !storageRoot.equals(studioDir)) {
            File pointer = new File(storageRoot, ACTIVE_SNAPSHOT_FILE);
            if (pointer.exists()) pointer.delete();
            deleteRecursive(studioDir);
            studioDir = storageRoot;
        }
        File globalFile = new File(studioDir, CONFIG_FILE);
        if (globalFile.exists()) globalFile.delete();
        File selectedFile = new File(studioDir, SELECTED_THEME_FILE);
        if (selectedFile.exists()) selectedFile.delete();
        File byThemeDir = new File(studioDir, BY_THEME_DIR);
        if (byThemeDir.exists()) deleteRecursive(byThemeDir);
        File iconsDir = new File(studioDir, CUSTOM_ICONS_DIR);
        if (iconsDir.exists()) deleteRecursive(iconsDir);
        cachedSelectedThemeId = GLOBAL_THEME_ID;
        previewingSlotId = null;
        previewingAssetDir = null;
        themeBeforePreview = null;
        livePreviewOverride = null;
        lastLiveHadStyleOverrides = false;
        clearCatalogSelectionFileLocked();
        setPendingNativeThemeLocked(null);
        activeStyle = null;
        portableStyle = false;
        cachedIconRules = new KeyIconRule[0];
        cachedLangKeyIcon = null;
        cachedLangKeyTint = false;
        cachedIconScalePercent = DEFAULT_ICON_SCALE_PERCENT;
        cachedIconScale = DEFAULT_ICON_SCALE_PERCENT / 100f;
        langKeyIconVersion++;
        clearCustomStyle(context);
        selectedConfig = new ThemeStudioEngine.ThemeConfig();
        cachedConfig = new ThemeStudioEngine.ThemeConfig();
        themeSwitchSeq++;
        updateEffectiveCacheLocked();
        app.morphe.extension.swiftkey.CustomLayoutsRuntime.resetManualCards();
        app.morphe.extension.swiftkey.CustomLayoutsRuntime.invalidateBoundLayoutCache();
        if (resetNativeTheme) {
            String stockId = resolveDefaultStockThemeId(context);
            if (nativeThemes != null) {
                Log.i(TAG, "Resetting native SwiftKey theme to stock default: " + stockId);
                nativeThemes.patch_selectTheme(stockId);
            } else {
                Log.i(TAG, "Deferring native SwiftKey theme reset to stock default: " + stockId);
                setPendingNativeThemeLocked(stockId);
            }
        } else {
            refreshActiveTheme();
        }
        Log.i(TAG, "Reset all Theme Studio profiles, custom styles and icons to default (resetNativeTheme=" + resetNativeTheme + ")");
        return true;
    }

    private static String resolveDefaultStockThemeId(Context context) {
        List<ThemeSlot> slots = listThemes(context);
        for (ThemeSlot s : slots) {
            if (!s.isGlobal && DEFAULT_STOCK_THEME_ID.equalsIgnoreCase(s.assetDir)) {
                return s.assetDir;
            }
        }
        for (ThemeSlot s : slots) {
            if (!s.isGlobal && s.assetDir != null && !s.assetDir.isEmpty()
                    && !s.assetDir.toLowerCase(Locale.ROOT).contains("tufi")) {
                return s.assetDir;
            }
        }
        return DEFAULT_STOCK_THEME_ID;
    }



    public static synchronized boolean hasCustomStyle(Context context) {
        ensureInitialized(context);
        return cachedCustomStyle != null && !cachedCustomStyle.isEmpty();
    }

    public static synchronized String getCustomStyleName(Context context) {
        ensureInitialized(context);
        if (cachedCustomStyle == null) return "";
        return ThemeStudioEngine.extractThemeName(cachedCustomStyle, "Custom theme");
    }

    public static synchronized boolean saveCustomStyle(Context context, String rawStyleJson) {
        ensureInitialized(context);
        if (studioDir == null || !ThemeStudioEngine.isValidStyleJson(rawStyleJson)) {
            return false;
        }
        boolean ok = writeTextFileAtomic(new File(studioDir, CUSTOM_STYLE_FILE), rawStyleJson);
        if (ok) {
            clearPortableStyleMarker();
            cachedCustomStyle = rawStyleJson;
            lastThemeName = ThemeStudioEngine.extractThemeName(rawStyleJson, lastThemeName);
            Log.i(TAG, "Imported custom style.json (" + rawStyleJson.length() + " chars, name=" + lastThemeName + ")");
        }
        return ok;
    }

    /**
     * Hooked at the start of SwiftKey's theme asset loader ({@code AssetManager.open("themes/<id>/<relPath>")}).
     * If the user imported a {@code .zip} theme containing {@code <relPath>} (e.g. {@code default/xxhdpi/key.9.png}),
     * returns a stream to the extracted override file; otherwise returns {@code null} to fall back to stock.
     */
    public static synchronized BufferedInputStream openCustomThemeAsset(String relativePath) {
        if (relativePath == null || relativePath.isEmpty()) return null;
        try {
            ensureInitialized(null);
            String catalog = activeCatalogDir;
            if (catalog != null) {
                String catPath = normalizeRelativeAssetPath(relativePath);
                if (catPath == null || "style.json".equalsIgnoreCase(catPath)) return null;
                if (catPath.startsWith("themes/")) {
                    int second = catPath.indexOf('/', "themes/".length());
                    catPath = second > 0 && second + 1 < catPath.length() ? catPath.substring(second + 1) : null;
                }
                if (catPath == null || catPath.isEmpty() || catPath.contains("..")) return null;
                Context app = getCurrentApplication();
                if (app == null) return null;
                try {
                    return new BufferedInputStream(app.getAssets().open("themes/" + catalog + "/" + catPath));
                } catch (Throwable ignored) {
                    return null;
                }
            }
            if (!cachedConfig.enabled && activeFolder == null) return null;
            String normalized = normalizeRelativeAssetPath(relativePath);
            if (normalized == null) return null;
            if (normalized.startsWith("themes/")) {
                int second = normalized.indexOf('/', "themes/".length());
                if (second > 0 && second + 1 < normalized.length()) {
                    normalized = normalized.substring(second + 1);
                }
            }
            // style.json is handled by transformStyleJson() so Studio tweaks apply on top.
            if ("style.json".equalsIgnoreCase(normalized)) return null;
            File dir = activeFolder != null ? activeFolder : studioDir;
            if (dir == null) return null;
            File file = new File(new File(dir, CUSTOM_ASSETS_DIR), normalized);
            if (!file.isFile() || file.length() == 0) return null;
            if (ModSettings.debug()) {
                Log.d(TAG, "Serving custom theme asset: " + normalized + " (" + file.length() + " bytes)");
            }
            return new BufferedInputStream(new FileInputStream(file));
        } catch (Throwable t) {
            Log.e(TAG, "Failed to open custom theme asset: " + relativePath, t);
            return null;
        }
    }

    static String normalizeRelativeAssetPath(String raw) {
        if (raw == null) return null;
        String s = raw.replace('\\', '/').trim();
        while (s.startsWith("/")) s = s.substring(1);
        if (s.isEmpty() || s.contains("..")) return null;
        return s;
    }

    public static synchronized boolean saveCustomThemeAsset(Context context, String relativePath, byte[] data) {
        ensureInitialized(context);
        if (studioDir == null || data == null || data.length == 0 || data.length > MAX_ASSET_BYTES) {
            return false;
        }
        String normalized = normalizeRelativeAssetPath(relativePath);
        if (normalized == null) return false;
        File assetsRoot = new File(studioDir, CUSTOM_ASSETS_DIR);
        File target = new File(assetsRoot, normalized);
        File parent = target.getParentFile();
        if (parent != null && !parent.exists()) parent.mkdirs();
        File tmp = new File(parent, target.getName() + ".tmp");
        try (FileOutputStream out = new FileOutputStream(tmp)) {
            out.write(data);
            out.flush();
        } catch (Throwable t) {
            Log.e(TAG, "Failed to write custom asset " + normalized, t);
            tmp.delete();
            return false;
        }
        if (target.exists() && !target.delete()) {
            tmp.delete();
            return false;
        }
        return tmp.renameTo(target);
    }

    public static synchronized void clearCustomAssets(Context context) {
        ensureInitialized(context);
        if (studioDir == null) return;
        File assetsRoot = new File(studioDir, CUSTOM_ASSETS_DIR);
        if (assetsRoot.exists()) {
            deleteRecursive(assetsRoot);
        }
    }

    static void deleteRecursive(File f) {
        if (f.isDirectory()) {
            File[] children = f.listFiles();
            if (children != null) {
                for (File c : children) deleteRecursive(c);
            }
        }
        f.delete();
    }

    public static synchronized boolean clearCustomStyle(Context context) {
        ensureInitialized(context);
        if (studioDir == null) return false;
        File f = new File(studioDir, CUSTOM_STYLE_FILE);
        boolean ok = !f.exists() || f.delete();
        cachedCustomStyle = null;
        clearPortableStyleMarker();
        clearCustomAssets(context);
        return ok;
    }

    /** Inspects the currently selected theme's style.json (.9.png backgrounds, dynamic palette). */
    public static synchronized ThemeStudioEngine.ThemeCapabilities inspectSelectedTheme(Context context) {
        return ThemeStudioEngine.inspectTheme(readSelectedStyle(context));
    }

    static synchronized String readSelectedStyle(Context context) {
        ensureInitialized(context);
        String selId = cachedSelectedThemeId;
        boolean isGlobal = selId == null || GLOBAL_THEME_ID.equals(selId);
        if (isGlobal && portableStyle && cachedCustomStyle != null) return cachedCustomStyle;
        String json = null;
        if (!isGlobal) {
            Context app = context != null ? context : getCurrentApplication();
            if (app != null) {
                for (ThemeSlot slot : listThemes(app)) {
                    if (selId.equals(slot.id) && slot.assetDir != null && !slot.assetDir.isEmpty()) {
                        try (java.io.InputStream in = app.getAssets().open("themes/" + slot.assetDir + "/style.json")) {
                            json = readAssetText(in, 512 * 1024);
                        } catch (Throwable ignored) {
                        }
                        break;
                    }
                }
            }
        }
        boolean fromAsset = json != null && !json.isEmpty();
        if (!fromAsset) {
            json = readBaseStyleJson(context);
        }
        if (isGlobal && cachedCustomStyle != null && !cachedCustomStyle.isEmpty()
                && (cachedConfig.enabled || selectedConfig.enabled)) {
            return ThemeStudioEngine.mergeStyleJson(json, cachedCustomStyle);
        }
        return json;
    }

    /** Resolved background/key/text colors and secondary-hint layout from the active SwiftKey theme + Theme Studio overrides. */
    public static final class PreviewPalette {
        public final Integer backgroundColor;
        public final Integer keyBgColor;
        public final Integer funcKeyBgColor;
        public final Integer textColor;
        public final Integer hintColor;
        public final Integer accentColor;
        /** Secondary character alignment: "LEFT", "CENTER", "RIGHT", or "" if unspecified. */
        public final String secondaryAlign;
        /** True when Theme Studio hides secondary corner hints. */
        public final boolean hideSecondary;
        public final boolean seamless;
        public final Integer seamlessBorderColor;
        public final float seamlessBorderWidthDp;
        public final int seamlessBorderOpacityPercent;
        public final float keyGapH;
        public final float keyGapV;
        public final int fontScalePercent;
        public final int secondaryFontScalePercent;
        public final boolean liquidGlass;

        public PreviewPalette(Integer backgroundColor, Integer keyBgColor, Integer funcKeyBgColor,
                              Integer textColor, Integer hintColor, Integer accentColor) {
            this(backgroundColor, keyBgColor, funcKeyBgColor, textColor, hintColor, accentColor, "", false);
        }

        public PreviewPalette(Integer backgroundColor, Integer keyBgColor, Integer funcKeyBgColor,
                              Integer textColor, Integer hintColor, Integer accentColor,
                              String secondaryAlign, boolean hideSecondary) {
            this(backgroundColor, keyBgColor, funcKeyBgColor, textColor, hintColor, accentColor,
                    secondaryAlign, hideSecondary, false, null, 1.0f, 100, 0f, 0f, 100, 100, false);
        }

        public PreviewPalette(Integer backgroundColor, Integer keyBgColor, Integer funcKeyBgColor,
                              Integer textColor, Integer hintColor, Integer accentColor,
                              String secondaryAlign, boolean hideSecondary,
                              boolean seamless, Integer seamlessBorderColor,
                              float seamlessBorderWidthDp, int seamlessBorderOpacityPercent,
                              float keyGapH, float keyGapV,
                              int fontScalePercent, int secondaryFontScalePercent,
                              boolean liquidGlass) {
            this.backgroundColor = backgroundColor;
            this.keyBgColor = keyBgColor;
            this.funcKeyBgColor = funcKeyBgColor;
            this.textColor = textColor;
            this.hintColor = hintColor;
            this.accentColor = accentColor;
            this.secondaryAlign = secondaryAlign != null ? secondaryAlign : "";
            this.hideSecondary = hideSecondary;
            this.seamless = seamless;
            this.seamlessBorderColor = seamlessBorderColor;
            this.seamlessBorderWidthDp = seamlessBorderWidthDp;
            this.seamlessBorderOpacityPercent = seamlessBorderOpacityPercent;
            this.keyGapH = keyGapH;
            this.keyGapV = keyGapV;
            this.fontScalePercent = fontScalePercent > 0 ? fontScalePercent : 100;
            this.secondaryFontScalePercent = secondaryFontScalePercent > 0 ? secondaryFontScalePercent : 100;
            this.liquidGlass = liquidGlass;
        }
    }

    /**
     * Reads palette colors and secondary-hint settings from the active theme's {@code style.json}
     * and applies any enabled Theme Studio overrides so Layout Studio can mirror the live keyboard.
     */
    public static synchronized PreviewPalette resolvePreviewPalette(Context context, boolean darkMode) {
        try {
            ensureInitialized(context);
            selectActiveThemeOnOpen(context);
            ThemeStudioEngine.ThemeConfig cfg = loadConfig(context);
            Integer bg = null, keyBg = null, funcKeyBg = null, text = null, hint = null, accent = null;
            String secondaryAlign = "";
            boolean hideSecondary = false;

            String base = readBaseStyleJson(context);
            if (base != null && !base.isEmpty()) {
                JSONObject root = new JSONObject(base);
                StudioStyle style = new StudioStyle(root);
                boolean adaptive = root.optBoolean("light_dark_theme", false);
                boolean themeDark = adaptive ? darkMode : isStyleDark(root, darkMode);

                // 1. Prefer real primary_layout colors (handles IOS, IOS 11, AI type classic, etc.)
                bg = extractSolidOrFallbackColor(style, style.surface("backgroundColor"), themeDark, 0);
                keyBg = extractSolidOrFallbackColor(style, style.background("base", false), themeDark, 0);
                funcKeyBg = extractSolidOrFallbackColor(style, style.background("function", false), themeDark, 0);
                text = opaqueColorOrNull(style.color(style.text("base", "text_style"), themeDark));
                hint = opaqueColorOrNull(style.color(style.text("base", "top_text_style"), themeDark));
                accent = extractSolidOrFallbackColor(style, style.background("go", false), themeDark, 0);

                // 2. Fall back to palette entries when a slot is still missing
                JSONObject palette = root.optJSONObject("palette");
                if (palette != null) {
                    if (bg == null) {
                        bg = themeDark
                                ? firstPaletteColor(palette, "dark_background_color", "background_color")
                                : firstPaletteColor(palette, "background_color", "light_background_color", "dark_background_color");
                    }
                    if (keyBg == null) {
                        keyBg = themeDark
                                ? firstPaletteColor(palette, "dark_primary_key_background", "Key Background", "light_primary_key_background")
                                : firstPaletteColor(palette, "light_primary_key_background", "Key Background", "dark_primary_key_background");
                    }
                    if (funcKeyBg == null) {
                        funcKeyBg = themeDark
                                ? firstPaletteColor(palette, "dark_secondary_key_background", "Function Keypress Colour", "light_secondary_key_background")
                                : firstPaletteColor(palette, "light_secondary_key_background", "Function Keypress Colour", "dark_secondary_key_background");
                    }
                    if (text == null) {
                        text = themeDark
                                ? firstPaletteColor(palette, "dark_main_text", "main_text", "light_main_text")
                                : firstPaletteColor(palette, "light_main_text", "main_text", "dark_main_text");
                    }
                    if (hint == null) {
                        hint = themeDark
                                ? firstPaletteColor(palette, "dark_secondary_characters", "Secondary Characters", "light_secondary_characters")
                                : firstPaletteColor(palette, "light_secondary_characters", "Secondary Characters", "dark_secondary_characters");
                    }
                    if (accent == null) {
                        accent = themeDark
                                ? firstPaletteColor(palette, "dark_accent_color", "accent_color")
                                : firstPaletteColor(palette, "accent_color", "dark_accent_color");
                    }
                }
                secondaryAlign = readSecondaryAlignFromStyle(root);

                // 3. Coherent fallbacks based on the theme's own brightness (never mix light bg with dark-mode keys,
                // and discard bogus dark fallback_color values left inside light .9.png themes like AI type classic)
                boolean effectiveDark = text != null ? !isDarkColor(text)
                        : (bg != null ? isDarkColor(bg) : themeDark);
                if (bg == null || (text != null && isDarkColor(bg) != effectiveDark)) {
                    bg = effectiveDark ? 0xFF14161B : 0xFFDCE0E6;
                }
                if (keyBg == null || isDarkColor(keyBg) != effectiveDark) {
                    keyBg = effectiveDark ? 0xFF2B2D34 : 0xFFFFFFFF;
                }
                if (funcKeyBg == null || isDarkColor(funcKeyBg) != effectiveDark) {
                    funcKeyBg = effectiveDark ? 0xFF1E2026 : 0xFFD0D5DD;
                }
                if (text == null || isDarkColor(text) == isDarkColor(keyBg)) {
                    text = isDarkColor(keyBg) ? 0xFFF8FAFC : 0xFF111827;
                }
                if (hint == null || isDarkColor(hint) == isDarkColor(keyBg)) {
                    hint = isDarkColor(keyBg) ? 0xFFB0B6C2 : 0xFF5D6470;
                }
            }

            boolean seamless = false;
            Integer seamlessBorderColor = null;
            float seamlessBorderWidthDp = 1.0f;
            int seamlessBorderOpacityPercent = 100;
            float keyGapH = 0f;
            float keyGapV = 0f;
            int fontScalePercent = 100;
            int secondaryFontScalePercent = 100;
            boolean liquidGlass = app.morphe.extension.swiftkey.mods.settings.ModSettings.liquidGlassEnabled();

            if (cfg != null && cfg.enabled) {
                if (cfg.backgroundColor != null) bg = cfg.backgroundColor;
                if (cfg.keyBgColor != null) keyBg = cfg.keyBgColor;
                if (cfg.funcKeyBgColor != null) funcKeyBg = cfg.funcKeyBgColor;
                if (cfg.textColor != null) text = cfg.textColor;
                if (cfg.secondaryTextColor != null) hint = cfg.secondaryTextColor;
                if (cfg.accentColor != null) accent = cfg.accentColor;
                if (cfg.secondaryAlign != null && !cfg.secondaryAlign.isEmpty()) {
                    secondaryAlign = cfg.secondaryAlign.toUpperCase(Locale.US);
                }
                hideSecondary = false;
                seamless = (cfg.seamless == 1);
                seamlessBorderColor = cfg.seamlessBorderColor;
                seamlessBorderWidthDp = cfg.seamlessBorderWidthDp;
                seamlessBorderOpacityPercent = cfg.seamlessBorderOpacityPercent;
                keyGapH = cfg.keyGapH;
                keyGapV = cfg.keyGapV;
                fontScalePercent = cfg.fontScalePercent;
                secondaryFontScalePercent = cfg.secondaryFontScalePercent;
            }
            return new PreviewPalette(bg, keyBg, funcKeyBg, text, hint, accent,
                    secondaryAlign, hideSecondary, seamless, seamlessBorderColor,
                    seamlessBorderWidthDp, seamlessBorderOpacityPercent,
                    keyGapH, keyGapV, fontScalePercent, secondaryFontScalePercent, liquidGlass);
        } catch (Throwable t) {
            Log.w(TAG, "Failed to resolve theme preview palette", t);
            return new PreviewPalette(null, null, null, null, null, null, "", false);
        }
    }

    /**
     * Real theme drawable and text-color loader for Layout Studio and external previews.
     */
    public static final class ThemePreviewAssets {
        private final StudioStyle style;
        private final StudioDrawable drawables;
        private final boolean paletteDark;
        private final float density;

        ThemePreviewAssets(Context context, StudioStyle style, StudioDrawable drawables, boolean paletteDark) {
            this.style = style;
            this.drawables = drawables;
            this.paletteDark = paletteDark;
            this.density = context.getResources().getDisplayMetrics().density;
        }

        public android.graphics.drawable.Drawable backgroundDrawable(android.graphics.drawable.Drawable fallback) {
            try {
                return drawables.render(style, style.surface("backgroundColor"), paletteDark, fallback);
            } catch (Throwable t) {
                return fallback;
            }
        }

        public android.graphics.drawable.Drawable keyDrawable(String keyType, boolean seamless,
                                                              android.graphics.drawable.Drawable fallback) {
            try {
                android.graphics.drawable.Drawable d =
                        drawables.render(style, style.background(keyType, false), paletteDark, fallback);
                if (seamless && d != null
                        && !(d instanceof android.graphics.drawable.GradientDrawable)
                        && !(d instanceof android.graphics.drawable.ColorDrawable)) {
                    final android.graphics.drawable.Drawable inner = d;
                    final int minOverscan = Math.round(8f * density);
                    final int dp4 = Math.round(4f * density);
                    d = new android.graphics.drawable.DrawableWrapper(inner) {
                        @Override
                        public void draw(android.graphics.Canvas canvas) {
                            android.graphics.Rect orig = getBounds();
                            if (orig == null || orig.isEmpty()) return;
                            android.graphics.Rect pad = new android.graphics.Rect();
                            inner.getPadding(pad);
                            int ex = Math.max(minOverscan, Math.max(Math.round(orig.width() * 0.24f),
                                    Math.max(pad.left, pad.right) + dp4));
                            int ey = Math.max(minOverscan, Math.max(Math.round(orig.height() * 0.26f),
                                    Math.max(pad.top, pad.bottom) + dp4));
                            int save = canvas.save();
                            canvas.clipRect(orig);
                            inner.setBounds(orig.left - ex, orig.top - ey, orig.right + ex, orig.bottom + ey);
                            try {
                                inner.draw(canvas);
                            } finally {
                                inner.setBounds(orig);
                                canvas.restoreToCount(save);
                            }
                        }
                    };
                }
                return d;
            } catch (Throwable t) {
                return fallback;
            }
        }

        public Integer keyTextColor(String keyType) {
            try {
                return opaqueColorOrNull(style.color(style.text(keyType, "text_style"), paletteDark));
            } catch (Throwable t) {
                return null;
            }
        }

        public Integer keyHintColor(String keyType) {
            try {
                return opaqueColorOrNull(style.color(style.text(keyType, "top_text_style"), paletteDark));
            } catch (Throwable t) {
                return null;
            }
        }

        public android.graphics.drawable.Drawable iconDrawable(String displayLabel) {
            if (displayLabel == null) return null;
            String iconKey;
            switch (displayLabel) {
                case "⇧": iconKey = "lowercase"; break;
                case "⌫": iconKey = "backspace"; break;
                case "↵":
                case "⏎": iconKey = "enter"; break;
                case "☺": iconKey = "smiley"; break;
                case "🎤": iconKey = "microphone"; break;
                case "‹":
                case "<": iconKey = "arrow_left"; break;
                case "›":
                case ">": iconKey = "arrow_right"; break;
                case "↑": iconKey = "arrow_up"; break;
                case "↓": iconKey = "arrow_down"; break;
                case "⇥": iconKey = "tab"; break;
                case "⚙": iconKey = "settings"; break;
                default: return null;
            }
            try {
                JSONObject ref = style.icon(iconKey);
                if (ref == null && "enter".equals(iconKey)) ref = style.icon("go");
                if (ref == null) return null;
                return drawables.render(style, ref, paletteDark, null);
            } catch (Throwable t) {
                return null;
            }
        }
    }

    private static String cachedPreviewAssetsKey;
    private static ThemePreviewAssets cachedPreviewAssets;

    public static synchronized void invalidatePreviewAssetsCache() {
        cachedPreviewAssetsKey = null;
        cachedPreviewAssets = null;
    }

    public static synchronized ThemePreviewAssets resolvePreviewAssets(Context context, boolean darkMode) {
        try {
            ensureInitialized(context);
            selectActiveThemeOnOpen(context);
            String raw = readSelectedStyle(context);
            if (raw == null || raw.isEmpty()) return null;
            ThemeStudioEngine.ThemeConfig cfg = loadConfig(context);
            ThemeStudioEngine.ThemeConfig eff = previewConfigFor(cfg);
            String cacheKey = darkMode + "|" + raw.hashCode() + "|" + raw.length() + "|"
                    + (eff != null ? ThemeStudioEngine.configToJson(eff) : "");
            if (cacheKey.equals(cachedPreviewAssetsKey) && cachedPreviewAssets != null) {
                return cachedPreviewAssets;
            }
            JSONObject obj = new JSONObject(raw);
            boolean paletteDark = obj.optBoolean("light_dark_theme", true)
                    ? darkMode
                    : "DARK".equalsIgnoreCase(obj.optString("shade"));
            StudioStyle style;
            if (eff != null && eff.enabled && eff.hasStyleJsonOverrides()) {
                style = new StudioStyle(new JSONObject(ThemeStudioEngine.applyTweaks(raw, eff)));
            } else {
                style = new StudioStyle(obj);
            }
            ThemeSlot slot = matchStyle(context, raw);
            StudioDrawable drawables = new StudioDrawable(context, slot == null ? "" : slot.assetDir);
            ThemePreviewAssets assets = new ThemePreviewAssets(context, style, drawables, paletteDark);
            cachedPreviewAssetsKey = cacheKey;
            cachedPreviewAssets = assets;
            return assets;
        } catch (Throwable t) {
            Log.w(TAG, "Failed to resolve theme preview assets", t);
            return null;
        }
    }

    private static boolean isDarkColor(int argb) {
        int r = (argb >> 16) & 0xFF, g = (argb >> 8) & 0xFF, b = argb & 0xFF;
        return (r * 299 + g * 587 + b * 114) / 1000 < 140;
    }

    private static Integer opaqueColorOrNull(Integer argb) {
        if (argb == null) return null;
        int a = (argb >>> 24) & 0xFF;
        return a >= 96 ? (argb | 0xFF000000) : null;
    }

    private static boolean isStyleDark(JSONObject root, boolean fallback) {
        try {
            StudioStyle st = new StudioStyle(root);
            Integer txt = opaqueColorOrNull(st.color(st.text("base", "text_style"), false));
            if (txt != null) {
                // Light text -> dark theme; dark text -> light theme
                return !isDarkColor(txt);
            }
            String shade = root.optString("shade", "");
            if ("DARK".equalsIgnoreCase(shade)) return true;
            if ("LIGHT".equalsIgnoreCase(shade)) return false;
        } catch (Throwable ignored) {}
        return fallback;
    }

    private static Integer extractSolidOrFallbackColor(StudioStyle style, JSONObject ref, boolean dark, int depth) {
        if (ref == null || ref.length() == 0 || depth > 8) return null;
        Integer direct = opaqueColorOrNull(style.color(ref, dark));
        if (direct != null) return direct;
        String assetName = StudioStyle.variant(ref, dark).optString("asset", "");
        if (assetName.isEmpty()) return null;
        JSONObject asset = style.assets.optJSONObject(assetName);
        if (asset == null) return null;
        org.json.JSONArray layers = asset.optJSONArray("layers");
        if (layers != null) {
            // Walk top-to-bottom so the key cap color wins over an underlying drop-shadow layer
            for (int i = layers.length() - 1; i >= 0; i--) {
                JSONObject layer = layers.optJSONObject(i);
                JSONObject shape = layer == null ? null : layer.optJSONObject("asset");
                if (shape == null) continue;
                if (shape.has("asset")) {
                    Integer nested = extractSolidOrFallbackColor(style, shape, dark, depth + 1);
                    if (nested != null) return nested;
                }
                Integer solid = opaqueColorOrNull(style.color(StudioStyle.child(shape, "solid"), dark));
                if (solid != null) return solid;
                JSONObject grad = shape.optJSONObject("gradient");
                if (grad != null) {
                    Integer gStart = opaqueColorOrNull(style.color(StudioStyle.child(grad, "start_color"), dark));
                    if (gStart != null) return gStart;
                }
            }
        }
        JSONObject fb = asset.optJSONObject("fallback_color");
        if (fb != null) {
            Integer fbCol = opaqueColorOrNull(style.color(fb, dark));
            if (fbCol != null) return fbCol;
        }
        return null;
    }

    private static String readSecondaryAlignFromStyle(JSONObject root) {
        JSONObject primary = root.optJSONObject("primary_layout");
        JSONObject keys = primary != null ? primary.optJSONObject("keyboard_keys") : null;
        if (keys == null) return "";
        String[] candidates = {"base", "base_with_top_text", "function"};
        for (String keyType : candidates) {
            JSONObject keyObj = keys.optJSONObject(keyType);
            JSONObject topText = keyObj != null ? keyObj.optJSONObject("top_text_style") : null;
            if (topText != null) {
                String align = topText.optString("top_content_alignment", "").trim().toUpperCase(Locale.US);
                if ("LEFT".equals(align) || "CENTER".equals(align) || "RIGHT".equals(align)) {
                    return align;
                }
            }
        }
        return "";
    }

    static Integer firstPaletteColor(JSONObject palette, String... names) {
        for (String name : names) {
            if (!palette.has(name) || palette.isNull(name)) continue;
            Object raw = palette.opt(name);
            if (raw instanceof Number) {
                int c = ((Number) raw).intValue();
                if ((c >>> 24) != 0) return c;
            } else if (raw instanceof String) {
                Integer parsed = ThemeStudioEngine.parseHexColor((String) raw);
                if (parsed != null && (parsed >>> 24) != 0) return parsed;
            }
        }
        return null;
    }

    /**
     * Returns the base style.json (imported custom style if active, otherwise last loaded theme).
     */
    public static synchronized String readBaseStyleJson(Context context) {
        ensureInitialized(context);
        if (cachedCustomStyle != null && !cachedCustomStyle.isEmpty()) {
            return cachedCustomStyle;
        }
        if (studioDir == null) return null;
        return readTextFile(new File(studioDir, LAST_RAW_STYLE_FILE));
    }

    /**
     * Returns the full style.json with current Theme Studio tweaks applied (ready for export).
     */
    public static synchronized String buildExportStyleJson(Context context, ThemeStudioEngine.ThemeConfig cfg) {
        ensureInitialized(context);
        ThemeStudioEngine.ThemeConfig effective = cfg != null ? cfg.copy() : cachedConfig.copy();
        effective.enabled = true;
        return ThemeStudioEngine.applyTweaks(exportBase(context), effective);
    }

    private static void deleteUnusedIcon(File dir, String name, List<KeyIconRule> rules) {
        if (rules.stream().noneMatch(rule -> rule.fileName.equals(name))) new File(dir, name).delete();
    }

    private static String exportBase(Context context) {
        if (portableStyle && cachedCustomStyle != null) return cachedCustomStyle;
        String raw = readSelectedStyle(context);
        if (cachedCustomStyle != null && raw == cachedCustomStyle) {
            raw = readTextFile(new File(studioDir, LAST_RAW_STYLE_FILE));
        }
        String base = raw == null || raw.isEmpty() ? defaultFallbackStyleJson() : raw;
        return cachedCustomStyle == null ? base : ThemeStudioEngine.mergeStyleJson(base, cachedCustomStyle);
    }

    static synchronized boolean hasPortableImportConflict(Context context) {
        ensureInitialized(context);
        return studioDir != null && (cachedCustomStyle != null || cachedConfig.enabled
                || new File(studioDir, CONFIG_FILE).isFile() || new File(studioDir, BY_THEME_DIR).isDirectory()
                || new File(studioDir, CUSTOM_ICONS_DIR).isDirectory()
                || new File(studioDir, CUSTOM_ASSETS_DIR).isDirectory());
    }

    static synchronized ThemeStudioArchive.Snapshot snapshotPortableTheme(Context context,
            ThemeStudioEngine.ThemeConfig cfg) throws Exception {
        ensureInitialized(context);
        if (studioDir == null) throw new IOException("Theme Studio storage unavailable");
        String style = exportBase(context);
        Map<String, byte[]> icons = new LinkedHashMap<>();
        File[] files = new File(studioDir, CUSTOM_ICONS_DIR).listFiles();
        if (files != null) for (File file : files) {
            if (!file.isFile() || !file.getName().toLowerCase(Locale.ROOT).endsWith(".png")) continue;
            try (InputStream in = new FileInputStream(file)) {
                icons.put(file.getName(), readPortableImage(in, file.getName(), true));
            }
        }
        JSONArray rules = new JSONArray();
        for (KeyIconRule rule : cachedIconRules) {
            JSONObject obj = new JSONObject()
                    .put("id", rule.id)
                    .put("label", rule.label)
                    .put("file", rule.fileName)
                    .put("fillKey", rule.fillKey)
                    .put("keepLabel", rule.keepLabel)
                    .put("labelColor", labelColorModeToString(rule.labelColorMode));
            if (rule.matchKeys.length > 1 || (rule.matchKeys.length == 1 && ",".equals(rule.matchKeys[0]))) {
                JSONArray ka = new JSONArray();
                for (String k : rule.matchKeys) ka.put(k);
                obj.put("keys", ka);
            }
            rules.put(obj);
        }
        JSONObject config = new JSONObject(ThemeStudioEngine.configToJson(cfg))
                .put("spaceMode", cfg.showSpacebarBrand == ThemeStudioEngine.OFF ? "hidden" : cfg.spaceImage ? "image" : "theme")
                .put("iconScale", cachedIconScalePercent).put("tint", cachedLangKeyTint);
        Map<String, byte[]> textures = new LinkedHashMap<>();
        JSONObject assets = StudioStyle.child(new JSONObject(style), "assets");
        String sourceId = GLOBAL_THEME_ID.equals(cachedSelectedThemeId) && activeStyle != null
                ? activeId(activeStyle) : cachedSelectedThemeId;
        String assetDir = null;
        for (ThemeSlot slot : listThemes(context)) {
            if (slot.id.equals(sourceId)) { assetDir = slot.assetDir; break; }
        }
        for (String path : ThemeStudioArchive.texturePaths(assets)) {
            File local = new File(new File(studioDir, CUSTOM_ASSETS_DIR), path);
            if (!local.isFile() && assetDir == null) throw new IOException("Missing texture: " + path);
            try (InputStream in = local.isFile() ? new FileInputStream(local)
                    : context.getAssets().open("themes/" + assetDir + "/" + path)) {
                textures.put(path, readPortableImage(in, path, false));
            } catch (IOException error) {
                throw new IOException("Texture " + path + ": " + error.getMessage(), error);
            }
        }
        return new ThemeStudioArchive.Snapshot(style, icons, textures, rules, config);
    }

    private static byte[] readPortableImage(InputStream in, String name, boolean icon) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int count;
        while ((count = in.read(buffer)) != -1) {
            if (bytes.size() + count > MAX_ASSET_BYTES) throw new IOException("Image exceeds size limit: " + name);
            bytes.write(buffer, 0, count);
        }
        byte[] data = bytes.toByteArray();
        validatePortableImage(data, name, icon);
        return data;
    }

    private static void validatePortableImage(byte[] data, String name, boolean icon) throws IOException {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(data, 0, data.length, bounds);
        int limit = icon ? 1024 : 4096;
        String mime = bounds.outMimeType;
        if (bounds.outWidth < 1 || bounds.outHeight < 1 || bounds.outWidth > limit || bounds.outHeight > limit
                || !("image/png".equals(mime) || (!icon && ("image/jpeg".equals(mime) || "image/webp".equals(mime))))) {
            throw new IOException("Invalid image: " + name);
        }
        Bitmap bitmap = BitmapFactory.decodeByteArray(data, 0, data.length);
        if (bitmap == null) throw new IOException("Invalid image: " + name);
        bitmap.recycle();
    }

    static synchronized void applyPortableTheme(Context context, ThemeStudioArchive.Snapshot snapshot) throws Exception {
        ensureInitialized(context);
        if (studioDir == null) throw new IOException("Theme Studio storage unavailable");
        if (!ThemeStudioEngine.isValidStyleJson(snapshot.styleJson)) throw new IOException("Invalid style.json");
        for (Map.Entry<String, byte[]> entry : snapshot.icons.entrySet()) {
            validatePortableImage(entry.getValue(), entry.getKey(), true);
        }
        for (Map.Entry<String, byte[]> entry : snapshot.textures.entrySet()) {
            validatePortableImage(entry.getValue(), entry.getKey(), false);
        }
        ThemeStudioEngine.ThemeConfig cfg = ThemeStudioEngine.configFromJson(snapshot.config.toString());
        String mode = snapshot.config.getString("spaceMode");
        cfg.enabled = true;
        cfg.spaceImage = mode.equals("image");
        if (mode.equals("hidden")) cfg.showSpacebarBrand = ThemeStudioEngine.OFF;
        else if (cfg.showSpacebarBrand == ThemeStudioEngine.OFF) cfg.showSpacebarBrand = ThemeStudioEngine.DEFAULT_MODE;
        File next = new File(storageRoot, "snapshot-" + UUID.randomUUID());
        File pointer = new File(storageRoot, ACTIVE_SNAPSHOT_FILE);
        File pointerTmp = new File(storageRoot, ACTIVE_SNAPSHOT_FILE + ".tmp");
        File previous = studioDir;
        try {
            writeSnapshotFile(next, CONFIG_FILE, ThemeStudioEngine.configToJson(cfg));
            writeSnapshotFile(next, CUSTOM_STYLE_FILE, snapshot.styleJson);
            writeSnapshotFile(next, PORTABLE_STYLE_FILE, "1");
            writeSnapshotFile(next, CUSTOM_ICONS_DIR + "/" + ICON_RULES_FILE, snapshot.rules.toString());
            writeSnapshotFile(next, CUSTOM_ICONS_DIR + "/" + ICON_SCALE_FILE,
                    Integer.toString(snapshot.config.optInt("iconScale", DEFAULT_ICON_SCALE_PERCENT)));
            writeSnapshotFile(next, CUSTOM_ICONS_DIR + "/" + LANG_KEY_TINT_FILE, snapshot.config.optBoolean("tint") ? "1" : "0");
            for (Map.Entry<String, byte[]> entry : snapshot.icons.entrySet()) {
                writeSnapshotFile(next, CUSTOM_ICONS_DIR + "/" + entry.getKey(), entry.getValue());
            }
            for (Map.Entry<String, byte[]> entry : snapshot.textures.entrySet()) {
                writeSnapshotFile(next, CUSTOM_ASSETS_DIR + "/" + entry.getKey(), entry.getValue());
            }
            writeSnapshotFile(storageRoot, pointerTmp.getName(), next.getName());
            Files.move(pointerTmp.toPath(), pointer.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception error) {
            deleteRecursive(next);
            pointerTmp.delete();
            throw error;
        }
        studioDir = next;
        reloadLocked();
        if (!storageRoot.equals(previous)) deleteRecursive(previous);
    }

    private static void writeSnapshotFile(File root, String name, String text) throws IOException {
        writeSnapshotFile(root, name, text.getBytes(StandardCharsets.UTF_8));
    }

    private static void writeSnapshotFile(File root, String name, byte[] bytes) throws IOException {
        File target = new File(root, name);
        File parent = target.getParentFile();
        if (!parent.isDirectory() && !parent.mkdirs()) throw new IOException("Cannot prepare theme storage");
        try (FileOutputStream out = new FileOutputStream(target)) {
            out.write(bytes);
            out.getFD().sync();
        }
    }

    private static void clearPortableStyleMarker() {
        new File(studioDir, PORTABLE_STYLE_FILE).delete();
        portableStyle = false;
    }

    private static void saveLastRawStyleAsync(String rawJson) {
        if (rawJson == null || rawJson.length() > MAX_STYLE_BYTES) return;
        File dir = studioDir;
        if (dir == null) return;
        String currentName = ThemeStudioEngine.extractThemeName(rawJson, "");
        File target = new File(dir, LAST_RAW_STYLE_FILE);
        if (target.exists() && rawJson.equals(activeStyle) && target.length() > 0) {
            return;
        }
        new Thread(() -> writeTextFileAtomic(target, rawJson), "ThemeStudioSaveRaw").start();
    }

    private static String defaultFallbackStyleJson() {
        return "{\n"
                + "  \"name\": \"Theme Studio Export\",\n"
                + "  \"schema_version\": \"0.0.6\",\n"
                + "  \"format\": 5,\n"
                + "  \"version\": 14,\n"
                + "  \"shade\": \"DARK\",\n"
                + "  \"light_dark_theme\": false,\n"
                + "  \"palette\": {\n"
                + "    \"background_color\": -15790321,\n"
                + "    \"dark_background_color\": -15790321,\n"
                + "    \"light_primary_key_background\": -14342875,\n"
                + "    \"dark_primary_key_background\": -14342875,\n"
                + "    \"light_secondary_key_background\": -15132391,\n"
                + "    \"dark_secondary_key_background\": -15132391,\n"
                + "    \"light_primary_keypress\": -12763843,\n"
                + "    \"dark_primary_keypress\": -12763843,\n"
                + "    \"light_secondary_keypress\": -12763843,\n"
                + "    \"dark_secondary_keypress\": -12763843,\n"
                + "    \"main_text\": -1,\n"
                + "    \"dark_main_text\": -1,\n"
                + "    \"light_secondary_characters\": -6381922,\n"
                + "    \"dark_secondary_characters\": -6381922,\n"
                + "    \"accent_color\": -12627531,\n"
                + "    \"dark_accent_color\": -12627531,\n"
                + "    \"light_toolbar_background\": -15790321,\n"
                + "    \"dark_toolbar_background\": -15790321,\n"
                + "    \"light_spacebar_branding\": -8355712,\n"
                + "    \"dark_spacebar_branding\": -8355712\n"
                + "  },\n"
                + "  \"text_styles\": {\n"
                + "    \"Base Key Text\": {\"bold\": false, \"italic\": false, \"light\": false, \"color\": {\"color\": \"main_text\"}},\n"
                + "    \"123 Text\": {\"bold\": false, \"italic\": false, \"light\": false, \"color\": {\"color\": \"main_text\"}},\n"
                + "    \"Secondary Characters\": {\"bold\": false, \"italic\": false, \"light\": false, \"color\": {\"color\": \"light_secondary_characters\"}},\n"
                + "    \"Middle Candidate\": {\"bold\": false, \"italic\": false, \"light\": false, \"color\": {\"color\": \"main_text\"}},\n"
                + "    \"Secondary Candidates\": {\"bold\": false, \"italic\": false, \"light\": false, \"color\": {\"color\": \"light_secondary_characters\"}},\n"
                + "    \"Popup Text\": {\"bold\": false, \"italic\": false, \"light\": false, \"color\": {\"color\": \"main_text\"}},\n"
                + "    \"Spacebar Text\": {\"bold\": false, \"italic\": false, \"light\": false, \"color\": {\"color\": \"light_spacebar_branding\"}}\n"
                + "  },\n"
                + "  \"primary_layout\": {\n"
                + "    \"keyboard_keys\": {\n"
                + "      \"base\": {\"padding\": {\"unpressed\": {\"top\": 5, \"bottom\": 5, \"left\": 4, \"right\": 4}, \"pressed\": {\"top\": 5, \"bottom\": 5, \"left\": 4, \"right\": 4}}, \"seamless\": false, \"top_text_style\": {\"top_content_alignment\": \"RIGHT\"}},\n"
                + "      \"function\": {\"padding\": {\"unpressed\": {\"top\": 5, \"bottom\": 5, \"left\": 4, \"right\": 4}, \"pressed\": {\"top\": 5, \"bottom\": 5, \"left\": 4, \"right\": 4}}},\n"
                + "      \"numbers\": {\"padding\": {\"unpressed\": {\"top\": 5, \"bottom\": 5, \"left\": 4, \"right\": 4}, \"pressed\": {\"top\": 5, \"bottom\": 5, \"left\": 4, \"right\": 4}}},\n"
                + "      \"spacebar\": {\"padding\": {\"unpressed\": {\"top\": 5, \"bottom\": 5, \"left\": 4, \"right\": 4}, \"pressed\": {\"top\": 5, \"bottom\": 5, \"left\": 4, \"right\": 4}}, \"should_brand\": true}\n"
                + "    }\n"
                + "  }\n"
                + "}";
    }

    static String readTextFile(File file) {
        if (file == null || !file.isFile() || file.length() == 0 || file.length() > MAX_STYLE_BYTES) {
            return null;
        }
        try (FileInputStream in = new FileInputStream(file);
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) {
                out.write(buf, 0, n);
            }
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        } catch (Throwable t) {
            Log.w(TAG, "Failed to read " + file.getName(), t);
            return null;
        }
    }

    static boolean writeTextFileAtomic(File target, String content) {
        if (target == null || content == null) return false;
        File tmp = new File(target.getParentFile(), target.getName() + ".tmp");
        try (FileOutputStream out = new FileOutputStream(tmp)) {
            out.write(content.getBytes(StandardCharsets.UTF_8));
            out.flush();
        } catch (Throwable t) {
            Log.e(TAG, "Failed to write " + target.getName(), t);
            tmp.delete();
            return false;
        }
        if (target.exists() && !target.delete()) {
            Log.w(TAG, "Could not replace " + target.getName());
        }
        if (!tmp.renameTo(target)) {
            tmp.delete();
            return false;
        }
        return true;
    }

    private static Application getCurrentApplication() {
        try {
            Class<?> at = Class.forName("android.app.ActivityThread");
            Method m = at.getMethod("currentApplication");
            return (Application) m.invoke(null);
        } catch (Throwable t) {
            return null;
        }
    }
}
