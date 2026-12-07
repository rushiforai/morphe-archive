package io.github.bryceaspringfield.morphe.extension.reddit;

import static io.github.bryceaspringfield.morphe.extension.reddit.FilterSettings.*;

import android.os.Bundle;
import android.util.Log;

import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicBoolean;

public final class StartPage {

    public static final String TAG = "RedditStartPage";
    private static final AtomicBoolean APPLIED = new AtomicBoolean(false);

    public static Object launchDeeplinker(Object existing) {
        if (existing != null) return existing;
        if (!Features.startPage() || !APPLIED.compareAndSet(false, true)) return null;
        try {
            String page = FilterSettings.startPage();
            if (page.equals(START_PAGE_HOME)) return null;
            Bundle extras = new Bundle();
            if (page.equals(START_PAGE_POPULAR)) {
                return newFeedLinker("com.reddit.feeds.popular.impl.PopularFeedDeepLinker", extras);
            }
            if (page.equals(START_PAGE_LATEST)) {
                return newFeedLinker("com.reddit.feeds.latest.impl.nav.LatestFeedDeepLinker", extras);
            }
            String name = getString(START_PAGE_SUBREDDIT_NAME, "").trim();
            if (name.isEmpty()) return null;
            return subredditLinker(name, extras);
        } catch (Exception ex) {
            Log.e(TAG, "Could not open the chosen start page", ex);
            return null;
        }
    }

    private static Object newFeedLinker(String linkerClass, Bundle extras) throws Exception {
        Class<?> analytics = Class.forName("com.reddit.analytics.deeplink.DeepLinkAnalytics");
        return Class.forName(linkerClass).getConstructor(analytics).newInstance(analyticsOf(extras));
    }

    private static Object subredditLinker(String name, Bundle extras) throws Exception {
        Class<?> analyticsClass = Class.forName("com.reddit.analytics.deeplink.DeepLinkAnalytics");
        Class<?> factory = Class.forName("com.reddit.screens.pager.v2.c");
        Class<?> authParams = Class.forName("com.reddit.incognito.domain.IncognitoAuthParams");
        Class<?> notificationParams = Class.forName("com.reddit.notification.domain.model.NotificationDeeplinkParams");
        Class<?> recapType = Class.forName("com.reddit.recap.data.RecapType");
        Object companion = Class.forName("com.reddit.screens.pager.v2.SubredditPagerV2Screen")
                .getField("N2").get(null);
        Object auth = authParams.getConstructor(String.class, String.class).newInstance(null, null);
        Method make = factory.getMethod("a", factory, String.class, String.class, String.class, String.class,
                authParams, analyticsClass, boolean.class, boolean.class, boolean.class, notificationParams,
                recapType, String.class, boolean.class, boolean.class, int.class);
        return make.invoke(null, companion, name, "r/" + name, null, null, auth, analyticsOf(extras),
                false, false, false, null, null, null, false, false, 130764);
    }

    private static Object analyticsOf(Bundle extras) throws Exception {
        Class<?> creator = Class.forName("com.reddit.analytics.deeplink.a");
        return creator.getMethod("a", Bundle.class).invoke(null, extras);
    }

    private StartPage() {
    }
}
