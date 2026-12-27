# The patches in patches.mpp are loaded at run time and written against these packages whole.
-keep class app.morphe.patcher.** { *; }
-keep class com.android.tools.smali.** { *; }
-keep class kotlin.** { *; }

# apksig builds its ASN.1 models by reflection; without these it signs with a wrong key encoding.
-keepnames class com.android.apksig.internal.** { *; }
-keepclassmembers class com.android.apksig.internal.** {
    <init>();
    <fields>;
}
-keepnames class org.xmlpull.** { *; }

# The Bouncy Castle provider names its algorithms in strings.
-keep class org.bouncycastle.jcajce.provider.** { *; }
-keep class org.bouncycastle.jce.provider.** { *; }

# Parts of the libraries that only exist on a desktop, never reached here.
-dontwarn java.awt.**
-dontwarn javax.**
-dontwarn java.lang.management.**
-dontwarn org.antlr.tool.**
-dontwarn org.antlr.codegen.**
-dontwarn org.slf4j.**
-dontwarn com.google.j2objc.annotations.**
-dontwarn android.content.res.**
