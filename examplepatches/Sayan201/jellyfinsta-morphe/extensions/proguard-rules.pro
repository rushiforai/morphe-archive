-dontobfuscate
-dontoptimize
-keepattributes *
-keep class app.jellyfinsta.** {
  *;
}
-keep class app.morphe.** {
  *;
}
-keep class com.google.** {
  *;
}

-dontwarn javax.annotation.**
-dontwarn kotlin.annotations.jvm.**
-dontwarn org.checkerframework.**
