-keepattributes *
-keep class app.bettercord.ai.GeminiNanoBridge {
  public *;
}
-dontwarn sun.misc.Unsafe
-dontwarn java.lang.ClassValue
-dontwarn java.lang.SafeVarargs
-dontwarn java.lang.instrument.**
-dontwarn sun.misc.Signal*
-dontwarn org.codehaus.mojo.animal_sniffer.**
-dontwarn com.google.errorprone.annotations.**
-dontwarn com.google.auto.value.**
-dontwarn org.jetbrains.annotations.**
-dontwarn org.checkerframework.**
-dontwarn javax.annotation.**
-dontwarn kotlin.jvm.internal.**
-dontwarn android.app.ForegroundServiceStartNotAllowedException
-dontwarn android.content.pm.PackageManager$ApplicationInfoFlags
-dontwarn com.google.common.**
-dontwarn com.google.mlkit.**
-dontwarn com.google.android.gms.**
-dontwarn com.google.firebase.**
-dontwarn kotlinx.coroutines.**
-keep,allowobfuscation @com.google.android.apps.common.proguard.UsedBy* class * { <init>(); }
-keepclassmembers,allowobfuscation class * { @com.google.android.apps.common.proguard.UsedBy* *; }
-keep,allowobfuscation class * implements com.google.firebase.components.ComponentRegistrar
-keep,allowobfuscation class * implements kotlinx.coroutines.internal.MainDispatcherFactory { <init>(); }
-keep,allowobfuscation class * implements kotlinx.coroutines.CoroutineExceptionHandler { <init>(); }
-keepclassmembers class * extends com.google.android.gms.internal.mlkit_genai_prompt.zzbaa { <fields>; }
-keepclassmembers class com.google.android.gms.common.api.internal.BasePendingResult {
  com.google.android.gms.common.api.internal.BasePendingResult$ReleasableResultGuardian mResultGuardian;
}
-keepclassmembers public class com.google.android.gms.common.internal.safeparcel.SafeParcelable {
  public static final *** NULL;
}
-keepclassmembers class * implements android.os.Parcelable {
  public static final ** CREATOR;
}
-keepclassmembers class * extends com.google.android.gms.common.internal.safeparcel.AbstractSafeParcelable {
  public static final ** CREATOR;
}
-keepclassmembers class * implements android.os.IInterface {
  *;
}
-keepclassmembers enum * {
  public static **[] values();
  public static ** valueOf(java.lang.String);
}
-keep class kotlinx.coroutines.android.AndroidDispatcherFactory { *; }
-keep class kotlinx.coroutines.android.AndroidExceptionPreHandler { *; }
-keepclassmembers class kotlinx.coroutines.** {
  volatile <fields>;
}
-keepclassmembers class kotlin.coroutines.SafeContinuation {
  volatile <fields>;
}
-keepclassmembers class com.google.common.util.concurrent.AbstractFuture** {
  *** waiters;
  *** value;
  *** listeners;
  *** thread;
  *** next;
}
-repackageclasses 'app.bettercord.ai.lib'
-allowaccessmodification
-classobfuscationdictionary obfuscation-dictionary.txt
-packageobfuscationdictionary obfuscation-dictionary.txt
