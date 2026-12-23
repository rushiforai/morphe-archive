package app.ra1nify.f4t.extension.twitter;

import android.util.Log;

/**
 * Optimistic like/retweet/bookmark dispatch through the stock backend,
 * with rollback of the local model when the server rejects the action.
 */
final class PostActions {

    private static final String TAG = "F4THarpy";
    private static final int SEQ_CACHE_LIMIT = 512;
    private static final java.util.Map<String, java.util.concurrent.atomic.AtomicLong> ACTION_SEQ =
            new java.util.LinkedHashMap<String, java.util.concurrent.atomic.AtomicLong>(
                    16, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(
                        java.util.Map.Entry<String, java.util.concurrent.atomic.AtomicLong> eldest) {
                    return size() > SEQ_CACHE_LIMIT;
                }
            };

    private PostActions() {
    }

    private static java.util.concurrent.atomic.AtomicLong sequenceFor(String action, long tweetId) {
        String key = action + ":" + tweetId;
        synchronized (ACTION_SEQ) {
            java.util.concurrent.atomic.AtomicLong seq = ACTION_SEQ.get(key);
            if (seq == null) {
                seq = new java.util.concurrent.atomic.AtomicLong();
                ACTION_SEQ.put(key, seq);
            }
            return seq;
        }
    }

    public static boolean setLiked(TweetModel model, boolean liked) {
        return setLiked(model, liked, null);
    }

    /** Executes Like/Unlike via HarpyBackend and rolls back model + invokes onFailure on error. */
    public static boolean setLiked(TweetModel model, boolean liked, Runnable onFailure) {
        if (model == null) return false;
        return dispatchGraphqlAction(model, "like", liked, onFailure);
    }

    /** Executes a real server-side Retweet/UndoRetweet with explicit desired state. */
    public static boolean setRetweeted(TweetModel model, boolean retweeted) {
        return setRetweeted(model, retweeted, null);
    }

    /** Executes Retweet/UndoRetweet via HarpyBackend and rolls back model + invokes onFailure on error. */
    public static boolean setRetweeted(TweetModel model, boolean retweeted, Runnable onFailure) {
        if (model == null) return false;
        return dispatchGraphqlAction(model, "retweet", retweeted, onFailure);
    }

    /** Executes a real server-side Bookmark/RemoveFromBookmarks with explicit desired state. */
    public static boolean setBookmarked(TweetModel model, boolean bookmarked) {
        return setBookmarked(model, bookmarked, null);
    }

    /** Executes Bookmark toggle via HarpyBackend and rolls back model + invokes onFailure on error. */
    public static boolean setBookmarked(TweetModel model, boolean bookmarked, Runnable onFailure) {
        if (model == null) return false;
        return dispatchGraphqlAction(model, "bookmark", bookmarked, onFailure);
    }

    /** Backend mutation dispatch with optimistic rollback on failure. */
    private static boolean dispatchGraphqlAction(final TweetModel model,
                                                 final String action, final boolean active,
                                                 final Runnable onFailure) {
        if (model == null || model.tweetId <= 0) return false;
        if (!app.ra1nify.f4t.extension.twitter.backend.HarpyBackend.isInstalled()) return false;
        final java.util.concurrent.atomic.AtomicLong seq = sequenceFor(action, model.tweetId);
        final long token = seq.incrementAndGet();
        final Runnable fail = new Runnable() {
            @Override
            public void run() {
                if (seq.get() != token) return;
                rollbackOptimisticAction(model, action, active);
                if (onFailure != null) {
                    try {
                        onFailure.run();
                    } catch (Throwable ignored) {
                    }
                }
                final android.content.Context ctx = HarpyAccount.getAppContext();
                if (ctx == null) return;
                HarpyToast.show(ctx, HarpyI18n.t("action.failed", "action failed"));
            }
        };
        app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<Boolean> callback =
                new app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<Boolean>() {
                    @Override
                    public void onSuccess(Boolean ok) {
                        if (ok != null && ok.booleanValue()) return;
                        if (seq.get() != token) return;
                        Log.w(TAG, "post action failed action=" + action
                                + " id=" + model.tweetId);
                        new android.os.Handler(android.os.Looper.getMainLooper()).post(fail);
                    }

                    @Override
                    public void onError(app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Error err) {
                        if (seq.get() != token) return;
                        Log.w(TAG, "post action failed action=" + action
                                + " id=" + model.tweetId + " err=" + err);
                        android.content.Context ctx = HarpyAccount.getAppContext();
                        if (ctx != null && DurableActionsQueue.isRetryableError(err)) {
                            DurableActionsQueue.enqueue(
                                    ctx, action, String.valueOf(model.tweetId), active);
                            HarpyToast.show(ctx, HarpyI18n.t("offline.action_queued",
                                    "offline — action queued to retry"));
                            return;
                        }
                        new android.os.Handler(android.os.Looper.getMainLooper()).post(fail);
                    }
                };
        app.ra1nify.f4t.extension.twitter.backend.BackendServices.TweetService tweets =
                app.ra1nify.f4t.extension.twitter.backend.HarpyBackend.get().tweets();
        if ("like".equals(action)) {
            tweets.setLiked(model.tweetId, active, callback);
        } else if ("retweet".equals(action)) {
            tweets.setRetweeted(model.tweetId, active, callback);
        } else if ("bookmark".equals(action)) {
            tweets.setBookmarked(model.tweetId, active, callback);
        } else {
            return false;
        }
        Log.i(TAG, "post action queued action=" + action
                + " id=" + model.tweetId + " active=" + active);
        return true;
    }

    /** Reverts an optimistic TweetModel mutation when the server rejects it. */
    private static void rollbackOptimisticAction(TweetModel model, String action, boolean attempted) {
        if (model == null || action == null) return;
        if ("like".equals(action)) {
            if (model.liked == attempted) {
                model.liked = !attempted;
                if (model.likeCount >= 0) {
                    model.likeCount += model.liked ? 1 : -1;
                    if (model.likeCount < 0) model.likeCount = 0;
                }
            }
        } else if ("retweet".equals(action)) {
            if (model.retweeted == attempted) {
                model.retweeted = !attempted;
                if (model.retweetCount >= 0) {
                    model.retweetCount += model.retweeted ? 1 : -1;
                    if (model.retweetCount < 0) model.retweetCount = 0;
                }
            }
        } else if ("bookmark".equals(action)) {
            if (model.bookmarked == attempted) {
                model.bookmarked = !attempted;
            }
        }
    }
}
