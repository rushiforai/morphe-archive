package app.morphe.extension.instagram.patches.navigation.liquidglass;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RecordingCanvas;
import android.graphics.Rect;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.Shader;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.SystemClock;
import android.util.Log;
import android.view.SurfaceView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.widget.ImageView;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.WeakHashMap;

/**
 * Applies Liquid Glass styling to secondary Instagram surfaces outside the floating tab bar and
 * bottom sheets:
 * <ul>
 *     <li>Secondary headers (Profile, DM Inbox, Activity/Notifications, pushed bars)</li>
 *     <li>Search pills (DM Inbox &amp; standalone search bars)</li>
 *     <li>DM chat thread (header buttons, dividers, message composer pill)</li>
 *     <li>Story viewer ("Send message" reply capsule with live media blur &amp; toolbar buttons)</li>
 *     <li>Feed/Explore media badges (carousel {@code 1/5} index pills &amp; mute/tag discs)</li>
 * </ul>
 * <p>
 * Scans only visible on-screen view subtrees on a throttle when frames draw, never alters layout
 * margins or touch listeners, and restores original drawables if a toggle is turned off.
 */
final class OverlayGlassController {
    private static final long SCAN_INTERVAL_MS = 320L;
    private static final long MIN_EAGER_SCAN_MS = 120L;
    private static final long STORY_VIDEO_REFRESH_MS = 33L;
    private static final long DM_BLUR_REFRESH_MS = 33L;
    private static final float STORY_BLUR_DP = 14f;
    private static final float DM_BLUR_DP = 12f;
    private static final float BACKDROP_BLUR_SCALE = 0.5f;
    private static final WeakHashMap<Activity, Boolean> watched = new WeakHashMap<>();
    private static final WeakHashMap<Activity, Watcher> watchers = new WeakHashMap<>();

    private OverlayGlassController() {
    }

    static void watch(Activity activity) {
        if (activity == null || activity.getWindow() == null) return;
        if (watched.containsKey(activity)) {
            rescanSoon(activity);
            return;
        }
        watched.put(activity, Boolean.TRUE);
        View decor = activity.getWindow().getDecorView();
        Watcher watcher = new Watcher(activity, decor);
        watchers.put(activity, watcher);
        decor.getViewTreeObserver().addOnPreDrawListener(watcher);
        decor.getViewTreeObserver().addOnGlobalLayoutListener(watcher::markEager);
        decor.getViewTreeObserver().addOnWindowFocusChangeListener(hasFocus -> {
            if (hasFocus) watcher.markImmediateScan();
        });
    }

    static void rescanSoon(Activity activity) {
        Watcher w = watchers.get(activity);
        if (w != null) w.markImmediateScan();
    }

    static final class Ids {
        // Headers
        final int mainFeedBar, exploreBar, profileBar, directInboxBar, directThreadHeader,
                actionBarContainer, actionBarDivider, actionBarShadow, inboxScrim, threadBlur,
                threadTitleContainer, actionBarTitleAndIcons, blendIcon,
                headerAvatar, headerAvatarView, avatarImageView, profilePic;
        final int[] buttonContainers, singleButtons;
        // Search bars (outside bottom_sheet_container / Explore bar)
        final int searchRoundedBg, searchFieldContainer;
        // DM thread composer & live chat content
        final int composerTextArea, composerContainer, composerBottomContainer, composerDivider,
                threadFragmentContainer, threadBgContainer, threadListContainer, composeThreadList, directShareButton;
        // Story viewer & Reels ambient
        final int reelViewerRoot, reelViewerMediaContainer, storyComposer, storyComposerContainer,
                rootClipsLayout, videoContainer, clipsVideoContainer, toolbarBackground, selfToolbarContainer, reelToolbarContainer,
                selfToolbarButtonRow;
        final int[] storyButtons;
        // Feed badges
        final int carouselIndexText, slideoutIndicator, bottomSheetContainer;

        Ids(Activity activity) {
            Resources res = activity.getResources();
            String pkg = activity.getPackageName();

            mainFeedBar = id(res, pkg, "main_feed_action_bar");
            exploreBar = id(res, pkg, "explore_action_bar");
            profileBar = id(res, pkg, "profile_action_bar");
            directInboxBar = id(res, pkg, "direct_inbox_action_bar");
            directThreadHeader = id(res, pkg, "direct_thread_header");
            actionBarContainer = id(res, pkg, "action_bar_container");
            actionBarDivider = id(res, pkg, "action_bar_divider");
            actionBarShadow = id(res, pkg, "action_bar_shadow");
            inboxScrim = id(res, pkg, "direct_inbox_floating_nav_scrim");
            threadBlur = id(res, pkg, "thread_action_bar_background_blur");
            threadTitleContainer = id(res, pkg, "thread_title_container");
            actionBarTitleAndIcons = id(res, pkg, "action_bar_title_and_icons");
            blendIcon = id(res, pkg, "blend_icon");
            headerAvatar = id(res, pkg, "header_avatar");
            headerAvatarView = id(res, pkg, "header_avatar_view");
            avatarImageView = id(res, pkg, "avatar_image_view");
            profilePic = id(res, pkg, "profilePic");

            buttonContainers = new int[]{
                    id(res, pkg, "left_action_bar_buttons"),
                    id(res, pkg, "right_action_bar_buttons"),
                    id(res, pkg, "action_bar_buttons_container_left"),
                    id(res, pkg, "action_bar_buttons_container_right"),
                    id(res, pkg, "action_bar_start_action_buttons"),
                    id(res, pkg, "action_bar_end_action_buttons"),
            };
            singleButtons = new int[]{
                    id(res, pkg, "action_bar_left_button"),
                    id(res, pkg, "action_bar_button_back"),
                    id(res, pkg, "action_bar_navigation_button"),
                    id(res, pkg, "header_back_button"),
                    id(res, pkg, "header_button"),
                    id(res, pkg, "header_action_button"),
                    id(res, pkg, "left_button"),
                    id(res, pkg, "right_button"),
            };

            searchRoundedBg = id(res, pkg, "search_bar_rounded_background");
            searchFieldContainer = id(res, pkg, "search_bar_field_container");

            composerTextArea = id(res, pkg, "row_thread_composer_textarea_container");
            composerContainer = id(res, pkg, "row_thread_composer_container");
            composerBottomContainer = id(res, pkg, "row_thread_composer_bottom_container");
            composerDivider = id(res, pkg, "composer_divider");
            threadFragmentContainer = id(res, pkg, "thread_fragment_container");
            threadBgContainer = id(res, pkg, "thread_background_view_container");
            threadListContainer = id(res, pkg, "thread_list_container");
            composeThreadList = id(res, pkg, "direct_thread_lazy_column_host");
            directShareButton = id(res, pkg, "direct_share_button");

            reelViewerRoot = id(res, pkg, "reel_viewer_root");
            reelViewerMediaContainer = id(res, pkg, "reel_viewer_media_container");
            storyComposer = id(res, pkg, "reel_viewer_message_composer");
            storyComposerContainer = id(res, pkg, "reel_viewer_message_composer_container");
            rootClipsLayout = id(res, pkg, "root_clips_layout");
            videoContainer = id(res, pkg, "video_container");
            clipsVideoContainer = id(res, pkg, "clips_video_container");
            toolbarBackground = id(res, pkg, "toolbar_background");
            selfToolbarContainer = id(res, pkg, "self_reel_item_toolbar_container");
            reelToolbarContainer = id(res, pkg, "reel_item_toolbar_container");
            selfToolbarButtonRow = id(res, pkg, "self_toolbar_button_container");
            storyButtons = new int[]{
                    id(res, pkg, "toolbar_like_button"),
                    id(res, pkg, "toolbar_reshare_button"),
                    id(res, pkg, "toolbar_menu_button"),
                    id(res, pkg, "toolbar_comment_button_container"),
                    id(res, pkg, "toolbar_highlights_button"),
                    id(res, pkg, "toolbar_save_button"),
                    id(res, pkg, "toolbar_share_to_link_button"),
                    id(res, pkg, "reel_viewer_comments_button"),
                    id(res, pkg, "self_toolbar_browse_button"),
                    id(res, pkg, "self_toolbar_reshare_button_container"),
                    id(res, pkg, "self_toolbar_mention_button_container"),
                    id(res, pkg, "self_toolbar_menu_button"),
                    id(res, pkg, "toolbar_archive_button"),
                    id(res, pkg, "toolbar_extend_button"),
                    id(res, pkg, "toolbar_facebook_button"),
                    id(res, pkg, "toolbar_add_to_story_button"),
                    id(res, pkg, "toolbar_create_story_button"),
                    id(res, pkg, "viewer_toolbar_browse_button"),
            };

            carouselIndexText = id(res, pkg, "carousel_index_indicator_text_view");
            slideoutIndicator = id(res, pkg, "indicator");
            bottomSheetContainer = id(res, pkg, "bottom_sheet_container");
        }

        private static int id(Resources res, String pkg, String name) {
            int id = res.getIdentifier(name, "id", pkg);
            return id != 0 ? id : res.getIdentifier(name, "id", "com.instagram.android");
        }
    }

    private static final class Watcher implements ViewTreeObserver.OnPreDrawListener {
        private final WeakReference<Activity> activityRef;
        private final WeakReference<View> decorRef;
        private final float density;
        private final Ids ids;
        private final int[] loc = new int[2];

        private long lastScanAt;
        private boolean scanPending = true;
        private boolean wasAnyEnabled;
        private final WeakHashMap<View, Drawable> clearedBgs = new WeakHashMap<>();

        private WeakReference<View> activeStoryRoot;
        private WeakReference<View> activeStoryPill;
        private WeakReference<View> activeStoryMedia;
        private FrostedPillDrawable storyPillDrawable;
        private RenderNode storyBackdropNode;
        private RenderEffect storyBlurEffect;
        private float lastStoryOffX = Float.NaN, lastStoryOffY = Float.NaN;
        private int lastStoryW, lastStoryStripH;
        private long lastStoryDrawAt;
        private boolean storyHasSurface, storyHasTexture;

        private WeakReference<View> activeThreadContainer;
        private WeakReference<View> activeDmHeader;
        private WeakReference<View> activeComposeList;
        private WeakReference<View> activeDmComposer;
        private FrostedPillDrawable dmComposerDrawable;
        private RenderNode dmBackdropNode;
        private RenderEffect dmBlurEffect;
        private float lastDmOffX = Float.NaN, lastDmOffY = Float.NaN;
        private int lastDmW, lastDmStripH;
        private long lastDmDrawAt;
        private View lastDmSource;
        private boolean dmSourceHasSurface, dmSourceHasTexture;
        private float dmTopShift;
        private long dmTopShiftAt, dmTopCheckedAt;
        private boolean dmAtTop;
        private static final long DM_TOP_CHECK_MS = 120L;
        private static final float DM_MIRROR_DP = 160f;
        private static final float DM_HEADER_CLEARANCE_DP = 4f;

        private WeakReference<View> activeClipsRoot;
        private WeakReference<View> activeClipsMedia;

        Watcher(Activity activity, View decor) {
            this.activityRef = new WeakReference<>(activity);
            this.decorRef = new WeakReference<>(decor);
            this.density = activity.getResources().getDisplayMetrics().density;
            this.ids = new Ids(activity);
            markImmediateScan();
        }

        void markEager() {
            scanPending = true;
        }

        void markImmediateScan() {
            scanPending = true;
            lastScanAt = 0L;
        }

        @Override
        public boolean onPreDraw() {
            Activity activity = activityRef.get();
            View decor = decorRef.get();
            if (activity == null || decor == null || activity.isDestroyed()) return true;
            try {
                boolean extraHeaders = LiquidGlassNavBar.glassExtraHeaders();
                boolean searchPills = LiquidGlassNavBar.glassExploreSearch();
                boolean dmThread = LiquidGlassNavBar.glassDmThread();
                boolean storyBar = LiquidGlassNavBar.glassStoryBar();
                boolean feedPills = LiquidGlassNavBar.glassFeedPills();
                boolean ambientLight = LiquidGlassNavBar.glassAmbientLight();

                boolean any = extraHeaders || searchPills || dmThread || storyBar || feedPills || ambientLight;
                if (!any) {
                    if (wasAnyEnabled) {
                        restoreTree(decor);
                        wasAnyEnabled = false;
                    }
                    return true;
                }
                wasAnyEnabled = true;

                boolean dark = isNightMode();
                long now = SystemClock.uptimeMillis();
                if ((scanPending && now - lastScanAt >= MIN_EAGER_SCAN_MS)
                        || now - lastScanAt >= SCAN_INTERVAL_MS
                        || needsImmediateStoryRescan(storyBar, ambientLight)) {
                    scanPending = false;
                    lastScanAt = now;
                    scanTree(decor, extraHeaders, searchPills, dmThread, storyBar, feedPills, ambientLight, dark, 0);
                }
                if (storyBar) {
                    updateStoryBackdrop();
                }
                if (dmThread) {
                    updateDmBackdrop();
                    updateComposeTopClearance();
                } else {
                    clearComposeShift();
                }
                if (ambientLight) {
                    updateAmbientGlows(storyBar);
                }
            } catch (Throwable t) {
                View d = decorRef.get();
                if (d != null && d.getViewTreeObserver().isAlive()) {
                    d.getViewTreeObserver().removeOnPreDrawListener(this);
                }
                Log.e(LiquidGlassNavBar.TAG, "Overlay glass failed", t);
            }
            return true;
        }

        private boolean needsImmediateStoryRescan(boolean storyBar, boolean ambientLight) {
            if (!storyBar && !ambientLight) return false;
            View root = activeStoryRoot != null ? activeStoryRoot.get() : null;
            if (root == null) return false;
            if (!root.isAttachedToWindow() || !isCenteredOnScreen(root)) return true;
            View pill = activeStoryPill != null ? activeStoryPill.get() : null;
            View media = activeStoryMedia != null ? activeStoryMedia.get() : null;
            if (storyBar && (pill == null || !pill.isAttachedToWindow() || !(pill.getBackground() instanceof FrostedPillDrawable))) {
                return true;
            }
            return media == null || !media.isAttachedToWindow() || !isCenteredOnScreen(media);
        }

        private void scanTree(
                View v,
                boolean extraHeaders,
                boolean searchPills,
                boolean dmThread,
                boolean storyBar,
                boolean feedPills,
                boolean ambientLight,
                boolean dark,
                int depth) {
            if (v == null || v.getVisibility() != View.VISIBLE || v.getWidth() <= 0 || v.getHeight() <= 0) {
                return;
            }
            int viewId = v.getId();
            // HeaderBlurController and ShareSheetGlass own Home, Explore, and bottom sheets.
            if ((viewId == ids.bottomSheetContainer
                    || viewId == ids.mainFeedBar
                    || viewId == ids.exploreBar) && viewId != 0) {
                return;
            }
            // Skip off-screen pages inside ViewPagers.
            if (!isOnScreen(v)) return;

            // 1. Secondary Headers (Profile, DM Inbox, Activity/Notifications)
            if (viewId != View.NO_ID && isExtraHeaderId(viewId)) {
                if (extraHeaders) {
                    styleHeaderBar(v, viewId, dark, false);
                } else {
                    restoreGroup(v);
                }
            } else if (viewId == ids.actionBarContainer && viewId != 0 && !containsHomeOrExplore(v)) {
                if (extraHeaders) {
                    styleHeaderBar(v, viewId, dark, false);
                } else {
                    restoreGroup(v);
                }
            }

            // 2. DM Thread Root, Header, Composer & Media Share Disc
            if (viewId == ids.threadFragmentContainer && viewId != 0) {
                if (dmThread) {
                    activeThreadContainer = new WeakReference<>(v);
                } else {
                    activeThreadContainer = null;
                }
            }
            if (viewId == ids.directThreadHeader && viewId != 0) {
                if (dmThread) {
                    activeDmHeader = new WeakReference<>(v);
                    styleHeaderBar(v, viewId, dark, true);
                } else {
                    activeDmHeader = null;
                    restoreGroup(v);
                }
            }
            if (viewId == ids.composeThreadList && viewId != 0) {
                if (dmThread) {
                    activeComposeList = new WeakReference<>(v);
                } else {
                    if (v.getTranslationY() != 0f) v.setTranslationY(0f);
                    activeComposeList = null;
                }
            }
            if (viewId == ids.composerDivider && viewId != 0) {
                if (dmThread) hideDivider(v);
                else if (v.getAlpha() == 0f) v.setAlpha(1f);
            }
            if (viewId == ids.composerBottomContainer && viewId != 0) {
                if (dmThread) {
                    clearNeutralSurface(v);
                } else {
                    restoreClearedBg(v);
                }
            }
            if ((viewId == ids.composerTextArea || viewId == ids.composerContainer) && viewId != 0) {
                if (dmThread) {
                    styleDmComposer(v, dark);
                } else {
                    restoreClearedBg(v);
                    restorePill(v);
                    if (v == (activeDmComposer != null ? activeDmComposer.get() : null)) {
                        activeDmComposer = null;
                        dmComposerDrawable = null;
                    }
                }
            }
            if (viewId == ids.directShareButton && viewId != 0) {
                int bw = v.getWidth(), bh = v.getHeight();
                if (dmThread
                        && isDirectThreadShareDisc(v, ids.threadFragmentContainer, ids.rootClipsLayout)
                        && bw > 0 && bw <= Math.round(56 * density)
                        && Math.abs(bw - bh) <= Math.round(16 * density)) {
                    FrostedPillDrawable circle = applyPill(v, dark, true, true, -1f);
                    if (circle != null) circle.setDiameterPx(Math.min(36 * density, Math.min(bw, bh) - 2 * density));
                } else {
                    restorePill(v);
                }
            }

            // 3. Search Bars (outside Explore's action bar, which HeaderBlurController handles)
            if ((viewId == ids.searchRoundedBg || viewId == ids.searchFieldContainer) && viewId != 0) {
                if (searchPills) {
                    applyPillIfNeutral(v, dark, false, -1f);
                } else {
                    restorePill(v);
                }
            }

            // 4. Story Viewer Reply Bar, Toolbar & Ambient Mode
            if (viewId == ids.reelViewerRoot && viewId != 0) {
                if (isCenteredOnScreen(v)) {
                    if (storyBar || ambientLight) {
                        styleStoryViewer(v, storyBar, ambientLight);
                    } else {
                        restoreGroup(v);
                        clearStoryRefs();
                    }
                }
                return;
            }

            // 4b. Reels Root Ambient Mode (non-layout-modifying top/bottom video glow)
            if (viewId == ids.rootClipsLayout && viewId != 0 && isCenteredOnScreen(v)) {
                View media = ids.clipsVideoContainer != 0 ? v.findViewById(ids.clipsVideoContainer) : null;
                if (media == null && ids.videoContainer != 0) media = v.findViewById(ids.videoContainer);
                if (ambientLight && media != null && media.getVisibility() == View.VISIBLE
                        && media.getWidth() > 0 && media.getHeight() > 0) {
                    activeClipsRoot = new WeakReference<>(v);
                    activeClipsMedia = new WeakReference<>(media);
                    attachAmbientForeground(media, 0.85f);
                } else if (!ambientLight && media != null) {
                    restoreAmbient(media);
                }
            }

            // 5. Feed / Explore Overlay Pills (Carousel 1/5 & SlideInAndOutIconView mute/tag)
            if (viewId == ids.carouselIndexText && viewId != 0) {
                if (feedPills) {
                    applyPill(v, true, true, false, 14f);
                } else {
                    restorePill(v);
                }
                return;
            }
            if ((viewId == ids.slideoutIndicator && viewId != 0)
                    || (v.getHeight() <= Math.round(48 * density)
                    && v.getClass().getName().endsWith("SlideInAndOutIconView"))) {
                if (feedPills && v.getHeight() <= Math.round(48 * density)) {
                    applyPill(v, true, true, false, -1f);
                } else if (!feedPills) {
                    restorePill(v);
                }
                return;
            }

            if (depth >= 24 || !(v instanceof ViewGroup)) return;
            ViewGroup g = (ViewGroup) v;
            for (int i = 0, n = g.getChildCount(); i < n; i++) {
                scanTree(g.getChildAt(i), extraHeaders, searchPills, dmThread, storyBar, feedPills, ambientLight, dark, depth + 1);
            }
        }

        private boolean isExtraHeaderId(int id) {
            return (id == ids.profileBar && id != 0)
                    || (id == ids.directInboxBar && id != 0);
        }

        private boolean containsHomeOrExplore(View v) {
            if (ids.mainFeedBar != 0 && v.findViewById(ids.mainFeedBar) != null) return true;
            if (ids.exploreBar != 0 && v.findViewById(ids.exploreBar) != null) return true;
            return ids.directThreadHeader != 0 && v.findViewById(ids.directThreadHeader) != null;
        }

        private void styleHeaderBar(View header, int headerId, boolean dark, boolean isThread) {
            boolean headerDark = detectSurfaceDark(header, dark);
            if (ids.actionBarDivider != 0) {
                hideDivider(header.findViewById(ids.actionBarDivider));
            }
            if (ids.actionBarShadow != 0) {
                hideDivider(header.findViewById(ids.actionBarShadow));
            }
            if (headerId == ids.directInboxBar && ids.inboxScrim != 0 && header.getParent() instanceof View) {
                hideDivider(((View) header.getParent()).findViewById(ids.inboxScrim));
            }
            if (isThread) {
                if (ids.threadBlur != 0 && header.getParent() instanceof View) {
                    View blur = ((View) header.getParent()).findViewById(ids.threadBlur);
                    if (blur != null && blur.getVisibility() == View.VISIBLE && blur.getAlpha() < 0.85f) {
                        headerDark = true;
                    }
                }
                softenThreadHeader(header, headerDark);
            }
            for (int containerId : ids.buttonContainers) {
                if (containerId == 0) continue;
                View c = header.findViewById(containerId);
                if (!(c instanceof ViewGroup) || c.getVisibility() != View.VISIBLE) continue;
                ViewGroup group = (ViewGroup) c;
                for (int i = 0, n = group.getChildCount(); i < n; i++) {
                    View btn = group.getChildAt(i);
                    styleHeaderIconButton(btn, headerDark);
                }
            }
            for (int btnId : ids.singleButtons) {
                if (btnId == 0) continue;
                View btn = header.findViewById(btnId);
                if (btn != null) styleHeaderIconButton(btn, headerDark);
            }
            if (isThread) {
                styleThreadHeaderButtons(header, headerDark, 0);
            }
        }

        private void softenThreadHeader(View header, boolean dark) {
            Drawable bg = header.getBackground();
            if (bg == null) return;
            if (bg instanceof GradientDrawable) return;
            if (ShareSheetGlass.isNeutralBackground(bg)) {
                if (!clearedBgs.containsKey(header)) clearedBgs.put(header, bg);
                GradientDrawable feather = new GradientDrawable(
                        GradientDrawable.Orientation.TOP_BOTTOM,
                        dark
                                ? new int[]{0xC40B0E14, 0x7A0B0E14, 0x000B0E14}
                                : new int[]{0xD8FFFFFF, 0x90FFFFFF, 0x00FFFFFF});
                FrostedPillDrawable.setBackgroundKeepingPadding(header, feather);
            }
        }

        private void styleThreadHeaderButtons(View v, boolean dark, int depth) {
            if (v == null || v.getVisibility() != View.VISIBLE || depth > 5) return;
            int id = v.getId();
            if (id != 0 && (id == ids.threadTitleContainer || id == ids.headerAvatar
                    || id == ids.headerAvatarView || id == ids.avatarImageView || id == ids.profilePic)) {
                return;
            }
            String cls = v.getClass().getName();
            if (cls.contains("CircularImageView") || cls.contains("GradientSpinner")) return;
            if (v instanceof TextView) return;

            if (depth > 0) {
                int w = v.getWidth(), h = v.getHeight();
                boolean squareIcon = w >= Math.round(22 * density) && h >= Math.round(22 * density)
                        && w <= Math.round(68 * density) && Math.abs(w - h) <= Math.round(24 * density);
                if (squareIcon && (v.isClickable() || (id != 0 && id == ids.blendIcon) || v instanceof ImageView)) {
                    styleHeaderIconButton(v, dark);
                    return;
                }
            }
            if (!(v instanceof ViewGroup)) return;
            ViewGroup g = (ViewGroup) v;
            for (int i = 0, n = g.getChildCount(); i < n; i++) {
                styleThreadHeaderButtons(g.getChildAt(i), dark, depth + 1);
            }
        }

        private void styleHeaderIconButton(View btn, boolean dark) {
            if (btn == null || btn.getVisibility() != View.VISIBLE) return;
            int w = btn.getWidth(), h = btn.getHeight();
            if (w <= 0 || h <= 0) return;
            // Only circular icon buttons (skip wide text actions like "Clear" / "Next").
            if (w > Math.round(72 * density) || Math.abs(w - h) > Math.round(24 * density)) return;
            float diameter = Math.min(40 * density, Math.min(w, h) - 2 * density);
            if (diameter < 22 * density) return;
            FrostedPillDrawable pill = applyPill(btn, dark, false, true, -1f);
            if (pill != null) pill.setDiameterPx(diameter);
        }

        private void styleDmComposer(View composer, boolean dark) {
            // Clear opaque wrapper color on outer container when inner textarea holds the pill.
            if (composer.getId() == ids.composerContainer && ids.composerTextArea != 0) {
                View inner = composer.findViewById(ids.composerTextArea);
                if (inner != null && inner.getVisibility() == View.VISIBLE && inner.getWidth() > 0) {
                    clearSurface(composer);
                    return;
                }
            }
            boolean surfaceDark = detectSurfaceDark(composer, dark);
            // Use smoky dark glass contrast in dark mode / themed chats so white input text
            // remains readable even over white or bright media scrolling behind the composer.
            FrostedPillDrawable pill = applyPill(composer, surfaceDark, surfaceDark, false, -1f);
            if (pill != null) {
                activeDmComposer = new WeakReference<>(composer);
                dmComposerDrawable = pill;
            }
        }

        private void styleStoryViewer(View root, boolean storyBar, boolean ambientLight) {
            View prevRoot = activeStoryRoot != null ? activeStoryRoot.get() : null;
            if (prevRoot != root) {
                clearStoryRefs();
                activeStoryRoot = new WeakReference<>(root);
            }
            if (!storyBar) {
                activeStoryPill = null;
                storyPillDrawable = null;
            }
            scanStoryTree(root, storyBar, ambientLight, 0);
            if (ambientLight) {
                attachAmbientBackground(root, 0.9f);
            } else {
                restoreAmbient(root);
            }
        }

        private void scanStoryTree(View v, boolean storyBar, boolean ambientLight, int depth) {
            if (v == null || v.getVisibility() != View.VISIBLE || v.getWidth() <= 0 || v.getHeight() <= 0) {
                return;
            }
            if (!isOnScreen(v) || v.getAlpha() <= 0.01f) return;
            int id = v.getId();
            if (id != 0 && id == ids.reelViewerMediaContainer) {
                View prevMedia = activeStoryMedia != null ? activeStoryMedia.get() : null;
                activeStoryMedia = new WeakReference<>(v);
                storyHasSurface = hasSurfaceView(v, 0);
                storyHasTexture = !storyHasSurface && hasTextureView(v, 0);
                if (ambientLight) {
                    boolean changed = prevMedia != v;
                    attachAmbientForeground(v, 0.88f);
                    if (changed) {
                        Drawable fg = v.getForeground();
                        if (fg instanceof AmbientGlowDrawable) ((AmbientGlowDrawable) fg).resetSamples();
                    }
                } else {
                    restoreAmbient(v);
                }
            } else if (id != 0 && (id == ids.storyComposer || id == ids.storyComposerContainer)) {
                View target = v;
                if (id == ids.storyComposer && v.getBackground() == null
                        && v.getParent() instanceof View
                        && ((View) v.getParent()).getId() == ids.storyComposerContainer
                        && ((View) v.getParent()).getBackground() != null) {
                    target = (View) v.getParent();
                }
                if (storyBar) {
                    // Style composer itself unless an inner child composer owns the visible box.
                    if (!(id == ids.storyComposerContainer && ids.storyComposer != 0
                            && v.findViewById(ids.storyComposer) != null
                            && v.findViewById(ids.storyComposer).getBackground() != null)) {
                        FrostedPillDrawable pill = applyPill(target, true, true, false, -1f);
                        if (pill != null) {
                            activeStoryPill = new WeakReference<>(target);
                            storyPillDrawable = pill;
                        }
                    }
                } else {
                    restorePill(target);
                }
            } else if (id != 0 && (id == ids.toolbarBackground || id == ids.selfToolbarContainer
                    || id == ids.reelToolbarContainer)) {
                if (storyBar || ambientLight) {
                    clearNeutralSurface(v);
                } else {
                    restoreClearedBg(v);
                }
            } else if (id != 0 && id == ids.selfToolbarButtonRow && v instanceof ViewGroup) {
                ViewGroup row = (ViewGroup) v;
                for (int i = 0, n = row.getChildCount(); i < n; i++) {
                    styleStoryButtonView(row.getChildAt(i), storyBar);
                }
                return;
            } else if (id != 0 && isStoryButtonId(id)) {
                styleStoryButtonView(v, storyBar);
                return;
            }
            if (depth >= 16 || !(v instanceof ViewGroup)) return;
            ViewGroup g = (ViewGroup) v;
            for (int i = 0, n = g.getChildCount(); i < n; i++) {
                scanStoryTree(g.getChildAt(i), storyBar, ambientLight, depth + 1);
            }
        }

        private void styleStoryButtonView(View btn, boolean storyBar) {
            if (btn == null || btn.getVisibility() != View.VISIBLE) return;
            View iconTarget = findStoryButtonIconTarget(btn);
            if (!storyBar) {
                restorePill(btn);
                if (iconTarget != null && iconTarget != btn) restorePill(iconTarget);
                return;
            }
            if (iconTarget != null && iconTarget != btn) {
                restorePill(btn);
                unclipAncestors(iconTarget, ids.selfToolbarContainer, ids.reelToolbarContainer);
            }
            View target = iconTarget != null ? iconTarget : btn;
            int w = target.getWidth(), h = target.getHeight();
            if (w <= 0 || h <= 0 || w > Math.round(72 * density)) return;
            float base = Math.max(28 * density, Math.min(40 * density, Math.max(w, h) + 8 * density));
            FrostedPillDrawable circle = applyPill(target, true, true, true, -1f);
            if (circle != null) circle.setDiameterPx(Math.min(42 * density, base));
        }

        private View findStoryButtonIconTarget(View v) {
            if (!(v instanceof ViewGroup)) return v;
            ViewGroup g = (ViewGroup) v;
            boolean hasText = false;
            View candidate = null;
            for (int i = 0, n = g.getChildCount(); i < n; i++) {
                View child = g.getChildAt(i);
                if (child.getVisibility() != View.VISIBLE) continue;
                if (child instanceof TextView) {
                    hasText = true;
                } else if (child instanceof ImageView && child.getWidth() > 0 && child.getHeight() > 0) {
                    candidate = child;
                }
            }
            // If this container stacks an icon above a label ("Activity", "Share to", "Highlight",
            // "Mention", "More"), style only the icon so the circle never slices the label.
            if (hasText && candidate != null) return candidate;
            if (!hasText) return v;
            for (int i = 0, n = g.getChildCount(); i < n; i++) {
                View nested = findFirstImageView(g.getChildAt(i), 0);
                if (nested != null) return nested;
            }
            return v;
        }

        private static View findFirstImageView(View v, int depth) {
            if (v instanceof ImageView && v.getVisibility() == View.VISIBLE && v.getWidth() > 0) return v;
            if (depth >= 3 || !(v instanceof ViewGroup)) return null;
            ViewGroup g = (ViewGroup) v;
            for (int i = 0, n = g.getChildCount(); i < n; i++) {
                View found = findFirstImageView(g.getChildAt(i), depth + 1);
                if (found != null) return found;
            }
            return null;
        }

        private static void unclipAncestors(View child, int stopIdA, int stopIdB) {
            for (ViewParent p = child.getParent(); p instanceof ViewGroup; p = p.getParent()) {
                ViewGroup g = (ViewGroup) p;
                if (g.getClipChildren()) g.setClipChildren(false);
                if (g.getClipToPadding()) g.setClipToPadding(false);
                int id = g.getId();
                if (id != 0 && (id == stopIdA || id == stopIdB)) break;
            }
        }

        private boolean isStoryButtonId(int id) {
            for (int btnId : ids.storyButtons) {
                if (btnId == id) return true;
            }
            return false;
        }

        @SuppressLint("NewApi")
        private void updateStoryBackdrop() {
            View root = activeStoryRoot != null ? activeStoryRoot.get() : null;
            View pill = activeStoryPill != null ? activeStoryPill.get() : null;
            FrostedPillDrawable drawable = storyPillDrawable;
            if (root == null || pill == null || drawable == null
                    || !root.isAttachedToWindow() || !pill.isAttachedToWindow() || !pill.isShown() || root.getWidth() <= 0) {
                if (drawable != null) drawable.setBackdropNode(null, false, 0f, 0f);
                return;
            }
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S
                    || LiquidGlassNavBar.solid()
                    || Math.abs(root.getTranslationX()) > 1f) {
                drawable.setBackdropNode(null, false, 0f, 0f);
                return;
            }
            View media = activeStoryMedia != null ? activeStoryMedia.get() : null;
            if (media == null || !media.isAttachedToWindow() || !isOnScreen(media)) {
                media = ids.reelViewerMediaContainer != 0 ? root.findViewById(ids.reelViewerMediaContainer) : null;
                if (media != null) {
                    storyHasSurface = hasSurfaceView(media, 0);
                    storyHasTexture = !storyHasSurface && hasTextureView(media, 0);
                }
            }
            if (media == null || media.getVisibility() != View.VISIBLE
                    || media.getWidth() <= 0 || media.getHeight() <= 0 || storyHasSurface) {
                drawable.setBackdropNode(null, false, 0f, 0f);
                return;
            }
            int w = media.getWidth(), h = media.getHeight();
            int pillH = pill.getHeight();
            if (pillH <= 0) return;

            pill.getLocationInWindow(loc);
            int pillLeft = loc[0], pillTop = loc[1];
            media.getLocationInWindow(loc);
            int mediaLeft = loc[0], mediaTop = loc[1];

            int blurPx = Math.max(1, Math.round(STORY_BLUR_DP * density * BACKDROP_BLUR_SCALE));
            if (storyBackdropNode == null) {
                storyBackdropNode = new RenderNode("StoryGlassBackdrop");
            }
            if (storyBlurEffect == null) {
                storyBlurEffect = RenderEffect.createBlurEffect(blurPx, blurPx, Shader.TileMode.CLAMP);
                storyBackdropNode.setRenderEffect(storyBlurEffect);
            }
            int blurPadPx = Math.round(STORY_BLUR_DP * density * 2f);
            // Record just the horizontal strip behind the bottom bar at 0.5x scale for fast GPU blur.
            int stripTop = Math.max(0, (pillTop - mediaTop) - blurPadPx);
            int stripBottom = Math.min(h, (pillTop - mediaTop) + pillH + blurPadPx);
            int stripH = stripBottom - stripTop;
            if (stripH <= 0) return;

            int nw = Math.max(1, Math.round(w * BACKDROP_BLUR_SCALE));
            int nh = Math.max(1, Math.round(stripH * BACKDROP_BLUR_SCALE));
            float offX = pillLeft - mediaLeft;
            float offY = (pillTop - mediaTop) - stripTop;
            boolean geometryChanged = offX != lastStoryOffX || offY != lastStoryOffY
                    || nw != lastStoryW || nh != lastStoryStripH
                    || !storyBackdropNode.hasDisplayList();
            long now = SystemClock.uptimeMillis();
            boolean mediaActive = media.isDirty() || (storyHasTexture && now - lastStoryDrawAt >= STORY_VIDEO_REFRESH_MS);
            if (geometryChanged || mediaActive) {
                storyBackdropNode.setPosition(0, 0, nw, nh);
                RecordingCanvas rc = storyBackdropNode.beginRecording(nw, nh);
                try {
                    rc.scale(nw / (float) w, nh / (float) stripH);
                    rc.translate(0f, -stripTop);
                    media.draw(rc);
                } finally {
                    storyBackdropNode.endRecording();
                }
                lastStoryDrawAt = now;
            }
            lastStoryOffX = offX;
            lastStoryOffY = offY;
            lastStoryW = nw;
            lastStoryStripH = nh;
            drawable.setBackdropNode(storyBackdropNode, true, offX, offY, BACKDROP_BLUR_SCALE);
            if (geometryChanged || mediaActive) pill.invalidate();
        }

        @SuppressLint("NewApi")
        private void updateDmBackdrop() {
            View threadRoot = activeThreadContainer != null ? activeThreadContainer.get() : null;
            View composer = activeDmComposer != null ? activeDmComposer.get() : null;
            FrostedPillDrawable drawable = dmComposerDrawable;
            if (threadRoot == null || composer == null || drawable == null
                    || !threadRoot.isAttachedToWindow() || !composer.isAttachedToWindow() || !composer.isShown()
                    || threadRoot.getWidth() <= 0 || composer.getHeight() <= 0) {
                if (drawable != null) drawable.setBackdropNode(null, false, 0f, 0f);
                return;
            }
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || LiquidGlassNavBar.solid()) {
                drawable.setBackdropNode(null, false, 0f, 0f);
                return;
            }
            View bgView = ids.threadBgContainer != 0 ? threadRoot.findViewById(ids.threadBgContainer) : null;
            View listView = ids.threadListContainer != 0 ? threadRoot.findViewById(ids.threadListContainer) : null;
            View composeView = resolveTrackedView(activeComposeList, threadRoot, ids.composeThreadList);
            View source = resolveDmMessageSource(listView, composeView, bgView);
            if (source != lastDmSource) {
                lastDmSource = source;
                dmSourceHasSurface = source != null && hasSurfaceView(threadRoot, 0);
                dmSourceHasTexture = source != null && !dmSourceHasSurface && hasTextureView(source, 0);
            }
            if (source == null || source.getWidth() <= 0 || source.getHeight() <= 0 || dmSourceHasSurface) {
                drawable.setBackdropNode(null, false, 0f, 0f);
                return;
            }
            boolean isComposeSource = source == composeView;

            composer.getLocationInWindow(loc);
            int compLeft = loc[0], compTop = loc[1];
            threadRoot.getLocationInWindow(loc);
            int rootLeft = loc[0], rootTop = loc[1];

            int w = threadRoot.getWidth();
            int h = threadRoot.getHeight();
            int compH = composer.getHeight();
            int blurPx = Math.max(1, Math.round(DM_BLUR_DP * density * BACKDROP_BLUR_SCALE));
            if (dmBackdropNode == null) {
                dmBackdropNode = new RenderNode("DmComposerGlassBackdrop");
            }
            if (dmBlurEffect == null) {
                dmBlurEffect = RenderEffect.createBlurEffect(blurPx, blurPx, Shader.TileMode.CLAMP);
                dmBackdropNode.setRenderEffect(dmBlurEffect);
            }
            int blurPadPx = Math.round(DM_BLUR_DP * density * 2f);
            int stripTop = Math.max(0, (compTop - rootTop) - blurPadPx);
            int stripBottom = Math.min(h, (compTop - rootTop) + compH + blurPadPx);
            int stripH = stripBottom - stripTop;
            if (stripH <= 0) return;

            int nw = Math.max(1, Math.round(w * BACKDROP_BLUR_SCALE));
            int nh = Math.max(1, Math.round(stripH * BACKDROP_BLUR_SCALE));
            float offX = compLeft - rootLeft;
            float offY = (compTop - rootTop) - stripTop;
            boolean geometryChanged = offX != lastDmOffX || offY != lastDmOffY
                    || nw != lastDmW || nh != lastDmStripH
                    || !dmBackdropNode.hasDisplayList();
            long now = SystemClock.uptimeMillis();
            boolean contentDirty = source.isDirty()
                    || (bgView != null && bgView.isDirty())
                    || (dmSourceHasTexture && now - lastDmDrawAt >= DM_BLUR_REFRESH_MS);
            if (geometryChanged || contentDirty) {
                dmBackdropNode.setPosition(0, 0, nw, nh);
                RecordingCanvas rc = dmBackdropNode.beginRecording(nw, nh);
                try {
                    rc.scale(nw / (float) w, nh / (float) stripH);
                    if (bgView != null && bgView.getVisibility() == View.VISIBLE && bgView.getWidth() > 0) {
                        bgView.getLocationInWindow(loc);
                        rc.save();
                        rc.translate(loc[0] - rootLeft, (loc[1] - rootTop) - stripTop);
                        bgView.draw(rc);
                        rc.restore();
                    }
                    View drawnList = isComposeSource ? composeView
                            : (listView != null && listView.getVisibility() == View.VISIBLE && listView.getWidth() > 0 ? listView : null);
                    if (drawnList != null) {
                        drawnList.getLocationInWindow(loc);
                        int drawX = loc[0] - rootLeft;
                        int drawY = (loc[1] - rootTop) - stripTop;
                        rc.save();
                        rc.translate(drawX, drawY);
                        drawnList.draw(rc);
                        rc.restore();
                        if (isComposeSource && drawY + drawnList.getHeight() < stripH) {
                            drawMirroredBottomTail(rc, drawnList, drawX, drawY);
                        }
                    }
                } finally {
                    dmBackdropNode.endRecording();
                }
                lastDmDrawAt = now;
            }
            lastDmOffX = offX;
            lastDmOffY = offY;
            lastDmW = nw;
            lastDmStripH = nh;
            drawable.setBackdropNode(dmBackdropNode, true, offX, offY, BACKDROP_BLUR_SCALE);
            if (geometryChanged || contentDirty) composer.invalidate();
        }

        private View resolveTrackedView(WeakReference<View> ref, View root, int fallbackId) {
            View v = ref != null ? ref.get() : null;
            if (v != null && v.isAttachedToWindow()) return v;
            return fallbackId != 0 ? root.findViewById(fallbackId) : null;
        }

        /**
         * Instagram's Compose DM list stops partway above the composer; mirror its bottom strip
         * downwards inside the blurred backdrop so the pill sits over matching frost instead of a solid band.
         */
        @SuppressLint("NewApi")
        private void drawMirroredBottomTail(RecordingCanvas rc, View list, int drawX, int drawY) {
            int lh = list.getHeight();
            int lw = list.getWidth();
            if (lh <= 0 || lw <= 0) return;
            int reach = Math.min(lh, Math.round(DM_MIRROR_DP * density));
            int save = rc.save();
            rc.translate(drawX, drawY + lh);
            rc.scale(1f, -1f);
            rc.translate(0f, -lh);
            rc.clipRect(0, lh - reach, lw, lh);
            list.draw(rc);
            rc.restoreToCount(save);
        }

        private void updateComposeTopClearance() {
            View compose = activeComposeList != null ? activeComposeList.get() : null;
            View header = activeDmHeader != null ? activeDmHeader.get() : null;
            if (compose == null || header == null || !compose.isAttachedToWindow()
                    || !header.isAttachedToWindow() || !compose.isShown() || !header.isShown()) {
                clearComposeShift();
                return;
            }
            long now = SystemClock.uptimeMillis();
            if (now - dmTopCheckedAt >= DM_TOP_CHECK_MS) {
                dmTopCheckedAt = now;
                dmAtTop = isComposeListAtTop(compose);
            }
            compose.getLocationInWindow(loc);
            float listTop = loc[1] - compose.getTranslationY();
            header.getLocationInWindow(loc);
            float headerBottom = loc[1] + header.getHeight();
            float target = computeComposeTopTarget(dmAtTop, headerBottom, listTop, DM_HEADER_CLEARANCE_DP * density);
            float dt = dmTopShiftAt == 0L ? 16.667f : Math.max(0f, Math.min(50f, now - dmTopShiftAt));
            dmTopShiftAt = now;
            float shift = dmTopShift + (target - dmTopShift) * (1f - (float) Math.pow(0.78, dt / 16.667f));
            if (Math.abs(target - shift) < 0.5f) shift = target;
            if (shift == dmTopShift && compose.getTranslationY() == Math.round(shift)) return;
            dmTopShift = shift;
            compose.setTranslationY(Math.round(shift));
            if (shift != target) compose.postInvalidateOnAnimation();
        }

        private void clearComposeShift() {
            View compose = activeComposeList != null ? activeComposeList.get() : null;
            if (compose != null && compose.getTranslationY() != 0f) {
                compose.setTranslationY(0f);
            }
            dmTopShift = 0f;
            dmTopShiftAt = 0L;
            dmTopCheckedAt = 0L;
            dmAtTop = false;
        }

        private void updateAmbientGlows(boolean storyBar) {
            View storyRoot = activeStoryRoot != null ? activeStoryRoot.get() : null;
            View storyMedia = activeStoryMedia != null ? activeStoryMedia.get() : null;
            if (storyRoot != null && storyMedia != null && storyRoot.isAttachedToWindow() && storyMedia.isAttachedToWindow()) {
                boolean storyDirty = storyMedia.isDirty();
                Drawable fg = storyMedia.getForeground();
                if (fg instanceof AmbientGlowDrawable && ((AmbientGlowDrawable) fg).maybeRefresh(storyMedia, storyMedia, storyDirty)) {
                    storyMedia.invalidate();
                }
                Drawable bg = storyRoot.getBackground();
                if (bg instanceof AmbientGlowDrawable && ((AmbientGlowDrawable) bg).maybeRefresh(storyRoot, storyMedia, storyDirty)) {
                    storyRoot.invalidate();
                }
            }
            View clipsRoot = activeClipsRoot != null ? activeClipsRoot.get() : null;
            View clipsMedia = activeClipsMedia != null ? activeClipsMedia.get() : null;
            if (clipsRoot != null && clipsMedia != null && clipsRoot.isAttachedToWindow() && clipsMedia.isAttachedToWindow()
                    && isCenteredOnScreen(clipsRoot)) {
                Drawable fg = clipsMedia.getForeground();
                if (fg instanceof AmbientGlowDrawable
                        && ((AmbientGlowDrawable) fg).maybeRefresh(clipsMedia, clipsMedia, clipsMedia.isDirty())) {
                    clipsMedia.invalidate();
                }
            }
        }

        private FrostedPillDrawable applyPillIfNeutral(View v, boolean dark, boolean mediaSurface, float cornerDp) {
            Drawable bg = v.getBackground();
            if (bg instanceof FrostedPillDrawable) {
                ((FrostedPillDrawable) bg).setDark(dark);
                return (FrostedPillDrawable) bg;
            }
            if (bg != null && !ShareSheetGlass.isNeutralBackground(bg)) return null;
            return applyPill(v, dark, mediaSurface, false, cornerDp);
        }

        private FrostedPillDrawable applyPill(
                View v, boolean dark, boolean mediaSurface, boolean circle, float cornerDp) {
            Drawable bg = v.getBackground();
            if (bg instanceof FrostedPillDrawable) {
                FrostedPillDrawable existing = (FrostedPillDrawable) bg;
                existing.setDark(dark);
                return existing;
            }
            FrostedPillDrawable pill = new FrostedPillDrawable(density, circle, mediaSurface);
            pill.setOriginal(bg);
            pill.setInsets(FrostedPillDrawable.opticalInsets(bg));
            pill.setDark(dark);
            if (cornerDp > 0f) pill.setCornerDp(cornerDp);
            FrostedPillDrawable.setBackgroundKeepingPadding(v, pill);
            return pill;
        }

        private void clearNeutralSurface(View v) {
            Drawable bg = v.getBackground();
            if (bg == null || bg instanceof FrostedPillDrawable) return;
            if (!ShareSheetGlass.isNeutralBackground(bg)) return;
            if (!clearedBgs.containsKey(v)) clearedBgs.put(v, bg);
            FrostedPillDrawable.setBackgroundKeepingPadding(v, null);
        }

        private void clearSurface(View v) {
            Drawable bg = v.getBackground();
            if (bg == null || bg instanceof FrostedPillDrawable) return;
            if (!clearedBgs.containsKey(v)) clearedBgs.put(v, bg);
            FrostedPillDrawable.setBackgroundKeepingPadding(v, null);
        }

        private void restoreClearedBg(View v) {
            if (!clearedBgs.containsKey(v)) return;
            Drawable orig = clearedBgs.remove(v);
            FrostedPillDrawable.setBackgroundKeepingPadding(v, orig);
        }

        private void attachAmbientBackground(View v, float alphaScale) {
            Drawable bg = v.getBackground();
            if (bg instanceof AmbientGlowDrawable) {
                ((AmbientGlowDrawable) bg).setEnabled(true);
                ((AmbientGlowDrawable) bg).setEdgeAlphaScale(alphaScale);
                return;
            }
            AmbientGlowDrawable glow = new AmbientGlowDrawable(density, bg);
            glow.setEdgeAlphaScale(alphaScale);
            FrostedPillDrawable.setBackgroundKeepingPadding(v, glow);
        }

        private void attachAmbientForeground(View v, float alphaScale) {
            Drawable fg = v.getForeground();
            if (fg instanceof AmbientGlowDrawable) {
                ((AmbientGlowDrawable) fg).setEnabled(true);
                ((AmbientGlowDrawable) fg).setEdgeAlphaScale(alphaScale);
                return;
            }
            AmbientGlowDrawable glow = new AmbientGlowDrawable(density, fg);
            glow.setEdgeAlphaScale(alphaScale);
            v.setForeground(glow);
        }

        private static void restoreAmbient(View v) {
            if (v == null) return;
            Drawable bg = v.getBackground();
            if (bg instanceof AmbientGlowDrawable) {
                FrostedPillDrawable.setBackgroundKeepingPadding(v, ((AmbientGlowDrawable) bg).original());
            }
            Drawable fg = v.getForeground();
            if (fg instanceof AmbientGlowDrawable) {
                v.setForeground(((AmbientGlowDrawable) fg).original());
            }
        }

        private static void hideDivider(View divider) {
            if (divider != null && divider.getAlpha() != 0f) divider.setAlpha(0f);
        }

        private static void restorePill(View v) {
            Drawable bg = v.getBackground();
            if (bg instanceof FrostedPillDrawable) {
                FrostedPillDrawable.setBackgroundKeepingPadding(v, ((FrostedPillDrawable) bg).original());
            }
        }

        private void restoreGroup(View root) {
            if (root == null) return;
            restoreClearedBg(root);
            restorePill(root);
            restoreAmbient(root);
            if (!(root instanceof ViewGroup)) return;
            ViewGroup g = (ViewGroup) root;
            for (int i = 0, n = g.getChildCount(); i < n; i++) {
                restoreGroup(g.getChildAt(i));
            }
        }

        private void clearStoryRefs() {
            activeStoryRoot = null;
            activeStoryPill = null;
            activeStoryMedia = null;
            storyPillDrawable = null;
            storyHasSurface = false;
            storyHasTexture = false;
        }

        private void restoreTree(View root) {
            restoreGroup(root);
            clearStoryRefs();
            clearComposeShift();
            activeThreadContainer = null;
            activeDmHeader = null;
            activeComposeList = null;
            activeDmComposer = null;
            dmComposerDrawable = null;
            lastDmSource = null;
            dmSourceHasSurface = false;
            dmSourceHasTexture = false;
            activeClipsRoot = null;
            activeClipsMedia = null;
        }

        private boolean isCenteredOnScreen(View v) {
            if (v.getParent() == null) return false;
            v.getLocationInWindow(loc);
            View decor = decorRef.get();
            int w = decor != null ? decor.getWidth() : 0;
            if (w <= 0) return true;
            int cx = loc[0] + v.getWidth() / 2;
            return cx >= 0 && cx <= w;
        }

        private boolean isOnScreen(View v) {
            if (v.getParent() == null) return false;
            v.getLocationInWindow(loc);
            View decor = decorRef.get();
            int w = decor != null ? decor.getWidth() : 0;
            return w <= 0 || (loc[0] + v.getWidth() > 0 && loc[0] < w);
        }

        private boolean isNightMode() {
            Activity activity = activityRef.get();
            if (activity == null) return false;
            int mode = activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
            return mode == Configuration.UI_MODE_NIGHT_YES;
        }

        private static boolean detectSurfaceDark(View v, boolean fallback) {
            for (View cur = v; cur != null; ) {
                float lum = ShareSheetGlass.luminance(cur.getBackground());
                if (lum >= 0f) return lum < 0.4f;
                ViewParent p = cur.getParent();
                cur = p instanceof View ? (View) p : null;
            }
            return fallback;
        }

        private static boolean hasSurfaceView(View v, int depth) {
            if (v instanceof SurfaceView) return v.getVisibility() == View.VISIBLE && v.getWidth() > 1;
            if (depth >= 5 || !(v instanceof ViewGroup)) return false;
            ViewGroup g = (ViewGroup) v;
            for (int i = 0, n = g.getChildCount(); i < n; i++) {
                if (hasSurfaceView(g.getChildAt(i), depth + 1)) return true;
            }
            return false;
        }

        private static boolean hasTextureView(View v, int depth) {
            if (v instanceof android.view.TextureView) return v.getVisibility() == View.VISIBLE && v.getWidth() > 1;
            if (depth >= 5 || !(v instanceof ViewGroup)) return false;
            ViewGroup g = (ViewGroup) v;
            for (int i = 0, n = g.getChildCount(); i < n; i++) {
                if (hasTextureView(g.getChildAt(i), depth + 1)) return true;
            }
            return false;
        }
    }

    static View resolveDmMessageSource(View legacyList, View composeList, View bgView) {
        if (composeList != null && composeList.getVisibility() == View.VISIBLE
                && composeList.getWidth() > 0 && composeList.getHeight() > 0) {
            return composeList;
        }
        if (legacyList != null && legacyList.getVisibility() == View.VISIBLE) {
            return legacyList;
        }
        return bgView;
    }

    static boolean isComposeListAtTop(View composeList) {
        if (composeList == null) return false;
        View content = composeList instanceof ViewGroup && ((ViewGroup) composeList).getChildCount() > 0
                ? ((ViewGroup) composeList).getChildAt(0)
                : composeList;
        return !content.canScrollVertically(-1) && content.canScrollVertically(1);
    }

    static float computeComposeTopTarget(boolean atTop, float headerBottomY, float listTopY, float clearancePx) {
        if (!atTop) return 0f;
        return Math.max(0f, headerBottomY + clearancePx - listTopY);
    }

    static boolean isDirectThreadShareDisc(View button, int threadContainerId, int clipsRootId) {
        if (button == null || threadContainerId == 0) return false;
        for (ViewParent p = button.getParent(); p instanceof View; p = p.getParent()) {
            int id = ((View) p).getId();
            if (id != 0) {
                if (clipsRootId != 0 && id == clipsRootId) return false;
                if (id == threadContainerId) return true;
            }
        }
        return false;
    }
}
