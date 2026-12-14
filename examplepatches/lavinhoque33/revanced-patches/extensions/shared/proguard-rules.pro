-dontobfuscate
-dontoptimize
-keepattributes *
-keep class app.morphe.** {
  *;
}
-keep class com.aurora.** {
  *;
}
-keep class com.dragons.** {
  *;
}
-keep class com.eclipsesource.v8.** {
  *;
}

## Rules for OkHttp. Copy pasted from https://github.com/square/okhttp
-dontwarn rvx.http.okhttp3.internal.platform.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn javax.annotation.**
-dontwarn javax.lang.model.element.Modifier
