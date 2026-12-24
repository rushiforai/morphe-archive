package app.tweakbox.extension.reddit;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.Map;

/**
 * Patch entry points for opening withheld mature posts signed out inside Reddit's own Post Detail.
 * {@link SignedOutScope} decides which calls concern a post on screen and {@link SignedOutInterceptor}
 * handles them. Navigation and the screen itself stay Reddit's.
 */
@SuppressWarnings("unused")
public final class SignedOutSession {
    private static final String LOG_TAG = "TweakboxSignedOut";
    private static final long READ_ONLY_TOAST_COOLDOWN_MS = 1_500L;
    /** How long a withheld comment reply waits for the post's own reply. */
    private static final long POST_REPLY_WAIT_MS = 3_000L;

    private static final SignedOutScope SCOPE = new SignedOutScope();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static volatile Context appContext;
    private static volatile WeakReference<View> frontView = new WeakReference<>(null);
    private static volatile long lastToastMs;

    private SignedOutSession() {}

    static void bindContext(Context context) {
        if (context != null) appContext = context.getApplicationContext();
    }

    static Context appContext() {
        Context known = appContext;
        return known != null ? known : (appContext = AppContext.get());
    }

    private static long now() {
        return SystemClock.elapsedRealtime();
    }

    static boolean isEnabled() {
        return SignedOutSettings.isAutoOpenMatureEnabled(appContext) && !SignedOutEntry.isLoggedOut();
    }

    // --- Post Detail lifecycle ---

    /** Called in {@code PostDetailPagerScreen.<init>(Bundle)}, since loading can start before attach. */
    public static void onScreenCreated(Object screen) {
        SCOPE.open(screen, now());
    }

    /** Called by patch hook on {@code PostDetailPagerScreen.onAttach(View)}. */
    public static void onScreenAttached(Object screen, View view) {
        if (screen == null || view == null) return;
        try {
            bindContext(view.getContext());
            frontView = new WeakReference<>(view);
            if (SCOPE.attach(screen, now())) {
                SignedOutEntry.attachBadge(view);
            } else {
                SignedOutEntry.detachBadge(view);
            }
        } catch (RuntimeException | LinkageError failure) {
            Log.w(LOG_TAG, "onScreenAttached failed", failure);
        }
    }

    /** Called by patch hook on {@code PostDetailPagerScreen.onDetach(View)}. */
    public static void onScreenDetached(Object screen, View view) {
        if (screen == null) return;
        try {
            SCOPE.detach(screen, now());
            // During a transition the next screen may already be in front with its own badge.
            if (frontView.get() == view) {
                frontView = new WeakReference<>(null);
                SignedOutEntry.detachBadge(view);
            }
        } catch (RuntimeException | LinkageError failure) {
            Log.w(LOG_TAG, "onScreenDetached failed", failure);
        }
    }

    // --- Requests ---

    /** Called by the GraphQL call factory. Null keeps Reddit's own call as it is. */
    public static String routeFor(Object operation) {
        try {
            String profile = SignedOutProfile.route(operation);
            if (profile != null) return profile;
            String community = SignedOutCommunity.route(operation);
            if (community != null) return community;
            String search = SignedOutSearch.route(operation);
            if (search != null) return search;
            String route = SCOPE.classify(operation, now());
            return route != null && isEnabled() ? route : null;
        } catch (RuntimeException | LinkageError failure) {
            Log.w(LOG_TAG, "routeFor failed (" + failure.getClass().getSimpleName() + ")");
            return null;
        }
    }

    /** Adds the route to the call's headers. {@link SignedOutInterceptor} removes it again. */
    public static Map<String, String> withRoute(Map<String, String> headers, String route) {
        Map<String, String> routed = headers == null ? new HashMap<>() : new HashMap<>(headers);
        routed.put(SignedOutInterceptor.ROUTE_HEADER, route);
        return routed;
    }

    /** True when a call must neither read nor write the signed-in GraphQL cache. */
    public static boolean isSignedOutRoute(String route) {
        return !route.startsWith(SignedOutScope.CHECK);
    }

    /** True when a fetched post came from the signed-out reply and must not reach the stored feed. */
    public static boolean skipsCache(Object link) {
        try {
            return link != null && SCOPE.isOrWasSignedOut(SignedOutEntry.linkId(link), now());
        } catch (RuntimeException failure) {
            return false;
        }
    }

    static boolean isSignedOut(String postId) {
        return SCOPE.isSignedOut(postId, now());
    }

    static boolean markSignedOut(String postId) {
        if (!SCOPE.markSignedOut(postId, now())) return false;
        MAIN.post(() -> {
            View view = frontView.get();
            if (view == null || !view.isAttachedToWindow() || !SCOPE.isFrontSignedOut()) return;
            try {
                SignedOutEntry.attachBadge(view);
            } catch (RuntimeException | LinkageError failure) {
                Log.w(LOG_TAG, "Could not show the signed-out badge", failure);
            }
        });
        return true;
    }

    static void markRefused(String postId) {
        SCOPE.markRefused(postId, now());
    }

    static boolean awaitSignedOut(String postId) {
        return SCOPE.awaitSignedOut(postId, now(), POST_REPLY_WAIT_MS);
    }

    // --- Mature banner ---

    /** Post Detail classified a readable post as mature. True hides the banner covering it. */
    public static boolean hidesMatureBanner(Object classifier) {
        try {
            if (!isEnabled()) return false;
            Object link = classifierLink(classifier);
            return link == null || !SignedOutEntry.isLinkPromoted(link);
        } catch (RuntimeException | LinkageError failure) {
            Log.w(LOG_TAG, "hidesMatureBanner failed", failure);
            return false;
        }
    }

    /**
     * Called where Reddit decides on the first-visit "Mature post" notice, which it reaches only when the account
     * shows mature content. True opens a post shown signed out without it, as its community does. A post opened from
     * such a community is decided before its own reply arrives, from the card in the feed.
     */
    public static boolean skipsPostNotice(Object screenArguments, String communityId) {
        try {
            if (SignedOutCommunity.isPublic(communityId)) return true;
            String postId = SignedOutScope.postIdIn(screenArguments.toString(), "linkKindWithId");
            return postId != null && SCOPE.isSignedOut(postId, now());
        } catch (RuntimeException | LinkageError failure) {
            Log.w(LOG_TAG, "skipsPostNotice failed", failure);
            return false;
        }
    }

    // --- Reply bar ---

    /**
     * Called where Reddit picks between its newer, expandable reply box and the classic bar. Only the classic one has
     * a disabled state, so a post shown signed out uses it.
     */
    public static boolean usesClassicReplyBar(Object comments) {
        try {
            String postId = SignedOutScope.postIdIn(commentsParams(comments).toString(), "linkKindWithId");
            return postId != null && SCOPE.isSignedOut(postId, now());
        } catch (RuntimeException | LinkageError failure) {
            Log.w(LOG_TAG, "usesClassicReplyBar failed", failure);
            return false;
        }
    }

    /** Called while Reddit builds a reply bar. Returns the label of a disabled one, or null to keep it. */
    public static String replyBarNotice(Object viewModel) {
        try {
            if (!SCOPE.isFrontSignedOut()) return null;
            String postId = SignedOutScope.postIdIn(replyBarParams(viewModel).toString(), "postId");
            Context context = appContext;
            if (context == null || postId == null || !SCOPE.isSignedOut(postId, now())) return null;
            return context.getString(SignedOutEntry.stringId(context, "read_only"));
        } catch (RuntimeException | LinkageError failure) {
            Log.w(LOG_TAG, "replyBarNotice failed", failure);
            return null;
        }
    }

    static void notifyReadOnlyBlocked() {
        long now = SystemClock.elapsedRealtime();
        if (now - lastToastMs < READ_ONLY_TOAST_COOLDOWN_MS) return;
        lastToastMs = now;
        final Context ctx = appContext;
        if (ctx == null) return;
        MAIN.post(() -> {
            try {
                int id = SignedOutEntry.stringId(ctx, "read_only");
                Toast.makeText(ctx, id, Toast.LENGTH_SHORT).show();
            } catch (Throwable ignored) {
                // Ignore toast failure if context is unavailable.
            }
        });
    }

    // Patch-replaced bridge stubs wired by SignedOutPatch.kt.
    private static Object commentsParams(Object comments) { throw new IllegalStateException(); }
    private static Object replyBarParams(Object viewModel) { throw new IllegalStateException(); }
    private static Object classifierLink(Object classifier) { throw new IllegalStateException(); }
}
