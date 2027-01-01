/*
 * [INPUT]: DualSubsConfig、PlaygraphBridge 與 ReflectionHelper
 * [OUTPUT]: 播放進度、字幕軌與 hydration 回呼
 * [POS]: 控制器存取 Netflix 物件的介面
 * [PROTOCOL]: 变更时更新此头部，然后检查 CLAUDE.md
 */
package io.github.nekoouo.extension.netflix.dualsubs;

import android.os.Handler;
import android.os.Looper;
import android.util.LongSparseArray;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Centralized reflective bridge into Netflix playback/manifest classes using symbols
 * injected into {@link DualSubsConfig} at patch time.
 */
public final class NetflixBridge {
    public interface HydrationCallback {
        void onHydrated(List<TrackSelector.TrackInfo> tracks);
        void onError(String reason);
    }

    private NetflixBridge() {}

    public static Object getCurrentSession(Object playlistVideoView) {
        return playlistVideoView == null
                ? null
                : ReflectionHelper.readObjectField(playlistVideoView, DualSubsConfig.pvvSessionField());
    }

    public static long getPositionMs(Object playlistVideoView, Object session) {
        if (playlistVideoView != null) {
            Long pos = invokeLong(playlistVideoView, DualSubsConfig.pvvGetPositionMsMethod());
            if (pos != null) {
                return pos.longValue();
            }
        }
        if (session != null) {
            Long pos = invokeLong(session, DualSubsConfig.sessionGetPositionMsMethod());
            if (pos != null) {
                return pos.longValue();
            }
        }
        return 0L;
    }

    public static long getPlayableId(Object session) {
        if (session == null) {
            return -1L;
        }
        Long id = invokeLong(session, DualSubsConfig.sessionGetPlayableIdMethod());
        if ((id == null || id <= 0L) && PlaygraphBridge.supports(session)) {
            try {
                return PlaygraphBridge.currentMovieId(session);
            } catch (ReflectiveOperationException ignored) {
                return -1L;
            }
        }
        return id == null ? -1L : id.longValue();
    }

    public static Object getManifest(Object session, long playableId) {
        if (session == null || playableId <= 0L) {
            return null;
        }
        try {
            boolean graph = PlaygraphBridge.supports(session);
            if (graph) {
                try {
                    Object manifest = PlaygraphBridge.manifest(session, playableId);
                    if (manifest != null) return manifest;
                } catch (ReflectiveOperationException ex) {
                    DualSubsLog.w("Playgraph window unavailable, checking manifest cache", ex);
                }
            }
            Object cache = graph ? PlaygraphBridge.cache(session)
                    : ReflectionHelper.readObjectField(session, DualSubsConfig.sessionManifestCacheField());
            if (cache == null) {
                return null;
            }
            Method getMethod = ReflectionHelper.findMethod(
                    cache.getClass(), DualSubsConfig.manifestCacheGetMethod(), long.class);
            return getMethod == null ? null : getMethod.invoke(cache, Long.valueOf(playableId));
        } catch (Throwable t) {
            DualSubsLog.w("getManifest failed", t);
            return null;
        }
    }

    public static List<TrackSelector.TrackInfo> readTracks(Object manifest) {
        List<TrackSelector.TrackInfo> result = new ArrayList<TrackSelector.TrackInfo>();
        if (manifest == null) {
            return result;
        }
        try {
            Method method = ReflectionHelper.findMethod(
                    manifest.getClass(), DualSubsConfig.manifestGetTextTracksMethod());
            if (method == null) {
                return result;
            }
            Object rawList = method.invoke(manifest);
            if (!(rawList instanceof List)) {
                return result;
            }
            List<?> list = (List<?>) rawList;
            for (int i = 0; i < list.size(); i++) {
                TrackSelector.TrackInfo info = convertTrack(list.get(i));
                if (info != null) {
                    result.add(info);
                }
            }
        } catch (Throwable t) {
            DualSubsLog.w("readTracks failed", t);
        }
        return result;
    }

    private static TrackSelector.TrackInfo convertTrack(Object item) {
        if (item == null) {
            return null;
        }
        try {
            String newTrackId = ReflectionHelper.readStringField(item, "newTrackId");
            if (newTrackId.isEmpty()) {
                newTrackId = ReflectionHelper.readStringField(item, "new_track_id");
            }
            if (newTrackId.isEmpty()) {
                newTrackId = ReflectionHelper.readStringField(item, "id");
            }
            List<String> encodingProfiles = new ArrayList<String>();
            Object rawProfiles = ReflectionHelper.readObjectField(item, "encodingProfileNames");
            if (rawProfiles instanceof List) {
                List<?> profileList = (List<?>) rawProfiles;
                for (int i = 0; i < profileList.size(); i++) {
                    Object p = profileList.get(i);
                    if (p instanceof String) {
                        encodingProfiles.add((String) p);
                    }
                }
            }
            Map<String, List<String>> profileUrls = extractProfileUrls(
                    ReflectionHelper.readObjectField(item, "downloadables"));
            return new TrackSelector.TrackInfo(
                    newTrackId,
                    ReflectionHelper.readStringField(item, "language"),
                    ReflectionHelper.readStringField(item, "languageDescription"),
                    ReflectionHelper.readStringField(item, "trackType"),
                    ReflectionHelper.readBooleanField(item, "isForcedNarrative"),
                    ReflectionHelper.readBooleanField(item, "isNoneTrack")
                            || "None".equalsIgnoreCase(ReflectionHelper.readStringField(item, "id")),
                    ReflectionHelper.readBooleanField(item, "isHydrated"),
                    profileUrls,
                    encodingProfiles);
        } catch (Throwable t) {
            DualSubsLog.w("convertTrack failed", t);
            return null;
        }
    }

    private static Map<String, List<String>> extractProfileUrls(Object rawDownloadables) {
        Map<String, List<String>> profileUrls = new HashMap<String, List<String>>();
        if (!(rawDownloadables instanceof Map)) {
            return profileUrls;
        }
        Map<?, ?> dlMap = (Map<?, ?>) rawDownloadables;
        for (Map.Entry<?, ?> entry : dlMap.entrySet()) {
            if (!(entry.getKey() instanceof String) || entry.getValue() == null) {
                continue;
            }
            String profile = (String) entry.getKey();
            if (TrackSelector.PROFILE_IMAGE_CMISC.equalsIgnoreCase(profile)) {
                continue;
            }
            List<String> urls = extractUrlsFromDownloadable(entry.getValue());
            if (!urls.isEmpty()) {
                profileUrls.put(profile, urls);
            }
        }
        return profileUrls;
    }

    private static List<String> extractUrlsFromDownloadable(Object downloadable) {
        List<String> urls = new ArrayList<String>();
        Object rawUrls = ReflectionHelper.readObjectField(downloadable, "urls");
        if (rawUrls instanceof List) {
            List<?> list = (List<?>) rawUrls;
            for (int i = 0; i < list.size(); i++) {
                String u = ReflectionHelper.readStringField(list.get(i), "url");
                if (TrackSelector.isValidSubtitleUrl(u) && !urls.contains(u)) {
                    urls.add(u);
                }
            }
        }
        Object rawDownloadUrls = ReflectionHelper.readObjectField(downloadable, "downloadUrls");
        if (rawDownloadUrls instanceof Map) {
            for (Object val : ((Map<?, ?>) rawDownloadUrls).values()) {
                if (val instanceof String) {
                    String u = (String) val;
                    if (TrackSelector.isValidSubtitleUrl(u) && !urls.contains(u)) {
                        urls.add(u);
                    }
                }
            }
        }
        return urls;
    }

    /**
     * Requests manifest hydration for a secondary subtitle track WITHOUT calling kXQ.c(long)
     * (avoids AtomicBoolean lock and does not switch the primary subtitle track).
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void hydrateTrack(
            final Object session,
            final long playableId,
            final String targetTrackId,
            final HydrationCallback callback) {
        final Handler mainHandler = new Handler(Looper.getMainLooper());
        if (session == null || playableId <= 0L || targetTrackId == null || targetTrackId.isEmpty()) {
            notifyErrorOnMain(mainHandler, callback, "Invalid hydration arguments");
            return;
        }
        try {
            Object manifest = getManifest(session, playableId);
            if (manifest == null) {
                notifyErrorOnMain(mainHandler, callback, "Manifest not available");
                return;
            }
            String pbcId = ReflectionHelper.invokeStringMethod(manifest, DualSubsConfig.manifestGetPbcIdMethod());
            boolean isV3 = "v3".equals(ReflectionHelper.invokeStringMethodOrNull(
                    manifest, DualSubsConfig.manifestGetVersionMethod()));
            final String audioTrackId;
            final String videoTrackId;
            final Object options;
            final Object client;
            if (PlaygraphBridge.supports(session)) {
                Object selection = PlaygraphBridge.selection(session, playableId);
                audioTrackId = ReflectionHelper.readStringFieldOrNull(selection, DualSubsConfig.graphAudioId());
                videoTrackId = ReflectionHelper.readStringFieldOrNull(selection, DualSubsConfig.videoTrackIdField());
                options = PlaygraphBridge.options(session);
                client = ReflectionHelper.readObjectField(PlaygraphBridge.player(session), DualSubsConfig.graphClient());
            } else {
                audioTrackId = resolveCurrentAudioTrackId(session, isV3);
                videoTrackId = resolveCurrentVideoTrackId(session, playableId, isV3);
                Method factory = ReflectionHelper.findMethod(
                        session.getClass(), DualSubsConfig.sessionManifestOptionsFactoryMethod(), long.class);
                if (factory == null) {
                    notifyErrorOnMain(mainHandler, callback, "ManifestOptions factory missing");
                    return;
                }
                options = factory.invoke(session, Long.valueOf(playableId));
                client = ReflectionHelper.readObjectField(session, DualSubsConfig.sessionManifestClientField());
            }
            Object rawMap = options == null
                    ? null
                    : ReflectionHelper.readObjectField(options, DualSubsConfig.manifestOptionsMapField());
            if (!(rawMap instanceof Map)) {
                notifyErrorOnMain(mainHandler, callback, "ManifestOptions map missing");
                return;
            }

            ClassLoader cl = session.getClass().getClassLoader();
            Class<?> reqClass = Class.forName(DualSubsConfig.hydrationRequestClass(), false, cl);
            Constructor<?> reqCtor = reqClass.getConstructor(
                    int.class, String.class, String.class, String.class, String.class, String.class);
            Object req = reqCtor.newInstance(
                    Integer.valueOf(2), pbcId, null, videoTrackId, audioTrackId, targetTrackId);
            ((Map) rawMap).put(Long.valueOf(playableId), req);

            if (client == null) {
                notifyErrorOnMain(mainHandler, callback, "ManifestClient is null");
                return;
            }
            final Class<?> callbackIface = Class.forName(DualSubsConfig.manifestClientCallbackInterface(), false, cl);
            final Object proxy = buildCallbackProxy(cl, callbackIface, mainHandler, callback);
            final Method clientMethod = ReflectionHelper.findMethod(
                    client.getClass(),
                    DualSubsConfig.manifestClientMethod(),
                    List.class, callbackIface, options.getClass(), boolean.class);
            if (clientMethod == null) {
                notifyErrorOnMain(mainHandler, callback, "ManifestClient method missing");
                return;
            }
            final List<Long> ids = Collections.singletonList(Long.valueOf(playableId));
            Runnable call = new Runnable() {
                @Override
                public void run() {
                    try {
                        clientMethod.invoke(client, ids, proxy, options, Boolean.TRUE);
                    } catch (Throwable t) {
                        DualSubsLog.w("ManifestClient hydration invoke failed", t);
                        notifyErrorOnMain(mainHandler, callback,
                                t.getMessage() == null ? "Invoke failed" : t.getMessage());
                    }
                }
            };
            if (Looper.myLooper() == Looper.getMainLooper()) {
                call.run();
            } else {
                mainHandler.post(call);
            }
        } catch (Throwable t) {
            DualSubsLog.w("hydrateTrack failed", t);
            notifyErrorOnMain(mainHandler, callback,
                    t.getMessage() == null ? "Hydration failed" : t.getMessage());
        }
    }

    private static Object buildCallbackProxy(
            ClassLoader cl,
            Class<?> iface,
            final Handler mainHandler,
            final HydrationCallback callback) {
        final String successName = DualSubsConfig.callbackSuccessMethod();
        final String errorName = DualSubsConfig.callbackErrorMethod();
        return Proxy.newProxyInstance(cl, new Class<?>[]{iface}, new InvocationHandler() {
            @Override
            public Object invoke(Object proxyObj, Method method, Object[] args) {
                String name = method.getName();
                if ("equals".equals(name)) {
                    return Boolean.valueOf(proxyObj == (args != null && args.length > 0 ? args[0] : null));
                }
                if ("hashCode".equals(name)) {
                    return Integer.valueOf(System.identityHashCode(proxyObj));
                }
                if ("toString".equals(name)) {
                    return "DualSubsHydrationCallback@" + Integer.toHexString(System.identityHashCode(proxyObj));
                }
                if (successName.equals(name) && args != null && args.length >= 2 && args[1] != null) {
                    final List<TrackSelector.TrackInfo> hydrated = readTracks(args[1]);
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            if (callback != null) {
                                callback.onHydrated(hydrated);
                            }
                        }
                    });
                } else if (errorName.equals(name)) {
                    final String msg = (args != null && args.length >= 2 && args[1] != null)
                            ? String.valueOf(args[1]) : "Hydration error";
                    notifyErrorOnMain(mainHandler, callback, msg);
                }
                return null;
            }
        });
    }

    /**
     * Resolves requiredAudioTrackId matching kXQ.java:500-504: returns {@code null} when unavailable.
     */
    private static String resolveCurrentAudioTrackId(Object session, boolean isV3) {
        try {
            if (isV3) {
                return ReflectionHelper.invokeStringMethodOrNull(
                        session, DualSubsConfig.sessionGetAudioTrackIdV3Method());
            }
            String methodName = DualSubsConfig.sessionGetCurrentAudioTrackMethod();
            String fieldName = DualSubsConfig.audioTrackIdField();
            Method m = ReflectionHelper.findMethod(session.getClass(), methodName);
            Object track = m == null ? null : m.invoke(session);
            return track == null ? null : ReflectionHelper.readStringFieldOrNull(track, fieldName);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * Resolves requiredVideoTrackId matching kXQ.java:511-526 with synchronized access on LongSparseArray.
     */
    private static String resolveCurrentVideoTrackId(Object session, long playableId, boolean isV3) {
        if (!isV3) {
            return "";
        }
        try {
            Object mapObj = ReflectionHelper.readObjectField(session, DualSubsConfig.sessionVideoTrackMapField());
            if (mapObj instanceof LongSparseArray) {
                synchronized (mapObj) {
                    Object val = ((LongSparseArray<?>) mapObj).get(playableId);
                    if (val instanceof String) {
                        return (String) val;
                    }
                    Object cache = ReflectionHelper.readObjectField(session, DualSubsConfig.sessionVideoCacheField());
                    if (cache == null) {
                        return "";
                    }
                    Method get = ReflectionHelper.findMethod(cache.getClass(), DualSubsConfig.videoCacheGetMethod(), long.class);
                    Object state = get == null ? null : get.invoke(cache, Long.valueOf(playableId));
                    Object selection = ReflectionHelper.readObjectField(state, DualSubsConfig.videoSelectionField());
                    return ReflectionHelper.readStringField(selection, DualSubsConfig.videoTrackIdField());
                }
            }
        } catch (Throwable ignored) {
        }
        return "";
    }

    private static Long invokeLong(Object target, String name) {
        try {
            Method m = ReflectionHelper.findMethod(target.getClass(), name);
            Object res = m == null ? null : m.invoke(target);
            return res instanceof Number ? Long.valueOf(((Number) res).longValue()) : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void notifyErrorOnMain(Handler mainHandler, final HydrationCallback callback, final String reason) {
        if (callback == null) {
            return;
        }
        if (Looper.myLooper() == Looper.getMainLooper()) {
            callback.onError(reason);
        } else {
            mainHandler.post(new Runnable() {
                @Override
                public void run() {
                    callback.onError(reason);
                }
            });
        }
    }
}
