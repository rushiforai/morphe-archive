# Derived from Morphe's Settings assistant: https://github.com/MorpheApp/morphe-patches/pull/5927
# Licensed under the GNU General Public License v3.0.
# Modified by lavin33, 2026-12-04.

-keepattributes *
-keep class app.morphe.extension.assistant.** { *; }
-keep class app.morphe.extension.youtube.settings.assistant.** { *; }
-keep class app.morphe.extension.music.settings.assistant.** { *; }

# The pinned native runtime binds methods, callbacks, config and result classes by name.
-keep class com.google.ai.edge.litertlm.** { *; }

# Preserve SDK reflection without keeping descriptors that can collide with the host APK.
-keep,allowobfuscation @com.google.android.apps.common.proguard.UsedBy* class * { <init>(); }
-keepclassmembers,allowobfuscation class * { @com.google.android.apps.common.proguard.UsedBy* *; }
-keep,allowobfuscation class * implements com.google.firebase.components.ComponentRegistrar
-keepclassmembers class * extends com.google.android.gms.internal.mlkit_genai_prompt.zzbes { <fields>; }
-keepclassmembers class * extends com.google.protobuf.GeneratedMessageLite { <fields>; }
-keepclassmembers class com.google.android.gms.common.api.internal.BasePendingResult {
    com.google.android.gms.common.api.internal.BasePendingResult$ReleasableResultGuardian mResultGuardian;
}
-keepclassmembers public class com.google.android.gms.common.internal.safeparcel.SafeParcelable {
    public static final *** NULL;
}
-keepclassmembers class * implements android.os.Parcelable {
    public static final *** CREATOR;
}

# Android coroutines use their fast loader; the extension has no META-INF/services resources.
-keep,allowobfuscation class kotlinx.coroutines.android.AndroidDispatcherFactory { public <init>(); }
-adaptclassstrings kotlinx.coroutines.internal.FastServiceLoader

-repackageclasses 'app.morphe.extension.assistant.lib'
-allowaccessmodification

# Optional SDK build annotations and the Android/JVM-specific paths from the vendor rules.
-dontwarn com.google.android.apps.common.proguard.**
-dontwarn com.google.android.gms.common.util.VisibleForTesting
-dontwarn com.google.auto.value.AutoValue
-dontwarn com.google.auto.value.AutoValue$Builder
-dontwarn com.google.errorprone.annotations.**
-dontwarn javax.annotation.**
-dontwarn libcore.io.Memory
-dontwarn org.checkerframework.**
-dontwarn org.jspecify.annotations.NullMarked
-dontwarn sun.misc.Unsafe

# JVM-only reflection and the unused LiteRT-LM Kotlin tool helpers.
-dontwarn java.lang.reflect.AnnotatedType
-dontwarn javax.lang.model.element.Modifier
-dontwarn kotlin.reflect.full.**
-dontwarn kotlin.reflect.jvm.**
