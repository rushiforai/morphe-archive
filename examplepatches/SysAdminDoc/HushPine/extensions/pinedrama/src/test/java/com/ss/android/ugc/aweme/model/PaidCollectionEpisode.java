/*
 * Copyright 2026 HushPine contributors
 * https://github.com/SysAdminDoc/HushPine
 */
package com.ss.android.ugc.aweme.model;

/**
 * Stand-in for PineDrama's episode entry, the one a drama's numbered episode grid cell holds
 * (LX/0KJp on 48.3.4 keeps it in a field). The class and these fields keep their names in the
 * app's dex, which GridPickHookFixturesTest holds to every declared build.
 */
public final class PaidCollectionEpisode {
    public final int num;
    public final String vid;
    public final boolean isPaid;
    public final boolean hasPurchased;
    public final boolean isIntro;
    public final boolean isLimitedFree;

    public PaidCollectionEpisode(int num, String vid, boolean isPaid, boolean hasPurchased,
                                 boolean isIntro, boolean isLimitedFree) {
        this.num = num;
        this.vid = vid;
        this.isPaid = isPaid;
        this.hasPurchased = hasPurchased;
        this.isIntro = isIntro;
        this.isLimitedFree = isLimitedFree;
    }
}
