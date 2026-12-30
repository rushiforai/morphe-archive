package app.voidhack.extension.applemusic.tablet;

import app.voidhack.extension.applemusic.diagnostics.PatchLog;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Outline;
import android.graphics.SurfaceTexture;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.util.Size;
import android.view.Gravity;
import android.view.Surface;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.WeakHashMap;

public final class SplitArtwork extends FrameLayout implements TextureView.SurfaceTextureListener {
    private static final String TAG = "VoidhackSplitArtwork";
    private static final String DETAIL_SQUARE_KEY = "motionDetailSquare";
    private static final String FALLBACK_SQUARE_KEY = "motionSquareVideo1x1";
    private static final String SONG_CLASS = "com.apple.android.music.model.Song";
    private static final String BASE_CONTENT_ITEM_CLASS = "com.apple.android.music.model.BaseContentItem";
    private static final String EDITORIAL_VIDEO_CLASS =
            "com.apple.android.music.mediaapi.models.internals.EditorialVideo";
    private static final String CONTROLLER_CLASS =
            "com.apple.android.music.playback.controller.SimpleMediaPlayerController";

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Set<SplitArtwork> activeInstances =
            Collections.newSetFromMap(new WeakHashMap<>());
    private static String lastEnrichedTrackId;
    private static String lastEnrichedUrl;

    private static volatile boolean reflectionReady;
    private static Class<?> songClass;
    private static Method getEditorialVideosMethod;
    private static Class<?> baseContentItemClass;
    private static Method getIdMethod;
    private static Class<?> editorialVideoClass;
    private static Method getVideoMethod;
    private static Constructor<?> controllerCtor;
    private static Method enableAudioMethod;
    private static Method enableVideoMethod;
    private static Method setRepeatModeMethod;
    private static Method setMaxVideoSizeMethod;
    private static Method setVideoOutputSurfaceMethod;
    private static Method prepareMethod;
    private static Method playMethod;
    private static Method pauseMethod;
    private static Method stopMethod;
    private static Method resetMethod;
    private static Method releaseMethod;
    private static Method isPlayingMethod;

    private Size artworkSize;
    private TextureView motionSurface;
    private View thumbnail;
    private Object controller;
    private SurfaceTexture surfaceTexture;
    private Surface videoSurface;
    private String currentTrackId;
    private String currentUrl;
    private String preparedUrl;
    private boolean attached;
    private boolean windowVisible;
    private boolean sheetExpanded = true;
    private boolean reducedMotion;
    private boolean firstFrameShown;

    public SplitArtwork(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public static int size(Resources resources, int nativeDimension) {
        Configuration config = resources.getConfiguration();
        if (config.orientation != Configuration.ORIENTATION_LANDSCAPE) {
            return resources.getDimensionPixelSize(nativeDimension);
        }
        return splitSize(resources);
    }

    private static int splitSize(Resources resources) {
        Configuration config = resources.getConfiguration();
        float density = resources.getDisplayMetrics().density;
        if (config.smallestScreenWidthDp < 600 || config.screenWidthDp < 720) {
            // Request enough pixels before the timeline and metadata have been measured.
            // onMeasure fits the cover to the space those controls actually leave.
            return Math.max(1, Math.round(Math.min(config.screenWidthDp * 0.5f, config.screenHeightDp) * density));
        }
        // Music 26 regularExtended reserves 60pt above, 267pt for controls,
        // 38/50pt between regions and 56pt below. Android supplies window dp.
        float gutter = config.screenWidthDp <= 1194 ? 38 : 50;
        float height = config.screenHeightDp - 60 - 267 - gutter - 56;
        float width = config.screenWidthDp * 0.5f - 146;
        return Math.round(Math.max(1f, Math.min(width, height)) * density);
    }

    @SuppressWarnings("unused")
    public static void onTrack(View page, Object playbackItem, boolean expanded, boolean reducedMotion) {
        SplitArtwork artwork = find(page);
        if (artwork == null) return;
        String trackId = extractTrackId(playbackItem);
        String url = reducedMotion ? null : extractSquareMotionUrl(playbackItem);
        if (url == null && !reducedMotion && trackId != null && trackId.equals(lastEnrichedTrackId)) {
            url = lastEnrichedUrl;
        }
        artwork.currentTrackId = trackId;
        artwork.sheetExpanded = expanded;
        artwork.reducedMotion = reducedMotion;
        artwork.setMotionUrl(url);
    }

    @SuppressWarnings("unused")
    public static void onEnrichedTrack(Object playbackItem, boolean reducedMotion) {
        if (playbackItem == null) return;
        String trackId = extractTrackId(playbackItem);
        String url = reducedMotion ? null : extractSquareMotionUrl(playbackItem);
        if (trackId == null || (!reducedMotion && url == null)) return;
        Runnable apply = () -> {
            if (reducedMotion) {
                lastEnrichedUrl = null;
                for (SplitArtwork artwork : activeInstances) {
                    if (artwork != null) {
                        artwork.reducedMotion = true;
                        artwork.setMotionUrl(null);
                    }
                }
                return;
            }
            lastEnrichedTrackId = trackId;
            lastEnrichedUrl = url;
            for (SplitArtwork artwork : activeInstances) {
                if (artwork == null || artwork.reducedMotion) continue;
                if (trackId.equals(artwork.currentTrackId) || artwork.currentTrackId == null) {
                    artwork.currentTrackId = trackId;
                    artwork.setMotionUrl(url);
                }
            }
        };
        if (Looper.myLooper() == Looper.getMainLooper()) {
            apply.run();
        } else {
            MAIN.post(apply);
        }
    }

    @SuppressWarnings("unused")
    public static void onSheetCollapsed(View page) {
        setSheetExpanded(page, false);
    }

    @SuppressWarnings("unused")
    public static void onSheetExpanded(View page) {
        setSheetExpanded(page, true);
        SplitControls.showQueue(page);
    }

    public static void setSheetExpanded(View page, boolean expanded) {
        SplitArtwork artwork = find(page);
        if (artwork == null) return;
        if (artwork.sheetExpanded != expanded) {
            artwork.sheetExpanded = expanded;
            artwork.syncPlayback();
        }
    }

    private static SplitArtwork find(View root) {
        if (root == null) return null;
        if (root instanceof SplitArtwork artwork) return artwork;
        SplitArtwork header = inTrackHeader(root);
        if (header != null) return header;
        if (root instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                SplitArtwork found = find(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    private static SplitArtwork inTrackHeader(View root) {
        int headerId = root.getResources().getIdentifier(
                "current_player_item", "id", root.getContext().getPackageName());
        if (headerId != 0) {
            View header = root.findViewById(headerId);
            if (header instanceof ViewGroup group && group.getChildCount() > 0
                    && group.getChildAt(0) instanceof SplitArtwork artwork) {
                return artwork;
            }
        }
        return null;
    }

    @Override protected void onFinishInflate() {
        super.onFinishInflate();
        // Glide can request the artwork before the first layout. The card and
        // both of its native image targets must already advertise the full size.
        ViewGroup card = (ViewGroup) getChildAt(0);
        updateArtworkSize(card, splitSize(getResources()));
        int thumbId = getResources().getIdentifier("thumbnail", "id", getContext().getPackageName());
        thumbnail = thumbId != 0 ? card.findViewById(thumbId) : null;
        attachMotionSurface(card);
    }

    private void attachMotionSurface(ViewGroup card) {
        TextureView surface = new TextureView(getContext());
        surface.setLayoutParams(new FrameLayout.LayoutParams(artworkSize.getWidth(), artworkSize.getHeight(), Gravity.CENTER));
        surface.setVisibility(View.GONE);
        surface.setAlpha(0f);
        surface.setSurfaceTextureListener(this);
        float cornerRadius = resolveCornerRadius(card);
        if (cornerRadius > 0f) {
            surface.setClipToOutline(true);
            surface.setOutlineProvider(new ViewOutlineProvider() {
                @Override public void getOutline(View view, Outline outline) {
                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), cornerRadius);
                }
            });
        }
        card.addView(surface);
        motionSurface = surface;
    }

    private float resolveCornerRadius(View card) {
        try {
            Method getRadius = card.getClass().getMethod("getRadius");
            Object value = getRadius.invoke(card);
            if (value instanceof Float f && f > 0f) return f;
        } catch (Throwable ignored) {
        }
        int dimenId = getResources().getIdentifier("corner_radius_s", "dimen", getContext().getPackageName());
        return dimenId != 0 ? getResources().getDimension(dimenId) : 0f;
    }

    public static Size currentSize(View page, Size initialSize, int nativeDimension) {
        if (page == null) return initialSize;
        SplitArtwork artwork = inTrackHeader(page);
        if (artwork != null && artwork.artworkSize != null) return artwork.artworkSize;
        int side = size(page.getResources(), nativeDimension);
        return initialSize.getWidth() == side && initialSize.getHeight() == side
                ? initialSize : new Size(side, side);
    }

    private void updateArtworkSize(ViewGroup card, int side) {
        if (artworkSize == null || side != artworkSize.getWidth()) {
            artworkSize = new Size(side, side);
            ViewGroup.LayoutParams bounds = card.getLayoutParams();
            bounds.width = bounds.height = side;
            if (controller != null) invokeQuietly(setMaxVideoSizeMethod, controller, side, side);
        }
        // Native media transitions can write their old target again after a resize.
        // Keep their aspect ratio while fitting the current card.
        for (int i = 0; i < card.getChildCount(); i++) {
            View child = card.getChildAt(i);
            ViewGroup.LayoutParams bounds = child.getLayoutParams();
            if (bounds.height == side) continue;
            bounds.width = bounds.height > 0 && bounds.width > 0
                    ? Math.round(side * ((float) bounds.width / bounds.height)) : side;
            bounds.height = side;
            child.forceLayout();
            card.forceLayout();
        }
    }

    @Override protected void onMeasure(int widthSpec, int heightSpec) {
        int preferred = splitSize(getResources());
        // Apple Music owns the card's scale during player transitions. Fit its layout bounds instead.
        int side = Math.min(preferred, Math.min(resolveSize(preferred, widthSpec), resolveSize(preferred, heightSpec)));
        if (side > 0) updateArtworkSize((ViewGroup) getChildAt(0), side);
        super.onMeasure(widthSpec, heightSpec);
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        attached = true;
        windowVisible = getWindowVisibility() == VISIBLE;
        activeInstances.add(this);
        if (!reducedMotion && currentUrl == null && currentTrackId != null
                && currentTrackId.equals(lastEnrichedTrackId) && lastEnrichedUrl != null) {
            setMotionUrl(lastEnrichedUrl);
        } else {
            syncPlayback();
        }
    }

    @Override protected void onDetachedFromWindow() {
        attached = false;
        windowVisible = false;
        activeInstances.remove(this);
        releasePlayer();
        super.onDetachedFromWindow();
    }

    @Override protected void onVisibilityChanged(View changedView, int visibility) {
        super.onVisibilityChanged(changedView, visibility);
        syncPlayback();
    }

    @Override protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        windowVisible = visibility == VISIBLE;
        syncPlayback();
    }

    private void setMotionUrl(String url) {
        if (url != null && url.isEmpty()) url = null;
        if (Objects.equals(url, currentUrl)) {
            syncPlayback();
            return;
        }
        currentUrl = url;
        preparedUrl = null;
        firstFrameShown = false;
        if (motionSurface == null) return;
        motionSurface.animate().cancel();
        motionSurface.setAlpha(0f);
        if (url == null) {
            releasePlayer();
            motionSurface.setVisibility(View.GONE);
            return;
        }
        if (controller != null) {
            invokeQuietly(setVideoOutputSurfaceMethod, controller, (Object) null);
            invokeQuietly(stopMethod, controller);
            invokeQuietly(resetMethod, controller);
        }
        motionSurface.setVisibility(View.VISIBLE);
        syncPlayback();
    }

    private void syncPlayback() {
        if (motionSurface == null) return;
        boolean hasUrl = currentUrl != null && !currentUrl.isEmpty();
        boolean coverVisible = thumbnail == null || thumbnail.getVisibility() == VISIBLE;
        boolean shouldPlay = hasUrl && attached && windowVisible && isShown() && sheetExpanded && coverVisible;
        if (!shouldPlay) {
            if (controller != null && isControllerPlaying()) {
                invokeQuietly(pauseMethod, controller);
            }
            if (!coverVisible && motionSurface.getVisibility() == VISIBLE) {
                motionSurface.animate().cancel();
                motionSurface.setAlpha(0f);
                motionSurface.setVisibility(View.GONE);
            }
            return;
        }
        if (motionSurface.getVisibility() != VISIBLE) {
            motionSurface.setVisibility(View.VISIBLE);
        }
        SurfaceTexture st = surfaceTexture != null ? surfaceTexture : motionSurface.getSurfaceTexture();
        if (st == null) return;
        surfaceTexture = st;
        if (!ensureController()) return;
        if (videoSurface == null || !videoSurface.isValid()) {
            if (videoSurface != null) videoSurface.release();
            videoSurface = new Surface(st);
        }
        invokeQuietly(setVideoOutputSurfaceMethod, controller, videoSurface);
        if (!currentUrl.equals(preparedUrl)) {
            preparedUrl = currentUrl;
            firstFrameShown = false;
            motionSurface.animate().cancel();
            motionSurface.setAlpha(0f);
            invokeQuietly(prepareMethod, controller, currentUrl, Boolean.TRUE);
        } else {
            invokeQuietly(playMethod, controller);
        }
    }

    private boolean ensureController() {
        if (controller != null) return true;
        ensureReflection(getContext().getClassLoader());
        if (controllerCtor == null) return false;
        try {
            Object player = controllerCtor.newInstance();
            enableAudioMethod.invoke(player, Boolean.FALSE);
            enableVideoMethod.invoke(player, Boolean.TRUE);
            setRepeatModeMethod.invoke(player, 2);
            setMaxVideoSizeMethod.invoke(player, artworkSize.getWidth(), artworkSize.getHeight());
            controller = player;
            return true;
        } catch (Throwable t) {
            PatchLog.w(TAG, "Failed to create animated artwork controller", t);
            return false;
        }
    }

    private boolean isControllerPlaying() {
        if (controller == null || isPlayingMethod == null) return false;
        try {
            return Boolean.TRUE.equals(isPlayingMethod.invoke(controller));
        } catch (Throwable ignored) {
            return false;
        }
    }

    private void detachSurface() {
        if (controller != null) {
            invokeQuietly(setVideoOutputSurfaceMethod, controller, (Object) null);
            invokeQuietly(stopMethod, controller);
            invokeQuietly(resetMethod, controller);
        }
        preparedUrl = null;
        firstFrameShown = false;
        if (videoSurface != null) {
            videoSurface.release();
            videoSurface = null;
        }
        surfaceTexture = null;
        if (motionSurface != null) {
            motionSurface.animate().cancel();
            motionSurface.setAlpha(0f);
        }
    }

    private void releasePlayer() {
        detachSurface();
        if (controller != null) {
            invokeQuietly(releaseMethod, controller);
            controller = null;
        }
    }

    @Override public void onSurfaceTextureAvailable(SurfaceTexture surface, int width, int height) {
        surfaceTexture = surface;
        syncPlayback();
    }

    @Override public void onSurfaceTextureSizeChanged(SurfaceTexture surface, int width, int height) {
    }

    @Override public boolean onSurfaceTextureDestroyed(SurfaceTexture surface) {
        detachSurface();
        return true;
    }

    @Override public void onSurfaceTextureUpdated(SurfaceTexture surface) {
        if (!firstFrameShown && motionSurface != null && currentUrl != null
                && currentUrl.equals(preparedUrl) && isControllerPlaying()) {
            firstFrameShown = true;
            motionSurface.animate().cancel();
            motionSurface.animate().alpha(1f).setDuration(200L).start();
        }
    }

    private static String extractTrackId(Object playbackItem) {
        if (playbackItem == null) return null;
        ensureReflection(playbackItem.getClass().getClassLoader());
        if (baseContentItemClass == null || !baseContentItemClass.isInstance(playbackItem)
                || getIdMethod == null) {
            return null;
        }
        try {
            Object id = getIdMethod.invoke(playbackItem);
            return id instanceof String s && !s.isEmpty() ? s : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String extractSquareMotionUrl(Object playbackItem) {
        if (playbackItem == null) return null;
        ensureReflection(playbackItem.getClass().getClassLoader());
        if (songClass == null || !songClass.isInstance(playbackItem)
                || getEditorialVideosMethod == null || editorialVideoClass == null || getVideoMethod == null) {
            return null;
        }
        try {
            Object rawMap = getEditorialVideosMethod.invoke(playbackItem);
            if (!(rawMap instanceof Map<?, ?> map) || map.isEmpty()) return null;
            Object videoObj = map.get(DETAIL_SQUARE_KEY);
            if (videoObj == null) {
                videoObj = map.get(FALLBACK_SQUARE_KEY);
            }
            if (videoObj == null || !editorialVideoClass.isInstance(videoObj)) return null;
            Object url = getVideoMethod.invoke(videoObj);
            return url instanceof String s && !s.isEmpty() ? s : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void ensureReflection(ClassLoader loader) {
        if (reflectionReady || loader == null) return;
        synchronized (SplitArtwork.class) {
            if (reflectionReady) return;
            try {
                songClass = loader.loadClass(SONG_CLASS);
                getEditorialVideosMethod = songClass.getMethod("getEditorialVideos");
                baseContentItemClass = loader.loadClass(BASE_CONTENT_ITEM_CLASS);
                getIdMethod = baseContentItemClass.getMethod("getId");
                editorialVideoClass = loader.loadClass(EDITORIAL_VIDEO_CLASS);
                getVideoMethod = editorialVideoClass.getMethod("getVideo");
                Class<?> ctrl = loader.loadClass(CONTROLLER_CLASS);
                controllerCtor = ctrl.getConstructor();
                enableAudioMethod = ctrl.getMethod("enableAudioTrack", boolean.class);
                enableVideoMethod = ctrl.getMethod("enableVideoTrack", boolean.class);
                setRepeatModeMethod = ctrl.getMethod("setRepeatMode", int.class);
                setMaxVideoSizeMethod = ctrl.getMethod("setMaxVideoSize", int.class, int.class);
                setVideoOutputSurfaceMethod = ctrl.getMethod("setVideoOutputSurface", Surface.class);
                prepareMethod = ctrl.getMethod("prepare", String.class, boolean.class);
                playMethod = ctrl.getMethod("play");
                pauseMethod = ctrl.getMethod("pause");
                stopMethod = ctrl.getMethod("stop");
                resetMethod = ctrl.getMethod("reset");
                releaseMethod = ctrl.getMethod("release");
                isPlayingMethod = ctrl.getMethod("isPlaying");
            } catch (Throwable t) {
                PatchLog.w(TAG, "Animated artwork reflection unavailable", t);
            }
            reflectionReady = true;
        }
    }

    private static void invokeQuietly(Method method, Object target, Object... args) {
        if (method == null || target == null) return;
        try {
            method.invoke(target, args);
        } catch (Throwable ignored) {
        }
    }
}
