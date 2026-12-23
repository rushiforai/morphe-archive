package app.morphe.extension.syncforreddit.ui.handoff;

import android.app.Activity;
import android.app.Application;
import android.content.ComponentName;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.PersistableBundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.ui.banner.SubredditBanners;

/**
 * Continues what is open in Sync on another of the reader's devices, with Android 17's Handoff.
 *
 * <p>Android asks a screen for {@code HandoffActivityData} when the reader picks its icon on a
 * nearby device. The answer names an activity to start there, with extras to start it with, and
 * an address to open in a browser where that activity cannot be started. Sync's link handler,
 * {@code IntentActivity}, is what opens any Reddit address inside Sync, so the answer names it,
 * carries the address of what is open here, and gives the same address as the fallback. On the
 * other device the handler is started with that extra and no address of its own, so it is given
 * the address before it looks.
 *
 * <p>None of this is in the SDK this is built against, so the classes are reached by name.
 *
 * @noinspection unused
 */
public final class Handoff {
    /** The extra the address travels in. */
    static final String ADDRESS = "sync_up_handoff_address";

    private static final String LINK_HANDLER =
            "com.laurencedawson.reddit_sync.ui.activities.IntentActivity";

    private static final String REDDIT = "https://www.reddit.com";

    /** The comments each window is showing, for its post's address. */
    private static final Map<Activity, WeakReference<Object>> COMMENTS = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    private Handoff() {}

    /** Overridden by the patch. */
    public static boolean isPatchIncluded() {
        return false;
    }

    private static boolean available() {
        return isPatchIncluded() && Build.VERSION.SDK_INT >= 37;
    }

    /** Offers each screen for handing off as it comes to the front. */
    public static void watch(Application application) {
        if (!available()) return;
        application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityResumed(@NonNull Activity activity) {
                offer(activity);
            }

            @Override
            public void onActivityCreated(@NonNull Activity a, @Nullable Bundle b) {}

            @Override
            public void onActivityStarted(@NonNull Activity a) {}

            @Override
            public void onActivityPaused(@NonNull Activity a) {}

            @Override
            public void onActivityStopped(@NonNull Activity a) {}

            @Override
            public void onActivitySaveInstanceState(@NonNull Activity a, @NonNull Bundle b) {}

            @Override
            public void onActivityDestroyed(@NonNull Activity a) {}
        });
    }

    /** A post's comments being given their view, in whichever window they are in. */
    public static void commentsShown(@Nullable Object fragment, @Nullable View view) {
        if (!available() || fragment == null || view == null) return;
        Activity activity = activityOf(view.getContext());
        if (activity != null) {
            COMMENTS.put(activity, new WeakReference<>(fragment));
            offer(activity);
        }
    }

    /** Turns Handoff on for a screen that shows something with an address. */
    static void offer(Activity activity) {
        boolean has = addressOf(activity) != null || canBeHandedOff(activity);
        try {
            Activity.class.getMethod("setHandoffEnabled", boolean.class,
                            Class.forName("android.app.HandoffActivityParams"))
                    .invoke(activity, has, null);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "handoff: could not offer: " + ex);
        }
    }

    /** The screens there is something to continue from, even before they have loaded. */
    private static boolean canBeHandedOff(Activity activity) {
        String name = activity.getClass().getSimpleName();
        return name.equals("CommentsActivity") || name.equals("CasualActivity")
                || name.equals("MainActivity") || name.endsWith("ImageActivity");
    }

    /**
     * Android asking for what to continue elsewhere. Never null while Handoff is on, since a null
     * is shown to the reader as Handoff having failed.
     */
    @Nullable
    public static Object dataFor(Activity activity) {
        String address = addressOf(activity);
        if (address == null) address = REDDIT + "/";
        String handed = address;
        Logger.printInfo(() -> "handoff: handing off " + handed);
        try {
            Uri uri = Uri.parse(address);
            PersistableBundle extras = new PersistableBundle();
            extras.putString(ADDRESS, address);
            Class<?> builder = Class.forName("android.app.HandoffActivityData$Builder");
            Object building = builder.getConstructor(ComponentName.class).newInstance(
                    new ComponentName(activity.getPackageName(), LINK_HANDLER));
            builder.getMethod("setExtras", PersistableBundle.class).invoke(building, extras);
            builder.getMethod("setFallbackUri", Uri.class).invoke(building, uri);
            return builder.getMethod("build").invoke(building);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "handoff: handing off as a web page: " + ex);
            try {
                return Class.forName("android.app.HandoffActivityData")
                        .getMethod("createWebHandoff", Uri.class)
                        .invoke(null, Uri.parse(address));
            } catch (Throwable again) {
                return null;
            }
        }
    }

    /**
     * Sync's link handler starting. Where it was started by a Handoff it has the address in an
     * extra and none of its own, and is given it before it looks.
     */
    public static void arrived(Activity handler) {
        if (!isPatchIncluded() || handler == null) return;
        try {
            Intent intent = handler.getIntent();
            if (intent == null || intent.getData() != null) return;
            String address = intent.getStringExtra(ADDRESS);
            if (address == null || !address.startsWith(REDDIT)) return;
            intent.setAction(Intent.ACTION_VIEW);
            intent.setData(Uri.parse(address));
            Logger.printInfo(() -> "handoff: continuing " + address);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "handoff: could not continue: " + ex);
        }
    }

    /** @return The Reddit address of what a screen is showing, or null where it cannot say. */
    @Nullable
    static String addressOf(Activity activity) {
        // A post's comments, wherever they are shown, including beside the feed on a tablet.
        WeakReference<Object> held = COMMENTS.get(activity);
        Object comments = held == null ? null : held.get();
        if (comments instanceof com.laurencedawson.reddit_sync.ui.fragments.CommentsFragment) {
            try {
                ya.c thread = ((com.laurencedawson.reddit_sync.ui.fragments.CommentsFragment)
                        comments).A3();
                xa.d post = thread == null ? null : thread.e0();
                String permalink = post == null ? null : post.u0();
                if (permalink != null && permalink.startsWith("/")) {
                    return REDDIT + permalink;
                }
            } catch (Throwable ignored) {
                // Still loading; the rest are asked instead.
            }
        }
        Intent intent = activity.getIntent();
        if (intent != null) {
            // The picture viewer is handed its post's address to open the comments with.
            String commentsUrl = intent.getStringExtra("comments_url");
            if (commentsUrl != null && commentsUrl.contains("/comments/")) {
                return absolute(commentsUrl);
            }
            Uri data = intent.getData();
            if (data != null && data.getHost() != null && data.getHost().endsWith("reddit.com")) {
                return data.toString();
            }
        }
        // A feed, where the banner has said which subreddit it is.
        try {
            String subreddit = SubredditBanners.showingIn(activity);
            if (subreddit != null && !subreddit.isEmpty()) {
                // Sync's name for the home feed, which is also some other subreddit's name.
                if (subreddit.equalsIgnoreCase("frontpage")) return REDDIT + "/";
                return REDDIT + "/r/" + subreddit;
            }
        } catch (Throwable ignored) {
            // Without the banner nothing says which subreddit a feed is.
        }
        return null;
    }

    private static String absolute(String address) {
        if (address.startsWith("http")) return address;
        return REDDIT + (address.startsWith("/") ? address : "/" + address);
    }

    @Nullable
    private static Activity activityOf(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }
}
