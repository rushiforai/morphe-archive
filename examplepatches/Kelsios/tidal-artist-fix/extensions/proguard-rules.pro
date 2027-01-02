-dontobfuscate
-dontoptimize
-keepattributes *
-keep class io.github.kelsios.artistfix.** {
  *;
}
-dontwarn java.lang.reflect.AnnotatedType
-dontwarn javax.lang.model.element.Modifier
