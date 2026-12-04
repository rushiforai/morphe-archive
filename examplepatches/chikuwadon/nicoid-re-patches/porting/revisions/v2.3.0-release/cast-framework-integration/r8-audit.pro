# Audit-only R8 profile. Preserve external app/GMS ABI and dynamic loading names.
-dontobfuscate
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-keep class com.google.android.gms.** { *; }
-keep class app.nicoid.castmigration.** { *; }
-keep class * implements androidx.startup.Initializer { *; }
-keep class * extends android.app.Service { *; }
-keep class * extends android.content.BroadcastReceiver { *; }
-keep class * extends android.content.ContentProvider { *; }
-keepclassmembers class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator CREATOR;
}
# AAPT-generated manifest/XML roots and library consumer rules remain enabled.
