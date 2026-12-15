package app.ayufa.extension.twitch;

import android.net.Uri;

import java.io.IOException;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;

/**
 * Complementary display and client ad blocking for Twitch.
 * Mirrors VideoAdBlockForTwitch's static ad blocking + native/RN ad request blocking.
 */
@SuppressWarnings("unused")
public final class TwitchAdBlocker {
    private static final String AD_HOST = "edge.ads.twitch.tv";
    private static final String[] BLOCKED_HOSTS = {
            "edge.ads.twitch.tv",
            "amazon-adsystem.com",
            "cdn.krxd.net",
            "script.ioam.de",
            "edge.quantserve.com",
            "ddacn6pr5v0tl.cloudfront.net",
            "d2v02itv0y9u9t.cloudfront.net",
            "imrworldwide.com",
            "scorecardresearch.com",
            "googletagservices.com",
            "comscore.com"
    };

    private static Method singleJust;
    private static Method resultError;

    private TwitchAdBlocker() {
    }

    /**
     * Injection point: Retrofit AdEdgeApi service creation.
     * Wraps the interface so ad requests fail cleanly with Result.error(IOException) when enabled.
     */
    public static Object wrapAdEdge(Object api) {
        if (api == null) return null;
        try {
            Class<?> type = Class.forName(
                    "tv.twitch.android.shared.ad.edge.api.AdEdgeApi",
                    false,
                    TwitchAdBlocker.class.getClassLoader()
            );
            if (!type.isInstance(api)) return api;
            return Proxy.newProxyInstance(
                    type.getClassLoader(),
                    new Class<?>[]{type},
                    new AdEdgeHandler(api)
            );
        } catch (Throwable ignored) {
            return api;
        }
    }

    /**
     * Injection point: React Native NetworkingModule.sendRequest URL.
     */
    public static String rnRequestUrl(String url) {
        if (url == null || !TwitchSettings.isBlockDisplayAdsEnabled()) return url;
        try {
            Uri uri = Uri.parse(url);
            String host = uri.getHost();
            if (host == null) return url;
            String lower = host.toLowerCase(java.util.Locale.ROOT);
            for (String blocked : BLOCKED_HOSTS) {
                if (lower.equals(blocked) || lower.endsWith("." + blocked)) {
                    return "ayufa-blocked://" + blocked + "/";
                }
            }
        } catch (Throwable ignored) {
        }
        return url;
    }

    /**
     * Injection point: native client ad eligibility check.
     */
    public static boolean shouldBlockClientAds() {
        return TwitchSettings.isBlockClientAdsEnabled();
    }

    private static final class AdEdgeHandler implements InvocationHandler {
        private final Object delegate;

        AdEdgeHandler(Object delegate) {
            this.delegate = delegate;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            if (method.getDeclaringClass() == Object.class) {
                String name = method.getName();
                if ("equals".equals(name)) {
                    return proxy == (args != null && args.length > 0 ? args[0] : null);
                }
                if ("hashCode".equals(name)) {
                    return System.identityHashCode(proxy);
                }
                return "AyufaAdEdge(" + delegate + ")";
            }
            if (TwitchSettings.isBlockDisplayAdsEnabled()) {
                Object failed = failedRequest(method.getReturnType());
                if (failed != null) {
                    return failed;
                }
            }
            try {
                return method.invoke(delegate, args);
            } catch (InvocationTargetException e) {
                throw e.getCause();
            }
        }
    }

    private static synchronized Object failedRequest(Class<?> singleClass) {
        try {
            if (resultError == null) {
                resultError = Class.forName(
                        "retrofit2.adapter.rxjava2.Result",
                        false,
                        singleClass.getClassLoader()
                ).getMethod("error", Throwable.class);
            }
            if (singleJust == null || singleJust.getDeclaringClass() != singleClass) {
                singleJust = findSingleJust(singleClass);
            }
            if (singleJust == null) return null;
            Object error = resultError.invoke(null, new IOException("Ayufa: ad request blocked"));
            return singleJust.invoke(null, error);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Method findSingleJust(Class<?> singleClass) {
        Method found = null;
        for (Method method : singleClass.getDeclaredMethods()) {
            Class<?>[] params = method.getParameterTypes();
            if (!Modifier.isStatic(method.getModifiers())
                    || params.length != 1
                    || params[0] != Object.class
                    || !singleClass.isAssignableFrom(method.getReturnType())) {
                continue;
            }
            if (found != null) return null;
            found = method;
        }
        return found;
    }
}
