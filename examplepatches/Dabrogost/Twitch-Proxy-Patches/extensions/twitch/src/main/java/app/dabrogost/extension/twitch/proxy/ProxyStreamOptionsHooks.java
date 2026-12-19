package app.dabrogost.extension.twitch.proxy;

import java.lang.reflect.Method;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/**
 * Runtime hook for AWS IVS {@code CorePlayerImpl.getUnavailableQualities()} when the split-tunnel
 * proxy is active.
 *
 * <p>Stripping OAuth from playback-token requests causes Twitch's HLS manifest to mark
 * login-gated resolutions (such as 1440p60) as unavailable with {@code AUTHZ_NOT_LOGGED_IN}.
 * Both Twitch's React Native options sheet and native quality selector render a false
 * "You're logged out! Sign up or log in to view higher resolutions." prompt and a dead grayed-out
 * quality row whenever {@code AUTHZ_NOT_LOGGED_IN} is present. Filtering those entries while the
 * proxy is active restores a clean Stream Options screen while preserving real restrictions such as
 * {@code AUTHZ_NOT_SUBSCRIBED} or {@code AUTHZ_GEO}.
 */
public final class ProxyStreamOptionsHooks {
    static final String AUTHZ_NOT_LOGGED_IN = "AUTHZ_NOT_LOGGED_IN";

    private static volatile Class<?> cachedQualityClass;
    private static volatile Method cachedGetAuthReasonsMethod;

    private ProxyStreamOptionsHooks() {
    }

    /**
     * Called from patched {@code com.amazonaws.ivs.player.CorePlayerImpl.getUnavailableQualities()}.
     */
    public static Set<?> filterUnavailableQualities(Set<?> qualities) {
        return filterUnavailableQualities(qualities, ProxyConfig.isActive());
    }

    static Set<?> filterUnavailableQualities(Set<?> qualities, boolean proxyActive) {
        if (!proxyActive || qualities == null || qualities.isEmpty()) {
            return qualities;
        }
        try {
            HashSet<Object> retained = null;
            int keptBeforeDrop = 0;
            for (Object item : qualities) {
                if (item != null && isNotLoggedInUnavailable(item)) {
                    if (retained == null) {
                        retained = new HashSet<>(qualities.size());
                        int copied = 0;
                        for (Object prev : qualities) {
                            if (copied >= keptBeforeDrop) {
                                break;
                            }
                            retained.add(prev);
                            copied++;
                        }
                    }
                    continue;
                }
                if (retained != null) {
                    retained.add(item);
                } else {
                    keptBeforeDrop++;
                }
            }
            return retained != null ? retained : qualities;
        } catch (Throwable ignored) {
            return qualities;
        }
    }

    private static boolean isNotLoggedInUnavailable(Object unavailableQuality) {
        Object reasons = invokeGetAuthReasons(unavailableQuality);
        if (reasons instanceof Collection<?>) {
            for (Object reason : (Collection<?>) reasons) {
                if (AUTHZ_NOT_LOGGED_IN.equals(reason)) {
                    return true;
                }
            }
            return false;
        }
        if (reasons instanceof Object[]) {
            for (Object reason : (Object[]) reasons) {
                if (AUTHZ_NOT_LOGGED_IN.equals(reason)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static Object invokeGetAuthReasons(Object target) {
        try {
            Class<?> cls = target.getClass();
            Method method = cachedGetAuthReasonsMethod;
            if (cls != cachedQualityClass || method == null) {
                method = cls.getMethod("getAuthReasons");
                cachedQualityClass = cls;
                cachedGetAuthReasonsMethod = method;
            }
            return method.invoke(target);
        } catch (Throwable ignored) {
            return null;
        }
    }
}
