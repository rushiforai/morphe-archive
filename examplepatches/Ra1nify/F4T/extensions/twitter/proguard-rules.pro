# R8 rules for the Twitter (Harpy) extension.
#
# Optimization must stay OFF: R8 method outlining generates synthetic helper classes
# (e.g. La.a(...) called from HarpyActivity.buildTab) that the patcher-side dex rewrite
# drops, crashing the patched app on launch with NoSuchMethodError. The extension is
# small; unoptimized dex is patcher-safe.

-dontoptimize
#
# The extension is not referenced from inside its own module: the patched host calls its
# entry points through injected invoke-statics, so R8 sees no usage and would strip
# everything without these rules. Entry points are also called by descriptor from the
# patches, so keep the exact class and method names. Activities are instantiated by the
# framework from the patched manifest, which R8 cannot see at extension build time.

-keep class app.ra1nify.f4t.extension.twitter.** { *; }

-keep class app.ra1nify.f4t.extension.twitter.HarpyEntry {
    public static void onSuccess(java.lang.Object, java.lang.Object, java.lang.Object, boolean, boolean);
    public static void captureHost(java.lang.Object);
    public static void onMainCreate(java.lang.Object);
}

-keep class app.ra1nify.f4t.extension.twitter.HarpyActivity {
    public HarpyActivity();
}

-keep class app.ra1nify.f4t.extension.twitter.MediaViewerActivity {
    public MediaViewerActivity();
}

-keep class app.ra1nify.f4t.extension.twitter.TweetCardView {
    public TweetCardView(android.content.Context, app.ra1nify.f4t.extension.twitter.HarpyTheme, app.ra1nify.f4t.extension.twitter.TweetCardView$Listener);
}
