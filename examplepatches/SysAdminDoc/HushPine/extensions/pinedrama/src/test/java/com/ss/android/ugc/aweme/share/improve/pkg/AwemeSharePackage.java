package com.ss.android.ugc.aweme.share.improve.pkg;

import com.ss.android.ugc.aweme.feed.model.Aweme;

/**
 * PineDrama 48.3.4's names: the post sits in LLILLL and the item type ("aweme", or "aweme_photo"
 * for a photo post) in BaseSharePackage.LL, so nothing here is named aweme or itemType. Never
 * shipped with the extension.
 */
public final class AwemeSharePackage {
    public String LL = "aweme";
    public Aweme LLILLL;

    public AwemeSharePackage(Aweme aweme) { this.LLILLL = aweme; }
}
