package app.tweakbox.extension.reddit;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.FrameLayout;

import java.util.concurrent.atomic.AtomicReference;

/**
 * Session probe, link readers and the floating status pill for viewing Reddit posts signed out
 * inside Reddit's own native {@code PostDetailPagerScreen}. The manual three-dot entry point has
 * been removed: mature posts are routed automatically by {@link SignedOutSession}.
 */
@SuppressWarnings("unused")
public final class SignedOutEntry {
    private static final String STRING_PREFIX = "tweakbox_reddit_signed_out_";
    private static final String BADGE_TAG = "tweakbox_signed_out_badge";

    private static final AtomicReference<Object> FEED_SESSION = new AtomicReference<>();
    private static final AtomicReference<View> BADGE_VIEW = new AtomicReference<>();
    private static volatile boolean lastKnownLoggedOut;

    private SignedOutEntry() {}

    static int stringId(Context context, String suffix) {
        return ChatSearchUi.resource(context, "string", STRING_PREFIX + suffix);
    }

    private static boolean incognito(Object session) { return true; }

    private static String username(Object session) { return null; }

    static String currentUsername() {
        final Object session = FEED_SESSION.get();
        return session == null || incognito(session) || isSessionLoggedOut(session) ? null : username(session);
    }

    static boolean isOwnUsername(String name) {
        if (name == null || name.isEmpty()) return false;
        Object session = FEED_SESSION.get();
        return session != null && !incognito(session) && !isSessionLoggedOut(session)
                && name.equalsIgnoreCase(username(session));
    }

    static boolean ownsProfile(String name, String owner) {
        Object session = FEED_SESSION.get();
        return name != null && owner != null && session != null && !incognito(session) && !isSessionLoggedOut(session)
                && name.equalsIgnoreCase(username(session)) && owner.equals(PersonalLists.owner())
                && owner.equals(ArchiveStore.digest(String.valueOf(sessionId(session))));
    }

    private static Object sessionId(Object session) { throw new IllegalStateException(); }

    public static void readRecent(Object history) { throw new IllegalStateException(); }

    public static void historyRead(Object session, java.util.Collection<?> ids) {
        try {
            if (!PersonalListOptions.active(PersonalLists.HISTORY) || session == null
                    || incognito(session) || isSessionLoggedOut(session)) return;
            Object id = sessionId(session);
            String o = id == null ? null : ArchiveStore.digest(id.toString());
            if (id != null) PersonalLists.recent(o, ids);
        } catch (RuntimeException | LinkageError failure) {
            android.util.Log.w("Tweakbox", "Local history snapshot unavailable");
        }
    }

    public static void historyCleared(Object session) {
        try {
            if (session == null || incognito(session)
                    || isSessionLoggedOut(session)) return;
            Object id = sessionId(session);
            String owner = id == null ? null : ArchiveStore.digest(id.toString());
            if (PersonalListOptions.active(owner, PersonalLists.HISTORY)) PersonalLists.historyCleared(owner);
        } catch (RuntimeException | LinkageError failure) {
            android.util.Log.w("Tweakbox", "Local history clear unavailable");
        }
    }

    public static void postVisited(Object args) {
        try {
            if (args == null) return;
            Object session = FEED_SESSION.get();
            if (session == null || incognito(session) || isSessionLoggedOut(session) || postVisitBlocked(args)) return;
            Object id = sessionId(session);
            if (id == null) return;
            HistoryAutoRefresh.recordVisit();
            if (!PersonalListOptions.indexed(PersonalLists.HISTORY)) return;
            PersonalLists.visited(ArchiveStore.digest(id.toString()), postVisitId(args));
        } catch (RuntimeException | LinkageError failure) {
            android.util.Log.w("Tweakbox", "Local history visit unavailable");
        }
    }

    public static void mediaPostVisited(Object params) {
        try {
            if (params == null) return;
            Object session = FEED_SESSION.get();
            if (session == null || incognito(session) || isSessionLoggedOut(session)) return;
            if (mediaVisitPromoted(params)) {
                PROMOTED.set(PersonalLists.normalizePostId(mediaVisitId(params)));
                return;
            }
            Object id = sessionId(session);
            if (id == null) return;
            HistoryAutoRefresh.recordVisit();
            if (!PersonalListOptions.indexed(PersonalLists.HISTORY)) return;
            PersonalLists.visited(ArchiveStore.digest(id.toString()), mediaVisitId(params));
        } catch (RuntimeException | LinkageError failure) {
            android.util.Log.w("Tweakbox", "Local media history visit unavailable");
        }
    }

    /** The ad opened last, which stays out of our copy of History. */
    private static final AtomicReference<String> PROMOTED = new AtomicReference<>();

    /** Reddit's post pager settled on a post. */
    public static void postOpening(Object link) {
        try {
            if (link != null && linkPromoted(link)) PROMOTED.set(PersonalLists.normalizePostId(openedLinkId(link)));
        } catch (RuntimeException | LinkageError failure) {
            android.util.Log.w("Tweakbox", "Local history visit unavailable");
        }
    }

    /**
     * Reddit is adding a post to its own History. Every post page and the full-screen viewer end here, so this also
     * covers the pages our other hooks do not know. Null when Reddit's call resumes.
     */
    public static void markedRead(String rawId) {
        try {
            String post = PersonalLists.normalizePostId(rawId);
            Object session = FEED_SESSION.get();
            if (post == null || session == null || incognito(session) || isSessionLoggedOut(session)) return;
            Object id = sessionId(session);
            if (id == null) return;
            HistoryAutoRefresh.recordVisit();
            if (post.equals(PROMOTED.get()) || !PersonalListOptions.indexed(PersonalLists.HISTORY)) return;
            PersonalLists.visited(ArchiveStore.digest(id.toString()), post);
        } catch (RuntimeException | LinkageError failure) {
            android.util.Log.w("Tweakbox", "Local history visit unavailable");
        }
    }

    /** Observes the active Session from Reddit's OAuth header helper so logged-out state is always current. */
    public static void observeSession(Object session) {
        if (session == null) return;
        Object previous = FEED_SESSION.getAndSet(session);
        try {
            if (previous != null && previous != session && TweakboxNetwork.signedOutInstalled()
                    && !java.util.Objects.equals(sessionId(previous), sessionId(session))) {
                SignedOutCommunity.clear();
                SignedOutProfile.clear();
            }
            if (TweakboxNetwork.recoveryInstalled() && previous != session) {
                Object id = sessionId(session);
                PersonalLists.bind(id, isSessionLoggedOut(session) || incognito(session));
                ProfileSearchTab.reset();
                if (previous == null || !java.util.Objects.equals(sessionId(previous), id)) {
                    Archive.bind(id, previous != null);
                }
            }
            lastKnownLoggedOut = isSessionLoggedOut(session);
        } catch (Throwable ignored) {
            // Keep prior logged-out state if probe fails.
        }
    }

    /** True when the active Reddit session is known to be logged out / Anonymous Browsing. */
    static boolean isLoggedOut() {
        Object session = FEED_SESSION.get();
        if (session != null) {
            try {
                boolean loggedOut = isSessionLoggedOut(session);
                lastKnownLoggedOut = loggedOut;
                return loggedOut;
            } catch (Throwable ignored) {
                // Fall back to cached flag.
            }
        }
        return lastKnownLoggedOut;
    }

    /** Attaches a compact, dismissible native-themed "Signed-out view" pill onto the Activity content root. */
    static void attachBadge(View screenRoot) {
        attachBadge(screenRoot, false);
    }

    static void attachBadge(View screenRoot, boolean search) {
        if (screenRoot == null) return;
        Activity activity = findActivity(screenRoot.getContext());
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        ViewGroup content = activity.findViewById(android.R.id.content);
        if (content == null) return;
        View existing = content.findViewWithTag(BADGE_TAG);
        // It belongs to the previous screen, which removes it when it detaches.
        if (existing != null) content.removeView(existing);

        View pill = SignedOutCompose.badge(activity, "badge", true);
        pill.setTag(BADGE_TAG);
        if (Diagnostics.RECORDING) Diagnostics.watch(pill, "signedOut.badge");

        // Tuck the status dot into the top-end corner of the app bar so it stays out of feed/media/search content
        // and never intercepts taps on adjacent toolbar actions.
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            Gravity.TOP | Gravity.END
        );
        lp.setMarginEnd(ChatSearchUi.dp(activity, 6));
        lp.topMargin = statusBarHeight(activity) + ChatSearchUi.dp(activity, 6);
        try {
            content.addView(pill, lp);
        } catch (RuntimeException | LinkageError unavailable) {
            // The pill composes while it is added. A failure must not take the post down with it.
            content.removeView(pill);
            throw unavailable;
        }
        BADGE_VIEW.set(pill);

        // Safety net for transitions/pops where the screen lifecycle hook is missed.
        screenRoot.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {}

            @Override
            public void onViewDetachedFromWindow(View v) {
                v.removeOnAttachStateChangeListener(this);
                if (BADGE_VIEW.get() == pill) hideBadge();
            }
        });
    }

    /** Removes the pill regardless of which Context attached it (used when leaving the screen). */
    static void hideBadge() {
        View pill = BADGE_VIEW.getAndSet(null);
        if (pill == null) return;
        ViewParent parent = pill.getParent();
        if (parent instanceof ViewGroup) {
            ((ViewGroup) parent).removeView(pill);
        } else {
            pill.setVisibility(View.GONE);
        }
    }

    /** Removes the floating "Signed-out view" pill when leaving the signed-out Post Detail screen. */
    static void detachBadge(View screenRoot) {
        if (screenRoot == null) return;
        Activity activity = findActivity(screenRoot.getContext());
        if (activity == null) return;
        ViewGroup content = activity.findViewById(android.R.id.content);
        if (content == null) return;
        View existing = content.findViewWithTag(BADGE_TAG);
        if (existing != null) {
            content.removeView(existing);
        }
        BADGE_VIEW.set(null);
    }

    static int statusBarHeight(Context ctx) {
        int id = ctx.getResources().getIdentifier("status_bar_height", "dimen", "android");
        return id != 0 ? ctx.getResources().getDimensionPixelSize(id) : ChatSearchUi.dp(ctx, 28);
    }

    static Activity findActivity(Context ctx) {
        while (ctx instanceof ContextWrapper) {
            if (ctx instanceof Activity) return (Activity) ctx;
            ctx = ((ContextWrapper) ctx).getBaseContext();
        }
        return null;
    }

    // --- Patch-replaced bridge stubs (wired by SignedOutPatch.kt / RecoveryPatch.kt) ---

    private static boolean isSessionLoggedOut(Object session) { throw new IllegalStateException(); }
    static boolean isLinkPromoted(Object link) { throw new IllegalStateException(); }
    static String linkId(Object link) { throw new IllegalStateException(); }
    private static String postVisitId(Object args) { throw new IllegalStateException(); }
    private static boolean postVisitBlocked(Object args) { throw new IllegalStateException(); }
    private static boolean linkPromoted(Object link) { throw new IllegalStateException(); }
    private static String openedLinkId(Object link) { throw new IllegalStateException(); }
    private static String mediaVisitId(Object params) { throw new IllegalStateException(); }
    private static boolean mediaVisitPromoted(Object params) { throw new IllegalStateException(); }
}
