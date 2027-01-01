-dontobfuscate
-dontoptimize
-keepattributes *
-keep class !kotlin.**,!kotlinx.**,** {
    *;
}
-keep class kotlin.jvm.internal.Intrinsics {
    public static *;
}
-dontwarn java.lang.reflect.AnnotatedType
-dontwarn javax.lang.model.element.Modifier
