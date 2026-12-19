package app.larptok.extension.badge;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.TextView;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.ConcurrentHashMap;

import app.larptok.extension.LarptokApp;
import app.larptok.extension.LarptokLog;
import app.larptok.extension.LarptokSettings;
import app.larptok.extension.OwnUser;
import app.larptok.extension.Reflect;

/**
 * Shows TikTok's own verified badge next to the nickname on a larp-verified profile (your own, or
 * one added from its share sheet), on this phone
 * only. Called where the profile header and its title bar decide which badge to draw: the native
 * badge resource (or null) passes through {@link #badgeResource}. Nothing in TikTok's account or
 * user model is touched, so nothing TikTok logs or sends sees the badge.
 *
 * The header first reports the profile it draws ({@link #viewing}), then asks for the badge, on
 * the main thread, one call right after the other.
 */
@SuppressWarnings("unused")
public final class FakeVerifiedBadge {
    /** raw/icon_color_verified_badge on TikTok 47.4.3, used if the name lookup fails. */
    private static final int BLUE_BADGE_FALLBACK = 0x7f010625;
    private static final String PROFILE_COMMON_INFO = "com.ss.android.ugc.profile.platform.base.data.ProfileCommonInfo";

    /** Per header class: its no-argument getter returning ProfileCommonInfo (or MISSING). */
    private static final ConcurrentHashMap<Class<?>, Object> INFO_GETTERS = new ConcurrentHashMap<Class<?>, Object>();
    private static final Object MISSING = new Object();

    private static String viewedUid;
    private static int blueBadge;

    private FakeVerifiedBadge() {
    }

    public static boolean enabled() {
        return LarptokSettings.get(LarptokSettings.FAKE_VERIFIED, true);
    }

    /** The profile header about to draw: remember whose profile it shows. */
    public static void viewing(Object header) {
        viewedUid = null;
        try {
            if (header == null) return;
            Method getter = infoGetter(header.getClass());
            if (getter == null) return;
            Object info = getter.invoke(header);
            if (info == null) return;
            Object profile = info.getClass().getMethod("getUserProfileInfo").invoke(info);
            if (profile == null) return;
            Object uid = profile.getClass().getMethod("getUid").invoke(profile);
            viewedUid = uid instanceof String ? (String) uid : null;
        } catch (Throwable t) {
            LarptokLog.e("Could not read the shown profile", t);
        }
    }

    /**
     * TikTok's badge for the profile being drawn: kept when there is one (no second badge on a
     * really verified account), the blue badge on your own profile, otherwise none.
     */
    public static Integer badgeResource(Integer nativeBadge) {
        String viewed = viewedUid;
        viewedUid = null;
        if (nativeBadge != null) return nativeBadge;
        try {
            return VerifiedAccounts.isLarpVerified(viewed) ? blueBadge() : null;
        } catch (Throwable t) {
            LarptokLog.e("Could not choose the profile badge", t);
            return null;
        }
    }

    private static final String USERNAME_DATA = "com.ss.android.ugc.profile.business.ur.platform.UserNameData";
    /** The @username protocol being drawn, between {@link #beginUsername} and {@link #endUsername}. */
    private static Object usernameHeader;
    /** @username protocols seen drawing, for {@link #refresh}. Weak: they go with their screen. */
    private static final java.util.Map<Object, Boolean> SEEN = new java.util.WeakHashMap<Object, Boolean>();

    /** AccountUserNameProtocol starts drawing a profile's @username line. */
    public static void beginUsername(Object header) {
        usernameHeader = header;
    }

    /**
     * It has drawn it. Another account that is larp-verified, and not really verified, gets the
     * badge at the end of its @username line, where TikTok puts a real one (that badge is a
     * profile component only the server adds). Recycled views lose a badge they no longer need.
     */
    public static void endUsername() {
        Object header = usernameHeader;
        usernameHeader = null;
        if (header == null) return;
        synchronized (SEEN) {
            SEEN.put(header, Boolean.TRUE);
        }
        applyUsername(header);
    }

    /** Larp Verified was switched for [uid]: badge or unbadge its profile pages on screen right away. */
    public static void refresh(String uid) {
        if (uid == null) return;
        java.util.List<Object> headers;
        synchronized (SEEN) {
            headers = new java.util.ArrayList<Object>(SEEN.keySet());
        }
        for (Object header : headers) {
            if (uid.equals(uidOf(header))) applyUsername(header);
        }
    }

    /** Puts the badge on, or takes it off, the @username line [header] draws. */
    private static void applyUsername(Object header) {
        try {
            TextView line = usernameView(header);
            if (line == null) return;
            String uid = uidOf(header);
            Object data = usernameData(header);
            boolean really = data != null && (!isEmpty(Reflect.get(data, "customVerify"))
                    || !isEmpty(Reflect.get(data, "enterpriseVerifyReason")));
            boolean show = uid != null && !uid.equals(OwnUser.id()) && !really
                    && VerifiedAccounts.isLarpVerified(uid);
            Drawable[] current = line.getCompoundDrawablesRelative();
            boolean shown = current[2] instanceof VerifiedBadgeDrawable;
            if (show == shown) return;
            if (show) {
                float density = line.getResources().getDisplayMetrics().density;
                int size = Math.round(Math.min(line.getTextSize() * 0.95f, 15 * density));
                line.setCompoundDrawablePadding(Math.round(4 * density));
                line.setCompoundDrawablesRelative(current[0], current[1], new VerifiedBadgeDrawable(size), current[3]);
            } else {
                line.setCompoundDrawablesRelative(current[0], current[1], null, current[3]);
            }
        } catch (Throwable t) {
            LarptokLog.e("Could not badge the @username", t);
        }
    }

    /** The protocol's @username TextView, held in one of its View-typed fields. */
    private static TextView usernameView(Object header) throws Exception {
        for (Class<?> at = header.getClass(); at != null && at != Object.class; at = at.getSuperclass()) {
            for (Field field : at.getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(field.getModifiers())) continue;
                if (!View.class.isAssignableFrom(field.getType())) continue;
                field.setAccessible(true);
                Object value = field.get(header);
                if (value instanceof TextView) return (TextView) value;
            }
        }
        return null;
    }

    private static boolean isEmpty(Object value) {
        return value == null || (value instanceof String && ((String) value).isEmpty());
    }

    /** The protocol's UserNameData, held in one of its (generic, so BizBaseData-typed) fields. */
    private static Object usernameData(Object header) throws Exception {
        for (Class<?> at = header.getClass(); at != null && at != Object.class; at = at.getSuperclass()) {
            for (Field field : at.getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(field.getModifiers())) continue;
                if (field.getType().isPrimitive()) continue;
                field.setAccessible(true);
                Object value = field.get(header);
                if (value != null && USERNAME_DATA.equals(value.getClass().getName())) return value;
            }
        }
        return null;
    }

    private static String uidOf(Object header) {
        try {
            if (header == null) return null;
            Method getter = infoGetter(header.getClass());
            if (getter == null) return null;
            Object info = getter.invoke(header);
            if (info == null) return null;
            Object profile = info.getClass().getMethod("getUserProfileInfo").invoke(info);
            if (profile == null) return null;
            Object uid = profile.getClass().getMethod("getUid").invoke(profile);
            return uid instanceof String ? (String) uid : null;
        } catch (Throwable t) {
            return null;
        }
    }

    private static Method infoGetter(Class<?> type) {
        Object cached = INFO_GETTERS.get(type);
        if (cached == null) {
            cached = MISSING;
            for (Class<?> at = type; at != null && at != Object.class && cached == MISSING; at = at.getSuperclass()) {
                for (Method method : at.getDeclaredMethods()) {
                    if (method.getParameterTypes().length == 0
                            && PROFILE_COMMON_INFO.equals(method.getReturnType().getName())) {
                        method.setAccessible(true);
                        cached = method;
                        break;
                    }
                }
            }
            INFO_GETTERS.put(type, cached);
            if (cached == MISSING) LarptokLog.w("No profile info getter on " + type.getName());
        }
        return cached == MISSING ? null : (Method) cached;
    }

    private static Integer blueBadge() {
        if (blueBadge == 0) {
            Context context = LarptokApp.context();
            int id = context == null ? 0 : context.getResources()
                    .getIdentifier("icon_color_verified_badge", "raw", context.getPackageName());
            blueBadge = id != 0 ? id : BLUE_BADGE_FALLBACK;
        }
        return blueBadge;
    }
}
