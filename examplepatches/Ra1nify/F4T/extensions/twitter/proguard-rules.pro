# R8 rules for the Harpy extension.
# Keep optimization disabled for patcher dex compatibility.

-dontoptimize

# Keep extension classes and manifest-instantiated activities.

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
