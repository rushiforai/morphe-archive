# R8 rules shared by all extensions (applied in settings.gradle.kts).

-dontobfuscate
-dontoptimize
-keepattributes *

# Keep all Liquid Glass helper classes and members intact for bytecode patch hooks.
-keep class com.crunchyroll.player.presentation.controls.LiquidGlass** {
    *;
}

# Compile-only stubs & target app classes resolved at runtime inside Crunchyroll.
-dontwarn androidx.media3.**
-dontwarn jw.**
-dontwarn com.crunchyroll.**
-dontwarn com.ellation.**
-dontwarn kotlin.**
-dontwarn kotlinx.**
