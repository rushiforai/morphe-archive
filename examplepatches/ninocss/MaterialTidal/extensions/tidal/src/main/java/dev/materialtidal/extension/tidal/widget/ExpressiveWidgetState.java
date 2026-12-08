package dev.materialtidal.extension.tidal.widget;

import android.content.Context;
import android.util.Log;

import java.lang.reflect.Method;

/**
 * Immutable playback & metadata snapshot read safely from TIDAL's active playback queue
 * and service state for rendering MaterialTidal's homescreen widgets.
 */
final class ExpressiveWidgetState {

    private static final String TAG = "MaterialTidalWidget";

    final boolean hasTrack;
    final String title;
    final String artist;
    final String coverKey;
    final boolean isPlaying;
    final boolean isBuffering;
    final boolean isFavorite;
    final boolean canSkipPrev;
    final boolean canSkipNext;

    private static volatile Method mGetMediaItemParent;
    private static volatile Method mParentGetTitle;
    private static volatile Method mParentGetMediaItem;
    private static volatile Method mMediaGetArtistNames;
    private static volatile Method mMediaGetAlbum;
    private static volatile Method mAlbumGetCover;
    private static volatile Method mTrackIsUpload;
    private static volatile Method mVideoGetImageId;

    private ExpressiveWidgetState(
            boolean hasTrack,
            String title,
            String artist,
            String coverKey,
            boolean isPlaying,
            boolean isBuffering,
            boolean isFavorite,
            boolean canSkipPrev,
            boolean canSkipNext
    ) {
        this.hasTrack = hasTrack;
        this.title = title;
        this.artist = artist;
        this.coverKey = coverKey;
        this.isPlaying = isPlaying;
        this.isBuffering = isBuffering;
        this.isFavorite = isFavorite;
        this.canSkipPrev = canSkipPrev;
        this.canSkipNext = canSkipNext;
    }

    static ExpressiveWidgetState empty() {
        return new ExpressiveWidgetState(
                false,
                "TIDAL",
                "Tap to play music",
                null,
                false,
                false,
                false,
                false,
                false
        );
    }

    static ExpressiveWidgetState readCurrentState(Context ctx) {
        try {
            Object queueItem = ExpressiveWidgetBridge.nativeGetCurrentItem();
            if (queueItem == null) {
                return empty();
            }

            Object parent = invokeNoArg(queueItem, "getMediaItemParent", mGetMediaItemParent, true);
            if (parent == null) {
                return empty();
            }

            Object mediaItem = invokeNoArg(parent, "getMediaItem", mParentGetMediaItem, false);
            String title = asString(invokeNoArg(parent, "getTitle", mParentGetTitle, false));
            if (title == null || title.trim().isEmpty()) {
                title = "TIDAL";
            }

            String artist = mediaItem != null
                    ? asString(invokeNoArg(mediaItem, "getArtistNames", mMediaGetArtistNames, false))
                    : null;
            if (artist == null) {
                artist = "";
            }

            String coverKey = null;
            if (mediaItem != null) {
                String clsName = mediaItem.getClass().getName();
                if (clsName.endsWith(".Track") || clsName.contains("Track")) {
                    boolean isUpload = Boolean.TRUE.equals(invokeOptionalNoArg(mediaItem, "isUpload"));
                    if (!isUpload) {
                        Object album = invokeOptionalNoArg(mediaItem, "getAlbum");
                        if (album != null) {
                            coverKey = asString(invokeOptionalNoArg(album, "getCover"));
                        }
                    }
                } else {
                    coverKey = asString(invokeOptionalNoArg(mediaItem, "getImageId"));
                    if (coverKey == null) {
                        Object album = invokeOptionalNoArg(mediaItem, "getAlbum");
                        if (album != null) {
                            coverKey = asString(invokeOptionalNoArg(album, "getCover"));
                        }
                    }
                }
            }

            int serviceState = ExpressiveWidgetBridge.nativeGetServicePlayState();
            boolean isPlaying = serviceState == 1;
            boolean isBuffering = serviceState == 2;
            boolean isFavorite = mediaItem != null && ExpressiveWidgetBridge.nativeIsFavoriteMediaItem(mediaItem);
            boolean canSkipPrev = ExpressiveWidgetBridge.nativeCanSkipPrev();
            boolean canSkipNext = ExpressiveWidgetBridge.nativeCanSkipNext();

            return new ExpressiveWidgetState(
                    true,
                    title,
                    artist,
                    coverKey,
                    isPlaying,
                    isBuffering,
                    isFavorite,
                    canSkipPrev,
                    canSkipNext
            );
        } catch (Throwable t) {
            Log.w(TAG, "Failed reading widget playback state", t);
            return empty();
        }
    }

    private static Object invokeNoArg(Object target, String name, Method cached, boolean isParentLookup) {
        if (target == null) {
            return null;
        }
        try {
            Method m = cached;
            if (m == null || !m.getDeclaringClass().isInstance(target)) {
                m = findMethod(target.getClass(), name);
                if (m != null) {
                    m.setAccessible(true);
                    if (isParentLookup) {
                        mGetMediaItemParent = m;
                    } else if ("getMediaItem".equals(name)) {
                        mParentGetMediaItem = m;
                    } else if ("getTitle".equals(name)) {
                        mParentGetTitle = m;
                    } else if ("getArtistNames".equals(name)) {
                        mMediaGetArtistNames = m;
                    }
                }
            }
            return m != null ? m.invoke(target) : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object invokeOptionalNoArg(Object target, String name) {
        if (target == null) {
            return null;
        }
        try {
            Method m = null;
            if ("getAlbum".equals(name)) m = mMediaGetAlbum;
            else if ("getCover".equals(name)) m = mAlbumGetCover;
            else if ("isUpload".equals(name)) m = mTrackIsUpload;
            else if ("getImageId".equals(name)) m = mVideoGetImageId;

            if (m == null || !m.getDeclaringClass().isInstance(target)) {
                m = findMethod(target.getClass(), name);
                if (m != null) {
                    m.setAccessible(true);
                    if ("getAlbum".equals(name)) mMediaGetAlbum = m;
                    else if ("getCover".equals(name)) mAlbumGetCover = m;
                    else if ("isUpload".equals(name)) mTrackIsUpload = m;
                    else if ("getImageId".equals(name)) mVideoGetImageId = m;
                }
            }
            return m != null ? m.invoke(target) : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Method findMethod(Class<?> cls, String name) {
        Class<?> cur = cls;
        while (cur != null && cur != Object.class) {
            try {
                return cur.getDeclaredMethod(name);
            } catch (NoSuchMethodException ignored) {
                for (Method ifaceM : cur.getMethods()) {
                    if (name.equals(ifaceM.getName()) && ifaceM.getParameterCount() == 0) {
                        return ifaceM;
                    }
                }
            }
            cur = cur.getSuperclass();
        }
        return null;
    }

    private static String asString(Object obj) {
        return obj != null ? obj.toString() : null;
    }
}
