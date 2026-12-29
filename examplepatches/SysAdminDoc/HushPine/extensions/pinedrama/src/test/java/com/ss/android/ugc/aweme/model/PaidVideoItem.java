/*
 * Copyright 2026 HushPine contributors
 * https://github.com/SysAdminDoc/HushPine
 */
package com.ss.android.ugc.aweme.model;

import com.ss.android.ugc.aweme.feed.model.Aweme;

/**
 * Stand-in for PineDrama's episode model, the one a drama's detail page rows wrap (LX/0KRT on
 * 48.3.4 holds it in a field). The class and its two Aweme fields keep these names in the app's
 * dex, which GridPickHookFixturesTest holds to every declared build.
 */
public final class PaidVideoItem {
    public final Aweme aweme;
    public final Aweme fullAweme;

    public PaidVideoItem(Aweme aweme, Aweme fullAweme) {
        this.aweme = aweme;
        this.fullAweme = fullAweme;
    }
}
