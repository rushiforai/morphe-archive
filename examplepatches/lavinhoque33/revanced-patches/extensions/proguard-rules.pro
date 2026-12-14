## Combined all the proguard-rules.pro into this one file, because I kept running into issues with
## the separate ones.
-dontobfuscate
-dontoptimize
-keepattributes *
-keep class app.morphe.** {
  *;
}

## Rules for OkHttp. Copy pasted from https://github.com/square/okhttp
-dontwarn rvx.http.okhttp3.internal.platform.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn javax.annotation.**
-dontwarn java.lang.reflect.AnnotatedType
-dontwarn javax.lang.model.element.Modifier
