package app.morphe.extension.tiktok.feedfilter;

import com.ss.android.ugc.aweme.feed.model.FeedItemList;
import com.ss.android.ugc.aweme.follow.presenter.FollowFeedList;
import java.util.ArrayList;
import java.util.List;

/** Commit a filter result without clearing a fixed-size or unmodifiable host collection. */
final class FeedBatches {
    private FeedBatches() {}

    @SuppressWarnings({"unchecked", "rawtypes"})
    static List commit(Object batch, List source, List kept) {
        // Keep existing references alive for the mutable batches used by the normal feed.
        // Unknown implementations can reject either clear() or addAll(), even after a clear.
        if (source.getClass() == ArrayList.class) {
            source.clear();
            source.addAll(kept);
            return source;
        }
        // The getter hook runs before the field load, so its very first call sees the copy.
        if (batch instanceof FeedItemList) {
            FeedItemList feed = (FeedItemList) batch;
            if (feed.items != source) return null;
            feed.items = kept;
            return kept;
        }
        return batch instanceof FollowFeedList
                && FollowingModels.replace((FollowFeedList) batch, source, kept) ? kept : null;
    }
}
