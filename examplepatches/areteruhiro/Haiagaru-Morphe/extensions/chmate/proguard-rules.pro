# MPEs are minified independently; their private class names must not overlap.
-repackageclasses app.morphe.extension.isolated

# Bytecode transport hooks use exact owners, independent of R8's generated names.
-keepnames class androidx.media3.datasource.DefaultHttpDataSource
-keepnames class okhttp3.HttpUrl$Builder

# Rebased to ChMate's own Fragment class after compilation; keep the patch anchors intact.
-keep class app.morphe.extension.chmate.NativeBoardId { public static java.lang.String decodeAscii(java.lang.String); }
-keep class app.morphe.extension.chmate.StartupPreferences { public static void preload(android.content.Context); }
-keep class app.morphe.extension.chmate.NativeToolFragment { *; }
-keep class app.morphe.extension.chmate.NativeToolTabs { *; }
-keep class app.morphe.extension.chmate.NativeThemeColors { *; }
-keep class app.morphe.extension.chmate.NativeSettingsStars { *; }
-keep class app.morphe.extension.chmate.ThreadScopedNg { *; }
-keep class app.morphe.extension.chmate.EdgeArchiveLocalSearch { *; }
-keep class app.morphe.extension.chmate.BackgroundPostingUi { *; }
-keep class app.morphe.extension.chmate.GestureGuide { *; }
-keep class app.morphe.extension.chmate.RepeatPostNotice { public static boolean hide(); }

# Coroutines' Android fast loader instantiates this factory by class-name string.
# Preserve its constructor while keeping the library isolated from ChMate's copy.
-keep,allowobfuscation class kotlinx.coroutines.android.AndroidDispatcherFactory { *; }
-adaptclassstrings kotlinx.coroutines.internal.FastServiceLoader

# Go mobile binds JNI symbols to these exact class/method names.
-keep class go.** { *; }
-keep class app.morphe.extension.chmate.vpn.nativecore.** { *; }
-keep class ai.onnxruntime.** { *; }
-keep class app.morphe.extension.chmate.DonguriLifecycleRefresh { public static boolean defer(java.lang.Object); }

-keep class app.morphe.extension.chmate.Sync2chHistory { public static void write(java.io.Writer); public static void receive(java.io.File); }
-keep class app.morphe.extension.chmate.Sync2chBoards { public static boolean allowsIncoming(java.lang.String); public static void filterFavorites(java.util.ArrayList); }
-keep class app.morphe.extension.chmate.LegacyPostHistoryRetention { public static void trimSent(java.util.ArrayList, int); }
-keep class app.morphe.extension.chmate.ThreadTextSizeLimit { public static float maximum(float); public static int progressMaximum(int); }
-keep class app.morphe.extension.chmate.ToolbarIcons { public static android.graphics.drawable.Drawable replaceNative(int, android.graphics.drawable.Drawable); }
-keep class app.morphe.extension.chmate.BakusaiThreadFetchService { *; }

# Realm reads only imported backup copies; JNI requires the original binding shape.
-keep class io.realm.internal.** { *; }
-keep class io.realm.log.** { *; }
