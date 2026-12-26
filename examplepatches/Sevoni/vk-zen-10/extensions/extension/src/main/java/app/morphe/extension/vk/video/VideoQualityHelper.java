package app.morphe.extension.vk.video;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.morphe.extension.vk.layout.NavigationFilter;

public class VideoQualityHelper {

    private static final String TAG = "VideoQualityHelper";
    public static final String KEY_VIDEO_QUALITY = "pref_video_quality";
    public static final String DEFAULT_QUALITY = "auto";

    public static final String[] QUALITY_VALUES = {
        "auto", "1080", "720", "480", "360"
    };

    public static final String[] QUALITY_TITLES = {
        "Авто (по умолчанию)",
        "1080p Full HD",
        "720p HD",
        "480p",
        "360"
    };

    public static final String[] QUALITY_SUBTITLES = {
        "Стандартное поведение VK (адаптивный битрейт)",
        "Максимальная четкость",
        "Оптимальный баланс качества и трафика",
        "Среднее качество",
        "Базовое качество (экономия трафика)"
    };

    private static final Pattern HEIGHT_PATTERN = Pattern.compile("height:\\s*(\\d+)");

    public static String getPreferredQualitySetting() {
        try {
            SharedPreferences prefs = NavigationFilter.getPrefs(null);
            if (prefs != null) {
                return prefs.getString(KEY_VIDEO_QUALITY, DEFAULT_QUALITY);
            }
        } catch (Throwable t) {
            Log.e(TAG, "Error getting preferred quality setting", t);
        }
        return DEFAULT_QUALITY;
    }

    public static void savePreferredQuality(Context context, String quality) {
        try {
            SharedPreferences prefs = NavigationFilter.getPrefs(context);
            if (prefs != null) {
                prefs.edit().putString(KEY_VIDEO_QUALITY, quality).commit();
            }
        } catch (Throwable t) {
            Log.e(TAG, "Error saving preferred quality setting", t);
        }
    }

    public static String getQualityTitle(String value) {
        for (int i = 0; i < QUALITY_VALUES.length; i++) {
            if (QUALITY_VALUES[i].equalsIgnoreCase(value)) {
                return QUALITY_TITLES[i];
            }
        }
        return QUALITY_TITLES[0];
    }

    public static String getQualitySubtitle(String value) {
        for (int i = 0; i < QUALITY_VALUES.length; i++) {
            if (QUALITY_VALUES[i].equalsIgnoreCase(value)) {
                return QUALITY_SUBTITLES[i];
            }
        }
        return QUALITY_SUBTITLES[0];
    }

    /**
     * Intercepts player quality selection in OneVideoPlayerQualityExt.c(OneVideoPlayer, int)
     * (xsna.o7k0 in VK 10.4, xsna.bvj0 in 10.0).
     * If originalQuality <= 0 (i.e. -2 or -4 representing auto / initial startup),
     * it resolves and applies the best matching track resolution according to user preference.
     * If user explicitly selected a positive resolution in UI, it is preserved.
     */
    public static int getPreferredQuality(Object player, int originalQuality) {
        try {
            // Do not override explicit user selection during active playback
            if (originalQuality > 0) {
                return originalQuality;
            }

            String pref = getPreferredQualitySetting();
            if (DEFAULT_QUALITY.equals(pref) || pref == null || pref.isEmpty()) {
                return originalQuality;
            }

            int targetHeight;
            try {
                targetHeight = Integer.parseInt(pref);
            } catch (NumberFormatException e) {
                return originalQuality;
            }

            if (player == null) {
                return originalQuality;
            }

            // Retrieve available tracks: try player.i0() or fallback e0()/z()
            List<?> tracks = getPlayerTracks(player);

            if (tracks == null || tracks.isEmpty()) {
                // Video is just starting; tracks have not loaded yet.
                // Attach a listener to apply preferred quality as soon as tracks load.
                attachTrackReadyListener(player, targetHeight);
                return targetHeight;
            }

            List<Integer> availableHeights = new ArrayList<>();
            for (Object track : tracks) {
                int h = extractTrackHeight(track);
                if (h > 0 && !availableHeights.contains(h)) {
                    availableHeights.add(h);
                }
            }

            if (availableHeights.isEmpty()) {
                attachTrackReadyListener(player, targetHeight);
                return targetHeight;
            }

            // 1. Exact match available
            if (availableHeights.contains(targetHeight)) {
                Log.d(TAG, "Exact preferred quality match: " + targetHeight);
                return targetHeight;
            }

            // 2. Best available <= targetHeight
            int best = -1;
            for (int h : availableHeights) {
                if (h <= targetHeight && h > best) {
                    best = h;
                }
            }

            // 3. If target is lower than all available, pick lowest available
            if (best == -1) {
                best = Collections.min(availableHeights);
            }

            if (best > 0) {
                Log.d(TAG, "Applying preferred quality: " + best + " (target was: " + targetHeight + ")");
                return best;
            }
        } catch (Throwable t) {
            Log.e(TAG, "Error in getPreferredQuality", t);
        }
        return originalQuality;
    }

    /**
     * Intercepts OneVideoPlayerQualityExt.a(OneVideoPlayer) -> Integer.
     * Overrides the quality returned to player UI so it displays 1080p instead of "Авто"
     * when the player is initialized with the user's preferred resolution.
     */
    public static Integer getForcedQualityDisplay(Object player) {
        try {
            String pref = getPreferredQualitySetting();
            if (DEFAULT_QUALITY.equals(pref) || pref == null || pref.isEmpty()) {
                return null;
            }

            int targetHeight;
            try {
                targetHeight = Integer.parseInt(pref);
            } catch (NumberFormatException e) {
                return null;
            }

            if (player != null) {
                // If the player already has a selected video track, let the original logic read
                // its height. The video track type is one.video.player.tracks.c in both VK 10.0
                // and 10.4; only the getter name changed (H() -> E()).
                for (String getterName : new String[]{"E", "H"}) {
                    try {
                        Method getter = player.getClass().getMethod(getterName);
                        if (getter.getParameterTypes().length == 0
                                && "one.video.player.tracks.c".equals(getter.getReturnType().getName())
                                && getter.invoke(player) != null) {
                            return null;
                        }
                    } catch (Throwable ignored) {}
                }
            }

            // In Auto mode or initial startup: report user's target quality
            return Integer.valueOf(targetHeight);
        } catch (Throwable t) {
            return null;
        }
    }

    private static List<?> getPlayerTracks(Object player) {
        if (player == null) return null;
        // f0() in VK 10.4, i0() in VK 10.0; older builds exposed e0().
        for (String name : new String[]{"f0", "i0", "e0"}) {
            try {
                Method m = player.getClass().getMethod(name);
                if (m.getParameterTypes().length != 0) continue;
                Object res = m.invoke(player);
                if (res instanceof List) {
                    return (List<?>) res;
                }
            } catch (Throwable ignored) {}
        }
        return null;
    }

    public static void attachTrackReadyListener(final Object player, final int targetHeight) {
        if (player == null) return;
        try {
            final ClassLoader cl = player.getClass().getClassLoader();
            final Class<?> listenerClass = Class.forName("one.video.player.OneVideoPlayer$c", false, cl);
            final Object[] proxyRef = new Object[1];
            final Method[] removeRef = new Method[1];

            InvocationHandler handler = new InvocationHandler() {
                private boolean applied = false;

                @Override
                public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                    if (!applied) {
                        try {
                            List<?> tracks = getPlayerTracks(player);
                            if (tracks != null && !tracks.isEmpty()) {
                                applied = true;
                                // Unregister proxy listener
                                if (removeRef[0] != null) {
                                    try {
                                        removeRef[0].invoke(player, proxyRef[0]);
                                    } catch (Throwable ignored) {}
                                }
                                applyPreferredTrack(player, targetHeight);
                            }
                        } catch (Throwable t) {
                            Log.e(TAG, "Error applying preferred quality in listener", t);
                        }
                    }

                    Class<?> ret = method.getReturnType();
                    if (ret == void.class) return null;
                    if (ret == boolean.class) return false;
                    if (ret == int.class) return 0;
                    if (ret == long.class) return 0L;
                    if (ret == float.class) return 0.0f;
                    if (ret == double.class) return 0.0;
                    return null;
                }
            };

            Object proxy = Proxy.newProxyInstance(cl, new Class<?>[] { listenerClass }, handler);
            proxyRef[0] = proxy;

            // Listener add/remove methods take exactly one OneVideoPlayer$c argument and return void.
            // VK 10.4: Y = addListener, X = removeListener. VK 10.0: a0 = add, b0 = remove.
            // Probe each candidate and check the player's listener collection to find the add method.
            List<Method> candidates = new ArrayList<>();
            for (Method m : player.getClass().getMethods()) {
                if (m.getReturnType() == void.class
                        && m.getParameterTypes().length == 1
                        && m.getParameterTypes()[0] == listenerClass) {
                    candidates.add(m);
                }
            }
            Method addMethod = null;
            for (Method m : candidates) {
                try {
                    m.invoke(player, proxy);
                } catch (Throwable t) {
                    continue;
                }
                if (isProxyRegistered(player, proxy)) {
                    addMethod = m;
                    break;
                }
            }
            if (addMethod == null) {
                Log.e(TAG, "Failed to attach track ready listener: no listener add method worked");
                return;
            }
            for (Method m : candidates) {
                if (m != addMethod) {
                    removeRef[0] = m;
                    break;
                }
            }
            // Tracks may have loaded between the caller's check and listener registration.
            List<?> currentTracks = getPlayerTracks(player);
            if (currentTracks != null && !currentTracks.isEmpty()) {
                try {
                    if (removeRef[0] != null) {
                        removeRef[0].invoke(player, proxy);
                    }
                } catch (Throwable ignored) {}
                applyPreferredTrack(player, targetHeight);
                return;
            }
            Log.d(TAG, "Registered track-ready listener for preferred quality " + targetHeight
                    + " via " + addMethod.getName());
        } catch (Throwable t) {
            Log.e(TAG, "Failed to attach track ready listener", t);
        }
    }

    private static boolean isProxyRegistered(Object player, Object proxy) {
        Class<?> clazz = player.getClass();
        while (clazz != null && clazz != Object.class) {
            for (Field f : clazz.getDeclaredFields()) {
                try {
                    f.setAccessible(true);
                    Object val = f.get(player);
                    if (containsProxy(val, proxy)) {
                        return true;
                    }
                    if (val == null || val instanceof String) continue;
                    String valClassName = val.getClass().getName();
                    if (valClassName.startsWith("android.") || valClassName.startsWith("java.")
                            || valClassName.startsWith("kotlin.")) {
                        continue;
                    }
                    // The listener list lives in a helper object reachable from a player field
                    // (BaseVideoPlayer.k.b in VK 10.4).
                    Class<?> valClass = val.getClass();
                    int depth = 0;
                    while (valClass != null && valClass != Object.class && depth < 2) {
                        for (Field inner : valClass.getDeclaredFields()) {
                            try {
                                inner.setAccessible(true);
                                if (containsProxy(inner.get(val), proxy)) {
                                    return true;
                                }
                            } catch (Throwable ignored) {}
                        }
                        valClass = valClass.getSuperclass();
                        depth++;
                    }
                } catch (Throwable ignored) {}
            }
            clazz = clazz.getSuperclass();
        }
        return false;
    }

    private static boolean containsProxy(Object value, Object proxy) {
        return value instanceof Collection && ((Collection<?>) value).contains(proxy);
    }

    /**
     * Applies the preferred video track height directly to the player. Used by the track-ready
     * listener when quality selection ran before VK populated the track list.
     */
    public static boolean applyPreferredTrack(Object player, int targetHeight) {
        if (player == null) return false;
        try {
            List<?> tracks = getPlayerTracks(player);
            if (tracks == null || tracks.isEmpty()) return false;
            List<Integer> heights = new ArrayList<>();
            for (Object track : tracks) {
                int h = extractTrackHeight(track);
                if (h > 0 && !heights.contains(h)) {
                    heights.add(h);
                }
            }
            if (heights.isEmpty()) return false;
            int chosenHeight;
            if (heights.contains(targetHeight)) {
                chosenHeight = targetHeight;
            } else {
                int best = -1;
                for (int h : heights) {
                    if (h <= targetHeight && h > best) best = h;
                }
                if (best == -1) best = Collections.min(heights);
                chosenHeight = best;
            }
            Object chosenTrack = null;
            for (Object track : tracks) {
                if (extractTrackHeight(track) == chosenHeight) {
                    chosenTrack = track;
                    break;
                }
            }
            if (chosenTrack == null) return false;
            ClassLoader cl = player.getClass().getClassLoader();
            Class<?> videoTrackClass = Class.forName("one.video.player.tracks.c", false, cl);
            Method setter = player.getClass().getMethod("N", videoTrackClass);
            setter.invoke(player, chosenTrack);
            Log.d(TAG, "Applied preferred quality on track ready: " + chosenHeight);
            return true;
        } catch (Throwable t) {
            Log.e(TAG, "Failed to apply preferred track", t);
            return false;
        }
    }

    public static int extractTrackHeight(Object track) {
        if (track == null) return -1;
        try {
            Field cField = null;
            Class<?> clazz = track.getClass();
            while (clazz != null && clazz != Object.class) {
                try {
                    cField = clazz.getDeclaredField("c");
                    break;
                } catch (NoSuchFieldException ignored) {
                    clazz = clazz.getSuperclass();
                }
            }

            if (cField != null) {
                cField.setAccessible(true);
                Object format = cField.get(track);
                if (format != null) {
                    // Try method b() -> FrameSize -> getHeight()
                    try {
                        Method bMethod = format.getClass().getMethod("b");
                        Object frameSize = bMethod.invoke(format);
                        if (frameSize != null) {
                            Method getHeight = frameSize.getClass().getMethod("getHeight");
                            return (Integer) getHeight.invoke(frameSize);
                        }
                    } catch (Throwable ignored) {}

                    // Try method c() -> android.util.Size -> getHeight()
                    try {
                        Method cMethod = format.getClass().getMethod("c");
                        Object size = cMethod.invoke(format);
                        if (size instanceof android.util.Size) {
                            return ((android.util.Size) size).getHeight();
                        }
                    } catch (Throwable ignored) {}

                    // Try regex from format.toString()
                    try {
                        String s = format.toString();
                        Matcher m = HEIGHT_PATTERN.matcher(s);
                        if (m.find()) {
                            return Integer.parseInt(m.group(1));
                        }
                    } catch (Throwable ignored) {}
                }
            }

            // Fallback: check track.toString()
            String ts = track.toString();
            Matcher m = HEIGHT_PATTERN.matcher(ts);
            if (m.find()) {
                return Integer.parseInt(m.group(1));
            }
        } catch (Throwable t) {
            Log.e(TAG, "Failed to extract track height from " + track, t);
        }
        return -1;
    }
}
