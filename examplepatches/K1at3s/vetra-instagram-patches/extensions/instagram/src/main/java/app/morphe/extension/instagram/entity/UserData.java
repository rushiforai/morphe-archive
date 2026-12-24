/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */


package app.morphe.extension.instagram.entity;

import com.instagram.common.session.UserSession;
import com.instagram.common.typedurl.ImageUrl;

public class UserData extends Entity {
    public UserData(Object obj) {
        super(obj);
    }

    public Boolean isVerified() throws Exception {
        return (Boolean) modelValue("is_verified");
    }

    public String getUsername() throws Exception {
        return (String) modelValue("username");
    }

    public String getFullName() throws Exception {
        String name = (String) modelValue("full_name");
        if(name!=null && !name.isEmpty() && name.length()>0){
            return name;
        }
        // Some users don't have fullname, but only username.
        return this.getUsername();
    }

    public String getBio() throws Exception {
        return (String) modelValue("biography");
    }

    public String getProfilePictureUrl() throws Exception {
        Object profilePicObject = modelValue("hd_profile_pic_url_info");
        String extracted = extractImageUrl(profilePicObject);
        return extracted != null ? extracted : "";
    }

    public String refreshProfilePictureUrl(UserSession session) throws Exception {
        String userId = getUserId();
        if (session == null || userId == null || userId.isEmpty()) return null;
        Object result = fetchProfileUser(session, userId);
        if (result == null) return null;
        UserData refreshed = new UserData(result);
        return userId.equals(refreshed.getUserId()) ? refreshed.getBestProfilePictureUrl() : null;
    }

    /** Fetches a User object by numeric ID using Instagram's synchronous profile request. */
    public static UserData fetchUserById(UserSession session, String userId) {
        if (session == null || userId == null || userId.isEmpty()) return null;
        try {
            Object result = new UserData(null).fetchProfileUser(session, userId);
            return result != null ? new UserData(result) : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Returns HD profile pic URL if present, otherwise falls back to profile_pic_url. */
    public String getBestProfilePictureUrl() {
        try {
            String hd = getProfilePictureUrl();
            if (hd != null && hd.startsWith("http")) return hd;
        } catch (Throwable ignored) {
        }
        try {
            ImageUrl low = getLowResProfilePicture();
            String extracted = extractImageUrl(low);
            if (extracted != null && extracted.startsWith("http")) {
                return extracted;
            }
        } catch (Throwable ignored) {
        }
        String directScan = scanAvatarHolder(this.obj, 0, new java.util.IdentityHashMap<>());
        return directScan != null && directScan.startsWith("http") ? directScan : "";
    }

    private static String scanAvatarHolder(Object node, int depth, java.util.IdentityHashMap<Object, Boolean> seen) {
        if (node == null || depth > 2 || seen.containsKey(node)) return null;
        seen.put(node, Boolean.TRUE);
        if (node instanceof ImageUrl || node instanceof com.instagram.model.mediasize.ExtendedImageUrl) {
            return extractImageUrl(node);
        }
        for (Class<?> c = node.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (java.lang.reflect.Field f : c.getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(f.getModifiers()) || f.getType().isPrimitive()) continue;
                try {
                    f.setAccessible(true);
                    Object v = f.get(node);
                    if (v == null) continue;
                    String clsName = v.getClass().getName();
                    if (v instanceof ImageUrl
                            || v instanceof com.instagram.model.mediasize.ExtendedImageUrl
                            || clsName.contains("ProfilePicUrlInfo")) {
                        String url = extractImageUrl(v);
                        if (url != null && url.startsWith("http")) return url;
                    } else if (depth < 1 && clsName.startsWith("X.")) {
                        String url = scanAvatarHolder(v, depth + 1, seen);
                        if (url != null && url.startsWith("http")) return url;
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        return null;
    }

    /** Extracts an HTTP(S) URL string from a ProfilePicUrlInfo, ImageUrl, or String-field holder. */
    public static String extractImageUrl(Object picObj) {
        if (picObj == null) return null;
        if (picObj instanceof String) {
            String s = (String) picObj;
            return s.startsWith("http") ? s : null;
        }
        if (picObj instanceof com.instagram.model.mediasize.ExtendedImageUrl) {
            try {
                String u = ((com.instagram.model.mediasize.ExtendedImageUrl) picObj).getUrl();
                if (u != null && u.startsWith("http")) return u;
            } catch (Throwable ignored) {
            }
        }
        try {
            Object u = picObj.getClass().getMethod("getUrl").invoke(picObj);
            if (u instanceof String && ((String) u).startsWith("http")) return (String) u;
        } catch (Throwable ignored) {
        }
        try {
            Object u = new Entity(picObj).getMethod("getUrl");
            if (u instanceof String && ((String) u).startsWith("http")) return (String) u;
        } catch (Throwable ignored) {
        }
        for (Class<?> c = picObj.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (java.lang.reflect.Field f : c.getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(f.getModifiers()) || f.getType() != String.class) continue;
                try {
                    f.setAccessible(true);
                    Object v = f.get(picObj);
                    if (v instanceof String && ((String) v).startsWith("http")) {
                        return (String) v;
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        return null;
    }

    private Object fetchProfileUser(UserSession session, String userId) {
        // Replaced with Instagram's synchronous profile request. Called on the image worker.
        return null;
    }

    public ImageUrl getLowResProfilePicture() throws Exception {
        String url = (String) modelValue("profile_pic_url");
        if (url == null || url.isEmpty()) return null;
        return (ImageUrl) construct("com.instagram.common.typedurl.SimpleImageUrl",
                new Class<?>[]{String.class}, url).getObject();
    }

    /** The public permalink of this profile: what "share" and "copy link" both hand out. */
    public String getProfileLink() throws Exception {
        return "https://www.instagram.com/" + getUsername() + "/";
    }

    public String getUserId() throws Exception {
        return (String) modelValue("id");
    }

    public UserFriendshipStatus getUserFriendshipStatus() throws Exception {
        return new UserFriendshipStatus(modelValue("friendship_status"));
    }

}
