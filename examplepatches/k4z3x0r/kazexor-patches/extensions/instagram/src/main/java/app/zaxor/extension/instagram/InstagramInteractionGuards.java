package app.zaxor.extension.instagram;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.DialogInterface;
import android.os.Looper;
import android.view.View;

import java.util.WeakHashMap;

/**
 * Bilingual VI/EN confirmation guards for accidental Likes (Feed, Reels, Comments),
 * Follows (with automatic skip of Instagram's redundant follow-review sheet), and Calls.
 *
 * Safety guarantees:
 * - Zero Activity leaks & zero WindowLeaked: tracks active dialogs weakly per Activity and
 *   dismisses cleanly from InstagramRuntime.onActivityDestroyed().
 * - Main-thread re-entrancy replay flags guarantee zero infinite recursion and always fail open
 *   if no valid host Activity exists.
 */
public final class InstagramInteractionGuards {
    private static final int USERNAME_HASH = "username".hashCode();

    private static final WeakHashMap<Activity, AlertDialog> ACTIVE_CONFIRM_DIALOGS = new WeakHashMap<>();

    private static final ThreadLocal<Boolean> REPLAYING_FEED_LIKE = new ThreadLocal<>();
    private static final ThreadLocal<Boolean> REPLAYING_REEL_LIKE = new ThreadLocal<>();
    private static final ThreadLocal<Boolean> REPLAYING_COMMENT_LIKE = new ThreadLocal<>();
    private static final ThreadLocal<Boolean> REPLAYING_FOLLOW = new ThreadLocal<>();
    private static final ThreadLocal<Boolean> SKIPPING_FOLLOW_REVIEW = new ThreadLocal<>();
    private static final ThreadLocal<Boolean> REPLAYING_CALL = new ThreadLocal<>();
    private static volatile long lastConfirmedFollowElapsedMs = 0L;

    private static boolean isFlagSet(ThreadLocal<Boolean> tl) {
        return Boolean.TRUE.equals(tl.get());
    }

    private static long nowElapsed() {
        try {
            return android.os.SystemClock.elapsedRealtime();
        } catch (Throwable ignored) {
            return System.currentTimeMillis();
        }
    }

    private InstagramInteractionGuards() {
    }

    public static void dismissForActivity(Activity activity) {
        if (activity == null) {
            return;
        }
        AlertDialog dlg;
        synchronized (ACTIVE_CONFIRM_DIALOGS) {
            dlg = ACTIVE_CONFIRM_DIALOGS.remove(activity);
        }
        if (dlg != null) {
            try {
                if (dlg.isShowing()) {
                    dlg.dismiss();
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private static boolean isMainThread() {
        try {
            return Looper.myLooper() == Looper.getMainLooper();
        } catch (Throwable ignored) {
            return true;
        }
    }

    private static Activity resolveActivity(Context ctx) {
        Context cur = ctx;
        int depth = 0;
        while (cur instanceof ContextWrapper && depth++ < 12) {
            if (cur instanceof Activity) {
                Activity act = (Activity) cur;
                return (!act.isFinishing() && !act.isDestroyed()) ? act : null;
            }
            cur = ((ContextWrapper) cur).getBaseContext();
        }
        if (cur instanceof Activity) {
            Activity act = (Activity) cur;
            return (!act.isFinishing() && !act.isDestroyed()) ? act : null;
        }
        return InstagramRuntime.getCurrentResumedActivity();
    }

    private static boolean showConfirm(final Activity activity, String title, String message, final Runnable onConfirm) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || !isMainThread()) {
            return false;
        }
        synchronized (ACTIVE_CONFIRM_DIALOGS) {
            AlertDialog prev = ACTIVE_CONFIRM_DIALOGS.get(activity);
            if (prev != null && prev.isShowing()) {
                return true;
            }
        }
        try {
            final AlertDialog dlg = new AlertDialog.Builder(activity, android.R.style.Theme_Material_Dialog_Alert)
                    .setTitle(title)
                    .setMessage(message)
                    .setPositiveButton(InstagramI18n.t("Tiếp tục", "Continue"), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface d, int which) {
                            synchronized (ACTIVE_CONFIRM_DIALOGS) {
                                ACTIVE_CONFIRM_DIALOGS.remove(activity);
                            }
                            if (!activity.isFinishing() && !activity.isDestroyed()) {
                                onConfirm.run();
                            }
                        }
                    })
                    .setNegativeButton(InstagramI18n.t("Hủy", "Cancel"), null)
                    .create();
            dlg.setOnDismissListener(new DialogInterface.OnDismissListener() {
                @Override
                public void onDismiss(DialogInterface d) {
                    synchronized (ACTIVE_CONFIRM_DIALOGS) {
                        if (ACTIVE_CONFIRM_DIALOGS.get(activity) == dlg) {
                            ACTIVE_CONFIRM_DIALOGS.remove(activity);
                        }
                    }
                }
            });
            synchronized (ACTIVE_CONFIRM_DIALOGS) {
                ACTIVE_CONFIRM_DIALOGS.put(activity, dlg);
            }
            if (dlg.getWindow() != null) {
                InstagramRuntime.applySecureFlagPolicy(dlg.getWindow());
            }
            dlg.show();
            return true;
        } catch (Throwable t) {
            synchronized (ACTIVE_CONFIRM_DIALOGS) {
                ACTIVE_CONFIRM_DIALOGS.remove(activity);
            }
            InstagramLogger.error("ConfirmDialog show failed", t);
            return false;
        }
    }

    // ── 1. Confirm Before Like (Feed / Reels / Comments) ──────────────────────

    public static Context contextOfFeedLike(Object handler) {
        return null; // Filled by patch
    }

    public static void replayFeedLike(Object handler, Object media, Object a2, String a3, Object fn, int a5) {
        // Filled by patch
    }

    public static boolean holdFeedLike(
            final Object handler, final Object media, final Object a2, final String a3, final Object fn, final int a5
    ) {
        if (isFlagSet(REPLAYING_FEED_LIKE) || !InstagramSettings.isActive(InstagramPatchFeature.CONFIRM_BEFORE_LIKE)) {
            return false;
        }
        Context ctx;
        try {
            ctx = contextOfFeedLike(handler);
        } catch (Throwable t) {
            InstagramLogger.error("contextOfFeedLike failed", t);
            return false;
        }
        Activity act = resolveActivity(ctx);
        return showConfirm(
                act,
                InstagramI18n.t("Xác nhận thả tim", "Confirm Like"),
                InstagramI18n.t("Bạn có muốn thích hoặc bỏ thích bài viết này không?", "Like or unlike this post?"),
                new Runnable() {
                    @Override
                    public void run() {
                        REPLAYING_FEED_LIKE.set(Boolean.TRUE);
                        try {
                            replayFeedLike(handler, media, a2, a3, fn, a5);
                        } catch (Throwable t) {
                            InstagramLogger.error("replayFeedLike failed", t);
                        } finally {
                            REPLAYING_FEED_LIKE.remove();
                        }
                    }
                }
        );
    }

    public static void replayReelLike(
            Object handler, Object view, Object a2, Object a3, Object a4,
            String s5, String s6, String s7, String s8, Object fn9, boolean b10, boolean b11
    ) {
        // Filled by patch
    }

    public static boolean holdReelLike(
            final Object handler, final Object view, final Object a2, final Object a3, final Object a4,
            final String s5, final String s6, final String s7, final String s8,
            final Object fn9, final boolean b10, final boolean b11
    ) {
        if (isFlagSet(REPLAYING_REEL_LIKE) || !InstagramSettings.isActive(InstagramPatchFeature.CONFIRM_BEFORE_LIKE)) {
            return false;
        }
        Context ctx = view instanceof View ? ((View) view).getContext() : null;
        Activity act = resolveActivity(ctx);
        return showConfirm(
                act,
                InstagramI18n.t("Xác nhận thả tim", "Confirm Like"),
                InstagramI18n.t("Bạn có muốn thích hoặc bỏ thích Thước phim này không?", "Like or unlike this Reel?"),
                new Runnable() {
                    @Override
                    public void run() {
                        REPLAYING_REEL_LIKE.set(Boolean.TRUE);
                        try {
                            replayReelLike(handler, view, a2, a3, a4, s5, s6, s7, s8, fn9, b10, b11);
                        } catch (Throwable t) {
                            InstagramLogger.error("replayReelLike failed", t);
                        } finally {
                            REPLAYING_REEL_LIKE.remove();
                        }
                    }
                }
        );
    }

    public static void replayCommentLike(Object handler, Object comment, Boolean fromButton, String s3, String s4) {
        // Filled by patch
    }

    public static boolean holdCommentLike(
            final Object handler, final Object comment, final Boolean fromButton, final String s3, final String s4
    ) {
        if (Boolean.FALSE.equals(fromButton)
                && InstagramWaveTSupersetHelpers.shouldBlockSecondaryDoubleTap("comment")) {
            return true;
        }
        if (isFlagSet(REPLAYING_COMMENT_LIKE) || !InstagramSettings.isActive(InstagramPatchFeature.CONFIRM_BEFORE_LIKE)) {
            return false;
        }
        if (Boolean.FALSE.equals(fromButton)) {
            return false;
        }
        Activity act = InstagramRuntime.getCurrentResumedActivity();
        return showConfirm(
                act,
                InstagramI18n.t("Xác nhận thả tim", "Confirm Like"),
                InstagramI18n.t("Bạn có muốn thích hoặc bỏ thích bình luận này không?", "Like or unlike this comment?"),
                new Runnable() {
                    @Override
                    public void run() {
                        REPLAYING_COMMENT_LIKE.set(Boolean.TRUE);
                        try {
                            replayCommentLike(handler, comment, fromButton, s3, s4);
                        } catch (Throwable t) {
                            InstagramLogger.error("replayCommentLike failed", t);
                        } finally {
                            REPLAYING_COMMENT_LIKE.remove();
                        }
                    }
                }
        );
    }

    // ── 2. Confirm Before Follow & Skip Redundant Review Sheet ────────────────

    public static View viewOfFollow(Object helper) {
        return null; // Filled by patch
    }

    public static Object statusOfFollow(Object helper, Object session, Object user) {
        return null; // Filled by patch
    }

    public static String usernameOfFollow(Object user, int keyHash) {
        return null; // Filled by patch
    }

    public static void replayFollow(
            Object helper, Object p1, Object session, Object media, Object p4,
            Object searchCtx, Object p6, Object user, Double d8, String s9
    ) {
        // Filled by patch
    }

    public static boolean isNotFollowingStatus(Object status) {
        return status != null && "FollowStatusNotFollowing".equals(status.toString());
    }

    public static boolean holdFollow(
            final Object helper, final Object p1, final Object session, final Object media, final Object p4,
            final Object searchCtx, final Object p6, final Object user, final Double d8, final String s9
    ) {
        if (isFlagSet(REPLAYING_FOLLOW) || !InstagramSettings.isActive(InstagramPatchFeature.CONFIRM_BEFORE_FOLLOW)) {
            return false;
        }
        Object currentStatus;
        View v;
        String uname;
        try {
            currentStatus = statusOfFollow(helper, session, user);
            if (!isNotFollowingStatus(currentStatus)) {
                // Only confirm new follows; let Unfollow/Cancel pass straight through
                return false;
            }
            v = viewOfFollow(helper);
            uname = usernameOfFollow(user, USERNAME_HASH);
        } catch (Throwable t) {
            InstagramLogger.error("holdFollow probe failed", t);
            return false;
        }
        Activity act = resolveActivity(v != null ? v.getContext() : null);
        String msg = (uname != null && !uname.isEmpty())
                ? InstagramI18n.t("Bạn có chắc muốn theo dõi @" + uname + "?", "Follow @" + uname + "?")
                : InstagramI18n.t("Bạn có chắc muốn theo dõi tài khoản này?", "Follow this account?");
        return showConfirm(
                act,
                InstagramI18n.t("Xác nhận theo dõi", "Confirm Follow"),
                msg,
                new Runnable() {
                    @Override
                    public void run() {
                        try {
                            // Re-check status to prevent accidental unfollow if state changed while dialog was open
                            if (!isNotFollowingStatus(statusOfFollow(helper, session, user))) {
                                return;
                            }
                        } catch (Throwable t) {
                            InstagramLogger.error("holdFollow recheck failed", t);
                            return;
                        }
                        lastConfirmedFollowElapsedMs = nowElapsed();
                        REPLAYING_FOLLOW.set(Boolean.TRUE);
                        try {
                            replayFollow(helper, p1, session, media, p4, searchCtx, p6, user, d8, s9);
                        } catch (Throwable t) {
                            InstagramLogger.error("replayFollow failed", t);
                        } finally {
                            REPLAYING_FOLLOW.remove();
                        }
                    }
                }
        );
    }

    public static boolean skipFollowReviewSheet(Object followOnClickListener) {
        if (isFlagSet(SKIPPING_FOLLOW_REVIEW) || !isMainThread()
                || !InstagramSettings.isActive(InstagramPatchFeature.CONFIRM_BEFORE_FOLLOW)) {
            return false;
        }
        // Only skip a redundant review sheet within 1500ms of an explicit Confirm Follow tap so anti-scam warnings elsewhere stay intact
        long elapsed = nowElapsed() - lastConfirmedFollowElapsedMs;
        if (lastConfirmedFollowElapsedMs <= 0L || elapsed < 0L || elapsed > 1500L) {
            return false;
        }
        if (!(followOnClickListener instanceof DialogInterface.OnClickListener)) {
            return false;
        }
        lastConfirmedFollowElapsedMs = 0L;
        SKIPPING_FOLLOW_REVIEW.set(Boolean.TRUE);
        try {
            ((DialogInterface.OnClickListener) followOnClickListener).onClick(null, DialogInterface.BUTTON_POSITIVE);
            return true;
        } catch (Throwable t) {
            InstagramLogger.error("skipFollowReviewSheet failed", t);
            return false;
        } finally {
            SKIPPING_FOLLOW_REVIEW.remove();
        }
    }

    // ── 3. Confirm Before Voice/Video Call ────────────────────────────────────

    public static Context contextOfCall(Object starter) {
        return null; // Filled by patch
    }

    public static void replayCall(Object starter, Object p1, Object p2, Object cowatch, boolean isVideo) {
        // Filled by patch
    }

    public static boolean holdCall(
            final Object starter, final Object p1, final Object p2, final Object cowatch, final boolean isVideo
    ) {
        if (isFlagSet(REPLAYING_CALL) || !InstagramSettings.isActive(InstagramPatchFeature.CONFIRM_BEFORE_CALL)) {
            return false;
        }
        Context ctx;
        try {
            ctx = contextOfCall(starter);
        } catch (Throwable t) {
            InstagramLogger.error("contextOfCall failed", t);
            return false;
        }
        Activity act = resolveActivity(ctx);
        String msg = isVideo
                ? InstagramI18n.t("Bạn có muốn bắt đầu cuộc gọi video không?", "Start a video call?")
                : InstagramI18n.t("Bạn có muốn bắt đầu cuộc gọi thoại không?", "Start a voice call?");
        return showConfirm(
                act,
                InstagramI18n.t("Xác nhận gọi điện", "Confirm Call"),
                msg,
                new Runnable() {
                    @Override
                    public void run() {
                        REPLAYING_CALL.set(Boolean.TRUE);
                        try {
                            replayCall(starter, p1, p2, cowatch, isVideo);
                        } catch (Throwable t) {
                            InstagramLogger.error("replayCall failed", t);
                        } finally {
                            REPLAYING_CALL.remove();
                        }
                    }
                }
        );
    }
}
