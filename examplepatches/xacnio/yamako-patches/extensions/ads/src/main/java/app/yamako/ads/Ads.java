package app.yamako.ads;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Called from the hooks the ad patches put into ad SDKs. Ads report "loaded" and close
 * as soon as they are shown, so apps that wait for an ad carry on.
 */
@SuppressWarnings("unused")
public final class Ads {
    static final String TAG = "YamakoAds";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Map<Object, Object> MAX_LISTENERS = new WeakHashMap<>();

    private Ads() {}

    /** The Free rewards patch makes this return true. */
    public static boolean rewards() {
        return false;
    }

    /** Set by the Free rewards patch. */
    public static int rewardAmount() {
        return 1;
    }

    static void post(Runnable r) {
        MAIN.post(() -> {
            try {
                r.run();
            } catch (Throwable t) {
                Log.w(TAG, "callback failed", t);
            }
        });
    }

    public static void hide(Object view) {
        if (view instanceof View) {
            post(() -> ((View) view).setVisibility(View.GONE));
        }
    }

    // AdMob

    public static void admobInterstitial(Object callback) {
        post(() -> ((com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback) callback)
                .onAdLoaded(new FakeAdMob.Interstitial()));
    }

    public static void admobAppOpen(Object callback) {
        post(() -> ((com.google.android.gms.ads.appopen.AppOpenAd.AppOpenAdLoadCallback) callback)
                .onAdLoaded(new FakeAdMob.AppOpen()));
    }

    public static void admobRewarded(Object callback) {
        post(() -> ((com.google.android.gms.ads.rewarded.RewardedAdLoadCallback) callback)
                .onAdLoaded(new FakeAdMob.Rewarded()));
    }

    public static void admobRewardedInterstitial(Object callback) {
        post(() -> ((com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAdLoadCallback) callback)
                .onAdLoaded(new FakeAdMob.RewardedInterstitial()));
    }

    // Unity Ads (through reflection, its API changed often)

    public static void unityLoad(Object placement, Object listener) {
        if (listener == null) return;
        post(() -> call(listener, "onUnityAdsAdLoaded", placement));
    }

    public static void unityShow(Object placement, Object listener) {
        if (listener == null) return;
        post(() -> {
            call(listener, "onUnityAdsShowStart", placement);
            Method done = find(listener, "onUnityAdsShowComplete", 2);
            if (done == null) return;
            Object state = enumValue(done.getParameterTypes()[1], rewards() ? "COMPLETED" : "SKIPPED");
            invoke(listener, done, placement, state);
        });
    }

    // AppLovin MAX

    public static void maxListener(Object ad, Object listener) {
        synchronized (MAX_LISTENERS) {
            MAX_LISTENERS.put(ad, listener);
        }
    }

    private static Object maxListenerOf(Object ad) {
        synchronized (MAX_LISTENERS) {
            return MAX_LISTENERS.get(ad);
        }
    }

    public static void maxLoad(Object ad) {
        Object listener = maxListenerOf(ad);
        if (listener == null) return;
        post(() -> {
            Method loaded = find(listener, "onAdLoaded", 1);
            if (loaded != null) invoke(listener, loaded, fake(loaded.getParameterTypes()[0]));
        });
    }

    public static void maxShow(Object ad) {
        Object listener = maxListenerOf(ad);
        if (listener == null) return;
        post(() -> {
            Method displayed = find(listener, "onAdDisplayed", 1);
            if (displayed == null) return;
            Object fakeAd = fake(displayed.getParameterTypes()[0]);
            invoke(listener, displayed, fakeAd);
            Method rewarded = find(listener, "onUserRewarded", 2);
            if (rewarded != null && rewards()) {
                invoke(listener, rewarded, fakeAd, fake(rewarded.getParameterTypes()[1]));
            }
            Method hidden = find(listener, "onAdHidden", 1);
            if (hidden != null) invoke(listener, hidden, fakeAd);
        });
    }

    // Reflection helpers

    private static Method find(Object target, String name, int params) {
        for (Method m : target.getClass().getMethods()) {
            if (m.getName().equals(name) && m.getParameterTypes().length == params) return m;
        }
        return null;
    }

    private static void call(Object target, String name, Object arg) {
        Method m = find(target, name, 1);
        if (m != null) invoke(target, m, arg);
    }

    private static void invoke(Object target, Method m, Object... args) {
        try {
            m.setAccessible(true);
            m.invoke(target, args);
        } catch (Throwable t) {
            Log.w(TAG, "calling " + m.getName() + " failed", t);
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Object enumValue(Class<?> type, String name) {
        try {
            return Enum.valueOf((Class) type, name);
        } catch (Throwable t) {
            return null;
        }
    }

    /** An instance of an SDK interface whose methods return 1, "" or nothing. */
    private static Object fake(Class<?> type) {
        if (!type.isInterface()) return null;
        return Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, (proxy, method, args) -> {
            Class<?> r = method.getReturnType();
            switch (method.getName()) {
                case "equals": return proxy == args[0];
                case "hashCode": return System.identityHashCode(proxy);
                case "toString": return "YamakoAd";
            }
            if (r == boolean.class) return false;
            if (r == int.class) return method.getName().equals("getAmount") ? rewardAmount() : 1;
            if (r == long.class) return 1L;
            if (r == double.class) return 0d;
            if (r == float.class) return 0f;
            if (r == String.class) return "";
            return null;
        });
    }
}
