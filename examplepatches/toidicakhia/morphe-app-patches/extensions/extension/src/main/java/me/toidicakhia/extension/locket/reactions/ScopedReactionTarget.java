package me.toidicakhia.extension.locket.reactions;

import java.util.Objects;

/** Identity supplied by the stock per-moment composer or History's captured model. */
public final class ScopedReactionTarget {
    public final String uid;
    public final String authorUid;
    public final String senderName;
    public final boolean isOwn;

    public ScopedReactionTarget(String uid, String authorUid, String senderName, boolean isOwn) {
        this.uid = requireId(uid, "uid");
        this.authorUid = requireId(authorUid, "authorUid");
        this.senderName = senderName == null ? "" : senderName.trim();
        this.isOwn = isOwn;
    }

    private static String requireId(String value, String name) {
        String id = value == null ? "" : value.trim();
        if (id.isEmpty()) {
            throw new IllegalArgumentException(name + " must be captured from Locket, not entered as a label");
        }
        return id;
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof ScopedReactionTarget)) {
            return false;
        }
        ScopedReactionTarget that = (ScopedReactionTarget) other;
        return isOwn == that.isOwn
                && uid.equals(that.uid)
                && authorUid.equals(that.authorUid)
                && senderName.equals(that.senderName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(uid, authorUid, senderName, isOwn);
    }
}
