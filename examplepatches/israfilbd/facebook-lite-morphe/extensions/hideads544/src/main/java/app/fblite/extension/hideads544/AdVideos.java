package app.fblite.extension.hideads544;

import android.view.View;
import android.view.ViewGroup;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.regex.Pattern;

/**
 * Reel video ads, found by what the video says about itself: the props of an FbVideoView (field A0F) hold a
 * tracking JSON, and for an ad it has "adid":"...". That mark is in no language and no layout.
 */
final class AdVideos {
    private static final Pattern ADID = Pattern.compile("\"adid\"\\s*:\\s*\"?\\d+");
    /** Reel trees whose item showed an ad video. */
    private static final Map<Object, Boolean> AD_TREES = new WeakHashMap<>();
    private static final Map<Class<?>, Field[]> FIELDS = new HashMap<>();

    private static Class<?> videoClass;
    private static Field props;
    private static boolean failed;

    private AdVideos() {
    }

    static synchronized boolean isAd(Object tree) {
        return AD_TREES.containsKey(tree);
    }

    /** Looks at the videos in an item view that shows this reel tree. */
    static void check(View item, Object tree) {
        if (failed) return;
        try {
            if (videoClass == null) {
                videoClass = Class.forName("com.facebook.lite.widget.video.FbVideoView", false, item.getContext().getClassLoader());
                props = videoClass.getDeclaredField("A0F");
                props.setAccessible(true);
            }
            List<View> videos = new ArrayList<>();
            collect(item, 0, videos);
            if (videos.isEmpty()) return;
            boolean ad = false;
            boolean known = false;
            for (View video : videos) {
                Object value = props.get(video);
                if (value == null) continue;
                known = true;
                if (namesAd(value, 0)) ad = true;
            }
            if (!known) return;
            synchronized (AdVideos.class) {
                // The server rebinds items, so a tree can get an organic video later.
                if (ad) {
                    if (AD_TREES.put(tree, Boolean.TRUE) == null) AdLog.log("reels544", "AD VIDEO found");
                } else {
                    AD_TREES.remove(tree);
                }
            }
        } catch (Throwable t) {
            failed = true;
            AdLog.log("reels544", "Looking for ad videos failed, turning it off", t);
        }
    }

    private static void collect(View view, int depth, List<View> out) {
        if (videoClass.isInstance(view)) {
            out.add(view);
            return;
        }
        if (depth > 8 || !(view instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) collect(group.getChildAt(i), depth + 1, out);
    }

    /** True when a string of these props, or of an app object they hold (two deep), is tracking JSON with an adid. */
    private static boolean namesAd(Object target, int depth) {
        if (target == null || depth > 2) return false;
        for (Field f : fields(target.getClass())) {
            try {
                Object v = f.get(target);
                if (v instanceof CharSequence) {
                    String s = v.toString();
                    if (s.length() > 20 && s.charAt(0) == '{' && ADID.matcher(s).find()) return true;
                } else if (v != null && !(v instanceof View) && isAppObject(v) && namesAd(v, depth + 1)) {
                    return true;
                }
            } catch (Throwable ignored) {
                // Changed while reading.
            }
        }
        return false;
    }

    private static boolean isAppObject(Object v) {
        String n = v.getClass().getName();
        return n.startsWith("X.") || n.startsWith("com.facebook.");
    }

    private static synchronized Field[] fields(Class<?> c) {
        Field[] cached = FIELDS.get(c);
        if (cached != null) return cached;
        List<Field> all = new ArrayList<>();
        for (Class<?> k = c; k != null && k != Object.class; k = k.getSuperclass()) {
            for (Field f : k.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) || f.getType().isPrimitive()) continue;
                try {
                    f.setAccessible(true);
                    all.add(f);
                } catch (Throwable ignored) {
                }
            }
        }
        cached = all.toArray(new Field[0]);
        FIELDS.put(c, cached);
        return cached;
    }
}
