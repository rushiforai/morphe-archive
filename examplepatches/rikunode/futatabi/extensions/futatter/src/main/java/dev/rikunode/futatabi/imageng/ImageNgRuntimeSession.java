package dev.rikunode.futatabi.imageng;

import android.content.Context;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;

/** A process-local snapshot of the current catalog. Call on the serialized IO worker.
 * The caller supplies observed board/number/variant keys, never inferred image identities.
 * The publisher may only send transient decision rows to the guarded native transport.
 */
public final class ImageNgRuntimeSession {
    public interface Publisher { boolean publish(byte[] rows); }
    private final Context context;
    private final Publisher publisher;
    private ImageNgCatalogIndex index = new ImageNgCatalogIndex();

    public ImageNgRuntimeSession(Context context, Publisher publisher) {
        this.context = Objects.requireNonNull(context).getApplicationContext();
        this.publisher = Objects.requireNonNull(publisher);
    }

    /** Replace the snapshot rather than carrying stale decisions between catalogs.
     * Missing/changed cache data is not a match. The 2048-entry limit is shared with AOT.
     */
    public synchronized int replaceSnapshot(Collection<ImageNgCatalogIndex.Key> observed) {
        ImageNgCatalogIndex next = new ImageNgCatalogIndex();
        java.util.Map<String,Long> epochs = new java.util.HashMap<>();
        LinkedHashSet<ImageNgCatalogIndex.Key> keys = new LinkedHashSet<>();
        for (ImageNgCatalogIndex.Key key : observed) {
            if (key != null) keys.add(key);
            if (keys.size() == 2048) break;
        }
        int decoded = 0;
        java.util.Map<ImageNgCatalogIndex.Key,ImageNgFeatures> features=ImageNgCacheLookup.extractBatch(context,keys);
        for (ImageNgCatalogIndex.Key key : keys) {
            Long epoch = epochs.get(key.board);
            if (epoch == null) {
                epoch = next.begin(key.board);
                epochs.put(key.board, epoch);
            }
            ImageNgFeatures feature = features.get(key);
            if (feature != null && next.observe(epoch, key, feature)) decoded++;
        }
        index = next;
        return decoded;
    }

    public synchronized ImageNgFeatures feature(ImageNgCatalogIndex.Key key) {
        return index.get(key);
    }
    public synchronized List<ImageNgFeatures> candidates(String board, ImageNgCatalogIndex.Variant variant) {
        return index.candidates(board, variant);
    }

    /** A fresh rules read after registration, disable or removal; no permanent hidden-thread writes. */
    public synchronized boolean publishRules() throws Exception {
        return publishRules(ImageNgStore.open(context).list());
    }
    synchronized boolean publishRules(List<ImageNgStore.Rule> rules) {
        byte[] rows = index.decisionRows(rules);
        if (publisher.publish(rows)) return true;
        // A failed update must attempt to remove a stale previously published table.
        publisher.publish(new byte[0]);
        return false;
    }

    public synchronized boolean clear() {
        index = new ImageNgCatalogIndex();
        return publisher.publish(new byte[0]);
    }
}
