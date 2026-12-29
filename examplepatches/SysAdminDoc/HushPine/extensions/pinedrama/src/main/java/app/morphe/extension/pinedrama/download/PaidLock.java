/*
 * Copyright 2026 HushPine contributors
 * https://github.com/SysAdminDoc/HushPine
 */
package app.morphe.extension.pinedrama.download;

import app.morphe.extension.pinedrama.blockauthor.Reflect;

/**
 * Whether a post is a paid episode this account hasn't unlocked. Nothing HushPine saves may be one
 * (Discussion #12: no paid unlocks), so the grid picker gives such a post no circle, Pick all
 * passes it over, and it never reaches a save run.
 *
 * <p>It follows PineDrama's own check, PaidContentFeedService.isPaidContentLockVideo on 48.3.4,
 * which the episode lists draw their lock from: a paid post is open when the account bought the
 * episode or the series (isVideoPurchased covers both and a live subscription), when it is the
 * series intro, or while the drama is free for a limited time. It is stricter where PineDrama is
 * generous to playback: a preview of a paid episode stays locked, as does a paid post whose paid
 * details are missing. A build whose posts have no isPaidContent at all has no paid content to
 * lock, so posts there are left alone.
 */
final class PaidLock {
    private PaidLock() {
    }

    static boolean locked(Object post) {
        if (post == null || !isTrue(post, "isPaidContent")) return false;
        Object paid = Reflect.invoke(post, "getMPaidContentInfo");
        if (paid == null) return true;
        return !(isTrue(paid, "isVideoPurchased")
                || isTrue(paid, "isPaidCollectionIntro")
                || isTrue(paid, "isLimitedFreeShortDrama"));
    }

    private static boolean isTrue(Object target, String getter) {
        return Boolean.TRUE.equals(Reflect.invoke(target, getter));
    }
}
