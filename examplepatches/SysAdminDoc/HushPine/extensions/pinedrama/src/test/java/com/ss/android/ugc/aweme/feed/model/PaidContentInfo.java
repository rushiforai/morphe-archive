/*
 * Copyright 2026 HushPine contributors
 * https://github.com/SysAdminDoc/HushPine
 */
package com.ss.android.ugc.aweme.feed.model;

/**
 * Stand-in for PineDrama's paid details on a post, with the three getters its own lock check reads
 * (PaidContentFeedService.isPaidContentLockVideo on 48.3.4). GridPickHookFixturesTest holds the
 * names to every declared build.
 */
public final class PaidContentInfo {
    public boolean purchased;
    public boolean intro;
    public boolean limitedFree;

    public boolean isVideoPurchased() {
        return purchased;
    }

    public boolean isPaidCollectionIntro() {
        return intro;
    }

    public boolean isLimitedFreeShortDrama() {
        return limitedFree;
    }
}
