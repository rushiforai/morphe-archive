# Shared R8 configuration for all Morphe extension modules.
-dontobfuscate
-dontoptimize
-keepattributes *
-keep class app.morphe.** {
  *;
}

# Stick War: Legacy recreates PairIP callback holders that the patched application
# resolves by name with Class.getDeclaredMethod(). Keep their exact names and bodies.
-keep class androidx.test.core.app.InstrumentationActivityInvoker$*$c20200603** { *; }
-keep class com.discord.socialsdk.AuthenticationActivity$c20200603** { *; }
-keep class com.google.android.gms.nearby.exposurenotification.WakeUpService$c20200603** { *; }
-keep class com.google.android.play.core.assetpacks.AssetPackExtractionService$c20200603** { *; }
-keep class com.unity3d.player.UnityPlayerActivity$c20200603** { *; }

# The callback holders reference the application's own activity/service classes in
# their method descriptors. Those classes are provided by the target APK and are
# intentionally absent from the extension's compile classpath and R8 inputs.
-dontwarn androidx.test.core.app.InstrumentationActivityInvoker$*
-dontwarn com.discord.socialsdk.AuthenticationActivity
-dontwarn com.google.android.gms.nearby.exposurenotification.WakeUpService
-dontwarn com.google.android.play.core.assetpacks.AssetPackExtractionService
-dontwarn com.unity3d.player.UnityPlayerActivity

# Days Bygone recreates PairIP callback holders from the app's encrypted startup asset.
-keep class com.facebook.CustomTabActivity$c20200603** { *; }
-keep class com.facebook.FacebookContentProvider$c20200603** { *; }
-keep class com.google.android.gms.auth.api.signin.RevocationBoundService$c20200603** { *; }
-keep class com.unity3d.player.UnityPlayerActivity$c20200603** { *; }

-dontwarn com.facebook.CustomTabActivity
-dontwarn com.facebook.CustomTabMainActivity
-dontwarn com.facebook.FacebookContentProvider
-dontwarn com.google.android.gms.auth.api.signin.RevocationBoundService
