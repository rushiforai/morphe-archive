/*
 * Reads what Watch history needs (id, author, cover image, video flag, profile picture) from Instagram's
 * Media and User objects.
 *
 * The obfuscated member names of Media change on every build, so nothing here is pinned to them: the
 * objects are searched by the type names Instagram does not obfuscate (Media, User, ImageInfo,
 * ExtendedImageUrl, ImageUrl) and by the unobfuscated getters getId() and getUrl(). Anything that is
 * not found makes the caller skip that field; nothing here throws.
 */
package app.morphe.extension.wagg13.stories;

import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;

final class MediaReflect {
    private static final String TAG = "Wagg13WatchHistory";

    static final String MEDIA = "com.instagram.feed.media.Media";
    static final String USER = "com.instagram.user.model.User";
    static final String USER_SESSION = "com.instagram.common.session.UserSession";
    private static final String IMAGE_INFO = "com.instagram.model.mediasize.ImageInfo";
    private static final String EXT_IMAGE_URL = "com.instagram.model.mediasize.ExtendedImageUrl";
    private static final String IMAGE_URL = "com.instagram.common.typedurl.ImageUrl";

    /** Upper bound of objects visited by one search, so a bad guess never walks the whole app. */
    private static final int MAX_NODES = 400;

    private MediaReflect() {
    }

    // ---- small reflection helpers ------------------------------------------------------

    private static boolean skipClass(Class<?> c) {
        if (c == null || c == Object.class) return true;
        String n = c.getName();
        return n.startsWith("java.") || n.startsWith("android.") || n.startsWith("kotlin.")
                || n.startsWith("androidx.");
    }

    /** Calls a no-arg method by name, walking up the hierarchy. */
    static Object call0(Object target, String name) {
        if (target == null) return null;
        for (Class<?> c = target.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Method m = c.getDeclaredMethod(name);
                m.setAccessible(true);
                return m.invoke(target);
            } catch (NoSuchMethodException ignored) {
            } catch (Throwable t) {
                return null;
            }
        }
        // interface default / public methods that are not declared on the class chain
        try {
            Method m = target.getClass().getMethod(name);
            m.setAccessible(true);
            return m.invoke(target);
        } catch (Throwable t) {
            return null;
        }
    }

    private static String str(Object o) {
        return o instanceof String ? (String) o : "";
    }

    static String url(Object imageUrl) {
        return str(call0(imageUrl, "getUrl"));
    }

    /** First non-null value of a no-arg method or a field whose type is exactly {@code typeName}. */
    private static Object direct(Object obj, String typeName) {
        for (Class<?> c = obj.getClass(); !skipClass(c); c = c.getSuperclass()) {
            try {
                for (Field f : c.getDeclaredFields()) {
                    if (Modifier.isStatic(f.getModifiers()) || !f.getType().getName().equals(typeName)) continue;
                    f.setAccessible(true);
                    Object v = f.get(obj);
                    if (v != null) return v;
                }
            } catch (Throwable ignored) {
            }
            try {
                for (Method m : c.getDeclaredMethods()) {
                    if (m.getParameterTypes().length != 0 || Modifier.isStatic(m.getModifiers())
                            || !m.getReturnType().getName().equals(typeName)) continue;
                    m.setAccessible(true);
                    Object v = m.invoke(obj);
                    if (v != null) return v;
                }
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    /**
     * Breadth-first search for an object of exactly {@code typeName}, looking through Instagram's own
     * wrapper objects (fields and getters whose type lives under com.instagram.).
     */
    static Object find(Object root, String typeName, int maxDepth) {
        if (root == null) return null;
        if (root.getClass().getName().equals(typeName)) return root;
        IdentityHashMap<Object, Boolean> seen = new IdentityHashMap<>();
        List<Object> level = new ArrayList<>();
        level.add(root);
        seen.put(root, Boolean.TRUE);
        int nodes = 0;
        for (int depth = 0; depth <= maxDepth && !level.isEmpty(); depth++) {
            List<Object> next = new ArrayList<>();
            for (Object o : level) {
                Object hit = direct(o, typeName);
                if (hit != null) return hit;
                if (depth == maxDepth) continue;
                for (Object child : children(o)) {
                    if (child == null || seen.put(child, Boolean.TRUE) != null) continue;
                    if (++nodes > MAX_NODES) return null;
                    next.add(child);
                }
            }
            level = next;
        }
        return null;
    }

    /** Values of the fields of {@code o} whose type belongs to Instagram's own packages. */
    private static List<Object> children(Object o) {
        List<Object> out = new ArrayList<>();
        for (Class<?> c = o.getClass(); !skipClass(c); c = c.getSuperclass()) {
            try {
                for (Field f : c.getDeclaredFields()) {
                    if (Modifier.isStatic(f.getModifiers()) || f.getType().isPrimitive()) continue;
                    String tn = f.getType().getName();
                    if (!tn.startsWith("com.instagram.") && !tn.startsWith("X.")) continue;
                    f.setAccessible(true);
                    Object v = f.get(o);
                    if (v != null) out.add(v);
                }
            } catch (Throwable ignored) {
            }
        }
        return out;
    }

    // ---- what Watch history stores --------------------------------------------------------

    /** The numeric media id (the part of "id_owner" before the underscore), or "". */
    static String mediaId(Object media) {
        String id = str(call0(media, "getId"));
        if (id.isEmpty()) return "";
        int i = id.indexOf('_');
        return i > 0 ? id.substring(0, i) : id;
    }

    /** Instagram's shortcode for a numeric media id (base 64, same alphabet as the web URLs). */
    static String shortcode(String mediaId) {
        try {
            long id = Long.parseLong(mediaId);
            String alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_";
            if (id <= 0) return "";
            StringBuilder sb = new StringBuilder();
            while (id > 0) {
                sb.append(alphabet.charAt((int) (id % 64)));
                id /= 64;
            }
            return sb.reverse().toString();
        } catch (Throwable t) {
            return "";
        }
    }

    static Object userOf(Object media) {
        return find(media, USER, 2);
    }

    static String userId(Object user) {
        return str(call0(user, "getId"));
    }

    static String username(Object user) {
        return StoryLikeHistoryRecorder.readUsername(user);
    }

    static String fullName(Object user) {
        String name = StoryLikeHistoryRecorder.callString(user, "A7a");
        return name.isEmpty() ? username(user) : name;
    }

    /** Cover image of a post or reel: first candidate of the media's ImageInfo. */
    static String coverUrl(Object media) {
        try {
            Object info = find(media, IMAGE_INFO, 3);
            if (info != null) {
                for (Class<?> c = info.getClass(); !skipClass(c); c = c.getSuperclass()) {
                    for (Method m : c.getDeclaredMethods()) {
                        if (m.getParameterTypes().length != 0 || !List.class.isAssignableFrom(m.getReturnType())) {
                            continue;
                        }
                        try {
                            m.setAccessible(true);
                            Object list = m.invoke(info);
                            if (!(list instanceof List) || ((List<?>) list).isEmpty()) continue;
                            String u = url(((List<?>) list).get(0));
                            if (!u.isEmpty()) return u;
                        } catch (Throwable ignored) {
                        }
                    }
                }
            }
            Object single = find(media, EXT_IMAGE_URL, 3);
            if (single == null) single = find(media, IMAGE_URL, 3);
            return url(single);
        } catch (Throwable t) {
            Log.w(TAG, "coverUrl failed: " + t);
            return "";
        }
    }

    /** Profile picture of a User: the delegate's picture getter, else any ImageUrl the delegate exposes. */
    static String profilePicture(Object user) {
        try {
            Object inner = StoryLikeHistoryRecorder.readFieldAnywhere(user, "A01");
            Object holder = inner != null ? inner : user;
            String u = url(call0(holder, "Bvt"));
            if (!u.isEmpty()) return u;
            Object img = direct(holder, IMAGE_URL);
            if (img == null && holder != user) img = direct(user, IMAGE_URL);
            return url(img);
        } catch (Throwable t) {
            return "";
        }
    }

    /**
     * True when the media carries a non-empty list of video variants. The variants are objects whose
     * class name mentions "Video"; image variants are ExtendedImageUrl, so a photo never matches.
     */
    static boolean hasVideo(Object media) {
        try {
            IdentityHashMap<Object, Boolean> seen = new IdentityHashMap<>();
            List<Object> level = new ArrayList<>();
            level.add(media);
            int nodes = 0;
            for (int depth = 0; depth <= 3 && !level.isEmpty(); depth++) {
                List<Object> next = new ArrayList<>();
                for (Object o : level) {
                    for (Class<?> c = o.getClass(); !skipClass(c); c = c.getSuperclass()) {
                        for (Field f : c.getDeclaredFields()) {
                            if (Modifier.isStatic(f.getModifiers()) || !List.class.isAssignableFrom(f.getType())) {
                                continue;
                            }
                            try {
                                f.setAccessible(true);
                                Object v = f.get(o);
                                if (v instanceof List && !((List<?>) v).isEmpty()) {
                                    Object first = ((List<?>) v).get(0);
                                    if (first != null && first.getClass().getSimpleName().toLowerCase().contains("video")) {
                                        return true;
                                    }
                                }
                            } catch (Throwable ignored) {
                            }
                        }
                    }
                    for (Object child : children(o)) {
                        if (seen.put(child, Boolean.TRUE) != null) continue;
                        if (++nodes > MAX_NODES) return false;
                        next.add(child);
                    }
                }
                level = next;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }
}
