# SPDX-License-Identifier: AGPL-3.0-or-later
# Patches call extension code from smali by name, so R8 must keep it all as written. The generated R class is unused.
-keep class !**.R, !**.R$*, app.edbfi.extension.** { *; }
-dontobfuscate
# Stub and library classes are compile-only: the app provides them at runtime.
-dontwarn com.android.volley.**
-dontwarn okhttp3.**
-dontwarn com.google.android.exoplayer2.**
-dontwarn com.google.android.gms.**
-dontwarn com.google.mlkit.**
-dontwarn com.laurencedawson.reddit_sync.**
-dontwarn com.andrewshu.android.reddit.**
-dontwarn com.bluelinelabs.logansquare.**
# rif's Glide, whose r6 and s6 packages R8 named.
-dontwarn com.bumptech.glide.**
-dontwarn r6.**
-dontwarn s6.**
