package app.tweakbox.extension.reddit;

import android.os.Bundle;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;

import java.lang.ref.WeakReference;

/** Bounds an anonymous feed to the matching community pager, including loads before attach. */
public final class SignedOutCommunity {
    private static final String PAGER = "com.reddit.screens.pager.v2.SubredditPagerV2Screen";
    private static WeakReference<Object> owner = new WeakReference<>(null);
    private static WeakReference<View> root = new WeakReference<>(null);
    private static final java.util.WeakHashMap<Object, CommunityRoute> PUBLIC = new java.util.WeakHashMap<>();
    private static long generation, deadline;
    private static volatile CommunityRoute current;

    public static void created(Object screen, Bundle arguments) {
        try {
            if (arguments != null && SignedOutSession.isEnabled()) open(screen, arguments.getString("subreddit_name"));
        } catch (RuntimeException | LinkageError failure) {
            Log.w("TweakboxSignedOut", "Community screen unavailable");
        }
    }

    private static synchronized void open(Object screen, String name) {
        if (name == null || !name.matches("[A-Za-z0-9_]{2,21}")) return;
        owner = new WeakReference<>(screen);
        root = new WeakReference<>(null);
        deadline = SystemClock.elapsedRealtime() + 10_000L;
        CommunityRoute scope = new CommunityRoute(name, ++generation);
        CommunityRoute previous = PUBLIC.get(screen);
        if (previous != null && previous.name.equalsIgnoreCase(name)) {
            scope.publicId = previous.publicId;
            PUBLIC.put(screen, scope);
        }
        current = scope;
    }

    static synchronized void attach(Object screen, View view) {
        String type = screen.getClass().getName();
        if (SignedOutSearch.RESULTS.equals(type) && !PUBLIC.isEmpty()) {
            String name = SignedOutSearch.destination(screen);
            CommunityRoute parent = name == null ? null : searchScope(name, null);
            if (parent == null) return;
            owner = new WeakReference<>(screen);
            current = parent;
        } else {
            if (!PAGER.equals(type) || !SignedOutSession.isEnabled()) return;
            if (owner.get() != screen) open(screen, screenName(screen));
        }
        if (owner.get() != screen) return;
        root = new WeakReference<>(view);
        deadline = Long.MAX_VALUE;
        if (current.publicId != null) badge(current);
    }

    static synchronized void detach(Object screen) {
        if (owner.get() != screen) return;
        boolean visible = current != null && current.publicId != null;
        close();
        if (visible) SignedOutEntry.hideBadge();
    }

    static synchronized void clear() {
        PUBLIC.clear();
        close();
    }

    private static void close() {
        current = null;
        owner.clear();
        root.clear();
    }

    // A search detaches its parent pager. The pager stays in the back stack, holding its public grant.
    static synchronized CommunityRoute searchScope(String name, String token) {
        CommunityRoute route = SignedOutSearch.lookup(PUBLIC.values(), name, token);
        return route != null && SignedOutSession.isEnabled() ? route : null;
    }

    static String route(Object operation) {
        if (operation != null && TweakboxNetwork.signedOutInstalled() && hasPublicPager()) {
            try {
                String name = SignedOutSearch.community(operation);
                CommunityRoute parent = name == null ? null : searchScope(name, null);
                if (parent != null) return CommunityRoute.SEARCH + ":" + parent.generation;
            } catch (RuntimeException | LinkageError failure) {
                Log.w("TweakboxSignedOut", "Keeping native search scope");
            }
        }
        CommunityRoute scope = current;
        if (scope == null || operation == null || !valid(scope)) return null;
        return scope.classify(operation.toString());
    }

    /** True when this community was opened signed out in this session, so its reason is already known. */
    static synchronized boolean isPublic(String id) {
        if (id == null || !SignedOutSession.isEnabled()) return false;
        String full = id.startsWith("t5_") ? id : "t5_" + id;
        for (CommunityRoute route : PUBLIC.values()) {
            if (full.equals(route.publicId)) return true;
        }
        return false;
    }

    private static synchronized boolean hasPublicPager() { return !PUBLIC.isEmpty(); }

    static synchronized CommunityRoute lookup(String generation) {
        return current != null && current.generation.equals(generation) && valid(current) ? current : null;
    }

    private static synchronized boolean valid(CommunityRoute scope) {
        return current == scope && owner.get() != null && SystemClock.elapsedRealtime() <= deadline
                && SignedOutSession.isEnabled();
    }

    static synchronized void revoke(CommunityRoute scope) {
        if (scope != current || scope.publicId == null) return;
        scope.publicId = null;
        PUBLIC.values().remove(scope);
        View view = root.get();
        if (view != null) view.post(() -> {
            if (current == scope && scope.publicId == null) SignedOutEntry.hideBadge();
        });
    }

    static synchronized boolean activate(CommunityRoute scope, String id) {
        if (!valid(scope)) return false;
        if (id.equals(scope.publicId)) return true;
        scope.publicId = id;
        PUBLIC.put(owner.get(), scope);
        badge(scope);
        return true;
    }

    private static void badge(CommunityRoute scope) {
        View view = root.get();
        if (view != null) view.post(() -> {
            try {
                Object screen = owner.get();
                if (screen != null && root.get() == view && valid(scope) && view.isAttachedToWindow())
                    SignedOutEntry.attachBadge(view, SignedOutSearch.RESULTS.equals(screen.getClass().getName()));
            } catch (RuntimeException | LinkageError failure) {
                Log.w("TweakboxSignedOut", "Community badge unavailable");
            }
        });
    }

    /** Only the first-visit notice. The pager already read the active account preference. */
    public static synchronized boolean skipVisitNotice(Object screen, Object subreddit, boolean showMature) {
        if (!showMature || screen == null || subreddit == null) return false;
        try {
            // The view model can decide before its pager reattaches on Back.
            CommunityRoute scope = PUBLIC.get(screen);
            return scope != null && SignedOutSession.isEnabled()
                    && scope.skipVisitNotice(displayName(subreddit), showMature);
        } catch (RuntimeException | LinkageError failure) {
            Log.w("TweakboxSignedOut", "Keeping native community warning");
            return false;
        }
    }

    private static String displayName(Object subreddit) { throw new IllegalStateException(); }
    private static String screenName(Object screen) { throw new IllegalStateException(); }
}
