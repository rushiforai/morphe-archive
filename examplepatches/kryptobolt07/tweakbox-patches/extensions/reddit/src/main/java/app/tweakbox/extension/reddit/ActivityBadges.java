package app.tweakbox.extension.reddit;

import android.content.Context;
import android.content.res.Resources;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Tracks recovered/hidden item states by fullname ({@code t3_...} / {@code t1_...}) so native Reddit post card
 * {@code CreditBar} headers and profile comment metadata rows render a consistent right-aligned native icon
 * ({@code icon_hide}, {@code icon_archive}, {@code icon_remove}, {@code icon_delete}) with zero text prefixes.
 */
public final class ActivityBadges {
    enum Kind { HIDDEN, ARCHIVE, REMOVED, DELETED }

    private static final int MAX_ENTRIES = 2400;
    private static final Pattern FULLNAME = Pattern.compile("t[13]_[a-z0-9]{1,13}");
    private static final Map<String, Kind> BADGES = new ConcurrentHashMap<>();
    private static final ThreadLocal<String> COMMENT_ID = new ThreadLocal<>();
    private static final ThreadLocal<String> POST_ID = new ThreadLocal<>();

    private ActivityBadges() {}

    static void clear() {
        BADGES.clear();
    }

    static void mark(String fullname, Kind kind) {
        if (fullname == null || kind == null) return;
        if (BADGES.size() >= MAX_ENTRIES && !BADGES.containsKey(fullname)) BADGES.clear();
        BADGES.put(fullname, kind);
    }

    public static boolean readOnlyVote(String id) {
        if (id == null || BADGES.isEmpty()) return false;
        try {
            Kind kind = ofIdentifier(id);
            if (kind == null && !id.startsWith("t3_")) kind = of("t3_" + id);
            return archived(kind) && ExtraFeatures.archive();
        } catch (RuntimeException error) {
            android.util.Log.w("Tweakbox", "Could not check archived vote state");
            return false;
        }
    }

    static boolean archived(Kind kind) { return kind != null && kind != Kind.HIDDEN; }

    static Kind of(String fullname) {
        return fullname == null ? null : BADGES.get(fullname);
    }

    static Kind ofIdentifier(Object id) {
        if (id == null) return null;
        String text = id.toString();
        Kind direct = BADGES.get(text);
        if (direct != null) return direct;
        Matcher matcher = FULLNAME.matcher(text);
        return matcher.find() ? BADGES.get(matcher.group()) : null;
    }

    /** Creates a native Reddit Compose IconSpec for a drawable resource name (e.g. for Feed Options rows). */
    static Object iconSpec(int dp, String drawableName) {
        try {
            int resId = drawableId(drawableName);
            return resId == 0 ? null : newIconSpec(packSize(dp), resId);
        } catch (RuntimeException | LinkageError ignored) {
            return null;
        }
    }

    // ---- Reddit's own card header indicators ----

    private static volatile Class<? extends Enum> actionIndicator;

    /**
     * Called by the patch as Reddit builds a feed card's header: adds Reddit's own archived or removed indicator for
     * a recovered post, which Reddit then draws beside the timestamp like its pinned and locked markers.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void indicators(String linkId, java.util.List actions) {
        Kind kind = ofIdentifier(linkId);
        if (kind == null || kind == Kind.HIDDEN || actions == null) return;
        try {
            Class<? extends Enum> type = actionIndicator;
            if (type == null) {
                type = (Class<? extends Enum>) Class.forName("com.reddit.feeds.model.PostMetadataModActionIndicator");
                actionIndicator = type;
            }
            Object value = Enum.valueOf(type, kind == Kind.ARCHIVE ? "ARCHIVED" : "REMOVED");
            if (!actions.contains(value)) actions.add(value);
        } catch (RuntimeException | ClassNotFoundException | LinkageError ignored) {
            // Leave Reddit's header as it is.
        }
    }

    // ---- Native Post CreditBar trailing-right icon hook (Credit Bar Row) ----

    /** Patch-replaced bridge reading postId from the feed CreditBar wrapper holder. */
    public static void enterPost(Object wrapperHolder) {}

    public static void setPostId(Object postId, Enum<?> feed) {
        if (feed == null || !("SUBMITTED_POSTS".equals(feed.name()) || "SEARCH".equals(feed.name()))) {
            POST_ID.remove();
            return;
        }
        POST_ID.set(postId instanceof String ? (String) postId : null);
    }

    public static void exitPost() {
        POST_ID.remove();
    }

    /** Draws a consistent trailing-right 14dp native icon inside CreditBar Row (just before overflow or flush right). */
    public static void renderPostBadge(Object composer) {
        String id = POST_ID.get();
        if (id == null || composer == null) return;
        Kind kind = ofIdentifier(id);
        // Archived and removed posts are marked by Reddit's own header indicator (see indicators).
        if (kind != Kind.HIDDEN) return;
        try {
            int resId = drawableId(drawableFor(kind));
            if (resId == 0) return;
            renderTrailingPostIcon(packSize(14), resId, RecoveryInterceptor.label(labelFor(kind)), composer);
        } catch (RuntimeException | LinkageError ignored) {
            // Never disrupt post card composition if a theme/icon resource is missing.
        }
    }

    // ---- Native Profile Comment trailing-right icon hook (saved_comment_metadata_row) ----

    /** Patch-replaced bridge reading commentId from the saved_comment_section holder. */
    public static void enterComment(Object sectionHolder) {}

    public static void setCommentId(Object commentId) {
        COMMENT_ID.set(commentId instanceof String ? (String) commentId : null);
    }

    public static void exitComment() {
        COMMENT_ID.remove();
    }

    /** Draws a consistent right-aligned 14dp native icon pushed to the trailing edge of saved_comment_metadata_row. */
    public static void renderCommentBadge(Object composer, long tint, Object modifier) {
        String id = COMMENT_ID.get();
        if (id == null || composer == null || modifier == null) return;
        Kind kind = BADGES.get(id);
        if (kind == null) return;
        try {
            int resId = drawableId(drawableFor(kind));
            if (resId == 0) return;
            renderRightAlignedCommentIcon(packSize(14), resId, RecoveryInterceptor.label(labelFor(kind)),
                    tint, modifier, composer);
        } catch (RuntimeException | LinkageError ignored) {
            // Never disrupt comment list composition if a theme/icon resource is missing.
        }
    }

    private static String drawableFor(Kind kind) {
        switch (kind) {
            case HIDDEN: return "icon_hide";
            case REMOVED: return "icon_remove";
            case DELETED: return "icon_delete";
            default: return "icon_archive";
        }
    }

    private static String labelFor(Kind kind) {
        switch (kind) {
            case HIDDEN: return "hidden";
            case REMOVED:
            case DELETED: return "removed";
            default: return "recovered_marker";
        }
    }

    private static long packSize(int dp) {
        return (((long) dp) << 32) | (dp & 0xffffffffL);
    }

    private static int drawableId(String name) {
        Context context = SignedOutSession.appContext();
        if (context == null) return 0;
        Resources res = context.getResources();
        return res.getIdentifier(name, "drawable", context.getPackageName());
    }

    // ---- Patch-replaced bridges (RecoveryBadges.kt) --------------------------------------------

    private static Object newIconSpec(long packedSizeDp, int drawableResId) { return null; }

    private static void renderTrailingPostIcon(long packedSizeDp, int drawableResId, String description,
                                               Object composer) {}

    private static void renderRightAlignedCommentIcon(long packedSizeDp, int drawableResId, String description,
                                                      long tint, Object modifier, Object composer) {}
}
