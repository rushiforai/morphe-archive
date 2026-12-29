package app.morphe.extension.music.patches.miniplayer;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.RecordingCanvas;
import android.graphics.Rect;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.DrawableWrapper;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.PaintDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.ShapeDrawable;
import android.media.AudioManager;
import android.os.Build;
import android.os.SystemClock;
import android.preference.Preference;
import android.preference.PreferenceGroup;
import android.preference.TwoStatePreference;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowInsets;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.regex.Pattern;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceType;
import app.morphe.extension.shared.ResourceUtils;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.settings.BooleanSetting;
import app.morphe.extension.shared.settings.IntegerSetting;
import app.morphe.extension.shared.settings.Setting;
import app.morphe.extension.shared.settings.StringSetting;
import app.morphe.extension.shared.settings.preference.AbstractPreferenceFragment;
import app.morphe.extension.shared.theme.ThemeUtils;
import app.morphe.extension.shared.ui.CustomDialog;
import app.morphe.extension.shared.ui.Dim;

@SuppressWarnings({"unused", "deprecation"})
public final class M3NavigationFilter {

    // Exportable Morphe Settings (OFF by default) with proper parent Availability for Morphe v2.5.0
    public static final BooleanSetting ENABLED =
            new BooleanSetting("morphe_music_m3_navigation_enabled", false, true);
    public static final BooleanSetting SHOW_ALBUM_ART =
            new BooleanSetting("morphe_music_m3_navigation_show_album_art", true, true, Setting.parent(ENABLED));
    public static final BooleanSetting SHOW_WAVE_SEEKBAR =
            new BooleanSetting("morphe_music_m3_navigation_show_wave_seekbar", true, true, Setting.parent(ENABLED));
    public static final BooleanSetting DYNAMIC_COLOR =
            new BooleanSetting("morphe_music_m3_navigation_dynamic_color", true, true, Setting.parent(ENABLED));
    // Album-art-driven ambient backdrop on the expanded Now Playing screen
    public static final BooleanSetting AMBIENT_MODE =
            new BooleanSetting("morphe_music_m3_navigation_ambient_mode", true, false, Setting.parent(ENABLED));
    public static final BooleanSetting ROTATE_SEARCH =
            new BooleanSetting("morphe_music_m3_navigation_rotate_search", true, true, Setting.parent(ENABLED));
    public static final BooleanSetting INVERT_SEARCH =
            new BooleanSetting("morphe_music_m3_navigation_invert_search", true, true, Setting.parent(ENABLED));
    public static final BooleanSetting REPLACE_LIB_ACTION =
            new BooleanSetting("morphe_music_m3_navigation_replace_lib_action", true, true, Setting.parent(ENABLED));
    public static final BooleanSetting HIDE_PLAYLIST_FAB =
            new BooleanSetting("morphe_music_m3_navigation_hide_playlist_fab", true, true, Setting.parent(ENABLED));
    public static final BooleanSetting WIDE_SPLIT_LAYOUT =
            new BooleanSetting("morphe_music_m3_navigation_wide_split_layout", true, true, Setting.parent(ENABLED));

    public static final StringSetting AUTO_HIDE_MODE =
            new StringSetting("morphe_music_m3_navigation_auto_hide_mode", "BOTH", true, Setting.parent(ENABLED));

    public static final IntegerSetting BAR_HEIGHT_DP =
            new IntegerSetting("morphe_music_m3_navigation_bar_height_dp", 58, true, Setting.parent(ENABLED));
    public static final IntegerSetting MAX_WIDE_WIDTH_DP =
            new IntegerSetting("morphe_music_m3_navigation_max_wide_width_dp", 365, true, Setting.parent(ENABLED));
    public static final IntegerSetting BAR_OPACITY_PCT =
            new IntegerSetting("morphe_music_m3_navigation_bar_opacity_pct", 45, false, Setting.parent(ENABLED));
    public static final IntegerSetting SEARCH_OPACITY_PCT =
            new IntegerSetting("morphe_music_m3_navigation_search_opacity_pct", 70, false, Setting.parent(ENABLED));
    public static final IntegerSetting SEARCH_SCALE_PCT =
            new IntegerSetting("morphe_music_m3_navigation_search_scale_pct", 135, true, Setting.parent(ENABLED));
    public static final IntegerSetting SEARCH_LOBE_PERMILLE =
            new IntegerSetting("morphe_music_m3_navigation_search_lobe_permille", 30, true, Setting.parent(ENABLED));
    public static final IntegerSetting SEARCH_ROTATION_SEC =
            new IntegerSetting("morphe_music_m3_navigation_search_rotation_sec", 50, true,
                    Setting.parentsAll(ENABLED, ROTATE_SEARCH));
    public static final IntegerSetting BLUR_RADIUS_DP =
            new IntegerSetting("morphe_music_m3_navigation_blur_radius_dp", 40, false, Setting.parent(ENABLED));
    public static final IntegerSetting SEARCH_BLUR_RADIUS_DP =
            new IntegerSetting("morphe_music_m3_navigation_search_blur_radius_dp", 40, false, Setting.parent(ENABLED));
    public static final IntegerSetting AMBIENT_INTENSITY_PCT =
            new IntegerSetting("morphe_music_m3_navigation_ambient_intensity_pct", 65, false,
                    Setting.parentsAll(ENABLED, AMBIENT_MODE));
    public static final IntegerSetting MINI_ART_RADIUS_DP =
            new IntegerSetting("morphe_music_m3_navigation_mini_art_radius_dp", 8, false,
                    Setting.parentsAll(ENABLED, SHOW_ALBUM_ART));
    public static final IntegerSetting BAR_OUTER_ROUNDNESS_PCT =
            new IntegerSetting("morphe_music_m3_navigation_bar_outer_roundness_pct", 100, false, Setting.parent(ENABLED));
    public static final IntegerSetting BAR_INNER_ROUNDNESS_PCT =
            new IntegerSetting("morphe_music_m3_navigation_bar_inner_roundness_pct", 28, false, Setting.parent(ENABLED));

    // Fallback track when no previously played song is stored
    static final String DEFAULT_FALLBACK_TITLE = "Ek Pal Ka Jeena";
    static final String DEFAULT_FALLBACK_ARTIST = "Lucky Ali";
    static final int DEFAULT_TONAL_CONTAINER = 0xFF2B2635;

    private static final String PREFS_LAST_TRACK = "morphe_m3_last_track";
    private static final String KEY_LAST_TITLE = "last_title";
    private static final String KEY_LAST_ARTIST = "last_artist";
    private static final String KEY_LAST_COLOR = "last_color";

    private static final String PREFS_HARMONY_BACKUP = "morphe_m3_harmony_backup";
    private static final String KEY_BACKUP_ACTIVE = "backup_active";

    static boolean prefEnabled = false;
    static boolean prefShowAlbumArt = true;
    static boolean prefShowWaveSeekbar = true;
    static boolean prefDynamicColor = true;
    static boolean prefAmbientMode = true;
    static boolean prefRotateSearch = true;
    static boolean prefInvertSearch = true;
    static boolean prefReplaceLibAction = true;
    static boolean prefHidePlaylistFab = true;
    static boolean prefWideSplitLayout = true;
    static String prefAutoHideMode = "BOTH";

    static int prefBarHeightDp = 58;
    static int prefMaxWideWidthDp = 365;
    static int prefBarOpacityPct = 45;
    static int prefSearchOpacityPct = 70;
    static int prefSearchScalePct = 135;
    static int prefSearchLobePermille = 30;
    static int prefSearchRotationSec = 50;
    static int prefBlurRadiusDp = 40;
    static int prefSearchBlurRadiusDp = 40;
    static int prefAmbientIntensityPct = 65;
    static int prefMiniArtRadiusDp = 8;
    static int prefBarOuterRoundnessPct = 100;
    static int prefBarInnerRoundnessPct = 28;

    private static boolean officialAvailabilityHooked = false;
    private static final Map<String, Setting<?>> MANAGED_OFFICIAL_SETTINGS = new HashMap<>();

    // Verified YouTube Music Resource IDs
    private static final int MINI_PLAYER_ID = ResourceUtils.getIdentifier(ResourceType.ID, "mini_player");
    private static final int MINI_METADATA_ID = ResourceUtils.getIdentifier(ResourceType.ID, "mini_player_metadata");
    private static final int MINI_VIEW_PAGER_CONTAINER_ID = ResourceUtils.getIdentifier(ResourceType.ID, "mini_player_view_pager_container");
    private static final int PLAYER_TOP_SECTION_ID = ResourceUtils.getIdentifier(ResourceType.ID, "player_top_section");
    private static final int PLAYER_BOTTOM_LAYER_ID = ResourceUtils.getIdentifier(ResourceType.ID, "player_page_bottom_layer");
    private static final int MINI_SPACER_ID = ResourceUtils.getIdentifier(ResourceType.ID, "mini_player_watch_fragment_spacer");
    private static final int PLAY_PAUSE_ID = ResourceUtils.getIdentifier(ResourceType.ID, "mini_player_play_pause_replay_button");
    private static final int PREV_BTN_ID = ResourceUtils.getIdentifier(ResourceType.ID, "mini_player_previous_button");
    private static final int NEXT_BTN_ID = ResourceUtils.getIdentifier(ResourceType.ID, "mini_player_next_button");
    private static final int MEDIA_ROUTE_CONTAINER_ID = ResourceUtils.getIdentifier(ResourceType.ID, "mini_player_media_route_container");
    private static final int TITLE_ID = ResourceUtils.getIdentifier(ResourceType.ID, "mini_player_title");
    private static final int SUBTITLE_ID = ResourceUtils.getIdentifier(ResourceType.ID, "mini_player_subtitle");
    private static final int PIVOT_BAR_ID = ResourceUtils.getIdentifier(ResourceType.ID, "pivot_bar");
    private static final int PLAYER_PAGE_ID = ResourceUtils.getIdentifier(ResourceType.ID, "player_page");
    private static final int WATCH_FRAGMENT_CONTAINER_ID = ResourceUtils.getIdentifier(ResourceType.ID, "watch_fragment_container");
    private static final int FAB_ID = ResourceUtils.getIdentifier(ResourceType.ID, "floating_action_button");
    private static final int OVERLAY_ELEMENTS_CONTAINER = ResourceUtils.getIdentifier(ResourceType.ID, "overlay_elements_container");
    private static final int TAB_BUTTON_ICON_ID = ResourceUtils.getIdentifier(ResourceType.ID, "icon");
    private static final int TAB_BUTTON_LABEL_ID = ResourceUtils.getIdentifier(ResourceType.ID, "text1");

    // Candidate native miniplayer progress bar / scrim / divider IDs across YT Music versions
    private static final int[] NATIVE_MINI_BAR_IDS = new int[]{
            ResourceUtils.getIdentifier(ResourceType.ID, "progress_bar"),
            ResourceUtils.getIdentifier(ResourceType.ID, "mini_player_progress_bar"),
            ResourceUtils.getIdentifier(ResourceType.ID, "player_progress_bar"),
            ResourceUtils.getIdentifier(ResourceType.ID, "mini_player_progress"),
            ResourceUtils.getIdentifier(ResourceType.ID, "mini_player_scrim"),
            ResourceUtils.getIdentifier(ResourceType.ID, "mini_player_divider")
    };

    // Geometry constants
    private static final int MARGIN_HORIZONTAL = Dim.dp(16);
    private static final int FLOATING_ROOM = Dim.dp10;
    private static final int MAX_SYSTEM_ROOM_OVERLAP = Dim.dp4;
    private static final float CONNECTED_GAP_DP = 3.5f;
    static final float INNER_CORNER_DP = 8f;
    private static final float SEARCH_FLOATING_GAP_DP = 14f;
    static final int WAVY_CIRCLE_LOBES = 12;
    static final int WAVY_CIRCLE_STEPS = 216;
    private static final int MAX_LIST_DEPTH = 12;
    private static final Rect EMPTY_CLIP = new Rect(0, 0, 0, 0);
    private static final ColorMatrix FROSTED_BLUR_MATRIX = createFrostedBlurMatrix();
    private static final Pattern TIME_TEXT_PATTERN = Pattern.compile("^\\d+:\\d{2}(?::\\d{2})?$");

    static final float SCROLL_TRIGGER_DP = 18f;
    private static final long SCROLL_ANIM_DURATION_MS = 260L;
    static final long SCROLL_COOLDOWN_MS = 180L;

    private static WeakReference<View> currentBrowseContentRef = new WeakReference<>(null);
    private static final Map<View, int[]> bottomRoom = new WeakHashMap<>();
    private static final Map<Class<?>, Boolean> listClasses = new WeakHashMap<>();

    private static WeakReference<ViewGroup> stockMiniplayerRef = new WeakReference<>(null);
    private static WeakReference<ViewGroup> watchWhileLayoutRef = new WeakReference<>(null);
    private static WeakReference<TextView> stockTitleRef = new WeakReference<>(null);
    private static WeakReference<TextView> stockSubtitleRef = new WeakReference<>(null);
    private static WeakReference<ImageView> stockPlayPauseRef = new WeakReference<>(null);
    private static WeakReference<M3NavigationViews.MiniWaveSeekBarView> waveSeekBarRef = new WeakReference<>(null);
    private static WeakReference<M3NavigationViews.MiniBlurBackdropView> miniBlurViewRef = new WeakReference<>(null);
    private static final Set<View> hiddenNativeFabs = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<View> hiddenNativeBars = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Map<Drawable, Integer> mutedMiniDrawables = new WeakHashMap<>();
    private static final Set<View> hiddenMiniOverlayViews = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<View> disabledMiniFadingEdgeViews = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<View> clippedMiniSwipeContainers = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<View> hiddenMiniSubtitles = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Rect tmpMiniClipRect = new Rect();

    private static WeakReference<ViewGroup> pivotBarRef = new WeakReference<>(null);
    private static WeakReference<View> playerPageRef = new WeakReference<>(null);
    static WeakReference<View> homeTabRef = new WeakReference<>(null);
    static WeakReference<View> searchTabRef = new WeakReference<>(null);
    static WeakReference<View> explicitSearchTabRef = new WeakReference<>(null);
    private static WeakReference<View> nativeToolbarSearchBtnRef = new WeakReference<>(null);
    static WeakReference<View> libraryTabRef = new WeakReference<>(null);
    static WeakReference<View> activeLibraryActionFabRef = new WeakReference<>(null);

    private static WeakReference<Drawable> homeIconDrawableRef = new WeakReference<>(null);
    private static WeakReference<Drawable> searchIconDrawableRef = new WeakReference<>(null);
    private static WeakReference<Drawable> libraryIconDrawableRef = new WeakReference<>(null);

    // Version-independent WatchWhileLayout collapse tracking + idempotent album art alignment, scaling & corner-clip state
    private static final M3NavigationViews.PlayerPageOutlineProvider playerOutlineProvider =
            new M3NavigationViews.PlayerPageOutlineProvider();
    private static final M3NavigationViews.PlayerPageOutlineProvider artOutlineProvider =
            new M3NavigationViews.PlayerPageOutlineProvider();
    private static boolean nativeMiniStyled = false;
    private static int origMiniHeight = -1;
    private static int origTopSectionHeight = -1;
    static boolean isForwardingMiniTouch = false;
    private static final int[] tmpTouchLoc = new int[2];
    private static WeakReference<View> activeMiniSwipeTargetRef = new WeakReference<>(null);
    private static float activeMiniSwipeBaseX = 0f;
    private static float activeMiniSwipeBaseY = 0f;
    private static WeakReference<ViewGroup> activeMiniDragWwlRef = new WeakReference<>(null);
    private static float activeMiniDragAnchorX = 0f;
    private static float activeMiniDragAnchorY = 0f;
    private static int activeMiniDragStartPageTop = Integer.MIN_VALUE;
    private static float restingCollapsedTop = -1f;
    private static int lastCollapsedTrackOverlayH = -1;
    private static int lastCollapsedTrackPivotTop = -1;
    private static int lastCollapsedTrackMiniH = -1;
    private static int lastObservedPageTop = Integer.MIN_VALUE;
    private static long pageTopStableSinceMs = 0L;
    private static int pageTopStableFrames = 0;
    private static long lastSettleScheduleMs = 0L;
    private static final Runnable SETTLE_CHECK_RUNNABLE = M3NavigationFilter::runSettleCheck;
    private static float lastRawArtTx = Float.NaN;
    private static float lastRawArtTy = Float.NaN;
    private static float lastSetArtTx = Float.NaN;
    private static float lastSetArtTy = Float.NaN;
    private static float stockRestArtTx = 0f;
    private static float stockRestArtTy = 0f;
    private static float stockRestArtScale = 1f;
    private static boolean hasStockRestArt = false;
    private static float lastRawArtScale = 1f;
    private static float lastSetArtScale = Float.NaN;
    @Nullable private static ViewOutlineProvider origArtOutlineProvider = null;
    private static boolean origArtClipToOutline = false;
    private static WeakReference<View> origArtOutlineTargetRef = new WeakReference<>(null);

    // Official ChangeMiniplayerColorPatch + Lyrics reflection hooks (safe if official patch absent)
    @Nullable private static Field lastMiniplayerColorField;
    private static boolean colorFieldChecked = false;
    @Nullable private static Method lyricsGetInstanceMethod;
    @Nullable private static Method lyricsGetCurrentTrackMethod;
    @Nullable private static Method trackTitleMethod;
    @Nullable private static Method trackArtistMethod;
    @Nullable private static Field miniLyricsRawTitleField;
    @Nullable private static Field miniLyricsRawArtistField;
    @Nullable private static Field miniLyricsMirroredField;
    private static boolean lyricsReflectChecked = false;

    // Cached dynamic color & persisted last-played track
    private static int cachedNowPlayingColor = DEFAULT_TONAL_CONTAINER;
    private static boolean hasValidDynamicColor = false;
    private static boolean lastTrackLoaded = false;
    private static String persistedLastTitle = DEFAULT_FALLBACK_TITLE;
    private static String persistedLastArtist = DEFAULT_FALLBACK_ARTIST;
    private static int persistedLastColor = DEFAULT_TONAL_CONTAINER;
    static String lastSampledTrackKey = "";

    private static float cachedTrackProgress = 0f;
    private static boolean waitingForNewTrackZero = false;
    static long newTrackStartTimeMs = 0L;
    private static int lastParsedElapsedSec = -1;
    private static int lastParsedTotalSec = -1;
    private static long lastElapsedTickTimeMs = 0L;

    static final int BLUR_DOWNSCALE = 6;
    private static final long BLUR_ACTIVE_INTERVAL_MS = 50L;
    private static final long BLUR_IDLE_REFRESH_MS = 800L;
    private static final long SCROLL_SETTLE_MS = 280L;
    private static final long FAB_SCAN_INTERVAL_MS = 320L;
    private static final long RESIDUE_SCAN_INTERVAL_MS = 500L;
    private static final long SWIPE_CLEAN_INTERVAL_MS = 320L;
    private static final long COLOR_WALK_INTERVAL_MS = 400L;
    private static final long PIVOT_SCAN_INTERVAL_MS = 400L;
    private static final long PROGRESS_BAR_SCAN_INTERVAL_MS = 500L;
    private static final long LIST_PAD_SCAN_INTERVAL_MS = 240L;
    private static final Typeface MEDIUM_TYPEFACE = Typeface.create("sans-serif-medium", Typeface.NORMAL);

    private static final Set<View> hookedDecorViews =
            Collections.newSetFromMap(new WeakHashMap<>());
    private static WeakReference<TextView> styledTitleTvRef = new WeakReference<>(null);
    private static WeakReference<TextView> styledSubtitleTvRef = new WeakReference<>(null);
    private static WeakReference<ImageView> lastTintedPlayBtnRef = new WeakReference<>(null);
    private static int lastPlayBtnTintColor = 0;
    private static WeakReference<ProgressBar> cachedProgressBarRef = new WeakReference<>(null);
    private static WeakReference<Drawable> cachedLibActionIconRef = new WeakReference<>(null);
    private static int lastPlayerOutlineL = Integer.MIN_VALUE, lastPlayerOutlineR, lastPlayerOutlineB;
    private static float lastPlayerOutlineCorner = -1f;
    private static int lastArtOutlineL = Integer.MIN_VALUE, lastArtOutlineT, lastArtOutlineR, lastArtOutlineB;
    private static float lastArtOutlineCorner = -1f;

    static WeakReference<M3NavigationViews.M3NavCapsulesView> overlayViewRef = new WeakReference<>(null);
    @Nullable private static RenderNode sharedBackdropSourceNode = null;
    @Nullable static RenderNode sharedBackdropBlurNode = null;
    @Nullable private static RenderNode searchBackdropBlurNode = null;
    private static int lastConfiguredBlurDp = -1;
    private static int lastConfiguredSearchBlurDp = -1;
    static int sharedBlurTopY = 0;
    private static boolean backdropBlurDirty = true;
    private static long lastBlurRecordMs = 0L;
    private static float lastBlurCollapseRatio = -1f;
    private static float lastBlurScrollHide = -1f;
    private static int lastBlurTopEdgePx = -1;
    private static long lastFabScanMs = 0L;
    private static boolean lastFabScanLibSelected = false;
    private static long lastResidueScanMs = 0L;
    private static long lastSwipeCleanMs = 0L;
    private static long lastColorHierarchyScanMs = 0L;
    private static long lastPivotScanMs = 0L;
    private static long lastProgressBarScanMs = 0L;
    private static long lastListPadScanMs = 0L;
    @Nullable private static Runnable pendingListPadTask = null;

    static long lastScrollActivityMs = 0L;
    static boolean isTouchDown = false;
    static boolean isScrollHidden = false;
    private static float scrollHideProgress = 0f;
    private static ValueAnimator activeScrollAnimator;
    static long lastScrollToggleTimeMs = 0L;
    private static boolean isRecordingBlur = false;

    private static final int[] tmpLoc = new int[2];
    private static final int[] tmpLoc2 = new int[2];
    private static final PathInterpolator EXPRESSIVE_INTERPOLATOR =
            new PathInterpolator(0.2f, 0f, 0f, 1f);

    private static final String OFFICIAL_SETTINGS_CLASS =
            "app.morphe.extension.music.settings.Settings";
    private static final String OFFICIAL_CHANGE_MINIPLAYER_COLOR_CLASS =
            "app.morphe.extension.music.patches.ChangeMiniplayerColorPatch";

    private static boolean officialSettingsResolved = false;
    @Nullable private static Class<?> officialSettingsClass;
    @Nullable private static BooleanSetting optMiniplayerNextButton;
    @Nullable private static BooleanSetting optMiniplayerPreviousButton;
    @Nullable private static BooleanSetting optChangeMiniplayerColor;
    @Nullable private static BooleanSetting optChangeNavigationBarColor;
    @Nullable private static BooleanSetting optHideNavigationBar;
    @Nullable private static BooleanSetting optHideNavigationBarHomeButton;
    @Nullable private static BooleanSetting optHideNavigationBarSamplesButton;
    @Nullable private static BooleanSetting optHideNavigationBarExploreButton;
    @Nullable private static BooleanSetting optHideNavigationBarLibraryButton;
    @Nullable private static BooleanSetting optHideNavigationBarUpgradeButton;
    @Nullable private static BooleanSetting optHideNavigationBarLabel;
    @Nullable private static BooleanSetting optMiniplayerGlass;
    @Nullable private static BooleanSetting optNavigationBarGlass;

    static {
        prefEnabled = ENABLED.get();
        if (prefEnabled) {
            initSettings(null);
        }
    }

    private M3NavigationFilter() {}

    private static ColorMatrix createFrostedBlurMatrix() {
        ColorMatrix colors = new ColorMatrix();
        colors.setSaturation(1.45f);
        final float brightness = 12f;
        colors.postConcat(new ColorMatrix(new float[]{
                1, 0, 0, 0, brightness,
                0, 1, 0, 0, brightness,
                0, 0, 1, 0, brightness,
                0, 0, 0, 1, 0
        }));
        return colors;
    }

    static void initSettings() {
        initSettings(null);
    }

    static void initSettings(@Nullable Context context) {
        syncFromSettings(context);
        if (prefEnabled) {
            hookOfficialSettingsAvailability();
            ensureLastTrackLoaded(context);
        }
    }

    static void syncFromSettings() {
        syncFromSettings(null);
    }

    static void syncFromSettings(@Nullable Context context) {
        prefEnabled = ENABLED.get();
        prefShowAlbumArt = SHOW_ALBUM_ART.get();
        prefShowWaveSeekbar = SHOW_WAVE_SEEKBAR.get();
        prefDynamicColor = DYNAMIC_COLOR.get();
        prefAmbientMode = AMBIENT_MODE.get();
        prefRotateSearch = ROTATE_SEARCH.get();
        prefInvertSearch = INVERT_SEARCH.get();
        prefReplaceLibAction = REPLACE_LIB_ACTION.get();
        prefHidePlaylistFab = HIDE_PLAYLIST_FAB.get();
        prefWideSplitLayout = WIDE_SPLIT_LAYOUT.get();
        prefAutoHideMode = AUTO_HIDE_MODE.get();

        prefBarHeightDp = BAR_HEIGHT_DP.get();
        prefMaxWideWidthDp = MAX_WIDE_WIDTH_DP.get();
        prefBarOpacityPct = BAR_OPACITY_PCT.get();
        prefSearchOpacityPct = SEARCH_OPACITY_PCT.get();
        prefSearchScalePct = SEARCH_SCALE_PCT.get();
        prefSearchLobePermille = SEARCH_LOBE_PERMILLE.get();
        prefSearchRotationSec = SEARCH_ROTATION_SEC.get();
        prefBlurRadiusDp = BLUR_RADIUS_DP.get();
        prefSearchBlurRadiusDp = SEARCH_BLUR_RADIUS_DP.get();
        prefAmbientIntensityPct = AMBIENT_INTENSITY_PCT.get();
        prefMiniArtRadiusDp = MINI_ART_RADIUS_DP.get();
        prefBarOuterRoundnessPct = BAR_OUTER_ROUNDNESS_PCT.get();
        prefBarInnerRoundnessPct = BAR_INNER_ROUNDNESS_PCT.get();

        backdropBlurDirty = true;
        resetCollapsedTracking();
        M3NavigationViews.M3NavCapsulesView liveOverlay = overlayViewRef.get();
        if (liveOverlay != null) {
            liveOverlay.invalidate();
        }
        M3NavigationViews.MiniBlurBackdropView liveMiniBlur = miniBlurViewRef.get();
        if (liveMiniBlur != null) {
            liveMiniBlur.invalidate();
        }

        M3NowPlayingAmbientController.onSettingsSynced(prefAmbientMode, prefAmbientIntensityPct);

        if (prefEnabled) {
            enforceOfficialHarmonySettings(context, false);
        }
    }

    private static boolean syncingOfficialHarmony = false;

    /**
     * Called when the native Morphe BooleanSettingPreference for ENABLED changes.
     * Backs up official Morphe settings when turning ON, and restores them when turning OFF.
     */
    static void onMasterSettingChanged(@Nullable Context context) {
        if (syncingOfficialHarmony) {
            return;
        }
        syncingOfficialHarmony = true;
        try {
            final boolean enabled = ENABLED.get();
            prefEnabled = enabled;
            if (enabled) {
                hookOfficialSettingsAvailability();
                enforceOfficialHarmonySettings(context, true);
            } else {
                restoreOfficialHarmonySettings(context);
            }
            syncFromSettings(context);
        } finally {
            syncingOfficialHarmony = false;
        }
    }

    /**
     * Called when the native Morphe BooleanSettingPreference for DYNAMIC_COLOR changes.
     */
    static void onDynamicColorSettingChanged(@Nullable Context context) {
        final boolean enabled = DYNAMIC_COLOR.get();
        prefDynamicColor = enabled;
        if (prefEnabled && !syncingOfficialHarmony) {
            syncingOfficialHarmony = true;
            try {
                ensureOfficialSettingsResolved();
                saveIfDifferent(optChangeMiniplayerColor, enabled);
            } catch (Throwable ex) {
                Logger.printException(() -> "onDynamicColorSettingChanged failure", ex);
            } finally {
                syncingOfficialHarmony = false;
            }
        }
        syncFromSettings(context);
    }

    /**
     * Legacy programmatic setter kept for compatibility.
     */
    static void setM3Enabled(@Nullable Context context, boolean enable) {
        ENABLED.save(enable);
        onMasterSettingChanged(context);
    }

    /**
     * Legacy programmatic setter kept for compatibility.
     */
    static void onDynamicColorToggled(@Nullable Context context, boolean enabled) {
        DYNAMIC_COLOR.save(enabled);
        onDynamicColorSettingChanged(context);
    }

    /**
     * Resolves official Morphe Settings fields once via reflection so version changes
     * (e.g. removed/renamed/retyped fields in Morphe Patches dev builds) never throw NoSuchFieldError.
     */
    private static void ensureOfficialSettingsResolved() {
        if (officialSettingsResolved) return;
        officialSettingsResolved = true;
        try {
            officialSettingsClass = Class.forName(OFFICIAL_SETTINGS_CLASS);
        } catch (ClassNotFoundException ex) {
            Logger.printDebug(() -> "Official Morphe Settings class not present: " + OFFICIAL_SETTINGS_CLASS);
            return;
        } catch (Throwable ex) {
            Logger.printException(() -> "Failed resolving official Morphe Settings class", ex);
            return;
        }

        optMiniplayerNextButton = getOptionalBooleanSetting("MINIPLAYER_NEXT_BUTTON");
        optMiniplayerPreviousButton = getOptionalBooleanSetting("MINIPLAYER_PREVIOUS_BUTTON");
        optChangeMiniplayerColor = getOptionalBooleanSetting("CHANGE_MINIPLAYER_COLOR");
        optChangeNavigationBarColor = getOptionalBooleanSetting("CHANGE_NAVIGATION_BAR_COLOR");
        optHideNavigationBar = getOptionalBooleanSetting("HIDE_NAVIGATION_BAR");
        optHideNavigationBarHomeButton = getOptionalBooleanSetting("HIDE_NAVIGATION_BAR_HOME_BUTTON");
        optHideNavigationBarSamplesButton = getOptionalBooleanSetting("HIDE_NAVIGATION_BAR_SAMPLES_BUTTON");
        optHideNavigationBarExploreButton = getOptionalBooleanSetting("HIDE_NAVIGATION_BAR_EXPLORE_BUTTON");
        optHideNavigationBarLibraryButton = getOptionalBooleanSetting("HIDE_NAVIGATION_BAR_LIBRARY_BUTTON");
        optHideNavigationBarUpgradeButton = getOptionalBooleanSetting("HIDE_NAVIGATION_BAR_UPGRADE_BUTTON");
        optHideNavigationBarLabel = getOptionalBooleanSetting("HIDE_NAVIGATION_BAR_LABEL");
        optMiniplayerGlass = getOptionalBooleanSetting("MINIPLAYER_GLASS");
        optNavigationBarGlass = getOptionalBooleanSetting("NAVIGATION_BAR_GLASS");
    }

    @Nullable
    private static Setting<?> getOptionalSetting(String fieldName) {
        Class<?> cls = officialSettingsClass;
        if (cls == null) return null;
        try {
            Field f = cls.getField(fieldName);
            Object val = f.get(null);
            if (val instanceof Setting<?> s) return s;
        } catch (NoSuchFieldException ex) {
            Logger.printDebug(() -> "Optional setting not present in this Morphe version: " + fieldName);
        } catch (Throwable ex) {
            Logger.printException(() -> "getOptionalSetting failure for " + fieldName, ex);
        }
        return null;
    }

    @Nullable
    private static BooleanSetting getOptionalBooleanSetting(String fieldName) {
        Setting<?> s = getOptionalSetting(fieldName);
        return (s instanceof BooleanSetting bs) ? bs : null;
    }

    private static boolean isOfficialBooleanEnabled(@Nullable BooleanSetting setting) {
        if (setting == null) return false;
        try {
            return setting.get();
        } catch (Throwable ex) {
            Logger.printException(() -> "Failed reading official setting " + setting.key, ex);
            return false;
        }
    }

    private static boolean isOfficialNavBarHidden() {
        ensureOfficialSettingsResolved();
        return isOfficialBooleanEnabled(optHideNavigationBar);
    }

    private static void backupBooleanSetting(SharedPreferences.Editor editor, @Nullable BooleanSetting setting) {
        if (setting != null) {
            editor.putBoolean(setting.key, setting.get());
        }
    }

    /**
     * Hooks Morphe's official Setting availability rules so conflicting official toggles
     * are automatically greyed out across all Morphe Settings screens while M3 Redesign is ON.
     */
    static void hookOfficialSettingsAvailability() {
        if (officialAvailabilityHooked) return;
        officialAvailabilityHooked = true;
        try {
            ensureOfficialSettingsResolved();
            Setting<?>[] conflicting = new Setting<?>[]{
                    optMiniplayerNextButton,
                    optMiniplayerPreviousButton,
                    getOptionalSetting("CHANGE_MINIPLAYER_COLOR"),
                    optChangeNavigationBarColor,
                    optMiniplayerGlass,
                    getOptionalSetting("MINIPLAYER_GLASS_OPACITY"),
                    getOptionalSetting("MINIPLAYER_GLASS_BLUR"),
                    getOptionalSetting("MINIPLAYER_GLASS_RIM"),
                    getOptionalSetting("MINIPLAYER_GLASS_LIGHT"),
                    getOptionalSetting("MINIPLAYER_GLASS_ALBUM_TINT"),
                    getOptionalSetting("MINIPLAYER_GLASS_SPINNING_ARTWORK"),
                    getOptionalSetting("MINIPLAYER_GLASS_HIDE_PROGRESS_BAR"),
                    getOptionalSetting("MINIPLAYER_GLASS_CORNER_RADIUS"),
                    getOptionalSetting("MINIPLAYER_GLASS_ARTWORK_PADDING"),
                    optNavigationBarGlass,
                    getOptionalSetting("NAVIGATION_BAR_GLASS_OPACITY"),
                    getOptionalSetting("NAVIGATION_BAR_GLASS_BLUR"),
                    getOptionalSetting("NAVIGATION_BAR_GLASS_RIM"),
                    getOptionalSetting("NAVIGATION_BAR_GLASS_LIGHT"),
                    getOptionalSetting("NAVIGATION_BAR_GLASS_ALBUM_TINT"),
                    getOptionalSetting("NAVIGATION_BAR_GLASS_HIDE_INDICATOR"),
                    getOptionalSetting("NAVIGATION_BAR_GLASS_HEIGHT"),
                    getOptionalSetting("NAVIGATION_BAR_GLASS_WIDTH"),
                    getOptionalSetting("NAVIGATION_BAR_GLASS_BUTTON_SPACING"),
                    optHideNavigationBar,
                    optHideNavigationBarHomeButton,
                    optHideNavigationBarSamplesButton,
                    optHideNavigationBarExploreButton,
                    optHideNavigationBarLibraryButton,
                    optHideNavigationBarUpgradeButton,
                    optHideNavigationBarLabel
            };

            Field availabilityField = null;
            for (Field f : Setting.class.getDeclaredFields()) {
                if (Setting.Availability.class.isAssignableFrom(f.getType())) {
                    availabilityField = f;
                    break;
                }
            }
            if (availabilityField != null) {
                availabilityField.setAccessible(true);
            }

            Setting.Availability notM3 = Setting.parentNot(ENABLED);
            for (Setting<?> s : conflicting) {
                if (s == null) continue;
                MANAGED_OFFICIAL_SETTINGS.put(s.key, s);
                if (availabilityField != null) {
                    try {
                        Setting.Availability existing = (Setting.Availability) availabilityField.get(s);
                        Setting.Availability combined = (existing != null)
                                ? Setting.parentsAll(existing, notM3)
                                : notM3;
                        availabilityField.set(s, combined);
                    } catch (Throwable ex) {
                        Logger.printException(() -> "Failed updating availability for " + s.key, ex);
                    }
                }
            }
        } catch (Throwable ex) {
            Logger.printException(() -> "hookOfficialSettingsAvailability failure", ex);
        }
    }

    /**
     * Walks the live Morphe PreferenceScreen so official preferences immediately reflect
     * their synced checked state and greyed-out availability without waiting for a restart.
     */
    static void syncOfficialPreferencesUi(@Nullable PreferenceGroup group) {
        if (group == null) return;
        if (!ENABLED.get() && !officialAvailabilityHooked) return;
        hookOfficialSettingsAvailability();
        for (int i = 0, count = group.getPreferenceCount(); i < count; i++) {
            Preference pref = group.getPreference(i);
            if (pref == null) continue;
            String key = pref.getKey();
            if (key != null && MANAGED_OFFICIAL_SETTINGS.containsKey(key)) {
                Setting<?> setting = MANAGED_OFFICIAL_SETTINGS.get(key);
                if (setting != null) {
                    if (pref instanceof TwoStatePreference tsp && setting instanceof BooleanSetting bs) {
                        boolean val = bs.get();
                        if (tsp.isChecked() != val) {
                            tsp.setChecked(val);
                        }
                    }
                    boolean available = !ENABLED.get() && setting.isAvailable();
                    pref.setEnabled(available);
                }
            }
            if (pref instanceof PreferenceGroup childGroup) {
                syncOfficialPreferencesUi(childGroup);
            }
        }
    }

    @Nullable
    private static Context resolveAppContext(@Nullable Context preferred) {
        if (preferred != null) return preferred.getApplicationContext();
        try {
            return Utils.getContext();
        } catch (Exception ex) {
            Logger.printException(() -> "resolveAppContext failure", ex);
            return null;
        }
    }

    private static void enforceOfficialHarmonySettings(@Nullable Context rawContext, boolean createBackupIfNeeded) {
        try {
            ensureOfficialSettingsResolved();
            Context ctx = resolveAppContext(rawContext);
            if (createBackupIfNeeded && ctx != null) {
                SharedPreferences sp = ctx.getSharedPreferences(PREFS_HARMONY_BACKUP, Context.MODE_PRIVATE);
                if (!sp.getBoolean(KEY_BACKUP_ACTIVE, false)) {
                    SharedPreferences.Editor editor = sp.edit().putBoolean(KEY_BACKUP_ACTIVE, true);
                    backupBooleanSetting(editor, optMiniplayerNextButton);
                    backupBooleanSetting(editor, optMiniplayerPreviousButton);
                    backupBooleanSetting(editor, optChangeMiniplayerColor);
                    backupBooleanSetting(editor, optChangeNavigationBarColor);
                    backupBooleanSetting(editor, optHideNavigationBar);
                    backupBooleanSetting(editor, optHideNavigationBarHomeButton);
                    backupBooleanSetting(editor, optHideNavigationBarSamplesButton);
                    backupBooleanSetting(editor, optHideNavigationBarExploreButton);
                    backupBooleanSetting(editor, optHideNavigationBarLibraryButton);
                    backupBooleanSetting(editor, optHideNavigationBarUpgradeButton);
                    backupBooleanSetting(editor, optHideNavigationBarLabel);
                    backupBooleanSetting(editor, optNavigationBarGlass);
                    backupBooleanSetting(editor, optMiniplayerGlass);
                    editor.apply();
                }
            }

            // Disable Morphe v2.5.0 Glass Miniplayer & Glass Nav Bar first so they never double-blur or fight M3
            saveIfDifferent(optMiniplayerGlass, false);
            saveIfDifferent(optNavigationBarGlass, false);
            // Use official MiniplayerPreviousNextButtonsPatch to hide Next & Previous buttons
            saveIfDifferent(optMiniplayerNextButton, false);
            saveIfDifferent(optMiniplayerPreviousButton, false);
            // Sync official ChangeMiniplayerColorPatch with M3 Dynamic Color (if present as BooleanSetting)
            saveIfDifferent(optChangeMiniplayerColor, prefDynamicColor);
            saveIfDifferent(optChangeNavigationBarColor, false);
            // Disable conflicting official navigation bar modes
            saveIfDifferent(optHideNavigationBar, false);
            saveIfDifferent(optHideNavigationBarHomeButton, false);
            saveIfDifferent(optHideNavigationBarLibraryButton, false);
            saveIfDifferent(optHideNavigationBarSamplesButton, true);
            saveIfDifferent(optHideNavigationBarExploreButton, true);
            saveIfDifferent(optHideNavigationBarUpgradeButton, true);
        } catch (Throwable ex) {
            Logger.printException(() -> "enforceOfficialHarmonySettings failure", ex);
        }
    }

    private static void restoreOfficialHarmonySettings(@Nullable Context rawContext) {
        try {
            ensureOfficialSettingsResolved();
            Context ctx = resolveAppContext(rawContext);
            if (ctx == null) return;
            SharedPreferences sp = ctx.getSharedPreferences(PREFS_HARMONY_BACKUP, Context.MODE_PRIVATE);
            if (!sp.getBoolean(KEY_BACKUP_ACTIVE, false)) return;

            BooleanSetting[] backedUp = new BooleanSetting[]{
                    optMiniplayerNextButton,
                    optMiniplayerPreviousButton,
                    optChangeMiniplayerColor,
                    optChangeNavigationBarColor,
                    optMiniplayerGlass,
                    optNavigationBarGlass,
                    optHideNavigationBar,
                    optHideNavigationBarHomeButton,
                    optHideNavigationBarSamplesButton,
                    optHideNavigationBarExploreButton,
                    optHideNavigationBarLibraryButton,
                    optHideNavigationBarUpgradeButton,
                    optHideNavigationBarLabel
            };
            for (BooleanSetting s : backedUp) {
                if (s != null && sp.contains(s.key)) {
                    saveIfDifferent(s, sp.getBoolean(s.key, s.defaultValue));
                }
            }
            sp.edit().putBoolean(KEY_BACKUP_ACTIVE, false).apply();
        } catch (Throwable ex) {
            Logger.printException(() -> "restoreOfficialHarmonySettings failure", ex);
        }
    }

    private static void saveIfDifferent(@Nullable BooleanSetting setting, boolean value) {
        if (setting == null) return;
        try {
            if (setting.get() != value) {
                setting.save(value);
            }
        } catch (Throwable ex) {
            Logger.printException(() -> "saveIfDifferent failure for " + setting.key, ex);
        }
    }

    static void resetAllSettingsToDefaults(@Nullable Context context) {
        boolean wasEnabled = ENABLED.get();
        ENABLED.resetToDefault();
        SHOW_ALBUM_ART.resetToDefault();
        SHOW_WAVE_SEEKBAR.resetToDefault();
        DYNAMIC_COLOR.resetToDefault();
        AMBIENT_MODE.resetToDefault();
        ROTATE_SEARCH.resetToDefault();
        INVERT_SEARCH.resetToDefault();
        REPLACE_LIB_ACTION.resetToDefault();
        HIDE_PLAYLIST_FAB.resetToDefault();
        WIDE_SPLIT_LAYOUT.resetToDefault();
        AUTO_HIDE_MODE.resetToDefault();
        BAR_HEIGHT_DP.resetToDefault();
        MAX_WIDE_WIDTH_DP.resetToDefault();
        BAR_OPACITY_PCT.resetToDefault();
        SEARCH_OPACITY_PCT.resetToDefault();
        SEARCH_SCALE_PCT.resetToDefault();
        SEARCH_LOBE_PERMILLE.resetToDefault();
        SEARCH_ROTATION_SEC.resetToDefault();
        BLUR_RADIUS_DP.resetToDefault();
        SEARCH_BLUR_RADIUS_DP.resetToDefault();
        AMBIENT_INTENSITY_PCT.resetToDefault();
        MINI_ART_RADIUS_DP.resetToDefault();
        BAR_OUTER_ROUNDNESS_PCT.resetToDefault();
        BAR_INNER_ROUNDNESS_PCT.resetToDefault();
        if (wasEnabled && !ENABLED.get()) {
            restoreOfficialHarmonySettings(context);
        }
        syncFromSettings(context);
    }

    static void promptRestart(Context rawContext) {
        try {
            // Use Morphe v2.5.0's native deferred restart flow inside Settings so changing multiple
            // options does not spam a blocking dialog on every tap, and prompts once on exit.
            if (AbstractPreferenceFragment.instance.get() != null) {
                AbstractPreferenceFragment.setRestartNeeded();
                return;
            }
        } catch (Exception ex) {
            Logger.printException(() -> "Deferred restart request failure", ex);
        }

        Activity activity = resolveActivity(rawContext);
        if (activity == null) activity = Utils.getActivity();
        Context context = (activity != null) ? activity : rawContext;
        if (context == null) return;

        new CustomDialog.Builder(context)
                .setTitle("Restart required")
                .setMessage("Restart the app for this change to take effect.")
                .setOkButton("Restart", () -> restartApp(context))
                .setCancelButton()
                .show();
    }

    private static void restartApp(Context context) {
        try {
            Intent intent = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
            if (intent != null && intent.getComponent() != null) {
                Intent restartIntent = Intent.makeRestartActivityTask(intent.getComponent());
                context.startActivity(restartIntent);
                Runtime.getRuntime().exit(0);
            }
        } catch (Exception ex) {
            Logger.printException(() -> "restartApp failure", ex);
        }
    }

    static float resolveBarOuterCornerPx(float pillHeightPx) {
        float pct = Math.max(0, Math.min(100, prefBarOuterRoundnessPct)) / 100f;
        return Math.max(0f, pillHeightPx * 0.5f * pct);
    }

    static float resolveBarInnerCornerPx(float pillHeightPx) {
        float pct = Math.max(0, Math.min(100, prefBarInnerRoundnessPct)) / 100f;
        return Math.max(0f, pillHeightPx * 0.5f * pct);
    }

    // Keep native full-width miniplayer layout when enabled so capsule clipping is exact
    public static boolean useFloatingMiniplayer(boolean original) {
        return !prefEnabled && original;
    }

    public static int getContentHeight(View content, int height) {
        if (!prefEnabled || content == null) return height;
        try {
            initSettings(content.getContext());
            if (!prefEnabled || isOfficialNavBarHidden()) return height;

            if (currentBrowseContentRef.get() != content) {
                currentBrowseContentRef = new WeakReference<>(content);
                watchContentForListPadding(content);
            }

            final int room = getContentRoom(content);
            if (room <= 0 || isKeyboardShown(content)) return height;
            return height + room;
        } catch (Exception ex) {
            Logger.printException(() -> "M3NavigationFilter.getContentHeight failure", ex);
            return height;
        }
    }

    private static int getContentRoom(@Nullable View content) {
        View pivotBar = pivotBarRef.get();
        if (pivotBar == null && content != null && PIVOT_BAR_ID != 0) {
            View found = content.getRootView().findViewById(PIVOT_BAR_ID);
            if (found instanceof ViewGroup vg) {
                pivotBarRef = new WeakReference<>(vg);
                pivotBar = vg;
            }
        }
        if (pivotBar == null) return Dim.dp(prefBarHeightDp + 16);
        int measured = pivotBar.getMeasuredHeight();
        return measured > 0 ? measured : Dim.dp(prefBarHeightDp + 16);
    }

    private static boolean isKeyboardShown(View view) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return false;
        WindowInsets insets = view.getRootWindowInsets();
        return insets != null && insets.isVisible(WindowInsets.Type.ime());
    }

    private static void watchContentForListPadding(View content) {
        if (!(content instanceof ViewGroup group)) return;
        content.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                try {
                    if (currentBrowseContentRef.get() != content) {
                        content.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                        return;
                    }
                    if (!prefEnabled || isOfficialNavBarHidden()) return;
                    long now = SystemClock.uptimeMillis();
                    boolean scrolling = (now - lastScrollActivityMs) < SCROLL_SETTLE_MS;
                    if (scrolling || (now - lastListPadScanMs) < LIST_PAD_SCAN_INTERVAL_MS) {
                        scheduleDeferredListPadding(content, group);
                        return;
                    }
                    lastListPadScanMs = now;
                    final int room = isKeyboardShown(content) ? 0 : getContentRoom(content);
                    updateListPaddingRecursive(group, group, room, 0);
                } catch (Exception ex) {
                    Logger.printException(() -> "watchContentForListPadding failure", ex);
                }
            }
        });
    }

    private static void scheduleDeferredListPadding(View content, ViewGroup group) {
        if (pendingListPadTask != null) {
            content.removeCallbacks(pendingListPadTask);
        }
        pendingListPadTask = () -> {
            pendingListPadTask = null;
            try {
                if (currentBrowseContentRef.get() != content || !content.isAttachedToWindow()) return;
                if (!prefEnabled || isOfficialNavBarHidden()) return;
                long now = SystemClock.uptimeMillis();
                if ((now - lastScrollActivityMs) < SCROLL_SETTLE_MS) {
                    scheduleDeferredListPadding(content, group);
                    return;
                }
                lastListPadScanMs = now;
                final int room = isKeyboardShown(content) ? 0 : getContentRoom(content);
                updateListPaddingRecursive(group, group, room, 0);
            } catch (Exception ex) {
                Logger.printException(() -> "scheduleDeferredListPadding failure", ex);
            }
        };
        content.postDelayed(pendingListPadTask, 200L);
    }

    private static boolean isRecyclerView(View view) {
        Class<?> viewClass = view.getClass();
        Boolean list = listClasses.get(viewClass);
        if (list == null) {
            list = false;
            for (Class<?> type = viewClass; type != null && type != View.class; type = type.getSuperclass()) {
                if (type.getSimpleName().equals("RecyclerView")) {
                    list = true;
                    break;
                }
            }
            listClasses.put(viewClass, list);
        }
        return list;
    }

    private static void updateListPaddingRecursive(ViewGroup content, View view, int room, int depth) {
        if (view.getVisibility() == View.GONE) return;
        final int id = view.getId();
        if (id != View.NO_ID && (id == FAB_ID || id == OVERLAY_ELEMENTS_CONTAINER)) return;

        if (view != content && isRecyclerView(view)) {
            final boolean atBottom = getBottomInAncestor(view, content) >= content.getHeight() - Dim.dp2
                    && view.getHeight() > content.getHeight() / 3;
            ViewGroup list = (ViewGroup) view;
            View first = list.getChildCount() > 0 ? list.getChildAt(0) : null;
            final boolean pager = first != null && first.getHeight() >= view.getHeight() * 9 / 10;
            setBottomRoomPadding(view, room, atBottom && !pager && !list.getClipToPadding());
            if (!pager || depth >= MAX_LIST_DEPTH) return;
        }
        if (depth >= MAX_LIST_DEPTH || !(view instanceof ViewGroup group)) return;
        for (int i = 0, count = group.getChildCount(); i < count; i++) {
            updateListPaddingRecursive(content, group.getChildAt(i), room, depth + 1);
        }
    }

    private static void setBottomRoomPadding(View view, int room, boolean applies) {
        final int current = view.getPaddingBottom();
        int[] state = bottomRoom.get(view);
        if (state == null) {
            if (!applies || room <= 0) return;
            state = new int[]{current, current};
            bottomRoom.put(view, state);
        } else if (current != state[1]) {
            state[0] = current;
        }
        final int target = state[0] + (applies ? room : 0);
        state[1] = target;
        if (current != target) {
            view.setPadding(view.getPaddingLeft(), view.getPaddingTop(), view.getPaddingRight(), target);
        }
    }

    private static int getBottomInAncestor(View view, View ancestor) {
        int top = 0;
        View current = view;
        while (current != ancestor) {
            top += current.getTop();
            ViewParent parent = current.getParent();
            if (!(parent instanceof View parentView)) break;
            current = parentView;
        }
        return top + view.getHeight();
    }

    public static void onMiniPlayerCreated(View parentView) {
        if (!prefEnabled || parentView == null) return;
        try {
            initSettings(parentView.getContext());
            if (!prefEnabled) return;

            Activity activity = resolveActivity(parentView.getContext());
            if (activity == null) return;

            ViewGroup miniPlayer = null;
            if (MINI_PLAYER_ID != 0) {
                View found = parentView.findViewById(MINI_PLAYER_ID);
                if (found instanceof ViewGroup vg) miniPlayer = vg;
            }
            if (miniPlayer == null && parentView instanceof ViewGroup vg) miniPlayer = vg;
            if (miniPlayer == null) return;

            bindStockMiniplayerViews(miniPlayer);
            installOverlayAndListeners(activity);
            ViewGroup attachedMiniPlayer = miniPlayer;
            Logger.printDebug(() -> "M3Navigation attached miniPlayer=" + attachedMiniPlayer.getClass().getSimpleName()
                    + " ambient=" + prefAmbientMode + " intensity=" + prefAmbientIntensityPct);
        } catch (Exception ex) {
            Logger.printException(() -> "onMiniPlayerCreated failure", ex);
        }
    }

    private static void runSettleCheck() {
        lastSettleScheduleMs = 0L;
        View pp = playerPageRef.get();
        if (pp != null && pp.isAttachedToWindow()) {
            pp.invalidate();
        }
        M3NavigationViews.M3NavCapsulesView ov = overlayViewRef.get();
        if (ov != null && ov.isAttachedToWindow()) {
            ov.invalidate();
        }
    }

    private static void resetCollapsedTracking() {
        restingCollapsedTop = -1f;
        lastCollapsedTrackOverlayH = -1;
        lastCollapsedTrackPivotTop = -1;
        lastCollapsedTrackMiniH = -1;
        lastObservedPageTop = Integer.MIN_VALUE;
        pageTopStableSinceMs = 0L;
        pageTopStableFrames = 0;
        lastSettleScheduleMs = 0L;
    }

    private static void bindStockMiniplayerViews(ViewGroup miniPlayer) {
        if (stockMiniplayerRef.get() != miniPlayer) {
            origMiniHeight = -1;
            origTopSectionHeight = -1;
            resetCollapsedTracking();
            lastRawArtTx = Float.NaN;
            lastRawArtTy = Float.NaN;
            lastSetArtTx = Float.NaN;
            lastSetArtTy = Float.NaN;
            hasStockRestArt = false;
            lastRawArtScale = 1f;
            lastSetArtScale = Float.NaN;
            lastPlayerOutlineL = Integer.MIN_VALUE;
            lastArtOutlineL = Integer.MIN_VALUE;
            playerPageRef = new WeakReference<>(null);
            watchWhileLayoutRef = new WeakReference<>(null);
            pivotBarRef = new WeakReference<>(null);
            styledTitleTvRef = new WeakReference<>(null);
            styledSubtitleTvRef = new WeakReference<>(null);
            lastTintedPlayBtnRef = new WeakReference<>(null);
            cachedProgressBarRef = new WeakReference<>(null);
        }
        stockMiniplayerRef = new WeakReference<>(miniPlayer);
        if (origMiniHeight < 0 && miniPlayer.getLayoutParams() != null && miniPlayer.getLayoutParams().height > 0) {
            origMiniHeight = miniPlayer.getLayoutParams().height;
        }
        if (PLAY_PAUSE_ID != 0 && miniPlayer.findViewById(PLAY_PAUSE_ID) instanceof ImageView iv) {
            stockPlayPauseRef = new WeakReference<>(iv);
        }
        if (TITLE_ID != 0 && miniPlayer.findViewById(TITLE_ID) instanceof TextView tv) {
            stockTitleRef = new WeakReference<>(tv);
        }
        if (SUBTITLE_ID != 0 && miniPlayer.findViewById(SUBTITLE_ID) instanceof TextView tv) {
            stockSubtitleRef = new WeakReference<>(tv);
        }
    }

    private static void installOverlayAndListeners(Activity activity) {
        Window window = activity.getWindow();
        if (window == null) return;
        View decorView = window.getDecorView();

        FrameLayout contentRoot = activity.findViewById(android.R.id.content);
        if (contentRoot == null && decorView instanceof FrameLayout fl) contentRoot = fl;
        if (contentRoot == null) return;

        M3NavigationViews.M3NavCapsulesView existing = overlayViewRef.get();
        if (existing == null || existing.getParent() == null) {
            M3NavigationViews.M3NavCapsulesView overlay = new M3NavigationViews.M3NavCapsulesView(activity);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    Gravity.TOP | Gravity.START
            );
            overlay.setVisibility(View.GONE);
            contentRoot.addView(overlay, lp);
            overlayViewRef = new WeakReference<>(overlay);
        }

        Window.Callback currentCallback = window.getCallback();
        if (currentCallback != null && !(currentCallback instanceof M3NavigationViews.PassiveScrollCallback)) {
            window.setCallback(new M3NavigationViews.PassiveScrollCallback(currentCallback));
        }

        if (!hookedDecorViews.add(decorView)) {
            return;
        }

        decorView.getViewTreeObserver().addOnScrollChangedListener(() -> {
            if (prefEnabled && !isRecordingBlur) {
                lastScrollActivityMs = SystemClock.uptimeMillis();
                backdropBlurDirty = true;
            }
        });

        decorView.getViewTreeObserver().addOnGlobalLayoutListener(() -> {
            try {
                if (!prefEnabled || isRecordingBlur) return;
                backdropBlurDirty = true;
                // Never defeat scan throttles during Home launch scroll flings when shelves lazily hydrate!
                if ((SystemClock.uptimeMillis() - lastScrollActivityMs) >= SCROLL_SETTLE_MS) {
                    lastFabScanMs = 0L;
                    lastResidueScanMs = 0L;
                    lastSwipeCleanMs = 0L;
                    lastPivotScanMs = 0L;
                }
            } catch (Exception ex) {
                Logger.printException(() -> "GlobalLayoutListener failure", ex);
            }
        });

        decorView.post(() -> decorView.getViewTreeObserver().addOnPreDrawListener(() -> {
            try {
                if (!isRecordingBlur) syncFrame(decorView);
            } catch (Exception ex) {
                Logger.printException(() -> "syncFrame failure", ex);
            }
            return true;
        }));
    }

    @Nullable
    private static ViewGroup resolveWatchWhileLayout(ViewGroup stockMini) {
        ViewGroup existing = watchWhileLayoutRef.get();
        if (existing != null && existing.isAttachedToWindow()) return existing;
        ViewParent p = stockMini.getParent();
        while (p instanceof ViewGroup vg) {
            if (vg.getClass().getName().contains("WatchWhileLayout")) {
                watchWhileLayoutRef = new WeakReference<>(vg);
                return vg;
            }
            p = vg.getParent();
        }
        return null;
    }

    private static int computeRelativeTop(@Nullable View child, @Nullable View ancestor) {
        if (child == null || ancestor == null) return Integer.MIN_VALUE;
        int top = child.getTop();
        ViewParent p = child.getParent();
        int hops = 0;
        while (p instanceof View pv && pv != ancestor && hops < 12) {
            top += pv.getTop() - pv.getScrollY();
            p = pv.getParent();
            hops++;
        }
        return (p == ancestor) ? top : Integer.MIN_VALUE;
    }

    private static int computeRelativeLeft(@Nullable View child, @Nullable View ancestor) {
        if (child == null || ancestor == null) return Integer.MIN_VALUE;
        int left = child.getLeft();
        ViewParent p = child.getParent();
        int hops = 0;
        while (p instanceof View pv && pv != ancestor && hops < 12) {
            left += pv.getLeft() - pv.getScrollX();
            p = pv.getParent();
            hops++;
        }
        return (p == ancestor) ? left : Integer.MIN_VALUE;
    }

    private static int resolvePivotTopInParent(
            @Nullable ViewGroup pivotBar,
            @Nullable View playerParent,
            int overlayH,
            boolean hasParentScreenY,
            int parentScreenY
    ) {
        int parentH = (playerParent != null && playerParent.getHeight() > 0) ? playerParent.getHeight() : overlayH;
        if (pivotBar != null && pivotBar.isAttachedToWindow()) {
            int relTop = computeRelativeTop(pivotBar, playerParent);
            if (relTop > parentH * 0.5f) {
                return relTop;
            }
            if (hasParentScreenY) {
                pivotBar.getLocationOnScreen(tmpLoc);
                int screenRelTop = Math.round((tmpLoc[1] - pivotBar.getTranslationY()) - parentScreenY);
                if (screenRelTop > parentH * 0.5f && screenRelTop <= parentH) {
                    return screenRelTop;
                }
            }
            if (pivotBar.getTop() > overlayH * 0.5f) {
                return pivotBar.getTop();
            }
        }
        return parentH - Dim.dp(48);
    }

    @Nullable
    private static View getBrowseContentView(@Nullable ViewGroup wwl, ViewGroup stockMini) {
        View direct = currentBrowseContentRef.get();
        if (direct != null && direct.isAttachedToWindow()) return direct;
        if (wwl != null) {
            for (int i = 0; i < wwl.getChildCount(); i++) {
                View child = wwl.getChildAt(i);
                if (child != null && child.isShown() && child != stockMini && !isDescendantOf(stockMini, child)) {
                    child.getLocationOnScreen(tmpLoc);
                    if (tmpLoc[1] < Resources.getSystem().getDisplayMetrics().heightPixels * 0.25f) {
                        return child;
                    }
                }
            }
        }
        return null;
    }

    @Nullable
    private static View getPlayerPageView(View decorView) {
        View cached = playerPageRef.get();
        if (cached != null && cached.isAttachedToWindow()) return cached;
        if (PLAYER_PAGE_ID == 0) return null;
        View found = decorView.findViewById(PLAYER_PAGE_ID);
        if (found != null) {
            playerPageRef = new WeakReference<>(found);
        }
        return found;
    }

    private static void ensureLastTrackLoaded(@Nullable Context context) {
        if (lastTrackLoaded) return;
        Context ctx = resolveAppContext(context);
        if (ctx == null) return;
        lastTrackLoaded = true;
        try {
            SharedPreferences sp = ctx.getSharedPreferences(PREFS_LAST_TRACK, Context.MODE_PRIVATE);
            String savedTitle = sp.getString(KEY_LAST_TITLE, null);
            String savedArtist = sp.getString(KEY_LAST_ARTIST, null);
            int savedColor = sp.getInt(KEY_LAST_COLOR, DEFAULT_TONAL_CONTAINER);
            if (!TextUtils.isEmpty(savedTitle)) {
                persistedLastTitle = savedTitle;
                persistedLastArtist = !TextUtils.isEmpty(savedArtist) ? savedArtist : "";
            } else {
                persistedLastTitle = DEFAULT_FALLBACK_TITLE;
                persistedLastArtist = DEFAULT_FALLBACK_ARTIST;
            }
            if ((savedColor & 0x00FFFFFF) != 0 && (savedColor & 0x00FFFFFF) != 0x00FFFFFF) {
                persistedLastColor = savedColor | 0xFF000000;
                if (!hasValidDynamicColor) {
                    cachedNowPlayingColor = persistedLastColor;
                }
            }
        } catch (Exception ex) {
            Logger.printException(() -> "ensureLastTrackLoaded failure", ex);
        }
    }

    private static void saveLastPlayedTrack(@Nullable Context context, String title, String artist, int color) {
        if (TextUtils.isEmpty(title)) return;
        String cleanTitle = title.trim();
        String cleanArtist = (artist != null) ? artist.trim() : "";
        int cleanColor = ((color & 0x00FFFFFF) != 0 && (color & 0x00FFFFFF) != 0x00FFFFFF)
                ? (color | 0xFF000000) : persistedLastColor;

        if (TextUtils.equals(cleanTitle, persistedLastTitle)
                && TextUtils.equals(cleanArtist, persistedLastArtist)
                && cleanColor == persistedLastColor) {
            return;
        }
        persistedLastTitle = cleanTitle;
        persistedLastArtist = cleanArtist;
        persistedLastColor = cleanColor;

        Context ctx = resolveAppContext(context);
        if (ctx == null) return;
        try {
            ctx.getSharedPreferences(PREFS_LAST_TRACK, Context.MODE_PRIVATE).edit()
                    .putString(KEY_LAST_TITLE, persistedLastTitle)
                    .putString(KEY_LAST_ARTIST, persistedLastArtist)
                    .putInt(KEY_LAST_COLOR, persistedLastColor)
                    .apply();
        } catch (Exception ex) {
            Logger.printException(() -> "saveLastPlayedTrack failure", ex);
        }
    }

    /**
     * Resolves the real song title & artist (immune to MiniplayerLyrics overwriting mini_player_title).
     * Returns [title, artist] or null if unavailable.
     */
    @Nullable
    private static String[] resolveRealTrackMetadata(@Nullable TextView stockTitle, @Nullable TextView stockSubtitle) {
        if (!lyricsReflectChecked) {
            lyricsReflectChecked = true;
            try {
                Class<?> mlCls = Class.forName("app.morphe.extension.music.patches.lyrics.session.MiniplayerLyrics");
                miniLyricsRawTitleField = mlCls.getDeclaredField("rawDisplayTitle");
                miniLyricsRawTitleField.setAccessible(true);
                miniLyricsRawArtistField = mlCls.getDeclaredField("rawDisplayArtist");
                miniLyricsRawArtistField.setAccessible(true);
                miniLyricsMirroredField = mlCls.getDeclaredField("mirrored");
                miniLyricsMirroredField.setAccessible(true);
            } catch (ClassNotFoundException | NoSuchFieldException ex) {
                Logger.printDebug(() -> "Optional MiniplayerLyrics class/fields unavailable");
            } catch (Exception ex) {
                Logger.printException(() -> "MiniplayerLyrics reflection setup failure", ex);
            }
            try {
                Class<?> lmCls = Class.forName("app.morphe.extension.music.patches.lyrics.LyricsManager");
                lyricsGetInstanceMethod = lmCls.getMethod("getInstance");
                lyricsGetCurrentTrackMethod = lmCls.getMethod("getCurrentTrack");
            } catch (ClassNotFoundException | NoSuchMethodException ex) {
                Logger.printDebug(() -> "Optional LyricsManager class/methods unavailable");
            } catch (Exception ex) {
                Logger.printException(() -> "LyricsManager reflection setup failure", ex);
            }
        }

        // 1. Prefer MiniplayerLyrics untouched raw MediaSession title/artist
        if (miniLyricsRawTitleField != null) {
            try {
                Object rawT = miniLyricsRawTitleField.get(null);
                Object rawA = (miniLyricsRawArtistField != null) ? miniLyricsRawArtistField.get(null) : null;
                if (rawT instanceof String t && !t.trim().isEmpty()) {
                    return new String[]{t.trim(), (rawA instanceof String a) ? a.trim() : ""};
                }
            } catch (Exception ex) {
                Logger.printException(() -> "Reading MiniplayerLyrics metadata failure", ex);
            }
        }

        // 2. Next prefer LyricsManager current TrackInfo
        if (lyricsGetInstanceMethod != null && lyricsGetCurrentTrackMethod != null) {
            try {
                Object mgr = lyricsGetInstanceMethod.invoke(null);
                Object track = (mgr != null) ? lyricsGetCurrentTrackMethod.invoke(mgr) : null;
                if (track != null) {
                    if (trackTitleMethod == null) {
                        trackTitleMethod = track.getClass().getMethod("title");
                        trackArtistMethod = track.getClass().getMethod("artist");
                    }
                    Object tObj = trackTitleMethod.invoke(track);
                    Object aObj = (trackArtistMethod != null) ? trackArtistMethod.invoke(track) : null;
                    if (tObj instanceof String t && !t.trim().isEmpty()) {
                        return new String[]{t.trim(), (aObj instanceof String a) ? a.trim() : ""};
                    }
                }
            } catch (Exception ex) {
                Logger.printException(() -> "Reading LyricsManager track failure", ex);
            }
        }

        // 3. Fall back to native miniplayer TextViews ONLY if MiniplayerLyrics is not mirroring
        boolean lyricsMirroring = false;
        if (miniLyricsMirroredField != null) {
            try {
                lyricsMirroring = Boolean.TRUE.equals(miniLyricsMirroredField.get(null));
            } catch (Exception ex) {
                Logger.printException(() -> "Reading MiniplayerLyrics mirrored state failure", ex);
            }
        }
        if (!lyricsMirroring && stockTitle != null && stockTitle.getText() != null) {
            String t = stockTitle.getText().toString().trim();
            String a = (stockSubtitle != null && stockSubtitle.getText() != null)
                    ? stockSubtitle.getText().toString().trim() : "";
            if (!t.isEmpty()) {
                return new String[]{t, a};
            }
        }
        return null;
    }

    private static int resolveNativeNowPlayingColor(View decorView, ViewGroup stockMini) {
        if (!colorFieldChecked) {
            colorFieldChecked = true;
            try {
                Class<?> colorPatchClass = Class.forName(OFFICIAL_CHANGE_MINIPLAYER_COLOR_CLASS);
                lastMiniplayerColorField = colorPatchClass.getDeclaredField("lastMiniplayerColor");
                lastMiniplayerColorField.setAccessible(true);
            } catch (ClassNotFoundException | NoSuchFieldException ex) {
                Logger.printDebug(() -> "ChangeMiniplayerColorPatch.lastMiniplayerColor not present");
            } catch (Throwable ex) {
                Logger.printException(() -> "lastMiniplayerColor reflection setup failure", ex);
            }
        }
        if (lastMiniplayerColorField != null) {
            try {
                Object val = lastMiniplayerColorField.get(null);
                if (val instanceof Integer colorInt && colorInt != 0) {
                    int opaque = colorInt | 0xFF000000;
                    if (isUsableDynamicColor(opaque)) {
                        cachedNowPlayingColor = enhanceTonalContainerColor(opaque);
                        hasValidDynamicColor = true;
                        return cachedNowPlayingColor;
                    }
                }
            } catch (Exception ex) {
                Logger.printException(() -> "Reading lastMiniplayerColor failure", ex);
            }
        }
        long now = SystemClock.uptimeMillis();
        if (hasValidDynamicColor && (now - lastColorHierarchyScanMs) < COLOR_WALK_INTERVAL_MS) {
            return cachedNowPlayingColor;
        }
        lastColorHierarchyScanMs = now;
        View playerPage = getPlayerPageView(decorView);
        if (playerPage != null) {
            int bgColor = extractBackgroundColorFromHierarchy(playerPage, 0);
            if (bgColor != 0 && isUsableDynamicColor(bgColor | 0xFF000000)) {
                cachedNowPlayingColor = enhanceTonalContainerColor(bgColor | 0xFF000000);
                hasValidDynamicColor = true;
                return cachedNowPlayingColor;
            }
        }
        int miniColor = extractBackgroundColorFromHierarchy(stockMini, 0);
        if (miniColor != 0 && isUsableDynamicColor(miniColor | 0xFF000000)) {
            cachedNowPlayingColor = enhanceTonalContainerColor(miniColor | 0xFF000000);
            hasValidDynamicColor = true;
        }
        return cachedNowPlayingColor;
    }

    private static boolean isUsableDynamicColor(int opaque) {
        int rgb = opaque & 0x00FFFFFF;
        if (rgb == 0x000000 || rgb == 0xFFFFFF) return false;
        int r = Color.red(opaque), g = Color.green(opaque), b = Color.blue(opaque);
        // Ignore pure dark greys (like stock #212121 / #1D1D1D) when another color is already known
        return (Math.max(r, Math.max(g, b)) - Math.min(r, Math.min(g, b))) >= 6 || Math.max(r, Math.max(g, b)) >= 38;
    }

    /**
     * Lifts very dark extracted colors slightly so the frosted-glass tint always shows a clear M3 hue.
     */
    private static int enhanceTonalContainerColor(int opaque) {
        float[] hsv = new float[3];
        Color.colorToHSV(opaque, hsv);
        if (hsv[2] < 0.24f) {
            hsv[2] = Math.max(0.22f, hsv[2] * 1.45f);
        }
        if (hsv[1] > 0.04f && hsv[1] < 0.28f) {
            hsv[1] = Math.min(0.32f, hsv[1] * 1.25f);
        }
        return Color.HSVToColor(hsv) | 0xFF000000;
    }

    private static int extractBackgroundColorFromHierarchy(@Nullable View view, int depth) {
        if (view == null || depth > 3) return 0;
        Drawable bg = view.getBackground();
        if (bg instanceof ColorDrawable cd) {
            int c = cd.getColor();
            if ((Color.alpha(c) > 80 || mutedMiniDrawables.containsKey(bg))
                    && (c & 0x00FFFFFF) != 0 && (c & 0x00FFFFFF) != 0x00FFFFFF) {
                return c | 0xFF000000;
            }
        } else if (bg instanceof GradientDrawable gd && Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            int[] colors = gd.getColors();
            if (colors != null && colors.length > 0) {
                int c = colors[0];
                if ((c & 0x00FFFFFF) != 0 && (c & 0x00FFFFFF) != 0x00FFFFFF) {
                    return c | 0xFF000000;
                }
            }
        }
        if (view instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                View child = vg.getChildAt(i);
                if (child instanceof M3NavigationViews.MiniBlurBackdropView
                        || M3NowPlayingAmbientController.isAmbientView(child)) continue;
                int found = extractBackgroundColorFromHierarchy(child, depth + 1);
                if (found != 0) return found;
            }
        }
        return 0;
    }

    private static final int MINI_DEFAULT_TEXT_RES_ID =
            ResourceUtils.getIdentifier(ResourceType.STRING, "mini_player_default_text");
    private static boolean hasEverHadTrackThisSession = false;
    private static long emptyTitleSinceMs = 0L;

    private static boolean isPlaceholderMiniTitle(@Nullable String s, Context ctx) {
        if (s == null) return true;
        String t = s.trim();
        if (t.isEmpty()) return true;
        String lower = t.toLowerCase();
        if (lower.equals("nothing is playing") || lower.equals("no song playing")
                || lower.equals("not playing") || lower.equals("no media")) {
            return true;
        }
        if (MINI_DEFAULT_TEXT_RES_ID != 0) {
            try {
                String defTxt = ctx.getString(MINI_DEFAULT_TEXT_RES_ID);
                if (defTxt != null && t.equalsIgnoreCase(defTxt.trim())) return true;
            } catch (Exception ex) {
                Logger.printException(() -> "isPlaceholderMiniTitle resource lookup failure", ex);
            }
        }
        return false;
    }

    private static void syncFrame(View decorView) {
        M3NavigationViews.M3NavCapsulesView overlay = overlayViewRef.get();
        ViewGroup stockMini = stockMiniplayerRef.get();

        boolean patchActive = prefEnabled && !isOfficialNavBarHidden();
        updatePivotBarAndTabs(decorView, patchActive);

        if (overlay == null || stockMini == null || !stockMini.isAttachedToWindow()) return;
        if (stockTitleRef.get() == null || stockPlayPauseRef.get() == null || stockSubtitleRef.get() == null) {
            bindStockMiniplayerViews(stockMini);
        }

        ensureLastTrackLoaded(overlay.getContext());

        ViewGroup wwl = resolveWatchWhileLayout(stockMini);
        View browseContent = getBrowseContentView(wwl, stockMini);
        View playerPage = getPlayerPageView(decorView);
        ViewGroup pivotBar = pivotBarRef.get();

        if (!patchActive) {
            overlay.setVisibility(View.GONE);
            restoreNativeMiniplayer(playerPage, stockMini);
            restoreAllNativeFabs();
            return;
        }

        int overlayW = overlay.getWidth() > 0
                ? overlay.getWidth()
                : Resources.getSystem().getDisplayMetrics().widthPixels;
        int overlayH = overlay.getHeight() > 0
                ? overlay.getHeight()
                : Resources.getSystem().getDisplayMetrics().heightPixels;

        TextView stockTitle = stockTitleRef.get();
        TextView stockSubtitle = stockSubtitleRef.get();

        int parentOffsetX = 0;
        int parentOffsetY = 0;
        boolean hasParentScreenY = false;
        int parentScreenY = 0;
        View playerParentView = (playerPage != null && playerPage.getParent() instanceof View pv) ? pv : wwl;
        if (playerParentView != null) {
            overlay.getLocationOnScreen(tmpLoc);
            playerParentView.getLocationOnScreen(tmpLoc2);
            parentOffsetX = tmpLoc2[0] - tmpLoc[0];
            parentOffsetY = tmpLoc2[1] - tmpLoc[1];
            parentScreenY = tmpLoc2[1];
            hasParentScreenY = true;
        }

        int pivotTop = resolvePivotTopInParent(pivotBar, playerParentView, overlayH, hasParentScreenY, parentScreenY);
        // When Now Playing is expanded or opening, never misclassify transient miniplayer height/title gaps as parked-empty
        boolean isPlayerExpandedOrOpening = (playerPage != null)
                && playerPage.getVisibility() == View.VISIBLE
                && playerPage.getTop() < (overlayH * 0.45f);
        boolean isPlayerParkedEmpty = !isPlayerExpandedOrOpening && (
                (playerPage == null)
                || playerPage.getVisibility() != View.VISIBLE
                || playerPage.getTop() >= (pivotTop - dpToPx(12f))
                || stockMini.getHeight() <= 0
        );

        // Resolve real track identity (immune to MiniplayerLyrics line changes!)
        String[] realMeta = resolveRealTrackMetadata(stockTitle, stockSubtitle);
        String rawTitle = (stockTitle != null && stockTitle.getText() != null)
                ? stockTitle.getText().toString().trim() : "";
        String metaTitle = (realMeta != null && realMeta[0] != null) ? realMeta[0].trim() : "";
        boolean hasValidMetaTitle = !isPlaceholderMiniTitle(metaTitle, overlay.getContext());
        boolean hasValidTrackTitle = hasValidMetaTitle || !isPlaceholderMiniTitle(rawTitle, overlay.getContext());

        if (!isPlayerParkedEmpty && (hasValidTrackTitle || isPlayerExpandedOrOpening)) {
            hasEverHadTrackThisSession = true;
            emptyTitleSinceMs = 0L;
        }

        boolean showFallbackMini;
        if (isPlayerExpandedOrOpening) {
            showFallbackMini = false;
        } else if (isPlayerParkedEmpty) {
            showFallbackMini = true;
        } else if (!hasValidTrackTitle) {
            if (!hasEverHadTrackThisSession) {
                showFallbackMini = true;
            } else {
                long nowMs = SystemClock.uptimeMillis();
                if (emptyTitleSinceMs == 0L) emptyTitleSinceMs = nowMs;
                showFallbackMini = (nowMs - emptyTitleSinceMs) >= 900L;
            }
        } else {
            showFallbackMini = false;
        }

        String displayFallbackTitle = isPlaceholderMiniTitle(persistedLastTitle, overlay.getContext())
                ? DEFAULT_FALLBACK_TITLE : persistedLastTitle;
        String displayFallbackArtist = isPlaceholderMiniTitle(persistedLastTitle, overlay.getContext())
                ? DEFAULT_FALLBACK_ARTIST : persistedLastArtist;

        String realTrackKey = (hasValidMetaTitle && realMeta != null) ? (metaTitle + "|" + realMeta[1]) : "";
        if (!showFallbackMini && !realTrackKey.isEmpty() && !TextUtils.equals(realTrackKey, lastSampledTrackKey)) {
            lastSampledTrackKey = realTrackKey;
            cachedTrackProgress = 0f;
            waitingForNewTrackZero = true;
            newTrackStartTimeMs = SystemClock.uptimeMillis();
            lastParsedElapsedSec = -1;
            lastParsedTotalSec = -1;
            lastResidueScanMs = 0L;
            lastSwipeCleanMs = 0L;
            lastColorHierarchyScanMs = 0L;
            lastProgressBarScanMs = 0L;
        }

        // Dynamic album color when active, or saved last-track tonal color when showing fallback
        if (!showFallbackMini) {
            resolveNativeNowPlayingColor(decorView, stockMini);
            int baseColor = prefDynamicColor ? cachedNowPlayingColor : DEFAULT_TONAL_CONTAINER;
            overlay.updatePalette(baseColor);
            if (hasValidMetaTitle && realMeta != null) {
                saveLastPlayedTrack(overlay.getContext(), metaTitle, realMeta[1], cachedNowPlayingColor);
            }
        } else {
            int fallbackColor = prefDynamicColor ? persistedLastColor : DEFAULT_TONAL_CONTAINER;
            overlay.updatePalette(fallbackColor);
        }

        float pillH = dpToPx(prefBarHeightDp);
        float connectedGap = dpToPx(CONNECTED_GAP_DP);
        float searchFloatingGap = dpToPx(SEARCH_FLOATING_GAP_DP);
        float searchSize = Math.round(pillH * (prefSearchScalePct / 100f));

        int bottomMargin = Math.max(FLOATING_ROOM, getSystemBottomRoom(decorView) - MAX_SYSTEM_ROOM_OVERLAP);
        float rowBottom = overlayH - bottomMargin;
        float rowTop = rowBottom - pillH;

        boolean isWideOrLandscape = prefWideSplitLayout && (overlayW > overlayH || overlayW >= Dim.dp(540));
        float maxBarW = dpToPx(prefMaxWideWidthDp);
        float homeL, homeR, libL, libR, miniL, miniR, searchL, searchR, searchT, searchB;

        if (isWideOrLandscape) {
            float rightReserve = searchSize + dpToPx(20f);
            float availLeftWidth = Math.max(pillH * 3.2f, overlayW - MARGIN_HORIZONTAL * 2f - rightReserve);
            float barTotalWidth = Math.min(maxBarW, availLeftWidth);
            homeL = MARGIN_HORIZONTAL;
            homeR = homeL + pillH;
            libR = homeL + barTotalWidth;
            libL = libR - pillH;
            miniL = homeR + connectedGap;
            miniR = libL - connectedGap;
            searchR = overlayW - MARGIN_HORIZONTAL;
            searchL = searchR - searchSize;
            searchB = rowBottom;
            searchT = searchB - searchSize;
        } else {
            float fullSpanW = overlayW - MARGIN_HORIZONTAL * 2f;
            float barTotalWidth = Math.min(fullSpanW, maxBarW);
            float barStartLeft = (overlayW - barTotalWidth) * 0.5f;
            homeL = barStartLeft;
            homeR = homeL + pillH;
            libR = barStartLeft + barTotalWidth;
            libL = libR - pillH;
            miniL = homeR + connectedGap;
            miniR = libL - connectedGap;
            searchB = rowTop - searchFloatingGap;
            searchT = searchB - searchSize;
            searchR = overlayW - MARGIN_HORIZONTAL;
            searchL = searchR - searchSize;
        }

        // Version-independent collapse ratio & resting-top tracker (immune to R8 field renames and stock miniplayer height changes)
        int currentMiniH = (stockMini.getHeight() > 0) ? stockMini.getHeight() : Math.round(pillH);
        float expectedCollapsedTop = Math.max(dpToPx(64f), pivotTop - currentMiniH);
        float collapseRatio = 1f;
        float collapseBaseTop = expectedCollapsedTop;
        if (playerPage != null && !showFallbackMini) {
            if (overlayH != lastCollapsedTrackOverlayH
                    || pivotTop != lastCollapsedTrackPivotTop
                    || currentMiniH != lastCollapsedTrackMiniH) {
                lastCollapsedTrackOverlayH = overlayH;
                lastCollapsedTrackPivotTop = pivotTop;
                lastCollapsedTrackMiniH = currentMiniH;
                restingCollapsedTop = -1f;
                lastObservedPageTop = Integer.MIN_VALUE;
                pageTopStableFrames = 0;
                pageTopStableSinceMs = 0L;
            }

            int pageTop = playerPage.getTop();
            long nowMs = SystemClock.uptimeMillis();
            if (Math.abs(pageTop - lastObservedPageTop) <= 1) {
                if (pageTopStableFrames < 100) pageTopStableFrames++;
            } else {
                lastObservedPageTop = pageTop;
                pageTopStableFrames = 0;
                pageTopStableSinceMs = nowMs;
            }
            boolean pageTopSettled = pageTopStableFrames >= 1 && (nowMs - pageTopStableSinceMs) >= 45L;

            float nearExpectedTol = dpToPx(2f);
            float collapsedBandMin = Math.max(overlayH * 0.55f, expectedCollapsedTop - dpToPx(72f));
            float collapsedBandMax = pivotTop - dpToPx(12f);

            if (pageTop <= dpToPx(4f)) {
                collapseRatio = 0f;
            } else if (!isTouchDown && Math.abs(pageTop - expectedCollapsedTop) <= nearExpectedTol && pageTop < collapsedBandMax) {
                restingCollapsedTop = pageTop;
                collapseRatio = 1f;
            } else {
                if (!isTouchDown && pageTopSettled && pageTop >= collapsedBandMin && pageTop < collapsedBandMax) {
                    restingCollapsedTop = pageTop;
                }
                float denom = (restingCollapsedTop > 0f) ? restingCollapsedTop : expectedCollapsedTop;
                collapseRatio = Math.max(0f, Math.min(1f, pageTop / Math.max(1f, denom)));
                if (!isTouchDown && !pageTopSettled && pageTop >= collapsedBandMin && pageTop < collapsedBandMax
                        && Math.abs(pageTop - denom) > 1f
                        && (nowMs - lastSettleScheduleMs) >= 60L) {
                    lastSettleScheduleMs = nowMs;
                    playerPage.postOnAnimationDelayed(SETTLE_CHECK_RUNNABLE, 48L);
                }
            }
            if (collapseRatio < 0.0005f) collapseRatio = 0f;
            if (collapseRatio > 0.9995f) collapseRatio = 1f;
            collapseBaseTop = (restingCollapsedTop > 0f) ? restingCollapsedTop : expectedCollapsedTop;
        } else {
            lastObservedPageTop = Integer.MIN_VALUE;
            pageTopStableFrames = 0;
            pageTopStableSinceMs = 0L;
        }

        boolean isMinimized = showFallbackMini || collapseRatio >= 0.99f;

        boolean hideNavOnScroll = "BOTH".equalsIgnoreCase(prefAutoHideMode)
                || "NAV_ONLY".equalsIgnoreCase(prefAutoHideMode);
        boolean hideSearchOnScroll = "BOTH".equalsIgnoreCase(prefAutoHideMode)
                || "SEARCH_ONLY".equalsIgnoreCase(prefAutoHideMode);

        float navScrollP = (hideNavOnScroll && isMinimized) ? scrollHideProgress : 0f;
        float searchScrollP = (hideSearchOnScroll && isMinimized) ? scrollHideProgress : 0f;

        float barHideDistance = (overlayH - rowTop) + Dim.dp(20);
        float searchHideDistance = (overlayH - searchT) + Dim.dp(20);

        float barScrollShiftY = navScrollP * barHideDistance;
        float barScrollAlpha = Math.max(0f, 1f - (navScrollP * 1.15f));
        float searchScrollShiftY = searchScrollP * searchHideDistance;
        float searchScrollAlpha = Math.max(0f, 1f - (searchScrollP * 1.15f));

        // Record frosted glass backdrop blur only when dirty/scrolling (4x downsampled, <=30fps while scrolling)
        boolean needBarBlur = prefBlurRadiusDp > 0 && barScrollAlpha > 0.02f;
        boolean needSearchBlur = prefSearchBlurRadiusDp > 0 && searchScrollAlpha > 0.02f;
        boolean blurUpdatedThisFrame = false;
        if ((needBarBlur || needSearchBlur) && collapseRatio > 0.72f && browseContent != null && browseContent.isShown()) {
            float blurTopEdge;
            if (needBarBlur && needSearchBlur) {
                blurTopEdge = Math.min(rowTop + barScrollShiftY, searchT + searchScrollShiftY);
            } else if (needBarBlur) {
                blurTopEdge = rowTop + barScrollShiftY;
            } else {
                blurTopEdge = searchT + searchScrollShiftY;
            }
            blurUpdatedThisFrame = recordSharedBackdropBlur(
                    overlay, browseContent, blurTopEdge, needBarBlur, needSearchBlur, collapseRatio
            );
        }

        boolean isPlaying = !showFallbackMini && isMusicCurrentlyPlaying(overlay.getContext());
        float trackProgress = !showFallbackMini ? resolvePlaybackProgress(decorView, stockMini, isPlaying) : 0f;

        if (playerPage != null) {
            applyNativeMiniplayerStyling(
                    decorView, playerPage, stockMini, overlayW, overlayH,
                    parentOffsetX, parentOffsetY, collapseBaseTop,
                    miniL, miniR, rowTop, pillH, barScrollShiftY, collapseRatio,
                    overlay.currentContainerColor, overlay.currentContentColor,
                    trackProgress, isPlaying, showFallbackMini, blurUpdatedThisFrame
            );
        }

        // Capsules overlay ([Home], [Library], [Wavy Search], and last-played fallback when parked empty)
        float navReveal = (!showFallbackMini)
                ? Math.max(0f, Math.min(1f, (collapseRatio - 0.72f) / 0.28f))
                : 1f;
        if (navReveal <= 0.01f) {
            if (overlay.isTrackingNativeMiniTouch()) {
                if (overlay.getVisibility() != View.VISIBLE) {
                    overlay.setVisibility(View.VISIBLE);
                }
                if (overlay.getAlpha() != 0f) {
                    overlay.setAlpha(0f);
                }
            } else if (overlay.getVisibility() != View.GONE) {
                overlay.setVisibility(View.GONE);
            }
            restoreAllNativeFabs();
            return;
        }

        View homeTab = homeTabRef.get();
        View searchTab = searchTabRef.get();
        View libTab = libraryTabRef.get();
        boolean isLibSelected = libTab != null && libTab.isSelected();

        View libraryActionFab;
        Drawable libActionIcon;
        if (isMinimized) {
            long nowMs = SystemClock.uptimeMillis();
            boolean scrollingNow = (nowMs - lastScrollActivityMs) < SCROLL_SETTLE_MS;
            if (isLibSelected != lastFabScanLibSelected
                    || (!scrollingNow && (nowMs - lastFabScanMs) >= FAB_SCAN_INTERVAL_MS)) {
                lastFabScanMs = nowMs;
                lastFabScanLibSelected = isLibSelected;
                libraryActionFab = captureAndSuppressNativeFabs(decorView, browseContent, overlay);
                libActionIcon = (prefReplaceLibAction && isLibSelected && libraryActionFab != null)
                        ? extractFabIconDrawable(libraryActionFab) : null;
                cachedLibActionIconRef = new WeakReference<>(libActionIcon);
            } else {
                libraryActionFab = activeLibraryActionFabRef.get();
                if (libraryActionFab != null && !isFabLogicallyActive(libraryActionFab)) {
                    libraryActionFab = null;
                }
                libActionIcon = (prefReplaceLibAction && isLibSelected && libraryActionFab != null)
                        ? cachedLibActionIconRef.get() : null;
            }
        } else {
            libraryActionFab = null;
            libActionIcon = null;
        }
        boolean useLibraryActionInRightSlot = prefReplaceLibAction && isLibSelected && libraryActionFab != null;

        if (overlay.getVisibility() != View.VISIBLE) {
            overlay.setVisibility(View.VISIBLE);
        }
        if (overlay.getAlpha() != 1f) {
            overlay.setAlpha(1f);
        }
        overlay.updateState(
                homeIconDrawableRef.get(),
                searchIconDrawableRef.get(),
                libraryIconDrawableRef.get(),
                libActionIcon,
                useLibraryActionInRightSlot,
                homeTab != null && homeTab.isSelected(),
                searchTab != null && searchTab.isSelected(),
                isLibSelected,
                !showFallbackMini,
                displayFallbackTitle,
                displayFallbackArtist,
                isMinimized,
                homeL, rowTop + barScrollShiftY, homeR, rowBottom + barScrollShiftY,
                miniL, rowTop + barScrollShiftY, miniR, rowBottom + barScrollShiftY,
                libL, rowTop + barScrollShiftY, libR, rowBottom + barScrollShiftY,
                searchL, searchT + searchScrollShiftY, searchR, searchB + searchScrollShiftY,
                barScrollAlpha * navReveal,
                searchScrollAlpha * navReveal,
                blurUpdatedThisFrame
        );
    }

    private static void applyNativeMiniplayerStyling(
            View decorView,
            View playerPage,
            ViewGroup stockMini,
            int overlayW,
            int overlayH,
            int parentOffsetX,
            int parentOffsetY,
            float collapseBaseTop,
            float miniL,
            float miniR,
            float rowTop,
            float pillH,
            float barScrollShiftY,
            float collapseRatio,
            int containerColor,
            int contentColor,
            float trackProgress,
            boolean isPlaying,
            boolean isPlayerParkedEmpty,
            boolean blurUpdatedThisFrame
    ) {
        nativeMiniStyled = true;

        int pageW = (playerPage.getWidth() > 0) ? playerPage.getWidth() : overlayW;
        float pageLeftInOverlay = parentOffsetX + playerPage.getLeft();
        float localMiniL = Math.max(0f, Math.min(pageW, miniL - pageLeftInOverlay));
        float localMiniR = Math.max(localMiniL, Math.min(pageW, miniR - pageLeftInOverlay));

        // Keep an empty parked player_page hidden so the fallback capsule draws cleanly
        if (isPlayerParkedEmpty) {
            if (playerPage.getAlpha() != 0f) playerPage.setAlpha(0f);
            if (playerPage.getTranslationY() != 0f) playerPage.setTranslationY(0f);
        } else {
            if (playerPage.getAlpha() != 1f) playerPage.setAlpha(1f);
            float baseTopInOverlay = parentOffsetY + collapseBaseTop;
            float baseDeltaY = rowTop - baseTopInOverlay;
            float targetTy = (baseDeltaY + barScrollShiftY) * collapseRatio;
            if (Math.abs(playerPage.getTranslationY() - targetTy) > 0.25f) {
                playerPage.setTranslationY(targetTy);
            }
        }

        // 1. Smoothly clip player_page from [localMiniL, 0, localMiniR, pillH] (configured inner corners) -> full screen (0dp corners)
        if (collapseRatio > 0.005f) {
            int fullPageH = Math.max(overlayH, playerPage.getHeight());
            int cl = Math.round(lerp(0f, localMiniL, collapseRatio));
            int cr = Math.round(lerp(pageW, localMiniR, collapseRatio));
            int cb = Math.round(lerp(fullPageH, pillH, collapseRatio));
            float corner = lerp(0f, resolveBarInnerCornerPx(pillH), collapseRatio);
            boolean outlineChanged = cl != lastPlayerOutlineL || cr != lastPlayerOutlineR
                    || cb != lastPlayerOutlineB || Math.abs(corner - lastPlayerOutlineCorner) > 0.1f;
            boolean providerChanged = playerPage.getOutlineProvider() != playerOutlineProvider;
            if (outlineChanged || providerChanged) {
                lastPlayerOutlineL = cl;
                lastPlayerOutlineR = cr;
                lastPlayerOutlineB = cb;
                lastPlayerOutlineCorner = corner;
                playerOutlineProvider.set(cl, 0, cr, cb, corner);
                if (providerChanged) {
                    playerPage.setOutlineProvider(playerOutlineProvider);
                }
                if (!playerPage.getClipToOutline()) {
                    playerPage.setClipToOutline(true);
                }
                playerPage.invalidateOutline();
            } else if (!playerPage.getClipToOutline()) {
                playerPage.setClipToOutline(true);
            }
        } else if (playerPage.getClipToOutline()) {
            lastPlayerOutlineL = Integer.MIN_VALUE;
            playerPage.setClipToOutline(false);
            playerPage.setOutlineProvider(ViewOutlineProvider.BACKGROUND);
        }

        // 2. Fade player_page's native GradientDrawable from 0 (minimized) -> 255 (expanded)
        int barFillAlpha = Math.round(255f * (Math.max(20, Math.min(100, prefBarOpacityPct)) / 100f));
        Drawable bg = playerPage.getBackground();
        if (bg != null) {
            int targetBgAlpha = Math.round(lerp(255f, 0f, collapseRatio));
            if (bg.getAlpha() != targetBgAlpha) {
                bg.mutate().setAlpha(targetBgAlpha);
            }
        }

        // 3. Insert MiniBlurBackdropView at index 0 of player_page (BEHIND album art & mini_player)
        if (playerPage instanceof ViewGroup ppVg) {
            int pillHPx = Math.round(pillH);
            M3NavigationViews.MiniBlurBackdropView blurView = miniBlurViewRef.get();
            if (blurView == null || blurView.getParent() != ppVg) {
                if (blurView != null && blurView.getParent() instanceof ViewGroup oldParent) {
                    oldParent.removeView(blurView);
                }
                blurView = new M3NavigationViews.MiniBlurBackdropView(ppVg.getContext());
                blurView.setElevation(0f);
                blurView.setTranslationZ(-1f);
                ppVg.addView(blurView, 0, new ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, pillHPx));
                miniBlurViewRef = new WeakReference<>(blurView);
            }
            if (blurView.getLayoutParams() != null && blurView.getLayoutParams().height != pillHPx) {
                blurView.getLayoutParams().height = pillHPx;
                blurView.requestLayout();
            }
            if (collapseRatio > 0.01f && !isPlayerParkedEmpty) {
                if (blurView.getVisibility() != View.VISIBLE) blurView.setVisibility(View.VISIBLE);
                if (Math.abs(blurView.getAlpha() - collapseRatio) > 0.005f) blurView.setAlpha(collapseRatio);
                blurView.updateTint(withAlpha(containerColor, barFillAlpha), blurUpdatedThisFrame);
            } else if (blurView.getVisibility() != View.GONE) {
                blurView.setVisibility(View.GONE);
            }
        }

        View artContainer = (WATCH_FRAGMENT_CONTAINER_ID != 0)
                ? playerPage.findViewById(WATCH_FRAGMENT_CONTAINER_ID) : null;

        // 3b. Now Playing Ambient Mode layered edge-to-edge behind album art & controls when expanded
        M3NowPlayingAmbientController.updateNowPlayingAmbient(
                decorView, playerPage, artContainer, overlayW, overlayH, collapseRatio, isPlayerParkedEmpty, cachedNowPlayingColor);

        // 4. Reliably hide ALL native miniplayer progress bars / scrims / dividers (throttled tree walk + O(k) fast path)
        hideNativeMiniplayerProgressResidue(playerPage, overlayW, pillH, collapseRatio);

        // 5. Restyle native @id/mini_player geometry, buttons, title, and injected wave seekbar
        int pillHPx = Math.round(pillH);
        View topSection = (PLAYER_TOP_SECTION_ID != 0) ? playerPage.findViewById(PLAYER_TOP_SECTION_ID) : null;
        if (topSection != null && topSection.getLayoutParams() != null) {
            ViewGroup.LayoutParams tslp = topSection.getLayoutParams();
            if (tslp.height > 0) {
                if (origTopSectionHeight < 0) {
                    origTopSectionHeight = tslp.height;
                }
                int wantTopH = Math.max(origTopSectionHeight, pillHPx);
                if (tslp.height != wantTopH) {
                    tslp.height = wantTopH;
                    topSection.setLayoutParams(tslp);
                }
            }
        }
        ViewGroup.LayoutParams mlp = stockMini.getLayoutParams();
        if (mlp != null && mlp.height != pillHPx) {
            mlp.height = pillHPx;
            stockMini.setLayoutParams(mlp);
        }
        int expandedSidePad = Dim.dp(8);
        int padL = Math.max(0, Math.round(lerp(expandedSidePad, localMiniL, collapseRatio)));
        int padR = Math.max(0, Math.round(lerp(expandedSidePad, Math.max(0f, pageW - localMiniR), collapseRatio)));
        if (stockMini.getPaddingLeft() != padL || stockMini.getPaddingRight() != padR
                || stockMini.getPaddingTop() != 0 || stockMini.getPaddingBottom() != 0) {
            stockMini.setPadding(padL, 0, padR, 0);
        }

        // Official MiniplayerPreviousNextButtonsPatch hides prev/next via Settings; keep defensive hide as well
        setViewVisibilityById(stockMini, MEDIA_ROUTE_CONTAINER_ID, View.GONE);
        setViewVisibilityById(stockMini, PREV_BTN_ID, View.GONE);
        setViewVisibilityById(stockMini, NEXT_BTN_ID, View.GONE);

        // Scale miniplayer album art proportionally with the configured navigation bar height
        int artInset = Math.max(Dim.dp(5), Math.round(pillH * 0.11f));
        int artSize = Math.max(Dim.dp(28), pillHPx - artInset * 2);

        boolean showArtNow = prefShowAlbumArt || collapseRatio < 0.5f;
        View spacer = (MINI_SPACER_ID != 0) ? stockMini.findViewById(MINI_SPACER_ID) : null;
        if (spacer != null) {
            int wantSpacerVis = showArtNow ? View.VISIBLE : View.GONE;
            if (spacer.getVisibility() != wantSpacerVis) {
                spacer.setVisibility(wantSpacerVis);
            }
            if (spacer.getLayoutParams() instanceof ViewGroup.MarginLayoutParams slp) {
                int rightGap = Math.round(dpToPx(10f));
                if (slp.width != artSize || slp.height != artSize
                        || slp.leftMargin != artInset || slp.rightMargin != rightGap) {
                    slp.width = artSize;
                    slp.height = artSize;
                    slp.leftMargin = artInset;
                    slp.rightMargin = rightGap;
                    spacer.setLayoutParams(slp);
                }
            }
        }

        ImageView playBtn = stockPlayPauseRef.get();
        if (playBtn != null) {
            if (lastTintedPlayBtnRef.get() != playBtn || lastPlayBtnTintColor != contentColor) {
                lastTintedPlayBtnRef = new WeakReference<>(playBtn);
                lastPlayBtnTintColor = contentColor;
                playBtn.setImageTintList(ColorStateList.valueOf(contentColor));
            }
            int btnW = Math.round(dpToPx(44f));
            if (playBtn.getLayoutParams() instanceof ViewGroup.MarginLayoutParams plp) {
                int endM = Math.round(dpToPx(4f));
                if (plp.width != btnW || plp.height != pillHPx || plp.rightMargin != endM) {
                    plp.width = btnW;
                    plp.height = pillHPx;
                    plp.rightMargin = endM;
                    playBtn.setLayoutParams(plp);
                }
            }
        }

        TextView titleTv = stockTitleRef.get();
        if (titleTv != null) {
            if (titleTv.getCurrentTextColor() != contentColor) {
                titleTv.setTextColor(contentColor);
            }
            // Apply layout-triggering TextView properties ONLY ONCE per TextView instance (prevents 120Hz requestLayout storm!)
            if (styledTitleTvRef.get() != titleTv) {
                styledTitleTvRef = new WeakReference<>(titleTv);
                titleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
                titleTv.setTypeface(MEDIUM_TYPEFACE);
                titleTv.setSingleLine(true);
                titleTv.setMaxLines(1);
                titleTv.setIncludeFontPadding(false);
                titleTv.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
                if (titleTv.getEllipsize() != TextUtils.TruncateAt.MARQUEE) {
                    titleTv.setEllipsize(TextUtils.TruncateAt.MARQUEE);
                    titleTv.setMarqueeRepeatLimit(-1);
                }
            }
            if (!titleTv.isSelected()) {
                titleTv.setSelected(true);
            }

            // Fixed single-line height prevents MiniplayerLyrics updates from ever bouncing or crushing the wave seekbar
            int titleHeightPx = Math.round(dpToPx(20f));
            ViewGroup.LayoutParams tlp = titleTv.getLayoutParams();
            if (tlp != null && (tlp.width != ViewGroup.LayoutParams.MATCH_PARENT || tlp.height != titleHeightPx)) {
                tlp.width = ViewGroup.LayoutParams.MATCH_PARENT;
                tlp.height = titleHeightPx;
                titleTv.setLayoutParams(tlp);
            }

            View subtitle = (SUBTITLE_ID != 0) ? stockMini.findViewById(SUBTITLE_ID) : null;
            int subVis = prefShowWaveSeekbar ? View.GONE : View.VISIBLE;
            if (subtitle != null && subtitle.getParent() instanceof View subRow && subRow != titleTv.getParent()) {
                if (subRow.getVisibility() != subVis) subRow.setVisibility(subVis);
            }
            if (subtitle != null) {
                if (subtitle.getVisibility() != subVis) subtitle.setVisibility(subVis);
                if (!prefShowWaveSeekbar && subtitle instanceof TextView stv) {
                    int subColor = withAlpha(contentColor, 190);
                    if (stv.getCurrentTextColor() != subColor) {
                        stv.setTextColor(subColor);
                    }
                    if (styledSubtitleTvRef.get() != stv) {
                        styledSubtitleTvRef = new WeakReference<>(stv);
                        stv.setSingleLine(true);
                        stv.setMaxLines(1);
                        stv.setEllipsize(TextUtils.TruncateAt.END);
                    }
                }
            }

            if (titleTv.getParent() instanceof LinearLayout textCol) {
                if (textCol.getGravity() != Gravity.CENTER_VERTICAL) {
                    textCol.setGravity(Gravity.CENTER_VERTICAL);
                }
                ViewGroup.LayoutParams clp = textCol.getLayoutParams();
                if (clp != null && clp.height != ViewGroup.LayoutParams.MATCH_PARENT) {
                    clp.height = ViewGroup.LayoutParams.MATCH_PARENT;
                    textCol.setLayoutParams(clp);
                }
                int leftPad = showArtNow ? 0 : Math.round(dpToPx(14f));
                int rightPad = Math.round(dpToPx(6f));
                if (textCol.getPaddingLeft() != leftPad || textCol.getPaddingRight() != rightPad) {
                    textCol.setPadding(leftPad, 0, rightPad, 0);
                }
                M3NavigationViews.MiniWaveSeekBarView waveView = waveSeekBarRef.get();
                if (waveView == null || waveView.getParent() != textCol) {
                    if (waveView != null && waveView.getParent() instanceof ViewGroup oldP) {
                        oldP.removeView(waveView);
                    }
                    waveView = new M3NavigationViews.MiniWaveSeekBarView(textCol.getContext());
                    LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, Math.round(dpToPx(14f)));
                    wlp.topMargin = Math.round(dpToPx(2f));
                    textCol.addView(waveView, wlp);
                    waveSeekBarRef = new WeakReference<>(waveView);
                }
                int waveVis = prefShowWaveSeekbar ? View.VISIBLE : View.GONE;
                if (waveView.getVisibility() != waveVis) waveView.setVisibility(waveVis);
                if (prefShowWaveSeekbar) {
                    waveView.update(trackProgress, isPlaying, contentColor);
                }
            }
        }

        // 5b. Clean right-side swipe residue gradient / controls backdrop & hide all swipe-item singer names
        if (collapseRatio > 0.05f && !isPlayerParkedEmpty) {
            cleanMiniplayerSwipeArtifacts(
                    playerPage, stockMini, artContainer, playBtn, titleTv, pillH, contentColor, collapseRatio
            );
        } else {
            restoreMiniSwipeVisualArtifacts();
        }

        // 6. Miniplayer-only album art alignment, square-crop & rounded corners (Now Playing stays 100% untouched)
        if (artContainer != null) {
            float curTx = artContainer.getTranslationX();
            float curTy = artContainer.getTranslationY();
            float curSx = artContainer.getScaleX();
            if (Float.isNaN(lastSetArtTx) || Math.abs(curTx - lastSetArtTx) > 1e-4f) {
                lastRawArtTx = curTx;
            }
            if (Float.isNaN(lastSetArtTy) || Math.abs(curTy - lastSetArtTy) > 1e-4f) {
                lastRawArtTy = curTy;
            }
            if (Float.isNaN(lastSetArtScale) || Math.abs(curSx - lastSetArtScale) > 1e-5f) {
                lastRawArtScale = curSx;
            }

            if (collapseRatio <= 0.0005f || isPlayerParkedEmpty) {
                // Leave Now Playing album art completely untouched so audio/video switching and native styling remain intact
                if (artContainer.getAlpha() != 1f) {
                    artContainer.setAlpha(1f);
                }
                if (!Float.isNaN(lastSetArtScale)) {
                    float activeScale = Float.isNaN(lastRawArtScale) ? 1f : lastRawArtScale;
                    artContainer.setScaleX(activeScale);
                    artContainer.setScaleY(activeScale);
                    lastSetArtScale = Float.NaN;
                }
                if (!Float.isNaN(lastSetArtTx)) {
                    if (Math.abs(curTx - lastSetArtTx) <= 1e-4f && !Float.isNaN(lastRawArtTx)) {
                        artContainer.setTranslationX(lastRawArtTx);
                    }
                    lastSetArtTx = Float.NaN;
                }
                if (!Float.isNaN(lastSetArtTy)) {
                    if (Math.abs(curTy - lastSetArtTy) <= 1e-4f && !Float.isNaN(lastRawArtTy)) {
                        artContainer.setTranslationY(lastRawArtTy);
                    }
                    lastSetArtTy = Float.NaN;
                }
                restoreArtOutline(artContainer);
            } else {
                artContainer.setAlpha(prefShowAlbumArt ? 1f : (1f - collapseRatio));

                int artW = artContainer.getWidth();
                int artH = artContainer.getHeight();
                int padLArt = artContainer.getPaddingLeft();
                int padTArt = artContainer.getPaddingTop();
                int padRArt = artContainer.getPaddingRight();
                int padBArt = artContainer.getPaddingBottom();
                int availArtW = Math.max(0, artW - padLArt - padRArt);
                int availArtH = Math.max(0, artH - padTArt - padBArt);
                int minSide = Math.min(availArtW, availArtH);
                int cropL = padLArt + ((availArtW > minSide) ? (availArtW - minSide) / 2 : 0);
                int cropT = padTArt + ((availArtH > minSide) ? (availArtH - minSide) / 2 : 0);

                // Compute centered non-black square crop strictly in artContainer coords (zero mutations to child ImageViews)
                int[] miniSquare = M3AlbumArtCropHelper.computeMiniplayerArtSquareCrop(artContainer, cropL, cropT, minSide);
                int miniCropL = miniSquare[0];
                int miniCropT = miniSquare[1];
                int miniCropR = miniSquare[2];
                int miniCropB = miniSquare[3];
                int miniSide = Math.max(0, miniCropR - miniCropL);

                float miniCornerPx = dpToPx(Math.max(0, Math.min(28, prefMiniArtRadiusDp)));

                // Always compute live target resting transform for the current track (no stale cached offsets across songs)
                float rawTx = Float.isNaN(lastRawArtTx) ? curTx : lastRawArtTx;
                float rawTy = Float.isNaN(lastRawArtTy) ? curTy : lastRawArtTy;
                float rawScale = Math.max(0.05f, lastRawArtScale);

                float targetMinScale = (miniSide > 0)
                        ? Math.max(0.08f, Math.min(4.0f, artSize / (float) miniSide))
                        : 1f;
                float visualSide = (miniSide > 0) ? (miniSide * targetMinScale) : artSize;
                int relArtLeft = computeRelativeLeft(artContainer, playerPage);
                int relArtTop = computeRelativeTop(artContainer, playerPage);
                int artBaseLeft = (relArtLeft != Integer.MIN_VALUE) ? relArtLeft : artContainer.getLeft();
                int artBaseTop = (relArtTop != Integer.MIN_VALUE) ? relArtTop : artContainer.getTop();
                float targetMinTx = localMiniL + artInset - artBaseLeft - miniCropL * targetMinScale;
                float targetMinTy = Math.max(0f, (pillH - visualSide) * 0.5f) - artBaseTop - miniCropT * targetMinScale;

                // Record WatchWhileLayout's true settled resting transform only once collapseRatio reaches 1.0
                if (collapseRatio >= 0.9995f) {
                    stockRestArtScale = rawScale;
                    stockRestArtTx = rawTx;
                    stockRestArtTy = rawTy;
                    hasStockRestArt = true;
                }

                // Single C1-continuous curve from expanded (0.0) to minimized (1.0) with zero 0.99f snap cliff
                float appliedScale;
                float appliedTx;
                float appliedTy;
                if (hasStockRestArt) {
                    float liveScaleRatio = targetMinScale / Math.max(0.05f, stockRestArtScale);
                    float liveOffsetX = targetMinTx - stockRestArtTx;
                    float liveOffsetY = targetMinTy - stockRestArtTy;

                    float baseScale = rawScale * lerp(1f, liveScaleRatio, collapseRatio);
                    float baseTx = rawTx + liveOffsetX * collapseRatio;
                    float baseTy = rawTy + liveOffsetY * collapseRatio;

                    float endBlend = smoothstep(0.94f, 1.0f, collapseRatio);
                    appliedScale = lerp(baseScale, targetMinScale, endBlend);
                    appliedTx = lerp(baseTx, targetMinTx, endBlend);
                    appliedTy = lerp(baseTy, targetMinTy, endBlend);
                } else {
                    float blend = smoothstep(0f, 1f, collapseRatio);
                    appliedScale = lerp(rawScale, targetMinScale, blend);
                    appliedTx = lerp(rawTx, targetMinTx, blend);
                    appliedTy = lerp(rawTy, targetMinTy, blend);
                }

                if (artContainer.getPivotX() != 0f) artContainer.setPivotX(0f);
                if (artContainer.getPivotY() != 0f) artContainer.setPivotY(0f);
                if (Math.abs(artContainer.getScaleX() - appliedScale) > 1e-4f) artContainer.setScaleX(appliedScale);
                if (Math.abs(artContainer.getScaleY() - appliedScale) > 1e-4f) artContainer.setScaleY(appliedScale);
                if (Math.abs(artContainer.getTranslationX() - appliedTx) > 0.1f) artContainer.setTranslationX(appliedTx);
                if (Math.abs(artContainer.getTranslationY() - appliedTy) > 0.1f) artContainer.setTranslationY(appliedTy);
                lastSetArtScale = appliedScale;
                lastSetArtTx = appliedTx;
                lastSetArtTy = appliedTy;

                if (miniSide > 0 && collapseRatio > 0.02f) {
                    int cl = Math.round(lerp(0f, miniCropL, collapseRatio));
                    int ct = Math.round(lerp(0f, miniCropT, collapseRatio));
                    int cr = Math.round(lerp(artW, miniCropR, collapseRatio));
                    int cb = Math.round(lerp(artH, miniCropB, collapseRatio));
                    float localCornerPx = miniCornerPx / Math.max(0.08f, appliedScale);
                    applyMiniArtOutline(artContainer, cl, ct, cr, cb, localCornerPx);
                } else {
                    restoreArtOutline(artContainer);
                }
            }
        }
    }

    private static void applyMiniArtOutline(View artContainer, int l, int t, int r, int b, float localCornerPx) {
        ViewOutlineProvider current = artContainer.getOutlineProvider();
        boolean providerChanged = (current != artOutlineProvider);
        if (providerChanged) {
            origArtOutlineTargetRef = new WeakReference<>(artContainer);
            origArtOutlineProvider = current;
            origArtClipToOutline = artContainer.getClipToOutline();
            artContainer.setOutlineProvider(artOutlineProvider);
        }
        boolean boundsChanged = l != lastArtOutlineL || t != lastArtOutlineT
                || r != lastArtOutlineR || b != lastArtOutlineB
                || Math.abs(localCornerPx - lastArtOutlineCorner) > 0.1f;
        if (providerChanged || boundsChanged) {
            lastArtOutlineL = l;
            lastArtOutlineT = t;
            lastArtOutlineR = r;
            lastArtOutlineB = b;
            lastArtOutlineCorner = localCornerPx;
            artOutlineProvider.set(l, t, r, b, localCornerPx);
            if (!artContainer.getClipToOutline()) {
                artContainer.setClipToOutline(true);
            }
            artContainer.invalidateOutline();
        } else if (!artContainer.getClipToOutline()) {
            artContainer.setClipToOutline(true);
        }
    }

    // Restores YouTube Music's original Now Playing album-art outline provider and clipping state.
    private static void restoreArtOutline(@Nullable View artContainer) {
        if (artContainer == null) return;
        lastArtOutlineL = Integer.MIN_VALUE;
        if (artContainer.getOutlineProvider() == artOutlineProvider) {
            if (origArtOutlineTargetRef.get() == artContainer && origArtOutlineProvider != null) {
                artContainer.setOutlineProvider(origArtOutlineProvider);
                artContainer.setClipToOutline(origArtClipToOutline);
            } else {
                artContainer.setOutlineProvider(ViewOutlineProvider.BACKGROUND);
                artContainer.setClipToOutline(false);
            }
            artContainer.invalidateOutline();
        }
    }

    @Nullable
    static int[] computeRelativeBounds(View child, View ancestor) {
        int l = child.getLeft();
        int t = child.getTop();
        int w = child.getWidth();
        int h = child.getHeight();
        ViewParent p = child.getParent();
        int hops = 0;
        while (p instanceof View pv && pv != ancestor && hops < 12) {
            l += pv.getLeft() - pv.getScrollX();
            t += pv.getTop() - pv.getScrollY();
            p = pv.getParent();
            hops++;
        }
        if (p != ancestor) return null;
        return new int[]{l, t, l + w, t + h};
    }

    private static void hideNativeMiniplayerProgressResidue(View playerPage, int overlayW, float pillH, float collapseRatio) {
        // Fast O(k) re-enforcement on already-tracked native progress bars
        for (View bar : hiddenNativeBars) {
            if (bar != null) {
                suppressNativeBarView(bar);
            }
        }
        long now = SystemClock.uptimeMillis();
        boolean transitioning = collapseRatio > 0.01f && collapseRatio < 0.99f;
        boolean scrollingNow = (now - lastScrollActivityMs) < SCROLL_SETTLE_MS;
        if (!transitioning && !hiddenNativeBars.isEmpty()
                && (scrollingNow || (now - lastResidueScanMs) < RESIDUE_SCAN_INTERVAL_MS)) {
            return;
        }
        lastResidueScanMs = now;

        int maxBandY = Math.round(pillH + dpToPx(28f));

        // 1. Direct known resource IDs inside player_page
        for (int id : NATIVE_MINI_BAR_IDS) {
            if (id == 0) continue;
            View v = playerPage.findViewById(id);
            if (v != null && isInsideMiniplayerBand(v, playerPage, maxBandY)) {
                suppressNativeBarView(v);
            }
        }

        // 2. Directly suppress obfuscated native miniplayer seekbar (e.g. nvf{0,0-1080,213} inside player_top_section)
        View topSection = (PLAYER_TOP_SECTION_ID != 0) ? playerPage.findViewById(PLAYER_TOP_SECTION_ID) : null;
        if (topSection instanceof ViewGroup topVg) {
            for (int i = 0; i < topVg.getChildCount(); i++) {
                View child = topVg.getChildAt(i);
                if (child == null || child instanceof ViewGroup
                        || child instanceof M3NavigationViews.MiniWaveSeekBarView
                        || child instanceof M3NavigationViews.MiniBlurBackdropView
                        || M3NowPlayingAmbientController.isAmbientView(child)) {
                    continue;
                }
                int cid = child.getId();
                if (cid != View.NO_ID && (cid == MINI_SPACER_ID || cid == WATCH_FRAGMENT_CONTAINER_ID)) {
                    continue;
                }
                suppressNativeBarView(child);
            }
            suppressNativeMiniBarsRecursive(topVg, playerPage, overlayW, maxBandY, 0, 6);
        } else if (topSection != null) {
            suppressNativeMiniBarsRecursive(topSection, playerPage, overlayW, maxBandY, 0, 6);
        }
        View bottomLayer = (PLAYER_BOTTOM_LAYER_ID != 0) ? playerPage.findViewById(PLAYER_BOTTOM_LAYER_ID) : null;
        if (bottomLayer != null) {
            suppressNativeMiniBarsRecursive(bottomLayer, playerPage, overlayW, maxBandY, 0, 4);
        } else {
            suppressNativeMiniBarsRecursive(playerPage, playerPage, overlayW, maxBandY, 0, 3);
        }
    }

    private static void suppressNativeMiniBarsRecursive(
            View view, View playerPage, int overlayW, int maxBandY, int depth, int maxDepth
    ) {
        if (view == null || depth > maxDepth) return;
        if (view instanceof M3NavigationViews.MiniWaveSeekBarView
                || view instanceof M3NavigationViews.MiniBlurBackdropView
                || M3NowPlayingAmbientController.isAmbientView(view)) return;
        int id = view.getId();
        if (id != View.NO_ID && (id == MINI_SPACER_ID || id == WATCH_FRAGMENT_CONTAINER_ID)) return;

        if (isNativeMiniProgressOrDivider(view, playerPage, overlayW, maxBandY)) {
            suppressNativeBarView(view);
            return;
        }
        if (view instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                suppressNativeMiniBarsRecursive(vg.getChildAt(i), playerPage, overlayW, maxBandY, depth + 1, maxDepth);
            }
        }
    }

    private static boolean isNativeMiniProgressOrDivider(View view, View playerPage, int overlayW, int maxBandY) {
        if (!isInsideMiniplayerBand(view, playerPage, maxBandY)) return false;

        String resName = getSafeResEntryName(view);
        if (resName.contains("time_bar") || resName.contains("scrubber_time")) return false;

        if (view instanceof ProgressBar pb) {
            return !pb.isIndeterminate();
        }
        if (resName.contains("progress") || resName.contains("mini_player_scrim") || resName.contains("divider")) {
            return !(view instanceof ViewGroup);
        }
        // Thin horizontal bar view (1px..8dp tall, wide) inside the miniplayer band
        if (!(view instanceof ViewGroup) && !(view instanceof TextView) && !(view instanceof ImageView)) {
            int h = view.getHeight();
            int w = view.getWidth();
            return h >= 1 && h <= Dim.dp(8) && w >= overlayW * 0.35f;
        }
        return false;
    }

    private static boolean isInsideMiniplayerBand(View view, View playerPage, int maxBandY) {
        int top = 0;
        View cur = view;
        int hops = 0;
        while (cur != null && cur != playerPage && hops < 16) {
            top += cur.getTop();
            ViewParent p = cur.getParent();
            if (!(p instanceof View pv)) return false;
            cur = pv;
            hops++;
        }
        return cur == playerPage && top >= -Dim.dp(8) && top <= maxBandY;
    }

    private static void suppressNativeBarView(View v) {
        if (v.getAlpha() != 0f) v.setAlpha(0f);
        if (v.getScaleY() != 0f) v.setScaleY(0f);
        if (v.getTranslationY() != 10000f) v.setTranslationY(10000f);
        if (!v.getClipBounds(tmpMiniClipRect) || !tmpMiniClipRect.isEmpty()) {
            v.setClipBounds(EMPTY_CLIP);
        }
        hiddenNativeBars.add(v);
    }

    private static void restoreNativeMiniplayer(@Nullable View playerPage, ViewGroup stockMini) {
        if (!nativeMiniStyled) return;
        nativeMiniStyled = false;
        resetCollapsedTracking();
        lastRawArtTx = Float.NaN;
        lastRawArtTy = Float.NaN;
        lastSetArtTx = Float.NaN;
        lastSetArtTy = Float.NaN;
        hasStockRestArt = false;
        lastRawArtScale = 1f;
        lastSetArtScale = Float.NaN;

        if (playerPage != null) {
            playerPage.setAlpha(1f);
            playerPage.setTranslationY(0f);
            playerPage.setClipToOutline(false);
            playerPage.setOutlineProvider(ViewOutlineProvider.BACKGROUND);
            if (playerPage.getBackground() != null) {
                playerPage.getBackground().mutate().setAlpha(255);
            }
            View artContainer = (WATCH_FRAGMENT_CONTAINER_ID != 0)
                    ? playerPage.findViewById(WATCH_FRAGMENT_CONTAINER_ID) : null;
            if (artContainer != null) {
                artContainer.setAlpha(1f);
                artContainer.setScaleX(1f);
                artContainer.setScaleY(1f);
                restoreArtOutline(artContainer);
            }
            M3AlbumArtCropHelper.clearCache();
        }
        M3NowPlayingAmbientController.hideAndRestore();

        for (View bar : hiddenNativeBars) {
            if (bar != null) {
                bar.setAlpha(1f);
                bar.setScaleY(1f);
                bar.setClipBounds(null);
                bar.setTranslationY(0f);
            }
        }
        hiddenNativeBars.clear();

        restoreMiniSwipeVisualArtifacts();
        restoreHiddenMiniSubtitles();

        M3NavigationViews.MiniBlurBackdropView blurView = miniBlurViewRef.get();
        if (blurView != null) blurView.setVisibility(View.GONE);
        M3NavigationViews.MiniWaveSeekBarView waveView = waveSeekBarRef.get();
        if (waveView != null) waveView.setVisibility(View.GONE);

        stockMini.setPadding(0, 0, 0, 0);
        if (origMiniHeight > 0 && stockMini.getLayoutParams() != null) {
            stockMini.getLayoutParams().height = origMiniHeight;
            stockMini.requestLayout();
        }
        if (origTopSectionHeight > 0 && playerPage != null && PLAYER_TOP_SECTION_ID != 0) {
            View topSection = playerPage.findViewById(PLAYER_TOP_SECTION_ID);
            if (topSection != null && topSection.getLayoutParams() != null
                    && topSection.getLayoutParams().height != origTopSectionHeight) {
                topSection.getLayoutParams().height = origTopSectionHeight;
                topSection.requestLayout();
            }
        }
        setViewVisibilityById(stockMini, MEDIA_ROUTE_CONTAINER_ID, View.VISIBLE);
        ensureOfficialSettingsResolved();
        setViewVisibilityById(stockMini, PREV_BTN_ID,
                isOfficialBooleanEnabled(optMiniplayerPreviousButton) ? View.VISIBLE : View.GONE);
        setViewVisibilityById(stockMini, NEXT_BTN_ID,
                isOfficialBooleanEnabled(optMiniplayerNextButton) ? View.VISIBLE : View.GONE);
        View subtitle = (SUBTITLE_ID != 0) ? stockMini.findViewById(SUBTITLE_ID) : null;
        if (subtitle != null && subtitle.getParent() instanceof View subRow) {
            subRow.setVisibility(View.VISIBLE);
            subtitle.setVisibility(View.VISIBLE);
        }
    }

    private static void cleanMiniplayerSwipeArtifacts(
            View playerPage,
            ViewGroup stockMini,
            @Nullable View artContainer,
            @Nullable ImageView playBtn,
            @Nullable TextView primaryTitleTv,
            float pillH,
            int contentColor,
            float collapseRatio
    ) {
        // Fast O(k) re-enforcement on tracked subtitles & overlays every frame
        if (prefShowWaveSeekbar && !hiddenMiniSubtitles.isEmpty()) {
            for (View prevSub : hiddenMiniSubtitles) {
                if (prevSub != null && prevSub.getVisibility() != View.GONE) {
                    prevSub.setVisibility(View.GONE);
                }
            }
        }
        long now = SystemClock.uptimeMillis();
        boolean transitioning = collapseRatio > 0.05f && collapseRatio < 0.99f;
        boolean scrollingNow = (now - lastScrollActivityMs) < SCROLL_SETTLE_MS;
        if (!transitioning && (scrollingNow || (now - lastSwipeCleanMs) < SWIPE_CLEAN_INTERVAL_MS)) {
            return;
        }
        lastSwipeCleanMs = now;

        int maxBandY = Math.round(pillH + dpToPx(20f));
        boolean hasPlayBounds = false;
        int playScreenL = 0;
        int playScreenR = 0;
        if (playBtn != null && playBtn.getWidth() > 0 && playBtn.getHeight() > 0 && playBtn.isShown()) {
            playBtn.getLocationOnScreen(tmpLoc);
            playScreenL = tmpLoc[0];
            playScreenR = playScreenL + playBtn.getWidth();
            hasPlayBounds = true;
        }

        // Mute any opaque/gradient backdrop on playBtn and its controls container chain up to playerPage
        View chain = playBtn;
        int chainHops = 0;
        while (chain != null && chain != playerPage && chainHops < 8) {
            muteViewBackdropsForMini(chain);
            disableSolidMiniFadingEdge(chain);
            ViewParent p = chain.getParent();
            chain = (p instanceof View pv) ? pv : null;
            chainHops++;
        }

        List<TextView> bandTextViews = new ArrayList<>();
        View topSection = (PLAYER_TOP_SECTION_ID != 0) ? playerPage.findViewById(PLAYER_TOP_SECTION_ID) : null;
        if (topSection != null) {
            scanMiniSwipeArtifactsRecursive(
                    topSection, playerPage, stockMini, artContainer, playBtn,
                    maxBandY, pillH, hasPlayBounds, playScreenL, playScreenR,
                    false, bandTextViews, 0, 10
            );
        }
        if (topSection == null || !isDescendantOf(stockMini, topSection)) {
            scanMiniSwipeArtifactsRecursive(
                    stockMini, playerPage, stockMini, artContainer, playBtn,
                    maxBandY, pillH, hasPlayBounds, playScreenL, playScreenR,
                    false, bandTextViews, 0, 10
            );
        }

        // Also check direct overlay children of playerPage in the miniplayer band (e.g. standalone gradient scrims)
        if (playerPage instanceof ViewGroup ppVg) {
            for (int i = 0; i < ppVg.getChildCount(); i++) {
                View child = ppVg.getChildAt(i);
                if (child == null || child == topSection || child == stockMini || child == artContainer
                        || child instanceof M3NavigationViews.MiniBlurBackdropView
                        || child instanceof M3NavigationViews.MiniWaveSeekBarView
                        || M3NowPlayingAmbientController.isAmbientView(child)) {
                    continue;
                }
                if (isInsideMiniplayerBand(child, playerPage, maxBandY)) {
                    String resName = getSafeResEntryName(child);
                    if (isMiniGradientOrScrimName(resName)
                            || (!(child instanceof ViewGroup) && !(child instanceof TextView) && !child.isClickable())) {
                        suppressMiniOverlayView(child);
                    }
                }
            }
        }

        // Hide ALL singer/artist subtitle views across resting miniplayer and horizontal swipe transition pages
        if (!prefShowWaveSeekbar) {
            restoreHiddenMiniSubtitles();
            for (TextView tv : bandTextViews) {
                if (isExplicitMiniSubtitle(tv)) {
                    tv.setTextColor(withAlpha(contentColor, 190));
                    tv.setSingleLine(true);
                    tv.setMaxLines(1);
                    tv.setEllipsize(TextUtils.TruncateAt.END);
                }
            }
            return;
        }

        // 1. Re-enforce any previously tracked subtitle views that YouTube Music re-showed on bind/swipe
        for (View prevSub : hiddenMiniSubtitles) {
            if (prevSub != null && prevSub.getVisibility() != View.GONE) {
                prevSub.setVisibility(View.GONE);
            }
        }

        // 2. Hide all explicit subtitle/artist/byline TextViews (works before layout & across all swipe ViewHolders)
        for (TextView tv : bandTextViews) {
            if (isExplicitMiniSubtitle(tv)) {
                hideMiniSubtitleAndRow(tv, primaryTitleTv);
            }
        }

        // 3. Structural check: hide secondary TextView rows inside vertical LinearLayouts (catches obfuscated/NO_ID swipe items)
        for (TextView tv : bandTextViews) {
            if (tv.getVisibility() == View.GONE || isExplicitMiniTitle(tv)) continue;
            if (isSecondaryTextInVerticalStack(tv)) {
                hideMiniSubtitleAndRow(tv, primaryTitleTv);
            }
        }

        // 4. Coordinate check: hide any TextView positioned vertically underneath another TextView in the same column
        int count = bandTextViews.size();
        if (count >= 2) {
            int[] rects = new int[count * 4];
            boolean[] valid = new boolean[count];
            for (int i = 0; i < count; i++) {
                TextView tv = bandTextViews.get(i);
                if (tv.getVisibility() == View.VISIBLE && tv.getWidth() > 0 && tv.getHeight() > 0) {
                    tv.getLocationOnScreen(tmpLoc);
                    rects[i * 4] = tmpLoc[0];
                    rects[i * 4 + 1] = tmpLoc[1];
                    rects[i * 4 + 2] = tmpLoc[0] + tv.getWidth();
                    rects[i * 4 + 3] = tmpLoc[1] + tv.getHeight();
                    valid[i] = true;
                }
            }
            float minTopDelta = dpToPx(6f);
            float maxBottomOverlap = dpToPx(8f);
            float horizSlop = dpToPx(12f);
            for (int i = 0; i < count; i++) {
                if (!valid[i]) continue;
                TextView tvB = bandTextViews.get(i);
                if (tvB.getVisibility() == View.GONE || isExplicitMiniTitle(tvB)) continue;
                int bL = rects[i * 4];
                int bT = rects[i * 4 + 1];
                int bR = rects[i * 4 + 2];
                for (int j = 0; j < count; j++) {
                    if (i == j || !valid[j]) continue;
                    TextView tvA = bandTextViews.get(j);
                    if (tvA.getVisibility() != View.VISIBLE || TextUtils.isEmpty(tvA.getText())) continue;
                    int aL = rects[j * 4];
                    int aT = rects[j * 4 + 1];
                    int aR = rects[j * 4 + 2];
                    int aB = rects[j * 4 + 3];
                    boolean isBelow = bT >= aT + minTopDelta && bT >= aB - maxBottomOverlap;
                    boolean overlapsX = Math.min(aR, bR) > Math.max(aL, bL) - horizSlop;
                    if (isBelow && overlapsX) {
                        hideMiniSubtitleAndRow(tvB, primaryTitleTv);
                        break;
                    }
                }
            }
        }
    }

    private static void scanMiniSwipeArtifactsRecursive(
            View view,
            View playerPage,
            ViewGroup stockMini,
            @Nullable View artContainer,
            @Nullable ImageView playBtn,
            int maxBandY,
            float pillH,
            boolean hasPlayBounds,
            int playScreenL,
            int playScreenR,
            boolean hasClippedSwipeAncestor,
            List<TextView> bandTextViews,
            int depth,
            int maxDepth
    ) {
        if (view == null || depth > maxDepth) return;
        if (view instanceof M3NavigationViews.MiniBlurBackdropView
                || view instanceof M3NavigationViews.MiniWaveSeekBarView
                || M3NowPlayingAmbientController.isAmbientView(view)) {
            return;
        }
        int id = view.getId();
        if (view == artContainer || (id != View.NO_ID && (id == WATCH_FRAGMENT_CONTAINER_ID || id == MINI_SPACER_ID))) {
            return;
        }

        boolean inBand = isInsideMiniplayerBand(view, playerPage, maxBandY);
        if (view instanceof ViewGroup vg) {
            boolean clippedHere = hasClippedSwipeAncestor;
            if (inBand) {
                muteViewBackdropsForMini(vg);
                disableSolidMiniFadingEdge(vg);

                // If a swipe container extends behind playBtn, clip its drawing right at playBtn's left edge
                // so track text never collides with the play icon after removing the opaque maroon backdrop
                if (!clippedHere && hasPlayBounds && playBtn != null
                        && !isDescendantOf(playBtn, vg)
                        && (artContainer == null || (vg != artContainer && !isDescendantOf(artContainer, vg)))
                        && vg.getVisibility() == View.VISIBLE && vg.getWidth() > 0 && vg.getHeight() > 0) {
                    String cls = vg.getClass().getName();
                    boolean looksLikeSwipeHost = cls.contains("RecyclerView")
                            || cls.contains("ViewPager")
                            || cls.contains("HorizontalScrollView")
                            || cls.contains("Swipe")
                            || (vg.getParent() == stockMini && containsAnyTextView(vg, 0));
                    if (looksLikeSwipeHost) {
                        vg.getLocationOnScreen(tmpLoc);
                        int vL = tmpLoc[0];
                        int vR = vL + vg.getWidth();
                        if (vL < playScreenL - dpToPx(8f) && vR > playScreenL + dpToPx(2f)) {
                            int clipW = Math.max(0, playScreenL - vL);
                            int sx = vg.getScrollX();
                            int sy = vg.getScrollY();
                            int targetR = sx + clipW;
                            int targetB = sy + vg.getHeight();
                            boolean needsUpdate = true;
                            if (vg.getClipBounds(tmpMiniClipRect)) {
                                needsUpdate = tmpMiniClipRect.left != sx || tmpMiniClipRect.top != sy
                                        || tmpMiniClipRect.right != targetR || tmpMiniClipRect.bottom != targetB;
                            }
                            if (needsUpdate) {
                                tmpMiniClipRect.set(sx, sy, targetR, targetB);
                                vg.setClipBounds(tmpMiniClipRect);
                            }
                            clippedMiniSwipeContainers.add(vg);
                            clippedHere = true;
                        } else if (clippedMiniSwipeContainers.remove(vg)) {
                            vg.setClipBounds(null);
                        }
                    }
                }
            }
            for (int i = 0; i < vg.getChildCount(); i++) {
                scanMiniSwipeArtifactsRecursive(
                        vg.getChildAt(i), playerPage, stockMini, artContainer, playBtn,
                        maxBandY, pillH, hasPlayBounds, playScreenL, playScreenR,
                        clippedHere, bandTextViews, depth + 1, maxDepth
                );
            }
            return;
        }

        if (!inBand) return;
        if (view instanceof SurfaceView || view instanceof TextureView) return;
        disableSolidMiniFadingEdge(view);

        if (view instanceof TextView tv) {
            muteViewBackdropsForMini(tv);
            bandTextViews.add(tv);
            return;
        }

        if (view == playBtn || (id != View.NO_ID && id == PLAY_PAUSE_ID)) {
            muteViewBackdropsForMini(view);
            return;
        }
        if (view instanceof ProgressBar) return;

        muteViewBackdropsForMini(view);
        String resName = getSafeResEntryName(view);
        if (isMiniGradientOrScrimName(resName)) {
            suppressMiniOverlayView(view);
            return;
        }

        if (view instanceof ImageView iv) {
            Drawable imgD = iv.getDrawable();
            if (imgD instanceof GradientDrawable
                    || imgD instanceof ColorDrawable
                    || imgD instanceof ShapeDrawable
                    || imgD instanceof PaintDrawable) {
                suppressMiniOverlayView(iv);
                return;
            }
            int w = iv.getWidth();
            int h = iv.getHeight();
            // Tall narrow vertical gradient strip (e.g. fade_right drawable next to play button)
            if (w > 0 && h > 0 && w <= Dim.dp(48) && h >= pillH * 0.55f && h >= w * 1.2f) {
                suppressMiniOverlayView(iv);
                return;
            }
            if (iv.isClickable()) return;
            // Non-art overlay ImageView sitting over/right next to playBtn (never touch swipe-item album art)
            if (hasPlayBounds && w > 0 && h > 0 && !isSiblingOfTextView(iv)) {
                iv.getLocationOnScreen(tmpLoc);
                int vL = tmpLoc[0];
                int vR = vL + w;
                if (vL >= playScreenL - Dim.dp(24) && vR >= playScreenL + Dim.dp(8) && vR <= playScreenR + Dim.dp(24)) {
                    suppressMiniOverlayView(iv);
                }
            }
        } else if (!view.isClickable()) {
            // Non-clickable plain or custom leaf View (gradient/scrim/fade overlay)
            if (view.getClass() != View.class || view.getBackground() != null
                    || (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && view.getForeground() != null)) {
                suppressMiniOverlayView(view);
            }
        }
    }

    private static void muteViewBackdropsForMini(View view) {
        Drawable bg = view.getBackground();
        if (bg != null) {
            muteDrawableForMini(bg);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Drawable fg = view.getForeground();
            if (fg != null) {
                muteDrawableForMini(fg);
            }
        }
    }

    private static void muteDrawableForMini(@Nullable Drawable d) {
        muteDrawableForMini(d, 0);
    }

    private static void muteDrawableForMini(@Nullable Drawable d, int depth) {
        if (d == null || depth > 6) return;
        if (d instanceof RippleDrawable rd) {
            for (int i = 0; i < rd.getNumberOfLayers(); i++) {
                if (rd.getId(i) == android.R.id.mask) continue;
                muteDrawableForMini(rd.getDrawable(i), depth + 1);
            }
            return;
        }
        Drawable m = d.mutate();
        if (!mutedMiniDrawables.containsKey(m)) {
            int origAlpha = m.getAlpha();
            mutedMiniDrawables.put(m, origAlpha > 0 ? origAlpha : 255);
        }
        if (m.getAlpha() != 0) {
            m.setAlpha(0);
        }
        if (m instanceof LayerDrawable ld) {
            for (int i = 0; i < ld.getNumberOfLayers(); i++) {
                if (ld.getId(i) == android.R.id.mask) continue;
                muteDrawableForMini(ld.getDrawable(i), depth + 1);
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && m instanceof DrawableWrapper dw) {
            muteDrawableForMini(dw.getDrawable(), depth + 1);
        } else {
            Drawable current = m.getCurrent();
            if (current != null && current != m) {
                muteDrawableForMini(current, depth + 1);
            }
        }
    }

    private static void suppressMiniOverlayView(View v) {
        muteViewBackdropsForMini(v);
        if (v instanceof ImageView iv && iv.getDrawable() != null) {
            muteDrawableForMini(iv.getDrawable());
        }
        v.setClipBounds(EMPTY_CLIP);
        hiddenMiniOverlayViews.add(v);
    }

    private static void disableSolidMiniFadingEdge(View v) {
        if (v.isHorizontalFadingEdgeEnabled() && (v instanceof ViewGroup || v.getSolidColor() != 0)) {
            v.setHorizontalFadingEdgeEnabled(false);
            disabledMiniFadingEdgeViews.add(v);
        }
    }

    private static void restoreMiniSwipeVisualArtifacts() {
        if (!mutedMiniDrawables.isEmpty()) {
            for (Map.Entry<Drawable, Integer> e : mutedMiniDrawables.entrySet()) {
                Drawable d = e.getKey();
                Integer origAlpha = e.getValue();
                if (d != null && origAlpha != null) {
                    try {
                        d.setAlpha(origAlpha);
                    } catch (Exception ex) {
                        Logger.printException(() -> "restoreMiniSwipeVisualArtifacts alpha failure", ex);
                    }
                }
            }
            mutedMiniDrawables.clear();
        }
        if (!hiddenMiniOverlayViews.isEmpty()) {
            for (View v : hiddenMiniOverlayViews) {
                if (v != null) v.setClipBounds(null);
            }
            hiddenMiniOverlayViews.clear();
        }
        if (!disabledMiniFadingEdgeViews.isEmpty()) {
            for (View v : disabledMiniFadingEdgeViews) {
                if (v != null) v.setHorizontalFadingEdgeEnabled(true);
            }
            disabledMiniFadingEdgeViews.clear();
        }
        if (!clippedMiniSwipeContainers.isEmpty()) {
            for (View v : clippedMiniSwipeContainers) {
                if (v != null) v.setClipBounds(null);
            }
            clippedMiniSwipeContainers.clear();
        }
    }

    private static void restoreHiddenMiniSubtitles() {
        if (!hiddenMiniSubtitles.isEmpty()) {
            for (View v : hiddenMiniSubtitles) {
                if (v != null && v.getVisibility() != View.VISIBLE) {
                    v.setVisibility(View.VISIBLE);
                }
            }
            hiddenMiniSubtitles.clear();
        }
    }

    private static String getSafeResEntryName(View view) {
        int id = view.getId();
        if (id == View.NO_ID) return "";
        try {
            return view.getResources().getResourceEntryName(id).toLowerCase();
        } catch (Resources.NotFoundException ex) {
            Logger.printDebug(() -> "No resource entry name for view id: " + id);
            return "";
        } catch (Exception ex) {
            Logger.printException(() -> "getSafeResEntryName failure", ex);
            return "";
        }
    }

    private static boolean isMiniGradientOrScrimName(String resName) {
        if (resName.isEmpty()) return false;
        return resName.contains("gradient")
                || resName.contains("fade")
                || resName.contains("scrim")
                || resName.contains("shadow")
                || resName.contains("mask")
                || resName.contains("veil")
                || resName.contains("backdrop")
                || resName.contains("curtain")
                || resName.contains("bleed")
                || (resName.contains("overlay") && !resName.contains("overlay_elements"));
    }

    private static boolean isExplicitMiniTitle(TextView tv) {
        int id = tv.getId();
        if (TITLE_ID != 0 && id == TITLE_ID) return true;
        String name = getSafeResEntryName(tv);
        return name.contains("title") && !name.contains("sub");
    }

    private static boolean isExplicitMiniSubtitle(TextView tv) {
        int id = tv.getId();
        if (SUBTITLE_ID != 0 && id == SUBTITLE_ID) return true;
        String name = getSafeResEntryName(tv);
        return name.contains("subtitle")
                || name.contains("sub_title")
                || name.contains("artist")
                || name.contains("byline")
                || name.contains("secondary")
                || name.contains("second_line")
                || name.contains("author")
                || name.contains("channel");
    }

    private static boolean isSecondaryTextInVerticalStack(TextView tv) {
        ViewParent p = tv.getParent();
        if (p instanceof LinearLayout ll && ll.getOrientation() == LinearLayout.VERTICAL) {
            int idx = ll.indexOfChild(tv);
            for (int i = 0; i < idx; i++) {
                if (containsAnyTextView(ll.getChildAt(i), 0)) return true;
            }
        } else if (p instanceof ViewGroup row && row.getParent() instanceof LinearLayout ll
                && ll.getOrientation() == LinearLayout.VERTICAL) {
            int idx = ll.indexOfChild(row);
            for (int i = 0; i < idx; i++) {
                if (containsAnyTextView(ll.getChildAt(i), 0)) return true;
            }
        }
        return false;
    }

    private static void hideMiniSubtitleAndRow(TextView subTv, @Nullable TextView primaryTitleTv) {
        if (subTv.getVisibility() != View.GONE) {
            subTv.setVisibility(View.GONE);
        }
        hiddenMiniSubtitles.add(subTv);
        ViewParent parent = subTv.getParent();
        if (parent instanceof ViewGroup subRow) {
            int rowId = subRow.getId();
            boolean isSharedColumn = (primaryTitleTv != null && subRow == primaryTitleTv.getParent())
                    || (rowId != View.NO_ID && (rowId == MINI_PLAYER_ID || rowId == PLAYER_TOP_SECTION_ID))
                    || containsOtherTextView(subRow, subTv, 0)
                    || containsWavePlayOrArt(subRow, 0);
            if (!isSharedColumn) {
                if (subRow.getVisibility() != View.GONE) {
                    subRow.setVisibility(View.GONE);
                }
                hiddenMiniSubtitles.add(subRow);
            }
        }
    }

    private static boolean containsAnyTextView(@Nullable View v, int depth) {
        if (v == null || depth > 4) return false;
        if (v instanceof TextView) return true;
        if (v instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                if (containsAnyTextView(vg.getChildAt(i), depth + 1)) return true;
            }
        }
        return false;
    }

    private static boolean containsOtherTextView(@Nullable View v, TextView exclude, int depth) {
        if (v == null || depth > 4) return false;
        if (v instanceof TextView && v != exclude) return true;
        if (v instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                if (containsOtherTextView(vg.getChildAt(i), exclude, depth + 1)) return true;
            }
        }
        return false;
    }

    private static boolean containsWavePlayOrArt(@Nullable View v, int depth) {
        if (v == null || depth > 4) return false;
        if (v instanceof M3NavigationViews.MiniWaveSeekBarView) return true;
        int id = v.getId();
        if (id != View.NO_ID && (id == PLAY_PAUSE_ID || id == WATCH_FRAGMENT_CONTAINER_ID || id == MINI_SPACER_ID)) {
            return true;
        }
        if (v instanceof ImageView && v.getWidth() >= Dim.dp(24) && v.getHeight() >= Dim.dp(24)) {
            return true;
        }
        if (v instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                if (containsWavePlayOrArt(vg.getChildAt(i), depth + 1)) return true;
            }
        }
        return false;
    }

    private static boolean isSiblingOfTextView(View v) {
        ViewParent p = v.getParent();
        if (p instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                View child = vg.getChildAt(i);
                if (child != v && containsAnyTextView(child, 0)) return true;
            }
        }
        return false;
    }

    private static void setViewVisibilityById(ViewGroup root, int id, int vis) {
        if (id == 0) return;
        View v = root.findViewById(id);
        if (v != null && v.getVisibility() != vis) v.setVisibility(vis);
    }

    private static void applyFrostedBlurEffect(RenderNode node, int radiusDp) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return;
        float px = Math.max(1f, dpToPx(radiusDp) / (float) BLUR_DOWNSCALE);
        node.setRenderEffect(RenderEffect.createChainEffect(
                RenderEffect.createColorFilterEffect(new ColorMatrixColorFilter(FROSTED_BLUR_MATRIX)),
                RenderEffect.createBlurEffect(px, px, Shader.TileMode.CLAMP)
        ));
    }

    @Nullable
    static RenderNode resolveSearchBlurNode() {
        if (prefSearchBlurRadiusDp <= 0) return null;
        if (prefBlurRadiusDp > 0 && prefSearchBlurRadiusDp == prefBlurRadiusDp) {
            return sharedBackdropBlurNode;
        }
        return searchBackdropBlurNode;
    }

    private static boolean recordSharedBackdropBlur(
            View anchorView,
            View browseContent,
            float topEdge,
            boolean needBarBlur,
            boolean needSearchBlur,
            float collapseRatio
    ) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return false;
        if (!needBarBlur && !needSearchBlur) return false;

        boolean useSharedForSearch = prefBlurRadiusDp > 0 && prefSearchBlurRadiusDp == prefBlurRadiusDp;
        boolean recordBarNode = useSharedForSearch || needBarBlur;
        boolean recordSearchNode = !useSharedForSearch && needSearchBlur;

        boolean configChanged = false;
        if (recordBarNode) {
            if (sharedBackdropBlurNode == null) {
                sharedBackdropBlurNode = new RenderNode("MorpheM3NavigationBlur");
                configChanged = true;
            }
            if (prefBlurRadiusDp != lastConfiguredBlurDp) {
                lastConfiguredBlurDp = prefBlurRadiusDp;
                applyFrostedBlurEffect(sharedBackdropBlurNode, prefBlurRadiusDp);
                configChanged = true;
            }
        }
        if (recordSearchNode) {
            if (searchBackdropBlurNode == null) {
                searchBackdropBlurNode = new RenderNode("MorpheM3SearchBlur");
                configChanged = true;
            }
            if (prefSearchBlurRadiusDp != lastConfiguredSearchBlurDp) {
                lastConfiguredSearchBlurDp = prefSearchBlurRadiusDp;
                applyFrostedBlurEffect(searchBackdropBlurNode, prefSearchBlurRadiusDp);
                configChanged = true;
            }
        }

        int w = anchorView.getWidth();
        int h = anchorView.getHeight();
        if (w <= 0 || h <= 0) return false;

        int nextTopY = Math.max(0, Math.round(topEdge - Dim.dp(16)));
        int blurH = h - nextTopY;
        if (blurH <= 0) return false;

        boolean geometryChanged = Math.abs(collapseRatio - lastBlurCollapseRatio) > 0.002f
                || Math.abs(scrollHideProgress - lastBlurScrollHide) > 0.002f
                || Math.abs(nextTopY - lastBlurTopEdgePx) > 2;
        boolean missingDisplayList = (recordBarNode && (sharedBackdropBlurNode == null || !sharedBackdropBlurNode.hasDisplayList()))
                || (recordSearchNode && (searchBackdropBlurNode == null || !searchBackdropBlurNode.hasDisplayList()));

        long now = SystemClock.uptimeMillis();
        long elapsed = now - lastBlurRecordMs;
        boolean needRecord;
        if (configChanged || missingDisplayList) {
            needRecord = true;
        } else if (backdropBlurDirty || geometryChanged) {
            // While actively scrolling/animating, cap blur re-recording to ~30fps so scroll frames stay locked at 120Hz
            needRecord = elapsed >= BLUR_ACTIVE_INTERVAL_MS;
        } else {
            // Stationary page: reuse cached GPU RenderNode (only periodic refresh for subtle animations/video)
            needRecord = elapsed >= BLUR_IDLE_REFRESH_MS;
        }

        if (!needRecord) {
            return false;
        }

        sharedBlurTopY = nextTopY;
        lastBlurTopEdgePx = nextTopY;
        lastBlurCollapseRatio = collapseRatio;
        lastBlurScrollHide = scrollHideProgress;
        lastBlurRecordMs = now;
        backdropBlurDirty = false;

        int scaledW = Math.max(1, (w + BLUR_DOWNSCALE - 1) / BLUR_DOWNSCALE);
        int scaledH = Math.max(1, (blurH + BLUR_DOWNSCALE - 1) / BLUR_DOWNSCALE);
        float invScale = 1f / (float) BLUR_DOWNSCALE;

        anchorView.getLocationOnScreen(tmpLoc);
        browseContent.getLocationOnScreen(tmpLoc2);
        float dx = tmpLoc[0] - tmpLoc2[0];
        float dy = (tmpLoc[1] + sharedBlurTopY) - tmpLoc2[1];
        int pageBg = getPageBackgroundColor(browseContent);

        isRecordingBlur = true;
        try {
            if (recordBarNode && recordSearchNode) {
                if (sharedBackdropSourceNode == null) {
                    sharedBackdropSourceNode = new RenderNode("MorpheM3BackdropSource");
                }
                sharedBackdropSourceNode.setPosition(0, 0, scaledW, scaledH);
                RecordingCanvas srcCanvas = sharedBackdropSourceNode.beginRecording(scaledW, scaledH);
                try {
                    srcCanvas.drawColor(pageBg);
                    srcCanvas.scale(invScale, invScale);
                    srcCanvas.translate(-dx, -dy);
                    browseContent.draw(srcCanvas);
                } finally {
                    sharedBackdropSourceNode.endRecording();
                }

                sharedBackdropBlurNode.setPosition(0, 0, scaledW, scaledH);
                RecordingCanvas barCanvas = sharedBackdropBlurNode.beginRecording(scaledW, scaledH);
                try {
                    barCanvas.drawRenderNode(sharedBackdropSourceNode);
                } finally {
                    sharedBackdropBlurNode.endRecording();
                }

                searchBackdropBlurNode.setPosition(0, 0, scaledW, scaledH);
                RecordingCanvas searchCanvas = searchBackdropBlurNode.beginRecording(scaledW, scaledH);
                try {
                    searchCanvas.drawRenderNode(sharedBackdropSourceNode);
                } finally {
                    searchBackdropBlurNode.endRecording();
                }
            } else {
                RenderNode targetNode = recordBarNode ? sharedBackdropBlurNode : searchBackdropBlurNode;
                targetNode.setPosition(0, 0, scaledW, scaledH);
                RecordingCanvas rc = targetNode.beginRecording(scaledW, scaledH);
                try {
                    rc.drawColor(pageBg);
                    rc.scale(invScale, invScale);
                    rc.translate(-dx, -dy);
                    browseContent.draw(rc);
                } finally {
                    targetNode.endRecording();
                }
            }
            return true;
        } catch (Exception ex) {
            Logger.printException(() -> "recordSharedBackdropBlur failure", ex);
            return false;
        } finally {
            isRecordingBlur = false;
        }
    }

    private static float resolvePlaybackProgress(View decorView, ViewGroup stockMini, boolean isPlaying) {
        float rawProgress = -1f;

        // Fast O(1) path via cached ProgressBar reference (avoids walking player_page 120 times/sec!)
        ProgressBar cachedPb = cachedProgressBarRef.get();
        if (cachedPb != null && cachedPb.isAttachedToWindow() && !cachedPb.isIndeterminate() && cachedPb.getMax() > 0) {
            rawProgress = (float) cachedPb.getProgress() / (float) cachedPb.getMax();
        } else {
            long now = SystemClock.uptimeMillis();
            if ((now - lastProgressBarScanMs) >= PROGRESS_BAR_SCAN_INTERVAL_MS) {
                lastProgressBarScanMs = now;
                View playerPage = getPlayerPageView(decorView);
                ViewGroup searchRoot = (playerPage instanceof ViewGroup vg) ? vg : stockMini;

                List<ProgressBar> bars = new ArrayList<>();
                collectProgressBars(searchRoot, bars, 0, 10);
                for (ProgressBar pb : bars) {
                    if (!pb.isIndeterminate() && pb.getMax() > 0) {
                        float r = (float) pb.getProgress() / (float) pb.getMax();
                        if (r > 0f && r <= 1f) {
                            rawProgress = r;
                            cachedProgressBarRef = new WeakReference<>(pb);
                            break;
                        } else if (rawProgress < 0f) {
                            rawProgress = r;
                            cachedProgressBarRef = new WeakReference<>(pb);
                        }
                    }
                }

                if (rawProgress <= 0.001f && playerPage instanceof ViewGroup ppVg) {
                    List<TextView> texts = new ArrayList<>();
                    collectViews(ppVg, null, texts, 0, 10);
                    int firstSec = -1;
                    int secondSec = -1;
                    for (TextView tv : texts) {
                        CharSequence cs = tv.getText();
                        if (cs == null || cs.length() < 4 || cs.length() > 8) continue;
                        String s = cs.toString().trim();
                        if (TIME_TEXT_PATTERN.matcher(s).matches()) {
                            int sec = parseTimeSeconds(s);
                            if (sec >= 0) {
                                if (firstSec < 0) firstSec = sec;
                                else if (sec >= firstSec && sec > 0) {
                                    secondSec = sec;
                                    break;
                                }
                            }
                        }
                    }
                    if (firstSec >= 0 && secondSec > 0) {
                        if (firstSec != lastParsedElapsedSec || secondSec != lastParsedTotalSec) {
                            lastParsedElapsedSec = firstSec;
                            lastParsedTotalSec = secondSec;
                            lastElapsedTickTimeMs = now;
                        }
                        float subSec = isPlaying ? Math.min(1f, (now - lastElapsedTickTimeMs) / 1000f) : 0f;
                        rawProgress = Math.max(0f, Math.min(1f, (firstSec + subSec) / (float) secondSec));
                    }
                }
            } else if (lastParsedElapsedSec >= 0 && lastParsedTotalSec > 0) {
                float subSec = isPlaying ? Math.min(1f, (now - lastElapsedTickTimeMs) / 1000f) : 0f;
                rawProgress = Math.max(0f, Math.min(1f, (lastParsedElapsedSec + subSec) / (float) lastParsedTotalSec));
            } else {
                return cachedTrackProgress;
            }
        }

        if (rawProgress < 0f) rawProgress = 0f;
        if (waitingForNewTrackZero) {
            if (rawProgress <= 0.03f || (SystemClock.uptimeMillis() - newTrackStartTimeMs) > 3500L) {
                waitingForNewTrackZero = false;
                cachedTrackProgress = (rawProgress <= 0.03f) ? rawProgress : 0f;
            } else {
                cachedTrackProgress = 0f;
            }
            return cachedTrackProgress;
        }
        cachedTrackProgress = rawProgress;
        return cachedTrackProgress;
    }

    private static int parseTimeSeconds(String timeStr) {
        try {
            String[] parts = timeStr.split(":");
            if (parts.length == 2) return Integer.parseInt(parts[0]) * 60 + Integer.parseInt(parts[1]);
            if (parts.length == 3) return Integer.parseInt(parts[0]) * 3600 + Integer.parseInt(parts[1]) * 60 + Integer.parseInt(parts[2]);
        } catch (NumberFormatException ex) {
            Logger.printDebug(() -> "Invalid time string: " + timeStr);
        }
        return -1;
    }

    private static void collectProgressBars(View view, List<ProgressBar> out, int depth, int maxDepth) {
        if (view == null || depth > maxDepth) return;
        if (view instanceof ProgressBar pb) {
            out.add(pb);
            return;
        }
        if (view instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                collectProgressBars(vg.getChildAt(i), out, depth + 1, maxDepth);
            }
        }
    }

    private static boolean isMusicCurrentlyPlaying(Context context) {
        if (context.getSystemService(Context.AUDIO_SERVICE) instanceof AudioManager am) {
            try {
                if (am.isMusicActive()) return true;
            } catch (Exception ex) {
                Logger.printException(() -> "AudioManager.isMusicActive failure", ex);
            }
        }
        ImageView playBtn = stockPlayPauseRef.get();
        return playBtn != null && playBtn.getContentDescription() != null
                && playBtn.getContentDescription().toString().toLowerCase().contains("pause");
    }

    static void dispatchMediaPlayKey(Context context) {
        if (context.getSystemService(Context.AUDIO_SERVICE) instanceof AudioManager am) {
            try {
                long now = SystemClock.uptimeMillis();
                am.dispatchMediaKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PLAY, 0));
                am.dispatchMediaKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PLAY, 0));
            } catch (Exception ex) {
                Logger.printException(() -> "dispatchMediaPlayKey failure", ex);
            }
        }
    }

    @Nullable
    private static View captureAndSuppressNativeFabs(View decorView, @Nullable View browseContent, View overlay) {
        List<View> fabCandidates = new ArrayList<>();
        if (FAB_ID != 0) {
            View fab = decorView.findViewById(FAB_ID);
            if (fab != null) {
                if (prefReplaceLibAction || prefHidePlaylistFab) suppressNativeFabView(fab);
                if (isFabLogicallyActive(fab)) fabCandidates.add(fab);
            }
        }
        int screenW = Resources.getSystem().getDisplayMetrics().widthPixels;
        int screenH = Resources.getSystem().getDisplayMetrics().heightPixels;
        findFloatingActionButtonsRecursive(browseContent != null ? browseContent : decorView, overlay, fabCandidates, screenW, screenH, 0);

        View libraryActionFab = null;
        for (View fab : fabCandidates) {
            if (isLibraryPlusOrShuffleFab(fab)) {
                if (prefReplaceLibAction) {
                    suppressNativeFabView(fab);
                    if (libraryActionFab == null) libraryActionFab = fab;
                } else {
                    unsuppressNativeFabView(fab);
                }
            } else {
                if (prefHidePlaylistFab) suppressNativeFabView(fab);
                else unsuppressNativeFabView(fab);
            }
        }
        activeLibraryActionFabRef = new WeakReference<>(libraryActionFab);
        return libraryActionFab;
    }

    private static boolean isLibraryPlusOrShuffleFab(View fab) {
        String tag = getTabTextOrDesc(fab);
        if (tag.contains("new") || tag.contains("create") || tag.contains("add")
                || tag.contains("shuffle") || tag.contains("+")) return true;
        if (tag.contains("play") && !tag.contains("playlist")) return false;
        return FAB_ID != 0 && fab.getId() == FAB_ID;
    }

    private static void suppressNativeFabView(View fab) {
        if (fab.getAlpha() != 0f) fab.setAlpha(0f);
        if (fab.getTranslationX() != 10000f) fab.setTranslationX(10000f);
        if (!fab.getClipBounds(tmpMiniClipRect) || !tmpMiniClipRect.isEmpty()) {
            fab.setClipBounds(EMPTY_CLIP);
        }
        hiddenNativeFabs.add(fab);
    }

    private static void unsuppressNativeFabView(View fab) {
        if (hiddenNativeFabs.remove(fab)) {
            fab.setAlpha(1f);
            fab.setClipBounds(null);
            fab.setTranslationX(0f);
        }
    }

    private static boolean isFabLogicallyActive(View fab) {
        return fab.isAttachedToWindow() && fab.isShown() && fab.getVisibility() == View.VISIBLE
                && fab.getScaleX() >= 0.1f && fab.getScaleY() >= 0.1f
                && fab.getWidth() > 0 && fab.getHeight() > 0;
    }

    private static void restoreAllNativeFabs() {
        for (View fab : hiddenNativeFabs) {
            if (fab != null) {
                fab.setAlpha(1f);
                fab.setClipBounds(null);
                fab.setTranslationX(0f);
            }
        }
        hiddenNativeFabs.clear();
        activeLibraryActionFabRef = new WeakReference<>(null);
    }

    private static void findFloatingActionButtonsRecursive(View view, View overlay, List<View> out, int screenW, int screenH, int depth) {
        if (view == null || depth > 9 || view == overlay || view.getVisibility() != View.VISIBLE || out.contains(view)) return;
        String clsName = view.getClass().getName();
        if (clsName.contains("RecyclerView") || clsName.contains("ListView")) return;

        boolean isFabClass = clsName.contains("FloatingActionButton") || clsName.contains("MaterialButton");
        String fabResName = getSafeResEntryName(view);
        boolean isFabId = fabResName.contains("floating_action") || fabResName.contains("fab");
        if (isFabClass || isFabId) {
            if (isFabId) {
                if (isFabLogicallyActive(view)) out.add(view);
                return;
            }
            int w = view.getWidth(), h = view.getHeight();
            if (h >= Dim.dp(36) && h <= Dim.dp(80) && w >= Dim.dp(36) && w <= Dim.dp(210)) {
                view.getLocationOnScreen(tmpLoc2);
                float rawRight = tmpLoc2[0] - view.getTranslationX() + w;
                float rawBottom = tmpLoc2[1] - view.getTranslationY() + h;
                if (rawRight >= screenW * 0.65f && rawBottom >= screenH * 0.48f && rawBottom <= screenH) {
                    if (isFabLogicallyActive(view)) out.add(view);
                    return;
                }
            }
        }
        if (view instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                findFloatingActionButtonsRecursive(vg.getChildAt(i), overlay, out, screenW, screenH, depth + 1);
            }
        }
    }

    @Nullable
    private static Drawable extractFabIconDrawable(@Nullable View fab) {
        if (fab == null) return null;
        if (fab instanceof ImageView iv && iv.getDrawable() != null) return iv.getDrawable();
        if (fab instanceof TextView tv) {
            for (Drawable d : tv.getCompoundDrawablesRelative()) if (d != null) return d;
            for (Drawable d : tv.getCompoundDrawables()) if (d != null) return d;
            try {
                Object iconObj = fab.getClass().getMethod("getIcon").invoke(fab);
                if (iconObj instanceof Drawable d) return d;
            } catch (NoSuchMethodException ex) {
                Logger.printDebug(() -> "TextView FAB does not expose getIcon()");
            } catch (Exception ex) {
                Logger.printException(() -> "extractFabIconDrawable reflection failure", ex);
            }
        }
        if (fab instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                Drawable d = extractFabIconDrawable(vg.getChildAt(i));
                if (d != null) return d;
            }
        }
        return null;
    }

    private static void updatePivotBarAndTabs(View decorView, boolean patchActive) {
        ViewGroup pivotBar = pivotBarRef.get();
        if (pivotBar == null || !pivotBar.isAttachedToWindow()) {
            View found = (PIVOT_BAR_ID != 0) ? decorView.findViewById(PIVOT_BAR_ID) : null;
            if (found instanceof ViewGroup vg) {
                pivotBar = vg;
                pivotBarRef = new WeakReference<>(pivotBar);
                lastPivotScanMs = 0L;
            }
        }
        if (pivotBar == null) return;

        if (!patchActive) {
            if (pivotBar.getAlpha() != 1f) pivotBar.setAlpha(1f);
            if (pivotBar.getClipBounds() != null) pivotBar.setClipBounds(null);
            if (pivotBar.getTranslationX() != 0f) pivotBar.setTranslationX(0f);
            return;
        }

        long now = SystemClock.uptimeMillis();
        boolean refsMissing = homeTabRef.get() == null || !homeTabRef.get().isAttachedToWindow()
                || searchTabRef.get() == null || !searchTabRef.get().isAttachedToWindow()
                || libraryTabRef.get() == null || !libraryTabRef.get().isAttachedToWindow();
        boolean scrollingNow = (now - lastScrollActivityMs) < SCROLL_SETTLE_MS;
        if (refsMissing || (!scrollingNow && (now - lastPivotScanMs) >= PIVOT_SCAN_INTERVAL_MS)) {
            lastPivotScanMs = now;
            if (pivotBar.getChildCount() > 0 && pivotBar.getChildAt(0) instanceof ViewGroup tabs) {
                int count = tabs.getChildCount();
                View homeTab = null, explicitSearchTab = null, exploreTab = null, libraryTab = null;
                for (int i = 0; i < count; i++) {
                    View tab = tabs.getChildAt(i);
                    if (tab == null) continue;
                    String tag = getTabTextOrDesc(tab);
                    if (homeTab == null && (tag.contains("home") || i == 0)) homeTab = tab;
                    else if (explicitSearchTab == null && tag.contains("search")) explicitSearchTab = tab;
                    else if (exploreTab == null && tag.contains("explore")) exploreTab = tab;
                    else if (libraryTab == null && (tag.contains("library") || tag.contains("bookmark"))) libraryTab = tab;
                }
                View searchTab = (explicitSearchTab != null) ? explicitSearchTab : exploreTab;
                if (homeTab == null && count >= 1) homeTab = tabs.getChildAt(0);
                if (searchTab == null && count >= 2) searchTab = tabs.getChildAt(Math.min((count >= 4) ? 2 : 1, count - 1));
                if (libraryTab == null && count >= 3) libraryTab = tabs.getChildAt(Math.min((count == 5) ? 3 : (count - 1), count - 1));

                explicitSearchTabRef = new WeakReference<>(explicitSearchTab);

                if (homeTab != null) {
                    homeTabRef = new WeakReference<>(homeTab);
                    Drawable d = extractTabIconDrawable(homeTab);
                    if (d != null) homeIconDrawableRef = new WeakReference<>(d);
                }
                if (searchTab != null) {
                    searchTabRef = new WeakReference<>(searchTab);
                    Drawable d = null;
                    if (explicitSearchTab != null) {
                        d = extractTabIconDrawable(explicitSearchTab);
                    } else {
                        View toolbarSearchBtn = findNativeToolbarSearchButton(decorView);
                        if (toolbarSearchBtn != null) {
                            d = extractTabIconDrawable(toolbarSearchBtn);
                        }
                    }
                    if (d == null) d = extractTabIconDrawable(searchTab);
                    if (d != null) searchIconDrawableRef = new WeakReference<>(d);
                }
                if (libraryTab != null) {
                    libraryTabRef = new WeakReference<>(libraryTab);
                    Drawable d = extractTabIconDrawable(libraryTab);
                    if (d != null) libraryIconDrawableRef = new WeakReference<>(d);
                }
            }
        }

        // Never call setBackgroundColor(Color.TRANSPARENT) every frame -- that allocates a ColorDrawable & triggers requestLayout()!
        if (pivotBar.getBackground() != null) {
            pivotBar.setBackground(null);
        }
        if (pivotBar.getAlpha() != 0f) pivotBar.setAlpha(0f);
        if (!pivotBar.getClipBounds(tmpMiniClipRect) || !tmpMiniClipRect.isEmpty()) {
            pivotBar.setClipBounds(EMPTY_CLIP);
        }
        if (pivotBar.getTranslationX() != 10000f) pivotBar.setTranslationX(10000f);
    }

    /**
     * Fires YouTube Music's own native Search button click so tapping the wavy Cookie Search button
     * always uses the app's native Search transition and path.
     */
    static void triggerNativeSearchClick(@Nullable View rootView) {
        // 1. Prefer an explicit native Search tab in pivot_bar when present (YT Music v9.x)
        View explicitSearchTab = explicitSearchTabRef.get();
        if (explicitSearchTab != null && explicitSearchTab.isAttachedToWindow()) {
            explicitSearchTab.performClick();
            return;
        }
        // 2. Otherwise trigger YouTube Music's own top-toolbar Search button directly
        View toolbarSearchBtn = (rootView != null) ? findNativeToolbarSearchButton(rootView) : nativeToolbarSearchBtnRef.get();
        if (toolbarSearchBtn != null && toolbarSearchBtn.isAttachedToWindow()) {
            toolbarSearchBtn.performClick();
            return;
        }
        // 3. Final fallback to pivot_bar Explore/Search tab
        View fallbackTab = searchTabRef.get();
        if (fallbackTab != null && fallbackTab.isAttachedToWindow()) {
            fallbackTab.performClick();
        }
    }

    /**
     * Routes a confirmed tap on the floating native miniplayer directly to Play/Pause or Now Playing
     * expand, preventing WatchWhileLayout's untranslated hit-box from dropping touches through to browse content.
     */
    static boolean handleNativeMiniTap(float rawX, float rawY) {
        ViewGroup stockMini = stockMiniplayerRef.get();
        View playerPage = playerPageRef.get();
        if (stockMini == null && playerPage == null) return false;

        ImageView playBtn = stockPlayPauseRef.get();
        if (isPlayPauseHit(playBtn, rawX, rawY)) {
            if (playBtn.hasOnClickListeners() && playBtn.performClick()) {
                return true;
            }
            if (dispatchLocalTap(playBtn, rawX, rawY)) {
                return true;
            }
            return playBtn.performClick();
        }

        return triggerNativeMiniExpand(playerPage, stockMini, rawX, rawY);
    }

    private static boolean isPlayPauseHit(@Nullable ImageView playBtn, float rawX, float rawY) {
        if (playBtn == null || !playBtn.isAttachedToWindow()
                || playBtn.getVisibility() != View.VISIBLE
                || !playBtn.isEnabled()
                || playBtn.getWidth() <= 0 || playBtn.getHeight() <= 0) {
            return false;
        }
        playBtn.getLocationOnScreen(tmpTouchLoc);
        float slackX = dpToPx(6f);
        float slackY = dpToPx(8f);
        float left = tmpTouchLoc[0] - slackX;
        float right = tmpTouchLoc[0] + playBtn.getWidth() + dpToPx(10f);
        float top = tmpTouchLoc[1] - slackY;
        float bottom = tmpTouchLoc[1] + playBtn.getHeight() + slackY;
        return rawX >= left && rawX <= right && rawY >= top && rawY <= bottom;
    }

    private static boolean triggerNativeMiniExpand(
            @Nullable View playerPage,
            @Nullable ViewGroup stockMini,
            float rawX,
            float rawY
    ) {
        ImageView playBtn = stockPlayPauseRef.get();

        // 1. Primary native expand target: @id/mini_player_metadata
        View miniMeta = null;
        if (MINI_METADATA_ID != 0) {
            if (stockMini != null) miniMeta = stockMini.findViewById(MINI_METADATA_ID);
            if (miniMeta == null && playerPage != null) miniMeta = playerPage.findViewById(MINI_METADATA_ID);
        }
        if (miniMeta != null && miniMeta.isAttachedToWindow() && miniMeta.isShown()
                && miniMeta.isEnabled() && miniMeta.hasOnClickListeners()) {
            if (miniMeta.performClick()) return true;
        }

        // 2. Hit-test any visible clickable descendant inside mini_player / player_top_section (handles v9.49+ layout shifts)
        View topSection = (PLAYER_TOP_SECTION_ID != 0 && playerPage != null)
                ? playerPage.findViewById(PLAYER_TOP_SECTION_ID) : stockMini;
        View hitClickable = findClickableMiniTargetAt(topSection != null ? topSection : stockMini, playBtn, rawX, rawY, 0);
        if (hitClickable != null && hitClickable != miniMeta && hitClickable.hasOnClickListeners()) {
            if (hitClickable.performClick()) return true;
        }

        // 3. Click listeners directly on stockMini or player_page
        if (stockMini != null && stockMini.isAttachedToWindow() && stockMini.isEnabled()
                && stockMini.hasOnClickListeners() && stockMini.performClick()) {
            return true;
        }
        if (playerPage != null && playerPage.isAttachedToWindow() && playerPage.isEnabled()
                && playerPage.hasOnClickListeners() && playerPage.performClick()) {
            return true;
        }

        // 4. Native untranslated WatchWhileLayout tap (temporarily aligns playerPage translationY=0 synchronously
        // so WatchWhileLayout, GestureDetector, and player_page/mini_player hit-boxes match identically with zero flicker)
        ViewGroup wwl = (stockMini != null) ? resolveWatchWhileLayout(stockMini) : watchWhileLayoutRef.get();
        if (wwl != null && playerPage != null && wwl.isAttachedToWindow()) {
            if (dispatchUntranslatedWwlTap(wwl, playerPage, stockMini, rawX, rawY)) {
                return true;
            }
        }

        // 5. Final direct local synthetic tap into mini_player_metadata / stockMini / player_page
        if (miniMeta != null && miniMeta.isAttachedToWindow() && miniMeta.isShown()
                && dispatchLocalTap(miniMeta, rawX, rawY)) {
            return true;
        }
        if (stockMini != null && stockMini.isAttachedToWindow() && stockMini.isShown()
                && dispatchLocalTap(stockMini, rawX, rawY)) {
            return true;
        }
        if (playerPage != null && playerPage.isAttachedToWindow() && playerPage.isShown()
                && dispatchLocalTap(playerPage, rawX, rawY)) {
            return true;
        }
        return false;
    }

    private static boolean dispatchUntranslatedWwlTap(
            ViewGroup wwl,
            View playerPage,
            @Nullable ViewGroup stockMini,
            float rawX,
            float rawY
    ) {
        wwl.getLocationOnScreen(tmpTouchLoc);
        float localX = clampFloat(rawX - tmpTouchLoc[0], 1f, Math.max(1f, wwl.getWidth() - 1f));
        float localY = resolveUntranslatedMiniAnchorY(wwl, playerPage, stockMini, rawY - tmpTouchLoc[1]);
        long now = SystemClock.uptimeMillis();
        float prevTy = playerPage.getTranslationY();
        if (prevTy != 0f) {
            playerPage.setTranslationY(0f);
        }
        try {
            boolean downHandled = dispatchSyntheticTouch(wwl, now, now, MotionEvent.ACTION_DOWN, localX, localY);
            if (!downHandled) return false;
            dispatchSyntheticTouch(wwl, now, now + 16L, MotionEvent.ACTION_UP, localX, localY);
            return true;
        } finally {
            if (playerPage.getTranslationY() != prevTy) {
                playerPage.setTranslationY(prevTy);
            }
        }
    }

    @Nullable
    private static View findClickableMiniTargetAt(
            @Nullable View view,
            @Nullable View excludePlayBtn,
            float rawX,
            float rawY,
            int depth
    ) {
        if (view == null || depth > 8 || view.getVisibility() != View.VISIBLE || !view.isShown()) return null;
        if (isExcludedMiniTapView(view, excludePlayBtn)) return null;
        if (view.getWidth() <= 0 || view.getHeight() <= 0) return null;

        view.getLocationOnScreen(tmpTouchLoc);
        float left = tmpTouchLoc[0];
        float top = tmpTouchLoc[1];
        float right = left + view.getWidth();
        float bottom = top + view.getHeight();
        if (rawX < left || rawX > right || rawY < top || rawY > bottom) return null;

        if (view instanceof ViewGroup vg) {
            for (int i = vg.getChildCount() - 1; i >= 0; i--) {
                View childHit = findClickableMiniTargetAt(vg.getChildAt(i), excludePlayBtn, rawX, rawY, depth + 1);
                if (childHit != null) return childHit;
            }
        }
        return (view.isClickable() && view.isEnabled()) ? view : null;
    }

    private static boolean isExcludedMiniTapView(View v, @Nullable View excludePlayBtn) {
        if (v == excludePlayBtn
                || v instanceof M3NavigationViews.MiniBlurBackdropView
                || v instanceof M3NavigationViews.MiniWaveSeekBarView
                || M3NowPlayingAmbientController.isAmbientView(v)) {
            return true;
        }
        int id = v.getId();
        return id != View.NO_ID && (id == PLAY_PAUSE_ID || id == PREV_BTN_ID
                || id == NEXT_BTN_ID || id == MEDIA_ROUTE_CONTAINER_ID);
    }

    private static boolean dispatchLocalTap(@Nullable View target, float rawX, float rawY) {
        if (target == null || target.getWidth() <= 0 || target.getHeight() <= 0) return false;
        target.getLocationOnScreen(tmpTouchLoc);
        float localX = clampFloat(rawX - tmpTouchLoc[0], 1f, Math.max(1f, target.getWidth() - 1f));
        float localY = clampFloat(rawY - tmpTouchLoc[1], 1f, Math.max(1f, target.getHeight() - 1f));
        long now = SystemClock.uptimeMillis();
        boolean downHandled = dispatchSyntheticTouch(target, now, now, MotionEvent.ACTION_DOWN, localX, localY);
        if (!downHandled) return false;
        dispatchSyntheticTouch(target, now, now + 16L, MotionEvent.ACTION_UP, localX, localY);
        return true;
    }

    static void dispatchNativeMiniHorizontalSwipe(
            MotionEvent event,
            long downTimeMs,
            float downRawX,
            float downRawY,
            boolean isFirstMove
    ) {
        View target = isFirstMove ? null : activeMiniSwipeTargetRef.get();
        if (isFirstMove || target == null || !target.isAttachedToWindow()) {
            View playerPage = playerPageRef.get();
            ViewGroup stockMini = stockMiniplayerRef.get();
            target = resolveMiniHorizontalSwipeTarget(playerPage, stockMini);
            if (target == null || target.getWidth() <= 0 || target.getHeight() <= 0) return;
            target.getLocationOnScreen(tmpTouchLoc);
            activeMiniSwipeTargetRef = new WeakReference<>(target);
            activeMiniSwipeBaseX = clampFloat(downRawX - tmpTouchLoc[0], 1f, Math.max(1f, target.getWidth() - 1f));
            activeMiniSwipeBaseY = clampFloat(downRawY - tmpTouchLoc[1], 1f, Math.max(1f, target.getHeight() - 1f));
            dispatchSyntheticTouch(target, downTimeMs, downTimeMs, MotionEvent.ACTION_DOWN,
                    activeMiniSwipeBaseX, activeMiniSwipeBaseY);
        }
        float curX = activeMiniSwipeBaseX + (event.getRawX() - downRawX);
        float curY = activeMiniSwipeBaseY + (event.getRawY() - downRawY);
        dispatchSyntheticTouch(target, downTimeMs, event.getEventTime(), event.getActionMasked(), curX, curY);
    }

    @Nullable
    private static View resolveMiniHorizontalSwipeTarget(@Nullable View playerPage, @Nullable ViewGroup stockMini) {
        if (playerPage != null && MINI_VIEW_PAGER_CONTAINER_ID != 0) {
            View pager = playerPage.findViewById(MINI_VIEW_PAGER_CONTAINER_ID);
            if (pager != null && pager.isAttachedToWindow() && pager.getVisibility() == View.VISIBLE
                    && pager.getWidth() > 0 && pager.getHeight() > 0) {
                return pager;
            }
        }
        if (playerPage != null && PLAYER_TOP_SECTION_ID != 0) {
            View topSection = playerPage.findViewById(PLAYER_TOP_SECTION_ID);
            if (topSection != null && topSection.isAttachedToWindow() && topSection.getVisibility() == View.VISIBLE
                    && topSection.getWidth() > 0 && topSection.getHeight() > 0) {
                return topSection;
            }
        }
        return (stockMini != null && stockMini.isAttachedToWindow()) ? stockMini : playerPage;
    }

    static void dispatchNativeMiniVerticalDrag(
            MotionEvent event,
            long downTimeMs,
            float downRawX,
            float downRawY,
            boolean isFirstMove
    ) {
        ViewGroup stockMini = stockMiniplayerRef.get();
        View playerPage = playerPageRef.get();
        ViewGroup wwl = isFirstMove ? null : activeMiniDragWwlRef.get();
        float dx = event.getRawX() - downRawX;
        float dy = event.getRawY() - downRawY;
        int action = event.getActionMasked();
        if (isFirstMove || wwl == null || !wwl.isAttachedToWindow()) {
            wwl = (stockMini != null) ? resolveWatchWhileLayout(stockMini) : watchWhileLayoutRef.get();
            if (wwl == null || playerPage == null || !wwl.isAttachedToWindow()) return;
            wwl.getLocationOnScreen(tmpTouchLoc);
            activeMiniDragWwlRef = new WeakReference<>(wwl);
            activeMiniDragAnchorX = clampFloat(downRawX - tmpTouchLoc[0], 1f, Math.max(1f, wwl.getWidth() - 1f));
            activeMiniDragAnchorY = resolveUntranslatedMiniAnchorY(wwl, playerPage, stockMini, downRawY - tmpTouchLoc[1]);
            activeMiniDragStartPageTop = playerPage.getTop();
            float prevTy = playerPage.getTranslationY();
            if (prevTy != 0f) {
                playerPage.setTranslationY(0f);
            }
            try {
                dispatchSyntheticTouch(wwl, downTimeMs, downTimeMs, MotionEvent.ACTION_DOWN,
                        activeMiniDragAnchorX, activeMiniDragAnchorY);
                dispatchSyntheticTouch(wwl, downTimeMs, event.getEventTime(), action,
                        activeMiniDragAnchorX + dx, activeMiniDragAnchorY + dy);
            } finally {
                if (playerPage.getTranslationY() != prevTy) {
                    playerPage.setTranslationY(prevTy);
                }
            }
        } else {
            dispatchSyntheticTouch(wwl, downTimeMs, event.getEventTime(), action,
                    activeMiniDragAnchorX + dx, activeMiniDragAnchorY + dy);
        }

        // If user clearly swiped upward to expand but WatchWhileLayout did not move player_page, open cleanly
        if (action == MotionEvent.ACTION_UP && dy < -dpToPx(44f)
                && playerPage != null && activeMiniDragStartPageTop != Integer.MIN_VALUE
                && Math.abs(playerPage.getTop() - activeMiniDragStartPageTop) <= dpToPx(6f)) {
            triggerNativeMiniExpand(playerPage, stockMini, downRawX, downRawY);
        }
    }

    static void resetNativeMiniGestureState() {
        activeMiniSwipeTargetRef = new WeakReference<>(null);
        activeMiniDragWwlRef = new WeakReference<>(null);
        activeMiniDragStartPageTop = Integer.MIN_VALUE;
    }

    private static float resolveUntranslatedMiniAnchorY(
            ViewGroup wwl,
            View playerPage,
            @Nullable ViewGroup stockMini,
            float localRawY
    ) {
        int miniH = (stockMini != null && stockMini.getHeight() > 0)
                ? stockMini.getHeight() : Math.round(dpToPx(prefBarHeightDp));
        int relTop = computeRelativeTop(playerPage, wwl);
        float pageTop = (relTop != Integer.MIN_VALUE) ? relTop : playerPage.getTop();
        float minBandY = pageTop + Math.min(4f, miniH * 0.25f);
        float maxBandY = pageTop + Math.max(minBandY - pageTop, miniH - 4f);
        float untranslated = localRawY - playerPage.getTranslationY();
        return clampFloat(untranslated, minBandY, maxBandY);
    }

    private static boolean dispatchSyntheticTouch(
            View target,
            long downTime,
            long eventTime,
            int action,
            float x,
            float y
    ) {
        MotionEvent synthetic = MotionEvent.obtain(downTime, eventTime, action, x, y, 0);
        boolean prevForwarding = isForwardingMiniTouch;
        isForwardingMiniTouch = true;
        try {
            return target.dispatchTouchEvent(synthetic);
        } catch (Exception ex) {
            Logger.printException(() -> "dispatchSyntheticTouch failure", ex);
            return false;
        } finally {
            isForwardingMiniTouch = prevForwarding;
            synthetic.recycle();
        }
    }

    private static float clampFloat(float value, float min, float max) {
        if (max < min) return min;
        return Math.max(min, Math.min(max, value));
    }

    @Nullable
    private static View findNativeToolbarSearchButton(@Nullable View root) {
        View cached = nativeToolbarSearchBtnRef.get();
        if (cached != null && cached.isAttachedToWindow() && cached.isShown() && cached.isClickable()) {
            return cached;
        }
        if (root == null) return null;
        int maxTopY = Math.round(Resources.getSystem().getDisplayMetrics().heightPixels * 0.22f);
        View found = findToolbarSearchButtonRecursive(root, maxTopY, 0);
        if (found != null) {
            nativeToolbarSearchBtnRef = new WeakReference<>(found);
        }
        return found;
    }

    @Nullable
    private static View findToolbarSearchButtonRecursive(View view, int maxTopY, int depth) {
        if (view == null || depth > 14 || view.getVisibility() != View.VISIBLE) return null;
        int id = view.getId();
        if (id != View.NO_ID && (id == PLAYER_PAGE_ID || id == PIVOT_BAR_ID)) return null;
        if (view instanceof M3NavigationViews.M3NavCapsulesView) return null;
        String clsName = view.getClass().getName();
        if (clsName.contains("RecyclerView") || clsName.contains("ListView")) return null;

        if (view.isClickable() && view.isShown() && view.getWidth() > 0 && view.getHeight() > 0) {
            String resName = getSafeResEntryName(view);
            CharSequence cd = view.getContentDescription();
            String desc = (cd != null) ? cd.toString().trim().toLowerCase() : "";
            boolean isExcluded = resName.contains("voice") || resName.contains("clear") || resName.contains("close")
                    || resName.contains("edit") || desc.contains("voice") || desc.contains("clear")
                    || desc.contains("close") || desc.contains("song");
            boolean isSearchId = !isExcluded && (resName.equals("action_search_button")
                    || resName.equals("search_button")
                    || resName.equals("menu_search")
                    || resName.equals("action_search")
                    || resName.equals("search_icon"));
            boolean isSearchDesc = !isExcluded && (desc.equals("search") || desc.startsWith("search "));
            if ((isSearchId || isSearchDesc) && !(view instanceof android.widget.EditText)) {
                view.getLocationOnScreen(tmpLoc2);
                if (tmpLoc2[1] >= 0 && tmpLoc2[1] <= maxTopY) {
                    return view;
                }
            }
        }
        if (view instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                View found = findToolbarSearchButtonRecursive(vg.getChildAt(i), maxTopY, depth + 1);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static String getTabTextOrDesc(View tab) {
        StringBuilder sb = new StringBuilder();
        if (tab.getContentDescription() != null) sb.append(tab.getContentDescription().toString().toLowerCase()).append(' ');
        if (TAB_BUTTON_LABEL_ID != 0 && tab.findViewById(TAB_BUTTON_LABEL_ID) instanceof TextView tv && tv.getText() != null) {
            sb.append(tv.getText().toString().toLowerCase()).append(' ');
        }
        if (tab instanceof ViewGroup vg) {
            List<TextView> labels = new ArrayList<>();
            collectViews(vg, null, labels, 0, 8);
            for (TextView tv : labels) {
                if (tv.getText() != null) sb.append(tv.getText().toString().toLowerCase()).append(' ');
            }
        }
        return sb.toString();
    }

    @Nullable
    private static Drawable extractTabIconDrawable(View tabView) {
        if (TAB_BUTTON_ICON_ID != 0 && tabView.findViewById(TAB_BUTTON_ICON_ID) instanceof ImageView iv && iv.getDrawable() != null) {
            return iv.getDrawable();
        }
        if (tabView instanceof ViewGroup vg) {
            List<ImageView> images = new ArrayList<>();
            collectViews(vg, images, null, 0, 8);
            for (ImageView iv : images) if (iv.getDrawable() != null) return iv.getDrawable();
        }
        return null;
    }

    static int getSystemBottomRoom(View view) {
        WindowInsets insets = view.getRootWindowInsets();
        if (insets == null) return 0;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            return insets.getInsets(WindowInsets.Type.navigationBars()).bottom;
        }
        return insets.getSystemWindowInsetBottom();
    }

    private static int getPageBackgroundColor(View source) {
        for (ViewParent parent = source.getParent(); parent instanceof View view; parent = view.getParent()) {
            if (view.getBackground() instanceof ColorDrawable color && Color.alpha(color.getColor()) == 255) {
                return color.getColor();
            }
        }
        return ThemeUtils.getAppBackgroundColor() | 0xFF000000;
    }

    static boolean isAutoHideEnabled() {
        return !"OFF".equalsIgnoreCase(prefAutoHideMode);
    }

    static void animateScrollHidden(final boolean hide) {
        if (!isAutoHideEnabled()) {
            isScrollHidden = false;
            scrollHideProgress = 0f;
            return;
        }
        if (isScrollHidden == hide) return;
        isScrollHidden = hide;
        lastScrollToggleTimeMs = SystemClock.uptimeMillis();

        if (activeScrollAnimator != null && activeScrollAnimator.isRunning()) activeScrollAnimator.cancel();
        activeScrollAnimator = ValueAnimator.ofFloat(scrollHideProgress, hide ? 1f : 0f);
        activeScrollAnimator.setDuration(SCROLL_ANIM_DURATION_MS);
        activeScrollAnimator.setInterpolator(EXPRESSIVE_INTERPOLATOR);
        activeScrollAnimator.addUpdateListener(anim -> {
            scrollHideProgress = (float) anim.getAnimatedValue();
            M3NavigationViews.M3NavCapsulesView overlay = overlayViewRef.get();
            if (overlay != null) overlay.invalidate();
        });
        activeScrollAnimator.start();
    }

    private static void collectViews(@Nullable ViewGroup vg, @Nullable List<ImageView> images, @Nullable List<TextView> texts, int depth, int maxDepth) {
        if (vg == null || depth > maxDepth) return;
        for (int i = 0; i < vg.getChildCount(); i++) {
            View child = vg.getChildAt(i);
            if (child instanceof ImageView iv) { if (images != null) images.add(iv); }
            else if (child instanceof TextView tv) { if (texts != null) texts.add(tv); }
            else if (child instanceof ViewGroup childVg) collectViews(childVg, images, texts, depth + 1, maxDepth);
        }
    }

    static boolean isDescendantOf(View view, View potentialParent) {
        for (ViewParent p = view.getParent(); p != null; p = p.getParent()) {
            if (p == potentialParent) return true;
        }
        return false;
    }

    @Nullable
    static Activity resolveActivity(Context context) {
        while (context instanceof ContextWrapper cw) {
            if (cw instanceof Activity act) return act;
            context = cw.getBaseContext();
        }
        return null;
    }

    static float dpToPx(float dp) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, Resources.getSystem().getDisplayMetrics());
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    private static float smoothstep(float edge0, float edge1, float x) {
        float t = Math.max(0f, Math.min(1f, (x - edge0) / Math.max(1e-6f, edge1 - edge0)));
        return t * t * (3f - 2f * t);
    }

    static int withAlpha(int rgb, int alpha) {
        return (rgb & 0x00FFFFFF) | (Math.max(0, Math.min(255, alpha)) << 24);
    }

    static int blendArgb(int from, int to, float ratio) {
        if (from == to) return to;
        float inv = 1f - ratio;
        int r = Math.round(Color.red(from) * inv + Color.red(to) * ratio);
        int g = Math.round(Color.green(from) * inv + Color.green(to) * ratio);
        int b = Math.round(Color.blue(from) * inv + Color.blue(to) * ratio);
        if (Math.abs(r - Color.red(to)) <= 1 && Math.abs(g - Color.green(to)) <= 1 && Math.abs(b - Color.blue(to)) <= 1) {
            return to;
        }
        return Color.rgb(r, g, b);
    }
}
